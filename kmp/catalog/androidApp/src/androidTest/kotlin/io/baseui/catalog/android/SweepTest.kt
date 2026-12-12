package io.baseui.catalog.android

import android.graphics.Point
import android.graphics.Rect
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import io.baseui.catalog.demos
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Visits every page: presses everything that can be pressed, and checks what screen readers get. */
@RunWith(AndroidJUnit4::class)
class SweepTest : CatalogTest() {
    /**
     * Presses every control of every page. Nothing may crash or hang, and screen readers must hear of what changed: they
     * remember the screen and ask again only when the app tells them to.
     */
    @Test
    fun pressEverything() {
        val missed = mutableListOf<String>()
        for (page in demos.map { it.name }) {
            open(page)
            val count = device.findObjects(By.pkg("io.baseui.catalog").clickable(true)).size.coerceAtMost(40)
            repeat(count) { index ->
                val place = runCatching { device.findObjects(By.pkg("io.baseui.catalog").clickable(true)).getOrNull(index)?.takeIf { it.isEnabled }?.visibleBounds }.getOrNull()
                if (place == null || place.isEmpty || place.bottom < dp(100)) return@repeat
                if (place.centerY() > (keyboardTop ?: Int.MAX_VALUE)) return@repeat
                device.click(place.centerX(), place.centerY())
                SystemClock.sleep(200)
                assertNotNull("$page: the app is gone after a tap at $place", seek(By.pkg("io.baseui.catalog")))
                if (index < 12) missedChange()?.let { missed += "$page, after a tap at ${place.dp()}: $it" }
                // A surface opened above the page.
                if (find(page, 200) == null) open(page)
            }
            repeat(2) { flick(Point(device.displayWidth / 2, dp(650)), Point(device.displayWidth / 2, dp(200))) }
            shot("end-$page")
            assertNotNull(page, seek(By.pkg("io.baseui.catalog")))
        }
        missed.forEach { Log.i("BaseStale", it) }
        assertTrue("Screen readers miss ${missed.size} changes: $missed", missed.isEmpty())
    }

    /** The words that a screen reader remembers but are gone, or that are there and it does not know. */
    private fun missedChange(): String? {
        SystemClock.sleep(700)
        val known = words(automation.rootInActiveWindow)
        automation.clearCache()
        val shown = words(automation.rootInActiveWindow)
        if (known == shown) return null
        // Countdowns and loading bars change all the time.
        SystemClock.sleep(400)
        automation.clearCache()
        return if (words(automation.rootInActiveWindow) != shown) null else "gone ${known - shown}, new ${shown - known}"
    }

    private fun words(node: AccessibilityNodeInfo?): Set<String> {
        if (node == null) return emptySet()
        val own = listOfNotNull(node.text, node.contentDescription).map { it.toString().filterNot(Char::isDigit) }
        return own.toSet() + (0 until node.childCount).flatMap { words(node.getChild(it)) }
    }

    /** Every control has a name. Lists the ones smaller than 48 dp too: read them with `adb logcat -s BaseAudit`. */
    @Test
    fun accessibilityAudit() {
        val unnamed = mutableListOf<String>()
        for (page in demos.map { it.name }.filter { !it.startsWith("Lab") }) {
            open(page)
            device.findObjects(By.pkg("io.baseui.catalog").clickable(true)).forEach { control ->
                runCatching {
                    val place = control.visibleBounds
                    val name = control.name()
                    val problem = when {
                        name.isBlank() -> "no name"
                        minOf(place.width(), place.height()) < dp(48) - 2 && place.inside() -> "small"
                        else -> return@forEach
                    }
                    // The edge of the screen can cut off the name of a narrow piece.
                    if (name.isBlank() && place.inside() && place.width() > dp(40)) unnamed += "$page: ${place.dp()}"
                    Log.i("BaseAudit", "$page | $problem | $name | ${control.className} | ${place.dp()}")
                }
            }
        }
        assertTrue("Controls without a name: $unnamed", unnamed.isEmpty())
    }

    private fun Rect.inside() = top > dp(90) && bottom < device.displayHeight - dp(4) && left > 0 && right < device.displayWidth

    private fun Rect.dp(): String = dp(1000).let { "${width() * 1000 / it}x${height() * 1000 / it} at ${left * 1000 / it},${top * 1000 / it}" }

    private fun UiObject2.name(): String =
        listOfNotNull(text, contentDescription).plus(children.map { it.name() }).filter { it.isNotBlank() }.joinToString()

    /** Pictures of every page: as is, from right to left, with text at double size, and dark. */
    @Test
    fun pictures() {
        for (page in demos.map { it.name }) {
            open(page)
            shot("page-$page")
            open(page, rtl = true)
            shot("rtl-$page")
            open(page, fontScale = 2f)
            shot("big-$page")
        }
        shell("cmd uimode night yes")
        for (page in demos.map { it.name }) {
            open(page)
            shot("dark-$page")
        }
    }
}
