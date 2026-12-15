# Elevation

Shadows that show that a surface lies above the rest of the screen. Code: `Modifier.baseShadow`, `BaseElevation` and `BaseElevatedTheme` in `io.baseui.theme`. Base status: current, v1.0. The dark elevated theme is from Base 2.0: see [Dark theme](#dark-theme).

Source: https://base.uber.com/6d2425e9f/p/595594 (current), https://base.uber.com/6d2425e9f/p/5483ad (future v2.0)

## Use it for

- Elements on top of a map, or a sheet over a map.
- A dialog over a screen, a snackbar over content.
- A button dock while content scrolls behind it.
- An element that people drag or lift.

## Use something else

| Need | Use |
|---|---|
| Separate a card or banner from the content around it | a border or a background color |
| Divide rows or sections | `Divider` or space |
| Show that something is selected | border, weight and a filled icon |

## Code

```kotlin
// Floats over a map. The elevated theme keeps it visible in the dark theme.
BaseElevatedTheme {
    Row(
        modifier = Modifier
            .baseShadow(BaseElevation.ShallowBelow, BaseRadius.radius16)
            .clip(BaseRadius.radius16)
            .background(BaseTheme.colors.backgroundPrimary)
            .clickable { }
            .padding(16.dp),
    ) { Text("3 cars nearby", style = BaseTheme.typography.labelMedium) }
}
```

Put `baseShadow` before `clip` and `background`, with the same shape. Base components have the right shadow built in.

Never use Compose's `Modifier.dropShadow` or `Modifier.innerShadow` instead. On iOS they blur the shadow again on the CPU
each time the element is drawn, and the whole screen lags. `baseShadow` blurs it once, also while the element changes
size. See [Performance on iOS](../ios-performance.md).

## Shadows

| `BaseElevation` | Offset | Blur | Color | Use it for |
|---|---|---|---|---|
| `ShallowAbove` | 4 up | 16 | black 12% | Sheet header, full-screen modal, button dock over content |
| `ShallowBelow` | 4 down | 16 | black 12% | Dialog, menu, popover, calendar, elements on a map |
| `DeepAbove` | 16 up | 48 | black 22% | The site names no use. It is the upward twin of `DeepBelow` |
| `DeepBelow` | 16 down | 48 | black 22% | Components that need to stand out more: tooltip, snackbar, toast |

Shadows exist only in the light theme. In the dark theme `baseShadow` draws nothing.

## Dark theme

This part comes from the Base 2.0 Elevation page. Base 1.0 has no rule for surfaces in the dark theme, so the library
takes this one from 2.0. Base gives no values for it: moving each surface one step up the gray ramp, as in the table, is
the library's choice.

A shadow is hard to see on a dark surface. Lighten the surface instead, with `BaseElevatedTheme`:

| Token | Dark | Dark elevated |
|---|---|---|
| `backgroundPrimary` | #161616 | #292929 |
| `backgroundSecondary` | #292929 | #383838 |
| `backgroundTertiary` | #383838 | #484848 |
| `backgroundStateDisabled`, `borderOpaque`, `borderStateDisabled` | #292929 | #383838 |

- Menus, popovers, dialogs, sheets and drawers apply it themselves.
- The light theme does not change.

## Rules

- MUST use a shadow only for a surface that lies above the main surface.
- MUST NOT use a shadow to mark the edge of a surface. People with low vision, dark themes and weak screens lose it. An edge that people need to see must have a border or color with a contrast of 3:1.
- MUST NOT put a shadow on a static element as decoration. What floats should also react to touch.
- MUST use `BaseElevatedTheme` only for surfaces that float over the content for a while. Parts of the page stay in the normal theme.
- MUST pair `BaseElevatedTheme` with a shadow. Without it the surface has no depth in the light theme.
- MUST dim the screen behind a surface that blocks it. `Dialog`, `Sheet` and `Drawer` do this with `backgroundOverlay`.
- MUST NOT add an extra border to a surface that has a shadow.
- SHOULD raise few elements. When everything floats, nothing stands out.
- SHOULD show one overlay at a time, not one on top of another.

## Coming in Base 2.0

Five shadow tokens, each made of a key shadow and an ambient shadow. Their values are not public, and they are not in the library. The layers help to decide which shadow a surface needs today. The column "Closest today" is the library's own: Base gives the layers in 2.0 and the uses of each shadow in 1.0, but does not map one to the other.

| Surface | Layer | 2.0 token | Closest today |
|---|---|---|---|
| Map tiles | 0, map | none | none |
| Markers on the map | 0, map | set by the maps guide | `ShallowBelow` |
| Map controls | 0, map | `shadow/low` | `ShallowBelow` |
| Part of the page | 1, content | none, `shadow/lowest` only to lift one element from its neighbors | none |
| Stays visible above scrolling content: header, bottom bar, dock | 2, navigation | `shadow/low` | `ShallowAbove`, `ShallowBelow` |
| Floats, and the content below still works: menu, tooltip, snackbar | 3, non-blocking overlay | `shadow/mid` | `ShallowBelow`, `DeepBelow` |
| Blocks the content below: dialog, modal sheet | 4, blocking overlay | `shadow/high` and the scrim | `ShallowAbove`, `ShallowBelow` and `backgroundOverlay` |

Web only: `shadow/highest` for blocking overlays on desktop.

## Related

[Color](color.md), [Material](material.md), [Maps](maps.md), [Modality](../patterns/modality.md)
