# Alternative text

Words for everything that is not text: pictures, icons, icon buttons, form controls, maps, sound, video, captchas.

Source: https://base.uber.com/6d2425e9f/p/13cca1, https://base.uber.com/6d2425e9f/p/29d15f

Screen readers read it aloud. It also helps people who cannot load a picture. Rules for names in general:
[Screen readers](screen-readers.md#names).

## Does it need a text?

| Informative: needs a text | Decorative: `null` |
|---|---|
| Names something that has no other label | Adds mood or visual interest |
| Adds to a text | Is part of a link or button that has text |
| Says something short and complete, such as a trend | Stands next to a text that says the same |
| Shows something needed to go on, such as a warning | |
| Carries a feeling that matters | |
| Shows a file type or a payment type | |

Ask: What is around it? Does it inform or decorate? Should it make people feel something? What would someone miss who cannot see it?

## Rules

- MUST NOT start with "Image of", "Picture of" or "Icon of".
- MUST be specific and short.
- MUST say what it is for, not what it looks like.
- MUST NOT repeat a label that is visible next to it. Use the label and hide the picture.
- MUST describe people without guessing their gender. Say what matters in the picture, also the skin tone where the diversity of
  people is the point. See [Inclusive language](../content/inclusive-language.md).
- MUST be translated.
- If the design has no text for a picture: MUST ask for it, do not guess.

| Element | Write | Not |
|---|---|---|
| Arrow that opens a list of cafes | See more cafes | Arrow right |
| Heart on a product | Save to wish list | Heart |
| Question mark next to a field | Help with the booking number | Question mark icon |
| Picture above the word "Pasta" | `null`, "Pasta" is read | Picture of pasta |
| Photo in a story | Two friends with light brown skin carry boxes into their new home | Happy women moving |
| Card logo without text | Mastercard | Logo |
| Graph of steps per day | 8,200 steps today, up from 6,900 yesterday | Chart |
| Map | Pickup spot on the north side of Pine Street, 3 min walk | Map |

## In code

| Element | Parameter |
|---|---|
| `Icon`, `Image` | `contentDescription`, `null` for decoration |
| `IconButton`, `HeaderIcon`, `FloatingHeaderButton` | `contentDescription`, required |
| `Avatar` | `contentDescription`. It is the `name` by default. Pass `null` when the name stands next to the avatar |
| `Slider` | `description`. For `RangeSlider` `startDescription` and `endDescription` |
| `Stepper`, `DurationPicker`, `StarRating`, `PageControl` | `label`. The last two have a default: "Star rating", "Page" |
| `DescriptiveRating` | `description`. By default it says the rating and the count |
| Badge on a tab or in the bottom navigation | `badgeDescription` of `Tab` or `BottomNavigationItem`, such as "2 new messages" |
| `PlaceholderGroup`, `ProgressBar`, `ProgressCircle` | "Loading" by default |
| Anything that you draw | `Modifier.semantics { contentDescription = "…"; role = Role.Image }` |

```kotlin
// The icon repeats the text: null. The icon button has no text: named by its purpose.
Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(MaterialSymbols.Rounded.Local_shipping, contentDescription = null)
    Text("Free delivery", Modifier.weight(1f).padding(horizontal = 8.dp))
    IconButton(
        icon = MaterialSymbols.Rounded.Info,
        contentDescription = "Delivery terms",
        onClick = { },
        kind = ButtonKind.Tertiary,
    )
}
```

```kotlin
// top level
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size

@Composable
fun StepsGraph(today: Int, yesterday: Int, modifier: Modifier = Modifier) {
    val color = BaseTheme.colors.contentAccent
    val text = "$today steps today, $yesterday yesterday"
    Canvas(modifier.height(120.dp).fillMaxWidth().semantics { contentDescription = text; role = Role.Image }) {
        val most = maxOf(today, yesterday, 1).toFloat()
        listOf(yesterday, today).forEachIndexed { i, steps ->
            val height = size.height * steps / most
            drawRect(color, Offset(i * size.width / 2, size.height - height), Size(size.width / 2 - 8.dp.toPx(), height))
        }
    }
}
```

### Pictures inside a row

Too many descriptions are also a problem: a picture in a tappable row must not add a second version of the row's text.

On iOS there is one more reason. A row that can be tapped is one stop. As soon as anything inside has a `contentDescription`,
VoiceOver reads only that and skips all text of the row.

- MUST pass `null` for an `Image` inside a row that can be tapped or that merges its content, and put the meaning into the text of
  the row: "Visa, expired", not a red picture that is called "Expired".
- `Icon`, `Avatar`, `DescriptiveRating` and the badges of the library are safe. On iOS they add their words to the text of the row.

```kotlin
// "Blue Bottle, 4.8 stars, closes soon". The photo is decoration.
val photo: Painter? = null

ListItem(
    text = "Blue Bottle",
    description = "4.8 stars, closes soon",
    leading = {
        if (photo != null) Image(photo, contentDescription = null, Modifier.size(48.dp).clip(BaseRadius.medium))
    },
    onClick = { },
)
```

## Who does what

| Role | Task |
|---|---|
| Design and content | Decide what informs and what decorates. Write the texts, also for graphs and illustrations. Put them next to the design |
| Development | Fill in every text. Ask when one is missing. Check with VoiceOver and TalkBack that each picture can be reached and makes sense |

Web only: decorative images need `alt=""`.
