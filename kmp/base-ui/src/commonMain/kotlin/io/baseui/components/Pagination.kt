package io.baseui.components

import io.baseui.foundation.withClickSound
import io.baseui.foundation.singleTouch
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Chevron_left
import com.composables.icons.materialsymbols.rounded.Chevron_right
import com.composables.icons.materialsymbols.rounded.Keyboard_arrow_down
import io.baseui.foundation.AnchoredPopup
import io.baseui.foundation.PopupSide
import io.baseui.foundation.baseClickable
import io.baseui.foundation.baseIndication
import io.baseui.foundation.collectIsShownPressedAsState
import io.baseui.foundation.focusRing
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme

/**
 * Size of a [Pagination] or [CompactPagination], as in Base's Figma file. The parts of each size are as high as a button of
 * the same size.
 */
public enum class PaginationSize(
    internal val cell: Dp,
    internal val square: Dp,
    internal val icon: Dp,
    internal val stepPadding: Dp,
    internal val stepMinWidth: Dp,
) {
    /** Squares and select of 36 in cells of 48 to touch, the default. */
    Small(48.dp, 36.dp, 16.dp, 12.dp, 80.dp),

    /** Squares, steps and select of 48. */
    Medium(48.dp, 48.dp, 20.dp, 16.dp, 72.dp),

    /** Squares, steps and select of 56. */
    Large(56.dp, 56.dp, 24.dp, 20.dp, 80.dp),
    ;

    /** Numbers, steps and the total. */
    internal val label: TextStyle
        @Composable @ReadOnlyComposable get() = with(BaseTheme.typography) {
            when (this@PaginationSize) {
                Small -> labelSmall
                Medium -> labelMedium
                Large -> labelLarge
            }
        }

    /** The page in the select. Figma writes it as a paragraph in the larger sizes. */
    internal val value: TextStyle
        @Composable @ReadOnlyComposable get() = with(BaseTheme.typography) {
            when (this@PaginationSize) {
                Small -> labelSmall
                Medium -> paragraphMedium
                Large -> paragraphLarge
            }
        }

    /** Figma rounds the steps of the medium size fully, those of the others by 8. */
    internal val stepShape: Shape
        get() = if (this == Medium) BaseRadius.pill else BaseRadius.medium

    /** Options of the list of pages: those of a field of the same size. */
    internal val list: FieldSize
        get() = when (this) {
            Small -> FieldSize.Small
            Medium -> FieldSize.Medium
            Large -> FieldSize.Large
        }
}

/**
 * Moves through the pages of a long list or table, with a number for each page. For ten pages and more, use a
 * [CompactPagination].
 *
 * It shows as many numbers as fit the width, from 5 on a phone to 9, and puts them in the middle.
 *
 * @param page the current page, starting at 1.
 * @param loading shows placeholders while the number of pages is unknown.
 * @param size Small by default: squares of 36 in cells of 48.
 */
@Composable
public fun Pagination(
    page: Int,
    pageCount: Int,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    size: PaginationSize = PaginationSize.Small,
    previousLabel: String = BaseTheme.strings.previousPage,
    nextLabel: String = BaseTheme.strings.nextPage,
    pageLabel: (Int) -> String = BaseTheme.strings.page,
) {
    val c = BaseTheme.colors
    BoxWithConstraints(modifier.fillMaxWidth(), Alignment.Center) {
        val room = (maxWidth / size.cell).toInt() - 2
        val siblings = if (room >= 9) 2 else if (room >= 7) 1 else 0
        if (loading) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PageArrow(MaterialSymbols.Rounded.Chevron_left, previousLabel, enabled, page > 1, size, Modifier) { onPageChange(page - 1) }
                PlaceholderGroup {
                    Row {
                        repeat(2 * siblings + 4) { Placeholder(Modifier.padding((size.cell - size.square) / 2).size(size.square), BaseRadius.medium) }
                    }
                }
            }
            return@BoxWithConstraints
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            // On the narrowest screens, the cells give up some of their width.
            val cell = Modifier.weight(1f, fill = false)
            PageArrow(MaterialSymbols.Rounded.Chevron_left, previousLabel, enabled, page > 1, size, cell) { onPageChange(page - 1) }
            visiblePages(page, pageCount, siblings).forEach { number ->
                if (number == null) {
                    Box(cell.size(size.cell).clearAndSetSemantics {}, Alignment.Center) {
                        Text("…", color = if (enabled) c.contentPrimary else c.contentStateDisabled, style = size.label)
                    }
                } else {
                    PageNumber(number, pageLabel(number), number == page, enabled, size, cell) { onPageChange(number) }
                }
            }
            PageArrow(MaterialSymbols.Rounded.Chevron_right, nextLabel, enabled, page < pageCount, size, cell) { onPageChange(page + 1) }
        }
    }
}

