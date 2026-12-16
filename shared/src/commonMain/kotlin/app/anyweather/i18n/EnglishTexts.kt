package app.anyweather.i18n

import app.anyweather.domain.Agreement
import app.anyweather.domain.SkyKind
import app.anyweather.domain.TipKind
import app.anyweather.domain.WarningLevel

object EnglishTexts : Texts {
    override val language = Language.ENGLISH

    override val today = "Today"
    override val weekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    override fun sky(kind: SkyKind) = when (kind) {
        SkyKind.CLEAR -> "Clear"
        SkyKind.PARTLY -> "Partly cloudy"
        SkyKind.CLOUDY -> "Cloudy"
        SkyKind.FOG -> "Fog"
        SkyKind.DRIZZLE -> "Drizzle"
        SkyKind.RAIN -> "Rain"
        SkyKind.SNOW -> "Snow"
        SkyKind.STORM -> "Thunderstorm"
        SkyKind.DUST -> "Dust haze"
    }

    override fun agreement(level: Agreement) = when (level) {
        Agreement.LOW -> "Low"
        Agreement.MEDIUM -> "Medium"
        Agreement.HIGH -> "High"
    }
    override fun rainAgreement(wet: Int, total: Int) = when (wet) {
        0 -> "None of the $total models expects significant rain in the next 24 hours"
        total -> "All $total models expect rain in the next 24 hours"
        1 -> "1 of $total models expects rain in the next 24 hours"
        else -> "$wet of $total models expect rain in the next 24 hours"
    }
    override fun temperatureSpread(spread: String) = "Gap between models in the daily high: $spread"

    override fun tipTitle(kind: TipKind) = when (kind) {
        TipKind.CLOTHING -> "What to wear"
        TipKind.UMBRELLA -> "Umbrella"
        TipKind.OUTDOOR -> "Walk or run"
        TipKind.LAUNDRY -> "Drying laundry outside"
    }
    override val clothingCold = "Cold: a warm coat and layers"
    override val clothingCoat = "Take a coat"
    override val clothingLayer = "An extra layer will help"
    override val clothingLight = "Light clothes are enough"
    override val clothingHot = "Light, airy clothes, and water"
    override val noRain = "No rain expected in the next 12 hours"
    override fun takeUmbrella(time: String) = "Take one. Rain expected around $time"
    override fun tomorrowAt(clock: String) = "$clock tomorrow"
    override fun goodHour(time: String) = "A comfortable hour: $time"
    override val noGoodHour = "No comfortable hour found in the next 24 hours"
    private fun dayWord(isToday: Boolean) = if (isToday) "today" else "tomorrow"
    override fun laundryRain(isToday: Boolean) = "Not recommended ${dayWord(isToday)}: rain expected"
    override fun laundryGood(isToday: Boolean) = "Good to hang outside ${dayWord(isToday)}"
    override fun laundrySlow(isToday: Boolean) = "It will dry slowly ${dayWord(isToday)}"
    override val cautionHeat = "Strong heat: drink plenty and avoid exertion in the hot hours"
    override val cautionDust = "Dust in the air: sensitive groups should cut down on outdoor activity"
    override val cautionUv = "Very high UV: shade, a hat and sunscreen"

    override val loadingForecast = "Loading forecast…"
    override val loadFailed = "Could not load a forecast. Check the network connection."
    override val retry = "Try again"
    override val chooseOtherCity = "Choose another place"
    override val updating = "Updating…"
    override fun age(seconds: Long) = when {
        seconds < 120 -> "Updated just now"
        seconds < 3600 -> "Updated ${seconds / 60} minutes ago"
        seconds < 7200 -> "Updated 1 hour ago"
        seconds < 86_400 -> "Updated ${seconds / 3600} hours ago"
        else -> "The saved forecast is over a day old"
    }
    override val changeCity = "Change place"
    override val cities = "Places"
    override val refresh = "Refresh"
    override val offlineForecast = "The forecast source cannot be reached. Showing the last saved forecast."
    override fun feelsAndRange(feels: String, min: String?, max: String?) =
        "Feels like $feels" + if (min != null && max != null) " · $min to $max" else ""
    override val yourDay = "Your day"
    override val next48Hours = "Next 48 hours"
    override val now = "Now"
    override fun confidenceTitle(level: String) = "Model agreement: $level"
    override val compareTitle = "Compare forecasts"
    override val agreementNote = "This measures how much models agree. It does not promise accuracy."
    override val fullComparison = "Full comparison"
    override val comparisonUnavailable = "The model comparison is not available right now."
    override fun comingDays(count: Int) = "Next $count days"
    override val details = "Details"
    override val airTitle = "Air and sun"
    override val europeanAqi = "Air quality index (European)"
    override val microgramsUnit = "µg/m³"
    override val dust = "Dust"
    override val uvMaxToday = "Max UV today"
    override val humidity = "Humidity"
    override val wind = "Wind"
    override val windUnit = "km/h"
    override val airNote = "Model data (CAMS), not monitoring stations."
    override fun aqiWord(value: Int) = when {
        value <= 20 -> "Good"
        value <= 40 -> "Fair"
        value <= 60 -> "Moderate"
        value <= 80 -> "Poor"
        value <= 100 -> "Very poor"
        else -> "Extremely poor"
    }
    override val shabbatTitle = "Shabbat and holidays"
    override fun candles(day: String) = "Candle lighting · $day"
    override fun havdalah(day: String) = "Ends · $day"
    override val shabbatNote = "Calculated times (Hebcal). Check a local calendar for local custom."
    override val warningsAbroad = "Official warnings are shown for Israel only. Elsewhere, follow the local weather service."
    override val warningsMissing = "The app does not show official warnings yet. Follow your weather service for warnings."
    override val aboutLink = "Sources, credits and settings"

