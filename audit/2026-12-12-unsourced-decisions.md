# Decisions in the kmp library that Base does not back

Audit of 2026-12-12. It lists every place where the library (code in `kmp/base-ui/src/commonMain`, docs in `kmp/docs`) does
or says something that neither the saved site (`reference/base.uber.com`) nor the Figma values recorded in `DesignTest.kt`
and `kmp/docs/coverage.md` give.

How it was made: seven agents compared one area each, line by line. A second agent then checked every finding and tried to
prove it wrong: it searched the whole saved site, measured the spec pictures and read the "Date time Pickers" video. 82
first-pass findings fell that way and are left out. What is below survived the check: "CONFIRMED" holds as written,
"PARTLY" holds only for the part the row names, "RECLASSIFY" moved to another group.

## Fixes of 2026-12-12

All 106 places in the groups "Goes against Base, and the docs don't say so" were handled the same day. A backup of `kmp/` from
before the fixes is `audit/backup-kmp-before-fixes-2026-12-12.tar.gz`.

| Outcome | Count | Meaning |
|---|---|---|
| Fixed | 85 | Code and docs now do what Base gives |
| Documented | 16 | Base contradicts itself. The doc names both sides and which one the library follows, by the order in `coverage.md` |
| Not fixed | 5 | A fix would need a value Base does not give. The doc now says what Base says and that the library does not do it |

Checked: `:base-ui:jvmTest` (95 tests pass, except a new shadow test of the iPhone toast session that waits for that session's
own change to Slider and Switch), `:base-ui:compileKotlinIosSimulatorArm64`, `:base-ui:compileAndroidMain`,
`:catalog:shared:compileKotlinJvm`, `tools/check_docs.py`. Not run: the touch suites on an emulator and a simulator, and the
catalog on a phone.

### Outcome of each place

| Area | Fixed | Documented | Not fixed |
|---|---|---|---|
| Foundations | C1 dark pressed layer white 20%, C2 no shrinking text, C3 no 130% cap, C5 reorder words | C4 Lime, C6 dialog swipe down, E2 dark elevated theme is 2.0 | |
| Actions | C2, C3 "accept", C4, C5, C7, C8, C9, C15, C18, C19, C20, C22, C23, C24, C26 | C14, C21 | C6 icon button curve |
| Inputs | 1a-02, 1a-06, 1a-07, 1a-10, 1a-11, 1a-12, 1a-13, 1a-14, 1a-15, CB-02, CB-03, CB-04 | 1a-01, 1a-04, 1a-08 | |
| Lists | C2, C10, C11, C12, C16, C17, C18, U6, U14, U16, U35, U36, U37, U58 | C1, C6, C14, C15 | C4 table columns, C7 tag icon, C8 tag cross target |
| Navigation | C2, C3, C5, C6, C7, C9, C12, C13, C15, C16, C17, C19, C21, U20, U42 | C4, C8, C20 | U35 dialog accessory gap |
| Feedback | C1, C4, C5, C6, C7, C10, C11, C12, C13, C14, C15, C16, U8, U26, U36, E4 | | |
| Content | C1, C3, C4, C5, C7, C8, C9, C10, U18 | C2 | |

Two decisions went back to the Figma file, which settles a conflict inside the site (`coverage.md`, step 2):

- Tooltip fill (navigation C20): the file binds `backgroundInverseSecondary`, as the picture draws. The library keeps it.
- Selected secondary gray tag (lists C6): the file uses `gray600`, as the pictures draw. The library keeps it.

### Choices made while fixing that no source gives

- Large text: labels that wrap get a second line above 130% and are cut after it (`roomyLines`). Base says to wrap but gives
  no limit. Now in the KDoc of `roomyLines` and in `text-resizing.md`.
- `IconButton` growth curve stays the library's own; Base gives only an iOS example. Now said in the docs.
- Tag with both `onClick` and `onDismiss`: one element, with "delete" as a custom action. The cross is not read on its own.
- Timed button: on Android the spoken time changes at the library's 30/10/5 steps; on iOS it is the real time.
- Country list of the phone field: 400 x 400 as in Base Web, made smaller to fit the room above or below the field.
- Pinwheel: when the wheels do not fit, narrow wheels keep their width and the others share the rest. Rows grow to the
  tallest wrapped value.
- Draggable list: rows make room in 500 accelerate/decelerate and the row lands in 500 decelerate, from the Timing page.
  With reduced motion both are a 100 ms fade.
