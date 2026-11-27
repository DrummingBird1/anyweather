package app.anyweather.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import app.anyweather.GeocodingClient
import app.anyweather.Place
import app.anyweather.data.Report
import app.anyweather.domain.City
import app.anyweather.domain.Day
import app.anyweather.domain.ModelForecast
import app.anyweather.domain.ModelSeries
import app.anyweather.domain.clockOf
import app.anyweather.domain.dateOf
import app.anyweather.domain.dayLabel
import app.anyweather.domain.degrees
import app.anyweather.domain.skyKind
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun CitiesScreen(
    saved: List<City>,
    geocoding: GeocodingClient,
    locating: Boolean,
    locationMessage: String?,
    onUseLocation: () -> Unit,
    onPick: (City) -> Unit,
    onRemove: (City) -> Unit,
    onBack: (() -> Unit)?,
) {
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var places by remember { mutableStateOf(emptyList<Place>()) }
    var status by remember { mutableStateOf("") }
    var running by remember { mutableStateOf<Job?>(null) }

    fun search() {
        val text = query.trim()
        if (text.length < 2) {
            status = "יש להקליד לפחות שתי אותיות"
            return
        }
        running?.cancel()
        running = scope.launch {
            status = "מחפש…"
            places = emptyList()
            try {
                places = geocoding.search(text)
                status = if (places.isEmpty()) "לא נמצאו תוצאות" else ""
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                status = "החיפוש נכשל. כדאי לבדוק את החיבור לרשת."
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeader(if (onBack == null) "איפה נבדוק את מזג האוויר?" else "ערים", onBack)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("חיפוש יישוב") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { search() }),
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = ::search) { Text("חיפוש") }
        if (status.isNotEmpty()) Text(status, color = Color.White)
        places.forEach { place ->
            val region = listOfNotNull(place.admin1, place.country).joinToString(", ")
            GlassCard(Modifier.clickable(role = Role.Button) { onPick(City(place.name, region, place.latitude, place.longitude)) }) {
                Text(place.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(region, color = Muted)
            }
        }

        if (saved.isNotEmpty()) {
            GlassCard(title = "ערים שמורות") {
                saved.forEach { city ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).clickable(role = Role.Button) { onPick(city) }.padding(vertical = 8.dp)) {
                            Text(city.name, color = Color.White)
                            if (city.region.isNotEmpty()) Text(city.region, style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                        TextButton(onClick = { onRemove(city) }) { Text("הסרה", color = Accent) }
                    }
                }
            }
        }

        GlassCard(title = "לפי מיקום") {
            Text("נדרש מיקום מקורב בלבד. הקואורדינטות מעוגלות לכקילומטר לפני שהן נשלחות לספקי התחזית.", color = Color.White)
            TextButton(onClick = onUseLocation, enabled = !locating) {
                Text(if (locating) "מאתר…" else "להשתמש במיקום שלי", color = Accent)
            }
            if (locationMessage != null) Text(locationMessage, color = Color.White)
        }
        Text("חיפוש: Open-Meteo. נתוני מיקום: GeoNames", style = MaterialTheme.typography.bodySmall, color = Muted)
    }
}

// Each model differs by dash pattern as well as color, so color is never the only cue.
private data class LineStyle(val color: Color, val dash: List<Float>, val name: String)

private val LINE_STYLES = listOf(
    LineStyle(Color(0xFFFFD35C), emptyList(), "קו רציף"),
    LineStyle(Color(0xFF7CC4FF), listOf(14f, 8f), "מקווקו"),
    LineStyle(Color(0xFF7EF0B2), listOf(3f, 7f), "מנוקד"),
    LineStyle(Color(0xFFFF9FC0), listOf(20f, 6f, 3f, 6f), "קו ונקודה"),
)

