package io.baseui.catalog

import io.baseui.components.ButtonKind
import io.baseui.components.Button
import io.baseui.components.FieldStatus
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.*
import io.baseui.icons.BaseIcons
import io.baseui.icons.outlined.Add
import io.baseui.icons.outlined.Directions_car
import io.baseui.icons.outlined.Remove
import io.baseui.icons.outlined.Search
import io.baseui.components.*
import io.baseui.foundation.*
import io.baseui.theme.*
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner

private const val GROUP = "Inputs"
private val today = LocalDate(2026, 12, 11)
private val rides = listOf("UberX", "Comfort", "Black", "Green", "Pet", "XL")

/** Heading of the examples on a page that show something the Figma file has no variant for. */
private const val NOT_IN_FIGMA = "Not in the Figma file"

internal val inputDemos = listOf(
    Demo("Checkbox", GROUP) {
        var checked by remember { mutableStateOf(true) }
        VariantGroup("All / Check") {
            listOf(true, false).forEach { enabled ->
                Example(if (enabled) "State: Enabled" else "State: Disabled") {
                    Checkbox(true, {}, label = "Preselected", enabled = enabled, preselected = true)
                    Checkbox(true, {}, label = "Selected", enabled = enabled)
                    TriStateCheckbox(ToggleableState.Indeterminate, {}, label = "Indeterminate", enabled = enabled)
                    Checkbox(false, {}, label = "Unselected", enabled = enabled)
                }
            }
        }
        VariantGroup(NOT_IN_FIGMA) {
            Example("In use") {
                Checkbox(checked, { checked = it }, label = "Contactless delivery")
                Checkbox(!checked, { checked = !it }, label = "Include utensils")
            }
            Example("Error") { Checkbox(false, {}, label = "Accept the terms", error = true) }
            ListItem("In a list", trailing = { Checkbox(checked, null) }, onClick = { checked = !checked })
        }
    },
    Demo("Radio", GROUP) {
        var selected by remember { mutableStateOf(0) }
        VariantGroup("All / Radio") {
            listOf(true, false).forEach { enabled ->
                Example(if (enabled) "State: Enabled" else "State: Disabled") {
                    Radio(true, {}, label = "Selected", enabled = enabled)
                    Radio(false, {}, label = "Unselected", enabled = enabled)
                }
            }
        }
        VariantGroup(NOT_IN_FIGMA) {
            Example("In use") { RadioGroup(listOf("Standard", "Priority", "Scheduled"), selected, { selected = it }) }
        }
    },
    Demo("Switch", GROUP) {
        var on by remember { mutableStateOf(true) }
        listOf("iOS / Switch" to SwitchStyle.Ios, "Android & web / Switch" to SwitchStyle.Android).forEach { (title, style) ->
            VariantGroup(title) {
                listOf(true, false).forEach { enabled ->
                    Example(if (enabled) "State: Enabled" else "State: Disabled") {
                        Switch(true, {}, label = "On", enabled = enabled, style = style)
                        Switch(false, {}, label = "Off", enabled = enabled, style = style)
                    }
                }
            }
        }
        VariantGroup(NOT_IN_FIGMA) {
            Example("In use, in the style of this phone") {
                Switch(on, { on = it }, label = "Notifications")
                Switch(!on, { on = !it }, label = "Share my trip")
            }
            ListItem("In a list", trailing = { Switch(on, null) }, onClick = { on = !on })
        }
    },
    Demo("Slider", GROUP) {
        var value by remember { mutableStateOf(0.4f) }
        var stepped by remember { mutableStateOf(2f) }
        var range by remember { mutableStateOf(20f..70f) }
        VariantGroup("Slider") {
            Example("Layout: Simple", false) {
                Variant("Enabled") { Slider(value, { value = it }, "Volume", label = { "${(it * 100).toInt()}" }) }
                Variant("Disabled") { Slider(0.5f, {}, "Volume", enabled = false) }
            }
            Example("Layout: Range", false) {
                Variant("Enabled") {
                    RangeSlider(range, { range = it }, "Lowest price", "Highest price", valueRange = 0f..100f, label = { "$${it.toInt()}" })
                }
                Variant("Disabled") { RangeSlider(20f..70f, {}, "Lowest price", "Highest price", valueRange = 0f..100f, enabled = false) }
            }
        }
        // Base's segmented slider is a slider with stops: `steps` counts the segments (slider.md, "Discrete (segments)").
        VariantGroup("Segmented slider") {
            listOf(true, false).forEach { enabled ->
                Example(if (enabled) "State: Enabled" else "State: Disabled", false) {
                    (0..10).forEach { active ->
                        var segments by remember { mutableStateOf(active.toFloat()) }
                        val name = when (active) {
                            0 -> "No segment active"
                            1 -> "1 segment active"
                            else -> "$active segments active"
                        }
                        Variant(name) { Slider(segments, { segments = it }, "Segments", valueRange = 0f..10f, steps = 10, enabled = enabled) }
                    }
                }
            }
        }
        // Figma "Control" 13604:111951. Active is the knob in use, held still with a press on its interaction source.
        VariantGroup("Control") {
            Example("Knob", false) {
                Variant("Enabled") { Slider(0.5f, {}, "Volume") }
                Variant("Active") { Slider(0.5f, {}, "Volume", interactionSource = rememberHeld(Held.Pressed)) }
                // The bubble takes no room in the layout: the space above keeps it off the name of the variant before.
                Variant("Active + value") {
                    Slider(
                        0.5f, {}, "Volume", Modifier.padding(top = 56.dp), label = { "${(it * 100).toInt()}" },
                        interactionSource = rememberHeld(Held.Pressed),
                    )
                }
                Variant("Disabled") { Slider(0.5f, {}, "Volume", enabled = false) }
            }
        }
        VariantGroup(NOT_IN_FIGMA) {
            Example("Steps with a value", false) {
                Slider(stepped, { stepped = it }, "Tip", valueRange = 0f..5f, steps = 5, label = { "$${it.toInt()}" })
            }
            Example("With icons", false) {
                Slider(
                    value, { value = it }, "Size",
                    leading = { Icon(BaseIcons.Outlined.Remove, null) }, trailing = { Icon(BaseIcons.Outlined.Add, null) },
                )
            }
        }
    },
    Demo("Segmented control", GROUP) {
        var a by remember { mutableStateOf(0) }
        var b by remember { mutableStateOf(1) }
        Example { SegmentedControl(listOf("Delivery", "Pickup"), a, { a = it }) }
        Example("With details") {
            SegmentedControl(
                listOf(Segment("Priority", "10–20 min"), Segment("Standard", "15–30 min"), Segment("Later", "Schedule")),
                b, { b = it },
            )
        }
        Example("With icons and badges") {
            SegmentedControl(
                listOf(Segment("Search", icon = BaseIcons.Outlined.Search), Segment("Updates", dot = true), Segment("Inbox", badge = { NotificationBadge(3, size = BadgeSize.Small) })),
                a, { a = it },
            )
        }
        Example("Above pages") {
            val pager = rememberPagerState { 3 }
            val scope = rememberCoroutineScope()
            SegmentedControl(
                listOf("Day", "Week", "Month"), pager.targetPage,
                // Telegram's time and curve for pages after a tap, as the tile's own.
                { scope.launch { pager.animateScrollToPage(it, animationSpec = tween(540, easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f))) } },
                pagePosition = { pager.currentPage + pager.currentPageOffsetFraction },
            )
            HorizontalPager(pager, Modifier.fillMaxWidth().height(120.dp)) { n ->
                Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Page ${n + 1}", style = BaseTheme.typography.headingSmall) }
            }
        }
    },
    Demo("Stepper and rating", GROUP) {
        var count by remember { mutableStateOf(1) }
        var stars by remember { mutableStateOf(4) }
        VariantGroup("All / Stepper") {
            Example("State: Enabled") { Stepper(count, { count = it }, "Quantity", range = 1..10) }
        }
        listOf(StarRatingSize.Small, StarRatingSize.Medium, StarRatingSize.Large).forEach { size ->
            VariantGroup("Star rating / Size: ${size.name}") {
                Example("Layout") {
                    Flow {
                        (5 downTo if (size == StarRatingSize.Large) 0 else 1).forEach {
                            Variant(if (it == 1) "1 Star" else "$it Stars") { StarRating(it, size = size) }
                        }
                    }
                }
                if (size == StarRatingSize.Small) {
                    Example("Layout: Label leading") { DescriptiveRating("4.92") }
                    Example("Layout: Label leading + trailing") { DescriptiveRating("4.9", count = "120 ratings") }
                }
            }
        }
        FieldSize.entries.forEach { size ->
            VariantGroup("Stepper field / Size: ${size.name}") { Example("State") { StepperFieldStates(size) } }
        }
        VariantGroup(NOT_IN_FIGMA) {
            Example("Stepper, disabled") { Stepper(2, {}, "Disabled", enabled = false) }
            Example("Rating, tap a star") { StarRating(stars, onValueChange = { stars = it }, size = StarRatingSize.Large) }
        }
    },
    Demo("Tile", GROUP) {
        var picked by remember { mutableStateOf(1) }
        VariantGroup("Behavior: Action") {
            Example("Leading content") {
                TileGrid(TileLead.entries) { GridTile(it.figma, it, TileTrail.None, line = "Book ahead") }
            }
            Example("Trailing content") {
                TileGrid(TileTrail.entries.filter { it.action }) { GridTile(it.figma, TileLead.Medium, it, line = "Book ahead") }
            }
            Example("State: Disabled") {
                TileRow {
                    GridTile("Disabled", TileLead.Medium, TileTrail.Chevron, enabled = false, line = "Book ahead")
                    GridTile("Disabled", TileLead.Label, TileTrail.ChevronLabel, enabled = false, line = "Book ahead")
                }
            }
            Example("State: Loading") {
                TileRow {
                    GridTile("Loading", TileLead.Medium, TileTrail.Chevron, loading = true, line = "Book ahead")
                    GridTile("Loading", TileLead.Label, TileTrail.ChevronLabel, loading = true, line = "Book ahead")
                }
            }
            Example("State: Focus") {
                KeyboardInUse {
                    TileRow {
                        GridTile("Focus", TileLead.Medium, TileTrail.Chevron, held = Held.Focused, line = "Book ahead")
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        VariantGroup("Behavior: Selection") {
            listOf(false, true).forEach { on ->
                Example(if (on) "Selected: On" else "Selected: Off") {
                    TileGrid(TileTrail.entries.filter { it.selection }) { GridTile(it.figma, TileLead.Medium, it, selected = on) }
                }
            }
            Example("Leading content") {
                Column(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
                    TileGrid(TileLead.entries) { lead ->
                        GridTile(lead.figma, lead, TileTrail.Radio, selected = lead.ordinal == picked, onClick = { picked = lead.ordinal })
                    }
                }
            }
            Example("State: Disabled") {
                TileGrid(listOf(TileTrail.Check to false, TileTrail.Check to true, TileTrail.SwitchIos to true)) { (trail, on) ->
                    GridTile("Disabled", TileLead.Medium, trail, selected = on, enabled = false)
                }
            }
            // Selected: Off, then On. A loading tile shows no choice yet: both look the same (Figma 21154:306578).
            Example("State: Loading") {
                TileGrid(listOf(false, true)) { on -> GridTile("Loading", TileLead.Medium, TileTrail.Radio, selected = on, loading = true) }
            }
            Example("State: Focus") {
                KeyboardInUse {
                    TileGrid(listOf(false, true)) { on -> GridTile("Focus", TileLead.Medium, TileTrail.Radio, selected = on, held = Held.Focused) }
                }
            }
        }
        VariantGroup(NOT_IN_FIGMA) {
            Example("State: Pressed") {
                TileRow {
                    GridTile("Pressed", TileLead.Medium, TileTrail.Chevron, held = Held.Pressed, line = "Book ahead")
                    GridTile("Pressed", TileLead.Medium, TileTrail.Radio, selected = false, held = Held.Pressed)
                }
            }
        }
    },
    Demo("Text field", GROUP) {
        var name by remember { mutableStateOf("") }
        // First on the page: the UI tests of iOS and Android type into "Full name" without scrolling.
        Example("In use") { TextField(name, { name = it }, label = "Full name", placeholder = "Name on your ID", hint = "We never share it") }
        Example("Shakes on an error") {
            // As Telegram's login fields: a tap and a short shake when the field turns to an error.
            var code by remember { mutableStateOf("") }
            var wrong by remember { mutableStateOf(false) }
            TextField(
                code, { code = it; wrong = false }, label = "Promo code", hint = if (wrong) "Try SAVE10" else "Any code but SAVE10 is wrong",
                status = if (wrong) FieldStatus.Error else FieldStatus.None,
            )
            Button("Apply", { wrong = code != "SAVE10" }, kind = ButtonKind.Secondary)
        }
        FieldSize.entries.forEach { size ->
            VariantGroup("Text field / Size: ${size.name}") { Example("State") { TextFieldStates(size) } }
        }
        FieldSize.entries.forEach { size ->
            VariantGroup("Search field / Size: ${size.name}") { Example("State") { SearchFieldStates(size) } }
        }
        FieldSize.entries.forEach { size ->
            VariantGroup("Password field / Size: ${size.name}") {
                Example("Behavior: Default") { PasswordFieldStates(size, masked = false) }
                Example("Behavior: Masked") { PasswordFieldStates(size, masked = true) }
            }
        }
        FieldSize.entries.forEach { size ->
            VariantGroup("Text area / Size: ${size.name}") { Example("Platform: Mobile") { TextAreaStates(size) } }
        }
        VariantGroup(NOT_IN_FIGMA) {
            Example("Enhancers") { TextField("25", {}, label = "Amount", leading = { Text("$") }, trailing = { Text("USD") }) }
            Example("Limits") {
                var bio by remember { mutableStateOf("A text that is over its limit") }
                TextField(bio, { bio = it }, label = "Nickname", maxLength = 20)
            }
        }
    },
    Demo("PIN code", GROUP) {
        var pin by remember { mutableStateOf("42") }
        // First on the page: the UI tests type into it without scrolling.
        Example("In use") { PinCode(pin, { pin = it }, label = "Enter the 4-digit code", hint = "Sent to your phone") }
        FieldSize.entries.forEach { size ->
            VariantGroup("PIN code / Size: ${size.name}") { Example("State") { PinCodeStates(size) } }
        }
        VariantGroup(NOT_IN_FIGMA) {
            Example { PinCode("123", {}, length = 6, masked = true, label = "Masked") }
            Example { PinCode("", {}, length = 8, label = "Eight digits") }
        }
    },
    Demo("Select", GROUP) {
        var one by remember { mutableStateOf<String?>("Comfort") }
        var many by remember { mutableStateOf(setOf("UberX", "Green")) }
        FieldSize.entries.forEach { size ->
            VariantGroup("Select / Size: ${size.name}") { Example("State") { SelectStates(size) } }
        }
        VariantGroup(NOT_IN_FIGMA) {
            Example {
                Select(rides, one, { one = it }, label = "Ride")
                Select(rides, null, { one = it }, label = "With search", searchable = true)
                MultiSelect(rides, many, { many = it }, label = "Several")
                MultiSelect(rides, many, { many = it }, label = "Several, with search", searchable = true)
            }
        }
    },
    Demo("Phone and card fields", GROUP) {
        var number by remember { mutableStateOf("7011234567") }
        var country by remember { mutableStateOf(Countries.find("KZ")!!) }
        var card by remember { mutableStateOf("4242424242424242") }
        VariantGroup("Country field") {
            Example("Size") {
                FieldSize.entries.forEach { size ->
                    var phone by remember { mutableStateOf("") }
                    var place by remember { mutableStateOf(Countries.find("KZ")!!) }
                    PhoneNumberField(phone, { phone = it }, place, { place = it }, label = size.name, placeholder = "701 234 5678", hint = "Your courier calls this number", size = size)
                }
            }
        }
        VariantGroup("Field group") {
            Example("Size") {
                FieldSize.entries.forEach { size ->
                    var title by remember { mutableStateOf<String?>("Mr.") }
                    var name by remember { mutableStateOf("") }
                    FieldGroup(label = size.name, hint = "As on your ID", size = size) {
                        Select(listOf("Mr.", "Ms.", "Mx."), title, { title = it }, Modifier.weight(1f), placeholder = "Title", size = size)
                        TextField(name, { name = it }, Modifier.weight(2f), placeholder = "Full name", size = size, contentDescription = "Full name")
                    }
                }
            }
        }
        VariantGroup(NOT_IN_FIGMA) {
            Example {
                PhoneNumberField(number, { number = it }, country, { country = it }, label = "With flags", countryLeading = { Flag(it) })
                PaymentCardField(card, { card = it }, label = "Card number")
            }
        }
    },
    Demo("Calendar", GROUP) {
        var day by remember { mutableStateOf<LocalDate?>(today) }
        var start by remember { mutableStateOf<LocalDate?>(LocalDate(2026, 12, 15)) }
        var end by remember { mutableStateOf<LocalDate?>(LocalDate(2026, 12, 19)) }
        var from by remember { mutableStateOf<LocalDate?>(LocalDate(2026, 12, 29)) }
        var to by remember { mutableStateOf<LocalDate?>(LocalDate(2027, 1, 2)) }
        var priced by remember { mutableStateOf<LocalDate?>(null) }
        // First on the page, over the month it shares its day with: a UI test taps a day and reads the field.
        Example("Field") { DatePicker(day, { day = it }, today, label = "Date") }
        VariantGroup("Date picker / Mobile / Size: Medium") {
            Example("Layout: Month. Dates: Active, Enabled, Disabled, Empty", inset = false) {
                Calendar(day, { day = it }, today, minDate = today)
            }
        }
        VariantGroup("Calendar date") {
            Example("State: Range start, Range enabled, Range end", inset = false) {
                RangeCalendar(start, end, { a, b -> start = a; end = b }, today)
            }
            Example("State: Range empty, after the 31st", inset = false) {
                RangeCalendar(from, to, { a, b -> from = a; to = b }, today)
            }
            Example("Layout: Date + Label", inset = false) {
                Calendar(priced, { priced = it }, today, minDate = today, dayLabel = { if (it < today) null else if (it.day % 3 == 0) "$9" else "$5" })
            }
        }
        // 320 wide, as the frame of the Figma file.
        VariantGroup("Date picker / Mobile / Size: Small") {
            Example("Layout: Month. Dates: Active, Enabled, Disabled, Empty", inset = false) {
                Calendar(day, { day = it }, today, Modifier.widthIn(max = 320.dp), minDate = today, size = CalendarSize.Small)
            }
            Example("Layout: Date + Label", inset = false) {
                Calendar(
                    priced, { priced = it }, today, Modifier.widthIn(max = 320.dp), minDate = today,
                    dayLabel = { if (it < today) null else if (it.day % 3 == 0) "$9" else "$5" }, size = CalendarSize.Small,
                )
            }
        }
        // Figma "Date Elements" 21969:376953. In January 2027: the UI tests tap days of December 2026 by their names.
        VariantGroup("Month Year selector") {
            Example("Menu: False", inset = false) {
                Calendar(null, {}, LocalDate(2027, 1, 1), monthYearSelector = true)
            }
            Example("Menu: True", inset = false) {
                // Open only for the picture, far down the page: back must still leave the page, not close this menu.
                WithoutBack { Calendar(null, {}, LocalDate(2027, 1, 1), monthYearSelector = true, openMenu = CalendarMenu.Month) }
            }
        }
    },
    Demo("Week calendar", GROUP) {
        var day by remember { mutableStateOf<LocalDate?>(today) }
        var delivery by remember { mutableStateOf<LocalDate?>(null) }
        var start by remember { mutableStateOf<LocalDate?>(LocalDate(2026, 12, 28)) }
        var end by remember { mutableStateOf<LocalDate?>(LocalDate(2027, 1, 2)) }
        var small by remember { mutableStateOf<LocalDate?>(LocalDate(2027, 1, 13)) }
        VariantGroup("Date picker / Mobile / Size: Medium") {
            Example("Layout: Week", inset = false) { Calendar(day, { day = it }, today, minDate = today, view = CalendarView.Week) }
            Example("Layout: Week. Date + Label", inset = false) {
                Calendar(
                    delivery, { delivery = it }, LocalDate(2026, 12, 14), minDate = LocalDate(2026, 12, 14), maxDate = LocalDate(2027, 1, 10),
                    dayLabel = { if (it.day % 3 == 0) "$9" else "$5" }, view = CalendarView.Week,
                )
            }
            Example("Layout: Week. Range start, Range enabled, Range end", inset = false) {
                RangeCalendar(start, end, { from, to -> start = from; end = to }, LocalDate(2026, 12, 28), view = CalendarView.Week)
            }
        }
        // In January: the UI tests look for the first weeks of December by their names.
        VariantGroup("Date picker / Mobile / Size: Small") {
            Example("Layout: Week", inset = false) {
                Calendar(
                    small, { small = it }, LocalDate(2027, 1, 11), Modifier.widthIn(max = 320.dp), minDate = LocalDate(2027, 1, 11),
                    view = CalendarView.Week, size = CalendarSize.Small,
                )
            }
            Example("Layout: Week. Date + Label", inset = false) {
                Calendar(
                    small, { small = it }, LocalDate(2027, 1, 18), Modifier.widthIn(max = 320.dp), minDate = LocalDate(2027, 1, 11),
                    dayLabel = { if (it.day % 3 == 0) "$9" else "$5" }, view = CalendarView.Week, size = CalendarSize.Small,
                )
            }
        }
        VariantGroup(NOT_IN_FIGMA) {
            Example("Weekdays only, from Monday", inset = false) {
                Calendar(
                    delivery, { delivery = it }, LocalDate(2026, 12, 14), isEnabled = { it.dayOfWeek < DayOfWeek.SATURDAY },
                    firstDayOfWeek = DayOfWeek.MONDAY, view = CalendarView.Week,
                )
            }
        }
    },
    Demo("Time picker", GROUP) {
        listOf(PinwheelSize.Small, PinwheelSize.Medium).forEach { size ->
            var time by remember { mutableStateOf(LocalTime(17, 30)) }
            var moment by remember { mutableStateOf(LocalDateTime(2026, 12, 13, 9, 15)) }
            var minutes by remember { mutableStateOf(90) }
            VariantGroup("Time picker / Mobile / Size: ${size.name}") {
                Example("Pinwheel. Class: Time only") { TimePicker(time, { time = it }, size = size) }
                Example("Pinwheel. Class: Date + Time") { DateTimePicker(moment, { moment = it }, today, size = size) }
                Example("Stepper") { DurationPicker(minutes, { minutes = it }, "Rental time", size = size) }
            }
        }
    },
    Demo("File upload", GROUP) {
        // Base's file drop is the drop zone of the web. On a phone the same states belong to the buttons and the file below them.
        VariantGroup("File drop") {
            Example("State: Enabled", inset = false) { FileUpload({}, label = "Receipts", hint = "JPG or PDF, up to 10 MB", onCapture = {}) }
            Example("State: Processing", inset = false) {
                FileUploadItem("receipt.pdf", {}, status = UploadStatus.Uploading, progress = 0.8f, description = "80% complete")
            }
            Example("State: Incomplete", inset = false) { FileUploadItem("receipt.pdf", {}, status = UploadStatus.Error, onRetry = {}) }
            Example("State: Complete", inset = false) { FileUploadItem("receipt.pdf", {}, status = UploadStatus.Success) }
        }
        VariantGroup(NOT_IN_FIGMA) {
            Example("Added", inset = false) { FileUploadItem("receipt.pdf", {}, description = "1.2 MB") }
            Example("Compact") {
                FileUploadItem("receipt.pdf", {}, description = "1.2 MB", compact = true)
                FileUploadItem("photo.jpg", {}, status = UploadStatus.Uploading, progress = 0.6f, compact = true)
            }
            Example("Media") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(UploadStatus.Success, UploadStatus.Uploading, UploadStatus.Error).forEach {
                        FileUploadMedia(
                            "${it.name}.jpg", {}, Modifier.weight(1f), status = it, progress = if (it == UploadStatus.Uploading) 0.4f else null, onClick = {},
                        ) { Box(Modifier.fillMaxSize().background(BaseTheme.colors.backgroundTertiary)) }
                    }
                }
            }
        }
    },
)


// Fields. Each keeps what people type, so every variant can be tried. The states follow the order of the Figma frames.

/**
 * Text field: Enabled, Active, Active - Typing, Error, Success, Incomplete, Complete, Pressed, Read only, Disabled, Loading.
 * The Figma file has Focus between Enabled and Active: the look of a keyboard focus, which a held focus cannot give. It shows
 * on every field here when a keyboard moves to it.
 */
@Composable
private fun TextFieldStates(size: FieldSize) {
    val where = "Where to?"
    val address = "221B Baker Street"
    val hint = "Street and number"
    GridField("Enabled", size, placeholder = where, hint = hint)
    GridField("Active", size, placeholder = where, hint = hint, held = Held.Focused)
    GridField("Active - Typing", size, "221B Baker", hint = hint, held = Held.Focused)
    GridField("Error", size, "221B", hint = "Add the street name", status = FieldStatus.Error)
    GridField("Success", size, address, hint = "We found this address", status = FieldStatus.Success)
    GridField("Incomplete", size, placeholder = where, hint = hint, status = FieldStatus.Incomplete)
    GridField("Complete", size, address, hint = hint, status = FieldStatus.Complete)
    GridField("Pressed", size, placeholder = where, hint = hint, held = Held.Pressed)
    GridField("Read only", size, address, hint = hint, readOnly = true)
    GridField("Disabled", size, placeholder = where, hint = hint, enabled = false)
    GridField("Loading", size, address, hint = hint, loading = true)
}

/** Text area: the states of a text field, with Error - Char and Success - Char after Success. */
@Composable
private fun TextAreaStates(size: FieldSize) {
    val door = "Leave it at the door"
    val note = "Ring twice, the buzzer at the gate is broken"
    val long = "$note. Then leave the bag on the bench."
    val hint = "Your courier sees this note"
    val limit = 60
    GridField("Enabled", size, placeholder = door, hint = hint, area = true, maxLength = limit)
    GridField("Active", size, placeholder = door, hint = hint, held = Held.Focused, area = true, maxLength = limit)
    GridField("Active - Typing", size, note, hint = hint, held = Held.Focused, area = true, maxLength = limit)
    GridField("Error", size, note, hint = "Say which gate", status = FieldStatus.Error, area = true, maxLength = limit)
    GridField("Success", size, note, hint = "Your courier will see this", status = FieldStatus.Success, area = true, maxLength = limit)
    GridField("Error - Char", size, long, hint = hint, held = Held.Focused, area = true, maxLength = limit)
    GridField("Success - Char", size, note, hint = hint, held = Held.Focused, area = true, maxLength = limit)
    GridField("Incomplete", size, placeholder = door, hint = hint, status = FieldStatus.Incomplete, area = true, maxLength = limit)
    GridField("Complete", size, note, hint = hint, status = FieldStatus.Complete, area = true, maxLength = limit)
    GridField("Pressed", size, placeholder = door, hint = hint, held = Held.Pressed, area = true, maxLength = limit)
    GridField("Read only", size, note, hint = hint, readOnly = true, area = true, maxLength = limit)
    GridField("Disabled", size, placeholder = door, hint = hint, enabled = false, area = true, maxLength = limit)
    GridField("Loading", size, note, hint = hint, loading = true, area = true, maxLength = limit)
}

/**
 * One text field or text area of a grid. [held] keeps it focused or pressed. A held or loading text area is the form that
 * text-field.md gives for [TextArea]: a [TextField] with `singleLine = false`, `minLines = 2` and a clear button. It takes an
 * interaction source and `loading`, which [TextArea] does not.
 */
@Composable
private fun GridField(
    label: String,
    size: FieldSize,
    initial: String = "",
    placeholder: String? = null,
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    loading: Boolean = false,
    held: Held? = null,
    area: Boolean = false,
    maxLength: Int? = null,
) {
    var value by remember { mutableStateOf(initial) }
    if (area && held == null && !loading) {
        TextArea(
            value, { value = it }, label = label, placeholder = placeholder, hint = hint, status = status, size = size, enabled = enabled,
            readOnly = readOnly, maxLength = maxLength,
        )
        return
    }
    TextField(
        value, { value = it }, label = label, placeholder = placeholder, hint = hint, status = status, size = size, enabled = enabled,
        readOnly = readOnly, loading = loading, maxLength = maxLength, singleLine = !area, clearable = true, minLines = if (area) 2 else 1,
        interactionSource = if (held != null) rememberHeld(held) else remember { MutableInteractionSource() },
    )
}

/** Stepper field: the states of a text field, in the same order. */
@Composable
private fun StepperFieldStates(size: FieldSize) {
    val hint = "Up to 20 guests"
    GridStepper("Enabled", size, hint = hint)
    GridStepper("Active", size, hint = hint, held = Held.Focused)
    GridStepper("Active - Typing", size, "2", hint = hint, held = Held.Focused)
    GridStepper("Error", size, "0", hint = "Add at least 1 guest", status = FieldStatus.Error)
    GridStepper("Success", size, "4", hint = "A table for 4 is free", status = FieldStatus.Success)
    GridStepper("Incomplete", size, hint = hint, status = FieldStatus.Incomplete)
    GridStepper("Complete", size, "4", hint = hint, status = FieldStatus.Complete)
    GridStepper("Pressed", size, hint = hint, held = Held.Pressed)
    GridStepper("Read only", size, "4", hint = hint, readOnly = true)
    GridStepper("Disabled", size, hint = hint, enabled = false)
    GridStepper("Loading", size, "4", hint = hint, loading = true)
}

@Composable
private fun GridStepper(
    label: String,
    size: FieldSize,
    initial: String = "",
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    loading: Boolean = false,
    held: Held? = null,
) {
    var guests by remember { mutableStateOf(initial) }
    StepperField(
        guests, { guests = it }, label = label, placeholder = "e.g. 2", hint = hint, status = status, size = size, enabled = enabled,
        readOnly = readOnly, loading = loading, range = 1..20,
        interactionSource = if (held != null) rememberHeld(held) else remember { MutableInteractionSource() },
    )
}

/**
 * Search field: Enabled, Active, Active - Typing, Pressed, Disabled, Loading, Complete. It has no label, so the state is the
 * placeholder or the value. Focus, the look of a keyboard focus, shows only when a keyboard moves to a field: see
 * text-field.md.
 */
@Composable
private fun SearchFieldStates(size: FieldSize) {
    GridSearch("Enabled", size)
    GridSearch("Active", size, held = Held.Focused)
    GridSearch("Active - Typing", size, initial = "Active - Typing", held = Held.Focused)
    GridSearch("Pressed", size, held = Held.Pressed)
    GridSearch("Disabled", size, enabled = false)
    GridSearch("Loading", size, loading = true)
    GridSearch("Complete", size, initial = "Complete")
}

@Composable
private fun GridSearch(state: String, size: FieldSize, initial: String = "", enabled: Boolean = true, loading: Boolean = false, held: Held? = null) {
    var query by remember { mutableStateOf(initial) }
    SearchField(
        query, { query = it }, placeholder = state, size = size, enabled = enabled, loading = loading,
        interactionSource = if (held != null) rememberHeld(held) else remember { MutableInteractionSource() },
    )
}

/**
 * Password field in one behavior: Enabled, Active, Active - Typing, Error, Success, Incomplete, Complete, Pressed, Read only,
 * Disabled, Loading. "Default" shows the password as typed, "Masked" shows dots. The eye of each switches it.
 */
@Composable
private fun PasswordFieldStates(size: FieldSize, masked: Boolean) {
    val strong = "CatsHateMondays12"
    val hint = "At least 10 characters"
    GridPassword("Enabled", size, masked, hint = hint)
    GridPassword("Active", size, masked, hint = hint, held = Held.Focused)
    GridPassword("Active - Typing", size, masked, "CatsHate", hint = hint, held = Held.Focused)
    GridPassword("Error", size, masked, "uber123", hint = "Use at least 10 characters", status = FieldStatus.Error)
    GridPassword("Success", size, masked, strong, hint = "Strong password", status = FieldStatus.Success)
    GridPassword("Incomplete", size, masked, hint = hint, status = FieldStatus.Incomplete)
    GridPassword("Complete", size, masked, strong, hint = hint, status = FieldStatus.Complete)
    GridPassword("Pressed", size, masked, hint = hint, held = Held.Pressed)
    GridPassword("Read only", size, masked, strong, hint = hint, readOnly = true)
    GridPassword("Disabled", size, masked, hint = hint, enabled = false)
    GridPassword("Loading", size, masked, strong, hint = hint, loading = true)
}

@Composable
private fun GridPassword(
    label: String,
    size: FieldSize,
    masked: Boolean,
    initial: String = "",
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    loading: Boolean = false,
    held: Held? = null,
) {
    var password by remember { mutableStateOf(initial) }
    PasswordField(
        password, { password = it }, label = label, placeholder = "Your password", hint = hint, status = status, size = size,
        enabled = enabled, readOnly = readOnly, loading = loading, masked = masked,
        interactionSource = if (held != null) rememberHeld(held) else remember { MutableInteractionSource() },
    )
}

/**
 * Select: Enabled, Focus, Error, Success, Incomplete, Complete, Pressed, Read only, Disabled, Loading. Active is the open
 * list: tap a field to see it.
 */
@Composable
private fun SelectStates(size: FieldSize) {
    val hint = "Prices include fees"
    GridSelect("Enabled", size, hint = hint)
    // A select has no typing, so a focus is the ring of a keyboard. Phones are in touch mode: this one is held in keyboard mode.
    KeyboardInUse { GridSelect("Focus", size, hint = hint, held = Held.Focused) }
    GridSelect("Error", size, hint = "Choose a ride to go on", status = FieldStatus.Error)
    GridSelect("Success", size, "Comfort", hint = "A driver is 3 min away", status = FieldStatus.Success)
    GridSelect("Incomplete", size, hint = hint, status = FieldStatus.Incomplete)
    GridSelect("Complete", size, "Comfort", hint = hint, status = FieldStatus.Complete)
    GridSelect("Pressed", size, hint = hint, held = Held.Pressed)
    GridSelect("Read only", size, "Comfort", hint = hint, readOnly = true)
    GridSelect("Disabled", size, hint = hint, enabled = false)
    GridSelect("Loading", size, hint = hint, loading = true)
}

@Composable
private fun GridSelect(
    label: String,
    size: FieldSize,
    initial: String? = null,
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    loading: Boolean = false,
    held: Held? = null,
) {
    var ride by remember { mutableStateOf(initial) }
    Select(
        rides, ride, { ride = it }, label = label, placeholder = "Choose a ride", hint = hint, status = status, size = size,
        enabled = enabled, loading = loading, readOnly = readOnly,
        interactionSource = if (held != null) rememberHeld(held) else remember { MutableInteractionSource() },
    )
}

/**
 * PIN code: Enabled, Active - Typing, Success, Error, Complete, Read only, Disabled, Pressed. Masked where the Figma file draws
 * dots (Secure: On). Its Secure: Default, on Active - Typing of Medium only, draws the same slots as Secure: Off.
 */
@Composable
private fun PinCodeStates(size: FieldSize) {
    val hint = "Sent by text message"
    GridPin("Enabled", size, hint = hint, masked = true)
    GridPin("Active - Typing", size, hint = hint, held = Held.Focused)
    GridPin("Success", size, "1234", hint = "Code accepted", status = FieldStatus.Success)
    GridPin("Error", size, "1235", hint = "That code is wrong", status = FieldStatus.Error)
    GridPin("Complete", size, "1234", hint = hint, status = FieldStatus.Complete, masked = size == FieldSize.Small)
    GridPin("Read only", size, "1234", hint = hint, readOnly = true)
    GridPin("Disabled", size, "1234", hint = hint, enabled = false)
    GridPin("Pressed", size, "1234", hint = hint, masked = true, held = Held.Pressed)
}

@Composable
private fun GridPin(
    label: String,
    size: FieldSize,
    initial: String = "",
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    masked: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    held: Held? = null,
) {
    var code by remember { mutableStateOf(initial) }
    PinCode(
        code, { code = it }, label = label, hint = hint, status = status, size = size, masked = masked, enabled = enabled, readOnly = readOnly,
        interactionSource = if (held != null) rememberHeld(held) else remember { MutableInteractionSource() },
    )
}

// Tiles.

/** "Leading content" of a tile in the Figma file. */
private enum class TileLead(val figma: String) { None("None"), Medium("Artwork medium"), Large("Artwork large"), Custom("Artwork custom"), Label("Label") }

/** "Trailing content" of a tile in the Figma file, in its order. The switch comes in both platforms. */
private enum class TileTrail(val figma: String, val action: Boolean, val selection: Boolean) {
    None("None", true, true),
    Label("Label", true, true),
    Badge("Badge", true, true),
    Chevron("Chevron", true, false),
    ChevronLabel("Chevron + Label", true, false),
    SwitchIos("Switch / iOS", false, true),
    SwitchAndroid("Switch / Android + web", false, true),
    Check("Check", false, true),
    Radio("Radio", false, true),
}

/** Tiles two to a row, as high as the highest of the row. */
@Composable
private fun <T> TileGrid(items: List<T>, tile: @Composable RowScope.(T) -> Unit) {
    items.chunked(2).forEach { row ->
        TileRow {
            row.forEach { tile(it) }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun TileRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), Arrangement.spacedBy(8.dp), content = content)
}

/** A tile of the grid. Without [selected] it is an action tile. */
@Composable
private fun RowScope.GridTile(
    title: String,
    lead: TileLead,
    trail: TileTrail,
    selected: Boolean? = null,
    enabled: Boolean = true,
    onClick: () -> Unit = {},
    line: String = "4 seats",
    loading: Boolean = false,
    held: Held? = null,
) {
    Tile(
        title, onClick, Modifier.weight(1f).fillMaxHeight(), lines = listOf(line), selected = selected, enabled = enabled, loading = loading,
        interactionSource = if (held != null) rememberHeld(held) else remember { MutableInteractionSource() },
        role = when {
            selected == null -> Role.Button
            trail == TileTrail.Check -> Role.Checkbox
            trail == TileTrail.SwitchIos || trail == TileTrail.SwitchAndroid -> Role.Switch
            else -> Role.RadioButton
        },
        leading = if (lead != TileLead.None) { { TileStart(lead) } } else null,
        trailing = if (trail != TileTrail.None) { { TileEnd(trail, selected == true, enabled) } } else null,
    )
}

/** Lets a held focus show its ring: Base draws it only while a keyboard is in use, and a phone has none. */
/**
 * Gives what is inside a back dispatcher of its own, which no back gesture reaches. For a part held open on a page: an
 * open menu takes the back gesture, and the page would not close.
 */
@Composable
private fun WithoutBack(content: @Composable () -> Unit) {
    val detached = remember {
        object : NavigationEventDispatcherOwner {
            override val navigationEventDispatcher: NavigationEventDispatcher = NavigationEventDispatcher()
        }
    }
    CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides detached, content = content)
}

