package com.david.seltos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class StatusColors(
    val ok: Color,
    val caution: Color,
    val info: Color,
    /** Disco oscuro de los testigos, como el tablero del carro en los dos temas. */
    val cluster: Color,
)

val LocalStatusColors = staticCompositionLocalOf { LightStatusColors }

/** Tipografía y formas: las de Material 3, sin cambios. */
@Composable
fun SeltosTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    CompositionLocalProvider(LocalStatusColors provides if (dark) DarkStatusColors else LightStatusColors) {
        MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
    }
}
