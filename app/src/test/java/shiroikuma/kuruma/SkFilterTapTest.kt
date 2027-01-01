package shiroikuma.kuruma

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SkFilterTapTest {
    @Test fun `a chip held still says what it does, a tapped one switches`() {
        var switched = 0
        val item = SkFilterItem("a", "A", Color.Yellow) { switched++ }
        val head = SkFilterHeadState("test")
        head.tapped(item)
        assertEquals(1, switched); assertNull(head.help)
        head.bounds[head.boundsKey("group", "a")] = Rect(0f, 0f, 10f, 10f)
        head.start("group", "a", Offset(1f, 1f), item, null)
        head.tapped(item)
        assertEquals(1, switched); assertEquals(item, head.help)
        head.tapped(item)
        assertEquals(2, switched)
    }
}
