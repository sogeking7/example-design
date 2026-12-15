package io.baseui.catalog

import io.baseui.components.rememberFloatingTabsPagerState
import io.baseui.components.FloatingTabsPager
import io.baseui.icons.roundedfilled.Grocery
import io.baseui.icons.roundedfilled.Person
import io.baseui.icons.roundedfilled.Shopping_cart
import io.baseui.icons.roundedfilled.Search
import io.baseui.icons.roundedfilled.Home
import io.baseui.components.ButtonKind
import io.baseui.components.Button
import io.baseui.components.ListItem
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyColumn
import io.baseui.components.FloatingNavigationItem
import io.baseui.components.FloatingNavigation
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.background
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import io.baseui.icons.BaseIcons
import io.baseui.icons.rounded.Add
import io.baseui.icons.rounded.Arrow_back
import io.baseui.icons.rounded.Breakfast_dining
import io.baseui.icons.rounded.Cake
import io.baseui.icons.rounded.Corporate_fare
import io.baseui.icons.rounded.Dashboard
import io.baseui.icons.rounded.Dinner_dining
import io.baseui.icons.rounded.Directions_bus
import io.baseui.icons.rounded.Directions_car
import io.baseui.icons.rounded.Fastfood
import io.baseui.icons.rounded.Gavel
import io.baseui.icons.rounded.Grocery
import io.baseui.icons.rounded.Group
import io.baseui.icons.rounded.Health_and_safety
import io.baseui.icons.rounded.Help
import io.baseui.icons.rounded.Home
import io.baseui.icons.rounded.Integration_instructions
import io.baseui.icons.rounded.Local_cafe
import io.baseui.icons.rounded.Local_fire_department
import io.baseui.icons.rounded.Open_in_new
import io.baseui.icons.rounded.Pedal_bike
import io.baseui.icons.rounded.Person
import io.baseui.icons.rounded.Receipt_long
import io.baseui.icons.rounded.Search
import io.baseui.icons.rounded.Sell
import io.baseui.icons.rounded.Settings
import io.baseui.icons.rounded.Share
import io.baseui.icons.rounded.Shopping_cart
import io.baseui.icons.rounded.Train
import io.baseui.icons.rounded.Upload
import io.baseui.components.*
import io.baseui.theme.*

private const val GROUP = "Navigation"

/** The width from which the bottom navigation and the pagination take their wide form, as on a tablet. */
private val WIDE = 600.dp

private val destinations = listOf(
    BottomNavigationItem("Home", BaseIcons.Rounded.Home, BaseIcons.RoundedFilled.Home),
    BottomNavigationItem("Grocery", BaseIcons.Rounded.Grocery, BaseIcons.RoundedFilled.Grocery),
    BottomNavigationItem("Browse", BaseIcons.Rounded.Search, BaseIcons.RoundedFilled.Search),
    BottomNavigationItem("Baskets", BaseIcons.Rounded.Shopping_cart, BaseIcons.RoundedFilled.Shopping_cart),
    BottomNavigationItem("Account", BaseIcons.Rounded.Person, BaseIcons.RoundedFilled.Person),
)

/** A dot on Browse and a number on Baskets. */
private val badgedDestinations = listOf(
    BottomNavigationItem("Home", BaseIcons.Rounded.Home, BaseIcons.RoundedFilled.Home),
    BottomNavigationItem("Grocery", BaseIcons.Rounded.Grocery, BaseIcons.RoundedFilled.Grocery),
    BottomNavigationItem("Browse", BaseIcons.Rounded.Search, badgeCount = 0, badgeDescription = "New offers"),
    BottomNavigationItem("Baskets", BaseIcons.Rounded.Shopping_cart, badgeCount = 2, badgeDescription = "2 baskets"),
    BottomNavigationItem("Account", BaseIcons.Rounded.Person, BaseIcons.RoundedFilled.Person),
)

