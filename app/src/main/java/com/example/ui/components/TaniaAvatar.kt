package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.model.AccessoryVisualType
import com.example.model.AvatarExpression
import com.example.model.BeachActivity
import com.example.model.BeachPose
import com.example.model.BottomStyle
import com.example.model.CatalogData
import com.example.model.CocktailType
import com.example.model.GymExercise
import com.example.model.HairStyle
import com.example.model.LashStyle
import com.example.model.ShoeStyle
import com.example.model.TaniaAppearance
import com.example.model.TopStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val OutlineColor = Color(0xFF6B433B)
private val SkinBase = Color(0xFFFFEFE7)
private val SkinShadow = Color(0xFFF3CFC0)
private val EyeGreenTop = Color(0xFF718E35)
private val EyeGreenMid = Color(0xFF8AA846)
private val EyeGreenBottom = Color(0xFFB5CE6B)
private val EyePupil = Color(0xFF44591B)

@Composable
fun TaniaAvatar(
    appearance: TaniaAppearance,
    modifier: Modifier = Modifier,
    faceZoom: Boolean = false,
    expression: AvatarExpression = AvatarExpression.HAPPY,
    gymExercise: GymExercise? = null,
    workoutPulse: Float = 0f,
    isFatigued: Boolean = false,
    beachActivity: BeachActivity = BeachActivity.IDLE,
    beachPose: BeachPose = BeachPose.PEACE,
    cocktailType: CocktailType? = null,
    sipDrinkTrigger: Int = 0,
    dressUpBounceTrigger: Int = 0
) {
    val reducedMotion = LocalReducedMotion.current
    val infinite = rememberInfiniteTransition(label = "tania_living")

    // Natural breathing
    val rawBreath by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    // Gentle standing body & hair sway
    val rawSway by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )
    // Subtle head micro-motion
    val rawHeadTilt by infinite.animateFloat(
        initialValue = -1.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(3300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "head_tilt"
    )
    // Periodic natural eye blink
    val blinkPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )
    // Swimming & cardio cyclic wave
    val swimWave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "swim"
    )

    val idleBreath = if (reducedMotion) 0f else rawBreath
    val hairSway = if (reducedMotion) 0f else rawSway
    val headTilt = if (reducedMotion) 0f else rawHeadTilt

    // Happy / dress-up hop animation
    val hopAnim = remember { Animatable(0f) }
    LaunchedEffect(dressUpBounceTrigger) {
        if (dressUpBounceTrigger > 0 && !reducedMotion) {
            hopAnim.snapTo(0f)
            hopAnim.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 360f))
            hopAnim.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 300f))
        }
    }

    // Cocktail sipping arm animation
    val sipAnim = remember { Animatable(0f) }
    LaunchedEffect(sipDrinkTrigger) {
        if (sipDrinkTrigger > 0 && !reducedMotion) {
            sipAnim.snapTo(0f)
            sipAnim.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
            sipAnim.animateTo(0.85f, tween(500))
            sipAnim.animateTo(0f, tween(380, easing = FastOutSlowInEasing))
        }
    }

    // Smooth workout kinematic interpolation
    val smoothWorkout by animateFloatAsState(
        targetValue = if (reducedMotion) 0f else workoutPulse,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 320f),
        label = "workout_smooth"
    )

    val top = CatalogData.findTop(appearance.topId)
    val bottom = CatalogData.findBottom(appearance.bottomId)
    val shoes = CatalogData.findShoe(appearance.shoesId)
    val eyewear = CatalogData.findAccessory(appearance.eyewearAudioId)
    val techHand = CatalogData.findAccessory(appearance.techHandId)
    val jewelry = CatalogData.findAccessory(appearance.jewelryId)
    val bag = CatalogData.findAccessory(appearance.bagId)
    val eyeshadow = CatalogData.findMakeup(appearance.eyeshadowId)
    val blush = CatalogData.findMakeup(appearance.blushId)
    val eyelashes = CatalogData.findMakeup(appearance.eyelashesId)
    val lipstick = CatalogData.findMakeup(appearance.lipstickId)

    // Progressive color & intensity transitions for clothes, hair, and makeup!
    val animHairBase by animateColorAsState(appearance.hairColor.baseColor, tween(360), label = "hair_b")
    val animHairShade by animateColorAsState(appearance.hairColor.shadeColor, tween(360), label = "hair_s")
    val animHairHigh by animateColorAsState(appearance.hairColor.highlightColor, tween(360), label = "hair_h")

    val animTopPrimary by animateColorAsState(top.primaryColor, tween(320), label = "top_p")
    val animTopAccent by animateColorAsState(top.accentColor, tween(320), label = "top_a")
    val animBotPrimary by animateColorAsState(bottom.primaryColor, tween(320), label = "bot_p")
    val animBotAccent by animateColorAsState(bottom.accentColor, tween(320), label = "bot_a")
    val animShoePrimary by animateColorAsState(shoes.primaryColor, tween(320), label = "shoe_p")
    val animShoeAccent by animateColorAsState(shoes.accentColor, tween(320), label = "shoe_a")

    val animEyeshadow by animateColorAsState(eyeshadow.color, tween(380), label = "eye_c")
    val animEyeshadowSec by animateColorAsState(eyeshadow.secondaryColor, tween(380), label = "eye_s")
    val animEyeshadowAlpha by animateFloatAsState(eyeshadow.intensity, tween(380), label = "eye_i")

    val animBlush by animateColorAsState(blush.color, tween(380), label = "blush_c")
    val animBlushAlpha by animateFloatAsState(blush.intensity, tween(380), label = "blush_i")

    val animLashColor by animateColorAsState(eyelashes.color, tween(350), label = "lash_c")
    val animLipColor by animateColorAsState(lipstick.color, tween(380), label = "lip_c")
    val animLipHigh by animateColorAsState(lipstick.secondaryColor, tween(380), label = "lip_h")
    val animLipAlpha by animateFloatAsState(lipstick.intensity, tween(380), label = "lip_i")

    val isBlinking = blinkPhase > 0.945f && expression != AvatarExpression.WINK && expression != AvatarExpression.RELAXED

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val unit = minOf(w, h) * 0.01f

            // Beach Sunbathing hammock/lounger + sunbeams
            if (beachActivity == BeachActivity.SUNBATHING && !faceZoom) {
                drawBeachLounger(w, h, unit, idleBreath)
            }

            // Yoga mat when doing pushups or crunches
            if ((gymExercise == GymExercise.PUSHUPS || gymExercise == GymExercise.CRUNCHES) && !faceZoom) {
                drawRoundRect(
                    color = Color(0xFFD9C2FF),
                    topLeft = Offset(w * 0.14f, h * 0.80f),
                    size = Size(w * 0.72f, unit * 8f),
                    cornerRadius = CornerRadius(unit * 4f)
                )
                drawRoundRect(
                    color = OutlineColor,
                    topLeft = Offset(w * 0.14f, h * 0.80f),
                    size = Size(w * 0.72f, unit * 8f),
                    cornerRadius = CornerRadius(unit * 4f),
                    style = Stroke(unit * 0.75f)
                )
            }

            withTransform({
                if (faceZoom) {
                    scale(scaleX = 1.92f, scaleY = 1.92f, pivot = Offset(w * 0.5f, h * 0.30f))
                    translate(left = 0f, top = h * 0.14f + idleBreath * unit * 0.3f)
                } else {
                    val hopOffsetY = -hopAnim.value * unit * 5.2f
                    val hopStretch = 1f + hopAnim.value * 0.04f
                    scale(scaleX = 2f - hopStretch, scaleY = hopStretch, pivot = Offset(w * 0.5f, h * 0.88f))
                    translate(left = 0f, top = hopOffsetY)
                }

                when {
                    gymExercise == GymExercise.SQUATS -> {
                        translate(left = 0f, top = smoothWorkout * unit * 6.5f)
                    }
                    gymExercise == GymExercise.PUSHUPS -> {
                        rotate(degrees = 26f, pivot = Offset(w * 0.5f, h * 0.72f))
                        translate(left = 0f, top = smoothWorkout * unit * 5.5f + unit * 7f)
                    }
                    gymExercise == GymExercise.CRUNCHES -> {
                        rotate(degrees = -22f + smoothWorkout * 18f, pivot = Offset(w * 0.5f, h * 0.76f))
                        translate(left = 0f, top = unit * 6f)
                    }
                    gymExercise == GymExercise.CARDIO -> {
                        val runBounce = kotlin.math.abs(sin(swimWave)) * unit * 4.5f + smoothWorkout * unit * 5f
                        translate(left = sin(swimWave * 0.5f) * unit * 1.8f, top = -runBounce)
                    }
                    expression == AvatarExpression.WALKING -> {
                        val walkBob = kotlin.math.abs(sin(swimWave * 1.4f)) * unit * 3.2f
                        translate(left = sin(swimWave * 0.7f) * unit * 2.5f, top = -walkBob)
                    }
                    beachActivity == BeachActivity.SUNBATHING -> {
                        rotate(degrees = -14f, pivot = Offset(w * 0.5f, h * 0.6f))
                        translate(left = 0f, top = unit * 4.5f + idleBreath * unit * 0.8f)
                    }
                    beachActivity == BeachActivity.SWIMMING -> {
                        translate(left = sin(swimWave) * unit * 3f, top = unit * 6f + cos(swimWave) * unit * 1.6f)
                    }
                    beachActivity == BeachActivity.PHOTO_MODE && beachPose == BeachPose.JUMP -> {
                        translate(left = 0f, top = -unit * 5.5f + idleBreath * unit * 1.8f)
                    }
                    else -> {
                        // Gentle standing sway + breathing
                        rotate(degrees = hairSway * 0.9f, pivot = Offset(w * 0.5f, h * 0.88f))
                        translate(left = 0f, top = idleBreath * unit * 0.75f)
                    }
                }
            }) {
                val cx = w * 0.5f
                val headCenterY = h * 0.305f
                val headRx = unit * 25.0f
                val headRy = unit * 20.4f

                if (!faceZoom && beachActivity != BeachActivity.SWIMMING && beachActivity != BeachActivity.SUNBATHING) {
                    val shadowScale = (1f - hopAnim.value * 0.16f).coerceIn(0.75f, 1.1f)
                    drawOval(
                        color = Color(0x225D4037),
                        topLeft = Offset(cx - unit * 16f * shadowScale, h * 0.905f),
                        size = Size(unit * 32f * shadowScale, unit * 4.8f)
                    )
                }

                // 1. Back Hair Layer with subtle sway
                withTransform({
                    rotate(
                        degrees = hairSway * 1.8f,
                        pivot = Offset(cx, headCenterY - headRy * 0.3f)
                    )
                }) {
                    drawBackHair(
                        cx = cx,
                        headY = headCenterY,
                        headRx = headRx,
                        headRy = headRy,
                        unit = unit,
                        style = appearance.hairStyle,
                        baseColor = animHairBase,
                        shadeColor = animHairShade
                    )
                }

                // 2. Mini Backpack behind shoulders if equipped
                if (!faceZoom && bag?.visualType == AccessoryVisualType.MINI_BACKPACK) {
                    drawRoundRect(
                        color = bag.primaryColor,
                        topLeft = Offset(cx - unit * 13.5f, h * 0.51f),
                        size = Size(unit * 27f, unit * 16f),
                        cornerRadius = CornerRadius(unit * 4f)
                    )
                    drawRoundRect(
                        color = OutlineColor,
                        topLeft = Offset(cx - unit * 13.5f, h * 0.51f),
                        size = Size(unit * 27f, unit * 16f),
                        cornerRadius = CornerRadius(unit * 4f),
                        style = Stroke(width = unit * 0.85f)
                    )
                }

                // 3. Body & Outfit with smooth color transitions and exercise/walk kinematics
                if (!faceZoom) {
                    drawBodyAndOutfit(
                        cx = cx,
                        h = h,
                        unit = unit,
                        topStyle = top.style,
                        topPrimary = animTopPrimary,
                        topAccent = animTopAccent,
                        bottomStyle = bottom.style,
                        botPrimary = animBotPrimary,
                        botAccent = animBotAccent,
                        shoeStyle = shoes.style,
                        shoePrimary = animShoePrimary,
                        shoeAccent = animShoeAccent,
                        jewelry = jewelry,
                        techHand = techHand,
                        bag = bag,
                        gymExercise = gymExercise,
                        workoutPulse = smoothWorkout,
                        isWalking = expression == AvatarExpression.WALKING,
                        beachActivity = beachActivity,
                        beachPose = beachPose,
                        cocktailType = cocktailType,
                        sipProgress = sipAnim.value,
                        swimWave = swimWave,
                        idleBreath = idleBreath
                    )
                } else {
                    drawRoundRect(
                        color = SkinBase,
                        topLeft = Offset(cx - unit * 4.2f, headCenterY + headRy - unit * 2.5f),
                        size = Size(unit * 8.4f, unit * 8.5f),
                        cornerRadius = CornerRadius(unit * 3f)
                    )
                    drawRoundRect(
                        color = animTopPrimary,
                        topLeft = Offset(cx - unit * 15f, headCenterY + headRy + unit * 3.5f),
                        size = Size(unit * 30f, unit * 15f),
                        cornerRadius = CornerRadius(unit * 6f)
                    )
                    drawRoundRect(
                        color = OutlineColor,
                        topLeft = Offset(cx - unit * 15f, headCenterY + headRy + unit * 3.5f),
                        size = Size(unit * 30f, unit * 15f),
                        cornerRadius = CornerRadius(unit * 6f),
                        style = Stroke(width = unit * 0.85f)
                    )
                }

                // 4. Necklace jewelry
                if (jewelry?.visualType == AccessoryVisualType.PEARL_NECKLACE) {
                    val neckY = headCenterY + headRy + unit * 2.2f
                    for (i in -3..3) {
                        val px = cx + i * unit * 2.1f
                        val py = neckY + (1f - (i * i) / 14f) * unit * 1.4f
                        drawCircle(color = Color(0xFFFFFBF7), radius = unit * 1.05f, center = Offset(px, py))
                        drawCircle(color = OutlineColor, radius = unit * 1.05f, center = Offset(px, py), style = Stroke(unit * 0.35f))
                    }
                    drawCircle(color = jewelry.accentColor, radius = unit * 1.4f, center = Offset(cx, neckY + unit * 2.6f))
                }

                // 5-8. Head, Face, Bangs & Head Accessories with subtle natural head tilt
                val stateHeadTilt = when (expression) {
                    AvatarExpression.SAD -> -3.5f
                    AvatarExpression.SHOPPING -> 3.0f
                    AvatarExpression.EXCITED -> headTilt * 1.4f
                    else -> headTilt
                }
                withTransform({
                    rotate(degrees = stateHeadTilt, pivot = Offset(cx, headCenterY + headRy * 0.8f))
                }) {
                    drawHeadAndRightEar(cx, headCenterY, headRx, headRy, unit, jewelry)

                    val effectiveExpr = when {
                        beachActivity == BeachActivity.SUNBATHING -> AvatarExpression.RELAXED
                        beachActivity == BeachActivity.COCKTAIL && sipAnim.value > 0.25f -> AvatarExpression.SIPPING
                        beachActivity == BeachActivity.PHOTO_MODE && beachPose == BeachPose.STAR -> AvatarExpression.WINK
                        gymExercise != null -> AvatarExpression.WORKOUT
                        else -> expression
                    }
                    drawFaceAndMakeup(
                        cx = cx,
                        headY = headCenterY,
                        headRx = headRx,
                        headRy = headRy,
                        unit = unit,
                        hairShadeColor = animHairShade,
                        eyeshadowColor = animEyeshadow,
                        eyeshadowSecondary = animEyeshadowSec,
                        eyeshadowIntensity = animEyeshadowAlpha,
                        blushColor = animBlush,
                        blushIntensity = animBlushAlpha,
                        lashStyle = eyelashes.lashStyle,
                        lashColor = animLashColor,
                        lipColor = animLipColor,
                        lipHighlight = animLipHigh,
                        lipIntensity = animLipAlpha,
                        expression = effectiveExpr,
                        isBlinking = isBlinking,
                        isFatigued = isFatigued
                    )

                    drawFrontHair(
                        cx = cx,
                        headY = headCenterY,
                        headRx = headRx,
                        headRy = headRy,
                        unit = unit,
                        style = appearance.hairStyle,
                        baseColor = animHairBase,
                        shadeColor = animHairShade,
                        highlightColor = animHairHigh,
                        hairSway = hairSway
                    )

                    if (eyewear != null) {
                        drawEyewearOrAudio(
                            cx = cx,
                            headY = headCenterY,
                            headRx = headRx,
                            headRy = headRy,
                            unit = unit,
                            type = eyewear.visualType,
                            primary = eyewear.primaryColor,
                            accent = eyewear.accentColor
                        )
                    }
                }
            }

            // Swimming water waves & animated splash droplets
            if (beachActivity == BeachActivity.SWIMMING && !faceZoom) {
                drawBeachWaterOverlay(w, h, unit, swimWave)
            }
        }
    }
}

