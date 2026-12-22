package shiroikuma.kuruma

import org.junit.Assert.assertEquals
import org.junit.Test
import shiroikuma.kuruma.SkKeyPress.Result.HOLD
import shiroikuma.kuruma.SkKeyPress.Result.PASS
import shiroikuma.kuruma.SkKeyPress.Result.PRESS
import shiroikuma.kuruma.SkKeyPress.Result.SWALLOW

/** A car key with a task: which events are a press, which a hold, and which stay with the key. */
class SkKeyPressTest {
    private val k = SkKeyPress()
    private fun key(press: Boolean, hold: Boolean, down: Boolean, long: Boolean = false) = k.onKey(7, press, hold, down, long)

    @Test
    fun aKeyWithoutTasksIsNotOurs() {
        assertEquals(PASS, key(false, false, down = true))
        assertEquals(PASS, key(false, false, down = false))
    }

    @Test
    fun aPressFiresOnKeyUp() {
        assertEquals(SWALLOW, key(true, true, down = true))
        assertEquals(PRESS, key(true, true, down = false))
    }

    @Test
    fun aHoldFiresOnceAndSwallowsItsKeyUp() {
        assertEquals(SWALLOW, key(true, true, down = true))
        assertEquals(HOLD, key(true, true, down = true, long = true))
        assertEquals(SWALLOW, key(true, true, down = true, long = true))
        assertEquals(SWALLOW, key(true, true, down = false, long = true))
        // The next press is a press again.
        assertEquals(SWALLOW, key(true, true, down = true))
        assertEquals(PRESS, key(true, true, down = false))
    }

    @Test
    fun aHoldReportedOnlyOnKeyUpFires() {
        assertEquals(SWALLOW, key(true, true, down = true))
        assertEquals(HOLD, key(true, true, down = false, long = true))
    }

    @Test
    fun aHoldWhoseKeyUpCarriesNoFlagIsNotAPress() {
        key(true, true, down = true)
        assertEquals(HOLD, key(true, true, down = true, long = true))
        assertEquals(SWALLOW, key(true, true, down = false))
    }

    @Test
    fun withOnlyAPressTaskAHoldStaysWithTheKey() {
        assertEquals(SWALLOW, key(true, false, down = true))
        assertEquals(PASS, key(true, false, down = true, long = true))
        assertEquals(PASS, key(true, false, down = false, long = true))
    }

    @Test
    fun withOnlyAHoldTaskAPressStaysWithTheKey() {
        assertEquals(PASS, key(false, true, down = true))
        assertEquals(PASS, key(false, true, down = false))
        assertEquals(PASS, key(false, true, down = true))
        assertEquals(HOLD, key(false, true, down = true, long = true))
        assertEquals(SWALLOW, key(false, true, down = false, long = true))
    }
}
