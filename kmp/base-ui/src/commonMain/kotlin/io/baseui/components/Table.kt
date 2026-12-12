package io.baseui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Keyboard_arrow_down
import com.composables.icons.materialsymbols.rounded.Keyboard_arrow_up
import io.baseui.foundation.baseClickable
import io.baseui.foundation.roomyLines
import io.baseui.theme.BaseTheme
import io.baseui.theme.LocalTextStyle

/** Space around the content of [Table] cells. */
public enum class TableDensity(internal val padding: Dp) {
    Compact(12.dp),
    Standard(16.dp),
    Spacious(24.dp),
}

/** Type size in a [Table]. */
public enum class TableSize(internal val sortIcon: Dp, internal val sortGap: Dp) {
    XSmall(12.dp, 6.dp),
    Small(14.dp, 8.dp),
    Medium(16.dp, 8.dp),
}

/** Lines between the cells of a [Table]. */
public enum class TableDividers(internal val rows: Boolean, internal val columns: Boolean) {
    Rows(true, false),
    Columns(false, true),
    All(true, true),
    None(false, false),
}

/** Direction of the sorting in a [Table]. */
public enum class SortDirection {
    Ascending,
    Descending,
}

/**
 * A column of a [Table] with rows of type [T].
 *
 * @param weight share of the width left over after the [minWidth] of all columns.
 * @param alignment where the cells line up. Numbers belong at the end.
 * @param sortable makes the header tappable.
 * @param header shows in place of the [title], such as a checkbox for all rows.
 * @param cell content of a cell. Use [TableText] for text.
 */
@Immutable
public class TableColumn<T>(
    public val title: String,
    public val minWidth: Dp = 96.dp,
    public val weight: Float = 1f,
    public val alignment: Alignment.Horizontal = Alignment.Start,
    public val sortable: Boolean = false,
    public val header: (@Composable () -> Unit)? = null,
    public val cell: @Composable (T) -> Unit,
)

/**
 * Structured data in rows and columns. Scrolls sideways when the columns do not fit.
 *
 * All rows are laid out at once, so split long data with a [Pagination].
 *
 * @param sortedColumn index of the column that the rows are sorted by. Sort [rows] yourself in [onSort].
 * @param zebra shades every other row.
 * @param verticalAlignment where cells sit in a row that another cell makes taller.
 * @param flush drops the outer margins, to line up the cells with content around the table.
 */
