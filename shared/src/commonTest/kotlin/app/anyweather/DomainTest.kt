package app.anyweather

import app.anyweather.data.candleMinutes
import app.anyweather.data.coarse
import app.anyweather.data.parseModels
import app.anyweather.data.parseShabbat
import app.anyweather.data.parseWeather
import app.anyweather.data.showsShabbat
import app.anyweather.domain.Agreement
import app.anyweather.domain.Air
import app.anyweather.domain.Current
import app.anyweather.domain.Hour
import app.anyweather.domain.ModelForecast
import app.anyweather.domain.ModelSeries
import app.anyweather.domain.SkyKind
import app.anyweather.domain.SkyPhase
import app.anyweather.domain.TipKind
import app.anyweather.domain.Weather
import app.anyweather.domain.confidence
import app.anyweather.domain.dailyAdvice
import app.anyweather.domain.dayOfWeek
import app.anyweather.domain.localIso
import app.anyweather.domain.skyKind
import app.anyweather.domain.skyPhase
import app.anyweather.i18n.HebrewTexts
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val NOW = "2026-11-27T08:20"

private fun at(h: Int) = "2026-11-27T${h.toString().padStart(2, '0')}:00"

private fun hour(h: Int, feels: Double = 20.0, precip: Double = 0.0, uv: Double = 2.0) = Hour(
    time = at(h), temp = feels, feels = feels, humidity = 50, precip = precip,
    precipProbability = null, code = 0, isDay = h in 6..16, wind = 5.0, uv = uv,
)

private fun weather(hours: List<Hour>) =
    Weather(7200, "Asia/Jerusalem", Current(20.0, 20.0, 50, 0, true, 5.0), hours, emptyList())

/** Each pair is one model: total rain in mm and a constant temperature. */
private fun models(vararg rainAndTemp: Pair<Double, Double>) = ModelForecast(
    times = (0..23).map(::at),
    models = rainAndTemp.mapIndexed { i, (rain, temp) ->
        ModelSeries("m$i", List(24) { temp }, List(24) { h -> if (h == 12) rain else 0.0 })
    },
)

private fun level(forecast: ModelForecast) = confidence(forecast, "2026-11-27T00:10", HebrewTexts)?.level

class DomainTest {
    @Test
    fun localTimeCrossesDayMonthAndYear() {
        assertEquals("1970-01-01T00:00", localIso(0, 0))
        // 2026-12-31T23:30Z is already next year two hours to the east.
        assertEquals("2027-01-01T01:30", localIso(1_798_759_800, 7200))
        assertEquals("2024-02-29T12:00", localIso(1_709_208_000, 0))
    }

    @Test
    fun weekdayStartsAtSunday() {
        assertEquals(5, dayOfWeek("2026-11-27")) // Friday
        assertEquals(0, dayOfWeek("2026-11-29")) // Sunday
    }

    @Test
    fun skyFollowsCodeAndSun() {
        assertEquals(SkyKind.RAIN, skyKind(63))
        assertEquals(SkyKind.STORM, skyKind(95))
        assertEquals(SkyPhase.DAWN, skyPhase(at(6), "2026-11-27T06:13", "2026-11-27T16:38"))
        assertEquals(SkyPhase.DAY, skyPhase(at(12), "2026-11-27T06:13", "2026-11-27T16:38"))
        assertEquals(SkyPhase.NIGHT, skyPhase(at(20), "2026-11-27T06:13", "2026-11-27T16:38"))
    }

    @Test
    fun agreementLevels() {
        assertEquals(Agreement.HIGH, level(models(0.0 to 20.0, 0.0 to 21.0, 0.0 to 20.5)))
        assertEquals(Agreement.LOW, level(models(3.0 to 20.0, 0.0 to 20.0)))
        assertEquals(Agreement.MEDIUM, level(models(3.0 to 20.0, 3.0 to 20.0, 3.0 to 20.0, 0.0 to 20.0)))
        assertEquals(Agreement.LOW, level(models(0.0 to 15.0, 0.0 to 22.0)))
        assertNull(level(models(0.0 to 20.0)))
    }

    @Test
    fun adviceWarnsAboutRainColdAndLaundry() {
        val hours = (8..22).map { hour(it, feels = 12.0, precip = if (it == 11) 1.5 else 0.0) }
        val advice = assertNotNull(dailyAdvice(weather(hours), null, NOW, HebrewTexts))
        val text = advice.tips.associate { it.kind to it.text }

        assertEquals("כדאי לקחת מעיל", text[TipKind.CLOTHING])
        assertTrue("11:00" in text.getValue(TipKind.UMBRELLA))
        assertTrue("לא מומלץ" in text.getValue(TipKind.LAUNDRY))
        assertTrue(advice.cautions.isEmpty())
    }

