package com.windex.gamer.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object GamerColors {
    val Background = Color(0xFF050A18)
    val BackgroundDeep = Color(0xFF02040D)
    val NeonBlue = Color(0xFF00E5FF)
    val NeonBlueDim = Color(0xFF2979FF)
    val Surface = Color(0x661A2B4A)
    val SurfaceStrong = Color(0xCC0E1830)
    val Border = Color(0x5500E5FF)
    val TextPrimary = Color(0xFFE8F6FF)
    val TextSecondary = Color(0xFF8CA3BF)
    val Danger = Color(0xFFFF4D6D)
}

/** Controla animações leves. Desligado, os efeitos de foco trocam sem transição. */
val LocalAnimationsEnabled = compositionLocalOf { true }

private val GamerDarkScheme = darkColorScheme(
    primary = GamerColors.NeonBlue,
    onPrimary = GamerColors.BackgroundDeep,
    secondary = GamerColors.NeonBlueDim,
    onSecondary = GamerColors.TextPrimary,
    background = GamerColors.Background,
    onBackground = GamerColors.TextPrimary,
    surface = GamerColors.Surface,
    onSurface = GamerColors.TextPrimary,
    surfaceVariant = GamerColors.SurfaceStrong,
    onSurfaceVariant = GamerColors.TextSecondary,
    error = GamerColors.Danger
)

private val GamerShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

/** Papéis de parede predefinidos (gradientes azul-noite com toque neon). */
object Wallpapers {
    const val COUNT = 3

    fun brush(index: Int): Brush = when (((index % COUNT) + COUNT) % COUNT) {
        0 -> Brush.linearGradient(listOf(Color(0xFF02040D), Color(0xFF050A18), Color(0xFF0A2A4A)))
        1 -> Brush.linearGradient(listOf(Color(0xFF03050C), Color(0xFF071A33), Color(0xFF0B3B66)))
        else -> Brush.linearGradient(listOf(Color(0xFF000000), Color(0xFF061225), Color(0xFF00303F)))
    }
}

@Composable
fun GamerTheme(animationsEnabled: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAnimationsEnabled provides animationsEnabled) {
        MaterialTheme(
            colorScheme = GamerDarkScheme,
            shapes = GamerShapes,
            content = content
        )
    }
}
