package io.baseui.catalog

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.*
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Add
import com.composables.icons.materialsymbols.rounded.Arrow_forward
import com.composables.icons.materialsymbols.rounded.Favorite
import com.composables.icons.materialsymbols.rounded.Filter_list
import io.baseui.components.*
import io.baseui.foundation.*
import io.baseui.theme.*
import kotlinx.coroutines.delay
import kotlinx.datetime.*

private const val GROUP = "Actions"

/** The states of a button in the Figma file, in its order. Hover is left out: it is for the web only. */
private enum class ButtonState { Enabled, Pressed, Active, Disabled, Loading }

internal val actionDemos = listOf(
    Demo("Button", GROUP) {
        // Figma repeats these groups in each size. Here a group shows its states in Medium, the default, then its sizes.
        LabelButtons("Pill Secondary", ButtonKind.Secondary, ButtonShape.Rounded)
        LabelButtons("Pill Tertiary", ButtonKind.Tertiary, ButtonShape.Rounded)
        // Figma gives the primary button no active state.
        LabelButtons("Rect Primary", ButtonKind.Primary, ButtonShape.Rectangular, ButtonState.entries - ButtonState.Active)
        LabelButtons("Rect Secondary", ButtonKind.Secondary, ButtonShape.Rectangular)
        LabelButtons("Rect Tertiary", ButtonKind.Tertiary, ButtonShape.Rectangular)
        IconButtons("Square Secondary", ButtonKind.Secondary, ButtonShape.Rectangular)
        IconButtons("Square Tertiary", ButtonKind.Tertiary, ButtonShape.Rectangular)
        IconButtons("Circle Secondary", ButtonKind.Secondary, ButtonShape.Rounded)
        IconButtons("Circle Tertiary", ButtonKind.Tertiary, ButtonShape.Rounded)
        VariantGroup("Layout") {
            Example {
                Flow {
                    Button("Labeled", {}, leading = { Icon(MaterialSymbols.Rounded.Favorite, null) })
                    Button("Label only", {})
                    Variant("Icon only") { IconButton(MaterialSymbols.Rounded.Favorite, "Save as favorite", {}) }
                }
            }
        }
        VariantGroup("Behavior") {
            Example {
                Button("Intrinsic width", {}, kind = ButtonKind.Primary)
                Button("Fixed width", {}, Modifier.fillMaxWidth(), kind = ButtonKind.Primary)
            }
        }
        // Kinds and combinations that the Figma file does not show.
        VariantGroup("More") {
            Example("Kinds") {
                Flow {
                    listOf(ButtonKind.DangerPrimary, ButtonKind.DangerSecondary, ButtonKind.DangerTertiary, ButtonKind.Outline, ButtonKind.OnBrand)
                        .forEach { Button(it.name, {}, kind = it) }
                }
            }
            Example("Rounded primary") {
                Flow { ButtonSize.entries.forEach { Button(it.name, {}, size = it, shape = ButtonShape.Rounded, kind = ButtonKind.Primary) } }
            }
            Example("With icons") {
                Flow {
                    Button("Filter", {}, kind = ButtonKind.Secondary, leading = { Icon(MaterialSymbols.Rounded.Filter_list, null) })
                    Button("Next", {}, trailing = { Icon(MaterialSymbols.Rounded.Arrow_forward, null) }, kind = ButtonKind.Primary)
                }
            }
            Example("Icon only, primary") {
                IconButton(MaterialSymbols.Rounded.Add, "Add", {}, kind = ButtonKind.Primary, shape = ButtonShape.Rectangular)
            }
        }
    },
    Demo("Button dock", GROUP) {
        // Figma groups the docks by phone: iOS X has a home indicator, most devices have none.
        listOf("iOS X" to true, "Most devices" to false).forEach { (phone, homeIndicator) ->
            VariantGroup(phone) {
                DockExample("Narrow", homeIndicator)
                DockExample("Narrow, accessory view", homeIndicator, accessory = true)
                DockExample("Narrow, overflow", homeIndicator, overflow = true)
                DockExample("Wide", homeIndicator, wide = true)
            }
        }
    },
    Demo("Button group", GROUP) {
        var one by remember { mutableStateOf(setOf(0)) }
        var many by remember { mutableStateOf(setOf(0, 2)) }
        val labels = listOf("Any", "Under $10", "$10–$20", "Over $20")
        listOf(
            Triple("Pill Secondary Small", ButtonShape.Rounded, ButtonSize.Small),
            Triple("Pill Secondary Medium", ButtonShape.Rounded, ButtonSize.Medium),
            Triple("Rect Secondary Medium", ButtonShape.Rectangular, ButtonSize.Medium),
            Triple("Rect Secondary Small", ButtonShape.Rectangular, ButtonSize.Small),
        ).forEach { (title, shape, size) ->
            VariantGroup(title) {
                var chosen by remember { mutableStateOf(setOf(0)) }
                Example { ButtonGroup(labels, chosen, { chosen = setOf(it) }, shape = shape, size = size) }
            }
        }
        VariantGroup("More") {
            Example("Many choices") {
                ButtonGroup(labels, many, { many = if (it in many) many - it else many + it }, mode = ButtonGroupMode.Checkbox)
            }
            Example("Icons and a disabled option") {
                ButtonGroup(
                    listOf(
                        ButtonGroupItem("Filters", iconOnly = MaterialSymbols.Rounded.Filter_list),
                        ButtonGroupItem("Next", trailing = { Icon(MaterialSymbols.Rounded.Arrow_forward, null) }),
                        ButtonGroupItem("Sold out", enabled = false),
                    ),
                    one, { one = setOf(it) },
                )
            }
            Example("Scrolling", inset = false) {
                ButtonGroup(
                    labels + "Deals", one, { one = setOf(it) },
                    overflow = ButtonGroupOverflow.Scroll, contentPadding = PaddingValues(horizontal = 16.dp),
                )
            }
        }
    },
    Demo("Timed and sliding buttons", GROUP) {
        VariantGroup("Timed") {
            Example("State") {
                // Starts again 2 seconds after a tap or the end of the time, so it can be tried more than once.
                var round by remember { mutableIntStateOf(0) }
                var tapped by remember { mutableStateOf(false) }
                LaunchedEffect(tapped) {
                    if (!tapped) return@LaunchedEffect
                    delay(2_000)
                    tapped = false
                    round++
                }
                key(round) {
                    TimedButton("Enabled", 30_000, { tapped = true }, Modifier.fillMaxWidth())
                    TimedButton("Pressed", 30_000, {}, Modifier.fillMaxWidth(), interactionSource = rememberHeld(Held.Pressed))
                }
                TimedButton("Disabled", 30_000, {}, Modifier.fillMaxWidth(), enabled = false)
                Variant("Loading") { TimedButton("Loading", 30_000, {}, Modifier.fillMaxWidth(), loading = true) }
            }
        }
        VariantGroup("Sliding") {
            Example("State") {
                SlidingButton("Enabled", {}, slideBackAfterMillis = 1000)
                SlidingButton("Disabled", {}, enabled = false)
                Variant("Loading") { SlidingButton("Loading", {}, loading = true) }
                SlidingButton("Complete", {}, completed = true)
            }
            Example("Color") { SlidingButton("Slide to end trip", {}, slideBackAfterMillis = 1000, color = SlidingButtonColor.entries.last()) }
        }
    },
    Demo("Link", GROUP) {
        // The Figma file has no frame for links.
        Example("Size") { LinkSize.entries.forEach { Link(it.name, {}, size = it) } }
        Example("State") {
            Link("Enabled", {})
            Link("Pressed", {}, interactionSource = rememberHeld(Held.Pressed))
            Link("Visited", {}, visited = true)
            Link("Disabled", {}, enabled = false)
        }
    },
)

