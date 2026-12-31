package com.example.ui.components

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Standard decelerate curve recommended by Android for Predictive Back surface preview progress.
 */
val PredictiveBackDecelerateEasing = CubicBezierEasing(0f, 0f, 0f, 1f)

/**
 * SystemUI-aligned easing for Predictive Back commit completion without awkward bounce.
 */
val PredictiveBackSystemExitEasing = CubicBezierEasing(0.1f, 0.1f, 0f, 1f)

private const val PREDICTIVE_BACK_COMMIT_HAPTIC_THRESHOLD = 0.18f
private const val PREDICTIVE_BACK_RESET_HAPTIC_THRESHOLD = 0.10f

@Stable
class PredictiveBackGestureController {
    val rawProgress = Animatable(0f)

    var swipeEdge by mutableIntStateOf(BackEventCompat.EDGE_LEFT)
        private set

    var touchYDeltaFraction by mutableFloatStateOf(0f)
        private set

    var isGestureActive by mutableStateOf(false)
        private set

    var generation by mutableIntStateOf(0)
        private set

    private var thresholdHapticFired = false

    fun beginGesture(): Int {
        generation += 1
        isGestureActive = true
        thresholdHapticFired = false
        return generation
    }

    fun endGesture() {
        isGestureActive = false
    }

    suspend fun update(
        progress: Float,
        edge: Int,
        yDeltaFraction: Float,
        haptic: HapticFeedback? = null
    ) {
        val clamped = progress.coerceIn(0f, 1f)
        swipeEdge = edge
        touchYDeltaFraction = yDeltaFraction.coerceIn(-1f, 1f)
        rawProgress.snapTo(clamped)

        if (haptic != null) {
            if (!thresholdHapticFired && clamped >= PREDICTIVE_BACK_COMMIT_HAPTIC_THRESHOLD) {
                thresholdHapticFired = true
                haptic.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
            } else if (thresholdHapticFired && clamped < PREDICTIVE_BACK_RESET_HAPTIC_THRESHOLD) {
                thresholdHapticFired = false
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }

    /**
     * Collects a predictive back [progressFlow] with normalized Y-delta and subtle haptic detent.
     */
    suspend fun collectProgress(
        progressFlow: Flow<BackEventCompat>,
        viewportHeightPx: Float,
        haptic: HapticFeedback? = null,
        yDeltaScale: Float = 0.45f,
        onProgress: (raw: Float, eased: Float) -> Unit = { _, _ -> }
    ) {
        val safeRange = (viewportHeightPx * yDeltaScale).coerceAtLeast(1f)
        var initialTouchY: Float? = null
        progressFlow.collect { event ->
            val startY = initialTouchY ?: event.touchY.also { initialTouchY = it }
            val raw = event.progress.coerceIn(0f, 1f)
            val eased = PredictiveBackDecelerateEasing.transform(raw)
            val yDelta = ((event.touchY - startY) / safeRange).coerceIn(-1f, 1f)
            update(
                progress = raw,
                edge = event.swipeEdge,
                yDeltaFraction = yDelta,
                haptic = haptic
            )
            onProgress(raw, eased)
        }
    }

    suspend fun animateBackToRest() {
        isGestureActive = false
        thresholdHapticFired = false
        rawProgress.animateTo(
            targetValue = 0f,
            animationSpec = MotionScheme.expressive().defaultSpatialSpec()
        )
        touchYDeltaFraction = 0f
    }

    suspend fun animateOutToComplete(durationMillis: Int = 190) {
        isGestureActive = false
        thresholdHapticFired = false
        rawProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = durationMillis,
                easing = PredictiveBackSystemExitEasing
            )
        )
    }

    suspend fun resetIfGeneration(expectedGeneration: Int) {
        if (generation == expectedGeneration && !isGestureActive) {
            rawProgress.snapTo(0f)
            touchYDeltaFraction = 0f
            thresholdHapticFired = false
        }
    }

