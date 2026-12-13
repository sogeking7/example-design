# Text field

Collects text that people type on a keyboard. Code: `TextField`, `TextArea`, `SearchField`, `PasswordField` and `FormControl`
in `io.baseui.components`. Base status: current, v1.0. Also called input, input field, form control.

Source: https://base.uber.com/6d2425e9f/p/51073e-text-field

## Use it for

- Personal details: name, address, phone number, email.
- Search terms, and places such as a pickup point or an airport terminal (`SearchField`).
- Writing and sending a message.
- Sign-in data (`PasswordField` for the secret part).
- Comments, feedback and instructions (`TextArea`).

## Use something else

| Need | Use |
|---|---|
| A known set of answers | [Select](select.md), [Radio](radio.md), [Checkbox](checkbox.md) or [SegmentedControl](segmented-control.md). Picking is faster than typing |
| A code of 4 to 8 characters, such as a one-time code | [PinCode](pin-code.md) |
| Phone number with a country code, or a card number | [PhoneNumberField and PaymentCardField](phone-and-card-fields.md) |
| A time, a duration or a date | [TimePicker, DurationPicker](time-picker.md), [DatePicker](calendar-and-date-picker.md) |
| A small number that people raise or lower | [Stepper](stepper.md) |
| A whole number in a form, typed or raised and lowered with buttons in the field | [StepperField](stepper-field.md) |
| Data that cannot change, on a review screen | Plain [Text](text.md) or a [ListItem](list-item.md), not a read-only field |

## Code

```kotlin
import androidx.compose.ui.autofill.ContentType

var email by remember { mutableStateOf("") }
var checked by remember { mutableStateOf(false) } // true after the first attempt to continue
val wrong = checked && "@" !in email

TextField(
    value = email,
    onValueChange = { email = it },
    modifier = Modifier.padding(horizontal = 16.dp),
    label = "Email",
    placeholder = "e.g. name@mail.com",
    hint = if (wrong) "Add an @ to the address" else "We send your receipts here",
    status = if (wrong) FieldStatus.Error else FieldStatus.None,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
    contentType = ContentType.EmailAddress, // the system offers to fill it in
)
```

```kotlin
var query by remember { mutableStateOf("") }
var password by remember { mutableStateOf("") }
var note by remember { mutableStateOf("") }
var tip by remember { mutableStateOf("") }

Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
    // Fully round ends and a search icon. The library's own: the placeholder ("Search" by default) is also its spoken
    // name, and the search key closes the keyboard.
    SearchField(query, { query = it }, placeholder = "Search for a place", onSearch = { /* run the search */ })

    // Dots, with a button that shows the text. Where people choose a password: contentType = ContentType.NewPassword.
    PasswordField(password, { password = it }, label = "Password", placeholder = "Your password")

    // Grows with its content. maxLength shows a counter; a high one leaves room for a full story.
    TextArea(note, { note = it }, label = "Note for the courier", placeholder = "e.g. Leave it at the door", maxLength = 500)

    // Short text at the start or end, such as a currency.
    TextField(
        tip, { tip = it }, label = "Tip", placeholder = "0.00",
        leading = { Text("$") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    )
}
```

```kotlin
var message by remember { mutableStateOf("") }

// Chat: the field grows up to 4 lines (the library's own number), the round send button stands next to it.
Row(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp), Alignment.Bottom) {
    TextField(
        message, { message = it }, Modifier.weight(1f), placeholder = "Write a message", singleLine = false, maxLines = 4,
        contentDescription = "Message to the courier", // there is no visible label
    )
    IconButton(MaterialSymbols.RoundedFilled.Send, "Send", onClick = { message = "" }, kind = ButtonKind.Primary)
}
```

```kotlin
var password by remember { mutableStateOf("") }
var masked by remember { mutableStateOf(true) }
var checking by remember { mutableStateOf(false) }

Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
    // The app holds what the eye chose. masked = false shows the text as typed: Base's "Default" behavior.
    PasswordField(
        password, { password = it }, label = "Password", placeholder = "Your password",
        masked = masked, onMaskedChange = { masked = it },
        loading = checking, // a spinner after the eye
    )
    // People can reveal it and copy it, but not change it.
    PasswordField("CatsHateMondays12", {}, label = "Saved password", readOnly = true)
}
```

Parameters that matter beyond the samples:

