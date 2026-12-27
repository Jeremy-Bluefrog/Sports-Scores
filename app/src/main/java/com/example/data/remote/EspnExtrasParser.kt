package com.example.data.remote

import com.example.data.model.DriveInfo
import com.example.data.model.HeadToHeadGame
import com.example.data.model.InjuryEntry
import com.example.data.model.LeagueLeaderEntry
import com.example.data.model.LeagueLeaderGroup
import com.example.data.model.LineupPlayer
import com.example.data.model.MatchPredictorInfo
import com.example.data.model.ShotCoordinate
import com.example.data.model.SportLeague
import com.example.data.model.TeamRankingEntry
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Extended ESPN JSON parsers for head-to-head series, injuries, starting lineups,
 * pre-game predictor/pickcenter, shot coordinates, league leaders, Top 25 rankings,
 * team rosters, and multi-tier athlete headshot candidate resolution.
 */
object EspnExtrasParser {

    private val isoFormats = listOf(
        "yyyy-MM-dd'T'HH:mm'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mmXXX"
    )

    fun normalizeHttps(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        return when {
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("http://", ignoreCase = true) -> "https://" + trimmed.removePrefix("http://")
            trimmed.startsWith("//") -> "https:$trimmed"
            else -> null
        }
    }

    fun buildHeadshotCandidates(athlete: JSONObject, league: SportLeague?): List<String> {
        val out = LinkedHashSet<String>()
        fun add(url: String?) {
            normalizeHttps(url)?.let { out.add(it) }
        }

        val headshotObj = athlete.optJSONObject("headshot")
        if (headshotObj != null) {
            add(headshotObj.optString("href"))
            add(headshotObj.optString("alt"))
        }
        val rawHeadshot = athlete.opt("headshot") as? String
        add(rawHeadshot)
        add(athlete.optJSONObject("photo")?.optString("href"))
        add(athlete.optString("photo").takeIf { it.contains("http") })
        add(athlete.optString("portrait").takeIf { it.contains("http") })

        athlete.optJSONArray("images")?.let { images ->
            for (i in 0 until images.length()) {
                val obj = images.optJSONObject(i) ?: continue
                add(obj.optString("href"))
                add(obj.optString("url"))
            }
        }

        val athleteId = athlete.optString("id").trim()
        if (athleteId.isNotEmpty() && athleteId.all { it.isDigit() } && league != null) {
            val primaryBucket = leagueHeadshotBucket(league)
            if (primaryBucket != null) {
                val full = "https://a.espncdn.com/i/headshots/$primaryBucket/players/full/$athleteId.png"
                add(full)
                add("https://a.espncdn.com/combiner/i?img=/i/headshots/$primaryBucket/players/full/$athleteId.png&w=200&h=200&cb=1")
            }
            if (league == SportLeague.F1 || league == SportLeague.INDYCAR || league == SportLeague.NASCAR) {
                add("https://a.espncdn.com/i/headshots/rpm/players/full/$athleteId.png")
            }
            if (league == SportLeague.UFC || league == SportLeague.PFL) {
                add("https://a.espncdn.com/i/headshots/mma/players/full/$athleteId.png")
            }
            if (league == SportLeague.EPL || league == SportLeague.UCL || league == SportLeague.LALIGA ||
                league == SportLeague.SERIEA || league == SportLeague.BUNDESLIGA || league == SportLeague.LIGUE1 ||
                league == SportLeague.MLS || league == SportLeague.UEL || league == SportLeague.FACUP
            ) {
                add("https://a.espncdn.com/i/headshots/soccer/players/full/$athleteId.png")
            }
        }

        return out.toList()
    }

