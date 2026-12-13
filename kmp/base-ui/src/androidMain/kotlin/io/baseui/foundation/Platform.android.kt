package io.baseui.foundation

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.window.PopupProperties
import io.baseui.theme.BaseTheme
import io.baseui.theme.SystemBarIcons

internal actual val isApplePlatform: Boolean = false

@Composable
internal actual fun screenReaderRuns(): Boolean {
    val manager = LocalContext.current.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
    return manager?.isTouchExplorationEnabled == true
}

@Composable
internal actual fun FullScreenWindow(onDismissRequest: () -> Unit, content: @Composable () -> Unit) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            // The library draws and animates its own scrim.
            window?.setDimAmount(0f)
            window?.setWindowAnimations(0)
        }
        // A dialog is its own window with its own bars.
        SystemBarIcons(BaseTheme.colors.backgroundPrimary.luminance() < 0.5f)
        content()
    }
}

internal actual fun KeyboardOptions.autofill(type: ContentType?): KeyboardOptions = this

internal actual val WholeWindow: PopupProperties =
    PopupProperties(focusable = false, dismissOnBackPress = false, dismissOnClickOutside = false, clippingEnabled = false)

internal actual fun announce(words: String) {}

// Android keeps a drawn bitmap on the GPU until its pixels change.
internal actual fun ImageBitmap.freeze() {}

@Composable
internal actual fun rememberClickSound(): () -> Unit {
    val view = LocalView.current
    return androidx.compose.runtime.remember(view) { { view.playSoundEffect(android.view.SoundEffectConstants.CLICK) } }
}
