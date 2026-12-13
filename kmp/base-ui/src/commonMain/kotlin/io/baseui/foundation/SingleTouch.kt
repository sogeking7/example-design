package io.baseui.foundation

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.IntSize

/**
 * One finger presses at a time, as in Telegram for Android: its lists take one row at a time and its screens do not
 * split touches between views. While a finger holds one element of the library, a second finger on any other (or on
 * the same one) does nothing: no press, no click. A finger that lands inside an element another one already holds, as
 * on a button in a pressed row, is the same finger and goes through.
 */
internal fun Modifier.singleTouch(): Modifier = this then SingleTouchElement

/** The finger that holds the elements now, for the whole app. Touches come on the main thread only. */
private object TouchLock {
    var pointer: PointerId? = null
    var holder: SingleTouchNode? = null
}

private object SingleTouchElement : ModifierNodeElement<SingleTouchNode>() {
    override fun create() = SingleTouchNode()
    override fun update(node: SingleTouchNode) = Unit
    override fun InspectorInfo.inspectableProperties() {
        name = "singleTouch"
    }
    override fun equals(other: Any?) = other === this
    override fun hashCode() = 0x51c7
}

private class SingleTouchNode : Modifier.Node(), PointerInputModifierNode {
    /** Fingers this element turned away, until they lift. */
    private val blocked = mutableSetOf<PointerId>()

    override fun onPointerEvent(pointerEvent: PointerEvent, pass: PointerEventPass, bounds: IntSize) {
        when (pass) {
            // Before anything inside or under it sees the touch.
            PointerEventPass.Initial -> pointerEvent.changes.forEach { change ->
                if (change.changedToDownIgnoreConsumed()) {
                    val held = TouchLock.pointer
                    when {
                        held == null -> {
                            TouchLock.pointer = change.id
                            TouchLock.holder = this
                        }
                        held != change.id -> {
                            blocked += change.id
                            change.consume()
                        }
                    }
                } else if (change.id in blocked) {
                    change.consume()
                }
            }
            PointerEventPass.Final -> pointerEvent.changes.forEach { change ->
                if (change.changedToUpIgnoreConsumed() || !change.pressed) {
                    blocked -= change.id
                    if (TouchLock.pointer == change.id) release()
                }
            }
            else -> Unit
        }
    }

    override fun onCancelPointerInput() {
        blocked.clear()
        if (TouchLock.holder === this) release()
    }

    override fun onDetach() {
        blocked.clear()
        if (TouchLock.holder === this) release()
    }

    private fun release() {
        TouchLock.pointer = null
        TouchLock.holder = null
    }
}