    private fun leagueHeadshotBucket(league: SportLeague): String? = when (league) {
        SportLeague.NBA -> "nba"
        SportLeague.WNBA -> "wnba"
        SportLeague.NCAAB -> "mens-college-basketball"
        SportLeague.NCAAW -> "womens-college-basketball"
        SportLeague.NFL -> "nfl"
        SportLeague.NCAAF -> "college-football"
        SportLeague.MLB -> "mlb"
        SportLeague.NHL -> "nhl"
        SportLeague.UFC, SportLeague.PFL -> "mma"
        SportLeague.PGA, SportLeague.LPGA, SportLeague.DP_WORLD, SportLeague.LIV -> "golf"
        SportLeague.EPL, SportLeague.UCL, SportLeague.UEL, SportLeague.FACUP,
        SportLeague.LALIGA, SportLeague.SERIEA, SportLeague.BUNDESLIGA,
        SportLeague.LIGUE1, SportLeague.EREDIVISIE, SportLeague.PRIMEIRA,
        SportLeague.MLS, SportLeague.LIGAMX, SportLeague.NWSL -> "soccer"
        SportLeague.ATP, SportLeague.WTA -> "tennis"
        SportLeague.F1 -> "f1"
        SportLeague.INDYCAR -> "indycar"
        SportLeague.NASCAR -> "nascar"
        SportLeague.COLLEGE_BASEBALL -> "college-baseball"
        SportLeague.COLLEGE_HOCKEY -> "mens-college-hockey"
        SportLeague.NCAAM_VB -> "mens-college-volleyball"
        SportLeague.NCAAW_VB -> "womens-college-volleyball"
        SportLeague.NRL -> "rugby-league"
        SportLeague.NCAAM_WP -> "mens-college-water-polo"
        SportLeague.NCAAW_WP -> "womens-college-water-polo"
        else -> null
    }

    private fun parseIsoMillis(raw: String): Long {
        if (raw.isBlank()) return 0L
        for (pattern in isoFormats) {
            try {
                val fmt = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val parsed = fmt.parse(raw)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
            }
        }
        return 0L
    }

    fun parseHeadToHeadGames(arr: JSONArray?): List<HeadToHeadGame> {
        if (arr == null || arr.length() == 0) return emptyList()
        val out = mutableListOf<HeadToHeadGame>()
        val dateFmt = SimpleDateFormat("M/d", Locale.getDefault())
        for (s in 0 until arr.length()) {
            val series = arr.optJSONObject(s) ?: continue
            val events = series.optJSONArray("events") ?: continue
            for (e in 0 until events.length()) {
                val ev = events.optJSONObject(e) ?: continue
                val comps = ev.optJSONArray("competitors") ?: continue
                if (comps.length() < 2) continue
                var away: JSONObject? = null
                var home: JSONObject? = null
                for (c in 0 until comps.length()) {
                    val cObj = comps.optJSONObject(c) ?: continue
                    when (cObj.optString("homeAway")) {
                        "away" -> away = cObj
                        "home" -> home = cObj
                    }
                }
                if (away == null) away = comps.optJSONObject(0)
                if (home == null) home = comps.optJSONObject(1)
                if (away == null || home == null) continue

                val awayTeam = away.optJSONObject("team") ?: JSONObject()
                val homeTeam = home.optJSONObject("team") ?: JSONObject()
                val awayAbbr = awayTeam.optString("abbreviation", "AWY")
                val homeAbbr = homeTeam.optString("abbreviation", "HME")
                val awayScore = away.optString("score", "-").ifBlank { "-" }
                val homeScore = home.optString("score", "-").ifBlank { "-" }
                val winnerAbbr = when {
                    away.optBoolean("winner", false) -> awayAbbr
                    home.optBoolean("winner", false) -> homeAbbr
                    else -> null
                }
                val dateMs = parseIsoMillis(ev.optString("date", ""))
                val dateLabel = if (dateMs > 0L) dateFmt.format(Date(dateMs)) else ev.optString("shortDate", "")
                out.add(
                    HeadToHeadGame(
                        eventId = ev.optString("id", "h2h_${s}_$e"),
                        dateLabel = dateLabel,
                        awayAbbr = awayAbbr,
                        homeAbbr = homeAbbr,
                        awayScore = awayScore,
                        homeScore = homeScore,
                        winnerAbbr = winnerAbbr
                    )
                )
                if (out.size >= 8) return out
            }
        }
        return out
    }

