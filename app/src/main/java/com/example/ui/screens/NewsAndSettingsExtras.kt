package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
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
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AlertSettings
import com.example.data.model.MatchStatus
import com.example.data.model.TeamScheduleGame
import com.example.data.model.UserMatchPick
import com.example.ui.components.readableTeamAccent
import com.example.ui.components.segmentedListItemShape
import com.example.ui.i18n.appStrings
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
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.height(48.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "清除搜尋",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuietHoursSettingsCard(
    settings: AlertSettings,
    enabled: Boolean,
    shape: Shape,
    onUpdate: ((AlertSettings) -> AlertSettings) -> Unit
) {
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
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (settings.quietHoursEnabled && enabled) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    modifier = Modifier.size(38.dp)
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
                        text = "勿擾時段",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                    )
                    Text(
                        text = if (settings.quietHoursEnabled) {
                            String.format(
                                LocalLocale.current.platformLocale,
                                "%02d:00 – %02d:00 暫停即時得分推播",
                                settings.quietStartHour,
                                settings.quietEndHour
                            )
                        } else {
                            "夜間睡眠期間自動靜音（支援跨午夜）"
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
                        { Icon(Icons.Rounded.Check, null, modifier = Modifier.size(14.dp)) }
                    } else null
                )
            }

            if (settings.quietHoursEnabled && enabled) {
                Column(
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("開始時間", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        startHours.forEach { h ->
                            val selected = settings.quietStartHour == h
                            Surface(
                                onClick = { onUpdate { it.copy(quietStartHour = h) } },
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = String.format(LocalLocale.current.platformLocale, "%02d:00", h),
                                    style = ClockMonoStyle,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Text("結束時間", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        endHours.forEach { h ->
                            val selected = settings.quietEndHour == h
                            Surface(
                                onClick = { onUpdate { it.copy(quietEndHour = h) } },
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = String.format(LocalLocale.current.platformLocale, "%02d:00", h),
                                    style = ClockMonoStyle,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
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
    val options = listOf(15 to "15 分鐘", 30 to "30 分鐘", 60 to "60 分鐘")
    val interactions = remember { List(options.size) { MutableInteractionSource() } }
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Schedule, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "賽前提醒提前時間",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "加入系統行事曆提醒時預設提前的通知時間",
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
                                Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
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
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(teamAccent.copy(alpha = 0.28f), Color.Transparent)))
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
                                Text(selectedRow.abbreviation.take(3), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = info?.teamName ?: selectedRow.teamName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                    val tabTitles = listOf("即將賽程", "近期戰績", "陣容與傷兵")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        tabTitles.forEachIndexed { idx, label ->
                            val selected = sheetTab == idx
                            Surface(
                                onClick = { sheetTab = idx },
                                shape = CircleShape,
                                color = if (selected) teamAccent else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    when (sheetTab) {
                        0 -> {
                            if (info.upcomingGames.isEmpty()) {
                                Text("目前尚無即將到來的賽程", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp))
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                                Text("目前尚無近期戰績", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp))
                            } else {
                                val formBadges = info.recentGames.take(5).filter { it.outcome.isNotBlank() }
                                if (formBadges.isNotEmpty()) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Icon(Icons.Rounded.History, null, tint = teamAccent, modifier = Modifier.size(16.dp))
                                        Text("近況走勢", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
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
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                .padding(start = 14.dp, end = if (onAddToCalendar != null) 4.dp else 14.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!game.opponentLogoUrl.isNullOrBlank()) {
                AsyncImage(model = game.opponentLogoUrl, contentDescription = game.opponentName, contentScale = ContentScale.Fit, modifier = Modifier.size(28.dp))
            } else {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest, modifier = Modifier.size(28.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(game.opponentAbbr.take(3), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("${if (game.isHome) "vs" else "@"} ${game.opponentName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val meta = listOf(game.dateLabel, game.venue).filter { it.isNotBlank() }.joinToString(" · ")
                Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (game.outcome.isNotBlank()) {
                val bg = when (game.outcome) { "W" -> MaterialTheme.colorScheme.primaryContainer; "L" -> MaterialTheme.colorScheme.errorContainer; else -> MaterialTheme.colorScheme.surfaceContainerHighest }
                val fg = when (game.outcome) { "W" -> MaterialTheme.colorScheme.onPrimaryContainer; "L" -> MaterialTheme.colorScheme.onErrorContainer; else -> MaterialTheme.colorScheme.onSurface }
                Surface(shape = CircleShape, color = bg) {
                    Text("${game.outcome}  ${game.scoreText}", style = ClockMonoStyle, fontWeight = FontWeight.Bold, color = fg, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            } else {
                if (game.status == MatchStatus.LIVE) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.errorContainer) {
                        Text("LIVE", style = ClockMonoStyle, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }
                if (onAddToCalendar != null) {
                    IconButton(onClick = onAddToCalendar) {
                        Icon(Icons.Rounded.Event, contentDescription = "加入行事曆提醒", tint = teamAccent, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
