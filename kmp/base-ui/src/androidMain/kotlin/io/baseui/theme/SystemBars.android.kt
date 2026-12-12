package io.baseui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import android.view.View
import android.view.Window
import android.view.WindowInsetsController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider

@Composable
internal actual fun SystemBarIcons(darkTheme: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    // After every composition: the activity sets the bars again when it is created anew, as after the phone changes its theme.
    SideEffect { view.window()?.setLightBars(!darkTheme) }
}

/** The window of a dialog of Compose, or of the activity. */
private fun View.window(): Window? {
    (parent as? DialogWindowProvider)?.window?.let { return it }
    var context: Context? = context
    while (context is ContextWrapper) {
        if (context is Activity) return context.window
        context = context.baseContext
    }
    return null
}

/** Light bars have dark icons. */
private fun Window.setLightBars(light: Boolean) {
    if (Build.VERSION.SDK_INT >= 30) {
        val both = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
        insetsController?.setSystemBarsAppearance(if (light) both else 0, both)
    }
    // Also on 30 and later: some phones still read the old flags.
    @Suppress("DEPRECATION")
    val both = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or (if (Build.VERSION.SDK_INT >= 26) View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0)
    @Suppress("DEPRECATION")
    decorView.systemUiVisibility = if (light) decorView.systemUiVisibility or both else decorView.systemUiVisibility and both.inv()
}
