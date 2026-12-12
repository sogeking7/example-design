package io.baseui

import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import io.baseui.components.Calendar
import io.baseui.components.CalendarMenu
import io.baseui.components.CalendarSize
import io.baseui.components.CalendarView
import io.baseui.components.DatePicker
import io.baseui.components.RangeCalendar
import io.baseui.components.RangeSlider
import io.baseui.components.Slider
import io.baseui.components.Tile
import io.baseui.theme.BaseTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** The variants of the Figma file that the tile, the calendar and the slider show: loading, held states, sizes, menus. */
@OptIn(ExperimentalTestApi::class)
class PickerVariantsTest {
    /** A source that keeps one interaction, as the catalog holds a press or the focus still. */
    private class HeldSource(private val held: Interaction) : MutableInteractionSource {
        private val live = MutableSharedFlow<Interaction>(extraBufferCapacity = 16)
        override val interactions: Flow<Interaction> = flow {
            emit(held)
            emitAll(live)
        }
        override suspend fun emit(interaction: Interaction) = live.emit(interaction)
        override fun tryEmit(interaction: Interaction): Boolean = live.tryEmit(interaction)
    }

    private object Keyboard : InputModeManager {
        override val inputMode: InputMode = InputMode.Keyboard
        override fun requestInputMode(inputMode: InputMode): Boolean = inputMode == InputMode.Keyboard
    }

    /** One pixel to one dp, in the light theme, with a keyboard in use so that a focus ring shows. */
    private fun ComposeUiTest.setSized(content: @Composable () -> Unit) = setContent {
        CompositionLocalProvider(LocalDensity provides Density(1f), LocalInputModeManager provides Keyboard) {
            BaseTheme(darkTheme = false) { content() }
        }
    }

    private fun ComposeUiTest.pixels(tag: String) = onNodeWithTag(tag).captureToImage().toPixelMap()

    // Tile

