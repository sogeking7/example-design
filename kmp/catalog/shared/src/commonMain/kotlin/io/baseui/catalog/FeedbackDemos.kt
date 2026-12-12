package io.baseui.catalog

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Call
import com.composables.icons.materialsymbols.rounded.Chat
import com.composables.icons.materialsymbols.rounded.Chevron_right
import com.composables.icons.materialsymbols.rounded.Refresh
import com.composables.icons.materialsymbols.roundedfilled.Check_circle
import com.composables.icons.materialsymbols.roundedfilled.Directions_car
import com.composables.icons.materialsymbols.roundedfilled.Home
import com.composables.icons.materialsymbols.roundedfilled.Package_2
import com.composables.icons.materialsymbols.roundedfilled.Person
import com.composables.icons.materialsymbols.roundedfilled.Shopping_bag
import com.composables.icons.materialsymbols.roundedfilled.Storefront
import io.baseui.components.*
import io.baseui.foundation.*
import io.baseui.theme.*
import kotlinx.coroutines.launch

private const val GROUP = "Feedback"

/** The styles of banners and system banners in the order of the Figma file, which calls [Status.Information] "Accent". */
private val figmaStyles = listOf(
    Status.Warning to "Warning",
    Status.Negative to "Negative",
    Status.Information to "Accent",
    Status.Positive to "Positive",
)

