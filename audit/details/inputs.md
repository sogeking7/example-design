# Audit: inputs and controls (unsourced or contradicting design decisions)

Paths, short form used below:
- code = `kmp/base-ui/src/commonMain/kotlin/io/baseui/components/<File>.kt:<line>`
- doc = `kmp/docs/components/<file>.md:<line>`
- ref = `reference/base.uber.com/<page>.md` (asset pictures as `assets/<id>.png`)

Line numbers are those of the files as read during the audit (nothing in the project was changed).

Sources checked (text read in full or grepped value by value):
- Component pages: components-form-fields-text-field-51073e, components-form-fields-pin-code-75bf86, components-input-control-check-83ffb9, base-2-0-control-checkbox-48d6dc, components-input-control-radio-0982fd, components-input-control-switch-005456, components-input-control-slider-30cac1, components-input-control-stepper-53dd73, components-input-control-star-rating-99faf6, components-input-control-segmented-control-05421e, components-input-control-file-upload-5555b5, components-data-display-list-item-96ccc3, components-data-display-progress-circle-6945cd, components-action-button-dock-46ed03. The Select page is locked (coverage.md).
- Patterns and foundations: patterns-patterns-input-forms-764ae2, patterns-patterns-states-65ae6d, patterns-patterns-selection-464328, design-language-motion-timing-77fcaf, the motion and transitions pages (grep), system-principles-product-inclusion-inclusive-content-0461e9, system-principles-product-inclusion-text-resizing-14427a, design-language-content-messages-000786, a full-site grep for "haptic", "keyboard", "130", "couldn't".
- Spec pictures viewed: text field 6f4bea5e96ff (enhancer 16/20/24), 0190d511e4f8 (hint icon 14, gap 4), 7504a680acac (counter icon 14, 8 / 8), 019f3fb9c89b (tags 4 apart), e24edc859604 (Large 16/16), a87011c6a1dc (read-only), 48d281105d59 (incomplete), 367ddee88059 (error); checkbox 02aa0347c2fe, d2551d6e24f5, 9ce3da98deca; radio f9f92c73dfd7, 45a4753c8a06; switch bdff6d5722c7; slider c5f65da8b477, be7bff6ff246, ac1ff83c54f4, 21fb2aa46423, 58fe2679df4b; segmented control 845f02222742; PIN a82ea805c5ed, 94e4df5ead94, 7ed83a7c3cbf, aed62fe330ee, 605d2a7cec6a; file upload eacbc14b0afd, 115a954648f2, d9b98f7701a2, 41cff0a83edb, 9aa4bc3c136b, 1b482142cfd5, 0bf7830da7ad, f6e97636a3bc, d6568750756d, 858122977124.
- Figma: only `kmp/base-ui/src/commonTest/kotlin/io/baseui/DesignTest.kt` and the "Figma file" section of `kmp/docs/coverage.md`.
- Not a counted source, but checked because the docs credit it: Base Web 18.2.0 in `node_modules/baseui` (select `closeOnSelect`, phone-input dropdown size, payment-card) and `node_modules/credit-card-type`.

Values that the pictures confirmed, so they are not listed below: text field enhancer artwork 16/20/24, hint icon 14 + 4, counter icon 14 + 8, tags 4 apart, read-only white fill; checkbox labelLarge + 16 and the web sizes, the "64 column" in list items; switch 52x32 / 28 knob and 34x14 / 20 knob; slider knob 28, track 2, end cap 14, stop gaps 4, height 48, side 16, icons 24 + 16, all slider colors, black knob while active; segmented control badge 16, dot 8, leading icon 16, spacings 4/8/12, radii 12/8, min height 48; PIN square slots 4 apart, status icon and spinner at the end of the label row, accent spinner; file upload action zone 16/16/8, list item 16 padding, artwork 64 with corners 8, 2 outlines, 48 touch boxes, compact retry in place of delete, "Upload successful".

---

## 1. CONTRADICTS

