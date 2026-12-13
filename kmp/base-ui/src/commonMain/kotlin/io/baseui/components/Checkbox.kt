package io.baseui.components

import io.baseui.foundation.rememberClickSound
import io.baseui.foundation.singleTouch
import androidx.compose.ui.graphics.lerp
import io.baseui.theme.BaseMotionSpecs
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Check
import com.composables.icons.materialsymbols.rounded.Remove
import io.baseui.foundation.LocalStateSpoken
import io.baseui.foundation.baseIndication
import io.baseui.foundation.focusRing
import io.baseui.foundation.isApplePlatform
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlin.math.min

/**
 * Lets people pick any number of options, or agree to something.
 *
 * @param onCheckedChange called on tap. Pass null when a parent, such as a [ListItem], handles the tap.
 * @param label text next to the box. Tapping it toggles the box too.
 * @param error marks a choice that is required but missing.
 * @param preselected shows the checkmark without a box, for an option that people chose in an earlier session.
 */
@Composable
public fun Checkbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    error: Boolean = false,
    preselected: Boolean = false,
) {
    TriStateBox(ToggleableState(checked), onCheckedChange?.let { { it(!checked) } }, modifier, label, enabled, error, preselected)
}

/** A [Checkbox] with a third, indeterminate state, for a parent whose children are only partly checked. */
@Composable
public fun TriStateCheckbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    error: Boolean = false,
) {
    TriStateBox(state, onClick, modifier, label, enabled, error, preselected = false)
}