@Composable
fun CompareScreen(models: ModelForecast, now: String, onBack: () -> Unit) {
    val hourStart = now.take(13) + ":00"
    val first = models.times.indexOfFirst { it >= hourStart }.coerceAtLeast(0)
    val window = first until minOf(first + 48, models.times.size)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeader("השוואת תחזיות", onBack)
        GlassCard(title = "טמפרטורה ב־48 השעות הקרובות") {
            TemperatureChart(models, window)
            models.models.forEachIndexed { i, model ->
                val style = LINE_STYLES[i % LINE_STYLES.size]
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Canvas(Modifier.width(44.dp).height(16.dp)) { line(style, Offset(0f, size.height / 2), Offset(size.width, size.height / 2)) }
                    Text("${model.name} (${style.name})", color = Color.White)
                }
            }
        }
        GlassCard(title = "24 השעות הקרובות לפי מודל") {
            models.models.forEach { model -> ModelSummary(model, window.take(24)) }
        }
        Text("הנתונים מגיעים דרך Open-Meteo. הסכמה בין מודלים אינה מבטיחה דיוק.", style = MaterialTheme.typography.bodySmall, color = Color.White)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.line(style: LineStyle, from: Offset, to: Offset) {
    drawLine(style.color, from, to, strokeWidth = 2.5.dp.toPx(), pathEffect = effect(style))
}

private fun effect(style: LineStyle) =
    if (style.dash.isEmpty()) null else PathEffect.dashPathEffect(style.dash.toFloatArray())

@Composable
private fun TemperatureChart(models: ModelForecast, window: IntRange) {
    val all = models.models.flatMap { model -> window.mapNotNull { model.temps.getOrNull(it) } }
    if (all.isEmpty() || window.count() < 2) {
        Text("אין מספיק נתונים לגרף.", color = Color.White)
        return
    }
    val low = all.min()
    val high = all.max()
    val range = (high - low).coerceAtLeast(1.0)
    Text("מרבי ${degrees(high)}", style = MaterialTheme.typography.labelMedium, color = Muted)
    // Time runs from right to left, matching the hourly strip.
    Canvas(
        Modifier.fillMaxWidth().height(180.dp).padding(vertical = 6.dp)
            .semantics { contentDescription = "גרף טמפרטורה לפי מודל, בין ${low.roundToInt()} ל־${high.roundToInt()} מעלות" },
    ) {
        val step = size.width / (window.count() - 1)
        repeat(4) { i ->
            val y = size.height * i / 3f
            drawLine(Color(0x33FFFFFF), Offset(0f, y), Offset(size.width, y))
        }
        models.models.forEachIndexed { m, model ->
            val style = LINE_STYLES[m % LINE_STYLES.size]
            val path = Path()
            var open = false
            window.forEachIndexed { i, index ->
                val value = model.temps.getOrNull(index)
                if (value == null) {
                    open = false
                } else {
                    val x = size.width - i * step
                    val y = (size.height * (1 - (value - low) / range)).toFloat()
                    if (open) path.lineTo(x, y) else path.moveTo(x, y)
                    open = true
                }
            }
            drawPath(path, style.color, style = Stroke(width = 2.5.dp.toPx(), pathEffect = effect(style)))
        }
    }
    Row(Modifier.fillMaxWidth()) {
        Text("עכשיו", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = Muted)
        Text("בעוד ${window.count()} שעות", style = MaterialTheme.typography.labelMedium, color = Muted)
    }
    Text("מזערי ${degrees(low)}", style = MaterialTheme.typography.labelMedium, color = Muted)
}

@Composable
private fun ModelSummary(model: ModelSeries, window: List<Int>) {
    val temps = window.mapNotNull { model.temps.getOrNull(it) }
    val rain = window.mapNotNull { model.precip.getOrNull(it) }
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).semantics(mergeDescendants = true) {}) {
        Text(model.name, Modifier.width(76.dp), color = Color.White)
        Text(
            if (temps.isEmpty()) "אין נתונים" else "${degrees(temps.min())} עד ${degrees(temps.max())}",
            Modifier.weight(1f),
            color = Color.White,
        )
        Text(if (rain.isEmpty()) "" else "גשם: ${(rain.sum() * 10).roundToInt() / 10.0} מ״מ", color = Color.White)
    }
}

