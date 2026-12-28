package de.kewl.boatspeedy.ui

import android.graphics.ColorMatrixColorFilter
import org.osmdroid.views.MapView

/**
 * Farbmatrix für die Grundkarte (4 x 5, wie Android sie liest): alles blass, Wasser kräftig.
 *
 * Wasser ist fast als einziges deutlich blauer als rot. Rot und Grün sinken deshalb mit dem
 * Abstand Blau minus Rot. Warme Farben laufen dabei ins Helle, weil bei 255 Schluss ist.
 */
internal fun blasseKarteMatrix(): FloatArray {
    val saettigung = 0.35f
    val kontrast = 0.76f
    val heller = 62f
    val wasserRot = 1.7f
    val wasserGruen = 0.55f

    val grau = floatArrayOf(0.213f, 0.715f, 0.072f)
    val m = FloatArray(20)
    for (zeile in 0..2) {
        for (spalte in 0..2) {
            val eigen = if (zeile == spalte) saettigung else 0f
            m[zeile * 5 + spalte] = kontrast * (grau[spalte] * (1 - saettigung) + eigen)
        }
        m[zeile * 5 + 4] = heller
    }
    m[0] += wasserRot
    m[2] -= wasserRot
    m[5] += wasserGruen
    m[7] -= wasserGruen
    m[18] = 1f
    return m
}

/** Nur die Grundkarte. Seezeichen, Radar, Route und Marker behalten ihre Farben. */
internal fun MapView.blasseGrundkarte() {
    overlayManager.tilesOverlay.setColorFilter(ColorMatrixColorFilter(blasseKarteMatrix()))
}
