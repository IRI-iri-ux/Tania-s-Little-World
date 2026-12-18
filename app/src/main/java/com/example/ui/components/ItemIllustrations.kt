package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.AccessoryItem
import com.example.model.AccessoryVisualType
import com.example.model.BottomItem
import com.example.model.BottomStyle
import com.example.model.HairColor
import com.example.model.HairStyle
import com.example.model.LashStyle
import com.example.model.MakeupCategory
import com.example.model.MakeupItem
import com.example.model.ShoeItem
import com.example.model.TopItem
import com.example.model.TopStyle

private val IconOutline = Color(0xFF6B463C)

@Composable
fun TopItemPreview(item: TopItem, modifier: Modifier = Modifier.size(56.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.25f, h * 0.22f)
            lineTo(w * 0.08f, h * 0.42f)
            lineTo(w * 0.22f, h * 0.54f)
            lineTo(w * 0.28f, h * 0.44f)
            lineTo(w * 0.28f, h * 0.84f)
            lineTo(w * 0.72f, h * 0.84f)
            lineTo(w * 0.72f, h * 0.44f)
            lineTo(w * 0.78f, h * 0.54f)
            lineTo(w * 0.92f, h * 0.42f)
            lineTo(w * 0.75f, h * 0.22f)
            quadraticTo(w * 0.5f, h * 0.3f, w * 0.25f, h * 0.22f)
            close()
        }
        drawPath(path, color = item.primaryColor)
        drawPath(path, color = IconOutline, style = Stroke(width = w * 0.045f, join = StrokeJoin.Round))
        if (item.style == TopStyle.HOODIE || item.style == TopStyle.TSHIRT_HEART || item.style == TopStyle.CHERRY_BLOUSE) {
            drawCircle(color = item.accentColor, radius = w * 0.09f, center = Offset(w * 0.5f, h * 0.54f))
        } else {
            drawLine(color = item.accentColor, start = Offset(w * 0.36f, h * 0.5f), end = Offset(w * 0.64f, h * 0.5f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun BottomItemPreview(item: BottomItem, modifier: Modifier = Modifier.size(56.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (item.style) {
            BottomStyle.PLEATED_SKIRT, BottomStyle.TULLE_SKIRT -> {
                val path = Path().apply {
                    moveTo(w * 0.28f, h * 0.22f)
                    lineTo(w * 0.72f, h * 0.22f)
                    lineTo(w * 0.86f, h * 0.80f)
                    lineTo(w * 0.14f, h * 0.80f)
                    close()
                }
                drawPath(path, color = item.primaryColor)
                drawLine(color = item.accentColor, start = Offset(w * 0.4f, h * 0.26f), end = Offset(w * 0.32f, h * 0.76f), strokeWidth = w * 0.05f)
                drawLine(color = item.accentColor, start = Offset(w * 0.6f, h * 0.26f), end = Offset(w * 0.68f, h * 0.76f), strokeWidth = w * 0.05f)
                drawPath(path, color = IconOutline, style = Stroke(width = w * 0.045f, join = StrokeJoin.Round))
            }
            else -> {
                val isShorts = item.style == BottomStyle.DENIM_SHORTS || item.style == BottomStyle.BEACH_SHORTS || item.style == BottomStyle.SPORT_SHORTS
                val legEnd = if (isShorts) h * 0.64f else h * 0.86f
                val path = Path().apply {
                    moveTo(w * 0.25f, h * 0.18f)
                    lineTo(w * 0.75f, h * 0.18f)
                    lineTo(w * 0.82f, legEnd)
                    lineTo(w * 0.56f, legEnd)
                    lineTo(w * 0.50f, h * 0.45f)
                    lineTo(w * 0.44f, legEnd)
                    lineTo(w * 0.18f, legEnd)
                    close()
                }
                drawPath(path, color = item.primaryColor)
                drawPath(path, color = IconOutline, style = Stroke(width = w * 0.045f, join = StrokeJoin.Round))
            }
        }
    }
}

@Composable
fun ShoeItemPreview(item: ShoeItem, modifier: Modifier = Modifier.size(56.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = item.primaryColor,
            topLeft = Offset(w * 0.16f, h * 0.42f),
            size = Size(w * 0.68f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.14f)
        )
        drawRoundRect(
            color = item.accentColor,
            topLeft = Offset(w * 0.16f, h * 0.66f),
            size = Size(w * 0.68f, h * 0.10f),
            cornerRadius = CornerRadius(w * 0.06f)
        )
        drawRoundRect(
            color = IconOutline,
            topLeft = Offset(w * 0.16f, h * 0.42f),
            size = Size(w * 0.68f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.14f),
            style = Stroke(width = w * 0.045f)
        )
    }
}

@Composable
fun HairStylePreview(style: HairStyle, hairColor: HairColor, modifier: Modifier = Modifier.size(56.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawCircle(color = hairColor.baseColor, radius = w * 0.28f, center = Offset(w * 0.5f, h * 0.42f))
        when (style) {
            HairStyle.TWIN_TAILS, HairStyle.BRAIDED_TAILS -> {
                drawOval(color = hairColor.shadeColor, topLeft = Offset(w * 0.08f, h * 0.38f), size = Size(w * 0.2f, h * 0.44f))
                drawOval(color = hairColor.shadeColor, topLeft = Offset(w * 0.72f, h * 0.38f), size = Size(w * 0.2f, h * 0.44f))
            }
            HairStyle.HIGH_BUN -> {
                drawCircle(color = hairColor.shadeColor, radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.18f))
            }
            HairStyle.DOUBLE_BUNS -> {
                drawCircle(color = hairColor.shadeColor, radius = w * 0.14f, center = Offset(w * 0.26f, h * 0.22f))
                drawCircle(color = hairColor.shadeColor, radius = w * 0.14f, center = Offset(w * 0.74f, h * 0.22f))
            }
            HairStyle.LONG_WAVY, HairStyle.SLEEK_STRAIGHT -> {
                drawRoundRect(
                    color = hairColor.shadeColor,
                    topLeft = Offset(w * 0.22f, h * 0.4f),
                    size = Size(w * 0.56f, h * 0.44f),
                    cornerRadius = CornerRadius(w * 0.16f)
                )
            }
            HairStyle.CUTE_BOB -> {
                drawRoundRect(
                    color = hairColor.shadeColor,
                    topLeft = Offset(w * 0.24f, h * 0.4f),
                    size = Size(w * 0.52f, h * 0.26f),
                    cornerRadius = CornerRadius(w * 0.16f)
                )
            }
        }
        drawCircle(color = IconOutline, radius = w * 0.28f, center = Offset(w * 0.5f, h * 0.42f), style = Stroke(w * 0.045f))
    }
}

@Composable
fun AccessoryItemPreview(item: AccessoryItem, modifier: Modifier = Modifier.size(56.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.042f
        when (item.visualType) {
            AccessoryVisualType.IPHONE -> {
                drawRoundRect(item.primaryColor, Offset(w * 0.28f, h * 0.12f), Size(w * 0.44f, h * 0.76f), CornerRadius(w * 0.1f))
                drawRoundRect(IconOutline, Offset(w * 0.28f, h * 0.12f), Size(w * 0.44f, h * 0.76f), CornerRadius(w * 0.1f), style = Stroke(stroke))
                drawRoundRect(item.accentColor, Offset(w * 0.34f, h * 0.18f), Size(w * 0.18f, h * 0.18f), CornerRadius(w * 0.04f))
                drawCircle(IconOutline, radius = w * 0.03f, center = Offset(w * 0.40f, h * 0.24f))
                drawCircle(IconOutline, radius = w * 0.03f, center = Offset(w * 0.46f, h * 0.30f))
            }
            AccessoryVisualType.AIRPODS -> {
                drawRoundRect(item.primaryColor, Offset(w * 0.2f, h * 0.25f), Size(w * 0.6f, h * 0.52f), CornerRadius(w * 0.18f))
                drawRoundRect(IconOutline, Offset(w * 0.2f, h * 0.25f), Size(w * 0.6f, h * 0.52f), CornerRadius(w * 0.18f), style = Stroke(stroke))
                drawLine(IconOutline, Offset(w * 0.2f, h * 0.45f), Offset(w * 0.8f, h * 0.45f), strokeWidth = stroke * 0.7f)
                drawCircle(Color(0xFF8BE0C5), radius = w * 0.035f, center = Offset(w * 0.5f, h * 0.57f))
            }
            AccessoryVisualType.APPLE_WATCH -> {
                drawRoundRect(item.primaryColor, Offset(w * 0.38f, h * 0.1f), Size(w * 0.24f, h * 0.8f), CornerRadius(w * 0.08f))
                drawRoundRect(item.accentColor, Offset(w * 0.31f, h * 0.28f), Size(w * 0.38f, h * 0.44f), CornerRadius(w * 0.1f))
                drawRoundRect(IconOutline, Offset(w * 0.31f, h * 0.28f), Size(w * 0.38f, h * 0.44f), CornerRadius(w * 0.1f), style = Stroke(stroke))
                drawCircle(Color(0xFFFF88B5), radius = w * 0.09f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(w * 0.03f))
            }
            AccessoryVisualType.IPAD -> {
                drawRoundRect(item.primaryColor, Offset(w * 0.2f, h * 0.14f), Size(w * 0.6f, h * 0.72f), CornerRadius(w * 0.08f))
                drawRoundRect(item.accentColor, Offset(w * 0.26f, h * 0.20f), Size(w * 0.48f, h * 0.60f), CornerRadius(w * 0.04f))
                drawRoundRect(IconOutline, Offset(w * 0.2f, h * 0.14f), Size(w * 0.6f, h * 0.72f), CornerRadius(w * 0.08f), style = Stroke(stroke))
            }
            AccessoryVisualType.MACBOOK -> {
                drawRoundRect(item.primaryColor, Offset(w * 0.16f, h * 0.22f), Size(w * 0.68f, h * 0.48f), CornerRadius(w * 0.06f))
                drawRoundRect(IconOutline, Offset(w * 0.16f, h * 0.22f), Size(w * 0.68f, h * 0.48f), CornerRadius(w * 0.06f), style = Stroke(stroke))
                drawRoundRect(item.accentColor, Offset(w * 0.1f, h * 0.70f), Size(w * 0.8f, h * 0.10f), CornerRadius(w * 0.04f))
                drawCircle(item.accentColor, radius = w * 0.07f, center = Offset(w * 0.5f, h * 0.46f))
            }
            AccessoryVisualType.HEART_SUNGLASSES, AccessoryVisualType.ROUND_GLASSES -> {
                drawCircle(item.primaryColor, radius = w * 0.17f, center = Offset(w * 0.32f, h * 0.52f))
                drawCircle(item.primaryColor, radius = w * 0.17f, center = Offset(w * 0.68f, h * 0.52f))
                drawLine(IconOutline, Offset(w * 0.46f, h * 0.5f), Offset(w * 0.54f, h * 0.5f), strokeWidth = stroke)
            }
            AccessoryVisualType.PASTEL_HEADPHONES -> {
                drawArc(item.primaryColor, 180f, 180f, false, Offset(w * 0.22f, h * 0.2f), Size(w * 0.56f, h * 0.55f), style = Stroke(w * 0.1f, cap = StrokeCap.Round))
                drawOval(item.primaryColor, Offset(w * 0.14f, h * 0.46f), Size(w * 0.18f, h * 0.32f))
                drawOval(item.primaryColor, Offset(w * 0.68f, h * 0.46f), Size(w * 0.18f, h * 0.32f))
            }
            AccessoryVisualType.QUILTED_BAG, AccessoryVisualType.MINI_BACKPACK, AccessoryVisualType.BEACH_TOTE -> {
                drawArc(item.accentColor, 180f, 180f, false, Offset(w * 0.32f, h * 0.16f), Size(w * 0.36f, h * 0.3f), style = Stroke(stroke))
                drawRoundRect(item.primaryColor, Offset(w * 0.22f, h * 0.34f), Size(w * 0.56f, h * 0.46f), CornerRadius(w * 0.1f))
                drawRoundRect(IconOutline, Offset(w * 0.22f, h * 0.34f), Size(w * 0.56f, h * 0.46f), CornerRadius(w * 0.1f), style = Stroke(stroke))
            }
            AccessoryVisualType.PEARL_NECKLACE, AccessoryVisualType.STAR_EARRINGS -> {
                for (i in 0..4) {
                    drawCircle(item.primaryColor, radius = w * 0.08f, center = Offset(w * (0.24f + i * 0.13f), h * (0.45f + (2 - kotlin.math.abs(2 - i)) * 0.08f)))
                }
                drawCircle(item.accentColor, radius = w * 0.1f, center = Offset(w * 0.5f, h * 0.7f))
            }
        }
    }
}

@Composable
fun MakeupItemPreview(item: MakeupItem, modifier: Modifier = Modifier.size(56.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.045f
        when (item.category) {
            MakeupCategory.EYESHADOW -> {
                drawRoundRect(Color(0xFFFFEBF2), Offset(w * 0.16f, h * 0.26f), Size(w * 0.68f, h * 0.48f), CornerRadius(w * 0.12f))
                drawRoundRect(IconOutline, Offset(w * 0.16f, h * 0.26f), Size(w * 0.68f, h * 0.48f), CornerRadius(w * 0.12f), style = Stroke(stroke))
                drawCircle(item.color, radius = w * 0.14f, center = Offset(w * 0.38f, h * 0.5f))
                drawCircle(item.secondaryColor, radius = w * 0.14f, center = Offset(w * 0.64f, h * 0.5f))
            }
            MakeupCategory.BLUSH -> {
                drawCircle(Color(0xFFFFF3E4), radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.5f))
                drawCircle(IconOutline, radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(stroke))
                drawCircle(item.color, radius = w * 0.23f, center = Offset(w * 0.5f, h * 0.5f))
            }
            MakeupCategory.EYELASHES -> {
                drawArc(item.color, 185f, 170f, false, Offset(w * 0.18f, h * 0.42f), Size(w * 0.64f, h * 0.32f), style = Stroke(w * 0.08f, cap = StrokeCap.Round))
                val lashCount = if (item.lashStyle == LashStyle.NATURAL) 3 else 5
                for (i in 0 until lashCount) {
                    val fx = w * (0.25f + i * (0.5f / (lashCount - 1)))
                    drawLine(item.color, Offset(fx, h * 0.44f), Offset(fx + (i - lashCount / 2f) * w * 0.04f, h * 0.26f), strokeWidth = w * 0.04f, cap = StrokeCap.Round)
                }
            }
            MakeupCategory.LIPSTICK -> {
                drawRoundRect(Color(0xFFFFD868), Offset(w * 0.36f, h * 0.52f), Size(w * 0.28f, h * 0.34f), CornerRadius(w * 0.06f))
                drawRoundRect(IconOutline, Offset(w * 0.36f, h * 0.52f), Size(w * 0.28f, h * 0.34f), CornerRadius(w * 0.06f), style = Stroke(stroke))
                val tip = Path().apply {
                    moveTo(w * 0.40f, h * 0.52f)
                    lineTo(w * 0.40f, h * 0.24f)
                    lineTo(w * 0.60f, h * 0.16f)
                    lineTo(w * 0.60f, h * 0.52f)
                    close()
                }
                drawPath(tip, color = item.color)
                drawPath(tip, color = IconOutline, style = Stroke(stroke, join = StrokeJoin.Round))
            }
        }
    }
}
