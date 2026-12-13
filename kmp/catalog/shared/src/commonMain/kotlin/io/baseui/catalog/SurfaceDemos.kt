package io.baseui.catalog

import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Arrow_back
import com.composables.icons.materialsymbols.rounded.Calendar_today
import com.composables.icons.materialsymbols.rounded.Close
import com.composables.icons.materialsymbols.rounded.Restaurant
import io.baseui.components.*
import io.baseui.foundation.*
import io.baseui.theme.*
import kotlinx.datetime.*

private const val GROUP = "Surfaces"

/** The layouts of a card in the Figma file. Its media top holds a photo, media middle a video and media bottom a carousel. */
private enum class CardLayout(val title: String) {
    Simple("Simple"),
    MediaTop("Media top"),
    MediaMiddle("Media middle"),
    MediaBottom("Media bottom"),
    ArtworkBackground("Artwork background"),
}

private enum class SheetHeaderLayout(val title: String) { TitleOnly("Title only"), HintOnly("Hint only"), TitleAndDescription("Title + description") }

private enum class SheetHeaderState(val title: String) { Default("Default"), Defined("Defined progress"), Indefinite("Indefinite progress") }

/** One of the 36 sheet headers of the Figma file. */
private data class SheetHeaderVariant(
    val layout: SheetHeaderLayout = SheetHeaderLayout.TitleOnly,
    val draggable: Boolean = false,
    val state: SheetHeaderState = SheetHeaderState.Default,
    val buttons: Boolean = false,
)

private enum class ModalArtwork(val title: String) { None("Artwork none"), Top("Artwork top"), Trailing("Artwork trailing") }

