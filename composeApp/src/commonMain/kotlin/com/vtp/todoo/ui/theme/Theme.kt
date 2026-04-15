package com.vtp.todoo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.vtp.todoo.domain.model.ThemeMode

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

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6D56C4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE8DFFF),
    onPrimaryContainer = Color(0xFF1E0075),
    secondary = Color(0xFF2B6EA8),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD4E3FF),
    onSecondaryContainer = Color(0xFF001D35),
    tertiary = Color(0xFF1A7A52),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFA8F2D0),
    onTertiaryContainer = Color(0xFF002116),
    error = Color(0xFFB3001B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410009),
    background = Color(0xFFFBF8FF),
    onBackground = Color(0xFF1B1B25),
    surface = Color(0xFFFBF8FF),
    onSurface = Color(0xFF1B1B25),
    surfaceVariant = Color(0xFFE5E0F0),
    onSurfaceVariant = Color(0xFF49454F),
    surfaceContainer = Color(0xFFEFEBFA),
    surfaceContainerHigh = Color(0xFFE8E4F5),
    outline = Color(0xFF7A7589),
    outlineVariant = Color(0xFFCAC4D0),
)

@Composable
fun TodooTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = TodooTypography(),
        content = content
    )
}
