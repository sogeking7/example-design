package io.baseui.foundation

import io.baseui.theme.telegramPalette
import kotlinx.coroutines.flow.Flow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.isOutOfBounds
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.baseui.theme.BaseTheme

/** The accent ring Base shows around a control focused with a keyboard. It is 3 wide, and 2 around links. */
@Composable
internal fun Modifier.focusRing(interactionSource: InteractionSource, shape: Shape, width: Dp = 3.dp): Modifier {
    val focused by interactionSource.collectIsFocusedAsState()
    val keyboard = LocalInputModeManager.current.inputMode == InputMode.Keyboard
    return if (focused && keyboard) border(BorderStroke(width, BaseTheme.colors.borderAccent), shape) else this
}

/**
 * A clickable with Base's overlay feedback.
 *
 * Compose already widens small targets to 48 dp for touch, the minimum Base asks for, without changing the layout.
 *
 * @param inverse use the light overlay, for elements with a dark fill.
 * @param pressLayer false when the element draws its own pressed look. Hover stays.
 * @param underContent puts the layer under the text and icons of the element, as on buttons.
 *
 * The press shows the moment the finger touches, as Telegram's lists highlight a row: Compose alone waits about 100 ms
 * inside a scrolling list. A scroll that starts takes the press back. See [instantPress].
 */
@Composable
internal fun Modifier.baseClickable(
    interactionSource: MutableInteractionSource?,
    enabled: Boolean = true,
    role: Role? = null,
    onClickLabel: String? = null,
    inverse: Boolean = false,
    pressLayer: Boolean = true,
    underContent: Boolean = false,
    indication: BaseIndication? = null,
    onLongClickLabel: String? = null,
    onLongClick: (() -> Unit)? = null,
    onDoubleClick: (() -> Unit)? = null,
    onClick: () -> Unit,
): Modifier {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val relay = remember(source) { PressRelay(source) }
    val feedback = indication ?: baseIndication(inverse, pressLayer, underContent)
    // Telegram's taps click as Android views do, long presses buzz instead.
    val sound = rememberClickSound()
    val clicked = remember(onClick, sound) { { sound(); onClick() } }
    val doubled = onDoubleClick?.let { d -> { sound(); d() } }
    val click = if (onLongClick == null && onDoubleClick == null) {
        Modifier.clickable(
            interactionSource = relay,
            indication = feedback,
            enabled = enabled,
            onClickLabel = onClickLabel,
            role = role,
            onClick = clicked,
        )
    } else {
        // Telegram's rows: a long press runs its own action with the long-press tick and no click after it; with a
        // double tap, a single tap waits until no second one can come.
        Modifier.combinedClickable(
            interactionSource = relay,
            indication = feedback,
            enabled = enabled,
            onClickLabel = onClickLabel,
            role = role,
            onLongClickLabel = onLongClickLabel,
            onLongClick = onLongClick,
            onDoubleClick = doubled,
            onClick = clicked,
        )
    }
    // After the clickable in the chain: the press looks at the touch after the content inside (a button in the row)
    // and before the element's own clickable.
    // One finger at a time, as Telegram: a second finger presses nothing while one holds an element.
    return this.singleTouch().then(click).instantPress(source, relay, enabled)
}

/**
 * Gives the clickable's interactions to [target], except the presses of a finger: [instantPress] gives those itself,
 * at once. The presses of a key go through, while the key is down.
 */
private class PressRelay(private val target: MutableInteractionSource) : MutableInteractionSource {
    var keyDown: Boolean = false
    private val passed = mutableSetOf<PressInteraction.Press>()

    override val interactions: Flow<Interaction> get() = target.interactions

    override suspend fun emit(interaction: Interaction) {
        if (passes(interaction)) target.emit(interaction)
    }

    override fun tryEmit(interaction: Interaction): Boolean = !passes(interaction) || target.tryEmit(interaction)

    private fun passes(interaction: Interaction): Boolean = when (interaction) {
        is PressInteraction.Press -> keyDown.also { if (it) passed += interaction }
        is PressInteraction.Release -> passed.remove(interaction.press)
        is PressInteraction.Cancel -> passed.remove(interaction.press)
        else -> true
    }
}

