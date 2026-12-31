package com.example.ui.screens

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import android.content.Intent
import com.example.util.openSafeExternalUrl
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.data.model.GameLeader
import com.example.data.model.HighlightVideo
import com.example.data.model.MatchItem
import com.example.data.model.MatchStatus
import com.example.data.model.PlayEvent
import com.example.data.model.PlayerBoxScoreGroup
import com.example.data.model.RecentFormGame
import com.example.data.model.SportCategory
import com.example.data.model.TeamInfo
import com.example.data.model.TeamStatRow
import com.example.data.model.UserMatchPick
import com.example.ui.components.AnimatedFollowBellIcon
import com.example.ui.components.LiveVideoPlayerCard
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.PredictiveBackContainer
import com.example.ui.components.PredictiveBackGestureController
import com.example.ui.components.PulsingLivePill
import com.example.ui.components.predictiveBackSurface
import com.example.ui.components.RollingScoreText
import com.example.ui.components.sharedMatchBounds
import com.example.ui.components.sharedMatchContainer
import com.example.ui.components.sharedMatchElement
import com.example.ui.components.TeamLogoBadge
import com.example.ui.components.contrastOnAccent
import com.example.ui.components.leagueIcon
import com.example.ui.components.readableTeamAccent
import com.example.ui.components.segmentedListItemShape
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.extraStrings
import com.example.ui.i18n.localizedDisplayName
import com.example.ui.i18n.localizedShortName
import com.example.ui.theme.ClockMonoStyle
import com.example.ui.theme.ScoreDisplayLarge
import com.example.ui.viewmodel.MatchDetailUiState
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.util.CalendarIntentHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MatchDetailScreen(
    state: MatchDetailUiState,
    isFollowed: Boolean,
    onBack: () -> Unit,
    onToggleFollow: (MatchItem) -> Unit,
    routeMatchId: String = "",
    favoriteTeamKeys: Set<String> = emptySet(),
    onToggleFavoriteTeam: (teamId: String, leagueId: String, name: String, abbr: String, logoUrl: String?, colorHex: String?) -> Unit = { _, _, _, _, _, _ -> },
    reminderLeadMinutes: Int = 30,
    hideOdds: Boolean = false,
    isPinnedLive: Boolean = false,
    onTogglePinLive: (MatchItem) -> Unit = {},
    userPick: UserMatchPick? = null,
    onPickTeam: (MatchItem, String, String) -> Unit = { _, _, _ -> },
    enableInternalPredictiveBack: Boolean = true,
    onRetryDetail: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = appStrings
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val detail = state.detail
    val match = detail?.match
    val detailVideos = remember(detail?.videos) { detail?.videos.orEmpty().distinctBy { it.id } }
    val detailStats = remember(detail?.stats) { detail?.stats.orEmpty().distinctBy { it.label } }
    val detailLeaders = remember(detail?.leaders) { detail?.leaders.orEmpty().distinctBy { "${it.teamAbbreviation}_${it.category}_${it.playerName}" } }
    val detailPlays = remember(detail?.plays) { detail?.plays.orEmpty().distinctBy { it.id } }
    var selectedTab by remember(match?.id) { mutableIntStateOf(0) }
    // One scroll state per detail tab so switching tabs and back keeps
    // the reader's place instead of jumping to the top.
    val detailTabListStates = listOf(
        rememberLazyListState(),
        rememberLazyListState(),
        rememberLazyListState(),
        rememberLazyListState()
    )
    var selectedBoxScoreTeamIdx by remember(match?.id) { mutableIntStateOf(0) }
    var showKeyPlaysOnly by remember(match?.id) { mutableStateOf(false) }
    var activeVideo by remember(match?.id) { mutableStateOf<HighlightVideo?>(null) }
    val videoScope = rememberCoroutineScope()
    val videoBackController = remember { PredictiveBackGestureController() }
    var videoHeightPx by remember { mutableFloatStateOf(400f) }

    val hasVisibleVideo = activeVideo != null && selectedTab == 0 && !activeVideo?.streamUrl.isNullOrBlank()
    PredictiveBackHandler(enabled = hasVisibleVideo) { progressFlow: Flow<BackEventCompat> ->
        val gen = videoBackController.beginGesture()
        try {
            videoBackController.collectProgress(
                progressFlow = progressFlow,
                viewportHeightPx = videoHeightPx,
                haptic = haptics,
                yDeltaScale = 0.6f
            )
            videoBackController.endGesture()
            activeVideo = null
            videoScope.launch {
                videoBackController.resetIfGeneration(gen)
            }
        } catch (e: CancellationException) {
            videoScope.launch {
                videoBackController.animateBackToRest()
            }
            throw e
        }
    }

    val screenAwayGlow = match?.let { readableTeamAccent(it.awayTeam.colorHex, MaterialTheme.colorScheme.secondary) }
        ?: MaterialTheme.colorScheme.secondary
    val screenHomeGlow = match?.let { readableTeamAccent(it.homeTeam.colorHex, MaterialTheme.colorScheme.primary) }
        ?: MaterialTheme.colorScheme.primary

    PredictiveBackContainer(
        onBack = onBack,
        enabled = enableInternalPredictiveBack && activeVideo == null,
        modifier = modifier
    ) {
    val activeMatchId = match?.id ?: routeMatchId
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .sharedMatchContainer(activeMatchId)
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (match == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(screenAwayGlow.copy(alpha = 0.12f), Color.Transparent),
                                center = Offset(size.width * 0.12f, size.height * 0.08f),
                                radius = size.width * 0.72f
                            )
                        )
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(screenHomeGlow.copy(alpha = 0.12f), Color.Transparent),
                                center = Offset(size.width * 0.88f, size.height * 0.08f),
                                radius = size.width * 0.72f
                            )
                        )
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .align(Alignment.CenterHorizontally)
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = onBack,
                        shapes = IconButtonDefaults.shapes(),
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.back
                        )
                    }
                }
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (state.isLoading) {
                        ContainedLoadingIndicator(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            indicatorColor = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Text(
                            text = state.errorMessage ?: strings.cannotLoadMatchDetail,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            return@BoxWithConstraints
        }

        val awayColor = readableTeamAccent(match.awayTeam.colorHex, MaterialTheme.colorScheme.secondary)
        val homeColor = readableTeamAccent(match.homeTeam.colorHex, MaterialTheme.colorScheme.primary)
        val awayIsFav = "${match.league.id}_${match.awayTeam.id}" in favoriteTeamKeys
        val homeIsFav = "${match.league.id}_${match.homeTeam.id}" in favoriteTeamKeys
        val awayLeads = match.awayTeam.score >= match.homeTeam.score
        val homeLeads = match.homeTeam.score >= match.awayTeam.score
        val leadingAccent = if (match.awayTeam.score > match.homeTeam.score) awayColor else homeColor
        val bgColor = MaterialTheme.colorScheme.background

        val density = LocalDensity.current
        val statusBarTopDp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val hasLinescores = match.awayTeam.linescores.isNotEmpty() && match.homeTeam.linescores.isNotEmpty()
        val minExpandedContentDp = if (hasLinescores) 404.dp else 334.dp
        val maxHeroRatio = if (hasLinescores) 0.64f else 0.56f
        val expandedHeroHeightDp = maxOf(
            maxHeight * 0.46f,
            statusBarTopDp + minExpandedContentDp
        ).coerceAtMost(maxHeight * maxHeroRatio)
        val collapsedHeroHeightDp = statusBarTopDp + 136.dp
        val maxCollapsePx = with(density) { (expandedHeroHeightDp - collapsedHeroHeightDp).coerceAtLeast(1.dp).toPx() }

        val collapseMotionScheme = MaterialTheme.motionScheme
        val collapseAnim = remember(match.id) { Animatable(0f) }
        var heroCollapsePx by remember(match.id) { mutableFloatStateOf(0f) }
        val collapseScope = rememberCoroutineScope()
        var settleJob by remember(match.id) { mutableStateOf<Job?>(null) }
        val collapseFraction by remember(match.id, maxCollapsePx) {
            derivedStateOf<Float> { (heroCollapsePx / maxCollapsePx).coerceIn(0f, 1f) }
        }
        val currentHeroHeightDp by remember(match.id, maxCollapsePx, expandedHeroHeightDp, collapsedHeroHeightDp) {
            derivedStateOf<Dp> { lerp(expandedHeroHeightDp, collapsedHeroHeightDp, collapseFraction) }
        }

        val nestedScrollConnection = remember(match.id, maxCollapsePx) {
            object : NestedScrollConnection {
                override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                    if (available.y < 0f && heroCollapsePx < maxCollapsePx) {
                        settleJob?.cancel()
                        val delta = -available.y
                        val next = (heroCollapsePx + delta).coerceIn(0f, maxCollapsePx)
                        val consumed = next - heroCollapsePx
                        heroCollapsePx = next
                        return Offset(0f, -consumed)
                    }
                    return Offset.Zero
                }

                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource
                ): Offset {
                    if (available.y > 0f && heroCollapsePx > 0f) {
                        settleJob?.cancel()
                        val next = (heroCollapsePx - available.y).coerceIn(0f, maxCollapsePx)
                        val used = heroCollapsePx - next
                        heroCollapsePx = next
                        return Offset(0f, used)
                    }
                    return Offset.Zero
                }

                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                    if (heroCollapsePx > 1f && heroCollapsePx < maxCollapsePx - 1f) {
                        val currentFrac = (heroCollapsePx / maxCollapsePx).coerceIn(0f, 1f)
                        val targetPx = if (available.y < -250f || (available.y <= 250f && currentFrac >= 0.42f)) {
                            maxCollapsePx
                        } else {
                            0f
                        }
                        settleJob?.cancel()
                        settleJob = collapseScope.launch {
                            collapseAnim.snapTo(heroCollapsePx)
                            collapseAnim.animateTo(
                                targetValue = targetPx,
animationSpec = collapseMotionScheme.defaultSpatialSpec()
                            ) {
                                heroCollapsePx = value
                            }
                        }
                    }
                    return Velocity.Zero
                }
            }
        }

        val detailTabs = listOf(
            strings.tabOverview,
            strings.tabPlays,
            strings.tabStats,
            strings.tabLeaders
        )
        val detailTabInteractions = remember { List(detailTabs.size) { MutableInteractionSource() } }
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val motionScheme = MaterialTheme.motionScheme

        // Lower half content (starts right below hero height, scrolls underneath floating pinned header)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(nestedScrollConnection)
                .padding(top = currentHeroHeightDp)
        ) {
            ButtonGroup(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp)
                    .padding(top = 4.dp),
                overflowIndicator = { menuState ->
                    ButtonGroupDefaults.OverflowIndicator(menuState = menuState)
                }
            ) {
                detailTabs.forEachIndexed { idx, title ->
                    val active = selectedTab == idx
                    customItem(
                        buttonGroupContent = {
                            ToggleButton(
                                checked = active,
                                onCheckedChange = { if (it && selectedTab != idx) { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove); selectedTab = idx } },
                                shapes = when (idx) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    detailTabs.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                },
                                colors = ToggleButtonDefaults.colors(
                                    checkedContainerColor = leadingAccent,
                                    checkedContentColor = contrastOnAccent(leadingAccent),
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                interactionSource = detailTabInteractions[idx],
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .animateWidth(detailTabInteractions[idx])
                                    .testTag("detail_tab_$idx")
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    maxLines = 2
                                )
                            }
                        },
                        menuContent = { menu ->
                            DropdownMenuItem(
                                text = { Text(title) },
                                onClick = {
                                    selectedTab = idx
                                    menu.dismiss()
                                }
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Detail fetch failed but the score hero is showing: say so and
            // offer retry instead of letting tabs claim there is no data.
            if (state.errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp)
                    ) {
                        Text(
                            text = state.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            maxLines = 2,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(shapes = ButtonDefaults.shapes(), onClick = onRetryDetail, enabled = !state.isLoading) {
                            Text(strings.retry, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        val direction = if (targetState > initialState) 1 else -1
                        (fadeIn(motionScheme.fastEffectsSpec()) +
                            slideInHorizontally(motionScheme.defaultSpatialSpec()) { width -> direction * (width / 16) })
                            .togetherWith(
                                fadeOut(motionScheme.fastEffectsSpec()) +
                                    slideOutHorizontally(motionScheme.fastSpatialSpec()) { width -> -direction * (width / 16) }
                            )
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .align(Alignment.TopCenter),
                    label = "detail_tab_switch"
                ) { activeTab ->
                    LazyColumn(
                        state = detailTabListStates.getOrElse(activeTab) { LazyListState() },
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = navBarBottom + 28.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
            when (activeTab) {
                0 -> {
                    val playingVideo = activeVideo?.takeIf { !it.streamUrl.isNullOrBlank() }
                    if (playingVideo != null) {
                        item(key = "active_player") {
                            Box(
                                modifier = Modifier
                                    .padding(bottom = 8.dp)
                                    .animateItem(
                                        fadeInSpec = motionScheme.defaultEffectsSpec(),
                                        fadeOutSpec = motionScheme.fastEffectsSpec(),
                                        placementSpec = motionScheme.defaultSpatialSpec()
                                    )
                                    .graphicsLayer {
                                        if (size.height > 1f) videoHeightPx = size.height
                                    }
                                    .predictiveBackSurface(
                                        controller = videoBackController,
                                        active = true,
                                        maxScaleReduction = 0.08f,
                                        cornerRadius = 28.dp
                                    )
                            ) {
                                LiveVideoPlayerCard(
                                    streamUrl = playingVideo.streamUrl.orEmpty(),
                                    title = playingVideo.title,
                                    onClose = { activeVideo = null }
                                )
                            }
                        }
                    }
                    item(key = "quick_glance_card") {
                        val topLeader = detail.leaders.firstOrNull()
                        val glanceRows = buildList {
                            if (match.broadcasts.isNotEmpty()) add(Triple(Icons.Rounded.LiveTv, strings.broadcastLabel, match.broadcasts.joinToString(" · ")))
                            if (match.venue.isNotBlank()) add(Triple(Icons.Rounded.LocationOn, strings.venueLabel, match.venue))
                            if (!match.seriesOrRound.isNullOrBlank()) add(Triple(Icons.Rounded.EmojiEvents, strings.seriesRoundLabel, match.seriesOrRound))
                        }
                        if (glanceRows.isNotEmpty() || topLeader != null) {
                            Surface(
                                shape = RoundedCornerShape(28.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    glanceRows.forEach { (icon, label, value) ->
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(72.dp), maxLines = 2, overflow = TextOverflow.Visible)
                                            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f), maxLines = 3, overflow = TextOverflow.Visible)
                                        }
                                    }
                                    if (topLeader != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(role = Role.Button) { selectedTab = 3 }.padding(vertical = 2.dp)
                                        ) {
                                            PlayerAvatar(
                                                playerName = topLeader.playerName,
                                                headshotUrl = topLeader.headshotUrl,
                                                headshotUrls = topLeader.headshotUrls,
                                                teamColorHex = topLeader.teamColorHex,
                                                jerseyNumber = topLeader.jerseyNumber,
                                                size = 48.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${topLeader.playerName} (${topLeader.teamAbbreviation})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Visible)
                                                Text(topLeader.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Visible)
                                            }
                                            Text(topLeader.displayValue, style = ClockMonoStyle, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, maxLines = 2)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    val latestPlay = detail.plays.firstOrNull()
                    if (latestPlay != null) {
                        item(key = "latest_play_preview") {
                            Surface(
                                onClick = { selectedTab = 1 },
                                shape = RoundedCornerShape(28.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.SportsScore,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = strings.latestPlayLabel,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        val timeTag = listOf(latestPlay.periodDisplay, latestPlay.clockDisplay)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" · ")
                                        Text(
                                            text = if (timeTag.isNotBlank()) "$timeTag · ${strings.viewAllArrow}" else strings.viewAllArrow,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(
                                        text = latestPlay.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Visible
                                    )
                                }
                            }
                        }
                    }
                    if (detail.driveInfo != null) {
                        item(key = "live_drive_tracker") {
                            Box(modifier = Modifier.padding(bottom = 8.dp)) {
                                LiveDriveTrackerCard(drive = detail.driveInfo)
                            }
                        }
                    }
                    if (detail.predictor != null) {
                        item(key = "predictor_odds_card") {
                            Box(modifier = Modifier.padding(bottom = 8.dp)) {
                                PredictorAndOddsCard(
                                    match = match,
                                    predictor = detail.predictor,
                                    awayColor = awayColor,
                                    homeColor = homeColor,
                                    hideOdds = hideOdds
                                )
                            }
                        }
                    }
                    if (!detail.seasonSeriesSummary.isNullOrBlank() || detail.awayRecentForm.isNotEmpty() || detail.homeRecentForm.isNotEmpty()) {
                        item(key = "recent_form_card") {
                            Box(modifier = Modifier.padding(bottom = 8.dp)) {
                                RecentFormAndSeriesCard(
                                    awayAbbr = match.awayTeam.abbreviation,
                                    homeAbbr = match.homeTeam.abbreviation,
                                    awayColor = awayColor,
                                    homeColor = homeColor,
                                    awayForm = detail.awayRecentForm,
                                    homeForm = detail.homeRecentForm,
                                    seasonSeriesSummary = detail.seasonSeriesSummary
                                )
                            }
                        }
                    }
                    if (detail.headToHeadGames.isNotEmpty()) {
                        item(key = "head_to_head_card") {
                            Box(modifier = Modifier.padding(bottom = 8.dp)) {
                                HeadToHeadCard(
                                    games = detail.headToHeadGames,
                                    summaryText = detail.seasonSeriesSummary,
                                    awayAbbr = match.awayTeam.abbreviation,
                                    homeAbbr = match.homeTeam.abbreviation,
                                    awayColor = awayColor,
                                    homeColor = homeColor
                                )
                            }
                        }
                    }
                    if (detail.injuries.isNotEmpty()) {
                        item(key = "injuries_card") {
                            Box(modifier = Modifier.padding(bottom = 8.dp)) {
                                InjuriesSectionCard(
                                    injuries = detail.injuries,
                                    awayAbbr = match.awayTeam.abbreviation,
                                    homeAbbr = match.homeTeam.abbreviation,
                                    awayColor = awayColor,
                                    homeColor = homeColor
                                )
                            }
                        }
                    }
                    if (detail.awayLineup.isNotEmpty() || detail.homeLineup.isNotEmpty()) {
                        item(key = "lineups_card") {
                            Box(modifier = Modifier.padding(bottom = 8.dp)) {
                                LineupsSectionCard(
                                    awayLineup = detail.awayLineup,
                                    homeLineup = detail.homeLineup,
                                    awayAbbr = match.awayTeam.abbreviation,
                                    homeAbbr = match.homeTeam.abbreviation,
                                    awayColor = awayColor,
                                    homeColor = homeColor
                                )
                            }
                        }
                    }
                    item(key = "match_info_card") {
                        Box(modifier = Modifier.padding(bottom = 8.dp)) {
                            val predictorHasOdds = detail.predictor?.let {
                                !it.spreadText.isNullOrBlank() || !it.overUnderText.isNullOrBlank()
                            } ?: false
                            MatchRealInfoCard(
                                match = match,
                                attendance = detail.attendance,
                                officials = detail.officials,
                                weatherSummary = detail.weatherSummary,
                                hideDuplicateOdds = predictorHasOdds || hideOdds
                            )
                        }
                    }
                    if (detail.leaders.isNotEmpty()) {
                        item(key = "overview_leaders_preview") {
                            Surface(
                                onClick = { selectedTab = 3 },
                                shape = RoundedCornerShape(28.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = strings.leadersTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = strings.viewAllArrow,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    detail.leaders.take(3).forEach { leader ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            PlayerAvatar(
                                                playerName = leader.playerName,
                                                headshotUrl = leader.headshotUrl,
                                                headshotUrls = leader.headshotUrls,
                                                teamColorHex = leader.teamColorHex,
                                                jerseyNumber = leader.jerseyNumber,
                                                size = 44.dp,
                                                modifier = Modifier.padding(end = 8.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                                Text(
                                                    text = "${leader.playerName} (${leader.teamAbbreviation})",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Visible
                                                )
                                                Text(
                                                    text = leader.category,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = leader.displayValue,
                                                style = ClockMonoStyle,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (!match.officialUrl.isNullOrBlank()) {
                        item(key = "official_btn") {
                            FilledTonalButton(
                                onClick = {
                                    openSafeExternalUrl(context, match.officialUrl)
                                },
                                shapes = ButtonDefaults.shapes(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.openOfficialPage)
                            }
                        }
                    }
                    if (detail.winProbHome.size >= 2) {
                        item(key = "momentum_chart") {
                            InteractiveWinProbCard(
                                winProbHome = detail.winProbHome,
                                awayAbbr = match.awayTeam.abbreviation,
                                homeAbbr = match.homeTeam.abbreviation,
                                awayColor = awayColor,
                                homeColor = homeColor,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                    }
                    if (detailVideos.isNotEmpty()) {
                        item(key = "vid_header") {
                            Text(
                                text = strings.highlightsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 6.dp, bottom = 4.dp, start = 4.dp)
                            )
                        }
                        itemsIndexed(detailVideos, key = { _, v -> v.id }, contentType = { _, _ -> "video_row" }) { idx, vid ->
                            Surface(
                                onClick = {
                                    if (!vid.streamUrl.isNullOrBlank()) activeVideo = vid
                                    else if (!vid.externalUrl.isNullOrBlank()) {
                                        openSafeExternalUrl(context, vid.externalUrl)
                                    }
                                },
                                shape = segmentedListItemShape(idx, detailVideos.size),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth().animateItem(fadeInSpec = MaterialTheme.motionScheme.fastEffectsSpec(), fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(), placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayCircleFilled, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(vid.title, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                                        Text(vid.durationLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (state.isLoading && detail.plays.isEmpty()) {
                        item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { ContainedLoadingIndicator() } }
                    } else if (detail.plays.isEmpty()) {
                        item { EmptyTabHint(strings.noPlaysYet) }
                    } else {
                        val keyPlayCount = detail.plays.count { it.isScoringPlay }
                        val filteredPlays = if (showKeyPlaysOnly) detailPlays.filter { it.isScoringPlay } else detailPlays
                        item(key = "plays_filter_bar") {
                            val extra = extraStrings
                            val playsLocale = LocalLocale.current.platformLocale
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 4.dp)
                            ) {
                                val allBg by animateColorAsState(
                                    targetValue = if (!showKeyPlaysOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    animationSpec = motionScheme.fastEffectsSpec(),
                                    label = "plays_all_bg"
                                )
                                val allFg by animateColorAsState(
                                    targetValue = if (!showKeyPlaysOnly) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    animationSpec = motionScheme.fastEffectsSpec(),
                                    label = "plays_all_fg"
                                )
                                val keyBg by animateColorAsState(
                                    targetValue = if (showKeyPlaysOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    animationSpec = motionScheme.fastEffectsSpec(),
                                    label = "plays_key_bg"
                                )
                                val keyFg by animateColorAsState(
                                    targetValue = if (showKeyPlaysOnly) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    animationSpec = motionScheme.fastEffectsSpec(),
                                    label = "plays_key_fg"
                                )
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(CircleShape)
                                        .selectable(selected = !showKeyPlaysOnly, role = Role.RadioButton) { showKeyPlaysOnly = false }
                                        .testTag("plays_filter_all")
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = allBg,
                                        modifier = Modifier.height(36.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        ) {
                                            Text(
                                                text = String.format(playsLocale, extra.playsAllFormat, detail.plays.size),
                                                style = if (!showKeyPlaysOnly) MaterialTheme.typography.labelLargeEmphasized else MaterialTheme.typography.labelLarge,
                                                maxLines = 2,
                                                color = allFg
                                            )
                                        }
                                    }
                                }
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(CircleShape)
                                        .selectable(selected = showKeyPlaysOnly, role = Role.RadioButton) { showKeyPlaysOnly = true }
                                        .testTag("plays_filter_key")
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = keyBg,
                                        modifier = Modifier.height(36.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        ) {
                                            Text(
                                                text = String.format(playsLocale, extra.playsKeyFormat, keyPlayCount),
                                                style = if (showKeyPlaysOnly) MaterialTheme.typography.labelLargeEmphasized else MaterialTheme.typography.labelLarge,
                                                maxLines = 2,
                                                color = keyFg
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (filteredPlays.isEmpty()) {
                            item { EmptyTabHint(extraStrings.noKeyPlaysYet) }
                        } else {
                            items(filteredPlays, key = { it.id }, contentType = { "play_row" }) { play ->
                                PlayEventTimelineRow(play = play, modifier = Modifier.animateItem(fadeInSpec = MaterialTheme.motionScheme.fastEffectsSpec(), fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(), placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec()))
                            }
                        }
                    }
                }

                2 -> {
                    if (state.isLoading && detail.stats.isEmpty() && detail.playerBoxScores.isEmpty()) {
                        item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { ContainedLoadingIndicator(indicatorColor = leadingAccent) } }
                    } else if (detail.stats.isEmpty() && detail.playerBoxScores.isEmpty() && detail.shotCoordinates.isEmpty()) {
                        item { EmptyTabHint(strings.noStatsYet) }
                    } else {
                        if (detail.stats.isNotEmpty()) {
                            item(key = "stats_header", contentType = "stats_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp)
                                        .padding(bottom = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(match.awayTeam.shortName, style = MaterialTheme.typography.titleSmall, color = awayColor, fontWeight = FontWeight.Bold)
                                    Text(match.homeTeam.shortName, style = MaterialTheme.typography.titleSmall, color = homeColor, fontWeight = FontWeight.Bold)
                                }
                            }
                            itemsIndexed(detailStats, key = { idx, stat -> "${idx}_${stat.label}" }, contentType = { _, _ -> "stat_row" }) { idx, stat ->
                                StatComparisonBar(
                                    stat = stat,
                                    awayColor = awayColor,
                                    homeColor = homeColor,
                                    shape = segmentedListItemShape(idx, detailStats.size),
                                    modifier = Modifier.animateItem(fadeInSpec = MaterialTheme.motionScheme.fastEffectsSpec(), fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(), placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                                )
                            }
                        }

                        if (detail.shotCoordinates.isNotEmpty()) {
                            item(key = "shot_chart_canvas") {
                                ShotChartCanvasCard(
                                    shots = detail.shotCoordinates,
                                    awayAbbr = match.awayTeam.abbreviation,
                                    homeAbbr = match.homeTeam.abbreviation,
                                    awayColor = awayColor,
                                    homeColor = homeColor,
                                    modifier = Modifier.padding(top = if (detail.stats.isNotEmpty()) 12.dp else 0.dp)
                                )
                            }
                        }

                        if (detail.playerBoxScores.isNotEmpty()) {
                            val safeBoxIdx = selectedBoxScoreTeamIdx.coerceIn(0, detail.playerBoxScores.lastIndex)
                            val activeGroup = detail.playerBoxScores[safeBoxIdx]
                            item(key = "box_score_section") {
                                val groupAccent = readableTeamAccent(activeGroup.teamColorHex, if (safeBoxIdx == 0) awayColor else homeColor)
                                BoxScoreTableCard(
                                    groups = detail.playerBoxScores,
                                    selectedIndex = safeBoxIdx,
                                    accentColor = groupAccent,
                                    awayColor = awayColor,
                                    homeColor = homeColor,
                                    onSelectTeam = { selectedBoxScoreTeamIdx = it },
                                    modifier = Modifier.padding(top = if (detail.stats.isNotEmpty() || detail.shotCoordinates.isNotEmpty()) 12.dp else 0.dp)
                                )
                            }
                        }
                    }
                }

                3 -> {
                    if (state.isLoading && detail.leaders.isEmpty()) {
                        item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { ContainedLoadingIndicator() } }
                    } else if (detail.leaders.isEmpty()) {
                        item { EmptyTabHint(strings.noLeadersYet) }
                    } else {
                        itemsIndexed(detailLeaders, key = { _, it -> "${it.teamAbbreviation}_${it.category}_${it.playerName}" }, contentType = { _, _ -> "leader_row" }) { idx, leader ->
                            LeaderCard(
                                leader = leader,
                                shape = segmentedListItemShape(idx, detailLeaders.size),
                                modifier = Modifier.animateItem(fadeInSpec = MaterialTheme.motionScheme.fastEffectsSpec(), fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(), placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                            )
                        }
                    }
                }
            }
                }
            }
                // Soft top scroll-under fade gradient at top edge of list
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(bgColor, Color.Transparent)
                            )
                        )
                )
            }
        }

        // Full-bleed Upper Hero & Floating Pinned Header with Upper-to-Lower Gradient Transition
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(currentHeroHeightDp)
                    .background(bgColor)
                    .drawBehind {
                        // Dual-team horizontal atmospheric wash
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    awayColor.copy(alpha = 0.34f),
                                    bgColor.copy(alpha = 0.12f),
                                    homeColor.copy(alpha = 0.34f)
                                )
                            )
                        )
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(awayColor.copy(alpha = 0.24f), Color.Transparent),
                                center = Offset(size.width * 0.14f, size.height * 0.22f),
                                radius = size.width * 0.65f
                            )
                        )
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(homeColor.copy(alpha = 0.24f), Color.Transparent),
                                center = Offset(size.width * 0.86f, size.height * 0.22f),
                                radius = size.width * 0.65f
                            )
                        )
                        // Vertical transition gradient melting smoothly into lower half background
                        drawRect(
                            brush = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Transparent,
                                    0.50f to bgColor.copy(alpha = 0.16f),
                                    0.80f to bgColor.copy(alpha = 0.72f),
                                    1.0f to bgColor
                                )
                            )
                        )
                    }
                    .then(
                        if (collapseFraction > 0.6f) {
                            Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClickLabel = extraStrings.expandCd,
                                role = Role.Button
                            ) {
                                collapseScope.launch {
                                    collapseAnim.snapTo(heroCollapsePx)
                                    collapseAnim.animateTo(
                                        targetValue = 0f,
                                        animationSpec = motionScheme.defaultSpatialSpec()
                                    ) {
                                        heroCollapsePx = value
                                    }
                                }
                            }
                        } else {
                            Modifier
                        }
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)
                        .align(Alignment.TopCenter)
                ) {
                    // Top Action Bar (status bar safe area)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = lerp(6.dp, 0.dp, collapseFraction)),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FilledTonalIconButton(
                            onClick = onBack,
                            shapes = IconButtonDefaults.shapes(),
                            modifier = Modifier.testTag("detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.back
                            )
                        }
                        val leagueAlpha = (1f - collapseFraction * 1.6f).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                                .graphicsLayer { alpha = leagueAlpha },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = leagueIcon(match.league),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = match.league.localizedShortName(strings.language),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Visible
                                    )
                                }
                            }
                        }
                        val extra = extraStrings
                        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                            if (match.status == MatchStatus.UPCOMING) {
                                FilledTonalIconButton(
                                    onClick = {
                                        CalendarIntentHelper.addMatchReminder(
                                            context = context,
                                            title = "${match.awayTeam.shortName} vs ${match.homeTeam.shortName}",
                                            description = "${match.league.localizedDisplayName(strings.language)} · ${match.statusDetail}",
                                            location = match.venue,
                                            startTimeMillis = match.startTimeMillis,
                                            reminderLeadMinutes = reminderLeadMinutes
                                        )
                                    },
                                    shapes = IconButtonDefaults.shapes(),
                                    modifier = Modifier.testTag("detail_calendar_button")
                                ) {
                                    Icon(Icons.Rounded.Event, contentDescription = extra.addToCalendarCd, modifier = Modifier.size(20.dp))
                                }
                            }
                            if (match.status != MatchStatus.FINAL) {
                                val pinRotation = animateFloatAsState(
                                    targetValue = if (isPinnedLive) 0f else 42f,
                                    animationSpec = motionScheme.fastSpatialSpec(),
                                    label = "detail_pin_rot"
                                )
                                FilledTonalIconToggleButton(
                                    checked = isPinnedLive,
                                    onCheckedChange = { onTogglePinLive(match) },
                                    shapes = IconButtonDefaults.toggleableShapes(),
                                    modifier = Modifier.testTag("detail_pin_live_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = if (isPinnedLive) extra.unpinLiveCd else extra.pinLiveCd,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .graphicsLayer { rotationZ = pinRotation.value }
                                    )
                                }
                            }
                            FilledTonalIconButton(
                                onClick = {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "${strings.shareScorePrefix}${match.awayTeam.shortName} ${match.awayTeam.scoreText} - ${match.homeTeam.scoreText} ${match.homeTeam.shortName} (${match.statusDetail})"
                                        )
                                    }
                                    runCatching { context.startActivity(Intent.createChooser(sendIntent, strings.shareScoreChooser)) }
                                },
                                shapes = IconButtonDefaults.shapes(),
                                modifier = Modifier.testTag("detail_share_button")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = strings.shareScoreCd, modifier = Modifier.size(20.dp))
                            }
                            FilledTonalIconToggleButton(
                                checked = isFollowed,
                                onCheckedChange = { onToggleFollow(match) },
                                shapes = IconButtonDefaults.toggleableShapes(),
                                modifier = Modifier.testTag("detail_follow_button")
                            ) {
                                AnimatedFollowBellIcon(
                                    isFollowed = isFollowed,
                                    contentDescription = if (isFollowed) strings.removeFollowCd else strings.addFollowCd,
                                    activeTint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    inactiveTint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    iconSize = 20.dp
                                )
                            }
                        }
                    }

                    // Expanded Status & Series header (collapses height & alpha continuously with zero snap)
                    val expandedHeaderProgress = (1f - collapseFraction * 1.85f).coerceIn(0f, 1f)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .collapseHeightFraction(
                                fractionProvider = { expandedHeaderProgress },
                                alphaProvider = { (1f - collapseFraction * 2.2f).coerceIn(0f, 1f) }
                            )
                            .padding(bottom = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (match.status == MatchStatus.LIVE) {
                            PulsingLivePill(label = match.statusDetail)
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f)
                            ) {
                                Text(
                                    text = match.statusDetail,
                                    style = ClockMonoStyle,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (!match.seriesOrRound.isNullOrBlank()) {
                            Text(
                                text = match.seriesOrRound,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Visible
                            )
                        }
                    }

                    val isGoalSport = match.league.isSoccer ||
                        match.league.category == SportCategory.HOCKEY ||
                        match.league.category == SportCategory.BASEBALL

                    // Main Team + Per-Team Score Columns (shrink & glide upward smoothly on scroll)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        DetailTeamScoreColumn(
                            matchId = match.id,
                            side = "away",
                            team = match.awayTeam,
                            accent = awayColor,
                            isLeading = awayLeads,
                            isLive = match.status == MatchStatus.LIVE,
                            isGoalSport = isGoalSport,
                            roleLabel = strings.awayRole,
                            isFavorite = awayIsFav,
                            collapseFractionProvider = { collapseFraction },
                            onToggleFavorite = {
                                onToggleFavoriteTeam(
                                    match.awayTeam.id,
                                    match.league.id,
                                    match.awayTeam.name,
                                    match.awayTeam.abbreviation,
                                    match.awayTeam.logoUrl,
                                    match.awayTeam.colorHex
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )

                        // Center divider (cross-fades smoothly into compact status pill when scrolled up)
                        val centerPillAlpha = ((collapseFraction - 0.32f) / 0.45f).coerceIn(0f, 1f)
                        val dividerAlpha = (1f - collapseFraction * 2.4f).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier.width(lerp(20.dp, 88.dp, collapseFraction)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 4.dp, height = 26.dp)
                                    .clip(CircleShape)
                                    .graphicsLayer { alpha = dividerAlpha }
                                    .background(leadingAccent.copy(alpha = 0.55f))
                            )
                            Surface(
                                shape = CircleShape,
                                color = if (match.status == MatchStatus.LIVE) {
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
                                },
                                modifier = Modifier.graphicsLayer { alpha = centerPillAlpha }
                            ) {
                                Text(
                                    text = match.statusDetail,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (match.status == MatchStatus.LIVE) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    maxLines = 2,
                                    overflow = TextOverflow.Visible,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        DetailTeamScoreColumn(
                            matchId = match.id,
                            side = "home",
                            team = match.homeTeam,
                            accent = homeColor,
                            isLeading = homeLeads,
                            isLive = match.status == MatchStatus.LIVE,
                            isGoalSport = isGoalSport,
                            roleLabel = strings.homeRole,
                            isFavorite = homeIsFav,
                            collapseFractionProvider = { collapseFraction },
                            onToggleFavorite = {
                                onToggleFavoriteTeam(
                                    match.homeTeam.id,
                                    match.league.id,
                                    match.homeTeam.name,
                                    match.homeTeam.abbreviation,
                                    match.homeTeam.logoUrl,
                                    match.homeTeam.colorHex
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Quarter / Set / Inning Linescore Strip (collapses smoothly without layout pop)
                    if (hasLinescores) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .collapseHeightFraction(
                                    fractionProvider = { expandedHeaderProgress },
                                    alphaProvider = { (1f - collapseFraction * 2.2f).coerceIn(0f, 1f) }
                                )
                                .padding(horizontal = 20.dp)
                                .padding(bottom = 12.dp)
                        ) {
                            LinescoreStrip(
                                away = match.awayTeam,
                                home = match.homeTeam,
                                isLive = match.status == MatchStatus.LIVE,
                                isGoalSport = isGoalSport
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(lerp(12.dp, 2.dp, collapseFraction)))
                    }
                }
            }

            // Floating bottom gradient overhang faded strictly on GPU layer (zero insert/remove pop)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .graphicsLayer { alpha = collapseFraction }
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(bgColor, Color.Transparent)
                        )
                    )
            )
        }
    }
    }
}

