package com.example.ui.components

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

enum class MatchSharedElementPart {
    CARD,
    AWAY_LOGO,
    HOME_LOGO
}

data class MatchSharedElementKey(
    val matchId: String,
    val part: MatchSharedElementPart
)

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

val LocalAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedMatchBounds(key: MatchSharedElementKey): Modifier {
    val sharedScope = LocalSharedTransitionScope.current
    val animatedScope = LocalAnimatedVisibilityScope.current
    return if (sharedScope != null && animatedScope != null) {
        with(sharedScope) {
            this@sharedMatchBounds.sharedBounds(
                sharedContentState = rememberSharedContentState(key = key),
                animatedVisibilityScope = animatedScope,
                resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds()
            )
        }
    } else {
        this
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedMatchElement(key: MatchSharedElementKey): Modifier {
    val sharedScope = LocalSharedTransitionScope.current
    val animatedScope = LocalAnimatedVisibilityScope.current
    return if (sharedScope != null && animatedScope != null) {
        with(sharedScope) {
            this@sharedMatchElement.sharedElement(
                sharedContentState = rememberSharedContentState(key = key),
                animatedVisibilityScope = animatedScope
            )
        }
    } else {
        this
    }
}

/**
 * Standard decelerate curve recommended for Android Predictive Back progress interpolation.
 */
val PredictiveBackDecelerateEasing = CubicBezierEasing(0f, 0f, 0f, 1f)

@Stable
class PredictiveBackGestureController {
    val rawProgress = Animatable(0f)
    var swipeEdge by mutableIntStateOf(BackEventCompat.EDGE_LEFT)
        private set
    var touchYDeltaFraction by mutableFloatStateOf(0f)
        private set

    suspend fun update(progress: Float, edge: Int, yDeltaFraction: Float) {
        swipeEdge = edge
        touchYDeltaFraction = yDeltaFraction.coerceIn(-1f, 1f)
        rawProgress.snapTo(progress.coerceIn(0f, 1f))
    }

    suspend fun animateBackToRest() {
        rawProgress.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
        touchYDeltaFraction = 0f
    }

    suspend fun animateOutToComplete() {
        rawProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    suspend fun resetImmediate() {
        rawProgress.snapTo(0f)
        touchYDeltaFraction = 0f
    }
}

/**
 * Applies Android 14-17 predictive back surface transforms (90% target scale, 8.dp margin
 * edge-aware X/Y shift, elevation, and dynamic rounded corners) using decelerated gesture progress.
 */
fun Modifier.predictiveBackSurface(
    controller: PredictiveBackGestureController,
    active: Boolean = true,
    maxScaleReduction: Float = 0.05f,
    cornerRadius: Dp = 20.dp
): Modifier = this.graphicsLayer {
    val raw = controller.rawProgress.value
    if (active && raw > 0.001f) {
        val p = PredictiveBackDecelerateEasing.transform(raw.coerceIn(0f, 1f))
        val scale = 1f - (p * maxScaleReduction)
        val marginPx = 8.dp.toPx()
        val maxXShift = ((size.width / 20f) - marginPx).coerceAtLeast(0f)
        val maxYShift = ((size.height / 20f) - marginPx).coerceAtLeast(0f)
        val direction = if (controller.swipeEdge == BackEventCompat.EDGE_LEFT) 1f else -1f
        scaleX = scale
        scaleY = scale
        translationX = direction * p * maxXShift
        translationY = controller.touchYDeltaFraction * p * maxYShift
        shadowElevation = 16.dp.toPx() * p
        shape = RoundedCornerShape(cornerRadius * p)
        clip = true
    }
}

/**
 * Predictive back container honoring Android 14-17 edge-swipe progress with spring rebound on cancel.
 */
@Composable
fun PredictiveBackContainer(
    onBack: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val controller = remember { PredictiveBackGestureController() }
    var viewportHeightPx by remember { mutableFloatStateOf(1f) }

    PredictiveBackHandler(enabled = enabled) { progressFlow: Flow<BackEventCompat> ->
        var initialTouchY: Float? = null
        try {
            progressFlow.collect { event ->
                if (initialTouchY == null) initialTouchY = event.touchY
                val yDelta = ((event.touchY - (initialTouchY ?: event.touchY)) /
                    (viewportHeightPx * 0.45f).coerceAtLeast(1f)).coerceIn(-1f, 1f)
                controller.update(
                    progress = event.progress,
                    edge = event.swipeEdge,
                    yDeltaFraction = yDelta
                )
            }
            onBack()
            scope.launch {
                controller.animateOutToComplete()
                controller.resetImmediate()
            }
        } catch (e: CancellationException) {
            scope.launch {
                controller.animateBackToRest()
            }
            throw e
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                if (size.height > 1f) viewportHeightPx = size.height
            }
            .predictiveBackSurface(controller = controller, active = enabled)
    ) {
        content()
    }
}
