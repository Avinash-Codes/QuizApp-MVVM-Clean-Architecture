package com.mcqquiz.presentation.modules

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mcqquiz.core.Resource
import com.mcqquiz.domain.usecase.GetModulesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ModuleListViewModel @Inject constructor(
    private val getModules: GetModulesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<ModuleListUiState>(ModuleListUiState.Loading)
    val uiState: StateFlow<ModuleListUiState> = _uiState.asStateFlow()

    init {
        loadModules()
    }

    fun loadModules() {
        _uiState.value = ModuleListUiState.Loading
        viewModelScope.launch {
            when (val result = getModules()) {
                is Resource.Success -> _uiState.value = ModuleListUiState.Success(result.data)
                is Resource.Error -> _uiState.value = ModuleListUiState.LoadFailed(result.error)
            }
        }
    }
}
