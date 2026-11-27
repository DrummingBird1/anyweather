package app.anyweather

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import app.anyweather.resources.Res
import app.anyweather.resources.assistant
import app.anyweather.resources.rubik
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.FontResource

// Both files are variable fonts, so every weight needs an explicit "wght" setting.
@Composable
private fun variableFamily(resource: FontResource) = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.Bold).map { weight ->
        Font(resource, weight, variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)))
    },
)

/** Rubik for headlines and numbers, Assistant for body text. Bundled because Compose web has no Hebrew font. */
@Composable
fun appTypography(): Typography {
    val headline = variableFamily(Res.font.rubik)
    val body = variableFamily(Res.font.assistant)
    val base = Typography()
    fun TextStyle.using(family: FontFamily) = copy(fontFamily = family)
    return Typography(
        displayLarge = base.displayLarge.using(headline),
        displayMedium = base.displayMedium.using(headline),
        displaySmall = base.displaySmall.using(headline),
        headlineLarge = base.headlineLarge.using(headline),
        headlineMedium = base.headlineMedium.using(headline),
        headlineSmall = base.headlineSmall.using(headline),
        titleLarge = base.titleLarge.using(headline),
        titleMedium = base.titleMedium.using(body),
        titleSmall = base.titleSmall.using(body),
        bodyLarge = base.bodyLarge.using(body),
        bodyMedium = base.bodyMedium.using(body),
        bodySmall = base.bodySmall.using(body),
        labelLarge = base.labelLarge.using(body),
        labelMedium = base.labelMedium.using(body),
        labelSmall = base.labelSmall.using(body),
    )
}
