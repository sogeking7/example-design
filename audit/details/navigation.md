# Audit: navigation and surfaces

Scope: BottomNavigation, Breadcrumbs, NavigationHeader, PageControl, Pagination, SideNavigation, Tabs, Sheet (with
FullScreenModal), Dialog, Drawer, Popover, Tooltip.

Paths:
- Code is in `kmp/base-ui/src/commonMain/kotlin/io/baseui/components/`, unless the path starts with `foundation/`, which is
  `kmp/base-ui/src/commonMain/kotlin/io/baseui/foundation/`.
- Docs are in `kmp/docs/components/`.
- Reference pages are in `reference/base.uber.com/`. "img xxxx" means `reference/base.uber.com/assets/xxxx.png`.

Figma counts only where `DesignTest.kt` or the "Figma file" section of `coverage.md` records a value. No value for Sheet,
FullScreenModal, Tooltip, SideNavigation or the navigation components in this scope is recorded there. Dialog, Drawer and
Popover are not in the file.

Confidence:
- **high**: the page text was searched thoroughly, and the value is not something a picture or a locked page would hold.
- **medium**: the value might be in an unlabeled picture, a closed demo or the Figma frame.

## CONTRADICTS (21)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| BottomNavigation: Wide starts at exactly 600 | `maxWidth >= 600`, measured on the bar's own width (BottomNavigation.kt:72). Doc: "from 600 wide" (bottom-navigation.md:104) | Narrow is "up to 600 wide"; use Wide "for screens wider than 600" (components-navigation-bottom-navigation-1413a0.md:116) | high (edge case only) |
| BottomNavigation: label stops growing at 130% | `LimitedTextSize` (BottomNavigation.kt:113, 115). Doc: "Grows to 130% of the text size, not further" (bottom-navigation.md:100) | The text-resizing page requires text that scales to 200%, with no clipping and no auto-resize. The Base type sheet is closed (design-language text-resizing page) | medium |
| BottomNavigation: TalkBack role | `Role.Tab` (BottomNavigation.kt:110). Doc quotes the site's TalkBack speech (bottom-navigation.md:126) | TalkBack spec: "Role: Button in RecyclerView". Only VoiceOver uses the Tab trait (components-navigation-bottom-navigation-1413a0.md, Accessibility tab) | high |
| NavigationHeader: large title wraps to 2 lines above 130% | `roomyLines()` (NavigationHeader.kt:189). Doc states it (navigation-header.md:120-121) | "The title of a navigation header will truncate after one line"; it "can not be modified to support more than one line"; changelog 3.19.24: "Truncates title at one line" (components-navigation-navigation-header-34a642.md) | high |
| PageControl: dot animation | Dot size and color both animate with `tween(timing200)` and Compose's default FastOutSlowIn easing (PageControl.kt:126-127). The doc does not mention it | Motion page: a color change is linear 200 ms; a scale or position change is acc/dec 500 ms (design-language motion page, timing page) | medium |
| PageControl: TalkBack role | `adjustable()` sets `progressBarRangeInfo` with `setProgress` (foundation/Adjustable.kt, used by PageControl.kt), so TalkBack treats it as a slider or seek control. Doc says "Tab" (page-control.md:116) | TalkBack: "Role: TabLayout with ViewPager", spoken "Page 1 of 3, Tab, …" (components-navigation-page-controls-717eef.md) | medium |
| Pagination: overflow loading state | One 280×36 placeholder (Pagination.kt:175; pagination.md:106) | img 3f4b05e6ae2d shows a separate placeholder per part, with "Next" still visible (components-navigation-pagination-60dee2.md) | medium |
| Pagination: the picked option in the open list | Outlined in `borderSelected` (pagination.md:104; DesignTest `theListOfPagesHangsFromItsSelect`) | img 88d47e4c186d shows the selected option with a gray fill and no outline | medium |
| Tabs: padding after the last tab | `contentPadding` is also added after the last tab (`2 * before`, Tabs.kt:137) | The site and the doc (tabs.md:151-152) say the last tab lines up with the end edge (components-navigation-tabs-2345e5.md) | low |
| Dialog: phone insets | Always 16 inside the safe area, so 16 below the status bar and 16 above the home indicator (Dialog.kt:156-157). Disclosed: "On phones the library always keeps 16 free…" (dialog.md:233) | iOS: the dialog "sits flush with the status bar or home indicator". Android: flush with the status bar, 16 above the soft buttons (components-feedback-status-dialog-775209.md:348-349, 376-387) | high (disclosed) |
| Dialog: TalkBack reading order | The X comes first (`traversalIndex = -1`), then top to bottom, so the artwork is read before the heading (Dialog.kt:227). Disclosed (dialog.md:270-271) | TalkBack spec order: 1 Dismiss, 2 heading, 3 image (components-feedback-status-dialog-775209.md:560-575) | high (disclosed) |
| Dialog: heading width when the X sits on artwork | The heading always keeps 64 at the end when there is an X (Dialog.kt:293), even when the X sits over the artwork. The doc says nothing | Spec img 3af2bd4c8845 and img da2c07ece789: with artwork the X is above the heading, and the heading runs to the side padding | medium |
| FullScreenModal: default name of the X | `closeLabel = BaseTheme.strings.close`, "Close" (Sheet.kt:526; full-screen-modal.md:157-158) | VoiceOver and TalkBack: "Cancel, Button". Immersive: "Tapping the cancel button, 'X'" (components-surfaces-modal-full-screen-81b842.md:103, 136-158) | medium |
| Drawer: no shadow | No `baseShadow` (Drawer.kt:71-78). Disclosed as a library value (drawer.md:81) | Elevation 2.0, "Selecting elevation for a new surface": a blocking overlay gets `shadow/high` plus the scrim; a non-blocking overlay gets `shadow/mid`. Elevation 1.0: shadows show elevated surfaces (design-language-elevation-elevation-2-0-5483ad.md:142-143; …-1-0-595594.md) | medium (disclosed) |
| Popover: a button is required | `primaryText` is a required parameter (Popover.kt:69; popover.md:88), so a popover can never have just the X | Specs table: "Pagination buttons — Required? No". Dismissal: "Close button (Close from content)" is one of the primary options (components-data-display-popover-752768.md:215-226, 315-322) | medium |
| Popover: fade with reduced motion | With reduced motion it fades in over 200 ms linear (foundation/AnchoredPopup.kt:134-138). The doc does not mention it | Motion page: reduced motion uses a 100 ms crossfade. The popover's own fade-in is 100 ms (img e1e0d559c019) | medium |
| Popover: reading order | The X is composed after the whole column and has no `traversalIndex` (Popover.kt:163-168), so it is most likely read after the buttons. The doc claims "heading, text, close button, step index, buttons" (popover.md:189) | Order: 1 Heading, 2 Content, 3 Close button, 4 Pagination indicators, 5 Pagination button (components-data-display-popover-752768.md:413-418) | medium (depends on Compose traversal) |
| Popover: non-modal tap outside | The popup is focusable with `dismissOnClickOutside`, so the first tap outside is swallowed: "The tap does not reach what is under the finger" (popover.md:175; foundation/AnchoredPopup.kt:98-99, 122) | A modal popover "blocks the background"; informational popovers are non-modal, meaning the background stays usable (components-data-display-popover-752768.md:162-170) | medium |
| Popover: text line limit | The description is always cut at 3 lines (Popover.kt:135; popover.md:134) | Text content: numberOfLines 2, maxNumberOfLines 3 (components-data-display-popover-752768.md:258-261) | low |
| Tooltip: background token | `backgroundInverseSecondary`, #282828 (Tooltip.kt:70; tooltip.md:131) | The spec picture labels it `backgroundInversePrimary` (img db26253c95a2), although the fill drawn in that picture looks like #282828. The button note names `InverseBackgroundTeriary` | medium |
| Tooltip: timer off whenever there is an X | Passing `closeLabel` stops the timeout (Tooltip.kt:80; tooltip.md:71: "`closeLabel` adds the X and turns the timer off") | An unprompted tooltip times out after 5–7 s and can also be closed by the X or by a tap. Use a Close button to dismiss an unprompted tooltip (components-data-display-tooltip-63fdd3.md:113-115, 189-194) | medium |

