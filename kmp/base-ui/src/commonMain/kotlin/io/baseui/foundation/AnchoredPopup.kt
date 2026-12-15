package io.baseui.foundation

import io.baseui.theme.BaseLightPrimitives
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.baseui.theme.BaseElevatedTheme
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseTheme
import io.baseui.theme.baseShadow
import io.baseui.theme.linear

/** The side of the anchor a popup opens on. It flips to the opposite side when there is no room. */
public enum class PopupSide {
    Top,
    Bottom,
    Start,
    End,
}

// Room around the popup body for its shadow and pointer: popups clip to their window.
private val Bleed = 24.dp
private val SideBleed = 16.dp
private val PointerSize = DpSize(16.dp, 8.dp)
private val ScreenMargin = 16.dp

/**
 * Shows [content] next to the layout that calls it, in a popup with Base's shape, shadow and pointer.
 *
 * @param gap space between the anchor and the popup or its pointer.
 * @param fill background, or null for an elevated surface.
 * @param pointer draws a small triangle that points at the center of the anchor.
 * @param alignStart lines up the start edges instead of the centers.
 * @param matchAnchorWidth makes the popup as wide as the anchor.
 * @param dismissOnClickOutside whether a tap elsewhere closes it.
 * @param grows grows out of its pointer from half its size while it fades in, and shrinks back when it leaves, as
 *   Telegram's hints do: 350 in, curve 0.23, 1, 0.32, 1, and 150 out. With reduced motion it only fades.
 * @param unfolds opens as Telegram's popup menus: the box unfolds from the side of the anchor while it fades in, over 150
 *   and 16 more for each of [options], and the options inside come in one after another (see [LocalPopupReveal]). It
 *   closes in 150, moving 5 back toward the anchor while it fades out. With reduced motion it only fades.
 */
@Composable
internal fun AnchoredPopup(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    side: PopupSide,
    gap: Dp,
    shape: Shape,
    elevation: BaseElevation,
    modifier: Modifier = Modifier,
    fill: Color? = null,
    pointer: Boolean = false,
    alignStart: Boolean = false,
    matchAnchorWidth: Boolean = false,
    focusable: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    grows: Boolean = false,
    unfolds: Boolean = false,
    options: Int = 5,
    content: @Composable () -> Unit,
) {
    val transition = remember { MutableTransitionState(false) }
    transition.targetState = visible
    if (!transition.currentState && !transition.targetState && transition.isIdle) return

    val density = LocalDensity.current
    val state = remember { PopupGeometry() }
    val provider = remember(density, side, gap, pointer, alignStart) {
        AnchorPositionProvider(
            side = side,
            bleed = with(density) { IntOffset(SideBleed.roundToPx(), Bleed.roundToPx()) },
            gap = with(density) { (gap + if (pointer) PointerSize.height else 0.dp).roundToPx() },
            margin = with(density) { ScreenMargin.roundToPx() },
            alignStart = alignStart,
            geometry = state,
        )
    }
    Popup(
        popupPositionProvider = provider,
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = focusable, dismissOnClickOutside = dismissOnClickOutside, clippingEnabled = false),
    ) {
        val reduced = BaseTheme.reducedMotion
        AnimatedVisibility(
            visibleState = transition,
            enter = when {
                // The reveal is drawn by the box itself, from the progress below.
                unfolds && !reduced -> EnterTransition.None
                // Telegram's hint: fades in while it grows, below.
                grows && !reduced -> fadeIn(BaseMotionSpecs.hintShow())
                // Reduced motion replaces the movement with a crossfade of 100 ms.
                grows -> fadeIn(linear(BaseMotion.timing100))
                else -> fadeIn(linear(BaseMotion.timing200))
            },
            exit = when {
                unfolds && !reduced -> fadeOut(tween(1, BaseMotion.timing150))
                grows && !reduced -> fadeOut(BaseMotionSpecs.hintHide())
                else -> fadeOut(linear(BaseMotion.timing100))
            },
        ) {
            // How far a Telegram menu is open, 0 to 1: the box unfolds with it, the options take their part of it.
            val reveal = if (unfolds && !reduced) {
                this.transition.animateFloat(
                    transitionSpec = {
                        if (targetState == EnterExitState.Visible) BaseMotionSpecs.menuOpen(options) else BaseMotionSpecs.menuClose()
                    },
                    label = "reveal",
                ) { if (it == EnterExitState.Visible) 1f else 0f }
            } else {
                null
            }
            val grown = if (grows && !reduced) {
                this.transition.animateFloat(
                    transitionSpec = {
                        if (targetState == EnterExitState.Visible) BaseMotionSpecs.hintShow() else BaseMotionSpecs.hintHide()
                    },
                    label = "grown",
                ) { if (it == EnterExitState.Visible) 1f else BaseMotionSpecs.HintStartScale }
            } else {
                null
            }
            val closing = { this.transition.targetState == EnterExitState.PostExit }
            val fromBelow = state.side == PopupSide.Top
            val width = with(density) { state.anchorWidth.toDp() }
            val body = @Composable { color: Color ->
                Box(
                    Modifier
                        .then(if (isApplePlatform) Modifier else Modifier.softEdges())
                        .padding(horizontal = SideBleed, vertical = Bleed)
                        .then(if (matchAnchorWidth && state.anchorWidth > 0) Modifier.width(width) else Modifier)
                        .then(
                            if (grown == null) {
                                Modifier
                            } else {
                                Modifier.graphicsLayer {
                                    scaleX = grown.value
                                    scaleY = grown.value
                                    // It grows out of its pointer, which sits on the side facing the anchor.
                                    val along = Offset(
                                        (state.anchorCenter.x / size.width).coerceIn(0f, 1f),
                                        (state.anchorCenter.y / size.height).coerceIn(0f, 1f),
                                    )
                                    transformOrigin = when (state.side) {
                                        PopupSide.Top -> TransformOrigin(along.x, 1f)
                                        PopupSide.Bottom -> TransformOrigin(along.x, 0f)
                                        PopupSide.Start -> TransformOrigin(1f, along.y)
                                        PopupSide.End -> TransformOrigin(0f, along.y)
                                    }
                                }
                            },
                        )
                        .then(
                            if (reveal == null) {
                                Modifier
                            } else {
                                Modifier.graphicsLayer {
                                    val p = reveal.value
                                    alpha = p
                                    if (closing()) {
                                        val back = BaseMotionSpecs.MenuCloseShift.toPx() * (1f - p)
                                        translationY = if (fromBelow) back else -back
                                    }
                                }.drawWithContent {
                                    if (closing()) {
                                        drawContent()
                                    } else {
                                        // The box unfolds from its anchor's side: only the part that is open draws.
                                        val open = size.height * reveal.value
                                        if (fromBelow) clipRect(top = size.height - open) { this@drawWithContent.drawContent() }
                                        else clipRect(bottom = open) { this@drawWithContent.drawContent() }
                                    }
                                }
                            },
                        )
                        .baseShadow(elevation, shape)
                        .drawBehind { if (pointer) drawPointer(state, color) }
                        .clip(shape)
                        .background(color)
                        .then(modifier),
                    propagateMinConstraints = matchAnchorWidth,
                ) { content() }
            }
            val provided = remember(reveal) {
                reveal?.let { r -> PopupReveal({ r.value }, closing, fromBelow) }
            }
            CompositionLocalProvider(LocalPopupReveal provides provided) {
                if (fill != null) body(fill) else BaseElevatedTheme { body(BaseTheme.colors.backgroundPrimary) }
            }
        }
    }
}

