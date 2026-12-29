package de.kewl.boatspeedy.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as BildCanvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.drawable.Drawable
import android.view.MotionEvent
import android.view.ViewConfiguration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import de.kewl.boatspeedy.R
import de.kewl.boatspeedy.nav.GeoBox
import de.kewl.boatspeedy.nav.LatLon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.geometry.LatLngQuad
import org.maplibre.android.location.LocationIndicatorLayer
import org.maplibre.android.location.LocationPropertyFactory
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapLibreMapOptions
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.offline.OfflineManager
import org.maplibre.android.storage.FileSource
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.layers.TransitionOptions
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.android.style.sources.ImageSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import java.io.File
import kotlin.math.hypot

/**
 * MapLibre zählt Zoomstufen für Kacheln von 512 Punkten, OpenStreetMap für 256. Dieselbe Ansicht
 * heißt dort 13 und hier 12. Die App rechnet überall wie OpenStreetMap, umgerechnet wird nur
 * in dieser Datei.
 */
private const val ZOOM_VERSATZ = 1.0

/** Platz für schon geladene Karte. Vektorkacheln sind klein, das reicht für viele Reviere. */
private const val KARTENSPEICHER = 200L * 1024 * 1024

/** Eine Karte mit ihrem Stil. [stil] ist null, solange er lädt oder gerade wechselt. */
internal class Karte(val view: MapView, val interaktiv: Boolean) {
    var map by mutableStateOf<MapLibreMap?>(null)
    var stil by mutableStateOf<Style?>(null)

    /** Zählt jede Kamerabewegung, damit eingeblendete Sprechblasen mitwandern. */
    val bewegung = mutableIntStateOf(0)

    /** Zählt Berührungen, danach erscheinen die Zoomknöpfe. */
    val beruehrt = mutableIntStateOf(0)

    /** Finger oder Kamerafahrt am Werk: Dann schiebt die Koppelnavigation nicht dazwischen. */
    var kameraBelegt = false
    var beimZiehen: () -> Unit = {}

    /**
     * Der Finger hat kurz getippt und ist wieder weg. Der eigentliche Klick kommt erst, wenn kein
     * Doppeltipp mehr folgen kann. In diese Pause passt [zeigeTreffer], danach deckt das Fenster alles zu.
     */
    var beimLoslassen: (PointF) -> Unit = {}
    private val bilder = HashMap<String, Bitmap>()

    /** Welches Bild an welcher Stelle steht, je Ebene. Nur für [druecke]. */
    private val gezeigt = HashMap<String, Map<String, String>>()

    /** Das Symbol, das gerade unter dem Finger nachgibt. */
    var druck by mutableStateOf<Druck?>(null)

    /** Um diese Stelle läuft gerade ein Ring, siehe [zeigeTreffer]. */
    var ring by mutableStateOf<Ring?>(null)

    val zoom: Double get() = (map?.cameraPosition?.zoom ?: 0.0) + ZOOM_VERSATZ

    /** Die Bootsebene des aktuellen Stils, siehe [bootszeichen]. */
    var boot by mutableStateOf<LocationIndicatorLayer?>(null)
        private set

    fun setzeStil(s: Style?) {
        bilder.clear()
        boot = null
        druck = null
        stil = s
    }

    /**
     * Der Stil, solange er gilt. MapLibre wirft, sobald man einen abgelösten anfasst, und beim
     * Start löst das Design der App oft sofort das des Systems ab. Nie über eine Wartestelle merken.
     */
    private val gueltig: Style? get() = stil?.takeIf { it.isFullyLoaded }

