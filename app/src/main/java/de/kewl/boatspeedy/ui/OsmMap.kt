package de.kewl.boatspeedy.ui

import android.graphics.Bitmap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.Kayaking
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import de.kewl.boatspeedy.R
import de.kewl.boatspeedy.nav.DeadReckoner
import de.kewl.boatspeedy.nav.GeoBox
import de.kewl.boatspeedy.nav.LatLon
import de.kewl.boatspeedy.nav.ObstacleKind
import de.kewl.boatspeedy.nav.SeamarkSource
import de.kewl.boatspeedy.trip.TrackPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.location.LocationIndicatorLayer
import org.maplibre.android.location.LocationPropertyFactory
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.TransitionOptions
import org.maplibre.geojson.Feature
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon

/** Eine Stelle, zu der die Karte einmal hinschieben soll. */
data class FocusRequest(val key: Int, val lat: Double, val lon: Double)

/** So weit wird hineingezoomt, wenn die Karte zu einer Stelle springt. */
private const val FOCUS_ZOOM = 14.0

/**
 * Die Karte (MapLibre) mit Spur, Route, Seezeichen, Pegeln und Position. [interactive] = false
 * ist die Vorschau im Dashboard, dort regelt die aufrufende Seite das Antippen.
 */
@Composable
fun OsmMap(
    points: List<TrackPoint>,
    currentLat: Double?,
    currentLon: Double?,
    interactive: Boolean,
    modifier: Modifier = Modifier,
    /** Das Positionssymbol, siehe [positionsSymbol]. */
    positionIcon: Int = R.drawable.ic_nav_arrow,
    zoom: Double = 16.0,
    follow: Boolean = true,
    onUserPan: () -> Unit = {},
    bubbleText: ((TrackPoint) -> String)? = null,
    showRadar: Boolean = false,
    /** Die geladenen Frames der Radarschleife, nach ihrer Stelle in der Schleife. */
    radarGrids: Map<Int, RadarGrid> = emptyMap(),
    /** Wie viele Frames die Schleife hat, auch die noch nicht geladenen. */
    radarFrameCount: Int = 0,
    /** Wechselt mit jedem Vorhersagelauf; dann gilt nichts Gerechnetes mehr. */
    radarRunKey: Long = 0L,
    radarFrameIndex: Int = 0,
    showLightning: Boolean = false,
    /** Langer Druck auf die Karte, für das Setzen eines Ziels. */
    onLongPress: ((Double, Double) -> Unit)? = null,
    /** Kurzer Druck auf die Karte, für die Auskunft zu einem Seezeichen. */
    onTap: ((Double, Double) -> Unit)? = null,
    /** Weg zum Ziel (Luftlinie oder Route); leer = kein Ziel gesetzt. */
    navPath: List<LatLon> = emptyList(),
    /** Der Abschnitt entlang des Fahrwassers; davor und danach wird frei gefahren. */
    navWaterPath: List<LatLon> = emptyList(),
    /**
     * Abschnitte der Route mit allgemeinem Bootsverbot. Werden rot über die Route gelegt:
     * Eine Kilometerzahl sagt, wie viel gesperrt ist, aber nicht wo.
     */
    navBlockedPaths: List<List<LatLon>> = emptyList(),
    /** Stücke der Route, die über Land getragen werden. */
    navPortagePaths: List<List<LatLon>> = emptyList(),
    /** Kurs über Grund in Grad; dreht den Positionsmarker in Fahrtrichtung. */
    courseDeg: Float? = null,
    /** Fahrt über Grund in m/s, damit rechnet die Koppelnavigation zwischen den Fixes. */
    speedMs: Float? = null,
    /**
     * Zähler zum einmaligen Zurückspringen auf die eigene Position. Gedacht für Karten,
     * die der Position nicht folgen: dort schiebt man weit weg und findet sonst nicht
     * zurück. Jede Erhöhung mittet einmal ein, ohne das Folgen einzuschalten.
     */
    recenterKey: Int = 0,
    /** Schleusen und Wehre auf der Route. */
    obstacles: List<de.kewl.boatspeedy.nav.Obstacle> = emptyList(),
    /** Flüsse im Blickfeld, stromab geordnet, für die Winkel der Fließrichtung. */
    flowRivers: List<List<LatLon>> = emptyList(),
    /** Antippen eines Hindernisses, für die Auskunft zu einer Schleuse. */
    onObstacle: ((de.kewl.boatspeedy.nav.Obstacle) -> Unit)? = null,
    /** Hindernisse mit Meldungen, die auch ohne eigene Angaben antippbar sind. */
    obstaclesWithNotices: Set<de.kewl.boatspeedy.nav.Obstacle> = emptySet(),
    /** Tonnen, Baken und Hinweiszeichen von OpenSeaMap einblenden. */
    showSeamarks: Boolean = false,
    /** Geschwindigkeitszeichen mit ihrem Wert; die Kacheln zeigen nur das leere Schild. */
    speedSigns: List<de.kewl.boatspeedy.nav.SpeedSign> = emptyList(),
    /** Antippbare Seezeichen aus den Kartendaten, die Kacheln selbst sind nur Bilder. */
    seamarks: List<de.kewl.boatspeedy.nav.SeamarkPoi> = emptyList(),
    /** Antippen eines Seezeichens. Ohne ist es nicht antippbar. */
    onSeamark: ((de.kewl.boatspeedy.nav.SeamarkInfo) -> Unit)? = null,
    /** Pegel der WSV mit Wasserstand. */
    gauges: List<de.kewl.boatspeedy.nav.Gauge> = emptyList(),
    onGauge: ((de.kewl.boatspeedy.nav.Gauge) -> Unit)? = null,
    /** Schifffahrtsmeldungen von ELWIS. */
    notices: List<de.kewl.boatspeedy.nav.WaterNotice> = emptyList(),
    onNotice: ((de.kewl.boatspeedy.nav.WaterNotice) -> Unit)? = null,
    /**
     * Einmal zu einer Stelle schieben, etwa zu einer Meldung. Jede neue Anfrage (neuer
     * [FocusRequest.key]) schiebt einmal, unter Zoom 14 wird dabei hineingezoomt.
     */
    focus: FocusRequest? = null,
    /**
     * Wohin die Karte geht, solange es keine Position gibt, und mit welchem Zoom. `null`
     * heißt warten. Die Wetteransicht braucht keinen Fix: Ohne Position blieb sie leer, das
     * Radar erschien nie, und drinnen ohne GPS ist genau dort, wo man nach dem Wetter sieht.
     */
    fallbackCenter: LatLon? = null,
    fallbackZoom: Double = 6.0,
    /** Festgelegter Startpunkt einer geplanten Strecke; null = es wird ab Boot gerechnet. */
    planStart: de.kewl.boatspeedy.nav.LatLon? = null,
    /** Norden oben, oder die Karte in Fahrtrichtung drehen. */
    orientation: de.kewl.boatspeedy.data.MapOrientation =
        de.kewl.boatspeedy.data.MapOrientation.NORTH,
    /**
     * Nimmt entgegen, wie die Karte gerade steht, für die Kompassnadel daneben.
     *
     * Bewusst ein Zustandswert statt einer Rückmeldung: Er wird bei jedem Bild gesetzt,
     * und ein Aufruf nach oben würde damit sechzigmal in der Sekunde den halben Bildschirm
     * neu zusammensetzen lassen. Wer ihn erst in der Zeichenphase liest, kommt ohne aus.
     */
    mapRotation: androidx.compose.runtime.MutableFloatState? = null,
    /**
     * Meldet den sichtbaren Ausschnitt samt Zoomstufe, aber nur, wenn er sich wirklich
     * geändert hat. Bei jedem Durchlauf zu melden würde den ganzen Bildschirm im
     * Sekundentakt neu zeichnen lassen, ohne dass sich etwas bewegt hat.
     */
    onViewport: ((de.kewl.boatspeedy.nav.GeoBox, Double) -> Unit)? = null,
) {
    val context = LocalContext.current
    val dichte = context.resources.displayMetrics.density
    val karte = rememberKarte(interactive)
    val stil = karte.stil

    var centered by remember { mutableStateOf(false) }
    // Steht die Karte auf dem Ersatzort, weil noch keine Position da war? Dann springt sie
    // zur ersten Position, solange niemand sie verschoben hat.
    var onFallback by remember { mutableStateOf(false) }
    LaunchedEffect(fallbackCenter, karte.map) {
        val f = fallbackCenter ?: return@LaunchedEffect
        if (karte.map == null) return@LaunchedEffect
        delay(FALLBACK_WAIT_MS)
        if (!centered) {
            karte.springe(f.lat, f.lon, fallbackZoom)
            centered = true
            onFallback = true
        }
    }
    DisposableEffect(onUserPan) {
        karte.beimZiehen = {
            onUserPan()
            onFallback = false
        }
        onDispose { }
    }

    /* ---------------------------- Radar und Blitze ---------------------------- */

    var lightningPng by remember { mutableStateOf<ByteArray?>(null) }
    // Zähler für das *Darstellungsfenster*. Steigt, wenn sich der Blick so weit geändert
    // hat, dass neu gerechnet werden soll, ohne Netzverkehr.
    var windowEpoch by remember { mutableIntStateOf(0) }
    var renderWindow by remember { mutableStateOf<MercatorBox?>(null) }
    // Fertig gerechnete Frames für das aktuelle Fenster, mit der Fläche, auf der sie
    // sitzen. Ohne den Zwischenspeicher wird bei jedem Wechsel neu interpoliert, beim
    // Schieben des Reglers reiht sich das auf und ruckelt.
    val renderedFrames = remember(radarRunKey) { mutableMapOf<Int, Triple<Int, Bitmap, GeoBox>>() }
    // Welcher Frame gerade auf der Karte liegt (-1 = keiner), zu welchem Fenster, Lauf und
    // Stil. Fehlt eines davon, bliebe nach dessen Wechsel das alte Bild stehen oder gar keins.
    var shownFrame by remember { mutableIntStateOf(-1) }
    var shownEpoch by remember { mutableIntStateOf(-1) }
    var shownRun by remember { mutableLongStateOf(0L) }
    var shownStil by remember { mutableStateOf<Style?>(null) }
    var lightningArea by remember { mutableStateOf<MercatorBox?>(null) }

    fun zeigeRadar(idx: Int, run: Long, bild: Bitmap, box: GeoBox) {
        karte.flaechenbild(EBENE_RADAR, bild, box, RADAR_ALPHA / 255f)
        shownFrame = idx
        shownEpoch = windowEpoch
        shownRun = run
        shownStil = karte.stil
    }

    val viewportListener = rememberUpdatedState(onViewport)
    LaunchedEffect(karte) {
        while (!awaitMapReady(karte) { centered }) delay(500)
        var lastBox: GeoBox? = null
        var lastZoom = Double.NaN
        while (true) {
            val cb = viewportListener.value
            val box = karte.ausschnitt()
            if (cb != null && box != null) {
                val zoom = karte.zoom
                // Der Zoom ist stufenlos: Auch wer langsam über eine ganze Stufe zieht, soll
                // die Zeichen bekommen, die ab dort erscheinen.
                val moved = lastBox?.contains(box) != true ||
                    kotlin.math.abs(zoom - lastZoom) >= 0.5 ||
                    kotlin.math.floor(zoom) != kotlin.math.floor(lastZoom)
                if (moved) {
                    lastBox = box
                    lastZoom = zoom
                    cb(box, zoom)
                }
            }
            delay(700)
        }
    }

    // Merkt, wenn der Blick das gerechnete Fenster verlässt oder deutlich näher
    // herangeht → neu rechnen. Geholt wird dabei nichts: die Bilder decken ohnehin
    // das ganze Gebiet ab.
    LaunchedEffect(showRadar) {
        if (!showRadar) {
            karte.flaechenbild(EBENE_RADAR, null, null, 0f)
            shownFrame = -1
            return@LaunchedEffect
        }
        while (!awaitMapReady(karte) { centered }) delay(500)
        while (true) {
            val now = karte.ausschnitt()?.toMercator()
            if (now != null) {
                val w = renderWindow
                // Verglichen wird gegen das unbeschnittene Fenster. Gegen das auf das
                // Radargebiet beschnittene verglichen wäre die Bedingung an der Grenze
                // Deutschlands nie erfüllbar, es würde alle 400 ms neu gerechnet.
                val wanderedOff = w == null || !w.contains(now)
                val zoomedIn = w != null && now.width > 0 && w.width / now.width > 2.2
                if (wanderedOff || zoomedIn) {
                    renderWindow = now.expand(RENDER_PAD)
                    windowEpoch++
                }
            }
            delay(400)
        }
    }

    // Die Frames für das aktuelle Fenster im Voraus rechnen, solange niemand hinschaut.
    // Sonst rechnet der erste Durchlauf der Schleife bei jedem Wechsel neu und ruckelt.
    // Vom gezeigten Frame aus vorwärts: in dieser Folge spielt die Schleife sie ab.
    LaunchedEffect(showRadar, radarRunKey, radarGrids.size, windowEpoch) {
        if (!showRadar || radarFrameCount == 0) return@LaunchedEffect
        val window = renderWindow ?: return@LaunchedEffect
        val epoch = windowEpoch
        val start = radarFrameIndex.coerceIn(0, radarFrameCount - 1)
        for (k in 0 until radarFrameCount) {
            val i = (start + k) % radarFrameCount
            if (renderedFrames[i]?.first == epoch) continue
            if (epoch != windowEpoch) return@LaunchedEffect // Blick hat sich weitergedreht
            val grid = radarGrids[i] ?: continue
            val made = withContext(Dispatchers.Default) { buildFrame(grid, window) } ?: continue
            renderedFrames[i] = Triple(epoch, made.first, made.second)
            trimRendered(renderedFrames, shownFrame)
        }
    }

    // Blitze (nur Ist-Zeit).
    LaunchedEffect(showLightning, windowEpoch) {
        if (!showLightning) { lightningPng = null; return@LaunchedEffect }
        while (!awaitMapReady(karte) { centered }) delay(500)
        val view = karte.ausschnitt()?.toMercator() ?: return@LaunchedEffect
        val area = view.expand(RADAR_PAD).clampToWorld()
        val px = radarPixels(area, area.toGeoBox().centerLat)
        lightningArea = area
        lightningPng = withContext(Dispatchers.IO) {
            fetchRadarPng(DWD_LIGHTNING_LAYER, null, area, px.first, px.second)
        }
    }

    // Fehlt der gezeigte Frame noch, bleibt das bisherige Bild stehen, sonst blinkt die
    // Schleife leer. Neu angestoßen wird nur, wenn der gezeigte Frame ankommt, nicht bei jedem
    // anderen: Sonst brach jeder ankommende Frame das Rechnen des ersten ab.
    val shownReady = radarGrids.containsKey(radarFrameIndex)
    LaunchedEffect(showRadar, radarFrameIndex, shownReady, windowEpoch, radarRunKey, stil) {
        if (!showRadar || radarFrameCount == 0 || stil == null) return@LaunchedEffect
        val idx = radarFrameIndex.coerceIn(0, radarFrameCount - 1)
        if (idx == shownFrame && shownEpoch == windowEpoch && shownRun == radarRunKey && shownStil === stil) {
            return@LaunchedEffect
        }
        val window = renderWindow ?: return@LaunchedEffect

        // Schon gerechnet? Dann sofort zeigen, ohne Umweg über einen Hintergrundlauf,
        // damit das Durchschieben des Reglers unmittelbar folgt.
        renderedFrames[idx]?.takeIf { it.first == windowEpoch }?.let { (_, bmp, box) ->
            zeigeRadar(idx, radarRunKey, bmp, box)
            return@LaunchedEffect
        }

        val grid = radarGrids[idx] ?: return@LaunchedEffect
        val run = radarRunKey
        val made = withContext(Dispatchers.Default) { buildFrame(grid, window) } ?: return@LaunchedEffect
        renderedFrames[idx] = Triple(windowEpoch, made.first, made.second)
        trimRendered(renderedFrames, idx)
        zeigeRadar(idx, run, made.first, made.second)
    }

    LaunchedEffect(lightningPng, stil) {
        val bmp = lightningPng?.let { withContext(Dispatchers.Default) { decodeRadar(it) } }
        karte.flaechenbild(EBENE_BLITZE, bmp, lightningArea?.toGeoBox(), 1f)
    }

    /* ---------------------------- Linien und Symbole ---------------------------- */

    LaunchedEffect(stil, showSeamarks) { karte.sichtbar(EBENE_SEEZEICHEN, showSeamarks) }

    LaunchedEffect(stil, flowRivers) {
        karte.daten("stroemung", flowRivers.filter { it.size >= 2 }.map { linie(it) })
    }

    LaunchedEffect(stil, points) {
        karte.daten(
            "spur",
            if (points.size < 2) emptyList()
            else listOf(linie(points.map { LatLon(it.lat, it.lon) }, "farbe" to "#1E88E5", "breite" to 9f / dichte)),
        )
    }

    // Die Zielfahne und der Start einer geplanten Strecke: Ohne ihn sieht man der Strecke
    // nicht an, worauf sie sich bezieht.
    LaunchedEffect(stil, navPath.lastOrNull(), planStart) {
        val fahne = karte.symbol(R.drawable.ic_dest_flag)
        karte.daten(
            "fahnen",
            listOfNotNull(
                navPath.takeIf { it.size >= 2 }?.last()?.let {
                    punkt(it.lat, it.lon, fahne, "anker" to "bottom-left", "deckung" to 1f)
                },
                planStart?.let { punkt(it.lat, it.lon, fahne, "anker" to "bottom", "deckung" to 0.75f) },
            ),
        )
    }

    // Gestrichelt, wo man selbst navigiert (Anfahrt und Auslauf), durchgezogen entlang des
    // Fahrwassers. Darüber rot das Bootsverbot und grün gestrichelt das Umtragen.
    LaunchedEffect(stil, navPath, navWaterPath, navBlockedPaths, navPortagePaths) {
        val wege = listOf("frei" to navPath, "fahrwasser" to navWaterPath) +
            navBlockedPaths.map { "gesperrt" to it } + navPortagePaths.map { "umtragen" to it }
        karte.daten("route", wege.filter { it.second.size >= 2 }.map { (art, zug) -> linie(zug, "art" to art) })
    }

    // Die Kacheln zeichnen das Geschwindigkeitsschild leer, unseres liegt darauf und trägt die Zahl.
    LaunchedEffect(stil, speedSigns, showSeamarks) {
        karte.daten(
            "schilder",
            if (!showSeamarks) emptyList()
            else speedSigns.map { z -> punkt(z.lat, z.lon, karte.symbol("tempo-${z.kmh}") { speedSignDrawable(context, z.kmh) }) },
        )
    }

    LaunchedEffect(stil, obstacles, showSeamarks) {
        karte.daten(
            "hindernisse",
            obstacles.mapNotNull { o ->
                val bild = when (o.kind) {
                    // Eine Brücke, ein Schild: OpenSeaMap zeichnet die Höhe schon in die Kachel.
                    // Antippen lässt sich die Brücke trotzdem.
                    ObstacleKind.BRIDGE -> when {
                        showSeamarks -> return@mapNotNull null
                        o.clearanceHeightM != null ->
                            karte.symbol("hoehe-${o.clearanceHeightM}") { bridgeHeightDrawable(context, o.clearanceHeightM) }
                        else -> karte.symbol(R.drawable.ic_marker_bridge)
                    }
                    ObstacleKind.WEIR, ObstacleKind.DAM -> karte.symbol(R.drawable.ic_marker_weir)
                    ObstacleKind.LANDING -> karte.symbol(R.drawable.ic_marker_landing)
                    ObstacleKind.POWER -> karte.symbol(R.drawable.ic_marker_power)
                    else -> karte.symbol(R.drawable.ic_marker_lock)
                }
                punkt(o.lat, o.lon, bild)
            },
        )
    }

    // Pegel mit ihrem Wasserstand und Meldungen von ELWIS.
    LaunchedEffect(stil, gauges, notices) {
        karte.daten(
            "meldungen",
            gauges.map { g ->
                punkt(g.lat, g.lon, karte.symbol("pegel-${g.level}-${g.valueCm}") { gaugeDrawable(context, g.valueCm, g.level) })
            } + notices.map { n ->
                val bild = if (n.isClosure) R.drawable.ic_marker_notice_closed else R.drawable.ic_marker_notice
                punkt(n.anchor.lat, n.anchor.lon, karte.symbol(bild))
            },
        )
    }

    /* ---------------------------- Antippen ---------------------------- */

    // Seezeichen zeichnet die Kachel. Was es ist, steht in den Kartendaten auf dem Gerät.
    val zeichen = remember(seamarks) {
        // Die Auskunft in der Sprache der App: Deutsch nur, wenn die App deutsch spricht.
        val englisch = context.resources.configuration.locales[0].language != "de"
        seamarks.mapNotNull { poi ->
            SeamarkSource.describe(poi.tags, englisch)?.let { Triple(LatLon(poi.lat, poi.lon), it, poi.tags["seamark:type"]) }
        }
    }
    var blase by remember { mutableStateOf<Pair<LatLon, String>?>(null) }

    /**
     * Wem gilt der Tipp? Dem nächsten Pegel, Bauwerk oder der nächsten Meldung, danach erst den
     * Seezeichen: An einer Schleuse liegen oft Hafen, Slip und Tonne und fingen ihn sonst ab.
     */
    val getippt = fun(ort: LatLng) {
        val tipp = karte.aufSchirm(ort.latitude, ort.longitude) ?: return
        val radius = TIPP_SYMBOL_DP * dichte
        fun suche(orte: List<LatLon>, r: Float = radius, nachrangig: (Int) -> Boolean = { false }) =
            treffer(tipp.x, tipp.y, karte.aufSchirm(orte), r, nachrangig)

        // Nur was zu sagen hat, ist antippbar. Ein Tor ohne Merkmale öffnete ein leeres Fenster.
        val ziele = ArrayList<Pair<LatLon, () -> Unit>>()
        if (onGauge != null) gauges.forEach { g -> ziele += LatLon(g.lat, g.lon) to { onGauge(g) } }
        if (onNotice != null) notices.forEach { n -> ziele += LatLon(n.anchor.lat, n.anchor.lon) to { onNotice(n) } }
        if (onObstacle != null) obstacles.forEach { o ->
            if (o.hasInfo || o in obstaclesWithNotices) ziele += LatLon(o.lat, o.lon) to { onObstacle(o) }
        }
        val i = suche(ziele.map { it.first })
        if (i >= 0) return ziele[i].second()

        if (onSeamark != null) {
            val z = suche(zeichen.map { it.first }, TIPP_SEEZEICHEN_DP * dichte) { zeichen[it].third in NEBENZEICHEN }
            if (z >= 0) return onSeamark(zeichen[z].second)
        }
        if (bubbleText != null) {
            karte.spurpunkt(points, tipp, dichte)?.let {
                blase = LatLon(it.lat, it.lon) to bubbleText(it)
                return
            }
        }
        onTap?.invoke(ort.latitude, ort.longitude)
    }
    val beimTippen = rememberUpdatedState(getippt)
    val beimHalten = rememberUpdatedState(onLongPress)
    DisposableEffect(karte.map) {
        val m = karte.map
        val kurz = MapLibreMap.OnMapClickListener { beimTippen.value(it); true }
        val lang = MapLibreMap.OnMapLongClickListener { beimHalten.value?.invoke(it.latitude, it.longitude); true }
        if (interactive) {
            m?.addOnMapClickListener(kurz)
            m?.addOnMapLongClickListener(lang)
        }
        onDispose {
            m?.removeOnMapClickListener(kurz)
            m?.removeOnMapLongClickListener(lang)
        }
    }

    /* ---------------------------- Position und Kamera ---------------------------- */

    /**
     * Der Marker gleitet, statt von Fix zu Fix zu wandern.
     *
     * Interpoliert man zwischen zwei Messungen, läuft der Marker auf eine Stelle zu, an
     * der man längst vorbei ist, und setzt danach neu an. Hier rechnet [DeadReckoner] aus Fahrt
     * und Kurs fortlaufend weiter und zieht die Schätzung bei jeder Messung sanft nach.
     *
     * Gezeichnet wird im Takt des Bildschirms, nicht in einer festen 16-ms-Schleife.
     */
    val reckoner = remember { DeadReckoner() }

    LaunchedEffect(focus?.key, karte.map != null) {
        val f = focus ?: return@LaunchedEffect
        karte.fahre(f.lat, f.lon, maxOf(karte.zoom, FOCUS_ZOOM))
    }
    LaunchedEffect(recenterKey) {
        if (recenterKey <= 0) return@LaunchedEffect
        val la = reckoner.lat ?: currentLat ?: return@LaunchedEffect
        val lo = reckoner.lon ?: currentLon ?: return@LaunchedEffect
        karte.fahre(la, lo, karte.zoom)
    }
    LaunchedEffect(currentLat, currentLon, courseDeg, speedMs) {
        if (currentLat == null || currentLon == null) return@LaunchedEffect
        reckoner.onFix(currentLat, currentLon, courseDeg, speedMs, System.currentTimeMillis())
    }

    // Das Boot ist eine eigene Ebene: Sie wechselt im selben Bild wie die Kamera. Als
    // gewöhnliches Symbol käme es ein, zwei Bilder später an und zitterte beim Folgen.
    var boot by remember { mutableStateOf<LocationIndicatorLayer?>(null) }
    LaunchedEffect(stil, positionIcon) {
        val s = stil
        if (s == null) { boot = null; return@LaunchedEffect }
        ContextCompat.getDrawable(context, positionIcon)?.let { s.addImage("boot", it.alsBild(context)) }
        boot = s.getLayerAs<LocationIndicatorLayer>("boot") ?: LocationIndicatorLayer("boot").also {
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

    /**
     * Wohin oben auf der Karte zeigt: in Fahrtrichtung oder nach Norden.
     *
     * Genommen wird der geglättete Kurs aus [DeadReckoner], der rohe kommt einmal je Sekunde
     * und drehte die Karte in Stufen. Solange es noch keine Schätzung gibt, zählt der rohe.
     */
    val obenDeg = fun(): Double {
        if (orientation != de.kewl.boatspeedy.data.MapOrientation.COURSE || currentLat == null) return 0.0
        return (if (reckoner.lat != null) reckoner.headingDeg else courseDeg ?: 0f).toDouble()
    }

    /**
     * Setzt Position, Kartendrehung und Bootsrichtung in einem Zug.
     *
     * Ein Wert, keine lokale Funktion: Verweise auf lokale Funktionen gelten als gleich, auch wenn
     * sie andere Werte sehen, und `rememberUpdatedState` behielte dann die erste Fassung.
     */
    val male = fun() {
        val m = karte.map ?: return
        val la = reckoner.lat
        val lo = reckoner.lon
        if (la != null && lo != null && karte.stil != null) {
            boot?.setProperties(
                LocationPropertyFactory.location(arrayOf(la, lo, 0.0)),
                LocationPropertyFactory.bearing(reckoner.headingDeg.toDouble()),
                LocationPropertyFactory.visibility("visible"),
            )
        }
        val oben = obenDeg()
        if (!karte.kameraBelegt) {
            val folgt = follow && centered && la != null && lo != null
            val gedreht = kotlin.math.abs(de.kewl.boatspeedy.nav.shortestTurn(m.cameraPosition.bearing.toFloat(), oben.toFloat())) > 0.01f
            if (folgt || gedreht) {
                m.cameraPosition = CameraPosition.Builder(m.cameraPosition).bearing(oben)
                    .apply { if (folgt) target(LatLng(la!!, lo!!)) }
                    .build()
            }
        }
        mapRotation?.floatValue = -m.cameraPosition.bearing.toFloat()
    }

    // Beim Folgen zoomt ein Doppeltipp auf das Boot, sonst auf die Stelle unter dem Finger.
    LaunchedEffect(karte.map, follow) {
        karte.kameraBelegt = false
        karte.map?.uiSettings?.setFocalPoint(
            if (follow) android.graphics.PointF(karte.view.width / 2f, karte.view.height / 2f).takeIf { it.x > 0f } else null,
        )
    }

    val maleJetzt = rememberUpdatedState(male)
    LaunchedEffect(karte.map, boot, currentLat == null, orientation, follow, centered) {
        if (karte.map == null) return@LaunchedEffect
        // Einmal gleich: Wer steht und umschaltet, wartet sonst auf die nächste Messung.
        maleJetzt.value()
        if (currentLat == null) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            // Steht alles still, kostet das Zeichnen nur Strom.
            if (!reckoner.isBusy(System.currentTimeMillis())) {
                lastNanos = 0L
                delay(200)
                continue
            }
            withFrameNanos { now ->
                val dt = if (lastNanos == 0L) 0.0 else (now - lastNanos) / 1_000_000_000.0
                lastNanos = now
                if (dt > 0.0) reckoner.advance(dt, System.currentTimeMillis())
                maleJetzt.value()
            }
        }
    }

    LaunchedEffect(karte.map, points.isEmpty(), currentLat, currentLon) {
        if (karte.map == null) return@LaunchedEffect
        val ziel = if (currentLat != null && currentLon != null) LatLon(currentLat, currentLon)
        else points.lastOrNull()?.let { LatLon(it.lat, it.lon) }
        // Nur das erste Einmitten passiert hier. Danach führt der Bildlauf oben die Karte
        // an der geglätteten Position nach, zwei Stellen kämen sich in die Quere.
        if (ziel != null && (!centered || onFallback)) {
            karte.springe(ziel.lat, ziel.lon, zoom)
            centered = true
            onFallback = false
        }
    }

    Kartenansicht(karte, modifier, seezeichen = showSeamarks, blase = blase, beimSchliessen = { blase = null })
}

/** Der Punkt der Spur unter dem Finger, oder null, wenn daneben getippt wurde. */
internal fun Karte.spurpunkt(points: List<TrackPoint>, tipp: android.graphics.PointF, dichte: Float): TrackPoint? {
    val ort = map?.projection?.fromScreenLocation(tipp) ?: return null
    val i = nearestIndex(points, ort.latitude, ort.longitude)
    if (i < 0) return null
    val xy = aufSchirm(points.subList(maxOf(0, i - 1), minOf(points.size, i + 2)).map { LatLon(it.lat, it.lon) })
    val nah = (0 until xy.size / 2 - 1).any {
        abstandZurStrecke(tipp.x, tipp.y, xy[2 * it], xy[2 * it + 1], xy[2 * it + 2], xy[2 * it + 3]) <= 20 * dichte
    }
    return points[i].takeIf { nah }
}

/** Karte für die Anker-Wache: Ankerpunkt, Radius-Kreis und aktuelle Bootsposition. */
@Composable
fun AnchorMap(
    anchorLat: Double,
    anchorLon: Double,
    radiusM: Int,
    boatLat: Double?,
    boatLon: Double?,
    modifier: Modifier = Modifier,
) {
    val karte = rememberKarte(interaktiv = true)
    val stil = karte.stil
    val kreis = remember(anchorLat, anchorLon, radiusM) { kreisUm(anchorLat, anchorLon, radiusM.toDouble()) }

    LaunchedEffect(stil, kreis) {
        val ring = kreis.map { Point.fromLngLat(it.lon, it.lat) }
        karte.daten("kreis", listOf(Feature.fromGeometry(Polygon.fromLngLats(listOf(ring)))))
    }
    LaunchedEffect(stil, anchorLat, anchorLon, boatLat, boatLon) {
        karte.daten("meldungen", listOf(punkt(anchorLat, anchorLon, karte.symbol(R.drawable.ic_marker_anchor))))
        // Das Boot liegt über dem Anker, sonst sähe man es direkt nach dem Setzen nicht.
        karte.daten(
            "fahnen",
            if (boatLat == null || boatLon == null) emptyList()
            else listOf(punkt(boatLat, boatLon, karte.symbol(R.drawable.ic_track_dot), "anker" to "center", "deckung" to 1f)),
        )
    }
    LaunchedEffect(karte.map) {
        if (karte.map == null) return@LaunchedEffect
        while (karte.view.width == 0) delay(50)
        karte.zeigeBereich(kreis, 48)
    }
    Kartenansicht(karte, modifier)
}

/** Ein Kreis als geschlossener Zug aus 72 Punkten. */
internal fun kreisUm(lat: Double, lon: Double, radiusM: Double): List<LatLon> {
    val dLat = radiusM / DeadReckoner.M_PER_DEG_LAT
    val dLon = dLat / kotlin.math.cos(Math.toRadians(lat))
    return (0..72).map {
        val w = Math.toRadians(it % 72 * 5.0)
        LatLon(lat + dLat * kotlin.math.cos(w), lon + dLon * kotlin.math.sin(w))
    }
}

/** Bereitet einen Frame für das Fenster auf: den sichtbaren Teil herausrechnen und vergrößern. */
private fun buildFrame(grid: RadarGrid, window: MercatorBox): Pair<Bitmap, GeoBox>? {
    val bmp = runCatching { renderRadarWindow(grid, RADAR_AREA_GER, window) }.getOrNull() ?: return null
    return bmp to renderedWindowBox(RADAR_AREA_GER, window).toGeoBox()
}

/** So lange wird auf eine Position gewartet, bevor die Karte auf den Ersatzort geht. */
private const val FALLBACK_WAIT_MS = 1_500L

/** Rand um den sichtbaren Ausschnitt, so viel Schwenk verträgt der Blitz-Abruf. */
private const val RADAR_PAD = 1.8

/** Rand um das gerechnete Fenster. Ein größeres kostet nur Rechenzeit und Auflösung. */
private const val RENDER_PAD = 1.4

/**
 * Wartet, bis die Karte vermessen und auf die Position zentriert ist. Ohne das würde das Radar
 * für die falsche Fläche gerechnet, und erst die nächste Prüfung holte das Richtige.
 */
private suspend fun awaitMapReady(karte: Karte, centered: () -> Boolean): Boolean {
    repeat(60) { // höchstens ~6 s
        if (centered() && karte.ausschnitt() != null) return true
        delay(100)
    }
    return false
}

/**
 * Bildgröße für den Blitz-Abruf: ein Bildpunkt je Kilometer, also die Auflösung der
 * Messdaten. Mehr anzufordern bringt nichts, der DWD vergrößert dann selbst mit harten
 * Kanten. Das Radar rechnet nicht mehr so: es holt immer das feste Gebiet.
 */
private fun radarPixels(box: MercatorBox, centerLat: Double): Pair<Int, Int> {
    // In Web-Mercator ist ein Meter am Boden 1/cos(Breite) Mercator-Meter.
    val metersPerCell = 1000.0 / kotlin.math.cos(Math.toRadians(centerLat.coerceIn(-80.0, 80.0)))
    val w = (box.width / metersPerCell).toInt().coerceIn(16, 600)
    val h = (box.height / metersPerCell).toInt().coerceIn(16, 600)
    return w to h
}

/**
 * Hält den Speicher der geglätteten Frames im Rahmen. Bei einem engen Ausschnitt sind das
 * unter einem Megabyte je Frame und alle einundzwanzig passen bequem hinein; bei einem
 * weiten Blick wird ein Frame um ein Vielfaches größer, und dann würden alle zusammen
 * dreistellige Megabyte belegen. Geworfen wird der jeweils älteste Eintrag, nie der
 * gerade gezeigte.
 */
private fun trimRendered(
    cache: MutableMap<Int, Triple<Int, Bitmap, GeoBox>>,
    keep: Int,
) {
    val budget = 40 * 1024 * 1024
    var used = cache.values.sumOf { it.second.allocationByteCount }
    if (used <= budget) return
    val order = cache.keys.filter { it != keep }.toMutableList()
    while (used > budget && order.isNotEmpty()) {
        val victim = order.removeAt(0)
        used -= cache.remove(victim)?.second?.allocationByteCount ?: 0
    }
}

/**
 * Zeigt, wo Norden liegt, und schaltet auf Antippen zwischen „Norden oben" und
 * „Fahrtrichtung oben" um.
 *
 * Er steht in beiden Ausrichtungen da. Nur bei gedrehter Karte zu erscheinen wäre
 * folgerichtig gewesen, solange er bloß Auskunft gab; als Schalter wäre er damit aber
 * genau dann verschwunden, wenn man ihn zum Zurückschalten braucht.
 *
 * @param mapRotationDeg als Funktion, nicht als Wert: So wird die Drehung erst beim
 *   Zeichnen gelesen. Als Wert übergeben, würde jedes Bild den Aufbau neu anstoßen.
 */
@Composable
fun NorthArrow(
    mapRotationDeg: () -> Float,
    modifier: Modifier = Modifier,
    courseUp: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    // Die eingeschaltete Fahrtrichtung ist ausgefüllt, Norden bleibt hell. Allein an
    // der Nadel war die Einstellung nicht abzulesen: Sie steht bei Norden immer senkrecht,
    // und bei Fahrtrichtung tut sie das auch, nämlich immer dann, wenn man gerade nach
    // Norden fährt. Zwei gleich aussehende Zustände an einem Schalter sind keiner.
    val grund = if (courseUp) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
    }
    val schrift = if (courseUp) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Surface(
        modifier = modifier.size(40.dp).let {
            if (onClick != null) it.clickable(onClick = onClick) else it
        },
        shape = androidx.compose.foundation.shape.CircleShape,
        color = grund,
        tonalElevation = 3.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                Icons.Filled.Navigation,
                contentDescription = stringResource(
                    if (courseUp) R.string.map_course_up else R.string.map_north_up,
                ),
                tint = if (courseUp) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer { rotationZ = mapRotationDeg() },
            )
            Text(
                "N",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.offset(y = 12.dp),
                color = schrift,
            )
        }
    }
}

