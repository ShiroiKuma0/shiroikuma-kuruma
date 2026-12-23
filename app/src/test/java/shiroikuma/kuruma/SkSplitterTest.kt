package shiroikuma.kuruma

import org.junit.Assert.assertEquals
import org.junit.Test

class SkSplitterTest {
    @Test fun aDragIsRememberedAsAShareOfTheScreen() {
        assertEquals(40, skPreviewShare(800, 1200, 2000))
        assertEquals(SK_PREVIEW_MIN, skPreviewShare(20, 1200, 2000))
    }

    @Test fun draggedToTheEndOfTheContentItShowsAllOfIt() {
        assertEquals(SK_PREVIEW_MAX, skPreviewShare(700, 700, 2000))
        assertEquals(SK_PREVIEW_MAX, skPreviewShare(1900, 2500, 2000))
    }

    @Test fun storedHeightsAreRead() {
        assertEquals(mapOf("dashboard" to 64, "car" to SK_PREVIEW_MAX), skPreviewHeights("dashboard:64,car:99,,x:y,:5"))
        assertEquals(emptyMap<String, Int>(), skPreviewHeights(""))
    }
}