private fun DrawScope.drawBeachLounger(w: Float, h: Float, unit: Float, breath: Float) {
    val cx = w * 0.5f
    drawRoundRect(
        color = Color(0xFFFFD6E8),
        topLeft = Offset(cx - unit * 28f, h * 0.68f + breath * unit * 0.3f),
        size = Size(unit * 56f, unit * 18f),
        cornerRadius = CornerRadius(unit * 6f)
    )
    drawRoundRect(
        color = Color(0xFFFFE999),
        topLeft = Offset(cx - unit * 25f, h * 0.70f + breath * unit * 0.3f),
        size = Size(unit * 50f, unit * 14f),
        cornerRadius = CornerRadius(unit * 4f)
    )
    drawRoundRect(
        color = OutlineColor,
        topLeft = Offset(cx - unit * 28f, h * 0.68f + breath * unit * 0.3f),
        size = Size(unit * 56f, unit * 18f),
        cornerRadius = CornerRadius(unit * 6f),
        style = Stroke(width = unit * 0.85f)
    )
}

private fun DrawScope.drawBeachWaterOverlay(w: Float, h: Float, unit: Float, phase: Float) {
    val waterTop = h * 0.64f
    val path = Path().apply {
        moveTo(0f, h)
        lineTo(0f, waterTop)
        val segments = 14
        for (i in 0..segments) {
            val x = w * i / segments
            val y = waterTop + sin(phase + i * 0.85f) * unit * 2.4f
            lineTo(x, y)
        }
        lineTo(w, h)
        close()
    }
    drawPath(
        path = path,
        brush = Brush.verticalGradient(colors = listOf(Color(0xAA6FE3FF), Color(0xDD2EBCE6)))
    )
    for (i in 0..6) {
        val fx = w * (0.1f + i * 0.14f)
        val fy = waterTop + sin(phase + i * 1.1f) * unit * 2.2f + unit * 1.5f
        drawOval(
            color = Color(0xCCFFFFFF),
            topLeft = Offset(fx, fy),
            size = Size(unit * 6f, unit * 1.5f)
        )
    }
    // Splash droplets
    for (s in 0..4) {
        val splashProgress = ((phase + s * 1.25f) % (2 * PI).toFloat()) / (2 * PI).toFloat()
        val sx = w * (0.28f + s * 0.11f)
        val sy = waterTop - sin(splashProgress * PI.toFloat()) * unit * 7.5f
        drawCircle(
            color = Color.White.copy(alpha = (1f - splashProgress) * 0.85f),
            radius = unit * 1.1f,
            center = Offset(sx, sy)
        )
    }
}

