package app.anyweather.domain

import kotlin.math.roundToInt

private val WEEKDAYS = listOf("יום א׳", "יום ב׳", "יום ג׳", "יום ד׳", "יום ה׳", "יום ו׳", "שבת")

/** Converts epoch seconds plus a UTC offset to "yyyy-MM-ddTHH:mm" (civil-from-days algorithm). */
fun localIso(epochSeconds: Long, utcOffsetSeconds: Int): String {
    val local = epochSeconds + utcOffsetSeconds
    val days = local.floorDiv(86_400L)
    val secondOfDay = local.mod(86_400L)
    val z = days + 719_468
    val era = z.floorDiv(146_097L)
    val doe = z - era * 146_097
    val yoe = (doe - doe / 1460 + doe / 36_524 - doe / 146_096) / 365
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val day = doy - (153 * mp + 2) / 5 + 1
    val month = if (mp < 10) mp + 3 else mp - 9
    val year = yoe + era * 400 + if (month <= 2) 1 else 0
    fun two(v: Long) = v.toString().padStart(2, '0')
    return "$year-${two(month)}-${two(day)}T${two(secondOfDay / 3600)}:${two(secondOfDay % 3600 / 60)}"
}

/** 0 = Sunday. Sakamoto's algorithm. */
fun dayOfWeek(date: String): Int {
    var year = date.substring(0, 4).toInt()
    val month = date.substring(5, 7).toInt()
    val day = date.substring(8, 10).toInt()
    val shift = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
    if (month < 3) year -= 1
    return (year + year / 4 - year / 100 + year / 400 + shift[month - 1] + day) % 7
}

fun dayLabel(date: String, today: String): String = if (date == today) "היום" else WEEKDAYS[dayOfWeek(date)]

fun dateOf(iso: String) = iso.take(10)

fun clockOf(iso: String) = iso.substring(11, 16)

fun minutesOfDay(iso: String) = iso.substring(11, 13).toInt() * 60 + iso.substring(14, 16).toInt()

/** The forecast hours starting with the hour that contains [now]. */
fun Weather.hoursFrom(now: String, count: Int): List<Hour> {
    val hourStart = now.take(13) + ":00"
    return hours.asSequence().filter { it.time >= hourStart }.take(count).toList()
}

/** Wrapped in a left-to-right isolate so "-3°" keeps its order inside Hebrew text. */
fun degrees(value: Double): String = "⁦${value.roundToInt()}°⁩"

enum class SkyKind(val label: String) {
    CLEAR("בהיר"),
    PARTLY("מעונן חלקית"),
    CLOUDY("מעונן"),
    FOG("ערפל"),
    DRIZZLE("טפטוף"),
    RAIN("גשם"),
    SNOW("שלג"),
    STORM("סופת רעמים"),
    DUST("אובך"),
}

enum class SkyPhase { NIGHT, DAWN, DAY, DUSK }

/** Maps a WMO weather code, as returned by Open-Meteo. */
fun skyKind(code: Int): SkyKind = when (code) {
    0, 1 -> SkyKind.CLEAR
    2 -> SkyKind.PARTLY
    45, 48 -> SkyKind.FOG
    in 51..57 -> SkyKind.DRIZZLE
    in 61..67, in 80..82 -> SkyKind.RAIN
    in 71..77, 85, 86 -> SkyKind.SNOW
    in 95..99 -> SkyKind.STORM
    else -> SkyKind.CLOUDY
}

private const val TWILIGHT_MINUTES = 45

fun skyPhase(now: String, sunrise: String, sunset: String): SkyPhase {
    val t = minutesOfDay(now)
    val rise = minutesOfDay(sunrise)
    val set = minutesOfDay(sunset)
    return when {
        t in (rise - TWILIGHT_MINUTES)..(rise + TWILIGHT_MINUTES) -> SkyPhase.DAWN
        t in (set - TWILIGHT_MINUTES)..(set + TWILIGHT_MINUTES) -> SkyPhase.DUSK
        t in rise..set -> SkyPhase.DAY
        else -> SkyPhase.NIGHT
    }
}
