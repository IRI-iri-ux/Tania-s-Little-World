package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BeachActivity
import com.example.model.BeachPose
import com.example.model.CocktailType
import com.example.ui.GameUiState
import com.example.ui.components.TaniaAvatar
import com.example.ui.components.TaniaSpeechBubble
import com.example.ui.components.TopHudBar
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.CreamCard
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelPinkDark
import com.example.ui.theme.PastelPinkLight
import com.example.ui.theme.SkyPastel
import com.example.ui.theme.WarmBrown

@Composable
fun BeachScreen(
    state: GameUiState,
    onSelectActivity: (BeachActivity) -> Unit,
    onSelectPose: (BeachPose) -> Unit,
    onTakePhoto: () -> Unit,
    onDrinkCocktail: (CocktailType) -> Unit,
    onBack: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val flashAlpha = remember { Animatable(0f) }
    LaunchedEffect(state.photoFlashTrigger) {
        if (state.photoFlashTrigger > 0) {
            flashAlpha.snapTo(0.85f)
            flashAlpha.animateTo(0f, animationSpec = tween(420))
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_bg_beach),
            contentDescription = "Playa tropical de Tania",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.85f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x66FFF9F3), Color(0x11FFFFFF), Color(0x88FFF6EB))))
        )

        Column(modifier = Modifier.fillMaxSize()) {
            TopHudBar(
                coins = state.progress.coins,
                level = state.progress.level,
                xp = state.progress.xp,
                musicEnabled = state.progress.musicEnabled,
                onToggleMusic = onToggleMusic,
                title = "Playa Soleada 🏖️",
                onBack = onBack
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TaniaAvatar(
                    appearance = state.appearance,
                    expression = state.avatarExpression,
                    beachActivity = state.beachActivity,
                    beachPose = state.selectedPose,
                    cocktailType = if (state.beachActivity == BeachActivity.COCKTAIL) state.selectedCocktail else null,
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .height(300.dp)
                )
                TaniaSpeechBubble(
                    message = state.speechBubble,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                )
            }

            // Activity Sub-Controls (Photo mode poses OR Cocktail bar)
            if (state.beachActivity == BeachActivity.PHOTO_MODE) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CreamCard.copy(alpha = 0.95f),
                    border = BorderStroke(1.5.dp, PastelPink),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            items(BeachPose.entries) { pose ->
                                val selected = pose == state.selectedPose
                                Surface(
                                    onClick = { onSelectPose(pose) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) PastelPinkLight else Color.White,
                                    border = BorderStroke(1.dp, if (selected) PastelPinkDark else PastelPink)
                                ) {
                                    Text(
                                        text = "${pose.emoji} ${pose.label}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = WarmBrown,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onTakePhoto,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PastelPinkDark),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("take_beach_photo_button")
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("¡Sacar foto ahora! 📸")
                        }
                    }
                }
            } else if (state.beachActivity == BeachActivity.COCKTAIL) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CreamCard.copy(alpha = 0.95f),
                    border = BorderStroke(1.5.dp, ButterYellow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(CocktailType.entries) { drink ->
                            val selected = drink == state.selectedCocktail
                            Surface(
                                onClick = { onDrinkCocktail(drink) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) ButterYellow else Color.White,
                                border = BorderStroke(1.5.dp, drink.garnishColor)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "🍹 ${drink.title}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = WarmBrown
                                    )
                                    Text(
                                        text = drink.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmBrown.copy(alpha = 0.75f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4 Beach Activities Dock
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = CreamCard.copy(alpha = 0.96f),
                border = BorderStroke(1.5.dp, SkyPastel),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BeachActivityButton(
                            label = "Tomar el sol",
                            icon = Icons.Filled.WbSunny,
                            active = state.beachActivity == BeachActivity.SUNBATHING,
                            accent = ButterYellow,
                            onClick = { onSelectActivity(BeachActivity.SUNBATHING) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("beach_sun")
                        )
                        BeachActivityButton(
                            label = "Nadar",
                            icon = Icons.Filled.Pool,
                            active = state.beachActivity == BeachActivity.SWIMMING,
                            accent = SkyPastel,
                            onClick = { onSelectActivity(BeachActivity.SWIMMING) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("beach_swim")
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BeachActivityButton(
                            label = "Hacer fotos",
                            icon = Icons.Filled.CameraAlt,
                            active = state.beachActivity == BeachActivity.PHOTO_MODE,
                            accent = PastelPinkLight,
                            onClick = { onSelectActivity(BeachActivity.PHOTO_MODE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("beach_photo")
                        )
                        BeachActivityButton(
                            label = "Tomar cóctel",
                            icon = Icons.Filled.LocalBar,
                            active = state.beachActivity == BeachActivity.COCKTAIL,
                            accent = Color(0xFFFFE5D4),
                            onClick = { onSelectActivity(BeachActivity.COCKTAIL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("beach_cocktail")
                        )
                    }
                }
            }
        }

        // Camera flash overlay
        if (flashAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = flashAlpha.value))
            )
        }
    }
}

@Composable
private fun BeachActivityButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = if (active) accent else Color.White,
        border = BorderStroke(if (active) 2.dp else 1.2.dp, if (active) PastelPinkDark else PastelPink),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = WarmBrown, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = WarmBrown
            )
        }
    }
}
