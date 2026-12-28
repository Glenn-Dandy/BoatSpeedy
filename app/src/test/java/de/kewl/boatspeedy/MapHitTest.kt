package de.kewl.boatspeedy

import de.kewl.boatspeedy.nav.DeadReckoner
import de.kewl.boatspeedy.nav.GeoBox
import de.kewl.boatspeedy.trip.TrackPoint
import de.kewl.boatspeedy.ui.abstandZurStrecke
import de.kewl.boatspeedy.ui.kreisUm
import de.kewl.boatspeedy.ui.nearestIndex
import de.kewl.boatspeedy.ui.toGeoBox
import de.kewl.boatspeedy.ui.toMercator
import de.kewl.boatspeedy.ui.treffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos
import kotlin.math.hypot

class MapHitTest {

    @Test
    fun `der naechste Punkt im Umkreis gewinnt`() {
        val punkte = floatArrayOf(100f, 100f, 120f, 100f, 400f, 400f)
        assertEquals(1, treffer(115f, 100f, punkte, 30f))
        assertEquals(0, treffer(105f, 100f, punkte, 30f))
        assertEquals(-1, treffer(250f, 250f, punkte, 30f))
        assertEquals(-1, treffer(0f, 0f, FloatArray(0), 30f))
    }

    @Test
    fun `ein Poller verliert gegen die Tonne daneben, zaehlt aber allein`() {
        val punkte = floatArrayOf(100f, 100f, 125f, 100f)
        assertEquals(1, treffer(101f, 100f, punkte, 30f) { it == 0 })
        assertEquals(0, treffer(80f, 100f, punkte, 30f) { it == 0 })
    }

    @Test
    fun `Abstand zur Strecke endet an ihren Enden`() {
        assertEquals(5f, abstandZurStrecke(50f, 5f, 0f, 0f, 100f, 0f), 0.001f)
        assertEquals(10f, abstandZurStrecke(110f, 0f, 0f, 0f, 100f, 0f), 0.001f)
        assertEquals(5f, abstandZurStrecke(3f, 4f, 0f, 0f, 0f, 0f), 0.001f)
    }

    @Test
    fun `der Ankerkreis ist geschlossen und ueberall gleich weit weg`() {
        val k = kreisUm(52.5, 13.4, 40.0)
        assertEquals(k.first(), k.last())
        for (p in k) {
            val m = DeadReckoner.M_PER_DEG_LAT
            assertEquals(40.0, hypot((p.lat - 52.5) * m, (p.lon - 13.4) * m * cos(Math.toRadians(52.5))), 0.01)
        }
    }

    @Test
    fun `der naechste Spurpunkt rechnet Laengengrade kuerzer`() {
        fun p(lat: Double, lon: Double) = TrackPoint(lat = lat, lon = lon, tMs = 0L, speedMs = 0f)
        // 0,0012 Grad nach Osten sind bei 52 Grad Nord naeher als 0,001 Grad nach Norden.
        assertEquals(1, nearestIndex(listOf(p(52.001, 13.0), p(52.0, 13.0012)), 52.0, 13.0))
        assertEquals(-1, nearestIndex(emptyList(), 52.0, 13.0))
    }

    @Test
    fun `Ausschnitt hin und zurueck`() {
        val b = GeoBox(53.0, 14.0, 52.0, 13.0)
        val z = b.toMercator().toGeoBox()
        assertEquals(b.latNorth, z.latNorth, 1e-9)
        assertEquals(b.lonWest, z.lonWest, 1e-9)
        assertTrue(b.contains(GeoBox(52.9, 13.9, 52.1, 13.1)))
        assertFalse(b.contains(GeoBox(53.1, 13.9, 52.1, 13.1)))
    }
}