## UNSOURCED-UNDISCLOSED (44)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| BottomNavigation: Wide spacing | 12 between icon and label; 16 at both ends of the bar (8 row + 8 cell) (BottomNavigation.kt:78, 113; bottom-navigation.md:104-105) | The page and its spec images (2c5ce61e8428, 2ed00977e1f4, ad31cc722d80, d81d249a06ff, 0cdab2f47298, d17cc25f3ee6, c48dbfbaff7e) give no Wide spacing | medium |
| BottomNavigation: label rules | "One short word per label"; "Names of places, not actions" (bottom-navigation.md:87-88) | Only "short and concise" (components-navigation-bottom-navigation-1413a0.md:103). Nothing in the content pages | high |
| BottomNavigation: "More" screen | List rows, each with an icon and a chevron (bottom-navigation.md:70-71) | The text says only "More". Picture 78c873d626a8 was not viewed | medium |
| NavigationHeader: collapse crossfade | The large title fades out over scroll fraction 0–0.6, the bar title fades in over 0.6–1.0, and the heading semantics switch at 0.6 (NavigationHeader.kt:126, 137, 182; navigation-header.md:193) | The site says only that the header collapses on scroll and expands at the top (components-navigation-navigation-header-34a642.md) | high |
| NavigationHeader: collapsed title capped at 130% | `LimitedTextSize` on the bar title (NavigationHeader.kt:131). The doc does not say | The text-resizing page says text scales to 200%; the type sheet is closed | medium |
| NavigationHeader: iOS title keeps 8 from the actions | NavigationHeader.kt:161-162; navigation-header.md:173 | Pictures b4c1350b63dc, 25c6c61989d9 and others give 8 between trailing items and 16 for the title start, but no title-to-action minimum | medium |
| NavigationHeader: pressed highlight size | A circle of 44 on iOS and 48 on Android, the size of the bar target (NavigationHeader.kt:223; navigation-header.md:168) | Icon-only buttons are circles (button pages), but no 44 highlight is given | medium |
| NavigationHeader: content rules | "No full sentences, no period"; "Text action: one short word"; "Move the rest into a Menu" (navigation-header.md:124, 157-159) | Only sentence case and "as concise as possible" (components-navigation-navigation-header-34a642.md:139-143) | low |
| PageControl: pill shadow | `ShallowBelow` (PageControl.kt:91; page-control.md:97, "soft shadow") | Background protection: `backgroundPrimary` pill, pressed 8%. No shadow is named (components-navigation-page-controls-717eef.md, img 564985bfed9a) | medium |
| PageControl: outer dots with hidden pages on both sides | Only the outer dots shrink, to 6 (PageControl.kt:124-125; page-control.md:96) | Overflow sizes end 4 and mid 6 are given, but this combination is not | medium |
| PageControl: RTL | First page on the right (page-control.md:111) | Not on the page | low |
| Pagination: width steps | 5 cells on a phone, 7 from 432, 9 from 528 (Pagination.kt:80-81; pagination.md:68) | Up to 9 numbered pages, overflow from 10. No widths are given (components-navigation-pagination-60dee2.md) | medium |
| Pagination: ellipsis algorithm | "1 … 5 … 9"; a gap never hides a single page (Pagination.kt:286-297; pagination.md:68-69) | No "…" anywhere on the page, its pictures or its demos | high |
| Pagination: page list | Max height 280, then it scrolls; opens scrolled to page −2 (Pagination.kt:231; pagination.md:95) | Not given. Corners 12 and option height 48 are recorded in DesignTest | medium |
| Pagination: text style | `labelSmall` for numbers, total, Prev/Next and select (Pagination.kt:100, 143, 187, 215, 264) | The spec pictures carry no type labels | medium |
| Pagination: chevrons 16 | Pagination.kt:216, 263, 283; pagination.md:89 | Not labeled | medium |
| Pagination: CompactPagination capped at 130% | `LimitedTextSize` (Pagination.kt:179) | Text-resizing page: 200% | medium |
| Pagination: infinite scroll advice | A Spinner, or a "Load more" secondary button (pagination.md:26-27) | Not on the page | low |
| SideNavigation: every spec value | Height at least 48, 12 above and below, 16 at the end; text starts at 20/56/92; `labelMedium` in `contentSecondary`, active `contentPrimary`; marker 4 wide in `borderSelected`; active fill `backgroundTertiary` (SideNavigation.kt:63-75; side-navigation.md:74-80). Doc line 8 claims "The values under Specs come from Uber's Figma file" | None of them is in DesignTest or coverage.md. Only frame 21154-261467 is listed. The site page is usage only (components-navigation-side-navigation-917574.md) | medium |
| Tabs: highlight motion | 200 ms with `easeOutCurve` (0.2, 0.8, 0.4, 1), animating x and width (Tabs.kt:92; tabs.md:149, "(200 ms)") | The site says only that it animates. Motion page: position change is acc/dec 500 (components-navigation-tabs-2345e5.md; video transcript has no timing) | high |
| Tabs: reduced motion | The highlight jumps, without a fade (Tabs.kt:92) | Motion page: a 100 ms crossfade | medium |
| Tabs: auto-scroll | 200 ms with the default easing (Tabs.kt:105) | Not given | medium |
| Tabs: dot badge | 3 after the label, raised by 4 (Tabs.kt:148-153; tabs.md:134) | Badge small 20 + 8 is given; the dot is not | medium |
| Sheet: swipe-to-dismiss | A swipe below the lowest height closes the sheet (`Hidden` anchor, Sheet.kt:305; sheet.md:209) | The sheet dismissal list has the X, the primary button, Cancel, ESC and the overlay. Swipes only change height (components-surfaces-sheet-033e0d.md:108-125). Only Dialog and the stacked FullScreenModal list a swipe down | high |
| Back gesture closes surfaces | `ModalHost` maps back to `onDismissRequest`: Sheet (sheet.md:209), Dialog (dialog.md:131-132, 254), Popover (popover.md:88, 175), Drawer (drawer.md:89). Without an overlay, back goes to the screen behind (sheet.md:212, dialog.md:252-253) | No surface page names the Android back gesture. Dialog, sheet and popover list ESC (keyboard or screen-reader gesture) as a supplemental dismiss. The Modality page says nothing (patterns-patterns-modality-729bdf.md) | medium |
| Sheet / FullScreenModal: return after a refused dismiss | Waits 200 ms, then animates back (Sheet.kt:315-318). Docs say only "comes back after a swipe" (sheet.md:101-102; full-screen-modal.md:98-99) | Not on either page | high |
| Sheet: header actions capped at 2/5 | Each action is measured at no more than 2/5 of the width (Sheet.kt:474) | Header buttons 8 from the edge (img f252ad6383d4); no width limit | medium |
| Sheet: grabber | 48×4 bar, 8 from the top, fully round; adds 12 above the header (Sheet.kt:364, 438; sheet.md:187) | Only the 48-high target "shifted down" is labeled (img 4be7bd817701). The bar size and offsets are unlabeled in img 8e39d8e639a3 | medium |
| Sheet: Collapsed is 20% | `fraction(0.2f)` (Sheet.kt:126; sheet.md:129) | Range 10–30% (img 8e39d8e639a3) | low |
| Sheet: grabber percent thresholds | "Minimized" up to 30%, "Half screen" below 80%, otherwise "Full screen" (Sheet.kt:419; sheet.md:227) | Derived from the detent ranges; the site lists only the value names | low |
| FullScreenModal stacked: gap at the top | 10 below the status bar (Sheet.kt:138; full-screen-modal.md:142) | Not labeled. img 76bd8028370a measures about 11 | medium |
| FullScreenModal: header title | `labelLarge`, 64 at each side, capped at 130% (`LimitedTextSize`) (Sheet.kt:584-589) | The spec picture labels only 52, 44 and 8 (img 76bd8028370a). Text-resizing page: 200% | medium |
| FullScreenModal immersive: header height | 48 on iOS as well (Sheet.kt:582; full-screen-modal.md:138) | The site gives only the stacked iOS header (52 with a 44 target). The navigation header page gives 44 for the iOS bar | medium |
| Dialog: loading disables the dismiss button | The X, overlay and back still work (Dialog.kt:202; dialog.md:133-134) | No loading state on the dialog page | high |
| Dialog: accessory gap | 8 between the accessory and the buttons (Dialog.kt:205; dialog.md:147) | Accessory view is named in the screen-reader spec; no spacing given (spec pictures 3af2bd4c8845, da2c07ece789, 6ce4c0e15b2a, e419571f90be) | medium |
| Dialog: description plus own content | Both are allowed; content starts 16 below a description (Dialog.kt:299-309; dialog.md:234) | The content container is the paragraph or a custom instance (img 2988150ed13f: "swap this instance") | medium |
| Dialog: reduced motion | No shake; height changes jump (Dialog.kt:168, 250; dialog.md:265) | Motion page: reduced motion uses a 100 ms crossfade. Shake has no reduced-motion rule | medium |
| Dialog: X on wide screens without artwork | 16 from the top (Dialog.kt:226; dialog.md:231) | Wide spec (img e419571f90be) shows only the case with artwork. Narrow without artwork is 18 (img 6ce4c0e15b2a) | low |
| Dialog: corner placement | KDoc limits corners to "a dialog that is not modal" (Dialog.kt:101) | Corner placements are supported, with no modality condition (components-feedback-status-dialog-775209.md:393-394) | low |
| Drawer: motion and dismissal | Slides in 400 ms (0.23, 1, 0.32, 1) and out 400 ms (0.86, 0, 0.07, 1), the sheet curves; fades with reduced motion; overlay tap, back and X close it (Drawer.kt:68-69; drawer.md:88-90, not labeled as library values; only the Specs table is) | Drawer page has usage only (components-data-display-drawer-43156e.md). Motion page for position: enter decelerate 500, exit accelerate 400 | medium |
| Popover: gap to the element | 4 (Popover.kt:103; popover.md:145) | Popover page gives no distance; 4 comes from the Tooltip page | medium |
| Popover: close button position | A 48 target flush in the top-end corner; the heading keeps 32 clear (Popover.kt:124, 163-167; popover.md:99) | img c533b20a8c6e shows the X inset from the corner (its center is about 37 from both edges at 343 wide) | medium |
| Tooltip: minimum of the width cap | `coerceAtLeast(160.dp)` (Tooltip.kt:89) | 50% of the screen minus gutters (components-data-display-tooltip-63fdd3.md:295, 303) | low |
| Tooltip: longer timeout for accessibility settings | `calculateRecommendedTimeoutMillis` (Tooltip.kt:81; tooltip.md:146) | Not on the page | low |