    fun parseSummaryInjuries(arr: JSONArray?, league: SportLeague): List<InjuryEntry> {
        if (arr == null || arr.length() == 0) return emptyList()
        val out = mutableListOf<InjuryEntry>()
        for (i in 0 until arr.length()) {
            val teamGroup = arr.optJSONObject(i) ?: continue
            val teamObj = teamGroup.optJSONObject("team") ?: JSONObject()
            val teamId = teamObj.optString("id", "")
            val teamAbbr = teamObj.optString("abbreviation", "TM")
            val teamColor = teamObj.optString("color").takeIf { it.isNotBlank() }
            val injuries = teamGroup.optJSONArray("injuries") ?: continue
            for (j in 0 until injuries.length()) {
                val inj = injuries.optJSONObject(j) ?: continue
                val athlete = inj.optJSONObject("athlete") ?: continue
                val name = athlete.optString("displayName", athlete.optString("shortName", "")).trim()
                if (name.isBlank()) continue
                val pos = athlete.optJSONObject("position")?.optString("abbreviation", "").orEmpty()
                val rawStatus = inj.optString("status", "")
                    .ifBlank { inj.optJSONObject("type")?.optString("description", "").orEmpty() }
                    .trim()
                val detail = inj.optString("shortComment", "")
                    .ifBlank { inj.optString("longComment", "") }
                    .ifBlank { inj.optJSONObject("details")?.optString("type", "").orEmpty() }
                    .trim()
                val candidates = buildHeadshotCandidates(athlete, league)
                out.add(
                    InjuryEntry(
                        playerName = name,
                        position = pos,
                        status = localizeInjuryStatus(rawStatus),
                        detail = detail,
                        teamId = teamId,
                        teamAbbr = teamAbbr,
                        teamColorHex = teamColor,
                        headshotUrl = candidates.firstOrNull(),
                        headshotUrls = candidates
                    )
                )
                if (out.size >= 24) return out
            }
        }
        return out
    }

    private fun localizeInjuryStatus(raw: String): String = when (raw.lowercase(Locale.US)) {
        "out" -> "缺陣"
        "questionable" -> "出戰成疑"
        "doubtful" -> "極可能缺陣"
        "probable" -> "可能出賽"
        "day-to-day" -> "每日觀察"
        "injured reserve", "ir" -> "傷兵名單"
        "suspended" -> "禁賽"
        else -> raw.ifBlank { "觀察中" }
    }

