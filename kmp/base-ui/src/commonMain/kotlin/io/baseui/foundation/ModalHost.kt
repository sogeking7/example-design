package io.baseui.foundation

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.input.pointer.pointerInput
import io.baseui.theme.BaseElevatedTheme
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseTheme

/** Whether the app runs on iOS, where titles are centered and navigation bars are 44 high. */
internal expect val isApplePlatform: Boolean

/** Whether VoiceOver or TalkBack reads the screen right now. */
@Composable
internal expect fun screenReaderRuns(): Boolean

/** A transparent window over the whole screen, system bars included. */
@Composable
internal expect fun FullScreenWindow(onDismissRequest: () -> Unit, content: @Composable () -> Unit)

/**
 * Shows [content] above everything else, over a scrim, and keeps it until its exit animation is done.
 *
 * @param modal false draws it in place, inside the layout around, and keeps the screen behind usable. Then there is no scrim.
 * @param scrim dims the screen behind and closes on tap, when [dismissOnClickOutside] allows it.
 * @param elevated whether the surface floats over the content, see [BaseElevatedTheme].
 * @param dialogDim the darker dim of a dialog, with its own timing, in place of the lighter one of a sheet.
 * @param scrimPresence how much of the scrim shows on top of its fade, from 1 down to 0, read while it draws: a surface that
 *   a finger moves toward its edge lightens the scrim with it, as Telegram's screens do.
 * @param fastExit read as the surface starts to close: true fades the scrim in Telegram's 180 of a sheet closed by a
 *   tap on one of its items, in place of 250.
 * @param dismissOnDown closes when a finger touches down outside, as Telegram's sheets do, not when it lifts.
 */
@Composable
internal fun ModalHost(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    scrim: Boolean = true,
    elevated: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    dismissOnBack: Boolean = true,
    dialogDim: Boolean = false,
    modal: Boolean = true,
    scrimPresence: () -> Float = FullPresence,
    dismissOnDown: Boolean = false,
    fastExit: () -> Boolean = NoFastExit,
    content: @Composable BoxScope.(Transition<Boolean>) -> Unit,
) {
    // The window and the scrim's pointer coroutine outlive a recomposition: they must call the request of the latest one,
    // not the one they captured when they started. See docs/foundations/motion.md, "Callbacks of long-lived handlers".
    val currentDismiss by rememberUpdatedState(onDismissRequest)
    val currentOutside by rememberUpdatedState(dismissOnClickOutside)
    val currentBack by rememberUpdatedState(dismissOnBack)
    val state = remember { MutableTransitionState(false) }
    state.targetState = visible
    if (!state.currentState && !state.targetState && state.isIdle) return
    val surface = @Composable {
        val transition = rememberTransition(state, label = "modal")
        Box(Modifier.fillMaxSize()) {
            if (scrim && modal) {
                // Telegram's dims: black of 0.5 behind a dialog, in and out over 220; black of 51 in 255 behind a sheet or
                // drawer, which comes with the sheet in 400 and goes with it in 250.
                val alpha by transition.animateFloat({
                    when {
                        dialogDim -> BaseMotionSpecs.dialogDim()
                        targetState -> BaseMotionSpecs.scrimIn()
                        fastExit() -> BaseMotionSpecs.sheetTapExit()
                        else -> BaseMotionSpecs.scrimOut()
                    }
                }) { if (it) 1f else 0f }
                val color = Color.Black.copy(alpha = if (dialogDim) BaseMotionSpecs.DialogDimAlpha else BaseMotionSpecs.SheetDimAlpha)
                Spacer(
                    Modifier
                        .fillMaxSize()
                        .drawBehind { drawRect(color, alpha = alpha * scrimPresence().coerceIn(0f, 1f)) }
                        .pointerInput(dismissOnDown) {
                            if (dismissOnDown) {
                                awaitEachGesture {
                                    awaitFirstDown()
                                    if (currentOutside) currentDismiss()
                                }
                            } else {
                                detectTapGestures { if (currentOutside) currentDismiss() }
                            }
                        },
                )
            }
            if (elevated) BaseElevatedTheme { content(transition) } else content(transition)
        }
    }
    if (modal) {
        FullScreenWindow(onDismissRequest = { if (currentBack) currentDismiss() }, surface)
    } else {
        BoxWithConstraints {
            check(constraints.hasBoundedWidth && constraints.hasBoundedHeight) {
                "A surface with modal = false fills the layout around it. Place it last in a Box that fills the screen, not in a scrolling column."
            }
            surface()
        }
    }
}

private val FullPresence: () -> Float = { 1f }

private val NoFastExit: () -> Boolean = { false }
