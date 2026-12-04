package com.sids.reminder.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Navy = Color(0xFF050B1A)
val NavySurface = Color(0xFF0A1530)
val NavyCard = Color(0xFF0F1D3F)
val NavyTrack = Color(0xFF1B2D55)
val Neon = Color(0xFF1EC8FF)
val NeonDeep = Color(0xFF0A6C94)
val Red = Color(0xFFFF3B55)
val TextDim = Color(0xFFA9B8D6)

private val Scheme = darkColorScheme(
    primary = Neon,
    onPrimary = Color(0xFF00212E),
    primaryContainer = NeonDeep,
    onPrimaryContainer = Color.White,
    secondary = Neon,
    onSecondary = Color(0xFF00212E),
    tertiary = Red,
    onTertiary = Color.White,
    error = Red,
    onError = Color.White,
    background = Navy,
    onBackground = Color.White,
    surface = NavySurface,
    onSurface = Color.White,
    surfaceVariant = NavyCard,
    onSurfaceVariant = TextDim,
    outline = Color(0xFF2F4A80),
    outlineVariant = Color(0xFF22386A)
)

private val AppTypography = Typography(
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun SidsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, typography = AppTypography, content = content)
}
