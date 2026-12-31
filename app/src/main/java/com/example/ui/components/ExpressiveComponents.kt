package com.example.ui.components

import android.provider.Settings
import androidx.core.graphics.toColorInt
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pool
import androidx.compose.material.icons.rounded.Sports
import androidx.compose.material.icons.rounded.SportsBaseball
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.SportsFootball
import androidx.compose.material.icons.rounded.SportsGolf
import androidx.compose.material.icons.rounded.SportsHockey
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.SportsMotorsports
import androidx.compose.material.icons.rounded.SportsRugby
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.SportsTennis
import androidx.compose.material.icons.rounded.SportsVolleyball
import androidx.compose.material.icons.rounded.Stadium
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.util.LiveScoreHaptics
import com.example.util.LocalLiveHapticsEnabled
import com.example.util.ScoreHapticCue
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.MatchItem
import com.example.data.model.MatchStatus
import com.example.data.model.SportCategory
import com.example.data.model.SportLeague
import com.example.data.model.TeamInfo
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.extraStrings
import com.example.ui.i18n.localizedLabel
import com.example.ui.i18n.localizedShortName
import com.example.ui.theme.ClockMonoStyle
import com.example.ui.theme.ScoreDisplayLarge
import com.example.ui.theme.ScoreDisplayMedium

private val avatarWhitespaceRegex = Regex("\\s+")

fun leagueIcon(league: SportLeague): ImageVector = when (league.category) {
    SportCategory.ALL -> Icons.Rounded.Stadium
    SportCategory.BASKETBALL -> Icons.Rounded.SportsBasketball
    SportCategory.SOCCER -> Icons.Rounded.SportsSoccer
    SportCategory.BASEBALL -> Icons.Rounded.SportsBaseball
    SportCategory.FOOTBALL -> Icons.Rounded.SportsFootball
    SportCategory.HOCKEY -> Icons.Rounded.SportsHockey
    SportCategory.TENNIS -> Icons.Rounded.SportsTennis
    SportCategory.GOLF -> Icons.Rounded.SportsGolf
    SportCategory.MMA -> Icons.Rounded.SportsMma
    SportCategory.RACING -> Icons.Rounded.SportsMotorsports
    SportCategory.VOLLEYBALL -> Icons.Rounded.SportsVolleyball
    SportCategory.RUGBY -> Icons.Rounded.SportsRugby
    SportCategory.LACROSSE -> Icons.Rounded.Sports
    SportCategory.AQUATICS -> Icons.Rounded.Pool
    SportCategory.CRICKET -> Icons.Rounded.SportsCricket
}

private val segmentedSingleShape = RoundedCornerShape(28.dp)
private val segmentedFirstShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
private val segmentedLastShape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 28.dp, bottomEnd = 28.dp)
private val segmentedMiddleShape = RoundedCornerShape(8.dp)

fun segmentedListItemShape(index: Int, count: Int): RoundedCornerShape = when {
    count <= 1 -> segmentedSingleShape
    index == 0 -> segmentedFirstShape
    index == count - 1 -> segmentedLastShape
    else -> segmentedMiddleShape
}

private val teamAccentCache = java.util.concurrent.ConcurrentHashMap<String, Color>()

fun parseTeamAccent(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    val key = hex.trimStart('#').uppercase(java.util.Locale.ROOT)
    teamAccentCache[key]?.let { return it }
    val parsed = runCatching { Color("#$key".toColorInt()) }.getOrNull() ?: return fallback
    if (teamAccentCache.size < 256) teamAccentCache[key] = parsed
    return parsed
}

@Composable
fun readableTeamAccent(hex: String?, fallback: Color): Color {
    val raw = parseTeamAccent(hex, fallback)
    val bg = MaterialTheme.colorScheme.background
    val bgLum = bg.red * 0.299f + bg.green * 0.587f + bg.blue * 0.114f
    val colorLum = raw.red * 0.299f + raw.green * 0.587f + raw.blue * 0.114f
    return when {
        bgLum < 0.5f && colorLum < 0.18f -> androidx.compose.ui.graphics.lerp(raw, Color.White, 0.45f)
        bgLum >= 0.5f && colorLum > 0.78f -> androidx.compose.ui.graphics.lerp(raw, Color.Black, 0.42f)
        else -> raw
    }
}

fun contrastOnAccent(accent: Color): Color {
    val lum = accent.red * 0.299f + accent.green * 0.587f + accent.blue * 0.114f
    return if (lum > 0.56f) Color(0xFF101318) else Color.White
}

@Composable
fun TeamLogoBadge(
    team: TeamInfo,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val parsedColor = parseTeamAccent(team.colorHex, MaterialTheme.colorScheme.secondary)
    val context = LocalContext.current
    var fallbackStage by remember(team.logoUrl, team.fallbackLogoUrl) { mutableIntStateOf(0) }
    val primaryLogoUrl = normalizeHttpsUrl(team.logoUrl)
    val secondaryLogoUrl = normalizeHttpsUrl(team.fallbackLogoUrl)
        ?.takeIf { it != primaryLogoUrl }
    val activeUrl = when (fallbackStage) {
        0 -> primaryLogoUrl ?: secondaryLogoUrl
        1 -> if (primaryLogoUrl != null) secondaryLogoUrl else null
        else -> null
    }
    val isPortrait = activeUrl?.contains("/headshots/") == true

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                if (isPortrait) {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.50f)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (activeUrl != null) {
            val request = remember(activeUrl, context, size) {
                ImageRequest.Builder(context)
                    .data(activeUrl)
                    .size((size.value * 3).toInt().coerceIn(96, 384))
                    .crossfade(150)
                    .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                    .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = "${team.shortName} ${stringResource(R.string.cd_team_logo)}",
                onError = { fallbackStage++ },
                alignment = if (isPortrait) Alignment.TopCenter else Alignment.Center,
                modifier = if (isPortrait) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier
                        .fillMaxSize()
                        .padding((size * 0.14f).coerceAtLeast(4.dp))
                },
                contentScale = if (isPortrait) ContentScale.Crop else ContentScale.Fit
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(parsedColor.copy(alpha = 0.24f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = team.abbreviation.take(3),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2
                )
            }
        }
    }
}

private val failedAvatarUrls: MutableSet<String> = java.util.concurrent.ConcurrentHashMap.newKeySet()

