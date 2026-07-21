package com.mcqquiz.domain.usecase

import com.mcqquiz.core.AppError
import com.mcqquiz.core.Resource
import com.mcqquiz.domain.model.Module
import com.mcqquiz.domain.model.ModuleStatus
import com.mcqquiz.domain.model.Question
import com.mcqquiz.domain.repository.QuestionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetQuestionsUseCaseTest {

    private class FakeRepository(
        private val result: Resource<List<Question>>,
    ) : QuestionRepository {
        override suspend fun getModules(): Resource<List<Module>> = Resource.Success(emptyList())
        override suspend fun getQuestionsForModule(moduleId: String, questionsUrl: String): Resource<List<Question>> = result
        override suspend fun updateModuleProgress(moduleId: String, status: ModuleStatus, score: Int, totalQuestions: Int) {}
    }

    private fun question(
        id: Int = 1,
        options: List<String> = listOf("A", "B", "C", "D"),
        correctIndex: Int = 0,
    ) = Question(id = id, text = "Q$id", options = options, correctOptionIndex = correctIndex)

    @Test
    fun `passes through valid questions`() = runTest {
        val useCase = GetQuestionsUseCase(
            FakeRepository(Resource.Success(listOf(question(1), question(2))))
        )

        val result = useCase("test_module", "test_url") as Resource.Success
        assertEquals(2, result.data.size)
    }

    @Test
    fun `filters out malformed questions`() = runTest {
        val malformed = listOf(
            question(1, correctIndex = 9),          // correct index out of bounds
            question(2, options = emptyList()),      // no options
            question(3),                             // valid
        )
        val useCase = GetQuestionsUseCase(FakeRepository(Resource.Success(malformed)))

        val result = useCase("test_module", "test_url") as Resource.Success
        assertEquals(listOf(3), result.data.map { it.id })
    }

    @Test
    fun `returns EmptyData when nothing playable remains`() = runTest {
        val useCase = GetQuestionsUseCase(
            FakeRepository(Resource.Success(listOf(question(1, correctIndex = -1))))
        )

        val result = useCase("test_module", "test_url") as Resource.Error
        assertEquals(AppError.EmptyData, result.error)
    }

    @Test
    fun `propagates repository errors`() = runTest {
        val useCase = GetQuestionsUseCase(FakeRepository(Resource.Error(AppError.Network)))

        val result = useCase("test_module", "test_url")
        assertTrue(result is Resource.Error && result.error == AppError.Network)
    }
}