internal val surfaceDemos = listOf(
    Demo("Card", GROUP) {
        // Figma shows each layout as an isolated card and as a card of a feed, both also loading. The loading look is
        // the same in every layout, so it is shown once.
        CardLayout.entries.forEach { layout ->
            VariantGroup(layout.title) {
                Example("Isolated") { LayoutCard(layout) }
                if (layout == CardLayout.Simple) Example("Isolated, loading") { LoadingCard() }
                Example("Feed", inset = false) { FeedCard { LayoutCard(layout, feed = true) } }
                if (layout == CardLayout.Simple) Example("Feed, loading", inset = false) { FeedCard { LoadingCard(feed = true) } }
            }
        }
        VariantGroup("Line items") {
            Example("Eyebrow, heading, currency, paragraph, progress bar") {
                Card {
                    CardHeader("Weekly earnings", eyebrow = "This week", eyebrowIcon = MaterialSymbols.Rounded.Calendar_today)
                    CardBody {
                        CardAmount("$1,234.50")
                        Text("6 more trips to reach your goal", Modifier.padding(top = 12.dp))
                        ProgressBar(
                            0.7f, Modifier.padding(top = 12.dp), size = ProgressBarSize.Large,
                            label = "14 of 20 trips", labelAlign = TextAlign.Start,
                        )
                    }
                }
            }
            Example("Compact lists") {
                Card {
                    CardHeader("Your order", description = "Taqueria Lupita")
                    Spacer(Modifier.height(8.dp))
                    val items = listOf("Burrito bowl" to "$11.50", "Chips and salsa" to "$4.25", "Horchata" to "$3.80")
                    items.forEachIndexed { index, (name, price) ->
                        ListItem(
                            name, size = ListItemSize.Compact, divider = index < items.lastIndex,
                            leading = { Icon(MaterialSymbols.Rounded.Restaurant, null) }, trailing = { ListItemTrailingText(price) },
                        )
                    }
                }
            }
            Example("Tags") {
                Card {
                    CardHeader("Popular near you")
                    CardBody { Flow { listOf("Tacos", "Vegan", "Under 30 min", "Free delivery").forEach { Tag(it) } } }
                }
            }
            Example("Loading") {
                PlaceholderGroup {
                    Card {
                        Column(Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp), Arrangement.spacedBy(12.dp)) {
                            Placeholder(Modifier.fillMaxWidth(0.3f).height(16.dp))
                            Placeholder(Modifier.fillMaxWidth(0.6f).height(24.dp))
                            TextPlaceholder()
                        }
                    }
                }
            }
        }
        VariantGroup("Button items") {
            val title = "Ride pass"
            val description = "Save on every ride this month"
            Example("Left") { Card(onClick = {}) { CardHeader(title, description = description); CardActions { CardButton("Get pass") } } }
            Example("Center") {
                Card(onClick = {}) {
                    CardHeader(title, description = description)
                    CardActions { Spacer(Modifier.weight(1f)); CardButton("Get pass"); Spacer(Modifier.weight(1f)) }
                }
            }
            // Across the card the button is rectangular, and the card itself takes no tap.
            Example("Full width") {
                Card { CardHeader(title, description = description); CardActions { Button("Get pass", {}, Modifier.fillMaxWidth()) } }
            }
            Example("Loading") { PlaceholderGroup { Card { CardActions { Placeholder(Modifier.size(120.dp, 48.dp)) } } } }
        }
        // Figma shows a photo, an illustration, a video and a carousel in each. Without pictures, photo and illustration
        // look alike here. Loading looks the same in all four, so it is shown once.
        listOf(
            Triple("Artwork bleed / large", false, CardMediaSize.Large),
            Triple("Artwork inset / large", true, CardMediaSize.Large),
            Triple("Artwork bleed / small", false, CardMediaSize.Small),
            Triple("Artwork inset / small", true, CardMediaSize.Small),
        ).forEachIndexed { index, (title, inset, size) ->
            VariantGroup(title) {
                Example(if (index == 0) "Enabled" else null) {
                    Card(bottomPadding = inset) { CardMedia(size = size, inset = inset) { Artwork() } }
                }
                Example("Video") {
                    Card(bottomPadding = inset) { CardVideo(onPlay = {}, playLabel = "Play video", size = size, inset = inset) { Artwork() } }
                }
                // Bleed and inset carousels are the same in Figma: the items keep 16 from the edges.
                Example("Carousel") { Card(bottomPadding = false) { CarouselMedia(size) } }
                if (index == 0) {
                    Example("Loading") {
                        PlaceholderGroup { Card(bottomPadding = false) { CardMedia(size = size) { Placeholder(shape = RectangleShape) } } }
                    }
                }
            }
        }
        VariantGroup("Artwork inset / logo") {
            Example {
                Card { CardHeader("Free delivery on your next order", logo = { Artwork(Modifier.width(96.dp).fillMaxHeight()) }) }
            }
        }
        // Parts that the Figma file does not show.
        VariantGroup("More") {
            Example {
                Card(onClick = {}) {
                    CardHeader("Tappable card", description = "The whole card opens the details", trailing = { ListItemChevron() })
                    CardActions { CardButton("Open") }
                }
                var shown by remember { mutableStateOf(true) }
                if (shown) Card { CardHeader("Can be closed", onDismiss = { shown = false }) }
                var chosen by remember { mutableStateOf(0) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Monthly", "Yearly").forEachIndexed { index, title ->
                        Card(Modifier.weight(1f), onClick = { chosen = index }, selected = chosen == index) { CardHeader(title) }
                    }
                }
            }
        }
    },
    Demo("Sheet", GROUP) {
        var simple by remember { mutableStateOf(false) }
        var tall by remember { mutableStateOf(false) }
        // The iOS UI tests open these two right away, so they stay at the top.
        Example {
            Flow {
                Button("Content height", { simple = true })
                Button("With detents", { tall = true }, kind = ButtonKind.Secondary)
            }
        }
        // One sheet serves every header variant, so that only one is open at a time.
        var header by remember { mutableStateOf(SheetHeaderVariant()) }
        var headerOpen by remember { mutableStateOf(false) }
        listOf(true, false).forEach { draggable ->
            VariantGroup(if (draggable) "Sheet header Draggable" else "Sheet header Fixed") {
                listOf(false, true).forEach { buttons ->
                    SheetHeaderLayout.entries.forEach { layout ->
                        Example(if (buttons) "${layout.title}, with buttons" else layout.title) {
                            Flow {
                                SheetHeaderState.entries.forEach { state ->
                                    Button(state.title, {
                                        header = SheetHeaderVariant(layout, draggable, state, buttons)
                                        headerOpen = true
                                    })
                                }
                            }
                        }
                    }
                }
            }
        }
        var artwork by remember { mutableStateOf(ModalArtwork.None) }
        var modalOpen by remember { mutableStateOf(false) }
        VariantGroup("Modal sheet") {
            Example("Layout") {
                Flow {
                    ModalArtwork.entries.forEach {
                        Button(it.title, {
                            artwork = it
                            modalOpen = true
                        })
                    }
                }
            }
        }
        Sheet(
            simple, { simple = false }, title = "Payment", description = "Choose how to pay",
            leadingAction = { SheetAction("Cancel", { simple = false }) },
            dock = { ButtonDock { Button("Done", { simple = false }, Modifier.fillMaxWidth(), size = ButtonSize.Large, kind = ButtonKind.Primary) } },
        ) { listOf("Visa ••••4242", "Cash").forEach { ListItem(it, onClick = {}) } }
        Sheet(
            tall, { tall = false }, state = rememberSheetState(SheetDetent.Middle), detents = setOf(SheetDetent.Middle, SheetDetent.Top), title = "Stops",
        ) { repeat(30) { ListItem("Stop ${it + 1}") } }
        HeaderSheet(header, headerOpen) { headerOpen = false }
        ArtworkSheet(artwork, modalOpen) { modalOpen = false }
    },
    Demo("Sheet over a map", GROUP, scrolls = false) {
        var taps by remember { mutableStateOf(0) }
        val nearby = rememberSheetState(SheetDetent.Collapsed)
        val scope = rememberCoroutineScope()
        // Moving the map lowers the sheet, as Telegram's location sheet does.
        Box(
            Modifier
                .fillMaxSize()
                .background(BaseTheme.colors.backgroundTertiary)
                .pointerInput(Unit) { detectDragGestures(onDragStart = { scope.launch { nearby.lower() } }) { _, _ -> } },
        ) {
            Button("Map button", { taps++ }, Modifier.padding(16.dp), kind = ButtonKind.Secondary)
            Text("Taps: $taps", Modifier.align(Alignment.TopEnd).padding(16.dp))
            Sheet(
                true, {}, state = nearby, modal = false, dismissible = false, title = "Nearby",
                detents = setOf(SheetDetent.Collapsed, SheetDetent.Middle, SheetDetent.Top),
            ) { repeat(20) { ListItem("Place ${it + 1}", onClick = {}) } }
        }
    },
    Demo("Drawer and full screen modal", GROUP) {
        var drawer by remember { mutableStateOf(false) }
        var modal by remember { mutableStateOf(false) }
        var stacked by remember { mutableStateOf(false) }
        // The platforms of the Figma file (iOS X, iOS, Android) are the phone the catalog runs on. The iOS UI tests tap
        // these buttons by their names.
        VariantGroup("Modal full screen") {
            Example("Stacked sheet") { Button("Stacked modal", { stacked = true }) }
            Example("Immersive") { Button("Modal", { modal = true }, kind = ButtonKind.Secondary) }
        }
        // The side panel of large screens; the Figma file has no frame for it.
        VariantGroup("More") { Example { Button("Drawer", { drawer = true }) } }
        FullScreenModal(stacked, { stacked = false }, "Trip details", stacked = true) { repeat(30) { ListItem("Detail ${it + 1}") } }
        Drawer(drawer, { drawer = false }, Modifier.semantics { paneTitle = "Filters" }) { Heading("Filters") }
        FullScreenModal(
            modal, { modal = false }, "Add a card", stacked = false,
            dock = { ButtonDock { Button("Save", { modal = false }, Modifier.fillMaxWidth(), size = ButtonSize.Large, kind = ButtonKind.Primary) } },
        ) { Column(Modifier.padding(16.dp)) { PaymentCardField("", {}, label = "Card number") } }
    },
)

