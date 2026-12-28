package de.kewl.boatspeedy.nav

import org.json.JSONObject
import java.io.File

/** Was im Wasser steht: Wehr, Damm, das Tor einer Schleuse oder eine Buhne. */
enum class SperreArt { WEHR, DAMM, TOR, BUHNE }

class Sperre(val art: SperreArt, val linie: List<LatLon>)

/**
 * Wehre, Dämme, Schleusentore und Buhnen als Linien, aus den Gewässerdaten auf dem Gerät. Die Grundkarte
 * kennt sie nicht. Fehlt ein Feld am Rand, kommt trotzdem, was in den anderen liegt.
 */
fun sperrenIn(dir: File, south: Double, west: Double, north: Double, east: Double): List<Sperre> {
    val ids = MapTiles.tilesFor(south, west, north, east).filter { MapTiles.have(dir, it) }
    if (ids.isEmpty()) return emptyList()
    val aus = ArrayList<Sperre>()
    MapTiles.forEach(dir, ids) { json ->
        val elemente = runCatching { JSONObject(json).optJSONArray("elements") }.getOrNull() ?: return@forEach
        for (i in 0 until elemente.length()) {
            val el = elemente.getJSONObject(i)
            val tags = el.optJSONObject("tags") ?: continue
            val art = when (tags.optString("waterway")) {
                "weir" -> SperreArt.WEHR
                "dam" -> SperreArt.DAMM
                "lock_gate", "sluice_gate" -> SperreArt.TOR
                else -> if (tags.optString("man_made") in setOf("groyne", "breakwater")) SperreArt.BUHNE else continue
            }
            val geom = el.optJSONArray("geometry") ?: continue
            val linie = (0 until geom.length()).map { geom.getJSONObject(it).let { p -> LatLon(p.getDouble("lat"), p.getDouble("lon")) } }
            if (linie.size < 2) continue
            val imBlick = linie.minOf { it.lat } <= north && linie.maxOf { it.lat } >= south &&
                linie.minOf { it.lon } <= east && linie.maxOf { it.lon } >= west
            if (imBlick) aus += Sperre(art, linie)
        }
    }
    // Ein Bauwerk auf der Grenze steht in beiden Feldern.
    return aus.distinctBy { it.art to it.linie }
}
