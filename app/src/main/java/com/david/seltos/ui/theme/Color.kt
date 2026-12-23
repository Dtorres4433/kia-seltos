package com.david.seltos.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.david.seltos.data.LampColor

// Generado con Material Color Utilities (SchemeFidelity) a partir del ámbar de la marca, #FFB020.
// Para cambiar la paleta, vuelve a generarla desde otro color; no ajustes tonos sueltos.

val LightColors = lightColorScheme(
    primary = Color(0xFF815600),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFB020),
    onPrimaryContainer = Color(0xFF6B4600),
    inversePrimary = Color(0xFFFFBA4B),
    secondary = Color(0xFF795825),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFDD091),
    onSecondaryContainer = Color(0xFF785724),
    tertiary = Color(0xFF00677E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF00D1FC),
    onTertiaryContainer = Color(0xFF005669),
    background = Color(0xFFFFF8F4),
    onBackground = Color(0xFF211A11),
    surface = Color(0xFFFFF8F4),
    onSurface = Color(0xFF211A11),
    surfaceVariant = Color(0xFFF4DFC8),
    onSurfaceVariant = Color(0xFF524533),
    surfaceTint = Color(0xFF815600),
    inverseSurface = Color(0xFF372F25),
    inverseOnSurface = Color(0xFFFDEEDF),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    outline = Color(0xFF847561),
    outlineVariant = Color(0xFFD7C4AD),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFF8F4),
    surfaceDim = Color(0xFFE6D8C9),
    surfaceContainer = Color(0xFFFAECDD),
    surfaceContainerHigh = Color(0xFFF4E6D7),
    surfaceContainerHighest = Color(0xFFEEE0D1),
    surfaceContainerLow = Color(0xFFFFF1E4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
)

val DarkColors = darkColorScheme(
    primary = Color(0xFFFFD59B),
    onPrimary = Color(0xFF442B00),
    primaryContainer = Color(0xFFFFB020),
    onPrimaryContainer = Color(0xFF6B4600),
    inversePrimary = Color(0xFF815600),
    secondary = Color(0xFFEBBF82),
    onSecondary = Color(0xFF442B00),
    secondaryContainer = Color(0xFF5F410F),
    onSecondaryContainer = Color(0xFFD8AE72),
    tertiary = Color(0xFFA0E6FF),
    onTertiary = Color(0xFF003542),
    tertiaryContainer = Color(0xFF00D1FC),
    onTertiaryContainer = Color(0xFF005669),
    background = Color(0xFF19120A),
    onBackground = Color(0xFFEEE0D1),
    surface = Color(0xFF19120A),
    onSurface = Color(0xFFEEE0D1),
    surfaceVariant = Color(0xFF524533),
    onSurfaceVariant = Color(0xFFD7C4AD),
    surfaceTint = Color(0xFFFFBA4B),
    inverseSurface = Color(0xFFEEE0D1),
    inverseOnSurface = Color(0xFF372F25),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF9F8E79),
    outlineVariant = Color(0xFF524533),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF40382E),
    surfaceDim = Color(0xFF19120A),
    surfaceContainer = Color(0xFF251E15),
    surfaceContainerHigh = Color(0xFF30291F),
    surfaceContainerHighest = Color(0xFF3B3329),
    surfaceContainerLow = Color(0xFF211A11),
    surfaceContainerLowest = Color(0xFF130D06),
)

// Estados sin rol propio en Material. El rojo de "vencido" y "crítico" es el rol error.
val LightStatusColors = StatusColors(
    ok = Color(0xFF006D30),
    caution = Color(0xFF9B4500),
    info = Color(0xFF0053DB),
    cluster = Color(0xFF111827),
)
val DarkStatusColors = StatusColors(
    ok = Color(0xFF79DB8D),
    caution = Color(0xFFFFB68E),
    info = Color(0xFFB4C5FF),
    cluster = Color(0xFF3B3329),
)

// Se ven sobre el disco oscuro de los testigos, igual en los dos temas.
val LampColor.color: Color
    get() = when (this) {
        LampColor.ROJO -> Color(0xFFFF6B5E)
        LampColor.AMARILLO -> Color(0xFFFFC533)
        LampColor.VERDE -> Color(0xFF4ADE80)
        LampColor.AZUL -> Color(0xFF7AB0FF)
        LampColor.BLANCO -> Color.White
    }
