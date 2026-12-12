# Audit: feedback, progress and charts. Values and behaviors without a source

Scope: Banner.kt (Banner + SystemBanner), Snackbar.kt, Toast.kt, Placeholder.kt, ProgressBar.kt, ProgressCircle.kt,
ProgressSteps.kt, theme/BaseChartColors.kt (the only chart code under kmp/base-ui/src); docs banner.md, system-banner.md,
snackbar.md, toast.md, placeholder.md, progress-bar.md, progress-circle.md, progress-steps.md, charts.md.

Paths are short forms: code = `kmp/base-ui/src/commonMain/kotlin/io/baseui/components/` (or `theme/`, `foundation/`),
docs = `kmp/docs/components/`, ref = `reference/base.uber.com/`, img = `reference/base.uber.com/assets/`.

Reference files checked (full text read unless noted):
- ref components-feedback-status-banner-199f68.md, components-feedback-status-system-banner-9522f7.md,
  components-feedback-status-snackbar-72a605.md, components-feedback-status-toast-87b3d6.md,
  components-feedback-status-feedback-status-48c92c.md, patterns-patterns-feedback-status-51dcce.md,
  components-data-display-placeholder-48ea86.md, components-data-display-progress-bar-6799d2.md,
  components-data-display-progress-circle-6945cd.md, components-data-display-progress-steps-82716e.md,
  components-data-tables-charts-61b6c1.md, design-language-motion-timing-77fcaf.md, design-language-motion-motion-116184.md,
  design-language-motion-transitions-312fab.md (grep), accessibility pages on mobile screen readers (40613e) and TalkBack (519906) (grep).
- Greps over all ref pages for announce / live region / polite / reduced motion / chart / queue / haptic / sentence case.
- Base 2.0: there are no 2.0 pages for these components (the 2.0 display, input and surfaces pages are covers only).
- Figma values: DesignTest.kt has only `stepsWithTwoLinesAreAsHighAsListItems` for this scope (two-line step 68, last step 64,
  trailing icon centered at width-32, title at 64). The "Figma file" section of coverage.md lists the frames for
  Banner/SystemBanner/Snackbar and ProgressBar/Circle/Pill/Spinner/ProgressSteps but records no values.
- Images viewed: banner 71622c286e3e, 40d72ddee6f4, 081ffef35d3c, 8e81bee19a20, 8a3ad0601403, 3840756be382, 8f51dc14031f,
  776c311161bb, 709269d8cd20; system banner c1fd1730aa6b, 1c3cec61ee51; snackbar 89114820ec4d, c6ed54488caa, 3e113c05f25d,
  f4d0860e4a2a; placeholder 8d31f90e1cb9, d931255336bb, 0b208a8df274, 0b7452d88a97, 2abe4ed085e5; progress bar 571e7048b44b,
  cc6209fe8652, 0ba8bae001dd, aaf8b6a69db7, 30e44992d405, f084298da666, ac8280d258f2, b94cf92878c5, cb84b0548b33; progress circle
  1de649dbedcd, e997c2e91b68, 12765e255843, f64641c3ede3, 9b9a0c409dd2, a8c91effce2f; progress steps 526fbd594ff8, 652732ba0ea8,
  55d97a23caf4, 506c5dddce85; charts 14b05ddfa116, d3a48abca0a0, 823414604aaf, d6b6f9098c6d, 18340620b942, 92f790b6ad44,
  43f59bd69fa1, c62bc7ace084, 0cbb2e4c242a, c9839b407d15, dfcd8dd83a7a, b8f88e173fa4, 7b0215d60d8a, 3383db624111, f97dd59737c6,
  84bc305d1856, 224e7977e0e2, cce1de92789c, d59225020935, a03ce8903101, 2dd73544d07e. Pixel values below were read with a small
  PNG reader (no PIL), so colors and gaps marked "sampled" are exact for the picture.

