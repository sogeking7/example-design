# States

How components look and behave while people use them. The library draws these states. Use this page to pass the right
parameters, and to build custom components that match.

Source: https://base.uber.com/6d2425e9f/p/65ae6d. Base status: transitional, v1.5.

## States of components that people tap

Buttons, avatars, tiles, list items and similar.

| State | Meaning | Looks like | In the library |
|---|---|---|---|
| Preloading | The content loads for the first time | A [Placeholder](../components/placeholder.md) replaces most images and text | `Placeholder`, `TextPlaceholder` in a `PlaceholderGroup`; `loading = true` on a `MessageCard` |
| Enabled | Can be used | Normal look | default |
| Disabled | Cannot be used now | Text `contentStateDisabled`, background `backgroundStateDisabled`, images at 40% opacity | `enabled = false`, and `Modifier.dimWhenDisabled()` on your own images |
| Pressed | A finger is down | A layer on top: black 8% on light components, white 20% on dark ones | automatic, and each phone shows it in its own default way. Android: the ripple of the system, inside the bounds of the element. iOS: the highlight of UIKit, the whole element takes the layer at once and it fades out in 100 after the finger lifts. A [TimedButton](../components/timed-button.md) shows it at once on both. Where pressed is a color instead, as on a [Link](../components/link.md), page numbers and calendar days, the color stays at least 200, so that a quick tap is seen. The platform's own feedback, the 100 and the 200 minimum are the library's own: Base says only that the layer starts where the finger touched, which the ripple of Android does and the highlight of iOS does not |
| Focused | Reached with a keyboard, a switch or the voice | Outline of 3 in `borderAccent` | automatic, with a keyboard |
| Selected | The current choice, sometimes of a group | See below | `selected`, `checked` |
| Unselected | Can be chosen | Normal look | `selected = false` |
| Warning | Something needs attention | Warning colors of the component | `Status.Warning` on messages |
| Error | Something is wrong | Red outline or text, and a message | `FieldStatus.Error`, `error = true` |
| Loading | An action runs | A spinner or progress bar in or near the component | `loading = true` |

Web only: hover puts black 4% on light components and white 10% on dark ones.

## Selected

It MUST stand out with a contrast of at least 3:1 to the unselected look, and MUST NOT rely on color alone.

| Component | Selected look |
|---|---|
| Small: buttons, chips | Fill `backgroundInversePrimary`, text `contentInversePrimary` |
| Large, or holding others: tiles, cards, list items, inputs, segmented control | Outline of 3 in `borderSelected` |

If the guide of a component gives another width, follow that guide. The segmented control, for example, uses 2.

## States of other components

| Component | States | In the library |
|---|---|---|
| [Switch](../components/switch.md) | on, off | `checked` |
| [Checkbox](../components/checkbox.md), [Radio](../components/radio.md) | selected before the person did anything, unselected, selected, partly selected | `checked`, `TriStateCheckbox`, `selected` |
| [TextField](../components/text-field.md) | preloading, enabled, focused, active, active while typing, complete, read-only, loading, error | `status`, `readOnly`, `loading`, `enabled` |
| [Link](../components/link.md) | enabled, visited, focused, disabled | `visited`, `enabled` |
| [Accordion](../components/accordion.md), [TreeView](../components/tree-view.md) | collapsed, expanded | see the guide |
| [DraggableList](../components/draggable-list.md) | being dragged, dropped, over a place to drop | automatic |

## Code

```kotlin
var plan by remember { mutableStateOf("Monthly") }
var saving by remember { mutableStateOf(false) }

Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
    Tile("Monthly", { plan = "Monthly" }, Modifier.fillMaxWidth(), selected = plan == "Monthly")
    Tile("Yearly", { plan = "Yearly" }, Modifier.fillMaxWidth(), selected = plan == "Yearly")
    Tile("Family", {}, Modifier.fillMaxWidth(), lines = listOf("Not in your country yet"), selected = false, enabled = false)
    Button("Save plan", { saving = true }, Modifier.fillMaxWidth(), size = ButtonSize.Large, loading = saving, kind = ButtonKind.Primary)
}
```

A custom component that can be tapped, with the press layer and the disabled colors of Base:

```kotlin
// top level
import io.baseui.foundation.BaseIndication

@Composable
fun SeatButton(name: String, taken: Boolean, selected: Boolean, onClick: () -> Unit) {
    val colors = BaseTheme.colors
    val fill = when {
        taken -> colors.backgroundStateDisabled
        selected -> colors.backgroundInversePrimary
        else -> colors.backgroundTertiary
    }
    val ink = when {
        taken -> colors.contentStateDisabled
        selected -> colors.contentInversePrimary
        else -> colors.contentPrimary
    }
    // A dark fill needs the light layer.
    val layer = if (selected) {
        BaseIndication(colors.hoverOverlayInverseAlpha, colors.pressedOverlayInverseAlpha)
    } else {
        BaseIndication(colors.hoverOverlayAlpha, colors.pressedOverlayAlpha)
    }
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(BaseRadius.radius8)
            .background(fill)
            .selectable(selected, interactionSource = null, layer, enabled = !taken, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(name, color = ink, style = BaseTheme.typography.labelMedium) }
}
```

## Rules

- MUST take state colors from `BaseTheme.colors`. They change with dark mode.
- MUST show that something is selected in a second way besides color: a check mark, an outline, a filled knob.
- MUST NOT disable a button to show that input is missing. Leave it enabled and say after the tap what is missing, see
  [Forms](forms.md). If it has to be disabled, say why.
- MUST dim images in disabled components to 40%. In a `ListItem` or `Tile` add `Modifier.dimWhenDisabled()` from
  `io.baseui.foundation` to your own images: it follows `enabled` of the row. Text, icons and `Avatar` do it by themselves. In
  a custom component use `Modifier.alpha(0.4f)`.
- MUST use a placeholder for the first load, and a progress component for an action that runs.

## Accessibility

- Give a custom component the matching modifier, so that screen readers know the state: `Modifier.toggleable`,
  `Modifier.selectable`, or `enabled = false` on `clickable`.
- The state is read by the system: "selected", "dimmed", "checked". Do not write it into the label.
- An error needs text. A red outline alone is not enough.