/** Held pressed for [ButtonState.Pressed], an ordinary source for the other states. */
@Composable
private fun rememberSource(state: ButtonState): MutableInteractionSource =
    if (state == ButtonState.Pressed) rememberHeld(Held.Pressed) else remember { MutableInteractionSource() }

/** A Figma group of buttons with a label: its states, then its sizes. Rect buttons have a fixed width in Figma, pills hug their label. */
@Composable
private fun LabelButtons(title: String, kind: ButtonKind, shape: ButtonShape, states: List<ButtonState> = ButtonState.entries) {
    val fixed = shape == ButtonShape.Rectangular
    val width = if (fixed) Modifier.fillMaxWidth() else Modifier
    VariantGroup(title) {
        Example("State") {
            Arranged(fixed) {
                states.forEach { state ->
                    val button = @Composable {
                        Button(
                            state.name, {}, width, kind, shape = shape,
                            enabled = state != ButtonState.Disabled,
                            loading = state == ButtonState.Loading,
                            selected = state == ButtonState.Active,
                            interactionSource = rememberSource(state),
                        )
                    }
                    // The spinner hides the label, so the name goes below.
                    if (state == ButtonState.Loading) Variant(state.name, button) else button()
                }
            }
        }
        Example("Size") { Arranged(fixed) { ButtonSize.entries.forEach { Button(it.name, {}, width, kind, it, shape) } } }
    }
}

