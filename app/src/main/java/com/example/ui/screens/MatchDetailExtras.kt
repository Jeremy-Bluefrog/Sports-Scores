package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.SportsFootball
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DriveInfo
import com.example.data.model.HeadToHeadGame
import com.example.data.model.InjuryEntry
import com.example.data.model.LineupPlayer
import com.example.data.model.MatchItem
import com.example.data.model.MatchPredictorInfo
import com.example.data.model.MatchStatus
import com.example.data.model.ShotCoordinate
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.contrastOnAccent
import com.example.ui.components.readableTeamAccent
import com.example.ui.components.segmentedListItemShape
import com.example.ui.i18n.extraStrings
import com.example.ui.theme.ClockMonoStyle
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PredictorAndOddsCard(
    match: MatchItem,
    predictor: MatchPredictorInfo,
    awayColor: Color,
    homeColor: Color,
    hideOdds: Boolean = false,
    modifier: Modifier = Modifier
) {
    val extra = extraStrings
    val hasProb = predictor.awayWinPct > 0f || predictor.homeWinPct > 0f
    val hasOdds = !hideOdds && (
        !predictor.spreadText.isNullOrBlank() ||
            !predictor.overUnderText.isNullOrBlank() ||
            !predictor.awayMoneyline.isNullOrBlank() ||
            !predictor.homeMoneyline.isNullOrBlank()
        )
    if (!hasProb && !hasOdds) return

    var revealed by remember(match.id) { mutableStateOf(false) }
    LaunchedEffect(match.id) { revealed = true }
    val targetAwayRatio = if (hasProb && revealed) {
        val sum = (predictor.awayWinPct + predictor.homeWinPct).coerceAtLeast(1f)
        (predictor.awayWinPct / sum).coerceIn(0.05f, 0.95f)
    } else 0.5f
    val awayRatio by animateFloatAsState(
        targetValue = targetAwayRatio,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "predictor_away_ratio"
    )

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when {
                            hideOdds && match.status == MatchStatus.UPCOMING -> extra.pregameWinProbOnly
                            hideOdds -> extra.modelWinProbOnly
                            match.status == MatchStatus.UPCOMING -> extra.pregameWinOdds
                            else -> extra.modelWinOdds
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Visible
                    )
                }
                if (!predictor.providerName.isNullOrBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = predictor.providerName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Visible,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (hasProb) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${match.awayTeam.abbreviation} ${predictor.awayWinPct.roundToInt()}%",
                            style = ClockMonoStyle,
                            fontWeight = FontWeight.Bold,
                            color = awayColor,
                            maxLines = 2
                        )
                        Text(
                            text = extra.estWinProbLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Visible,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Text(
                            text = "${predictor.homeWinPct.roundToInt()}% ${match.homeTeam.abbreviation}",
                            style = ClockMonoStyle,
                            fontWeight = FontWeight.Bold,
                            color = homeColor,
                            maxLines = 2
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(CircleShape),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(awayRatio)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(awayColor)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f - awayRatio)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(homeColor)
                        )
                    }
                }
            }

            if (hasOdds) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    predictor.spreadText?.takeIf { it.isNotBlank() }?.let { spread ->
                        OddsPill(label = extra.oddsSpread, value = spread, modifier = Modifier.weight(1f))
                    }
                    predictor.overUnderText?.takeIf { it.isNotBlank() }?.let { ou ->
                        OddsPill(label = extra.oddsOverUnder, value = ou, modifier = Modifier.weight(1f))
                    }
                    val mlText = listOfNotNull(
                        predictor.awayMoneyline?.takeIf { it.isNotBlank() },
                        predictor.homeMoneyline?.takeIf { it.isNotBlank() }
                    ).joinToString(" / ")
                    if (mlText.isNotBlank()) {
                        OddsPill(label = extra.oddsMoneyline, value = mlText, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun OddsPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = ClockMonoStyle,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Visible
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LiveDriveTrackerCard(
    drive: DriveInfo,
    modifier: Modifier = Modifier
) {
    val extra = extraStrings
    val locale = LocalLocale.current.platformLocale
    val accent = readableTeamAccent(drive.teamColorHex, MaterialTheme.colorScheme.primary)
    var driveRevealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { driveRevealed = true }
    val animatedYardPct by animateFloatAsState(
        targetValue = if (driveRevealed) drive.yardLinePct.coerceIn(0.03f, 0.97f) else 0.03f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "drive_yard_pct"
    )
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_drive_tracker_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsFootball,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = String.format(locale, extra.driveTrackerFormat, drive.teamAbbr),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Visible
                    )
                }
                if (!drive.downDistanceText.isNullOrBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = drive.downDistanceText,
                            style = ClockMonoStyle,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Animated football field yard-line progress track
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedYardPct)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(accent.copy(alpha = 0.55f), accent)
                                )
                            )
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("OWN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f))
                    Text("50", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f))
                    Text("EZ", style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = drive.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Visible,
                    modifier = Modifier.weight(1f)
                )
                val summaryTag = listOfNotNull(
                    String.format(locale, extra.drivePlaysYardsFormat, drive.playsCount, drive.yards).takeIf { drive.playsCount > 0 },
                    drive.timeElapsed.takeIf { it.isNotBlank() }
                ).joinToString(" · ")
                if (summaryTag.isNotBlank()) {
                    Text(
                        text = summaryTag,
                        style = ClockMonoStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun InteractiveWinProbCard(
    winProbHome: List<Float>,
    awayAbbr: String,
    homeAbbr: String,
    awayColor: Color,
    homeColor: Color,
    modifier: Modifier = Modifier
) {
    if (winProbHome.size < 2) return
    val extra = extraStrings
    val locale = LocalLocale.current.platformLocale
    val motion = MaterialTheme.motionScheme
    var scrubbedIndex by remember(winProbHome.size) { mutableIntStateOf(-1) }
    val activeIdx = if (scrubbedIndex in winProbHome.indices) scrubbedIndex else winProbHome.lastIndex
    val homePct = (winProbHome[activeIdx].coerceIn(0f, 1f) * 100f).roundToInt()
    val awayPct = 100 - homePct
    val progressPct = if (winProbHome.size > 1) {
        ((activeIdx.toFloat() / winProbHome.lastIndex) * 100f).roundToInt()
    } else 100

    val revealProgress = remember(winProbHome.size) { Animatable(0f) }
    LaunchedEffect(winProbHome.size) {
        revealProgress.snapTo(0f)
        revealProgress.animateTo(1f, motion.defaultSpatialSpec())
    }
    val dotScale by animateFloatAsState(
        targetValue = if (scrubbedIndex >= 0) 1.38f else 1f,
        animationSpec = motion.fastSpatialSpec(),
        label = "winprob_dot_scale"
    )

    val outlineColor = MaterialTheme.colorScheme.outlineVariant

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = extra.winProbTrendTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest
                ) {
                    Text(
                        text = if (scrubbedIndex >= 0) {
                            String.format(locale, extra.winProbProgressFormat, progressPct)
                        } else {
                            extra.dragToInspect
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(awayColor))
                    Text(
                        text = "$awayAbbr $awayPct%",
                        style = ClockMonoStyle,
                        fontWeight = FontWeight.Bold,
                        color = awayColor
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "$homeAbbr $homePct%",
                        style = ClockMonoStyle,
                        fontWeight = FontWeight.Bold,
                        color = homeColor
                    )
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(homeColor))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .semantics {
                        contentDescription = extra.winProbTrendTitle
                        stateDescription = "$awayAbbr $awayPct%, $homeAbbr $homePct%"
                    }
                    .pointerInput(winProbHome) {
                        detectTapGestures { offset ->
                            val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                            scrubbedIndex = (frac * winProbHome.lastIndex).roundToInt().coerceIn(0, winProbHome.lastIndex)
                        }
                    }
                    .pointerInput(winProbHome) {
                        detectHorizontalDragGestures(
                            onDragEnd = { },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val frac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                scrubbedIndex = (frac * winProbHome.lastIndex).roundToInt().coerceIn(0, winProbHome.lastIndex)
                            }
                        )
                    }
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val midY = h / 2f

                    drawLine(
                        color = outlineColor.copy(alpha = 0.5f),
                        start = Offset(0f, midY),
                        end = Offset(w, midY),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
                    )

                    val stepX = w / (winProbHome.size - 1).coerceAtLeast(1)
                    val linePath = Path()
                    val fillPath = Path()
                    winProbHome.forEachIndexed { idx, p ->
                        val x = idx * stepX
                        val y = h * (1f - p.coerceIn(0f, 1f))
                        if (idx == 0) {
                            linePath.moveTo(x, y)
                            fillPath.moveTo(x, h)
                            fillPath.lineTo(x, y)
                        } else {
                            linePath.lineTo(x, y)
                            fillPath.lineTo(x, y)
                        }
                    }
                    fillPath.lineTo(w, h)
                    fillPath.close()

                    clipRect(right = w * revealProgress.value) {
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(homeColor.copy(alpha = 0.25f), Color.Transparent)
                            )
                        )
                        drawPath(
                            path = linePath,
                            color = homeColor,
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    if (revealProgress.value > 0.85f || scrubbedIndex >= 0) {
                        val ax = activeIdx * stepX
                        val ay = h * (1f - winProbHome[activeIdx].coerceIn(0f, 1f))
                        val dotColor = if (winProbHome[activeIdx] >= 0.5f) homeColor else awayColor

                        drawLine(
                            color = dotColor.copy(alpha = 0.55f),
                            start = Offset(ax, 0f),
                            end = Offset(ax, h),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawCircle(color = dotColor.copy(alpha = 0.24f), radius = 6.dp.toPx() * dotScale, center = Offset(ax, ay))
                        drawCircle(color = Color.White, radius = 4.5f.dp.toPx() * dotScale, center = Offset(ax, ay))
                        drawCircle(color = dotColor, radius = 3.dp.toPx() * dotScale, center = Offset(ax, ay))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HeadToHeadCard(
    games: List<HeadToHeadGame>,
    summaryText: String?,
    awayAbbr: String,
    homeAbbr: String,
    awayColor: Color,
    homeColor: Color,
    modifier: Modifier = Modifier
) {
    if (games.isEmpty()) return
    val extra = extraStrings
    val locale = LocalLocale.current.platformLocale
    var expanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                onClick = { expanded = !expanded },
                shape = RoundedCornerShape(12.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .semantics { stateDescription = if (expanded) "expanded" else "collapsed" }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = String.format(locale, extra.h2hTitleFormat, games.size),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Visible
                            )
                            if (!summaryText.isNullOrBlank()) {
                                Text(
                                    text = summaryText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Visible
                                )
                            }
                        }
                    }
                    val chevronRotation by animateFloatAsState(
                        targetValue = if (expanded) 180f else 0f,
                        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                        label = "h2h_chevron_rot"
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = if (expanded) extra.collapseCd else extra.expandCd,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.graphicsLayer { rotationZ = chevronRotation }
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec())
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    games.forEachIndexed { idx, g ->
                        val winColor = when (g.winnerAbbr) {
                            awayAbbr -> awayColor
                            homeAbbr -> homeColor
                            else -> MaterialTheme.colorScheme.primary
                        }
                        Surface(
                            shape = segmentedListItemShape(idx, games.size),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = g.dateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Visible,
                                    modifier = Modifier.width(72.dp)
                                )
                                Text(
                                    text = "${g.awayAbbr} ${g.awayScore} : ${g.homeScore} ${g.homeAbbr}",
                                    style = ClockMonoStyle,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Visible,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 6.dp)
                                )
                                if (!g.winnerAbbr.isNullOrBlank()) {
                                    Surface(
                                        shape = CircleShape,
                                        color = winColor.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = String.format(locale, extra.winnerBadgeFormat, g.winnerAbbr),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = winColor,
                                            maxLines = 2,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(56.dp))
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
fun InjuriesSectionCard(
    injuries: List<InjuryEntry>,
    awayAbbr: String,
    homeAbbr: String,
    awayColor: Color,
    homeColor: Color,
    modifier: Modifier = Modifier
) {
    if (injuries.isEmpty()) return
    val extra = extraStrings
    val locale = LocalLocale.current.platformLocale
    val grouped = remember(injuries, extra.otherGroup) { injuries.groupBy { it.teamAbbr.ifBlank { extra.otherGroup } } }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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

            grouped.forEach { (abbr, list) ->
                val accent = when (abbr) {
                    awayAbbr -> awayColor
                    homeAbbr -> homeColor
                    else -> MaterialTheme.colorScheme.primary
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = abbr,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                    )
                    list.forEachIndexed { idx, entry ->
                        val isOut = entry.status.contains("Out", ignoreCase = true) ||
                            entry.status.contains("Injured", ignoreCase = true) ||
                            entry.status.contains("缺陣") ||
                            entry.status.contains("缺阵")
                        Surface(
                            shape = segmentedListItemShape(idx, list.size),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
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
                                    playerName = entry.playerName,
                                    headshotUrl = entry.headshotUrl,
                                    headshotUrls = entry.headshotUrls,
                                    teamColorHex = entry.teamColorHex,
                                    size = 40.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (entry.position.isNotBlank()) "${entry.playerName} · ${entry.position}" else entry.playerName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Visible
                                    )
                                    if (entry.detail.isNotBlank()) {
                                        Text(
                                            text = entry.detail,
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
                                        text = entry.status.ifBlank { extra.statusQuestionable },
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
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LineupsSectionCard(
    awayLineup: List<LineupPlayer>,
    homeLineup: List<LineupPlayer>,
    awayAbbr: String,
    homeAbbr: String,
    awayColor: Color,
    homeColor: Color,
    modifier: Modifier = Modifier
) {
    if (awayLineup.isEmpty() && homeLineup.isEmpty()) return
    val extra = extraStrings
    val locale = LocalLocale.current.platformLocale
    var selectedSide by remember { mutableIntStateOf(if (awayLineup.isNotEmpty()) 0 else 1) }
    val activePlayers = if (selectedSide == 0) awayLineup else homeLineup
    val activeAccent = if (selectedSide == 0) awayColor else homeColor
    val starters = remember(activePlayers) { activePlayers.filter { it.isStarter } }
    val bench = remember(activePlayers) { activePlayers.filter { !it.isStarter } }
    val sides = listOf(awayAbbr to awayColor, homeAbbr to homeColor)
    val interactions = remember { List(2) { MutableInteractionSource() } }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Groups,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = extra.lineupsTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            ButtonGroup(
                modifier = Modifier.fillMaxWidth(),
                overflowIndicator = { menuState ->
                    ButtonGroupDefaults.OverflowIndicator(menuState = menuState)
                }
            ) {
                sides.forEachIndexed { idx, (abbr, accent) ->
                    val checked = selectedSide == idx
                    customItem(
                        buttonGroupContent = {
                            ToggleButton(
                                checked = checked,
                                onCheckedChange = { if (it) selectedSide = idx },
                                shapes = if (idx == 0) ButtonGroupDefaults.connectedLeadingButtonShapes()
                                else ButtonGroupDefaults.connectedTrailingButtonShapes(),
                                colors = ToggleButtonDefaults.colors(
                                    checkedContainerColor = accent,
                                    checkedContentColor = contrastOnAccent(accent),
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                interactionSource = interactions[idx],
                                modifier = Modifier
                                    .weight(1f)
                                    .animateWidth(interactions[idx])
                            ) {
                                Text(abbr, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            }
                        },
                        menuContent = { menu ->
                            DropdownMenuItem(
                                text = { Text(abbr) },
                                onClick = {
                                    selectedSide = idx
                                    menu.dismiss()
                                }
                            )
                        }
                    )
                }
            }

            val lineupMotion = MaterialTheme.motionScheme
            AnimatedContent(
                targetState = selectedSide,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(lineupMotion.fastSpatialSpec()) { dir * (it / 16) } + fadeIn(lineupMotion.fastEffectsSpec()))
                        .togetherWith(slideOutHorizontally(lineupMotion.fastSpatialSpec()) { -dir * (it / 16) } + fadeOut(lineupMotion.fastEffectsSpec()))
                },
                label = "lineups_side_switch"
            ) { sideIdx ->
                val shownPlayers = if (sideIdx == 0) awayLineup else homeLineup
                val shownAccent = if (sideIdx == 0) awayColor else homeColor
                val shownStarters = remember(shownPlayers) { shownPlayers.filter { it.isStarter } }
                val shownBench = remember(shownPlayers) { shownPlayers.filter { !it.isStarter } }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (shownPlayers.isEmpty()) {
                        Text(
                            text = extra.noTeamLineupYet,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        if (shownStarters.isNotEmpty()) {
                            Text(
                                text = String.format(locale, extra.startersFormat, shownStarters.size),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = shownAccent,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                shownStarters.forEachIndexed { idx, p ->
                                    LineupPlayerRow(p, shownAccent, segmentedListItemShape(idx, shownStarters.size))
                                }
                            }
                        }
                        if (shownBench.isNotEmpty()) {
                            Text(
                                text = extra.benchLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                shownBench.forEachIndexed { idx, p ->
                                    LineupPlayerRow(p, shownAccent, segmentedListItemShape(idx, shownBench.size))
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
private fun LineupPlayerRow(
    player: LineupPlayer,
    accent: Color,
    shape: RoundedCornerShape
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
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
                playerName = player.playerName,
                headshotUrl = player.headshotUrl,
                headshotUrls = player.headshotUrls,
                teamColorHex = player.teamColorHex,
                jerseyNumber = player.jerseyNumber,
                size = 40.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.playerName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (player.isStarter) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Visible
                )
                if (player.position.isNotBlank()) {
                    Text(
                        text = player.position,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (!player.jerseyNumber.isNullOrBlank()) {
                Surface(shape = CircleShape, color = accent.copy(alpha = 0.16f)) {
                    Text(
                        text = "#${player.jerseyNumber}",
                        style = ClockMonoStyle,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ShotChartCanvasCard(
    shots: List<ShotCoordinate>,
    awayAbbr: String,
    homeAbbr: String,
    awayColor: Color,
    homeColor: Color,
    modifier: Modifier = Modifier
) {
    if (shots.isEmpty()) return
    val extra = extraStrings
    var teamFilter by remember { mutableIntStateOf(0) } // 0=all, 1=away, 2=home
    val motion = MaterialTheme.motionScheme
    val shotReveal = remember { Animatable(0f) }
    LaunchedEffect(teamFilter, shots.size) {
        shotReveal.snapTo(0f)
        shotReveal.animateTo(1f, motion.defaultSpatialSpec())
    }
    val filtered = remember(shots, teamFilter) {
        when (teamFilter) {
            1 -> shots.filter { !it.isHomeTeam }
            2 -> shots.filter { it.isHomeTeam }
            else -> shots
        }
    }
    val madeCount = remember(filtered) { filtered.count { it.isMade } }
    val fgPct = if (filtered.isNotEmpty()) "${(madeCount * 100 / filtered.size)}%" else "-"
    val lineColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)
    val courtBg = MaterialTheme.colorScheme.surfaceContainerLow

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsBasketball,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = extra.shotChartTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
                    Text(
                        text = "$madeCount/${filtered.size} ($fgPct)",
                        style = ClockMonoStyle,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val options = listOf(extra.shotChartAll to MaterialTheme.colorScheme.primary, awayAbbr to awayColor, homeAbbr to homeColor)
                options.forEachIndexed { idx, (label, accent) ->
                    val active = teamFilter == idx
                    val chipBg by animateColorAsState(
                        targetValue = if (active) accent else accent.copy(alpha = 0.16f),
                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        label = "shot_chip_bg"
                    )
                    val chipFg by animateColorAsState(
                        targetValue = if (active) contrastOnAccent(accent) else accent,
                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        label = "shot_chip_fg"
                    )
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .selectable(selected = active, role = Role.RadioButton) { teamFilter = idx },
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = chipBg,
                            modifier = Modifier.height(34.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = chipFg
                                )
                            }
                        }
                    }
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(50f / 47f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(courtBg)
                    .semantics {
                        contentDescription = "$madeCount/${'$'}{filtered.size} $fgPct"
                    }
            ) {
                val sx = size.width / 50f
                val sy = size.height / 47f

                // Outer boundary
                drawRoundRect(
                    color = lineColor,
                    topLeft = Offset(2f, 2f),
                    size = Size(size.width - 4f, size.height - 4f),
                    cornerRadius = CornerRadius(18f, 18f),
                    style = Stroke(width = 2.5f)
                )
                // Paint / Key (16 ft wide x 19 ft deep)
                drawRect(
                    color = lineColor,
                    topLeft = Offset(17f * sx, 0f),
                    size = Size(16f * sx, 19f * sy),
                    style = Stroke(width = 2.2f)
                )
                // Free-throw circle
                drawCircle(
                    color = lineColor,
                    radius = 6f * sx,
                    center = Offset(25f * sx, 19f * sy),
                    style = Stroke(width = 2f)
                )
                // 3-point arc
                drawArc(
                    color = lineColor,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset((25f - 22f) * sx, (5.25f - 22f) * sy),
                    size = Size(44f * sx, 44f * sy),
                    style = Stroke(width = 2.2f)
                )
                // Hoop / Rim
                drawCircle(
                    color = lineColor,
                    radius = 1.1f * sx,
                    center = Offset(25f * sx, 5.25f * sy),
                    style = Stroke(width = 2.8f)
                )

                // Plot shots (filled = made, hollow ring = missed) with smooth pop-in animation
                val reveal = shotReveal.value
                val totalShots = filtered.size.coerceAtLeast(1)
                filtered.forEachIndexed { idx, shot ->
                    val delayFrac = (idx.toFloat() / totalShots) * 0.45f
                    val dotP = ((reveal - delayFrac) / 0.55f).coerceIn(0f, 1f)
                    if (dotP > 0.01f) {
                        val px = shot.x.coerceIn(1f, 49f) * sx
                        val py = shot.y.coerceIn(1f, 46f) * sy
                        val c = if (shot.isHomeTeam) homeColor else awayColor
                        if (shot.isMade) {
                            drawCircle(
                                color = c.copy(alpha = 0.88f * dotP),
                                radius = 5.5.dp.toPx() * (0.45f + 0.55f * dotP),
                                center = Offset(px, py)
                            )
                        } else {
                            drawCircle(
                                color = c.copy(alpha = 0.72f * dotP),
                                radius = 5.dp.toPx() * (0.45f + 0.55f * dotP),
                                center = Offset(px, py),
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurface))
                Spacer(modifier = Modifier.width(4.dp))
                Text(extra.shotMadeLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(12.dp))
                Canvas(modifier = Modifier.size(8.dp)) {
                    drawCircle(color = Color.Gray, style = Stroke(width = 2.dp.toPx()))
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(extra.shotMissedLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(12.dp))
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(awayColor))
                Spacer(modifier = Modifier.width(4.dp))
                Text(awayAbbr, style = MaterialTheme.typography.labelSmall, color = awayColor, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(12.dp))
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(homeColor))
                Spacer(modifier = Modifier.width(4.dp))
                Text(homeAbbr, style = MaterialTheme.typography.labelSmall, color = homeColor, fontWeight = FontWeight.Bold)
            }
        }
    }
}