/**
 * How far a popup that [AnchoredPopup] unfolds is open, for the parts inside that come in one after another, as the
 * options of a menu. Read [progress] while drawing. [closing] is true while it leaves, then the parts do not move alone.
 */
internal class PopupReveal(val progress: () -> Float, val closing: () -> Boolean, val fromBelow: Boolean)

internal val LocalPopupReveal = staticCompositionLocalOf<PopupReveal?> { null }

/** Fades the shadow out before the window around a popup cuts it off. The pointer stays whole. */
private fun Modifier.softEdges(): Modifier = graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
    drawContent()
    val side = (SideBleed - PointerSize.height).toPx()
    val end = (Bleed - PointerSize.height).toPx()
    val fade = listOf(Color.Transparent, BaseLightPrimitives.black)
    fun strip(brush: Brush, at: Offset, size: Size) = drawRect(brush, at, size, blendMode = BlendMode.DstIn)
    strip(Brush.horizontalGradient(fade, 0f, side), Offset.Zero, Size(side, size.height))
    strip(Brush.horizontalGradient(fade, size.width, size.width - side), Offset(size.width - side, 0f), Size(side, size.height))
    strip(Brush.verticalGradient(fade, 0f, end), Offset.Zero, Size(size.width, end))
    strip(Brush.verticalGradient(fade, size.height, size.height - end), Offset(0f, size.height - end), Size(size.width, end))
}

private class PopupGeometry {
    var side by mutableStateOf(PopupSide.Bottom)

    /** Center of the anchor, relative to the popup body. */
    var anchorCenter by mutableStateOf(IntOffset.Zero)
    var anchorWidth by mutableStateOf(0)
}

