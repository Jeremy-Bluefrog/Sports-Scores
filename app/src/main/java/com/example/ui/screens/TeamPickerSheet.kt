package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FavoriteTeam
import com.example.data.model.MatchItem
import com.example.data.model.SportLeague
import com.example.data.model.TeamDirectoryEntry
import com.example.data.model.TeamInfo
import com.example.ui.components.RegionPickerSheet
import com.example.ui.components.RegionRecommendationChip
import com.example.ui.components.TeamLogoBadge
import com.example.ui.components.contrastOnAccent
import com.example.ui.components.readableTeamAccent
import com.example.ui.components.segmentedListItemShape
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.extraStrings
import com.example.ui.i18n.localizedShortName
import com.example.ui.viewmodel.TeamPickerUiState
import com.example.util.RegionUiState
import com.example.util.SportRegion
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TeamPickerSheet(
    pickerState: TeamPickerUiState,
    matches: List<MatchItem>,
    favoriteTeams: List<FavoriteTeam>,
    onPreloadTeams: (Boolean) -> Unit,
    onSearchQueryChange: (String, Boolean) -> Unit,
    onClearSearch: () -> Unit,
    onToggleFavoriteTeam: (
        teamId: String,
        leagueId: String,
        name: String,
        abbreviation: String,
        logoUrl: String?,
        colorHex: String?
    ) -> Unit,
    onRemoveFavoriteTeam: (String) -> Unit,
    onPreviewTeamSchedule: (FavoriteTeam) -> Unit,
    regionState: RegionUiState = RegionUiState(),
    onSelectRegion: (SportRegion?) -> Unit = {},
    onLocateRegion: () -> Unit = {},
    onLocationPermissionDenied: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val strings = appStrings
    val extra = extraStrings
    val locale = LocalLocale.current.platformLocale
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val motion = MaterialTheme.motionScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showRegionPicker by remember { mutableStateOf(false) }

    val favKeys = remember(favoriteTeams) { favoriteTeams.map { it.teamKey }.toSet() }
    val query = pickerState.searchQuery
    val trimmedQuery = query.trim()
    val isSearchMode = trimmedQuery.isNotEmpty()
    val recommendedLeagues = remember(pickerState.recommendedLeagues, regionState.activeRegion) {
        pickerState.recommendedLeagues.ifEmpty { regionState.activeRegion.teamDirectoryLeagues }
    }

    LaunchedEffect(Unit) {
        onPreloadTeams(false)
    }

    // Unified pool of all real teams across recommended regional leagues + active scoreboard matches (no sport switching needed).
    // Intentionally excludes live favKeys from sort order so rows never jump under the user's thumb while toggling.
    val allKnownTeams = remember(pickerState.teamsByLeague, matches, locale, recommendedLeagues) {
        val byKey = LinkedHashMap<String, TeamDirectoryEntry>()
        val leaguePriority = recommendedLeagues.withIndex().associate { (idx, lg) -> lg to idx }
        // Prefer scoreboard teams first so today's teams always appear immediately.
        for (m in matches) {
            if (m.league.isIndividual) continue
            for (t in listOf(m.awayTeam, m.homeTeam)) {
                if (t.id.isBlank()) continue
                val key = "${m.league.id}_${t.id}"
                byKey.putIfAbsent(
                    key,
                    TeamDirectoryEntry(
                        teamId = t.id,
                        league = m.league,
                        name = t.name,
                        shortName = t.shortName,
                        abbreviation = t.abbreviation,
                        logoUrl = t.logoUrl,
                        colorHex = t.colorHex
                    )
                )
            }
        }
        pickerState.teamsByLeague.values.forEach { list ->
            for (entry in list) {
                byKey.putIfAbsent(entry.teamKey, entry)
            }
        }
        byKey.values.sortedWith(
            compareBy<TeamDirectoryEntry>(
                { leaguePriority[it.league] ?: 99 },
                { it.name.lowercase(locale) }
            )
        )
    }

    // Unified global search results: ESPN live cross-league results + instant local matches.
    val searchResults = remember(
        trimmedQuery,
        pickerState.searchResults,
        pickerState.translatedQuery,
        allKnownTeams,
        locale
    ) {
        if (trimmedQuery.isEmpty()) {
            emptyList()
        } else {
            val qLower = trimmedQuery.lowercase(locale)
            val tLower = pickerState.translatedQuery?.trim()?.lowercase(locale)
            val byKey = LinkedHashMap<String, TeamDirectoryEntry>()

            for (entry in pickerState.searchResults) {
                byKey[entry.teamKey] = entry
            }

            fun matchesQuery(entry: TeamDirectoryEntry, needle: String): Boolean {
                if (needle.isEmpty()) return false
                return entry.name.lowercase(locale).contains(needle) ||
                    entry.shortName.lowercase(locale).contains(needle) ||
                    entry.abbreviation.lowercase(locale).contains(needle) ||
                    entry.league.shortName.lowercase(locale).contains(needle) ||
                    entry.league.displayName.lowercase(locale).contains(needle)
            }

            for (entry in allKnownTeams) {
                if (entry.teamKey in byKey) continue
                if (matchesQuery(entry, qLower) || (tLower != null && matchesQuery(entry, tLower))) {
                    byKey[entry.teamKey] = entry
                }
            }

            fun rank(entry: TeamDirectoryEntry): Int {
                val abbr = entry.abbreviation.lowercase(locale)
                val name = entry.name.lowercase(locale)
                val short = entry.shortName.lowercase(locale)
                val needle = tLower ?: qLower
                return when {
                    abbr == qLower || abbr == needle -> 0
                    short == qLower || short == needle || name == qLower || name == needle -> 1
                    short.startsWith(needle) || name.startsWith(needle) || abbr.startsWith(qLower) -> 2
                    else -> 3
                }
            }

            byKey.values.sortedWith(
                compareBy<TeamDirectoryEntry>({ rank(it) }, { it.name.lowercase(locale) })
            )
        }
    }

    val resultsListState = rememberLazyListState()
    LaunchedEffect(resultsListState.isScrollInProgress) {
        if (resultsListState.isScrollInProgress) {
            focusManager.clearFocus()
        }
    }

    val handleDismiss: () -> Unit = {
        onClearSearch()
        onDismiss()
    }

    ModalBottomSheet(
        onDismissRequest = handleDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.testTag("team_picker_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = extra.teamPickerTitle,
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        text = extra.teamPickerSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        handleDismiss()
                    },
                    shapes = ButtonDefaults.shapes(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("team_picker_done_button")
                ) {
                    if (favoriteTeams.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = String.format(locale, extra.teamPickerDoneFormat, favoriteTeams.size),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Unified Global Search Bar (no sport/league switcher needed)
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                TextField(
                    value = query,
                    onValueChange = { onSearchQueryChange(it, false) },
                    placeholder = {
                        Text(
                            text = extra.teamSearchGlobalPlaceholder,
                            maxLines = 2,
                            overflow = TextOverflow.Visible
                        )
                    },
                    singleLine = true,
                    shape = CircleShape,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = if (isSearchMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onClearSearch()
                                },
                                shapes = IconButtonDefaults.shapes(),
                                modifier = Modifier.testTag("team_picker_search_clear")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = extra.clearSearchCd)
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            if (trimmedQuery.isNotEmpty()) {
                                onSearchQueryChange(trimmedQuery, true)
                            }
                        }
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("team_picker_search_input")
                )
                AnimatedVisibility(
                    visible = pickerState.isSearching || (!isSearchMode && pickerState.isLoading && allKnownTeams.isNotEmpty()),
                    enter = expandVertically(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                    exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ContainedLoadingIndicator(
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("team_search_progress")
                        )
                    }
                }
            }

            // Location-based league recommendation chip (tap to locate or switch region)
            AnimatedVisibility(
                visible = !isSearchMode,
                enter = expandVertically(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
            ) {
                RegionRecommendationChip(
                    regionState = regionState,
                    leagues = recommendedLeagues,
                    onClick = { showRegionPicker = true },
                    testTag = "team_picker_region_chip",
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)
                )
            }

            // Currently followed teams quick strip (always visible when empty search)
            AnimatedVisibility(
                visible = !isSearchMode && favoriteTeams.isNotEmpty(),
                enter = expandVertically(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
            ) {
                Column(modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)) {
                    Text(
                        text = String.format(locale, extra.teamPickerSelectedSectionFormat, favoriteTeams.size),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(favoriteTeams.distinctBy { it.teamKey }, key = { it.teamKey }, contentType = { "favorite_team_chip" }) { fav ->
                            val teamAccent = readableTeamAccent(fav.colorHex, MaterialTheme.colorScheme.primary)
                            val teamModel = remember(fav) {
                                TeamInfo(
                                    id = fav.teamId,
                                    name = fav.name,
                                    shortName = fav.name,
                                    abbreviation = fav.abbreviation,
                                    logoUrl = fav.logoUrl,
                                    colorHex = fav.colorHex,
                                    record = "",
                                    score = 0,
                                    scoreText = ""
                                )
                            }
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onRemoveFavoriteTeam(fav.teamKey)
                                },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 48.dp)
                                    .animateItem(
                                        fadeInSpec = motion.fastEffectsSpec(),
                                        fadeOutSpec = motion.fastEffectsSpec(),
                                        placementSpec = motion.fastSpatialSpec()
                                    )
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .drawBehind {
                                            drawRect(teamAccent.copy(alpha = 0.16f))
                                        }
                                        .padding(start = 8.dp, end = 8.dp, top = 6.dp, bottom = 6.dp)
                                ) {
                                    TeamLogoBadge(team = teamModel, size = 24.dp)
                                    Text(
                                        text = fav.abbreviation.ifBlank { fav.name },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Visible
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = String.format(locale, extra.teamPickerRemoveCdFormat, fav.name),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Results header in Search mode (with translated query pill)
            AnimatedVisibility(
                visible = isSearchMode,
                enter = expandVertically(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                exit = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (pickerState.isSearching && searchResults.isEmpty()) {
                            extra.teamSearchSearching
                        } else {
                            String.format(locale, extra.teamSearchResultsHeaderFormat, searchResults.size)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val translated = pickerState.translatedQuery
                    if (!translated.isNullOrBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = String.format(locale, extra.teamSearchTranslatedBadgeFormat, translated),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    maxLines = 2,
                                    overflow = TextOverflow.Visible
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val displayedTeams = (if (isSearchMode) searchResults else allKnownTeams).distinctBy { it.teamKey }
            val showLoading = if (isSearchMode) pickerState.isSearching && displayedTeams.isEmpty()
                else pickerState.isLoading && displayedTeams.isEmpty()
            val showError = if (isSearchMode) pickerState.searchError != null && displayedTeams.isEmpty()
                else pickerState.errorMessage != null && displayedTeams.isEmpty()

            when {
                showLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        ContainedLoadingIndicator(modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (isSearchMode) extra.teamSearchSearching else extra.teamPickerLoading,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                showError -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WifiOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isSearchMode) extra.teamSearchError else extra.teamPickerLoadError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FilledTonalButton(
                            onClick = {
                                if (isSearchMode) onSearchQueryChange(trimmedQuery, true)
                                else onPreloadTeams(true)
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(extra.reloadAction)
                        }
                    }
                }

                displayedTeams.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = String.format(locale, extra.teamPickerEmptySearchFormat, trimmedQuery),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = extra.teamSearchEmptyHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        state = resultsListState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        itemsIndexed(
                            items = displayedTeams,
                            key = { _, team -> team.teamKey },
                            contentType = { _, _ -> "team_picker_row" }
                        ) { index, entry ->
                            val isSelected = entry.teamKey in favKeys
                            TeamPickerRow(
                                entry = entry,
                                isSelected = isSelected,
                                shape = segmentedListItemShape(index, displayedTeams.size),
                                leagueShortLabel = entry.league.localizedShortName(strings.language),
                                scheduleCd = extra.teamSearchPreviewScheduleCd,
                                onPreviewSchedule = {
                                    onPreviewTeamSchedule(
                                        FavoriteTeam(
                                            teamKey = entry.teamKey,
                                            teamId = entry.teamId,
                                            leagueId = entry.league.id,
                                            name = entry.name,
                                            abbreviation = entry.abbreviation,
                                            logoUrl = entry.logoUrl,
                                            colorHex = entry.colorHex
                                        )
                                    )
                                },
                                onClick = {
                                    haptic.performHapticFeedback(
                                        if (isSelected) HapticFeedbackType.TextHandleMove else HapticFeedbackType.LongPress
                                    )
                                    onToggleFavoriteTeam(
                                        entry.teamId,
                                        entry.league.id,
                                        entry.name,
                                        entry.abbreviation,
                                        entry.logoUrl,
                                        entry.colorHex
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showRegionPicker) {
        RegionPickerSheet(
            regionState = regionState,
            onSelectRegion = onSelectRegion,
            onLocateWithPermission = onLocateRegion,
            onLocationPermissionDenied = onLocationPermissionDenied,
            onDismiss = { showRegionPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TeamPickerRow(
    entry: TeamDirectoryEntry,
    isSelected: Boolean,
    shape: RoundedCornerShape,
    leagueShortLabel: String,
    scheduleCd: String,
    onPreviewSchedule: () -> Unit,
    onClick: () -> Unit
) {
    val motion = MaterialTheme.motionScheme
    val teamAccent = readableTeamAccent(entry.colorHex, MaterialTheme.colorScheme.primary)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = motion.fastSpatialSpec(),
        label = "picker_row_scale"
    )
    val rowBg by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = motion.fastEffectsSpec(),
        label = "picker_row_bg"
    )
    val actionBg by animateColorAsState(
        targetValue = if (isSelected) teamAccent else MaterialTheme.colorScheme.surfaceContainerHighest,
        animationSpec = motion.fastEffectsSpec(),
        label = "picker_action_bg"
    )
    val actionFg by animateColorAsState(
        targetValue = if (isSelected) contrastOnAccent(teamAccent) else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = motion.fastEffectsSpec(),
        label = "picker_action_fg"
    )
    val teamModel = remember(entry) {
        TeamInfo(
            id = entry.teamId,
            name = entry.name,
            shortName = entry.shortName,
            abbreviation = entry.abbreviation,
            logoUrl = entry.logoUrl,
            colorHex = entry.colorHex,
            record = "",
            score = 0,
            scoreText = ""
        )
    }

    Surface(
        shape = shape,
        color = rowBg,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .toggleable(
                value = isSelected,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                role = Role.Checkbox,
                onValueChange = { onClick() }
            )
            .testTag("team_picker_item_${entry.teamKey}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isSelected) {
                        Modifier.drawBehind {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        teamAccent.copy(alpha = 0.16f),
                                        Color.Transparent
                                    )
                                )
                            )
                        }
                    } else {
                        Modifier
                    }
                )
                .heightIn(min = 66.dp)
                .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 28.dp)
                    .clip(CircleShape)
                    .background(teamAccent.copy(alpha = if (isSelected) 1f else 0.45f))
            )
            TeamLogoBadge(team = teamModel, size = 40.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Visible
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.abbreviation,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                    ) {
                        Text(
                            text = leagueShortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            IconButton(
                onClick = onPreviewSchedule,
                shapes = IconButtonDefaults.shapes(),
                modifier = Modifier.testTag("team_picker_schedule_${entry.teamKey}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = scheduleCd,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(actionBg)
            ) {
                AnimatedContent(
                    targetState = isSelected,
                    transitionSpec = {
                        (scaleIn(motion.fastSpatialSpec(), initialScale = 0.65f) + fadeIn(motion.fastEffectsSpec()))
                            .togetherWith(scaleOut(motion.fastSpatialSpec(), targetScale = 0.6f) + fadeOut(motion.fastEffectsSpec()))
                    },
                    label = "picker_check_icon"
                ) { checked ->
                    Icon(
                        imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Add,
                        contentDescription = null,
                        tint = actionFg,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