@Composable
private fun KeyboardInUse(content: @Composable () -> Unit) {
    val keyboard = remember {
        object : InputModeManager {
            override val inputMode: InputMode = InputMode.Keyboard
            override fun requestInputMode(inputMode: InputMode): Boolean = inputMode == InputMode.Keyboard
        }
    }
    CompositionLocalProvider(LocalInputModeManager provides keyboard, content = content)
}

@Composable
private fun TileStart(lead: TileLead) {
    when (lead) {
        TileLead.None -> Unit
        TileLead.Medium -> Icon(BaseIcons.Outlined.Directions_car, null)
        TileLead.Large -> Icon(BaseIcons.Outlined.Directions_car, null, size = 36.dp)
        TileLead.Custom -> Box(Modifier.size(48.dp).dimWhenDisabled().background(BaseTheme.colors.backgroundTertiary, BaseRadius.radius8))
        TileLead.Label -> Text("4 min")
    }
}

@Composable
private fun TileEnd(trail: TileTrail, on: Boolean, enabled: Boolean) {
    when (trail) {
        TileTrail.None -> Unit
        TileTrail.Label -> TilePrice(enabled)
        TileTrail.Badge -> HintBadge()
        TileTrail.Chevron -> ListItemChevron()
        TileTrail.ChevronLabel -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TilePrice(enabled)
            ListItemChevron()
        }
        TileTrail.SwitchIos -> Switch(on, null, enabled = enabled, style = SwitchStyle.Ios)
        TileTrail.SwitchAndroid -> Switch(on, null, enabled = enabled, style = SwitchStyle.Android)
        TileTrail.Check -> Checkbox(on, null, enabled = enabled)
        TileTrail.Radio -> Radio(on, null, enabled = enabled)
    }
}

/** A label and a line of details at the end of a tile, as tile.md describes the trailing label. */
@Composable
private fun TilePrice(enabled: Boolean) {
    Column(horizontalAlignment = Alignment.End) {
        Text("$12.50")
        Text(
            "Per trip",
            color = if (enabled) BaseTheme.colors.contentSecondary else BaseTheme.colors.contentStateDisabled,
            style = BaseTheme.typography.paragraphSmall,
        )
    }
}

/** The flag of a country as an emoji: two letters of its code as regional indicators. The name is read anyway. */
@Composable
private fun Flag(country: Country) {
    val flag = country.id.map { "\uD83C" + (0xDDE6 + (it - 'A')).toChar() }.joinToString("")
    Text(flag, Modifier.clearAndSetSemantics {}, style = BaseTheme.typography.paragraphMedium)
}
