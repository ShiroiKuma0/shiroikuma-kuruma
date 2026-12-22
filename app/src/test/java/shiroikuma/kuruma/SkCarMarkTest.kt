package shiroikuma.kuruma

import org.junit.Assert.assertEquals
import org.junit.Test

class SkCarMarkTest {
    @Test fun `the limit is 600 s when not given, and never more than an hour`() {
        assertEquals(600, skMarkLimit(null))
        assertEquals(600, skMarkLimit(0))
        assertEquals(600, skMarkLimit(-5))
        assertEquals(30, skMarkLimit(30))
        assertEquals(3600, skMarkLimit(3600))
        assertEquals(3600, skMarkLimit(86400))
    }
}
