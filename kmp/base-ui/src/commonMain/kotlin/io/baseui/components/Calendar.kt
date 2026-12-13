package io.baseui.components

import io.baseui.foundation.withClickSound
import io.baseui.foundation.singleTouch
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Calendar_today
import com.composables.icons.materialsymbols.rounded.Chevron_left
import com.composables.icons.materialsymbols.rounded.Chevron_right
import com.composables.icons.materialsymbols.rounded.Keyboard_arrow_down
import io.baseui.foundation.AnchoredPopup
import io.baseui.foundation.Announcement
import io.baseui.foundation.PopupSide
import io.baseui.foundation.baseIndication
import io.baseui.foundation.collectIsShownPressedAsState
import io.baseui.foundation.focusRing
import io.baseui.foundation.iconScale
import io.baseui.foundation.roomyLines
import io.baseui.theme.BaseElevatedTheme
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import io.baseui.theme.baseShadow
import kotlin.math.max
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus

/** How many days a [Calendar] shows at once. */
public enum class CalendarView {
    /** A whole month, to look far ahead. */
    Month,

    /** One row of 7 days, for a quick choice in the next days. People swipe it sideways or use the arrows. */
    Week,
}

/** The size of a [Calendar]: of its days, the names of the weekdays, the title and the arrows. */
public enum class CalendarSize(
    internal val day: Dp,
    internal val tallDay: Dp,
    internal val row: Dp,
    internal val tallRow: Dp,
    internal val numberGap: Dp,
    internal val arrow: ButtonSize,
    internal val selector: ButtonSize,
    internal val menu: FieldSize,
) {
    /** Days of 40 in rows of 44, with smaller text and arrows: for a narrow place, such as a phone of 320 wide. */
    Small(40.dp, 60.dp, 44.dp, 64.dp, 0.dp, ButtonSize.Small, ButtonSize.Small, FieldSize.Small),

    /** Days of 48 in rows of 52. The default. */
    Medium(48.dp, 70.dp, 52.dp, 72.dp, 2.dp, ButtonSize.Medium, ButtonSize.Medium, FieldSize.Medium),
    ;

    internal val number: TextStyle
        @Composable @ReadOnlyComposable get() = if (this == Small) BaseTheme.typography.paragraphSmall else BaseTheme.typography.paragraphMedium

    internal val weekday: TextStyle
        @Composable @ReadOnlyComposable get() = if (this == Small) BaseTheme.typography.labelSmall else BaseTheme.typography.labelMedium

    internal val title: TextStyle
        @Composable @ReadOnlyComposable get() = if (this == Small) BaseTheme.typography.labelMedium else BaseTheme.typography.labelLarge
}

/** A menu of the month and year selector of a [Calendar]. */
public enum class CalendarMenu {
    /** The months of the year that shows. */
    Month,

    /** The years people can go to. */
    Year,
}

/**
 * A month or a week of days to pick one date from.
 *
 * @param selected the picked date, or null.
 * @param month any day in the month or week that shows first. Arrows move to the others.
 * @param minDate first date people can pick.
 * @param maxDate last date people can pick.
 * @param isEnabled turns off single dates, e.g. sold-out days.
 * @param dayLabel short text below a day, such as a price.
 * @param firstDayOfWeek start of the week.
 * @param view a month or a week.
 * @param size of the days, the weekdays, the title and the arrows.
 * @param monthYearSelector replaces the title of a month with two buttons, the month and the year, that each open a menu
 *   to go there. A week keeps its title.
 * @param openMenu the menu of [monthYearSelector] that is open when the calendar first shows. A tap closes it.
 */
@Composable
public fun Calendar(
    selected: LocalDate?,
    onSelect: (LocalDate) -> Unit,
    month: LocalDate,
    modifier: Modifier = Modifier,
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
    isEnabled: (LocalDate) -> Boolean = { true },
    dayLabel: ((LocalDate) -> String?)? = null,
    firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY,
    strings: DateTimeStrings = BaseTheme.strings.dateTime,
    view: CalendarView = CalendarView.Month,
    size: CalendarSize = CalendarSize.Medium,
    monthYearSelector: Boolean = false,
    openMenu: CalendarMenu? = null,
) {
    Days(
        selected, null, onSelect, month, modifier, minDate, maxDate, isEnabled, dayLabel, firstDayOfWeek, strings, view, size,
        monthYearSelector, openMenu,
    )
}

