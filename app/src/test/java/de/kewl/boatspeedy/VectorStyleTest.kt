package de.kewl.boatspeedy

import de.kewl.boatspeedy.ui.paletteTag
import de.kewl.boatspeedy.ui.paletteNacht
import de.kewl.boatspeedy.ui.vektorStil
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Ein Fehler im Stil zeigt sich auf dem Handy nur als leere Karte, daher hier geprüft. */
class VectorStyleTest {

    @Test
    fun `Ebenen sind eindeutig und kennen ihre Quelle`() {
        for (palette in listOf(paletteTag, paletteNacht)) {
            val stil = JSONObject(vektorStil(palette))
            val quellen = stil.getJSONObject("sources").keys().asSequence().toSet()
            val ebenen = stil.getJSONArray("layers").let { a -> (0 until a.length()).map { a.getJSONObject(it) } }
            assertEquals(ebenen.size, ebenen.map { it.getString("id") }.toSet().size)
            for (e in ebenen.drop(1)) assertTrue(e.getString("id"), e.getString("source") in quellen)
        }
    }

    @Test
    fun `Bruecken liegen ueber dem Wasser, das Boot ueber allem`() {
        val a = JSONObject(vektorStil(paletteTag)).getJSONArray("layers")
        val ids = (0 until a.length()).map { a.getJSONObject(it).getString("id") }
        assertTrue(ids.indexOf("hauptbruecke") > ids.indexOf("wasser"))
        assertTrue(ids.indexOf("wegbruecke") > ids.indexOf("brueckenkante"))
        assertEquals("boot", ids.last())
    }
}
