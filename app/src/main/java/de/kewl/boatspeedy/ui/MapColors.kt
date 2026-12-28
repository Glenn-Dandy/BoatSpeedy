package de.kewl.boatspeedy.ui

import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.luminance
import java.io.InputStream
import kotlin.math.abs
import kotlin.math.max
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.views.MapView

/** Wasserfläche der OSM-Karte (#AAD3DF). Ändert OSM sie, bleibt das Wasser nur blasser. */
private const val WASSER_R = 0xaa
private const val WASSER_G = 0xd3
private const val WASSER_B = 0xdf

/**
 * Rechnet einen Bildpunkt der OSM-Karte um. Wasser und blaue Schrift bekommen eigene Farben,
 * alles andere wird am Tag etwas blasser und nachts dunkel. Ein Farbfilter über die ganze
 * Karte kann das nicht: Kräftiges Wasser macht dort Uferwege blass und Straßen rot.
 */
internal fun kartenfarbe(argb: Int, dunkel: Boolean): Int {
    val r = argb shr 16 and 0xff
    val g = argb shr 8 and 0xff
    val b = argb and 0xff

    // Wie viel Wasser in dem Punkt steckt. Weich, damit Ufer keine Treppen bekommen.
    val abstand = max(abs(r - WASSER_R), max(abs(g - WASSER_G), abs(b - WASSER_B)))
    val wasser = ((26 - abstand) / 18f).coerceIn(0f, 1f)
    // Namen von Gewässern sind blauer als das Wasser selbst.
    val schrift = if (g > r) ((b - r - 60) / 36f).coerceIn(0f, 1f) else 0f

    val hell = 0.213f * r + 0.715f * g + 0.072f * b
    fun kanal(c: Int, tag: Int, nacht: Int, schriftTag: Int, schriftNacht: Int, blau: Int): Int {
        val land = if (dunkel) 28 + blau + (255 - hell) * 0.78f + (c - hell) * 0.45f
        else (hell + (c - hell) * 0.8f) * 0.84f + 36
        val mitSchrift = land + ((if (dunkel) schriftNacht else schriftTag) - land) * schrift
        val fertig = mitSchrift + ((if (dunkel) nacht else tag) - mitSchrift) * wasser
        return fertig.toInt().coerceIn(0, 255)
    }
    return (argb and 0xff000000.toInt()) or
        (kanal(r, 92, 26, 8, 140, 0) shl 16) or
        (kanal(g, 176, 64, 60, 185, 1) shl 8) or
        kanal(b, 220, 155, 125, 245, 4)
}

/**
 * Die OSM-Karte in den Farben der App. Der Name bleibt „Mapnik", damit schon geladene Kacheln
 * weiter gelten: Auf der Platte liegt immer das Original, gefärbt wird erst beim Lesen.
 */
private class Kartenquelle(private val dunkel: Boolean) : XYTileSource(
    "Mapnik", 0, 19, 256, ".png",
    arrayOf("https://tile.openstreetmap.org/"),
    TileSourceFactory.MAPNIK.copyrightNotice,
    TileSourceFactory.MAPNIK.tileSourcePolicy,
) {
    override fun getDrawable(aFilePath: String?): Drawable? = gefaerbt(super.getDrawable(aFilePath))

    override fun getDrawable(aFileInputStream: InputStream?): Drawable? =
        gefaerbt(super.getDrawable(aFileInputStream))

    private fun gefaerbt(kachel: Drawable?): Drawable? {
        val bild = (kachel as? BitmapDrawable)?.bitmap ?: return kachel
        if (!bild.isMutable || bild.config != Bitmap.Config.ARGB_8888) return kachel
        val punkte = IntArray(bild.width * bild.height)
        bild.getPixels(punkte, 0, bild.width, 0, 0, bild.width, bild.height)
        // Nachbarn haben meist dieselbe Farbe, dann reicht einmal rechnen.
        var vorher = punkte[0]
        var farbe = kartenfarbe(vorher, dunkel)
        for (i in punkte.indices) {
            if (punkte[i] != vorher) {
                vorher = punkte[i]
                farbe = kartenfarbe(vorher, dunkel)
            }
            punkte[i] = farbe
        }
        bild.setPixels(punkte, 0, bild.width, 0, 0, bild.width, bild.height)
        return kachel
    }
}

private val karteHell = Kartenquelle(dunkel = false)
private val karteDunkel = Kartenquelle(dunkel = true)

/**
 * Färbt die Grundkarte passend zum Design der App. Seezeichen, Radar, Route und Marker
 * behalten ihre Farben.
 */
@Composable
internal fun Kartenfarben(mapView: MapView) {
    val dunkel = MaterialTheme.colorScheme.background.luminance() < 0.5f
    // Vor dem ersten Zeichnen, sonst lüde die Karte erst Kacheln ohne Farbe.
    DisposableEffect(mapView, dunkel) {
        mapView.setTileSource(if (dunkel) karteDunkel else karteHell)
        onDispose { }
    }
}
