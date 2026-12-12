package io.baseui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Makes the icons of the status bar and the navigation bar readable on the theme: light icons on a dark theme, dark
 * icons on a light one. Android only. `enableEdgeToEdge()` picks them from the theme of the phone, which is wrong as soon
 * as an app passes its own `darkTheme` to [BaseTheme]. iOS and the desktop do nothing here.
 */
@Composable
internal expect fun SystemBarIcons(darkTheme: Boolean)

/** True inside a [BaseTheme]. Only the outermost one sets the bars: a dark card in a light app must not change them. */
internal val LocalInsideBaseTheme: ProvidableCompositionLocal<Boolean> = staticCompositionLocalOf { false }
