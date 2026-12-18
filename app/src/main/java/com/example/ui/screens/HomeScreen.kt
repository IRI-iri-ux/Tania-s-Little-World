package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ShoppingBag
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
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
import com.example.model.Screen
import com.example.ui.GameUiState
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.TaniaAvatar
import com.example.ui.components.TaniaSpeechBubble
import com.example.ui.components.TopHudBar
import com.example.ui.components.kawaiiInteractive
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.CreamCard
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelPinkDark
import com.example.ui.theme.PastelPinkLight
import com.example.ui.theme.PeachLight
import com.example.ui.theme.PeachPastel
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftLavenderLight
import com.example.ui.theme.WarmBrown
import kotlin.math.sin

@Composable
fun HomeScreen(
    state: GameUiState,
    onNavigate: (Screen) -> Unit,
    onTapTania: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    val ambientTransition = rememberInfiniteTransition(label = "home_ambient")
    val floatPhase by ambientTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
        label = "ambient_phase"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_bg_home),
            contentDescription = "Habitación acogedora de Tania",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.75f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xBBFFF9F3),
                            Color(0x44FFF9F3),
                            Color(0xCCFFEAF2)
                        )
                    )
                )
        )

        // Subtle floating ambient light motes
        if (!reducedMotion) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                for (i in 0..7) {
                    val x = w * (0.12f + i * 0.11f) + sin(floatPhase + i) * 18f
                    val y = h * (0.18f + (i % 4) * 0.14f) - sin(floatPhase * 0.8f + i * 1.3f) * 16f
                    drawCircle(
                        color = Color(0x55FFE8A3),
                        radius = (5 + (i % 3) * 3).toFloat(),
                        center = Offset(x, y)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.Center)
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopHudBar(
                coins = state.progress.coins,
                level = state.progress.level,
                xp = state.progress.xp,
                musicEnabled = state.progress.musicEnabled,
                onToggleMusic = onToggleMusic,
                coinDeltaEvent = state.coinDeltaEvent
            )

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = CreamCard.copy(alpha = 0.94f),
                border = BorderStroke(2.dp, PastelPink),
                shadowElevation = 6.dp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Tania's Little World",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PastelPinkDark,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Tu pequeño mundo kawaii ✨",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmBrown
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier.height(48.dp),
                contentAlignment = Alignment.Center
            ) {
                TaniaSpeechBubble(message = state.speechBubble)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onTapTania
                    )
                    .testTag("tania_home_avatar"),
                contentAlignment = Alignment.Center
            ) {
                TaniaAvatar(
                    appearance = state.appearance,
                    expression = state.avatarExpression,
                    dressUpBounceTrigger = state.dressUpBounceTrigger,
                    modifier = Modifier
                        .fillMaxWidth(0.74f)
                        .height(290.dp)
                )
            }

            AnimatedVisibility(
                visible = entered,
                enter = fadeIn(tween(320)) + slideInVertically(
                    initialOffsetY = { if (reducedMotion) 0 else 28 },
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 320f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KawaiiMenuButton(
                            title = "Vestidor 👗",
                            subtitle = "Ropa y estilo",
                            icon = Icons.Filled.Checkroom,
                            containerColor = PastelPinkLight,
                            borderColor = PastelPink,
                            onClick = { onNavigate(Screen.WARDROBE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("menu_vestidor")
                        )
                        KawaiiMenuButton(
                            title = "Maquillaje 💄",
                            subtitle = "Rostro y brillo",
                            icon = Icons.Filled.Brush,
                            containerColor = PeachLight,
                            borderColor = PeachPastel,
                            onClick = { onNavigate(Screen.MAKEUP_STUDIO) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("menu_maquillaje")
                        )
                    }

                    KawaiiMenuButton(
                        title = "Explorar mapa 🗺️",
                        subtitle = "Tiendas, Gimnasio, Apple Store y Playa",
                        icon = Icons.Filled.Map,
                        containerColor = ButterYellow,
                        borderColor = Color(0xFFF3C64E),
                        onClick = { onNavigate(Screen.MAP) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("menu_mapa")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KawaiiMenuButton(
                            title = "Mi colección 🛍️",
                            subtitle = "Tus cosas y looks",
                            icon = Icons.Filled.ShoppingBag,
                            containerColor = SoftLavenderLight,
                            borderColor = SoftLavender,
                            onClick = { onNavigate(Screen.COLLECTION) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("menu_coleccion")
                        )
                        KawaiiMenuButton(
                            title = "Mi perfil 💗",
                            subtitle = "Nivel y logros",
                            icon = Icons.Filled.Favorite,
                            containerColor = Color(0xFFFFE3EC),
                            borderColor = PastelPink,
                            onClick = { onNavigate(Screen.PROFILE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("menu_perfil")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KawaiiMenuButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(22.dp),
        color = containerColor.copy(alpha = 0.96f),
        border = BorderStroke(2.dp, borderColor),
        shadowElevation = 5.dp,
        modifier = modifier.kawaiiInteractive(interactionSource, hoverLiftDp = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CreamCard,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = WarmBrown,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = WarmBrown
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmBrown.copy(alpha = 0.78f),
                    maxLines = 1
                )
            }
        }
    }
}
