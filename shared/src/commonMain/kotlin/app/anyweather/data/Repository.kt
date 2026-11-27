package app.anyweather.data

import app.anyweather.domain.Air
import app.anyweather.domain.City
import app.anyweather.domain.ModelForecast
import app.anyweather.domain.ShabbatTimes
import app.anyweather.domain.Weather
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlin.math.abs
import kotlin.math.round

interface KeyValueStore {
    fun get(key: String): String?
    fun put(key: String, value: String)
}

/** Everything the screens need. The optional parts are null when their source is unavailable. */
data class Report(
    val weather: Weather,
    val models: ModelForecast?,
    val air: Air?,
    val shabbat: ShabbatTimes?,
    val fetchedAt: Long,
    /** True when the network failed and this is an older saved forecast. */
    val offline: Boolean,
)

@Serializable
private data class Snapshot(
    val fetchedAt: Long,
    val weather: String,
    val models: String? = null,
    val air: String? = null,
    val shabbat: String? = null,
)

/** Rounds to about 1 km: enough for a forecast, and no precise position leaves the device. */
fun coarse(value: Double): Double = round(value * 100) / 100

/** Candle lighting offset by local custom. Hebcal applies 18 minutes to plain coordinates. */
fun candleMinutes(latitude: Double, longitude: Double): Int {
    fun near(lat: Double, lon: Double) = abs(latitude - lat) < 0.08 && abs(longitude - lon) < 0.09
    return when {
        near(31.77, 35.21) -> 40
        near(32.80, 34.99) || near(32.57, 34.95) -> 30
        else -> 18
    }
}

/** Open-Meteo names some places in Israel's area Asia/Hebron. */
fun showsShabbat(timezone: String): Boolean = timezone == "Asia/Jerusalem" || timezone == "Asia/Hebron"

private const val FRESH_SECONDS = 30 * 60L
private const val TIMEOUT_MILLIS = 20_000L

class Repository(
    private val store: KeyValueStore,
    private val now: () -> Long,
    private val http: HttpClient = HttpClient(),
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val cityList = ListSerializer(City.serializer())

    var savedCities: List<City>
        get() = store.get("cities")
            ?.let { runCatching { json.decodeFromString(cityList, it) }.getOrNull() }
            .orEmpty()
        set(value) = store.put("cities", json.encodeToString(cityList, value))

    var selected: City?
        get() = store.get("selected")
            ?.let { runCatching { json.decodeFromString(City.serializer(), it) }.getOrNull() }
        set(value) {
            if (value != null) store.put("selected", json.encodeToString(City.serializer(), value))
        }

    /** The chosen language code, or null to follow the device. */
    var language: String?
        get() = store.get("language")
        set(value) {
            if (value != null) store.put("language", value)
        }

    var reduceMotion: Boolean
        get() = store.get("reduceMotion") == "true"
        set(value) = store.put("reduceMotion", value.toString())

    private fun cacheKey(city: City) = "report:${coarse(city.latitude)},${coarse(city.longitude)}"

    fun cached(city: City): Report? {
        val text = store.get(cacheKey(city)) ?: return null
        return runCatching { report(json.decodeFromString(Snapshot.serializer(), text)) }.getOrNull()
    }

    // Network failures are caught as Throwable everywhere: in the browser Ktor throws kotlin.Error,
    // which `catch (e: Exception)` misses, and an uncaught one freezes the whole app.

    /** Throws only when the main forecast fails and nothing is saved for this place. */
    suspend fun load(city: City, force: Boolean = false): Report {
        val saved = cached(city)
        if (!force && saved != null && now() - saved.fetchedAt < FRESH_SECONDS) return saved
        return try {
            val snapshot = fetch(city)
            val fresh = report(snapshot)
            // A full or blocked store must not hide a forecast that was just downloaded.
            runCatching { store.put(cacheKey(city), json.encodeToString(Snapshot.serializer(), snapshot)) }
            fresh
        } catch (e: Throwable) {
            if (e is CancellationException && e !is kotlinx.coroutines.TimeoutCancellationException) throw e
            saved?.copy(offline = true) ?: throw IllegalStateException("forecast unavailable", e)
        }
    }

    private fun report(snapshot: Snapshot) = Report(
        weather = parseWeather(snapshot.weather),
        models = snapshot.models?.let { runCatching { parseModels(it) }.getOrNull() },
        air = snapshot.air?.let { runCatching { parseAir(it) }.getOrNull() },
        shabbat = snapshot.shabbat?.let { runCatching { parseShabbat(it) }.getOrNull() },
        fetchedAt = snapshot.fetchedAt,
        offline = false,
    )

    private suspend fun fetch(city: City): Snapshot = coroutineScope {
        val lat = coarse(city.latitude)
        val lon = coarse(city.longitude)
        val place = "latitude=$lat&longitude=$lon&timezone=auto"
        val models = async {
            optional(
                "https://api.open-meteo.com/v1/forecast?$place&forecast_days=3" +
                    "&hourly=temperature_2m,precipitation&models=${MODELS.joinToString(",") { it.first }}",
            )
        }
        val air = async {
            optional(
                "https://air-quality-api.open-meteo.com/v1/air-quality?$place&forecast_days=3" +
                    "&current=pm2_5,pm10,dust,european_aqi&hourly=dust",
            )
        }
        val weather = text(
            "https://api.open-meteo.com/v1/forecast?$place&forecast_days=10" +
                "&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,is_day,wind_speed_10m" +
                "&hourly=$HOURLY&daily=$DAILY",
        )
        // Hebcal is always asked for Israel time.
        val shabbat = if (showsShabbat(parseWeather(weather).timezone)) {
            optional(
                "https://www.hebcal.com/shabbat?cfg=json&geo=pos&latitude=$lat&longitude=$lon" +
                    "&tzid=Asia/Jerusalem&M=on&b=${candleMinutes(lat, lon)}",
            )
        } else {
            null
        }
        Snapshot(now(), weather, models.await(), air.await(), shabbat)
    }

    private suspend fun text(url: String): String = withTimeout(TIMEOUT_MILLIS) {
        val response = http.get(url)
        check(response.status.isSuccess()) { "HTTP ${response.status.value}" }
        response.bodyAsText()
    }

    private suspend fun optional(url: String): String? = try {
        text(url)
    } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
        null
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        null
    }

    fun close() = http.close()
}