/**
 * A [Calendar] that picks a period. The first tap sets the start and the second the end.
 *
 * @param start first day of the period, or null.
 * @param end last day of the period, or null while only the start is picked.
 * @param size of the days, the weekdays, the title and the arrows.
 * @param monthYearSelector replaces the title of a month with two buttons that open a menu of months and of years.
 * @param openMenu the menu of [monthYearSelector] that is open when the calendar first shows.
 */
@Composable
public fun RangeCalendar(
    start: LocalDate?,
    end: LocalDate?,
    onRangeChange: (start: LocalDate, end: LocalDate?) -> Unit,
    month: LocalDate,
    modifier: Modifier = Modifier,
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
    isEnabled: (LocalDate) -> Boolean = { true },
    dayLabel: ((LocalDate) -> String?)? = null,
    firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY,
    strings: DateTimeStrings = BaseTheme.strings.dateTime,
    view: CalendarView = CalendarView.Month,
    size: CalendarSize = CalendarSize.Medium,
    monthYearSelector: Boolean = false,
    openMenu: CalendarMenu? = null,
) {
    val pick = { date: LocalDate ->
        if (start == null || end != null || date < start) onRangeChange(date, null) else onRangeChange(start, date)
    }
    Days(start, end, pick, month, modifier, minDate, maxDate, isEnabled, dayLabel, firstDayOfWeek, strings, view, size, monthYearSelector, openMenu)
}

@Composable
private fun Days(
    start: LocalDate?,
    end: LocalDate?,
    onSelect: (LocalDate) -> Unit,
    first: LocalDate,
    modifier: Modifier,
    minDate: LocalDate?,
    maxDate: LocalDate?,
    isEnabled: (LocalDate) -> Boolean,
    dayLabel: ((LocalDate) -> String?)?,
    firstDayOfWeek: DayOfWeek,
    strings: DateTimeStrings,
    view: CalendarView,
    size: CalendarSize,
    selector: Boolean,
    openMenu: CalendarMenu?,
) {
    val c = BaseTheme.colors
    Column(modifier.fillMaxWidth().background(c.backgroundPrimary).padding(12.dp)) {
        val day: @Composable RowScope.(LocalDate) -> Unit = { date ->
            val between = start != null && end != null && start != end && date in start..end
            Day(
                number = date.day,
                description = strings.longDate(strings.months[date.month.ordinal], date.day, date.year),
                label = dayLabel?.invoke(date),
                size = size,
                tall = dayLabel != null,
                picked = date == start || date == end,
                rangeBefore = between && date != start,
                rangeAfter = between && date != end,
                enabled = (minDate == null || date >= minDate) && (maxDate == null || date <= maxDate) && isEnabled(date),
                modifier = Modifier.weight(1f),
            ) { onSelect(date) }
        }
        when (view) {
            CalendarView.Month -> Month(first, minDate, maxDate, firstDayOfWeek, strings, size, selector, openMenu, day) { edge ->
                // A period that goes on in the month before or after also fills the empty places there.
                val goesOn = start != null && end != null && start < edge && end >= edge
                Spacer(Modifier.weight(1f).rangeBand(c.backgroundTertiary, size, dayLabel != null, goesOn, goesOn))
            }
            CalendarView.Week -> Weeks(first, minDate, maxDate, firstDayOfWeek, strings, size, day)
        }
    }
}