/** Fixed-width buttons below each other, the others side by side. */
@Composable
private fun Arranged(fixed: Boolean, content: @Composable () -> Unit) {
    if (fixed) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { content() } else Flow { content() }
}

/**
 * A Figma group of icon-only buttons. Figma shows an icon and the text "01" in each state: here a circle holds initials,
 * a square the "01".
 */
@Composable
private fun IconButtons(title: String, kind: ButtonKind, shape: ButtonShape) {
    VariantGroup(title) {
        Example("State") {
            Flow {
                ButtonState.entries.forEach { state ->
                    Variant(state.name) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                MaterialSymbols.Rounded.Favorite, "Save as favorite", {},
                                kind = kind, shape = shape,
                                enabled = state != ButtonState.Disabled,
                                loading = state == ButtonState.Loading,
                                selected = state == ButtonState.Active,
                                interactionSource = rememberSource(state),
                            )
                            val (text, name) = if (shape == ButtonShape.Rounded) "DK" to "Profile of Dana K." else "01" to "Seat 1"
                            IconButton(
                                text, name, {},
                                kind = kind, shape = shape,
                                enabled = state != ButtonState.Disabled,
                                loading = state == ButtonState.Loading,
                                selected = state == ButtonState.Active,
                                interactionSource = rememberSource(state),
                            )
                        }
                    }
                }
            }
        }
        Example("Size") {
            Flow {
                ButtonSize.entries.forEach {
                    Variant(it.name) { IconButton(MaterialSymbols.Rounded.Favorite, "Save as favorite", {}, kind = kind, size = it, shape = shape) }
                }
            }
        }
    }
}

/** One dock of the Figma file. Overflow is the shadow that shows content scrolling behind the dock. */
@Composable
private fun DockExample(title: String, homeIndicator: Boolean, wide: Boolean = false, accessory: Boolean = false, overflow: Boolean = false) {
    Example(title, inset = false) {
        // The page keeps the navigation bar free already, so the dock gets it back plus the 34 of an iPhone home indicator.
        val insets = if (homeIndicator) WindowInsets.navigationBars.add(WindowInsets(bottom = 34.dp)) else WindowInsets(0)
        // The dock lays its buttons in a row from 600 of its own width: on a phone it scrolls sideways.
        Box(if (wide) Modifier.horizontalScroll(rememberScrollState()) else Modifier) {
            ButtonDock(
                primary = { Button(if (accessory) "Confirm ride" else "Confirm", {}, it, size = ButtonSize.Large, kind = ButtonKind.Primary) },
                modifier = if (wide) Modifier.width(BaseBreakpoints.medium.minWidth) else Modifier,
                secondary = if (accessory) null else { { Button("Schedule", {}, it, size = ButtonSize.Large, kind = ButtonKind.Secondary) } },
                dismiss = { Button("Cancel", {}, it, size = ButtonSize.Large, kind = ButtonKind.Tertiary) },
                elevated = overflow,
                topAccessory = if (accessory) { { ListItem("Visa ••••4242", trailing = { ListItemChevron() }, onClick = {}) } } else null,
                windowInsets = insets,
            )
        }
    }
}
