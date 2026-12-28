package de.kewl.boatspeedy.ui

import kotlin.math.hypot

/** So groß ist die Tippfläche um ein Symbol, vom Mittelpunkt aus. Ein Finger ist kein Zeiger. */
internal const val TIPP_SYMBOL_DP = 24f

/** Seezeichen sind klein und stehen dicht, dafür zählt immer das nächste. */
internal const val TIPP_SEEZEICHEN_DP = 28f

/**
 * Seezeichen, die meist dicht neben dem eigentlich gemeinten stehen: Festmacher und Pfähle
 * gewinnen nur, wenn sonst nichts in der Nähe ist.
 */
internal val NEBENZEICHEN = setOf("mooring", "pile", "distance_mark", "rock", "seabed_area")

/**
 * Der nächste Punkt im Umkreis von [radius] um den Tipp, oder -1. Die Punkte stehen als
 * x, y, x, y in Bildschirmpunkten. Was [nachrangig] ist, verliert gegen alles andere.
 */
internal fun treffer(
    x: Float, y: Float, punkte: FloatArray, radius: Float, nachrangig: (Int) -> Boolean = { false },
): Int {
    var bester = -1
    var wertung = Float.MAX_VALUE
    for (i in 0 until punkte.size / 2) {
        val d = hypot(punkte[2 * i] - x, punkte[2 * i + 1] - y)
        if (d > radius) continue
        val w = if (nachrangig(i)) d + radius else d
        if (w < wertung) { wertung = w; bester = i }
    }
    return bester
}

/** Abstand des Punkts von der Strecke a bis b, alles in Bildschirmpunkten. */
internal fun abstandZurStrecke(x: Float, y: Float, ax: Float, ay: Float, bx: Float, by: Float): Float {
    val dx = bx - ax
    val dy = by - ay
    val l2 = dx * dx + dy * dy
    val t = if (l2 == 0f) 0f else (((x - ax) * dx + (y - ay) * dy) / l2).coerceIn(0f, 1f)
    return hypot(ax + t * dx - x, ay + t * dy - y)
}
