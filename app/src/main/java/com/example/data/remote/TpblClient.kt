package com.example.data.remote

import com.example.data.model.MatchDetail
import com.example.data.model.MatchItem
import com.example.data.model.MatchStatus
import com.example.data.model.SportLeague
import com.example.data.model.StandingGroup
import com.example.data.model.StandingRow
import com.example.data.model.TeamDirectoryEntry
import com.example.data.model.TeamInfo
import com.example.data.model.TeamScheduleGame
import com.example.data.model.TeamScheduleInfo
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

/**
 * Keyless client & schema-flexible parser for the official TPBL (Taiwan Professional
 * Basketball League) public JSON API (`https://api.tpbl.basketball/api/`).
 *
 * Uses the existing [EspnApiService.fetchRawUrl] so it shares OkHttp's connection pool,
 * disk cache, and timeouts.
 */
class TpblClient(private val api: EspnApiService) {

    private data class CacheEntry<T>(val data: T, val expiresAtMillis: Long) {
        fun isFresh(now: Long = System.currentTimeMillis()): Boolean = now < expiresAtMillis
    }

    private data class TpblTeamMeta(
        val id: String,
        val name: String,
        val shortName: String,
        val abbreviation: String,
        val logoUrl: String?,
        val colorHex: String?
    )

    @Volatile
    private var seasonCache: CacheEntry<Int>? = null

    @Volatile
    private var gamesCache: CacheEntry<List<MatchItem>>? = null

    @Volatile
    private var teamsCache: CacheEntry<List<TeamDirectoryEntry>>? = null

    @Volatile
    private var standingsCache: CacheEntry<List<StandingGroup>>? = null

    private val taipeiTz: TimeZone = TimeZone.getTimeZone("Asia/Taipei")

    fun clearCaches() {
        seasonCache = null
        gamesCache = null
        teamsCache = null
        standingsCache = null
    }

    suspend fun fetchScoreboardForDate(
        dateParam: String?,
        forceRefresh: Boolean = false
    ): List<MatchItem> {
        val now = System.currentTimeMillis()
        val allGames = fetchAllSeasonGames(forceRefresh)
        if (allGames.isEmpty()) return emptyList()

        val ymd = newTaipeiFormatter("yyyyMMdd")
        val targetDate = dateParam ?: ymd.format(now)
        val exactMatches = allGames.filter { game ->
            game.startTimeMillis > 0L && ymd.format(game.startTimeMillis) == targetDate
        }
        if (exactMatches.isNotEmpty() || dateParam != null) {
            return exactMatches.sortedWith(
                compareBy<MatchItem>({ statusRank(it.status) }, { it.startTimeMillis })
            )
        }

        // Default "today" view fallback: show live + upcoming 7-day games (or most recent finals if off-week)
        val weekAhead = now + 7L * 24L * 3600L * 1000L
        val upcoming = allGames
            .filter {
                it.status == MatchStatus.LIVE ||
                    (it.status == MatchStatus.UPCOMING && it.startTimeMillis in (now - 3_600_000L)..weekAhead)
            }
            .sortedWith(compareBy<MatchItem>({ statusRank(it.status) }, { it.startTimeMillis }))
            .take(6)
        if (upcoming.isNotEmpty()) return upcoming

        val nextAny = allGames
            .filter { it.status == MatchStatus.UPCOMING && it.startTimeMillis >= now }
            .sortedBy { it.startTimeMillis }
            .take(4)
        if (nextAny.isNotEmpty()) return nextAny

        return allGames
            .filter { it.status == MatchStatus.FINAL }
            .sortedByDescending { it.startTimeMillis }
            .take(4)
    }

