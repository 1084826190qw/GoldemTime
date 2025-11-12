package com.example.goldemtime1.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = PastelGreen,
    onPrimary = DarkBlueBackground,
    primaryContainer = PastelGreenDark,
    onPrimaryContainer = DarkBlueBackground,
    
    secondary = AccentBlue,
    onSecondary = TextPrimary,
    secondaryContainer = DarkBlueSecondary,
    onSecondaryContainer = TextPrimary,
    
    tertiary = AccentOrange,
    onTertiary = TextPrimary,
    tertiaryContainer = PastelGreenLight,
    onTertiaryContainer = DarkBlueBackground,
    
    background = DarkBlueBackground,
    onBackground = TextPrimary,
    
    surface = DarkBlueSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkBlueSecondary,
    onSurfaceVariant = TextSecondary,
    
    error = Color(0xFFFF5252),
    onError = TextPrimary,
    errorContainer = Color(0xFFFFCDD2),
    onErrorContainer = Color(0xFFB71C1C),
    
    outline = PastelGreen,
    outlineVariant = DarkBlueSecondary,
    
    scrim = Color(0xFF000000),
    inverseSurface = TextPrimary,
    inverseOnSurface = DarkBlueBackground,
    inversePrimary = DarkBlueBackground
)

@Composable
fun GoldemTime1Theme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}