    /**
     * Setzt das Symbol für die eigene Position. Das Boot ist eine eigene Ebene: Sie wechselt im
     * selben Bild wie die Kamera. Als gewöhnliches Symbol käme es ein, zwei Bilder später an und
     * zitterte beim Folgen.
     */
    fun bootszeichen(res: Int) {
        val s = gueltig ?: return
        ContextCompat.getDrawable(view.context, res)?.let { s.addImage("boot", it.alsBild(view.context)) }
        if (boot != null) return
        boot = LocationIndicatorLayer("boot").also {
            it.setLocationTransition(TransitionOptions(0, 0))
            it.setBearingTransition(TransitionOptions(0, 0))
            it.setProperties(
                LocationPropertyFactory.bearingImage("boot"),
                LocationPropertyFactory.bearingImageSize(1f),
                LocationPropertyFactory.accuracyRadius(0f),
                LocationPropertyFactory.visibility("none"),
            )
            s.addLayer(it)
        }
    }

    fun setzeBoot(lat: Double, lon: Double, kurs: Float) {
        if (gueltig == null) return
        boot?.setProperties(
            LocationPropertyFactory.location(arrayOf(lat, lon, 0.0)),
            LocationPropertyFactory.bearing(kurs.toDouble()),
            LocationPropertyFactory.visibility("visible"),
        )
    }

    /** Der sichtbare Ausschnitt, null solange die Karte nicht vermessen ist. */
    fun ausschnitt(): GeoBox? {
        val m = map ?: return null
        if (view.width == 0 || view.height == 0) return null
        val b = m.projection.visibleRegion.latLngBounds
        return GeoBox(b.latitudeNorth, b.longitudeEast, b.latitudeSouth, b.longitudeWest)
            .takeIf { it.latNorth > it.latSouth && it.lonEast > it.lonWest }
    }

