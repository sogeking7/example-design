# Sheet

A surface that comes up from the bottom edge and works together with the screen behind it. Code: `Sheet`, `SheetDetent`,
`SheetAction`, `rememberSheetState` in `io.baseui.components`. Base status: v1.0.

Source: https://base.uber.com/6d2425e9f/p/033e0d

## Use it for

- Details of something behind it: a place on a map, a row of a list.
- Filters and settings that change the screen behind.
- Quick edits without leaving the screen.
- Long content that scrolls, several steps, or a task that may open dialogs.

## Use something else

| Need | Use |
|---|---|
| Two opposite options, a warning, one short message | [Dialog](dialog.md) |
| A task of its own that needs the whole screen | [FullScreenModal](full-screen-modal.md) |
| The same on a tablet | [Drawer](drawer.md) at the side |
| A short list of options of one button | [Menu](menu.md) |
| Content that is always part of the page | [Card](card.md) |

## Code

```kotlin
// top level
@Composable
fun SortSheet(visible: Boolean, selected: Int, onSelect: (Int) -> Unit, onClose: () -> Unit) {
    var choice by remember(visible) { mutableIntStateOf(selected) }
    Sheet(
        visible = visible,
        onDismissRequest = onClose,
        title = "Sort restaurants",
        trailingAction = {
            IconButton(MaterialSymbols.Rounded.Close, "Close", onClose, kind = ButtonKind.Tertiary)
        },
        dock = {
            ButtonDock {
                Button("Apply", { onSelect(choice); onClose() }, Modifier.fillMaxWidth(), size = ButtonSize.Large, kind = ButtonKind.Primary)
            }
        },
    ) {
        listOf("Closest", "Cheapest", "Best rated").forEachIndexed { index, name ->
            ListItem(
                text = name,
                trailing = { Radio(selected = choice == index, onClick = null) },
                modifier = Modifier.selectable(choice == index, role = Role.RadioButton) { choice = index },
            )
        }
    }
}

// Opens at 40% of the screen. People can drag it up, or down to a low strip.
@Composable
fun StopsSheet(visible: Boolean, stops: List<String>, onClose: () -> Unit) {
    val state = rememberSheetState(SheetDetent.Middle)
    Sheet(
        visible = visible,
        onDismissRequest = onClose,
        state = state,
        detents = setOf(SheetDetent.Collapsed, SheetDetent.Middle, SheetDetent.Top),
        title = "Stops on this route",
        description = "Tap a stop to see it on the map",
        trailingAction = {
            IconButton(MaterialSymbols.Rounded.Close, "Close", onClose, kind = ButtonKind.Tertiary)
        },
    ) {
        stops.forEach { ListItem(it, onClick = {}) }
    }
}

// Stays open over a map that people can still use.
@Composable
fun NearbyScreen(places: List<String>, map: @Composable () -> Unit, onOpen: (String) -> Unit) {
    Box(Modifier.fillMaxSize()) {
        map()
        Sheet(
            visible = true,
            onDismissRequest = {},
            state = rememberSheetState(SheetDetent.Middle),
            detents = setOf(SheetDetent.Collapsed, SheetDetent.Middle, SheetDetent.fraction(0.8f)),
            title = "Places near you",
            dismissible = false,
            modal = false,
        ) {
            places.forEach { ListItem(it, onClick = { onOpen(it) }) }
        }
    }
}
```

- A modal sheet opens in its own window: call it anywhere. With `modal = false` it is drawn in place: it MUST come last in a
  `Box` that fills the screen. Inside a scrolling column it stops the app with an error message that says so.
- `state` sets the height at the start, `detents` the heights that people can reach. Without `detents` the sheet has one
  fixed height. `state.moveTo(SheetDetent.Top)` moves it from code, inside a coroutine, to one of its `detents`.
- The content scrolls by itself. Pass `scrollable = false` when it holds a `LazyColumn`.
- The content has no padding: add 16 at the sides where the parts do not bring their own.
- The sheet moves above the keyboard by itself. Do not add `imePadding()`.
- `onDismissRequest` normally sets `visible` to false. When it does not, to ask "Leave without saving?" for example, the sheet comes
  back 200 ms after a swipe. The wait is the library's own.

## Anatomy

1. Grabber: only on sheets that can be expanded, and always there
2. Title (recommended; treat it as required)
3. Description (optional)
4. `leadingAction`, such as a back arrow (optional)
5. `trailingAction`, such as an X (optional)
6. A line below the header, or a progress bar in its place
7. Content
8. `dock`: a [ButtonDock](button-dock.md) at the bottom (common, optional). It stays in sight at every height

The header shows when the sheet has a title, a description or an action.

## Variants

| Type | When | Looks like |
|---|---|---|
| Fixed | All content fits | No grabber, as high as the content, does not scroll. `SheetDetent.Content`, the default |
| Expandable | The person switches between the sheet and what is behind | Grabber, 2 or 3 heights |
| Modal | What is behind is not needed for the task | Overlay behind, MUST have a visible way out |
| Without overlay | What is behind must stay usable, such as a map | No overlay. `modal = false` |

