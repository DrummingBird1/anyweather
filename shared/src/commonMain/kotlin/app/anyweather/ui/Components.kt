package app.anyweather.ui

import androidx.compose.runtime.staticCompositionLocalOf
import app.anyweather.domain.City
import app.anyweather.i18n.HebrewTexts
import app.anyweather.i18n.Texts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.anyweather.domain.SkyKind

val Muted = Color(0xFFD5DEEA)
val Accent = Color(0xFFFFD35C)

/** The current language's texts. */
val LocalTexts = staticCompositionLocalOf<Texts> { HebrewTexts }

/** The stored "my location" entry has one fixed name; it is shown in the current language. */
fun City.displayName(texts: Texts): String =
    if (region.isEmpty() && name == HebrewTexts.myLocation) texts.myLocation else name

/** A translucent dark panel. It only tints what is behind it; the content is never blurred. */
@Composable
fun GlassCard(modifier: Modifier = Modifier, title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier
            .fillMaxWidth()
            .background(Color(0x8C081224), shape)
            .border(1.dp, Color(0x24FFFFFF), shape)
            .padding(14.dp),
    ) {
        if (title != null) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = Muted,
                modifier = Modifier.padding(bottom = 8.dp).semantics { heading() },
            )
        }
        content()
    }
}

@Composable
fun ScreenHeader(title: String, onBack: (() -> Unit)?) {
    val texts = LocalTexts.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        if (onBack != null) TextButton(onClick = onBack) { Text(texts.back, color = Color.White) }
    }
}

/** Simple original icons, drawn on a 24x24 grid. */
@Composable
fun WeatherIcon(kind: SkyKind, isDay: Boolean, size: Dp = 28.dp, modifier: Modifier = Modifier) {
    val description = LocalTexts.current.sky(kind)
    Canvas(modifier.size(size).semantics { contentDescription = description }) {
        val unit = this.size.minDimension / 24f
        scale(unit, unit, pivot = Offset.Zero) {
            when (kind) {
                SkyKind.CLEAR -> if (isDay) sunShape(Offset(12f, 12f), 4.8f) else moonShape()
                SkyKind.PARTLY -> {
                    if (isDay) sunShape(Offset(15f, 9f), 3.6f) else moonShape()
                    cloudShape(2f)
                }
                SkyKind.CLOUDY -> cloudShape(0f)
                SkyKind.FOG, SkyKind.DUST -> {
                    val color = if (kind == SkyKind.DUST) Color(0xFFE5C08A) else Color(0xFFC8D4E4)
                    for (row in 0..3) {
                        val y = 6f + row * 4f
                        val inset = if (row % 2 == 0) 3f else 5f
                        drawLine(color, Offset(inset, y), Offset(24f - inset, y), 2f, StrokeCap.Round)
                    }
                }
                SkyKind.DRIZZLE, SkyKind.RAIN -> {
                    cloudShape(-3f)
                    val drops = if (kind == SkyKind.RAIN) listOf(8f, 13f, 18f) else listOf(10f, 16f)
                    drops.forEach { x ->
                        drawLine(Color(0xFF8CCBFF), Offset(x, 18f), Offset(x - 1.2f, 21.5f), 2f, StrokeCap.Round)
                    }
                }
                SkyKind.SNOW -> {
                    cloudShape(-3f)
                    listOf(8f, 13f, 18f).forEach { drawCircle(Color.White, 1.3f, Offset(it, 20f)) }
                }
                SkyKind.STORM -> {
                    cloudShape(-3f)
                    val bolt = Path().apply {
                        moveTo(13f, 14f)
                        lineTo(9f, 19f)
                        lineTo(12f, 19f)
                        lineTo(10.5f, 23f)
                        lineTo(16f, 17.5f)
                        lineTo(13f, 17.5f)
                        close()
                    }
                    drawPath(bolt, Accent)
                }
            }
        }
    }
}

private fun DrawScope.sunShape(center: Offset, radius: Float) {
    drawCircle(Accent, radius, center)
    val rays = listOf(1f to 0f, 0.7f to 0.7f, 0f to 1f, -0.7f to 0.7f, -1f to 0f, -0.7f to -0.7f, 0f to -1f, 0.7f to -0.7f)
    rays.forEach { (x, y) ->
        val from = radius + 2f
        val to = radius + 4f
        drawLine(
            Accent,
            Offset(center.x + x * from, center.y + y * from),
            Offset(center.x + x * to, center.y + y * to),
            1.7f,
            StrokeCap.Round,
        )
    }
}

private fun DrawScope.moonShape() {
    val full = Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset(12f, 11f), 8f)) }
    val bite = Path().apply { addOval(androidx.compose.ui.geometry.Rect(Offset(16f, 8f), 7f)) }
    drawPath(Path.combine(PathOperation.Difference, full, bite), Color(0xFFF1E6B0))
}

private fun DrawScope.cloudShape(shift: Float) {
    val color = Color(0xFFDCE6F3)
    drawCircle(color, 4f, Offset(7.5f, 14f + shift))
    drawCircle(color, 5.5f, Offset(12.5f, 11.5f + shift))
    drawCircle(color, 3.8f, Offset(17.5f, 14.2f + shift))
    drawRect(color, Offset(7.5f, 13f + shift), Size(10f, 5f))
}