/** @param empty a place without a day. `edge` is the first day of this month for places before it, and of the next month for places after it. */
@Composable
private fun Month(
    month: LocalDate,
    minDate: LocalDate?,
    maxDate: LocalDate?,
    firstDayOfWeek: DayOfWeek,
    strings: DateTimeStrings,
    size: CalendarSize,
    selector: Boolean,
    openMenu: CalendarMenu?,
    day: @Composable RowScope.(LocalDate) -> Unit,
    empty: @Composable RowScope.(edge: LocalDate) -> Unit,
) {
    var shown by remember(month.year, month.month) { mutableStateOf(LocalDate(month.year, month.month, 1)) }
    val next = shown.plus(1, DateTimeUnit.MONTH)
    val lead = shown.startOfWeek(firstDayOfWeek).daysUntil(shown)
    val dayCount = shown.daysUntil(next)
    val title = strings.monthTitle(strings.months[shown.month.ordinal], shown.year)
    val canGoBack = minDate == null || shown > minDate
    val canGoOn = maxDate == null || next <= maxDate
    val days = @Composable {
        Weekdays(firstDayOfWeek, strings, size)
        for (week in 0 until (lead + dayCount + 6) / 7) {
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { column ->
                    val number = week * 7 + column - lead + 1
                    if (number in 1..dayCount) day(LocalDate(shown.year, shown.month, number)) else empty(if (number < 1) shown else next)
                }
            }
        }
    }
    if (selector) {
        MonthYearSelector(shown, { shown = it }, minDate, maxDate, strings, size, openMenu, title, canGoBack, canGoOn) { modifier ->
            Column(modifier) { days() }
        }
    } else {
        CalendarHeader(title, title, strings.previousMonth, strings.nextMonth, canGoBack, canGoOn, size) {
            shown = shown.plus(it, DateTimeUnit.MONTH)
        }
        days()
    }
}

/**
 * The title of a month as two buttons, the month and the year, between the arrows: the "Month Year selector" of the Figma
 * file. Each button opens its menu over the days, directly below the buttons and as wide as both. A tap on an option, on
 * the calendar outside the menu or on back closes it.
 *
 * @param days the weekdays and the days, below the title.
 */
@Composable
private fun MonthYearSelector(
    shown: LocalDate,
    onShow: (LocalDate) -> Unit,
    minDate: LocalDate?,
    maxDate: LocalDate?,
    strings: DateTimeStrings,
    size: CalendarSize,
    openMenu: CalendarMenu?,
    title: String,
    canGoBack: Boolean,
    canGoOn: Boolean,
    days: @Composable (Modifier) -> Unit,
) {
    var menu by remember { mutableStateOf(openMenu) }
    val close: () -> Unit = remember { { menu = null } }
    fun toggle(which: CalendarMenu) {
        menu = if (menu == which) null else which
    }
    // Months that hold a day between minDate and maxDate, by their first day.
    val firstMonth = minDate?.let { LocalDate(it.year, it.month, 1) }
    val lastMonth = maxDate?.let { LocalDate(it.year, it.month, 1) }
    fun allowed(target: LocalDate) = (firstMonth == null || target >= firstMonth) && (lastMonth == null || target <= lastMonth)
    // Base Web's years: from the year of minDate to that of maxDate, or else from 2000 to 2030. The shown year is always in.
    val years = (minOf(minDate?.year ?: FirstYear, shown.year)..maxOf(maxDate?.year ?: LastYear, shown.year)).toList()
    // The title is no heading here: the buttons say the month and the year, and a new month is announced.
    Announcement(title, atOnce = false)
    CloseOnBack(menu != null, close)
    // Placed in the order of the keyboard, from the buttons into their menu, then the next arrow. The menu lies on top.
    Layout(
        modifier = Modifier.onKeyEvent {
            // Escape closes an open menu, as it closes a Select's, wherever the focus is in the calendar.
            val escape = menu != null && it.type == KeyEventType.KeyDown && it.key == Key.Escape
            if (escape) close()
            escape
        },
        content = {
            Box(Modifier.layoutId(SelectorPart.Back)) {
                CalendarArrow(MaterialSymbols.Rounded.Chevron_left, strings.previousMonth, canGoBack, size) {
                    close()
                    onShow(shown.plus(-1, DateTimeUnit.MONTH))
                }
            }
            Row(Modifier.layoutId(SelectorPart.Buttons)) {
                SelectorButton(strings.months[shown.month.ordinal], menu == CalendarMenu.Month, size, Modifier.weight(1f, fill = false)) {
                    toggle(CalendarMenu.Month)
                }
                SelectorButton("${shown.year}", menu == CalendarMenu.Year, size) { toggle(CalendarMenu.Year) }
            }
            when (menu) {
                CalendarMenu.Month -> SelectorMenu(
                    strings.months, shown.month.ordinal, size, close, { allowed(LocalDate(shown.year, it + 1, 1)) },
                ) { onShow(LocalDate(shown.year, it + 1, 1)) }
                // A year where the shown month is out of reach is off, as in Base Web.
                CalendarMenu.Year -> SelectorMenu(
                    years.map { "$it" }, years.indexOf(shown.year), size, close, { allowed(LocalDate(years[it], shown.month, 1)) },
                ) { onShow(LocalDate(years[it], shown.month, 1)) }
                null -> {}
            }
            Box(Modifier.layoutId(SelectorPart.Next)) {
                CalendarArrow(MaterialSymbols.Rounded.Chevron_right, strings.nextMonth, canGoOn, size) {
                    close()
                    onShow(shown.plus(1, DateTimeUnit.MONTH))
                }
            }
            // While a menu is open, the days are out of reach of screen readers and the keyboard, and a tap on them closes it.
            days(
                Modifier.layoutId(SelectorPart.Days).then(
                    if (menu != null) {
                        Modifier.clearAndSetSemantics {}.focusProperties { onEnter = { cancelFocusChange() } }.focusGroup()
                    } else {
                        Modifier
                    },
                ),
            )
            if (menu != null) Box(Modifier.layoutId(SelectorPart.Catcher).pointerInput(Unit) { detectTapGestures { close() } })
        },
    ) { measurables, constraints ->
        fun part(id: SelectorPart) = measurables.firstOrNull { it.layoutId == id }
        val body = part(SelectorPart.Days)!!.measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
        val width = body.width
        val back = part(SelectorPart.Back)!!.measure(Constraints(maxWidth = width))
        val on = part(SelectorPart.Next)!!.measure(Constraints(maxWidth = width))
        // Small arrows have 6 of empty space around them, which the buttons may use: "September" then fits at 320.
        val spare = (48.dp - size.arrow.height).coerceAtLeast(0.dp).roundToPx()
        val buttons = part(SelectorPart.Buttons)!!.measure(Constraints(maxWidth = (width - back.width - on.width + spare).coerceAtLeast(0)))
        val header = maxOf(back.height, buttons.height, on.height)
        val catcher = part(SelectorPart.Catcher)?.measure(Constraints.fixed(width, body.height))
        // The menu is as wide as the two buttons, as in the Figma file.
        val menuWidth = minOf(buttons.width, width)
        val list = part(SelectorPart.Menu)?.measure(Constraints(menuWidth, menuWidth, 0, body.height))
        // The buttons sit in the middle between the arrows, the menu under them.
        val x = back.width + (width - back.width - on.width - buttons.width) / 2
        layout(width, header + body.height) {
            back.placeRelative(0, (header - back.height) / 2)
            buttons.placeRelative(x, (header - buttons.height) / 2)
            list?.placeRelative(x.coerceAtMost(width - list.width).coerceAtLeast(0), header, zIndex = 2f)
            on.placeRelative(width - on.width, (header - on.height) / 2)
            body.placeRelative(0, header)
            catcher?.placeRelative(0, header, zIndex = 1f)
        }
    }
}

