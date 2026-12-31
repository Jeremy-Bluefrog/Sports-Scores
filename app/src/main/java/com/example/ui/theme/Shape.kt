package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Material 3 Expressive corner-radius scale (m3.material.io/styles/shape):
// extraSmall 4, small 8, medium 12, large 16, largeIncreased 20,
// extraLarge 28, extraLargeIncreased 32, extraExtraLarge 48, full = pill.
// Compose Shapes has five slots, mapped to the tokens this app uses:
// extraSmall = small 8 (inner/segmented corners, chips),
// small = medium 12 (inner cards, thumbnails),
// medium = largeIncreased 20 (match cards, banners),
// large = extraLarge 28 (hero, dialogs, segmented outer corners),
// extraLarge = extraLargeIncreased 32 (bottom sheets).
// Every RoundedCornerShape in the app snaps to 8/12/20/28/32; nested
// elements keep a smaller radius than their container. Spacing/padding
// snap to 2/4/6/8/12/16/20/24/32 by role, element sizes to
// 8/14/16/18/20/22/24/26/28/32/36/40/44/48/56/60/64/72/88/96.
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val PulseSportShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp)
)
