package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.model.AnimationIntensity
import com.example.ui.theme.RoyaleThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class AmbientOrb(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val phaseOffset: Float,
    val speed: Float,
    val isLime: Boolean
)

@Composable
fun RoyaleBackground(
    animationIntensity: AnimationIntensity,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = RoyaleThemeTokens.palette
    val orbs = remember {
        listOf(
            AmbientOrb(0.15f, 0.18f, 4.5f, 0.0f, 1.0f, true),
            AmbientOrb(0.82f, 0.12f, 3.2f, 1.2f, 0.8f, false),
            AmbientOrb(0.68f, 0.44f, 5.0f, 2.3f, 0.7f, true),
            AmbientOrb(0.24f, 0.62f, 3.6f, 3.4f, 1.1f, false),
            AmbientOrb(0.86f, 0.75f, 4.2f, 4.1f, 0.9f, true),
            AmbientOrb(0.45f, 0.86f, 3.0f, 5.0f, 1.2f, false),
            AmbientOrb(0.10f, 0.88f, 2.8f, 2.7f, 0.85f, true),
            AmbientOrb(0.55f, 0.22f, 2.5f, 0.8f, 1.05f, false)
        )
    }

    val transition = rememberInfiniteTransition(label = "royale_bg")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_drift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.bgPrimary,
                        palette.bgSecondary,
                        palette.bgPrimary
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val motionFactor = when (animationIntensity) {
                AnimationIntensity.LOW -> 0.25f
                AnimationIntensity.NORMAL -> 1.0f
                AnimationIntensity.HIGH -> 1.35f
            }

            // Subtle ambient top-right & bottom-left emerald aura glow
            val auraShiftX = sin(drift) * w * 0.04f * motionFactor
            val auraShiftY = cos(drift * 0.7f) * h * 0.03f * motionFactor

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.neonGreen.copy(alpha = if (palette.isDark) 0.14f else 0.10f),
                        palette.bgPrimary.copy(alpha = 0f)
                    ),
                    center = Offset(w * 0.8f + auraShiftX, h * 0.16f + auraShiftY),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.8f + auraShiftX, h * 0.16f + auraShiftY)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.electricLime.copy(alpha = if (palette.isDark) 0.09f else 0.07f),
                        palette.bgPrimary.copy(alpha = 0f)
                    ),
                    center = Offset(w * 0.18f - auraShiftX, h * 0.82f - auraShiftY),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(w * 0.18f - auraShiftX, h * 0.82f - auraShiftY)
            )

            // Sparse floating bokeh particles
            val visibleCount = when (animationIntensity) {
                AnimationIntensity.LOW -> 3
                AnimationIntensity.NORMAL -> 6
                AnimationIntensity.HIGH -> orbs.size
            }
            for (i in 0 until visibleCount) {
                val orb = orbs[i]
                val angle = drift * orb.speed + orb.phaseOffset
                val px = (orb.xFraction * w) + sin(angle) * 18.dp.toPx() * motionFactor
                val py = (orb.yFraction * h) + cos(angle * 0.85f) * 22.dp.toPx() * motionFactor
                val color = if (orb.isLime) palette.electricLime else palette.softMint
                val alpha = (0.12f + 0.08f * sin(angle * 2f)) * (if (palette.isDark) 1f else 0.7f)
                drawCircle(
                    color = color.copy(alpha = alpha.coerceIn(0.04f, 0.24f)),
                    radius = orb.radiusDp.dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }
        content()
    }
}
