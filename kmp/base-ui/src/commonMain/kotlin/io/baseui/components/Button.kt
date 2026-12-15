package io.baseui.components

import io.baseui.theme.BaseMotionSpecs
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import io.baseui.foundation.pressBounce
import io.baseui.foundation.baseClickable
import io.baseui.foundation.focusRing
import io.baseui.foundation.iconScale
import io.baseui.foundation.innerRings
import io.baseui.foundation.roomyLines
import io.baseui.foundation.trailingCenter
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseSizing
import io.baseui.theme.BaseTheme
import io.baseui.theme.baseShadow

/** Level of emphasis and intent of a button. */
public enum class ButtonKind {
    /** The main action. Use one per screen. */
    Primary,

    /** Supporting actions next to other content. The right choice for most buttons. */
    Secondary,

    /** Low emphasis or dismissive actions: cancel, dismiss, skip. */
    Tertiary,

    /** Confirms a destructive action, e.g. in a dialog. */
    DangerPrimary,

    /** Starts a destructive action that is confirmed in a next step. */
    DangerSecondary,

    /** A destructive action with low emphasis. */
    DangerTertiary,

    /** Only for buttons inside a [ButtonGroup]. */
    Outline,

    /** Sits on a brand colored surface. */
    OnBrand,
}

/** Height and type size of a button. */
public enum class ButtonSize(
    internal val height: Dp,
    /** Keeps a button with a very short label, such as "OK", easy to hit. */
    internal val minWidth: Dp,
    internal val horizontalPadding: Dp,
    internal val artwork: Dp,
) {
    /** 28 high: inline or supporting actions. */
    XSmall(BaseSizing.scale850, 52.dp, BaseSizing.scale300, BaseSizing.scale500),

    /** 36 high: compact rows and secondary actions. */
    Small(BaseSizing.scale950, 60.dp, BaseSizing.scale500, BaseSizing.scale600),

    /** 48 high, the default. */
    Medium(BaseSizing.scale1200, 72.dp, BaseSizing.scale600, BaseSizing.scale700),

    /** 56 high: prominent calls to action, such as those in a [ButtonDock]. */
    Large(BaseSizing.scale1400, 80.dp, BaseSizing.scale700, BaseSizing.scale800),
    ;

    internal val textStyle: TextStyle
        @Composable @ReadOnlyComposable get() = when (this) {
            XSmall -> BaseTheme.typography.labelXSmall
            Small -> BaseTheme.typography.labelSmall
            Medium -> BaseTheme.typography.labelMedium
            Large -> BaseTheme.typography.labelLarge
        }
}

/** Outline of a button. Keep one shape within a group. */
public enum class ButtonShape(internal val shape: Shape) {
    /** Corners of 12. An icon-only button is a square. */
    Rectangular(BaseRadius.radius12),

    /** Fully rounded ends. An icon-only button is a circle. */
    Rounded(BaseRadius.pill),
}

@Immutable
internal class ButtonColors(
    val fill: Color,
    val content: Color,
    val spinner: Color,
    val spinnerTrack: Color,
    val inverseOverlay: Boolean = false,
)

@Composable
internal fun buttonColors(kind: ButtonKind, enabled: Boolean, selected: Boolean): ButtonColors {
    val c = BaseTheme.colors
    if (!enabled) {
        return ButtonColors(c.backgroundStateDisabled, c.contentStateDisabled, c.contentStateDisabled, c.backgroundPrimary)
    }
    val accent = c.backgroundAccent
    val clear = Color.Transparent
    return when (kind) {
        ButtonKind.Primary -> ButtonColors(c.backgroundInversePrimary, c.contentInversePrimary, accent, c.backgroundTertiary, true)
        ButtonKind.Secondary ->
            if (selected) {
                ButtonColors(c.backgroundInversePrimary, c.contentInversePrimary, accent, c.backgroundPrimary, true)
            } else {
                ButtonColors(c.backgroundSecondary, c.contentPrimary, accent, c.backgroundPrimary)
            }
        ButtonKind.Tertiary -> ButtonColors(clear, c.contentPrimary, accent, c.backgroundPrimary)
        ButtonKind.DangerPrimary -> ButtonColors(c.backgroundNegative, c.contentOnColor, accent, c.backgroundPrimary)
        // Base: a secondary button with the text in `contentError`, which is `contentNegative` here.
        ButtonKind.DangerSecondary ->
            if (selected) {
                ButtonColors(c.backgroundNegative, c.contentOnColor, accent, c.backgroundPrimary)
            } else {
                ButtonColors(c.backgroundSecondary, c.contentNegative, accent, c.backgroundPrimary)
            }
        ButtonKind.DangerTertiary -> ButtonColors(clear, c.contentNegative, accent, c.backgroundPrimary)
        ButtonKind.Outline -> ButtonColors(clear, c.contentPrimary, accent, c.backgroundPrimary)
        // White in both themes, so the press is black 8% in both: the dark theme's white layer would not show on it.
        ButtonKind.OnBrand -> ButtonColors(c.brandBackgroundTertiary, c.brandContentOnTertiary, accent, c.backgroundTertiary, !c.isLight)
    }
}

