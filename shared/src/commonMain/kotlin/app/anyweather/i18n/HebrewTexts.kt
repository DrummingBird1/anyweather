package app.anyweather.i18n

import app.anyweather.domain.Agreement
import app.anyweather.domain.SkyKind
import app.anyweather.domain.TipKind
import app.anyweather.domain.WarningLevel

object HebrewTexts : Texts {
    override val language = Language.HEBREW

    override val today = "היום"
    override val weekdays = listOf("יום א׳", "יום ב׳", "יום ג׳", "יום ד׳", "יום ה׳", "יום ו׳", "שבת")
    override fun sky(kind: SkyKind) = when (kind) {
        SkyKind.CLEAR -> "בהיר"
        SkyKind.PARTLY -> "מעונן חלקית"
        SkyKind.CLOUDY -> "מעונן"
        SkyKind.FOG -> "ערפל"
        SkyKind.DRIZZLE -> "טפטוף"
        SkyKind.RAIN -> "גשם"
        SkyKind.SNOW -> "שלג"
        SkyKind.STORM -> "סופת רעמים"
        SkyKind.DUST -> "אובך"
    }

    override fun agreement(level: Agreement) = when (level) {
        Agreement.LOW -> "נמוכה"
        Agreement.MEDIUM -> "בינונית"
        Agreement.HIGH -> "גבוהה"
    }
    override fun rainAgreement(wet: Int, total: Int) = when (wet) {
        0 -> "אף אחד מ־$total המודלים לא צופה גשם משמעותי ביממה הקרובה"
        total -> "כל $total המודלים צופים גשם ביממה הקרובה"
        else -> "$wet מתוך $total מודלים צופים גשם ביממה הקרובה"
    }
    override fun temperatureSpread(spread: String) = "פער בין המודלים בטמפרטורה המרבית: $spread"

    override fun tipTitle(kind: TipKind) = when (kind) {
        TipKind.CLOTHING -> "לבוש"
        TipKind.UMBRELLA -> "מטרייה"
        TipKind.OUTDOOR -> "הליכה או ריצה"
        TipKind.LAUNDRY -> "כביסה בחוץ"
    }
    override val clothingCold = "קר: מעיל חם ושכבות"
    override val clothingCoat = "כדאי לקחת מעיל"
    override val clothingLayer = "שכבה נוספת תעזור"
    override val clothingLight = "לבוש קל מספיק"
    override val clothingHot = "לבוש קל ומאוורר, ומים"
    override val noRain = "לא צפוי גשם ב־12 השעות הקרובות"
    override fun takeUmbrella(time: String) = "כדאי לקחת. גשם צפוי סביב $time"
    override fun tomorrowAt(clock: String) = "מחר ב־$clock"
    override fun goodHour(time: String) = "שעה נוחה: $time"
    override val noGoodHour = "לא נמצאה שעה נוחה ביממה הקרובה"
    private fun dayWord(isToday: Boolean) = if (isToday) "היום" else "מחר"
    override fun laundryRain(isToday: Boolean) = "${dayWord(isToday)} לא מומלץ: צפוי גשם"
    override fun laundryGood(isToday: Boolean) = "${dayWord(isToday)} אפשר לתלות בחוץ"
    override fun laundrySlow(isToday: Boolean) = "${dayWord(isToday)} תתייבש לאט"
    override val cautionHeat = "חום כבד: כדאי לשתות הרבה ולהימנע ממאמץ בשעות החמות"
    override val cautionDust = "אבק באוויר: לקבוצות רגישות כדאי לצמצם פעילות בחוץ"
    override val cautionUv = "קרינת UV גבוהה מאוד: צל, כובע וקרם הגנה"