private enum class SelectorPart { Back, Buttons, Menu, Next, Days, Catcher }

/** Base Web's first and last year in the menu of years, without `minDate` and `maxDate`. */
private const val FirstYear = 2000
private const val LastYear = 2030

/** A tertiary button with a chevron that opens a menu of the selector. Screen readers hear whether it is open. */
@Composable
private fun SelectorButton(text: String, open: Boolean, size: CalendarSize, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val strings = BaseTheme.strings
    Button(
        text = text,
        onClick = onClick,
        modifier = modifier
            .spokenState { if (open) strings.expanded else strings.collapsed }
            .semantics {
                // Read again when an arrow or a menu changes it.
                liveRegion = LiveRegionMode.Polite
                if (open) {
                    collapse {
                        onClick()
                        true
                    }
                } else {
                    expand {
                        onClick()
                        true
                    }
                }
            },
        kind = ButtonKind.Tertiary,
        size = size.selector,
        trailing = { Icon(MaterialSymbols.Rounded.Keyboard_arrow_down, contentDescription = null) },
        maxLines = 1,
    )
}

/**
 * The options of a menu of the selector, four rows high, that scroll. The shown month or year is filled gray, as in the
 * list of a [Select], and starts in sight.
 */
@Composable
private fun SelectorMenu(
    options: List<String>,
    picked: Int,
    size: CalendarSize,
    onDismiss: () -> Unit,
    enabled: (Int) -> Boolean,
    onPick: (Int) -> Unit,
) {
    val shape = BaseRadius.large
    val row = maxOf(size.menu.height, 48.dp)
    val start = with(LocalDensity.current) { (picked - 1).coerceAtLeast(0) * row.roundToPx() }
    val scroll = rememberScrollState(start)
    val scope = remember(size, onDismiss) { MenuScope(size.menu, fillPicked = true, dismiss = onDismiss) }
    BaseElevatedTheme {
        Column(
            Modifier
                .layoutId(SelectorPart.Menu)
                .baseShadow(BaseElevation.ShallowBelow, shape)
                .clip(shape)
                .background(BaseTheme.colors.backgroundPrimary)
                .heightIn(max = row * 4)
                .scrollBar(scroll)
                .verticalScroll(scroll),
        ) {
            options.forEachIndexed { index, option ->
                scope.Item(option, { onPick(index) }, enabled = enabled(index), selected = index == picked)
            }
        }
    }
}

