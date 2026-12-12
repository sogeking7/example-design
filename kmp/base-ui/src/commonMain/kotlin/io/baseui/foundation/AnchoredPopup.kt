package io.baseui.foundation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideIn
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
 * @param rises fades in fast and moves by 8 toward the anchor at the same time, as popovers do. With reduced motion it only
 *   fades in, in 100 ms.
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
    rises: Boolean = false,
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
        val step = with(density) { 8.dp.roundToPx() }
        val right = if (LocalLayoutDirection.current == LayoutDirection.Ltr) step else -step
        val approach = when (state.side) {
            PopupSide.Top -> IntOffset(0, -step)
            PopupSide.Bottom -> IntOffset(0, step)
            PopupSide.Start -> IntOffset(-right, 0)
            PopupSide.End -> IntOffset(right, 0)
        }
        AnimatedVisibility(
            visibleState = transition,
            enter = when {
                // Base's popover: opacity in 100 ms, linear, with 8 of movement in 400 ms, decelerating.
                rises && !BaseTheme.reducedMotion ->
                    fadeIn(linear(BaseMotion.timing100)) +
                        slideIn(tween(BaseMotion.timing400, easing = BaseMotion.easeDecelerate)) { approach }
                // Reduced motion replaces the movement with a crossfade of 100 ms.
                rises -> fadeIn(linear(BaseMotion.timing100))
                else -> fadeIn(linear(BaseMotion.timing200))
            },
            exit = fadeOut(linear(BaseMotion.timing100)),
        ) {
            val width = with(density) { state.anchorWidth.toDp() }
            val body = @Composable { color: Color ->
                Box(
                    Modifier
                        .then(if (isApplePlatform) Modifier else Modifier.softEdges())
                        .padding(horizontal = SideBleed, vertical = Bleed)
                        .then(if (matchAnchorWidth && state.anchorWidth > 0) Modifier.width(width) else Modifier)
                        .baseShadow(elevation, shape)
                        .drawBehind { if (pointer) drawPointer(state, color) }
                        .clip(shape)
                        .background(color)
                        .then(modifier),
                    propagateMinConstraints = matchAnchorWidth,
                ) { content() }
            }
            if (fill != null) body(fill) else BaseElevatedTheme { body(BaseTheme.colors.backgroundPrimary) }
        }
    }
}

/** Fades the shadow out before the window around a popup cuts it off. The pointer stays whole. */
private fun Modifier.softEdges(): Modifier = graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
    drawContent()
    val side = (SideBleed - PointerSize.height).toPx()
    val end = (Bleed - PointerSize.height).toPx()
    val fade = listOf(Color.Transparent, Color.Black)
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
