package io.baseui.theme

import androidx.compose.ui.text.font.FontFamily

/**
 * What the system font needs at one size to look as it does in a native label: [family] to use in place of
 * [FontFamily.Default], and [letterSpacing] in sp to add.
 */
internal class SystemFontAt(val family: FontFamily, val letterSpacing: Float)

/**
 * The system font tuned for text of [size] sp, or null where the platform sets [FontFamily.Default] as its native text
 * does (Android, desktop).
 *
 * iOS needs it: Compose draws San Francisco there in its small design at every size and without Apple's tracking, so
 * text of 14 and more is up to 10% wider than a native label.
 */
internal expect fun systemFontAt(size: Int): SystemFontAt?
