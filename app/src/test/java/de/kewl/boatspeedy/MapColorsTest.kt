package de.kewl.boatspeedy

import de.kewl.boatspeedy.ui.blasseKarteMatrix
import de.kewl.boatspeedy.ui.dunkleKarteMatrix
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rechnet die Matrix auf Farben der OSM-Karte, so wie Android es tut. */
class MapColorsTest {

    private val hell = blasseKarteMatrix()
    private val dunkel = dunkleKarteMatrix()

    private fun farbe(r: Int, g: Int, b: Int, m: FloatArray = hell) = (0..2).map { z ->
        (m[z * 5] * r + m[z * 5 + 1] * g + m[z * 5 + 2] * b + m[z * 5 + 4]).toInt().coerceIn(0, 255)
    }

    @Test
    fun `Wasser wird deutlich blau`() {
        val (r, g, b) = farbe(0xaa, 0xd3, 0xdf)
        assertTrue("$r $g $b", r in 100..135 && g in 170..200 && b in 215..235)
    }

    @Test
    fun `Strassen und Gruenflaechen werden blass`() {
        // Hauptstrasse, Landstrasse, Park
        for ((r, g, b) in listOf(Triple(0xfc, 0xd6, 0xa4), Triple(0xf7, 0xfa, 0xbf), Triple(0xc8, 0xfa, 0xcc))) {
            assertTrue(farbe(r, g, b).all { it >= 195 })
        }
    }

    @Test
    fun `Schrift bleibt lesbar und die Deckkraft gleich`() {
        assertEquals(listOf(62, 62, 62), farbe(0, 0, 0))
        assertEquals(listOf(0f, 0f, 0f, 1f, 0f), hell.slice(15..19))
    }

    @Test
    fun `im dunklen Design leuchtet nur das Wasser`() {
        val (r, g, b) = farbe(0xaa, 0xd3, 0xdf, dunkel)
        assertTrue("$r $g $b", r in 20..30 && g in 92..100 && b in 153..162)
        // Weisser Grund, Hauptstrasse und Park bleiben dunkel, schwarze Schrift wird hell.
        for ((x, y, z) in listOf(Triple(255, 255, 255), Triple(0xfc, 0xd6, 0xa4), Triple(0xc8, 0xfa, 0xcc))) {
            assertTrue(farbe(x, y, z, dunkel).all { it <= 105 })
        }
        assertEquals(listOf(222, 226, 232), farbe(0, 0, 0, dunkel))
        assertEquals(listOf(0f, 0f, 0f, 1f, 0f), dunkel.slice(15..19))
    }
}
