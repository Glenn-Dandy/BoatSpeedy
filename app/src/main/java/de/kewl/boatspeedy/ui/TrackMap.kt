package de.kewl.boatspeedy.ui

import android.graphics.Color
import android.location.Location
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import de.kewl.boatspeedy.R
import de.kewl.boatspeedy.nav.LatLon
import de.kewl.boatspeedy.trip.SavedTrip
import de.kewl.boatspeedy.trip.TrackPoint
import kotlinx.coroutines.delay
import org.maplibre.android.maps.MapLibreMap

/**
 * Karte eines gespeicherten Tracks: Linie, dezente Richtungspfeile und, wenn
 * [bubbleText] gesetzt ist, eine Sprechblase direkt am angetippten Punkt mit den
 * dort formatierten Track-Daten.
 */
@Composable
fun TrackMap(
    trip: SavedTrip,
    interactive: Boolean,
    showArrows: Boolean,
    bubbleText: ((TrackPoint) -> String)?,
    color: Int = Color.parseColor("#1E88E5"),
    strokeWidth: Float = 9f,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val dichte = context.resources.displayMetrics.density
    val orte = remember(trip.id) { trip.points.map { LatLon(it.lat, it.lon) } }
    val karte = rememberKarte(interactive)
    var blase by remember { mutableStateOf<Pair<LatLon, String>?>(null) }

    LaunchedEffect(karte.stil, trip.id, color, strokeWidth, showArrows) {
        if (karte.stil == null || orte.size < 2) return@LaunchedEffect
        val farbe = String.format(java.util.Locale.ROOT, "#%06X", color and 0xFFFFFF)
        karte.daten("spur", listOf(linie(orte, "farbe" to farbe, "breite" to strokeWidth / dichte)))

        val pfeil = karte.symbol("pfeil-$farbe") {
            ContextCompat.getDrawable(context, R.drawable.ic_track_arrow)?.mutate()?.apply { setTint(color) }
        }
        val schritt = (orte.size / 12).coerceAtLeast(2)
        // Zu verrauschte Stellen bekommen keinen Pfeil statt einem zufälligen.
        val pfeile = if (!showArrows || orte.size < 4) emptyList() else
            (schritt until orte.size - 1 step schritt).mapNotNull { i ->
                bearingAt(trip.points, i)?.let { punkt(orte[i].lat, orte[i].lon, pfeil, "kurs" to it) }
            }
        karte.daten("pfeile", pfeile)
        // Start grün, Ziel kariert.
        karte.daten(
            "fahnen",
            listOf(orte.first() to R.drawable.ic_track_start, orte.last() to R.drawable.ic_track_finish).map { (o, bild) ->
                punkt(o.lat, o.lon, karte.symbol(bild), "anker" to "bottom-left", "deckung" to 1f)
            },
        )
    }

    LaunchedEffect(karte.map, trip.id) {
        if (karte.map == null) return@LaunchedEffect
        blase = null
        while (karte.view.width == 0) delay(50)
        if (orte.size >= 2) karte.zeigeBereich(orte, (34 * dichte).toInt()) // Platz für die Startfahne
        else orte.firstOrNull()?.let { karte.springe(it.lat, it.lon, 16.0) }
    }

    val text = rememberUpdatedState(bubbleText)
    DisposableEffect(karte.map, trip.id) {
        val m = karte.map
        val kurz = MapLibreMap.OnMapClickListener { ort ->
            val blasentext = text.value
            val tipp = karte.aufSchirm(ort.latitude, ort.longitude)
            if (blasentext != null && tipp != null) {
                karte.spurpunkt(trip.points, tipp, dichte)?.let { blase = LatLon(it.lat, it.lon) to blasentext(it) }
            }
            true
        }
        if (interactive) m?.addOnMapClickListener(kurz)
        onDispose { m?.removeOnMapClickListener(kurz) }
    }

    Kartenansicht(karte, modifier, blase = blase, beimSchliessen = { blase = null })
}

// ~25 m Basislinie (12 m je Seite); darunter zeigt die Positions-Differenz nur Rauschen.
private const val ARROW_HALF_BASELINE_M = 12.0
private const val ARROW_MIN_DISPLACEMENT_M = 10f

private fun segDist(a: TrackPoint, b: TrackPoint): Double {
    val r = FloatArray(1)
    Location.distanceBetween(a.lat, a.lon, b.lat, b.lon, r)
    return r[0].toDouble()
}

/** Kurs am Punkt i über eine Mindeststrecke im echten Track; null, wenn zu kurz/verrauscht. */
private fun bearingAt(points: List<TrackPoint>, i: Int): Float? {
    var j = i
    var back = 0.0
    while (j > 0 && back < ARROW_HALF_BASELINE_M) { back += segDist(points[j], points[j - 1]); j-- }
    var k = i
    var fwd = 0.0
    val last = points.size - 1
    while (k < last && fwd < ARROW_HALF_BASELINE_M) { fwd += segDist(points[k], points[k + 1]); k++ }
    val res = FloatArray(2)
    Location.distanceBetween(points[j].lat, points[j].lon, points[k].lat, points[k].lon, res)
    return if (res[0] < ARROW_MIN_DISPLACEMENT_M) null else res[1]
}

/** Formatiert die Track-Punkt-Daten für die Sprechblase (Trips + Live-Karte gleich). */
fun buildTrackBubble(context: android.content.Context, settings: de.kewl.boatspeedy.data.Settings, p: TrackPoint): String =
    buildString {
        append(context.getString(R.string.stat_total_time)).append(": ").append(formatDuration(p.tMs))
        append("\n").append(context.getString(R.string.speed_label)).append(": ")
            .append(formatSpeed(p.speedMs, settings.unit, settings.decimals)).append(" ").append(settings.unit.label)
        if (p.chargeAh > 0f) {
            append("\n").append(context.getString(R.string.stat_consumed)).append(": ")
                .append(String.format(java.util.Locale.getDefault(), "%.1f Ah", p.chargeAh))
        }
        if (p.soc >= 0) {
            append("\n").append(context.getString(R.string.soc_short)).append(": ").append("${p.soc} %")
        }
        if (!p.currentA.isNaN()) {
            append("\n").append(context.getString(R.string.bat_current)).append(": ")
                .append(String.format(java.util.Locale.getDefault(), "%.1f A", p.currentA))
        }
        if (!p.powerW.isNaN()) {
            append("\n").append(context.getString(R.string.bat_power)).append(": ")
                .append(String.format(java.util.Locale.getDefault(), "%.0f W", p.powerW))
        }
    }

/** Stelle des Punkts, der am nächsten liegt, oder -1 bei leerer Spur. */
internal fun nearestIndex(points: List<TrackPoint>, lat: Double, lon: Double): Int {
    // Ein Längengrad ist kürzer als ein Breitengrad, bei uns nur gut halb so lang.
    val k = kotlin.math.cos(Math.toRadians(lat))
    var best = -1
    var bestD = Double.MAX_VALUE
    points.forEachIndexed { i, p ->
        val dLat = p.lat - lat
        val dLon = (p.lon - lon) * k
        val d = dLat * dLat + dLon * dLon
        if (d < bestD) { bestD = d; best = i }
    }
    return best
}
