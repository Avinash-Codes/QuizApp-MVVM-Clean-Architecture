package com.mcqquiz.domain.usecase

import com.mcqquiz.core.AppError
import com.mcqquiz.core.Resource
import com.mcqquiz.domain.model.Question
import com.mcqquiz.domain.repository.QuestionRepository
import javax.inject.Inject

/**
 * Loads the quiz questions and applies domain-level validation
 * (Single Responsibility: "give me a playable set of questions").
 *
 * Invalid questions (fewer than 2 options, or a correct index that is out of
 * bounds) are filtered out so the UI never has to defend against bad data.
 */
class GetQuestionsUseCase @Inject constructor(
    private val repository: QuestionRepository,
) {

    suspend operator fun invoke(): Resource<List<Question>> {
        return when (val result = repository.getQuestions()) {
            is Resource.Error -> result
            is Resource.Success -> {
                val playable = result.data.filter { it.isPlayable() }
                if (playable.isEmpty()) {
                    Resource.Error(AppError.EmptyData)
                } else {
                    Resource.Success(playable)
                }
            }
        }
    }

    private fun Question.isPlayable(): Boolean =
        text.isNotBlank() &&
            options.size >= MIN_OPTIONS &&
            correctOptionIndex in options.indices

    private companion object {
        const val MIN_OPTIONS = 2
    }
}
