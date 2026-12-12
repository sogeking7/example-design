package io.baseui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus

/**
 * Words the date and time components use. Translate them by passing your own.
 *
 * @param months full names, January first.
 * @param shortMonths abbreviated names, January first.
 * @param shortWeekdays abbreviated names, Monday first.
 * @param monthTitle heading of a [Calendar]: "December 2026".
 * @param duration spoken form of a duration: "1 hour 30 minutes".
 * @param longDate order of the parts of a date: "December 11, 2026". The month is full or abbreviated.
 * @param monthDay a date without its year, at the start of a range whose end has the year: "December 11" in "December 11 –
 * December 17, 2026".
 */
@Immutable
public class DateTimeStrings(
    public val months: List<String> = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    ),
    public val shortMonths: List<String> = months.map { it.take(3) },
    public val shortWeekdays: List<String> = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
    public val hour: String = "Hour",
    public val minute: String = "Minute",
    public val period: String = "AM or PM",
    public val date: String = "Date",
    public val am: String = "AM",
    public val pm: String = "PM",
    public val previousMonth: String = "Previous month",
    public val nextMonth: String = "Next month",
    public val previousWeek: String = "Previous week",
    public val nextWeek: String = "Next week",
    public val hourUnit: String = "h",
    public val minuteUnit: String = "m",
    public val duration: (hours: Int, minutes: Int) -> String = { hours, minutes ->
        listOfNotNull(
            if (hours == 0) null else if (hours == 1) "1 hour" else "$hours hours",
            if (minutes == 0 && hours != 0) null else if (minutes == 1) "1 minute" else "$minutes minutes",
        ).joinToString(" ")
    },
    public val monthTitle: (month: String, year: Int) -> String = { month, year -> "$month $year" },
    public val longDate: (month: String, day: Int, year: Int) -> String = { month, day, year -> "$month $day, $year" },
    public val monthDay: (month: String, day: Int) -> String = { month, day -> "$month $day" },
)

/**
 * Pinwheel that picks a time of day.
 *
 * @param use24Hour hides the AM/PM wheel.
 * @param minuteStep distance between minutes. Must divide 60. Round [time] to it: the wheel shows the step before it.
 */
@Composable
public fun TimePicker(
    time: LocalTime,
    onTimeChange: (LocalTime) -> Unit,
    modifier: Modifier = Modifier,
    use24Hour: Boolean = false,
    minuteStep: Int = 5,
    size: PinwheelSize = PinwheelSize.Medium,
    enabled: Boolean = true,
    strings: DateTimeStrings = BaseTheme.strings.dateTime,
) {
    Pinwheel(timeColumns(time, onTimeChange, use24Hour, minuteStep, strings), modifier, size, enabled)
}

/**
 * Pinwheel that picks a day and time, e.g. to schedule something in the next weeks.
 *
 * @param firstDate first day on the wheel. [days] is how many follow.
 * @param format turns a day into text. "Fri, Dec 11" by default.
 */
@Composable
public fun DateTimePicker(
    value: LocalDateTime,
    onValueChange: (LocalDateTime) -> Unit,
    firstDate: LocalDate,
    modifier: Modifier = Modifier,
    days: Int = 30,
    use24Hour: Boolean = false,
    minuteStep: Int = 5,
    size: PinwheelSize = PinwheelSize.Medium,
    enabled: Boolean = true,
    strings: DateTimeStrings = BaseTheme.strings.dateTime,
    format: (LocalDate) -> String = {
        "${strings.shortWeekdays[it.dayOfWeek.ordinal]}, ${strings.shortMonths[it.month.ordinal]} ${it.day}"
    },
) {
    val dates = remember(firstDate, days) { List(days) { firstDate.plus(it, DateTimeUnit.DAY) } }
    val labels = dates.map(format)
    val dateColumn = PinwheelColumn(strings.date, labels, dates.indexOf(value.date).coerceAtLeast(0)) {
        onValueChange(LocalDateTime(dates[it], value.time))
    }
    val time = timeColumns(value.time, { onValueChange(LocalDateTime(value.date, it)) }, use24Hour, minuteStep, strings)
    Pinwheel(listOf(dateColumn) + time, modifier, size, enabled)
}