    fun parseSummaryLineups(
        root: JSONObject,
        awayTeamId: String,
        homeTeamId: String,
        league: SportLeague
    ): Pair<List<LineupPlayer>, List<LineupPlayer>> {
        val away = mutableListOf<LineupPlayer>()
        val home = mutableListOf<LineupPlayer>()

        val rosters = root.optJSONArray("rosters")
        if (rosters != null && rosters.length() > 0) {
            for (i in 0 until rosters.length()) {
                val group = rosters.optJSONObject(i) ?: continue
                val teamObj = group.optJSONObject("team") ?: JSONObject()
                val teamId = teamObj.optString("id", "")
                val teamAbbr = teamObj.optString("abbreviation", "")
                val teamColor = teamObj.optString("color").takeIf { it.isNotBlank() }
                val isHome = group.optString("homeAway") == "home" || (teamId.isNotBlank() && teamId == homeTeamId)
                val target = if (isHome) home else away
                val entries = group.optJSONArray("roster") ?: continue
                for (j in 0 until entries.length()) {
                    val entry = entries.optJSONObject(j) ?: continue
                    val athlete = entry.optJSONObject("athlete") ?: continue
                    val name = athlete.optString("displayName", athlete.optString("shortName", "")).trim()
                    if (name.isBlank()) continue
                    val shortName = athlete.optString("shortName", name).ifBlank { name }
                    val jersey = entry.optString("jersey", "").ifBlank { athlete.optString("jersey", "") }.takeIf { it.isNotBlank() }
                    val pos = entry.optJSONObject("position")?.optString("abbreviation", "")
                        ?.ifBlank { athlete.optJSONObject("position")?.optString("abbreviation", "").orEmpty() }
                        .orEmpty()
                    val isStarter = entry.optBoolean("starter", false)
                    val candidates = buildHeadshotCandidates(athlete, league)
                    target.add(
                        LineupPlayer(
                            playerName = name,
                            shortName = shortName,
                            jerseyNumber = jersey,
                            position = pos,
                            isStarter = isStarter,
                            teamId = teamId,
                            teamAbbr = teamAbbr,
                            teamColorHex = teamColor,
                            headshotUrl = candidates.firstOrNull(),
                            headshotUrls = candidates
                        )
                    )
                }
            }
            if (away.isNotEmpty() || home.isNotEmpty()) {
                return away.sortedByDescending { it.isStarter }.take(18) to
                    home.sortedByDescending { it.isStarter }.take(18)
            }
        }

        // Fallback: derive starting/active roster from boxscore.players
        val bsPlayers = root.optJSONObject("boxscore")?.optJSONArray("players") ?: return emptyList<LineupPlayer>() to emptyList()
        for (i in 0 until bsPlayers.length()) {
            val teamEntry = bsPlayers.optJSONObject(i) ?: continue
            val teamObj = teamEntry.optJSONObject("team") ?: JSONObject()
            val teamId = teamObj.optString("id", "")
            val teamAbbr = teamObj.optString("abbreviation", "")
            val teamColor = teamObj.optString("color").takeIf { it.isNotBlank() }
            val isHome = (teamId.isNotBlank() && teamId == homeTeamId) || (awayTeamId.isNotBlank() && teamId != awayTeamId && i == 1)
            val target = if (isHome) home else away
            val statGroup = teamEntry.optJSONArray("statistics")?.optJSONObject(0) ?: continue
            val athletes = statGroup.optJSONArray("athletes") ?: continue
            for (a in 0 until athletes.length()) {
                val aObj = athletes.optJSONObject(a) ?: continue
                val athlete = aObj.optJSONObject("athlete") ?: continue
                val name = athlete.optString("displayName", athlete.optString("shortName", "")).trim()
                if (name.isBlank()) continue
                val candidates = buildHeadshotCandidates(athlete, league)
                target.add(
                    LineupPlayer(
                        playerName = name,
                        shortName = athlete.optString("shortName", name),
                        jerseyNumber = athlete.optString("jersey", "").takeIf { it.isNotBlank() },
                        position = athlete.optJSONObject("position")?.optString("abbreviation", "").orEmpty(),
                        isStarter = aObj.optBoolean("starter", false),
                        teamId = teamId,
                        teamAbbr = teamAbbr,
                        teamColorHex = teamColor,
                        headshotUrl = candidates.firstOrNull(),
                        headshotUrls = candidates
                    )
                )
            }
        }
        return away.sortedByDescending { it.isStarter }.take(15) to
            home.sortedByDescending { it.isStarter }.take(15)
    }

    fun parsePredictorAndPickcenter(root: JSONObject): MatchPredictorInfo? {
        val predictor = root.optJSONObject("predictor")
        var awayPct = predictor?.optJSONObject("awayTeam")?.optDouble("gameProjection", Double.NaN)
            ?.takeIf { !it.isNaN() }?.toFloat() ?: -1f
        var homePct = predictor?.optJSONObject("homeTeam")?.optDouble("gameProjection", Double.NaN)
            ?.takeIf { !it.isNaN() }?.toFloat() ?: -1f

        // Fallback to last winprobability data point if predictor is absent
        if (awayPct < 0f || homePct < 0f) {
            val wp = root.optJSONArray("winprobability")
            if (wp != null && wp.length() > 0) {
                val last = wp.optJSONObject(wp.length() - 1)
                val homeFrac = last?.optDouble("homeWinPercentage", Double.NaN) ?: Double.NaN
                if (!homeFrac.isNaN()) {
                    homePct = (homeFrac.toFloat() * 100f).coerceIn(0f, 100f)
                    awayPct = (100f - homePct).coerceIn(0f, 100f)
                }
            }
        }

        val pc = root.optJSONArray("pickcenter")?.optJSONObject(0)
        val provider = pc?.optJSONObject("provider")?.optString("name", "")?.takeIf { it.isNotBlank() }
        val spread = pc?.optString("details", "")?.trim()?.takeIf { it.isNotBlank() }
        val ouVal = pc?.optDouble("overUnder", Double.NaN) ?: Double.NaN
        val overUnder = if (!ouVal.isNaN() && ouVal > 0.0) {
            if (ouVal % 1.0 == 0.0) ouVal.toInt().toString() else ouVal.toString()
        } else null
        val awayMl = pc?.optJSONObject("awayTeamOdds")?.optInt("moneyLine", Int.MIN_VALUE)
            ?.takeIf { it != Int.MIN_VALUE }?.let { if (it > 0) "+$it" else "$it" }
        val homeMl = pc?.optJSONObject("homeTeamOdds")?.optInt("moneyLine", Int.MIN_VALUE)
            ?.takeIf { it != Int.MIN_VALUE }?.let { if (it > 0) "+$it" else "$it" }

        if (awayPct < 0f && homePct < 0f && spread == null && overUnder == null) return null
        return MatchPredictorInfo(
            awayWinPct = awayPct.coerceAtLeast(0f),
            homeWinPct = homePct.coerceAtLeast(0f),
            providerName = provider,
            spreadText = spread,
            overUnderText = overUnder,
            awayMoneyline = awayMl,
            homeMoneyline = homeMl
        )
    }