### 1a. Not disclosed in the component doc

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Large text field padding | 14 top and bottom: `FieldSize.Large(56.dp, 14.dp, 24.dp)` code FormControl.kt:59; doc text-field.md:202 "14" | ref text-field "Large: Top/Bottom `16px`", picture e24edc859604 also shows 16/16. With the Figma height 56 (DesignTest) and `ParagraphLarge` (line 28) the site cannot be met; the library picked 14 and does not say so | high |
| Incomplete icon | `MaterialSymbols.RoundedFilled.Error` ("!" in a circle) code TextField.kt:397; doc text-field.md:236 "filled error icon" | ref text-field States text: "receives a `circle_x` icon with a `contentNegative` fill". The pictures (48d281105d59, PIN aed62fe330ee) show "!". Site disagrees with itself; the doc does not mention the conflict | medium |
| Password autofill | `PasswordField` defaults to `ContentType.Password` code TextField.kt:312; PinCode masked uses `ContentType.Password` code PinCode.kt:97; doc text-field.md:59, :91 (`NewPassword` "suggest a strong one") | ref patterns-input-forms: "Use auto-fill ... But never auto a password for safety and security reasons." | medium (wording of the site is loose) |
| Password rules placement | doc text-field.md:164 "SHOULD list its rules below the field, each with a check or a cross that changes while people type" | ref inclusive-content: password microcopy "should come before the input field. Do not add instructional or helper microcopy after input fields". The live check/cross list is on no page | high |
| Over-limit counter | "28/24" in `contentNegative` code FormControl.kt:150; doc text-field.md:181, :251 | Figma file counts in words, "17 over" (coverage.md, "In the file, but not in the library"). Disclosed only in coverage.md, not in text-field.md | high |
| Checkbox motion | fill animates 200 ms with `easeOutCurve` (snap with reduced motion) code Checkbox.kt:97-100; check mark and border switch at once code Checkbox.kt:137, :141-144; not mentioned in checkbox.md (the "do not invent" note sits only in the 2.0 section, checkbox.md:194-196) | ref base-2-0-control-checkbox: motion "not yet specified ... Do not invent timing or easing", and "the box swaps between a border outline and a filled surface, and the checkmark appears or disappears in the same moment". Motion page: color changes are linear, not ease-out | high |
| Checkbox iOS "unchecked" wording | `strings.unchecked` = "Not checked" also on iOS code Checkbox.kt:118 | ref base-2-0-control-checkbox VoiceOver table: "unchecked" (1.0 page TalkBack says "Not checked") | medium (low impact) |
| Radio tap on the selected option | doc radio.md:135 "A tap on the selected option changes nothing" | ref radio:51 "Users can tap or click a radio to toggle between filled and unfilled"; VoiceOver "Double-tap to toggle" | medium (site wording may only describe the normal change) |
| Empty small/medium stars | `c.borderSelected` code StarRating.kt:102; doc star-rating.md:114 | ref star-rating: "Small and medium stars use ContentPrimary". Same light value, different token (differs in any theme that splits them) | high |
| Large empty star outline | Material Symbols outlined Star at 48 dp code StarRating.kt:105, :112, stroke about 4 dp; doc star-rating.md:115 "outline 3 in contentTertiary" | ref star-rating: 3px border `contentTertiary`. Doc states 3, drawing gives about 4 | medium |
| Segmented control label wrapping | label and second line get a second line above 130% text (`roomyLines`) code SegmentedControl.kt:161, :173; doc segmented-control.md:88-89, :161 | ref segmented-control:157 "Labels inside segments are not configured to wrap to the following line inside their container"; :153 fixed width labels truncate | high |
| MultiSelect stays open after a choice | doc select.md:50, :96; the doc says behavior is "from Base Web 18.2.0" and "adds no design rules" | Base Web 18.2.0 `select/default-props.js:29` `closeOnSelect: true` (closes after a choice, also for multi). Site page locked. Misattributed | high |
| Country list size | 320 wide, up to 280 high code PhoneNumberField.kt:147, :151; doc phone-and-card-fields.md:78; doc says the rest "follows Base Web" | Base Web `phone-input` `DEFAULT_MAX_DROPDOWN_WIDTH = '400px'`, `DEFAULT_MAX_DROPDOWN_HEIGHT = '400px'`. Not in DesignTest. Misattributed | high |
| Card number grouping | groups of 4 for every number, Amex (34/37) 4-6-5 code PaymentCardField.kt:54-55; doc phone-and-card-fields.md:97 | Base Web payment-card uses `credit-card-type` gaps: Visa etc. [4,8,12] (a 19-digit number shows 4-4-4-7, library 4-4-4-4-3), Diners Club [4,10] (4-6-4, library 4-4-4-2), unknown brand no gaps. Misattributed in the details | high |
| File list item: text to buttons | `Arrangement.spacedBy(16.dp)` between text and the 36 buttons code FileUpload.kt:154; doc file-upload.md:184 "Artwork to text, text to buttons: 16" | ref file-upload metric pictures d9b98f7701a2 / 9aa4bc3c136b: 8 from the text to the 48 touch box (14 to the visible button); error picture 41cff0a83edb: 4 (10 visible) | medium (small, picture only) |