    @Test
    fun adviceSkipsHotAndDustyHoursAndRaisesCautions() {
        // From 14:00 the air is comfortable, but 14:00 and 15:00 are dusty and 17:00 onwards is dark.
        val hours = (8..22).map { hour(it, feels = if (it < 14) 35.0 else 22.0, uv = if (it == 12) 9.0 else 1.0) }
        val dusty = Air(null, null, 40.0, null, mapOf(at(14) to 400.0, at(15) to 400.0))
        val advice = assertNotNull(dailyAdvice(weather(hours), dusty, NOW, HebrewTexts))

        assertTrue("16:00" in advice.tips.single { it.kind == TipKind.OUTDOOR }.text)
        assertEquals(3, advice.cautions.size)
    }

    @Test
    fun parsesForecastAndSkipsHoursWithNulls() {
        val body = """{"utc_offset_seconds":7200,"timezone":"Asia/Jerusalem",
          "current":{"time":"2026-11-27T21:00","temperature_2m":18.7,"apparent_temperature":17.6,
            "relative_humidity_2m":43,"weather_code":1,"is_day":0,"wind_speed_10m":0.4},
          "hourly":{"time":["2026-11-27T00:00","2026-11-27T01:00"],"temperature_2m":[16.6,null],
            "apparent_temperature":[15.0,15.0],"relative_humidity_2m":[60,60],"precipitation":[0.0,0.0],
            "precipitation_probability":[null,0],"weather_code":[0,0],"is_day":[0,0],
            "wind_speed_10m":[3.0,3.0],"uv_index":[0.0,0.0]},
          "daily":{"time":["2026-11-27"],"weather_code":[1],"temperature_2m_max":[23.0],
            "temperature_2m_min":[14.0],"precipitation_sum":[0.0],"precipitation_probability_max":[0],
            "sunrise":["2026-11-27T06:13"],"sunset":["2026-11-27T16:38"],"uv_index_max":[4.2]}}"""

        val weather = parseWeather(body)

        assertEquals(1, weather.hours.size)
        assertNull(weather.hours.single().precipProbability)
        assertEquals("2026-11-27T16:38", weather.days.single().sunset)
        assertEquals(false, weather.current.isDay)
    }

    @Test
    fun parsesModelColumnsAndDropsMissingModels() {
        val body = """{"hourly":{"time":["t0","t1"],
          "temperature_2m_ecmwf_ifs025":[1.0,null],"precipitation_ecmwf_ifs025":[0.0,0.2],
          "temperature_2m_gfs_seamless":[null,null],"precipitation_gfs_seamless":[null,null]}}"""

        val forecast = parseModels(body)

        assertEquals(listOf("ECMWF"), forecast.models.map { it.name })
        assertEquals(listOf(1.0, null), forecast.models.single().temps)
    }

    @Test
    fun parsesShabbatTimes() {
        val body = """{"items":[{"category":"candles","date":"2026-11-27T15:55:00+02:00"},
          {"category":"parashat","hebrew":"פרשת וישלח","title":"Parashat Vayishlach","date":"2026-11-28"},
          {"category":"havdalah","date":"2026-11-28T17:16:00+02:00"}]}"""

        val times = parseShabbat(body)

        assertEquals("2026-11-27T15:55", times.candles)
        assertEquals("2026-11-28T17:16", times.havdalah)
        assertEquals("פרשת וישלח", times.parasha)
        assertEquals("Parashat Vayishlach", times.parashaEnglish)
    }

    @Test
    fun shabbatTimesFollowTheTimeZone() {
        assertTrue(showsShabbat("Asia/Jerusalem"))
        assertTrue(showsShabbat("Asia/Hebron"))
        assertFalse(showsShabbat("Asia/Amman"))
        assertFalse(showsShabbat("Europe/London"))
    }

    @Test
    fun locationIsCoarseAndCandleCustomFollowsCity() {
        assertEquals(31.77, coarse(31.771959))
        assertEquals(40, candleMinutes(31.77, 35.21))
        assertEquals(30, candleMinutes(32.81, 35.0))
        assertEquals(18, candleMinutes(32.08, 34.78))
    }
}
