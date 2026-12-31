package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.SportLeague
import com.example.data.model.StandingRow
import com.example.ui.components.LeagueFilterRow
import com.example.ui.components.ProgressiveGlassHeader
import com.example.ui.components.SettingsActionButton
import com.example.ui.components.leagueIcon
import com.example.ui.components.segmentedListItemShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.extraStrings
import com.example.ui.i18n.localizedDisplayName
import com.example.ui.theme.ClockMonoStyle
import com.example.ui.viewmodel.StandingsNewsUiState
import com.example.ui.viewmodel.TeamScheduleUiState
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StandingsNewsScreen(
    state: StandingsNewsUiState,
    onSelectStandingsLeague: (SportLeague) -> Unit,
    onRefresh: () -> Unit,
    unreadAlertCount: Int = 0,
    onOpenSettings: () -> Unit = {},
    pinnedLeagueIds: Set<String> = emptySet(),
    favoriteTeamKeys: Set<String> = emptySet(),
    teamScheduleState: TeamScheduleUiState = TeamScheduleUiState(),
    onTeamClick: (SportLeague, StandingRow) -> Unit = { _, _ -> },
    onCloseTeamSchedule: () -> Unit = {},
    onToggleFavoriteTeam: (teamId: String, leagueId: String, name: String, abbr: String, logoUrl: String?, colorHex: String?) -> Unit = { _, _, _, _, _, _ -> },
    onOpenMatch: (String) -> Unit = {},
    onLoadLeaders: (SportLeague) -> Unit = {},
    onLoadRankings: (SportLeague) -> Unit = {},
    reminderLeadMinutes: Int = 30,
    renderTeamSheet: Boolean = true,
    hazeState: HazeState = rememberHazeState(),
    modifier: Modifier = Modifier
) {
    val strings = appStrings
    var selectedGroupIndex by remember(state.selectedStandingsLeague) { mutableIntStateOf(0) }
    var selectedSubTab by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    var sortMode by rememberSaveable { mutableIntStateOf(0) }
    val showRankingsTab = remember(state.selectedStandingsLeague, state.rankings) {
        state.selectedStandingsLeague in setOf(SportLeague.NCAAF, SportLeague.NCAAB, SportLeague.NCAAW) ||
            state.rankings.isNotEmpty()
    }
    LaunchedEffect(selectedSubTab, state.selectedStandingsLeague) {
        when (selectedSubTab) {
            1 -> onLoadLeaders(state.selectedStandingsLeague)
            2 -> if (showRankingsTab) onLoadRankings(state.selectedStandingsLeague) else selectedSubTab = 0
        }
    }
    val ambientPrimary = MaterialTheme.colorScheme.primary
    val ambientSecondary = MaterialTheme.colorScheme.secondary
    val listState = rememberLazyListState()
    val leadersListState = rememberLazyListState()
    val rankingsListState = rememberLazyListState()
    val density = LocalDensity.current
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val headerHeightDp = remember(headerHeightPx, density) {
        if (headerHeightPx > 0) with(density) { headerHeightPx.toDp() } else 172.dp
    }
    val isScrolled by remember(selectedSubTab) {
        derivedStateOf {
            when (selectedSubTab) {
                1 -> leadersListState.firstVisibleItemIndex > 0 || leadersListState.firstVisibleItemScrollOffset > 12
                2 -> rankingsListState.firstVisibleItemIndex > 0 || rankingsListState.firstVisibleItemScrollOffset > 12
                else -> listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 12
            }
        }
    }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(ambientPrimary.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(size.width * 0.85f, 0f),
                        radius = size.width * 0.85f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(ambientSecondary.copy(alpha = 0.06f), Color.Transparent),
                        center = Offset(size.width * 0.1f, size.height * 0.14f),
                        radius = size.width * 0.7f
                    )
                )
            }
    ) {
        val isRefreshingContent = when (selectedSubTab) {
            1 -> state.isLoadingLeaders && state.leaders.isNotEmpty()
            2 -> state.isLoadingRankings && state.rankings.isNotEmpty()
            else -> state.isLoadingStandings && state.standings.isNotEmpty()
        }
        val pullRefreshState = rememberPullToRefreshState()

        PullToRefreshBox(
            isRefreshing = isRefreshingContent,
            onRefresh = {
                when (selectedSubTab) {
                    1 -> onLoadLeaders(state.selectedStandingsLeague)
                    2 -> onLoadRankings(state.selectedStandingsLeague)
                    else -> onRefresh()
                }
            },
            state = pullRefreshState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = pullRefreshState,
                    isRefreshing = isRefreshingContent,
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = headerHeightDp + 4.dp)
                )
            },
            modifier = Modifier.fillMaxSize().widthIn(max = 760.dp).align(Alignment.TopCenter)
        ) {
            val motionScheme = MaterialTheme.motionScheme
            AnimatedContent(
                targetState = selectedSubTab,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (fadeIn(motionScheme.fastEffectsSpec()) +
                        slideInHorizontally(motionScheme.defaultSpatialSpec()) { width -> direction * (width / 14) })
                        .togetherWith(
                            fadeOut(motionScheme.fastEffectsSpec()) +
                                slideOutHorizontally(motionScheme.fastSpatialSpec()) { width -> -direction * (width / 14) }
                        )
                },
                label = "standings_subtab_switch"
            ) { activeSubTab ->
            if (activeSubTab == 1) {
                LeagueLeadersView(
                    groups = state.leaders,
                    isLoading = state.isLoadingLeaders,
                    headerHeightDp = headerHeightDp,
                    navBarBottom = navBarBottom,
                    listState = leadersListState,
                    hazeState = hazeState,
                    onRetry = { onLoadLeaders(state.selectedStandingsLeague) }
                )
            } else if (activeSubTab == 2 && showRankingsTab) {
                RankingsView(
                    rankings = state.rankings,
                    isLoading = state.isLoadingRankings,
                    leagueId = state.selectedStandingsLeague.id,
                    favoriteTeamKeys = favoriteTeamKeys,
                    headerHeightDp = headerHeightDp,
                    navBarBottom = navBarBottom,
                    listState = rankingsListState,
                    hazeState = hazeState,
                    onRetry = { onLoadRankings(state.selectedStandingsLeague) }
                )
            } else if (state.isLoadingStandings && state.standings.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(top = headerHeightDp), contentAlignment = Alignment.Center) {
                    ContainedLoadingIndicator(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                }
            } else if (state.standings.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(top = headerHeightDp), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 32.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.size(60.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(leagueIcon(state.selectedStandingsLeague), null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(28.dp))
                            }
                        }
                        Text(state.errorMessage ?: strings.noStandingsYet, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                        Button(onClick = onRefresh, shapes = ButtonDefaults.shapes(), modifier = Modifier.height(48.dp).testTag("standings_retry_button")) {
                            Text(strings.retry)
                        }
                    }
                }
            } else {
                val safeIdx = selectedGroupIndex.coerceIn(0, state.standings.lastIndex)
                val activeGroup = state.standings[safeIdx]
                val filteredRows = remember(activeGroup.rows, searchQuery, favoritesOnly, sortMode, favoriteTeamKeys, state.selectedStandingsLeague) {
                    val q = searchQuery.trim()
                    val base = activeGroup.rows.filter { row ->
                        (q.isEmpty() || row.teamName.contains(q, ignoreCase = true) || row.abbreviation.contains(q, ignoreCase = true)) &&
                            (!favoritesOnly || "${state.selectedStandingsLeague.id}_${row.teamId}" in favoriteTeamKeys)
                    }
                    when (sortMode) {
                        1 -> base.map { it to (it.wins.toIntOrNull() ?: 0) }
                            .sortedByDescending { it.second }.map { it.first }
                        2 -> base.map { it to (it.pointsOrPct.replace("%", "").trim().toFloatOrNull() ?: 0f) }
                            .sortedByDescending { it.second }.map { it.first }
                        else -> base.sortedBy { it.rank }
                    }.distinctBy { it.teamId }
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().hazeSource(hazeState),
                    contentPadding = PaddingValues(top = headerHeightDp + 8.dp, bottom = navBarBottom + 98.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (state.standings.size > 1) {
                        item(key = "group_pills") {
                            if (state.standings.size <= 4) {
                                val groupInteractions = remember(state.standings.size) {
                                    List(state.standings.size) { MutableInteractionSource() }
                                }
                                ButtonGroup(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp),
                                    overflowIndicator = { menuState ->
                                        ButtonGroupDefaults.OverflowIndicator(menuState = menuState)
                                    }
                                ) {
                                    state.standings.forEachIndexed { idx, group ->
                                        val selected = idx == safeIdx
                                        customItem(
                                            buttonGroupContent = {
                                                ToggleButton(
                                                    checked = selected,
                                                    onCheckedChange = { if (it) selectedGroupIndex = idx },
                                                    shapes = when (idx) {
                                                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                                        state.standings.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                                    },
                                                    interactionSource = groupInteractions[idx],
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .animateWidth(groupInteractions[idx])
                                                ) {
                                                    Text(
                                                        text = group.name,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Visible
                                                    )
                                                }
                                            },
                                            menuContent = { menu ->
                                                DropdownMenuItem(
                                                    text = { Text(group.name) },
                                                    onClick = {
                                                        selectedGroupIndex = idx
                                                        menu.dismiss()
                                                    }
                                                )
                                            }
                                        )
                                    }
                                }
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                ) {
                                    items(state.standings.size, key = { "${it}_${state.standings[it].name}" }, contentType = { "standing_group" }) { idx ->
                                        val selected = idx == safeIdx
                                        ToggleButton(
                                            checked = selected,
                                            onCheckedChange = { if (it) selectedGroupIndex = idx },
                                            shapes = ToggleButtonDefaults.shapesFor(48.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text(
                                                text = state.standings[idx].name,
                                                style = if (selected) MaterialTheme.typography.labelLargeEmphasized else MaterialTheme.typography.labelLarge,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "standings_search_and_filter") {
                        val extra = extraStrings
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BorderlessSearchField(
                                query = searchQuery,
                                placeholder = extra.searchTeamsHint,
                                onQueryChange = { searchQuery = it },
                                testTag = "standings_search_input",
                                modifier = Modifier.weight(1f)
                            )
                            ToggleButton(
                                checked = favoritesOnly,
                                onCheckedChange = { favoritesOnly = it },
                                shapes = ToggleButtonDefaults.shapesFor(48.dp),
                                colors = ToggleButtonDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    checkedContainerColor = MaterialTheme.colorScheme.primary,
                                    checkedContentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 48.dp)
                                    .testTag("standings_favorites_only_chip")
                            ) {
                                AnimatedContent(
                                    targetState = favoritesOnly,
                                    transitionSpec = {
                                        (scaleIn(motionScheme.fastSpatialSpec(), initialScale = 0.65f) + fadeIn(motionScheme.fastEffectsSpec()))
                                            .togetherWith(scaleOut(motionScheme.fastSpatialSpec(), targetScale = 0.6f) + fadeOut(motionScheme.fastEffectsSpec()))
                                    },
                                    label = "standings_fav_icon"
                                ) { fav ->
                                    Icon(
                                        imageVector = if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = extra.favoritesOnly,
                                    style = if (favoritesOnly) {
                                        MaterialTheme.typography.labelLargeEmphasized
                                    } else {
                                        MaterialTheme.typography.labelLarge
                                    },
                                    maxLines = 2
                                )
                            }
                        }
                    }

                    if (activeGroup.rows.size >= 3 && searchQuery.isBlank() && !favoritesOnly && sortMode == 0) {
                        item(key = "podium_top3") {
                            Box(modifier = Modifier.padding(bottom = 6.dp)) {
                                TopThreePodiumCard(
                                    topThree = activeGroup.rows.take(3),
                                    isSoccer = activeGroup.isSoccerTable,
                                    onTeamClick = { row -> onTeamClick(state.selectedStandingsLeague, row) }
                                )
                            }
                        }
                    }

                    item(key = "zone_legend", contentType = "legend") {
                        val extra = extraStrings
                        val sortChips = listOf(
                            0 to "#",
                            1 to strings.tableWins,
                            2 to if (activeGroup.isSoccerTable) strings.tablePts else strings.tableWinPct
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(Modifier.size(width = 10.dp, height = 4.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                                    Text(extra.topZoneLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(Modifier.size(width = 10.dp, height = 4.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)))
                                    Text(extra.midZoneLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                }
                                Text(extra.tapColumnSortHint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f), maxLines = 2)
                            }
                            val sortInteractions = remember(sortChips.size) { List(sortChips.size) { MutableInteractionSource() } }
                            ButtonGroup(
                                overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState = menuState) }
                            ) {
                                sortChips.forEachIndexed { idx, (mode, label) ->
                                    val selectedSort = sortMode == mode
                                    customItem(
                                        buttonGroupContent = {
                                            ToggleButton(
                                                checked = selectedSort,
                                                onCheckedChange = {
                                                    sortMode = if (sortMode == mode) 0 else mode
                                                },
                                                shapes = when (idx) {
                                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                                    sortChips.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                                },
                                                colors = ToggleButtonDefaults.colors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                                ),
                                                interactionSource = sortInteractions[idx],
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .animateWidth(sortInteractions[idx])
                                                    .testTag("standings_sort_chip_$mode")
                                            ) {
                                                Text(
                                                    text = if (selectedSort) "$label ▼" else label,
                                                    style = if (selectedSort) {
                                                        MaterialTheme.typography.labelMediumEmphasized
                                                    } else {
                                                        MaterialTheme.typography.labelMedium
                                                    },
                                                    maxLines = 2
                                                )
                                            }
                                        },
                                        menuContent = { menu ->
                                            DropdownMenuItem(
                                                text = { Text(label) },
                                                onClick = {
                                                    sortMode = if (sortMode == mode) 0 else mode
                                                    menu.dismiss()
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item(key = "table_header") {
                        StandingTableHeader(
                            isSoccer = activeGroup.isSoccerTable,
                            sortMode = sortMode
                        )
                    }

                    if (filteredRows.isEmpty()) {
                        item(key = "empty_filtered_standings") {
                            val extra = extraStrings
                            val emptyLocale = LocalLocale.current.platformLocale
                            Surface(
                                shape = RoundedCornerShape(28.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                            ) {
                                Text(
                                    text = if (favoritesOnly) extra.noFavTeamsInLeague else String.format(emptyLocale, extra.noMatchingTeamFormat, searchQuery),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 28.dp, horizontal = 20.dp)
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            filteredRows,
                            key = { _, row -> "${activeGroup.name}_${row.teamId}" },
                            contentType = { _, _ -> "standing_row" }
                        ) { idx, row ->
                            StandingRowItem(
                                row = row,
                                isSoccer = activeGroup.isSoccerTable,
                                index = idx,
                                count = filteredRows.size,
                                isFavorite = "${state.selectedStandingsLeague.id}_${row.teamId}" in favoriteTeamKeys,
                                onClick = { onTeamClick(state.selectedStandingsLeague, row) },
                                modifier = Modifier.animateItem(fadeInSpec = MaterialTheme.motionScheme.fastEffectsSpec(), fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(), placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                            )
                        }
                    }
                }
            }
            }
        }

        // Progressive Frosted-Glass Floating Header
        ProgressiveGlassHeader(
            hazeState = hazeState,
            isScrolled = isScrolled,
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
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = strings.navStandings,
                        style = MaterialTheme.typography.headlineMediumEmphasized,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Visible,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = state.selectedStandingsLeague.localizedDisplayName(strings.language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Visible
                    )
                }
                val teamCount = state.standings.firstOrNull()?.rows?.size ?: 0
                if (teamCount > 0) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = String.format(LocalLocale.current.platformLocale, strings.teamsCountFormat, teamCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                SettingsActionButton(
                    unreadCount = unreadAlertCount,
                    onClick = onOpenSettings,
                    testTag = "standings_settings_button"
                )
            }

            val extra = extraStrings
            val subTabs = remember(showRankingsTab, extra) {
                if (showRankingsTab) listOf(extra.subtabStandings, extra.subtabLeaders, extra.subtabRankings)
                else listOf(extra.subtabStandings, extra.subtabLeaders)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 2.dp)
            ) {
                val subtabMotion = MaterialTheme.motionScheme
                subTabs.forEachIndexed { idx, label ->
                    val active = selectedSubTab == idx
                    val subBg by animateColorAsState(
                        targetValue = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                        animationSpec = subtabMotion.fastEffectsSpec(),
                        label = "standings_subtab_bg"
                    )
                    val subFg by animateColorAsState(
                        targetValue = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = subtabMotion.fastEffectsSpec(),
                        label = "standings_subtab_fg"
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .selectable(selected = active, role = Role.Tab) { selectedSubTab = idx }
                            .testTag("standings_subtab_$idx")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = subBg,
                            modifier = Modifier.height(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    color = subFg
                                )
                            }
                        }
                    }
                }
            }

            LeagueFilterRow(
                selectedLeague = state.selectedStandingsLeague,
                liveCounts = emptyMap(),
                leagues = SportLeague.standingLeagues,
                pinnedLeagueIds = pinnedLeagueIds,
                onSelect = { lg ->
                    selectedGroupIndex = 0
                    onSelectStandingsLeague(lg)
                },
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 6.dp)
            )
        }
    }

    if (renderTeamSheet) {
        UnifiedTeamScheduleSheet(
            teamScheduleState = teamScheduleState,
            favoriteTeamKeys = favoriteTeamKeys,
            reminderLeadMinutes = reminderLeadMinutes,
            onCloseTeamSchedule = onCloseTeamSchedule,
            onToggleFavoriteTeam = onToggleFavoriteTeam,
            onOpenMatch = onOpenMatch
        )
    }
}

@Composable
private fun TopThreePodiumCard(
    topThree: List<StandingRow>,
    isSoccer: Boolean,
    onTeamClick: (StandingRow) -> Unit = {}
) {
    val first = topThree[0]
    val second = topThree[1]
    val third = topThree[2]

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        val podiumPrimary = MaterialTheme.colorScheme.primary
        val podiumSecondary = MaterialTheme.colorScheme.secondary
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(podiumPrimary.copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(size.width * 0.5f, 0f),
                            radius = size.width * 0.72f
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(podiumSecondary.copy(alpha = 0.08f), Color.Transparent),
                            center = Offset(size.width * 0.15f, size.height),
                            radius = size.width * 0.55f
                        )
                    )
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                PodiumSlot(row = second, rankBadge = "2", isFirst = false, isSoccer = isSoccer, onClick = { onTeamClick(second) }, modifier = Modifier.weight(1f))
                PodiumSlot(row = first, rankBadge = "1", isFirst = true, isSoccer = isSoccer, onClick = { onTeamClick(first) }, modifier = Modifier.weight(1.15f))
                PodiumSlot(row = third, rankBadge = "3", isFirst = false, isSoccer = isSoccer, onClick = { onTeamClick(third) }, modifier = Modifier.weight(1f))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PodiumSlot(
    row: StandingRow,
    rankBadge: String,
    isFirst: Boolean,
    isSoccer: Boolean,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val motion = MaterialTheme.motionScheme
    val rise = remember(row.teamId) { Animatable(0f) }
    LaunchedEffect(row.teamId) {
        val delayMs = when (rankBadge) {
            "1" -> 90L
            "2" -> 0L
            else -> 160L
        }
        if (delayMs > 0L) kotlinx.coroutines.delay(delayMs)
        rise.animateTo(1f, motion.defaultSpatialSpec())
    }
    Column(
        modifier = modifier
            .graphicsLayer {
                val p = rise.value
                alpha = p.coerceIn(0f, 1f)
                translationY = (1f - p) * 14.dp.toPx()
                val s = 0.90f + 0.10f * p
                scaleX = s
                scaleY = s
            }
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button) { onClick() }
            .padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = if (isFirst) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
        ) {
            Text(
                text = "#$rankBadge",
                style = MaterialTheme.typography.labelSmall,
                color = if (isFirst) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        val logoContext = LocalContext.current
        var logoFailed by remember(row.logoUrl) { mutableStateOf(false) }
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.92f),
            modifier = Modifier.size(if (isFirst) 48.dp else 40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (!row.logoUrl.isNullOrBlank() && !logoFailed) {
                    val req = remember(row.logoUrl, logoContext) {
                        ImageRequest.Builder(logoContext)
                            .data(row.logoUrl)
                            .size(144)
                            .crossfade(150)
                            .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                            .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                            .build()
                    }
                    AsyncImage(
                        model = req,
                        contentDescription = stringResource(R.string.cd_team_logo),
                        onError = { logoFailed = true },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (isFirst) 8.dp else 6.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text(
                        text = row.abbreviation.take(3),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        Text(
            text = row.teamName,
            style = if (isFirst) MaterialTheme.typography.titleSmall else MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Visible,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (isSoccer) "${row.pointsOrPct} ${appStrings.tablePts}" else row.pointsOrPct,
            style = ClockMonoStyle,
            color = if (isFirst) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        val pedestalColor = when (rankBadge) {
            "1" -> MaterialTheme.colorScheme.primary
            "2" -> MaterialTheme.colorScheme.secondary
            else -> MaterialTheme.colorScheme.tertiary
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp)
                .height(when (rankBadge) { "1" -> 22.dp; "2" -> 16.dp; else -> 10.dp })
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            pedestalColor.copy(alpha = if (isFirst) 0.38f else 0.24f),
                            pedestalColor.copy(alpha = 0.08f)
                        )
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(pedestalColor.copy(alpha = if (isFirst) 0.85f else 0.55f))
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StandingTableHeader(
    isSoccer: Boolean,
    sortMode: Int = 0
) {
    val strings = appStrings
    val extra = extraStrings
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (sortMode == 0) "#▼" else "#",
            style = if (sortMode == 0) MaterialTheme.typography.labelSmallEmphasized else MaterialTheme.typography.labelSmall,
            color = if (sortMode == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            modifier = Modifier.width(28.dp)
        )
        Text(strings.tableTeam, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, modifier = Modifier.weight(1f))
        if (isSoccer) {
            Text(strings.tablePlayed, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, maxLines = 2, modifier = Modifier.width(30.dp))
            Text(
                text = if (sortMode == 1) "${strings.tableWins}▼/${strings.tableDraws}/${strings.tableLosses}" else "${strings.tableWins}/${strings.tableDraws}/${strings.tableLosses}",
                style = if (sortMode == 1) MaterialTheme.typography.labelSmallEmphasized else MaterialTheme.typography.labelSmall,
                color = if (sortMode == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.width(72.dp)
            )
            Text(
                text = if (sortMode == 2) "${strings.tablePts}▼" else strings.tablePts,
                style = if (sortMode == 2) MaterialTheme.typography.labelSmallEmphasized else MaterialTheme.typography.labelSmall,
                color = if (sortMode == 2) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                maxLines = 2,
                modifier = Modifier.width(56.dp)
            )
        } else {
            Text(
                text = if (sortMode == 1) "${strings.tableWins}▼" else strings.tableWins,
                style = if (sortMode == 1) MaterialTheme.typography.labelSmallEmphasized else MaterialTheme.typography.labelSmall,
                color = if (sortMode == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.width(36.dp)
            )
            Text(strings.tableLosses, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, maxLines = 2, modifier = Modifier.width(36.dp))
            Text(
                text = if (sortMode == 2) "${strings.tableWinPct}▼" else strings.tableWinPct,
                style = if (sortMode == 2) MaterialTheme.typography.labelSmallEmphasized else MaterialTheme.typography.labelSmall,
                color = if (sortMode == 2) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                maxLines = 2,
                modifier = Modifier.width(56.dp)
            )
            Text(
                text = extra.tableStreak,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                maxLines = 2,
                modifier = Modifier.width(52.dp).padding(end = 6.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StandingRowItem(
    row: StandingRow,
    isSoccer: Boolean,
    index: Int,
    count: Int,
    isFavorite: Boolean = false,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val extra = extraStrings
    val isTopZone = row.rank <= 4
    val isMidZone = row.rank in 5..6
    Surface(
        onClick = onClick,
        shape = segmentedListItemShape(index, count),
        color = when {
            isFavorite -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            isTopZone -> MaterialTheme.colorScheme.surfaceContainerHigh
            else -> MaterialTheme.colorScheme.surfaceContainer
        },
        modifier = modifier
            .padding(top = if (row.rank == 5 || row.rank == 7) 4.dp else 0.dp)
            .testTag("standing_row_${row.teamId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isTopZone || isMidZone) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .padding(vertical = 12.dp)
                        .clip(CircleShape)
                        .background(
                            if (isTopZone) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
                        )
                )
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = if (isTopZone || isMidZone) 12.dp else 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (row.rank == 1) {
                    Box(modifier = Modifier.width(28.dp), contentAlignment = Alignment.CenterStart) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                            Text(
                                text = "1",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = "${row.rank}",
                        style = ClockMonoStyle,
                        color = if (isTopZone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(28.dp)
                    )
                }
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val rowLogoContext = LocalContext.current
                    var rowLogoFailed by remember(row.logoUrl) { mutableStateOf(false) }
                    if (!row.logoUrl.isNullOrBlank() && !rowLogoFailed) {
                        val req = remember(row.logoUrl, rowLogoContext) {
                            ImageRequest.Builder(rowLogoContext)
                                .data(row.logoUrl)
                                .size(96)
                                .crossfade(150)
                                .memoryCachePolicy(coil.request.CachePolicy.ENABLED)
                                .diskCachePolicy(coil.request.CachePolicy.ENABLED)
                                .build()
                        }
                        AsyncImage(
                            model = req,
                            contentDescription = stringResource(R.string.cd_team_logo),
                            onError = { rowLogoFailed = true },
                            modifier = Modifier.size(24.dp),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = row.abbreviation.take(2),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = row.teamName,
                            style = if (isFavorite) MaterialTheme.typography.titleSmallEmphasized else MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Visible
                        )
                        val rowNote = listOfNotNull(
                            row.note?.takeIf { it.isNotBlank() },
                            row.streak.takeIf { isSoccer && it.isNotBlank() && it != "-" },
                            if (isSoccer) {
                                listOfNotNull(
                                    row.goalDiff?.let { "GD $it" },
                                    if (row.goalsFor != null && row.goalsAgainst != null) "GF ${row.goalsFor} · GA ${row.goalsAgainst}" else null
                                ).joinToString(" · ").takeIf { it.isNotBlank() }
                            } else {
                                listOfNotNull(
                                    row.gamesBehind?.takeIf { it != "-" && it != "0" && it != "0.0" }?.let { "GB $it" },
                                    row.homeRecord?.let { "H $it" },
                                    row.roadRecord?.let { "A $it" }
                                ).joinToString(" · ").takeIf { it.isNotBlank() }
                            }
                        ).joinToString(" · ")
                        if (rowNote.isNotBlank()) {
                            Text(
                                text = rowNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Visible
                            )
                        }
                    }
                    if (isFavorite) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = extra.favoriteTeamsLabel,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (isSoccer) {
                    Text(row.played, style = ClockMonoStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(30.dp))
                    Text("${row.wins}/${row.draws}/${row.losses}", style = ClockMonoStyle, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, maxLines = 2, modifier = Modifier.width(72.dp))
                    Text(row.pointsOrPct, style = ClockMonoStyle, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.End, maxLines = 2, modifier = Modifier.width(56.dp))
                } else {
                    Text(row.wins, style = ClockMonoStyle, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, maxLines = 2, modifier = Modifier.width(36.dp))
                    Text(row.losses, style = ClockMonoStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, maxLines = 2, modifier = Modifier.width(36.dp))
                    Text(row.pointsOrPct, style = ClockMonoStyle, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.End, maxLines = 2, modifier = Modifier.width(56.dp))
                    val isWinStreak = row.streak.startsWith("W")
                    Box(
                        modifier = Modifier
                            .width(52.dp)
                            .clip(CircleShape)
                            .background(
                                if (isWinStreak) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                else Color.Transparent
                            )
                            .padding(vertical = 2.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = row.streak,
                            style = ClockMonoStyle,
                            color = if (isWinStreak) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
