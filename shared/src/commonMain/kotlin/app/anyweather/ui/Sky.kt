package app.anyweather.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import app.anyweather.domain.SkyKind
import app.anyweather.domain.SkyPhase
import kotlin.math.sin

// Kept mid-to-dark on purpose, so white text stays readable at every hour.
private fun gradient(kind: SkyKind, phase: SkyPhase): List<Color> {
    val night = phase == SkyPhase.NIGHT
    return when (kind) {
        SkyKind.RAIN, SkyKind.DRIZZLE, SkyKind.STORM ->
            if (night) listOf(Color(0xFF0E1522), Color(0xFF273348)) else listOf(Color(0xFF26344F), Color(0xFF536B87))
        SkyKind.CLOUDY, SkyKind.FOG, SkyKind.SNOW ->
            if (night) listOf(Color(0xFF111827), Color(0xFF303C50)) else listOf(Color(0xFF3E5470), Color(0xFF65798F))
        SkyKind.DUST ->
            if (night) listOf(Color(0xFF2A2017), Color(0xFF53402A)) else listOf(Color(0xFF6B5334), Color(0xFF9A7B4F))
        SkyKind.CLEAR, SkyKind.PARTLY -> when (phase) {
            SkyPhase.NIGHT -> listOf(Color(0xFF070B1D), Color(0xFF1D2A52))
            SkyPhase.DAWN -> listOf(Color(0xFF2C3566), Color(0xFFA4606B))
            SkyPhase.DAY -> listOf(Color(0xFF0F5A9C), Color(0xFF3F86BD))
            SkyPhase.DUSK -> listOf(Color(0xFF2B2A5E), Color(0xFFA9553F))
        }
    }
}

/** A stable pseudo-random number in 0 until 1, so particles do not jump between frames. */
internal fun noise(index: Int, salt: Int): Float {
    // An integer hash: a plain linear formula would line the particles up in diagonals.
    var h = index * 374_761_393 + salt * 668_265_263
    h = (h xor (h ushr 13)) * 1_274_126_177
    h = h xor (h ushr 16)
    return (h ushr 8) / 16_777_216f
}

/** The animated background. Everything is drawn in code; there are no image or video assets. */
@Composable
fun LivingSky(kind: SkyKind, phase: SkyPhase, animate: Boolean, modifier: Modifier = Modifier) {
    val seconds by produceState(initialValue = 0f, animate) {
        if (!animate) return@produceState
        var start = 0L
        while (true) {
            withFrameNanos { now ->
                if (start == 0L) start = now
                value = (now - start) / 1_000_000_000f
            }
        }
    }
    Canvas(modifier) {
        drawRect(Brush.verticalGradient(gradient(kind, phase)))
        val clear = kind == SkyKind.CLEAR || kind == SkyKind.PARTLY
        if (clear && phase == SkyPhase.NIGHT) stars(seconds)
        if (clear && phase != SkyPhase.NIGHT) sun(seconds, phase)
        when (kind) {
            SkyKind.PARTLY -> clouds(seconds, 3, 0.16f)
            SkyKind.CLOUDY -> clouds(seconds, 6, 0.18f)
            SkyKind.FOG -> clouds(seconds, 9, 0.14f)
            SkyKind.DRIZZLE -> {
                clouds(seconds, 4, 0.12f)
                rain(seconds, 50)
            }
            SkyKind.RAIN -> {
                clouds(seconds, 5, 0.13f)
                rain(seconds, 110)
            }
            SkyKind.STORM -> {
                clouds(seconds, 6, 0.12f)
                rain(seconds, 140)
                // One soft flash every seven seconds: slow and faint, to stay safe for light sensitivity.
                val beat = seconds % 7f
                if (animate && beat < 0.35f) drawRect(Color.White.copy(alpha = 0.10f * (1f - beat / 0.35f)))
            }
            SkyKind.SNOW -> {
                clouds(seconds, 4, 0.12f)
                specks(seconds, 90, Color.White.copy(alpha = 0.7f), fall = 0.06f, drift = 12f)
            }
            SkyKind.DUST -> specks(seconds, 140, Color(0x66F2D9A8), fall = 0.004f, drift = 60f)
            SkyKind.CLEAR -> Unit
        }
    }
}

private fun DrawScope.sun(seconds: Float, phase: SkyPhase) {
    val high = phase == SkyPhase.DAY
    val center = Offset(size.width * 0.18f, size.height * if (high) 0.11f else 0.30f)
    val color = if (high) Color(0xFFFFE08A) else Color(0xFFFFB36B)
    val pulse = 1f + 0.04f * sin(seconds * 0.8f)
    drawCircle(color.copy(alpha = 0.10f), radius = 90.dp.toPx() * pulse, center = center)
    drawCircle(color.copy(alpha = 0.18f), radius = 55.dp.toPx() * pulse, center = center)
    drawCircle(color.copy(alpha = 0.85f), radius = 28.dp.toPx(), center = center)
}

private fun DrawScope.stars(seconds: Float) {
    repeat(80) { i ->
        val twinkle = 0.45f + 0.35f * sin(seconds * (0.5f + noise(i, 3)) + i)
        drawCircle(
            Color.White.copy(alpha = twinkle),
            radius = (0.6f + noise(i, 4)).dp.toPx(),
            center = Offset(noise(i, 1) * size.width, noise(i, 2) * size.height * 0.6f),
        )
    }
}

private fun DrawScope.clouds(seconds: Float, count: Int, alpha: Float) {
    repeat(count) { i ->
        val radius = (34 + 28 * noise(i, 5)).dp.toPx()
        val span = size.width + radius * 6
        val x = (noise(i, 6) * span + seconds * (3f + 5f * noise(i, 7)).dp.toPx()) % span - radius * 3
        val y = size.height * (0.04f + 0.45f * noise(i, 8))
        // One path, so the overlapping parts share a single translucent fill and read as one cloud.
        val cloud = Path().apply {
            addOval(Rect(Offset(x, y), radius))
            addOval(Rect(Offset(x - radius, y + radius * 0.3f), radius * 0.7f))
            addOval(Rect(Offset(x + radius, y + radius * 0.25f), radius * 0.75f))
            addRect(Rect(x - radius, y + radius * 0.3f, x + radius, y + radius))
        }
        drawPath(cloud, Color.White.copy(alpha = alpha * 0.75f))
    }
}

private fun DrawScope.rain(seconds: Float, count: Int) {
    repeat(count) { i ->
        val speed = 0.55f + 0.35f * noise(i, 9)
        val progress = (noise(i, 10) + seconds * speed) % 1f
        val x = noise(i, 11) * size.width
        val y = progress * size.height
        drawLine(
            Color(0xFFCFE6FF).copy(alpha = 0.32f),
            Offset(x, y),
            Offset(x - 4.dp.toPx(), y + 13.dp.toPx()),
            strokeWidth = 1.3.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.specks(seconds: Float, count: Int, color: Color, fall: Float, drift: Float) {
    repeat(count) { i ->
        val y = ((noise(i, 12) + seconds * fall * (0.6f + noise(i, 13))) % 1f) * size.height
        val x = (noise(i, 14) * size.width + sin(seconds * 0.3f + i) * drift.dp.toPx()).mod(size.width)
        drawCircle(color, radius = (1f + 1.6f * noise(i, 15)).dp.toPx(), center = Offset(x, y))
    }
}
