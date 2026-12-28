package de.kewl.boatspeedy.ui

import android.graphics.ColorMatrixColorFilter
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.luminance
import org.osmdroid.views.MapView

/**
 * Farbmatrix für das helle Design (4 x 5, wie Android sie liest): alles etwas blasser,
 * Wasser kräftig blau, Wald und Wiesen bleiben grün, Weiß leicht gedämpft gegen Blenden. Die Werte sind an die Farben der OSM-Karte
 * angepasst, die Ergebnisse prüft MapColorsTest.
 */
internal fun blasseKarteMatrix(): FloatArray = floatArrayOf(
    2.193f, -0.336f, -1.099f, 0f, 45.6f,
    0.628f, 0.581f, -0.437f, 0f, 51.4f,
    0.117f, -0.007f, 0.673f, 0f, 52.8f,
    0f, 0f, 0f, 1f, 0f,
)

/**
 * Farbmatrix für das dunkle Design: Helligkeit umgekehrt, Wasser kräftig blau, das Umfeld
 * neutral dunkel und die großen Straßen ocker. Mehr Leuchten im Wasser macht die Straßen rot,
 * denn die Matrix wirkt immer auf die ganze Karte.
 */
internal fun dunkleKarteMatrix(): FloatArray = floatArrayOf(
    0.27f, -0.347f, -0.571f, 0f, 180.7f,
    -0.234f, -0.233f, -0.232f, 0f, 204.8f,
    -1.458f, -0.74f, 1.489f, 0f, 226.6f,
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
