package de.kewl.boatspeedy.ui

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Glättet den Kurs über die letzten [window] Messungen. Gemittelt wird die
 * Bewegungsrichtung als Vektor, gewichtet mit dem Tempo: So gibt es keinen Sprung bei
 * 359° auf 1°, und eine langsame, wacklige Messung zählt weniger als eine schnelle.
 * Bei einer Messung pro Sekunde hängen 3 Messungen etwa eine Sekunde nach.
 */
class CourseSmoother(private val window: Int = 3) {

    private data class Sample(val x: Double, val y: Double, val nanos: Long)

    private val samples = ArrayDeque<Sample>()

    /** Nimmt eine Messung auf und gibt den geglätteten Kurs zurück, null ohne Kurs. */
    fun add(bearingDeg: Float?, speedMs: Float?, fixNanos: Long?): Float? {
        val nanos = fixNanos ?: 0L
        // Lücke im Empfang: Alte Richtungen gehören nicht mehr dazu.
        samples.lastOrNull()?.let { if (nanos - it.nanos > MAX_GAP_NS || nanos < it.nanos) samples.clear() }
        if (bearingDeg == null || speedMs == null || speedMs <= 0f) {
            samples.clear()
            return null
        }
        val rad = Math.toRadians(bearingDeg.toDouble())
        samples.addLast(Sample(speedMs * sin(rad), speedMs * cos(rad), nanos))
        while (samples.size > window) samples.removeFirst()
        val x = samples.sumOf { it.x }
        val y = samples.sumOf { it.y }
        val deg = Math.toDegrees(atan2(x, y))
        return ((deg + 360.0) % 360.0).toFloat()
    }

    private companion object {
        const val MAX_GAP_NS = 3_000_000_000L
    }
}
