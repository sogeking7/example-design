# Verified: audit of inputs and controls

Paths: ref = `reference/base.uber.com/<page>.md:<line>`, assets = `reference/base.uber.com/assets/<id>.png`, code = `kmp/base-ui/src/commonMain/kotlin/io/baseui/...`, doc = `kmp/docs/...`. Picture sizes were measured in pixels; site pictures are 2x unless stated.

The project was edited after the audit (inputs.md 02:40). Checkbox and radio motion were already removed (Checkbox.kt:93, Radio.kt:50, checkbox.md, radio.md:138), and docs/patterns/states.md (02:47) now gives the press timing. Other line numbers are as the audit cites them.

| id | verdict | short finding (as it stands after the check) | evidence (file:line) |
|---|---|---|---|
| 1a-01 Large padding | PARTLY | Only the doc wording holds: the doc says 14 where the site says 16, with no note. The claim that the site's 16 cannot be met is wrong: the picture shows a 24 content band with 16 above and below, and the library's 24 icons sit 16 from the edges. | ref components-form-fields-text-field-51073e.md:401-403; assets/e24edc859604; doc components/text-field.md:202 |
| 1a-02 Incomplete icon | RECLASSIFY | An undisclosed pick in a site conflict. The text names circle_x, but every site picture shows "!", which is what the library uses. The doc does not note the conflict. | ref text-field:179; assets/48d281105d59, 641bd997a434, PIN assets/aed62fe330ee (ref pin-code:80) |
| 1a-03 Password autofill | RECLASSIFY | Disclosed as an interpretation of the forms page: "MUST NOT fill in a password automatically. PasswordField only lets the password manager of the phone offer one." | doc patterns/forms.md:117; ref patterns-patterns-input-forms-764ae2.md:14 |
| 1a-04 Password rules placement | PARTLY | Wrong that the live check/cross list is on no page: the Login example shows it below the password field. What holds: the same picture and the inclusive-content page also put the rules above the field, and the doc names "below" only. | assets/e8ebf8d25a73 (ref text-field:83); ref system-principles-product-inclusion-inclusive-content-0461e9.md:47; doc text-field.md:164 |
| 1a-05 Over-limit counter | WRONG | The site's own pictures show exactly "28/24" and "21/18" in red, with the text kept. The site outranks Figma's "17 over", and that difference is disclosed in coverage.md:318. | assets/801ca01d0ee4 (ref text-field:141), assets/ad494d631ad6 (ref text-field:143); doc coverage.md:274-278, :318 |
| 1a-06 Checkbox motion | CONFIRMED | The finding was real (the 2.0 page says "Do not invent timing"). It has been fixed since: the box now changes at once. | ref base-2-0-control-checkbox-48d6dc.md:153-155; code components/Checkbox.kt:93 (now) |
| 1a-07 Checkbox iOS wording | CONFIRMED | The 2.0 VoiceOver table says "unchecked" and the library says "Not checked" on iOS. Low impact, and the 2.0 page is marked "Future". | ref base-2-0-control-checkbox:142, :3; ref components-input-control-check-83ffb9.md:239 |
| 1a-08 Radio tap on selected | CONFIRMED | The site says a tap toggles between filled and unfilled, and TalkBack offers "Double-tap to toggle" on the checked option. The doc's "changes nothing" does not note this (medium confidence). | ref components-input-control-radio-0982fd.md:51, :213; doc radio.md:135 |
| 1a-09 Empty small/medium stars | WRONG | The Type and color picture labels the empty small and medium stars "BorderSelected". The text sentence names the fill color only. | assets/62f7402783ee (ref star-rating:284); ref :286 |
| 1a-10 Large empty star outline | CONFIRMED | The site's large empty star has a stroke of about 3 (6 px at 2.09x). The library uses the outlined Material Symbol, whose stroke is about 4 at 48, while the doc says 3. | assets/62f7402783ee measured; code components/StarRating.kt:105, :112; doc star-rating.md:115 |
| 1a-11 Segmented label wrapping | PARTLY | It does contradict the segmented page ("not configured to wrap"). But the text-resizing page asks to "Wrap text instead of truncate", so wrapping at large sizes has a site source. The 130% threshold is the library's own. | ref components-input-control-segmented-control-05421e.md:157; ref system-principles-product-inclusion-text-resizing-14427a.md:44, :20 |
| 1a-12 MultiSelect stays open | CONFIRMED | Misattributed: Base Web closes after a choice, also for multi-select. No site page says otherwise. | node_modules/baseui/select/default-props.js (closeOnSelect: true); select-component.js:418, :432 |
| 1a-13 Country list size | CONFIRMED | 320 x 280 is not Base Web (400 x 400) and not in DesignTest. Misattributed. | node_modules/baseui/phone-input/constants.js:21-22; code components/PhoneNumberField.kt:147, :151 |
| 1a-14 Card grouping | CONFIRMED | credit-card-type gaps are [4,8,12] for Visa and the like, and [4,10] for Diners. The library uses 4-4-4-4 and differs for 19-digit and Diners numbers. Misattributed. | node_modules/credit-card-type/lib/card-types.js:10, :58; code components/PaymentCardField.kt:54-55 |
| 1a-15 File list text to buttons | CONFIRMED | The pictures show 8 from the text to the 48 box (14 to the visible button), and 4 on error. The library uses 16 to the visible 36 button. Small. | assets/d9b98f7701a2 (ref file-upload:436), assets/41cff0a83edb (:432); code components/FileUpload.kt:153-154 |
| 1b-01 Preselected pressed | CONFIRMED | The disclosure is present. | doc checkbox.md:167-168 |
| 1b-02 Radio TalkBack wording | CONFIRMED | The disclosure is present. | doc radio.md:145-146 |
| 1b-03 Radio label style | CONFIRMED | The disclosure is present. | doc radio.md:116 |
| 1b-04 Segmented active outline | CONFIRMED | The disclosure is present. | doc segmented-control.md:129 |
| 1b-05 Segment role | CONFIRMED | The disclosure is present. | doc segmented-control.md:158 |
| 1b-06 Field error/loading wording | CONFIRMED | The disclosure is present. | doc text-field.md:277-278; doc pin-code.md:141 |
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
| T-12 Over-limit typing allowed | WRONG | Site pictures show text past the limit kept, with a red "28/24" and "21/18". | assets/801ca01d0ee4 (ref text-field:141), ad494d631ad6 (:143) |
| T-13 LTR digits | CONFIRMED | No right-to-left rule for numbers on the site. | site-wide grep "right-to-left/RTL": only ref navigation-header:77 |
| T-14 Spinner size in a field | WRONG | The site's loading picture has a ring of 40 px at 2x, which is 20 (the Medium enhancer), and a stroke of 5 px, which is 2.5 = size/8. | assets/5a6c1035b979 (ref text-field:189-190) |
| T-15 One message at a time | WRONG | The site says "Avoid showing multiple validation messages at once", and its Don't picture shows two messages under one field. | ref text-field:113; assets/641bd997a434 |
| T-16 Main button above keyboard | WRONG | A site example shows the Save button right above the keyboard. | assets/9c5e160c9d28 (ref components-form-fields-pin-code-75bf86.md:120) |
| T-17 Select/DatePicker closes keyboard | CONFIRMED | No source. | doc text-field.md:260 |
| T-18 ImeAction guidance | CONFIRMED | The forms page asks only for the right keyboard type. Next and Done are on no page. | ref input-forms:11 |
| S-01 Select arrow color/direction | PARTLY | The closed arrow is contentTertiary (#5E5E5E) in a site picture. The open color and the direction are the library's own. | assets/eb562da5318e (ref components-data-display-tag-62e25d.md:~378) |
| S-02 Verdict before arrow | CONFIRMED | No source. | code components/TextField.kt:459 |
| S-03 List height 336 | CONFIRMED | No max on the site. The menu picture shows a 328-high container that scrolls, which is not 336. | assets/71ee200598d6 (ref components-input-control-menu-2313a4.md:14); code components/Menu.kt:238 |
| S-04 No results view | CONFIRMED | No source. | doc select.md:74 |
| S-05 Second line above 130% | CONFIRMED | No "130" anywhere on the site. | site-wide grep "130%" |
| S-06 Role per platform | WRONG | TalkBack uses spinner = "Dropdown list", and the annotations page reads a country field as "Dropdown list". VoiceOver uses button. | ref system-principles-mobile-screen-readers-talkback-519906.md:150; ref annotations-74ace1.md:223-226; ref voiceover:118 |
| S-07 Tags in MultiSelect | PARTLY | The kind is sourced: the gray primary tag (#727272 fill, white text) is what the pictures show, 4 apart. "Small" for every field size is not: the pictures show 40-high tags in a 56 field and 20-high tags in a 36 field. | assets/019f3fb9c89b, eb562da5318e; code theme/BaseColors.kt:350-352; code components/Select.kt:137-141 |
| S-08 Default texts | CONFIRMED | No source. | code components/Select.kt:44, :50-51, :180 |
| P-01 Country list popup | PARTLY | The 12 corners and the shallow-below shadow come from the Menu page. The 8 gap is the library's own. | ref components-input-control-menu-2313a4.md:14 |
| P-02 Country arrow color | PARTLY | Same as S-01: the closed contentTertiary is in a picture, the open color is not. | assets/eb562da5318e |
| P-03 Status coloring | CONFIRMED | No source. | code components/PhoneNumberField.kt:109 |
| P-04 Paste strips dial code | CONFIRMED | No source. | doc phone-and-card-fields.md:86-87 |
| P-05 Flag rule | CONFIRMED | No source, and it goes against the doc's own "adds no design rules". | doc phone-and-card-fields.md:8, :56 |
| PIN-01 Gap 10 | WRONG | Measured in the Large state picture: 20 px at 2x = 10 above and below the slots. The text field picture gives 8 by the same method. | assets/889880c8251e (ref pin-code:77) |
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
| PIN-12 Height stays when slots shrink | WRONG | A site example shows 8 slots about 41 wide and 56 high. | assets/9c5e160c9d28 (ref pin-code:120) |
| CB-01 Box geometry | WRONG | Measured: a 40 px square at 2x = 20, a 6 px outline = 3, sharp corners. | assets/3df2e21b34c9 (ref check:95) |
| CB-02 Preselected mark | CONFIRMED | The site's preselected check (checkmark_small) is drawn larger than the in-box check. The library uses the same icon for both. | ref check:91; assets/3df2e21b34c9 |
| CB-03 Preselected reading | CONFIRMED | An interpretation, though a logical one: preselected means "from a previous session". Low impact. | ref check:92 |
| CB-04 Focus ring | PARTLY | The ring around box and label is sourced. The site picture has square corners; the library rounds them by 4. | assets/64192c6afefb (ref check:124); code Checkbox.kt:126 |
| R-01 Ring geometry | WRONG | Measured: a 44 px circle at 2x = 22, a 3 ring, and a 6 hole. | assets/a8adc7e51614 (ref radio:57), f9f92c73dfd7 |
| R-02 Hole animation | CONFIRMED | The finding was real. It has been fixed since: the dot appears at once. | code components/Radio.kt:50; doc radio.md:138 |
| R-03 Spacing 48 | WRONG | The Behavior picture has option centers 96 px apart at 2x = 48. | assets/0524d6f8b838 (ref radio:54) |
| R-04 Example "short to long" | CONFIRMED | No ordering rule on the site; the "logical order" rule itself is unsourced too. | ref radio:140-164 |
| SW-01 iOS knob shadow values | PARTLY | The site asks for the "Native iOS style". The three layers are the library's reading of UISwitch and are not on the site. | ref components-input-control-switch-005456.md:132 |
| SW-02 Style rule | PARTLY | The site gives one look per platform, and Android for mobile web. The SHOULD NOT wording is the library's own. | ref switch:120-136, :162 |
| SW-03 Label | CONFIRMED | No metrics for a label. The only switch picture with a label puts the text first (about 16 type) and the switch at the end, unlike labelLarge 16 after the switch. | assets/a7b8db27fc75 (ref switch:~190) |
| SW-04 RTL | CONFIRMED | No source. | site-wide grep "right-to-left" |
| SL-01 Knob shadow values | CONFIRMED | The pictures show a shadow, but no values are given. | assets/8bccddbe32af |
| SL-02 Value bubble | WRONG | Measured: 96 px at 2x = 48 high, fully round, about 16 beside the text, a stem 8 px = 4 wide, and about 20 to the knob. | assets/58fe2679df4b (ref slider:110) |
| SL-03 Keyboard step 1% | CONFIRMED | The site has arrow keys and ten steps for Page Up/Down. 1% is the library's own. | ref slider:81, :90-91 |
| SL-04 Range tap | CONFIRMED | The site says only that a tap on the track selects. | ref slider:81 |
| SL-05 Haptics | CONFIRMED | No page mentions slider haptics, and the Haptics page is locked. | grep "haptic" |
| SL-06 Rule strength | CONFIRMED | The site says "should provide immediate feedback ... Consider". The doc says MUST. | ref slider:68 |
| SL-07 "$7+" | WRONG | The Uber Eats example shows "$1 $3 $5 $7+". | assets/4e809de18333 (ref slider:~175) |
| SL-08 Disabled track | WRONG | The disabled pictures show a gray knob without a shadow and no active part. | assets/5290149fbf0f (ref slider:104), 1fb9ead9c2ef (:132) |
| ST-01 Focus ring | PARTLY | The ring around the whole stepper is sourced. The picture shows small rounded corners, not a pill. | ref stepper:45; assets/7766efde1d62 (ref stepper:57) |
| ST-02 Value min width 24 | CONFIRMED | Measuring the picture was inconclusive. | assets/75a554d80658 |
| ST-03 Up/Down keys | CONFIRMED | No source. | ref stepper |
| ST-04 RTL | CONFIRMED | No source. | ref stepper |
| ST-05 Rules | CONFIRMED | The site says only "best" for the default (SHOULD strength), and nothing about a label or a limit. | ref stepper:24 |
| SR-01 Spoken text of descriptive ratings | CONFIRMED | No screen reader text on the site. Its Content tab reads like "4.2 stars (from) 6311 ratings", not "Rated 4.6". | ref star-rating:69-71 |
| SR-02 No way back to 0 | CONFIRMED | No source. | ref star-rating:~84-86 |
| SR-03 Up/Down keys | CONFIRMED | No source. | ref star-rating |
| SR-04 Focus ring | PARTLY | The 3 borderAccent ring around the whole row is sourced. The picture has square corners; the library rounds them by 4. | ref star-rating:112-113; assets/ccda70181487 |
| SR-05 Star sizes 16/24 | WRONG | Measured at 2x: the pitch is 18, 28 and 56, which means 16+2, 24+4 and 48+8. | assets/32824b47e2be (ref star-rating:272) |
| SC-01 Tile motion | RECLASSIFY | Disclosed: the Library column of the motion doc gives "200 for the tile", so it is marked as the library's value. The quintic easing is not stated there. | doc foundations/motion.md:114, :136 |
| SC-02 Top and icon-only sizes | PARTLY | The site does show an icon above a smaller label (measured about labelXSmall). The library's 20 icons contradict the pictures, which show 16 icons both above a label and alone. Padding 4 is not backed either: the picture's track is 58, not 52. | assets/2f660a8c4a52 (ref segmented:80), c01c598dd777 (:78), 845f02222742 |
| SC-03 Track 60 with second line | WRONG | The metrics picture has a track of 120 px at 2x = 60 (8+16+20+8, plus 4+4). | assets/845f02222742 (ref segmented:205) |
| SC-04 Text styles | WRONG | The Type and color picture names LabelSmall and ParagraphXsmall. | assets/b64e3460e9b4 (ref segmented:210) |
| SC-05 Text size cap 130% | CONFIRMED | No cap on the site, which asks for 200% without loss. | ref text-resizing:20, :44 |
| SC-06 Second line on all or none | CONFIRMED | The pictures always show all or none, but there is no rule. | assets/845f02222742 |
| SC-07 Disabled active tile | WRONG | The disabled picture shows the active tile without an outline. | assets/457db916c34c (ref segmented:132) |
| FU-01 List box | WRONG | Measured: a 4 px outline at 2x = 2, in #F3F3F3 (borderOpaque), with corners of about 12. | assets/4a1124bb9547 (ref file-upload:322); code theme/BaseColors.kt:287 |
| FU-02 Grid and carousel 8 apart | WRONG | Measured: the mobile grid is 8 apart both ways, the carousel is 8 apart, and the web grid is 8 apart sideways. | assets/7565e068ddec (ref file-upload:371), 4aec77e65452 (:336), d10cc8dfeef1 (:330) |
| FU-03 Media corners 12 | WRONG | Measured: a corner radius of about 24 px at 2x = 12. | assets/7565e068ddec |
| FU-04 Media error icon | WRONG | Measured: a 15 glyph, which is an 18 icon, about 8 from the top and end. | assets/f6e97636a3bc (ref file-upload:293) |
| FU-05 Unknown progress | WRONG | Progress circle defines an indeterminate circle for unknown progress, and switching to a determinate one once the time is known. | ref components-data-display-progress-circle-6945cd.md:38, :100; ref file-upload:254 |
| FU-06 Rule strength | CONFIRMED | The site says "should provide feedback", the doc says MUST. | ref file-upload:108 |
| FU-07 Retry and remove | PARTLY | Every state picture shows the buttons. The SHOULD rule itself is not written on the site. | assets/41cff0a83edb, 9aa4bc3c136b |
| X-01 enforceLimit | CONFIRMED | Extra. The site keeps text over the limit. | assets/801ca01d0ee4 |
| X-02 PasswordField reveal button | WRONG | Exists on the site: an eye at the end of the password field. Only its words are unsourced (T-03). | assets/e8ebf8d25a73 (ref text-field:83) |
| X-03 StarRating enabled | CONFIRMED | Extra, already disclosed "Not on the page". | doc star-rating.md:127 |
| X-04 SegmentIconPosition.Top | WRONG | On the site: icons above labels. Its sizes differ (SC-02). | assets/2f660a8c4a52 (ref segmented:80) |
| X-05 Per-segment enabled | WRONG | The disabled picture shows one enabled segment between disabled ones. | assets/457db916c34c (ref segmented:132) |
| X-06 Stepper accessibility actions | CONFIRMED | The site says only "adjustable". | ref stepper:86 |
| X-07 Select readOnly, loading | PARTLY | Read-only is in DesignTest. Loading for a select is not. | kmp/base-ui/src/commonTest/kotlin/io/baseui/DesignTest.kt |
| X-08 Switch style override | PARTLY | The site uses the Android look on iOS for mobile web, but a public override is the library's own. | ref switch:162 |
| N-01 PIN doc vs code announcement | PARTLY | The mismatch is real but the other way round. Android announces through the hint row's live region; iOS announces through Announcement, which runs only on Apple. The outdated part is "VoiceOver reads it with the field". Also, without a hint Android says nothing. | code FormControl.kt:135, :166-168; code foundation/Announce.kt:13, :24; doc pin-code.md:143 |
| N-02 FileUpload compact/media announcements | CONFIRMED | The compact item has no live region on Android (Announcement covers iOS only), and the media item announces nothing on failure, while the doc says both are announced. | code FileUpload.kt:182, :192, :206, media :258-282; doc file-upload.md:223 |
| N-03 Double announcement | WRONG | It cannot happen: Announcement returns early on Android, and Compose for iOS does not know live regions. | code foundation/Announce.kt:13, :24 |
| N-04 "Couldn't upload" | CONFIRMED | Backed by the messages guide ("Failed: Avoid ... Couldn't process your payment"), but file-upload.md gives no reason. | ref design-language-content-messages-000786.md:68; doc file-upload.md:61 |
| N-05 Press-layer timing not in docs | CONFIRMED | True at audit time. Fixed since: "grows from the finger in 200, fades in 100" (edited 02:47). | doc patterns/states.md:17; code foundation/Pressed.kt:17 |
| N-06 "200 ms for controls" | PARTLY | The motion pages give 200 only for color, and 500 for position and size, so the claim does not follow from them. But the Switch page gives "transform 200ms ease", and the motion pages call their defaults a "starting point". | ref design-language-motion-motion-116184.md:151, :153, :157, :123; ref switch:141; doc coverage.md:306-309 |
| D-04 (disclosed) File upload screen reader words | PARTLY | "Couldn't upload" is guide-backed (see N-04). The rest of the screen reader behavior stays unsourced, as the doc says. | ref messages:68 |
