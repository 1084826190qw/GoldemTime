package com.example.goldemtime1.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.goldemtime1.data.models.Logro
import com.example.goldemtime1.data.repository.LogrosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LogrosUiState(
    val todosLosLogros: List<Logro> = emptyList(),
    val logrosDesbloqueados: Set<Int> = emptySet(),
    val puntosTotales: Int = 0,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class LogrosViewModel( 
    private val logrosRepository: LogrosRepository,
    private val userId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(LogrosUiState())
    val uiState: StateFlow<LogrosUiState> = _uiState.asStateFlow()

    init {
        loadLogrosData()
    }

    private fun loadLogrosData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Usar los nombres de función correctos
            val todosResult = logrosRepository.obtenerTodosLosLogros()
            val desbloqueadosResult = logrosRepository.obtenerLogrosDeUsuario(userId)

            if (todosResult.isSuccess && desbloqueadosResult.isSuccess) {
                val todos = todosResult.getOrThrow()
                val desbloqueados = desbloqueadosResult.getOrThrow()
                
                // Procesar los datos correctamente
                val desbloqueadosIds = desbloqueados.map { it.logro_id }.toSet()
                val puntos = todos.filter { it.id in desbloqueadosIds }.sumOf { it.puntos }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        todosLosLogros = todos,
                        logrosDesbloqueados = desbloqueadosIds,
                        puntosTotales = puntos
                    )
                }
            } else {
                val error = todosResult.exceptionOrNull()?.message ?: desbloqueadosResult.exceptionOrNull()?.message ?: "Error desconocido"
                _uiState.update { it.copy(isLoading = false, errorMessage = error) }
            }
        }
    }
}

class LogrosViewModelFactory(private val userId: Int) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LogrosViewModel::class.java)) {
            val repository = LogrosRepository()
            return LogrosViewModel(repository, userId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}