internal val feedbackDemos = listOf(
    Demo("Banner", GROUP) {
        // Message and button label of each style.
        val texts = mapOf(
            Status.Warning to ("This store closes in 20 minutes" to "Order"),
            Status.Negative to ("Your payment did not go through" to "Retry"),
            Status.Information to ("Delivery is free today" to "Details"),
            Status.Positive to ("Your refund is on its way" to "Track"),
        )
        val artworks = listOf(BannerArtwork.Badge to "badge", BannerArtwork.Icon to "icon", BannerArtwork.None to "none")
        figmaStyles.forEach { (status, style) ->
            val (message, action) = texts.getValue(status)
            VariantGroup(style) {
                BannerHierarchy.entries.forEach { hierarchy ->
                    artworks.forEach { (artwork, name) ->
                        Example("Hierarchy ${hierarchy.name.lowercase()} · Artwork $name") {
                            Banner("Simple", message = message, status = status, hierarchy = hierarchy, artwork = artwork)
                            Banner("Icon button", message = message, status = status, hierarchy = hierarchy, artwork = artwork, onDismiss = {})
                            Banner("Text button", message = message, status = status, hierarchy = hierarchy, artwork = artwork, actionText = action)
                        }
                    }
                }
            }
        }
        Example("Long text") {
            Banner("Prices change", message = "Fares in your city go up on Monday because of the new airport fee that all riders pay", onDismiss = {})
        }
        Example("Button below") {
            Banner("New prices", message = "Fares change on Monday", artwork = BannerArtwork.Badge, actionText = "See what changes", actionBelow = true)
        }
    },
    Demo("System banner", GROUP) {
        var offline by remember { mutableStateOf(true) }
        // The page keeps the status bar free, so the banners leave no room for it. Figma's devices differ only there.
        val insets = WindowInsets(0)
        val texts = mapOf(
            Status.Warning to "Maintenance on Sunday from 1 to 3 AM",
            Status.Negative to "No internet connection",
            Status.Information to "Your support chat is open",
            Status.Positive to "Your order is on its way",
        )
        figmaStyles.forEach { (status, style) ->
            val text = texts.getValue(status)
            VariantGroup(style) {
                listOf(false to "Artwork none", true to "Artwork icon").forEach { (icon, artwork) ->
                    Example("$artwork · Simple", inset = false) { SystemBanner(text, status = status, showIcon = icon, windowInsets = insets) }
                    Example("$artwork · Icon button", inset = false) {
                        SystemBanner(text, status = status, showIcon = icon, onClick = {}, windowInsets = insets)
                    }
                }
            }
        }
        Example("Close button and a linked word", inset = false) {
            SystemBanner(
                "You are offline", visible = offline, onClick = { offline = false }, actionText = "Retry", onDismiss = { offline = false },
                windowInsets = insets,
            )
        }
        Example { Button("Toggle", { offline = !offline }, kind = ButtonKind.Secondary) }
    },
    Demo("Dialog", GROUP) {
        // One dialog at a time.
        var open by remember { mutableStateOf<String?>(null) }
        val close = { open = null }
        VariantGroup("Layout") {
            Example {
                Flow {
                    Button("Artwork none", { open = "none" })
                    Button("Artwork trailing", { open = "trailing" })
                    Button("Artwork top", { open = "top" })
                }
            }
        }
        Example("More") {
            Flow {
                Button("Close button", { open = "cancel" })
                Button("Delete", { open = "delete" }, kind = ButtonKind.DangerPrimary)
                Button("Loading", { open = "loading" }, kind = ButtonKind.Secondary)
            }
        }
        Dialog(
            open == "none", close, "Prices are higher right now", "Got it", close,
            description = "Many people are ordering. Prices go down again when it gets quieter.",
        )
        Dialog(
            open == "top", close, "Meet your driver at the curb", "Got it", close,
            description = "Pickups at this airport are on the departures level, at door 4.",
            artwork = { Box(Modifier.fillMaxWidth().aspectRatio(2f).background(BaseTheme.colors.backgroundTertiary)) },
        )
        Dialog(
            open == "trailing", close, "Keep your phone nearby", "Got it", close,
            description = "Your driver may call when they arrive. Turn up the volume so you hear it.",
            artwork = { Box(Modifier.fillMaxSize().background(BaseTheme.colors.backgroundTertiary)) },
            artworkSize = 72.dp,
            artworkPlacement = DialogArtwork.Trailing,
        )
        Dialog(open == "loading", close, "Saving your card", "Save", {}, dismissText = "Cancel", loading = true)
        Dialog(
            open == "cancel", close, "Cancel your ride?", "Cancel ride", close,
            description = "Your driver is already on the way. You may have to pay a fee.", dismissText = "Keep ride", closeLabel = "Close",
        )
        Dialog(open == "delete", close, "Delete this card?", "Delete", close, dismissText = "Cancel", destructive = true)
    },
    Demo("Snackbar and toast", GROUP, scrolls = false) {
        val snackbars = rememberSnackbarState()
        val toasts = rememberToastState()
        val scope = rememberCoroutineScope()
        // The hosts float over the page, as in an app, so that the page stays still when a message comes or goes.
        // The clip lets them come out from under the header.
        Box(Modifier.fillMaxSize().clipToBounds()) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .windowInsetsPadding(WindowInsets.navigationBars).padding(vertical = 16.dp),
                Arrangement.spacedBy(16.dp),
            ) {
                Example {
                    Flow {
                        Button("Snackbar", { scope.launch { snackbars.show("Message archived", "Undo") } })
                        Button("Toast", { toasts.show("Saved", Status.Positive) }, kind = ButtonKind.Secondary)
                    }
                }
                VariantGroup("1 line") {
                    Example("Leading content none") {
                        Snackbar("Message archived")
                        Snackbar("Message archived", actionText = "Undo")
                    }
                    Example("Leading content icon") {
                        val check = @Composable { Icon(MaterialSymbols.RoundedFilled.Check_circle, null) }
                        Snackbar("Home address saved", leading = check)
                        Snackbar("Home address saved", actionText = "Undo", leading = check)
                    }
                    Example("Leading content progress") {
                        Snackbar("Sending your receipt", loading = true)
                        Snackbar("Sending your receipt", actionText = "Cancel", loading = true)
                    }
                }
                Example("Toast") {
                    Status.entries.forEach { Toast("${it.name} toast", status = it, onClose = {}) }
                }
            }
            Column(Modifier.align(Alignment.TopCenter), horizontalAlignment = Alignment.CenterHorizontally) {
                SnackbarHost(snackbars, windowInsets = WindowInsets(0))
                ToastHost(toasts)
            }
        }
    },
    Demo("Tooltip and popover", GROUP) {
        // One overlay at a time: each button opens its own and closes the one before.
        var open by remember { mutableStateOf<String?>(null) }
        val toggle = { key: String -> open = if (open == key) null else key }
        val closeIf = { key: String -> open = open.takeIf { it != key } }
        // Figma names a tooltip after the edge its pointer is on, the library after the side of the button it opens on.
        val pointers = listOf(
            Triple("Top pointer", PopupSide.Bottom, "Your driver waits here"),
            Triple("Bottom pointer", PopupSide.Top, "Plan a ride up to 30 days ahead"),
            Triple("Left pointer", PopupSide.End, "Add a stop on the way"),
            Triple("Right pointer", PopupSide.Start, "Split the fare here"),
        )
        listOf("Simple", "Icon button").forEach { layout ->
            val closeButton = layout == "Icon button"
            VariantGroup(layout) {
                Example {
                    // A button that opens a tooltip at its end sits at the start of the row, and the other way round.
                    pointers.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            row.forEach { (pointer, side, text) ->
                                val key = "$layout $pointer"
                                Tooltip(
                                    text, open == key, { closeIf(key) }, side = side,
                                    durationMillis = if (closeButton) null else BaseMotion.timing5000.toLong(),
                                    closeLabel = if (closeButton) "Close" else null,
                                ) { Button(pointer, { toggle(key) }, kind = ButtonKind.Secondary) }
                            }
                        }
                    }
                }
            }
        }
        // Not in the Figma file. The title differs from the button: the iOS UI tests tap the first element named "With a chevron".
        Example("With an action") {
            Tooltip(
                "Your friends see where you are", open == "chevron", { closeIf("chevron") }, actionLabel = "Open sharing settings",
                onAction = { closeIf("chevron") }, actionIcon = MaterialSymbols.Rounded.Chevron_right,
            ) { Button("With a chevron", { toggle("chevron") }, kind = ButtonKind.Secondary) }
        }
        Example("Popover") {
            Flow {
                Popover(
                    "Ride with a favorite driver", open == "popover", { closeIf("popover") }, "Next", { closeIf("popover") },
                    description = "Pick someone you have ridden with.", progressText = "1 of 3", secondaryText = "Skip",
                    onSecondaryClick = { closeIf("popover") },
                ) { Button("Popover", { toggle("popover") }, kind = ButtonKind.Secondary) }
                Popover(
                    "New: pay together", open == "spotlight", { closeIf("spotlight") }, "Got it", { closeIf("spotlight") },
                    description = "Split the fare with the people you ride with.", modal = true, closeLabel = "Close",
                ) { Button("Spotlight", { toggle("spotlight") }, kind = ButtonKind.Secondary) }
            }
        }
    },
    Demo("Progress", GROUP) {
        var bullets by remember { mutableIntStateOf(2) }
        var numbered by remember { mutableIntStateOf(2) }
        VariantGroup("Progress bar - Indeterminate") {
            ProgressBarSize.entries.forEach { size ->
                Example(size.name) {
                    ProgressBar(null, size = size, label = "Uploading...")
                    ProgressBar(null, size = size)
                }
            }
        }
        VariantGroup("Progress bar - Determinate") {
            ProgressBarSize.entries.forEach { size ->
                Example(size.name) {
                    ProgressBar(0.65f, size = size, label = "65% complete")
                    ProgressBar(0.65f, size = size)
                }
            }
        }
        VariantGroup("Progress bar - Stepped") {
            listOf(ProgressBarSize.Medium, ProgressBarSize.Large).forEach { size ->
                Example(size.name) {
                    ProgressBar(1 / 5f, size = size, segments = 5, pulseActiveSegment = true, label = "Packing your order")
                    ProgressBar(1 / 5f, size = size, segments = 5, pulseActiveSegment = true)
                }
            }
        }
        VariantGroup("Progress pill - Determinate") {
            Example("Size") {
                Flow {
                    listOf(ProgressCircleSize.Small, ProgressCircleSize.Medium, ProgressCircleSize.Large).forEach {
                        Variant(it.name) { ProgressPill(0.65f, size = it) }
                    }
                }
            }
        }
        VariantGroup("Progress circle") {
            Example("Label outside") { Flow { ProgressCircleSize.entries.forEach { Spinner(size = it, label = "Uploading...") } } }
            Example("Label none") { Flow { ProgressCircleSize.entries.forEach { Variant(it.name) { Spinner(size = it) } } } }
        }
        VariantGroup("Progress - Listed") {
            Example("Bullets", inset = false) { ProgressSteps(listedSteps { bullets = it }, bullets) }
            Example("Numbered", inset = false) {
                ProgressSteps(listedSteps { numbered = it }, numbered, kind = ProgressStepsKind.Numbers)
            }
        }
        VariantGroup("Listed progress elements") {
            Example("Standard · Artwork x small", inset = false) { StepElements() }
            Example("Standard · Artwork small", inset = false) { StepElements(icon = 16.dp) }
            Example("Standard · Artwork medium", inset = false) { StepElements(icon = 24.dp) }
            Example("Standard · Artwork large", inset = false) { StepElements(ProgressStepsKind.Numbers) }
            Example("Compact · Artwork x small", inset = false) { StepElements(size = ProgressStepsSize.Compact) }
            Example("Compact · Artwork small", inset = false) { StepElements(icon = 16.dp, size = ProgressStepsSize.Compact) }
            Example("Compact · Artwork medium", inset = false) { StepElements(icon = 24.dp, size = ProgressStepsSize.Compact) }
        }
        Example("Circle") { Flow { ProgressCircleSize.entries.forEach { Variant(it.name) { ProgressCircle(0.65f, size = it) } } } }
        Example("Countdown") { ProgressBar(0.7f, countdown = true, label = "Offer ends soon") }
        Example("Segments without a pulse") { ProgressBar(0.6f, segments = 4) }
        Example("Steps with a problem", inset = false) {
            ProgressSteps(
                listOf(
                    ProgressStep("Order placed", "6:15 PM"), ProgressStep("Payment failed", "Try another card", error = true),
                    ProgressStep("On the way", trailing = { Text("7:00 PM") }),
                ),
                1,
            )
        }
    },
    Demo("Placeholder and empty state", GROUP) {
        Example("Placeholder") {
            PlaceholderGroup {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Placeholder(Modifier.fillMaxWidth().height(120.dp))
                    TextPlaceholder(lines = 3)
                }
            }
        }
        val action = @Composable { text: String -> Button(text, {}, kind = ButtonKind.Secondary, size = ButtonSize.Small, shape = ButtonShape.Rounded) }
        VariantGroup("Empty state") {
            Example("First time use", inset = false) {
                EmptyState(
                    "Once you take a trip, it shows up here",
                    description = "You will find the route, the price and the receipt of each trip.",
                    // Base's neutral badge: black, with a gray ring.
                    artwork = { StatusBadge(Status.Information, ringColor = BaseTheme.colors.backgroundTertiary) },
                    action = { action("Plan a trip") },
                )
            }
            Example("Success", inset = false) {
                EmptyState(
                    "Your payout is on its way",
                    description = "It usually arrives in 1 to 3 business days.",
                    artwork = { StatusBadge(Status.Positive) },
                    action = { action("See payout details") },
                )
            }
            Example("Warning", inset = false) {
                EmptyState(
                    "Most stores near you are closed",
                    description = "They open again at 8 AM. You can schedule an order for later.",
                    artwork = { StatusBadge(Status.Warning) },
                    action = { action("Schedule an order") },
                )
            }
            Example("Failure", inset = false) {
                EmptyState(
                    "We could not get your trips",
                    description = "Check your connection and try again.",
                    artwork = { StatusBadge(Status.Negative) },
                    action = {
                        Button(
                            "Try again", {}, kind = ButtonKind.Secondary, size = ButtonSize.Small, shape = ButtonShape.Rounded,
                            leading = { Icon(MaterialSymbols.Rounded.Refresh, null) },
                        )
                    },
                )
            }
            Example("Progress", inset = false) {
                EmptyState("Getting your trips...", artwork = { Spinner(size = ProgressCircleSize.XLarge) })
            }
        }
    },
)

