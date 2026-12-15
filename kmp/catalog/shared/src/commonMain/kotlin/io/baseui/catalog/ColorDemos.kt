package io.baseui.catalog

import io.baseui.theme.BaseLightPrimitives
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import io.baseui.components.Text
import io.baseui.theme.BaseColorRamp
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlin.math.roundToInt

/** A color token of the library. [figma] is its name in Base's Figma file, when that differs. */
private class Token(val name: String, val color: Color, val figma: String? = null)

/** "#FF640A", or "#000000 8%" for a color that lets the background through. */
private fun Color.hex(): String {
    val rgb = (toArgb() and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')
    val strength = (alpha * 100).roundToInt()
    return if (strength == 100) "#$rgb" else "#$rgb $strength%"
}

/**
 * The colors of the theme in use, in the order of the "Color" page of Base's Figma file: primitives, core, semantic,
 * semantic extensions and programs. The brand tokens and the state layers are the library's own additions. Switch
 * "Dark theme" on the first page to see the dark values.
 */
internal val colorDemos = listOf(
    Demo("Colors", "Foundations") {
        val c = BaseTheme.colors
        val p = BaseTheme.primitives
        VariantGroup("01 Primitives") {
            Example {
                listOf(
                    "magenta" to p.magenta, "purple" to p.purple, "cobalt" to p.cobalt, "blue" to p.blue, "teal" to p.teal,
                    "green" to p.green, "lime" to p.lime, "yellow" to p.yellow, "amber" to p.amber, "orange" to p.orange,
                    "red" to p.red, "brown" to p.brown, "platinum" to p.platinum, "gray" to p.gray,
                ).forEach { (name, ramp) -> Ramp(name, ramp) }
                Tokens(listOf(Token("black", p.black), Token("white", p.white)))
            }
        }
        // Figma's six core colors are no tokens of their own here: these are the tokens that carry them.
        VariantGroup("02 Core") {
            Example {
                Tokens(
                    listOf(
                        Token("backgroundInversePrimary", c.backgroundInversePrimary, "primaryA"),
                        Token("backgroundPrimary", c.backgroundPrimary, "primaryB"),
                        Token("backgroundAccent", c.backgroundAccent, "accent"),
                        Token("backgroundNegative", c.backgroundNegative, "negative"),
                        Token("backgroundWarning", c.backgroundWarning, "warning"),
                        Token("backgroundPositive", c.backgroundPositive, "positive"),
                    ),
                )
            }
        }
        VariantGroup("03 Semantic") {
            Example("Background") { Tokens(listOf(
                Token("backgroundPrimary", c.backgroundPrimary), Token("backgroundSecondary", c.backgroundSecondary),
                Token("backgroundTertiary", c.backgroundTertiary), Token("backgroundInversePrimary", c.backgroundInversePrimary),
                Token("backgroundInverseSecondary", c.backgroundInverseSecondary),
            )) }
            Example("Content") { Tokens(listOf(
                Token("contentPrimary", c.contentPrimary), Token("contentSecondary", c.contentSecondary),
                Token("contentTertiary", c.contentTertiary), Token("contentInversePrimary", c.contentInversePrimary),
                Token("contentInverseSecondary", c.contentInverseSecondary),
                Token("contentInverseTertiary", c.contentInverseTertiary),
            )) }
            Example("Border") { Tokens(listOf(
                Token("borderOpaque", c.borderOpaque), Token("borderTransparent", c.borderTransparent),
                Token("borderSelected", c.borderSelected), Token("borderInverseOpaque", c.borderInverseOpaque),
                Token("borderInverseTransparent", c.borderInverseTransparent),
                Token("borderInverseSelected", c.borderInverseSelected),
            )) }
        }
        VariantGroup("04 Semantic extensions") {
            Example("Background") { Tokens(listOf(
                Token("backgroundStateDisabled", c.backgroundStateDisabled),
                Token("backgroundOverlay", c.backgroundOverlay, "backgroundOverlayDark"),
                Token("backgroundOverlayArt", c.backgroundOverlayArt), Token("backgroundAccent", c.backgroundAccent),
                Token("backgroundNegative", c.backgroundNegative), Token("backgroundWarning", c.backgroundWarning),
                Token("backgroundPositive", c.backgroundPositive),
                Token("backgroundAccentLight", c.backgroundAccentLight, "backgroundLightAccent"),
                Token("backgroundNegativeLight", c.backgroundNegativeLight, "backgroundLightNegative"),
                Token("backgroundWarningLight", c.backgroundWarningLight, "backgroundLightWarning"),
                Token("backgroundPositiveLight", c.backgroundPositiveLight, "backgroundLightPositive"),
                Token("backgroundAlwaysDark", c.backgroundAlwaysDark), Token("backgroundAlwaysLight", c.backgroundAlwaysLight),
            )) }
            Example("Content") { Tokens(listOf(
                Token("contentStateDisabled", c.contentStateDisabled), 
                Token("contentOnColor", c.contentOnColor), Token("contentOnColorInverse", c.contentOnColorInverse),
                Token("contentAccent", c.contentAccent), Token("contentNegative", c.contentNegative),
                Token("contentWarning", c.contentWarning), Token("contentPositive", c.contentPositive),
            )) }
            Example("Border") { Tokens(listOf(
                Token("borderStateDisabled", c.borderStateDisabled),
                Token("borderAccent", c.borderAccent), Token("borderAccentLight", c.borderAccentLight),
                Token("borderNegative", c.borderNegative), Token("borderNegativeLight", c.borderNegativeLight),
                Token("borderWarning", c.borderWarning), Token("borderWarningLight", c.borderWarningLight),
                Token("borderPositive", c.borderPositive), Token("borderPositiveLight", c.borderPositiveLight),
            )) }
        }
        VariantGroup("05 Programs") {
            Example { Tokens(listOf(
                Token("safety", c.safety), Token("eatsGreen400", c.eatsGreen400, "eats"),
                Token("freightBlue400", c.freightBlue400, "freight"), Token("rewardsTier1", c.rewardsTier1),
                Token("rewardsTier2", c.rewardsTier2), Token("rewardsTier3", c.rewardsTier3),
                Token("rewardsTier4", c.rewardsTier4), Token("membership", c.membership),
            )) }
        }
        VariantGroup("Brand") {
            Example { Tokens(listOf(
                Token("brandBackgroundPrimary", c.brandBackgroundPrimary),
                Token("brandBackgroundSecondary", c.brandBackgroundSecondary),
                Token("brandBackgroundTertiary", c.brandBackgroundTertiary),
                Token("brandBackgroundDisabled", c.brandBackgroundDisabled), Token("brandContentPrimary", c.brandContentPrimary),
                Token("brandContentOnPrimary", c.brandContentOnPrimary),
                Token("brandContentOnSecondary", c.brandContentOnSecondary),
                Token("brandContentOnTertiary", c.brandContentOnTertiary),
                Token("brandContentOnGradient", c.brandContentOnGradient), Token("brandContentDisabled", c.brandContentDisabled),
                Token("brandBorderAccessible", c.brandBorderAccessible), Token("brandBorderSubtle", c.brandBorderSubtle),
            )) }
        }
        VariantGroup("State layers") {
            Example { Tokens(listOf(
                Token("hoverOverlayInverseAlpha", c.hoverOverlayInverseAlpha), Token("hoverOverlayAlpha", c.hoverOverlayAlpha),
                Token("hoverNegativeAlpha", c.hoverNegativeAlpha), Token("pressedOverlayAlpha", c.pressedOverlayAlpha),
                Token("pressedOverlayInverseAlpha", c.pressedOverlayInverseAlpha),
                Token("pressedNegativeAlpha", c.pressedNegativeAlpha),
            )) }
        }
    },
)
/** The ten steps of a primitive color, 50 to 900, with the name above. */
@Composable
private fun Ramp(name: String, ramp: BaseColorRamp) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(name, color = BaseTheme.colors.contentPrimary, style = BaseTheme.typography.labelSmall)
        Row(Modifier.fillMaxWidth().height(44.dp).clip(BaseRadius.radius8)) {
            listOf(
                "50" to ramp.c50, "100" to ramp.c100, "200" to ramp.c200, "300" to ramp.c300, "400" to ramp.c400,
                "500" to ramp.c500, "600" to ramp.c600, "700" to ramp.c700, "800" to ramp.c800, "900" to ramp.c900,
            ).forEach { (step, color) ->
                Box(Modifier.weight(1f).fillMaxHeight().background(color), Alignment.Center) {
                    Text(step, color = if (color.luminance() > 0.4f) BaseLightPrimitives.black else BaseLightPrimitives.white, style = BaseTheme.typography.labelXSmall)
                }
            }
        }
    }
}
/** One row for each token: a swatch on the page's background, the name, the value, and the Figma name if it differs. */
@Composable
private fun Tokens(tokens: List<Token>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        tokens.forEach { token ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(BaseRadius.radius8)
                        .background(token.color)
                        .border(1.dp, BaseTheme.colors.borderOpaque, BaseRadius.radius8),
                )
                Column {
                    Text(token.name, color = BaseTheme.colors.contentPrimary, style = BaseTheme.typography.labelMedium)
                    Text(
                        token.color.hex() + (token.figma?.let { " · Figma: $it" } ?: ""),
                        color = BaseTheme.colors.contentSecondary,
                        style = BaseTheme.typography.paragraphSmall,
                    )
                }
            }
        }
    }
}
