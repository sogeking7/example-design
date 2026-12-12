package io.baseui.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Lets VoiceOver say [words] after what it says right now.
 *
 * Does nothing on Android, where TalkBack announces live regions. Compose for iOS does not know them.
 */
internal expect fun announce(words: String)

/**
 * Announces [words] when they change, see [announce].
 *
 * @param atOnce also announces the words it starts with. Right for messages that pop up, wrong for a part of the screen.
 */
@Composable
internal fun Announcement(words: String?, atOnce: Boolean = true) {
    if (!isApplePlatform) return
    var last by remember { mutableStateOf(if (atOnce) null else words) }
    LaunchedEffect(words) {
        if (words != null && words != last) announce(words)
        last = words
    }
}
