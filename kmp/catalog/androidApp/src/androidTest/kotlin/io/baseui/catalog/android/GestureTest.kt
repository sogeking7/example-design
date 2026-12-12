package io.baseui.catalog.android

import android.graphics.Point
import android.os.SystemClock
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Real touches on real screens: taps, long presses, drags, flicks, typing, rotation and the back gesture. */
@RunWith(AndroidJUnit4::class)
class GestureTest : CatalogTest() {
    private val middle get() = device.displayWidth / 2

    @Test
    fun tapsReachOnlyWhatIsEnabled() {
        open("Lab taps")
        val targets = listOf("Count", "Plus one", "Counting link", "Counting tile", "Counting card", "Counting tag", "Counting row")
        targets.forEachIndexed { index, target ->
            tap(target)
            expect("Taps", "${index + 1}", "after a tap on $target")
        }
        val button = bounds("Count").center
        drag(button, button, hold = 1200)
        expect("Taps", "${targets.size + 1}", "a slow tap still counts")
        listOf("Off", "Disabled row").forEach { tap(it) }
        expect("Wrong", "0", "disabled things ignore taps")
        drag(button, button.by(y = dp(250)))
        expect("Taps", "${targets.size + 1}", "a press that leaves the button is cancelled")
        repeat(5) { device.click(button.x, button.y) }
        expect("Taps", "${targets.size + 6}", "quick taps all count")
        shot("lab-taps")
    }

    @Test
    fun sliderAndPageScrollDoNotFight() {
        open("Lab scroll")
        val volume = bounds("Volume")
        drag(volume.center, Point(device.displayWidth - dp(40), volume.centerY()))
        assertTrue("the slider follows the finger: ${readout("Volume")}", readout("Volume").toInt() > 85)
        shot("slider-dragged")
        val before = readout("Volume")
        val start = bounds("Volume")
        drag(start.center, start.center.by(y = -dp(200)))
        assertTrue("the page scrolls", find("Volume", 0).let { it == null || it.visibleBounds.top < start.top - dp(100) })
        flick(Point(middle, dp(300)), Point(middle, dp(700)))
        expect("Volume", before, "a vertical drag leaves the slider alone")
        SystemClock.sleep(1000)
        val track = bounds("Volume")
        device.click(dp(100), track.centerY())
        SystemClock.sleep(500)
        assertTrue("a tap on the track moves the thumb: ${readout("Volume")}", readout("Volume").toInt() < 35)
    }

    @Test
    fun rangeThumbsDoNotCross() {
        open("Lab scroll")
        val low = bounds("From").center
        val high = bounds("To").center
        drag(low, Point(high.x + dp(60), low.y))
        val parts = readout("Range").split(" to ").map { it.toInt() }
        assertTrue("the thumbs keep their order: $parts", parts[0] <= parts[1])
        shot("range-crossed")
    }

    @Test
    fun slidingButtonNeedsTheWholeWay() {
        open("Lab scroll")
        val button = bounds("Slide to start").let { text -> seekAround(text.centerX(), text.centerY()) ?: text }
        val start = Point(button.left + dp(28), button.centerY())
        drag(start, Point(button.centerX() - dp(20), button.centerY()))
        expect("Slid", "0", "half the way springs back")
        drag(start, Point(button.right - dp(4), button.centerY()))
        expect("Slid", "1", "the whole way completes")
        shot("slid")
    }

    /** The bounds of the smallest clickable thing at a place. */
    private fun seekAround(x: Int, y: Int) = device.findObjects(By.clickable(true)).map { it.visibleBounds }
        .filter { it.contains(x, y) }.minByOrNull { it.width() * it.height() }

    @Test
    fun horizontalListsAndPinwheel() {
        open("Lab scroll")
        val group = bounds("Option 0").centerY()
        flick(Point(device.displayWidth - dp(50), group), Point(dp(40), group))
        tap("Option 4")
        expect("Group", "4")
        val tabs = bounds("Section 0").centerY()
        flick(Point(device.displayWidth - dp(50), tabs), Point(dp(40), tabs))
        tap("Section 4")
        expect("Tab", "4")
        val page = bounds("Section 4").top
        val wheel = bounds("Hour").center
        drag(wheel, wheel.by(y = -dp(100)))
        SystemClock.sleep(1000)
        assertTrue("the pinwheel turns", readout("Hour").toInt() > 5)
        assertEquals("the page stays while the pinwheel turns", page.toDouble(), bounds("Section 4").top.toDouble(), 4.0)
        shot("pinwheel")
    }

