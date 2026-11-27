package app.anyweather

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GeocodingTest {
    @Test
    fun parsesHebrewResultAndIgnoresUnknownFields() {
        val body = """{"results":[{"id":294801,"name":"חיפה","latitude":32.81303,
            "longitude":34.99928,"elevation":101.0,"country":"ישראל","admin1":"מחוז חיפה"}],
            "generationtime_ms":0.14}"""

        val place = parsePlaces(body).single()

        assertEquals("חיפה", place.name)
        assertEquals("ישראל", place.country)
    }

    @Test
    fun missingResultsMeansEmptyList() {
        assertTrue(parsePlaces("""{"generationtime_ms":0.1}""").isEmpty())
    }
}
