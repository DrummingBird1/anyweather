package app.anyweather

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CompletableDeferred

class MainActivity : ComponentActivity() {
    private var permissionAnswer: CompletableDeferred<Boolean>? = null

    private val permissionRequest =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            permissionAnswer?.complete(granted)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The sky behind the system bars is dark, so ask for light bar icons.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        val platform = Platform(
            store = PreferencesStore(applicationContext),
            locate = ::locate,
            backHandler = { enabled, onBack -> BackHandler(enabled, onBack) },
            warningsUrl = BuildConfig.WARNINGS_URL,
            systemLanguage = resources.configuration.locales[0].toLanguageTag(),
            systemReducesMotion =
                Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f,
        )
        setContent { App(platform) }
    }

    /** Permission is requested only after the user taps "use my location". */
    private suspend fun locate(): Coordinates? {
        val permission = Manifest.permission.ACCESS_COARSE_LOCATION
        if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
            val answer = CompletableDeferred<Boolean>()
            permissionAnswer = answer
            permissionRequest.launch(permission)
            if (!answer.await()) return null
        }
        return currentLocation(applicationContext)
    }
}
