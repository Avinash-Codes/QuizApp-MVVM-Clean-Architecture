package com.mcqquiz.presentation.quiz

import com.mcqquiz.MainDispatcherRule
import com.mcqquiz.core.AppError
import com.mcqquiz.core.Resource
import androidx.lifecycle.SavedStateHandle
import com.mcqquiz.domain.model.Module
import com.mcqquiz.domain.model.ModuleStatus
import com.mcqquiz.domain.model.Question
import com.mcqquiz.domain.repository.QuestionRepository
import com.mcqquiz.presentation.navigation.Routes
import com.mcqquiz.domain.usecase.GetQuestionsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuizViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val questions = (1..10).map { id ->
        Question(
            id = id,
            text = "Question $id",
            options = listOf("A", "B", "C", "D"),
            correctOptionIndex = 0,
        )
    }

    private class FakeRepository(
        private val result: Resource<List<Question>>,
    ) : QuestionRepository {
        override suspend fun getModules(): Resource<List<Module>> = Resource.Success(emptyList())
        override suspend fun getQuestionsForModule(moduleId: String, questionsUrl: String): Resource<List<Question>> = result
        override suspend fun updateModuleProgress(moduleId: String, status: ModuleStatus, score: Int, totalQuestions: Int) {}
    }

    private fun viewModel(
        result: Resource<List<Question>> = Resource.Success(questions),
    ): QuizViewModel {
        val fakeRepo = FakeRepository(result)
        val savedStateHandle = SavedStateHandle(
            mapOf(
                Routes.ARG_MODULE_ID to "test_module",
                Routes.ARG_QUESTIONS_URL to "test_url"
            )
        )
        return QuizViewModel(GetQuestionsUseCase(fakeRepo), fakeRepo, savedStateHandle)
    }

    // --- Loading -------------------------------------------------------

    @Test
    fun `successful load moves state to InProgress at question 1`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        val state = vm.uiState.value as QuizUiState.InProgress
        assertEquals(0, state.currentIndex)
        assertEquals(10, state.totalQuestions)
        assertNull(state.reveal)
    }

    @Test
    fun `failed load moves state to LoadFailed`() = runTest {
        val vm = viewModel(Resource.Error(AppError.Network))
        advanceUntilIdle()

        val state = vm.uiState.value as QuizUiState.LoadFailed
        assertEquals(AppError.Network, state.error)
    }

    // --- Answer + reveal ------------------------------------------------

    @Test
    fun `selecting an option reveals answer and locks input`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        vm.onOptionSelected(0)

        val state = vm.uiState.value as QuizUiState.InProgress
        assertNotNull(state.reveal)
        assertTrue(state.reveal!!.isCorrect)

        // A second tap during reveal must be ignored.
        vm.onOptionSelected(1)
        assertEquals(state, vm.uiState.value)
    }

    @Test
    fun `auto-advances to next question after reveal duration`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        vm.onOptionSelected(0)
        advanceTimeBy(QuizViewModel.REVEAL_DURATION_MS + 1)

        val state = vm.uiState.value as QuizUiState.InProgress
        assertEquals(1, state.currentIndex)
        assertNull(state.reveal)
    }

    // --- Streak logic ----------------------------------------------------

    @Test
    fun `streak activates at three consecutive correct answers`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        repeat(3) {
            vm.onOptionSelected(0) // correct
            advanceTimeBy(QuizViewModel.REVEAL_DURATION_MS + 1)
        }

        val state = vm.uiState.value as QuizUiState.InProgress
        assertEquals(3, state.currentStreak)
        assertTrue(state.isStreakActive)
    }

    @Test
    fun `wrong answer resets streak to zero but keeps longest streak`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        repeat(3) {
            vm.onOptionSelected(0) // correct
            advanceTimeBy(QuizViewModel.REVEAL_DURATION_MS + 1)
        }
        vm.onOptionSelected(1) // wrong
        advanceTimeBy(QuizViewModel.REVEAL_DURATION_MS + 1)

        val state = vm.uiState.value as QuizUiState.InProgress
        assertEquals(0, state.currentStreak)
        assertEquals(3, state.longestStreak)
    }

    // --- Skip -------------------------------------------------------------

    @Test
    fun `skip advances immediately without affecting streak`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        vm.onOptionSelected(0) // correct, streak = 1
        advanceTimeBy(QuizViewModel.REVEAL_DURATION_MS + 1)

        vm.onSkip()

        val state = vm.uiState.value as QuizUiState.InProgress
        assertEquals(2, state.currentIndex)
        assertEquals(1, state.currentStreak)
    }

    // --- Finish + summary ---------------------------------------------------

    @Test
    fun `finishing all questions produces correct summary`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        // 3 correct, 1 wrong, then skip the remaining 6.
        repeat(3) {
            vm.onOptionSelected(0)
            advanceTimeBy(QuizViewModel.REVEAL_DURATION_MS + 1)
        }
        vm.onOptionSelected(1)
        advanceTimeBy(QuizViewModel.REVEAL_DURATION_MS + 1)
        repeat(6) { vm.onSkip() }

        val state = vm.uiState.value as QuizUiState.Finished
        assertEquals(10, state.summary.total)
        assertEquals(3, state.summary.correct)
        assertEquals(1, state.summary.wrong)
        assertEquals(6, state.summary.skipped)
        assertEquals(3, state.summary.longestStreak)
    }

    // --- Restart -------------------------------------------------------------

    @Test
    fun `restart resets all counters and returns to question 1`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        repeat(10) { vm.onSkip() }
        assertTrue(vm.uiState.value is QuizUiState.Finished)

        vm.restart()

        val state = vm.uiState.value as QuizUiState.InProgress
        assertEquals(0, state.currentIndex)
        assertEquals(0, state.currentStreak)
        assertEquals(0, state.longestStreak)
        assertEquals(10, state.totalQuestions)
    }
}
