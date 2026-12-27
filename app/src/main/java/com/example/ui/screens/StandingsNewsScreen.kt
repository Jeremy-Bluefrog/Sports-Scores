package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.MatchStatus
import com.example.data.model.SportLeague
import com.example.data.model.StandingRow
import com.example.data.model.TeamScheduleGame
import com.example.ui.components.LeagueFilterRow
import com.example.ui.components.ProgressiveGlassHeader
import com.example.ui.components.SettingsActionButton
import com.example.ui.components.leagueIcon
import com.example.ui.components.readableTeamAccent
import com.example.ui.components.segmentedListItemShape
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedDisplayName
import com.example.ui.theme.ClockMonoStyle
import com.example.ui.viewmodel.StandingsNewsUiState
import com.example.ui.viewmodel.TeamScheduleUiState
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import java.util.Locale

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
    hazeState: HazeState = rememberHazeState(),
    modifier: Modifier = Modifier
) {
    val strings = appStrings
    var selectedGroupIndex by remember(state.standings) { mutableIntStateOf(0) }
    val ambientPrimary = MaterialTheme.colorScheme.primary
    val ambientSecondary = MaterialTheme.colorScheme.secondary
    val listState = rememberLazyListState()
    val density = LocalDensity.current
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val headerHeightDp = remember(headerHeightPx, density) {
        if (headerHeightPx > 0) with(density) { headerHeightPx.toDp() } else 136.dp
    }
    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 12 }
    }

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
        val isRefreshingContent = state.isLoadingStandings && state.standings.isNotEmpty()
        val pullRefreshState = rememberPullToRefreshState()

        PullToRefreshBox(
            isRefreshing = isRefreshingContent,
            onRefresh = onRefresh,
            state = pullRefreshState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = pullRefreshState,
                    isRefreshing = isRefreshingContent,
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
            if (state.isLoadingStandings && state.standings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = headerHeightDp),
                    contentAlignment = Alignment.Center
                ) {
                    ContainedLoadingIndicator(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                }
            } else if (state.standings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = headerHeightDp),
                    contentAlignment = Alignment.Center
                ) {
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
                                Icon(
                                    imageVector = leagueIcon(state.selectedStandingsLeague),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Text(
                            text = state.errorMessage ?: strings.noStandingsYet,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onRefresh,
                            shapes = ButtonDefaults.shapes(),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("standings_retry_button")
                        ) {
                            Text(strings.retry)
                        }
                    }
                }
            } else {
                val safeIdx = selectedGroupIndex.coerceIn(0, state.standings.lastIndex)
                val activeGroup = state.standings[safeIdx]
                val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(hazeState),
                    contentPadding = PaddingValues(top = headerHeightDp + 6.dp, bottom = navBarBottom + 98.dp, start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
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
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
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
                                    modifier = Modifier.padding(bottom = 10.dp)
                                ) {
                                    items(state.standings.size) { idx ->
                                        val selected = idx == safeIdx
                                        ToggleButton(
                                            checked = selected,
                                            onCheckedChange = { if (it) selectedGroupIndex = idx },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text(
                                                text = state.standings[idx].name,
                                                style = MaterialTheme.typography.labelLarge,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (activeGroup.rows.size >= 3) {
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
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 10.dp, height = 4.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                                Text(
                                    text = "前 4 領先區",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 10.dp, height = 4.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f))
                                )
                                Text(
                                    text = "第 5–6 追擊區",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!activeGroup.isSoccerTable) {
                                Text(
                                    text = "W 連勝 · L 連敗",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                                )
                            }
                        }
                    }

                    item(key = "table_header") {
                        StandingTableHeader(isSoccer = activeGroup.isSoccerTable)
                    }

                    itemsIndexed(
                        activeGroup.rows,
                        key = { _, row -> "${activeGroup.name}_${row.teamId}" },
                        contentType = { _, _ -> "standing_row" }
                    ) { idx, row ->
                        StandingRowItem(
                            row = row,
                            isSoccer = activeGroup.isSoccerTable,
                            index = idx,
                            count = activeGroup.rows.size,
                            isFavorite = "${state.selectedStandingsLeague.id}_${row.teamId}" in favoriteTeamKeys,
                            onClick = { onTeamClick(state.selectedStandingsLeague, row) },
                            modifier = Modifier.animateItem()
                        )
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
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = state.selectedStandingsLeague.localizedDisplayName(strings.language),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val teamCount = state.standings.firstOrNull()?.rows?.size ?: 0
                if (teamCount > 0) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = String.format(Locale.getDefault(), strings.teamsCountFormat, teamCount),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                SettingsActionButton(
                    unreadCount = unreadAlertCount,
                    onClick = onOpenSettings,
                    testTag = "standings_settings_button"
                )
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

    val selectedRow = teamScheduleState.row
    if (selectedRow != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val info = teamScheduleState.info
        val league = teamScheduleState.league
        val teamKey = "${league.id}_${selectedRow.teamId}"
        val isFav = teamKey in favoriteTeamKeys
        val teamAccent = readableTeamAccent(info?.colorHex, MaterialTheme.colorScheme.primary)

        ModalBottomSheet(
            onDismissRequest = onCloseTeamSchedule,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Team color hero header inside bottom sheet
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(teamAccent.copy(alpha = 0.28f), Color.Transparent)
                                )
                            )
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
                            modifier = Modifier.size(54.dp)
                        ) {
                            val logoUrl = info?.logoUrl ?: selectedRow.logoUrl
                            Box(contentAlignment = Alignment.Center) {
                                if (!logoUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = logoUrl,
                                        contentDescription = selectedRow.teamName,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize().padding(7.dp)
                                    )
                                } else {
                                    Text(
                                        text = selectedRow.abbreviation.take(3),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = info?.teamName ?: selectedRow.teamName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sub = listOfNotNull(
                                info?.standingSummary?.takeIf { it.isNotBlank() }
                                    ?: "#${selectedRow.rank} · ${league.localizedDisplayName(strings.language)}",
                                info?.record?.takeIf { it.isNotBlank() }
                            ).joinToString(" · ")
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                        FilledTonalIconToggleButton(
                            checked = isFav,
                            onCheckedChange = {
                                onToggleFavoriteTeam(
                                    selectedRow.teamId,
                                    league.id,
                                    info?.teamName ?: selectedRow.teamName,
                                    info?.teamAbbr ?: selectedRow.abbreviation,
                                    info?.logoUrl ?: selectedRow.logoUrl,
                                    info?.colorHex
                                )
                            },
                            colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                                checkedContainerColor = teamAccent,
                                checkedContentColor = Color.White
                            ),
                            modifier = Modifier.testTag("team_sheet_favorite_toggle")
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (isFav) strings.removeFollowCd else strings.addFollowCd,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                when {
                    teamScheduleState.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ContainedLoadingIndicator(indicatorColor = teamAccent)
                        }
                    }
                    teamScheduleState.errorMessage != null -> {
                        Text(
                            text = teamScheduleState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                        )
                    }
                    info != null -> {
                        if (info.recentGames.isNotEmpty()) {
                            val formBadges = info.recentGames.take(5).filter { it.outcome.isNotBlank() }
                            if (formBadges.isNotEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.History, contentDescription = null, tint = teamAccent, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "近期戰績",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        formBadges.forEach { g ->
                                            val bg = when (g.outcome) {
                                                "W" -> MaterialTheme.colorScheme.primary
                                                "L" -> MaterialTheme.colorScheme.error
                                                else -> MaterialTheme.colorScheme.surfaceContainerHighest
                                            }
                                            val fg = when (g.outcome) {
                                                "W" -> MaterialTheme.colorScheme.onPrimary
                                                "L" -> MaterialTheme.colorScheme.onError
                                                else -> MaterialTheme.colorScheme.onSurface
                                            }
                                            Surface(shape = CircleShape, color = bg) {
                                                Text(
                                                    text = g.outcome,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = fg,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                info.recentGames.forEachIndexed { idx, g ->
                                    ScheduleGameRow(
                                        game = g,
                                        teamAccent = teamAccent,
                                        shape = segmentedListItemShape(idx, info.recentGames.size),
                                        onClick = {
                                            onCloseTeamSchedule()
                                            onOpenMatch(g.matchId)
                                        }
                                    )
                                }
                            }
                        }

                        if (info.upcomingGames.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = teamAccent, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "接下來賽程",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                info.upcomingGames.forEachIndexed { idx, g ->
                                    ScheduleGameRow(
                                        game = g,
                                        teamAccent = teamAccent,
                                        shape = segmentedListItemShape(idx, info.upcomingGames.size),
                                        onClick = {
                                            onCloseTeamSchedule()
                                            onOpenMatch(g.matchId)
                                        }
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

@Composable
private fun ScheduleGameRow(
    game: TeamScheduleGame,
    teamAccent: Color,
    shape: RoundedCornerShape,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!game.opponentLogoUrl.isNullOrBlank()) {
                AsyncImage(
                    model = game.opponentLogoUrl,
                    contentDescription = game.opponentName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(28.dp)
                )
            } else {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(game.opponentAbbr.take(3), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = "${if (game.isHome) "vs" else "@"} ${game.opponentName}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = game.dateLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (game.outcome.isNotBlank()) {
                val badgeColor = when (game.outcome) {
                    "W" -> MaterialTheme.colorScheme.primaryContainer
                    "L" -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerHighest
                }
                val textColor = when (game.outcome) {
                    "W" -> MaterialTheme.colorScheme.onPrimaryContainer
                    "L" -> MaterialTheme.colorScheme.onErrorContainer
                    else -> MaterialTheme.colorScheme.onSurface
                }
                Surface(shape = CircleShape, color = badgeColor) {
                    Text(
                        text = "${game.outcome}  ${game.scoreText}",
                        style = ClockMonoStyle,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            } else {
                Surface(
                    shape = CircleShape,
                    color = if (game.status == MatchStatus.LIVE) MaterialTheme.colorScheme.errorContainer
                    else teamAccent.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (game.status == MatchStatus.LIVE) "LIVE" else game.dateLabel,
                        style = ClockMonoStyle,
                        color = if (game.status == MatchStatus.LIVE) MaterialTheme.colorScheme.error else teamAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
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
        shape = MaterialTheme.shapes.large,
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
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 14.dp),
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

@Composable
private fun PodiumSlot(
    row: StandingRow,
    rankBadge: String,
    isFirst: Boolean,
    isSoccer: Boolean,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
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
                            .crossfade(true)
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
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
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
                .height(when (rankBadge) { "1" -> 22.dp; "2" -> 15.dp; else -> 10.dp })
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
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
                    .height(2.5.dp)
                    .background(pedestalColor.copy(alpha = if (isFirst) 0.85f else 0.55f))
            )
        }
    }
}

@Composable
private fun StandingTableHeader(isSoccer: Boolean) {
    val strings = appStrings
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("#", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(26.dp))
        Text(strings.tableTeam, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        if (isSoccer) {
            Text(strings.tablePlayed, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(30.dp))
            Text("${strings.tableWins}/${strings.tableDraws}/${strings.tableLosses}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(66.dp))
            Text(strings.tablePts, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.End, modifier = Modifier.width(52.dp))
        } else {
            Text(strings.tableWins, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(32.dp))
            Text(strings.tableLosses, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(32.dp))
            Text(strings.tableWinPct, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.End, modifier = Modifier.width(52.dp))
            Text("STRK", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End, modifier = Modifier.width(44.dp).padding(end = 6.dp))
        }
    }
}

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
            .padding(top = if (row.rank == 5 || row.rank == 7) 5.dp else 0.dp)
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
                    .padding(start = if (isTopZone || isMidZone) 10.dp else 14.dp, end = 14.dp, top = 9.dp, bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (row.rank == 1) {
                    Box(modifier = Modifier.width(26.dp), contentAlignment = Alignment.CenterStart) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                            Text(
                                text = "1",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                } else {
                    Text(
                        text = "${row.rank}",
                        style = ClockMonoStyle,
                        color = if (isTopZone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(26.dp)
                    )
                }
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val rowLogoContext = LocalContext.current
                    var rowLogoFailed by remember(row.logoUrl) { mutableStateOf(false) }
                    if (!row.logoUrl.isNullOrBlank() && !rowLogoFailed) {
                        val req = remember(row.logoUrl, rowLogoContext) {
                            ImageRequest.Builder(rowLogoContext)
                                .data(row.logoUrl)
                                .crossfade(true)
                                .build()
                        }
                        AsyncImage(
                            model = req,
                            contentDescription = stringResource(R.string.cd_team_logo),
                            onError = { rowLogoFailed = true },
                            modifier = Modifier.size(26.dp),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.size(26.dp)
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
                    Text(
                        text = row.teamName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isFavorite) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                if (isSoccer) {
                    Text(row.played, style = ClockMonoStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(30.dp))
                    Text("${row.wins}/${row.draws}/${row.losses}", style = ClockMonoStyle, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.width(66.dp))
                    Text(row.pointsOrPct, style = ClockMonoStyle, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.End, modifier = Modifier.width(52.dp))
                } else {
                    Text(row.wins, style = ClockMonoStyle, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.width(32.dp))
                    Text(row.losses, style = ClockMonoStyle, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.width(32.dp))
                    Text(row.pointsOrPct, style = ClockMonoStyle, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.End, modifier = Modifier.width(52.dp))
                    val isWinStreak = row.streak.startsWith("W")
                    Box(
                        modifier = Modifier
                            .width(44.dp)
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