/** Artwork without a picture, as everywhere in the catalog. */
@Composable
private fun Artwork(modifier: Modifier = Modifier) {
    Box(modifier.background(BaseTheme.colors.backgroundTertiary))
}

/** A card of a feed: as wide as the screen, between thick dividers. */
@Composable
private fun FeedCard(card: @Composable () -> Unit) {
    Divider(size = DividerSize.Module)
    card()
    Divider(size = DividerSize.Module)
}

/** A card of the Figma file in [layout]: heading, paragraph, artwork at the end and a button in the center. */
@Composable
private fun LayoutCard(layout: CardLayout, feed: Boolean = false) {
    if (layout == CardLayout.ArtworkBackground) {
        // Dark artwork behind the whole card, light text, no border.
        Card(
            onClick = {},
            bordered = false,
            shape = if (feed) BaseRadius.none else BaseRadius.large,
            contentColor = BaseTheme.colors.contentOnColor,
            background = { Box(Modifier.background(BaseTheme.colors.backgroundAlwaysDark)) },
        ) {
            CardHeader("Safety toolkit", description = "Share your trip and get help in the app", trailing = { Artwork(Modifier.size(56.dp)) })
            Spacer(Modifier.height(240.dp))
            CardActions { Spacer(Modifier.weight(1f)); CardButton("View toolkit"); Spacer(Modifier.weight(1f)) }
        }
        return
    }
    Card(onClick = {}, bordered = !feed, bottomPadding = layout != CardLayout.MediaBottom) {
        if (layout == CardLayout.MediaTop) CardMedia { Artwork() }
        CardHeader("Safety toolkit", description = "Share your trip and get help in the app", trailing = { Artwork(Modifier.size(56.dp)) })
        // Media keeps 16 to the part above it. The card plays the video, so its button only shows the way.
        if (layout == CardLayout.MediaMiddle) CardVideo(Modifier.padding(top = 16.dp)) { Artwork() }
        CardActions { Spacer(Modifier.weight(1f)); CardButton("View toolkit"); Spacer(Modifier.weight(1f)) }
        // The carousel brings its own 16 above and below.
        if (layout == CardLayout.MediaBottom) CarouselMedia(CardMediaSize.Large)
    }
}

