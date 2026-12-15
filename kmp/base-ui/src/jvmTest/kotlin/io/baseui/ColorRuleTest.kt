package io.baseui

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/** Keeps every color of the library a token of Base: only the token files write a color by hand. */
class ColorRuleTest {
    private val tokens = setOf("BaseColors.kt", "BasePrimitives.kt", "BaseHue.kt", "BaseChartColors.kt", "BaseMapColors.kt")
    private val byHand = Regex("""\bColor\(0x|\bColor\.(Black|White|Gray|DarkGray|LightGray|Red|Green|Blue|Yellow|Cyan|Magenta)\b""")

    @Test
    fun everyColorIsAToken() {
        val sources = listOf(File("src"), File("base-ui/src")).firstOrNull { File(it, "commonMain").isDirectory }
            ?: fail("Cannot find the sources of base-ui from ${File("").absolutePath}")
        val files = sources.walk().filter { it.extension == "kt" && "Main/" in it.invariantSeparatorsPath }
            // The icons are drawn in one color, which the tint replaces.
            .filterNot { it.name in tokens || "/icons/" in it.invariantSeparatorsPath }.toList()
        assertTrue(files.size > 60, "Found only ${files.size} files in $sources")
        val offenders = files.flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                if (byHand.containsMatchIn(line)) "${file.name}:${index + 1}: ${line.trim()}" else null
            }
        }
        assertTrue(offenders.isEmpty(), "Use a token of BaseTheme.colors, see docs/foundations/color.md:\n" + offenders.joinToString("\n"))
    }
}