    fun springe(lat: Double, lon: Double, zoom: Double) {
        map?.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(lat, lon), zoom - ZOOM_VERSATZ))
    }

    fun fahre(lat: Double, lon: Double, zoom: Double) {
        val m = map ?: return
        kameraBelegt = true
        m.animateCamera(
            CameraUpdateFactory.newLatLngZoom(LatLng(lat, lon), zoom - ZOOM_VERSATZ), 600,
            object : MapLibreMap.CancelableCallback {
                override fun onCancel() { kameraBelegt = false }
                override fun onFinish() { kameraBelegt = false }
            },
        )
    }

    /** Passt den Bereich ein, mit Rand in Bildschirmpunkten. */
    fun zeigeBereich(punkte: List<LatLon>, rand: Int) {
        val m = map ?: return
        if (punkte.isEmpty()) return
        val b = LatLngBounds.from(
            punkte.maxOf { it.lat }, punkte.maxOf { it.lon }, punkte.minOf { it.lat }, punkte.minOf { it.lon },
        )
        val lage = m.getCameraForLatLngBounds(b, intArrayOf(rand, rand, rand, rand)) ?: return
        // Eine sehr kurze Spur nicht bis auf den letzten Meter aufblasen.
        springe(lage.target?.latitude ?: return, lage.target?.longitude ?: return, minOf(lage.zoom + ZOOM_VERSATZ, 18.0))
    }

    fun aufSchirm(lat: Double, lon: Double): PointF? = map?.projection?.toScreenLocation(LatLng(lat, lon))

    fun aufSchirm(orte: List<LatLon>): FloatArray {
        val p = map?.projection ?: return FloatArray(0)
        val aus = FloatArray(orte.size * 2)
        orte.forEachIndexed { i, o ->
            val s = p.toScreenLocation(LatLng(o.lat, o.lon))
            aus[2 * i] = s.x
            aus[2 * i + 1] = s.y
        }
        return aus
    }

    fun daten(quelle: String, objekte: List<Feature>) {
        if (quelle in DRUECKBAR) gezeigt[quelle] = objekte.associate { it.getStringProperty("ort") to it.getStringProperty("bild") }
        gueltig?.getSourceAs<GeoJsonSource>(quelle)?.setGeoJson(FeatureCollection.fromFeatures(objekte))
    }

    /** Meldet ein Symbol an, jedes nur einmal je Stil. */
    fun symbol(id: String, zeichnung: () -> Drawable?): String {
        val s = gueltig ?: return id
        if (id !in bilder) zeichnung()?.alsBild(view.context)?.let {
            bilder[id] = it
            s.addImage(id, it)
        }
        return id
    }

    /**
     * Zeigt, was der Tipp getroffen hat: Ein eigenes Symbol gibt nach. Seezeichen stecken fest im
     * Bild von OpenSeaMap, um sie läuft ein Ring.
     */
    fun zeigeTreffer(ort: LatLon) {
        val id = ortsname(ort.lat, ort.lon)
        val ebene = DRUECKBAR.firstOrNull { gezeigt[it]?.containsKey(id) == true }
        val bild = ebene?.let { bilder[gezeigt[it]?.get(id)] }
        if (ebene != null && bild != null) druck = Druck(ort, bild, ebene) else ring = Ring(ort)
    }

    /** Blendet das Symbol [verdeckt] aus und alle anderen ein. */
    fun verdecke(verdeckt: Druck?) {
        for (ebene in DRUECKBAR) {
            val deckung = if (verdeckt?.ebene != ebene) Expression.literal(1f) else Expression.switchCase(
                Expression.eq(Expression.get("ort"), Expression.literal(ortsname(verdeckt.ort.lat, verdeckt.ort.lon))),
                Expression.literal(0f), Expression.literal(1f),
            )
            gueltig?.getLayer(ebene)?.setProperties(PropertyFactory.iconOpacity(deckung))
        }
    }

    fun symbol(res: Int): String = symbol("res-$res") { ContextCompat.getDrawable(view.context, res) }

    fun sichtbar(ebene: String, an: Boolean) {
        gueltig?.getLayer(ebene)?.setProperties(PropertyFactory.visibility(if (an) "visible" else "none"))
    }

    /** Legt ein Bild (Radar, Blitze) auf seine Fläche, ohne Bild verschwindet es. */
    fun flaechenbild(id: String, bild: Bitmap?, box: GeoBox?, deckkraft: Float) {
        val s = gueltig ?: return
        if (bild == null || box == null || bild.isRecycled) {
            s.removeLayer(id)
            s.removeSource(id)
            return
        }
        val ecken = LatLngQuad(
            LatLng(box.latNorth, box.lonWest), LatLng(box.latNorth, box.lonEast),
            LatLng(box.latSouth, box.lonEast), LatLng(box.latSouth, box.lonWest),
        )
        val da = s.getSourceAs<ImageSource>(id)
        if (da != null) {
            da.setCoordinates(ecken)
            da.setImage(bild)
            return
        }
        s.addSource(ImageSource(id, ecken, bild))
        val ebene = RasterLayer(id, id).withProperties(
            PropertyFactory.rasterOpacity(deckkraft), PropertyFactory.rasterFadeDuration(0f),
        )
        s.addLayerBelow(ebene, if (id == EBENE_RADAR && s.getLayer(EBENE_BLITZE) != null) EBENE_BLITZE else EBENE_STROEMUNG)
    }
}

/** Absichtlich ohne Vergleich nach Inhalt: Derselbe Ort noch einmal getippt startet neu. */
internal class Ring(val ort: LatLon)

internal class Druck(val ort: LatLon, val bild: Bitmap, val ebene: String)

/** Ebenen mit antippbaren Symbolen, die oberste zuerst. */
private val DRUECKBAR = listOf("meldungen", "hindernisse")

private fun ortsname(lat: Double, lon: Double) = "$lat,$lon"

internal fun punkt(lat: Double, lon: Double, bild: String, vararg mehr: Pair<String, Any>): Feature =
    Feature.fromGeometry(Point.fromLngLat(lon, lat)).apply {
        addStringProperty("bild", bild)
        addStringProperty("ort", ortsname(lat, lon))
        mehr.forEach { (k, v) -> if (v is Number) addNumberProperty(k, v) else addStringProperty(k, v.toString()) }
    }

internal fun linie(orte: List<LatLon>, vararg mehr: Pair<String, Any>): Feature =
    Feature.fromGeometry(LineString.fromLngLats(orte.map { Point.fromLngLat(it.lon, it.lat) })).apply {
        mehr.forEach { (k, v) -> if (v is Number) addNumberProperty(k, v) else addStringProperty(k, v.toString()) }
    }