### 1b. Already disclosed in the doc (listed for completeness)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Preselected checkbox pressed | 20% white on a pressed preselected mark code Checkbox.kt:133; disclosed doc checkbox.md:167-168 | ref check: `contentPrimary` + 8% black | high |
| Radio TalkBack wording | "Selected"/"Not selected"; disclosed doc radio.md:145-146 | ref radio: "Checked"/"Not checked" | high |
| Radio label style | `labelLarge`, gap 16 from the state pictures; disclosed doc radio.md:116 | ref radio metrics picture f9f92c73dfd7: paragraph text, gap 20 (site disagrees with itself) | high |
| Segmented control active outline | `borderSelected` code SegmentedControl.kt:123; disclosed doc segmented-control.md:129 | ref segmented-control text: "Outlined in 2 border `borderOpaque`"; pictures show black | high |
| Segment role | `Role.RadioButton` code SegmentedControl.kt:138; disclosed doc segmented-control.md:158 | ref segmented-control: "Button" | high |
| Field error and loading wording | Android reads the error through `error` semantics; "Loading" for "Is loading"; no "Please update"; disclosed doc text-field.md:277-278, pin-code.md:141 | ref text-field / pin-code screen reader tables | high |

---

## 2. UNSOURCED-UNDISCLOSED

