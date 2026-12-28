package de.kewl.boatspeedy.ui

import android.graphics.ColorMatrixColorFilter
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.luminance
import org.osmdroid.views.MapView

/**
 * Farbmatrix für das helle Design (4 x 5, wie Android sie liest): alles blasser, Wasser
 * kräftig blau, Wald und Wiesen bleiben grün. Die Werte sind an die Farben der OSM-Karte
 * angepasst, die Ergebnisse prüft MapColorsTest.
 */
internal fun blasseKarteMatrix(): FloatArray = floatArrayOf(
    2.091f, -0.232f, -1.191f, 0f, 77.5f,
    0.762f, 0.479f, -0.565f, 0f, 83f,
    0.281f, 0.001f, 0.41f, 0f, 83f,
    0f, 0f, 0f, 1f, 0f,
)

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
