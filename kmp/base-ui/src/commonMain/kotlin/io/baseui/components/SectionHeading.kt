package io.baseui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme

/**
 * The title of a section, with an optional second line and one action or note at the end.
 *
 * Screen readers announce both lines as one heading.
 *
 * @param trailing a small secondary [Button] or an [IconButton]. Its center lines up with [text].
 * @param trailingText a short note in place of a button. It takes at most 30% of the width.
 * @param trailingDescription second line of the note, next to [description].
 * @param maxLines lines of [text] before it is cut. The same goes for [descriptionMaxLines].
 * @param style of [text]. Use a smaller one for long lists of similar groups.
 * @param loading shows placeholders in place of the texts, and a round one of the size of [trailing]. Screen readers say
 *   "Loading" and reach no button.
 */
@Composable
public fun SectionHeading(
    text: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    trailingText: String? = null,
    trailingDescription: String? = null,
    maxLines: Int = Int.MAX_VALUE,
    descriptionMaxLines: Int = Int.MAX_VALUE,
    style: TextStyle = BaseTheme.typography.headingSmall,
    color: Color = BaseTheme.colors.contentPrimary,
    loading: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = BaseTheme.colors
    val type = BaseTheme.typography
    val loadingText = BaseTheme.strings.loading
    Layout(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = if (description == null) 24.dp else 16.dp, end = 16.dp, bottom = 8.dp)
            .then(
                if (loading) {
                    Modifier.clearAndSetSemantics {
                        heading()
                        contentDescription = loadingText
                    }
                } else {
                    Modifier.semantics(mergeDescendants = true) { heading() }
                },
            ),
        content = if (loading) {
            { LoadingHeading(style, description != null, trailingText != null, trailingDescription != null, trailing) }
        } else {
            {
                Text(text, style = style, color = color, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
                Box {
                    if (description != null) {
                        Text(description, style = type.paragraphLarge, color = colors.contentPrimary, maxLines = descriptionMaxLines, overflow = TextOverflow.Ellipsis)
                    }
                }
                Box { trailing?.invoke() }
                Box {
                    if (trailingText != null) Text(trailingText, style = type.labelLarge, color = colors.contentPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Box {
                    if (trailingDescription != null) {
                        Text(trailingDescription, style = type.paragraphMedium, color = colors.contentPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        },
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        // The end gets 30%, or more when the heading leaves it.
        val wanted = maxOf(measurables[0].maxIntrinsicWidth(Constraints.Infinity), measurables[1].maxIntrinsicWidth(Constraints.Infinity))
        val third = loose.copy(maxWidth = maxOf(constraints.maxWidth * 3 / 10, constraints.maxWidth - wanted - 16.dp.roundToPx()))
        val end = measurables[2].measure(loose)
        val endText = measurables[3].measure(third)
        val endNote = measurables[4].measure(third)
        val endWidth = maxOf(end.width, endText.width, endNote.width)
        val reserved = if (endWidth == 0) 0 else endWidth + 16.dp.roundToPx()
        val left = Constraints(maxWidth = (constraints.maxWidth - reserved).coerceAtLeast(0))
        val title = measurables[0].measure(left)
        val note = measurables[1].measure(left)
        // A button may reach 8 into the space above and below, so that the heading stays where it is without one.
        val over = (end.height - title.height) / 2
        val titleY = (over - 8.dp.roundToPx()).coerceAtLeast(0)
        val noteY = titleY + title.height
        layout(constraints.maxWidth, noteY + maxOf(note.height, endNote.height, titleY)) {
            title.placeRelative(0, titleY)
            note.placeRelative(0, noteY)
            end.placeRelative(constraints.maxWidth - end.width, titleY - over)
            endText.placeRelative(constraints.maxWidth - endText.width, noteY - endText.height)
            endNote.placeRelative(constraints.maxWidth - endNote.width, noteY)
        }
    }
}

/**
 * The five parts of a loading [SectionHeading], as Figma's List heading draws them: blocks with corners of 8, each as high
 * as its font and centered on its line. The heading is 152 wide, the sub heading 216, the trailing label 64 and the trailing
 * paragraph 44. The label ends level with the heading and the paragraph with the sub heading. A button becomes a round
 * block of its own size, the library's own: Figma draws no loading heading with a button.
 */
@Composable
private fun LoadingHeading(style: TextStyle, description: Boolean, trailingText: Boolean, trailingDescription: Boolean, trailing: (@Composable () -> Unit)?) {
    val type = BaseTheme.typography
    val density = LocalDensity.current
    // A style of your own may leave the sizes out: then the block takes 16 on a line of 24.
    fun TextStyle.line(): Pair<Dp, Dp> = with(density) {
        val font = if (fontSize.isSpecified) fontSize.toDp() else 16.dp
        (if (lineHeight.isSpecified) lineHeight.toDp() else font * 1.5f) to font
    }
    val (titleLine, titleFont) = style.line()
    val (noteLine, noteFont) = type.paragraphLarge.line()
    LineBlock(titleLine, titleFont, 152.dp)
    Box { if (description) LineBlock(noteLine, noteFont, 216.dp) }
    Box { if (trailing != null) PlaceholderInPlaceOf(BaseRadius.pill, trailing) }
    Box {
        if (trailingText) {
            val font = with(density) { type.labelLarge.fontSize.toDp() }
            Placeholder(Modifier.padding(bottom = (titleLine - titleFont) / 2).size(64.dp, font), BaseRadius.radius8)
        }
    }
    Box {
        if (trailingDescription) {
            val font = with(density) { type.paragraphMedium.fontSize.toDp() }
            Placeholder(Modifier.padding(top = (noteLine - noteFont) / 2 + noteFont - font).size(44.dp, font), BaseRadius.radius8)
        }
    }
}

@Composable
private fun LineBlock(line: Dp, font: Dp, width: Dp) {
    Box(Modifier.height(line), contentAlignment = Alignment.CenterStart) { Placeholder(Modifier.size(width, font), BaseRadius.radius8) }
}
