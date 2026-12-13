package io.baseui.components

import io.baseui.theme.telegramPalette
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.State
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.PressInteraction
import io.baseui.foundation.rowIndication
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import io.baseui.theme.BaseMotionSpecs
import io.baseui.foundation.RollingText
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.Spacer
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.HorizontalAlignmentLine
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Chevron_right
import io.baseui.foundation.LocalEnabled
import io.baseui.foundation.LocalStateSpoken
import io.baseui.foundation.baseClickable
import io.baseui.foundation.focusRing
import io.baseui.foundation.isApplePlatform
import io.baseui.foundation.trailingCenter
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import io.baseui.theme.LocalContentColor

/** Vertical rhythm of a [ListItem] or [Accordion]. */
public enum class ListItemSize {
    /** At least 64 high. Supports all artwork sizes. */
    Standard,

    /**
     * At least 48 high, to fit more rows on a screen. A list item takes small, medium and large artwork, an accordion only
     * small and medium.
     */
    Compact,
}

/**
 * One row of a list: a label with optional supporting lines, artwork and a control.
 *
 * Artwork up to 36 wide is centered in a column of 64, so that icons of all sizes line up with the back button of the
 * header. Larger artwork gets 16 on both sides. The same goes for the trailing side, where the last button of several
 * is centered in the column.
 *
 * ```
 * ListItem("Home", description = "1455 Market St", leading = { Icon(home, null) }, onClick = ::open, trailing = { ListItemChevron() })
 * ```
 *
 * @param description first supporting line.
 * @param supporting second supporting line. Next to a [ListItemTrailingText] it has a row of its own.
 * @param leading an [Icon], [Avatar] or other artwork. Add [io.baseui.foundation.dimWhenDisabled] to pictures.
 * @param trailing a control, badge, button, [ListItemTrailingText] or [ListItemChevron].
 * @param onClick action of the whole row.
 * @param divider draws a line below, aligned with the text. Leave it out on the last item.
 * @param alignArtworkTop aligns the artwork with the label instead of the center. Use it for long content.
 * @param inset draws a rounded outline around the row, 16 from the edges of the screen. For options to pick from.
 * @param selected the row is the current choice, shown by an outline. Put a decorative [Radio] or [Checkbox] in [trailing].
 * @param maxLines lines of the label before it is cut. The same goes for [descriptionMaxLines] and [supportingMaxLines].
 * @param onLongClick what a long press does, as Telegram's rows (a menu of the chat, a selection): the phone gives the
 *   long-press tick, and no tap follows. Screen readers offer it as the long-press action.
 * @param checked puts the row in selection, as Telegram's chats after a long press: a round check grows on the corner of
 *   the leading artwork when true (or at the start of a row without one, empty when false). Null outside selection.
 * @param highlighted true to flash the row's press for 700, as Telegram shows a row that a search or a link led to.
 *   Set it when the row comes into view; it flashes each time it turns true.
 * @param onDoubleClick what a double tap does. A single tap then waits until a second one can no longer come.
 * @param swipeAction what a swipe toward the start does, as on a chat in Telegram. See [ListItemSwipeAction].
 * @param loading shows placeholders while the content loads: a square block of the size of the artwork, and a block for
 *   each line of text and of a [ListItemTrailingText]. Other trailing content is hidden. The row takes no taps then, and
 *   screen readers say "Loading".
 */
@Composable
public fun ListItem(
    text: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    supporting: String? = null,
    size: ListItemSize = ListItemSize.Standard,
    enabled: Boolean = true,
    divider: Boolean = false,
    alignArtworkTop: Boolean = false,
    inset: Boolean = false,
    selected: Boolean? = null,
    maxLines: Int = Int.MAX_VALUE,
    descriptionMaxLines: Int = Int.MAX_VALUE,
    supportingMaxLines: Int = Int.MAX_VALUE,
    loading: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    swipeAction: ListItemSwipeAction? = null,
    onLongClick: (() -> Unit)? = null,
    onDoubleClick: (() -> Unit)? = null,
    highlighted: Boolean = false,
    checked: Boolean? = null,
    onClick: (() -> Unit)? = null,
) {
    val gap = if (size == ListItemSize.Standard) 4.dp else 0.dp
    if (loading) {
        val lines = 1 + (if (description != null) 1 else 0) + (if (supporting != null) 1 else 0)
        ListItemRow(
            modifier = modifier,
            size = size,
            enabled = enabled,
            divider = divider,
            alignArtworkTop = alignArtworkTop,
            inset = inset,
            selected = selected,
            leading = leading?.let { { PlaceholderInPlaceOf(BaseRadius.none, it) } },
            trailing = trailing?.let { { OnlyLoadingBlocks(it) } },
            onClick = null,
            support = null,
            loading = true,
        ) { LoadingLines(lines, size == ListItemSize.Standard) }
        return
    }
    ListItemRow(
        modifier = modifier,
        size = size,
        enabled = enabled,
        divider = divider,
        alignArtworkTop = alignArtworkTop,
        inset = inset,
        selected = selected,
        leading = leading,
        trailing = trailing,
        onClick = onClick,
        swipeAction = swipeAction,
        onLongClick = onLongClick,
        onDoubleClick = onDoubleClick,
        highlighted = highlighted,
        checked = checked,
        support = supporting?.let { { CellSupport(it, gap, enabled, supportingMaxLines) } },
    ) { CellText(text, description, gap, enabled, maxLines, descriptionMaxLines) }
}

