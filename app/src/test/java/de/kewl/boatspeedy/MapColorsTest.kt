package de.kewl.boatspeedy

import de.kewl.boatspeedy.ui.kartenfarbe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rechnet Farben der OSM-Karte um und prüft, was auf dem Wasser zählt. */
class MapColorsTest {

    private fun farbe(rgb: Int, dunkel: Boolean = false): Triple<Int, Int, Int> {
        val f = kartenfarbe(0xff000000.toInt() or rgb, dunkel)
        assertEquals("Deckkraft", 0xff, f ushr 24)
        return Triple(f shr 16 and 0xff, f shr 8 and 0xff, f and 0xff)
    }

    private fun hell(f: Triple<Int, Int, Int>) = 0.213 * f.first + 0.715 * f.second + 0.072 * f.third

    @Test
    fun `Wasser bekommt genau die gewaehlte Farbe`() {
        assertEquals(Triple(92, 176, 220), farbe(0xaad3df))
        assertEquals(Triple(26, 64, 155), farbe(0xaad3df, dunkel = true))
    }

    @Test
    fun `Wald, Wiese und Park bleiben gruen`() {
        for (rgb in listOf(0xadd19e, 0xcdebb0, 0xc8facc)) for (dunkel in listOf(false, true)) {
            val (r, g, b) = farbe(rgb, dunkel)
            assertTrue("$r $g $b", g > r && g > b)
        }
    }

    @Test
    fun `Uferwege heben sich vom Gruen ab`() {
        // Fussweg #FA8072 auf Wald #ADD19E: deutlich roeter, nicht gelb.
        val (wegR, wegG, wegB) = farbe(0xfa8072)
        val (waldR, waldG, _) = farbe(0xadd19e)
        assertTrue(wegR - waldR >= 30 && waldG - wegG >= 30)
        assertTrue(abs(wegG - wegB) <= 20)
    }

    @Test
    fun `Bundesstrassen sind nachts nicht dunkelrot`() {
        for (rgb in listOf(0xe892a2, 0xf9b29c, 0xfcd6a4)) {
            val (r, g, _) = farbe(rgb, dunkel = true)
            assertTrue("$r $g", g * 10 >= r * 6)
        }
    }

    @Test
    fun `Gewaessernamen sind auf dem Wasser lesbar`() {
        assertTrue(hell(farbe(0xaad3df)) - hell(farbe(0x4d80b3)) >= 80)
        assertTrue(hell(farbe(0x4d80b3, true)) - hell(farbe(0xaad3df, true)) >= 80)
    }

    @Test
    fun `Schwarz und Weiss`() {
        assertTrue(hell(farbe(0x000000)) <= 45 && hell(farbe(0xffffff)) in 235.0..252.0)
        assertTrue(hell(farbe(0x000000, true)) >= 200 && hell(farbe(0xffffff, true)) <= 35)
    }

    private fun abs(x: Int) = kotlin.math.abs(x)
}
