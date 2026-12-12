package io.baseui.catalog.android

import android.app.UiAutomation
import android.graphics.Point
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent

/** One finger that can press, wait, move along a path and rest before it lifts. UiDevice.swipe can do none of that. */
internal class Finger(private val automation: UiAutomation) {
    fun drag(points: List<Point>, hold: Long, steps: Int, settle: Boolean) {
        val down = SystemClock.uptimeMillis()
        fun send(action: Int, x: Float, y: Float) {
            val event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action, x, y, 0)
            event.source = InputDevice.SOURCE_TOUCHSCREEN
            automation.injectInputEvent(event, true)
            event.recycle()
        }
        send(MotionEvent.ACTION_DOWN, points[0].x.toFloat(), points[0].y.toFloat())
        SystemClock.sleep(hold)
        points.zipWithNext { from, to ->
            repeat(steps) {
                val share = (it + 1f) / steps
                send(MotionEvent.ACTION_MOVE, from.x + (to.x - from.x) * share, from.y + (to.y - from.y) * share)
                SystemClock.sleep(10)
            }
        }
        val end = points.last()
        if (settle) {
            // A finger that rests before it lifts leaves no speed behind.
            repeat(8) {
                SystemClock.sleep(20)
                send(MotionEvent.ACTION_MOVE, end.x.toFloat(), end.y + it % 2f)
            }
        }
        send(MotionEvent.ACTION_UP, end.x.toFloat(), end.y.toFloat())
    }
}
