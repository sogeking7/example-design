package io.baseui.foundation

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.autofill.ContentType

/**
 * Tells the keyboard of iOS what a field is for, so that it can suggest a code from a message or a saved card.
 *
 * Android reads this from the semantics of the field, which iOS ignores.
 */
internal expect fun KeyboardOptions.autofill(type: ContentType?): KeyboardOptions

/** Keeps the digits of any script, as 0 to 9. */
internal fun String.digits(): String = mapNotNull { it.digitToIntOrNull() }.joinToString("")
