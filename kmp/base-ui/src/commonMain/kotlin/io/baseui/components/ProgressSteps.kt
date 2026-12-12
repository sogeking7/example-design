package io.baseui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Check
import com.composables.icons.materialsymbols.roundedfilled.Warning
import io.baseui.foundation.baseClickable
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseTheme
import io.baseui.theme.orFade

/** Markers of [ProgressSteps]. */
public enum class ProgressStepsKind {
    /** Small dots, for statuses such as the progress of an order. */
    Dots,

    /** Circles with the number of the step, for tasks that people complete one after another. */
    Numbers,
}

/** Height of the rows of [ProgressSteps]. */
public enum class ProgressStepsSize {
    /** At least 64 high, with room for a second line. */
    Standard,

    /** At least 44 high, 48 when the steps take taps: one line, to fit a route or a short list on a screen. */
    Compact,
}

/**
 * One step of [ProgressSteps].
 *
 * @param description second line below the title.
 * @param error the step has a problem: a red circle with an alert triangle.
 * @param marker replaces the dot or number, at most 36 wide. Use it for the stops of a route, for example.
 * @param lineColor color of the line to the next step, when it does not follow the progress.
 * @param trailing artwork at the end of the row, such as a chevron.
 * @param content details below the title, e.g. text and a small button. Only the current step shows them.
 */
@Immutable
public class ProgressStep(
    public val title: String,
    public val description: String? = null,
    public val error: Boolean = false,
    public val lineColor: Color = Color.Unspecified,
    public val marker: (@Composable () -> Unit)? = null,
    public val trailing: (@Composable () -> Unit)? = null,
    public val content: (@Composable () -> Unit)? = null,
)

/**
 * Shows where someone is in a process of several steps.
 *
 * Screen readers say the title, the state and the position of each step: "Payment, Active, Step 2 of 3".
 *
 * @param current index of the step in progress. Earlier steps are complete. Pass `steps.size` when all are.
 * @param onStepClick lets people go to a step, for example back to a completed one.
 * @param size [ProgressStepsSize.Compact] makes the rows lower, for steps with a title only.
 */
@Composable
public fun ProgressSteps(
    steps: List<ProgressStep>,
    current: Int,
    modifier: Modifier = Modifier,
    kind: ProgressStepsKind = ProgressStepsKind.Dots,
    onStepClick: ((Int) -> Unit)? = null,
    size: ProgressStepsSize = ProgressStepsSize.Standard,
) {
    val rowHeight = when {
        size == ProgressStepsSize.Standard -> 64.dp
        // Figma's compact rows are 44, and 48 with a chevron. A row that takes taps keeps the touch target of 48.
        onStepClick != null -> 48.dp
        else -> 44.dp
    }
    Column(modifier.fillMaxWidth()) {
        steps.forEachIndexed { index, step -> StepRow(step, index, current, steps.size, kind, rowHeight, onStepClick) }
    }
}

@Composable
private fun StepRow(
    step: ProgressStep,
    index: Int,
    current: Int,
    count: Int,
    kind: ProgressStepsKind,
    rowHeight: Dp,
    onStepClick: ((Int) -> Unit)?,
) {
    val c = BaseTheme.colors
    val strings = BaseTheme.strings
    val complete = index < current
    val active = index == current
    val dots = kind == ProgressStepsKind.Dots
    val marker = if (!dots || step.marker != null || step.error) 36.dp else 14.dp
    val column = 64.dp
    val line = if (step.lineColor.isSpecified) step.lineColor else if (complete) c.borderSelected else c.borderOpaque
    var header by remember { mutableIntStateOf(0) }
    Column(
        Modifier.fillMaxWidth().drawBehind {
            if (index == count - 1) return@drawBehind
            // From below this marker to the top of the next one, whose row is at least rowHeight high.
            val start = (header + marker.toPx()) / 2
            val x = if (layoutDirection == LayoutDirection.Ltr) column.toPx() / 2 else size.width - column.toPx() / 2
            drawLine(line, Offset(x, start), Offset(x, size.height + (rowHeight - marker).toPx() / 2), 2.dp.toPx())
        },
    ) {
        CompositionLocalProvider(LocalLineGap provides 4.dp) {
            CellLayout(
                modifier = Modifier
                    // Base: steps take taps but "aren't actually buttons", so they get no Button role.
                    .then(if (onStepClick != null) Modifier.baseClickable(null) { onStepClick(index) } else Modifier)
                    .onSizeChanged { header = it.height }
                    .semantics(mergeDescendants = true) {
                        val state = if (step.error) strings.error else if (complete) strings.stepDone else if (active) strings.stepCurrent else strings.stepAhead
                        stateDescription = "$state, ${strings.stepOf(index + 1, count)}"
                    },
                minHeight = rowHeight,
                verticalPadding = 12.dp,
                divider = false,
                alignTop = false,
                leading = {
                    Box(Modifier.width(36.dp), Alignment.Center) { if (step.marker != null) step.marker.invoke() else Marker(step, dots, index, complete, active) }
                },
                trailing = step.trailing,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = step.title,
                        style = BaseTheme.typography.labelMedium,
                        color = if (active || complete && !dots) c.contentPrimary else if (complete) c.contentSecondary else c.contentTertiary,
                    )
                    if (step.description != null) Text(step.description, color = c.contentSecondary, style = BaseTheme.typography.paragraphSmall)
                }
            }
        }
        val content = step.content
        // Base's timing for a change of size: quintic ease in and out, 500 ms. A 100 ms fade with reduced motion.
        val resize = tween<IntSize>(BaseMotion.timing500, easing = BaseMotion.easeAccelerateDecelerate)
        AnimatedVisibility(
            visible = active && content != null,
            enter = expandVertically(resize, Alignment.Top).orFade(),
            exit = shrinkVertically(resize, Alignment.Top).orFade(),
        ) {
            Box(Modifier.padding(start = column, end = 16.dp, bottom = 6.dp)) { content?.invoke() }
        }
    }
}

@Composable
private fun Marker(step: ProgressStep, dots: Boolean, index: Int, complete: Boolean, active: Boolean) {
    val c = BaseTheme.colors
    if (dots && !step.error) {
        Canvas(Modifier.size(14.dp)) {
            if (active) {
                drawCircle(c.contentPrimary)
                drawCircle(c.contentInversePrimary, 2.dp.toPx())
            } else {
                // Base labels the dot of a step not started borderOpaque, "to match the path".
                drawCircle(if (complete) c.contentPrimary else c.borderOpaque, 5.dp.toPx())
            }
        }
        return
    }
    val strong = complete || active
    val fill = if (step.error) c.backgroundNegative else if (strong) c.backgroundInversePrimary else c.contentStateDisabled
    Box(Modifier.size(36.dp).background(fill, CircleShape), Alignment.Center) {
        if (step.error) {
            // Base's alert triangle. Its example draws it 14 wide, as a warning icon of 16 is.
            Icon(MaterialSymbols.RoundedFilled.Warning, contentDescription = null, size = 16.dp, tint = c.contentOnColor)
        } else if (complete) {
            Icon(MaterialSymbols.Rounded.Check, contentDescription = null, size = 20.dp, tint = c.contentInversePrimary)
        } else {
            Text("${index + 1}", color = if (active) c.contentInversePrimary else c.contentPrimary, style = BaseTheme.typography.labelMedium, maxLines = 1)
        }
    }
}
