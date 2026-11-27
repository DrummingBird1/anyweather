package app.anyweather.data

import app.anyweather.i18n.Language
import app.anyweather.domain.OfficialWarning
import app.anyweather.domain.WarningLevel
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.time.Instant

/** One answer from the warnings Worker. `fetchedAt` is when the Worker read IMS. */
data class WarningsSnapshot(val fetchedAt: Long, val stale: Boolean, val warnings: List<OfficialWarning>)

@Serializable
private data class WarningDto(
    val id: String,
    val title: String,
    val text: String,
    val level: String,
    val publishedAt: String? = null,
)

// No default values on purpose: a reply without these fields must fail, not read as "no warnings".
@Serializable
private data class WarningsDto(val fetchedAt: Long, val stale: Boolean, val warnings: List<WarningDto>)

private val warningsJson = Json { ignoreUnknownKeys = true }

fun parseWarnings(body: String): WarningsSnapshot {
    val dto = warningsJson.decodeFromString(WarningsDto.serializer(), body)
    return WarningsSnapshot(
        fetchedAt = dto.fetchedAt,
        stale = dto.stale,
        warnings = dto.warnings.map { item ->
            OfficialWarning(
                id = item.id,
                title = item.title,
                text = item.text,
                level = WarningLevel.entries.firstOrNull { it.name.equals(item.level, ignoreCase = true) }
                    ?: WarningLevel.UNKNOWN,
                publishedAt = item.publishedAt?.let { runCatching { Instant.parse(it).epochSeconds }.getOrNull() },
            )
        },
    )
}

private const val TIMEOUT_MILLIS = 15_000L

/** Hebrew is the default feed. IMS publishes an English one with its own wording. */
private fun path(language: Language) = if (language == Language.ENGLISH) "/v1/warnings/en" else "/v1/warnings"

private fun key(language: Language) = if (language == Language.ENGLISH) "warnings.en" else "warnings"

class WarningsRepository(
    private val baseUrl: String,
    private val store: KeyValueStore,
    private val http: HttpClient = HttpClient(),
) {
    fun cached(language: Language): WarningsSnapshot? =
        store.get(key(language))?.let { runCatching { parseWarnings(it) }.getOrNull() }

    /** Null when the check failed. The caller keeps showing what it had, marked as old. */
    suspend fun fetch(language: Language): WarningsSnapshot? = try {
        withTimeout(TIMEOUT_MILLIS) {
            val response = http.get("${baseUrl.trimEnd('/')}${path(language)}")
            check(response.status.isSuccess()) { "HTTP ${response.status.value}" }
            val body = response.bodyAsText()
            val snapshot = parseWarnings(body)
            runCatching { store.put(key(language), body) }
            snapshot
        }
    } catch (e: TimeoutCancellationException) {
        null
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        null
    }

    fun close() = http.close()
}
