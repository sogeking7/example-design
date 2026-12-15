# PIN code

Collects a short code, one character per box. The boxes are called slots. Code: `PinCode` in `io.baseui.components`. Base status:
current, v1.0. Also called PIN, passcode.

Source: https://base.uber.com/6d2425e9f/p/75bf86-pin-code

## Use it for

- A one-time code from an SMS or mail, at sign-up and sign-in.
- A trip or delivery PIN, so that a rider and a driver, or a courier and a customer, know that they met the right person.
- A code that links an account, a device or a service.
- A code that opens a door or a locker without a key, or the PIN of a card or bank account (masked).

## Use something else

| Need | Use |
|---|---|
| A code of fewer than 4 or more than 8 characters, or of unknown length | [TextField](text-field.md) |
| A password | `PasswordField`, see [Text field](text-field.md) |
| A card number | `PaymentCardField`, see [Phone and card fields](phone-and-card-fields.md) |

## Code

```kotlin
var code by remember { mutableStateOf("") }
var checking by remember { mutableStateOf(false) }
var wrong by remember { mutableStateOf(false) }

PinCode(
    value = code,
    onValueChange = { code = it; wrong = false },
    modifier = Modifier.padding(horizontal = 16.dp),
    length = 6,
    onComplete = { checking = true /* send the code, then set checking and wrong */ },
    label = "Enter the code we sent you",
    hint = if (wrong) "This code does not match. Check the message and try again" else "Sent to the number that ends in 42",
    status = if (wrong) FieldStatus.Error else FieldStatus.None,
    loading = checking,
)
```

```kotlin
var pin by remember { mutableStateOf("") }
var voucher by remember { mutableStateOf("") }

// Private code: dots instead of digits.
PinCode(pin, { pin = it }, label = "Card PIN", masked = true)

// Letters and digits.
PinCode(
    value = voucher,
    onValueChange = { voucher = it.uppercase() },
    label = "Locker code",
    placeholder = "A1B2",
    keyboardType = KeyboardType.Ascii,
    accept = { it.isLetterOrDigit() },
)
```

`interactionSource` gives the pressed and focused look, as in a [text field](text-field.md). A source that holds an interaction
MUST give it to each new listener, as `rememberHeld` of the catalog does:

```kotlin
import androidx.compose.foundation.interaction.MutableInteractionSource

val source = remember { MutableInteractionSource() }
var code by remember { mutableStateOf("") }

PinCode(code, { code = it }, label = "Enter the code", interactionSource = source)
```

## Anatomy

Label (optional), a row of 4 to 8 slots, hint (optional). The label and the hint work as in a [text field](text-field.md).

## Variants

| Variant | Use |
|---|---|
| Unmasked (default) | Codes that are not private, above all when someone reads them out loud and people type them |
| Masked, `masked = true` | Private codes: bank account, card PIN. Every character is a dot |

- The Figma file names these Secure: On and Off. Its third value, Default, appears on one variant only, Medium in Active - Typing,
  and draws the same slots as Off: the next slot with a cursor, the others with the placeholder 9. It is no third way to show a
  code, so the library has none.

## Rules

- MUST have from 4 to 8 slots, as many as the code has characters.
- MUST treat the code as one text. Error and success show on all slots at once, and only after the last slot is filled. MUST NOT mark
  one slot.
- SHOULD mask codes that are sensitive and private: Base generally recommends it. MAY leave a code unmasked where it is not
  sensitive, above all when someone dictates it.
- MUST keep the placeholder when unmasked. Without one of your own it shows 9 in each slot.
- SHOULD offer a way out below the field, as all of Base's examples do: send the code again, or sign in another way (the
  library's own rule).
- A placeholder that is longer than the code shows its first characters. A shorter one repeats: "1234" in 6 slots shows "123412".

## Specs

| | Small | Medium (default) | Large |
|---|---|---|---|
| Slot | 36 x 36 | 48 x 48 | 56 x 56 |

