# Motion

How things move: duration, easing, choreography, and the motion built into each component. Code: `BaseMotion` and `BaseTheme.reducedMotion` in `io.baseui.theme`. For changes between screens see [Transitions](transitions.md).

Source: https://base.uber.com/6d2425e9f/p/116184, https://base.uber.com/6d2425e9f/p/77fcaf

## Code

Base components animate themselves. For your own parts, combine a duration and an easing of `BaseMotion`:

```kotlin
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween

var showPromo by remember { mutableStateOf(true) }

AnimatedVisibility(
    visible = showPromo,
    enter = if (BaseTheme.reducedMotion) {
        fadeIn(tween(BaseMotion.timing100, easing = LinearEasing))
    } else {
        slideInVertically(tween(BaseMotion.timing500, easing = BaseMotion.easeDecelerate)) { it / 4 } +
            fadeIn(tween(BaseMotion.timing200, easing = LinearEasing))
    },
    exit = fadeOut(tween(BaseMotion.timing100, easing = LinearEasing)),
) {
    Banner(title = "20% off your next order", onDismiss = { showPromo = false })
}
```

Something that changes size in view:

```kotlin
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween

var expanded by remember { mutableStateOf(false) }
val height by animateDpAsState(
    targetValue = if (expanded) 320.dp else 160.dp,
    animationSpec = if (BaseTheme.reducedMotion) snap() else tween(BaseMotion.timing500, easing = BaseMotion.easeAccelerateDecelerate),
)
Box(Modifier.fillMaxWidth().height(height).clickable { expanded = !expanded })
```

## Easing and duration

Base motion is smooth, direct and quick. It uses quintic curves: most of the way is covered in a short part of the time, so 500 ms looks faster than it sounds.

| Easing | `BaseMotion` | Curve | Duration | Use it for |
|---|---|---|---|---|
| Accelerate/decelerate, the default | `easeAccelerateDecelerate` | 0.83, 0, 0.17, 1 | 500 | Things that start and end in view: size, position. Also things that enter or leave while they push or follow such a thing |
| Decelerate | `easeDecelerate` | 0.22, 1, 0.36, 1 | 500 | Things that enter from outside. Things that snap into place after a drag |
| Accelerate | `easeAccelerate` | 0.64, 0, 0.78, 0 | 400 | Things that leave by themselves, such as a snackbar whose time is over. It starts slowly, so it feels late as an answer to a tap |
| Responsive accelerate | `easeResponsiveAccelerate` | 0.11, 0, 0.5, 0 | 200 | Things that leave because the person dismissed them |
| Linear | `LinearEasing` of Compose | 0, 0, 1, 1 | 200 | Opacity and color only. Never for movement |

- Durations are in milliseconds: `timing0`, `timing100`, `timing150`, `timing200`, `timing250`, `timing300`, `timing400`, `timing500`, `timing600`, `timing700`, `timing800`, `timing900`, `timing1000`, `timing1500`, `timing3000`, `timing5000`, `timing7000`.
- `BaseMotion` also has the older curves of Base Web (`easeOutCurve`, `easeInCurve`, `easeInOutCurve`, `linearCurve` and the `…QuinticCurve` ones). Some components still use them. Use the five above in new code.
- The durations are a start. Try the animation on a phone and adjust it. A long way may need more time.

## Rules

### Accessible

- MUST follow the system setting for reduced motion. Check `BaseTheme.reducedMotion`: replace large movements and screen transitions with a crossfade of 100 ms, and decorative animations with a still picture (WCAG 2.3.3).
- MUST NOT flash. Avoid flashing colors, use a transition instead of a sudden cut, and use [placeholders](../components/placeholder.md) so that loading parts do not jump (WCAG 2.3.1).
- MUST NOT let a decorative animation or loop run longer than 5 seconds, unless people can pause, stop or hide it (WCAG 2.2.2). Map movement, progress and transitions that answer a tap are fine.
- MUST NOT scroll a carousel or play a video without a tap.

### Purposeful

- MUST have a reason to move: to give feedback, show a change, explain, guide the eye or show where something went.
- MUST NOT distract from the task or compete with it.
- MUST use the same motion for the same change everywhere.

### Choreography

| Rule | Do | Do not |
|---|---|---|
| Keep continuity | Let an element that exists in both views stay or grow into the next one | Cut from one view to the other |
| Keep space | Fade out still elements before a moving one reaches them | Let elements overlap, collide or move against each other |
| Clean fades | Fade the old content out fully, then fade the new one in | Fade the new content in on top of the old |
| Short crossfade | When a crossfade is needed, as for a modal that appears, keep it at 100 ms | A long crossfade, above all with text |
| Move along the grid | Move on one axis, then on the other: accelerate in the first move, decelerate in the second | Move diagonally |
| One direction | Show one clear direction at a time, and use fades for the rest | Move things up and sideways at the same time |
| Animate each change | Bring in, remove and move each element with a pattern | Let elements appear, vanish or jump |

