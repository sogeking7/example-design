# Checkbox

Lets people pick any number of options, or confirm a single one. Base calls it "Check". Code: `Checkbox` and
`TriStateCheckbox` in `io.baseui.components`. Base status: current, v1.0.

Sources: https://base.uber.com/6d2425e9f/p/83ffb9, https://base.uber.com/6d2425e9f/p/48d6dc (Checkbox 2.0, future)

## Use it for

- Choosing none, one or several options from a list: filters, add-ons, preferences, surveys.
- Agreeing to something in a form, such as terms and conditions.
- Choices that count only after a final button tap: Apply, Next, Confirm.
- "Select all" above a list of options.

## Use something else

| Need | Use |
|---|---|
| The change applies at once, without a button | [Switch](switch.md) |
| Only one option may be chosen | [RadioGroup](radio.md), or [ButtonGroup](button-group.md) with a single selection |
| Short filters that should look like buttons | [ButtonGroup](button-group.md) with `ButtonGroupMode.Checkbox` |

## Code

```kotlin
// On phones: one list item per option. The whole row is the touch target.
val amenities = listOf("Extra legroom", "Wi-Fi", "Charger")
var picked by remember { mutableStateOf(setOf<String>()) }

Column {
    SectionHeading("Choose your amenities")
    amenities.forEachIndexed { index, name ->
        val checked = name in picked
        ListItem(
            text = name,
            trailing = { Checkbox(checked = checked, onCheckedChange = null) },
            divider = index < amenities.lastIndex,
            modifier = Modifier.toggleable(checked, role = Role.Checkbox) {
                picked = if (it) picked + name else picked - name
            },
        )
    }
}
```

```kotlin
// Agreement in a form. The label toggles the box too.
var agreed by remember { mutableStateOf(false) }
var tried by remember { mutableStateOf(false) }
val missing = tried && !agreed

FormControl(
    label = null,
    hint = if (missing) "Agree to the terms to continue" else null,
    status = if (missing) FieldStatus.Error else FieldStatus.None,
) {
    Checkbox(
        checked = agreed,
        onCheckedChange = { agreed = it },
        label = "I agree to the terms and conditions",
        error = missing,
    )
}
Button("Confirm", onClick = { tried = true }, kind = ButtonKind.Primary)
```

```kotlin
// "Select all" with children.
import androidx.compose.ui.state.ToggleableState

val toppings = listOf("Ketchup", "Pickles", "Cheese")
var chosen by remember { mutableStateOf(setOf("Pickles")) }
val all = when (chosen.size) {
    0 -> ToggleableState.Off
    toppings.size -> ToggleableState.On
    else -> ToggleableState.Indeterminate
}

Column(Modifier.padding(horizontal = 16.dp)) {
    TriStateCheckbox(
        state = all,
        onClick = { chosen = if (all == ToggleableState.On) emptySet() else toppings.toSet() },
        label = "Select all",
    )
    toppings.forEach { name ->
        Checkbox(
            checked = name in chosen,
            onCheckedChange = { chosen = if (it) chosen + name else chosen - name },
            modifier = Modifier.padding(start = 24.dp),
            label = name,
        )
    }
}
```

With `onCheckedChange = null` the checkbox does not react to taps: the row MUST carry `Modifier.toggleable` with
`Role.Checkbox`. To disable such a row, pass `enabled = false` to the row, to `toggleable` and to the checkbox.

## Anatomy

- A square container. Always there, except in the preselected state.
- An icon inside: a checkmark when selected, a minus when indeterminate, nothing when unselected.
- A label next to it, or the text of the list item.

## Variants

| State | Look | Meaning |
|---|---|---|
| Unselected | empty square with an outline | off, not chosen |
| Selected | filled square with a checkmark | chosen in this session |
| Indeterminate ("mixed") | filled square with a minus | some, but not all, children are chosen |
| Preselected | checkmark without a square | chosen in an earlier session |

`preselected = true` draws a checked option without its box. Base uses this look for a choice from an earlier session, and the
selected look for a choice made in this session. It gives the preselected look a pressed state, so it can take taps. Base does not
say how an option looks after people change it; the library draws what you pass.

## Rules

- MUST work on its own: checking one box never clears another. The only exception is a parent with children.
- MUST be confirmed by a button when it is part of a form. MUST NOT use a [Switch](switch.md) next to a Save or Confirm button.
- MUST make the whole list item the touch target on phones. MUST NOT make the small box the only place to tap.
- MUST let a tap on the label toggle the box.
- MUST have a heading or label above the list that says what people choose.
- MUST show the parent as indeterminate only while some, but not all, children are checked.
- SHOULD be used for settings only when a button saves them. For settings that apply at once use a switch.
- SHOULD use `error = true` only when a required choice is missing or the choice itself is the problem.