/**
 * Lets people take an action, confirm a choice or move forward in a flow.
 *
 * ```
 * Button("Save", onClick = ::save, kind = ButtonKind.Primary)
 * Button("Cancel", onClick = ::close, kind = ButtonKind.Tertiary)
 * ```
 *
 * The default kind is [ButtonKind.Secondary]: Base makes secondary the choice for most actions. Pass
 * [ButtonKind.Primary] for the one main action of a screen.
 *
 * To make the button span its container, pass `Modifier.fillMaxWidth()`. The label and leading artwork then stay
 * centered and the trailing artwork moves to the end.
 *
 * @param text label that says what happens on tap.
 * @param enabled avoid disabling buttons: prefer showing an error that explains what is missing.
 * @param loading shows a spinner in place of the label, keeps the width and ignores taps. It stays focusable and
 *   is read as "[text], Loading, button", as Base 2.0 asks.
 * @param selected the active state, used by buttons that toggle something.
 * @param leading artwork before the label, usually an [Icon]. Its size follows [size].
 * @param trailing artwork after the label, for what happens next or that there are more options.
 * @param backgroundSafe adds a shadow, for buttons that float above a map or photo.
 * @param maxLines lines the label may take before it is truncated.
 */
@Composable
public fun Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Secondary,
    size: ButtonSize = ButtonSize.Medium,
    shape: ButtonShape = ButtonShape.Rectangular,
    enabled: Boolean = true,
    loading: Boolean = false,
    selected: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    backgroundSafe: Boolean = false,
    maxLines: Int = roomyLines(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    ButtonSurface(onClick, modifier, kind, size, shape.shape, enabled, loading, selected, backgroundSafe, interactionSource) {
        ButtonContent(size, leading, trailing) {
            Text(text, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
        }
    }
}

/**
 * A button that shows artwork only: a square, or a circle with [ButtonShape.Rounded]. It grows with large text.
 *
 * @param contentDescription what the button does, for screen readers.
 */
@Composable
public fun IconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Secondary,
    size: ButtonSize = ButtonSize.Medium,
    shape: ButtonShape = ButtonShape.Rounded,
    enabled: Boolean = true,
    loading: Boolean = false,
    selected: Boolean = false,
    backgroundSafe: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    ButtonSurface(
        onClick = onClick,
        modifier = modifier.semantics { this.contentDescription = contentDescription },
        kind = kind,
        size = size,
        shape = shape.shape,
        enabled = enabled,
        loading = loading,
        selected = selected,
        backgroundSafe = backgroundSafe,
        interactionSource = interactionSource,
        iconOnly = true,
    ) {
        Icon(icon, contentDescription = null, size = size.artwork * iconScale(LocalDensity.current.fontScale))
    }
}

/**
 * A button that shows up to two characters instead of artwork: a circle with up to two initials or a number from 1 to 9,
 * or, with [ButtonShape.Rectangular], a square that also takes two digits such as "01".
 *
 * @param contentDescription what the button does, for screen readers.
 * @param loading shows a spinner in place of the text and ignores taps, as the [IconButton] with an icon does.
 */
@Composable
public fun IconButton(
    text: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.Secondary,
    size: ButtonSize = ButtonSize.Medium,
    shape: ButtonShape = ButtonShape.Rounded,
    enabled: Boolean = true,
    loading: Boolean = false,
    selected: Boolean = false,
    backgroundSafe: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    ButtonSurface(
        onClick = onClick,
        modifier = modifier.semantics { this.contentDescription = contentDescription },
        kind = kind,
        size = size,
        shape = shape.shape,
        enabled = enabled,
        loading = loading,
        selected = selected,
        backgroundSafe = backgroundSafe,
        interactionSource = interactionSource,
        iconOnly = true,
    ) {
        Text(text.take(2), Modifier.clearAndSetSemantics {}, maxLines = 1, softWrap = false)
    }
}

