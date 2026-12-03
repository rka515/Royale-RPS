package com.example.ui.components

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
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.RockyMood
import com.example.ui.theme.RoyaleThemeTokens
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun RockyMascot(
    mood: RockyMood,
    size: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    val palette = RoyaleThemeTokens.palette
    val infinite = rememberInfiniteTransition(label = "rocky_anim")

    val floatPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rocky_float"
    )

    val jumpPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 460, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rocky_jump"
    )

    val targetTilt = when (mood) {
        RockyMood.FALL_DOWN -> 68f
        RockyMood.CONFUSED -> -14f
        RockyMood.LAUGHING -> 8f
        RockyMood.SARCASTIC_THUMBS_UP -> -6f
        else -> 0f
    }
    val tiltDeg by animateFloatAsState(
        targetValue = targetTilt,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 280f),
        label = "rocky_tilt"
    )

    val bodyLime = palette.electricLime
    val bodyGreen = palette.neonGreen
    val gold = palette.goldAccent

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Rocky mascot" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f

            val verticalOffset = when (mood) {
                RockyMood.HAPPY, RockyMood.CELEBRATING -> -jumpPhase * h * 0.14f
                RockyMood.FALL_DOWN -> h * 0.10f
                else -> sin(floatPhase) * h * 0.045f
            }

            val shakeX = if (mood == RockyMood.SHOCKED) {
                sin(floatPhase * 8f) * w * 0.03f
            } else {
                0f
            }

            // Ground shadow
            drawOval(
                color = Color.Black.copy(alpha = 0.28f),
                topLeft = Offset(cx - w * 0.28f, h * 0.84f),
                size = Size(w * 0.56f, h * 0.10f)
            )

            rotate(degrees = tiltDeg, pivot = Offset(cx, cy + h * 0.12f)) {
                val bx = cx + shakeX
                val by = cy + verticalOffset

                // Soft neon aura behind Rocky
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            bodyLime.copy(alpha = 0.34f),
                            Color.Transparent
                        ),
                        center = Offset(bx, by),
                        radius = w * 0.48f
                    ),
                    radius = w * 0.48f,
                    center = Offset(bx, by)
                )

                // Cute leafy/crown sprout on top
                val leafPath = Path().apply {
                    moveTo(bx, by - h * 0.27f)
                    quadraticTo(bx - w * 0.10f, by - h * 0.42f, bx - w * 0.02f, by - h * 0.37f)
                    quadraticTo(bx + w * 0.09f, by - h * 0.44f, bx + w * 0.04f, by - h * 0.27f)
                    close()
                }
                drawPath(leafPath, color = bodyLime)

                // Main rounded gem/slime body
                val bodyW = w * 0.60f
                val bodyH = h * 0.56f
                val bodyTopLeft = Offset(bx - bodyW / 2f, by - bodyH / 2f + h * 0.04f)

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(bodyLime, bodyGreen, Color(0xFF1B8A4B)),
                        startY = bodyTopLeft.y,
                        endY = bodyTopLeft.y + bodyH
                    ),
                    topLeft = bodyTopLeft,
                    size = Size(bodyW, bodyH),
                    cornerRadius = CornerRadius(w * 0.24f, w * 0.24f)
                )

                // Glossy top-left shine
                drawOval(
                    color = Color.White.copy(alpha = 0.38f),
                    topLeft = Offset(bodyTopLeft.x + bodyW * 0.16f, bodyTopLeft.y + bodyH * 0.10f),
                    size = Size(bodyW * 0.34f, bodyH * 0.14f)
                )

                // Arms based on mood
                drawRockyArms(mood, bx, by, w, h, bodyGreen, bodyLime, jumpPhase)

                // Face expressions
                drawRockyFace(mood, bx, by, w, h, gold, floatPhase)

                // Celebration Crown & Sparkles
                if (mood == RockyMood.CELEBRATING) {
                    val crownY = bodyTopLeft.y - h * 0.06f
                    val crown = Path().apply {
                        moveTo(bx - w * 0.16f, crownY + h * 0.08f)
                        lineTo(bx - w * 0.19f, crownY - h * 0.06f)
                        lineTo(bx - w * 0.07f, crownY + h * 0.01f)
                        lineTo(bx, crownY - h * 0.10f)
                        lineTo(bx + w * 0.07f, crownY + h * 0.01f)
                        lineTo(bx + w * 0.19f, crownY - h * 0.06f)
                        lineTo(bx + w * 0.16f, crownY + h * 0.08f)
                        close()
                    }
                    drawPath(crown, color = gold)
                    drawPath(crown, color = Color.White.copy(alpha = 0.5f), style = Stroke(width = 1.5f))
                }
            }

            // Floating "?" when confused
            if (mood == RockyMood.CONFUSED) {
                val qx = cx + w * 0.31f
                val qy = cy - h * 0.28f + sin(floatPhase * 2f) * 3f
                drawCircle(color = gold.copy(alpha = 0.22f), radius = w * 0.09f, center = Offset(qx, qy))
                drawArc(
                    color = gold,
                    startAngle = 190f,
                    sweepAngle = 220f,
                    useCenter = false,
                    topLeft = Offset(qx - w * 0.04f, qy - h * 0.05f),
                    size = Size(w * 0.08f, h * 0.07f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
                drawCircle(color = gold, radius = 1.8.dp.toPx(), center = Offset(qx, qy + h * 0.048f))
            }
        }
    }
}