## Content

Heading of the list:

- A noun phrase, a short sentence or a question. No end punctuation, except the question mark.
- It MUST make sense without the options: "Choose your toppings", not "Top with". Half sentences break in translation.
- Body text below it is fine. Full sentences there end with a period. "Check all that apply" is fine when it helps.

Options:

- Keep all options in the same form: all nouns, or all short phrases. Do not mix "Onions" with "Cheese is missing".
- Say what people get, not what they do not get: "Send me offers", not "Do not send me offers".
- Aim for fewer than three words. Avoid line breaks. Never use end punctuation.
- One checkbox alone, such as an agreement, can have a sentence, a phrase or a noun. Still no end punctuation.

## Specs

| Part | Value |
|---|---|
| Icon area | 24 x 24 |
| Square inside it | 20 x 20, square corners, outline 3 |
| Preselected checkmark (`checkmark_small`) | the whole icon area of 24. The picture of the page draws it larger than the checkmark in the square |
| In a list item | centered in a column of 64 at the end (or start) of the row |
| Label next to the box | `labelLarge`, gap 16 |
| Touch target | the whole row, box and label, at least 48 high |

Web only: three sizes. Icon 24 with `labelLarge`, gap 16. Icon 20 with `labelMedium`, gap 8. Icon 16 with `labelSmall`, gap 8.

## States

Colors are the same for selected, indeterminate and preselected, unless the table says otherwise.

| State | Selected, indeterminate | Unselected | Label |
|---|---|---|---|
| Enabled | `contentPrimary` | `contentTertiary` | `contentPrimary` |
| Pressed | `contentPrimary` with 20% white on top | `contentTertiary`, 8% black over the 24 x 24 area | `contentPrimary` |
| Focused (keyboard) | outline 3 in `borderAccent` around box and label, square corners | same | `contentPrimary` |
| Disabled | `contentStateDisabled` | `contentStateDisabled` | `contentStateDisabled` |
| Error | `contentNegative` | `contentNegative` | `contentNegative` |

- The checkmark and the minus have the color of the background. On the page a pressed preselected checkmark gets 8% black
  behind it; the library puts 20% white on top.
- The text of the page names `borderSelected` for the focus outline; its picture shows the blue of `borderAccent`, as the library does.
- Web only: hover adds 10% white to filled boxes and 4% black to the others.

## Behavior

- A tap switches between selected and unselected. Disabled boxes keep showing their value.
- Parent unselected or indeterminate, tapped: selects all children. Parent selected, tapped: clears all children.
- A long label wraps to the next line. The box and the first line share the same top edge; the box is not centered on the block.
- In right-to-left layouts the box moves to the right of its label.
- The box fills in the first half of 300 and then grows its mark, as Telegram's square checkbox: see [The feel of Telegram](../foundations/motion.md#the-feel-of-telegram). Base defines no motion for checking: the library's own, the owner's decision of 2026-12-13.

## Accessibility

- Box and label are one element with one focus stop. The icon is never read on its own.
- VoiceOver: "Selected, I agree to the terms and conditions, Button". Unselected: label, "Button", "Double-tap to select". The
  library adds the state as a word: "Checked", "Unchecked" or "Mixed".
- TalkBack: label, "Checked" or "Not checked", "Checkbox", "Double-tap to toggle".
- A parent in the mixed state is read as mixed (iOS) or partially checked (Android), never as unchecked. Use
  `TriStateCheckbox` for it, or `Modifier.triStateToggleable` on the row.
- VoiceOver gets these words from the checkbox, also when the row takes the tap, so keep it in the row. Translate them once for the
  app: `BaseTheme(strings = BaseStrings(checked = ..., unchecked = ..., mixed = ...))`. TalkBack has its own.
- A box without visible text MUST get a name: `Modifier.semantics { contentDescription = "..." }`.
- Do not put "checked" or "checkbox" into the label. The state does not change the name.

## Checkbox 2.0 (future)

Not available yet. Do not build it by hand. Planned: a box of 16 x 16 in a pressed-state layer of 32 x 32, no label of its
own, and a "danger" tone for errors and risky consent. Inside a row only the row shows the pressed state. Motion is not
specified: do not invent any.
