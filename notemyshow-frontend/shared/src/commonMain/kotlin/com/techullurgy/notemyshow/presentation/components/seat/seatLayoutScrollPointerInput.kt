package com.techullurgy.notemyshow.presentation.components.seat

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.splineBasedDecay
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChangeIgnoreConsumed
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

internal fun Modifier.seatLayoutScrollPointerInput(
    viewportSize: IntSize,
    contentSize: IntSize,
    onScrollStart: () -> Unit,
    onScrollEnd: () -> Unit,
    onOffsetPositionChange: (Offset) -> Unit,
): Modifier {
    return this then composed {
        val animatable = remember { Animatable(Offset.Zero, Offset.VectorConverter) }

        LaunchedEffect(viewportSize, contentSize) {
            animatable.apply {
                val maxX = maxOf(0,contentSize.width - viewportSize.width)
                val maxY = maxOf(0,contentSize.height - viewportSize.height)

                updateBounds(
                    lowerBound = Offset(-maxX.toFloat(), -maxY.toFloat()),
                    upperBound = Offset.Zero
                )
            }
        }

        LaunchedEffect(Unit) {
            snapshotFlow { animatable.value }.collectLatest {
                onOffsetPositionChange(it)
            }
        }

        pointerInput(Unit) {
            val decay = splineBasedDecay<Offset>(this)

            coroutineScope {
                while (true) {
                    val velocityTracker = VelocityTracker()

                    var isDragStarted = false

                    awaitPointerEventScope {
                        // Detect Touch-Down
                        val pointerId = awaitFirstDown(false).id
                        drag(pointerId) { change ->
                            change.consume()
                            val dragAmount = change.positionChangeIgnoreConsumed()

                            if(!isDragStarted) {
                                isDragStarted = true
                                onScrollStart()
                            }

                            launch { animatable.snapTo(animatable.value + dragAmount) }

                            velocityTracker.addPosition(
                                change.uptimeMillis,
                                change.position
                            )
                        }
                    }

                    try {
                        val velocity = velocityTracker.calculateVelocity()

                        launch {
                            animatable.animateDecay(
                                initialVelocity = Offset(velocity.x, velocity.y),
                                animationSpec = decay
                            )
                        }
                    } finally {
                        if(isDragStarted) {
                            onScrollEnd()
                        }
                    }
                }
            }
        }
    }
}