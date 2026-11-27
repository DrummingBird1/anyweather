@file:OptIn(ExperimentalComposeUiApi::class, ExperimentalWasmJsInterop::class)

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import app.anyweather.App
import app.anyweather.Coordinates
import app.anyweather.Platform
import app.anyweather.data.KeyValueStore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.js.ExperimentalWasmJsInterop

// localStorage can throw in private windows or when storage is blocked or full.
private fun readItem(key: String): String? =
    js("{ try { return window.localStorage.getItem('anyweather.' + key) } catch (e) { return null } }")

private fun writeItem(key: String, value: String): Unit =
    js("{ try { window.localStorage.setItem('anyweather.' + key, value) } catch (e) {} }")

private fun requestPosition(found: (Double, Double) -> Unit, failed: () -> Unit): Unit = js(
    "{ if (!navigator.geolocation) { failed() } else { navigator.geolocation.getCurrentPosition(" +
        "p => found(p.coords.latitude, p.coords.longitude), () => failed(), " +
        "{ enableHighAccuracy: false, timeout: 15000, maximumAge: 600000 }) } }",
)

// Read from the page only. A URL parameter would let a crafted link show made-up warnings.
private fun configuredWarningsUrl(): String = js(
    "{ var meta = document.querySelector('meta[name=anyweather-warnings-url]'); " +
        "if (meta && meta.content) return meta.content; " +
        "return ['127.0.0.1', 'localhost'].includes(window.location.hostname) ? 'http://127.0.0.1:8787' : '' }",
)

private fun prefersReducedMotion(): Boolean =
    js("window.matchMedia('(prefers-reduced-motion: reduce)').matches")

private fun browserLanguage(): String = js("navigator.language || 'en'")

private fun setPageLanguage(code: String, direction: String): Unit =
    js("{ document.documentElement.lang = code; document.documentElement.dir = direction }")

private object BrowserStore : KeyValueStore {
    override fun get(key: String): String? = readItem(key)
    override fun put(key: String, value: String) = writeItem(key, value)
}

private suspend fun locate(): Coordinates? = suspendCancellableCoroutine { continuation ->
    requestPosition(
        found = { latitude, longitude -> continuation.resume(Coordinates(latitude, longitude)) },
        failed = { continuation.resume(null) },
    )
}

fun main() {
    val platform = Platform(
        BrowserStore,
        ::locate,
        backHandler = { enabled, onBack -> BrowserBackHandler(enabled, onBack) },
        warningsUrl = configuredWarningsUrl(),
        systemReducesMotion = prefersReducedMotion(),
        privacyUrl = "./",
        systemLanguage = browserLanguage(),
        onLanguage = { setPageLanguage(it.code, if (it.rightToLeft) "rtl" else "ltr") },
    )
    ComposeViewport { App(platform) }
}
