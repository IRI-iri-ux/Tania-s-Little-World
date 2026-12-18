package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.CoinDeltaEvent
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.ButterYellowDeep
import com.example.ui.theme.CreamCard
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelPinkDark
import com.example.ui.theme.PastelPinkLight
import com.example.ui.theme.SoftLavenderLight
import com.example.ui.theme.WarmBrown
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TopHudBar(
    coins: Int,
    level: Int,
    xp: Int,
    musicEnabled: Boolean,
    onToggleMusic: () -> Unit,
    coinDeltaEvent: CoinDeltaEvent? = null,
    title: String? = null,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val xpNeeded = level * 100
    val targetXpFraction = (xp.toFloat() / xpNeeded.toFloat()).coerceIn(0f, 1f)
    val animatedXp by animateFloatAsState(
        targetValue = targetXpFraction,
        animationSpec = tween(if (reducedMotion) 0 else 450),
        label = "xp_bar"
    )
    val animatedCoins by animateIntAsState(
        targetValue = coins,
        animationSpec = tween(if (reducedMotion) 0 else 500),
        label = "coin_counter"
    )

    var visibleDelta by remember { mutableStateOf<CoinDeltaEvent?>(null) }
    LaunchedEffect(coinDeltaEvent?.id) {
        if (coinDeltaEvent != null) {
            visibleDelta = coinDeltaEvent
            delay(1300)
            visibleDelta = null
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (onBack != null) {
            val backInteraction = remember { MutableInteractionSource() }
            Surface(
                shape = CircleShape,
                color = CreamCard.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, PastelPink),
                shadowElevation = 4.dp,
                modifier = Modifier.kawaiiInteractive(backInteraction)
            ) {
                IconButton(
                    onClick = onBack,
                    interactionSource = backInteraction,
                    modifier = Modifier.testTag("back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver atrás",
                        tint = WarmBrown
                    )
                }
            }
        }

        if (title != null) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CreamCard.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, PastelPinkLight),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(horizontal = 6.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        } else {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CreamCard.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, SoftLavenderLight),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Nivel",
                        tint = ButterYellowDeep,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "Nv. $level",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmBrown
                        )
                        LinearProgressIndicator(
                            progress = { animatedXp },
                            modifier = Modifier
                                .width(56.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = PastelPinkDark,
                            trackColor = PastelPinkLight
                        )
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(contentAlignment = Alignment.TopCenter) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ButterYellow.copy(alpha = 0.95f),
                    border = BorderStroke(1.5.dp, ButterYellowDeep),
                    shadowElevation = 4.dp,
                    modifier = Modifier.testTag("coins_indicator")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MonetizationOn,
                            contentDescription = "Monedas",
                            tint = Color(0xFFD98A00),
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$animatedCoins",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = WarmBrown
                        )
                    }
                }

                // Floating + / - coin delta badge
                androidx.compose.animation.AnimatedVisibility(
                    visible = visibleDelta != null,
                    enter = fadeIn() + slideInVertically { 16 },
                    exit = fadeOut() + slideOutVertically { -18 },
                    modifier = Modifier.offset(y = 32.dp)
                ) {
                    val delta = visibleDelta?.amount ?: 0
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (delta >= 0) Color(0xFF43A047) else PastelPinkDark,
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            text = if (delta >= 0) "+$delta 🪙" else "$delta 🪙",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            val musicInteraction = remember { MutableInteractionSource() }
            Surface(
                shape = CircleShape,
                color = if (musicEnabled) PastelPinkLight else CreamCard,
                border = BorderStroke(1.5.dp, PastelPink),
                shadowElevation = 4.dp,
                modifier = Modifier.kawaiiInteractive(musicInteraction)
            ) {
                IconButton(
                    onClick = onToggleMusic,
                    interactionSource = musicInteraction,
                    modifier = Modifier.testTag("music_toggle_button")
                ) {
                    Icon(
                        imageVector = if (musicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                        contentDescription = if (musicEnabled) "Silenciar música" else "Activar música",
                        tint = if (musicEnabled) PastelPinkDark else WarmBrown
                    )
                }
            }
        }
    }
}

@Composable
fun TaniaSpeechBubble(
    message: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.85f, animationSpec = spring(dampingRatio = 0.65f)),
        exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.88f),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CreamCard.copy(alpha = 0.96f),
            border = BorderStroke(2.dp, PastelPink),
            shadowElevation = 6.dp
        ) {
            Text(
                text = message.orEmpty(),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = WarmBrown,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
fun CelebrationBurstOverlay(
    burstTrigger: Int,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val progress = remember { Animatable(1f) }

    LaunchedEffect(burstTrigger) {
        if (burstTrigger > 0 && !reducedMotion) {
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(920, easing = LinearEasing))
        }
    }

    if (burstTrigger > 0 && !reducedMotion && progress.value < 1f) {
        val p = progress.value
        Canvas(modifier = modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.44f
            val count = 16
            for (i in 0 until count) {
                val angle = (2 * Math.PI * i / count).toFloat()
                val dist = p * size.minDimension * 0.36f
                val x = cx + cos(angle) * dist
                val y = cy + sin(angle) * dist - p * 52f
                val alpha = (1f - p).coerceIn(0f, 1f)
                val color = when (i % 4) {
                    0 -> Color(0xFFFF6FA5)
                    1 -> Color(0xFFFFD54F)
                    2 -> Color(0xFFC19EFF)
                    else -> Color(0xFF7BE0C3)
                }.copy(alpha = alpha)

                if (i % 2 == 0) {
                    val r = 10f + (1f - p) * 6f
                    val path = Path().apply {
                        moveTo(x, y + r * 0.7f)
                        cubicTo(x - r * 1.3f, y + r * 0.1f, x - r, y - r, x, y - r * 0.3f)
                        cubicTo(x + r, y - r, x + r * 1.3f, y + r * 0.1f, x, y + r * 0.7f)
                        close()
                    }
                    drawPath(path, color = color)
                } else {
                    // 4-point star sparkle
                    val sr = 11f + (1f - p) * 4f
                    val star = Path().apply {
                        moveTo(x, y - sr)
                        lineTo(x + sr * 0.35f, y - sr * 0.35f)
                        lineTo(x + sr, y)
                        lineTo(x + sr * 0.35f, y + sr * 0.35f)
                        lineTo(x, y + sr)
                        lineTo(x - sr * 0.35f, y + sr * 0.35f)
                        lineTo(x - sr, y)
                        lineTo(x - sr * 0.35f, y - sr * 0.35f)
                        close()
                    }
                    drawPath(star, color = color)
                }
            }
        }
    }
}

@Composable
fun KawaiiGradientBackdrop(
    colors: List<Color>,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors))
    ) {
        content()
    }
}
