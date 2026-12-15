# Stepper field

A text field for a whole number, with a button that raises it and one that lowers it at its end. Code: `StepperField` in
`io.baseui.components`. Base status: in Uber's Figma file only.

Source: none on the public site. The look comes from Uber's Figma file, frame "Input - Stepper" (`21154:265591`), variant
Size=Medium, State=Enabled (`21154:265615`); see [Coverage](../coverage.md#figma-file). The Figma file shows the field and
its states by name only; how it behaves, and the values it does not give, are marked as the library's own. The rules for
label, placeholder, hint and errors in [Text field](text-field.md) apply here too.

## Use it for

- A count in a form that people may want to type, such as guests or tickets, next to other fields.
- Numbers that change by the same step each time, where people often start from a value that is already close.

## Use something else

| Need | Use |
|---|---|
| A count in a list row or a cart, changed mostly by tapping | [Stepper](stepper.md): bigger buttons, no keyboard |
| A large range, where the exact number matters less | [Slider](slider.md) |
| Decimals, money, or a number without limits | [TextField](text-field.md) with `KeyboardType.Decimal` or `KeyboardType.Number` |
| A time or a duration | [TimePicker, DurationPicker](time-picker.md) |

## Code

```kotlin
var guests by remember { mutableStateOf("2") }
val count = guests.toIntOrNull()
val wrong = count != null && count !in 1..20

StepperField(
    value = guests,
    onValueChange = { guests = it },
    modifier = Modifier.padding(horizontal = 16.dp),
    label = "Guests",
    placeholder = "e.g. 2",
    hint = if (wrong) "Choose 1 to 20 guests" else "Up to 20 guests",
    status = if (wrong) FieldStatus.Error else FieldStatus.None,
    range = 1..20,
)
```

- `value` is the text in the field, empty while there is none. Read the number with `value.toIntOrNull()`.
- `range` holds the buttons: they never go past it, and each turns off at its end. A typed number can still be outside it,
  such as 0 above. Check it, and say what to do in `hint` with `FieldStatus.Error`.
- `step` changes the value by more than one: `range = 0..120, step = 5`.
- `size`, `enabled`, `readOnly`, `loading`, `status`, `keyboardActions` and `interactionSource` work as in a
  [TextField](text-field.md). An `interactionSource` that stays focused or pressed holds that look, as the catalog does.
- `contentDescription` names a field without a visible `label`. `increaseLabel` and `decreaseLabel` name the buttons.

## Anatomy

From top to bottom, 8 apart: label (optional), field, hint (optional). In the field: the number or the placeholder at the
start, then the icon of the state (spinner, complete, incomplete), then the two buttons at the end, raise above lower.

## Rules

- MUST set `range` to the real limits. The default of 0 to 99 is seldom right.
- MUST use whole numbers and one step size for the whole range, as for a [Stepper](stepper.md).
- MUST check a typed number and show an error when it is outside the range (the library's own rule: it keeps what people
  type, so that they can fix it).
- SHOULD have a label, and a hint that says the limits: "Up to 20 guests".
- SHOULD use a [Stepper](stepper.md) where people mostly tap: the buttons of this field are small (the library's own rule, see
  Specs).

## Content

- Label: what is counted, as a noun: "Guests".
- Placeholder: an example, "e.g. 2".
- Error: the limits or what to do, "Choose 1 to 20 guests", not "Invalid number".

## Specs

| | Small | Medium (default) | Large |
|---|---|---|---|
| Height of the field | 36 | 48 | 56 |
| With label and hint | 88 | 104 | 116 |
| Buttons, together | 32 x 32 | 36 x 40 | 40 x 48 |
| Arrows | 16 | 20 | 24 |
| Text | `paragraphSmall` | `paragraphMedium` | `paragraphLarge` |

- Medium comes from the Figma file, the heights with label and hint from all three sizes. The buttons of Small and Large are
  the library's own: the arrow and 8 on each side, two arrows high, like Medium.

| Part | Value |
|---|---|
| Field, label, hint, states | as in a [text field](text-field.md) |
| Number | 16 from the start of the field, `contentPrimary`; the placeholder `contentTertiary` |
| Buttons | one block, fill `backgroundTertiary`, corners 8, 8 from the end of the field and centered in its height |
| Arrows | `Keyboard_arrow_up` above `Keyboard_arrow_down`, `contentTertiary`. Base names them `chevron_up_small` and `chevron_down_small` |
| Between the text and the buttons | 8 |
| Touch target of each button | 48 wide, and half the height of the field: 24 in Medium. The library's own: two buttons one above the other cannot both reach 48 inside one field |

## States

The field has the states of a [text field](text-field.md): Enabled, Pressed, Active, Active - Typing, Error, Success,
Incomplete, Complete, Read only, Disabled, Loading. The Figma file also has Focus, which the library draws as Active, as for a
text field. The buttons add these, all the library's own:

| State | Buttons |
|---|---|
| Enabled, active, error and the rest | fill `backgroundTertiary`, arrows `contentTertiary`. On the white fill of an active field the block shows as gray |
| At the end of the range | that button turns off: arrow `contentStateDisabled`. The other one stays on |
| Read only | both off: arrows `contentStateDisabled` on `backgroundTertiary` |
| Disabled | both off, fill `backgroundStateDisabled` like the field |
| Pressed button | black 8% on its half of the block |
| Loading, incomplete, complete | the icon of the state comes before the buttons, as in a [Select](select.md) |

## Behavior

All of this is the library's own:

- A tap on a button adds or takes away one `step`, and keeps the value inside `range`. An empty field counts as 0: in a range
  of 1 to 20 either button puts in 1.
- A tap on a button does not open the keyboard.
- The field keeps only digits, and a minus in front when the range goes below 0. It takes as many digits as the largest number
  of the range: two for 0 to 99. A longer paste is cut there.
- The number keyboard opens. To move on to the next field, keep it in what you pass:
  `keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next)`.
- The up and down keys of a keyboard raise and lower the value while the field has the focus. The buttons take no focus of
  their own.
- In right-to-left layouts the buttons are at the left end. The number keeps its minus in front.
- The buttons do not repeat while held.

## Accessibility

- The field is read as a text field: label and hint, the number or the placeholder, "Text field". Errors are read as in a
  [text field](text-field.md).
- The two buttons are the next stops: "Increase, Button" and "Decrease, Button". At the end of the range a button is read as
  dimmed (VoiceOver) or disabled (TalkBack).
- The words come from `BaseStrings` (`increase`, `decrease`, and the words of a text field). Translate them once with
  `BaseTheme(strings = ...)`, or pass `increaseLabel` and `decreaseLabel`.
- People who use a keyboard step with the arrow keys, see Behavior.
