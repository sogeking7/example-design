package io.baseui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.baseui.foundation.baseClickable
import io.baseui.foundation.focusRing
import io.baseui.icons.BaseIcons
import io.baseui.icons.outlined.Keyboard_arrow_down
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import io.baseui.theme.linear
import io.baseui.theme.orFade

/**
 * A row that expands to show more content.
 *
 * Put related accordions in an [AccordionGroup] when they share one outlined box.
 *
 * @param expanded whether [content] shows.
 * @param onExpandedChange called when the person taps the row. Update [expanded] in response.
 * @param divider draws a line below, from edge to edge.
 * @param inset draws a rounded border around the accordion, instead of a list row.
 * @param trailing text or a badge before the chevron.
 * @param contentPadding space around [content]. Pass 0 for list items, which bring their own.
 * @param content one or more items below each other. They appear one after the other.
 */
@Composable
public fun Accordion(
    title: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    supporting: String? = null,
    size: ListItemSize = ListItemSize.Standard,
    enabled: Boolean = true,
    divider: Boolean = true,
    inset: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 16.dp),
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val colors = BaseTheme.colors
    val strings = BaseTheme.strings
    val source = remember { MutableInteractionSource() }
    val standard = size == ListItemSize.Standard
    val gap = if (standard) 2.dp else 0.dp
    val reduced = BaseTheme.reducedMotion
    val grouped = LocalGrouped.current
    val angle by animateFloatAsState(if (expanded) -180f else 0f, if (reduced) snap() else BaseMotionSpecs.chevronTurn())
    // Base 2.0: a container that opens goes from corners of 16 to 24.
    val corner by animateDpAsState(if (expanded) 24.dp else 16.dp, if (reduced) snap() else resize())
    Column(
        modifier
            .fillMaxWidth()
            .then(if (inset && !grouped) Modifier.insetOutline { corner } else Modifier),
    ) {
        Row(
            modifier = Modifier
                .focusRing(source, if (grouped) BaseRadius.radius16 else if (!inset) BaseRadius.none else if (expanded) BaseRadius.radius24 else BaseRadius.radius16)
                .baseClickable(source, enabled, Role.Button) { onExpandedChange(!expanded) }
                .spokenState { if (expanded) strings.expanded else strings.collapsed }
                .semantics {
                    if (enabled) {
                        if (expanded) {
                            collapse {
                                onExpandedChange(false)
                                true
                            }
                        } else {
                            expand {
                                onExpandedChange(true)
                                true
                            }
                        }
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f)) {
                CellLayout(
                    modifier = Modifier,
                    minHeight = if (standard) 64.dp else 48.dp,
                    verticalPadding = if (standard) 16.dp else 12.dp,
                    divider = false,
                    alignTop = false,
                    leading = leading?.let { { DimmedWhen(!enabled, it) } },
                    trailing = trailing?.let { { CompositionLocalProvider(LocalLineGap provides gap) { DimmedWhen(!enabled, it) } } },
                    support = supporting?.let { { CellSupport(it, gap, enabled) } },
                    trailingEdge = 0.dp,
                ) { CellText(title, description, gap, enabled) }
            }
            Box(Modifier.width(64.dp), Alignment.Center) {
                Icon(
                    imageVector = BaseIcons.Outlined.Keyboard_arrow_down,
                    contentDescription = null,
                    modifier = Modifier.graphicsLayer { rotationZ = angle },
                    size = 24.dp,
                    tint = if (enabled) colors.contentTertiary else colors.contentStateDisabled,
                )
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(resize(), Alignment.Top).orFade(),
            exit = shrinkVertically(resize(), Alignment.Top).orFade(),
        ) {
            val time by transition.animateFloat({
                if (targetState == EnterExitState.Visible && !reduced) linear(BaseMotionSpecs.RevealMillis) else snap()
            }) { if (it == EnterExitState.PreEnter) 0f else BaseMotionSpecs.RevealMillis.toFloat() }
            CompositionLocalProvider(LocalGrouped provides false) { AccordionContent({ time }, Modifier.padding(contentPadding), content) }
        }
        if (divider && !inset && !grouped) Divider()
    }
}

private val LocalGrouped = compositionLocalOf { false }

/** Clips to round corners and draws the outline inside them. [corner] is read while drawing, so that it can move without recomposing. */
@Composable
private fun Modifier.insetOutline(corner: () -> Dp): Modifier {
    val color = BaseTheme.colors.borderOpaque
    return graphicsLayer {
        clip = true
        shape = RoundedCornerShape(corner())
    }.drawWithContent {
        drawContent()
        val line = 2.dp.toPx()
        drawRoundRect(
            color, Offset(line / 2, line / 2), Size(size.width - line, size.height - line),
            CornerRadius(corner().toPx() - line / 2), Stroke(line),
        )
    }
}

/**
 * One rounded box around related accordions, with lines between them.
 *
 * @param content the [Accordion]s, below each other.
 */
@Composable
public fun AccordionGroup(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val line = BaseTheme.colors.borderOpaque
    var edges by remember { mutableStateOf(emptyList<Int>()) }
    Layout(
        content = { CompositionLocalProvider(LocalGrouped provides true, content = content) },
        modifier = modifier
            .fillMaxWidth()
            .insetOutline { 16.dp }
            .drawWithContent {
                drawContent()
                edges.forEach { drawRect(line, Offset(0f, it.toFloat()), Size(size.width, 1.dp.toPx())) }
            },
    ) { measurables, constraints ->
        val thickness = 1.dp.roundToPx()
        val placeables = measurables.map { it.measure(constraints.copy(minHeight = 0)) }
        val tops = placeables.runningFold(0) { y, placeable -> y + placeable.height + thickness }
        layout(constraints.maxWidth, (tops.last() - thickness).coerceAtLeast(0)) {
            edges = tops.drop(1).dropLast(1).map { it - thickness }
            placeables.forEachIndexed { index, placeable -> placeable.placeRelative(0, tops[index]) }
        }
    }
}

private fun <T> resize() = BaseMotionSpecs.revealResize<T>()

/** Stacks the items. They fade in together while the accordion opens, as Telegram's rows come in: 350, ease out quint. */
@Composable
private fun AccordionContent(time: () -> Float, modifier: Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier.fillMaxWidth()) { measurables, constraints ->
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        layout(constraints.maxWidth, placeables.sumOf { it.height }) {
            var y = 0
            placeables.forEachIndexed { index, placeable ->
                placeable.placeRelativeWithLayer(0, y) {
                    alpha = BaseMotionSpecs.RevealEasing.transform((time() / BaseMotionSpecs.RevealMillis).coerceIn(0f, 1f))
                }
                y += placeable.height
            }
        }
    }
}
