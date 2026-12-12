# Tile

A surface with a short label and a few details that is tapped as a whole, to pick an option or to start something. Code: `Tile` in `io.baseui.components`. Base status: v1.0.

Source: https://base.uber.com/6d2425e9f/p/433759

## Use it for

- One choice from a few options that need a picture, a price or extra lines.
- Several choices at once, such as interests or extras.
- A setting that turns on at once, with a switch in the tile.
- Opening another screen or starting an action, in a small grid of shortcuts.

## Use something else

| Need | Use |
|---|---|
| A single option or a single message | [Card](card.md). Tiles come in groups of 2 or more |
| Options or actions with a short label only | [ButtonGroup](button-group.md) |
| Options in a list, one per row | [List item](list-item.md) with a radio button or checkbox |

## Code

```kotlin
// One choice. The tile handles the tap, the radio button is only a drawing.
data class Plan(val name: String, val price: String, val note: String)
val plans = listOf(Plan("Day pass", "$4.00", "24 hours"), Plan("Month pass", "$19.00", "Renews monthly"))
var plan by remember { mutableStateOf(0) }

Row(
    modifier = Modifier.padding(16.dp).height(IntrinsicSize.Min).selectableGroup(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
) {
    plans.forEachIndexed { index, item ->
        Tile(
            title = item.name,
            onClick = { plan = index },
            modifier = Modifier.weight(1f).fillMaxHeight(),
            lines = listOf(item.price, item.note),
            selected = plan == index,
            leading = { Icon(MaterialSymbols.Rounded.Pedal_bike, contentDescription = null) },
            trailing = { Radio(selected = plan == index, onClick = null) },
        )
    }
}
```

```kotlin
// Several choices. A second tap clears the choice.
var extras by remember { mutableStateOf(setOf<String>()) }

Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    listOf("Helmet", "Child seat", "Basket").forEach { extra ->
        val checked = extra in extras
        Tile(
            title = extra,
            onClick = { extras = if (checked) extras - extra else extras + extra },
            modifier = Modifier.fillMaxWidth(),
            selected = checked,
            role = Role.Checkbox,
            trailing = { Checkbox(checked = checked, onCheckedChange = null) },
        )
    }
}
```

```kotlin
// Opens a screen: without `selected` the tile is gray and has no border.
Tile(
    title = "Trip history",
    onClick = { },
    modifier = Modifier.fillMaxWidth(),
    lines = listOf("12 trips this month"),
    leading = { Icon(MaterialSymbols.Rounded.History, contentDescription = null) },
    trailing = { ListItemChevron() },
)
```

```kotlin
// While the options load: the same tiles, with placeholders in the size of their parts. Taps do nothing.
var loaded by remember { mutableStateOf(false) }

Row(Modifier.padding(16.dp).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    listOf("Day pass", "Month pass").forEach { name ->
        Tile(
            title = name,
            onClick = { },
            modifier = Modifier.weight(1f),
            lines = listOf("$4.00"),
            selected = false,
            loading = !loaded,
            trailing = { Radio(selected = false, onClick = null) },
        )
    }
}
```

```kotlin
// top level
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

// A tile that stays pressed, for a screenshot or a review, as in the catalog. Every listener gets the press first:
// a press sent once to a plain source is lost for the listeners that start later.
class HeldPress : MutableInteractionSource {
    private val live = MutableSharedFlow<Interaction>(extraBufferCapacity = 16)
    override val interactions: Flow<Interaction> = flow {
        emit(PressInteraction.Press(Offset.Zero))
        emitAll(live)
    }
    override suspend fun emit(interaction: Interaction) = live.emit(interaction)
    override fun tryEmit(interaction: Interaction): Boolean = live.tryEmit(interaction)
}

@Composable
fun PressedTile() {
    Tile(title = "Trip history", onClick = { }, interactionSource = remember { HeldPress() })
}
```

```kotlin
// top level
import androidx.compose.ui.layout.ContentScale
import io.baseui.foundation.dimWhenDisabled

// A picture up to the edges of the tile, text in the center.
@Composable
fun BouquetTile(photo: Painter, selected: Boolean, available: Boolean, onClick: () -> Unit) {
    Tile(
        title = "Spring bouquet",
        onClick = onClick,
        lines = listOf("$24.00"),
        selected = selected,
        enabled = available,
        media = { Image(photo, null, Modifier.fillMaxWidth().height(96.dp).dimWhenDisabled(), contentScale = ContentScale.Crop) },
        horizontalAlignment = Alignment.CenterHorizontally,
        titleMaxLines = 2,
    )
}
```