private fun DrawScope.drawBackHair(
    cx: Float,
    headY: Float,
    headRx: Float,
    headRy: Float,
    unit: Float,
    style: HairStyle,
    baseColor: Color,
    shadeColor: Color
) {
    val strokeW = unit * 1.0f
    when (style) {
        HairStyle.LONG_WAVY, HairStyle.SLEEK_STRAIGHT -> {
            val hairBottom = if (style == HairStyle.SLEEK_STRAIGHT) headY + headRy * 2.0f else headY + headRy * 1.72f
            val spread = if (style == HairStyle.LONG_WAVY) headRx * 1.24f else headRx * 1.16f
            val path = Path().apply {
                moveTo(cx - headRx * 1.02f, headY - headRy * 0.18f)
                cubicTo(
                    cx - spread * 1.12f, headY + headRy * 0.5f,
                    cx - spread * 1.16f, hairBottom - unit * 6f,
                    cx - spread * 0.92f, hairBottom - unit * 2f
                )
                quadraticTo(cx - spread * 0.72f, hairBottom + unit * 3.5f, cx - spread * 0.58f, hairBottom - unit * 3f)
                quadraticTo(cx - spread * 0.44f, hairBottom + unit * 2.5f, cx - headRx * 0.25f, hairBottom - unit * 4f)
                lineTo(cx + headRx * 0.25f, hairBottom - unit * 4f)
                quadraticTo(cx + spread * 0.44f, hairBottom + unit * 2.5f, cx + spread * 0.60f, hairBottom - unit * 2.5f)
                quadraticTo(cx + spread * 0.78f, hairBottom + unit * 3.8f, cx + spread * 0.96f, hairBottom - unit * 1.5f)
                cubicTo(
                    cx + spread * 1.18f, hairBottom - unit * 6f,
                    cx + spread * 1.14f, headY + headRy * 0.5f,
                    cx + headRx * 1.02f, headY - headRy * 0.18f
                )
                close()
            }
            drawPath(path, brush = Brush.verticalGradient(listOf(baseColor, shadeColor)))
            drawPath(path, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))

            drawLine(
                color = shadeColor,
                start = Offset(cx - spread * 0.74f, headY + headRy * 0.95f),
                end = Offset(cx - spread * 0.72f, hairBottom - unit * 2.5f),
                strokeWidth = unit * 0.6f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = shadeColor,
                start = Offset(cx + spread * 0.76f, headY + headRy * 0.95f),
                end = Offset(cx + spread * 0.78f, hairBottom - unit * 2f),
                strokeWidth = unit * 0.6f,
                cap = StrokeCap.Round
            )
        }
        HairStyle.TWIN_TAILS, HairStyle.BRAIDED_TAILS -> {
            val tailLen = headRy * 1.8f
            listOf(-1f, 1f).forEach { dir ->
                val anchorX = cx + dir * headRx * 0.94f
                val anchorY = headY - headRy * 0.1f
                if (style == HairStyle.TWIN_TAILS) {
                    val tailPath = Path().apply {
                        moveTo(anchorX, anchorY)
                        cubicTo(
                            anchorX + dir * unit * 11f, anchorY + unit * 5f,
                            anchorX + dir * unit * 13f, anchorY + tailLen * 0.7f,
                            anchorX + dir * unit * 6f, anchorY + tailLen
                        )
                        quadraticTo(anchorX + dir * unit * 2f, anchorY + tailLen - unit * 5f, anchorX, anchorY + unit * 8f)
                        close()
                    }
                    drawPath(tailPath, brush = Brush.verticalGradient(listOf(baseColor, shadeColor)))
                    drawPath(tailPath, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))
                } else {
                    for (seg in 0..3) {
                        val sy = anchorY + unit * 3f + seg * unit * 7.5f
                        val sx = anchorX + dir * (unit * 5.2f + (seg % 2) * unit * 1.2f)
                        drawOval(
                            color = if (seg % 2 == 0) baseColor else shadeColor,
                            topLeft = Offset(sx - unit * 3.8f, sy),
                            size = Size(unit * 7.6f, unit * 8.5f)
                        )
                        drawOval(
                            color = OutlineColor,
                            topLeft = Offset(sx - unit * 3.8f, sy),
                            size = Size(unit * 7.6f, unit * 8.5f),
                            style = Stroke(width = strokeW * 0.85f)
                        )
                    }
                }
                drawCircle(color = Color(0xFFFF8AB4), radius = unit * 2.5f, center = Offset(anchorX + dir * unit * 1.5f, anchorY + unit * 1.5f))
                drawCircle(color = OutlineColor, radius = unit * 2.5f, center = Offset(anchorX + dir * unit * 1.5f, anchorY + unit * 1.5f), style = Stroke(unit * 0.65f))
            }
        }
        HairStyle.HIGH_BUN -> {
            drawCircle(color = baseColor, radius = unit * 9.5f, center = Offset(cx, headY - headRy * 1.15f))
            drawCircle(color = OutlineColor, radius = unit * 9.5f, center = Offset(cx, headY - headRy * 1.15f), style = Stroke(strokeW))
            drawRoundRect(
                color = Color(0xFFFF9EC4),
                topLeft = Offset(cx - unit * 6f, headY - headRy * 0.94f),
                size = Size(unit * 12f, unit * 2.8f),
                cornerRadius = CornerRadius(unit * 1.4f)
            )
        }
        HairStyle.DOUBLE_BUNS -> {
            listOf(-1f, 1f).forEach { dir ->
                val bx = cx + dir * headRx * 0.72f
                val by = headY - headRy * 0.94f
                drawCircle(color = baseColor, radius = unit * 7.5f, center = Offset(bx, by))
                drawCircle(color = OutlineColor, radius = unit * 7.5f, center = Offset(bx, by), style = Stroke(strokeW))
                drawCircle(color = Color(0xFFD5BEFF), radius = unit * 2.2f, center = Offset(bx - dir * unit * 2.5f, by + unit * 4.5f))
            }
        }
        HairStyle.CUTE_BOB -> {
            val bobPath = Path().apply {
                moveTo(cx - headRx * 1.0f, headY - headRy * 0.2f)
                quadraticTo(cx - headRx * 1.2f, headY + headRy * 0.95f, cx - headRx * 0.8f, headY + headRy * 1.25f)
                lineTo(cx + headRx * 0.8f, headY + headRy * 1.25f)
                quadraticTo(cx + headRx * 1.2f, headY + headRy * 0.95f, cx + headRx * 1.0f, headY - headRy * 0.2f)
                close()
            }
            drawPath(bobPath, brush = Brush.verticalGradient(listOf(baseColor, shadeColor)))
            drawPath(bobPath, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))
        }
    }
}

