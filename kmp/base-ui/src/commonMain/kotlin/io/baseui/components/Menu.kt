package io.baseui.components

import io.baseui.theme.BaseMotionSpecs
import io.baseui.foundation.LocalPopupReveal
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Chevron_right
import com.composables.icons.materialsymbols.rounded.Drag_handle
import io.baseui.foundation.AnchoredPopup
import io.baseui.foundation.LocalStateSpoken
import io.baseui.foundation.PopupSide
import io.baseui.foundation.baseClickable
import io.baseui.foundation.focusRing
import io.baseui.foundation.isApplePlatform
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseSizing
import io.baseui.theme.BaseTheme
import io.baseui.theme.baseShadow
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Receives the items of a [Menu].
 *
 * [fillPicked] is for the lists of a select ([Select], the page select of [CompactPagination], the countries of
 * [PhoneNumberField]): Base's pagination picture fills their picked option gray. A [Menu] keeps the outline of the Menu page.
 */
public class MenuScope internal constructor(
    private val size: FieldSize = FieldSize.Large,
    private val fillPicked: Boolean = false,
    private val dismiss: () -> Unit,
) {
    /**
     * An option.
     *
     * @param description second line.
     * @param selected marks the current choice: an outline in a [Menu], a gray fill in the list of a [Select].
     * @param checked for multiple choice: shows a checkbox at the start and keeps the menu open.
     * @param trailingText note at the end, such as a count or shortcut.
     * @param submenu shows a chevron, for options that open another level.
     * @param keepOpen keeps the menu open after a tap.
     * @param indeterminate with [checked], shows the dash of a checkbox whose options below are only partly checked.
     * @param switch with [checked], shows a switch at the end in place of the checkbox, for a setting that takes effect at once.
     */
    @Composable
    public fun Item(
        text: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        description: String? = null,
        enabled: Boolean = true,
        selected: Boolean = false,
        checked: Boolean? = null,
        destructive: Boolean = false,
        leading: (@Composable () -> Unit)? = null,
        trailing: (@Composable () -> Unit)? = null,
        trailingText: String? = null,
        submenu: Boolean = false,
        keepOpen: Boolean = submenu || checked != null,
        indeterminate: Boolean = false,
        switch: Boolean = false,
    ) {
        val c = BaseTheme.colors
        val ink = if (!enabled) c.contentStateDisabled else if (destructive) c.contentNegative else c.contentPrimary
        val strings = BaseTheme.strings
        val source = remember { MutableInteractionSource() }
        // The grabber of an option in [DraggableItems].
        val drag = LocalMenuDrag.current
        val state = when {
            checked == null -> null
            indeterminate && !switch -> ToggleableState.Indeterminate
            else -> ToggleableState(checked)
        }
        // A row as low as a small field, 36, would be hard to hit.
        val height = maxOf(size.height, 48.dp)
        Row(
            modifier = modifier
                .fillMaxWidth()
                .cascadeIn()
                .then(
                    when {
                        !selected -> Modifier
                        // Base's pagination picture: EBEBEB, white with the black 8% of the pressed overlay. The popup clips it to its corners.
                        fillPicked -> Modifier.background(c.pressedOverlayAlpha)
                        else -> Modifier.pickedOutline(c.borderSelected)
                    },
                )
                .focusRing(source, RectangleShape)
                .baseClickable(source, enabled, if (checked == null) Role.Button else if (switch) Role.Switch else Role.Checkbox) {
                    onClick()
                    if (!keepOpen) dismiss()
                }
                .semantics {
                    if (selected) this.selected = true
                    if (state != null) toggleableState = state
                    if (drag != null && enabled) customActions = drag.actions
                }
                .then(
                    if (state == null) {
                        Modifier
                    } else {
                        Modifier.spokenState {
                            when {
                                switch -> if (checked == true) strings.on else strings.off
                                state == ToggleableState.Indeterminate -> strings.mixed
                                state == ToggleableState.On -> strings.checked
                                else -> strings.unchecked
                            }
                        }
                    },
                )
                .heightIn(min = height)
                // The grabber takes the space at the start, so that it is easier to hold.
                .padding(start = if (drag != null) 0.dp else 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProvideContentStyle(ink, size.text) {
                CompositionLocalProvider(
                    LocalIconSize provides size.icon,
                    LocalStateSpoken provides (checked != null || selected),
                    LocalMenuDrag provides null,
                ) {
                    if (drag != null) {
                        Box(
                            modifier = Modifier.then(if (enabled) drag.handle else Modifier).height(height).padding(start = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) { Icon(MaterialSymbols.Rounded.Drag_handle, null) }
                    }
                    // Figma draws the box as large as an icon of the size: 16, 20 or 24.
                    if (state != null && !switch) TriStateCheckbox(state, onClick = null, Modifier.scaled(size.icon / 24.dp), enabled = enabled)
                    if (leading != null) Box(Modifier.padding(vertical = (height - size.icon) / 2)) { leading() }
                    Column(Modifier.weight(1f).padding(vertical = size.vertical)) {
                        Text(text)
                        if (description != null) {
                            Text(
                                text = description,
                                color = if (enabled) c.contentSecondary else c.contentStateDisabled,
                                style = BaseTheme.typography.paragraphSmall,
                            )
                        }
                    }
                    if (trailingText != null) Text(trailingText, color = if (enabled) c.contentTertiary else c.contentStateDisabled)
                    trailing?.invoke()
                    if (checked != null && switch) MenuSwitch(checked, enabled, size.height)
                    if (submenu) Icon(MaterialSymbols.Rounded.Chevron_right, null, tint = if (enabled) c.contentTertiary else c.contentStateDisabled)
                }
            }
        }
    }

    /**
     * Options that people put in order with the grabber at their start: Base's Grabber layout. Call [Item] in [item]. The
     * option that is dragged changes place with a neighbor once it covers half of it, and [onMove] gets the old and new index
     * each time.
     *
     * Screen readers move an option with its actions [moveUpLabel] and [moveDownLabel].
     */
    @Composable
    public fun <T> DraggableItems(
        items: List<T>,
        onMove: (from: Int, to: Int) -> Unit,
        key: (T) -> Any,
        modifier: Modifier = Modifier,
        moveUpLabel: String = BaseTheme.strings.moveUp,
        moveDownLabel: String = BaseTheme.strings.moveDown,
        item: @Composable (T) -> Unit,
    ) {
        val c = BaseTheme.colors
        val drag = remember { MenuDrag() }
        val scope = rememberCoroutineScope()
        val currentItems by rememberUpdatedState(items)
        val currentKey by rememberUpdatedState(key)
        val currentMove by rememberUpdatedState(onMove)
        val still by rememberUpdatedState(BaseTheme.reducedMotion)
        fun indexOf(id: Any): Int = currentItems.indexOfFirst { currentKey(it) == id }
        fun heightOf(index: Int): Int = currentItems.getOrNull(index)?.let { drag.heights[currentKey(it)] } ?: 0
        fun topOf(index: Int): Float = (0 until index).sumOf { heightOf(it) }.toFloat()

        Column(modifier.fillMaxWidth()) {
            items.forEachIndexed { index, value ->
                val id = key(value)
                key(id) {
                    val handle = remember(id) {
                        Modifier.pointerInput(id) {
                            detectVerticalDragGestures(
                                onDragStart = { drag.start(id, topOf(indexOf(id))) },
                                onDragEnd = { drag.release(id, scope, still) { topOf(indexOf(id)) } },
                                onDragCancel = { drag.release(id, scope, still) { topOf(indexOf(id)) } },
                            ) { change, amount ->
                                change.consume()
                                drag.finger += amount
                                val at = indexOf(id)
                                // Waits until the list follows the last move.
                                if (at < 0 || (drag.target >= 0 && drag.target != at)) return@detectVerticalDragGestures
                                drag.target = -1
                                val rest = drag.startTop + drag.finger - topOf(at)
                                when {
                                    at < currentItems.lastIndex && rest > heightOf(at + 1) / 2f -> {
                                        drag.target = at + 1
                                        currentMove(at, at + 1)
                                    }
                                    at > 0 && -rest > heightOf(at - 1) / 2f -> {
                                        drag.target = at - 1
                                        currentMove(at, at - 1)
                                    }
                                }
                            }
                        }
                    }
                    val last = items.lastIndex
                    val row = remember(handle, index, last, moveUpLabel, moveDownLabel) {
                        MenuDragRow(
                            handle = handle,
                            actions = listOfNotNull(
                                CustomAccessibilityAction(moveUpLabel) {
                                    currentMove(index, index - 1)
                                    true
                                }.takeIf { index > 0 },
                                CustomAccessibilityAction(moveDownLabel) {
                                    currentMove(index, index + 1)
                                    true
                                }.takeIf { index < last },
                            ),
                        )
                    }
                    val moving = drag.dragged == id
                    val lifted = moving || drag.settling == id
                    Box(
                        Modifier
                            .zIndex(if (lifted) 1f else 0f)
                            .onSizeChanged { drag.heights[id] = it.height }
                            .graphicsLayer {
                                // Under the finger, also after the list changed its order.
                                translationY = when {
                                    drag.dragged == id -> drag.startTop + drag.finger - topOf(indexOf(id))
                                    drag.settling == id -> drag.settle.value
                                    else -> 0f
                                }
                            }
                            // A dragged option looks like a dragged row of a DraggableList, the library's own.
                            .then(if (moving) Modifier.baseShadow(BaseElevation.ShallowBelow, BaseRadius.none) else Modifier)
                            .then(if (lifted) Modifier.background(c.backgroundPrimary) else Modifier)
                            .then(if (moving) Modifier.border(2.dp, c.borderSelected) else Modifier),
                    ) {
                        CompositionLocalProvider(LocalMenuDrag provides row) { item(value) }
                    }
                }
            }
        }
    }

    /** Names the group of options below it. Not interactive. */
    @Composable
    public fun Header(text: String, modifier: Modifier = Modifier) {
        Heading(
            text = text,
            modifier = modifier.padding(horizontal = 16.dp, vertical = size.headerPadding),
            color = BaseTheme.colors.contentTertiary,
            style = size.label,
        )
    }

    /** Explains the options. Not interactive. */
    @Composable
    public fun Paragraph(text: String, modifier: Modifier = Modifier) {
        Text(
            text = text,
            modifier = modifier.padding(start = 16.dp, end = 40.dp, bottom = size.paragraphBottom),
            color = BaseTheme.colors.contentTertiary,
            style = size.paragraph,
        )
    }

    /** Takes the place of the options when a search finds none. [text] can say what to try in place of it. */
    @Composable
    public fun NoResults(title: String, modifier: Modifier = Modifier, text: String? = null) {
        Column(modifier.fillMaxWidth().padding(36.dp), Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally) {
            Text(title, color = BaseTheme.colors.contentPrimary, style = BaseTheme.typography.headingXSmall, textAlign = TextAlign.Center)
            if (text != null) Text(text, color = BaseTheme.colors.contentPrimary, style = BaseTheme.typography.paragraphMedium, textAlign = TextAlign.Center)
        }
    }

    /** A line between groups of options. */
    @Composable
    public fun Divider(modifier: Modifier = Modifier) {
        Box(modifier.height(size.dividerRow), Alignment.Center) { io.baseui.components.Divider() }
    }
}

/**
 * The switch of an option, in a box as large as Figma's control: 36, 48 or 56. Figma draws the thin switch, 34 x 14 with a
 * knob of 20 in the box of 48, three quarters of it in the box of 36 and seven sixths in the one of 56. The wide switch of iOS
 * is scaled to its box of 56 in the same way, the library's own.
 */
@Composable
private fun MenuSwitch(checked: Boolean, enabled: Boolean, box: Dp) {
    val style = if (isApplePlatform) SwitchStyle.Ios else SwitchStyle.Android
    val natural = if (style == SwitchStyle.Ios) 56.dp else 48.dp
    Switch(checked, onCheckedChange = null, Modifier.scaled(box / natural), enabled = enabled, style = style)
}

/** Draws the content at [scale], centered, in the space that it then takes. */
private fun Modifier.scaled(scale: Float): Modifier =
    if (scale == 1f) {
        this
    } else {
        layout { measurable, _ ->
            val placeable = measurable.measure(Constraints())
            val width = (placeable.width * scale).roundToInt()
            val height = (placeable.height * scale).roundToInt()
            layout(width, height) {
                placeable.placeWithLayer((width - placeable.width) / 2, (height - placeable.height) / 2) {
                    scaleX = scale
                    scaleY = scale
                }
            }
        }
    }

/** Figma's header items: 36, 44 and 52 high, the label of the size with this much above and below it. */
private val FieldSize.headerPadding: Dp
    get() = when (this) {
        FieldSize.Small -> 10.dp
        FieldSize.Medium -> 12.dp
        FieldSize.Large -> 14.dp
    }

/** Figma's paragraph items: 10, 12 and 16 below the text. */
private val FieldSize.paragraphBottom: Dp
    get() = when (this) {
        FieldSize.Small -> 10.dp
        FieldSize.Medium -> 12.dp
        FieldSize.Large -> 16.dp
    }

/** Figma's paragraph items: lines of 20, 20 and 24, one step below the options. */
private val FieldSize.paragraph: TextStyle
    @Composable @ReadOnlyComposable get() = with(BaseTheme.typography) {
        when (this@paragraph) {
            FieldSize.Small -> paragraphXSmall
            FieldSize.Medium -> paragraphSmall
            FieldSize.Large -> paragraphMedium
        }
    }

/** Figma's divider items: 20, 24 and 32 high. */
private val FieldSize.dividerRow: Dp
    get() = when (this) {
        FieldSize.Small -> 20.dp
        FieldSize.Medium -> 24.dp
        FieldSize.Large -> 32.dp
    }

/** What an option in [MenuScope.DraggableItems] gets: the gesture for its grabber and the actions for screen readers. */
private class MenuDragRow(val handle: Modifier, val actions: List<CustomAccessibilityAction>)

private val LocalMenuDrag = staticCompositionLocalOf<MenuDragRow?> { null }

/** The drag in a [MenuScope.DraggableItems]. */
private class MenuDrag {
    /** Key of the option under the finger. */
    var dragged: Any? by mutableStateOf(null)

    /** Distance of the finger since the start. */
    var finger: Float by mutableFloatStateOf(0f)

    /** Top of the dragged option when the drag started. */
    var startTop: Float = 0f

    /** Index asked for with the last move, until the list has it. */
    var target: Int = -1

    val heights = mutableStateMapOf<Any, Int>()

    /** Key of the option that was let go and glides into its place. */
    var settling: Any? by mutableStateOf(null)
    val settle = Animatable(0f)

    fun start(id: Any, top: Float) {
        dragged = id
        finger = 0f
        startTop = top
        target = -1
    }

    /** Lets go of [id]: it glides from where the finger left it to its place, at once with less motion. */
    fun release(id: Any, scope: CoroutineScope, still: Boolean, top: () -> Float) {
        if (dragged != id) return
        val from = startTop + finger - top()
        scope.launch {
            settle.snapTo(from)
            settling = id
            dragged = null
            finger = 0f
            target = -1
            // Base's curve and time for snapping into place after a drag: Quintic EaseOut, 500 ms, as in a DraggableList.
            if (still) settle.snapTo(0f) else settle.animateTo(0f, tween(BaseMotion.timing500, easing = BaseMotion.easeDecelerate))
            if (settling == id) settling = null
        }
    }
}

/**
 * Options in a temporary surface next to [anchor].
 *
 * ```
 * Menu(
 *     expanded = open,
 *     onDismissRequest = { open = false },
 *     anchor = { IconButton(MaterialSymbols.Rounded.More_horiz, "More options", { open = true }) },
 * ) {
 *     Item("Edit", ::edit)
 *     Item("Delete", ::delete, destructive = true)
 * }
 * ```
 *
 * @param header content that stays above the options while they scroll, such as a [SearchField]. Give it the [size] of
 *   the menu.
 * @param size of the options, headers, paragraphs and dividers, as in Base's Figma file. Options stay at least 48 high to
 *   touch.
 */
@Composable
public fun Menu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    anchor: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    side: PopupSide = PopupSide.Bottom,
    header: (@Composable () -> Unit)? = null,
    size: FieldSize = FieldSize.Large,
    content: @Composable MenuScope.() -> Unit,
) {
    Box(modifier) {
        anchor()
        MenuPopup(expanded, onDismissRequest, side, matchAnchorWidth = false, header = header, size = size, content = content)
    }
}

@Composable
internal fun MenuPopup(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    side: PopupSide = PopupSide.Bottom,
    matchAnchorWidth: Boolean,
    focusable: Boolean = true,
    header: (@Composable () -> Unit)? = null,
    gap: Dp = 8.dp,
    size: FieldSize = FieldSize.Large,
    fillPicked: Boolean = false,
    content: @Composable MenuScope.() -> Unit,
) {
    AnchoredPopup(
        visible = expanded,
        onDismissRequest = onDismissRequest,
        side = side,
        gap = gap,
        shape = BaseRadius.large,
        elevation = BaseElevation.ShallowBelow,
        alignStart = true,
        matchAnchorWidth = matchAnchorWidth,
        focusable = focusable,
        unfolds = true,
    ) {
        MenuEdges {
            Column(if (matchAnchorWidth) Modifier else Modifier.widthIn(min = 200.dp, max = 320.dp).width(IntrinsicSize.Max)) {
                if (header != null) Box(Modifier.padding(16.dp)) { header() }
                val scroll = rememberScrollState()
                Column(Modifier.heightIn(max = 336.dp).scrollIndicator(scroll).verticalScroll(scroll)) {
                    remember(onDismissRequest, size, fillPicked) { MenuScope(size, fillPicked, onDismissRequest) }.content()
                }
            }
        }
    }
}

/** Where the rounded box of a menu is, so that the outline of a picked option at its top or bottom can follow its corners. */
private class MenuBox {
    var coordinates: LayoutCoordinates? by mutableStateOf(null, neverEqualPolicy())
}

private val LocalMenuBox = staticCompositionLocalOf<MenuBox?> { null }

/** Wraps the options of a popup with the corners of [BaseRadius.large]. */
@Composable
internal fun MenuEdges(content: @Composable () -> Unit) {
    val box = remember { MenuBox() }
    Box(Modifier.onPlaced { box.coordinates = it }, propagateMinConstraints = true) {
        CompositionLocalProvider(LocalMenuBox provides box, content = content)
    }
}

/**
 * The outline of the picked option: 3 inside its edge, with square corners as in Figma. Where the option touches the top or the
 * bottom of its menu, the outline takes the 12 of the menu's corners, so that they do not cut it.
 */
@Composable
private fun Modifier.pickedOutline(color: Color): Modifier {
    val box = LocalMenuBox.current
    val own = remember { mutableStateOf<LayoutCoordinates?>(null, neverEqualPolicy()) }
    return onPlaced { own.value = it }.drawWithContent {
        drawContent()
        val stroke = 3.dp.toPx()
        var top = 0f
        var bottom = 0f
        val outer = box?.coordinates
        val me = own.value
        if (outer != null && me != null && outer.isAttached && me.isAttached) {
            val bounds = outer.localBoundingBoxOf(me, clipBounds = false)
            val radius = BaseSizing.scale500.toPx()
            if (abs(bounds.top) < 1f) top = radius
            if (abs(bounds.bottom - outer.size.height) < 1f) bottom = radius
        }
        val inTop = max(top - stroke, 0f)
        val inBottom = max(bottom - stroke, 0f)
        val path = Path().apply {
            fillType = PathFillType.EvenOdd
            addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(top), CornerRadius(top), CornerRadius(bottom), CornerRadius(bottom)))
            addRoundRect(
                RoundRect(stroke, stroke, size.width - stroke, size.height - stroke, CornerRadius(inTop), CornerRadius(inTop), CornerRadius(inBottom), CornerRadius(inBottom)),
            )
        }
        drawPath(path, color)
    }
}

