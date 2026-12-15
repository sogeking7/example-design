# Base UI: read this before you build a screen

`io.baseui:base-ui` is a Kotlin Multiplatform (Compose) copy of Uber's Base design system for Android and iOS. These guides
hold what the public pages of base.uber.com say, in short form, plus what differs in this library. They are the source of truth: do not guess
from memory of Base Web (React) or Material.

Where Base gives nothing, a guide marks the library's pick as "the library's own". See [Coverage](coverage.md#figma-file).

## How to work

1. Find the component for each part of the screen in [Choosing a component](patterns/choosing-a-component.md).
2. Open the guide of every component that you use, and follow its Rules. Copy the parameter names from its Code section.
3. For a whole screen, also read the pattern: [Forms](patterns/forms.md), [Selection](patterns/selection.md),
   [States](patterns/states.md), [Modality](patterns/modality.md), [Feedback and status](patterns/feedback-and-status.md),
   [AI features](patterns/ai.md).
4. Write texts with [Writing principles](content/writing-principles.md) and [Messages](content/messages.md).
5. Check the finished screen with the list at the end of this page.

## Setup

```kotlin
// top level
import io.baseui.theme.BaseTheme
import io.baseui.components.*

@Composable
fun App() {
    BaseTheme {
        Box(Modifier.fillMaxSize().background(BaseTheme.colors.backgroundPrimary)) { Button("Book a ride", onClick = {}, kind = ButtonKind.Primary) }
    }
}
```

- One `BaseTheme` around the app. It follows the dark mode of the phone. On Android the outermost `BaseTheme` also sets
  the icons of the status bar and the navigation bar: light on a dark theme, dark on a light one, also when the app passes
  its own `darkTheme`. The library's own: Base says nothing about system bars. Do not set them yourself after
  `enableEdgeToEdge()`. `BaseTheme(strings = …)` translates every built-in word.
- `import io.baseui.components.*` and `io.baseui.theme.*`. MUST NOT mix in `androidx.compose.material` or `material3` parts:
  `Text`, `Icon`, `Button`, `Checkbox` and others have the same names there.
- The font is Inter, bundled with the library, the same on Android and iOS. MUST NOT lay text out by a measured width:
  apps pass their own fonts and people enlarge text. Use a style of `BaseTheme.typography`; for a style of your own, copy
  one of them, so that the family follows `baseTypography(...)` when an app passes its own fonts.
- Icons: `BaseIcons.Outlined.Search`, filled ones `BaseIcons.Filled.Star`. Each icon needs its own import,
  for example `io.baseui.icons.outlined.Search`. Names start with a capital and keep the underscores. See
  [Icons](foundations/icons.md).

## Rules that are broken most often

- MUST take colors, text styles, spacing, corners and shadows from tokens: `BaseTheme.colors`, `BaseTheme.typography`, `BaseSizing`,
  `BaseRadius`, `BaseElevation`. Never write a color or a font size by hand.
- MUST have at most one primary button per screen. Others are secondary or tertiary. `Button` is secondary by default, as Base asks:
  pass `kind = ButtonKind.Primary` for the one main action.
- MUST keep 16 between content and the sides of a phone screen. `ListItem`, `SectionHeading`, `Accordion`, `Table` and `Slider`
  bring these 16 along; buttons, fields, cards, banners and tags do not.
- MUST make everything that can be tapped at least 48 x 48. The library's parts are. Do not shrink them with `size` or `height`.
- MUST give icons that stand alone a `contentDescription` that says what happens. Pass `null` when text next to it says the same.
- MUST NOT put a `contentDescription` on something inside a tappable row that also has text: VoiceOver then reads only the
  description. Put the meaning into the text of the row.
- MUST hold state outside: every control takes its value and a callback, and shows nothing new until the value changes.
- SHOULD show one overlay at a time: no sheet on a sheet, as Base 2.0's Elevation page asks. A dialog above a sheet is fine:
  Base 1.0's dialog page lets a sheet launch dialogs.
