package io.baseui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Close
import io.baseui.foundation.ModalHost
import io.baseui.foundation.gesture.closesOnRelease
import io.baseui.foundation.gesture.flingThreshold
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseTheme
import io.baseui.theme.orFade
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** The edge a [Drawer] slides in from. */
public enum class DrawerSide {
    Start,
    End,
}

/**
 * A panel that slides in from the side, over the screen. Made for tablets and large screens: use a [Sheet] on phones.
 *
 * @param modal false shows it without an overlay and keeps the screen behind usable. Then place the drawer last in a `Box`
 *   that fills the screen.
 * @param width how wide the panel is, at most the width of the screen.
 * @param closeLabel name of the close button for screen readers, or null to hide the button.
 */
@Composable
public fun Drawer(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    side: DrawerSide = DrawerSide.End,
    width: Dp = 400.dp,
    closeLabel: String? = BaseTheme.strings.close,
    modal: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val currentDismiss by rememberUpdatedState(onDismissRequest)
    val currentVisible by rememberUpdatedState(visible)
    ModalHost(visible, onDismissRequest, modal = modal) { transition ->
        val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val sign = if ((side == DrawerSide.Start) == ltr) -1 else 1
        transition.AnimatedVisibility(
            visible = { it },
            modifier = Modifier.align(if (side == DrawerSide.Start) Alignment.CenterStart else Alignment.CenterEnd),
            enter = slideInHorizontally(BaseMotionSpecs.sheetEnter()) { it * sign }.orFade(),
            exit = slideOutHorizontally(BaseMotionSpecs.sheetExit()) { it * sign }.orFade(),
        ) {
            val scope = rememberCoroutineScope()
            val density = LocalDensity.current
            // How far the panel has moved toward its edge, in pixels. The one source of the drag and of the back swipe:
            // both write it, the panel only reads it. The exit slides on from where it is, so a release that closes never
            // jumps.
            val closing = remember { Animatable(0f) }
            var panel by remember { mutableIntStateOf(0) }

            fun close() {
                currentDismiss()
                scope.launch {
                    // The app may keep it open, to ask first for example. Then it comes back, as a sheet does.
                    delay(BaseMotion.timing200.toLong())
                    if (currentVisible) closing.animateTo(0f, BaseMotionSpecs.sheetSettle())
                }
            }

            fun release(velocity: Float) {
                if (closesOnRelease(closing.value, panel.toFloat(), velocity, density.flingThreshold())) {
                    close()
                } else {
                    scope.launch { closing.animateTo(0f, BaseMotionSpecs.sheetSettle(), initialVelocity = velocity) }
                }
            }

            if (modal) DrawerBack(closing, panel, enabled = visible, onClose = ::close)
            Box(
                modifier
                    .widthIn(max = width)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .onSizeChanged { panel = it.width }
                    // Read in the layer: following the finger moves the panel without recomposing or measuring it.
                    .graphicsLayer { translationX = closing.value * sign }
                    .draggable(
                        state = rememberDraggableState { delta ->
                            scope.launch { closing.snapTo((closing.value + delta * sign).coerceIn(0f, panel.toFloat())) }
                        },
                        orientation = Orientation.Horizontal,
                        onDragStopped = { velocity -> release(velocity * sign) },
                    )
                    .background(BaseTheme.colors.backgroundPrimary)
                    .pointerInput(Unit) { detectTapGestures {} }
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
            ) {
                Column(Modifier.padding(32.dp).fillMaxWidth().verticalScroll(rememberScrollState()), content = content)
                if (closeLabel != null) {
                    IconButton(
                        icon = MaterialSymbols.Rounded.Close,
                        contentDescription = closeLabel,
                        onClick = onDismissRequest,
                        // 8 away from the corner, as the actions of a NavigationHeader: a pressed layer that touches the edge
                        // of the screen looks cut off.
                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                        kind = ButtonKind.Tertiary,
                    )
                }
            }
        }
    }
}

private object DrawerBackInfo : NavigationEventInfo()

/**
 * Lets the back swipe of Android and the edge swipe of iOS move the drawer toward its edge, as the same swipe moves a
 * [Sheet] down. Completing it closes the drawer, cancelling it brings the drawer back. A back without a swipe, such as the
 * back button, closes at once.
 */
@Composable
private fun DrawerBack(closing: Animatable<Float, AnimationVector1D>, panel: Int, enabled: Boolean, onClose: () -> Unit) {
    // Hosts without a dispatcher, such as some previews, keep the back handling of the window.
    if (LocalNavigationEventDispatcherOwner.current == null) return
    val scope = rememberCoroutineScope()
    val back = rememberNavigationEventState(DrawerBackInfo)
    val currentPanel by rememberUpdatedState(panel)
    NavigationBackHandler(
        state = back,
        isBackEnabled = enabled,
        onBackCancelled = { scope.launch { closing.animateTo(0f, BaseMotionSpecs.sheetSettle()) } },
        onBackCompleted = onClose,
    )
    LaunchedEffect(back) {
        snapshotFlow { back.transitionState }.collect { transition ->
            if (transition is NavigationEventTransitionState.InProgress) {
                closing.snapTo(currentPanel * transition.latestEvent.progress)
            }
        }
    }
}
