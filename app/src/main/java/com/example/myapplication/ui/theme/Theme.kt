package com.example.myapplication.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme


private val LightColorScheme = lightColorScheme(
    primary = SQLiteGreen,
    onPrimary = Color.White,
    primaryContainer = SQLiteGreenLight,
    secondary = SQLiteGreenDark,
    background = Color(0xFFF5F5F5),
    surface = Color.White,
    onSurface = Color.Black
)

private val DarkColorScheme = darkColorScheme(
    primary = SQLiteGreen,
    onPrimary = Color.Black,
    primaryContainer = SQLiteGreenDark,
    secondary = SQLiteGreenLight,
    background = DarkBackground,
    surface = DarkSurface,
    onSurface = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
