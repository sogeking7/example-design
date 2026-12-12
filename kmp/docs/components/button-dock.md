# Button dock

A container that keeps the main buttons at the bottom of the screen while the content scrolls. Code: `ButtonDock` in `io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/46ed03

## Use it for

- The main action of a screen that people must reach at any moment, without scrolling to the end.
- Making sure that the button is visible on small phones too.

## Use something else

| Need | Use |
|---|---|
| A button inside the content | [Button](button.md), secondary |
| Filters and choices | [ButtonGroup](button-group.md) |
| A round action above a map or feed | [Floating action button](floating-action-button.md) |
| Going between the main areas of the app | [BottomNavigation](bottom-navigation.md) |

## Code

```kotlin
val scroll = rememberScrollState()

Column(Modifier.fillMaxSize()) {
    Column(Modifier.weight(1f).verticalScroll(scroll).padding(16.dp)) {
        Text("Order details")
    }
    // Stacked on phones, one row from 600 on. `it` carries the width: pass it on to every button.
    ButtonDock(
        secondary = { Button("Save draft", { }, it, ButtonKind.Secondary, ButtonSize.Large) },
        primary = { Button("Create order", { }, it, size = ButtonSize.Large, kind = ButtonKind.Primary) },
        dismiss = { Button("Cancel", { }, it, ButtonKind.Tertiary, ButtonSize.Large) },
        elevated = scroll.canScrollForward,
    )
}
```

The dock puts the buttons in the right order by itself. `secondary` can hold two buttons, one after the other.

For other content, pass it as a block. Then the order is up to you, and the dock stays a column on every width:

```kotlin
var agreed by remember { mutableStateOf(false) }

ButtonDock(
    topAccessory = { Checkbox(agreed, { agreed = it }, Modifier.padding(16.dp), label = "I agree to the rental terms") },
) {
    SlidingButton("Slide to rent", onComplete = { }, actionLabel = "Rent")
}
```

Pass a dock to `Sheet(dock = { ... })` and `FullScreenModal(dock = { ... })` to pin it there.

## Anatomy

| Part | Required | Notes |
|---|---|---|
| Container | yes | Full width, at the bottom edge |
| Accessory | no (`topAccessory`) | Any content above the buttons: a checkbox, a [ListItem](list-item.md) with the price, a [ProgressBar](progress-bar.md). It starts at the very top of the dock, reaches from edge to edge and brings its own padding |
| Secondary buttons | no (`secondary`) | Up to 2 next to a primary and a dismiss button |
| Confirm button | no. The form with `primary` always has one | `Primary` |
| Dismiss button | no (`dismiss`) | `Tertiary` |

Every item can be left out, but use at least one button.

## Rules

- MUST stack buttons in this order, top to bottom: destructive that is not the main action, other secondary, primary, tertiary.
- MUST put the primary button last when there is no way out such as "Cancel". The lowest place is the easiest to reach with the thumb.
- MUST put "Cancel" or another way out at the very bottom. It is the safest button to hit by mistake.
- MUST put a destructive button that is not the main action at the top, farthest from the thumb.
- MUST NOT use more than 4 buttons. Most screens need 1 or 2. If you need 5, change the flow.
- MUST use `ButtonShape.Rectangular` and the same size for every button, normally `ButtonSize.Large`. [SlidingButton](sliding-button.md) and [TimedButton](timed-button.md) fit too.
- MUST stack buttons on phones, full width. MUST NOT put two side by side there: the labels do not fit in other languages.
- SHOULD turn on `elevated` only while content is hidden behind the dock.

## Content

See the button labels in [Button](button.md). Plan for labels that grow in translation.

## Specs

| Part | Value |
|---|---|
| Margin left, right, top, bottom | 16 |
| Bottom on phones with a home indicator | the buttons end where the safe area starts, 34 from the bottom of the screen. The 16 is not added on top of it. Above the navigation bar of Android it does the same, the library's own: Base shows the iPhone only |
| Top margin | 16 (24 in the wide layout), or 0 with `topMargin = false` |
| Accessory | no margin around it and no space to the first button: a row of 56 makes the dock 128 high with one button |
| Space between buttons | 8 |
| Button height | 56 (`Large`) |
| Container color | `backgroundPrimary` |
| Shadow when content overflows | "shallow above": 0 -4 16, black 12%. Light theme only |

Wide layout, from 600 on: 24 padding on all sides, 16 between buttons. Secondary buttons sit at the start, the dismiss button and then the primary button at the end. Buttons hug their labels. The dock picks the layout by its own width, not by the width of the screen as Base does (the library's own rule).

## States

| State | Look |
|---|---|
| Content continues behind the dock | shadow on top, as a hint that there is more |
| Scrolled to the end, or nothing to scroll | no shadow |

## Behavior

- The dock stays at the bottom of the viewport while the page scrolls. Place it below the content that scrolls, as in the sample.
- It keeps the space of the home indicator or navigation bar free (`windowInsets`). Space that a parent already keeps free, for example for the keyboard, is not added again.
- Turn off the top margin when the content above already has enough space, for example in a dialog.

## Accessibility

- Screen readers read the buttons from top to bottom. Keep the order in the code the same as on screen.
- Each button reads as its label, then "Button". TalkBack adds "Double-tap to activate". Add a hint only when the label does not make the result clear.