## UNSOURCED-DISCLOSED (12)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Breadcrumbs: screen reader | Current page has selected semantics (Breadcrumbs.kt:54; breadcrumbs.md:83-84, "Base gives no screen reader text… In the library") | None on the page | high |
| NavigationHeader: only the visible title is read | navigation-header.md:204-205 | None | high |
| Pagination: screen reader, and Prev/Next always shown | pagination.md:70, 118 | None | high |
| SideNavigation: roles and minimum width | Role Tab, selected, selectable group (SideNavigation.kt:65; side-navigation.md:8, 86-87). "A fixed column… needs 600" (side-navigation.md:67) | None | high |
| Tabs: active tab scrolled to the middle | tabs.md:152 | The site gives intrinsic scrolling only | high |
| Sheet: width cap | 640 (Sheet.kt:327; sheet.md:180) | Side sheets for wide screens are "not yet supported" | high |
| Dialog: wide-screen details | Square artwork 16 from the top and 24 from the start (dialog.md:225). Buttons 8 apart (dialog.md:229). Height-change fades not done (dialog.md:262) | Not given | high |
| FullScreenModal: motion and extra dismissals | Slides 400 ms with the sheet curves (full-screen-modal.md:145). Immersive closes with back (:149). Stacked closes on an overlay tap (:150-151). Title cut after one line (:132) | Stacked dismissal is swipe or button only. Immersive is the final action or the X (components-surfaces-modal-full-screen-81b842.md:93-103) | high |
| Drawer: all measurements | Width 400, padding 32, End by default, tertiary X of 48 in the corner, no corners (Drawer.kt:56-58, 80-88; drawer.md:74-82) | "Base gives no measurements" is true (components-data-display-drawer-43156e.md) | high |
| Popover: sizing and placement | Width 343 (Popover.kt:112; popover.md:148). Max height half the screen, scrolls (Popover.kt:113; popover.md:149). Pointer always centered (popover.md:145). Flips side, keeps 16 (popover.md:176). Next step opens at once (popover.md:180-181) | The site has leading, center and trailing pointers, a max height of half the screen minus the safe area, and a 200 ms gap between steps (img d69fdeeb640d) | high |
| Tooltip: library choices | Pointer always centered (tooltip.md:135-136). Flips side (tooltip.md:142). With an X only the X reacts (tooltip.md:143). Announces the text when it appears (Tooltip.kt:78, 112; tooltip.md:154) | The site's unprompted tooltip closes on a tap anywhere; there is no announcement rule | high |
| Sheet: TalkBack names and hint | Differences from the site, disclosed (sheet.md:226-229) | Site TalkBack values: Half screen / Expanded / Collapsed, with a hint | high |