/**
 * Telegram's row press: the pressed layer starts where the finger touched, at once. It ends when the finger lifts, and
 * goes away without a click when a scroll or another gesture takes the touch or the finger leaves the element.
 *
 * As Telegram's list, a touch on something clickable inside the element (a button, a switch in a row) presses only
 * that, not the element: the content gets the touch first and takes it.
 */
private fun Modifier.instantPress(target: MutableInteractionSource, relay: PressRelay, enabled: Boolean): Modifier = this
    .onPreviewKeyEvent {
        relay.keyDown = it.type == KeyEventType.KeyDown
        false
    }
    .pointerInput(target, enabled) {
        if (!enabled) return@pointerInput
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = true, pass = PointerEventPass.Main)
            val press = PressInteraction.Press(down.position)
            target.tryEmit(press)
            var end: Interaction = PressInteraction.Cancel(press)
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Final)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (change.changedToUpIgnoreConsumed()) {
                    if (!change.isOutOfBounds(size, extendedTouchPadding)) end = PressInteraction.Release(press)
                    break
                }
                // A scroll took the touch, or the finger left: no click comes, so the layer goes.
                if (change.isConsumed && !change.changedToDownIgnoreConsumed()) break
                if (change.isOutOfBounds(size, extendedTouchPadding)) break
            }
            target.tryEmit(end)
        }
    }

@Composable
internal fun baseIndication(inverse: Boolean = false, pressLayer: Boolean = true, underContent: Boolean = false): BaseIndication =
    BaseTheme.colors.let {
        val hover = if (inverse) it.hoverOverlayInverseAlpha else it.hoverOverlayAlpha
        // Telegram's press: its list color on plain ground, and the content's color at 10% on a fill (its buttons).
        val pressed = telegramPress(if (inverse) it.pressedOverlayInverseAlpha else it.pressedOverlayAlpha, inverse)
        BaseIndication(hover, if (pressLayer) pressed else Color.Transparent, underContent)
    }

/**
 * The press of a row of a list, as Telegram's: the same ripple, in Telegram's list color, black at 15/255 in light
 * themes and white at 13/255 in dark ones, a little lighter than Base's 8%. Hover stays Base's.
 */
@Composable
internal fun rowIndication(): BaseIndication = BaseIndication(BaseTheme.colors.hoverOverlayAlpha, telegramPalette.listSelector)

/**
 * Telegram's pressed color for a layer that Base draws as [base]: light layers become white, dark ones black. On plain
 * ground it is Telegram's `listSelector`, black at 15/255 or white at 13/255 in dark themes; on a fill it is the
 * content's color at 10%, as `ButtonWithCounterView`.
 */
internal fun telegramPress(base: Color, onFill: Boolean): Color {
    val light = base.luminance() > 0.5f
    val alpha = if (onFill) 0.10f else if (light) 13f / 255f else 15f / 255f
    return (if (light) Color.White else Color.Black).copy(alpha = alpha)
}

/**
 * Whether content of this color needs the `inverse` layer. Light content sits on a dark fill and needs the light layer,
 * which is the inverse one in the light theme but the plain one in the dark theme. Never write `luminance() > 0.5f` alone
 * for `inverse`: that darkens a dark header in the dark theme.
 */
@Composable
internal fun inverseLayerFor(content: Color): Boolean =
    (content.luminance() > 0.5f) != (BaseTheme.colors.pressedOverlayAlpha.luminance() > 0.5f)

/** Rings inside the edge of a shape, 2 wide each and the outermost first. Needs a `clip` with the same [shape] before it. */
internal fun Modifier.innerRings(shape: Shape, rings: List<Color>): Modifier = drawWithContent {
    drawContent()
    val outline = shape.createOutline(size, layoutDirection, this)
    // Half of every stroke falls outside of the shape, so the widest goes first and the next one covers its outer part.
    for (index in rings.indices.reversed()) drawOutline(outline, rings[index], style = Stroke((4 * (index + 1)).dp.toPx()))
}
