package shiroikuma.kuruma

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SkKeyTestTest {
    private val R = SkKeyPress.Result.PRESS

    @Test fun `two presses within the time are a double one`() {
        val k = SkKeyPress()
        k.onKey(88, true, false, true, false, true, 1000)
        assertEquals(SkKeyPress.Result.WAIT, k.onKey(88, true, false, false, false, true, 1100))
        k.onKey(88, true, false, true, false, true, 1300)
        assertEquals(SkKeyPress.Result.DOUBLE, k.onKey(88, true, false, false, false, true, 1400))
        assertFalse(k.expired(88))
    }

    @Test fun `one press waits and then ends`() {
        val k = SkKeyPress()
        k.onKey(88, true, false, true, false, true, 1000)
        assertEquals(SkKeyPress.Result.WAIT, k.onKey(88, true, false, false, false, true, 1100))
        assertTrue(k.expired(88))
        assertFalse(k.expired(88))
    }

    @Test fun `without a double task nothing waits`() {
        val k = SkKeyPress()
        k.onKey(88, true, false, true, false, false, 1000)
        assertEquals(R, k.onKey(88, true, false, false, false, false, 1100))
    }

    @Test fun `the test measures a press`() {
        val w = SkKeyWatch()
        assertNull(w.onKey(88, true, false, 1000))
        assertNull(w.onKey(88, true, true, 1600))
        assertEquals(SkKeySeen(88, 1500, true, 2), w.onKey(88, false, false, 2500))
        assertEquals(SkKeySeen(87, 0, false, 0), w.onKey(87, false, false, 3000))
    }

    @Test fun `a key pressed again moves up and is counted`() {
        val a = skKeysSeen(skKeysSeen(skKeysSeen(emptyList(), SkKeySeen(1, 10, false, 1)), SkKeySeen(2, 10, false, 1)), SkKeySeen(1, 30, false, 1))
        assertEquals(listOf(1 to 2, 2 to 1), a.map { it.code to it.count })
        assertEquals(30, a[0].ms)
    }
}
