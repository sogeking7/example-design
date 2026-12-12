# Tag

A keyword on or next to an element: its status, category or a key property. People can also use it to filter. Code: `Tag` in
`io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/62e25d

## Use it for

- Display tags, which only show something: a status, an offer, a property, a category, a rank.
- Selection tags, which people add, pick or remove: search filters, chosen values of an input.

## Use something else

| Need | Use |
|---|---|
| A count or a dot for something new | [Badge](badge.md) |
| An action such as "Add" or "Share" | [Button](button.md) |
| Picking exactly one of a few options | [SegmentedControl](segmented-control.md) or [RadioGroup](radio.md) |
| A message with an explanation | [Banner](banner.md) |

## Code

```kotlin
// Display tags.
FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
) {
    Tag("New", color = BaseHue.Green, kind = TagKind.Primary)
    Tag("Vegetarian", color = BaseHue.Green, leading = { Icon(MaterialSymbols.RoundedFilled.Eco, contentDescription = null) })
    Tag("12 min walk")
}
```

```kotlin
// Filters: several can be picked.
val all = listOf("Open now", "Parking", "Terrace")
var picked by remember { mutableStateOf(setOf("Parking")) }

FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
) {
    all.forEach { name ->
        Tag(
            text = name,
            selected = name in picked,
            onClick = { picked = if (name in picked) picked - name else picked + name },
        )
    }
}
```

```kotlin
// Values people can remove. Keep a way to add them back close by.
var cities by remember { mutableStateOf(listOf("Porto", "Lyon")) }

