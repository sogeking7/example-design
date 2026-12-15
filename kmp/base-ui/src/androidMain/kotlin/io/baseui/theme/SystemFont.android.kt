package io.baseui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import io.baseui.R

/**
 * Roboto, bundled, so that text looks the same on every phone: the makers of phones and their owners replace the system
 * font. One file per weight, not one variable font, because Android 7 cannot set the weight of a variable font.
 */
private val roboto = SystemFontAt(
    family = FontFamily(
        Font(R.font.base_roboto_regular, FontWeight.Normal),
        Font(R.font.base_roboto_medium, FontWeight.Medium),
        Font(R.font.base_roboto_bold, FontWeight.Bold),
        Font(R.font.base_roboto_extrabold, FontWeight.ExtraBold),
    ),
    letterSpacing = 0f,
)

internal actual fun systemFontAt(size: Int): SystemFontAt? = roboto
