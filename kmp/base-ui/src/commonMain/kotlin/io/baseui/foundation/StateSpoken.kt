package io.baseui.foundation

import androidx.compose.runtime.compositionLocalOf

/**
 * The element around already says whether it is selected or checked.
 *
 * A [Radio][io.baseui.components.Radio], checkbox or switch that only shows this state stays silent then. TalkBack reads a
 * row with everything in it, so people would hear "Selected, selected".
 */
internal val LocalStateSpoken = compositionLocalOf { false }
