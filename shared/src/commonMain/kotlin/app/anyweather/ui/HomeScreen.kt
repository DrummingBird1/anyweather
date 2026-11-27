package app.anyweather.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.anyweather.data.Report
import app.anyweather.domain.City
import app.anyweather.domain.Day
import app.anyweather.domain.SkyKind
import app.anyweather.domain.Weather
import app.anyweather.domain.clockOf
import app.anyweather.domain.confidence
import app.anyweather.domain.dailyAdvice
import app.anyweather.domain.dateOf
import app.anyweather.domain.dayLabel
import app.anyweather.domain.degrees
import app.anyweather.domain.hoursFrom
import app.anyweather.domain.skyKind
import kotlin.math.roundToInt

class HomeActions(
    val cities: () -> Unit,
    val refresh: () -> Unit,
    val compare: () -> Unit,
    val about: () -> Unit,
    val day: (Day) -> Unit,
)

/** What the sky shows right now. The feed has no live conditions beyond the current hour of the model. */
data class Now(val temp: Double, val feels: Double, val humidity: Int, val kind: SkyKind, val isDay: Boolean, val wind: Double)

private const val DUST_SKY = 200.0

/** Uses "current" while the download is recent, and the matching forecast hour for an older saved one. */
fun nowConditions(report: Report, now: String, ageSeconds: Long): Now {
    val weather: Weather = report.weather
    val hour = weather.hoursFrom(now, 1).firstOrNull()
    val current = weather.current
    val dusty = (report.air?.dustByHour?.get(hour?.time) ?: 0.0) >= DUST_SKY
    return if (ageSeconds < 3600 || hour == null) {
        Now(current.temp, current.feels, current.humidity, if (dusty) SkyKind.DUST else skyKind(current.code), current.isDay, current.wind)
    } else {
        Now(hour.temp, hour.feels, hour.humidity, if (dusty) SkyKind.DUST else skyKind(hour.code), hour.isDay, hour.wind)
    }
}

private fun ageText(seconds: Long): String = when {
    seconds < 120 -> "עודכן עכשיו"
    seconds < 3600 -> "עודכן לפני ${seconds / 60} דקות"
    seconds < 7200 -> "עודכן לפני שעה"
    seconds < 86_400 -> "עודכן לפני ${seconds / 3600} שעות"
    else -> "התחזית השמורה ישנה מיממה"
}

