package com.mcqquiz.domain.model

/**
 * Domain model for a quiz question.
 *
 * Pure Kotlin — no Android, network or database types leak into the domain
 * layer. DTOs (network) and Entities (Room) are mapped into this model at the
 * data-layer boundary.
 */
data class Question(
    val id: Int,
    val text: String,
    val options: List<String>,
    val correctOptionIndex: Int,
)