### Text field (TextField.kt, FormControl.kt, text-field.md)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Cursor color | `cursorBrush = SolidColor(c.contentPrimary)` code TextField.kt:169 | no cursor color on ref text-field, states, forms | medium (pictures show a black caret, but no token) |
| Password dots | `PasswordVisualTransformation('●')` with 0.25 em spacing code TextField.kt:137, :332; doc text-field.md:134 "large dots" | nothing on dot glyph or spacing in ref text-field; PasswordField has no values in DesignTest | high |
| Password reveal button | eye icons Visibility / Visibility_off, "Show password"/"Hide password" code TextField.kt:333-336; doc text-field.md:59 | not on ref text-field; PasswordField is a Figma frame name only (coverage.md) | medium |
| Password keyboard | `KeyboardType.Password`, autocorrect off, `imeAction = Done` code TextField.kt:313, :329 | no source | high |
| Search field look and behavior | fully round shape, leading Search icon, default placeholder "Search" that is also its spoken name, search key closes the keyboard code TextField.kt:267, :282-292; doc text-field.md:56, :133, :214 | ref text-field has no search variant; no Figma value recorded | high |
| Chat example | field grows to 4 lines, send button 12 away, no visible label doc text-field.md:77-80 | no chat field on any page | high |
| Label exemption | doc text-field.md:144 "Only a search field and a chat field do without one" | ref forms / text-field: no such exemption | high |
| Clear button | shows only when focused, not empty, enabled, not read-only code TextField.kt:188; on by default for single-line and for TextArea doc text-field.md:93, :99; top end of a TextArea, before the password eye doc text-field.md:249-250 | ref text-field shows a clear icon in pictures only; when it shows and its place in a TextArea are on no page | high |
| No pressed overlay while focused | code TextField.kt:374 | ref states / text-field: no rule | high |
| Error without a hint | spoken "Check this field" (`strings.error`) code FormControl.kt:131 | ref text-field screen reader table reads the hint only | high |
| Error announcement text | announces "Has error: <hint>" code FormControl.kt:130-135 | ref text-field: the hint value is announced; "Has error:" belongs to the read-out of the field, not to the announcement | medium |
| Over-limit typing allowed | text over `maxLength` kept, counter turns `contentNegative` code FormControl.kt:150; doc text-field.md:181, :251 | ref text-field: no over-limit behavior; Figma uses "17 over" (see 1a) | high |
| LTR digits | phone, card and OTP content types forced left-to-right code TextField.kt:135, :485 | no source | high |
| Spinner size in a field | diameter = enhancer size, stroke = size/8 code TextField.kt:382, :396 | ref text-field: "Progress circle (Spinner)" at the trailing position, no size; color confirmed by PIN picture 605d2a7cec6a | medium |
| One message at a time | doc text-field.md:156 "show one, and the next after that is solved" | ref text-field / forms: no such rule | high |
| Main button above the keyboard | doc text-field.md:259 | ref forms, button-dock, text-field: nothing | high |
| Select/DatePicker tap closes keyboard | code TextField.kt:448; doc text-field.md:260 | no source | high |
| ImeAction guidance | doc text-field.md:257-258 Next / Done | ref forms gives only "number fields ... keyboard with numbers"; IME actions on no page | high |

### Select (Select.kt, select.md; site page locked; doc says "behavior from Base Web 18.2.0" and "adds no design rules")

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Arrow color and direction | arrow `contentTertiary` closed, `contentPrimary` open, points down also when open code Select.kt:197; doc select.md:71, :83, :85 | no source found (locked page; not in DesignTest) | medium |
| Status icon and spinner before the arrow, 16 apart | `verdictFirst = true` code TextField.kt:459; doc select.md:87, :89 | no source | medium |
| List height | up to 336 code Menu.kt:238; doc select.md:72 | DesignTest has row height 56 and width only | medium |
| No results view | `headingXSmall`, 36 around doc select.md:74 | no source | medium |
| Second line above 130% text | doc select.md:84 | ref text-resizing gives no threshold | high |
| Role per platform | dropdown list on Android, button on iOS code TextField.kt:469; doc select.md:104 | no source (locked page) | medium |
| Tags in MultiSelect | primary tags, small, 4 apart code Select.kt:137-141; doc select.md:77 | text field Tags picture 019f3fb9c89b shows 4 apart but gray tags with white text, kind not named | medium |
| Default texts | placeholder "Select", search "Search", "No results", "Loading" code Select.kt:44, :50-51, :180 | no source | medium |

### Phone and card fields (PhoneNumberField.kt, PaymentCardField.kt, phone-and-card-fields.md; doc says "adds no design rules of its own")

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Country list popup | 8 below, `BaseRadius.large`, `ShallowBelow` elevation code PhoneNumberField.kt:141-143 | not in DesignTest; Base Web not checked for these | medium |
| Arrow color open/closed | as Select | no source | medium |
| Status coloring | error/success color both boxes, incomplete/complete only the number code PhoneNumberField.kt:109; doc phone-and-card-fields.md:92 | no source | high |
| Paste strips dial code | doc phone-and-card-fields.md:86-87 | no source | medium |
| Flag rule | doc phone-and-card-fields.md:56 "SHOULD show flags ... when you serve such countries" | a design rule the doc says it does not add; no source | high |

