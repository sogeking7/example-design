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
| Dialog, enter | rises 16 over 400, decelerate. Dialog and overlay fade in over the first 100 | grows from 0.9 over 220 and fades in over 150, as Telegram: see [The feel of Telegram](#the-feel-of-telegram) |
| Dialog, exit | fades out with the overlay in 100, no movement | shrinks to 0.9 and fades out the same way |
| Dialog, changes size | 500, accelerate/decelerate. New parts fade in over the last 150, old parts fade out over the first 150 | takes its new height at once, as Telegram |
| Dialog, error | 9 to the side in 50 linear, then a spring back: stiffness 475, damping 6, mass 0.4. Add 1 to `shakeCount` | |
| Popover, enter | moves 8 toward its pointer over 400, decelerate. Fades in over 100, with the overlay if there is one. With reduced motion only the fade of 100 | |
| Popover, exit | fades out in 100 | |
| Popover to the next one | the first fades out in 100. The next starts at 200: fades in over 100 and moves 8 over 400 | not built in |
| Sheet, drawer, full-screen modal | from the edge of the screen in 400, curve 0.23, 1, 0.32, 1. Out in 400, curve 0.86, 0, 0.07, 1 | out in 250, ease out, as Telegram: see [The feel of Telegram](#the-feel-of-telegram) |
| Snackbar | enters in 1000, quintic ease-out. Stays 3000 for 1 line, 5000 for 2, 7000 for 3. The next one enters only after the previous one has left, as moving elements never overlap | as Telegram's bulletins, see [The feel of Telegram](#the-feel-of-telegram) |
| System banner | opens and closes in 300, quintic ease-out | |
| Tooltip | stays 5 to 7 seconds | 5 seconds |
| Placeholder | a band of light moves at 45° from the upper left to the lower right in 1000, quintic ease-in-out, in a loop. When the content is there, it fades in over 500 linear | Telegram's shimmer, see [The feel of Telegram](#the-feel-of-telegram). Fade in with `BaseTheme.transitions.loaded()` |
| Progress bar, unknown length | color spreads from the center to the sides in 500, then clears from the center to the sides in 500, quintic ease-in-out | |
| Progress bar, steps | the active step fills in 500 and fades out in 500, quintic ease-out | pass `pulseActiveSegment = true` |
| Progress bar and circle, done | the content fades in over 500 linear | `BaseTheme.transitions.loaded()` |
| Progress circle | spins while the length is unknown. Fills with the clock for progress | Telegram's spinner: turns in 2000, the arc grows and shrinks in 500 each |
| Progress steps | Base's page gives no motion | the content of a step opens and closes in 500, accelerate/decelerate: the Timing page's default for moving |
| Switch | 200, CSS ease | 200, Android's default curve, colors with the knob, as Telegram |
| Segmented control | the tile slides behind the chosen segment, the content below fades out, then in | 540 for the tile, as Telegram |
| Calendar, week view | the weeks follow the finger and come to rest in 400, decelerate. The arrows move one week in 500, accelerate/decelerate | |
| Tabs | the highlight moves to the new tab in 500, accelerate/decelerate. Tabs spring back at both ends | the highlight moves in 250, the ease of CSS, as Telegram |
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
| Navigation | `navigationPush`, `navigationPop`, `navigationFinish`, `navigationCancel`, `pageSlide`, `pageSettle` | translation, alpha, the dim and the edge shadow | `reducedFade` |
| Modal | `sheetEnter`, `sheetExit`, `scrimIn`, `scrimOut`, `dialogFade`, `dialogRise`, `dialogResize`, `dialogShakeOut`, `dialogShakeBack` | translation, alpha, the dialog's height | `reducedFade`; no rise, resize or shake |
| Gesture settle | `sheetSettle`, `drawerCancel`, `navigationFinish`, `navigationCancel` | translation | unchanged: the finger moves it |
| Loading | `progressChange`, `spinnerTurn` | the fill, rotation | unchanged: they carry information |

- Size and layout animate only where the size itself is the change: an accordion that opens, a dialog whose content
  grows, the dots of a page control. Everything else moves by translation, alpha, rotation or color, read in the layer or
  draw phase, so a frame of it recomposes and measures nothing.

### The feel of Telegram

The owner's decision of 2026-12-13: navigation, surfaces and gestures move with the feel of Telegram for Android, in
place of Base's timings, everywhere in the library and not as an option. The values come from the behavior of
Telegram's source: `ActionBarLayout`, `BottomSheet`, `AlertDialog`, `ActionBarPopupWindow`, `Bulletin`, `Switch`,
`ViewPagerFixed`, `RadialProgressView`, `LineProgressView`, `CheckBoxBase`, `RadioButton`, `SeekBarView`,
`PasscodeView`, `OutlineTextContainerView`, `FlickerLoadingView`, `BottomPagesView`, `AndroidUtilities.shakeViewSpring`,
`HintView`, `CounterView`, `ButtonBounce`, `FiltersSetupActivity`, `CheckBoxSquare`, `NumberPicker`,
`EditTextBoldCursor`, `ActionBarMenuItem`, `CollapseTextCell`, `GlassTabView`, `TextSettingsCell`, `TextCell` and the chat list's `SwipeController` and `DialogCell`. No code of Telegram is copied, it is GPL. Steps keep
Base's values: Telegram has none to learn from.

| What | Telegram's feel, now in the library | Base, before |
|---|---|---|
| Screen opens (`navigationPush`, `drillForward`) | comes 48 from the end and fades in, 150, decelerate 1.5. The screen below stays still | slides the whole width in 500, the one below moves half a width |
| Screen closes by itself (`navigationPop`, `drillBack`) | the way back, 150 | 400 |
| Swipe back | from anywhere on the screen, after 0.4 cm (25) mostly sideways (3 times more across than up or down); the screen follows the finger over the whole width | only the system's back gesture |
| Swipe back, release | completes past a third of the width or with a fling of 3500 px/s that goes mostly sideways; else goes back | past half, or a fling of 125 dp/s |
| Swipe back, after the release | completes in 200 for the whole width and less for less, at least 50; goes back in 320 for the whole width, at least 120; Android's accelerate/decelerate | spring of stiffness 300 |
| Under a swipe back | the screen below is dimmed black up to 38% (120 of 255 times 0.8), lightening as the top screen leaves; a shadow of 8 marks the leaving edge, fading out over its last 20 | veil of 12% |
| Sheet and drawer open (`sheetEnter`; a sheet `sheetOpen`) | 400, ease out quint (0.23, 1, 0.32, 1); a sheet and its dim start 20 late, as Telegram's `BottomSheet` | the same |
| Sheet and drawer close (`sheetExit`) | 250, ease out (0, 0, 0.58, 1), the scrim with it; a sheet goes 10 past its height plus the navigation bar, as Telegram's | 400, quintic ease-in-out |
| Scrim of a sheet | in 400 with the sheet, out 250 | in 200, out 100 |
| Sheet released | a fling of 3500 px/s goes on to the next height in its direction or closes it; a slower release goes on once the sheet moved 0.8 cm (50) from its height; comes back in 250 for each 0.8 cm, less for less, at least 80, the ease of CSS | past half; spring |
| Drawer released | as the swipe back: a third of the width or 3500 px/s. Goes back as a cancelled swipe | past half; spring |
| Drawer's scrim | lightens as the finger takes the panel away | stayed full |
| Pager, a step of a flow (`pageSlide`, `pageSettle`) | 250, decelerate | 500 and 400 |
| Screen under the finger, Android 12 and later | its corners round with the display's, no shadow; below 12 and on iOS the shadow | — |
| Keyboard and taps | the keyboard hides when a screen opens, closes or starts to follow the finger; taps wait while a screen opens or closes by itself | — |
| Push or pop during a move | ignored, as Telegram ignores a new screen or a back while one moves: `push` and `pop` return false | turned the move around |
| Screen below a swipe back | can follow the swipe: `LocalNavigationSlide.current.progress()` says how far it is uncovered, as Telegram's `onSlideProgress` | — |
| Dim behind a sheet or drawer | black of 51 in 255 (20%) | the overlay color of Base, 50% |
| Dialog | grows from 0.9 over 220 (decelerate 2.5) while it fades in over 150 (decelerate 1.5), and goes back the same way. The dim, black of 0.5, comes and goes in 220, ease both. Its height changes at once | rises 16 over 400, fades in 100, resizes in 500 |
| Menu | unfolds from the side of its anchor while it fades in, over 150 and 16 more for each option, Android's default curve; the options come down 6 and fade in one after another, each over 4 parts of their count. Closes in 150, moving 5 back toward the anchor and fading out | fades in 200 |
| Snackbar and toast | spring in, damping 0.8, stiffness 400; leave in 175, ease in quad. A new snackbar sends the one on screen away and passes it. 1500 on screen for one line without a button, 2750 otherwise. A finger that holds it stops the clock | 1000 in, 3000 to 7000 on screen, one after another |
| Snackbar swipe | sideways: thrown away by a fling of 2000 px/s, slides out past a third in 200 (accelerate), else back in 200 | up, 60 dp or 800 dp/s |
| Switch | 200, Android's default curve, the colors with the knob | 200, CSS ease, colors linear |
| Tabs | the highlight moves in 250, the ease of CSS (Telegram's `DEFAULT`) | 500 |
| Segmented control | Telegram's `FilledTabsView`: picked as the finger lands, and by a finger that slides across; the tile glides in 540, ease out quint, the time of Telegram's pages after a tap; labels and icons change color where the tile covers them; no shrink and no pressed layer under a finger | picked on release, 200 for the tile, colors at once |
| Pager released | quintic ease out, 4 times what the finger's speed would take for the way left, 150 to 600 | 400, decelerate |
| Progress bar and circle, to a value | 300, decelerate | 500 |
| Spinner | one turn in 2000; the arc grows from 4° to 270° in 500 (accelerate) and shrinks from its tail in 500 (decelerate) | one turn in 1000 (700 in a button), a fixed quarter |
| Press | buttons shrink by 2% in 80 and spring back in 350 with a small overshoot (tension 1.2), from wherever the press got to; with reduced motion they do not move. On Android every element also takes the system's ripple, as Telegram's rows and toolbar icons, which do not shrink. How much each control shrinks and the colors of the pressed layer: see Press shrink and Row press below | only the pressed layer |
| Haptic | a tick (`BaseHaptic.Threshold`) where a swipe back or a drawer drag crosses the line that decides the release, both ways | none |
| Checkbox | 300, Android's default curve, as Telegram's square checkbox (`CheckBoxSquare`): in the first half the color moves to the fill while the inside closes to the center, in the second half the mark grows out of its corner; the fill draws in by up to 1 halfway and back. Clearing runs it backward | changed at once |
| Radio | 200, Android's default curve: in the first half the ring fills in to a disc while its color changes, in the second half the hole opens to its new size (Telegram's `RadioButton`) | changed at once |
| Slider | the knob grows to 8/6 of its size while held, in 120 at an even pace; with steps it slides to the next one in 60, ease out, and ticks (`BaseHaptic.Selection`) at each step passed while dragging (Telegram's `SeekBarView`) | no motion |
| Text fields, PIN code | the fill and the outline change on a spring of stiffness 500 without a bounce, read while drawing (Telegram's `OutlineTextContainerView`) | changed at once |
| PIN code | a typed character grows from nothing while it rises 20, an erased one shrinks and fades, 150 each; a tap of haptics for each change; on an error a buzz (`BaseHaptic.Reject`) and a spring shake of 12 that goes the other way each time (Telegram's `PasscodeView`) | changed at once, no shake |
| Dialog that refuses | a kick of 10 dp each 1/100 s into a spring of stiffness 600 and damping 0.5 (Telegram's `shakeViewSpring`) | 9 out in 50, then a spring back |
| Placeholder | Telegram's shimmer (`FlickerLoadingView`): one band of 600 runs down a whole `PlaceholderGroup`, so its placeholders shine together; a placeholder alone gets a band of 200 across it. The band moves the length of its area each 400 and starts again two band widths before it. Read while drawing | a band at 45° in 1000, accelerate/decelerate, each placeholder on its own |
| Row press | the pressed layer starts where the finger touched, at once, also inside a scrolling list, as Telegram's `RecyclerListView` highlights a row on touch down; a scroll that starts takes it back. Every element on `baseClickable`: rows, menu items, tiles, cards, buttons. Compose alone waits about 100 inside a scrolling list. Every pressed layer uses Telegram's colors in place of Base's: its list color (`listSelector`) on plain ground, black at 15/255 in light themes and white at 13/255 in dark ones, and the content's color at 10% on a fill (`ButtonWithCounterView`). A `ListItem` runs its action 64 after the finger lifts (Android's pressed time, which Telegram's list waits) so the press shows before the screen changes | after Compose's wait, Base's 8% layer, action at once |
| Press shrink | as Telegram's `ScaleStateListAnimator`: shrink in 80, Android's default curve, spring back in 350 with an overshoot. Buttons 2%, tension 1.2. Icon buttons, chips (`Tag`), stepper buttons 10%, tension 1.5. Tabs 2.5%, tension 1.2 (`PagerSlidingTabStrip`); the bottom navigation (`GlassTabView`) and the segmented control (`FilledTabsView`) do not shrink. The snackbar's button 2%, tension 1.5. Tiles and cards 2%, tension 1.2 (Telegram's tappable cells, `LocationDirectionCell`, `ChatActionCell`). List rows, menu items and the icons of the navigation header do not shrink: Telegram's lists and action bar only ripple | no shrink |
| Row touch | as Telegram's `RecyclerListView`: a touch on something clickable inside an element (a button or a switch in a row) presses only that, not the element. `ListItem(onLongClick = ...)` runs on a long press with the long-press tick and no tap after it; `onDoubleClick` makes a single tap wait until no second one can come. A row may have a long press without a tap. A touch that stops a flinging list only stops it: the row neither presses nor clicks (the list takes that touch first). `ListItem(highlighted = true)` shows the row's press for 700 and lets it fade, as Telegram's `highlightRow` for a row a search or a link led to | the row pressed with its content; no long press or double tap on rows |
| One finger | as Telegram, whose lists take one row at a time and whose screens do not split touches: while one finger holds an element of the library, a second finger on any other element, or the same one, presses and clicks nothing until it lifts | each finger pressed its own element |
| Click sound | every tap of the library plays Android's click sound, as Telegram's views do through `performClick`; long presses buzz instead. It follows the phone's touch sounds setting; iOS has none | silent |
| Field error | a `TextField` that turns to an error gives a keyboard tap and a spring shake of 3.5 (stiffness 600, damping 0.5, start speed 100 times the shift), as Telegram's login fields | — |
| Tabs over pages | `Tabs(pageOffset = ...)`: the line under the tabs follows the finger between two tabs while the pages are dragged, as Telegram's tabs over its pages | the line moved once the page changed |
| Tab reselect | `BottomNavigation(onReselect = ...)`: a tap on the tab already open goes to `onReselect`, where Telegram scrolls that screen to the top | nothing |
| Floating tabs | `FloatingNavigation`, Telegram's main tabs with the library's tokens: pill from 60% in 320, decelerating; a held press slides one pill across the tabs (spring 1500, 0.75) while the bar grows 1.9% in 380; counts pop in 380, ease out quint. See [floating navigation](../components/floating-navigation.md) | — |
| Row selection | `ListItem(checked = ...)`, Telegram's `CheckBox2` of 21 on its chats: its bottom end corner on the avatar's, a disc of `checkbox` in a ring of `windowBackgroundWhite` fills from the middle in the first half of 200, ease out, then the mark of `checkboxCheck` draws; backward when cleared. A row without artwork shows it at its start, an empty ring of `checkboxDisabled` when not checked | — |
| Row turned off | the text, artwork and end of a `ListItem` keep their colors and fade to half in 300 and back, as Telegram's `TextCell` and `TextCheckCell`, in place of Base's disabled colors | Base's disabled colors at once |
| Main switch row | `ListItemMainSwitch`, Telegram's filled `TextCheckCell` (`DataAutoDownloadActivity`): 56 high, text in weight 500 at 16, 21 from the start, switch 22 from the end. On: `windowBackgroundChecked`, off: `windowBackgroundUnchecked`, text `windowBackgroundCheckText`. The new color spreads from the touch, or from 42 before the end, at mid height, in a circle 40 past the farther side, in 240, ease out. The switch itself keeps the library's look | — |
| Title change | `NavigationHeader` with a new title: the old one leaves 20 up while the new one comes from 20 below, both fading, in 350, ease out quint (Telegram's `setTitleAnimated`) | changed at once |
| Link press | Telegram's `LinkSpanDrawable` in its link selection color (`windowBackgroundWhiteLinkSelection`): over the lines of the text, 2.5 wider on each side, corners of 4, a layer at 0.2 of it comes in within the first fifth of the press, and a ripple at 0.8 grows from the touch in 180, Telegram's default curve. After the finger lifts it stays 75 more and fades in 100. The text keeps its color. Links inside text take the same color as a background while pressed | the text turned gray |
| Bottom bar pill | Telegram's glass tabs: behind the picked tab a pill of `glass_tabSelected` at 9% grows from 60% of its size in 320, decelerating, and shrinks away behind the tab left. The tabs do not shrink when pressed: Telegram's do not | no pill |
| Tooltip, popover | grows out of its pointer from half its size while it fades in, 350, curve 0.23, 1, 0.32, 1; shrinks back and fades in 150, the ease of CSS (Telegram's `HintView`) | popover: fade 100 and 8 of movement in 400; tooltip: fade 200 |
| Stepper value, badge count | rolls to the next value as Telegram's `CounterView`: changed characters leave and come 13 the other way while they cross-fade, done halfway through 430, the ease of CSS; up for a larger value, down for a smaller one. A badge grows in from nothing in 220 with an overshoot, shrinks away in 150, and swells to 1.1 and back when its count goes up | changed at once |
| Reorderable list | rows that make room and the row that lands move in 350, curve 0.23, 1, 0.32, 1, as Telegram's folder list. Telegram lands the row in Android's own time, not in its source: the library uses the same 350 | 500 |
| Tile, card | shrink like buttons while pressed: 2% in 80, back in 350 with a small overshoot. Telegram's cells use the same kind of bounce (`ButtonBounce`); its size there is set by each cell, so the library takes the buttons' 2% | only the pressed layer |
| Pinwheel | a throw is held to an eighth of the system's fastest fling; the wheel comes to rest in 800 with a deceleration of 2.5 and moves to a tapped row in 300; each row passed while it turns ticks (`BaseHaptic.Selection`), as Telegram's `NumberPicker` | the platform's throw, rest in 500, decelerate |
| Text cursor | the cursor of a PIN code shows 500 and hides 500 without a fade, as Telegram's `EditTextBoldCursor`. Text fields use the system's cursor, which blinks the same way | faded in and out |
| Clear button of a field | widens from nothing while it turns from 45° and fades in, 180, decelerating, and back when it goes (Telegram's search field) | appeared at once |
| Accordion, tree view | opens and closes in 350, curve 0.23, 1, 0.32, 1, as Telegram's list rows come and go; the rows inside fade in together over the same time. The chevron turns in 340 on the same curve, as Telegram's collapse arrow (`CollapseTextCell`) | 500, accelerate/decelerate; rows one after another, 32 down; chevron 200 |
| Bottom navigation | the picked tab takes its color in 320, decelerating, and the left one gives it back, as Telegram's main tabs (`GlassTabView`). Telegram's tab also lights a pill under it; the library keeps Base's look without one | changed at once |
| Reorderable list, rows that come or go | the other rows slide to their new places in 350, curve 0.23, 1, 0.32, 1 | jumped |
| List row swipe | `ListItem(swipeAction = ...)`, as a chat in Telegram's list (`DialogsActivity.SwipeController`, `DialogCell`): the row follows the finger toward the start over Telegram's blue (`chats_archiveBackground`), with the icon in a box of 36 centered 43 from the edge, its top at (height − 52) / 2, and the label in weight 500 at 13 (11 on two lines, 4 higher), at most 80 wide, 36 under that top, all in `chats_archiveText`. At 45% of the width (or a throw of 3500 px/s) the action arms: the keyboard tick (`BaseHaptic.Threshold`, also when it disarms), a circle of Telegram's gray (`chats_archivePinBackground`) spreads from the icon to the far bottom corner in 300 (radius with the square of the time), and the icon bounces up 10%, down 5% and back in 170. A `destructive` action uses `dialogSwipeRemove` for both. Let go armed: the action runs and the row goes back in 200, as Telegram's mute, read, pin and delete; with `leaves`, the row slides out in 250 (`ItemTouchHelper`'s swipe time, Android's default curve) and the action runs, as archiving. Let go earlier: back in 200. Colors light from Telegram's default theme, dark from its Night theme. The icon is the action's 24 vector in the box of 36, where Telegram plays its own animation | — |
| List row value | `ListItemTrailingText` rolls a new value in from above while the old one drops away, 0.55 of the text size, in 320, ease out quint (Telegram's `TextSettingsCell`). With `valueLoading` a bar of 48 by 6 breathes between 60% and full, 1000 each way, and cross-fades with the value in 150 (Telegram's loading value) | changed at once |
| Page control | with `pageOffset`, the current color moves to the next dot with the finger, as Telegram's `BottomPagesView` | changed when the page did |

- The release thresholds are in `closesOnRelease` (`foundation/gesture/Release.kt`). The times that shrink with the way
  left are `DistanceTween`: the time is fixed when the animation starts, as Telegram's are.
- Telegram's sheet scrim does not follow the drag, and neither does the library's. The haptic at the threshold is the
  library's own: Telegram has none there.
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
