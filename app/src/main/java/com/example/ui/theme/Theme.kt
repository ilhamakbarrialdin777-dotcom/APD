package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SafetyYellow,
    onPrimary = Color.Black,
    secondary = SteelGrey,
    onSecondary = CementWhite,
    background = DeepCarbon,
    onBackground = CementWhite,
    surface = SteelGrey,
    onSurface = CementWhite,
    secondaryContainer = LightIndustrial,
    onSecondaryContainer = CementWhite,
    error = RiskHigh,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = SafetyYellow,
    onPrimary = Color.Black,
    secondary = Color(0xFFFFFBFE),
    onSecondary = DeepCarbon,
    background = Color(0xFFFCE8E6), // Slight warning tint or standard concrete light gray
    onBackground = DeepCarbon,
    surface = Color.White,
    onSurface = DeepCarbon,
    secondaryContainer = Color(0xFFEFEFEF),
    onSecondaryContainer = DeepCarbon,
    error = RiskHigh,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme by default is highly typical for mining dashboards!
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
