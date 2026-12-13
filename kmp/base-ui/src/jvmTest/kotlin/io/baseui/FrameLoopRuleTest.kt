package io.baseui

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Keeps endless animations to the parts that change on every frame.
 *
 * An infinite transition or a `while (true) withFrameMillis` loop asks for every frame, 60 to 120 a second, for as long as
 * the part is shown: it wakes the UI thread and the RenderThread on a screen that would otherwise rest, and drains the
 * battery. `PinCode`'s cursor blinked twice a second through an infinite transition, and each standalone `Placeholder`
 * ran a frame loop of its own. A value that changes in steps changes on a timer; placeholders share the clock of
 * `BaseTheme`. See docs/performance.md, "Battery: frames asked for nothing".
 */
class FrameLoopRuleTest {
    /** Spinners and loaders whose drawing does change on every frame. */
    private val infiniteAllowed = setOf(
        "commonMain/kotlin/io/baseui/components/ProgressCircle.kt",
        "commonMain/kotlin/io/baseui/components/ProgressBar.kt",
        "commonMain/kotlin/io/baseui/components/ListItem.kt",
    )

    /** The shimmer clocks: the one of a group and the shared one of the theme. */
    private val loopAllowed = setOf("commonMain/kotlin/io/baseui/components/Placeholder.kt")

    private val infinite = Regex("""(?<!\w)rememberInfiniteTransition\s*\(""")
    /**
     * An endless `while` whose body starts with a frame wait, also across lines: `while (isActive) {\n withFrameNanos …`.
     * A loop that ends on its own, as `TimedButton`'s countdown, is fine.
     */
    private val loop = Regex("""while\s*\(\s*(true|isActive)\s*\)\s*\{?\s*(\w+\s*=\s*)?withFrame(Millis|Nanos)""")

    @Test
    fun infiniteTransitionsOnlyWhereEachFrameChanges() = check(infinite, infiniteAllowed, "an infinite transition")

    @Test
    fun endlessFrameLoopsOnlyForTheShimmer() = check(loop, loopAllowed, "an endless frame loop")

    private fun check(pattern: Regex, allowed: Set<String>, what: String) {
        val sources = listOf(File("src"), File("base-ui/src")).firstOrNull { File(it, "commonMain").isDirectory }
            ?: fail("Cannot find the sources of base-ui from ${File("").absolutePath}")
        // Only the library itself: the test source sets may animate anything.
        val files = sources.walk()
            .filter { it.isFile && it.extension == "kt" && !it.relativeTo(sources).invariantSeparatorsPath.substringBefore('/').endsWith("Test") }
            .toList()
        assertTrue(files.size > 50, "Found only ${files.size} source files in $sources")
        val offenders = files
            .filterNot { it.relativeTo(sources).invariantSeparatorsPath in allowed }
            .flatMap { file ->
                // The whole file without its comments, so that a match may span lines.
                val text = file.readLines().joinToString("\n") { line ->
                    val code = line.trim()
                    if (code.startsWith("//") || code.startsWith("*") || code.startsWith("/*")) "" else line
                }
                pattern.findAll(text).map { match ->
                    val line = text.substring(0, match.range.first).count { it == '\n' } + 1
                    "${file.relativeTo(sources).invariantSeparatorsPath}:$line: ${match.value.replace(Regex("\\s+"), " ")}"
                }.toList()
            }
        assertTrue(
            offenders.isEmpty(),
            "Found $what, which asks for every frame while shown. Change a value in steps on a timer, or share a clock " +
                "(docs/performance.md, \"Battery: frames asked for nothing\"):\n" + offenders.joinToString("\n"),
        )
    }
}
