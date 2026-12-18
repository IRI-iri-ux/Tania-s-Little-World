package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GymExercise
import com.example.ui.GameUiState
import com.example.ui.components.TaniaAvatar
import com.example.ui.components.TaniaSpeechBubble
import com.example.ui.components.TopHudBar
import com.example.ui.theme.ButterYellow
import com.example.ui.theme.CreamCard
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PastelPinkDark
import com.example.ui.theme.PastelPinkLight
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftLavenderDark
import com.example.ui.theme.SoftLavenderLight
import com.example.ui.theme.WarmBrown

@Composable
fun GymScreen(
    state: GameUiState,
    onStartExercise: (GymExercise) -> Unit,
    onPerformRep: () -> Unit,
    onBack: () -> Unit,
    onToggleMusic: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val strengthProgress = ((state.progress.strength % 100) / 100f).coerceIn(0.06f, 1f)

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_bg_gym),
            contentDescription = "Gimnasio de Tania",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.7f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xBBFFF9F3), Color(0x33FFFFFF), Color(0xCCFFF2F8))))
        )

        Column(modifier = Modifier.fillMaxSize()) {
            TopHudBar(
                coins = state.progress.coins,
                level = state.progress.level,
                xp = state.progress.xp,
                musicEnabled = state.progress.musicEnabled,
                onToggleMusic = onToggleMusic,
                title = "Gimnasio Fitness 🏋️",
                onBack = onBack
            )

            // Strength Bar & Exercise Counter Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CreamCard.copy(alpha = 0.94f),
                border = BorderStroke(1.5.dp, SoftLavender),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, tint = SoftLavenderDark, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Fuerza acumulada: ${state.progress.strength}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = WarmBrown,
                                modifier = Modifier.testTag("gym_strength_label")
                            )
                        }
                        Surface(shape = RoundedCornerShape(12.dp), color = PastelPinkLight) {
                            Text(
                                text = "Sesiones: ${state.progress.exercisesCompleted}",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmBrown,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { strengthProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = SoftLavenderDark,
                        trackColor = SoftLavenderLight
                    )
                }
            }

            // Tania Training Stage
            Box(
                modifier = Modifier
                    .weight(0.48f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TaniaAvatar(
                    appearance = state.appearance,
                    expression = state.avatarExpression,
                    gymExercise = state.activeExercise,
                    workoutPulse = state.workoutPulse,
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .fillMaxSize()
                )
                TaniaSpeechBubble(
                    message = state.speechBubble,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 6.dp)
                )
            }

            // Exercise Controls
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = CreamCard.copy(alpha = 0.96f),
                border = BorderStroke(1.5.dp, SoftLavender),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.48f)
            ) {
                val active = state.activeExercise
                if (active != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Entrenando: ${active.title}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmBrown
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Repetición ${state.currentRep} de ${active.targetReps}",
                            style = MaterialTheme.typography.titleLarge,
                            color = SoftLavenderDark
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { (state.currentRep.toFloat() / active.targetReps.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(14.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = PastelPinkDark,
                            trackColor = PastelPinkLight
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onPerformRep,
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PastelPinkDark),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("gym_rep_button")
                        ) {
                            Icon(Icons.Filled.FitnessCenter, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("¡Hacer repetición! 💪", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(GymExercise.entries) { ex ->
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = SoftLavenderLight.copy(alpha = 0.65f),
                                border = BorderStroke(1.5.dp, SoftLavender)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = ex.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = WarmBrown
                                    )
                                    Text(
                                        text = ex.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmBrown.copy(alpha = 0.75f)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(shape = RoundedCornerShape(10.dp), color = ButterYellow) {
                                        Text(
                                            text = "+${ex.strengthGain} Fuerza • +${ex.coinReward} 🪙",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmBrown,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { onStartExercise(ex) },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PastelPinkDark),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("start_${ex.name}")
                                    ) {
                                        Text("Comenzar")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
