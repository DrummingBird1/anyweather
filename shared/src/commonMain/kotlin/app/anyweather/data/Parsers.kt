package app.anyweather.data

import app.anyweather.domain.Air
import app.anyweather.domain.Current
import app.anyweather.domain.Day
import app.anyweather.domain.Hour
import app.anyweather.domain.ModelForecast
import app.anyweather.domain.ModelSeries
import app.anyweather.domain.ShabbatTimes
import app.anyweather.domain.Weather
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

internal const val HOURLY = "temperature_2m,apparent_temperature,relative_humidity_2m,precipitation," +
    "precipitation_probability,weather_code,is_day,wind_speed_10m,uv_index"
internal const val DAILY = "weather_code,temperature_2m_max,temperature_2m_min,precipitation_sum," +
    "precipitation_probability_max,sunrise,sunset,uv_index_max"

val MODELS = listOf(
    "ecmwf_ifs025" to "ECMWF",
    "icon_seamless" to "ICON",
    "gfs_seamless" to "GFS",
    "ukmo_seamless" to "UKMO",
)

// Open-Meteo returns parallel arrays with null where there is no value, so the tree is read by hand.
private fun JsonElement?.number(): Double? = (this as? JsonPrimitive)?.takeIf { it !is JsonNull }?.doubleOrNull
private fun JsonElement?.text(): String? = (this as? JsonPrimitive)?.contentOrNull
private fun JsonObject.obj(key: String) = getValue(key).jsonObject
private fun JsonObject.array(key: String): JsonArray = this[key] as? JsonArray ?: JsonArray(emptyList())
private fun JsonObject.numbers(key: String): List<Double?> = array(key).map { it.number() }
private fun JsonObject.texts(key: String): List<String> = array(key).map { it.text().orEmpty() }
private fun root(body: String) = Json.parseToJsonElement(body).jsonObject

fun parseWeather(body: String): Weather {
    val root = root(body)
    val now = root.obj("current")
    fun nowValue(key: String) = requireNotNull(now[key].number()) { "missing current.$key" }

    val hourly = root.obj("hourly")
    val column = HOURLY.split(",").associateWith { hourly.numbers(it) }
    fun at(key: String, i: Int) = column.getValue(key).getOrNull(i)
    val hours = hourly.texts("time").mapIndexedNotNull { i, time ->
        val temp = at("temperature_2m", i)
        val feels = at("apparent_temperature", i)
        val humidity = at("relative_humidity_2m", i)
        val code = at("weather_code", i)
        if (temp == null || feels == null || humidity == null || code == null) {
            null
        } else {
            Hour(
                time = time,
                temp = temp,
                feels = feels,
                humidity = humidity.toInt(),
                precip = at("precipitation", i) ?: 0.0,
                precipProbability = at("precipitation_probability", i)?.toInt(),
                code = code.toInt(),
                isDay = at("is_day", i) == 1.0,
                wind = at("wind_speed_10m", i) ?: 0.0,
                uv = at("uv_index", i),
            )
        }
    }

    val daily = root.obj("daily")
    val sunrise = daily.texts("sunrise")
    val sunset = daily.texts("sunset")
    fun dayAt(key: String, i: Int) = daily.numbers(key).getOrNull(i)
    val days = daily.texts("time").mapIndexedNotNull { i, date ->
        val code = dayAt("weather_code", i)
        val max = dayAt("temperature_2m_max", i)
        val min = dayAt("temperature_2m_min", i)
        if (code == null || max == null || min == null) {
            null
        } else {
            Day(
                date = date,
                code = code.toInt(),
                max = max,
                min = min,
                precipSum = dayAt("precipitation_sum", i) ?: 0.0,
                precipProbability = dayAt("precipitation_probability_max", i)?.toInt(),
                sunrise = sunrise[i],
                sunset = sunset[i],
                uvMax = dayAt("uv_index_max", i),
            )
        }
    }
    require(hours.isNotEmpty() && days.isNotEmpty()) { "empty forecast" }

    return Weather(
        utcOffsetSeconds = requireNotNull(root["utc_offset_seconds"].number()).toInt(),
        timezone = root["timezone"].text().orEmpty(),
        current = Current(
            temp = nowValue("temperature_2m"),
            feels = nowValue("apparent_temperature"),
            humidity = nowValue("relative_humidity_2m").toInt(),
            code = nowValue("weather_code").toInt(),
            isDay = nowValue("is_day") == 1.0,
            wind = nowValue("wind_speed_10m"),
        ),
        hours = hours,
        days = days,
    )
}

fun parseModels(body: String): ModelForecast {
    val hourly = root(body).obj("hourly")
    return ModelForecast(
        times = hourly.texts("time"),
        models = MODELS.map { (id, name) ->
            ModelSeries(name, hourly.numbers("temperature_2m_$id"), hourly.numbers("precipitation_$id"))
        }.filter { series -> series.temps.any { it != null } },
    )
}

fun parseAir(body: String): Air {
    val root = root(body)
    val now = root.obj("current")
    val hourly = root.obj("hourly")
    val dust = hourly.numbers("dust")
    return Air(
        pm25 = now["pm2_5"].number(),
        pm10 = now["pm10"].number(),
        dust = now["dust"].number(),
        europeanAqi = now["european_aqi"].number()?.toInt(),
        dustByHour = hourly.texts("time")
            .mapIndexedNotNull { i, time -> dust.getOrNull(i)?.let { time to it } }
            .toMap(),
    )
}

/** First candle lighting and havdalah in the response, as local "yyyy-MM-ddTHH:mm". */
fun parseShabbat(body: String): ShabbatTimes {
    val items = root(body).getValue("items").jsonArray.map { it.jsonObject }
    fun first(category: String) = items.firstOrNull { it["category"].text() == category }
    fun time(category: String) = first(category)?.get("date").text()?.take(16)
    val parasha = first("parashat")
    return ShabbatTimes(time("candles"), time("havdalah"), parasha?.get("hebrew").text(), parasha?.get("title").text())
}
