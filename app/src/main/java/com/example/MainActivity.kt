package com.example

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.WindowManager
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
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MenuOpen
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarDefaults
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailItemDefaults
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.MatchStatus
import com.example.notifications.LiveNotificationHelper
import com.example.ui.components.BottomProgressiveScrim
import com.example.ui.components.LocalAnimatedVisibilityScope
import com.example.ui.components.LocalSharedTransitionScope
import androidx.compose.animation.core.tween
import com.example.ui.components.PredictiveBackDecelerateEasing
import com.example.ui.components.PredictiveBackGestureController
import com.example.ui.components.PredictiveBackSystemExitEasing
import com.example.ui.components.predictiveBackEnterSurface
import com.example.ui.components.predictiveBackSurface
import com.example.ui.components.rememberAnimationsEnabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.stringsForLanguage
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.ScoresScreen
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
    NEWS("news", Icons.Rounded.Newspaper);

    fun label(strings: AppStrings): String = when (this) {
        SCORES -> strings.navScores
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
                            .maxSizePercent(0.20)
                            .build()
                    }
                    .diskCache {
                        DiskCache.Builder()
                            .directory(cacheDir.resolve("image_cache"))
                            .maxSizeBytes(64L * 1024 * 1024)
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
            val effectiveHaptic = remember(settings.hapticsEnabled, defaultHaptic) {
                if (settings.hapticsEnabled) defaultHaptic else NoOpHapticFeedback
            }
            val useSystemTheme = settings.themeMode == "SYSTEM"
            val darkTheme = settings.themeMode == "DARK"
            CompositionLocalProvider(
                LocalAppStrings provides localizedStrings,
                LocalHapticFeedback provides effectiveHaptic,
                com.example.util.LocalLiveHapticsEnabled provides settings.hapticsEnabled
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
    val teamScheduleState by viewModel.teamScheduleState.collectAsStateWithLifecycle()
    val teamPickerState by viewModel.teamPickerState.collectAsStateWithLifecycle()
    val notificationLogs by viewModel.notificationLogs.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadAlertCount.collectAsStateWithLifecycle()
    val newsTranslations by viewModel.newsTranslations.collectAsStateWithLifecycle()
    val translatingArticleIds by viewModel.translatingArticleIds.collectAsStateWithLifecycle()
    val isTranslatingFeed by viewModel.isTranslatingFeed.collectAsStateWithLifecycle()
    val followedIds = remember(followedMatches) { followedMatches.map { it.matchId }.toSet() }
    val liveMatchesCount = remember(scoreboardState.matches, favTeamKeys, followedIds) {
        if (favTeamKeys.isEmpty() && followedIds.isEmpty()) 0
        else scoreboardState.matches.count { m ->
            m.status == MatchStatus.LIVE && (
                "${m.league.id}_${m.awayTeam.id}" in favTeamKeys ||
                    "${m.league.id}_${m.homeTeam.id}" in favTeamKeys ||
                    m.id in followedIds
                )
        }
    }
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val permissionGranted by viewModel.notificationPermissionGranted.collectAsStateWithLifecycle()
    val pinnedLiveMatchIds by viewModel.pinnedLiveMatchIds.collectAsStateWithLifecycle()
    val activeVideo by viewModel.activeVideo.collectAsStateWithLifecycle()
    val savedNews by viewModel.savedNews.collectAsStateWithLifecycle()
    val regionState by viewModel.regionState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.SCORES) }
    val haptic = LocalHapticFeedback.current
    var openMatchId by rememberSaveable { mutableStateOf<String?>(null) }
    val activity = androidx.activity.compose.LocalActivity.current
    LaunchedEffect(settings.keepScreenOnLive, openMatchId) {
        if (settings.keepScreenOnLive && openMatchId != null) {
            activity?.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    // Process death restores openMatchId but not the ViewModel detail state.
    LaunchedEffect(openMatchId) {
        val id = openMatchId ?: return@LaunchedEffect
        if (detailState.detail?.match?.id != id && !detailState.isLoading) {
            viewModel.openMatchDetail(id)
        }
    }

    val scoresHazeState = rememberHazeState()
    val newsHazeState = rememberHazeState()
    val activeTabHazeState = when (currentTab) {
        MainTab.SCORES -> scoresHazeState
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
        if (!rootTransition.isRunning && !isRootGestureInProgress && !rootBackController.isGestureActive) {
            rootBackController.resetImmediate()
            predictiveRootSurfaceKey = null
        }
    }

    LaunchedEffect(currentTab) {
        if (tabTransitionState.currentState != currentTab || tabTransitionState.targetState != currentTab) {
            tabTransitionState.animateTo(currentTab)
        }
        if (!isTabGestureInProgress && !tabBackController.isGestureActive) {
            tabBackController.resetImmediate()
            predictiveTabSurfaceKey = null
        }
    }

    LaunchedEffect(tabTransition.isRunning, isTabGestureInProgress) {
        if (!tabTransition.isRunning && !isTabGestureInProgress && !tabBackController.isGestureActive) {
            tabBackController.resetImmediate()
            predictiveTabSurfaceKey = null
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val rootContext = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(settings.hapticsEnabled) {
        if (!settings.hapticsEnabled) return@LaunchedEffect
        viewModel.liveScoreHapticCue.collect { cue ->
            com.example.util.LiveScoreHaptics.play(
                context = rootContext,
                cue = cue,
                fallbackHaptics = haptic
            )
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
        if (currentTab == MainTab.NEWS) {
            viewModel.ensureNewsLoaded()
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

        val hasPlayableNewsVideo = activeVideo != null && !activeVideo?.streamUrl.isNullOrBlank()
        val backHaptic = if (settings.hapticsEnabled) haptic else null

        PredictiveBackHandler(
            enabled = rootKey == "tabs" && currentTab != MainTab.SCORES && !hasPlayableNewsVideo
        ) { progressFlow ->
            val originTab = currentTab
            val gen = tabBackController.beginGesture()
            isTabGestureInProgress = true
            predictiveTabSurfaceKey = originTab
            try {
                tabBackController.collectProgress(
                    progressFlow = progressFlow,
                    viewportHeightPx = viewportHeightPx,
                    haptic = backHaptic,
                    onProgress = { _, eased ->
                        rootScope.launch {
                            tabTransitionState.seekTo(
                                fraction = (eased * 0.50f).coerceIn(0f, 0.99f),
                                targetState = MainTab.SCORES
                            )
                        }
                    }
                )
                tabBackController.endGesture()
                isTabGestureInProgress = false
                currentTab = MainTab.SCORES
                rootScope.launch {
                    tabBackController.animateOutToComplete(durationMillis = 190)
                    tabBackController.resetIfGeneration(gen)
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
            val gen = rootBackController.beginGesture()
            isRootGestureInProgress = true
            predictiveRootSurfaceKey = originKey
            try {
                rootBackController.collectProgress(
                    progressFlow = progressFlow,
                    viewportHeightPx = viewportHeightPx,
                    haptic = backHaptic,
                    onProgress = { _, eased ->
                        rootScope.launch {
                            rootTransitionState.seekTo(
                                fraction = (eased * 0.50f).coerceIn(0f, 0.99f),
                                targetState = targetKey
                            )
                        }
                    }
                )
                rootBackController.endGesture()
                isRootGestureInProgress = false
                if (openMatchId != null) {
                    openMatchId = null
                    viewModel.closeMatchDetail()
                } else if (showSettings) {
                    showSettings = false
                }
                rootScope.launch {
                    rootBackController.animateOutToComplete(durationMillis = 190)
                    rootBackController.resetIfGeneration(gen)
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
                        shape = MaterialTheme.shapes.large,
                        containerColor = MaterialTheme.colorScheme.inverseSurface,
                        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                val railState = rememberWideNavigationRailState()
                AnimatedVisibility(
                    visible = isExpanded && rootKey == "tabs",
                    enter = expandHorizontally(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                    exit = shrinkHorizontally(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec())
                ) {
                    val railExpanded = railState.targetValue == WideNavigationRailValue.Expanded
                    Row(modifier = Modifier.fillMaxHeight()) {
                        WideNavigationRail(
                            state = railState,
                            colors = WideNavigationRailDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            header = {
                                FilledTonalIconButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        rootScope.launch { railState.toggle() }
                                    },
                                    shapes = IconButtonDefaults.shapes(),
                                    modifier = Modifier
                                        .padding(start = 16.dp, top = 8.dp, bottom = 8.dp)
                                        .testTag("wide_rail_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (railExpanded) Icons.Rounded.MenuOpen else Icons.Rounded.Menu,
                                        contentDescription = strings.appName
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = tab == currentTab
                                val tabLabel = tab.label(strings)
                                WideNavigationRailItem(
                                    railExpanded = railExpanded,
                                    selected = selected,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        currentTab = tab
                                    },
                                    icon = {
                                        TabIconWithBadge(
                                            tab = tab,
                                            selected = selected,
                                            label = tabLabel,
                                            hasLiveDot = tab == MainTab.SCORES && liveMatchesCount > 0,
                                            tint = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                            dotRingColor = MaterialTheme.colorScheme.surfaceContainerLow
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tabLabel,
                                            style = if (selected) {
                                                MaterialTheme.typography.labelLargeEmphasized
                                            } else {
                                                MaterialTheme.typography.labelLarge
                                            },
                                            maxLines = 1
                                        )
                                    },
                                    colors = WideNavigationRailItemDefaults.colors(
                                        selectedIndicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        selectedTextColorTopIconPosition = MaterialTheme.colorScheme.onSurface,
                                        selectedTextColorStartIconPosition = MaterialTheme.colorScheme.onSurface
                                    ),
                                    modifier = Modifier
                                        .semantics {
                                            if (tab == MainTab.SCORES && liveMatchesCount > 0) {
                                                stateDescription = "LIVE $liveMatchesCount"
                                            }
                                        }
                                        .testTag("nav_tab_${tab.route}")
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
                                predictiveActive -> {
                                    // Keep the peeling foreground screen opaque during drag (0..0.52)
                                    // and fade cleanly only after commit while the destination lifts underneath.
                                    fadeIn(tween(durationMillis = 120, easing = PredictiveBackDecelerateEasing))
                                        .togetherWith(
                                            fadeOut(
                                                tween(
                                                    durationMillis = 140,
                                                    delayMillis = 160,
                                                    easing = PredictiveBackSystemExitEasing
                                                )
                                            )
                                        )
                                }
                                fromSettings -> {
                                    (slideInHorizontally(motionScheme.defaultSpatialSpec()) { -it / 12 } +
                                        fadeIn(motionScheme.defaultEffectsSpec()))
                                        .togetherWith(
                                            slideOutHorizontally(motionScheme.fastSpatialSpec()) { it / 8 } +
                                                fadeOut(motionScheme.fastEffectsSpec())
                                        )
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
                                targetContentZIndex = when {
                                    toDetail || toSettings -> 1f
                                    predictiveActive -> -1f
                                    else -> 0f
                                }
                            }
                        }
                    ) { key ->
                      CompositionLocalProvider(LocalAnimatedVisibilityScope provides this) {
                        val isPredictiveExitingSurface = key == predictiveRootSurfaceKey
                        val isPredictiveEnteringSurface = predictiveRootSurfaceKey != null && key != predictiveRootSurfaceKey
                        when {
                            key.startsWith("detail:") -> {
                                val matchId = key.removePrefix("detail:")
                                val isFollowed = followedMatches.any { it.matchId == matchId }
                                MatchDetailScreen(
                                    state = detailState,
                                    routeMatchId = matchId,
                                    isFollowed = isFollowed,
                                    onBack = { openMatchId = null; viewModel.closeMatchDetail() },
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
                                    onRetryDetail = viewModel::retryMatchDetail,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .predictiveBackSurface(
                                            controller = rootBackController,
                                            active = isPredictiveExitingSurface,
                                            maxScaleReduction = 0.10f,
                                            cornerRadius = 28.dp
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
                                    onClearMemoryCaches = viewModel::clearMemoryCaches,
                                    regionState = regionState,
                                    onSelectRegion = viewModel::selectRegion,
                                    onLocateRegion = viewModel::detectRegionViaLocation,
                                    onLocationPermissionDenied = viewModel::markLocationPermissionDenied,
                                    enableInternalPredictiveBack = false,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .predictiveBackSurface(
                                            controller = rootBackController,
                                            active = isPredictiveExitingSurface,
                                            maxScaleReduction = 0.10f,
                                            cornerRadius = 28.dp
                                        )
                                        .predictiveBackEnterSurface(
                                            controller = rootBackController,
                                            active = isPredictiveEnteringSurface,
                                            initialScale = 0.96f,
                                            parallaxFraction = 0.03f,
                                            maxScrimAlpha = 0.22f
                                        )
                                )
                            }

                            else -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .predictiveBackEnterSurface(
                                            controller = rootBackController,
                                            active = isPredictiveEnteringSurface,
                                            initialScale = 0.96f,
                                            parallaxFraction = 0.03f,
                                            maxScrimAlpha = 0.22f
                                        )
                                ) {
                                    tabTransition.AnimatedContent(
                                        transitionSpec = {
                                            val returningToScores = targetState == MainTab.SCORES && initialState != MainTab.SCORES
                                            val predictiveTabActive = predictiveTabSurfaceKey == initialState
                                            val dir = if (targetState.ordinal >= initialState.ordinal) 1 else -1
                                            val transform = if (predictiveTabActive) {
                                                fadeIn(tween(durationMillis = 120, easing = PredictiveBackDecelerateEasing))
                                                    .togetherWith(
                                                        fadeOut(
                                                            tween(
                                                                durationMillis = 140,
                                                                delayMillis = 160,
                                                                easing = PredictiveBackSystemExitEasing
                                                            )
                                                        )
                                                    )
                                            } else {
                                                (slideInHorizontally(motionScheme.defaultSpatialSpec()) { dir * it / 10 } +
                                                    fadeIn(motionScheme.defaultEffectsSpec())).togetherWith(
                                                    slideOutHorizontally(motionScheme.fastSpatialSpec()) { -dir * it / 14 } +
                                                    fadeOut(motionScheme.fastEffectsSpec())
                                                )
                                            }
                                            transform.using(SizeTransform(clip = false)).apply {
                                                targetContentZIndex = when {
                                                    predictiveTabActive -> -1f
                                                    returningToScores -> 0f
                                                    else -> 1f
                                                }
                                            }
                                        }
                                    ) { tab ->
                                        val isTabExiting = tab == predictiveTabSurfaceKey
                                        val isTabEntering = predictiveTabSurfaceKey != null && tab != predictiveTabSurfaceKey
                                        val tabModifier = Modifier
                                            .fillMaxSize()
                                            .predictiveBackSurface(
                                                controller = tabBackController,
                                                active = isTabExiting,
                                                maxScaleReduction = 0.08f,
                                                cornerRadius = 28.dp
                                            )
                                            .predictiveBackEnterSurface(
                                                controller = tabBackController,
                                                active = isTabEntering,
                                                initialScale = 0.97f,
                                                parallaxFraction = 0.025f,
                                                maxScrimAlpha = 0.16f
                                            )
                                        when (tab) {
                                            MainTab.SCORES -> ScoresScreen(
                                                state = scoreboardState,
                                                followedMatches = followedMatches,
                                                onSelectDateOffset = viewModel::selectDateOffset,
                                                onSearchChange = viewModel::updateSearchQuery,
                                                onRefresh = { viewModel.refreshScores(isManual = true) },
                                                onOpenMatch = openMatch,
                                                onToggleFollow = viewModel::toggleFollowMatch,
                                                unreadAlertCount = unreadCount,
                                                onOpenSettings = openSettings,
                                                favoriteTeams = favoriteTeams,
                                                teamPickerState = teamPickerState,
                                                onLoadTeamPickerLeague = viewModel::loadTeamsForPicker,
                                                onSearchTeams = viewModel::searchTeamsForPicker,
                                                onClearTeamSearch = viewModel::clearTeamSearch,
                                                onToggleFavoriteTeam = viewModel::toggleFavoriteTeam,
                                                onRemoveFavoriteTeam = viewModel::removeFavoriteTeam,
                                                onOpenFavoriteTeam = viewModel::openFavoriteTeamSchedule,
                                                regionState = regionState,
                                                onSelectRegion = viewModel::selectRegion,
                                                onLocateRegion = viewModel::detectRegionViaLocation,
                                                onLocationPermissionDenied = viewModel::markLocationPermissionDenied,
                                                hideSpoilers = settings.hideSpoilers,
                                                hideOdds = settings.hideOdds,
                                                hideFinalScores = settings.hideFinalScores,
                                                hazeState = scoresHazeState,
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
                                                regionState = regionState,
                                                onSelectRegion = viewModel::selectRegion,
                                                onLocateRegion = viewModel::detectRegionViaLocation,
                                                onLocationPermissionDenied = viewModel::markLocationPermissionDenied,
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
                                                .padding(horizontal = 16.dp, vertical = 8.dp)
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
    val navContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f)
    Surface(
        modifier = modifier.widthIn(max = 360.dp),
        shape = CircleShape,
        color = navContainerColor,
        tonalElevation = 2.dp,
        shadowElevation = 0.dp
    ) {
        ShortNavigationBar(
            containerColor = Color.Transparent,
            windowInsets = WindowInsets(0, 0, 0, 0),
            modifier = Modifier.fillMaxWidth()
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val tabLabel = tab.label(strings)
                ShortNavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(tab) },
                    iconPosition = NavigationItemIconPosition.Start,
                    icon = {
                        TabIconWithBadge(
                            tab = tab,
                            selected = selected,
                            label = tabLabel,
                            hasLiveDot = tab == MainTab.SCORES && liveMatchesCount > 0,
                            tint = if (selected) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            dotRingColor = if (selected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                navContainerColor
                            }
                        )
                    },
                    label = {
                        Text(
                            text = tabLabel,
                            style = if (selected) {
                                MaterialTheme.typography.labelLargeEmphasized
                            } else {
                                MaterialTheme.typography.labelLarge
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = ShortNavigationBarItemDefaults.colors(
                        selectedIndicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        selectedTextColorTopIconPosition = MaterialTheme.colorScheme.onSurface,
                        selectedTextColorStartIconPosition = MaterialTheme.colorScheme.onSurface,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier
                        .semantics {
                            if (tab == MainTab.SCORES && liveMatchesCount > 0) {
                                stateDescription = "LIVE $liveMatchesCount"
                            }
                        }
                        .testTag("nav_tab_${tab.route}")
                )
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
    val iconScale = androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "tab_icon_scale"
    )
    if (hasLiveDot) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = tab.icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer {
                        val s = iconScale.value
                        scaleX = s
                        scaleY = s
                    }
            )
            val liveColor = MaterialTheme.colorScheme.error
            val haloMotion = MaterialTheme.motionScheme
            val haloProgress = remember { androidx.compose.animation.core.Animatable(0f) }
            val animationsEnabled = rememberAnimationsEnabled()
            LaunchedEffect(animationsEnabled) {
                if (!animationsEnabled) return@LaunchedEffect
                while (true) {
                    haloProgress.snapTo(0f)
                    haloProgress.animateTo(1f, haloMotion.slowEffectsSpec())
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-2).dp)
                    .size(10.dp)
                    .drawBehind {
                        val p = haloProgress.value
                        val r = size.minDimension * 0.5f * (0.9f + p * 1.15f)
                        drawCircle(
                            color = liveColor.copy(alpha = (1f - p) * 0.55f),
                            radius = r
                        )
                    }
                    .clip(CircleShape)
                    .background(dotRingColor)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(liveColor)
            )
        }
    } else {
        Icon(
            imageVector = tab.icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer {
                    val s = iconScale.value
                    scaleX = s
                    scaleY = s
                }
        )
    }
}
