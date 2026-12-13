# Transitions

Which movement to use from one screen to the next. Code: `BaseTheme.transitions`, a `BaseTransitions` in `io.baseui.theme`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/312fab

## Choose by relationship

| The screens are | For example | Transition | `BaseTransitions` |
|---|---|---|---|
| Not related, or hardly | areas of a bottom or side navigation | Context change | `contextChange()` |
| Parent and child | list to item, overview to detail, menu to submenu | Drill | `drillForward()`, `drillBack()` |
| Siblings | steps of a flow, onboarding, a series of ratings | Slide | `slideForward()`, `slideBack()` |
| On the same screen, one comes and goes | sheet, dialog, popover, banner, full-screen modal | Enter and exit | built into the component, or a pattern of [Motion](motion.md) |
| Two states of the same thing | a search bar that stays, a card that becomes a page | Continuity | your own animation |
| A placeholder and its content | | Fade in | `loaded()` |

When nothing fits, use the context change. It is better than a sudden jump.

## Code

```kotlin
// top level
enum class Route(val depth: Int) { Trips(0), TripDetails(1) }

@Composable
fun TripsFlow() {
    var route by remember { mutableStateOf(Route.Trips) }
    val transitions = BaseTheme.transitions
    AnimatedContent(
        targetState = route,
        transitionSpec = {
            if (targetState.depth > initialState.depth) transitions.drillForward() else transitions.drillBack()
        },
    ) { current ->
        // An opaque background, because the screens cover each other.
        Box(Modifier.fillMaxSize().background(BaseTheme.colors.backgroundPrimary)) {
            when (current) {
                Route.Trips -> ListItem("Airport", onClick = { route = Route.TripDetails })
                Route.TripDetails -> {
                    // Only the content of the deeper screen fades. Its background is opaque from the start.
                    Column(Modifier.animateEnterExit(transitions.drillContentEnter, transitions.drillContentExit)) {
                        NavigationHeader(
                            title = "Airport",
                            navigation = {
                                HeaderIcon(MaterialSymbols.Rounded.Arrow_back, "Back", { route = Route.Trips })
                            },
                        )
                        Text("Yesterday, 9:30 AM", Modifier.padding(16.dp))
                    }
                }
            }
        }
    }
}
```

Screens that people also drag sideways live in a pager. `dragRelease` is the movement after the finger lifts:

```kotlin
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState

val photos = listOf("Entrance", "Gate B", "Parking")
val pager = rememberPagerState { photos.size }
val scope = rememberCoroutineScope()
Column(horizontalAlignment = Alignment.CenterHorizontally) {
    HorizontalPager(
        state = pager,
        flingBehavior = PagerDefaults.flingBehavior(pager, snapAnimationSpec = BaseTheme.transitions.dragRelease),
    ) { page ->
        Text(photos[page], Modifier.fillMaxWidth().background(BaseTheme.colors.backgroundPrimary).padding(16.dp))
    }
    PageControl(
        pageCount = photos.size,
        currentPage = pager.currentPage,
        modifier = Modifier.padding(top = 16.dp),
        onPageChange = { page -> scope.launch { pager.animateScrollToPage(page) } },
    )
}
```

A navigation library that asks for separate enter and exit transitions can take both from the result:

```kotlin
val forward = BaseTheme.transitions.drillForward()
val enter = forward.targetContentEnter
val exit = forward.initialContentExit
```

From placeholder to content:

```kotlin
val transitions = BaseTheme.transitions
var price by remember { mutableStateOf<String?>(null) }
AnimatedContent(price, transitionSpec = { transitions.loaded() }) { loaded ->
    if (loaded == null) TextPlaceholder(lines = 1) else Text(loaded)
}
```

### A stack with the back swipe: `MotionNavHost`

