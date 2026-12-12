# Floating action button

One action that stays in reach above a map, photo or scrolling list. Base describes it for **v2.0, a future version**. The library has no `FloatingActionButton`. This guide gives the rules from v2.0 and the way to build the button with today's components from `io.baseui.components`.

Source: https://base.uber.com/6d2425e9f/p/425c0c

## Use it for

- An action that belongs to the content below and must stay reachable while people scroll or pan: center the map, write a message, open the cart.
- A back button above a map or photo.

## Use something else

| Need | Use |
|---|---|
| The action that finishes the screen | [Button](button.md) in a [ButtonDock](button-dock.md) |
| An action inside a page, form or decision | [Button](button.md) |
| Turning filters on, or picking one of a few options | [ButtonGroup](button-group.md) |
| Several actions with labels, one below the other | `Button`s in a [ButtonDock](button-dock.md) |
| A destructive action | [Button](button.md) with a danger kind. Never a floating one |

## Code

```kotlin
Box(Modifier.fillMaxSize()) {
    // The map or photo goes here, as the first child.

    // Top corners: use the floating header. It includes the safe area.
    FloatingHeader(navigation = { FloatingHeaderButton(MaterialSymbols.Rounded.Arrow_back, "Back", onClick = { }) })

    // Bottom end corner.
    IconButton(
        icon = MaterialSymbols.Rounded.My_location,
        contentDescription = "Center the map",
        onClick = { },
        modifier = Modifier.align(Alignment.BottomEnd).safeDrawingPadding().padding(16.dp),
        kind = ButtonKind.Tertiary,
        backgroundSafe = true,
    )
}
```

With a label:

```kotlin
Box(Modifier.fillMaxSize()) {
    Button(
        text = "Write",
        onClick = { },
        modifier = Modifier.align(Alignment.BottomEnd).safeDrawingPadding().padding(16.dp),
        kind = ButtonKind.Primary,
        shape = ButtonShape.Rounded,
        leading = { Icon(MaterialSymbols.Rounded.Edit, contentDescription = null) },
        backgroundSafe = true,
    )
}
```

## Anatomy

| Layout | Parts | Library |
|---|---|---|
| Icon only (default) | one icon in a circle | `FloatingHeaderButton` at the top, `IconButton(backgroundSafe = true)` elsewhere |
| Label | a label, with an optional icon before and after it, in a pill | `FloatingHeaderTextAction` at the top (text only), `Button(shape = ButtonShape.Rounded, backgroundSafe = true)` elsewhere |

A chevron after the label hints at a menu. Nothing else fits in it: no badge, no count, no status, no second control.

Choose the icon for a familiar action that needs no words, such as centering a map. Choose the label when the icon alone is not clear.

## Variants

| Color in v2.0 | Use for | Closest today |
|---|---|---|
| Neutral (default) | Most cases | `ButtonKind.Tertiary` with `backgroundSafe`: a white plate |
| Primary | A strong action, in black | `ButtonKind.Primary` |
| Accent | Drawing more attention to the action. Never for a destructive one | Not in the library |

| Size in v2.0 | Height, measured from the picture | Use for | Closest today |
|---|---|---|---|
| xLarge | 60 | Layouts with much room, not for emphasis alone | `ButtonSize.Large` (56) |
| Large | 54 | A larger touch target helps | `ButtonSize.Large` (56) |
| Medium | 48 | Most cases. Start here | `ButtonSize.Medium` (48), `FloatingHeaderButton` (48) |
| Small | 42 | Compact layouts | `ButtonSize.Small` (36) |
| xSmall | 36 | Very tight layouts | `ButtonSize.Small` (36) |

Use the sizes of today's library. Do not scale a button to reach the v2.0 numbers.

## Rules

- MUST use at most one floating action on a screen, and only when the action is needed while people scroll. The page does not say if a floating back button counts. This guide treats it as part of the [NavigationHeader](navigation-header.md).
- MUST check first that a normal button in the flow cannot do the same.
- SHOULD sit in the top start, top end or bottom end corner, easy to see and to reach.
- MUST stay inside the safe area and away from the screen edge, 16 in the pictures. MUST NOT be cut off by the edge.
- MUST NOT cover a header, the bottom navigation, a system gesture area or another control.
- MUST have a background. A bare icon above a map or photo cannot be read.
- MUST NOT fill the width of the screen. The button hugs its content.
- MUST NOT use danger or custom colors.
- MUST NOT be draggable, unless there is a strong reason for it.
- MUST NOT hide important content while the page scrolls. In a list, add `contentPadding` at the bottom, so that the last row can move above the button.
- MUST NOT be placed inside another tappable element, or hold one.

## Content

- Label: a verb, with a noun when needed, 1 to 3 words. See [Button](button.md).

## Specs

| Part | Value today |
|---|---|
| `FloatingHeaderButton` | circle of 48, icon 20 in `contentPrimary`, fill `backgroundPrimary`, as in [Navigation header](navigation-header.md) |
| `FloatingHeaderTextAction` | pill, 48 high, 16 at the sides, `labelMedium` in `contentPrimary`, fill `backgroundPrimary` |
| `IconButton`, `Medium` | circle of 48, icon 20. Grows with large text, on the library's own curve, see [Button](button.md) |
| Shadow | 0 4 16, black 12%. Light theme only |
| `FloatingHeader` margins | 8 at the sides, none above and below, buttons 8 apart |

In v2.0 the button gets a translucent material surface with a thin border and a low shadow. For a neutral button above a busy picture, an opaque plate in `backgroundPrimary` can be turned on beneath it. The buttons of today are always opaque, so there is nothing to turn on.

## States

The page shows enabled, hovered and pressed: the hovered and pressed tints lie over the fill and under the label and icons. Today the states look the same as in [Button](button.md). `FloatingHeaderButton` and `FloatingHeaderTextAction` have no disabled or loading state. Web only: a light layer on hover.

## Behavior

- The button keeps its place while the content moves below it. Moving it by hand is not supported. If you build it yourself, it must stay accessible.
- In v2.0 a long label wraps to 2 lines and the button grows in height. As an option it ends in "..." after the second line. Today `Button` shows one line, and two only when the text is larger than 130%, the library's own threshold. Keep the label short enough for one line.
- In right-to-left layouts the corners swap. `Alignment.BottomEnd` and `FloatingHeader` do this by themselves.

## Accessibility

- An icon-only button MUST have a `contentDescription` that names the action: "Center the map", not "Target icon".
- Touch target: 48 x 48 at least. The library widens it for smaller buttons, so keep that space free around them.
- Screen readers and the keyboard MUST reach the button, at a moment that makes sense. Test it, above all next to a bottom navigation. In Compose, `Modifier.semantics { traversalIndex = -1f }` moves it before the content, inside a parent with `isTraversalGroup = true`.
- A shortened label MUST still be read in full.
- Check the contrast with every kind of content that can pass below.