## EXTRA (4)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| BottomNavigation `selectedIcon` | Parameter. Disclosed: "Base uses the same one in both states, so leave it out" (bottom-navigation.md:60) | Same icon in both states | high |
| NavigationHeader disabled text action | `HeaderTextAction(enabled = false)` uses `contentStateDisabled` (NavigationHeader.kt:253, 272; navigation-header.md:95-96). Not disclosed | No disabled header action on the page | high |
| PageControl `maxDots` | Parameter, with `require(maxDots >= 5)` (PageControl.kt:59, 71, 74; page-control.md:96). Not disclosed | 5 dots recommended; more than 10 pages needs another pattern. There is no setting | high |
| Tabs disabled tab | Disclosed (tabs.md:142) | No disabled tab on the page | high |

## Not counted (they trace to a source or are only weakly unsourced)

- **Popover values measured from unlabeled pictures (img 2ca75b5abf88, c533b20a8c6e and others).** They match when measured,
  but nothing in the text or the pictures labels them:
  - padding 16, corners 12, pointer 16×8
  - heading-to-text 4, text-to-content 8, content-to-buttons 16, artwork-to-heading 16, buttons 8 apart
  - text `paragraphMedium` in `contentPrimary`; step index `paragraphSmall` in `contentTertiary`

  Treat them as medium if the owner wants labeled sources only. The heading style (`headingXSmall`, `contentPrimary`), the
  small rectangular buttons and ShallowBelow (Elevation 1.0) are sourced.
