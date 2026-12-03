package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp
import com.example.model.RpsMove

@Composable
fun HandGestureIcon(
    move: RpsMove,
    accentColor: Color,
    modifier: Modifier = Modifier,
    mirrored: Boolean = false
) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            scale(scaleX = if (mirrored) -1f else 1f, scaleY = 1f) {
                when (move) {
                    RpsMove.ROCK -> drawRockFist(accentColor)
                    RpsMove.PAPER -> drawPaperPalm(accentColor)
                    RpsMove.SCISSORS -> drawScissorsV(accentColor)
                }
            }
        }
    }
}

private fun DrawScope.drawRockFist(accent: Color) {
    val w = size.width
    val h = size.height
    val fillBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFFC8FFD0), accent, Color(0xFF136841))
    )
    val rimColor = Color(0xFF031B13)

    // Aura glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent)
        ),
        radius = w * 0.48f
    )

    // Wrist cuff
    drawRoundRect(
        brush = fillBrush,
        topLeft = Offset(w * 0.34f, h * 0.68f),
        size = Size(w * 0.32f, h * 0.22f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )

    // Main fist body
    drawRoundRect(
        brush = fillBrush,
        topLeft = Offset(w * 0.22f, h * 0.28f),
        size = Size(w * 0.56f, h * 0.48f),
        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
    )
    drawRoundRect(
        color = rimColor,
        topLeft = Offset(w * 0.22f, h * 0.28f),
        size = Size(w * 0.56f, h * 0.48f),
        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
        style = Stroke(width = 2.dp.toPx())
    )

    // 4 curled knuckles across top
    val knuckleW = w * 0.125f
    val knuckleH = h * 0.22f
    for (i in 0 until 4) {
        val kx = w * 0.245f + i * (knuckleW + w * 0.01f)
        val ky = h * 0.23f + (if (i == 0 || i == 3) h * 0.03f else 0f)
        drawRoundRect(
            brush = fillBrush,
            topLeft = Offset(kx, ky),
            size = Size(knuckleW, knuckleH),
            cornerRadius = CornerRadius(knuckleW * 0.45f, knuckleW * 0.45f)
        )
        drawRoundRect(
            color = rimColor,
            topLeft = Offset(kx, ky),
            size = Size(knuckleW, knuckleH),
            cornerRadius = CornerRadius(knuckleW * 0.45f, knuckleW * 0.45f),
            style = Stroke(width = 1.6.dp.toPx())
        )
        // Specular knuckle shine
        drawOval(
            color = Color.White.copy(alpha = 0.45f),
            topLeft = Offset(kx + knuckleW * 0.2f, ky + knuckleH * 0.14f),
            size = Size(knuckleW * 0.6f, knuckleH * 0.22f)
        )
    }

    // Thumb folded across front
    rotate(-18f, pivot = Offset(w * 0.36f, h * 0.54f)) {
        drawRoundRect(
            brush = fillBrush,
            topLeft = Offset(w * 0.20f, h * 0.46f),
            size = Size(w * 0.36f, h * 0.15f),
            cornerRadius = CornerRadius(w * 0.075f, w * 0.075f)
        )
        drawRoundRect(
            color = rimColor,
            topLeft = Offset(w * 0.20f, h * 0.46f),
            size = Size(w * 0.36f, h * 0.15f),
            cornerRadius = CornerRadius(w * 0.075f, w * 0.075f),
            style = Stroke(width = 1.6.dp.toPx())
        )
    }
}

