package com.example.goldemtime1.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.goldemtime1.data.models.EstadisticaUso
import com.example.goldemtime1.data.repository.EstadisticasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isLoading: Boolean = false,
    val estadisticaHoy: EstadisticaUso? = null,
    val estadisticasSemana: List<EstadisticaUso> = emptyList(),
    val minutosUsadosHoy: Int = 0,
    val limiteDiario: Int = 60,
    val porcentajeUsado: Float = 0f,
    val rachaActual: Int = 0,
    val errorMessage: String? = null
)

class DashboardViewModel(
    private val estadisticasRepository: EstadisticasRepository,
    private val usuarioId: Int,
    private val limiteDiario: Int
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(DashboardUiState(limiteDiario = limiteDiario))
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()
    
    init {
        cargarEstadisticas()
    }
    
    fun cargarEstadisticas() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            estadisticasRepository.getEstadisticaHoy(usuarioId)
                .onSuccess { estadistica ->
                    val minutosUsados = estadistica?.minutos_uso ?: 0
                    val porcentaje = (minutosUsados.toFloat() / limiteDiario) * 100f
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        estadisticaHoy = estadistica,
                        minutosUsadosHoy = minutosUsados,
                        porcentajeUsado = porcentaje
                    )
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = e.message
                    )
                }
            
            // Load week statistics
            estadisticasRepository.getEstadisticasPorUsuario(usuarioId)
                .onSuccess { estadisticas ->
                    // Get last 7 days
                    val semana = estadisticas.takeLast(7)
                    _uiState.value = _uiState.value.copy(estadisticasSemana = semana)
                }
        }
    }
    
    fun registrarTiempoUso(minutos: Int) {
        viewModelScope.launch {
            estadisticasRepository.registrarTiempoUso(usuarioId, minutos)
                .onSuccess {
                    cargarEstadisticas()
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(errorMessage = e.message)
                }
        }
    }
}