/** Four fixed tabs fit a phone 360 wide only with labels of about four letters next to their icons. */
private val transportTabs = listOf(
    Tab("Car", BaseIcons.Rounded.Directions_car),
    Tab("Bike", BaseIcons.Rounded.Pedal_bike),
    Tab("Bus", BaseIcons.Rounded.Directions_bus),
    Tab("Rail", BaseIcons.Rounded.Train),
)

private val menuTabs = listOf(
    Tab("Offers", BaseIcons.Rounded.Sell),
    Tab("Popular", BaseIcons.Rounded.Local_fire_department),
    Tab("Breakfast", BaseIcons.Rounded.Breakfast_dining),
    Tab("Mains", BaseIcons.Rounded.Dinner_dining),
    Tab("Sides", BaseIcons.Rounded.Fastfood),
    Tab("Desserts", BaseIcons.Rounded.Cake),
    Tab("Drinks", BaseIcons.Rounded.Local_cafe),
)

private val sortOptions = listOf("Recommended", "Most popular", "Highest rated", "Fastest delivery", "Nearest", "Lowest delivery fee", "Newest")
private val riders = listOf("Maria Lopez" to BaseHue.Blue, "James Chen" to BaseHue.Green, "Aisha Bello" to BaseHue.Purple, "Tom Weber" to BaseHue.Orange)
private val cuisines = listOf("Burgers", "Chinese", "Indian", "Italian", "Mexican", "Pizza", "Sushi", "Thai")
private val cities = listOf("Almaty", "Berlin", "Lisbon", "Nairobi", "Osaka", "Quito", "Toronto")