    @Test
    fun aLoadingTileSaysLoadingIgnoresTapsAndKeepsItsHeight() = runComposeUiTest {
        var taps = 0
        var loading by mutableStateOf(false)
        setSized {
            Box(Modifier.width(163.dp)) {
                Tile("Ride", { taps++ }, Modifier.testTag("tile"), lines = listOf("4 min away"), loading = loading)
            }
        }
        val height = onNodeWithTag("tile").fetchSemanticsNode().size.height
        loading = true
        waitForIdle()
        assertEquals(height, onNodeWithTag("tile").fetchSemanticsNode().size.height)
        onNodeWithContentDescription("Loading").assertExists()
        onAllNodesWithText("Ride").assertCountEquals(0)
        onNodeWithTag("tile").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Role))
        onNodeWithTag("tile").assert(!hasClickAction())
        onNodeWithTag("tile").performTouchInput { click(center) }
        waitForIdle()
        assertEquals(0, taps)
    }

    @Test
    fun aLoadingTileDrawsBarsInPlaceOfTheTitleAndTheLines() = runComposeUiTest {
        var fill = Color.Unspecified
        setSized {
            // A tile with a border: its white is in no placeholder, whatever the moment of the shimmer.
            fill = BaseTheme.colors.backgroundPrimary
            Box(Modifier.width(163.dp)) {
                Tile("Ride", {}, Modifier.testTag("tile"), lines = listOf("4 min away"), selected = false, loading = true)
            }
        }
        val map = pixels("tile")
        // Padding 16, then the label bar of 80 by 16 at the top of a line of 20, then 2 and a detail bar of 100 by 16
        // in the middle of a line of 20.
        assertNotEquals(fill, map[16 + 40, 16 + 8])
        assertEquals(fill, map[16 + 90, 16 + 8])
        assertEquals(fill, map[16 + 40, 16 + 18])
        assertNotEquals(fill, map[16 + 90, 16 + 20 + 2 + 10])
        assertEquals(fill, map[16 + 110, 16 + 20 + 2 + 10])
    }

    @Test
    fun aLoadingSelectedTileKeepsTheThinBorderOfAnUnselectedOne() = runComposeUiTest {
        var loading by mutableStateOf(false)
        var thin = Color.Unspecified
        var picked = Color.Unspecified
        setSized {
            thin = BaseTheme.colors.borderOpaque
            picked = BaseTheme.colors.borderSelected
            Box(Modifier.width(163.dp)) {
                Tile("Ride", {}, Modifier.testTag("tile"), selected = true, loading = loading)
            }
        }
        fun edge(x: Int) = pixels("tile").let { it[x, it.height / 2] }
        assertEquals(picked, edge(2))
        loading = true
        waitForIdle()
        assertEquals(thin, edge(1))
        assertNotEquals(thin, edge(2))
    }

    @Test
    fun aTileShowsThePressAndTheFocusThatItsSourceHolds() = runComposeUiTest {
        var source by mutableStateOf<MutableInteractionSource>(MutableInteractionSource())
        var accent = Color.Unspecified
        setSized {
            accent = BaseTheme.colors.borderAccent
            Box(Modifier.width(163.dp)) { Tile("Ride", {}, Modifier.testTag("tile"), interactionSource = source) }
        }
        fun middle() = pixels("tile").let { it[it.width / 2, it.height - 6] }
        fun edge() = pixels("tile").let { it[1, it.height / 2] }
        val calm = middle()
        val calmEdge = edge()
        source = HeldSource(PressInteraction.Press(Offset.Zero))
        waitForIdle()
        assertNotEquals(calm, middle())
        source = HeldSource(FocusInteraction.Focus())
        waitForIdle()
        assertNotEquals(calmEdge, edge())
        assertEquals(accent, edge())
    }

    // Slider

    @Test
    fun aSliderShowsTheKnobInUseWhileItsSourceHoldsAPress() = runComposeUiTest {
        var source by mutableStateOf<MutableInteractionSource>(MutableInteractionSource())
        var ink = Color.Unspecified
        setSized {
            ink = BaseTheme.colors.contentPrimary
            Box(Modifier.width(300.dp)) {
                Slider(50f, {}, "Volume", Modifier.testTag("slider"), valueRange = 0f..100f, label = { "${it.toInt()}" }, interactionSource = source)
            }
        }
        fun knobCenter() = pixels("slider").let { it[it.width / 2, it.height / 2] }
        onAllNodesWithText("50").assertCountEquals(0)
        assertNotEquals(ink, knobCenter())
        source = HeldSource(PressInteraction.Press(Offset.Zero))
        waitForIdle()
        onNodeWithText("50").assertExists()
        assertEquals(ink, knobCenter())
    }

    @Test
    fun aRangeSliderHoldsEachKnobWithItsOwnSource() = runComposeUiTest {
        setSized {
            Box(Modifier.width(300.dp)) {
                RangeSlider(
                    20f..80f, {}, "Lowest", "Highest", valueRange = 0f..100f, label = { "${it.toInt()}" },
                    endInteractionSource = HeldSource(PressInteraction.Press(Offset.Zero)),
                )
            }
        }
        onNodeWithText("80").assertExists()
        onAllNodesWithText("20").assertCountEquals(0)
    }

    @Test
    fun aTouchOnTheSliderReachesTheSourceOfTheKnob() = runComposeUiTest {
        val source = MutableInteractionSource()
        val heard = mutableStateListOf<Interaction>()
        setSized {
            LaunchedEffect(source) { source.interactions.collect { heard += it } }
            Box(Modifier.width(300.dp)) { Slider(50f, {}, "Volume", Modifier.testTag("slider"), valueRange = 0f..100f, interactionSource = source) }
        }
        onNodeWithTag("slider").performTouchInput { down(center) }
        waitForIdle()
        assertTrue(heard.any { it is PressInteraction.Press })
        onNodeWithTag("slider").performTouchInput { up() }
        waitForIdle()
        assertTrue(heard.any { it is PressInteraction.Release })
    }

    // Calendar

    @Test
    fun aSmallCalendarHasTheSizesOfTheDesign() = runComposeUiTest {
        var labels by mutableStateOf(false)
        var view by mutableStateOf(CalendarView.Week)
        val from = LocalDate(2026, 12, 14)
        setSized {
            Box(Modifier.width(320.dp).testTag("calendar")) {
                RangeCalendar(
                    from, LocalDate(2026, 12, 18), { _, _ -> }, from,
                    dayLabel = if (labels) ({ "$9" }) else null, view = view, size = CalendarSize.Small,
                )
            }
        }
        fun check(height: Int, day: Int, band: Int) {
            waitForIdle()
            assertEquals(height, onNodeWithTag("calendar").fetchSemanticsNode().size.height)
            val box = onNodeWithContentDescription("December 14, 2026").fetchSemanticsNode().boundsInRoot
            assertEquals(Size(40f, day.toFloat()), box.size)
            val map = pixels("calendar")
            val x = onNodeWithContentDescription("December 15, 2026").fetchSemanticsNode().boundsInRoot.left.toInt() + 2
            val rows = (box.top.toInt() - 3 until box.bottom.toInt() + 3).filter { map[x, it] != map[1, 1] }
            assertEquals(band, rows.last() - rows.first() + 1)
        }
        // Figma "Date picker" Size=Small: a week of 160, days of 40 in rows of 44 and a band of 36.
        check(height = 160, day = 40, band = 36)
        labels = true
        check(height = 12 + 48 + 44 + 64 + 12, day = 60, band = 56)
        view = CalendarView.Month
        check(height = 12 + 48 + 44 + 5 * 64 + 12, day = 60, band = 56)
        labels = false
        check(height = 12 + 48 + 44 + 5 * 44 + 12, day = 40, band = 36)
    }

    @Test
    fun aSmallCalendarHasSmallerNumbersAndTitle() = runComposeUiTest {
        var size by mutableStateOf(CalendarSize.Medium)
        setSized { Box(Modifier.width(375.dp)) { Calendar(null, {}, LocalDate(2026, 12, 1), size = size) } }
        fun titleHeight() = onNode(isHeading()).fetchSemanticsNode().size.height
        assertEquals(24, titleHeight())
        size = CalendarSize.Small
        waitForIdle()
        assertEquals(20, titleHeight())
    }

    @Test
    fun theMonthAndYearSelectorGoesToAnotherMonthAndYear() = runComposeUiTest {
        setSized { Box(Modifier.width(375.dp)) { Calendar(null, {}, LocalDate(2026, 12, 1), monthYearSelector = true) } }
        // Two buttons in place of the heading, that say whether their menu is open.
        onAllNodes(isHeading()).assertCountEquals(0)
        val month = onNodeWithText("December")
        assertEquals(Role.Button, month.fetchSemanticsNode().config.getOrNull(SemanticsProperties.Role))
        month.performClick()
        waitForIdle()
        // While the menu is open the days are out of reach.
        onAllNodesWithContentDescription("December 1, 2026").assertCountEquals(0)
        onAllNodesWithText("December").assertCountEquals(2)
        // The menu starts at the shown month: earlier months are a scroll away.
        onNodeWithText("March").performScrollTo().performClick()
        waitForIdle()
        onNodeWithContentDescription("March 1, 2026").assertExists()
        onAllNodesWithText("January").assertCountEquals(0)
        onNodeWithText("2026").performClick()
        waitForIdle()
        onNodeWithText("2027").performClick()
        waitForIdle()
        onNodeWithContentDescription("March 1, 2027").assertExists()
        onNodeWithText("March").assertExists()
    }

    @Test
    fun aMenuOfTheSelectorCanBeOpenFromTheStart() = runComposeUiTest {
        setSized {
            Box(Modifier.width(375.dp).testTag("calendar")) {
                Calendar(
                    null, {}, LocalDate(2026, 12, 1), monthYearSelector = true, openMenu = CalendarMenu.Month,
                    minDate = LocalDate(2026, 11, 15),
                )
            }
        }
        onAllNodes(hasText("December")).assertCountEquals(2)
        onAllNodes(hasText("December") and SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected))[0].assertIsSelected()
        onNodeWithText("October").assertIsNotEnabled()
        onNodeWithText("November").assertIsEnabled()
        // A tap on the calendar outside the menu closes it.
        onNodeWithTag("calendar").performTouchInput { click(Offset(20f, bottom - 20f)) }
        waitForIdle()
        onAllNodesWithText("November").assertCountEquals(0)
        onNodeWithContentDescription("December 1, 2026").assertExists()
    }

    @Test
    fun theYearMenuStartsAtTheShownYearAndBackClosesIt() = runComposeUiTest {
        val input = DirectNavigationEventInput()
        setContent {
            val dispatcher = checkNotNull(LocalNavigationEventDispatcherOwner.current).navigationEventDispatcher
            DisposableEffect(dispatcher) {
                dispatcher.addInput(input)
                onDispose { dispatcher.removeInput(input) }
            }
            CompositionLocalProvider(LocalDensity provides Density(1f)) {
                BaseTheme(darkTheme = false) {
                    Column(Modifier.width(320.dp)) {
                        Calendar(null, {}, LocalDate(2026, 12, 1), size = CalendarSize.Small, monthYearSelector = true, openMenu = CalendarMenu.Year)
                    }
                }
            }
        }
        // Base Web's years go from 2000 to 2030; the shown one is in sight.
        onAllNodesWithText("2026").assertCountEquals(2)
        onNodeWithText("2000").assertExists()
        onNodeWithText("2030").assertExists()
        onAllNodesWithText("2031").assertCountEquals(0)
        runOnIdle {
            input.backStarted(NavigationEvent(NavigationEvent.EDGE_LEFT, 0f))
            input.backCompleted()
        }
        waitForIdle()
        onAllNodesWithText("2030").assertCountEquals(0)
        onNodeWithText("2026").assertExists()
    }

    @Test
    fun aDatePickerOpensACalendarOfItsCalendarSize() = runComposeUiTest {
        setSized {
            Box(Modifier.width(375.dp)) { DatePicker(null, {}, LocalDate(2026, 12, 11), label = "Date", calendarSize = CalendarSize.Small) }
        }
        onNodeWithContentDescription("Date", substring = true).performClick()
        waitForIdle()
        assertEquals(Size(40f, 40f), onNodeWithContentDescription("December 11, 2026").fetchSemanticsNode().boundsInRoot.size)
    }

    @Test
    fun theOtherButtonOfTheSelectorSwitchesTheMenu() = runComposeUiTest {
        setSized {
            Box(Modifier.width(375.dp)) {
                Calendar(null, {}, LocalDate(2026, 12, 1), monthYearSelector = true, openMenu = CalendarMenu.Month)
            }
        }
        onNodeWithText("November").assertExists()
        onNodeWithText("2026").performClick()
        waitForIdle()
        onAllNodesWithText("November").assertCountEquals(0)
        onNodeWithText("2027").assertExists()
        // The arrows stay in reach and close the menu.
        onNodeWithContentDescription("Next month").performClick()
        waitForIdle()
        onAllNodesWithText("2027").assertCountEquals(1)
        onNodeWithText("January").assertExists()
        onNodeWithContentDescription("January 1, 2027").assertExists()
    }

    @Test
    fun tabGoesFromTheSelectorIntoItsOpenMenu() = runComposeUiTest {
        setSized {
            Box(Modifier.width(375.dp)) {
                Calendar(null, {}, LocalDate(2026, 12, 1), monthYearSelector = true, openMenu = CalendarMenu.Year)
            }
        }
        // The year button says that its menu is open.
        onNode(hasText("2026") and hasStateDescription("Expanded")).requestFocus()
        onRoot().performKeyInput { pressKey(Key.Tab) }
        waitForIdle()
        onNode(isFocused()).assert(hasText("2000"))
        // After the menu comes the next arrow, and the hidden days are skipped.
        onNodeWithContentDescription("Next month").requestFocus()
        onRoot().performKeyInput { pressKey(Key.Tab) }
        waitForIdle()
        onAllNodes(isFocused(), useUnmergedTree = true).fetchSemanticsNodes().forEach {
            assertTrue(it.config.getOrNull(SemanticsProperties.ContentDescription)?.single()?.contains(", 2026") != true)
        }
        onRoot().performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        onAllNodesWithText("2000").assertCountEquals(0)
    }
}