/** A list item with custom [content] in place of the text lines. */
@Composable
public fun ListItem(
    modifier: Modifier = Modifier,
    size: ListItemSize = ListItemSize.Standard,
    enabled: Boolean = true,
    divider: Boolean = false,
    alignArtworkTop: Boolean = false,
    inset: Boolean = false,
    selected: Boolean? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    swipeAction: ListItemSwipeAction? = null,
    onLongClick: (() -> Unit)? = null,
    onDoubleClick: (() -> Unit)? = null,
    highlighted: Boolean = false,
    checked: Boolean? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    ListItemRow(
        modifier, size, enabled, divider, alignArtworkTop, inset, selected, leading, trailing, onClick, null,
        swipeAction = swipeAction, onLongClick = onLongClick, onDoubleClick = onDoubleClick, highlighted = highlighted, checked = checked,
        content = content,
    )
}

@Composable
private fun ListItemRow(
    modifier: Modifier,
    size: ListItemSize,
    enabled: Boolean,
    divider: Boolean,
    alignArtworkTop: Boolean,
    inset: Boolean,
    selected: Boolean?,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?,
    onClick: (() -> Unit)?,
    support: (@Composable () -> Unit)?,
    loading: Boolean = false,
    swipeAction: ListItemSwipeAction? = null,
    onLongClick: (() -> Unit)? = null,
    onDoubleClick: (() -> Unit)? = null,
    highlighted: Boolean = false,
    checked: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val c = BaseTheme.colors
    val loadingText = BaseTheme.strings.loading
    val source = remember { MutableInteractionSource() }
    val scope = rememberCoroutineScope()
    val currentClick by rememberUpdatedState(onClick)
    // Telegram's rows can be long pressed or double tapped without a tap action, as a row that only opens a menu.
    val tappable = onClick != null || onLongClick != null || onDoubleClick != null
    // Telegram's rows that are turned off keep their colors at half strength, and fade to it and back in 300.
    val fade = animateFloatAsState(
        if (enabled) 1f else 0.5f,
        if (BaseTheme.reducedMotion) snap() else BaseMotionSpecs.rowEnable(),
        label = "enabled",
    )
    // Telegram's highlightRow: a row the screen points at (found by a search, opened from a link) shows its press for
    // 700, then lets it fade as after a touch.
    var flashSize by remember { mutableStateOf(Size.Zero) }
    LaunchedEffect(highlighted) {
        if (!highlighted) return@LaunchedEffect
        val press = PressInteraction.Press(Offset(flashSize.width / 2, flashSize.height / 2))
        source.emit(press)
        try {
            delay(BaseMotionSpecs.RowHighlightMillis)
        } finally {
            source.tryEmit(PressInteraction.Release(press))
        }
    }
    val standard = size == ListItemSize.Standard
    val shape = if (inset) BaseRadius.large else BaseRadius.none
    val outline = when {
        selected == true -> BorderStroke(3.dp, if (enabled) c.borderSelected else c.borderStateDisabled)
        inset -> BorderStroke(2.dp, if (enabled) c.borderOpaque else c.borderStateDisabled)
        else -> null
    }
    // VoiceOver calls the row a button. TalkBack already says "double tap to activate", as for any row of a list.
    val role = if (selected == null && isApplePlatform) Role.Button else null
    CompositionLocalProvider(
        LocalStateSpoken provides (selected != null && onClick != null),
        LocalLineGap provides if (standard) 4.dp else 0.dp,
        LocalLoadingLine provides if (!loading) null else if (standard) 24.dp else 20.dp,
        LocalFadedRow provides true,
    ) {
        CellLayout(
            modifier = modifier
                .swipeAction(swipeAction, enabled && !loading)
                .onSizeChanged { flashSize = it.toSize() }
                .then(if (inset) Modifier.padding(horizontal = 16.dp) else Modifier)
                .focusRing(source, shape)
                .clip(shape)
                .then(if (outline != null) Modifier.border(outline, shape) else Modifier)
                .then(
                    when {
                        // The placeholders say nothing, and the hidden content must not be read.
                        loading -> Modifier.clearAndSetSemantics { contentDescription = loadingText }
                        // Telegram's row press: its ripple color, and the action runs 64 after the finger lifts, so that the
                        // press shows before the screen changes.
                        tappable -> Modifier
                            .baseClickable(
                                source, enabled, role,
                                indication = rowIndication(),
                                onLongClick = onLongClick,
                                onDoubleClick = onDoubleClick,
                            ) {
                                scope.launch {
                                    delay(BaseMotionSpecs.RowClickDelayMillis)
                                    currentClick?.invoke()
                                }
                            }
                            .semantics { if (selected != null) this.selected = selected }
                        else -> Modifier
                            .then(if (highlighted) Modifier.indication(source, rowIndication()) else Modifier)
                            .semantics(mergeDescendants = true) {}
                    },
                ),
            minHeight = if (standard) 64.dp else 48.dp,
            verticalPadding = if (standard) 12.dp else 8.dp,
            divider = divider && !inset,
            alignTop = alignArtworkTop,
            leading = leading?.let { { Faded(fade) { RowCheckOver(checked) { DimmedWhen(!enabled, it) } } } }
                ?: if (checked != null) ({ RowCheckOver(checked, alone = true) {} }) else null,
            trailing = trailing?.let { { Faded(fade) { DimmedWhen(!enabled, it) } } },
            support = support?.let { { Faded(fade, it) } },
            content = { Faded(fade, content) },
        )
    }
}

