package io.baseui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runDesktopComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.baseui.theme.BaseTheme
import java.awt.Color
import java.awt.Font
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.test.Test

/**
 * Films a long press and a quick tap of everything that can be tapped in the catalog, frame by frame.
 *
 * It runs only when asked: `./gradlew :catalog:shared:jvmTest -Pfilm=<folder> [-PfilmPages=Button,Tag] [-PfilmDark=true] --rerun`.
 * For every page it writes a picture with one row per element and a table with what changed in each frame.
 */
@OptIn(ExperimentalTestApi::class)
class PressFilm {
    @Test
    fun film() {
        val out = File(System.getProperty("film") ?: return).apply { mkdirs() }
        val only = System.getProperty("filmPages")?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }
        val dark = System.getProperty("filmDark") == "true"
        val table = File(out, "presses${if (dark) "-dark" else ""}.tsv")
        table.writeText("page\tindex\tlabel\tdisabled\tlayer when held\tshare at the first frame\tflash\ttap shows\tchanged after the tap\n")
        for (page in demos.filter { it.group != "Lab" && (only == null || it.name in only) }) filmPage(page, out, dark, table)
    }
}

/** Phones are in touch mode: the keyboard focus ring stays off. */
private object TouchScreen : InputModeManager {
    override val inputMode: InputMode = InputMode.Touch
    override fun requestInputMode(inputMode: InputMode): Boolean = false
}

private const val WIDTH = 780
private const val HEIGHT = 4000

/** Moments of a long press, in ms from the touch, and of a quick tap, after the lift. */
private val held = listOf("before" to -1, "16" to 16, "100" to 100, "300 held" to 300)
private val lifted = listOf("lift+16" to 16, "lift+150" to 150, "lift+700" to 700)
private val tapped = listOf("tap+16" to 16, "tap+120" to 120, "tap+260" to 260)

@OptIn(ExperimentalTestApi::class)
private fun filmPage(page: Demo, out: File, dark: Boolean, table: File) = runDesktopComposeUiTest(WIDTH, HEIGHT) {
    var round by mutableIntStateOf(0)
    mainClock.autoAdvance = false
    setContent {
        CompositionLocalProvider(LocalDensity provides Density(2f), LocalInputModeManager provides TouchScreen) {
            BaseTheme(darkTheme = dark) {
                Box(Modifier.fillMaxSize().background(BaseTheme.colors.backgroundPrimary).padding(vertical = 16.dp)) {
                    key(round) { DemoContent(page) }
                }
            }
        }
    }
    fun fresh() {
        round++
        mainClock.advanceTimeBy(1200)
    }
    fun nodes() = onAllNodes(hasClickAction(), useUnmergedTree = true).fetchSemanticsNodes()
    // Only the part around the element is kept, copied, so that the whole page does not stay in memory.
    var area = java.awt.Rectangle()
    fun shot(): BufferedImage {
        val page = onAllNodes(isRoot()).onFirst().captureToImage().toAwtImage()
        return BufferedImage(area.width, area.height, BufferedImage.TYPE_INT_RGB).apply {
            createGraphics().run { drawImage(page.getSubimage(area.x, area.y, area.width, area.height), 0, 0, null); dispose() }
        }
    }
    fresh()
    val count = nodes().size
    val rows = mutableListOf<Pair<String, List<BufferedImage>>>()
    for (index in 0 until count) {
        fresh()
        val node = nodes().getOrNull(index) ?: continue
        val box = node.boundsInRoot
        if (box.width < 1f || box.height < 1f || box.bottom > HEIGHT || box.right > WIDTH) continue
        area = java.awt.Rectangle(
            max(0, box.left.toInt() - 16), max(0, box.top.toInt() - 16),
            min(WIDTH, box.right.toInt() + 16) - max(0, box.left.toInt() - 16),
            min(HEIGHT, box.bottom.toInt() + 16) - max(0, box.top.toInt() - 16),
        )
        val inner = java.awt.Rectangle(box.left.toInt() - area.x, box.top.toInt() - area.y, box.width.toInt(), box.height.toInt())
        val centre = Offset(box.width / 2, box.height / 2)
        val frames = mutableListOf<BufferedImage>()
        // A long press.
        val target = onAllNodes(hasClickAction(), useUnmergedTree = true)[index]
        var clock = 0
        frames += shot()
        target.performTouchInput { down(centre) }
        for ((_, at) in held.drop(1)) {
            mainClock.advanceTimeBy((at - clock).toLong()); clock = at; frames += shot()
        }
        target.performTouchInput { up() }
        clock = 0
        for ((_, at) in lifted) {
            mainClock.advanceTimeBy((at - clock).toLong()); clock = at; frames += shot()
        }
        // A quick tap, on a fresh page.
        fresh()
        val again = onAllNodes(hasClickAction(), useUnmergedTree = true)[index]
        again.performTouchInput { down(centre) }
        mainClock.advanceTimeBy(50)
        again.performTouchInput { up() }
        clock = 0
        for ((_, at) in tapped) {
            mainClock.advanceTimeBy((at - clock).toLong()); clock = at; frames += shot()
        }
        val label = label(node)
        val disabled = node.config.getOrNull(SemanticsProperties.Disabled) != null
        val before = frames[0]
        val holding = frames[3]
        val layer = layer(before, holding, inner)
        val changedAtHold = changed(before, holding, inner)
        val share = if (changedAtHold == 0) 0.0 else changedBoth(before, frames[1], holding, inner).toDouble() / changedAtHold
        val flash = flash(before, frames[1], holding, inner)
        val tapShows = listOf(7, 8, 9).maxOf { changed(before, frames[it], inner) }
        val after = changed(before, frames[6], inner)
        table.appendText(
            "${page.name}\t$index\t$label\t$disabled\t$layer\t${"%.2f".format(share)}\t$flash\t$tapShows\t$after\n",
        )
        rows += "$index $label${if (disabled) " (disabled)" else ""}  ·  $layer" to frames
    }
    sheet(page.name + if (dark) " dark" else "", rows, File(out, page.name.lowercase().replace(' ', '-') + (if (dark) "-dark" else "") + ".png"))
}

