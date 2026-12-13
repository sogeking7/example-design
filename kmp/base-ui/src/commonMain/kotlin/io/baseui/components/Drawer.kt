package io.baseui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Close
import io.baseui.foundation.ModalHost
import io.baseui.theme.BaseTheme
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.orFade
import kotlin.math.max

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
    ModalHost(visible, onDismissRequest, modal = modal) { transition ->
        val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val sign = if ((side == DrawerSide.Start) == ltr) -1 else 1
        transition.AnimatedVisibility(
            visible = { it },
            modifier = Modifier.align(if (side == DrawerSide.Start) Alignment.CenterStart else Alignment.CenterEnd),
            enter = slideInHorizontally(BaseMotionSpecs.sheetEnter()) { it * sign }.orFade(),
            exit = slideOutHorizontally(BaseMotionSpecs.sheetExit()) { it * sign }.orFade(),
        ) {
            Box(
                modifier
                    .widthIn(max = width)
                    .fillMaxWidth()
                    .fillMaxHeight()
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