internal val navigationDemos = listOf(
    Demo("Navigation header", GROUP) {
        val insets = WindowInsets(0)
        val back = @Composable { HeaderIcon(BaseIcons.Rounded.Arrow_back, "Back", {}) }
        VariantGroup("Fixed") {
            Example("Collapsed", inset = false) {
                // Icon leading + actions, icon leading + text button trailing, text button leading + trailing.
                NavigationHeader("Wallet", windowInsets = insets, navigation = back, actions = { HeaderIcon(BaseIcons.Rounded.Add, "Add a payment method", {}) })
                NavigationHeader("Payment", windowInsets = insets, navigation = back, actions = { HeaderTextAction("Edit", {}) })
                NavigationHeader("Filters", windowInsets = insets, navigation = { HeaderTextAction("Cancel", {}) }, actions = { HeaderTextAction("Reset", {}) })
            }
            Example("Expanded", inset = false) {
                NavigationHeader(
                    "Wallet", state = rememberNavigationHeaderState(), windowInsets = insets, navigation = back,
                    actions = { HeaderIcon(BaseIcons.Rounded.Add, "Add a payment method", {}) },
                )
                NavigationHeader("Payment", state = rememberNavigationHeaderState(), windowInsets = insets, navigation = back, actions = { HeaderTextAction("Edit", {}) })
                NavigationHeader(
                    "Filters", state = rememberNavigationHeaderState(), windowInsets = insets,
                    navigation = { HeaderTextAction("Cancel", {}) }, actions = { HeaderTextAction("Reset", {}) },
                )
            }
        }
        VariantGroup("Floating") {
            Example("Collapsed", inset = false) {
                // The gray stands in for the map or photo below a floating header.
                Column(
                    Modifier.fillMaxWidth().background(BaseTheme.colors.backgroundTertiary).padding(vertical = 16.dp),
                    Arrangement.spacedBy(16.dp),
                ) {
                    FloatingHeader(
                        windowInsets = insets, navigation = { FloatingHeaderButton(BaseIcons.Rounded.Arrow_back, "Back", {}) },
                        actions = { FloatingHeaderButton(BaseIcons.Rounded.Share, "Share trip", {}) },
                    )
                    FloatingHeader(
                        windowInsets = insets, navigation = { FloatingHeaderButton(BaseIcons.Rounded.Arrow_back, "Back", {}) },
                        actions = { FloatingHeaderTextAction("Help", {}) },
                    )
                    FloatingHeader(
                        windowInsets = insets, navigation = { FloatingHeaderTextAction("Cancel", {}) },
                        actions = { FloatingHeaderTextAction("Help", {}) },
                    )
                }
            }
        }
    },
    Demo("Bottom navigation", GROUP) {
        VariantGroup("Narrow") {
            Example("Badge", inset = false) {
                // Circle selected and dot unselected, then the other way round.
                BottomBar(badgedDestinations, 3)
                BottomBar(badgedDestinations, 2)
            }
            Example("Selected index", inset = false) { destinations.indices.forEach { BottomBar(destinations, it) } }
        }
        VariantGroup("Wide") {
            // The bar puts the labels beside the icons from 600 wide. Here it gets that width, and the row scrolls sideways.
            Example("Badge", inset = false) { Wide { BottomBar(badgedDestinations, 3); BottomBar(badgedDestinations, 2) } }
            Example("Selected index", inset = false) { Wide { destinations.indices.forEach { BottomBar(destinations, it) } } }
        }
    },
    Demo("Tabs", GROUP) {
        var extra by remember { mutableStateOf(0) }
        VariantGroup("Fixed width") {
            Example("Selected index", inset = false) { transportTabs.indices.forEach { TabsAt(transportTabs, it) } }
        }
        VariantGroup("Intrinsic width") {
            Example("Selected index", inset = false) { menuTabs.indices.forEach { TabsAt(menuTabs, it) } }
        }
        Example("Over pages", inset = false) {
            // As Telegram's tabs over its pages: the line follows the finger, a tap moves the pages.
            val pager = rememberPagerState { transportTabs.size }
            val scope = rememberCoroutineScope()
            Tabs(transportTabs, pager.currentPage, { scope.launch { pager.animateScrollToPage(it) } }, pageOffset = { pager.currentPageOffsetFraction })
            HorizontalPager(pager, Modifier.fillMaxWidth().height(120.dp)) { n ->
                Box(Modifier.fillMaxSize().background(if (n % 2 == 0) BaseTheme.colors.backgroundSecondary else BaseTheme.colors.backgroundTertiary), Alignment.Center) {
                    Text(transportTabs[n].label, color = BaseTheme.colors.contentPrimary)
                }
            }
        }
        Example("Badge and disabled", inset = false) {
            Tabs(
                listOf(Tab("Search", BaseIcons.Rounded.Search), Tab("Inbox", badge = { NotificationBadge(3) }), Tab("Off", enabled = false)), extra, { extra = it },
            )
        }
    },
    Demo("Floating navigation", GROUP) {
        Example("Telegram's main tabs", inset = false) { FloatingTabsScreen() }
    },
    Demo("Page control", GROUP) {
        var page by remember { mutableStateOf(3) }
        // At least 8 around the dots, as Base asks, and more at the sides, so that the rows of two variants do not run together.
        val spaceAround = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
        VariantGroup("Enabled") {
            (2..10).forEach { count ->
                Example("$count pages") {
                    Flow { positions(count).forEach { Variant("Page ${it + 1}") { PageControl(count, it, Modifier.padding(spaceAround)) } } }
                }
            }
        }
        VariantGroup("Pressed") {
            listOf(5, 10).forEach { count ->
                Example("$count pages") {
                    Flow {
                        positions(count).forEach {
                            Variant("Page ${it + 1}") { PageControl(count, it, Modifier.padding(spaceAround), interactionSource = rememberHeld(Held.Pressed)) }
                        }
                    }
                }
            }
        }
        VariantGroup("Disabled") {
            listOf(5, 10).forEach { count ->
                Example("$count pages") {
                    Flow { positions(count).forEach { Variant("Page ${it + 1}") { PageControl(count, it, Modifier.padding(spaceAround), enabled = false) } } }
                }
            }
        }
        Example("Follows a swipe") {
            // The dots move with the finger: pageOffset is read while drawing.
            val pager = rememberPagerState { 5 }
            HorizontalPager(pager, Modifier.fillMaxWidth().height(120.dp)) { n ->
                Box(Modifier.fillMaxSize().background(if (n % 2 == 0) BaseTheme.colors.backgroundSecondary else BaseTheme.colors.backgroundTertiary), Alignment.Center) {
                    Text("Page ${n + 1}", color = BaseTheme.colors.contentPrimary)
                }
            }
            PageControl(5, pager.currentPage, pageOffset = { pager.currentPageOffsetFraction })
        }
        Example("Pill and colors") {
            PageControl(5, page % 5, onPageChange = { page = it })
            PageControl(12, page, container = true)
            Row(Modifier.background(BaseTheme.colors.backgroundAlwaysDark).padding(16.dp)) { PageControl(5, 2, color = PageControlColor.AlwaysDark) }
            Button("Next", { page = (page + 1) % 12 }, kind = ButtonKind.Secondary)
        }
    },
    Demo("Pagination and breadcrumbs", GROUP) {
        VariantGroup("Numbered") {
            Example("Size") { PaginationSize.entries.forEach { size -> Variant(size.name) { NumberedAt(2, 5, size) } } }
            Example("2 pages") { NumberedAt(1, 2); NumberedAt(2, 2) }
            Example("5 pages") { NumberedAt(1, 5); NumberedAt(3, 5); NumberedAt(5, 5) }
            Example("9 pages") { NumberedAt(1, 9); NumberedAt(5, 9); NumberedAt(9, 9) }
            Example("Disabled") { Pagination(3, 5, {}, enabled = false) }
            // From 528 wide the numbered form shows nine cells. Here it gets a tablet's width, and the row scrolls sideways.
            Example("Wide", inset = false) { Wide { NumberedAt(5, 9) } }
        }
        VariantGroup("Overflow") {
            Example("Size") { PaginationSize.entries.forEach { size -> Variant(size.name) { OverflowAt(38, 77, size) } } }
            Example("10+ pages") { OverflowAt(1, 77); OverflowAt(38, 77); OverflowAt(77, 77) }
            Example("Disabled") { CompactPagination(38, 77, {}, enabled = false) }
        }
        VariantGroup("Breadcrumbs") {
            Example {
                val trail = listOf("Help", "Riders", "Trips", "Past trips", "Trip on May 12", "Fare", "Fare review", "Tolls")
                Breadcrumbs(trail.map { Breadcrumb(it, {}) } + Breadcrumb("Report a toll"))
            }
            Example("Elements") { Breadcrumbs(listOf(Breadcrumb("Help", {}), Breadcrumb("Trips", {}), Breadcrumb("Lost item"))) }
        }
    },
    Demo("Side navigation and tree", GROUP) {
        var open by remember { mutableStateOf(setOf("food")) }
        // Each level: unselected, selected, disabled, in Figma's layouts. First-level entries have their icon, as in Figma.
        VariantGroup("Expanded") {
            Example("Level 1", inset = false) {
                Variant("Simple") { SideNavigationAt(firstLevel(), "trips") }
                Variant("Label trailing") { SideNavigationAt(firstLevel(counts = listOf("3", "12", "2")), "trips") }
                // Figma draws a chevron, for groups that open and close. The library keeps every group open, so the catalog
                // shows an icon for pages that open outside the app.
                Variant("Icon trailing") {
                    SideNavigationAt(
                        listOf(
                            SideNavigationItem("help", "Help center", icon = BaseIcons.Rounded.Help, trailingIcon = BaseIcons.Rounded.Open_in_new),
                            SideNavigationItem("safety", "Safety", icon = BaseIcons.Rounded.Health_and_safety, trailingIcon = BaseIcons.Rounded.Open_in_new),
                            SideNavigationItem("rules", "Guidelines", false, icon = BaseIcons.Rounded.Gavel, trailingIcon = BaseIcons.Rounded.Open_in_new),
                        ),
                        "safety",
                    )
                }
            }
            Example("Level 2", inset = false) {
                Variant("Simple") {
                    val children = listOf(
                        SideNavigationItem("profile", "Profile"), SideNavigationItem("payment", "Payment"),
                        SideNavigationItem("integrations", "Integrations", enabled = false),
                    )
                    SideNavigationAt(listOf(SideNavigationItem("settings", "Settings", children = children, icon = BaseIcons.Rounded.Settings)), "payment")
                }
                Variant("Label trailing") {
                    val children = listOf(
                        SideNavigationItem("people", "People", trailingText = "24"), SideNavigationItem("groups", "Groups", trailingText = "3"),
                        SideNavigationItem("invites", "Invites", enabled = false, trailingText = "5"),
                    )
                    SideNavigationAt(listOf(SideNavigationItem("members", "Members", children = children, icon = BaseIcons.Rounded.Group)), "groups")
                }
                Variant("Icon trailing") {
                    val children = listOf("docs" to "Developer docs", "status" to "API status", "notes" to "Release notes").mapIndexed { index, (id, title) ->
                        SideNavigationItem(id, title, enabled = index < 2, trailingIcon = BaseIcons.Rounded.Open_in_new)
                    }
                    SideNavigationAt(
                        listOf(SideNavigationItem("developers", "Developers", children = children, icon = BaseIcons.Rounded.Integration_instructions)),
                        "status",
                    )
                }
            }
            Example("Level 3", inset = false) {
                listOf("Simple" to null, "Label trailing" to listOf("4", "2", "1")).forEach { (layout, counts) ->
                    Variant(layout) {
                        val children = listOf("rides" to "Rides", "meals" to "Meals", "travel" to "Travel").mapIndexed { index, (id, title) ->
                            SideNavigationItem(id, title, enabled = index < 2, trailingText = counts?.get(index))
                        }
                        val policies = SideNavigationItem("policies", "Policies", children = children)
                        SideNavigationAt(listOf(SideNavigationItem("company", "Company", children = listOf(policies), icon = BaseIcons.Rounded.Corporate_fare)), "meals")
                    }
                }
            }
        }
        VariantGroup("Collapsed") {
            Example("Icon only", inset = false) { SideNavigationAt(firstLevel(), "trips", collapsed = true) }
        }
        Example("Tree view", inset = false) {
            TreeView(
                listOf(TreeNode("food", "Food", listOf(TreeNode("pizza", "Pizza"), TreeNode("sushi", "Sushi"))), TreeNode("shop", "Shops")),
                open, { open = if (it.id in open) open - it.id else open + it.id }, indentGuides = true,
            )
        }
    },
    Demo("Menu", GROUP) {
        // One menu at a time: the name of the open one.
        var open by remember { mutableStateOf<String?>(null) }
        val show: (String?) -> Unit = { open = it }
        var cuisine by remember { mutableStateOf("") }
        var city by remember { mutableStateOf("") }
        var ride by remember { mutableStateOf("Comfort") }
        var wifi by remember { mutableStateOf(false) }
        var seat by remember { mutableStateOf(true) }
        var luggage by remember { mutableStateOf(true) }
        var pet by remember { mutableStateOf(false) }
        var quiet by remember { mutableStateOf(true) }
        var place by remember { mutableStateOf("") }
        var extras by remember { mutableStateOf(setOf("Wi-Fi")) }
        var traffic by remember { mutableStateOf(true) }
        var layers by remember { mutableStateOf(listOf("Traffic", "Transit", "Bike lanes", "Satellite")) }
        var shownLayers by remember { mutableStateOf(setOf("Traffic", "Bike lanes")) }
        VariantGroup("Prefabs") {
            Example("Class") {
                Flow {
                    MenuButton("List", open, show) { sortOptions.forEach { Item(it, {}) } }
                    MenuButton("Grouped list", open, show) {
                        Header("Saved places")
                        Item("Home", {})
                        Item("Work", {})
                        Header("Recent")
                        Item("San Francisco International Airport", {})
                        Item("Ferry Building", {})
                        Item("Oracle Park", {})
                    }
                    MenuButton("Profile list", open, show) {
                        riders.forEach { (name, hue) ->
                            Item(name, {}, leading = { Avatar(name, size = AvatarSize.Small, color = hue, contentDescription = null) })
                        }
                    }
                    MenuButton(
                        "No results", open, show, onOpen = { cuisine = "Ethiopian" },
                        header = { SearchField(cuisine, { cuisine = it }, placeholder = "Search cuisines", size = FieldSize.Large) },
                    ) {
                        val shown = cuisines.filter { it.contains(cuisine.trim(), ignoreCase = true) }
                        shown.forEach { Item(it, {}) }
                        if (shown.isEmpty()) NoResults("No results found", text = "Try another cuisine or check the spelling.")
                    }
                }
            }
            // Figma's sizes of the menu and its items: search, header, paragraph, options with an icon, a checkbox and a
            // chevron, and a divider.
            Example("Size") {
                Flow {
                    listOf("Small" to FieldSize.Small, "Medium" to FieldSize.Medium, "Large" to FieldSize.Large).forEach { (name, size) ->
                        MenuButton(
                            name, open, show, onOpen = { place = "" }, size = size,
                            header = { SearchField(place, { place = it }, placeholder = "Search places", size = size) },
                        ) {
                            Header("Pickup")
                            Paragraph("Your driver sees it before the trip.")
                            Item("Current location", {}, leading = { Icon(BaseIcons.Rounded.Home, null) })
                            Item("Saved places", {}, submenu = true)
                            Item("Wi-Fi", { wifi = !wifi }, checked = wifi)
                            Divider()
                            Item("Set on map", {})
                        }
                    }
                }
            }
        }
        VariantGroup("Menu item") {
            Example("Controls") {
                Flow {
                    MenuButton("Controls", open, show) {
                        Item("Wi-Fi", { wifi = !wifi }, checked = wifi)
                        Item("Child seat", { seat = !seat }, checked = seat)
                        Item("Vehicle size", {}, submenu = true)
                    }
                    // Unchecked, indeterminate and checked: the first option checks or clears the others.
                    MenuButton("Checkbox", open, show) {
                        val all = listOf("Wi-Fi", "Phone charger")
                        Item(
                            "All extras",
                            { extras = if (extras.size == all.size) emptySet() else all.toSet() },
                            checked = extras.size == all.size,
                            indeterminate = extras.isNotEmpty() && extras.size < all.size,
                        )
                        all.forEach { name -> Item(name, { extras = if (name in extras) extras - name else extras + name }, checked = name in extras) }
                    }
                    MenuButton("Switch", open, show) {
                        Item("Show traffic", { traffic = !traffic }, checked = traffic, switch = true)
                        Item("Show transit", {}, checked = false, switch = true)
                    }
                }
            }
            Example("Options") {
                Flow {
                    // Enabled, active, disabled.
                    MenuButton("Standard", open, show) {
                        listOf("UberX", "Comfort").forEach { Item(it, { ride = it }, selected = ride == it) }
                        Item("Black", {}, enabled = false)
                    }
                    MenuButton("Group", open, show) {
                        Item("Wallet", {}, submenu = true)
                        Item("Promotions", {}, selected = true, submenu = true)
                        Item("Business profile", {}, enabled = false, submenu = true)
                    }
                    // Drag the grabber, or use the actions of a screen reader, to put the layers in order.
                    MenuButton("Grabber", open, show) {
                        DraggableItems(
                            items = layers,
                            onMove = { from, to -> layers = layers.toMutableList().apply { add(to, removeAt(from)) } },
                            key = { it },
                        ) { name ->
                            Item(
                                name,
                                { shownLayers = if (name in shownLayers) shownLayers - name else shownLayers + name },
                                checked = name in shownLayers,
                                switch = true,
                                enabled = name != "Satellite",
                            )
                        }
                    }
                }
            }
            Example("Class") {
                Flow {
                    MenuButton("Header", open, show) {
                        Header("Pickup")
                        Item("Current location", {})
                        Item("Set on map", {})
                    }
                    MenuButton(
                        "Search", open, show, onOpen = { city = "" },
                        header = { SearchField(city, { city = it }, placeholder = "Search cities", size = FieldSize.Large) },
                    ) {
                        val shown = cities.filter { it.contains(city.trim(), ignoreCase = true) }
                        shown.forEach { Item(it, {}) }
                        if (shown.isEmpty()) NoResults("No city with this name")
                    }
                    MenuButton("Paragraph", open, show) {
                        Header("Ride preferences")
                        Paragraph("Your driver sees these before pickup.")
                        Item("Help with luggage", { luggage = !luggage }, checked = luggage)
                        Item("Pet friendly", { pet = !pet }, checked = pet)
                    }
                    MenuButton("Divider", open, show) {
                        Item("Share trip status", {})
                        Item("Edit pickup", {})
                        Divider()
                        Item("Get help", {})
                    }
                }
            }
        }
        Example("Icon, description and destructive") {
            MenuButton("Options", open, show) {
                Header("Trip")
                Item("Share status", {}, leading = { Icon(BaseIcons.Rounded.Upload, null) })
                Item("Edit", {}, description = "Change the destination", trailingText = "2 stops")
                Item("More", {}, submenu = true)
                Item("Quiet ride", { quiet = !quiet }, checked = quiet)
                Divider()
                Item("Not available", {}, enabled = false)
                Item("Cancel", {}, destructive = true)
            }
        }
    },
)