@Composable
private fun LinescoreStrip(
    away: TeamInfo,
    home: TeamInfo,
    isLive: Boolean = false,
    isGoalSport: Boolean = false
) {
    val count = minOf(away.linescores.size, home.linescores.size, 6)
    val awayLeads = away.score >= home.score
    val homeLeads = home.score >= away.score
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = appStrings.lineScoreTeam,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.width(40.dp)
            )
            repeat(count) { idx ->
                Text(
                    text = "${idx + 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = appStrings.lineScoreTotal,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.width(40.dp)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = away.abbreviation,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Visible,
                modifier = Modifier.width(40.dp)
            )
            away.linescores.take(count).forEach {
                Text(it, style = ClockMonoStyle, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
            Surface(
                shape = CircleShape,
                color = if (awayLeads) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                modifier = Modifier.width(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 2.dp)) {
                    RollingScoreText(
                        scoreText = away.scoreText,
                        isLeading = awayLeads,
                        animate = isLive,
                        isGoalSport = isGoalSport,
                        accentFlash = MaterialTheme.colorScheme.secondary,
                        style = ClockMonoStyle.copy(fontWeight = if (awayLeads) FontWeight.ExtraBold else FontWeight.Medium),
                        color = if (awayLeads) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = home.abbreviation,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Visible,
                modifier = Modifier.width(40.dp)
            )
            home.linescores.take(count).forEach {
                Text(it, style = ClockMonoStyle, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            }
            Surface(
                shape = CircleShape,
                color = if (homeLeads) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                modifier = Modifier.width(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 2.dp)) {
                    RollingScoreText(
                        scoreText = home.scoreText,
                        isLeading = homeLeads,
                        animate = isLive,
                        isGoalSport = isGoalSport,
                        accentFlash = MaterialTheme.colorScheme.primary,
                        style = ClockMonoStyle.copy(fontWeight = if (homeLeads) FontWeight.ExtraBold else FontWeight.Medium),
                        color = if (homeLeads) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun Modifier.collapseHeightFraction(
    fractionProvider: () -> Float,
    alphaProvider: () -> Float = fractionProvider
): Modifier = this.layout { measurable, constraints ->
    val hFrac = fractionProvider().coerceIn(0f, 1f)
    if (hFrac <= 0.001f) {
        layout(0, 0) {}
    } else {
        val placeable = measurable.measure(constraints.copy(minHeight = 0))
        val targetHeight = (placeable.height * hFrac).roundToInt().coerceAtLeast(0)
        val alphaVal = alphaProvider().coerceIn(0f, 1f)
        layout(placeable.width, targetHeight) {
            if (targetHeight > 0 && alphaVal > 0.001f) {
                placeable.placeRelativeWithLayer(0, 0) {
                    alpha = alphaVal
                }
            }
        }
    }
}

private fun Modifier.gpuScaledBox(scaleProvider: () -> Float): Modifier = this.layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val s = scaleProvider().coerceIn(0.1f, 1.5f)
    val scaledW = (placeable.width * s).roundToInt().coerceAtLeast(1)
    val scaledH = (placeable.height * s).roundToInt().coerceAtLeast(1)
    layout(scaledW, scaledH) {
        val offsetX = ((scaledW - placeable.width) * 0.5f).roundToInt()
        val offsetY = ((scaledH - placeable.height) * 0.5f).roundToInt()
        placeable.placeRelativeWithLayer(offsetX, offsetY) {
            scaleX = s
            scaleY = s
        }
    }
}

@Composable
private fun DetailTeamScoreColumn(
    matchId: String = "",
    side: String = "",
    team: TeamInfo,
    accent: Color,
    isLeading: Boolean,
    isLive: Boolean = false,
    isGoalSport: Boolean = false,
    roleLabel: String = "",
    isFavorite: Boolean = false,
    collapseFractionProvider: () -> Float = { 0f },
    onToggleFavorite: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val c = collapseFractionProvider().coerceIn(0f, 1f)
    val extraCollapse = (1f - c * 1.9f).coerceIn(0f, 1f)
    val extraAlpha = (1f - c * 2.4f).coerceIn(0f, 1f)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(lerp(4.dp, 1.dp, c))
    ) {
        val isPortrait = team.logoUrl?.contains("/headshots/") == true
        Surface(
            shape = CircleShape,
            color = accent.copy(alpha = 0.24f),
            modifier = Modifier
                .gpuScaledBox { lerp(1f, 0.42f, collapseFractionProvider().coerceIn(0f, 1f)) }
                .size(64.dp)
                .sharedMatchElement(matchId, "logo-$side")
        ) {
            Box(contentAlignment = Alignment.Center) {
                TeamLogoBadge(
                    team = team,
                    size = if (isPortrait) 62.dp else 56.dp
                )
            }
        }
        Text(
            text = team.shortName,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Visible,
            textAlign = TextAlign.Center,
            modifier = Modifier.gpuScaledBox { lerp(1f, 0.78f, collapseFractionProvider().coerceIn(0f, 1f)) }
                .sharedMatchBounds(matchId, "name-$side")
        )
        Column(
            modifier = Modifier.collapseHeightFraction(
                fractionProvider = { extraCollapse },
                alphaProvider = { extraAlpha }
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val metaText = listOf(roleLabel, team.record).filter { it.isNotBlank() }.joinToString(" · ")
            if (metaText.isNotBlank()) {
                Text(
                    text = metaText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Visible
                )
            }
            val favOnColor = contrastOnAccent(accent)
            val favMotion = MaterialTheme.motionScheme
            val favBg by animateColorAsState(
                targetValue = if (isFavorite) accent else accent.copy(alpha = 0.16f),
                animationSpec = favMotion.fastEffectsSpec(),
                label = "detail_fav_bg"
            )
            val favFg by animateColorAsState(
                targetValue = if (isFavorite) favOnColor else accent,
                animationSpec = favMotion.fastEffectsSpec(),
                label = "detail_fav_fg"
            )
            val favScale = remember { Animatable(1f) }
            var favInit by remember { mutableStateOf(false) }
            LaunchedEffect(isFavorite) {
                if (!favInit) {
                    favInit = true
                    return@LaunchedEffect
                }
                favScale.animateTo(1.2f, favMotion.fastSpatialSpec())
                favScale.animateTo(1f, favMotion.fastSpatialSpec())
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) {
                        if (collapseFractionProvider() < 0.35f) onToggleFavorite()
                    }
                    .testTag("detail_fav_team_${team.id}")
            ) {
                Surface(
                    shape = CircleShape,
                    color = favBg,
                    modifier = Modifier
                        .height(28.dp)
                        .graphicsLayer {
                            scaleX = favScale.value
                            scaleY = favScale.value
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        AnimatedContent(
                            targetState = isFavorite,
                            transitionSpec = {
                                (scaleIn(favMotion.fastSpatialSpec(), initialScale = 0.65f) + fadeIn(favMotion.fastEffectsSpec()))
                                    .togetherWith(scaleOut(favMotion.fastSpatialSpec(), targetScale = 0.6f) + fadeOut(favMotion.fastEffectsSpec()))
                            },
                            label = "detail_fav_heart"
                        ) { fav ->
                            Icon(
                                imageVector = if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (fav) appStrings.removeFollowCd else appStrings.addFollowCd,
                                tint = favFg,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = if (isFavorite) extraStrings.followedTeam else extraStrings.followTeam,
                            style = MaterialTheme.typography.labelSmall,
                            color = favFg,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2
                        )
                    }
                }
            }
        }
        // Score displayed directly underneath each team (GPU-scaled for 120fps scroll)
        RollingScoreText(
            scoreText = team.scoreText,
            isLeading = isLeading,
            isHero = true,
            animate = isLive,
            triggerHaptics = isLive,
            isGoalSport = isGoalSport,
            accentFlash = accent,
            style = ScoreDisplayLarge.copy(
                fontSize = 38.sp,
                lineHeight = 42.sp
            ),
            modifier = Modifier.gpuScaledBox { lerp(1f, 0.54f, collapseFractionProvider().coerceIn(0f, 1f)) }
                .sharedMatchBounds(matchId, "score-$side")
        )
    }
}

@Composable
private fun PlayEventTimelineRow(play: PlayEvent, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Timeline dot & vertical rail
        Column(
            modifier = Modifier
                .width(16.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .size(if (play.isScoringPlay) 12.dp else 8.dp)
                    .clip(CircleShape)
                    .background(
                        if (play.isScoringPlay) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    )
            )
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            )
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (play.isScoringPlay) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (play.isScoringPlay) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = appStrings.scoringPlayBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = listOf(play.periodDisplay, play.clockDisplay).filter { it.isNotBlank() }.joinToString(" · "),
                            style = ClockMonoStyle,
                            color = if (play.isScoringPlay) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (play.scoreAfter != null) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                            Text(
                                text = play.scoreAfter,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = play.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (play.isScoringPlay) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun MatchRealInfoCard(
    match: MatchItem,
    attendance: String?,
    officials: List<String> = emptyList(),
    weatherSummary: String? = null,
    hideDuplicateOdds: Boolean = false
) {
    val strings = appStrings
    val kickoffLocale = LocalLocale.current.platformLocale
    val kickoffFormatted = remember(match.startTimeMillis, kickoffLocale) {
        if (match.startTimeMillis > 0L) {
            java.text.SimpleDateFormat("yyyy/M/d HH:mm", kickoffLocale)
                .format(java.util.Date(match.startTimeMillis))
        } else null
    }
    val rows = buildList {
        if (!match.headline.isNullOrBlank()) add(Triple(Icons.Rounded.LiveTv, strings.headlineLabel, match.headline))
        if (!match.seriesOrRound.isNullOrBlank()) add(Triple(Icons.Rounded.EmojiEvents, strings.seriesRoundLabel, match.seriesOrRound))
        if (kickoffFormatted != null) add(Triple(Icons.Rounded.Schedule, strings.kickoffTimeLabel, kickoffFormatted))
        if (!hideDuplicateOdds && !match.oddsDisplay.isNullOrBlank()) add(Triple(Icons.AutoMirrored.Rounded.TrendingUp, strings.oddsLabel, match.oddsDisplay))
        if (match.venue.isNotBlank()) add(Triple(Icons.Rounded.LocationOn, strings.venueLabel, match.venue))
        if (!weatherSummary.isNullOrBlank()) add(Triple(Icons.Rounded.Thermostat, extraStrings.weatherLabel, weatherSummary))
        if (!attendance.isNullOrBlank()) add(Triple(Icons.Rounded.Groups, strings.attendanceLabel, attendance))
        if (match.broadcasts.isNotEmpty()) add(Triple(Icons.Rounded.LiveTv, strings.broadcastLabel, match.broadcasts.joinToString(" · ")))
        if (officials.isNotEmpty()) add(Triple(Icons.Rounded.Gavel, strings.officialsLabel, officials.joinToString(" · ")))
    }
    if (rows.isEmpty()) {
        EmptyTabHint(strings.noExtraInfoYet)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        rows.forEachIndexed { idx, (icon, label, value) ->
            Surface(
                shape = segmentedListItemShape(idx, rows.size),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatComparisonBar(
    stat: TeamStatRow,
    awayColor: Color = MaterialTheme.colorScheme.secondary,
    homeColor: Color = MaterialTheme.colorScheme.primary,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    modifier: Modifier = Modifier
) {
    val total = (stat.awayValue + stat.homeValue).coerceAtLeast(0.001f)
    var revealed by remember(stat.label) { mutableStateOf(false) }
    LaunchedEffect(stat.label) { revealed = true }
    val targetAway = if (revealed) (stat.awayValue / total).coerceIn(0.05f, 0.95f) else 0.5f
    val awayRatio by animateFloatAsState(
        targetValue = targetAway,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "away_stat_bar"
    )
    val awayLeads = stat.awayValue > stat.homeValue
    val homeLeads = stat.homeValue > stat.awayValue
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stat.awayDisplay,
                style = ClockMonoStyle,
                fontWeight = if (awayLeads) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (awayLeads) awayColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(stat.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(
                stat.homeDisplay,
                style = ClockMonoStyle,
                fontWeight = if (homeLeads) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (homeLeads) homeColor else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .clip(CircleShape),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(awayRatio)
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(awayColor.copy(alpha = if (homeLeads) 0.34f else 1f))
            )
            Box(
                modifier = Modifier
                    .weight(1f - awayRatio)
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(homeColor.copy(alpha = if (awayLeads) 0.34f else 1f))
            )
        }
    }
}

@Composable
private fun LeaderCard(
    leader: GameLeader,
    shape: RoundedCornerShape = RoundedCornerShape(28.dp),
    modifier: Modifier = Modifier
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PlayerAvatar(
                playerName = leader.playerName,
                headshotUrl = leader.headshotUrl,
                headshotUrls = leader.headshotUrls,
                teamColorHex = leader.teamColorHex,
                jerseyNumber = leader.jerseyNumber,
                size = 64.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = leader.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    if (leader.teamAbbreviation.isNotBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest
                        ) {
                            Text(
                                text = leader.teamAbbreviation,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = leader.playerName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Visible
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest
            ) {
                Text(
                    text = leader.displayValue,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyTabHint(text: String) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 40.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RecentFormAndSeriesCard(
    awayAbbr: String,
    homeAbbr: String,
    awayColor: Color,
    homeColor: Color,
    awayForm: List<RecentFormGame>,
    homeForm: List<RecentFormGame>,
    seasonSeriesSummary: String?
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = extraStrings.recentFormTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            if (!seasonSeriesSummary.isNullOrBlank()) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    Text(
                        text = seasonSeriesSummary,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
            if (awayForm.isNotEmpty()) {
                TeamFormStrip(abbr = awayAbbr, accent = awayColor, games = awayForm)
            }
            if (homeForm.isNotEmpty()) {
                TeamFormStrip(abbr = homeAbbr, accent = homeColor, games = homeForm)
            }
        }
    }
}

@Composable
private fun TeamFormStrip(
    abbr: String,
    accent: Color,
    games: List<RecentFormGame>
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            shape = CircleShape,
            color = accent.copy(alpha = 0.2f),
            modifier = Modifier.width(56.dp)
        ) {
            Text(
                text = abbr,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            games.take(5).forEach { game ->
                val bg = when (game.outcome) {
                    "W" -> accent
                    "L" -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerHighest
                }
                val fg = when (game.outcome) {
                    "W" -> contrastOnAccent(accent)
                    "L" -> MaterialTheme.colorScheme.onErrorContainer
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    shape = CircleShape,
                    color = bg,
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = game.outcome.ifBlank { "-" },
                            style = MaterialTheme.typography.labelSmall,
                            color = fg,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BoxScoreTableCard(
    groups: List<PlayerBoxScoreGroup>,
    selectedIndex: Int,
    accentColor: Color,
    awayColor: Color,
    homeColor: Color,
    onSelectTeam: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val active = groups[selectedIndex]
    val hScroll = rememberScrollState()
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val extra = extraStrings
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = extra.playerBoxScoreTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    groups.forEachIndexed { idx, group ->
                        val activeChip = idx == selectedIndex
                        val chipColor = if (idx == 0) awayColor else homeColor
                        val chipBg by animateColorAsState(
                            targetValue = if (activeChip) chipColor else chipColor.copy(alpha = 0.16f),
                            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                            label = "boxscore_chip_bg"
                        )
                        val chipFg by animateColorAsState(
                            targetValue = if (activeChip) contrastOnAccent(chipColor) else chipColor,
                            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                            label = "boxscore_chip_fg"
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height(48.dp)
                                .clip(CircleShape)
                                .selectable(selected = activeChip, role = Role.RadioButton) { onSelectTeam(idx) }
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = chipBg,
                                modifier = Modifier.height(34.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                ) {
                                    Text(
                                        text = group.teamAbbr,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = chipFg,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val boxMotion = MaterialTheme.motionScheme
            AnimatedContent(
                targetState = selectedIndex,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(boxMotion.fastSpatialSpec()) { dir * (it / 16) } + fadeIn(boxMotion.fastEffectsSpec()))
                        .togetherWith(slideOutHorizontally(boxMotion.fastSpatialSpec()) { -dir * (it / 16) } + fadeOut(boxMotion.fastEffectsSpec()))
                },
                label = "boxscore_team_switch"
            ) { animIdx ->
                val shownGroup = groups[animIdx.coerceIn(0, groups.lastIndex)]
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(accentColor.copy(alpha = 0.12f))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = extra.playerColumnLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(160.dp)
                        )
                        Row(modifier = Modifier.horizontalScroll(hScroll)) {
                            shownGroup.labels.forEach { label ->
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Visible,
                                    modifier = Modifier.width(56.dp)
                                )
                            }
                        }
                    }

                    shownGroup.players.forEachIndexed { idx, player ->
                        val rowBg = if (idx % 2 == 0) Color.Transparent
                        else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(rowBg)
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.width(160.dp).padding(end = 8.dp)
                            ) {
                                PlayerAvatar(
                                    playerName = player.playerName,
                                    headshotUrl = player.headshotUrl,
                                    headshotUrls = player.headshotUrls,
                                    jerseyNumber = player.jerseyNumber,
                                    size = 36.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = player.shortName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (player.isStarter) FontWeight.SemiBold else FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2
                                    )
                                    if (player.position.isNotBlank()) {
                                        Text(
                                            text = player.position,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                            Row(modifier = Modifier.horizontalScroll(hScroll)) {
                                player.stats.forEach { statVal ->
                                    Text(
                                        text = statVal,
                                        style = ClockMonoStyle,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Visible,
                                        modifier = Modifier.width(56.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
