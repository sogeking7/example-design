# Corner radius

How round the corners of surfaces are. Code: `BaseRadius` in `io.baseui.theme`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/652959 (current), https://base.uber.com/6d2425e9f/p/4420d2 (future v2.0)

## Code

```kotlin
Box(
    Modifier
        .fillMaxWidth()
        .clip(BaseRadius.large)
        .background(BaseTheme.colors.backgroundSecondary)
        .padding(16.dp),
) { Text("Your receipt is on its way") }
```

## Values

Bigger surfaces that hold other components get bigger corners.

| Radius | Token | Use it for |
|---|---|---|
| 16 | `BaseRadius.xLarge` | Large containers: sheets, dialogs |
| 12, the default | `BaseRadius.large` | Medium components: cards, message cards, banners, snackbars |
| 8 | `BaseRadius.medium` | Components that usually sit inside others: buttons, fields, nested cards and banners |
| 4 | `BaseRadius.small` | Small components: tags, badges |
| 2 | not in the library | Exists in the token list of the site, without a use |
| round | `BaseRadius.pill` | Pills and circles: round buttons, avatars |
| 0 | `BaseRadius.none` | Surfaces that touch the edge of the screen |

## Rules

- MUST NOT change the radius of a Base component. Each one has the right value built in.
- MUST use a value of the table for your own surfaces. MUST NOT invent one in between.
- MUST use 8 instead of 12 for a component that sits inside another surface, such as a banner in a card. For a banner, pass `nested = true`.
- SHOULD pick the radius by the size of the surface. If a similar Base component exists, use its radius.

```kotlin
Card {
    CardBody {
        Banner(title = "Your card expires soon", status = Status.Warning, nested = true)
    }
}
```

## Coming in Base 2.0

Not available for all components yet, and not in the library. Use it only as a guide for new custom surfaces.

| Radius | Use it for |
|---|---|
| 6 | Tags only |
| 8 | The smallest nested surfaces, such as an image in a list item |
| 12 | Inputs and nested containers of medium size |
| 16 | List items, cards and tiles. The default |
| 24 | Hero cards only, not default cards |
| 32 | Sheet headers and large modal dialogs only |
| full | Pills. They do not follow the nesting rule |

- Inner radius = outer radius minus padding. Example: outer 32 with padding 16 gives inner 16.
- When the inner radius is not a step of the list, change the padding, not the radius. MUST NOT use the same radius outside and inside.
- A container that collapses also gets a smaller radius: 24 when expanded, 16 when collapsed.
- Items that sit close together get small corners. Large ones make the gaps look pinched.
- Items that read as separate elements all have the same radius. Items that read as one group have large corners at the outer edges of the group and small ones inside.
- Use the same radius at all four corners. Use different ones only when the shape points in a direction.

## Related

[Elevation](elevation.md), [Layout](layout.md), [Card](../components/card.md), [Banner](../components/banner.md), [Sheet](../components/sheet.md)
