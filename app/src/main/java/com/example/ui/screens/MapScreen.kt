package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.components.TopHudBar
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.CreamCard
import com.example.ui.theme.MintPastel
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelPinkDark
import com.example.ui.theme.PastelPinkLight
import com.example.ui.theme.PeachLight
import com.example.ui.theme.PeachPastel
import com.example.ui.theme.SkyPastel
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftLavenderLight
import com.example.ui.theme.WarmBrown

@Composable
fun MapScreen(
    state: GameUiState,
    onEnterLocation: (Screen) -> Unit,
    onBack: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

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

        Column(modifier = Modifier.fillMaxSize()) {
            TopHudBar(
                coins = state.progress.coins,
                level = state.progress.level,
                xp = state.progress.xp,
                musicEnabled = state.progress.musicEnabled,
                onToggleMusic = onToggleMusic,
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

                // 1. Tienda de Ropa (Top-Left)
                MapBuildingPin(
                    title = "Tienda de Ropa",
                    emoji = "👗",
                    icon = Icons.Filled.Checkroom,
                    color = PastelPinkLight,
                    borderColor = PastelPinkDark,
                    onClick = { onEnterLocation(Screen.CLOTHING_SHOP) },
                    modifier = Modifier
                        .offset(x = w * 0.06f, y = h * 0.08f)
                        .testTag("map_clothing_shop")
                )

                // 2. Tienda de Maquillaje (Top-Right)
                MapBuildingPin(
                    title = "Cosméticos",
                    emoji = "💄",
                    icon = Icons.Filled.Brush,
                    color = PeachLight,
                    borderColor = PeachPastel,
                    onClick = { onEnterLocation(Screen.MAKEUP_SHOP) },
                    modifier = Modifier
                        .offset(x = w * 0.52f, y = h * 0.14f)
                        .testTag("map_makeup_shop")
                )

                // 3. Gimnasio (Center-Left)
                MapBuildingPin(
                    title = "Gimnasio",
                    emoji = "🏋️",
                    icon = Icons.Filled.FitnessCenter,
                    color = SoftLavenderLight,
                    borderColor = SoftLavender,
                    onClick = { onEnterLocation(Screen.GYM) },
                    modifier = Modifier
                        .offset(x = w * 0.08f, y = h * 0.42f)
                        .testTag("map_gym")
                )

                // 4. Apple Store (Center-Right)
                MapBuildingPin(
                    title = "Apple Store",
                    emoji = "🍎",
                    icon = Icons.Filled.PhoneIphone,
                    color = CreamCard,
                    borderColor = Color(0xFFB8C4D4),
                    onClick = { onEnterLocation(Screen.APPLE_STORE) },
                    modifier = Modifier
                        .offset(x = w * 0.53f, y = h * 0.47f)
                        .testTag("map_apple_store")
                )

                // 5. Playa (Bottom Coastline!)
                MapBuildingPin(
                    title = "Playa Soleada",
                    emoji = "🏖️",
                    icon = Icons.Filled.BeachAccess,
                    color = SkyPastel,
                    borderColor = Color(0xFF42A5F5),
                    onClick = { onEnterLocation(Screen.BEACH) },
                    modifier = Modifier
                        .offset(x = w * 0.27f, y = h * 0.74f)
                        .testTag("map_beach")
                )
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
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = color.copy(alpha = 0.96f),
        border = BorderStroke(2.5.dp, borderColor),
        shadowElevation = 8.dp,
        modifier = modifier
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
