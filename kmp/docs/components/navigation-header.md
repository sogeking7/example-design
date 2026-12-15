# Navigation header

The bar at the top of a screen: where am I, how do I go back, and up to two actions. Code: `NavigationHeader`,
`FloatingHeader`, `HeaderIcon`, `HeaderTextAction`, `FloatingHeaderButton`, `FloatingHeaderTextAction` in
`io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/34a642

## Use it for

- Every screen of the app. People arrive from many places, and the header tells them where they are.
- `NavigationHeader`: normal screens. Opaque bar with a title.
- `FloatingHeader`: screens whose main content is a map or a photo. Buttons float over the content, there is no title.
  Pair it with a [Sheet](sheet.md) that has a title.
- The top of sheets and full-screen modals. `Sheet` and `FullScreenModal` draw their own header: use their parameters.

## Use something else

| Need | Use |
|---|---|
| Title of a part of the page | [SectionHeading](section-heading.md). Never above a navigation header or in its place |
| Switch between the main areas of the app | [BottomNavigation](bottom-navigation.md) |
| Switch between views of one screen | [Tabs](tabs.md), below the header |
| The final action of a screen or modal ("Save", "Send") | a [Button](button.md) in a [ButtonDock](button-dock.md): an action in the header is easy to miss and hard to reach |
| A message about the whole app, such as "No connection" | [SystemBanner](system-banner.md), above the header |

## Code

```kotlin
// Usual form: large title that moves into the bar as the list scrolls.
import androidx.compose.ui.input.nestedscroll.nestedScroll

val header = rememberNavigationHeaderState()
val places = listOf("Home", "Work", "Gym")

Column(Modifier.background(BaseTheme.colors.backgroundPrimary)) {
    NavigationHeader(
        title = "Saved places",
        state = header,
        navigation = { HeaderIcon(BaseIcons.Outlined.Arrow_back, "Back", onClick = { /* go back */ }) },
        actions = { HeaderIcon(BaseIcons.Outlined.Add, "Add a place", onClick = { /* open the form */ }) },
    )
    LazyColumn(Modifier.fillMaxSize().nestedScroll(header.connection)) {
        items(places) { ListItem(text = it, onClick = { /* open the place */ }) }
    }
}
```

```kotlin
// Always collapsed, with a text action. For screens where space is short: a map or an open keyboard.
var name by remember { mutableStateOf("") }

