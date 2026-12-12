package io.baseui.foundation

import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString

/**
 * What screen readers say for a picture or mark that is not a control.
 *
 * VoiceOver drops all text of a row as soon as anything inside has a `contentDescription`. Words given as text are read
 * together with the rest, in order.
 */
internal fun SemanticsPropertyReceiver.says(words: String) {
    if (isApplePlatform) text = AnnotatedString(words) else contentDescription = words
}
