package io.baseui.components

import io.baseui.foundation.withClickSound
import io.baseui.foundation.singleTouch
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Chevron_right
import io.baseui.foundation.collectIsShownPressedAsState
import io.baseui.foundation.focusRing
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme

/**
 * One level of [Breadcrumbs].
 *
 * @param onClick opens the level. Leave it out for the current page.
 */
@Immutable
public class Breadcrumb(public val text: String, public val onClick: (() -> Unit)? = null)

/** Shows where a page sits in a hierarchy, with links to the levels above it. Levels that do not fit go to the next line. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
public fun Breadcrumbs(items: List<Breadcrumb>, modifier: Modifier = Modifier) {
    val c = BaseTheme.colors
    val type = BaseTheme.typography.labelMedium
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { index, item ->
            // A chevron stays with the level before it.
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                val source = remember { MutableInteractionSource() }
                val pressed by source.collectIsShownPressedAsState()
                val click = item.onClick
                Text(
                    text = item.text,
                    modifier = Modifier.weight(1f, fill = false).then(
                        if (click == null) {
                            Modifier.padding(vertical = 8.dp).semantics { if (index == items.lastIndex) selected = true }
                        } else {
                            Modifier
                                .focusRing(source, BaseRadius.small, 2.dp)
                                .singleTouch().clickable(source, indication = null, onClick = withClickSound(click))
                                .padding(vertical = 8.dp)
                        },
                    ),
                    color = if (pressed) c.contentSecondary else c.contentPrimary,
                    style = if (click == null) type else type.copy(textDecoration = TextDecoration.Underline),
                )
                if (index != items.lastIndex) {
                    Icon(MaterialSymbols.Rounded.Chevron_right, null, size = 16.dp, tint = c.contentTertiary)
                }
            }
        }
    }
}
