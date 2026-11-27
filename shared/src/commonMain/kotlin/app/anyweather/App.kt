package app.anyweather

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Stage 0 prototype: checks Hebrew text, RTL layout, text input and networking on both targets. */
@Composable
fun App() {
    MaterialTheme(colorScheme = darkColorScheme(), typography = appTypography()) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            SearchPrototype()
        }
    }
}

@Composable
private fun SearchPrototype() {
    val client = remember { GeocodingClient() }
    DisposableEffect(client) { onDispose { client.close() } }
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var places by remember { mutableStateOf(emptyList<Place>()) }
    var status by remember { mutableStateOf("") }
    var running by remember { mutableStateOf<Job?>(null) }

    fun search() {
        val text = query.trim()
        if (text.length < 2) return
        running?.cancel()
        running = scope.launch {
            status = "מחפש…"
            places = emptyList()
            try {
                places = client.search(text)
                status = if (places.isEmpty()) "לא נמצאו תוצאות" else ""
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                status = "החיפוש נכשל. כדאי לבדוק את החיבור לרשת."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0B1D3A), Color(0xFF1F4E79))))
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("AnyWeather", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Text("תל אביב, 23°, לחות 65% (UV 4). עדכון אחרון: 20:30", color = Color.White)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("חיפוש יישוב") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = ::search) { Text("חיפוש") }
        if (status.isNotEmpty()) Text(status, color = Color.White)
        places.forEach { place ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(place.name, style = MaterialTheme.typography.titleMedium)
                    Text(listOfNotNull(place.admin1, place.country).joinToString(", "))
                }
            }
        }
        Text(
            "מקור החיפוש: Open-Meteo. נתוני מיקום: GeoNames",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White,
        )
    }
}