private fun DrawScope.drawPaperPalm(accent: Color) {
    val w = size.width
    val h = size.height
    val fillBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFFC8FFD0), accent, Color(0xFF136841))
    )
    val rimColor = Color(0xFF031B13)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.26f), Color.Transparent)
        ),
        radius = w * 0.48f
    )

    // 4 upright fingers
    val fingerSpecs = listOf(
        Triple(0.24f, 0.18f, 0.34f),
        Triple(0.37f, 0.11f, 0.41f),
        Triple(0.50f, 0.13f, 0.39f),
        Triple(0.63f, 0.21f, 0.31f)
    )
    val fingerW = w * 0.11f
    for ((fx, fy, fh) in fingerSpecs) {
        drawRoundRect(
            brush = fillBrush,
            topLeft = Offset(w * fx, h * fy),
            size = Size(fingerW, h * fh),
            cornerRadius = CornerRadius(fingerW * 0.5f, fingerW * 0.5f)
        )
        drawRoundRect(
            color = rimColor,
            topLeft = Offset(w * fx, h * fy),
            size = Size(fingerW, h * fh),
            cornerRadius = CornerRadius(fingerW * 0.5f, fingerW * 0.5f),
            style = Stroke(width = 1.6.dp.toPx())
        )
    }

    // Thumb angled out left
    rotate(-34f, pivot = Offset(w * 0.24f, h * 0.60f)) {
        drawRoundRect(
            brush = fillBrush,
            topLeft = Offset(w * 0.12f, h * 0.42f),
            size = Size(w * 0.12f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawRoundRect(
            color = rimColor,
            topLeft = Offset(w * 0.12f, h * 0.42f),
            size = Size(w * 0.12f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = Stroke(width = 1.6.dp.toPx())
        )
    }

    // Palm base
    drawRoundRect(
        brush = fillBrush,
        topLeft = Offset(w * 0.24f, h * 0.44f),
        size = Size(w * 0.50f, h * 0.38f),
        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
    )
    drawRoundRect(
        color = rimColor,
        topLeft = Offset(w * 0.24f, h * 0.44f),
        size = Size(w * 0.50f, h * 0.38f),
        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
        style = Stroke(width = 1.8.dp.toPx())
    )

    // Gloss highlight on palm
    drawOval(
        color = Color.White.copy(alpha = 0.32f),
        topLeft = Offset(w * 0.34f, h * 0.52f),
        size = Size(w * 0.26f, h * 0.12f)
    )
}

private fun DrawScope.drawScissorsV(accent: Color) {
    val w = size.width
    val h = size.height
    val fillBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFFFFF0A8), accent, Color(0xFF1D6E48))
    )
    val rimColor = Color(0xFF031B13)

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent)
        ),
        radius = w * 0.48f
    )

    // Left blade finger (Index)
    rotate(-16f, pivot = Offset(w * 0.42f, h * 0.52f)) {
        drawRoundRect(
            brush = fillBrush,
            topLeft = Offset(w * 0.34f, h * 0.12f),
            size = Size(w * 0.13f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.065f, w * 0.065f)
        )
        drawRoundRect(
            color = rimColor,
            topLeft = Offset(w * 0.34f, h * 0.12f),
            size = Size(w * 0.13f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.065f, w * 0.065f),
            style = Stroke(width = 1.6.dp.toPx())
        )
    }

    // Right blade finger (Middle)
    rotate(16f, pivot = Offset(w * 0.56f, h * 0.52f)) {
        drawRoundRect(
            brush = fillBrush,
            topLeft = Offset(w * 0.50f, h * 0.12f),
            size = Size(w * 0.13f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.065f, w * 0.065f)
        )
        drawRoundRect(
            color = rimColor,
            topLeft = Offset(w * 0.50f, h * 0.12f),
            size = Size(w * 0.13f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.065f, w * 0.065f),
            style = Stroke(width = 1.6.dp.toPx())
        )
    }

    // Palm base
    drawRoundRect(
        brush = fillBrush,
        topLeft = Offset(w * 0.26f, h * 0.45f),
        size = Size(w * 0.48f, h * 0.38f),
        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
    )
    drawRoundRect(
        color = rimColor,
        topLeft = Offset(w * 0.26f, h * 0.45f),
        size = Size(w * 0.48f, h * 0.38f),
        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
        style = Stroke(width = 1.8.dp.toPx())
    )

    // Folded ring & pinky knuckles
    for (i in 0..1) {
        val kx = w * (0.50f + i * 0.11f)
        drawRoundRect(
            brush = fillBrush,
            topLeft = Offset(kx, h * 0.48f),
            size = Size(w * 0.10f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawRoundRect(
            color = rimColor,
            topLeft = Offset(kx, h * 0.48f),
            size = Size(w * 0.10f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
            style = Stroke(width = 1.4.dp.toPx())
        )
    }

    // Thumb across folded fingers
    drawLine(
        color = rimColor,
        start = Offset(w * 0.28f, h * 0.60f),
        end = Offset(w * 0.52f, h * 0.58f),
        strokeWidth = w * 0.12f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = accent,
        start = Offset(w * 0.29f, h * 0.60f),
        end = Offset(w * 0.51f, h * 0.58f),
        strokeWidth = w * 0.09f,
        cap = StrokeCap.Round
    )
}