private fun DrawScope.drawBodyAndOutfit(
    cx: Float,
    h: Float,
    unit: Float,
    topStyle: TopStyle,
    topPrimary: Color,
    topAccent: Color,
    bottomStyle: BottomStyle,
    botPrimary: Color,
    botAccent: Color,
    shoeStyle: ShoeStyle,
    shoePrimary: Color,
    shoeAccent: Color,
    jewelry: com.example.model.AccessoryItem?,
    techHand: com.example.model.AccessoryItem?,
    bag: com.example.model.AccessoryItem?,
    gymExercise: GymExercise?,
    workoutPulse: Float,
    isWalking: Boolean,
    beachActivity: BeachActivity,
    beachPose: BeachPose,
    cocktailType: CocktailType?,
    sipProgress: Float,
    swimWave: Float,
    idleBreath: Float
) {
    val strokeW = unit * 0.95f
    val neckTop = h * 0.495f
    val squatBend = if (gymExercise == GymExercise.SQUATS) workoutPulse * unit * 3.5f else 0f
    val waistY = h * 0.675f + idleBreath * unit * 0.35f
    val feetY = h * 0.87f - squatBend * 0.5f

    // Stride offsets for walking / running cardio
    val leftLegLift = when {
        gymExercise == GymExercise.CARDIO -> sin(swimWave * 1.8f).coerceAtLeast(0f) * unit * 4.5f
        isWalking -> sin(swimWave * 1.4f).coerceAtLeast(0f) * unit * 3.2f
        else -> 0f
    }
    val rightLegLift = when {
        gymExercise == GymExercise.CARDIO -> (-sin(swimWave * 1.8f)).coerceAtLeast(0f) * unit * 4.5f
        isWalking -> (-sin(swimWave * 1.4f)).coerceAtLeast(0f) * unit * 3.2f
        else -> 0f
    }

    drawRoundRect(
        color = SkinBase,
        topLeft = Offset(cx - unit * 3.6f, neckTop - unit * 1.8f),
        size = Size(unit * 7.2f, unit * 5.2f),
        cornerRadius = CornerRadius(unit * 2f)
    )
    drawOval(
        color = SkinShadow,
        topLeft = Offset(cx - unit * 3.5f, neckTop - unit * 0.2f),
        size = Size(unit * 7.0f, unit * 2.5f)
    )

    // Legs
    val leftLegX = cx - unit * 5.3f - squatBend * 0.4f
    val rightLegX = cx + unit * 5.3f + squatBend * 0.4f
    val legWidth = unit * 6.5f
    listOf(Pair(leftLegX, leftLegLift), Pair(rightLegX, rightLegLift)).forEach { (lx, lift) ->
        drawRoundRect(
            color = SkinBase,
            topLeft = Offset(lx - legWidth * 0.42f, waistY),
            size = Size(legWidth * 0.84f, (feetY - lift) - waistY + unit * 1.8f),
            cornerRadius = CornerRadius(unit * 2.2f)
        )
        drawRoundRect(
            color = OutlineColor,
            topLeft = Offset(lx - legWidth * 0.42f, waistY),
            size = Size(legWidth * 0.84f, (feetY - lift) - waistY + unit * 1.8f),
            cornerRadius = CornerRadius(unit * 2.2f),
            style = Stroke(width = strokeW * 0.85f)
        )
    }

    // Bottom clothing
    when (bottomStyle) {
        BottomStyle.JEANS, BottomStyle.WIDE_PANTS, BottomStyle.SPORT_LEGGINGS -> {
            val wMul = if (bottomStyle == BottomStyle.WIDE_PANTS) 1.24f else 1.16f
            val pantsPath = Path().apply {
                moveTo(cx - unit * 10.6f, waistY - unit * 1.4f)
                lineTo(cx + unit * 10.6f, waistY - unit * 1.4f)
                lineTo(cx + unit * 11.4f, waistY + unit * 4.5f)
                lineTo(cx + unit * 9.8f * wMul * 0.9f + squatBend * 0.4f, feetY - rightLegLift + unit * 0.6f)
                lineTo(cx + unit * 1.4f + squatBend * 0.2f, feetY - rightLegLift + unit * 0.6f)
                lineTo(cx, waistY + unit * 7.8f)
                lineTo(cx - unit * 1.4f - squatBend * 0.2f, feetY - leftLegLift + unit * 0.6f)
                lineTo(cx - unit * 9.8f * wMul * 0.9f - squatBend * 0.4f, feetY - leftLegLift + unit * 0.6f)
                lineTo(cx - unit * 11.4f, waistY + unit * 4.5f)
                close()
            }
            drawPath(pantsPath, color = botPrimary)
            drawPath(pantsPath, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))

            if (bottomStyle == BottomStyle.JEANS) {
                drawLine(color = botAccent, start = Offset(cx - unit * 10.6f, waistY + unit * 1.4f), end = Offset(cx + unit * 10.6f, waistY + unit * 1.4f), strokeWidth = unit * 0.6f)
                drawCircle(color = botAccent, radius = unit * 0.68f, center = Offset(cx, waistY + unit * 0.1f))
                listOf(-6.2f, -2.6f, 2.6f, 6.2f).forEach { bx ->
                    drawLine(color = botAccent, start = Offset(cx + unit * bx, waistY - unit * 1.3f), end = Offset(cx + unit * bx, waistY + unit * 1.3f), strokeWidth = unit * 0.65f)
                }
                drawLine(color = botAccent, start = Offset(cx - unit * 0.5f, waistY + unit * 1.4f), end = Offset(cx - unit * 0.5f, waistY + unit * 5.8f), strokeWidth = unit * 0.6f)
                drawArc(
                    color = botAccent,
                    startAngle = 5f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(cx - unit * 10.4f, waistY + unit * 0.8f),
                    size = Size(unit * 4.8f, unit * 4.2f),
                    style = Stroke(width = unit * 0.6f)
                )
                drawArc(
                    color = botAccent,
                    startAngle = 95f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(cx + unit * 5.6f, waistY + unit * 0.8f),
                    size = Size(unit * 4.8f, unit * 4.2f),
                    style = Stroke(width = unit * 0.6f)
                )
            } else if (bottomStyle == BottomStyle.SPORT_LEGGINGS) {
                drawLine(color = botAccent, start = Offset(cx - unit * 8.8f, waistY + unit * 2f), end = Offset(cx - unit * 8.2f, feetY - leftLegLift), strokeWidth = unit * 0.9f)
                drawLine(color = botAccent, start = Offset(cx + unit * 8.8f, waistY + unit * 2f), end = Offset(cx + unit * 8.2f, feetY - rightLegLift), strokeWidth = unit * 0.9f)
            }
        }
        BottomStyle.DENIM_SHORTS, BottomStyle.BEACH_SHORTS, BottomStyle.SPORT_SHORTS -> {
            drawRoundRect(
                color = botPrimary,
                topLeft = Offset(cx - unit * 10.6f, waistY - unit * 1f),
                size = Size(unit * 21.2f, unit * 5f),
                cornerRadius = CornerRadius(unit * 2f)
            )
            listOf(-1f, 1f).forEach { dir ->
                val px = cx + dir * unit * 5.3f
                drawRoundRect(
                    color = botPrimary,
                    topLeft = Offset(px - unit * 3.9f, waistY + unit * 1f),
                    size = Size(unit * 7.8f, unit * 8f),
                    cornerRadius = CornerRadius(unit * 1.8f)
                )
                drawRoundRect(
                    color = OutlineColor,
                    topLeft = Offset(px - unit * 3.9f, waistY + unit * 1f),
                    size = Size(unit * 7.8f, unit * 8f),
                    cornerRadius = CornerRadius(unit * 1.8f),
                    style = Stroke(width = strokeW)
                )
            }
        }
        BottomStyle.PLEATED_SKIRT, BottomStyle.TULLE_SKIRT -> {
            val skirtPath = Path().apply {
                moveTo(cx - unit * 10f, waistY - unit * 1f)
                lineTo(cx + unit * 10f, waistY - unit * 1f)
                lineTo(cx + unit * 15.2f, waistY + unit * 11f)
                quadraticTo(cx, waistY + unit * 13f, cx - unit * 15.2f, waistY + unit * 11f)
                close()
            }
            drawPath(skirtPath, color = botPrimary)
            for (i in -2..2) {
                drawLine(
                    color = botAccent,
                    start = Offset(cx + i * unit * 3.5f, waistY + unit * 0.5f),
                    end = Offset(cx + i * unit * 4.8f, waistY + unit * 11f),
                    strokeWidth = unit * 0.7f
                )
            }
            drawPath(skirtPath, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))
        }
    }

    drawShoes(cx, feetY, leftLegLift, rightLegLift, squatBend * 0.4f, unit, shoeStyle, shoePrimary, shoeAccent)

    // Arms animation per activity/state
    val armLiftLeft = when {
        gymExercise == GymExercise.SQUATS -> -58f * workoutPulse + 10f
        gymExercise == GymExercise.PUSHUPS -> -30f - workoutPulse * 25f
        gymExercise == GymExercise.CARDIO -> sin(swimWave * 1.8f) * 48f - 15f
        isWalking -> sin(swimWave * 1.4f) * 28f
        beachActivity == BeachActivity.SWIMMING -> sin(swimWave) * 42f - 30f
        beachActivity == BeachActivity.PHOTO_MODE && beachPose == BeachPose.PEACE -> -112f
        beachActivity == BeachActivity.PHOTO_MODE && beachPose == BeachPose.HEART -> -128f
        beachActivity == BeachActivity.PHOTO_MODE && beachPose == BeachPose.JUMP -> -132f
        else -> 11f + idleBreath * 1.8f
    }
    val armLiftRight = when {
        gymExercise == GymExercise.SQUATS -> 58f * workoutPulse - 10f
        gymExercise == GymExercise.PUSHUPS -> 30f + workoutPulse * 25f
        gymExercise == GymExercise.CARDIO -> -sin(swimWave * 1.8f) * 48f + 15f
        isWalking -> -sin(swimWave * 1.4f) * 28f
        beachActivity == BeachActivity.SWIMMING -> cos(swimWave) * 42f + 30f
        beachActivity == BeachActivity.PHOTO_MODE && beachPose == BeachPose.HEART -> 128f
        beachActivity == BeachActivity.PHOTO_MODE && beachPose == BeachPose.JUMP -> 132f
        beachActivity == BeachActivity.COCKTAIL -> 55f + sipProgress * 62f
        techHand != null -> 48f
        else -> -11f - idleBreath * 1.8f
    }

    val shoulderY = neckTop + unit * 3.6f + idleBreath * unit * 0.4f
    withTransform({
        rotate(degrees = armLiftLeft, pivot = Offset(cx - unit * 10.6f, shoulderY))
    }) {
        drawSleeveAndHand(cx - unit * 12.2f, shoulderY, unit, topStyle, topPrimary, topAccent)
    }
    withTransform({
        rotate(degrees = armLiftRight, pivot = Offset(cx + unit * 10.6f, shoulderY))
    }) {
        drawSleeveAndHand(cx + unit * 12.2f, shoulderY, unit, topStyle, topPrimary, topAccent)
        if (jewelry?.visualType == AccessoryVisualType.APPLE_WATCH) {
            drawRoundRect(
                color = jewelry.primaryColor,
                topLeft = Offset(cx + unit * 10.5f, shoulderY + unit * 9.8f),
                size = Size(unit * 3.4f, unit * 1.8f),
                cornerRadius = CornerRadius(unit * 0.6f)
            )
            drawRoundRect(
                color = jewelry.accentColor,
                topLeft = Offset(cx + unit * 11.2f, shoulderY + unit * 9.5f),
                size = Size(unit * 2.1f, unit * 2.2f),
                cornerRadius = CornerRadius(unit * 0.5f)
            )
        }
        // Cocktail glass moves smoothly with right arm toward Tania's mouth!
        if (beachActivity == BeachActivity.COCKTAIL && cocktailType != null) {
            drawCocktailInHand(cx + unit * 14.5f, shoulderY + unit * 11f, unit, cocktailType)
        }
    }

    drawTop(cx, neckTop + unit * 1.4f + idleBreath * unit * 0.3f, waistY, unit, topStyle, topPrimary, topAccent)

    if (bag != null && bag.visualType != AccessoryVisualType.MINI_BACKPACK) {
        drawHandbag(cx, shoulderY, waistY, unit, bag)
    }

    if (techHand != null && beachActivity != BeachActivity.COCKTAIL) {
        drawTechInHand(cx + unit * 17f, shoulderY + unit * 5f, unit, techHand)
    }
}

