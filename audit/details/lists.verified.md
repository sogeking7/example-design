# Audit check: lists, dates and data display

Checked against: `lists.md` (92 findings in CONTRADICTS, UNSOURCED-UNDISCLOSED and EXTRA). The project was only read, not changed.

Short paths: `ref/` = `reference/base.uber.com/`, `assets/` = `reference/base.uber.com/assets/`, `video/` = `reference/base.uber.com/embeds/video-date-time-pickers/`.
`X.kt` and `x.md` mean the same as in lists.md. Pictures were measured at their own scale (2x unless noted).

The auditor said the "Date time Pickers" video could not be checked. It can: `video/` holds `transcript.txt` and 6 stills (listed in `ref/EMBEDS.md`).
Those stills change C13, C14, U51, U54, U62 and others.

Counts: CONFIRMED 29, WRONG 24, PARTLY 29, RECLASSIFY 10 (92).

| id | verdict | short finding (after the check) | evidence (file:line) |
|---|---|---|---|
| C1 | CONFIRMED | Rows use 12 top and bottom, but the site's text says 16. Figma (2-line row = 68) backs 12. The site contradicts itself, and list-item.md does not say so | ref/components-data-display-list-item-96ccc3.md:116 "16 px top and bottom padding"; DesignTest.kt:141; ListItem.kt:175; list-item.md:174 |
| C2 | CONFIRMED | The VoiceOver hint "Touch and hold, then drag to reorder" is not the site's hint, and it names a different gesture | ref/components-data-display-draggable-list-3736ac.md:38 "double-tap and hold, wait for the sound"; BaseStrings.kt:84; draggable-list.md:99 |
| C3 | CONFIRMED | The handle label is "Reorder <item>"; the site's label is "Reorder" (disclosed) | draggable-list-3736ac.md:35; list-item-96ccc3.md:404; draggable-list.md:97-98 |
| C4 | CONFIRMED | Columns use a fixed minimum of 96 x font scale plus a weight share, not a width from their content. The doc does not disclose this | ref/components-data-tables-table-24d2e9.md:37 "dynamically size column widths based on content"; Table.kt:86-87, 141-145 |
| C5 | CONFIRMED | Checkbox and radio cells are always 24; Base uses 12/16/20 by density (disclosed) | table.md:187; spec pictures assets/e64d34490505, assets/808b7f767264 |
| C6 | PARTLY | The text says the gray selected border is `borderSelected`, but the site's own picture draws it 727272 (gray600), as the library does. Only the missing note in tag.md remains | ref/components-data-display-tag-62e25d.md:277 vs assets/2cbfae776807 (727272 border); BaseColors.kt:358; tag.md:133 |
| C7 | CONFIRMED | A tag with onClick has no trailing icon. The anatomy says it is required for actionable tags, and the pressed and selected pictures show it | assets/e9d23c778fdf; assets/c40c1b4d1e9c; Tag.kt:158-162; tag.md:82 |
| C8 | CONFIRMED | The cross target is narrowed below 48/44. The doc admits only "narrow target" | list-item-96ccc3.md:140 "Don't make tap targets smaller than 48 px"; Tag.kt:168-176; tag.md:154-155 |
| C9 | WRONG | Icons of 10/12 match the anatomy table and the picture (the heart is far smaller than the badge). "16 for small, 20 for medium" names the container sizes | ref/components-data-display-badge-554ab6.md:62-65 (16x16→10, 20x20→12), :359; assets/03f56e1cb8b6 |
| C10 | PARTLY | StatusBadge has no contentDescription parameter, and status-badge.md gives no way to voice it, as the site asks. A caller can still add semantics through `modifier`, so "never" is too strong | ref/components-feedback-status-banner-199f68.md:273, 290; StatusBadge.kt:36-41, 70; status-badge.md:66-67 |
| C11 | CONFIRMED | The code draws fallback icons at 80 and 112, sizes no source gives. The doc says "none", so doc and code disagree | ref/components-data-display-avatar-572f13.md:167, 182-186; Avatar.kt:53, 56, 116-117; avatar.md:95, 113-114 |
| C12 | PARTLY | The repeated year ("April 2026 – May 2026") breaks the Dates rule. The spaced dash is backed by the Dates TL;DR, and full months are allowed in a header. The video's week title is the picked date, "Dec 28, 2020", not the month(s) | ref/design-language-content-dates-44a4df.md:14 (spaces), :66 (no spaces), :77 (year once); video/0222.00.jpg; Calendar.kt:243-248; calendar-and-date-picker.md:111, 154 |
| C13 | WRONG | Spelling out the month in a calendar title is allowed for headers, and the site's own calendar shows "December 2020" | ref/design-language-content-abbreviations-2333c9.md:104 "for example, in a header"; video/0309.00.jpg, video/0715.00.jpg |
| C14 | PARTLY | Two-letter weekdays are what the site's own calendar shows ("Su Mo Tu We Th Fr Sa"). This conflicts with the Dates page's 3 letters, and calendar-and-date-picker.md does not mention the conflict | video/0168.00.jpg, video/0222.00.jpg, video/0309.00.jpg vs dates-44a4df.md:9, 20-24; Calendar.kt:318; calendar-and-date-picker.md:113 |
| C15 | PARTLY | "h" and "m" follow the time picker's own spec pictures; the Time content page says "hr" and "min". This is a site conflict that the doc does not mention | ref/design-language-content-time-266429.md:102-103 vs assets/92f660b9696e, assets/6e997a5312f5; TimePicker.kt:54-55; time-picker.md:70 |
| C16 | CONFIRMED | The duration value shrinks to fit; the site says it truncates and "Don't use auto resize" | ref/components-input-control-time-picker-96a4c2.md:197; ref/system-principles-product-inclusion-text-resizing-14427a.md:45; TimePicker.kt:198; time-picker.md:140 |
| C17 | CONFIRMED | The pinwheel focus ring has corners of 8; the site's focus picture has square corners | assets/caa3284dc25d; Pinwheel.kt:176 |
| C18 | CONFIRMED | The duration stepper focus ring is pill-shaped; the site's picture is a square-cornered box around the whole component | assets/83847e27d4f0; Stepper.kt:118 |
| C19 | CONFIRMED | The pinwheel reads "Hour, 6, 6 of 12"; the site's labels are "6 o'clock", "40 minute", "PM" (disclosed) | time-picker-96a4c2.md:266-320; Pinwheel.kt:182-195; time-picker.md:155-156 |
| C20 | PARTLY | One adjustable element is backed by the Stepper page. What holds: the buttons are taken out of focus, against the time picker page's separate Decrement/Increment stops, and "Increase"/"Decrease" are not the site's words (disclosed) | ref/components-input-control-stepper-*.md:45, 111-128; time-picker-96a4c2.md:284-338; Stepper.kt:128-147; BaseStrings.kt:57-58 |
| U1 | WRONG | The trailing text ends where the 64 column starts, and the 24 chevron is centered in it, so the gap is 20 | assets/b83f3cc968d8 ("Label + Chevron", 64 column) |
| U2 | WRONG | The support paragraph has its own full-width row below the trailing text | assets/5bc1f57ad045 "3rd line has its own row" (list-item-96ccc3.md:33) |
| U3 | WRONG | Two icon buttons of 36, 12 apart, the last centered in the 64 column | assets/b83f3cc968d8 "Icon buttons"; assets/5bc1f57ad045 "2 icon buttons" |
| U4 | WRONG | The stepper's last button is centered in the 64 column | assets/b83f3cc968d8 "Button icon should be center aligned in the 64dp container" |
| U5 | WRONG | Artwork padding of 8 is in the spec picture | assets/4ce044d68ae0 "80x80 with 8 side paddings" (list-item-96ccc3.md:297-299) |
| U6 | RECLASSIFY | CONTRADICTS: the library allows only small/medium artwork in compact rows, but the compact spec picture shows large (36) artwork | assets/8245fc5127a8 "Large artwork is taller than text", 8+36+8; ListItem.kt:53; list-item.md:176 |
| U7 | WRONG | Selection rows have no divider in any of the site's inset state pictures | assets/70897d1d7502, assets/11ad05afc423, assets/a79aedc257c0 (list-item-96ccc3.md:201-215) |
| U8 | PARTLY | Code and doc disagree. The doc's 2 fits the site's disabled selection row and the Figma tile test. The code's 3 for selected + disabled has no source | list-item-96ccc3.md:215 "2 px border borderStateDisabled"; DesignTest.kt:157-161; ListItem.kt:152; list-item.md:222 |
| U9 | WRONG | "Growing from the finger" restates the site: the layer starts where the user tapped and covers the row | ref/patterns-patterns-states-65ae6d.md:32; list-item-96ccc3.md:192; assets/6416cce61ad6 |
| U10 | PARTLY | Content sides 16 and bottom about 16 match the picture. The top 8 does not: the content starts right under the header | assets/141999a5c97c; Accordion.kt:76; accordion.md:135 |
| U11 | CONFIRMED | The grouped focus ring has 12 on every corner of every panel; the stack picture squares the middle panels | assets/43ff1f96a479; Accordion.kt:96 |
| U12 | WRONG | Same as U9 | ref/components-data-display-accordion-83c5d1.md:174 "starting from where the user tapped" |
| U13 | CONFIRMED | No source gives a touch gesture for starting a drag; "double-tap and hold" is for screen readers only | draggable-list-3736ac.md:34-47; DraggableList.kt:149-159 |
| U14 | RECLASSIFY | CONTRADICTS: make-room uses ease-out (0.2,0.8,0.4,1), which is not one of the site's five curves. Moving elements get Quintic EaseInOut | ref/design-language-motion-timing-77fcaf.md:21-25; BaseMotion.kt:28; DraggableList.kt:110 |
| U15 | CONFIRMED | No source gives swapping at half of the neighbor | DraggableList.kt:192-201 |
| U16 | RECLASSIFY | CONTRADICTS: the drop snaps without animation; the site gives Decelerate for snapping, also after a drag release | motion-timing-77fcaf.md:30 ("Entering, snapping"); ref/design-language-motion-transitions-312fab.md:75; DraggableList.kt:110 |
| U17 | PARTLY | Every picture shows the two-line handle on every row; only the MUST strength is the library's | assets/3924d0d09419, assets/b9837aa0a911 |
| U18 | WRONG | Edge-to-edge cell divider above bottom navigation and a border under the sheet header are both on the site | assets/2e1cb1dc30c9 "Cell divider" above the nav (divider-65ac57.md:73); ref/components-surfaces-sheet-033e0d.md:53, 149 |
| U19 | RECLASSIFY | UNSOURCED-DISCLOSED: foundations/color.md says all hex values come from Base Web 18.2.0. The light F3F3F3 matches the divider page picture; the dark 292929 has no site source | kmp/docs/foundations/color.md:5; assets/2e1cb1dc30c9 (dividers F3F3F3); divider.md:61 |
| U20 | WRONG | Table lines are E8E8E8 in every divider picture, also on zebra rows, which is the library's backgroundTertiary. Only the token name is the library's | assets/91a6439118b8, assets/a585e0ce216d (E8E8E8); BaseColors.kt:278 |
| U21 | WRONG | Zebra rows are F3F3F3 in the picture, which is backgroundSecondary | assets/a585e0ce216d; ref/components-data-tables-data-table-901301.md:25; BaseColors.kt:277 |
| U22 | PARTLY | The table page allows truncation, but the 1-line header (2 above 130%) is the library's, and the text-resizing page prefers wrapping | table-24d2e9.md:145; text-resizing-14427a.md:44; Table.kt:178 |
| U23 | CONFIRMED | The "when to use" advice for variants is on neither table page | table-24d2e9.md:40-101; table.md:111-117 |
| U24 | PARTLY | The Rows default fits the base pictures; the Small default does not (the base picture is the larger size) | assets/91a6439118b8 vs assets/9ddfe4416300; Table.kt:109-111 |
| U25 | WRONG | In all three alignment pictures the header takes its cells' alignment; only the MUST is the library's | assets/912dde780060, assets/be0e0c2ce194, assets/3fb08732ed46 (table-24d2e9.md:82-87) |
| U26 | CONFIRMED | No RTL rule for tables | table.md:224 |
| U27 | WRONG | The site draws the filters: search, "Select All / Clear", checkboxes, Exclude switch, Apply, range for numbers, start/end for dates | data-table-901301.md:182-188; assets/e9e0bb2d9d96, assets/a620a6d4f285, assets/0806632f035b |
| U28 | PARTLY | Sub-menus and multiple selection imply the menu stays open; the site never says it | ref/components-input-control-menu-2313a4.md:17, 29, 32; Menu.kt:92 |
| U29 | PARTLY | Width 4 and the side inset match the picture. Color (picture AFAFAF, library A6A6A6), minimum 24 and the 8 from the ends do not | assets/71ee200598d6; Menu.kt:296-309 |
| U30 | WRONG | Fade in 200 linear and out 100 linear is the site's Opacity enter/exit pattern | ref/design-language-motion-motion-116184.md:129; AnchoredPopup.kt:138-140 |
| U31 | CONFIRMED | The site gives no menu flip or start alignment; "preferred positioning" covers popovers only | ref/components-data-display-popover-752768.md:150; menu.md:165 |
| U32 | PARTLY | Header, paragraph and chevron type, color and padding match the pictures. The description line (paragraphSmall contentSecondary) has no source | assets/898e6c7134fe, assets/98305eb86cc9, assets/90939550d856; Menu.kt:133-159 |
| U33 | PARTLY | A tag with only onDismiss as one button that deletes is backed. tag.md contradicts itself: :154 matches the code, :163-164 says "the label is plain text" | tag-62e25d.md:385-387, 411-414 ("es, Button, Double-tap to delete"); Tag.kt:140-141; tag.md:154, 163-164 |
| U34 | CONFIRMED | "SHOULD use Medium or Large on a phone" has no source, and Medium (32) is under the 44/48 target anyway | tag.md:155 |
| U35 | RECLASSIFY | CONTRADICTS: the site labels a removable tag by its own text, with the action "delete" or "dismiss". The library says "Remove <text>" | tag-62e25d.md:213-214, 385-387, 411-414; BaseStrings.kt:82; Tag.kt:97 |
| U36 | RECLASSIFY | CONTRADICTS: every tag color has a Border in the spec, and static display tags show it in the examples. The library drops the border on display tags | tag-62e25d.md:231-319; assets/ea09f8e8d96b ("Delivery", "Women's clothing"), assets/18504fb3926d; Tag.kt:114-119; tag.md:68 |
| U37 | RECLASSIFY | CONTRADICTS: the example picture puts display tags 8 apart (16 px at 2x); the library says 4 | assets/ea09f8e8d96b (gap x 1050-1066); tag.md:126 |
| U38 | CONFIRMED | No source says the cross is drawn 4 larger; DesignTest fixes only gap + icon width | DesignTest.kt:201; Tag.kt:159, 180 |
| U39 | PARTLY | Gap and icon width are in DesignTest, and radius 4 fits "4px: small components like tags" (which also goes against 8 on Medium/Large). Heights, padding, border widths and text styles have no source, although tag.md:115 says they come from Figma | ref/design-language-corner-radius-corner-radius-1-0-*.md:28; DesignTest.kt:201; tag.md:115-122 |
| U40 | WRONG | The selected picture shows a darker, thicker border, and "Selected" in speech follows the screen-reader pattern for selected buttons | assets/c40c1b4d1e9c vs assets/18504fb3926d; ref/system-principles-mobile-screen-readers-screen-reader-content-*.md:76, 82 |
| U41 | CONFIRMED | Count padding 4 has no source | badge-554ab6.md:60-65; Badge.kt:78 |
| U42 | PARTLY | Ring width 2 fits the picture. The OnBrand ring is drawn inside the 8 dot, but the picture puts it outside (12 across) | assets/6c50505d4004; Badge.kt:126, 144-147 |
| U43 | CONFIRMED | BadgedBox centering on the corner and its inset have no source | Badge.kt:151-181; badge.md:62-63 |
| U44 | WRONG | A badge illustration as list-row artwork is on the list item page ("any size"), and 40 is a Base badge size | list-item-96ccc3.md:36 "a badge illustration ... configured in any size"; assets/4ce044d68ae0; ref/components-feedback-status-dialog-775209.md:272 |
| U45 | WRONG | The banner's dark-mode picture shows a dark fill, a light symbol and a ring in the status color | ref/components-feedback-status-banner-199f68.md:250; assets/607506037fff |
| U46 | PARTLY | A fixed circle fits "No scaling or reshaping". Letters that do not grow have no source and go against the text-resizing goals | avatar-572f13.md:80-81; text-resizing-14427a.md:42-46; Avatar.kt:130-133 |
| U47 | CONFIRMED | No source gives Medium 48 as the default size | Avatar.kt:80; avatar.md:111 |
| U48 | PARTLY | The badge center on the edge at 45 degrees matches the picture, and the padding table follows from it. The BottomEnd default has no source | assets/82ebcf53c371; Avatar.kt:87; avatar.md:148-155 |
| U49 | RECLASSIFY | UNSOURCED-DISCLOSED: foundations/color.md says all hex values come from Base Web 18.2.0 | kmp/docs/foundations/color.md:5; avatar.md:118-125 |
| U50 | PARTLY | Backed: ShallowBelow for the date-picker popup, black picked circle with white text, gray band, weekday row, label under the day. No source for 12 padding, 344, 8 gap, corners 12, 48/52/70/72, band 44/66, text styles, touched and hover looks | ref/design-language-elevation-elevation-1-0-*.md:46; video/0168.00.jpg, video/0222.00.jpg, video/0309.00.jpg; Calendar.kt:160, 305-403, 455-467 |
| U51 | WRONG | The week view swipes sideways in the video, and the slide transition gives the values: tap 500 Quintic EaseInOut, drag follows the finger, release snaps with Decelerate 400 | video/transcript.txt 3:29-3:37; motion-transitions-312fab.md:63-75; Calendar.kt:254-266 |
| U52 | RECLASSIFY | UNSOURCED-DISCLOSED: the doc says the video's scrolling months are not in the library, and that the month arrows follow Base Web | calendar-and-date-picker.md:9, 142-145; video/transcript.txt 3:20-3:29 |
| U53 | CONFIRMED | No source covers a tap before the start, a third tap, start = end, or crossing disabled days; the video only shows start, then end | video/transcript.txt 4:24-4:41; Calendar.kt:138-140 |
| U54 | WRONG | Every calendar in the video starts on Sunday | video/0168.00.jpg, video/0222.00.jpg, video/0309.00.jpg |
| U55 | PARTLY | "Select a date" is the sheet title in the video. The field behavior is disclosed as Base Web, which is not a counted source. "Tap picks and closes" has no source; the video confirms with a "Next" button | video/0222.00.jpg; calendar-and-date-picker.md:9, 133-134 |
| U56 | PARTLY | General screen-reader guidance backs the live region and "Selected". The calendar-specific reading (full-date days, hidden weekday row, week as a date range) has no source | ref/system-principles-mobile-screen-readers-talkback-*.md:304-313; screen-reader-content:76; Calendar.kt:297-303, 389-394 |
| U57 | PARTLY | The text field page allows cutting the input to one line; the 130% second-line rule is the library's | ref/components-form-fields-text-field-51073e.md:294-299; text-resizing-14427a.md:44; Calendar.kt:478 |
| U58 | RECLASSIFY | CONTRADICTS: shrinking the wheel text to fit goes against "Don't use auto resize" and the library's own "MUST NOT shrink text" | text-resizing-14427a.md:45; kmp/docs/accessibility/text-resizing.md:17; Pinwheel.kt:108-115 |
| U59 | PARTLY | Snapping and tap-to-center fit the video and "Like the iOS pinwheel". The snap and scroll motion uses Compose defaults, not Base's Decelerate | video/transcript.txt 12:09; time-picker-96a4c2.md:44; motion-timing-77fcaf.md:30; Pinwheel.kt:200, 209 |
| U60 | CONFIRMED | No source gives arrow keys on the pinwheel or stepper | Pinwheel.kt:177-181; time-picker.md:134 |
| U61 | PARTLY | Steps of 15 min are named in the video, and 0..24 h fits "24-hour rotation". 30 days is only example copy | video/transcript.txt 14:05-14:12; time-picker-96a4c2.md:196; TimePicker.kt:98, 161-162 |
| U62 | WRONG | The video drops the pinwheel into a sheet with a full-width button; the Set/Cancel and Cancel/Save examples imply the draft. Only the SHOULD is the library's | video/transcript.txt 11:44-11:51; video/0715.00.jpg; assets/cddfaa6ef896, assets/16d389e49159 |
| U63 | PARTLY | The row has to grow so the text is not clipped; growing linearly as 48 x fontScale is the library's choice | text-resizing-14427a.md:42-44; TimePicker.kt:175-187 |
| E1 | PARTLY | The draggable list shows no remove control, but Base 2.0 names a "Remove" action button at the end of a list item. The bare cross before the handle is the library's (disclosed) | ref/base-2-0-buttons-action-button-03fd89.md:162; assets/3924d0d09419; draggable-list.md:62 |
| E2 | PARTLY | Tags may use "all primitive colors" and "can be customized", so extra hues are allowed. Teal and lime are named nowhere on the site; their values come from Base Web (disclosed) | tag-62e25d.md:95, 227; tag.md:91-92 |
| E3 | CONFIRMED | No destructive menu item on the site; red text for destructive actions is given for buttons only. menu.md:103 does not say it is the library's | ref/components-action-button-756216.md:150; Menu.kt:87, 95 |
| E4 | WRONG | NoResults is the Empty state spec (headingXSmall and paragraphMedium in contentPrimary, 12 apart, 36 around, centered), which the site uses when a search finds nothing. Only putting it in a menu is the library's, and the doc does not cite Empty state | ref/components-data-display-empty-state-402ac7.md:71, 98; assets/3791bd58e0e5; Menu.kt:163-170 |
| E5 | CONFIRMED | The menu page gives no side or placement; only popovers take a "preferred positioning" | popover-752768.md:150; Menu.kt:201 |
| E6 | CONFIRMED | The site caps the count at "99+" only; `max` allows any cap (a cap above 99 breaks "at most 2 digits") | badge-554ab6.md:45, 225, 347; Badge.kt:64, 72 |
| E7 | PARTLY | Default 64 and the status rings are on the site: badge illustrations default to 64, badges come in 40-80, and the Empty state spec names the ring colors and the dark fill. Only making it a code component is the library's (disclosed). "40 only" is wrong | empty-state-402ac7.md:24; assets/3791bd58e0e5; dialog-775209.md:272-277; status-badge.md:6, 62 |
| E8 | WRONG | The 24-hour form is on the site: "Localization will handle regions using military time (24-hour format)" | ref/design-language-content-time-266429.md:25; time-picker-96a4c2.md:196; time-picker.md:84 |
| E9 | CONFIRMED | The site uses the pinwheel for time and date-time only; the generic `Pinwheel(columns)` is undisclosed | time-picker-96a4c2.md:40; time-picker.md:52-64; Pinwheel.kt:79-117 |

## Seen on the way (outside the three classes)

- D4 (Move up / Move down actions) is partly sourced: the site asks for custom actions for gesture actions on list items. ref/system-principles-mobile-screen-readers-mobile-screen-readers-40613e.md:84-91.
- menu.md:134 says a two-line option is 84, but DesignTest.kt:128 asserts 76: doc and Figma test disagree.
- C1 detail: the compact picture assets/8245fc5127a8 marks 8 padding, but its own caption says "Top and bottom padding is 12".