| Part | Value |
|---|---|
| Space between slots | 4 |
| Corner radius of a slot | 12 |
| Outline in states | 3, around each slot |
| Dot of a masked character | 12 in `Large`, as Base's pictures draw it; 8 and 10 in the smaller sizes are the library's own. Filled, `contentPrimary` |
| Empty masked slot | ring of the same size, `contentTertiary` |
| Character, placeholder | medium and regular weight of the size: `labelMedium`, `paragraphMedium`. The library's own: Base gives no type for the slots |
| Cursor | 2 x 24, in the slot that comes next, 12 from its start edge. It fades out and in, 500 ms each after a pause of 500: the library's own, Base gives no timing |
| Space above and below the slots | 10 to the label and the hint |
| Width | as wide as its slots. They do not stretch |

The label and a state icon at its end keep to the same width. In right-to-left screens the field sits at the right, and the code still
reads from left to right (the library's own).

## States

The same as a [text field](text-field.md), drawn on every slot:

| State | Look |
|---|---|
| Enabled | slots `backgroundTertiary`, placeholder `contentTertiary` |
| Focus | only the next slot, or the last of a full code (the library's own): `backgroundTertiary`, outline 3 in `borderAccent`, no cursor. A keyboard, a switch or the voice moved the focus here, and people have not typed, pressed a key or touched the code since. The Figma file draws this ring on one slot; the rest is as in a [text field](text-field.md) |
| Active | only the next slot: `backgroundPrimary`, outline `borderSelected`, cursor. No slot is active once all are full, the library's own |
| Filled | characters `contentPrimary` |
| Pressed | black 8% on the slots |
| Error, success | all slots `backgroundPrimary` with `borderNegative` or `borderPositive`; hint and its icon in `contentNegative` or `contentPositive` |
| Incomplete, complete | circle with an x or with a check at the end of the label row: 18 in `Large`, as in the PIN picture; 14 and 16 in the smaller sizes are the library's own. The PIN picture shows a "!"; the text field page names `circle_x`, see [text field](text-field.md) |
| Loading | spinner at the end of the label row, as big as that icon |
| Disabled | slots `backgroundStateDisabled`, text `contentStateDisabled` |
| Read-only | slots `backgroundPrimary`, outline `borderOpaque` |

- Web only: hover puts black 4% on the slots.

## Behavior

- The whole row is one input. A tap anywhere opens the keyboard, and the cursor sits in the first empty slot. By default it is the
  number pad that Base's examples show; its type `KeyboardType.NumberPassword` and the Done key are the library's own.
- A typed character moves the cursor to the next slot. Delete removes the last one. A pasted code fills the slots; characters that
  `accept` refuses are skipped. Digits of other scripts become 0 to 9 (the library's own).
- The system offers the code of a new message above the keyboard, the library's own addition: Base mentions only pasting. A masked
  field is a password for the system and gets no such offer.
- When the slots do not fit the width, they get narrower. Their height stays.
- `onComplete` runs when the last slot is filled: start the check there. After a failed check set `status = FieldStatus.Error`, and
  clear it on the next change.

## Accessibility

- The field is one element, not one per slot. MUST have a `label`. Without one it is only called "PIN code".
- VoiceOver, unmasked: label, hint, then the code or the placeholder, "Text field, Double-tap to edit". While people type, it tells the
  position: "Slot 1 of 4".
- VoiceOver, masked: never reads the characters or a placeholder. While people type, it tells the number of characters and the
  position: "1 character, Slot 1 of 4".
- Added per state: "Has error:" and "Please update" around the hint, "Meets requirements", "Filled out", "Not filled out",
  "Is loading", "Dimmed", "Editing disabled".
- The library says all of this by itself, but "Loading" for "Is loading" and no "Please update". Translate the words once in `BaseStrings`:
  `pinCode`, `slotOf`, `characters` and those of the [text field](text-field.md).
- The message of an error or success is announced when it appears. The library does this on Android and iOS.
- TalkBack: the site has no spec yet. In the library it reads the name, the code and the position of the slot.

- Characters grow in and shrink out, and an error shakes the code and buzzes, as Telegram's passcode: see [The feel of Telegram](../foundations/motion.md#the-feel-of-telegram). The library's own, the owner's decision of 2026-12-13.
