package io.baseui.theme

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import io.baseui.components.LocalFlickerHub
import io.baseui.components.rememberFlickerHub
import io.baseui.foundation.BaseIndication

internal val LocalBaseColors: ProvidableCompositionLocal<BaseColors> = staticCompositionLocalOf { BaseLightColors }
internal val LocalBaseElevatedColors: ProvidableCompositionLocal<BaseColors> = staticCompositionLocalOf { BaseLightColors }
internal val LocalBasePrimitives: ProvidableCompositionLocal<BasePrimitives> =
    staticCompositionLocalOf { BaseLightPrimitives }
internal val LocalBaseTypography: ProvidableCompositionLocal<BaseTypography> = staticCompositionLocalOf { baseTypography() }

/** Color that [io.baseui.components.Text] and [io.baseui.components.Icon] use unless told otherwise. */
public val LocalContentColor: ProvidableCompositionLocal<Color> = compositionLocalOf { Color.Black }

/** Style that [io.baseui.components.Text] uses unless told otherwise. */
public val LocalTextStyle: ProvidableCompositionLocal<TextStyle> = compositionLocalOf { TextStyle.Default }

/**
 * Applies the Base design system to [content]. Wrap your app in it once.
 *
 * @param darkTheme whether to use the dark theme. Follows the system by default. On Android the outermost theme also
 *   sets the icons of the status bar and the navigation bar to match, the library's own.
 * @param colors semantic color tokens. Use [BaseColors.copy] to change single tokens.
 * @param primitives the raw palette behind [colors].
 * @param elevatedColors tokens for surfaces that float above the content, see [BaseElevatedTheme].
 * @param reducedMotion replaces large movements with short fades. Follows the accessibility setting of the system by default.
 * @param typography the type scale, in the system font of the phone by default: San Francisco on iOS, and on Android
 *   Roboto or the font that the phone's maker or its owner has set. Use [baseTypography] to supply your own fonts.
 * @param strings words that components show or say on their own, see [BaseStrings].
 */
@Composable
public fun BaseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colors: BaseColors = if (darkTheme) BaseDarkColors else BaseLightColors,
    primitives: BasePrimitives = if (darkTheme) BaseDarkPrimitives else BaseLightPrimitives,
    typography: BaseTypography = BaseTheme.typography,
    elevatedColors: BaseColors = remember(colors, primitives) { colors.elevated(primitives) },
    reducedMotion: Boolean = systemReducedMotion(),
    strings: BaseStrings = BaseTheme.strings,
    content: @Composable () -> Unit,
) {
    val selection = remember(colors) {
        TextSelectionColors(handleColor = colors.contentAccent, backgroundColor = colors.contentAccent.copy(alpha = 0.3f))
    }
    val indication = remember(colors) { BaseIndication(colors.hoverOverlayAlpha, colors.pressedOverlayAlpha) }
    // From the colors, not from darkTheme: an app may pass its own colors.
    if (!LocalInsideBaseTheme.current) SystemBarIcons(colors.backgroundPrimary.luminance() < 0.5f)
    // One shimmer clock for the whole app: a nested theme keeps the one of the theme around it.
    val flickerHub = LocalFlickerHub.current ?: rememberFlickerHub()
    CompositionLocalProvider(
        LocalInsideBaseTheme provides true,
        LocalFlickerHub provides flickerHub,
        LocalBaseColors provides colors,
        LocalBaseElevatedColors provides elevatedColors,
        LocalBasePrimitives provides primitives,
        LocalBaseTypography provides typography,
        LocalReducedMotion provides reducedMotion,
        LocalBaseStrings provides strings,
        LocalContentColor provides colors.contentPrimary,
        LocalTextStyle provides typography.paragraphMedium,
        LocalTextSelectionColors provides selection,
        LocalIndication provides indication,
        content = content,
    )
}

/**
 * Applies the Dark Elevated theme of Base to [content]. Shadows are hard to see on dark surfaces, so it makes surfaces
 * lighter instead. Light themes stay the same, because shadows already work there.
 *
 * Menus, popovers, dialogs, sheets and drawers use it on their own. Use it for your own surfaces that float over the
 * content for a while, together with [baseShadow]. Do not use it for surfaces that are part of the page.
 */
@Composable
public fun BaseElevatedTheme(content: @Composable () -> Unit) {
    val elevated = LocalBaseElevatedColors.current
    CompositionLocalProvider(
        LocalBaseColors provides elevated,
        LocalContentColor provides elevated.contentPrimary,
        content = content,
    )
}

/** Moves the surfaces of a dark theme one step up the gray ramp. */
private fun BaseColors.elevated(primitives: BasePrimitives): BaseColors {
    if (isLight) return this
    val gray = primitives.gray
    return copy(
        backgroundPrimary = gray.c100,
        backgroundSecondary = gray.c200,
        backgroundTertiary = gray.c300,
        backgroundStateDisabled = gray.c200,
        borderOpaque = gray.c200,
        borderStateDisabled = gray.c200,
    )
}

/** The current theme values. */
public object BaseTheme {
    public val colors: BaseColors
        @Composable @ReadOnlyComposable get() = LocalBaseColors.current

    public val primitives: BasePrimitives
        @Composable @ReadOnlyComposable get() = LocalBasePrimitives.current

    public val typography: BaseTypography
        @Composable @ReadOnlyComposable get() = LocalBaseTypography.current

    /** The words that components show or say on their own. */
    public val strings: BaseStrings
        @Composable @ReadOnlyComposable get() = LocalBaseStrings.current

    /** Whether to leave out large and decorative movements. Check it in your own animations. */
    public val reducedMotion: Boolean
        @Composable @ReadOnlyComposable get() = LocalReducedMotion.current

    /** Transitions between screens, with the feel of Telegram for navigation (the owner's decision of 2026-12-13). */
    public val transitions: BaseTransitions
        @Composable @ReadOnlyComposable get() =
            BaseTransitions(
                LocalReducedMotion.current,
                LocalLayoutDirection.current == LayoutDirection.Ltr,
                with(LocalDensity.current) { BaseMotionSpecs.NavigationShift.roundToPx() },
            )
}
