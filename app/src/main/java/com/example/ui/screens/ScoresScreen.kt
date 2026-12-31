package com.example.ui.screens

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsBaseball
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.SportsFootball
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.toShape
import androidx.compose.material3.carousel.HorizontalCenteredHeroCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FavoriteTeam
import com.example.data.model.FollowedMatch
import com.example.data.model.MatchItem
import com.example.data.model.MatchStatus
import com.example.data.model.SportLeague
import com.example.data.model.TeamInfo
import com.example.ui.components.FeaturedLiveHeroCard
import com.example.ui.components.MatchScoreCard
import com.example.ui.components.PredictiveBackDecelerateEasing
import com.example.ui.components.PredictiveBackGestureController
import com.example.ui.components.ProgressiveGlassHeader
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.SettingsActionButton
import com.example.ui.components.TeamLogoBadge
import com.example.ui.components.contrastOnAccent
import com.example.ui.components.readableTeamAccent
import com.example.ui.components.rememberAnimationsEnabled
import com.example.ui.components.segmentedListItemShape
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.extraStrings
import com.example.ui.viewmodel.ScoreboardUiState
import com.example.ui.viewmodel.TeamPickerUiState
import com.example.util.RegionUiState
import com.example.util.SportRegion
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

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
    onSelectDateOffset: (Int) -> Unit,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenMatch: (String) -> Unit,
    onToggleFollow: (MatchItem) -> Unit,
    unreadAlertCount: Int = 0,
    onOpenSettings: () -> Unit = {},
    favoriteTeams: List<FavoriteTeam> = emptyList(),
    teamPickerState: TeamPickerUiState = TeamPickerUiState(),
    onLoadTeamPickerLeague: (SportLeague, Boolean) -> Unit = { _, _ -> },
    onSearchTeams: (String, Boolean) -> Unit = { _, _ -> },
    onClearTeamSearch: () -> Unit = {},
    onToggleFavoriteTeam: (String, String, String, String, String?, String?) -> Unit = { _, _, _, _, _, _ -> },
    onRemoveFavoriteTeam: (String) -> Unit = {},
    onOpenFavoriteTeam: (FavoriteTeam) -> Unit = {},
    regionState: RegionUiState = RegionUiState(),
    onSelectRegion: (SportRegion?) -> Unit = {},
    onLocateRegion: () -> Unit = {},
    onLocationPermissionDenied: () -> Unit = {},
    hideSpoilers: Boolean = false,
    hideOdds: Boolean = false,
    hideFinalScores: Boolean = false,
    hazeState: HazeState = rememberHazeState(),
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val searchBackScope = rememberCoroutineScope()
    val searchBackController = remember { PredictiveBackGestureController() }
    val motionScheme = MaterialTheme.motionScheme
    val strings = appStrings
    val extra = extraStrings
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var showTeamPicker by remember { mutableStateOf(false) }
    var selectedTrackedTeamKey by rememberSaveable { mutableStateOf<String?>(null) }

    val hasAnyTracking = favoriteTeams.isNotEmpty() || followedMatches.isNotEmpty()
    val followedIds = remember(followedMatches) { followedMatches.map { it.matchId }.toSet() }
    val favTeamKeys = remember(favoriteTeams) { favoriteTeams.map { it.teamKey }.toSet() }

    // Clear selected team filter if the user unfollowed that team
    LaunchedEffect(favTeamKeys) {
        if (selectedTrackedTeamKey != null && selectedTrackedTeamKey !in favTeamKeys) {
            selectedTrackedTeamKey = null
        }
    }

    // Close search if user removes all tracked teams
    LaunchedEffect(hasAnyTracking) {
        if (!hasAnyTracking && searchExpanded) {
            searchExpanded = false
            onSearchChange("")
        }
    }

    val openTeamPicker: () -> Unit = {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        showTeamPicker = true
        onLoadTeamPickerLeague(SportLeague.ALL, false)
    }

    PredictiveBackHandler(enabled = searchExpanded && !showTeamPicker) { progressFlow: Flow<BackEventCompat> ->
        val gen = searchBackController.beginGesture()
        try {
            searchBackController.collectProgress(
                progressFlow = progressFlow,
                viewportHeightPx = 400f,
                haptic = haptic
            )
            searchBackController.endGesture()
            searchExpanded = false
            onSearchChange("")
            focusManager.clearFocus()
            searchBackScope.launch {
                searchBackController.resetIfGeneration(gen)
            }
        } catch (e: CancellationException) {
            searchBackScope.launch {
                searchBackController.animateBackToRest()
            }
            throw e
        }
    }

    // Strictly matches belonging to user-selected favorite teams or individually followed matches
    val allTrackedMatches = remember(state.matches, followedIds, favTeamKeys) {
        if (favTeamKeys.isEmpty() && followedIds.isEmpty()) {
            emptyList()
        } else {
            state.matches.filter { m ->
                "${m.league.id}_${m.awayTeam.id}" in favTeamKeys ||
                    "${m.league.id}_${m.homeTeam.id}" in favTeamKeys ||
                    m.id in followedIds
            }
        }
    }

    val liveTeamKeys = remember(allTrackedMatches) {
        val set = HashSet<String>()
        for (m in allTrackedMatches) {
            if (m.status == MatchStatus.LIVE) {
                set.add("${m.league.id}_${m.awayTeam.id}")
                set.add("${m.league.id}_${m.homeTeam.id}")
            }
        }
        set
    }

    val filteredMatches = remember(allTrackedMatches, selectedTrackedTeamKey, state.searchQuery) {
        val q = state.searchQuery.trim()
        val teamKeyFilter = selectedTrackedTeamKey
        allTrackedMatches.filter { m ->
            val matchesTeamFilter = teamKeyFilter == null ||
                "${m.league.id}_${m.awayTeam.id}" == teamKeyFilter ||
                "${m.league.id}_${m.homeTeam.id}" == teamKeyFilter
            val matchesQuery = q.isEmpty() ||
                m.homeTeam.shortName.contains(q, ignoreCase = true) ||
                m.awayTeam.shortName.contains(q, ignoreCase = true) ||
                m.homeTeam.name.contains(q, ignoreCase = true) ||
                m.awayTeam.name.contains(q, ignoreCase = true) ||
                m.homeTeam.abbreviation.contains(q, ignoreCase = true) ||
                m.awayTeam.abbreviation.contains(q, ignoreCase = true) ||
                m.league.displayName.contains(q, ignoreCase = true) ||
                m.league.shortName.contains(q, ignoreCase = true)
            matchesTeamFilter && matchesQuery
        }
    }

    val grouped = remember(filteredMatches) {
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
        GroupedMatches(live, upcoming, final)
    }
    val liveList = grouped.live
    val upcomingList = grouped.upcoming
    val finalList = grouped.final

    val mainListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val headerHeightDp = remember(headerHeightPx, density) {
        if (headerHeightPx > 0) with(density) { headerHeightPx.toDp() } else 104.dp
    }
    val isScrolled by remember {
        derivedStateOf { mainListState.firstVisibleItemIndex > 0 || mainListState.firstVisibleItemScrollOffset > 12 }
    }
    val showScrollToTop by remember(hasAnyTracking) {
        derivedStateOf { hasAnyTracking && mainListState.firstVisibleItemIndex >= 4 }
    }

    val showFeaturedCarousel = hasAnyTracking &&
        state.selectedDateOffset == 0 &&
        selectedTrackedTeamKey == null &&
        state.searchQuery.isBlank() &&
        !state.isInitialLoading &&
        liveList.isNotEmpty()
    val featuredMatches = remember(liveList, showFeaturedCarousel) {
        if (!showFeaturedCarousel) emptyList() else liveList.take(3)
    }
    val featuredIds = remember(featuredMatches) { featuredMatches.map { it.id }.toSet() }
    val displayLiveList = remember(liveList, featuredIds) { liveList.filter { it.id !in featuredIds }.distinctBy { it.id } }
    val displayUpcomingList = remember(upcomingList, featuredIds) { upcomingList.filter { it.id !in featuredIds }.distinctBy { it.id } }
    val displayFinalList = remember(finalList, featuredIds, hideFinalScores) {
        if (hideFinalScores) emptyList() else finalList.filter { it.id !in featuredIds }.distinctBy { it.id }
    }

    val selectedTrackedTeam = remember(favoriteTeams, selectedTrackedTeamKey) {
        favoriteTeams.firstOrNull { it.teamKey == selectedTrackedTeamKey }
    }

    LaunchedEffect(state.selectedDateOffset, selectedTrackedTeamKey) {
        if (hasAnyTracking && mainListState.firstVisibleItemIndex > 1) {
            mainListState.animateScrollToItem(0)
        }
    }

    val ambientPrimary = MaterialTheme.colorScheme.primary
    val ambientTertiary = MaterialTheme.colorScheme.tertiary
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(ambientPrimary.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(size.width * 0.85f, 0f),
                        radius = size.width * 0.9f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(ambientTertiary.copy(alpha = 0.06f), Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.22f),
                        radius = size.width * 0.72f
                    )
                )
            }
    ) {
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

        AnimatedContent(
            targetState = hasAnyTracking,
            transitionSpec = {
                (scaleIn(motionScheme.defaultSpatialSpec(), initialScale = 0.94f) + fadeIn(motionScheme.defaultEffectsSpec()))
                    .togetherWith(scaleOut(motionScheme.fastSpatialSpec(), targetScale = 0.96f) + fadeOut(motionScheme.fastEffectsSpec()))
            },
            label = "home_tracking_mode",
            modifier = Modifier.fillMaxSize()
        ) { trackingActive ->
            if (!trackingActive) {
                EmptyTrackingHomeState(
                    title = extra.homeEmptyTitle,
                    subtitle = extra.homeEmptySubtitle,
                    buttonLabel = extra.homeEmptyAddBtn,
                    addTeamCd = extra.homeAddTeamCd,
                    topPadding = headerHeightDp,
                    bottomPadding = navBarBottom + 96.dp,
                    onAddClick = openTeamPicker
                )
            } else {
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
                    LazyColumn(
                        state = mainListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .hazeSource(hazeState),
                        contentPadding = PaddingValues(top = headerHeightDp + 8.dp, bottom = navBarBottom + 98.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        item(key = "date_switcher") {
                            DateSwitcherStrip(
                                selectedOffset = state.selectedDateOffset,
                                onSelect = onSelectDateOffset
                            )
                        }

                        item(key = "tracked_teams_strip") {
                            TrackedTeamsFilterStrip(
                                favoriteTeams = favoriteTeams,
                                selectedTeamKey = selectedTrackedTeamKey,
                                liveTeamKeys = liveTeamKeys,
                                allLabel = extra.homeAllTracked,
                                addCd = extra.homeAddTeamCd,
                                onSelectTeam = { key ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedTrackedTeamKey = if (selectedTrackedTeamKey == key) null else key
                                },
                                onSelectAll = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedTrackedTeamKey = null
                                },
                                onAddTeamClick = openTeamPicker
                            )
                        }

                        if (featuredMatches.isNotEmpty()) {
                            item(key = "featured_carousel", contentType = "featured_carousel") {
                                val carouselState = rememberCarouselState { featuredMatches.size }
                                HorizontalCenteredHeroCarousel(
                                    state = carouselState,
                                    preferredItemWidth = 324.dp,
                                    itemSpacing = 12.dp,
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp, bottom = 12.dp)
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

                        when {
                            state.isInitialLoading && state.matches.isEmpty() -> {
                                item(key = "skeleton_loading") {
                                    MatchCardSkeletonList(
                                        hint = String.format(
                                            LocalLocale.current.platformLocale,
                                            strings.syncingSportsFormat,
                                            favoriteTeams.size.coerceAtLeast(1)
                                        )
                                    )
                                }
                            }

                            state.errorMessage != null && state.matches.isEmpty() -> {
                                item(key = "error_state") {
                                    EmptyOrErrorBlock(
                                        icon = Icons.Rounded.WifiOff,
                                        title = strings.cannotFetchScores,
                                        subtitle = state.errorMessage,
                                        buttonLabel = strings.retry,
                                        onAction = onRefresh
                                    )
                                }
                            }

                            filteredMatches.isEmpty() -> {
                                item(key = "tracked_empty_on_date") {
                                    val locale = LocalLocale.current.platformLocale
                                    val hasSearch = state.searchQuery.isNotBlank()
                                    val scheduleTarget = selectedTrackedTeam ?: favoriteTeams.firstOrNull()
                                    TrackedEmptyForDateCard(
                                        title = when {
                                            hasSearch -> strings.noMatchingMatches
                                            selectedTrackedTeam != null -> String.format(
                                                locale,
                                                extra.homeNoGamesForTeamFormat,
                                                selectedTrackedTeam.name
                                            )
                                            else -> extra.homeNoGamesOnDateTitle
                                        },
                                        subtitle = if (hasSearch) {
                                            strings.tryOtherFilterHint
                                        } else {
                                            extra.homeNoGamesOnDateSubtitle
                                        },
                                        primaryLabel = when {
                                            hasSearch -> strings.clear
                                            scheduleTarget != null -> extra.homeViewSchedule
                                            state.selectedDateOffset != 0 -> strings.backToToday
                                            else -> extra.homeEmptyAddBtn
                                        },
                                        onPrimary = {
                                            when {
                                                hasSearch -> onSearchChange("")
                                                scheduleTarget != null -> onOpenFavoriteTeam(scheduleTarget)
                                                state.selectedDateOffset != 0 -> onSelectDateOffset(0)
                                                else -> openTeamPicker()
                                            }
                                        },
                                        secondaryLabel = when {
                                            !hasSearch && selectedTrackedTeam != null && favoriteTeams.size > 1 -> extra.homeClearTeamFilter
                                            !hasSearch && state.selectedDateOffset != 0 -> strings.backToToday
                                            !hasSearch -> extra.homeEmptyAddBtn
                                            else -> null
                                        },
                                        onSecondary = {
                                            when {
                                                selectedTrackedTeam != null && favoriteTeams.size > 1 -> selectedTrackedTeamKey = null
                                                state.selectedDateOffset != 0 -> onSelectDateOffset(0)
                                                else -> openTeamPicker()
                                            }
                                        }
                                    )
                                }
                            }

                            else -> {
                                if (displayLiveList.isNotEmpty()) {
                                    item(key = "header_live", contentType = "section_header") {
                                        SectionLabelHeader(
                                            title = strings.sectionLive,
                                            badge = "${displayLiveList.size}",
                                            isLive = true,
                                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                        )
                                    }
                                    itemsIndexed(
                                        displayLiveList,
                                        key = { _, m -> m.id },
                                        contentType = { _, _ -> "match_card" }
                                    ) { idx, match ->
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
                                                .animateItem(
                                                    fadeInSpec = motionScheme.fastEffectsSpec(),
                                                    fadeOutSpec = motionScheme.fastEffectsSpec(),
                                                    placementSpec = motionScheme.defaultSpatialSpec()
                                                )
                                        )
                                    }
                                }

                                if (displayUpcomingList.isNotEmpty()) {
                                    item(key = "header_upcoming", contentType = "section_header") {
                                        SectionLabelHeader(
                                            title = strings.sectionUpcoming,
                                            badge = "${displayUpcomingList.size}",
                                            isLive = false,
                                            modifier = Modifier.padding(
                                                top = if (displayLiveList.isNotEmpty()) 20.dp else 8.dp,
                                                bottom = 4.dp
                                            )
                                        )
                                    }
                                    itemsIndexed(
                                        displayUpcomingList,
                                        key = { _, m -> m.id },
                                        contentType = { _, _ -> "match_card" }
                                    ) { idx, match ->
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
                                                .animateItem(
                                                    fadeInSpec = motionScheme.fastEffectsSpec(),
                                                    fadeOutSpec = motionScheme.fastEffectsSpec(),
                                                    placementSpec = motionScheme.defaultSpatialSpec()
                                                )
                                        )
                                    }
                                }

                                if (displayFinalList.isNotEmpty()) {
                                    item(key = "header_final", contentType = "section_header") {
                                        SectionLabelHeader(
                                            title = strings.sectionFinal,
                                            badge = "${displayFinalList.size}",
                                            isLive = false,
                                            modifier = Modifier.padding(
                                                top = if (displayLiveList.isNotEmpty() || displayUpcomingList.isNotEmpty()) 20.dp else 8.dp,
                                                bottom = 4.dp
                                            )
                                        )
                                    }
                                    itemsIndexed(
                                        displayFinalList,
                                        key = { _, m -> m.id },
                                        contentType = { _, _ -> "match_card" }
                                    ) { idx, match ->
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
                                                .animateItem(
                                                    fadeInSpec = motionScheme.fastEffectsSpec(),
                                                    fadeOutSpec = motionScheme.fastEffectsSpec(),
                                                    placementSpec = motionScheme.defaultSpatialSpec()
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Progressive Frosted-Glass Floating Masthead
        ProgressiveGlassHeader(
            hazeState = hazeState,
            isScrolled = hasAnyTracking && (isScrolled || searchExpanded),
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
                    .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.headlineMediumEmphasized,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Visible,
                        modifier = Modifier.padding(vertical = 4.dp)
                            .semantics { heading() }
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = hasAnyTracking, role = Role.Button) {
                                coroutineScope.launch { mainListState.animateScrollToItem(0) }
                            }
                    )
                    val mastheadLocale = LocalLocale.current.platformLocale
                    val mastheadDateFormat = remember(mastheadLocale) {
                        java.text.SimpleDateFormat("M/d", mastheadLocale)
                    }
                    val trackedLive = remember(hasAnyTracking, allTrackedMatches) {
                        if (hasAnyTracking) allTrackedMatches.count { it.status == MatchStatus.LIVE } else 0
                    }
                    val dateLabel = remember(state.selectedDateOffset, strings, mastheadLocale) {
                        when (state.selectedDateOffset) {
                            -1 -> strings.yesterday
                            0 -> strings.today
                            1 -> strings.tomorrow
                            else -> {
                                val cal = java.util.Calendar.getInstance().apply {
                                    add(java.util.Calendar.DAY_OF_YEAR, state.selectedDateOffset)
                                }
                                mastheadDateFormat.format(cal.time)
                            }
                        }
                    }
                    val summaryText = remember(
                        hasAnyTracking,
                        extra.homeEmptyHint,
                        dateLabel,
                        favoriteTeams.size,
                        extra.homeTrackedCountFormat,
                        trackedLive,
                        strings.statusLive,
                        mastheadLocale
                    ) {
                        if (!hasAnyTracking) {
                            extra.homeEmptyHint
                        } else {
                            listOfNotNull(
                                dateLabel,
                                if (favoriteTeams.isNotEmpty()) String.format(mastheadLocale, extra.homeTrackedCountFormat, favoriteTeams.size) else null,
                                if (trackedLive > 0) String.format(mastheadLocale, strings.statusLive, trackedLive) else null
                            ).joinToString(" · ")
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(enabled = hasAnyTracking, onClickLabel = strings.refresh, role = Role.Button) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onRefresh()
                            }
                            .heightIn(min = 48.dp)
                            .padding(vertical = 6.dp)
                            .testTag("scores_refresh_button")
                    ) {
                        AnimatedVisibility(
                            visible = trackedLive > 0,
                            enter = scaleIn(motionScheme.fastSpatialSpec()) + fadeIn(motionScheme.fastEffectsSpec()),
                            exit = scaleOut(motionScheme.fastSpatialSpec()) + fadeOut(motionScheme.fastEffectsSpec())
                        ) {
                            PulsingLiveDot(size = 6.dp)
                        }
                        AnimatedContent(
                            targetState = summaryText,
                            transitionSpec = {
                                (slideInVertically(motionScheme.fastSpatialSpec()) { it / 3 } + fadeIn(motionScheme.fastEffectsSpec()))
                                    .togetherWith(slideOutVertically(motionScheme.fastSpatialSpec()) { -it / 3 } + fadeOut(motionScheme.fastEffectsSpec()))
                                    .using(SizeTransform(clip = false))
                            },
                            label = "masthead_summary"
                        ) { text ->
                            Text(
                                text = text,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Visible
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedVisibility(
                        visible = hasAnyTracking,
                        enter = scaleIn(motionScheme.fastSpatialSpec()) + fadeIn(motionScheme.fastEffectsSpec()),
                        exit = scaleOut(motionScheme.fastSpatialSpec()) + fadeOut(motionScheme.fastEffectsSpec())
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            FilledTonalIconButton(
                                onClick = {
                                    val next = !searchExpanded
                                    searchExpanded = next
                                    if (!next) onSearchChange("")
                                },
                                shapes = IconButtonDefaults.shapes(),
                                modifier = Modifier.testTag("scores_search_toggle")
                            ) {
                                val searchIconRot by animateFloatAsState(
                                    targetValue = if (searchExpanded) 90f else 0f,
                                    animationSpec = motionScheme.fastSpatialSpec(),
                                    label = "search_toggle_rot"
                                )
                                val searchIconTint by animateColorAsState(
                                    targetValue = if (searchExpanded) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    animationSpec = motionScheme.fastEffectsSpec(),
                                    label = "search_toggle_tint"
                                )
                                AnimatedContent(
                                    targetState = searchExpanded,
                                    transitionSpec = {
                                        (scaleIn(motionScheme.fastSpatialSpec(), initialScale = 0.65f) + fadeIn(motionScheme.fastEffectsSpec()))
                                            .togetherWith(scaleOut(motionScheme.fastSpatialSpec(), targetScale = 0.7f) + fadeOut(motionScheme.fastEffectsSpec()))
                                    },
                                    label = "search_toggle_icon",
                                    modifier = Modifier.graphicsLayer { rotationZ = searchIconRot }
                                ) { expanded ->
                                    Icon(
                                        imageVector = if (expanded) Icons.Rounded.Close else Icons.Rounded.Search,
                                        contentDescription = if (expanded) strings.close else strings.searchCd,
                                        tint = searchIconTint,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            FilledTonalIconButton(
                                onClick = openTeamPicker,
                                shapes = IconButtonDefaults.shapes(),
                                modifier = Modifier.testTag("home_add_team_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = extra.homeAddTeamCd,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                    SettingsActionButton(
                        unreadCount = unreadAlertCount,
                        onClick = onOpenSettings,
                        testTag = "scores_settings_button"
                    )
                }
            }

            AnimatedVisibility(
                visible = hasAnyTracking && searchExpanded,
                enter = expandVertically(motionScheme.defaultSpatialSpec()) + fadeIn(motionScheme.defaultEffectsSpec()),
                exit = shrinkVertically(motionScheme.fastSpatialSpec()) + fadeOut(motionScheme.fastEffectsSpec())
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
                            IconButton(
                                onClick = { onSearchChange("") },
                                shapes = IconButtonDefaults.shapes()
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = strings.clear)
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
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
                            val raw = searchBackController.rawProgress.value
                            if (raw > 0.001f) {
                                val p = PredictiveBackDecelerateEasing.transform(raw.coerceIn(0f, 1f))
                                val scale = 1f - (p * 0.07f)
                                val direction = if (searchBackController.swipeEdge == BackEventCompat.EDGE_LEFT) 1f else -1f
                                scaleX = scale
                                scaleY = scale
                                translationX = direction * p * 20.dp.toPx()
                                alpha = 1f - (p * 0.45f)
                            }
                        }
                        .focusRequester(focusRequester)
                        .testTag("scores_search_input")
                )
            }
        }

        val scrollTopBottomPadding = navBarBottom + 92.dp
        AnimatedVisibility(
            visible = showScrollToTop && !searchExpanded,
            enter = scaleIn(motionScheme.fastSpatialSpec()) + fadeIn(motionScheme.fastEffectsSpec()),
            exit = scaleOut(motionScheme.fastSpatialSpec()) + fadeOut(motionScheme.fastEffectsSpec()),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = scrollTopBottomPadding)
        ) {
            SmallFloatingActionButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    coroutineScope.launch { mainListState.animateScrollToItem(0) }
                },
                shape = MaterialTheme.shapes.large,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("scores_scroll_to_top")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowUpward,
                    contentDescription = strings.backToToday,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    if (showTeamPicker) {
        TeamPickerSheet(
            pickerState = teamPickerState,
            matches = state.matches,
            favoriteTeams = favoriteTeams,
            onPreloadTeams = { force -> onLoadTeamPickerLeague(SportLeague.ALL, force) },
            onSearchQueryChange = onSearchTeams,
            onClearSearch = onClearTeamSearch,
            onToggleFavoriteTeam = onToggleFavoriteTeam,
            onRemoveFavoriteTeam = onRemoveFavoriteTeam,
            onPreviewTeamSchedule = { fav ->
                showTeamPicker = false
                onClearTeamSearch()
                onOpenFavoriteTeam(fav)
            },
            regionState = regionState,
            onSelectRegion = onSelectRegion,
            onLocateRegion = onLocateRegion,
            onLocationPermissionDenied = onLocationPermissionDenied,
            onDismiss = { showTeamPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EmptyTrackingHomeState(
    title: String,
    subtitle: String,
    buttonLabel: String,
    addTeamCd: String,
    topPadding: androidx.compose.ui.unit.Dp,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onAddClick: () -> Unit
) {
    val motion = MaterialTheme.motionScheme
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale = animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = motion.fastSpatialSpec(),
        label = "empty_plus_press_scale"
    )
    val haloScale = remember { Animatable(1f) }
    val haloAlpha = remember { Animatable(0.28f) }
    val animationsEnabled = rememberAnimationsEnabled()
    LaunchedEffect(animationsEnabled) {
        if (!animationsEnabled) {
            haloScale.snapTo(1f)
            haloAlpha.snapTo(0.28f)
            return@LaunchedEffect
        }
        launch {
            while (true) {
                haloScale.snapTo(1f)
                haloScale.animateTo(1.24f, motion.slowEffectsSpec())
            }
        }
        launch {
            while (true) {
                haloAlpha.snapTo(0.28f)
                haloAlpha.animateTo(0f, motion.slowEffectsSpec())
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = topPadding, bottom = bottomPadding, start = 28.dp, end = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(204.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(primary.copy(alpha = 0.16f), Color.Transparent)
                        ),
                        radius = size.minDimension * 0.5f
                    )
                }
        ) {
            val orbitOffsets = remember {
                listOf(
                    Triple(Icons.Rounded.SportsBasketball, -64.dp, -46.dp),
                    Triple(Icons.Rounded.SportsSoccer, 64.dp, -46.dp),
                    Triple(Icons.Rounded.SportsBaseball, -64.dp, 46.dp),
                    Triple(Icons.Rounded.SportsFootball, 64.dp, 46.dp)
                )
            }
            val cloverShape = MaterialShapes.Clover4Leaf.toShape()
            val heroCookieShape = MaterialShapes.Cookie9Sided.toShape()
            val heroBurstShape = MaterialShapes.SoftBurst.toShape()
            orbitOffsets.forEachIndexed { idx, (icon, xOff, yOff) ->
                val tint = when (idx % 3) {
                    0 -> primary
                    1 -> secondary
                    else -> tertiary
                }
                val badgeShape = if (idx % 2 == 0) cloverShape else heroCookieShape
                Surface(
                    shape = badgeShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .graphicsLayer {
                            translationX = xOff.toPx()
                            translationY = yOff.toPx()
                        }
                        .size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(108.dp)
                    .graphicsLayer {
                        val s = haloScale.value
                        scaleX = s
                        scaleY = s
                        alpha = haloAlpha.value
                    }
                    .clip(heroCookieShape)
                    .background(primary)
            )
            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(heroCookieShape)
                    .background(primaryContainer.copy(alpha = 0.55f))
            )
            Surface(
                shape = heroBurstShape,
                color = primary,
                modifier = Modifier
                    .size(90.dp)
                    .graphicsLayer {
                        val s = pressScale.value
                        scaleX = s
                        scaleY = s
                    }
                    .clip(heroBurstShape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(),
                        onClickLabel = addTeamCd,
                        role = Role.Button,
                        onClick = onAddClick
                    )
                    .testTag("home_empty_add_team_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = onPrimary,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmallEmphasized,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        FilledTonalButton(
            onClick = onAddClick,
            shapes = ButtonDefaults.shapes(),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
            modifier = Modifier
                .heightIn(min = 50.dp)
                .testTag("home_empty_add_team_pill")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = buttonLabel,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TrackedTeamsFilterStrip(
    favoriteTeams: List<FavoriteTeam>,
    selectedTeamKey: String?,
    liveTeamKeys: Set<String>,
    allLabel: String,
    addCd: String,
    onSelectTeam: (String) -> Unit,
    onSelectAll: () -> Unit,
    onAddTeamClick: () -> Unit
) {
    val motion = MaterialTheme.motionScheme
    val primary = MaterialTheme.colorScheme.primary
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    LazyRow(
        modifier = Modifier.selectableGroup(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item(key = "add_team_chip") {
            FilledTonalIconButton(
                onClick = onAddTeamClick,
                shapes = IconButtonDefaults.shapes(),
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_strip_add_team_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = addCd,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        if (favoriteTeams.size > 1) {
            item(key = "all_tracked_chip") {
                val selected = selectedTeamKey == null
                val bg by animateColorAsState(
                    targetValue = if (selected) primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    animationSpec = motion.fastEffectsSpec(),
                    label = "tracked_all_bg"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = motion.fastEffectsSpec(),
                    label = "tracked_all_fg"
                )
                Surface(
                    selected = selected,
                    onClick = onSelectAll,
                    shape = CircleShape,
                    color = bg,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .testTag("home_tracked_all_chip")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = allLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            color = fg,
                            maxLines = 2,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Visible
                        )
                    }
                }
            }
        }

        if (favoriteTeams.isNotEmpty()) {
            item(key = "strip_divider") {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(width = 1.dp, height = 20.dp)
                        .clip(CircleShape)
                        .background(outlineVariant.copy(alpha = 0.45f))
                )
            }
        }

        items(favoriteTeams.distinctBy { it.teamKey }, key = { it.teamKey }, contentType = { "tracked_team_chip" }) { team ->
            val selected = selectedTeamKey == team.teamKey
            val isLiveNow = team.teamKey in liveTeamKeys
            val teamAccent = readableTeamAccent(team.colorHex, primary)
            val bg by animateColorAsState(
                targetValue = if (selected) teamAccent else MaterialTheme.colorScheme.surfaceContainerHigh,
                animationSpec = motion.fastEffectsSpec(),
                label = "tracked_team_bg"
            )
            val fg by animateColorAsState(
                targetValue = if (selected) contrastOnAccent(teamAccent) else MaterialTheme.colorScheme.onSurface,
                animationSpec = motion.fastEffectsSpec(),
                label = "tracked_team_fg"
            )
            val teamModel = remember(team) {
                TeamInfo(
                    id = team.teamId,
                    name = team.name,
                    shortName = team.name,
                    abbreviation = team.abbreviation,
                    logoUrl = team.logoUrl,
                    colorHex = team.colorHex,
                    record = "",
                    score = 0,
                    scoreText = ""
                )
            }
            Surface(
                selected = selected,
                onClick = { onSelectTeam(team.teamKey) },
                shape = CircleShape,
                color = bg,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .animateItem(
                        fadeInSpec = motion.fastEffectsSpec(),
                        fadeOutSpec = motion.fastEffectsSpec(),
                        placementSpec = motion.defaultSpatialSpec()
                    )
                    .semantics { if (isLiveNow) stateDescription = "LIVE" }
                    .testTag("home_tracked_team_${team.teamKey}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
                ) {
                    TeamLogoBadge(team = teamModel, size = 26.dp)
                    Text(
                        text = team.abbreviation.ifBlank { team.name },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = fg,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Visible
                    )
                    if (isLiveNow) {
                        PulsingLiveDot(
                            size = 6.dp,
                            color = if (selected) fg else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TrackedEmptyForDateCard(
    title: String,
    subtitle: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null
) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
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
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(primary.copy(alpha = 0.10f), Color.Transparent),
                            center = Offset(size.width * 0.5f, 0f),
                            radius = size.width * 0.7f
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(tertiary.copy(alpha = 0.06f), Color.Transparent),
                            center = Offset(size.width * 0.9f, size.height),
                            radius = size.width * 0.55f
                        )
                    )
                }
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SportsScore,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (secondaryLabel != null && onSecondary != null) {
                    FilledTonalButton(
                        onClick = onSecondary,
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(secondaryLabel)
                    }
                }
                Button(
                    onClick = onPrimary,
                    shapes = ButtonDefaults.shapes(),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tracked_empty_primary_button")
                ) {
                    Text(primaryLabel)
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
    val stripLocale = LocalLocale.current.platformLocale
    val stripDateFormat = remember(stripLocale) { java.text.SimpleDateFormat("M/d", stripLocale) }
    var showDatePicker by remember { mutableStateOf(false) }

    val offsets = remember(selectedOffset) {
        if (selectedOffset in -7..7) (-7..7).toList()
        else ((-7..7) + selectedOffset).sorted()
    }
    val initialIndex = remember { (offsets.indexOf(selectedOffset) - 1).coerceAtLeast(0) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val coroutineScope = rememberCoroutineScope()

    val dateHaptic = LocalHapticFeedback.current
    LaunchedEffect(selectedOffset) {
        val index = offsets.indexOf(selectedOffset)
        if (index >= 0) {
            listState.animateScrollToItem((index - 2).coerceAtLeast(0))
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
                    val label = remember(offset, strings, stripDateFormat) {
                        when (offset) {
                            -1 -> strings.yesterday
                            0 -> strings.today
                            1 -> strings.tomorrow
                            else -> {
                                val cal = java.util.Calendar.getInstance().apply {
                                    add(java.util.Calendar.DAY_OF_YEAR, offset)
                                }
                                stripDateFormat.format(cal.time)
                            }
                        }
                    }
                    val bgColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        label = "date_chip_bg"
                    )
                    val fgColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        label = "date_chip_fg"
                    )
                    val chipScale by animateFloatAsState(
                        targetValue = if (selected) 1.0f else 0.96f,
                        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                        label = "date_chip_scale"
                    )
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .selectable(selected = selected, role = Role.RadioButton) {
                                if (selectedOffset != offset) {
                                    dateHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(offset)
                                    coroutineScope.launch {
                                        val idx = offsets.indexOf(offset)
                                        if (idx >= 0) listState.animateScrollToItem((idx - 2).coerceAtLeast(0))
                                    }
                                }
                            }
                            .testTag("date_pill_$offset"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .graphicsLayer {
                                    scaleX = chipScale
                                    scaleY = chipScale
                                }
                                .clip(CircleShape)
                                .background(bgColor)
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = if (selected) {
                                    MaterialTheme.typography.labelLargeEmphasized
                                } else {
                                    MaterialTheme.typography.labelLarge
                                },
                                color = fgColor,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }

        val isCustomDate = selectedOffset !in -7..7
        FilledTonalIconToggleButton(
            checked = isCustomDate,
            onCheckedChange = { showDatePicker = true },
            shapes = IconButtonDefaults.toggleableShapes(),
            colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            modifier = Modifier
                .size(48.dp)
                .testTag("date_picker_open_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = strings.pickAnyDate,
                modifier = Modifier.size(20.dp)
            )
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
                    shapes = ButtonDefaults.shapes(),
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
                TextButton(shapes = ButtonDefaults.shapes(), onClick = { showDatePicker = false }) {
                    Text(strings.cancel)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SectionLabelHeader(
    title: String,
    badge: String,
    isLive: Boolean,
    modifier: Modifier = Modifier
) {
    val liveColor = MaterialTheme.colorScheme.error
    val motion = MaterialTheme.motionScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isLive) {
            PulsingLiveDot(size = 8.dp, color = liveColor)
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.semantics { heading() }
        )
        AnimatedContent(
            targetState = badge,
            transitionSpec = {
                val up = (targetState.toIntOrNull() ?: 0) >= (initialState.toIntOrNull() ?: 0)
                val dir = if (up) 1 else -1
                (slideInVertically(motion.fastSpatialSpec()) { dir * it / 2 } + fadeIn(motion.fastEffectsSpec()))
                    .togetherWith(slideOutVertically(motion.fastSpatialSpec()) { -dir * it / 2 } + fadeOut(motion.fastEffectsSpec()))
                    .using(SizeTransform(clip = false))
            },
            label = "section_badge_count"
        ) { count ->
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (isLive) liveColor.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = count,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isLive) liveColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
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
            horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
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
    onAction: () -> Unit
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                    modifier = Modifier.size(60.dp)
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