FlowRow(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
) {
    cities.forEach { city -> Tag(city, onDismiss = { cities = cities - city }) }
    IconButton(MaterialSymbols.Rounded.Add, "Add a city", onClick = { }, size = ButtonSize.XSmall)
}
```

- Every tag has a border in its color, display tags too, as in the spec and the examples of the site. A disabled tag has none.
- `leading` and `trailing` take an icon before or after the label, such as a caret on a tag that opens a menu. The tag sets
  its size and color.
- `selected` works only together with `onClick`.
- A tag people can remove is read by its text with the action "delete", as on the site: "Porto, Button, Double-tap to
  delete". Translate the word once with `delete` of `BaseStrings` in `BaseTheme(strings = ...)`, or pass `dismissLabel`.

## Anatomy

| Part | Required |
|---|---|
| Container | yes |
| Label | yes |
| Icon at the start | no |
| Icon at the end | for tags people can use |

Base's anatomy marks the icon at the end as required for actionable tags, and all its pictures of such tags show the cross.
The library draws the cross only with `onDismiss`. A tag with `onClick` alone has no icon at the end unless you pass `trailing`.

## Variants

| `TagKind` | Look | Use it for |
|---|---|---|
| `Primary` | solid color | offers, status, new features. On top of a picture or in line with content |
| `Secondary`, default | light fill, colored text | properties and categories, in groups with other facts |

Colors have no fixed meaning: pick by content. `BaseHue` has Gray (default), Red, Orange, Yellow, Green, Blue, Purple and
Magenta. Teal and Lime are extra in the library.

## Rules

- MUST use primary tags rarely. If everything is solid, nothing stands out. Exceptions: known colors such as transit lines,
  and status that is truly urgent.
- MUST use secondary tags for a group of properties.
- MUST hug the text. Never stretch a tag or give it a fixed width.
- MUST keep the text on one line. A tag grows up to the edge of its container, then the text is cut.
- MUST split a long text into several tags, side by side. A group that does not fit continues on the next line.
- MUST NOT sit inside a line of text, such as in the middle of a label.
- MUST let people add back what they removed, in an easy way.
- MUST keep selection tags inside or right next to the input they belong to.
- SHOULD have few tags per screen. Decide on a limit, and on which tags can be tapped.

## Content

- One or two words, as a noun, adjective, product name, place or distance. No verbs.
- For tags made from data use words such as "Recommended" or "Popular".
- Short units for time and distance: "12 min walk", "0.8 mi".

## Specs

The website names small, medium and large but gives no numbers for them. The record of the Figma file (`DesignTest.kt`) holds
the width that the cross adds: gap plus icon, 16, 20, 24 and 32. Base's Corner radius page gives 4 for tags. The other values
are the library's own:

| `TagSize` | Height | Padding at the sides | Gap | Icon | Border, selected | Radius | Text |
|---|---|---|---|---|---|---|---|
| `XSmall` | 20 | 4 | 4 | 12 | 1, 1.5 | 4 | `labelXSmall` |
| `Small`, default | 24 | 6 | 8 | 12 | 1, 2 | 4 | `labelSmall` |
| `Medium` | 32 | 8 | 8 | 16 | 1, 2 | 4 | `labelMedium` |
| `Large` | 40 | 10 | 12 | 20 | 2, 3 | 4 | `labelLarge` |

The cross takes the space of an icon. It is drawn 4 larger, the library's own.

Space between tags: 8 side by side, as in the pictures of the site. Between rows the pictures show 8 for display tags, and 8 or
12 for tags people can remove.

| Kind | Content | Fill | Border | Border when selected |
|---|---|---|---|---|
| Primary | `contentOnColor` | `<hue>600` | `<hue>700` | `borderSelected` |
| Primary, yellow | `contentOnColorInverse` | `yellow300` | `yellow400` | `borderSelected` |
| Secondary | `<hue>700` | `<hue>50` | `<hue>100` | `<hue>600` |
| Secondary, gray | `contentPrimary` | `gray50` | `gray100` | `gray600` |
| Disabled, both kinds | `<hue>300` | `<hue>50` | none | none |

Selected secondary gray: Base's text gives `borderSelected`, its pictures draw `gray600`. The Figma file uses `gray600`, so the
library does too.

The tokens turn over to the dark theme on their own: solid tags get darker, secondary tags get a dark fill with light text. Do
not set colors by hand.

## States

| State | Look |
|---|---|
| Enabled | as above |
| Pressed | 8% black over the tag, for both kinds, as in Figma's State=Pressed |
| Focused | outline 3 `borderAccent` |
| Selected | darker, thicker border |
| Disabled, `enabled = false` | light fill with pale text, the same for both kinds |

Web only: hover is 4% black.

`interactionSource` takes the presses and focus of a tag that can be tapped. Pass your own to follow them, for example to
show a tooltip while the finger is down:

```kotlin
// top level
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState

@Composable
fun OpenNowFilter(selected: Boolean, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Tag("Open now", selected = selected, onClick = onClick, interactionSource = source)
        if (pressed) Text("Shows places that are open at this hour")
    }
}
```

## Behavior

- Display tags do nothing on tap.
- With `onDismiss` alone, a tap anywhere on the tag removes it. With `onClick` too, only the cross does.
- The cross is then a second target, and narrower than 48: its touch area ends where the label starts. This goes against
  Base, which asks for targets of at least 48 and shows a removable tag as one target. Prefer `onDismiss` alone. With both,
  SHOULD use `Medium` or `Large` on a phone (the library's own rule).
- A tap on a filter tag picks or drops it and updates the results.
- Tags may lie on top of a picture, or take up space in the layout.

## Accessibility

- A display tag is read with the element it belongs to, as part of one sentence: "Order 18, Status: late". Merge it into the
  row or card, and make sure the word makes sense when heard.
- A tag with `onClick` is a button: "Porto, Button". With `onDismiss` alone, the tag is a button named by its text, whose action
  is "delete": "Porto, Button, Double-tap to delete". With both, the tag stays one element: "delete" is a custom action of
  it, as Base asks to give a tag that can be tapped words for every action. The cross is not read on its own.
- A selected tag says "Selected".
- The color is never the only sign of the status: the word carries it.
