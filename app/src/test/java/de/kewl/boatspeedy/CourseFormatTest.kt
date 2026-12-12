package de.kewl.boatspeedy

import de.kewl.boatspeedy.ui.formatCog
import de.kewl.boatspeedy.ui.formatDdm
import org.junit.Assert.assertEquals
import org.junit.Test

/** Kurs und Position der Kachel „Kurs & Position“, nach dem Vorschlag aus Issue #60. */
class CourseFormatTest {

    @Test
    fun `Position in Grad und Dezimalminuten`() {
        assertEquals("40°58.123′ N", formatDdm(40.9687167, 'N', 'S', 2))
        assertEquals("028°47.456′ E", formatDdm(28.7909333, 'E', 'W', 3))
        // Jena, Saale
        assertEquals("50°55.620′ N", formatDdm(50.927, 'N', 'S', 2))
        assertEquals("011°35.160′ E", formatDdm(11.586, 'E', 'W', 3))
    }

    @Test
    fun `Sued und West bekommen ihren Buchstaben`() {
        assertEquals("028°30.000′ W", formatDdm(-28.5, 'E', 'W', 3))
        assertEquals("33°51.000′ S", formatDdm(-33.85, 'N', 'S', 2))
    }

    @Test
    fun `knapp unter dem vollen Grad rundet auf den naechsten`() {
        assertEquals("41°00.000′ N", formatDdm(40.99999999, 'N', 'S', 2))
    }

    @Test
    fun `ohne Fix Striche`() {
        assertEquals("--°--.---′ N", formatDdm(null, 'N', 'S', 2))
        assertEquals("---°", formatCog(null, 3f))
        assertEquals("---°", formatCog(120f, null))
    }

    @Test
    fun `Kurs dreistellig, erst ab knapp einem Knoten`() {
        assertEquals("237°", formatCog(236.6f, 2f))
        assertEquals("005°", formatCog(5.2f, 2f))
        assertEquals("000°", formatCog(359.7f, 2f))
        assertEquals("---°", formatCog(237f, 0.4f))
        assertEquals("237°", formatCog(237f, 0.5f))
    }

    @Test
    fun `unter einem Knoten nur mit gemeldeter Genauigkeit bis 10 Grad`() {
        assertEquals("237°", formatCog(237f, 0.2f, 8f))
        assertEquals("237°", formatCog(237f, 0.2f, 10f))
        assertEquals("---°", formatCog(237f, 0.2f, 12f))
        assertEquals("---°", formatCog(237f, 0.2f, null))
        // Ab 1 kn immer, auch wenn die Genauigkeit schlechter ist.
        assertEquals("237°", formatCog(237f, 0.6f, 25f))
    }
}
