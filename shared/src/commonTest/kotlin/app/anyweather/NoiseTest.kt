package app.anyweather

import app.anyweather.ui.noise
import kotlin.test.Test
import kotlin.test.assertTrue

class NoiseTest {
    @Test
    fun staysInRangeAndDoesNotLineParticlesUp() {
        val values = (0 until 200).map { noise(it, 1) }
        assertTrue(values.all { it >= 0f && it < 1f })
        // A linear generator has almost constant steps; a hash has many different ones.
        val steps = values.zipWithNext { a, b -> ((b - a).mod(1f) * 50).toInt() }.toSet()
        assertTrue(steps.size > 25)
    }
}
