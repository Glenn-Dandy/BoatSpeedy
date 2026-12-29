package de.kewl.boatspeedy.ui

import org.json.JSONArray
import org.json.JSONObject

/** Farben der Vektorkarte für ein Design. */
internal class Kartenpalette(
    val land: String, val ort: String, val wald: String, val wiese: String, val sumpf: String, val sand: String,
    val wasser: String, val wasserName: String, val wasserRand: String,
    val strasse: String, val strasseRand: String, val hauptstrasse: String, val autobahn: String,
    val weg: String, val feldweg: String, val bahn: String, val steg: String, val faehre: String,
    val name: String, val nameRand: String, val wehr: String,
    val haus: String, val hausRand: String, val buhne: String,
    /** Winkel der Fließrichtung, mit Deckkraft. */
    val stroemung: Int,
)

internal val paletteTag = Kartenpalette(
    land = "#f3f1ea", ort = "#e8e5df", wald = "#c3dbb5", wiese = "#dcebca", sumpf = "#cfe3d4", sand = "#f3e6c4",
    wasser = "#5cb0dc", wasserName = "#083c7d", wasserRand = "#d6ecf8",
    strasse = "#ffffff", strasseRand = "#c9c4ba", hauptstrasse = "#f7d9a8", autobahn = "#f0b48c",
    weg = "#d0705f", feldweg = "#a07a3c", bahn = "#8c8c8c", steg = "#6b5a48", faehre = "#1f5f9c",
    name = "#2b2b2b", nameRand = "#f7f5f0", wehr = "#c62828",
    haus = "#dbd5cc", hausRand = "#c8c1b6", buhne = "#a39c94",
    stroemung = 0xBF083C7D.toInt(),
)

internal val paletteNacht = Kartenpalette(
    land = "#23262a", ort = "#2b2e33", wald = "#24382a", wiese = "#2a3529", sumpf = "#25373a", sand = "#3a3527",
    wasser = "#1a409b", wasserName = "#b4cffb", wasserRand = "#102a68",
    strasse = "#4a4e55", strasseRand = "#17191c", hauptstrasse = "#6b5a3a", autobahn = "#7d5a3c",
    weg = "#a8695c", feldweg = "#8a6f42", bahn = "#6f747c", steg = "#a08c74", faehre = "#8fb4ee",
    name = "#d8dbe0", nameRand = "#1a1c1f", wehr = "#ef5350",
    haus = "#353940", hausRand = "#434850", buhne = "#8b9099",
    stroemung = 0x994FC3F7.toInt(),
)

internal const val EBENE_STROEMUNG = "stroemung"
internal const val EBENE_SEEZEICHEN = "seezeichen"
internal const val EBENE_RADAR = "radar"
internal const val EBENE_BLITZE = "blitze"

/** Was die App selbst einträgt: leere Quellen, die [Karte.daten] füllt. */
private val EIGENE_QUELLEN = listOf(
    "sperren", "stroemung", "kreis", "spur", "pfeile", "route", "schilder", "hindernisse", "meldungen", "fahnen",
)

private const val KACHELN = "https://tiles.openfreemap.org"

/**
 * Stil für MapLibre auf den Daten von OpenFreeMap (Schema OpenMapTiles). Hausnummern, Läden
 * und Parkplätze fehlen mit Absicht: Auf dem Wasser zählen Ufer, Stege, Brücken und Uferwege.
 */
