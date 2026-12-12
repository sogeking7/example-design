package io.baseui.catalog

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.*
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Calendar_today
import com.composables.icons.materialsymbols.rounded.Call
import com.composables.icons.materialsymbols.rounded.Chat
import com.composables.icons.materialsymbols.rounded.Location_on
import com.composables.icons.materialsymbols.rounded.Menu
import com.composables.icons.materialsymbols.rounded.Search
import com.composables.icons.materialsymbols.roundedfilled.Favorite
import com.composables.icons.materialsymbols.roundedfilled.Person
import io.baseui.components.*
import io.baseui.foundation.*
import io.baseui.theme.*
import kotlinx.datetime.*

private const val GROUP = "Data display"

private class Trip(val place: String, val date: String, val fare: String)

/** Artwork of a row in the Figma file: a heart of 16, 24 or 36 in the column of 64, or a custom picture of 48. */
private enum class DisplayArtwork(val label: String) {
    None("No artwork"),
    Small("Small artwork"),
    Medium("Medium artwork"),
    Large("Large artwork"),
    Custom("Custom artwork"),
}

@Composable
private fun DisplayArtwork.Show() {
    when (this) {
        DisplayArtwork.None -> {}
        DisplayArtwork.Small -> Icon(MaterialSymbols.RoundedFilled.Favorite, null, size = 16.dp)
        DisplayArtwork.Medium -> Icon(MaterialSymbols.RoundedFilled.Favorite, null, size = 24.dp)
        DisplayArtwork.Large -> Icon(MaterialSymbols.RoundedFilled.Favorite, null, size = 36.dp)
        DisplayArtwork.Custom -> Box(Modifier.size(48.dp).dimWhenDisabled().background(BaseTheme.colors.backgroundTertiary))
    }
}

/** Layout of a row in Figma's List / Core, in the Figma order. Compact rows have the first five. */
private enum class DisplayRowLayout(val label: String, val compact: Boolean) {
    Simple("Simple", true),
    LabelTrailing("Label trailing", true),
    Chevron("Chevron", true),
    ChevronLabelTrailing("Chevron + Label trailing", true),
    HintDot("Badge", true),
    TwoButtons("Two buttons", false),
    TextButton("Button", false),
}

@Composable
private fun DisplayRowLayout.Trailing(standard: Boolean) {
    val note = if (standard) "Today" else null
    when (this) {
        DisplayRowLayout.Simple -> {}
        DisplayRowLayout.LabelTrailing -> ListItemTrailingText("$12.50", description = note)
        DisplayRowLayout.Chevron -> ListItemChevron()
        DisplayRowLayout.ChevronLabelTrailing -> ListItemTrailingText("$12.50", description = note, chevron = true)
        DisplayRowLayout.HintDot -> HintBadge()
        DisplayRowLayout.TwoButtons -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconButton(MaterialSymbols.Rounded.Call, "Call", {}, size = ButtonSize.Small)
            IconButton(MaterialSymbols.Rounded.Chat, "Message", {}, size = ButtonSize.Small)
        }
        DisplayRowLayout.TextButton -> Button("Edit", {}, size = ButtonSize.Small, shape = ButtonShape.Rounded)
    }
}

/** One Figma layout of List / Core with each artwork, as a short list. */
@Composable
private fun CoreRows(layout: DisplayRowLayout, size: ListItemSize, artworks: List<DisplayArtwork>, loading: Boolean = false) {
    val standard = size == ListItemSize.Standard
    Column {
        artworks.forEachIndexed { index, artwork ->
            ListItem(
                artwork.label,
                description = if (standard) "1455 Market St" else null,
                size = size,
                divider = index < artworks.lastIndex,
                loading = loading,
                leading = { artwork.Show() },
                trailing = { layout.Trailing(standard) },
                onClick = {},
            )
        }
    }
}

/** A group of Figma's List / Control, named as there. Grabber rows are on the page of the draggable list. */
private enum class DisplayControl(val label: String, val description: String) {
    SwitchIos("iOS / Switch", "Ride updates by text"),
    SwitchAndroid("Android & Web / Switch", "Ride updates by text"),
    Check("All / Check", "Leave at the door"),
    RadioButton("All / Radio", "Visa ••••4242"),
    StepperButtons("All / Stepper", "Bags in the trunk"),
}

