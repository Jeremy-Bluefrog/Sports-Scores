package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.ArrowDropUp
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.model.InjuryEntry
import com.example.data.model.LeagueLeaderGroup
import com.example.data.model.LineupPlayer
import com.example.data.model.TeamRankingEntry
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.segmentedListItemShape
import androidx.compose.ui.platform.LocalLocale
import com.example.ui.i18n.extraStrings
import com.example.ui.theme.ClockMonoStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LeagueLeadersView(
    groups: List<LeagueLeaderGroup>,
    isLoading: Boolean,
    headerHeightDp: Dp,
    navBarBottom: Dp,
    listState: LazyListState,
    hazeState: HazeState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        isLoading && groups.isEmpty() -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(top = headerHeightDp),
                contentAlignment = Alignment.Center
            ) {
                ContainedLoadingIndicator(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    indicatorColor = MaterialTheme.colorScheme.primary
                )
            }
        }
        groups.isEmpty() -> {
            Box(
                modifier = modifier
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
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    val extra = extraStrings
                    Text(
                        text = extra.noLeadersForLeague,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onRetry,
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(extra.reloadAction)
                    }
                }
            }
        }
        else -> {
            LazyColumn(
                state = listState,
                modifier = modifier
                    .fillMaxSize()
                    .hazeSource(hazeState),
                contentPadding = PaddingValues(
                    top = headerHeightDp + 8.dp,
                    bottom = navBarBottom + 98.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                groups.forEach { group ->
                    item(key = "leader_group_${group.categoryName}") {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(start = 6.dp, bottom = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = group.categoryName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            group.entries.forEachIndexed { idx, entry ->
                                Surface(
                                    shape = segmentedListItemShape(idx, group.entries.size),
                                    color = if (idx == 0) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainer
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.width(24.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (entry.rank == 1) {
                                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                                                    Text(
                                                        text = "1",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    text = "${entry.rank}",
                                                    style = ClockMonoStyle,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        PlayerAvatar(
                                            playerName = entry.playerName,
                                            headshotUrl = entry.headshotUrl,
                                            headshotUrls = entry.headshotUrls,
                                            teamColorHex = entry.teamColorHex,
                                            jerseyNumber = entry.jerseyNumber,
                                            size = 44.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entry.playerName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Visible
                                            )
                                            val meta = listOf(entry.teamAbbr, entry.position)
                                                .filter { it.isNotBlank() }
                                                .joinToString(" · ")
                                            if (meta.isNotBlank()) {
                                                Text(
                                                    text = meta,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = if (idx == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest
                                        ) {
                                            Text(
                                                text = entry.displayValue,
                                                style = ClockMonoStyle,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (idx == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RankingsView(
    rankings: List<TeamRankingEntry>,
    isLoading: Boolean,
    leagueId: String,
    favoriteTeamKeys: Set<String>,
    headerHeightDp: Dp,
    navBarBottom: Dp,
    listState: LazyListState,
    hazeState: HazeState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dedupedRankings = remember(rankings) { rankings.distinctBy { "${it.rank}_${it.teamId}" } }
    when {
        isLoading && rankings.isEmpty() -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(top = headerHeightDp),
                contentAlignment = Alignment.Center
            ) {
                ContainedLoadingIndicator(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    indicatorColor = MaterialTheme.colorScheme.primary
                )
            }
        }
        rankings.isEmpty() -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(top = headerHeightDp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 32.dp)
                ) {
                    val extra = extraStrings
                    Text(
                        text = extra.noRankingsForLeague,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onRetry,
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(extra.reloadAction)
                    }
                }
            }
        }
        else -> {
            LazyColumn(
                state = listState,
                modifier = modifier
                    .fillMaxSize()
                    .hazeSource(hazeState),
                contentPadding = PaddingValues(
                    top = headerHeightDp + 8.dp,
                    bottom = navBarBottom + 98.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(dedupedRankings, key = { _, it -> "${it.rank}_${it.teamId}" }, contentType = { _, _ -> "ranking_row" }) { idx, entry ->
                    val isFav = "${leagueId}_${entry.teamId}" in favoriteTeamKeys
                    val delta = if (entry.previousRank > 0) entry.previousRank - entry.rank else 0
                    Surface(
                        shape = segmentedListItemShape(idx, dedupedRankings.size),
                        color = if (isFav) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        modifier = Modifier.fillMaxWidth().animateItem(fadeInSpec = MaterialTheme.motionScheme.fastEffectsSpec(), fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(), placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(36.dp)
                            ) {
                                Text(
                                    text = "${entry.rank}",
                                    style = ClockMonoStyle,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (entry.rank <= 5) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                if (delta != 0) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clearAndSetSemantics {
                                            contentDescription = if (delta > 0) "+$delta" else "$delta"
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (delta > 0) Icons.Rounded.ArrowDropUp else Icons.Rounded.ArrowDropDown,
                                            contentDescription = null,
                                            tint = if (delta > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${kotlin.math.abs(delta)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (delta > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                            if (!entry.logoUrl.isNullOrBlank()) {
                                val entryContext = LocalContext.current
                                val entryRequest = remember(entry.logoUrl, entryContext) {
                                    ImageRequest.Builder(entryContext)
                                        .data(entry.logoUrl).size(96).crossfade(150)
                                        .memoryCachePolicy(CachePolicy.ENABLED)
                                        .diskCachePolicy(CachePolicy.ENABLED).build()
                                }
                                AsyncImage(
                                    model = entryRequest,
                                    contentDescription = entry.teamName,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(32.dp)
                                )
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(entry.teamAbbr.take(3), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = entry.teamName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Visible,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (isFav) {
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                if (entry.record.isNotBlank()) {
                                    Text(
                                        text = entry.record,
                                        style = ClockMonoStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (entry.points.isNotBlank()) {
                                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                                    Text(
                                        text = "${entry.points} pts",
                                        style = ClockMonoStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
fun TeamRosterAndInjuriesSection(
    players: List<LineupPlayer>,
    injuries: List<InjuryEntry>,
    teamAccent: Color
) {
    val extra = extraStrings
    val locale = LocalLocale.current.platformLocale
    if (players.isEmpty() && injuries.isEmpty()) {
        Text(
            text = extra.noRosterOrInjuries,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
        )
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (injuries.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalHospital,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = String.format(locale, extra.injuriesTitleFormat, injuries.size),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                injuries.forEachIndexed { idx, inj ->
                    val isOut = inj.status.contains("Out", ignoreCase = true) ||
                        inj.status.contains("Injured", ignoreCase = true) ||
                        inj.status.contains("缺陣") ||
                        inj.status.contains("缺阵")
                    Surface(
                        shape = segmentedListItemShape(idx, injuries.size),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PlayerAvatar(
                                playerName = inj.playerName,
                                headshotUrl = inj.headshotUrl,
                                headshotUrls = inj.headshotUrls,
                                teamColorHex = inj.teamColorHex,
                                size = 40.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (inj.position.isNotBlank()) "${inj.playerName} · ${inj.position}" else inj.playerName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Visible
                                )
                                if (inj.detail.isNotBlank()) {
                                    Text(
                                        text = inj.detail,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Visible
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (isOut) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = inj.status.ifBlank { extra.statusQuestionable },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isOut) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (players.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = teamAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = String.format(locale, extra.rosterTitleFormat, players.size),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                players.forEachIndexed { idx, p ->
                    Surface(
                        shape = segmentedListItemShape(idx, players.size),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PlayerAvatar(
                                playerName = p.playerName,
                                headshotUrl = p.headshotUrl,
                                headshotUrls = p.headshotUrls,
                                teamColorHex = p.teamColorHex,
                                jerseyNumber = p.jerseyNumber,
                                size = 40.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = p.playerName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Visible
                                )
                                if (p.position.isNotBlank()) {
                                    Text(
                                        text = p.position,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (!p.jerseyNumber.isNullOrBlank()) {
                                Surface(
                                    shape = CircleShape,
                                    color = teamAccent.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "#${p.jerseyNumber}",
                                        style = ClockMonoStyle,
                                        fontWeight = FontWeight.Bold,
                                        color = teamAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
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