- **The 20 icon in `HeaderIcon`, `FloatingHeaderButton` and the Dialog/Popover X** traces to Button Medium artwork 20
  (button.md:175; dialog picture "Button circle medium").
  - Internal inconsistency outside scope: floating-action-button.md:112 says FloatingHeaderButton has "icon 24".
- **FloatingHeaderTextAction minimum width 72** comes from Button Medium's smallest width (DesignTest).
- **Dialog values sourced from spec pictures.** Pictures: 3af2bd4c8845, da2c07ece789, 6ce4c0e15b2a, e419571f90be, 5db58bd6ca07.
  - padding 16/24; 24 to the heading, 8 to the content, 16/24 to the buttons, buttons 8 apart
  - X: 48 at 60% `backgroundPrimary`, 8/18 and 8/16 on phones, 12/16 on wide screens
  - radius 16, ShallowBelow, `headingMedium` and `paragraphLarge`
  - Motion, shake and sizes come from the page text.
  - The button-dock shadow when content scrolls comes from components-action-button-dock-46ed03.md:80-86 and the Elevation 1.0
    "Overflow button dock".
- **Sheet header heights 48/64/72, 8/4/12 paddings, `headingXSmall` and `paragraphMedium`, 2-high divider or progress, and
  ShallowAbove** come from img f252ad6383d4, 923236bab9cb and 7bfa966e93fd, and Elevation 1.0 "Sheet header".