    override fun warningLevel(level: WarningLevel) = when (level) {
        WarningLevel.RED -> "Red warning"
        WarningLevel.ORANGE -> "Orange warning"
        WarningLevel.UNKNOWN -> "Warning notice"
        WarningLevel.YELLOW -> "Yellow warning"
    }
    override val imsWarningsUrl = "https://www.ims.gov.il/en/IMSWarnings"
    override val warningsLink = "Warnings on the IMS website"
    override val imsSiteLink = "IMS website"
    override val checkingWarnings = "Checking IMS warnings…"
    override val warningsUnavailable = "Could not check official warnings. Warnings may be in force. Check the IMS website."
    override fun noWarnings(checked: String) = "IMS has published no warnings · checked $checked"
    override fun warningsTitle(count: Int) = "IMS warnings across Israel ($count)"
    override fun warningsOutdated(checked: String) = "Could not update. These warnings were checked $checked."
    override fun showAllWarnings(count: Int) = "Show all warnings ($count)"
    override val showFewer = "Show fewer"
    override fun published(time: String) = "published $time"
    override fun warningsFooter(checked: String?) =
        "Warnings cover the whole country; each one names its area. Source: Israel Meteorological Service" +
            (if (checked == null) "." else " · checked $checked.") +
            " IMS is not responsible for how this app shows them and is not a party to their publication."

    override val whereToCheck = "Where should we check the weather?"
    override val searchPlace = "Search for a place"
    override val search = "Search"
    override val searching = "Searching…"
    override val typeTwoLetters = "Type at least two letters"
    override val noResults = "No results"
    override val searchFailed = "The search failed. Check the network connection."
    override val savedCities = "Saved places"
    override val remove = "Remove"
    override val byLocation = "By location"
    override val locationExplanation = "Only approximate location is needed. Coordinates are rounded to about a kilometre before they are sent to the forecast providers."
    override val locating = "Locating…"
    override val useMyLocation = "Use my location"
    override val myLocation = "My location"
    override val locationFailed = "No location was received. You can search for a place instead."
    override val searchCredit = "Search: Open-Meteo. Place data: GeoNames"
    override val back = "Back"

    override val temperature48 = "Temperature over the next 48 hours"
    override val next24ByModel = "Next 24 hours by model"
    override val compareNote = "Data comes through Open-Meteo. Agreement between models does not guarantee accuracy."
    override val lineStyles = listOf("solid", "dashed", "dotted", "dash and dot")
    override val notEnoughData = "Not enough data for a chart."
    override fun highest(value: String) = "High $value"
    override fun lowest(value: String) = "Low $value"
    override fun chartDescription(low: Int, high: Int) = "Temperature chart by model, from $low to $high degrees"
    override fun inHours(count: Int) = "In $count hours"
    override val noData = "No data"
    override fun range(min: String, max: String) = "$min to $max"
    override fun rainTotal(mm: Double) = "Rain: $mm mm"
    override fun daySummary(sky: String, min: String, max: String) = "$sky, $min to $max"
    override fun sunTimes(sunrise: String, sunset: String) = "Sunrise $sunrise · sunset $sunset"
    override fun precipitation(mm: Double, chance: Int?) =
        "Precipitation: $mm mm" + (chance?.let { " · $it% chance" }.orEmpty())
    override val byHour = "By hour"
    override fun feels(value: String) = "Feels $value"
    override fun rainChance(percent: Int) = "$percent% rain"

    override val sourcesTitle = "Sources and settings"
    override val languageTitle = "Language"
    override val reduceMotion = "Reduce background motion"
    override val motionOffBySystem = "Motion is off because of your device settings."
    override val warningsCard = "Warnings"
    override val warningsDisclaimer =
        "Source: Israel Meteorological Service (IMS). IMS is not responsible for how this app shows the data, is not a party to its publication, and does not guarantee its availability. The IMS website has the official text."
    override val toSource = "Visit source"
    override val forecastCredit = "Forecast, models and search"
    override val airCredit = "Air quality and dust"
    override val locationData = "Place data"
    override val shabbatCredit = "Shabbat and holiday times"
    override val fonts = "Fonts"
    override val privacyTitle = "Privacy"
    override fun privacySummary(showsWarnings: Boolean) =
        "The app has no account, ads or analytics. To fetch data, rounded coordinates are sent to Open-Meteo, and for places in Israel also to Hebcal. Search text is sent to Open-Meteo." +
            (if (showsWarnings) " The warnings request carries no location." else "") +
            " As with any browsing, servers see your IP address. Places and forecasts are saved on this device."
    override val privacyLink = "Privacy policy"
    override val privacyPage = "privacy-en.html"
    override val openSourceTitle = "Open source and licences"
    override val apacheComponents = "Components under the Apache License 2.0:"
    override val apacheLink = "Read Apache 2.0"
    override val showFontLicence = "Show the font licence"
    override val hideFontLicence = "Hide the font licence"
    override val bySolvaris = "by Solvaris"
    override val solvarisUrl = "https://solvaris-website.pages.dev/projects/anyweather/"
}