/** Figma's carousel media: small cards with a heading, a line and artwork at the end. Large ones end 16 lower. */
@Composable
private fun CarouselMedia(size: CardMediaSize) {
    val cards = listOf("Safety" to "Share your trip", "Comfort" to "Set the temperature", "Quiet" to "Ask for a quiet ride")
    CardCarousel(cards.size) { index ->
        Card {
            CardHeader(cards[index].first, description = cards[index].second, trailing = { Artwork(Modifier.size(56.dp)) })
            if (size == CardMediaSize.Large) Spacer(Modifier.height(16.dp))
        }
    }
}

/** The loading state of the simple card: each part becomes a placeholder. */
@Composable
private fun LoadingCard(feed: Boolean = false) {
    PlaceholderGroup {
        Card(bordered = !feed) {
            Row(Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp), Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Placeholder(Modifier.fillMaxWidth().height(32.dp))
                    Placeholder(Modifier.fillMaxWidth(0.7f).height(24.dp))
                }
                Placeholder(Modifier.size(56.dp))
            }
            CardActions { Spacer(Modifier.weight(1f)); Placeholder(Modifier.size(120.dp, 48.dp)); Spacer(Modifier.weight(1f)) }
        }
    }
}

/** A sheet with the header of [variant]. Draggable sheets open at the middle and show the grabber by themselves. */
@Composable
private fun HeaderSheet(variant: SheetHeaderVariant, visible: Boolean, onClose: () -> Unit) {
    // A new sheet for each variant: the heights it starts at and can reach differ.
    key(variant) {
        val start = if (variant.draggable) SheetDetent.Middle else SheetDetent.Content
        // A header with a hint only is 48 high and takes small buttons.
        val size = if (variant.layout == SheetHeaderLayout.HintOnly) ButtonSize.Small else ButtonSize.Medium
        Sheet(
            visible, onClose,
            state = rememberSheetState(start),
            detents = if (variant.draggable) setOf(SheetDetent.Middle, SheetDetent.Top) else setOf(start),
            title = "Choose a ride".takeIf { variant.layout != SheetHeaderLayout.HintOnly },
            description = "Prices include taxes and fees".takeIf { variant.layout != SheetHeaderLayout.TitleOnly },
            leadingAction = if (variant.buttons) {
                { IconButton(MaterialSymbols.Rounded.Arrow_back, "Back", onClose, kind = ButtonKind.Tertiary, size = size) }
            } else {
                null
            },
            trailingAction = if (variant.buttons) {
                { IconButton(MaterialSymbols.Rounded.Close, "Close", onClose, kind = ButtonKind.Tertiary, size = size) }
            } else {
                null
            },
            progress = 0.4f.takeIf { variant.state == SheetHeaderState.Defined },
            loading = variant.state == SheetHeaderState.Indefinite,
        ) {
            listOf("UberX" to "$12.40", "Comfort" to "$15.10", "UberXL" to "$19.80", "Black" to "$28.60", "Green" to "$13.20", "Pet" to "$17.90")
                .forEach { (name, price) -> ListItem(name, description = "4 min away", trailing = { ListItemTrailingText(price) }, onClick = onClose) }
        }
    }
}

