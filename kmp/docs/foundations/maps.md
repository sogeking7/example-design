# Maps

How elements on a map look, stack and read: markers, routes, controls and labels. Base status: the overview page is public, the pages of the single map components are not.

Source: https://base.uber.com/6d2425e9f/p/65f6bf, https://base.uber.com/6d2425e9f/p/19e792 (map annotations)

Not in the library: map components and the map itself. Use a map SDK, and draw what floats on it with Base components and tokens: `FloatingHeader` for the buttons at the top, buttons with `backgroundSafe = true`, and a `Sheet` with `modal = false`, so that the map stays in use.

## Code

Controls that float over a map, and a callout that points at a place:

```kotlin
// top level
@Composable
fun MapOverlay(onRecenter: () -> Unit, onSafety: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            text = "Safety",
            onClick = onSafety,
            kind = ButtonKind.Secondary,
            size = ButtonSize.Small,
            shape = ButtonShape.Rounded,
            leading = { Icon(MaterialSymbols.Rounded.Shield, contentDescription = null) },
            backgroundSafe = true,
        )
        IconButton(
            icon = MaterialSymbols.Rounded.My_location,
            contentDescription = "Show my location",
            onClick = onRecenter,
            backgroundSafe = true,
        )
    }
}

@Composable
fun MapCallout(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .baseShadow(BaseElevation.ShallowBelow, BaseRadius.medium)
            .clip(BaseRadius.medium)
            .background(BaseTheme.colors.backgroundPrimary)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        style = BaseTheme.typography.labelSmall,
        maxLines = 2,
    )
}
```

A sheet that people pull up over the map. The map above it still works:

```kotlin
// top level
@Composable
fun NearbyCars(cars: List<String>, map: @Composable () -> Unit) {
    val sheet = rememberSheetState(SheetDetent.Middle)
    Box(Modifier.fillMaxSize()) {
        map()
        Sheet(
            visible = true,
            onDismissRequest = {},
            state = sheet,
            detents = setOf(SheetDetent.Collapsed, SheetDetent.Middle, SheetDetent.Top),
            title = "Cars nearby",
            dismissible = false,
            modal = false,
        ) { cars.forEach { ListItem(it) } }
    }
}
```

## Layers

From bottom to top:

1. **Basemap**: land, roads, buildings and names. Flat, without shadows. It has a light and a dark version and its own palette. Nobody taps it, and product screens do not change it.
2. **Product elements**: markers, routes, vehicles, the position of the person.
3. **Map controls**: buttons that float over the map.

Map elements stay as close to Base as possible. Color and size may differ where zoom, density or collisions ask for it.

## Basemap colors

The palette of Uber's map theme "Santurce". Base prints no values, so these are read from the pixels of the public Maps
page: the light map, the dark map and the chart of the palette. Where the light map and the chart differ, the map wins.
Uber says that it is redesigning this theme.

| Part | Light | Dark |
|---|---|---|
| Land | `#ECEFF4` | `#3E434C` |
| Water | `#B3DAFF` | `#525969` |
| Park, forest | `#A7DFB6` | `#333842` |
| Grass | `#B8EEC6` | `#333842` * |
| Shrub | `#E2EFE2` | `#333842` * |
| Crop | `#E6F4E7` | `#333842` * |
| Beach | `#FCF5CF` | `#3E434C` * |
| Barren | `#F5F5F5` | `#3E434C` * |
| Snow | `#FAFAFA` | `#3E434C` * |
| Hospital | `#F5E0E1` | `#3E434C` |
| Airport | `#CBD4E1` | `#333842` * |
| Runway | `#B1BBCA` | `#262933` * |
| Road | `#FFFFFF` | `#262933` |
| Road outline | `#D5DBDF` | `#262933` * |
| Highway | `#8599D1` | `#1E2333` |
| Highway outline | `#798CBC` | `#1E2333` * |
| Other highways, ramps | `#A2AFD3` | `#1E2333` |
| Their outline | `#91A0C9` | `#1E2333` * |
| District names | `#92AADD` | `#7D91B6` |
| Place names | `#556268` | `#8C94A5` |
| Park names | `#2A885D` | `#67947F` |
| Road names | `#444444` | `#CDCDCD` |
| Highway names | `#1E1E1E` | `#CDCDCD` |
| Edge around names | `#FFFFFF` | `#08080B` |

\* The library's own: the dark picture does not show this part, so it takes the color of the nearest part that it does show.

