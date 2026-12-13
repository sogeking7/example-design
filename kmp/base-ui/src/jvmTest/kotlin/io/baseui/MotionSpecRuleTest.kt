package io.baseui

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Keeps the motion of the surfaces in one place: `theme/BaseMotionSpecs.kt`.
 *
 * Surfaces, navigation and the selection, reveal and progress components used to build their own `tween` and `spring`. The
 * same change then moved in slightly different ways, and a retuning had to find every copy. They now ask
 * `BaseMotionSpecs` for a role such as `sheetEnter` or `dialogRise`. See docs/foundations/motion.md, "Specs of the library".
 */
class MotionSpecRuleTest {
    private val surfaces = listOf(
        "commonMain/kotlin/io/baseui/components/Sheet.kt",
        "commonMain/kotlin/io/baseui/components/Dialog.kt",
        "commonMain/kotlin/io/baseui/components/Drawer.kt",
        "commonMain/kotlin/io/baseui/foundation/ModalHost.kt",
        "commonMain/kotlin/io/baseui/navigation/MotionNavigation.kt",
        "commonMain/kotlin/io/baseui/components/Switch.kt",
        "commonMain/kotlin/io/baseui/components/Snackbar.kt",
        "commonMain/kotlin/io/baseui/components/Toast.kt",
        "commonMain/kotlin/io/baseui/components/Calendar.kt",
        "commonMain/kotlin/io/baseui/components/Tabs.kt",
        "commonMain/kotlin/io/baseui/components/SegmentedControl.kt",
        "commonMain/kotlin/io/baseui/components/TreeView.kt",
        "commonMain/kotlin/io/baseui/components/Accordion.kt",
        "commonMain/kotlin/io/baseui/components/PageControl.kt",
        "commonMain/kotlin/io/baseui/components/ProgressBar.kt",
        "commonMain/kotlin/io/baseui/components/ProgressCircle.kt",
    )
    private val call = Regex("""(?<![\w.])(tween|spring|CubicBezierEasing)\s*[<(]""")

    @Test
    fun surfacesTakeTheirMotionFromBaseMotionSpecs() {
        val sources = listOf(File("src"), File("base-ui/src")).firstOrNull { File(it, "commonMain").isDirectory }
            ?: fail("Cannot find the sources of base-ui from ${File("").absolutePath}")
        val offenders = surfaces.flatMap { path ->
            val file = File(sources, path)
            assertTrue(file.isFile, "Missing $path")
            file.readLines().mapIndexedNotNull { index, line ->
                val code = line.trim()
                val comment = code.startsWith("//") || code.startsWith("*") || code.startsWith("/*")
                if (!comment && call.containsMatchIn(code)) "$path:${index + 1}: $code" else null
            }
        }
        assertTrue(
            offenders.isEmpty(),
            "Name the motion in theme/BaseMotionSpecs.kt and use it from there:\n" + offenders.joinToString("\n"),
        )
    }
}
