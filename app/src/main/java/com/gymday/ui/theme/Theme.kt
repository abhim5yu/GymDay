package com.gymday.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val DarkColors = darkColorScheme(
    background = Color(0xFF10120F),
    surface = Color(0xFF191C17),
    surfaceVariant = Color(0xFF242820),
    outline = Color(0xFF343A30),
    primary = Color(0xFFD4FF63),
    onPrimary = Color(0xFF171B10),
    onBackground = Color(0xFFF3F5EF),
    onSurface = Color(0xFFF3F5EF),
    secondary = Color(0xFFB8D98B),
    onSurfaceVariant = Color(0xFFB7BDB0)
)

private val LightColors = lightColorScheme(
    background = Color(0xFFF5F6F1),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFE9ECE4),
    outline = Color(0xFFD8DDD1),
    primary = Color(0xFF547B16),
    onPrimary = Color.White,
    onBackground = Color(0xFF20241C),
    onSurface = Color(0xFF20241C),
    secondary = Color(0xFF526B35),
    onSurfaceVariant = Color(0xFF62695B)
)

private val GymDayTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 34.sp, letterSpacing = (-1.2).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 24.sp, letterSpacing = (-0.5).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
)

@Composable
fun GymDayTheme(themeMode: String = "system", content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> androidx.compose.foundation.isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = GymDayTypography,
        content = content
    )
}

val Background: Color @Composable get() = MaterialTheme.colorScheme.background
val Surface: Color @Composable get() = MaterialTheme.colorScheme.surface
val SurfaceAlt: Color @Composable get() = MaterialTheme.colorScheme.surfaceVariant
val Border: Color @Composable get() = MaterialTheme.colorScheme.outline
val NeonLime: Color @Composable get() = MaterialTheme.colorScheme.primary
val LimeDeep: Color @Composable get() = MaterialTheme.colorScheme.secondary
val TextPrimary: Color @Composable get() = MaterialTheme.colorScheme.onBackground
val TextSecondary: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
val AccentBrush: Brush @Composable get() = SolidColor(NeonLime)
val CardBrush: Brush @Composable get() = SolidColor(Surface)