@Composable
fun DayScreen(day: Day, report: Report, today: String, onBack: () -> Unit) {
    val hours = report.weather.hours.filter { dateOf(it.time) == day.date }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeader("${dayLabel(day.date, today)} · ${day.date.substring(8, 10)}/${day.date.substring(5, 7)}", onBack)
        GlassCard {
            Text("${skyKind(day.code).label}, בין ${degrees(day.min)} ל־${degrees(day.max)}", color = Color.White)
            Text("זריחה ${clockOf(day.sunrise)} · שקיעה ${clockOf(day.sunset)}", color = Color.White)
            val chance = day.precipProbability?.let { " · סיכוי $it%" }.orEmpty()
            Text("משקעים: ${(day.precipSum * 10).roundToInt() / 10.0} מ״מ$chance", color = Color.White)
        }
        GlassCard(title = "לפי שעה") {
            hours.forEach { hour ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
                    Text(clockOf(hour.time), Modifier.width(60.dp), color = Muted)
                    WeatherIcon(skyKind(hour.code), hour.isDay, 24.dp)
                    Text(degrees(hour.temp), Modifier.width(56.dp).padding(horizontal = 10.dp), color = Color.White)
                    Text("מרגיש ${degrees(hour.feels)}", Modifier.weight(1f), color = Color.White)
                    Text("${hour.precipProbability ?: 0}% גשם", style = MaterialTheme.typography.labelMedium, color = Color(0xFF9FD2FF))
                }
            }
        }
    }
}

@Composable
fun AboutScreen(
    showsWarnings: Boolean,
    systemReducesMotion: Boolean,
    privacyUrl: String,
    reduceMotion: Boolean,
    onReduceMotion: (Boolean) -> Unit,
    onBack: () -> Unit,
) {
    val uri = LocalUriHandler.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenHeader("מקורות והגדרות", onBack)
        GlassCard {
            Row(
                Modifier.fillMaxWidth().toggleable(
                    reduceMotion || systemReducesMotion,
                    enabled = !systemReducesMotion,
                    role = Role.Switch,
                    onValueChange = onReduceMotion,
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("הפחתת תנועה ברקע", Modifier.weight(1f), color = Color.White)
                Switch(checked = reduceMotion || systemReducesMotion, onCheckedChange = null, enabled = !systemReducesMotion)
            }
            if (systemReducesMotion) {
                Text("התנועה כבויה לפי הגדרות המכשיר.", style = MaterialTheme.typography.bodySmall, color = Muted)
            }
        }
        if (showsWarnings) {
            GlassCard(title = "אזהרות") {
                Text(
                    "מקור: השירות המטאורולוגי הישראלי. השמ״ט לא אחראי לאופן ההצגה באפליקציה ולא מתחייב לזמינות הנתונים. הנוסח הקובע הוא באתר השמ״ט.",
                    color = Color.White,
                )
                TextButton(onClick = { uri.openUri(IMS_WARNINGS_URL) }) { Text("לאתר המקור", color = Accent) }
            }
        }
        listOf(
            Triple("תחזית, מודלים וחיפוש", "Weather data by Open-Meteo.com, CC BY 4.0", "https://open-meteo.com/"),
            Triple("איכות אוויר ואבק", "CAMS ENSEMBLE data, via Open-Meteo", "https://open-meteo.com/en/docs/air-quality-api"),
            Triple("נתוני מיקום", "GeoNames", "https://www.geonames.org/"),
            Triple("זמני שבת וחג", "Hebcal.com, CC BY 4.0", "https://www.hebcal.com/"),
            Triple("גופנים", "Rubik, Assistant · SIL Open Font License 1.1", "https://openfontlicense.org/"),
        ).forEach { (title, credit, link) ->
            GlassCard(title = title) {
                Text(credit, color = Color.White)
                TextButton(onClick = { uri.openUri(link) }) { Text("לאתר המקור", color = Accent) }
            }
        }
        GlassCard(title = "פרטיות") {
            Text(
                "אין באפליקציה חשבון, פרסומות או כלי מדידה. כדי להביא נתונים, קואורדינטות מעוגלות נשלחות ל־Open-Meteo, ובמקומות בישראל גם ל־Hebcal. טקסט החיפוש נשלח ל־Open-Meteo." +
                    (if (showsWarnings) " בקשת האזהרות לא כוללת מיקום." else "") +
                    " כמו בכל גלישה, השרתים רואים את כתובת ה־IP. ערים ותחזיות נשמרות במכשיר.",
                color = Color.White,
            )
            if (privacyUrl.isNotEmpty()) {
                TextButton(onClick = { uri.openUri(privacyUrl) }) { Text("למדיניות הפרטיות", color = Accent) }
            }
        }
        LicencesCard()
    }
}