    @Test
    fun sheetKeyboardMenuDialogStack() {
        open("Lab stack")
        tap("Open sheet")
        expectShown("Trip name")
        shot("stack-1-sheet")
        tap("Trip name")
        field("Trip name").click()
        assertTrue("the keyboard opens", waitForKeyboard(true))
        SystemClock.sleep(800)
        shot("stack-2-keyboard")
        val top = keyboardTop!!
        assertTrue("the keyboard covers the field", field("Trip name").visibleBounds.bottom <= top + 2)
        type("42")
        device.pressBack()
        assertTrue("back closes the keyboard first", waitForKeyboard(false))
        expectShown("Trip name")
        device.findObject(By.clazz("android.widget.Spinner")).click()
        expectShown("Comfort")
        shot("stack-3-select")
        tap("Comfort")
        expectGone("Black")
        tap("Sheet menu")
        expectShown("Duplicate")
        shot("stack-4-menu")
        tap("Delete")
        expectShown("Delete this trip?")
        shot("stack-5-dialog")
        tap("Keep trip")
        expectGone("Delete this trip?")
        tap("Sheet menu")
        tap("Delete")
        tap("Delete trip")
        expectShown("Trip deleted")
        shot("stack-6-snackbar")
        tap("Undo")
        expect("Log", "snackbar ActionPerformed")
        expect("Name", "42")
        expect("Ride", "Comfort")
        expectGone("Trip name")
    }

    @Test
    fun sheetGestures() {
        open("Sheet")
        tap("Content height")
        expectShown("Payment")
        device.click(middle, dp(120)) // the scrim
        expectGone("Payment")
        tap("Content height")
        SystemClock.sleep(600)
        val title = bounds("Payment")
        drag(title.center, title.center.by(y = dp(60)))
        SystemClock.sleep(800)
        assertEquals("a short drag springs back", title.top.toDouble(), bounds("Payment").top.toDouble(), 6.0)
        flick(title.center, Point(middle, device.displayHeight - dp(40)))
        expectGone("Payment")
        tap("With detents")
        expectShown("Stops")
        SystemClock.sleep(1000)
        val rest = bounds("Stops")
        shot("detent-middle")
        drag(rest.center, Point(middle, dp(80)))
        SystemClock.sleep(1000)
        val top = bounds("Stops").top
        assertTrue("the sheet goes up", top < rest.top - dp(100))
        shot("detent-top")
        drag(Point(middle, device.displayHeight - dp(150)), Point(middle, dp(250)))
        SystemClock.sleep(1000)
        assertEquals("the header stays while the list scrolls", top.toDouble(), bounds("Stops").top.toDouble(), 6.0)
        assertTrue("the list scrolled", find("Stop 1", 0) == null)
        shot("detent-scrolled")
        device.pressBack()
        expectGone("Stops")
    }

    @Test
    fun backClosesOneThingAtATime() {
        open("Lab stack")
        tap("Open sheet")
        expectShown("Edit trip")
        tap("Sheet menu")
        tap("Delete")
        expectShown("Delete this trip?")
        device.pressBack()
        expectGone("Delete this trip?")
        expectShown("Edit trip")
        tap("Sheet menu")
        expectShown("Duplicate")
        device.pressBack()
        expectGone("Duplicate")
        expectShown("Edit trip")
        device.pressBack()
        expectGone("Edit trip")
        expect("Log", "sheet closed")
        device.pressBack()
        expectShown("Dark theme")
    }

    @Test
    fun backGestureClosesSurfacesAndPages() {
        open("Drawer and full screen modal")
        for ((button, title) in listOf("Drawer" to "Filters", "Modal" to "Add a card", "Stacked modal" to "Trip details")) {
            tap(button)
            expectShown(title)
            SystemClock.sleep(800)
            drag(Point(1, device.displayHeight / 2), Point(middle, device.displayHeight / 2))
            expectGone(title)
        }
        drag(Point(1, device.displayHeight / 2), Point(middle, device.displayHeight / 2))
        expectShown("Dark theme")
        shot("after-back-gesture")
    }

