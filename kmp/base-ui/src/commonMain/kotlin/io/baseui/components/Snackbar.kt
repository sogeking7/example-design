package io.baseui.components

import io.baseui.foundation.singleTouch
import io.baseui.foundation.telegramPress
import io.baseui.foundation.pressBounce
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.unit.dp
import io.baseui.foundation.Announcement
import io.baseui.foundation.BaseIndication
import io.baseui.foundation.screenReaderRuns
import io.baseui.theme.BaseBreakpoints
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import io.baseui.theme.baseShadow
import io.baseui.theme.linear
import kotlin.coroutines.resume
import kotlin.math.min
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** How a snackbar went away. */
public enum class SnackbarResult {
    /** The person tapped the button. */
    ActionPerformed,

    /** Time ran out, the person swiped it away, or code dismissed it. */
    Dismissed,
}

/**
 * Content of a snackbar.
 *
 * @param durationMillis time on screen, or null to stay until dismissed. By default Telegram's: 1.5 seconds for one line
 *   without a button, 2.75 seconds with a button or more lines.
 * @param loading shows a spinner in place of [leading]. Such a snackbar stays until code dismisses it. Show the result in
 *   another snackbar, which screen readers announce.
 * @param actionIcon shows this icon as the button. [actionText] is its name for screen readers then.
 * @param leading an icon of 24 or an image of 48.
 */
@Immutable
public class SnackbarMessage(
    public val text: String,
    public val actionText: String? = null,
    public val durationMillis: Long? = AutoDuration,
    public val loading: Boolean = false,
    public val actionIcon: ImageVector? = null,
    public val leading: (@Composable () -> Unit)? = null,
) {
    public companion object {
        /** Picks the duration by the length of the text. */
        public const val AutoDuration: Long = -1
    }
}

private fun readingTime(lines: Int, hasAction: Boolean): Long =
    if (hasAction || lines > 1) BaseMotionSpecs.BulletinLongMillis else BaseMotionSpecs.BulletinShortMillis

/** Queues snackbars so that one shows at a time. Remember one at the root of the app, so that snackbars follow the person from screen to screen. */
@Stable
public class SnackbarState {
    private val mutex = Mutex()
    internal var current by mutableStateOf<Entry?>(null)

    internal class Entry(val message: SnackbarMessage, val continuation: CancellableContinuation<SnackbarResult>) {
        /** Whether time ran out, rather than that someone closed the snackbar. */
        var timedOut = false

        /** Whether a finger threw it out sideways: then it is already gone and leaves no exit to play. */
        var swiped = false

        fun finish(result: SnackbarResult) {
            if (continuation.isActive) continuation.resume(result)
        }
    }

    /**
     * Shows [message] and returns when it disappears. As Telegram's bulletins, a new one sends the one on screen away: the
     * two pass each other, the old one leaving while the new one comes.
     */
    public suspend fun show(message: SnackbarMessage): SnackbarResult {
        current?.finish(SnackbarResult.Dismissed)
        return showInTurn(message)
    }

    private suspend fun showInTurn(message: SnackbarMessage): SnackbarResult = mutex.withLock {
        try {
            suspendCancellableCoroutine { current = Entry(message, it) }
        } finally {
            current = null
        }
    }

    /** Shows [text] with an optional button. */
    public suspend fun show(text: String, actionText: String? = null): SnackbarResult =
        show(SnackbarMessage(text, actionText))

    /** Hides the snackbar that shows now. */
    public fun dismiss() {
        current?.finish(SnackbarResult.Dismissed)
    }
}

/** Creates a [SnackbarState]. */
@Composable
public fun rememberSnackbarState(): SnackbarState = remember { SnackbarState() }

/**
 * The place where snackbars appear: below the status bar. Put one at the root of the app, over everything else.
 *
 * On screens wider than 600, add a top padding of 16 below the navigation.
 *
 * ```
 * val snackbars = rememberSnackbarState()
 * val scope = rememberCoroutineScope()
 * Box(Modifier.fillMaxSize()) {
 *     App(onArchive = { scope.launch { if (snackbars.show("Archived", "Undo") == SnackbarResult.ActionPerformed) undo() } })
 *     SnackbarHost(snackbars, Modifier.align(Alignment.TopCenter))
 * }
 * ```
 *
 * A swipe to either side closes a snackbar, as in Telegram, and a finger that holds it stops its clock. With VoiceOver or TalkBack on, one with a button waits until the person closes it.
 *
 * @param windowInsets space to keep free for the system, by default the status bar.
 */
