package de.kewl.boatspeedy

import de.kewl.boatspeedy.ui.CourseSmoother
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CourseSmootherTest {

    private val s = 1_000_000_000L

    @Test
    fun `Mittel ueber drei Messungen`() {
        val g = CourseSmoother()
        assertEquals(90f, g.add(90f, 1f, 1 * s)!!, 0.01f)
        assertEquals(95f, g.add(100f, 1f, 2 * s)!!, 0.3f)
        assertEquals(100f, g.add(110f, 1f, 3 * s)!!, 0.3f)
        // Die erste fällt heraus.
        assertEquals(110f, g.add(120f, 1f, 4 * s)!!, 0.3f)
    }

    @Test
    fun `kein Sprung ueber Norden`() {
        val g = CourseSmoother()
        g.add(358f, 1f, 1 * s)
        val k = g.add(2f, 1f, 2 * s)!!
        assertEquals(0f, if (k > 180f) k - 360f else k, 0.1f)
    }

    @Test
    fun `langsame Messung zaehlt weniger`() {
        val g = CourseSmoother()
        g.add(0f, 2f, 1 * s)
        val k = g.add(90f, 0.2f, 2 * s)!!
        assertEquals(5.7f, k, 0.2f)
    }

    @Test
    fun `nach einer Luecke faengt es neu an`() {
        val g = CourseSmoother()
        g.add(0f, 1f, 1 * s)
        assertEquals(180f, g.add(180f, 1f, 10 * s)!!, 0.01f)
        assertNull(g.add(null, 1f, 11 * s))
        assertEquals(270f, g.add(270f, 1f, 12 * s)!!, 0.01f)
    }
}
