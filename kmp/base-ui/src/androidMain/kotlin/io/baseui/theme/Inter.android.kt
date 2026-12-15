package io.baseui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import io.baseui.R

/** One file per weight, not one variable font, because Android 7 cannot set the weight of a variable font. */
internal actual val InterFamily: FontFamily = FontFamily(
    Font(R.font.base_inter_regular, FontWeight.Normal),
    Font(R.font.base_inter_medium, FontWeight.Medium),
    Font(R.font.base_inter_bold, FontWeight.Bold),
    Font(R.font.base_inter_extrabold, FontWeight.ExtraBold),
)
