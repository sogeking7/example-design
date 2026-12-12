package io.baseui.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Add
import com.composables.icons.materialsymbols.rounded.More_horiz
import com.composables.icons.materialsymbols.rounded.Star
import io.baseui.components.*
import io.baseui.theme.*
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

private const val GROUP = "Lab"

/** Shows a value that the touch suites read back, such as "Taps: 3". */
@Composable
private fun Readout(name: String, value: Any?) {
    Text("$name: $value", Modifier.padding(horizontal = 16.dp), BaseTheme.colors.contentSecondary, BaseTheme.typography.paragraphSmall)
}

/** Hard cases for the touch suites on iOS and Android: gestures that compete, stacked surfaces, edges, long text. */
internal val labDemos = listOf(
    Demo("Lab taps", GROUP) {
        var taps by remember { mutableIntStateOf(0) }
        var wrong by remember { mutableIntStateOf(0) }
        Readout("Taps", taps)
        Readout("Wrong", wrong)
        Example {
            Button("Count", { taps++ })
            Button("Off", { wrong++ }, enabled = false)
            Button("Busy", { wrong++ }, loading = true)
            IconButton(MaterialSymbols.Rounded.Add, "Plus one", { taps++ }, size = ButtonSize.XSmall)
            Link("Counting link", { taps++ })
            Tile("Counting tile", { taps++ })
            Card(onClick = { taps++ }) { CardHeader("Counting card") }
            Tag("Counting tag", onClick = { taps++ })
        }
        ListItem("Counting row", onClick = { taps++ })
        ListItem("Disabled row", enabled = false, onClick = { wrong++ })
    },
    Demo("Lab scroll", GROUP) {
        var volume by remember { mutableFloatStateOf(0.5f) }
        var range by remember { mutableStateOf(20f..70f) }
        var slid by remember { mutableIntStateOf(0) }
        var group by remember { mutableIntStateOf(0) }
        var tab by remember { mutableIntStateOf(0) }
        var hour by remember { mutableIntStateOf(5) }
        Readout("Volume", (volume * 100).toInt())
        Readout("Range", "${range.start.toInt()} to ${range.endInclusive.toInt()}")
        Readout("Slid", slid)
        Readout("Group", group)
        Readout("Tab", tab)
        Readout("Hour", hour)
        Slider(volume, { volume = it }, "Volume")
        RangeSlider(range, { range = it }, "From", "To", valueRange = 0f..100f)
        Example { SlidingButton("Slide to start", { slid++ }, slideBackAfterMillis = 500) }
        ButtonGroup(
            List(8) { "Option $it" }, setOf(group), { group = it },
            overflow = ButtonGroupOverflow.Scroll, contentPadding = PaddingValues(horizontal = 16.dp),
        )
        Tabs(List(8) { Tab("Section $it") }, tab, { tab = it })
        Pinwheel(listOf(PinwheelColumn("Hour", List(24) { "$it h" }, hour) { hour = it }))
        repeat(12) { ListItem("Filler ${it + 1}") }
        ListItem("The end")
    },
    Demo("Lab stack", GROUP) {
        var sheet by remember { mutableStateOf(false) }
        var dialog by remember { mutableStateOf(false) }
        var menu by remember { mutableStateOf(false) }
        var name by remember { mutableStateOf("") }
        var ride by remember { mutableStateOf<String?>(null) }
        var day by remember { mutableStateOf<LocalDate?>(null) }
        var log by remember { mutableStateOf("nothing") }
        val snackbars = rememberSnackbarState()
        val scope = rememberCoroutineScope()
        Readout("Log", log)
        Readout("Name", name)
        Readout("Ride", ride)
        Readout("Day", day)
        Example { Button("Open sheet", { sheet = true }) }
        Sheet(
            sheet, { sheet = false; log = "sheet closed" }, title = "Edit trip",
            dock = { ButtonDock { Button("Save", { sheet = false; log = "saved" }, Modifier.fillMaxWidth(), size = ButtonSize.Large, kind = ButtonKind.Primary) } },
        ) {
            Column(Modifier.padding(16.dp), Arrangement.spacedBy(16.dp)) {
                Menu(menu, { menu = false }, { Button("Sheet menu", { menu = true }, kind = ButtonKind.Secondary) }) {
                    Item("Duplicate", { log = "duplicated" })
                    Item("Delete", { dialog = true }, destructive = true)
                }
                Select(listOf("UberX", "Comfort", "Black"), ride, { ride = it }, label = "Ride")
                DatePicker(day, { day = it }, LocalDate(2026, 12, 11), label = "Day")
                TextField(name, { name = it }, label = "Trip name")
            }
        }
        Dialog(
            dialog, { dialog = false; log = "dialog closed" }, "Delete this trip?", "Delete trip",
            { dialog = false; sheet = false; scope.launch { log = "snackbar " + snackbars.show("Trip deleted", "Undo") } },
            dismissText = "Keep trip", destructive = true,
        )
        SnackbarHost(snackbars, windowInsets = WindowInsets(0))
    },
    Demo("Lab edges", GROUP) {
        var top by remember { mutableStateOf(false) }
        var bottom by remember { mutableStateOf(false) }
        var tip by remember { mutableStateOf(false) }
        var popover by remember { mutableStateOf(false) }
        var log by remember { mutableStateOf("nothing") }
        Readout("Log", log)
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), Arrangement.SpaceBetween) {
            Tooltip("A tip that is long enough to need two lines", tip, { tip = false }) { Button("Tip", { tip = true }) }
            Menu(top, { top = false }, { IconButton(MaterialSymbols.Rounded.More_horiz, "Top menu", { top = true }) }) {
                repeat(4) { n -> Item("Top item $n", { log = "top $n" }) }
            }
        }
        Spacer(Modifier.height(480.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), Arrangement.SpaceBetween) {
            Menu(bottom, { bottom = false }, { Button("Bottom menu", { bottom = true }) }) {
                repeat(14) { n -> Item("Bottom item $n", { log = "bottom $n" }) }
            }
            Popover("At the edge", popover, { popover = false; log = "popover closed" }, "Got it", { popover = false; log = "got it" }) {
                Button("Pop", { popover = true })
            }
        }
    },
    Demo("Lab long text", GROUP) {
        val long = "Donaudampfschifffahrtsgesellschaft, the longest line that a translator could think of for this place"
        Example {
            Button(long, {}, Modifier.fillMaxWidth(), leading = { Icon(MaterialSymbols.Rounded.Star, null) })
            Button(long, {}, kind = ButtonKind.Secondary, maxLines = 2)
            Checkbox(true, {}, label = long)
            Switch(true, {}, label = long)
            Tag(long, onDismiss = {})
            TextField(long, {}, label = long, hint = long)
            SegmentedControl(listOf(long, "B", "C"), 0, {})
            Banner(long, message = long, actionText = "Action")
            Snackbar(long, actionText = "Undo")
            Stepper(1, {}, long)
        }
        ListItem(long, description = long, leading = { Icon(MaterialSymbols.Rounded.Star, null) }, trailing = { ListItemTrailingText("$1,234.56", description = long) })
        Accordion(long, true, {}) { Text(long) }
        Tabs(listOf(Tab(long), Tab("B")), 0, {})
        NavigationHeader(long, windowInsets = WindowInsets(0), actions = { HeaderTextAction("Edit", {}) })
        BottomNavigation(List(4) { BottomNavigationItem(if (it == 1) long else "Tab $it", MaterialSymbols.Rounded.Star) }, 0, {})
        EmptyState(long, description = long, action = { Button("Retry", {}) })
    },
    Demo("Lab snackbars", GROUP) {
        val snackbars = rememberSnackbarState()
        val toasts = rememberToastState()
        val scope = rememberCoroutineScope()
        var log by remember { mutableStateOf("nothing") }
        Readout("Log", log)
        Example {
            Button("One", { scope.launch { log = "one " + snackbars.show("First message", "Undo") } })
            Button("Three in a row", { repeat(3) { n -> scope.launch { log = "row $n " + snackbars.show("Message $n") } } })
            Button("Toast", { toasts.show("Saved", Status.Positive) }, kind = ButtonKind.Secondary)
        }
        SnackbarHost(snackbars, windowInsets = WindowInsets(0))
        ToastHost(toasts)
    },
    Demo("Lab fields", GROUP) {
        var country by remember { mutableStateOf(Countries.find("US")!!) }
        var phone by remember { mutableStateOf("") }
        var card by remember { mutableStateOf("") }
        var pin by remember { mutableStateOf("") }
        var query by remember { mutableStateOf("") }
        var nick by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var searched by remember { mutableStateOf("nothing") }
        Readout("Phone", "${country.dialCode} $phone")
        Readout("Card", card)
        Readout("Pin", pin)
        Readout("Query", query)
        Readout("Searched", searched)
        Readout("Nick", nick)
        Readout("Password", password.length)
        Readout("Note", note.length)
        Example {
            SearchField(query, { query = it }, placeholder = "Search trips", onSearch = { searched = query })
            TextField(nick, { nick = it }, label = "Nick", hint = "Up to 8 letters", maxLength = 8)
            PasswordField(password, { password = it }, label = "Password")
            PinCode(pin, { pin = it }, label = "Code")
            PhoneNumberField(phone, { phone = it }, country, { country = it }, label = "Phone")
            PaymentCardField(card, { card = it }, label = "Card")
            TextArea(note, { note = it }, label = "Note")
        }
    },
    Demo("Lab navigation", GROUP) {
        var page by remember { mutableIntStateOf(1) }
        var dot by remember { mutableIntStateOf(0) }
        var row by remember { mutableStateOf("none") }
        var sort by remember { mutableIntStateOf(-1) }
        var open by remember { mutableIntStateOf(-1) }
        var tab by remember { mutableIntStateOf(0) }
        Readout("Page", page)
        Readout("Dot", dot)
        Readout("Row", row)
        Readout("Sort", sort)
        Readout("Tab", tab)
        Example {
            Pagination(page, 30, { page = it })
            CompactPagination(page, 30, { page = it })
            PageControl(9, dot, onPageChange = { dot = it })
        }
        Table(
            listOf(
                TableColumn<String>("Name", sortable = true) { TableText(it) },
                TableColumn("Length", alignment = Alignment.End, sortable = true) { TableText(it.length.toString(), numeric = true) },
            ),
            listOf("Airport", "Station"), sortedColumn = sort.takeIf { it >= 0 }, onSort = { sort = it }, onRowClick = { row = it },
        )
        AccordionGroup {
            repeat(3) { n -> Accordion("Question $n", open == n, { open = if (it) n else -1 }) { Text("Answer $n") } }
        }
        BottomNavigation(List(4) { BottomNavigationItem("Area $it", MaterialSymbols.Rounded.Star, badgeCount = it) }, tab, { tab = it })
    },
)