/**
 * Up to two lines of text at the end of a [ListItem], e.g. a price with a note.
 *
 * In a loading row it turns into placeholders of 80 and 64 wide, and the chevron is left out.
 *
 * @param chevron adds a [ListItemChevron] after the text.
 * @param valueLoading shows a breathing bar in place of [text] while it loads, as Telegram's settings rows. A new text
 *   rolls in from above when it changes.
 */
@Composable
public fun ListItemTrailingText(
    text: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    chevron: Boolean = false,
    valueLoading: Boolean = false,
) {
    val c = BaseTheme.colors
    val enabled = LocalEnabled.current || LocalFadedRow.current
    val loadingLine = LocalLoadingLine.current
    if (loadingLine != null) {
        // Figma's loading row: a block of 80 for the label and one of 64 for the paragraph, level with the lines.
        Column(modifier.loadingBlocks(), Arrangement.spacedBy(LocalLineGap.current), Alignment.End) {
            LoadingLine(loadingLine, 80.dp)
            if (description != null) LoadingLine(loadingLine, 64.dp)
        }
        return
    }
    // One line with a chevron stays in the middle of the row, where the chevron belongs.
    val level = description != null || !chevron
    Row(if (level) modifier.trailingText() else modifier, Arrangement.spacedBy(20.dp), Alignment.CenterVertically) {
        Column(Modifier.weight(1f, fill = false), Arrangement.spacedBy(LocalLineGap.current), Alignment.End) {
            // Telegram's settings rows: a new value rolls in from above while the old one drops away, in 320, and a value
            // that is still loading shows as a breathing bar in its place.
            val style = BaseTheme.typography.labelMedium
            val travel = with(LocalDensity.current) { style.fontSize.toDp() } * BaseMotionSpecs.ValueTravel
            ValueLoading(valueLoading) {
                RollingText(text, 0, value = travel) { part, partModifier ->
                    Text(
                        text = part,
                        modifier = partModifier,
                        style = style,
                        color = if (enabled) c.contentPrimary else c.contentStateDisabled,
                        textAlign = TextAlign.End,
                    )
                }
            }
            if (description != null) {
                Text(
                    text = description,
                    style = BaseTheme.typography.paragraphSmall,
                    color = if (enabled) c.contentSecondary else c.contentStateDisabled,
                    textAlign = TextAlign.End,
                )
            }
        }
        if (chevron) ListItemChevron()
    }
}