@Composable
private fun PageNumber(number: Int, label: String, active: Boolean, enabled: Boolean, size: PaginationSize, modifier: Modifier, onClick: () -> Unit) {
    val c = BaseTheme.colors
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsShownPressedAsState()
    val hovered by source.collectIsHoveredAsState()
    val fill = when {
        active -> if (enabled) c.backgroundInversePrimary else c.backgroundStateDisabled
        pressed || hovered -> c.backgroundTertiary
        else -> Color.Transparent
    }
    Box(
        modifier = modifier
            .size(size.cell)
            .singleTouch().clickable(source, null, enabled, role = Role.Button, onClick = withClickSound(onClick))
            .semantics {
                contentDescription = label
                if (active) selected = true
            }
            .padding(vertical = (size.cell - size.square) / 2)
            .widthIn(max = size.square)
            .fillMaxSize()
            .focusRing(source, BaseRadius.medium)
            .clip(BaseRadius.medium)
            .background(fill)
            .indication(source, baseIndication(active)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "$number",
            modifier = Modifier.clearAndSetSemantics {},
            color = if (!enabled) c.contentStateDisabled else if (active) c.contentInversePrimary else c.contentPrimary,
            style = size.label,
            maxLines = 1,
            softWrap = false,
        )
    }
}

/**
 * A [Pagination] for ten pages and more: a list to pick the page from, between a button to the page before and one to the
 * page after.
 *
 * @param previousText visible label of the first button. [previousLabel] is what screen readers say.
 * @param loading shows placeholders while the number of pages is unknown.
 * @param size Small by default: select and steps of 36 in a row of 48.
 */
@Composable
public fun CompactPagination(
    page: Int,
    pageCount: Int,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    size: PaginationSize = PaginationSize.Small,
    previousText: String = BaseTheme.strings.previous,
    nextText: String = BaseTheme.strings.next,
    previousLabel: String = BaseTheme.strings.previousPage,
    nextLabel: String = BaseTheme.strings.nextPage,
    pageLabel: (Int) -> String = BaseTheme.strings.page,
    ofText: String = BaseTheme.strings.ofPages(pageCount),
) {
    val c = BaseTheme.colors
    Box(modifier.fillMaxWidth(), Alignment.Center) {
        val ink = if (enabled) c.contentPrimary else c.contentStateDisabled
        if (loading) {
            CompactPaginationLoading(page, previousText, nextText, ofText, ink, size)
            return@Box
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Long words give way first, so that the arrows always stay.
            val step = Modifier.weight(1f, fill = false)
            PageStep(previousText, previousLabel, enabled, page > 1, forward = false, size, step) { onPageChange(page - 1) }
            Spacer(Modifier.width(12.dp))
            PageSelect(page, pageCount, enabled, ink, size, pageLabel, onPageChange)
            Spacer(Modifier.width(8.dp))
            Text(ofText, color = ink, style = size.label, maxLines = 1)
            Spacer(Modifier.width(12.dp))
            PageStep(nextText, nextLabel, enabled, page < pageCount, forward = true, size, step) { onPageChange(page + 1) }
        }
    }
}

/**
 * As in the picture of the site: a placeholder in the place of each part, as large as the part. The word of the next step
 * stays visible on its placeholder, without its chevron.
 */
@Composable
private fun CompactPaginationLoading(page: Int, previousText: String, nextText: String, ofText: String, ink: Color, size: PaginationSize) {
    PlaceholderGroup {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val step = Modifier.weight(1f, fill = false)
            // The small steps are 48 high to touch, their placeholders 36, as high as the select.
            val inset = (size.cell - size.square) / 2
            Box(step) {
                StepFace(previousText, forward = false, ink, size, Modifier.drawWithContent {})
                Placeholder(Modifier.matchParentSize().padding(vertical = inset), size.stepShape)
            }
            Spacer(Modifier.width(12.dp))
            Box {
                SelectFace(page, ink, size, Modifier.drawWithContent {})
                Placeholder(Modifier.matchParentSize(), BaseRadius.medium)
            }
            Spacer(Modifier.width(8.dp))
            Box {
                Text(ofText, Modifier.drawWithContent {}, ink, size.label, maxLines = 1)
                Placeholder(Modifier.matchParentSize(), RectangleShape)
            }
            Spacer(Modifier.width(12.dp))
            Box(step) {
                Placeholder(Modifier.matchParentSize().padding(vertical = inset), size.stepShape)
                StepFace(nextText, forward = true, ink, size, chevron = false)
            }
        }
    }
}

/** A select as high as the squares of the size, 36, 48 or 56, and as wide as its number. */
@Composable
private fun PageSelect(
    page: Int,
    pageCount: Int,
    enabled: Boolean,
    ink: Color,
    size: PaginationSize,
    pageLabel: (Int) -> String,
    onPageChange: (Int) -> Unit,
) {
    val c = BaseTheme.colors
    var open by remember { mutableStateOf(false) }
    val source = remember { MutableInteractionSource() }
    Box {
        SelectFace(
            page = page,
            ink = ink,
            size = size,
            modifier = Modifier
                .focusRing(source, BaseRadius.medium)
                .clip(BaseRadius.medium)
                .background(if (enabled) c.backgroundTertiary else c.backgroundStateDisabled)
                .then(if (open) Modifier.border(3.dp, c.borderSelected, BaseRadius.medium) else Modifier)
                .baseClickable(source, enabled, DropdownRole) { open = true }
                .clearAndSetSemantics { contentDescription = pageLabel(page) },
        )
        // Like the list of a Select: it touches the select and is as wide, with the options of a field of the same size.
        AnchoredPopup(
            visible = open,
            onDismissRequest = { open = false },
            side = PopupSide.Bottom,
            gap = 0.dp,
            shape = BaseRadius.large,
            elevation = BaseElevation.ShallowBelow,
            alignStart = true,
            matchAnchorWidth = true,
        ) {
            MenuEdges {
                val scope = remember(size) { MenuScope(size.list, fillPicked = true, dismiss = { open = false }) }
                LazyColumn(Modifier.heightIn(max = 280.dp), rememberLazyListState((page - 2).coerceAtLeast(0))) {
                    items(pageCount) { index -> scope.Item("${index + 1}", { onPageChange(index + 1) }, selected = index + 1 == page) }
                }
            }
        }
    }
}

