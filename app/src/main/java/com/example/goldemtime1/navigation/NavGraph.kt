package com.example.goldemtime1.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.goldemtime1.data.repository.AuthRepository
import com.example.goldemtime1.data.repository.ConfiguracionRepository
import com.example.goldemtime1.data.repository.EstadisticasRepository
import com.example.goldemtime1.data.repository.LogrosRepository
import com.example.goldemtime1.ui.screens.DashboardScreen
import com.example.goldemtime1.ui.screens.LogrosScreen
import com.example.goldemtime1.ui.screens.LoginScreen
import com.example.goldemtime1.ui.screens.RegisterScreen
import com.example.goldemtime1.ui.screens.SettingsScreen
import com.example.goldemtime1.ui.screens.StatisticsScreen
import com.example.goldemtime1.ui.screens.WeeklyLimitsScreen
import com.example.goldemtime1.ui.viewmodel.AuthViewModel
import com.example.goldemtime1.ui.viewmodel.DashboardViewModel
import com.example.goldemtime1.ui.viewmodel.LogrosViewModel
import com.example.goldemtime1.ui.viewmodel.LogrosViewModelFactory
import com.example.goldemtime1.ui.viewmodel.StatisticsViewModel
import com.example.goldemtime1.ui.viewmodel.StatisticsViewModelFactory

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object Statistics : Screen("statistics")
    object Logros : Screen("logros")
    object Settings : Screen("settings")
    object WeeklyLimits : Screen("weekly_limits")
}

class AuthViewModelFactory(private val authRepo: AuthRepository, private val configRepo: ConfiguracionRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(authRepo, configRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class DashboardViewModelFactory(private val statsRepo: EstadisticasRepository, private val userId: Int, private val dailyLimit: Int) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(statsRepo, userId, dailyLimit) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Login.route
) {
    val authRepository = remember { AuthRepository() }
    val configRepository = remember { ConfiguracionRepository() }
    val estadisticasRepository = remember { EstadisticasRepository() }

    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(authRepository, configRepository))
    val authState by authViewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            if (authState.isLoading && !authState.isLoggedIn) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color(0xFF0D1B2A)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                LoginScreen(
                    onLoginClick = { email, password -> authViewModel.login(email, password) },
                    onRegisterClick = { 
                        authViewModel.clearError()
                        navController.navigate(Screen.Register.route) 
                    },
                    isLoading = authState.isLoading,
                    errorMessage = authState.errorMessage
                )
            }

            LaunchedEffect(authState.isLoggedIn, authState.currentUser, authState.userConfig) {
                if (authState.isLoggedIn && authState.currentUser != null && authState.userConfig != null) {
                    navController.navigate(Screen.Dashboard.route) { popUpTo(navController.graph.startDestinationId) { inclusive = true } }
                }
            }
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterClick = { email, password, nombre, fecha, genero -> authViewModel.register(email, password, nombre, fecha, genero) },
                onBackClick = { 
                    authViewModel.clearError()
                    navController.popBackStack() 
                },
                isLoading = authState.isLoading,
                errorMessage = authState.errorMessage
            )

            LaunchedEffect(authState.isLoggedIn) {
                if (authState.isLoggedIn) {
                    navController.navigate(Screen.Dashboard.route) { popUpTo(navController.graph.startDestinationId) { inclusive = true } }
                }
            }
        }

        composable(Screen.Dashboard.route) {
            AuthGuard(navController, authState)
            val currentUser = authState.currentUser
            val userConfig = authState.userConfig

            if (authState.isLoggedIn && currentUser != null && userConfig != null) {
                val limiteHoy = userConfig.limiteLunes ?: 60
                val dashboardViewModel: DashboardViewModel = viewModel(factory = DashboardViewModelFactory(estadisticasRepository, currentUser.id ?: 0, limiteHoy))
                val dashboardState by dashboardViewModel.uiState.collectAsState()

                DashboardScreen(
                    minutosUsadosHoy = dashboardState.minutosUsadosHoy,
                    limiteDiario = dashboardState.limiteDiario,
                    porcentajeUsado = dashboardState.porcentajeUsado,
                    rachaActual = dashboardState.rachaActual,
                    onNavigateToStats = { navController.navigate(Screen.Statistics.route) },
                    onNavigateToLogros = { navController.navigate(Screen.Logros.route) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                    onNavigateToWeeklyLimits = { navController.navigate(Screen.WeeklyLimits.route) },
                    onNavigateToActivities = { /* TODO */ }
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color(0xFF0D1B2A)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        composable(Screen.Statistics.route) { 
            AuthGuard(navController, authState)
            val currentUser = authState.currentUser
            if (authState.isLoggedIn && currentUser != null) {
                val userId = currentUser.id ?: 0
                val statsViewModel: StatisticsViewModel = viewModel(factory = StatisticsViewModelFactory(estadisticasRepository, userId))
                val statsState by statsViewModel.uiState.collectAsState()

                if (statsState.isLoading) {
                    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0D1B2A)), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    StatisticsScreen(
                        estadisticasSemana = statsState.estadisticasSemana,
                        onBackClick = { navController.popBackStack() }
                    )
                }
            } else {
                 Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0D1B2A)), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        composable(Screen.Logros.route) {
            AuthGuard(navController, authState)
            val currentUser = authState.currentUser

            if (authState.isLoggedIn && currentUser != null) {
                val userId = currentUser.id ?: 0
                val logrosViewModel: LogrosViewModel = viewModel(factory = LogrosViewModelFactory(userId))
                val logrosState by logrosViewModel.uiState.collectAsState()

                LogrosScreen(
                    todosLosLogros = logrosState.todosLosLogros,
                    logrosDesbloqueados = logrosState.logrosDesbloqueados,
                    puntosTotales = logrosState.puntosTotales,
                    onBackClick = { navController.popBackStack() },
                    isLoading = logrosState.isLoading,
                    errorMessage = logrosState.errorMessage
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color(0xFF0D1B2A)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        composable(Screen.Settings.route) {
            AuthGuard(navController, authState)
            val currentUser = authState.currentUser

            if (authState.isLoggedIn && currentUser != null) {
                SettingsScreen(
                    nombreUsuario = currentUser.nombre_usuario,
                    email = currentUser.correo,
                    onLogout = { authViewModel.logout() },
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color(0xFF0D1B2A)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        composable(Screen.WeeklyLimits.route) {
            AuthGuard(navController, authState)
            if (authState.isLoggedIn && authState.userConfig != null) {
                WeeklyLimitsScreen(
                    uiState = authState, 
                    onSaveClick = { updatedConfig -> authViewModel.updateConfig(updatedConfig) }, 
                    onBackClick = { navController.popBackStack() },
                    onSaveHandled = { authViewModel.onConfigSaveHandled() } 
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color(0xFF0D1B2A)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

@Composable
private fun AuthGuard(navController: NavHostController, authState: com.example.goldemtime1.ui.viewmodel.AuthUiState) {
    LaunchedEffect(authState.isLoggedIn, authState.isLoading) {
        if (!authState.isLoading && !authState.isLoggedIn) {
            navController.navigate(Screen.Login.route) {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
            }
        }
    }
}
