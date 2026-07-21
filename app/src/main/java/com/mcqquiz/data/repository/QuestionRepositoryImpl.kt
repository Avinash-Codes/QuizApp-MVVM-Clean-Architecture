package com.mcqquiz.data.repository

import com.mcqquiz.core.AppError
import com.mcqquiz.core.Resource
import com.mcqquiz.data.local.ModuleDao
import com.mcqquiz.data.local.QuestionDao
import com.mcqquiz.data.mapper.toDomain
import com.mcqquiz.data.mapper.toEntity
import com.mcqquiz.data.remote.QuizApi
import com.mcqquiz.di.IoDispatcher
import com.mcqquiz.domain.model.Module
import com.mcqquiz.domain.model.ModuleStatus
import com.mcqquiz.domain.model.Question
import com.mcqquiz.domain.repository.QuestionRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

@Singleton
class QuestionRepositoryImpl @Inject constructor(
    private val api: QuizApi,
    private val questionDao: QuestionDao,
    private val moduleDao: ModuleDao, // INJECTED ModuleDao
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : QuestionRepository {

    // --- 1. FETCH MODULES ---
    override suspend fun getModules(): Resource<List<Module>> = withContext(ioDispatcher) {
        // 1. Check Cache First
        val cachedModules = moduleDao.getAllModules()
        if (cachedModules.isNotEmpty()) {
            return@withContext Resource.Success(cachedModules.map { it.toDomain() })
        }

        // 2. If cache is empty, fetch from Network
        try {
            val remoteModules = api.getModules()
            moduleDao.insertAll(remoteModules.map { it.toEntity() })
            val newCache = moduleDao.getAllModules()
            Resource.Success(newCache.map { it.toDomain() })
        } catch (e: Exception) {
            Resource.Error(AppError.Network)
        }
    }

    // --- 2. FETCH QUESTIONS FOR A SPECIFIC MODULE ---
    override suspend fun getQuestionsForModule(
        moduleId: String,
        questionsUrl: String
    ): Resource<List<Question>> = withContext(ioDispatcher) {
        // 1. Check Cache First
        val cached = questionDao.getQuestionsForModule(moduleId)
        if (cached.isNotEmpty()) {
            return@withContext Resource.Success(cached.map { it.toDomain() })
        }

        // 2. If cache is empty, fetch from Network
        try {
            val remoteQuestions = api.getQuestionsForModule(questionsUrl)

            // Replace ONLY this module's questions in the cache
            val entities = remoteQuestions.map { it.toEntity(moduleId) }
            questionDao.replaceModuleQuestions(moduleId, entities)

            // Update the question count on the module
            moduleDao.updateTotalQuestions(moduleId, remoteQuestions.size)

            Resource.Success(remoteQuestions.map { it.toDomain() })
        } catch (e: IOException) {
            Resource.Error(AppError.Network)
        } catch (e: Exception) {
            Resource.Error(AppError.Unknown(e.message))
        }
    }

    // --- 3. UPDATE MODULE PROGRESS ---
    override suspend fun updateModuleProgress(
        moduleId: String,
        status: ModuleStatus,
        score: Int,
        totalQuestions: Int
    ) = withContext(ioDispatcher) {
        // Update our normalized Module table!
        moduleDao.updateModuleProgress(moduleId, status.name, score, totalQuestions)
    }

    private suspend fun serveQuestionsFromCache(
        moduleId: String,
        fallbackError: AppError
    ): Resource<List<Question>> {
        val cached = questionDao.getQuestionsForModule(moduleId)
        return if (cached.isNotEmpty()) {
            Resource.Success(cached.map { it.toDomain() })
        } else {
            Resource.Error(fallbackError)
        }
    }
}
