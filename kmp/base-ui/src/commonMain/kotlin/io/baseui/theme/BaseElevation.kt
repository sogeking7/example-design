package io.baseui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.shadow.DropShadowPainter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.baseui.foundation.freeze
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/** Shadow tokens (Elevation 1.0). Apply one with [baseShadow]. */
public enum class BaseElevation(internal val y: Dp, internal val blur: Dp, internal val alpha: Float) {
    /** Content scrolls behind the bottom of the surface: sheet headers, full-screen modals, button docks. */
    ShallowAbove((-4).dp, 16.dp, 0.12f),

    /** Dialogs, menus, popovers, calendars and floating buttons. */
    ShallowBelow(4.dp, 16.dp, 0.12f),

    /** A stronger shadow cast upwards. */
    DeepAbove((-16).dp, 48.dp, 0.22f),

    /** Components that need strong hierarchy: tooltips and snackbars. */
    DeepBelow(16.dp, 48.dp, 0.22f),
}

/**
 * Draws the shadow of [elevation] behind the element. Place it before `background` and `clip`.
 *
 * Base 1.0 supports shadows in light mode only, so this draws nothing in a dark theme.
 *
 * The shadow is blurred once and reused, also while the element changes size. Compose's own `dropShadow` blurs again
 * for each new size, and on iOS even on each frame, on the CPU and the main thread: animations near a shadow stuttered,
 * and a sheet that shrank above the keyboard did too. See [ShadowCache].
 */
@Composable
public fun Modifier.baseShadow(elevation: BaseElevation, shape: Shape): Modifier =
    if (!BaseTheme.colors.isLight) {
        this
    } else {
        cachedDropShadow(
            shape,
            Shadow(radius = elevation.blur, color = Color.Black, offset = DpOffset(0.dp, elevation.y), alpha = elevation.alpha),
        )
    }

/**
 * Draws [shadow] behind the element like Compose's `dropShadow`, but blurs it only once, on every platform. See
 * [ShadowCache].
 *
 * Use it for shadows that are not one of the [BaseElevation] tokens, such as the thumbs of a slider or a switch. Do not
 * call `dropShadow` or `innerShadow` anywhere else: on iOS they blur on the CPU each frame. `ShadowRuleTest` checks this.
 */
internal fun Modifier.cachedDropShadow(shape: Shape, shadow: Shadow): Modifier = this then CachedShadowElement(shape, shadow)

private data class CachedShadowElement(val shape: Shape, val shadow: Shadow) : ModifierNodeElement<CachedShadowNode>() {
    override fun create(): CachedShadowNode = CachedShadowNode(ShadowCache(shape, shadow))

    override fun update(node: CachedShadowNode) = node.update(shape, shadow)

    override fun InspectorInfo.inspectableProperties() {
        name = "baseShadow"
        properties["shape"] = shape
        properties["shadow"] = shadow
    }
}

private class CachedShadowNode(private var cache: ShadowCache) : Modifier.Node(), DrawModifierNode {
    fun update(shape: Shape, shadow: Shadow) {
        if (cache.shape == shape && cache.shadow == shadow) return
        cache = ShadowCache(shape, shadow)
        invalidateDraw()
    }

    override fun onDetach() = cache.clear()

    override fun ContentDrawScope.draw() {
        with(cache) { drawShadow() }
        drawContent()
    }
}

/**
 * The blurred shadow of one shape, drawn from a bitmap that is blurred once.
 *
 * Away from the corners the shadow of a straight edge is the same at every point of that edge. So for a shape with
 * corners the bitmap holds the shadow of a small copy of the shape: the four corners, and one column and one row of
 * straight edge between them. Drawing stretches that column and that row to the size of the element. A sheet that
 * shrinks above the keyboard, or a snackbar that grows, then needs no new blur. Other shapes, and shadows with a brush,
 * keep a bitmap of their full size, blurred again when the size changes.
 */
internal class ShadowCache(val shape: Shape, val shadow: Shadow) {
    /** How many times the shadow was blurred. For tests. */
    var builds: Int = 0
        private set

    private var image: ImageBitmap? = null
    private var origin = IntOffset.Zero
    private var splitX = -1
    private var splitY = -1
    private var builtWidth = 0f
    private var builtHeight = 0f
    private var builtCorner = -1f
    private var builtDensity = 0f
    private var builtDirection = LayoutDirection.Ltr

