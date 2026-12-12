# Forms

How to build a screen where people enter data: which fields, in which order, when to check them and how to show errors.

Sources: https://base.uber.com/6d2425e9f/p/764ae2 (input and forms), with the form parts of
https://base.uber.com/6d2425e9f/p/51073e-text-field

## Pick the field

Picking is faster than typing. Use a text field only when people cannot pick.

| Data | Use |
|---|---|
| One of a few options | [Radio](../components/radio.md), [SegmentedControl](../components/segmented-control.md) |
| One of many options | [Select](../components/select.md) |
| Several options, or consent | [Checkbox](../components/checkbox.md), [MultiSelect](../components/select.md) |
| A small number | [Stepper](../components/stepper.md), or [StepperField](../components/stepper-field.md) when people may also type it |
| A number in a range, roughly | [Slider](../components/slider.md) |
| A time, a duration, a date | [Time picker](../components/time-picker.md), [Date picker](../components/calendar-and-date-picker.md) |
| A short text: name, email, address | [TextField](../components/text-field.md) |
| An answer to an open question | `TextArea`, see [Text field](../components/text-field.md) |
| Only digits | `TextField` with `KeyboardType.Number` |
| Phone number, card number | [Phone and card fields](../components/phone-and-card-fields.md) |
| Parts of one answer under one label: first and last name | [Field group](../components/field-group.md) |
| A code of 4 to 8 characters | [PinCode](../components/pin-code.md) |
| A photo or document | [File upload](../components/file-upload.md) |
| A setting that applies at once | [Switch](../components/switch.md), but not inside a form with a submit button |

## Code

```kotlin
// top level
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester

@Composable
fun ContactForm(sending: Boolean, onSend: (name: String, email: String, note: String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var tried by rememberSaveable { mutableStateOf(false) } // people tapped the button once

    val nameError = if (name.isBlank()) "Enter your name" else null
    val emailError = if ("@" !in email) "Enter an email with an @" else null
    val nameFocus = remember { FocusRequester() }
    val emailFocus = remember { FocusRequester() }
    val scroll = rememberScrollState()

    Column(Modifier.fillMaxSize().imePadding()) {
        Column(
            Modifier.weight(1f).verticalScroll(scroll).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            TextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.focusRequester(nameFocus),
                label = "Full name",
                placeholder = "First and last name",
                hint = nameError.takeIf { tried } ?: "As written on your license",
                status = if (tried && nameError != null) FieldStatus.Error else FieldStatus.None,
                enabled = !sending,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                contentType = ContentType.PersonFullName,
            )
            TextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.focusRequester(emailFocus),
                label = "Email",
                placeholder = "e.g. name@mail.com",
                hint = emailError.takeIf { tried },
                status = if (tried && emailError != null) FieldStatus.Error else FieldStatus.None,
                enabled = !sending,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                contentType = ContentType.EmailAddress,
            )
            TextArea(note, { note = it }, label = "Note (optional)", placeholder = "e.g. Call me after 6 PM", enabled = !sending)
        }
        ButtonDock(elevated = scroll.canScrollForward) {
            Button(
                text = "Send",
                // Never disabled: a tap shows what is missing.
                onClick = {
                    tried = true
                    when {
                        nameError != null -> nameFocus.requestFocus()
                        emailError != null -> emailFocus.requestFocus()
                        else -> onSend(name, email, note)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                size = ButtonSize.Large,
                loading = sending,
                kind = ButtonKind.Primary,
            )
        }
    }
}
```

## Rules

Structure:

- MUST give each group of fields a [SectionHeading](../components/section-heading.md).
- SHOULD give each field a label, as Base advises. Base's search and message fields go without one. A placeholder in every
  field is the library's own rule.
- MUST split a long form into several screens and show one part at a time. Show the progress with
  [Progress steps](../components/progress-steps.md) or a [Progress bar](../components/progress-bar.md).
- SHOULD put fields below each other over the full width. At most 2 short fields stand side by side, 16 apart.
- SHOULD let people save what they have entered and come back later.

Filling in:

- MUST open the right keyboard: numbers for numbers, email for email.
- SHOULD use autofill for names, addresses and contact data: pass `contentType` to each `TextField`. `PhoneNumberField`,
  `PaymentCardField`, `PasswordField` and `PinCode` set it by themselves.
- MUST NOT fill in a password automatically. `PasswordField` only lets the password manager of the phone offer one.
- MUST mark only the less common kind of field, "(optional)" or "(required)". Details: [Text field](../components/text-field.md).

Checking:

- MUST check required fields, character limits and the type of data, while people type and again when they send the form. `maxLength`
  counts but does not stop the text, unless `enforceLimit = true`.
- MUST show the error at the field, with `hint` and `status = FieldStatus.Error`, one message per field.
- SHOULD confirm correct input where it helps: `FieldStatus.Success`, or `Complete` in a long form.
- SHOULD add a message for the whole form when the problem is not in one field, such as a lost connection:
  [Banner](../components/banner.md), [Snackbar](../components/snackbar.md). See [Messages](../content/messages.md).
- MUST NOT mark empty fields before people have touched them.

Sending:

- MUST NOT disable the main button because something is missing. People do not know why it does not work. Keep it enabled and show
  the errors after the tap.
- MUST move the focus to the first field with an error after a failed try.
- MUST disable all fields while the form is being sent (`enabled = false`) and show `loading` on the button.
- MUST use `readOnly`, not `enabled = false`, for a single field that is locked but still sent. On a review screen show plain text or
  [list items](../components/list-item.md) in place of fields.

## Behavior

- The main button stays at the bottom and moves up with the keyboard (`imePadding` around the form).
- MUST put `imePadding()` before `verticalScroll()`. The other way round the page does not know that the keyboard covers a part of
  it, and the field that people type in stays behind the keyboard.
- `ImeAction.Next` takes people to the next field. `ImeAction.Done` closes the keyboard at the last one. The library's own advice:
  Base asks only for the right keyboard.
- A [Select](../components/select.md) or [DatePicker](../components/calendar-and-date-picker.md) between text fields closes the keyboard when it
  opens. It stays closed after the choice, until people tap the next text field (the library's own).

## Accessibility

- Every field SHOULD have a `label`, and MUST have a name for screen readers. The placeholder is no good name: it is an example,
  not a question.
- An error is announced when it appears. With the focus on the first wrong field, people also hear its label and its
  error. A `focusRequester` in the `modifier` of any text field, `PinCode` or `PhoneNumberField` takes people there.
- The order on the screen is the reading order. Keep label, field and hint together, and the button last.
