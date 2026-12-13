package io.baseui.catalog.benchmark

import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The scenarios of the motion and performance plan, measured on the catalog. Each one records the frame time
 * distribution (p50, p90, p95, p99) and the frames over budget; startup records time to the first frame.
 *
 * Run on a physical phone, never an emulator, and write down the phone, the Android version and the commit with the
 * results: see docs/performance.md.
 */
@RunWith(AndroidJUnit4::class)
class CatalogBenchmarks {
    @get:Rule
    val rule = MacrobenchmarkRule()

    @Test
    fun coldStartup() = rule.measureRepeated(
        packageName = PACKAGE,
        metrics = listOf(StartupTimingMetric(), FrameTimingMetric()),
        compilationMode = CompilationMode.Partial(),
        startupMode = StartupMode.COLD,
        iterations = ITERATIONS,
    ) {
        pressHome()
        startActivityAndWait()
    }

    /** 300 rows whose status dots change each second, flung down and up. */
    @Test
    fun orderListScroll() = frames("Order list") {
        val list = device.findObject(By.scrollable(true))
        list.setGestureMargin(device.displayWidth / 5)
        repeat(4) { list.fling(Direction.DOWN) }
        repeat(4) { list.fling(Direction.UP) }
    }

    /** Opens an order and goes back, by the button and by the system back, several times in a row. */
    @Test
    fun navigationPushPop() = frames("Motion lab") {
        repeat(4) {
            device.findObject(By.text("Order 1")).click()
            device.wait(Until.hasObject(By.text("Next order")), TIMEOUT)
            if (it % 2 == 0) device.findObject(By.text("Back")).click() else device.pressBack()
            device.wait(Until.hasObject(By.text("Order 2")), TIMEOUT)
        }
    }

    /** Opens and closes the dialog, and changes its content while it shows. */
    @Test
    fun dialogOpenClose() = frames("Motion lab") {
        repeat(6) {
            device.findObject(By.text("Dialog")).click()
            device.wait(Until.hasObject(By.text("Add a line")), TIMEOUT)
            device.findObject(By.text("Add a line")).click()
            device.waitForIdle()
            device.findObject(By.text("Close")).click()
            device.wait(Until.gone(By.text("Add a line")), TIMEOUT)
        }
    }

    /** Drags the sheet between its detents, turns the drag around halfway, then flings it away. */
    @Test
    fun sheetDrag() = frames("Motion lab") {
        device.findObject(By.text("Sheet")).click()
        device.wait(Until.hasObject(By.text("Detents")), TIMEOUT)
        val x = device.displayWidth / 2
        val h = device.displayHeight
        device.swipe(x, h * 3 / 4, x, h / 4, 40)
        device.swipe(x, h / 3, x, h * 2 / 3, 40)
        device.swipe(x, h / 2, x, h * 5 / 6, 30)
        device.swipe(x, h * 5 / 6, x, h / 3, 30)
        device.swipe(x, h / 3, x, h, 8)
        device.wait(Until.gone(By.text("Detents")), TIMEOUT)
    }

    /** Opens the drawer, closes it by back and reopens it while it still leaves. */
    @Test
    fun drawerReopen() = frames("Motion lab") {
        repeat(4) {
            device.findObject(By.text("Drawer")).click()
            device.wait(Until.hasObject(By.text("Drag me toward the edge, or swipe back.")), TIMEOUT)
            device.pressBack()
            device.findObject(By.text("Drawer"))?.click()
            device.waitForIdle()
            device.pressBack()
            device.wait(Until.gone(By.text("Drag me toward the edge, or swipe back.")), TIMEOUT)
        }
    }

    /** Opens [page] of the catalog in the setup, then measures the frames of [block]. */
    private fun frames(page: String, block: MacrobenchmarkScope.() -> Unit) = rule.measureRepeated(
        packageName = PACKAGE,
        metrics = listOf(FrameTimingMetric()),
        compilationMode = CompilationMode.Partial(),
        startupMode = StartupMode.WARM,
        iterations = ITERATIONS,
        setupBlock = {
            pressHome()
            startActivityAndWait { it.putExtra("page", page) }
        },
        measureBlock = block,
    )

    private companion object {
        const val PACKAGE = "io.baseui.catalog"
        const val ITERATIONS = 5
        const val TIMEOUT = 3_000L
    }
}
