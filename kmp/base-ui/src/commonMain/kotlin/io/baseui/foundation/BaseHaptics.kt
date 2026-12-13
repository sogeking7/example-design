package io.baseui.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * What a vibration means, in the words of the library rather than the constants of a phone. Compose plays each one with
 * the phone's own pattern: `HapticFeedbackConstants` on Android, the feedback generators of UIKit on iOS.
 */
public enum class BaseHaptic {
    /** A finger touches a control that then follows it, such as the handle of a sliding button. */
    Touch,

    /** A value steps to the next one under the finger, such as a segment or a tick of a picker. */
    Selection,

    /** A request went through: a payment, a confirmed pickup. */
    Confirm,

    /** A request failed, once the control can be used again. */
    Reject,

    /** A drag passed the point where letting go acts, such as closing a surface. */
    Threshold,
}

/**
 * Plays a [BaseHaptic]. Keep vibrations for a few moments of high value, and never one per frame of an animation: see
 * docs/foundations/haptics.md.
 */
@Stable
public class BaseHaptics internal constructor(private val feedback: HapticFeedback) {
    public fun perform(haptic: BaseHaptic) {
        feedback.performHapticFeedback(
            when (haptic) {
                BaseHaptic.Touch -> HapticFeedbackType.VirtualKey
                BaseHaptic.Selection -> HapticFeedbackType.SegmentTick
                BaseHaptic.Confirm -> HapticFeedbackType.Confirm
                BaseHaptic.Reject -> HapticFeedbackType.Reject
                BaseHaptic.Threshold -> HapticFeedbackType.GestureThresholdActivate
            },
        )
    }
}

/** The [BaseHaptics] of the phone, from Compose's [LocalHapticFeedback]. */
@Composable
public fun rememberBaseHaptics(): BaseHaptics {
    val feedback = LocalHapticFeedback.current
    return remember(feedback) { BaseHaptics(feedback) }
}
