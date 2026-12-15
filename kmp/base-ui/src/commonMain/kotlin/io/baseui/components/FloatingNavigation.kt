package io.baseui.components

import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.border
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.draw.dropShadow
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEachIndexed
import androidx.compose.ui.util.lerp
import io.baseui.foundation.RollingText
import io.baseui.foundation.singleTouch
import io.baseui.foundation.withClickSound
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseSizing
import io.baseui.theme.BaseTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.sqrt

/**
 * One tab of a [FloatingNavigation].
 *
 * @param counter a short count on the icon, such as "3" or "99+". Null or empty shows none.
 * @param counterError paints the count in the negative color, as Telegram's for a problem.
 * @param onLongClick a menu of its own on a long press, as Telegram's chats tab opens its folders. A tab with one takes
 *   no part in the long press slide across the tabs.
 */
public class FloatingNavigationItem(
    public val label: String,
    public val icon: ImageVector,
    public val selectedIcon: ImageVector = icon,
    public val counter: String? = null,
    public val counterError: Boolean = false,
    public val counterDescription: String? = null,
    public val onLongClick: (() -> Unit)? = null,
)

/**
 * The main tabs of an app as a floating bar, with the motion and logic of Telegram for Android's main tabs
 * (`MainTabsLayout`, `GlassTabView`) and the colors, type, spacing and shadow of the library.
 *
 * On iOS it shows UIKit's own floating tab bar instead (Liquid Glass from iOS 26), in the library's colors; there an
 * item's [FloatingNavigationItem.onLongClick], the press and slide and [pagePosition] do nothing. What follows is the bar
 * of the other platforms.
 *
 * - The tab picked gets a pill of contentPrimary at 9% that grows from 60% of its size in 320, decelerating; its icon
 *   and label blend from contentTertiary (gray) to contentPrimary channel by channel, as Telegram's blendARGB; its label
 *   turns from Medium to ExtraBold, as Telegram's, and its icon turns from [FloatingNavigationItem.icon] (outline) to
 *   [FloatingNavigationItem.selectedIcon] (filled) over the same time.
 * - A tap on the tab already open goes to [onReselect], where Telegram scrolls that screen to the top.
 * - Press and hold (three quarters of the system's long press): the phone buzzes, the bar grows 1.9% toward the finger in
 *   380, and one pill leaves the picked tab for the finger, following it across the tabs on a spring and taking the width
 *   of the tabs under it. Letting go picks the tab under the finger; the pills of the tabs come back 450 later.
 * - The labels fit as Telegram's: with 16 around each, else 8, else 4 and a smaller size; tabs that fit an equal share
 *   share the room, the others are as wide as their label.
 * - A count pops in and out in 380, ease out quint, and rolls when it changes.
 * - The page fades out behind the bar, over the whole width and down to the edge of the screen, as in Telegram.
 *
 * @param fadeColor the color of the page, which the fade behind the bar goes to. Pass the page's own background when it
 *   is not backgroundPrimary, or [Color.Transparent] for no fade. Not used on iOS.
 */
