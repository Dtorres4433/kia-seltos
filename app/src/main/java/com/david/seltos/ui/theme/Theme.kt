package com.david.seltos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun SeltosTheme(content: @Composable () -> Unit) {
    val colors = lightColorScheme(
        primary = Ink,
        onPrimary = Color.White,
        primaryContainer = InkSoft,
        onPrimaryContainer = Color.White,
        secondary = AmberStrong,
        onSecondary = Color.White,
        surface = SurfaceWarm,
        onSurface = Ink,
        surfaceVariant = SurfaceSoft,
        onSurfaceVariant = Muted,
        error = SignalRed,
        onError = Color.White,
        background = Color.White
    )

    MaterialTheme(
        colorScheme = colors,
        typography = Typography,
        content = content,
    )
}
