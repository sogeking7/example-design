package io.baseui.catalog.android

import android.app.UiAutomation
import android.content.Intent
import android.graphics.Point
import android.graphics.Rect
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityWindowInfo
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.Configurator
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import java.util.regex.Pattern
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Opens catalog pages and talks to Compose through the accessibility tree, the way TalkBack does. */
abstract class CatalogTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    protected val automation: UiAutomation
        get() = instrumentation.getUiAutomation(UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
    protected val device: UiDevice = run {
        Configurator.getInstance().uiAutomationFlags = UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES
        UiDevice.getInstance(instrumentation)
    }
    private val density = instrumentation.targetContext.resources.displayMetrics.density

    /** A failed test leaves a picture and the accessibility tree of that moment. */
    @get:Rule
    val evidence = object : TestWatcher() {
        override fun failed(error: Throwable, description: Description) {
            shot("failed-${description.methodName}")
            java.io.ByteArrayOutputStream().also(device::dumpWindowHierarchy).toString().chunked(3000).forEach { Log.i("BaseFailed", it) }
        }
    }

    @Before
    fun setUp() {
        // Compose reports changes on the screen only while a real accessibility service runs, so start one that does not
        // change how touches work.
        shell("settings put secure enabled_accessibility_services $SERVICE")
        shell("settings put secure accessibility_enabled 1")
        // Spinners never rest, so waiting for an idle screen would take forever.
        Configurator.getInstance().waitForIdleTimeout = 300
        Configurator.getInstance().actionAcknowledgmentTimeout = 300
        shell("settings put secure show_ime_with_hard_keyboard 1")
        shell("mkdir -p $SHOTS")
        device.setOrientationNatural()
    }

    @After
    fun tearDown() {
        shell("cmd uimode night no")
        device.unfreezeRotation()
    }

    protected fun open(page: String, rtl: Boolean = false, fontScale: Float = 1f) {
        val context = instrumentation.targetContext
        context.startActivity(
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                .putExtra("page", page).putExtra("rtl", rtl).putExtra("fontScale", fontScale),
        )
        assertNotNull("$page did not open", find(page, 15_000))
        SystemClock.sleep(500)
    }

    protected fun shell(command: String): String = device.executeShellCommand(command)

    protected fun dp(value: Int): Int = (value * density).toInt()

    /** The element that shows or announces [label]. */
    protected fun find(label: String, timeout: Long = 4000): UiObject2? = find(Pattern.compile(Pattern.quote(label)), timeout)

    protected fun findStart(label: String, timeout: Long = 4000): UiObject2? =
        find(Pattern.compile(Pattern.quote(label) + ".*", Pattern.DOTALL), timeout)

    private fun find(pattern: Pattern, timeout: Long): UiObject2? {
        val end = SystemClock.uptimeMillis() + timeout
        while (true) {
            (seek(By.text(pattern)) ?: seek(By.desc(pattern)))?.let { return it }
            if (SystemClock.uptimeMillis() >= end) return null
            SystemClock.sleep(100)
        }
    }

    protected fun seek(selector: BySelector): UiObject2? = runCatching { device.findObject(selector) }.getOrNull()

    protected fun get(label: String): UiObject2 = requireNotNull(find(label)) { "$label did not show" }

    /** Where [label] is. Asks again when the tree changes in between. */
    protected fun bounds(label: String): Rect {
        repeat(5) {
            try {
                return get(label).visibleBounds
            } catch (_: StaleObjectException) {
                SystemClock.sleep(100)
            }
        }
        error("$label keeps changing")
    }

    /** The text field whose spoken name starts with [label]. Scrolls down to it. */
    protected fun field(label: String): UiObject2 {
        val name = Pattern.compile(Pattern.quote(label) + ".*", Pattern.DOTALL)
        repeat(8) {
            seek(By.clazz("android.widget.EditText").hasDescendant(By.desc(name)))?.let { return it }
            if (it > 2) drag(Point(dp(8), dp(400)), Point(dp(8), dp(250))) else SystemClock.sleep(200)
        }
        error("no field $label")
    }

    protected fun tap(label: String) {
        val place = bounds(label)
        device.click(place.centerX(), place.centerY())
        SystemClock.sleep(250)
    }

    protected fun type(text: String) {
        shell("input text ${text.replace(" ", "%s")}")
        SystemClock.sleep(300)
    }

    /** The top of the keyboard, or null while it is closed. */
    protected val keyboardTop: Int?
        get() = automation.windows.find { it.type == AccessibilityWindowInfo.TYPE_INPUT_METHOD }
            ?.let { window -> Rect().also(window::getBoundsInScreen).top }

    protected fun waitForKeyboard(shown: Boolean): Boolean {
        val end = SystemClock.uptimeMillis() + 5000
        while ((keyboardTop != null) != shown && SystemClock.uptimeMillis() < end) SystemClock.sleep(100)
        return (keyboardTop != null) == shown
    }

    /** Presses, waits for [hold] milliseconds and moves along [points], as one finger does. */
    protected fun drag(vararg points: Point, hold: Long = 0, steps: Int = 25, settle: Boolean = true) {
        Finger(automation).drag(points.toList(), hold, steps, settle)
        SystemClock.sleep(400)
    }

    protected fun flick(from: Point, to: Point) = drag(from, to, steps = 6, settle = false)

    /** The value of a Lab readout, such as "3" for "Taps: 3". */
    protected fun readout(name: String): String = findStart("$name: ", 1500)?.text?.removePrefix("$name: ") ?: "<none>"

    protected fun expect(name: String, value: String, message: String = "") {
        val end = SystemClock.uptimeMillis() + 4000
        while (readout(name) != value && SystemClock.uptimeMillis() < end) SystemClock.sleep(150)
        assertEquals("$name $message", value, readout(name))
    }

    protected fun expectShown(label: String, timeout: Long = 4000) = assertNotNull("$label did not show", find(label, timeout))

    protected fun expectGone(label: String) {
        val end = SystemClock.uptimeMillis() + 4000
        while (find(label, 0) != null && SystemClock.uptimeMillis() < end) SystemClock.sleep(100)
        assertTrue("$label is still there", find(label, 0) == null)
    }

    /** Saves a picture on the device. Fetch them with `adb pull /sdcard/Download/base-shots`. */
    protected fun shot(name: String) {
        shell("screencap -p $SHOTS/${name.replace(' ', '-')}.png")
    }

    private companion object {
        const val SERVICE = "com.android.systemui.accessibility.accessibilitymenu/.AccessibilityMenuService"
        const val SHOTS = "/sdcard/Download/base-shots"
    }
}

internal val Rect.center: Point get() = Point(centerX(), centerY())
internal fun Point.by(x: Int = 0, y: Int = 0): Point = Point(this.x + x, this.y + y)