internal fun vektorStil(p: Kartenpalette): String {
    val ebenen = JSONArray()

    fun zoom(vararg paare: Pair<Number, Number>) = JSONArray(
        listOf("interpolate", JSONArray(listOf("exponential", 1.5)), JSONArray(listOf("zoom"))) +
            paare.flatMap { listOf(it.first, it.second) },
    )
    fun klasse(vararg k: String, feld: String = "class") =
        JSONArray(listOf("in", JSONArray(listOf("get", feld)), JSONArray(listOf("literal", JSONArray(k.toList())))))
    fun ist(feld: String, wert: String) = JSONArray(listOf("==", JSONArray(listOf("get", feld)), wert))
    fun nicht(feld: String, wert: String) = JSONArray(listOf("!=", JSONArray(listOf("get", feld)), wert))
    fun alle(vararg f: JSONArray) = JSONArray(listOf("all") + f)
    val linie = JSONArray(listOf("==", JSONArray(listOf("geometry-type")), "LineString"))

    fun ebene(
        id: String, art: String, daten: String, filter: JSONArray? = null, ab: Number? = null,
        layout: Map<String, Any> = emptyMap(), paint: Map<String, Any>,
    ) {
        ebenen.put(JSONObject().apply {
            put("id", id); put("type", art); put("source", "karte"); put("source-layer", daten)
            filter?.let { put("filter", it) }
            ab?.let { put("minzoom", it) }
            put("layout", JSONObject(layout)); put("paint", JSONObject(paint))
        })
    }
    fun flaeche(id: String, daten: String, farbe: String, filter: JSONArray? = null) =
        ebene(id, "fill", daten, filter, paint = mapOf("fill-color" to farbe))
    fun strich(
        id: String, daten: String, farbe: String, breite: Any, filter: JSONArray, ab: Number? = null,
        muster: List<Number>? = null, rund: Boolean = true,
    ) = ebene(
        id, "line", daten, filter, ab,
        layout = mapOf("line-join" to "round", "line-cap" to if (rund && muster == null) "round" else "butt"),
        paint = buildMap {
            put("line-color", farbe); put("line-width", breite)
            muster?.let { put("line-dasharray", JSONArray(it)) }
        },
    )
    fun schrift(
        id: String, daten: String, farbe: String, rand: String, groesse: Any, filter: JSONArray? = null,
        ab: Number? = null, art: String = "Noto Sans Regular", entlang: Boolean = false,
    ) = ebene(
        id, "symbol", daten, filter, ab,
        layout = buildMap {
            put("text-field", JSONArray(listOf("get", "name")))
            put("text-font", JSONArray(listOf(art)))
            put("text-size", groesse)
            put("text-max-width", 8)
            if (entlang) { put("symbol-placement", "line"); put("symbol-spacing", 350) }
        },
        paint = mapOf("text-color" to farbe, "text-halo-color" to rand, "text-halo-width" to 1.4),
    )

    ebenen.put(JSONObject().put("id", "land").put("type", "background")
        .put("paint", JSONObject().put("background-color", p.land)))
    flaeche("ort", "landuse", p.ort, klasse("residential", "suburb", "neighbourhood", "commercial", "industrial", "retail"))
    flaeche("wiese", "landcover", p.wiese, klasse("grass"))
    flaeche("wald", "landcover", p.wald, klasse("wood"))
    flaeche("sumpf", "landcover", p.sumpf, klasse("wetland"))
    flaeche("sand", "landcover", p.sand, klasse("sand"))

    // Häuser blass und erst nah dran, nur zur Orientierung am Ufer.
    ebene("haus", "fill", "building", ab = 14, paint = mapOf("fill-color" to p.haus, "fill-outline-color" to p.hausRand))

    // Wasser
    strich("bach", "waterway", p.wasser, zoom(12 to 0.8, 18 to 5),
        alle(klasse("stream", "ditch", "drain"), nicht("brunnel", "tunnel")), ab = 12)
    strich("fluss", "waterway", p.wasser, zoom(8 to 1.2, 12 to 2.5, 18 to 12),
        alle(klasse("river", "canal"), nicht("brunnel", "tunnel")))
    flaeche("wasser", "water", p.wasser, nicht("brunnel", "tunnel"))
    strich("wassertunnel", "waterway", p.wasser, zoom(12 to 1, 18 to 5),
        alle(klasse("river", "canal"), ist("brunnel", "tunnel")), ab = 12, muster = listOf(2, 2))
    strich("faehre", "transportation", p.faehre, zoom(11 to 1, 17 to 2), klasse("ferry"), ab = 11, muster = listOf(4, 3))

    // Stege und Anleger
    ebene("stegflaeche", "fill", "transportation", alle(klasse("pier"),
        JSONArray(listOf("==", JSONArray(listOf("geometry-type")), "Polygon"))), 13, paint = mapOf("fill-color" to p.steg))
    strich("steg", "transportation", p.steg, zoom(13 to 1, 18 to 5), alle(klasse("pier"), linie), ab = 13, rund = false)

    // Straßen, von klein nach groß, jeweils erst der Rand
    val haupt = arrayOf("primary", "secondary", "tertiary", "trunk")
    fun strassen(zusatz: String, wo: JSONArray) {
        strich("feldweg$zusatz", "transportation", p.feldweg, zoom(13 to 0.8, 18 to 3), alle(klasse("track"), wo), 13, listOf(5, 2))
        strich("weg$zusatz", "transportation", p.weg, zoom(13 to 0.8, 18 to 3), alle(klasse("path"), wo), 13, listOf(3, 1.5))
        strich("nebenrand$zusatz", "transportation", p.strasseRand, zoom(12 to 1.2, 18 to 14), alle(klasse("minor", "service"), wo), 13)
        strich("hauptrand$zusatz", "transportation", p.strasseRand, zoom(8 to 1, 12 to 3.4, 18 to 21), alle(klasse(*haupt), wo), 9)
        strich("autorand$zusatz", "transportation", p.strasseRand, zoom(6 to 1.4, 12 to 5, 18 to 25), alle(klasse("motorway"), wo), 6)
        strich("neben$zusatz", "transportation", p.strasse, zoom(12 to 0.7, 18 to 11), alle(klasse("minor", "service"), wo), 13)
        strich("haupt$zusatz", "transportation", p.hauptstrasse, zoom(8 to 0.6, 12 to 2.2, 18 to 17), alle(klasse(*haupt), wo), 9)
        strich("auto$zusatz", "transportation", p.autobahn, zoom(6 to 0.8, 12 to 3.4, 18 to 21), alle(klasse("motorway"), wo), 6)
        strich("bahn$zusatz", "transportation", p.bahn, zoom(11 to 0.8, 18 to 4), alle(klasse("rail", "transit"), wo), 11)
        strich("schwellen$zusatz", "transportation", p.bahn, zoom(13 to 2.5, 18 to 10), alle(klasse("rail"), wo), 13, listOf(0.25, 3))
    }
    strassen("", alle(nicht("brunnel", "bridge"), nicht("brunnel", "tunnel")))
    // Brücken zuletzt und mit dunkler Kante: Vom Boot aus sind sie die wichtigste Marke.
    strich("brueckenkante", "transportation", p.steg, zoom(12 to 2, 14 to 5, 18 to 27),
        alle(ist("brunnel", "bridge"), klasse("minor", "service", *haupt, "motorway", "rail", "transit")), 12, rund = false)
    strich("fussbrueckenkante", "transportation", p.steg, zoom(13 to 1.5, 18 to 9),
        alle(ist("brunnel", "bridge"), klasse("path", "track")), 13, rund = false)
    strich("fussbruecke", "transportation", p.strasse, zoom(13 to 0.6, 18 to 6),
        alle(ist("brunnel", "bridge"), klasse("path", "track")), 13, rund = false)
    strassen("bruecke", ist("brunnel", "bridge"))

    // Ab hier die Einträge der App. Radar und Blitze kommen zur Laufzeit unter die Strömung.
    fun eigene(id: String, art: String, quelle: String, layout: Map<String, Any>, paint: Map<String, Any>, filter: JSONArray? = null) {
        ebenen.put(JSONObject().put("id", id).put("type", art).put("source", quelle)
            .put("layout", JSONObject(layout)).put("paint", JSONObject(paint)).apply { filter?.let { put("filter", it) } })
    }
    fun feld(name: String) = JSONArray(listOf("get", name))
    val rund = mapOf("line-join" to "round", "line-cap" to "round")
    fun weg(art: String, farbe: String, breite: Number, muster: List<Number>? = null) = eigene(
        art, "line", "route", if (muster == null) rund else mapOf("line-join" to "round"),
        buildMap {
            put("line-color", farbe); put("line-width", breite)
            muster?.let { put("line-dasharray", JSONArray(it)) }
        },
        ist("art", art),
    )
    /** Symbole werden nie weggelassen. Ortsnamen weichen ihnen aus, wenn [platz] gesetzt ist. */
    fun symbole(id: String, platz: Boolean = false, mehr: Map<String, Any> = emptyMap(), paint: Map<String, Any> = emptyMap()) = eigene(
        id, "symbol", id,
        mapOf("icon-image" to feld("bild"), "icon-allow-overlap" to true, "icon-ignore-placement" to !platz) + mehr, paint,
    )

    // Wehre rot wie ihr Zeichen, Dämme und Schleusentore in der Schriftfarbe. Heller Rand, damit
    // sie sich vom Wasser abheben.
    val stumpf = mapOf("line-join" to "round", "line-cap" to "butt")
    // Buhnen grau und ohne Rand: Oft liegen Dutzende nebeneinander.
    eigene("buhnen", "line", "sperren", stumpf, mapOf("line-color" to p.buhne, "line-width" to zoom(12 to 0.8, 18 to 8)), ist("art", "BUHNE"))
    eigene("sperrenrand", "line", "sperren", stumpf, mapOf("line-color" to p.nameRand, "line-width" to zoom(12 to 2.5, 18 to 9)), nicht("art", "BUHNE"))
    eigene("sperren", "line", "sperren", stumpf, mapOf(
        "line-color" to JSONArray(listOf("case", ist("art", "WEHR"), p.wehr, p.name)),
        "line-width" to zoom(12 to 1.3, 18 to 5),
    ), nicht("art", "BUHNE"))

    // Strömung und Ankerkreis sind Hintergrund, die eigene Fahrt liegt darüber.
    eigene(EBENE_STROEMUNG, "symbol", "stroemung", mapOf(
        "symbol-placement" to "line", "symbol-spacing" to 110, "icon-image" to "stroemung",
        "icon-allow-overlap" to true, "icon-ignore-placement" to true,
    ), emptyMap())
    eigene("kreisflaeche", "fill", "kreis", emptyMap(), mapOf("fill-color" to "#1E88E5", "fill-opacity" to 0.13))
    eigene("kreisrand", "line", "kreis", emptyMap(), mapOf("line-color" to "#1E88E5", "line-width" to 1.6))
    eigene("spur", "line", "spur", rund, mapOf("line-color" to feld("farbe"), "line-width" to feld("breite")))
    symbole("pfeile", mehr = mapOf("icon-rotate" to feld("kurs"), "icon-rotation-alignment" to "map"))
    weg("frei", "#FF6D00", 3, listOf(2.2, 1.5))
    weg("fahrwasser", "#FF6D00", 3.4)
    weg("gesperrt", "#D32F2F", 4.2)
    weg("umtragen", "#2E7D32", 3.4, listOf(1.6, 1.1))

    // Die Seezeichen über der Route, sonst deckt sie das Schild mit der Brückenhöhe zu.
    ebenen.put(JSONObject().put("id", EBENE_SEEZEICHEN).put("type", "raster").put("source", "seezeichen").put("minzoom", 9)
        .put("layout", JSONObject().put("visibility", "none")))

    schrift("strassenname", "transportation_name", p.name, p.nameRand, zoom(13 to 10, 18 to 14),
        klasse("primary", "secondary", "tertiary", "trunk", "minor", "path"), 14, entlang = true)
    schrift("flussname", "waterway", p.wasserName, p.wasserRand, zoom(9 to 12, 18 to 19),
        klasse("river", "canal", "stream"), 9, "Noto Sans Italic", entlang = true)
    schrift("seename", "water_name", p.wasserName, p.wasserRand, zoom(9 to 12, 18 to 19), art = "Noto Sans Italic")
    schrift("ortsteil", "place", p.name, p.nameRand, zoom(11 to 11, 16 to 15), klasse("suburb", "neighbourhood", "quarter", "hamlet"), 12)
    schrift("dorf", "place", p.name, p.nameRand, zoom(9 to 11, 15 to 18), klasse("village"), 10)
    schrift("stadt", "place", p.name, p.nameRand, zoom(5 to 11, 14 to 22), klasse("town", "city"), 5, "Noto Sans Bold")

    // Pegel und Meldungen zuoberst, sie tragen ihre Auskunft sichtbar. Darüber nur das Boot.
    symbole("schilder", platz = true)
    // Ohne Übergang, sonst blendet MapLibre das gedrückte Symbol erst langsam aus, siehe Karte.zeigeTreffer.
    val sofort = mapOf("icon-opacity-transition" to JSONObject().put("duration", 0).put("delay", 0))
    symbole("hindernisse", platz = true, paint = sofort)
    symbole("meldungen", platz = true, paint = sofort)
    // Die Stange steht nicht ganz links im Bild, also rückt die Fahne um ihren Rand herüber.
    val fahnenversatz = JSONArray(listOf(
        "case", JSONArray(listOf("==", feld("anker"), "bottom-left")),
        JSONArray(listOf("literal", JSONArray(listOf(-6.5, 0)))), JSONArray(listOf("literal", JSONArray(listOf(0, 0)))),
    ))
    symbole("fahnen", mehr = mapOf("icon-anchor" to feld("anker"), "icon-offset" to fahnenversatz), paint = mapOf("icon-opacity" to feld("deckung")))

    return JSONObject().put("version", 8).put("name", "BoatSpeedy")
        .put("glyphs", "$KACHELN/fonts/{fontstack}/{range}.pbf")
        .put("sources", JSONObject()
            .put("karte", JSONObject().put("type", "vector").put("url", "$KACHELN/planet"))
            .put("seezeichen", JSONObject().put("type", "raster").put("tileSize", 256).put("maxzoom", 18)
                .put("tiles", JSONArray(listOf("https://tiles.openseamap.org/seamark/{z}/{x}/{y}.png"))))
            .apply {
                val leer = JSONObject().put("type", "FeatureCollection").put("features", JSONArray())
                EIGENE_QUELLEN.forEach { put(it, JSONObject().put("type", "geojson").put("data", leer)) }
            })
        .put("layers", ebenen).toString()
}
