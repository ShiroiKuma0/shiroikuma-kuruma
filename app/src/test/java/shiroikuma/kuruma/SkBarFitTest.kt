package shiroikuma.kuruma

import org.junit.Assert.assertEquals
import org.junit.Test

class SkBarFitTest {
    @Test fun `an item that fits keeps its size, a wider one shrinks to the bar, none grows`() {
        assertEquals(1f, skBarFitScale(40, 52), 0f)
        assertEquals(1f, skBarFitScale(52, 52), 0f)
        assertEquals(0.8f, skBarFitScale(65, 52), 0.0001f)
        assertEquals(1f, skBarFitScale(0, 52), 0f)
        assertEquals(1f, skBarFitScale(65, 0), 0f)
    }
}
