package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PulseSportDatabase
import com.example.data.model.AlertSettings
import com.example.data.model.AlertType
import com.example.data.model.FavoriteTeam
import com.example.data.model.FollowedMatch
import com.example.data.model.HighlightVideo
import com.example.data.model.LeagueLeaderGroup
import com.example.data.model.MatchDetail
import com.example.data.model.MatchItem
import com.example.data.model.MatchStatus
import com.example.data.model.NewsArticle
import com.example.data.model.NewsTranslation
import com.example.data.model.NotificationRecord
import com.example.data.model.SavedNewsArticle
import com.example.data.model.ScoreAlertEvent
import com.example.data.model.SportLeague
import com.example.data.model.StandingGroup
import com.example.data.model.StandingRow
import com.example.data.model.TeamDirectoryEntry
import com.example.data.model.TeamInfo
import com.example.data.model.TeamRankingEntry
import com.example.data.model.TeamScheduleInfo
import com.example.data.model.UserMatchPick
import com.example.data.remote.EspnApiService
import com.example.data.repository.SportsRepository
import com.example.notifications.LiveNotificationHelper
import com.example.util.CalendarIntentHelper
import com.example.util.RegionLeagueRecommender
import com.example.util.RegionUiState
import com.example.util.SportRegion
import com.example.widget.PulseScoreWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Immutable
data class ScoreboardUiState(
    val matches: List<MatchItem> = emptyList(),
    val selectedDateOffset: Int = 0, // -1 yesterday, 0 today, +1 tomorrow
    val searchQuery: String = "",
    val isRefreshing: Boolean = false,
    val isInitialLoading: Boolean = true,
    val lastUpdatedLabel: String = "同步中…",
    val errorMessage: String? = null
)

@Immutable
data class MatchDetailUiState(
    val isLoading: Boolean = false,
    val detail: MatchDetail? = null,
    val errorMessage: String? = null
)

@Immutable
data class TeamScheduleUiState(
    val league: SportLeague = SportLeague.NBA,
    val row: StandingRow? = null,
    val isLoading: Boolean = false,
    val info: TeamScheduleInfo? = null,
    val errorMessage: String? = null
)

@Immutable
data class StandingsNewsUiState(
    val selectedStandingsLeague: SportLeague = SportLeague.NBA,
    val selectedNewsLeague: SportLeague = SportLeague.ALL,
    val standings: List<StandingGroup> = emptyList(),
    val leaders: List<LeagueLeaderGroup> = emptyList(),
    val rankings: List<TeamRankingEntry> = emptyList(),
    val news: List<NewsArticle> = emptyList(),
    val videos: List<HighlightVideo> = emptyList(),
    val isLoadingStandings: Boolean = false,
    val isLoadingLeaders: Boolean = false,
    val isLoadingRankings: Boolean = false,
    val isLoadingNews: Boolean = false,
    val newsError: String? = null,
    val recommendedNewsLeagues: List<SportLeague> = emptyList(),
    val errorMessage: String? = null
)

@Immutable
data class TeamPickerUiState(
    val teamsByLeague: Map<SportLeague, List<TeamDirectoryEntry>> = emptyMap(),
    val recommendedLeagues: List<SportLeague> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val translatedQuery: String? = null,
    val searchResults: List<TeamDirectoryEntry> = emptyList(),
    val isSearching: Boolean = false,
    val searchError: String? = null
)

class PulseSportViewModel(application: Application) : AndroidViewModel(application) {

    private val db = PulseSportDatabase.getInstance(application)
    private val api = EspnApiService.create(application.cacheDir.resolve("http_cache"))
    private val repository = SportsRepository(api, db)

    private val _scoreboardState = MutableStateFlow(ScoreboardUiState())
    val scoreboardState: StateFlow<ScoreboardUiState> = _scoreboardState.asStateFlow()

    private val _detailState = MutableStateFlow(MatchDetailUiState())
    val detailState: StateFlow<MatchDetailUiState> = _detailState.asStateFlow()

    private val _standingsNewsState = MutableStateFlow(StandingsNewsUiState())
    val standingsNewsState: StateFlow<StandingsNewsUiState> = _standingsNewsState.asStateFlow()

    private val _activeVideo = MutableStateFlow<HighlightVideo?>(null)
    val activeVideo: StateFlow<HighlightVideo?> = _activeVideo.asStateFlow()

    private val _newsTranslations = MutableStateFlow<Map<String, NewsTranslation>>(emptyMap())
    val newsTranslations: StateFlow<Map<String, NewsTranslation>> = _newsTranslations.asStateFlow()

    private val _translatingArticleIds = MutableStateFlow<Set<String>>(emptySet())
    val translatingArticleIds: StateFlow<Set<String>> = _translatingArticleIds.asStateFlow()

    private val _isTranslatingFeed = MutableStateFlow(false)
    val isTranslatingFeed: StateFlow<Boolean> = _isTranslatingFeed.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private val _liveScoreHapticCue = MutableSharedFlow<com.example.util.ScoreHapticCue>(extraBufferCapacity = 4)
    val liveScoreHapticCue: SharedFlow<com.example.util.ScoreHapticCue> = _liveScoreHapticCue.asSharedFlow()

    private val _notificationPermissionGranted = MutableStateFlow(
        LiveNotificationHelper.hasPermission(application)
    )
    val notificationPermissionGranted: StateFlow<Boolean> = _notificationPermissionGranted.asStateFlow()

    private val _pinnedLiveMatchIds = MutableStateFlow<Set<String>>(emptySet())
    val pinnedLiveMatchIds: StateFlow<Set<String>> = _pinnedLiveMatchIds.asStateFlow()

    val followedMatches: StateFlow<List<FollowedMatch>> = repository.followedMatchesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pinnedLeagueIds: StateFlow<List<String>> = repository.pinnedLeagueIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteTeams: StateFlow<List<FavoriteTeam>> = repository.favoriteTeamsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _teamScheduleState = MutableStateFlow(TeamScheduleUiState())
    val teamScheduleState: StateFlow<TeamScheduleUiState> = _teamScheduleState.asStateFlow()

    private val _regionState = MutableStateFlow(RegionLeagueRecommender.loadInitialState(application))
    val regionState: StateFlow<RegionUiState> = _regionState.asStateFlow()

