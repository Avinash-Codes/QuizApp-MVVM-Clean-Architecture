package com.mcqquiz.domain.usecase

import com.mcqquiz.core.AppError
import com.mcqquiz.core.Resource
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
        override suspend fun getQuestions(): Resource<List<Question>> = result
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

        val result = useCase() as Resource.Success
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

        val result = useCase() as Resource.Success
        assertEquals(listOf(3), result.data.map { it.id })
    }

    @Test
    fun `returns EmptyData when nothing playable remains`() = runTest {
        val useCase = GetQuestionsUseCase(
            FakeRepository(Resource.Success(listOf(question(1, correctIndex = -1))))
        )

        val result = useCase() as Resource.Error
        assertEquals(AppError.EmptyData, result.error)
    }

    @Test
    fun `propagates repository errors`() = runTest {
        val useCase = GetQuestionsUseCase(FakeRepository(Resource.Error(AppError.Network)))

        val result = useCase()
        assertTrue(result is Resource.Error && result.error == AppError.Network)
    }
}