@Composable
private fun ControlRow(control: DisplayControl, artwork: DisplayArtwork, enabled: Boolean, divider: Boolean) {
    var on by remember { mutableStateOf(true) }
    var count by remember { mutableStateOf(0) }
    val toggle = when (control) {
        DisplayControl.SwitchIos, DisplayControl.SwitchAndroid -> Modifier.toggleable(on, enabled = enabled, role = Role.Switch) { on = it }
        DisplayControl.Check -> Modifier.toggleable(on, enabled = enabled, role = Role.Checkbox) { on = it }
        else -> Modifier
    }
    ListItem(
        artwork.label,
        toggle,
        description = control.description,
        enabled = enabled,
        divider = divider,
        leading = { artwork.Show() },
        trailing = {
            when (control) {
                DisplayControl.SwitchIos -> Switch(on, null, enabled = enabled, style = SwitchStyle.Ios)
                DisplayControl.SwitchAndroid -> Switch(on, null, enabled = enabled, style = SwitchStyle.Android)
                DisplayControl.Check -> Checkbox(on, null, enabled = enabled)
                DisplayControl.RadioButton -> Radio(true, null, enabled = enabled)
                DisplayControl.StepperButtons -> Stepper(count, { count = it }, "Bags", enabled = enabled)
            }
        },
    )
}

/** Accordions with each artwork, all starting [expanded] or collapsed. */
@Composable
private fun AccordionRows(size: ListItemSize, artworks: List<DisplayArtwork>, expanded: Boolean) {
    Column {
        artworks.forEach { artwork ->
            var open by remember { mutableStateOf(expanded) }
            Accordion(
                artwork.label, open, { open = it },
                description = if (size == ListItemSize.Standard) "Up to five business days" else null,
                size = size,
                leading = { artwork.Show() },
            ) {
                Text("Refunds go back to the card you paid with. It takes up to five business days.")
            }
        }
    }
}

/** Figma's Badge and Tag show these four styles and eight colors. */
private val FigmaBadgeColors = listOf(BadgeColor.Accent, BadgeColor.Positive, BadgeColor.Warning, BadgeColor.Negative)
private val FigmaTagHues = listOf(BaseHue.Gray, BaseHue.Red, BaseHue.Orange, BaseHue.Yellow, BaseHue.Green, BaseHue.Blue, BaseHue.Purple, BaseHue.Magenta)

/** Layout and Sub layout of a message card, in the Figma order. Figma has no headline without a button. */
private class DisplayCardLayout(val name: String, val paragraph: Boolean, val button: Boolean, val tertiary: Boolean)

private val FigmaCardLayouts = listOf(
    DisplayCardLayout("Headline · Button tertiary", paragraph = false, button = true, tertiary = true),
    DisplayCardLayout("Headline · Button pill", paragraph = false, button = true, tertiary = false),
    DisplayCardLayout("Headline + paragraph · Button none", paragraph = true, button = false, tertiary = false),
    DisplayCardLayout("Headline + paragraph · Button tertiary", paragraph = true, button = true, tertiary = true),
    DisplayCardLayout("Headline + paragraph · Button pill", paragraph = true, button = true, tertiary = false),
)

private class DisplayCardStyle(val name: String, val color: Color, val title: String, val text: String, val button: String)

@Composable
private fun CardArtwork() {
    Box(Modifier.fillMaxSize().background(BaseTheme.colors.backgroundTertiary))
}

