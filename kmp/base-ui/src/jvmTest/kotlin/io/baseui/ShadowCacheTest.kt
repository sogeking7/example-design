package io.baseui

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.shadow.DropShadowPainter
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.baseui.theme.ShadowCache
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The shadow of `baseShadow` stretches one small blurred bitmap to the size of the element. It must look exactly like
 * Compose's own shadow, and must not blur again while the element changes size: a sheet that shrank above the keyboard
 * blurred its whole shadow again on every frame, and lagged.
 */
class ShadowCacheTest {
    private val density = Density(2.625f)
    private val margin = 220

    // Full alpha, so that a wrong pixel shows clearly.
    private val above = Shadow(radius = 16.dp, color = Color.Black, offset = DpOffset(0.dp, (-4).dp))
    private val below = Shadow(radius = 48.dp, color = Color.Black, offset = DpOffset(0.dp, 16.dp))
    private val spread = Shadow(radius = 8.dp, color = Color.Black, spread = 4.dp, offset = DpOffset(3.dp, 5.dp))

    @Test
    fun stretchedShadowLooksLikeComposeShadow() {
        val cases = listOf(
            Triple(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp), Size(1080f, 1300f), above),
            Triple(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp), Size(1080f, 731f), above),
            Triple(RoundedCornerShape(12.dp), Size(900f, 150f), below),
            Triple(RoundedCornerShape(50), Size(500f, 120f), above),
            Triple(RectangleShape, Size(600f, 640f), spread),
            Triple(CircleShape, Size(100f, 100f), spread),
        )
        for ((shape, size, shadow) in cases) {
            for (direction in LayoutDirection.entries) {
                val expected = render(size, direction) { with(DropShadowPainter(shape, shadow)) { draw(this@render.size) } }
                val actual = render(size, direction) { with(ShadowCache(shape, shadow)) { drawShadow() } }
                assertTrue(expected.any { it ushr 24 > 100 }, "Compose drew no shadow for $shape at $size")
                val worst = expected.indices.maxOf { channelDifference(expected[it], actual[it]) }
                assertTrue(worst <= 3, "$shape at $size, $direction: a pixel differs by $worst of 255")
            }
        }
    }

    @Test
    fun resizingDoesNotBlurAgain() {
        val cache = ShadowCache(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp), above)
        // A sheet that shrinks above the keyboard, then a snackbar that grows.
        for (height in 1300 downTo 700 step 25) render(Size(1080f, height.toFloat())) { with(cache) { drawShadow() } }
        assertEquals(1, cache.builds)

        val wide = ShadowCache(RoundedCornerShape(12.dp), below)
        for (width in 600..1000 step 40) render(Size(width.toFloat(), 150f)) { with(wide) { drawShadow() } }
        assertEquals(1, wide.builds)
    }

    /** Draws [draw] for an element of [size], with room around it for the shadow, and returns the pixels. */
    private fun render(size: Size, direction: LayoutDirection = LayoutDirection.Ltr, draw: DrawScope.() -> Unit): IntArray {
        val bitmap = ImageBitmap(size.width.toInt() + 2 * margin, size.height.toInt() + 2 * margin)
        val canvas = Canvas(bitmap)
        canvas.translate(margin.toFloat(), margin.toFloat())
        CanvasDrawScope().draw(density, direction, canvas, size, draw)
        return IntArray(bitmap.width * bitmap.height).also { bitmap.readPixels(it) }
    }

    private fun channelDifference(a: Int, b: Int): Int =
        (0..24 step 8).maxOf { shift -> abs((a shr shift and 0xFF) - (b shr shift and 0xFF)) }
}
