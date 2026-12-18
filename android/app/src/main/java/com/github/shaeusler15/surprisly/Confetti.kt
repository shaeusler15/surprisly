package com.github.shaeusler15.surprisly

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val xFraction: Float,
    val delayFraction: Float,
    val fallSpeed: Float,
    val swayPhase: Float,
    val swayAmount: Float,
    val size: Float,
    val rotationSpeed: Float,
    val color: Color,
)

/**
 * One-shot confetti rain for the finale card, drawn on a Canvas.
 * No pointer input, so tap zones and buttons below/above keep working.
 * Restarts whenever [restartKey] changes (e.g. re-entering the finale).
 */
@Composable
fun ConfettiOverlay(
    colors: List<Color>,
    restartKey: Any,
    modifier: Modifier = Modifier,
) {
    val particles = remember(restartKey) {
        val random = Random(restartKey.hashCode())
        List(110) {
            ConfettiParticle(
                xFraction = random.nextFloat(),
                delayFraction = random.nextFloat() * 0.35f,
                fallSpeed = 0.55f + random.nextFloat() * 0.6f,
                swayPhase = random.nextFloat() * 6.28f,
                swayAmount = 6f + random.nextFloat() * 18f,
                size = 7f + random.nextFloat() * 8f,
                rotationSpeed = (random.nextFloat() - 0.5f) * 540f,
                color = colors[random.nextInt(colors.size)],
            )
        }
    }

    var progress by remember(restartKey) { mutableFloatStateOf(0f) }
    LaunchedEffect(restartKey) {
        val durationNanos = 2_800_000_000L
        var startNanos = -1L
        while (progress < 1f) {
            withFrameNanos { frameNanos ->
                if (startNanos < 0L) startNanos = frameNanos
                progress = ((frameNanos - startNanos).toFloat() / durationNanos)
                    .coerceIn(0f, 1f)
            }
        }
    }

    if (progress >= 1f) return

    Canvas(modifier = modifier) {
        for (particle in particles) {
            val local = ((progress - particle.delayFraction) /
                (1f - particle.delayFraction)).coerceIn(0f, 1f)
            if (local <= 0f) continue
            val y = -30f + local * particle.fallSpeed * (size.height + 80f)
            val x = particle.xFraction * size.width +
                sin(particle.swayPhase + local * 9f) * particle.swayAmount
            val alpha = if (local > 0.8f) (1f - local) / 0.2f else 1f
            rotate(
                degrees = particle.rotationSpeed * local,
                pivot = Offset(x, y),
            ) {
                drawRect(
                    color = particle.color.copy(alpha = alpha.coerceIn(0f, 1f)),
                    topLeft = Offset(x - particle.size / 2, y - particle.size / 4),
                    size = Size(particle.size, particle.size / 2),
                )
            }
        }
    }
}