@Composable
public fun <T> Table(
    columns: List<TableColumn<T>>,
    rows: List<T>,
    modifier: Modifier = Modifier,
    size: TableSize = TableSize.Small,
    density: TableDensity = TableDensity.Standard,
    dividers: TableDividers = TableDividers.Rows,
    showHeader: Boolean = true,
    zebra: Boolean = false,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    flush: Boolean = false,
    sortedColumn: Int? = null,
    sortDirection: SortDirection = SortDirection.Ascending,
    onSort: ((Int) -> Unit)? = null,
    onRowClick: ((T) -> Unit)? = null,
) {
    val c = BaseTheme.colors
    val type = BaseTheme.typography
    val strings = BaseTheme.strings
    val label = when (size) {
        TableSize.XSmall -> type.labelXSmall
        TableSize.Small -> type.labelSmall
        TableSize.Medium -> type.labelMedium
    }
    val paragraph = when (size) {
        TableSize.XSmall -> type.paragraphXSmall
        TableSize.Small -> type.paragraphSmall
        TableSize.Medium -> type.paragraphMedium
    }
    fun padding(index: Int) = PaddingValues(
        start = if (flush && index == 0) 0.dp else density.padding,
        top = density.padding,
        end = if (flush && index == columns.lastIndex) 0.dp else density.padding,
        bottom = density.padding,
    )
    BoxWithConstraints(modifier.fillMaxWidth()) {
        // Columns grow with the text, so that a word or amount is not broken. The table scrolls then.
        val grow = LocalDensity.current.fontScale.coerceAtLeast(1f)
        val spare = maxOf(0.dp, maxWidth - columns.fold(0.dp) { sum, column -> sum + column.minWidth * grow })
        val weights = columns.sumOf { it.weight.toDouble() }.toFloat()
        val widths = columns.map { it.minWidth * grow + if (weights == 0f) 0.dp else spare * (it.weight / weights) }

        val frame = if (dividers.columns) Modifier.border(1.dp, c.backgroundTertiary) else Modifier
        Column(Modifier.horizontalScroll(rememberScrollState()).then(frame)) {
            if (showHeader) {
                TableRow(widths, dividers, c.backgroundPrimary, Alignment.CenterVertically, drawBottom = dividers != TableDividers.None) { index ->
                    val column = columns[index]
                    val sort = sortDirection.takeIf { index == sortedColumn }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (column.sortable && onSort != null) {
                                    Modifier.baseClickable(null, role = Role.Button) { onSort(index) }.semantics {
                                        if (sort == SortDirection.Ascending) stateDescription = strings.sortedAscending
                                        if (sort == SortDirection.Descending) stateDescription = strings.sortedDescending
                                    }
                                } else {
                                    Modifier
                                },
                            )
                            .padding(padding(index)),
                        horizontalArrangement = Arrangement.spacedBy(size.sortGap, column.alignment),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (column.header != null) {
                            column.header.invoke()
                        } else {
                            Text(
                                text = column.title,
                                modifier = Modifier.weight(1f, fill = false).semantics { heading() },
                                color = c.contentPrimary,
                                style = label,
                                maxLines = roomyLines(),
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (sort != null) {
                            val icon = if (sort == SortDirection.Ascending) MaterialSymbols.Rounded.Keyboard_arrow_up else MaterialSymbols.Rounded.Keyboard_arrow_down
                            Icon(icon, contentDescription = null, size = size.sortIcon, tint = c.contentPrimary)
                        }
                    }
                }
            }
            rows.forEachIndexed { number, row ->
                TableRow(
                    widths = widths,
                    dividers = dividers,
                    fill = if (zebra && number % 2 == 0) c.backgroundSecondary else c.backgroundPrimary,
                    alignment = verticalAlignment,
                    drawBottom = dividers.rows,
                    onClick = onRowClick?.let { { it(row) } },
                ) { index ->
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(padding(index)),
                        contentAlignment = { width, space, direction -> IntOffset(columns[index].alignment.align(width.width, space.width, direction), 0) },
                    ) { ProvideContentStyle(c.contentPrimary, paragraph) { columns[index].cell(row) } }
                }
            }
        }
    }
}

/** Text in a [Table] cell. Set [numeric] for amounts, so that the digits line up. */
@Composable
public fun TableText(text: String, modifier: Modifier = Modifier, numeric: Boolean = false) {
    val style = LocalTextStyle.current
    val mono = BaseTheme.typography.monoParagraphSmall.fontFamily
    Text(text, modifier, style = if (numeric) style.copy(fontFamily = mono) else style)
}

@Composable
private fun TableRow(
    widths: List<Dp>,
    dividers: TableDividers,
    fill: Color,
    alignment: Alignment.Vertical,
    drawBottom: Boolean,
    onClick: (() -> Unit)? = null,
    cell: @Composable (Int) -> Unit,
) {
    // Darker than the usual line, which has the color of a shaded row.
    val color = BaseTheme.colors.backgroundTertiary
    Row(
        modifier = Modifier
            .background(fill)
            .then(if (onClick != null) Modifier.baseClickable(null, role = Role.Button, onClick = onClick) else Modifier)
            .drawBehind {
                val line = 1.dp.toPx()
                if (drawBottom) drawRect(color, Offset(0f, size.height - line), Size(size.width, line))
                if (dividers.columns) {
                    var x = 0f
                    widths.dropLast(1).forEach {
                        x += it.toPx()
                        val left = if (layoutDirection == LayoutDirection.Ltr) x - line else size.width - x
                        drawRect(color, Offset(left, 0f), Size(line, size.height))
                    }
                }
            },
        verticalAlignment = alignment,
    ) { widths.forEachIndexed { index, width -> Box(Modifier.width(width)) { cell(index) } } }
}
