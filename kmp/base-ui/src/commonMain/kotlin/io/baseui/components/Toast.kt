package io.baseui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Close
import io.baseui.foundation.Announcement
import io.baseui.foundation.baseClickable
import io.baseui.foundation.screenReaderRuns
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import io.baseui.theme.baseShadow
import io.baseui.theme.linear
import kotlinx.coroutines.delay

/**
 * Content of a toast.
 *
 * @param durationMillis time on screen, or null to stay until closed.
 * @param title a short first line above [text].
 */
@Immutable
public class ToastMessage(
    public val text: String,
    public val status: Status = Status.Information,
    public val durationMillis: Long? = 5000,
    public val closeable: Boolean = true,
    public val title: String? = null,
)

/** Holds the toasts of a screen. Unlike snackbars, several can show at once. */
@Stable
public class ToastState {
    internal val toasts = mutableStateListOf<Entry>()

    internal class Entry(val message: ToastMessage) {
        val shown = MutableTransitionState(false).apply { targetState = true }
    }

    /** Adds [message] below the toasts that show already. */
    public fun show(message: ToastMessage) {
        toasts.add(Entry(message))
    }

    /** Adds a toast with [text]. */
    public fun show(text: String, status: Status = Status.Information): Unit = show(ToastMessage(text, status))

    /** Removes [message]. */
    public fun dismiss(message: ToastMessage) {
        toasts.filter { it.message === message }.forEach { it.shown.targetState = false }
    }

    /** Removes all toasts. */
    public fun dismissAll() {
        toasts.forEach { it.shown.targetState = false }
    }
}

/** Creates a [ToastState] for this screen. */
@Composable
public fun rememberToastState(): ToastState = remember { ToastState() }

/**
 * The place where toasts appear, usually the top end corner of a tablet screen: a place of the library's own, Base gives none.
 * Use a [SnackbarHost] on phones.
 */
@Composable
public fun ToastHost(state: ToastState, modifier: Modifier = Modifier, closeLabel: String = BaseTheme.strings.close) {
    val accessibility = LocalAccessibilityManager.current
    val reader = screenReaderRuns()
    val reduced = BaseTheme.reducedMotion
    // The toasts below one that comes or goes move to their new place instead of jumping there. One that goes fades out
    // first, so that the others never slide under it.
    val resize = tween<IntSize>(BaseMotion.timing500, easing = BaseMotion.easeAccelerateDecelerate)
    val open = if (reduced) EnterTransition.None else expandVertically(resize, Alignment.Top, clip = false)
    val close =
        if (reduced) {
            ExitTransition.None
        } else {
            shrinkVertically(tween(BaseMotion.timing500, BaseMotion.timing100, BaseMotion.easeAccelerateDecelerate), Alignment.Top, clip = false)
        }
    Column(modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        state.toasts.forEach { entry ->
            val message = entry.message
            key(entry) {
                LaunchedEffect(message, reader) {
                    // People who listen close it themselves, when they can.
                    if (message.durationMillis == null || reader && message.closeable) return@LaunchedEffect
                    delay(
                        accessibility?.calculateRecommendedTimeoutMillis(
                            originalTimeoutMillis = message.durationMillis,
                            containsIcons = true,
                            containsText = true,
                            containsControls = message.closeable,
                        ) ?: message.durationMillis,
                    )
                    state.dismiss(message)
                }
                val gone = entry.shown.isIdle && !entry.shown.currentState
                LaunchedEffect(gone) { if (gone) state.toasts.remove(entry) }
                AnimatedVisibility(
                    visibleState = entry.shown,
                    enter = fadeIn(linear(BaseMotion.timing200)) + open,
                    exit = fadeOut(linear(BaseMotion.timing100)) + close,
                ) {
                    Toast(
                        text = message.text,
                        modifier = Modifier.padding(vertical = 8.dp),
                        status = message.status,
                        onClose = if (message.closeable) ({ state.dismiss(message) }) else null,
                        closeLabel = closeLabel,
                        title = message.title,
                    )
                }
            }
        }
    }
}

/** The toast itself. Use a [ToastHost] to show it with timing and motion. */
@Composable
public fun Toast(
    text: String,
    modifier: Modifier = Modifier,
    status: Status = Status.Information,
    onClose: (() -> Unit)? = null,
    closeLabel: String = BaseTheme.strings.close,
    title: String? = null,
) {
    val c = BaseTheme.colors
    val ink = if (status == Status.Warning) c.contentPrimary else c.contentOnColor
    val shape = BaseRadius.large
    Announcement(listOfNotNull(title, text).joinToString())
    Row(
        modifier = modifier
            .width(288.dp)
            .baseShadow(BaseElevation.DeepBelow, shape)
            .background(statusColor(status), shape)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(1f), Arrangement.spacedBy(4.dp)) {
            if (title != null) Text(title, color = ink, style = BaseTheme.typography.labelMedium)
            Text(text, color = ink, style = if (title == null) BaseTheme.typography.labelMedium else BaseTheme.typography.paragraphMedium)
        }
        if (onClose != null) {
            Box(Modifier.size(24.dp).clip(CircleShape).baseClickable(null, role = Role.Button, inverse = true, onClick = onClose), Alignment.Center) {
                Icon(MaterialSymbols.Rounded.Close, closeLabel, size = 16.dp, tint = ink)
            }
        }
    }
}