### PIN code (PinCode.kt, pin-code.md; no metrics on the site page)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Gap between label, slots and hint | 10 code PinCode.kt:108; doc pin-code.md:97 (text field uses 8) | no value; pictures unlabeled | medium |
| Typed character / placeholder type | `labelX` for digits, `paragraphX` for placeholder code PinCode.kt:202; doc pin-code.md:95 | no type spec on ref pin-code | medium |
| Masked dot | diameter icon/2 (8/10/12); empty masked slot is a 1 dp ring code PinCode.kt:198-200; doc pin-code.md:93-94 | no source | high |
| Cursor | 2x24, 12 from the start, `contentPrimary`, 500 ms linear fade, 500 ms delay, reverse repeat; replaces the placeholder code PinCode.kt:197, :207-216; doc pin-code.md:96 | no source; Figma blink 300 ms (coverage.md only) | high |
| Active outline | only on the next empty slot, none once full code PinCode.kt:150 | no source | medium |
| Status icon size | `icon * 0.5 + 6` = 14/16/18 code PinCode.kt:107; doc pin-code.md:114-115 | placement confirmed by pictures, size formula not | medium |
| Keyboard | `NumberPassword`, `Done` code PinCode.kt:88, :133 | no source | high |
| Digits of other scripts mapped to 0-9 | code PinCode.kt:114 | no source | high |
| `SmsOtpCode` content type | code PinCode.kt:97 | no source | high |
| Masking rules | doc pin-code.md:77 "MUST mask", "SHOULD NOT mask dictated codes" | ref pin-code: masking "generally recommended", unmasked "may be used" | high |
| Way out | doc pin-code.md:79 "SHOULD offer a way out below the field" | no source | high |
| Height stays when slots shrink | doc pin-code.md:128 | no source | medium |

### Checkbox (Checkbox.kt, checkbox.md)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Box geometry | 20 square in a 24 area, outline 3, square corners code Checkbox.kt:130-137; doc checkbox.md:147-148 | pictures give only "Icon 24x24" | medium |
| Preselected mark | same full Check icon at 20 code Checkbox.kt:142-143 | ref base-2-0-control-checkbox names `checkmark_small` for preselected | medium |
| Preselected reading | "set preselected to false with the first change" doc checkbox.md:114-115; code Checkbox.kt:53 | interpretation, no source | medium |
| Focus ring shape | `BaseRadius.small` around the whole row code Checkbox.kt:126 | ref check / states give the outline color only | medium |

### Radio (Radio.kt, radio.md)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Ring geometry | 22 circle, ring 3, hole 6 code Radio.kt:55-58, :78-82; doc radio.md:114 | picture f9f92c73dfd7 gives only "Icon 24x24" | medium |
| Hole animation | 200 ms `easeOutCurve`, snap with reduced motion code Radio.kt:55-58; doc radio.md:138 "The change takes 200 ms" | ref radio has no motion; motion page: size change 500 ms ease-in-out; Figma 300 ms ease out (coverage.md) | high |
| Spacing | doc radio.md:117 "48 from center to center" | derived from the 48 touch target, not stated | medium |
| Example | doc radio.md:91 "such as from short to long" | no source | low |

### Switch (Switch.kt, switch.md)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| iOS off-knob shadow | `knobShadow()` 0/3/8 15%, 0/1/1 16%, 0/3/1 10% code Switch.kt:107, Slider.kt:337-340; doc switch.md:80 | ref switch: "Native iOS style", no values | medium |
| Style rule | doc switch.md:49 "SHOULD NOT pass style" | no source | medium |
| Label | `labelLarge`, 16 gap | switch metrics picture shows no label | medium |
| RTL | "on is on the left" | no source | medium |