/** A bar of 4 at the end that shows where the options are, as in a [Menu]. */
@Composable
private fun Modifier.scrollBar(state: ScrollState): Modifier {
    val color = BaseTheme.colors.contentStateDisabled
    return drawWithContent {
        drawContent()
        if (state.maxValue == 0 || state.maxValue == Int.MAX_VALUE) return@drawWithContent
        val width = 4.dp.toPx()
        val track = size.height - 4 * width
        val bar = (track * size.height / (size.height + state.maxValue)).coerceAtLeast(6 * width)
        val top = 2 * width + (track - bar) * state.value / state.maxValue
        val left = if (layoutDirection == LayoutDirection.Ltr) size.width - 2 * width else width
        drawRoundRect(color, Offset(left, top), Size(width, bar), CornerRadius(width / 2))
    }
}

/** Back closes an open menu before it leaves the page. */
@Composable
private fun CloseOnBack(enabled: Boolean, onBack: () -> Unit) {
    // Hosts without a dispatcher, such as some previews, keep the back handling of the window.
    if (LocalNavigationEventDispatcherOwner.current == null) return
    NavigationBackHandler(rememberNavigationEventState(SelectorBackInfo), isBackEnabled = enabled, onBackCompleted = onBack)
}

private object SelectorBackInfo : NavigationEventInfo()

/** Weeks next to each other that follow the finger, together with the names of the days. */
@Composable
private fun Weeks(
    week: LocalDate,
    minDate: LocalDate?,
    maxDate: LocalDate?,
    firstDayOfWeek: DayOfWeek,
    strings: DateTimeStrings,
    size: CalendarSize,
    day: @Composable RowScope.(LocalDate) -> Unit,
) {
    val opened = week.startOfWeek(firstDayOfWeek)
    val first = minDate?.startOfWeek(firstDayOfWeek) ?: opened.plus(-ManyWeeks, DateTimeUnit.WEEK)
    val last = maxDate ?: maxOf(opened, first).plus(ManyWeeks, DateTimeUnit.WEEK)
    val count = maxOf(first.daysUntil(last) / 7 + 1, 1)
    val pager = key(opened, first) { rememberPagerState((first.daysUntil(opened) / 7).coerceIn(0, count - 1)) { count } }
    val scope = rememberCoroutineScope()
    val still = BaseTheme.reducedMotion

    val from = first.plus(pager.currentPage, DateTimeUnit.WEEK)
    val to = from.plus(6, DateTimeUnit.DAY)
    // A long title breaks between the months and not inside them.
    fun month(date: LocalDate) = strings.monthTitle(strings.months[date.month.ordinal], date.year).replace(' ', NoBreak)
    fun spoken(date: LocalDate) = strings.longDate(strings.months[date.month.ordinal], date.day, date.year)
    // Base's Dates page: when both ends are in the same year, the year comes once, at the end.
    val sameYear = from.year == to.year
    val firstMonth = if (sameYear) strings.months[from.month.ordinal].replace(' ', NoBreak) else month(from)
    val firstDay = if (sameYear) strings.monthDay(strings.months[from.month.ordinal], from.day) else spoken(from)
    CalendarHeader(
        title = if (from.month == to.month) month(from) else "$firstMonth$NoBreak– ${month(to)}",
        // Most weeks have the same title as the one before, so a screen reader says the days.
        spoken = "$firstDay – ${spoken(to)}",
        previous = strings.previousWeek,
        next = strings.nextWeek,
        canGoBack = pager.currentPage > 0,
        canGoOn = pager.currentPage < count - 1,
        size = size,
    ) { step ->
        val target = (pager.targetPage + step).coerceIn(0, count - 1)
        scope.launch {
            if (still) {
                pager.scrollToPage(target)
            } else {
                pager.animateScrollToPage(target, animationSpec = BaseMotionSpecs.pageSlide())
            }
        }
    }
    HorizontalPager(
        state = pager,
        flingBehavior = PagerDefaults.flingBehavior(pager, snapAnimationSpec = BaseTheme.transitions.dragRelease),
    ) { page ->
        Column {
            Weekdays(firstDayOfWeek, strings, size)
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { day(first.plus(page * 7 + it, DateTimeUnit.DAY)) }
            }
        }
    }
}

