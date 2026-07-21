package com.mcqquiz.domain.model

/**
 * Pure domain model for a Quiz Module.
 * This is what the UI (Compose) will observe and render.
 */
data class Module(
    val id: String,
    val title: String,
    val description: String,
    val status: ModuleStatus, // We will use an Enum for safety
    val score: Int,
    val totalQuestions: Int,
    val questionsUrl: String // We need this to fetch the actual questions later!
)
enum class ModuleStatus {
    NOT_STARTED,
    IN_PROGRESS,
    COMPLETED
}