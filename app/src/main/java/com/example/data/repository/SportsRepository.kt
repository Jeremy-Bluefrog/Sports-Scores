package com.example.data.repository

import android.net.Uri
import com.example.data.local.AlertSettingsEntity
import com.example.data.local.CachedMatchEntity
import com.example.data.local.FavoriteTeamEntity
import com.example.data.local.FollowedMatchEntity
import com.example.data.local.NotificationLogEntity
import com.example.data.local.PinnedLeagueEntity
import com.example.data.local.PulseSportDatabase
import com.example.data.local.SavedNewsEntity
import com.example.data.local.UserPickEntity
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
import com.example.data.model.SportCategory
import com.example.data.model.SportLeague
import com.example.data.model.StandingGroup
import com.example.data.model.StandingRow
import com.example.data.model.TeamDirectoryEntry
import com.example.data.model.TeamInfo
import com.example.data.model.TeamRankingEntry
import com.example.data.model.TeamScheduleInfo
import com.example.data.model.UserMatchPick
import com.example.data.remote.EspnApiService
import com.example.data.remote.EspnExtrasParser
import com.example.data.remote.EspnParser
import com.example.data.remote.SwimmingRssParser
import com.example.data.remote.TaiwanSportsRssParser
import com.example.data.remote.TpblClient
import org.json.JSONArray
import org.json.JSONObject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