Column {
    NavigationHeader(
        title = "Edit profile",
        navigation = { HeaderIcon(BaseIcons.Outlined.Close, "Close", onClick = { /* close */ }) },
        actions = { HeaderTextAction("Skip", onClick = { /* next step */ }) },
    )
    FormControl(label = "Name", modifier = Modifier.padding(16.dp)) {
        TextField(value = name, onValueChange = { name = it })
    }
}
```

```kotlin
// Over a map.
Box(Modifier.fillMaxSize()) {
    // The map fills the box. Touches between the buttons reach it.
    FloatingHeader(
        navigation = {
            FloatingHeaderButton(BaseIcons.Outlined.Arrow_back, "Back", onClick = { /* go back */ })
        },
        actions = {
            FloatingHeaderButton(BaseIcons.Outlined.Share, "Share trip", onClick = { /* share */ })
            FloatingHeaderButton(BaseIcons.Outlined.My_location, "Show my location", onClick = { /* recenter */ })
        },
    )
}
```

- The header collapses only when the scrolling container carries `Modifier.nestedScroll(header.connection)`. A plain
  `Modifier.verticalScroll` works too: put `nestedScroll` before it.
```kotlin
// Inverse colors. Icons and text actions take `contentColor`.
NavigationHeader(
    title = "Rewards",
    state = rememberNavigationHeaderState(),
    containerColor = BaseTheme.colors.backgroundInversePrimary,
    contentColor = BaseTheme.colors.contentInversePrimary,
    navigation = { HeaderIcon(BaseIcons.Outlined.Arrow_back, "Back", onClick = { /* go back */ }) },
)
```

- Both headers add the status bar inset. Pass `windowInsets = WindowInsets(0)` when something above already did.
- Inside `actions` of the fixed header, pass one or two `HeaderIcon`s, or one `HeaderTextAction`. `enabled = false` grays the
  text action out.
- Inside `actions` of the floating header, pass up to two `FloatingHeaderButton`s, or one `FloatingHeaderTextAction` with a
  short text, such as a price.

## Anatomy

| Part | Fixed header | Floating header |
|---|---|---|
| Leading action | recommended: back or close. An icon. On iOS it may be a short word, such as "Cancel" | recommended: one round button |
| Title | recommended | none |
| Trailing actions | optional: one icon, two icons, or one word | optional: up to two round buttons, or a text pill, such as a price |

## Variants

| Variant | Look | When |
|---|---|---|
| Expanded | large title under the bar | Default. Use it whenever possible |
| Collapsed | small title in the bar: centered on iOS, at the start on Android | After scrolling. Start with it only on screens with a map or an open keyboard |
| Floating | no bar, buttons with white fill and shadow | Over maps and photos |

## Rules

- MUST give every screen a header. MUST NOT build your own: you lose the collapse, the screen reader order and the alignment
  with list items and banners.
- MUST keep the title short. The expanded title wraps onto more lines and is never cut; the header grows with it. The
  collapsed title in the bar stays on one line and longer text is cut with an ellipsis: shorten the text, do not shrink the
  font. When people set text above 130%, the collapsed title gets a second line before it is cut, and the bar grows with the
  text. The 130% and the limit of two lines are the library's own.
- Base's page says the title is cut after one line; its text resizing page says to wrap text instead of cutting it. The
  library follows text resizing for large text, as above.
- MUST NOT place bare header icons on a map or photo. Use `FloatingHeader`: its buttons have a fill, so they are always
  visible.
- MUST NOT use more than two trailing actions. Move the rest into a [Menu](menu.md) or the content
  (the library's own rule).
- MUST keep the final action of a flow out of the header.
- SHOULD start expanded. A header that starts collapsed stays collapsed when the content scrolls.
- SHOULD extend the color of a colored header into the content below it, for example into a hero area. MUST NOT cut the color
  off at the edge of the bar.
- SHOULD keep the artwork of list items centered 32 from the screen edge, under the icon of the header. That is the default of
  [ListItem](list-item.md). Other insets make the content jump between screens.

### Title on more than one line

Only as a last resort, when the text really cannot be shorter. Use a collapsed header without a title and put the text at the
top of the content: style `displayXSmall` (36/44), 8 below the bar, 16 from both edges. It scrolls away with the content.

```kotlin
Column {
    NavigationHeader(
        title = "",
        navigation = { HeaderIcon(BaseIcons.Outlined.Arrow_back, "Back", onClick = { /* go back */ }) },
    )
    LazyColumn {
        item {
            Heading(
                text = "How was your trip to the airport this morning?",
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp),
                style = BaseTheme.typography.displayXSmall,
            )
        }
    }
}
```

## Content

- Sentence case: "Saved places", not "Saved Places".
- A short name of the screen, as few words as possible. No full sentences, no period.
- Text action: one short word, such as "Skip" or "Edit" (the library's own rule: Base's buttons allow 1 to 3 words).

## Specs

| Part | iOS | Android |
|---|---|---|
| Bar | 44 high, more with large text | 48 high, more with large text |
| Header that is always collapsed | the bar and 8 under it: 52 | the bar and 8 under it: 56 |
| Expanded header | 104 high: bar 44 + title row 44 + 16 under the title | 108 high: bar 48 + title row 44 + 16 under the title |
| Collapsed header (with a state) | the bar and 8 under it, so that the plate of a pressed button does not touch the header's bottom edge | same |
| Touch target of an icon | 48 x 44 | 48 x 48 |
| Pressed layer of an icon or a text action | follows the color of the icon: 8% black under dark icons, 20% white under light ones, in both themes | same |
| Highlight of a pressed icon | circle of 44, the library's own: Base gives none for iOS | circle of 48 |
| Icon | 20, center 32 from the screen edge | same |
| Screen edge to icon target | 8 | 8 |
| Space between two trailing icons | 8 | 8 |
| Expanded title | `headingLarge`, 16 from both edges, 16 under it. Wraps onto more lines and is never cut | same |
| Collapsed title | `labelLarge`, centered between the actions. At least 8 away from them, the library's own: Base gives no gap there | `labelLarge`, 8 after the leading action |
| Text action | `labelMedium`, text 16 from the edge, as high as the bar. The highlight while pressed is a pill that ends 8 from the edge, the same as the circle of an icon on Android, with 8 at the sides of the text. The 8 is the library's own: Base draws no pressed text action | same |

| Floating header | Value |
|---|---|
| Buttons | round, 48 x 48, icon 20 |
| Text button | pill, 48 high, at least 72 wide, 16 padding at both sides, `labelMedium` |
| Space to the screen edge | 8 |
| Space between buttons | 8 |
| Shadow | `BaseElevation.ShallowBelow` |

Color tokens (light and dark): content `contentPrimary`, bar and floating buttons `backgroundPrimary`. Header icons have no
fill of their own.

- `containerColor` and `contentColor` change the colors of the fixed header: inverse (`contentInversePrimary` on
  `backgroundInversePrimary`), `Color.Transparent`, or your own pair of tokens. The content MUST be readable on the container.
- The colors of the floating buttons are fixed.

## Behavior

- Expanded header: as the content scrolls up, the large title leaves and the small one appears in the bar. The bar stays at the
  top. The large title comes back when the content is at its top again.
- The large title moves and shrinks into the place of the small one, in step with the scroll: from the heading size under
  the bar to the label size in the bar. When it lands, the bar's own title takes its place in one step, in the font of the
  bar (`labelLarge`); the two never fade into each other (the owner, 2026-12-13, after two titles showed on top of each
  other). Over the last 15% of the collapse a line of `borderOpaque`
  shows under the bar. Base only says that the header collapses and expands; the motion follows
  the settings screen of the Uber app on Android (a screen recording of the owner, 2026-12-13), and the 15% is the
  library's own.
- A drag or fling that ends with the header part way settles it open or shut in 250 ms (`easeOutCurve`): a fling faster
  than 600 px/s goes its way, a slower release to the nearer end. The speed and the timing are the library's own.
- The catalog page "Collapsing header" shows it on a settings list.
- A page whose content fits the screen does not scroll, and its header stays open.
- The state is saved like the position of a list: after going back, a collapsed header is still collapsed over the scrolled
  content. MUST get it from `rememberNavigationHeaderState()` inside the screen, next to the list. Navigation that keeps the
  list's position keeps the header's too.
- `state.collapsedFraction` goes from 0 (expanded) to 1 (collapsed). Use it to move your own elements with the header.
- Between two screens, Base moves title and icons smoothly into those of the next header. Not in the library: that motion. Move
  the whole screen with `BaseTheme.transitions`, see [Transitions](../foundations/transitions.md).
- Right to left: back arrows and other icons with a direction are mirrored, and the order of the parts too. The library does
  this for icons made for it, such as `Arrow_back`.

## Accessibility

- Reading order of the expanded header: leading action, trailing actions, title.
- The title is a heading, expanded and collapsed, and is read in full also when it is cut. The library does this: only the
  title that people see is read.
- Every icon needs a `contentDescription` that names the action: "Share trip", not "Share icon".
- Label of the back icon: "Back" on iOS, "Navigate up" on Android. On Android "Back" means the system button, which can leave
  the app.
- VoiceOver: "Back, Button". "Share, Button". "Saved places, Heading". TalkBack adds "Double-tap to activate" to buttons.


## Title change, like Telegram

The owner's decision of 2026-12-14, beyond Base: a new title comes up from 20 below while the old one leaves 20 up, both
fading, in 350, ease out quint. See [The feel of Telegram](../foundations/motion.md#the-feel-of-telegram).