/** Mit der Dichte des Bildschirms versehen, sonst zeichnet MapLibre das Symbol falsch groß. */
internal fun Drawable.alsBild(context: Context): Bitmap =
    toBitmap(config = Bitmap.Config.ARGB_8888).apply { density = context.resources.displayMetrics.densityDpi }

/** Offener Winkel für die Fließrichtung, nach rechts zeigend: So legt MapLibre ihn an die Linie. */
private fun stroemungsWinkel(context: Context, farbe: Int): Bitmap {
    val d = context.resources.displayMetrics.density
    val k = (18 * d).toInt()
    return Bitmap.createBitmap(k, k, Bitmap.Config.ARGB_8888).apply {
        density = context.resources.displayMetrics.densityDpi
        val m = k / 2f
        val form = Path().apply { moveTo(m - 3 * d, m - 6 * d); lineTo(m + 3 * d, m); lineTo(m - 3 * d, m + 6 * d) }
        BildCanvas(this).drawPath(form, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = farbe
            style = Paint.Style.STROKE
            strokeWidth = 3f * d
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        })
    }
}

private var eingerichtet = false

/** Einmal je Start: Die geladene Karte gehört in den Cache, nicht in die Android-Sicherung. */
private fun richteEin(context: Context) {
    MapLibre.getInstance(context)
    if (eingerichtet) return
    eingerichtet = true
    val ort = File(context.cacheDir, "karte").apply { mkdirs() }
    FileSource.setResourcesCachePath(
        ort.absolutePath,
        object : FileSource.ResourcesCachePathChangeCallback {
            override fun onSuccess(path: String) {
                OfflineManager.getInstance(context).setMaximumAmbientCacheSize(KARTENSPEICHER, null)
            }
            override fun onError(message: String) = Unit
        },
    )
}

/**
 * Erzeugt die Karte und führt sie durch den Lebenslauf des Bildschirms. Kleine Vorschauen
 * ([interaktiv] = false) zeichnen in eine Textur: Nur die lässt sich in einer Liste mitrollen
 * und an runden Ecken beschneiden, kostet dafür etwas mehr.
 */
@SuppressLint("ClickableViewAccessibility")
@Composable
internal fun rememberKarte(interaktiv: Boolean): Karte {
    val context = LocalContext.current
    val dunkel = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val karte = remember {
        richteEin(context.applicationContext)
        val palette = if (dunkel) paletteNacht else paletteTag
        val optionen = MapLibreMapOptions.createFromAttributes(context)
            .textureMode(!interaktiv)
            .foregroundLoadColor(android.graphics.Color.parseColor(palette.land))
        Karte(MapView(context, optionen).apply { onCreate(null) }, interaktiv)
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, karte) {
        val view = karte.view
        val beobachter = LifecycleEventObserver { _, e ->
            when (e) {
                Lifecycle.Event.ON_START -> view.onStart()
                Lifecycle.Event.ON_RESUME -> view.onResume()
                Lifecycle.Event.ON_PAUSE -> view.onPause()
                Lifecycle.Event.ON_STOP -> view.onStop()
                else -> Unit
            }
        }
        lifecycle.addObserver(beobachter)
        onDispose {
            lifecycle.removeObserver(beobachter)
            // Beim Verlassen des Bildschirms läuft die Activity weiter, also selbst herunterfahren.
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) view.onPause()
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) view.onStop()
            karte.setzeStil(null)
            karte.map = null
            view.onDestroy()
        }
    }

    LaunchedEffect(karte) {
        // Der Kachelspeicher der früheren Karte, bis zu 600 MB, die niemand mehr liest.
        withContext(Dispatchers.IO) { File(context.cacheDir, "osmdroid").deleteRecursively() }
    }

    LaunchedEffect(karte) {
        karte.view.getMapAsync { m ->
            m.uiSettings.apply {
                isLogoEnabled = false
                isAttributionEnabled = false
                isCompassEnabled = false
                setAllGesturesEnabled(interaktiv)
                isTiltGesturesEnabled = false
                isRotateGesturesEnabled = false
            }
            m.setMaxZoomPreference(19.0)
            m.addOnCameraMoveStartedListener { grund ->
                if (grund == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE) karte.kameraBelegt = true
            }
            m.addOnCameraIdleListener { karte.kameraBelegt = false }
            m.addOnCameraMoveListener { karte.bewegung.intValue++ }
            karte.map = m
        }
        val spiel = ViewConfiguration.get(context).scaledTouchSlop
        var start: PointF? = null
        if (interaktiv) karte.view.setOnTouchListener { _, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    karte.beruehrt.intValue++
                    start = PointF(e.x, e.y)
                }
                MotionEvent.ACTION_MOVE -> {
                    start?.let { if (hypot(e.x - it.x, e.y - it.y) > spiel) start = null }
                    karte.beimZiehen()
                }
                MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_CANCEL -> start = null
                MotionEvent.ACTION_UP ->
                    if (e.eventTime - e.downTime < ViewConfiguration.getLongPressTimeout()) start?.let { karte.beimLoslassen(it) }
            }
            false
        }
    }

    LaunchedEffect(karte.map, dunkel) {
        val m = karte.map ?: return@LaunchedEffect
        karte.setzeStil(null)
        val palette = if (dunkel) paletteNacht else paletteTag
        m.setStyle(Style.Builder().fromJson(vektorStil(palette))) { s ->
            s.addImage("stroemung", stroemungsWinkel(context, palette.stroemung))
            karte.setzeStil(s)
        }
    }
    return karte
}

