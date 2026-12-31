package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.model.AlertSettings
import com.example.data.model.MatchStatus
import com.example.data.model.TeamScheduleGame
import com.example.ui.components.contrastOnAccent
import com.example.ui.components.readableTeamAccent
import com.example.ui.components.segmentedListItemShape
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.extraStrings
import com.example.ui.i18n.localizedDisplayName
import com.example.ui.theme.ClockMonoStyle
import com.example.ui.viewmodel.TeamScheduleUiState
import com.example.util.CalendarIntentHelper

@Composable
fun BorderlessSearchField(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val extra = extraStrings
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.height(48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = 16.dp, end = if (query.isNotEmpty()) 2.dp else 16.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 2,
                        overflow = TextOverflow.Visible
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Search),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = placeholder }
                        .testTag(testTag)
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    shapes = IconButtonDefaults.shapes()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = extra.clearSearchCd,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun QuietHoursSettingsCard(
    settings: AlertSettings,
    enabled: Boolean,
    shape: Shape,
    onUpdate: ((AlertSettings) -> AlertSettings) -> Unit
) {
    val extra = extraStrings
    val locale = LocalLocale.current.platformLocale
    val startHours = listOf(21, 22, 23, 0, 1)
    val endHours = listOf(6, 7, 8, 9, 10)

    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = settings.quietHoursEnabled,
                        enabled = enabled,
                        role = Role.Switch,
                        onValueChange = { checked -> onUpdate { it.copy(quietHoursEnabled = checked) } }
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (settings.quietHoursEnabled && enabled) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = null,
                            tint = if (settings.quietHoursEnabled && enabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = extra.quietHoursTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                    )
                    Text(
                        text = if (settings.quietHoursEnabled) {
                            String.format(
                                locale,
                                extra.quietHoursActiveFormat,
                                settings.quietStartHour,
                                settings.quietEndHour
                            )
                        } else {
                            extra.quietHoursSub
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.quietHoursEnabled,
                    enabled = enabled,
                    onCheckedChange = null,
                    thumbContent = if (settings.quietHoursEnabled) {
                        { Icon(Icons.Rounded.Check, null, modifier = Modifier.size(16.dp)) }
                    } else null
                )
            }

            if (settings.quietHoursEnabled && enabled) {
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(extra.quietHoursStart, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        startHours.forEach { h ->
                            val selected = settings.quietStartHour == h
                            ToggleButton(
                                checked = selected,
                                onCheckedChange = { onUpdate { it.copy(quietStartHour = h) } },
                                shapes = ToggleButtonDefaults.shapesFor(36.dp),
                                colors = ToggleButtonDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    checkedContainerColor = MaterialTheme.colorScheme.primary,
                                    checkedContentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = String.format(locale, "%02d:00", h),
                                    style = ClockMonoStyle
                                )
                            }
                        }
                    }
                    Text(extra.quietHoursEnd, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        endHours.forEach { h ->
                            val selected = settings.quietEndHour == h
                            ToggleButton(
                                checked = selected,
                                onCheckedChange = { onUpdate { it.copy(quietEndHour = h) } },
                                shapes = ToggleButtonDefaults.shapesFor(36.dp),
                                colors = ToggleButtonDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    checkedContainerColor = MaterialTheme.colorScheme.primary,
                                    checkedContentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = String.format(locale, "%02d:00", h),
                                    style = ClockMonoStyle
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ReminderLeadTimeCard(
    reminderLeadMinutes: Int,
    shape: Shape,
    onSelectMinutes: (Int) -> Unit
) {
    val extra = extraStrings
    val locale = LocalLocale.current.platformLocale
    val options = listOf(15, 30, 60).map { it to String.format(locale, extra.minutesOptionFormat, it) }
    val interactions = remember { List(options.size) { MutableInteractionSource() } }
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Schedule, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = extra.reminderLeadTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = extra.reminderLeadSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            ButtonGroup(
                modifier = Modifier.fillMaxWidth(),
                overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState = menuState) }
            ) {
                options.forEachIndexed { idx, (min, label) ->
                    val selected = reminderLeadMinutes == min
                    customItem(
                        buttonGroupContent = {
                            ToggleButton(
                                checked = selected,
                                onCheckedChange = { if (it) onSelectMinutes(min) },
                                shapes = when (idx) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                },
                                colors = ToggleButtonDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                interactionSource = interactions[idx],
                                modifier = Modifier.weight(1f).animateWidth(interactions[idx])
                            ) {
                                Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 2, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        },
                        menuContent = { menu ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    onSelectMinutes(min)
                                    menu.dismiss()
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UnifiedTeamScheduleSheet(
    teamScheduleState: TeamScheduleUiState,
    favoriteTeamKeys: Set<String>,
    reminderLeadMinutes: Int = 30,
    onCloseTeamSchedule: () -> Unit,
    onToggleFavoriteTeam: (teamId: String, leagueId: String, name: String, abbr: String, logoUrl: String?, colorHex: String?) -> Unit,
    onOpenMatch: (String) -> Unit
) {
    val strings = appStrings
    val extra = extraStrings
    val context = LocalContext.current
    val selectedRow = teamScheduleState.row ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val info = teamScheduleState.info
    val league = teamScheduleState.league
    val teamKey = "${league.id}_${selectedRow.teamId}"
    val isFav = teamKey in favoriteTeamKeys
    val teamAccent = readableTeamAccent(info?.colorHex, MaterialTheme.colorScheme.primary)
    var sheetTab by remember(selectedRow.teamId) { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onCloseTeamSchedule,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(teamAccent.copy(alpha = 0.24f), Color.Transparent)))
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
                        modifier = Modifier.size(56.dp)
                    ) {
                        val logoUrl = info?.logoUrl ?: selectedRow.logoUrl
                        Box(contentAlignment = Alignment.Center) {
                            if (!logoUrl.isNullOrBlank()) {
                                val logoContext = LocalContext.current
                                val logoRequest = remember(logoUrl, logoContext) {
                                    ImageRequest.Builder(logoContext)
                                        .data(logoUrl).size(160).crossfade(150)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCachePolicy(CachePolicy.ENABLED).build()
                                }
                                AsyncImage(
                                    model = logoRequest,
                                    contentDescription = selectedRow.teamName,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize().padding(8.dp)
                                )
                            } else {
                                Text(selectedRow.abbreviation.take(3), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = info?.teamName ?: selectedRow.teamName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Visible
                        )
                        val rankPrefix = if (selectedRow.rank > 0) "#${selectedRow.rank} · " else ""
                        val sub = listOfNotNull(
                            info?.standingSummary?.takeIf { it.isNotBlank() } ?: "$rankPrefix${league.localizedDisplayName(strings.language)}",
                            info?.record?.takeIf { it.isNotBlank() }
                        ).joinToString(" · ")
                        Text(sub, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                    }
                    FilledTonalIconToggleButton(
                        checked = isFav,
                        onCheckedChange = {
                            onToggleFavoriteTeam(
                                selectedRow.teamId, league.id,
                                info?.teamName ?: selectedRow.teamName,
                                info?.teamAbbr ?: selectedRow.abbreviation,
                                info?.logoUrl ?: selectedRow.logoUrl,
                                info?.colorHex
                            )
                        },
                        shapes = IconButtonDefaults.toggleableShapes(),
                        colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                            checkedContainerColor = teamAccent,
                            checkedContentColor = contrastOnAccent(teamAccent)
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
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 36.dp), contentAlignment = Alignment.Center) {
                        ContainedLoadingIndicator(indicatorColor = teamAccent)
                    }
                }
                teamScheduleState.errorMessage != null -> {
                    Text(
                        text = teamScheduleState.errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                    )
                }
                info != null -> {
                    val tabTitles = listOf(extra.tabUpcomingSchedule, extra.tabRecentResults, extra.tabRosterInjuries)
                    val tabInteractions = remember(tabTitles.size) { List(tabTitles.size) { MutableInteractionSource() } }
                    ButtonGroup(
                        modifier = Modifier.fillMaxWidth(),
                        overflowIndicator = { menuState -> ButtonGroupDefaults.OverflowIndicator(menuState = menuState) }
                    ) {
                        tabTitles.forEachIndexed { idx, label ->
                            val selected = sheetTab == idx
                            customItem(
                                buttonGroupContent = {
                                    ToggleButton(
                                        checked = selected,
                                        onCheckedChange = { if (it) sheetTab = idx },
                                        shapes = when (idx) {
                                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                            tabTitles.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                        },
                                        colors = ToggleButtonDefaults.colors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            checkedContainerColor = teamAccent,
                                            checkedContentColor = contrastOnAccent(teamAccent)
                                        ),
                                        interactionSource = tabInteractions[idx],
                                        modifier = Modifier
                                            .weight(1f)
                                            .animateWidth(tabInteractions[idx])
                                    ) {
                                        Text(
                                            text = label,
                                            style = if (selected) {
                                                MaterialTheme.typography.labelMediumEmphasized
                                            } else {
                                                MaterialTheme.typography.labelMedium
                                            },
                                            maxLines = 2,
                                            overflow = TextOverflow.Visible
                                        )
                                    }
                                },
                                menuContent = { menu ->
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            sheetTab = idx
                                            menu.dismiss()
                                        }
                                    )
                                }
                            )
                        }
                    }

                    when (sheetTab) {
                        0 -> {
                            if (info.upcomingGames.isEmpty()) {
                                Text(extra.noUpcomingGames, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp))
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    info.upcomingGames.forEachIndexed { idx, g ->
                                        UnifiedScheduleGameRow(
                                            game = g,
                                            teamAccent = teamAccent,
                                            shape = segmentedListItemShape(idx, info.upcomingGames.size),
                                            onAddToCalendar = {
                                                CalendarIntentHelper.addMatchReminder(
                                                    context = context,
                                                    title = "${info.teamName} ${if (g.isHome) "vs" else "@"} ${g.opponentName}",
                                                    description = "${league.localizedDisplayName(strings.language)} · ${g.dateLabel}",
                                                    location = g.venue,
                                                    startTimeMillis = g.startTimeMillis,
                                                    reminderLeadMinutes = reminderLeadMinutes
                                                )
                                            },
                                            onClick = {
                                                onCloseTeamSchedule()
                                                onOpenMatch(g.matchId)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        1 -> {
                            if (info.recentGames.isEmpty()) {
                                Text(extra.noRecentGames, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp))
                            } else {
                                val formBadges = info.recentGames.take(5).filter { it.outcome.isNotBlank() }
                                if (formBadges.isNotEmpty()) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Icon(Icons.Rounded.History, null, tint = teamAccent, modifier = Modifier.size(16.dp))
                                        Text(extra.recentFormLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            formBadges.forEach { g ->
                                                val bg = when (g.outcome) { "W" -> MaterialTheme.colorScheme.primary; "L" -> MaterialTheme.colorScheme.error; else -> MaterialTheme.colorScheme.surfaceContainerHighest }
                                                val fg = when (g.outcome) { "W" -> MaterialTheme.colorScheme.onPrimary; "L" -> MaterialTheme.colorScheme.onError; else -> MaterialTheme.colorScheme.onSurface }
                                                Surface(shape = CircleShape, color = bg) {
                                                    Text(g.outcome, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = fg, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    info.recentGames.forEachIndexed { idx, g ->
                                        UnifiedScheduleGameRow(
                                            game = g,
                                            teamAccent = teamAccent,
                                            shape = segmentedListItemShape(idx, info.recentGames.size),
                                            onAddToCalendar = null,
                                            onClick = {
                                                onCloseTeamSchedule()
                                                onOpenMatch(g.matchId)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        else -> TeamRosterAndInjuriesSection(players = info.rosterPlayers, injuries = info.injuries, teamAccent = teamAccent)
                    }
                }
            }
        }
    }
}

@Composable
private fun UnifiedScheduleGameRow(
    game: TeamScheduleGame,
    teamAccent: Color,
    shape: RoundedCornerShape,
    onAddToCalendar: (() -> Unit)?,
    onClick: () -> Unit
) {
    Surface(onClick = onClick, shape = shape, color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = if (onAddToCalendar != null) 4.dp else 14.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            var oppLogoFailed by remember(game.opponentLogoUrl) { mutableStateOf(false) }
            if (!game.opponentLogoUrl.isNullOrBlank() && !oppLogoFailed) {
                val oppContext = LocalContext.current
                val oppRequest = remember(game.opponentLogoUrl, oppContext) {
                    ImageRequest.Builder(oppContext).data(game.opponentLogoUrl).size(96).crossfade(150).memoryCachePolicy(CachePolicy.ENABLED).diskCachePolicy(CachePolicy.ENABLED).build()
                }
                AsyncImage(model = oppRequest, contentDescription = game.opponentName, onError = { oppLogoFailed = true }, contentScale = ContentScale.Fit, modifier = Modifier.size(28.dp))
            } else {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest, modifier = Modifier.size(28.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(game.opponentAbbr.take(3), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${if (game.isHome) "vs" else "@"} ${game.opponentName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Visible)
                val meta = listOf(game.dateLabel, game.venue).filter { it.isNotBlank() }.joinToString(" · ")
                Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Visible)
            }
            if (game.outcome.isNotBlank()) {
                val bg = when (game.outcome) { "W" -> MaterialTheme.colorScheme.primaryContainer; "L" -> MaterialTheme.colorScheme.errorContainer; else -> MaterialTheme.colorScheme.surfaceContainerHighest }
                val fg = when (game.outcome) { "W" -> MaterialTheme.colorScheme.onPrimaryContainer; "L" -> MaterialTheme.colorScheme.onErrorContainer; else -> MaterialTheme.colorScheme.onSurface }
                Surface(shape = CircleShape, color = bg) {
                    Text("${game.outcome}  ${game.scoreText}", style = ClockMonoStyle, fontWeight = FontWeight.Bold, color = fg, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            } else {
                if (game.status == MatchStatus.LIVE) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.errorContainer) {
                        Text("LIVE", style = ClockMonoStyle, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
                if (onAddToCalendar != null) {
                    val extra = extraStrings
                    FilledTonalIconButton(
                        onClick = onAddToCalendar,
                        shapes = IconButtonDefaults.shapes()
                    ) {
                        Icon(Icons.Rounded.Event, contentDescription = extra.addToCalendarCd, tint = teamAccent, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