    fun parseShotCoordinates(root: JSONObject, homeTeamId: String): List<ShotCoordinate> {
        val plays = root.optJSONArray("plays") ?: return emptyList()
        val out = mutableListOf<ShotCoordinate>()
        for (i in 0 until plays.length()) {
            val play = plays.optJSONObject(i) ?: continue
            val isShot = play.optBoolean("shootingPlay", false) || play.optBoolean("scoringPlay", false)
            if (!isShot) continue
            val coord = play.optJSONObject("coordinate") ?: continue
            val rawX = coord.optDouble("x", Double.NaN)
            val rawY = coord.optDouble("y", Double.NaN)
            if (rawX.isNaN() || rawY.isNaN()) continue
            // ESPN basketball half-court coordinates are typically x in [0, 50], y in [0, 47]
            if (rawX < -5.0 || rawX > 60.0 || rawY < -5.0 || rawY > 55.0) continue
            val teamId = play.optJSONObject("team")?.optString("id").orEmpty()
            val normX = (rawX.toFloat() / 50f).coerceIn(0f, 1f)
            val normY = (rawY.toFloat() / 47f).coerceIn(0f, 1f)
            out.add(
                ShotCoordinate(
                    x = normX,
                    y = normY,
                    isMade = play.optBoolean("scoringPlay", false),
                    isHomeTeam = teamId.isNotBlank() && teamId == homeTeamId,
                    description = play.optString("text", "")
                )
            )
            if (out.size >= 160) break
        }
        return out
    }

    fun parseLeagueLeaders(json: String, league: SportLeague): List<LeagueLeaderGroup> {
        val root = runCatching { JSONObject(json) }.getOrElse { return emptyList() }
        val rawCats = root.optJSONObject("leaders")?.optJSONArray("categories")
            ?: root.optJSONArray("leaders")
            ?: root.optJSONArray("categories")
            ?: return emptyList()

        val groups = mutableListOf<LeagueLeaderGroup>()
        for (i in 0 until rawCats.length()) {
            val cat = rawCats.optJSONObject(i) ?: continue
            val catName = cat.optString("displayName", cat.optString("name", "")).trim()
            val leaders = cat.optJSONArray("leaders") ?: continue
            val entries = mutableListOf<LeagueLeaderEntry>()
            for (j in 0 until leaders.length()) {
                val item = leaders.optJSONObject(j) ?: continue
                val athlete = item.optJSONObject("athlete") ?: continue
                val name = athlete.optString("displayName", athlete.optString("shortName", "")).trim()
                if (name.isBlank()) continue
                val team = item.optJSONObject("team") ?: athlete.optJSONObject("team") ?: JSONObject()
                val teamLogo = normalizeHttps(
                    team.optString("logo").ifBlank {
                        team.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty()
                    }
                )
                val candidates = buildHeadshotCandidates(athlete, league)
                entries.add(
                    LeagueLeaderEntry(
                        rank = j + 1,
                        playerName = name,
                        position = athlete.optJSONObject("position")?.optString("abbreviation", "").orEmpty(),
                        teamAbbr = team.optString("abbreviation", ""),
                        teamLogoUrl = teamLogo,
                        teamColorHex = team.optString("color").takeIf { it.isNotBlank() },
                        displayValue = item.optString("displayValue", item.optString("value", "")),
                        headshotUrl = candidates.firstOrNull(),
                        headshotUrls = candidates,
                        jerseyNumber = athlete.optString("jersey", "").takeIf { it.isNotBlank() }
                    )
                )
                if (entries.size >= 5) break
            }
            if (entries.isNotEmpty() && catName.isNotBlank()) {
                groups.add(LeagueLeaderGroup(categoryName = catName, entries = entries))
            }
            if (groups.size >= 8) break
        }
        return groups
    }

