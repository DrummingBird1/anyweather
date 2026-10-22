package com.example.weatherapp.data

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherService {
    @GET("data/2.5/weather")
    suspend fun getCurrentWeather(
        @Query("q") city: String,
        @Query("appid") apiKey: String = BuildConfig.OPEN_WEATHER_API_KEY,
        @Query("units") units: String = "metric"
    ): WeatherResponse
}

// Simple data model for the response (only needed fields)
data class WeatherResponse(
    @Json(name = "name") val cityName: String,
    @Json(name = "weather") val weather: List<WeatherInfo>,
    @Json(name = "main") val main: MainInfo
)

data class WeatherInfo(
    @Json(name = "description") val description: String,
    @Json(name = "icon") val icon: String
)

data class MainInfo(
    @Json(name = "temp") val temp: Double,
    @Json(name = "feels_like") val feelsLike: Double,
    @Json(name = "humidity") val humidity: Int
)
