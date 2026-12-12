# Status badge

A dark round mark with a colored ring and a white symbol: info, success, warning or failure. Code: `StatusBadge`, `Status` in
`io.baseui.components`.

Base has no page for it. It appears as the large artwork of the banner:
https://base.uber.com/6d2425e9f/p/199f68 and is told apart from badges here: https://base.uber.com/6d2425e9f/p/554ab6

## Use it for

- The artwork at the start of a message that needs more weight than an icon. [Banner](banner.md) draws it for you.
- The artwork at the start of a list row that reports a result, such as a payment.

## Use something else

| Need | Use |
|---|---|
| A count or dot on an icon, tab or avatar | [NotificationBadge or HintBadge](badge.md) |
| A word that marks a status in a list or card | [Tag](tag.md) |
| A small status mark in a row | an [Icon](icon.md) of 24 |

## Code

```kotlin
ListItem(
    text = "Payment received",
    description = "Today at 14:20",
    leading = { StatusBadge(Status.Positive, size = 40.dp) },
)

// On a solid colored surface the ring is white.
StatusBadge(Status.Negative, size = 40.dp, ringColor = BaseTheme.colors.backgroundAlwaysLight)
```

## Variants

| `Status` | Symbol | Shape | Say it when |
|---|---|---|---|
| `Information` | i | circle | there is extra information, nothing is wrong |
| `Positive` | check mark | circle | a task is finished |
| `Warning` | exclamation mark | triangle | something unwanted may happen |
| `Negative` | exclamation mark | circle | something failed, and people may be stuck |

## Rules

- MUST match the meaning of the text next to it.
- MUST stand next to text. Color and symbol alone are not enough.
- MUST be 40 in a banner. The plain icon in the same place is 24.
- MUST NOT be replaced by an illustration or photo in a banner.

## Specs

| Part | Token |
|---|---|
| Ring on light surfaces | `backgroundAccent`, `backgroundPositive`, `backgroundWarning`, `backgroundNegative` by status |
| Ring on solid colored surfaces | `backgroundAlwaysLight` |
| Fill | `backgroundAlwaysDark` |
| Symbol | `contentOnColor` |

- At 40 the ring is about 3 thick. The symbol is about a third of the badge in height.
- Ring, fill and symbol follow the theme. The fill stays dark and the symbol light in both.
- `size` is 64 by default in the library. Use 40 next to one to three lines of text.

## Accessibility

- By default it has no spoken name, because the text beside it says the same. If the text does not, change the text: "Payment
  failed", not "Payment".
- Base lets apps voice the artwork or leave it silent (banner page). To voice it, pass `contentDescription`.
