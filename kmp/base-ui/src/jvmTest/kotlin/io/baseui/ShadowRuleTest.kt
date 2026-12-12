package io.baseui

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Keeps every shadow on the cached path of `theme/BaseElevation.kt`.
 *
 * Compose's `dropShadow` and `innerShadow` cache the blurred shadow on Android only. On iOS they blur it again on the CPU,
 * on the main thread, each time the element is drawn, which made the whole catalog lag on an iPhone. Components use
 * `baseShadow` for the elevation tokens and `cachedDropShadow` for any other shadow.
 */
class ShadowRuleTest {
    private val allowed = "commonMain/kotlin/io/baseui/theme/BaseElevation.kt"
    private val call = Regex("""(?<!\w)(dropShadow|innerShadow)\s*\(""")

    @Test
    fun noComponentCallsComposeShadowsDirectly() {
        val sources = listOf(File("src"), File("base-ui/src")).firstOrNull { File(it, "commonMain").isDirectory }
            ?: fail("Cannot find the sources of base-ui from ${File("").absolutePath}")
        // Only the library itself: the test source sets may draw anything.
        val files = sources.walk()
            .filter { it.isFile && it.extension == "kt" && !it.relativeTo(sources).invariantSeparatorsPath.substringBefore('/').endsWith("Test") }
            .toList()
        assertTrue(files.size > 50, "Found only ${files.size} source files in $sources")
        val offenders = files
            .filterNot { it.relativeTo(sources).invariantSeparatorsPath == allowed }
            .flatMap { file ->
                file.readLines().mapIndexedNotNull { index, line ->
                    val code = line.trim()
                    val comment = code.startsWith("//") || code.startsWith("*") || code.startsWith("/*")
                    if (!comment && call.containsMatchIn(code)) "${file.relativeTo(sources).invariantSeparatorsPath}:${index + 1}: $code" else null
                }
            }
        assertTrue(
            offenders.isEmpty(),
            "Use baseShadow or cachedDropShadow from theme/BaseElevation.kt instead, so that iOS does not blur each frame:\n" +
                offenders.joinToString("\n"),
        )
    }
}
