package com.mcqquiz.data.mapper

import com.mcqquiz.data.local.entity.QuestionEntity
import com.mcqquiz.data.remote.dto.QuestionDto
import com.mcqquiz.domain.model.Question

/**
 * Explicit mappers between the three model representations:
 * DTO (network) -> Entity (cache) -> Question (domain).
 *
 * Keeping these as small extension functions makes each layer's model free to
 * evolve independently.
 */

// ADD moduleId as a parameter here!
fun QuestionDto.toEntity(moduleId: String): QuestionEntity {
    return QuestionEntity(
        id = this.id,
        moduleId = moduleId,
        text = this.question,
        options = this.options,
        correctOptionIndex = this.correctOptionIndex
    )
}

fun QuestionEntity.toDomain(): Question = Question(
    id = id,
    text = text,
    options = options,
    correctOptionIndex = correctOptionIndex,
)

fun QuestionDto.toDomain(): Question = Question(
    id = id,
    text = question,
    options = options,
    correctOptionIndex = correctOptionIndex,
)