private fun DrawScope.drawSleeveAndHand(
    x: Float,
    y: Float,
    unit: Float,
    topStyle: TopStyle,
    topPrimary: Color,
    topAccent: Color
) {
    val strokeW = unit * 0.9f
    val isShortSleeve = topStyle == TopStyle.TSHIRT_HEART || topStyle == TopStyle.CROP_TOP || topStyle == TopStyle.SPORT_TOP

    drawOval(color = SkinBase, topLeft = Offset(x - unit * 2.2f, y + unit * 10.2f), size = Size(unit * 4.4f, unit * 4.0f))
    drawOval(color = OutlineColor, topLeft = Offset(x - unit * 2.2f, y + unit * 10.2f), size = Size(unit * 4.4f, unit * 4.0f), style = Stroke(strokeW * 0.85f))

    if (isShortSleeve) {
        drawRoundRect(
            color = SkinBase,
            topLeft = Offset(x - unit * 2.1f, y),
            size = Size(unit * 4.2f, unit * 11.2f),
            cornerRadius = CornerRadius(unit * 2.1f)
        )
        drawRoundRect(
            color = OutlineColor,
            topLeft = Offset(x - unit * 2.1f, y),
            size = Size(unit * 4.2f, unit * 11.2f),
            cornerRadius = CornerRadius(unit * 2.1f),
            style = Stroke(width = strokeW * 0.85f)
        )
    }

    val sleeveLen = if (isShortSleeve) unit * 5.2f else unit * 10.8f
    drawRoundRect(
        color = topPrimary,
        topLeft = Offset(x - unit * 3.1f, y - unit * 0.5f),
        size = Size(unit * 6.2f, sleeveLen),
        cornerRadius = CornerRadius(unit * 2.6f)
    )
    if (!isShortSleeve && topStyle == TopStyle.KNIT_SWEATER) {
        drawRoundRect(
            color = topAccent,
            topLeft = Offset(x - unit * 2.7f, y + sleeveLen - unit * 2.2f),
            size = Size(unit * 5.4f, unit * 2.2f),
            cornerRadius = CornerRadius(unit * 1.0f)
        )
    }
    drawRoundRect(
        color = OutlineColor,
        topLeft = Offset(x - unit * 3.1f, y - unit * 0.5f),
        size = Size(unit * 6.2f, sleeveLen),
        cornerRadius = CornerRadius(unit * 2.6f),
        style = Stroke(width = strokeW)
    )
}

