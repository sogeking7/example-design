package io.baseui.theme

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.SystemFont

private val families = HashMap<Int, FontFamily>()

internal actual fun systemFontAt(size: Int): SystemFontAt? =
    SystemFontAt(
        family = families.getOrPut(size) { sanFrancisco(size) },
        letterSpacing = tracking.getOrElse((size - FIRST_SIZE).coerceAtLeast(0)) { 0f },
    )

/**
 * San Francisco at the optical size of [size] points, in every weight, upright and italic. Only the optical size is
 * set: the weight and the slant stay those of the font that the system gives for the name, so they need no table.
 */
@OptIn(ExperimentalTextApi::class)
private fun sanFrancisco(size: Int): FontFamily {
    val opticalSize = FontVariation.Settings(FontVariation.Setting("opsz", size.toFloat()))
    return FontFamily(
        (1..9).flatMap { weight ->
            listOf(FontStyle.Normal, FontStyle.Italic).map { SystemFont(".AppleSystemUIFont", FontWeight(weight * 100), it, opticalSize) }
        },
    )
}

private const val FIRST_SIZE = 6

/**
 * Apple's tracking for San Francisco in points per letter, for the sizes 6 to 77; it is 0 from 78 on and the same in
 * every weight. Apple publishes no API for it: each value is the width of a native label less the width of the same
 * text in Compose at the same optical size, per letter, measured on an iPhone 12 with iOS 26.5 (2026-12-13).
 */
private val tracking = floatArrayOf(
    0.2402f, 0.229f, 0.2031f, 0.167f, 0.1172f, 0.0645f, 0f, -0.0762f, -0.1504f, -0.2344f, -0.3125f, -0.4316f,
    -0.4395f, -0.4453f, -0.4492f, -0.3589f, -0.2578f, -0.1011f, 0.0703f, 0.1343f, 0.2158f, 0.29f, 0.3828f, 0.3823f,
    0.3955f, 0.3936f, 0.4062f, 0.3867f, 0.3818f, 0.376f, 0.3691f, 0.3613f, 0.3711f, 0.3618f, 0.3711f, 0.3604f,
    0.3691f, 0.3569f, 0.3652f, 0.3516f, 0.3594f, 0.3442f, 0.3516f, 0.335f, 0.3418f, 0.3237f, 0.3301f, 0.3105f,
    0.3164f, 0.2954f, 0.3008f, 0.2783f, 0.2832f, 0.2593f, 0.2637f, 0.2383f, 0.2422f, 0.2153f, 0.2188f, 0.1904f,
    0.1934f, 0.1636f, 0.166f, 0.1348f, 0.1367f, 0.104f, 0.1055f, 0.1069f, 0.0723f, 0.0732f, 0.0371f, 0.0376f,
)
