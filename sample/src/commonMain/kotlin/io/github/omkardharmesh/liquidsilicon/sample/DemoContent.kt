package io.github.omkardharmesh.liquidsilicon.sample

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.runtime.State
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.omkardharmesh.liquidsilicon.GlassText
import io.github.omkardharmesh.liquidsilicon.glassContentColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal data class Artwork(
    val seed: Int,
    val title: String,
    val tag: String,
    val caption: String,
    val colors: List<Color>
)

internal val Artworks = listOf(
    Artwork(0, "Aurora", "Landscape", "Northern lights over still water", listOf(Color(0xFF1B1464), Color(0xFF30D158))),
    Artwork(1, "Lagoon", "Seascape", "Shallow water, bright sand", listOf(Color(0xFF64D2FF), Color(0xFF0A84FF))),
    Artwork(2, "Dunes", "Desert", "Wind-carved ridges at noon", listOf(Color(0xFFFFB340), Color(0xFFFF6B3D))),
    Artwork(3, "Coral", "Abstract", "Warm gradients, soft edges", listOf(Color(0xFFFF375F), Color(0xFFFF9F0A))),
    Artwork(4, "Nebula", "Space", "Dust clouds in violet light", listOf(Color(0xFF5E5CE6), Color(0xFFBF5AF2))),
    Artwork(5, "Glacier", "Landscape", "Pale ice under a white sky", listOf(Color(0xFFE5F4FF), Color(0xFF64D2FF))),
    Artwork(6, "Meadow", "Landscape", "Rolling hills in spring", listOf(Color(0xFFC8F560), Color(0xFF30A14E))),
    Artwork(7, "Ember", "Abstract", "Deep reds fading to black", listOf(Color(0xFF3A0A1A), Color(0xFFFF453A))),
    Artwork(8, "Tide", "Seascape", "Night water, slow waves", listOf(Color(0xFF0A84FF), Color(0xFF1C1C3A))),
    Artwork(9, "Dusk", "Sky", "The last light of the day", listOf(Color(0xFFFF9F0A), Color(0xFF5E2A84)))
)

internal val Accent = Color(0xFF0A84FF)
internal val TabBarClearance = 96.dp

/** Abstract landscape: sky gradient, a soft sun and three layers of rolling hills. [phase] drifts the layers. */
@Composable
internal fun ArtworkCanvas(art: Artwork, modifier: Modifier, phase: () -> Float = { 0f }) {
    val hills = remember { Path() }
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val p = phase()
        drawRect(Brush.verticalGradient(art.colors))
        val sun = Offset(w * (0.25f + 0.5f * ((art.seed * 37) % 10) / 10f) + w * 0.06f * p, h * 0.3f)
        val sunRadius = size.minDimension * 0.6f
        drawCircle(
            Brush.radialGradient(listOf(Color.White.copy(alpha = 0.5f), Color.Transparent), sun, sunRadius),
            sunRadius,
            sun
        )
        for (layer in 0..2) {
            val baseY = h * (0.56f + 0.13f * layer)
            val amp = h * (0.06f - 0.012f * layer)
            val freq = 1.2f + layer * 0.8f + (art.seed % 3) * 0.4f
            val shift = art.seed * 1.7f + layer * 2.3f + p * (layer + 1) * 0.6f
            hills.reset()
            hills.moveTo(0f, h)
            val steps = 48
            for (i in 0..steps) {
                val x = w * i / steps
                hills.lineTo(x, baseY + amp * sin(x / w * freq * 2f * PI.toFloat() + shift))
            }
            hills.lineTo(w, h)
            hills.close()
            drawPath(hills, Color.Black.copy(alpha = 0.16f + 0.1f * layer))
        }
    }
}

@Composable
internal fun rememberScenePhase(durationMillis: Int = 5000): State<Float> {
    val transition = rememberInfiniteTransition(label = "scene")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis, easing = LinearEasing), RepeatMode.Reverse),
        label = "phase"
    )
}

@Composable
internal fun LiveScene(modifier: Modifier, colors: List<Color>) {
    val transition = rememberInfiniteTransition(label = "live")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing)),
        label = "phase"
    )
    BoxWithConstraints(modifier) {
        Canvas(
            Modifier
                .requiredSize(maxWidth / LiveSceneScale, maxHeight / LiveSceneScale)
                .graphicsLayer {
                    scaleX = LiveSceneScale
                    scaleY = LiveSceneScale
                    transformOrigin = TransformOrigin(0f, 0f)
                    compositingStrategy = CompositingStrategy.Offscreen
                }
        ) {
            val p = phase.value
            drawRect(colors[0])
            colors.drop(1).forEachIndexed { i, c ->
                val a = p + i * 2.1f
                val center = Offset(size.width * (0.5f + 0.38f * cos(a)), size.height * (0.42f + 0.3f * sin(a * 1.3f)))
                val r = size.maxDimension * 0.42f
                drawCircle(Brush.radialGradient(listOf(c, c.copy(alpha = 0f)), center, r), r, center)
            }
        }
    }
}

private const val LiveSceneScale = 4f

@Composable
internal fun rememberFps(): State<Int> {
    val fps = remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        var frames = 0
        var start = 0L
        while (true) {
            withFrameNanos { now ->
                if (start == 0L) start = now
                frames++
                val elapsed = now - start
                if (elapsed >= 500_000_000L) {
                    fps.intValue = (frames * 1_000_000_000.0 / elapsed).roundToInt()
                    frames = 0
                    start = now
                }
            }
        }
    }
    return fps
}

@Composable
internal fun FpsBadge(modifier: Modifier = Modifier) {
    val fps by rememberFps()
    val color = glassContentColor()
    Row(
        modifier
            .background(color.copy(alpha = 0.12f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .padding(end = 6.dp)
                .background(if (fps >= 55) Color(0xFF30D158) else Color(0xFFFF9F0A), CircleShape)
                .padding(3.dp)
        )
        GlassText("$fps fps", style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold))
    }
}

internal fun compactCount(value: Int): String = when {
    value >= 1_000_000 -> "${value / 100_000 / 10f}M"
    value >= 1_000 -> "${value / 1_000}K"
    else -> value.toString()
}
