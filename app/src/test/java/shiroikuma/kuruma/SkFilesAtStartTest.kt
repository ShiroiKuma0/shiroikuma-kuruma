package shiroikuma.kuruma

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkFilesAtStartTest {
    @Test fun `asked once per start, and not after a turn of the phone`() {
        SkFilesAtStart.created(fresh = false) // a new process, though the screen comes back from a saved state
        assertTrue(SkFilesAtStart.due)
        SkFilesAtStart.done()
        SkFilesAtStart.created(fresh = false)
        assertFalse(SkFilesAtStart.due)
        SkFilesAtStart.created(fresh = true)
        assertTrue(SkFilesAtStart.due)
        SkFilesAtStart.done()
    }
}