## Anatomy

| Part | Required | Parameter |
|---|---|---|
| Container | yes | |
| Label | yes | `title` |
| Up to 2 lines of details | no | `lines` |
| Top start: an icon of 24, artwork of 36 or larger, or a text label | no | `leading` |
| Top end: one item from the table below | no | `trailing` |
| A picture that fills the top of the tile, without padding | no | `media` |
| More content below the text, 16 apart | no | `content` |
| Placeholders in place of all parts | no | `loading = true` |
| The source of presses and focus | no | `interactionSource` |

The top row and the text block are separate. The label sits at the bottom, under the top row, over the full width. `horizontalAlignment` moves `leading`, label and details to the start (default), center or end. `trailing` stays at the top end. At the start, `leading` is centered to a `trailing` that is higher, such as a switch, and a long label wraps before it.

| `trailing` | For |
|---|---|
| `Radio(selected, onClick = null)` | One choice |
| `Checkbox(checked, onCheckedChange = null)` | Several choices that count after a button tap |
| `Switch(checked, onCheckedChange = null)` | A setting that applies at once |
| `ListItemChevron()` | The tile opens another screen. 24, in `contentStateDisabled` |
| A label and a line of details, aligned to the end | A price or a status. Can be followed by a chevron, 8 apart |
| [Tag](tag.md), [Badge](badge.md) or a dot | "New", a count, a discount |

A badge can sit in the row like any other item, or lie on the corner or center of the picture with `BadgedBox`.

## Variants

| Type | Look | Parameters |
|---|---|---|
| Selection, one choice | white with a border | `selected = true/false`. The role is a radio button by default |
| Selection, several choices | white with a border | `selected`, `role = Role.Checkbox` |
| Selection, applies at once | white with a border | `selected`, `role = Role.Switch` |
| Action or navigation | gray, no border | `selected = null` (the default). `filled` is then `true` by itself |

## Rules

- MUST use 2 or more tiles together. Use a [Card](card.md) for a single one.
- MUST use a border for tiles that are selected and the gray fill for tiles that act or navigate. The library picks the look from `selected`: leave `filled` alone.
- MUST make the whole tile tappable, and pass `null` as the handler of the control inside.
- MUST clear the other tiles when one is picked in a single-choice group. Put `Modifier.selectableGroup()` on the parent.
- MUST tell people how many tiles they can pick, above all when the tiles show no control: "Choose up to 3".
- SHOULD show a radio button, checkbox or switch in selection tiles. Leave it out only when the text makes the choice clear.
- MUST NOT let one tile change another, except in a single-choice group.
- MUST NOT put more than 3 tiles in a row on a phone.
- MUST leave at least 24 of the next tile visible when tiles scroll sideways. With less, nobody sees that there is more.
- MUST check the contrast of text and controls when you use other colors inside a tile.

## Content

- The label names the option in a few words. Details go in `lines`: a price, a time, one fact.
- Use at most 2 lines of details.
- Text wraps to the next line by default. Avoid long text, above all on phones. `titleMaxLines` cuts a long label with "...". Use it only when the full text is not needed.

## Specs

| Part | Value |
|---|---|
| Padding | 16 on all sides |
| Corner radius | 12 |
| Space between the top row and the label | 16 |
| Space between `leading` and `trailing` | 8, the library's own: the 8 of Base's picture is between a trailing label and its chevron |
| Width of `trailing` next to a `leading` at the start | at most 2/3 of the row, the library's own: Base gives no limit |
| Space between label and details, and between details | 2 |
| Label | `labelMedium` 16/20, `contentPrimary` |
| Details | `paragraphSmall` 14/20, `contentSecondary` |
| Icon | 24 (medium) or 36 (large), `contentPrimary` |
| Space between tiles | 8. Web only: 16 |
| Margin around a group | 16. Top and bottom can be 0 |
| Tiles per row on a phone | 2 or 3, equal width |
| Tiles that scroll sideways | fixed width, or a part of the screen width with a minimum, such as 152 |
| Loading: label | a bar of 80 by 16, at the top of its line of 20 (Figma 21154:306578) |
| Loading: each detail | a bar of 100 by 16, in the middle of its line of 20 (Figma 21154:306578) |
| Loading: `leading`, `trailing`, `media`, `content` | a placeholder of the size of the part, corner radius 4 (Figma 21154:306578: 24 for an icon and a control, 52 by 32 for a switch, 8 for a dot). A picture in `media` keeps square corners |
| Loading: a text label in `trailing` | one placeholder of the size of the label, the library's own: Figma draws a bar of 80 by 16 and one of 60 by 16 |

