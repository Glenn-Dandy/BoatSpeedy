package de.kewl.boatspeedy.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import de.kewl.boatspeedy.R
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.Point

/** Probe: die Karte aus Vektordaten, mit Seezeichen und Position. Noch ohne Route und Pegel. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VectorMapScreen(lat: Double?, lon: Double?, bearingDeg: Float?, onOpenMenu: () -> Unit) {
    val context = LocalContext.current
    val dunkel = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val mapView = remember {
        MapLibre.getInstance(context)
        MapView(context).apply { onCreate(null) }
    }
    var karte by remember { mutableStateOf<MapLibreMap?>(null) }
    var stil by remember { mutableStateOf<Style?>(null) }
    var folgen by remember { mutableStateOf(true) }
    var zentriert by remember { mutableStateOf(false) }
    val pfeil = remember { bootspfeil(context.resources.displayMetrics.density) }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, mapView) {
        val beobachter = LifecycleEventObserver { _, e ->
            when (e) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycle.addObserver(beobachter)
        onDispose {
            lifecycle.removeObserver(beobachter)
            // Beim Verlassen des Bildschirms läuft die Activity weiter, also selbst herunterfahren.
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) mapView.onPause()
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) mapView.onStop()
            stil = null
            mapView.onDestroy()
        }
    }

    LaunchedEffect(mapView) {
        mapView.getMapAsync { m ->
            m.uiSettings.isLogoEnabled = false
            m.uiSettings.isAttributionEnabled = false
            m.uiSettings.isTiltGesturesEnabled = false
            m.setMaxZoomPreference(19.0)
            // Ohne Fix Deutschland.
            m.cameraPosition = CameraPosition.Builder().target(LatLng(51.2, 10.4)).zoom(5.0).build()
            m.addOnCameraMoveStartedListener { grund ->
                if (grund == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE) folgen = false
            }
            karte = m
        }
    }

    LaunchedEffect(karte, dunkel) {
        stil = null
        karte?.setStyle(Style.Builder().fromJson(vektorStil(if (dunkel) paletteNacht else paletteTag))) {
            it.addImage("boot", pfeil)
            stil = it
        }
    }

    LaunchedEffect(stil, lat, lon, bearingDeg, folgen) {
        val s = stil ?: return@LaunchedEffect
        val m = karte ?: return@LaunchedEffect
        if (lat == null || lon == null) return@LaunchedEffect
        val punkt = Feature.fromGeometry(Point.fromLngLat(lon, lat))
        punkt.addNumberProperty("kurs", bearingDeg ?: 0f)
        s.getSourceAs<GeoJsonSource>("boot")?.setGeoJson(punkt)
        if (!folgen) return@LaunchedEffect
        if (zentriert) m.easeCamera(CameraUpdateFactory.newLatLng(LatLng(lat, lon)), 900)
        else m.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(lat, lon), 15.0))
        zentriert = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.vector_map)) },
                navigationIcon = {
                    IconButton(onClick = onOpenMenu) {
                        Icon(Icons.Filled.Menu, contentDescription = stringResource(R.string.menu))
                    }
                },
            )
        },
        floatingActionButton = {
            if (!folgen && lat != null) FloatingActionButton(onClick = { folgen = true }) {
                Icon(Icons.Filled.MyLocation, contentDescription = stringResource(R.string.vector_map_center))
            }
        },
    ) { innen ->
        Box(Modifier.padding(innen).fillMaxSize()) {
            AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
            Text(
                "OpenFreeMap © OpenMapTiles © OpenStreetMap © OpenSeaMap",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f))
                    .padding(horizontal = 4.dp),
            )
        }
    }
}

private fun bootspfeil(dichte: Float): Bitmap {
    val k = (34 * dichte).toInt()
    val bild = Bitmap.createBitmap(k, k, Bitmap.Config.ARGB_8888)
    val form = Path().apply {
        moveTo(k * 0.5f, k * 0.08f); lineTo(k * 0.82f, k * 0.88f)
        lineTo(k * 0.5f, k * 0.7f); lineTo(k * 0.18f, k * 0.88f); close()
    }
    val farbe = Paint(Paint.ANTI_ALIAS_FLAG)
    Canvas(bild).apply {
        farbe.color = Color.parseColor("#E53935")
        drawPath(form, farbe)
        farbe.style = Paint.Style.STROKE
        farbe.strokeWidth = 2 * dichte
        farbe.strokeJoin = Paint.Join.ROUND
        farbe.color = Color.WHITE
        drawPath(form, farbe)
    }
    return bild
}
