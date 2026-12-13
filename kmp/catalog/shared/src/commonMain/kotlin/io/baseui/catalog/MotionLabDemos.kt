package io.baseui.catalog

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

/** Values of the library that this page starts from. */
private object BaseMotionSpecsPublic {
    const val SETTLE_STIFFNESS = 300f
}
