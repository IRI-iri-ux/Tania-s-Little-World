package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.model.AccessoryVisualType
import com.example.model.AvatarExpression
import com.example.model.BeachActivity
import com.example.model.BeachPose
import com.example.model.BottomStyle
import com.example.model.CatalogData
import com.example.model.CocktailType
import com.example.model.GymExercise
import com.example.model.HairColor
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
    beachActivity: BeachActivity = BeachActivity.IDLE,
    beachPose: BeachPose = BeachPose.PEACE,
    cocktailType: CocktailType? = null,
    dressUpBounceTrigger: Int = 0
) {
    val infinite = rememberInfiniteTransition(label = "tania_idle")
    val idleBreath by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val blinkPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )
    val swimWave by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "swim"
    )

    val bounceScale by animateFloatAsState(
        targetValue = if (dressUpBounceTrigger % 2 == 1) 1.035f else 1.0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 360f),
        label = "dress_bounce"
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

    val isBlinking = blinkPhase > 0.945f && expression != AvatarExpression.WINK

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val unit = minOf(w, h) * 0.01f

            if (beachActivity == BeachActivity.SUNBATHING && !faceZoom) {
                drawBeachLounger(w, h, unit)
            }

            withTransform({
                if (faceZoom) {
                    scale(scaleX = 1.92f, scaleY = 1.92f, pivot = Offset(w * 0.5f, h * 0.30f))
                    translate(left = 0f, top = h * 0.14f)
                } else {
                    scale(scaleX = bounceScale, scaleY = bounceScale, pivot = Offset(w * 0.5f, h * 0.65f))
                }

                when {
                    gymExercise == GymExercise.SQUATS -> {
                        translate(left = 0f, top = workoutPulse * unit * 6.5f)
                    }
                    gymExercise == GymExercise.PUSHUPS -> {
                        rotate(degrees = 14f, pivot = Offset(w * 0.5f, h * 0.72f))
                        translate(left = 0f, top = workoutPulse * unit * 5f + unit * 6f)
                    }
                    gymExercise == GymExercise.CRUNCHES -> {
                        rotate(degrees = -16f + workoutPulse * 14f, pivot = Offset(w * 0.5f, h * 0.76f))
                    }
                    gymExercise == GymExercise.CARDIO -> {
                        translate(left = 0f, top = -workoutPulse * unit * 9f)
                    }
                    beachActivity == BeachActivity.SUNBATHING -> {
                        rotate(degrees = -12f, pivot = Offset(w * 0.5f, h * 0.6f))
                        translate(left = 0f, top = unit * 4f + idleBreath * unit * 0.5f)
                    }
                    beachActivity == BeachActivity.SWIMMING -> {
                        translate(left = sin(swimWave) * unit * 2.5f, top = unit * 6f + cos(swimWave) * unit * 1.4f)
                    }
                    beachActivity == BeachActivity.PHOTO_MODE && beachPose == BeachPose.JUMP -> {
                        translate(left = 0f, top = -unit * 5f + idleBreath * unit * 1.5f)
                    }
                    else -> {
                        translate(left = 0f, top = idleBreath * unit * 0.75f)
                    }
                }
            }) {
                // Proportions closely calibrated to Tania's chibi reference drawing
                val cx = w * 0.5f
                val headCenterY = h * 0.305f
                val headRx = unit * 25.0f
                val headRy = unit * 20.4f

                // Soft ground shadow
                if (!faceZoom && beachActivity != BeachActivity.SWIMMING && beachActivity != BeachActivity.SUNBATHING) {
                    drawOval(
                        color = Color(0x225D4037),
                        topLeft = Offset(cx - unit * 16f, h * 0.905f),
                        size = Size(unit * 32f, unit * 4.8f)
                    )
                }

                // 1. Back Hair Layer (wide flowing silhouette behind shoulders with pointed tips)
                drawBackHair(
                    cx = cx,
                    headY = headCenterY,
                    headRx = headRx,
                    headRy = headRy,
                    unit = unit,
                    style = appearance.hairStyle,
                    color = appearance.hairColor
                )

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

                // 3. Body (Neck, Jeans/Skirt, Shoes, Sleeves, Sweater/Top)
                if (!faceZoom) {
                    drawBodyAndOutfit(
                        cx = cx,
                        h = h,
                        unit = unit,
                        top = top,
                        bottom = bottom,
                        shoes = shoes,
                        jewelry = jewelry,
                        techHand = techHand,
                        bag = bag,
                        gymExercise = gymExercise,
                        workoutPulse = workoutPulse,
                        beachActivity = beachActivity,
                        beachPose = beachPose,
                        cocktailType = cocktailType,
                        swimWave = swimWave
                    )
                } else {
                    // Neck & sweater collar in face zoom
                    drawRoundRect(
                        color = SkinBase,
                        topLeft = Offset(cx - unit * 4.2f, headCenterY + headRy - unit * 2.5f),
                        size = Size(unit * 8.4f, unit * 8.5f),
                        cornerRadius = CornerRadius(unit * 3f)
                    )
                    drawRoundRect(
                        color = top.primaryColor,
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

                // 5. Head & Right Ear (matching reference: left ear tucked under hair, right ear peeking!)
                drawHeadAndRightEar(cx, headCenterY, headRx, headRy, unit, jewelry)

                // 6. Face & Makeup (Large olive-green eyes, rosy hash blush, sweet smile)
                val effectiveExpr = when {
                    beachActivity == BeachActivity.SUNBATHING -> AvatarExpression.RELAXED
                    beachActivity == BeachActivity.COCKTAIL -> AvatarExpression.SIPPING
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
                    hairColor = appearance.hairColor,
                    eyeshadowColor = eyeshadow.color,
                    eyeshadowSecondary = eyeshadow.secondaryColor,
                    eyeshadowIntensity = eyeshadow.intensity,
                    blushColor = blush.color,
                    blushIntensity = blush.intensity,
                    lashStyle = eyelashes.lashStyle,
                    lashColor = eyelashes.color,
                    lipColor = lipstick.color,
                    lipHighlight = lipstick.secondaryColor,
                    lipIntensity = lipstick.intensity,
                    expression = effectiveExpr,
                    isBlinking = isBlinking
                )

                // 7. Front Hair: Crown dome + side-swept bangs + framing side locks + glossy highlights
                drawFrontHair(
                    cx = cx,
                    headY = headCenterY,
                    headRx = headRx,
                    headRy = headRy,
                    unit = unit,
                    style = appearance.hairStyle,
                    color = appearance.hairColor
                )

                // 8. Head / Eyewear / Audio Accessories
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

            if (beachActivity == BeachActivity.SWIMMING && !faceZoom) {
                drawBeachWaterOverlay(w, h, unit, swimWave)
            }
        }
    }
}