- **Dark theme: no shadow and a lighter surface.** Elevation 1.0 ("Shadows are only supported in light mode") plus the
  Elevation 2.0 Dark Elevated theme.
- **Tooltip padding 16, radius 8, 4 to the element, 16 to the screen edges, DeepBelow, `labelSmall`, 48 button area,
  pressed circle 36, and a 200 in / 100 out fade** come from img 9351c13d5cfd, 29d95a2f6a57 and cd67662f3b7c, the page text,
  and the motion page's opacity pattern.
- **navigation-header.md:125 "MUST keep the final action of a flow out of the header"** is sourced by
  components-surfaces-modal-full-screen-81b842.md:74-83.
- **Calibration item (BaseIndication):** no doc in this scope restates the spread or the timings. They only point to
  patterns/states.md for "black 8%".

## Reference files checked

- **Navigation pages:**
  - components-navigation-bottom-navigation-1413a0.md, images 2c5ce61e8428, 2ed00977e1f4, ad31cc722d80, d81d249a06ff,
    0cdab2f47298, d17cc25f3ee6, c48dbfbaff7e
  - components-navigation-breadcrumbs-335df2.md, images cfaac66d7b8d, e9d9ae2a67ed, a9c30402b763, 464f16da5ed3
  - components-navigation-navigation-header-34a642.md, images b4c1350b63dc, 25c6c61989d9, 5ba634a61a9e, f218e4952e24,
    10e9ca4162d5, 618d553efd2e, 3d714518b389
  - components-navigation-page-controls-717eef.md, images 347084b670b7, c575c4c90189, 564985bfed9a, ad9a3592bb97,
    e34b9fe5d198
  - components-navigation-pagination-60dee2.md, images ba668209c7cc, bdc08264232c, eab0e3a15061, b38d764269ad,
    e8af5f1c09fc, 88d47e4c186d, 8fddf6b4ce1f, 3f4b05e6ae2d
  - components-navigation-side-navigation-917574.md
  - components-navigation-tabs-2345e5.md, images 47ad9629e957, 0d94e24f7a9f, b8a553298bf3, fa756664f301, dc0968f1abd5