    suspend fun resetImmediate() {
        isGestureActive = false
        thresholdHapticFired = false
        rawProgress.snapTo(0f)
        touchYDeltaFraction = 0f
    }
}

/**
 * Applies Android 14–17 predictive back surface transforms (90% target scale by default,
 * exact 8.dp edge-margin shift math derived from [maxScaleReduction], elevation, and rounded corners)
 * using decelerated gesture progress.
 */
fun Modifier.predictiveBackSurface(
    controller: PredictiveBackGestureController,
    active: Boolean = true,
    maxScaleReduction: Float = 0.10f,
    cornerRadius: Dp = 28.dp,
    shadowElevationDp: Dp = 20.dp
): Modifier = this.graphicsLayer {
    val raw = controller.rawProgress.value
    if (active && raw > 0.001f) {
        val p = PredictiveBackDecelerateEasing.transform(raw.coerceIn(0f, 1f))
        val clampedReduction = maxScaleReduction.coerceIn(0f, 0.5f)
        val scale = 1f - (p * clampedReduction)
        val marginPx = 8.dp.toPx()
        // Derive shift strictly from the space opened by scaling so the opposite edge never clips.
        val maxXShift = ((size.width * clampedReduction * 0.5f) - marginPx).coerceAtLeast(0f)
        val maxYShift = ((size.height * clampedReduction * 0.5f) - marginPx).coerceAtLeast(0f)
        val direction = if (controller.swipeEdge == BackEventCompat.EDGE_LEFT) 1f else -1f
        scaleX = scale
        scaleY = scale
        translationX = direction * p * maxXShift
        translationY = controller.touchYDeltaFraction * p * maxYShift
        shadowElevation = shadowElevationDp.toPx() * p
        shape = RoundedCornerShape(cornerRadius * p)
        clip = true
    }
}

/**
 * Applies subtle depth parallax and a lifting tonal scrim to the underlying destination revealed
 * during an active predictive back gesture.
 */
fun Modifier.predictiveBackEnterSurface(
    controller: PredictiveBackGestureController,
    active: Boolean = true,
    initialScale: Float = 0.96f,
    parallaxFraction: Float = 0.03f,
    scrimColor: Color = Color.Black,
    maxScrimAlpha: Float = 0.22f
): Modifier = this
    .graphicsLayer {
        val raw = controller.rawProgress.value
        if (active && raw > 0.001f) {
            val p = PredictiveBackDecelerateEasing.transform(raw.coerceIn(0f, 1f))
            val scale = initialScale + ((1f - initialScale) * p)
            val direction = if (controller.swipeEdge == BackEventCompat.EDGE_LEFT) 1f else -1f
            scaleX = scale
            scaleY = scale
            translationX = -direction * size.width * parallaxFraction * (1f - p)
        }
    }
    .drawWithContent {
        drawContent()
        val raw = controller.rawProgress.value
        if (active && raw > 0.001f) {
            val p = PredictiveBackDecelerateEasing.transform(raw.coerceIn(0f, 1f))
            val scrimAlpha = (maxScrimAlpha * (1f - p)).coerceIn(0f, maxScrimAlpha)
            if (scrimAlpha > 0.001f) {
                drawRect(color = scrimColor.copy(alpha = scrimAlpha))
            }
        }
    }

/**
 * Predictive back container honoring Android 14–17 edge-swipe progress with haptic detent,
 * non-bouncy commit completion, and spring rebound on cancel.
 */
@Composable
fun PredictiveBackContainer(
    onBack: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val controller = remember { PredictiveBackGestureController() }
    var viewportHeightPx by remember { mutableFloatStateOf(1f) }

    PredictiveBackHandler(enabled = enabled) { progressFlow: Flow<BackEventCompat> ->
        val gen = controller.beginGesture()
        try {
            controller.collectProgress(
                progressFlow = progressFlow,
                viewportHeightPx = viewportHeightPx,
                haptic = haptic
            )
            controller.endGesture()
            onBack()
            scope.launch {
                controller.animateOutToComplete()
                controller.resetIfGeneration(gen)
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
