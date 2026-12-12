# Divider

A thin line between two pieces of content. Code: `Divider`, `VerticalDivider` in `io.baseui.components`. Base status: current,
v1.0.

Source: https://base.uber.com/6d2425e9f/p/65ac57

## Use it for

- Between the rows of a list.
- Between groups of sections, when a page mixes several kinds of content.
- Vertically, between a side navigation and the content, or between two panels.

## Use something else

| Need | Use |
|---|---|
| A group that needs a name | [SectionHeading](section-heading.md), with or without a module divider above it |
| Rows of a list | `divider = true` on [ListItem](list-item.md): it places the line for you |
| Space only | padding, no line |

## Code

```kotlin
Column {
    ListItem("Language", divider = true, onClick = { })
    ListItem("Currency", onClick = { })
    Divider(size = DividerSize.Module)
    SectionHeading("Privacy")
    ListItem("Location access", onClick = { })
}

Row(Modifier.height(IntrinsicSize.Min)) {
    Text("Menu", Modifier.width(200.dp))
    VerticalDivider()
    Text("Content", Modifier.weight(1f))
}
```

`Divider()` fills the width, `VerticalDivider()` the height. Both take a `size`, and a `color` that SHOULD stay as it is. For a cell divider in your own row add the start padding yourself:
`Divider(Modifier.padding(start = 64.dp))`.

## Variants

| `DividerSize` | Thickness | Color | Where | Runs |
|---|---|---|---|---|
| `Cell`, default | 1 | `borderOpaque` | between rows and simple sections | from the start of the text to the end edge of the screen |
| `Module` | 4 | `borderOpaque` | between large groups of related sections, in feeds with mixed content | from edge to edge |

A cell divider also runs from edge to edge where it closes a fixed part of the screen: under the title of a sheet, above the
bottom navigation.

Older Base pages also name a "section" divider of 2. It is gone: use `Cell`.

## Rules

- MUST stand between items only. No line after the last row, the last section, or at the end of the page.
- MUST start a cell divider where the text starts, and end it at the edge of the screen.
- MUST NOT align a cell divider with the margins on both sides.
- MUST run a module divider from edge to edge.
- MUST use `borderOpaque` in both themes: F3F3F3 in light, 292929 in dark.
- MUST NOT use a divider as the only sign of structure. Headings and spacing carry it.

## Accessibility

- Decorative: VoiceOver and TalkBack skip it. Structure comes from [section headings](section-heading.md).
- `borderOpaque` is too light for a line that carries meaning. Use a heading there.
- Web only: a line with meaning needs the separator role and the color `borderAccessible`.
