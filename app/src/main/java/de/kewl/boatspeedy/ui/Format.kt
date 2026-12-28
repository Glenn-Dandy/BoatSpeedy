package de.kewl.boatspeedy.ui

import de.kewl.boatspeedy.data.SpeedUnit
import java.util.Locale
import kotlin.math.roundToInt

/** Geschwindigkeit (m/s) in der gewählten Einheit, mit Nachkommastellen. */
fun formatSpeed(speedMs: Float, unit: SpeedUnit, decimals: Int): String {
    val v = speedMs * unit.factorFromMs
    return if (decimals <= 0) v.roundToInt().toString()
    else String.format(Locale.getDefault(), "%.${decimals}f", v)
}

/** Distanz in Metern → "123 m" oder "1.23 km". */
fun formatDistance(m: Double): String =
    if (m < 1000) "${m.roundToInt()} m"
    else String.format(Locale.getDefault(), "%.2f km", m / 1000.0)

/** Dauer in ms → "m:ss" oder "h:mm:ss". */
fun formatDuration(ms: Long): String {
    val totalSec = ms / 1000
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) String.format(Locale.getDefault(), "%d:%02d:%02d", h, m, s)
    else String.format(Locale.getDefault(), "%d:%02d", m, s)
}

/** Ab 0,5 m/s (knapp 1 kn) zeigen wir den Kurs immer. */
const val COG_MIN_SPEED_MS = 0.5f

/** Darunter nur, wenn das Handy ihn auf ±10° oder besser meldet. */
const val COG_MAX_ACCURACY_DEG = 10f

/**
 * Kurs über Grund dreistellig, „237°“, „005°“. Unter 1 kn springt der GPS-Kurs, dann nur
 * mit gemeldeter Genauigkeit bis ±10°, sonst „---°“. Geglättet wird vorher ([CourseSmoother]).
 */
fun formatCog(bearingDeg: Float?, speedMs: Float?, bearingAccuracyDeg: Float? = null): String {
    if (bearingDeg == null || speedMs == null) return "---°"
    val genau = bearingAccuracyDeg != null && bearingAccuracyDeg <= COG_MAX_ACCURACY_DEG
    if (speedMs < COG_MIN_SPEED_MS && !genau) return "---°"
    val deg = ((bearingDeg.roundToInt() % 360) + 360) % 360
    return String.format(Locale.US, "%03d°", deg)
}

/**
 * Grad und Dezimalminuten (DDM) wie auf Seekarten: „40°58.123′ N“, „028°47.456′ E“.
 * [degDigits] ist 2 für die Breite, 3 für die Länge.
 */
fun formatDdm(value: Double?, pos: Char, neg: Char, degDigits: Int): String {
    if (value == null) return "--°--.---′ $pos"
    val hemi = if (value >= 0) pos else neg
    val abs = kotlin.math.abs(value)
    var deg = kotlin.math.floor(abs).toInt()
    var min = Math.round((abs - deg) * 60_000.0) / 1000.0
    if (min >= 60.0) { deg += 1; min = 0.0 }
    return String.format(Locale.US, "%0${degDigits}d°%06.3f′ %c", deg, min, hemi)
}
