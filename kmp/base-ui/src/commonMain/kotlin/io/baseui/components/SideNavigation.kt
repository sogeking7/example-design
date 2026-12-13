package io.baseui.components

import io.baseui.foundation.withClickSound
import io.baseui.foundation.singleTouch
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.baseui.foundation.baseIndication
import io.baseui.foundation.focusRing
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme

/**
 * One entry of a [SideNavigation].
 *
 * @param id identifies the entry in the whole navigation.
 * @param children entries below this one.
 * @param icon a 20 icon before the title. Base has it on the first level only: deeper entries leave it out. A collapsed
 *   navigation shows only these icons, so every first-level entry needs one there.
 * @param trailingText a short text at the end, such as a count: "2".
 * @param trailingIcon a 24 icon at the end. It is decorative: the title must say what it means.
 */
@Immutable
public class SideNavigationItem(
    public val id: String,
    public val title: String,
    public val enabled: Boolean = true,
    public val children: List<SideNavigationItem> = emptyList(),
    public val icon: ImageVector? = null,
    public val trailingText: String? = null,
    public val trailingIcon: ImageVector? = null,
)

/**
 * Vertical navigation next to the content, for tablets and other wide screens. Entries nest with their children.
 *
 * @param collapsed shows only the icons of the first level, in a column 52 wide unless [modifier] sets a width. The entry
 *   that holds the selected one is marked. Every first-level entry needs an `icon`.
 */
@Composable
public fun SideNavigation(
    items: List<SideNavigationItem>,
    selected: String?,
    onSelect: (SideNavigationItem) -> Unit,
    modifier: Modifier = Modifier,
    collapsed: Boolean = false,
) {
    if (collapsed) {
        require(items.all { it.icon != null }) { "A collapsed SideNavigation needs an icon on every first-level item" }
        Column(modifier.width(52.dp).selectableGroup()) {
            items.forEach { CollapsedEntry(it, selected != null && it.holds(selected), onSelect) }
        }
    } else {
        Column(modifier.fillMaxWidth().selectableGroup()) { items.forEach { Entry(it, 1, selected, onSelect) } }
    }
}

private fun SideNavigationItem.holds(id: String): Boolean = this.id == id || children.any { it.holds(id) }

@Composable
private fun Entry(item: SideNavigationItem, level: Int, selected: String?, onSelect: (SideNavigationItem) -> Unit) {
    val c = BaseTheme.colors
    val active = item.id == selected
    val source = remember { MutableInteractionSource() }
    val ink = if (!item.enabled) c.contentStateDisabled else if (active) c.contentPrimary else c.contentSecondary
    val icon = item.icon.takeIf { level == 1 }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .focusRing(source, BaseRadius.none)
            .background(if (active) c.backgroundTertiary else Color.Transparent)
            .singleTouch().selectable(active, source, baseIndication(), item.enabled, Role.Tab, onClick = withClickSound { onSelect(item) })
            .heightIn(min = 48.dp)
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Marker(active)
        // Figma: the icon starts 20 from the edge, and the text 16 after it, at 56 like the text of the second level.
        if (icon != null) Icon(icon, contentDescription = null, Modifier.padding(start = 16.dp), size = 20.dp, tint = ink)
        Text(
            text = item.title,
            modifier = Modifier.weight(1f).padding(start = 16.dp + if (icon != null) 0.dp else 36.dp * (level - 1), top = 12.dp, bottom = 12.dp),
            color = ink,
            style = BaseTheme.typography.labelMedium,
        )
        if (item.trailingText != null) {
            Text(item.trailingText, Modifier.padding(start = 16.dp), color = ink, style = BaseTheme.typography.labelMedium, maxLines = 1)
        }
        if (item.trailingIcon != null) {
            // Figma keeps the trailing icon gray on the selected entry too.
            val tint = if (item.enabled) c.contentSecondary else c.contentStateDisabled
            Icon(item.trailingIcon, contentDescription = null, Modifier.padding(start = 16.dp), size = 24.dp, tint = tint)
        }
        Spacer(Modifier.width(16.dp))
    }
    item.children.forEach { Entry(it, level + 1, selected, onSelect) }
}

/** Figma's "Icon only" entry: 52 x 48, the icon 18 from the start edge. */
@Composable
private fun CollapsedEntry(item: SideNavigationItem, active: Boolean, onSelect: (SideNavigationItem) -> Unit) {
    val c = BaseTheme.colors
    val source = remember { MutableInteractionSource() }
    val ink = if (!item.enabled) c.contentStateDisabled else if (active) c.contentPrimary else c.contentSecondary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .focusRing(source, BaseRadius.none)
            .background(if (active) c.backgroundTertiary else Color.Transparent)
            .singleTouch().selectable(active, source, baseIndication(), item.enabled, Role.Tab, onClick = withClickSound { onSelect(item) })
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Marker(active)
        // The title is not on screen, so the icon says it.
        Icon(item.icon!!, contentDescription = item.title, Modifier.padding(start = 14.dp), size = 20.dp, tint = ink)
    }
}

/** The 4 wide bar at the start edge of the selected entry. */
@Composable
private fun Marker(active: Boolean) {
    Spacer(Modifier.width(4.dp).fillMaxHeight().background(if (active) BaseTheme.colors.borderSelected else Color.Transparent))
}
