package com.vtp.todoo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFA594F9),
    onPrimary = Color(0xFF0E0026),
    primaryContainer = Color(0xFF3D2F7F),
    onPrimaryContainer = Color(0xFFE6DEFF),
    secondary = Color(0xFF79B8FF),
    onSecondary = Color(0xFF00315D),
    secondaryContainer = Color(0xFF004882),
    onSecondaryContainer = Color(0xFFD4E3FF),
    tertiary = Color(0xFF69DBA5),
    onTertiary = Color(0xFF003827),
    tertiaryContainer = Color(0xFF00513A),
    onTertiaryContainer = Color(0xFF85F8BF),
    error = Color(0xFFFF8FAB),
    onError = Color(0xFF68001A),
    errorContainer = Color(0xFF930025),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF12121C),
    onBackground = Color(0xFFE8E8F2),
    surface = Color(0xFF1C1C2C),
    onSurface = Color(0xFFE8E8F2),
    surfaceVariant = Color(0xFF282840),
    onSurfaceVariant = Color(0xFF9898C0),
    surfaceContainer = Color(0xFF1E1E30),
    surfaceContainerHigh = Color(0xFF24243A),
    outline = Color(0xFF3E3E60),
    outlineVariant = Color(0xFF2E2E48),
    scrim = Color(0xFF000000),
)

@Composable
fun TodooTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = TodooTypography(),
        content = content
    )
}
