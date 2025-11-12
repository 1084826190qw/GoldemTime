package com.example.goldemtime1.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.goldemtime1.data.models.ConfiguracionLimites
import com.example.goldemtime1.data.repository.ConfiguracionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WeeklyLimitsUiState(
    val isLoading: Boolean = false,
    val config: ConfiguracionLimites? = null,
    val errorMessage: String? = null,
    val saveSuccess: Boolean = false
)

class WeeklyLimitsViewModel(
    private val repository: ConfiguracionRepository,
    initialConfig: ConfiguracionLimites
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeeklyLimitsUiState(config = initialConfig))
    val uiState: StateFlow<WeeklyLimitsUiState> = _uiState.asStateFlow()

    fun updateConfig(updatedConfig: ConfiguracionLimites) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.actualizarConfiguracion(updatedConfig)
                .onSuccess { newConfig ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            config = newConfig,
                            saveSuccess = true
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }

    fun onSaveHandled() {
        _uiState.update { it.copy(saveSuccess = false) }
    }
}

class WeeklyLimitsViewModelFactory(
    private val repository: ConfiguracionRepository,
    private val initialConfig: ConfiguracionLimites
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeeklyLimitsViewModel::class.java)) {
            return WeeklyLimitsViewModel(repository, initialConfig) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}