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
    background = Color(0xFF141311),
    surface = Color(0xFF1D1B19),
    surfaceVariant = Color(0xFF2A2623),
    outline = Color(0xFF49413D),
    primary = Color(0xFFFFB4A5),
    onPrimary = Color(0xFF5F160C),
    onPrimaryContainer = Color(0xFFFFDAD3),
    primaryContainer = Color(0xFF812B1D),
    secondary = Color(0xFFD5C2B9),
    onSecondary = Color(0xFF392E29),
    onBackground = Color(0xFFECE1DC),
    onSurface = Color(0xFFECE1DC),
    onSurfaceVariant = Color(0xFFD0BFB8)
)

private val LightColors = lightColorScheme(
    background = Color(0xFFF7F5F2),
    surface = Color(0xFFFFFBF8),
    surfaceVariant = Color(0xFFF0EAE5),
    outline = Color(0xFFDED3CC),
    primary = Color(0xFFB43F2C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD3),
    onPrimaryContainer = Color(0xFF410900),
    secondary = Color(0xFF75574E),
    onSecondary = Color.White,
    onBackground = Color(0xFF211A17),
    onSurface = Color(0xFF211A17),
    onSurfaceVariant = Color(0xFF665A55)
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
val LimeDeep: Color @Composable get() = MaterialTheme.colorScheme.secondary
val TextPrimary: Color @Composable get() = MaterialTheme.colorScheme.onBackground
val TextSecondary: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
val AccentBrush: Brush @Composable get() = SolidColor(NeonLime)
val CardBrush: Brush @Composable get() = SolidColor(Surface)
