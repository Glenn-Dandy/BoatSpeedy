package de.kewl.boatspeedy.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** DWD-Radar-Layer (offener GeoServer, CC BY 4.0). Achtung: exakter (groß geschriebener)
 *  Layer-Name, der kleingeschriebene existiert nicht („LayerNotDefined"). */
const val DWD_RADAR_LAYER = "Radar_rv_product_1x1km_ger" // RADOLAN-RV: −1 h … +2 h, PT5M
const val DWD_LIGHTNING_LAYER = "Blitzdichte" // nur Ist-Zeit (keine Zukunft)

/** Ein Radar-Frame: Zeitpunkt für den WMS, Versatz zu jetzt und die Uhrzeit zum Ablesen. */
data class RadarFrame(val timeIso: String, val label: String, val clock: String)

/** Abstand der Frames: das Raster der RV-Vorhersage (PT5M). */
const val RADAR_STEP_MIN = 5

/** So weit reicht ein Vorhersagelauf: zwei Stunden ab seiner Bezugszeit. */
const val RADAR_RANGE_MIN = 120

private const val STEP_MS = RADAR_STEP_MIN * 60_000L

/** Zeitpunkt in der Schreibweise des WMS, in UTC. */
fun radarIso(ms: Long): String =
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(ms))

/**
 * Mögliche Bezugszeiten des neuesten Laufs, neueste zuerst: die Uhrzeit auf fünf Minuten
 * abgerundet und von dort eine halbe Stunde zurück. Ein Lauf erscheint beim DWD einige
 * Minuten nach seiner Bezugszeit, der abgerundete Zeitpunkt selbst ist meist noch nicht da.
 */
fun radarRunCandidates(nowMs: Long, count: Int = 7): List<Long> {
    val base = nowMs - (nowMs % STEP_MS)
    return (0 until count).map { base - it * STEP_MS }
}

/**
 * Die Frames eines Vorhersagelaufs: die Messung zu seiner Bezugszeit, danach die
 * Vorhersage in Fünf-Minuten-Schritten bis +2 h.
 *
 * Gerechnet wird ab dem Lauf, nicht ab der Uhrzeit: Der neueste Lauf ist meist einen Schritt
 * älter, und sein letzter Frame fehlte sonst.
 */
fun radarFramesFor(refMs: Long): List<RadarFrame> {
    // Ortszeit zum Ablesen, ein „+30 min" allein sagt nichts, wenn die Liste älter ist
    // als der Blick auf den Bildschirm.
    val clockFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
    return (0..RADAR_RANGE_MIN / RADAR_STEP_MIN).map { i ->
        val offMin = i * RADAR_STEP_MIN
        val at = refMs + offMin * 60_000L
        RadarFrame(
            timeIso = radarIso(at),
            label = if (offMin == 0) "" else "+$offMin min",
            clock = clockFmt.format(Date(at)),
        )
    }
}
