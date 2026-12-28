package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stadium
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.MatchStatus
import com.example.data.model.SportCategory
import com.example.data.model.SportLeague
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.leagueIcon
import com.example.ui.components.segmentedListItemShape
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedDisplayName
import com.example.ui.i18n.localizedLabel
import com.example.ui.i18n.localizedShortName
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class SheetCopy(
    val searchLeaguesHint: String,
    val pinnedSectionTitle: String,
    val expandAll: String,
    val collapseAll: String,
    val resetFilters: String,
    val noLeaguesFound: String,
    val clearSearch: String
)

private fun sheetCopyFor(language: AppLanguage): SheetCopy = when (language) {
    AppLanguage.ZH_TW -> SheetCopy(
        searchLeaguesHint = "搜尋聯賽或運動項目…",
        pinnedSectionTitle = "已釘選聯賽",
        expandAll = "全部展開",
        collapseAll = "全部收合",
        resetFilters = "重置篩選",
        noLeaguesFound = "找不到符合的聯賽或運動項目",
        clearSearch = "清除搜尋"
    )
    AppLanguage.ZH_CN -> SheetCopy(
        searchLeaguesHint = "搜索联赛或运动项目…",
        pinnedSectionTitle = "已置顶联赛",
        expandAll = "全部展开",
        collapseAll = "全部收起",
        resetFilters = "重置筛选",
        noLeaguesFound = "找不到匹配的联赛或运动项目",
        clearSearch = "清除搜索"
    )
    AppLanguage.JA -> SheetCopy(
        searchLeaguesHint = "リーグ・競技を検索…",
        pinnedSectionTitle = "ピン留めリーグ",
        expandAll = "すべて展開",
        collapseAll = "すべて折りたたむ",
        resetFilters = "リセット",
        noLeaguesFound = "該当するリーグが見つかりません",
        clearSearch = "検索をクリア"
    )
    AppLanguage.KO -> SheetCopy(
        searchLeaguesHint = "리그 또는 종목 검색…",
        pinnedSectionTitle = "고정된 리그",
        expandAll = "모두 펼치기",
        collapseAll = "모두 접기",
        resetFilters = "초기화",
        noLeaguesFound = "일치하는 리그가 없습니다",
        clearSearch = "검색 지우기"
    )
    AppLanguage.ES -> SheetCopy(
        searchLeaguesHint = "Buscar liga o deporte…",
        pinnedSectionTitle = "Ligas fijadas",
        expandAll = "Expandir todo",
        collapseAll = "Contraer todo",
        resetFilters = "Restablecer",
        noLeaguesFound = "No se encontraron ligas",
        clearSearch = "Limpiar búsqueda"
    )
    else -> SheetCopy(
        searchLeaguesHint = "Search leagues or sports…",
        pinnedSectionTitle = "Pinned Leagues",
        expandAll = "Expand all",
        collapseAll = "Collapse all",
        resetFilters = "Reset",
        noLeaguesFound = "No matching leagues found",
        clearSearch = "Clear search"
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AllSportsSheet(
    totalMatchCount: Int,
    baseFilteredCount: Int,
    selectedLeague: SportLeague,
    selectedStatusFilter: MatchStatus?,
    showFollowedOnly: Boolean,
    followedCount: Int,
    statusCounts: Triple<Int, Int, Int>,
    liveCounts: Map<SportLeague, Int>,
    totalCounts: Map<SportLeague, Int>,
    pinnedSet: Set<String>,
    onDismiss: () -> Unit,
    onSelectLeague: (SportLeague) -> Unit,
    onOpenNewsLeague: (SportLeague) -> Unit,
    onSelectStatusFilter: (MatchStatus?) -> Unit,
    onToggleFollowedOnly: () -> Unit,
    onTogglePinLeague: (SportLeague) -> Unit
) {
    val strings = appStrings
    val copy = remember(strings.language) { sheetCopyFor(strings.language) }
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val motionScheme = MaterialTheme.motionScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // Staggered entrance flag (triggers snappy spring reveal after sheet frame mounts)
    var revealed by remember { mutableStateOf(false) }
    var introDone by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        revealed = true
        delay(320L)
        introDone = true
    }

    // Smooth programmatic dismissal helper
    var isClosing by remember { mutableStateOf(false) }
    fun dismissAnimated(afterClose: () -> Unit = {}) {
        if (isClosing) return
        isClosing = true
        focusManager.clearFocus()
        scope.launch {
            sheetState.hide()
            onDismiss()
            afterClose()
        }
    }

    var leagueQuery by remember { mutableStateOf("") }
    // Quick sport category filter chip (null = show all categories)
    var activeCategory by remember { mutableStateOf<SportCategory?>(null) }
    // Track collapsed sport categories for animated accordion fold/unfold
    var collapsedCategories by remember { mutableStateOf<Set<SportCategory>>(emptySet()) }

    val leaguesByCategory = remember { SportLeague.activeLeagues.groupBy { it.category } }

    val categoryLiveTotals = remember(liveCounts) {
        SportLeague.activeCategories.associateWith { cat ->
            leaguesByCategory[cat].orEmpty().sumOf { liveCounts[it] ?: 0 }
        }
    }
    val categoryMatchTotals = remember(totalCounts) {
        SportLeague.activeCategories.associateWith { cat ->
            leaguesByCategory[cat].orEmpty().sumOf { totalCounts[it] ?: 0 }
        }
    }

    // Smart-ordered categories: sports with live action appear first, then scheduled games, then others
    val sortedCategories = remember(categoryLiveTotals, categoryMatchTotals) {
        SportLeague.activeCategories.sortedByDescending { cat ->
            val live = categoryLiveTotals[cat] ?: 0
            val total = categoryMatchTotals[cat] ?: 0
            when {
                live > 0 -> 10_000 + live
                total > 0 -> 1_000 + total
                else -> 0
            }
        }
    }

    val normalizedQuery by remember {
        derivedStateOf { leagueQuery.trim().lowercase() }
    }

    // Filtered leagues per category when searching
    val filteredLeaguesByCategory = remember(normalizedQuery, strings.language) {
        if (normalizedQuery.isEmpty()) {
            leaguesByCategory
        } else {
            leaguesByCategory.mapValues { (cat, leagues) ->
                val catMatch = cat.label.lowercase().contains(normalizedQuery) ||
                    cat.localizedLabel(strings.language).lowercase().contains(normalizedQuery) ||
                    cat.name.lowercase().contains(normalizedQuery)
                if (catMatch) {
                    leagues
                } else {
                    leagues.filter { lg ->
                        lg.id.lowercase().contains(normalizedQuery) ||
                            lg.displayName.lowercase().contains(normalizedQuery) ||
                            lg.shortName.lowercase().contains(normalizedQuery) ||
                            lg.localizedDisplayName(strings.language).lowercase().contains(normalizedQuery) ||
                            lg.sportPath.lowercase().contains(normalizedQuery) ||
                            lg.leaguePath.lowercase().contains(normalizedQuery)
                    }
                }
            }.filterValues { it.isNotEmpty() }
        }
    }

    val visibleCategories = remember(activeCategory, sortedCategories, filteredLeaguesByCategory, normalizedQuery) {
        val base = if (activeCategory == null) sortedCategories else listOf(activeCategory!!)
        if (normalizedQuery.isEmpty()) base else base.filter { it in filteredLeaguesByCategory }
    }

    val pinnedLeagues = remember(pinnedSet, liveCounts, totalCounts) {
        if (pinnedSet.isEmpty()) emptyList()
        else SportLeague.activeLeagues
            .filter { it.id in pinnedSet }
            .sortedWith(
                compareByDescending<SportLeague> { liveCounts[it] ?: 0 }
                    .thenByDescending { totalCounts[it] ?: 0 }
            )
    }

    val showPinnedSection = pinnedLeagues.isNotEmpty() &&
        activeCategory == null &&
        normalizedQuery.isEmpty()

    val hasAnyFilter = selectedLeague != SportLeague.ALL ||
        selectedStatusFilter != null ||
        showFollowedOnly ||
        activeCategory != null ||
        normalizedQuery.isNotEmpty()

    val canToggleExpandAll = activeCategory == null &&
        normalizedQuery.isEmpty() &&
        visibleCategories.size > 1
    val allCollapsed = canToggleExpandAll && visibleCategories.all { it in collapsedCategories }

    val primaryGlow = MaterialTheme.colorScheme.primary
    val tertiaryGlow = MaterialTheme.colorScheme.tertiary

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(primaryGlow.copy(alpha = 0.08f), Color.Transparent),
                            center = Offset(size.width * 0.16f, 0f),
                            radius = size.width * 0.72f
                        )
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(tertiaryGlow.copy(alpha = 0.05f), Color.Transparent),
                            center = Offset(size.width * 0.88f, size.height * 0.08f),
                            radius = size.width * 0.62f
                        )
                    )
                }
        ) {
            // 1. Staggered Header & "All" Action Pill
            SheetStaggeredEntry(
                visible = revealed,
                delayMs = 0,
                offsetYPx = 22f,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 4.dp, bottom = 10.dp)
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
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.sportsSheetHint,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    val allSelected = selectedLeague == SportLeague.ALL
                    val allInteraction = remember { MutableInteractionSource() }
                    val allPressed by allInteraction.collectIsPressedAsState()
                    val allScale by animateFloatAsState(
                        targetValue = if (allPressed) 0.92f else 1f,
                        animationSpec = motionScheme.fastSpatialSpec(),
                        label = "sheet_all_scale"
                    )
                    val allContainer by animateColorAsState(
                        targetValue = if (allSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        animationSpec = motionScheme.fastEffectsSpec(),
                        label = "sheet_all_bg"
                    )
                    val allContent by animateColorAsState(
                        targetValue = if (allSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        animationSpec = motionScheme.fastEffectsSpec(),
                        label = "sheet_all_fg"
                    )
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            dismissAnimated { onSelectLeague(SportLeague.ALL) }
                        },
                        interactionSource = allInteraction,
                        shape = CircleShape,
                        color = allContainer,
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = allScale
                                scaleY = allScale
                            }
                            .padding(vertical = 2.dp)
                    ) {
                        val sheetLocale = LocalLocale.current.platformLocale
                        Text(
                            text = String.format(sheetLocale, strings.allCountFormat, totalMatchCount),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = allContent,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        )
                    }
                }
            }

            // 2. Instant League Search Bar
            SheetStaggeredEntry(
                visible = revealed,
                delayMs = 20,
                offsetYPx = 20f,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 10.dp)
            ) {
                OutlinedTextField(
                    value = leagueQuery,
                    onValueChange = { leagueQuery = it },
                    placeholder = {
                        Text(
                            text = copy.searchLeaguesHint,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    shape = CircleShape,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = strings.searchCd,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            val matchCount = remember(filteredLeaguesByCategory) {
                                filteredLeaguesByCategory.values.sumOf { it.size }
                            }
                            AnimatedVisibility(
                                visible = normalizedQuery.isNotEmpty(),
                                enter = fadeIn(motionScheme.fastEffectsSpec()),
                                exit = fadeOut(motionScheme.fastEffectsSpec())
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (matchCount > 0) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.errorContainer
                                    }
                                ) {
                                    Text(
                                        text = "$matchCount",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (matchCount > 0) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            AnimatedVisibility(
                                visible = leagueQuery.isNotEmpty(),
                                enter = scaleIn(motionScheme.fastSpatialSpec()) + fadeIn(motionScheme.fastEffectsSpec()),
                                exit = scaleOut(motionScheme.fastSpatialSpec()) + fadeOut(motionScheme.fastEffectsSpec())
                            ) {
                                IconButton(
                                    onClick = {
                                        leagueQuery = ""
                                        focusManager.clearFocus()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = strings.clear,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sheet_search_input")
                )
            }

            // 3. Staggered Status Filter ButtonGroup with expressive width-morph feedback
            SheetStaggeredEntry(
                visible = revealed,
                delayMs = 40,
                offsetYPx = 24f,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val statusLocale = LocalLocale.current.platformLocale
                    val statusItems = listOf(
                        Triple<MatchStatus?, String, Int>(null, String.format(statusLocale, strings.statusAll, baseFilteredCount), baseFilteredCount),
                        Triple(MatchStatus.LIVE, String.format(statusLocale, strings.statusLive, statusCounts.first), statusCounts.first),
                        Triple(MatchStatus.UPCOMING, String.format(statusLocale, strings.statusUpcoming, statusCounts.second), statusCounts.second),
                        Triple(MatchStatus.FINAL, String.format(statusLocale, strings.statusFinal, statusCounts.third), statusCounts.third)
                    )
                    val statusInteractions = remember { List(statusItems.size) { MutableInteractionSource() } }
                    ButtonGroup(
                        overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState = menuState) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        statusItems.forEachIndexed { idx, (st, label, count) ->
                            val selected = selectedStatusFilter == st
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
                                        interactionSource = statusInteractions[idx],
                                        modifier = Modifier
                                            .weight(1f)
                                            .animateWidth(statusInteractions[idx])
                                            .testTag("status_filter_${st?.name?.lowercase() ?: "all"}")
                                    ) {
                                        Text(
                                            text = label,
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

                    // Contextual utility row: Followed filter + Reset Filters + Expand/Collapse All
                    AnimatedVisibility(
                        visible = followedCount > 0 || showFollowedOnly || hasAnyFilter || canToggleExpandAll,
                        enter = expandVertically(motionScheme.fastSpatialSpec()) + fadeIn(motionScheme.fastEffectsSpec()),
                        exit = shrinkVertically(motionScheme.fastSpatialSpec()) + fadeOut(motionScheme.fastEffectsSpec())
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (followedCount > 0 || showFollowedOnly) {
                                FilterChip(
                                    selected = showFollowedOnly,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleFollowedOnly()
                                    },
                                    shape = CircleShape,
                                    border = null,
                                    label = {
                                        Text(
                                            text = "${strings.followedChipPrefix} · $followedCount",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (showFollowedOnly) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.testTag("sheet_followed_toggle")
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            if (hasAnyFilter) {
                                TextButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        leagueQuery = ""
                                        activeCategory = null
                                        if (selectedStatusFilter != null) onSelectStatusFilter(null)
                                        if (showFollowedOnly) onToggleFollowedOnly()
                                        if (selectedLeague != SportLeague.ALL) onSelectLeague(SportLeague.ALL)
                                        focusManager.clearFocus()
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    modifier = Modifier.testTag("sheet_reset_filters")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RestartAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = copy.resetFilters,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (canToggleExpandAll) {
                                TextButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        collapsedCategories = if (allCollapsed) {
                                            emptySet()
                                        } else {
                                            visibleCategories.toSet()
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    modifier = Modifier.testTag("sheet_toggle_expand_all")
                                ) {
                                    Icon(
                                        imageVector = if (allCollapsed) Icons.Rounded.UnfoldMore else Icons.Rounded.UnfoldLess,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (allCollapsed) copy.expandAll else copy.collapseAll,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 4. Quick Sport Category Jump/Filter Pill Strip (smart-sorted with live sports first)
            SheetStaggeredEntry(
                visible = revealed,
                delayMs = 65,
                offsetYPx = 24f
            ) {
                val categoryRowState = rememberLazyListState()
                LazyRow(
                    state = categoryRowState,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp)
                ) {
                    item(key = "cat_all") {
                        val allLive = remember(categoryLiveTotals) { categoryLiveTotals.values.sum() }
                        CategoryFilterPill(
                            label = SportCategory.ALL.localizedLabel(strings.language),
                            icon = Icons.Rounded.Stadium,
                            selected = activeCategory == null,
                            liveCount = allLive,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeCategory = null
                                scope.launch { listState.animateScrollToItem(0) }
                            }
                        )
                    }
                    items(sortedCategories, key = { it.name }) { cat ->
                        val catLive = categoryLiveTotals[cat] ?: 0
                        val repLeague = leaguesByCategory[cat]?.firstOrNull()
                        CategoryFilterPill(
                            label = cat.localizedLabel(strings.language),
                            icon = if (repLeague != null) leagueIcon(repLeague) else Icons.Rounded.Stadium,
                            selected = activeCategory == cat,
                            liveCount = catLive,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeCategory = if (activeCategory == cat) null else cat
                                collapsedCategories = collapsedCategories - cat
                                scope.launch { listState.animateScrollToItem(0) }
                            }
                        )
                    }
                }
            }

            // 5. LazyColumn of Pinned Leagues + Animated Expandable Sport Category Sections
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 4.dp,
                    bottom = navBarBottom + 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (showPinnedSection) {
                    item(key = "pinned_quick_section", contentType = "pinned_section") {
                        SheetStaggeredEntry(
                            visible = revealed,
                            delayMs = if (introDone) 0L else 80L,
                            offsetYPx = 24f,
                            modifier = Modifier.animateItem(
                                fadeInSpec = motionScheme.fastEffectsSpec(),
                                fadeOutSpec = motionScheme.fastEffectsSpec(),
                                placementSpec = motionScheme.defaultSpatialSpec()
                            )
                        ) {
                            PinnedLeaguesSection(
                                title = copy.pinnedSectionTitle,
                                leagues = pinnedLeagues,
                                selectedLeague = selectedLeague,
                                liveCounts = liveCounts,
                                totalCounts = totalCounts,
                                onSelectLeague = { lg ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    dismissAnimated {
                                        if (lg.supportsScoreboard) onSelectLeague(lg)
                                        else onOpenNewsLeague(lg)
                                    }
                                },
                                onTogglePin = { lg ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTogglePinLeague(lg)
                                }
                            )
                        }
                    }
                }

                if (visibleCategories.isEmpty()) {
                    item(key = "empty_search_leagues") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = copy.noLeaguesFound,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(
                                onClick = {
                                    leagueQuery = ""
                                    activeCategory = null
                                }
                            ) {
                                Text(copy.clearSearch)
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = visibleCategories,
                        key = { _, cat -> cat.name },
                        contentType = { _, _ -> "sport_category" }
                    ) { catIdx, category ->
                        val catLeagues = remember(
                            category,
                            filteredLeaguesByCategory,
                            liveCounts,
                            totalCounts,
                            pinnedSet
                        ) {
                            filteredLeaguesByCategory[category].orEmpty().sortedByDescending { lg ->
                                val live = liveCounts[lg] ?: 0
                                val total = totalCounts[lg] ?: 0
                                val pinnedBonus = if (lg.id in pinnedSet) 5_000 else 0
                                when {
                                    live > 0 -> 20_000 + pinnedBonus + live
                                    lg.id in pinnedSet -> 10_000 + total
                                    total > 0 -> 1_000 + total
                                    lg.supportsScoreboard -> 100
                                    else -> 0
                                }
                            }
                        }
                        val isExpanded = activeCategory != null ||
                            normalizedQuery.isNotEmpty() ||
                            category !in collapsedCategories
                        val catLiveTotal = categoryLiveTotals[category] ?: 0
                        val catMatchTotal = categoryMatchTotals[category] ?: 0

                        SheetStaggeredEntry(
                            visible = revealed,
                            delayMs = if (introDone) 0L else (90 + (catIdx.coerceAtMost(5) * 32)).toLong(),
                            offsetYPx = if (introDone) 12f else 32f,
                            modifier = Modifier.animateItem(
                                fadeInSpec = motionScheme.fastEffectsSpec(),
                                fadeOutSpec = motionScheme.fastEffectsSpec(),
                                placementSpec = motionScheme.defaultSpatialSpec()
                            )
                        ) {
                            SportCategorySection(
                                category = category,
                                leagues = catLeagues,
                                selectedLeague = selectedLeague,
                                liveCounts = liveCounts,
                                totalCounts = totalCounts,
                                pinnedSet = pinnedSet,
                                catLiveTotal = catLiveTotal,
                                catMatchTotal = catMatchTotal,
                                isExpanded = isExpanded,
                                canCollapse = activeCategory == null && normalizedQuery.isEmpty(),
                                onToggleExpand = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    collapsedCategories = if (category in collapsedCategories) {
                                        collapsedCategories - category
                                    } else {
                                        collapsedCategories + category
                                    }
                                },
                                onSelectLeague = { lg ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    dismissAnimated {
                                        if (lg.supportsScoreboard) onSelectLeague(lg)
                                        else onOpenNewsLeague(lg)
                                    }
                                },
                                onTogglePin = { lg ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTogglePinLeague(lg)
                                }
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
private fun PinnedLeaguesSection(
    title: String,
    leagues: List<SportLeague>,
    selectedLeague: SportLeague,
    liveCounts: Map<SportLeague, Int>,
    totalCounts: Map<SportLeague, Int>,
    onSelectLeague: (SportLeague) -> Unit,
    onTogglePin: (SportLeague) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(26.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${leagues.size}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(leagues, key = { "pin_chip_${it.id}" }) { lg ->
                val isSelected = selectedLeague == lg
                val live = liveCounts[lg] ?: 0
                val total = totalCounts[lg] ?: 0
                val chipInteraction = remember { MutableInteractionSource() }
                val chipPressed by chipInteraction.collectIsPressedAsState()
                val chipScale by animateFloatAsState(
                    targetValue = if (chipPressed) 0.94f else 1f,
                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                    label = "pin_chip_scale"
                )
                Surface(
                    onClick = { onSelectLeague(lg) },
                    interactionSource = chipInteraction,
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    },
                    modifier = Modifier
                        .height(48.dp)
                        .graphicsLayer {
                            scaleX = chipScale
                            scaleY = chipScale
                        }
                        .testTag("sheet_pinned_league_${lg.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(start = 12.dp, end = 2.dp)
                    ) {
                        Icon(
                            imageVector = leagueIcon(lg),
                            contentDescription = null,
                            tint = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.size(15.dp)
                        )
                        val shortLabel = lg.localizedShortName(appStrings.language)
                        Text(
                            text = shortLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            maxLines = 1
                        )
                        if (live > 0) {
                            PulsingLiveDot(
                                size = 5.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.error
                            )
                        } else if (total > 0) {
                            Text(
                                text = "$total",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f)
                                }
                            )
                        }
                        IconButton(
                            onClick = { onTogglePin(lg) },
                            modifier = Modifier.testTag("sheet_unpin_chip_${lg.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = shortLabel,
                                tint = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f)
                                },
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetStaggeredEntry(
    visible: Boolean,
    delayMs: Long,
    offsetYPx: Float,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val progress = remember { Animatable(if (delayMs == 0L && offsetYPx <= 14f) 1f else 0f) }
    LaunchedEffect(visible) {
        if (visible && progress.value < 1f) {
            if (delayMs > 0) delay(delayMs)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }
    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p.coerceIn(0f, 1f)
            translationY = (1f - p) * offsetYPx
            val s = 0.97f + (0.03f * p)
            scaleX = s
            scaleY = s
        }
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CategoryFilterPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    liveCount: Int,
    onClick: () -> Unit
) {
    val motionScheme = MaterialTheme.motionScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "cat_pill_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "cat_pill_bg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "cat_pill_fg"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .height(48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            )
    ) {
        Surface(
            shape = CircleShape,
            color = bgColor,
            modifier = Modifier
                .height(36.dp)
                .animateContentSize(animationSpec = motionScheme.fastSpatialSpec())
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 13.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = fgColor,
                    maxLines = 1
                )
                if (liveCount > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        PulsingLiveDot(
                            size = 5.dp,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "$liveCount",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SportCategorySection(
    category: SportCategory,
    leagues: List<SportLeague>,
    selectedLeague: SportLeague,
    liveCounts: Map<SportLeague, Int>,
    totalCounts: Map<SportLeague, Int>,
    pinnedSet: Set<String>,
    catLiveTotal: Int,
    catMatchTotal: Int,
    isExpanded: Boolean,
    canCollapse: Boolean,
    onToggleExpand: () -> Unit,
    onSelectLeague: (SportLeague) -> Unit,
    onTogglePin: (SportLeague) -> Unit
) {
    val strings = appStrings
    val motionScheme = MaterialTheme.motionScheme
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "category_chevron_rot"
    )
    val repLeague = leagues.firstOrNull()
    val hasSelectedInCat = leagues.any { it == selectedLeague }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Collapsible Sport Category Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .then(
                    if (canCollapse) Modifier.clickable(onClick = onToggleExpand) else Modifier
                )
                .padding(horizontal = 6.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (hasSelectedInCat) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                },
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (repLeague != null) leagueIcon(repLeague) else Icons.Rounded.Stadium,
                        contentDescription = null,
                        tint = if (hasSelectedInCat) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = category.localizedLabel(strings.language),
                style = MaterialTheme.typography.titleSmall,
                color = if (hasSelectedInCat) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (catLiveTotal > 0) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        PulsingLiveDot(size = 5.dp)
                        Text(
                            text = "$catLiveTotal",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
            } else if (catMatchTotal > 0) {
                Text(
                    text = "$catMatchTotal",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier.padding(end = 6.dp)
                )
            }
            if (canCollapse) {
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = chevronRotation }
                )
            }
        }

        // Animated Accordion Content
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(
                animationSpec = motionScheme.defaultSpatialSpec(),
                expandFrom = Alignment.Top
            ) + fadeIn(animationSpec = motionScheme.fastEffectsSpec()),
            exit = shrinkVertically(
                animationSpec = motionScheme.fastSpatialSpec(),
                shrinkTowards = Alignment.Top
            ) + fadeOut(animationSpec = motionScheme.fastEffectsSpec())
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
            ) {
                leagues.forEachIndexed { idx, lg ->
                    val selected = selectedLeague == lg
                    val live = liveCounts[lg] ?: 0
                    val total = totalCounts[lg] ?: 0
                    val isPinned = lg.id in pinnedSet
                    AnimatedLeagueRow(
                        league = lg,
                        shape = segmentedListItemShape(idx, leagues.size),
                        selected = selected,
                        liveCount = live,
                        totalCount = total,
                        isPinned = isPinned,
                        onClick = { onSelectLeague(lg) },
                        onTogglePin = { onTogglePin(lg) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AnimatedLeagueRow(
    league: SportLeague,
    shape: RoundedCornerShape,
    selected: Boolean,
    liveCount: Int,
    totalCount: Int,
    isPinned: Boolean,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    testTagPrefix: String = "sheet_league_"
) {
    val strings = appStrings
    val motionScheme = MaterialTheme.motionScheme
    val rowInteraction = remember { MutableInteractionSource() }
    val rowPressed by rowInteraction.collectIsPressedAsState()
    val rowScale by animateFloatAsState(
        targetValue = if (rowPressed) 0.97f else 1f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "league_row_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "league_row_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "league_row_fg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "league_row_icon"
    )

    // Expressive Pin tilt & punch bounce animation
    val pinRotation by animateFloatAsState(
        targetValue = if (isPinned) 0f else 38f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "pin_rotation"
    )
    val pinTint by animateColorAsState(
        targetValue = if (isPinned) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f)
        },
        animationSpec = motionScheme.fastEffectsSpec(),
        label = "pin_tint"
    )
    val pinPunch = remember { Animatable(1f) }
    var lastPinState by remember { mutableStateOf(isPinned) }
    LaunchedEffect(isPinned) {
        if (isPinned != lastPinState) {
            lastPinState = isPinned
            pinPunch.snapTo(1f)
            pinPunch.animateTo(
                targetValue = if (isPinned) 1.32f else 0.82f,
                animationSpec = spring(stiffness = Spring.StiffnessHigh)
            )
            pinPunch.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.5f,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val badgeText = when {
        !league.supportsScoreboard -> strings.badgeNewsOnly
        liveCount > 0 -> "$liveCount LIVE"
        totalCount > 0 -> "$totalCount"
        else -> strings.badgeOffseason
    }

    Surface(
        onClick = onClick,
        interactionSource = rowInteraction,
        shape = shape,
        color = bgColor,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = rowScale
                scaleY = rowScale
            }
            .testTag("${testTagPrefix}${league.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
        ) {
            Icon(
                imageVector = leagueIcon(league),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = league.localizedDisplayName(strings.language),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            AnimatedVisibility(
                visible = selected,
                enter = scaleIn(motionScheme.fastSpatialSpec()) + fadeIn(motionScheme.fastEffectsSpec()),
                exit = scaleOut(motionScheme.fastSpatialSpec()) + fadeOut(motionScheme.fastEffectsSpec())
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(16.dp)
                )
            }
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (liveCount > 0) FontWeight.Bold else FontWeight.Medium,
                color = when {
                    !league.supportsScoreboard -> MaterialTheme.colorScheme.tertiary
                    liveCount > 0 -> MaterialTheme.colorScheme.error
                    totalCount > 0 -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                },
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            if (league.supportsScoreboard) {
                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.testTag("sheet_pin_${league.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = league.shortName,
                        tint = pinTint,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer {
                                rotationZ = pinRotation
                                scaleX = pinPunch.value
                                scaleY = pinPunch.value
                            }
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(10.dp))
            }
        }
    }
}
