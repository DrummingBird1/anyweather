package app.anyweather.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.anyweather.domain.OfficialWarning
import app.anyweather.domain.WarningLevel
import app.anyweather.domain.WarningsState
import app.anyweather.domain.clockOf
import app.anyweather.domain.dateOf
import app.anyweather.domain.dayLabel
import app.anyweather.domain.localIso

const val IMS_WARNINGS_URL = "https://www.ims.gov.il/he/IMSWarnings"

private const val SHORT_LIST = 2

private fun levelColor(level: WarningLevel) = when (level) {
    WarningLevel.RED -> Color(0xFFFF6B5E)
    WarningLevel.ORANGE -> Color(0xFFFF9F40)
    WarningLevel.UNKNOWN -> Color(0xFFE8EEF8)
    WarningLevel.YELLOW -> Color(0xFFFFDD55)
}

/** "14:05", or "מחר 14:05" style when it was not today. */
private fun timeText(epoch: Long, offset: Int, now: String): String {
    val local = localIso(epoch, offset)
    return if (dateOf(local) == dateOf(now)) clockOf(local) else "${dayLabel(dateOf(local), dateOf(now))} ${clockOf(local)}"
}

@Composable
private fun ImsLink(label: String) {
    val uri = LocalUriHandler.current
    TextButton(onClick = { uri.openUri(IMS_WARNINGS_URL) }) { Text(label, color = Accent) }
}

@Composable
fun WarningsSection(state: WarningsState, now: String, utcOffsetSeconds: Int) {
    when (state) {
        WarningsState.Loading -> Text(
            "בודקים אזהרות של השמ״ט…",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White,
        )
        WarningsState.Unavailable -> Column {
            Notice("לא הצלחנו לבדוק אזהרות רשמיות. ייתכן שיש אזהרות בתוקף. כדאי להתעדכן באתר השמ״ט.")
            ImsLink("לאזהרות באתר השמ״ט")
        }
        is WarningsState.Shown -> {
            val checked = timeText(state.checkedAt, utcOffsetSeconds, now)
            if (state.warnings.isEmpty()) {
                Column {
                    Text(
                        "השמ״ט לא פרסם אזהרות · נבדק ב־$checked",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                    )
                    ImsLink("לאתר השמ״ט")
                }
            } else {
                WarningsList(state, checked, now, utcOffsetSeconds)
            }
        }
    }
}

@Composable
private fun WarningsList(state: WarningsState.Shown, checked: String, now: String, offset: Int) {
    var expanded by remember { mutableStateOf(false) }
    // Red warnings are never folded away.
    val short = maxOf(SHORT_LIST, state.warnings.count { it.level == WarningLevel.RED })
    val visible = if (expanded) state.warnings else state.warnings.take(short)

    GlassCard(title = "אזהרות השמ״ט בארץ (${state.warnings.size})") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (state.outdated) Notice("לא הצלחנו לעדכן. מוצגות אזהרות שנבדקו ב־$checked.")
            visible.forEach { WarningItem(it, now, offset) }
            if (state.warnings.size > short) {
                TextButton(onClick = { expanded = !expanded }) {
                    Text(if (expanded) "להציג פחות" else "להצגת כל האזהרות (${state.warnings.size})", color = Accent)
                }
            }
            Text(
                "האזהרות מכל הארץ, והאזור מצוין בנוסח. מקור: השירות המטאורולוגי הישראלי" +
                    (if (state.outdated) "." else " · נבדק ב־$checked.") +
                    " השמ״ט לא אחראי לאופן ההצגה באפליקציה.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
            )
            ImsLink("לאזהרות באתר השמ״ט")
        }
    }
}

@Composable
private fun WarningItem(warning: OfficialWarning, now: String, offset: Int) {
    val color = levelColor(warning.level)
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier.fillMaxWidth()
            .background(Color(0x1FFFFFFF), shape)
            .border(2.dp, color, shape)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        // The level is written out, so colour is never the only signal.
        val published = warning.publishedAt?.let { " · פורסם ${timeText(it, offset, now)}" }.orEmpty()
        Text(
            warning.level.label + published,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            modifier = Modifier.semantics { heading() },
        )
        if (warning.title.isNotEmpty()) Text(warning.title, fontWeight = FontWeight.Bold, color = Color.White)
        Text(warning.text, color = Color.White)
    }
}
