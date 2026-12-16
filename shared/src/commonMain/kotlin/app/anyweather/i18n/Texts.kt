package app.anyweather.i18n

import app.anyweather.domain.Agreement
import app.anyweather.domain.SkyKind
import app.anyweather.domain.TipKind
import app.anyweather.domain.WarningLevel

enum class Language(val code: String, val nativeName: String, val rightToLeft: Boolean) {
    HEBREW("he", "עברית", true),
    ENGLISH("en", "English", false),
    ;

    companion object {
        /** The saved choice wins. Otherwise Hebrew for a Hebrew device ("iw" is the old code) and English for the rest. */
        fun resolve(saved: String?, system: String): Language {
            entries.firstOrNull { it.code == saved }?.let { return it }
            val code = system.lowercase().substringBefore('-').substringBefore('_')
            return if (code == "he" || code == "iw") HEBREW else ENGLISH
        }
    }
}

/** Every word the app writes itself. Both languages must provide all of it, or the build fails. */
interface Texts {
    val language: Language

    // Days and weather
    val today: String
    val weekdays: List<String>
    fun sky(kind: SkyKind): String

    // Agreement between models
    fun agreement(level: Agreement): String
    fun rainAgreement(wet: Int, total: Int): String
    fun temperatureSpread(spread: String): String

    // Daily advice
    fun tipTitle(kind: TipKind): String
    val clothingCold: String
    val clothingCoat: String
    val clothingLayer: String
    val clothingLight: String
    val clothingHot: String
    val noRain: String
    fun takeUmbrella(time: String): String
    fun tomorrowAt(clock: String): String
    fun goodHour(time: String): String
    val noGoodHour: String
    fun laundryRain(isToday: Boolean): String
    fun laundryGood(isToday: Boolean): String
    fun laundrySlow(isToday: Boolean): String
    val cautionHeat: String
    val cautionDust: String
    val cautionUv: String

    // Home
    val loadingForecast: String
    val loadFailed: String
    val retry: String
    val chooseOtherCity: String
    val updating: String
    fun age(seconds: Long): String
    val changeCity: String
    val cities: String
    val refresh: String
    val offlineForecast: String
    fun feelsAndRange(feels: String, min: String?, max: String?): String
    val yourDay: String
    val next48Hours: String
    val now: String
    fun confidenceTitle(level: String): String
    val compareTitle: String
    val agreementNote: String
    val fullComparison: String
    val comparisonUnavailable: String
    fun comingDays(count: Int): String
    val details: String
    val airTitle: String
    val europeanAqi: String
    val microgramsUnit: String
    val dust: String
    val uvMaxToday: String
    val humidity: String
    val wind: String
    val windUnit: String
    val airNote: String
    fun aqiWord(value: Int): String
    val shabbatTitle: String
    fun candles(day: String): String
    fun havdalah(day: String): String
    val shabbatNote: String
    val warningsAbroad: String
    val warningsMissing: String
    val aboutLink: String

    // Official warnings
    fun warningLevel(level: WarningLevel): String
    val imsWarningsUrl: String
    val warningsLink: String
    val imsSiteLink: String
    val checkingWarnings: String
    val warningsUnavailable: String
    fun noWarnings(checked: String): String
    fun warningsTitle(count: Int): String
    fun warningsOutdated(checked: String): String
    fun showAllWarnings(count: Int): String
    val showFewer: String
    fun published(time: String): String
    fun warningsFooter(checked: String?): String

    // Cities
    val whereToCheck: String
    val searchPlace: String
    val search: String
    val searching: String
    val typeTwoLetters: String
    val noResults: String
    val searchFailed: String
    val savedCities: String
    val remove: String
    val byLocation: String
    val locationExplanation: String
    val locating: String
    val useMyLocation: String
    val myLocation: String
    val locationFailed: String
    val searchCredit: String
    val back: String

    // Comparison and day
    val temperature48: String
    val next24ByModel: String
    val compareNote: String
    val lineStyles: List<String>
    val notEnoughData: String
    fun highest(value: String): String
    fun lowest(value: String): String
    fun chartDescription(low: Int, high: Int): String
    fun inHours(count: Int): String
    val noData: String
    fun range(min: String, max: String): String
    fun rainTotal(mm: Double): String
    fun daySummary(sky: String, min: String, max: String): String
    fun sunTimes(sunrise: String, sunset: String): String
    fun precipitation(mm: Double, chance: Int?): String
    val byHour: String
    fun feels(value: String): String
    fun rainChance(percent: Int): String

    // Sources and settings
    val sourcesTitle: String
    val languageTitle: String
    val reduceMotion: String
    val motionOffBySystem: String
    val warningsCard: String
    val warningsDisclaimer: String
    val toSource: String
    val forecastCredit: String
    val airCredit: String
    val locationData: String
    val shabbatCredit: String
    val fonts: String
    val privacyTitle: String
    fun privacySummary(showsWarnings: Boolean): String
    val privacyLink: String
    val privacyPage: String
    val openSourceTitle: String
    val apacheComponents: String
    val apacheLink: String
    val showFontLicence: String
    val hideFontLicence: String

    // The maker's name is not translated.
    val bySolvaris: String
    val solvarisUrl: String
}

fun textsFor(language: Language): Texts = when (language) {
    Language.HEBREW -> HebrewTexts
    Language.ENGLISH -> EnglishTexts
}
