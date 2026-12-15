# Floating navigation

`FloatingNavigation` holds the main tabs of an app in a bar that floats over the content, rounded, with
Telegram's shadow and fade. It is the owner's decision of 2026-12-14, beyond Base: the motion and the logic are those of
Telegram for Android's main tabs (`MainTabsLayout`, `GlassTabView`), and the colors, type and spacing are the
library's tokens. Base's own bar stays `BottomNavigation`.

## Tokens

| Part | Token |
|---|---|
| Bar | `backgroundPrimary`, round, Telegram's shadow (see Shadow below), 8 (`scale300`) from the edges, 4 (`scale100`) inside |
| Tab | 48 high (`scale1200`), icon 24 (`scale800`), label `labelXSmall` |
| Picked tab | icon and label `contentAccent`, label bold, pill `contentAccent` at 9% |
| Other tabs | `contentPrimary` |
| Count | `backgroundAccent`, or `backgroundNegative` for an error, text `contentOnColor`, 16 high (`scale600`), in a ring of `backgroundPrimary` |

## On iOS: UIKit's own bar

The owner's decision of 2026-12-14: on iOS, `FloatingNavigation` shows UIKit's `UITabBar`, from iOS 26 the floating
Liquid Glass bar, with its own selection, press, motion and badges. Android keeps the library's bar described below.

- The tabs keep the library's colors: `contentPrimary` picked, `contentTertiary` not. Counts are UIKit badges in
  `contentAccent`, or `contentNegative` for `counterError`; `counterDescription` is read by VoiceOver.
- The icons are the items' vectors, drawn at UIKit's 25 pt and tinted by the bar.
- A tap still only calls `onSelect`: the picked tab changes once `selected` does. A tap on the open tab calls `onReselect`.
- Not on iOS: an item's own `onLongClick`, the press and slide across the tabs, `pagePosition`, and Telegram's motion.

## Motion and logic, from Telegram

- **Pick:** the pill grows from 60% of its size and fades in over 320, decelerating; the colors and the filled icon cross
  over the same time. A tap during it is never held back.
- **Reselect:** a tap on the open tab calls `onReselect`, where Telegram scrolls that screen to the top.
- **Slide:** a press held for three quarters of the system's long press buzzes (long press), and the bar grows 1.9% toward
  the finger in 380, ease out quint. One pill leaves the picked tab for the finger on a spring (stiffness 1500, damping
  0.75) and follows it, as wide as the tabs under it. The tab under the finger is picked when the slide starts and when
  the finger lifts; the pill springs onto it and the tabs draw their own pills again 450 later. Moving does not cancel
  the long press.
- **Own menus:** a tab with `onLongClick` opens it on a long press instead and takes no part in the slide, as Telegram's
  chats tab opens its folders.
- **Fit:** the labels get 16 around each; when they do not fit, 8; then 4 with the labels at 10. Tabs that fit an equal
  share split what is left; the others are as wide as their label. At most 336 wide, Telegram's 328 and its inset.
- **Count:** pops in and out over 380, ease out quint, rolls when it changes, and blends to the negative color for an
  error in the same time.
- **Touch:** one finger at a time and the click sound, as everywhere in the library.

Not copied: Telegram's animated icons (its own Lottie files), the glass blur behind its bar, and its tabs that appear and
disappear (70% scale with a fade).

## Colors (the owner, 2026-12-14)

- A tab not picked is gray, `contentTertiary`; the picked one `contentPrimary`. No accent: Telegram's own tabs go from
  near black to its blue, the library keeps its neutral tokens. The pill behind the picked tab is `contentPrimary` at 9%.
- The colors change as Telegram's do: blended channel by channel in sRGB (`ColorUtils.blendARGB`), over the pick's 320,
  decelerating. Compose's `lerp` of colors goes through Oklab and took another path between the two.
- The label is Medium, ExtraBold once picked, switching at once, as Telegram's.
- The count keeps the accent, as Telegram's keeps its blue, and turns red the same way for an error.

## Pages behind the tabs: FloatingTabsPager

- **A tap on a tab** slides straight to its page, as Telegram's main tabs (`MainTabsActivity` on `ViewPagerFixed`): the
  old page out and the new one in across the full width, 320, quintic ease out. The pages between are never shown. A tap
  while the pages still move ends that move on its page and slides on from there. With reduced motion the page shows at
  once.
- **No swipe:** a finger does not move the pages, the owner's decision of 2026-12-14. Telegram's pages follow the finger.
- **Pages are kept built**, as UIKit's tab bar controller keeps each tab once it made it, so a switch never builds a
  page in the frames of its slide. Measured in the ushu app on a 120 Hz Android phone, building the order list on each
  switch took 1 to 6 frames of 14 to 44 ms; kept built, switches after the first dropped none.
  - A page stays composed once built, for as long as the pager is. Off screen it is measured but not placed: it draws
    nothing and takes no touches. Its state, its scroll for example, stays as it was.
  - A hidden page gets its own `LocalLifecycleOwner`, stopped at CREATED, so `LifecycleResumeEffect`,
    `collectAsStateWithLifecycle` and polling in it stop until it shows again. On screen, also while it slides, it follows
    the pager's lifecycle. It is destroyed when it leaves the composition.
  - With `prebuild = true` (the default), once the pager has rested 1.5 s, the pages not built yet are built one at a
    time, two frames apart, so even a first visit costs nothing. Pass `false` for pages too heavy to keep before they
    are visited.
  - A page tapped before it is built is built first and gets two frames of its own; then its slide starts.
  - The 1.5 s and the two frames are the library's own: neither Base nor Telegram gives them.

```kotlin no-check
var tab by remember { mutableIntStateOf(0) }
FloatingTabsPager(selected = tab, onSelect = { tab = it }, pageCount = 4) { page -> Page(page) }
```

The tab bar animates its pick over the same 320 as the pages slide (see Pick above).

## Shadow (the owner, 2026-12-14)

The bar's shadow and rim are Telegram's main tabs glass (`BlurredBackgroundProviderImpl.mainTabs`), in place of Base's
shallow shadow:

- **Shadow:** 2.667 blur, 0.85 down, black at 0x20 (12.5%); in a dark theme a faint white glow at 0x04.
- **Rim:** 0.4 wide, from black at 0x11 at the top to 0x20 at the bottom; in a dark theme white at 0x06 to 0x11.
- **Fade (the owner, 2026-12-15):** behind the bar the page dissolves into its own color, over the whole width and down to
  the edge of the screen: from 0 through 34% and 62% to 81% over the first 60, then 81%. Telegram's `fadeView` of
  `MainTabsActivity`. MUST pass the page's background as `fadeColor` when it is not `backgroundPrimary`;
  `Color.Transparent` turns the fade off. Not on iOS, where UIKit draws the bar.
- **Not copied:** on its profile tab Telegram takes the fade away on phones that use gestures; ours keeps it on every tab.
- **Not copied:** Telegram's bar is frosted glass, blurring the page behind it at 76% of its color. Ours stays the solid
  `backgroundPrimary`.
