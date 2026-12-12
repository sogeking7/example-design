# Audit: lists, dates and data display

Scope: ListItem, Accordion, DraggableList, Divider, SectionHeading, Table, TreeView, Menu, Tag, Badge, StatusBadge, Avatar,
Calendar, TimePicker, Pinwheel (code in `kmp/base-ui/src/commonMain/kotlin/io/baseui/components/`, docs in `kmp/docs/components/`).

Paths below are short: `X.kt` = `kmp/base-ui/src/commonMain/kotlin/io/baseui/components/X.kt`, `x.md` = `kmp/docs/components/x.md`,
reference files are in `reference/base.uber.com/`, images in `reference/base.uber.com/assets/`.

Figma rule applied: a value counts as Figma-sourced only if it is in `DesignTest.kt` or the "Figma file" section of `coverage.md`.
`DesignTest.kt` holds nothing for Calendar, DatePicker, Pinwheel, DurationPicker, Avatar or Badge, and only gap+icon widths for Tag.

Counts: CONTRADICTS 20, UNSOURCED-UNDISCLOSED 63, UNSOURCED-DISCLOSED 12, EXTRA 9.

## CONTRADICTS

| item | what the library does | what the sources say (reference checked) | confidence |
|---|---|---|---|
| C1 ListItem vertical padding | Standard rows use 12 top/bottom: ListItem.kt:175; list-item.md:174. Doc does not mention the conflict | Usage text of the site: "16 px top and bottom padding (12 px for compact)"; Specs: height dynamic above 32 of content; pictures 9cb3bd82d9c1 show 2-line rows of 76. But spec picture c60928a72107 annotates 12, and DesignTest (2-line row = 68) backs 12. Site contradicts itself, Figma decides, so the value is defensible, but the doc should say so (components-data-display-list-item-96ccc3.md) | high (conflict) |
| C2 DraggableList VoiceOver hint | "Touch and hold, then drag to reorder": BaseStrings.kt:84; DraggableList.kt:164; draggable-list.md:99 | List item page VoiceOver: "Draggable, double-tap and hold, wait for the sound, then drag to re-arrange" (components-data-display-list-item-96ccc3.md, components-data-display-draggable-list-3736ac.md) | high |
| C3 DraggableList handle label (disclosed) | "Reorder <item>": BaseStrings.kt:83; draggable-list.md:97-98 says "The library adds" the item name | Site label is "Reorder" (list item page VoiceOver) | high |
| C4 Table column widths | Fixed minWidth 96 x fontScale plus weight share: Table.kt:86-87, 141-145; table.md:101-102 | "Column spans will dynamically size column widths based on content" (components-data-tables-table-24d2e9.md) | medium |
| C5 Table checkbox/radio cells (disclosed) | Library Checkbox/Radio always 24: table.md:187 says Base uses 12/16/20 | Table page: control sizes 12/16/20 by density | high |
| C6 Tag Secondary Gray selected border | gray600 0xFF727272 (borderSecondarySelected): BaseColors.kt:358; Tag.kt:117; tag.md:133 | Secondary Gray: "Selected border: borderSelected" (components-data-display-tag-62e25d.md) | high |
| C7 Tag: actionable tag without trailing icon | A selection tag with onClick has no cross; "The cross is only for tags people can remove": Tag.kt:158-162; tag.md:82 | Anatomy picture e9d23c778fdf: "Trailing icon (required for actionable tags)" | medium (picture) |
| C8 Tag cross touch target (partly disclosed) | Target narrowed to icon + padding: Tag.kt:168-176; tag.md:154-155 ("narrow target, SHOULD use Medium or Large") | 48 x 48 touch target guidance (list item page, badge page "tap target of at least 44"); rule 3 of coverage.md | high |
| C9 Badge icon size | 10 small / 12 medium: Badge.kt:52, 55; badge.md:101. Doc silent on the conflict | Anatomy table: 16x16 icon 10, 20x20 icon 12. Content tab: "The icon size is fixed to the container size: 16 for small, 20 for medium". Site contradicts itself; nothing in DesignTest decides it (components-data-display-badge-554ab6.md) | medium |
| C10 StatusBadge can never be voiced | No contentDescription parameter; Icon contentDescription = null: StatusBadge.kt:36-41, 70; status-badge.md:66-67 "It has no spoken name" | Banner page VoiceOver/TalkBack notes: "Allow consumers to voice the image asset or ignore it" (components-feedback-status-banner-199f68.md:273, 290) | high |
| C11 Avatar icon fallback at 80 and 112 | Code draws icons at 32 (XLarge) and 46 (XXLarge): Avatar.kt:53, 56, 116-117. Doc says "none" and MUST NOT (avatar.md:95, 113-114): doc and code disagree | "XLarge 80 Not available", "XXlarge 112 Not available"; "icons are not available in larger sizes" (components-data-display-avatar-572f13.md:167-186) | high |
| C12 Calendar week title and spoken range | "April 2026 – May 2026": en dash with spaces, full months, year repeated: Calendar.kt:243-248; calendar-and-date-picker.md:111, 153-154 ("May 10, 2026 – May 16, 2026") | Dates: en dash "with no spaces around it"; Do "Jun–Aug 2019", "Feb 3–Jul 8, 2022"; Don't "Jul 3 – 4"; "If both dates are in the same year, include the year only once, at the end"; abbreviate months. (The TL;DR line says "with spaces", the body and every example say no spaces.) (design-language-content-dates-44a4df.md:14, 66-81) | high |
| C13 Calendar month title uses full month | "May 2026" / "December 2026" via monthTitle + months: TimePicker.kt:62; Calendar.kt:201; calendar-and-date-picker.md:110 | Dates: "Abbreviate months and days of the week, even in body text, unless doing so sacrifices clarity"; Do "Nov 2020" (design-language-content-dates-44a4df.md:27, 61) | medium (Figma/video may show full names) |
| C14 Calendar weekday names cut to 2 letters | name.take(2) "Mo Tu We": Calendar.kt:318; calendar-and-date-picker.md:113 | Dates: "Use 3-letter abbreviations for days of the week" (design-language-content-dates-44a4df.md:9, 20-24) | medium (Figma may show 2 letters) |
| C15 Duration units "h" and "m" | hourUnit "h", minuteUnit "m": TimePicker.kt:54-55; time-picker.md:70. Doc silent on the conflict | Time content page: "hr (not h)", "min (not m)" (design-language-content-time-266429.md:96-104). The time picker spec pictures (6e997a5312f5, 92f660b9696e) show "0 h 00 m": site contradicts itself | medium |
| C16 DurationPicker value shrinks | FittingText scales the font down instead of cutting: TimePicker.kt:198; LargeText.kt:37-45; time-picker.md:140 "gets smaller when it needs more than the width" | "The time stepper time value will truncate if the component is already at the full width of the device" (components-input-control-time-picker-96a4c2.md:197) | high |
| C17 Pinwheel focus ring corners | Ring with BaseRadius.medium (8) around a column: Pinwheel.kt:176 | Focus picture caa3284dc25d: 3px borderAccent rectangle with square corners | medium (picture) |
| C18 DurationPicker focus ring shape | Pill-shaped ring: Stepper.kt:118 (StepperRow, used by TimePicker.kt:177) | Stepper focus picture 83847e27d4f0: square-cornered rectangle around the whole component | medium (picture) |
| C19 Pinwheel spoken text (disclosed) | contentDescription = column label, state "6, 6 of 12": "Hour, 6, 6 of 12"; labels "Hour", "Minute", "AM or PM", "Date": Pinwheel.kt:182-195; TimePicker.kt:44-47; time-picker.md:155-156 ("The library reads the name of the column first") | VoiceOver label "6 o'clock", "40 minute", "PM", "6 of 12, Adjustable", hint "Swipe up or down to adjust value"; TalkBack "6 of 12 in list. 12 items", role TextView in RecyclerView (components-input-control-time-picker-96a4c2.md:266-320) | high |
| C20 Duration stepper accessibility (disclosed) | One element; buttons not focusable; custom actions "Increase"/"Decrease": Stepper.kt:128-147, 167; BaseStrings.kt:57-58; time-picker.md:159-160 | Buttons reachable one by one: "Decrement, Button, Disabled", "Increment, Button, Add one hour", plus the adjustable value (components-input-control-time-picker-96a4c2.md:284-338) | high |

