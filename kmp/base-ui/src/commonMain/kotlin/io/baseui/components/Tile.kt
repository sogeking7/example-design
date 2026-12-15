package io.baseui.components

import io.baseui.foundation.pressBounce
import androidx.compose.foundation.background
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.baseui.foundation.LocalEnabled
import io.baseui.foundation.LocalStateSpoken
import io.baseui.foundation.baseClickable
import io.baseui.foundation.focusRing
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme

/**
 * A bordered or filled surface for one selectable or tappable thing, often in a grid with 8 between the tiles.
 *
 * @param lines short details below the title.
 * @param selected the tile is the current choice. Pass null for tiles that only trigger an action.
 * @param filled uses a gray fill instead of a border, as tiles that trigger an action do.
 * @param loading shows a [Placeholder] in place of each part, in the size of the tile with its content, and ignores taps.
 *   Screen readers say "Loading". A selected tile shows its thin border while it loads.
 * @param role [Role.RadioButton] for one choice, [Role.Checkbox] or [Role.Switch] for tiles that people turn on and off.
 * @param leading artwork above the title, 24 in size. Add [io.baseui.foundation.dimWhenDisabled] to pictures.
 * @param media a picture that fills the top of the tile, without padding.
 * @param horizontalAlignment where the artwork, title and lines go.
 * @param trailing a control such as a decorative [Radio] or [Checkbox], text, or a [ListItemChevron].
 * @param interactionSource gets the presses and the focus of the tile, and shows those it holds: the pressed layer, and
 *   the focus ring while a keyboard is in use.
 * @param content extra content below the lines.
 */
@Composable
public fun Tile(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    lines: List<String> = emptyList(),
    selected: Boolean? = null,
    filled: Boolean = selected == null,
    enabled: Boolean = true,
    loading: Boolean = false,
    role: Role = if (selected == null) Role.Button else Role.RadioButton,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    media: (@Composable () -> Unit)? = null,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    titleMaxLines: Int = Int.MAX_VALUE,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: (@Composable () -> Unit)? = null,
) {
    val c = BaseTheme.colors
    val strings = BaseTheme.strings
    val shape = BaseRadius.radius16
    // Base's preloading tile keeps the border of an unselected one.
    val picked = selected == true && enabled && !loading
    val border = when {
        picked -> c.borderSelected
        filled -> Color.Transparent
        else -> if (enabled) c.borderOpaque else c.borderStateDisabled
    }
    // A disabled action tile keeps its gray: the tile page gives `backgroundSecondary`, not `backgroundStateDisabled`.
    val fill = if (!filled) c.backgroundPrimary else c.backgroundSecondary
    val ink = if (enabled) c.contentPrimary else c.contentStateDisabled
    val textAlign = when (horizontalAlignment) {
        Alignment.CenterHorizontally -> TextAlign.Center
        Alignment.End -> TextAlign.End
        else -> TextAlign.Start
    }
    val toggles = role == Role.Checkbox || role == Role.Switch
    Column(
        modifier = modifier
            // Telegram's tappable cells shrink a little while pressed, as buttons do.
            .pressBounce(interactionSource, enabled = enabled && !loading)
            .focusRing(interactionSource, shape)
            .clip(shape)
            .background(fill)
            .border(if (picked) 3.dp else 2.dp, border, shape)
            .then(
                if (loading) {
                    // One stop that says "Loading", as a loading message card. Nothing inside can be tapped or read.
                    Modifier.clearAndSetSemantics { contentDescription = strings.loading }
                } else {
                    Modifier
                        .baseClickable(interactionSource, enabled, role, onClick = onClick)
                        .semantics {
                            if (selected != null && toggles) toggleableState = ToggleableState(selected) else if (selected != null) this.selected = selected
                        }
                        .then(
                            if (selected != null && toggles) {
                                Modifier.spokenState {
                                    if (role == Role.Switch) if (selected) strings.on else strings.off else if (selected) strings.checked else strings.unchecked
                                }
                            } else {
                                Modifier
                            },
                        )
                },
            ),
    ) {
        CompositionLocalProvider(LocalEnabled provides enabled, LocalStateSpoken provides (selected != null)) {
            if (media != null) Loadable(loading, BaseRadius.none, media)
            ProvideContentStyle(ink, BaseTheme.typography.labelMedium) {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = horizontalAlignment) {
                    if (leading != null || trailing != null) {
                        if (horizontalAlignment == Alignment.Start) {
                            // Artwork or a label lines up with a switch, which is higher. A long label wraps before it.
                            Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                                Box(Modifier.weight(1f)) { if (leading != null) Loadable(loading, content = leading) }
                                if (trailing != null) {
                                    Box(Modifier.align(Alignment.Top).then(if (leading != null) Modifier.atMostTwoThirds() else Modifier)) {
                                        Loadable(loading, content = trailing)
                                    }
                                }
                            }
                        } else {
                            Box(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                                Box(Modifier.align(BiasAlignment(if (horizontalAlignment == Alignment.End) 1f else 0f, -1f))) {
                                    if (leading != null) Loadable(loading, content = leading)
                                }
                                Box(Modifier.align(Alignment.TopEnd)) { if (trailing != null) Loadable(loading, content = trailing) }
                            }
                        }
                    }
                    if (loading) {
                        // Bars of the Figma file: 80 for the label at the top of its line, 100 for each detail in the middle of its line.
                        TextBar(80.dp, BaseTheme.typography.labelMedium, Alignment.TopStart)
                        lines.forEach { TextBar(100.dp, BaseTheme.typography.paragraphSmall, Alignment.CenterStart, Modifier.padding(top = 2.dp)) }
                    } else {
                        Text(title, textAlign = textAlign, maxLines = titleMaxLines, overflow = TextOverflow.Ellipsis)
                        lines.forEach {
                            Text(
                                text = it,
                                modifier = Modifier.padding(top = 2.dp),
                                color = if (enabled) c.contentSecondary else c.contentStateDisabled,
                                style = BaseTheme.typography.paragraphSmall,
                                textAlign = textAlign,
                            )
                        }
                    }
                    if (content != null) Box(Modifier.padding(top = 16.dp)) { Loadable(loading, content = content) }
                }
            }
        }
    }
}

/** [content], or while [loading] a placeholder of its size in its place. The content stays, unseen, to keep that size. */
@Composable
private fun Loadable(loading: Boolean, shape: Shape = BaseRadius.radius8, content: @Composable () -> Unit) {
    if (!loading) {
        content()
        return
    }
    Box {
        Box(Modifier.alpha(0f)) { content() }
        Placeholder(Modifier.matchParentSize(), shape)
    }
}

/** A placeholder bar of 16 high and [width] wide, in a box as high as one line of [style]. */
@Composable
private fun TextBar(width: Dp, style: TextStyle, alignment: Alignment, modifier: Modifier = Modifier) {
    val line = with(LocalDensity.current) { style.lineHeight.toDp() }
    Box(modifier.height(line), alignment) { Placeholder(Modifier.size(width, 16.dp), BaseRadius.radius8) }
}

private fun Modifier.atMostTwoThirds(): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = constraints.maxWidth * 2 / 3))
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}
