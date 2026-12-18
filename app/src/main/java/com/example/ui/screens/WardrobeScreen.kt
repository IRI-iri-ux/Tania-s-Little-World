package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AccessoryItem
import com.example.model.CatalogData
import com.example.model.HairColor
import com.example.model.HairStyle
import com.example.model.Screen
import com.example.model.WardrobeCategory
import com.example.ui.GameUiState
import com.example.ui.components.AccessoryItemPreview
import com.example.ui.components.BottomItemPreview
import com.example.ui.components.HairStylePreview
import com.example.ui.components.KawaiiGradientBackdrop
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.ShoeItemPreview
import com.example.ui.components.TaniaAvatar
import com.example.ui.components.TaniaSpeechBubble
import com.example.ui.components.TopHudBar
import com.example.ui.components.TopItemPreview
import com.example.ui.components.kawaiiInteractive
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelPinkDark
import com.example.ui.theme.PastelPinkLight
import com.example.ui.theme.SoftLavenderLight
import com.example.ui.theme.WarmBrown
import com.example.ui.theme.WarmBrownLight
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WardrobeScreen(
    state: GameUiState,
    onSelectHairStyle: (HairStyle) -> Unit,
    onSelectHairColor: (HairColor) -> Unit,
    onSelectTop: (String) -> Unit,
    onSelectBottom: (String) -> Unit,
    onSelectShoes: (String) -> Unit,
    onToggleAccessory: (AccessoryItem) -> Unit,
    onSaveOutfit: () -> Unit,
    onGoToShop: (Screen) -> Unit,
    onBack: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val reducedMotion = LocalReducedMotion.current
    var selectedCategory by remember { mutableStateOf(WardrobeCategory.HAIR) }
    var showSavedBadge by remember { mutableStateOf(false) }

    val sparkleAnim = remember { Animatable(1f) }
    LaunchedEffect(state.dressUpBounceTrigger) {
        if (state.dressUpBounceTrigger > 0 && !reducedMotion) {
            sparkleAnim.snapTo(0f)
            sparkleAnim.animateTo(1f, tween(620))
        }
    }

    LaunchedEffect(showSavedBadge) {
        if (showSavedBadge) {
            delay(1500)
            showSavedBadge = false
        }
    }

    KawaiiGradientBackdrop(
        colors = listOf(Color(0xFFFFEDF4), CreamBackground, Color(0xFFFFF0E4)),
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
                title = "Vestidor de Tania 👗",
                onBack = onBack
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.46f),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = CreamCard.copy(alpha = 0.72f),
                    border = BorderStroke(2.dp, PastelPinkLight),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        TaniaAvatar(
                            appearance = state.appearance,
                            expression = state.avatarExpression,
                            dressUpBounceTrigger = state.dressUpBounceTrigger,
                            modifier = Modifier
                                .fillMaxWidth(0.75f)
                                .fillMaxSize()
                                .padding(vertical = 4.dp)
                        )
                        if (!reducedMotion && sparkleAnim.value < 1f) {
                            val p = sparkleAnim.value
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width * 0.5f
                                val cy = size.height * 0.55f
                                for (i in 0..9) {
                                    val angle = (2 * Math.PI * i / 10).toFloat()
                                    val r = (0.14f + p * 0.22f) * size.minDimension
                                    drawCircle(
                                        color = Color(0xFFFFD54F).copy(alpha = (1f - p) * 0.9f),
                                        radius = 7f,
                                        center = Offset(cx + cos(angle) * r, cy + sin(angle) * r)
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
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showSavedBadge,
                            enter = fadeIn() + scaleIn(initialScale = 0.8f),
                            exit = fadeOut() + scaleOut(targetScale = 0.8f),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = PastelPinkDark,
                                shadowElevation = 6.dp
                            ) {
                                Text(
                                    text = "✨ ¡Conjunto guardado! +10 XP ✨",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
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
                    onClick = {
                        onSaveOutfit()
                        showSavedBadge = true
                    },
                    interactionSource = saveInteraction,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PastelPinkDark),
                    modifier = Modifier
                        .weight(1f)
                        .kawaiiInteractive(saveInteraction)
                        .testTag("save_outfit_button")
                ) {
                    Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Guardar conjunto")
                }

                val shopInteraction = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = {
                        if (selectedCategory == WardrobeCategory.ACCESSORIES) {
                            onGoToShop(Screen.APPLE_STORE)
                        } else {
                            onGoToShop(Screen.CLOTHING_SHOP)
                        }
                    },
                    interactionSource = shopInteraction,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, PastelPink),
                    modifier = Modifier
                        .kawaiiInteractive(shopInteraction)
                        .testTag("wardrobe_to_shop_button")
                ) {
                    Icon(Icons.Filled.Storefront, contentDescription = null, tint = WarmBrown, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tienda", color = WarmBrown)
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                items(WardrobeCategory.entries) { cat ->
                    val selected = cat == selectedCategory
                    val tabInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = { selectedCategory = cat },
                        interactionSource = tabInteraction,
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) PastelPinkDark else CreamCard,
                        border = BorderStroke(1.5.dp, if (selected) PastelPinkDark else PastelPink),
                        modifier = Modifier
                            .kawaiiInteractive(tabInteraction)
                            .testTag("wardrobe_tab_${cat.name}")
                    ) {
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else WarmBrown,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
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
                    .weight(0.54f)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (selectedCategory == WardrobeCategory.HAIR) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(HairColor.entries) { colorOpt ->
                                val isCurrent = state.appearance.hairColor == colorOpt
                                val swatchInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { onSelectHairColor(colorOpt) },
                                    interactionSource = swatchInteraction,
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isCurrent) PastelPinkLight else CreamBackground,
                                    border = BorderStroke(
                                        width = if (isCurrent) 2.dp else 1.dp,
                                        color = if (isCurrent) PastelPinkDark else WarmBrownLight
                                    ),
                                    modifier = Modifier.kawaiiInteractive(swatchInteraction)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .background(
                                                    Brush.linearGradient(listOf(colorOpt.highlightColor, colorOpt.baseColor)),
                                                    CircleShape
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = colorOpt.displayName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmBrown
                                        )
                                    }
                                }
                            }
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 102.dp),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        when (selectedCategory) {
                            WardrobeCategory.HAIR -> {
                                items(HairStyle.entries) { style ->
                                    val owned = state.ownedIds.contains("hair_${style.name}")
                                    val equipped = state.appearance.hairStyle == style
                                    WardrobeGridCard(
                                        name = style.displayName,
                                        owned = owned,
                                        equipped = equipped,
                                        price = style.price,
                                        onClick = { onSelectHairStyle(style) }
                                    ) {
                                        HairStylePreview(style = style, hairColor = state.appearance.hairColor)
                                    }
                                }
                            }
                            WardrobeCategory.TOPS -> {
                                items(CatalogData.tops) { top ->
                                    val owned = state.ownedIds.contains(top.id)
                                    val equipped = state.appearance.topId == top.id
                                    WardrobeGridCard(
                                        name = top.name,
                                        owned = owned,
                                        equipped = equipped,
                                        price = top.price,
                                        onClick = { onSelectTop(top.id) }
                                    ) { TopItemPreview(item = top) }
                                }
                            }
                            WardrobeCategory.BOTTOMS -> {
                                items(CatalogData.bottoms) { bot ->
                                    val owned = state.ownedIds.contains(bot.id)
                                    val equipped = state.appearance.bottomId == bot.id
                                    WardrobeGridCard(
                                        name = bot.name,
                                        owned = owned,
                                        equipped = equipped,
                                        price = bot.price,
                                        onClick = { onSelectBottom(bot.id) }
                                    ) { BottomItemPreview(item = bot) }
                                }
                            }
                            WardrobeCategory.SHOES -> {
                                items(CatalogData.shoes) { shoe ->
                                    val owned = state.ownedIds.contains(shoe.id)
                                    val equipped = state.appearance.shoesId == shoe.id
                                    WardrobeGridCard(
                                        name = shoe.name,
                                        owned = owned,
                                        equipped = equipped,
                                        price = shoe.price,
                                        onClick = { onSelectShoes(shoe.id) }
                                    ) { ShoeItemPreview(item = shoe) }
                                }
                            }
                            WardrobeCategory.ACCESSORIES -> {
                                items(CatalogData.accessories) { acc ->
                                    val owned = state.ownedIds.contains(acc.id)
                                    val equipped = acc.id == state.appearance.eyewearAudioId ||
                                        acc.id == state.appearance.techHandId ||
                                        acc.id == state.appearance.jewelryId ||
                                        acc.id == state.appearance.bagId
                                    WardrobeGridCard(
                                        name = acc.name,
                                        owned = owned,
                                        equipped = equipped,
                                        price = acc.price,
                                        onClick = { onToggleAccessory(acc) }
                                    ) { AccessoryItemPreview(item = acc) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WardrobeGridCard(
    name: String,
    owned: Boolean,
    equipped: Boolean,
    price: Int,
    onClick: () -> Unit,
    preview: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = when {
            equipped -> PastelPinkLight
            owned -> CreamBackground
            else -> SoftLavenderLight.copy(alpha = 0.55f)
        },
        border = BorderStroke(
            width = if (equipped) 2.dp else 1.2.dp,
            color = if (equipped) PastelPinkDark else PastelPink.copy(alpha = 0.6f)
        ),
        modifier = Modifier.kawaiiInteractive(interactionSource, hoverLiftDp = 3.dp)
    ) {
        Box(modifier = Modifier.padding(8.dp)) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(contentAlignment = Alignment.Center) { preview() }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelSmall,
                    color = WarmBrown,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!owned && price > 0) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(shape = RoundedCornerShape(10.dp), color = ButterYellow) {
                        Text(
                            text = "🔒 $price 🪙",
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
                    Icon(Icons.Filled.Check, contentDescription = "Puesto", tint = Color.White, modifier = Modifier.padding(3.dp))
                }
            } else if (!owned) {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = "Bloqueado",
                    tint = WarmBrown.copy(alpha = 0.55f),
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.TopEnd)
                )
            }
        }
    }
}
