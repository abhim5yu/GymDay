package com.gymday.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Background = Color(0xFF0B0B0B)
val Surface = Color(0xFF161616)
val SurfaceAlt = Color(0xFF1F1F1F)
val Border = Color(0xFF2B2B2B)
val NeonLime = Color(0xFFC6FF3D)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFA0A0A0)

private val GymDayColors = darkColorScheme(
    background = Background,
    surface = Surface,
    primary = NeonLime,
    onPrimary = Color.Black,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    secondary = NeonLime
)

@Composable
fun GymDayTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GymDayColors, content = content)
}
