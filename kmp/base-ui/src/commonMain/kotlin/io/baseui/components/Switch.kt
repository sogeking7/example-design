package io.baseui.components

import io.baseui.theme.BaseLightPrimitives
import io.baseui.foundation.rememberClickSound
import io.baseui.foundation.singleTouch
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.baseui.foundation.LocalStateSpoken
import io.baseui.foundation.focusRing
import io.baseui.foundation.isApplePlatform
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import io.baseui.theme.cachedDropShadow

/** What browsers call `ease`. */

/** The two looks of a [Switch]. Every platform gets its own unless you choose one. */
public enum class SwitchStyle(internal val track: DpSize, internal val knob: Dp, internal val overhang: Dp) {
    /** A wide track of 52 x 32 around the knob. */
    Ios(DpSize(52.dp, 32.dp), 28.dp, (-2).dp),

    /** A thin track of 34 x 14 with a knob that is higher than it. */
    Android(DpSize(34.dp, 14.dp), 20.dp, 3.dp),
}

/**
 * Turns one setting on or off with immediate effect. For choices that a button confirms later, use a [Checkbox].
 *
 * @param onCheckedChange called on tap. Pass null when a parent, such as a [ListItem], handles the tap.
 * @param label text before the switch. The row then fills the width it gets and the switch sits at its end, as in
 *   Base's pictures.
 * @param style the look. Follows the platform by default.
 */
@Composable
public fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    style: SwitchStyle = if (isApplePlatform) SwitchStyle.Ios else SwitchStyle.Android,
) {
    val clickSound = rememberClickSound()
    val c = BaseTheme.colors
    val strings = BaseTheme.strings
    val source = remember { MutableInteractionSource() }
    val wide = style == SwitchStyle.Ios
    val position by animateFloatAsState(if (checked) 1f else 0f, BaseMotionSpecs.orSnap(BaseTheme.reducedMotion, BaseMotionSpecs.switchToggle()))
    val track by animateColorAsState(
        if (!enabled) c.backgroundStateDisabled else if (checked && wide) c.backgroundInversePrimary else c.backgroundTertiary,
        BaseMotionSpecs.orSnap(BaseTheme.reducedMotion, BaseMotionSpecs.switchToggle()),
    )
    val knob by animateColorAsState(
        if (!enabled) c.contentStateDisabled else if (checked && !wide) c.contentPrimary else c.contentInversePrimary,
        BaseMotionSpecs.orSnap(BaseTheme.reducedMotion, BaseMotionSpecs.switchToggle()),
    )
    val silent = onCheckedChange == null && LocalStateSpoken.current
    SelectionControl(
        modifier = if (silent) modifier else modifier
            .then(
                if (onCheckedChange != null) {
                    Modifier.singleTouch().toggleable(checked, source, null, enabled, Role.Switch) { clickSound(); onCheckedChange(it) }
                } else {
                    Modifier.semantics {
                        toggleableState = ToggleableState(checked)
                        role = Role.Switch
                    }
                },
            )
            .spokenState { if (checked) strings.on else strings.off },
        label = label,
        enabled = enabled,
        error = false,
        height = maxOf(style.track.height, style.knob),
        focusRing = { focusRing(source, if (label == null) CircleShape else BaseRadius.none) },
        controlAtEnd = true,
    ) {
        val width = style.track.width + (style.overhang * 2).coerceAtLeast(0.dp)
        Box(Modifier.size(width, maxOf(style.track.height, style.knob)), Alignment.CenterStart) {
            // Colors are read while drawing: their fade redraws the switch and does not recompose it.
            Spacer(Modifier.align(Alignment.Center).size(style.track).drawBehind { drawRoundRect(track, cornerRadius = CornerRadius(size.height / 2)) })
            val inset = (-style.overhang).coerceAtLeast(0.dp)
            val shadow = if (!enabled) Modifier else if (!wide) Modifier.flatKnobShadow() else if (checked) Modifier else Modifier.knobShadow()
            Spacer(
                Modifier
                    .offset { IntOffset((inset + (width - style.knob - inset * 2) * position).roundToPx(), 0) }
                    .size(style.knob)
                    .then(shadow)
                    .drawBehind { drawCircle(knob) },
            )
        }
    }
}

private fun Modifier.flatKnobShadow(): Modifier =
    cachedDropShadow(CircleShape, Shadow(4.dp, BaseLightPrimitives.black, offset = DpOffset(0.dp, 1.dp), alpha = 0.16f))