/**
 * Brings an option in as Telegram's menus do, once its menu unfolds: it comes down 6 and fades in, in its turn after the
 * options above it. Read in the layer, so it moves nothing and recomposes nothing.
 */
@Composable
private fun Modifier.cascadeIn(): Modifier {
    val reveal = LocalPopupReveal.current ?: return this
    val box = LocalMenuBox.current
    val own = remember { mutableStateOf<LayoutCoordinates?>(null, neverEqualPolicy()) }
    return onPlaced { own.value = it }.graphicsLayer {
        if (reveal.closing()) return@graphicsLayer
        val outer = box?.coordinates
        val me = own.value
        if (outer == null || me == null || !outer.isAttached || !me.isAttached || outer.size.height == 0) return@graphicsLayer
        val bounds = outer.localBoundingBoxOf(me, clipBounds = false)
        val count = (outer.size.height / maxOf(size.height, 1f)).coerceAtLeast(1f)
        // From the anchor's side outward: from the top below the anchor, from the bottom above it.
        val position = (if (reveal.fromBelow) outer.size.height - bounds.bottom else bounds.top) / maxOf(size.height, 1f)
        val at = BaseMotionSpecs.cascade(reveal.progress(), position, count)
        val rise = BaseMotionSpecs.MenuOptionRise.toPx() * (1f - at)
        translationY = if (reveal.fromBelow) rise else -rise
        alpha = at
    }
}

/** A thin bar at the end that shows that there is more, and where. */
@Composable
private fun Modifier.scrollIndicator(state: ScrollState): Modifier {
    val color = BaseTheme.colors.contentStateDisabled
    return drawWithContent {
        drawContent()
        if (state.maxValue == 0 || state.maxValue == Int.MAX_VALUE) return@drawWithContent
        val width = 4.dp.toPx()
        val track = size.height - 4 * width
        val bar = (track * size.height / (size.height + state.maxValue)).coerceAtLeast(6 * width)
        val top = 2 * width + (track - bar) * state.value / state.maxValue
        val left = if (layoutDirection == LayoutDirection.Ltr) size.width - 2 * width else width
        drawRoundRect(color, Offset(left, top), Size(width, bar), CornerRadius(width / 2))
    }
}
