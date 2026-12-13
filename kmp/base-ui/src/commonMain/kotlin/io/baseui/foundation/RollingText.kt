package io.baseui.foundation

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseTheme

/**
 * Text that rolls to its new value, as Telegram's counters: the characters that changed leave one way and the new ones
 * come from the other, 13 each, while they cross-fade. Both finish halfway through 430, the ease of CSS. A [rank] that
 * grows rolls up, a smaller one rolls down. Characters that stay the same stand still; text of another length rolls
 * whole. With reduced motion it changes at once. The motion is read while drawing.
 *
 * @param rank orders the values, such as the number itself, to pick the way of the roll.
 * @param piece draws a part of the text with the caller's style. It MUST apply the modifier it gets.
 */
@Composable
internal fun RollingText(
    text: String,
    rank: Int,
    modifier: Modifier = Modifier,
    value: Dp? = null,
    piece: @Composable (text: String, modifier: Modifier) -> Unit,
) {
    val memo = remember { RollMemo(text, rank) }
    val reduced = BaseTheme.reducedMotion
    // What it rolls from: the text before this one. Kept in a plain holder, so that composition writes no state.
    val from = remember(text) { memo.text.also { memo.text = text } }
    val up = remember(text) { (rank >= memo.rank).also { memo.rank = rank } }
    val progress = remember(text) { Animatable(if (from == text || reduced) 1f else 0f) }
    LaunchedEffect(progress) { progress.animateTo(1f, if (value != null) BaseMotionSpecs.valueChange() else BaseMotionSpecs.countChange()) }
    // A value of a row moves as Telegram's settings rows: the old one down, the new one from above, over the whole time.
    val roll = if (value != null) RollWay(value, false, whole = true) else RollWay(BaseMotionSpecs.CountTravel, up, whole = false)
    if (progress.targetValue == 1f && from == text) {
        piece(text, modifier)
        return
    }
    if (from.length == text.length) {
        Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            text.forEachIndexed { index, char ->
                if (from[index] == char) piece(char.toString(), Modifier) else Roll(from[index].toString(), char.toString(), roll, progress, piece)
            }
        }
    } else {
        Box(modifier) { Roll(from, text, roll, progress, piece) }
    }
}

private class RollMemo(var text: String, var rank: Int)

/** How a roll moves: how far, which way, and whether its parts finish halfway (a counter) or at the end (a value). */
private class RollWay(val travel: Dp, val up: Boolean, val whole: Boolean)

@Composable
private fun Roll(
    old: String,
    new: String,
    way: RollWay,
    progress: Animatable<Float, *>,
    piece: @Composable (String, Modifier) -> Unit,
) {
    Box(contentAlignment = Alignment.Center) {
        piece(
            old,
            Modifier.graphicsLayer {
                val half = if (way.whole) progress.value else (progress.value * 2f).coerceAtMost(1f)
                val travel = way.travel.toPx()
                translationY = (if (way.up) -travel else travel) * half
                alpha = 1f - half
            },
        )
        piece(
            new,
            Modifier.graphicsLayer {
                val half = if (way.whole) progress.value else (progress.value * 2f).coerceAtMost(1f)
                val travel = way.travel.toPx()
                translationY = (if (way.up) travel else -travel) * (1f - half)
                alpha = half
            },
        )
    }
}
