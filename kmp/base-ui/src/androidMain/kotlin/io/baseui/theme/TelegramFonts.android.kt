package io.baseui.theme

import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import io.baseui.R

// Plain text in the phone's font; every heavier weight Telegram draws is its Roboto Medium, as its bold() is, so a 600
// or 700 asked for gets Medium too, not a heavier face. ExtraBold only when 800 or more is asked for.
internal actual val telegramTextFamily: FontFamily? = FontFamily(
    Font(DeviceFontFamilyName("sans-serif"), FontWeight.Normal),
    Font(R.font.tg_roboto_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.tg_roboto_medium, FontWeight.Medium),
    Font(R.font.tg_roboto_medium, FontWeight.SemiBold),
    Font(R.font.tg_roboto_medium, FontWeight.Bold),
    Font(R.font.tg_roboto_medium_italic, FontWeight.Medium, FontStyle.Italic),
    Font(R.font.tg_roboto_medium_italic, FontWeight.Bold, FontStyle.Italic),
    Font(R.font.tg_roboto_extrabold, FontWeight.ExtraBold),
    Font(R.font.tg_roboto_extrabold, FontWeight.Black),
)

internal actual val telegramMonoFamily: FontFamily? = FontFamily(
    Font(R.font.tg_roboto_mono, FontWeight.Normal),
    Font(R.font.tg_roboto_mono, FontWeight.Medium),
    Font(R.font.tg_roboto_mono, FontWeight.Bold),
)
