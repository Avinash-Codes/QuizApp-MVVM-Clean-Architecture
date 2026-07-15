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

fun QuestionDto.toEntity(): QuestionEntity = QuestionEntity(
    id = id,
    text = question,
    options = options,
    correctOptionIndex = correctOptionIndex,
)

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