private fun normalizeHttpsUrl(raw: String?): String? {
    val trimmed = raw?.trim().orEmpty()
    return when {
        trimmed.startsWith("https://", ignoreCase = true) -> trimmed
        trimmed.startsWith("http://", ignoreCase = true) -> "https://" + trimmed.substring(7)
        trimmed.startsWith("//") -> "https:$trimmed"
        else -> null
    }
}

@Composable
fun PlayerAvatar(
    playerName: String,
    headshotUrl: String?,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier,
    headshotUrls: List<String> = emptyList(),
    fallbackLogoUrl: String? = null,
    teamColorHex: String? = null,
    jerseyNumber: String? = null
) {
    val context = LocalContext.current
    val candidates = remember(headshotUrl, headshotUrls, fallbackLogoUrl) {
        buildList {
            normalizeHttpsUrl(headshotUrl)?.let { add(it) }
            headshotUrls.forEach { normalizeHttpsUrl(it)?.let { u -> if (u !in this) add(u) } }
            normalizeHttpsUrl(fallbackLogoUrl)?.let { if (it !in this) add(it) }
        }
    }
    var attemptIdx by remember(candidates) {
        mutableIntStateOf(
            candidates.indexOfFirst { it !in failedAvatarUrls }.let { if (it == -1) candidates.size else it }
        )
    }
    val activeUrl = candidates.getOrNull(attemptIdx)
    val isTeamOrFlag = activeUrl != null &&
        normalizeHttpsUrl(fallbackLogoUrl) == activeUrl &&
        !activeUrl.contains("/headshots/")

    val initials = remember(playerName) {
        playerName.trim().split(avatarWhitespaceRegex).filter { it.isNotEmpty() }
            .take(2).joinToString("") { it.first().uppercase(java.util.Locale.ROOT) }.ifBlank { "?" }
    }
    val accentColor = if (!teamColorHex.isNullOrBlank()) {
        readableTeamAccent(teamColorHex, MaterialTheme.colorScheme.primary)
    } else {
        MaterialTheme.colorScheme.primary
    }

    Surface(
        shape = CircleShape,
        color = accentColor.copy(alpha = 0.16f),
        modifier = modifier.size(size)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.24f),
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (activeUrl != null) {
                val request = remember(activeUrl, context, size) {
                    ImageRequest.Builder(context)
                        .data(activeUrl)
                        .size((size.value * 3).toInt().coerceIn(96, 320))
                        .crossfade(150)
                        .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                        .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                        .build()
                }
                AsyncImage(
                    model = request,
                    contentDescription = playerName,
                    onError = {
                        if (failedAvatarUrls.size < 512) failedAvatarUrls.add(activeUrl)
                        var next = attemptIdx + 1
                        while (next < candidates.size && candidates[next] in failedAvatarUrls) next++
                        attemptIdx = next
                    },
                    alignment = if (isTeamOrFlag) Alignment.Center else Alignment.TopCenter,
                    modifier = if (isTeamOrFlag) {
                        Modifier
                            .fillMaxSize()
                            .padding((size * 0.18f).coerceAtLeast(4.dp))
                    } else {
                        Modifier.fillMaxSize()
                    },
                    contentScale = if (isTeamOrFlag) ContentScale.Fit else ContentScale.Crop
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val badgeText = jerseyNumber?.takeIf { it.isNotBlank() && it.length <= 3 }?.let { "#$it" }
                    if (badgeText != null && size >= 38.dp) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    } else {
                        Text(
                            text = initials,
                            style = if (size >= 48.dp) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = accentColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

/** True unless the user turned system animations off (animator scale 0). */
@Composable
fun rememberAnimationsEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        }.getOrDefault(true)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PulsingLiveDot(
    size: Dp = 6.dp,
    color: Color = MaterialTheme.colorScheme.error,
    modifier: Modifier = Modifier
) {
    // Respect the system animator scale: with animations off the dot stays
    // static and no infinite transition keeps frames running for every card.
    val animationsEnabled = rememberAnimationsEnabled()
    if (!animationsEnabled) {
        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
        return
    }
    val motion = MaterialTheme.motionScheme
    // Spring (motionScheme) loops via Animatable: infiniteRepeatable only
    // accepts duration-based specs, so drive the pulse with spring animateTo.
    val haloProgress = remember { Animatable(0f) }
    val coreBreath = remember { Animatable(0.86f) }
    LaunchedEffect(Unit) {
        launch {
            while (true) {
                haloProgress.snapTo(0f)
                haloProgress.animateTo(1f, motion.slowEffectsSpec())
            }
        }
        launch {
            while (true) {
                coreBreath.animateTo(1.08f, motion.defaultEffectsSpec())
                coreBreath.animateTo(0.86f, motion.defaultEffectsSpec())
            }
        }
    }
    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                val p = haloProgress.value
                val baseRadius = this.size.minDimension * 0.5f
                drawCircle(
                    color = color.copy(alpha = (1f - p) * 0.52f),
                    radius = baseRadius * (1f + p * 1.45f)
                )
            }
            .graphicsLayer {
                val s = coreBreath.value
                scaleX = s
                scaleY = s
            }
            .clip(CircleShape)
            .background(color)
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AnimatedFollowBellIcon(
    isFollowed: Boolean,
    contentDescription: String,
    activeTint: Color = MaterialTheme.colorScheme.primary,
    inactiveTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    iconSize: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    val motion = MaterialTheme.motionScheme
    val wiggle = remember { Animatable(0f) }
    val popScale = remember { Animatable(1f) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(isFollowed) {
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        if (isFollowed) {
            popScale.animateTo(1.2f, motion.fastSpatialSpec())
            wiggle.animateTo(-18f, motion.fastSpatialSpec())
            wiggle.animateTo(14f, motion.fastSpatialSpec())
            wiggle.animateTo(-7f, motion.fastSpatialSpec())
            wiggle.animateTo(0f, motion.fastSpatialSpec())
            popScale.animateTo(1f, motion.fastSpatialSpec())
        } else {
            popScale.animateTo(0.84f, motion.fastSpatialSpec())
            popScale.animateTo(1f, motion.fastSpatialSpec())
        }
    }

    val tint by animateColorAsState(
        targetValue = if (isFollowed) activeTint else inactiveTint,
        animationSpec = motion.fastEffectsSpec(),
        label = "follow_bell_tint"
    )

    AnimatedContent(
        targetState = isFollowed,
        transitionSpec = {
            (scaleIn(motion.fastSpatialSpec(), initialScale = 0.65f) + fadeIn(motion.fastEffectsSpec()))
                .togetherWith(scaleOut(motion.fastSpatialSpec(), targetScale = 0.65f) + fadeOut(motion.fastEffectsSpec()))
        },
        label = "follow_bell_icon",
        modifier = modifier.graphicsLayer {
            scaleX = popScale.value
            scaleY = popScale.value
            rotationZ = wiggle.value
        }
    ) { followed ->
        Icon(
            imageVector = if (followed) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun PulsingLivePill(
    label: String = "LIVE",
    modifier: Modifier = Modifier
) {
    val liveColor = MaterialTheme.colorScheme.error
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(liveColor.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        PulsingLiveDot(size = 8.dp, color = liveColor)
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = liveColor,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Visible
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RollingScoreText(
    scoreText: String,
    isLeading: Boolean,
    isHero: Boolean = false,
    animate: Boolean = true,
    triggerHaptics: Boolean = false,
    isGoalSport: Boolean = false,
    accentFlash: Color = MaterialTheme.colorScheme.primary,
    color: Color = if (isLeading) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
    style: androidx.compose.ui.text.TextStyle = if (isHero) ScoreDisplayLarge else ScoreDisplayMedium,
    modifier: Modifier = Modifier
) {
    val animationsEnabled = rememberAnimationsEnabled()
    val effectiveAnimate = animate && animationsEnabled
    if (!effectiveAnimate) {
        Text(
            text = scoreText,
            style = style,
            color = color,
            maxLines = 1,
            softWrap = false,
            modifier = modifier
        )
        return
    }
    val motion = MaterialTheme.motionScheme
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val liveHapticsEnabled = LocalLiveHapticsEnabled.current
    val bumpScale = remember { Animatable(1f) }
    val flashAmount = remember { Animatable(0f) }
    var lastSeen by remember { mutableStateOf(scoreText) }
    var isGoingUp by remember { mutableStateOf(true) }

    LaunchedEffect(scoreText) {
        if (scoreText != lastSeen) {
            val prevNum = lastSeen.trim().toDoubleOrNull()
            val nextNum = scoreText.trim().toDoubleOrNull()
            val delta = if (prevNum != null && nextNum != null) nextNum - prevNum else 0.0
            isGoingUp = delta >= 0.0
            lastSeen = scoreText

            if (triggerHaptics && liveHapticsEnabled && delta > 0.0) {
                val cue = if (isGoalSport || delta >= 3.0) ScoreHapticCue.GOAL else ScoreHapticCue.TICK
                LiveScoreHaptics.play(context, cue, haptics)
            }

            // Parallel GPU-only spring bump + tonal flash bloom
            launch {
                flashAmount.snapTo(1f)
                flashAmount.animateTo(0f, motion.slowEffectsSpec())
            }
            launch {
                val peak = if (isGoalSport && delta > 0.0) 1.28f else if (isHero) 1.22f else 1.18f
                bumpScale.animateTo(peak, motion.fastSpatialSpec())
                bumpScale.animateTo(1f, motion.defaultSpatialSpec())
            }
        }
    }

    val effectiveColor = lerpColor(color, accentFlash, flashAmount.value * 0.9f)
    val trimmed = remember(scoreText) { scoreText.trim() }
    val isPureDigits = remember(trimmed) { trimmed.isNotEmpty() && trimmed.all { it.isDigit() } }
    val dir = if (isGoingUp) 1 else -1

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer {
                val s = bumpScale.value
                scaleX = s
                scaleY = s
            }
            .drawBehind {
                val glow = flashAmount.value
                if (glow > 0.01f) {
                    val radius = (size.maxDimension * (0.72f + (1f - glow) * 0.35f)).coerceAtLeast(18f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentFlash.copy(alpha = glow * 0.36f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                }
            }
    ) {
        if (isPureDigits) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clipToBounds()
            ) {
                val len = trimmed.length
                for (index in 0 until len) {
                    val ch = trimmed[index]
                    val slotFromRight = len - 1 - index
                    key(slotFromRight) {
                        AnimatedContent(
                            targetState = ch,
                            transitionSpec = {
                                val staggerMs = (slotFromRight * 28).coerceAtMost(84)
                                val slideIn = slideInVertically(
                                    animationSpec = motion.fastSpatialSpec()
                                ) { h -> (dir * h * 0.85f).toInt() } +
                                    fadeIn(
                                        animationSpec = androidx.compose.animation.core.tween(
                                            durationMillis = 160,
                                            delayMillis = staggerMs
                                        )
                                    )
                                val slideOut = slideOutVertically(
                                    animationSpec = motion.fastSpatialSpec()
                                ) { h -> (-dir * h * 0.75f).toInt() } +
                                    fadeOut(animationSpec = motion.fastEffectsSpec())
                                (slideIn togetherWith slideOut).using(SizeTransform(clip = false))
                            },
                            label = "digit_$slotFromRight"
                        ) { digit ->
                            Text(
                                text = digit.toString(),
                                style = style,
                                color = effectiveColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        } else {
            AnimatedContent(
                targetState = scoreText,
                transitionSpec = {
                    ((slideInVertically(motion.fastSpatialSpec()) { dir * it / 2 } + fadeIn(motion.fastEffectsSpec()))
                        .togetherWith(slideOutVertically(motion.fastSpatialSpec()) { -dir * it / 2 } + fadeOut(motion.fastEffectsSpec())))
                        .using(SizeTransform(clip = false))
                },
                label = "rolling_score_text",
                modifier = Modifier.clipToBounds()
            ) { value ->
                Text(
                    text = value,
                    style = style,
                    color = effectiveColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

private data class LiveScorePulseState(
    val pulseAlpha: Float = 0f,
    val pulseScale: Float = 1f,
    val burstLabel: String? = null,
    val burstIsHome: Boolean? = null,
    val isLeadChange: Boolean = false
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun rememberLiveScorePulse(match: MatchItem): LiveScorePulseState {
    val animationsEnabled = rememberAnimationsEnabled()
    val motion = MaterialTheme.motionScheme
    val pulseAlpha = remember(match.id) { Animatable(0f) }
    val pulseScale = remember(match.id) { Animatable(1f) }
    var lastAway by remember(match.id) { mutableIntStateOf(match.awayTeam.score) }
    var lastHome by remember(match.id) { mutableIntStateOf(match.homeTeam.score) }
    var burstLabel by remember(match.id) { mutableStateOf<String?>(null) }
    var burstIsHome by remember(match.id) { mutableStateOf<Boolean?>(null) }
    var isLeadChange by remember(match.id) { mutableStateOf(false) }

    val currAway = match.awayTeam.score
    val currHome = match.homeTeam.score
    val isLive = match.status == MatchStatus.LIVE
    val isGoalSport = match.league.isSoccer ||
        match.league.category == SportCategory.HOCKEY ||
        match.league.category == SportCategory.BASEBALL

    val locale = LocalLocale.current.platformLocale
    val extra = extraStrings
    val leadChangeText = extra.leadChangeBurst
    val goalBurstFmt = extra.goalBurstFormat

    LaunchedEffect(match.id, currAway, currHome, isLive) {
        if (!isLive) {
            lastAway = currAway
            lastHome = currHome
            burstLabel = null
            isLeadChange = false
            pulseAlpha.snapTo(0f)
            pulseScale.snapTo(1f)
            return@LaunchedEffect
        }
        val dAway = currAway - lastAway
        val dHome = currHome - lastHome
        val prevDiff = lastHome - lastAway
        val currDiff = currHome - currAway
        lastAway = currAway
        lastHome = currHome

        if (dAway > 0 || dHome > 0) {
            val flipped = (prevDiff > 0 && currDiff < 0) || (prevDiff < 0 && currDiff > 0)
            isLeadChange = flipped
            burstIsHome = when {
                dHome > dAway -> true
                dAway > dHome -> false
                else -> null
            }
            val pts = maxOf(dAway, dHome)
            val scorerAbbr = if (burstIsHome == true) match.homeTeam.abbreviation else match.awayTeam.abbreviation
            burstLabel = when {
                flipped -> leadChangeText
                isGoalSport -> String.format(locale, goalBurstFmt, scorerAbbr)
                else -> "$scorerAbbr +$pts"
            }

            if (animationsEnabled) {
                launch {
                    pulseAlpha.snapTo(1f)
                    pulseAlpha.animateTo(0f, motion.slowEffectsSpec())
                }
                launch {
                    pulseScale.animateTo(if (flipped || isGoalSport) 1.028f else 1.018f, motion.fastSpatialSpec())
                    pulseScale.animateTo(1f, motion.defaultSpatialSpec())
                }
            }
            delay(2600L)
            burstLabel = null
        }
    }

    return LiveScorePulseState(
        pulseAlpha = pulseAlpha.value,
        pulseScale = pulseScale.value,
        burstLabel = burstLabel,
        burstIsHome = burstIsHome,
        isLeadChange = isLeadChange
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ScoreBurstPill(
    label: String?,
    accent: Color,
    isLeadChange: Boolean
) {
    val motion = MaterialTheme.motionScheme
    AnimatedVisibility(
        visible = !label.isNullOrBlank(),
        enter = scaleIn(motion.fastSpatialSpec(), initialScale = 0.6f) + fadeIn(motion.fastEffectsSpec()),
        exit = scaleOut(motion.fastSpatialSpec(), targetScale = 0.75f) + fadeOut(motion.fastEffectsSpec())
    ) {
        val bg = if (isLeadChange) MaterialTheme.colorScheme.tertiary else accent
        val fg = if (isLeadChange) MaterialTheme.colorScheme.onTertiary else contrastOnAccent(bg)
        Surface(
            shape = CircleShape,
            color = bg
        ) {
            Text(
                text = label.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MindMapChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    pinned: Boolean = false,
    live: Boolean = false,
    testTag: String,
    onClick: () -> Unit
) {
    val liveColor = MaterialTheme.colorScheme.error
    ToggleButton(
        checked = selected,
        onCheckedChange = { onClick() },
        shapes = ToggleButtonDefaults.shapesFor(40.dp),
        colors = ToggleButtonDefaults.colors(
            containerColor = if (pinned) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceContainer,
            contentColor = if (pinned) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            checkedContainerColor = MaterialTheme.colorScheme.primary,
            checkedContentColor = MaterialTheme.colorScheme.onPrimary
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 40.dp)
            .semantics {
                val states = listOfNotNull(
                    if (live) "LIVE" else null,
                    if (pinned) "pinned" else null
                )
                if (states.isNotEmpty()) stateDescription = states.joinToString(", ")
            }
            .testTag(testTag)
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = if (selected) {
                MaterialTheme.typography.labelLargeEmphasized
            } else {
                MaterialTheme.typography.labelLarge
            },
            maxLines = 2
        )
        if (live) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (selected) MaterialTheme.colorScheme.onPrimary else liveColor)
            )
        }
    }
}

// Mind-map navigation, big to small: sport category (branch) -> league
// (leaf) -> matches. Only the expanded category's leagues are shown, so
// 120+ leagues never become one endless chip row.
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LeagueFilterRow(
    selectedLeague: SportLeague,
    liveCounts: Map<SportLeague, Int>,
    leagues: List<SportLeague> = SportLeague.entries,
    totalCounts: Map<SportLeague, Int> = emptyMap(),
    onSelect: (SportLeague) -> Unit,
    modifier: Modifier = Modifier,
    pinnedLeagueIds: Set<String> = emptySet(),
    showFollowedChip: Boolean = false,
    followedSelected: Boolean = false,
    followedCount: Int = 0,
    onToggleFollowedOnly: () -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp)
) {
    val strings = appStrings
    var expandedName by rememberSaveable { mutableStateOf(selectedLeague.category.name) }
    LaunchedEffect(selectedLeague) {
        if (selectedLeague != SportLeague.ALL) expandedName = selectedLeague.category.name
    }
    val expanded = runCatching { SportCategory.valueOf(expandedName) }.getOrDefault(SportCategory.ALL)
    val categories = remember(leagues) {
        val present = leagues.mapTo(mutableSetOf()) { it.category }
        listOf(SportCategory.ALL) + SportCategory.entries.filter { it != SportCategory.ALL && it in present }
    }
    val categoryIcons = remember(leagues) {
        leagues.groupBy { it.category }.mapValues { (_, list) -> leagueIcon(list.first()) }
    }
    val liveCategories = remember(leagues, liveCounts) {
        leagues.filter { (liveCounts[it] ?: 0) > 0 }.mapTo(mutableSetOf()) { it.category }
    }
    val branchLeagues = remember(leagues, expanded, liveCounts, totalCounts, pinnedLeagueIds, selectedLeague) {
        leagues.filter { it.category == expanded && it != SportLeague.ALL }
            .sortedByDescending { lg ->
                val live = liveCounts[lg] ?: 0
                val total = totalCounts[lg] ?: 0
                when {
                    lg == selectedLeague -> 50_000
                    lg.id in pinnedLeagueIds -> 25_000 + live * 100 + total
                    live > 0 -> 10_000 + live
                    total > 0 -> 1_000 + total
                    else -> 0
                }
            }
    }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LazyRow(
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showFollowedChip) {
                item(key = "followed_chip") {
                    MindMapChip(
                        label = if (followedCount > 0) "${strings.followedChipPrefix} · $followedCount" else strings.followedChipPrefix,
                        icon = Icons.Rounded.NotificationsActive,
                        selected = followedSelected,
                        testTag = "scores_followed_filter_toggle",
                        onClick = onToggleFollowedOnly
                    )
                }
            }
            items(categories, key = { it.name }, contentType = { "category_chip" }) { cat ->
                val catLive = cat in liveCategories
                MindMapChip(
                    label = cat.localizedLabel(strings.language),
                    icon = categoryIcons[cat] ?: leagueIcon(SportLeague.ALL),
                    selected = expanded == cat && !followedSelected,
                    live = cat != SportCategory.ALL && catLive,
                    testTag = "category_chip_${cat.name}",
                    onClick = {
                        expandedName = cat.name
                        if (cat == SportCategory.ALL) onSelect(SportLeague.ALL)
                    }
                )
            }
        }
        AnimatedVisibility(
            visible = expanded != SportCategory.ALL && branchLeagues.isNotEmpty(),
            enter = fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) +
                slideInVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) { -it / 2 },
            exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                slideOutVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) { -it / 2 }
        ) {
            LazyRow(
                contentPadding = PaddingValues(start = 32.dp, end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(branchLeagues, key = { it.id }, contentType = { "league_chip" }) { league ->
                    MindMapChip(
                        label = league.localizedShortName(strings.language),
                        icon = leagueIcon(league),
                        selected = league == selectedLeague && !followedSelected,
                        pinned = league.id in pinnedLeagueIds,
                        live = (liveCounts[league] ?: 0) > 0,
                        testTag = "league_chip_${league.id}",
                        onClick = { onSelect(league) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FeaturedLiveHeroCard(
    match: MatchItem,
    isFollowed: Boolean,
    onWatchClick: () -> Unit,
    onToggleFollow: () -> Unit,
    modifier: Modifier = Modifier,
    applyHorizontalPadding: Boolean = true,
    hideSpoilers: Boolean = false
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val surfaceBase = MaterialTheme.colorScheme.surfaceContainerHigh
    val awayColor = parseTeamAccent(match.awayTeam.colorHex, secondary)
    val homeColor = parseTeamAccent(match.homeTeam.colorHex, primary)
    val isLive = match.status == MatchStatus.LIVE
    val isFinal = match.status == MatchStatus.FINAL
    val awayLeading = match.awayTeam.isWinner || match.awayTeam.score > match.homeTeam.score
    val homeLeading = match.homeTeam.isWinner || match.homeTeam.score > match.awayTeam.score
    val isTied = !awayLeading && !homeLeading

    val isGoalSport = match.league.isSoccer ||
        match.league.category == SportCategory.HOCKEY ||
        match.league.category == SportCategory.BASEBALL
    val scorePulse = rememberLiveScorePulse(match)
    val pulseAccent = when (scorePulse.burstIsHome) {
        true -> homeColor
        false -> awayColor
        null -> primary
    }

    val heroInteraction = remember { MutableInteractionSource() }
    val heroPressed by heroInteraction.collectIsPressedAsState()
    val heroScale = animateFloatAsState(
        targetValue = if (heroPressed) 0.985f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "hero_press_scale"
    )

    Surface(
        onClick = onWatchClick,
        interactionSource = heroInteraction,
        modifier = modifier
            .fillMaxWidth()
            .then(if (applyHorizontalPadding) Modifier.padding(horizontal = 16.dp) else Modifier)
            .sharedMatchContainer(match.id)
            .graphicsLayer {
                val s = heroScale.value * scorePulse.pulseScale
                scaleX = s
                scaleY = s
            }
            .testTag("featured_hero_card_${match.id}"),
        shape = RoundedCornerShape(28.dp),
        color = surfaceBase,
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            awayColor.copy(alpha = 0.16f),
                            surfaceBase,
                            homeColor.copy(alpha = 0.16f)
                        )
                    )
                )
                .drawBehind {
                    val glow = scorePulse.pulseAlpha
                    if (glow > 0.01f) {
                        val origin = when (scorePulse.burstIsHome) {
                            true -> Offset(size.width * 0.85f, size.height * 0.5f)
                            false -> Offset(size.width * 0.15f, size.height * 0.5f)
                            null -> center
                        }
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    pulseAccent.copy(alpha = glow * 0.34f),
                                    Color.Transparent
                                ),
                                center = origin,
                                radius = size.maxDimension * 0.9f
                            )
                        )
                    }
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header row: status + league (follow button sits at TopEnd so row stays compact)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 50.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isLive) {
                        PulsingLivePill(label = match.statusDetail)
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f)
                        ) {
                            Text(
                                text = match.statusDetail,
                                style = ClockMonoStyle,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = match.league.localizedShortName(appStrings.language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Visible,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!hideSpoilers) {
                        ScoreBurstPill(
                            label = scorePulse.burstLabel,
                            accent = pulseAccent,
                            isLeadChange = scorePulse.isLeadChange
                        )
                    }
                }

                // Centered scoreboard
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HeroTeamColumn(
                        team = match.awayTeam,
                        accent = awayColor,
                        isLeading = !isFinal || awayLeading || isTied,
                        matchId = match.id,
                        side = "away",
                        modifier = Modifier.weight(1f)
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        if (match.status == MatchStatus.UPCOMING) {
                            Text(
                                text = "VS",
                                style = MaterialTheme.typography.headlineMedium,
                                color = primary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        } else if (hideSpoilers) {
                            Text(
                                text = "•• : ••",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RollingScoreText(
                                    scoreText = match.awayTeam.scoreText,
                                    isLeading = awayLeading || isTied,
                                    isHero = true,
                                    animate = isLive,
                                    isGoalSport = isGoalSport,
                                    accentFlash = awayColor,
                                    modifier = Modifier.sharedMatchBounds(match.id, "score-away"),
                                    color = if (awayLeading || isTied) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f)
                                    }
                                )
                                Box(
                                    modifier = Modifier
                                        .size(width = 4.dp, height = 18.dp)
                                        .clip(CircleShape)
                                        .background(primary.copy(alpha = 0.45f))
                                )
                                RollingScoreText(
                                    scoreText = match.homeTeam.scoreText,
                                    isLeading = homeLeading || isTied,
                                    isHero = true,
                                    animate = isLive,
                                    isGoalSport = isGoalSport,
                                    accentFlash = homeColor,
                                    modifier = Modifier.sharedMatchBounds(match.id, "score-home"),
                                    color = if (homeLeading || isTied) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f)
                                    }
                                )
                            }
                        }
                    }

                    HeroTeamColumn(
                        team = match.homeTeam,
                        accent = homeColor,
                        isLeading = !isFinal || homeLeading || isTied,
                        matchId = match.id,
                        side = "home",
                        modifier = Modifier.weight(1f)
                    )
                }

                val footerText = when {
                    !match.headline.isNullOrBlank() -> match.headline
                    match.venue.isNotBlank() -> match.venue
                    else -> ""
                }
                // Live situation and leaders are the most useful hero info, so
                // they rank ahead of venue/broadcast and are never the items
                // dropped when the chip row is capped.
                val infoItems = listOfNotNull(
                    match.situationText?.takeIf { isLive && it.isNotBlank() },
                    match.leaderSnippet?.takeIf { it.isNotBlank() },
                    match.seriesOrRound?.takeIf { it.isNotBlank() },
                    match.broadcasts.map { it.trim() }.filter { it.isNotEmpty() }
                        .distinct().joinToString(" / ").takeIf { it.isNotBlank() },
                    match.venue.takeIf { it.isNotBlank() && !match.headline.isNullOrBlank() }
                ).distinct()
                if (infoItems.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        infoItems.forEach { info ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f)
                            ) {
                                Text(
                                    text = info,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Visible,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
                if (footerText.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (match.headline.isNullOrBlank() && match.venue.isNotBlank()) {
                            Icon(
                                imageVector = Icons.Rounded.Place,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = footerText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                            maxLines = 2,
                            overflow = TextOverflow.Visible,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            FilledTonalIconButton(
                onClick = onToggleFollow,
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 2.dp)
                    .testTag("hero_follow_button")
            ) {
                AnimatedFollowBellIcon(
                    isFollowed = isFollowed,
                    contentDescription = if (isFollowed) appStrings.removeFollowCd else appStrings.addFollowCd,
                    activeTint = primary,
                    inactiveTint = MaterialTheme.colorScheme.onSurfaceVariant,
                    iconSize = 20.dp
                )
            }
        }
    }
}

@Composable
private fun HeroTeamColumn(
    team: TeamInfo,
    accent: Color,
    roleLabel: String = "",
    isLeading: Boolean = true,
    matchId: String = "",
    side: String = "",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.alpha(if (isLeading) 1f else 0.72f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.30f), Color.Transparent)
                        )
                    )
            )
            val isPortrait = team.logoUrl?.contains("/headshots/") == true
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.16f),
                modifier = Modifier.size(48.dp).sharedMatchElement(matchId, "logo-$side")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    TeamLogoBadge(team = team, size = if (isPortrait) 44.dp else 40.dp)
                }
            }
        }
        Text(
            text = team.shortName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Visible,
            textAlign = TextAlign.Center,
            modifier = Modifier.sharedMatchBounds(matchId, "name-$side")
        )
        val metaText = listOf(roleLabel, team.record).filter { it.isNotBlank() }.joinToString(" · ")
        if (metaText.isNotBlank()) {
            Text(
                text = metaText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MatchScoreCard(
    match: MatchItem,
    isFollowed: Boolean,
    onClick: () -> Unit,
    onToggleFollow: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.largeIncreased,
    favoriteTeamKeys: Set<String> = emptySet(),
    hideSpoilers: Boolean = false,
    hideOdds: Boolean = false
) {
    val isLive = match.status == MatchStatus.LIVE
    val liveColor = MaterialTheme.colorScheme.error
    val awayFav = "${match.league.id}_${match.awayTeam.id}" in favoriteTeamKeys
    val homeFav = "${match.league.id}_${match.homeTeam.id}" in favoriteTeamKeys
    val hasFavTeam = awayFav || homeFav
    val awayAccent = if (isLive || awayFav) {
        parseTeamAccent(match.awayTeam.colorHex, MaterialTheme.colorScheme.secondary)
    } else Color.Transparent
    val homeAccent = if (isLive || homeFav) {
        parseTeamAccent(match.homeTeam.colorHex, MaterialTheme.colorScheme.primary)
    } else Color.Transparent

    val scorePulse = rememberLiveScorePulse(match)
    val pulseAccent = when (scorePulse.burstIsHome) {
        true -> parseTeamAccent(match.homeTeam.colorHex, MaterialTheme.colorScheme.primary)
        false -> parseTeamAccent(match.awayTeam.colorHex, MaterialTheme.colorScheme.secondary)
        null -> MaterialTheme.colorScheme.primary
    }

    val cardInteraction = remember { MutableInteractionSource() }
    val cardPressed by cardInteraction.collectIsPressedAsState()
    val cardScale = animateFloatAsState(
        targetValue = if (cardPressed) 0.985f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "match_card_press_scale"
    )

    Surface(
        onClick = onClick,
        interactionSource = cardInteraction,
        modifier = modifier
            .fillMaxWidth()
            .sharedMatchContainer(match.id, shape = shape)
            .graphicsLayer {
                val s = cardScale.value * scorePulse.pulseScale
                scaleX = s
                scaleY = s
            }
            .testTag("match_card_${match.id}"),
        shape = shape,
        color = when {
            isLive -> MaterialTheme.colorScheme.surfaceContainerHighest
            hasFavTeam -> MaterialTheme.colorScheme.surfaceContainerHigh
            else -> MaterialTheme.colorScheme.surfaceContainer
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    if (isLive || hasFavTeam) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    awayAccent.copy(alpha = if (awayFav) 0.22f else if (isLive) 0.14f else 0f),
                                    Color.Transparent,
                                    homeAccent.copy(alpha = if (homeFav) 0.22f else if (isLive) 0.14f else 0f)
                                )
                            )
                        )
                    }
                    val glow = scorePulse.pulseAlpha
                    if (glow > 0.01f) {
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    pulseAccent.copy(alpha = glow * 0.28f),
                                    pulseAccent.copy(alpha = glow * 0.14f),
                                    pulseAccent.copy(alpha = glow * 0.28f)
                                )
                            )
                        )
                    }
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 44.dp)
                ) {
                    if (isLive) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(liveColor.copy(alpha = 0.16f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            PulsingLiveDot(size = 6.dp, color = liveColor)
                            Text(
                                text = match.statusDetail,
                                style = ClockMonoStyle,
                                color = liveColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Visible
                            )
                        }
                    } else if (match.status == MatchStatus.UPCOMING) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = match.statusDetail,
                                style = ClockMonoStyle,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 2,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Visible
                            )
                        }
                    } else {
                        Text(
                            text = match.statusDetail,
                            style = ClockMonoStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                    )
                    Text(
                        text = match.league.localizedShortName(appStrings.language),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                    if (!hideSpoilers) {
                        ScoreBurstPill(
                            label = scorePulse.burstLabel,
                            accent = pulseAccent,
                            isLeadChange = scorePulse.isLeadChange
                        )
                    }
                    val broadcastLabel = match.broadcasts
                        .map { it.trim() }.filter { it.isNotEmpty() }.distinct()
                        .joinToString(" / ")
                    if (broadcastLabel.isNotBlank()) {
                        Text(
                            text = "· $broadcastLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    if (match.hasHighlights) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircleFilled,
                            contentDescription = appStrings.highlightsTitle,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                val awayStrictLead = match.awayTeam.isWinner || match.awayTeam.score > match.homeTeam.score
                val homeStrictLead = match.homeTeam.isWinner || match.homeTeam.score > match.awayTeam.score
                val isTied = !awayStrictLead && !homeStrictLead
                val showInlineLinescores = match.league.category != SportCategory.RACING &&
                    match.league.category != SportCategory.GOLF

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TeamScoreLine(
                        team = match.awayTeam,
                        status = match.status,
                        isLeading = awayStrictLead,
                        isTied = isTied,
                        isFavorite = awayFav,
                        showLinescores = showInlineLinescores && !hideSpoilers,
                        hideSpoilers = hideSpoilers,
                        matchId = match.id,
                        side = "away"
                    )
                    TeamScoreLine(
                        team = match.homeTeam,
                        status = match.status,
                        isLeading = homeStrictLead,
                        isTied = isTied,
                        isFavorite = homeFav,
                        showLinescores = showInlineLinescores && !hideSpoilers,
                        hideSpoilers = hideSpoilers,
                        matchId = match.id,
                        side = "home"
                    )
                }

                val oddsVisible = match.oddsDisplay?.takeIf { !hideOdds && match.status != MatchStatus.FINAL }
                // Keep every parsed detail instead of picking one: live situation,
                // leaders, series/round, headline, odds and venue are all real
                // match info the scoreboard already fetched.
                val footerLine = listOfNotNull(
                    match.situationText?.takeIf { isLive && it.isNotBlank() },
                    match.leaderSnippet?.takeIf { it.isNotBlank() },
                    match.seriesOrRound?.takeIf { it.isNotBlank() },
                    match.headline?.takeIf { it.isNotBlank() },
                    oddsVisible,
                    match.venue.takeIf { it.isNotBlank() && it != match.shortName }
                ).map { it.trim() }.filter { it.isNotEmpty() }.distinct()
                    .joinToString("  •  ")
                if (footerLine.isNotBlank()) {
                    Text(
                        text = footerLine,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isLive && !match.situationText.isNullOrBlank()) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.92f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        overflow = TextOverflow.Visible,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            FilledTonalIconButton(
                onClick = onToggleFollow,
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp)
                    .testTag("follow_btn_${match.id}")
            ) {
                AnimatedFollowBellIcon(
                    isFollowed = isFollowed,
                    contentDescription = if (isFollowed) appStrings.removeFollowCd else appStrings.addFollowCd,
                    activeTint = MaterialTheme.colorScheme.primary,
                    inactiveTint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    iconSize = 20.dp
                )
            }
        }
    }
}

@Composable
private fun TeamScoreLine(
    team: TeamInfo,
    status: MatchStatus,
    isLeading: Boolean,
    isTied: Boolean = false,
    isFavorite: Boolean = false,
    showLinescores: Boolean = false,
    hideSpoilers: Boolean = false,
    logoModifier: Modifier = Modifier,
    matchId: String = "",
    side: String = ""
) {
    val highlightRow = hideSpoilers || status == MatchStatus.UPCOMING || status == MatchStatus.LIVE || isLeading || isTied
    val favTint = if (isFavorite) readableTeamAccent(team.colorHex, MaterialTheme.colorScheme.primary) else MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            TeamLogoBadge(
                team = team,
                size = 34.dp,
                modifier = logoModifier.sharedMatchElement(matchId, "logo-$side").alpha(if (!hideSpoilers && status == MatchStatus.FINAL && !isLeading && !isTied) 0.58f else 1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = team.shortName,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (highlightRow) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.68f)
                    },
                    fontWeight = if (!hideSpoilers && (status == MatchStatus.FINAL || status == MatchStatus.LIVE) && isLeading) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.weight(1f, fill = false).sharedMatchBounds(matchId, "name-$side")
                )
                if (isFavorite) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = extraStrings.favoriteTeamsLabel,
                        tint = favTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (team.record.isNotBlank()) {
                    Text(
                        text = team.record,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.80f),
                        maxLines = 2,
                        overflow = TextOverflow.Visible,
                        modifier = Modifier.weight(0.45f, fill = false)
                    )
                }
            }
        }

        if (status != MatchStatus.UPCOMING) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showLinescores && team.linescores.isNotEmpty()) {
                    // Every period/set score stays visible (extra innings
                    // included); the row wraps instead of dropping early
                    // periods or squeezing the final score.
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.widthIn(max = 150.dp)
                    ) {
                        team.linescores.forEach { setScore ->
                            Text(
                                text = setScore,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                maxLines = 2
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.widthIn(min = 36.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    if (hideSpoilers) {
                        Text(
                            text = "••",
                            style = ClockMonoStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.68f)
                        )
                    } else {
                        RollingScoreText(
                            scoreText = team.scoreText,
                            isLeading = isLeading || isTied,
                            animate = status == MatchStatus.LIVE,
                            isGoalSport = team.score <= 15 && status == MatchStatus.LIVE,
                            accentFlash = parseTeamAccent(team.colorHex, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.sharedMatchBounds(matchId, "score-$side"),
                            color = when {
                                status == MatchStatus.LIVE && isLeading -> MaterialTheme.colorScheme.primary
                                status == MatchStatus.LIVE && isTied -> MaterialTheme.colorScheme.onSurface
                                isLeading || isTied -> MaterialTheme.colorScheme.onSurface
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MomentumSparkline(
    winProbHome: List<Float>,
    awayAbbr: String,
    homeAbbr: String,
    awayColor: Color? = null,
    homeColor: Color? = null,
    modifier: Modifier = Modifier
) {
    if (winProbHome.size < 2) return
    val homeAccent = homeColor ?: MaterialTheme.colorScheme.primary
    val awayAccent = awayColor ?: MaterialTheme.colorScheme.secondary
    val midLineColor = MaterialTheme.colorScheme.outlineVariant

    val homePct = (winProbHome.last().coerceIn(0f, 1f) * 100).toInt()
    val awayPct = (100 - homePct).coerceAtLeast(0)
    var barRevealed by remember { mutableStateOf(false) }
    val revealProgress = remember { Animatable(0f) }
    val motion = MaterialTheme.motionScheme
    LaunchedEffect(winProbHome.size) {
        barRevealed = true
        revealProgress.snapTo(0f)
        revealProgress.animateTo(1f, motion.defaultSpatialSpec())
    }
    val targetHomeRatio = if (barRevealed) winProbHome.last().coerceIn(0.05f, 0.95f) else 0.5f
    val homeRatio by animateFloatAsState(
        targetValue = targetHomeRatio,
        animationSpec = motion.defaultSpatialSpec(),
        label = "momentum_home_ratio"
    )
    val endpointHalo = remember { Animatable(0f) }
    val animationsEnabled = rememberAnimationsEnabled()
    LaunchedEffect(animationsEnabled) {
        if (!animationsEnabled) {
            endpointHalo.snapTo(0f)
            return@LaunchedEffect
        }
        while (true) {
            endpointHalo.snapTo(0f)
            endpointHalo.animateTo(1f, motion.slowEffectsSpec())
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = appStrings.winProbTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = CircleShape, color = awayAccent.copy(alpha = 0.16f)) {
                        Text(
                            text = "$awayAbbr $awayPct%",
                            style = ClockMonoStyle,
                            color = awayAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Surface(shape = CircleShape, color = homeAccent.copy(alpha = 0.16f)) {
                        Text(
                            text = "$homeAbbr $homePct%",
                            style = ClockMonoStyle,
                            color = homeAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Proportional dual-team win-probability bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight((1f - homeRatio).coerceAtLeast(0.05f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(awayAccent.copy(alpha = if (awayPct >= homePct) 1f else 0.45f))
                )
                Box(
                    modifier = Modifier
                        .weight(homeRatio.coerceAtLeast(0.05f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(homeAccent.copy(alpha = if (homePct >= awayPct) 1f else 0.45f))
                )
            }

            Box(modifier = Modifier.fillMaxWidth()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .semantics {
                            contentDescription = "${'$'}{appStrings.winProbTitle}: $awayAbbr $awayPct%, $homeAbbr $homePct%"
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val revealW = w * revealProgress.value
                    drawLine(
                        color = midLineColor.copy(alpha = 0.6f),
                        start = Offset(0f, h / 2f),
                        end = Offset(w, h / 2f),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))
                    )
                    val points = winProbHome.mapIndexed { idx, value ->
                        Offset(
                            x = (idx.toFloat() / (winProbHome.size - 1)) * w,
                            y = h - (value.coerceIn(0.06f, 0.94f) * h)
                        )
                    }
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val curr = points[i]
                            val midX = (prev.x + curr.x) / 2f
                            cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                        }
                    }
                    val fillPath = Path().apply {
                        addPath(path)
                        lineTo(points.last().x, h / 2f)
                        lineTo(points.first().x, h / 2f)
                        close()
                    }
                    clipRect(right = revealW) {
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(homeAccent.copy(alpha = 0.24f), awayAccent.copy(alpha = 0.08f))
                            )
                        )
                        drawPath(
                            path = path,
                            color = homeAccent,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                    if (revealProgress.value > 0.92f) {
                        val lastPt = points.last()
                        val hp = endpointHalo.value
                        drawCircle(
                            color = homeAccent.copy(alpha = (1f - hp) * 0.45f),
                            radius = 4.dp.toPx() + hp * 8.dp.toPx(),
                            center = lastPt
                        )
                        drawCircle(
                            color = homeAccent,
                            radius = 3.dp.toPx(),
                            center = lastPt
                        )
                    }
                }
                Text(
                    text = "50%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(bottom = 16.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(awayAbbr, style = MaterialTheme.typography.labelSmall, color = awayAccent)
                Text(homeAbbr, style = MaterialTheme.typography.labelSmall, color = homeAccent)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsActionButton(
    unreadCount: Int,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val cd = appStrings.settingsCd
    val motion = MaterialTheme.motionScheme
    FilledTonalIconButton(
        onClick = onClick,
        shapes = IconButtonDefaults.shapes(),
        modifier = modifier.testTag(testTag)
    ) {
        BadgedBox(
            badge = {
                AnimatedVisibility(
                    visible = unreadCount > 0,
                    enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                    exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
                ) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ) {
                        Text(if (unreadCount > 99) "99+" else "$unreadCount")
                    }
                }
            }
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = cd,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