Checked and found sourced (not findings): banner metrics, colors (except the High warning ink), badge ring, actions; system banner
height 48, 64 columns, up to 2 actions, labelSmall; snackbar top-center placement, 8 gutters, 16/16/16/4 padding, image 48, corners
12, DeepBelow shadow, paragraphMedium/labelMedium, inverse colors, 3/5/7 s reading times, 1000 ms quintic entry, exit 400 ms
ease-in on timeout and 200 ms responsive on dismiss (Timing page); placeholder colors, 45 degree sweep from -0.2 to 1.2, 1000 ms
quintic in-out, 40% highlight, 500 ms linear fade-in, reduced-motion still block (Motion page: static counterparts); progress bar
sizes 2/4/8, colors, on-photo colors, countdown, segment gap 8, 500 ms indeterminate timing; progress circle/pill sizes and
strokes, track, quarter from the top, clockwise/counterclockwise, pill `leading`, all MUST rules on lines 97-104 except where
listed; progress steps 64 column, 10x10 square stop, avatar 36, colors, two-line height 68 (DesignTest); all chart colors
(series, moreSeries, positive, negative and every step of every scale match the rendered pixels of Base's pictures; the hex
LABELS in some pictures are wrong: Lime is labeled #5B91F4 and #A3D1DF but rendered 9FD955, Peacock #B8EBCD but rendered
169E9E, Ultramarine #057C44 but rendered 0400C2, Lavender #C1B5E3 but rendered CFBEFF, Positive green #6CD197 but rendered
3AA76D, Negative red #F25138 but rendered EA6B6B; the library follows the rendered swatches); chart text-on-color table and the
low-opacity warning list (0cbb2e4c242a); red-green look-alike groups (columns of c62bc7ace084); grid E2E2E2 and axis 5E5E5E
(sampled in f97dd59737c6); gradient ends (20% tint DEE9FC, middle EBEDF2, sampled); bump chart rings and vertical grid; dotted
start line in the waterfall; touch label with a vertical line (2dd73544d07e).

Calibration: no doc in this scope restates the unsourced parts of the BaseIndication press layer (circular spread, 200 ms
growth, 100 ms fade). snackbar.md:155 "20% white over the container" is the sourced part of the States page. banner.md:155
"pressed circle 36" follows the 36 small button size (DesignTest button heights 36/48/56), so it is not listed.

## CONTRADICTS (16)

| item | what the library does (code file:line, doc file:line) | what the sources say (reference file checked) | confidence |
|---|---|---|---|
| Banner `High` warning text and icon color | Banner.kt:166 uses `contentPrimary` (dark theme #DEDEDE, light gray) on the `High` warning fill. banner.md:168 table says `contentOnColorInverse`, banner.md:174 then says the library uses `contentPrimary` "easier to read in dark mode". Partly disclosed, and the doc contradicts itself | img 3840756be382 labels High warning icons and text `ContentOnColorInverse` (#000000 in both themes); dark picture 709269d8cd20 shows black text on the mustard banner (ref banner-199f68) | high |
| SystemBanner under modals | system-banner.md:135-136: sheets, dialogs and full-screen modals cover the system banner. Disclosed as the library's | ref system-banner-9522f7: "Modals sit underneath the banner (Pending engineering investigation)" | high |
| Snackbar with a screen reader | Snackbar.kt:192: focus does not move to the snackbar, no "Actions available", the button is its own element, the timer stops while a screen reader is on and the snackbar has an action, regardless of focus. snackbar.md:182-185, disclosed | ref snackbar-72a605 lines 284-324 (VoiceOver/TalkBack sections) describe the announcement with "Actions available" and the action reached through the actions rotor/menu | high |
| Snackbar distance from text to button (doc only) | snackbar.md:144: "In the library 0 to the edge of a text button, so 16 to its label". The code does something else: Snackbar.kt:318 `padding(start = 8.dp)` then 16 inside the button, so 8 to the edge and 24 to the label. The code matches the source; the doc line is wrong | img c6ed54488caa (snackbar metrics): 8 between the text and the button | high |
| Snackbar breakpoint at exactly 600 | Snackbar.kt:291 `>= BaseBreakpoints.medium.minWidth` (600) is wide; snackbar.md:67 "From 600 wide on"; KDoc Snackbar.kt:160 | ref snackbar-72a605:167 "narrow devices 600 and below", :174 "wider screens larger than 600". A 600 wide screen is narrow in Base | high (low severity) |
| PlaceholderGroup role | Placeholder.kt:97 sets `progressBarRangeInfo = Indeterminate`, so TalkBack/VoiceOver give it the progress-bar role ("Loading, in progress"). placeholder.md:103-104 | ref placeholder-48ea86 accessibility table: Trait "Static text", Role n/a | high |
| Placeholder is never announced on iOS | PlaceholderGroup (Placeholder.kt:92-99) only sets a polite live region; it has no `Announcement`, and live regions do nothing on Apple platforms (foundation/Announce.kt:13). VoiceOver therefore does not announce "Loading" when the area appears. placeholder.md:103-104 says screen readers announce it when the area appears | ref placeholder-48ea86 line 89 (VoiceOver section): "*Announce loading when arriving in the view" | high |
| ProgressSteps reading order and list semantics | ProgressSteps.kt:129-131 reads "title, state, Step n of m"; no list/collection semantics. progress-steps.md:160-162, disclosed | ref progress-steps-82716e: VoiceOver "Step 1 of 3, Activate account, Complete"; TalkBack "title, 1 of 3, in list, 3 items, state" | high |
| ProgressSteps path line around a custom marker | ProgressSteps.kt:111,119-121: the line stops where a 36 circle would start, even around a smaller custom `marker`, leaving a gap of about 11 above and below it. progress-steps.md:105, disclosed. Plain dots do touch the line | img 526fbd594ff8: the path runs continuously into the dots and the square stop | medium |
| ProgressSteps not-started dot color | ProgressSteps.kt:173 `contentTertiary`; progress-steps.md:126 | img 526fbd594ff8 labels it "borderOpaque (to match the path)", although the rendered dot looks darker. Base is inconsistent; the library follows neither the label nor says so | medium |
| ProgressSteps error glyph | ProgressSteps.kt:182 draws `Rounded.Exclamation` in the red circle; progress-steps.md:100 "alert icon" | img 506c5dddce85 (alert example): white alert TRIANGLE glyph in the red circle | medium |
| ProgressBar indeterminate pulse shape | ProgressBar.kt:167-172: soft edges of 0.25 and the pulse starts from empty | ref progress-bar-6799d2:160-161 table: opaque stop moves center -> sides while the transparent stops stay at the sides; spec pictures 571e7048b44b/cc6209fe8652/0ba8bae001dd show a triangle peaking at the center, transparent at about 0.2 and 0.8. Could also be read as UNSOURCED-UNDISCLOSED | medium |
| Charts: "over time" column of the chooser table | charts.md:25-38 sorts types into "Over time" / "Not over time": candlestick only over time; stacked bar "not over time" (Composition row); waterfall in both; histogram, scatter and bubble only "not over time"; heatmap only "over time" | img d3a48abca0a0 (legend: white = "No, it's static", light gray = "Yes", dark = "Either is ok"; pill fills sampled FFFFFF / E8E8E8 / 333333): Candlestick is static; Stacked bar chart and Waterfall are over time only; Histogram, Heatmap, Scatterplot, Bubble, Bar, Combination, Table are "either" (ref charts-61b6c1:53-54) | high |
| Charts: waterfall gain and loss colors | charts.md:124 Specs ("measured in its pictures"): gains `positive` (3AA76D), losses `negative` (EA6B6B); charts.md:49 "Gains green, losses red" | img 84bc305d1856 (Waterfall): gains 49CB80, losses F25138 (sampled). F25138 is also the hex LABEL of "Negative red" in 92f790b6ad44, 43f59bd69fa1, c62bc7ace084, while the swatch renders EA6B6B. Base is inconsistent; the doc claims a measurement it did not take | high (sampled) |
| Charts: comparison line sample | charts.md:257-279 code draws last week dotted in `series[0]`, the same color as this week, with 3-on-3 dashes | img cce1de92789c (Single Line Chart Compare): the earlier line is the second series color (turquoise) and made of round dots | medium |
| Charts: histogram bars "touch" | charts.md:50 "Bars touch"; its own Specs row charts.md:114 says "gap 1" | img 224e7977e0e2: 2 px gaps at 2x, so a gap of 1 (sampled); ref charts-61b6c1 text says nothing about touching | high (low severity) |

## UNSOURCED-UNDISCLOSED (38)

| item | what the library does (code file:line, doc file:line) | what the sources say (reference file checked) | confidence |
|---|---|---|---|
| Banner: announced and a live region | Banner.kt:182 `Announcement(..., atOnce = false)` and Banner.kt:211 polite live region on the text of every banner. banner.md:189-190 says new text is announced and "use a Snackbar or System banner if they must hear of it" | ref banner-199f68 gives no announcement rule. TalkBack page (519906:304-313): use live regions sparingly, avoid more than one per screen; several banners make several. The system banner page restricts its own announcement to banners "not caused by a tap" (system-banner.md:96), which the banner doc's advice ignores | high |
| Banner: custom `color` keeps the button in the status hue | Banner.kt:173-179 (button fill from the status hue even when `color` is set); banner.md:134-135 | ref banner-199f68 has custom colors only as pictures; no rule for the button | medium |
| Banner: rules raised to MUST | banner.md:121-131: "MUST stay until dismissed", "MUST be paired with error states", "MUST keep an inset of 16" | ref banner-199f68: "usually" stays; "can" be paired; inset 16 by default, customizable on web | high (low severity) |
| Banner: "Use something else" rows | banner.md:21-22 Dialog and EmptyState rows | ref banner-199f68 and feedback-status-48c92c have no such mapping for banners | medium (low severity) |
| SystemBanner: text insets without icon or trailing button | Banner.kt:310,327: text starts 16 from the edge without an icon and ends 16 before the edge without a trailing button; system-banner.md:113 | img c1fd1730aa6b shows only the 64 columns with icon and button; no inset without them | medium |
| Snackbar: swipe to dismiss | Snackbar.kt:245-246: only an upward drag dismisses, at -60 (raw px, not dp, so the distance changes with screen density) or a fling faster than -800 px/s; otherwise it springs back in 500 ms decelerate (Snackbar.kt:249) | ref snackbar-72a605 only says users can swipe snackbars away; no direction, threshold or spring-back | high |
| Snackbar: fades added to the slides | Snackbar.kt:214-219: entry adds `fadeIn(linear 200)`, exit adds `fadeOut(linear 400/200)` to the slides | ref snackbar-72a605 and timing-77fcaf give slide timing and easing only | medium (the videos may show it) |
| Snackbar: queue hand-over | Snackbar.kt:220 `enter togetherWith exit`: the next snackbar slides in while the previous one is still leaving, no gap | ref snackbar-72a605: one at a time; nothing on how the next one enters | medium |
| Snackbar: spinner track | Snackbar.kt:306 track `backgroundTertiary`. In the light theme that is a near-white track on the dark container, as pictured; in the dark theme it becomes a dark track (#383838-like) on the light inverse container | img 89114820ec4d shows the light theme only; no dark-theme track is given | medium |
| Snackbar: rules raised | snackbar.md:121 "MUST confirm with another snackbar", :122 "best one word" | ref snackbar-72a605: confirming is "good practice"; no one-word rule | high (low severity) |
| Toast: stacking | Toast.kt:64,73: several toasts at once, new ones below the older ones; toast.md:98 | ref toast-87b3d6 has no visuals and no stacking rule | high |
| Toast: placement | Toast.kt:97 top-end corner; toast.md:31 (code), snackbar.md:22 "in a corner" | ref toast-87b3d6 gives no position | high |
| Toast: accessibility | toast.md:105-106: focus does not move, the X reads "Close" | ref toast-87b3d6 has no accessibility section; snackbar/system banner use "Dismiss" | high |
| Toast: time with a screen reader | Toast.kt:109-116: a closeable toast stays until closed while a screen reader is on; Android adds the recommended extra time; toast.md:99-100 (outside the "values of the library" disclaimer at :81) | ref toast-87b3d6: "can remain until dismissed", no timing rule | high |
| Toast: "Use something else" | toast.md:17 Undo/Retry -> Snackbar | ref toast-87b3d6, snackbar-72a605: no such pairing for toasts | medium (low severity) |
| Placeholder: `TextPlaceholder` metrics | Placeholder.kt:77-83: lines 16 high, 8 apart, last line 60% wide, 2 lines by default, radius 4; placeholder.md:73 | img 0b208a8df274 / 0b7452d88a97: list skeleton bars about 16 high but about 2 apart, and the first line is the shorter one | medium |
| Placeholder: default radius 8 | Placeholder.kt:42 `BaseRadius.medium`; placeholder.md:70 | ref placeholder-48ea86 and img 8d31f90e1cb9/d931255336bb give no radius | medium |
| Placeholder: fade-out when content arrives | theme/BaseTransitions.kt:97 `loaded()` = content `fadeIn(linear 500)` together with placeholder `fadeOut(linear 100)` (a crossfade); placeholder.md:97 cites only the 500 | ref placeholder-48ea86:54 gives only the 500 ms linear fade-in; Motion page 116184 advises clean fades rather than crossfades | medium |
| Placeholder: choice rules | placeholder.md:79-80 "EmptyState for a whole area, Banner for a part", :82 "Show progress and a reason instead" | ref placeholder-48ea86 failure picture shows an empty-state-like error only | medium (low severity) |
| ProgressBar: bar-to-label distance | ProgressBar.kt:94: 14 (medium/large), 12 (small), 8 (segments); progress-bar.md:131 | spec pictures 571e7048b44b/cc6209fe8652/0ba8bae001dd/aaf8b6a69db7 do not annotate it; not in DesignTest | medium |
| ProgressBar: small bar placement | KDoc ProgressBar.kt:40 "below a header or above a button dock" | ref progress-bar-6799d2: "Bars on the edges, circles in the center", "a bar at the top of the page"; no button dock | medium (low severity) |
| ProgressBar: goal rule | progress-bar.md:161-162 "For a goal ... this is a MUST" | ref progress-bar-6799d2 use cases are examples, no MUST | high (low severity) |
| ProgressCircle: label gap and pill padding | ProgressCircle.kt:55-64: circle-to-label 12/12/10/16, pill side padding 13/18/24; progress-circle.md:88-93 | spec pictures 1de649dbedcd, e997c2e91b68, 12765e255843, f64641c3ede3 do not annotate them | medium |
| ProgressCircle: pill leading-to-label gap | ProgressCircle.kt:194: 8 | img a8c91effce2f shows the car icon but no distance | medium |
| ProgressCircle: "one circle" rule | progress-circle.md:100 "MUST show one circle for the whole task" | ref progress-circle-6945cd:94 "Caution: Avoid showing progress on each granular activity" | high (low severity) |
| ProgressSteps: content open/close motion | ProgressSteps.kt:153-158: `fadeIn + expandVertically` / `fadeOut + shrinkVertically` with Compose default springs, and the same under reduced motion | Motion page 116184 / timing-77fcaf: expand/scale 500 ms quintic in-out; reduced motion -> 100 ms crossfade. ref progress-steps-82716e has no motion | high |
| ProgressSteps: content spacing | ProgressSteps.kt:159: bottom padding 6, text to buttons 8; progress-steps.md:137-138 | img 526fbd594ff8 shows the buttons under the active step without these values | medium |
| ProgressSteps: dot sizes | ProgressSteps.kt:168-173: dots 14, inner dot 4; progress-steps.md:124-126 | img 526fbd594ff8: "16x16 icon" for the dots (the 10x10 square stop is sourced) | medium |
| ProgressSteps: one active step | progress-steps.md:112 "MUST have exactly one active step" | ref progress-steps-82716e has no such rule | high (low severity) |
| Charts: `blueYellow` is "the default" | BaseChartColors.kt:13 and :110 "This pair is the default"; charts.md:192 "`blueYellow` (default)" | ref charts-61b6c1 text has no default; img 3383db624111 only titles it "Using Primary Colors" (the FAQ recommends primary colors for categories, not scales) | medium |
| Charts: bar ends | charts.md:44 "Flat ends only: no rounded ends, no 3D" | ref charts-61b6c1 has no such rule; pictures happen to show flat bars | high (text) |
| Charts: legend for one series | charts.md:73 "Leave it out when the marks are labeled or there is only one series" | ref charts-61b6c1:13 only "you might not need ... a legend depending on the data"; img f97dd59737c6 (one series) HAS a legend | medium |
| Charts: required axes and grid | charts.md:74-76: axes required except pie, donut, treemap, sankey, sparkline; grid lines "recommended" | ref charts-61b6c1:13 "You'll need to decide what gridlines and axes" | high (low severity) |
| Charts: rules made MUST or extended | charts.md:84 "MUST show the value of a point on touch" (site: an alternative when space is tight); :59 "At most 5 slices" (site: "might consider" another type); :88 "the same way in the whole app"; :81 "blue means safety or links" (site: safety only); :299 "an arrow" as second sign (site shows +/-) | ref charts-61b6c1:22, :271-272, image 14b05ddfa116, :474 | high (low severity) |
| Charts: type rules without a source | charts.md:46 "Only the part at the base line can be compared well"; :51 "The only line that is smooth"; :61 "A trend line helps"; :63 "Tap opens the next level" (site: drill down) | ref charts-61b6c1 type sections | high (low severity) |
| Charts: content rules | charts.md:94-95: title "what is measured and for when"; labels "short numbers with a unit: 12k, 40%. One format per axis" | ref charts-61b6c1 has no content section (sentence case alone is a general Base rule) | high |
| Charts: "Use something else" rows | charts.md:16-19: one or two numbers -> large number with trend arrow; rating -> DescriptiveRating; progress -> ProgressBar/Circle | ref charts-61b6c1 names only the Data table | high (low severity) |
| Charts: values in the code samples | charts.md:216-279: chart heights 200 and 160, plot insets 8/24, labels 8 and 4 from the axis, dashes 3 on 3 | ref charts-61b6c1 pictures give no such values | medium (low severity) |

## UNSOURCED-DISCLOSED (13)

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

## EXTRA (5)

| item | what the library does (code file:line, doc file:line) | what the sources say (reference file checked) | confidence |
|---|---|---|---|
| Toast `status` variants | Toast.kt:58 Information / Warning / Positive / Negative with colored fills; toast.md:50-57. Not disclosed as the library's | ref toast-87b3d6 has no variants or visuals | high |
| Toast close button | `closeable` X (Toast.kt; toast.md) | ref toast-87b3d6 only "can remain until dismissed"; partly covered | medium |
| `TextPlaceholder` | Placeholder.kt:75-83, placeholder.md:73: a ready-made text skeleton | ref placeholder-48ea86 has only the shimmer block and examples | high |
| ProgressSteps `onStepClick` | ProgressSteps.kt:90,127 makes steps clickable | ref progress-steps-82716e TalkBack note: steps are not buttons | high |
| `ColorScale` with fixed step counts | BaseChartColors.kt:140-149 throws for any other step count; charts.md:185-186 | Base gives the steps as pictures and a generator method; a hard error for other counts is a library API choice (borderline plumbing) | medium |
