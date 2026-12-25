package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LoopColorScheme = darkColorScheme(
    primary = LoopRose,
    onPrimary = LoopIvory,
    primaryContainer = LoopSurfaceHigh,
    onPrimaryContainer = LoopRose,
    secondary = LoopCyan,
    onSecondary = LoopVoid,
    secondaryContainer = LoopSurfaceHigh,
    onSecondaryContainer = LoopCyan,
    tertiary = LoopGold,
    onTertiary = LoopVoid,
    background = LoopVoid,
    onBackground = LoopIvory,
    surface = LoopSurface,
    onSurface = LoopIvory,
    surfaceVariant = LoopSurfaceHigh,
    onSurfaceVariant = LoopMist,
    outline = LoopOutline,
)

private val LoopShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SundriftTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LoopColorScheme,
        typography = SundriftTypography,
        shapes = LoopShapes,
        content = content,
    )
}