    fun parseLeagueRankings(json: String): List<TeamRankingEntry> {
        val root = runCatching { JSONObject(json) }.getOrElse { return emptyList() }
        val rankings = root.optJSONArray("rankings") ?: return emptyList()
        if (rankings.length() == 0) return emptyList()
        val chosen = rankings.optJSONObject(0) ?: return emptyList()
        val ranks = chosen.optJSONArray("ranks") ?: return emptyList()
        val out = mutableListOf<TeamRankingEntry>()
        for (i in 0 until ranks.length()) {
            val item = ranks.optJSONObject(i) ?: continue
            val team = item.optJSONObject("team") ?: continue
            val logo = normalizeHttps(
                team.optString("logo").ifBlank {
                    team.optJSONArray("logos")?.optJSONObject(0)?.optString("href").orEmpty()
                }
            )
            val current = item.optInt("current", i + 1)
            val prev = item.optInt("previous", current)
            out.add(
                TeamRankingEntry(
                    rank = current,
                    previousRank = prev,
                    teamId = team.optString("id", "$i"),
                    teamName = team.optString("nickname", team.optString("location", team.optString("name", "Team"))),
                    teamAbbr = team.optString("abbreviation", "TM"),
                    logoUrl = logo,
                    record = item.optString("recordSummary", ""),
                    points = item.optInt("points", 0).let { if (it > 0) "$it pts" else "" }
                )
            )
            if (out.size >= 25) break
        }
        return out
    }

    fun parseTeamRoster(
        json: String,
        league: SportLeague,
        teamId: String,
        teamAbbr: String,
        teamColorHex: String?
    ): List<LineupPlayer> {
        val root = runCatching { JSONObject(json) }.getOrElse { return emptyList() }
        val teamObj = root.optJSONObject("team") ?: root
        val athletesArr = teamObj.optJSONArray("athletes") ?: return emptyList()
        val out = mutableListOf<LineupPlayer>()
        for (i in 0 until athletesArr.length()) {
            val node = athletesArr.optJSONObject(i) ?: continue
            val nested = node.optJSONArray("items")
            if (nested != null) {
                for (j in 0 until nested.length()) {
                    parseSingleRosterAthlete(nested.optJSONObject(j), league, teamId, teamAbbr, teamColorHex)?.let { out.add(it) }
                }
            } else {
                parseSingleRosterAthlete(node, league, teamId, teamAbbr, teamColorHex)?.let { out.add(it) }
            }
            if (out.size >= 30) break
        }
        return out
    }

    private fun parseSingleRosterAthlete(
        athlete: JSONObject?,
        league: SportLeague,
        teamId: String,
        teamAbbr: String,
        teamColorHex: String?
    ): LineupPlayer? {
        if (athlete == null) return null
        val name = athlete.optString("displayName", athlete.optString("fullName", athlete.optString("shortName", ""))).trim()
        if (name.isBlank()) return null
        val candidates = buildHeadshotCandidates(athlete, league)
        return LineupPlayer(
            playerName = name,
            shortName = athlete.optString("shortName", name),
            jerseyNumber = athlete.optString("jersey", "").takeIf { it.isNotBlank() },
            position = athlete.optJSONObject("position")?.optString("abbreviation", "").orEmpty(),
            isStarter = false,
            teamId = teamId,
            teamAbbr = teamAbbr,
            teamColorHex = teamColorHex,
            headshotUrl = candidates.firstOrNull(),
            headshotUrls = candidates
        )
    }