/** A hundred years: as good as no end. */
private const val ManyWeeks = 5200

private const val NoBreak = '\u00A0'

private fun LocalDate.startOfWeek(firstDay: DayOfWeek): LocalDate =
    plus(-((dayOfWeek.isoDayNumber - firstDay.isoDayNumber + 7) % 7), DateTimeUnit.DAY)

/** @param onMove gets -1 or 1. */
@Composable
private fun CalendarHeader(
    title: String,
    spoken: String,
    previous: String,
    next: String,
    canGoBack: Boolean,
    canGoOn: Boolean,
    size: CalendarSize,
    onMove: (Int) -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        CalendarArrow(MaterialSymbols.Rounded.Chevron_left, previous, canGoBack, size) { onMove(-1) }
        Announcement(spoken, atOnce = false)
        Heading(
            text = title,
            modifier = Modifier.weight(1f).semantics {
                liveRegion = LiveRegionMode.Polite
                if (spoken != title) contentDescription = spoken
            },
            color = BaseTheme.colors.contentPrimary,
            style = size.title,
            textAlign = TextAlign.Center,
        )
        CalendarArrow(MaterialSymbols.Rounded.Chevron_right, next, canGoOn, size) { onMove(1) }
    }
}

@Composable
private fun Weekdays(firstDayOfWeek: DayOfWeek, strings: DateTimeStrings, size: CalendarSize) {
    Row(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
        repeat(7) { column ->
            val name = strings.shortWeekdays[(firstDayOfWeek.ordinal + column) % 7]
            Box(Modifier.weight(1f).height(size.row), Alignment.Center) {
                Text(name.take(2), color = BaseTheme.colors.contentTertiary, style = size.weekday)
            }
        }
    }
}

/** A tertiary icon button that stays without a fill while it is disabled. A small one keeps the 48 around it. */
@Composable
private fun CalendarArrow(icon: ImageVector, label: String, enabled: Boolean, size: CalendarSize, onClick: () -> Unit) {
    val ink = if (enabled) BaseTheme.colors.contentPrimary else BaseTheme.colors.contentStateDisabled
    val button = size.arrow
    ButtonSurface(
        onClick = onClick,
        modifier = Modifier.padding((48.dp - button.height).coerceAtLeast(0.dp) / 2).semantics { contentDescription = label },
        kind = ButtonKind.Tertiary,
        size = button,
        shape = CircleShape,
        enabled = enabled,
        loading = false,
        selected = false,
        backgroundSafe = false,
        interactionSource = remember { MutableInteractionSource() },
        iconOnly = true,
        colors = ButtonColors(Color.Transparent, ink, ink, ink),
    ) { Icon(icon, contentDescription = null, size = button.artwork * iconScale(LocalDensity.current.fontScale)) }
}

/** The height of a row of days, and the band that connects the days of a period, 4 lower than their circles. */
private fun Modifier.rangeBand(color: Color, calendar: CalendarSize, tall: Boolean, before: Boolean, after: Boolean): Modifier =
    height(if (tall) calendar.tallRow else calendar.row).drawBehind {
        val circle = if (tall) calendar.tallDay.toPx() else minOf(size.width, calendar.day.toPx())
        val inset = (size.height - circle) / 2 + 2.dp.toPx()
        val left = if (layoutDirection == LayoutDirection.Ltr) before else after
        val right = if (layoutDirection == LayoutDirection.Ltr) after else before
        // One piece per day: two halves would leave a faint line where they meet.
        val start = if (left) 0f else size.width / 2
        val end = if (right) size.width else size.width / 2
        if (end > start) drawRect(color, Offset(start, inset), Size(end - start, size.height - 2 * inset))
    }