## UNSOURCED-UNDISCLOSED

| item | what the library does | what the sources say (reference checked) | confidence |
|---|---|---|---|
| U1 ListItem text + chevron gap | 20, "text ends where the column starts": ListItem.kt:202; list-item.md:190 | Not given (list item page, spec pictures ec9ff71f3ec8, c60928a72107) | medium |
| U2 ListItem support paragraph below trailing text | Full width under the trailing text: ListItem.kt:69, 333-334; list-item.md:193 | Not given (list item page) | medium |
| U3 ListItem two icon buttons | 12 between them: list-item.md:67, 191 | Not given (list item page) | medium |
| U4 ListItem stepper at the end | Last button centered in the 64 column: list-item.md:192 | Not given (list item page) | medium |
| U5 ListItem artwork padding | "may shrink to 8": list-item.md:185 | Site: "padding can be adjusted", no value (list item page) | medium |
| U6 ListItem compact artwork | Only small/medium artwork in compact: ListItem.kt:53; list-item.md:176 | Stated on the accordion page for accordions only, not for list items | medium |
| U7 ListItem selection rows have no divider | ListItem.kt:176; list-item.md:211 | Not given (list item page) | medium |
| U8 ListItem selected + disabled | Code: outline 3 borderStateDisabled (ListItem.kt:152); doc: 2 (list-item.md:222). Code and doc disagree; neither value sourced | States page and list item page give no selected+disabled combination | medium |
| U9 list-item.md pressed line | "growing from the finger": list-item.md:219 (calibration doc line) | States page: layer starts where the user tapped; growth is in no source | high |
| U10 Accordion content padding | Default contentPadding top 8, bottom 16, sides 16: Accordion.kt:76; accordion.md:135 | Pictures 141999a5c97c, 6de650f72dba show content, no value written (components-data-display-accordion-83c5d1.md) | medium |
| U11 Accordion grouped focus ring | Rounded 12 on all corners for every panel of a group: Accordion.kt:96 | Grouped picture: middle panel square, only top/bottom panels have 12 at the outer ends (accordion page) | medium |
| U12 accordion.md pressed line | "It grows from the finger": accordion.md:156 (calibration doc line) | Growth in no source | high |
| U13 DraggableList drag start | Drag starts at once on the handle, no long press; a drag elsewhere scrolls: DraggableList.kt:149-159; draggable-list.md:90 | Draggable list page: no gesture spec; TalkBack page: "Double tap and hold to reorder" (screen-reader only) | high |
| U14 DraggableList make-room motion | Other rows move in 200 ms easeOut: DraggableList.kt:110; draggable-list.md:91 | Not on draggable list page or motion pages | high |
| U15 DraggableList swap point | Swap when the row passes half of its neighbor: DraggableList.kt:192-201; draggable-list.md:92 | Not given | high |
| U16 DraggableList drop | Drop snaps without animation; cancel restores: DraggableList.kt:142-155; draggable-list.md:93 | States page lists "On drag / On drag end / On dropzones" without motion values | high |
| U17 DraggableList handle rule | "MUST show the handle icon of two lines": draggable-list.md:66 | Not stated as a rule (draggable list page) | medium |
| U18 Divider placement | Cell divider edge to edge under a sheet title and above bottom navigation: divider.md:50-51 | Sheet page mentions a divider below the header; nothing about bottom navigation (components-data-display-divider-65ac57.md) | medium |
| U19 Divider hex values | borderOpaque F3F3F3 light / 292929 dark: divider.md:61; BaseColors.kt:287 | Color pages locked; dark theme not in Figma (foundation-level) | medium |
| U20 Table line color | backgroundTertiary, "one step darker than borderOpaque, visible on zebra rows": Table.kt:147, 226-227; table.md:162 | Not given (table and data table pages; pictures 587373a35ae1, 91a6439118b8 show lines, no token) | medium |
| U21 Table zebra color | backgroundSecondary: Table.kt:193; table.md:161 | Zebra exists, token not given | medium |
| U22 Table header lines | 1 line, 2 above 130% font: Table.kt:178; LargeText.kt:23; table.md:145 | Text resizing page: "Wrap text instead of truncate" | high |
| U23 Table variant guidance | "Medium for reading", "Spacious for rows that people tap", "Lines in the direction in which people read", "Off only when values explain themselves", "Top when cells hold several lines": table.md:111-117 | Not on table or data table pages | high |
| U24 Table defaults | size Small, dividers Rows: Table.kt:109-111 | No default given | medium |
| U25 Table header alignment rule | "MUST give the header of a column the same alignment as its cells": table.md:125 | Not stated | medium |
| U26 Table RTL | Mirroring rules: table.md:224 | Not stated | medium |
| U27 Table large-set filters | RangeSlider, Exclude switch, Select all / Clear: table.md:239-246 | Not in text; filter pictures not checked | medium |
| U28 Menu checked/submenu items keep the menu open | Menu.kt:92; menu.md:111, 164 | Not given (components-input-control-menu-2313a4.md) | high |
| U29 Menu scroll indicator | 4 wide, contentStateDisabled, min 24, 8 from ends: Menu.kt:296-309 | Indicator exists in pictures, no values | medium |
| U30 Menu motion | Fade in 200 linear, out 100: AnchoredPopup.kt:138-140; menu.md:167 | Motion pages give opacity patterns; menu motion not specified | medium |
| U31 Menu placement | Flips side, start-aligned to the anchor: menu.md:165 | Not given | medium |
| U32 Menu item type and color | Header labelLarge contentTertiary; paragraph paragraphMedium contentTertiary with 16/40 padding; trailing text and chevron contentTertiary; description paragraphSmall contentSecondary: Menu.kt:133-159; menu.md:138-146 | Not written on the menu page; Figma frame 21969-345087 listed but these values are not in DesignTest | medium |
| U33 Tag onDismiss alone | Whole tag becomes a button that removes it: Tag.kt:140-141. Doc says "With onDismiss alone, the label is plain text" (tag.md:154): doc and code disagree | Not given (tag page) | high |
| U34 Tag phone size rule | "SHOULD use Medium or Large" on phones: tag.md:155 | Not stated | high |
| U35 Tag remove label | "Remove <text>": BaseStrings.kt:82; Tag.kt:97; tag.md:72, 163 | Tag page screen-reader hints: "Double-tap to delete" / "Tap to dismiss" | medium |
| U36 Tag border only when interactive | Display tags have no border: Tag.kt:114-119; tag.md:68 | Not stated | medium |
| U37 Tag spacing | 4 between display tags, 8 between interactive: tag.md:126 | Not given | medium |
| U38 Tag cross size | Drawn 4 larger than the icon: Tag.kt:159, 180; tag.md:124 | Not given | medium |
| U39 Tag size table | Heights 20/24/32/40, padding 4/6/8/10, border 1/1/1/2, selected 1.5/2/2/3, radius 4/4/8/8, text styles: Tag.kt:63-73, 117, 121-128; tag.md:115-122, presented as "from the Figma file" | Only gap+icon widths are recorded in DesignTest (tagsKeepTheirWidths) | medium |
| U40 Tag selected look and speech | "Selected: darker, thicker border" (tag.md:146); "A selected tag says Selected" (tag.md:165) | Not stated | medium |
| U41 Badge count padding | 4 left and right of the number: Badge.kt:78 | Pictures 03f56e1cb8b6, 12d260a4e913 show the pill, no value | medium |
| U42 Badge hint outline | Ring of 2 (Badge.kt:126, 145; badge.md:105); OnBrand hint gets a 2 contentAccent ring and never an outline (Badge.kt:132, 147; badge.md:115) | iOS outline "matches the background color", width not given; picture 6c50505d4004 shows the OnBrand ring, no width (components-data-display-badge-554ab6.md:262-266) | medium |
| U43 BadgedBox placement | Badge centered on the top-end corner; inset of half the badge height "looks right on round buttons": Badge.kt:151-181; badge.md:62-63 | Not given | medium |
| U44 StatusBadge in list rows | "The artwork at the start of a list row that reports a result, such as a payment": status-badge.md:12 | Banner page only (badge as banner artwork) | medium |
| U45 StatusBadge theme | "Ring, fill and symbol follow the theme. The fill stays dark and the symbol light in both": status-badge.md:61 | Not stated; dark theme not in Figma | medium |
| U46 Avatar ignores text size | Circle and letters keep their size at large font scale (style / fontScale): Avatar.kt:130-133; avatar.md:127-128 | Avatar page: only "behave the same in narrow and wide viewports"; text resizing page asks to resize text and important icons | high |
| U47 Avatar default size | Medium 48: Avatar.kt:80; avatar.md:111 | No default size given | medium |
| U48 Avatar badge geometry | Badge center on the circle edge at 45 degrees, padding table 3/5/8/12 and 0/1/4/8, default badgeAlignment BottomEnd: Avatar.kt:87, 136-146; avatar.md:148-155 | Site: top to notify, bottom for status, side facing the screen center; no geometry (avatar page; Figma frame 20615-223985 values not in DesignTest) | medium |
| U49 Avatar hex values | 276EF1, DE1135, F6BC2F, ...: avatar.md:118-125 | Site names primitives only (and says "500 range" while listing 600s); Color pages locked (foundation-level) | medium |
| U50 Calendar visual specs | Padding 12 (Calendar.kt:160); popup max 344, 8 below, corners 12, ShallowBelow (Calendar.kt:455-467); title labelLarge (Calendar.kt:305); arrows 48 tertiary without fill, also disabled (Calendar.kt:326-342); weekdays labelMedium contentTertiary in a row of 52 (Calendar.kt:317-318); day circle 48 in row 52, with label 48x70 in 72, label 2 below in paragraphXSmall contentTertiary (Calendar.kt:344-348, 380-403); band backgroundTertiary 44/66 (Calendar.kt:347-357); picked backgroundInversePrimary/contentInversePrimary; touched 2 borderSelected + backgroundTertiary; hover 2 borderSelected (Calendar.kt:377-389); week 176/196 high. calendar-and-date-picker.md:6-7, 102-126 say they come from Figma "Date picker / Mobile" | Date picker page locked; none of these values is in DesignTest.kt or coverage.md "Figma file" | medium |
| U51 Calendar week motion | Arrows animate 500 ms easeAccelerateDecelerate; swipe snaps with dragRelease; one swipe = one week: Calendar.kt:254-266; calendar-and-date-picker.md:140-141 | No motion values in any page; video not verifiable from the saved copy | medium |
| U52 Calendar month does not swipe | calendar-and-date-picker.md:142; Calendar.kt:203-210 | Not given | medium |
| U53 RangeCalendar tap logic | Tap before start or a third tap starts a new period; start = end allowed; a period may cross disabled days: Calendar.kt:138-140; calendar-and-date-picker.md:137-139 | Not given | medium |
| U54 Calendar first day of week | Sunday by default, also in DatePicker: Calendar.kt:110, 134, 432; calendar-and-date-picker.md:86 | Not given | medium |
| U55 DatePicker behavior | Opens a month at the picked date or today; a tap picks and closes; placeholder "Select a date": Calendar.kt:424, 437-466; BaseStrings.kt:61; calendar-and-date-picker.md:133-134, 143 | Date picker page locked; doc attributes the field to Base Web, not a counted source | medium |
| U56 Calendar accessibility | Days are buttons read as the full date; only picked days say Selected; weekday row hidden; title heading + polite live region + announcement after an arrow; week title spoken as dates: Calendar.kt:297-303, 314, 389-394; calendar-and-date-picker.md:151-156 | Date picker page locked; no screen-reader spec elsewhere | medium |
| U57 DatePicker field lines | One line, a second line above 130% text, then cut: Calendar.kt:478; LargeText.kt:23; calendar-and-date-picker.md:106 | Text resizing page: "Wrap text instead of truncate" | high |
| U58 Pinwheel shrinks text to fit | Lowers fontScale so every wheel fits the width: Pinwheel.kt:108-115; time-picker.md:142-143 | Site: wrapping/truncation "should not happen in most pickers"; nothing on shrinking (time picker page, text resizing page) | high |
| U59 Pinwheel tap and fling | Tap on a row scrolls it to the middle; snap fling and scroll use Compose defaults, not Base motion: Pinwheel.kt:98, 200, 209; time-picker.md:138 | "Like the iOS pinwheel, swiping up or down ... scroll through all available options"; no tap or motion spec | medium |
| U60 Pinwheel/stepper hardware keys | Arrow up/down change the value: Pinwheel.kt:177-181; Stepper.kt (onKeyEvent in StepperRow); time-picker.md:134 | Focus state given, key behavior not | medium |
| U61 Time picker defaults | DurationPicker stepMinutes 15, range 0..24 h; DateTimePicker days 30: TimePicker.kt:98, 161-162 | VoiceOver example steps by 1 hour, 1..8; "30 days" appears only as example copy in picture cddfaa6ef896 | medium |
| U62 Pinwheel container rule | "SHOULD open the pinwheel in a Sheet ... a full-width button that confirms it. Keep the value as a draft": time-picker.md:98-99 | Examples show a full screen with Set and Cancel (cddfaa6ef896) and, wide, a popover with Cancel and Save (16d389e49159); no sheet rule | medium |
| U63 DurationPicker row grows | Row 48 x fontScale: TimePicker.kt:175-187; time-picker.md:140-141 | Spec pictures give 64 (8 + 48 + 8) only | medium |

