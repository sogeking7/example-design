package io.baseui.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

/** The radii of the corners of the screen, in pixels, as the display is cut. */
@Immutable
internal class ScreenCorners(val topLeft: Float, val topRight: Float, val bottomRight: Float, val bottomLeft: Float)

/**
 * The corners of the screen where a screen that a finger moves should be rounded, as Telegram rounds it from Android 12
 * on, in place of a shadow at its edge. Null where the system does not tell them, or before Android 12.
 */
@Composable
internal expect fun screenCorners(): ScreenCorners?
