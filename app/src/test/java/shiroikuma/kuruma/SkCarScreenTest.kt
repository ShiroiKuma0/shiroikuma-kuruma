package shiroikuma.kuruma

import net.prototux.aare.car.CarKey
import net.prototux.aare.car.KeyInjector
import net.prototux.aare.car.ProjectionLayout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import shiroikuma.kuruma.SkKeyPress.Result

/** What the Cadillac showed on 2026-12-25: its insets, its held keys, its play/pause button. */
class SkCarScreenTest {
    private val cadillac = ProjectionLayout(1920, 1080, 0, 227, 0, 227, 32, 35, 31, 29)

    @Test fun `the whole screen is everything inside the margins`() {
        val l = skWholeScreen(cadillac, true)
        assertEquals(1920 to 626, l.contentWidth to l.contentHeight)
        assertEquals(cadillac.visibleHeight, l.visibleHeight)
        assertEquals(cadillac, skWholeScreen(cadillac, false))
    }

    @Test fun `play and pause are one button`() {
        val a = SkKeyTask("a"); val b = SkKeyTask("b"); val c = SkKeyTask("c")
        assertEquals(85, skKeyButton(126)); assertEquals(85, skKeyButton(127)); assertEquals(88, skKeyButton(88))
        val m = skByButton(mapOf(127 to SkKeySlots(press = b, double = c), 126 to SkKeySlots(press = a), 88 to SkKeySlots(hold = c)))
        assertEquals(mapOf(85 to SkKeySlots(press = a, double = c), 88 to SkKeySlots(hold = c)), m)
    }

    /** A key held as the Cadillac sends it: downs repeated every 50 ms for [ms], then the up. */
    private fun hold(code: Int, ms: Long, hasHold: Boolean, take: (CarKey) -> Unit) {
        var now = 0L
        val tasks = ArrayList<Pair<Long, Runnable>>()
        val injector = KeyInjector(500, object : KeyInjector.Scheduler {
            override fun postDelayed(task: Runnable, delayMs: Long) { tasks += now + delayMs to task }
            override fun cancel(task: Runnable) { tasks.removeAll { it.second === task } }
            override fun uptimeMillis() = now
        }, skHold = { hasHold }) { take(it) }
        while (now < ms) {
            injector.onKey(code, true, 0, false)
            now += 50
            tasks.filter { it.first <= now }.forEach { tasks.remove(it); it.second.run() }
        }
        injector.onKey(code, false, 0, false)
    }

    private fun results(code: Int, ms: Long, press: Boolean, hold: Boolean, double: Boolean = false): List<Result> {
        val k = SkKeyPress(); val out = ArrayList<Result>()
        hold(code, ms, hold) { out += k.onKey(it.code, press, hold, it.down, it.longPress, double, 0, it.repeat > 0, it.code in KeyInjector.FOCUS_KEYS) }
        return out
    }

    @Test fun `back held runs the hold once and no press`() {
        val r = results(4, 1550, press = true, hold = true)
        assertEquals(1, r.count { it == Result.HOLD })
        assertTrue(r.all { it == Result.HOLD || it == Result.SWALLOW })
        // With the hold alone, its release does not go back.
        assertEquals(Result.SWALLOW, results(4, 1550, press = false, hold = true).last())
        assertEquals(Result.PRESS, results(4, 150, press = true, hold = true).last())
    }

    @Test fun `a direction held runs the hold and does not move, a short one moves`() {
        val r = results(21, 2300, press = false, hold = true)
        assertEquals(1, r.count { it == Result.HOLD })
        assertTrue(r.none { it == Result.PASS || it == Result.REPLAY })
        val short = results(21, 200, press = false, hold = true)
        assertEquals(Result.REPLAY, short.last())
        assertTrue(short.dropLast(1).all { it == Result.SWALLOW })
    }

    @Test fun `a direction without a task keeps stepping`() {
        assertTrue(results(21, 2300, press = false, hold = false).all { it == Result.PASS })
    }

    @Test fun `play then pause is a double press`() {
        val k = SkKeyPress()
        fun key(code: Int, down: Boolean, now: Long) = k.onKey(skKeyButton(code), false, false, down, false, true, now)
        key(126, true, 1000)
        assertEquals(Result.WAIT, key(126, false, 1001))
        key(127, true, 1158)
        assertEquals(Result.DOUBLE, key(127, false, 1160))
    }
}