/**
 * Telegram's loading value: a rounded bar of 6 high and 48 wide, its alpha breathing between 60% and full over 1000 each
 * way. It and the value cross-fade in 150. Read while drawing.
 */
@Composable
private fun ValueLoading(loading: Boolean, content: @Composable () -> Unit) {
    val c = BaseTheme.colors
    val reduced = BaseTheme.reducedMotion
    val shown by animateFloatAsState(if (loading) 1f else 0f, if (reduced) snap() else BaseMotionSpecs.valueLoadingFade(), label = "loading")
    val breath = if (loading && !reduced) {
        rememberInfiniteTransition(label = "breath").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(BaseMotionSpecs.ValueLoadingBreathMillis, easing = LinearEasing), RepeatMode.Reverse),
            label = "breath",
        )
    } else {
        null
    }
    Box(contentAlignment = Alignment.CenterEnd) {
        Box(Modifier.graphicsLayer { alpha = 1f - shown }) { content() }
        if (loading || shown > 0f) {
            Spacer(
                Modifier.size(48.dp, 6.dp).drawBehind {
                    val pulse = 0.6f + 0.4f * (breath?.value ?: 1f)
                    drawRoundRect(c.backgroundTertiary, cornerRadius = CornerRadius(3.dp.toPx()), alpha = pulse * shown)
                },
            )
        }
    }
}

/**
 * The light chevron of a [ListItem] that opens a list or menu with more options.
 *
 * Base reserves it for those. A row that opens any other screen has no chevron.
 */
@Composable
public fun ListItemChevron(modifier: Modifier = Modifier) {
    Icon(MaterialSymbols.Rounded.Chevron_right, null, modifier.trailingCenter(), 24.dp, BaseTheme.colors.contentStateDisabled)
}

@Composable
internal fun CellText(
    text: String,
    description: String?,
    gap: Dp,
    enabled: Boolean,
    maxLines: Int = Int.MAX_VALUE,
    descriptionMaxLines: Int = Int.MAX_VALUE,
) {
    val c = BaseTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        Text(
            text = text,
            style = BaseTheme.typography.labelMedium,
            color = if (enabled || LocalFadedRow.current) c.contentPrimary else c.contentStateDisabled,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
        if (description != null) CellSupport(description, 0.dp, enabled, descriptionMaxLines)
    }
}

