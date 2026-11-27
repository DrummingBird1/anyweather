package app.anyweather

import androidx.compose.runtime.Composable
import app.anyweather.data.KeyValueStore

data class Coordinates(val latitude: Double, val longitude: Double)

/** What each shell (Android, web) provides to the shared app. */
class Platform(
    val store: KeyValueStore,
    /** Asks for approximate location, requesting permission if needed. Null when refused or unavailable. */
    val locate: suspend () -> Coordinates?,
    val backHandler: @Composable (enabled: Boolean, onBack: () -> Unit) -> Unit,
    /** Address of the warnings Worker. Blank until one is deployed, and the app then says it shows no warnings. */
    val warningsUrl: String = "",
    /** True when the system asks apps to reduce animation. Read at startup. */
    val systemReducesMotion: Boolean = false,
    /** The full privacy policy. Blank where no published copy exists yet. */
    val privacyUrl: String = "",
)
