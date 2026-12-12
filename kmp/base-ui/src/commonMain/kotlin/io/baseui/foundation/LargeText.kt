package io.baseui.foundation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection

/**
 * Lines for a short label that normally keeps to [lines]. Large text gets one more, so that it wraps before it is cut. Base
 * asks to wrap and gives no limit: the extra line and the 130% are the library's own.
 */
@Composable
internal fun roomyLines(lines: Int = 1): Int = if (LocalDensity.current.fontScale > 1.3f) lines + 1 else lines

/**
 * How much a button with only an icon grows with the text size: not at first, and to one and a half times its size at 200%.
 * The library's own curve: Base gives only an iOS example, 56 to AX1 and about 84 at AX5.
 */
internal fun iconScale(fontScale: Float): Float = 1f + (fontScale - 1.3f).coerceIn(0f, 0.7f) / 1.4f

/**
 * Text style for codes, phone and card numbers. They run from left to right in every language, but stay at the start of
 * their field.
 */
@Composable
internal fun TextStyle.leftToRight(): TextStyle =
    if (LocalLayoutDirection.current == LayoutDirection.Ltr) this else copy(textDirection = TextDirection.Ltr, textAlign = TextAlign.Right)
