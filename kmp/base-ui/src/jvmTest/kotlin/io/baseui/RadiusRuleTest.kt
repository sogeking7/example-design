package io.baseui

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Keeps the corners of components on the ramp of Base's Corner radius 2.0: 6, 8, 12, 16, 24, 32 and full.
 *
 * Corner radius 1.0 had 4 and other uses for the same numbers. Its names still exist for apps, but not for the library.
 */
class RadiusRuleTest {
    private val ramp = setOf("6", "8", "12", "16", "24", "32")
    private val oldName = Regex("""BaseRadius\.(small|medium|large|xLarge)\b""")
    private val byHand = Regex("""RoundedCornerShape\((\d+)\.dp\)""")

    @Test
    fun componentsUseTheRampOfCornerRadius2() {
        val components = listOf(File("src"), File("base-ui/src")).map { File(it, "commonMain/kotlin/io/baseui/components") }
            .firstOrNull { it.isDirectory } ?: fail("Cannot find the components of base-ui from ${File("").absolutePath}")
        val files = components.walk().filter { it.extension == "kt" }.toList()
        assertTrue(files.size > 40, "Found only ${files.size} components in $components")
        val offenders = files.flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                val offRamp = byHand.findAll(line).any { it.groupValues[1] !in ramp }
                if (offRamp || oldName.containsMatchIn(line)) "${file.name}:${index + 1}: ${line.trim()}" else null
            }
        }
        assertTrue(offenders.isEmpty(), "Use the steps of BaseRadius, see docs/foundations/corner-radius.md:\n" + offenders.joinToString("\n"))
    }
}