| Parameter | What it does |
|---|---|
| `contentType` | What the field is for: `ContentType.PersonFullName`, `AddressStreet`, `PostalCode`, `Username` and so on. Turns on autofill on both systems; on iOS for name, address, email, phone, card number, user name, password and code. `PasswordField` has `ContentType.Password`. Phone, card and one-time code types also make the text run from left to right in every language, the library's own |
| `contentDescription` | The spoken name of a field without a visible `label` |
| `clearable` | The button that empties the field. On by default, also in a `TextArea`: the library's own choice. Off for a `TextField` with `singleLine = false` |
| `maxLength`, `enforceLimit` | The counter, and whether the field also stops at the limit, see Behavior |
| `loading` | Spinner at the end, while the content is checked |
| `visualTransformation` | Shows the text in another form, such as digits in groups. The value stays as typed |
| `PasswordField(masked, onMaskedChange)` | Dots (`true`, the default) or the text as typed. Without `onMaskedChange` the field keeps the choice of the eye itself, starting from `masked` |
| `interactionSource` | Of `TextField`, `SearchField` and `PasswordField`: gives the pressed and focused look, see States. A source that holds an interaction MUST give it to each new listener, as `rememberHeld` of the catalog does |
| `keyboardActions`, `PasswordField(imeAction)` | What the key at the bottom of the keyboard does. `PasswordField` has `ImeAction.Done`, the password keyboard and no autocorrect: the library's own choice |

`TextArea` is a `TextField` with `singleLine = false`, `minLines = 2` and `clearable = true`. Use that form when a long field needs `contentType`, `loading`,
`leading` or `trailing`.

`FormControl` gives the same label, counter and hint to any other control, such as a group of checkboxes:

```kotlin
var bags by remember { mutableStateOf(false) }
var pets by remember { mutableStateOf(false) }

FormControl(label = "Extras", hint = "Your driver sees this before pickup") {
    Column {
        Checkbox(bags, { bags = it }, label = "Large bags")
        Checkbox(pets, { pets = it }, label = "Pet")
    }
}
```

## Anatomy

From top to bottom, 8 apart:

1. Label row: label at the start, character count at the end. Both are optional.
2. Field: leading enhancer (optional), text or placeholder (the placeholder is required), trailing enhancer (optional).
3. Hint (optional): help text, or the error or success message with its icon.

An enhancer is artwork, a short label, or both. At the start the artwork comes first, then the label. At the end the label comes
first, then the artwork.

## Variants

| Variant | Use |
|---|---|
| `TextField` | One line. With `singleLine = false` it grows with the text; use that rarely |
| `TextArea` | Long answers. Starts at 2 lines (`minLines`) and grows |
| `SearchField` | Starts a search. Fully round ends |
| `PasswordField` | Private text, shown as large dots: the Figma file's "Masked" behavior. Use the same masking for bank account data. `masked = false` shows the text as typed: its "Default" behavior. The eye switches between them |
| Country, payment card, PIN | See [phone and card fields](phone-and-card-fields.md) and [PIN code](pin-code.md) |
| Stepper field, field group | See [stepper field](stepper-field.md) and [field group](field-group.md) |

- Not in the library: tags inside a text field (only `MultiSelect` has them), and suggested text that completes the typed word in
  `contentTertiary` inside the field.

## Rules

Label, placeholder and hint:

- SHOULD have a label. Base's own examples leave it out on a search field, a message field, pickup and destination fields, and
  a field under a heading that asks the question.
- MUST have a placeholder that shows what kind of data goes in, best as an example: "e.g. 94109".
- MUST NOT put anything in the placeholder that people need while typing. It is gone after the first character. Use the hint.
- MUST mark only the less common kind of field. Five required fields and one optional: mark the optional one.
- SHOULD write the mark out in the label: "Phone (optional)", "Email (required)". For long labels an asterisk is allowed, and then
  the form MUST explain it: "* Required".
- MUST NOT mix the two styles in a form, and MUST NOT put "required" or "optional" into the hint.

Validation:

- MUST check while people type, so that they know the content is right before they send the form.
- MUST show the message next to its field, through `hint` and `status`.
- MUST NOT show more than one message at a field. When two things are wrong, show one, and the next after that is solved.
- MUST NOT change or remove the outline, icon or color of an error or success. They are needed for accessibility.
- `Error` and `Success` say whether the content is right. `Incomplete` and `Complete` say whether the field is filled. The second
  pair adds to the first and never replaces it.
- SHOULD use `Incomplete` and `Complete` in long forms, so that people find what is left.
- MUST NOT show `Incomplete` before people have touched the field. It applies when the field is empty after that, or when they try
  to go on with an error in it.
- MUST NOT show `Complete` while the field has an error.
- For a new password, SHOULD write its rules above the field. Base's inclusive content page puts help before a field and none after
  it, so that screen reader users hear it first. The password example of the page shows the rules above the field and again below
  it, each with a check or a cross that changes while people type. Follow the inclusive content page: the rules go above.

