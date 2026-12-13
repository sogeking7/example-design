package io.baseui.components

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalDensity
import io.baseui.theme.telegramPalette
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.baseui.foundation.baseClickable
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseTheme
import kotlinx.coroutines.flow.filterIsInstance

/**
 * The row that turns a whole feature on or off, at the top of its screen, as Telegram's main switches ("Enable
 * auto-delete", "Show the folder tabs"). The row is filled: the accent color when on, a gray when off, with its text in
 * white. When it changes, the new color spreads from where the finger touched (or from the switch) in a circle that
 * covers the row in 240, ease out, over the old one.
 *
 * The colors are Telegram's: `windowBackgroundChecked` and `windowBackgroundUnchecked`, with `windowBackgroundCheckText`.
 */
@Composable
public fun ListItemMainSwitch(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val c = BaseTheme.colors
    val reduced = BaseTheme.reducedMotion
    val tg = telegramPalette
    val on = tg.switchRowOn
    val off = tg.switchRowOff
    val source = remember { MutableInteractionSource() }
    var touch by remember { mutableStateOf(Offset.Unspecified) }
    LaunchedEffect(source) {
        source.interactions.filterIsInstance<PressInteraction.Press>().collect { touch = it.pressPosition }
    }
    // The color under the circle, and how far the circle of the new one has grown.
    var under by remember { mutableStateOf(if (checked) on else off) }
    val reveal = remember { Animatable(1f) }
    var target by remember { mutableStateOf(checked) }
    LaunchedEffect(checked) {
        if (target == checked) return@LaunchedEffect
        under = if (target) on else off
        target = checked
        if (reduced) reveal.snapTo(1f) else {
            reveal.snapTo(0f)
            reveal.animateTo(1f, BaseMotionSpecs.mainSwitchReveal())
        }
        touch = Offset.Unspecified
    }
    val over = if (checked) on else off
    Row(
        modifier = modifier
            .fillMaxWidth()
            // Telegram's main switch rows: 56 high, the text 21 from the start, the switch 22 from the end.
            .heightIn(min = 56.dp)
            .clipToBounds()
            .drawBehind {
                val r = reveal.value
                if (r < 1f) drawRect(under)
                // From the touch, or from the switch at the end of the row, at its middle height.
                val x = if (touch.isValid()) touch.x else size.width - 42.dp.toPx()
                val far = maxOf(x, size.width - x) + 40.dp.toPx()
                if (r >= 1f) drawRect(over) else drawCircle(over, far * r, Offset(x, size.height / 2))
            }
            .baseClickable(source, enabled, Role.Switch, inverse = true) { onCheckedChange(!checked) }
            .padding(start = 21.dp, end = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            // Telegram's bold 16.
            style = with(LocalDensity.current) { BaseTheme.typography.labelLarge.copy(fontSize = 16.dp.toSp(), fontWeight = FontWeight.Bold) },
            color = tg.switchRowText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}