    fun parseTeamInjuries(
        json: String,
        league: SportLeague,
        teamId: String,
        teamAbbr: String,
        teamColorHex: String?
    ): List<InjuryEntry> {
        val root = runCatching { JSONObject(json) }.getOrElse { return emptyList() }
        val items = root.optJSONArray("injuries") ?: root.optJSONArray("items") ?: return emptyList()
        val out = mutableListOf<InjuryEntry>()
        for (i in 0 until items.length()) {
            val inj = items.optJSONObject(i) ?: continue
            val athlete = inj.optJSONObject("athlete") ?: JSONObject()
            val name = athlete.optString("displayName", athlete.optString("shortName", inj.optString("displayName", ""))).trim()
            if (name.isBlank()) continue
            val status = inj.optString("status", inj.optJSONObject("type")?.optString("description", "").orEmpty())
            val detail = inj.optString("shortComment", inj.optString("longComment", "")).trim()
            val candidates = buildHeadshotCandidates(athlete, league)
            out.add(
                InjuryEntry(
                    playerName = name,
                    position = athlete.optJSONObject("position")?.optString("abbreviation", "").orEmpty(),
                    status = localizeInjuryStatus(status),
                    detail = detail,
                    teamId = teamId,
                    teamAbbr = teamAbbr,
                    teamColorHex = teamColorHex,
                    headshotUrl = candidates.firstOrNull(),
                    headshotUrls = candidates
                )
            )
            if (out.size >= 15) break
        }
        return out
    }

    fun parseWeatherSummary(root: JSONObject): String? {
        val weather = root.optJSONObject("gameInfo")?.optJSONObject("weather") ?: return null
        val disp = weather.optString("displayValue", "").trim()
        val temp = weather.optInt("temperature", Int.MIN_VALUE)
        val highTemp = weather.optInt("highTemperature", Int.MIN_VALUE)
        val cond = weather.optString("conditionId", "").trim()
        val parts = mutableListOf<String>()
        if (disp.isNotBlank()) parts.add(disp)
        if (temp != Int.MIN_VALUE && !disp.contains("°")) {
            parts.add("${temp}°F")
        } else if (highTemp != Int.MIN_VALUE && temp == Int.MIN_VALUE && !disp.contains("°")) {
            parts.add("${highTemp}°F")
        }
        if (parts.isEmpty() && cond.isNotBlank()) parts.add(cond)
        return parts.joinToString(" · ").takeIf { it.isNotBlank() }
    }

    fun parseDriveInfo(root: JSONObject): DriveInfo? {
        val drives = root.optJSONObject("drives") ?: return null
        val current = drives.optJSONObject("current") ?: return null
        val teamObj = current.optJSONObject("team")
        val teamAbbr = teamObj?.optString("abbreviation", "").orEmpty().ifBlank { return null }
        val teamColor = teamObj?.optString("color")?.takeIf { it.isNotBlank() }
        val desc = current.optString("description", "").trim()
        val playsCount = current.optInt("offensivePlays", current.optJSONArray("plays")?.length() ?: 0)
        val yards = current.optInt("yards", 0)
        val timeElapsed = current.optJSONObject("timeElapsed")?.optString("displayValue", "").orEmpty()

        val situation = root.optJSONObject("situation")
            ?: root.optJSONObject("header")?.optJSONArray("competitions")?.optJSONObject(0)?.optJSONObject("situation")
        val downDistanceText = situation?.optString("shortDownDistanceText")
            ?.takeIf { it.isNotBlank() }
            ?: situation?.optString("downDistanceText")?.takeIf { it.isNotBlank() }

        val yardLine = situation?.optInt("yardLine", -1) ?: -1
        val endYard = current.optJSONObject("end")?.optInt("yardLine", -1) ?: -1
        val activeYard = when {
            yardLine in 0..100 -> yardLine
            endYard in 0..100 -> endYard
            else -> 50
        }
        val pct = (activeYard.toFloat() / 100f).coerceIn(0.03f, 0.97f)
        if (desc.isBlank() && playsCount == 0 && downDistanceText == null) return null
        return DriveInfo(
            teamAbbr = teamAbbr,
            teamColorHex = teamColor,
            description = desc.ifBlank { "$playsCount 檔推進 $yards 碼" },
            playsCount = playsCount,
            yards = yards,
            timeElapsed = timeElapsed,
            yardLinePct = pct,
            downDistanceText = downDistanceText
        )
    }
}