## Patterns to enter and exit

| Pattern | Enter | Exit | When |
|---|---|---|---|
| Opacity | linear 200 | linear 100 | The simplest and most common one |
| Scale | decelerate 500 | accelerate 400 | Draws attention. On one axis or both |
| Scale and opacity | scale decelerate 500, opacity linear 200 | scale accelerate 400, opacity linear 100 after 300 | Softer than scale alone |
| Position | decelerate 500 | accelerate 400 | Draws attention, shows where an element comes from |
| Position and opacity | position decelerate 500, opacity linear 200 | opacity linear 100, no movement | The element rests far from the edge of the screen |
| Mask, a line or a circle | decelerate 500 | accelerate 400 | Draws attention in a decorative way |
| Position in a mask | accelerate/decelerate 500 | accelerate/decelerate 500 | Text that changes its status. Use it rarely |
| From under another element | accelerate/decelerate 500 | accelerate/decelerate 500 | Two elements that belong together |

## Patterns to change

| Change | Motion |
|---|---|
| Size, position, corner radius, rotation | accelerate/decelerate 500 |
| Shadow and scale, when an element is lifted for a moment | accelerate/decelerate 500, the same for both |
| Color | linear 200 |
| Wipe, for progress | decelerate 500 |
| Pulse ring, for an important status | scale decelerate 1500, opacity linear 1000, then a pause of 1000 |

## Motion of each component

Values of the site. The library has them built in, except where the last column says otherwise.

| Component | Motion | Library |
|---|---|---|
| Accordion | opens and closes in 500, accelerate/decelerate. Chevron turns 180° against the clock to open, with the clock to close. From 200 ms the items fade in over 200 and move down 32, each one 50 later | |
| Dialog, enter | rises 16 over 400, decelerate. Dialog and overlay fade in over the first 100 | |
| Dialog, exit | fades out with the overlay in 100, no movement | |
| Dialog, changes size | 500, accelerate/decelerate. New parts fade in over the last 150, old parts fade out over the first 150 | size only |
| Dialog, error | 9 to the side in 50 linear, then a spring back: stiffness 475, damping 6, mass 0.4. Add 1 to `shakeCount` | |
| Popover, enter | moves 8 toward its pointer over 400, decelerate. Fades in over 100, with the overlay if there is one. With reduced motion only the fade of 100 | |
| Popover, exit | fades out in 100 | |
| Popover to the next one | the first fades out in 100. The next starts at 200: fades in over 100 and moves 8 over 400 | not built in |
| Sheet, drawer, full-screen modal | from the edge of the screen in 400, curve 0.23, 1, 0.32, 1. Out in 400, curve 0.86, 0, 0.07, 1 | |
| Snackbar | enters in 1000, quintic ease-out. Stays 3000 for 1 line, 5000 for 2, 7000 for 3. The next one enters only after the previous one has left, as moving elements never overlap | leaves in 400 when its time is over and in 200 when dismissed, as the Timing page asks |
| System banner | opens and closes in 300, quintic ease-out | |
| Tooltip | stays 5 to 7 seconds | 5 seconds |
| Placeholder | a band of light moves at 45° from the upper left to the lower right in 1000, quintic ease-in-out, in a loop. When the content is there, it fades in over 500 linear | fade in with `BaseTheme.transitions.loaded()` |
| Progress bar, unknown length | color spreads from the center to the sides in 500, then clears from the center to the sides in 500, quintic ease-in-out | |
| Progress bar, steps | the active step fills in 500 and fades out in 500, quintic ease-out | pass `pulseActiveSegment = true` |
| Progress bar and circle, done | the content fades in over 500 linear | `BaseTheme.transitions.loaded()` |
| Progress circle | spins while the length is unknown. Fills with the clock for progress | |
| Progress steps | Base's page gives no motion | the content of a step opens and closes in 500, accelerate/decelerate: the Timing page's default for moving |
| Switch | 200, CSS ease | |
| Segmented control | the tile slides behind the chosen segment, the content below fades out, then in | 200 for the tile |
| Calendar, week view | the weeks follow the finger and come to rest in 400, decelerate. The arrows move one week in 500, accelerate/decelerate | |
| Tabs | the highlight moves to the new tab in 500, accelerate/decelerate. Tabs spring back at both ends | |
| Timed button | 30, 45 or 75 seconds. At least 15 when you set your own, never under 10 | |
| Navigation header | shrinks while the content scrolls. Title and icons change smoothly into those of the next screen | shrinking only |
| Pressed layer, see [States](../patterns/states.md) | starts where the finger touched. Base gives no motion | the library's own: the default of each phone. Android shows the ripple of the system, with the system's times. iOS shows the layer at once, as UIKit highlights, and fades it out in 100, linear, after the finger lifts. Pressed colors stay at least 200. MUST NOT draw a press effect by hand |

