package com.mcqquiz.presentation.modules

import com.mcqquiz.core.AppError
import com.mcqquiz.domain.model.Module

sealed interface ModuleListUiState {
    data object Loading : ModuleListUiState
    data class LoadFailed(val error: AppError) : ModuleListUiState
    data class Success(val modules: List<Module>) : ModuleListUiState
}