- **Surface pages:**
  - components-surfaces-sheet-033e0d.md, images f252ad6383d4, 923236bab9cb, 7bfa966e93fd, 8e39d8e639a3, 4be7bd817701,
    835e30420d3d
  - components-surfaces-modal-full-screen-81b842.md, images 76bd8028370a, 824952f1297c
  - components-feedback-status-dialog-775209.md, images 3af2bd4c8845, da2c07ece789, 6ce4c0e15b2a, e419571f90be,
    5db58bd6ca07, 2988150ed13f, 94ce35be16f8
  - components-data-display-drawer-43156e.md
  - components-data-display-popover-752768.md, images 2ca75b5abf88, c533b20a8c6e, e1e0d559c019, d69fdeeb640d
  - components-data-display-tooltip-63fdd3.md, images 9351c13d5cfd, 29d95a2f6a57, db26253c95a2, cd67662f3b7c
- **Patterns and foundations:**
  - components-action-button-dock-46ed03.md
  - patterns-patterns-modality-729bdf.md
  - design-language-elevation-elevation-1-0-595594.md and design-language-elevation-elevation-2-0-5483ad.md
  - the motion, timing and transitions pages
  - the states, corner radius 1.0, text-resizing and link pages
- **Library files:**
  - kmp/docs/coverage.md (the Figma file and Locked pages sections)
  - kmp/base-ui/src/commonTest/kotlin/io/baseui/DesignTest.kt
  - foundation/ModalHost.kt, foundation/AnchoredPopup.kt, foundation/LargeText.kt, foundation/Adjustable.kt
  - theme/BaseElevation.kt, theme/BaseColors.kt
