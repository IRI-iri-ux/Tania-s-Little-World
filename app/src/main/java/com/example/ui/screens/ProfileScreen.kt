package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CatalogData
import com.example.ui.GameUiState
import com.example.ui.components.KawaiiGradientBackdrop
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.TaniaAvatar
import com.example.ui.components.TopHudBar
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.CreamCard
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelPinkDark
import com.example.ui.theme.PastelPinkLight
import com.example.ui.theme.PeachLight
import com.example.ui.theme.SoftLavenderLight
import com.example.ui.theme.WarmBrown

@Composable
fun ProfileScreen(
    state: GameUiState,
    onBack: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val reducedMotion = LocalReducedMotion.current
    val xpNeeded = state.progress.level * 100
    val xpFraction = (state.progress.xp.toFloat() / xpNeeded.toFloat()).coerceIn(0f, 1f)
    val animatedXpFraction by animateFloatAsState(
        targetValue = xpFraction,
        animationSpec = tween(if (reducedMotion) 0 else 550),
        label = "profile_xp"
    )

    val clothesPurchased = (
        CatalogData.tops.count { !it.isStarter && state.ownedIds.contains(it.id) } +
            CatalogData.bottoms.count { !it.isStarter && state.ownedIds.contains(it.id) } +
            CatalogData.shoes.count { !it.isStarter && state.ownedIds.contains(it.id) } +
            CatalogData.accessories.count { state.ownedIds.contains(it.id) }
        )

    val cosmeticsPurchased = CatalogData.makeupItems.count { !it.isStarter && state.ownedIds.contains(it.id) }
    val totalActivities = state.progress.exercisesCompleted + state.progress.beachActivitiesCompleted

    KawaiiGradientBackdrop(
        colors = listOf(PastelPinkLight, CreamBackground, PeachLight),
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
                title = "Perfil de Tania 💗",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero Portrait & Level Card
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = CreamCard,
                    border = BorderStroke(2.dp, PastelPink),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = PastelPinkLight.copy(alpha = 0.55f),
                            border = BorderStroke(2.dp, PastelPinkDark),
                            modifier = Modifier.size(124.dp)
                        ) {
                            TaniaAvatar(
                                appearance = state.appearance,
                                faceZoom = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Tania ✨",
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmBrown
                        )
                        Text(
                            text = "Nivel ${state.progress.level} • Estrella Kawaii",
                            style = MaterialTheme.typography.titleMedium,
                            color = PastelPinkDark
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { animatedXpFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = PastelPinkDark,
                            trackColor = PastelPinkLight
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${state.progress.xp} / $xpNeeded XP para el siguiente nivel",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmBrown.copy(alpha = 0.78f)
                        )
                    }
                }

                // Stats Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatCard(
                        title = "Monedas",
                        value = "${state.progress.coins}",
                        icon = Icons.Filled.MonetizationOn,
                        bgColor = ButterYellow,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatCard(
                        title = "Fuerza",
                        value = "${state.progress.strength}",
                        icon = Icons.Filled.Bolt,
                        bgColor = SoftLavenderLight,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatCard(
                        title = "Prendas compradas",
                        value = "$clothesPurchased",
                        icon = Icons.Filled.Checkroom,
                        bgColor = PastelPinkLight,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatCard(
                        title = "Cosméticos",
                        value = "$cosmeticsPurchased",
                        icon = Icons.Filled.Brush,
                        bgColor = PeachLight,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatCard(
                        title = "Actividades",
                        value = "$totalActivities",
                        icon = Icons.Filled.LocalActivity,
                        bgColor = Color(0xFFDDF7EC),
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatCard(
                        title = "Conjuntos",
                        value = "${state.savedOutfits.size}",
                        icon = Icons.Filled.Favorite,
                        bgColor = Color(0xFFFFE4F0),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Achievement Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CreamCard,
                    border = BorderStroke(1.5.dp, PastelPinkLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFF6C445), modifier = Modifier.size(34.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Consejo de vida kawaii",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = WarmBrown
                            )
                            Text(
                                text = "Visita el gimnasio y la playa para ganar monedas, fuerza y experiencia para subir de nivel.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmBrown.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = CreamCard,
        border = BorderStroke(1.5.dp, PastelPinkLight),
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = bgColor,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = WarmBrown, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = WarmBrown
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = WarmBrown.copy(alpha = 0.78f)
            )
        }
    }
}