### Slider (Slider.kt, slider.md)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Knob shadow values | three layers (see Switch) doc slider.md:136 | pictures show a shadow, no values | medium |
| Value bubble metrics | 48 pill, padding 16, `labelMedium`, stem 4x22 code Slider.kt:279-299; doc slider.md:125-126 | picture 58fe2679df4b shows the shape only | medium |
| Keyboard step | 1% for a continuous slider code Slider.kt:229; doc slider.md:153-154 | ref slider: screen reader steps of 10% only | high |
| Range tap | moves the closest knob; knobs cannot pass code Slider.kt:302-307; doc slider.md:151 | no source | high |
| Haptics | doc slider.md:155 lists "haptic feedback at stops" under "Not in the library", implying Base has it | no page mentions slider haptics (grep "haptic": sliding-button, feedback-status only); Haptics page locked | medium |
| Rule strength | "MUST show the effect at once" | ref slider: "Consider" | high |
| Open last stop | "$7+" doc slider.md:112 | no source | medium |
| Disabled track | no active part | disabled pictures not checked closely | medium |

### Stepper (Stepper.kt, stepper.md)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Focus ring | a pill around the whole stepper code Stepper.kt:118 | no source | medium |
| Value width | min width 24 code Stepper.kt:84 | no source | medium |
| Up/Down keys | change the value code Stepper.kt:119-122 | no source | high |
| RTL | minus on the right doc stepper.md:95 | ref stepper: "The left button decreases" (no RTL rule) | medium |
| Rules | "MUST have a visible label next to it" doc stepper.md:57; "SHOULD tell the limit in text" doc stepper.md:58; "MUST start at the value most people choose" | ref stepper: "best" default, no label or limit rule | high |

### Star rating (StarRating.kt, star-rating.md)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Spoken text of descriptive ratings | "4 stars of 5", "Rated 4.6, 208 ratings" code StarRating.kt:93, :136; doc star-rating.md:146 | no screen reader text for that variant | high |
| No way back to 0 | doc star-rating.md:134; code StarRating.kt:71 | no source | high |
| Up/Down keys | code StarRating.kt:76-81 | no source | high |
| Focus ring | `BaseRadius.small` around the whole row code StarRating.kt:75 | no source | medium |
| Star sizes 16/24 | small and medium | 48 matches the 272x48 picture; 16/24 not found | medium |

### Segmented control (SegmentedControl.kt, segmented-control.md; not in the Figma file)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Tile motion | 200 ms `easeOutQuinticCurve`, jump with reduced motion code SegmentedControl.kt:101-104; doc segmented-control.md:151 | ref segmented-control: "slides", no timing; motion page: reposition 500 ms ease-in-out | high |
| Top and icon-only sizes | icon 20 above or alone, `labelXSmall` under it, padding 4 instead of 8 code SegmentedControl.kt:140, :151, :160; doc segmented-control.md:116 | picture 845f02222742 shows only a 16 leading icon | high |
| Track with second line | 60 high doc segmented-control.md:109 | picture gives only "Minimum height 48 (with paragraphs off)" | medium |
| Text styles | `labelSmall`, `paragraphXSmall` code SegmentedControl.kt:160, :172 | type picture b64e3460e9b4 not viewed | medium |
| Text size cap | 130% (`LimitedTextSize`) code SegmentedControl.kt:143 | ref text-resizing: no cap; asks for 200% without loss | high |
| Rule | "MUST use the second line on all segments or on none" doc segmented-control.md:90 | no source | high |
| Disabled active tile | "without outline" doc segmented-control.md:137 | ref text: `backgroundPrimary`, content disabled; outline not mentioned | medium |

### File upload (FileUpload.kt, file-upload.md)

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| List box | "outline 2 in `borderOpaque`, corners 12" doc file-upload.md:161 | anatomy picture 858122977124 shows a light outline, no values | medium |
| Grid and carousel spacing | "8 apart" doc file-upload.md:162-163 | ref file-upload gives 2-3 per row and the 16 peek, no gap | medium |
| Media corners | 12 code FileUpload.kt:246; doc file-upload.md:193 | pictures unlabeled | medium |
| Media error icon | 18, 8 from the corner code FileUpload.kt:282 | ref: "status indicator on the top right", no size | medium |
| Unknown progress | spinner when `progress == null` code FileUpload.kt:203, :269 | ref: "progress circle component" | medium |
| Rule strength | "MUST show progress from the start of the upload to its end" doc file-upload.md:149 | ref file-upload:108 "should provide feedback ... such as a progress bar or status message" | high |
| Retry and remove | "SHOULD let people retry a failed file and remove every file" doc file-upload.md:151 | pictures show the buttons; no rule | medium |

