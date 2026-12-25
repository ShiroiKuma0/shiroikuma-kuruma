package shiroikuma.kuruma

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SkKeyBlocksTest {
    @Test fun `the keys of the Cadillac stand in their blocks`() {
        val blocks = skKeyBlocks(listOf(4, 19, 20, 21, 22, 23, 84, 85, 87, 88, 131, 65537, 65538, SK_VOICE_KEY, 24))
        assertEquals(
            listOf(
                SkKeyBlock.PLAYBACK to listOf(85, 88, 87),
                SkKeyBlock.VOICE to listOf(84, SK_VOICE_KEY),
                SkKeyBlock.KNOB to listOf(23, 21, 22, 19, 20),
                SkKeyBlock.SCREENS to listOf(4, 65537, 65538),
                SkKeyBlock.OTHER to listOf(24),
            ),
            blocks,
        )
    }

    @Test fun `no key stands in two blocks`() {
        val all = SkKeyBlock.entries.flatMap { it.codes }
        assertEquals(all.size, all.toSet().size)
    }

    @Test fun `a task left on F1 is dropped`() {
        val s = SkKeySlots(press = SkKeyTask("a"))
        assertEquals(mapOf(85 to s), skByButton(mapOf(131 to s, 126 to s)))
    }

    @Test fun `what can be held`() {
        assertEquals(true, skCanHold(23, emptyMap()))
        assertEquals(false, skCanHold(85, emptyMap()))
        assertNull(skCanHold(84, emptyMap()))
    }

    @Test fun `the key test finds it out and a proof stays`() {
        var t = skHoldTested(emptyMap(), SkKeySeen(84, 1, false, 1))
        assertEquals(false, skCanHold(84, t))
        t = skHoldTested(t, SkKeySeen(84, 700, false, 1))
        t = skHoldTested(t, SkKeySeen(84, 0, false, 1))
        assertEquals(true, skCanHold(84, t))
        assertEquals(true, skCanHold(85, skHoldTested(emptyMap(), SkKeySeen(126, 90, false, 1))))
        assertEquals(true, skCanHold(24, skHoldTested(emptyMap(), SkKeySeen(24, 0, true, 0))))
    }
}
