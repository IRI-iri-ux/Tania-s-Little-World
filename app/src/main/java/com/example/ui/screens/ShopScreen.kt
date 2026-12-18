package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.hoverable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CatalogData
import com.example.model.HairStyle
import com.example.model.MakeupCategory
import com.example.model.Screen
import com.example.model.ShopOrigin
import com.example.ui.GameUiState
import com.example.ui.components.AccessoryItemPreview
import com.example.ui.components.BottomItemPreview
import com.example.ui.components.HairStylePreview
import com.example.ui.components.KawaiiGradientBackdrop
import com.example.ui.components.MakeupItemPreview
import com.example.ui.components.ShoeItemPreview
import com.example.ui.components.TaniaAvatar
import com.example.ui.components.TaniaSpeechBubble
import com.example.ui.components.TopHudBar
import com.example.ui.components.TopItemPreview
import com.example.ui.components.kawaiiInteractive
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.ButterYellowDeep
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.MintPastel
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelPinkDark
import com.example.ui.theme.PastelPinkLight
import com.example.ui.theme.PeachLight
import com.example.ui.theme.PeachPastel
import com.example.ui.theme.SoftLavenderLight
import com.example.ui.theme.WarmBrown

private enum class ClothingShopFilter(val label: String) {
    ALL("Todo"),
    TOPS("Camisetas"),
    BOTTOMS("Pantalones"),
    SHOES("Zapatos"),
    HAIR("Peinados"),
    ACCESSORIES("Accesorios")
}

