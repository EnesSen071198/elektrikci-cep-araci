package io.github.enessen.cepelektrik.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Navy = Color(0xFF1F3A5F)
private val Amber = Color(0xFFFFC93C)

private val Light = lightColorScheme(
    primary = Navy, onPrimary = Color.White,
    secondary = Color(0xFF8A6100), secondaryContainer = Color(0xFFFFE7A8),
    tertiary = Color(0xFF2E6B4F),
)
private val Dark = darkColorScheme(
    primary = Color(0xFFA9C7F0), onPrimary = Color(0xFF0B1F36),
    secondary = Amber, secondaryContainer = Color(0xFF5A4300),
    tertiary = Color(0xFF8FD3B0),
)

@Composable
fun CepTheme(mode: AppState.ThemeMode = AppState.ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val dark = when (mode) {
        AppState.ThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppState.ThemeMode.LIGHT -> false
        AppState.ThemeMode.DARK -> true
    }
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
