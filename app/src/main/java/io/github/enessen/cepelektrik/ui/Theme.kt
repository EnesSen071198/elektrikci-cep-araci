package io.github.enessen.cepelektrik.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Sade palet: lacivert ana renk, amber yalnızca vurgu (ikon, seçili öğe). Yüzeyler nötr gri tonlar.
private val Light = lightColorScheme(
    primary = Color(0xFF24456E), onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E3F8), onPrimaryContainer = Color(0xFF0C2340),
    secondary = Color(0xFF8A6100), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE3A3), onSecondaryContainer = Color(0xFF2B1D00),
    tertiary = Color(0xFF2E6B4F), onTertiary = Color.White,
    background = Color(0xFFF9FAFC), onBackground = Color(0xFF191C20),
    surface = Color(0xFFF9FAFC), onSurface = Color(0xFF191C20),
    surfaceVariant = Color(0xFFE1E4EA), onSurfaceVariant = Color(0xFF44474E),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF2F4F8),
    surfaceContainer = Color(0xFFECEEF3),
    surfaceContainerHigh = Color(0xFFE6E8EE),
    surfaceContainerHighest = Color(0xFFE0E2E8),
    outline = Color(0xFF74777F), outlineVariant = Color(0xFFC4C6CF),
)

private val Dark = darkColorScheme(
    primary = Color(0xFFAAC7F0), onPrimary = Color(0xFF0C2340),
    primaryContainer = Color(0xFF263F60), onPrimaryContainer = Color(0xFFD7E3F8),
    secondary = Color(0xFFFFC93C), onSecondary = Color(0xFF452B00),
    secondaryContainer = Color(0xFF5A4300), onSecondaryContainer = Color(0xFFFFE3A3),
    tertiary = Color(0xFF8FD3B0), onTertiary = Color(0xFF00381F),
    background = Color(0xFF111318), onBackground = Color(0xFFE2E2E9),
    surface = Color(0xFF111318), onSurface = Color(0xFFE2E2E9),
    surfaceVariant = Color(0xFF44474E), onSurfaceVariant = Color(0xFFC4C6CF),
    surfaceContainerLowest = Color(0xFF0C0E13),
    surfaceContainerLow = Color(0xFF191C21),
    surfaceContainer = Color(0xFF1D2025),
    surfaceContainerHigh = Color(0xFF282A2F),
    surfaceContainerHighest = Color(0xFF33353A),
    outline = Color(0xFF8E9099), outlineVariant = Color(0xFF44474E),
)

private val CepShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CepTheme(mode: AppState.ThemeMode = AppState.ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val dark = when (mode) {
        AppState.ThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppState.ThemeMode.LIGHT -> false
        AppState.ThemeMode.DARK -> true
    }
    MaterialTheme(colorScheme = if (dark) Dark else Light, shapes = CepShapes, content = content)
}
