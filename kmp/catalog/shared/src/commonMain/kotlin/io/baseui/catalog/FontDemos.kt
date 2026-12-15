package io.baseui.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import io.baseui.components.ListItem
import io.baseui.components.Radio
import io.baseui.components.Text
import io.baseui.theme.BaseTheme
import io.baseui.theme.BaseTypography
import io.baseui.theme.baseTypography

/** The fonts the catalog can show itself in. [Library] is the library's own default. */
internal enum class CatalogFont(val label: String, val description: String) {
    Library("Inter", "Default, bundled with the library"),
    Phone("Phone's font", "Whatever the phone is set to"),
}

/** The font of the whole catalog, and how the Font page changes it. */
internal class FontChoice(val font: CatalogFont, val onChange: (CatalogFont) -> Unit)

internal val LocalFontChoice = staticCompositionLocalOf { FontChoice(CatalogFont.Library) {} }

/** The type scale in [font]. The mono styles keep the monospace font of the system. */
@Composable
internal fun catalogTypography(font: CatalogFont): BaseTypography = remember(font) {
    val family = if (font == CatalogFont.Library) FontFamily.Default else FontFamily.SansSerif
    baseTypography(headingFontFamily = family, textFontFamily = family)
}

internal val fontDemos = listOf(
    Demo("Font", "Design test") {
        val choice = LocalFontChoice.current
        Column {
            CatalogFont.entries.forEach { font ->
                ListItem(
                    font.label, description = font.description,
                    trailing = { Radio(font == choice.font, null) },
                    onClick = { choice.onChange(font) },
                )
            }
        }
        val c = BaseTheme.colors
        val t = BaseTheme.typography
        Example("Preview") {
            Text("Kaiyrkhan", color = c.contentPrimary, style = t.headingLarge)
            Text("Оян, қазақ! Әә Ғғ Ққ Ңң Өө Ұұ Үү Һһ Іі", color = c.contentPrimary, style = t.headingSmall)
            Text("Режим клиента, 07.10.2026", color = c.contentPrimary, style = t.labelLarge)
            Text("The quick brown fox jumps over the lazy dog. 0123456789", color = c.contentSecondary, style = t.paragraphMedium)
            Text("Съешь ещё этих мягких французских булок.", color = c.contentSecondary, style = t.paragraphSmall)
        }
    },
)
