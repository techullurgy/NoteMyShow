package com.techullurgy.notemyshow.feature.booking.presentation.seats.map

import androidx.compose.animation.splineBasedDecay
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Free 2D panning with fling for the seat map, plus mouse-wheel scrolling on desktop/web.
 * Implemented as a [Modifier.Node] (no `composed`), and only claims the gesture once touch slop
 * is passed so seat taps still reach the seats.
 */
internal fun Modifier.seatMapGestures(state: SeatMapState): Modifier = this then SeatMapGesturesElement(state)

private data class SeatMapGesturesElement(val state: SeatMapState) : ModifierNodeElement<SeatMapGesturesNode>() {
    override fun create() = SeatMapGesturesNode(state)
    override fun update(node: SeatMapGesturesNode) = node.update(state)
    override fun InspectorInfo.inspectableProperties() {
        name = "seatMapGestures"
    }
}

private class SeatMapGesturesNode(private var state: SeatMapState) : DelegatingNode(), PointerInputModifierNode {

    private val pointerInput = delegate(SuspendingPointerInputModifierNode { handleGestures() })

    fun update(newState: SeatMapState) {
        if (newState !== state) {
            state = newState
            pointerInput.resetPointerInputHandler()
        }
    }

    override fun onPointerEvent(pointerEvent: PointerEvent, pass: PointerEventPass, bounds: IntSize) {
        if (pass == PointerEventPass.Main && pointerEvent.type == PointerEventType.Scroll) {
            val change = pointerEvent.changes.firstOrNull() ?: return
            val wheel = change.scrollDelta
            // Shift + wheel (or a horizontal wheel) pans sideways.
            val delta = if (pointerEvent.keyboardModifiers.isShiftPressed) Offset(-wheel.y, 0f) else Offset(-wheel.x, -wheel.y)
            coroutineScope.launch { state.scrollBy(delta * WHEEL_STEP) }
            change.consume()
            return
        }
        pointerInput.onPointerEvent(pointerEvent, pass, bounds)
    }

    override fun onCancelPointerInput() = pointerInput.onCancelPointerInput()

    private suspend fun androidx.compose.ui.input.pointer.PointerInputScope.handleGestures() = coroutineScope {
        val decay = splineBasedDecay<Offset>(this@handleGestures)
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            launch { state.stop() }
            val tracker = VelocityTracker().apply { addPosition(down.uptimeMillis, down.position) }
            var overSlop = Offset.Zero
            val start = awaitTouchSlopOrCancellation(down.id) { change, over ->
                change.consume()
                overSlop = over
            } ?: return@awaitEachGesture

            state.isDragging = true
            launch { state.scrollBy(overSlop) }
            val completed = drag(start.id) { change ->
                tracker.addPosition(change.uptimeMillis, change.position)
                val delta = change.positionChange()
                change.consume()
                launch { state.scrollBy(delta) }
            }
            state.isDragging = false
            if (completed) {
                val v = tracker.calculateVelocity()
                launch { state.fling(Offset(v.x, v.y), decay) }
            }
        }
    }

    private companion object {
        const val WHEEL_STEP = 48f
    }
}
