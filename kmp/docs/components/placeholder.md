# Placeholder

Shimmering blocks in the place of content that is still loading. Code: `Placeholder`, `TextPlaceholder`, `PlaceholderGroup` in
`io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/48ea86

## Use it for

- The first load of a screen or section, when the wait is short and the layout of the content is known.
- A part that still loads while the rest is there already, for example from the cache. People can start to read.

## Use something else

| Need | Use |
|---|---|
| Waiting after the person did something, such as tapping Save | [Spinner](progress-circle.md), or `loading` of a [Button](button.md) |
| How much is done or left | [ProgressBar](progress-bar.md) or [ProgressCircle](progress-circle.md) |
| The layout of the result is not known | [Spinner](progress-circle.md) |
| Loading is over and there is nothing, or it failed | [EmptyState](empty-state.md) |

Placeholder and progress circle are close. A placeholder fits the first load better, a circle fits the wait after an action.

## Code

```kotlin
// top level
@Composable
fun SavedPlaces(places: List<Pair<String, String>>?) {
    val transitions = BaseTheme.transitions
    AnimatedContent(places, transitionSpec = { transitions.loaded() }) { loaded ->
        if (loaded == null) {
            // Screen readers hear one label for the whole block.
            PlaceholderGroup(label = "Loading saved places") {
                Column {
                    repeat(4) {
                        Row(Modifier.padding(16.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
                            Placeholder(Modifier.size(36.dp), CircleShape)
                            TextPlaceholder(Modifier.weight(1f))
                        }
                        Divider()
                    }
                }
            }
        } else {
            Column { loaded.forEach { (name, address) -> ListItem(name, description = address, divider = true) } }
        }
    }
}
```

```kotlin
// A photo, a round button and a title
Placeholder(Modifier.fillMaxWidth().height(142.dp), BaseRadius.radius16)
Placeholder(Modifier.width(96.dp).height(36.dp), BaseRadius.pill)
Placeholder(Modifier.width(160.dp).height(24.dp), BaseRadius.radius8)
```

- `Placeholder` has no size of its own: without a size in `modifier` nothing is visible.
- `PlaceholderGroup` is a box without a layout of its own. Put a `Column` or `Row` in it.

## Anatomy

A container in the shape of the content, and a moving gradient. Both are required.

## Variants

| Shape | Code | Stands for |
|---|---|---|
| Rectangle | `Placeholder(Modifier.size(...))`, corners 8 by default (the library's own) | Pictures. Pass `BaseRadius.radius12` for a field or rectangular button, `BaseRadius.radius16` for a card |
| Pill | `shape = BaseRadius.pill` | Chips and rounded buttons |
| Circle | `shape = CircleShape` | Avatars |
| Lines | `TextPlaceholder(lines = 3)` | Text: 2 lines by default and 16 high (the library's own), 8 apart, the last one 60% wide |

Base gives no corners or line sizes. Its examples round text to 4 and cards to about 12; the library takes 8 and 16, their steps in Corner radius 2.0. They draw the lines of a paragraph
14 high and 8 apart, the last one about 60% wide, and the two lines of a list item 16 high and 2 apart.

## Rules

- SHOULD have the size, shape and position of the content that replaces it, so that nothing jumps.
- MUST go away as soon as the content is there. Show it only for the first load, not for each refresh.
- MUST be replaced by a message when loading fails. Which one depends on the place: [EmptyState](empty-state.md) for a whole
  area, as Base shows, [Banner](banner.md) for a part (the library's own rule).
- MUST keep known things real: title, navigation, tabs and dividers stay visible, only the missing parts shimmer.
- SHOULD NOT be used for long waits. Show progress and a reason instead.

## Specs

| Part | Value |
|---|---|
| Base color | `backgroundTertiary` (#E8E8E8, dark theme #383838) |
| Highlight | `backgroundSecondary` (#F3F3F3, dark theme #292929), 40% of the gradient wide, strongest in its middle |
| Angle | 45 degrees |

## Behavior

| Motion | Value |
|---|---|
| Shimmer | from the upper left to the lower right, from 20% before the block to 20% behind it, 1000 ms, quintic ease in and out, repeats without a pause |
| To content or error | content fades in over 500 ms, linear, no delay: `BaseTheme.transitions.loaded()`. The placeholder goes at once, so nothing fades in on top of it, as Base's clean fades ask |

When the system asks for less motion, the library shows a still block in the base color.

## Accessibility

- Put the placeholders of an area into one `PlaceholderGroup`. Screen readers say its `label`, "Loading" by default
  (`BaseStrings.loading`), when the area appears. Name the content when several areas load: "Loading trips".
- The group is static text with no role, as Base gives it: VoiceOver "Loading", TalkBack "Loading." It is not a progress bar.
- Everything inside the group is silent, also text. Keep titles and other real content outside of it.
- `Placeholder` and `TextPlaceholder` outside of a group have no label.
- When only some texts are missing, name them in the label of the element: "Express, loading arrival time, loading price,
  4 seats, Button".
- Never leave a screen silent while it loads.
