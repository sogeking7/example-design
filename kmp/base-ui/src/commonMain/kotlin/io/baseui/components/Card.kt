package io.baseui.components

import io.baseui.foundation.pressBounce
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Close
import com.composables.icons.materialsymbols.roundedfilled.Play_arrow
import io.baseui.foundation.baseClickable
import io.baseui.foundation.focusRing
import io.baseui.foundation.roomyLines
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlinx.coroutines.launch

/** Whether the [Card] around is one element for screen readers, which then also carries the actions of its parts. */
private val LocalCardIsOneElement = staticCompositionLocalOf { false }

/** The content color of the [Card] around, or null outside a card. */
private val LocalCardContentColor = staticCompositionLocalOf<Color?> { null }

/** "2 of 5" for a card that is an item of a [CardCarousel], or null. */
private val LocalCarouselPosition = staticCompositionLocalOf<String?> { null }

/**
 * Groups one piece of content with its actions on a bordered surface.
 *
 * Fill it with [CardMedia], [CardHeader], [CardBody] and [CardActions], or with anything else.
 *
 * @param onClick makes the whole card tappable. Show its action with a [CardButton]: the card is one target then, and
 *   screen readers read it as one button.
 * @param selected shows with an outline that the card is the current choice.
 * @param shape corners. Cards of a feed that are as wide as the screen are square and not [bordered].
 * @param bottomPadding ends with a margin of 16. Turn it off when a [CardMedia] comes last.
 * @param contentColor of the texts and icons of [CardHeader], [CardAmount] and [CardBody]. Pass a light one, such as
 *   `contentOnColor`, on a dark [background]: the eyebrow then takes it too.
 * @param background artwork behind the whole card, such as an image with `ContentScale.Crop`. It fills the card, which
 *   keeps the height of its content. Screen readers skip it. Drop the border (`bordered = false`, with
 *   `shape = BaseRadius.large` when the card stands alone) unless the artwork is white.
 */
@Composable
public fun Card(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    bordered: Boolean = true,
    selected: Boolean? = null,
    shape: Shape = if (bordered) BaseRadius.large else BaseRadius.none,
    bottomPadding: Boolean = true,
    contentColor: Color = BaseTheme.colors.contentPrimary,
    background: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = BaseTheme.colors
    val source = remember { MutableInteractionSource() }
    val position = LocalCarouselPosition.current
    val frame = modifier
        .fillMaxWidth()
        // Telegram's tappable cells shrink a little while pressed, as buttons do.
        .pressBounce(source, enabled = onClick != null)
        .focusRing(source, shape)
        .clip(shape)
        .background(c.backgroundPrimary)
        .then(if (onClick != null) Modifier.baseClickable(source, role = Role.Button, onClick = onClick) else Modifier)
        // A card of a carousel says its place. Without onClick it is then one element, so that the place is read with it.
        .semantics(mergeDescendants = onClick == null && position != null) {
            if (selected != null) this.selected = selected
            if (position != null) stateDescription = position
        }
        .then(if (selected == true) Modifier.border(3.dp, c.borderSelected, shape) else if (bordered) Modifier.border(2.dp, c.borderOpaque, shape) else Modifier)
    val inner = @Composable { columnModifier: Modifier ->
        Column(columnModifier.padding(bottom = if (bottomPadding) 16.dp else 0.dp)) {
            CompositionLocalProvider(
                LocalCardIsOneElement provides (onClick != null),
                LocalCardContentColor provides contentColor,
                LocalCarouselPosition provides null,
            ) {
                ProvideContentStyle(contentColor, BaseTheme.typography.paragraphMedium) { content() }
            }
        }
    }
    if (background == null) {
        inner(frame)
    } else {
        Box(frame) {
            // Behind the content and as large as the card. The border and the pressed look lie on top.
            Box(Modifier.matchParentSize().clearAndSetSemantics {}, propagateMinConstraints = true) { background() }
            inner(Modifier)
        }
    }
}

/** Height of a [CardMedia]. */
public enum class CardMediaSize(internal val height: Dp) {
    Small(142.dp),
    Large(216.dp),
}

/**
 * An image or map across the card.
 *
 * @param inset keeps a margin of 16 around the media instead of running it to the edges.
 */
@Composable
public fun CardMedia(
    modifier: Modifier = Modifier,
    size: CardMediaSize = CardMediaSize.Small,
    inset: Boolean = false,
    content: @Composable () -> Unit,
) {
    CardMedia(size.height, modifier, inset, content)
}

/** A [CardMedia] with its own [height]. */
@Composable
public fun CardMedia(height: Dp, modifier: Modifier = Modifier, inset: Boolean = false, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .then(if (inset) Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp) else Modifier)
            .fillMaxWidth()
            .height(height)
            .clip(if (inset) BaseRadius.medium else BaseRadius.none),
        propagateMinConstraints = true,
    ) { content() }
}

