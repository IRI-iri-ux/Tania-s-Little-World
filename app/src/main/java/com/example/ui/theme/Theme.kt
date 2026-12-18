package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KawaiiLightColorScheme = lightColorScheme(
    primary = PastelPinkDark,
    onPrimary = Color.White,
    primaryContainer = PastelPinkLight,
    onPrimaryContainer = WarmBrown,
    secondary = SoftLavenderDark,
    onSecondary = Color.White,
    secondaryContainer = SoftLavenderLight,
    onSecondaryContainer = WarmBrown,
    tertiary = PeachPastel,
    onTertiary = WarmBrown,
    tertiaryContainer = PeachLight,
    onTertiaryContainer = WarmBrown,
    background = CreamBackground,
    onBackground = WarmBrown,
    surface = CreamCard,
    onSurface = WarmBrown,
    surfaceVariant = WarmSurface,
    onSurfaceVariant = WarmBrownMedium,
    outline = WarmBrownLight
)

val KawaiiShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun TaniasLittleWorldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = KawaiiLightColorScheme,
        typography = Typography,
        shapes = KawaiiShapes,
        content = content
    )
}
