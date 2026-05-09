package com.example.a211360_nursafiuddin_drnelson_Project1.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = md_theme_dark_primary,
    background = md_theme_dark_background,
    surface = md_theme_dark_surface,
    // Adding these to prevent errors if your Cards use them
    surfaceVariant = md_theme_dark_surface,
    onSurface = md_theme_light_background
)

private val LightColors = lightColorScheme(
    primary = md_theme_light_primary,
    background = md_theme_light_background,
    surface = md_theme_light_surface,
    surfaceVariant = md_theme_light_background,
    onSurface = md_theme_light_primary
)

@Composable
fun CITIZENCARETheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}