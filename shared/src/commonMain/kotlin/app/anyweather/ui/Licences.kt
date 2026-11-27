package app.anyweather.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import app.anyweather.resources.Res

private val FONT_LICENCES = listOf("files/Rubik-OFL.txt", "files/Assistant-OFL.txt")

/** The font licence requires its full text to travel with the app. */
@Composable
fun LicencesCard() {
    val uri = LocalUriHandler.current
    var shown by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(shown) {
        if (shown && text == null) {
            text = FONT_LICENCES.map { Res.readBytes(it).decodeToString() }.joinToString("\n\n")
        }
    }

    GlassCard(title = "קוד פתוח ורישיונות") {
        // Hebrew and the Latin names stay on separate lines, so their order is not scrambled.
        Text("רכיבים ברישיון Apache 2.0:", color = Color.White)
        Text("Kotlin, Compose Multiplatform, Ktor, AndroidX", color = Color.White)
        TextButton(onClick = { uri.openUri("https://www.apache.org/licenses/LICENSE-2.0") }) {
            Text("לנוסח Apache 2.0", color = Accent)
        }
        TextButton(onClick = { shown = !shown }) {
            Text(if (shown) "להסתיר את רישיון הגופנים" else "לנוסח רישיון הגופנים", color = Accent)
        }
        if (shown) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(text ?: "…", style = MaterialTheme.typography.bodySmall, color = Muted)
            }
        }
    }
}
