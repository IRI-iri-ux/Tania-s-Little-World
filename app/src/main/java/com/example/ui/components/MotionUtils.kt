package com.example.ui.components

import android.provider.Settings
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LocalReducedMotion = compositionLocalOf { false }

@Composable
fun rememberSystemReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
            )
            scale == 0f
        }.getOrDefault(false)
    }
}

/**
 * Adds subtle kawaii press-bounce and hover-lift micro-interactions to cards & buttons,
 * automatically respecting reduced-motion preferences.
 */
fun Modifier.kawaiiInteractive(
    interactionSource: MutableInteractionSource,
    hoverLiftDp: Dp = 4.dp,
    pressScale: Float = 0.96f
): Modifier = composed {
    val reducedMotion = LocalReducedMotion.current
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            reducedMotion -> 1f
            isPressed -> pressScale
            isHovered -> 1.02f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
        label = "kawaii_scale"
    )
    val liftY by animateDpAsState(
        targetValue = if (!reducedMotion && isHovered && !isPressed) -hoverLiftDp else 0.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 360f),
        label = "kawaii_lift"
    )

    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
        translationY = liftY.toPx()
    }
}
