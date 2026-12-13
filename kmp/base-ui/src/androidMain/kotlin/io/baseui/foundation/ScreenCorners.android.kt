package io.baseui.foundation

import android.os.Build
import android.view.RoundedCorner
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalView

@Composable
internal actual fun screenCorners(): ScreenCorners? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val insets = LocalView.current.rootWindowInsets ?: return ScreenCorners(0f, 0f, 0f, 0f)
    fun radius(position: Int) = insets.getRoundedCorner(position)?.radius?.toFloat() ?: 0f
    return ScreenCorners(
        radius(RoundedCorner.POSITION_TOP_LEFT),
        radius(RoundedCorner.POSITION_TOP_RIGHT),
        radius(RoundedCorner.POSITION_BOTTOM_RIGHT),
        radius(RoundedCorner.POSITION_BOTTOM_LEFT),
    )
}
