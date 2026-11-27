package app.anyweather.domain

import kotlinx.serialization.Serializable

/** All times are local to the forecast location, ISO-8601 without zone: "2026-11-27T21:00". */
data class Weather(
    val utcOffsetSeconds: Int,
    val timezone: String,
    val current: Current,
    val hours: List<Hour>,
    val days: List<Day>,
)

data class Current(
    val temp: Double,
    val feels: Double,
    val humidity: Int,
    val code: Int,
    val isDay: Boolean,
    val wind: Double,
)

data class Hour(
    val time: String,
    val temp: Double,
    val feels: Double,
    val humidity: Int,
    val precip: Double,
    val precipProbability: Int?,
    val code: Int,
    val isDay: Boolean,
    val wind: Double,
    val uv: Double?,
)

data class Day(
    val date: String,
    val code: Int,
    val max: Double,
    val min: Double,
    val precipSum: Double,
    val precipProbability: Int?,
    val sunrise: String,
    val sunset: String,
    val uvMax: Double?,
)

data class ModelSeries(val name: String, val temps: List<Double?>, val precip: List<Double?>)

data class ModelForecast(val times: List<String>, val models: List<ModelSeries>)

data class Air(
    val pm25: Double?,
    val pm10: Double?,
    val dust: Double?,
    val europeanAqi: Int?,
    val dustByHour: Map<String, Double>,
)

data class ShabbatTimes(
    val candles: String?,
    val havdalah: String?,
    val parasha: String?,
    val parashaEnglish: String? = null,
)

@Serializable
data class City(val name: String, val region: String = "", val latitude: Double, val longitude: Double)