    @Test
    fun edges() {
        open("Lab edges")
        tap("Top menu")
        expectShown("Top item 3")
        shot("edge-top-menu")
        assertTrue("the menu stays on screen", bounds("Top item 3").right <= device.displayWidth)
        tap("Top item 3")
        expect("Log", "top 3")
        tap("Tip")
        expectShown("A tip that is long enough to need two lines")
        shot("edge-tip")
        tap("A tip that is long enough to need two lines")
        expectGone("A tip that is long enough to need two lines")
        tap("Bottom menu")
        expectShown("Bottom item 0")
        SystemClock.sleep(500)
        shot("edge-bottom-menu")
        val first = bounds("Bottom item 0")
        assertTrue("the menu stays below the status bar", first.top >= dp(24))
        repeat(3) {
            if (find("Bottom item 13", 0) == null) flick(first.center.by(y = dp(220)), first.center)
            SystemClock.sleep(600)
        }
        tap("Bottom item 13")
        expect("Log", "bottom 13", "a long menu scrolls to its last item")
        tap("Pop")
        expectShown("At the edge")
        shot("edge-popover")
        tap("Got it")
        expect("Log", "got it")
    }

    @Test
    fun snackbarQueueAndSwipe() {
        open("Lab snackbars")
        tap("One")
        expectShown("First message")
        tap("Undo")
        expect("Log", "one ActionPerformed")
        expectGone("First message")
        tap("One")
        expectShown("First message")
        SystemClock.sleep(1200)
        val bar = bounds("First message").center
        flick(bar, bar.by(y = -dp(60)))
        expectGone("First message")
        shot("snackbar-swiped")
        tap("Three in a row")
        repeat(3) { expectShown("Message $it", 9000) }
    }

    @Test
    fun draggableListReorders() {
        open("Draggable list")
        fun order() = listOf("Airport", "Hotel", "Museum", "Station").sortedBy { bounds(it).top }
        assertEquals(listOf("Airport", "Hotel", "Museum", "Station"), order())
        val target = bounds("Reorder Museum").center
        drag(bounds("Reorder Airport").center, Point(target.x, target.y + dp(8)), hold = 700, steps = 40)
        SystemClock.sleep(1000)
        assertEquals(listOf("Hotel", "Museum", "Airport", "Station"), order())
        shot("reordered")
        tap("Remove Hotel")
        expectGone("Hotel")
    }

    @Test
    fun weeksFollowTheFinger() {
        open("Week calendar")
        val row = bounds("December 9, 2026").centerY()
        val left = Point(dp(60), row)
        val right = Point(dp(320), row)
        drag(left, right)
        expectShown("December 6, 2026 – December 12, 2026")
        flick(right, left)
        expectShown("December 13, 2026 – December 19, 2026")
        SystemClock.sleep(600)
        shot("week-swiped")
        drag(right, right.by(x = -dp(60)))
        SystemClock.sleep(600)
        expectShown("December 13, 2026 – December 19, 2026")
        tap("December 16, 2026")
        // Compose reports "selected" as checked, on the cell around the description.
        val picked = By.checked(true).hasChild(By.desc("December 16, 2026"))
        assertNotNull("a tap after a swipe picks the day", device.wait(Until.findObject(picked), 4000))
        repeat(2) { tap("Next week") }
        expectShown("December 27, 2026 – January 2, 2027")
        val before = bounds("Next week").centerY()
        drag(Point(middle, row), Point(middle, row - dp(150)))
        assertTrue("a vertical drag on the days scrolls the page", bounds("Next week").centerY() < before - dp(30))
    }

    @Test
    fun fieldsKeepWhatIsTyped() {
        open("Lab fields")
        field("Search trips").click()
        assertTrue("the keyboard opens", waitForKeyboard(true))
        type("airport")
        device.pressEnter()
        expect("Query", "airport")
        expect("Searched", "airport")
        assertTrue("a search closes the keyboard", waitForKeyboard(false))
        field("Nick").click()
        type("a long nick")
        expect("Nick", "a long nick", "the limit only counts")
        shot("fields-over-limit")
        device.pressDelete()
        expect("Nick", "a long nic")
        device.pressBack()
        waitForKeyboard(false)
        field("Password").click()
        type("secret1")
        expect("Password", "7")
        tap("Show password")
        assertEquals("the eye shows the password", "secret1", field("Password").text)
        shot("fields-password")
        for ((name, text, shown) in listOf(Triple("Code", "1x23", "123"), Triple("Phone", "4155550132", "+1 4155550132"), Triple("Card", "4242424242424242", "4242424242424242"))) {
            device.pressBack()
            waitForKeyboard(false)
            field(name).click()
            assertTrue(waitForKeyboard(true))
            SystemClock.sleep(700)
            assertTrue("$name hides behind the keyboard", field(name).visibleBounds.bottom <= keyboardTop!! + 2)
            type(text)
            shot("fields-$name")
            repeat(2) { flick(Point(middle, dp(200)), Point(middle, dp(450))) }
            expect(if (name == "Code") "Pin" else name, shown)
        }
    }

