package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.Screen
import com.example.ui.GameViewModel
import com.example.ui.components.CelebrationBurstOverlay
import com.example.ui.components.LocalReducedMotion
import com.example.ui.components.rememberSystemReducedMotion
import com.example.ui.screens.BeachScreen
import com.example.ui.screens.CollectionScreen
import com.example.ui.screens.GymScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MakeupStudioScreen
import com.example.ui.screens.MapScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.WardrobeScreen
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.TaniasLittleWorldTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaniasLittleWorldTheme {
                val reducedMotion = rememberSystemReducedMotion()
                CompositionLocalProvider(LocalReducedMotion provides reducedMotion) {
                    TaniasLittleWorldApp()
                }
            }
        }
    }
}

@Composable
fun TaniasLittleWorldApp(
    viewModel: GameViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val reducedMotion = LocalReducedMotion.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.soundManager.onForegroundChanged(true)
                Lifecycle.Event.ON_PAUSE -> viewModel.soundManager.onForegroundChanged(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Surface(
        color = CreamBackground,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            AnimatedContent(
                targetState = state.currentScreen,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(tween(120)).togetherWith(fadeOut(tween(100)))
                    } else {
                        val enteringForward = targetState != Screen.HOME
                        val enterSlide = if (enteringForward) 48 else -48
                        val exitSlide = if (enteringForward) -36 else 36
                        (
                            fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { enterSlide } +
                                scaleIn(initialScale = 0.96f, animationSpec = tween(280))
                            ).togetherWith(
                            fadeOut(tween(210, easing = FastOutSlowInEasing)) +
                                slideOutHorizontally(tween(210, easing = FastOutSlowInEasing)) { exitSlide } +
                                scaleOut(targetScale = 0.98f, animationSpec = tween(210))
                        )
                    }
                },
                label = "screen_transition"
            ) { screen ->
                when (screen) {
                    Screen.HOME -> HomeScreen(
                        state = state,
                        onNavigate = viewModel::navigateTo,
                        onTapTania = viewModel::tapTaniaOnHome,
                        onToggleMusic = viewModel::toggleMusic
                    )
                    Screen.WARDROBE -> WardrobeScreen(
                        state = state,
                        onSelectHairStyle = viewModel::selectHairStyle,
                        onSelectHairColor = viewModel::selectHairColor,
                        onSelectTop = viewModel::selectTop,
                        onSelectBottom = viewModel::selectBottom,
                        onSelectShoes = viewModel::selectShoes,
                        onToggleAccessory = viewModel::toggleAccessory,
                        onSaveOutfit = { viewModel.saveCurrentOutfit() },
                        onGoToShop = viewModel::navigateTo,
                        onBack = viewModel::goBack,
                        onToggleMusic = viewModel::toggleMusic
                    )
                    Screen.MAKEUP_STUDIO -> MakeupStudioScreen(
                        state = state,
                        onSelectMakeup = viewModel::selectMakeup,
                        onSaveMakeup = viewModel::saveMakeupLook,
                        onGoToMakeupShop = { viewModel.navigateTo(Screen.MAKEUP_SHOP) },
                        onBack = viewModel::goBack,
                        onToggleMusic = viewModel::toggleMusic
                    )
                    Screen.MAP -> MapScreen(
                        state = state,
                        onEnterLocation = viewModel::navigateTo,
                        onBack = viewModel::goBack,
                        onToggleMusic = viewModel::toggleMusic
                    )
                    Screen.CLOTHING_SHOP,
                    Screen.MAKEUP_SHOP,
                    Screen.APPLE_STORE -> ShopScreen(
                        shopScreen = screen,
                        state = state,
                        onBuyItem = viewModel::buyItem,
                        onBack = viewModel::goBack,
                        onToggleMusic = viewModel::toggleMusic
                    )
                    Screen.GYM -> GymScreen(
                        state = state,
                        onStartExercise = viewModel::startGymExercise,
                        onPerformRep = viewModel::performGymRep,
                        onBack = viewModel::goBack,
                        onToggleMusic = viewModel::toggleMusic
                    )
                    Screen.BEACH -> BeachScreen(
                        state = state,
                        onSelectActivity = viewModel::selectBeachActivity,
                        onSelectPose = viewModel::selectBeachPose,
                        onTakePhoto = viewModel::takeBeachPhoto,
                        onDrinkCocktail = viewModel::drinkCocktail,
                        onBack = viewModel::goBack,
                        onToggleMusic = viewModel::toggleMusic
                    )
                    Screen.COLLECTION -> CollectionScreen(
                        state = state,
                        onApplyOutfit = viewModel::applySavedOutfit,
                        onDeleteOutfit = viewModel::deleteSavedOutfit,
                        onBack = viewModel::goBack,
                        onToggleMusic = viewModel::toggleMusic
                    )
                    Screen.PROFILE -> ProfileScreen(
                        state = state,
                        onBack = viewModel::goBack,
                        onToggleMusic = viewModel::toggleMusic
                    )
                }
            }

            CelebrationBurstOverlay(burstTrigger = state.celebrationTrigger)
        }
    }
}
