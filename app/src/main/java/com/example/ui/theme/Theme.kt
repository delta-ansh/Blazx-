package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class NotebookColors(
    val bg: Color,
    val card: Color,
    val ink: Color,
    val muted: Color,
    val gridDot: Color,
    val shadow: Color,
    val physics: Color,
    val chemistry: Color,
    val maths: Color,
    val physicsSoft: Color,
    val chemistrySoft: Color,
    val mathsSoft: Color,
    val highlight: Color,
    val highlightInk: Color,
    val isDark: Boolean
)

val LightNotebookColors = NotebookColors(
    bg = LightBg,
    card = LightCard,
    ink = LightInk,
    muted = LightMuted,
    gridDot = LightGridDot,
    shadow = LightShadow,
    physics = LightPhysics,
    chemistry = LightChemistry,
    maths = LightMaths,
    physicsSoft = LightPhysicsSoft,
    chemistrySoft = LightChemistrySoft,
    mathsSoft = LightMathsSoft,
    highlight = HighlightYellow,
    highlightInk = HighlightTextInk,
    isDark = false
)

val DarkNotebookColors = NotebookColors(
    bg = DarkBg,
    card = DarkCard,
    ink = DarkInk,
    muted = DarkMuted,
    gridDot = DarkGridDot,
    shadow = DarkShadow,
    physics = DarkPhysics,
    chemistry = DarkChemistry,
    maths = DarkMaths,
    physicsSoft = DarkPhysicsSoft,
    chemistrySoft = DarkChemistrySoft,
    mathsSoft = DarkMathsSoft,
    highlight = HighlightYellow,
    highlightInk = HighlightTextInk,
    isDark = true
)

val LocalNotebookColors = staticCompositionLocalOf { LightNotebookColors }

private val LightColorScheme = lightColorScheme(
    primary = LightPhysics,
    onPrimary = Color.White,
    primaryContainer = LightPhysicsSoft,
    onPrimaryContainer = LightInk,
    secondary = LightChemistry,
    onSecondary = Color.White,
    secondaryContainer = LightChemistrySoft,
    onSecondaryContainer = LightInk,
    tertiary = LightMaths,
    onTertiary = Color.White,
    tertiaryContainer = LightMathsSoft,
    onTertiaryContainer = LightInk,
    background = LightBg,
    onBackground = LightInk,
    surface = LightCard,
    onSurface = LightInk,
    surfaceVariant = LightBg,
    onSurfaceVariant = LightMuted,
    outline = LightInk,
    outlineVariant = LightGridDot
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPhysics,
    onPrimary = DarkBg,
    primaryContainer = DarkPhysicsSoft,
    onPrimaryContainer = DarkInk,
    secondary = DarkChemistry,
    onSecondary = DarkBg,
    secondaryContainer = DarkChemistrySoft,
    onSecondaryContainer = DarkInk,
    tertiary = DarkMaths,
    onTertiary = DarkBg,
    tertiaryContainer = DarkMathsSoft,
    onTertiaryContainer = DarkInk,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkCard,
    onSurface = DarkInk,
    surfaceVariant = DarkBg,
    onSurfaceVariant = DarkMuted,
    outline = DarkInk,
    outlineVariant = DarkGridDot
)

val JeeShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun JeeCompanionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val notebookColors = if (darkTheme) DarkNotebookColors else LightNotebookColors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalNotebookColors provides notebookColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = JeeTypography,
            shapes = JeeShapes,
            content = content
        )
    }
}