    override val loadingForecast = "טוען תחזית…"
    override val loadFailed = "לא הצלחנו לטעון תחזית. כדאי לבדוק את החיבור לרשת."
    override val retry = "ניסיון נוסף"
    override val chooseOtherCity = "בחירת עיר אחרת"
    override val updating = "מעדכן…"
    override fun age(seconds: Long) = when {
        seconds < 120 -> "עודכן עכשיו"
        seconds < 3600 -> "עודכן לפני ${seconds / 60} דקות"
        seconds < 7200 -> "עודכן לפני שעה"
        seconds < 86_400 -> "עודכן לפני ${seconds / 3600} שעות"
        else -> "התחזית השמורה ישנה מיממה"
    }
    override val changeCity = "החלפת עיר"
    override val cities = "ערים"
    override val refresh = "רענון"
    override val offlineForecast = "אין חיבור למקור התחזית. מוצגת התחזית השמורה האחרונה."
    override fun feelsAndRange(feels: String, min: String?, max: String?) =
        "מרגיש כמו $feels" + if (min != null && max != null) " · בין $min ל־$max" else ""
    override val yourDay = "היום שלך"
    override val next48Hours = "48 השעות הקרובות"
    override val now = "עכשיו"
    override fun confidenceTitle(level: String) = "ודאות: $level"
    override val compareTitle = "השוואת תחזיות"
    override val agreementNote = "מדד של הסכמה בין מודלים, לא הבטחה לדיוק."
    override val fullComparison = "להשוואה המלאה"
    override val comparisonUnavailable = "נתוני ההשוואה בין המודלים לא זמינים כרגע."
    override fun comingDays(count: Int) = "$count הימים הקרובים"
    override val details = "פירוט"
    override val airTitle = "אוויר וקרינה"
    override val europeanAqi = "מדד איכות אוויר (אירופי)"
    override val microgramsUnit = "מק״ג/מ״ק"
    override val dust = "אבק"
    override val uvMaxToday = "UV מרבי היום"
    override val humidity = "לחות"
    override val wind = "רוח"
    override val windUnit = "קמ״ש"
    override val airNote = "נתוני מודל (CAMS), לא תחנות מדידה."
    override fun aqiWord(value: Int) = when {
        value <= 20 -> "טוב"
        value <= 40 -> "סביר"
        value <= 60 -> "בינוני"
        value <= 80 -> "ירוד"
        value <= 100 -> "גרוע"
        else -> "גרוע מאוד"
    }
    override val shabbatTitle = "שבת וחג"
    override fun candles(day: String) = "הדלקת נרות · $day"
    override fun havdalah(day: String) = "יציאה · $day"
    override val shabbatNote = "זמנים מחושבים (Hebcal). לפי מנהג המקום כדאי לוודא בלוח מקומי."
    override val warningsAbroad = "אזהרות רשמיות מוצגות לישראל בלבד. במקומות אחרים כדאי להתעדכן בשירות המטאורולוגי המקומי."
    override val warningsMissing = "האפליקציה עדיין לא מציגה אזהרות רשמיות. לאזהרות יש להתעדכן בשירות המטאורולוגי."
    override val aboutLink = "מקורות, קרדיטים והגדרות"

    override fun warningLevel(level: WarningLevel) = when (level) {
        WarningLevel.RED -> "אזהרה אדומה"
        WarningLevel.ORANGE -> "אזהרה כתומה"
        WarningLevel.UNKNOWN -> "הודעת אזהרה"
        WarningLevel.YELLOW -> "אזהרה צהובה"
    }
    override val imsWarningsUrl = "https://www.ims.gov.il/he/IMSWarnings"
    override val warningsLink = "לאזהרות באתר השמ״ט"
    override val imsSiteLink = "לאתר השמ״ט"
    override val checkingWarnings = "בודקים אזהרות של השמ״ט…"
    override val warningsUnavailable = "לא הצלחנו לבדוק אזהרות רשמיות. ייתכן שיש אזהרות בתוקף. כדאי להתעדכן באתר השמ״ט."
    override fun noWarnings(checked: String) = "השמ״ט לא פרסם אזהרות · נבדק ב־$checked"
    override fun warningsTitle(count: Int) = "אזהרות השמ״ט בארץ ($count)"
    override fun warningsOutdated(checked: String) = "לא הצלחנו לעדכן. מוצגות אזהרות שנבדקו ב־$checked."
    override fun showAllWarnings(count: Int) = "להצגת כל האזהרות ($count)"
    override val showFewer = "להציג פחות"
    override fun published(time: String) = "פורסם $time"
    override fun warningsFooter(checked: String?) =
        "האזהרות מכל הארץ, והאזור מצוין בנוסח. מקור: השירות המטאורולוגי הישראלי" +
            (if (checked == null) "." else " · נבדק ב־$checked.") +
            " השמ״ט לא אחראי לאופן ההצגה באפליקציה ואינו צד לפרסום."

