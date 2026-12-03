package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.model.AnimationIntensity
import com.example.ui.theme.RoyaleThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private enum class ParticleShape { RECT, CIRCLE, STAR }

private data class ConfettiParticle(
    val originX: Float,
    val originY: Float,
    val vx: Float,
    val vy: Float,
    val gravity: Float,
    val sizeDp: Float,
    val color: Color,
    val spinSpeed: Float,
    val initialAngle: Float,
    val shape: ParticleShape
)

@Composable
fun CelebrationOverlay(
    triggerKey: Int,
    isGrandVictory: Boolean,
    animationIntensity: AnimationIntensity,
    modifier: Modifier = Modifier,
    showFireworks: Boolean = isGrandVictory
) {
    if (triggerKey <= 0) return

    val palette = RoyaleThemeTokens.palette
    val progress = remember(triggerKey) { Animatable(0f) }

    val colors = remember(palette) {
        listOf(
            palette.electricLime,
            palette.neonGreen,
            palette.goldAccent,
            palette.softMint,
            Color(0xFF40E0D0),
            Color(0xFFFF70A6),
            Color(0xFFFFFFFF)
        )
    }

    val particles = remember(triggerKey, isGrandVictory, animationIntensity) {
        val rng = Random(triggerKey * 997 + if (isGrandVictory) 1 else 0)
        val baseCount = if (isGrandVictory) 96 else 52
        val count = (baseCount * animationIntensity.particleMultiplier).toInt().coerceAtLeast(14)
        List(count) { idx ->
            val fromLeft = idx % 3 == 0
            val fromRight = idx % 3 == 1
            val ox = when {
                isGrandVictory && idx % 5 == 0 -> 0.5f
                fromLeft -> 0.08f
                fromRight -> 0.92f
                else -> 0.25f + rng.nextFloat() * 0.5f
            }
            val oy = when {
                isGrandVictory && idx % 5 == 0 -> 0.28f
                fromLeft || fromRight -> 0.55f
                else -> 0.16f
            }
            val angle = when {
                fromLeft -> -1.15f + rng.nextFloat() * 0.85f
                fromRight -> -PI.toFloat() + 0.30f + rng.nextFloat() * 0.85f
                else -> rng.nextFloat() * 2f * PI.toFloat()
            }
            val speed = (if (isGrandVictory) 520f else 390f) * (0.45f + rng.nextFloat() * 0.8f)
            ConfettiParticle(
                originX = ox,
                originY = oy,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed - if (!isGrandVictory && !fromLeft && !fromRight) 120f else 180f,
                gravity = if (isGrandVictory) 420f else 480f,
                sizeDp = (5f + rng.nextFloat() * 6f),
                color = colors[idx % colors.size],
                spinSpeed = (rng.nextFloat() - 0.5f) * 720f,
                initialAngle = rng.nextFloat() * 360f,
                shape = ParticleShape.entries[idx % ParticleShape.entries.size]
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        val durationMs = ((if (isGrandVictory) 2400 else 1550) * animationIntensity.durationScale).toInt()
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = LinearEasing)
        )
    }

    val p = progress.value
    if (p >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val t = p * (if (isGrandVictory) 2.2f else 1.5f)
        val alphaFade = (1f - ((p - 0.65f) / 0.35f).coerceIn(0f, 1f))

        // Short celebratory screen edge glow
        val glowAlpha = ((1f - (p * 2.1f).coerceIn(0f, 1f)) * 0.32f)
        if (glowAlpha > 0.01f) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        palette.electricLime.copy(alpha = glowAlpha)
                    ),
                    radius = maxOf(w, h) * 0.72f
                ),
                size = size
            )
        }

        // Fireworks rings for grand match/tournament victory or Friends Battle round win
        if (showFireworks) {
            val bursts = listOf(
                Triple(0.24f, 0.22f, 0.05f),
                Triple(0.76f, 0.20f, 0.22f),
                Triple(0.50f, 0.16f, 0.42f)
            )
            bursts.forEachIndexed { bIdx, (bx, by, startAt) ->
                val localP = ((p - startAt) / 0.48f).coerceIn(0f, 1f)
                if (localP > 0f && localP < 1f) {
                    val center = Offset(w * bx, h * by)
                    val radius = localP * w * 0.26f
                    val ringAlpha = (1f - localP) * 0.85f
                    val burstColor = colors[(bIdx * 2) % colors.size]
                    for (ray in 0 until 12) {
                        val theta = (ray * 30.0) * PI / 180.0
                        val dotPos = Offset(
                            center.x + cos(theta).toFloat() * radius,
                            center.y + sin(theta).toFloat() * radius
                        )
                        drawCircle(
                            color = burstColor.copy(alpha = ringAlpha),
                            radius = (4.5f * (1f - localP * 0.5f)).dp.toPx(),
                            center = dotPos
                        )
                    }
                    drawCircle(
                        color = burstColor.copy(alpha = ringAlpha * 0.4f),
                        radius = radius * 0.65f,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }

        // Confetti & stars
        for (particle in particles) {
            val px = particle.originX * w + particle.vx * t
            val py = particle.originY * h + particle.vy * t + 0.5f * particle.gravity * t * t
            if (py > h + 40f || px < -40f || px > w + 40f) continue

            val s = particle.sizeDp.dp.toPx()
            val angle = particle.initialAngle + particle.spinSpeed * t
            val c = particle.color.copy(alpha = alphaFade)

            rotate(degrees = angle, pivot = Offset(px, py)) {
                when (particle.shape) {
                    ParticleShape.RECT -> {
                        drawRect(
                            color = c,
                            topLeft = Offset(px - s * 0.6f, py - s * 0.35f),
                            size = Size(s * 1.2f, s * 0.7f)
                        )
                    }
                    ParticleShape.CIRCLE -> {
                        drawCircle(color = c, radius = s * 0.45f, center = Offset(px, py))
                    }
                    ParticleShape.STAR -> {
                        drawMiniStar(Offset(px, py), s * 0.65f, c)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawMiniStar(center: Offset, radius: Float, color: Color) {
    val path = Path()
    val inner = radius * 0.45f
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radius else inner
        val angle = (i * 36.0 - 90.0) * PI / 180.0
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}
