package com.example.ui.screens

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FavoriteTeam
import com.example.data.model.FollowedMatch
import com.example.data.model.MatchItem
import com.example.data.model.MatchStatus
import com.example.data.model.SportLeague
import com.example.ui.components.FeaturedLiveHeroCard
import com.example.ui.components.LeagueFilterRow
import com.example.ui.components.MatchScoreCard
import com.example.ui.components.PredictiveBackDecelerateEasing
import com.example.ui.components.ProgressiveGlassHeader
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.SettingsActionButton
import com.example.ui.components.leagueIcon
import com.example.ui.components.segmentedListItemShape
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedDisplayName
import com.example.ui.i18n.localizedLabel
import com.example.ui.i18n.localizedShortName
import com.example.ui.viewmodel.ScoreboardUiState
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

private data class HomeMatchStats(
    val liveCounts: Map<SportLeague, Int>,
    val totalCounts: Map<SportLeague, Int>
)

private data class GroupedMatches(
    val live: List<MatchItem>,
    val upcoming: List<MatchItem>,
    val final: List<MatchItem>
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun ScoresScreen(
    state: ScoreboardUiState,
    followedMatches: List<FollowedMatch>,
    onSelectLeague: (SportLeague) -> Unit,
    onToggleFollowedOnly: () -> Unit,
    onSelectDateOffset: (Int) -> Unit,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenMatch: (String) -> Unit,
    onToggleFollow: (MatchItem) -> Unit,
    onOpenNewsLeague: (SportLeague) -> Unit = {},
    unreadAlertCount: Int = 0,
    onOpenSettings: () -> Unit = {},
    pinnedLeagueIds: List<String> = emptyList(),
    favoriteTeams: List<FavoriteTeam> = emptyList(),
    onSelectStatusFilter: (MatchStatus?) -> Unit = {},
    onTogglePinLeague: (SportLeague) -> Unit = {},
    hideSpoilers: Boolean = false,
    hideOdds: Boolean = false,
    hideFinalScores: Boolean = false,
    hazeState: HazeState = rememberHazeState(),
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val searchBackScope = rememberCoroutineScope()
    val searchBackProgress = remember { Animatable(0f) }
    val searchMotionScheme = MaterialTheme.motionScheme
    val strings = appStrings
    var searchExpanded by remember { mutableStateOf(false) }
    var showSportsSheet by remember { mutableStateOf(false) }

    PredictiveBackHandler(enabled = searchExpanded && !showSportsSheet) { progressFlow: Flow<BackEventCompat> ->
        try {
            progressFlow.collect { event ->
                searchBackProgress.snapTo(event.progress.coerceIn(0f, 1f))
            }
            searchExpanded = false
            onSearchChange("")
            focusManager.clearFocus()
            searchBackScope.launch {
                searchBackProgress.snapTo(0f)
            }
        } catch (e: CancellationException) {
            searchBackScope.launch {
                searchBackProgress.animateTo(0f, searchMotionScheme.fastSpatialSpec())
            }
            throw e
        }
    }

    val followedIds = remember(followedMatches) { followedMatches.map { it.matchId }.toSet() }
    val pinnedSet = remember(pinnedLeagueIds) { pinnedLeagueIds.toSet() }
    val favTeamKeys = remember(favoriteTeams) { favoriteTeams.map { it.teamKey }.toSet() }
    val ambientPrimary = MaterialTheme.colorScheme.primary

    val matchStats by remember(state.matches) {
        derivedStateOf {
            val liveMap = mutableMapOf<SportLeague, Int>()
            val totalMap = mutableMapOf<SportLeague, Int>()
            var totalLive = 0
            for (m in state.matches) {
                totalMap[m.league] = (totalMap[m.league] ?: 0) + 1
                if (m.status == MatchStatus.LIVE) {
                    totalLive++
                    liveMap[m.league] = (liveMap[m.league] ?: 0) + 1
                }
            }
            liveMap[SportLeague.ALL] = totalLive
            totalMap[SportLeague.ALL] = state.matches.size
            HomeMatchStats(liveMap, totalMap)
        }
    }
    val liveCounts = matchStats.liveCounts
    val totalCounts = matchStats.totalCounts

    val baseFilteredMatches by remember(state.matches, state.selectedLeague, state.searchQuery, state.showFollowedOnly, followedIds, favTeamKeys) {
        derivedStateOf {
            val q = state.searchQuery.trim().lowercase()
            val filterByLeague = state.selectedLeague != SportLeague.ALL
            state.matches.filter { m ->
                val isFavMatch = "${m.league.id}_${m.awayTeam.id}" in favTeamKeys ||
                    "${m.league.id}_${m.homeTeam.id}" in favTeamKeys
                (!state.showFollowedOnly || m.id in followedIds || isFavMatch) &&
                    (!filterByLeague || m.league == state.selectedLeague) &&
                    (q.isEmpty() ||
                        m.homeTeam.shortName.lowercase().contains(q) ||
                        m.awayTeam.shortName.lowercase().contains(q) ||
                        m.homeTeam.name.lowercase().contains(q) ||
                        m.awayTeam.name.lowercase().contains(q) ||
                        m.league.displayName.lowercase().contains(q) ||
                        m.league.shortName.lowercase().contains(q))
            }
        }
    }

    val statusCounts = remember(baseFilteredMatches) {
        var live = 0
        var upcoming = 0
        var final = 0
        for (m in baseFilteredMatches) {
            when (m.status) {
                MatchStatus.LIVE -> live++
                MatchStatus.UPCOMING -> upcoming++
                MatchStatus.FINAL -> final++
            }
        }
        Triple(live, upcoming, final)
    }

    val filteredMatches by remember(baseFilteredMatches, state.selectedStatusFilter) {
        derivedStateOf {
            val sf = state.selectedStatusFilter
            if (sf == null) baseFilteredMatches
            else baseFilteredMatches.filter { it.status == sf }
        }
    }

    val grouped = remember(filteredMatches, favTeamKeys) {
        val live = ArrayList<MatchItem>()
        val upcoming = ArrayList<MatchItem>()
        val final = ArrayList<MatchItem>()
        for (m in filteredMatches) {
            when (m.status) {
                MatchStatus.LIVE -> live.add(m)
                MatchStatus.UPCOMING -> upcoming.add(m)
                MatchStatus.FINAL -> final.add(m)
            }
        }
        fun sortFavFirst(list: ArrayList<MatchItem>): List<MatchItem> =
            if (favTeamKeys.isEmpty()) list
            else list.sortedByDescending { m ->
                "${m.league.id}_${m.awayTeam.id}" in favTeamKeys ||
                    "${m.league.id}_${m.homeTeam.id}" in favTeamKeys
            }
        GroupedMatches(sortFavFirst(live), sortFavFirst(upcoming), sortFavFirst(final))
    }
    val liveList = grouped.live
    val upcomingList = grouped.upcoming
    val finalList = grouped.final
    val mainListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val headerHeightDp = remember(headerHeightPx, density) {
        if (headerHeightPx > 0) with(density) { headerHeightPx.toDp() } else 112.dp
    }
    val isScrolled by remember {
        derivedStateOf { mainListState.firstVisibleItemIndex > 0 || mainListState.firstVisibleItemScrollOffset > 12 }
    }
    val showScrollToTop by remember {
        derivedStateOf { mainListState.firstVisibleItemIndex >= 4 }
    }
    val showFeaturedCarousel = !state.showFollowedOnly &&
        state.selectedDateOffset == 0 &&
        (liveList.isNotEmpty() || followedIds.isNotEmpty() || favTeamKeys.isNotEmpty()) &&
        state.selectedLeague == SportLeague.ALL &&
        state.selectedStatusFilter == null &&
        state.searchQuery.isBlank() &&
        !state.isInitialLoading &&
        filteredMatches.isNotEmpty()
    val featuredMatches = remember(liveList, upcomingList, finalList, showFeaturedCarousel, followedIds, favTeamKeys, pinnedSet) {
        if (!showFeaturedCarousel) emptyList()
        else {
            val pool = liveList + upcomingList + finalList
            pool.sortedByDescending { m ->
                var score = 0
                if (m.id in followedIds) score += 4
                if ("${m.league.id}_${m.awayTeam.id}" in favTeamKeys || "${m.league.id}_${m.homeTeam.id}" in favTeamKeys) score += 3
                if (m.league.id in pinnedSet) score += 2
                if (m.status == MatchStatus.LIVE) score += 1
                score
            }.take(3)
        }
    }
    val featuredIds = remember(featuredMatches) { featuredMatches.map { it.id }.toSet() }
    val displayLiveList = remember(liveList, featuredIds) { liveList.filter { it.id !in featuredIds }.distinctBy { it.id } }
    val displayUpcomingList = remember(upcomingList, featuredIds) { upcomingList.filter { it.id !in featuredIds }.distinctBy { it.id } }
    val displayFinalList = remember(finalList, featuredIds, hideFinalScores) {
        if (hideFinalScores) emptyList() else finalList.filter { it.id !in featuredIds }.distinctBy { it.id }
    }

    LaunchedEffect(state.selectedDateOffset, state.selectedLeague) {
        if (mainListState.firstVisibleItemIndex > 1) {
            mainListState.animateScrollToItem(0)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val pullRefreshState = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            state = pullRefreshState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = pullRefreshState,
                    isRefreshing = state.isRefreshing,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = headerHeightDp + 4.dp)
                )
            },
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter)
        ) {
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            LazyColumn(
                state = mainListState,
                modifier = Modifier
                    .fillMaxSize()
                    .hazeSource(hazeState),
                contentPadding = PaddingValues(top = headerHeightDp + 12.dp, bottom = navBarBottom + 98.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "date_switcher") {
                    DateSwitcherStrip(
                        selectedOffset = state.selectedDateOffset,
                        onSelect = onSelectDateOffset
                    )
                }

                item(key = "unified_filter_row") {
                    val filterLocale = LocalLocale.current.platformLocale
                    val hasCustomFilter = state.selectedStatusFilter != null || state.showFollowedOnly
                    val filterLabel = when {
                        state.selectedStatusFilter == MatchStatus.LIVE -> String.format(filterLocale, strings.statusLive, statusCounts.first)
                        state.selectedStatusFilter == MatchStatus.UPCOMING -> String.format(filterLocale, strings.statusUpcoming, statusCounts.second)
                        state.selectedStatusFilter == MatchStatus.FINAL -> String.format(filterLocale, strings.statusFinal, statusCounts.third)
                        state.showFollowedOnly -> strings.followedChipPrefix
                        else -> null
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val toggleInteraction = remember { MutableInteractionSource() }
                        val togglePressed by toggleInteraction.collectIsPressedAsState()
                        val toggleScale by animateFloatAsState(
                            targetValue = if (togglePressed) 0.91f else 1f,
                            animationSpec = searchMotionScheme.fastSpatialSpec(),
                            label = "sports_toggle_scale"
                        )
                        val toggleIconRotation by animateFloatAsState(
                            targetValue = if (showSportsSheet) 90f else 0f,
                            animationSpec = searchMotionScheme.fastSpatialSpec(),
                            label = "sports_toggle_icon_rot"
                        )
                        val toggleBg by animateColorAsState(
                            targetValue = if (hasCustomFilter || showSportsSheet) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            animationSpec = searchMotionScheme.fastEffectsSpec(),
                            label = "sports_toggle_bg"
                        )
                        val toggleFg by animateColorAsState(
                            targetValue = if (hasCustomFilter || showSportsSheet) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = searchMotionScheme.fastEffectsSpec(),
                            label = "sports_toggle_fg"
                        )
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height(48.dp)
                                .graphicsLayer {
                                    scaleX = toggleScale
                                    scaleY = toggleScale
                                }
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = toggleInteraction,
                                    indication = null,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showSportsSheet = true
                                    }
                                )
                                .testTag("scores_sports_sheet_toggle")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = toggleBg,
                                modifier = Modifier
                                    .height(32.dp)
                                    .animateContentSize(animationSpec = searchMotionScheme.fastSpatialSpec())
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = if (filterLabel != null) 12.dp else 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = strings.allSportsAndLeagues,
                                        tint = toggleFg,
                                        modifier = Modifier
                                            .size(17.dp)
                                            .graphicsLayer { rotationZ = toggleIconRotation }
                                    )
                                    if (filterLabel != null) {
                                        Text(
                                            text = filterLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = toggleFg,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                        LeagueFilterRow(
                            selectedLeague = state.selectedLeague,
                            liveCounts = liveCounts,
                            leagues = SportLeague.scoreboardFilterEntries,
                            totalCounts = totalCounts,
                            onSelect = onSelectLeague,
                            pinnedLeagueIds = pinnedSet,
                            showFollowedChip = state.showFollowedOnly,
                            followedSelected = state.showFollowedOnly,
                            followedCount = followedIds.size + favTeamKeys.size,
                            onToggleFollowedOnly = onToggleFollowedOnly,
                            contentPadding = PaddingValues(start = 8.dp, end = 16.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (featuredMatches.isNotEmpty()) {
                    item(key = "featured_carousel", contentType = "featured_carousel") {
                        Column {
                        val carouselState = rememberCarouselState { featuredMatches.size }
                        HorizontalCenteredHeroCarousel(
                            state = carouselState,
                            preferredItemWidth = 324.dp,
                            itemSpacing = 12.dp,
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp, bottom = 14.dp)
                        ) { index ->
                            val heroMatch = featuredMatches[index]
                            FeaturedLiveHeroCard(
                                match = heroMatch,
                                isFollowed = heroMatch.id in followedIds,
                                onWatchClick = { onOpenMatch(heroMatch.id) },
                                onToggleFollow = { onToggleFollow(heroMatch) },
                                applyHorizontalPadding = false,
                                hideSpoilers = hideSpoilers,
                                modifier = Modifier.maskClip(RoundedCornerShape(28.dp))
                            )
                        }
                        }
                    }
                }

                if (state.isInitialLoading && state.matches.isEmpty()) {
                    item(key = "skeleton_loading") {
                        MatchCardSkeletonList(
                            hint = String.format(LocalLocale.current.platformLocale, strings.syncingSportsFormat, SportLeague.activeCategories.size)
                        )
                    }
                } else if (state.errorMessage != null && state.matches.isEmpty()) {
                    item(key = "error_state") {
                        EmptyOrErrorBlock(
                            icon = Icons.Rounded.WifiOff,
                            title = strings.cannotFetchScores,
                            subtitle = state.errorMessage,
                            buttonLabel = strings.retry,
                            onAction = onRefresh,
                            useIllustration = false
                        )
                    }
                } else if (filteredMatches.isEmpty()) {
                    val hasSubFilter = state.showFollowedOnly ||
                        state.selectedLeague != SportLeague.ALL ||
                        state.selectedStatusFilter != null ||
                        state.searchQuery.isNotBlank()
                    item(key = "empty_state") {
                        val emptyLocale = LocalLocale.current.platformLocale
                        EmptyOrErrorBlock(
                            icon = Icons.Rounded.SportsScore,
                            title = if (state.showFollowedOnly) {
                                strings.noFollowedMatches
                            } else if (state.selectedLeague != SportLeague.ALL) {
                                String.format(emptyLocale, strings.noLeagueMatchesFormat, state.selectedLeague.localizedDisplayName(strings.language))
                            } else {
                                strings.noMatchingMatches
                            },
                            subtitle = if (state.showFollowedOnly) {
                                strings.followBellHint
                            } else if (state.selectedLeague != SportLeague.ALL) {
                                strings.offseasonHint
                            } else {
                                strings.tryOtherFilterHint
                            },
                            buttonLabel = if (!hasSubFilter && state.selectedDateOffset != 0) strings.backToToday else strings.showAll,
                            onAction = {
                                if (!hasSubFilter && state.selectedDateOffset != 0) {
                                    onSelectDateOffset(0)
                                } else {
                                    if (state.showFollowedOnly) onToggleFollowedOnly()
                                    if (state.selectedStatusFilter != null) onSelectStatusFilter(null)
                                    onSelectLeague(SportLeague.ALL)
                                    onSearchChange("")
                                }
                            }
                        )
                    }
                } else {
                    if (displayLiveList.isNotEmpty()) {
                        item(key = "header_live", contentType = "section_header") {
                            SectionLabelHeader(
                                title = strings.sectionLive,
                                badge = "${displayLiveList.size}",
                                isLive = true,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                            )
                        }
                        itemsIndexed(displayLiveList, key = { _, m -> m.id }, contentType = { _, _ -> "match_card" }) { idx, match ->
                            MatchScoreCard(
                                match = match,
                                isFollowed = match.id in followedIds,
                                onClick = { onOpenMatch(match.id) },
                                onToggleFollow = { onToggleFollow(match) },
                                shape = segmentedListItemShape(idx, displayLiveList.size),
                                favoriteTeamKeys = favTeamKeys,
                                hideSpoilers = hideSpoilers,
                                hideOdds = hideOdds,
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .animateItem(fadeInSpec = MaterialTheme.motionScheme.fastEffectsSpec(), fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(), placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                            )
                        }
                    }

                    if (displayUpcomingList.isNotEmpty()) {
                        item(key = "header_upcoming", contentType = "section_header") {
                            SectionLabelHeader(
                                title = strings.sectionUpcoming,
                                badge = "${displayUpcomingList.size}",
                                isLive = false,
                                modifier = Modifier.padding(top = if (displayLiveList.isNotEmpty()) 20.dp else 8.dp, bottom = 4.dp)
                            )
                        }
                        itemsIndexed(displayUpcomingList, key = { _, m -> m.id }, contentType = { _, _ -> "match_card" }) { idx, match ->
                            MatchScoreCard(
                                match = match,
                                isFollowed = match.id in followedIds,
                                onClick = { onOpenMatch(match.id) },
                                onToggleFollow = { onToggleFollow(match) },
                                shape = segmentedListItemShape(idx, displayUpcomingList.size),
                                favoriteTeamKeys = favTeamKeys,
                                hideSpoilers = hideSpoilers,
                                hideOdds = hideOdds,
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .animateItem(fadeInSpec = MaterialTheme.motionScheme.fastEffectsSpec(), fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(), placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                            )
                        }
                    }

                    if (displayFinalList.isNotEmpty()) {
                        item(key = "header_final", contentType = "section_header") {
                            SectionLabelHeader(
                                title = strings.sectionFinal,
                                badge = "${displayFinalList.size}",
                                isLive = false,
                                modifier = Modifier.padding(top = if (displayLiveList.isNotEmpty() || displayUpcomingList.isNotEmpty()) 20.dp else 8.dp, bottom = 4.dp)
                            )
                        }
                        itemsIndexed(displayFinalList, key = { _, m -> m.id }, contentType = { _, _ -> "match_card" }) { idx, match ->
                            MatchScoreCard(
                                match = match,
                                isFollowed = match.id in followedIds,
                                onClick = { onOpenMatch(match.id) },
                                onToggleFollow = { onToggleFollow(match) },
                                shape = segmentedListItemShape(idx, displayFinalList.size),
                                favoriteTeamKeys = favTeamKeys,
                                hideSpoilers = hideSpoilers,
                                hideOdds = hideOdds,
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .animateItem(fadeInSpec = MaterialTheme.motionScheme.fastEffectsSpec(), fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(), placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                            )
                        }
                    }
                }
            }
        }

        // Progressive Frosted-Glass Floating Masthead
        ProgressiveGlassHeader(
            hazeState = hazeState,
            isScrolled = isScrolled || searchExpanded,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onSizeChanged { headerHeightPx = it.height }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally)
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Visible,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                coroutineScope.launch { mainListState.animateScrollToItem(0) }
                            }
                    )
                    val mastheadLocale = LocalLocale.current.platformLocale
                    val dateLabel = remember(state.selectedDateOffset, strings, mastheadLocale) {
                        when (state.selectedDateOffset) {
                            -1 -> strings.yesterday
                            0 -> strings.today
                            1 -> strings.tomorrow
                            else -> {
                                val cal = java.util.Calendar.getInstance().apply {
                                    add(java.util.Calendar.DAY_OF_YEAR, state.selectedDateOffset)
                                }
                                java.text.SimpleDateFormat("M/d", mastheadLocale).format(cal.time)
                            }
                        }
                    }
                    val liveCount = liveList.size
                    val summaryText = listOfNotNull(
                        dateLabel,
                        if (liveCount > 0) String.format(mastheadLocale, strings.statusLive, liveCount) else null
                    ).joinToString(" · ")
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClickLabel = strings.refresh) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onRefresh()
                            }
                            .padding(vertical = 2.dp)
                            .testTag("scores_refresh_button")
                    ) {
                        if (liveCount > 0) {
                            PulsingLiveDot(size = 5.dp)
                        }
                        Text(
                            text = summaryText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Visible
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = {
                            val next = !searchExpanded
                            searchExpanded = next
                            if (!next) onSearchChange("")
                        },
                        modifier = Modifier.testTag("scores_search_toggle")
                    ) {
                        Icon(
                            imageVector = if (searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = strings.searchCd,
                            tint = if (searchExpanded) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    SettingsActionButton(
                        unreadCount = unreadAlertCount,
                        onClick = onOpenSettings,
                        testTag = "scores_settings_button"
                    )
                }
            }

            AnimatedVisibility(
                visible = searchExpanded,
                enter = expandVertically(searchMotionScheme.defaultSpatialSpec()) + fadeIn(searchMotionScheme.defaultEffectsSpec()),
                exit = shrinkVertically(searchMotionScheme.fastSpatialSpec()) + fadeOut(searchMotionScheme.fastEffectsSpec())
            ) {
                val focusRequester = remember { FocusRequester() }
                LaunchedEffect(Unit) {
                    focusRequester.requestFocus()
                }
                TextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(strings.searchPlaceholder) },
                    singleLine = true,
                    shape = CircleShape,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = strings.clear)
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .graphicsLayer {
                            val raw = searchBackProgress.value
                            if (raw > 0.001f) {
                                val p = PredictiveBackDecelerateEasing.transform(raw.coerceIn(0f, 1f))
                                val scale = 1f - (p * 0.08f)
                                scaleX = scale
                                scaleY = scale
                                alpha = 1f - (p * 0.55f)
                            }
                        }
                        .focusRequester(focusRequester)
                        .testTag("scores_search_input")
                )
            }
        }

        // Floating Back-to-Top pill for quick navigation through long match slates
        val scrollTopBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 92.dp
        AnimatedVisibility(
            visible = showScrollToTop && !searchExpanded,
            enter = scaleIn(searchMotionScheme.fastSpatialSpec()) + fadeIn(searchMotionScheme.fastEffectsSpec()),
            exit = scaleOut(searchMotionScheme.fastSpatialSpec()) + fadeOut(searchMotionScheme.fastEffectsSpec()),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = scrollTopBottomPadding)
        ) {
            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    coroutineScope.launch { mainListState.animateScrollToItem(0) }
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                tonalElevation = 4.dp,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("scores_scroll_to_top")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = strings.backToToday,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    if (showSportsSheet) {
        AllSportsSheet(
            totalMatchCount = state.matches.size,
            baseFilteredCount = baseFilteredMatches.size,
            selectedLeague = state.selectedLeague,
            selectedStatusFilter = state.selectedStatusFilter,
            showFollowedOnly = state.showFollowedOnly,
            followedCount = followedIds.size + favTeamKeys.size,
            statusCounts = statusCounts,
            liveCounts = liveCounts,
            totalCounts = totalCounts,
            pinnedSet = pinnedSet,
            onDismiss = { showSportsSheet = false },
            onSelectLeague = onSelectLeague,
            onOpenNewsLeague = onOpenNewsLeague,
            onSelectStatusFilter = onSelectStatusFilter,
            onToggleFollowedOnly = onToggleFollowedOnly,
            onTogglePinLeague = onTogglePinLeague
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateSwitcherStrip(
    selectedOffset: Int,
    onSelect: (Int) -> Unit
) {
    val strings = appStrings
    val stripLocale = LocalLocale.current.platformLocale
    var showDatePicker by remember { mutableStateOf(false) }

    val offsets = remember(selectedOffset) {
        if (selectedOffset in -7..7) (-7..7).toList()
        else ((-7..7) + selectedOffset).sorted()
    }
    val initialIndex = remember { (offsets.indexOf(selectedOffset) - 1).coerceAtLeast(0) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(selectedOffset) {
        val index = offsets.indexOf(selectedOffset)
        if (index >= 0) {
            listState.animateScrollToItem((index - 1).coerceAtLeast(0))
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val canScrollLeft by remember { derivedStateOf { listState.canScrollBackward } }
        val canScrollRight by remember { derivedStateOf { listState.canScrollForward } }
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
        ) {
            LazyRow(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        val fadeWidthPx = 22.dp.toPx()
                        if (canScrollLeft) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, Color.Black),
                                    startX = 0f,
                                    endX = fadeWidthPx
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                        if (canScrollRight) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Black, Color.Transparent),
                                    startX = (size.width - fadeWidthPx).coerceAtLeast(0f),
                                    endX = size.width
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                    },
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(offsets, key = { it }, contentType = { "date_chip" }) { offset ->
                    val selected = selectedOffset == offset
                    val label = remember(offset, strings, stripLocale) {
                        when (offset) {
                            -1 -> strings.yesterday
                            0 -> strings.today
                            1 -> strings.tomorrow
                            else -> {
                                val cal = java.util.Calendar.getInstance().apply {
                                    add(java.util.Calendar.DAY_OF_YEAR, offset)
                                }
                                java.text.SimpleDateFormat("M/d", stripLocale).format(cal.time)
                            }
                        }
                    }
                    val bgColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        label = "date_chip_bg"
                    )
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Tab) {
                                if (selectedOffset != offset) {
                                    onSelect(offset)
                                    coroutineScope.launch {
                                        val idx = offsets.indexOf(offset)
                                        if (idx >= 0) listState.animateScrollToItem((idx - 1).coerceAtLeast(0))
                                    }
                                }
                            }
                            .testTag("date_pill_$offset"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(CircleShape)
                                .background(bgColor)
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }

        Surface(
            onClick = { showDatePicker = true },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
            modifier = Modifier
                .size(48.dp)
                .testTag("date_picker_open_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = strings.pickAnyDate,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    if (showDatePicker) {
        val todayUtcMillis = remember {
            val local = java.util.Calendar.getInstance()
            java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(local.get(java.util.Calendar.YEAR), local.get(java.util.Calendar.MONTH), local.get(java.util.Calendar.DAY_OF_MONTH))
            }.timeInMillis
        }
        val initialSelectedUtcMillis = remember(selectedOffset, todayUtcMillis) {
            todayUtcMillis + selectedOffset * 86_400_000L
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialSelectedUtcMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { pickedUtc ->
                            val diffDays = Math.round((pickedUtc - todayUtcMillis) / 86_400_000.0).toInt()
                            onSelect(diffDays)
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("date_picker_confirm_button")
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancel)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun SectionLabelHeader(
    title: String,
    badge: String,
    isLive: Boolean,
    sectionIcon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val liveColor = MaterialTheme.colorScheme.error
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isLive) {
            PulsingLiveDot(size = 7.dp, color = liveColor)
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = badge,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (isLive) liveColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun MatchCardSkeletonList(hint: String) {
    // No infinite shimmer: a constant alpha pulse recomposes every frame while
    // loading. Static tonal blocks plus the expressive contained indicator
    // read calmer and cost nothing per frame.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        ) {
            ContainedLoadingIndicator(modifier = Modifier.size(28.dp))
            Text(
                text = hint,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
            )
        }
        repeat(4) { idx ->
            Surface(
                shape = segmentedListItemShape(idx, 4),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 96.dp, height = 10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                    )
                    repeat(2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(width = 120.dp, height = 14.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(width = 28.dp, height = 18.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EmptyOrErrorBlock(
    icon: ImageVector,
    title: String,
    subtitle: String,
    buttonLabel: String,
    onAction: () -> Unit,
    useIllustration: Boolean = true
) {
    val primary = MaterialTheme.colorScheme.primary
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(88.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(primary.copy(alpha = 0.12f))
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(62.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onAction,
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_retry_button")
            ) {
                Text(buttonLabel)
            }
        }
    }
}
