# Field group

Two or three fields side by side under one label and one hint, such as a title and a name. Code: `FieldGroup` in
`io.baseui.components`. Base status: in Uber's Figma file only.

Source: Base's [text field](text-field.md) page names a field group among its ready-made setups, without a page of its own.
The look comes from Uber's Figma file, frame "Input - Field group" (`21154:265593`), variants Size=Small, Medium and Large
(`21154:265600` to `21154:265602`); see [Coverage](../coverage.md#figma-file). How it speaks and the rules for the fields
inside are the library's own. The rules for label, hint and errors in [Text field](text-field.md) apply here too.

## Use it for

- Parts of one answer that read better together: title and name, first and last name, month and year of a card.

## Use something else

| Need | Use |
|---|---|
| Fields that each need a label of their own | Separate [text fields](text-field.md), 16 apart, at most 2 in a row |
| A phone number with its country | [PhoneNumberField](phone-and-card-fields.md) |
| One label and hint for checkboxes, radios or other controls | `FormControl`, see [Text field](text-field.md) |

## Code

```kotlin
val titles = listOf("Mr.", "Ms.", "Mx.")
var title by remember { mutableStateOf<String?>(null) }
var name by remember { mutableStateOf("") }

FieldGroup(label = "Name", modifier = Modifier.padding(horizontal = 16.dp), hint = "As on your ID") {
    Select(titles, title, { title = it }, Modifier.weight(1f), placeholder = "Title")
    TextField(name, { name = it }, Modifier.weight(2f), placeholder = "Full name", contentDescription = "Full name")
}
```

The group draws the label, the hint and the space between the fields. The fields inside are ordinary fields without a label
or a hint of their own. Give each one:

- a `Modifier.weight`, so that they share the width;
- the same `size` and `enabled` as the group;
- a name: `contentDescription` for a text field, and a placeholder that says what goes in, since nothing else on screen does.

An error belongs to the group and to the field that is wrong:

```kotlin
var first by remember { mutableStateOf("") }
var last by remember { mutableStateOf("") }
var checked by remember { mutableStateOf(false) } // true after the first attempt to continue
val missing = checked && last.isBlank()
val status = if (missing) FieldStatus.Error else FieldStatus.None

FieldGroup(label = "Name", hint = if (missing) "Add your last name" else null, status = status) {
    TextField(first, { first = it }, Modifier.weight(1f), placeholder = "First name", contentDescription = "First name")
    TextField(last, { last = it }, Modifier.weight(1f), placeholder = "Last name", contentDescription = "Last name", status = status)
}
```

`status` of the group colors the hint and announces it. `status` of a field draws its outline.

## Anatomy

From top to bottom, 8 apart: label (optional), the fields in a row, hint (optional). The Figma file shows a select and a text
field, and can show a third field.

## Rules

- SHOULD group only parts of one answer. Each field needs no label of its own because the group label covers all of them.
- SHOULD hold 2 fields. A third only when all three are short, such as day, month and year (the library's own rule: Base asks
  for at most 2 fields in a row on a phone, and the Figma group can show a third).
- MUST have a label for the group. The placeholder of each field says which part goes in (the library's own rule: in a group it
  is the only visible name of a field, and it is gone once people type, so the order of the parts must be the usual one).
- MUST show one message, below the group, as for a single field. MUST NOT put a hint under each field.
- MUST give the field that is wrong the status of the group, so that its outline shows where the error is.

## Specs

| | Small | Medium (default) | Large |
|---|---|---|---|
| Height with label and hint | 88 | 104 | 116 |
| Height of the fields | 36 | 48 | 56 |
| Label | `labelSmall` | `labelMedium` | `labelLarge` |

| Part | Value |
|---|---|
| Label, fields, hint | 8 apart |
| Between the fields | 8, half the 16 between separate fields |
| Fields | as a [text field](text-field.md) or [select](select.md) of the same size |
| Width | the fields share the width of the group by their weights. In the Figma file the select is as wide as "Mr." and its arrow, and the text field takes the rest |
| Hint | as in a text field: `paragraphSmall`, error and success with their icon and color |

## Behavior

- The fields stay in one row and never wrap. With large text they grow in height, and a long value or placeholder ends with
  "...".
- `ImeAction.Next` on the keyboard of a text field moves to the next field, as in any form.
- The group does not pass `size` or `enabled` to the fields: pass them to each one.

## Accessibility

- The label of the group is its own stop, before the fields. The hint is a stop after them; an error or success message is
  announced when it shows.
- Text fields inside also say the hint of the group, and its error message, as if it were their own.
- A [Select](select.md) has no name of its own without a label: it is read by its value, or by its placeholder while empty. Give
  it a placeholder that names it, such as "Title".
- The order is the order of the screen: label, the fields from the start, hint. In right-to-left layouts the first field is at
  the right.
