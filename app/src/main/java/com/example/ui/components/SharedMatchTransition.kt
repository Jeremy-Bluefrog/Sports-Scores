package com.example.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }


/** Container transform: the tapped card itself expands into the match page. */
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Modifier.sharedMatchContainer(
    matchId: String,
    shape: Shape = RoundedCornerShape(28.dp)
): Modifier {
    if (matchId.isBlank()) return this
    val shared = LocalSharedTransitionScope.current ?: return this
    val animated = LocalAnimatedVisibilityScope.current ?: return this
    val motion = MaterialTheme.motionScheme
    val sharedSpring = motion.defaultSpatialSpec<Rect>()
    return with(shared) {
        this@sharedMatchContainer.sharedBounds(
            sharedContentState = rememberSharedContentState(key = "match-container-$matchId"),
            animatedVisibilityScope = animated,
            enter = fadeIn(motion.defaultEffectsSpec()),
            exit = fadeOut(motion.fastEffectsSpec()),
            boundsTransform = { _, _ -> sharedSpring },
            clipInOverlayDuringTransition = OverlayClip(shape),
            zIndexInOverlay = 0f
        )
    }
}

/** Shared element (logo) flying from card to detail hero above the morphing container. */
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Modifier.sharedMatchElement(matchId: String, part: String): Modifier {
    if (matchId.isBlank()) return this
    val shared = LocalSharedTransitionScope.current ?: return this
    val animated = LocalAnimatedVisibilityScope.current ?: return this
    val sharedSpring = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
    return with(shared) {
        this@sharedMatchElement.sharedElement(
            sharedContentState = rememberSharedContentState(key = "match-$part-$matchId"),
            animatedVisibilityScope = animated,
            boundsTransform = { _, _ -> sharedSpring },
            zIndexInOverlay = 2f
        )
    }
}

/** Shared bounds (team name / score) smoothly interpolating above the morphing container. */
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Modifier.sharedMatchBounds(matchId: String, part: String): Modifier {
    if (matchId.isBlank()) return this
    val shared = LocalSharedTransitionScope.current ?: return this
    val animated = LocalAnimatedVisibilityScope.current ?: return this
    val motion = MaterialTheme.motionScheme
    val sharedSpring = motion.defaultSpatialSpec<Rect>()
    return with(shared) {
        this@sharedMatchBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key = "match-$part-$matchId"),
            animatedVisibilityScope = animated,
            enter = fadeIn(motion.fastEffectsSpec()),
            exit = fadeOut(motion.fastEffectsSpec()),
            boundsTransform = { _, _ -> sharedSpring },
            zIndexInOverlay = 2f
        )
    }
}
