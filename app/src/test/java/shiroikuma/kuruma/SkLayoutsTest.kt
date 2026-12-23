package shiroikuma.kuruma

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SkLayoutsTest {
    private fun layouts(vararg ids: String, active: String = ids[0]) = SkLayouts(true, false, active, ids.map { SkLayout(it, it.uppercase()) }).normalized()
    private fun SkLayouts.ids() = items.map { it.id }

    @Test fun `there is always a layout, and the first is named 一`() {
        val l = SkLayouts(true, false, "gone", emptyList()).normalized()
        assertEquals("一", l.items.single().name)
        assertEquals(l.items.single().id, l.active)
    }

    @Test fun `layouts survive storing`() {
        val one = SkLayout("a", "一", "p1.jpg", kanji = false, kanjiForm = SK_KANJI_THIN_B, face = "some-face", dash = SkDashboard(clock = true, form = 3))
        val l = SkLayouts(true, false, "b", listOf(one, SkLayout("b", "夜"))).normalized()
        assertEquals(l, SkDash.decodeLayouts(SkDash.encodeLayouts(l)))
    }

    @Test fun `a file is not trusted`() {
        val l = SkDash.decodeLayouts("""{"active":"x","items":[{"id":"../a"},{"id":"a","name":"  ","picture":"../../etc/x","kanji_form":99},{"id":"a","name":"twice"}]}""")!!
        assertEquals(listOf("a"), l.ids())
        assertEquals("一", l.items[0].name)
        assertEquals("", l.items[0].picture)
        assertEquals(SK_KANJI_FORMS - 1, l.items[0].kanjiForm)
        assertEquals("a", l.active)
        assertNull(SkDash.decodeLayouts("{}"))
        assertNull(SkDash.decodeLayouts(null))
    }

    @Test fun `a layout moves in the list`() {
        assertEquals(listOf("b", "c", "a"), layouts("a", "b", "c").moved(0, 2).ids())
        assertEquals(listOf("a", "b"), layouts("a", "b").moved(0, 5).ids())
    }

    @Test fun `deleting the one in use gives its place to the next`() {
        assertEquals("c", layouts("a", "b", "c", active = "b").without("b").active)
        assertEquals("b", layouts("a", "b", "c", active = "c").without("c").active)
        assertEquals("a", layouts("a", "b").without("b").active)
        assertEquals(listOf("a"), layouts("a").without("a").ids())
    }

    @Test fun `the bar leaves home only where a card leads on`() {
        assertTrue(skBarLeavesHome(false, true, true, listOf("map", "clock")))
        assertTrue(skBarLeavesHome(false, true, true, listOf("media")))
        assertFalse(skBarLeavesHome(false, true, true, listOf("clock", "weather")))
        assertFalse(skBarLeavesHome(true, true, true, listOf("map")))
        assertFalse(skBarLeavesHome(false, false, true, listOf("map")))
        assertFalse(skBarLeavesHome(false, true, false, listOf("map")))
    }

    @Test fun `the like button is told from its id or icon`() {
        assertTrue(skIsLike("app.simple.felicity.TOGGLE_FAVORITE", "ic_favorite_border"))
        assertTrue(skIsLike("like", ""))
        assertTrue(skIsLike("x", "media3_icon_heart_filled"))
        assertFalse(skIsLike("dislike", ""))
        assertFalse(skIsLike("SHUFFLE", "ic_shuffle"))
    }

    @Test fun `liked is told from the icon or the label`() {
        assertFalse(skIsLiked("Add to Favorites", "ic_favorite_border"))
        assertTrue(skIsLiked("Remove from Favorites", "ic_favorite"))
        assertFalse(skIsLiked("Like", "media3_icon_heart_unfilled"))
        assertTrue(skIsLiked("Like", "media3_icon_heart_filled"))
        assertFalse(skIsLiked("Like", "baseline_favorite_border_24"))
        assertTrue(skIsLiked("Liked", "baseline_favorite_24"))
        assertTrue(skIsLiked("高評価済み", ""))
        assertFalse(skIsLiked("高評価", ""))
    }

    @Test fun `the thin minutes break before 分 or before the last two`() {
        assertEquals(listOf("四十", "五分"), skKanjiMinuteLines("四十五分"))
        assertEquals(listOf("二十", "分"), skKanjiMinuteLines("二十分").let { if (it.size == 2) it else error("$it") })
        assertEquals(listOf("五分"), skKanjiMinuteLines("五分"))
    }
}