Disabled, read-only or plain text:

| | Disabled | Read-only | Plain text or list item |
|---|---|---|---|
| Can take focus | no | yes | no |
| Value is sent with the form | no | yes | - |
| Use it for | all fields while the form is being sent | one locked field among fields that can change | all data is locked, or people review the form |

- MUST NOT disable a field whose value still has to be sent. Use `readOnly`.

Character limit (`maxLength`):

- SHOULD set one where short text reads better, such as the name and description of a menu item.
- MUST NOT limit addresses. MUST NOT set a tight limit for names of people: lengths differ a lot between cultures.
- SHOULD set a high limit for messages and reviews.
- MUST say in the hint what to do once the text is too long, with `status = FieldStatus.Error`. The counter only turns red.
- MUST NOT use the place of the counter for other information.

Enhancers:

- SHOULD use a decorative icon or label to tell similar fields apart, or to show a unit or currency.
- SHOULD use an action to make input faster, such as scanning a card or pasting a flight number. In a search with several levels
  the search icon may turn into a back arrow: pass it as `leading` of a `TextField` with `shape = BaseRadius.pill`.
- SHOULD keep actions few. Each one invites wrong taps and takes space from the text.

## Content

- Label: a short noun, "Street address".
- Hint: the rule or the reason, "As written on your license". It has room for up to 3 lines.
- Error: what is wrong or what to do, "Add an @ to the address", not "Invalid input". See [Messages](../content/messages.md).

## Specs

| | Small | Medium (default) | Large |
|---|---|---|---|
| Height of one line | 36 | 48 | 56 |
| Padding top and bottom | 8 | 12 | 16 to an icon of 24, 14 to the line of text. `TextArea`: 16 in every size |
| Padding start and end | 16 | 16 | 16 |
| Between enhancer, text and button | 16 | 16 | 16 |
| Enhancer artwork | 16 | 20 | 24 |
| Enhancer label | `labelSmall` | `labelMedium` | `labelLarge` |
| Text and placeholder | `paragraphSmall` | `paragraphMedium` | `paragraphLarge` |
| Label and counter | `labelSmall` | `labelMedium` | `labelLarge` |

- Large: the page gives a height of 56, padding 16 and `paragraphLarge`, whose line of 28 needs 60 with that padding. The Figma file
  also has 56. The library keeps 56: icons of 24 sit 16 from the top and bottom, the line of text 14.

| Part | Value |
|---|---|
| Space from the field to the screen edge | 16, add it yourself |
| Label, field, hint | 8 apart |
| Corner radius | 8. Search field: fully round |
| Outline in states | 3 |
| Hint | `paragraphSmall`, `contentTertiary`, icon 14, 4 before the text |
| Label color | `contentPrimary` |
| Counter | `contentTertiary`, 8 after the label. An optional icon of 14 goes before it |
| Fill | `backgroundTertiary` |
| Enhancers | `contentPrimary` |
| Placeholder | `contentTertiary` |
| Cursor | `contentPrimary`, the library's own: Base's pictures draw a black cursor but name no token |
| Dots of a `PasswordField` | "●", 0.25 em apart, the library's own. The Figma file draws round dots of 8, 10 and 12 in `Small`, `Medium` and `Large`, 4 apart, in `contentPrimary` |
| Tags in a field | 4 apart |
| Fields side by side | 16 apart; 8 in a [field group](field-group.md), under one label |

- Not in the library: an icon next to the hint in the normal state, or next to the counter.

## States

| State | Fill | Outline 3 | Rest |
|---|---|---|---|
| Enabled | `backgroundTertiary` | none | |
| Pressed | black 8% on top | none | not while the field has focus, the library's own |
| Focus | `backgroundTertiary` | `borderAccent` | no cursor. A keyboard, a switch or the voice moved the focus here, and people have not typed, pressed a key or touched the field since |
| Active, empty or typing | `backgroundPrimary` | `borderSelected` | text `contentPrimary`; a clear button appears with the first character |
| Error | `backgroundPrimary` | `borderNegative` | hint and its icon `contentNegative` |
| Success | `backgroundPrimary` | `borderPositive` | hint and its icon `contentPositive` |
| Incomplete | `backgroundTertiary` | none | filled circle with an x at the end, `contentNegative` |
| Complete | `backgroundTertiary` | none | filled check icon at the end, `contentPositive` |
| Loading | `backgroundTertiary` | none | spinner at the end |
| Disabled | `backgroundStateDisabled` | none | all text and icons `contentStateDisabled` |
| Read-only | `backgroundPrimary` | `borderOpaque` | text `contentPrimary` |
| Page is loading | - | - | a [Placeholder](placeholder.md) in place of label, field and hint |