- MUST place `SnackbarHost` and `ToastHost` once, at the root of the app, last in a `Box` that fills it.
- MUST place surfaces with `modal = false` last in a `Box` that fills the screen, never in a scrolling column.
- MUST pick a value with `Select`, not with a `Menu` and `Item(selected = true)`. They mark the picked option differently: a
  select list fills it gray, a menu outlines it. When you change the library, a source decides only for the part it shows,
  see [Coverage](coverage.md#figma-file).
- MUST NOT show a pressed or focused look by emitting an interaction once: an interaction source keeps nothing for
  listeners that start later, such as a text field. Pass a source that gives each new listener the interaction, as
  `rememberHeld` in the catalog does. When you add a variant to the library, show it on its catalog page under its Figma
  name, see [Coverage](coverage.md#variants-in-the-catalog).
- MUST give a component that Base draws pressed, focused or active an
  `interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }`, and pass that same source to
  everything that reads it: the indication, the focused state and the focus ring. A keyboard's focus ring shows only in
  keyboard mode, so the catalog holds a "Focus" variant inside `KeyboardInUse`. Text inputs draw Base's "Focus" (gray,
  accent ring) only for a real keyboard focus, and "Active" (white, black outline, cursor) once people type or touch.
- MUST NOT hold open, on a catalog page, a part that closes on back (a menu, a sheet, a popover) without `WithoutBack`
  from `InputDemos.kt`: an open part takes the back gesture, so the page would not close. The iOS test
  `testBackSwipeAndRotation` caught this on the Calendar page. UI tests MUST read a page's elements from one
  `app.snapshot()`: a loading shimmer changes the tree while it is read element by element.
- MUST give every item of a lazy list a key that no other item uses, groups and rows alike. The catalog's home list
  prefixes them (`group:`, `page:`), because the page "Design test" shares its group's name. A key used twice crashed
  the app at launch; `HomeKeysTest` guards it.
- MUST use sentence case: "Add payment method", not "Add Payment Method". No full stop in buttons, titles and labels.
- MUST NOT draw a press effect by hand, such as a circle that grows from the finger. `BaseIndication`, `baseClickable` and
  plain `Modifier.clickable` inside `BaseTheme` show the phone's own: the ripple of the system on Android, the highlight of
  UIKit on iOS. A new look goes into `pressFeedbackNode` of `androidMain` and `skikoMain`, never into common code.
  `material-ripple` is in `androidMain` only, as the bridge to Android's ripple; `PressFeedbackRuleTest` guards both.
- MUST keep the pressed layer of a control at least 4 away from the edge of the screen or surface, and the same distance
  for controls that share a bar: 8 for the icons and text actions of a `NavigationHeader` and for the close button of a `Drawer`. Since the layer shows
  on the whole control at once, one that touches the edge looks cut off. A 48 target may reach the edge only if its
  layer is smaller or inset.
- MUST open every window of the library with `animateTransition = false` (`FullScreenWindow` in `skikoMain`). Compose
  otherwise scales and fades the whole window on iOS, the overlay included, over the library's own motion.
  `PressFeedbackRuleTest` guards it.
- MUST save, with `rememberSaveable`, any state that follows the scroll position, as `NavigationHeaderState` does. Lists save
  their position, so a plain `remember` beside them comes back out of step after going back. `HeaderStateTest` guards it.
- MUST NOT add movement, shadows or colors that the guides do not name. The one exception is motion: navigation, surfaces
  and gestures move with the feel of Telegram, the owner's decision of 2026-12-13. Take their values from
  [The feel of Telegram](foundations/motion.md#the-feel-of-telegram), not from Base's motion page.
  Colors never come from Telegram: MUST use a token of Base, also in motion, presses and dims. `ColorRuleTest` guards it.
- When you change the library: a component MUST take its motion from `BaseMotionSpecs`, read a value that changes every
  frame in the layer or draw phase, and read callbacks of a handler that outlives a recomposition through
  `rememberUpdatedState`. See [Motion](foundations/motion.md#specs-of-the-library) and
  [Measuring motion and speed](performance.md). `MotionSpecRuleTest` and `ModalHostTest` guard them.
- For a stack of screens with the back swipe use `MotionNavHost`, see [Transitions](foundations/transitions.md). For a
  vibration use `rememberBaseHaptics()`, see [Haptics](foundations/haptics.md).
- MUST NOT use Compose's `Modifier.dropShadow` or `Modifier.innerShadow`: take shadows from `baseShadow`. The Compose ones
  blur again on every frame on iOS, and on both phones while the element changes size. See
  [Performance on iOS](ios-performance.md).
- MUST judge whether a screen is smooth with a Release build on a phone, never on the iOS simulator or in a Debug build.
- When you change the library: a value that changes in steps (a blinking cursor) MUST change on a timer, never through
  an infinite transition, which asks for every frame. Something that does move every frame MUST share one frame loop, as
  standalone placeholders share the clock of `BaseTheme`, and MUST NOT allocate colors, lists or brushes while it draws.
  `FrameLoopRuleTest` guards the first two. See [Measuring motion and speed](performance.md#battery-frames-asked-for-nothing).

## Both phones

| | iOS | Android |
|---|---|---|
| Header title | centered | at the start |
| Pressed layer | the highlight of UIKit: the whole element at once, fades after the lift | the ripple of the system |
| Back | swipe from the edge closes pages and surfaces | back gesture or button does the same |
| Full screen modal | shows the edge of the screen below, closes with a swipe down | covers the screen |
| Adjustable parts | VoiceOver swipe up and down | TalkBack volume keys |
| Keyboard | fields in a `Sheet`, `Dialog` and `FullScreenModal` stay above it; in your own scrolling page write `Modifier.imePadding().verticalScroll(…)`, in this order | the same; the activity needs `enableEdgeToEdge()` |

Handle back yourself only for your own pages. Every surface of the library already does, except those with `modal = false`: there back
leaves the page.

## Guides

| Topic | Guides |
|---|---|
| Performance | [Measuring motion and speed](performance.md), [Performance on iOS](ios-performance.md) |
| Foundations | [Layout](foundations/layout.md), [Typography](foundations/typography.md), [Color](foundations/color.md), [Corner radius](foundations/corner-radius.md), [Elevation](foundations/elevation.md), [Material](foundations/material.md), [Icons](foundations/icons.md), [Motion](foundations/motion.md), [Transitions](foundations/transitions.md), [Haptics](foundations/haptics.md), [Maps](foundations/maps.md) |
| Actions | [Button](components/button.md), [Button dock](components/button-dock.md), [Button group](components/button-group.md), [Link](components/link.md), [Sliding button](components/sliding-button.md), [Timed button](components/timed-button.md), [Tile](components/tile.md), [Floating action button](components/floating-action-button.md) |
| Input | [Text field](components/text-field.md), [PIN code](components/pin-code.md), [Phone and card fields](components/phone-and-card-fields.md), [Field group](components/field-group.md), [Select](components/select.md), [Calendar and date picker](components/calendar-and-date-picker.md), [Time picker](components/time-picker.md), [File upload](components/file-upload.md), [Checkbox](components/checkbox.md), [Radio](components/radio.md), [Switch](components/switch.md), [Segmented control](components/segmented-control.md), [Slider](components/slider.md), [Stepper](components/stepper.md), [Stepper field](components/stepper-field.md), [Star rating](components/star-rating.md) |
| Content | [Text](components/text.md), [Icon](components/icon.md), [List item](components/list-item.md), [Section heading](components/section-heading.md), [Accordion](components/accordion.md), [Avatar](components/avatar.md), [Card](components/card.md), [Message card](components/message-card.md), [Tag](components/tag.md), [Badge](components/badge.md), [Status badge](components/status-badge.md), [Divider](components/divider.md), [Draggable list](components/draggable-list.md), [Table](components/table.md), [Charts](components/charts.md) |
| Feedback | [Banner](components/banner.md), [System banner](components/system-banner.md), [Snackbar](components/snackbar.md), [Toast](components/toast.md), [Progress bar](components/progress-bar.md), [Progress circle](components/progress-circle.md), [Progress steps](components/progress-steps.md), [Placeholder](components/placeholder.md), [Empty state](components/empty-state.md) |
| Surfaces | [Sheet](components/sheet.md), [Dialog](components/dialog.md), [Full screen modal](components/full-screen-modal.md), [Drawer](components/drawer.md), [Popover](components/popover.md), [Tooltip](components/tooltip.md), [Menu](components/menu.md) |
| Navigation | [Navigation header](components/navigation-header.md), [Bottom navigation](components/bottom-navigation.md), [Tabs](components/tabs.md), [Side navigation](components/side-navigation.md), [Breadcrumbs](components/breadcrumbs.md), [Pagination](components/pagination.md), [Page control](components/page-control.md), [Tree view](components/tree-view.md) |
| Patterns | [Choosing a component](patterns/choosing-a-component.md), [Forms](patterns/forms.md), [Selection](patterns/selection.md), [States](patterns/states.md), [Modality](patterns/modality.md), [Feedback and status](patterns/feedback-and-status.md), [AI features](patterns/ai.md), [Building with Base](patterns/building-with-base.md) |
| Words | [Writing principles](content/writing-principles.md), [Voice and tone](content/voice-and-tone.md), [Rules for UI text](content/ui-text-rules.md), [Messages](content/messages.md), [Numbers, dates, money](content/numbers-dates-money.md), [Punctuation and style](content/punctuation-and-style.md), [Inclusive language](content/inclusive-language.md), [Global writing](content/global-writing.md) |
| Accessibility | [Principles](accessibility/principles.md), [Screen readers](accessibility/screen-readers.md), [VoiceOver](accessibility/voiceover.md), [TalkBack](accessibility/talkback.md), [Alternative text](accessibility/alternative-text.md), [Text resizing](accessibility/text-resizing.md), [Design process](accessibility/design-process.md) |

Where a page of base.uber.com went: [Coverage](coverage.md).

## Before you finish a screen

- [ ] Light and dark mode: no color is written by hand.
- [ ] Text at 200%: nothing is cut that people need, and the page scrolls (the scrolling is the library's own rule).
- [ ] Right to left: margins use `start` and `end`, not `left` and `right` (the library's own rule).
- [ ] Every state exists: loading ([Placeholder](components/placeholder.md)), empty ([Empty state](components/empty-state.md)),
      error, offline, disabled.
- [ ] The keyboard covers neither the field in use nor the button that ends the task.
- [ ] A screen reader says the name, value and state of each control, in the order of the screen.
- [ ] Back closes the top surface first, then the page.
- [ ] Texts follow the limits in the guides: lines, characters, capital letters, no full stops.
- [ ] It ran on both an iOS simulator and an Android emulator.