/**
 * A video across the card: a still [frame] with a play button in its middle, as Figma's media item "Video" draws it.
 * The app plays the video, in place or on a screen of its own.
 *
 * This one only shows the button: the whole card plays the video with its `onClick`, and screen readers read the card.
 * Use the overload with `onPlay` when the card does something else.
 *
 * @param frame a still image of the video, with `ContentScale.Crop`, or a player view.
 */
@Composable
public fun CardVideo(
    modifier: Modifier = Modifier,
    size: CardMediaSize = CardMediaSize.Small,
    inset: Boolean = false,
    frame: @Composable () -> Unit,
) {
    CardMedia(modifier, size, inset) {
        Box {
            Box(Modifier.matchParentSize(), propagateMinConstraints = true) { frame() }
            PlayButton(Modifier.align(Alignment.Center).clearAndSetSemantics {})
        }
    }
}

/**
 * A [CardVideo] whose play button is a target of its own. In a card with `onClick`, screen readers offer [playLabel]
 * as an action of the card and do not read the button, as for the close button of [CardHeader].
 *
 * @param playLabel what the button does: "Play video". Base has no word for it, so translate it yourself.
 */
@Composable
public fun CardVideo(
    onPlay: () -> Unit,
    playLabel: String,
    modifier: Modifier = Modifier,
    size: CardMediaSize = CardMediaSize.Small,
    inset: Boolean = false,
    frame: @Composable () -> Unit,
) {
    val asAction = LocalCardIsOneElement.current
    CardMedia(
        modifier.then(
            if (asAction) {
                Modifier.semantics {
                    customActions = listOf(
                        CustomAccessibilityAction(playLabel) {
                            onPlay()
                            true
                        },
                    )
                }
            } else {
                Modifier
            },
        ),
        size,
        inset,
    ) {
        Box {
            Box(Modifier.matchParentSize(), propagateMinConstraints = true) { frame() }
            PlayButton(
                Modifier
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    // Before the clickable, so that it clears the button that the clickable adds.
                    .then(if (asAction) Modifier.clearAndSetSemantics {} else Modifier.semantics { contentDescription = playLabel })
                    .baseClickable(null, role = Role.Button, onClick = onPlay),
            )
        }
    }
}

/**
 * The play button of Figma's video media: a circle of 56 with a filled play icon of 24, in the middle of the frame.
 * Figma fills it `backgroundTertiary` (E8E8E8); the website's picture fills it F3F3F3, the `backgroundSecondary` of a
 * secondary button, and the website wins.
 */
@Composable
private fun PlayButton(modifier: Modifier) {
    val c = BaseTheme.colors
    Box(modifier.size(56.dp).background(c.backgroundSecondary, CircleShape), Alignment.Center) {
        Icon(MaterialSymbols.RoundedFilled.Play_arrow, null, size = 24.dp, tint = c.contentPrimary)
    }
}

/**
 * Several items side by side that people swipe through, as Figma's media item "Carousel" shows them: each is as wide as
 * the carousel minus 48, with 16 before the first, 16 between them and 16 above and below. The next item peeks in by 16,
 * and the last one keeps its width and shows 16 of the one before. Items come to rest at the start.
 *
 * Fill it with small [Card]s, or with pictures. A card says its place, "2 of 5", by itself. Give a picture a
 * `contentDescription` and add the place with `BaseTheme.strings.itemOf`.
 *
 * @param pageControl shows a [PageControl] below the items instead of the peek, never both, as Base asks. Each item is then
 *   as wide as the carousel minus 32, and the dots sit 8 below it (the library's own).
 * @param state scroll position. Read `firstVisibleItemIndex` from it, or scroll it to an item.
 * @param item the item at an index, from 0 to [count] minus 1.
 */
@Composable
public fun CardCarousel(
    count: Int,
    modifier: Modifier = Modifier,
    pageControl: Boolean = false,
    state: LazyListState = rememberLazyListState(),
    item: @Composable (index: Int) -> Unit,
) {
    val strings = BaseTheme.strings
    val scope = rememberCoroutineScope()
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val itemWidth = (maxWidth - if (pageControl) 32.dp else 48.dp).coerceAtLeast(0.dp)
            LazyRow(
                state = state,
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = if (pageControl) 8.dp else 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                flingBehavior = rememberSnapFlingBehavior(state, SnapPosition.Start),
            ) {
                items(count) { index ->
                    CompositionLocalProvider(LocalCarouselPosition provides strings.itemOf(index + 1, count)) {
                        Box(Modifier.width(itemWidth)) { item(index) }
                    }
                }
            }
        }
        if (pageControl) {
            // The item that rests at the start, or the last one once the row cannot move on.
            val current by remember(state, count) {
                derivedStateOf { if (!state.canScrollForward && count > 0) count - 1 else state.firstVisibleItemIndex }
            }
            PageControl(
                pageCount = count,
                currentPage = current,
                modifier = Modifier.padding(bottom = 8.dp),
                onPageChange = { scope.launch { state.animateScrollToItem(it) } },
            )
        }
    }
}

