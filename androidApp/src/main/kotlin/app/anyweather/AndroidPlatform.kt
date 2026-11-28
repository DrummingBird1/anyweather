package app.anyweather

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import androidx.core.content.edit
import app.anyweather.data.KeyValueStore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class PreferencesStore(context: Context) : KeyValueStore {
    private val preferences = context.getSharedPreferences("anyweather", Context.MODE_PRIVATE)

    override fun get(key: String): String? = preferences.getString(key, null)

    override fun put(key: String, value: String) = preferences.edit { putString(key, value) }
}

private const val PROVIDER_TIMEOUT_MILLIS = 10_000L

/** One approximate fix. The caller must already hold the coarse location permission. */
suspend fun currentLocation(context: Context): Coordinates? {
    val manager = context.getSystemService(LocationManager::class.java) ?: return null
    // The sources that work with approximate permission. GPS is left out: it needs the precise one.
    val providers = buildList {
        add(LocationManager.NETWORK_PROVIDER)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) add(LocationManager.FUSED_PROVIDER)
    }.filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
    return firstPosition(
        providers,
        PROVIDER_TIMEOUT_MILLIS,
        fresh = { requestFix(context, manager, it) },
        saved = { lastKnown(manager, it) },
    ) ?: lastKnown(manager, LocationManager.PASSIVE_PROVIDER)
}

/** Null when this source cannot be used, so the next one gets its turn. */
@SuppressLint("MissingPermission")
private fun lastKnown(manager: LocationManager, provider: String): Coordinates? = try {
    manager.getLastKnownLocation(provider)?.toCoordinates()
} catch (e: SecurityException) {
    null
} catch (e: IllegalArgumentException) {
    null
}

@SuppressLint("MissingPermission")
private suspend fun requestFix(context: Context, manager: LocationManager, provider: String): Coordinates? = try {
    suspendCancellableCoroutine<Location?> { continuation ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val signal = android.os.CancellationSignal()
            continuation.invokeOnCancellation { signal.cancel() }
            manager.getCurrentLocation(provider, signal, context.mainExecutor) { continuation.resume(it) }
        } else {
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) = continuation.resume(location)

                // Abstract before API 30.
                @Deprecated("Deprecated in Java")
                override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) = Unit
                override fun onProviderEnabled(provider: String) = Unit
                override fun onProviderDisabled(provider: String) = Unit
            }
            continuation.invokeOnCancellation { manager.removeUpdates(listener) }
            @Suppress("DEPRECATION")
            manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
        }
    }?.toCoordinates()
} catch (e: SecurityException) {
    null
} catch (e: IllegalArgumentException) {
    null
}

private fun Location.toCoordinates() = Coordinates(latitude, longitude)
