package com.keygrid.ime.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Keygrid tokens: flat carbon ground, crisp ink, hairline rules, zero radius. */
object Kg {
    val background = Color(0xFF141314)
    val surfaceLowest = Color(0xFF0E0E0E)
    val surfaceLow = Color(0xFF1C1B1C)
    val surface = Color(0xFF201F20)
    val surfaceHigh = Color(0xFF2A2A2A)
    val onSurface = Color(0xFFE5E2E2)
    val onSurfaceVariant = Color(0xFF919095)
    val outline = Color(0xFF77767C)
    val outlineVariant = Color(0xFF47464B)
    val inverseSurface = Color(0xFFE5E2E2)
    val inverseOnSurface = Color(0xFF141314)
    val error = Color(0xFFFFB4AB)

    val mono = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
    val monoSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.6.sp,
    )
    val title = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
    )
    val headline = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Medium,
    )
    val body = TextStyle(fontSize = 14.sp, lineHeight = 20.sp)
    val bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp)
}

private val KgColorScheme = darkColorScheme(
    primary = Kg.onSurface,
    onPrimary = Kg.inverseOnSurface,
    secondary = Kg.onSurfaceVariant,
    onSecondary = Kg.inverseOnSurface,
    background = Kg.background,
    onBackground = Kg.onSurface,
    surface = Kg.background,
    onSurface = Kg.onSurface,
    surfaceVariant = Kg.surfaceLow,
    onSurfaceVariant = Kg.onSurfaceVariant,
    outline = Kg.outline,
    outlineVariant = Kg.outlineVariant,
    error = Kg.error,
)

private val KgShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp),
)

@Composable
fun KeygridTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KgColorScheme,
        shapes = KgShapes,
        typography = Typography(),
        content = content,
    )
}
