# Icon

Draws a Material Symbol or another picture of one color. Code: `Icon` in `io.baseui.components`.

Source: the icon pages of the site are not public. See [Icons](../foundations/icons.md) for sizes, names and rules.

## Use it for

- An icon inside a button, list item, tag, field or text row.
- An icon that shows a status.

## Use something else

| Need | Use |
|---|---|
| An icon that people can tap | [IconButton](button.md), or `HeaderIcon` in a [navigation header](navigation-header.md) |
| A status picture of 40 or 64 | [StatusBadge](status-badge.md) |
| A photo or initials of a person | [Avatar](avatar.md) |
| An illustration | `Image` of Compose |

## Code

```kotlin
// Takes the color around it and a size of 24.
Icon(MaterialSymbols.Rounded.Schedule, contentDescription = null)

// Own size and color, and a name because no text says the same.
Icon(
    imageVector = MaterialSymbols.RoundedFilled.Verified,
    contentDescription = "Verified driver",
    size = 16.dp,
    tint = BaseTheme.colors.contentAccent,
)
```

A picture from your own resources, with its own colors:

```kotlin
// top level
@Composable
fun CardBrand(logo: Painter) {
    Icon(logo, contentDescription = "Visa", size = 32.dp, tint = Color.Unspecified)
}
```

All Material Symbols come with the library, so no other dependency is needed. Import the object and each icon:

```kotlin no-check
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Schedule
import com.composables.icons.materialsymbols.roundedfilled.Verified
```

## Parameters

| Parameter | Default | Meaning |
|---|---|---|
| `imageVector` or `painter` | | The picture |
| `contentDescription` | | What screen readers say. `null` when the icon is decorative |
| `size` | 24, or the size the surrounding component sets. The 24 is the library's own: Base gives a scale of sizes, no default | Width and height |
| `tint` | `LocalContentColor` | Color. `Color.Unspecified` keeps the colors of the picture |

## Rules

- MUST NOT pass `size` or `tint` inside a Base component such as `Button` or `Tag`. The component sets both.
- MUST use a size of the icon scale: 12, 16, 20, 24, 28, 32, 48.
- MUST use a token of `BaseTheme.colors` for `tint`.

## Behavior

- Arrows and chevrons flip in right-to-left languages. For other icons with a direction use `Modifier.mirrorInRtl()`.
- The size does not follow the font size of the phone. See Large text in [Icons](../foundations/icons.md).
- In a disabled row or tile, an icon turns gray with the text. A picture that keeps its own colors does not: give it
  `Modifier.dimWhenDisabled()` from `io.baseui.foundation`, which shows it at 40%.

## Accessibility

- With a description, VoiceOver reads the description and "Image". TalkBack reads the description.
- With `null`, screen readers skip the icon.
