package com.mcqquiz.domain.usecase

import com.mcqquiz.core.Resource
import com.mcqquiz.domain.model.Module
import com.mcqquiz.domain.repository.QuestionRepository
import javax.inject.Inject

class GetModulesUseCase @Inject constructor(
    private val repository: QuestionRepository
) {
    suspend operator fun invoke(): Resource<List<Module>> {
        return repository.getModules()
    }
}
