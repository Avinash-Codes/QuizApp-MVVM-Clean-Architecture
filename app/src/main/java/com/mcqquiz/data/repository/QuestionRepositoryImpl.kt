package com.mcqquiz.data.repository

import com.mcqquiz.core.AppError
import com.mcqquiz.core.Resource
import com.mcqquiz.data.local.QuestionDao
import com.mcqquiz.data.mapper.toDomain
import com.mcqquiz.data.mapper.toEntity
import com.mcqquiz.data.remote.QuizApi
import com.mcqquiz.di.IoDispatcher
import com.mcqquiz.domain.model.Question
import com.mcqquiz.domain.repository.QuestionRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/**
 * Network-first repository with a Room-backed offline fallback.
 *
 * Strategy:
 * 1. Try the network. On success, refresh the cache and return fresh data.
 * 2. On network failure, serve the last cached question set.
 * 3. Only surface an error when both sources are empty.
 *
 * All I/O is confined to the injected [IoDispatcher], keeping the
 * implementation main-safe and the dispatcher swappable in tests.
 */
@Singleton
class QuestionRepositoryImpl @Inject constructor(
    private val api: QuizApi,
    private val dao: QuestionDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : QuestionRepository {

    override suspend fun getQuestions(): Resource<List<Question>> =
        withContext(ioDispatcher) {
            try {
                val remote = api.getQuestions()
                dao.replaceAll(remote.map { it.toEntity() })
                Resource.Success(remote.map { it.toDomain() })
            } catch (e: IOException) {
                serveFromCache(fallbackError = AppError.Network)
            } catch (e: Exception) {
                serveFromCache(fallbackError = AppError.Unknown(e.message))
            }
        }

    private suspend fun serveFromCache(fallbackError: AppError): Resource<List<Question>> {
        val cached = dao.getAll()
        return if (cached.isNotEmpty()) {
            Resource.Success(cached.map { it.toDomain() })
        } else {
            Resource.Error(fallbackError)
        }
    }
}
