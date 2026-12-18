package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CatalogData
import com.example.model.MakeupCategory
import com.example.model.MakeupItem
import com.example.ui.GameUiState
import com.example.ui.components.KawaiiGradientBackdrop
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.MakeupItemPreview
import com.example.ui.components.TaniaAvatar
import com.example.ui.components.TaniaSpeechBubble
import com.example.ui.components.TopHudBar
import com.example.ui.components.kawaiiInteractive
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelPinkDark
import com.example.ui.theme.PastelPinkLight
import com.example.ui.theme.PeachLight
import com.example.ui.theme.PeachPastel
import com.example.ui.theme.WarmBrown
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MakeupStudioScreen(
    state: GameUiState,
    onSelectMakeup: (MakeupItem) -> Unit,
    onSaveMakeup: () -> Unit,
    onGoToMakeupShop: () -> Unit,
    onBack: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val reducedMotion = LocalReducedMotion.current
    var selectedCategory by remember { mutableStateOf(MakeupCategory.EYESHADOW) }

    val itemsInCategory = remember(selectedCategory) {
        CatalogData.makeupItems.filter { it.category == selectedCategory }
    }

    val shimmerAnim = remember { Animatable(1f) }
    LaunchedEffect(state.dressUpBounceTrigger) {
        if (state.dressUpBounceTrigger > 0 && !reducedMotion) {
            shimmerAnim.snapTo(0f)
            shimmerAnim.animateTo(1f, tween(600))
        }
    }

    KawaiiGradientBackdrop(
        colors = listOf(Color(0xFFFFE5EE), PeachLight, CreamBackground),
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopHudBar(
                coins = state.progress.coins,
                level = state.progress.level,
                xp = state.progress.xp,
                musicEnabled = state.progress.musicEnabled,
                onToggleMusic = onToggleMusic,
                coinDeltaEvent = state.coinDeltaEvent,
                title = "Estudio de Maquillaje 💄",
                onBack = onBack
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.48f),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = CreamCard.copy(alpha = 0.85f),
                    border = BorderStroke(2.dp, PeachPastel),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        TaniaAvatar(
                            appearance = state.appearance,
                            faceZoom = true,
                            expression = state.avatarExpression,
                            dressUpBounceTrigger = state.dressUpBounceTrigger,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (!reducedMotion && shimmerAnim.value < 1f) {
                            val p = shimmerAnim.value
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width * 0.5f
                                val cy = size.height * 0.48f
                                for (i in 0..7) {
                                    val a = (2 * Math.PI * i / 8).toFloat()
                                    val r = (0.16f + p * 0.16f) * size.minDimension
                                    drawCircle(
                                        color = Color(0xFFFF88B5).copy(alpha = (1f - p) * 0.8f),
                                        radius = 6f,
                                        center = Offset(cx + cos(a) * r, cy + sin(a) * r)
                                    )
                                }
                            }
                        }
                        TaniaSpeechBubble(
                            message = state.speechBubble,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 6.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val saveInteraction = remember { MutableInteractionSource() }
                Button(
                    onClick = onSaveMakeup,
                    interactionSource = saveInteraction,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PastelPinkDark),
                    modifier = Modifier
                        .weight(1f)
                        .kawaiiInteractive(saveInteraction)
                        .testTag("save_makeup_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Guardar maquillaje")
                }

                val shopInteraction = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = onGoToMakeupShop,
                    interactionSource = shopInteraction,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, PeachPastel),
                    modifier = Modifier.kawaiiInteractive(shopInteraction)
                ) {
                    Icon(Icons.Filled.Storefront, contentDescription = null, tint = WarmBrown, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cosméticos", color = WarmBrown)
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                items(MakeupCategory.entries) { cat ->
                    val selected = cat == selectedCategory
                    val tabInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = { selectedCategory = cat },
                        interactionSource = tabInteraction,
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) PastelPinkDark else CreamCard,
                        border = BorderStroke(1.5.dp, if (selected) PastelPinkDark else PastelPink),
                        modifier = Modifier.kawaiiInteractive(tabInteraction)
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else WarmBrown,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = CreamCard,
                border = BorderStroke(1.5.dp, PastelPinkLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.52f)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 106.dp),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(itemsInCategory) { item ->
                        val owned = state.ownedIds.contains(item.id)
                        val equipped = when (item.category) {
                            MakeupCategory.EYESHADOW -> state.appearance.eyeshadowId == item.id
                            MakeupCategory.BLUSH -> state.appearance.blushId == item.id
                            MakeupCategory.EYELASHES -> state.appearance.eyelashesId == item.id
                            MakeupCategory.LIPSTICK -> state.appearance.lipstickId == item.id
                        }
                        val itemInteraction = remember { MutableInteractionSource() }

                        Surface(
                            onClick = { onSelectMakeup(item) },
                            interactionSource = itemInteraction,
                            shape = RoundedCornerShape(18.dp),
                            color = if (equipped) PastelPinkLight else CreamBackground,
                            border = BorderStroke(
                                width = if (equipped) 2.dp else 1.2.dp,
                                color = if (equipped) PastelPinkDark else PeachPastel
                            ),
                            modifier = Modifier.kawaiiInteractive(itemInteraction, hoverLiftDp = 3.dp)
                        ) {
                            Box(modifier = Modifier.padding(10.dp)) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    MakeupItemPreview(item = item)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .background(item.color, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmBrown,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!owned) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Surface(shape = RoundedCornerShape(10.dp), color = ButterYellow) {
                                            Text(
                                                text = "🔒 ${item.price} 🪙",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = WarmBrown,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                if (equipped) {
                                    Surface(
                                        shape = CircleShape,
                                        color = PastelPinkDark,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .align(Alignment.TopEnd)
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = "Aplicado", tint = Color.White, modifier = Modifier.padding(3.dp))
                                    }
                                } else if (!owned) {
                                    Icon(
                                        Icons.Filled.Lock,
                                        contentDescription = "Bloqueado",
                                        tint = WarmBrown.copy(alpha = 0.5f),
                                        modifier = Modifier
                                            .size(16.dp)
                                            .align(Alignment.TopEnd)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
