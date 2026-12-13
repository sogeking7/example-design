package io.baseui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import io.baseui.navigation.LocalNavigationSlide
import androidx.compose.foundation.lazy.rememberLazyListState
import com.composables.icons.materialsymbols.rounded.Notifications_off
import com.composables.icons.materialsymbols.rounded.Notifications
import com.composables.icons.materialsymbols.rounded.Archive
import com.composables.icons.materialsymbols.MaterialSymbols
import kotlinx.coroutines.launch
import io.baseui.components.ListItemTrailingText
import io.baseui.components.ListItemSwipeAction
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import io.baseui.components.*
import io.baseui.navigation.MotionNavHost
import io.baseui.navigation.rememberMotionNavigationState
import io.baseui.theme.*
import kotlinx.coroutines.delay

/**
 * Pages to judge motion on a phone: navigation with the back swipe, a spring to tune, surfaces to open, close and drag,
 * and a long list whose statuses change. Judge them in a Release build, never in a Debug one.
 */
internal val motionLabDemos = listOf(
    Demo("Motion lab", "Foundations") {
        var reduced by remember { mutableStateOf(false) }
        Example("Reduced motion for this page") { Switch(reduced, { reduced = it }, label = "Reduced motion") }
        BaseTheme(reducedMotion = reduced) {
            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                NavigationExample()
                SpringExample()
                SurfacesExample()
            }
        }
    },
    Demo("Order list", "Foundations", scrolls = false) { OrderList() },
    Demo("Swipe rows", "Foundations", scrolls = false) { SwipeRows() },
)

private sealed interface LabScreen {
    data object Orders : LabScreen
    data class Order(val number: Int) : LabScreen
}

/** Push, pop and the back swipe on one progress: open an order, then swipe back slowly and let go halfway. */
@Composable
private fun NavigationExample() {
    val nav = rememberMotionNavigationState<LabScreen>(LabScreen.Orders)
    Example("Navigation: push, pop, back swipe", inset = false) {
        MotionNavHost(nav, Modifier.fillMaxWidth().height(360.dp)) { screen ->
            when (screen) {
                LabScreen.Orders -> Column {
                    // The screen below follows the swipe back, as Telegram's: it grows from 96% as it is uncovered.
                    val slide = LocalNavigationSlide.current
                    Text(
                        "Orders",
                        Modifier.padding(16.dp).graphicsLayer {
                            val p = slide.progress()
                            scaleX = 0.96f + 0.04f * p
                            scaleY = scaleX
                            alpha = 0.5f + 0.5f * p
                        },
                        color = BaseTheme.colors.contentPrimary,
                        style = BaseTheme.typography.headingSmall,
                    )
                    (1..5).forEach { n ->
                        ListItem("Order $n", description = "2 items", trailing = { ListItemChevron() }, onClick = { nav.push(LabScreen.Order(n)) })
                    }
                }
                is LabScreen.Order -> Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
                    Text("Order ${screen.number}", color = BaseTheme.colors.contentPrimary, style = BaseTheme.typography.headingSmall)
                    Text("Swipe back from the edge, or tap below.", color = BaseTheme.colors.contentSecondary, style = BaseTheme.typography.paragraphMedium)
                    Flow {
                        Button("Back", { nav.pop() })
                        Button("Next order", { nav.push(LabScreen.Order(screen.number + 1)) })
                    }
                }
            }
        }
    }
}

/** A spring to tune by feel. Tap the box while it moves: it turns back from where it is. */
@Composable
private fun SpringExample() {
    var stiffness by remember { mutableFloatStateOf(BaseMotionSpecsPublic.SETTLE_STIFFNESS) }
    var damping by remember { mutableFloatStateOf(1f) }
    var right by remember { mutableStateOf(false) }
    val position = remember { Animatable(0f) }
    val reduced = BaseTheme.reducedMotion
    LaunchedEffect(right) {
        val target = if (right) 1f else 0f
        if (reduced) position.snapTo(target) else position.animateTo(target, spring(damping, stiffness))
    }
    Example("Spring") {
        Slider(stiffness, { stiffness = it }, "Stiffness", valueRange = 50f..1500f, label = { "${it.toInt()}" })
        Slider(damping, { damping = it }, "Damping ratio", valueRange = 0.2f..1f, label = { ((it * 100).toInt() / 100f).toString() })
        val travel = with(LocalDensity.current) { 240.dp.toPx() }
        val color = BaseTheme.colors.backgroundInversePrimary
        Box(
            Modifier
                .size(56.dp)
                // The position is read in the layer: the box moves without recomposing.
                .graphicsLayer { translationX = travel * position.value }
                .drawBehind { drawRect(color) }
                .clickable { right = !right },
        )
    }
}

/** Open, close and reopen surfaces fast, and drag them: they should never jump or stay stuck. */
@Composable
private fun SurfacesExample() {
    var sheet by remember { mutableStateOf(false) }
    var drawer by remember { mutableStateOf(false) }
    var dialog by remember { mutableStateOf(false) }
    var dialogText by remember { mutableIntStateOf(1) }
    Example("Surfaces") {
        Flow {
            Button("Sheet", { sheet = true })
            Button("Drawer", { drawer = true })
            Button("Dialog", { dialog = true })
        }
    }
    Sheet(sheet, { sheet = false }, title = "Detents", detents = setOf(SheetDetent.Collapsed, SheetDetent.Middle, SheetDetent.Top)) {
        (1..30).forEach { ListItem("Row $it") }
    }
    Drawer(drawer, { drawer = false }) {
        Text("Drag me toward the edge, or swipe back.", color = BaseTheme.colors.contentPrimary, style = BaseTheme.typography.paragraphMedium)
    }
    Dialog(
        dialog,
        { dialog = false },
        "Change while open",
        "Add a line",
        { dialogText++ },
        dismissText = "Close",
        description = List(dialogText) { "Line ${it + 1}" }.joinToString("\n"),
    )
}

