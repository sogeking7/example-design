# Phone and card fields

Text fields for a phone number with its country and for the number of a payment card. Code: `PhoneNumberField`, `Countries` and
`PaymentCardField` in `io.baseui.components`.

Source: none. The public site names a country field and a payment card field as ready-made setups of the
[text field](text-field.md), but has no spec for them on phones. The sizes of the phone field come from Uber's Figma file (see [coverage](../coverage.md)), the rest
follows Base Web 18.2.0 (npm package `baseui`, folders `phone-input` and `payment-card`). This guide describes the library. Its one
design rule, and the values that none of these sources give, are marked as the library's own. The rules for label, placeholder,
hint and errors in [Text field](text-field.md) apply here too.

## Use something else

| Need | Use |
|---|---|
| A country without a phone number | [Select](select.md) with `searchable = true` |
| A code from an SMS, or a card PIN | [PinCode](pin-code.md) |
| Expiry date, security code, name on the card | [Text field](text-field.md) with a number keyboard, or text for the name |

## Code

```kotlin
var country by remember { mutableStateOf(Countries.find("KZ") ?: Countries.all.first()) }
var phone by remember { mutableStateOf("") }

PhoneNumberField(
    number = phone,               // digits only, without the dial code
    onNumberChange = { phone = it },
    country = country,
    onCountryChange = { country = it },
    modifier = Modifier.padding(horizontal = 16.dp),
    label = "Phone number",
    placeholder = "701 234 5678",
    hint = "Your courier calls this number",
)
val fullNumber = country.dialCode + phone // "+77012345678"
```

```kotlin
var card by remember { mutableStateOf("") }
var cardError by remember { mutableStateOf<String?>(null) }

PaymentCardField(
    value = card,                 // digits only, without spaces
    onValueChange = { card = it; cardError = null },
    label = "Card number",
    placeholder = "0000 0000 0000 0000",
    hint = cardError,
    status = if (cardError != null) FieldStatus.Error else FieldStatus.None,
    leading = { Icon(MaterialSymbols.Rounded.Credit_card, contentDescription = null) },
)
```

`countries` limits the list: `Countries.all.filter { it.id in served }`. The names are in English, many with the local name behind; for
other languages pass your own `Country(id, name, dialCode)` list.

Some codes belong to several countries: +1 to the United States and Canada, +7 to Kazakhstan and Russia. SHOULD show flags in the
button and the list when you serve such countries (the library's own rule). The library has no pictures of flags. The emoji of the
phone will do, or your own pictures as big as an icon of the field (20 in `Medium`, 24 in `Large`):

```kotlin
@Composable
fun Flag(country: Country) {
    // Two letters of the code, as regional indicators, make a flag. Silent: the name is read anyway.
    val flag = country.id.map { "\uD83C" + (0xDDE6 + (it - 'A')).toChar() }.joinToString("")
    Text(flag, Modifier.clearAndSetSemantics {}, style = BaseTheme.typography.paragraphMedium)
}
```

`countryLeading = { Flag(it) }` of `PhoneNumberField` draws it in the button and in each row of the list.

## Specs

| Part | Value |
|---|---|
| Heights, padding, text, colors, states | as in a [text field](text-field.md) |
| Country button | as wide as its content. Shows the artwork of `countryLeading`, the dial code and an arrow in `contentTertiary`, 16 apart; the arrow is `contentPrimary` while the list is open (the library's own). 8 before the number |
| Direction | dial code, phone and card number read from left to right in every language, also in Arabic and Hebrew screens. Automatic, the library's own: Base has no rule for numbers in right-to-left languages |
| Country list | 8 below the field (the library's own), corners 12 and shadow as in a [Menu](menu.md). 400 wide and 400 high as in Base Web; it scrolls. Narrower on a narrow screen, lower where the screen has less room above and below the field. Search field on top. Without results a message takes the place of the list |
| Row in the list | name at the start, dial code at the end in `contentTertiary`, picked row filled gray as in the list of a [Select](select.md) (the library's own: Base shows no picked country). Rows are 56 high, see [Menu](menu.md) |

## Behavior

Phone number:

- Opens the phone keyboard, and the system can fill in the number. Everything that is not a digit is dropped.
- A pasted number with a plus loses the dial code of the picked country (the library's own): "+7 701 234 5678" becomes
  "7012345678". The country does not change by itself. A number with the dial code of another country, or with the code but no
  plus, keeps these digits.
- The list of countries can be searched by name or dial code. A tap on a country picks it and closes the list. Opening it closes the
  keyboard.
- The number has a clear button while people type.
- There is no check of the length and no grouping of the digits. Check the number yourself and show the result with `status` and `hint`.
- Error and success color both boxes. Incomplete and complete show only on the number. Both are the library's own.

Card number:

- Opens the number keyboard and has a clear button. The system can fill in a saved card.
- Finds the brand from the first digits, as Base Web does with the npm package credit-card-type, and groups the digits for it. Most
  brands get a space after digits 4, 8 and 12: a Visa of 16 digits shows as 4-4-4-4, one of 19 as 4-4-4-7. American Express and
  Diners Club get 4-6 and the rest, UATP (1001 to 1999) 4-5 and the rest. No spaces while no brand or more than one fits.
- Takes as many digits as the longest number of the brand, such as 15 for American Express and 16 for Mastercard, otherwise 19.
- There is no check of the number. Ask the payment provider, and show the result with `status` and `hint`.
- Not in the library, but in Base Web: the logo of the card brand, found from the first digits. Use `leading` for it.

## Accessibility

- The country button is read as "Country", the name and the dial code.
- The number field is read with the label and the hint, or as "Phone number" when there is no label. MUST have a `label`.
- These words come from `BaseStrings` (`country`, `search`, `phoneNumber`): translate them once with `BaseTheme(strings = ...)`, or
  pass `countryLabel` and `searchPlaceholder`.
- To move the focus to a number with an error, put a `focusRequester` in `modifier`. It reaches the number, not the country button.
