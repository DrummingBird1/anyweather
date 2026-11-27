package app.anyweather

import app.anyweather.data.WarningsSnapshot
import app.anyweather.data.parseWarnings
import app.anyweather.domain.OfficialWarning
import app.anyweather.domain.WarningLevel
import app.anyweather.domain.WarningsState
import app.anyweather.domain.inImsArea
import app.anyweather.domain.warningsState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

private const val MINUTE = 60L

private fun warning(id: String, level: WarningLevel) = OfficialWarning(id, "t", "x", level, null)

private fun snapshot(vararg levels: WarningLevel, stale: Boolean = false) =
    WarningsSnapshot(0, stale, levels.mapIndexed { i, level -> warning("$i", level) })

class WarningsTest {
    @Test
    fun parsesTheWorkerReply() {
        val parsed = parseWarnings(
            """{"fetchedAt":100,"stale":false,"publishedAt":null,"source":{"name":"n"},"warnings":[
            {"id":"a","title":"t","text":"x","level":"orange","publishedAt":"1970-01-01T00:01:00.000Z","link":"l"},
            {"id":"b","title":"t","text":"x","level":"purple","publishedAt":null}]}""",
        )

        assertEquals(listOf(WarningLevel.ORANGE, WarningLevel.UNKNOWN), parsed.warnings.map { it.level })
        assertEquals(60L, parsed.warnings.first().publishedAt)
    }

    @Test
    fun anUnexpectedReplyFailsInsteadOfReadingAsNoWarnings() {
        listOf("", "{}", """{"error":"warnings_unavailable"}""", """{"fetchedAt":1,"stale":false}""", "<html></html>")
            .forEach { body -> assertFails(body) { parseWarnings(body) } }
    }

    @Test
    fun mostUrgentComesFirstAndUnknownRanksAboveYellow() {
        val state = warningsState(
            snapshot(WarningLevel.YELLOW, WarningLevel.UNKNOWN, WarningLevel.RED, WarningLevel.ORANGE),
            failed = false,
            now = MINUTE,
        )

        assertEquals(
            listOf(WarningLevel.RED, WarningLevel.ORANGE, WarningLevel.UNKNOWN, WarningLevel.YELLOW),
            assertIs<WarningsState.Shown>(state).warnings.map { it.level },
        )
    }

    @Test
    fun noWarningsIsClaimedOnlyFromACurrentCheck() {
        val empty = snapshot()

        assertTrue(assertIs<WarningsState.Shown>(warningsState(empty, false, 10 * MINUTE)).warnings.isEmpty())
        assertEquals(WarningsState.Unavailable, warningsState(empty, true, 10 * MINUTE))
        assertEquals(WarningsState.Unavailable, warningsState(snapshot(stale = true), false, MINUTE))
        assertEquals(WarningsState.Loading, warningsState(empty, false, 21 * MINUTE))
        assertEquals(WarningsState.Loading, warningsState(null, false, 0))
        assertEquals(WarningsState.Unavailable, warningsState(null, true, 0))
    }

    @Test
    fun oldWarningsAreMarkedAndEventuallyDropped() {
        val one = snapshot(WarningLevel.YELLOW)

        assertFalse(assertIs<WarningsState.Shown>(warningsState(one, false, 20 * MINUTE)).outdated)
        assertTrue(assertIs<WarningsState.Shown>(warningsState(one, false, 21 * MINUTE)).outdated)
        assertTrue(assertIs<WarningsState.Shown>(warningsState(one, true, MINUTE)).outdated)
        assertEquals(WarningsState.Unavailable, warningsState(one, true, 181 * MINUTE))
    }

    @Test
    fun warningsApplyAroundIsraelOnly() {
        assertTrue(inImsArea(33.21, 35.57)) // Kiryat Shmona
        assertTrue(inImsArea(29.56, 34.95)) // Eilat
        assertTrue(inImsArea(32.10, 35.18)) // Ariel
        assertFalse(inImsArea(51.51, -0.13))
        assertFalse(inImsArea(34.70, 33.04)) // Limassol
    }
}
