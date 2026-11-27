package app.anyweather.domain

/** Declared from the most urgent. An unrecognised level ranks above yellow, because it may be serious. */
enum class WarningLevel(val label: String) {
    RED("אזהרה אדומה"),
    ORANGE("אזהרה כתומה"),
    UNKNOWN("הודעת אזהרה"),
    YELLOW("אזהרה צהובה"),
}

/** A warning exactly as IMS worded it. `publishedAt` is in epoch seconds. */
data class OfficialWarning(
    val id: String,
    val title: String,
    val text: String,
    val level: WarningLevel,
    val publishedAt: Long?,
)

/** What the screen may claim about official warnings. */
sealed interface WarningsState {
    data object Loading : WarningsState

    /** We cannot tell whether there are warnings. */
    data object Unavailable : WarningsState

    /** An empty list is only ever current: it means IMS published nothing when we checked. */
    data class Shown(val warnings: List<OfficialWarning>, val checkedAt: Long, val outdated: Boolean) : WarningsState
}

private const val CURRENT_SECONDS = 20 * 60L
private const val LIMIT_SECONDS = 3 * 60 * 60L

fun warningsState(
    snapshot: app.anyweather.data.WarningsSnapshot?,
    failed: Boolean,
    now: Long,
): WarningsState {
    val nothing = if (failed) WarningsState.Unavailable else WarningsState.Loading
    if (snapshot == null) return nothing
    val age = (now - snapshot.fetchedAt).coerceAtLeast(0)
    if (age > LIMIT_SECONDS) return nothing
    val outdated = failed || snapshot.stale || age > CURRENT_SECONDS
    if (outdated && snapshot.warnings.isEmpty()) {
        // An old "nothing" proves nothing about the present.
        return if (failed || snapshot.stale) WarningsState.Unavailable else WarningsState.Loading
    }
    return WarningsState.Shown(snapshot.warnings.sortedBy { it.level }, snapshot.fetchedAt, outdated)
}

/**
 * A rough box around the area IMS forecasts for. It does not depend on the forecast download,
 * so a forecast failure cannot hide warnings. Slightly too wide is the safe direction.
 */
fun inImsArea(latitude: Double, longitude: Double): Boolean =
    latitude in 29.4..33.4 && longitude in 34.2..35.95
