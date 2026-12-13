package io.baseui.catalog.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Writes the baseline profile of the catalog: the classes and methods its startup and main journeys run, which the phone
 * then compiles ahead of time at install. Without one, the first open of each screen and the first scroll run in the
 * interpreter and the JIT, and drop frames, most on a 60 Hz phone.
 *
 * Run on a physical phone with Android 13 or later (or a rooted one), then copy the result into the app:
 *
 * ```
 * ./gradlew :catalog:benchmark:connectedBenchmarkAndroidTest \
 *   -Pandroid.testInstrumentationRunnerArguments.class=io.baseui.catalog.benchmark.BaselineProfileGenerator
 * ```
 *
 * The file `BaselineProfileGenerator_generate-baseline-prof.txt` lands under
 * `catalog/benchmark/build/outputs/connected_android_test_additional_output/`. Copy it to
 * `catalog/androidApp/src/main/baseline-prof.txt`, and do it again when the journeys or the library change much.
 * See docs/performance.md.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() = rule.collect(packageName = PACKAGE, includeInStartupProfile = true) {
        // Startup, then the list of pages flung down and up.
        pressHome()
        startActivityAndWait()
        device.findObject(By.scrollable(true))?.let { list ->
            list.setGestureMargin(device.displayWidth / 5)
            list.fling(Direction.DOWN)
            list.fling(Direction.UP)
        }

        // The motion lab: a long list, a push and a pop, a dialog, a sheet and a drawer.
        pressHome()
        startActivityAndWait { it.putExtra("page", "Order list") }
        device.findObject(By.scrollable(true))?.let { list ->
            list.setGestureMargin(device.displayWidth / 5)
            repeat(2) { list.fling(Direction.DOWN) }
            repeat(2) { list.fling(Direction.UP) }
        }

        pressHome()
        startActivityAndWait { it.putExtra("page", "Motion lab") }
        device.findObject(By.text("Order 1"))?.click()
        device.wait(Until.hasObject(By.text("Next order")), TIMEOUT)
        device.pressBack()
        device.wait(Until.hasObject(By.text("Dialog")), TIMEOUT)

        device.findObject(By.text("Dialog"))?.click()
        device.wait(Until.hasObject(By.text("Close")), TIMEOUT)
        device.findObject(By.text("Close"))?.click()
        device.waitForIdle()

        device.findObject(By.text("Sheet"))?.click()
        device.wait(Until.hasObject(By.text("Detents")), TIMEOUT)
        val x = device.displayWidth / 2
        val h = device.displayHeight
        device.swipe(x, h * 3 / 4, x, h / 4, 40)
        device.swipe(x, h / 3, x, h, 8)
        device.wait(Until.gone(By.text("Detents")), TIMEOUT)

        device.findObject(By.text("Drawer"))?.click()
        device.waitForIdle()
        device.pressBack()
        device.waitForIdle()
    }

    private companion object {
        const val PACKAGE = "io.baseui.catalog"
        const val TIMEOUT = 3_000L
    }
}
