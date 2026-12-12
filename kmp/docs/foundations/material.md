# Material

Half-transparent backgrounds for surfaces that float, so that part of the content behind stays visible. Base status: future, v2.0.

Source: https://base.uber.com/6d2425e9f/p/84bf33

Not in the library: the material tokens. The site does not publish their values. Until they exist, use an opaque surface with a shadow:

```kotlin
BaseElevatedTheme {
    Box(
        Modifier
            .baseShadow(BaseElevation.ShallowBelow, BaseRadius.pill)
            .clip(BaseRadius.pill)
            .background(BaseTheme.colors.backgroundPrimary)
            .clickable { }
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) { Text("Search this area", style = BaseTheme.typography.labelMedium) }
}
```

| Base 2.0 token | Use today |
|---|---|
| `background-material-*` | `backgroundPrimary` in `BaseElevatedTheme`, with `baseShadow` |
| `border-material-*` | no border, the shadow marks the edge |
| `background-scrim` | `backgroundOverlay`, built into `Dialog`, `Sheet` and `Drawer` |
| `{color}-background-material-bold` and `{color}-content-material-onbold` | `backgroundPrimary` and `contentPrimary` of a hue in `BaseTheme.colors.tags` |

## Use it for

- Floating buttons, floating navigation, sheets and dialogs.

## Use something else

| Need | Use |
|---|---|
| Background of a page, section or canvas | `backgroundPrimary` or `backgroundSecondary` |
| Dim the screen behind a modal | the scrim, with a surface on top |

## The three materials

They differ only in how much shows through. Choose by what lies behind and by how much text the surface holds.

| Material | Transparency | Use it for | Not for |
|---|---|---|---|
| Primary | highest | Components over photos, maps and other rich media | |
| Secondary | medium | Interactive parts that often float: search, the payment bar on a dock | Large containers such as sheets and modals |
| Tertiary | lowest | Sheets, side sheets, modals with long content | Small interactive elements: they lose the floating look |

Herocons are small surfaces with a gradient: tags, badges, star ratings. They give a status, brand or category its own color.

## Rules

- MUST use material only for surfaces that float above other content.
- MUST NOT use it for page layouts, sections or canvases.
- MUST NOT add blur. Not every platform has it.
- MUST NOT add extra opacity to a material token.
- MUST give a material surface a border when its edge has to stay visible over changing content. In the light theme the border is solid white.
- MUST use the colored materials only for small accents, with the matching content token for text and icons.
- MUST use the scrim only behind a blocking sheet or dialog. MUST NOT show it on its own.

## Related

[Elevation](elevation.md), [Color](color.md), [Maps](maps.md)
