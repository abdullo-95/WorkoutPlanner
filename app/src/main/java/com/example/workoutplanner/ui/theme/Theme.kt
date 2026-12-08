package com.example.workoutplanner.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun WorkoutPlannerTheme(
    darkTheme: Boolean,
    palette: ThemePalette = ThemePalette.CYBER_LIME,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.primaryDark,
            onPrimary = Color(0xFF0A0A0C),
            secondary = palette.secondaryDark,
            tertiary = palette.tertiaryDark,
            background = palette.bgDark,
            surface = palette.surfaceDark,
            surfaceVariant = palette.surfaceDark.copy(alpha = 0.85f),
            primaryContainer = palette.primaryDark.copy(alpha = 0.16f),
            onPrimaryContainer = palette.primaryDark
        )
    } else {
        lightColorScheme(
            primary = palette.primaryLight,
            secondary = palette.secondaryLight,
            background = Color(0xFFF6F8FC),
            surface = Color.White,
            primaryContainer = palette.primaryLight.copy(alpha = 0.14f),
            onPrimaryContainer = palette.primaryLight
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