---

## 3. UNSOURCED-DISCLOSED

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| Stepper default range | 0..99 doc stepper.md:53 | no source | high |
| Switch reduced motion | knob moves without the slide doc switch.md:91 | no source | high |
| PIN TalkBack | "site has no spec yet. In the library ..." doc pin-code.md:144 | no TalkBack spec | high |
| File upload screen reader behavior | doc file-upload.md:222-231: announces "Upload successful"/"Couldn't upload", reads name and description together, "Remove <name>", "Cancel the upload of <name>", media `name` MUST say what it shows, `retryLabel` SHOULD name the file | ref file-upload has no screen reader spec | high |
| File list item without artwork | at least 72 "in the library" doc file-upload.md:178; code FileUpload.kt:152 | ref gives 96 with artwork only | high |
| Select and phone/card behavior credited to Base Web | doc select.md, phone-and-card-fields.md:8 | true where it matches Base Web; see 1a for the parts that do not | high |

---

## 4. EXTRA

| item | what the library does | what the sources say | confidence |
|---|---|---|---|
| `enforceLimit` | refuses text past `maxLength`, cuts a long paste code TextField.kt:115; doc text-field.md:252 | no such option on any page | high |
| PasswordField reveal button | see section 2 | not on ref text-field | medium |
| StarRating `enabled` | a disabled state, disclosed "Not on the page" doc star-rating.md:127 | no disabled rating on ref star-rating | high |
| `SegmentIconPosition.Top` | icon above a smaller label code SegmentedControl.kt:74-82; doc segmented-control.md:79 | ref: "a leading icon, a label, and a paragraph below"; icon-only is on the page | high |
| Per-segment `enabled` | code SegmentedControl.kt:68 | ref shows the whole control disabled only | medium |
| Stepper accessibility actions | "Increase"/"Decrease" custom actions code Stepper.kt:136-145; doc stepper.md:118 | no source | high |
| Select `readOnly`, `loading` | read-only and loading select | read-only border is in DesignTest; loading is not | medium |
| Switch `style` override | forces iOS or Android look | partly covered by the mobile-web note on ref switch | low |

---

## Other observations

- PIN code doc and code disagree: doc pin-code.md:143 says "The library does this on Android. VoiceOver reads it with the field", but the announcement in FieldFrame runs only on iOS (`Announcement` returns early on Android) code FormControl.kt:135.
- FileUploadItem: the status message has both `Announcement` (iOS) and `liveRegion` (Android) code FileUpload.kt:182, :192. In a compact item the message Text is not shown, so Android has no live region and the status is not announced there (code FileUpload.kt:206 only sets `says(message)` on the icon). FileUploadMedia announces nothing when an upload fails. doc file-upload.md:223 says both messages "are announced when they appear".
- Text fields may announce twice where a live region and `Announcement` both fire; not verified on a device.
- "Couldn't upload": the File upload pictures say "Upload failed", but design-language-content-messages-000786 says to use "couldn't" rather than "failed". This counts as a guide-backed choice (source type 3), but file-upload.md does not give the reason.
- No in-scope doc restates the BaseIndication press-layer timing (searched for "ms", "spread", "ripple", "grows", "overlay").
- coverage.md says the library keeps "200 ms for controls" from the motion pages. The site's motion pages give linear 200 ms for color and opacity only; position, size and scale changes are 500 ms. This is why the radio hole, checkbox fill and segmented tile timings above have no source.
