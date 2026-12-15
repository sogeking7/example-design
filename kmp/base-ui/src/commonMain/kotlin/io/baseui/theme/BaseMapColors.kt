package io.baseui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * The palette of the basemap: the land, roads and names below everything else on a map.
 *
 * The values are read from the pictures of Uber's map theme "Santurce" on Base's public Maps page. What the pictures do
 * not show is the library's own pick, see docs/foundations/maps.md. Use these colors only on a map.
 *
 * Give a map SDK the whole style: [googleMapStyle] for Google Maps, [openStreetMapStyle] for OpenStreetMap data.
 */
@Immutable
public class BaseMapColors(
    /** Everything that is nothing else. */
    public val land: Color,
    public val water: Color,
    /** Parks and forests. */
    public val park: Color,
    public val grass: Color,
    public val shrub: Color,
    public val crop: Color,
    public val beach: Color,
    public val barren: Color,
    public val snow: Color,
    public val hospital: Color,
    public val airport: Color,
    public val runway: Color,
    public val road: Color,
    public val roadOutline: Color,
    /** Highways without crossings. */
    public val highway: Color,
    public val highwayOutline: Color,
    /** Other highways, and the ramps of all highways. */
    public val minorHighway: Color,
    public val minorHighwayOutline: Color,
    /** Names of districts and cities. */
    public val districtLabel: Color,
    /** Names of shops, hotels and other places. */
    public val placeLabel: Color,
    public val parkLabel: Color,
    public val roadLabel: Color,
    public val highwayLabel: Color,
    /** The thin edge that keeps every name readable. */
    public val labelOutline: Color,
)

public val BaseLightMapColors: BaseMapColors = BaseMapColors(
    land = Color(0xFFECEFF4),
    water = Color(0xFFB3DAFF),
    park = Color(0xFFA7DFB6),
    grass = Color(0xFFB8EEC6),
    shrub = Color(0xFFE2EFE2),
    crop = Color(0xFFE6F4E7),
    beach = Color(0xFFFCF5CF),
    barren = Color(0xFFF5F5F5),
    snow = Color(0xFFFAFAFA),
    hospital = Color(0xFFF5E0E1),
    airport = Color(0xFFCBD4E1),
    runway = Color(0xFFB1BBCA),
    road = Color(0xFFFFFFFF),
    roadOutline = Color(0xFFD5DBDF),
    highway = Color(0xFF8599D1),
    highwayOutline = Color(0xFF798CBC),
    minorHighway = Color(0xFFA2AFD3),
    minorHighwayOutline = Color(0xFF91A0C9),
    districtLabel = Color(0xFF92AADD),
    placeLabel = Color(0xFF556268),
    parkLabel = Color(0xFF2A885D),
    roadLabel = Color(0xFF444444),
    highwayLabel = Color(0xFF1E1E1E),
    labelOutline = Color(0xFFFFFFFF),
)

public val BaseDarkMapColors: BaseMapColors = BaseMapColors(
    land = Color(0xFF3E434C),
    water = Color(0xFF525969),
    park = Color(0xFF333842),
    grass = Color(0xFF333842),
    shrub = Color(0xFF333842),
    crop = Color(0xFF333842),
    beach = Color(0xFF3E434C),
    barren = Color(0xFF3E434C),
    snow = Color(0xFF3E434C),
    hospital = Color(0xFF3E434C),
    airport = Color(0xFF333842),
    runway = Color(0xFF262933),
    road = Color(0xFF262933),
    roadOutline = Color(0xFF262933),
    highway = Color(0xFF1E2333),
    highwayOutline = Color(0xFF1E2333),
    minorHighway = Color(0xFF1E2333),
    minorHighwayOutline = Color(0xFF1E2333),
    districtLabel = Color(0xFF7D91B6),
    placeLabel = Color(0xFF8C94A5),
    parkLabel = Color(0xFF67947F),
    roadLabel = Color(0xFFCDCDCD),
    highwayLabel = Color(0xFFCDCDCD),
    labelOutline = Color(0xFF08080B),
)