private suspend inline fun <T> runCatchingCancellable(crossinline block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

class SportsRepository(
    private val api: EspnApiService,
    private val db: PulseSportDatabase
) {
    private data class CacheEntry<T>(val data: T, val expiresAtMillis: Long) {
        fun isFresh(now: Long = System.currentTimeMillis()): Boolean = now < expiresAtMillis
    }

    private val previousSnapshots = ConcurrentHashMap<String, MatchItem>()
    // Last successful today-list per league, for tiered polling: quiet
    // leagues are re-fetched at most every LEAGUE_REFETCH_MS while live,
    // near-kickoff and followed leagues keep the fast poll cadence.
    private val lastLeagueResults = ConcurrentHashMap<String, List<MatchItem>>()
    private val lastLeagueFetchMillis = ConcurrentHashMap<String, Long>()
    private val upcomingFallbackCache = ConcurrentHashMap<String, CacheEntry<List<MatchItem>>>()
    private val scoreboardDateCache = ConcurrentHashMap<String, CacheEntry<List<MatchItem>>>()
    private val standingsCache = ConcurrentHashMap<String, CacheEntry<List<StandingGroup>>>()
    private val newsCache = ConcurrentHashMap<String, CacheEntry<Pair<List<NewsArticle>, List<HighlightVideo>>>>()
    private val detailCache = ConcurrentHashMap<String, CacheEntry<MatchDetail>>()
    private val teamScheduleCache = ConcurrentHashMap<String, CacheEntry<TeamScheduleInfo>>()
    private val leadersCache = ConcurrentHashMap<String, CacheEntry<List<LeagueLeaderGroup>>>()
    private val rankingsCache = ConcurrentHashMap<String, CacheEntry<List<TeamRankingEntry>>>()
    private val teamDirectoryCache = ConcurrentHashMap<String, CacheEntry<List<TeamDirectoryEntry>>>()
    private val teamSearchCache = ConcurrentHashMap<String, CacheEntry<Pair<String?, List<TeamDirectoryEntry>>>>()
    private val tpblClient = TpblClient(api)
    private val translationCache = ConcurrentHashMap<String, NewsTranslation>()
    @Volatile
    private var taiwanRssCache: CacheEntry<List<List<NewsArticle>>>? = null
    @Volatile
    private var swimmingRssCache: CacheEntry<List<List<NewsArticle>>>? = null
    private val taiwanRssMutex = Mutex()
    private val swimmingRssMutex = Mutex()

    private val ymdFormatter = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("yyyyMMdd", Locale.US)
    }

    /** Clear in-memory caches without touching on-disk cache directories. */
    fun clearMemoryCaches() {
        upcomingFallbackCache.clear()
        scoreboardDateCache.clear()
        standingsCache.clear()
        newsCache.clear()
        detailCache.clear()
        teamScheduleCache.clear()
        leadersCache.clear()
        rankingsCache.clear()
        teamDirectoryCache.clear()
        teamSearchCache.clear()
        translationCache.clear()
        taiwanRssCache = null
        swimmingRssCache = null
        lastLeagueResults.clear()
        lastLeagueFetchMillis.clear()
        tpblClient.clearCaches()
    }

    fun getCachedScoreboardForDate(dateParam: String?): List<MatchItem>? {
        val key = dateParam ?: return null
        return scoreboardDateCache[key]?.data
    }

    val cachedMatchesFlow: Flow<List<MatchItem>> =
        db.matchCacheDao().observeAll().map { list -> list.map { it.toDomain() } }

    val followedMatchesFlow: Flow<List<FollowedMatch>> =
        db.followedMatchDao().observeAll().map { list ->
            list.map {
                FollowedMatch(
                    matchId = it.matchId,
                    leagueId = it.leagueId,
                    title = it.title,
                    alertScoring = it.alertScoring,
                    alertKickoff = it.alertKickoff,
                    alertFinal = it.alertFinal,
                    createdAt = it.createdAt
                )
            }
        }

    val pinnedLeagueIdsFlow: Flow<List<String>> =
        db.pinnedLeagueDao().observeAll().map { list -> list.map { it.leagueId } }

    val favoriteTeamsFlow: Flow<List<FavoriteTeam>> =
        db.favoriteTeamDao().observeAll().map { list ->
            list.map {
                FavoriteTeam(
                    teamKey = it.teamKey,
                    teamId = it.teamId,
                    leagueId = it.leagueId,
                    name = it.name,
                    abbreviation = it.abbreviation,
                    logoUrl = it.logoUrl,
                    colorHex = it.colorHex,
                    createdAt = it.createdAt
                )
            }
        }

    val notificationLogsFlow: Flow<List<NotificationRecord>> =
        db.notificationLogDao().observeAll().map { list ->
            list.map {
                NotificationRecord(
                    id = it.id,
                    matchId = it.matchId,
                    leagueId = it.leagueId,
                    title = it.title,
                    body = it.body,
                    type = runCatching { AlertType.valueOf(it.type) }.getOrDefault(AlertType.SCORE),
                    timestamp = it.timestamp,
                    isRead = it.isRead
                )
            }
        }

    val unreadCountFlow: Flow<Int> = db.notificationLogDao().observeUnreadCount()

    val savedNewsFlow: Flow<List<SavedNewsArticle>> =
        db.savedNewsDao().observeAll().map { list ->
            list.map {
                SavedNewsArticle(
                    articleId = it.articleId,
                    leagueId = it.leagueId,
                    headline = it.headline,
                    description = it.description,
                    imageUrl = it.imageUrl,
                    articleUrl = it.articleUrl,
                    videoUrl = it.videoUrl,
                    publishedDisplay = it.publishedDisplay,
                    isVideo = it.isVideo,
                    savedAt = it.savedAt
                )
            }
        }

    val userPicksFlow: Flow<List<UserMatchPick>> =
        db.userPickDao().observeAll().map { list ->
            list.map {
                UserMatchPick(
                    matchId = it.matchId,
                    leagueId = it.leagueId,
                    matchTitle = it.matchTitle,
                    pickedTeamId = it.pickedTeamId,
                    pickedTeamAbbr = it.pickedTeamAbbr,
                    result = it.result,
                    createdAt = it.createdAt
                )
            }
        }

    val settingsFlow: Flow<AlertSettings> = db.alertSettingsDao().observe().map { entity ->
        entity?.let {
            AlertSettings(
                notificationsEnabled = it.notificationsEnabled,
                scoreAlerts = it.scoreAlerts,
                leadChangeAlerts = it.leadChangeAlerts,
                kickoffReminders = it.kickoffReminders,
                finalScoreAlerts = it.finalScoreAlerts,
                vibrationEnabled = it.vibrationEnabled,
                autoPollSeconds = it.autoPollSeconds,
                darkTheme = it.darkTheme,
                languageCode = it.languageCode,
                themeMode = it.themeMode,
                hideSpoilers = it.hideSpoilers,
                hapticsEnabled = it.hapticsEnabled,
                quietHoursEnabled = it.quietHoursEnabled,
                quietStartHour = it.quietStartHour,
                quietEndHour = it.quietEndHour,
                reminderLeadMinutes = it.reminderLeadMinutes,
                hideOdds = it.hideOdds,
                keepScreenOnLive = it.keepScreenOnLive,
                hideFinalScores = it.hideFinalScores
            )
        } ?: AlertSettings()
    }

    suspend fun refreshScoreboard(
        dateParam: String? = null,
        forceRefresh: Boolean = false
    ): Result<Pair<List<MatchItem>, List<ScoreAlertEvent>>> =
        withContext(Dispatchers.IO) {
            try {
                val isToday = dateParam == null
                val now = System.currentTimeMillis()
                if (!isToday && !forceRefresh && dateParam != null) {
                    val cached = scoreboardDateCache[dateParam]
                    if (cached != null && cached.isFresh(now)) {
                        return@withContext Result.success(cached.data to emptyList())
                    }
                }

                val upcomingWindow = if (isToday) buildUpcomingDateRange(daysAhead = 7) else null
                val cacheControl = if (forceRefresh) "no-cache" else null
                val followedIds = if (isToday && !forceRefresh) {
                    runCatchingCancellable { followedMatchesFlow.first().map { it.matchId }.toSet() }
                        .getOrDefault(emptySet())
                } else {
                    emptySet()
                }
                val leaguesToFetch = SportLeague.scoreboardLeagues.filter { league ->
                    if (!isToday || forceRefresh) return@filter true
                    val lastFetch = lastLeagueFetchMillis[league.id] ?: return@filter true
                    if (now - lastFetch >= LEAGUE_REFETCH_MS) return@filter true
                    val prev = lastLeagueResults[league.id] ?: return@filter true
                    prev.any { m ->
                        m.status == MatchStatus.LIVE ||
                            (m.id in followedIds && m.status != MatchStatus.FINAL) ||
                            (m.status == MatchStatus.UPCOMING &&
                                m.startTimeMillis > 0L &&
                                m.startTimeMillis <= now + KICKOFF_WINDOW_MS)
                    }
                }
                val skippedLeagues = SportLeague.scoreboardLeagues - leaguesToFetch.toSet()
                var succeededLeagues = 0
                // 120+ leagues: cap concurrency so first load does not
                // burst ESPN (or the radio) with every league at once.
                val fetchGate = Semaphore(12)
                val fetchedPerLeague = coroutineScope {
                    leaguesToFetch.map { league ->
                        async { fetchGate.withPermit {
                            try {
                                if (league == SportLeague.TPBL) {
                                    val tpblMatches = tpblClient.fetchScoreboardForDate(dateParam, forceRefresh)
                                    return@withPermit league to tpblMatches
                                }
                                if (league.sportPath.isBlank() || league.leaguePath.isBlank()) {
                                    return@withPermit league to emptyList()
                                }
                                val raw = api.getScoreboard(league.sportPath, league.leaguePath, dateParam, cacheControl = cacheControl).use { it.string() }
                                var parsed = EspnParser.parseScoreboard(raw, league)
                                    ?: throw IllegalStateException("ESPN error payload for ${league.id}")
                                // On default view, if a league has no events today (e.g. EPL mid-week, NFL, UFC, F1),
                                // fetch its real upcoming 7-day schedule from ESPN so non-basketball sports stay visible.
                                // Water Polo returns HTTP 400 for date ranges, so skip the range fallback for AQUATICS.
                                if (isToday && parsed.isEmpty() && upcomingWindow != null && league.category != SportCategory.AQUATICS) {
                                    val cachedUpcoming = upcomingFallbackCache[league.id]
                                    if (!forceRefresh && cachedUpcoming != null && cachedUpcoming.isFresh(now)) {
                                        parsed = cachedUpcoming.data
                                    } else {
                                        val upcomingRaw = try {
                                            api.getScoreboard(
                                                sport = league.sportPath,
                                                league = league.leaguePath,
                                                dates = upcomingWindow,
                                                limit = 12,
                                                cacheControl = cacheControl
                                            ).use { it.string() }
                                        } catch (e: CancellationException) {
                                            throw e
                                        } catch (_: Exception) {
                                            null
                                        }
                                        if (!upcomingRaw.isNullOrBlank()) {
                                            val upcoming = EspnParser.parseScoreboard(upcomingRaw, league)
                                            if (upcoming != null) {
                                                parsed = upcoming
                                                    .sortedWith(compareBy<MatchItem>({ statusRank(it.status) }, { it.startTimeMillis }))
                                                    .take(6)
                                                upcomingFallbackCache[league.id] = CacheEntry(parsed, now + UPCOMING_FALLBACK_TTL_MS)
                                            }
                                        }
                                        // Failure is not cached as "no matches":
                                        // the next poll retries instead of the
                                        // league vanishing for minutes.
                                    }
                                }
                                league to parsed
                            } catch (e: CancellationException) {
                                throw e
                            } catch (_: Exception) {
                                league to null
                            }
                        } }
                    }.awaitAll()
                }
                val resultsMap = LinkedHashMap<String, MatchItem>()
                val snapshotsByLeague = previousSnapshots.values.groupBy { it.league }
                for ((league, list) in fetchedPerLeague) {
                    if (list != null) {
                        succeededLeagues++
                        if (isToday) {
                            lastLeagueResults[league.id] = list
                            lastLeagueFetchMillis[league.id] = now
                        }
                        list.forEach { item ->
                            // Reuse the previous instance when nothing changed so
                            // Compose can skip the card entirely.
                            val prev = previousSnapshots[item.id]
                            resultsMap[item.id] = if (prev != null && prev == item) prev else item
                        }
                    } else if (isToday) {
                        // One league failing must not make its matches vanish for a
                        // poll cycle; keep the recent snapshot until it recovers.
                        val cutoff = now - 30L * 60L * 1000L
                        snapshotsByLeague[league].orEmpty()
                            .filter { it.updatedAtMillis >= cutoff }
                            .forEach { resultsMap[it.id] = it }
                    }
                }
                // Quiet leagues skipped by tiered polling keep their last
                // successful list verbatim until their next scheduled fetch.
                for (league in skippedLeagues) {
                    // Skipped-by-tiering is not a fresh success.
                    lastLeagueResults[league.id]?.forEach { resultsMap[it.id] = it }
                }
                val results = resultsMap.values.toList()

                if (succeededLeagues == 0 && skippedLeagues.isEmpty()) {
                    val cached = if (isToday) {
                        db.matchCacheDao().observeAll().first().map { it.toDomain() }
                    } else {
                        dateParam?.let { scoreboardDateCache[it]?.data }.orEmpty()
                    }
                    return@withContext if (cached.isNotEmpty()) {
                        Result.success(cached to emptyList())
                    } else {
                        Result.failure(IllegalStateException("無法連線至賽事伺服器"))
                    }
                }

                val alerts = if (isToday && results.isNotEmpty()) {
                    val nowTs = System.currentTimeMillis()
                    val emitted = detectAlerts(results)
                    // Only rows that actually changed (or whose cache timestamp is
                    // getting old) go back to Room; unchanged rows stay untouched.
                    val changed = results.filter { item ->
                        val prev = previousSnapshots[item.id]
                        prev == null || prev != item || nowTs - prev.updatedAtMillis > 24L * 3600L * 1000L
                    }
                    // Merge rather than clear so transient single-league failures never drop alert baselines
                    results.forEach { previousSnapshots[it.id] = it }
                    val shouldPrune = nowTs - lastPruneMillis >= PRUNE_INTERVAL_MS
                    val cacheCutoff = if (shouldPrune) nowTs - 48L * 3600L * 1000L else null
                    db.matchCacheDao().upsertAndPrune(changed.map { it.toEntity() }, cacheCutoff)
                    if (shouldPrune) {
                        lastPruneMillis = nowTs
                        val snapCutoff = nowTs - 48L * 3600L * 1000L
                        previousSnapshots.entries.removeIf { it.value.updatedAtMillis < snapCutoff }
                        val logCutoff = nowTs - 30L * 24L * 3600L * 1000L
                        db.notificationLogDao().pruneOlderThan(logCutoff)
                        db.notificationLogDao().pruneExcessKeepLatest(200)
                        pruneExpiredMemoryCaches(nowTs)
                    }
                    emitted
                } else {
                    emptyList()
                }

                val sorted = results.sortedWith(
                    compareBy<MatchItem>(
                        { statusRank(it.status) },
                        { it.startTimeMillis }
                    )
                )
                if (!isToday && dateParam != null) {
                    val todayKey = requireNotNull(ymdFormatter.get()).format(Calendar.getInstance().time)
                    val ttl = if (dateParam < todayKey) PAST_DATE_TTL_MS else FUTURE_DATE_TTL_MS
                    scoreboardDateCache[dateParam] = CacheEntry(sorted, System.currentTimeMillis() + ttl)
                }
                Result.success(sorted to alerts)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private suspend fun detectAlerts(latest: List<MatchItem>): List<ScoreAlertEvent> {
        if (previousSnapshots.isEmpty()) return emptyList()
        val settings = settingsFlow.first()
        if (!settings.notificationsEnabled) return emptyList()
        val followedMap = followedMatchesFlow.first().associateBy { it.matchId }

        val emitted = mutableListOf<ScoreAlertEvent>()
        for (curr in latest) {
            val prev = previousSnapshots[curr.id] ?: continue
            val sub = followedMap[curr.id]
            // Trigger for explicitly followed matches OR live dramatic scoring events when global alerts are on
            val shouldTrack = sub != null

            if (prev.status == MatchStatus.UPCOMING && curr.status == MatchStatus.LIVE) {
                if (settings.kickoffReminders && shouldTrack && (sub?.alertKickoff != false)) {
                    emitted.add(
                        ScoreAlertEvent(
                            match = curr,
                            title = "${curr.league.shortName} 比賽開打！",
                            body = "${curr.awayTeam.shortName} vs ${curr.homeTeam.shortName} 現已開賽",
                            type = AlertType.KICKOFF
                        )
                    )
                }
            } else if (prev.status != MatchStatus.FINAL && curr.status == MatchStatus.FINAL) {
                if (settings.finalScoreAlerts && shouldTrack && (sub?.alertFinal != false)) {
                    emitted.add(
                        ScoreAlertEvent(
                            match = curr,
                            title = "${curr.league.shortName} 終場比分",
                            body = "${curr.awayTeam.shortName} ${curr.awayTeam.score} - ${curr.homeTeam.score} ${curr.homeTeam.shortName} (${curr.statusDetail})",
                            type = AlertType.FINAL
                        )
                    )
                }
            } else if (curr.status == MatchStatus.LIVE && shouldTrack && (sub?.alertScoring != false)) {
                val scoreChanged = curr.homeTeam.score != prev.homeTeam.score || curr.awayTeam.score != prev.awayTeam.score
                if (scoreChanged && settings.scoreAlerts) {
                    val prevDiff = prev.homeTeam.score - prev.awayTeam.score
                    val currDiff = curr.homeTeam.score - curr.awayTeam.score
                    val leadChanged = (prevDiff > 0 && currDiff < 0) || (prevDiff < 0 && currDiff > 0)
                    val alertType = if (leadChanged && settings.leadChangeAlerts) AlertType.LEAD_CHANGE else AlertType.SCORE
                    val scorer = if (curr.homeTeam.score > prev.homeTeam.score) curr.homeTeam.shortName else curr.awayTeam.shortName
                    emitted.add(
                        ScoreAlertEvent(
                            match = curr,
                            title = if (alertType == AlertType.LEAD_CHANGE) "逆轉超前！${curr.league.shortName}" else "$scorer 得分！${curr.league.shortName}",
                            body = "${curr.awayTeam.shortName} ${curr.awayTeam.score} - ${curr.homeTeam.score} ${curr.homeTeam.shortName} • ${curr.statusDetail}",
                            type = alertType
                        )
                    )
                }
            }
        }
        return emitted
    }

    suspend fun fetchMatchDetail(match: MatchItem, forceRefresh: Boolean = false): Result<MatchDetail> =
        withContext(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()
                if (!forceRefresh) {
                    val cached = detailCache[match.id]
                    if (cached != null && cached.isFresh(now)) {
                        return@withContext Result.success(cached.data.copy(match = match))
                    }
                }
                if (match.league == SportLeague.TPBL) {
                    return@withContext Result.success(tpblClient.buildMatchDetail(match))
                }
                val rawEventId = match.id.substringAfter('_')
                val raw = api.getMatchSummary(
                    match.league.sportPath,
                    match.league.leaguePath,
                    rawEventId,
                    cacheControl = if (forceRefresh) "no-cache" else null
                ).use { it.string() }
                val root = runCatching { JSONObject(raw) }.getOrNull()
                if (root == null || (!root.has("header") && !root.has("boxscore"))) {
                    return@withContext Result.failure(IllegalStateException("ESPN error payload for detail ${match.id}"))
                }
                val detail = EspnParser.parseSummary(raw, match)
                val ttl = when (match.status) {
                    MatchStatus.LIVE -> DETAIL_LIVE_TTL_MS
                    MatchStatus.UPCOMING -> DETAIL_UPCOMING_TTL_MS
                    MatchStatus.FINAL -> DETAIL_FINAL_TTL_MS
                }
                detailCache[match.id] = CacheEntry(detail, now + ttl)
                Result.success(detail)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun fetchStandings(league: SportLeague, forceRefresh: Boolean = false): Result<List<StandingGroup>> =
        withContext(Dispatchers.IO) {
            try {
                val target = if (league == SportLeague.ALL) SportLeague.NBA else league
                val now = System.currentTimeMillis()
                if (!forceRefresh) {
                    val cached = standingsCache[target.id]
                    if (cached != null && cached.isFresh(now)) {
                        return@withContext Result.success(cached.data)
                    }
                }
                if (target == SportLeague.TPBL) {
                    val tpblStandings = tpblClient.fetchStandings(forceRefresh)
                    if (tpblStandings.isNotEmpty()) {
                        standingsCache[target.id] = CacheEntry(tpblStandings, now + STANDINGS_TTL_MS)
                    }
                    return@withContext Result.success(tpblStandings)
                }
                val raw = api.getStandings(
                    target.sportPath,
                    target.leaguePath,
                    cacheControl = if (forceRefresh) "no-cache" else null
                ).use { it.string() }
                val parsed = EspnParser.parseStandings(raw, target)
                if (parsed.isNotEmpty()) {
                    standingsCache[target.id] = CacheEntry(parsed, now + STANDINGS_TTL_MS)
                }
                Result.success(parsed)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun fetchNewsAndVideos(
        league: SportLeague,
        forceRefresh: Boolean = false,
        recommendedLeagues: List<SportLeague>? = null
    ): Result<Pair<List<NewsArticle>, List<HighlightVideo>>> =
        withContext(Dispatchers.IO) {
            val targetLeagues = if (league == SportLeague.ALL) {
                (recommendedLeagues?.takeIf { it.isNotEmpty() } ?: listOf(
                    SportLeague.NBA,
                    SportLeague.MLB,
                    SportLeague.EPL,
                    SportLeague.UCL,
                    SportLeague.F1,
                    SportLeague.ATP,
                    SportLeague.UFC,
                    SportLeague.J1,
                    SportLeague.LALIGA,
                    SportLeague.PGA
                )).filter {
                    it != SportLeague.ALL &&
                        (TaiwanSportsRssParser.isTaiwanRssLeague(it) ||
                            (it.sportPath.isNotBlank() && it.leaguePath.isNotBlank()))
                }
                    .distinct()
                    .take(10)
            } else {
                listOf(league)
            }
            val cacheKey = if (league == SportLeague.ALL) {
                "all_" + targetLeagues.joinToString(",") { it.id }
            } else {
                league.id
            }
            val staleCached = newsCache[cacheKey]?.data
            try {
                val now = System.currentTimeMillis()
                if (!forceRefresh) {
                    val cached = newsCache[cacheKey]
                    if (cached != null && cached.isFresh(now)) {
                        return@withContext Result.success(cached.data)
                    }
                }

                if (league == SportLeague.SWIMMING) {
                    val swimLists = fetchSwimmingNews(maxPerFeed = 12)
                    val articles = interleaveRoundRobin(swimLists).distinctBy { it.articleUrl ?: it.headline }
                    val pair = articles to emptyList<HighlightVideo>()
                    if (articles.isNotEmpty()) {
                        newsCache[cacheKey] = CacheEntry(pair, now + NEWS_TTL_MS)
                        return@withContext Result.success(pair)
                    }
                    return@withContext if (staleCached != null) {
                        Result.success(staleCached)
                    } else {
                        Result.failure(IllegalStateException("無法連線至游泳新聞來源"))
                    }
                }

                if (TaiwanSportsRssParser.isTaiwanRssLeague(league)) {
                    val allTw = interleaveRoundRobin(fetchTaiwanSportsNews(maxPerFeed = 30, forceRefresh = forceRefresh))
                    val filtered = if (league == SportLeague.TW_SPORTS) {
                        allTw
                    } else {
                        allTw.filter { it.league == league }
                    }.distinctBy { it.articleUrl ?: it.headline }
                    val pair = filtered to emptyList<HighlightVideo>()
                    if (allTw.isNotEmpty()) {
                        newsCache[cacheKey] = CacheEntry(pair, now + NEWS_TTL_MS)
                        return@withContext Result.success(pair)
                    }
                    return@withContext if (staleCached != null) {
                        Result.success(staleCached)
                    } else {
                        Result.failure(IllegalStateException("無法連線至台灣體育新聞來源"))
                    }
                }

                if (targetLeagues.isEmpty()) {
                    return@withContext if (staleCached != null) Result.success(staleCached)
                    else Result.success(emptyList<NewsArticle>() to emptyList())
                }

                val espnTargets = targetLeagues.filter { it.sportPath.isNotBlank() && it.leaguePath.isNotBlank() }
                val twTargets = targetLeagues.filter { TaiwanSportsRssParser.isTaiwanRssLeague(it) }.toSet()

                val newsGate = Semaphore(6)
                val pairs = coroutineScope {
                    val espnJobs = espnTargets.map { lg ->
                        async {
                            newsGate.withPermit {
                                try {
                                    val raw = api.getNews(
                                        lg.sportPath,
                                        lg.leaguePath,
                                        limit = if (league == SportLeague.ALL) 6 else 15,
                                        cacheControl = if (forceRefresh) "no-cache" else null
                                    ).use { it.string() }
                                    EspnParser.parseNews(raw, lg)
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (_: Exception) {
                                    null
                                }
                            }
                        }
                    }
                    val twJob = if (twTargets.isNotEmpty()) {
                        async {
                            val combined = interleaveRoundRobin(fetchTaiwanSportsNews(maxPerFeed = 24, forceRefresh = forceRefresh))
                            if (combined.isEmpty()) {
                                null
                            } else {
                                val allowAllTw = SportLeague.TW_SPORTS in twTargets
                                val picked = if (allowAllTw) combined else combined.filter { it.league in twTargets }
                                if (picked.isEmpty()) null else picked.take(18) to emptyList<HighlightVideo>()
                            }
                        }
                    } else null
                    val includeSwim = league == SportLeague.ALL &&
                        (recommendedLeagues?.contains(SportLeague.SWIMMING) == true)
                    val swimJob = if (includeSwim) {
                        async {
                            val combined = interleaveRoundRobin(fetchSwimmingNews(maxPerFeed = 4, forceRefresh = forceRefresh))
                            if (combined.isEmpty()) null
                            else combined to emptyList<HighlightVideo>()
                        }
                    } else null
                    val results = espnJobs.awaitAll().toMutableList()
                    twJob?.let { results.add(it.await()) }
                    swimJob?.let { results.add(it.await()) }
                    results
                }
                if (pairs.all { it == null }) {
                    return@withContext if (staleCached != null) {
                        Result.success(staleCached)
                    } else {
                        Result.failure(IllegalStateException("無法連線至新聞伺服器"))
                    }
                }
                val articles = pairs.filterNotNull().flatMap { it.first }
                    .distinctBy { it.articleUrl ?: it.headline }
                    .sortedByDescending { it.publishedMillis }
                val videos = interleaveRoundRobin(pairs.filterNotNull().map { it.second }).distinctBy { it.id }
                val pair = articles to videos
                if (articles.isNotEmpty() || videos.isNotEmpty()) {
                    newsCache[cacheKey] = CacheEntry(pair, now + NEWS_TTL_MS)
                    Result.success(pair)
                } else if (staleCached != null) {
                    Result.success(staleCached)
                } else {
                    Result.success(pair)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (staleCached != null) Result.success(staleCached)
                else Result.failure(e)
            }
        }

    private suspend fun fetchSwimmingNews(
        maxPerFeed: Int,
        forceRefresh: Boolean = false
    ): List<List<NewsArticle>> = swimmingRssMutex.withLock {
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            swimmingRssCache?.takeIf { it.isFresh(now) }?.let { cached ->
                return@withLock cached.data.map { it.take(maxPerFeed) }
            }
        }
        val fetched = coroutineScope {
            val feeds = listOf(
                "swam" to SwimmingRssParser.SWIMSWAM_FEED_URL,
                "swm" to SwimmingRssParser.SWIMMING_WORLD_FEED_URL
            )
            feeds.map { (tag, url) ->
                async {
                    try {
                        val xml = api.fetchRawUrl(url).use { it.string() }
                        SwimmingRssParser.parse(xml, sourceTag = tag, maxItems = maxOf(maxPerFeed, 20))
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        emptyList()
                    }
                }
            }.awaitAll()
        }
        if (fetched.any { it.isNotEmpty() }) {
            swimmingRssCache = CacheEntry(fetched, System.currentTimeMillis() + NEWS_TTL_MS)
        }
        fetched.map { it.take(maxPerFeed) }
    }

    private suspend fun fetchTaiwanSportsNews(
        maxPerFeed: Int,
        forceRefresh: Boolean = false
    ): List<List<NewsArticle>> = taiwanRssMutex.withLock {
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            taiwanRssCache?.takeIf { it.isFresh(now) }?.let { cached ->
                return@withLock cached.data.map { it.take(maxPerFeed) }
            }
        }
        val fetched = coroutineScope {
            val feeds = listOf(
                "ltn" to TaiwanSportsRssParser.LTN_SPORTS_FEED_URL,
                "cna" to TaiwanSportsRssParser.CNA_SPORTS_FEED_URL
            )
            feeds.map { (tag, url) ->
                async {
                    try {
                        val xml = api.fetchRawUrl(url).use { it.string() }
                        TaiwanSportsRssParser.parse(xml, sourceTag = tag, maxItems = maxOf(maxPerFeed, 30))
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        emptyList()
                    }
                }
            }.awaitAll()
        }
        if (fetched.any { it.isNotEmpty() }) {
            taiwanRssCache = CacheEntry(fetched, System.currentTimeMillis() + NEWS_TTL_MS)
        }
        fetched.map { it.take(maxPerFeed) }
    }

    private fun <T> interleaveRoundRobin(lists: List<List<T>>): List<T> {
        val maxSize = lists.maxOfOrNull { it.size } ?: return emptyList()
        val out = ArrayList<T>()
        for (idx in 0 until maxSize) {
            for (list in lists) {
                if (idx < list.size) out.add(list[idx])
            }
        }
        return out
    }

    private fun buildUpcomingDateRange(daysAhead: Int): String {
        val fmt = requireNotNull(ymdFormatter.get())
        val cal = Calendar.getInstance()
        val start = fmt.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, daysAhead)
        val end = fmt.format(cal.time)
        return "$start-$end"
    }

    @Volatile
    private var lastPruneMillis: Long = 0L

    private fun pruneExpiredMemoryCaches(now: Long) {
        upcomingFallbackCache.entries.removeIf { !it.value.isFresh(now) }
        scoreboardDateCache.entries.removeIf { !it.value.isFresh(now) }
        standingsCache.entries.removeIf { !it.value.isFresh(now) }
        newsCache.entries.removeIf { !it.value.isFresh(now) }
        detailCache.entries.removeIf { !it.value.isFresh(now) }
        teamScheduleCache.entries.removeIf { !it.value.isFresh(now) }
        leadersCache.entries.removeIf { !it.value.isFresh(now) }
        rankingsCache.entries.removeIf { !it.value.isFresh(now) }
        teamDirectoryCache.entries.removeIf { !it.value.isFresh(now) }
        teamSearchCache.entries.removeIf { !it.value.isFresh(now) }
    }

    companion object {
        private const val PRUNE_INTERVAL_MS = 10L * 60L * 1000L
        private const val UPCOMING_FALLBACK_TTL_MS = 10L * 60L * 1000L
        private const val PAST_DATE_TTL_MS = 5L * 60L * 1000L
        private const val FUTURE_DATE_TTL_MS = 60L * 1000L
        private const val STANDINGS_TTL_MS = 5L * 60L * 1000L
        private const val NEWS_TTL_MS = 2L * 60L * 1000L
        private const val DETAIL_LIVE_TTL_MS = 20L * 1000L
        private const val DETAIL_UPCOMING_TTL_MS = 2L * 60L * 1000L
        private const val DETAIL_FINAL_TTL_MS = 10L * 60L * 1000L
        private const val LEAGUE_REFETCH_MS = 5L * 60L * 1000L
        private const val KICKOFF_WINDOW_MS = 10L * 60L * 1000L
        private const val TEAM_DIRECTORY_TTL_MS = 30L * 60L * 1000L
        private const val TEAM_SEARCH_TTL_MS = 10L * 60L * 1000L
    }

    suspend fun toggleFollowMatch(match: MatchItem, isCurrentlyFollowed: Boolean) {
        if (isCurrentlyFollowed) {
            db.followedMatchDao().deleteById(match.id)
        } else {
            db.followedMatchDao().upsert(
                FollowedMatchEntity(
                    matchId = match.id,
                    leagueId = match.league.id,
                    title = "${match.awayTeam.shortName} vs ${match.homeTeam.shortName}",
                    alertScoring = true,
                    alertKickoff = true,
                    alertFinal = true,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun updateFollowedAlertOptions(
        matchId: String,
        alertScoring: Boolean,
        alertKickoff: Boolean,
        alertFinal: Boolean
    ) {
        val current = db.followedMatchDao().getById(matchId) ?: return
        db.followedMatchDao().upsert(
            current.copy(
                alertScoring = alertScoring,
                alertKickoff = alertKickoff,
                alertFinal = alertFinal
            )
        )
    }

    suspend fun unfollowMatch(matchId: String) {
        db.followedMatchDao().deleteById(matchId)
    }

    suspend fun togglePinLeague(league: SportLeague, isCurrentlyPinned: Boolean) {
        if (league == SportLeague.ALL) return
        if (isCurrentlyPinned) {
            db.pinnedLeagueDao().deleteById(league.id)
        } else {
            db.pinnedLeagueDao().upsert(
                PinnedLeagueEntity(
                    leagueId = league.id,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun toggleFavoriteTeam(
        teamId: String,
        leagueId: String,
        name: String,
        abbreviation: String,
        logoUrl: String?,
        colorHex: String?,
        isCurrentlyFavorite: Boolean
    ) {
        val key = "${leagueId}_$teamId"
        if (isCurrentlyFavorite) {
            db.favoriteTeamDao().deleteByKey(key)
        } else {
            db.favoriteTeamDao().upsert(
                FavoriteTeamEntity(
                    teamKey = key,
                    teamId = teamId,
                    leagueId = leagueId,
                    name = name,
                    abbreviation = abbreviation,
                    logoUrl = logoUrl,
                    colorHex = colorHex,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun removeFavoriteTeam(teamKey: String) {
        db.favoriteTeamDao().deleteByKey(teamKey)
    }

    suspend fun fetchTeamSchedule(
        league: SportLeague,
        row: StandingRow
    ): Result<TeamScheduleInfo> = withContext(Dispatchers.IO) {
        val cacheKey = "${league.id}_${row.teamId}"
        val now = System.currentTimeMillis()
        teamScheduleCache[cacheKey]?.takeIf { it.isFresh(now) }?.let {
            return@withContext Result.success(it.data)
        }
        try {
            if (league == SportLeague.TPBL) {
                val tpblSchedule = tpblClient.fetchTeamSchedule(
                    teamId = row.teamId,
                    fallbackName = row.teamName,
                    fallbackAbbr = row.abbreviation,
                    fallbackLogo = row.logoUrl
                )
                teamScheduleCache[cacheKey] = CacheEntry(tpblSchedule, now + STANDINGS_TTL_MS)
                return@withContext Result.success(tpblSchedule)
            }
            coroutineScope {
                val scheduleDef = async {
                    api.getTeamSchedule(league.sportPath, league.leaguePath, row.teamId).use { it.string() }
                }
                val rosterDef = async {
                    runCatchingCancellable {
                        api.getTeamRoster(league.sportPath, league.leaguePath, row.teamId).use { it.string() }
                    }.getOrNull()
                }
                val injuriesDef = async {
                    runCatchingCancellable {
                        api.getTeamInjuries(league.sportPath, league.leaguePath, row.teamId).use { it.string() }
                    }.getOrNull()
                }
                val raw = scheduleDef.await()
                val baseInfo = EspnParser.parseTeamSchedule(
                    json = raw,
                    league = league,
                    fallbackTeamId = row.teamId,
                    fallbackTeamName = row.teamName,
                    fallbackAbbr = row.abbreviation,
                    fallbackLogo = row.logoUrl
                )
                val rosterJson = rosterDef.await()
                val injuriesJson = injuriesDef.await()
                val roster = if (!rosterJson.isNullOrBlank()) {
                    runCatching {
                        EspnExtrasParser.parseTeamRoster(
                            json = rosterJson,
                            league = league,
                            teamId = baseInfo.teamId,
                            teamAbbr = baseInfo.teamAbbr,
                            teamColorHex = baseInfo.colorHex
                        )
                    }.getOrDefault(emptyList())
                } else emptyList()
                val injuries = if (!injuriesJson.isNullOrBlank()) {
                    runCatching {
                        EspnExtrasParser.parseTeamInjuries(
                            json = injuriesJson,
                            league = league,
                            teamId = baseInfo.teamId,
                            teamAbbr = baseInfo.teamAbbr,
                            teamColorHex = baseInfo.colorHex
                        )
                    }.getOrDefault(emptyList())
                } else emptyList()

                val info = baseInfo.copy(rosterPlayers = roster, injuries = injuries)
                // Partial failure (roster/injuries fetch failed) is not
                // cached, so reopening the sheet retries those sections.
                if (rosterJson != null && injuriesJson != null) {
                    teamScheduleCache[cacheKey] = CacheEntry(info, now + STANDINGS_TTL_MS)
                }
                Result.success(info)
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchLeagueTeams(
        league: SportLeague,
        forceRefresh: Boolean = false
    ): Result<List<TeamDirectoryEntry>> = withContext(Dispatchers.IO) {
        if (league == SportLeague.TPBL) {
            val now = System.currentTimeMillis()
            if (!forceRefresh) {
                teamDirectoryCache[league.id]?.takeIf { it.isFresh(now) }?.let {
                    return@withContext Result.success(it.data)
                }
            }
            return@withContext try {
                val parsed = tpblClient.fetchTeams(forceRefresh)
                if (parsed.isNotEmpty()) {
                    teamDirectoryCache[league.id] = CacheEntry(parsed, now + TEAM_DIRECTORY_TTL_MS)
                }
                Result.success(parsed)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
        if (league == SportLeague.ALL || league.sportPath.isBlank() || league.leaguePath.isBlank()) {
            return@withContext Result.success(emptyList())
        }
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            teamDirectoryCache[league.id]?.takeIf { it.isFresh(now) }?.let {
                return@withContext Result.success(it.data)
            }
        }
        try {
            val raw = api.getTeams(league.sportPath, league.leaguePath, limit = 200).use { it.string() }
            val parsed = EspnExtrasParser.parseLeagueTeams(raw, league)
            if (parsed.isNotEmpty()) {
                teamDirectoryCache[league.id] = CacheEntry(parsed, now + TEAM_DIRECTORY_TTL_MS)
            }
            Result.success(parsed)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Global cross-league team search via ESPN's public v3 search endpoint.
     * Automatically translates non-ASCII queries (e.g., Traditional Chinese / Japanese / Korean)
     * to English so localized team names return real ESPN matches.
     * Returns Pair(translatedQueryOrNull, results).
     */
    suspend fun searchTeamsGlobally(
        rawQuery: String,
        forceRefresh: Boolean = false
    ): Result<Pair<String?, List<TeamDirectoryEntry>>> = withContext(Dispatchers.IO) {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) {
            return@withContext Result.success(null to emptyList())
        }
        val cacheKey = trimmed.lowercase(Locale.US)
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            teamSearchCache[cacheKey]?.takeIf { it.isFresh(now) }?.let {
                return@withContext Result.success(it.data)
            }
        }
        try {
            val localTpblMatches = tpblClient.searchLocalTeams(trimmed)
            val hasNonAscii = trimmed.any { it.code > 127 }
            val translatedQuery = if (hasNonAscii) {
                runCatchingCancellable { translateTextViaGoogle(trimmed, "en").first }
                    .getOrNull()
                    ?.trim()
                    ?.takeIf { it.isNotBlank() && !it.equals(trimmed, ignoreCase = true) }
            } else null

            val effectiveQuery = translatedQuery ?: trimmed
            val encoded = Uri.encode(effectiveQuery)
            val url = "https://site.web.api.espn.com/apis/common/v3/search?region=us&lang=en&query=$encoded&limit=30&mode=prefix&type=team"
            val remoteResults = runCatchingCancellable {
                val raw = api.fetchRawUrl(url).use { it.string() }
                var parsed = EspnExtrasParser.parseTeamSearchResults(raw)
                if (parsed.isEmpty() && translatedQuery != null) {
                    val rawUrl = "https://site.web.api.espn.com/apis/common/v3/search?region=us&lang=en&query=${Uri.encode(trimmed)}&limit=30&mode=prefix&type=team"
                    val retryJson = runCatchingCancellable { api.fetchRawUrl(rawUrl).use { it.string() } }.getOrNull()
                    if (!retryJson.isNullOrBlank()) {
                        parsed = runCatching { EspnExtrasParser.parseTeamSearchResults(retryJson) }.getOrDefault(emptyList())
                    }
                }
                parsed
            }.getOrElse { emptyList() }

            val results = (localTpblMatches + remoteResults).distinctBy { it.teamKey }
            val payload = translatedQuery to results
            // Empty results are not cached: a transient ESPN empty reply
            // must not hide teams for the next search.
            if (results.isNotEmpty()) {
                teamSearchCache[cacheKey] = CacheEntry(payload, now + TEAM_SEARCH_TTL_MS)
            }
            Result.success(payload)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchLeagueLeaders(
        league: SportLeague,
        forceRefresh: Boolean = false
    ): Result<List<LeagueLeaderGroup>> = withContext(Dispatchers.IO) {
        val target = if (league == SportLeague.ALL) SportLeague.NBA else league
        if (target.sportPath.isBlank() || target.leaguePath.isBlank()) {
            return@withContext Result.success(emptyList())
        }
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            leadersCache[target.id]?.takeIf { it.isFresh(now) }?.let {
                return@withContext Result.success(it.data)
            }
        }
        try {
            val raw = api.getLeagueLeaders(target.sportPath, target.leaguePath).use { it.string() }
            val parsed = EspnExtrasParser.parseLeagueLeaders(raw, target)
            if (parsed.isNotEmpty()) {
                leadersCache[target.id] = CacheEntry(parsed, now + STANDINGS_TTL_MS)
            }
            Result.success(parsed)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchLeagueRankings(
        league: SportLeague,
        forceRefresh: Boolean = false
    ): Result<List<TeamRankingEntry>> = withContext(Dispatchers.IO) {
        if (league.sportPath.isBlank() || league.leaguePath.isBlank()) {
            return@withContext Result.success(emptyList())
        }
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            rankingsCache[league.id]?.takeIf { it.isFresh(now) }?.let {
                return@withContext Result.success(it.data)
            }
        }
        try {
            val raw = api.getLeagueRankings(league.sportPath, league.leaguePath).use { it.string() }
            val parsed = EspnExtrasParser.parseLeagueRankings(raw)
            if (parsed.isNotEmpty()) {
                rankingsCache[league.id] = CacheEntry(parsed, now + STANDINGS_TTL_MS)
            }
            Result.success(parsed)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleSavedNews(article: NewsArticle, isCurrentlySaved: Boolean) {
        if (isCurrentlySaved) {
            db.savedNewsDao().deleteById(article.id)
        } else {
            db.savedNewsDao().upsert(
                SavedNewsEntity(
                    articleId = article.id,
                    leagueId = article.league.id,
                    headline = article.headline,
                    description = article.description,
                    imageUrl = article.imageUrl,
                    articleUrl = article.articleUrl,
                    videoUrl = article.videoUrl,
                    publishedDisplay = article.publishedDisplay,
                    isVideo = article.isVideo,
                    savedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun saveUserPick(match: MatchItem, teamId: String, teamAbbr: String) {
        db.userPickDao().upsert(
            UserPickEntity(
                matchId = match.id,
                leagueId = match.league.id,
                matchTitle = "${match.awayTeam.shortName} vs ${match.homeTeam.shortName}",
                pickedTeamId = teamId,
                pickedTeamAbbr = teamAbbr,
                result = "PENDING",
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun removeUserPick(matchId: String) {
        db.userPickDao().deleteByMatchId(matchId)
    }

    suspend fun clearUserPicks() {
        db.userPickDao().clearAll()
    }

    suspend fun settleUserPicks(matches: List<MatchItem>) {
        if (matches.isEmpty()) return
        val picks = db.userPickDao().observeAll().first().filter { it.result == "PENDING" }
        if (picks.isEmpty()) return
        val byId = matches.associateBy { it.id }
        for (pick in picks) {
            val m = byId[pick.matchId] ?: continue
            if (m.status != MatchStatus.FINAL) continue
            val outcome = when {
                m.homeTeam.isWinner -> if (pick.pickedTeamId == m.homeTeam.id) "WIN" else "LOSS"
                m.awayTeam.isWinner -> if (pick.pickedTeamId == m.awayTeam.id) "WIN" else "LOSS"
                m.homeTeam.score == m.awayTeam.score -> "DRAW"
                m.homeTeam.score > m.awayTeam.score -> if (pick.pickedTeamId == m.homeTeam.id) "WIN" else "LOSS"
                else -> if (pick.pickedTeamId == m.awayTeam.id) "WIN" else "LOSS"
            }
            db.userPickDao().upsert(
                UserPickEntity(
                    matchId = pick.matchId,
                    leagueId = pick.leagueId,
                    matchTitle = pick.matchTitle,
                    pickedTeamId = pick.pickedTeamId,
                    pickedTeamAbbr = pick.pickedTeamAbbr,
                    result = outcome,
                    createdAt = pick.createdAt
                )
            )
        }
    }

    suspend fun logNotification(event: ScoreAlertEvent): Long =
        db.notificationLogDao().insert(
            NotificationLogEntity(
                matchId = event.match.id,
                leagueId = event.match.league.id,
                title = event.title,
                body = event.body,
                type = event.type.name,
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
        )

    suspend fun markNotificationRead(id: Long) = db.notificationLogDao().markRead(id)
    suspend fun markAllNotificationsRead() = db.notificationLogDao().markAllRead()
    suspend fun clearNotificationLogs() = db.notificationLogDao().clearAll()

    suspend fun updateSettings(settings: AlertSettings) {
        db.alertSettingsDao().upsert(
            AlertSettingsEntity(
                id = 1,
                notificationsEnabled = settings.notificationsEnabled,
                scoreAlerts = settings.scoreAlerts,
                leadChangeAlerts = settings.leadChangeAlerts,
                kickoffReminders = settings.kickoffReminders,
                finalScoreAlerts = settings.finalScoreAlerts,
                vibrationEnabled = settings.vibrationEnabled,
                autoPollSeconds = settings.autoPollSeconds,
                darkTheme = settings.darkTheme,
                dynamicColor = true,
                languageCode = settings.languageCode,
                themeMode = settings.themeMode,
                hideSpoilers = settings.hideSpoilers,
                hapticsEnabled = settings.hapticsEnabled,
                quietHoursEnabled = settings.quietHoursEnabled,
                quietStartHour = settings.quietStartHour,
                quietEndHour = settings.quietEndHour,
                reminderLeadMinutes = settings.reminderLeadMinutes,
                hideOdds = settings.hideOdds,
                keepScreenOnLive = settings.keepScreenOnLive,
                hideFinalScores = settings.hideFinalScores
            )
        )
    }

    suspend fun translateArticleViaGoogle(
        article: NewsArticle,
        targetLangCode: String
    ): Result<NewsTranslation> = withContext(Dispatchers.IO) {
        val cacheKey = "${article.id}:$targetLangCode"
        translationCache[cacheKey]?.let { return@withContext Result.success(it) }
        try {
            val (translatedHeadline, translatedDesc) = coroutineScope {
                val headlineDeferred = async { translateTextViaGoogle(article.headline, targetLangCode) }
                val descDeferred = async {
                    if (article.description.isBlank()) Pair("", null)
                    else translateTextViaGoogle(article.description, targetLangCode)
                }
                headlineDeferred.await() to descDeferred.await()
            }
            val resultHeadline = translatedHeadline.first.ifBlank { article.headline }
            val resultDesc = translatedDesc.first.ifBlank { article.description }
            val translation = NewsTranslation(
                headline = resultHeadline,
                description = resultDesc,
                detectedSourceLang = translatedHeadline.second ?: translatedDesc.second,
                targetLangCode = targetLangCode
            )
            while (translationCache.size > 256) { val eldest = translationCache.keys.firstOrNull() ?: break; translationCache.remove(eldest) }
            translationCache[cacheKey] = translation
            Result.success(translation)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun translateTextViaGoogle(
        text: String,
        targetLangCode: String
    ): Pair<String, String?> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return "" to null
        // Long descriptions overflow the GET query string; translate in
        // chunks and join, keeping the detected language from chunk one.
        if (trimmed.length > 800) {
            val parts = trimmed.chunked(800)
            val out = StringBuilder()
            var detected: String? = null
            for (part in parts) {
                val (piece, lang) = translateTextViaGoogle(part, targetLangCode)
                if (detected == null) detected = lang
                if (out.isNotEmpty() && piece.isNotEmpty()) out.append(' ')
                out.append(piece)
            }
            return out.toString().trim() to detected
        }
        val url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=${Uri.encode(targetLangCode)}&dt=t&q=${Uri.encode(trimmed)}"
        val raw = api.fetchRawUrl(url).use { it.string() }
        val root = JSONArray(raw)
        val segments = root.optJSONArray(0) ?: return "" to null
        val out = StringBuilder()
        for (i in 0 until segments.length()) {
            val piece = segments.optJSONArray(i)?.optString(0).orEmpty()
            out.append(piece)
        }
        val detected = root.optString(2).takeIf { it.isNotBlank() && it != "null" }
        return out.toString().trim() to detected
    }

    private fun statusRank(status: MatchStatus): Int = when (status) {
        MatchStatus.LIVE -> 0
        MatchStatus.UPCOMING -> 1
        MatchStatus.FINAL -> 2
    }

    private fun MatchItem.toEntity(): CachedMatchEntity = CachedMatchEntity(
        id = id,
        leagueId = league.id,
        name = name,
        shortName = shortName,
        status = status.name,
        statusDetail = statusDetail,
        clock = clock,
        period = period,
        startTimeIso = startTimeIso,
        startTimeMillis = startTimeMillis,
        homeId = homeTeam.id,
        homeName = homeTeam.name,
        homeShortName = homeTeam.shortName,
        homeAbbr = homeTeam.abbreviation,
        homeLogo = homeTeam.logoUrl,
        homeColor = homeTeam.colorHex,
        homeRecord = homeTeam.record,
        homeScore = homeTeam.score,
        homeScoreText = homeTeam.scoreText,
        homeWinner = homeTeam.isWinner,
        awayId = awayTeam.id,
        awayName = awayTeam.name,
        awayShortName = awayTeam.shortName,
        awayAbbr = awayTeam.abbreviation,
        awayLogo = awayTeam.logoUrl,
        awayColor = awayTeam.colorHex,
        awayRecord = awayTeam.record,
        awayScore = awayTeam.score,
        awayScoreText = awayTeam.scoreText,
        awayWinner = awayTeam.isWinner,
        venue = venue,
        broadcastsCsv = broadcasts.joinToString("|"),
        officialUrl = officialUrl,
        headline = headline,
        hasHighlights = hasHighlights,
        awayLinescoresCsv = awayTeam.linescores.joinToString("|"),
        homeLinescoresCsv = homeTeam.linescores.joinToString("|"),
        situationText = situationText,
        seriesOrRound = seriesOrRound,
        oddsDisplay = oddsDisplay,
        leaderSnippet = leaderSnippet,
        updatedAtMillis = System.currentTimeMillis()
    )

    private fun CachedMatchEntity.toDomain(): MatchItem = MatchItem(
        id = id,
        league = SportLeague.fromId(leagueId),
        name = name,
        shortName = shortName,
        status = runCatching { MatchStatus.valueOf(status) }.getOrDefault(MatchStatus.UPCOMING),
        statusDetail = statusDetail,
        clock = clock,
        period = period,
        startTimeIso = startTimeIso,
        startTimeMillis = startTimeMillis,
        homeTeam = TeamInfo(
            id = homeId,
            name = homeName,
            shortName = homeShortName,
            abbreviation = homeAbbr,
            logoUrl = homeLogo,
            colorHex = homeColor,
            record = homeRecord,
            score = homeScore,
            scoreText = homeScoreText,
            isWinner = homeWinner,
            linescores = homeLinescoresCsv.split("|").filter { it.isNotBlank() }
        ),
        awayTeam = TeamInfo(
            id = awayId,
            name = awayName,
            shortName = awayShortName,
            abbreviation = awayAbbr,
            logoUrl = awayLogo,
            colorHex = awayColor,
            record = awayRecord,
            score = awayScore,
            scoreText = awayScoreText,
            isWinner = awayWinner,
            linescores = awayLinescoresCsv.split("|").filter { it.isNotBlank() }
        ),
        venue = venue,
        broadcasts = broadcastsCsv.split("|").filter { it.isNotBlank() },
        officialUrl = officialUrl,
        headline = headline,
        hasHighlights = hasHighlights,
        situationText = situationText,
        seriesOrRound = seriesOrRound,
        oddsDisplay = oddsDisplay,
        leaderSnippet = leaderSnippet
    ).also { it.updatedAtMillis = updatedAtMillis }
}