private fun label(node: SemanticsNode): String {
    val words = mutableListOf<String>()
    fun collect(n: SemanticsNode) {
        n.config.getOrNull(SemanticsProperties.ContentDescription)?.let { words += it }
        n.config.getOrNull(SemanticsProperties.Text)?.let { list -> words += list.map { it.text } }
        n.children.forEach(::collect)
    }
    collect(node)
    val role = node.config.getOrNull(SemanticsProperties.Role)?.toString()
    return (words.distinct() + listOfNotNull(role)).joinToString(" / ").replace('\t', ' ').replace('\n', ' ').take(60).ifEmpty { "?" }
}

private fun rgb(image: BufferedImage, x: Int, y: Int) = image.getRGB(x, y).let { intArrayOf(it shr 16 and 255, it shr 8 and 255, it and 255) }

private fun differs(a: IntArray, b: IntArray, by: Int = 3) = (0..2).any { abs(a[it] - b[it]) > by }

private inline fun each(area: java.awt.Rectangle, block: (Int, Int) -> Unit) {
    for (y in max(0, area.y) until area.y + area.height) for (x in max(0, area.x) until area.x + area.width) block(x, y)
}

/** Pixels of [area] that differ between two frames. */
private fun changed(a: BufferedImage, b: BufferedImage, area: java.awt.Rectangle): Int {
    var n = 0
    each(area) { x, y -> if (differs(rgb(a, x, y), rgb(b, x, y))) n++ }
    return n
}

/** Pixels that changed by the first frame and are still changed when held. */
private fun changedBoth(before: BufferedImage, first: BufferedImage, held: BufferedImage, area: java.awt.Rectangle): Int {
    var n = 0
    each(area) { x, y ->
        val b = rgb(before, x, y)
        if (differs(b, rgb(first, x, y)) && differs(b, rgb(held, x, y))) n++
    }
    return n
}

/** Pixels that in the first frame are far from both the rest and the held look, as when a layer vanishes first. */
private fun flash(before: BufferedImage, first: BufferedImage, held: BufferedImage, area: java.awt.Rectangle): Int {
    var n = 0
    each(area) { x, y ->
        val f = rgb(first, x, y)
        if (differs(f, rgb(before, x, y), 12) && differs(f, rgb(held, x, y), 12)) n++
    }
    return n
}

/** The layer that pressing puts on the most common color of [area]: "black 8%", "white 20%" or "none". */
private fun layer(before: BufferedImage, held: BufferedImage, area: java.awt.Rectangle): String {
    val counts = HashMap<Int, Int>()
    each(area) { x, y -> counts.merge(before.getRGB(x, y) and 0xFFFFFF, 1, Int::plus) }
    val common = counts.maxByOrNull { it.value }?.key ?: return "none"
    // Where that color was, what it became.
    val became = HashMap<Int, Int>()
    each(area) { x, y -> if (before.getRGB(x, y) and 0xFFFFFF == common) became.merge(held.getRGB(x, y) and 0xFFFFFF, 1, Int::plus) }
    val after = became.maxByOrNull { it.value }?.key ?: return "none"
    if (after == common) return "none"
    val from = intArrayOf(common shr 16 and 255, common shr 8 and 255, common and 255)
    val to = intArrayOf(after shr 16 and 255, after shr 8 and 255, after and 255)
    val darker = to.sum() < from.sum()
    val alpha = (0..2).map {
        if (darker) (if (from[it] == 0) 0.0 else 1.0 - to[it].toDouble() / from[it])
        else (if (from[it] == 255) 0.0 else (to[it] - from[it]).toDouble() / (255 - from[it]))
    }.max()
    return "%s %d%% on #%06X".format(if (darker) "black" else "white", Math.round(alpha * 100), common)
}

private fun sheet(title: String, rows: List<Pair<String, List<BufferedImage>>>, file: File) {
    if (rows.isEmpty()) return
    val names = held.map { it.first } + lifted.map { it.first } + tapped.map { it.first }
    val cell = 230
    val tall = 90
    val heights = rows.map { (_, frames) -> min(tall, frames[0].height * cell / max(frames[0].width, 1)).coerceAtLeast(24) }
    val image = BufferedImage(names.size * (cell + 6) + 10, 60 + heights.sum() + rows.size * 30, BufferedImage.TYPE_INT_RGB)
    val g = image.createGraphics()
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
    g.color = Color(0xEEEEEE); g.fillRect(0, 0, image.width, image.height)
    g.color = Color.BLACK; g.font = Font("SansSerif", Font.BOLD, 18); g.drawString(title, 10, 22)
    g.font = Font("SansSerif", Font.PLAIN, 13)
    names.forEachIndexed { i, name -> g.drawString(name, 10 + i * (cell + 6), 48) }
    var y = 60
    rows.forEachIndexed { r, (label, frames) ->
        g.color = Color(0x333333); g.drawString(label, 10, y + 14)
        y += 20
        val h = heights[r]
        frames.forEachIndexed { i, frame ->
            val w = min(cell, frame.width * h / max(frame.height, 1))
            g.drawImage(frame, 10 + i * (cell + 6), y, w, h, null)
        }
        y += h + 10
    }
    g.dispose()
    ImageIO.write(image, "png", file)
}
