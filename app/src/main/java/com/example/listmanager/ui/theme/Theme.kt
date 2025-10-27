package com.example.listmanager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PrimaryPurple,
    onPrimary = OnPrimary,
    surface = SurfaceLight,
    onSurface = OnSurface,
    background = Color.White,
    onBackground = OnSurface
)

@Composable
fun ListManagerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content
    )
}