/**
 * Zeigt das eingestellte Fahrzeug und wechselt es auf Antippen.
 *
 * Der Weg über die Einstellungen war nicht das Problem, dass die Einstellung auf der
 * Karte nicht abzulesen war, schon. Zweimal ist deshalb an derselben Stelle gesucht
 * worden, obwohl die Antwort „mit dem Motorboot darfst du dort nicht" lautete. Ein Verbot
 * gilt je Fahrzeug; dann muss auch zu sehen sein, welches gemeint ist.
 */
@Composable
fun CraftButton(
    craft: de.kewl.boatspeedy.data.Craft,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val kanu = craft == de.kewl.boatspeedy.data.Craft.CANOE
    Surface(
        modifier = modifier.size(40.dp).clickable(onClick = onClick),
        shape = androidx.compose.foundation.shape.CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
        tonalElevation = 3.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                if (kanu) Icons.Filled.Kayaking else Icons.Filled.DirectionsBoat,
                contentDescription = stringResource(
                    if (kanu) R.string.craft_canoe else R.string.craft_motorboat,
                ),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

/**
 * Das Positionssymbol: Motorboot oder Kanu je nach Fahrzeug, oder der Pfeil, wenn es
 * abgeschaltet ist. Das Fahrzeug auf der Karte zeigt auf einen Blick, in welchem Modus
 * die Route gerechnet wird.
 */
fun positionsSymbol(settings: de.kewl.boatspeedy.data.Settings): Int = when {
    !settings.boatMarker -> R.drawable.ic_nav_arrow
    settings.craft == de.kewl.boatspeedy.data.Craft.CANOE -> R.drawable.ic_nav_canoe
    else -> R.drawable.ic_nav_motorboat
}