internal val displayDemos = listOf(
    Demo("Accordion", GROUP) {
        val compact = listOf(DisplayArtwork.None, DisplayArtwork.Small, DisplayArtwork.Medium)
        VariantGroup("Compact") {
            Example("Collapsed", inset = false) { AccordionRows(ListItemSize.Compact, compact, expanded = false) }
            Example("Expanded", inset = false) { AccordionRows(ListItemSize.Compact, compact, expanded = true) }
        }
        VariantGroup("Standard") {
            Example("Collapsed", inset = false) { AccordionRows(ListItemSize.Standard, DisplayArtwork.entries, expanded = false) }
            Example("Expanded", inset = false) { AccordionRows(ListItemSize.Standard, DisplayArtwork.entries, expanded = true) }
        }
        Example("Group, one open at a time") {
            var open by remember { mutableStateOf(0) }
            AccordionGroup {
                listOf("How do refunds work?", "Can I change my address?", "Who do I contact?").forEachIndexed { index, title ->
                    Accordion(title, open == index, { open = if (it) index else -1 }) {
                        Text("Refunds go back to the card you paid with. It takes up to five business days.")
                    }
                }
            }
        }
    },
    Demo("Avatar", GROUP) {
        VariantGroup("Generic letters") {
            Example("Size") { Flow { AvatarSize.entries.forEach { Variant(it.name) { Avatar("Olivia Hayes", size = it) } } } }
        }
        // Figma draws the generic person up to Large only, as the library does.
        VariantGroup("Generic person") {
            Example("Size") {
                Flow {
                    AvatarSize.entries.filter { it <= AvatarSize.Large }.forEach {
                        Variant(it.name) { Avatar("Guest", size = it, icon = MaterialSymbols.RoundedFilled.Person) }
                    }
                }
            }
        }
        Example("Colors") { Flow { BaseHue.entries.forEach { Avatar("Alan Turing", color = it) } } }
        Example("With a badge, tappable, disabled") {
            Flow {
                Avatar("Grace Hopper", size = AvatarSize.Large, badge = { HintBadge() })
                Avatar("Grace Hopper", onClick = {})
                Avatar("Grace Hopper", enabled = false)
            }
        }
    },
    Demo("Badge", GROUP) {
        VariantGroup("Notification badge") {
            listOf(BadgeSize.Medium, BadgeSize.Small).forEach { size ->
                Example("${size.name} · Label only") {
                    Flow { FigmaBadgeColors.forEach { Variant(it.name) { NotificationBadge(2, color = it, size = size) } } }
                }
                Example("${size.name} · Icon only") {
                    Flow { FigmaBadgeColors.forEach { Variant(it.name) { NotificationBadge(MaterialSymbols.RoundedFilled.Favorite, color = it, size = size) } } }
                }
            }
        }
        VariantGroup("Hint badge") {
            Example("Style") { Flow { FigmaBadgeColors.forEach { Variant(it.name) { HintBadge(color = it) } } } }
        }
        Example("On brand") {
            Box(Modifier.background(BaseTheme.colors.backgroundAccent, BaseRadius.medium).padding(12.dp)) {
                Flow {
                    NotificationBadge(8, color = BadgeColor.OnBrand)
                    HintBadge(color = BadgeColor.OnBrand)
                }
            }
        }
        Example("On an icon") {
            Flow {
                BadgedBox({ NotificationBadge(120, size = BadgeSize.Small) }) { Icon(MaterialSymbols.Rounded.Menu, null) }
                Spacer(Modifier.width(16.dp))
                BadgedBox({ HintBadge() }) { Icon(MaterialSymbols.Rounded.Calendar_today, null) }
            }
        }
        Example("Status") { Flow { Status.entries.forEach { StatusBadge(it) } } }
    },
    Demo("List item", GROUP) {
        // Figma's loading rows: standard, without the custom artwork, in two layouts.
        VariantGroup("Loading state") {
            val artworks = DisplayArtwork.entries.filter { it != DisplayArtwork.Custom }
            listOf(DisplayRowLayout.LabelTrailing, DisplayRowLayout.Simple).forEach { layout ->
                Example(layout.label, inset = false) { CoreRows(layout, ListItemSize.Standard, artworks, loading = true) }
            }
        }
        VariantGroup("Compact") {
            val artworks = listOf(DisplayArtwork.None, DisplayArtwork.Small, DisplayArtwork.Medium)
            DisplayRowLayout.entries.filter { it.compact }.forEach { layout ->
                Example(layout.label, inset = false) { CoreRows(layout, ListItemSize.Compact, artworks) }
            }
        }
        VariantGroup("Standard") {
            DisplayRowLayout.entries.forEach { layout ->
                Example(layout.label, inset = false) { CoreRows(layout, ListItemSize.Standard, DisplayArtwork.entries) }
            }
        }
        // The Figma file separates its groups with module dividers, as here.
        Divider(size = DividerSize.Module)
        DisplayControl.entries.forEach { control ->
            VariantGroup(control.label) {
                listOf(true, false).forEach { enabled ->
                    Example(if (enabled) "Enabled" else "Disabled", inset = false) {
                        Column {
                            DisplayArtwork.entries.forEachIndexed { index, artwork ->
                                ControlRow(control, artwork, enabled, divider = index < DisplayArtwork.entries.lastIndex)
                            }
                        }
                    }
                }
            }
        }
        Divider(size = DividerSize.Module)
        VariantGroup("List heading") {
            listOf(false, true).forEach { two ->
                val sub = if (two) "This week" else null
                Example(if (two) "2 lines" else "1 line", inset = false) {
                    Column {
                        SectionHeading("Simple", description = sub)
                        SectionHeading("Text button", description = sub, trailing = {
                            Button("See all", {}, size = ButtonSize.Small, shape = ButtonShape.Rounded)
                        })
                        SectionHeading("Label trailing", description = sub, trailingText = "$42.10", trailingDescription = if (two) "3 trips" else null)
                        SectionHeading("Icon button", description = sub, trailing = {
                            IconButton(MaterialSymbols.RoundedFilled.Favorite, "Save", {}, size = ButtonSize.Small)
                        })
                    }
                }
                Example(if (two) "2 lines · Loading" else "1 line · Loading", inset = false) {
                    Column {
                        SectionHeading("Simple", description = sub, loading = true)
                        SectionHeading("Label trailing", description = sub, trailingText = "$42.10", trailingDescription = if (two) "3 trips" else null, loading = true)
                    }
                }
            }
        }
        Divider(size = DividerSize.Module)
        Example("Avatar, third line, chosen and disabled rows", inset = false) {
            Column {
                ListItem("One line", leading = { Icon(MaterialSymbols.Rounded.Search, null) }, trailing = { ListItemChevron() }, onClick = {})
                ListItem("Two lines", description = "With a description", divider = true, leading = { Avatar("Ada Lovelace") })
                ListItem("Payment", description = "Visa ••••4242", supporting = "Expires soon", trailing = { ListItemTrailingText("$12.50", description = "Today") })
                ListItem("Chosen", selected = true, onClick = {}, trailing = { Radio(true, null) })
                ListItem("Disabled", enabled = false, leading = { Icon(MaterialSymbols.Rounded.Calendar_today, null) })
            }
        }
        Example("Headings with a link and a total", inset = false) {
            Column {
                SectionHeading("Section heading", description = "With a description", trailing = { Link("See all", {}) })
                SectionHeading("Total", trailingText = "$42.10", trailingDescription = "3 trips")
            }
        }
    },
    Demo("Draggable list", GROUP) {
        VariantGroup("All / Grabber") {
            Example("Enabled", inset = false) {
                var rows by remember { mutableStateOf(DisplayArtwork.entries.toList()) }
                DraggableList(
                    rows, { from, to -> rows = rows.toMutableList().apply { add(to, removeAt(from)) } }, { it },
                    itemText = { it.label },
                    leading = { it.Show() },
                ) { row ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(row.label, color = BaseTheme.colors.contentPrimary, style = BaseTheme.typography.labelMedium)
                        Text("Stop for 5 min", color = BaseTheme.colors.contentSecondary, style = BaseTheme.typography.paragraphSmall)
                    }
                }
            }
        }
        Example("With a remove button", inset = false) {
            var stops by remember { mutableStateOf(listOf("Airport", "Hotel", "Museum", "Station")) }
            DraggableList(
                stops, { from, to -> stops = stops.toMutableList().apply { add(to, removeAt(from)) } }, { it },
                onRemove = { stops = stops - stops[it] },
                leading = { Icon(MaterialSymbols.Rounded.Location_on, null) },
            )
        }
    },
    Demo("Tag", GROUP) {
        listOf(TagKind.Primary, TagKind.Secondary).forEach { kind ->
            VariantGroup(kind.name) {
                // Figma's states, hover left out: it is for the web only. Pressed is held still.
                listOf("Selected false", "Selected true", "Pressed", "Disabled").forEach { state ->
                    Example(state) {
                        Flow {
                            FigmaTagHues.forEach {
                                Tag(
                                    it.name, color = it, kind = kind,
                                    enabled = state != "Disabled", selected = state == "Selected true", onClick = {},
                                    interactionSource = if (state == "Pressed") rememberHeld(Held.Pressed) else remember { MutableInteractionSource() },
                                    leading = { Icon(MaterialSymbols.RoundedFilled.Favorite, null) },
                                )
                            }
                        }
                    }
                }
            }
        }
        VariantGroup("Size") {
            listOf(TagKind.Primary, TagKind.Secondary).forEach { kind ->
                Example(kind.name) {
                    Flow {
                        TagSize.entries.forEach {
                            Tag(it.name, size = it, kind = kind, onClick = {}, leading = { Icon(MaterialSymbols.RoundedFilled.Favorite, null) })
                        }
                    }
                }
            }
        }
        Example("Teal and lime") {
            Flow {
                listOf(BaseHue.Teal, BaseHue.Lime).forEach {
                    Tag(it.name, color = it, kind = TagKind.Primary)
                    Tag(it.name, color = it)
                }
            }
        }
        Example("Tappable") {
            var chosen by remember { mutableStateOf(setOf("Vegan")) }
            Flow {
                listOf("Vegan", "Halal", "Spicy").forEach {
                    Tag(it, selected = it in chosen, onClick = { chosen = if (it in chosen) chosen - it else chosen + it })
                }
            }
        }
        Example("Removable") { Flow { Tag("Vegan", onDismiss = {}); Tag("Disabled", enabled = false, onDismiss = {}) } }
    },
    Demo("Table", GROUP) {
        val trips = remember {
            listOf(Trip("Airport", "Dec 11", "$42.10"), Trip("Old town", "Dec 9", "$8.75"), Trip("Station", "Dec 2", "$13.00"))
        }
        val columns = listOf(
            TableColumn<Trip>("Place", sortable = true) { TableText(it.place) },
            TableColumn("Date") { TableText(it.date) },
            TableColumn("Fare", alignment = Alignment.End, sortable = true) { TableText(it.fare, numeric = true) },
        )
        var down by remember { mutableStateOf(false) }
        Table(
            columns, if (down) trips.sortedByDescending { it.place } else trips.sortedBy { it.place },
            sortedColumn = 0, sortDirection = if (down) SortDirection.Descending else SortDirection.Ascending, onSort = { down = !down },
        )
        Table(columns, trips, dividers = TableDividers.All, density = TableDensity.Compact, zebra = true)
    },
    Demo("Message card", GROUP) {
        // Figma's Light card is Red 50 and its Dark card Cobalt 700.
        val styles = listOf(
            DisplayCardStyle("White", BaseTheme.colors.backgroundAlwaysLight, "Save on your next ride", "Invite a friend and get $5 off", "Invite"),
            DisplayCardStyle("Light", BaseLightPrimitives.red.c50, "Flowers, delivered today", "Free delivery on orders over $20", "Order"),
            DisplayCardStyle("Dark", BaseLightPrimitives.cobalt.c700, "Ride to the airport", "Book ahead and relax on the day", "Book"),
        )
        styles.forEach { style ->
            MessageCardArtwork.entries.forEach { placement ->
                VariantGroup("${style.name} · Artwork ${placement.name.lowercase()}") {
                    FigmaCardLayouts.forEach { layout ->
                        Example(layout.name) {
                            MessageCard(
                                style.title, {},
                                description = if (layout.paragraph) style.text else null,
                                buttonText = if (layout.button) style.button else null,
                                tertiaryButton = layout.tertiary,
                                color = style.color,
                                artworkPlacement = placement,
                                artwork = { CardArtwork() },
                            )
                        }
                    }
                    Example("Loading") {
                        MessageCard(
                            style.title, {}, description = style.text, buttonText = style.button, color = style.color,
                            artworkPlacement = placement, loading = true, artwork = { CardArtwork() },
                        )
                    }
                }
            }
        }
        VariantGroup("Carousel") {
            val cards = listOf(styles[0], styles[2], styles[1], styles[0])
            MessageCardArtwork.entries.forEach { placement ->
                Example("Artwork ${placement.name.lowercase()}", inset = false) {
                    BoxWithConstraints {
                        val width = maxWidth - 48.dp
                        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(cards) { style ->
                                MessageCard(
                                    style.title, {}, Modifier.width(width), description = style.text, buttonText = style.button,
                                    color = style.color, artworkPlacement = placement, artwork = { CardArtwork() },
                                )
                            }
                        }
                    }
                }
            }
        }
        Example("Without artwork") {
            MessageCard("Save on your next ride", {}, description = "Invite a friend and get $5", buttonText = "Invite")
            MessageCard("Ride later", {}, buttonText = "Schedule", onDismiss = {})
            MessageCard("Loading", {}, description = "Text", buttonText = "Button", loading = true)
        }
    },
)