    @Test
    fun navigationPieces() {
        open("Lab navigation")
        tap("Next page")
        expect("Page", "2")
        tap("Previous page")
        expect("Page", "1")
        tap("Length")
        expect("Sort", "1")
        tap("Airport")
        expect("Row", "Airport")
        tap("Question 0")
        expectShown("Answer 0")
        tap("Question 2")
        expectShown("Answer 2")
        expectGone("Answer 0")
        shot("navigation-pieces")
        drag(Point(middle, device.displayHeight - dp(150)), Point(middle, dp(250)))
        tap("Area 2")
        drag(Point(middle, dp(250)), Point(middle, device.displayHeight - dp(150)))
        expect("Tab", "2")
    }

    @Test
    fun stackedModalAndNonModalSheet() {
        open("Drawer and full screen modal")
        tap("Stacked modal")
        expectShown("Trip details")
        SystemClock.sleep(1000)
        shot("modal-stacked")
        val title = bounds("Trip details")
        drag(title.center, title.center.by(y = dp(60)))
        SystemClock.sleep(800)
        assertEquals("a short drag springs back", title.top.toDouble(), bounds("Trip details").top.toDouble(), 6.0)
        flick(title.center, Point(middle, device.displayHeight - dp(60)))
        expectGone("Trip details")
        // After a swipe closed it, it used to open as a scrim alone.
        tap("Stacked modal")
        expectShown("Trip details")
        SystemClock.sleep(1000)
        assertEquals("it opens again after a swipe closed it", title.top.toDouble(), bounds("Trip details").top.toDouble(), 6.0)
        device.pressBack()
        expectGone("Trip details")
        open("Sheet over a map")
        expectShown("Nearby")
        SystemClock.sleep(1000)
        shot("sheet-not-modal")
        tap("Map button")
        expect("Taps", "1", "the map behind stays usable")
        val rest = bounds("Nearby")
        drag(rest.center, Point(middle, dp(300)))
        SystemClock.sleep(1000)
        assertTrue("the sheet goes up", bounds("Nearby").top < rest.top - dp(100))
        shot("sheet-not-modal-up")
    }

    @Test
    fun popoversAndTips() {
        open("Tooltip and popover")
        tap("Spotlight")
        expectShown("New: pay together")
        SystemClock.sleep(600)
        shot("popover-spotlight")
        device.pressBack()
        expectGone("New: pay together")
        tap("With a button")
        expectShown("Your friends see where you are")
        shot("tip-button")
        tap("Close")
        expectGone("Your friends see where you are")
    }

    @Test
    fun surfacesSurviveTheSystem() {
        open("Lab stack")
        tap("Open sheet")
        expectShown("Edit trip")
        device.setOrientationLeft()
        SystemClock.sleep(2500)
        shot("system-landscape")
        assertNotNull("the app lives after a turn", seek(By.pkg("io.baseui.catalog")))
        device.setOrientationNatural()
        SystemClock.sleep(2000)
        if (find("Edit trip", 500) == null) tap("Open sheet")
        device.pressHome()
        SystemClock.sleep(800)
        device.pressRecentApps()
        SystemClock.sleep(1200)
        device.pressRecentApps()
        SystemClock.sleep(1200)
        open("Lab stack")
        tap("Open sheet")
        shell("cmd uimode night yes")
        SystemClock.sleep(2000)
        if (find("Edit trip", 500) == null) tap("Open sheet")
        SystemClock.sleep(800)
        shot("system-dark")
    }

    @Test
    fun severalFingers() {
        open("Lab scroll")
        requireNotNull(seek(By.desc("Volume"))).pinchOpen(0.5f)
        requireNotNull(seek(By.desc("Hour"))).pinchClose(0.5f)
        expectShown("Lab scroll")
    }

    @Test
    fun longPressSelectsText() {
        open("Text field")
        field("Full name").click()
        type("hello world")
        val place = field("Full name").visibleBounds
        drag(Point(place.left + dp(40), place.centerY()), Point(place.left + dp(40), place.centerY()), hold = 900)
        SystemClock.sleep(600)
        shot("text-selection")
        tap("Clear text")
        assertTrue("the field is empty", field("Full name").text.isNullOrEmpty() || field("Full name").text != "hello world")
    }
}