@Composable
public fun SnackbarHost(
    state: SnackbarState,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.statusBars,
) {
    val entry = state.current
    var focused by remember(entry) { mutableStateOf(false) }
    // Telegram stops the clock while a finger holds the bulletin.
    var held by remember(entry) { mutableStateOf(false) }
    val accessibility = LocalAccessibilityManager.current
    var lines by remember(entry) { mutableIntStateOf(0) }
    val spoken = screenReaderRuns()
    LaunchedEffect(entry, focused, lines, spoken, held) {
        if (held) return@LaunchedEffect
        val wanted = entry?.message?.durationMillis ?: return@LaunchedEffect
        if (lines == 0) return@LaunchedEffect
        val duration =
            if (wanted == SnackbarMessage.AutoDuration) readingTime(lines, entry.message.actionText != null) else wanted
        // Keeps the button reachable while someone navigates with a keyboard or switch.
        if ((focused || spoken) && entry.message.actionText != null) return@LaunchedEffect
        if (entry.message.loading && wanted == SnackbarMessage.AutoDuration) return@LaunchedEffect
        delay(
            accessibility?.calculateRecommendedTimeoutMillis(
                originalTimeoutMillis = duration,
                containsIcons = entry.message.leading != null,
                containsText = true,
                containsControls = entry.message.actionText != null,
            ) ?: duration,
        )
        entry.timedOut = true
        entry.finish(SnackbarResult.Dismissed)
    }
    val reduced = BaseTheme.reducedMotion
    val dismissLabel = BaseTheme.strings.dismiss
    // Telegram: a new bulletin comes in while the one before it leaves, each with its own motion.
    val transition = updateTransition(entry, label = "snackbar")
    transition.AnimatedContent(
        modifier = modifier.fillMaxWidth().windowInsetsPadding(windowInsets),
        transitionSpec = {
            if (reduced) {
                fadeIn(linear(BaseMotion.timing100)) togetherWith fadeOut(linear(BaseMotion.timing100))
            } else {
                // Springs in from above its place, damping 0.8 and stiffness 400; leaves the same way in 175, ease in quad.
                val enter = slideInVertically(BaseMotionSpecs.bulletinEnter()) { -it }
                val exit = if (initialState?.swiped == true) fadeOut(snap()) else slideOutVertically(BaseMotionSpecs.bulletinExit()) { -it }
                enter togetherWith exit using SizeTransform(clip = false)
            }
        },
        contentAlignment = Alignment.TopCenter,
    ) { shown ->
        if (shown != null) {
            // How far a finger moved it sideways, in pixels.
            val drag = remember { Animatable(0f) }
            var width by remember { mutableIntStateOf(0) }
            val scope = rememberCoroutineScope()
            SnackbarBody(
                message = shown.message,
                onAction = { shown.finish(SnackbarResult.ActionPerformed) },
                onLines = { if (shown === entry) lines = it },
                modifier = Modifier
                    // The room at the bottom is for the shadow.
                    .padding(start = 8.dp, end = 8.dp, bottom = 24.dp)
                    .onSizeChanged { width = it.width }
                    .onFocusChanged { focused = it.hasFocus }
                    .pointerInput(shown) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            if (shown === entry) held = true
                            waitForUpOrCancellation()
                            if (shown === entry) held = false
                        }
                    }
                    .draggable(
                        state = rememberDraggableState { delta -> scope.launch { drag.snapTo(drag.value + delta) } },
                        orientation = Orientation.Horizontal,
                        onDragStopped = { velocity ->
                            // Telegram's bulletin: a fling of 2000 px/s throws it away, a release past a third of its
                            // width lets it slide out, a shorter one brings it back.
                            val full = width.toFloat().coerceAtLeast(1f)
                            when {
                                kotlin.math.abs(velocity) > BaseMotionSpecs.BulletinFlingVelocity -> {
                                    drag.animateTo(kotlin.math.sign(velocity) * full * 2f, BaseMotionSpecs.bulletinFling(), velocity)
                                    shown.swiped = true
                                    shown.finish(SnackbarResult.Dismissed)
                                }
                                kotlin.math.abs(drag.value) > full / 3f -> {
                                    drag.animateTo(kotlin.math.sign(drag.value) * full, BaseMotionSpecs.bulletinSwipeAway())
                                    shown.swiped = true
                                    shown.finish(SnackbarResult.Dismissed)
                                }
                                else -> drag.animateTo(0f, BaseMotionSpecs.bulletinSwipeBack())
                            }
                        },
                    )
                    .graphicsLayer { translationX = drag.value }
                    .semantics {
                        val close = {
                            shown.finish(SnackbarResult.Dismissed)
                            true
                        }
                        dismiss(action = close)
                        customActions = listOf(CustomAccessibilityAction(dismissLabel, close))
                    },
            )
        } else {
            Spacer(Modifier.fillMaxWidth())
        }
    }
}

