package app.anyweather.domain

import app.anyweather.i18n.Texts
import kotlin.math.abs

enum class Agreement(val bars: Int) {
    LOW(1),
    MEDIUM(2),
    HIGH(3),
}

/** How much the models agree. This is not a measure of accuracy. */
data class Confidence(val level: Agreement, val rain: String, val temperature: String, val models: Int)

private const val WET_MM = 0.5

fun confidence(forecast: ModelForecast, now: String, texts: Texts, windowHours: Int = 24): Confidence? {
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
    return Confidence(level, texts.rainAgreement(wet, total), texts.temperatureSpread(degrees(spread)), total)
}

enum class TipKind { CLOTHING, UMBRELLA, OUTDOOR, LAUNDRY }

data class Tip(val kind: TipKind, val text: String)

data class DailyAdvice(val tips: List<Tip>, val cautions: List<String>)

private const val DUST_LIMIT = 150.0

private fun Hour.isWet() = precip >= 0.2 || (precip > 0.0 && (precipProbability ?: 0) >= 60)

/** The clock time, with a word for "tomorrow" when the hour is not today. */
private fun whenText(hour: Hour, today: String, texts: Texts) =
    if (dateOf(hour.time) == today) clockOf(hour.time) else texts.tomorrowAt(clockOf(hour.time))

/** Deterministic rules. Thresholds are product choices, not an official index. */
fun dailyAdvice(weather: Weather, air: Air?, now: String, texts: Texts): DailyAdvice? {
    val today = dateOf(now)
    val next12 = weather.hoursFrom(now, 12)
    val next24 = weather.hoursFrom(now, 24)
    if (next12.isEmpty()) return null

    val coldest = next12.minOf { it.feels }
    val clothing = when {
        coldest < 8 -> texts.clothingCold
        coldest < 14 -> texts.clothingCoat
        coldest < 19 -> texts.clothingLayer
        coldest < 27 -> texts.clothingLight
        else -> texts.clothingHot
    }

    val firstWet = next12.firstOrNull { it.isWet() }
    val umbrella = if (firstWet == null) {
        texts.noRain
    } else {
        texts.takeUmbrella(whenText(firstWet, today, texts))
    }

    val outdoor = next24.filter { hour ->
        hour.isDay && hour.time.substring(11, 13).toInt() in 6..20 &&
            hour.precip < 0.1 && (hour.precipProbability ?: 0) < 40 &&
            hour.feels in 10.0..27.0 &&
            (hour.uv ?: 0.0) <= 5.0 &&
            (air?.dustByHour?.get(hour.time) ?: 0.0) < DUST_LIMIT
    }.minByOrNull { abs(it.feels - 18.0) + (it.uv ?: 0.0) * 0.5 }
    val run = outdoor?.let { texts.goodHour(whenText(it, today, texts)) } ?: texts.noGoodHour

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
    val laundry = when {
        dryingDay.any { it.isWet() } -> texts.laundryRain(useToday)
        dryHours >= 3 -> texts.laundryGood(useToday)
        else -> texts.laundrySlow(useToday)
    }

    val cautions = buildList {
        if (next12.maxOf { it.feels } >= 33) add(texts.cautionHeat)
        val dust = maxOf(air?.dust ?: 0.0, next12.maxOf { air?.dustByHour?.get(it.time) ?: 0.0 })
        if (dust >= DUST_LIMIT || (air?.pm10 ?: 0.0) >= DUST_LIMIT) {
            add(texts.cautionDust)
        }
        if (next12.maxOf { it.uv ?: 0.0 } >= 8) add(texts.cautionUv)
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
