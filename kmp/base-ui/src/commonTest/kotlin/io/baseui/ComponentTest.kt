package io.baseui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.*
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Arrow_back
import com.composables.icons.materialsymbols.rounded.Search
import io.baseui.components.*
import io.baseui.components.Avatar
import io.baseui.components.AvatarSize
import io.baseui.components.Country
import io.baseui.components.DateTimePicker
import io.baseui.components.PhoneNumberField
import io.baseui.components.PinCode
import io.baseui.components.Tag
import io.baseui.theme.BaseStrings
import io.baseui.theme.BaseTheme
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime

@OptIn(ExperimentalTestApi::class)
class ComponentTest {
    @Test
    fun buttonIgnoresTapsWhileDisabledOrLoading() = runComposeUiTest {
        var taps = 0
        setContent {
            BaseTheme {
                Column {
                    Button("On", { taps++ })
                    Button("Off", { taps += 10 }, enabled = false)
                    Button("Busy", { taps += 100 }, loading = true)
                }
            }
        }
        onNodeWithText("On").performClick()
        onNodeWithText("Off").performClick()
        onNodeWithText("Busy").performClick()
        assertEquals(1, taps)
        // Base 2.0: a loading button stays focusable and is not read as dimmed.
        onNodeWithText("Busy").assertIsEnabled()
    }

    @Test
    fun checkboxAndSwitchToggle() = runComposeUiTest {
        var checked by mutableStateOf(false)
        var on by mutableStateOf(true)
        setContent {
            BaseTheme {
                Column {
                    Checkbox(checked, { checked = it }, label = "Agree")
                    Switch(on, { on = it }, label = "Share")
                }
            }
        }
        onNodeWithText("Agree").assertIsOff().performClick().assertIsOn()
        onNodeWithText("Share").assertIsOn().performClick().assertIsOff()
    }

    @Test
    fun radioGroupSelectsOneOption() = runComposeUiTest {
        var selected by mutableStateOf<Int?>(null)
        setContent { BaseTheme { RadioGroup(listOf("A", "B"), selected, { selected = it }) } }
        onNodeWithText("B").performClick().assertIsSelected()
        onNodeWithText("A").assertIsNotSelected()
    }

    @Test
    fun textFieldShowsThatItIsOverItsLimit() = runComposeUiTest {
        var text by mutableStateOf("")
        var enforced by mutableStateOf(false)
        setContent { BaseTheme { TextField(text, { text = it }, label = "Code", maxLength = 3, enforceLimit = enforced) } }
        onNode(hasSetTextAction()).performTextInput("abcd")
        assertEquals("abcd", text)
        onNodeWithText("4/3", useUnmergedTree = true).assertExists()
        enforced = true
        text = ""
        waitForIdle()
        onNode(hasSetTextAction()).performTextInput("ab")
        onNode(hasSetTextAction()).performTextInput("cd")
        assertEquals("abc", text)
        onNodeWithText("3/3", useUnmergedTree = true).assertExists()
    }

    @Test
    fun textFieldKeepsItsHeightWhileTyping() = runComposeUiTest {
        var text by mutableStateOf("")
        setContent { BaseTheme { Column { TextField(text, { text = it }, placeholder = "Name") } } }
        val field = onNode(hasSetTextAction())
        val below = { onRoot().onChildren()[0].fetchSemanticsNode().boundsInRoot }
        val empty = field.fetchSemanticsNode().size.height to below()
        field.performTextInput("Ada")
        waitForIdle()
        assertEquals(empty, field.fetchSemanticsNode().size.height to below())
    }

    @Test
    fun pinKeepsDigitsAndReportsCompletion() = runComposeUiTest {
        var pin by mutableStateOf("")
        var complete: String? = null
        setContent { BaseTheme { PinCode(pin, { pin = it }, onComplete = { complete = it }) } }
        onNode(hasSetTextAction()).performTextInput("1a2")
        assertEquals("12", pin)
        assertNull(complete)
        onNode(hasSetTextAction()).performTextInput("3456")
        assertEquals("1234", complete)
    }

    @Test
    fun stepperIsOneAdjustableElement() = runComposeUiTest {
        var value by mutableStateOf(1)
        setContent { BaseTheme { Stepper(value, { value = it }, "Seats", range = 1..6) } }
        val stepper = onNodeWithContentDescription("Seats")
        fun request(by: Float) = stepper.performSemanticsAction(SemanticsActions.SetProgress) { it(value + by) }
        request(5f / 5) // Android: the range divided by its stops and one
        assertEquals(2, value)
        request(5f / 4) // iOS: the range divided by its stops
        assertEquals(3, value)
        request(-5f / 4)
        assertEquals(2, value)
        stepper.performSemanticsAction(SemanticsActions.SetProgress) { it(6f) }
        assertEquals(6, value)
        request(5f / 4)
        assertEquals(6, value)
        onNodeWithContentDescription("Increase").assertDoesNotExist()
    }