private fun DrawScope.drawRockyArms(
    mood: RockyMood,
    bx: Float,
    by: Float,
    w: Float,
    h: Float,
    armColor: Color,
    thumbColor: Color,
    jumpPhase: Float
) {
    val leftShoulder = Offset(bx - w * 0.28f, by + h * 0.06f)
    val rightShoulder = Offset(bx + w * 0.28f, by + h * 0.06f)
    val armStroke = w * 0.075f

    when (mood) {
        RockyMood.HAPPY, RockyMood.CELEBRATING -> {
            val lift = h * (0.14f + 0.06f * jumpPhase)
            drawLine(armColor, leftShoulder, Offset(bx - w * 0.40f, by - lift), strokeWidth = armStroke, cap = StrokeCap.Round)
            drawLine(armColor, rightShoulder, Offset(bx + w * 0.40f, by - lift), strokeWidth = armStroke, cap = StrokeCap.Round)
        }
        RockyMood.COVER_FACE -> {
            val eyeLeft = Offset(bx - w * 0.11f, by - h * 0.02f)
            val eyeRight = Offset(bx + w * 0.11f, by - h * 0.02f)
            drawLine(armColor, leftShoulder, eyeLeft, strokeWidth = armStroke * 1.15f, cap = StrokeCap.Round)
            drawLine(armColor, rightShoulder, eyeRight, strokeWidth = armStroke * 1.15f, cap = StrokeCap.Round)
            drawCircle(thumbColor, radius = armStroke * 0.72f, center = eyeLeft)
            drawCircle(thumbColor, radius = armStroke * 0.72f, center = eyeRight)
        }
        RockyMood.SARCASTIC_THUMBS_UP -> {
            drawLine(armColor, leftShoulder, Offset(bx - w * 0.36f, by + h * 0.15f), strokeWidth = armStroke, cap = StrokeCap.Round)
            val handPos = Offset(bx + w * 0.40f, by + h * 0.02f)
            drawLine(armColor, rightShoulder, handPos, strokeWidth = armStroke, cap = StrokeCap.Round)
            // Thumbs up!
            drawCircle(thumbColor, radius = armStroke * 0.65f, center = handPos)
            drawLine(
                thumbColor,
                handPos,
                Offset(handPos.x, handPos.y - h * 0.09f),
                strokeWidth = armStroke * 0.55f,
                cap = StrokeCap.Round
            )
        }
        else -> {
            drawLine(armColor, leftShoulder, Offset(bx - w * 0.38f, by + h * 0.13f), strokeWidth = armStroke, cap = StrokeCap.Round)
            drawLine(armColor, rightShoulder, Offset(bx + w * 0.38f, by + h * 0.13f), strokeWidth = armStroke, cap = StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawRockyFace(
    mood: RockyMood,
    bx: Float,
    by: Float,
    w: Float,
    h: Float,
    gold: Color,
    floatPhase: Float
) {
    val eyeY = by - h * 0.02f
    val leftEyeX = bx - w * 0.11f
    val rightEyeX = bx + w * 0.11f
    val darkInk = Color(0xFF031B13)

    // Rosy cheeks
    drawOval(
        color = Color(0xFFFF7A9E).copy(alpha = 0.42f),
        topLeft = Offset(leftEyeX - w * 0.09f, eyeY + h * 0.07f),
        size = Size(w * 0.10f, h * 0.055f)
    )
    drawOval(
        color = Color(0xFFFF7A9E).copy(alpha = 0.42f),
        topLeft = Offset(rightEyeX - w * 0.01f, eyeY + h * 0.07f),
        size = Size(w * 0.10f, h * 0.055f)
    )

    when (mood) {
        RockyMood.LAUGHING, RockyMood.HAPPY, RockyMood.CELEBRATING -> {
            // Joyful arched ^ ^ eyes
            val archStroke = Stroke(width = w * 0.038f, cap = StrokeCap.Round)
            drawArc(darkInk, 195f, 150f, false, Offset(leftEyeX - w * 0.06f, eyeY - h * 0.04f), Size(w * 0.12f, h * 0.08f), style = archStroke)
            drawArc(darkInk, 195f, 150f, false, Offset(rightEyeX - w * 0.06f, eyeY - h * 0.04f), Size(w * 0.12f, h * 0.08f), style = archStroke)

            // Big happy mouth
            drawArc(
                color = darkInk,
                startAngle = 10f,
                sweepAngle = 160f,
                useCenter = true,
                topLeft = Offset(bx - w * 0.12f, by + h * 0.05f),
                size = Size(w * 0.24f, h * 0.15f)
            )
            // Little tongue
            drawOval(
                color = Color(0xFFFF6B8B),
                topLeft = Offset(bx - w * 0.05f, by + h * 0.12f),
                size = Size(w * 0.10f, h * 0.055f)
            )
        }
        RockyMood.SHOCKED -> {
            // Wide white saucer eyes + tiny pupils
            drawCircle(Color.White, radius = w * 0.075f, center = Offset(leftEyeX, eyeY))
            drawCircle(Color.White, radius = w * 0.075f, center = Offset(rightEyeX, eyeY))
            drawCircle(darkInk, radius = w * 0.028f, center = Offset(leftEyeX, eyeY))
            drawCircle(darkInk, radius = w * 0.028f, center = Offset(rightEyeX, eyeY))
            // "O" shocked mouth
            drawOval(
                color = darkInk,
                topLeft = Offset(bx - w * 0.055f, by + h * 0.09f),
                size = Size(w * 0.11f, h * 0.11f)
            )
        }
        RockyMood.FALL_DOWN -> {
            // X _ X dizzy eyes
            val stroke = Stroke(width = w * 0.032f, cap = StrokeCap.Round)
            val r = w * 0.045f
            listOf(leftEyeX, rightEyeX).forEach { ex ->
                drawLine(darkInk, Offset(ex - r, eyeY - r), Offset(ex + r, eyeY + r), strokeWidth = stroke.width, cap = StrokeCap.Round)
                drawLine(darkInk, Offset(ex + r, eyeY - r), Offset(ex - r, eyeY + r), strokeWidth = stroke.width, cap = StrokeCap.Round)
            }
            // Wavy dizzy mouth
            drawArc(
                color = darkInk,
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(bx - w * 0.09f, by + h * 0.11f),
                size = Size(w * 0.18f, h * 0.08f),
                style = stroke
            )
        }
        RockyMood.SARCASTIC_THUMBS_UP -> {
            // Half-lidded unimpressed eyes
            drawCircle(Color.White, radius = w * 0.06f, center = Offset(leftEyeX, eyeY))
            drawCircle(Color.White, radius = w * 0.06f, center = Offset(rightEyeX, eyeY))
            drawCircle(darkInk, radius = w * 0.03f, center = Offset(leftEyeX + 1.5f, eyeY + 1.5f))
            drawCircle(darkInk, radius = w * 0.03f, center = Offset(rightEyeX + 1.5f, eyeY + 1.5f))
            drawLine(darkInk, Offset(leftEyeX - w * 0.07f, eyeY - h * 0.025f), Offset(leftEyeX + w * 0.07f, eyeY - h * 0.025f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
            drawLine(darkInk, Offset(rightEyeX - w * 0.07f, eyeY - h * 0.025f), Offset(rightEyeX + w * 0.07f, eyeY - h * 0.025f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
            // Crooked smirk
            drawLine(darkInk, Offset(bx - w * 0.08f, by + h * 0.13f), Offset(bx + w * 0.09f, by + h * 0.10f), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
        }
        RockyMood.CONFUSED -> {
            drawCircle(darkInk, radius = w * 0.048f, center = Offset(leftEyeX, eyeY))
            drawCircle(darkInk, radius = w * 0.062f, center = Offset(rightEyeX, eyeY - h * 0.015f))
            drawCircle(Color.White, radius = w * 0.018f, center = Offset(leftEyeX - 2f, eyeY - 2f))
            drawCircle(Color.White, radius = w * 0.022f, center = Offset(rightEyeX - 2f, eyeY - h * 0.02f))
            // Raised eyebrow on right
            drawLine(darkInk, Offset(rightEyeX - w * 0.06f, eyeY - h * 0.10f), Offset(rightEyeX + w * 0.06f, eyeY - h * 0.12f), strokeWidth = w * 0.028f, cap = StrokeCap.Round)
            // Small flat/puzzled mouth
            drawLine(darkInk, Offset(bx - w * 0.06f, by + h * 0.12f), Offset(bx + w * 0.07f, by + h * 0.13f), strokeWidth = w * 0.03f, cap = StrokeCap.Round)
        }
        RockyMood.COVER_FACE -> {
            // Peeking tiny mouth beneath hands
            drawArc(
                color = darkInk,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(bx - w * 0.07f, by + h * 0.11f),
                size = Size(w * 0.14f, h * 0.06f),
                style = Stroke(width = w * 0.03f, cap = StrokeCap.Round)
            )
        }
        RockyMood.IDLE -> {
            // Friendly glossy eyes with periodic blink
            val blink = abs(sin(floatPhase * 0.5f)) < 0.08f
            if (blink) {
                drawLine(darkInk, Offset(leftEyeX - w * 0.05f, eyeY), Offset(leftEyeX + w * 0.05f, eyeY), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
                drawLine(darkInk, Offset(rightEyeX - w * 0.05f, eyeY), Offset(rightEyeX + w * 0.05f, eyeY), strokeWidth = w * 0.032f, cap = StrokeCap.Round)
            } else {
                drawCircle(darkInk, radius = w * 0.055f, center = Offset(leftEyeX, eyeY))
                drawCircle(darkInk, radius = w * 0.055f, center = Offset(rightEyeX, eyeY))
                drawCircle(Color.White, radius = w * 0.020f, center = Offset(leftEyeX - w * 0.018f, eyeY - h * 0.018f))
                drawCircle(Color.White, radius = w * 0.020f, center = Offset(rightEyeX - w * 0.018f, eyeY - h * 0.018f))
            }
            // Cute smile
            drawArc(
                color = darkInk,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(bx - w * 0.09f, by + h * 0.06f),
                size = Size(w * 0.18f, h * 0.09f),
                style = Stroke(width = w * 0.034f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}
