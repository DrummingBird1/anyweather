package app.anyweather

import app.anyweather.i18n.Language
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
    /** The folder that holds the privacy policy pages, ending in "/". Blank where none is published yet. */
    val privacyUrl: String = "",
    /** The device language as a tag such as "he-IL". */
    val systemLanguage: String = "he",
    /** Lets the shell follow the app's language, such as the page direction on the web. */
    val onLanguage: (Language) -> Unit = {},
)
