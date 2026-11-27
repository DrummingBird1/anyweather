package app.anyweather.domain

import kotlin.math.abs

enum class Agreement(val label: String, val bars: Int) {
    LOW("נמוכה", 1),
    MEDIUM("בינונית", 2),
    HIGH("גבוהה", 3),
}

/** How much the models agree. This is not a measure of accuracy. */
data class Confidence(val level: Agreement, val rain: String, val temperature: String, val models: Int)

private const val WET_MM = 0.5

fun confidence(forecast: ModelForecast, now: String, windowHours: Int = 24): Confidence? {
    val hourStart = now.take(13) + ":00"
    val first = forecast.times.indexOfFirst { it >= hourStart }
    if (first < 0) return null
    val window = first until minOf(first + windowHours, forecast.times.size)
    // A model counts only if it covers most of the window.
    val needed = (window.count() * 3 + 3) / 4
    val usable = forecast.models.mapNotNull { model ->
        val temps = window.mapNotNull { model.temps.getOrNull(it) }
        val rain = window.mapNotNull { model.precip.getOrNull(it) }
        if (temps.size < needed || rain.size < needed) null else temps.max() to rain.sum()
    }
    if (usable.size < 2) return null

    val total = usable.size
    val wet = usable.count { it.second >= WET_MM }
    val spread = usable.maxOf { it.first } - usable.minOf { it.first }
    val share = maxOf(wet, total - wet).toDouble() / total
    val level = when {
        share <= 0.6 || spread > 4.5 -> Agreement.LOW
        share == 1.0 && spread <= 2.5 -> Agreement.HIGH
        else -> Agreement.MEDIUM
    }
    val rain = when (wet) {
        0 -> "אף אחד מ־$total המודלים לא צופה גשם משמעותי ביממה הקרובה"
        total -> "כל $total המודלים צופים גשם ביממה הקרובה"
        else -> "$wet מתוך $total מודלים צופים גשם ביממה הקרובה"
    }
    return Confidence(level, rain, "פער בין המודלים בטמפרטורה המרבית: ${degrees(spread)}", total)
}

enum class TipKind(val title: String) {
    CLOTHING("לבוש"),
    UMBRELLA("מטרייה"),
    OUTDOOR("הליכה או ריצה"),
    LAUNDRY("כביסה בחוץ"),
}

data class Tip(val kind: TipKind, val text: String)

data class DailyAdvice(val tips: List<Tip>, val cautions: List<String>)

private const val DUST_LIMIT = 150.0

private fun Hour.isWet() = precip >= 0.2 || (precip > 0.0 && (precipProbability ?: 0) >= 60)

/** "17:00", or "מחר ב־07:00" when the hour is not today. */
private fun whenText(hour: Hour, today: String) =
    if (dateOf(hour.time) == today) clockOf(hour.time) else "מחר ב־${clockOf(hour.time)}"

/** Deterministic rules. Thresholds are product choices, not an official index. */
fun dailyAdvice(weather: Weather, air: Air?, now: String): DailyAdvice? {
    val today = dateOf(now)
    val next12 = weather.hoursFrom(now, 12)
    val next24 = weather.hoursFrom(now, 24)
    if (next12.isEmpty()) return null

    val coldest = next12.minOf { it.feels }
    val clothing = when {
        coldest < 8 -> "קר: מעיל חם ושכבות"
        coldest < 14 -> "כדאי לקחת מעיל"
        coldest < 19 -> "שכבה נוספת תעזור"
        coldest < 27 -> "לבוש קל מספיק"
        else -> "לבוש קל ומאוורר, ומים"
    }

    val firstWet = next12.firstOrNull { it.isWet() }
    val umbrella = if (firstWet == null) {
        "לא צפוי גשם ב־12 השעות הקרובות"
    } else {
        "כדאי לקחת. גשם צפוי סביב ${whenText(firstWet, today)}"
    }

    val outdoor = next24.filter { hour ->
        hour.isDay && hour.time.substring(11, 13).toInt() in 6..20 &&
            hour.precip < 0.1 && (hour.precipProbability ?: 0) < 40 &&
            hour.feels in 10.0..27.0 &&
            (hour.uv ?: 0.0) <= 5.0 &&
            (air?.dustByHour?.get(hour.time) ?: 0.0) < DUST_LIMIT
    }.minByOrNull { abs(it.feels - 18.0) + (it.uv ?: 0.0) * 0.5 }
    val run = outdoor?.let { "שעה נוחה: ${whenText(it, today)}" } ?: "לא נמצאה שעה נוחה ביממה הקרובה"

    // Drying needs three dry daylight hours; use tomorrow once today has too few left.
    val daylight = weather.hoursFrom(now, 36).filter { it.isDay }
    val todayLight = daylight.filter { dateOf(it.time) == today }
    val useToday = todayLight.size >= 3
    val dryingDay = if (useToday) {
        todayLight
    } else {
        daylight.filter { dateOf(it.time) != today }
    }
    val dryHours = dryingDay.count { !it.isWet() && it.humidity <= 70 }
    val dayWord = if (useToday) "היום" else "מחר"
    val laundry = when {
        dryingDay.any { it.isWet() } -> "$dayWord לא מומלץ: צפוי גשם"
        dryHours >= 3 -> "$dayWord אפשר לתלות בחוץ"
        else -> "$dayWord תתייבש לאט"
    }

    val cautions = buildList {
        if (next12.maxOf { it.feels } >= 33) add("חום כבד: כדאי לשתות הרבה ולהימנע ממאמץ בשעות החמות")
        val dust = maxOf(air?.dust ?: 0.0, next12.maxOf { air?.dustByHour?.get(it.time) ?: 0.0 })
        if (dust >= DUST_LIMIT || (air?.pm10 ?: 0.0) >= DUST_LIMIT) {
            add("אבק באוויר: לקבוצות רגישות כדאי לצמצם פעילות בחוץ")
        }
        if (next12.maxOf { it.uv ?: 0.0 } >= 8) add("קרינת UV גבוהה מאוד: צל, כובע וקרם הגנה")
    }

    return DailyAdvice(
        listOf(
            Tip(TipKind.CLOTHING, clothing),
            Tip(TipKind.UMBRELLA, umbrella),
            Tip(TipKind.OUTDOOR, run),
            Tip(TipKind.LAUNDRY, laundry),
        ),
        cautions,
    )
}