@Composable
private fun TriStateBox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier,
    label: String?,
    enabled: Boolean,
    error: Boolean,
    preselected: Boolean,
) {
    val clickSound = rememberClickSound()
    val c = BaseTheme.colors
    val strings = BaseTheme.strings
    val source = remember { MutableInteractionSource() }
    val on = state != ToggleableState.Off
    val bare = preselected && state == ToggleableState.On
    val strong = if (!enabled) c.contentStateDisabled else if (error) c.contentNegative else c.contentPrimary
    // Telegram's square checkbox: in the first half of 300 the color moves to the fill while the inside closes to the
    // center, in the second half the mark grows out of its corner. Clearing runs it backward. The owner's decision of
    // 2026-12-13; Base gives no motion.
    val progress by animateFloatAsState(
        if (on) 1f else 0f,
        BaseMotionSpecs.orSnap(BaseTheme.reducedMotion, BaseMotionSpecs.checkToggle()),
        label = "check",
    )
    val fill = if (bare) Color.Transparent else strong
    val border = if (!enabled) c.contentStateDisabled else if (error) c.contentNegative else c.contentTertiary
    val silent = onClick == null && LocalStateSpoken.current
    SelectionControl(
        modifier = if (silent) modifier else modifier
            .then(
                if (onClick != null) {
                    Modifier.singleTouch().triStateToggleable(state, source, null, enabled, Role.Checkbox) { clickSound(); onClick() }
                } else {
                    Modifier.semantics {
                        toggleableState = state
                        role = Role.Checkbox
                    }
                },
            )
            .spokenState {
                when (state) {
                    ToggleableState.On -> strings.checked
                    ToggleableState.Off -> strings.unchecked
                    ToggleableState.Indeterminate -> strings.mixed
                }
            },
        label = label,
        enabled = enabled,
        error = error,
        height = 24.dp,
        // Square, as in Base's picture of the focused state.
        focusRing = { focusRing(source, BaseRadius.none) },
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .then(if (on) Modifier else Modifier.indication(source, baseIndication()))
                .padding(2.dp)
                .then(if (on) Modifier.indication(source, baseIndication(inverse = true)) else Modifier)
                .drawBehind {
                    val line = 3.dp.toPx()
                    val closed = (progress / 0.5f).coerceAtMost(1f)
                    // Draws in by up to 1 halfway, then back.
                    val bounce = CheckBounce.toPx() * (if (progress <= 0.5f) closed else 2f - progress / 0.5f)
                    if (fill == Color.Transparent) {
                        // A preselected check stands alone, without a box.
                        if (!on) drawRect(border, Offset(line / 2, line / 2), Size(size.width - line, size.height - line), style = Stroke(line))
                    } else {
                        val color = if (closed < 1f) lerp(border, fill, closed) else fill
                        val box = size.width - 2 * bounce
                        // The inside not yet filled, a square that closes to the center from the inner edge of the line.
                        val hole = if (closed < 1f) (box - 2 * line) * (1f - closed) else 0f
                        val corner = (size.width - hole) / 2
                        drawPath(
                            Path().apply {
                                fillType = PathFillType.EvenOdd
                                addRect(Rect(Offset(bounce, bounce), Size(box, box)))
                                if (hole > 0f) addRect(Rect(Offset(corner, corner), Size(hole, hole)))
                            },
                            color,
                        )
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            val vertex = if (state == ToggleableState.Indeterminate) Offset(0.5f, 0.5f) else MarkCorner
            val drawn = Modifier.drawWithContent {
                // The mark grows out of its corner: a clip that opens from there to every side.
                val shown = ((progress - 0.5f) / 0.5f).coerceIn(0f, 1f)
                if (shown > 0f) {
                    val x = size.width * vertex.x
                    val y = size.height * vertex.y
                    clipRect(x - x * shown, y - y * shown, x + (size.width - x) * shown, y + (size.height - y) * shown) {
                        this@drawWithContent.drawContent()
                    }
                }
            }
            if (bare) {
                // Base draws the preselected check (`checkmark_small`) larger than the one in a box: it fills the icon area of 24.
                Icon(MaterialSymbols.Rounded.Check, null, Modifier.requiredSize(24.dp).then(drawn), size = 24.dp, tint = strong)
            } else if (progress > 0.5f) {
                val mark = if (state == ToggleableState.Indeterminate) MaterialSymbols.Rounded.Remove else MaterialSymbols.Rounded.Check
                Icon(mark, contentDescription = null, modifier = drawn, size = 20.dp, tint = c.contentInversePrimary)
            }
        }
    }
}

/** Where the two strokes of the check mark meet, as a share of the icon: low, left of the middle. */
private val MarkCorner = Offset(0.39f, 0.72f)

private val CheckBounce = BaseMotionSpecs.CheckBounce

/** Says the state of a control on iOS, where Compose only knows "selected". Android has translated words for it. */
internal fun Modifier.spokenState(words: () -> String): Modifier =
    if (isApplePlatform) semantics { stateDescription = words() } else this

/**
 * A [control] with an optional label on its end. Both line up on the first line of the label.
 *
 * With [controlAtEnd] the label comes first and fills the width, so the control sits at the end edge, as on Base's switches.
 */
@Composable
internal fun SelectionControl(
    modifier: Modifier,
    label: String?,
    enabled: Boolean,
    error: Boolean,
    height: Dp,
    focusRing: @Composable Modifier.() -> Modifier,
    gap: Dp = 16.dp,
    controlAtEnd: Boolean = false,
    control: @Composable () -> Unit,
) {
    if (label == null) {
        Box(modifier.focusRing()) { control() }
        return
    }
    val c = BaseTheme.colors
    val style = BaseTheme.typography.labelLarge
    val line = with(LocalDensity.current) { style.lineHeight.toDp() }
    val first = maxOf(line, height)
    Row(
        modifier = modifier.heightIn(min = 48.dp).padding(vertical = (48.dp - first).coerceAtLeast(0.dp) / 2).focusRing(),
        horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
        if (!controlAtEnd) Box(Modifier.height(first), Alignment.Center) { control() }
        Text(
            text = label,
            modifier = Modifier.padding(top = (first - line) / 2).weight(1f, fill = controlAtEnd),
            color = if (!enabled) c.contentStateDisabled else if (error) c.contentNegative else c.contentPrimary,
            style = style,
        )
        if (controlAtEnd) Box(Modifier.height(first), Alignment.Center) { control() }
    }
}