Base also allows other text styles for a detail line (`headingSmall` for a large number) and other colors. The library has no parameters for these. Put text with its own style in `content`.

## States

| Selection tile | Look |
|---|---|
| Enabled | `backgroundPrimary`, border 2 in `borderOpaque` |
| Pressed | the same with an 8% black layer |
| Selected | border 3 in `borderSelected`. The content does not move |
| Disabled | `backgroundPrimary`, border 2 in `borderStateDisabled`, text and icons `contentStateDisabled`, pictures at 40% opacity |
| Loading | the tile with border 2 in `borderOpaque`, [Placeholder](placeholder.md)s in place of the content. A selected tile loses its thick border while it loads (Figma 21154:306578, Selected=On) |
| Focus | a ring of 3 in `borderAccent` inside the edge, while a keyboard is in use (Figma 21154:306578) |

| Action tile | Look |
|---|---|
| Enabled | `backgroundSecondary`, no border |
| Pressed | the same with an 8% black layer |
| Disabled | the same gray, `backgroundSecondary`, text and icons `contentStateDisabled`, pictures at 40% opacity |
| Loading | gray tile with placeholders |
| Focus | as a selection tile |

An action tile has no selected state. Web only: hover is a 4% black layer.

Base's States page gives most disabled components `backgroundStateDisabled`; the tile page keeps `backgroundSecondary` for a disabled action tile. The library follows the tile page. Both are the same gray today.

`loading = true` keeps the height of the tile with its content: the parts stay in their places, unseen, under their placeholders. Pass the content that is on its way, or a stand-in of the same size.

`interactionSource` gets the presses and the focus of the tile. A source that holds a press or the focus shows that state without a finger or a keyboard, as the catalog does.

With `enabled = false` text and icons change by themselves. Pictures need `Modifier.dimWhenDisabled()` from `io.baseui.foundation`, as in the sample. Pass `enabled = false` to the control inside too.

## Behavior

- A tap anywhere selects the tile and its control, or runs the action.
- A second tap on a selected tile clears it in a multiple-choice group. It does nothing in a single-choice group.
- With checkboxes the choice is saved by a button below. With a switch it is saved at once.
- A picture fills its frame, cropped and not stretched: `ContentScale.Crop`. `Fit`, `FillBounds` and centered are allowed when the picture needs it.

## Accessibility

- A tile is one stop. It reads its state, the label, the details, then the role: "Selected, Day pass, $4.00, 24 hours, Button".
- The state is "Checked" with a checkbox, "Selected" with a radio button, "On" with a switch. TalkBack uses the roles checkbox, radio button and switch, VoiceOver says "Button". Always pass `role` for checkbox and switch tiles. A switch tile adds "Double-tap to toggle".
- VoiceOver says "Checked", "Unchecked", "On" and "Off" with a `role` of checkbox or switch. For radio tiles it says "Selected" for the chosen one only. Translate the words once: `BaseTheme(strings = BaseStrings(checked = …))`.
- A [Tag](tag.md) is read before the label. Text at the top is read before text at the bottom.
- A `NotificationBadge` and a dot are silent. Base reads what they mean first: "New items, Activity, 24 items, Last updated yesterday, Button". Give the badge in `trailing` these words, and they come before the label: `HintBadge(Modifier.semantics { text = AnnotatedString("New items") })`.
- Icons in `leading` get `contentDescription = null` unless they add a fact that the text does not have.
- MUST NOT put a second button or link inside a tile.
- A loading tile is one stop that says "Loading" (`BaseStrings.loading`), without a role, and cannot be tapped, the library's own, as a loading [Message card](message-card.md).
