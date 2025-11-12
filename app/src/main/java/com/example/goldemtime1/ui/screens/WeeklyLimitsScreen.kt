package com.example.goldemtime1.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.goldemtime1.data.models.ConfiguracionLimites
import com.example.goldemtime1.ui.viewmodel.AuthUiState
import java.text.SimpleDateFormat
import java.util.*

private val dayKeys = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
private val dayKeysDisplay = mapOf(
    "Lunes" to "L",
    "Martes" to "M",
    "Miércoles" to "X",
    "Jueves" to "J",
    "Viernes" to "V",
    "Sábado" to "S",
    "Domingo" to "D"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyLimitsScreen(
    uiState: AuthUiState, 
    onSaveClick: (ConfiguracionLimites) -> Unit,
    onBackClick: () -> Unit,
    onSaveHandled: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.configSaveSuccess) {
        if (uiState.configSaveSuccess) {
            snackbarHostState.showSnackbar("Cambios guardados con éxito")
            onSaveHandled()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color(0xFF0D1B2A),
        topBar = {
            TopAppBar(
                title = { Text("Límites Semanales", color = Color.White) },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.Default.ArrowBack, "Volver", tint = Color.White) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1B2B3A))
            )
        }
    ) { padding ->
        var tempConfig by remember(uiState.userConfig) { mutableStateOf(uiState.userConfig) }

        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (uiState.isLoading && tempConfig == null) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else if (tempConfig != null) {
                LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(16.dp)) {
                    item {
                        DailyLimitsSection(config = tempConfig!!, onConfigChange = { tempConfig = it })
                        Spacer(modifier = Modifier.height(24.dp))
                        Divider(color = Color.White.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                    item {
                        TimeBlockSection(config = tempConfig!!, onConfigChange = { tempConfig = it })
                    }
                }

                Button(
                    onClick = { tempConfig?.let(onSaveClick) },
                    modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp),
                    enabled = !uiState.isLoading && tempConfig != uiState.userConfig, 
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF63C6A7))
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(color = Color.Black)
                    } else {
                        Text("Guardar Cambios", color = Color.Black)
                    }
                }
            }

            uiState.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp).fillMaxWidth(), textAlign = TextAlign.Center)
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DailyLimitsSection(config: ConfiguracionLimites, onConfigChange: (ConfiguracionLimites) -> Unit) {
    var selectedDays by remember { mutableStateOf(emptySet<String>()) }
    var bulkLimitValue by remember { mutableStateOf("60") }
    var individualLimitsVisible by remember { mutableStateOf(false) }
    
    // --- SOLUCIÓN: Controladores para teclado y foco ---
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Límite Diario (minutos)", style = MaterialTheme.typography.titleLarge, color = Color.White)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { individualLimitsVisible = !individualLimitsVisible },
                modifier = Modifier.weight(1.5f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1B2B3A),
                    contentColor = Color.White
                )
            ) {
                Text(if (individualLimitsVisible) "Ocultar" else "Mostrar", textAlign = TextAlign.Center)
            }

            Button(
                onClick = {
                    selectedDays = if (selectedDays.size == dayKeys.size) emptySet() else dayKeys.toSet()
                },
                modifier = Modifier.weight(1.5f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedDays.size == dayKeys.size) Color(0xFF63C6A7) else Color(0xFF1B2B3A)
                )
            ) {
                Text(
                    if (selectedDays.size == dayKeys.size) "Deseleccionar" else "Seleccionar Todos",
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = bulkLimitValue,
                onValueChange = { bulkLimitValue = it.filter(Char::isDigit).take(3) },
                modifier = Modifier.weight(1f),
                label = { Text("Valor (minutos)") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done // --- SOLUCIÓN: Botón "Hecho"
                ),
                keyboardActions = KeyboardActions(onDone = { // --- SOLUCIÓN: Acción al pulsar "Hecho"
                    keyboardController?.hide()
                    focusManager.clearFocus()
                }),
                colors = textFieldColors()
            )
            Button(
                onClick = {
                    val limitValue = bulkLimitValue.toIntOrNull()?.coerceIn(5, 180) ?: 60
                    var newConfig = config
                    selectedDays.forEach { day ->
                        newConfig = updateConfigForDay(day, newConfig, limitValue, getStartTime(day, newConfig), getEndTime(day, newConfig))
                    }
                    onConfigChange(newConfig)
                    selectedDays = emptySet()
                },
                enabled = selectedDays.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF63C6A7))
            ) {
                Text("Aplicar", color = Color.Black)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text("Seleccionar días:", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            dayKeys.forEach { day ->
                val isSelected = selectedDays.contains(day)
                val displayChar = dayKeysDisplay[day] ?: day.first().toString()
                Box(
                    modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) Color(0xFF63C6A7) else Color(0xFF1B2B3A))
                            .clickable {
                                selectedDays = if (isSelected) selectedDays - day else selectedDays + day
                            },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            displayChar,
                            color = if (isSelected) Color.Black else Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            day.take(3),
                            color = if (isSelected) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.5f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (individualLimitsVisible) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Límites individuales:", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
                dayKeys.forEach { day ->
                    val currentLimit = getLimitForDay(day, config)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            day,
                            modifier = Modifier.width(100.dp),
                            color = Color.White
                        )
                        OutlinedTextField(
                            value = currentLimit?.toString() ?: "",
                            onValueChange = { newValue ->
                                val newLimit = newValue.filter(Char::isDigit).take(3).toIntOrNull()
                                val newConfig = updateConfigForDay(day, config, newLimit, getStartTime(day, config), getEndTime(day, config))
                                onConfigChange(newConfig)
                            },
                            modifier = Modifier.weight(1f),
                            label = { Text("Minutos") },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done // --- SOLUCIÓN: Botón "Hecho"
                            ),
                            keyboardActions = KeyboardActions(onDone = { // --- SOLUCIÓN: Acción al pulsar "Hecho"
                                keyboardController?.hide()
                                focusManager.clearFocus()
                            }),
                            singleLine = true,
                            colors = textFieldColors()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimeBlockSection(config: ConfiguracionLimites, onConfigChange: (ConfiguracionLimites) -> Unit) {
    var selectedDaysForBlock by remember { mutableStateOf(emptySet<String>()) }
    var startTime by remember { mutableStateOf<String?>(null) }
    var endTime by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Bloqueo por Horas", style = MaterialTheme.typography.titleLarge, color = Color.White)

        Text("Seleccionar días:", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            dayKeys.forEach { day ->
                val isSelected = selectedDaysForBlock.contains(day)
                val displayChar = dayKeysDisplay[day] ?: day.first().toString()
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) Color(0xFF63C6A7) else Color(0xFF1B2B3A))
                        .clickable {
                            selectedDaysForBlock = if (isSelected) selectedDaysForBlock - day else selectedDaysForBlock + day
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            displayChar,
                            color = if (isSelected) Color.Black else Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            day.take(3),
                            color = if (isSelected) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.5f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        Text("Horario de bloqueo:", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
        TimeBlockRow(
            startTime = startTime,
            endTime = endTime,
            onStartTimeChange = { startTime = it },
            onEndTimeChange = { endTime = it }
        )

        Button(
            onClick = {
                var newConfig = config
                selectedDaysForBlock.forEach { day ->
                    newConfig = updateConfigForDay(day, newConfig, getLimitForDay(day, newConfig), startTime, endTime)
                }
                onConfigChange(newConfig)
                selectedDaysForBlock = emptySet()
                startTime = null
                endTime = null
            },
            enabled = selectedDaysForBlock.isNotEmpty() && startTime != null && endTime != null,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF63C6A7))
        ) {
            Text("Aplicar Bloqueo a la Selección", color = Color.Black)
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun TimeBlockRow(startTime: String?, endTime: String?, onStartTimeChange: (String?) -> Unit, onEndTimeChange: (String?) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        TimePickerField(time = startTime, label = "Hora de inicio", onTimeChange = onStartTimeChange, modifier = Modifier.weight(1f))
        Text("hasta", color = Color.White, modifier = Modifier.padding(horizontal = 4.dp))
        TimePickerField(time = endTime, label = "Hora de fin", onTimeChange = onEndTimeChange, modifier = Modifier.weight(1f))
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun TimePickerField(time: String?, label: String, onTimeChange: (String?) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current

    val (hour, minute) = try {
        time?.split(":")?.let { Pair(it[0].toInt(), it[1].toInt()) } ?: Pair(9, 0)
    } catch (e: Exception) { Pair(9, 0) }

    val timePickerDialog = TimePickerDialog(context, { _, h, m ->
        val formattedTime = String.format("%02d:%02d", h, m)
        onTimeChange(formattedTime)
    }, hour, minute, true)

    Box(
        modifier = modifier
    ) {
        OutlinedTextField(
            value = time ?: "--:--",
            onValueChange = { },
            label = { Text(label) },
            enabled = false,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { timePickerDialog.show() },
            trailingIcon = {
                if (time != null) {
                    Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = Color.White,
                disabledContainerColor = Color.Transparent,
                disabledBorderColor = Color.White.copy(alpha = 0.5f),
                disabledLabelColor = Color.White.copy(alpha = 0.7f),
                disabledTrailingIconColor = Color.White.copy(alpha = 0.7f)
            )
        )
        if (time != null) {
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(48.dp)
                    .clickable { onTimeChange(null) }
            )
        }
    }
}

fun getLimitForDay(day: String, config: ConfiguracionLimites): Int? {
    return when (day) {
        "Lunes" -> config.limiteLunes
        "Martes" -> config.limiteMartes
        "Miércoles" -> config.limiteMiercoles
        "Jueves" -> config.limiteJueves
        "Viernes" -> config.limiteViernes
        "Sábado" -> config.limiteSabado
        "Domingo" -> config.limiteDomingo
        else -> null
    }
}

fun getStartTime(day: String, config: ConfiguracionLimites): String? {
    return when (day) {
        "Lunes" -> config.bloqueoInicioLunes
        "Martes" -> config.bloqueoInicioMartes
        "Miércoles" -> config.bloqueoInicioMiercoles
        "Jueves" -> config.bloqueoInicioJueves
        "Viernes" -> config.bloqueoInicioViernes
        "Sábado" -> config.bloqueoInicioSabado
        "Domingo" -> config.bloqueoInicioDomingo
        else -> null
    }
}

fun getEndTime(day: String, config: ConfiguracionLimites): String? {
    return when (day) {
        "Lunes" -> config.bloqueoFinLunes
        "Martes" -> config.bloqueoFinMartes
        "Miércoles" -> config.bloqueoFinMiercoles
        "Jueves" -> config.bloqueoFinJueves
        "Viernes" -> config.bloqueoFinViernes
        "Sábado" -> config.bloqueoFinSabado
        "Domingo" -> config.bloqueoFinDomingo
        else -> null
    }
}

fun updateConfigForDay(day: String, oldConfig: ConfiguracionLimites, limit: Int?, start: String?, end: String?): ConfiguracionLimites {
    return when (day) {
        "Lunes" -> oldConfig.copy(limiteLunes = limit, bloqueoInicioLunes = start, bloqueoFinLunes = end)
        "Martes" -> oldConfig.copy(limiteMartes = limit, bloqueoInicioMartes = start, bloqueoFinMartes = end)
        "Miércoles" -> oldConfig.copy(limiteMiercoles = limit, bloqueoInicioMiercoles = start, bloqueoFinMiercoles = end)
        "Jueves" -> oldConfig.copy(limiteJueves = limit, bloqueoInicioJueves = start, bloqueoFinJueves = end)
        "Viernes" -> oldConfig.copy(limiteViernes = limit, bloqueoInicioViernes = start, bloqueoFinViernes = end)
        "Sábado" -> oldConfig.copy(limiteSabado = limit, bloqueoInicioSabado = start, bloqueoFinSabado = end)
        "Domingo" -> oldConfig.copy(limiteDomingo = limit, bloqueoInicioDomingo = start, bloqueoFinDomingo = end)
        else -> oldConfig
    }
}

@Composable
fun textFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    cursorColor = Color(0xFF63C6A7),
    focusedBorderColor = Color(0xFF63C6A7),
    unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
    focusedLabelColor = Color(0xFF63C6A7),
    unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
)
