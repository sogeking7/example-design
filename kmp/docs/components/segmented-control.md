# Segmented control

Switches between two to five related options that all stay visible. One is always selected. Code: `SegmentedControl` and
`Segment` in `io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/05421e

## Use it for

- Changing how the same content looks: Grid / List, List / Map.
- Filtering a view: Days / Weeks / Months, Trusted contacts / All contacts.
- Browsing categories inside one view: Domestic / International, Personal / Business.
- One choice in place of radio buttons or a dropdown: a tip of 15% / 20% / 30%.

## Use something else

| Need | Use |
|---|---|
| Yes/no, on/off, true/false | [Switch](switch.md) |
| More than five options, long labels, labels that grow in translation, large text sizes | [ButtonGroup](button-group.md), single selection, scrolling or on several lines |
| Several options at once | [ButtonGroup](button-group.md) with `ButtonGroupMode.Checkbox` or [Checkbox](checkbox.md) |
| New content that slides in from the side and does not repeat in the other sections | [Tabs](tabs.md) |
| Starting an action | [Button](button.md) |

## Code

```kotlin
var view by remember { mutableStateOf(0) }
val transitions = BaseTheme.transitions

Column {
    SegmentedControl(
        segments = listOf(
            Segment("List", icon = MaterialSymbols.Rounded.List),
            Segment("Map", icon = MaterialSymbols.Rounded.Map),
        ),
        selected = view,
        onSelect = { view = it },
        modifier = Modifier.padding(horizontal = 16.dp),
    )
    AnimatedContent(view, transitionSpec = { transitions.contextChange() }) { shown ->
        if (shown == 0) Text("Shops as a list") else Text("Shops on a map")
    }
}
```

```kotlin
// Text only.
var tip by remember { mutableStateOf(1) }
SegmentedControl(labels = listOf("15%", "20%", "30%"), selected = tip, onSelect = { tip = it })

// With a second line and a badge.
var way by remember { mutableStateOf(0) }
SegmentedControl(
    segments = listOf(
        Segment("Delivery", description = "25-35 min"),
        Segment("Pickup", description = "15-25 min"),
        Segment("Dine-in", description = "4 min wait", badge = { NotificationBadge(2, size = BadgeSize.Small) }),
    ),
    selected = way,
    onSelect = { way = it },
)

// A short pair: every segment is as wide as its label.
var half by remember { mutableStateOf(0) }
SegmentedControl(labels = listOf("AM", "PM"), selected = half, onSelect = { half = it }, fillWidth = false)
```

## Anatomy

- Track: the gray surface behind all segments.
- Active tile: the light surface with an outline behind the selected segment.
- Segment: label (recommended), icon (optional), second line below (optional), badge or dot after the label (optional).

| `Segment` | What it does |
|---|---|
| `label` | Always required. Screen readers say it, also when it is not visible |
| `description` | The second line |
| `icon`, `iconPosition` | `SegmentIconPosition.Start` (default): before the label. `Top`: above a smaller label. `Only`: in place of the label |
| `badge` | A count after the label: `{ NotificationBadge(2, size = BadgeSize.Small) }` |
| `dot` | `true` shows a dot at the top end of the label, for something new |
| `enabled` | `false` turns off this segment alone |

## Rules

- MUST have two to five segments, and exactly one selected.
- MUST NOT be used for yes/no. Use a switch.
- MUST keep each label on one line, one or a few words. Text that does not fit is cut with "...".
- The page says labels do not wrap; the [text resizing](../accessibility/text-resizing.md) page says to wrap text instead of cutting
  it. The library follows text resizing: the text grows with the system size, and above 130% a label gets a second line. The 130% is
  the library's own.
- MUST use the second line on all segments or on none (the library's own rule).
- MUST keep the result in the same view: filter it, or show it in another way. MUST NOT open another screen.
- SHOULD give icons a label. Icons alone are only acceptable when people in every culture know them.
- SHOULD be as wide as the main content. A narrower control is fine inside other content.
- SHOULD give way to a button group when translations or larger text do not fit. Check the longest language first.
- SHOULD use a count badge of 16 (`badge`, with `BadgeSize.Small`) or a dot of 8 (`dot = true`).

## Width

| Type | Segment width | Use it for |
|---|---|---|
| Fixed (`fillWidth = true`, the default) | (track width - 8) / number of segments, all equal | the normal case |
| Hug content (`fillWidth = false`) | label + 12 on both sides; each segment has its own width | a short pair next to other content, such as AM / PM |

A fixed control fills the width it gets. Make it narrower with a width: `Modifier.width(240.dp)`.

## Specs

| Part | Value |
|---|---|
| Track height | at least 48 with one line; 60 with a second line |
| Track corner radius | 12 |
| Space between track and segments | 4 |
| Segment corner radius | 8 |
| Space inside a segment | 12 left and right, 8 top and bottom |
| Outline of the active tile | 2 |
| Icon before the label | 16 x 16, 4 to the label |
| Icon above the label, or alone | 16 x 16, as in Base's pictures. The label below it is `labelXSmall`. With the icon on top a segment is 50 high and the control 58 |
| Count badge | 16 x 16, 4 after the label |
| Dot badge | 8 x 8, 2 after the label, at the top of the label |
| Label | `labelSmall` |
| Second line | `paragraphXSmall`, centered below the label |

| Part | Active | Inactive |
|---|---|---|
| Background | `backgroundPrimary` | `backgroundTertiary` (the track) |
| Outline | `borderSelected` | none |
| Icon, label, second line | `contentPrimary` | `contentTertiary` |

The text of the page names `borderOpaque` for the outline of the active tile; all its pictures show a black one (`borderSelected`).

## States

| State | Active segment | Inactive segment |
|---|---|---|
| Pressed | 8% black on the tile, outline `borderSelected` | 8% black on the segment |
| Focused (keyboard) | outline 3 in `borderAccent` in place of the normal one | outline 3 in `borderAccent` |
| Disabled | `backgroundPrimary` without outline, all content `contentStateDisabled` | `backgroundTertiary`, all content `contentStateDisabled` |
| Loading | a placeholder in the size of the track | - |

```kotlin
Placeholder(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(48.dp), BaseRadius.large)
```

Web only: hover puts 4% black on a segment.

## Behavior

- A tap on an inactive segment selects it and clears the one before. The tile slides along the track to its new place.
- If the content below changes, the old content fades out and the new one fades in while the tile moves.
- In right-to-left layouts the first segment is on the right.
- With reduced motion the tile jumps to its new place.

## Accessibility

- Each segment is one element. Label and second line are read together.
- Order: first to last segment, with its position: "Selected, Delivery, 25 to 35 minutes, Button, 1 of 3", then "Pickup, 15 to
  25 minutes, Button, 2 of 3". VoiceOver and TalkBack say the same; TalkBack adds "Double-tap to activate".
- In the library TalkBack says "Radio button" in place of "Button". VoiceOver does not get the position, as Compose has no way to
  pass it on iOS. Do not write "1 of 3" into the label.
- Screen readers skip the badge and the dot. Say what it means in the label or in the content below.
- Two lines are the most a label gets with enlarged text. Test with the largest text size and switch to a button group if needed.
