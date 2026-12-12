# Audit: actions, cards and text

Scope. Code in `kmp/base-ui/src/commonMain/kotlin/io/baseui/components/`: Button.kt, ButtonDock.kt, ButtonGroup.kt,
TimedButton.kt, SlidingButton.kt, Link.kt, Tile.kt, Card.kt, MessageCard.kt, EmptyState.kt, Icon.kt, Text.kt (plus the
helpers they call: foundation/LargeText.kt, ProgressCircle.kt `SpinnerRing`, theme/BaseStrings.kt).
Docs in `kmp/docs/components/`: button, button-dock, button-group, timed-button, sliding-button, floating-action-button,
link, tile, card, message-card, empty-state, icon, text.

Paths below: code relative to `kmp/base-ui/src/commonMain/kotlin/io/baseui/`, docs relative to `kmp/docs/components/`,
reference pages relative to `reference/base.uber.com/`. Not re-reported: the calibration item (BaseIndication spread,
200 ms growth, 100 ms fade, reduced-motion fade); only doc lines that restate it as Base's are listed.

## Reference files checked

- Buttons: components-action-button-756216.md (images 843c53ce4207, 39d3c81185ec, f3f997864444, b2cff38008b0),
  base-2-0-buttons-action-button-03fd89.md (787485dcb903), base-2-0-buttons-floating-action-button-425c0c.md,
  components-action-button-dock-46ed03.md (13ce1895ed73, 47fb3c6cf170, 91bc965aacd4, fc3319ec112b),
  components-action-button-group-83b31b.md (d2592188ff8b, 2c9fdd2f6100, 35419b898f94),
  components-action-timed-button-81070d.md (2b9b60a27058, 46b5c28ef09f, 9895356798e3, 5f64e1e5cde1),
  components-action-sliding-button-3800ec.md (8af9ab7f57b0, eba770a247ba, 0d12b833ed44, 0438c6b130b9, b4165a1a2998,
  c99bc17f20de, b89515f85b41, 82ced78ea24b), components-action-link-407fe0.md
- Cards: components-action-tile-433759.md (314d812ee9dd, a610b00801a0, 56a62b067668, 53aaccc83635),
  components-surfaces-card-02338d.md (d4bdae9ed7b1, ddf963312d4d, ce20d810c025, f3c1bd2f1afe, 4860ae85f3a2, 53c81c9f2cf4,
  5c2171844fd5, ec2d345c6ed0, 60c0872a7beb, a2b1116dada6, f17604cb90b6, 2967e4313089, 25905c2bfde6, a63bc267ed6c),
  components-data-display-message-card-480a1e.md (09901a37e37a, f7d3940cdb45, af77f0b8afc0, 172334a41a6a, 9f4d6f19b7aa,
  910d66d6a7e6, e257b921c0e2, 49556211f30b), components-data-display-empty-state-402ac7.md (3791bd58e0e5, 361d5df14583)
- Text and icons: design-language-typography-typography-1-0-976582.md, design-language-visual-styles-dimensions-598458.md,
  extension-identity-identity-11f0a4.md (icon size ramp), components-navigation-navigation-header-34a642.md (RTL icons),
  design-language-content-capitalization-471fac.md
- Cross-cutting: patterns-patterns-states-65ae6d.md, system-principles-product-inclusion-text-resizing-14427a.md,
  design-language-motion-timing-77fcaf.md, components-data-display-progress-circle-6945cd.md,
  design-language-elevation-elevation-1-0-595594.md, base-2-0-control-checkbox-48d6dc.md,
  components-data-display-list-item-96ccc3.md, system-principles-mobile-screen-readers-annotations-74ace1.md
- Figma values: `kmp/base-ui/src/commonTest/kotlin/io/baseui/DesignTest.kt` and the "Figma file" section of `kmp/docs/coverage.md`
- Library docs read for context only: kmp/docs/foundations/color.md, kmp/docs/foundations/icons.md, kmp/docs/accessibility/text-resizing.md

