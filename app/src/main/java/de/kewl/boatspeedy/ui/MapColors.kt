package de.kewl.boatspeedy.ui

import android.graphics.ColorMatrixColorFilter
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.luminance
import org.osmdroid.views.MapView

/**
 * Farbmatrix für das helle Design (4 x 5, wie Android sie liest): alles blass, Wasser kräftig.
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

/**
 * Farbmatrix für das dunkle Design: Helligkeit umgekehrt, Farbtöne bleiben, Wasser leuchtet
 * blau. Die Werte sind so gewählt, dass aus dem Wasserblau der OSM-Karte (#AAD3DF) genau
 * #19609E wird und Schwarz zu heller Schrift.
 */
internal fun dunkleKarteMatrix(): FloatArray = floatArrayOf(
    0.527f, -0.772f, -0.555f, 0f, 222f,
    -0.876f, -0.193f, 0.269f, 0f, 226f,
    -1.795f, -0.772f, 1.767f, 0f, 232f,
    0f, 0f, 0f, 1f, 0f,
)

/**
 * Färbt die Grundkarte passend zum Design der App. Seezeichen, Radar, Route und Marker
 * behalten ihre Farben.
 */
@Composable
internal fun Kartenfarben(mapView: MapView) {
    val dunkel = MaterialTheme.colorScheme.background.luminance() < 0.5f
    LaunchedEffect(mapView, dunkel) {
        val matrix = if (dunkel) dunkleKarteMatrix() else blasseKarteMatrix()
        mapView.overlayManager.tilesOverlay.setColorFilter(ColorMatrixColorFilter(matrix))
        mapView.invalidate()
    }
}
