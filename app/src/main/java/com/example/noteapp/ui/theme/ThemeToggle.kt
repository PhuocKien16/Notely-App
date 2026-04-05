package com.example.noteapp.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

data class ThemeUiController(
    val isDarkTheme: Boolean,
    val toggleDarkTheme: () -> Unit,
)

val LocalThemeUiController = staticCompositionLocalOf<ThemeUiController> {
    error("ThemeUiController not provided")
}