- Web only: hover puts black 4% on the fill.
- Incomplete: the text of the page names the icon `circle_x`; its pictures show a "!" in a circle. The library follows the text.
- Focus and Active: the page shows only Active. The Figma file has both, in every size and in text area, search and password
  fields: Focus keeps the fill of `backgroundTertiary` (#E8E8E8) with an outline of 3 in `borderAccent` (#276EF1) and no cursor,
  Active turns white (#FFFFFF) with `borderSelected` (#000000) and a cursor. The library draws Focus for a focus that comes in
  keyboard mode, as the outline of 3 in `borderAccent` that marks a keyboard focus on all its parts. A tap, any key but Tab,
  or typing turns it into Active. A focus in touch mode, and a source that only holds a focus, give Active.
- An error or success keeps its outline under a keyboard focus. A read-only field takes the `borderAccent` outline and keeps its
  white fill: the library's own, the Figma file has no focused read-only field.
- Read-only: the Figma file draws the outline 2 wide; the page's 3 wins.
- A `PasswordField` keeps its eye in every state, also read-only and disabled, as the Figma file does. While it loads, the spinner
  comes after the eye.

## Behavior

- One line: when the text reaches the end, it scrolls and the cursor stays visible. The height does not change.
- Several lines: the text wraps and the field grows downwards.
- The clear button empties the field. It shows while people type, next to the eye of a `PasswordField` too, and at the top end of a
  `TextArea`. `clearable = false` turns it off.
- Over the limit the text stays and the counter turns to `contentNegative`: "28/24". The field takes more text than `maxLength`, so
  check the length before you send it. With `enforceLimit = true` it refuses more, and cuts a long paste at the limit. Use that only
  where longer text can never be right, such as a code.
- The hint wraps and ends with "..." after 3 lines. The icon stays on the first line.
- Width: fields fill the content width. At most 2 fields stand next to each other on a phone, 16 apart; with more, labels get cut off
  on small devices.
- The right keyboard saves time: `KeyboardType.Email`, `Phone`, `Number`, `Decimal`, `Uri`. `ImeAction.Next` moves to the next
  field, `ImeAction.Done` ends the last one: the library's own advice, Base asks only for the right keyboard.
- A main button that stays on screen while people type sits right above the keyboard.
- A tap on a [Select](select.md) or [DatePicker](calendar-and-date-picker.md) takes the focus from the field and closes the keyboard
  (the library's own).

## Accessibility

- The field is one element. VoiceOver reads label and hint, then the value or the placeholder, then "Text field, Double-tap to edit".
  TalkBack reads the value or placeholder, then "Edit box for" with the label; the hint can be a stop of its own after it.
- The clear button is the next stop: "Clear text, Button".
- The eye of a `PasswordField` says "Show password" or "Hide password". The words are the library's own: Base draws the eye but
  gives no text for it.
- What screen readers add per state:

| State | Added text |
|---|---|
| Error | "Has error:" before the hint, "Please update" after it |
| Success | "Meets requirements" with the hint |
| Incomplete, complete | "Not filled out", "Filled out" |
| Loading | "Is loading" |
| Disabled, read-only | "Dimmed" (VoiceOver) or "Disabled" (TalkBack); "Editing disabled" |

- The library says all of these by itself, with "Loading" for a field that loads and without "Please update". On Android the system
  reads the message of an error in its own words. An error without a hint says "Check this field", the library's own words.
- These words are in `BaseStrings` (`hasError`, `error`, `valid`, `filledOut`, `notFilledOut`, `loading`, `readOnly`, `clear`,
  `search`, `showPassword`, `hidePassword`). MUST translate them once for the app with `BaseTheme(strings = BaseStrings(...))`.
- The message is announced when a field turns to error or success. The library does this with TalkBack and VoiceOver. VoiceOver
  hears "Has error:" before the message of an error, the library's own addition: Base announces the hint alone.
- After a failed submit, MUST move the focus to the first field with an error. No component does it for you, see
  [Forms](../patterns/forms.md).
- Text enhancers are read together with the value: "Zero dollars". Leave an enhancer out (`contentDescription = null`) when it
  repeats the label.
- An enhancer that does something MUST be a button with a name and a touch target of 48.
- The spoken name comes from `label`, else from `contentDescription`, else from the placeholder. A field without a visible label SHOULD
  have a `contentDescription`: "Message to the courier".
- The placeholder is read only while the field is empty. One more reason to keep rules in the hint.

- The fill and outline change on a spring without a bounce, as Telegram's fields: see [The feel of Telegram](../foundations/motion.md#the-feel-of-telegram). The library's own, the owner's decision of 2026-12-13.
