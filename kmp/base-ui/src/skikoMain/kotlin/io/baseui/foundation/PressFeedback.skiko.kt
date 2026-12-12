package io.baseui.foundation

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import io.baseui.theme.BaseMotion
import io.baseui.theme.linear
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal actual fun pressFeedbackNode(
    source: InteractionSource,
    hoverColor: Color,
    pressedColor: Color,
    underContent: Boolean,
): DelegatableNode = HighlightNode(source, hoverColor, pressedColor, underContent)

/**
 * The highlight of UIKit: the whole element takes the layer in the frame of the touch, with no movement, and the layer
 * fades out after the finger lifts. The fade time is the library's own.
 */
private class HighlightNode(
    private val source: InteractionSource,
    private val hoverColor: Color,
    private val pressedColor: Color,
    private val underContent: Boolean,
) : Modifier.Node(), DrawModifierNode {
    private var hovers by mutableIntStateOf(0)
    private val strength = Animatable(0f)
    private var motion: Job? = null

    override fun onAttach() {
        coroutineScope.launch {
            strength.snapTo(0f)
            source.interactions.collect {
                when (it) {
                    is PressInteraction.Press -> show()
                    is PressInteraction.Release, is PressInteraction.Cancel -> fade()
                    is HoverInteraction.Enter -> hovers++
                    is HoverInteraction.Exit -> hovers = (hovers - 1).coerceAtLeast(0)
                }
            }
        }
    }

    override fun onReset() {
        motion = null
        hovers = 0
    }

    private fun show() {
        motion?.cancel()
        motion = coroutineScope.launch { strength.snapTo(1f) }
    }

    private fun fade() {
        motion?.cancel()
        motion = coroutineScope.launch { strength.animateTo(0f, linear(BaseMotion.timing100)) }
    }

    override fun ContentDrawScope.draw() {
        if (!underContent) drawContent()
        if (hovers > 0) drawRect(hoverColor)
        if (strength.value > 0f && pressedColor.alpha > 0f) drawRect(pressedColor, alpha = strength.value)
        if (underContent) drawContent()
    }
}
