package com.mcqquiz.presentation.quiz

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mcqquiz.core.Resource
import com.mcqquiz.domain.model.ModuleStatus
import com.mcqquiz.domain.model.Question
import com.mcqquiz.domain.repository.QuestionRepository
import com.mcqquiz.domain.usecase.GetQuestionsUseCase
import com.mcqquiz.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

/**
 * Owns the entire quiz session: loading, answer/skip handling, streak logic,
 * the 2-second reveal timer, and the final summary.
 *
 * State is exposed as a single immutable [QuizUiState] via [StateFlow]
 * (unidirectional data flow). The UI only sends events; it never mutates
 * state directly.
 */
@HiltViewModel
class QuizViewModel @Inject constructor(
    private val getQuestions: GetQuestionsUseCase,
    private val repository: QuestionRepository, // Inject this to save the score!
    savedStateHandle: SavedStateHandle          // Inject this to read navigation arguments!
) : ViewModel() {
    // Read the arguments passed from the NavHost
    // Safely extract using the constants!
    private val moduleId: String = checkNotNull(savedStateHandle[Routes.ARG_MODULE_ID])
    private val encodedUrl: String = checkNotNull(savedStateHandle[Routes.ARG_QUESTIONS_URL])
    private val questionsUrl = URLDecoder.decode(encodedUrl, StandardCharsets.UTF_8.toString())

    private val _uiState = MutableStateFlow<QuizUiState>(QuizUiState.Loading)
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    /** Per-question outcomes collected during the session. */
    private val records = mutableListOf<AnswerRecord>()
    private var advanceJob: Job? = null

    init {
        loadQuestions()
    }

    fun loadQuestions() {
        _uiState.value = QuizUiState.Loading
        viewModelScope.launch {
            // Pass the arguments to the UseCase!
            when (val result = getQuestions(moduleId, questionsUrl)) {
                is Resource.Success -> startSession(result.data)
                is Resource.Error -> _uiState.value = QuizUiState.LoadFailed(result.error)
            }
        }
    }

    fun onOptionSelected(index: Int) {
        val state = inProgressOrNull() ?: return
        if (state.reveal != null) return // input locked during reveal

        val question = state.currentQuestion
        if (index !in question.options.indices) return

        val isCorrect = index == question.correctOptionIndex
        val newStreak = if (isCorrect) state.currentStreak + 1 else 0

        records += AnswerRecord(
            question = question,
            selectedIndex = index,
            outcome = if (isCorrect) AnswerOutcome.CORRECT else AnswerOutcome.WRONG,
        )

        _uiState.value = state.copy(
            reveal = Reveal(selectedIndex = index, correctIndex = question.correctOptionIndex),
            currentStreak = newStreak,
            longestStreak = maxOf(state.longestStreak, newStreak),
            answeredCount = state.answeredCount + 1,
        )

        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(REVEAL_DURATION_MS)
            advance()
        }
    }

    fun onSkip() {
        val state = inProgressOrNull() ?: return
        if (state.reveal != null) return

        records += AnswerRecord(
            question = state.currentQuestion,
            selectedIndex = null,
            outcome = AnswerOutcome.SKIPPED,
        )
        advance()
    }

    fun restart() {
        val questions = when (val state = _uiState.value) {
            is QuizUiState.Finished -> state.summary.records.map { it.question }
            is QuizUiState.InProgress -> state.questions
            else -> return
        }
        advanceJob?.cancel()
        startSession(questions)
    }

    private fun startSession(questions: List<Question>) {
        records.clear()
        _uiState.value = QuizUiState.InProgress(
            questions = questions,
            currentIndex = 0,
            reveal = null,
            currentStreak = 0,
            longestStreak = 0,
            answeredCount = 0,
        )
    }

    // Go down to your `advance()` function. We need to save the score when the quiz ends!
    private fun advance() {
        val state = inProgressOrNull() ?: return
        val nextIndex = state.currentIndex + 1

        if (nextIndex >= state.totalQuestions) {

            // The user finished the quiz! Let's calculate their score.
            val correctAnswers = records.count { it.outcome == AnswerOutcome.CORRECT }

            // Save the progress to the database!
            viewModelScope.launch {
                repository.updateModuleProgress(
                    moduleId = moduleId,
                    status = ModuleStatus.COMPLETED,
                    score = correctAnswers,
                    totalQuestions = state.totalQuestions
                )
            }
            _uiState.value = QuizUiState.Finished(
                QuizSummary(
                    records = records.toList(),
                    longestStreak = state.longestStreak,
                )
            )
        } else {
            _uiState.value = state.copy(currentIndex = nextIndex, reveal = null)
        }
    }

    private fun inProgressOrNull(): QuizUiState.InProgress? =
        _uiState.value as? QuizUiState.InProgress

    companion object {
        const val REVEAL_DURATION_MS = 2_000L
    }
}
