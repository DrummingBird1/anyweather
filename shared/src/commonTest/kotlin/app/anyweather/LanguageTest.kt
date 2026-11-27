package app.anyweather

import app.anyweather.domain.Agreement
import app.anyweather.domain.City
import app.anyweather.domain.SkyKind
import app.anyweather.domain.TipKind
import app.anyweather.domain.WarningLevel
import app.anyweather.domain.dayLabel
import app.anyweather.i18n.EnglishTexts
import app.anyweather.i18n.HebrewTexts
import app.anyweather.i18n.Language
import app.anyweather.i18n.Texts
import app.anyweather.ui.displayName
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** A sample of what each language produces, including every text that depends on a value. */
private fun sample(t: Texts): List<String> = buildList {
    add(t.today)
    addAll(t.weekdays)
    SkyKind.entries.forEach { add(t.sky(it)) }
    Agreement.entries.forEach { add(t.agreement(it)) }
    TipKind.entries.forEach { add(t.tipTitle(it)) }
    WarningLevel.entries.forEach { add(t.warningLevel(it)) }
    for (wet in listOf(0, 1, 2, 4)) add(t.rainAgreement(wet, 4))
    for (seconds in listOf(0L, 600L, 4000L, 20_000L, 90_000L)) add(t.age(seconds))
    for (value in listOf(10, 30, 50, 70, 90, 200)) add(t.aqiWord(value))
    for (today in listOf(true, false)) {
        add(t.laundryRain(today))
        add(t.laundryGood(today))
        add(t.laundrySlow(today))
    }
    addAll(t.lineStyles)
    add(t.takeUmbrella(t.tomorrowAt("07:00")))
    add(t.goodHour("07:00"))
    add(t.feelsAndRange("1", "2", "3"))
    add(t.precipitation(1.0, 20))
    add(t.privacySummary(true))
    add(t.warningsFooter("10:00"))
    add(t.noWarnings("10:00"))
    add(t.warningsOutdated("10:00"))
    add(t.clothingCold + t.cautionDust + t.warningsUnavailable + t.warningsDisclaimer + t.locationExplanation)
}

private val HEBREW_LETTER = Regex("[\u0590-\u05FF]")

class LanguageTest {
    @Test
    fun englishHasNoHebrewLeftInIt() {
        sample(EnglishTexts).forEach { assertFalse(HEBREW_LETTER.containsMatchIn(it), it) }
    }

    @Test
    fun deviceLanguageDecidesUntilSomeoneChooses() {
        assertEquals(Language.HEBREW, Language.resolve(null, "he-IL"))
        assertEquals(Language.HEBREW, Language.resolve(null, "iw_IL"))
        assertEquals(Language.ENGLISH, Language.resolve(null, "en-IL"))
        assertEquals(Language.ENGLISH, Language.resolve(null, "ru"))
        assertEquals(Language.HEBREW, Language.resolve("he", "en-US"))
        assertEquals(Language.ENGLISH, Language.resolve("en", "he-IL"))
        assertEquals(Language.ENGLISH, Language.resolve("broken", "en-US"))
    }

    @Test
    fun daysAndTheLocationEntryFollowTheLanguage() {
        assertEquals("Today", dayLabel("2026-11-27", "2026-11-27", EnglishTexts))
        assertEquals("Sun", dayLabel("2026-11-29", "2026-11-27", EnglishTexts))
        val mine = City(HebrewTexts.myLocation, "", 32.0, 34.8)
        assertEquals("My location", mine.displayName(EnglishTexts))
        assertEquals("חיפה", City("חיפה", "ישראל", 32.8, 35.0).displayName(EnglishTexts))
    }
}