private fun timeColumns(
    time: LocalTime,
    onTimeChange: (LocalTime) -> Unit,
    use24Hour: Boolean,
    minuteStep: Int,
    strings: DateTimeStrings,
): List<PinwheelColumn> {
    require(minuteStep in 1..60 && 60 % minuteStep == 0) { "minuteStep must divide 60" }
    val minutes = (0 until 60 step minuteStep).toList()
    val minute = PinwheelColumn(strings.minute, minutes.map { it.twoDigits() }, time.minute / minuteStep, {
        onTimeChange(LocalTime(time.hour, minutes[it]))
    }, clock = true)
    if (use24Hour) {
        return listOf(
            PinwheelColumn(strings.hour, List(24) { it.twoDigits() }, time.hour, { onTimeChange(LocalTime(it, time.minute)) }, clock = true),
            minute,
        )
    }
    val afternoon = time.hour >= 12
    return listOf(
        PinwheelColumn(strings.hour, List(12) { "${it + 1}" }, (time.hour + 11) % 12, {
            onTimeChange(LocalTime((it + 1) % 12 + if (afternoon) 12 else 0, time.minute))
        }, clock = true),
        minute,
        PinwheelColumn(strings.period, listOf(strings.am, strings.pm), if (afternoon) 1 else 0) {
            onTimeChange(LocalTime(time.hour % 12 + 12 * it, time.minute))
        },
    )
}

private fun Int.twoDigits() = toString().padStart(2, '0')

/**
 * Picks a duration with a minus and plus button: "1 h 30 m".
 *
 * @param label what the duration is for, for screen readers.
 * @param stepMinutes minutes added or removed with each tap.
 */
@Composable
public fun DurationPicker(
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    range: IntRange = 0..24 * 60,
    stepMinutes: Int = 15,
    enabled: Boolean = true,
    size: PinwheelSize = PinwheelSize.Medium,
    hourUnit: String = BaseTheme.strings.dateTime.hourUnit,
    minuteUnit: String = BaseTheme.strings.dateTime.minuteUnit,
    decreaseLabel: String = BaseTheme.strings.decrease,
    increaseLabel: String = BaseTheme.strings.increase,
    strings: DateTimeStrings = BaseTheme.strings.dateTime,
) {
    val large = size == PinwheelSize.Medium
    val type = BaseTheme.typography
    val number = if (large) type.displayMedium else type.displaySmall
    val unit = if (large) type.displaySmall else type.displayXSmall
    // 8 above, a row of 48 for the buttons, 8 below; the digits take the whole height. The row grows with the font size people
    // set, and the whole stepper with the lines of the value.
    val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    StepperRow(
        value = minutes,
        onValueChange = onMinutesChange,
        label = label,
        range = range,
        step = stepMinutes,
        enabled = enabled,
        decreaseLabel = decreaseLabel,
        increaseLabel = increaseLabel,
        valueText = { strings.duration(it / 60, it % 60) },
        modifier = modifier.fillMaxWidth().heightIn(min = 48.dp * scale + 16.dp),
        buttonSize = if (large) ButtonSize.Medium else ButtonSize.Small,
        alignment = Alignment.CenterHorizontally,
        // Square corners around the whole stepper, as in Base's picture of a focused one.
        focusShape = BaseRadius.none,
    ) {
        val text = buildAnnotatedString {
            append("${minutes / 60}")
            withStyle(SpanStyle(fontSize = unit.fontSize)) { append(" $hourUnit ") }
            append((minutes % 60).twoDigits())
            withStyle(SpanStyle(fontSize = unit.fontSize)) { append(" $minuteUnit") }
        }
        val ink = if (enabled) BaseTheme.colors.contentPrimary else BaseTheme.colors.contentStateDisabled
        // The text keeps the size people set and wraps when the width is not enough: Base asks to wrap text, not to cut or
        // shrink it.
        Text(text, color = ink, style = number, textAlign = TextAlign.Center)
    }
}