/** Pages to show for a page control: all of up to 3, else the first, the middle and the last. */
private fun positions(count: Int): List<Int> = if (count <= 3) (0 until count).toList() else listOf(0, (count - 1) / 2, count - 1)

/** Gives its content the width of a tablet, in a row that scrolls sideways on a phone. */
@Composable
private fun Wide(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
        Column(Modifier.width(WIDE), Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
private fun BottomBar(items: List<BottomNavigationItem>, initial: Int) {
    var tab by remember { mutableStateOf(initial) }
    BottomNavigation(items, tab, { tab = it }, windowInsets = WindowInsets(0))
}

@Composable
private fun TabsAt(tabs: List<Tab>, initial: Int) {
    var tab by remember { mutableStateOf(initial) }
    Tabs(tabs, tab, { tab = it })
}

/** Dashboard, Trips and a disabled Invoices, with their icons and, given [counts], a count at the end of each. */
private fun firstLevel(counts: List<String>? = null): List<SideNavigationItem> = listOf(
    SideNavigationItem("dashboard", "Dashboard", icon = BaseIcons.Rounded.Dashboard, trailingText = counts?.get(0)),
    SideNavigationItem("trips", "Trips", icon = BaseIcons.Rounded.Directions_car, trailingText = counts?.get(1)),
    SideNavigationItem("invoices", "Invoices", enabled = false, icon = BaseIcons.Rounded.Receipt_long, trailingText = counts?.get(2)),
)

@Composable
private fun SideNavigationAt(items: List<SideNavigationItem>, initial: String, collapsed: Boolean = false) {
    var section by remember { mutableStateOf(initial) }
    SideNavigation(items, section, { section = it.id }, collapsed = collapsed)
}

@Composable
private fun NumberedAt(initial: Int, count: Int, size: PaginationSize = PaginationSize.Small) {
    var page by remember { mutableStateOf(initial) }
    Pagination(page, count, { page = it }, size = size)
}

@Composable
private fun OverflowAt(initial: Int, count: Int, size: PaginationSize = PaginationSize.Small) {
    var page by remember { mutableStateOf(initial) }
    CompactPagination(page, count, { page = it }, size = size)
}

/** A button that opens its menu. [open] is the name of the open menu of the page, so that only one is open at a time. */
@Composable
private fun MenuButton(
    name: String,
    open: String?,
    onOpenChange: (String?) -> Unit,
    onOpen: () -> Unit = {},
    header: (@Composable () -> Unit)? = null,
    size: FieldSize = FieldSize.Large,
    content: @Composable MenuScope.() -> Unit,
) {
    Menu(
        expanded = open == name,
        onDismissRequest = { onOpenChange(null) },
        anchor = {
            Button(name, {
                onOpen()
                onOpenChange(name)
            }, kind = ButtonKind.Secondary)
        },
        header = header,
        size = size,
        content = content,
    )
}

/**
 * The floating tabs over a list, as Telegram's main screen:
 * - tap a tab, or tap the open one again to scroll its list to the top;
 * - press and hold the bar, then slide across the tabs;
 * - hold Chats for its own menu; Inbox has a count, Account an error count. "Add one" changes the count.
 */
@Composable
private fun FloatingTabsScreen() {
    var tab by remember { mutableStateOf(0) }
    var unread by remember { mutableStateOf(3) }
    var menu by remember { mutableStateOf(0) }
    val lists = remember { List(4) { LazyListState() } }
    val scope = rememberCoroutineScope()
    val items = listOf(
        FloatingNavigationItem("Chats", BaseIcons.Rounded.Home, BaseIcons.RoundedFilled.Home, onLongClick = { menu++ }),
        FloatingNavigationItem("Inbox", BaseIcons.Rounded.Search, BaseIcons.RoundedFilled.Search, counter = if (unread > 0) "$unread" else null, counterDescription = "$unread new"),
        FloatingNavigationItem("Baskets", BaseIcons.Rounded.Shopping_cart, BaseIcons.RoundedFilled.Shopping_cart),
        FloatingNavigationItem("Account", BaseIcons.Rounded.Person, BaseIcons.RoundedFilled.Person, counter = "!", counterError = true, counterDescription = "needs attention"),
    )
    Box(Modifier.fillMaxWidth().height(520.dp).background(BaseTheme.colors.backgroundSecondary)) {
        // The pages slide as Telegram's main tabs when a tab is tapped; no finger swipes between them. They stay built: the
        // count under the buttons stays at 1 however often you switch.
        val pager = rememberFloatingTabsPagerState()
        val builds = remember { IntArray(items.size) }
        FloatingTabsPager(tab, { tab = it }, items.size, Modifier.fillMaxSize(), pager) { page ->
            val built = remember { ++builds[page] }
            LazyColumn(state = lists[page], modifier = Modifier.fillMaxSize().background(BaseTheme.colors.backgroundSecondary)) {
                item {
                    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button("Add one", { unread++ }, kind = ButtonKind.Secondary)
                        Button("Clear", { unread = 0 }, kind = ButtonKind.Tertiary)
                    }
                    Text("Page built $built ${if (built == 1) "time" else "times"}", Modifier.padding(horizontal = 16.dp), color = BaseTheme.colors.contentSecondary)
                    if (menu > 0) Text("Chats menu opened $menu times", Modifier.padding(horizontal = 16.dp), color = BaseTheme.colors.contentSecondary)
                }
                items(40) { n -> ListItem("${items[page].label} ${n + 1}") }
            }
        }
        FloatingNavigation(
            items, tab, { tab = it },
            Modifier.align(Alignment.BottomCenter),
            onReselect = { scope.launch { lists[it].animateScrollToItem(0) } },
            windowInsets = WindowInsets(0),
            pagePosition = pager::position,
            fadeColor = BaseTheme.colors.backgroundSecondary,
        )
    }
}