/** The page number and the arrow of the select: at least as high as the squares of the size. */
@Composable
private fun SelectFace(page: Int, ink: Color, size: PaginationSize, modifier: Modifier) {
    Row(
        modifier = modifier.heightIn(min = size.square).padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("$page", color = ink, style = size.value, maxLines = 1)
        Icon(MaterialSymbols.Rounded.Keyboard_arrow_down, null, size = size.icon, tint = ink)
    }
}

/** A chevron with a word: 80 x 48 in the small size. Without a page to go to, only its space stays. */
@Composable
private fun PageStep(
    text: String,
    label: String,
    enabled: Boolean,
    shown: Boolean,
    forward: Boolean,
    size: PaginationSize,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val ink = if (enabled) BaseTheme.colors.contentPrimary else BaseTheme.colors.contentStateDisabled
    val source = remember { MutableInteractionSource() }
    StepFace(
        text = text,
        forward = forward,
        ink = ink,
        size = size,
        modifier = modifier.then(
            if (shown) {
                Modifier
                    .focusRing(source, size.stepShape)
                    .clip(size.stepShape)
                    .baseClickable(source, enabled, Role.Button, onClick = onClick)
                    .clearAndSetSemantics { contentDescription = label }
            } else {
                Modifier.drawWithContent {}.clearAndSetSemantics {}
            },
        ),
    )
}

/** The word and the chevron of a step. Without [chevron], its space stays. */
@Composable
private fun StepFace(text: String, forward: Boolean, ink: Color, size: PaginationSize, modifier: Modifier = Modifier, chevron: Boolean = true) {
    Row(
        modifier = modifier.heightIn(min = size.cell).widthIn(min = size.stepMinWidth).yieldingPadding(size.stepPadding, 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val arrow = if (chevron) Modifier else Modifier.drawWithContent {}
        if (!forward) Icon(MaterialSymbols.Rounded.Chevron_left, null, arrow, size = size.icon, tint = ink)
        Text(text, Modifier.weight(1f, fill = false), ink, size.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (forward) Icon(MaterialSymbols.Rounded.Chevron_right, null, arrow, size = size.icon, tint = ink)
    }
}

/**
 * Space of [preferred] at the start and the end that gives way down to [least] before the content has to shrink: the large
 * steps then keep their words on a phone, the library's own.
 */
private fun Modifier.yieldingPadding(preferred: Dp, least: Dp): Modifier = layout { measurable, constraints ->
    val most = preferred.roundToPx()
    val few = least.roundToPx()
    val inner = measurable.measure(
        constraints.copy(
            minWidth = (constraints.minWidth - 2 * most).coerceAtLeast(0),
            maxWidth = if (constraints.hasBoundedWidth) (constraints.maxWidth - 2 * few).coerceAtLeast(0) else Constraints.Infinity,
        ),
    )
    val width = constraints.constrainWidth(inner.width + 2 * most).coerceAtLeast(inner.width + 2 * few)
    layout(width, inner.height) { inner.placeRelative((width - inner.width) / 2, 0) }
}

/** Without a page to go to, only its space stays. */
@Composable
private fun PageArrow(icon: ImageVector, label: String, enabled: Boolean, shown: Boolean, size: PaginationSize, modifier: Modifier, onClick: () -> Unit) {
    if (!shown) return Spacer(modifier.size(size.cell))
    val ink = if (enabled) BaseTheme.colors.contentPrimary else BaseTheme.colors.contentStateDisabled
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(size.cell)
            .focusRing(source, BaseRadius.medium)
            .clip(BaseRadius.medium)
            .baseClickable(source, enabled, Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, size = size.icon, tint = ink) }
}

/** Page numbers to show, where null stands for a gap. A gap never hides just a single page. */
internal fun visiblePages(page: Int, count: Int, siblings: Int): List<Int?> {
    val window = 2 * siblings + 5
    if (count <= window) return (1..count).toList()
    val start = (page - siblings).coerceIn(1, count)
    val end = (page + siblings).coerceIn(1, count)
    return when {
        start <= 3 -> (1..window - 2).toList() + null + count
        end >= count - 2 -> listOf(1, null) + (count - window + 3..count)
        else -> listOf(1, null) + (start..end) + null + count
    }
}