/** The steps of Figma's listed progress, each with text and buttons that move the active step. */
private val listed = listOf(
    "Create account" to "Use your work email to sign up.",
    "Verify payment" to "We charge your card only after a trip.",
    "Schedule a ride" to "Pick a time and a pickup spot for your first business trip.",
    "Add employees" to "Invite the people who ride on your account.",
)

private fun listedSteps(onMove: (Int) -> Unit): List<ProgressStep> = listed.mapIndexed { index, (title, detail) ->
    ProgressStep(title) {
        Column {
            Text(detail, style = BaseTheme.typography.paragraphSmall)
            Row(Modifier.padding(top = 8.dp), Arrangement.spacedBy(8.dp)) {
                Button(
                    "Previous", { onMove(index - 1) }, kind = ButtonKind.Secondary, size = ButtonSize.Small, shape = ButtonShape.Rounded,
                    enabled = index > 0,
                )
                Button(
                    "Next", { onMove(index + 1) }, kind = ButtonKind.Secondary, size = ButtonSize.Small, shape = ButtonShape.Rounded,
                    enabled = index < listed.lastIndex,
                )
            }
        }
    }
}

/** One layout of Figma's listed progress elements: its name is the title of the step. */
private class StepLayout(val name: String, val event: String, val trailing: (@Composable () -> Unit)? = null)

