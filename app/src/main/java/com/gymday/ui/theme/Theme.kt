package com.gymday.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Background = Color(0xFF050505)
val Surface = Color(0xFF111111)
val SurfaceAlt = Color(0xFF1C1C1C)
val Border = Color(0xFF272727)
val NeonLime = Color(0xFFC6FF3D)
val LimeDeep = Color(0xFF8DE000)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFF9A9A9A)

val AccentBrush: Brush = Brush.horizontalGradient(listOf(NeonLime, LimeDeep))
val CardBrush: Brush = Brush.verticalGradient(listOf(Color(0xFF1C1C1C), Color(0xFF0D0D0D)))

private val GymDayColors = darkColorScheme(
    background = Background,
    surface = Surface,
    surfaceVariant = SurfaceAlt,
    outline = Border,
    primary = NeonLime,
    onPrimary = Color.Black,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    secondary = LimeDeep
)

private val GymDayTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.Black, fontSize = 36.sp, letterSpacing = (-1).sp),
    titleLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, letterSpacing = (-0.5).sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 17.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.4.sp)
)

@Composable
fun GymDayTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GymDayColors, typography = GymDayTypography, content = content)
}
