package com.aren.thewitnesspuzzle.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

val WitnessDark = Color(0xFF101316)
val WitnessSurface = Color(0xFF181F26)
val WitnessSurfaceVariant = Color(0xFF222C36)
val WitnessAmber = Color(0xFFF5A623)
val WitnessAmberLight = Color(0xFFFFC766)
val WitnessCyan = Color(0xFF4FC3F7)
val WitnessGreen = Color(0xFF66BB6A)
val WitnessRed = Color(0xFFEF5350)
val WitnessTextPrimary = Color(0xFFF0F4F8)
val WitnessTextSecondary = Color(0xFF90A4AE)

val WitnessColorScheme = darkColorScheme(
    primary = WitnessAmber,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF3E2D0E),
    onPrimaryContainer = WitnessAmberLight,
    secondary = WitnessCyan,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF0F364C),
    onSecondaryContainer = Color(0xFFB3E5FC),
    tertiary = WitnessGreen,
    background = WitnessDark,
    onBackground = WitnessTextPrimary,
    surface = WitnessSurface,
    onSurface = WitnessTextPrimary,
    surfaceVariant = WitnessSurfaceVariant,
    onSurfaceVariant = WitnessTextSecondary,
    error = WitnessRed,
    onError = Color.Black
)
