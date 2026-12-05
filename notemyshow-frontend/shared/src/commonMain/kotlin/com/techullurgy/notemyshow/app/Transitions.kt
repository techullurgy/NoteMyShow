package com.techullurgy.notemyshow.app

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.navigation3.scene.Scene
import androidx.navigation3.runtime.NavKey

private const val DURATION = 320

/** Push: new screen slides in from the end while the old one recedes slightly. */
internal val forwardTransition: AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform = {
    (slideInHorizontally(tween(DURATION)) { it / 3 } + fadeIn(tween(DURATION))) togetherWith
        (scaleOut(tween(DURATION), targetScale = 0.96f) + fadeOut(tween(DURATION)))
}

/** Pop: the reverse of [forwardTransition]. */
internal val backTransition: AnimatedContentTransitionScope<Scene<NavKey>>.() -> ContentTransform = {
    fadeIn(tween(DURATION)) togetherWith (androidx.compose.animation.slideOutHorizontally(tween(DURATION)) { it / 3 } + fadeOut(tween(DURATION)))
}
