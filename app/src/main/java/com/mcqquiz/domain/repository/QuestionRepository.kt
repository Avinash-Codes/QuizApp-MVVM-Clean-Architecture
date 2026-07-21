package com.mcqquiz.domain.repository

import com.mcqquiz.core.Resource
import com.mcqquiz.domain.model.Module
import com.mcqquiz.domain.model.ModuleStatus
import com.mcqquiz.domain.model.Question

/**
 * Abstraction over the question data source (Dependency Inversion Principle).
 *
 * The domain layer owns this contract; the data layer provides the
 * implementation. Callers never know whether data came from the network or
 * the local cache.
 */
interface QuestionRepository {
    // Fetch the list of modules for the Start Screen
    suspend fun getModules(): Resource<List<Module>>

    // Fetch questions for a specific module using its dynamic URL
    suspend fun getQuestionsForModule(moduleId: String, questionsUrl: String): Resource<List<Question>>

    // Save the user's score and mark the module as COMPLETED
    suspend fun updateModuleProgress(moduleId: String, status: ModuleStatus, score: Int, totalQuestions: Int)
}