/** Die Karte selbst, dazu Zoomknöpfe nach einer Berührung und die geforderte Quellenangabe. */
@Composable
internal fun Kartenansicht(
    karte: Karte,
    modifier: Modifier,
    seezeichen: Boolean = false,
    blase: Pair<LatLon, String>? = null,
    beimSchliessen: () -> Unit = {},
) {
    Box(modifier) {
        AndroidView(factory = { karte.view }, modifier = Modifier.fillMaxSize())
        karte.druck?.let { Druecken(karte, it) }
        karte.ring?.let { Trefferring(karte, it) }
        if (blase != null) Sprechblase(karte, blase.first, blase.second, beimSchliessen)
        if (karte.interaktiv) {
            Zoomknoepfe(karte, Modifier.align(Alignment.CenterEnd).padding(end = 8.dp))
            Text(
                "OpenFreeMap © OpenMapTiles © OpenStreetMap" + if (seezeichen) " © OpenSeaMap" else "",
                fontSize = 9.sp,
                lineHeight = 11.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                    .padding(horizontal = 4.dp),
            )
        }
    }
}

/**
 * Das angetippte Symbol gibt nach und springt zurück. Gezeichnet wird es über der Karte, solange
 * ist das echte ausgeblendet: MapLibre legt die Symbole bei jeder neuen Größe neu an und ruckelte.
 */
@Composable
private fun Druecken(karte: Karte, druck: Druck) {
    var groesse by remember(druck) { mutableFloatStateOf(1f) }
    val bild = remember(druck) { druck.bild.asImageBitmap() }
    LaunchedEffect(druck) {
        karte.verdecke(druck)
        var eingedrueckt = false
        var zurueck = false
        animate(1f, 1f, animationSpec = keyframes {
            durationMillis = 240
            0.78f at 96
            1.07f at 180
        }) { g, _ ->
            groesse = g
            if (g < 0.85f) eingedrueckt = true
            // Ab hier deckt das gezeichnete Symbol das echte ganz zu, der Wechsel bleibt unsichtbar.
            if (eingedrueckt && !zurueck && g >= 1f) {
                zurueck = true
                karte.verdecke(null)
            }
        }
        if (!zurueck) karte.verdecke(null)
        delay(120)
        karte.druck = null
    }
    Canvas(Modifier.fillMaxSize()) {
        karte.bewegung.intValue
        val s = karte.aufSchirm(druck.ort.lat, druck.ort.lon) ?: return@Canvas
        val b = bild.width * groesse
        val h = bild.height * groesse
        translate(s.x - b / 2, s.y - h / 2) { scale(groesse, groesse, Offset.Zero) { drawImage(bild) } }
    }
}