/**
 * The title of a [Card].
 *
 * @param eyebrow short category above the title.
 * @param eyebrowIcon icon of 16 before the eyebrow.
 * @param logo a logo of 36 between the eyebrow and the title.
 * @param onDismiss shows a close button at the end of the first row. In a card with `onClick`, screen readers offer it as
 *   an action of the card, "Close", and do not read the icon.
 * @param titleMaxLines lines of the title before it is cut.
 * @param trailing a thumbnail of 56, a chevron or a menu button.
 */
@Composable
public fun CardHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    eyebrowIcon: ImageVector? = null,
    description: String? = null,
    logo: (@Composable () -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    dismissLabel: String = BaseTheme.strings.close,
    titleMaxLines: Int = 4,
    trailing: (@Composable () -> Unit)? = null,
) {
    val c = BaseTheme.colors
    val type = BaseTheme.typography
    val ink = LocalCardContentColor.current ?: c.contentPrimary
    // On artwork the eyebrow takes the content color of the card, the library's own: tertiary gray would not be read there.
    val eyebrowInk = if (ink == c.contentPrimary) c.contentTertiary else ink
    // Base puts Close into the custom action menu of the card. A card that is read in pieces keeps it as a button.
    val closeIsAction = onDismiss != null && LocalCardIsOneElement.current
    Row(
        modifier
            .then(
                if (closeIsAction) {
                    Modifier.semantics {
                        customActions = listOf(
                            CustomAccessibilityAction(dismissLabel) {
                                onDismiss?.invoke()
                                true
                            },
                        )
                    }
                } else {
                    Modifier
                },
            )
            .fillMaxWidth()
            .padding(start = 16.dp, top = 16.dp, end = if (onDismiss != null) 4.dp else 16.dp),
    ) {
        Column(Modifier.weight(1f)) {
            if (eyebrow != null) {
                Row(
                    modifier = Modifier.padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (eyebrowIcon != null) Icon(eyebrowIcon, null, size = 16.dp, tint = ink)
                    Text(eyebrow, color = eyebrowInk, style = type.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (logo != null) Box(Modifier.padding(bottom = 12.dp).height(36.dp)) { logo() }
            Heading(title, color = ink, style = type.headingSmall, maxLines = titleMaxLines, overflow = TextOverflow.Ellipsis)
            if (description != null) Text(description, Modifier.padding(top = 12.dp), ink, type.paragraphMedium)
        }
        if (trailing != null) Box(Modifier.padding(start = 16.dp)) { trailing() }
        if (onDismiss != null) {
            // The cross of 24 lines up with the first row, its touch area of 48 does not push anything away.
            Box(
                modifier = Modifier
                    .layout { measurable, constraints ->
                        val target = measurable.measure(constraints)
                        val rise = 14.dp.roundToPx()
                        layout(target.width, (target.height - 2 * rise).coerceAtLeast(0)) { target.place(0, -rise) }
                    }
                    .size(48.dp)
                    .clip(CircleShape)
                    // Before the clickable, so that it clears the button that the clickable adds.
                    .then(if (closeIsAction) Modifier.clearAndSetSemantics {} else Modifier)
                    .baseClickable(null, role = Role.Button, onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) { Icon(MaterialSymbols.Rounded.Close, dismissLabel, size = 24.dp, tint = ink) }
        }
    }
}

/** Content of a [Card] with its margins. */
@Composable
public fun CardBody(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, end = 16.dp), content = content)
}

/** Amount of money on a [Card], in the monospaced display type. Put it first in a [CardBody], right after the heading. */
@Composable
public fun CardAmount(text: String, modifier: Modifier = Modifier) {
    // Base's metrics give 16 from the heading to the amount: the 12 of the body and these 4.
    val ink = LocalCardContentColor.current ?: BaseTheme.colors.contentPrimary
    Text(text, modifier.padding(top = 4.dp), ink, BaseTheme.typography.monoDisplayXSmall, overflow = TextOverflow.Ellipsis, maxLines = 1)
}

/** Buttons at the bottom of a [Card]. Prefer one medium, rounded [Button]. */
@Composable
public fun CardActions(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = modifier.fillMaxWidth().padding(start = 16.dp, top = 16.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * The look of a medium [Button], for a [Card] whose `onClick` does what [text] says.
 *
 * It takes no taps of its own: the whole card reacts, and screen readers read the text as part of it.
 */
@Composable
public fun CardButton(text: String, modifier: Modifier = Modifier, kind: ButtonKind = ButtonKind.Secondary) {
    val colors = buttonColors(kind, enabled = true, selected = false)
    Box(modifier.sizeIn(minWidth = ButtonSize.Medium.minWidth, minHeight = ButtonSize.Medium.height).background(colors.fill, CircleShape).padding(horizontal = ButtonSize.Medium.horizontalPadding), Alignment.Center) {
        Text(text, color = colors.content, style = ButtonSize.Medium.textStyle, maxLines = roomyLines(), overflow = TextOverflow.Ellipsis)
    }
}
