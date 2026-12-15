package io.baseui.theme

import androidx.compose.ui.text.font.FontFamily

/**
 * The library's own font on this platform at one size: [family] to use in place of
 * [FontFamily.Default], and [letterSpacing] in sp to add.
 */
internal class SystemFontAt(val family: FontFamily, val letterSpacing: Float)

/**
 * The font that stands in for [FontFamily.Default] in text of [size] sp, or null to leave it as it is (desktop).
 *
 * On Android it is the bundled Roboto, on iOS San Francisco tuned for the size. iOS needs that: Compose draws San Francisco there in its small design at every size and without Apple's tracking, so
 * text of 14 and more is up to 10% wider than a native label.
 */
internal expect fun systemFontAt(size: Int): SystemFontAt?
