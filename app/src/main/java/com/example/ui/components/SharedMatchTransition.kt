package com.example.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
val LocalAnimatedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }


/** Container transform: the tapped card itself expands into the match page. */
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Modifier.sharedMatchContainer(matchId: String): Modifier {
    val shared = LocalSharedTransitionScope.current ?: return this
    val animated = LocalAnimatedVisibilityScope.current ?: return this
    val sharedSpring = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.geometry.Rect>()
    return with(shared) {
        this@sharedMatchContainer.sharedBounds(
            sharedContentState = rememberSharedContentState(key = "match-container-$matchId"),
            animatedVisibilityScope = animated,
            boundsTransform = { _, _ -> sharedSpring },
            clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(28.dp))
        )
    }
}

/** Shared element (logo / team name / score) flying from card to detail hero. */
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Modifier.sharedMatchElement(matchId: String, part: String): Modifier {
    val shared = LocalSharedTransitionScope.current ?: return this
    val animated = LocalAnimatedVisibilityScope.current ?: return this
    val sharedSpring = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.geometry.Rect>()
    // Only the visible (entering/entered) copy should claim the element,
    // so a card still composed underneath doesn't fight the detail hero.
    return with(shared) {
        this@sharedMatchElement.sharedElement(
            sharedContentState = rememberSharedContentState(key = "match-$part-$matchId"),
            animatedVisibilityScope = animated,
            boundsTransform = { _, _ -> sharedSpring }
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Modifier.sharedMatchBounds(matchId: String, part: String): Modifier {
    val shared = LocalSharedTransitionScope.current ?: return this
    val animated = LocalAnimatedVisibilityScope.current ?: return this
    val sharedSpring = MaterialTheme.motionScheme.defaultSpatialSpec<androidx.compose.ui.geometry.Rect>()
    return with(shared) {
        this@sharedMatchBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key = "match-$part-$matchId"),
            animatedVisibilityScope = animated,
            boundsTransform = { _, _ -> sharedSpring }
        )
    }
}