/** The snackbar itself. Use [SnackbarHost] to show it with the right timing and motion. */
@Composable
public fun Snackbar(
    text: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: () -> Unit = {},
    actionIcon: ImageVector? = null,
    loading: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
) {
    SnackbarBody(SnackbarMessage(text, actionText, null, loading, actionIcon, leading), onAction, {}, modifier)
}

@Composable
private fun SnackbarBody(message: SnackbarMessage, onAction: () -> Unit, onLines: (Int) -> Unit, modifier: Modifier) {
    val loading = message.loading
    val leading = message.leading
    val actionText = message.actionText
    Announcement(listOfNotNull(message.text, actionText).joinToString())
    val c = BaseTheme.colors
    val shape = BaseRadius.large
    // The snackbar page counts 600 as narrow, although the grid page starts Medium at 600.
    val wide = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() } > BaseBreakpoints.medium.minWidth
    ProvideContentStyle(c.contentInversePrimary, BaseTheme.typography.paragraphMedium) {
        Row(
            modifier = modifier
                .then(if (wide) Modifier.widthIn(320.dp, 540.dp) else Modifier.fillMaxWidth())
                .baseShadow(BaseElevation.DeepBelow, shape)
                .background(c.backgroundInverseSecondary, shape)
                .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
                .heightIn(min = 56.dp)
                .padding(start = 16.dp, end = if (actionText == null) 16.dp else 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (loading || leading != null) {
                // A photo of 48 makes the snackbar 80 high.
                Box(Modifier.padding(top = 16.dp, end = 16.dp, bottom = 16.dp)) {
                    if (loading) SpinnerRing(Modifier, 24.dp, 3.dp, c.contentAccent, c.backgroundTertiary) else leading?.invoke()
                }
            }
            Text(
                text = message.text,
                modifier = Modifier.weight(1f, fill = !wide).padding(vertical = 16.dp),
                onTextLayout = { onLines(it.lineCount) },
            )
            if (actionText != null) {
                if (wide) Spacer(Modifier.weight(1f))
                val actionSource = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        // Telegram's bulletin button: 2% smaller while pressed, back with a tension of 1.5.
                        .pressBounce(actionSource, tension = BaseMotionSpecs.SnackbarPressTension)
                        .clip(CircleShape)
                        .singleTouch().clickable(
                            actionSource,
                            // Telegram's press on a fill: the content's color at 10%.
                            BaseIndication(c.hoverOverlayInverseAlpha, telegramPress(c.pressedOverlayInverseAlpha, onFill = true)),
                            role = Role.Button,
                            onClick = onAction,
                        )
                        .heightIn(min = 48.dp)
                        .widthIn(min = if (message.actionIcon == null) ButtonSize.Medium.minWidth else 48.dp)
                        .padding(horizontal = if (message.actionIcon == null) 16.dp else 0.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (message.actionIcon != null) {
                        Icon(message.actionIcon, actionText, size = 20.dp)
                    } else {
                        Text(actionText, style = BaseTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }
        }
    }
}
