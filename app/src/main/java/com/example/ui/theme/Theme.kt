package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = CrimsonContainerLight,
    onPrimaryContainer = CrimsonPrimaryDark,
    secondary = MedicalSecondary,
    onSecondary = Color.White,
    secondaryContainer = MedicalSecondaryContainer,
    onSecondaryContainer = CrimsonPrimaryDark,
    background = MedicalWhiteBackground,
    onBackground = Color(0xFF1C1B1F),
    surface = MedicalCardSurface,
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFF5F2F2),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFFE0D0D0)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF8A80),
    onPrimary = Color(0xFF620004),
    primaryContainer = CrimsonContainerDark,
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = Color(0xFFFFB4AB),
    onSecondary = Color(0xFF690005),
    secondaryContainer = Color(0xFF8C0009),
    onSecondaryContainer = Color(0xFFFFDAD6),
    background = DarkBackground,
    onBackground = Color(0xFFE6E1E5),
    surface = DarkSurface,
    onSurface = Color(0xFFE6E1E5),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCAC4D0),
    outline = Color(0xFF534343)
)

@Composable
fun LifeLinkTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