@Composable
public fun FloatingNavigation(
    items: List<FloatingNavigationItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onReselect: ((Int) -> Unit)? = null,
    windowInsets: WindowInsets = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
    pagePosition: (() -> Float)? = null,
    fadeColor: Color = BaseTheme.colors.backgroundPrimary,
) {
    if (items.isEmpty()) return
    // iOS shows UIKit's own floating bar, the owner's decision of 2026-12-14.
    if (hasNativeFloatingNavigation) {
        NativeFloatingNavigation(items, selected, onSelect, onReselect, modifier, windowInsets)
        return
    }
    val dark = BaseTheme.colors.backgroundPrimary.luminance() < 0.5f
    // While a finger drags the pages, Telegram's tabs follow it: each one is as picked as its page is in view, and the
    // tab whose page is nearest takes the picked label.
    val gesture = pagePosition?.invoke() ?: Float.NaN
    val c = BaseTheme.colors
    val reduced = BaseTheme.reducedMotion
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val label = BaseTheme.typography.labelXSmall
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val longPress = LocalViewConfiguration.current.longPressTimeoutMillis
    val currentItems by rememberUpdatedState(items)
    val currentSelected by rememberUpdatedState(selected)
    val pick by rememberUpdatedState(onSelect)
    val repick by rememberUpdatedState(onReselect)

    // The slide: the tab under the finger, the pill drawn by the bar instead of the tabs, and where that pill is.
    var slideAt by remember { mutableStateOf<Int?>(null) }
    var barPill by remember { mutableStateOf(false) }
    val pillCenter = remember { Animatable(0f) }
    val pillOffset = remember { Animatable(0f) }
    val lift = remember { Animatable(0f) }
    var pivot by remember { mutableStateOf(TransformOrigin.Center) }
    var restore by remember { mutableStateOf<Job?>(null) }

    Box(
        modifier
            .fillMaxWidth()
            .drawBehind {
                // Telegram's fadeView: the page dissolves under the bar over 60 and stays at 81% below that.
                val alpha = fadeColor.alpha
                val stops = TabBarFade.map { fadeColor.copy(alpha = alpha * it) }
                drawRect(Brush.verticalGradient(stops, startY = 0f, endY = TabBarFadeHeight.toPx()))
            }
            .windowInsetsPadding(windowInsets)
            // Telegram's margin of 8 around the bar.
            .padding(BaseSizing.scale300),
        Alignment.Center,
    ) {
        BoxWithConstraints(Modifier.widthIn(max = MaxBarWidth)) {
            val inset = BaseSizing.scale100
            val room = with(density) { (maxWidth - inset * 2).toPx() }
            // Telegram's passes: the labels with 16 around each, else 8, else 4 at a smaller size.
            val widths = remember(items.map { it.label }, room, label) {
                fit(items.map { it.label }, room, density) { text, small ->
                    measurer.measure(text, if (small) label.copy(fontSize = SmallLabel) else label).size.width.toFloat()
                }
            }
            val centers = remember(widths) {
                var x = 0f
                widths.tabs.map { w -> (x + w / 2f).also { x += w } }
            }
            val shown = slideAt ?: selected
            Row(
                Modifier
                    .graphicsLayer {
                        val s = lerp(1f, BaseMotionSpecs.TabBarLiftScale, lift.value)
                        scaleX = s
                        scaleY = s
                        transformOrigin = pivot
                    }
                    // Telegram's main tabs glass: a shadow of 2.667 blur, 0.85 down, black at 0x20 (a faint white glow at
                    // 0x04 in a dark theme), and a 0.4 rim from black 0x11 at the top to 0x20 at the bottom (white 0x06 to
                    // 0x11 in a dark theme).
                    .dropShadow(CircleShape, Shadow(radius = 2.667.dp, color = if (dark) TabBarShadowDark else TabBarShadowLight, offset = DpOffset(0.dp, 0.85.dp)))
                    .background(c.backgroundPrimary, CircleShape)
                    .border(
                        0.4.dp,
                        Brush.verticalGradient(if (dark) listOf(TabBarRimTopDark, TabBarRimBottomDark) else listOf(TabBarRimTopLight, TabBarRimBottomLight)),
                        CircleShape,
                    )
                    .padding(inset)
                    .drawWithContent {
                        if (barPill) {
                            // Telegram's selector during a slide: as wide as the tabs under it, full height, round.
                            val x = pillCenter.value + pillOffset.value
                            val w = widthAt(x, centers, widths.tabs)
                            drawRoundRect(
                                c.contentPrimary.copy(alpha = BaseMotionSpecs.TabPillAlpha),
                                Offset(x - w / 2f, 0f),
                                Size(w, size.height),
                                CornerRadius(size.height / 2f),
                            )
                        }
                        drawContent()
                    }
                    .pointerInput(centers) {
                        awaitPointerEventScope {
                            while (true) {
                                val down = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.pressed && it.previousPressed.not() } ?: continue
                                val at = nearest(down.position.x, centers)
                                if (at < 0 || currentItems.getOrNull(at)?.onLongClick != null) continue
                                // Wait for the long press while the finger stays down; moving does not cancel it.
                                var x = down.position.x
                                val held = withTimeoutOrNull((longPress * BaseMotionSpecs.TabSlidePressFraction).toLong()) {
                                    while (true) {
                                        val e = awaitPointerEvent(PointerEventPass.Initial)
                                        val ch = e.changes.firstOrNull { it.id == down.id } ?: return@withTimeoutOrNull false
                                        x = ch.position.x
                                        if (!ch.pressed) return@withTimeoutOrNull false
                                    }
                                    @Suppress("UNREACHABLE_CODE") false
                                }
                                if (held != null) continue
                                // The slide starts.
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                restore?.cancel()
                                pivot = pivotFor(x, down.position.y, size.width.toFloat(), size.height.toFloat())
                                val from = centers[currentSelected.coerceIn(centers.indices)]
                                val clamped = x.coerceIn(centers.first(), centers.last())
                                scope.launch {
                                    pillCenter.snapTo(clamped)
                                    pillOffset.snapTo(from - clamped)
                                    if (reduced) pillOffset.snapTo(0f) else pillOffset.animateTo(0f, BaseMotionSpecs.tabSlide())
                                }
                                scope.launch { if (reduced) lift.snapTo(1f) else lift.animateTo(1f, BaseMotionSpecs.tabBarLift()) }
                                barPill = true
                                slideAt = nearest(clamped, centers)
                                // Telegram picks the tab under the finger as soon as the slide starts.
                                slideAt?.let { if (it != currentSelected) pick(it) }
                                var lifted = true
                                while (true) {
                                    val e = awaitPointerEvent(PointerEventPass.Initial)
                                    val ch = e.changes.firstOrNull { it.id == down.id }
                                    e.changes.forEach { it.consume() }
                                    if (ch == null) {
                                        lifted = false
                                        break
                                    }
                                    val cx = ch.position.x.coerceIn(centers.first(), centers.last())
                                    pivot = pivotFor(ch.position.x, ch.position.y, size.width.toFloat(), size.height.toFloat())
                                    if (!ch.pressed) break
                                    scope.launch { pillCenter.snapTo(cx) }
                                    slideAt = nearest(cx, centers)
                                }
                                val end = slideAt ?: currentSelected
                                scope.launch {
                                    if (reduced) pillCenter.snapTo(centers[end]) else pillCenter.animateTo(centers[end], BaseMotionSpecs.tabSlide())
                                }
                                scope.launch { if (reduced) lift.snapTo(0f) else lift.animateTo(0f, BaseMotionSpecs.tabBarLift()) }
                                if (lifted) {
                                    if (end == currentSelected) repick?.invoke(end) else pick(end)
                                }
                                slideAt = null
                                restore = scope.launch {
                                    delay(BaseMotionSpecs.TabSlideRestoreMillis)
                                    barPill = false
                                }
                            }
                        }
                    }
                    .selectableGroup(),
            ) {
                items.fastForEachIndexed { index, item ->
                    FloatingTab(
                        item = item,
                        active = if (gesture.isNaN()) index == shown else index == gesture.roundToInt(),
                        override = if (gesture.isNaN()) Float.NaN else (1f - abs(index - gesture)).coerceAtLeast(0f),
                        width = with(density) { widths.tabs[index].toDp() },
                        small = widths.small,
                        ownPill = !barPill,
                        onClick = {
                            if (index == currentSelected) repick?.invoke(index) else pick(index)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingTab(
    item: FloatingNavigationItem,
    active: Boolean,
    width: Dp,
    small: Boolean,
    ownPill: Boolean,
    onClick: () -> Unit,
    override: Float = Float.NaN,
) {
    val c = BaseTheme.colors
    val reduced = BaseTheme.reducedMotion
    // Telegram's pick: the pill grows in and the colors and icon cross over in 320, decelerating. A tap during it is never
    // held back: the next pick animates from wherever this one is.
    val animated by animateFloatAsState(if (active) 1f else 0f, BaseMotionSpecs.orSnap(reduced, BaseMotionSpecs.tabSelect()), label = "tab")
    val picked = if (override.isNaN()) animated else override
    val hasCounter = !item.counter.isNullOrEmpty()
    val counterShown by animateFloatAsState(if (hasCounter) 1f else 0f, BaseMotionSpecs.orSnap(reduced, BaseMotionSpecs.tabCounter()), label = "counter")
    val counterError by animateFloatAsState(if (item.counterError) 1f else 0f, BaseMotionSpecs.orSnap(reduced, BaseMotionSpecs.tabCounter()), label = "error")
    // The last count shown, so that it can shrink away with its text.
    val lastCounter = remember { arrayOf("") }
    if (hasCounter) lastCounter[0] = item.counter.orEmpty()
    val source = remember { MutableInteractionSource() }
    // Telegram blends its tab colors channel by channel in sRGB (ColorUtils.blendARGB), from the gray of a tab not picked
    // to the color of the picked one. Compose's lerp goes through Oklab, which takes another path between the two.
    val ink = blendSrgb(c.contentTertiary, c.contentPrimary, picked)
    val style = BaseTheme.typography.labelXSmall.let {
        val sized = if (small) it.copy(fontSize = SmallLabel) else it
        sized.copy(fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium, color = ink)
    }
    Box(
        Modifier
            .width(width)
            .height(BaseSizing.scale1200)
            .drawBehind {
                if (ownPill && picked > 0f) {
                    // Telegram's pill: grows from 60% while it fades in, decelerating.
                    val alpha = 1f - (1f - picked) * (1f - picked)
                    val s = lerp(BaseMotionSpecs.TabPillStartScale, 1f, picked)
                    val w = size.width * s
                    val h = size.height * s
                    drawRoundRect(
                        c.contentPrimary.copy(alpha = BaseMotionSpecs.TabPillAlpha * alpha),
                        Offset((size.width - w) / 2f, (size.height - h) / 2f),
                        Size(w, h),
                        CornerRadius(minOf(w, h) / 2f),
                    )
                }
            }
            .singleTouch()
            .selectable(active, source, null, true, Role.Tab, onClick = withClickSound(onClick))
            .then(
                if (item.onLongClick != null) {
                    Modifier.pointerInput(item.onLongClick) {
                        awaitPointerEventScope {
                            while (true) {
                                val down = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.pressed && !it.previousPressed } ?: continue
                                val held = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                                    while (true) {
                                        val e = awaitPointerEvent(PointerEventPass.Initial)
                                        val ch = e.changes.firstOrNull { it.id == down.id } ?: return@withTimeoutOrNull false
                                        if (!ch.pressed) return@withTimeoutOrNull false
                                    }
                                    @Suppress("UNREACHABLE_CODE") false
                                }
                                if (held != null) continue
                                item.onLongClick.invoke()
                                // The rest of this touch belongs to the menu, not to a click.
                                while (true) {
                                    val e = awaitPointerEvent(PointerEventPass.Initial)
                                    e.changes.forEach { it.consume() }
                                    if (e.changes.none { it.pressed }) break
                                }
                            }
                        }
                    }
                } else {
                    Modifier
                },
            )
            .semantics { if (hasCounter && item.counterDescription != null) contentDescription = "${item.label}, ${item.counterDescription}" },
        Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box {
                // Telegram's tab icons turn from outline to filled as the tab is picked, over the pick's 320.
                if (item.selectedIcon === item.icon || picked <= 0f) {
                    Icon(item.icon, null, Modifier.align(Alignment.Center).size(BaseSizing.scale800), tint = ink)
                } else {
                    Icon(item.icon, null, Modifier.align(Alignment.Center).size(BaseSizing.scale800).graphicsLayer { alpha = 1f - picked }, tint = ink)
                    Icon(item.selectedIcon, null, Modifier.align(Alignment.Center).size(BaseSizing.scale800).graphicsLayer { alpha = picked }, tint = ink)
                }
                if (counterShown > 0f) {
                    Counter(lastCounter[0], counterShown, counterError, Modifier.align(Alignment.TopCenter))
                }
            }
            Spacer(Modifier.height(BaseSizing.scale0))
            Text(item.label, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = BaseSizing.scale100))
        }
    }
}

/** Telegram's count on a tab: a round box, cut out of what is under it by a ring of the bar's color. */
@Composable
private fun Counter(text: String, shown: Float, error: Float, modifier: Modifier) {
    val c = BaseTheme.colors
    val fill = blendSrgb(c.backgroundAccent, c.backgroundNegative, error)
    val style = BaseTheme.typography.labelXSmall.copy(fontSize = SmallLabel, color = c.contentOnColor)
    Box(
        modifier
            // Telegram's place: its middle 11 right of the icon's middle, near the top of the tab.
            .graphicsLayer {
                translationX = 11.dp.toPx()
                scaleX = shown
                scaleY = shown
            }
            .background(c.backgroundPrimary, RoundedCornerShape(50))
            .padding(BaseSizing.scale0 / 2)
            .background(fill, RoundedCornerShape(50))
            .height(BaseSizing.scale600)
            .widthIn(min = BaseSizing.scale600)
            .padding(horizontal = BaseSizing.scale100),
        Alignment.Center,
    ) {
        RollingText(text, 0) { piece, m -> Text(piece, style = style, modifier = m, maxLines = 1) }
    }
}

/** Telegram keeps its tabs to 328 wide, plus its inset. */
private val MaxBarWidth = 336.dp

/** Telegram's last pass sets the labels at 10. */
private val SmallLabel = 10.sp

/** Telegram's paddings around a label, from the first pass to the last: 16, 8, 4. */
private val PassPaddings = listOf(BaseSizing.scale600, BaseSizing.scale300, BaseSizing.scale100)

private class TabWidths(val tabs: List<Float>, val small: Boolean)

/** Telegram's measure of the main tabs. */
private fun fit(
    labels: List<String>,
    room: Float,
    density: androidx.compose.ui.unit.Density,
    measure: (String, Boolean) -> Float,
): TabWidths {
    var chosen = PassPaddings.lastIndex
    for (pass in PassPaddings.indices) {
        val small = pass == PassPaddings.lastIndex
        val padding = with(density) { PassPaddings[pass].toPx() }
        val total = labels.sumOf { (measure(it, small) + padding * 2).toDouble() }
        if (total <= room) {
            chosen = pass
            break
        }
    }
    val small = chosen == PassPaddings.lastIndex
    val padding = with(density) { PassPaddings[chosen].toPx() }
    val natural = labels.map { ceil(measure(it, small)) + padding * 2 }
    val equal = room / labels.size
    // Tabs whose label fits an equal share take a share of what is left; the others keep their own width.
    var weights = natural.map { if (it > equal) 0 else 1 }
    if (weights.sum() == 0) weights = natural.map { 1 }
    val fixed = natural.filterIndexed { i, _ -> weights[i] == 0 }.sum()
    val share = ((room - fixed) / weights.sum()).coerceAtLeast(0f)
    return TabWidths(natural.mapIndexed { i, w -> if (weights[i] == 1) share else minOf(w, room) }, small)
}

private fun nearest(x: Float, centers: List<Float>): Int {
    var best = -1
    var distance = Float.MAX_VALUE
    centers.forEachIndexed { i, c ->
        val d = abs(c - x)
        if (d < distance) {
            distance = d
            best = i
        }
    }
    return best
}

/** Telegram's selector width between two tabs: from the width of one to the other's as the finger goes. */
private fun widthAt(x: Float, centers: List<Float>, widths: List<Float>): Float {
    if (centers.isEmpty()) return 0f
    val right = centers.indexOfFirst { it >= x }.let { if (it < 0) centers.lastIndex else it }
    val left = (right - 1).coerceAtLeast(0).let { if (centers[right] <= x) right else it }
    if (left == right || centers[right] == centers[left]) return widths[right]
    val t = ((x - centers[left]) / (centers[right] - centers[left])).coerceIn(0f, 1f)
    return lerp(widths[left], widths[right], t)
}

/** Telegram's pivot for the bar's lift: toward the finger, further out as it nears the edge, and three times as far up or down. */
private fun pivotFor(x: Float, y: Float, w: Float, h: Float): TransformOrigin {
    if (w <= 0f || h <= 0f) return TransformOrigin.Center
    val cx = w / 2f
    val cy = h / 2f
    val dx = x - cx
    val dy = y - cy
    val nx = dx / cx
    val ny = dy / cy
    val r = sqrt(nx * nx + ny * ny)
    var px = cx
    var py = cy
    if (r > 1e-4f) {
        val scale = 1.5f * r / (r + 0.5f) / r
        px = cx + dx * scale
        py = cy + dy * scale
    }
    py = cy + (py - cy) * 3f
    return TransformOrigin(px / w, py / h)
}

/** Telegram's ColorUtils.blendARGB: each channel of the sRGB color, alpha too, mixed in a straight line. */
private fun blendSrgb(from: Color, to: Color, fraction: Float): Color {
    val f = fraction.coerceIn(0f, 1f)
    return Color(
        red = from.red + (to.red - from.red) * f,
        green = from.green + (to.green - from.green) * f,
        blue = from.blue + (to.blue - from.blue) * f,
        alpha = from.alpha + (to.alpha - from.alpha) * f,
    )
}

// Telegram's BlurredBackgroundProviderImpl.mainTabs, light and dark.
private val TabBarShadowLight = Color(0x20000000)
private val TabBarShadowDark = Color(0x04FFFFFF)
private val TabBarRimTopLight = Color(0x11000000)
private val TabBarRimBottomLight = Color(0x20000000)
private val TabBarRimTopDark = Color(0x06FFFFFF)
private val TabBarRimBottomDark = Color(0x11FFFFFF)

// Telegram's BlurredBackgroundWithFadeDrawable as MainTabsActivity sets it: 0, 0x60, 0xB0 and 0xE8 of 285, evenly spaced.
private val TabBarFadeHeight = 60.dp
private val TabBarFade = floatArrayOf(0f, 0.337f, 0.618f, 0.814f)
