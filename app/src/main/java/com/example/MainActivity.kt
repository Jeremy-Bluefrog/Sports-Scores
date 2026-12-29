package com.example

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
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
import com.example.ui.components.PredictiveBackDecelerateEasing
import com.example.ui.components.PredictiveBackGestureController
import com.example.ui.components.predictiveBackSurface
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
import com.example.ui.screens.UnifiedTeamScheduleSheet
import com.example.ui.theme.PulseSportTheme
import com.example.ui.viewmodel.PulseSportViewModel
import dev.chrisbanes.haze.rememberHazeState
import coil.Coil
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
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

    companion object {
        @Volatile
        private var coilLoaderInstalled = false
    }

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
        // Shared Coil loader: bounded memory/disk caches so team logos, player
        // headshots and news thumbnails decode once and survive tab switches.
        // Build it once per process: recreating it on rotation would drop the
        // warm memory cache and force every logo/headshot to decode again.
        if (!coilLoaderInstalled) {
            coilLoaderInstalled = true
            Coil.setImageLoader(
                ImageLoader.Builder(this)
                    .crossfade(150)
                    .memoryCache {
                        MemoryCache.Builder(this)
                            .maxSizePercent(0.12)
                            .build()
                    }
                    .diskCache {
                        DiskCache.Builder()
                            .directory(cacheDir.resolve("image_cache"))
                            .maxSizeBytes(24L * 1024 * 1024)
                            .build()
                    }
                    .respectCacheHeaders(false)
                    .build()
            )
        }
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
                    useSystemTheme = useSystemTheme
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
    val pinnedLiveMatchIds by viewModel.pinnedLiveMatchIds.collectAsStateWithLifecycle()
    val activeVideo by viewModel.activeVideo.collectAsStateWithLifecycle()
    val savedNews by viewModel.savedNews.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.SCORES) }
    val haptic = LocalHapticFeedback.current
    var openMatchId by rememberSaveable { mutableStateOf<String?>(null) }
    val activity = androidx.compose.ui.platform.LocalContext.current as? android.app.Activity
    LaunchedEffect(settings.keepScreenOnLive, openMatchId) {
        if (settings.keepScreenOnLive && openMatchId != null) {
            activity?.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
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
    val rootScope = rememberCoroutineScope()

    val rootKey = when {
        openMatchId != null -> "detail:$openMatchId"
        showSettings -> "settings"
        else -> "tabs"
    }
    val backTargetRootKey = when {
        openMatchId != null && showSettings -> "settings"
        openMatchId != null || showSettings -> "tabs"
        else -> null
    }
    val rootTransitionState = remember { SeekableTransitionState(rootKey) }
    val rootTransition = rememberTransition(rootTransitionState, label = "root_navigation")
    val rootBackController = remember { PredictiveBackGestureController() }
    var isRootGestureInProgress by remember { mutableStateOf(false) }
    var predictiveRootSurfaceKey by remember { mutableStateOf<String?>(null) }

    val tabTransitionState = remember { SeekableTransitionState(currentTab) }
    val tabTransition = rememberTransition(tabTransitionState, label = "tab_switch")
    val tabBackController = remember { PredictiveBackGestureController() }
    var isTabGestureInProgress by remember { mutableStateOf(false) }
    var predictiveTabSurfaceKey by remember { mutableStateOf<MainTab?>(null) }

    LaunchedEffect(rootKey) {
        if (rootTransitionState.currentState != rootKey || rootTransitionState.targetState != rootKey) {
            rootTransitionState.animateTo(rootKey)
        }
        if (!isRootGestureInProgress) {
            rootBackController.resetImmediate()
            predictiveRootSurfaceKey = null
        }
    }

    LaunchedEffect(rootTransition.isRunning, isRootGestureInProgress) {
        if (!rootTransition.isRunning && !isRootGestureInProgress) {
            rootBackController.resetImmediate()
            predictiveRootSurfaceKey = null
        }
    }

    LaunchedEffect(currentTab) {
        if (tabTransitionState.currentState != currentTab || tabTransitionState.targetState != currentTab) {
            tabTransitionState.animateTo(currentTab)
        }
        if (!isTabGestureInProgress) {
            tabBackController.resetImmediate()
            predictiveTabSurfaceKey = null
        }
    }

    LaunchedEffect(tabTransition.isRunning, isTabGestureInProgress) {
        if (!tabTransition.isRunning && !isTabGestureInProgress) {
            tabBackController.resetImmediate()
            predictiveTabSurfaceKey = null
        }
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
    val showTopLevelChrome = rootKey == "tabs"

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // M3 window size classes: compact <600, medium 600-839 (rail),
        // expanded 840-1199, large 1200-1599, extra-large >=1600.
        val isExpanded = maxWidth >= 600.dp
        val contentMaxWidth = when {
            maxWidth >= 1600.dp -> 1200.dp
            maxWidth >= 1200.dp -> 1040.dp
            else -> null
        }
        val viewportWidth = maxWidth
        val viewportHeightPx = with(LocalDensity.current) { maxHeight.toPx().coerceAtLeast(1f) }

        PredictiveBackHandler(
            enabled = rootKey == "tabs" && currentTab != MainTab.SCORES && activeVideo == null
        ) { progressFlow ->
            val originTab = currentTab
            isTabGestureInProgress = true
            predictiveTabSurfaceKey = originTab
            var initialTouchY: Float? = null
            try {
                progressFlow.collect { event ->
                    if (initialTouchY == null) initialTouchY = event.touchY
                    val raw = event.progress.coerceIn(0f, 1f)
                    val eased = PredictiveBackDecelerateEasing.transform(raw)
                    val yDelta = ((event.touchY - (initialTouchY ?: event.touchY)) /
                        (viewportHeightPx * 0.45f)).coerceIn(-1f, 1f)
                    tabBackController.update(
                        progress = raw,
                        edge = event.swipeEdge,
                        yDeltaFraction = yDelta
                    )
                    tabTransitionState.seekTo(
                        fraction = (eased * 0.72f).coerceIn(0f, 0.99f),
                        targetState = MainTab.SCORES
                    )
                }
                isTabGestureInProgress = false
                currentTab = MainTab.SCORES
                rootScope.launch {
                    tabBackController.animateOutToComplete()
                }
            } catch (e: CancellationException) {
                isTabGestureInProgress = false
                rootScope.launch {
                    tabBackController.animateBackToRest()
                }
                rootScope.launch {
                    tabTransitionState.animateTo(originTab)
                }
                throw e
            }
        }

        PredictiveBackHandler(enabled = backTargetRootKey != null) { progressFlow ->
            val originKey = rootKey
            val targetKey = backTargetRootKey ?: return@PredictiveBackHandler
            isRootGestureInProgress = true
            predictiveRootSurfaceKey = originKey
            var initialTouchY: Float? = null
            try {
                progressFlow.collect { event ->
                    if (initialTouchY == null) initialTouchY = event.touchY
                    val raw = event.progress.coerceIn(0f, 1f)
                    val eased = PredictiveBackDecelerateEasing.transform(raw)
                    val yDelta = ((event.touchY - (initialTouchY ?: event.touchY)) /
                        (viewportHeightPx * 0.45f)).coerceIn(-1f, 1f)
                    rootBackController.update(
                        progress = raw,
                        edge = event.swipeEdge,
                        yDeltaFraction = yDelta
                    )
                    rootTransitionState.seekTo(
                        fraction = (eased * 0.72f).coerceIn(0f, 0.99f),
                        targetState = targetKey
                    )
                }
                isRootGestureInProgress = false
                if (openMatchId != null) {
                    openMatchId = null
                } else if (showSettings) {
                    showSettings = false
                }
                rootScope.launch {
                    rootBackController.animateOutToComplete()
                }
            } catch (e: CancellationException) {
                isRootGestureInProgress = false
                rootScope.launch {
                    rootBackController.animateBackToRest()
                }
                rootScope.launch {
                    rootTransitionState.animateTo(originKey)
                }
                throw e
            }
        }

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
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                AnimatedVisibility(
                    visible = isExpanded && rootKey == "tabs",
                    enter = expandHorizontally(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                    exit = shrinkHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec())
                ) {
                    Row(modifier = Modifier.fillMaxHeight()) {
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
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        // Adaptive: keep content readable on tablet/foldable/landscape
                        .padding(horizontal = contentMaxWidth?.let { ((viewportWidth - it) / 2).coerceAtLeast(0.dp) } ?: 0.dp)
                ) {
                    val motionScheme = MaterialTheme.motionScheme
                    @OptIn(ExperimentalSharedTransitionApi::class)
                    SharedTransitionLayout {
                    CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                    rootTransition.AnimatedContent(
                        modifier = Modifier.fillMaxSize(),
                        transitionSpec = {
                            val toSettings = targetState == "settings"
                            val fromSettings = initialState == "settings"
                            val toDetail = targetState.startsWith("detail:")
                            val predictiveActive = predictiveRootSurfaceKey == initialState
                            val transform = when {
                                toSettings -> {
                                    (slideInHorizontally(motionScheme.defaultSpatialSpec()) { it / 8 } +
                                        fadeIn(motionScheme.defaultEffectsSpec()))
                                        .togetherWith(
                                            slideOutHorizontally(motionScheme.fastSpatialSpec()) { -it / 12 } +
                                                fadeOut(motionScheme.fastEffectsSpec())
                                        )
                                }
                                fromSettings -> {
                                    val enter = if (predictiveActive) {
                                        fadeIn(motionScheme.fastEffectsSpec())
                                    } else {
                                        slideInHorizontally(motionScheme.defaultSpatialSpec()) { -it / 12 } +
                                            fadeIn(motionScheme.defaultEffectsSpec())
                                    }
                                    val exit = if (predictiveActive) {
                                        fadeOut(motionScheme.fastEffectsSpec())
                                    } else {
                                        slideOutHorizontally(motionScheme.fastSpatialSpec()) { it / 8 } +
                                            fadeOut(motionScheme.fastEffectsSpec())
                                    }
                                    enter.togetherWith(exit)
                                }
                                toDetail -> {
                                    // Container transform: card expands into page (shared bounds)
                                    fadeIn(motionScheme.defaultEffectsSpec())
                                        .togetherWith(fadeOut(motionScheme.defaultEffectsSpec()))
                                }
                                else -> {
                                    val exit = fadeOut(motionScheme.defaultEffectsSpec())
                                    fadeIn(motionScheme.fastEffectsSpec()).togetherWith(exit)
                                }
                            }
                            transform.using(SizeTransform(clip = false)).apply {
                                targetContentZIndex = if (toDetail || toSettings) 1f else 0f
                            }
                        }
                    ) { key ->
                      CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                        val isPredictiveExitingSurface = key == predictiveRootSurfaceKey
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
                                    reminderLeadMinutes = settings.reminderLeadMinutes,
                                    hideOdds = settings.hideOdds,
                                    isPinnedLive = matchId in pinnedLiveMatchIds,
                                    onTogglePinLive = { match ->
                                        viewModel.togglePinLiveActivity(
                                            match = match,
                                            latestPlay = detailState.detail?.plays?.firstOrNull()?.text
                                        )
                                    },
                                    enableInternalPredictiveBack = false,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .predictiveBackSurface(
                                            controller = rootBackController,
                                            active = isPredictiveExitingSurface
                                        )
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
                                    onResetSettings = viewModel::resetSettings,
                                    onOpenFavoriteTeam = viewModel::openFavoriteTeamSchedule,
                                    enableInternalPredictiveBack = false,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .predictiveBackSurface(
                                            controller = rootBackController,
                                            active = isPredictiveExitingSurface
                                        )
                                )
                            }

                            else -> {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    tabTransition.AnimatedContent(
                                        transitionSpec = {
                                            val returningToScores = targetState == MainTab.SCORES && initialState != MainTab.SCORES
                                            val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                                            val transform = (slideInHorizontally(motionScheme.defaultSpatialSpec()) { dir * it / 10 } +
                                                fadeIn(motionScheme.defaultEffectsSpec())).togetherWith(
                                                slideOutHorizontally(motionScheme.fastSpatialSpec()) { -dir * it / 14 } +
                                                fadeOut(motionScheme.fastEffectsSpec())
                                            )
                                            transform.apply {
                                                targetContentZIndex = if (returningToScores) 0f else 1f
                                            }
                                        }
                                    ) { tab ->
                                        val tabModifier = Modifier
                                            .fillMaxSize()
                                            .predictiveBackSurface(
                                                controller = tabBackController,
                                                active = tab == predictiveTabSurfaceKey,
                                                maxScaleReduction = 0.08f
                                            )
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
                                                hideOdds = settings.hideOdds,
                                                hideFinalScores = settings.hideFinalScores,
                                                hazeState = scoresHazeState,
                                                modifier = tabModifier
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
                                                hazeState = standingsHazeState,
                                                onLoadLeaders = viewModel::loadLeagueLeaders,
                                                onLoadRankings = viewModel::loadLeagueRankings,
                                                reminderLeadMinutes = settings.reminderLeadMinutes,
                                                renderTeamSheet = false,
                                                modifier = tabModifier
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
                                                hazeState = newsHazeState,
                                                savedNews = savedNews,
                                                onToggleSaveArticle = viewModel::toggleSavedNews,
                                                modifier = tabModifier
                                            )
                                        }
                                    }

                                    if (!isExpanded) {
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
                    }
                    }
                }
            }
        }

        UnifiedTeamScheduleSheet(
            teamScheduleState = teamScheduleState,
            favoriteTeamKeys = favTeamKeys,
            reminderLeadMinutes = settings.reminderLeadMinutes,
            onCloseTeamSchedule = viewModel::closeTeamSchedule,
            onToggleFavoriteTeam = viewModel::toggleFavoriteTeam,
            onOpenMatch = { id ->
                viewModel.closeTeamSchedule()
                openMatch(id)
            }
        )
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
    val navSurfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = navSurfaceColor.copy(alpha = 0.94f),
        tonalElevation = 3.dp,
        shadowElevation = 0.dp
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
                val isPressed by interactionSource.collectIsPressedAsState()
                val pillScale by animateFloatAsState(
                    targetValue = if (isPressed) 0.94f else 1f,
                    animationSpec = motionScheme.fastSpatialSpec(),
                    label = "nav_pill_scale"
                )

                val horizontalPadding by animateDpAsState(
                    targetValue = if (selected) 20.dp else 12.dp,
                    animationSpec = motionScheme.fastSpatialSpec(),
                    label = "nav_pill_hpad"
                )

                Box(
                    modifier = Modifier
                        .height(54.dp)
                        .widthIn(min = 54.dp)
                        .graphicsLayer {
                            scaleX = pillScale
                            scaleY = pillScale
                        }
                        .clip(CircleShape)
                        .background(pillColor)
                        .selectable(
                            selected = selected,
                            onClick = { onSelect(tab) },
                            role = Role.Tab,
                            interactionSource = interactionSource,
                            indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary)
                        )
                        .padding(horizontal = horizontalPadding)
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
                        AnimatedVisibility(
                            visible = selected,
                            enter = expandHorizontally(motionScheme.fastSpatialSpec()) + fadeIn(motionScheme.fastEffectsSpec()),
                            exit = shrinkHorizontally(motionScheme.fastSpatialSpec()) + fadeOut(motionScheme.fastEffectsSpec())
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = tabLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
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