private class AnchorPositionProvider(
    private val side: PopupSide,
    private val bleed: IntOffset,
    private val gap: Int,
    private val margin: Int,
    private val alignStart: Boolean,
    private val geometry: PopupGeometry,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val width = popupContentSize.width - 2 * bleed.x
        val height = popupContentSize.height - 2 * bleed.y
        val ltr = layoutDirection == LayoutDirection.Ltr
        val above = anchorBounds.top - gap - height
        val below = anchorBounds.bottom + gap
        val before = anchorBounds.left - gap - width
        val after = anchorBounds.right + gap
        val fitsAbove = above >= margin
        val fitsBelow = below + height <= windowSize.height - margin
        val fitsLeft = before >= margin
        val fitsRight = after + width <= windowSize.width - margin
        val left = (side == PopupSide.Start) == ltr
        val placed = when (side) {
            PopupSide.Top -> if (fitsAbove || !fitsBelow) PopupSide.Top else PopupSide.Bottom
            PopupSide.Bottom -> if (fitsBelow || !fitsAbove) PopupSide.Bottom else PopupSide.Top
            else -> {
                val useLeft = if (left) fitsLeft || !fitsRight else !fitsRight && fitsLeft
                if (useLeft == ltr) PopupSide.Start else PopupSide.End
            }
        }
        val vertical = placed == PopupSide.Top || placed == PopupSide.Bottom
        val x = when {
            !vertical -> if ((placed == PopupSide.Start) == ltr) before else after
            alignStart -> if (ltr) anchorBounds.left else anchorBounds.right - width
            else -> anchorBounds.center.x - width / 2
        }
        val y = when (placed) {
            PopupSide.Top -> above
            PopupSide.Bottom -> below
            else -> anchorBounds.center.y - height / 2
        }
        val minX = if (alignStart) minOf(margin, anchorBounds.left) else margin
        val clampedX = x.coerceIn(minX, maxOf(minX, windowSize.width - margin - width))
        val clampedY = if (vertical) y else y.coerceIn(margin, maxOf(margin, windowSize.height - margin - height))
        geometry.side = if (vertical || ltr) placed else if (placed == PopupSide.Start) PopupSide.End else PopupSide.Start
        geometry.anchorCenter = IntOffset(anchorBounds.center.x - clampedX, anchorBounds.center.y - clampedY)
        geometry.anchorWidth = anchorBounds.width
        return IntOffset(clampedX - bleed.x, clampedY - bleed.y)
    }
}

/** Draws the triangle just outside the body. [PopupGeometry.side] is physical here: Start means left. */
private fun DrawScope.drawPointer(state: PopupGeometry, color: Color) {
    val half = PointerSize.width.toPx() / 2
    val depth = PointerSize.height.toPx()
    val inset = half + 8.dp.toPx()
    val x = state.anchorCenter.x.toFloat().coerceIn(inset, maxOf(inset, size.width - inset))
    val y = state.anchorCenter.y.toFloat().coerceIn(inset, maxOf(inset, size.height - inset))
    val path = Path()
    when (state.side) {
        PopupSide.Bottom -> path.triangle(x - half, 1f, x, -depth, x + half, 1f)
        PopupSide.Top -> path.triangle(x - half, size.height - 1f, x, size.height + depth, x + half, size.height - 1f)
        PopupSide.End -> path.triangle(1f, y - half, -depth, y, 1f, y + half)
        PopupSide.Start -> path.triangle(size.width - 1f, y - half, size.width + depth, y, size.width - 1f, y + half)
    }
    drawPath(path, color)
}

private fun Path.triangle(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) {
    moveTo(x1, y1)
    lineTo(x2, y2)
    lineTo(x3, y3)
    close()
}

/**
 * Dims the whole window except for a hole around [target], which draws the eye to one element.
 *
 * @param target bounds of the element in the window, with the room to leave around it.
 */
@Composable
internal fun Spotlight(visible: Boolean, target: Rect, radius: Dp) {
    val transition = remember { MutableTransitionState(false) }
    transition.targetState = visible
    if (!transition.currentState && !transition.targetState && transition.isIdle) return
    val window = LocalWindowInfo.current.containerSize
    val color = BaseTheme.colors.backgroundOverlay
    Popup(WindowOrigin, properties = WholeWindow) {
        AnimatedVisibility(transition, enter = fadeIn(linear(BaseMotion.timing100)), exit = fadeOut(linear(BaseMotion.timing100))) {
            Spacer(
                with(LocalDensity.current) { Modifier.size(window.width.toDp(), window.height.toDp()) }
                    .drawBehind {
                        val path = Path().apply {
                            fillType = PathFillType.EvenOdd
                            addRect(Rect(Offset.Zero, size))
                            addRoundRect(RoundRect(target, CornerRadius(radius.toPx())))
                        }
                        drawPath(path, color)
                    }
                    .pointerInput(Unit) { detectTapGestures {} },
            )
        }
    }
}

/** For a popup that covers the whole window, system bars included, and takes no focus. */
internal expect val WholeWindow: PopupProperties

private object WindowOrigin : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset =
        IntOffset.Zero
}