/** The modal sheet of the Figma file: a title, a paragraph with or without artwork, and a button that closes it. */
@Composable
private fun ArtworkSheet(artwork: ModalArtwork, visible: Boolean, onClose: () -> Unit) {
    Sheet(
        visible, onClose, title = "Share your trip",
        dock = { ButtonDock { Button("Done", onClose, Modifier.fillMaxWidth(), size = ButtonSize.Large, kind = ButtonKind.Primary) } },
    ) {
        if (artwork == ModalArtwork.Top) Artwork(Modifier.fillMaxWidth().height(200.dp))
        Row(Modifier.padding(16.dp), Arrangement.spacedBy(16.dp)) {
            Text(
                "Friends and family can follow your route and see when you arrive",
                Modifier.weight(1f), BaseTheme.colors.contentPrimary, BaseTheme.typography.paragraphMedium,
            )
            if (artwork == ModalArtwork.Trailing) Artwork(Modifier.size(64.dp))
        }
    }
}

internal val foundationDemos = listOf(
    Demo("Typography", "Foundations") {
        val type = BaseTheme.typography
        Example {
            listOf(
                "Display medium" to type.displayMedium, "Display small" to type.displaySmall, "Heading large" to type.headingLarge,
                "Heading medium" to type.headingMedium, "Heading small" to type.headingSmall, "Label large" to type.labelLarge,
                "Label medium" to type.labelMedium, "Label small" to type.labelSmall, "Paragraph large" to type.paragraphLarge,
                "Paragraph medium" to type.paragraphMedium, "Paragraph small" to type.paragraphSmall,
            ).forEach { (name, style) -> Text(name, style = style, color = BaseTheme.colors.contentPrimary) }
        }
    },
    Demo("Chart colors", "Foundations") {
        @Composable
        fun Swatches(title: String, colors: List<Color>) = Example(title) {
            Row(Modifier.fillMaxWidth().height(40.dp)) { colors.forEach { Box(Modifier.weight(1f).fillMaxHeight().background(it)) } }
        }
        Swatches("Series", BaseChartColors.series)
        Swatches("More series", BaseChartColors.moreSeries)
        Swatches("Good and bad", listOf(BaseChartColors.positive, BaseChartColors.negative))
        Swatches("One hue", BaseChartColors.blue[5])
        Swatches("Several hues", BaseChartColors.navyTurquoiseSunflower[5])
        Swatches("Two directions", BaseChartColors.blueYellow[5])
    },
    Demo("Elevation", "Foundations") {
        Example {
            BaseElevation.entries.forEach {
                Box(
                    Modifier.padding(12.dp).fillMaxWidth().baseShadow(it, BaseRadius.large)
                        .background(BaseTheme.colors.backgroundPrimary, BaseRadius.large).padding(16.dp),
                ) { Text(it.name, color = BaseTheme.colors.contentPrimary) }
            }
        }
    },
)
