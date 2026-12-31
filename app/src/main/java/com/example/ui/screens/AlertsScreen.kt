package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MoneyOff
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.imageLoader
import com.example.R
import com.example.data.model.AlertSettings
import com.example.data.model.AlertType
import com.example.data.model.FavoriteTeam
import com.example.data.model.FollowedMatch
import com.example.data.model.NotificationRecord
import com.example.data.model.SportLeague
import com.example.data.model.UserMatchPick
import com.example.ui.components.BottomProgressiveScrim
import com.example.ui.components.PredictiveBackContainer
import com.example.ui.components.ProgressiveGlassHeader
import com.example.ui.components.RegionPickerSheet
import com.example.ui.components.readableTeamAccent
import com.example.ui.components.segmentedListItemShape
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.extraStrings
import com.example.ui.i18n.localizedShortName
import com.example.util.RegionUiState
import com.example.util.SportRegion
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class
)
@Composable
fun AlertsScreen(
    settings: AlertSettings,
    permissionGranted: Boolean,
    followedMatches: List<FollowedMatch>,
    logs: List<NotificationRecord>,
    onBack: () -> Unit,
    onPermissionResult: (Boolean) -> Unit,
    onUpdateSettings: ((AlertSettings) -> AlertSettings) -> Unit,
    onUpdateMatchAlert: (FollowedMatch, Boolean, Boolean, Boolean) -> Unit,
    onUnfollowMatch: (String) -> Unit,
    onSendTestPush: () -> Unit,
    onMarkRead: (Long) -> Unit,
    onMarkAllRead: () -> Unit,
    onClearLogs: () -> Unit,
    onOpenMatch: (String) -> Unit,
    pinnedLeagueIds: List<String> = emptyList(),
    favoriteTeams: List<FavoriteTeam> = emptyList(),
    onUnpinLeague: (SportLeague) -> Unit = {},
    onRemoveFavoriteTeam: (String) -> Unit = {},
    onResetSettings: () -> Unit = {},
    userPicks: List<UserMatchPick> = emptyList(),
    onClearPicks: () -> Unit = {},
    onOpenFavoriteTeam: (FavoriteTeam) -> Unit = {},
    onExportTracking: () -> String = { "" },
    onClearMemoryCaches: () -> Unit = {},
    regionState: RegionUiState = RegionUiState(),
    onSelectRegion: (SportRegion?) -> Unit = {},
    onLocateRegion: () -> Unit = {},
    onLocationPermissionDenied: () -> Unit = {},
    enableInternalPredictiveBack: Boolean = true,
    modifier: Modifier = Modifier
) {
    val strings = appStrings
    val extra = extraStrings
    val locale = LocalLocale.current.platformLocale
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onPermissionResult(granted)
    }

    val ambientPrimary = MaterialTheme.colorScheme.primary
    val ambientTertiary = MaterialTheme.colorScheme.tertiary
    val logTimeFormatter = remember(locale) { SimpleDateFormat("MM/dd HH:mm", locale) }
    val listState = rememberLazyListState()
    val hazeState = rememberHazeState()
    val density = LocalDensity.current
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val headerHeightDp = remember(headerHeightPx, density) {
        if (headerHeightPx > 0) with(density) { headerHeightPx.toDp() } else 96.dp
    }
    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 12 }
    }

    var showLanguageSheet by remember { mutableStateOf(false) }
    var showRegionSheet by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var isClearingCache by remember { mutableStateOf(false) }
    var cacheSizeBytes by remember { mutableLongStateOf(0L) }
    val coroutineScope = rememberCoroutineScope()

    val systemNotifAllowed = remember(context, permissionGranted, settings.notificationsEnabled) {
        isSystemNotificationsEnabled(context)
    }

    LaunchedEffect(context, followedMatches.size, favoriteTeams.size, pinnedLeagueIds.size, logs.size) {
        cacheSizeBytes = withContext(Dispatchers.IO) {
            collectCacheSizeBytes(context)
        }
    }

    val unreadCount = remember(logs) { logs.count { !it.isRead } }

    val activeOk = settings.notificationsEnabled &&
        (permissionGranted || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU)
    val selectedLanguage = AppLanguage.fromCode(settings.languageCode)
    val currentLangLabel = if (selectedLanguage == AppLanguage.SYSTEM) {
        strings.languageSystemOption
    } else {
        selectedLanguage.nativeLabel
    }

    PredictiveBackContainer(
        onBack = onBack,
        enabled = enableInternalPredictiveBack && !showLanguageSheet && !showRegionSheet && !showResetDialog,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .align(Alignment.TopCenter)
                    .hazeSource(hazeState),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = headerHeightDp + 8.dp,
                    bottom = navBarBottom + 98.dp
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // System notification permission banner (Android 13+)
                if (!permissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    item(key = "perm_banner") {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.NotificationsOff,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = strings.allowSystemNotifications,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    shapes = ButtonDefaults.shapes(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = MaterialTheme.colorScheme.onError
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("request_notification_permission_btn")
                                ) {
                                    Text(strings.allowAction, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Overview hero status card
                item(key = "overview_hero_card") {
                    val heroContainer by animateColorAsState(
                        targetValue = if (activeOk) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                        label = "hero_container"
                    )
                    val heroAccent = if (activeOk) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = heroContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = heroAccent.copy(alpha = 0.16f),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (activeOk) {
                                                Icons.Rounded.NotificationsActive
                                            } else {
                                                Icons.Rounded.NotificationsOff
                                            },
                                            contentDescription = null,
                                            tint = heroAccent,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (activeOk) extra.liveAlertsActive else extra.liveAlertsPaused,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    val syncLabel = if (settings.autoPollSeconds <= 0) {
                                        extra.manualSyncMode
                                    } else {
                                        String.format(locale, extra.autoSyncSecondsFormat, settings.autoPollSeconds)
                                    }
                                    Text(
                                        text = syncLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SettingsStatPill(
                                    count = followedMatches.size,
                                    label = extra.statFollowedMatches,
                                    icon = Icons.Rounded.NotificationsActive,
                                    modifier = Modifier.weight(1f)
                                )
                                SettingsStatPill(
                                    count = favoriteTeams.size,
                                    label = extra.statFavoriteTeams,
                                    icon = Icons.Rounded.Favorite,
                                    modifier = Modifier.weight(1f)
                                )
                                SettingsStatPill(
                                    count = pinnedLeagueIds.size,
                                    label = extra.statPinnedLeagues,
                                    icon = Icons.Rounded.PushPin,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // SECTION: Appearance & Display
                item(key = "section_appearance_header") {
                    SettingsSectionHeader(
                        icon = Icons.Rounded.Palette,
                        title = extra.appearanceSection
                    )
                }

                item(key = "pref_theme_mode") {
                    val themeModes = listOf(
                        Triple("SYSTEM", extra.themeSystem, Icons.Rounded.AutoMode),
                        Triple("LIGHT", extra.themeLight, Icons.Rounded.LightMode),
                        Triple("DARK", extra.themeDark, Icons.Rounded.DarkMode)
                    )
                    val activeMode = settings.themeMode.ifBlank {
                        if (settings.darkTheme) "DARK" else "LIGHT"
                    }
                    val interactions = remember { List(themeModes.size) { MutableInteractionSource() } }
                    Surface(
                        shape = segmentedListItemShape(0, 8),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SettingsRowIcon(
                                    icon = when (activeMode) {
                                        "LIGHT" -> Icons.Rounded.LightMode
                                        "DARK" -> Icons.Rounded.DarkMode
                                        else -> Icons.Rounded.AutoMode
                                    },
                                    active = true
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = extra.themeModeTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = extra.themeModeSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            ButtonGroup(
                                modifier = Modifier.fillMaxWidth(),
                                overflowIndicator = { menuState ->
                                    ButtonGroupDefaults.OverflowIndicator(menuState = menuState)
                                }
                            ) {
                                themeModes.forEachIndexed { idx, (modeKey, modeLabel, modeIcon) ->
                                    val selected = activeMode.equals(modeKey, ignoreCase = true)
                                    customItem(
                                        buttonGroupContent = {
                                            ToggleButton(
                                                checked = selected,
                                                onCheckedChange = { checked ->
                                                    if (checked) {
                                                        onUpdateSettings {
                                                            it.copy(
                                                                themeMode = modeKey,
                                                                darkTheme = modeKey == "DARK"
                                                            )
                                                        }
                                                    }
                                                },
                                                shapes = when (idx) {
                                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                                    themeModes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                                },
                                                colors = ToggleButtonDefaults.colors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                                ),
                                                interactionSource = interactions[idx],
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .animateWidth(interactions[idx])
                                            ) {
                                                Icon(
                                                    imageVector = modeIcon,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = modeLabel,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Visible
                                                )
                                            }
                                        },
                                        menuContent = { state ->
                                            DropdownMenuItem(
                                                text = { Text(modeLabel) },
                                                onClick = {
                                                    onUpdateSettings {
                                                        it.copy(
                                                            themeMode = modeKey,
                                                            darkTheme = modeKey == "DARK"
                                                        )
                                                    }
                                                    state.dismiss()
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "pref_hide_spoilers") {
                    SettingsSwitchCard(
                        icon = Icons.Rounded.VisibilityOff,
                        title = extra.hideSpoilersTitle,
                        subtitle = extra.hideSpoilersSubtitle,
                        checked = settings.hideSpoilers,
                        shape = segmentedListItemShape(1, 8),
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(hideSpoilers = checked) }
                        }
                    )
                }

                item(key = "pref_hide_odds") {
                    SettingsSwitchCard(
                        icon = Icons.Rounded.MoneyOff,
                        title = extra.hideOddsTitle,
                        subtitle = extra.hideOddsSubtitle,
                        checked = settings.hideOdds,
                        shape = segmentedListItemShape(2, 8),
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(hideOdds = checked) }
                        }
                    )
                }

                item(key = "pref_haptics") {
                    SettingsSwitchCard(
                        icon = Icons.Rounded.TouchApp,
                        title = extra.hapticsTitle,
                        subtitle = extra.hapticsSubtitle,
                        checked = settings.hapticsEnabled,
                        shape = segmentedListItemShape(3, 8),
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(hapticsEnabled = checked) }
                        }
                    )
                }

                item(key = "pref_keep_screen_on") {
                    SettingsSwitchCard(
                        icon = Icons.Rounded.BrightnessHigh,
                        title = extra.keepScreenOnTitle,
                        subtitle = extra.keepScreenOnSubtitle,
                        checked = settings.keepScreenOnLive,
                        shape = segmentedListItemShape(4, 8),
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(keepScreenOnLive = checked) }
                        }
                    )
                }

                item(key = "pref_hide_final") {
                    SettingsSwitchCard(
                        icon = Icons.Rounded.SportsScore,
                        title = extra.hideFinalScoresTitle,
                        subtitle = extra.hideFinalScoresSubtitle,
                        checked = settings.hideFinalScores,
                        shape = segmentedListItemShape(5, 8),
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(hideFinalScores = checked) }
                        }
                    )
                }

                item(key = "pref_language") {
                    SettingsActionCard(
                        icon = Icons.Rounded.Language,
                        title = strings.languageSectionTitle,
                        subtitle = currentLangLabel,
                        shape = segmentedListItemShape(6, 8),
                        onClick = { showLanguageSheet = true }
                    )
                }

                item(key = "pref_region") {
                    val regionName = regionState.activeRegion.displayName(strings.language)
                    val leaguePreview = regionState.activeRegion.teamDirectoryLeagues
                        .take(3)
                        .joinToString(" · ") { it.localizedShortName(strings.language) }
                    SettingsActionCard(
                        icon = Icons.Rounded.LocationOn,
                        title = extra.regionPickerTitle,
                        subtitle = "$regionName · $leaguePreview",
                        shape = segmentedListItemShape(7, 8),
                        onClick = { showRegionSheet = true }
                    )
                }

                // SECTION: Live Notifications
                item(key = "section_notifications_header") {
                    SettingsSectionHeader(
                        icon = Icons.Rounded.NotificationsActive,
                        title = strings.notificationsSectionTitle,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }

                item(key = "notif_master") {
                    SettingsSwitchCard(
                        icon = Icons.Rounded.NotificationsActive,
                        title = strings.realtimeNotifications,
                        subtitle = strings.followedOnlyAlertsHint,
                        checked = settings.notificationsEnabled,
                        shape = segmentedListItemShape(0, 6),
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(notificationsEnabled = checked) }
                        }
                    )
                }

                item(key = "notif_types") {
                    val alertOptions = listOf(
                        Triple(strings.alertScoring, settings.scoreAlerts) {
                            onUpdateSettings { s -> s.copy(scoreAlerts = !s.scoreAlerts) }
                        },
                        Triple(strings.alertLeadChange, settings.leadChangeAlerts) {
                            onUpdateSettings { s -> s.copy(leadChangeAlerts = !s.leadChangeAlerts) }
                        },
                        Triple(strings.alertKickoff, settings.kickoffReminders) {
                            onUpdateSettings { s -> s.copy(kickoffReminders = !s.kickoffReminders) }
                        },
                        Triple(strings.alertFinal, settings.finalScoreAlerts) {
                            onUpdateSettings { s -> s.copy(finalScoreAlerts = !s.finalScoreAlerts) }
                        }
                    )
                    val alertInteractions = remember { List(alertOptions.size) { MutableInteractionSource() } }
                    Surface(
                        shape = segmentedListItemShape(1, 6),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SettingsRowIcon(
                                    icon = Icons.Rounded.Tune,
                                    active = settings.notificationsEnabled
                                )
                                Text(
                                    text = extra.alertTypesTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (settings.notificationsEnabled) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                    }
                                )
                            }
                            ButtonGroup(
                                modifier = Modifier.fillMaxWidth(),
                                overflowIndicator = { menuState ->
                                    ButtonGroupDefaults.OverflowIndicator(menuState = menuState)
                                }
                            ) {
                                alertOptions.forEachIndexed { idx, (label, checked, onToggle) ->
                                    customItem(
                                        buttonGroupContent = {
                                            ToggleButton(
                                                checked = checked,
                                                enabled = settings.notificationsEnabled,
                                                onCheckedChange = { onToggle() },
                                                shapes = when (idx) {
                                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                                    alertOptions.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                                },
                                                colors = ToggleButtonDefaults.colors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                                ),
                                                interactionSource = alertInteractions[idx],
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .animateWidth(alertInteractions[idx])
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Visible
                                                )
                                            }
                                        },
                                        menuContent = { state ->
                                            DropdownMenuItem(
                                                text = { Text(label) },
                                                onClick = {
                                                    onToggle()
                                                    state.dismiss()
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "notif_vibration") {
                    SettingsSwitchCard(
                        icon = Icons.Rounded.Vibration,
                        title = extra.vibrationTitle,
                        subtitle = extra.vibrationSubtitle,
                        checked = settings.vibrationEnabled,
                        enabled = settings.notificationsEnabled,
                        shape = segmentedListItemShape(2, 6),
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(vibrationEnabled = checked) }
                        }
                    )
                }

                item(key = "notif_quiet_hours") {
                    QuietHoursSettingsCard(
                        settings = settings,
                        enabled = settings.notificationsEnabled,
                        shape = segmentedListItemShape(3, 6),
                        onUpdate = onUpdateSettings
                    )
                }

                item(key = "notif_reminder_lead") {
                    ReminderLeadTimeCard(
                        reminderLeadMinutes = settings.reminderLeadMinutes,
                        shape = segmentedListItemShape(4, 6),
                        onSelectMinutes = { mins ->
                            onUpdateSettings { it.copy(reminderLeadMinutes = mins) }
                        }
                    )
                }

                item(key = "notif_channel_status") {
                    SettingsActionCard(
                        icon = Icons.Rounded.NotificationsActive,
                        title = extra.systemNotifTitle,
                        subtitle = if (systemNotifAllowed) extra.systemNotifAllowedSub else extra.systemNotifBlockedSub,
                        iconTint = if (systemNotifAllowed) null else MaterialTheme.colorScheme.error,
                        shape = segmentedListItemShape(5, 6),
                        onClick = { openAppNotificationSettings(context) }
                    )
                }

                // SECTION: Data & Sync
                item(key = "section_sync_header") {
                    SettingsSectionHeader(
                        icon = Icons.Rounded.Sync,
                        title = extra.dataSyncSection,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }

                item(key = "sync_interval") {
                    val pollOptions = listOf(
                        15 to "15s",
                        30 to "30s",
                        60 to "60s",
                        0 to extra.pollManualOption
                    )
                    val pollInteractions = remember { List(pollOptions.size) { MutableInteractionSource() } }
                    Surface(
                        shape = segmentedListItemShape(0, 3),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SettingsRowIcon(icon = Icons.Rounded.Speed, active = true)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = extra.pollIntervalTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (settings.autoPollSeconds <= 0) {
                                            extra.pollManualSub
                                        } else {
                                            strings.autoPollHint
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            ButtonGroup(
                                modifier = Modifier.fillMaxWidth(),
                                overflowIndicator = { menuState ->
                                    ButtonGroupDefaults.OverflowIndicator(menuState = menuState)
                                }
                            ) {
                                pollOptions.forEachIndexed { idx, (sec, label) ->
                                    val selected = settings.autoPollSeconds == sec
                                    customItem(
                                        buttonGroupContent = {
                                            ToggleButton(
                                                checked = selected,
                                                onCheckedChange = { checked ->
                                                    if (checked) {
                                                        onUpdateSettings { s -> s.copy(autoPollSeconds = sec) }
                                                    }
                                                },
                                                shapes = when (idx) {
                                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                                    pollOptions.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                                },
                                                colors = ToggleButtonDefaults.colors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    checkedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                    checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                                ),
                                                interactionSource = pollInteractions[idx],
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .animateWidth(pollInteractions[idx])
                                                    .testTag("poll_chip_$sec")
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    maxLines = 2
                                                )
                                            }
                                        },
                                        menuContent = { state ->
                                            DropdownMenuItem(
                                                text = { Text(label) },
                                                onClick = {
                                                    onUpdateSettings { s -> s.copy(autoPollSeconds = sec) }
                                                    state.dismiss()
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "storage_cache_card") {
                    SettingsActionCard(
                        icon = Icons.Rounded.CleaningServices,
                        title = if (isClearingCache) extra.clearingCacheTitle else extra.clearCacheTitle,
                        subtitle = String.format(locale, extra.cacheSizeFormat, formatByteSize(cacheSizeBytes)),
                        shape = segmentedListItemShape(1, 3),
                        onClick = {
                            if (!isClearingCache) {
                                isClearingCache = true
                                coroutineScope.launch {
                                    withContext(Dispatchers.IO) {
                                        runCatching {
                                            context.imageLoader.memoryCache?.clear()
                                            context.imageLoader.diskCache?.clear()
                                            // Never delete cacheDir itself: OkHttp/Coil
                                            // journals live there and break until restart.
                                            onClearMemoryCaches()
                                        }
                                    }
                                    cacheSizeBytes = withContext(Dispatchers.IO) {
                                        collectCacheSizeBytes(context)
                                    }
                                    isClearingCache = false
                                }
                            }
                        }
                    )
                }

                item(key = "reset_defaults") {
                    SettingsActionCard(
                        icon = Icons.Rounded.RestartAlt,
                        title = extra.resetDefaultsTitle,
                        subtitle = extra.resetDefaultsSubtitle,
                        iconTint = MaterialTheme.colorScheme.error,
                        shape = segmentedListItemShape(2, 3),
                        onClick = { showResetDialog = true }
                    )
                }

                // SECTION: My Follows
                if (pinnedLeagueIds.isNotEmpty() || favoriteTeams.isNotEmpty() || followedMatches.isNotEmpty()) {
                    item(key = "section_follows_header") {
                        SettingsSectionHeader(
                            icon = Icons.Rounded.Favorite,
                            title = extra.myFollowsSection,
                            badgeCount = pinnedLeagueIds.size + favoriteTeams.size + followedMatches.size,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }

                if (pinnedLeagueIds.isNotEmpty() || favoriteTeams.isNotEmpty()) {
                    item(key = "favorites_management_card") {
                        Surface(
                            shape = if (followedMatches.isEmpty()) {
                                RoundedCornerShape(28.dp)
                            } else {
                                segmentedListItemShape(0, followedMatches.size + 1)
                            },
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (pinnedLeagueIds.isNotEmpty()) {
                                    Text(
                                        text = extra.pinnedLeaguesLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 2.dp)
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(0.dp)
                                    ) {
                                        pinnedLeagueIds.forEach { lgId ->
                                            val lg = SportLeague.fromId(lgId)
                                            Box(
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .clip(CircleShape)
                                                    .clickable(role = Role.Button) { onUnpinLeague(lg) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = MaterialTheme.colorScheme.primaryContainer,
                                                    modifier = Modifier.height(36.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        modifier = Modifier.padding(horizontal = 12.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.PushPin,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Text(
                                                            text = lg.localizedShortName(strings.language),
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 2
                                                        )
                                                        Icon(
                                                            imageVector = Icons.Rounded.Close,
                                                            contentDescription = strings.close,
                                                            tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                if (favoriteTeams.isNotEmpty()) {
                                    Text(
                                        text = extra.favoriteTeamsLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 2.dp)
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(0.dp)
                                    ) {
                                        favoriteTeams.forEach { team ->
                                            val accent = readableTeamAccent(team.colorHex, MaterialTheme.colorScheme.secondary)
                                            Box(
                                                modifier = Modifier.height(48.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = accent.copy(alpha = 0.2f),
                                                    modifier = Modifier
                                                        .matchParentSize()
                                                        .padding(vertical = 6.dp)
                                                ) {}
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.height(48.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        modifier = Modifier
                                                            .weight(1f, fill = false)
                                                            .height(48.dp)
                                                            .clip(CircleShape)
                                                            .clickable(role = Role.Button) { onOpenFavoriteTeam(team) }
                                                            .padding(start = 12.dp, end = 4.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Favorite,
                                                            contentDescription = null,
                                                            tint = accent,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Text(
                                                            text = team.name,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Visible
                                                        )
                                                    }
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .clip(CircleShape)
                                                            .clickable(role = Role.Button) { onRemoveFavoriteTeam(team.teamKey) }
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Close,
                                                            contentDescription = strings.close,
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(16.dp)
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

                if (followedMatches.isNotEmpty()) {
                    val hasFavCard = pinnedLeagueIds.isNotEmpty() || favoriteTeams.isNotEmpty()
                    val totalGroupCount = followedMatches.size + if (hasFavCard) 1 else 0
                    val baseOffset = if (hasFavCard) 1 else 0
                    itemsIndexed(
                        items = followedMatches,
                        key = { _, it -> it.matchId },
                        contentType = { _, _ -> "followed_match" }
                    ) { idx, item ->
                        Surface(
                            onClick = { onOpenMatch(item.matchId) },
                            shape = segmentedListItemShape(idx + baseOffset, totalGroupCount),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth().animateItem(fadeInSpec = MaterialTheme.motionScheme.fastEffectsSpec(), fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(), placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                        ) {
                            Column(
                                modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.NotificationsActive,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Visible
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.ChevronRight,
                                            contentDescription = strings.viewMatchCd,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        FilledTonalIconButton(
                                            onClick = { onUnfollowMatch(item.matchId) },
                                            shapes = IconButtonDefaults.shapes(),
                                            modifier = Modifier.testTag("unfollow_${item.matchId}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = strings.unfollowCd,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val chipColors = ToggleButtonDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer, contentColor = MaterialTheme.colorScheme.onSurfaceVariant, checkedContainerColor = MaterialTheme.colorScheme.primaryContainer, checkedContentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                                    ToggleButton(checked = item.alertScoring, onCheckedChange = { onUpdateMatchAlert(item, !item.alertScoring, item.alertKickoff, item.alertFinal) }, shapes = ToggleButtonDefaults.shapesFor(36.dp), colors = chipColors, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp), modifier = Modifier.minimumInteractiveComponentSize().heightIn(min = 36.dp)) { Text(strings.alertScoring, maxLines = 2) }
                                    ToggleButton(checked = item.alertKickoff, onCheckedChange = { onUpdateMatchAlert(item, item.alertScoring, !item.alertKickoff, item.alertFinal) }, shapes = ToggleButtonDefaults.shapesFor(36.dp), colors = chipColors, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp), modifier = Modifier.minimumInteractiveComponentSize().heightIn(min = 36.dp)) { Text(strings.alertKickoff, maxLines = 2) }
                                    ToggleButton(checked = item.alertFinal, onCheckedChange = { onUpdateMatchAlert(item, item.alertScoring, item.alertKickoff, !item.alertFinal) }, shapes = ToggleButtonDefaults.shapesFor(36.dp), colors = chipColors, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp), modifier = Modifier.minimumInteractiveComponentSize().heightIn(min = 36.dp)) { Text(strings.alertFinal, maxLines = 2) }
                                }
                            }
                        }
                    }
                }

                // SECTION: Push Notification Logs
                item(key = "history_section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, bottom = 6.dp, start = 4.dp, end = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 6.dp)
                        ) {
                            Text(
                                text = strings.notificationLogsTitle,
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 2,
                                overflow = TextOverflow.Visible,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (logs.isNotEmpty()) {
                                val unreadLogCount = remember(logs) { logs.count { !it.isRead } }
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ) {
                                    Text("${logs.size}")
                                }
                                if (unreadLogCount > 0) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.errorContainer
                                    ) {
                                        Text(
                                            text = String.format(locale, strings.unreadFormat, unreadLogCount),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            maxLines = 2,
                                            overflow = TextOverflow.Visible,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (logs.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    shapes = ButtonDefaults.shapes(),
                                                                        onClick = onMarkAllRead,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Rounded.DoneAll, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.markAllRead, maxLines = 2)
                                }
                                TextButton(
                                    shapes = ButtonDefaults.shapes(),
                                                                        onClick = onClearLogs,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(strings.clear, color = MaterialTheme.colorScheme.error, maxLines = 2)
                                }
                            }
                        }
                    }
                }

                if (logs.isEmpty()) {
                    item(key = "empty_logs_art") {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(72.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.size(56.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.NotificationsActive,
                                                contentDescription = stringResource(R.string.cd_empty_alerts),
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = strings.noPushLogs,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = logs,
                        key = { _, it -> it.id },
                        contentType = { _, _ -> "log_row" }
                    ) { idx, rec ->
                        val (accent, typeIcon) = when (rec.type) {
                            AlertType.LEAD_CHANGE -> MaterialTheme.colorScheme.error to Icons.Rounded.SwapHoriz
                            AlertType.KICKOFF -> MaterialTheme.colorScheme.secondary to Icons.Rounded.Bolt
                            AlertType.FINAL -> MaterialTheme.colorScheme.tertiary to Icons.Rounded.Flag
                            else -> MaterialTheme.colorScheme.primary to Icons.Rounded.SportsScore
                        }
                        val timeFmt = remember(rec.timestamp) { logTimeFormatter.format(rec.timestamp) }
                        Surface(
                            onClick = {
                                onMarkRead(rec.id)
                                onOpenMatch(rec.matchId)
                            },
                            shape = segmentedListItemShape(idx, logs.size),
                            color = if (rec.isRead) {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(fadeInSpec = MaterialTheme.motionScheme.fastEffectsSpec(), fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(), placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = accent.copy(alpha = 0.16f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(typeIcon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(strings.alertTypeLabel(rec.type), style = MaterialTheme.typography.labelSmall, color = accent)
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (!rec.isRead) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(accent)
                                                )
                                            }
                                            Text(
                                                text = timeFmt,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(rec.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        rec.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Visible
                                    )
                                }
                            }
                        }
                    }
                }

                // SECTION: About
                item(key = "section_about_header") {
                    SettingsSectionHeader(
                        icon = Icons.Rounded.Info,
                        title = String.format(locale, extra.aboutPrefixFormat, strings.appName),
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }

                item(key = "about_and_diagnostics") {
                    CompactAboutPrivacyCard(appName = strings.appName)
                }
            }

            // Bottom seamless progressive frosted-glass blur
            BottomProgressiveScrim(
                hazeState = hazeState,
                extraHeight = 44.dp
            )

            // Top seamless progressive frosted-glass floating header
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
                    FilledTonalIconButton(
                        onClick = onBack,
                        shapes = IconButtonDefaults.shapes(),
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.back
                        )
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = strings.settingsTitle,
                            style = MaterialTheme.typography.headlineMediumEmphasized,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Visible,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            text = String.format(
                                LocalLocale.current.platformLocale,
                                strings.followedAndLogsSummaryFormat,
                                followedMatches.size,
                                logs.size
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Visible
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (activeOk) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (activeOk) Icons.Rounded.CheckCircle else Icons.Rounded.PauseCircle,
                                contentDescription = null,
                                tint = if (activeOk) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (activeOk) strings.statusActive else strings.statusPaused,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (activeOk) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Language Picker Modal Bottom Sheet
    if (showLanguageSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showLanguageSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
                    .selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = strings.languageSectionTitle,
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 6.dp, bottom = 4.dp).semantics { heading() }
                )
                Text(
                    text = strings.languageSectionHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 6.dp, bottom = 12.dp)
                )
                AppLanguage.entries.forEachIndexed { idx, lang ->
                    val selected = lang == selectedLanguage
                    val label = if (lang == AppLanguage.SYSTEM) {
                        strings.languageSystemOption
                    } else {
                        lang.nativeLabel
                    }
                    Surface(
                        selected = selected,
                        onClick = {
                            onUpdateSettings { it.copy(languageCode = lang.code) }
                            showLanguageSheet = false
                        },
                        shape = segmentedListItemShape(idx, AppLanguage.entries.size),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lang_chip_${lang.name}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRegionSheet) {
        RegionPickerSheet(
            regionState = regionState,
            onSelectRegion = onSelectRegion,
            onLocateWithPermission = onLocateRegion,
            onLocationPermissionDenied = onLocationPermissionDenied,
            onDismiss = { showRegionSheet = false }
        )
    }

    // Reset Defaults Confirmation Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(28.dp),
            icon = {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(
                    text = extra.resetDialogTitle,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = extra.resetDialogBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            dismissButton = {
                TextButton(shapes = ButtonDefaults.shapes(), onClick = { showResetDialog = false }) {
                    Text(strings.cancel)
                }
            },
            confirmButton = {
                Button(
                    shapes = ButtonDefaults.shapes(),
                    onClick = {
                        showResetDialog = false
                        onResetSettings()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(extra.resetConfirmBtn, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(
    icon: ImageVector,
    title: String,
    badgeCount: Int? = null,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 6.dp, end = 4.dp, bottom = 6.dp, top = 2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.semantics { heading() }
        )
        if (badgeCount != null && badgeCount > 0) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "$badgeCount",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsStatPill(
    count: Int,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Visible
            )
        }
    }
}

@Composable
private fun SettingsRowIcon(
    icon: ImageVector,
    active: Boolean,
    tintOverride: Color? = null
) {
    val bgColor = when {
        tintOverride != null -> tintOverride.copy(alpha = 0.16f)
        active -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val fgColor = when {
        tintOverride != null -> tintOverride
        active -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = CircleShape,
        color = bgColor,
        modifier = Modifier.size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SettingsSwitchCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    shape: Shape,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = checked,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onCheckedChange
                )
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsRowIcon(icon = icon, active = checked && enabled)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                    }
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                        alpha = if (enabled) 1f else 0.5f
                    )
                )
            }
            Switch(
                checked = checked,
                enabled = enabled,
                onCheckedChange = null,
                thumbContent = if (checked) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else null
            )
        }
    }
}

@Composable
private fun SettingsActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    shape: Shape,
    iconTint: Color? = null,
    onClick: () -> Unit
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsRowIcon(
                icon = icon,
                active = true,
                tintOverride = iconTint
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = iconTint ?: MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
