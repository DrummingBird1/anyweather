package app.anyweather

import kotlinx.coroutines.withTimeoutOrNull

/**
 * Asks each location source in turn for a fresh position, and only then settles for a saved one.
 * One source can be switched on and still answer nothing, so a single choice is not enough.
 */
suspend fun <P> firstPosition(
    providers: List<P>,
    timeoutMillis: Long,
    fresh: suspend (P) -> Coordinates?,
    saved: (P) -> Coordinates?,
): Coordinates? {
    for (provider in providers) {
        withTimeoutOrNull(timeoutMillis) { fresh(provider) }?.let { return it }
    }
    return providers.firstNotNullOfOrNull(saved)
}
