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
    background = Color(0xFF17181B),
    surface = Color(0xFF202226),
    surfaceVariant = Color(0xFF282B30),
    outline = Color(0xFF3A3E44),
    primary = Color(0xFFB9F229),
    onPrimary = Color(0xFF13210A),
    onPrimaryContainer = Color(0xFFD8F7A0),
    primaryContainer = Color(0xFF2B3A12),
    secondary = Color(0xFF8FE3C0),
    onSecondary = Color(0xFF073226),
    error = Color(0xFFFF8A80),
    onBackground = Color(0xFFF3F1EA),
    onSurface = Color(0xFFF3F1EA),
    onSurfaceVariant = Color(0xFFA8A79E)
)

private val LightColors = lightColorScheme(
    background = Color(0xFFFAF8F3),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF0EEE6),
    outline = Color(0xFFE2DFD4),
    primary = Color(0xFF8FBF1E),
    onPrimary = Color(0xFF0F1A07),
    primaryContainer = Color(0xFFE2F5AE),
    onPrimaryContainer = Color(0xFF1F2E0A),
    secondary = Color(0xFF4FA585),
    onSecondary = Color.White,
    error = Color(0xFFB3261E),
    onBackground = Color(0xFF20211D),
    onSurface = Color(0xFF20211D),
    onSurfaceVariant = Color(0xFF6B6A61)
)

private val GymDayTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 34.sp, letterSpacing = (-1.1).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 29.sp, letterSpacing = (-0.7).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 23.sp, letterSpacing = (-0.4).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 0.5.sp)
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
val OnLime: Color @Composable get() = MaterialTheme.colorScheme.onPrimary
val LimeDeep: Color @Composable get() = MaterialTheme.colorScheme.secondary
val TextPrimary: Color @Composable get() = MaterialTheme.colorScheme.onBackground
val TextSecondary: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
val DangerRed: Color @Composable get() = MaterialTheme.colorScheme.error
val AccentBrush: Brush @Composable get() = SolidColor(NeonLime)
val CardBrush: Brush @Composable get() = SolidColor(Surface)

// Restrained secondary accents for categorical variety (stat tiles, category tags) —
// used sparingly alongside the single Neon Lime primary accent, never as a primary CTA color.
val Mint: Color @Composable get() = if (androidx.compose.foundation.isSystemInDarkTheme()) Color(0xFF8FE3C0) else Color(0xFF3E8F72)
val Lavender: Color @Composable get() = if (androidx.compose.foundation.isSystemInDarkTheme()) Color(0xFFC9BFFF) else Color(0xFF7A6FD1)
val Peach: Color @Composable get() = if (androidx.compose.foundation.isSystemInDarkTheme()) Color(0xFFFFC9A6) else Color(0xFFD1793F)
val SkyBlue: Color @Composable get() = if (androidx.compose.foundation.isSystemInDarkTheme()) Color(0xFFA9D8FF) else Color(0xFF3B7FBF)