@Composable
private fun Day(
    number: Int,
    description: String,
    label: String?,
    size: CalendarSize,
    tall: Boolean,
    picked: Boolean,
    rangeBefore: Boolean,
    rangeAfter: Boolean,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val c = BaseTheme.colors
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsShownPressedAsState()
    val hovered by source.collectIsHoveredAsState()
    Box(modifier.rangeBand(c.backgroundTertiary, size, tall, rangeBefore, rangeAfter), Alignment.Center) {
        val ink = if (picked) c.contentInversePrimary else if (enabled) c.contentPrimary else c.contentStateDisabled
        Column(
            modifier = Modifier
                .widthIn(max = size.day)
                .fillMaxWidth()
                // In a narrow calendar the circle gets smaller, not oval.
                .then(if (tall) Modifier.height(size.tallDay) else Modifier.aspectRatio(1f))
                .focusRing(source, CircleShape)
                .clip(CircleShape)
                .background(if (picked) c.backgroundInversePrimary else if (pressed) c.backgroundTertiary else Color.Transparent)
                .then(if (!picked && (pressed || hovered)) Modifier.border(2.dp, c.borderSelected, CircleShape) else Modifier)
                // Days show a touch with a line around them, and only a picked one with the overlay of other controls.
                .singleTouch().clickable(source, if (picked) baseIndication(inverse = true) else null, enabled, role = Role.Button, onClick = withClickSound(onClick))
                .semantics {
                    contentDescription = description
                    // Only the picked days say so. "Not selected" before every other day would take forever.
                    if (picked) this.selected = true
                },
            verticalArrangement = Arrangement.spacedBy(size.numberGap, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("$number", Modifier.wrapContentHeight(unbounded = true).clearAndSetSemantics {}, ink, size.number)
            if (label != null) {
                Text(
                    text = label,
                    color = if (picked) c.contentInverseTertiary else if (enabled) c.contentTertiary else c.contentStateDisabled,
                    style = BaseTheme.typography.paragraphXSmall,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * A field that opens a [Calendar] to pick a date.
 *
 * @param today opens the calendar on this month while nothing is picked.
 * @param format turns the date into text. Medium US format by default: "Dec 11, 2026".
 * @param calendarSize the size of the calendar that opens. The field has its own [size].
 */
@Composable
public fun DatePicker(
    selected: LocalDate?,
    onSelect: (LocalDate) -> Unit,
    today: LocalDate,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = BaseTheme.strings.selectDate,
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    size: FieldSize = FieldSize.Medium,
    enabled: Boolean = true,
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
    isEnabled: (LocalDate) -> Boolean = { true },
    firstDayOfWeek: DayOfWeek = DayOfWeek.SUNDAY,
    strings: DateTimeStrings = BaseTheme.strings.dateTime,
    format: (LocalDate) -> String = { strings.longDate(strings.shortMonths[it.month.ordinal], it.day, it.year) },
    calendarSize: CalendarSize = CalendarSize.Medium,
) {
    val c = BaseTheme.colors
    var open by remember { mutableStateOf(false) }
    val text = selected?.let(format) ?: placeholder
    PickerField(
        label = label,
        modifier = modifier,
        hint = hint,
        status = status,
        size = size,
        enabled = enabled,
        open = open,
        onClick = { open = true },
        valueText = text,
        trailing = { Icon(MaterialSymbols.Rounded.Calendar_today, contentDescription = null) },
        popup = {
            AnchoredPopup(
                visible = open,
                onDismissRequest = { open = false },
                side = PopupSide.Bottom,
                gap = 8.dp,
                shape = BaseRadius.large,
                elevation = BaseElevation.ShallowBelow,
                alignStart = true,
            ) {
                Calendar(
                    selected = selected,
                    onSelect = {
                        onSelect(it)
                        open = false
                    },
                    month = selected ?: today,
                    modifier = Modifier.widthIn(max = 344.dp),
                    minDate = minDate,
                    maxDate = maxDate,
                    isEnabled = isEnabled,
                    firstDayOfWeek = firstDayOfWeek,
                    strings = strings,
                    size = calendarSize,
                )
            }
        },
    ) {
        val ink = if (!enabled) c.contentStateDisabled else if (selected == null) c.contentTertiary else c.contentPrimary
        Text(text, color = ink, style = size.text, maxLines = roomyLines(), overflow = TextOverflow.Ellipsis)
    }
}