/** Weiß mit dunklem Rand, damit der Ring auf Wasser und Land bei Tag und Nacht zu sehen ist. */
@Composable
private fun Trefferring(karte: Karte, ring: Ring) {
    var weit by remember(ring) { mutableFloatStateOf(0f) }
    LaunchedEffect(ring) {
        animate(0f, 1f, animationSpec = tween(320)) { w, _ -> weit = w }
        karte.ring = null
    }
    Canvas(Modifier.fillMaxSize()) {
        karte.bewegung.intValue
        val s = karte.aufSchirm(ring.ort.lat, ring.ort.lon) ?: return@Canvas
        val radius = (14 + 18 * weit).dp.toPx()
        // Erst zum Schluss verblassen, sonst sieht man ihn auf dem Wasser kaum.
        val deckung = ((1f - weit) * 2f).coerceAtMost(1f)
        drawCircle(Color(0xFF12323F), radius, Offset(s.x, s.y), deckung, Stroke(5.5.dp.toPx()))
        drawCircle(Color.White, radius, Offset(s.x, s.y), deckung, Stroke(3.dp.toPx()))
    }
}

@Composable
private fun Zoomknoepfe(karte: Karte, modifier: Modifier) {
    val scope = rememberCoroutineScope()
    var sichtbar by remember { mutableStateOf(false) }
    val beruehrt = karte.beruehrt.intValue
    LaunchedEffect(beruehrt) {
        if (beruehrt == 0) return@LaunchedEffect
        sichtbar = true
        delay(3_000)
        sichtbar = false
    }
    fun zoome(um: Int) {
        karte.beruehrt.intValue++
        val von = karte.zoom
        val bis = (Math.round(von) + um).toDouble().coerceIn(3.0, 20.0)
        scope.launch {
            animate(von.toFloat(), bis.toFloat(), animationSpec = tween(220)) { z, _ ->
                karte.map?.moveCamera(CameraUpdateFactory.zoomTo(z - ZOOM_VERSATZ))
            }
        }
    }
    AnimatedVisibility(sichtbar, modifier, enter = fadeIn(), exit = fadeOut()) {
        Column {
            SmallFloatingActionButton(onClick = { zoome(1) }) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.map_zoom_in))
            }
            SmallFloatingActionButton(onClick = { zoome(-1) }) {
                Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.map_zoom_out))
            }
        }
    }
}

/** Sprechblase am Punkt der Spur. Sie wandert mit der Karte, Tippen schließt sie. */
@Composable
private fun Sprechblase(karte: Karte, ort: LatLon, text: String, beimSchliessen: () -> Unit) {
    fun Modifier.am(mitte: Boolean) = layout { inhalt, grenzen ->
        val p = inhalt.measure(grenzen.copy(minWidth = 0, minHeight = 0))
        layout(p.width, p.height) {
            karte.bewegung.intValue
            karte.aufSchirm(ort.lat, ort.lon)?.let { s ->
                val y = if (mitte) s.y - p.height / 2f else s.y - p.height - 10.dp.toPx()
                p.place((s.x - p.width / 2f).toInt(), y.toInt())
            }
        }
    }
    Icon(painterResource(R.drawable.ic_track_dot), null, Modifier.am(mitte = true), tint = Color.Unspecified)
    Surface(
        modifier = Modifier.am(mitte = false).clickable(onClick = beimSchliessen),
        shape = RoundedCornerShape(10.dp),
        color = Color(0xF2FFFFFF),
        border = BorderStroke(1.dp, Color(0xFF1E88E5)),
    ) {
        Text(text, Modifier.padding(horizontal = 12.dp, vertical = 8.dp), color = Color(0xFF111111), fontSize = 13.sp)
    }
}