| Height | Base | Code |
|---|---|---|
| Content | As high as what is in it, at most up to `Top` | `SheetDetent.Content` |
| Collapsed | 10 to 30% of the screen, for the header alone or a bit more | `SheetDetent.Collapsed`, 20%: the library's own pick in that range |
| Middle | 40 to 80%, the usual start | `SheetDetent.Middle`, 40%: the library's own pick in that range |
| Another part of the screen | Within the two ranges above | `SheetDetent.fraction(0.6f)` |
| Expanded: top | 60 below the status bar (default). The header of the screen stays visible | `SheetDetent.Top` |
| Expanded: near full | Directly below the status bar. The sheet header takes over the back button and actions of the screen | `SheetDetent.NearFull` |
| Expanded: full | Up to the top of the screen | Not in the library: a sheet ends at the status bar |

| Header progress | Use |
|---|---|
| Line | No progress (default) |
| Bar that fills | A known part is done, or a flow with steps: `progress = 0.4f` |
| Moving bar | Work of unknown length: `loading = true` |

## Rules

- MUST belong to the screen behind it. A task that has nothing to do with that screen is a
  [FullScreenModal](full-screen-modal.md).
- MUST have a title. Without one, blind people do not know where they are. A greeting or a status is a title too.
- MUST have a visible way out when it is modal: an X, "Cancel", or a main button in the dock that saves and closes. The
  overlay, a swipe and the back gesture are only extras.
- MUST put the X at the end of the header, as `trailingAction`. The start is for "back".
- MUST show a grabber when the height can change, and MUST NOT show one when it cannot. The library does so: it shows one as
  soon as `detents` has more than one height. Leave `grabber` alone.
- MUST use tertiary buttons in the header: `SheetAction` for text, `IconButton` with `ButtonKind.Tertiary` for an icon.
- MUST NOT offer an X in place of a named button when the person chooses between two answers, as in a [Dialog](dialog.md).
- SHOULD open at the middle height when it is expandable.
- SHOULD keep the same header style in the whole app. `headerAlignment = Alignment.Start` moves the texts to the start: it
  suits a header with only one action at the end. Other text styles are possible in Base, but not in the library.
- SHOULD keep title and description to 2 lines each, at most 3. The library cuts them after `headerMaxLines`, 2 by default.

## Content

- Sentence case. One sentence or phrase for the title and one for the description. Say one thing at a time.
- Keep words like "a" and "the". Passive voice is fine.
- Do not name the company and do not call it "we".
- No full stop after the title. A question mark only if the person can answer right there. An ellipsis only while something is
  going on ("Looking for a courier…"), and not together with a time.
- Never any punctuation at the end of the description.

| Type of title | How to write it | Example |
|---|---|---|
| Instruction | What to do now, without details | Choose a pickup spot |
| Status | A form with "-ing" or a simple statement. Change the words from step to step | Courier is arriving, 4 min away |
| Confirmation | What was done. The description says what comes next | Table booked / Show this code at the door |
| Greeting | Rarely: when the app opens or at a new place. First name, title only, no company name, no polite phrases | Good morning, Aliya |

## Specs

| Part | Value |
|---|---|
| Corners | 16 at the top, 0 at the bottom |
| Width | the whole screen on phones; at most 640 in the library |
| Header, title only | 64 high. All header heights are minimums and grow with the text |
| Header, description only | 48 high, with `ButtonSize.Small` buttons of 36 in targets of 48 |
| Header, title and description | 72 high, 12 above and below the text |
| Header buttons | tertiary, 48, 8 from the edges. Each at most 2/5 of the width: the library's own |
| Header text | between the buttons; without buttons 16 from each side; centered |
| Line or progress bar | 2 high, at the bottom of the header and part of its height |
| Grabber | 48 x 4, 8 from the top, fully round; adds 12 above the header; the target is 48 high |
| Content | 16 at the sides |

| Part | Light and dark |
|---|---|
| Surface | `backgroundPrimary`, shadow `BaseElevation.ShallowAbove` |
| Title | `headingXSmall` (20/28), `contentPrimary` |
| Description | `paragraphMedium` (16/24), `contentSecondary` |
| Line | `borderOpaque` |
| Progress | `borderAccent` on `backgroundTertiary` |
| Grabber | `backgroundTertiary` |
| Overlay | `backgroundOverlay` |

Motion: 400 ms along the vertical axis. In with cubic-bezier(0.23, 1, 0.32, 1), out with cubic-bezier(0.86, 0, 0.07, 1).

## Behavior

- Drag the sheet or tap the grabber to change its height. A tap goes to the next height and starts again at the lowest.
- After a drag it goes as Telegram's sheets: a fling of 3500 px/s or more goes on to the next height in its direction,
  or closes it; a slower release goes on to the closest height once it moved 0.8 cm (50) from where it rested, and comes
  back otherwise. A long drag from collapsed can skip the middle.
- While the sheet can still grow, a swipe up on the content makes it higher. After that the content scrolls and the header
  stays in place.
