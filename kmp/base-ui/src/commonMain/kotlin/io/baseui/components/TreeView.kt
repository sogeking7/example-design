package io.baseui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Chevron_right
import io.baseui.foundation.baseClickable
import io.baseui.foundation.focusRing
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlin.math.min

/** One node of a [TreeView]. Its [id] must be unique in the tree. */
@Immutable
public class TreeNode(public val id: String, public val label: String, public val children: List<TreeNode> = emptyList())

/**
 * Nested data that people can open level by level, such as a menu with categories.
 *
 * @param expanded ids of the open nodes.
 * @param onToggle called with a node that has children, to open or close it.
 * @param onSelect called with a node that has none.
 * @param indentGuides draws a line along the children of a node.
 */
@Composable
public fun TreeView(
    nodes: List<TreeNode>,
    expanded: Set<String>,
    onToggle: (TreeNode) -> Unit,
    modifier: Modifier = Modifier,
    onSelect: (TreeNode) -> Unit = {},
    indentGuides: Boolean = false,
) {
    Column(modifier.fillMaxWidth()) { nodes.forEach { Node(it, expanded, onToggle, onSelect, indentGuides) } }
}

@Composable
private fun Node(
    node: TreeNode,
    expanded: Set<String>,
    onToggle: (TreeNode) -> Unit,
    onSelect: (TreeNode) -> Unit,
    guides: Boolean,
) {
    val c = BaseTheme.colors
    val strings = BaseTheme.strings
    val open = node.id in expanded
    val parent = node.children.isNotEmpty()
    val source = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .focusRing(source, BaseRadius.none)
            .baseClickable(source, role = Role.Button) { if (parent) onToggle(node) else onSelect(node) }
            .then(if (parent) Modifier.spokenState { if (open) strings.expanded else strings.collapsed } else Modifier)
            .semantics {
                if (parent && open) {
                    collapse {
                        onToggle(node)
                        true
                    }
                } else if (parent) {
                    expand {
                        onToggle(node)
                        true
                    }
                }
            }
            .heightIn(min = 48.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (parent) {
            val turn by animateFloatAsState(if (open) 90f else 0f, BaseMotionSpecs.orSnap(BaseTheme.reducedMotion, BaseMotionSpecs.chevronTurn()))
            val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
            // The angle is read in the layer, so the turn does not recompose the row.
            Icon(MaterialSymbols.Rounded.Chevron_right, null, Modifier.graphicsLayer { rotationZ = if (ltr) turn else -turn }, 16.dp, c.contentPrimary)
        } else {
            Spacer(Modifier.width(16.dp))
        }
        Text(node.label, color = c.contentPrimary, style = BaseTheme.typography.paragraphMedium)
    }
    val fades = BaseTheme.reducedMotion
    AnimatedVisibility(
        visible = parent && open,
        enter = if (fades) fadeIn() else fadeIn() + expandVertically(),
        exit = if (fades) fadeOut() else fadeOut() + shrinkVertically(),
    ) {
        val guide = c.borderOpaque
        Column(
            Modifier.padding(start = 16.dp).drawBehind {
                val x = if (layoutDirection == LayoutDirection.Ltr) 0f else size.width
                if (guides) drawLine(guide, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
            },
        ) { node.children.forEach { Node(it, expanded, onToggle, onSelect, guides) } }
    }
}