private fun DrawScope.drawBeachLounger(w: Float, h: Float, unit: Float) {
    val cx = w * 0.5f
    drawRoundRect(
        color = Color(0xFFFFD6E8),
        topLeft = Offset(cx - unit * 28f, h * 0.68f),
        size = Size(unit * 56f, unit * 18f),
        cornerRadius = CornerRadius(unit * 6f)
    )
    drawRoundRect(
        color = Color(0xFFFFE999),
        topLeft = Offset(cx - unit * 25f, h * 0.70f),
        size = Size(unit * 50f, unit * 14f),
        cornerRadius = CornerRadius(unit * 4f)
    )
    drawRoundRect(
        color = OutlineColor,
        topLeft = Offset(cx - unit * 28f, h * 0.68f),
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
        val segments = 12
        for (i in 0..segments) {
            val x = w * i / segments
            val y = waterTop + sin(phase + i * 0.9f) * unit * 2.2f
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
        val fy = waterTop + sin(phase + i * 1.1f) * unit * 2f + unit * 1.5f
        drawOval(
            color = Color(0xCCFFFFFF),
            topLeft = Offset(fx, fy),
            size = Size(unit * 6f, unit * 1.5f)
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
    color: HairColor
) {
    val strokeW = unit * 1.0f
    when (style) {
        HairStyle.LONG_WAVY, HairStyle.SLEEK_STRAIGHT -> {
            val hairBottom = if (style == HairStyle.SLEEK_STRAIGHT) headY + headRy * 2.0f else headY + headRy * 1.72f
            val spread = if (style == HairStyle.LONG_WAVY) headRx * 1.24f else headRx * 1.16f
            val path = Path().apply {
                moveTo(cx - headRx * 1.02f, headY - headRy * 0.18f)
                // Left back hair sweeping smoothly out and down to tapered anime tips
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
            drawPath(path, brush = Brush.verticalGradient(listOf(color.baseColor, color.shadeColor)))
            drawPath(path, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))

            // Subtle strand lines inside back hair
            drawLine(
                color = color.shadeColor,
                start = Offset(cx - spread * 0.74f, headY + headRy * 0.95f),
                end = Offset(cx - spread * 0.72f, hairBottom - unit * 2.5f),
                strokeWidth = unit * 0.6f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color.shadeColor,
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
                    drawPath(tailPath, brush = Brush.verticalGradient(listOf(color.baseColor, color.shadeColor)))
                    drawPath(tailPath, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))
                } else {
                    for (seg in 0..3) {
                        val sy = anchorY + unit * 3f + seg * unit * 7.5f
                        val sx = anchorX + dir * (unit * 5.2f + (seg % 2) * unit * 1.2f)
                        drawOval(
                            color = if (seg % 2 == 0) color.baseColor else color.shadeColor,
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
            drawCircle(color = color.baseColor, radius = unit * 9.5f, center = Offset(cx, headY - headRy * 1.15f))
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
                drawCircle(color = color.baseColor, radius = unit * 7.5f, center = Offset(bx, by))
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
            drawPath(bobPath, brush = Brush.verticalGradient(listOf(color.baseColor, color.shadeColor)))
            drawPath(bobPath, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))
        }
    }
}

private fun DrawScope.drawBodyAndOutfit(
    cx: Float,
    h: Float,
    unit: Float,
    top: com.example.model.TopItem,
    bottom: com.example.model.BottomItem,
    shoes: com.example.model.ShoeItem,
    jewelry: com.example.model.AccessoryItem?,
    techHand: com.example.model.AccessoryItem?,
    bag: com.example.model.AccessoryItem?,
    gymExercise: GymExercise?,
    workoutPulse: Float,
    beachActivity: BeachActivity,
    beachPose: BeachPose,
    cocktailType: CocktailType?,
    swimWave: Float
) {
    val strokeW = unit * 0.95f
    val neckTop = h * 0.495f
    val waistY = h * 0.675f
    val feetY = h * 0.87f

    // Neck with soft chin shadow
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

    // Legs (bare skin base)
    val leftLegX = cx - unit * 5.3f
    val rightLegX = cx + unit * 5.3f
    val legWidth = unit * 6.5f
    listOf(leftLegX, rightLegX).forEach { lx ->
        drawRoundRect(
            color = SkinBase,
            topLeft = Offset(lx - legWidth * 0.42f, waistY),
            size = Size(legWidth * 0.84f, feetY - waistY + unit * 1.8f),
            cornerRadius = CornerRadius(unit * 2.2f)
        )
        drawRoundRect(
            color = OutlineColor,
            topLeft = Offset(lx - legWidth * 0.42f, waistY),
            size = Size(legWidth * 0.84f, feetY - waistY + unit * 1.8f),
            cornerRadius = CornerRadius(unit * 2.2f),
            style = Stroke(width = strokeW * 0.85f)
        )
    }

    // Bottom clothing
    when (bottom.style) {
        BottomStyle.JEANS, BottomStyle.WIDE_PANTS, BottomStyle.SPORT_LEGGINGS -> {
            val wMul = if (bottom.style == BottomStyle.WIDE_PANTS) 1.24f else 1.16f
            val pantLen = feetY - waistY + unit * 1.0f
            // Relaxed straight-leg chibi pants silhouette (like reference gray jeans!)
            val pantsPath = Path().apply {
                moveTo(cx - unit * 10.6f, waistY - unit * 1.4f)
                lineTo(cx + unit * 10.6f, waistY - unit * 1.4f)
                lineTo(cx + unit * 11.4f, waistY + unit * 4.5f)
                lineTo(cx + unit * 9.8f * wMul * 0.9f, feetY + unit * 0.6f)
                lineTo(cx + unit * 1.4f, feetY + unit * 0.6f)
                lineTo(cx, waistY + unit * 7.8f)
                lineTo(cx - unit * 1.4f, feetY + unit * 0.6f)
                lineTo(cx - unit * 9.8f * wMul * 0.9f, feetY + unit * 0.6f)
                lineTo(cx - unit * 11.4f, waistY + unit * 4.5f)
                close()
            }
            drawPath(pantsPath, color = bottom.primaryColor)
            drawPath(pantsPath, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))

            if (bottom.style == BottomStyle.JEANS) {
                // Waistband, belt loops, button, front fly & curved pockets matching reference
                drawLine(color = bottom.accentColor, start = Offset(cx - unit * 10.6f, waistY + unit * 1.4f), end = Offset(cx + unit * 10.6f, waistY + unit * 1.4f), strokeWidth = unit * 0.6f)
                drawCircle(color = bottom.accentColor, radius = unit * 0.68f, center = Offset(cx, waistY + unit * 0.1f))
                // Belt loops
                listOf(-6.2f, -2.6f, 2.6f, 6.2f).forEach { bx ->
                    drawLine(color = bottom.accentColor, start = Offset(cx + unit * bx, waistY - unit * 1.3f), end = Offset(cx + unit * bx, waistY + unit * 1.3f), strokeWidth = unit * 0.65f)
                }
                // Fly seam
                drawLine(color = bottom.accentColor, start = Offset(cx - unit * 0.5f, waistY + unit * 1.4f), end = Offset(cx - unit * 0.5f, waistY + unit * 5.8f), strokeWidth = unit * 0.6f)
                // Pockets
                drawArc(
                    color = bottom.accentColor,
                    startAngle = 5f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(cx - unit * 10.4f, waistY + unit * 0.8f),
                    size = Size(unit * 4.8f, unit * 4.2f),
                    style = Stroke(width = unit * 0.6f)
                )
                drawArc(
                    color = bottom.accentColor,
                    startAngle = 95f,
                    sweepAngle = 80f,
                    useCenter = false,
                    topLeft = Offset(cx + unit * 5.6f, waistY + unit * 0.8f),
                    size = Size(unit * 4.8f, unit * 4.2f),
                    style = Stroke(width = unit * 0.6f)
                )
                // Subtle ankle fold creases
                drawLine(color = bottom.accentColor, start = Offset(cx - unit * 8.2f, feetY - unit * 1.2f), end = Offset(cx - unit * 3.5f, feetY - unit * 0.7f), strokeWidth = unit * 0.5f)
                drawLine(color = bottom.accentColor, start = Offset(cx + unit * 3.5f, feetY - unit * 0.7f), end = Offset(cx + unit * 8.2f, feetY - unit * 1.2f), strokeWidth = unit * 0.5f)
            } else if (bottom.style == BottomStyle.SPORT_LEGGINGS) {
                drawLine(color = bottom.accentColor, start = Offset(cx - unit * 8.8f, waistY + unit * 2f), end = Offset(cx - unit * 8.2f, feetY), strokeWidth = unit * 0.9f)
                drawLine(color = bottom.accentColor, start = Offset(cx + unit * 8.8f, waistY + unit * 2f), end = Offset(cx + unit * 8.2f, feetY), strokeWidth = unit * 0.9f)
            }
        }
        BottomStyle.DENIM_SHORTS, BottomStyle.BEACH_SHORTS, BottomStyle.SPORT_SHORTS -> {
            drawRoundRect(
                color = bottom.primaryColor,
                topLeft = Offset(cx - unit * 10.6f, waistY - unit * 1f),
                size = Size(unit * 21.2f, unit * 5f),
                cornerRadius = CornerRadius(unit * 2f)
            )
            listOf(-1f, 1f).forEach { dir ->
                val px = cx + dir * unit * 5.3f
                drawRoundRect(
                    color = bottom.primaryColor,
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
            drawPath(skirtPath, color = bottom.primaryColor)
            for (i in -2..2) {
                drawLine(
                    color = bottom.accentColor,
                    start = Offset(cx + i * unit * 3.5f, waistY + unit * 0.5f),
                    end = Offset(cx + i * unit * 4.8f, waistY + unit * 11f),
                    strokeWidth = unit * 0.7f
                )
            }
            drawPath(skirtPath, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))
        }
    }

    // Shoes
    drawShoes(cx, feetY, unit, shoes)

    // Arms & Puffy Ribbed Sleeves
    val armLiftLeft = when {
        gymExercise == GymExercise.CARDIO -> -35f - workoutPulse * 45f
        beachActivity == BeachActivity.SWIMMING -> sin(swimWave) * 35f - 25f
        beachActivity == BeachActivity.PHOTO_MODE && beachPose == BeachPose.PEACE -> -110f
        beachActivity == BeachActivity.PHOTO_MODE && beachPose == BeachPose.HEART -> -125f
        beachActivity == BeachActivity.PHOTO_MODE && beachPose == BeachPose.JUMP -> -130f
        else -> 11f
    }
    val armLiftRight = when {
        gymExercise == GymExercise.CARDIO -> 35f + workoutPulse * 45f
        beachActivity == BeachActivity.SWIMMING -> cos(swimWave) * 35f + 25f
        beachActivity == BeachActivity.PHOTO_MODE && beachPose == BeachPose.HEART -> 125f
        beachActivity == BeachActivity.PHOTO_MODE && beachPose == BeachPose.JUMP -> 130f
        beachActivity == BeachActivity.COCKTAIL -> 65f
        techHand != null -> 48f
        else -> -11f
    }

    val shoulderY = neckTop + unit * 3.6f
    withTransform({
        rotate(degrees = armLiftLeft, pivot = Offset(cx - unit * 10.6f, shoulderY))
    }) {
        drawSleeveAndHand(cx - unit * 12.2f, shoulderY, unit, top)
    }
    withTransform({
        rotate(degrees = armLiftRight, pivot = Offset(cx + unit * 10.6f, shoulderY))
    }) {
        drawSleeveAndHand(cx + unit * 12.2f, shoulderY, unit, top)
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
    }

    // Torso / Cozy Sweater or Top
    drawTop(cx, neckTop + unit * 1.4f, waistY, unit, top)

    if (bag != null && bag.visualType != AccessoryVisualType.MINI_BACKPACK) {
        drawHandbag(cx, shoulderY, waistY, unit, bag)
    }

    if (beachActivity == BeachActivity.COCKTAIL && cocktailType != null) {
        drawCocktailInHand(cx + unit * 18.5f, shoulderY + unit * 2f, unit, cocktailType)
    } else if (techHand != null) {
        drawTechInHand(cx + unit * 17f, shoulderY + unit * 5f, unit, techHand)
    }
}

private fun DrawScope.drawSleeveAndHand(
    x: Float,
    y: Float,
    unit: Float,
    top: com.example.model.TopItem
) {
    val strokeW = unit * 0.9f
    val isShortSleeve = top.style == TopStyle.TSHIRT_HEART || top.style == TopStyle.CROP_TOP || top.style == TopStyle.SPORT_TOP

    // Tiny chibi hand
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
        color = top.primaryColor,
        topLeft = Offset(x - unit * 3.1f, y - unit * 0.5f),
        size = Size(unit * 6.2f, sleeveLen),
        cornerRadius = CornerRadius(unit * 2.6f)
    )
    if (!isShortSleeve && top.style == TopStyle.KNIT_SWEATER) {
        // Ribbed cuff
        drawRoundRect(
            color = top.accentColor,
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
    top: com.example.model.TopItem
) {
    val strokeW = unit * 0.95f
    val bottomY = if (top.style == TopStyle.CROP_TOP || top.style == TopStyle.SPORT_TOP) {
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
    drawPath(torsoPath, color = top.primaryColor)
    drawPath(torsoPath, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))

    when (top.style) {
        TopStyle.KNIT_SWEATER -> {
            // Ribbed crew collar + vertical rib stitches + ribbed hem matching reference sweater!
            drawArc(
                color = top.accentColor,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - unit * 4.5f, topY - unit * 1.2f),
                size = Size(unit * 9f, unit * 4.2f),
                style = Stroke(width = unit * 1.6f)
            )
            drawRoundRect(
                color = top.accentColor,
                topLeft = Offset(cx - unit * 11.0f, bottomY - unit * 2.5f),
                size = Size(unit * 22.0f, unit * 2.6f),
                cornerRadius = CornerRadius(unit * 0.9f)
            )
            // Subtle sweater rib tick marks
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
            drawLine(color = top.accentColor, start = Offset(cx - unit * 2f, topY + unit * 2f), end = Offset(cx - unit * 2.2f, topY + unit * 7f), strokeWidth = unit * 0.8f, cap = StrokeCap.Round)
            drawLine(color = top.accentColor, start = Offset(cx + unit * 2f, topY + unit * 2f), end = Offset(cx + unit * 2.2f, topY + unit * 7f), strokeWidth = unit * 0.8f, cap = StrokeCap.Round)
            drawHeart(Offset(cx, topY + unit * 9.5f), unit * 2.6f, top.accentColor)
        }
        TopStyle.TSHIRT_HEART, TopStyle.CHERRY_BLOUSE -> {
            drawHeart(Offset(cx, topY + unit * 8f), unit * 2.5f, top.accentColor)
        }
        TopStyle.BOW_SHIRT -> {
            drawHeart(Offset(cx - unit * 1.6f, topY + unit * 3.5f), unit * 1.5f, top.accentColor)
            drawHeart(Offset(cx + unit * 1.6f, topY + unit * 3.5f), unit * 1.5f, top.accentColor)
        }
        TopStyle.CARDIGAN -> {
            drawLine(color = OutlineColor, start = Offset(cx, topY + unit * 1.5f), end = Offset(cx, bottomY), strokeWidth = unit * 0.7f)
            for (i in 0..2) {
                drawCircle(color = top.accentColor, radius = unit * 0.9f, center = Offset(cx - unit * 1.4f, topY + unit * 4.5f + i * unit * 4f))
            }
        }
        else -> {
            drawLine(
                color = top.accentColor,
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
    unit: Float,
    shoes: com.example.model.ShoeItem
) {
    val strokeW = unit * 0.9f
    listOf(-1f, 1f).forEach { dir ->
        val sx = cx + dir * unit * 5.6f
        val bootOffset = if (shoes.style == ShoeStyle.WARM_BOOTS || shoes.style == ShoeStyle.CREAM_ANKLE_BOOTS) unit * 2.6f else 0f
        if (bootOffset > 0f) {
            drawRoundRect(
                color = shoes.primaryColor,
                topLeft = Offset(sx - unit * 3.6f, feetY - bootOffset),
                size = Size(unit * 7.2f, unit * 5f),
                cornerRadius = CornerRadius(unit * 1.5f)
            )
            drawRoundRect(
                color = OutlineColor,
                topLeft = Offset(sx - unit * 3.6f, feetY - bootOffset),
                size = Size(unit * 7.2f, unit * 5f),
                cornerRadius = CornerRadius(unit * 1.5f),
                style = Stroke(width = strokeW * 0.85f)
            )
        }
        drawRoundRect(
            color = shoes.primaryColor,
            topLeft = Offset(sx - unit * 4.3f, feetY),
            size = Size(unit * 8.6f, unit * 4.5f),
            cornerRadius = CornerRadius(unit * 2.2f)
        )
        // Tongue / soft blue-gray sneaker shade matching reference
        if (shoes.style == ShoeStyle.WHITE_SNEAKERS) {
            drawRoundRect(
                color = Color(0xFFDCE2F2),
                topLeft = Offset(sx - unit * 2.4f, feetY + unit * 0.4f),
                size = Size(unit * 4.8f, unit * 2.0f),
                cornerRadius = CornerRadius(unit * 0.8f)
            )
        }
        drawRoundRect(
            color = if (shoes.style == ShoeStyle.WHITE_SNEAKERS) Color(0xFFF3ECE7) else shoes.accentColor,
            topLeft = Offset(sx - unit * 4.1f, feetY + unit * 3.0f),
            size = Size(unit * 8.2f, unit * 1.5f),
            cornerRadius = CornerRadius(unit * 0.75f)
        )
        drawRoundRect(
            color = OutlineColor,
            topLeft = Offset(sx - unit * 4.3f, feetY),
            size = Size(unit * 8.6f, unit * 4.5f),
            cornerRadius = CornerRadius(unit * 2.2f),
            style = Stroke(width = strokeW)
        )
        if (shoes.style == ShoeStyle.WHITE_SNEAKERS || shoes.style == ShoeStyle.PINK_RUNNERS) {
            drawLine(color = OutlineColor, start = Offset(sx - unit * 1.5f, feetY + unit * 1.2f), end = Offset(sx + unit * 1.5f, feetY + unit * 1.2f), strokeWidth = unit * 0.55f)
            drawLine(color = OutlineColor, start = Offset(sx - unit * 1.5f, feetY + unit * 2.0f), end = Offset(sx + unit * 1.5f, feetY + unit * 2.0f), strokeWidth = unit * 0.55f)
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
            drawRoundRect(
                color = tech.primaryColor,
                topLeft = Offset(x - unit * 2.8f, y - unit * 4.8f),
                size = Size(unit * 5.6f, unit * 9.5f),
                cornerRadius = CornerRadius(unit * 1.3f)
            )
            drawRoundRect(
                color = OutlineColor,
                topLeft = Offset(x - unit * 2.8f, y - unit * 4.8f),
                size = Size(unit * 5.6f, unit * 9.5f),
                cornerRadius = CornerRadius(unit * 1.3f),
                style = Stroke(unit * 0.7f)
            )
            drawRoundRect(
                color = tech.accentColor,
                topLeft = Offset(x - unit * 2.1f, y - unit * 4.1f),
                size = Size(unit * 2.4f, unit * 2.4f),
                cornerRadius = CornerRadius(unit * 0.6f)
            )
            drawCircle(color = OutlineColor, radius = unit * 0.45f, center = Offset(x - unit * 1.3f, y - unit * 3.3f))
            drawCircle(color = OutlineColor, radius = unit * 0.45f, center = Offset(x - unit * 0.5f, y - unit * 2.5f))
        }
        AccessoryVisualType.IPAD -> {
            drawRoundRect(
                color = tech.primaryColor,
                topLeft = Offset(x - unit * 4.2f, y - unit * 6f),
                size = Size(unit * 8.4f, unit * 11f),
                cornerRadius = CornerRadius(unit * 1.3f)
            )
            drawRoundRect(
                color = tech.accentColor,
                topLeft = Offset(x - unit * 3.3f, y - unit * 5f),
                size = Size(unit * 6.6f, unit * 9f),
                cornerRadius = CornerRadius(unit * 0.8f)
            )
            drawRoundRect(
                color = OutlineColor,
                topLeft = Offset(x - unit * 4.2f, y - unit * 6f),
                size = Size(unit * 8.4f, unit * 11f),
                cornerRadius = CornerRadius(unit * 1.3f),
                style = Stroke(unit * 0.75f)
            )
        }
        AccessoryVisualType.MACBOOK -> {
            drawRoundRect(
                color = tech.primaryColor,
                topLeft = Offset(x - unit * 5.2f, y - unit * 5.5f),
                size = Size(unit * 10.4f, unit * 7.6f),
                cornerRadius = CornerRadius(unit * 1.1f)
            )
            drawRoundRect(
                color = OutlineColor,
                topLeft = Offset(x - unit * 5.2f, y - unit * 5.5f),
                size = Size(unit * 10.4f, unit * 7.6f),
                cornerRadius = CornerRadius(unit * 1.1f),
                style = Stroke(unit * 0.75f)
            )
            drawCircle(color = tech.accentColor, radius = unit * 1.1f, center = Offset(x, y - unit * 1.7f))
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

    // Right Ear peeking out clearly (viewer's right, matching reference!)
    val rightEarX = cx + headRx * 0.96f
    val rightEarY = headY + headRy * 0.28f
    drawOval(
        color = SkinBase,
        topLeft = Offset(rightEarX - unit * 3.2f, rightEarY - unit * 3.6f),
        size = Size(unit * 6.4f, unit * 7.2f)
    )
    drawOval(
        color = OutlineColor,
        topLeft = Offset(rightEarX - unit * 3.2f, rightEarY - unit * 3.6f),
        size = Size(unit * 6.4f, unit * 7.2f),
        style = Stroke(width = strokeW * 0.85f)
    )
    drawArc(
        color = SkinShadow,
        startAngle = -55f,
        sweepAngle = 120f,
        useCenter = false,
        topLeft = Offset(rightEarX - unit * 1.6f, rightEarY - unit * 1.6f),
        size = Size(unit * 3.2f, unit * 3.2f),
        style = Stroke(width = unit * 0.7f)
    )

    if (jewelry?.visualType == AccessoryVisualType.STAR_EARRINGS) {
        drawCircle(color = jewelry.primaryColor, radius = unit * 1.6f, center = Offset(rightEarX + unit * 0.8f, rightEarY + unit * 3.2f))
        drawCircle(color = OutlineColor, radius = unit * 1.6f, center = Offset(rightEarX + unit * 0.8f, rightEarY + unit * 3.2f), style = Stroke(unit * 0.45f))
    }

    // Wide, chubby-cheeked adorable chibi face contour matching reference!
    val headPath = Path().apply {
        moveTo(cx, headY - headRy)
        cubicTo(
            cx + headRx * 0.85f, headY - headRy,
            cx + headRx * 1.05f, headY - headRy * 0.15f,
            cx + headRx * 0.99f, headY + headRy * 0.45f
        )
        cubicTo(
            cx + headRx * 0.92f, headY + headRy * 0.92f,
            cx + headRx * 0.38f, headY + headRy * 1.04f,
            cx, headY + headRy * 1.04f
        )
        cubicTo(
            cx - headRx * 0.38f, headY + headRy * 1.04f,
            cx - headRx * 0.92f, headY + headRy * 0.92f,
            cx - headRx * 0.99f, headY + headRy * 0.45f
        )
        cubicTo(
            cx - headRx * 1.05f, headY - headRy * 0.15f,
            cx - headRx * 0.85f, headY - headRy,
            cx, headY - headRy
        )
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
    hairColor: HairColor,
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
    isBlinking: Boolean
) {
    val eyeOffsetX = headRx * 0.42f
    val eyeY = headY + headRy * 0.24f
    val eyeRx = unit * 5.6f
    val eyeRy = unit * 6.3f

    // Soft cheek blush + 3 diagonal anime hash strokes (matching reference!)
    listOf(-1f, 1f).forEach { dir ->
        val bx = cx + dir * headRx * 0.56f
        val by = eyeY + eyeRy + unit * 2.1f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(blushColor.copy(alpha = blushIntensity * 0.9f), Color.Transparent),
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

    // Big expressive olive-green anime eyes (no lower border!)
    listOf(-1f, 1f).forEach { dir ->
        val ex = cx + dir * eyeOffsetX
        val closedEye = isBlinking ||
            expression == AvatarExpression.RELAXED ||
            (expression == AvatarExpression.WINK && dir > 0f)

        // Delicate thin curved eyebrow
        drawArc(
            color = hairColor.shadeColor,
            startAngle = 205f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(ex - eyeRx * 0.85f, eyeY - eyeRy - unit * 4.4f),
            size = Size(eyeRx * 1.7f, unit * 3.2f),
            style = Stroke(width = unit * 0.72f, cap = StrokeCap.Round)
        )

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
            // Soft eyeshadow arc above upper eyelid
            drawArc(
                brush = Brush.verticalGradient(listOf(eyeshadowColor.copy(alpha = eyeshadowIntensity), eyeshadowSecondary.copy(alpha = 0.08f))),
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = true,
                topLeft = Offset(ex - eyeRx * 1.15f, eyeY - eyeRy * 1.22f),
                size = Size(eyeRx * 2.3f, eyeRy * 1.25f)
            )

            // Clean white sclera + soft lavender-gray top eyelid shadow
            drawOval(
                color = Color.White,
                topLeft = Offset(ex - eyeRx, eyeY - eyeRy),
                size = Size(eyeRx * 2f, eyeRy * 2f)
            )
            drawArc(
                color = Color(0xFFE7DDE4),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(ex - eyeRx * 0.98f, eyeY - eyeRy * 0.98f),
                size = Size(eyeRx * 1.96f, eyeRy * 0.8f)
            )

            // Wide round-oval Olive Green Iris matching reference
            val irisRx = eyeRx * 0.82f
            val irisRy = eyeRy * 0.88f
            drawOval(
                brush = Brush.verticalGradient(listOf(EyeGreenTop, EyeGreenMid, EyeGreenBottom)),
                topLeft = Offset(ex - irisRx, eyeY - irisRy + unit * 0.4f),
                size = Size(irisRx * 2f, irisRy * 2f)
            )
            // Soft darker green pupil
            drawOval(
                color = EyePupil,
                topLeft = Offset(ex - irisRx * 0.44f, eyeY - irisRy * 0.36f + unit * 0.5f),
                size = Size(irisRx * 0.88f, irisRy * 0.92f)
            )
            // Lower luminous crescent in iris
            drawArc(
                color = EyeGreenBottom.copy(alpha = 0.7f),
                startAngle = 25f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(ex - irisRx * 0.75f, eyeY - irisRy * 0.2f),
                size = Size(irisRx * 1.5f, irisRy * 1.45f),
                style = Stroke(width = unit * 1.1f, cap = StrokeCap.Round)
            )
            // Big upper-left white catchlight + bottom-right sparkle dot
            drawCircle(
                color = Color.White,
                radius = unit * 1.75f,
                center = Offset(ex - irisRx * 0.38f, eyeY - irisRy * 0.36f)
            )
            drawCircle(
                color = Color.White,
                radius = unit * 0.82f,
                center = Offset(ex + irisRx * 0.36f, eyeY + irisRy * 0.48f)
            )

            // Thick curved upper lash line + outer wing flick (matching reference!)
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
            // Subtle inner lower lid tick (not full border)
            val outerX = ex + dir * eyeRx * 0.96f
            val wingLen = when (lashStyle) {
                LashStyle.NATURAL -> unit * 2.2f
                LashStyle.LONG -> unit * 3.1f
                LashStyle.VOLUMINOUS, LashStyle.STARRY -> unit * 3.8f
            }
            drawLine(
                color = lashColor,
                start = Offset(outerX, eyeY - eyeRy * 0.25f),
                end = Offset(outerX + dir * wingLen, eyeY - eyeRy * 0.65f),
                strokeWidth = lashStroke * 0.72f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = lashColor,
                start = Offset(outerX - dir * unit * 0.6f, eyeY - eyeRy * 0.56f),
                end = Offset(outerX + dir * wingLen * 0.72f, eyeY - eyeRy * 0.98f),
                strokeWidth = lashStroke * 0.52f,
                cap = StrokeCap.Round
            )
            if (lashStyle == LashStyle.STARRY) {
                drawCircle(color = Color(0xFFFFD868), radius = unit * 0.75f, center = Offset(outerX + dir * unit * 2.5f, eyeY - eyeRy * 0.85f))
            }
        }
    }

    // Sweet tiny curved smile (no nose dot, matching reference chibi face!)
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
        AvatarExpression.SIPPING -> {
            drawCircle(color = lipColor, radius = unit * 1.5f, center = Offset(cx, mouthY + unit * 0.4f))
            drawCircle(color = OutlineColor, radius = unit * 1.5f, center = Offset(cx, mouthY + unit * 0.4f), style = Stroke(unit * 0.6f))
        }
        else -> {
            // Subtle lipstick tint when customized + clean sweet chibi smile
            if (lipIntensity > 0.68f) {
                drawOval(
                    color = lipColor.copy(alpha = lipIntensity * 0.65f),
                    topLeft = Offset(cx - unit * 2.7f, mouthY - unit * 0.6f),
                    size = Size(unit * 5.4f, unit * 2.0f)
                )
                drawCircle(
                    color = lipHighlight.copy(alpha = 0.7f),
                    radius = unit * 0.48f,
                    center = Offset(cx + unit * 0.8f, mouthY + unit * 0.4f)
                )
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
    color: HairColor
) {
    val strokeW = unit * 1.0f
    val crownY = headY - headRy * 1.18f

    // Exact signature Tania hair silhouette:
    // - Cute crown parting dimple top-center-right
    // - Thick left side lock + subtle outer wisp
    // - Layered bangs sweeping diagonally left with sweet forehead opening on right
    // - Long right side lock draping gracefully down over right shoulder!
    val sideLockBottom = if (style == HairStyle.CUTE_BOB || style == HairStyle.HIGH_BUN) {
        headY + headRy * 1.18f
    } else {
        headY + headRy * 1.65f
    }

    val bangsPath = Path().apply {
        // Start at left outer hairline
        moveTo(cx - headRx * 1.06f, headY + headRy * 0.28f)
        // Left framing lock curving softly inward at tip
        cubicTo(
            cx - headRx * 1.15f, headY + headRy * 0.78f,
            cx - headRx * 1.02f, headY + headRy * 1.25f,
            cx - headRx * 0.86f, headY + headRy * 1.44f
        )
        quadraticTo(cx - headRx * 0.82f, headY + headRy * 0.8f, cx - headRx * 0.86f, headY + headRy * 0.12f)

        // Sweeping layered bangs from left to right (matching reference!)
        quadraticTo(cx - headRx * 0.68f, headY + headRy * 0.02f, cx - headRx * 0.56f, headY - headRy * 0.26f)
        quadraticTo(cx - headRx * 0.44f, headY + headRy * 0.04f, cx - headRx * 0.22f, headY - headRy * 0.34f)
        quadraticTo(cx - headRx * 0.04f, headY - headRy * 0.02f, cx + headRx * 0.18f, headY - headRy * 0.52f)
        // Forehead gap on viewer's right showing eyebrow, then sweeping into right side lock
        quadraticTo(cx + headRx * 0.58f, headY - headRy * 0.22f, cx + headRx * 0.76f, headY + headRy * 0.18f)

        // Right cheek framing lock draping gracefully down over shoulder
        cubicTo(
            cx + headRx * 0.80f, headY + headRy * 0.75f,
            cx + headRx * 0.74f, sideLockBottom - unit * 4.5f,
            cx + headRx * 0.54f, sideLockBottom
        )
        cubicTo(
            cx + headRx * 0.88f, sideLockBottom - unit * 4f,
            cx + headRx * 1.06f, headY + headRy * 0.55f,
            cx + headRx * 1.04f, headY - headRy * 0.18f
        )

        // Dome right side up to cute parting dimple
        cubicTo(
            cx + headRx * 0.98f, crownY + unit * 2.5f,
            cx + headRx * 0.55f, crownY - unit * 1.2f,
            cx + headRx * 0.14f, crownY + unit * 0.4f
        )
        // Little crown parting dip
        quadraticTo(cx + headRx * 0.08f, crownY + unit * 1.4f, cx + headRx * 0.02f, crownY + unit * 0.3f)
        // Dome left side down
        cubicTo(
            cx - headRx * 0.52f, crownY - unit * 1.0f,
            cx - headRx * 1.02f, crownY + unit * 2.5f,
            cx - headRx * 1.06f, headY + headRy * 0.28f
        )
        close()
    }

    drawPath(bangsPath, brush = Brush.verticalGradient(listOf(color.baseColor, color.shadeColor)))
    drawPath(bangsPath, color = OutlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))

    // Delicate extra wisp on far left cheek like reference drawing
    drawArc(
        color = OutlineColor,
        startAngle = 160f,
        sweepAngle = 55f,
        useCenter = false,
        topLeft = Offset(cx - headRx * 1.22f, headY - headRy * 0.05f),
        size = Size(unit * 5f, headRy * 0.8f),
        style = Stroke(width = unit * 0.65f, cap = StrokeCap.Round)
    )

    // Soft glossy anime hair shine highlights across crown
    drawArc(
        color = color.highlightColor.copy(alpha = 0.82f),
        startAngle = 205f,
        sweepAngle = 52f,
        useCenter = false,
        topLeft = Offset(cx - headRx * 0.78f, crownY + unit * 4.5f),
        size = Size(headRx * 0.68f, headRy * 0.35f),
        style = Stroke(width = unit * 2.3f, cap = StrokeCap.Round)
    )
    drawArc(
        color = color.highlightColor.copy(alpha = 0.82f),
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
            drawLine(color = primary, start = Offset(cx - eyeOffsetX + unit * 4f, eyeY), end = Offset(cx + eyeOffsetX - unit * 4f, eyeY), strokeWidth = unit * 1.1f)
            listOf(-1f, 1f).forEach { dir ->
                val gx = cx + dir * eyeOffsetX
                drawHeart(Offset(gx, eyeY + unit * 1.2f), unit * 5.8f, primary.copy(alpha = 0.86f))
                drawHeartStroke(Offset(gx, eyeY + unit * 1.2f), unit * 5.8f, OutlineColor, unit * 0.8f)
            }
        }
        AccessoryVisualType.ROUND_GLASSES -> {
            drawLine(color = primary, start = Offset(cx - unit * 3.2f, eyeY), end = Offset(cx + unit * 3.2f, eyeY), strokeWidth = unit * 0.9f)
            listOf(-1f, 1f).forEach { dir ->
                val gx = cx + dir * eyeOffsetX
                drawCircle(color = accent.copy(alpha = 0.25f), radius = unit * 6.5f, center = Offset(gx, eyeY))
                drawCircle(color = primary, radius = unit * 6.5f, center = Offset(gx, eyeY), style = Stroke(unit * 1.1f))
            }
        }
        AccessoryVisualType.PASTEL_HEADPHONES -> {
            drawArc(
                color = primary,
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = false,
                topLeft = Offset(cx - headRx * 1.08f, headY - headRy * 1.22f),
                size = Size(headRx * 2.16f, headRy * 2.1f),
                style = Stroke(width = unit * 2.6f, cap = StrokeCap.Round)
            )
            listOf(-1f, 1f).forEach { dir ->
                drawCircle(color = primary, radius = unit * 3.2f, center = Offset(cx + dir * headRx * 0.62f, headY - headRy * 1.12f))
                drawCircle(color = accent, radius = unit * 1.8f, center = Offset(cx + dir * headRx * 0.62f, headY - headRy * 1.12f))
                drawOval(
                    color = primary,
                    topLeft = Offset(cx + dir * headRx * 1.0f - unit * 3f, headY - unit * 2.5f),
                    size = Size(unit * 6f, unit * 8.5f)
                )
                drawOval(
                    color = OutlineColor,
                    topLeft = Offset(cx + dir * headRx * 1.0f - unit * 3f, headY - unit * 2.5f),
                    size = Size(unit * 6f, unit * 8.5f),
                    style = Stroke(unit * 0.8f)
                )
            }
        }
        AccessoryVisualType.AIRPODS -> {
            val ex = cx + headRx * 0.96f
            val ey = headY + headRy * 0.30f
            drawLine(color = primary, start = Offset(ex, ey), end = Offset(ex + unit * 0.4f, ey + unit * 4.5f), strokeWidth = unit * 1.5f, cap = StrokeCap.Round)
            drawCircle(color = primary, radius = unit * 1.6f, center = Offset(ex, ey))
            drawCircle(color = OutlineColor, radius = unit * 1.6f, center = Offset(ex, ey), style = Stroke(unit * 0.5f))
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
    cubicTo(
        center.x - r * 1.35f, center.y + r * 0.1f,
        center.x - r * 1.1f, center.y - r * 0.95f,
        center.x, center.y - r * 0.3f
    )
    cubicTo(
        center.x + r * 1.1f, center.y - r * 0.95f,
        center.x + r * 1.35f, center.y + r * 0.1f,
        center.x, center.y + r * 0.72f
    )
    close()
}
