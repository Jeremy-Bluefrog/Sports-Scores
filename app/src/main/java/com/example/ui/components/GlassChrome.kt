package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeProgressive
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur

/**
 * Shared seamless progressive frosted-glass sticky header powered by Haze 2.3.
 * Reads animated blur and scrim alphas in the layer/draw phase so scrolling transitions
 * never trigger per-frame recompositions of header content.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ProgressiveGlassHeader(
    hazeState: HazeState,
    isScrolled: Boolean,
    modifier: Modifier = Modifier,
    blurRadius: Dp = 14.dp,
    tintAlpha: Float = 0.86f,
    content: @Composable ColumnScope.() -> Unit
) {
    val surfaceColor = MaterialTheme.colorScheme.background
    val blurAlphaState = animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "glass_header_blur_alpha"
    )
    val topScrimAlphaState = animateFloatAsState(
        targetValue = if (isScrolled) tintAlpha else 0.78f,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "glass_header_top_alpha"
    )
    val midScrimAlphaState = animateFloatAsState(
        targetValue = if (isScrolled) tintAlpha * 0.56f else 0.28f,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "glass_header_mid_alpha"
    )
    val shouldRenderBlur by remember {
        derivedStateOf { blurAlphaState.value > 0.005f }
    }
    val blurStyle = remember(blurRadius) {
        HazeBlurStyle {
            blurRadius(blurRadius)
            backgroundColor(Color.Transparent)
            noiseFactor(0.02f)
            progressive(
                HazeProgressive.verticalGradient(
                    startIntensity = 1f,
                    endIntensity = 0f
                )
            )
        }
    }

    Box(
        modifier = modifier.fillMaxWidth()
    ) {
        if (shouldRenderBlur) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = blurAlphaState.value }
                    .hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = blurStyle
                    )
            )
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                surfaceColor.copy(alpha = topScrimAlphaState.value),
                                surfaceColor.copy(alpha = midScrimAlphaState.value),
                                Color.Transparent
                            )
                        )
                    )
                }
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

/**
 * Seamless bottom progressive frosted-glass scrim powered by Haze 2.3.
 * Fades smoothly from 0f blur at the top edge down to strong frost at the bottom edge
 * without double-tinting or banding seams.
 */
@Composable
fun BoxScope.BottomProgressiveScrim(
    hazeState: HazeState? = null,
    extraHeight: Dp = 112.dp,
    blurRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val base = MaterialTheme.colorScheme.background
    val scrimBrush = remember(base) {
        Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                base.copy(alpha = 0.40f),
                base.copy(alpha = 0.88f)
            )
        )
    }
    val blurStyle = remember(blurRadius) {
        HazeBlurStyle {
            blurRadius(blurRadius)
            backgroundColor(Color.Transparent)
            noiseFactor(0.02f)
            progressive(
                HazeProgressive.verticalGradient(
                    startIntensity = 0f,
                    endIntensity = 1f
                )
            )
        }
    }
    Box(
        modifier = modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .height(navBarBottom + extraHeight)
            .then(
                if (hazeState != null) {
                    Modifier.hazeBlur(
                        input = HazeInput.Sources(hazeState),
                        style = blurStyle
                    )
                } else {
                    Modifier
                }
            )
            .background(scrimBrush)
    )
}