    @Test
    fun oneSwipeMovesASliderWithoutStepsByATenth() = runComposeUiTest {
        var value by mutableStateOf(50f)
        var finished = 0
        setContent { BaseTheme { Slider(value, { value = it }, "Volume", valueRange = 0f..100f, onValueChangeFinished = { finished++ }) } }
        fun request(to: Float) = onNodeWithContentDescription("Volume").performSemanticsAction(SemanticsActions.SetProgress) { it(to) }
        request(Float.POSITIVE_INFINITY) // iOS divides by zero stops
        assertEquals(60f, value)
        request(value - 5f) // Android asks for a twentieth
        assertEquals(50f, value)
        request(80f)
        assertEquals(80f, value)
        assertEquals(3, finished)
    }

    @Test
    fun starRatingIsOneAdjustableElement() = runComposeUiTest {
        var stars by mutableStateOf(0)
        setContent { BaseTheme { StarRating(stars, onValueChange = { stars = it }, size = StarRatingSize.Large) } }
        val rating = onNodeWithContentDescription("Star rating")
        rating.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "No rating"))
        rating.performSemanticsAction(SemanticsActions.SetProgress) { it(5f / 4) }
        assertEquals(1, stars)
        rating.performTouchInput { click(centerRight.copy(x = right - 10f)) }
        assertEquals(5, stars)
        rating.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "5 stars"))
    }

    @Test
    fun rowsSayTheStateOfTheirControl() = runComposeUiTest {
        var on by mutableStateOf(false)
        setContent { BaseTheme { ListItem("Wi-Fi", onClick = { on = !on }, trailing = { Switch(on, null) }) } }
        onNodeWithText("Wi-Fi").assertIsOff().performClick().assertIsOn()
    }

    @Test
    fun wordsCanBeTranslated() = runComposeUiTest {
        setContent {
            BaseTheme(strings = BaseStrings(loading = "Загрузка", close = "Закрыть", rating = "Оценка")) {
                Column {
                    Button("Оплатить", {}, loading = true)
                    StarRating(2, onValueChange = {}, size = StarRatingSize.Large)
                }
            }
        }
        onNodeWithText("Оплатить").assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Загрузка"))
        onNodeWithContentDescription("Оценка").assertExists()
    }

    @Test
    fun sliderSnapsToSteps() = runComposeUiTest {
        var value by mutableStateOf(0f)
        setContent { BaseTheme { Slider(value, { value = it }, "Tip", valueRange = 0f..10f, steps = 5) } }
        onNodeWithContentDescription("Tip").performSemanticsAction(SemanticsActions.SetProgress) { it(4.9f) }
        assertEquals(4f, value)
        onNodeWithContentDescription("Tip").assertRangeInfoEquals(ProgressBarRangeInfo(4f, 0f..10f, 4))
    }

    @Test
    fun menuOpensRunsAndCloses() = runComposeUiTest {
        var open by mutableStateOf(false)
        var edited = false
        setContent {
            BaseTheme { Menu(open, { open = false }, { Button("Options", { open = true }) }) { Item("Edit", { edited = true }) } }
        }
        onNodeWithText("Edit").assertDoesNotExist()
        onNodeWithText("Options").performClick()
        onNodeWithText("Edit").performClick()
        assertEquals(true, edited)
        onNodeWithText("Edit").assertDoesNotExist()
    }

    @Test
    fun selectFiltersAndPicks() = runComposeUiTest {
        var picked by mutableStateOf<String?>(null)
        setContent { BaseTheme { Select(listOf("Black", "Comfort"), picked, { picked = it }, label = "Ride", searchable = true) } }
        onNodeWithContentDescription("Ride").performClick()
        onNode(hasSetTextAction()).performTextInput("com")
        onNodeWithText("Black").assertDoesNotExist()
        onNodeWithText("Comfort").performClick()
        assertEquals("Comfort", picked)
    }

    @Test
    fun dialogOpensAndCloses() = runComposeUiTest {
        var open by mutableStateOf(false)
        setContent { BaseTheme { Dialog(open, { open = false }, "Cancel ride?", "Yes", {}, dismissText = "No") } }
        onNodeWithText("Cancel ride?").assertDoesNotExist()
        open = true
        onNodeWithText("Cancel ride?").assertIsDisplayed()
        onNodeWithText("No").performClick()
        onNodeWithText("Cancel ride?").assertDoesNotExist()
    }

    @Test
    fun sheetClosesWithASwipeDown() = runComposeUiTest {
        var open by mutableStateOf(true)
        setContent { BaseTheme { Sheet(open, { open = false }, title = "Payment") { Text("Cash") } } }
        waitForIdle()
        onNodeWithText("Payment").performTouchInput { swipeDown(endY = bottom + 600f) }
        waitForIdle()
        assertEquals(false, open)
        onNodeWithText("Payment").assertDoesNotExist()
    }

    @Test
    fun sheetsOpenAgainAfterASwipeClosedThem() = runComposeUiTest {
        var open by mutableStateOf(true)
        var stacked by mutableStateOf(false)
        setContent {
            BaseTheme {
                if (stacked) {
                    FullScreenModal(open, { open = false }, "Trip details", stacked = true) { Text("Detail") }
                } else {
                    Sheet(open, { open = false }, title = "Trip details") { Text("Detail") }
                }
            }
        }
        for (kind in listOf("sheet", "stacked modal")) {
            stacked = kind == "stacked modal"
            open = true
            waitForIdle()
            val top = onNodeWithText("Trip details").fetchSemanticsNode().boundsInRoot.top
            repeat(3) { time ->
                onNodeWithText("Trip details").performTouchInput { swipeDown(endY = bottom + 2000f) }
                waitForIdle()
                assertEquals(false, open, "$kind closes, swipe ${time + 1}")
                onNodeWithText("Trip details").assertDoesNotExist()
                open = true
                waitForIdle()
                assertEquals(top, onNodeWithText("Trip details").fetchSemanticsNode().boundsInRoot.top, "$kind opens again, time ${time + 1}")
            }
        }
    }

    @Test
    fun sheetDockStaysVisibleAtTheMiddleDetent() = runComposeUiTest {
        setContent {
            BaseTheme {
                Sheet(
                    true, {}, state = rememberSheetState(SheetDetent.Middle), detents = setOf(SheetDetent.Middle, SheetDetent.Top),
                    title = "Stops", dock = { Button("Done", {}) },
                ) { repeat(40) { Text("Stop $it") } }
            }
        }
        waitForIdle()
        onNodeWithText("Done").assertIsDisplayed()
    }

    @Test
    fun calendarPicksAllowedDaysOnly() = runComposeUiTest {
        var day by mutableStateOf<LocalDate?>(null)
        val today = LocalDate(2026, 12, 11)
        setContent { BaseTheme { Calendar(day, { day = it }, today, minDate = today) } }
        onNodeWithContentDescription("December 10, 2026").assertIsNotEnabled()
        onNodeWithContentDescription("December 24, 2026").performClick()
        assertEquals(LocalDate(2026, 12, 24), day)
        onNodeWithContentDescription("Next month").performClick()
        onNodeWithText("January 2027").assertExists()
    }

    @Test
    fun pickedDaysAreCirclesInNarrowCalendars() = runComposeUiTest {
        var width by mutableStateOf(400.dp)
        val day = LocalDate(2026, 12, 11)
        setContent { BaseTheme { Box(Modifier.width(width)) { Calendar(day, {}, day) } } }
        for (next in listOf(400.dp, 340.dp, 300.dp, 260.dp)) {
            width = next
            val size = onNode(isSelected()).fetchSemanticsNode().size
            assertTrue(abs(size.width - size.height) <= 1, "$next: $size")
        }
    }

    @Test
    fun theBandOfAPeriodIsOneStrip() = runComposeUiTest {
        val from = LocalDate(2026, 12, 14)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                // Days of 47 wide, whose middle falls between two pixels.
                BaseTheme { Box(Modifier.width(353.dp).testTag("month")) { RangeCalendar(from, LocalDate(2026, 12, 18), { _, _ -> }, from) } }
            }
        }
        val day = onNodeWithContentDescription("December 16, 2026").fetchSemanticsNode().boundsInRoot
        val pixels = onNodeWithTag("month").captureToImage().toPixelMap()
        val colors = (day.left.toInt() until day.right.toInt()).map { pixels[it, day.top.toInt() + 3] }.toSet()
        assertEquals(1, colors.size, "$colors")
    }

    /** The empty places at the ends of a month say that the period goes on. December 2026 runs from a Tuesday to a Thursday. */
    @Test
    fun aPeriodFillsTheGapBetweenTwoMonths() = runComposeUiTest {
        val december = LocalDate(2026, 12, 1)
        var start by mutableStateOf(LocalDate(2026, 11, 27))
        var end by mutableStateOf(LocalDate(2026, 12, 3))
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                BaseTheme { Box(Modifier.width(360.dp).testTag("month")) { RangeCalendar(start, end, { _, _ -> }, december) } }
            }
        }
        // Fill of the place before the 1st and of the place after the 31st.
        fun ends(): Pair<Boolean, Boolean> {
            val pixels = onNodeWithTag("month").captureToImage().toPixelMap()
            fun filled(day: Int, step: Int): Boolean {
                val box = onNodeWithContentDescription("December $day, 2026").fetchSemanticsNode().boundsInRoot
                return pixels[(box.center.x + step * 48).toInt(), box.center.y.toInt()] != pixels[1, 1]
            }
            return filled(1, -1) to filled(31, 1)
        }
        assertEquals(true to false, ends())
        start = LocalDate(2026, 12, 29)
        end = LocalDate(2027, 1, 2)
        waitForIdle()
        assertEquals(false to true, ends())
        start = LocalDate(2026, 12, 1)
        end = LocalDate(2026, 12, 31)
        waitForIdle()
        assertEquals(false to false, ends())
    }

    private fun ComposeUiTest.assertWeek(title: String, days: String) {
        waitForIdle()
        onNode(isHeading()).assertTextEquals(title.replace(' ', '\u00A0').replace("–\u00A0", "– ")).assertContentDescriptionEquals(days)
    }

    @Test
    fun weekViewShowsOneWeekAndItsTitle() = runComposeUiTest {
        var picked by mutableStateOf<LocalDate?>(null)
        setContent { BaseTheme { Calendar(picked, { picked = it }, LocalDate(2026, 12, 30), view = CalendarView.Week) } }
        val days = "December 27, 2026 – January 2, 2027"
        assertWeek("December 2026 – January 2027", days)
        onNodeWithContentDescription("December 26, 2026").assertDoesNotExist()
        onNodeWithContentDescription("January 3, 2027").assertDoesNotExist()
        onNodeWithContentDescription("January 2, 2027").performClick()
        assertEquals(LocalDate(2027, 1, 2), picked)
        onNodeWithContentDescription("Next week").performClick()
        assertWeek("January 2027", "January 3 – January 9, 2027")
        // Two quick taps are two weeks.
        mainClock.autoAdvance = false
        repeat(2) {
            onNodeWithContentDescription("Previous week").performClick()
            mainClock.advanceTimeBy(100)
        }
        mainClock.autoAdvance = true
        assertWeek("December 2026", "December 20 – December 26, 2026")
    }

    @Test
    fun weeksFollowTheFingerUpToTheLimits() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        val today = LocalDate(2026, 12, 11)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                BaseTheme {
                    Box(Modifier.width(360.dp).testTag("week")) {
                        Calendar(today, {}, today, minDate = today, maxDate = LocalDate(2026, 12, 26), view = CalendarView.Week)
                    }
                }
            }
        }
        fun swipe(left: Boolean) = onNodeWithTag("week").performTouchInput {
            val y = height * 0.8f
            val (from, to) = if (left) width * 0.8f to width * 0.2f else width * 0.2f to width * 0.8f
            swipe(Offset(from, y), Offset(to, y), 100)
        }
        onNodeWithContentDescription("Previous week").assertIsNotEnabled()
        onNodeWithContentDescription("December 10, 2026").assertIsNotEnabled()
        swipe(left = false)
        assertWeek("December 2026", "December 6 – December 12, 2026")
        swipe(left = true)
        assertWeek("December 2026", "December 13 – December 19, 2026")
        swipe(left = true)
        assertWeek("December 2026", "December 20 – December 26, 2026")
        onNodeWithContentDescription("Next week").assertIsNotEnabled()
        swipe(left = true)
        assertWeek("December 2026", "December 20 – December 26, 2026")
        direction = LayoutDirection.Rtl
        waitForIdle()
        swipe(left = true)
        assertWeek("December 2026", "December 13 – December 19, 2026")
    }

    @Test
    fun weekViewPicksAPeriod() = runComposeUiTest {
        var period by mutableStateOf<Pair<LocalDate?, LocalDate?>>(null to null)
        var month by mutableStateOf(LocalDate(2026, 12, 28))
        setContent {
            BaseTheme(reducedMotion = true) {
                RangeCalendar(
                    period.first, period.second, { from, to -> period = from to to }, month,
                    firstDayOfWeek = DayOfWeek.MONDAY, view = CalendarView.Week,
                )
            }
        }
        onNodeWithContentDescription("December 31, 2026").performClick()
        assertWeek("December 2026 – January 2027", "December 28, 2026 – January 3, 2027")
        onNodeWithContentDescription("Next week").performClick()
        onNodeWithContentDescription("January 5, 2027").performClick()
        assertEquals(LocalDate(2026, 12, 31) to LocalDate(2027, 1, 5), period)
        onNodeWithContentDescription("January 5, 2027").assertIsSelected()
        month = LocalDate(2027, 3, 1)
        assertWeek("March 2027", "March 1 – March 7, 2027")
    }

    /** Sizes of "Date picker / Mobile" in the Base Gallery file of Uber, at 375 wide. */
    @Test
    fun calendarHasTheSizesOfTheDesign() = runComposeUiTest {
        var labels by mutableStateOf(false)
        var view by mutableStateOf(CalendarView.Week)
        val from = LocalDate(2026, 12, 14)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                BaseTheme {
                    Box(Modifier.width(375.dp).testTag("calendar")) {
                        RangeCalendar(
                            from, LocalDate(2026, 12, 18), { _, _ -> }, from,
                            dayLabel = if (labels) ({ "$9" }) else null, view = view,
                        )
                    }
                }
            }
        }
        fun check(height: Int, day: Int, band: Int) {
            waitForIdle()
            assertEquals(height, onNodeWithTag("calendar").fetchSemanticsNode().size.height)
            val box = onNodeWithContentDescription("December 14, 2026").fetchSemanticsNode().boundsInRoot
            assertEquals(Size(48f, day.toFloat()), box.size)
            val pixels = onNodeWithTag("calendar").captureToImage().toPixelMap()
            val x = onNodeWithContentDescription("December 15, 2026").fetchSemanticsNode().boundsInRoot.left.toInt() + 2
            val rows = (box.top.toInt() - 3 until box.bottom.toInt() + 3).filter { pixels[x, it] != pixels[1, 1] }
            assertEquals(band, rows.last() - rows.first() + 1)
        }
        check(height = 176, day = 48, band = 44)
        labels = true
        check(height = 196, day = 70, band = 66)
        // December 2026 has 5 rows.
        view = CalendarView.Month
        check(height = 12 + 48 + 52 + 5 * 72 + 12, day = 70, band = 66)
        labels = false
        check(height = 12 + 48 + 52 + 5 * 52 + 12, day = 48, band = 44)
    }

    @Test
    fun aTouchedDayGetsALineAndAFill() = runComposeUiTest {
        val day = LocalDate(2026, 12, 11)
        var line = Color.Unspecified
        var gray = Color.Unspecified
        setContent {
            BaseTheme {
                line = BaseTheme.colors.borderSelected
                gray = BaseTheme.colors.backgroundTertiary
                Box(Modifier.width(375.dp).testTag("calendar")) { Calendar(null, {}, day) }
            }
        }
        val box = onNodeWithContentDescription("December 11, 2026").fetchSemanticsNode().boundsInRoot
        fun look() = onNodeWithTag("calendar").captureToImage().toPixelMap().let {
            it[box.center.x.toInt(), box.top.toInt() + 1] to it[box.center.x.toInt(), box.top.toInt() + 6]
        }
        val (edge, fill) = look()
        assertEquals(edge, fill)
        val node = onNodeWithContentDescription("December 11, 2026")
        node.performMouseInput { moveTo(center) }
        waitForIdle()
        assertEquals(line to fill, look())
        node.performTouchInput { down(center) }
        mainClock.advanceTimeBy(300)
        // On a computer the focus ring covers the line now.
        assertEquals(gray, look().second)
    }

    @Test
    fun calendarArrowsHaveNoFillWhileDisabled() = runComposeUiTest {
        val day = LocalDate(2026, 12, 11)
        setContent { BaseTheme { Box(Modifier.testTag("month")) { Calendar(day, {}, day, minDate = day, maxDate = day) } } }
        val arrow = onNodeWithContentDescription("Previous month").assertIsNotEnabled().fetchSemanticsNode().boundsInRoot
        val pixels = onNodeWithTag("month").captureToImage().toPixelMap()
        assertEquals(pixels[1, 1], pixels[arrow.center.x.toInt(), arrow.top.toInt() + 4])
    }

    @Test
    fun headerIconsHighlightACircle() = runComposeUiTest {
        setContent { BaseTheme { Box(Modifier.size(64.dp).testTag("bar")) { HeaderIcon(MaterialSymbols.Rounded.Search, "Search", {}) } } }
        val calm = onNodeWithTag("bar").captureToImage().toPixelMap()
        onNode(hasClickAction()).performTouchInput { down(center) }
        waitForIdle()
        val pressed = onNodeWithTag("bar").captureToImage().toPixelMap()
        val columns = (0 until calm.width).filter { x -> (0 until calm.height).any { calm[x, it] != pressed[x, it] } }
        val rows = (0 until calm.height).filter { y -> (0 until calm.width).any { calm[it, y] != pressed[it, y] } }
        assertTrue(columns.isNotEmpty(), "No highlight")
        val (width, height) = columns.last() - columns.first() to rows.last() - rows.first()
        assertTrue(abs(width - height) <= 1, "$width x $height")
    }

    /** 5:30 reads from left to right in Arabic and Hebrew too. The date and AM or PM turn around. */
    @Test
    fun hoursStayLeftOfTheMinutes() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            BaseTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    DateTimePicker(LocalDateTime(2026, 9, 30, 10, 30), {}, LocalDate(2026, 9, 30))
                }
            }
        }
        fun order() = listOf("Date", "Hour", "Minute", "AM or PM")
            .sortedBy { onNodeWithContentDescription(it).getUnclippedBoundsInRoot().left }
        assertEquals(listOf("Date", "Hour", "Minute", "AM or PM"), order())
        direction = LayoutDirection.Rtl
        waitForIdle()
        assertEquals(listOf("AM or PM", "Hour", "Minute", "Date"), order())
    }

    @Test
    fun timePickerKeepsTheHalfOfTheDay() = runComposeUiTest {
        var time by mutableStateOf(LocalTime(17, 30))
        setContent { BaseTheme { TimePicker(time, { time = it }) } }
        onNodeWithContentDescription("Hour").performSemanticsAction(SemanticsActions.SetProgress) { it(0f) }
        assertEquals(LocalTime(13, 30), time)
        onNodeWithContentDescription("AM or PM").performSemanticsAction(SemanticsActions.SetProgress) { it(0f) }
        assertEquals(LocalTime(1, 30), time)
    }

    @Test
    fun tabsAndBottomNavigationSelect() = runComposeUiTest {
        var tab by mutableStateOf(0)
        setContent { BaseTheme { Tabs(listOf(Tab("Menu"), Tab("Info")), tab, { tab = it }) } }
        onNodeWithText("Info").performClick().assertIsSelected()
        assertEquals(1, tab)
    }

    @Test
    fun onlyDirectionalIconsFlipInRightToLeftLayouts() = runComposeUiTest {
        setContent {
            BaseTheme {
                Column {
                    Icon(MaterialSymbols.Rounded.Arrow_back, null, Modifier.testTag("back"))
                    Icon(MaterialSymbols.Rounded.Search, null, Modifier.testTag("search"))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Icon(MaterialSymbols.Rounded.Arrow_back, null, Modifier.testTag("back rtl"))
                        Icon(MaterialSymbols.Rounded.Search, null, Modifier.testTag("search rtl"))
                    }
                }
            }
        }
        // Dark pixels left of the middle minus those right of it.
        fun lean(tag: String): Float {
            val pixels = onNodeWithTag(tag).captureToImage().toPixelMap()
            var sum = 0f
            for (x in 0 until pixels.width) for (y in 0 until pixels.height) {
                val ink = pixels[x, y].alpha * (1 - pixels[x, y].red)
                sum += if (x < pixels.width / 2) ink else -ink
            }
            return sum
        }
        assertTrue(abs(lean("back")) > 1f)
        assertEquals(-lean("back"), lean("back rtl"), 1f)
        assertEquals(lean("search"), lean("search rtl"), 1f)
    }

    @Test
    fun fieldsSayTheirNameAndWhatWasTyped() = runComposeUiTest {
        setContent { BaseTheme { TextField("Ada", {}, label = "Full name", hint = "As on your ID") } }
        val field = onNode(hasSetTextAction()).fetchSemanticsNode().config
        assertEquals("Ada", field[SemanticsProperties.EditableText].text)
        assertTrue("Full name" in field[SemanticsProperties.ContentDescription].joinToString())
    }

    @Test
    fun phoneFieldDropsAPastedCountryCode() = runComposeUiTest {
        var number by mutableStateOf("")
        setContent { BaseTheme { PhoneNumberField(number, { number = it }, Countries.find("US")!!, {}, label = "Phone") } }
        onNode(hasSetTextAction()).performTextInput("+1 (415) 555-0132")
        assertEquals("4155550132", number)
    }

    @Test
    fun paginationMovesAndStopsAtTheEnds() = runComposeUiTest {
        var page by mutableStateOf(1)
        setContent { BaseTheme { Pagination(page, 3, { page = it }) } }
        onNodeWithContentDescription("Previous page").assertDoesNotExist()
        repeat(2) { onNodeWithContentDescription("Next page").performClick() }
        assertEquals(3, page)
        onNodeWithContentDescription("Next page").assertDoesNotExist()
    }

    @Test
    fun pageControlIsAdjustable() = runComposeUiTest {
        var page by mutableStateOf(3)
        setContent { BaseTheme { PageControl(9, page, onPageChange = { page = it }, label = "Photos") } }
        fun request(by: Float) = onNodeWithContentDescription("Photos").performSemanticsAction(SemanticsActions.SetProgress) { it(page + by) }
        request(1f)
        assertEquals(4, page)
        request(-1f)
        assertEquals(3, page)
    }

    @Test
    fun progressIsSpoken() = runComposeUiTest {
        setContent { BaseTheme { ProgressBar(0.4f) } }
        val bar = onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)).fetchSemanticsNode().config
        assertTrue("40" in bar[SemanticsProperties.StateDescription])
        val name = bar.getOrNull(SemanticsProperties.Text)?.joinToString { it.text } ?: bar[SemanticsProperties.ContentDescription].joinToString()
        assertEquals("Loading", name)
    }

    @Test
    fun tableSortsByItsHeaders() = runComposeUiTest {
        var sorted by mutableStateOf<Int?>(null)
        var tapped: String? = null
        setContent {
            BaseTheme {
                Table(
                    listOf(TableColumn<String>("Place") { TableText(it) }, TableColumn<String>("Fare", sortable = true) { TableText("$" + it.length) }),
                    listOf("Airport"), sortedColumn = sorted, onSort = { sorted = it }, onRowClick = { tapped = it },
                )
            }
        }
        onNodeWithText("Fare").performClick()
        assertEquals(1, sorted)
        onNodeWithText("Airport").performClick()
        assertEquals("Airport", tapped)
    }

    @Test
    fun nonModalSheetLeavesTheScreenUsable() = runComposeUiTest {
        var taps = 0
        setContent {
            BaseTheme {
                Button("Behind", { taps++ })
                Sheet(true, {}, state = rememberSheetState(SheetDetent.Collapsed), modal = false, title = "Nearby") { Text("Place") }
            }
        }
        onNodeWithText("Behind").performClick()
        assertEquals(1, taps)
        onNodeWithText("Nearby").assertIsDisplayed()
    }

    @Test
    fun snackbarsWaitForEachOther() = runComposeUiTest {
        val state = SnackbarState()
        val results = mutableListOf<SnackbarResult>()
        setContent {
            BaseTheme {
                SnackbarHost(state)
                LaunchedEffect(Unit) { results += state.show("First", "Undo") }
                LaunchedEffect(Unit) { results += state.show("Second", "Undo") }
            }
        }
        onNodeWithText("First").assertExists()
        onNodeWithText("Second").assertDoesNotExist()
        onNodeWithText("Undo").performClick()
        waitForIdle()
        onNodeWithText("Second").assertExists()
        assertEquals(listOf(SnackbarResult.ActionPerformed), results)
    }

    @Test
    fun draggableListMovesWithoutDragging() = runComposeUiTest {
        var stops by mutableStateOf(listOf("Airport", "Hotel"))
        setContent {
            BaseTheme { DraggableList(stops, { from, to -> stops = stops.toMutableList().apply { add(to, removeAt(from)) } }, { it }) }
        }
        val actions = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions)).fetchSemanticsNodes()
            .flatMap { it.config[SemanticsActions.CustomActions] }
        actions.first { it.label == "Move down" }.action()
        waitForIdle()
        assertEquals(listOf("Hotel", "Airport"), stops)
    }

    @Test
    fun largeTextWrapsBeforeItIsCut() = runComposeUiTest {
        var scale by mutableStateOf(1f)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, scale)) {
                BaseTheme { Button("Continue to payment", {}, Modifier.width(200.dp)) }
            }
        }
        fun lines(): Int {
            val results = mutableListOf<TextLayoutResult>()
            onNodeWithText("Continue to payment", useUnmergedTree = true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
            return results.single().lineCount
        }
        assertEquals(1, lines())
        scale = 2f
        waitForIdle()
        assertEquals(2, lines())
    }

    @Test
    fun sheetComesBackWhenTheAppKeepsItOpen() = runComposeUiTest {
        var asked = 0
        setContent { BaseTheme { Sheet(true, { asked++ }, title = "Payment") { Text("Card") } } }
        val top = onNodeWithText("Payment").fetchSemanticsNode().boundsInRoot.top
        onNodeWithText("Payment").performTouchInput { swipeDown(endY = bottom + 600f) }
        waitForIdle()
        assertEquals(1, asked)
        assertEquals(top, onNodeWithText("Payment").fetchSemanticsNode().boundsInRoot.top)
    }

    @Test
    fun sheetStopsSwipingOnceItMustStay() = runComposeUiTest {
        var dismissible by mutableStateOf(true)
        var asked = 0
        setContent { BaseTheme { Sheet(true, { asked++ }, title = "Payment", dismissible = dismissible) { Text("Card") } } }
        waitForIdle()
        dismissible = false
        waitForIdle()
        onNodeWithText("Payment").performTouchInput { swipeDown(endY = bottom + 600f) }
        waitForIdle()
        assertEquals(0, asked)
        onNodeWithText("Payment").assertIsDisplayed()
    }

    @Test
    fun wheelsFitTheWidthAtEveryTextSize() = runComposeUiTest {
        var scale by mutableStateOf(1f)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, scale)) {
                BaseTheme { Box(Modifier.width(360.dp)) { DateTimePicker(LocalDateTime(2026, 9, 30, 10, 30), {}, LocalDate(2026, 9, 30)) } }
            }
        }
        for (size in listOf(1f, 1.3f, 1.5f, 2f)) {
            scale = size
            waitForIdle()
            val wheels = listOf("Date", "Hour", "Minute", "AM or PM").map { onNodeWithContentDescription(it).fetchSemanticsNode().boundsInRoot }
            assertTrue(wheels.all { it.width > 40f } && wheels.last().right <= 360.5f, "at $size: $wheels")
        }
    }

    @Test
    fun theWholeTagRemovesItself() = runComposeUiTest {
        var removed = 0
        var opened = 0
        setContent {
            // Phones make small touch areas larger, desktops do not.
            val touch = LocalViewConfiguration.current
            val phone = object : ViewConfiguration by touch {
                override val minimumTouchTargetSize = DpSize(48.dp, 48.dp)
            }
            CompositionLocalProvider(LocalViewConfiguration provides phone) {
                BaseTheme {
                    Column(verticalArrangement = Arrangement.spacedBy(32.dp)) {
                        Tag("Food", onDismiss = { removed++ })
                        Tag("Rides", onClick = { opened++ }, onDismiss = { removed += 10 })
                    }
                }
            }
        }
        onNodeWithText("Food").performClick()
        onNodeWithText("Rides").performClick()
        assertEquals(1 to 1, removed to opened)
        // Screen readers reach the cross as the action "delete" of the tag, which is one element with every action.
        val actions = onNodeWithText("Rides").fetchSemanticsNode().config[SemanticsActions.CustomActions]
        assertEquals(listOf("delete"), actions.map { it.label })
        onNodeWithText("Rides").performTouchInput { click(centerRight - Offset(6f, 0f)) }
        assertEquals(11, removed)
    }

    /** TalkBack reads a row with everything in it, so a radio in a selected row would say "Selected" again. */
    @Test
    fun rowsSayTheirStateOnce() = runComposeUiTest {
        setContent {
            BaseTheme {
                Column {
                    Tile("Home", {}, selected = true, trailing = { Radio(true, null) })
                    ListItem("Work", onClick = {}, selected = false, trailing = { Radio(false, null) })
                    ListItem("Quiet ride", onClick = {}, trailing = { Switch(true, null) })
                }
            }
        }
        onAllNodes(isSelectable(), useUnmergedTree = true).assertCountEquals(2)
        onAllNodes(isToggleable(), useUnmergedTree = true).assertCountEquals(1)
    }

    @Test
    fun avatarBadgeSitsOnTheCircle() = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                BaseTheme { Avatar("Ada", size = AvatarSize.XXLarge, badge = { Box(Modifier.size(10.dp).testTag("badge")) }) }
            }
        }
        val avatar = onRoot().fetchSemanticsNode().boundsInRoot
        val badge = onNodeWithTag("badge").fetchSemanticsNode().boundsInRoot
        val center = AvatarSize.XXLarge.diameter.value / 2
        val distance = hypot(badge.center.x - avatar.left - center, badge.center.y - avatar.top - center)
        assertEquals(center, distance, 1.5f)
    }

    @Test
    fun longDialCodesAreShownInFull() = runComposeUiTest {
        val country = Country("AS", "American Samoa", "+1684")
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f, 1.3f)) {
                BaseTheme { PhoneNumberField("", {}, country, {}) }
            }
        }
        val results = mutableListOf<TextLayoutResult>()
        val code = onNodeWithText("+1684", useUnmergedTree = true)
        code.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        assertTrue(results.single().size.width >= results.single().multiParagraph.maxIntrinsicWidth)
    }

    @Test
    fun codesReadFromLeftToRightInEveryLanguage() = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                BaseTheme {
                    Column {
                        PinCode("12", {})
                        PhoneNumberField("701", {}, Country("KZ", "Kazakhstan", "+7"), {})
                    }
                }
            }
        }
        fun left(text: String) = onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left
        assertTrue(left("1") < left("2"))
        val results = mutableListOf<TextLayoutResult>()
        onNodeWithText("+7", useUnmergedTree = true).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        assertTrue(results.single().getBoundingBox(0).left < results.single().getBoundingBox(1).left, "the plus comes first")
    }
}