- Progress steps: content opens and closes in 500 accelerate/decelerate (the Timing page's default), anchored at the top.
- Sizes measured from unlabeled pictures: the error triangle of progress steps (16), the round dots of a comparison line
  (3 every 6), the gap of 34 to the popover X, the waterfall colors 49CB80 and F25138 (two pictures of three).
- Popover: `descriptionMaxLines` (default 2, at most 3) and an optional primary button are new API.
- `DateTimeStrings.monthDay` is new public API, for "May 10 – May 16, 2026".
- File upload: with two error actions, the end padding is 16 to the touch target, from the same labeled picture.

### Found while fixing, not fixed

- `Radio` and the counter `Stepper` have rounded focus rings. Base's pictures may show square or other corners, as for the
  checkbox. The counter `Stepper` also cuts its value instead of wrapping.
- `SystemBanner` uses `contentPrimary` on a warning. Base's system banner page labels no text color.
- `Select` still names its remove actions "Remove <option>", not Base's "delete".
- `AnchoredPopup` does not keep a popup on screen when it fits neither above nor below.
- `PinCode.kt` has an unused import.

## Marking of 2026-12-12

The 226 places in the groups "Not in Base, and not marked as the library's choice" were handled after the fixes. The rule for
marking is now in `kmp/docs/coverage.md`, "Figma file": "the library's own" next to a value, "(the library's own rule)" after
a rule, "(from Base Web)" for a value from Base Web. The docs had no such mark before; they now have 254.

- Marked or reworded: about 210. Rules that turned Base's "should" or "avoid" into MUST were brought back to Base's strength.
- Already resolved by the fixes above: about 10.
- Sourced after all: a few. For example, the ring of 2 around a badge dot is in a picture, and "one overlay at a time" is on
  the Elevation 2.0 page.
- Code was not changed in this pass, only KDoc.

Checked: `tools/check_docs.py` (98 guides, 0 problems), `:base-ui:jvmTest` (all pass except a new shadow cache test of the
iPhone toast session, which is still working on it), iOS and Android compile.

### Goes against Base, found while marking: for the owner to decide

| Where | The library | Base |
|---|---|---|
| `Button` default kind | `Primary` | "Secondary buttons handle most actions. Use them whenever possible" (button 756216:107) |
| Loading `Button` | read as disabled and leaves keyboard focus | 2.0: stays focusable, read "[Label], Loading, button" (03fd89:190-194) |
| `Banner` button colors | keep the status color | follow the background token (banner 199f68:147-148) |
| `loaded()` transition | old content fades out over 100 while the new fades in | "Don't fade up incoming elements on top of elements that are fading out" (motion 116184:89-95) |
| Tags in a `Select` | always `Small` | grow with the field: Large in a 56 field, XSmall in a 36 field (pictures 019f3fb9c89b, eb562da5318e) |
| `Tag` Medium and Large | corner radius 8 | 4 for tags (corner radius 1.0, 652959:28) |
| `Accordion` content | 8 below the header | starts right below it (picture 141999a5c97c) |
| `Badge` on a brand color | ring inside the dot | ring outside the dot (picture 6c50505d4004) |
| `SegmentedControl` with icons | icon 20, track 52 | icon 16, track 58 (pictures 2f660a8c4a52, c01c598dd777) |
| Focus rings of `Stepper`, `StarRating`, `Radio` | pill or rounded | square or small corners in the pictures (7766efde1d62, ccda70181487) |
| `Switch` with a label | text after the switch | text first, switch at the end (picture a7b8db27fc75) |
| `Pinwheel` snapping | Compose's fling | Decelerate for snapping (timing 77fcaf:30); the page also says "like the iOS pinwheel" |

Also seen: the swipe thresholds of a snackbar are in pixels (60, 800 per second), so the distance changes with the screen.
A selected and disabled list row has a border of 3, while the Figma record gives a selected, disabled tile 2.

## Fixes of the marking findings, 2026-12-12

The 12 places that the marking pass found against Base, fixed after checking each against Base's pictures:

| Where | Now | Source |
|---|---|---|
| `Button` default kind | `Secondary`; main actions in samples, catalog, `ButtonDock` and `Popover` pass `Primary` | button 756216:113, 2.0 03fd89:107 |
| Loading `Button` | stays enabled and focusable, read "[label], Loading, button"; taps and the press layer wait | 2.0 03fd89 |
| `Banner` button | new `actionColor` for a banner with a background of its own; without it the status hue stays (the library's own fallback) | banner 199f68:147-148, :178 |
| `loaded()` | the old content goes at once, the new fades in over 500 with no delay; nothing fades in over something fading out | placeholder 48ea86:50-54, motion 116184:89-95 |
| Tags in `MultiSelect` | follow the field: `XSmall` in `Small`, `Medium` in `Medium` (the library's own), `Large` in `Large`, 8 above and below | pictures 019f3fb9c89b, eb562da5318e |
| `Tag` corners | 4 at every size | corner radius 1.0, 652959:28 |
| `Accordion` content | starts right below the header | picture 141999a5c97c |
| `Badge` `OnBrand` | ring of 2 outside the dot of 8, 12 across | picture 6c50505d4004 |
| `SegmentedControl` icons | 16 above a label and alone; with the icon on top the control is 58 | pictures 2f660a8c4a52, c01c598dd777 |
| Focus rings | `Stepper` corners 8, `StarRating`, labelled `Radio` and labelled `Switch` square | pictures 7766efde1d62, ccda70181487, 971ca8795b79, a7b8db27fc75 |
| `Switch` with a label | the label first, the switch at the end of a full-width row | pictures 1865074f6d0c, a7b8db27fc75 |
| Pinwheel | the throw follows the platform; coming to rest, also after a tap on a row, uses Decelerate 500 | timing 77fcaf:30, time picker 96a4c2:86 |

Also: the snackbar swipe thresholds are now 60 dp and 800 dp a second, not pixels.

New tests: `DesignTest.tagsInAMultiSelectFitTheField`, `DesignTest.theLabelOfASwitchComesFirst`, and the loading button stays
enabled in `ComponentTest.buttonIgnoresTapsWhileDisabledOrLoading`. All 99 JVM tests pass; iOS, Android and the catalog compile;
`tools/check_docs.py` has 0 problems. The catalog screenshots were checked for buttons, switches, Select, the segmented
control and badges. Not run: touch tests on a phone or simulator.

Left as is: a selected and disabled list row has a border of 3, while the Figma record gives a selected, disabled tile 2. Base
draws no such row, so the 3 stays marked as the library's own.

## Totals

| Area | Goes against Base, and the docs don't say so | Not in Base, and not marked as the library's choice | The docs say something the code doesn't do | Extra features Base doesn't have | Goes against Base or isn't in it, but the docs already say so | Dropped as wrong |
|---|---|---|---|---|---|---|
| Foundations, theme and shared behavior | 7 | 20 | 0 | 2 | 0 | 2 |
| Buttons, links, tiles, cards, text | 18 | 28 | 0 | 5 | 7 | 8 |
| Inputs and controls | 15 | 61 | 5 | 5 | 9 | 28 |
| Lists, tables, tags, dates and time | 21 | 33 | 0 | 4 | 10 | 24 |
| Navigation and surfaces | 19 | 34 | 0 | 2 | 6 | 9 |
| Feedback, progress and charts | 16 | 32 | 0 | 4 | 6 | 4 |
| Content and accessibility docs | 10 | 18 | 2 | 0 | 0 | 7 |
| **All** | **106** | **226** | **7** | **22** | **38** | **82** |

## The patterns behind most of them

1. **Press feedback.** Base says only that the pressed layer starts where the finger is, black 8% on light and white 20% on dark.
   The library made up the rest: a circle that spreads in 200 ms (decelerate), fades in 100 ms after release, only fades with
   reduced motion (`foundation/BaseIndication.kt`, `docs/patterns/states.md:17`). Dark components use white **15%**, not 20%
   (`theme/BaseColors.kt:533`, `docs/foundations/color.md:192`, `docs/components/card.md`). New since the audit: pressed
   colors on links, page numbers and calendar days now stay at least 200 ms (`foundation/Pressed.kt`). Base has no such rule.
2. **Large text.** Three library rules go against Base's Text resizing page (200%, no clipping, "Don't use auto resize"):
   labels get a second line only above 130% (`foundation/LargeText.kt:23`); text stops growing at 130% in six components
   (bottom navigation, segmented control, sliding button, compact pagination, small navigation header title, sheet);
   `DurationPicker` shrinks its text to fit, which the library's own `text-resizing.md:17` also forbids.
3. **Motion values that Base does not give**, or that go against its motion pages: the tab highlight moves in 200 ms ease-out
   (Base: 500, accelerate/decelerate, for position), the segmented control tile, the draggable list (a curve that is not one
   of Base's five, and a drop with no animation), progress steps (Compose's default spring), page control dots, the PIN
   cursor blink (500; Figma 300), snackbars that enter on top of the one leaving.
4. **Screen reader words and roles** that differ from Base's own scripts: the draggable list hint, "Not checked" instead of
   "Unchecked", Bottom navigation as Tab instead of Button, the rounded-up time of the timed button, the card close button,
   snackbar focus, progress steps order, the pinwheel words, the hint "Opens in browser" on links (Base: links get no hint),
   the placeholder group as a progress bar.
5. **Base Web used as a source** without saying so. Base Web is Uber's web library, not one of the agreed sources: icon
   sizes per button size 12/16/20/24, the phone country list (320 × 280, while Base Web itself uses 400 × 400), card number
   groups, MultiSelect staying open (Base Web closes it), the sliding button curve. The hex values are the one case the docs
   name (`docs/foundations/color.md:5`).
6. **Where Base contradicts itself, the library picked a side without a note**: list row padding (text 16, picture and
   Figma 12), the "incomplete" icon, carousel card width, the message card border and dismiss circle, "h/m" or "hr/min",
   weekday names of 2 or 3 letters, whether 600 wide is narrow, the tooltip fill.
7. **Docs made Base's advice stronger** (should → MUST, avoid → MUST NOT, exceptions dropped) or added rules of their own,
   such as "no sheet on a sheet" in `docs/AGENTS.md:51`, "MUST have exactly one active step", and most rules for charts.
8. **Docs that say something the code does not do**: "the library does not format values" (Badge "99+", the progress pill
   "%" and the timed button "m:ss" do); Radio adding a state word on iOS (it does not); menu two-line option 84 in
   `menu.md:134` but 76 in `DesignTest.kt:128`; FloatingHeaderButton icon 24 in `floating-action-button.md:110` but 20 in the
   code; a message card label on one line in `message-card.md:96` but two lines in the code.
9. **Dark theme values without a source**: the elevated surfaces #292929, #383838, #484848, and the High banner fills,
   which differ from Base's dark picture.

## What this audit does not cover

- Code outside `commonMain` (`androidMain`, `iosMain`, `jvmMain`, `skikoMain`) and the catalog app.
- The Figma file itself. A value counts as from Figma only if `DesignTest.kt` or `coverage.md` records it, so some
  "not in Base" rows, mostly sizes, may still be in the file. Example: `side-navigation.md:8` says its sizes come from
  Figma, but none is recorded, so none can be checked.
- Changes made while the audit ran. Another session edited these files at about 02:47–02:52: `BaseIndication.kt`,
  `Pressed.kt` (new), `Modifiers.kt`, `Button.kt`, `TimedButton.kt`, `Link.kt`, `Snackbar.kt`, `Calendar.kt`,
  `Pagination.kt`, `Breadcrumbs.kt`, `Checkbox.kt`, `Radio.kt`, and the docs `states.md`, `button.md`, `timed-button.md`,
  `link.md`, `snackbar.md`, `checkbox.md`, `radio.md`. The checkbox and radio animations are gone now. Rows about these
  files describe them as they were at about 02:40.
- The second check can still be wrong, mostly where it read values from pixels of pictures without labels.

The first-pass files and the check files, with every source line, are in `details/`. They quote Base's pages, so keep
this folder out of git like `reference/`.

## All findings, by area


## Foundations, theme and shared behavior


### Goes against Base, and the docs don't say so (7)

| id | check | finding | evidence |
|---|---|---|---|
| C1 | CONFIRMED | Dark `pressedOverlayAlpha` is white 15%. The site says 20% white on dark components, and the doc says both 20% and 15%. No 15% anywhere on the site. | theme/BaseColors.kt:533; foundations/color.md:146 vs :192; ref/patterns-patterns-states-65ae6d.md:33; ref/components-data-display-message-card-480a1e.md:53 |
| C2 | CONFIRMED | `FittingText` shrinks one line of text below the chosen size. The user is `DurationPicker`, not the pinwheel. This breaks "Don't use auto resize", WCAG 1.4.4 as the site cites it, and the library's own "MUST NOT shrink text". | foundation/LargeText.kt:35-47; components/TimePicker.kt:198 (in DurationPicker, :156); ref/system-principles-product-inclusion-text-resizing-14427a.md:20,44-45; accessibility/text-resizing.md:17,97 |
| C3 | CONFIRMED | `LimitedTextSize` stops text at 130% in 6 components. No page allows a cap. The site requires 200% without loss. The doc calls this library behavior and does not mark it as a break from the rule. | foundation/LargeText.kt:28-33; accessibility/text-resizing.md:94; ref/...text-resizing-14427a.md:20; ref/components-input-control-segmented-control-05421e.md:85 |
| C4 | PARTLY | Peacock `169E9E` is sourced: the "Arranged by color" picture labels it #169E9E. Lime still departs from both written values without a note. Both values look like typos: #5B91F4 is Blue's hex and #A3D1DF is a light blue. The two pictures also disagree on Ultramarine, Lavender, Positive and Negative. | ref/assets/92f790b6ad44.png (ref/components-data-tables-charts-61b6c1.md:544); ref/assets/18340620b942.png (61b6c1:497); theme/BaseChartColors.kt:23-24 |
| C5 | CONFIRMED | Reorder handle hint "Touch and hold, then drag to reorder" and action "reorder" differ from the site. Site VoiceOver hint: "Draggable, double-tap and hold, wait for the sound, then drag to re-arrange". Site TalkBack: "Double-tap and hold to drag and rearrange". | theme/BaseStrings.kt:83-85; components/draggable-list.md:99; ref/components-data-display-draggable-list-3736ac.md:32-46 |
| C6 | CONFIRMED | The modality table says swipe down does not close a Dialog, and Dialog.kt has no swipe. The site lists swipe down as a supplemental dismiss for dialogs. dialog.md:190 even calls a swipe an "extra". | patterns/modality.md:100; components/dialog.md:190; ref/components-feedback-status-dialog-775209.md:212,223 |
| E2 | RECLASSIFY | Not an extra: "Dark Elevated theme" is a named Base 2.0 feature with rules the library copies (temporary or floating surfaces only, pair with a shadow). The real issue is that a 2.0 feature ships as 1.0 ("Base status: current, v1.0") and against the library's own "do not mix" rule. Its values remain U1. | ref/design-language-elevation-elevation-2-0-5483ad.md:208-230; foundations/elevation.md:3,53,70-71; patterns/building-with-base.md:85 |

### Not in Base, and not marked as the library's choice (20)

| id | check | finding | evidence |
|---|---|---|---|
| U1 | CONFIRMED | The dark elevated values (#292929/#383838/#484848) have no source. Base Web has no "elevated" set either. The concept itself is sourced (see E2). Pictures show no hex values, and the values sit on the locked Color 2.0 page. | theme/BaseTheme.kt:91-102; foundations/elevation.md:55-60; ref/design-language-elevation-elevation-2-0-5483ad.md:118,208-210; ref/assets/8879ec2fa512.png |
| U2 | CONFIRMED | Short labels get a second line only above 130%. The site allows wrapping for dynamic type but gives no threshold. Below 130% labels end in "…", although the site says "wrap text instead of truncate". | foundation/LargeText.kt:23; foundations/typography.md:113; ref/components-action-button-756216.md:311; ref/...text-resizing-14427a.md:44 |
| U3 | PARTLY | The growth shape is sourced: the site picture shows round icon buttons keeping their size up to AX1, then growing to about 1.5x at AX5 (56 to 84). The library already tabulates this. Only the 130% start point and the linear fit to fontScale 2.0 are the library's own. | ref/assets/9dbec653803e.png (ref/...text-resizing-14427a.md:48); accessibility/text-resizing.md:22-30; foundation/LargeText.kt:26 |
| U4 | PARTLY | Popover: side switching is sourced ("it will try to position itself on those origins"). Tooltip: disclosed as library behavior. Menu states it without saying it is the library's. Calendar, the phone country list and pagination are undisclosed and unsourced. | ref/components-data-display-popover-752768.md:149-156; components/tooltip.md:142; components/popover.md:176; components/menu.md:165; foundation/AnchoredPopup.kt:209-216 |
| U5 | PARTLY | The 16 x 8 pointer matches the spec pictures when measured at their 2x scale (the 16 padding is 32 px and the pointer about 32 x 16 px), but no picture labels it. The corner inset (half width + 8) has no source. | ref/assets/9351c13d5cfd.png (ref/components-data-display-tooltip-63fdd3.md:307); ref/assets/315e0eb5aa7e.png (752768:55); foundation/AnchoredPopup.kt:71,242 |
| U6 | PARTLY | The 200 linear fade-in and 100 linear fade-out are the site's generic Opacity enter and exit. Only the reduced-motion choice holds: the popover gets a 200 fade, longer than its normal 100 fade and longer than the site's 100 ms crossfade. | ref/design-language-motion-motion-116184.md:129 (also :45); foundation/AnchoredPopup.kt:134-140 |
| U8 | PARTLY | Sourced: "Prev" (pagination picture), "Upload successful" (file upload picture), and "Couldn't upload" (content rule: use "couldn't", avoid "failed"). The picture says "Upload failed", which the content rule overrides. Still unsourced: "Check this field", Show/Hide password, "Cancel the upload of %s", "n stars of m", "Sorted ascending/descending". The data table describes sorting but gives no spoken label. | ref/assets/aca0aa7bf510.png (ref/components-navigation-pagination-60dee2.md:26); ref/assets/6327f361df55.png (ref/components-input-control-file-upload-5555b5.md:225); ref/design-language-content-messages-000786.md:65,68; theme/BaseStrings.kt:40,63-64,72,89,100-101 |
| U9 | CONFIRMED | Slide and drill directions flip in RTL. The transition and motion pages never mention RTL. Low impact: the site does mirror the navigation header icons and the slider. | theme/BaseTransitions.kt:107; foundations/transitions.md:104; ref/components-navigation-navigation-header-34a642.md:77-78; ref/components-input-control-slider-30cac1.md:75 |
| U10 | CONFIRMED | Under reduced motion, the 500 fade of `loaded()` becomes a 100 crossfade. The site rule covers larger movements and screen transitions. `loaded()` has no movement. Low impact. | theme/BaseTransitions.kt:96-97,111-112; ref/design-language-motion-motion-116184.md:45; ref/components-data-display-placeholder-48ea86.md:50-54 |
| U11 | PARTLY | No page calls `blueYellow` "the default". Weak backing: the FAQ says to use colors "in the order they are laid out" and to prefer the primary colors, and "Using Primary Colors" is the first divergent scale shown. The word "default" is the library's. | theme/BaseChartColors.kt:110; foundations/color.md:287; ref/components-data-tables-charts-61b6c1.md:563,566; ref/assets/3383db624111.png (61b6c1:522) |
| U13 | CONFIRMED | The "Closest today" 2.0-to-1.0 mapping is the library's own synthesis and is not marked as such. Most cells can be derived component by component, for example menu = Shallow below in 1.0. Low impact. | foundations/elevation.md:81-89; ref/design-language-elevation-elevation-1-0-595594.md:38-52; ref/...elevation-2-0-5483ad.md:43-80 |
| U14 | CONFIRMED | Text selection handle is `contentAccent` and the selection background is `contentAccent` at 30%. Nothing on the site covers this. The text field page names only `contentPrimary` input colors. | theme/BaseTheme.kt:54-56; ref/components-form-fields-text-field-51073e.md:172 |
| U15 | CONFIRMED | Digits of any script are turned into 0-9. The site says nothing about this. Low impact, input plumbing. | foundation/Autofill.kt:13-14 |
| U16 | CONFIRMED | Codes, phone and card numbers are forced to LTR and right-aligned in RTL. No page covers numbers in RTL. Low impact. | foundation/LargeText.kt:49-55; ref/system-principles-content-principles-global-writing-4360d6.md:89 (only directional words) |
| U17 | CONFIRMED | "No sheet on a sheet" is an unsourced MUST. The "dialog above a sheet" half is sourced: sheets "launch other dialogs". The site even launches a stacked full-screen modal from a sheet context (Rides product selection). | AGENTS.md:51; patterns/modality.md:66; ref/components-surfaces-sheet-033e0d.md:69; ref/components-feedback-status-dialog-775209.md:93,129-130; ref/components-surfaces-modal-full-screen-81b842.md:92 |
| U18 | PARTLY | The FullScreenModal overlay tap and back gesture are disclosed as library additions in its component doc, but not in the modality table. The site lists only swipe and button for stacked modals. Drawer overlay tap and back are unsourced and undisclosed. The "Turn it off" scopes are the library's own. | patterns/modality.md:99,101; components/full-screen-modal.md:149-151; components/drawer.md:89; ref/...modal-full-screen-81b842.md:96-104 |
| U19 | PARTLY | The 2-field limit is sourced ("Avoid more than 2 across on mobile"), and so is the 16 gap. Still unsourced: the main button moving up with the keyboard, and a Select/DatePicker closing the keyboard and keeping it closed. The site only moves dialogs 16 above the keyboard. | ref/components-form-fields-text-field-51073e.md:318,330; ref/...dialog-775209.md:354-355; patterns/forms.md:109,141,145-146 |
| U20 | PARTLY | Extending time limits is sourced: the a11y page asks to let people turn off, adjust or extend time (WCAG 2.2.1). The snackbar must not time out while focused. Toasts "can remain until dismissed". Only the toast-with-close-button-under-screen-reader rule is the library's own mechanism. | foundations/motion.md:145; ref/system-principles-building-a11y-first-a11y-first-process-4462ce.md:287-291; ref/components-feedback-status-snackbar-72a605.md:290,324; ref/components-feedback-status-toast-87b3d6.md:5 |
| U21 | CONFIRMED | No page forbids mixing 2.0 into 1.0. Pages only say 2.0 is "not yet widely available". The library breaks its own rule anyway by shipping the 2.0 Dark Elevated theme (see E2). | patterns/building-with-base.md:85; ref/design-language-corner-radius-corner-radius-2-0-4420d2.md:8; ref/design-language-visual-styles-material-84bf33.md:8 |
| U22 | PARTLY | "Small icon in a list item 16" is sourced: the list item page gives small 16, medium 24, large 36. The button icon sizes 12/16/20/24 come from Base Web `getArtworkSize` (scale500-800), which is not a counted source and is not named in icons.md. | ref/components-data-display-list-item-96ccc3.md:36; node_modules/baseui/button/styled-components.js:850-867; foundations/icons.md:43-46 |

### Extra features Base doesn't have (2)

| id | check | finding | evidence |
|---|---|---|---|
| E1 | PARTLY | 4 of the 7 old curves equal site curves: linearCurve = Linear; easeOutQuintic = Decelerate; easeInQuintic = Accelerate; easeInOutQuintic = sheet exit 0.86,0,0.07,1. Most timing tokens are on the site, including 3000/5000/7000 for snackbars. Truly extra: easeOutCurve, easeInCurve, easeInOutCurve and timing600-900. | theme/BaseMotion.kt:17-33; ref/design-language-motion-timing-77fcaf.md:30,35,45; ref/components-surfaces-sheet-033e0d.md:182; ref/components-feedback-status-snackbar-72a605.md:135-137 |
| E3 | PARTLY | Tooltip Start/End placement holds as extra. The only hint is a Figma auto-layout direction toggle, and the site's Don't picture shows a side tooltip. For Popover, the doc already limits Start/End to widths of 600 and up, as the site does. Only the code leaves this unenforced. | components/Tooltip.kt:64; components/popover.md:113; ref/components-data-display-tooltip-63fdd3.md:133-137,319; ref/assets/94dfe1f5feb6.png; ref/...popover-752768.md:146,154-156 |

### Already marked in the docs as the library's own choice (first pass, not re-checked)

| item | what the library does (code, doc) | what the sources say (reference checked) | confidence |
|---|---|---|---|
| D1. All Base Web color values | Semantic colors, primitives, brand, program and tag palettes. Also hover/pressed negative alpha (#DE1135 10%/15%, #A32C34 40%/60%), dark overlay 70% and dark backgroundOverlayArt 16% (theme/BaseColors.kt, BasePrimitives.kt, BaseHue.kt). Disclosed in foundations/color.md:5 and in coverage.md "Locked pages". | Color 1.0 and 2.0 are locked. The site gives no hex values. Light overlay 50% is sourced (assets/e1e0d559c019.png). The dark pressed value is reported as C1. | high |
| D2. Base Web sizing steps that are not on the site | 2, 6, 10, 14, 18, 22 and 192 (theme/BaseSizing.kt). Disclosed in foundations/layout.md:63. | Dimensions 598458: a scale of steps of 4 plus core sizes. | high |
| D3. Haptic types in Compose | VirtualKey, Confirm and Reject (foundations/haptics.md:37-43, under the column "in the library"). | Sliding button 3800ec gives iOS patterns only. | high |
| D4. Material substitutes | The "Use today" substitutes, including "no border, the shadow marks the edge" (foundations/material.md:22-27). The doc says the material tokens are not in the library. | Material 84bf33. | high |
| D5. System fonts by default | FontFamily.Default and FontFamily.Monospace instead of Uber Move (theme/BaseTypography.kt; foundations/typography.md:22). | Typography 1.0 976582 names Uber Move and Move Mono. | high |
| D6. Use of `DeepAbove` | "The site names no use" (foundations/elevation.md:46). | Elevation 1.0 595594:50-53 gives the value but no use. | high |
| D7. Motion values of the library | In the Library column: tooltip 5 s; segmented-control tile 200; tabs highlight 200; snackbar exit 400/200; navigation header shrinking only; progress pulse opt-in (foundations/motion.md:126-142). | Tooltip 63fdd3:193 (5-7 s), segmented control 05421e:18,100, tabs 2345e5:53-54 (no timings), timing 77fcaf:35-40 (400 passive exit, 200 dismiss). | high |
| D8. Reduced motion for each component | Short fades or no movement for sheets, dialogs, popovers, accordions, snackbars and other components (foundations/motion.md:149). Described as what "the library uses". | Motion 116184:45 gives only the general rule. | high |
| D9. Focus ring only for a hardware keyboard | Drawn only in `InputMode.Keyboard` (foundation/Modifiers.kt:24-30). patterns/states.md:18 says "automatic, with a keyboard", and also lists "a switch" as a way to focus. | States 65ae6d:28: focus shows "when a user highlights them using a keyboard or voice"; "a switch" is not mentioned. | high |
| D10. Table of what components do with large text | accessibility/text-resizing.md:84-99 describes roomyLines, iconScale, LimitedTextSize and FittingText as library behavior. It does not mark the 130%/1.5× numbers as invented (see U2, U3, C2, C3). | Text resizing 14427a. | high |
| D11. Material Symbols instead of Base icons | Rounded Material Symbols (foundations/icons.md:7). | The icon pages are locked (coverage.md). | high |
| D12. Color of the AI icon | The purple ramp is used as the closest match; the doc says "The values are not public" (patterns/ai.md:74). The fallback for its animations is disclosed too (ai.md:75). | AI identity 11f0a4. | high |

## Buttons, links, tiles, cards, text


### Goes against Base, and the docs don't say so (18)

| id | check | finding | evidence |
|---|---|---|---|
| C2 timed spoken time | CONFIRMED | The spoken time is rounded up to 30/10/5 steps (45 s says "60 seconds"); the page reads the real time, "{time} seconds remaining" | components/TimedButton.kt:99, 111, 155-159; timed-button.md:129; components-action-timed-button-81070d.md:214-216 |
| C3 timed on TalkBack | PARTLY | Holds: no "Tap to accept" action label on Android. Does not hold: speaking the time on Android is backed by the page's rule that screen reader users get the countdown | components/TimedButton.kt:99-113; components-action-timed-button-81070d.md:226-229 (TalkBack), :61-64 ("ensure all users can comprehend it (incl. screen readers)") |
| C4 loading order | PARTLY | Code does what 2.0 asks (stateDescription "Loading" on iOS and Android). Only the doc's example order "Loading, Pay, Button" differs from the 2.0 matrix "[Label], [State], button" | components/Button.kt:328; button.md:229; base-2-0-buttons-action-button-03fd89.md:194, 237, 256 |
| C5 danger text color | CONFIRMED | Danger secondary/tertiary text is #BB032A; page says `contentError`, picture shows label and danger fill both #DE1135 (measured). No source for #BB032A (2.0 picture uses #CC2609) | components/Button.kt:148, 150; button.md:193-194; components-action-button-756216.md:150 (b2cff38008b0); base-2-0-buttons-action-button-03fd89.md:129 (787485dcb903) |
| C6 icon button growth | CONFIRMED | Growth itself is backed ("Resize important icons"), but the curve is not: the site examples stay 56 through AX1 and reach about 84 at AX5 (picture), the library starts at 130% and gives 60 at AX1, 76 at AX5. No source for 130% | foundation/LargeText.kt:26; button.md:222; system-principles-product-inclusion-text-resizing-14427a.md:46, 48 (9dbec653803e); accessibility/text-resizing.md:24-30 |
| C7 disabled action tile fill | PARTLY | Tile page says `backgroundSecondary`; the States page names tiles and says disabled backgrounds use `backgroundStateDisabled`, which the library follows. Site conflicts with itself; doc does not say so (same hex) | components/Tile.kt:77; tile.md:186; components-action-tile-433759.md:177; patterns-patterns-states-65ae6d.md:8, 20 |
| C8 VoiceOver "Not checked" | CONFIRMED | iOS string is "Not checked"; every VoiceOver spec says "Unchecked" ("Not checked" is TalkBack only) | theme/BaseStrings.kt:20, 44; tile.md:204; components-action-tile-433759.md:365; components-data-display-list-item-96ccc3.md:383; base-2-0-control-checkbox-48d6dc.md:142 |
| C9 tile badge silent | PARTLY | Keeping the badge silent with its meaning in the parent's label matches the Badge page. Holds: the tile page reads the badge label first, the library's advice (`lines`) puts it after the title | tile.md:205; components-action-tile-433759.md:380-382, 410 (53aaccc83635); components-data-display-badge-554ab6.md:290-291 |
| C14 carousel width | PARTLY | Minus 48 matches both pictures and the card text's own parts (16 each side + 16 peek); only the stated totals "minus 32" differ. Holds: docs do not mention the conflict | card.md:210; message-card.md:159; components-surfaces-card-02338d.md:157 (25905c2bfde6); components-data-display-message-card-480a1e.md:228 (49556211f30b) |
| C15 card close for screen readers | CONFIRMED (half-disclosed) | Close is a separate "Close, Button" element; site puts it in the custom action menu and does not speak the icon | components/Card.kt:152-166; card.md:221-222; components-surfaces-card-02338d.md:414-421, 453-461 |
| C18 card pressed, dark | CONFIRMED | 15% white in the dark theme; States and message card say 20% white on dark. No source for 15% | card.md:185; foundations/color.md:192; theme/BaseColors.kt:533; patterns-patterns-states-65ae6d.md:33; components-data-display-message-card-480a1e.md:53 |
| C19 card logo/heading spacing | CONFIRMED | Library uses 8 and 12; the picture labels 12 and 16 but its bands measure 8 and 12 (16 px, 24 px). Doc picks the bands without saying so | components/Card.kt:147, 173; card.md:164, 166; components-surfaces-card-02338d.md:307 (d4bdae9ed7b1) |
| C20 message card button gray | CONFIRMED | #E8E8E8; text says `Gray200` (= #DDDDDD in the chart and the library's own ramp); picture is #E8E8E8. Not mentioned in the doc | components/MessageCard.kt:123-124; message-card.md:125; components-data-display-message-card-480a1e.md:180, 345; foundations/color.md:306 |
| C21 message card border / dark dismiss | CONFIRMED | Usage: 2 and 20%; Specs: 1 and 40%; library takes 2 and 40% silently. The dark picture even measures about 50% | components/MessageCard.kt:163, 196; message-card.md:127-128; components-data-display-message-card-480a1e.md:182, 199, 347, 364 (7946ef983e75) |
| C22 message card loading blocks | PARTLY | Holds: the pill button block (picture: square 60x36). Text blocks of radius 4 match the Placeholder page picture (rounded about 4), though not the message card picture | components/MessageCard.kt:108-113; components-data-display-message-card-480a1e.md:44 (e257b921c0e2); components-data-display-placeholder-48ea86.md:37 (0b208a8df274) |
| C23 empty state bottom space | CONFIRMED | 36 below the visible button; the picture measures 36 from the 48 touch box, so 42. Compose does not add the 48 to the layout | components/EmptyState.kt:37, 61; empty-state.md:134; 3791bd58e0e5; foundation/Modifiers.kt:35 |
| C24 FAB states | CONFIRMED (trivial) | Doc says the page shows enabled and pressed only; it shows Hovered too (the doc does mention web hover) | floating-action-button.md:120; base-2-0-buttons-floating-action-button-425c0c.md:194-202 |
| C26 message card long label | PARTLY | Holds: doc says one line and cut, code gives a second line above 130%. Does not hold: a second line with large text is backed by the site | components/MessageCard.kt:140; message-card.md:96; components-action-button-756216.md:311; components-action-timed-button-81070d.md:71; system-principles-product-inclusion-text-resizing-14427a.md:44 |

### Not in Base, and not marked as the library's choice (28)

| id | check | finding | evidence |
|---|---|---|---|
| U2 timed press timing | CONFIRMED | Hold 200, fade 100 shown as spec without a library note (states.md only says the timed button shows it at once) | components/TimedButton.kt:77-97; timed-button.md:112; patterns/states.md:17 |
| U4 button vertical padding | PARTLY | The value is 6, not 4 (`scale200` = 6). Still no source | components/Button.kt:334; theme/BaseSizing.kt:11 |
| U5 spinner geometry/speed | PARTLY | Sourced: quarter arc and 24 with stroke 3 (progress circle Small spec, used by Large buttons). Not sourced: 2.5 at 20 (Medium), and 700 ms in Button vs 1000 ms elsewhere | components/Button.kt:349; components/ProgressCircle.kt:220, 229; components-data-display-progress-circle-6945cd.md:224, 261 (1de649dbedcd, 28d080a9b5ca); progress-circle.md:131 |
| U6 130% second line | CONFIRMED | Wrapping with large text is backed, the 130% threshold and the 2-line cap are not | foundation/LargeText.kt:23; button.md:221; components-action-button-756216.md:311 |
| U7 button defaults | PARTLY | Sourced: size Medium ("Default for most"), IconButton Secondary ("secondary for most icon buttons"). Not sourced: Button kind Primary (page: "Secondary buttons handle most actions") and both shapes | components/Button.kt:181-183, 211-213; components-action-button-756216.md:97, 113, 116 |
| U8 button group defaults | PARTLY | Kind Secondary is sourced ("Secondary hierarchy only"); Small and Rounded are only what every picture shows, no stated default | components/ButtonGroup.kt:98-100, 120-122; button-group.md:101; components-action-button-group-83b31b.md:55-58, 19 (35419b898f94) |
| U9 group row gap for all sizes | CONFIRMED | 12 for every size; only Small is shown, and the reason (48 targets) only works for 36 | components/ButtonGroup.kt:164; components-action-button-group-83b31b.md:99 (2c9fdd2f6100) |
| U12 layout by own width | CONFIRMED | Dock and empty state measure their container; pages define breakpoints by screen/viewport | components/ButtonDock.kt:94; components/EmptyState.kt:34-35; components-action-button-dock-46ed03.md:94, 98; components-data-display-empty-state-402ac7.md:98-109 |
| U13 dock inset on Android | CONFIRMED | Dropping the 16 above the inset is shown for the iPhone home indicator only; Android nav bar not covered | components/ButtonDock.kt:138; button-dock.md:88, 108 |
| U15 timed after a tap | CONFIRMED | Stops, keeps colors, no taps, read as dimmed: not on the page | components/TimedButton.kt:103, 122, 134; timed-button.md:122 |
| U16 announcement schedule | CONFIRMED | 30/10/5 intervals; page only says frequency increases | components/TimedButton.kt:99-113, 154-159; timed-button.md:129; components-action-timed-button-81070d.md:210 |
| U17 countdown held while loading | CONFIRMED | No pause on loading in the page | components/TimedButton.kt:62-63; timed-button.md:55 |
| U18 sliding hint motion | CONFIRMED | 200 ms with Base Web's (0.2,0.8,0.4,1); page gives only "moves 16"; motion page has no such curve | components/SlidingButton.kt:233; theme/BaseMotion.kt:28; design-language-motion-timing-77fcaf.md:25-45 |
| U19 sliding spinner on Accent | PARTLY | Size 24 and stroke 3 are in the loading picture (48 px ring, 6 px stroke); white arc and 30% white track on Accent are not | components/SlidingButton.kt:198-201; components-action-sliding-button-3800ec.md:68 (b4165a1a2998) |
| U20 sliding haptics | CONFIRMED | Page's haptics are marked iOS; Android mapping is the library's | components/SlidingButton.kt:149, 155, 231; components-action-sliding-button-3800ec.md:95-104 |
| U21 sliding label large text | CONFIRMED | 130% cap and one line with "..."; no source | components/SlidingButton.kt:207-208, 220; sliding-button.md:78 |
| U22 sliding screen reader states | PARTLY | "Loading" as state matches the 2.0 button rule; reading loading and completed as disabled has no source (2.0 keeps a loading button focusable) | components/SlidingButton.kt:172-184; base-2-0-buttons-action-button-03fd89.md:194, 237, 265 |
| U23 link pressed color | PARTLY | The page has an unnamed `contentSecondary` state; the doc says so. States lists Visited, not Pressed, so using it for pressed is the library's guess | components/Link.kt:52, 80; link.md:90; components-action-link-407fe0.md:84-85; patterns-patterns-states-65ae6d.md:72-77 |
| U25 tile trailing 2/3 cap | CONFIRMED | No source | components/Tile.kt:114, 140-143 |
| U26 tile leading–trailing gap | CONFIRMED | The 8 in the picture is between trailing label and chevron | components/Tile.kt:112; tile.md:160; components-action-tile-433759.md:342 (314d812ee9dd) |
| U27 message card loading | PARTLY | Reading "Loading" is backed by the Placeholder page; ignoring taps, hiding dismiss and card-colored blocks are not | components/MessageCard.kt:105-117, 165, 172, 195; components-data-display-placeholder-48ea86.md:83-87, 101-104 |
| U28 title padding with dismiss | CONFIRMED | 32 end padding without artwork; every picture has artwork under the dismiss | components/MessageCard.kt:119-120 |
| U29 "MUST NOT truncate" | CONFIRMED | Page allows truncation as an option, not recommended | message-card.md:84; components-data-display-message-card-480a1e.md:240-245 |
| U30 text color switch | CONFIRMED (low impact) | Luminance < 0.3 instead of ramp step; same result for chart swatches | components/MessageCard.kt:91; message-card.md:122; components-data-display-message-card-480a1e.md:163-166 |
| U31 card own-content spacing | CONFIRMED | "steps of 12 or 4" not in text or line-item pictures | card.md:176; components-surfaces-card-02338d.md:362-374 |
| U33 icon default 24 | CONFIRMED | Only a size ramp, no default | components/Icon.kt:23; icon.md:60; extension-identity-identity-11f0a4.md:30 |
| U34 heading default style | CONFIRMED | `headingMedium`; no source | components/Text.kt:70; text.md:45 |
| U35 timed RTL | CONFIRMED (low impact) | No RTL rule for the timed button; closest precedent is the slider, which mirrors its values | timed-button.md:121; components-input-control-slider-30cac1.md:75 |

### Extra features Base doesn't have (5)

| id | check | finding | evidence |
|---|---|---|---|
| E1 TimedButton(paused) | CONFIRMED | No pause on the page (it does ask for ways to get more time, which a pause can serve) | components/TimedButton.kt:41, 52, 62-63; components-action-timed-button-81070d.md:76-95 |
| E2 TimedButton(kind) | CONFIRMED | Page shows one style | components/TimedButton.kt:55; timed-button.md:123 |
| E3 SlidingButton(slideBackAfterMillis) | CONFIRMED | Page: completed stays, only failure restarts | components/SlidingButton.kt:100, 110, 150 |
| E4 Tile(filled) | PARTLY | The parameter is extra, but the tile page allows background color changes, which a gray selection tile or white action tile is | components/Tile.kt:58, 77; tile.md:132, 137; components-action-tile-433759.md:273-276 |
| E5 Tile(content) | CONFIRMED | No such part; the page only allows restyling a detail line (headingSmall) | components/Tile.kt:133; tile.md:110, 170; components-action-tile-433759.md:18, 278-280 |

### Goes against Base or isn't in it, but the docs already say so (7)

| id | check | finding | evidence |
|---|---|---|---|
| C1 timed padding | CONFIRMED (disclosed) | Timed button uses 20 at the sides; its metrics picture shows 16. The doc says so. The button size picture of Large measures about 20, so the site conflicts with itself | components/Button.kt:96; timed-button.md:104; components-action-timed-button-81070d.md:200 (2b9b60a27058: 16, 16); components-action-button-756216.md:95 (39d3c81185ec) |
| C11 link underline | CONFIRMED (disclosed) | Font underline instead of 1.5 | components/Link.kt:68; link.md:82; components-action-link-407fe0.md:134 |
| C12 link VoiceOver trait | CONFIRMED (disclosed) | Read as a button on iOS; page wants "Link" | link.md:105; components-action-link-407fe0.md:160 |
| C16 inset media corners | CONFIRMED (disclosed) | Always 8; pictures show 12 in a feed, square when isolated | components/Card.kt:105; card.md:171 |
| C17 card trailing picture | CONFIRMED (disclosed) | Starts level with the eyebrow; picture starts it below the eyebrow row | components/Card.kt:151; card.md:169; d4bdae9ed7b1 |
| C25 background-safe gray | CONFIRMED (disclosed) | `backgroundSecondary`; picture shows #E8E8E8 | button.md:200 |
| U1 button press timing "as Base's" | RECLASSIFY (disclosed) | "as in States" links to the library's own States page, which lists 200/100 in its "In the library" column. Calibration item, not stated as Base's | button.md:206; patterns/states.md:12, 17 |

### Already marked in the docs as the library's own choice (first pass, not re-checked)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| 3/4 width cap on group buttons | Every button capped at 3/4 of the container with "..." (ButtonGroup.kt:130); button-group.md:115 "The library stops it there". Doc says "on a phone", code applies it at every width | Button group page gives the 3/4 rule for scrolling on phones; no truncation at wide widths | high |
| Material Symbols instead of Base icons | icon.md:3; kmp/docs/foundations/icons.md "The own icons of Base are not used" | Base icons (locked page) | high (owner decision) |
| Floating back button counted as header | floating-action-button.md:90 "The page does not say if a floating back button counts. This guide treats it as part of the NavigationHeader" | FAB page silent | high |

## Inputs and controls


### Goes against Base, and the docs don't say so (15)

| id | check | finding | evidence |
|---|---|---|---|
| 1a-01 Large padding | PARTLY | Only the doc wording holds: the doc says 14 where the site says 16, with no note. The claim that the site's 16 cannot be met is wrong: the picture shows a 24 content band with 16 above and below, and the library's 24 icons sit 16 from the edges. | ref components-form-fields-text-field-51073e.md:401-403; assets/e24edc859604; doc components/text-field.md:202 |
| 1a-02 Incomplete icon | RECLASSIFY | An undisclosed pick in a site conflict. The text names circle_x, but every site picture shows "!", which is what the library uses. The doc does not note the conflict. | ref text-field:179; assets/48d281105d59, 641bd997a434, PIN assets/aed62fe330ee (ref pin-code:80) |
| 1a-04 Password rules placement | PARTLY | Wrong that the live check/cross list is on no page: the Login example shows it below the password field. What holds: the same picture and the inclusive-content page also put the rules above the field, and the doc names "below" only. | assets/e8ebf8d25a73 (ref text-field:83); ref system-principles-product-inclusion-inclusive-content-0461e9.md:47; doc text-field.md:164 |
| 1a-06 Checkbox motion | CONFIRMED | The finding was real (the 2.0 page says "Do not invent timing"). It has been fixed since: the box now changes at once. | ref base-2-0-control-checkbox-48d6dc.md:153-155; code components/Checkbox.kt:93 (now) |
| 1a-07 Checkbox iOS wording | CONFIRMED | The 2.0 VoiceOver table says "unchecked" and the library says "Not checked" on iOS. Low impact, and the 2.0 page is marked "Future". | ref base-2-0-control-checkbox:142, :3; ref components-input-control-check-83ffb9.md:239 |
| 1a-08 Radio tap on selected | CONFIRMED | The site says a tap toggles between filled and unfilled, and TalkBack offers "Double-tap to toggle" on the checked option. The doc's "changes nothing" does not note this (medium confidence). | ref components-input-control-radio-0982fd.md:51, :213; doc radio.md:135 |
| 1a-10 Large empty star outline | CONFIRMED | The site's large empty star has a stroke of about 3 (6 px at 2.09x). The library uses the outlined Material Symbol, whose stroke is about 4 at 48, while the doc says 3. | assets/62f7402783ee measured; code components/StarRating.kt:105, :112; doc star-rating.md:115 |
| 1a-11 Segmented label wrapping | PARTLY | It does contradict the segmented page ("not configured to wrap"). But the text-resizing page asks to "Wrap text instead of truncate", so wrapping at large sizes has a site source. The 130% threshold is the library's own. | ref components-input-control-segmented-control-05421e.md:157; ref system-principles-product-inclusion-text-resizing-14427a.md:44, :20 |
| 1a-12 MultiSelect stays open | CONFIRMED | Misattributed: Base Web closes after a choice, also for multi-select. No site page says otherwise. | node_modules/baseui/select/default-props.js (closeOnSelect: true); select-component.js:418, :432 |
| 1a-13 Country list size | CONFIRMED | 320 x 280 is not Base Web (400 x 400) and not in DesignTest. Misattributed. | node_modules/baseui/phone-input/constants.js:21-22; code components/PhoneNumberField.kt:147, :151 |
| 1a-14 Card grouping | CONFIRMED | credit-card-type gaps are [4,8,12] for Visa and the like, and [4,10] for Diners. The library uses 4-4-4-4 and differs for 19-digit and Diners numbers. Misattributed. | node_modules/credit-card-type/lib/card-types.js:10, :58; code components/PaymentCardField.kt:54-55 |
| 1a-15 File list text to buttons | CONFIRMED | The pictures show 8 from the text to the 48 box (14 to the visible button), and 4 on error. The library uses 16 to the visible 36 button. Small. | assets/d9b98f7701a2 (ref file-upload:436), assets/41cff0a83edb (:432); code components/FileUpload.kt:153-154 |
| CB-02 Preselected mark | CONFIRMED | The site's preselected check (checkmark_small) is drawn larger than the in-box check. The library uses the same icon for both. | ref check:91; assets/3df2e21b34c9 |
| CB-03 Preselected reading | CONFIRMED | An interpretation, though a logical one: preselected means "from a previous session". Low impact. | ref check:92 |
| CB-04 Focus ring | PARTLY | The ring around box and label is sourced. The site picture has square corners; the library rounds them by 4. | assets/64192c6afefb (ref check:124); code Checkbox.kt:126 |

### Not in Base, and not marked as the library's choice (61)

| id | check | finding | evidence |
|---|---|---|---|
| T-01 Cursor color | PARTLY | The pictures show a black caret, but there is no token. | assets/98f5bc1995de (ref text-field:138), e8ebf8d25a73, b7fc07e6b9d8 |
| T-02 Password dots | PARTLY | The Login picture shows large, spaced dots. The 0.25 em spacing is the library's own. | assets/e8ebf8d25a73 (ref text-field:83) |
| T-03 Password reveal button | PARTLY | An eye icon at the end, after the clear X, is on the site. The words "Show/Hide password" are not. | assets/e8ebf8d25a73 |
| T-04 Password keyboard | CONFIRMED | Nothing on the site covers the keyboard type, autocorrect or Done. VoiceOver lists only the secure text trait. | ref system-principles-mobile-screen-readers-voiceover-72ae38.md:136 |
| T-05 Search field | PARTLY | The pill shape, leading search icon and "Search field" setup are on the site. The default "Search" text used as the spoken name, and the search key closing the keyboard, are not. | assets/47486154ca7d (ref text-field:77), 7f7e8080fa62; ref text-field:62 |
| T-06 Chat example | PARTLY | The site shows an unlabeled message field, a round send button about 12 away and a clear button. Growing to 4 lines is the library's own. | assets/b7fc07e6b9d8 (ref text-field:80) |
| T-07 Label exemption | PARTLY | The site does show unlabeled search and chat fields. It also shows other unlabeled fields (location, and a field under a question heading), so "only search and chat" is not backed. | assets/47486154ca7d, b7fc07e6b9d8, 120f451c2052 (:89), 71c1e7bac608 (:74); ref input-forms:8 |
| T-08 Clear button | PARTLY | Sourced: it shows only while focused and not empty (screen reader tables), at the top end of a TextArea, and before the eye. Only "on by default, also for TextArea" is the library's own. | ref text-field:500-536, :601-621; assets/c7e141325a3f (ref text-field:145), 641bd997a434, e8ebf8d25a73 |
| T-09 No pressed overlay while focused | CONFIRMED | No rule on the site. | ref patterns-patterns-states-65ae6d.md:61-70; code components/TextField.kt:374 |
| T-10 Error without hint | CONFIRMED | "Check this field" has no source. | code components/FormControl.kt:131 |
| T-11 Error announcement text | CONFIRMED | The site says only the hint value is announced. The library adds "Has error:". | ref text-field:525; code FormControl.kt:130-135 |
| T-13 LTR digits | CONFIRMED | No right-to-left rule for numbers on the site. | site-wide grep "right-to-left/RTL": only ref navigation-header:77 |
| T-17 Select/DatePicker closes keyboard | CONFIRMED | No source. | doc text-field.md:260 |
| T-18 ImeAction guidance | CONFIRMED | The forms page asks only for the right keyboard type. Next and Done are on no page. | ref input-forms:11 |
| S-01 Select arrow color/direction | PARTLY | The closed arrow is contentTertiary (#5E5E5E) in a site picture. The open color and the direction are the library's own. | assets/eb562da5318e (ref components-data-display-tag-62e25d.md:~378) |
| S-02 Verdict before arrow | CONFIRMED | No source. | code components/TextField.kt:459 |
| S-03 List height 336 | CONFIRMED | No max on the site. The menu picture shows a 328-high container that scrolls, which is not 336. | assets/71ee200598d6 (ref components-input-control-menu-2313a4.md:14); code components/Menu.kt:238 |
| S-04 No results view | CONFIRMED | No source. | doc select.md:74 |
| S-05 Second line above 130% | CONFIRMED | No "130" anywhere on the site. | site-wide grep "130%" |
| S-07 Tags in MultiSelect | PARTLY | The kind is sourced: the gray primary tag (#727272 fill, white text) is what the pictures show, 4 apart. "Small" for every field size is not: the pictures show 40-high tags in a 56 field and 20-high tags in a 36 field. | assets/019f3fb9c89b, eb562da5318e; code theme/BaseColors.kt:350-352; code components/Select.kt:137-141 |
| S-08 Default texts | CONFIRMED | No source. | code components/Select.kt:44, :50-51, :180 |
| P-01 Country list popup | PARTLY | The 12 corners and the shallow-below shadow come from the Menu page. The 8 gap is the library's own. | ref components-input-control-menu-2313a4.md:14 |
| P-02 Country arrow color | PARTLY | Same as S-01: the closed contentTertiary is in a picture, the open color is not. | assets/eb562da5318e |
| P-03 Status coloring | CONFIRMED | No source. | code components/PhoneNumberField.kt:109 |
| P-04 Paste strips dial code | CONFIRMED | No source. | doc phone-and-card-fields.md:86-87 |
| P-05 Flag rule | CONFIRMED | No source, and it goes against the doc's own "adds no design rules". | doc phone-and-card-fields.md:8, :56 |
| PIN-02 Typed vs placeholder type | CONFIRMED | No type spec. The stroke measurement was inconclusive. | ref pin-code (no type section) |
| PIN-03 Masked dot | PARTLY | Sourced for the Large size: a filled dot of about 10 in a 48 slot, and an empty ring of the same size with a stroke of about 1 in gray. Scaling to 8 and 12 is the library's own. | assets/8fc2797bac07, a99e3518f809, 3e1c7592d35f, a3b57567658b |
| PIN-04 Cursor | PARTLY | 2 x 24, 12 from the start, black, in place of the placeholder: sourced. The blink timing (500/500, reverse) is not; Figma has 300. | assets/889880c8251e, 3e1c7592d35f; doc coverage.md:307 |
| PIN-05 Active outline | PARTLY | "Only on the next empty slot" is shown in the pictures. "None once full" is not shown. | assets/889880c8251e, 3e1c7592d35f, fcbe761f6183 (ref pin-code:117) |
| PIN-06 Status icon size | PARTLY | Large matches: the glyph is 32 px = 16, which is an 18 icon, with the same glyph-to-box ratio as the 20 icon of the text field. 14 and 16 for the other sizes are not shown. | assets/aed62fe330ee (ref pin-code:80), 48d281105d59 |
| PIN-07 Keyboard | PARTLY | The examples show a number pad. NumberPassword and Done are the library's own. | assets/fcbe761f6183, f6217274d1d7 (ref pin-code:117-118) |
| PIN-08 Digit mapping | CONFIRMED | No source. | code components/PinCode.kt:114 |
| PIN-09 SmsOtpCode | CONFIRMED | No source. The site mentions pasting only. | ref pin-code:49 |
| PIN-10 Masking rules | CONFIRMED | The strength is raised: the site says "generally recommended" and "may be used", the doc says MUST and SHOULD NOT. Also, a site example masks an SMS code (ring placeholders), against the doc's "not to mask one-time codes". | ref pin-code:48-49; assets/f6217274d1d7; doc pin-code.md:77, :127 |
| PIN-11 Way out | PARTLY | All examples show it below the field ("I need help", "I didn't receive code", "Login with password"). The SHOULD rule itself is not written on the site. | assets/fcbe761f6183, f6217274d1d7 (ref pin-code:117-118) |
| R-02 Hole animation | CONFIRMED | The finding was real. It has been fixed since: the dot appears at once. | code components/Radio.kt:50; doc radio.md:138 |
| R-04 Example "short to long" | CONFIRMED | No ordering rule on the site; the "logical order" rule itself is unsourced too. | ref radio:140-164 |
| SW-01 iOS knob shadow values | PARTLY | The site asks for the "Native iOS style". The three layers are the library's reading of UISwitch and are not on the site. | ref components-input-control-switch-005456.md:132 |
| SW-02 Style rule | PARTLY | The site gives one look per platform, and Android for mobile web. The SHOULD NOT wording is the library's own. | ref switch:120-136, :162 |
| SW-03 Label | CONFIRMED | No metrics for a label. The only switch picture with a label puts the text first (about 16 type) and the switch at the end, unlike labelLarge 16 after the switch. | assets/a7b8db27fc75 (ref switch:~190) |
| SW-04 RTL | CONFIRMED | No source. | site-wide grep "right-to-left" |
| SL-01 Knob shadow values | CONFIRMED | The pictures show a shadow, but no values are given. | assets/8bccddbe32af |
| SL-03 Keyboard step 1% | CONFIRMED | The site has arrow keys and ten steps for Page Up/Down. 1% is the library's own. | ref slider:81, :90-91 |
| SL-04 Range tap | CONFIRMED | The site says only that a tap on the track selects. | ref slider:81 |
| SL-05 Haptics | CONFIRMED | No page mentions slider haptics, and the Haptics page is locked. | grep "haptic" |
| SL-06 Rule strength | CONFIRMED | The site says "should provide immediate feedback ... Consider". The doc says MUST. | ref slider:68 |
| ST-01 Focus ring | PARTLY | The ring around the whole stepper is sourced. The picture shows small rounded corners, not a pill. | ref stepper:45; assets/7766efde1d62 (ref stepper:57) |
| ST-02 Value min width 24 | CONFIRMED | Measuring the picture was inconclusive. | assets/75a554d80658 |
| ST-03 Up/Down keys | CONFIRMED | No source. | ref stepper |
| ST-04 RTL | CONFIRMED | No source. | ref stepper |
| ST-05 Rules | CONFIRMED | The site says only "best" for the default (SHOULD strength), and nothing about a label or a limit. | ref stepper:24 |
| SR-01 Spoken text of descriptive ratings | CONFIRMED | No screen reader text on the site. Its Content tab reads like "4.2 stars (from) 6311 ratings", not "Rated 4.6". | ref star-rating:69-71 |
| SR-02 No way back to 0 | CONFIRMED | No source. | ref star-rating:~84-86 |
| SR-03 Up/Down keys | CONFIRMED | No source. | ref star-rating |
| SR-04 Focus ring | PARTLY | The 3 borderAccent ring around the whole row is sourced. The picture has square corners; the library rounds them by 4. | ref star-rating:112-113; assets/ccda70181487 |
| SC-02 Top and icon-only sizes | PARTLY | The site does show an icon above a smaller label (measured about labelXSmall). The library's 20 icons contradict the pictures, which show 16 icons both above a label and alone. Padding 4 is not backed either: the picture's track is 58, not 52. | assets/2f660a8c4a52 (ref segmented:80), c01c598dd777 (:78), 845f02222742 |
| SC-05 Text size cap 130% | CONFIRMED | No cap on the site, which asks for 200% without loss. | ref text-resizing:20, :44 |
| SC-06 Second line on all or none | CONFIRMED | The pictures always show all or none, but there is no rule. | assets/845f02222742 |
| FU-06 Rule strength | CONFIRMED | The site says "should provide feedback", the doc says MUST. | ref file-upload:108 |
| FU-07 Retry and remove | PARTLY | Every state picture shows the buttons. The SHOULD rule itself is not written on the site. | assets/41cff0a83edb, 9aa4bc3c136b |

### The docs say something the code doesn't do (5)

| id | check | finding | evidence |
|---|---|---|---|
| N-01 PIN doc vs code announcement | PARTLY | The mismatch is real but the other way round. Android announces through the hint row's live region; iOS announces through Announcement, which runs only on Apple. The outdated part is "VoiceOver reads it with the field". Also, without a hint Android says nothing. | code FormControl.kt:135, :166-168; code foundation/Announce.kt:13, :24; doc pin-code.md:143 |
| N-02 FileUpload compact/media announcements | CONFIRMED | The compact item has no live region on Android (Announcement covers iOS only), and the media item announces nothing on failure, while the doc says both are announced. | code FileUpload.kt:182, :192, :206, media :258-282; doc file-upload.md:223 |
| N-04 "Couldn't upload" | CONFIRMED | Backed by the messages guide ("Failed: Avoid ... Couldn't process your payment"), but file-upload.md gives no reason. | ref design-language-content-messages-000786.md:68; doc file-upload.md:61 |
| N-05 Press-layer timing not in docs | CONFIRMED | True at audit time. Fixed since: "grows from the finger in 200, fades in 100" (edited 02:47). | doc patterns/states.md:17; code foundation/Pressed.kt:17 |
| N-06 "200 ms for controls" | PARTLY | The motion pages give 200 only for color, and 500 for position and size, so the claim does not follow from them. But the Switch page gives "transform 200ms ease", and the motion pages call their defaults a "starting point". | ref design-language-motion-motion-116184.md:151, :153, :157, :123; ref switch:141; doc coverage.md:306-309 |

### Extra features Base doesn't have (5)

| id | check | finding | evidence |
|---|---|---|---|
| X-01 enforceLimit | CONFIRMED | Extra. The site keeps text over the limit. | assets/801ca01d0ee4 |
| X-03 StarRating enabled | CONFIRMED | Extra, already disclosed "Not on the page". | doc star-rating.md:127 |
| X-06 Stepper accessibility actions | CONFIRMED | The site says only "adjustable". | ref stepper:86 |
| X-07 Select readOnly, loading | PARTLY | Read-only is in DesignTest. Loading for a select is not. | kmp/base-ui/src/commonTest/kotlin/io/baseui/DesignTest.kt |
| X-08 Switch style override | PARTLY | The site uses the Android look on iOS for mobile web, but a public override is the library's own. | ref switch:162 |

### Goes against Base or isn't in it, but the docs already say so (9)

| id | check | finding | evidence |
|---|---|---|---|
| 1a-03 Password autofill | RECLASSIFY | Disclosed as an interpretation of the forms page: "MUST NOT fill in a password automatically. PasswordField only lets the password manager of the phone offer one." | doc patterns/forms.md:117; ref patterns-patterns-input-forms-764ae2.md:14 |
| 1b-01 Preselected pressed | CONFIRMED | The disclosure is present. | doc checkbox.md:167-168 |
| 1b-02 Radio TalkBack wording | CONFIRMED | The disclosure is present. | doc radio.md:145-146 |
| 1b-03 Radio label style | CONFIRMED | The disclosure is present. | doc radio.md:116 |
| 1b-04 Segmented active outline | CONFIRMED | The disclosure is present. | doc segmented-control.md:129 |
| 1b-05 Segment role | CONFIRMED | The disclosure is present. | doc segmented-control.md:158 |
| 1b-06 Field error/loading wording | CONFIRMED | The disclosure is present. | doc text-field.md:277-278; doc pin-code.md:141 |
| SC-01 Tile motion | RECLASSIFY | Disclosed: the Library column of the motion doc gives "200 for the tile", so it is marked as the library's value. The quintic easing is not stated there. | doc foundations/motion.md:114, :136 |
| D-04 (disclosed) File upload screen reader words | PARTLY | "Couldn't upload" is guide-backed (see N-04). The rest of the screen reader behavior stays unsourced, as the doc says. | ref messages:68 |

### Already marked in the docs as the library's own choice (first pass, not re-checked)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Stepper default range | 0..99 doc stepper.md:53 | no source | high |
| Switch reduced motion | knob moves without the slide doc switch.md:91 | no source | high |
| PIN TalkBack | "site has no spec yet. In the library ..." doc pin-code.md:144 | no TalkBack spec | high |
| File upload screen reader behavior | doc file-upload.md:222-231: announces "Upload successful"/"Couldn't upload", reads name and description together, "Remove <name>", "Cancel the upload of <name>", media `name` MUST say what it shows, `retryLabel` SHOULD name the file | ref file-upload has no screen reader spec | high |
| File list item without artwork | at least 72 "in the library" doc file-upload.md:178; code FileUpload.kt:152 | ref gives 96 with artwork only | high |
| Select and phone/card behavior credited to Base Web | doc select.md, phone-and-card-fields.md:8 | true where it matches Base Web; see 1a for the parts that do not | high |

---

## Lists, tables, tags, dates and time


### Goes against Base, and the docs don't say so (21)

| id | check | finding | evidence |
|---|---|---|---|
| C1 | CONFIRMED | Rows use 12 top and bottom, but the site's text says 16. Figma (2-line row = 68) backs 12. The site contradicts itself, and list-item.md does not say so | ref/components-data-display-list-item-96ccc3.md:116 "16 px top and bottom padding"; DesignTest.kt:141; ListItem.kt:175; list-item.md:174 |
| C2 | CONFIRMED | The VoiceOver hint "Touch and hold, then drag to reorder" is not the site's hint, and it names a different gesture | ref/components-data-display-draggable-list-3736ac.md:38 "double-tap and hold, wait for the sound"; BaseStrings.kt:84; draggable-list.md:99 |
| C4 | CONFIRMED | Columns use a fixed minimum of 96 x font scale plus a weight share, not a width from their content. The doc does not disclose this | ref/components-data-tables-table-24d2e9.md:37 "dynamically size column widths based on content"; Table.kt:86-87, 141-145 |
| C6 | PARTLY | The text says the gray selected border is `borderSelected`, but the site's own picture draws it 727272 (gray600), as the library does. Only the missing note in tag.md remains | ref/components-data-display-tag-62e25d.md:277 vs assets/2cbfae776807 (727272 border); BaseColors.kt:358; tag.md:133 |
| C7 | CONFIRMED | A tag with onClick has no trailing icon. The anatomy says it is required for actionable tags, and the pressed and selected pictures show it | assets/e9d23c778fdf; assets/c40c1b4d1e9c; Tag.kt:158-162; tag.md:82 |
| C8 | CONFIRMED | The cross target is narrowed below 48/44. The doc admits only "narrow target" | list-item-96ccc3.md:140 "Don't make tap targets smaller than 48 px"; Tag.kt:168-176; tag.md:154-155 |
| C10 | PARTLY | StatusBadge has no contentDescription parameter, and status-badge.md gives no way to voice it, as the site asks. A caller can still add semantics through `modifier`, so "never" is too strong | ref/components-feedback-status-banner-199f68.md:273, 290; StatusBadge.kt:36-41, 70; status-badge.md:66-67 |
| C11 | CONFIRMED | The code draws fallback icons at 80 and 112, sizes no source gives. The doc says "none", so doc and code disagree | ref/components-data-display-avatar-572f13.md:167, 182-186; Avatar.kt:53, 56, 116-117; avatar.md:95, 113-114 |
| C12 | PARTLY | The repeated year ("April 2026 – May 2026") breaks the Dates rule. The spaced dash is backed by the Dates TL;DR, and full months are allowed in a header. The video's week title is the picked date, "Dec 28, 2020", not the month(s) | ref/design-language-content-dates-44a4df.md:14 (spaces), :66 (no spaces), :77 (year once); video/0222.00.jpg; Calendar.kt:243-248; calendar-and-date-picker.md:111, 154 |
| C14 | PARTLY | Two-letter weekdays are what the site's own calendar shows ("Su Mo Tu We Th Fr Sa"). This conflicts with the Dates page's 3 letters, and calendar-and-date-picker.md does not mention the conflict | video/0168.00.jpg, video/0222.00.jpg, video/0309.00.jpg vs dates-44a4df.md:9, 20-24; Calendar.kt:318; calendar-and-date-picker.md:113 |
| C15 | PARTLY | "h" and "m" follow the time picker's own spec pictures; the Time content page says "hr" and "min". This is a site conflict that the doc does not mention | ref/design-language-content-time-266429.md:102-103 vs assets/92f660b9696e, assets/6e997a5312f5; TimePicker.kt:54-55; time-picker.md:70 |
| C16 | CONFIRMED | The duration value shrinks to fit; the site says it truncates and "Don't use auto resize" | ref/components-input-control-time-picker-96a4c2.md:197; ref/system-principles-product-inclusion-text-resizing-14427a.md:45; TimePicker.kt:198; time-picker.md:140 |
| C17 | CONFIRMED | The pinwheel focus ring has corners of 8; the site's focus picture has square corners | assets/caa3284dc25d; Pinwheel.kt:176 |
| C18 | CONFIRMED | The duration stepper focus ring is pill-shaped; the site's picture is a square-cornered box around the whole component | assets/83847e27d4f0; Stepper.kt:118 |
| U6 | RECLASSIFY | CONTRADICTS: the library allows only small/medium artwork in compact rows, but the compact spec picture shows large (36) artwork | assets/8245fc5127a8 "Large artwork is taller than text", 8+36+8; ListItem.kt:53; list-item.md:176 |
| U14 | RECLASSIFY | CONTRADICTS: make-room uses ease-out (0.2,0.8,0.4,1), which is not one of the site's five curves. Moving elements get Quintic EaseInOut | ref/design-language-motion-timing-77fcaf.md:21-25; BaseMotion.kt:28; DraggableList.kt:110 |
| U16 | RECLASSIFY | CONTRADICTS: the drop snaps without animation; the site gives Decelerate for snapping, also after a drag release | motion-timing-77fcaf.md:30 ("Entering, snapping"); ref/design-language-motion-transitions-312fab.md:75; DraggableList.kt:110 |
| U35 | RECLASSIFY | CONTRADICTS: the site labels a removable tag by its own text, with the action "delete" or "dismiss". The library says "Remove <text>" | tag-62e25d.md:213-214, 385-387, 411-414; BaseStrings.kt:82; Tag.kt:97 |
| U36 | RECLASSIFY | CONTRADICTS: every tag color has a Border in the spec, and static display tags show it in the examples. The library drops the border on display tags | tag-62e25d.md:231-319; assets/ea09f8e8d96b ("Delivery", "Women's clothing"), assets/18504fb3926d; Tag.kt:114-119; tag.md:68 |
| U37 | RECLASSIFY | CONTRADICTS: the example picture puts display tags 8 apart (16 px at 2x); the library says 4 | assets/ea09f8e8d96b (gap x 1050-1066); tag.md:126 |
| U58 | RECLASSIFY | CONTRADICTS: shrinking the wheel text to fit goes against "Don't use auto resize" and the library's own "MUST NOT shrink text" | text-resizing-14427a.md:45; kmp/docs/accessibility/text-resizing.md:17; Pinwheel.kt:108-115 |

### Not in Base, and not marked as the library's choice (33)

| id | check | finding | evidence |
|---|---|---|---|
| U8 | PARTLY | Code and doc disagree. The doc's 2 fits the site's disabled selection row and the Figma tile test. The code's 3 for selected + disabled has no source | list-item-96ccc3.md:215 "2 px border borderStateDisabled"; DesignTest.kt:157-161; ListItem.kt:152; list-item.md:222 |
| U10 | PARTLY | Content sides 16 and bottom about 16 match the picture. The top 8 does not: the content starts right under the header | assets/141999a5c97c; Accordion.kt:76; accordion.md:135 |
| U11 | CONFIRMED | The grouped focus ring has 12 on every corner of every panel; the stack picture squares the middle panels | assets/43ff1f96a479; Accordion.kt:96 |
| U13 | CONFIRMED | No source gives a touch gesture for starting a drag; "double-tap and hold" is for screen readers only | draggable-list-3736ac.md:34-47; DraggableList.kt:149-159 |
| U15 | CONFIRMED | No source gives swapping at half of the neighbor | DraggableList.kt:192-201 |
| U17 | PARTLY | Every picture shows the two-line handle on every row; only the MUST strength is the library's | assets/3924d0d09419, assets/b9837aa0a911 |
| U22 | PARTLY | The table page allows truncation, but the 1-line header (2 above 130%) is the library's, and the text-resizing page prefers wrapping | table-24d2e9.md:145; text-resizing-14427a.md:44; Table.kt:178 |
| U23 | CONFIRMED | The "when to use" advice for variants is on neither table page | table-24d2e9.md:40-101; table.md:111-117 |
| U24 | PARTLY | The Rows default fits the base pictures; the Small default does not (the base picture is the larger size) | assets/91a6439118b8 vs assets/9ddfe4416300; Table.kt:109-111 |
| U26 | CONFIRMED | No RTL rule for tables | table.md:224 |
| U28 | PARTLY | Sub-menus and multiple selection imply the menu stays open; the site never says it | ref/components-input-control-menu-2313a4.md:17, 29, 32; Menu.kt:92 |
| U29 | PARTLY | Width 4 and the side inset match the picture. Color (picture AFAFAF, library A6A6A6), minimum 24 and the 8 from the ends do not | assets/71ee200598d6; Menu.kt:296-309 |
| U31 | CONFIRMED | The site gives no menu flip or start alignment; "preferred positioning" covers popovers only | ref/components-data-display-popover-752768.md:150; menu.md:165 |
| U32 | PARTLY | Header, paragraph and chevron type, color and padding match the pictures. The description line (paragraphSmall contentSecondary) has no source | assets/898e6c7134fe, assets/98305eb86cc9, assets/90939550d856; Menu.kt:133-159 |
| U33 | PARTLY | A tag with only onDismiss as one button that deletes is backed. tag.md contradicts itself: :154 matches the code, :163-164 says "the label is plain text" | tag-62e25d.md:385-387, 411-414 ("es, Button, Double-tap to delete"); Tag.kt:140-141; tag.md:154, 163-164 |
| U34 | CONFIRMED | "SHOULD use Medium or Large on a phone" has no source, and Medium (32) is under the 44/48 target anyway | tag.md:155 |
| U38 | CONFIRMED | No source says the cross is drawn 4 larger; DesignTest fixes only gap + icon width | DesignTest.kt:201; Tag.kt:159, 180 |
| U39 | PARTLY | Gap and icon width are in DesignTest, and radius 4 fits "4px: small components like tags" (which also goes against 8 on Medium/Large). Heights, padding, border widths and text styles have no source, although tag.md:115 says they come from Figma | ref/design-language-corner-radius-corner-radius-1-0-*.md:28; DesignTest.kt:201; tag.md:115-122 |
| U41 | CONFIRMED | Count padding 4 has no source | badge-554ab6.md:60-65; Badge.kt:78 |
| U42 | PARTLY | Ring width 2 fits the picture. The OnBrand ring is drawn inside the 8 dot, but the picture puts it outside (12 across) | assets/6c50505d4004; Badge.kt:126, 144-147 |
| U43 | CONFIRMED | BadgedBox centering on the corner and its inset have no source | Badge.kt:151-181; badge.md:62-63 |
| U46 | PARTLY | A fixed circle fits "No scaling or reshaping". Letters that do not grow have no source and go against the text-resizing goals | avatar-572f13.md:80-81; text-resizing-14427a.md:42-46; Avatar.kt:130-133 |
| U47 | CONFIRMED | No source gives Medium 48 as the default size | Avatar.kt:80; avatar.md:111 |
| U48 | PARTLY | The badge center on the edge at 45 degrees matches the picture, and the padding table follows from it. The BottomEnd default has no source | assets/82ebcf53c371; Avatar.kt:87; avatar.md:148-155 |
| U50 | PARTLY | Backed: ShallowBelow for the date-picker popup, black picked circle with white text, gray band, weekday row, label under the day. No source for 12 padding, 344, 8 gap, corners 12, 48/52/70/72, band 44/66, text styles, touched and hover looks | ref/design-language-elevation-elevation-1-0-*.md:46; video/0168.00.jpg, video/0222.00.jpg, video/0309.00.jpg; Calendar.kt:160, 305-403, 455-467 |
| U53 | CONFIRMED | No source covers a tap before the start, a third tap, start = end, or crossing disabled days; the video only shows start, then end | video/transcript.txt 4:24-4:41; Calendar.kt:138-140 |
| U55 | PARTLY | "Select a date" is the sheet title in the video. The field behavior is disclosed as Base Web, which is not a counted source. "Tap picks and closes" has no source; the video confirms with a "Next" button | video/0222.00.jpg; calendar-and-date-picker.md:9, 133-134 |
| U56 | PARTLY | General screen-reader guidance backs the live region and "Selected". The calendar-specific reading (full-date days, hidden weekday row, week as a date range) has no source | ref/system-principles-mobile-screen-readers-talkback-*.md:304-313; screen-reader-content:76; Calendar.kt:297-303, 389-394 |
| U57 | PARTLY | The text field page allows cutting the input to one line; the 130% second-line rule is the library's | ref/components-form-fields-text-field-51073e.md:294-299; text-resizing-14427a.md:44; Calendar.kt:478 |
| U59 | PARTLY | Snapping and tap-to-center fit the video and "Like the iOS pinwheel". The snap and scroll motion uses Compose defaults, not Base's Decelerate | video/transcript.txt 12:09; time-picker-96a4c2.md:44; motion-timing-77fcaf.md:30; Pinwheel.kt:200, 209 |
| U60 | CONFIRMED | No source gives arrow keys on the pinwheel or stepper | Pinwheel.kt:177-181; time-picker.md:134 |
| U61 | PARTLY | Steps of 15 min are named in the video, and 0..24 h fits "24-hour rotation". 30 days is only example copy | video/transcript.txt 14:05-14:12; time-picker-96a4c2.md:196; TimePicker.kt:98, 161-162 |
| U63 | PARTLY | The row has to grow so the text is not clipped; growing linearly as 48 x fontScale is the library's choice | text-resizing-14427a.md:42-44; TimePicker.kt:175-187 |

### Extra features Base doesn't have (4)

| id | check | finding | evidence |
|---|---|---|---|
| E3 | CONFIRMED | No destructive menu item on the site; red text for destructive actions is given for buttons only. menu.md:103 does not say it is the library's | ref/components-action-button-756216.md:150; Menu.kt:87, 95 |
| E5 | CONFIRMED | The menu page gives no side or placement; only popovers take a "preferred positioning" | popover-752768.md:150; Menu.kt:201 |
| E6 | CONFIRMED | The site caps the count at "99+" only; `max` allows any cap (a cap above 99 breaks "at most 2 digits") | badge-554ab6.md:45, 225, 347; Badge.kt:64, 72 |
| E9 | CONFIRMED | The site uses the pinwheel for time and date-time only; the generic `Pinwheel(columns)` is undisclosed | time-picker-96a4c2.md:40; time-picker.md:52-64; Pinwheel.kt:79-117 |

### Goes against Base or isn't in it, but the docs already say so (10)

| id | check | finding | evidence |
|---|---|---|---|
| C3 | CONFIRMED | The handle label is "Reorder <item>"; the site's label is "Reorder" (disclosed) | draggable-list-3736ac.md:35; list-item-96ccc3.md:404; draggable-list.md:97-98 |
| C5 | CONFIRMED | Checkbox and radio cells are always 24; Base uses 12/16/20 by density (disclosed) | table.md:187; spec pictures assets/e64d34490505, assets/808b7f767264 |
| C19 | CONFIRMED | The pinwheel reads "Hour, 6, 6 of 12"; the site's labels are "6 o'clock", "40 minute", "PM" (disclosed) | time-picker-96a4c2.md:266-320; Pinwheel.kt:182-195; time-picker.md:155-156 |
| C20 | PARTLY | One adjustable element is backed by the Stepper page. What holds: the buttons are taken out of focus, against the time picker page's separate Decrement/Increment stops, and "Increase"/"Decrease" are not the site's words (disclosed) | ref/components-input-control-stepper-*.md:45, 111-128; time-picker-96a4c2.md:284-338; Stepper.kt:128-147; BaseStrings.kt:57-58 |
| U19 | RECLASSIFY | UNSOURCED-DISCLOSED: foundations/color.md says all hex values come from Base Web 18.2.0. The light F3F3F3 matches the divider page picture; the dark 292929 has no site source | kmp/docs/foundations/color.md:5; assets/2e1cb1dc30c9 (dividers F3F3F3); divider.md:61 |
| U49 | RECLASSIFY | UNSOURCED-DISCLOSED: foundations/color.md says all hex values come from Base Web 18.2.0 | kmp/docs/foundations/color.md:5; avatar.md:118-125 |
| U52 | RECLASSIFY | UNSOURCED-DISCLOSED: the doc says the video's scrolling months are not in the library, and that the month arrows follow Base Web | calendar-and-date-picker.md:9, 142-145; video/transcript.txt 3:20-3:29 |
| E1 | PARTLY | The draggable list shows no remove control, but Base 2.0 names a "Remove" action button at the end of a list item. The bare cross before the handle is the library's (disclosed) | ref/base-2-0-buttons-action-button-03fd89.md:162; assets/3924d0d09419; draggable-list.md:62 |
| E2 | PARTLY | Tags may use "all primitive colors" and "can be customized", so extra hues are allowed. Teal and lime are named nowhere on the site; their values come from Base Web (disclosed) | tag-62e25d.md:95, 227; tag.md:91-92 |
| E7 | PARTLY | Default 64 and the status rings are on the site: badge illustrations default to 64, badges come in 40-80, and the Empty state spec names the ring colors and the dark fill. Only making it a code component is the library's (disclosed). "40 only" is wrong | empty-state-402ac7.md:24; assets/3791bd58e0e5; dialog-775209.md:272-277; status-badge.md:6, 62 |

### Already marked in the docs as the library's own choice (first pass, not re-checked)

| item | what the library does | what the sources say (reference checked) | confidence |
|---|---|---|---|
| D1 ListItem trailing width | Trailing gets at most 2/3 of the width: ListItem.kt:320-322; list-item.md:195-196 ("The library does all of this by itself") | Not given (list item page) | high |
| D2 DraggableList dragged row | Shadow ShallowBelow + outline 2 borderSelected: DraggableList.kt:118-120; draggable-list.md:84 ("Base gives no numbers ... In the library"). Note: States page uses 3px borderSelected for selection | Elevation 1.0 page: shadow "when a component is being dragged or lifted", no values | high |
| D3 DraggableList handle/remove icons | 24 contentPrimary in 48: DraggableList.kt:184-189; draggable-list.md:80 | Not given | high |
| D4 DraggableList Move up / Move down actions | DraggableList.kt:165-174; draggable-list.md:101 | Not given | high |
| D5 SectionHeading heading element | Includes trailing label and paragraph: SectionHeading.kt:48; section-heading.md:122-123 | Not given (components-data-display-section-heading-5587b7.md) | high |
| D6 Table accessibility | Header headings, sortable header as button, "Sorted ascending/descending", row as button: Table.kt:158-160, 175; table.md:252-261 | Not given | high |
| D7 Table horizontal scroll with font growth | table.md:261 | Not given | high |
| D8 TreeView values | Row 48, padding 8/4, chevron 16, gap 8, paragraphMedium, indent 16, guides 1 borderOpaque, chevron 90 degrees in 200 ms, children grow in, Button role + Expanded/Collapsed, RTL: TreeView.kt:102-128; tree-view.md:8, 62-83 ("Values of the library"). Undisclosed detail: tween(200) and fadeIn/expandVertically use Compose default easing (FastOutSlowIn), not a Base easing (TreeView.kt:108, 119-120) | Tree view page has usage only; accordion page gives the chevron icons (components-navigation-tree-view-730380.md) | high |
| D9 Menu size limits | Width 200-320, height up to 336, 8 from anchor, 16 from screen edge: Menu.kt:235, 238; menu.md:126-128 | Not given | high |
| D10 Menu screen reader behavior | menu.md:171-174 | Not given | high |
| D11 Calendar field and month arrows from Base Web | calendar-and-date-picker.md:9 "follow Base Web 18.2.0" | Base Web is not one of the counted sources (date picker page locked) | high |
| D12 Pinwheel RTL | Hours stay left of minutes, date moves right, AM/PM left: Pinwheel.kt:123-125; time-picker.md:147-151 ("The site does not mention it") | Not given | high |

## Navigation and surfaces


### Goes against Base, and the docs don't say so (19)

| id | check | finding | evidence |
|---|---|---|---|
| C2 | CONFIRMED | BottomNavigation text stops growing at 130%; the site wants 200%, no clipping, no auto-resize, and has no 130% cap anywhere. Stated as behavior (not as a library choice) in the accessibility doc | code BottomNavigation.kt:113,115; ref resizing:20, :42-45; kmp/docs/accessibility/text-resizing.md:94 |
| C3 | CONFIRMED | TalkBack role is Tab; the site gives "Button in RecyclerView" and no "Tab" in the speech | code BottomNavigation.kt:110; ref bottom-nav:176, :179 |
| C4 | CONFIRMED | Large title gets a second line above 130%; the site says the title truncates after one line and cannot have more (only the general "wrap instead of truncate" rule supports it) | docs navigation-header.md:120-121; code NavigationHeader.kt:189; ref nav-header:82, :85, :147; resizing:44 |
| C5 | CONFIRMED | Dot size and color animate 200 ms with the default easing; motion page: color linear 200, scale acc/dec 500 | code PageControl.kt:126-127; ref motion:151, :157 |
| C6 | CONFIRMED | PageControl is exposed as a seek control and never says "Tab", although the doc says it does; the swipe-to-adjust action matches | code PageControl.kt:107-113, foundation/Adjustable.kt; docs page-control.md:116; ref page-controls:141-144 |
| C7 | CONFIRMED | Overflow loading draws one 280x36 placeholder; the site shows one placeholder per part with "Next" still visible | code Pagination.kt:175; ref pagination:103 (img 3f4b05e6ae2d) |
| C8 | PARTLY | The picked page in the list has a 3 outline: the pagination picture shows a gray fill instead, but the Menu "Active" state shows the outline and the doc says it follows the Menu. A conflict between site pages, not an invention. Fixed on 2026-12-12: the lists of a select now fill the picked option gray (DesignTest.aSelectFillsItsPickedOptionGray) | ref pagination:116 (img 88d47e4c186d); menu:61-64 (img 8ea09e2e875f); docs pagination.md:104 |
| C9 | CONFIRMED (low) | Intrinsic tabs get padding after the last tab too, so at the end of the scroll the last tab does not meet the screen edge | code Tabs.kt:137; ref tabs:73, :133-134 (img fa756664f301, leading margin only); docs tabs.md:151 |
| C12 | CONFIRMED | Heading keeps 64 clear for the X even when the X sits on the artwork; the spec pictures run the heading to the side padding | code Dialog.kt:293; ref dialog:520 (img 3af2bd4c8845), :522 (img da2c07ece789) |
| C13 | CONFIRMED | Default name of the FSM X is "Close"; the site says "Cancel". The annotations page's "Close" is a sheet example | code Sheet.kt:528; ref fsm:103, :136-158; annotations:120 |
| C15 | CONFIRMED | primaryText is required; the site allows a popover with only the X (close button OR text button) | code Popover.kt:69; ref popover:217-218, :221 (img 997e77e1e326), :321 |
| C16 | PARTLY | With reduced motion the popover fades in 200 ms linear: that is the generic opacity enter, but the popover's own fade is 100 ms and reduced motion asks for a 100 ms crossfade, so the mismatch holds | code foundation/AnchoredPopup.kt:134-140; ref motion:45, :129; popover:279 (img e1e0d559c019) |
| C17 | CONFIRMED | The X is read after the buttons (the scrolling column is a traversal group); doc and site put it right after the text | code Popover.kt:117, :163-168; Compose foundation Scroll.kt:515; docs popover.md:189; ref popover:413-418 |
| C19 | CONFIRMED (low) | Description always allows 3 lines and has no setting; site default is 2, maximum 3 | code Popover.kt:135; ref popover:258-261 |
| C20 | PARTLY | Fill #282828 (backgroundInverseSecondary) matches the drawn fill of every spec picture (pixel 40,40,40), but the picture's label says backgroundInversePrimary and a note says InverseBackgroundTeriary. The site contradicts itself; the doc does not mention the conflict | code Tooltip.kt:70; ref tooltip:336 (img db26253c95a2), :339; docs tooltip.md:131 |
| C21 | CONFIRMED | A tooltip with an X never times out; the site keeps the 5-7 s timeout and adds the Close button | code Tooltip.kt:80; ref tooltip:113-115, :189-194 |
| U20 | RECLASSIFY | Contradicts, not just unsourced: the highlight moves and resizes in 200 ms easeOut, while the motion page gives acc/dec 500 for position and scale changes | code Tabs.kt:92; ref motion:151, :153 |
| U35 | RECLASSIFY | Contradicts by measurement: the only picture with an accessory shows about 20-24 between it and the first button, not 8 | code Dialog.kt:205; ref dialog:541 (img 79698634c63b, measured) |
| U42 | RECLASSIFY | Contradicts by measurement: the X center is about 34 from the top and end edges (img 329755470835; about 37 in img c533b20a8c6e), the library puts it at 24 (48 target flush in the corner) | ref popover:182, :139; code Popover.kt:163-167 |

### Not in Base, and not marked as the library's choice (34)

| id | check | finding | evidence |
|---|---|---|---|
| U1 | CONFIRMED | Wide bottom nav spacing (12 icon-label, 16 at the ends) is given nowhere; the spec pictures are narrow only | code BottomNavigation.kt:78, :113; ref bottom-nav pictures (img 2ed00977e1f4) |
| U2 | CONFIRMED | "One short word", "names of places, not actions": the site says only short and concise | docs bottom-navigation.md:87-88; ref bottom-nav:103 |
| U4 | CONFIRMED | Crossfade split at 0.6 of the collapse; the site only says it collapses and expands | code NavigationHeader.kt:126, :137, :182; ref nav-header:62-70 (img 3d714518b389) |
| U5 | PARTLY | 130% cap on the collapsed title has no source; but "the doc does not say" is wrong: the accessibility doc lists it (as behavior, not as a library choice) | code NavigationHeader.kt:131; kmp/docs/accessibility/text-resizing.md:94 |
| U6 | CONFIRMED | iOS centered title kept 8 from the actions: the picture draws the title area right up to the action targets, with no gap; only Android's 8 after the leading action is drawn | code NavigationHeader.kt:161-162; ref nav-header:155 (img 25c6c61989d9) |
| U7 | PARTLY | Android 48 circle follows from "tertiary buttons" + Button Medium icon-only 48 x 48; the iOS 44 circle is not given | ref nav-header:163 (img f218e4952e24); docs button.md:178; code NavigationHeader.kt:223 |
| U8 | PARTLY | "No period" is backed (headlines omit periods) and "at most two trailing actions" is on the page; "one short word" (button page says 1-3 words) and "move the rest into a Menu" are not | ref punctuation:277; nav-header:20; button:296; docs navigation-header.md:124, :157-159 |
| U9 | PARTLY | The Type-and-color picture draws a soft shadow below the pill (fades over about 20 below, offset down), which matches ShallowBelow (0 4 16, 12%) by measurement; the token is not named | ref page-controls:96 (img 32aa3577156d, measured); code PageControl.kt:91; theme/BaseElevation.kt:19 |
| U10 | CONFIRMED | The site says dots shrink "on both sides" with more than 5 pages but gives no sizes for that case; applying its 4/6 rule to both sides would give 4-6-8-6-4, not the library's 6-8-8-8-6 | ref page-controls:19, :90 (img 347084b670b7); code PageControl.kt:122-126 |
| U11 | CONFIRMED (low) | First page on the right in RTL is not on the page; only other components mirror for RTL | ref slider:75; nav-header:77-78; docs page-control.md:111 |
| U12 | PARTLY | "As many 48 cells as fit, up to 9" follows the site (pages depend on viewport width, max 9, 48 targets, 5 numbers at 390); only skipping even counts (6, 8) is the library's | ref pagination:131-132 (img e8af5f1c09fc), :140-141, :170 (img ba668209c7cc); code Pagination.kt:80-81 |
| U13 | CONFIRMED | No "…" appears on the page or in any of its pictures or examples; the gap algorithm is invented | code Pagination.kt:286-297; ref pagination:152-159 (examples) |
| U14 | PARTLY | Scrolling when long is sourced (menu text; the Active picture shows 4 options and a scrollbar); the 280 limit and the start position are not | ref menu:14; pagination:116 (img 88d47e4c186d); code Pagination.kt:231 |
| U17 | CONFIRMED | 130% cap on CompactPagination has no source (it is listed as behavior in the accessibility doc) | code Pagination.kt:179; kmp/docs/accessibility/text-resizing.md:94; ref resizing:20 |
| U18 | PARTLY | Infinite scrolling and "load more" are on the page; only the concrete pieces (Spinner as last item, secondary "Load more" button) are the library's | ref pagination:40-46; docs pagination.md:26-27 |
| U19 | CONFIRMED | Every SideNavigation spec value is unrecorded: the doc says they come from Figma and coverage lists frame 21154-261467, but DesignTest and coverage record none; the site page is usage only | docs side-navigation.md:8, :74-80; kmp/docs/coverage.md:291; ref side-nav (44 lines, no specs) |
| U21 | CONFIRMED | With reduced motion the highlight jumps; the motion page asks for a 100 ms crossfade for larger movements | code Tabs.kt:92; ref motion:45 |
| U22 | CONFIRMED | Auto-scroll of the tab row (200 ms, default easing) is given nowhere | code Tabs.kt:105 |
| U23 | CONFIRMED | Dot badge 3 after the label and raised 4: neither the tabs page nor the badge page places a hint badge on a tab (only icon 20 + 8 and badge small 20 + 8 are drawn) | code Tabs.kt:147-153; ref tabs:140 (img 0d94e24f7a9f); badge:36-92 |
| U24 | CONFIRMED | Swipe-down closes the sheet; the sheet's dismissal list has no swipe and swipes only change its height | code Sheet.kt:305; ref sheet:110-116, :125-131 |
| U26 | CONFIRMED | The 200 ms wait before a refused sheet comes back is given nowhere | code Sheet.kt:315-318 |
| U27 | CONFIRMED | Header actions capped at 2/5 of the width is given nowhere | code Sheet.kt:474 |
| U29 | CONFIRMED (low) | Collapsed 20% is a pick inside the site's 10-30% range; no default is given | code Sheet.kt:126; ref sheet:141 |
| U30 | PARTLY | Names and three-way split follow the site (Minimized / Half-screen / Full-screen; ranges 10-30 and 40-80); the 30-40 gap and the edge at 80 are the library's, and a Middle at exactly 80% reads "Full screen" | code Sheet.kt:419; ref sheet:141-142, :369-371 |
| U31 | CONFIRMED (low) | Stacked gap 10 is not labeled; the picture measures about 11 below a 44 status bar (the site names the iOS 13 card style, but no number) | code Sheet.kt:138; ref fsm:10, :131 (img 76bd8028370a, measured) |
| U32 | PARTLY | labelLarge is backed (measured cap 13 = 18 px type; the nav header labels its bar title "Label large"); 64 at each side and the 130% cap are not | ref fsm:131 (img 76bd8028370a); nav-header:163 (img f218e4952e24); code Sheet.kt:584-589 |
| U33 | CONFIRMED | Immersive header 48 on iOS is not given; the unlabeled overview puts the X center about 21 below the status bar on both platforms, closer to 44 than 48 | code Sheet.kt:582; ref fsm:32 (img 824952f1297c, measured); nav-header:155 |
| U34 | CONFIRMED | The dialog page has no loading state, so disabling its dismiss button is invented | code Dialog.kt:202; ref dialog (no "loading") |
| U36 | CONFIRMED | Description plus own content together: the site swaps the paragraph for custom content (one or the other); the doc's anatomy says "or" too | code Dialog.kt:299-309; ref dialog:142-144; docs dialog.md:143, :234 |
| U37 | CONFIRMED | No shake and jumping height changes under reduced motion; nothing on the dialog page, and the motion page only gives the 100 ms crossfade | code Dialog.kt:168, :250; ref motion:45; dialog:181 |
| U38 | CONFIRMED (low) | Wide dialog X without artwork at 16 from the top: only the wide case with artwork is drawn (12/16) | code Dialog.kt:226; ref dialog:528 (img e419571f90be), :524 (img 6ce4c0e15b2a) |
| U39 | CONFIRMED (low) | KDoc limits corners to non-modal dialogs; the site has no such condition. KDoc wording only: the code allows corners for modal dialogs too | code Dialog.kt:101, :149; ref dialog:392-395 |
| U43 | CONFIRMED (low) | The 160 minimum of the width cap is not on the page (only 50% of the screen minus gutters) | code Tooltip.kt:89; ref tooltip:295, :303 |
| FAB note | CONFIRMED | The "icon 24" is on line 110, not 112 (112 is IconButton, icon 20). The code draws the FloatingHeaderButton icon at 20 and navigation-header.md says 20 | docs floating-action-button.md:110; code NavigationHeader.kt:298; docs navigation-header.md:178 |

### Extra features Base doesn't have (2)

| id | check | finding | evidence |
|---|---|---|---|
| E2 | PARTLY | Header text actions are tertiary buttons and Base buttons have a disabled state (discouraged), so the state is not invented; it is not disclosed and the header page shows none | ref nav-header:163 (img f218e4952e24); button:161-175; code NavigationHeader.kt:253, :272 |
| E3 | CONFIRMED | `maxDots` is an undisclosed setting; the site only recommends at most 5 dots | code PageControl.kt:71, :74; ref page-controls:26; docs page-control.md:96 |

### Goes against Base or isn't in it, but the docs already say so (6)

| id | check | finding | evidence |
|---|---|---|---|
| C10 | CONFIRMED | On phones the dialog always keeps 16 free; the site sits it flush with the status bar / home indicator. Disclosed | ref dialog:343-349, :376-387; docs dialog.md:233 |
| C11 | CONFIRMED | TalkBack order differs from the site's. Disclosed. Only matters when the artwork has a label (decorative by default); the site's item 2 text is itself inconsistent | ref dialog:540-582; docs dialog.md:270-271 |
| C14 | CONFIRMED | Drawer has no shadow; both elevation pages give overlays a shadow. Disclosed as a library value | code Drawer.kt:71-78; ref elev2:138-144; docs drawer.md:74, :81 |
| C18 | PARTLY | A non-modal popover swallows the outside tap. Real and disclosed; the site only says non-modal does not block, no page says the tap must pass through, so it is a tension rather than a direct contradiction | code foundation/AnchoredPopup.kt:98-99, :122; docs popover.md:175; ref popover:162-170 |
| E1 | CONFIRMED | `selectedIcon` is an extra; disclosed ("Base uses the same one in both states") | docs bottom-navigation.md:60 |
| E4 | CONFIRMED | Disabled tab is an extra; disclosed | docs tabs.md:142 |

### Already marked in the docs as the library's own choice (first pass, not re-checked)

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

## Feedback, progress and charts


### Goes against Base, and the docs don't say so (16)

| id | check | finding | evidence |
|---|---|---|---|
| C1 | CONFIRMED | `High` warning banner: code uses `contentPrimary` (light gray in dark mode) for icon and text; Base uses `ContentOnColorInverse` (black), dark picture shows black text. The doc table says the Base token, the next line says the library differs | code components/Banner.kt:166; docs banner.md:168, :174; img 3840756be382 (label), img 709269d8cd20 (dark, black text sampled 000000 at the icon) |
| C4 | CONFIRMED | Doc says 0 from the text to the button edge (16 to the label); code has 8 to the edge (24 to the label), which matches Base's 8. Doc line is wrong | docs snackbar.md:144; code components/Snackbar.kt:318, :324; img c6ed54488caa ("8" between text and Undo) |
| C5 | PARTLY | Snackbar treats exactly 600 as wide. The snackbar page says 600 is narrow, but Base's own grid page puts 600 in Medium, so Base is inconsistent; the library follows the grid page without saying so | ref components-feedback-status-snackbar-72a605.md:167, :174; ref design-language-visual-styles-layout-grids-785d5f.md:146 ("Medium, 600 to 1135"); ref components-action-button-dock-46ed03.md:94, :98; code components/Snackbar.kt:291 |
| C6 | CONFIRMED | `PlaceholderGroup` sets an indeterminate progress range, so it gets a progress-bar role; Base: Trait static text (VoiceOver), Role n/a (TalkBack) | code components/Placeholder.kt:97; ref components-data-display-placeholder-48ea86.md:88, :105 |
| C7 | CONFIRMED | `PlaceholderGroup` relies on a live region only, which Compose for iOS ignores, and has no `Announcement`; VoiceOver does not say "Loading" on arrival although Base asks for it and the doc claims it | code components/Placeholder.kt:92-99; code foundation/Announce.kt:13; ref components-data-display-placeholder-48ea86.md:89; docs placeholder.md:103-104 |
| C10 | PARTLY | The library's `contentTertiary` matches the rendered not-started dot: removing the spec's pink overlay (black->2C030B, white->F8CFD7) gives exactly 5E5E5E. Only the conflict with the "borderOpaque" label stays undisclosed | img 526fbd594ff8 (dot 774E56 sampled at 356,687); code components/ProgressSteps.kt:173; docs progress-steps.md:126 |
| C11 | CONFIRMED | Error step draws a plain "!" in the red circle; Base shows a white alert triangle. The doc even calls it the "alert icon", which is Base's name for the triangle | code components/ProgressSteps.kt:182; img 506c5dddce85 (zoomed: triangle); ref components-feedback-status-banner-199f68.md:55-57 (asset "alert" = triangle, img 2e21fe9952a3); docs progress-steps.md:100 |
| C12 | CONFIRMED | Indeterminate pulse grows from empty with fixed soft edges of 0.25; Base's table keeps the transparent stops at the sides while the opaque stop moves out, and the spec picture is a sharp triangle from 0.2 to 0.8 (sampled). Neither matches the library | code components/ProgressBar.kt:167-172; ref components-data-display-progress-bar-6799d2.md:160-161; img cc6209fe8652 (profile sampled: transparent 0.2 and 0.8, peak 0.5) |
| C13 | CONFIRMED | Chooser table: candlestick only "over time" (Base: static); stacked bar and waterfall also "not over time" (Base: over time only); heatmap only over time, histogram/scatter/bubble only not over time (Base: either) | docs charts.md:28-36; img d3a48abca0a0 (pill fills sampled: Candlestick FFFFFF, Stacked bar and Waterfall E8E8E8, Heatmap/Histogram/Bubble/Scatter 333333; legend white = static, gray = yes, dark = either); ref components-data-tables-charts-61b6c1.md:53-54 |
| C14 | CONFIRMED | Waterfall said to be "measured": gains `positive` 3AA76D, losses `negative` EA6B6B; Base's waterfall picture renders gains 49CB80 and losses F25138 | docs charts.md:99, :124; img 84bc305d1856 (sampled 49CB80 at 300,320, F25138 at 450,270); ref components-data-tables-charts-61b6c1.md:88-89 |
| C15 | CONFIRMED | Comparison sample draws last week in `series[0]` with 3-on-3 dashes; Base draws the earlier line in the second series color (turquoise) as round dots | docs charts.md:276-278; img cce1de92789c, img aed9f9336911 |
| C16 | CONFIRMED | Histogram rule says "Bars touch" while its own spec row says gap 1; Base's picture has a 1 gap (2 px at 2x, sampled) | docs charts.md:50, :114; img 224e7977e0e2 (gaps at x=300-301, 450-451 ...) |
| U8 | RECLASSIFY | Contradicts rather than lacks a source: the next snackbar slides and fades in on top of the one leaving; Base's Motion page says moving elements never overlap and "Don't fade up incoming elements on top of elements that are fading out" | code components/Snackbar.kt:220 (and SnackbarState.show sets the next `current` right after the first finishes); ref design-language-motion-motion-116184.md:83, :90, :95; ref components-feedback-status-snackbar-72a605.md:88 |
| U26 | RECLASSIFY | Contradicts rather than lacks a source: Base times size changes (quintic ease-in-out, 500 ms) and reduced motion (100 ms crossfade); the library uses Compose default springs. Correction: under reduced motion the code drops the expand and only fades (default spring), it is not "the same" | code components/ProgressSteps.kt:153-158; ref design-language-motion-timing-77fcaf.md:25; ref design-language-motion-motion-116184.md:45 |
| U36 | RECLASSIFY | Contradicts: the label example "12k" breaks Base's numbers rule "Don't abbreviate large numbers with K, M, or B ... even when space is tight". "40%" is sourced; title and one-format rules stay unsourced | ref design-language-content-numbers-808e2f.md:12, :67-68, :98; docs charts.md:94-95 |
| E4 | RECLASSIFY | Clickable steps are backed ("Click events are given to the TextViews"); what contradicts is the Button role the library gives them, since Base says they "aren't actually buttons" | ref components-data-display-progress-steps-82716e.md:123; code components/ProgressSteps.kt:127; docs progress-steps.md:169 |

### Not in Base, and not marked as the library's choice (32)

| id | check | finding | evidence |
|---|---|---|---|
| U1 | PARTLY | Base's general guide backs announcing dynamic content that appears (alerts, toasts, snackbars); still unsourced: a polite live region on every banner (several per screen against "avoid more than one"), and the advice to use a System banner for feedback to a tap, which the system banner rules forbid | ref system-principles-mobile-screen-readers-mobile-screen-readers-40613e.md:104; ref system-principles-mobile-screen-readers-talkback-519906.md:313; code components/Banner.kt:182, :211; docs banner.md:189-190, system-banner.md:96 |
| U2 | RECLASSIFY | Not only unsourced: Base says banner button colors follow the background token and must be made to work on a custom background; the library keeps the status hue and offers no way to change it, while the doc asks people to check that contrast | ref components-feedback-status-banner-199f68.md:147-148, :178; code components/Banner.kt:173-179; docs banner.md:134-135 |
| U3 | PARTLY | Most rules have stronger sources than the auditor found: banners "remain until dismissed, or the state ... is resolved" (flat statement), forms pair inline errors with message components, "Don't stretch them edge-to-edge" with a 16 default inset. Only the MUST wording over "usually"/"can" remains | ref components-feedback-status-feedback-status-48c92c.md:39; ref patterns-patterns-input-forms-764ae2.md:13; ref components-feedback-status-banner-199f68.md:5, :88, :128-135; docs banner.md:122, :126-127 |
| U5 | PARTLY | The system banner page gives no inset without icon or trailing button (all its pictures have both, both are optional); 16 equals Base's phone grid margin, so it is a reasonable reading but not stated | ref components-feedback-status-system-banner-9522f7.md:20 (img 671eb2b93e95), :154 (img c1fd1730aa6b), ref design-language-visual-styles-layout-grids-785d5f.md:144-145; code components/Banner.kt:310, :327; docs system-banner.md:113 |
| U6 | PARTLY | Swiping away is sourced, and the 500 ms quintic ease-out spring-back matches the Timing page ("snapping ... after being released from a drag"); still unsourced: up-only, the -60 threshold (raw px, so density dependent) and -800 px/s fling | ref components-feedback-status-snackbar-72a605.md:96; ref design-language-motion-timing-77fcaf.md:30; code components/Snackbar.kt:245-249 |
| U7 | PARTLY | The entry fade (linear 200 ms with the slide) is Base's "Position and opacity" pattern; the exit fade (linear 400/200 ms with the slide) is unsourced (that pattern exits with a fade only, the snackbar page with a slide only) | ref design-language-motion-motion-116184.md:133, :142-143; code components/Snackbar.kt:214-219 |
| U9 | CONFIRMED | Spinner track `backgroundTertiary`: near white on the dark container as pictured, but dark (#383838 range) on the light container in dark mode; no source for dark. The doc's "track near white" under "light and dark" is wrong for dark | code components/Snackbar.kt:306; img 89114820ec4d (light only); docs snackbar.md:150-154 |
| U10 | CONFIRMED | "MUST confirm with another snackbar" (Base: good practice) and "best one word" (Base: brief and concise; buttons 1-3 words) are raised or added | ref components-feedback-status-snackbar-72a605.md:66, :155 ("brief and concise"); ref components-action-button-756216.md:296; docs snackbar.md:121-122 |
| U11 | CONFIRMED | Several toasts at once, new ones below; the toast page has no visuals and no stacking rule | code components/Toast.kt:64, :73; docs toast.md:98; ref components-feedback-status-toast-87b3d6.md (whole page) |
| U12 | CONFIRMED | Toast host in the top end corner; the toast page gives no position (the corner placements on the snackbar page are snackbar options) | code components/Toast.kt:97; docs toast.md:31, snackbar.md:22; ref components-feedback-status-snackbar-72a605.md:186 |
| U13 | CONFIRMED | Focus not moving and the X reading "Close" have no toast source (Base messaging components say "Dismiss"; a snackbar with a button takes focus). Note: announcing the toast IS sourced by the general guide | docs toast.md:105-106; ref system-principles-mobile-screen-readers-mobile-screen-readers-40613e.md:104; ref components-feedback-status-banner-199f68.md:270 |
| U15 | PARTLY | Undo/Retry are Base snackbar button uses and the toast page has no actions, so the row is an inference; Base never maps toasts to snackbars for this | ref components-feedback-status-snackbar-72a605.md:73-78; docs toast.md:17 |
| U16 | PARTLY | Mostly sourced by a picture the auditor did not open: Base's narrow example has paragraph skeleton lines 8 apart, corners 4, last line 62% of the others; list example lines are 16 high. Still unsourced: the 2-line default (Base's two-line list item is 2 apart with the FIRST line shorter) and 16 for paragraph lines (picture: 14) | img f71a27196667 (placeholder-48ea86:62; sampled: lines 28 px high, 16 px gaps, widths 430/430/268 px, corner about 8 px), img 0b208a8df274 (32 px lines, 4 px gap, corner about 8 px); code components/Placeholder.kt:77-83 |
| U17 | CONFIRMED | Default radius 8 has no source; the spec block has square corners and the examples use 4 (text) and about 12 (cards) | img 8d31f90e1cb9 (corner sampled square), img 2abe4ed085e5 (about 8 px and 24 px corners); code components/Placeholder.kt:42 |
| U18 | PARTLY | The 100 ms linear fade-out is Base's default opacity exit, and Base allows a short 100 ms crossfade when one is needed; it still overlaps the 500 ms fade-in, against "use clean fades", and the doc cites only the 500 | ref design-language-motion-motion-116184.md:90-91, :129; code theme/BaseTransitions.kt:97; docs placeholder.md:97 |
| U19 | PARTLY | "Not for long waits, show progress and a reason" is backed (placeholders for short waits; progress: explain why); an empty state after a failed load is pictured. Still unsourced: "Banner for a part" | ref components-data-display-placeholder-48ea86.md:24; ref components-data-display-progress-circle-6945cd.md:103-104; img 0b7452d88a97; ref components-data-display-progress-bar-6799d2.md:151; docs placeholder.md:79-82 |
| U20 | PARTLY | Not annotated, but consistent with the spec pictures: bar bottom to glyph top sampled 14.5 (small), 18 (medium), 18.5 (large), 12 and 12.5 (segmented) pt, which give 12/14/14/8 with a normal ascender inset. Exact check needs font metrics; the doc does not say the values are measured | img 571e7048b44b, cc6209fe8652, 0ba8bae001dd, aaf8b6a69db7, 8c3360c8007e; code components/ProgressBar.kt:94; docs progress-bar.md:131 |
| U21 | PARTLY | "Below a header" is backed (top of a screen, bottom edge of a sheet header); "above a button dock" is not, and Base ties placements to no size | ref components-data-display-progress-bar-6799d2.md:42-45, :100; code components/ProgressBar.kt:40 |
| U22 | PARTLY | Base asks for labels on progress components, and TalkBack labels must say what the element is, so a goal bar must not read "Loading"; only the MUST wording is the library's | ref system-principles-mobile-screen-readers-screen-reader-content-29d15f.md:118-119; ref system-principles-mobile-screen-readers-talkback-519906.md:63; docs progress-bar.md:160-162 |
| U23 | PARTLY | Not annotated, but consistent with the pictures: ring bottom to glyph top sampled 14 / 16.5 / 15 / 23 pt, which give 12/12/10/16 with normal ascender insets; pill padding follows from the annotated widths (e.g. 78) and the label width. Undisclosed as measured | img 1de649dbedcd, e997c2e91b68, 12765e255843, f64641c3ede3; code components/ProgressCircle.kt:55-64; docs progress-circle.md:88-93 |
| U24 | CONFIRMED | Gap 8 between pill artwork and label is not annotated; the picture shows about 10.6 pt between the visible car and the digit, compatible with 8 between frames but not proof | img a8c91effce2f (sampled at y 815-865); code components/ProgressCircle.kt:194 |
| U25 | CONFIRMED | "MUST show one circle" raised from "In general" / Do / Caution | ref components-data-display-progress-circle-6945cd.md:89-95; docs progress-circle.md:100 |
| U27 | CONFIRMED | Text-to-buttons 8 and 6 below the content are not annotated; the picture gives roughly 6-8 for both, not exact | img 526fbd594ff8 (text 486-511, buttons 532-603, next row text 669-698 px); code components/ProgressSteps.kt:159; docs progress-steps.md:137-138 |
| U29 | CONFIRMED | "MUST have exactly one active step" has no source | ref components-data-display-progress-steps-82716e.md (no such rule); docs progress-steps.md:112 |
| U30 | CONFIRMED | Base names no default divergent scale; blueYellow is only shown first and built from the primary colors | ref components-data-tables-charts-61b6c1.md:517-522, :562-567; img 3383db624111; code theme/BaseChartColors.kt:13, :110; docs charts.md:192 |
| U31 | CONFIRMED | "Flat ends only, no 3D" is not in Base's text; pictures merely show flat bars | ref components-data-tables-charts-61b6c1.md (no rule); docs charts.md:44 |
| U32 | PARTLY | Base offers "No Legend" versions of its single-series charts, which backs leaving the legend out; but it also shows one-series charts with a legend, so "leave it out" is stronger than "might not need" | ref components-data-tables-charts-61b6c1.md:13, :73, :75, :97, :99, :109, :121; img f97dd59737c6; docs charts.md:73 |
| U33 | CONFIRMED | Axes "required" and grid "recommended" are the library's (Base: decide; sparkline has no labels) | ref components-data-tables-charts-61b6c1.md:13, :216; docs charts.md:74-76 |
| U34 | CONFIRMED | Touch value MUST, "at most 5 slices", "same way in the whole app", the arrow are raised or added. Worse for "blue means links": Base's Link page makes links `contentPrimary` (black), so that part contradicts | ref components-data-tables-charts-61b6c1.md:22, :272, :474; ref components-action-link-407fe0.md:139-144; img 3383db624111 (+/-); docs charts.md:59, :81, :84, :88, :299 |
| U35 | PARTLY | Treemap drill-down is sourced ("supports the drill-down feature"), Base's scatter picture includes a trend line, and the stacked-bar baseline point follows from Base's 100% stacked text; "the only line that is smooth" and the exact wordings stay the library's | ref components-data-tables-charts-61b6c1.md:229, :290, :294; img 16dd39c1f5d3; docs charts.md:46, :51, :61, :63 |
| U37 | CONFIRMED | Base's chart page names only the Data table as an alternative; the large number, DescriptiveRating and progress rows are the library's | ref components-data-tables-charts-61b6c1.md:148-152; docs charts.md:16-19 |
| U38 | CONFIRMED | Code samples use heights 200/160, insets 8/24, label offsets 8/4, dashes 3 on 3; none sourced (the dashes also differ from Base's round dots, see C15) | docs charts.md:216-279 |

### Extra features Base doesn't have (4)

| id | check | finding | evidence |
|---|---|---|---|
| E1 | PARTLY | Success/failure toasts are sourced; the colored fills are listed under the doc's "values of the library" disclaimer, so disclosed; Information and Warning variants remain unsourced and the Variants section itself carries no disclaimer | ref components-feedback-status-toast-87b3d6.md:5, :18; docs toast.md:50-57, :81, :91; code components/Toast.kt:58 |
| E2 | PARTLY | A way to close is required by "can remain until dismissed"; the X's look is disclosed under the doc's disclaimer; making every toast closeable by default is the library's choice | ref components-feedback-status-toast-87b3d6.md:5; docs toast.md:81, :90; code components/Toast.kt:60 |
| E3 | PARTLY | Base's examples do use text-line skeletons with consistent metrics (see U16), so the helper copies a Base pattern; as an API it is still an addition | img f71a27196667, img 0b208a8df274; code components/Placeholder.kt:75-83 |
| E5 | CONFIRMED | Hard error for step counts Base does not publish is a library API choice (borderline plumbing; it does stop invented colors) | code theme/BaseChartColors.kt:140-149; docs charts.md:185-186 |

### Goes against Base or isn't in it, but the docs already say so (6)

| id | check | finding | evidence |
|---|---|---|---|
| C2 | CONFIRMED | Base wants modals under the system banner (pending engineering); the library lets sheets, dialogs and full-screen modals cover it. Disclosed | ref components-feedback-status-system-banner-9522f7.md:117-119; docs system-banner.md:135-136 |
| C3 | CONFIRMED | Snackbar with a button: Base moves focus to it, says "Actions available", puts Undo and Dismiss in the actions menu; the library does none of this, the button is its own element, and the timer stops whenever a screen reader runs. Disclosed | ref components-feedback-status-snackbar-72a605.md:283-290, :314-324; code components/Snackbar.kt:192; docs snackbar.md:182-185 |
| C8 | CONFIRMED | Steps read "title, state, Step n of m" with no list semantics; Base: VoiceOver "Step 1 of 3, title, state", TalkBack "title, 1 of 3, in list, 3 items, state". Disclosed | code components/ProgressSteps.kt:129-131; ref components-data-display-progress-steps-82716e.md:101-109, :128-139; docs progress-steps.md:160-162 |
| C9 | CONFIRMED | Around any custom `marker` the line stops where a 36 circle would, leaving a gap (10 to 11 per side for a 14 to 16 marker); Base's path runs into the dots and the square stop. Disclosed | code components/ProgressSteps.kt:111, :119-121; img 526fbd594ff8; ref components-data-display-progress-steps-82716e.md:59 ("frame clipping so the lines can connect"); docs progress-steps.md:105 |
| D2 | PARTLY | (disclosed item) Base backs giving more time where people must act: "Some users with disabilities need more time to read or interact"; 7000 ms for any button is still the library's pick | ref components-feedback-status-snackbar-72a605.md:48; ref system-principles-building-a11y-first-a11y-first-process-4462ce.md:287 |
| D13 | PARTLY | (disclosed item) Base does ask for alt text on graphs, so docs charts.md:300 "Base gives no screen reader text for charts" is wrong; what to put in it and the Table fallback stay the library's | ref system-principles-alternative-text-alternative-text-13cca1.md:88, :96; docs charts.md:300 |

### Already marked in the docs as the library's own choice (first pass, not re-checked)

| item | what the library does (code file:line, doc file:line) | what the sources say (reference file checked) | confidence |
|---|---|---|---|
| Banner button fill hue steps | Banner.kt:173-178 c100 / c200 / c700 / c300; banner.md:172-173 "The library picks it" | pictures show relative lightness only | medium |
| Snackbar: 7000 ms whenever there is a button | Snackbar.kt:113-117; snackbar.md:165 | ref snackbar-72a605 ties 7 s to length; nothing about buttons | high |
| Snackbar: Android recommended timeout | Snackbar.kt:195 `calculateRecommendedTimeoutMillis` can exceed the 7 s maximum; disclosed in snackbar.md | ref snackbar-72a605: 3 to 7 s | high |
| Snackbar: modals cover it | snackbar.md:175 | not in ref snackbar-72a605 | high |
| Snackbar exit timing cites the wrong page (note) | snackbar.md says exit is the library's; the values (400 ms ease-in on timeout, 200 ms responsive on dismiss) are in ref timing-77fcaf, so they are sourced, while ref snackbar-72a605 says 1000 ms quintic ease-out. The doc should cite the Timing page and the conflict | timing-77fcaf vs snackbar-72a605 | high |
| Toast Specs table | toast.md:81-94 "These are the values of the library": width 288, corners 12, padding 16, DeepBelow, spacing, type, X 16 in a 24 target (below the 48 touch guidance), status fills, fade 200/100, 5000 ms | ref toast-87b3d6 gives none of these | high |
| Placeholder under reduced motion | placeholder.md:99 still block | Motion page 116184: static counterparts for non-essential motion; whether loading indicators are essential is not said | medium |
| ProgressBar animates to a new value | progress-bar.md:141: 500 ms decelerate | ref progress-bar-6799d2 gives the indeterminate timing only | high |
| ProgressCircle/Pill animate to a new value | progress-circle.md:132: 500 ms decelerate | ref progress-circle-6945cd: no timing | high |
| Spinner speed | ProgressCircle.kt:220-223 one turn per second, linear; progress-circle.md:131 | ref progress-circle-6945cd: no speed | high |
| XLarge pill | progress-circle.md:93 the XLarge pill uses the Large values | the spec has no XLarge pill | high |
| Chart lines and text in the dark theme | charts.md:126-128: grid `borderOpaque`, axis and text `contentTertiary`, title `contentPrimary`, gaps `backgroundPrimary` | ref charts-61b6c1 shows the palette on dark (43f59bd69fa1) but no dark chart parts | high |
| Chart accessibility text and contrast math | charts.md:170-172 contrast "Calculated from the hex values, not from Base"; charts.md:300-301 contentDescription content and Table fallback ("Base gives no screen reader text"); charts.md:282-283 RTL | ref charts-61b6c1 accessibility covers color only | high |

## Content and accessibility docs


### Goes against Base, and the docs don't say so (10)

| id | check | finding | evidence |
|---|---|---|---|
| C1 | CONFIRMED | "MUST use only these" turns the site's example list into a closed list; site itself recommends "couldn't" and uses "won't", and the library and docs use "couldn't". | doc content/ui-text-rules.md:70; ref design-language-content-contractions-3083fb.md:18-22; ref design-language-content-messages-000786.md:65; code theme/BaseStrings.kt:70 |
| C2 | PARTLY | Site is split: content pages say "hr (not h)", "min (not m)", but the time picker anatomy image shows the stepper as "0 h 00 m", so the library default h/m is backed by the component page. Only point left: the doc does not say the content pages want hr/min for this control. | ref components-input-control-time-picker-96a4c2.md:26 (assets/095c8bb51058.png); ref design-language-content-time-266429.md:102-103; ref design-language-content-abbreviations-2333c9.md:122-123; doc content/numbers-dates-money.md:67,131 |
| C3 | PARTLY | The "shouting" reason is on the site, and the punctuation page says "Avoid" exclamation points. Only the strength holds: the push page says "sparingly" and messages.md drops the "truly worthy of excitement" exception (kept in punctuation-and-style.md:47). | ref design-language-content-messages-000786.md:291; ref design-language-content-punctuation-753d46.md:12,238-239; doc content/messages.md:173 |
| C4 | PARTLY | Site table is ambiguous (Do "[FIRSTNAME], take a quick selfie (name < 6)", Don't "Take a quick selfie (name > 6)"); the doc's "name only when short" is one plausible reading, so a contradiction is not proven. "Usually at the start" is a small generalization of "where it's least likely to be truncated". | ref system-principles-content-principles-writing-for-users-03856f.md:233-238; doc content/writing-principles.md:108-118 |
| C5 | PARTLY | Escape rule is sourced: all screen readers have an escape gesture and modals should use it. Only the TalkBack gesture-table wording differs: the site says TalkBack down-left goes back in a browser and closes the app in apps; it does not say it closes a modal. | ref system-principles-mobile-screen-readers-mobile-screen-readers-40613e.md:129,131; ref system-principles-mobile-screen-readers-annotations-74ace1.md:144; doc accessibility/talkback.md:27,182 |
| C7 | CONFIRMED | No site source for stopping text at 130%; site requires resize to 200% without loss. Code does cap it in BottomNavigation, SegmentedControl, SlidingButton, Pagination, NavigationHeader, modal header. | ref system-principles-product-inclusion-text-resizing-14427a.md:20; doc accessibility/text-resizing.md:14,94; code foundation/LargeText.kt:28-33 |
| C8 | CONFIRMED | Doc wording "grow as far as width allows" matches the code, but the code does this by shrinking the text below the user's size to fit (and below 100% on narrow widths): auto-fit, against "Don't use auto resize" and the doc's own line 17. Site also says the time stepper value truncates at full width, not shrinks. | code foundation/LargeText.kt:35-46; code components/Pinwheel.kt:108-114; code components/TimePicker.kt:198; ref system-principles-product-inclusion-text-resizing-14427a.md:45; ref components-input-control-time-picker-96a4c2.md:196-197; doc accessibility/text-resizing.md:17,97 |
| C9 | CONFIRMED | iOS path differs from the site ("Settings -> General -> Accessibility -> Larger Text"); size names XS..AX5 are not on the site. Minor; note the site's path is the old pre-iOS 13 one. | ref system-principles-product-inclusion-text-resizing-14427a.md:14; doc accessibility/text-resizing.md:36 |
| C10 | PARTLY | talkback.md:109 title/heading MUST is backed (a11y-first: "Make sure all your screens... have page titles", Do/Don't "leave off" for titles and headings). The other four hold: live regions MUST vs "Avoid more than one"; hints MUST NOT vs "Avoid hints"; names "MUST be short" drops "Unless it's really cute"; "MUST NOT name the control" drops "when you can avoid it". | ref system-principles-building-a11y-first-a11y-first-process-4462ce.md:62-66,74-78; ref talkback-519906.md:313; ref voiceover-72ae38.md:145; ref screen-reader-content-29d15f.md:31-35; ref writing-for-users-03856f.md:220 |
| U18 | RECLASSIFY | Move to CONTRADICTS: the doc maps Hint to onClickLabel, and the site's Link page gives links "Hint: n/a"; VoiceOver page says avoid hints on links. "Opens in browser" goes against both. | ref components-action-link-407fe0.md:157-176; ref voiceover-72ae38.md:145; doc accessibility/voiceover.md:39,78,101 |

### Not in Base, and not marked as the library's choice (18)

| id | check | finding | evidence |
|---|---|---|---|
| U1 | CONFIRMED | Site conflicts (TL;DR "up to 10 characters each", spec "20 characters each"); "aim for 10, at most 20" is the doc's own reconciliation, not disclosed. | ref design-language-content-messages-000786.md:221,239; doc content/messages.md:19 |
| U3 | CONFIRMED | "GO on a button that starts work or a trip" explanation is not on the site; site only names "The GO button". | ref design-language-content-capitalization-471fac.md:11,30; doc content/ui-text-rules.md:16 |
| U5 | PARTLY | The list (buttons, headers, banners, empty states, dialogs) only illustrates the site's "core product content"; only "Use an icon there" is new advice. | ref design-language-content-emojis-66747a.md:9,19; doc content/ui-text-rules.md:79-80 |
| U7 | PARTLY | RTL mirroring is on the site (slider order flips, navigation header reverses icons, align text by reading direction); "start/end in paddings" is the code-level form, padding itself not mentioned. | ref components-input-control-slider-30cac1.md:72-75; ref components-navigation-navigation-header-34a642.md:77-78; ref inclusive-content-0461e9.md:59; doc content/global-writing.md:72 |
| U8 | PARTLY | Character limit in the note is sourced; the site's Rosetta example explains each placeholder ("${restaurant} is the restaurant name"). Only "an example value for each placeholder" is new. | ref design-language-content-messages-000786.md:307; ref system-principles-content-principles-global-writing-4360d6.md:113-121 (assets/7995fc171825.png) |
| U9 | PARTLY | "Smallest size looks right too" is backed (some users pick smaller text; Basify generates all sizes from smallest to largest). Dialog content scrolls when too tall and the button dock keeps the button reachable. "No fixed height/width" and "page must scroll" stay derived implementation rules. | ref text-resizing-14427a.md:9,41; ref embeds/video-building-a11y-first/transcript.txt:185; ref components-feedback-status-dialog-775209.md:367; ref components-action-button-dock-46ed03.md:5,25 |
| U10 | PARTLY | Site backs locale-dependent formats: currency format depends on phone language ("EUR 10" vs "€10", "beyond our control"); Localization handles 24-hour time. Left: doc scopes the exact formats to US English while the site says its guidelines apply to all currencies; "use the platform formatter" is derived. | ref design-language-content-money-167601.md:5-6; ref design-language-content-time-266429.md:25; doc content/numbers-dates-money.md:3,88-89 |
| U11 | PARTLY | "April at the end of a sentence" mirrors the site's own Don't example ("discounted on Apr 3." looks like a mistake). "Order by locale" is only inferred from the Do example "25/3/18". | ref design-language-content-dates-44a4df.md:30,48-51; doc content/numbers-dates-money.md:41,43 |
| U13 | CONFIRMED | Site bans strikethrough; the "was $15" replacement is not on the site. | ref inclusive-content-0461e9.md:61; doc content/inclusive-language.md:68 |
| U14 | PARTLY | Almost every item maps to a site section (dark screen, order, headings, state, escape, text size, dark mode, color alone, 48 targets, enough time, VoiceControl). New: "in shades of gray" (site's test is color-blindness simulation) and "the layout turns around" as a general RTL check. | ref a11y-first-process-4462ce.md:128-129,215-238,270-287,301-302; doc accessibility/design-process.md:131-143 |
| U15 | PARTLY | General rule and "alert -> text and vibration" are backed ("Never rely on a single sensory channel... sound, or haptics"); "speaking -> typing" is the destination-input story. Only "remembering -> info on this screen" has no source. | ref patterns-patterns-feedback-status-51dcce.md:20; ref system-principles-building-a11y-first-understanding-disability-90f91f.md:15,108; doc accessibility/principles.md:47-56 |
| U16 | CONFIRMED | "Build it in from the start" and the Pin Code safety story are sourced (a11y-first page, not understanding-disability); "payment" and "defect, not a missing extra" are not. Low impact. | ref a11y-first-process-4462ce.md:26-30; doc accessibility/principles.md:58-59 |
| U17 | CONFIRMED | "At most 5 texts" in a merged group has no site source and is not visible in library code. | ref mobile-screen-readers-40613e.md:23-37; doc accessibility/voiceover.md:46-47 |
| U20 | CONFIRMED | Site describes the "2015550123" problem and says it can't be solved; it does not advise against such placeholders (its own text field Do uses "eg. 94109"). | ref talkback-519906.md:216-217; ref components-form-fields-text-field-51073e.md:100-101 (assets/57997c6950da.png) |
| U21 | PARTLY | Site has the idea by analogy: "interruptive patterns ... should be reserved for critical warnings". It is said for modal dialogs, not tied to Assertive live regions. | ref patterns-patterns-feedback-status-51dcce.md:19; ref talkback-519906.md:307-313 |
| U23 | RECLASSIFY | Fold into U25: invented example ("04/27" -> "April 2027") in line with the site's spoken-date example "expires June 10th at 8 PM". | ref annotations-74ace1.md:156; doc accessibility/screen-readers.md:249 |
| U24 | CONFIRMED | Compose/platform facts (alpha(0f), stateDescription on edit fields, focusable for focus, iOS fontScale 0.8-1.8) are not on the site. Closest: site warns against contentDescription on EditText. | ref talkback-519906.md:213; doc accessibility/screen-readers.md:74,97,204-205; doc accessibility/text-resizing.md:39-45 |
| U25 | CONFIRMED | Examples are new wording (Beacon, Parcelo, Passengers, Remove towel, Choose economy); meaning follows the site. Low impact. | doc accessibility/voiceover.md:104-114; doc content/messages.md:133,147; doc accessibility/screen-readers.md:84,272,285 |

### The docs say something the code doesn't do (2)

| id | check | finding | evidence |
|---|---|---|---|
| W1 | CONFIRMED | "Library does not format values" is false: Badge "99+", ProgressPill "NN%", TimedButton countdown "m:ss". (Calendar range is inside a date picker, so it falls under the doc's exception.) | doc content/numbers-dates-money.md:93; code components/Badge.kt:77; code components/ProgressCircle.kt:147; code components/TimedButton.kt:162-165 |
| W2 | CONFIRMED | Radio sets only selected and role; it never calls spokenState, so it adds no BaseStrings word on iOS. Tile does call it but is not listed. | doc accessibility/voiceover.md:66-67; code components/Radio.kt:55,60-61; code components/Checkbox.kt:144-145; spokenState users: Accordion.kt:98, Checkbox.kt:109, Menu.kt:113, Switch.kt:96, Tile.kt:97, TreeView.kt:88 |

### Already marked in the docs as the library's own choice (first pass, not re-checked)

None. No doc in scope labels any rule as the library's own advice (searched for "own advice", "not from Base", "Base does not", "the site does not" and similar).