@Composable
internal fun CellSupport(text: String, gap: Dp, enabled: Boolean, maxLines: Int = Int.MAX_VALUE) {
    Text(
        text = text,
        modifier = Modifier.padding(top = gap),
        style = BaseTheme.typography.paragraphSmall,
        color = if (enabled || LocalFadedRow.current) BaseTheme.colors.contentSecondary else BaseTheme.colors.contentStateDisabled,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

/** Flips directional artwork in right-to-left layouts. [Icon] does it by itself for arrows and chevrons. */
@Composable
public fun Modifier.mirrorInRtl(): Modifier =
    if (LocalLayoutDirection.current == LayoutDirection.Rtl) graphicsLayer { scaleX = -1f } else this

/** Grays out icons and text, and tells pictures to dim themselves. */
@Composable
internal fun DimmedWhen(disabled: Boolean, content: @Composable () -> Unit) {
    val color = if (disabled && !LocalFadedRow.current) BaseTheme.colors.contentStateDisabled else LocalContentColor.current
    CompositionLocalProvider(LocalContentColor provides color, LocalEnabled provides !disabled, content = content)
}

/** True inside a [ListItem], whose parts fade to half when turned off in place of taking the disabled colors. */
internal val LocalFadedRow = staticCompositionLocalOf { false }

/** The parts of a row at the strength of [fade]: read while drawing. */
@Composable
private fun Faded(fade: State<Float>, content: @Composable () -> Unit) {
    Box(Modifier.graphicsLayer { alpha = fade.value }) { content() }
}

/**
 * Telegram's check of a row in selection (`CheckBox2` of 21 on its chats): a disc of `checkbox` in a ring of
 * `windowBackgroundWhite` fills from the middle in the first half of 200, then the white mark draws. On the bottom end corner of the
 * leading artwork, or [alone] at the start of a row without one, where an empty ring shows when not checked.
 */
@Composable
private fun RowCheckOver(checked: Boolean?, alone: Boolean = false, content: @Composable () -> Unit) {
    if (checked == null) {
        content()
        return
    }
    val c = BaseTheme.colors
    val reduced = BaseTheme.reducedMotion
    val progress = remember { Animatable(if (checked) 1f else 0f) }
    LaunchedEffect(checked) {
        val to = if (checked) 1f else 0f
        if (reduced) progress.snapTo(to) else progress.animateTo(to, BaseMotionSpecs.rowCheck())
    }
    val tg = telegramPalette
    val ground = tg.checkRing
    val fill = tg.check
    val ring = tg.checkEmpty
    val mark = tg.checkMark
    Box(if (alone) Modifier.size(24.dp) else Modifier) {
        content()
        Spacer(
            Modifier
                .align(if (alone) Alignment.Center else Alignment.BottomEnd)
                // Telegram's chats: the check's bottom end corner on the avatar's (45 + 21 = 66, the end of its avatar).
                .size(21.dp)
                .drawBehind {
                    val p = progress.value
                    val rad = size.minDimension / 2f
                    val round = if (p >= 0.5f) 1f else p / 0.5f
                    if (alone && p < 1f) drawCircle(ring, rad - 1.dp.toPx(), style = Stroke(1.5.dp.toPx()))
                    if (round <= 0f) return@drawBehind
                    // The ring of the ground cuts the check out of the artwork.
                    if (!alone) drawCircle(ground, rad * round)
                    drawCircle(fill, (rad - 1.5.dp.toPx()) * round)
                    val m = ((p - 0.5f) / 0.5f).coerceIn(0f, 1f)
                    if (m > 0f) {
                        val s = rad / 10.5f
                        val corner = Offset(center.x - 1.5.dp.toPx() * s, center.y + 4.dp.toPx() * s)
                        val long = 9.dp.toPx() * s * m
                        val short = 4.dp.toPx() * s * m
                        val stroke = 1.9.dp.toPx()
                        drawLine(mark, corner, Offset(corner.x - short * 0.7071f, corner.y - short * 0.7071f), stroke, StrokeCap.Round)
                        drawLine(mark, corner, Offset(corner.x + long * 0.7071f, corner.y - long * 0.7071f), stroke, StrokeCap.Round)
                    }
                },
        )
    }
}

/** The space between the lines of a row, for the text at its end. */
internal val LocalLineGap = compositionLocalOf { 0.dp }

/** Height of one line of placeholders in a loading [ListItem], or null when the row is not loading. */
internal val LocalLoadingLine = compositionLocalOf<Dp?> { null }

/**
 * The lines of a loading [ListItem], as Figma's List / Core draws them: blocks of 16 high with corners of 4, 80 wide for
 * the label and 100 for the lines below it. A standard row puts 12 between the blocks and 16 above and below them, so it
 * is 76 high with two lines and 64 with one. Compact rows keep the height of their text (the library's own).
 */
@Composable
private fun LoadingLines(count: Int, standard: Boolean) {
    val line = if (standard) 24.dp else 20.dp
    Column(verticalArrangement = Arrangement.spacedBy(if (standard) 4.dp else 0.dp)) {
        repeat(count) { LoadingLine(line, if (it == 0) 80.dp else 100.dp) }
    }
}

@Composable
private fun LoadingLine(height: Dp, width: Dp) {
    Box(Modifier.height(height), contentAlignment = Alignment.Center) { Placeholder(Modifier.size(width, 16.dp), BaseRadius.small) }
}

/** Marks placeholders that stand in the trailing content of a loading row. Other trailing content is hidden. */
private val LoadingBlocks = HorizontalAlignmentLine(::minOf)

private fun Modifier.loadingBlocks(): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    layout(placeable.width, placeable.height, mapOf(TextTop to 0, LoadingBlocks to 0)) { placeable.place(0, 0) }
}

/** Shows only the placeholders of [content], such as those of a [ListItemTrailingText]. Controls and chevrons stay hidden. */
@Composable
private fun OnlyLoadingBlocks(content: @Composable () -> Unit) {
    Layout(content, Modifier.clearAndSetSemantics {}) { measurables, constraints ->
        val shown = measurables.map { it.measure(constraints) }.filter { it[LoadingBlocks] != AlignmentLine.Unspecified }
        layout(shown.maxOfOrNull { it.width } ?: 0, shown.maxOfOrNull { it.height } ?: 0) { shown.forEach { it.placeRelative(0, 0) } }
    }
}

/**
 * A [Placeholder] of exactly the size that [content] would take. The content is measured but neither drawn, tapped nor
 * read, so that nothing moves when it replaces the placeholder.
 */
@Composable
internal fun PlaceholderInPlaceOf(shape: Shape, content: @Composable () -> Unit) {
    Layout({ content(); Placeholder(shape = shape) }, Modifier.clearAndSetSemantics {}) { measurables, constraints ->
        val hidden = measurables.dropLast(1).map { it.measure(constraints) }
        val width = hidden.maxOfOrNull { it.width } ?: 0
        val height = hidden.maxOfOrNull { it.height } ?: 0
        val block = measurables.last().measure(Constraints.fixed(width, height))
        layout(width, height) { block.placeRelative(0, 0) }
    }
}

private val TextTop = HorizontalAlignmentLine(::minOf)

private fun Modifier.trailingText(): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    layout(placeable.width, placeable.height, mapOf(TextTop to 0)) { placeable.place(0, 0) }
}

