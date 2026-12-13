# Floating navigation

`FloatingNavigation` holds the main tabs of an app in a bar that floats over the content, rounded, with the library's
shadow `ShallowBelow`. It is the owner's decision of 2026-12-14, beyond Base: the motion and the logic are those of
Telegram for Android's main tabs (`MainTabsLayout`, `GlassTabView`), and the colors, type, spacing and shadow are the
library's tokens. Base's own bar stays `BottomNavigation`.

## Tokens

| Part | Token |
|---|---|
| Bar | `backgroundPrimary`, round, `BaseElevation.ShallowBelow`, 8 (`scale300`) from the edges, 4 (`scale100`) inside |
| Tab | 48 high (`scale1200`), icon 24 (`scale800`), label `labelXSmall` |
| Picked tab | icon and label `contentAccent`, label bold, pill `contentAccent` at 9% |
| Other tabs | `contentPrimary` |
| Count | `backgroundAccent`, or `backgroundNegative` for an error, text `contentOnColor`, 16 high (`scale600`), in a ring of `backgroundPrimary` |

## Motion and logic, from Telegram

- **Pick:** the pill grows from 60% of its size and fades in over 320, decelerating; the colors cross over the same time.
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
