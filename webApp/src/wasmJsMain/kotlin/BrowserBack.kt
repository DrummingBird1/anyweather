@file:OptIn(ExperimentalWasmJsInterop::class)

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import kotlin.js.ExperimentalWasmJsInterop

/** Adds one history entry above the home screen and returns a function that removes the listener. */
private fun guardHistory(onBack: () -> Unit): () -> Unit = js(
    "{ if (!(history.state && history.state.anyweather)) history.pushState({ anyweather: true }, ''); " +
        "const listener = () => onBack(); window.addEventListener('popstate', listener); " +
        "return () => { window.removeEventListener('popstate', listener); " +
        // Still on our entry means the app's own back button was used, so the entry is taken out.
        "if (history.state && history.state.anyweather) history.back(); }; }",
)

/** Makes the browser's back button return to the home screen instead of leaving the app. */
@Composable
fun BrowserBackHandler(enabled: Boolean, onBack: () -> Unit) {
    val current by rememberUpdatedState(onBack)
    DisposableEffect(enabled) {
        val release = if (enabled) guardHistory { current() } else null
        onDispose { release?.invoke() }
    }
}
