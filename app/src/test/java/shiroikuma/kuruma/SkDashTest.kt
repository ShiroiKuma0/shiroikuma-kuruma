package shiroikuma.kuruma

import net.prototux.aare.ui.car.DashNode
import net.prototux.aare.ui.car.SplitAxis
import net.prototux.aare.ui.car.layoutGeometry
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SkDashTest {
    private val all: (String) -> Boolean = { true }

    @Test fun `the first arrangement is the map and beside it music above the clock`() {
        val tree = SkDashboard().tree(all) as DashNode.Split
        assertEquals(SplitAxis.HORIZONTAL, tree.axis)
        assertEquals(listOf(84f, 16f), tree.weights)
        assertEquals("map", (tree.children[0] as DashNode.Leaf).cardId)
        val side = tree.children[1] as DashNode.Split
        assertEquals(SplitAxis.VERTICAL, side.axis)
        assertEquals(listOf("media", "clock"), side.children.map { (it as DashNode.Leaf).cardId })
        assertEquals(listOf(60f, 40f), side.weights)
    }

    @Test fun `off gives upstream's layout`() = assertNull(SkDashboard(on = false).tree(all))

    @Test fun `a card with nothing to show gives its height to the others`() {
        val tree = SkDashboard().tree { it != "media" } as DashNode.Split
        assertEquals("clock", (tree.children[1] as DashNode.Leaf).cardId)
    }

    @Test fun `an empty column closes`() {
        assertEquals("map", (SkDashboard().tree { it == "map" } as DashNode.Leaf).cardId)
        assertNull(SkDashboard().tree { false })
    }

    @Test fun `any column takes any width`() {
        val d = SkDashboard(columns = listOf(
            SkDashColumn(12, listOf(SkDashCard("clock", SK_DASH_REST))),
            SkDashColumn(SK_DASH_REST, listOf(SkDashCard("map", SK_DASH_REST))),
            SkDashColumn(20, listOf(SkDashCard("media", SK_DASH_REST))),
        )).normalized()
        val leaves = layoutGeometry(d.tree(all)!!, 1000f, 400f, 0f).leaves
        assertEquals(listOf("clock", "map", "media"), leaves.map { it.leaf.cardId })
        assertEquals(listOf(120f, 680f, 200f), leaves.map { it.rect.width })
    }

    @Test fun `exactly one entry takes the rest`() {
        val none = SkDashboard(columns = listOf(SkDashColumn(30, listOf(SkDashCard("map", 50), SkDashCard("media", 40))), SkDashColumn(30, listOf(SkDashCard("clock", 10))))).normalized()
        assertEquals(listOf(30, SK_DASH_REST), none.columns.map { it.width })
        assertEquals(listOf(50, SK_DASH_REST), none.columns[0].cards.map { it.height })
        val two = SkDashboard(columns = listOf(SkDashColumn(0, listOf(SkDashCard("map", 0))), SkDashColumn(0, listOf(SkDashCard("clock", 0))))).normalized()
        assertEquals(1, two.columns.count { it.width == SK_DASH_REST })
    }

    @Test fun `columns that ask for more than the screen still leave the rest a strip`() {
        assertEquals(SK_DASH_MIN.toFloat(), skDashShare(listOf(90, 90, SK_DASH_REST), 2))
    }

    @Test fun `the same card twice has two slots`() {
        val d = SkDashboard(columns = listOf(SkDashColumn(0, listOf(SkDashCard("clock", 40), SkDashCard("clock", 0)))))
        assertEquals(listOf("clock", "clock#2"), ((d.tree(all) as DashNode.Split).children).map { (it as DashNode.Leaf).id })
    }

    @Test fun `a column without cards is dropped and nothing left gives the first arrangement`() {
        assertEquals(SkDashboard().columns, SkDashboard(columns = listOf(SkDashColumn(0, emptyList()))).normalized().columns)
    }

    @Test fun `the clock's box stands in its corner`() {
        val spot = SkClockSpot(SK_CORNER_TOP_LEFT, 10, 30, 50)
        assertArrayEquals(floatArrayOf(40f, 40f, 300f, 200f), spot.box(1000f, 400f), 0.01f)
        assertArrayEquals(floatArrayOf(660f, 160f, 300f, 200f), spot.copy(corner = SK_CORNER_BOTTOM_RIGHT).box(1000f, 400f), 0.01f)
        assertArrayEquals(floatArrayOf(660f, 40f, 300f, 200f), spot.copy(corner = SK_CORNER_TOP_RIGHT).box(1000f, 400f), 0.01f)
    }

    @Test fun `the clock's box never leaves the map`() {
        val box = SkClockSpot(SK_CORNER_BOTTOM_LEFT, 20, 100, 100).box(1000f, 400f)
        assertTrue(box[0] >= 0f && box[1] >= 0f && box[0] + box[2] <= 1000f && box[1] + box[3] <= 400f)
    }

    @Test fun `an app has its own spot and every other the general one`() {
        val own = SkClockSpot(SK_CORNER_TOP_RIGHT, 3, 20, 20)
        val d = SkDashboard(apps = listOf(SkAppSpot("waze", "Waze", own)))
        assertEquals(own, d.spotFor("waze"))
        assertEquals(d.spot, d.spotFor("maps"))
        assertEquals(d.spot, d.spotFor(null))
    }

    @Test fun `an arrangement survives the export`() {
        val d = SkDashboard(
            columns = listOf(SkDashColumn(12, listOf(SkDashCard("clock", 0))), SkDashColumn(0, listOf(SkDashCard("map", 0))), SkDashColumn(18, listOf(SkDashCard("media", 55), SkDashCard("face:abc", 0)))),
            clock = true, form = 9, look = SK_LOOK_BOX, boxOpacity = 45, spot = SkClockSpot(SK_CORNER_BOTTOM_RIGHT, 4, 25, 40),
            apps = listOf(SkAppSpot("waze", "Waze", SkClockSpot(SK_CORNER_TOP_RIGHT, 1, 22, 30))), folded = true,
        )
        assertEquals(d, SkDash.decode(SkDash.encode(d)))
    }

    @Test fun `an unreadable or wild arrangement is brought into order`() {
        assertEquals(SkDashboard(), SkDash.decode("no json"))
        assertEquals(SkDashboard(), SkDash.decode(null))
        val wild = SkDash.decode("""{"columns":[{"width":900,"cards":[{"card":"map","height":-4}]},{"width":3,"cards":[{"card":"","height":1}]}],"form":99,"spot":{"corner":7,"margin":80,"width":1,"height":500}}""")
        assertEquals(listOf(SkDashColumn(SK_DASH_REST, listOf(SkDashCard("map", SK_DASH_REST)))), wild.columns)
        assertEquals(SK_KANJI_FORMS - 1, wild.form)
        assertEquals(SkClockSpot(3, 20, 10, 100), wild.spot)
    }

    private val three = SkDashboard(columns = listOf(
        SkDashColumn(12, listOf(SkDashCard("clock", SK_DASH_REST))),
        SkDashColumn(SK_DASH_REST, listOf(SkDashCard("map", SK_DASH_REST))),
        SkDashColumn(20, listOf(SkDashCard("media", 60), SkDashCard("weather", SK_DASH_REST))),
    ))
    private fun SkDashboard.names() = columns.map { c -> c.cards.joinToString("+") { it.card } }

    @Test fun `a border takes from one side what it gives the other`() {
        assertEquals(listOf(30, 20, SK_DASH_REST), skDashResized(listOf(20, 30, SK_DASH_REST), 0, 10))
        assertEquals(listOf(SK_DASH_REST, 12), skDashResized(listOf(SK_DASH_REST, 16), 0, 4))
        assertEquals(listOf(20, SK_DASH_REST), skDashResized(listOf(16, SK_DASH_REST), 0, 4))
    }

    @Test fun `a border stops before a side falls under the least size`() {
        assertEquals(listOf(SK_DASH_REST, SK_DASH_MIN), skDashResized(listOf(SK_DASH_REST, 16), 0, 50))
        assertEquals(listOf(SK_DASH_REST, 90), skDashResized(listOf(SK_DASH_REST, 16), 0, -500))
        assertEquals(listOf(40, 60), skDashResized(listOf(40, 60), 5, 10))
    }

    @Test fun `the border changes the entry with a size of its own`() {
        assertEquals(1, skDashResizes(listOf(SK_DASH_REST, 16), 0))
        assertEquals(0, skDashResizes(listOf(16, SK_DASH_REST), 0))
    }

    @Test fun `a column moves to any place`() {
        assertEquals(listOf("media+weather", "clock", "map"), three.movedColumn(2, 0).names())
        assertEquals(listOf("map", "media+weather", "clock"), three.movedColumn(0, 3).names())
        assertEquals(three.names(), three.movedColumn(1, 1).names())
        assertEquals(three.names(), three.movedColumn(1, 2).names())
    }

    @Test fun `a card moves within its column and keeps its height`() {
        val d = three.movedCard(2, 1, 2, 0)
        assertEquals(listOf("clock", "map", "weather+media"), d.names())
        assertEquals(listOf(SK_DASH_REST, 60), d.columns[2].cards.map { it.height })
    }

    @Test fun `a card moves into another column and its empty column closes`() {
        val d = three.movedCard(0, 0, 2, 1)
        assertEquals(listOf("map", "media+clock+weather"), d.names())
        assertEquals(1, d.columns[1].cards.count { it.height == SK_DASH_REST })
        assertEquals(1, d.columns.count { it.width == SK_DASH_REST })
    }

    @Test fun `a card becomes a column of its own`() {
        assertEquals(listOf("weather", "clock", "map", "media"), three.cardToNewColumn(2, 1, 0).names())
        assertEquals(listOf("clock", "map", "media", "weather"), three.cardToNewColumn(2, 1, 3).names())
        assertEquals(listOf("map", "clock", "media+weather"), three.cardToNewColumn(0, 0, 2).names())
    }
}
