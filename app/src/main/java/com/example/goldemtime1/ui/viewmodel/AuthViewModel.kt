package com.example.goldemtime1.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.goldemtime1.data.models.ConfiguracionLimites
import com.example.goldemtime1.data.models.Usuario
import com.example.goldemtime1.data.repository.AuthRepository
import com.example.goldemtime1.data.repository.ConfiguracionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val currentUser: Usuario? = null,
    val userConfig: ConfiguracionLimites? = null,
    val errorMessage: String? = null,
    val configSaveSuccess: Boolean = false // Flag for save success
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val configRepository: ConfiguracionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        viewModelScope.launch {
            if (authRepository.isLoggedIn()) {
                _uiState.update { it.copy(isLoading = true) }
                loadUserDataAndConfig(isInitialLaunch = true)
            } else {
                _uiState.update { it.copy(isLoading = false, isLoggedIn = false) }
            }
        }
    }

    private suspend fun loadUserDataAndConfig(isInitialLaunch: Boolean = false) {
        val authId = authRepository.getCurrentAuthId()
        if (authId == null) {
            if (isInitialLaunch) _uiState.update { it.copy(isLoading = false, isLoggedIn = false) }
            else _uiState.update { it.copy(isLoading = false, errorMessage = "No se pudo obtener el ID de autenticación.") }
            return
        }

        val userResult = authRepository.getUserByAuthId(authId)
        if (userResult == null) {
            if (isInitialLaunch) _uiState.update { it.copy(isLoading = false, isLoggedIn = false) }
            else _uiState.update { it.copy(isLoading = false, errorMessage = "No se pudo obtener la información del usuario desde la BD.") }
            return
        }

        val configResult = configRepository.obtenerConfiguracion(authId)

        if (configResult.isSuccess && configResult.getOrNull() == null) {
            configRepository.crearConfiguracionInicial(authId)
                .onSuccess { 
                    loadUserDataAndConfig()
                 }
                .onFailure {
                     _uiState.update { it.copy(isLoading = false, errorMessage = "Error al auto-generar la configuración del usuario.") }
                }
        } else if (configResult.isFailure) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Error al cargar la configuración: ${configResult.exceptionOrNull()?.message}") }
        } else {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isLoggedIn = true,
                    currentUser = userResult,
                    userConfig = configResult.getOrNull()
                )
            }
        }
    }

    fun register(email: String, password: String, nombreUsuario: String, fechaNacimientoStr: String, genero: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                val fechaNacimiento = LocalDate.parse(fechaNacimientoStr, formatter)
                if (Period.between(fechaNacimiento, LocalDate.now()).years < 15) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Debes tener al menos 15 años para registrarte.") }
                    return@launch
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Fecha de nacimiento inválida.") }
                return@launch
            }

            authRepository.register(email, password, nombreUsuario, fechaNacimientoStr, genero)
                .onSuccess { authId ->
                    configRepository.crearConfiguracionInicial(authId)
                        .onSuccess { 
                            loadUserDataAndConfig() 
                        }
                        .onFailure { e ->
                            _uiState.update { it.copy(isLoading = false, errorMessage = "Error al crear la configuración: ${e.message}") }
                        }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.login(email, password)
                .onSuccess { 
                    loadUserDataAndConfig() 
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }
    
    fun updateConfig(updatedConfig: ConfiguracionLimites) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, configSaveSuccess = false) }
            configRepository.actualizarConfiguracion(updatedConfig)
                .onSuccess { newConfig ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            userConfig = newConfig,
                            configSaveSuccess = true
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Error al guardar: ${e.message}") }
                }
        }
    }

    fun onConfigSaveHandled() {
        _uiState.update { it.copy(configSaveSuccess = false) }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = AuthUiState() 
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}