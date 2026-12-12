package io.baseui

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Keeps the press feedback the platform's own.
 *
 * The library once drew a ripple by hand in common code: a circle that grew from the finger, the same on both phones.
 * It looked like neither. Android now shows the ripple of the system and iOS the highlight of UIKit, each from its own
 * source set behind `pressFeedbackNode`. Nothing else may react to a press with a drawing of its own, and the ripple
 * library may not reach common code, where it would draw Material's ripple on iOS.
 */
class PressFeedbackRuleTest {
    private val sources = listOf(File("src"), File("base-ui/src")).firstOrNull { File(it, "commonMain").isDirectory }
        ?: fail("Cannot find the sources of base-ui from ${File("").absolutePath}")

    private fun code(sourceSet: String) = File(sources, sourceSet).walk().filter { it.isFile && it.extension == "kt" }.toList()

    @Test
    fun onlyAndroidUsesTheRippleLibrary() {
        val offenders = (code("commonMain") + code("skikoMain") + code("iosMain")).filter { "material.ripple" in it.readText() }
        assertTrue(offenders.isEmpty(), "material-ripple belongs to androidMain only:\n" + offenders.joinToString("\n"))
        assertTrue(code("androidMain").any { "createRippleModifierNode" in it.readText() }, "Android must show the system ripple")
    }

    /** Compose's own dialog animation scaled the overlay on an iPhone, which left gaps at the edges while it faded. */
    @Test
    fun windowsDoNotUseTheAnimationOfCompose() {
        val windows = code("skikoMain").filter { "DialogProperties(" in it.readText() }
        assertTrue(windows.isNotEmpty(), "Cannot find the window of skikoMain")
        val offenders = windows.filter { "animateTransition = false" !in it.readText() }
        assertTrue(offenders.isEmpty(), "Pass animateTransition = false: the library animates its own surfaces:\n" + offenders.joinToString("\n"))
    }

    @Test
    fun commonCodeHasNoIndicationOfItsOwn() {
        val allowed = "foundation/BaseIndication.kt"
        val files = code("commonMain")
        assertTrue(files.size > 50, "Found only ${files.size} source files in $sources")
        val offenders = files.filter { !it.invariantSeparatorsPath.endsWith(allowed) && Regex("""\bIndicationNodeFactory\b""").containsMatchIn(it.readText()) }
        assertTrue(offenders.isEmpty(), "Use BaseIndication, which shows each platform's own press feedback:\n" + offenders.joinToString("\n"))
        assertTrue("drawCircle" !in File(sources, "commonMain/kotlin/io/baseui/$allowed").readText(), "No ripple drawn by hand")
    }
}