@Composable
fun HomeScreen(
    city: City,
    report: Report,
    now: String,
    ageSeconds: Long,
    loading: Boolean,
    actions: HomeActions,
    /** Null outside the IMS area, or when no warnings service is set up. */
    warnings: (@Composable () -> Unit)?,
    warningsConfigured: Boolean,
) {
    val weather = report.weather
    val today = dateOf(now)
    val conditions = nowConditions(report, now, ageSeconds)
    val todayForecast = weather.days.firstOrNull { it.date == today }
    val advice = dailyAdvice(weather, report.air, now)
    val sure = report.models?.let { confidence(it, now) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).clickable(role = Role.Button, onClickLabel = "החלפת עיר", onClick = actions.cities)) {
                Text(city.name, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                Text(
                    if (loading) "מעדכן…" else ageText(ageSeconds),
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted,
                )
            }
            TextButton(onClick = actions.cities) { Text("ערים", color = Color.White) }
            TextButton(onClick = actions.refresh, enabled = !loading) { Text("רענון", color = Color.White) }
        }

        if (report.offline) {
            Notice("אין חיבור למקור התחזית. מוצגת התחזית השמורה האחרונה.")
        }
        // Official warnings come before the app's own advice.
        warnings?.invoke()
        advice?.cautions?.forEach { Notice(it) }

        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            WeatherIcon(conditions.kind, conditions.isDay, 56.dp)
            // At display size the bidi isolate marks used elsewhere push the degree sign off the line,
            // so this one number gets a left-to-right layout instead.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    "${conditions.temp.roundToInt()}°",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 88.sp, lineHeight = 104.sp),
                    color = Color.White,
                )
            }
            Text(conditions.kind.label, style = MaterialTheme.typography.titleLarge, color = Color.White)
            val range = todayForecast?.let { " · בין ${degrees(it.min)} ל־${degrees(it.max)}" }.orEmpty()
            Text("מרגיש כמו ${degrees(conditions.feels)}$range", color = Color.White, textAlign = TextAlign.Center)
        }

        if (advice != null) {
            GlassCard(title = "היום שלך") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    advice.tips.forEach { tip ->
                        Column(
                            Modifier.fillMaxWidth()
                                .background(Color(0x1FFFFFFF), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .semantics(mergeDescendants = true) {},
                        ) {
                            Text(tip.kind.title, style = MaterialTheme.typography.labelMedium, color = Accent)
                            Text(tip.text, color = Color.White)
                        }
                    }
                }
            }
        }

        GlassCard(title = "48 השעות הקרובות") {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                weather.hoursFrom(now, 48).forEachIndexed { index, hour ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.semantics(mergeDescendants = true) {}) {
                        val label = when {
                            index == 0 -> "עכשיו"
                            clockOf(hour.time) == "00:00" -> dayLabel(dateOf(hour.time), today)
                            else -> clockOf(hour.time)
                        }
                        Text(label, style = MaterialTheme.typography.labelMedium, color = Muted)
                        WeatherIcon(skyKind(hour.code), hour.isDay, 28.dp, Modifier.padding(vertical = 4.dp))
                        Text(degrees(hour.temp), fontWeight = FontWeight.Bold, color = Color.White)
                        val chance = hour.precipProbability ?: 0
                        Text(if (chance >= 20) "$chance%" else " ", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9FD2FF))
                    }
                }
            }
        }

        GlassCard(title = if (sure != null) "ודאות: ${sure.level.label}" else "השוואת תחזיות") {
            if (sure != null) {
                Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) { i ->
                        Box(Modifier.weight(1f).height(6.dp).background(if (i < sure.level.bars) Accent else Color(0x40FFFFFF), RoundedCornerShape(3.dp)))
                    }
                }
                Text(sure.rain, color = Color.White)
                Text(sure.temperature, color = Color.White)
                Text("מדד של הסכמה בין מודלים, לא הבטחה לדיוק.", style = MaterialTheme.typography.bodySmall, color = Muted)
                TextButton(onClick = actions.compare) { Text("להשוואה המלאה", color = Accent) }
            } else {
                Text("נתוני ההשוואה בין המודלים לא זמינים כרגע.", color = Color.White)
            }
        }

        val coming = weather.days.filter { it.date >= today }.take(10)
        GlassCard(title = "${coming.size} הימים הקרובים") {
            val low = coming.minOfOrNull { it.min } ?: 0.0
            val high = coming.maxOfOrNull { it.max } ?: 1.0
            coming.forEach { day -> DayRow(day, today, low, high) { actions.day(day) } }
        }

        report.air?.let { air ->
            GlassCard(title = "אוויר וקרינה") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    air.europeanAqi?.let { Metric("מדד איכות אוויר (אירופי)", "$it · ${aqiWord(it)}") }
                    air.pm25?.let { Metric("PM2.5", "${it.roundToInt()} מק״ג/מ״ק") }
                    air.pm10?.let { Metric("PM10", "${it.roundToInt()} מק״ג/מ״ק") }
                    air.dust?.let { Metric("אבק", "${it.roundToInt()} מק״ג/מ״ק") }
                    todayForecast?.uvMax?.let { Metric("UV מרבי היום", "${it.roundToInt()}") }
                    Metric("לחות", "${conditions.humidity}%")
                    Metric("רוח", "${conditions.wind.roundToInt()} קמ״ש")
                }
                Text("נתוני מודל (CAMS), לא תחנות מדידה.", style = MaterialTheme.typography.bodySmall, color = Muted, modifier = Modifier.padding(top = 8.dp))
            }
        }

        report.shabbat?.let { shabbat ->
            val candles = shabbat.candles?.takeIf { dateOf(it) >= today }
            val havdalah = shabbat.havdalah?.takeIf { dateOf(it) >= today }
            if (candles != null || havdalah != null) {
                GlassCard(title = listOfNotNull("שבת וחג", shabbat.parasha).joinToString(" · ")) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        candles?.let { Metric("הדלקת נרות · ${dayLabel(dateOf(it), today)}", clockOf(it)) }
                        havdalah?.let { Metric("יציאה · ${dayLabel(dateOf(it), today)}", clockOf(it)) }
                    }
                    Text("זמנים מחושבים (Hebcal). לפי מנהג המקום כדאי לוודא בלוח מקומי.", style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }
        }

        if (warnings == null) {
            Text(
                if (warningsConfigured) {
                    "אזהרות רשמיות מוצגות לישראל בלבד. במקומות אחרים כדאי להתעדכן בשירות המטאורולוגי המקומי."
                } else {
                    "האפליקציה עדיין לא מציגה אזהרות רשמיות. לאזהרות יש להתעדכן בשירות המטאורולוגי."
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
            )
        }
        TextButton(onClick = actions.about) { Text("מקורות, קרדיטים והגדרות", color = Color.White) }
    }
}

private fun aqiWord(value: Int) = when {
    value <= 20 -> "טוב"
    value <= 40 -> "סביר"
    value <= 60 -> "בינוני"
    value <= 80 -> "ירוד"
    value <= 100 -> "גרוע"
    else -> "גרוע מאוד"
}

@Composable
fun Notice(text: String) {
    Text(
        text,
        color = Color(0xFF241B00),
        fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth().background(Color(0xFFFFCF33), RoundedCornerShape(14.dp)).padding(12.dp),
    )
}

@Composable
fun Metric(label: String, value: String) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Muted)
        Text(value, style = MaterialTheme.typography.titleMedium, color = Color.White)
    }
}

@Composable
private fun DayRow(day: Day, today: String, low: Double, high: Double, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = "פירוט", onClick = onClick).padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(dayLabel(day.date, today), Modifier.width(62.dp), color = Color.White)
        WeatherIcon(skyKind(day.code), true, 26.dp)
        Text(degrees(day.min), Modifier.width(46.dp), color = Muted, textAlign = TextAlign.Center)
        // The bar places the day's range inside the range of all listed days.
        val span = (high - low).coerceAtLeast(1.0)
        val before = ((day.min - low) / span).toFloat().coerceIn(0f, 1f)
        val length = ((day.max - day.min) / span).toFloat().coerceIn(0.05f, 1f)
        val after = (1f - before - length).coerceAtLeast(0f)
        Row(Modifier.weight(1f).height(6.dp).background(Color(0x30FFFFFF), RoundedCornerShape(3.dp))) {
            if (before > 0f) Box(Modifier.weight(before))
            Box(Modifier.weight(length).height(6.dp).background(Accent, RoundedCornerShape(3.dp)))
            if (after > 0f) Box(Modifier.weight(after))
        }
        Text(degrees(day.max), Modifier.width(46.dp), color = Color.White, textAlign = TextAlign.Center)
    }
}
