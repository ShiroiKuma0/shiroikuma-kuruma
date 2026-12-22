package shiroikuma.kuruma

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SkTaskTreeTest {
    private fun names(nodes: List<SkTaskNode>): List<String> = nodes.map {
        when (it) {
            is SkTaskNode.Branch -> "${it.name}(${it.count})"
            is SkTaskNode.Leaf -> it.task.task
        }
    }

    @Test fun `an answer without groups gives projects with their tasks, in the order received`() {
        val tree = skTaskTree(listOf(SkKeyTask("b", "P2"), SkKeyTask("a", "P1"), SkKeyTask("c", "P2"), SkKeyTask("loose")))
        assertEquals(listOf("P2(2)", "P1(1)", "(1)"), names(tree))
        assertEquals(listOf("b", "c"), names(tree[0].children))
        assertTrue(tree.all { it.project })
    }

    @Test fun `groups nest, keep the order received and count the tasks below`() {
        val tree = skTaskTree(listOf(
            SkKeyTask("deep", "P", listOf("G1", "Sub")),
            SkKeyTask("in g1", "P", listOf("G1")),
            SkKeyTask("in g2", "P", listOf("G2")),
            SkKeyTask("plain", "P"),
        ))
        val p = tree.single()
        assertEquals(4, p.count)
        assertEquals(listOf("G1(2)", "G2(1)", "plain"), names(p.children))
        val g1 = p.children[0] as SkTaskNode.Branch
        assertEquals(listOf("Sub(1)", "in g1"), names(g1.children))
    }

    @Test fun `a group of the same name in two projects is two groups`() {
        val tree = skTaskTree(listOf(SkKeyTask("x", "A", listOf("G")), SkKeyTask("y", "B", listOf("G"))))
        assertEquals(listOf("G(1)"), names(tree[0].children))
        assertEquals(listOf("G(1)"), names(tree[1].children))
    }

    @Test fun `the path of a task is its project and its groups`() {
        val t = SkKeyTask("deep", "P", listOf("G1", "Sub"))
        val tree = skTaskTree(listOf(t))
        val g1 = tree[0].children[0] as SkTaskNode.Branch
        val sub = g1.children[0] as SkTaskNode.Branch
        assertEquals(setOf(tree[0].key, g1.key, sub.key), skTaskPath(t))
    }
}
