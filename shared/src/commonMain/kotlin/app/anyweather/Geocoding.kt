package app.anyweather

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Place(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String? = null,
    val admin1: String? = null,
)

@Serializable
private data class GeocodingResponse(val results: List<Place> = emptyList())

private val json = Json { ignoreUnknownKeys = true }

fun parsePlaces(body: String): List<Place> = json.decodeFromString<GeocodingResponse>(body).results

class GeocodingClient(private val http: HttpClient = HttpClient()) {
    suspend fun search(query: String, language: String = "he"): List<Place> {
        val response = http.get("https://geocoding-api.open-meteo.com/v1/search") {
            parameter("name", query)
            parameter("language", language)
            parameter("count", 5)
        }
        check(response.status.isSuccess()) { "Geocoding failed: ${response.status.value}" }
        return parsePlaces(response.bodyAsText())
    }

    fun close() = http.close()
}
