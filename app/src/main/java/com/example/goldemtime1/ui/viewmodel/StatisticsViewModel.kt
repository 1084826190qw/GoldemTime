package com.example.goldemtime1.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.goldemtime1.data.models.EstadisticaUso
import com.example.goldemtime1.data.repository.EstadisticasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StatisticsUiState(
    val isLoading: Boolean = false,
    val estadisticasSemana: List<EstadisticaUso> = emptyList(),
    val errorMessage: String? = null
)

class StatisticsViewModel(
    private val estadisticasRepository: EstadisticasRepository,
    private val userId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init {
        getEstadisticasSemanales()
    }

    private fun getEstadisticasSemanales() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            
            // SOLUCIÓN: Manejar el objeto Result correctamente
            estadisticasRepository.obtenerEstadisticasSemana(userId)
                .onSuccess { stats ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            estadisticasSemana = stats
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Error al cargar las estadísticas: ${e.message}"
                        )
                    }
                }
        }
    }
}

class StatisticsViewModelFactory(
    private val estadisticasRepository: EstadisticasRepository,
    private val userId: Int
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StatisticsViewModel::class.java)) {
            return StatisticsViewModel(estadisticasRepository, userId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
