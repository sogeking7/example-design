package io.baseui.components

import io.baseui.foundation.rememberClickSound
import io.baseui.foundation.singleTouch
import io.baseui.theme.telegramPalette
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.animation.core.animateFloatAsState
import io.baseui.theme.BaseMotionSpecs
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.snap
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.baseui.foundation.baseIndication
import io.baseui.foundation.focusRing
import io.baseui.foundation.isApplePlatform
import io.baseui.foundation.roomyLines
import io.baseui.foundation.says
import io.baseui.theme.BaseBreakpoints
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlin.math.min

/**
 * One destination of a [BottomNavigation].
 *
 * @param selectedIcon another icon for the current destination. Base uses the same filled icon for both states.
 * @param badgeCount shows a number on the icon. 0 shows a plain dot, null nothing.
 * @param badgeDescription what the badge means, for screen readers: "2 new messages".
 */
@Immutable
public class BottomNavigationItem(
    public val label: String,
    public val icon: ImageVector,
    public val selectedIcon: ImageVector = icon,
    public val badgeCount: Int? = null,
    public val badgeDescription: String? = null,
)

/**
 * Switches between the three to five main areas of an app. Sits at the bottom of the screen.
 *
 * It is at least 64 high and grows with large text. On screens from 600 wide, the labels stand beside the icons.
 *
 * @param onReselect a tap on the destination already open, as Telegram's main tabs, which scroll that screen to the top.
 */
@Composable
public fun BottomNavigation(
    items: List<BottomNavigationItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
    onReselect: ((Int) -> Unit)? = null,
) {
    val c = BaseTheme.colors
    val clickSound = rememberClickSound()
    BoxWithConstraints(modifier.fillMaxWidth().background(c.backgroundPrimary)) {
        val beside = maxWidth >= BaseBreakpoints.medium.minWidth
        Row(
            Modifier
                .fillMaxWidth()
                .drawBehind { drawRect(c.borderOpaque, size = Size(size.width, 2.dp.toPx())) }
                .windowInsetsPadding(windowInsets)
                .padding(horizontal = if (beside) 8.dp else 0.dp)
                .selectableGroup(),
        ) {
            items.forEachIndexed { index, item ->
                val active = index == selected
                // Telegram's main tabs: the picked one takes its color in 320, decelerating, and the left one gives it back.
                val ink by animateColorAsState(
                    if (active) c.contentPrimary else c.contentTertiary,
                    if (BaseTheme.reducedMotion) snap() else BaseMotionSpecs.tabSelect(),
                    label = "tab",
                )
                // Telegram's glass tabs: a pill of 9% of the picked ink grows behind the picked tab from 60%, and shrinks
                // away behind the one left.
                val picked by animateFloatAsState(
                    if (active) 1f else 0f,
                    if (BaseTheme.reducedMotion) snap() else BaseMotionSpecs.tabSelect(),
                    label = "pill",
                )
                val pillInk = telegramPalette.tabSelected
                val source = remember { MutableInteractionSource() }
                val parts = @Composable {
                    BadgedBox(
                        badge = {
                            val words = item.badgeDescription
                            Box(if (words == null) Modifier else Modifier.clearAndSetSemantics { says(words) }) {
                                when (item.badgeCount) {
                                    null -> Unit
                                    0 -> HintBadge()
                                    else -> NotificationBadge(item.badgeCount, size = BadgeSize.Small)
                                }
                            }
                        },
                    ) { Icon(if (active) item.selectedIcon else item.icon, null, size = 20.dp, tint = ink) }
                    Text(
                        text = item.label,
                        color = ink,
                        style = BaseTheme.typography.labelXSmall,
                        maxLines = roomyLines(),
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val cell = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp)
                    .focusRing(source, BaseRadius.medium)
                    .drawBehind {
                        if (picked > 0f) {
                            val s = BaseMotionSpecs.TabPillStartScale + (1f - BaseMotionSpecs.TabPillStartScale) * picked
                            val r = minOf(size.width, size.height) / 2f
                            scale(s) {
                                drawRoundRect(pillInk.copy(alpha = BaseMotionSpecs.TabPillAlpha * picked), cornerRadius = CornerRadius(r))
                            }
                        }
                    }
                    // Base: the trait Tab for VoiceOver, the role Button for TalkBack.
                    .singleTouch().selectable(active, source, baseIndication(), true, if (isApplePlatform) Role.Tab else Role.Button) {
                        clickSound()
                        // Telegram's main tabs: a tap on the tab already open scrolls its screen to the top.
                        if (active) onReselect?.invoke(index) else onSelect(index)
                    }
                    .padding(horizontal = 8.dp, vertical = 12.dp)
                if (beside) {
                    Row(cell, Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) { parts() }
                } else {
                    Column(cell, Arrangement.spacedBy(2.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) { parts() }
                }
            }
        }
    }
}
