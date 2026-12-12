package io.baseui.foundation

import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.PopupProperties

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal actual fun FullScreenWindow(onDismissRequest: () -> Unit, content: @Composable () -> Unit) {
    Dialog(
        onDismissRequest = onDismissRequest,
        // The library draws and animates its own scrim.
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            usePlatformInsets = false,
            useSoftwareKeyboardInset = false,
            scrimColor = Color.Transparent,
            // Compose's own appear and disappear animation scales and fades the whole window on iOS, the scrim too, on top
            // of the library's motion: the overlay then shows gaps at the edges of the screen while it fades.
            animateTransition = false,
        ),
    ) { content() }
}

@OptIn(ExperimentalComposeUiApi::class)
internal actual val WholeWindow: PopupProperties = PopupProperties(
    focusable = false,
    dismissOnBackPress = false,
    dismissOnClickOutside = false,
    clippingEnabled = false,
    usePlatformDefaultWidth = false,
    usePlatformInsets = false,
)

internal actual fun ImageBitmap.freeze() {
    asSkiaBitmap().setImmutable()
}
