package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SavedOutfitEntity
import com.example.model.CatalogData
import com.example.model.HairColor
import com.example.model.HairStyle
import com.example.model.ShopOrigin
import com.example.model.TaniaAppearance
import com.example.ui.GameUiState
import com.example.ui.components.AccessoryItemPreview
import com.example.ui.components.BottomItemPreview
import com.example.ui.components.KawaiiGradientBackdrop
import com.example.ui.components.MakeupItemPreview
import com.example.ui.components.ShoeItemPreview
import com.example.ui.components.TaniaAvatar
import com.example.ui.components.TopHudBar
import com.example.ui.components.TopItemPreview
import com.example.ui.components.kawaiiInteractive
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelPinkDark
import com.example.ui.theme.PastelPinkLight
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftLavenderLight
import com.example.ui.theme.WarmBrown

private enum class CollectionTab(val label: String) {
    OUTFITS("Conjuntos 👗"),
    PHOTOS("Fotos Playa 📸"),
    CLOTHING("Ropa 👚"),
    TECH("Apple & Acc. 🍎"),
    MAKEUP("Maquillaje 💄")
}

@Composable
fun CollectionScreen(
    state: GameUiState,
    onApplyOutfit: (SavedOutfitEntity) -> Unit,
    onDeleteOutfit: (Int) -> Unit,
    onBack: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableStateOf(CollectionTab.OUTFITS) }

    KawaiiGradientBackdrop(
        colors = listOf(SoftLavenderLight, CreamBackground, PastelPinkLight.copy(alpha = 0.45f)),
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
                title = "Mi Colección 🛍️",
                onBack = onBack
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CollectionTab.entries) { tab ->
                    val selected = tab == selectedTab
                    val tabInteraction = remember { MutableInteractionSource() }
                    Surface(
                        onClick = { selectedTab = tab },
                        interactionSource = tabInteraction,
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) PastelPinkDark else CreamCard,
                        border = BorderStroke(1.5.dp, if (selected) PastelPinkDark else SoftLavender),
                        modifier = Modifier.kawaiiInteractive(tabInteraction)
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else WarmBrown,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                when (selectedTab) {
                    CollectionTab.OUTFITS -> {
                        if (state.savedOutfits.isEmpty()) {
                            item {
                                EmptyCollectionCard(
                                    icon = Icons.Filled.Checkroom,
                                    message = "Aún no has guardado conjuntos.\nVe al Vestidor y pulsa 'Guardar conjunto' para coleccionar tus looks favoritos."
                                )
                            }
                        } else {
                            items(state.savedOutfits, key = { it.id }) { outfit ->
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = CreamCard,
                                    border = BorderStroke(1.5.dp, PastelPink),
                                    shadowElevation = 3.dp
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val previewAppearance = TaniaAppearance(
                                            hairStyle = runCatching { HairStyle.valueOf(outfit.hairStyle) }.getOrDefault(HairStyle.LONG_WAVY),
                                            hairColor = runCatching { HairColor.valueOf(outfit.hairColor) }.getOrDefault(HairColor.GOLDEN_BLONDE),
                                            topId = outfit.topId,
                                            bottomId = outfit.bottomId,
                                            shoesId = outfit.shoesId,
                                            eyewearAudioId = outfit.eyewearAudioId,
                                            techHandId = outfit.techHandId,
                                            jewelryId = outfit.jewelryId,
                                            bagId = outfit.bagId
                                        )
                                        TaniaAvatar(
                                            appearance = previewAppearance,
                                            modifier = Modifier.size(78.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = outfit.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = WarmBrown
                                            )
                                            Text(
                                                text = CatalogData.findTop(outfit.topId).name + " + " + CatalogData.findBottom(outfit.bottomId).name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = WarmBrown.copy(alpha = 0.78f)
                                            )
                                        }
                                        val useInteraction = remember { MutableInteractionSource() }
                                        Button(
                                            onClick = { onApplyOutfit(outfit) },
                                            interactionSource = useInteraction,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = PastelPinkDark),
                                            modifier = Modifier.kawaiiInteractive(useInteraction)
                                        ) {
                                            Text("Usar")
                                        }
                                        IconButton(onClick = { onDeleteOutfit(outfit.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Borrar conjunto", tint = WarmBrown.copy(alpha = 0.7f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    CollectionTab.PHOTOS -> {
                        if (state.beachPhotos.isEmpty()) {
                            item {
                                EmptyCollectionCard(
                                    icon = Icons.Filled.CameraAlt,
                                    message = "Todavía no tienes fotos de la playa.\nExplora la Playa y entra en Modo Fotografía 📸."
                                )
                            }
                        } else {
                            items(state.beachPhotos, key = { it.id }) { photo ->
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = CreamCard,
                                    border = BorderStroke(1.5.dp, PastelPink),
                                    shadowElevation = 3.dp
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val snapAppearance = TaniaAppearance(
                                            hairStyle = runCatching { HairStyle.valueOf(photo.hairStyle) }.getOrDefault(HairStyle.LONG_WAVY),
                                            hairColor = runCatching { HairColor.valueOf(photo.hairColor) }.getOrDefault(HairColor.GOLDEN_BLONDE),
                                            topId = photo.topId,
                                            bottomId = photo.bottomId,
                                            shoesId = photo.shoesId,
                                            eyewearAudioId = photo.eyewearAudioId
                                        )
                                        TaniaAvatar(appearance = snapAppearance, modifier = Modifier.size(82.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = "Recuerdo de la Playa 🏖️",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = WarmBrown
                                            )
                                            Text(
                                                text = photo.poseName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = PastelPinkDark
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    CollectionTab.CLOTHING -> {
                        val ownedTops = CatalogData.tops.filter { state.ownedIds.contains(it.id) }
                        val ownedBottoms = CatalogData.bottoms.filter { state.ownedIds.contains(it.id) }
                        val ownedShoes = CatalogData.shoes.filter { state.ownedIds.contains(it.id) }
                        items(ownedTops) { top ->
                            OwnedItemRow(name = top.name, subtitle = top.subtitle) { TopItemPreview(top) }
                        }
                        items(ownedBottoms) { bot ->
                            OwnedItemRow(name = bot.name, subtitle = bot.subtitle) { BottomItemPreview(bot) }
                        }
                        items(ownedShoes) { shoe ->
                            OwnedItemRow(name = shoe.name, subtitle = shoe.subtitle) { ShoeItemPreview(shoe) }
                        }
                    }

                    CollectionTab.TECH -> {
                        val ownedAcc = CatalogData.accessories.filter { state.ownedIds.contains(it.id) }
                        if (ownedAcc.isEmpty()) {
                            item {
                                EmptyCollectionCard(
                                    icon = Icons.Filled.Checkroom,
                                    message = "Aún no tienes accesorios ni productos Apple.\nVisita la Apple Store o la Tienda de Ropa en el mapa 🍎."
                                )
                            }
                        } else {
                            items(ownedAcc) { acc ->
                                val tag = if (acc.shopOrigin == ShopOrigin.APPLE_STORE) "Apple Store • ${acc.subtitle}" else acc.subtitle
                                OwnedItemRow(name = acc.name, subtitle = tag) { AccessoryItemPreview(acc) }
                            }
                        }
                    }

                    CollectionTab.MAKEUP -> {
                        val ownedMakeup = CatalogData.makeupItems.filter { state.ownedIds.contains(it.id) }
                        items(ownedMakeup) { mk ->
                            OwnedItemRow(name = mk.name, subtitle = mk.category.label) { MakeupItemPreview(mk) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnedItemRow(
    name: String,
    subtitle: String,
    preview: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CreamCard,
        border = BorderStroke(1.2.dp, PastelPinkLight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            preview()
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(name, style = MaterialTheme.typography.titleMedium, color = WarmBrown)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = WarmBrown.copy(alpha = 0.75f))
            }
        }
    }
}

@Composable
private fun EmptyCollectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CreamCard,
        border = BorderStroke(1.5.dp, PastelPinkLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = PastelPinkDark, modifier = Modifier.size(44.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = WarmBrown
            )
        }
    }
}
