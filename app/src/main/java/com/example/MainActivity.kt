package com.example

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.MatchStatus
import com.example.notifications.LiveNotificationHelper
import com.example.ui.components.BottomProgressiveScrim
import com.example.ui.components.LocalAnimatedVisibilityScope
import com.example.ui.components.LocalSharedTransitionScope
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.stringsForLanguage
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.ScoresScreen
import com.example.ui.screens.StandingsNewsScreen
import com.example.ui.theme.PulseSportTheme
import com.example.ui.viewmodel.PulseSportViewModel
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.hapticfeedback.HapticFeedback

private object NoOpHapticFeedback : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

enum class MainTab(
    val route: String,
    val icon: ImageVector
) {
    SCORES("scores", Icons.Rounded.SportsScore),
    STANDINGS("standings", Icons.Rounded.Leaderboard),
    NEWS("news", Icons.Rounded.Newspaper);

    fun label(strings: AppStrings): String = when (this) {
        SCORES -> strings.navScores
        STANDINGS -> strings.navStandings
        NEWS -> strings.navNews
    }
}

class MainActivity : ComponentActivity() {

    private val viewModel: PulseSportViewModel by viewModels()
    private val pendingDeepLinkMatchId = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        )
        val hasVulkan11 = packageManager.hasSystemFeature(
            PackageManager.FEATURE_VULKAN_HARDWARE_VERSION,
            0x401000
        )
        val hasVulkanLevel1 = packageManager.hasSystemFeature(
            PackageManager.FEATURE_VULKAN_HARDWARE_LEVEL,
            1
        )
        Log.i(
            "VulkanRenderer",
            "HW acceleration enabled (vulkan1.1=$hasVulkan11, level1=$hasVulkanLevel1)"
        )
        enableEdgeToEdge()
        handleDeepLink(intent)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val resolvedLanguage = remember(settings.languageCode) {
                AppLanguage.resolve(settings.languageCode)
            }
            val localizedStrings = remember(resolvedLanguage) {
                stringsForLanguage(resolvedLanguage)
            }
            val defaultHaptic = LocalHapticFeedback.current
            val effectiveHaptic = if (settings.hapticsEnabled) defaultHaptic else NoOpHapticFeedback
            val useSystemTheme = settings.themeMode == "SYSTEM"
            val darkTheme = settings.themeMode == "DARK"
            CompositionLocalProvider(
                LocalAppStrings provides localizedStrings,
                LocalHapticFeedback provides effectiveHaptic
            ) {
                PulseSportTheme(
                    darkTheme = darkTheme,
                    useSystemTheme = useSystemTheme,
                    dynamicColor = settings.dynamicColor
                ) {
                    PulseSportAppRoot(
                        viewModel = viewModel,
                        deepLinkMatchId = pendingDeepLinkMatchId.value,
                        onConsumeDeepLink = { pendingDeepLinkMatchId.value = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLink(intent)
    }

    override fun onStart() {
        super.onStart()
        viewModel.setForeground(true)
    }

    override fun onStop() {
        viewModel.setForeground(false)
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissionStatus()
    }

    private fun handleDeepLink(intent: Intent?) {
        val matchId = intent?.getStringExtra(LiveNotificationHelper.EXTRA_MATCH_ID)
        if (!matchId.isNullOrBlank()) {
            pendingDeepLinkMatchId.value = matchId
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class)
@Composable
private fun PulseSportAppRoot(
    viewModel: PulseSportViewModel,
    deepLinkMatchId: String?,
    onConsumeDeepLink: () -> Unit
) {
    val strings = appStrings
    val scoreboardState by viewModel.scoreboardState.collectAsStateWithLifecycle()
    val detailState by viewModel.detailState.collectAsStateWithLifecycle()
    val standingsNewsState by viewModel.standingsNewsState.collectAsStateWithLifecycle()
    val followedMatches by viewModel.followedMatches.collectAsStateWithLifecycle()
    val pinnedLeagueIds by viewModel.pinnedLeagueIds.collectAsStateWithLifecycle()
    val favoriteTeams by viewModel.favoriteTeams.collectAsStateWithLifecycle()
    val favTeamKeys = remember(favoriteTeams) { favoriteTeams.map { it.teamKey }.toSet() }
    val pinnedLeagueSet = remember(pinnedLeagueIds) { pinnedLeagueIds.toSet() }
    val teamScheduleState by viewModel.teamScheduleState.collectAsStateWithLifecycle()
    val notificationLogs by viewModel.notificationLogs.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadAlertCount.collectAsStateWithLifecycle()
    val newsTranslations by viewModel.newsTranslations.collectAsStateWithLifecycle()
    val translatingArticleIds by viewModel.translatingArticleIds.collectAsStateWithLifecycle()
    val isTranslatingFeed by viewModel.isTranslatingFeed.collectAsStateWithLifecycle()
    val liveMatchesCount = remember(scoreboardState.matches) {
        scoreboardState.matches.count { it.status == MatchStatus.LIVE }
    }
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val permissionGranted by viewModel.notificationPermissionGranted.collectAsStateWithLifecycle()
    val activeVideo by viewModel.activeVideo.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.SCORES) }
    val haptic = LocalHapticFeedback.current
    var openMatchId by rememberSaveable { mutableStateOf<String?>(null) }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    val scoresHazeState = rememberHazeState()
    val standingsHazeState = rememberHazeState()
    val newsHazeState = rememberHazeState()
    val activeTabHazeState = when (currentTab) {
        MainTab.SCORES -> scoresHazeState
        MainTab.STANDINGS -> standingsHazeState
        MainTab.NEWS -> newsHazeState
    }

    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = openMatchId == null && !showSettings && currentTab != MainTab.SCORES) {
        currentTab = MainTab.SCORES
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(deepLinkMatchId, scoreboardState.matches) {
        if (!deepLinkMatchId.isNullOrBlank()) {
            openMatchId = deepLinkMatchId
            viewModel.openMatchDetail(deepLinkMatchId)
            onConsumeDeepLink()
        }
    }

    LaunchedEffect(currentTab) {
        when (currentTab) {
            MainTab.STANDINGS -> viewModel.ensureStandingsLoaded()
            MainTab.NEWS -> viewModel.ensureNewsLoaded()
            else -> Unit
        }
    }

    val openMatch: (String) -> Unit = remember(viewModel) {
        { id ->
            openMatchId = id
            viewModel.openMatchDetail(id)
        }
    }

    val openSettings: () -> Unit = remember { { showSettings = true } }
    val showTopLevelChrome = openMatchId == null && !showSettings

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isExpanded = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = if (showTopLevelChrome && !isExpanded) 74.dp else 16.dp)
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(20.dp),
                        containerColor = MaterialTheme.colorScheme.inverseSurface,
                        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        ) { _ ->
            Row(modifier = Modifier.fillMaxSize()) {
                if (isExpanded && showTopLevelChrome) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        MainTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            val tabLabel = tab.label(strings)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); currentTab = tab },
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        label = tabLabel,
                                        hasLiveDot = tab == MainTab.SCORES && liveMatchesCount > 0,
                                        tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        dotRingColor = MaterialTheme.colorScheme.surfaceContainerLow
                                    )
                                },
                                label = { Text(tabLabel) }
                            )
                        }
                    }
                    VerticalDivider(
                        thickness = 0.75.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                ) {
                    val motionScheme = MaterialTheme.motionScheme
                    val rootKey = when {
                        openMatchId != null -> "detail:$openMatchId"
                        showSettings -> "settings"
                        else -> "tabs"
                    }
                    SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
                        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                            AnimatedContent(
                                targetState = rootKey,
                                transitionSpec = {
                                    fadeIn(androidx.compose.animation.core.tween(120))
                                        .togetherWith(fadeOut(androidx.compose.animation.core.tween(90)))
                                },
                                label = "root_navigation"
                            ) { key ->
                                CompositionLocalProvider(LocalAnimatedVisibilityScope provides this@AnimatedContent) {
                                    when {
                                        key.startsWith("detail:") -> {
                                            val matchId = key.removePrefix("detail:")
                                            val isFollowed = followedMatches.any { it.matchId == matchId }
                                            MatchDetailScreen(
                                                state = detailState,
                                                isFollowed = isFollowed,
                                                onBack = { openMatchId = null },
                                                onToggleFollow = viewModel::toggleFollowMatch,
                                                favoriteTeamKeys = favTeamKeys,
                                                onToggleFavoriteTeam = viewModel::toggleFavoriteTeam,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }

                                        key == "settings" -> {
                                            AlertsScreen(
                                                settings = settings,
                                                permissionGranted = permissionGranted,
                                                followedMatches = followedMatches,
                                                logs = notificationLogs,
                                                onBack = { showSettings = false },
                                                onPermissionResult = { viewModel.refreshPermissionStatus() },
                                                onUpdateSettings = viewModel::updateSettings,
                                                onUpdateMatchAlert = { m, s, k, f ->
                                                    viewModel.updateMatchAlertOption(m, s, k, f)
                                                },
                                                onUnfollowMatch = viewModel::unfollowMatch,
                                                onSendTestPush = viewModel::sendTestPushNotification,
                                                onMarkRead = viewModel::markNotificationRead,
                                                onMarkAllRead = viewModel::markAllNotificationsRead,
                                                onClearLogs = viewModel::clearNotifications,
                                                onOpenMatch = openMatch,
                                                pinnedLeagueIds = pinnedLeagueIds,
                                                favoriteTeams = favoriteTeams,
                                                onUnpinLeague = viewModel::togglePinLeague,
                                                onRemoveFavoriteTeam = viewModel::removeFavoriteTeam,
                                                onResetSettings = viewModel::resetSettings
                                            )
                                        }

                                        else -> {
                                            AnimatedContent(
                                                targetState = currentTab,
                                                transitionSpec = {
                                                    fadeIn(motionScheme.defaultEffectsSpec()).togetherWith(
                                                        fadeOut(motionScheme.fastEffectsSpec())
                                                    )
                                                },
                                                label = "tab_switch"
                                            ) { tab ->
                                                when (tab) {
                                                    MainTab.SCORES -> ScoresScreen(
                                                        state = scoreboardState,
                                                        followedMatches = followedMatches,
                                                        onSelectLeague = viewModel::selectLeagueFilter,
                                                        onToggleFollowedOnly = viewModel::toggleFollowedOnly,
                                                        onSelectDateOffset = viewModel::selectDateOffset,
                                                        onSearchChange = viewModel::updateSearchQuery,
                                                        onRefresh = { viewModel.refreshScores(isManual = true) },
                                                        onOpenMatch = openMatch,
                                                        onToggleFollow = viewModel::toggleFollowMatch,
                                                        onOpenNewsLeague = { lg ->
                                                            currentTab = MainTab.NEWS
                                                            viewModel.loadNews(lg)
                                                        },
                                                        unreadAlertCount = unreadCount,
                                                        onOpenSettings = openSettings,
                                                        pinnedLeagueIds = pinnedLeagueIds,
                                                        favoriteTeams = favoriteTeams,
                                                        onSelectStatusFilter = viewModel::selectStatusFilter,
                                                        onTogglePinLeague = viewModel::togglePinLeague,
                                                        hideSpoilers = settings.hideSpoilers,
                                                        hazeState = scoresHazeState
                                                    )

                                                    MainTab.STANDINGS -> StandingsNewsScreen(
                                                        state = standingsNewsState,
                                                        onSelectStandingsLeague = viewModel::loadStandings,
                                                        onRefresh = viewModel::refreshStandingsAndNews,
                                                        unreadAlertCount = unreadCount,
                                                        onOpenSettings = openSettings,
                                                        pinnedLeagueIds = pinnedLeagueSet,
                                                        favoriteTeamKeys = favTeamKeys,
                                                        teamScheduleState = teamScheduleState,
                                                        onTeamClick = viewModel::openTeamSchedule,
                                                        onCloseTeamSchedule = viewModel::closeTeamSchedule,
                                                        onToggleFavoriteTeam = viewModel::toggleFavoriteTeam,
                                                        onOpenMatch = openMatch,
                                                        hazeState = standingsHazeState
                                                    )

                                                    MainTab.NEWS -> NewsScreen(
                                                        state = standingsNewsState,
                                                        activeVideo = activeVideo,
                                                        translations = newsTranslations,
                                                        translatingKeys = translatingArticleIds,
                                                        isTranslatingFeed = isTranslatingFeed,
                                                        onSelectLeague = { viewModel.loadNews(it, forceRefresh = false) },
                                                        onPlayVideo = viewModel::playHighlightVideo,
                                                        onCloseVideo = viewModel::clearActiveVideo,
                                                        onRefresh = { viewModel.loadNews(standingsNewsState.selectedNewsLeague, forceRefresh = true) },
                                                        onTranslateArticle = { article, targetLangCode ->
                                                            viewModel.translateNewsArticle(
                                                                article = article,
                                                                targetLangCode = targetLangCode,
                                                                onErrorMessage = strings.translateErrorHint
                                                            )
                                                        },
                                                        onTranslateFeed = { articles, targetLangCode ->
                                                            viewModel.translateNewsFeed(
                                                                articles = articles,
                                                                targetLangCode = targetLangCode,
                                                                onErrorMessage = strings.translateErrorHint
                                                            )
                                                        },
                                                        unreadAlertCount = unreadCount,
                                                        onOpenSettings = openSettings,
                                                        hazeState = newsHazeState
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (!isExpanded && showTopLevelChrome) {
                        BottomProgressiveScrim(
                            hazeState = activeTabHazeState,
                            extraHeight = 112.dp
                        )
                        ExpressiveFloatingNavBar(
                            currentTab = currentTab,
                            liveMatchesCount = liveMatchesCount,
                            onSelect = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); currentTab = it },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveFloatingNavBar(
    currentTab: MainTab,
    liveMatchesCount: Int,
    onSelect: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = appStrings
    val motionScheme = MaterialTheme.motionScheme
    val navSurfaceColor = MaterialTheme.colorScheme.surfaceContainerHighest
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = navSurfaceColor.copy(alpha = 0.88f),
        tonalElevation = 6.dp,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 6.dp, vertical = 5.dp)
                .selectableGroup()
                .animateContentSize(animationSpec = motionScheme.fastSpatialSpec()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val tabLabel = tab.label(strings)
                val pillColor by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Transparent
                    },
                    animationSpec = motionScheme.fastEffectsSpec(),
                    label = "nav_pill_bg"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = motionScheme.fastEffectsSpec(),
                    label = "nav_icon_tint"
                )
                val interactionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .height(54.dp)
                        .widthIn(min = 54.dp)
                        .clip(CircleShape)
                        .background(pillColor)
                        .selectable(
                            selected = selected,
                            onClick = { onSelect(tab) },
                            role = Role.Tab,
                            interactionSource = interactionSource,
                            indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary)
                        )
                        .padding(horizontal = if (selected) 20.dp else 12.dp)
                        .testTag("nav_tab_${tab.route}"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TabIconWithBadge(
                            tab = tab,
                            selected = selected,
                            label = tabLabel,
                            hasLiveDot = tab == MainTab.SCORES && liveMatchesCount > 0,
                            tint = iconTint,
                            dotRingColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                        AnimatedVisibility(visible = selected) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = tabLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Clip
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
private fun TabIconWithBadge(
    tab: MainTab,
    selected: Boolean,
    label: String,
    hasLiveDot: Boolean = false,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    dotRingColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh
) {
    val iconScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "tab_icon_scale"
    )
    if (hasLiveDot) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = tab.icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier
                    .size(23.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-3).dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotRingColor)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error)
            )
        }
    } else {
        Icon(
            imageVector = tab.icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier
                .size(23.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
        )
    }
}