private fun DrawScope.drawTop(
    cx: Float,
    topY: Float,
    waistY: Float,
    unit: Float,
    topStyle: TopStyle,
    topPrimary: Color,
    topAccent: Color
) {
    val strokeW = unit * 0.95f
    val bottomY = if (topStyle == TopStyle.CROP_TOP || topStyle == TopStyle.SPORT_TOP) {
        waistY - unit * 1.4f
    } else {
        waistY + unit * 1.5f
    }
    val torsoPath = Path().apply {
        moveTo(cx - unit * 10.2f, topY)
        quadraticTo(cx, topY + unit * 1.4f, cx + unit * 10.2f, topY)
        cubicTo(cx + unit * 12.2f, topY + unit * 6f, cx + unit * 12.4f, bottomY - unit * 2f, cx + unit * 11.2f, bottomY)
        quadraticTo(cx, bottomY + unit * 1.6f, cx - unit * 11.2f, bottomY)
        cubicTo(cx - unit * 12.4f, bottomY - unit * 2f, cx - unit * 12.2f, topY + unit * 6f, cx - unit * 10.2f, topY)
        close()
    }
    drawPath(torsoPath, color = topPrimary)
    drawPath(torsoPath, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))

    when (topStyle) {
        TopStyle.KNIT_SWEATER -> {
            drawArc(
                color = topAccent,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - unit * 4.5f, topY - unit * 1.2f),
                size = Size(unit * 9f, unit * 4.2f),
                style = Stroke(width = unit * 1.6f)
            )
            drawRoundRect(
                color = topAccent,
                topLeft = Offset(cx - unit * 11.0f, bottomY - unit * 2.5f),
                size = Size(unit * 22.0f, unit * 2.6f),
                cornerRadius = CornerRadius(unit * 0.9f)
            )
            for (i in -4..4) {
                drawLine(
                    color = OutlineColor.copy(alpha = 0.45f),
                    start = Offset(cx + i * unit * 2.2f, bottomY - unit * 2.3f),
                    end = Offset(cx + i * unit * 2.2f, bottomY - unit * 0.2f),
                    strokeWidth = unit * 0.45f
                )
            }
        }
        TopStyle.HOODIE -> {
            drawLine(color = topAccent, start = Offset(cx - unit * 2f, topY + unit * 2f), end = Offset(cx - unit * 2.2f, topY + unit * 7f), strokeWidth = unit * 0.8f, cap = StrokeCap.Round)
            drawLine(color = topAccent, start = Offset(cx + unit * 2f, topY + unit * 2f), end = Offset(cx + unit * 2.2f, topY + unit * 7f), strokeWidth = unit * 0.8f, cap = StrokeCap.Round)
            drawHeart(Offset(cx, topY + unit * 9.5f), unit * 2.6f, topAccent)
        }
        TopStyle.TSHIRT_HEART, TopStyle.CHERRY_BLOUSE -> {
            drawHeart(Offset(cx, topY + unit * 8f), unit * 2.5f, topAccent)
        }
        TopStyle.BOW_SHIRT -> {
            drawHeart(Offset(cx - unit * 1.6f, topY + unit * 3.5f), unit * 1.5f, topAccent)
            drawHeart(Offset(cx + unit * 1.6f, topY + unit * 3.5f), unit * 1.5f, topAccent)
        }
        TopStyle.CARDIGAN -> {
            drawLine(color = OutlineColor, start = Offset(cx, topY + unit * 1.5f), end = Offset(cx, bottomY), strokeWidth = unit * 0.7f)
            for (i in 0..2) {
                drawCircle(color = topAccent, radius = unit * 0.9f, center = Offset(cx - unit * 1.4f, topY + unit * 4.5f + i * unit * 4f))
            }
        }
        else -> {
            drawLine(
                color = topAccent,
                start = Offset(cx - unit * 5f, topY + unit * 6f),
                end = Offset(cx + unit * 5f, topY + unit * 6f),
                strokeWidth = unit * 1.0f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawShoes(
    cx: Float,
    feetY: Float,
    leftLift: Float,
    rightLift: Float,
    spreadX: Float,
    unit: Float,
    shoeStyle: ShoeStyle,
    shoePrimary: Color,
    shoeAccent: Color
) {
    val strokeW = unit * 0.9f
    listOf(Triple(-1f, leftLift, -spreadX), Triple(1f, rightLift, spreadX)).forEach { (dir, lift, dx) ->
        val sx = cx + dir * unit * 5.6f + dx
        val sy = feetY - lift
        val bootOffset = if (shoeStyle == ShoeStyle.WARM_BOOTS || shoeStyle == ShoeStyle.CREAM_ANKLE_BOOTS) unit * 2.6f else 0f
        if (bootOffset > 0f) {
            drawRoundRect(
                color = shoePrimary,
                topLeft = Offset(sx - unit * 3.6f, sy - bootOffset),
                size = Size(unit * 7.2f, unit * 5f),
                cornerRadius = CornerRadius(unit * 1.5f)
            )
            drawRoundRect(
                color = OutlineColor,
                topLeft = Offset(sx - unit * 3.6f, sy - bootOffset),
                size = Size(unit * 7.2f, unit * 5f),
                cornerRadius = CornerRadius(unit * 1.5f),
                style = Stroke(width = strokeW * 0.85f)
            )
        }
        drawRoundRect(
            color = shoePrimary,
            topLeft = Offset(sx - unit * 4.3f, sy),
            size = Size(unit * 8.6f, unit * 4.5f),
            cornerRadius = CornerRadius(unit * 2.2f)
        )
        if (shoeStyle == ShoeStyle.WHITE_SNEAKERS) {
            drawRoundRect(
                color = Color(0xFFDCE2F2),
                topLeft = Offset(sx - unit * 2.4f, sy + unit * 0.4f),
                size = Size(unit * 4.8f, unit * 2.0f),
                cornerRadius = CornerRadius(unit * 0.8f)
            )
        }
        drawRoundRect(
            color = if (shoeStyle == ShoeStyle.WHITE_SNEAKERS) Color(0xFFF3ECE7) else shoeAccent,
            topLeft = Offset(sx - unit * 4.1f, sy + unit * 3.0f),
            size = Size(unit * 8.2f, unit * 1.5f),
            cornerRadius = CornerRadius(unit * 0.75f)
        )
        drawRoundRect(
            color = OutlineColor,
            topLeft = Offset(sx - unit * 4.3f, sy),
            size = Size(unit * 8.6f, unit * 4.5f),
            cornerRadius = CornerRadius(unit * 2.2f),
            style = Stroke(width = strokeW)
        )
        if (shoeStyle == ShoeStyle.WHITE_SNEAKERS || shoeStyle == ShoeStyle.PINK_RUNNERS) {
            drawLine(color = OutlineColor, start = Offset(sx - unit * 1.5f, sy + unit * 1.2f), end = Offset(sx + unit * 1.5f, sy + unit * 1.2f), strokeWidth = unit * 0.55f)
            drawLine(color = OutlineColor, start = Offset(sx - unit * 1.5f, sy + unit * 2.0f), end = Offset(sx + unit * 1.5f, sy + unit * 2.0f), strokeWidth = unit * 0.55f)
        }
    }
}

private fun DrawScope.drawHandbag(
    cx: Float,
    shoulderY: Float,
    waistY: Float,
    unit: Float,
    bag: com.example.model.AccessoryItem
) {
    drawLine(
        color = bag.accentColor,
        start = Offset(cx + unit * 7f, shoulderY - unit * 2f),
        end = Offset(cx - unit * 11f, waistY + unit * 3f),
        strokeWidth = unit * 0.9f
    )
    drawRoundRect(
        color = bag.primaryColor,
        topLeft = Offset(cx - unit * 16.5f, waistY + unit * 1.5f),
        size = Size(unit * 9f, unit * 7.5f),
        cornerRadius = CornerRadius(unit * 2f)
    )
    drawRoundRect(
        color = OutlineColor,
        topLeft = Offset(cx - unit * 16.5f, waistY + unit * 1.5f),
        size = Size(unit * 9f, unit * 7.5f),
        cornerRadius = CornerRadius(unit * 2f),
        style = Stroke(width = unit * 0.85f)
    )
    drawCircle(color = bag.accentColor, radius = unit * 1.0f, center = Offset(cx - unit * 12f, waistY + unit * 4.5f))
}

private fun DrawScope.drawTechInHand(
    x: Float,
    y: Float,
    unit: Float,
    tech: com.example.model.AccessoryItem
) {
    when (tech.visualType) {
        AccessoryVisualType.IPHONE -> {
            drawRoundRect(tech.primaryColor, Offset(x - unit * 2.8f, y - unit * 4.8f), Size(unit * 5.6f, unit * 9.5f), CornerRadius(unit * 1.3f))
            drawRoundRect(OutlineColor, Offset(x - unit * 2.8f, y - unit * 4.8f), Size(unit * 5.6f, unit * 9.5f), CornerRadius(unit * 1.3f), style = Stroke(unit * 0.7f))
            drawRoundRect(tech.accentColor, Offset(x - unit * 2.1f, y - unit * 4.1f), Size(unit * 2.4f, unit * 2.4f), CornerRadius(unit * 0.6f))
            drawCircle(OutlineColor, radius = unit * 0.45f, center = Offset(x - unit * 1.3f, y - unit * 3.3f))
            drawCircle(OutlineColor, radius = unit * 0.45f, center = Offset(x - unit * 0.5f, y - unit * 2.5f))
        }
        AccessoryVisualType.IPAD -> {
            drawRoundRect(tech.primaryColor, Offset(x - unit * 4.2f, y - unit * 6f), Size(unit * 8.4f, unit * 11f), CornerRadius(unit * 1.3f))
            drawRoundRect(tech.accentColor, Offset(x - unit * 3.3f, y - unit * 5f), Size(unit * 6.6f, unit * 9f), CornerRadius(unit * 0.8f))
            drawRoundRect(OutlineColor, Offset(x - unit * 4.2f, y - unit * 6f), Size(unit * 8.4f, unit * 11f), CornerRadius(unit * 1.3f), style = Stroke(unit * 0.75f))
        }
        AccessoryVisualType.MACBOOK -> {
            drawRoundRect(tech.primaryColor, Offset(x - unit * 5.2f, y - unit * 5.5f), Size(unit * 10.4f, unit * 7.6f), CornerRadius(unit * 1.1f))
            drawRoundRect(OutlineColor, Offset(x - unit * 5.2f, y - unit * 5.5f), Size(unit * 10.4f, unit * 7.6f), CornerRadius(unit * 1.1f), style = Stroke(unit * 0.75f))
            drawCircle(tech.accentColor, radius = unit * 1.1f, center = Offset(x, y - unit * 1.7f))
        }
        else -> Unit
    }
}

private fun DrawScope.drawCocktailInHand(
    x: Float,
    y: Float,
    unit: Float,
    cocktail: CocktailType
) {
    drawLine(
        color = Color(0xFFFF8AB4),
        start = Offset(x + unit * 1f, y - unit * 2f),
        end = Offset(x + unit * 3.2f, y - unit * 6.5f),
        strokeWidth = unit * 0.9f,
        cap = StrokeCap.Round
    )
    val glass = Path().apply {
        moveTo(x - unit * 3.6f, y - unit * 3f)
        lineTo(x + unit * 3.6f, y - unit * 3f)
        lineTo(x + unit * 2.4f, y + unit * 4.5f)
        lineTo(x - unit * 2.4f, y + unit * 4.5f)
        close()
    }
    drawPath(glass, color = cocktail.glassColor)
    drawPath(glass, color = OutlineColor, style = Stroke(unit * 0.7f, join = StrokeJoin.Round))
    drawCircle(color = cocktail.garnishColor, radius = unit * 1.6f, center = Offset(x - unit * 3f, y - unit * 3f))
}

private fun DrawScope.drawHeadAndRightEar(
    cx: Float,
    headY: Float,
    headRx: Float,
    headRy: Float,
    unit: Float,
    jewelry: com.example.model.AccessoryItem?
) {
    val strokeW = unit * 1.0f

    val rightEarX = cx + headRx * 0.96f
    val rightEarY = headY + headRy * 0.28f
    drawOval(SkinBase, Offset(rightEarX - unit * 3.2f, rightEarY - unit * 3.6f), Size(unit * 6.4f, unit * 7.2f))
    drawOval(OutlineColor, Offset(rightEarX - unit * 3.2f, rightEarY - unit * 3.6f), Size(unit * 6.4f, unit * 7.2f), style = Stroke(strokeW * 0.85f))
    drawArc(SkinShadow, -55f, 120f, false, Offset(rightEarX - unit * 1.6f, rightEarY - unit * 1.6f), Size(unit * 3.2f, unit * 3.2f), style = Stroke(unit * 0.7f))

    if (jewelry?.visualType == AccessoryVisualType.STAR_EARRINGS) {
        drawCircle(jewelry.primaryColor, radius = unit * 1.6f, center = Offset(rightEarX + unit * 0.8f, rightEarY + unit * 3.2f))
        drawCircle(OutlineColor, radius = unit * 1.6f, center = Offset(rightEarX + unit * 0.8f, rightEarY + unit * 3.2f), style = Stroke(unit * 0.45f))
    }

    val headPath = Path().apply {
        moveTo(cx, headY - headRy)
        cubicTo(cx + headRx * 0.85f, headY - headRy, cx + headRx * 1.05f, headY - headRy * 0.15f, cx + headRx * 0.99f, headY + headRy * 0.45f)
        cubicTo(cx + headRx * 0.92f, headY + headRy * 0.92f, cx + headRx * 0.38f, headY + headRy * 1.04f, cx, headY + headRy * 1.04f)
        cubicTo(cx - headRx * 0.38f, headY + headRy * 1.04f, cx - headRx * 0.92f, headY + headRy * 0.92f, cx - headRx * 0.99f, headY + headRy * 0.45f)
        cubicTo(cx - headRx * 1.05f, headY - headRy * 0.15f, cx - headRx * 0.85f, headY - headRy, cx, headY - headRy)
        close()
    }
    drawPath(headPath, color = SkinBase)
    drawPath(headPath, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))
}

private fun DrawScope.drawFaceAndMakeup(
    cx: Float,
    headY: Float,
    headRx: Float,
    headRy: Float,
    unit: Float,
    hairShadeColor: Color,
    eyeshadowColor: Color,
    eyeshadowSecondary: Color,
    eyeshadowIntensity: Float,
    blushColor: Color,
    blushIntensity: Float,
    lashStyle: LashStyle,
    lashColor: Color,
    lipColor: Color,
    lipHighlight: Color,
    lipIntensity: Float,
    expression: AvatarExpression,
    isBlinking: Boolean,
    isFatigued: Boolean
) {
    val eyeOffsetX = headRx * 0.42f
    val eyeY = headY + headRy * 0.24f
    val eyeRx = unit * 5.6f
    val eyeRy = unit * 6.3f
    val gazeShiftX = if (expression == AvatarExpression.SHOPPING) unit * 1.2f else 0f

    listOf(-1f, 1f).forEach { dir ->
        val bx = cx + dir * headRx * 0.56f
        val by = eyeY + eyeRy + unit * 2.1f
        val effectiveBlush = if (isFatigued) (blushIntensity + 0.22f).coerceAtMost(0.95f) else blushIntensity
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(blushColor.copy(alpha = effectiveBlush * 0.9f), Color.Transparent),
                center = Offset(bx, by),
                radius = unit * 6.8f
            ),
            topLeft = Offset(bx - unit * 6.8f, by - unit * 3.8f),
            size = Size(unit * 13.6f, unit * 7.6f)
        )
        for (i in -1..1) {
            val lx = bx + i * unit * 1.45f
            drawLine(
                color = Color(0xFFD66A6A).copy(alpha = 0.78f),
                start = Offset(lx - unit * 0.4f * dir, by + unit * 0.95f),
                end = Offset(lx + unit * 0.55f * dir, by - unit * 0.95f),
                strokeWidth = unit * 0.55f,
                cap = StrokeCap.Round
            )
        }
    }

    listOf(-1f, 1f).forEach { dir ->
        val ex = cx + dir * eyeOffsetX
        val closedEye = isBlinking ||
            expression == AvatarExpression.RELAXED ||
            (expression == AvatarExpression.WINK && dir > 0f)

        // Expression-aware eyebrow angle (worried/sad vs normal)
        val browY = eyeY - eyeRy - unit * 4.4f
        if (expression == AvatarExpression.SAD) {
            drawLine(
                color = hairShadeColor,
                start = Offset(ex - dir * eyeRx * 0.6f, browY - unit * 0.5f),
                end = Offset(ex + dir * eyeRx * 0.7f, browY + unit * 1.5f),
                strokeWidth = unit * 0.8f,
                cap = StrokeCap.Round
            )
        } else {
            drawArc(
                color = hairShadeColor,
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(ex - eyeRx * 0.85f, browY),
                size = Size(eyeRx * 1.7f, unit * 3.2f),
                style = Stroke(width = unit * 0.72f, cap = StrokeCap.Round)
            )
        }

        if (closedEye) {
            drawArc(
                color = OutlineColor,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(ex - eyeRx * 0.95f, eyeY - unit * 1.0f),
                size = Size(eyeRx * 1.9f, unit * 4.0f),
                style = Stroke(width = unit * 1.25f, cap = StrokeCap.Round)
            )
        } else {
            drawArc(
                brush = Brush.verticalGradient(listOf(eyeshadowColor.copy(alpha = eyeshadowIntensity), eyeshadowSecondary.copy(alpha = 0.08f))),
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = true,
                topLeft = Offset(ex - eyeRx * 1.15f, eyeY - eyeRy * 1.22f),
                size = Size(eyeRx * 2.3f, eyeRy * 1.25f)
            )

            drawOval(Color.White, Offset(ex - eyeRx, eyeY - eyeRy), Size(eyeRx * 2f, eyeRy * 2f))
            drawArc(Color(0xFFE7DDE4), 180f, 180f, true, Offset(ex - eyeRx * 0.98f, eyeY - eyeRy * 0.98f), Size(eyeRx * 1.96f, eyeRy * 0.8f))

            val irisRx = eyeRx * 0.82f
            val irisRy = eyeRy * 0.88f
            val ix = ex + gazeShiftX
            drawOval(
                brush = Brush.verticalGradient(listOf(EyeGreenTop, EyeGreenMid, EyeGreenBottom)),
                topLeft = Offset(ix - irisRx, eyeY - irisRy + unit * 0.4f),
                size = Size(irisRx * 2f, irisRy * 2f)
            )
            drawOval(
                color = EyePupil,
                topLeft = Offset(ix - irisRx * 0.44f, eyeY - irisRy * 0.36f + unit * 0.5f),
                size = Size(irisRx * 0.88f, irisRy * 0.92f)
            )
            drawArc(
                color = EyeGreenBottom.copy(alpha = 0.7f),
                startAngle = 25f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(ix - irisRx * 0.75f, eyeY - irisRy * 0.2f),
                size = Size(irisRx * 1.5f, irisRy * 1.45f),
                style = Stroke(width = unit * 1.1f, cap = StrokeCap.Round)
            )
            drawCircle(Color.White, radius = unit * 1.75f, center = Offset(ix - irisRx * 0.38f, eyeY - irisRy * 0.36f))
            drawCircle(Color.White, radius = unit * 0.82f, center = Offset(ix + irisRx * 0.36f, eyeY + irisRy * 0.48f))

            val lashStroke = when (lashStyle) {
                LashStyle.NATURAL -> unit * 1.45f
                LashStyle.LONG -> unit * 1.75f
                LashStyle.VOLUMINOUS, LashStyle.STARRY -> unit * 2.1f
            }
            drawArc(
                color = lashColor,
                startAngle = 188f,
                sweepAngle = 164f,
                useCenter = false,
                topLeft = Offset(ex - eyeRx * 1.04f, eyeY - eyeRy * 1.02f),
                size = Size(eyeRx * 2.08f, eyeRy * 1.78f),
                style = Stroke(width = lashStroke, cap = StrokeCap.Round)
            )
            val outerX = ex + dir * eyeRx * 0.96f
            val wingLen = when (lashStyle) {
                LashStyle.NATURAL -> unit * 2.2f
                LashStyle.LONG -> unit * 3.1f
                LashStyle.VOLUMINOUS, LashStyle.STARRY -> unit * 3.8f
            }
            drawLine(lashColor, Offset(outerX, eyeY - eyeRy * 0.25f), Offset(outerX + dir * wingLen, eyeY - eyeRy * 0.65f), strokeWidth = lashStroke * 0.72f, cap = StrokeCap.Round)
            drawLine(lashColor, Offset(outerX - dir * unit * 0.6f, eyeY - eyeRy * 0.56f), Offset(outerX + dir * wingLen * 0.72f, eyeY - eyeRy * 0.98f), strokeWidth = lashStroke * 0.52f, cap = StrokeCap.Round)
            if (lashStyle == LashStyle.STARRY) {
                drawCircle(Color(0xFFFFD868), radius = unit * 0.75f, center = Offset(outerX + dir * unit * 2.5f, eyeY - eyeRy * 0.85f))
            }
        }
    }

    // Effort sweat drop when fatigued in gym
    if (isFatigued) {
        val sx = cx + headRx * 0.76f
        val sy = headY - headRy * 0.1f
        val drop = Path().apply {
            moveTo(sx, sy - unit * 2.5f)
            cubicTo(sx + unit * 2f, sy + unit * 0.5f, sx + unit * 1.5f, sy + unit * 2.2f, sx, sy + unit * 2.2f)
            cubicTo(sx - unit * 1.5f, sy + unit * 2.2f, sx - unit * 2f, sy + unit * 0.5f, sx, sy - unit * 2.5f)
            close()
        }
        drawPath(drop, color = Color(0xFF9BE7FF))
        drawPath(drop, color = OutlineColor, style = Stroke(unit * 0.5f))
    }

    // Mouth & Lipstick
    val mouthY = eyeY + eyeRy + unit * 3.2f
    when (expression) {
        AvatarExpression.EXCITED -> {
            drawArc(
                color = lipColor.copy(alpha = (lipIntensity + 0.15f).coerceAtMost(1f)),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - unit * 3.2f, mouthY - unit * 1.4f),
                size = Size(unit * 6.4f, unit * 4.2f)
            )
            drawArc(
                color = OutlineColor,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - unit * 3.2f, mouthY - unit * 1.4f),
                size = Size(unit * 6.4f, unit * 4.2f),
                style = Stroke(width = unit * 0.72f)
            )
        }
        AvatarExpression.SAD -> {
            // Cute sad pout mouth
            drawArc(
                color = OutlineColor,
                startAngle = 205f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(cx - unit * 2.4f, mouthY),
                size = Size(unit * 4.8f, unit * 2.6f),
                style = Stroke(width = unit * 0.85f, cap = StrokeCap.Round)
            )
        }
        AvatarExpression.SIPPING -> {
            drawCircle(color = lipColor, radius = unit * 1.5f, center = Offset(cx, mouthY + unit * 0.4f))
            drawCircle(color = OutlineColor, radius = unit * 1.5f, center = Offset(cx, mouthY + unit * 0.4f), style = Stroke(unit * 0.6f))
        }
        else -> {
            if (lipIntensity > 0.66f) {
                drawOval(
                    color = lipColor.copy(alpha = lipIntensity * 0.65f),
                    topLeft = Offset(cx - unit * 2.7f, mouthY - unit * 0.6f),
                    size = Size(unit * 5.4f, unit * 2.0f)
                )
                drawCircle(color = lipHighlight.copy(alpha = 0.7f), radius = unit * 0.48f, center = Offset(cx + unit * 0.8f, mouthY + unit * 0.4f))
            }
            drawArc(
                color = OutlineColor,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - unit * 2.5f, mouthY - unit * 1.3f),
                size = Size(unit * 5.0f, unit * 2.5f),
                style = Stroke(width = unit * 0.82f, cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawFrontHair(
    cx: Float,
    headY: Float,
    headRx: Float,
    headRy: Float,
    unit: Float,
    style: HairStyle,
    baseColor: Color,
    shadeColor: Color,
    highlightColor: Color,
    hairSway: Float
) {
    val strokeW = unit * 1.0f
    val crownY = headY - headRy * 1.18f
    val tipShift = hairSway * unit * 1.2f

    val sideLockBottom = if (style == HairStyle.CUTE_BOB || style == HairStyle.HIGH_BUN) {
        headY + headRy * 1.18f
    } else {
        headY + headRy * 1.65f
    }

    val bangsPath = Path().apply {
        moveTo(cx - headRx * 1.06f, headY + headRy * 0.28f)
        cubicTo(
            cx - headRx * 1.15f, headY + headRy * 0.78f,
            cx - headRx * 1.02f + tipShift, headY + headRy * 1.25f,
            cx - headRx * 0.86f + tipShift, headY + headRy * 1.44f
        )
        quadraticTo(cx - headRx * 0.82f, headY + headRy * 0.8f, cx - headRx * 0.86f, headY + headRy * 0.12f)

        quadraticTo(cx - headRx * 0.68f, headY + headRy * 0.02f, cx - headRx * 0.56f, headY - headRy * 0.26f)
        quadraticTo(cx - headRx * 0.44f, headY + headRy * 0.04f, cx - headRx * 0.22f, headY - headRy * 0.34f)
        quadraticTo(cx - headRx * 0.04f, headY - headRy * 0.02f, cx + headRx * 0.18f, headY - headRy * 0.52f)
        quadraticTo(cx + headRx * 0.58f, headY - headRy * 0.22f, cx + headRx * 0.76f, headY + headRy * 0.18f)

        cubicTo(
            cx + headRx * 0.80f, headY + headRy * 0.75f,
            cx + headRx * 0.74f + tipShift, sideLockBottom - unit * 4.5f,
            cx + headRx * 0.54f + tipShift, sideLockBottom
        )
        cubicTo(
            cx + headRx * 0.88f + tipShift, sideLockBottom - unit * 4f,
            cx + headRx * 1.06f, headY + headRy * 0.55f,
            cx + headRx * 1.04f, headY - headRy * 0.18f
        )

        cubicTo(cx + headRx * 0.98f, crownY + unit * 2.5f, cx + headRx * 0.55f, crownY - unit * 1.2f, cx + headRx * 0.14f, crownY + unit * 0.4f)
        quadraticTo(cx + headRx * 0.08f, crownY + unit * 1.4f, cx + headRx * 0.02f, crownY + unit * 0.3f)
        cubicTo(cx - headRx * 0.52f, crownY - unit * 1.0f, cx - headRx * 1.02f, crownY + unit * 2.5f, cx - headRx * 1.06f, headY + headRy * 0.28f)
        close()
    }

    drawPath(bangsPath, brush = Brush.verticalGradient(listOf(baseColor, shadeColor)))
    drawPath(bangsPath, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))

    drawArc(
        color = OutlineColor,
        startAngle = 160f,
        sweepAngle = 55f,
        useCenter = false,
        topLeft = Offset(cx - headRx * 1.22f + tipShift * 0.5f, headY - headRy * 0.05f),
        size = Size(unit * 5f, headRy * 0.8f),
        style = Stroke(width = unit * 0.65f, cap = StrokeCap.Round)
    )

    drawArc(
        color = highlightColor.copy(alpha = 0.82f),
        startAngle = 205f,
        sweepAngle = 52f,
        useCenter = false,
        topLeft = Offset(cx - headRx * 0.78f, crownY + unit * 4.5f),
        size = Size(headRx * 0.68f, headRy * 0.35f),
        style = Stroke(width = unit * 2.3f, cap = StrokeCap.Round)
    )
    drawArc(
        color = highlightColor.copy(alpha = 0.82f),
        startAngle = 285f,
        sweepAngle = 45f,
        useCenter = false,
        topLeft = Offset(cx + headRx * 0.14f, crownY + unit * 4.5f),
        size = Size(headRx * 0.65f, headRy * 0.35f),
        style = Stroke(width = unit * 2.3f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawEyewearOrAudio(
    cx: Float,
    headY: Float,
    headRx: Float,
    headRy: Float,
    unit: Float,
    type: AccessoryVisualType,
    primary: Color,
    accent: Color
) {
    val eyeOffsetX = headRx * 0.42f
    val eyeY = headY + headRy * 0.24f

    when (type) {
        AccessoryVisualType.HEART_SUNGLASSES -> {
            drawLine(primary, Offset(cx - eyeOffsetX + unit * 4f, eyeY), Offset(cx + eyeOffsetX - unit * 4f, eyeY), unit * 1.1f)
            listOf(-1f, 1f).forEach { dir ->
                val gx = cx + dir * eyeOffsetX
                drawHeart(Offset(gx, eyeY + unit * 1.2f), unit * 5.8f, primary.copy(alpha = 0.86f))
                drawHeartStroke(Offset(gx, eyeY + unit * 1.2f), unit * 5.8f, OutlineColor, unit * 0.8f)
            }
        }
        AccessoryVisualType.ROUND_GLASSES -> {
            drawLine(primary, Offset(cx - unit * 3.2f, eyeY), Offset(cx + unit * 3.2f, eyeY), unit * 0.9f)
            listOf(-1f, 1f).forEach { dir ->
                val gx = cx + dir * eyeOffsetX
                drawCircle(accent.copy(alpha = 0.25f), radius = unit * 6.5f, center = Offset(gx, eyeY))
                drawCircle(primary, radius = unit * 6.5f, center = Offset(gx, eyeY), style = Stroke(unit * 1.1f))
            }
        }
        AccessoryVisualType.PASTEL_HEADPHONES -> {
            drawArc(primary, 185f, 170f, false, Offset(cx - headRx * 1.08f, headY - headRy * 1.22f), Size(headRx * 2.16f, headRy * 2.1f), style = Stroke(unit * 2.6f, cap = StrokeCap.Round))
            listOf(-1f, 1f).forEach { dir ->
                drawCircle(primary, radius = unit * 3.2f, center = Offset(cx + dir * headRx * 0.62f, headY - headRy * 1.12f))
                drawCircle(accent, radius = unit * 1.8f, center = Offset(cx + dir * headRx * 0.62f, headY - headRy * 1.12f))
                drawOval(primary, Offset(cx + dir * headRx * 1.0f - unit * 3f, headY - unit * 2.5f), Size(unit * 6f, unit * 8.5f))
                drawOval(OutlineColor, Offset(cx + dir * headRx * 1.0f - unit * 3f, headY - unit * 2.5f), Size(unit * 6f, unit * 8.5f), style = Stroke(unit * 0.8f))
            }
        }
        AccessoryVisualType.AIRPODS -> {
            val ex = cx + headRx * 0.96f
            val ey = headY + headRy * 0.30f
            drawLine(primary, Offset(ex, ey), Offset(ex + unit * 0.4f, ey + unit * 4.5f), unit * 1.5f, cap = StrokeCap.Round)
            drawCircle(primary, radius = unit * 1.6f, center = Offset(ex, ey))
            drawCircle(OutlineColor, radius = unit * 1.6f, center = Offset(ex, ey), style = Stroke(unit * 0.5f))
        }
        else -> Unit
    }
}

private fun DrawScope.drawHeart(center: Offset, radius: Float, color: Color) {
    drawPath(heartPath(center, radius), color = color)
}

private fun DrawScope.drawHeartStroke(center: Offset, radius: Float, color: Color, strokeWidth: Float) {
    drawPath(heartPath(center, radius), color = color, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))
}

private fun heartPath(center: Offset, r: Float): Path = Path().apply {
    moveTo(center.x, center.y + r * 0.72f)
    cubicTo(center.x - r * 1.35f, center.y + r * 0.1f, center.x - r * 1.1f, center.y - r * 0.95f, center.x, center.y - r * 0.3f)
    cubicTo(center.x + r * 1.1f, center.y - r * 0.95f, center.x + r * 1.35f, center.y + r * 0.1f, center.x, center.y + r * 0.72f)
    close()
}