    override val whereToCheck = "איפה נבדוק את מזג האוויר?"
    override val searchPlace = "חיפוש יישוב"
    override val search = "חיפוש"
    override val searching = "מחפש…"
    override val typeTwoLetters = "יש להקליד לפחות שתי אותיות"
    override val noResults = "לא נמצאו תוצאות"
    override val searchFailed = "החיפוש נכשל. כדאי לבדוק את החיבור לרשת."
    override val savedCities = "ערים שמורות"
    override val remove = "הסרה"
    override val byLocation = "לפי מיקום"
    override val locationExplanation = "נדרש מיקום מקורב בלבד. הקואורדינטות מעוגלות לכקילומטר לפני שהן נשלחות לספקי התחזית."
    override val locating = "מאתר…"
    override val useMyLocation = "להשתמש במיקום שלי"
    override val myLocation = "המיקום שלי"
    override val locationFailed = "לא התקבל מיקום. אפשר לחפש יישוב ידנית."
    override val searchCredit = "חיפוש: Open-Meteo. נתוני מיקום: GeoNames"
    override val back = "חזרה"

    override val temperature48 = "טמפרטורה ב־48 השעות הקרובות"
    override val next24ByModel = "24 השעות הקרובות לפי מודל"
    override val compareNote = "הנתונים מגיעים דרך Open-Meteo. הסכמה בין מודלים אינה מבטיחה דיוק."
    override val lineStyles = listOf("קו רציף", "מקווקו", "מנוקד", "קו ונקודה")
    override val notEnoughData = "אין מספיק נתונים לגרף."
    override fun highest(value: String) = "מרבי $value"
    override fun lowest(value: String) = "מזערי $value"
    override fun chartDescription(low: Int, high: Int) = "גרף טמפרטורה לפי מודל, בין $low ל־$high מעלות"
    override fun inHours(count: Int) = "בעוד $count שעות"
    override val noData = "אין נתונים"
    override fun range(min: String, max: String) = "$min עד $max"
    override fun rainTotal(mm: Double) = "גשם: $mm מ״מ"
    override fun daySummary(sky: String, min: String, max: String) = "$sky, בין $min ל־$max"
    override fun sunTimes(sunrise: String, sunset: String) = "זריחה $sunrise · שקיעה $sunset"
    override fun precipitation(mm: Double, chance: Int?) =
        "משקעים: $mm מ״מ" + (chance?.let { " · סיכוי $it%" }.orEmpty())
    override val byHour = "לפי שעה"
    override fun feels(value: String) = "מרגיש $value"
    override fun rainChance(percent: Int) = "$percent% גשם"

    override val sourcesTitle = "מקורות והגדרות"
    override val languageTitle = "שפה"
    override val reduceMotion = "הפחתת תנועה ברקע"
    override val motionOffBySystem = "התנועה כבויה לפי הגדרות המכשיר."
    override val warningsCard = "אזהרות"
    override val warningsDisclaimer =
        "מקור: השירות המטאורולוגי הישראלי. השמ״ט לא אחראי לאופן ההצגה באפליקציה, אינו צד לפרסום ולא מתחייב לזמינות הנתונים. הנוסח הקובע הוא באתר השמ״ט."
    override val toSource = "לאתר המקור"
    override val forecastCredit = "תחזית, מודלים וחיפוש"
    override val airCredit = "איכות אוויר ואבק"
    override val locationData = "נתוני מיקום"
    override val shabbatCredit = "זמני שבת וחג"
    override val fonts = "גופנים"
    override val privacyTitle = "פרטיות"
    override fun privacySummary(showsWarnings: Boolean) =
        "אין באפליקציה חשבון, פרסומות או כלי מדידה. כדי להביא נתונים, קואורדינטות מעוגלות נשלחות ל־Open-Meteo, ובמקומות בישראל גם ל־Hebcal. טקסט החיפוש נשלח ל־Open-Meteo." +
            (if (showsWarnings) " בקשת האזהרות לא כוללת מיקום." else "") +
            " כמו בכל גלישה, השרתים רואים את כתובת ה־IP. ערים ותחזיות נשמרות במכשיר."
    override val privacyLink = "למדיניות הפרטיות"
    override val privacyPage = "privacy.html"
    override val openSourceTitle = "קוד פתוח ורישיונות"
    override val apacheComponents = "רכיבים ברישיון Apache 2.0:"
    override val apacheLink = "לנוסח Apache 2.0"
    override val showFontLicence = "לנוסח רישיון הגופנים"
    override val hideFontLicence = "להסתיר את רישיון הגופנים"
    override val bySolvaris = "by Solvaris"
    override val solvarisUrl = "https://solvaris-website.pages.dev/he/projects/anyweather/"
}