private class OrderRow(val id: Int, val name: String, val items: Int)

/**
 * 300 orders with keys and content types. Only the status dot changes each second: it lives in its own small state and
 * is drawn, so the rows around it never recompose for it.
 */
@Composable
private fun OrderList() {
    val orders = remember { List(300) { OrderRow(it, "Order ${1000 + it}", 1 + it % 5) } }
    val ticks = remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            ticks.intValue++
        }
    }
    val colors = BaseTheme.colors
    val states = remember(colors) { listOf(colors.contentAccent, colors.contentPositive, colors.contentWarning) }
    LazyColumn(Modifier.fillMaxSize()) {
        items(orders, key = { it.id }, contentType = { "order" }) { order ->
            ListItem(
                order.name,
                description = "${order.items} items",
                trailing = {
                    Box(
                        Modifier.size(12.dp).drawBehind {
                            // Read in the draw phase: a tick redraws this dot only.
                            drawCircle(states[(ticks.intValue + order.id) % states.size])
                        },
                    )
                },
            )
        }
    }
}

/**
 * Rows as in Telegram's lists, every feature on one page:
 * - The main switch at the top fills the row with its new color from the touch; while off, the chats fade to half.
 * - Swipe a chat toward the start to mute or unmute it (the row comes back), or archive it (the row leaves).
 * - Two fingers at once press nothing: one finger at a time, as in Telegram.
 * - Long press a chat to start selecting: round checks grow on the avatars, the title rolls to the count, a tap adds or
 *   takes away a chat. "Done" ends it.
 * - "Find Chat 15" scrolls to it and flashes the row. "Language" loads for a second, then rolls in its new value.
 * - A double tap on a chat pins it to the top. The link at the end shows Telegram's link press.
 */
@Composable
private fun SwipeRows() {
    val chats = remember { mutableStateListOf(*Array(20) { it }) }
    val muted = remember { mutableStateListOf<Int>() }
    val picked = remember { mutableStateListOf<Int>() }
    var selecting by remember { mutableStateOf(false) }
    var chatsOn by remember { mutableStateOf(true) }
    val languages = listOf("English", "Русский", "Қазақша")
    var language by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var found by remember { mutableStateOf<Int?>(null) }
    var linkTaps by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    Column(Modifier.fillMaxSize()) {
        NavigationHeader(
            title = if (selecting) "${picked.size} selected" else "Chats",
            actions = {
                if (selecting) {
                    Button("Done", {
                        selecting = false
                        picked.clear()
                    }, kind = ButtonKind.Tertiary, size = ButtonSize.Small)
                }
            },
        )
        LazyColumn(Modifier.fillMaxSize(), listState) {
            item(key = "main") {
                ListItemMainSwitch("Show chats", chatsOn, { chatsOn = it })
            }
            item(key = "find") {
                // As a search result in Telegram: the list scrolls to the chat and the row flashes.
                ListItem(
                    "Find Chat 15",
                    onClick = {
                        scope.launch {
                            found = null
                            val index = chats.indexOf(14)
                            if (index >= 0) {
                                listState.animateScrollToItem(index + 3)
                                found = 14
                            }
                        }
                    },
                )
            }
            item(key = "language") {
                ListItem(
                    "Language",
                    trailing = { ListItemTrailingText(languages[language], valueLoading = loading) },
                    onClick = {
                        scope.launch {
                            loading = true
                            delay(1000)
                            language = (language + 1) % languages.size
                            loading = false
                        }
                    },
                )
            }
            items(chats, key = { it }) { chat ->
                val quiet = chat in muted
                ListItem(
                    "Chat ${chat + 1}",
                    modifier = Modifier.animateItem(placementSpec = tween(350, easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f))),
                    description = if (quiet) "Muted" else "Swipe left to ${if (chat % 3 == 2) "archive" else "mute"}",
                    enabled = chatsOn,
                    highlighted = found == chat,
                    checked = if (selecting) chat in picked else null,
                    leading = { Avatar("Chat ${chat + 1}", size = AvatarSize.Small) },
                    swipeAction = when {
                        selecting -> null
                        // As archiving in Telegram: the row slides out and the list closes the gap.
                        chat % 3 == 2 -> ListItemSwipeAction(MaterialSymbols.Rounded.Archive, "Archive", leaves = true) { chats.remove(chat) }
                        else -> ListItemSwipeAction(
                            if (quiet) MaterialSymbols.Rounded.Notifications else MaterialSymbols.Rounded.Notifications_off,
                            if (quiet) "Unmute" else "Mute",
                        ) { if (quiet) muted.remove(chat) else muted.add(chat) }
                    },
                    // Long press starts selecting, as on Telegram's chats.
                    onLongClick = {
                        selecting = true
                        if (chat !in picked) picked.add(chat)
                    },
                    // A double tap pins the chat to the top.
                    onDoubleClick = if (selecting) null else ({
                        chats.remove(chat)
                        chats.add(0, chat)
                    }),
                    onClick = {
                        if (selecting) {
                            if (chat in picked) picked.remove(chat) else picked.add(chat)
                            if (picked.isEmpty()) selecting = false
                        }
                    },
                )
            }
            item(key = "link") {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
                    Link("Press this link", { linkTaps++ })
                    Text("Link taps: $linkTaps", color = BaseTheme.colors.contentSecondary, style = BaseTheme.typography.paragraphSmall)
                }
            }
        }
    }
}

/** Values of the library that this page starts from. */
private object BaseMotionSpecsPublic {
    const val SETTLE_STIFFNESS = 300f
}