private val stepLayouts = listOf(
    StepLayout("Simple", "Order placed"),
    StepLayout("Label trailing", "Store is preparing it") { ListItemTrailingText("6:20 PM", description = "On time") },
    StepLayout("Chevron", "Your courier picked it up") { ListItemChevron() },
    StepLayout("Chevron + label trailing", "On the way") { ListItemTrailingText("6:40 PM", description = "2 min late", chevron = true) },
    StepLayout("Icon buttons", "Your courier is nearby") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconButton(MaterialSymbols.Rounded.Call, "Call", {}, size = ButtonSize.Small)
            IconButton(MaterialSymbols.Rounded.Chat, "Message", {}, size = ButtonSize.Small)
        }
    },
    StepLayout("Text button", "Drop-off at your door") { Button("Edit", {}, size = ButtonSize.Small, shape = ButtonShape.Rounded) },
)

private val stepIcons = listOf(
    MaterialSymbols.RoundedFilled.Shopping_bag,
    MaterialSymbols.RoundedFilled.Storefront,
    MaterialSymbols.RoundedFilled.Package_2,
    MaterialSymbols.RoundedFilled.Directions_car,
    MaterialSymbols.RoundedFilled.Person,
    MaterialSymbols.RoundedFilled.Home,
)

/** The layouts of Figma's compact listed progress elements: one line, without buttons. */
private val compactStepLayouts = listOf(
    StepLayout("Simple", ""),
    StepLayout("Label trailing", "") { ListItemTrailingText("6:20 PM") },
    StepLayout("Chevron", "") { ListItemChevron() },
    StepLayout("Chevron + label trailing", "") { ListItemTrailingText("6:40 PM", chevron = true) },
)

/**
 * All layouts of Figma's listed progress elements with one artwork: dots for x small, numbers for large, and an icon of
 * [icon] for small (16) and medium (24), the sizes Figma draws. Compact rows have the title only.
 */
@Composable
private fun StepElements(kind: ProgressStepsKind = ProgressStepsKind.Dots, icon: Dp? = null, size: ProgressStepsSize = ProgressStepsSize.Standard) {
    val tint = BaseTheme.colors.contentPrimary
    val compact = size == ProgressStepsSize.Compact
    ProgressSteps(
        (if (compact) compactStepLayouts else stepLayouts).mapIndexed { index, layout ->
            ProgressStep(
                layout.name,
                description = if (compact) null else layout.event,
                marker = icon?.let { iconSize -> @Composable { Icon(stepIcons[index], null, size = iconSize, tint = tint) } },
                trailing = layout.trailing,
            )
        },
        current = if (compact) 2 else 3,
        kind = kind,
        size = size,
    )
}