    private val _teamPickerState = MutableStateFlow(
        TeamPickerUiState(recommendedLeagues = _regionState.value.activeRegion.teamDirectoryLeagues)
    )
    val teamPickerState: StateFlow<TeamPickerUiState> = _teamPickerState.asStateFlow()

    val notificationLogs: StateFlow<List<NotificationRecord>> = repository.notificationLogsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadAlertCount: StateFlow<Int> = repository.unreadCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val settings: StateFlow<AlertSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AlertSettings())

    val savedNews: StateFlow<List<SavedNewsArticle>> = repository.savedNewsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userPicks: StateFlow<List<UserMatchPick>> = repository.userPicksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var leadersLoadJob: Job? = null
    private var teamPickerLoadJob: Job? = null
    private var teamSearchJob: Job? = null
    private var rankingsLoadJob: Job? = null
    private var leadersRequestedLeague: SportLeague? = null
    private var rankingsRequestedLeague: SportLeague? = null

    private var pollingJob: Job? = null
    private var scoreRefreshJob: Job? = null
    private val settingsMutex = Mutex()
    private var detailLoadJob: Job? = null
    private var detailRetryJob: Job? = null
    private var teamScheduleJob: Job? = null
    private var lastOpenedTeamSchedule: TeamScheduleInfo? = null
    private var standingsLoadJob: Job? = null
    private var newsLoadJob: Job? = null
    private var isForeground: Boolean = true
    private var lastFetchMillis: Long = 0L
    private var notificationCounter = 1001
    private var didPrefetchSecondaryTabs = false

    private val timeFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    }
    private val ymdFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("yyyyMMdd", Locale.US)
    }

    init {
        // Hydrate immediately from Room cache so UI renders instantaneously
        viewModelScope.launch {
            val cached = withTimeoutOrNull(3_000L) { repository.cachedMatchesFlow.first { it.isNotEmpty() } } ?: emptyList()
            if (_scoreboardState.value.selectedDateOffset == 0) {
                _scoreboardState.update { state ->
                    if (state.matches.isEmpty()) {
                        state.copy(matches = cached, isInitialLoading = false)
                    } else {
                        state
                    }
                }
            }
        }
        // Defer non-critical init work off the first rendered frame to prevent SurfaceSyncGroup stalls
        viewModelScope.launch(Dispatchers.IO) {
            LiveNotificationHelper.ensureChannels(application)
        }
        viewModelScope.launch {
            refreshScores(isManual = false)
        }
        // Restart polling immediately whenever autoPollSeconds changes
        viewModelScope.launch {
            settings.map { it.autoPollSeconds }.distinctUntilChanged().collect {
                startPolling()
            }
        }
        // Keep recommended news aligned when tracked teams' leagues change
        viewModelScope.launch {
            favoriteTeams
                .map { list -> list.map { it.leagueId }.distinct().sorted() }
                .distinctUntilChanged()
                .collect {
                    val rec = buildRecommendedNewsLeagues()
                    val prevRec = _standingsNewsState.value.recommendedNewsLeagues
                    _standingsNewsState.update { it.copy(recommendedNewsLeagues = rec) }
                    if (prevRec.isNotEmpty() && prevRec != rec) {
                        loadNews(SportLeague.ALL, forceRefresh = false)
                    }
                }
        }
    }

    fun setForeground(foreground: Boolean) {
        val returning = !isForeground && foreground
        isForeground = foreground
        if (foreground) {
            startPolling()
            val staleMs = (System.currentTimeMillis() - lastFetchMillis)
            if (returning && staleMs > 20_000L && _scoreboardState.value.selectedDateOffset == 0) {
                refreshScores(isManual = false, silent = true)
            }
        } else {
            pollingJob?.cancel()
            pollingJob = null
        }
    }

    private var consecutiveFailures: Int = 0

    fun startPolling() {
        pollingJob?.cancel()
        pollingJob = null
        if (!isForeground) return
        val configuredSec = settings.value.autoPollSeconds
        if (configuredSec <= 0) return
        pollingJob = viewModelScope.launch {
            while (isActive && isForeground) {
                val rawSec = settings.value.autoPollSeconds
                if (rawSec <= 0) break
                val baseSec = rawSec.coerceIn(10, 120)
                val hasLive = _scoreboardState.value.matches.any { it.status == MatchStatus.LIVE }
                val effectiveBase = if (hasLive) baseSec else maxOf(baseSec, 45)
                val backoffFactor = 1 shl consecutiveFailures.coerceAtMost(2) // 1x, 2x, 4x
                val nextDelaySec = (effectiveBase * backoffFactor).coerceAtMost(120)
                delay(nextDelaySec * 1000L)
                if (isForeground && _scoreboardState.value.selectedDateOffset == 0 && settings.value.autoPollSeconds > 0) {
                    refreshScores(isManual = false, silent = true, forceRefresh = false)
                }
            }
        }
    }

    fun refreshPermissionStatus() {
        _notificationPermissionGranted.value = LiveNotificationHelper.hasPermission(getApplication())
    }

    fun selectDateOffset(offset: Int) {
        if (_scoreboardState.value.selectedDateOffset == offset) return
        val cachedForDate = repository.getCachedScoreboardForDate(dateOffsetToParam(offset))
        _scoreboardState.update {
            it.copy(
                selectedDateOffset = offset,
                // No cache for this date: clear instead of showing the previous
                // date's matches under the new date heading.
                matches = cachedForDate ?: emptyList(),
                isInitialLoading = cachedForDate == null
            )
        }
        refreshScores(isManual = true, forceRefresh = false)
    }

    fun updateSearchQuery(query: String) {
        _scoreboardState.update { it.copy(searchQuery = query) }
    }

    fun refreshScores(
        isManual: Boolean = true,
        silent: Boolean = false,
        forceRefresh: Boolean = isManual
    ) {
        scoreRefreshJob?.cancel()
        val requestedOffset = _scoreboardState.value.selectedDateOffset
        scoreRefreshJob = viewModelScope.launch {
            if (!silent) {
                _scoreboardState.update { it.copy(isRefreshing = true, errorMessage = null) }
            }
            val dateParam = dateOffsetToParam(requestedOffset)
            repository.refreshScoreboard(dateParam, forceRefresh = forceRefresh)
                .onSuccess { (matches, alerts) ->
                    // Ignore stale response if user switched dates while request was in flight
                    if (_scoreboardState.value.selectedDateOffset != requestedOffset) return@onSuccess
                    consecutiveFailures = 0
                    lastFetchMillis = System.currentTimeMillis()
                    val timeStr = requireNotNull(timeFormatter.get()).format(lastFetchMillis)
                    val prevMatches = _scoreboardState.value.matches
                    if (requestedOffset == 0 &&
                        prevMatches.isNotEmpty() &&
                        !_scoreboardState.value.isInitialLoading &&
                        matches.any { it.status == MatchStatus.LIVE }
                    ) {
                        val prevById = prevMatches.associateBy { it.id }
                        val followedIds = followedMatches.value.map { it.matchId }.toSet()
                        val favKeys = favoriteTeams.value.map { it.teamKey }.toSet()
                        val openId = _detailState.value.detail?.match?.id
                        var bestCue: com.example.util.ScoreHapticCue? = null
                        for (curr in matches) {
                            if (curr.status != MatchStatus.LIVE) continue
                            val prev = prevById[curr.id] ?: continue
                            val dAway = curr.awayTeam.score - prev.awayTeam.score
                            val dHome = curr.homeTeam.score - prev.homeTeam.score
                            if (dAway <= 0 && dHome <= 0) continue

                            val isRelevant = followedIds.isEmpty() && favKeys.isEmpty() && openId == null ||
                                curr.id == openId ||
                                curr.id in followedIds ||
                                "${curr.league.id}_${curr.awayTeam.id}" in favKeys ||
                                "${curr.league.id}_${curr.homeTeam.id}" in favKeys
                            if (!isRelevant) continue

                            val prevDiff = prev.homeTeam.score - prev.awayTeam.score
                            val currDiff = curr.homeTeam.score - curr.awayTeam.score
                            val flipped = (prevDiff > 0 && currDiff < 0) || (prevDiff < 0 && currDiff > 0)
                            val isGoalSport = curr.league.isSoccer ||
                                curr.league.category == com.example.data.model.SportCategory.HOCKEY ||
                                curr.league.category == com.example.data.model.SportCategory.BASEBALL
                            val cue = when {
                                flipped -> com.example.util.ScoreHapticCue.LEAD_CHANGE
                                isGoalSport || maxOf(dAway, dHome) >= 3 -> com.example.util.ScoreHapticCue.GOAL
                                else -> com.example.util.ScoreHapticCue.TICK
                            }
                            if (bestCue == null || cue.ordinal > bestCue.ordinal) {
                                bestCue = cue
                            }
                        }
                        if (bestCue != null) {
                            _liveScoreHapticCue.tryEmit(bestCue)
                        }
                    }
                    _scoreboardState.update { state ->
                        state.copy(
                            matches = matches,
                            isRefreshing = false,
                            isInitialLoading = false,
                            lastUpdatedLabel = "更新於 $timeStr",
                            errorMessage = null
                        )
                    }
                    // Warm secondary tabs only after the first scoreboard completes so startup never contends
                    if (!didPrefetchSecondaryTabs) {
                        didPrefetchSecondaryTabs = true
                        viewModelScope.launch {
                            ensureNewsLoaded()
                        }
                    }
                    // Settle any pending user match picks when games reach FINAL
                    if (userPicks.value.any { it.result == "PENDING" } &&
                        matches.any { it.status == MatchStatus.FINAL }
                    ) {
                        viewModelScope.launch {
                            repository.settleUserPicks(matches)
                        }
                    }
                    // Refresh Home Screen Widget snapshot & pinned live scoreboard notifications for today
                    if (requestedOffset == 0) {
                        PulseScoreWidgetProvider.saveSnapshotAndRefresh(
                            context = getApplication(),
                            matches = matches,
                            favoriteTeams = favoriteTeams.value,
                            hideSpoilers = settings.value.hideSpoilers,
                            updatedLabel = timeStr
                        )
                        syncPinnedLiveNotifications(matches)
                    }
                    // Deliver real push notifications for detected live score diffs (respecting Quiet Hours)
                    if (alerts.isNotEmpty()) {
                        val currentSettings = settings.value
                        val nowHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                        val inQuietHours = currentSettings.quietHoursEnabled &&
                            CalendarIntentHelper.isWithinQuietHours(
                                hourOfDay = nowHour,
                                startHour = currentSettings.quietStartHour,
                                endHour = currentSettings.quietEndHour
                            )
                        alerts.forEach { alert ->
                            val logId = repository.logNotification(alert)
                            if (!inQuietHours) {
                                LiveNotificationHelper.postScoreNotification(
                                    getApplication(),
                                    alert,
                                    notificationCounter++
                                )
                                if (logId > 0) {
                                    _snackbarMessage.tryEmit("${alert.title}：${alert.body}")
                                }
                            }
                        }
                    } else if (isManual && forceRefresh) {
                        _snackbarMessage.tryEmit("比分已同步（共 ${matches.size} 場賽事）")
                    }
                }
                .onFailure {
                    consecutiveFailures = (consecutiveFailures + 1).coerceAtMost(4)
                    _scoreboardState.update { state ->
                        state.copy(
                            isRefreshing = false,
                            isInitialLoading = false,
                            errorMessage = if (state.matches.isEmpty()) "目前無法連線至賽事伺服器，請檢查網路狀態。" else null
                        )
                    }
                    if (isManual) {
                        _snackbarMessage.tryEmit("連線不穩，目前顯示快取比分")
                    }
                }
        }
    }

    fun openMatchDetail(matchId: String) {
        detailLoadJob?.cancel()
        val inMemory = _scoreboardState.value.matches.firstOrNull { it.id == matchId }
        if (inMemory != null) {
            loadDetailForMatch(inMemory)
            return
        }
        _detailState.value = MatchDetailUiState(isLoading = true)
        detailLoadJob = viewModelScope.launch {
            val fromCache = repository.cachedMatchesFlow.first().firstOrNull { it.id == matchId }
            if (fromCache != null) {
                loadDetailForMatch(fromCache)
                return@launch
            }
            val scheduleFallback = buildMatchFromTeamSchedule(matchId)
            if (scheduleFallback != null) {
                loadDetailForMatch(scheduleFallback)
            } else {
                _detailState.value = MatchDetailUiState(errorMessage = "找不到該場賽事資料")
            }
        }
    }

    private fun buildMatchFromTeamSchedule(matchId: String): MatchItem? {
        val info = _teamScheduleState.value.info ?: lastOpenedTeamSchedule ?: return null
        val game = (info.upcomingGames + info.recentGames).firstOrNull { it.matchId == matchId } ?: return null
        val ownScoreText = if (game.status == MatchStatus.UPCOMING) "-" else game.scoreText.substringBefore("-").trim()
        val oppScoreText = if (game.status == MatchStatus.UPCOMING) "-" else game.scoreText.substringAfter("-", "-").trim()
        val ownTeam = TeamInfo(
            id = info.teamId,
            name = info.teamName,
            shortName = info.teamAbbr.ifBlank { info.teamName },
            abbreviation = info.teamAbbr,
            logoUrl = info.logoUrl,
            colorHex = info.colorHex,
            record = info.record,
            score = ownScoreText.toIntOrNull() ?: 0,
            scoreText = ownScoreText,
            isWinner = game.outcome == "W"
        )
        val oppTeam = TeamInfo(
            id = "",
            name = game.opponentName,
            shortName = game.opponentAbbr.ifBlank { game.opponentName },
            abbreviation = game.opponentAbbr,
            logoUrl = game.opponentLogoUrl,
            colorHex = null,
            record = "",
            score = oppScoreText.toIntOrNull() ?: 0,
            scoreText = oppScoreText,
            isWinner = game.outcome == "L"
        )
        val homeTeam = if (game.isHome) ownTeam else oppTeam
        val awayTeam = if (game.isHome) oppTeam else ownTeam
        return MatchItem(
            id = game.matchId,
            league = info.league,
            name = "${awayTeam.shortName} vs ${homeTeam.shortName}",
            shortName = "${awayTeam.abbreviation} @ ${homeTeam.abbreviation}",
            status = game.status,
            statusDetail = game.dateLabel,
            clock = "",
            period = 0,
            startTimeIso = "",
            startTimeMillis = game.startTimeMillis,
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            venue = game.venue,
            broadcasts = emptyList(),
            officialUrl = null
        )
    }

    private fun loadDetailForMatch(target: MatchItem) {
        _detailState.value = MatchDetailUiState(
            isLoading = true,
            detail = MatchDetail(
                match = target,
                plays = emptyList(),
                stats = emptyList(),
                leaders = emptyList(),
                videos = emptyList(),
                winProbHome = emptyList(),
                attendance = null
            )
        )
        detailLoadJob?.cancel()
        detailLoadJob = viewModelScope.launch {
            repository.fetchMatchDetail(target)
                .onSuccess { detail ->
                    _detailState.value = MatchDetailUiState(isLoading = false, detail = detail)
                    if (detail.match.id in _pinnedLiveMatchIds.value) {
                        LiveNotificationHelper.postPinnedLiveActivity(
                            context = getApplication(),
                            match = detail.match,
                            latestPlay = detail.plays.firstOrNull()?.text
                        )
                    }
                }
                .onFailure {
                    _detailState.value = MatchDetailUiState(
                        isLoading = false,
                        detail = _detailState.value.detail,
                        errorMessage = "暫無法載入詳細戰報，仍可查看即時比分"
                    )
                }
            // LIVE detail keeps itself fresh instead of freezing at open time.
            while (isActive) {
                val current = _detailState.value.detail?.match ?: break
                val startsSoon = current.status == MatchStatus.UPCOMING &&
                    current.startTimeMillis > 0L &&
                    current.startTimeMillis <= System.currentTimeMillis() + 15 * 60_000L
                if (current.status != MatchStatus.LIVE && !startsSoon) break
                delay(30_000L)
                // Don't burn network/battery while backgrounded; the loop
                // stays alive so it resumes on return to foreground.
                if (!isForeground) continue
                repository.fetchMatchDetail(current).onSuccess { fresh ->
                    // Only apply if the user is still viewing this match.
                    if (_detailState.value.detail?.match?.id == fresh.match.id) {
                        _detailState.value = MatchDetailUiState(isLoading = false, detail = fresh)
                    }
                }
            }
        }
    }

    /** Re-fetch the open match detail after a load failure, keeping the score hero. */
    fun closeMatchDetail() {
        detailLoadJob?.cancel()
        detailLoadJob = null
        detailRetryJob?.cancel()
        detailRetryJob = null
    }

    fun retryMatchDetail() {
        val current = _detailState.value.detail?.match ?: return
        _detailState.value = _detailState.value.copy(isLoading = true, errorMessage = null)
        detailRetryJob?.cancel()
        detailRetryJob = viewModelScope.launch {
            repository.fetchMatchDetail(current, forceRefresh = true)
                .onSuccess { detail ->
                    if (_detailState.value.detail?.match?.id == detail.match.id) {
                        _detailState.value = MatchDetailUiState(isLoading = false, detail = detail)
                    }
                }
                .onFailure {
                    if (_detailState.value.detail?.match?.id == current.id) {
                        _detailState.value = _detailState.value.copy(
                            isLoading = false,
                            errorMessage = "暫無法載入詳細戰報，仍可查看即時比分"
                        )
                    }
                }
        }
    }

    fun playHighlightVideo(video: HighlightVideo) {
        _activeVideo.value = video
    }

    fun clearActiveVideo() {
        _activeVideo.value = null
    }

    fun ensureStandingsLoaded() {
        val s = _standingsNewsState.value
        if (s.standings.isEmpty() && !s.isLoadingStandings) {
            loadStandings(s.selectedStandingsLeague, forceRefresh = false)
        }
    }

    fun ensureNewsLoaded() {
        val s = _standingsNewsState.value
        if (s.news.isEmpty() && s.videos.isEmpty() && !s.isLoadingNews) {
            loadNews(s.selectedNewsLeague, forceRefresh = false)
        }
    }

    fun refreshStandingsAndNews() {
        loadStandings(_standingsNewsState.value.selectedStandingsLeague, forceRefresh = true)
        loadNews(_standingsNewsState.value.selectedNewsLeague, forceRefresh = true)
    }

    fun loadStandings(league: SportLeague, forceRefresh: Boolean = false) {
        val effective = if (!league.supportsStandings) SportLeague.NBA else league
        _standingsNewsState.update {
            it.copy(
                selectedStandingsLeague = effective,
                // Switching leagues: drop the old league's table so it never
                // sits under the new league label while loading / on failure.
                standings = if (it.selectedStandingsLeague == effective) it.standings else emptyList(),
                isLoadingStandings = true,
                errorMessage = null
            )
        }
        standingsLoadJob?.cancel()
        standingsLoadJob = viewModelScope.launch {
            repository.fetchStandings(effective, forceRefresh = forceRefresh)
                .onSuccess { groups ->
                    if (_standingsNewsState.value.selectedStandingsLeague != effective) return@onSuccess
                    _standingsNewsState.update {
                        it.copy(standings = groups, isLoadingStandings = false)
                    }
                }
                .onFailure {
                    if (_standingsNewsState.value.selectedStandingsLeague != effective) return@onFailure
                    _standingsNewsState.update {
                        it.copy(isLoadingStandings = false, errorMessage = "無法載入戰績排行")
                    }
                }
        }
    }

    private fun buildRecommendedNewsLeagues(region: SportRegion = _regionState.value.activeRegion): List<SportLeague> {
        val trackedLeagues = favoriteTeams.value
            .map { SportLeague.fromId(it.leagueId) }
            .filter {
                it != SportLeague.ALL &&
                    (com.example.data.remote.TaiwanSportsRssParser.isTaiwanRssLeague(it) ||
                        (it.sportPath.isNotBlank() && it.leaguePath.isNotBlank()))
            }
        return (trackedLeagues + region.newsLeagues)
            .filter {
                it != SportLeague.ALL &&
                    (com.example.data.remote.TaiwanSportsRssParser.isTaiwanRssLeague(it) ||
                        (it.sportPath.isNotBlank() && it.leaguePath.isNotBlank()))
            }
            .distinct()
            .take(10)
    }

    fun selectRegion(region: SportRegion?) {
        val updated = RegionLeagueRecommender.saveManualRegion(getApplication(), region)
        _regionState.value = updated
        val recNews = buildRecommendedNewsLeagues(updated.activeRegion)
        _teamPickerState.update { it.copy(recommendedLeagues = updated.activeRegion.teamDirectoryLeagues) }
        _standingsNewsState.update { it.copy(recommendedNewsLeagues = recNews) }
        loadTeamsForPicker(SportLeague.ALL, forceRefresh = false)
        loadNews(SportLeague.ALL, forceRefresh = false)
        val label = updated.activeRegion.displayName(com.example.ui.i18n.AppLanguage.resolve(settings.value.languageCode))
        _snackbarMessage.tryEmit("已依 $label 更新推薦聯盟")
    }

    fun detectRegionViaLocation() {
        if (_regionState.value.isLocating) return
        _regionState.update { it.copy(isLocating = true, locationPermissionDenied = false) }
        viewModelScope.launch {
            RegionLeagueRecommender.resolveRegionFromCoarseLocation(getApplication())
                .onSuccess { updated ->
                    _regionState.value = updated
                    val recNews = buildRecommendedNewsLeagues(updated.activeRegion)
                    _teamPickerState.update { it.copy(recommendedLeagues = updated.activeRegion.teamDirectoryLeagues) }
                    _standingsNewsState.update { it.copy(recommendedNewsLeagues = recNews) }
                    loadTeamsForPicker(SportLeague.ALL, forceRefresh = false)
                    loadNews(SportLeague.ALL, forceRefresh = false)
                    val label = updated.activeRegion.displayName(com.example.ui.i18n.AppLanguage.resolve(settings.value.languageCode))
                    _snackbarMessage.tryEmit("已定位至 $label，已更新推薦聯盟")
                }
                .onFailure { err ->
                    val denied = err is SecurityException
                    _regionState.update { it.copy(isLocating = false, locationPermissionDenied = denied) }
                    _snackbarMessage.tryEmit(if (denied) "未授權位置權限，可手動選擇地區" else "暫時無法取得位置，已保留目前地區")
                }
        }
    }

    fun markLocationPermissionDenied() {
        _regionState.update { it.copy(isLocating = false, locationPermissionDenied = true) }
    }

    fun loadNews(league: SportLeague = SportLeague.ALL, forceRefresh: Boolean = false) {
        val recommended = buildRecommendedNewsLeagues()
        val effectiveLeague = if (league == SportLeague.ALL) SportLeague.ALL else league
        _standingsNewsState.update {
            it.copy(
                selectedNewsLeague = effectiveLeague,
                recommendedNewsLeagues = recommended,
                // Switching leagues: clear old articles/videos instead of
                // presenting them as the new league's feed.
                news = if (it.selectedNewsLeague == effectiveLeague) it.news else emptyList(),
                videos = if (it.selectedNewsLeague == effectiveLeague) it.videos else emptyList(),
                isLoadingNews = true,
                newsError = null
            )
        }
        newsLoadJob?.cancel()
        newsLoadJob = viewModelScope.launch {
            repository.fetchNewsAndVideos(
                league = effectiveLeague,
                forceRefresh = forceRefresh,
                recommendedLeagues = if (effectiveLeague == SportLeague.ALL) recommended else null
            )
                .onSuccess { (articles, vids) ->
                    if (_standingsNewsState.value.selectedNewsLeague != effectiveLeague) return@onSuccess
                    _standingsNewsState.update {
                        it.copy(
                            news = articles,
                            videos = vids,
                            recommendedNewsLeagues = recommended,
                            isLoadingNews = false,
                            newsError = null
                        )
                    }
                }
                .onFailure {
                    if (_standingsNewsState.value.selectedNewsLeague != effectiveLeague) return@onFailure
                    _standingsNewsState.update {
                        it.copy(
                            isLoadingNews = false,
                            newsError = if (it.news.isEmpty() && it.videos.isEmpty()) "無法載入新聞，請檢查網路後重試" else null
                        )
                    }
                    _snackbarMessage.tryEmit("無法載入新聞，請檢查網路後重試")
                }
        }
    }

    fun translateNewsArticle(
        article: NewsArticle,
        targetLangCode: String,
        onErrorMessage: String? = null
    ) {
        val key = "${article.id}:$targetLangCode"
        if (_newsTranslations.value.containsKey(key) || key in _translatingArticleIds.value) return
        viewModelScope.launch {
            _translatingArticleIds.update { it + key }
            try {
            repository.translateArticleViaGoogle(article, targetLangCode)
                .onSuccess { translation ->
                    _newsTranslations.update { it + (key to translation) }
                }
                .onFailure {
                    if (!onErrorMessage.isNullOrBlank()) {
                        _snackbarMessage.tryEmit(onErrorMessage)
                    }
                }
            } finally {
                _translatingArticleIds.update { it - key }
            }
        }
    }

    fun translateNewsFeed(
        articles: List<NewsArticle>,
        targetLangCode: String,
        onErrorMessage: String? = null
    ) {
        if (articles.isEmpty() || _isTranslatingFeed.value) return
        viewModelScope.launch {
            _isTranslatingFeed.value = true
            var anyFailed = false
            try {
            val gate = Semaphore(4)
            val targets = articles.take(15)
            targets.map { article ->
                async {
                    val key = "${article.id}:$targetLangCode"
                    if (_newsTranslations.value.containsKey(key)) return@async
                    gate.withPermit {
                        _translatingArticleIds.update { it + key }
                        try {
                        repository.translateArticleViaGoogle(article, targetLangCode)
                            .onSuccess { translation ->
                                _newsTranslations.update { it + (key to translation) }
                            }
                            .onFailure {
                                anyFailed = true
                            }
                        } finally {
                            _translatingArticleIds.update { it - key }
                        }
                    }
                }
            }.awaitAll()
            } finally {
                _isTranslatingFeed.value = false
            }
            if (anyFailed && _newsTranslations.value.keys.none { it.endsWith(":$targetLangCode") } && !onErrorMessage.isNullOrBlank()) {
                _snackbarMessage.tryEmit(onErrorMessage)
            }
        }
    }

    fun toggleFollowMatch(match: MatchItem) {
        val currentlyFollowed = followedMatches.value.any { it.matchId == match.id }
        viewModelScope.launch {
            repository.toggleFollowMatch(match, currentlyFollowed)
            _snackbarMessage.tryEmit(
                if (currentlyFollowed) "已取消關注 ${match.awayTeam.shortName} vs ${match.homeTeam.shortName}"
                else "已開啟即時推播：${match.awayTeam.shortName} vs ${match.homeTeam.shortName}"
            )
        }
    }

    fun updateMatchAlertOption(
        match: FollowedMatch,
        scoring: Boolean = match.alertScoring,
        kickoff: Boolean = match.alertKickoff,
        final: Boolean = match.alertFinal
    ) {
        viewModelScope.launch {
            repository.updateFollowedAlertOptions(match.matchId, scoring, kickoff, final)
        }
    }

    fun unfollowMatch(matchId: String) {
        viewModelScope.launch {
            repository.unfollowMatch(matchId)
        }
    }

    fun togglePinLeague(league: SportLeague) {
        if (league == SportLeague.ALL) return
        val currentlyPinned = league.id in pinnedLeagueIds.value
        viewModelScope.launch {
            repository.togglePinLeague(league, currentlyPinned)
            _snackbarMessage.tryEmit(
                if (currentlyPinned) "已取消置頂 ${league.shortName}"
                else "已置頂 ${league.shortName} 到最前面"
            )
        }
    }

    fun toggleFavoriteTeam(
        teamId: String,
        leagueId: String,
        name: String,
        abbreviation: String,
        logoUrl: String?,
        colorHex: String?
    ) {
        val key = "${leagueId}_$teamId"
        val isFav = favoriteTeams.value.any { it.teamKey == key }
        viewModelScope.launch {
            repository.toggleFavoriteTeam(teamId, leagueId, name, abbreviation, logoUrl, colorHex, isFav)
            refreshWidgetForCurrentFavorites()
            _snackbarMessage.tryEmit(
                if (isFav) "已取消追蹤 $name"
                else "已加入喜愛球隊：$name"
            )
        }
    }

    fun removeFavoriteTeam(teamKey: String) {
        viewModelScope.launch {
            repository.removeFavoriteTeam(teamKey)
            refreshWidgetForCurrentFavorites()
        }
    }

    private suspend fun refreshWidgetForCurrentFavorites() {
        val scoreboard = _scoreboardState.value
        if (scoreboard.selectedDateOffset != 0 || scoreboard.matches.isEmpty()) return
        val latestFavorites = repository.favoriteTeamsFlow.first()
        PulseScoreWidgetProvider.saveSnapshotAndRefresh(
            context = getApplication(),
            matches = scoreboard.matches,
            favoriteTeams = latestFavorites,
            hideSpoilers = settings.value.hideSpoilers,
            updatedLabel = scoreboard.lastUpdatedLabel.removePrefix("更新於 ")
        )
    }

    fun loadTeamsForPicker(@Suppress("UNUSED_PARAMETER") league: SportLeague = SportLeague.ALL, forceRefresh: Boolean = false) {
        val coreLeagues = _regionState.value.activeRegion.teamDirectoryLeagues.distinct()
        val missing = if (forceRefresh) {
            coreLeagues
        } else {
            coreLeagues.filter { _teamPickerState.value.teamsByLeague[it].isNullOrEmpty() }
        }
        _teamPickerState.update { it.copy(recommendedLeagues = coreLeagues) }
        if (missing.isEmpty()) {
            _teamPickerState.update { it.copy(isLoading = false, errorMessage = null) }
            return
        }
        teamPickerLoadJob?.cancel()
        _teamPickerState.update {
            it.copy(isLoading = true, errorMessage = null)
        }
        teamPickerLoadJob = viewModelScope.launch {
            val results = missing.map { lg ->
                async {
                    val fetched = repository.fetchLeagueTeams(lg, forceRefresh).getOrNull().orEmpty()
                    lg to if (fetched.isNotEmpty()) fetched else extractTeamsFromMatches(lg)
                }
            }.awaitAll()
            _teamPickerState.update { current ->
                val merged = current.teamsByLeague.toMutableMap()
                for ((lg, list) in results) {
                    if (list.isNotEmpty()) merged[lg] = list
                }
                current.copy(
                    teamsByLeague = merged,
                    recommendedLeagues = coreLeagues,
                    isLoading = false,
                    errorMessage = if (merged.isEmpty()) "無法載入球隊名單，請稍後重試" else null
                )
            }
        }
    }

    private fun extractTeamsFromMatches(league: SportLeague): List<TeamDirectoryEntry> {
        val seen = HashSet<String>()
        val out = ArrayList<TeamDirectoryEntry>()
        for (match in _scoreboardState.value.matches) {
            if (match.league != league) continue
            for (t in listOf(match.awayTeam, match.homeTeam)) {
                if (t.id.isNotBlank() && seen.add(t.id)) {
                    out.add(
                        TeamDirectoryEntry(
                            teamId = t.id,
                            league = league,
                            name = t.name,
                            shortName = t.shortName,
                            abbreviation = t.abbreviation,
                            logoUrl = t.logoUrl,
                            colorHex = t.colorHex
                        )
                    )
                }
            }
        }
        return out.sortedBy { it.name.lowercase(Locale.US) }
    }

    fun searchTeamsForPicker(query: String, immediate: Boolean = false) {
        val trimmed = query.trim()
        teamSearchJob?.cancel()
        if (trimmed.isEmpty()) {
            _teamPickerState.update {
                it.copy(
                    searchQuery = "",
                    translatedQuery = null,
                    searchResults = emptyList(),
                    isSearching = false,
                    searchError = null
                )
            }
            return
        }
        val minRemoteChars = if (trimmed.any { it.code > 127 }) 1 else 2
        if (trimmed.length < minRemoteChars) {
            _teamPickerState.update {
                it.copy(
                    searchQuery = query,
                    translatedQuery = null,
                    searchResults = emptyList(),
                    isSearching = false,
                    searchError = null
                )
            }
            return
        }
        _teamPickerState.update {
            it.copy(
                searchQuery = query,
                isSearching = true,
                searchError = null
            )
        }
        teamSearchJob = viewModelScope.launch {
            if (!immediate) delay(280L)
            repository.searchTeamsGlobally(trimmed, forceRefresh = immediate)
                .onSuccess { (translated, results) ->
                    _teamPickerState.update { current ->
                        if (current.searchQuery.trim() != trimmed) current
                        else current.copy(
                            translatedQuery = translated,
                            searchResults = results,
                            isSearching = false,
                            searchError = null
                        )
                    }
                }
                .onFailure {
                    _teamPickerState.update { current ->
                        if (current.searchQuery.trim() != trimmed) current
                        else current.copy(
                            isSearching = false,
                            searchError = "SEARCH_FAILED"
                        )
                    }
                }
        }
    }

    fun clearTeamSearch() {
        teamSearchJob?.cancel()
        _teamPickerState.update {
            it.copy(
                searchQuery = "",
                translatedQuery = null,
                searchResults = emptyList(),
                isSearching = false,
                searchError = null
            )
        }
    }

    fun openTeamSchedule(league: SportLeague, row: StandingRow) {
        teamScheduleJob?.cancel()
        _teamScheduleState.value = TeamScheduleUiState(
            league = league,
            row = row,
            isLoading = true,
            info = null,
            errorMessage = null
        )
        teamScheduleJob = viewModelScope.launch {
            repository.fetchTeamSchedule(league, row)
                .onSuccess { info ->
                    lastOpenedTeamSchedule = info
                    _teamScheduleState.update {
                        if (it.row?.teamId == row.teamId) it.copy(isLoading = false, info = info)
                        else it
                    }
                }
                .onFailure {
                    _teamScheduleState.update {
                        if (it.row?.teamId == row.teamId) it.copy(isLoading = false, errorMessage = "暫時無法載入球隊賽程")
                        else it
                    }
                }
        }
    }

    fun openFavoriteTeamSchedule(team: FavoriteTeam) {
        val lg = SportLeague.fromId(team.leagueId)
        val syntheticRow = StandingRow(
            rank = 0,
            teamId = team.teamId,
            teamName = team.name,
            abbreviation = team.abbreviation,
            logoUrl = team.logoUrl,
            played = "-",
            wins = "-",
            losses = "-",
            draws = "-",
            pointsOrPct = "-",
            streak = "",
            note = null
        )
        openTeamSchedule(lg, syntheticRow)
    }

    fun loadLeagueLeaders(league: SportLeague, forceRefresh: Boolean = false) {
        leadersLoadJob?.cancel()
        val target = if (league == SportLeague.ALL) SportLeague.NBA else league
        leadersRequestedLeague = target
        _standingsNewsState.update { it.copy(isLoadingLeaders = true) }
        leadersLoadJob = viewModelScope.launch {
            repository.fetchLeagueLeaders(target, forceRefresh)
                .onSuccess { list ->
                    if (leadersRequestedLeague != target) return@onSuccess
                    _standingsNewsState.update { it.copy(leaders = list, isLoadingLeaders = false) }
                }
                .onFailure {
                    if (leadersRequestedLeague != target) return@onFailure
                    _standingsNewsState.update { it.copy(leaders = emptyList(), isLoadingLeaders = false) }
                }
        }
    }

    fun loadLeagueRankings(league: SportLeague, forceRefresh: Boolean = false) {
        rankingsLoadJob?.cancel()
        rankingsRequestedLeague = league
        _standingsNewsState.update { it.copy(isLoadingRankings = true) }
        rankingsLoadJob = viewModelScope.launch {
            repository.fetchLeagueRankings(league, forceRefresh)
                .onSuccess { list ->
                    if (rankingsRequestedLeague != league) return@onSuccess
                    _standingsNewsState.update { it.copy(rankings = list, isLoadingRankings = false) }
                }
                .onFailure {
                    if (rankingsRequestedLeague != league) return@onFailure
                    _standingsNewsState.update { it.copy(rankings = emptyList(), isLoadingRankings = false) }
                }
        }
    }

    fun toggleSavedNews(article: NewsArticle) {
        val currentlySaved = savedNews.value.any { it.articleId == article.id }
        viewModelScope.launch {
            repository.toggleSavedNews(article, currentlySaved)
            _snackbarMessage.tryEmit(
                if (currentlySaved) "已從收藏移除" else "已加入新聞收藏"
            )
        }
    }

    fun pickMatchWinner(match: MatchItem, teamId: String, teamAbbr: String) {
        val existing = userPicks.value.firstOrNull { it.matchId == match.id }
        viewModelScope.launch {
            if (existing?.pickedTeamId == teamId) {
                repository.removeUserPick(match.id)
                _snackbarMessage.tryEmit("已取消賽前預測")
            } else {
                repository.saveUserPick(match, teamId, teamAbbr)
                _snackbarMessage.tryEmit("已預測 $teamAbbr 勝出")
            }
        }
    }

    fun clearUserPicks() {
        viewModelScope.launch {
            repository.clearUserPicks()
            _snackbarMessage.tryEmit("已清除個人預測紀錄")
        }
    }

    fun buildTrackingExportText(): String {
        val favs = favoriteTeams.value
        val pins = pinnedLeagueIds.value
        val follows = followedMatches.value
        val picks = userPicks.value
        val wins = picks.count { it.result == "WIN" }
        val settled = picks.count { it.result == "WIN" || it.result == "LOSS" }
        return buildString {
            appendLine("Sports Scores 個人追蹤備份")
            appendLine("──────────────")
            if (pins.isNotEmpty()) {
                appendLine("置頂聯盟 (${pins.size})：" + pins.joinToString(", ") { SportLeague.fromId(it).shortName })
            }
            if (favs.isNotEmpty()) {
                appendLine("喜愛球隊 (${favs.size})：" + favs.joinToString(", ") { "${it.name} (${SportLeague.fromId(it.leagueId).shortName})" })
            }
            if (follows.isNotEmpty()) {
                appendLine("關注賽事 (${follows.size})：")
                follows.forEach { appendLine("• ${it.title}") }
            }
            if (picks.isNotEmpty()) {
                val pct = if (settled > 0) "${(wins * 100 / settled)}%" else "-"
                appendLine("預測戰績：${wins}/${settled} ($pct)")
            }
            appendLine("提醒設定：提前 ${settings.value.reminderLeadMinutes} 分鐘" +
                if (settings.value.quietHoursEnabled) " · 勿擾 ${settings.value.quietStartHour}:00–${settings.value.quietEndHour}:00" else "")
        }.trim()
    }

    fun closeTeamSchedule() {
        teamScheduleJob?.cancel()
        _teamScheduleState.value = TeamScheduleUiState()
    }

    fun togglePinLiveActivity(match: MatchItem, latestPlay: String? = null) {
        val current = _pinnedLiveMatchIds.value
        if (match.id in current) {
            _pinnedLiveMatchIds.value = current - match.id
            LiveNotificationHelper.cancelPinnedLiveActivity(getApplication(), match.id)
            _snackbarMessage.tryEmit("已取消釘選即時戰況")
        } else {
            refreshPermissionStatus()
            val posted = LiveNotificationHelper.postPinnedLiveActivity(
                context = getApplication(),
                match = match,
                latestPlay = latestPlay
            )
            if (posted) {
                _pinnedLiveMatchIds.value = current + match.id
                _snackbarMessage.tryEmit("已釘選至系統通知欄即時更新")
            } else {
                _snackbarMessage.tryEmit("請先允許系統通知權限以釘選即時戰況")
            }
        }
    }

    private fun syncPinnedLiveNotifications(matches: List<MatchItem>) {
        val pinned = _pinnedLiveMatchIds.value
        if (pinned.isEmpty()) return
        val byId = matches.associateBy { it.id }
        val completedIds = mutableSetOf<String>()
        pinned.forEach { id ->
            val m = byId[id] ?: return@forEach
            val latestPlay = _detailState.value.detail?.takeIf { it.match.id == id }?.plays?.firstOrNull()?.text
            LiveNotificationHelper.postPinnedLiveActivity(getApplication(), m, latestPlay)
            if (m.status == MatchStatus.FINAL) {
                completedIds.add(id)
            }
        }
        if (completedIds.isNotEmpty()) {
            _pinnedLiveMatchIds.update { it - completedIds }
        }
    }

    fun updateSettings(transform: (AlertSettings) -> AlertSettings) {
        viewModelScope.launch {
            settingsMutex.withLock {
            // Read the persisted value, not the possibly-stale UI snapshot,
            // so rapid toggles cannot overwrite each other (lost update).
            val prev = repository.settingsFlow.first()
            val next = transform(prev)
            repository.updateSettings(next)
            if (prev.hideSpoilers != next.hideSpoilers) {
                val currentMatches = _scoreboardState.value.matches
                if (currentMatches.isNotEmpty()) {
                    PulseScoreWidgetProvider.saveSnapshotAndRefresh(
                        context = getApplication(),
                        matches = currentMatches,
                        favoriteTeams = favoriteTeams.value,
                        hideSpoilers = next.hideSpoilers,
                        updatedLabel = _scoreboardState.value.lastUpdatedLabel.removePrefix("更新於 ")
                    )
                }
            }
            }
        }
    }

    fun resetSettings() {
        viewModelScope.launch {
            repository.updateSettings(AlertSettings())
            _snackbarMessage.emit("已還原預設設定")
        }
    }

    fun markNotificationRead(id: Long) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    fun clearMemoryCaches() = repository.clearMemoryCaches()

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearNotificationLogs()
        }
    }

    fun sendTestPushNotification() {
        viewModelScope.launch {
            refreshPermissionStatus()
            val sampleMatch = _scoreboardState.value.matches.firstOrNull { it.status == MatchStatus.LIVE }
                ?: _scoreboardState.value.matches.firstOrNull()
                ?: run {
                    _snackbarMessage.tryEmit("目前尚無賽事資料可供測試，請稍候再試")
                    return@launch
                }

            val event = ScoreAlertEvent(
                match = sampleMatch,
                title = "Sports Scores 即時推播 • ${sampleMatch.league.shortName}",
                body = "${sampleMatch.awayTeam.shortName} ${sampleMatch.awayTeam.scoreText} : ${sampleMatch.homeTeam.scoreText} ${sampleMatch.homeTeam.shortName} • ${sampleMatch.statusDetail}",
                type = AlertType.TEST
            )
            repository.logNotification(event)
            val posted = LiveNotificationHelper.postScoreNotification(
                getApplication(),
                event,
                notificationCounter++
            )
            if (posted) {
                _snackbarMessage.tryEmit("已發送系統即時推播，請查看通知欄！")
            } else {
                _snackbarMessage.tryEmit("已記錄至推播歷史；請先允許系統通知權限")
            }
        }
    }

    private fun dateOffsetToParam(offset: Int): String? {
        if (offset == 0) return null
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, offset)
        return requireNotNull(ymdFormatter.get()).format(cal.time)
    }

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
        scoreRefreshJob?.cancel()
        detailLoadJob?.cancel()
        teamScheduleJob?.cancel()
        standingsLoadJob?.cancel()
        leadersLoadJob?.cancel()
        rankingsLoadJob?.cancel()
        newsLoadJob?.cancel()
    }
}