Locked pages that could hold some answers: Icons, Haptics, Typography 2.0, Color 1.0/2.0, Design tokens.
Pixel colors of pictures were read from the PNG data (script in the scratchpad), not by eye.

## CONTRADICTS (26)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Timed button side padding | 20, from `ButtonSize.Large` (Button.kt:96, used by TimedButton.kt). Doc discloses it: timed-button.md:103 "20 at the sides ... The page shows 16" | Metrics picture 2b9b60a27058 of components-action-timed-button-81070d.md: 16 at the sides | high (disclosed) |
| Timed button spoken time rounded up to steps | `spokenSeconds` rounds up to 30/10/5 steps (TimedButton.kt:99, 155-159); timed-button.md:129 "a button of 45 seconds starts with '60 seconds remaining'" | timed-button page VoiceOver: "Join Shared ride, 19 seconds remaining, Button", Value "{time} seconds remaining": the real time, never more than is left | high |
| Timed button on TalkBack | Same state text ("N seconds remaining") on Android, as stateDescription + live region; no "Tap to accept" action label (TimedButton.kt:99-113; timed-button.md:128) | timed-button page TalkBack: "Join Shared ride, Button. Tap to accept": no time in the TalkBack line, action label "Tap to accept" | medium |
| Loading button announcement order | "Loading, Pay, Button" (Button.kt:328 sets stateDescription; button.md:229) | base-2-0-buttons-action-button-03fd89.md announcement matrix: Labeled (Loading) = `[Label]`, `[State]`, `button`. 1.0 page gives no loading announcement | medium (2.0 is "future") |
| Danger secondary/tertiary text color | `tags.red.contentSecondary` #BB032A (Button.kt:148, 150; button.md:193-194) | components-action-button-756216.md:150 "set the text color to `contentError`"; its picture b2cff38008b0 shows the secondary danger label and the primary danger fill both #DE1135 (= `contentNegative`/`backgroundNegative`). Nothing gives #BB032A | high |
| Icon button growth with text | `iconScale`: grows from 130% to 1.5x at 200% (foundation/LargeText.kt:26; button.md:222; floating-action-button.md:112) | Site examples as copied into kmp/docs/accessibility/text-resizing.md: 56 → ~60 (AX2), 64 (AX3), 72 (AX4), 84 (AX5); with the library's own iOS factors the curve gives ~64/68/72/76. base-2-0 action button: "Icons, spinners, and corner radii stay fixed ... do not scale with text adjustments". No source gives the 130% start | medium |
| Disabled action tile fill token | `backgroundStateDisabled` (Tile.kt:77; tile.md:186 "the same gray (`backgroundStateDisabled`)") | components-action-tile-433759.md (action tile disabled): "Background of backgroundSecondary". Same hex today (#F3F3F3 / #292929), different token | high (low impact) |
| VoiceOver word for an unchecked tile/checkbox | "Not checked" (theme/BaseStrings.kt:44, used on iOS; tile.md:204) | Tile page VoiceOver Value "Checked \| Unchecked" (TalkBack: "Not checked"); list item page VoiceOver "Checked \| Unchecked"; base-2-0-control-checkbox-48d6dc.md VoiceOver "unchecked" | high |
| Badge/dot on a tile skipped by screen readers | tile.md:205 "Screen readers skip a `NotificationBadge` and a dot: say what they mean in `lines`" | Tile page VoiceOver "Badge": the dot (picture 53aaccc83635) has a label read first: "New items, Activity, 24 items, ..., Button", Label `[Badge label], [Label line 1], ...` | high |
| Link focus color | Focused link keeps `contentPrimary`, only the ring changes (Link.kt:50-53; link.md:92) | components-action-link-407fe0.md focus state: "Text and underline: `contentSecondary`. Focus outline: `2 borderAccent`" | high |
| Link underline | Font underline (Link.kt:68). Disclosed: link.md:82 | Link page: underline 1.5 thick | high (disclosed) |
| Link VoiceOver trait | Read as a button on iOS. Disclosed: link.md:105 | Link page: VoiceOver "..., Link." | high (disclosed) |
| Button dock wide layout at exactly 600 | Wide from `maxWidth >= 600` (ButtonDock.kt:94; button-dock.md:96 "from 600 on") | Button dock page: Narrow "up to 600", Wide "wider than 600" | medium (edge only) |
| Carousel card width | Container minus 48 (card.md:209; message-card.md:159) | Text: card page "container width minus 32" (16 space + 16 peek); message card page L228 "minus 32". Pictures 25905c2bfde6 and 49556211f30b measure minus 48 (16 margin + 16 gap + 16 peek). The site disagrees with itself; the docs pick the pictures without saying so | medium |
| Card close button for screen readers | A separate element after the card, "Close, Button", on both platforms (Card.kt:152-166; card.md:221). card.md:222 admits the site uses the action menu | Card page VoiceOver and TalkBack "Dismiss action": Close is in the custom action menu, the card says "Actions available", eyebrow read "without speaking close icon" | high |
| Inset media corners on cards | Always `BaseRadius.medium` 8 (Card.kt:105). Disclosed: card.md:171 | Card spec pictures: feed inset media rounded 12 (53c81c9f2cf4), isolated inset media square (4860ae85f3a2) | high (disclosed) |
| Trailing picture of a card | Starts level with the eyebrow (Card.kt:149). Disclosed: card.md:169 | Metrics picture d4bdae9ed7b1: trailing artwork 56 starts below the eyebrow row | high (disclosed) |
| Card pressed overlay in the dark theme | 15% white (card.md:185; the theme's `pressedOverlayAlpha`, kmp/docs/foundations/color.md:192) | patterns-patterns-states-65ae6d.md: "8% black overlay for light components and 20% white for dark components"; message card page also 20% white on dark | medium |
| Card spacing logo → heading and heading → amount | 8 and 12 (Card.kt:145 logo bottom 8; CardBody top 12 at Card.kt:172; card.md:163-165) | Metrics picture d4bdae9ed7b1 labels them 12 and 16 (the drawn bands measure about 8 and 12). Picture conflicts with itself; doc picks the band sizes without saying so | medium |
| Message card button fill on a white card | #E8E8E8 (MessageCard.kt:123-124; message-card.md:125) | Message card page text (Usage and Specs): "Button background: `Gray200`", which the page's own color chart (9f4d6f19b7aa) gives as #DDDDDD. Picture 910d66d6a7e6 shows #E8E8E8. Doc does not mention the conflict | medium |
| Message card border and dark dismiss circle | Border 2 `borderOpaque`, dark dismiss circle 40% (MessageCard.kt:163, 196; message-card.md:127-128) | Usage tab: border 2px, dark dismiss 20%. Specs tab: border 1px, dark dismiss 40%. Picture 910d66d6a7e6 shows 2. Library picks one of each without noting the conflict | medium |
| Message card loading blocks | Button block is a pill, text blocks radius 4 (MessageCard.kt:108-113) | Loading picture e257b921c0e2: square-cornered blocks (button block 60x36 with sharp corners) | medium |
| Empty state space below the button | 36 below the visible button (EmptyState.kt:37 padding 36 all round; empty-state.md:134) | Spec picture 3791bd58e0e5: the 36 bottom margin is measured from the 48 touch box of the button, i.e. 42 below the visible button (the library does use the touch box above the button: 18) | medium |
| FAB guide states | floating-action-button.md:120 "The page shows enabled and pressed only" | FAB page States: Enabled, Hovered, Pressed | high (trivial) |
| Back-plate gray of a background-safe secondary button | `backgroundSecondary` (#F3F3F3). Disclosed: button.md:200 | Button page picture shows #E8E8E8 | high (disclosed) |
| Text button with a long label in a message card | message-card.md:96 "The button label stays on one line and is cut off" | Code (MessageCard.kt:140) gives it a second line above 130% (`roomyLines`). Site: label truncates. Doc and code disagree; code also goes beyond the site | high |

## UNSOURCED-UNDISCLOSED (35)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Button press timing restated as Base's | button.md:206 "It spreads from the finger in 200 and fades in 100 after it, as in States" | States page gives only "starting from where the user tapped" and 8%/20%; no timing (calibration item) | high |
| Timed button press timing | Overlay snaps on, holds at least 200 ms (`delay(timing200)`), fades 100 ms linear (TimedButton.kt:77-97); timed-button.md:112 "It stays for at least 200 ... fades in 100" | Timed button page: pressed = `backgroundInversePrimary` + 20% white. No timing | high |
| Button side paddings and label–artwork gap | 20/16/12/8 by size (Button.kt:87-96), gap 8 (ButtonContent); button.md:174, 182 | No text on either button page. Large size picture measures about 20; the timed button (a Large button) shows 16. Gap not stated | medium (pictures/Figma) |
| Button vertical padding | 4 above and below the label (Button.kt:334); sets the height of a 2-line button | No source | medium |
| Spinner geometry and speed | Stroke = artwork/8 (2.5 in Medium, 3 in Large) (Button.kt:349; button.md:213 "stroke of 2.5"); 90° arc (ProgressCircle.kt:229); one turn per 700 ms in Button (Button.kt:349) but 1000 ms in SlidingButton/TimedButton (ProgressCircle.kt:220) | Progress circle page: spins continuously, no period, no arc length; button page: "spinner" only | medium |
| 130% threshold for a second line | `roomyLines`: 1 line → 2 when fontScale > 1.3 (foundation/LargeText.kt:23); button.md:221, text.md:64-65, button-group.md:154, floating-action-button.md:125; used in Button, ButtonGroup, CardButton, MessageCard | Text resizing page: support 200%, "Wrap text instead of truncate", no 130% anywhere. Timed button page: two lines "reserved for localization & dynamic type", no threshold | high |
| Button defaults | `Button` kind Primary, shape Rectangular, size Medium (Button.kt:181-183); `IconButton` kind Secondary, shape Rounded (Button.kt:211-213) | No default kind/shape on either button page | medium |
| Button group defaults | kind Secondary, size Small, shape Rounded (ButtonGroup.kt:98-100, 120-122; button-group.md:101) | Button group page shows pill secondary small buttons in its pictures but states no defaults | medium |
| Button group row spacing for every size | 12 between rows for all sizes (ButtonGroup.kt:164) | Cluster picture 2c9fdd2f6100 shows 12 for Small. With XSmall (28 high) the 48 touch targets overlap; Medium/Large not shown | medium |
| Pinned button group background | button-group.md:147 "Give a pinned group an opaque background" | Button group page: no such rule | high |
| Badges in a button group | button-group.md:153 "Screen readers skip badges" | Button group page has no screen reader section and no badge text; the tile page reads its badge | high |
| Layout chosen by the component's own width | ButtonDock (ButtonDock.kt:94; button-dock.md:96 "The dock picks the layout by its own width") and EmptyState (EmptyState.kt:34-35; empty-state.md:143) | Both pages define breakpoints by viewport/device width | medium |
| Dock bottom inset on Android | Leaves out the 16 above any bottom inset, nav bar included (ButtonDock.kt:138; button-dock.md:88, 108) | Dock picture 13ce1895ed73: flush with the iPhone home indicator (34). Android navigation bar not covered | medium |
| Timed button: time spoken while disabled | Announcement and state also when disabled (TimedButton.kt:109-113; timed-button.md:131) | Timed button page: disabled shows the timer; screen reader specs only for the enabled button | medium |
| Timed button after a tap | Countdown stops, keeps colors, no more taps, "screen readers say that it is dimmed" (timed-button.md:122) | Page: no after-tap state other than loading | medium |
| Timed button announcement schedule | Repeats every 30 s, every 10 in the last 30, every 5 in the last 10, live region polite (TimedButton.kt:99-113; timed-button.md:129) | Page: iOS trait "Updates frequently", "increasing announcement frequency"; no intervals | high |
| Timed button countdown held while loading | `loading` pauses the timer (TimedButton.kt:62-63; timed-button.md:55) | Page: loading shows a spinner "before and after the tap"; nothing about pausing | medium |
| Sliding button hint motion | Handle moves 16 in 200 ms with Base Web `easeOutCurve` (0.2,0.8,0.4,1) (SlidingButton.kt:233); skipped with reduced motion (sliding-button.md:97) | Page: "On tap: handle moves 16", no timing. Motion timing page has no 200 ms ease-out and no such curve | high |
| Sliding button loading spinner on Accent | White arc, white 30% track (SlidingButton.kt:199-200; sliding-button.md:100 "both white on Accent"); stroke 3 (SlidingButton.kt:201) | Loading picture b4165a1a2998 shows only the black button: blue arc, light track; no stroke value | medium |
| Sliding button haptics on Android, and the mapping | VirtualKey on touch, Confirm on success, Reject on failure, on all platforms (SlidingButton.kt:149, 155, 231; sliding-button.md:109) | Page Haptics section is marked "(iOS)": nudge, iOS Success, iOS Failure patterns | medium (Haptics page locked) |
| Sliding button label with large text | Text size capped at 130% and one line with "..." (SlidingButton.kt:207, 220; sliding-button.md:78) | Text resizing page: support 200%, wrap instead of truncate. Sliding page only says not to resize parts of the button | medium |
| Sliding button screen reader states | Loading read as "Loading" and disabled, completed read as disabled (SlidingButton.kt:172-184; sliding-button.md:117) | Page: VoiceOver/TalkBack value and state "n/a"; nothing for loading or completed | high |
| Link pressed color | Pressed = `contentSecondary` (Link.kt:52, 80; link.md:90 "Pressed, or visited") | Link page: enabled, hover, focus, an unnamed state, disabled. States page lists for links: Enabled, Hover, Visited, Focus, Disabled. No pressed state | medium |
| Link focus ring shape | Radius 4 (`BaseRadius.small`) (Link.kt:65) | Link page: "Focus outline: 2 borderAccent", no radius | medium (picture) |
| Tile trailing width cap | Trailing slot limited to 2/3 of the row when there is a leading part (Tile.kt:114, 140-143) | No source | high |
| Tile leading–trailing gap | 8 (Tile.kt:112; tile.md:160) | Metrics picture 314d812ee9dd: 8 is between the trailing label block and the chevron, not between leading and trailing | medium |
| Message card loading behavior | Reads "Loading", ignores taps, hides the dismiss button, blocks take the card color (MessageCard.kt:105-117, 149-150, 165, 172, 195; message-card.md:152, 169) | Page: shimmer placeholders, "(Not yet supported on Android)". Nothing else | medium |
| Message card title with dismiss and no artwork | Title gets 32 end padding (MessageCard.kt:119-120) | No source (all pictures have artwork under the dismiss button) | high |
| Message card "MUST NOT truncate" | message-card.md:84 "MUST NOT truncate them" | Page: truncation "can be set ... not recommended": a SHOULD NOT with an allowed option | high |
| Message card text-color switch | Dark/light picked by luminance < 0.3 (MessageCard.kt:91); doc presents it by ramp step (message-card.md:122) | Page: by ramp step (≥600 white, ≤400 black, 500 not allowed per chart 9f4d6f19b7aa). The 0.3 rule gives the same result for every allowed swatch on the chart (checked); differs only for colors off the chart | high (low impact) |
| Card own-content spacing | "vertical steps of 12 or 4" (card.md:174) | Not in card page text or the line-item pictures | medium |
| Card action on media | "circle of 36, 16 from the top and end edge" (card.md:172) | Not in card page text or spec pictures checked | medium |
| Icon default size | 24 (Icon.kt:23; icon.md:60) | Icon size ramp only (extension-identity-identity-11f0a4.md); no default given. Icons page locked | medium |
| Heading default style | `headingMedium` (Text.kt:70; text.md:45) | Typography 1.0 gives no default heading style; Typography 2.0 locked | medium |
| Timed button grows from the right in RTL | timed-button.md:120 | Progression picture 9895356798e3 shows left to right; RTL only stated for navigation header icons | medium |

## UNSOURCED-DISCLOSED (3)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| 3/4 width cap on group buttons | Every button capped at 3/4 of the container with "..." (ButtonGroup.kt:130); button-group.md:115 "The library stops it there". Doc says "on a phone", code applies it at every width | Button group page gives the 3/4 rule for scrolling on phones; no truncation at wide widths | high |
| Material Symbols instead of Base icons | icon.md:3; kmp/docs/foundations/icons.md "The own icons of Base are not used" | Base icons (locked page) | high (owner decision) |
| Floating back button counted as header | floating-action-button.md:90 "The page does not say if a floating back button counts. This guide treats it as part of the NavigationHeader" | FAB page silent | high |

## EXTRA (5)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| `TimedButton(paused)` | Holds the countdown (TimedButton.kt:41, 52, 62-63; timed-button.md:55) | No pause on the timed button page | high |
| `TimedButton(kind)` | Any ButtonKind (TimedButton.kt:55); timed-button.md:123 asks to keep Primary because "the page shows no other" | Page shows one style only | high |
| `SlidingButton(slideBackAfterMillis)` | Handle returns to the start after completion (SlidingButton.kt:100, 110, 150) | Page: completed state stays; only failure restarts the button | high |
| `Tile(filled)` | Fill and border can be chosen apart from the tile type (Tile.kt:58, 77; tile.md:132, 137) | Tile page ties the look to the type: selection tiles bordered, action tiles gray | high |
| `Tile(content)` slot | Free content below the text, 16 above it (Tile.kt:133; tile.md:110) | No such part in the tile anatomy | high |

## Checked and found sourced (not counted)

Button heights/min widths/artwork/text styles (Figma in DesignTest + site), radius 8/pill, touch 48 and 12 between Small rows
(derived from 48), active rings and disabled look (picture 843c53ce4207), loading 500 ms linear fade, background-safe shadow
(Elevation 1.0, "Shadow is optional"), icon button with 1–2 characters (button page L388). Dock margins 16/24, gaps 8/16,
shadow, wide ordering. Group 8 gap, 12 rows (Small), 16 peek, roles. Timed button colors, 20% overlay, spinner 24,
presets, placeholder state (56 high, radius 8: picture 2ad54303e785). Card pressed 8% black over the whole card. Sliding button thresholds 0.2/0.8, 16 hint, 20 completed offset, 500 ms quintic snap (motion
timing page), failure restart, white arrow on colored handles (82ced78ea24b), base `backgroundSecondary` (Figma in
DesignTest; site label contradicts its own pictures). Link sizes, colors except focus, wrap and hyphenation. Tile metrics,
colors, radio "Selected". Card paddings 16, eyebrow row (ce20d810c025), types/colors (ddf963312d4d), logo 36, close 24,
media 142/216/56, tags 8, progress bar 8, play ~56, heading max 4 lines, grid at 600. Message card all metrics (09901a37e37a,
af77f0b8afc0, 172334a41a6a), text color rule and no step 500 (chart), dismiss 36/16/6/48, artwork 112/132, a11y. Empty state
widths 472/536, 36 insets, 64 art, 16/12/18 spacing, styles, badge colors, loading spinner + heading (361d5df14583). Icon
size ramp and RTL arrows. Text caps rule (button page L315, capitalization page), headings announced as headings.

## Counts

- CONTRADICTS: 26 (7 of them already disclosed in the docs: timed padding 20, link underline, link trait, inset media radius,
  trailing picture, background-safe gray, and the card close button is half-disclosed at card.md:222)
- UNSOURCED-UNDISCLOSED: 35
- UNSOURCED-DISCLOSED: 3
- EXTRA: 5