## UNSOURCED-DISCLOSED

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

## EXTRA

| item | what the library does | what the sources say (reference checked) | confidence |
|---|---|---|---|
| E1 DraggableList remove button (disclosed) | onRemove cross, 8 gap, 56 extra, "Remove X": DraggableList.kt:74, 133-136; draggable-list.md:62, 79 | Draggable list has no remove control | high |
| E2 Tag Teal and Lime (disclosed) | BaseHue Teal, Lime: tag.md:91-92 | Not among Base tag colors | high |
| E3 Menu destructive item (undisclosed) | `destructive` paints the item contentNegative: Menu.kt:87, 95; menu.md:103 | Menu page has no destructive item | high |
| E4 Menu NoResults (undisclosed) | headingXSmall, 12/36 padding, centered: Menu.kt:163-170; menu.md:144 | Not on the menu page | medium |
| E5 Menu `side` parameter | Menu.kt:201; menu.md:103 | Not given | medium |
| E6 NotificationBadge `max` (undisclosed) | Any cap, "max = 9 gives 9+": Badge.kt:64, 72, 77; badge.md:90 | "When the count exceeds 99, the label displays as '99+'"; "Do not pass a raw integer above 99" | high |
| E7 StatusBadge component (disclosed) | A component with `size` (default 64) and `ringColor`: StatusBadge.kt:36-41; status-badge.md:6, 62 | Base has badges from the Asset library at 40 only (banner page) | high |
| E8 TimePicker use24Hour (disclosed) | 24 two-digit hours, no AM/PM: TimePicker.kt:77, 129-133; time-picker.md:84 | Site shows 12 hours only; Time content page: "Localization will handle regions using military time" | high |
| E9 Pinwheel with any columns (undisclosed) | Public Pinwheel(columns) for things like feet and inches: Pinwheel.kt:79-117; time-picker.md:52-64 | Base has time and date-time pinwheels only | high |

