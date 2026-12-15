package io.baseui.theme

import androidx.compose.ui.text.font.FontFamily

/**
 * Inter, the library's own font, in the weights 400, 500, 700 and 800. It stands in for [FontFamily.Default] in
 * [baseTypography]. Bundled, so that text is the same on every phone and platform. Cut by tools/generate_fonts.py.
 */
internal expect val InterFamily: FontFamily