## Specs of the library

The library's own: Base gives the values in the tables above, not a way to organize them in code.

- `BaseMotion` holds the raw durations and curves. `tools/generate_tokens.py` writes it from Base's tokens: MUST NOT edit it by hand.
- `BaseMotionSpecs` (internal, `theme/BaseMotionSpecs.kt`) names each motion by its role. Components MUST take their motion
  from it, never build a `tween` or `spring` of their own. `MotionSpecRuleTest` guards the surfaces, the navigation host and
  the selection, reveal and progress components.

| Category | Roles | Animates | Reduced motion |
|---|---|---|---|
| Feedback | `pressRelease`, `colorChange` | alpha, color | unchanged: no movement |
| Selection | `switchToggle`, `segmentMove`, `selectionMove`, `selectionScroll` | translation of the mark, its width | jumps (`orSnap`) |
| Content reveal | `revealResize`, `chevronTurn` | height, rotation of the chevron | fade, or a jump for the chevron |
| Navigation | `navigationPush`, `navigationPop`, `navigationSettle` | translation, the veil's alpha | `reducedFade` |
| Modal | `sheetEnter`, `sheetExit`, `scrimIn`, `scrimOut`, `dialogFade`, `dialogRise`, `dialogResize`, `dialogShakeOut`, `dialogShakeBack` | translation, alpha, the dialog's height | `reducedFade`; no rise, resize or shake |
| Gesture settle | `sheetSettle`, `navigationSettle` | translation | unchanged: the finger moves it |
| Loading | `progressChange`, `spinnerTurn` | the fill, rotation | unchanged: they carry information |

- Size and layout animate only where the size itself is the change: an accordion that opens, a dialog whose content
  grows, the dots of a page control. Everything else moves by translation, alpha, rotation or color, read in the layer or
  draw phase, so a frame of it recomposes and measures nothing.
- A sheet, drawer or navigation move that the finger let go of settles with a critically damped spring of stiffness 300
  (`sheetSettle`), which starts at the finger's speed and never overshoots. It replaces the 400 tween that the sheet used
  for this before. The library's own: Base gives no motion for a release. Tune it on a phone with the "Motion lab" page.
- A release closes a sheet or drawer when it is a fling faster than 125 per second toward the edge, or when the surface
  moved past half of its size (`closesOnRelease`, the rule of Compose's anchored drag). The library's own.
- Sheet anchors follow the window, the keyboard, the content height and the detents: each change moves them, and the
  sheet keeps its detent. A drag that turns around halfway keeps following the finger.

### Callbacks of long-lived handlers

A `pointerInput`, a `LaunchedEffect` or a back handler that outlives a recomposition MUST read the app's callback through
`rememberUpdatedState`, and key `pointerInput` on the gesture's settings, not on the callback. `ModalHost` does so for the
tap on the scrim and for back. On Compose 1.11 a `pointerInput` whose lambda is a new instance restarts its coroutine, so the
old way did not call a stale callback, but it restarted the tap handler on every recomposition of an app that passes a
fresh lambda. `ModalHostTest` holds the cases: a new callback, a new `dismissOnClickOutside`, a new callback in the middle of
a press, open-close-open, and a sheet reopened during its exit.

## Time limits

- Text that disappears by itself needs enough time: see Snackbar, Tooltip and Timed button above.
- Snackbars and toasts stay longer when the person asked the system for more time. A snackbar with a button stays while a screen reader runs. So does a toast with a close button (the library's own rule). A tooltip with `durationMillis = null` stays until the person closes it. A close button does not stop its time.
- With reduced motion the library uses short fades or no movement for sheets, drawers, dialogs, popovers, accordions, snackbars, system banners, tabs, the weeks of a calendar, segmented controls, switches, placeholders, progress steps and screen
  transitions. Spinners and progress bars keep moving, because they carry information.

## Related

[Transitions](transitions.md), [Haptics](haptics.md), [States](../patterns/states.md), [Feedback and status](../patterns/feedback-and-status.md)
