package com.example.workoutplanner.ui.theme

import androidx.compose.ui.graphics.Color

enum class ThemePalette(
    val title: String,
    val primaryDark: Color,
    val secondaryDark: Color,
    val tertiaryDark: Color,
    val bgDark: Color,
    val surfaceDark: Color,
    val primaryLight: Color,
    val secondaryLight: Color
) {
    CYBER_LIME(
        title = "Кибер-Лайм",
        primaryDark = Color(0xFFB6FF3B),
        secondaryDark = Color(0xFF00E5FF),
        tertiaryDark = Color(0xFF00E676),
        bgDark = Color(0xFF090B10),
        surfaceDark = Color(0xFF141821),
        primaryLight = Color(0xFF2E7D32),
        secondaryLight = Color(0xFF00838F)
    ),
    BLACK_GOLD(
        title = "Чёрное Золото",
        primaryDark = Color(0xFFFFB300),
        secondaryDark = Color(0xFFFF6F00),
        tertiaryDark = Color(0xFFFFD54F),
        bgDark = Color(0xFF0C0C10),
        surfaceDark = Color(0xFF18171D),
        primaryLight = Color(0xFFE65100),
        secondaryLight = Color(0xFFBF360C)
    ),
    FIRE_NEON(
        title = "Огненный Неон",
        primaryDark = Color(0xFFFF3D71),
        secondaryDark = Color(0xFFFF9F1C),
        tertiaryDark = Color(0xFF9C27B0),
        bgDark = Color(0xFF100B1E),
        surfaceDark = Color(0xFF1C1530),
        primaryLight = Color(0xFFC2185B),
        secondaryLight = Color(0xFFE65100)
    )
}

val IntensityLowBgLight = Color(0xFFE8F5E9)
val IntensityLowBgDark = Color(0xFF143D22)

val IntensityMediumBgLight = Color(0xFFFFF8E1)
val IntensityMediumBgDark = Color(0xFF4A3400)

val IntensityHighBgLight = Color(0xFFFFEBEE)
val IntensityHighBgDark = Color(0xFF4F1218)

val AuraCalm = Color(0xFF00E676)
val AuraWarm = Color(0xFFFFB300)
val AuraBeast = Color(0xFFFF3D71)
