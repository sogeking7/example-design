package io.baseui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import io.baseui.foundation.Announcement
import io.baseui.foundation.isApplePlatform
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseTheme
import io.baseui.theme.linear
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A button that presses itself when its countdown ends, for decisions with a default outcome.
 *
 * @param durationMillis length of the countdown. Changing it restarts the countdown.
 * @param onClick called once, on tap or when the time is up.
 * @param paused holds the countdown.
 * @param loading shows a spinner and holds the countdown, while the action runs.
 * @param interactionSource the presses and focus of the button. Pass one that holds a press to show the pressed look
 *   without a finger.
 *
 * Screen readers say [text] as the name and the seconds that are left as the state. The library also says the time by
 * itself, at longer distances at first.
 */
@Composable
public fun TimedButton(
    text: String,
    durationMillis: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    paused: Boolean = false,
    loading: Boolean = false,
    enabled: Boolean = true,
    kind: ButtonKind = ButtonKind.Primary,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    var elapsed by remember(durationMillis) { mutableLongStateOf(0L) }
    var done by remember(durationMillis) { mutableStateOf(false) }
    val currentOnClick by rememberUpdatedState(onClick)
    LaunchedEffect(durationMillis, paused, loading, done) {
        if (paused || loading || done) return@LaunchedEffect
        val start = withFrameMillis { it } - elapsed
        while (elapsed < durationMillis) elapsed = withFrameMillis { (it - start).coerceAtMost(durationMillis) }
        done = true
        currentOnClick()
    }
    val counting = !done && !loading
    val active = enabled && !done
    val overlay = BaseTheme.colors.backgroundPrimary.copy(alpha = 0.2f)
    val size = ButtonSize.Large
    val strings = BaseTheme.strings
    // How much of the pressed layer shows over the time that has passed.
    val pressed = remember { Animatable(0f) }
    LaunchedEffect(interactionSource) {
        var shown: Job? = null
        interactionSource.interactions.collect {
            when (it) {
                is PressInteraction.Press -> {
                    shown?.cancel()
                    shown = launch {
                        pressed.snapTo(1f)
                        // As long as the press of every other component takes to spread, so a quick tap shows too.
                        delay(BaseMotion.timing200.toLong())
                    }
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    val held = shown
                    shown = launch {
                        held?.join()
                        pressed.animateTo(0f, linear(BaseMotion.timing100))
                    }
                }
            }
        }
    }
    val left = wholeSeconds(durationMillis - elapsed)
    // The time is said when a new step of the schedule starts, as the real time at that moment: 45, not 60.
    val said = remember(announcementStep(durationMillis - elapsed), durationMillis) { left }
    Announcement(if (counting) strings.secondsLeft(said) else null, atOnce = false)
    ButtonSurface(
        onClick = {
            done = true
            currentOnClick()
        },
        modifier = modifier
            .semantics {
                contentDescription = text
                // A disabled button says it too: people wait for it.
                if (counting) {
                    // On iOS the live region is the trait "Updates frequently": VoiceOver reads the real time again by
                    // itself. TalkBack speaks a live region at every change, so there it changes only at the steps.
                    stateDescription = strings.secondsLeft(if (isApplePlatform) left else said)
                    liveRegion = LiveRegionMode.Polite
                }
            }
            .clip(ButtonShape.Rectangular.shape)
            .drawWithContent {
                drawContent()
                if (!enabled || loading || durationMillis <= 0) return@drawWithContent
                val width = this.size.width
                val height = this.size.height
                // After a tap the button looks as it does when the time is up.
                val passed = if (done) width else width * elapsed / durationMillis
                val ltr = layoutDirection == LayoutDirection.Ltr
                // The time still to go has the layer all the time.
                drawRect(overlay, Offset(if (ltr) passed else 0f, 0f), Size(width - passed, height))
                // Pressed, the time that has passed takes it too, so the whole button has one even layer at once.
                // A circle from the finger would leave a black gap until it reaches the edges.
                drawRect(overlay, Offset(if (ltr) 0f else width - passed, 0f), Size(passed, height), alpha = pressed.value)
            },
        kind = kind,
        size = size,
        shape = ButtonShape.Rectangular.shape,
        // After the tap it takes no more taps, but keeps the colors of the button.
        enabled = active || enabled && loading,
        loading = loading,
        selected = false,
        backgroundSafe = false,
        interactionSource = interactionSource,
        colors = buttonColors(kind, enabled, selected = false),
        pressLayer = false,
        onClickLabel = strings.accept,
    ) {
        ButtonContent(size, leading, trailing) {
            // The time moves to a second line when a translation or large text needs the room.
            Text(
                text = "$text (${formatCountdown(durationMillis - elapsed)})",
                modifier = Modifier.clearAndSetSemantics {},
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}

/** Seconds that are left, counting a started second as a whole one, as the timer on the button does. */
private fun wholeSeconds(millis: Long): Int = ((millis + 999) / 1000).toInt()

/**
 * The step of the schedule for saying the time, as the end of the step: every 30 seconds, then every 10 in the last half
 * minute and every 5 in the last 10 seconds. It only says when; the time said is the real one.
 */
internal fun announcementStep(millis: Long): Int {
    val seconds = wholeSeconds(millis)
    val distance = if (seconds > 30) 30 else if (seconds > 10) 10 else 5
    return (seconds + distance - 1) / distance * distance
}

/** Formats as `m:ss`, counting a started second as a whole one. */
internal fun formatCountdown(millis: Long): String {
    val seconds = wholeSeconds(millis)
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}
