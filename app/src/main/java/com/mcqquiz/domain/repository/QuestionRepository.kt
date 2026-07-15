package com.mcqquiz.domain.repository

import com.mcqquiz.core.Resource
import com.mcqquiz.domain.model.Question

/**
 * Abstraction over the question data source (Dependency Inversion Principle).
 *
 * The domain layer owns this contract; the data layer provides the
 * implementation. Callers never know whether data came from the network or
 * the local cache.
 */
interface QuestionRepository {

    /**
     * Fetches questions, network-first with an offline cache fallback.
     */
    suspend fun getQuestions(): Resource<List<Question>>
}