The library's own: Base gives the drill transition, not a navigation stack. `MotionNavHost` keeps a stack and moves with
the feel of Telegram (the owner's decision of 2026-12-13): a push or a pop is short, and a swipe back from anywhere on the
screen takes the screen on top along with the finger. The back swipe of Android and the edge swipe of iOS drive the same
swipe. As in Telegram, a push or a pop while screens move is ignored and returns false. Both
screens get the opaque background of the theme. Screens below keep their saved state.

```kotlin
// top level
import io.baseui.navigation.MotionNavHost
import io.baseui.navigation.rememberMotionNavigationState

@Composable
fun TripList(onOpen: (String) -> Unit) {}

@Composable
fun TripDetails(id: String, onBack: () -> Unit) {}

sealed interface Screen {
    data object Trips : Screen
    data class Trip(val id: String) : Screen
}

@Composable
fun TripsFlow() {
    val nav = rememberMotionNavigationState<Screen>(Screen.Trips)
    MotionNavHost(nav) { screen ->
        when (screen) {
            Screen.Trips -> TripList(onOpen = { nav.push(Screen.Trip(it)) })
            is Screen.Trip -> TripDetails(screen.id, onBack = { nav.pop() })
        }
    }
}
```

- Push and pop: the screen on top moves 48 and fades, in 150, decelerate, as `drillForward` and `drillBack`.
- Swipe back: starts after 0.4 cm mostly sideways, anywhere on the screen. A part inside that scrolls sideways, such as
  a pager, a slider or a carousel, takes the drag first. The screen below lightens from a dim of 38%, a shadow marks the
  leaving edge, and a tick of haptics marks the third of the width. Lifting the finger completes the pop past that third
  or with a fling of 3500 px/s, else the screen goes back. See [Motion](motion.md#the-feel-of-telegram).
- The screen below can follow a swipe back, as Telegram's screens do with `onSlideProgress`: read
  `LocalNavigationSlide.current.progress()` in a draw or layer lambda, 0 while covered, 1 once the screen above is gone.
- With reduced motion the screen on top fades over 100, also while the finger drives it.
- `nav.transition` and `nav.transitionProgress` let a header follow the move. Read the progress in a draw or layer lambda.
- The stack lives in memory: it does not survive the process being killed. Keep the route in your own saved state if it
  must.

## Specs

Times are in milliseconds. Drills and slides have the feel of Telegram, the owner's decision of 2026-12-13; Base's
values are kept beside them. Directions are for left-to-right languages and turn around in right-to-left ones. That turn is the library's own: the transition and motion pages of Base do not mention right-to-left.

| Transition | What moves | Motion |
|---|---|---|
| Context change | old content | fades out 0 to 100, linear |
| | new content or its placeholders | fades in 200 to 400, linear |
| | parts that stay, such as the bottom navigation | do not change |
| Drill forward | old screen | stays still. Base: moves half a width to the left under a veil, 500 |
| | new screen | comes 48 from the right and fades in, 150 decelerate. Base: the whole width in 500 |
| | content of the new screen | fades in 150 to 350, with `drillContentEnter` |
| Drill back | screen that leaves | moves 48 to the right and fades out, 150 decelerate. Base: 400 |
| | content of the screen that leaves | fades out 150 to 250 |
| Slide, after a tap | both screens | move side by side, 250 decelerate. Base: 500 accelerate/decelerate |
| | both contents | old fades out and new fades in, 150 to 300, linear |
| Slide, while dragging | both screens | follow the finger |
| | new content | fades in over the first 150 of the drag |
| Slide, after the finger lifts | the nearest screen | snaps to the center, 250 decelerate. Base: 400 |
| | old content | fades out 150 to 300, linear |
| Loaded | content | fades in over 500, linear |

- The fade of the content in a drill is not part of `drillForward()` and `drillBack()`. Put `drillContentEnter` and `drillContentExit` on the content, as in the first sample.
- Not in the library: the fades of the content while a finger drags a slide.

## Rules

- MUST use a transition for every change of screen.
- MUST choose it by the relationship of the screens, and use the same one for the same relationship everywhere.
- MUST use the drill only between levels. SHOULD support the swipe back from the edge of the screen, because the movement suggests it.
- MUST use the slide only between screens of the same level. SHOULD let people drag between them, and show where they are with a progress bar, a page control or tabs.
- MUST fade the old content out fully before the new one fades in during a context change.
- MUST give each screen an opaque background.
- MUST replace all of them with a crossfade of 100 ms when the person asked for less motion. `BaseTheme.transitions` does this. It also turns the fade of 500 of `loaded()` into this crossfade, although nothing moves there. That is the library's own: Base asks it for movements and screen transitions.
- SHOULD keep a continuity transition simple, and follow the choreography rules in [Motion](motion.md).

## Related

[Motion](motion.md), [Bottom navigation](../components/bottom-navigation.md), [Navigation header](../components/navigation-header.md), [Placeholder](../components/placeholder.md), [Sheet](../components/sheet.md)
