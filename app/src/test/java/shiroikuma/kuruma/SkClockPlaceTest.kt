package shiroikuma.kuruma

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkClockPlaceTest {
    @Test fun `each place has its own bit, set and cleared without touching the others`() {
        var mask = 0
        SkClockPlace.entries.forEach { assertFalse(skClockHas(mask, it)) }
        mask = skClockSet(mask, SkClockPlace.BAR, true)
        mask = skClockSet(mask, SkClockPlace.FACES, true)
        assertTrue(skClockHas(mask, SkClockPlace.BAR))
        assertFalse(skClockHas(mask, SkClockPlace.CARD))
        assertFalse(skClockHas(mask, SkClockPlace.ARRIVAL))
        assertTrue(skClockHas(mask, SkClockPlace.FACES))
        mask = skClockSet(mask, SkClockPlace.BAR, false)
        assertFalse(skClockHas(mask, SkClockPlace.BAR))
        assertTrue(skClockHas(mask, SkClockPlace.FACES))
    }

    @Test fun `all four places fit the mask, and a foreign bit is dropped`() {
        assertEquals(4, SkClockPlace.entries.size)
        assertEquals(SK_CLOCK_ALL, SkClockPlace.entries.fold(0) { m, p -> skClockSet(m, p, true) })
        assertEquals(1, skClockSet(0x100, SkClockPlace.BAR, true))
    }
}