@Composable
internal fun ButtonSurface(
    onClick: () -> Unit,
    modifier: Modifier,
    kind: ButtonKind,
    size: ButtonSize,
    shape: Shape,
    enabled: Boolean,
    loading: Boolean,
    selected: Boolean,
    backgroundSafe: Boolean,
    interactionSource: MutableInteractionSource,
    role: Role = Role.Button,
    iconOnly: Boolean = false,
    colors: ButtonColors = buttonColors(kind, enabled, selected),
    pressLayer: Boolean = true,
    onClickLabel: String? = null,
    content: @Composable () -> Unit,
) {
    val c = BaseTheme.colors
    val loadingText = BaseTheme.strings.loading
    val ringed = enabled && selected && when (kind) {
        ButtonKind.Primary, ButtonKind.Tertiary, ButtonKind.DangerPrimary, ButtonKind.DangerTertiary, ButtonKind.OnBrand -> true
        else -> false
    }
    val outer = if (kind == ButtonKind.DangerTertiary) c.contentNegative else c.borderSelected
    val inner = if (c.isLight) c.backgroundPrimary else c.contentInversePrimary
    val rings = when (kind) {
        // Without a fill, one ring is enough. On a brand color, the white one goes outside.
        ButtonKind.Tertiary, ButtonKind.DangerTertiary -> listOf(outer)
        ButtonKind.OnBrand -> listOf(colors.fill, colors.content)
        else -> listOf(outer, inner)
    }
    val floating = backgroundSafe && colors.fill == Color.Transparent && enabled

    Box(
        modifier = modifier
            // Telegram's buttons shrink while pressed and spring back: 2% with a tension of 1.2 for its large buttons, 10%
            // with 1.5 for its icon buttons (close, back, send, mute in its sheets and screens).
            .pressBounce(
                interactionSource,
                enabled = enabled && !loading,
                amount = if (iconOnly) BaseMotionSpecs.SmallPressShrink else BaseMotionSpecs.ButtonPressShrink,
                tension = if (iconOnly) BaseMotionSpecs.SmallPressTension else BaseMotionSpecs.ButtonPressTension,
            )
            .focusRing(interactionSource, shape)
            .then(if (backgroundSafe) Modifier.baseShadow(BaseElevation.ShallowBelow, shape) else Modifier)
            .clip(shape)
            .background(if (floating) c.backgroundPrimary else colors.fill)
            .then(
                when {
                    ringed -> Modifier.innerRings(shape, rings)
                    kind == ButtonKind.Outline && enabled ->
                        Modifier.border(if (selected) 2.dp else 1.dp, if (selected) c.borderSelected else c.borderOpaque, shape)
                    else -> Modifier
                },
            )
            .baseClickable(
                // A loading button stays enabled, so it keeps the keyboard focus and is not read as dimmed (Base 2.0).
                // Taps and the press layer wait until it has loaded.
                interactionSource, enabled, role, onClickLabel, inverse = colors.inverseOverlay, pressLayer = pressLayer && !loading,
                // Base tints the fill: the label and icons keep their color.
                underContent = true, onClick = { if (!loading) onClick() },
            )
            .semantics {
                // A checkbox says "checked" in place of "selected".
                if (role == Role.RadioButton || selected && role != Role.Checkbox) this.selected = selected
                if (loading) stateDescription = loadingText
            }
            .then(
                if (iconOnly) {
                    Modifier.trailingCenter().size(size.height * iconScale(LocalDensity.current.fontScale))
                } else {
                    Modifier.sizeIn(minWidth = size.minWidth, minHeight = size.height).padding(horizontal = size.horizontalPadding, vertical = BaseSizing.scale200)
                },
            ),
        propagateMinConstraints = true,
    ) {
        ProvideContentStyle(colors.content, size.textStyle) {
            Box(
                // Not drawn instead of transparent: screen readers skip transparent text, and the button would lose its name.
                modifier = Modifier.drawWithContent { if (!loading) drawContent() },
                contentAlignment = Alignment.Center,
                propagateMinConstraints = !iconOnly,
            ) { content() }
        }
        if (loading) {
            Box(Modifier.matchParentSize(), contentAlignment = Alignment.Center) {
                SpinnerRing(Modifier, size.artwork, size.artwork / 8, colors.spinner, colors.spinnerTrack)
            }
        }
    }
}

/** Centers [leading] and the label; pins [trailing] to the end when the button is wider than its content. */
@Composable
internal fun ButtonContent(
    size: ButtonSize,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?,
    label: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalIconSize provides size.artwork) {
        val gap = BaseSizing.scale300
        FillAwareLayout(gap = gap, trailing = trailing) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.CenterVertically) {
                leading?.invoke()
                Box(Modifier.weight(1f, fill = false)) { label() }
            }
        }
    }
}

/**
 * Places [center] and [trailing] next to each other, or, when the parent asks for a larger width, centers [center]
 * in the full width and moves [trailing] to the end.
 */
@Composable
private fun FillAwareLayout(gap: Dp, trailing: (@Composable () -> Unit)?, center: @Composable () -> Unit) {
    Layout(
        content = {
            Box { center() }
            if (trailing != null) Box { trailing() }
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val end = measurables.getOrNull(1)?.measure(loose)
        val reserved = if (end == null) 0 else end.width + gap.roundToPx()
        // In a scrolling row the width is unbounded, where the weighted label would shrink to nothing.
        val room = if (constraints.hasBoundedWidth) {
            (constraints.maxWidth - reserved).coerceAtLeast(0)
        } else {
            measurables[0].maxIntrinsicWidth(constraints.maxHeight)
        }
        val middle = measurables[0].measure(loose.copy(maxWidth = room))
        val natural = middle.width + reserved
        val width = constraints.constrainWidth(natural)
        val height = constraints.constrainHeight(maxOf(middle.height, end?.height ?: 0))
        val middleX = if (width <= natural) 0 else ((width - middle.width) / 2).coerceAtMost(width - reserved - middle.width)
        layout(width, height) {
            middle.placeRelative(middleX, (height - middle.height) / 2)
            end?.placeRelative(width - end.width, (height - end.height) / 2)
        }
    }
}