private val Color.hex: String
    get() = "#" + (toArgb() and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')

/**
 * These colors as a JSON style for Google Maps: `MapStyleOptions(json)` on Android, `GMSMapStyle(jsonString:)` on iOS.
 *
 * Google ignores it on a map that has a map ID: such a map takes its style from the Google Cloud console.
 */
public fun BaseMapColors.googleMapStyle(): String {
    fun rule(feature: String, element: String, styler: String) =
        """{"featureType":"$feature","elementType":"$element","stylers":[$styler]}"""

    fun fill(feature: String, color: Color) = rule(feature, "geometry", """{"color":"${color.hex}"}""")

    fun road(feature: String, fill: Color, outline: Color) = listOf(
        rule(feature, "geometry.fill", """{"color":"${fill.hex}"}"""),
        rule(feature, "geometry.stroke", """{"color":"${outline.hex}"}"""),
    )

    fun label(feature: String, color: Color) = listOf(
        rule(feature, "labels.text.fill", """{"color":"${color.hex}"}"""),
        rule(feature, "labels.text.stroke", """{"color":"${labelOutline.hex}"}"""),
    )
    // Google applies the rules in order, so a narrower feature comes after the wider one that holds it.
    return buildList {
        addAll(label("all", placeLabel))
        add(fill("landscape", land))
        add(fill("poi", land))
        add(fill("poi.park", park))
        add(fill("poi.medical", hospital))
        add(fill("water", water))
        add(fill("transit.station.airport", airport))
        addAll(road("road", road, roadOutline))
        addAll(road("road.highway", minorHighway, minorHighwayOutline))
        addAll(road("road.highway.controlled_access", highway, highwayOutline))
        addAll(label("administrative", districtLabel))
        addAll(label("poi.park", parkLabel))
        addAll(label("road", roadLabel))
        addAll(label("road.highway", highwayLabel))
    }.joinToString(",", "[", "]")
}

/**
 * These colors as a MapLibre style for OpenStreetMap data.
 *
 * It needs vector tiles in the OpenMapTiles schema. The ready pictures of tile.openstreetmap.org have their colors baked
 * in and cannot take this style. The app must show "© OpenStreetMap"; MapLibre does when the tiles name it.
 *
 * @param tiles address of the TileJSON of the vector tiles.
 * @param glyphs address of the letters, with `{fontstack}` and `{range}` in it.
 * @param font a font that [glyphs] offers.
 */
public fun BaseMapColors.openStreetMapStyle(tiles: String, glyphs: String, font: String = "Noto Sans Regular"): String {
    fun layer(id: String, type: String, source: String, filter: String?, paint: String, layout: String = "", minZoom: Int = 0) =
        """{"id":"$id","type":"$type","source":"osm","source-layer":"$source","minzoom":$minZoom,""" +
            (filter?.let { """"filter":$it,""" } ?: "") + """"layout":{$layout},"paint":{$paint}}"""

    fun area(id: String, source: String, color: Color, filter: String? = null) =
        layer(id, "fill", source, filter, """"fill-color":"${color.hex}"""")

    fun classes(vararg names: String) =
        """["match",["get","class"],[${names.joinToString(",") { "\"$it\"" }}],true,false]"""

    fun all(vararg filters: String) = """["all",${filters.joinToString(",")}]"""

    // Widths in dp at the zooms 8, 12, 16 and 20. An outline is 1 wider on each side.
    fun line(id: String, source: String, filter: String, color: Color, widths: List<Double>, extra: Int = 0, minZoom: Int = 0): String {
        val stops = listOf(8, 12, 16, 20).zip(widths).joinToString(",") { (zoom, width) -> "$zoom,${width + extra}" }
        return layer(
            id, "line", source, filter,
            """"line-color":"${color.hex}","line-width":["interpolate",["exponential",1.4],["zoom"],$stops]""",
            """"line-cap":"round","line-join":"round"""", minZoom,
        )
    }

    fun label(id: String, source: String, color: Color, size: Int, filter: String? = null, layout: String = "", minZoom: Int = 0) =
        layer(
            id, "symbol", source, filter,
            """"text-color":"${color.hex}","text-halo-color":"${labelOutline.hex}","text-halo-width":1""",
            """"text-field":["coalesce",["get","name"],["get","ref"]],"text-font":["$font"],"text-size":$size,"text-max-width":8$layout""",
            minZoom,
        )

    val ramp = """["==",["get","ramp"],1]"""
    val notRamp = """["!=",["get","ramp"],1]"""
    val motorways = all(classes("motorway"), notRamp)
    val minorHighways = """["any",${classes("trunk")},${all(classes("motorway"), ramp)}]"""
    val mainRoads = classes("primary", "secondary", "tertiary")
    val streets = classes("minor", "service")
    val alongLine = ""","symbol-placement":"line""""
    val layers = listOf(
        """{"id":"land","type":"background","paint":{"background-color":"${land.hex}"}}""",
        area("barren", "landcover", barren, classes("rock")),
        area("snow", "landcover", snow, classes("ice")),
        area("crop", "landcover", crop, classes("farmland")),
        area("shrub", "landcover", shrub, classes("wetland")),
        area("grass", "landcover", grass, classes("grass")),
        area("forest", "landcover", park, classes("wood")),
        area("park", "park", park),
        area("park-in-city", "landcover", park, """["==",["get","subclass"],"park"]"""),
        area("hospital", "landuse", hospital, classes("hospital")),
        area("beach", "landcover", beach, classes("sand")),
        area("airport", "aeroway", airport, all("""["==",["geometry-type"],"Polygon"]""", classes("aerodrome", "apron"))),
        line("runway", "aeroway", classes("runway", "taxiway"), runway, listOf(0.5, 2.0, 16.0, 60.0)),
        area("water", "water", water),
        line("waterway", "waterway", """["!=",["get","brunnel"],"tunnel"]""", water, listOf(0.5, 1.0, 4.0, 16.0)),
        line("streets-outline", "transportation", streets, roadOutline, listOf(0.0, 0.5, 6.0, 40.0), extra = 2, minZoom = 14),
        line("main-roads-outline", "transportation", mainRoads, roadOutline, listOf(0.5, 2.0, 10.0, 60.0), extra = 2, minZoom = 14),
        line("streets", "transportation", streets, road, listOf(0.0, 0.5, 6.0, 40.0), minZoom = 12),
        line("main-roads", "transportation", mainRoads, road, listOf(0.5, 2.0, 10.0, 60.0)),
        line("minor-highways-outline", "transportation", minorHighways, minorHighwayOutline, listOf(0.5, 2.0, 9.0, 50.0), extra = 2, minZoom = 11),
        line("minor-highways", "transportation", minorHighways, minorHighway, listOf(0.5, 2.0, 9.0, 50.0)),
        line("highways-outline", "transportation", motorways, highwayOutline, listOf(1.0, 4.0, 14.0, 70.0), extra = 2, minZoom = 11),
        line("highways", "transportation", motorways, highway, listOf(1.0, 4.0, 14.0, 70.0)),
        label("place-names", "poi", placeLabel, 12, all("""["!=",["get","class"],"park"]""", """["<=",["get","rank"],15]"""), minZoom = 15),
        label("road-names", "transportation_name", roadLabel, 11, """["!",${classes("motorway", "trunk")}]""", alongLine, minZoom = 13),
        label("highway-names", "transportation_name", highwayLabel, 12, classes("motorway", "trunk"), alongLine, minZoom = 10),
        label("park-names", "poi", parkLabel, 12, classes("park"), minZoom = 13),
        label("water-names", "water_name", placeLabel, 12),
        label(
            "district-names", "place", districtLabel, 13, classes("suburb", "quarter", "neighbourhood"),
            ""","text-transform":"uppercase","text-letter-spacing":0.1""", minZoom = 11,
        ),
        label("city-names", "place", districtLabel, 16, classes("city", "town", "village", "state", "country")),
    )
    return """{"version":8,"glyphs":"$glyphs","sources":{"osm":{"type":"vector","url":"$tiles"}},"layers":[${layers.joinToString(",")}]}"""
}
