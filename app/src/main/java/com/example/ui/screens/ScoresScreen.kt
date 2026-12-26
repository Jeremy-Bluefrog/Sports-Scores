package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.platform.LocalFocusManager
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
import com.example.data.model.FollowedMatch
import com.example.data.model.MatchItem
import com.example.data.model.MatchStatus
import com.example.data.model.SportLeague
import com.example.ui.components.LeagueFilterRow
import com.example.ui.components.MatchScoreCard
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.SettingsActionButton
import com.example.ui.components.leagueIcon
import com.example.ui.components.segmentedListItemShape
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedDisplayName
import com.example.ui.i18n.localizedLabel
import com.example.ui.i18n.localizedShortName
import com.example.ui.viewmodel.ScoreboardUiState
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
    modifier: Modifier = Modifier
) {
    val strings = appStrings
    var searchExpanded by remember { mutableStateOf(false) }
    var showSportsSheet by remember { mutableStateOf(false) }
    val followedIds = remember(followedMatches) { followedMatches.map { it.matchId }.toSet() }
    val ambientPrimary = MaterialTheme.colorScheme.primary
    val ambientSecondary = MaterialTheme.colorScheme.secondary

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

    val filteredMatches by remember(state.matches, state.selectedLeague, state.searchQuery, state.showFollowedOnly, followedIds) {
        derivedStateOf {
            val q = state.searchQuery.trim().lowercase()
            val filterByLeague = state.selectedLeague != SportLeague.ALL
            state.matches.filter { m ->
                (!state.showFollowedOnly || m.id in followedIds) &&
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
    val isScrolled by remember {
        derivedStateOf { mainListState.firstVisibleItemIndex > 0 || mainListState.firstVisibleItemScrollOffset > 12 }
    }
    val headerBgColor by animateColorAsState(
        targetValue = if (isScrolled) MaterialTheme.colorScheme.surface.copy(alpha = 0.84f) else Color.Transparent,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "masthead_bg"
    )

    LaunchedEffect(state.selectedDateOffset, state.selectedLeague) {
        if (mainListState.firstVisibleItemIndex > 1) {
            mainListState.animateScrollToItem(0)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(ambientPrimary.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(size.width * 0.2f, 0f),
                        radius = size.width * 0.85f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(ambientSecondary.copy(alpha = 0.045f), Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.14f),
                        radius = size.width * 0.7f
                    )
                )
            }
    ) {
        // Minimalist Masthead
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBgColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .align(Alignment.Center)
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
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
                            .clip(CircleShape)
                            .clickable(onClickLabel = strings.refresh) { onRefresh() }
                            .testTag("scores_refresh_button")
                    ) {
                        if (liveCount > 0) {
                            PulsingLiveDot(size = 5.dp)
                        }
                        Text(
                            text = summaryText,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.76f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showSportsSheet = true },
                        modifier = Modifier.testTag("scores_sports_sheet_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = strings.allSportsAndLeagues,
                            tint = if (state.selectedLeague != SportLeague.ALL) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(21.dp)
                        )
                    }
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
        }

        AnimatedVisibility(
            visible = searchExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            val focusRequester = remember { FocusRequester() }
            val focusManager = LocalFocusManager.current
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
                    .focusRequester(focusRequester)
                    .testTag("scores_search_input")
            )
        }

        AnimatedVisibility(
            visible = isScrolled,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            HorizontalDivider(
                thickness = 0.75.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            )
        }

        val pullRefreshState = rememberPullToRefreshState()
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            state = pullRefreshState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = pullRefreshState,
                    isRefreshing = state.isRefreshing,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            },
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            LazyColumn(
                state = mainListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 0.dp, bottom = navBarBottom + 92.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                item(key = "date_switcher") {
                    DateSwitcherStrip(
                        selectedOffset = state.selectedDateOffset,
                        onSelect = onSelectDateOffset
                    )
                }

                item(key = "league_filter") {
                    Box(modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)) {
                        LeagueFilterRow(
                            selectedLeague = state.selectedLeague,
                            liveCounts = liveCounts,
                            leagues = SportLeague.scoreboardFilterEntries,
                            totalCounts = totalCounts,
                            onSelect = onSelectLeague,
                            showFollowedChip = followedIds.isNotEmpty() || state.showFollowedOnly,
                            followedSelected = state.showFollowedOnly,
                            followedCount = followedIds.size,
                            onToggleFollowedOnly = onToggleFollowedOnly
                        )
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
                    if (liveList.isNotEmpty()) {
                        item(key = "header_live", contentType = "section_header") {
                            SectionLabelHeader(
                                title = strings.sectionLive,
                                badge = "${liveList.size}",
                                isLive = true,
                                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                            )
                        }
                        itemsIndexed(liveList, key = { _, m -> m.id }, contentType = { _, _ -> "match_card" }) { idx, match ->
                            MatchScoreCard(
                                match = match,
                                isFollowed = match.id in followedIds,
                                onClick = { onOpenMatch(match.id) },
                                onToggleFollow = { onToggleFollow(match) },
                                shape = segmentedListItemShape(idx, liveList.size),
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .animateItem()
                            )
                        }
                    }

                    if (upcomingList.isNotEmpty()) {
                        item(key = "header_upcoming", contentType = "section_header") {
                            SectionLabelHeader(
                                title = strings.sectionUpcoming,
                                badge = "${upcomingList.size}",
                                isLive = false,
                                sectionIcon = Icons.Rounded.Schedule,
                                modifier = Modifier.padding(top = if (liveList.isNotEmpty()) 12.dp else 4.dp, bottom = 4.dp)
                            )
                        }
                        itemsIndexed(upcomingList, key = { _, m -> m.id }, contentType = { _, _ -> "match_card" }) { idx, match ->
                            MatchScoreCard(
                                match = match,
                                isFollowed = match.id in followedIds,
                                onClick = { onOpenMatch(match.id) },
                                onToggleFollow = { onToggleFollow(match) },
                                shape = segmentedListItemShape(idx, upcomingList.size),
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .animateItem()
                            )
                        }
                    }

                    if (finalList.isNotEmpty()) {
                        item(key = "header_final", contentType = "section_header") {
                            SectionLabelHeader(
                                title = strings.sectionFinal,
                                badge = "${finalList.size}",
                                isLive = false,
                                sectionIcon = Icons.Rounded.CheckCircleOutline,
                                modifier = Modifier.padding(top = if (liveList.isNotEmpty() || upcomingList.isNotEmpty()) 12.dp else 4.dp, bottom = 4.dp)
                            )
                        }
                        itemsIndexed(finalList, key = { _, m -> m.id }, contentType = { _, _ -> "match_card" }) { idx, match ->
                            MatchScoreCard(
                                match = match,
                                isFollowed = match.id in followedIds,
                                onClick = { onOpenMatch(match.id) },
                                onToggleFollow = { onToggleFollow(match) },
                                shape = segmentedListItemShape(idx, finalList.size),
                                modifier = Modifier
                                    .padding(horizontal = 16.dp)
                                    .animateItem()
                            )
                        }
                    }
                }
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
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = category.localizedLabel(strings.language),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            catLeagues.forEach { lg ->
                                val selected = state.selectedLeague == lg
                                val live = liveCounts[lg] ?: 0
                                val total = totalCounts[lg] ?: 0
                                val badgeText = when {
                                    !lg.supportsScoreboard -> strings.badgeNewsOnly
                                    live > 0 -> "$live LIVE"
                                    total > 0 -> "$total"
                                    else -> strings.badgeOffseason
                                }
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        showSportsSheet = false
                                        if (lg.supportsScoreboard) {
                                            onSelectLeague(lg)
                                        } else {
                                            onOpenNewsLeague(lg)
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = leagueIcon(lg),
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = lg.localizedDisplayName(strings.language),
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    trailingIcon = {
                                        Text(
                                            text = badgeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = when {
                                                !lg.supportsScoreboard -> MaterialTheme.colorScheme.tertiary
                                                live > 0 -> MaterialTheme.colorScheme.error
                                                total > 0 -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                            }
                                        )
                                    },
                                    modifier = Modifier.testTag("sheet_league_${lg.id}")
                                )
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

    val presets = remember(strings) {
        listOf(
            -1 to strings.yesterday,
            0 to strings.today,
            1 to strings.tomorrow
        )
    }
    val isCustomDate = selectedOffset !in -1..1
    val customDateLabel = remember(selectedOffset, isCustomDate) {
        if (!isCustomDate) {
            ""
        } else {
            val cal = java.util.Calendar.getInstance().apply {
                add(java.util.Calendar.DAY_OF_YEAR, selectedOffset)
            }
            java.text.SimpleDateFormat("M/d", java.util.Locale.getDefault()).format(cal.time)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {}
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                presets.forEach { (offset, label) ->
                    val selected = selectedOffset == offset
                    val bgColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        label = "date_tab_bg"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Tab) {
                                if (selectedOffset != offset) onSelect(offset)
                            }
                            .testTag("date_pill_$offset"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                                .clip(CircleShape)
                                .background(bgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (isCustomDate) {
            FilterChip(
                selected = true,
                onClick = { showDatePicker = true },
                shape = CircleShape,
                border = null,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = strings.pickAnyDate,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(
                        text = customDateLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("date_picker_open_button")
            )
        } else {
            IconButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.testTag("date_picker_open_button")
            ) {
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
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = badge,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (isLive) liveColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
        )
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
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f)),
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
            if (useIllustration) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_empty_scores)
                } else null
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF090D16),
                    border = BorderStroke(1.25.dp, primary.copy(alpha = 0.28f)),
                    modifier = Modifier.size(116.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.img_empty_scores,
                        contentDescription = null,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Box(
                    modifier = Modifier.size(88.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(primary.copy(alpha = 0.10f))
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
