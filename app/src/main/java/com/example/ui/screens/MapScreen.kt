package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AvatarExpression
import com.example.model.Screen
import com.example.ui.GameUiState
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.TaniaAvatar
import com.example.ui.components.TopHudBar
import com.example.ui.components.kawaiiInteractive
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.CreamCard
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelPinkDark
import com.example.ui.theme.PastelPinkLight
import com.example.ui.theme.PeachLight
import com.example.ui.theme.PeachPastel
import com.example.ui.theme.SkyPastel
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftLavenderLight
import com.example.ui.theme.WarmBrown
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun MapScreen(
    state: GameUiState,
    onEnterLocation: (Screen) -> Unit,
    onBack: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val reducedMotion = LocalReducedMotion.current

    var enteringTarget by remember { mutableStateOf<Pair<Screen, String>?>(null) }
    LaunchedEffect(enteringTarget) {
        val target = enteringTarget
        if (target != null) {
            delay(if (reducedMotion) 80 else 420)
            enteringTarget = null
            onEnterLocation(target.first)
        }
    }

    val worldAnim = rememberInfiniteTransition(label = "world_map_live")
    val cloudOffset by worldAnim.animateFloat(
        initialValue = -0.2f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Restart),
        label = "cloud_drift"
    )
    val wavePhase by worldAnim.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "map_waves"
    )
    val pinBob by worldAnim.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "pin_bob"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_bg_map),
            contentDescription = "Mapa ilustrado del mundo de Tania",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x88FFF9F3), Color(0x11FFFFFF), Color(0x44FFF9F3))
                    )
                )
        )

        // Living Map Elements: Drifting clouds, swaying cherry petals & sparkling water ripples
        if (!reducedMotion) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Drifting pastel clouds
                listOf(0f, 0.45f, 0.8f).forEachIndexed { idx, shift ->
                    val cx = ((cloudOffset + shift) % 1.4f - 0.2f) * w
                    val cy = h * (0.14f + idx * 0.06f)
                    drawOval(Color(0x99FFFFFF), Offset(cx - 48f, cy - 16f), Size(96f, 34f))
                    drawCircle(Color(0xAAFFFFFF), 24f, Offset(cx - 18f, cy - 10f))
                    drawCircle(Color(0xAAFFFFFF), 28f, Offset(cx + 12f, cy - 12f))
                }

                // Swaying cherry blossom petals & flower sparkles
                for (i in 0..8) {
                    val px = w * (0.08f + i * 0.11f) + sin(wavePhase + i) * 14f
                    val py = h * (0.28f + (i % 3) * 0.19f) + sin(wavePhase * 0.7f + i * 1.4f) * 10f
                    drawCircle(
                        color = if (i % 2 == 0) Color(0xAAFFB7D5) else Color(0xAAFFE999),
                        radius = 6f,
                        center = Offset(px, py)
                    )
                }

                // Animated water sparkles along the southern beach
                for (s in 0..6) {
                    val wx = w * (0.12f + s * 0.13f) + sin(wavePhase + s) * 8f
                    val wy = h * 0.90f + sin(wavePhase * 1.3f + s * 0.8f) * 5f
                    drawOval(
                        color = Color(0xBBFFFFFF),
                        topLeft = Offset(wx, wy),
                        size = Size(26f, 6f)
                    )
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            TopHudBar(
                coins = state.progress.coins,
                level = state.progress.level,
                xp = state.progress.xp,
                musicEnabled = state.progress.musicEnabled,
                onToggleMusic = onToggleMusic,
                coinDeltaEvent = state.coinDeltaEvent,
                title = "Mapa de Tania 🗺️",
                onBack = onBack
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CreamCard.copy(alpha = 0.92f),
                border = BorderStroke(1.5.dp, PastelPink),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Toca un lugar para visitarlo ✨",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = WarmBrown,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val w = maxWidth
                val h = maxHeight
                val bobDp = if (reducedMotion) 0.dp else pinBob.dp

                MapBuildingPin(
                    title = "Tienda de Ropa",
                    emoji = "👗",
                    icon = Icons.Filled.Checkroom,
                    color = PastelPinkLight,
                    borderColor = PastelPinkDark,
                    onClick = { enteringTarget = Screen.CLOTHING_SHOP to "Tienda de Ropa 👗" },
                    modifier = Modifier
                        .offset(x = w * 0.06f, y = h * 0.08f + bobDp)
                        .testTag("map_clothing_shop")
                )

                MapBuildingPin(
                    title = "Cosméticos",
                    emoji = "💄",
                    icon = Icons.Filled.Brush,
                    color = PeachLight,
                    borderColor = PeachPastel,
                    onClick = { enteringTarget = Screen.MAKEUP_SHOP to "Tienda de Maquillaje 💄" },
                    modifier = Modifier
                        .offset(x = w * 0.52f, y = h * 0.14f - bobDp)
                        .testTag("map_makeup_shop")
                )

                MapBuildingPin(
                    title = "Gimnasio",
                    emoji = "🏋️",
                    icon = Icons.Filled.FitnessCenter,
                    color = SoftLavenderLight,
                    borderColor = SoftLavender,
                    onClick = { enteringTarget = Screen.GYM to "Gimnasio Fitness 🏋️" },
                    modifier = Modifier
                        .offset(x = w * 0.08f, y = h * 0.42f - bobDp)
                        .testTag("map_gym")
                )

                MapBuildingPin(
                    title = "Apple Store",
                    emoji = "🍎",
                    icon = Icons.Filled.PhoneIphone,
                    color = CreamCard,
                    borderColor = Color(0xFFB8C4D4),
                    onClick = { enteringTarget = Screen.APPLE_STORE to "Apple Store 🍎" },
                    modifier = Modifier
                        .offset(x = w * 0.53f, y = h * 0.47f + bobDp)
                        .testTag("map_apple_store")
                )

                MapBuildingPin(
                    title = "Playa Soleada",
                    emoji = "🏖️",
                    icon = Icons.Filled.BeachAccess,
                    color = SkyPastel,
                    borderColor = Color(0xFF42A5F5),
                    onClick = { enteringTarget = Screen.BEACH to "Playa Soleada 🏖️" },
                    modifier = Modifier
                        .offset(x = w * 0.27f, y = h * 0.74f + bobDp)
                        .testTag("map_beach")
                )
            }
        }

        // Building entrance transition overlay with walking Tania
        AnimatedVisibility(
            visible = enteringTarget != null,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.88f),
            exit = fadeOut(tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xBBFFF9F3)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = CreamCard,
                    border = BorderStroke(2.5.dp, PastelPink),
                    shadowElevation = 10.dp
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 20.dp)
                    ) {
                        TaniaAvatar(
                            appearance = state.appearance,
                            expression = AvatarExpression.WALKING,
                            modifier = Modifier.size(136.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Entrando a ${enteringTarget?.second.orEmpty()}...",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = WarmBrown
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MapBuildingPin(
    title: String,
    emoji: String,
    icon: ImageVector,
    color: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(24.dp),
        color = color.copy(alpha = 0.96f),
        border = BorderStroke(2.5.dp, borderColor),
        shadowElevation = 8.dp,
        modifier = modifier.kawaiiInteractive(interactionSource, hoverLiftDp = 5.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = CreamCard,
                border = BorderStroke(1.5.dp, borderColor),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = WarmBrown,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$emoji $title",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = WarmBrown,
                textAlign = TextAlign.Center
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ButterYellow,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    text = "Entrar →",
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmBrown,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}
