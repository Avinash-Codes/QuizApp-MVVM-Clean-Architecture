package com.mcqquiz.domain.usecase

import com.mcqquiz.core.AppError
import com.mcqquiz.core.Resource
import com.mcqquiz.domain.model.Question
import com.mcqquiz.domain.repository.QuestionRepository
import javax.inject.Inject

class GetQuestionsUseCase @Inject constructor(
    private val repository: QuestionRepository
) {
    suspend operator fun invoke(moduleId: String, questionsUrl: String): Resource<List<Question>> {
        val result = repository.getQuestionsForModule(moduleId, questionsUrl)

        return if (result is Resource.Success) {
            val validQuestions = result.data.filter { q ->
                q.options.size >= 2 && q.correctOptionIndex in q.options.indices
            }
            if (validQuestions.isEmpty()) {
                Resource.Error(AppError.EmptyData)
            } else {
                Resource.Success(validQuestions)
            }
        } else {
            result
        }
    }
}
