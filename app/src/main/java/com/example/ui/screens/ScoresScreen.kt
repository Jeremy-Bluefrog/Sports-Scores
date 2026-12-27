package com.example.ui.screens

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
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
    val ambientSecondary = MaterialTheme.colorScheme.secondary
    val ambientTertiary = MaterialTheme.colorScheme.tertiary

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
    val showFeaturedCarousel = !state.showFollowedOnly &&
        state.selectedLeague == SportLeague.ALL &&
        state.selectedStatusFilter == null &&
        state.searchQuery.isBlank() &&
        !state.isInitialLoading &&
        filteredMatches.isNotEmpty()
    val featuredMatches = remember(liveList, upcomingList, finalList, showFeaturedCarousel) {
        if (!showFeaturedCarousel) emptyList()
        else {
            val pool = when {
                liveList.isNotEmpty() -> liveList
                upcomingList.isNotEmpty() -> upcomingList
                else -> finalList
            }
            pool.take(1)
        }
    }
    val featuredIds = remember(featuredMatches) { featuredMatches.map { it.id }.toSet() }
    val displayLiveList = remember(liveList, featuredIds) { liveList.filter { it.id !in featuredIds } }
    val displayUpcomingList = remember(upcomingList, featuredIds) { upcomingList.filter { it.id !in featuredIds } }
    val displayFinalList = remember(finalList, featuredIds) { finalList.filter { it.id !in featuredIds } }

    LaunchedEffect(state.selectedDateOffset, state.selectedLeague) {
        if (mainListState.firstVisibleItemIndex > 1) {
            mainListState.animateScrollToItem(0)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(ambientPrimary.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(size.width * 0.18f, 0f),
                        radius = size.width * 0.85f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(ambientSecondary.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.14f),
                        radius = size.width * 0.72f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(ambientTertiary.copy(alpha = 0.05f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.44f),
                        radius = size.width * 0.88f
                    )
                )
            }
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
                contentPadding = PaddingValues(top = headerHeightDp + 4.dp, bottom = navBarBottom + 98.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item(key = "date_switcher") {
                    DateSwitcherStrip(
                        selectedOffset = state.selectedDateOffset,
                        onSelect = onSelectDateOffset
                    )
                }

                item(key = "unified_filter_row") {
                    val hasCustomFilter = state.selectedStatusFilter != null || state.showFollowedOnly
                    val filterLabel = when {
                        state.selectedStatusFilter == MatchStatus.LIVE -> String.format(strings.statusLive, statusCounts.first)
                        state.selectedStatusFilter == MatchStatus.UPCOMING -> String.format(strings.statusUpcoming, statusCounts.second)
                        state.selectedStatusFilter == MatchStatus.FINAL -> String.format(strings.statusFinal, statusCounts.third)
                        state.showFollowedOnly -> strings.followedChipPrefix
                        else -> null
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height(48.dp)
                                .clip(CircleShape)
                                .clickable { showSportsSheet = true }
                                .testTag("scores_sports_sheet_toggle")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (hasCustomFilter) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                modifier = Modifier.height(36.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = if (filterLabel != null) 12.dp else 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = strings.allSportsAndLeagues,
                                        tint = if (hasCustomFilter) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                    if (filterLabel != null) {
                                        Text(
                                            text = filterLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            maxLines = 1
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
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (featuredMatches.isNotEmpty()) {
                    item(key = "featured_carousel", contentType = "featured_carousel") {
                        val carouselState = rememberLazyListState()
                        val snapFling = rememberSnapFlingBehavior(lazyListState = carouselState)
                        LazyRow(
                            state = carouselState,
                            flingBehavior = snapFling,
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp, bottom = 8.dp)
                        ) {
                            items(featuredMatches, key = { "hero_${it.id}" }) { heroMatch ->
                                val widthFraction = if (featuredMatches.size == 1) 1f else 0.88f
                                FeaturedLiveHeroCard(
                                    match = heroMatch,
                                    isFollowed = heroMatch.id in followedIds,
                                    onWatchClick = { onOpenMatch(heroMatch.id) },
                                    onToggleFollow = { onToggleFollow(heroMatch) },
                                    applyHorizontalPadding = false,
                                    hideSpoilers = hideSpoilers,
                                    modifier = Modifier.fillParentMaxWidth(widthFraction)
                                )
                            }
                        }
                    }
                }

                if (state.isInitialLoading && state.matches.isEmpty()) {
                    item(key = "skeleton_loading") {
                        MatchCardSkeletonList(
                            hint = String.format(strings.syncingSportsFormat, SportLeague.activeCategories.size)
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
                    val hasSubFilter = state.showFollowedOnly || state.selectedLeague != SportLeague.ALL || state.searchQuery.isNotBlank()
                    item(key = "empty_state") {
                        EmptyOrErrorBlock(
                            icon = Icons.Rounded.SportsScore,
                            title = if (state.showFollowedOnly) {
                                strings.noFollowedMatches
                            } else if (state.selectedLeague != SportLeague.ALL) {
                                String.format(strings.noLeagueMatchesFormat, state.selectedLeague.localizedDisplayName(strings.language))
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
                                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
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
                                    .animateItem()
                            )
                        }
                    }

                    if (displayUpcomingList.isNotEmpty()) {
                        item(key = "header_upcoming", contentType = "section_header") {
                            SectionLabelHeader(
                                title = strings.sectionUpcoming,
                                badge = "${displayUpcomingList.size}",
                                isLive = false,
                                sectionIcon = Icons.Rounded.Schedule,
                                modifier = Modifier.padding(top = if (displayLiveList.isNotEmpty()) 12.dp else 4.dp, bottom = 2.dp)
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
                                    .animateItem()
                            )
                        }
                    }

                    if (displayFinalList.isNotEmpty()) {
                        item(key = "header_final", contentType = "section_header") {
                            SectionLabelHeader(
                                title = strings.sectionFinal,
                                badge = "${displayFinalList.size}",
                                isLive = false,
                                sectionIcon = Icons.Rounded.CheckCircleOutline,
                                modifier = Modifier.padding(top = if (displayLiveList.isNotEmpty() || displayUpcomingList.isNotEmpty()) 12.dp else 4.dp, bottom = 2.dp)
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
                                    .animateItem()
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
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                coroutineScope.launch { mainListState.animateScrollToItem(0) }
                            }
                    )
                    val dateLabel = remember(state.selectedDateOffset, strings) {
                        when (state.selectedDateOffset) {
                            -1 -> strings.yesterday
                            0 -> strings.today
                            1 -> strings.tomorrow
                            else -> {
                                val cal = java.util.Calendar.getInstance().apply {
                                    add(java.util.Calendar.DAY_OF_YEAR, state.selectedDateOffset)
                                }
                                java.text.SimpleDateFormat("M/d", java.util.Locale.getDefault()).format(cal.time)
                            }
                        }
                    }
                    val liveCount = liveList.size
                    val upcomingCount = upcomingList.size
                    val finalCount = finalList.size
                    val breakdownParts = buildList {
                        if (state.selectedLeague != SportLeague.ALL) {
                            add(state.selectedLeague.localizedShortName(strings.language))
                        }
                        add(dateLabel)
                        if (liveCount > 0) add(String.format(strings.statusLive, liveCount))
                        if (upcomingCount > 0) add(String.format(strings.statusUpcoming, upcomingCount))
                        if (finalCount > 0) add(String.format(strings.statusFinal, finalCount))
                        if (liveCount == 0 && upcomingCount == 0 && finalCount == 0) {
                            add(String.format(strings.totalMatchesFormat, dateLabel, 0))
                        }
                        val syncClock = state.lastUpdatedLabel.substringAfter("更新於 ", "").trim()
                        if (syncClock.isNotBlank() && state.matches.isNotEmpty()) {
                            add(syncClock)
                        }
                    }.distinct()
                    val summaryText = breakdownParts.joinToString(" · ")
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
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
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
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                val focusRequester = remember { FocusRequester() }
                LaunchedEffect(Unit) {
                    focusRequester.requestFocus()
                }
                OutlinedTextField(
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
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent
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
    }

    if (showSportsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSportsSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = strings.allSportsAndLeagues,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.sportsSheetHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = {
                            onSelectLeague(SportLeague.ALL)
                            showSportsSheet = false
                        },
                        shape = CircleShape,
                        color = if (state.selectedLeague == SportLeague.ALL) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        modifier = Modifier.padding(vertical = 2.dp)
                    ) {
                        Text(
                            text = String.format(strings.allCountFormat, state.matches.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (state.selectedLeague == SportLeague.ALL) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                        )
                    }
                }

                // Unified Match Status Filter inside sheet
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val statusItems = listOf(
                        Triple<MatchStatus?, String, Int>(null, strings.statusAll, baseFilteredMatches.size),
                        Triple(MatchStatus.LIVE, String.format(strings.statusLive, statusCounts.first), statusCounts.first),
                        Triple(MatchStatus.UPCOMING, String.format(strings.statusUpcoming, statusCounts.second), statusCounts.second),
                        Triple(MatchStatus.FINAL, String.format(strings.statusFinal, statusCounts.third), statusCounts.third)
                    )
                    ButtonGroup(
                        overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState = menuState) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        statusItems.forEachIndexed { idx, (st, label, count) ->
                            val selected = state.selectedStatusFilter == st
                            val isLive = st == MatchStatus.LIVE
                            customItem(
                                buttonGroupContent = {
                                    ToggleButton(
                                        checked = selected,
                                        onCheckedChange = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectStatusFilter(if (selected && st != null) null else st)
                                        },
                                        shapes = when (idx) {
                                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                            statusItems.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                        },
                                        colors = ToggleButtonDefaults.colors(
                                            checkedContainerColor = if (isLive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                            checkedContentColor = if (isLive) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary,
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            contentColor = if (isLive && count > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("status_filter_${st?.name?.lowercase() ?: "all"}")
                                    ) {
                                        Text(
                                            text = if (st == null) "$label $count" else label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                },
                                menuContent = {}
                            )
                        }
                    }

                    if (followedIds.isNotEmpty() || favTeamKeys.isNotEmpty() || state.showFollowedOnly) {
                        FilterChip(
                            selected = state.showFollowedOnly,
                            onClick = { onToggleFollowedOnly() },
                            shape = CircleShape,
                            border = null,
                            label = {
                                Text(
                                    text = "${strings.followedChipPrefix} · ${followedIds.size + favTeamKeys.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (state.showFollowedOnly) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            modifier = Modifier.testTag("sheet_followed_toggle")
                        )
                    }
                }

                val leaguesByCategory = remember { SportLeague.activeLeagues.groupBy { it.category } }
                SportLeague.activeCategories.forEach { category ->
                    val catLeagues = leaguesByCategory[category].orEmpty().sortedByDescending { lg ->
                        val live = liveCounts[lg] ?: 0
                        val total = totalCounts[lg] ?: 0
                        when {
                            live > 0 -> 10_000 + live
                            total > 0 -> 1_000 + total
                            lg.supportsScoreboard -> 100
                            else -> 0
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = category.localizedLabel(strings.language),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        catLeagues.forEachIndexed { idx, lg ->
                            val selected = state.selectedLeague == lg
                            val live = liveCounts[lg] ?: 0
                            val total = totalCounts[lg] ?: 0
                            val badgeText = when {
                                !lg.supportsScoreboard -> strings.badgeNewsOnly
                                live > 0 -> "$live LIVE"
                                total > 0 -> "$total"
                                else -> strings.badgeOffseason
                            }
                            val isPinned = lg.id in pinnedSet
                            Surface(
                                onClick = {
                                    showSportsSheet = false
                                    if (lg.supportsScoreboard) {
                                        onSelectLeague(lg)
                                    } else {
                                        onOpenNewsLeague(lg)
                                    }
                                },
                                shape = segmentedListItemShape(idx, catLeagues.size),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sheet_league_${lg.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = leagueIcon(lg),
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = lg.localizedDisplayName(strings.language),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = badgeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = when {
                                            !lg.supportsScoreboard -> MaterialTheme.colorScheme.tertiary
                                            live > 0 -> MaterialTheme.colorScheme.error
                                            total > 0 -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                        },
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )
                                    if (lg.supportsScoreboard) {
                                        IconButton(
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onTogglePinLeague(lg)
                                            },
                                            modifier = Modifier.testTag("sheet_pin_${lg.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PushPin,
                                                contentDescription = lg.shortName,
                                                tint = if (isPinned) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.width(10.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateSwitcherStrip(
    selectedOffset: Int,
    onSelect: (Int) -> Unit
) {
    val strings = appStrings
    var showDatePicker by remember { mutableStateOf(false) }

    val offsets = remember { (-7..7).toList() }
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
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
        ) {
            LazyRow(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(offsets, key = { it }) { offset ->
                    val selected = selectedOffset == offset
                    val label = when (offset) {
                        -1 -> strings.yesterday
                        0 -> strings.today
                        1 -> strings.tomorrow
                        else -> {
                            val cal = java.util.Calendar.getInstance().apply {
                                add(java.util.Calendar.DAY_OF_YEAR, offset)
                            }
                            java.text.SimpleDateFormat("M/d", java.util.Locale.getDefault()).format(cal.time)
                        }
                    }
                    val bgColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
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
                                maxLines = 1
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
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isLive) {
                PulsingLiveDot(size = 7.dp, color = liveColor)
            } else if (sectionIcon != null) {
                Icon(
                    imageVector = sectionIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Surface(
            shape = CircleShape,
            color = if (isLive) liveColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (isLive) liveColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
            )
        }
    }
}

@Composable
private fun MatchCardSkeletonList(hint: String) {
    val transition = rememberInfiniteTransition(label = "skeleton_pulse")
    val shimmerAlpha = transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = hint,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )
        repeat(4) { idx ->
            Surface(
                shape = segmentedListItemShape(idx, 4),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = shimmerAlpha.value }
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
