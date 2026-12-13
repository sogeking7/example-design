package io.baseui.foundation

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.LocalReducedMotion
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Shrinks the element a little while it is pressed and lets it spring back with a small overshoot when the finger
 * lifts, as Telegram's buttons do. A quick tap springs back from wherever the press got to. Drawn in the layer: nothing
 * is measured or recomposed again. Off with reduced motion and when [enabled] is false.
 *
 * @param amount how much smaller it gets, as a part of its size: Telegram's 0.02 for its large buttons, 0.1 for small ones.
 * @param tension the overshoot of the spring back: Telegram's 1.2 for large buttons, 1.5 for small ones.
 */
internal fun Modifier.pressBounce(
    source: InteractionSource,
    enabled: Boolean = true,
    amount: Float = BaseMotionSpecs.ButtonPressShrink,
    tension: Float = BaseMotionSpecs.ButtonPressTension,
): Modifier = if (enabled) this then PressBounceElement(source, amount, tension) else this

private class PressBounceElement(val source: InteractionSource, val amount: Float, val tension: Float) :
    ModifierNodeElement<PressBounceNode>() {
    override fun create() = PressBounceNode(source, amount, tension)

    override fun update(node: PressBounceNode) {
        node.amount = amount
        node.tension = tension
        if (node.source !== source) {
            node.source = source
            node.restart()
        }
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "pressBounce"
        properties["amount"] = amount
    }

    override fun equals(other: Any?) = other is PressBounceElement && other.source === source && other.amount == amount && other.tension == tension

    override fun hashCode() = (source.hashCode() * 31 + amount.hashCode()) * 31 + tension.hashCode()
}

private class PressBounceNode(var source: InteractionSource, var amount: Float, var tension: Float) :
    Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {
    /** 0 at rest, 1 fully pressed. Goes past 0 while it springs back. */
    private val pressed = Animatable(0f)
    private var listening: Job? = null
    private var motion: Job? = null

    override fun onAttach() = restart()

    fun restart() {
        if (!isAttached) return
        listening?.cancel()
        listening = coroutineScope.launch {
            source.interactions.collect {
                when (it) {
                    is PressInteraction.Press -> animate(true)
                    is PressInteraction.Release, is PressInteraction.Cancel -> animate(false)
                }
            }
        }
    }

    private fun animate(press: Boolean) {
        if (currentValueOf(LocalReducedMotion)) return
        motion?.cancel()
        motion = coroutineScope.launch {
            pressed.animateTo(if (press) 1f else 0f, if (press) BaseMotionSpecs.pressIn() else BaseMotionSpecs.pressOut(tension))
        }
    }

    override fun onReset() {
        motion?.cancel()
        coroutineScope.launch { pressed.snapTo(0f) }
    }

    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val scale = 1f - amount * pressed.value
                scaleX = scale
                scaleY = scale
            }
        }
    }
}
