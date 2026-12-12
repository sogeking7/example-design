package io.baseui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import io.baseui.components.DateTimeStrings

/**
 * The words that components show or say on their own. English by default.
 *
 * Translate them once and pass them to [BaseTheme]:
 *
 * ```
 * BaseTheme(strings = BaseStrings(close = stringResource(Res.string.close), /* … */)) { App() }
 * ```
 *
 * Most of them are only heard, not seen: screen readers say them for buttons without text and for states. Components
 * that take a label of their own, such as `closeLabel`, use the word from here unless you pass another one.
 *
 * No Base page gives these, so their English words are the library's own: [error], [hasError], [showPassword],
 * [hidePassword], [select], [noResults], [rated], [cancelUpload], [starsOf], [sortedAscending] and [sortedDescending].
 *
 * @param on state of a switch that is on. Only iOS needs [on], [off], [checked], [unchecked] and [mixed]; Android
 *   translates them by itself.
 * @param mixed state of a checkbox whose children are only partly checked.
 * @param filledOut state of a field with everything in it. [notFilledOut] is its opposite and [valid] goes with a success.
 * @param slotOf where the next character of a [io.baseui.components.PinCode] goes. [characters] replaces a hidden code.
 * @param itemOf position in a [io.baseui.components.Pinwheel] or [io.baseui.components.PageControl].
 * @param remove names the button that removes an item, such as a file.
 * @param delete the action that removes a tag. Screen readers say the text of the tag, then "Double-tap to delete".
 * @param cancel names the X that closes a full-screen modal.
 * @param reorder names the handle that moves an item of a list.
 * @param reorderHint tells VoiceOver users how to use that handle. [reorderAction] is what TalkBack adds to
 *   "Double-tap and hold to". Both are the words of Base's Draggable list page.
 * @param uploadFailed default message of a failed upload.
 * @param rating names a star rating that people can change.
 * @param secondsLeft what is left of the time of a button that acts by itself. [accept] is what TalkBack adds to
 *   "Double-tap to" for that button, as on Base's Timed button page.
 */
@Immutable
public class BaseStrings(
    public val close: String = "Close",
    public val dismiss: String = "Dismiss",
    public val cancel: String = "Cancel",
    public val clear: String = "Clear text",
    public val loading: String = "Loading",
    public val error: String = "Check this field",
    public val on: String = "On",
    public val off: String = "Off",
    public val checked: String = "Checked",
    public val unchecked: String = "Unchecked",
    public val mixed: String = "Mixed",
    public val expanded: String = "Expanded",
    public val collapsed: String = "Collapsed",
    public val filledOut: String = "Filled out",
    public val notFilledOut: String = "Not filled out",
    public val valid: String = "Meets requirements",
    public val hasError: (message: String) -> String = { "Has error: $it" },
    public val readOnly: String = "Editing disabled",
    public val pinCode: String = "PIN code",
    public val slotOf: (number: Int, count: Int) -> String = { number, count -> "Slot $number of $count" },
    public val characters: (count: Int) -> String = { if (it == 1) "1 character" else "$it characters" },
    public val itemOf: (number: Int, count: Int) -> String = { number, count -> "$number of $count" },
    public val increase: String = "Increase",
    public val decrease: String = "Decrease",
    public val search: String = "Search",
    public val select: String = "Select",
    public val selectDate: String = "Select a date",
    public val noResults: String = "No results",
    public val showPassword: String = "Show password",
    public val hidePassword: String = "Hide password",
    public val country: String = "Country",
    public val phoneNumber: String = "Phone number",
    public val upload: String = "Upload",
    public val capture: String = "Capture",
    public val uploadSuccessful: String = "Upload successful",
    public val uploadFailed: String = "Couldn't upload",
    public val retry: String = "Retry",
    public val cancelUpload: (file: String) -> String = { "Cancel the upload of $it" },
    public val expand: String = "Expand",
    public val collapse: String = "Collapse",
    public val sheetHeight: String = "Sheet height controller",
    public val minimized: String = "Minimized",
    public val halfScreen: String = "Half screen",
    public val fullScreen: String = "Full screen",
    public val percentComplete: (percent: Int) -> String = { "$it% complete" },
    public val moveUp: String = "Move up",
    public val moveDown: String = "Move down",
    public val remove: (item: String) -> String = { "Remove $it" },
    public val delete: String = "delete",
    public val reorder: (item: String) -> String = { "Reorder $it" },
    public val reorderHint: String = "Draggable, double-tap and hold, wait for the sound, then drag to re-arrange.",
    public val reorderAction: String = "drag and rearrange",
    public val rating: String = "Star rating",
    public val noRating: String = "No rating",
    public val stars: (count: Int) -> String = { if (it == 1) "1 star" else "$it stars" },
    public val starsOf: (count: Int, max: Int) -> String = { count, max -> "${if (count == 1) "1 star" else "$count stars"} of $max" },
    public val rated: (rating: String) -> String = { "Rated $it" },
    public val previousPage: String = "Previous page",
    public val nextPage: String = "Next page",
    public val previous: String = "Prev",
    public val next: String = "Next",
    public val ofPages: (count: Int) -> String = { "of $it" },
    public val pageControl: String = "Page",
    public val page: (number: Int) -> String = { "Page $it" },
    public val pageOf: (number: Int, count: Int) -> String = { number, count -> "Page $number of $count" },
    public val accept: String = "accept",
    public val secondsLeft: (Int) -> String = { if (it == 1) "1 second remaining" else "$it seconds remaining" },
    public val sortedAscending: String = "Sorted ascending",
    public val sortedDescending: String = "Sorted descending",
    public val stepDone: String = "Complete",
    public val stepCurrent: String = "Active",
    public val stepAhead: String = "Incomplete",
    public val stepOf: (number: Int, count: Int) -> String = { number, count -> "Step $number of $count" },
    public val dateTime: DateTimeStrings = DateTimeStrings(),
)

internal val LocalBaseStrings: ProvidableCompositionLocal<BaseStrings> = staticCompositionLocalOf { BaseStrings() }