/** Shared row geometry of [ListItem] and [Accordion]. */
@Composable
internal fun CellLayout(
    modifier: Modifier,
    minHeight: Dp,
    verticalPadding: Dp,
    divider: Boolean,
    alignTop: Boolean,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?,
    support: (@Composable () -> Unit)? = null,
    trailingEdge: Dp = 16.dp,
    content: @Composable () -> Unit,
) {
    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            Box { content() }
            Box { support?.invoke() }
            Box(contentAlignment = Alignment.Center) { leading?.invoke() }
            Box(contentAlignment = Alignment.Center) { trailing?.invoke() }
            if (divider) Divider()
        },
    ) { measurables, constraints ->
        val inset = 16.dp.roundToPx()
        val column = 64.dp.roundToPx()
        val smallArtwork = 36.dp.roundToPx()
        val vertical = verticalPadding.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val start = measurables[2].measure(loose)
        val startSlot = if (start.width == 0) inset else if (start.width <= smallArtwork) column else start.width + 2 * inset
        // Neither side can push the text out: it keeps at least a third of the row.
        val room = constraints.maxWidth - startSlot
        val end = measurables[3].measure(loose.copy(maxWidth = (room * 2 / 3).coerceAtLeast(0)))
        // Space between trailing content and the edge. A button or icon is centered in the column of 64.
        val endInset = when {
            end.width == 0 -> 0
            end.width <= smallArtwork && trailingEdge > 0.dp -> (column - end.width) / 2
            else -> end.trailingCenter(layoutDirection)?.let { (column / 2 - it).coerceAtLeast(0) } ?: trailingEdge.roundToPx()
        }
        val endSlot = if (end.width == 0) trailingEdge.roundToPx() else if (end.width <= smallArtwork && trailingEdge > 0.dp) column else end.width + endInset + inset
        val textWidth = (room - endSlot).coerceAtLeast(0)
        val text = measurables[0].measure(Constraints(maxWidth = textWidth))
        // A trailing text starts level with the label. The last line runs below it.
        val ownRow = end[TextTop] != AlignmentLine.Unspecified
        val last = measurables[1].measure(Constraints(maxWidth = if (ownRow) (room - trailingEdge.roundToPx()).coerceAtLeast(0) else textWidth))
        val upper = if (ownRow) maxOf(text.height, end.height) else text.height
        val block = upper + last.height
        val compactArtwork = end.width <= smallArtwork && end.height <= smallArtwork
        val tallest = maxOf(block, start.height, if (compactArtwork || ownRow) 0 else end.height)
        val height = maxOf(tallest + 2 * vertical, minHeight.roundToPx(), constraints.minHeight)
        val line = measurables.getOrNull(4)?.measure(Constraints.fixedWidth((constraints.maxWidth - startSlot).coerceAtLeast(0)))
        layout(constraints.maxWidth, height) {
            fun y(itemHeight: Int) = if (alignTop && tallest > itemHeight) vertical else (height - itemHeight) / 2
            val textY = (height - block) / 2
            start.placeRelative(if (start.width <= smallArtwork) (column - start.width) / 2 else inset, y(start.height))
            text.placeRelative(startSlot, textY)
            last.placeRelative(startSlot, textY + upper)
            end.placeRelative(constraints.maxWidth - endInset - end.width, if (ownRow) textY else y(end.height))
            line?.placeRelative(startSlot, height - line.height)
        }
    }
}