## Checked and sourced (not findings)

- Accordion stagger 200/250/300 capped at the third item and decelerate move (picture 40123242dee3); compact minimum 48 (picture 4991e4e2d858); inset 16/8; grouped corners.
- SectionHeading sizes, types, colors and 72x48 button target (pictures 342f9a1c53b6, 0ccfdb029df9, d1e2fb3b1e6b, 33a4e47951b0).
- Table densities 12/16/24, zebra first row, three-tap sorting, divider frame and line under the last row (9626e9dba34e, 587373a35ae1, 91a6439118b8).
- Badge 16/20, labelXSmall, 99+, hide at 0, circle to pill, 8 dot, five colors, iOS outline, silent badge with meaning in the parent label.
- StatusBadge shapes, dark fill, white symbol, status rings, white ring on colored banners (722df5c3967e, c3011e327acf, 58a3e6b24935).
- Avatar sizes, type styles, icon sizes to 64, colors and order, states, one letter at 24, badges top/bottom/facing center, screen reader examples.
- Pinwheel 214 high, 40 picked band, 12 inside each column, headingSmall/headingXSmall, 100% to 75% backgroundPrimary overlay, 1 borderOpaque keylines, rows 38 apart (how-to padding table), minutes 00-55 in steps of 5, "n of count"; stepper 64 = 8 + 48 + 8, 48/36 circle buttons, 16 gap, displayMedium/Small and Small/XSmall; landscape popover with Cancel/Save.
- DateTimePicker comma "Thu, May 14" (Dates page: "Thu, July 21" Do, "Thu Jul 21" Don't), although the pinwheel pictures show "Thu Jan 1"; the doc says so.
- DatePicker field format "May 14, 2026" (Dates page "Jul 15, 2020").
- Rules marked "(video)" in calendar-and-date-picker.md (disabled past days, period without gap, dayLabel, week view, RangeCalendar) cite the "Date time Pickers" video, which the saved copy does not contain. Not counted as findings, but they cannot be checked here.

## Reference files checked

- components-data-display-list-item-96ccc3.md (+ ec9ff71f3ec8, 9cb3bd82d9c1, c60928a72107, 8245fc5127a8)
- components-data-display-accordion-83c5d1.md (+ a6de048ae27f, 40123242dee3, 9293434d3e75, 4991e4e2d858, 43ff1f96a479, 141999a5c97c, 6de650f72dba)
- components-data-display-draggable-list-3736ac.md; the TalkBack page; Elevation 1.0; States page; Motion pages
- components-data-display-divider-65ac57.md; Sheet page
- components-data-display-section-heading-5587b7.md (+ 342f9a1c53b6, 0ccfdb029df9, e60c3d09b9ff, d1e2fb3b1e6b, 33a4e47951b0)
- components-data-tables-table-24d2e9.md, components-data-tables-data-table-901301.md (+ 9626e9dba34e, 587373a35ae1, 91a6439118b8)
- components-navigation-tree-view-730380.md
- components-input-control-menu-2313a4.md
- components-data-display-tag-62e25d.md (+ e9d23c778fdf)
- components-data-display-badge-554ab6.md (+ 12d260a4e913, 03f56e1cb8b6, 8f1f9060a313, 6c50505d4004, 792f6b290345)
- components-feedback-status-banner-199f68.md (+ 722df5c3967e, c3011e327acf, 58a3e6b24935)
- components-data-display-avatar-572f13.md
- components-input-control-time-picker-96a4c2.md (+ 0e38c134aff2, 56389c3144ec, b1971f2960d5, 16d389e49159, 6e997a5312f5, 9cb1adbfb5d4, 92f660b9696e, caa3284dc25d, 83847e27d4f0, 20aed301d262, cddfaa6ef896, 498bab950259)
- design-language-content-dates-44a4df.md, design-language-content-time-266429.md
- system-principles-product-inclusion-text-resizing-14427a.md, system-principles-building-a11y-first-a11y-first-process-4462ce.md
- kmp/docs/coverage.md ("Figma file", "Locked pages", "Videos and live demos"), kmp/base-ui/src/commonTest/kotlin/io/baseui/DesignTest.kt
