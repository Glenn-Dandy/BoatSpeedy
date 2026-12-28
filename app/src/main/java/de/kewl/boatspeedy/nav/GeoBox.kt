package de.kewl.boatspeedy.nav

/** Ein Kartenausschnitt in Grad, ohne Typen der Kartenbibliothek, damit er prüfbar bleibt. */
data class GeoBox(val latNorth: Double, val lonEast: Double, val latSouth: Double, val lonWest: Double) {
    val centerLat: Double get() = (latNorth + latSouth) / 2
    val latitudeSpan: Double get() = latNorth - latSouth
    val longitudeSpan: Double get() = lonEast - lonWest

    fun contains(b: GeoBox): Boolean =
        b.latNorth <= latNorth && b.latSouth >= latSouth && b.lonEast <= lonEast && b.lonWest >= lonWest
}
