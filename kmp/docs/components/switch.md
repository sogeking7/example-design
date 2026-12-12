# Switch

Turns one setting on or off, with immediate effect. Code: `Switch` in `io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/005456-switch

## Use it for

- One yes/no setting or preference that applies the moment it is tapped.
- Each item in a list of settings that do not depend on each other.

## Use something else

| Need | Use |
|---|---|
| The choice counts only after a button tap (terms, forms, surveys) | [Checkbox](checkbox.md) |
| Two options that are not yes/no, such as "Light / Dark" | [SegmentedControl](segmented-control.md) or [RadioGroup](radio.md) |
| One action, such as downloading a file | [Button](button.md) |
| One control that selects or clears all others | `TriStateCheckbox` with child checkboxes, see [Checkbox](checkbox.md) |
| Picking one turns the others off | [RadioGroup](radio.md), or [ButtonGroup](button-group.md) with a single selection |

## Code

```kotlin
var alerts by remember { mutableStateOf(true) }

// Usual form: the whole row toggles.
ListItem(
    text = "Trip alerts",
    description = "Arrival time and route changes",
    trailing = { Switch(checked = alerts, onCheckedChange = null) },
    modifier = Modifier.toggleable(alerts, role = Role.Switch) { alerts = it },
)

// On its own, with a label before it that is part of the touch target. The switch sits at the end.
Switch(checked = alerts, onCheckedChange = { alerts = it }, label = "Trip alerts")
```

With `onCheckedChange = null` the switch does not react to taps: the row MUST carry `Modifier.toggleable` with `Role.Switch`. To disable such a row, pass `enabled = false` to the row, to
`toggleable` and to the switch.

## Anatomy

A knob that slides along a track. Both are required. There is no icon or text inside the switch.

## Variants

The site has one look per platform. `Switch` picks it by itself: `SwitchStyle.Ios` on iOS, `SwitchStyle.Android` on Android.
SHOULD NOT pass `style`, unless the app must look the same everywhere (the library's own rule).

## Rules

- MUST take effect at once. Never pair a switch with a Save, Agree or Confirm button.
- MUST offer a plain on/off, yes/no or true/false choice. The two sides MUST NOT have names of their own, such as
  "Personal" and "Business".
- MUST name a state, not an action: "Trip alerts", not "Turn on trip alerts". If turning it off does not undo what turning
  it on did, it is an action: use a button.
- MUST let a tap on the label toggle it: make the whole row toggleable, or pass `label`.
- MUST NOT let one switch change another switch, and MUST NOT use a switch as "Select all".
- MUST NOT use switches to pick one item from a list of options.
- SHOULD sit at the end of a [ListItem](list-item.md), with the setting name at the start. An icon before the name and one
  or two lines of explanation below it are fine. A [Tile](tile.md) can hold a switch in its top end corner.
- SHOULD be preferred over a checkbox on phones for settings that apply at once.

## Specs

| Part | iOS | Android |
|---|---|---|
| Track | 52 x 32, fully round | 34 x 14, fully round |
| Knob | 28 x 28, inside the track, inset 2 | 20 x 20, higher than the track, sticks out 3 past its end |
| Touch target | at least 52 x 48 | at least 48 x 48 |
| `label` | `labelLarge` before the switch; the row fills its width and the switch sits at the end, as in Base's pictures. At least 16 between them and a row of at least 48, the library's own | same |
| Motion | 200 ms, ease | same |

## States

| State | iOS | Android |
|---|---|---|
| On | track `backgroundInversePrimary`, knob `contentInversePrimary`, no shadow | track `backgroundTertiary`, knob `contentPrimary`, shadow 0 1 4 black 16% |
| Off | track `backgroundTertiary`, knob `contentInversePrimary`, soft shadow like the native iOS switch: the three layers of the [slider](slider.md) knob, the library's own reading of it | track `backgroundTertiary`, knob `contentInversePrimary`, shadow 0 1 4 black 16% |
| Disabled, on or off | track `backgroundStateDisabled`, knob `contentStateDisabled`, no shadow | same |
| Focused (keyboard) | outline 3 in `borderAccent` around the track. With a label, a square outline around the whole row, as in Base's picture | same, around track and knob |

- `contentInversePrimary` is white in the light theme and black in the dark theme, and so is the knob.
- Web only: mobile web uses the Android look, also on an iPhone. Hover makes the knob shadow 0 2 8 black 16%.

## Behavior

- A tap does two things in one step: it changes the switch and applies the setting.
- The knob slides to the other side while the colors change. In right-to-left layouts "on" is on the left (the library's own).
- When the system asks for less motion, the library moves the knob without the slide.

## Accessibility

- The row is one element. VoiceOver reads the label, "On" or "Off", then "Button". TalkBack reads the label, "On" or "Off",
  "Switch", then the action "Double tap to toggle".
- The new state, "On" or "Off", is announced after each change. Do not announce it yourself.
- `Role.Switch` MUST be set on the row when the row toggles. Keep the `Switch` in the row: VoiceOver gets "On" and "Off" from it.
- Translate these two words for iOS once: `BaseTheme(strings = BaseStrings(on = ..., off = ...))`. TalkBack has its own.
- Do not put "switch", "on" or "off" into the label.
