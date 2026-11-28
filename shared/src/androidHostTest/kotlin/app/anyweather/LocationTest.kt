package app.anyweather

import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private val HERE = Coordinates(32.08, 34.78)
private val EARLIER = Coordinates(31.77, 35.21)
private const val WAIT = 50L

class LocationTest {
    @Test
    fun movesOnWhenASourceAnswersNothingOrNeverAnswers() = runBlocking {
        val asked = mutableListOf<String>()
        val found = firstPosition(
            listOf("empty", "silent", "good", "unused"),
            WAIT,
            fresh = {
                asked += it
                when (it) {
                    "silent" -> awaitCancellation()
                    "good" -> HERE
                    else -> null
                }
            },
            saved = { EARLIER },
        )

        assertEquals(HERE, found)
        assertEquals(listOf("empty", "silent", "good"), asked)
    }

    @Test
    fun usesASavedPositionOnlyAfterEverySourceWasAsked() = runBlocking {
        val log = mutableListOf<String>()
        val found = firstPosition(
            listOf("a", "b"),
            WAIT,
            fresh = { log += "fresh $it"; null },
            saved = { log += "saved $it"; if (it == "b") EARLIER else null },
        )

        assertEquals(EARLIER, found)
        assertEquals(listOf("fresh a", "fresh b", "saved a", "saved b"), log)
    }

    @Test
    fun nothingAnywhereMeansNoPosition() = runBlocking {
        assertNull(firstPosition(listOf("a"), WAIT, fresh = { null }, saved = { null }))
        assertNull(firstPosition(emptyList<String>(), WAIT, fresh = { HERE }, saved = { HERE }))
    }
}
