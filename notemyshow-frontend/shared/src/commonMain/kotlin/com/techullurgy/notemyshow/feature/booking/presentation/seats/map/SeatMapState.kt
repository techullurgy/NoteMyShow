package com.techullurgy.notemyshow.feature.booking.presentation.seats.map

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.VectorConverter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize

/**
 * Pan state of the seat map. Scroll offset lives here (not in a ViewModel) so panning only
 * re-runs placement and minimap drawing, never composition.
 *
 * Viewport/content sizes are plain fields written by the measure pass and read only by gesture
 * handlers and draw code, which avoids backwards snapshot writes during layout.
 */
@Stable
class SeatMapState internal constructor(initial: Offset) {

    private val animatable = Animatable(initial, Offset.VectorConverter)

    /** Current pan offset (<= 0 on both axes). Reading it subscribes the caller. */
    val offset: Offset get() = animatable.value

    var isDragging: Boolean by mutableStateOf(false)
        internal set

    /** True while the user drags or a fling is settling; drives the minimap. */
    val isPanning: Boolean get() = isDragging || animatable.isRunning

    internal var viewport: IntSize = IntSize.Zero
    internal var content: IntSize = IntSize.Zero

    private val minOffset: Offset
        get() = Offset(
            -(content.width - viewport.width).coerceAtLeast(0).toFloat(),
            -(content.height - viewport.height).coerceAtLeast(0).toFloat(),
        )

    /** Offset limited to the current bounds; used by placement when the window was resized. */
    internal fun clampedOffset(): Offset = offset.clampTo(minOffset)

    internal suspend fun scrollBy(delta: Offset) {
        animatable.updateBounds(minOffset, Offset.Zero)
        animatable.snapTo((clampedOffset() + delta).clampTo(minOffset))
    }

    internal suspend fun fling(velocity: Offset, decay: DecayAnimationSpec<Offset>) {
        animatable.updateBounds(minOffset, Offset.Zero)
        animatable.animateDecay(velocity, decay)
    }

    internal suspend fun stop() = animatable.stop()

    /** Brings a grid point (in content pixels) to the middle of the viewport. */
    suspend fun centerOn(point: Offset) {
        val target = Offset(viewport.width / 2f - point.x, viewport.height / 2f - point.y).clampTo(minOffset)
        animatable.updateBounds(minOffset, Offset.Zero)
        animatable.animateTo(target)
    }

    private fun Offset.clampTo(min: Offset) = Offset(x.coerceIn(min.x, 0f), y.coerceIn(min.y, 0f))

    companion object {
        val Saver = listSaver<SeatMapState, Float>(
            save = { listOf(it.offset.x, it.offset.y) },
            restore = { SeatMapState(Offset(it[0], it[1])) },
        )
    }
}

@Composable
fun rememberSeatMapState(key: String): SeatMapState =
    rememberSaveable(key, saver = SeatMapState.Saver) { SeatMapState(Offset.Zero) }