- A swipe down on content that is at its top makes the sheet lower.
- A swipe down from the lowest height, a tap on the overlay and the back gesture close it. `dismissible = false` turns all
  three off. Then a button MUST close it, or the sheet stays for good, as over a map. Closing with the swipe is the
  library's own: on Base's sheet page a swipe only changes the height.
- The back swipe moves the sheet down with the finger, as a drag does: on Android 14 and later the swipe from either side, on
  iOS the swipe from the left edge (the right edge in right-to-left languages). At the end of the swipe the sheet would be out
  of sight. Letting go closes it as a swipe down does: it slides out, `onDismissRequest` follows, and it comes back when the
  app keeps it open. Swiping back before letting go leaves it at its height. The back button, and Android before 14, close
  it at once. Not from Base: Base does not describe the back gesture on sheets. That a transition
  moves with the drag that starts it is a rule of Base's transitions; applying it here, and the length of the movement, are
  the library's choice.
- Android shows the back swipe only to apps that opt in to predictive back: from Android 16 for apps that target API 36, before
  that with `android:enableOnBackInvokedCallback="true"` in the manifest. Without it the back gesture closes the sheet at once.
- `dismissible` may change while the sheet is open, for example once people have typed something.
- Without overlay a tap or the back gesture goes to the screen behind. Only a swipe down or your own button closes the sheet.
- When collapsed on a phone with a home indicator, the line and the content below the header may be hidden. A progress bar
  stays visible.
- Several steps in one sheet: put a back arrow in `leadingAction`, change title and content, and keep the sheet open.
- With reduced motion it fades.
- In the dark theme the surface is a step lighter instead of casting a shadow. The library does this.
- Wide screens: use [Drawer](drawer.md). Base plans sheets at the side there, but does not support them yet.

## Accessibility

- Order: action at the start, title and description, action at the end, content.
- Title and description read as one heading: "Stops on this route. Tap a stop to see it on the map. Heading".
- The progress bar reads "Loading, 60% complete". Not in the library: "Loading complete" at the end. Announce it yourself, or
  let the content that follows say it.
- The grabber reads "Sheet height controller", the height, "Button", and has the actions "Expand" and "Collapse". After a
  double tap the new height is announced. The heights are "Minimized" up to 30% of the screen, "Half screen" below 80% and
  "Full screen" from there on. Base gives the names; the edges at 30% and 80% are the library's own, so a middle height of
  80% reads "Full screen". The site names them "Collapsed", "Half screen" and "Expanded" in TalkBack, and adds a hint that
  the grabber changes the size of the sheet. Not in the library: those two differences.
- Translate these words once with `BaseTheme(strings = BaseStrings(sheetHeight = …, minimized = …, halfScreen = …,
  fullScreen = …, expand = …, collapse = …, loading = …, percentComplete = …))`.
- The content scrolls with the three-finger gesture of VoiceOver.

## Like Telegram's sheet

The owner's decision of 2026-12-14: the sheet behaves as Telegram for Android's `BottomSheet`. The behavior is rebuilt
from reading its source; none of its code is copied (it is GPL).

- **Open:** 400, ease out quint, 20 after it is asked for; the dim (black at 20%) comes with it.
- **Close:** 250, ease out, to 10 below its own height plus the navigation bar; the dim fades with it. The keyboard
  hides as it starts.
- **Let go:** a fling of 3500 px/s or more goes on in its direction; a slower release goes on once the sheet moved
  0.8 cm, otherwise it comes back in 250 for each 0.8 cm, curve 0.25, 0.1, 0.25, 1.
- **Let go toward closed:** the sheet closes there and then. Its 250 starts from where the finger left it, as Telegram's
  does; it does not first settle down and then close.
- **Back swipe:** moves the sheet with the swipe; finishing it closes from there.
- **Outside:** a finger touching down outside closes it at once, not when it lifts.
- **Drag of a sheet with one height:** starts only downward, once the finger went the touch slop down and three times
  as far down as sideways, counted from where it touched, as Telegram's. A child that takes the moves first (a list,
  a pager) keeps them. Sheets with several heights scroll as a list does, in both directions.
- **Closed by a tap on one of its items:** 180, ease out, the dim with it, as Telegram's `dismissWithButtonClick`. A
  close within 300 of a tap inside the sheet counts.
- **Left out, as Telegram leaves them off by default:** its swipe-right-to-close (`canSwipeToBack`) and its sheets that
  open from the right (`transitionFromRight`).
- **A sheet with several heights** (such as one over a map) behaves as Telegram's attach and location sheets, which
  are lists: let go, it glides on with the finger's speed and Android's list friction, between its lowest height and
  the top, and stops where it slows down. Stopped within a header row of the top (56, 48 in landscape, 58 on tablets),
  it runs up the rest in RecyclerView's smooth scroll: 300 plus 300 for each screen height covered, at most 2000,
  quintic ease out. Pulled below its lowest height, the release rule above decides: back, or closed.
- **`SheetState.lower()`** lowers it to its lowest height in the same smooth scroll, as Telegram's location sheet
  does when the map starts to move. The catalog calls it when the map is dragged.
- **Grabber and `moveTo`** still go to the named heights.
- **Coming back** after the app refused to close: the opening motion, 400 ease out quint.
