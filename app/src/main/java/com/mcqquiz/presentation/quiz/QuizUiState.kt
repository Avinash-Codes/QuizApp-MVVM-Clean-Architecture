package com.mcqquiz.presentation.quiz

import com.mcqquiz.core.AppError
import com.mcqquiz.domain.model.Question

/**
 * Single source of truth for the quiz screen, modelled as a sealed hierarchy
 * so the UI must exhaustively render every state (no impossible combinations
 * like "loading AND showing a question").
 */
sealed interface QuizUiState {

    data object Loading : QuizUiState

    data class LoadFailed(val error: AppError) : QuizUiState

    data class InProgress(
        val questions: List<Question>,
        val currentIndex: Int,
        /** Non-null while the answer reveal (2s) is on screen. */
        val reveal: Reveal?,
        val currentStreak: Int,
        val longestStreak: Int,
        val answeredCount: Int,
    ) : QuizUiState {
        val currentQuestion: Question get() = questions[currentIndex]
        val totalQuestions: Int get() = questions.size
        val isStreakActive: Boolean get() = currentStreak >= STREAK_THRESHOLD
    }

    data class Finished(val summary: QuizSummary) : QuizUiState

    companion object {
        const val STREAK_THRESHOLD = 3
    }
}

/** Answer reveal shown for 2 seconds after the user taps an option. */
data class Reveal(
    val selectedIndex: Int,
    val correctIndex: Int,
) {
    val isCorrect: Boolean get() = selectedIndex == correctIndex
}

/** How the user resolved a single question. */
enum class AnswerOutcome { CORRECT, WRONG, SKIPPED }

/** Per-question record used for the results review list. */
data class AnswerRecord(
    val question: Question,
    val selectedIndex: Int?,
    val outcome: AnswerOutcome,
)

/** Immutable summary rendered by the results screen. */
data class QuizSummary(
    val records: List<AnswerRecord>,
    val longestStreak: Int,
) {
    val total: Int get() = records.size
    val correct: Int get() = records.count { it.outcome == AnswerOutcome.CORRECT }
    val wrong: Int get() = records.count { it.outcome == AnswerOutcome.WRONG }
    val skipped: Int get() = records.count { it.outcome == AnswerOutcome.SKIPPED }
}