    fun clear() {
        image = null
    }

    fun DrawScope.drawShadow() {
        if (size.width <= 0f || size.height <= 0f) return
        val corners = shape as? CornerBasedShape
        val stretches = shadow.brush == null && (corners != null || shape == RectangleShape)
        val topStart = corners?.topStart?.toPx(size, this) ?: 0f
        val topEnd = corners?.topEnd?.toPx(size, this) ?: 0f
        val bottomEnd = corners?.bottomEnd?.toPx(size, this) ?: 0f
        val bottomStart = corners?.bottomStart?.toPx(size, this) ?: 0f
        val corner = maxOf(topStart, topEnd, bottomEnd, bottomStart)
        // Past this distance from an edge the shadow is straight. The blur reaches about 1.7 radii: 2 leave a margin.
        val straight = ceil(corner + 2 * shadow.radius.toPx() + 2) + 1
        val side = 2 * straight + 1
        val width = if (stretches && size.width > side) side else size.width
        val height = if (stretches && size.height > side) side else size.height
        if (image == null || width != builtWidth || height != builtHeight || corner != builtCorner ||
            density != builtDensity || layoutDirection != builtDirection
        ) {
            val small = if (corners == null) {
                shape
            } else {
                corners.copy(CornerSize(topStart), CornerSize(topEnd), CornerSize(bottomEnd), CornerSize(bottomStart))
            }
            build(small, Size(width, height), straight)
            builtCorner = corner
        }
        val bitmap = image ?: return
        val stretchX = (size.width - width).roundToInt()
        val stretchY = (size.height - height).roundToInt()
        pieces(if (stretchX > 0) splitX else -1, bitmap.width, stretchX) { srcX, srcWidth, x, dstWidth ->
            pieces(if (stretchY > 0) splitY else -1, bitmap.height, stretchY) { srcY, srcHeight, y, dstHeight ->
                if (srcWidth > 0 && srcHeight > 0) {
                    drawImage(
                        bitmap,
                        srcOffset = IntOffset(srcX, srcY),
                        srcSize = IntSize(srcWidth, srcHeight),
                        dstOffset = IntOffset(origin.x + x, origin.y + y),
                        dstSize = IntSize(dstWidth, dstHeight),
                        filterQuality = FilterQuality.None,
                    )
                }
            }
        }
    }

    /** Renders the shadow of [small] into a bitmap that covers it, its offset and the reach of the blur. */
    private fun DrawScope.build(small: Shape, smallSize: Size, straight: Float) {
        val reach = shadow.radius.toPx() + shadow.spread.toPx()
        val x = shadow.offset.x.toPx()
        val y = shadow.offset.y.toPx()
        val left = floor(x - reach)
        val top = floor(y - reach)
        val width = (ceil(x + smallSize.width + reach) - left).toInt()
        val height = (ceil(y + smallSize.height + reach) - top).toInt()
        val bitmap = ImageBitmap(width, height)
        CanvasDrawScope().draw(this, layoutDirection, Canvas(bitmap), Size(width.toFloat(), height.toFloat())) {
            translate(-left, -top) { with(DropShadowPainter(small, shadow)) { draw(smallSize) } }
        }
        bitmap.freeze()
        image = bitmap
        origin = IntOffset(left.toInt(), top.toInt())
        // The column and the row of straight edge, in the bitmap.
        splitX = floor(straight + x - left).toInt()
        splitY = floor(straight + y - top).toInt()
        builtWidth = smallSize.width
        builtHeight = smallSize.height
        builtDensity = density
        builtDirection = layoutDirection
        builds++
    }
}

/**
 * Splits [length] pixels of the bitmap at [split] into what comes before, the one pixel at [split] stretched by
 * [stretch], and what comes after. Without a split the whole length is one piece.
 */
private inline fun pieces(split: Int, length: Int, stretch: Int, piece: (src: Int, srcLength: Int, dst: Int, dstLength: Int) -> Unit) {
    if (split < 0) {
        piece(0, length, 0, length)
        return
    }
    piece(0, split, 0, split)
    piece(split, 1, split, 1 + stretch)
    piece(split + 1, length - split - 1, split + 1 + stretch, length - split - 1)
}