@Composable
fun ShopScreen(
    shopScreen: Screen,
    state: GameUiState,
    onBuyItem: (id: String, name: String, category: String, price: Int) -> Unit,
    onBack: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var clothingFilter by remember { mutableStateOf(ClothingShopFilter.ALL) }
    var makeupFilter by remember { mutableStateOf<MakeupCategory?>(null) }

    val (title, subtitle, gradientColors) = when (shopScreen) {
        Screen.CLOTHING_SHOP -> Triple(
            "Tienda de Ropa 👗",
            "Moda kawaii, sudaderas, faldas y accesorios",
            listOf(PastelPinkLight, CreamBackground, PeachLight)
        )
        Screen.MAKEUP_SHOP -> Triple(
            "Tienda de Maquillaje 💄",
            "Sombras, rubores, pestañas y labiales mágicos",
            listOf(PeachLight, CreamBackground, PastelPinkLight)
        )
        else -> Triple(
            "Apple Store 🍎",
            "Tecnología pastel oficial para Tania",
            listOf(Color(0xFFF2F5FA), CreamBackground, SoftLavenderLight)
        )
    }

    KawaiiGradientBackdrop(colors = gradientColors, modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                TopHudBar(
                    coins = state.progress.coins,
                    level = state.progress.level,
                    xp = state.progress.xp,
                    musicEnabled = state.progress.musicEnabled,
                    onToggleMusic = onToggleMusic,
                    coinDeltaEvent = state.coinDeltaEvent,
                    title = title,
                    onBack = onBack
                )

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CreamCard.copy(alpha = 0.94f),
                    border = BorderStroke(1.5.dp, PastelPink),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TaniaAvatar(
                            appearance = state.appearance,
                            expression = state.avatarExpression,
                            dressUpBounceTrigger = state.dressUpBounceTrigger,
                            modifier = Modifier.size(68.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = WarmBrown)
                            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = WarmBrown.copy(alpha = 0.78f))
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    TaniaSpeechBubble(message = state.speechBubble)
                }

                when (shopScreen) {
                    Screen.CLOTHING_SHOP -> {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(ClothingShopFilter.entries) { filter ->
                                val selected = filter == clothingFilter
                                val chipInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { clothingFilter = filter },
                                    interactionSource = chipInteraction,
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) PastelPinkDark else CreamCard,
                                    border = BorderStroke(1.dp, PastelPink),
                                    modifier = Modifier.kawaiiInteractive(chipInteraction)
                                ) {
                                    Text(
                                        text = filter.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else WarmBrown,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                    Screen.MAKEUP_SHOP -> {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                val selected = makeupFilter == null
                                val chipInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { makeupFilter = null },
                                    interactionSource = chipInteraction,
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) PastelPinkDark else CreamCard,
                                    border = BorderStroke(1.dp, PeachPastel),
                                    modifier = Modifier.kawaiiInteractive(chipInteraction)
                                ) {
                                    Text(
                                        text = "Todo",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else WarmBrown,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                            items(MakeupCategory.entries) { cat ->
                                val selected = makeupFilter == cat
                                val chipInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { makeupFilter = cat },
                                    interactionSource = chipInteraction,
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) PastelPinkDark else CreamCard,
                                    border = BorderStroke(1.dp, PeachPastel),
                                    modifier = Modifier.kawaiiInteractive(chipInteraction)
                                ) {
                                    Text(
                                        text = cat.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else WarmBrown,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                    else -> Spacer(modifier = Modifier.height(6.dp))
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    when (shopScreen) {
                        Screen.CLOTHING_SHOP -> {
                            if (clothingFilter == ClothingShopFilter.ALL || clothingFilter == ClothingShopFilter.TOPS) {
                                items(CatalogData.tops.filter { !it.isStarter }) { item ->
                                    ShopProductCard(item.id, item.name, item.subtitle, item.price, state.ownedIds.contains(item.id), state.progress.coins >= item.price, { onBuyItem(item.id, item.name, "TOP", item.price) }) { TopItemPreview(item) }
                                }
                            }
                            if (clothingFilter == ClothingShopFilter.ALL || clothingFilter == ClothingShopFilter.BOTTOMS) {
                                items(CatalogData.bottoms.filter { !it.isStarter }) { item ->
                                    ShopProductCard(item.id, item.name, item.subtitle, item.price, state.ownedIds.contains(item.id), state.progress.coins >= item.price, { onBuyItem(item.id, item.name, "BOTTOM", item.price) }) { BottomItemPreview(item) }
                                }
                            }
                            if (clothingFilter == ClothingShopFilter.ALL || clothingFilter == ClothingShopFilter.SHOES) {
                                items(CatalogData.shoes.filter { !it.isStarter }) { item ->
                                    ShopProductCard(item.id, item.name, item.subtitle, item.price, state.ownedIds.contains(item.id), state.progress.coins >= item.price, { onBuyItem(item.id, item.name, "SHOE", item.price) }) { ShoeItemPreview(item) }
                                }
                            }
                            if (clothingFilter == ClothingShopFilter.ALL || clothingFilter == ClothingShopFilter.HAIR) {
                                items(HairStyle.entries.filter { !it.isStarter }) { style ->
                                    val itemId = "hair_${style.name}"
                                    ShopProductCard(itemId, style.displayName, "Nuevo peinado desbloqueable", style.price, state.ownedIds.contains(itemId), state.progress.coins >= style.price, { onBuyItem(itemId, style.displayName, "HAIR", style.price) }) { HairStylePreview(style, state.appearance.hairColor) }
                                }
                            }
                            if (clothingFilter == ClothingShopFilter.ALL || clothingFilter == ClothingShopFilter.ACCESSORIES) {
                                items(CatalogData.accessories.filter { it.shopOrigin == ShopOrigin.CLOTHING_SHOP }) { item ->
                                    ShopProductCard(item.id, item.name, item.subtitle, item.price, state.ownedIds.contains(item.id), state.progress.coins >= item.price, { onBuyItem(item.id, item.name, "ACCESSORY", item.price) }) { AccessoryItemPreview(item) }
                                }
                            }
                        }

                        Screen.MAKEUP_SHOP -> {
                            val list = CatalogData.makeupItems.filter { !it.isStarter && (makeupFilter == null || it.category == makeupFilter) }
                            items(list) { item ->
                                ShopProductCard(item.id, item.name, "Categoría: ${item.category.label}", item.price, state.ownedIds.contains(item.id), state.progress.coins >= item.price, { onBuyItem(item.id, item.name, "MAKEUP", item.price) }) { MakeupItemPreview(item) }
                            }
                        }

                        else -> {
                            val appleProducts = CatalogData.accessories.filter { it.shopOrigin == ShopOrigin.APPLE_STORE }
                            items(appleProducts) { item ->
                                ShopProductCard(item.id, item.name, "${item.subtitle} • Úsalo en el Vestidor", item.price, state.ownedIds.contains(item.id), state.progress.coins >= item.price, { onBuyItem(item.id, item.name, "APPLE", item.price) }) { AccessoryItemPreview(item) }
                            }
                        }
                    }
                }
            }

            // Animated "Added to inventory" banner
            AnimatedVisibility(
                visible = !state.lastPurchasedName.isNullOrBlank(),
                enter = fadeIn() + slideInVertically { 40 } + scaleIn(initialScale = 0.85f, animationSpec = spring(dampingRatio = 0.6f)),
                exit = fadeOut() + slideOutVertically { 40 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PastelPinkDark,
                    border = BorderStroke(2.dp, Color.White),
                    shadowElevation = 8.dp
                ) {
                    Text(
                        text = "🛍️ ¡${state.lastPurchasedName} añadido al inventario! ✨",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopProductCard(
    id: String,
    name: String,
    description: String,
    price: Int,
    owned: Boolean,
    canAfford: Boolean,
    onBuy: () -> Unit,
    preview: @Composable () -> Unit
) {
    val cardInteraction = remember { MutableInteractionSource() }
    val buttonInteraction = remember { MutableInteractionSource() }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CreamCard,
        border = BorderStroke(1.5.dp, if (owned) MintPastel else PastelPinkLight),
        shadowElevation = 3.dp,
        modifier = Modifier
            .hoverable(interactionSource = cardInteraction)
            .kawaiiInteractive(cardInteraction, hoverLiftDp = 5.dp, pressScale = 0.99f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CreamBackground,
                modifier = Modifier.size(66.dp)
            ) {
                Box(contentAlignment = Alignment.Center) { preview() }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = WarmBrown)
                Text(description, style = MaterialTheme.typography.bodyMedium, color = WarmBrown.copy(alpha = 0.76f))
                Spacer(modifier = Modifier.height(4.dp))
                Surface(shape = RoundedCornerShape(10.dp), color = ButterYellow) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = ButterYellowDeep, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("$price monedas", style = MaterialTheme.typography.labelSmall, color = WarmBrown)
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (owned) {
                Surface(shape = RoundedCornerShape(16.dp), color = MintPastel.copy(alpha = 0.55f)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = "Comprado", tint = Color(0xFF2E8B57), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tuyo", style = MaterialTheme.typography.labelLarge, color = WarmBrown)
                    }
                }
            } else {
                Button(
                    onClick = onBuy,
                    interactionSource = buttonInteraction,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canAfford) PastelPinkDark else Color(0xFFD7CCC8),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .kawaiiInteractive(buttonInteraction)
                        .testTag("buy_$id")
                ) {
                    Text("Comprar")
                }
            }
        }
    }
}