    suspend fun fetchTeams(forceRefresh: Boolean = false): List<TeamDirectoryEntry> {
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            teamsCache?.takeIf { it.isFresh(now) }?.let { return it.data }
        }
        val seasonId = resolveActiveSeasonId(forceRefresh)
        val urls = buildList {
            if (seasonId != null) add("$BASE_URL/seasons/$seasonId/teams")
            add("$BASE_URL/teams")
        }
        for (url in urls) {
            val raw = safeGet(url) ?: continue
            val parsed = parseTeams(raw)
            if (parsed.isNotEmpty()) {
                val entries = parsed.map { meta ->
                    TeamDirectoryEntry(
                        teamId = meta.id,
                        league = SportLeague.TPBL,
                        name = meta.name,
                        shortName = meta.shortName,
                        abbreviation = meta.abbreviation,
                        logoUrl = meta.logoUrl,
                        colorHex = meta.colorHex
                    )
                }.sortedBy { it.name }
                teamsCache = CacheEntry(entries, now + TEAMS_TTL_MS)
                return entries
            }
        }
        // Fallback: derive real teams directly from season games
        val fromGames = fetchAllSeasonGames(forceRefresh = false)
            .flatMap { listOf(it.awayTeam, it.homeTeam) }
            .distinctBy { it.id }
            .filter { it.id.isNotBlank() }
            .map { t ->
                TeamDirectoryEntry(
                    teamId = t.id,
                    league = SportLeague.TPBL,
                    name = t.name,
                    shortName = t.shortName,
                    abbreviation = t.abbreviation,
                    logoUrl = t.logoUrl,
                    colorHex = t.colorHex
                )
            }
            .sortedBy { it.name }
        if (fromGames.isNotEmpty()) {
            teamsCache = CacheEntry(fromGames, now + TEAMS_TTL_MS)
        }
        return fromGames
    }

    suspend fun searchLocalTeams(query: String): List<TeamDirectoryEntry> {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) return emptyList()
        val teams = runCatching { fetchTeams(forceRefresh = false) }.getOrDefault(emptyList())
        if (teams.isEmpty()) return emptyList()
        if (q == "tpbl" || q == "台籃" || q == "職籃") return teams
        return teams.filter { entry ->
            entry.name.lowercase(Locale.ROOT).contains(q) ||
                entry.shortName.lowercase(Locale.ROOT).contains(q) ||
                entry.abbreviation.lowercase(Locale.ROOT).contains(q) ||
                teamAliases(entry.name).any { it.contains(q) }
        }
    }

    suspend fun fetchStandings(forceRefresh: Boolean = false): List<StandingGroup> {
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            standingsCache?.takeIf { it.isFresh(now) }?.let { return it.data }
        }
        val seasonId = resolveActiveSeasonId(forceRefresh)
        val teamMap = fetchTeams(forceRefresh = false).associateBy { it.teamId }
        val urls = buildList {
            if (seasonId != null) add("$BASE_URL/seasons/$seasonId/standings")
            add("$BASE_URL/standings")
        }
        for (url in urls) {
            val raw = safeGet(url) ?: continue
            val parsed = parseStandings(raw, teamMap)
            if (parsed.isNotEmpty()) {
                standingsCache = CacheEntry(parsed, now + STANDINGS_TTL_MS)
                return parsed
            }
        }
        // Compute honest standings strictly from real completed season games if endpoint shape differs
        val games = fetchAllSeasonGames(forceRefresh = false)
        val computed = computeStandingsFromGames(games)
        if (computed.isNotEmpty()) {
            standingsCache = CacheEntry(computed, now + STANDINGS_TTL_MS)
        }
        return computed
    }

    suspend fun fetchTeamSchedule(
        teamId: String,
        fallbackName: String,
        fallbackAbbr: String,
        fallbackLogo: String?
    ): TeamScheduleInfo {
        val games = fetchAllSeasonGames(forceRefresh = false)
        val teamGames = games.filter { it.homeTeam.id == teamId || it.awayTeam.id == teamId }
        val sampleTeam = teamGames.firstOrNull()?.let {
            if (it.homeTeam.id == teamId) it.homeTeam else it.awayTeam
        }
        val dateFmt = newTaipeiFormatter("MM/dd HH:mm")
        val recent = teamGames
            .filter { it.status == MatchStatus.FINAL }
            .sortedByDescending { it.startTimeMillis }
            .take(8)
            .map { g -> toScheduleGame(g, teamId, dateFmt) }
        val upcoming = teamGames
            .filter { it.status != MatchStatus.FINAL }
            .sortedBy { it.startTimeMillis }
            .take(8)
            .map { g -> toScheduleGame(g, teamId, dateFmt) }
        val wins = teamGames.count { g ->
            g.status == MatchStatus.FINAL &&
                ((g.homeTeam.id == teamId && g.homeTeam.isWinner) ||
                    (g.awayTeam.id == teamId && g.awayTeam.isWinner))
        }
        val losses = teamGames.count { g ->
            g.status == MatchStatus.FINAL &&
                ((g.homeTeam.id == teamId && g.awayTeam.isWinner) ||
                    (g.awayTeam.id == teamId && g.homeTeam.isWinner))
        }
        val rec = if (wins + losses > 0) "$wins-$losses" else sampleTeam?.record.orEmpty()
        return TeamScheduleInfo(
            teamId = teamId,
            league = SportLeague.TPBL,
            teamName = sampleTeam?.name ?: fallbackName,
            teamAbbr = sampleTeam?.abbreviation ?: fallbackAbbr,
            logoUrl = sampleTeam?.logoUrl ?: fallbackLogo,
            colorHex = sampleTeam?.colorHex ?: TPBL_DEFAULT_COLOR,
            record = rec,
            standingSummary = if (rec.isNotBlank()) "TPBL 戰績 $rec" else "TPBL 台灣職籃",
            recentGames = recent,
            upcomingGames = upcoming
        )
    }

    fun buildMatchDetail(match: MatchItem): MatchDetail = MatchDetail(
        match = match,
        plays = emptyList(),
        stats = emptyList(),
        leaders = emptyList(),
        videos = emptyList(),
        winProbHome = emptyList(),
        attendance = null
    )

    private suspend fun fetchAllSeasonGames(forceRefresh: Boolean): List<MatchItem> {
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            gamesCache?.takeIf { it.isFresh(now) }?.let { return it.data }
        }
        val seasonId = resolveActiveSeasonId(forceRefresh) ?: return gamesCache?.data.orEmpty()
        val raw = safeGet("$BASE_URL/seasons/$seasonId/games") ?: return gamesCache?.data.orEmpty()
        val teamsById = runCatching {
            val teamRaw = safeGet("$BASE_URL/seasons/$seasonId/teams") ?: safeGet("$BASE_URL/teams")
            if (teamRaw != null) parseTeams(teamRaw).associateBy { it.id } else emptyMap()
        }.getOrDefault(emptyMap())
        val parsed = parseGames(raw, teamsById)
        val hasLive = parsed.any { it.status == MatchStatus.LIVE }
        val ttl = if (hasLive) GAMES_LIVE_TTL_MS else GAMES_IDLE_TTL_MS
        if (parsed.isNotEmpty()) {
            gamesCache = CacheEntry(parsed, now + ttl)
        }
        return parsed.ifEmpty { gamesCache?.data.orEmpty() }
    }

    private suspend fun resolveActiveSeasonId(forceRefresh: Boolean): Int? {
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            seasonCache?.takeIf { it.isFresh(now) }?.let { return it.data }
        }
        val raw = safeGet("$BASE_URL/seasons") ?: return seasonCache?.data
        val id = parseActiveSeasonId(raw)
        if (id != null) {
            seasonCache = CacheEntry(id, now + SEASON_TTL_MS)
        }
        return id ?: seasonCache?.data
    }

    private suspend fun safeGet(url: String): String? = try {
        api.fetchRawUrl(url).use { it.string() }.takeIf { it.isNotBlank() }
    } catch (ce: CancellationException) {
        throw ce
    } catch (_: Exception) {
        null
    }

    private fun parseActiveSeasonId(raw: String): Int? = runCatching {
        val arr = extractArray(raw) ?: return null
        val currentYear = Calendar.getInstance(taipeiTz).get(Calendar.YEAR)
        var bestActiveId: Int? = null
        var bestFallbackId: Int? = null
        var maxId = Int.MIN_VALUE
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optInt("id", -1).takeIf { it > 0 } ?: continue
            if (id > maxId) maxId = id
            val status = obj.optString("status", "").lowercase(Locale.ROOT)
            val isCurrent = obj.optBoolean("is_current", false) ||
                status == "active" || status == "ongoing" || status == "in_progress"
            val name = obj.optString("name", "") + " " + obj.optString("start_date", "") + " " + obj.optString("end_date", "")
            if (isCurrent) {
                bestActiveId = maxOf(bestActiveId ?: id, id)
            } else if (name.contains(currentYear.toString()) || name.contains((currentYear - 1).toString())) {
                bestFallbackId = maxOf(bestFallbackId ?: id, id)
            }
        }
        bestActiveId ?: bestFallbackId ?: maxId.takeIf { it > 0 }
    }.getOrNull()

    private fun parseTeams(raw: String): List<TpblTeamMeta> = runCatching {
        val arr = extractArray(raw) ?: return emptyList()
        val out = ArrayList<TpblTeamMeta>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id").takeIf { it.isNotBlank() && it != "null" } ?: continue
            val name = firstNonBlank(obj, "name", "team_name", "full_name") ?: continue
            val short = firstNonBlank(obj, "short_name", "nickname") ?: compactTaiwanTeamName(name)
            val abbr = firstNonBlank(obj, "code", "abbreviation", "short_code")
                ?.takeIf { it.length <= 5 }
                ?: defaultAbbrForTeam(name)
            val logo = firstNonBlank(obj, "logo", "logo_url", "icon", "image")?.toHttpsOrNull()
            val color = firstNonBlank(obj, "color", "primary_color", "theme_color")
                ?.removePrefix("#")
                ?.takeIf { it.length == 6 }
                ?: defaultColorForTeam(name)
            out.add(TpblTeamMeta(id, name, short, abbr, logo, color))
        }
        out
    }.getOrDefault(emptyList())

    private fun parseGames(raw: String, teamsById: Map<String, TpblTeamMeta>): List<MatchItem> = runCatching {
        val arr = extractArray(raw) ?: return emptyList()
        val out = ArrayList<MatchItem>(arr.length())
        for (i in 0 until arr.length()) {
            val g = arr.optJSONObject(i) ?: continue
            val gameId = g.optString("id").takeIf { it.isNotBlank() && it != "null" } ?: continue

            val homeObj = g.optJSONObject("home_team")
            val awayObj = g.optJSONObject("away_team")
            val homeId = homeObj?.optString("id")?.takeIf { it.isNotBlank() }
                ?: g.optString("home_team_id").takeIf { it.isNotBlank() && it != "null" } ?: continue
            val awayId = awayObj?.optString("id")?.takeIf { it.isNotBlank() }
                ?: g.optString("away_team_id").takeIf { it.isNotBlank() && it != "null" } ?: continue

            val homeMeta = teamsById[homeId]
            val awayMeta = teamsById[awayId]

            val scoreObj = g.optJSONObject("score")
            val homeScore = extractInt(scoreObj, "home")
                ?: extractInt(g, "home_score", "home_points", "home_team_score")
                ?: 0
            val awayScore = extractInt(scoreObj, "away")
                ?: extractInt(g, "away_score", "away_points", "away_team_score")
                ?: 0

            val homeLines = extractQuarterScores(scoreObj?.optJSONObject("detail"), "home_quarters", "home")
                .ifEmpty { extractQuarterScores(g, "home_quarters", "home_period_scores") }
            val awayLines = extractQuarterScores(scoreObj?.optJSONObject("detail"), "away_quarters", "away")
                .ifEmpty { extractQuarterScores(g, "away_quarters", "away_period_scores") }

            val startIso = firstNonBlank(g, "tipoff", "game_time", "start_time", "played_at")
                ?: listOfNotNull(firstNonBlank(g, "date", "game_date"), firstNonBlank(g, "time"))
                    .takeIf { it.isNotEmpty() }
                    ?.joinToString("T")
                .orEmpty()
            val startMillis = parseTaipeiMillis(startIso)

            val rawStatus = firstNonBlank(g, "status", "game_status", "state")?.lowercase(Locale.ROOT).orEmpty()
            val status = resolveStatus(rawStatus, homeScore, awayScore, startMillis)

            val homeWon = status == MatchStatus.FINAL && homeScore > awayScore
            val awayWon = status == MatchStatus.FINAL && awayScore > homeScore

            val homeName = homeObj?.let { firstNonBlank(it, "name", "team_name") }
                ?: homeMeta?.name ?: "主隊"
            val awayName = awayObj?.let { firstNonBlank(it, "name", "team_name") }
                ?: awayMeta?.name ?: "客隊"

            val homeInfo = TeamInfo(
                id = homeId,
                name = homeName,
                shortName = homeObj?.let { firstNonBlank(it, "short_name", "nickname") }
                    ?: homeMeta?.shortName ?: compactTaiwanTeamName(homeName),
                abbreviation = homeObj?.let { firstNonBlank(it, "code", "abbreviation", "short_name") }
                    ?.takeIf { it.length <= 5 }
                    ?: homeMeta?.abbreviation ?: defaultAbbrForTeam(homeName),
                logoUrl = homeObj?.let { firstNonBlank(it, "logo", "logo_url", "image") }?.toHttpsOrNull()
                    ?: homeMeta?.logoUrl,
                colorHex = homeObj?.let { firstNonBlank(it, "color", "primary_color") }?.removePrefix("#")?.takeIf { it.length == 6 }
                    ?: homeMeta?.colorHex ?: defaultColorForTeam(homeName),
                record = "",
                score = homeScore,
                scoreText = if (status == MatchStatus.UPCOMING) "-" else homeScore.toString(),
                isWinner = homeWon,
                linescores = homeLines
            )
            val awayInfo = TeamInfo(
                id = awayId,
                name = awayName,
                shortName = awayObj?.let { firstNonBlank(it, "short_name", "nickname") }
                    ?: awayMeta?.shortName ?: compactTaiwanTeamName(awayName),
                abbreviation = awayObj?.let { firstNonBlank(it, "code", "abbreviation", "short_name") }
                    ?.takeIf { it.length <= 5 }
                    ?: awayMeta?.abbreviation ?: defaultAbbrForTeam(awayName),
                logoUrl = awayObj?.let { firstNonBlank(it, "logo", "logo_url", "image") }?.toHttpsOrNull()
                    ?: awayMeta?.logoUrl,
                colorHex = awayObj?.let { firstNonBlank(it, "color", "primary_color") }?.removePrefix("#")?.takeIf { it.length == 6 }
                    ?: awayMeta?.colorHex ?: defaultColorForTeam(awayName),
                record = "",
                score = awayScore,
                scoreText = if (status == MatchStatus.UPCOMING) "-" else awayScore.toString(),
                isWinner = awayWon,
                linescores = awayLines
            )

            val venue = g.optJSONObject("venue")?.let { firstNonBlank(it, "name", "venue_name") }
                ?: firstNonBlank(g, "venue_name", "stadium", "arena", "venue")
                .orEmpty()
            val gameNo = firstNonBlank(g, "game_no", "code")?.let { if (it.startsWith("G", true)) it else "G$it" }
            val clock = firstNonBlank(g, "clock", "game_clock", "time_left").orEmpty()
            val period = extractInt(g, "period", "quarter", "current_quarter") ?: 0
            val statusDetail = when (status) {
                MatchStatus.FINAL -> "終場"
                MatchStatus.LIVE -> buildString {
                    if (period > 0) append(if (period > 4) "OT${period - 4}" else "Q$period") else append("進行中")
                    if (clock.isNotBlank()) append(" $clock")
                }
                MatchStatus.UPCOMING -> {
                    if (startMillis > 0L) newTaipeiFormatter("MM/dd HH:mm").format(startMillis) else "未開賽"
                }
            }
            out.add(
                MatchItem(
                    id = "tpbl_$gameId",
                    league = SportLeague.TPBL,
                    name = "${awayInfo.name} vs ${homeInfo.name}",
                    shortName = "${awayInfo.shortName} @ ${homeInfo.shortName}",
                    status = status,
                    statusDetail = statusDetail,
                    clock = clock,
                    period = period,
                    startTimeIso = startIso,
                    startTimeMillis = startMillis,
                    homeTeam = homeInfo,
                    awayTeam = awayInfo,
                    venue = venue,
                    broadcasts = emptyList(),
                    officialUrl = "https://tpbl.basketball/schedule",
                    seriesOrRound = gameNo
                )
            )
        }
        out
    }.getOrDefault(emptyList())

    private fun parseStandings(
        raw: String,
        teamsById: Map<String, TeamDirectoryEntry>
    ): List<StandingGroup> = runCatching {
        val arr = extractArray(raw, "standings", "data", "teams", "items") ?: return emptyList()
        val rows = ArrayList<StandingRow>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val teamObj = obj.optJSONObject("team")
            val teamId = teamObj?.optString("id")?.takeIf { it.isNotBlank() }
                ?: obj.optString("team_id").takeIf { it.isNotBlank() && it != "null" }
                ?: obj.optString("id")
            val meta = teamsById[teamId]
            val name = teamObj?.let { firstNonBlank(it, "name", "team_name") }
                ?: firstNonBlank(obj, "team_name", "name")
                ?: meta?.name ?: continue
            val abbr = teamObj?.let { firstNonBlank(it, "code", "abbreviation", "short_name") }
                ?.takeIf { it.length <= 5 }
                ?: meta?.abbreviation ?: defaultAbbrForTeam(name)
            val logo = teamObj?.let { firstNonBlank(it, "logo", "logo_url", "image") }?.toHttpsOrNull()
                ?: meta?.logoUrl
            val rank = extractInt(obj, "rank", "position", "seed") ?: (i + 1)
            val wins = extractInt(obj, "wins", "won", "win") ?: 0
            val losses = extractInt(obj, "losses", "lost", "loss") ?: 0
            val played = extractInt(obj, "games_played", "played", "gp") ?: (wins + losses)
            val pctRaw = obj.optDouble("win_percentage", obj.optDouble("win_rate", Double.NaN))
            val pct = if (!pctRaw.isNaN()) {
                val normalized = if (pctRaw > 1.0) pctRaw / 100.0 else pctRaw
                String.format(Locale.US, ".%03d", (normalized * 1000).toInt().coerceIn(0, 999))
            } else if (wins + losses > 0) {
                String.format(Locale.US, ".%03d", ((wins.toFloat() / (wins + losses)) * 1000).toInt().coerceIn(0, 999))
            } else ".000"
            val streak = firstNonBlank(obj, "streak", "current_streak").orEmpty()
            val gb = firstNonBlank(obj, "games_behind", "gb")
            rows.add(
                StandingRow(
                    rank = rank,
                    teamId = teamId,
                    teamName = name,
                    abbreviation = abbr,
                    logoUrl = logo,
                    played = played.toString(),
                    wins = wins.toString(),
                    losses = losses.toString(),
                    draws = "0",
                    pointsOrPct = pct,
                    streak = streak,
                    note = null,
                    gamesBehind = gb
                )
            )
        }
        if (rows.isEmpty()) emptyList()
        else listOf(StandingGroup(name = "TPBL 例行賽戰績", rows = rows.sortedBy { it.rank }, isSoccerTable = false))
    }.getOrDefault(emptyList())

    private fun computeStandingsFromGames(games: List<MatchItem>): List<StandingGroup> {
        val finals = games.filter { it.status == MatchStatus.FINAL && it.homeTeam.score != it.awayTeam.score }
        if (finals.isEmpty()) return emptyList()
        data class Acc(val team: TeamInfo, var w: Int = 0, var l: Int = 0, var streak: Int = 0)
        val map = LinkedHashMap<String, Acc>()
        for (g in finals.sortedBy { it.startTimeMillis }) {
            val h = map.getOrPut(g.homeTeam.id) { Acc(g.homeTeam) }
            val a = map.getOrPut(g.awayTeam.id) { Acc(g.awayTeam) }
            if (g.homeTeam.score > g.awayTeam.score) {
                h.w++; h.streak = if (h.streak > 0) h.streak + 1 else 1
                a.l++; a.streak = if (a.streak < 0) a.streak - 1 else -1
            } else {
                a.w++; a.streak = if (a.streak > 0) a.streak + 1 else 1
                h.l++; h.streak = if (h.streak < 0) h.streak - 1 else -1
            }
        }
        val sorted = map.values.sortedWith(
            compareByDescending<Acc> { if (it.w + it.l == 0) 0f else it.w.toFloat() / (it.w + it.l) }
                .thenByDescending { it.w }
        )
        val leader = sorted.first()
        val rows = sorted.mapIndexed { idx, acc ->
            val gp = acc.w + acc.l
            val pct = if (gp > 0) String.format(Locale.US, "%.3f", acc.w.toFloat() / gp) else ".000"
            val gbVal = ((leader.w - acc.w) + (acc.l - leader.l)) / 2f
            val gb = if (idx == 0 || gbVal <= 0f) "-" else String.format(Locale.US, "%.1f", gbVal)
            val streakStr = when {
                acc.streak > 0 -> "W${acc.streak}"
                acc.streak < 0 -> "L${abs(acc.streak)}"
                else -> "-"
            }
            StandingRow(
                rank = idx + 1,
                teamId = acc.team.id,
                teamName = acc.team.name,
                abbreviation = acc.team.abbreviation,
                logoUrl = acc.team.logoUrl,
                played = gp.toString(),
                wins = acc.w.toString(),
                losses = acc.l.toString(),
                draws = "0",
                pointsOrPct = pct,
                streak = streakStr,
                note = null,
                gamesBehind = gb
            )
        }
        return listOf(StandingGroup(name = "TPBL 戰績榜", rows = rows, isSoccerTable = false))
    }

    private fun toScheduleGame(g: MatchItem, teamId: String, dateFmt: SimpleDateFormat): TeamScheduleGame {
        val isHome = g.homeTeam.id == teamId
        val opp = if (isHome) g.awayTeam else g.homeTeam
        val myScore = if (isHome) g.homeTeam.score else g.awayTeam.score
        val oppScore = if (isHome) g.awayTeam.score else g.homeTeam.score
        val outcome = when {
            g.status != MatchStatus.FINAL -> ""
            myScore > oppScore -> "W"
            myScore < oppScore -> "L"
            else -> "D"
        }
        val scoreText = if (g.status == MatchStatus.UPCOMING) "-" else "$myScore-$oppScore"
        return TeamScheduleGame(
            matchId = g.id,
            eventId = g.id.substringAfter('_'),
            opponentAbbr = opp.abbreviation,
            opponentName = opp.shortName,
            opponentLogoUrl = opp.logoUrl,
            dateLabel = if (g.startTimeMillis > 0L) dateFmt.format(g.startTimeMillis) else g.statusDetail,
            isHome = isHome,
            status = g.status,
            scoreText = scoreText,
            outcome = outcome,
            startTimeMillis = g.startTimeMillis,
            venue = g.venue
        )
    }

    private fun resolveStatus(
        rawStatus: String,
        homeScore: Int,
        awayScore: Int,
        startMillis: Long
    ): MatchStatus {
        return when {
            rawStatus.contains("final") || rawStatus.contains("finish") ||
                rawStatus.contains("end") || rawStatus.contains("complete") -> MatchStatus.FINAL
            rawStatus.contains("live") || rawStatus.contains("progress") ||
                rawStatus.contains("playing") || rawStatus.contains("ongoing") ||
                rawStatus.contains("halftime") || rawStatus.contains("quarter") -> MatchStatus.LIVE
            rawStatus.contains("sched") || rawStatus.contains("upcoming") ||
                rawStatus.contains("not_start") || rawStatus.contains("pending") -> MatchStatus.UPCOMING
            (homeScore > 0 || awayScore > 0) && startMillis > 0L &&
                System.currentTimeMillis() - startMillis > 3L * 3600L * 1000L -> MatchStatus.FINAL
            (homeScore > 0 || awayScore > 0) -> MatchStatus.LIVE
            else -> MatchStatus.UPCOMING
        }
    }

    private fun parseTaipeiMillis(raw: String): Long {
        if (raw.isBlank()) return 0L
        val normalized = raw.trim().replace(' ', 'T').removeSuffix("Z")
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm",
            "yyyy-MM-dd"
        )
        for (p in patterns) {
            val sdf = SimpleDateFormat(p, Locale.US).apply {
                if (!p.contains("X")) timeZone = taipeiTz
            }
            val ms = try { sdf.parse(normalized)?.time } catch (_: Exception) { null }
            if (ms != null && ms > 0L) return ms
        }
        return 0L
    }

    private fun extractArray(raw: String, vararg keys: String): JSONArray? {
        val trimmed = raw.trim()
        if (trimmed.startsWith("[")) return runCatching { JSONArray(trimmed) }.getOrNull()
        val obj = runCatching { JSONObject(trimmed) }.getOrNull() ?: return null
        val lookup = if (keys.isNotEmpty()) keys else arrayOf("data", "items", "results")
        for (k in lookup) {
            val arr = obj.optJSONArray(k)
            if (arr != null) return arr
            val nested = obj.optJSONObject(k)?.optJSONArray("data")
            if (nested != null) return nested
        }
        return null
    }

    private fun extractQuarterScores(obj: JSONObject?, vararg keys: String): List<String> {
        if (obj == null) return emptyList()
        for (k in keys) {
            val arr = obj.optJSONArray(k) ?: continue
            val out = ArrayList<String>(arr.length())
            for (i in 0 until arr.length()) {
                val s = arr.optString(i).trim()
                if (s.isNotBlank() && s != "null") out.add(s)
            }
            if (out.isNotEmpty()) return out
        }
        return emptyList()
    }

    private fun extractInt(obj: JSONObject?, vararg keys: String): Int? {
        if (obj == null) return null
        for (k in keys) {
            if (!obj.has(k) || obj.isNull(k)) continue
            val v = obj.opt(k)
            when (v) {
                is Number -> return v.toInt()
                is String -> v.trim().toIntOrNull()?.let { return it }
            }
        }
        return null
    }

    private fun firstNonBlank(obj: JSONObject, vararg keys: String): String? {
        for (k in keys) {
            if (!obj.has(k) || obj.isNull(k)) continue
            val s = obj.optString(k, "").trim()
            if (s.isNotBlank() && s != "null") return s
        }
        return null
    }

    private fun String.toHttpsOrNull(): String? = when {
        startsWith("https://", ignoreCase = true) -> this
        startsWith("http://", ignoreCase = true) -> "https://" + substring(7)
        else -> null
    }

    private fun newTaipeiFormatter(pattern: String): SimpleDateFormat =
        SimpleDateFormat(pattern, Locale.US).apply { timeZone = taipeiTz }

    private fun statusRank(status: MatchStatus): Int = when (status) {
        MatchStatus.LIVE -> 0
        MatchStatus.UPCOMING -> 1
        MatchStatus.FINAL -> 2
    }

    private fun compactTaiwanTeamName(full: String): String = when {
        "國王" in full -> "新北國王"
        "夢想家" in full -> "夢想家"
        "海神" in full -> "全家海神"
        "戰神" in full -> "台新戰神"
        "攻城獅" in full -> "攻城獅"
        "雲豹" in full -> "永豐雲豹"
        "特攻" in full -> "中信特攻"
        else -> full.take(4)
    }

    private fun defaultAbbrForTeam(full: String): String = when {
        "國王" in full -> "KNG"
        "夢想家" in full -> "DRM"
        "海神" in full -> "AQS"
        "戰神" in full -> "MRS"
        "攻城獅" in full -> "LNR"
        "雲豹" in full -> "LPD"
        "特攻" in full -> "DEA"
        else -> full.take(3).uppercase(Locale.ROOT)
    }

    private fun defaultColorForTeam(full: String): String = when {
        "國王" in full -> "F5A623"
        "夢想家" in full -> "008A5E"
        "海神" in full -> "005A9C"
        "戰神" in full -> "C8102E"
        "攻城獅" in full -> "5E2D91"
        "雲豹" in full -> "22A06B"
        "特攻" in full -> "F5C400"
        else -> TPBL_DEFAULT_COLOR
    }

    private fun teamAliases(full: String): List<String> = when {
        "國王" in full -> listOf("kings", "new taipei kings", "kng", "國王")
        "夢想家" in full -> listOf("dreamers", "formosa dreamers", "drm", "夢想家")
        "海神" in full -> listOf("aquas", "kaohsiung aquas", "aqs", "海神")
        "戰神" in full -> listOf("mars", "taipei mars", "taishin", "mrs", "戰神")
        "攻城獅" in full -> listOf("lioneers", "hsinchu lioneers", "lnr", "攻城獅")
        "雲豹" in full -> listOf("leopards", "taoyuan leopards", "beer", "lpd", "雲豹")
        "特攻" in full -> listOf("dea", "ctbc", "special", "特攻")
        else -> emptyList()
    }

    companion object {
        const val BASE_URL = "https://api.tpbl.basketball/api"
        private const val TPBL_DEFAULT_COLOR = "0F62FE"
        private const val SEASON_TTL_MS = 6L * 3600L * 1000L
        private const val TEAMS_TTL_MS = 30L * 60L * 1000L
        private const val STANDINGS_TTL_MS = 5L * 60L * 1000L
        private const val GAMES_LIVE_TTL_MS = 25L * 1000L
        private const val GAMES_IDLE_TTL_MS = 5L * 60L * 1000L
    }
}