The chart draws the greens as ramps and does not say what the steps mean. Park takes the color of the light map; grass, shrub
and crop take the right end of their ramp, the end that matches the map for parks (the library's own).

In code they are `BaseLightMapColors` and `BaseDarkMapColors`. Each makes a whole style for a map SDK:

```kotlin
val colors = if (BaseTheme.colors.isLight) BaseLightMapColors else BaseDarkMapColors
val google = remember(colors) { colors.googleMapStyle() }
val openStreetMap = remember(colors) {
    colors.openStreetMapStyle(
        tiles = "https://tiles.openfreemap.org/planet",
        glyphs = "https://tiles.openfreemap.org/fonts/{fontstack}/{range}.pbf",
    )
}
```

- Google Maps: pass the text to `MapStyleOptions(json)` on Android and `GMSMapStyle(jsonString:)` on iOS. Google ignores it on a
  map with a map ID.
- OpenStreetMap: pass the text to MapLibre as the style. It needs vector tiles in the OpenMapTiles schema; OpenFreeMap above is
  one source. The ready pictures of `tile.openstreetmap.org` have their colors baked in. The app must show "© OpenStreetMap".
- The widths of roads, the sizes of names and the zooms at which they appear are the library's own. The OpenStreetMap style
  draws no buildings, rails or place icons.

## Elements

### Point of interest marker

A fixed place, such as a search result. People can tap it. The places drawn in the basemap are something else: they do not react.

| State | Look |
|---|---|
| Not selected | a white circle with an icon, and a label beside it |
| Selected | a black drop shape with a dot below it |
| Many close together | a cluster with the number of places, such as "+2 More" |

- The label can sit at different sides of the icon, to stay clear of other elements.
- A marker can carry a badge.

### Pointer marker

A bubble that points at one important place that can change: the start or end of a route, a moving car, a large area.

- White or black, with the pointer in one of 8 positions.
- Content: one line of text, with an icon before it, a chevron after it or a second line below, as needed. Every content works with every position.
- **Pickup and drop-off marker**: the same bubble attached to the dot of the pickup or drop-off. Its label can move around the dot.
- **Callout marker**: without an icon on the map. It also has a diagonal pointer, which helps on a crowded map.

### Access point marker

Marks the official pickup spots at a place, for example at an airport. Not selected, it is a small round dot. Selected, it is a black pill on a needle. The site calls this look temporary.

### Route line

| Route | Look | When |
|---|---|---|
| Driving | solid black line, with a round and a square end | The normal route |
| Driving, road not known yet | curved line from start to end | Before the exact route is known |
| Walking | dotted blue line | The way to the pickup spot |
| Walking, way not known yet | curved dotted line | |
| Walking in the tilted 3D view | larger dots | Walking navigation |
| Driver app | inner line with an outline | Only for drivers |
| Special | own color, such as purple or gray | Exceptions |

### Position of the person

| Kind | Look |
|---|---|
| Position | blue dot with a white ring, a cone for the direction and a light blue circle. The larger the circle, the less exact the position |
| Walking navigation | tilts with the 3D view |
| Driver | arrow in a white circle with a black ring |

### Map controls

- White round buttons, or pills with an icon and a label, at the end side of the map, with a shadow.
- The set of controls depends on the product.

## Stacking order

When elements meet, the higher row wins. "Moves away" means that the element hides or shifts when it would collide.

### Passenger map

| Order | Element | Moves away |
|---|---|---|
| 1 | Map controls | no |
| 2 | Pickup and drop-off marker | no |
| 3 | Floating route markers and callouts | yes |
| 4 | Marker at the end of a route | no |
| 5 | Vehicle | no |
| 6 | Position of the person | no |
| 7 | Traffic lights, stop signs | yes |
| 8 | Labels and road shields of the basemap | yes |
| 9 | Route lines and curves | no. In 3D, buildings can hide them |
| 10 | Buildings | no |
| 11 | Areas of the basemap | no |

### Driver map

| Order | Element | Moves away |
|---|---|---|
| 1 | Pickup and drop-off marker | no |
| 2 | Marker of the target street | yes |
| 3 | Marker of another route | yes |
| 4 | Icon of the passenger | no |
| 5 | Marker at the end of a route | no |
| 6 | Position of the driver | no |
| 7 | Incidents | yes |
| 8 | Map controls | no |
| 9 | Speed cameras | yes |
| 10 | Traffic lights | yes |
| 11 | Stop signs | yes |
| 12 | Labels and road shields | yes |
| 13 | Turn icons | no |
| 14 | Route line with traffic | no |
| 15 | Route line | no |
| 16 | Basemap | no |

## Rules

- MUST use the palette of the basemap only on the map, never in other parts of the app.
- MUST place a background behind every icon and text on the map. The map below changes all the time.
- MUST give floating elements a shadow: `BaseElevation.ShallowBelow`.
- MUST keep labels from covering each other: move them around their icon, group them or hide the less important one.
- MUST show a selected marker with a new shape, not only a new color.
- MUST draw a dotted line for walking and a solid one for driving.
- MUST draw a curve, not a guessed road, when the exact route is not known.

## Content

Text on a map is for what matters now. Labels come and go by themselves. People cannot dismiss them. Some can be tapped for details.

- MUST use 1 to 5 words on at most 2 lines, in sentence case, with one idea. If that is not enough, use another surface.
- MUST leave out punctuation, articles and pronouns. A question mark and the apostrophe of a name are fine: "Move pickup?"
- MAY use abbreviations, without a period: "5th Ave".
- MUST be specific: a shop, an address or a landmark, not a general word.
- MUST start with a noun or a simple verb when the label guides people.
- MUST use a verb in the -ing form with an ellipsis for something that is going on: "Finding your car…"
- MUST NOT say what is obvious.

| Kind | Write | Do not write |
|---|---|---|
| Pickup | Near the bakery | Pickup location |
| Pickup | Too far from pickup | You are too far from your pickup |
| Address | 20 Main St | Home: 20 Main St. |
| Direction | Pickup at Gate B | Find your passenger at Gate B of the airport |
| Waiting time | 3 min | in 3 min, 3 minutes, ETA 3 min, 2 min 50 sec |
| Meeting | Driver arrives in 3 min | 3 min |
| Arrival | 9:30, or 9:30 AM when it could be unclear | Arrives at around 9:30 AM |
| Feet and meters | 40 ft, 150 m | 40.5 ft, 149.5 m |
| Miles and kilometers | 3 mi, 1.4 mi, 2.8 km | 1.38 mi, 2.84 km |

Say "pickup spot", not "pickup location".

## Accessibility

- Say in text what the map shows: where the pickup is, on which side of the street the car waits, how far away it is. People who cannot see the map get none of this otherwise.
- Give each control and each marker that can be tapped a name, such as "Show my location". Voice control needs these names too.

## Related

[Elevation](elevation.md), [Color](color.md), [Floating action button](../components/floating-action-button.md), [Sheet](../components/sheet.md), [AI](../patterns/ai.md) for maps in a chat
