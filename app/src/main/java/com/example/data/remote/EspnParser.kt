package com.example.data.remote

import com.example.data.model.GameLeader
import com.example.data.model.HighlightVideo
import com.example.data.model.MatchDetail
import com.example.data.model.MatchItem
import com.example.data.model.MatchStatus
import com.example.data.model.NewsArticle
import com.example.data.model.PlayEvent
import com.example.data.model.PlayerBoxScoreGroup
import com.example.data.model.PlayerStatLine
import com.example.data.model.RecentFormGame
import com.example.data.model.SportCategory
import com.example.data.model.SportLeague
import com.example.data.model.StandingGroup
import com.example.data.model.StandingRow
import com.example.data.model.TeamInfo
import com.example.data.model.TeamScheduleGame
import com.example.data.model.TeamScheduleInfo
import com.example.data.model.TeamStatRow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object EspnParser {

    private val isoFormats = listOf(
        "yyyy-MM-dd'T'HH:mm'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mmXXX"
    )

    private val isoFormatters: ThreadLocal<List<SimpleDateFormat>> = object : ThreadLocal<List<SimpleDateFormat>>() {
        override fun initialValue(): List<SimpleDateFormat> = isoFormats.map { pattern ->
            SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
        }
    }

    private val localTimeFormatter: ThreadLocal<SimpleDateFormat> = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    }

    private val localDateTimeFormatter: ThreadLocal<SimpleDateFormat> = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("M/d HH:mm", Locale.getDefault())
    }

    private val leadingNumberRegex = Regex("""^-?\d+(\.\d+)?""")

    private fun parseIsoToMillis(iso: String): Long {
        if (iso.isBlank()) return 0L
        val formatters = isoFormatters.get() ?: return 0L
        for (sdf in formatters) {
            try {
                sdf.parse(iso)?.time?.let { return it }
            } catch (_: Exception) {
            }
        }
        return 0L
    }

    private fun localizeRelativeTime(iso: String): String {
        val millis = parseIsoToMillis(iso)
        if (millis <= 0L) return "近期"
        val diffMin = ((System.currentTimeMillis() - millis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 2 -> "剛剛"
            diffMin < 60 -> "$diffMin 分鐘前"
            diffMin < 1440 -> "${diffMin / 60} 小時前"
            else -> "${diffMin / 1440} 天前"
        }
    }

    fun formatKickoffLocal(millis: Long): String {
        if (millis <= 0L) return "--:--"
        val nowCal = java.util.Calendar.getInstance()
        val matchCal = java.util.Calendar.getInstance().apply { timeInMillis = millis }
        val sameDay = nowCal.get(java.util.Calendar.YEAR) == matchCal.get(java.util.Calendar.YEAR) &&
            nowCal.get(java.util.Calendar.DAY_OF_YEAR) == matchCal.get(java.util.Calendar.DAY_OF_YEAR)
        val formatter = if (sameDay) localTimeFormatter.get() else localDateTimeFormatter.get()
        return formatter?.format(millis) ?: "--:--"
    }

    fun parseScoreboard(json: String, league: SportLeague): List<MatchItem> = runCatching {
        val root = JSONObject(json)
        val events = root.optJSONArray("events") ?: return emptyList()
        val result = ArrayList<MatchItem>(events.length())
        for (i in 0 until events.length()) {
            val ev = events.optJSONObject(i) ?: continue
            when (league.category) {
                SportCategory.TENNIS -> {
                    result.addAll(parseTennisTournament(ev, league))
                }
                SportCategory.MMA -> {
                    result.addAll(parseMmaEvent(ev, league))
                }
                SportCategory.RACING -> {
                    parseF1Event(ev, league)?.let(result::add)
                }
                SportCategory.GOLF -> {
                    parseGolfEvent(ev, league)?.let(result::add)
                }
                else -> {
                    parseEventToMatch(ev, league)?.let(result::add)
                }
            }
        }
        result
    }.getOrDefault(emptyList())

    private fun parseTennisTournament(ev: JSONObject, league: SportLeague): List<MatchItem> {
        val tournamentName = ev.optString("shortName", ev.optString("name", league.displayName))
        val matches = mutableListOf<MatchItem>()

        val groupings = ev.optJSONArray("groupings")
        val compLists = mutableListOf<JSONArray>()
        if (groupings != null && groupings.length() > 0) {
            for (g in 0 until groupings.length()) {
                groupings.optJSONObject(g)?.optJSONArray("competitions")?.let(compLists::add)
            }
        } else {
            ev.optJSONArray("competitions")?.let(compLists::add)
        }

        val officialUrl = extractOfficialUrl(ev)
        for (compArr in compLists) {
            for (c in 0 until compArr.length()) {
                if (matches.size >= 10) return matches
                val comp = compArr.optJSONObject(c) ?: continue
                val competitors = comp.optJSONArray("competitors") ?: continue
                if (competitors.length() < 2) continue

                val p1 = competitors.optJSONObject(0) ?: continue
                val p2 = competitors.optJSONObject(1) ?: continue
                val compId = comp.optString("id").ifBlank { "${ev.optString("id")}_$c" }
                val dateIso = comp.optString("date", ev.optString("date", ""))
                val startMillis = parseIsoToMillis(dateIso)

                val statusObj = comp.optJSONObject("status") ?: ev.optJSONObject("status")
                val typeObj = statusObj?.optJSONObject("type")
                val state = typeObj?.optString("state", "pre") ?: "pre"
                val status = when (state) {
                    "in" -> MatchStatus.LIVE
                    "post" -> MatchStatus.FINAL
                    else -> MatchStatus.UPCOMING
                }
                val period = statusObj?.optInt("period", 0) ?: 0
                val rawDetail = typeObj?.optString("shortDetail", "").orEmpty()
                val localizedDetail = localizeStatusDetail(status, rawDetail, "", period, league, startMillis)

                val awayInfo = parseIndividualCompetitor(p1, status, fallbackPrefix = "P1", isTennis = true, league = league)
                val homeInfo = parseIndividualCompetitor(p2, status, fallbackPrefix = "P2", isTennis = true, league = league)
                val venue = comp.optJSONObject("venue")?.optString("fullName", tournamentName) ?: tournamentName
                val roundName = comp.optJSONObject("round")?.optString("displayName")?.takeIf { it.isNotBlank() }
                    ?: comp.optJSONObject("type")?.optString("text")?.takeIf { it.isNotBlank() }

                matches.add(
                    MatchItem(
                        id = "${league.id}_$compId",
                        league = league,
                        name = "${awayInfo.shortName} vs ${homeInfo.shortName}",
                        shortName = tournamentName,
                        status = status,
                        statusDetail = localizedDetail,
                        clock = "",
                        period = period,
                        startTimeIso = dateIso,
                        startTimeMillis = startMillis,
                        homeTeam = homeInfo,
                        awayTeam = awayInfo,
                        venue = venue,
                        broadcasts = extractBroadcasts(comp),
                        officialUrl = officialUrl,
                        seriesOrRound = roundName,
                        oddsDisplay = extractOddsDisplay(comp)
                    )
                )
            }
        }
        return matches
    }

    private fun parseMmaEvent(ev: JSONObject, league: SportLeague): List<MatchItem> {
        val eventName = ev.optString("shortName", ev.optString("name", league.displayName))
        val comps = ev.optJSONArray("competitions") ?: return emptyList()
        val officialUrl = extractOfficialUrl(ev)
        val matches = mutableListOf<MatchItem>()

        // Iterate from end so Main Event / Co-Main come first in ESPN payloads
        for (i in comps.length() - 1 downTo 0) {
            if (matches.size >= 8) break
            val comp = comps.optJSONObject(i) ?: continue
            val competitors = comp.optJSONArray("competitors") ?: continue
            if (competitors.length() < 2) continue

            val f1 = competitors.optJSONObject(0) ?: continue
            val f2 = competitors.optJSONObject(1) ?: continue
            val compId = comp.optString("id").ifBlank { "${ev.optString("id")}_$i" }
            val dateIso = comp.optString("date", ev.optString("date", ""))
            val startMillis = parseIsoToMillis(dateIso)

            val statusObj = comp.optJSONObject("status") ?: ev.optJSONObject("status")
            val typeObj = statusObj?.optJSONObject("type")
            val state = typeObj?.optString("state", "pre") ?: "pre"
            val status = when (state) {
                "in" -> MatchStatus.LIVE
                "post" -> MatchStatus.FINAL
                else -> MatchStatus.UPCOMING
            }
            val period = statusObj?.optInt("period", 0) ?: 0
            val clock = statusObj?.optString("displayClock", "").orEmpty()
            val rawDetail = typeObj?.optString("shortDetail", "").orEmpty()
            val localizedDetail = localizeStatusDetail(status, rawDetail, clock, period, league, startMillis)

            val awayInfo = parseIndividualCompetitor(f1, status, fallbackPrefix = "F1", isTennis = false, league = league)
            val homeInfo = parseIndividualCompetitor(f2, status, fallbackPrefix = "F2", isTennis = false, league = league)
            val cardSegment = comp.optJSONObject("type")?.optString("abbreviation")?.takeIf { it.isNotBlank() }

            matches.add(
                MatchItem(
                    id = "${league.id}_$compId",
                    league = league,
                    name = "${awayInfo.shortName} vs ${homeInfo.shortName}",
                    shortName = eventName,
                    status = status,
                    statusDetail = localizedDetail,
                    clock = clock,
                    period = period,
                    startTimeIso = dateIso,
                    startTimeMillis = startMillis,
                    homeTeam = homeInfo,
                    awayTeam = awayInfo,
                    venue = comp.optJSONObject("venue")?.optString("fullName", eventName) ?: eventName,
                    broadcasts = extractBroadcasts(comp),
                    officialUrl = officialUrl,
                    seriesOrRound = cardSegment,
                    oddsDisplay = extractOddsDisplay(comp)
                )
            )
        }
        return matches
    }

    private fun parseF1Event(ev: JSONObject, league: SportLeague): MatchItem? {
        val id = ev.optString("id").takeIf { it.isNotBlank() } ?: return null
        val gpName = ev.optString("shortName", ev.optString("name", "F1 大獎賽"))
        val comps = ev.optJSONArray("competitions") ?: return null
        if (comps.length() == 0) return null

        // Prefer the main Race session (typically last competition), or first available
        val comp = comps.optJSONObject(comps.length() - 1) ?: comps.optJSONObject(0) ?: return null
        val competitors = comp.optJSONArray("competitors") ?: return null
        if (competitors.length() < 2) return null

        val sortedDrivers = (0 until competitors.length())
            .mapNotNull { competitors.optJSONObject(it) }
            .sortedBy { obj -> obj.optInt("order", Int.MAX_VALUE).takeIf { it > 0 } ?: Int.MAX_VALUE }
        if (sortedDrivers.size < 2) return null
        val d1 = sortedDrivers[0]
        val d2 = sortedDrivers[1]
        val dateIso = comp.optString("date", ev.optString("date", ""))
        val startMillis = parseIsoToMillis(dateIso)

        val statusObj = comp.optJSONObject("status") ?: ev.optJSONObject("status")
        val typeObj = statusObj?.optJSONObject("type")
        val state = typeObj?.optString("state", "pre") ?: "pre"
        val status = when (state) {
            "in" -> MatchStatus.LIVE
            "post" -> MatchStatus.FINAL
            else -> MatchStatus.UPCOMING
        }
        val period = statusObj?.optInt("period", 0) ?: 0
        val rawDetail = typeObj?.optString("shortDetail", "").orEmpty()
        val localizedDetail = localizeStatusDetail(status, rawDetail, "", period, league, startMillis)

        val p1 = parseIndividualCompetitor(d1, status, fallbackPrefix = "P1", isTennis = false, positionLabel = if (status != MatchStatus.UPCOMING) "P1" else "-", league = league)
        val p2 = parseIndividualCompetitor(d2, status, fallbackPrefix = "P2", isTennis = false, positionLabel = if (status != MatchStatus.UPCOMING) "P2" else "-", league = league)
        val circuit = ev.optJSONObject("circuit")?.optString("fullName").orEmpty().ifBlank { gpName }

        return MatchItem(
            id = "${league.id}_$id",
            league = league,
            name = gpName,
            shortName = gpName,
            status = status,
            statusDetail = localizedDetail,
            clock = "",
            period = period,
            startTimeIso = dateIso,
            startTimeMillis = startMillis,
            homeTeam = p1,
            awayTeam = p2,
            venue = circuit,
            broadcasts = emptyList(),
            officialUrl = extractOfficialUrl(ev)
        )
    }

    private fun parseGolfEvent(ev: JSONObject, league: SportLeague): MatchItem? {
        val id = ev.optString("id").takeIf { it.isNotBlank() } ?: return null
        val tourName = ev.optString("shortName", ev.optString("name", league.displayName))
        val comps = ev.optJSONArray("competitions") ?: return null
        if (comps.length() == 0) return null

        val comp = comps.optJSONObject(0) ?: return null
        val competitors = comp.optJSONArray("competitors") ?: return null
        if (competitors.length() < 2) return null

        val sortedGolfers = (0 until competitors.length())
            .mapNotNull { competitors.optJSONObject(it) }
            .sortedBy { obj -> obj.optInt("order", Int.MAX_VALUE).takeIf { it > 0 } ?: Int.MAX_VALUE }
        if (sortedGolfers.size < 2) return null

        val dateIso = comp.optString("date", ev.optString("date", ""))
        val startMillis = parseIsoToMillis(dateIso)
        val statusObj = comp.optJSONObject("status") ?: ev.optJSONObject("status")
        val typeObj = statusObj?.optJSONObject("type")
        val state = typeObj?.optString("state", "pre") ?: "pre"
        val status = when (state) {
            "in" -> MatchStatus.LIVE
            "post" -> MatchStatus.FINAL
            else -> MatchStatus.UPCOMING
        }
        val period = statusObj?.optInt("period", 0) ?: 0
        val rawDetail = typeObj?.optString("shortDetail", "").orEmpty()
        val localizedDetail = localizeStatusDetail(status, rawDetail, "", period, league, startMillis)

        fun golferInfo(obj: JSONObject, fallback: String, rankFallback: String): TeamInfo {
            val athlete = obj.optJSONObject("athlete") ?: JSONObject()
            val displayName = athlete.optString("displayName", fallback)
            val shortName = athlete.optString("shortName", displayName)
            val abbr = shortName.split(" ").lastOrNull()?.take(3)?.uppercase(Locale.US) ?: fallback
            val athleteId = athlete.optString("id", fallback)
            val flag = athlete.optJSONObject("flag")?.optString("href")?.takeIf { it.startsWith("https://") }
            val headshot = extractHeadshotUrl(athlete, league)
            val scoreVal = obj.optString("score", "").ifBlank {
                obj.optJSONObject("score")?.optString("displayValue", "").orEmpty()
            }.ifBlank { if (status == MatchStatus.UPCOMING) "-" else "E" }
            val posText = obj.optJSONObject("status")?.optJSONObject("position")?.optString("displayName")
                ?.takeIf { it.isNotBlank() } ?: rankFallback
            val record = if (status != MatchStatus.UPCOMING) "第 $posText 名" else ""
            val scoreNumeric = when (scoreVal) {
                "E", "0" -> 0
                else -> -(scoreVal.toIntOrNull() ?: 0) // Lower golf score ranks higher
            }
            return TeamInfo(
                id = athleteId,
                name = displayName,
                shortName = shortName,
                abbreviation = abbr,
                logoUrl = headshot ?: flag,
                fallbackLogoUrl = if (headshot != null) flag else null,
                colorHex = null,
                record = record,
                score = scoreNumeric,
                scoreText = scoreVal,
                isWinner = obj.optBoolean("winner", false)
            )
        }

        val g1 = golferInfo(sortedGolfers[0], "P1", "1")
        val g2 = golferInfo(sortedGolfers[1], "P2", "2")
        val venue = comp.optJSONObject("venue")?.optString("fullName").orEmpty().ifBlank { tourName }

        return MatchItem(
            id = "${league.id}_$id",
            league = league,
            name = tourName,
            shortName = tourName,
            status = status,
            statusDetail = localizedDetail,
            clock = "",
            period = period,
            startTimeIso = dateIso,
            startTimeMillis = startMillis,
            homeTeam = g1,
            awayTeam = g2,
            venue = venue,
            broadcasts = emptyList(),
            officialUrl = extractOfficialUrl(ev)
        )
    }

    private fun parseIndividualCompetitor(
        obj: JSONObject,
        status: MatchStatus,
        fallbackPrefix: String,
        isTennis: Boolean,
        positionLabel: String? = null,
        league: SportLeague? = null
    ): TeamInfo {
        val athlete = obj.optJSONObject("athlete") ?: obj.optJSONObject("team") ?: JSONObject()
        val displayName = athlete.optString("displayName", athlete.optString("fullName", fallbackPrefix))
        val shortName = athlete.optString("shortName", displayName)
        val abbr = athlete.optString("abbreviation").ifBlank {
            shortName.split(" ").lastOrNull()?.take(3)?.uppercase(Locale.US) ?: fallbackPrefix
        }
        val flag = athlete.optJSONObject("flag")?.optString("href")?.takeIf { it.startsWith("https://") }
        val headshot = extractHeadshotUrl(athlete, league)
        val teamLogo = athlete.optString("logo").takeIf { it.startsWith("https://") }
        val logo = headshot ?: flag ?: teamLogo
        val fallbackLogo = when {
            headshot != null && flag != null -> flag
            headshot != null && teamLogo != null -> teamLogo
            else -> null
        }

        val lines = mutableListOf<String>()
        var setsWon = 0
        obj.optJSONArray("linescores")?.let { arr ->
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val valStr = item.optString("displayValue")
                    .ifBlank { item.optDouble("value", Double.NaN).takeIf { !it.isNaN() }?.toInt()?.toString().orEmpty() }
                if (valStr.isNotBlank()) lines.add(valStr)
                if (isTennis && item.optBoolean("winner", false)) setsWon++
            }
        }

        val isWinner = obj.optBoolean("winner", false)
        val scoreText = when {
            positionLabel != null -> positionLabel
            status == MatchStatus.UPCOMING -> "-"
            isTennis && lines.isNotEmpty() -> setsWon.toString()
            isWinner -> "W"
            status == MatchStatus.FINAL -> "L"
            else -> obj.optString("score", "0").ifBlank { "0" }
        }
        val scoreInt = when {
            positionLabel == "P1" -> 2
            positionLabel == "P2" -> 1
            isTennis -> setsWon
            isWinner -> 1
            else -> scoreText.toIntOrNull() ?: 0
        }
        val record = obj.optJSONArray("records")?.optJSONObject(0)?.optString("summary", "").orEmpty()

        return TeamInfo(
            id = athlete.optString("id", fallbackPrefix),
            name = displayName,
            shortName = shortName,
            abbreviation = abbr,
            logoUrl = logo,
            fallbackLogoUrl = fallbackLogo,
            colorHex = null,
            record = record,
            score = scoreInt,
            scoreText = scoreText,
            isWinner = isWinner,
            linescores = lines
        )
    }

    private fun extractHeadshotUrl(athlete: JSONObject, league: SportLeague?): String? =
        EspnExtrasParser.buildHeadshotCandidates(athlete, league).firstOrNull()

    private fun extractHeadshotUrlLegacy(athlete: JSONObject, league: SportLeague?): String? {
        val objHref = athlete.optJSONObject("headshot")?.optString("href")
            ?.takeIf { it.startsWith("https://") }
        if (objHref != null) return objHref

        val rawStr = athlete.opt("headshot") as? String
        if (!rawStr.isNullOrBlank() && rawStr.startsWith("https://")) return rawStr

        val images = athlete.optJSONArray("images")
        if (images != null) {
            for (i in 0 until images.length()) {
                val href = images.optJSONObject(i)?.optString("href")?.takeIf { it.startsWith("https://") }
                if (href != null) return href
            }
        }

        val athleteId = athlete.optString("id").trim()
        if (athleteId.isNotEmpty() && athleteId.all { it.isDigit() } && league != null) {
            val bucket = when (league) {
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
            if (bucket != null) {
                return "https://a.espncdn.com/i/headshots/$bucket/players/full/$athleteId.png"
            }
        }
        return null
    }

    private fun extractOfficialUrl(ev: JSONObject): String? {
        ev.optJSONArray("links")?.let { links ->
            for (l in 0 until links.length()) {
                val href = links.optJSONObject(l)?.optString("href").orEmpty()
                if (href.startsWith("https://")) return href
            }
        }
        return null
    }

    private fun parseEventToMatch(ev: JSONObject, league: SportLeague): MatchItem? {
        val id = ev.optString("id").takeIf { it.isNotBlank() } ?: return null
        val name = ev.optString("name", "")
        val shortName = ev.optString("shortName", name)
        val dateIso = ev.optString("date", "")
        val startMillis = parseIsoToMillis(dateIso)

        val comps = ev.optJSONArray("competitions") ?: return null
        val comp = comps.optJSONObject(0) ?: return null
        val competitors = comp.optJSONArray("competitors") ?: return null

        var homeJson: JSONObject? = null
        var awayJson: JSONObject? = null
        for (j in 0 until competitors.length()) {
            val c = competitors.optJSONObject(j) ?: continue
            when (c.optString("homeAway")) {
                "home" -> homeJson = c
                "away" -> awayJson = c
            }
        }
        // Fallback for neutral-site or non-standard events missing homeAway tags
        if ((homeJson == null || awayJson == null) && competitors.length() >= 2) {
            awayJson = awayJson ?: competitors.optJSONObject(0)
            homeJson = homeJson ?: competitors.optJSONObject(1)
            if (awayJson === homeJson && competitors.length() >= 2) {
                homeJson = competitors.optJSONObject(1)
            }
        }
        if (homeJson == null || awayJson == null) return null

        val statusObj = comp.optJSONObject("status") ?: ev.optJSONObject("status")
        val typeObj = statusObj?.optJSONObject("type")
        val state = typeObj?.optString("state", "pre") ?: "pre"
        val status = when (state) {
            "in" -> MatchStatus.LIVE
            "post" -> MatchStatus.FINAL
            else -> MatchStatus.UPCOMING
        }
        val period = statusObj?.optInt("period", 0) ?: 0
        val displayClock = statusObj?.optString("displayClock", "").orEmpty()
        val rawDetail = typeObj?.optString("shortDetail", "").orEmpty()
        val localizedDetail = localizeStatusDetail(status, rawDetail, displayClock, period, league, startMillis)

        val broadcasts = extractBroadcasts(comp)
        val venue = comp.optJSONObject("venue")?.optString("fullName", "").orEmpty()
        val officialUrl = extractOfficialUrl(ev)

        val headline = comp.optJSONArray("notes")
            ?.optJSONObject(0)
            ?.optString("headline")
            ?.takeIf { it.isNotBlank() }

        val hasHighlights = (comp.optJSONArray("highlights")?.length() ?: 0) > 0 ||
            (ev.optJSONArray("videos")?.length() ?: 0) > 0

        val situationText = if (status == MatchStatus.LIVE) extractSituationText(comp, league) else null
        val seriesOrRound = comp.optJSONObject("series")?.optString("summary")?.takeIf { it.isNotBlank() }
            ?: comp.optJSONObject("round")?.optString("displayName")?.takeIf { it.isNotBlank() }
            ?: ev.optJSONObject("week")?.optString("text")?.takeIf { it.isNotBlank() }
        val oddsDisplay = extractOddsDisplay(comp)
        val leaderSnippet = if (status != MatchStatus.UPCOMING) {
            extractScoreboardLeaderSnippet(comp, homeJson, awayJson)
        } else null

        return MatchItem(
            id = "${league.id}_$id",
            league = league,
            name = name,
            shortName = shortName,
            status = status,
            statusDetail = localizedDetail,
            clock = displayClock,
            period = period,
            startTimeIso = dateIso,
            startTimeMillis = startMillis,
            homeTeam = parseCompetitor(homeJson, status),
            awayTeam = parseCompetitor(awayJson, status),
            venue = venue,
            broadcasts = broadcasts,
            officialUrl = officialUrl,
            headline = headline,
            hasHighlights = hasHighlights,
            situationText = situationText,
            seriesOrRound = seriesOrRound,
            oddsDisplay = oddsDisplay,
            leaderSnippet = leaderSnippet
        )
    }

    private fun extractBroadcasts(comp: JSONObject): List<String> {
        val broadcasts = mutableListOf<String>()
        comp.optJSONArray("broadcasts")?.let { arr ->
            for (b in 0 until arr.length()) {
                val names = arr.optJSONObject(b)?.optJSONArray("names") ?: continue
                for (n in 0 until names.length()) {
                    val label = names.optString(n).trim()
                    if (label.isNotEmpty() && label !in broadcasts) broadcasts.add(label)
                }
            }
        }
        comp.optJSONArray("geoBroadcasts")?.let { arr ->
            for (b in 0 until arr.length()) {
                val label = arr.optJSONObject(b)?.optJSONObject("media")?.optString("shortName")?.trim().orEmpty()
                if (label.isNotEmpty() && label !in broadcasts) broadcasts.add(label)
            }
        }
        return broadcasts.take(3)
    }

    private fun extractOddsDisplay(comp: JSONObject): String? {
        val odd = comp.optJSONArray("odds")?.optJSONObject(0) ?: return null
        val details = odd.optString("details", "").trim()
        val overUnder = odd.optDouble("overUnder", Double.NaN)
        val ouPart = if (!overUnder.isNaN() && overUnder > 0.0) {
            val formatted = if (overUnder % 1.0 == 0.0) overUnder.toInt().toString() else overUnder.toString()
            "O/U $formatted"
        } else ""
        return listOf(details, ouPart).filter { it.isNotBlank() }.joinToString(" · ").takeIf { it.isNotBlank() }
    }

    private fun extractSituationText(comp: JSONObject, league: SportLeague): String? {
        val sit = comp.optJSONObject("situation") ?: return null
        val downDist = sit.optString("shortDownDistanceText").ifBlank { sit.optString("downDistanceText") }.trim()
        val possText = sit.optString("possessionText").trim()
        if (downDist.isNotBlank()) {
            return listOf(downDist, possText).filter { it.isNotBlank() }.joinToString(" · ")
        }
        if (league.category == SportCategory.BASEBALL) {
            val balls = sit.optInt("balls", -1)
            val strikes = sit.optInt("strikes", -1)
            val outs = sit.optInt("outs", -1)
            if (balls >= 0 && strikes >= 0 && outs >= 0) {
                val bases = buildString {
                    if (sit.optBoolean("onFirst", false)) append("1")
                    if (sit.optBoolean("onSecond", false)) append("2")
                    if (sit.optBoolean("onThird", false)) append("3")
                }
                val baseLabel = if (bases.isNotEmpty()) " · ${bases}壘" else ""
                return "$balls-$strikes · $outs 出局$baseLabel"
            }
        }
        val lastPlay = sit.optJSONObject("lastPlay")?.optString("text")?.trim().orEmpty()
        return lastPlay.takeIf { it.isNotBlank() }?.let {
            if (it.length > 64) it.take(61) + "…" else it
        }
    }

    private fun extractScoreboardLeaderSnippet(
        comp: JSONObject,
        homeJson: JSONObject,
        awayJson: JSONObject
    ): String? {
        val snippets = mutableListOf<String>()
        fun collectFrom(arr: JSONArray?) {
            if (arr == null) return
            for (i in 0 until arr.length()) {
                val cat = arr.optJSONObject(i) ?: continue
                val leader = cat.optJSONArray("leaders")?.optJSONObject(0) ?: continue
                val athlete = leader.optJSONObject("athlete") ?: continue
                val name = athlete.optString("shortName").ifBlank { athlete.optString("displayName") }.trim()
                val disp = leader.optString("displayValue").trim()
                if (name.isNotBlank() && disp.isNotBlank()) {
                    val catShort = cat.optString("shortDisplayName", "").trim()
                    val valueStr = if (catShort.isNotBlank() && !disp.contains(catShort, ignoreCase = true) && disp.length <= 6) {
                        "$disp $catShort"
                    } else {
                        disp
                    }
                    val entry = "$name $valueStr"
                    if (entry !in snippets) snippets.add(entry)
                    if (snippets.size >= 2) return
                }
            }
        }
        collectFrom(awayJson.optJSONArray("leaders"))
        collectFrom(homeJson.optJSONArray("leaders"))
        if (snippets.isEmpty()) {
            val compLeaders = comp.optJSONArray("leaders")
            if (compLeaders != null) {
                for (i in 0 until compLeaders.length()) {
                    collectFrom(compLeaders.optJSONObject(i)?.optJSONArray("leaders"))
                    if (snippets.size >= 2) break
                }
            }
        }
        return snippets.take(2).joinToString(" · ").takeIf { it.isNotBlank() }
    }

    private fun localizeStatusDetail(
        status: MatchStatus,
        raw: String,
        clock: String,
        period: Int,
        league: SportLeague,
        startMillis: Long
    ): String {
        val lower = raw.lowercase(Locale.US)
        return when (status) {
            MatchStatus.UPCOMING -> {
                if (startMillis > 0L) formatKickoffLocal(startMillis) else "未開賽"
            }
            MatchStatus.FINAL -> when {
                "ot" in lower -> "加時結束"
                "pen" in lower -> "PK 結束"
                "ft" in lower -> "完場"
                league.category == SportCategory.RACING || league.category == SportCategory.GOLF -> "完賽"
                else -> "已結束"
            }
            MatchStatus.LIVE -> when {
                "halftime" in lower || lower == "ht" -> "中場"
                league.isSoccer -> if (clock.isNotBlank()) "LIVE $clock" else "LIVE"
                league == SportLeague.MLB || league == SportLeague.COLLEGE_BASEBALL -> raw.ifBlank { "第 $period 局" }
                league.category == SportCategory.HOCKEY -> "第 $period 節 ${clock.ifBlank { "" }}".trim()
                league.category == SportCategory.TENNIS -> if (period > 0) "第 $period 盤" else "進行中"
                league.category == SportCategory.VOLLEYBALL -> if (period > 0) "第 $period 局" else "進行中"
                league.category == SportCategory.MMA -> if (period > 0) "R$period ${clock.ifBlank { "" }}".trim() else "進行中"
                league.category == SportCategory.RACING -> if (period > 0) "第 $period 圈" else "進行中"
                league.category == SportCategory.GOLF -> if (period > 0) "第 $period 輪" else "進行中"
                period > 4 -> "OT ${clock.ifBlank { "" }}".trim()
                period > 0 -> "第 $period 節 ${clock.ifBlank { "" }}".trim()
                else -> raw.ifBlank { "LIVE" }
            }
        }
    }

    private fun parseCompetitor(obj: JSONObject, status: MatchStatus): TeamInfo {
        val team = obj.optJSONObject("team") ?: JSONObject()
        val scoreStr = obj.optString("score", "0").ifBlank { "0" }
        val scoreInt = scoreStr.toIntOrNull() ?: 0
        val record = obj.optJSONArray("records")?.optJSONObject(0)?.optString("summary", "").orEmpty()
        val lines = mutableListOf<String>()
        obj.optJSONArray("linescores")?.let { arr ->
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val valStr = item.optString("displayValue")
                    .ifBlank { item.optDouble("value", Double.NaN).takeIf { !it.isNaN() }?.toInt()?.toString().orEmpty() }
                if (valStr.isNotBlank()) lines.add(valStr)
            }
        }
        val logo = team.optString("logo")
            .takeIf { it.startsWith("https://") }
            ?: team.optJSONArray("logos")?.optJSONObject(0)?.optString("href")?.takeIf { it.startsWith("https://") }

        val displayScore = if (status == MatchStatus.UPCOMING) "-" else scoreStr
        return TeamInfo(
            id = team.optString("id", ""),
            name = team.optString("displayName", team.optString("name", "Team")),
            shortName = team.optString("shortDisplayName", team.optString("name", "Team")),
            abbreviation = team.optString("abbreviation", "TM"),
            logoUrl = logo,
            colorHex = team.optString("color").takeIf { it.isNotBlank() },
            record = record,
            score = scoreInt,
            scoreText = displayScore,
            isWinner = obj.optBoolean("winner", false),
            linescores = lines
        )
    }

    fun parseSummary(json: String, fallbackMatch: MatchItem): MatchDetail {
        val root = runCatching { JSONObject(json) }.getOrElse { JSONObject() }
        val stats = runCatching { parseTeamStats(root.optJSONObject("boxscore")) }.getOrDefault(emptyList())
        val plays = runCatching { parsePlays(root) }.getOrDefault(emptyList())
        val leaders = runCatching { parseLeaders(root.optJSONArray("leaders"), fallbackMatch.league) }.getOrDefault(emptyList())
        val videos = runCatching { parseVideos(root.optJSONArray("videos"), fallbackMatch.league.displayName) }.getOrDefault(emptyList())
        val winProbHome = runCatching { parseWinProb(root.optJSONArray("winprobability")) }.getOrDefault(emptyList())
        val attendanceNum = root.optJSONObject("gameInfo")?.optInt("attendance", 0) ?: 0
        val attendance = if (attendanceNum > 0) "%,d 人入場".format(attendanceNum) else null
        val officials = mutableListOf<String>()
        root.optJSONObject("gameInfo")?.optJSONArray("officials")?.let { offArr ->
            for (i in 0 until offArr.length()) {
                val name = offArr.optJSONObject(i)?.optString("displayName")?.trim().orEmpty()
                if (name.isNotBlank() && name !in officials) officials.add(name)
                if (officials.size >= 3) break
            }
        }

        val headerComp = root.optJSONObject("header")
            ?.optJSONArray("competitions")
            ?.optJSONObject(0)
        val summaryOdds = root.optJSONArray("pickcenter")?.optJSONObject(0)?.let { pc ->
            val details = pc.optString("details", "").trim()
            val ou = pc.optDouble("overUnder", Double.NaN)
            val ouPart = if (!ou.isNaN() && ou > 0.0) {
                "O/U " + if (ou % 1.0 == 0.0) ou.toInt().toString() else ou.toString()
            } else ""
            listOf(details, ouPart).filter { it.isNotBlank() }.joinToString(" · ").takeIf { it.isNotBlank() }
        }
        val summaryLeader = leaders.firstOrNull()?.let { "${it.playerName} ${it.displayValue}" }
        val updatedMatch = if (headerComp != null) {
            val statusObj = headerComp.optJSONObject("status")
            val typeObj = statusObj?.optJSONObject("type")
            val state = typeObj?.optString("state", "pre") ?: "pre"
            val st = when (state) {
                "in" -> MatchStatus.LIVE
                "post" -> MatchStatus.FINAL
                else -> MatchStatus.UPCOMING
            }
            val period = statusObj?.optInt("period", fallbackMatch.period) ?: fallbackMatch.period
            val clock = statusObj?.optString("displayClock", fallbackMatch.clock).orEmpty()
            val detail = localizeStatusDetail(
                st,
                typeObj?.optString("shortDetail", "").orEmpty(),
                clock,
                period,
                fallbackMatch.league,
                fallbackMatch.startTimeMillis
            )
            val headerCompetitors = headerComp.optJSONArray("competitors")
            var updatedHome = fallbackMatch.homeTeam
            var updatedAway = fallbackMatch.awayTeam
            if (headerCompetitors != null && headerCompetitors.length() >= 2) {
                for (i in 0 until headerCompetitors.length()) {
                    val c = headerCompetitors.optJSONObject(i) ?: continue
                    val homeAway = c.optString("homeAway")
                    val teamId = c.optJSONObject("team")?.optString("id").orEmpty()
                    val isHome = homeAway == "home" || (homeAway.isBlank() && teamId.isNotBlank() && teamId == fallbackMatch.homeTeam.id)
                    val isAway = homeAway == "away" || (homeAway.isBlank() && teamId.isNotBlank() && teamId == fallbackMatch.awayTeam.id)
                    if (!isHome && !isAway) continue
                    val rawScore = c.optString("score", "").trim()
                    val parsedLines = mutableListOf<String>()
                    c.optJSONArray("linescores")?.let { arr ->
                        for (j in 0 until arr.length()) {
                            val item = arr.optJSONObject(j) ?: continue
                            val valStr = item.optString("displayValue")
                                .ifBlank { item.optDouble("value", Double.NaN).takeIf { !it.isNaN() }?.toInt()?.toString().orEmpty() }
                            if (valStr.isNotBlank()) parsedLines.add(valStr)
                        }
                    }
                    val teamObj = c.optJSONObject("team")
                    val cTeamId = teamObj?.optString("id").orEmpty()
                    val cColor = teamObj?.optString("color")?.takeIf { it.isNotBlank() }
                    val cLogo = EspnExtrasParser.normalizeHttps(
                        teamObj?.optJSONArray("logos")?.optJSONObject(0)?.optString("href")
                            ?: teamObj?.optString("logo")
                    )
                    val cRecord = c.optJSONArray("record")?.optJSONObject(0)?.optString("displayValue")?.takeIf { it.isNotBlank() }
                    if (isHome) {
                        updatedHome = updatedHome.copy(
                            id = updatedHome.id.ifBlank { cTeamId },
                            colorHex = updatedHome.colorHex ?: cColor,
                            logoUrl = updatedHome.logoUrl ?: cLogo,
                            record = updatedHome.record.ifBlank { cRecord.orEmpty() },
                            score = rawScore.toIntOrNull() ?: updatedHome.score,
                            scoreText = if (st == MatchStatus.UPCOMING) "-" else rawScore.ifBlank { updatedHome.scoreText },
                            isWinner = c.optBoolean("winner", updatedHome.isWinner),
                            linescores = if (parsedLines.isNotEmpty()) parsedLines else updatedHome.linescores
                        )
                    } else if (isAway) {
                        updatedAway = updatedAway.copy(
                            id = updatedAway.id.ifBlank { cTeamId },
                            colorHex = updatedAway.colorHex ?: cColor,
                            logoUrl = updatedAway.logoUrl ?: cLogo,
                            record = updatedAway.record.ifBlank { cRecord.orEmpty() },
                            score = rawScore.toIntOrNull() ?: updatedAway.score,
                            scoreText = if (st == MatchStatus.UPCOMING) "-" else rawScore.ifBlank { updatedAway.scoreText },
                            isWinner = c.optBoolean("winner", updatedAway.isWinner),
                            linescores = if (parsedLines.isNotEmpty()) parsedLines else updatedAway.linescores
                        )
                    }
                }
            }
            fallbackMatch.copy(
                status = st,
                statusDetail = detail,
                clock = clock,
                period = period,
                homeTeam = updatedHome,
                awayTeam = updatedAway,
                hasHighlights = videos.isNotEmpty() || fallbackMatch.hasHighlights,
                oddsDisplay = fallbackMatch.oddsDisplay ?: summaryOdds,
                leaderSnippet = fallbackMatch.leaderSnippet ?: summaryLeader
            )
        } else {
            fallbackMatch.copy(
                hasHighlights = videos.isNotEmpty() || fallbackMatch.hasHighlights,
                oddsDisplay = fallbackMatch.oddsDisplay ?: summaryOdds,
                leaderSnippet = fallbackMatch.leaderSnippet ?: summaryLeader
            )
        }

        val playerBoxScores = runCatching {
            parsePlayerBoxScores(root.optJSONObject("boxscore"), fallbackMatch.league)
        }.getOrDefault(emptyList())
        val (awayForm, homeForm) = runCatching {
            parseLastFiveGames(root.optJSONArray("lastFiveGames"), fallbackMatch.awayTeam.id, fallbackMatch.homeTeam.id)
        }.getOrDefault(emptyList<RecentFormGame>() to emptyList<RecentFormGame>())
        val seasonSeriesSummary = runCatching {
            parseSeasonSeriesSummary(root.optJSONArray("seasonseries"))
        }.getOrNull()
        val headToHeadGames = runCatching {
            EspnExtrasParser.parseHeadToHeadGames(root.optJSONArray("seasonseries"))
        }.getOrDefault(emptyList())
        val injuries = runCatching {
            EspnExtrasParser.parseSummaryInjuries(root.optJSONArray("injuries"), fallbackMatch.league)
        }.getOrDefault(emptyList())
        val (awayLineup, homeLineup) = runCatching {
            EspnExtrasParser.parseSummaryLineups(
                root = root,
                awayTeamId = fallbackMatch.awayTeam.id,
                homeTeamId = fallbackMatch.homeTeam.id,
                league = fallbackMatch.league
            )
        }.getOrDefault(emptyList<com.example.data.model.LineupPlayer>() to emptyList())
        val predictor = runCatching {
            EspnExtrasParser.parsePredictorAndPickcenter(root)
        }.getOrNull()
        val shotCoordinates = runCatching {
            if (fallbackMatch.league.category == SportCategory.BASKETBALL) {
                EspnExtrasParser.parseShotCoordinates(root, fallbackMatch.homeTeam.id)
            } else emptyList()
        }.getOrDefault(emptyList())
        val weatherSummary = runCatching {
            EspnExtrasParser.parseWeatherSummary(root)
        }.getOrNull()
        val driveInfo = runCatching {
            if (fallbackMatch.league.category == SportCategory.FOOTBALL) {
                EspnExtrasParser.parseDriveInfo(root)
            } else null
        }.getOrNull()

        return MatchDetail(
            match = updatedMatch,
            plays = plays,
            stats = stats,
            leaders = leaders,
            videos = videos,
            winProbHome = winProbHome,
            attendance = attendance,
            officials = officials,
            playerBoxScores = playerBoxScores,
            awayRecentForm = awayForm,
            homeRecentForm = homeForm,
            seasonSeriesSummary = seasonSeriesSummary,
            headToHeadGames = headToHeadGames,
            injuries = injuries,
            awayLineup = awayLineup,
            homeLineup = homeLineup,
            predictor = predictor,
            shotCoordinates = shotCoordinates,
            weatherSummary = weatherSummary,
            driveInfo = driveInfo
        )
    }

    private fun parseTeamStats(boxscore: JSONObject?): List<TeamStatRow> {
        val teams = boxscore?.optJSONArray("teams") ?: return emptyList()
        if (teams.length() < 2) return emptyList()

        val firstTeam = teams.optJSONObject(0)
        val secondTeam = teams.optJSONObject(1)
        val awayObj = when {
            firstTeam?.optString("homeAway") == "away" -> firstTeam
            secondTeam?.optString("homeAway") == "away" -> secondTeam
            else -> firstTeam
        }
        val homeObj = when {
            firstTeam?.optString("homeAway") == "home" -> firstTeam
            secondTeam?.optString("homeAway") == "home" -> secondTeam
            awayObj === firstTeam -> secondTeam
            else -> firstTeam
        }
        val awayStats = awayObj?.optJSONArray("statistics") ?: return emptyList()
        val homeStats = homeObj?.optJSONArray("statistics") ?: return emptyList()

        val homeMap = mutableMapOf<String, Pair<String, String>>()
        for (i in 0 until homeStats.length()) {
            val s = homeStats.optJSONObject(i) ?: continue
            val key = s.optString("name").ifBlank { s.optString("label") }
            homeMap[key] = s.optString("label", key) to s.optString("displayValue", "-")
        }

        val rows = mutableListOf<TeamStatRow>()
        for (i in 0 until awayStats.length()) {
            val s = awayStats.optJSONObject(i) ?: continue
            val key = s.optString("name").ifBlank { s.optString("label") }
            val homePair = homeMap[key] ?: continue
            val awayDisp = s.optString("displayValue", "-")
            val homeDisp = homePair.second
            val awayNum = extractLeadingNumber(awayDisp)
            val homeNum = extractLeadingNumber(homeDisp)
            if (awayDisp == "-" && homeDisp == "-") continue
            rows.add(
                TeamStatRow(
                    label = localizeStatLabel(s.optString("label", homePair.first)),
                    awayDisplay = awayDisp,
                    homeDisplay = homeDisp,
                    awayValue = awayNum,
                    homeValue = homeNum
                )
            )
            if (rows.size >= 16) break
        }
        return rows
    }

    private fun extractLeadingNumber(raw: String): Float {
        val cleaned = raw.trim().replace(",", "")
        val match = leadingNumberRegex.find(cleaned)
        return match?.value?.toFloatOrNull()?.coerceAtLeast(0f) ?: 0f
    }

    private fun localizeStatLabel(label: String): String = when (label.lowercase(Locale.US)) {
        "field goal %", "fg%", "fg" -> "投籃命中"
        "three point %", "3pt%", "3pt" -> "三分命中"
        "free throw %", "ft%", "ft" -> "罰球命中"
        "rebounds", "total rebounds" -> "總籃板"
        "offensive rebounds" -> "進攻籃板"
        "defensive rebounds" -> "防守籃板"
        "assists" -> "助攻"
        "turnovers" -> "失誤"
        "steals" -> "抄截"
        "blocks" -> "阻攻"
        "points in paint" -> "禁區得分"
        "fast break points" -> "快攻得分"
        "biggest lead" -> "最大領先"
        "possession", "possession %" -> "控球率"
        "shots", "total shots" -> "射門次數"
        "shots on target", "shots on goal" -> "射正次數"
        "saves" -> "撲救"
        "fouls", "fouls committed" -> "犯規"
        "corner kicks", "corners", "won corners" -> "角球"
        "offsides" -> "越位"
        "accurate passes", "passes" -> "傳球"
        "pass completion %" -> "傳球成功率"
        "yellow cards" -> "黃牌"
        "red cards" -> "紅牌"
        "total yards" -> "總推進碼數"
        "passing yards" -> "傳球碼數"
        "rushing yards" -> "跑陣碼數"
        "first downs" -> "首攻數"
        "sacks" -> "擒殺"
        "interceptions" -> "抄截"
        "hits" -> "安打"
        "errors" -> "失誤"
        "home runs" -> "全壘打"
        "strikeouts" -> "三振"
        "power play %" -> "多打少成功率"
        "faceoffs won" -> "爭球獲勝"
        "blocked shots" -> "封阻"
        "penalty minutes" -> "受罰時間"
        else -> label
    }

    private fun parsePlays(root: JSONObject): List<PlayEvent> {
        val rawPlays = root.optJSONArray("plays")
            ?: root.optJSONArray("keyEvents")
            ?: root.optJSONObject("drives")?.optJSONObject("current")?.optJSONArray("plays")
            ?: return emptyList()

        val result = ArrayList<PlayEvent>()
        for (i in rawPlays.length() - 1 downTo 0) {
            val p = rawPlays.optJSONObject(i) ?: continue
            val text = p.optString("text", p.optString("shortText", "")).trim()
            if (text.isBlank()) continue
            val clock = p.optJSONObject("clock")?.optString("displayValue", "").orEmpty()
            val periodObj = p.optJSONObject("period")
            val periodDisp = periodObj?.optString("displayValue")
                ?.takeIf { it.isNotBlank() }
                ?: periodObj?.optInt("number", 0)?.takeIf { it > 0 }?.let { "Q$it" }.orEmpty()
            val isScoring = p.optBoolean("scoringPlay", false)
            val awayScore = p.optInt("awayScore", -1)
            val homeScore = p.optInt("homeScore", -1)
            val scoreAfter = if (isScoring && awayScore >= 0 && homeScore >= 0) "$awayScore - $homeScore" else null
            val teamAbbr = p.optJSONObject("team")?.optString("abbreviation")?.takeIf { it.isNotBlank() }

            result.add(
                PlayEvent(
                    id = p.optString("id", "play_$i"),
                    text = text,
                    clockDisplay = clock,
                    periodDisplay = periodDisp,
                    scoreAfter = scoreAfter,
                    isScoringPlay = isScoring,
                    teamAbbreviation = teamAbbr
                )
            )
            if (result.size >= 60) break
        }
        return result
    }

    private fun parseLeaders(arr: JSONArray?, league: SportLeague): List<GameLeader> {
        if (arr == null) return emptyList()
        val result = mutableListOf<GameLeader>()
        for (i in 0 until arr.length()) {
            val teamGroup = arr.optJSONObject(i) ?: continue
            val teamAbbr = teamGroup.optJSONObject("team")?.optString("abbreviation", "").orEmpty()
            val cats = teamGroup.optJSONArray("leaders") ?: continue
            for (c in 0 until cats.length()) {
                val cat = cats.optJSONObject(c) ?: continue
                val catName = cat.optString("displayName", cat.optString("name", ""))
                val leader = cat.optJSONArray("leaders")?.optJSONObject(0) ?: continue
                val athlete = leader.optJSONObject("athlete") ?: continue
                val teamJson = teamGroup.optJSONObject("team")
                val teamColor = teamJson?.optString("color")?.takeIf { it.isNotBlank() }
                val candidates = EspnExtrasParser.buildHeadshotCandidates(athlete, league)
                result.add(
                    GameLeader(
                        category = localizeLeaderCategory(catName),
                        playerName = athlete.optString("displayName", athlete.optString("shortName", "")),
                        teamAbbreviation = teamAbbr,
                        displayValue = leader.optString("displayValue", ""),
                        headshotUrl = candidates.firstOrNull(),
                        headshotUrls = candidates,
                        teamColorHex = teamColor,
                        jerseyNumber = athlete.optString("jersey", "").takeIf { it.isNotBlank() }
                    )
                )
                if (result.size >= 12) return result
            }
        }
        return result
    }

    private fun localizeLeaderCategory(name: String): String = when (name.lowercase(Locale.US)) {
        "points" -> "得分王"
        "rebounds" -> "籃板王"
        "assists" -> "助攻王"
        "goals" -> "進球"
        "saves" -> "撲救"
        "passing yards" -> "傳球碼數"
        "rushing yards" -> "跑陣碼數"
        "receiving yards" -> "接球碼數"
        else -> name
    }

    private fun parseVideos(arr: JSONArray?, leagueName: String): List<HighlightVideo> {
        if (arr == null) return emptyList()
        val list = mutableListOf<HighlightVideo>()
        for (i in 0 until arr.length()) {
            val v = arr.optJSONObject(i) ?: continue
            val title = v.optString("headline", v.optString("title", "")).trim()
            if (title.isBlank()) continue
            val links = v.optJSONObject("links")
            val source = links?.optJSONObject("source")
            val streamUrl = source?.optJSONObject("HLS")?.optString("href")?.takeIf { it.startsWith("https://") }
                ?: source?.optJSONObject("HD")?.optString("href")?.takeIf { it.startsWith("https://") }
                ?: source?.optString("href")?.takeIf { it.startsWith("https://") && (".mp4" in it || ".m3u8" in it) }
            val webUrl = links?.optJSONObject("web")?.optString("href")?.takeIf { it.startsWith("https://") }
            val durationSec = v.optInt("duration", 0)
            val durLabel = if (durationSec > 0) "%d:%02d".format(durationSec / 60, durationSec % 60) else "精華"
            val thumb = v.optString("thumbnail").takeIf { it.startsWith("https://") }
                ?: v.optJSONArray("posterImages")?.optJSONObject(0)?.optString("href")?.takeIf { it.startsWith("https://") }

            list.add(
                HighlightVideo(
                    id = v.optString("id", "vid_$i"),
                    title = title,
                    description = v.optString("description", ""),
                    thumbnailUrl = thumb,
                    streamUrl = streamUrl,
                    externalUrl = webUrl,
                    durationLabel = durLabel,
                    leagueName = leagueName
                )
            )
            if (list.size >= 8) break
        }
        return list
    }

    private fun parseWinProb(arr: JSONArray?): List<Float> {
        if (arr == null || arr.length() == 0) return emptyList()
        val step = (arr.length() / 24).coerceAtLeast(1)
        val out = mutableListOf<Float>()
        var i = 0
        while (i < arr.length()) {
            val pct = arr.optJSONObject(i)?.optDouble("homeWinPercentage", 0.5) ?: 0.5
            out.add(pct.toFloat().coerceIn(0f, 1f))
            i += step
        }
        return out
    }

    fun parseStandings(json: String, league: SportLeague): List<StandingGroup> = runCatching {
        val root = JSONObject(json)
        val children = root.optJSONArray("children")
        val groups = mutableListOf<StandingGroup>()

        if (children != null && children.length() > 0) {
            for (i in 0 until children.length()) {
                val child = children.optJSONObject(i) ?: continue
                val groupName = child.optString("name", league.displayName)
                val entries = child.optJSONObject("standings")?.optJSONArray("entries") ?: continue
                val rows = runCatching { parseStandingEntries(entries, league.isSoccer) }.getOrDefault(emptyList())
                if (rows.isNotEmpty()) groups.add(StandingGroup(groupName, rows, league.isSoccer))
            }
        } else {
            root.optJSONObject("standings")?.optJSONArray("entries")?.let { entries ->
                val rows = runCatching { parseStandingEntries(entries, league.isSoccer) }.getOrDefault(emptyList())
                if (rows.isNotEmpty()) groups.add(StandingGroup(league.displayName, rows, league.isSoccer))
            }
        }
        groups
    }.getOrDefault(emptyList())

    private fun parseStandingEntries(entries: JSONArray, isSoccer: Boolean): List<StandingRow> {
        val rows = mutableListOf<StandingRow>()
        for (i in 0 until entries.length()) {
            val entry = entries.optJSONObject(i) ?: continue
            val team = entry.optJSONObject("team") ?: continue
            val stats = entry.optJSONArray("stats") ?: JSONArray()
            val statMap = mutableMapOf<String, String>()
            for (s in 0 until stats.length()) {
                val obj = stats.optJSONObject(s) ?: continue
                val key = obj.optString("name")
                val value = obj.optString("displayValue", obj.optString("value", ""))
                if (key.isNotBlank()) statMap[key] = value
            }
            val rank = statMap["rank"]?.toIntOrNull()
                ?: statMap["playoffSeed"]?.toIntOrNull()
                ?: (i + 1)
            val logo = team.optJSONArray("logos")?.optJSONObject(0)?.optString("href")?.takeIf { it.startsWith("https://") }
            val ptsOrPct = if (isSoccer) {
                statMap["points"] ?: "0"
            } else {
                statMap["winPercent"] ?: statMap["points"] ?: ".000"
            }
            rows.add(
                StandingRow(
                    rank = rank,
                    teamId = team.optString("id", "$i"),
                    teamName = team.optString("shortDisplayName", team.optString("displayName", "Team")),
                    abbreviation = team.optString("abbreviation", "TM"),
                    logoUrl = logo,
                    played = statMap["gamesPlayed"] ?: "-",
                    wins = statMap["wins"] ?: "0",
                    losses = statMap["losses"] ?: "0",
                    draws = statMap["ties"] ?: "0",
                    pointsOrPct = ptsOrPct,
                    streak = statMap["streak"] ?: "-",
                    note = entry.optJSONObject("note")?.optString("description")?.takeIf { it.isNotBlank() }
                )
            )
        }
        return rows.sortedBy { it.rank }.take(20)
    }

    fun parseNews(json: String, league: SportLeague): Pair<List<NewsArticle>, List<HighlightVideo>> = runCatching {
        val root = JSONObject(json)
        val articles = root.optJSONArray("articles") ?: return emptyList<NewsArticle>() to emptyList()
        val newsList = mutableListOf<NewsArticle>()
        val videos = mutableListOf<HighlightVideo>()

        for (i in 0 until articles.length()) {
            val a = articles.optJSONObject(i) ?: continue
            runCatching {
                val headline = a.optString("headline", "").trim()
                if (headline.isBlank()) return@runCatching
                val imgUrl = a.optJSONArray("images")?.optJSONObject(0)?.optString("url")?.takeIf { it.startsWith("https://") }
                val articleUrl = a.optJSONObject("links")?.optJSONObject("web")?.optString("href")?.takeIf { it.startsWith("https://") }
                val type = a.optString("type", "")
                val embeddedSource = a.optJSONObject("links")?.optJSONObject("source")
                val mp4 = embeddedSource?.optJSONObject("HLS")?.optString("href")?.takeIf { it.startsWith("https://") }
                    ?: embeddedSource?.optJSONObject("HD")?.optString("href")?.takeIf { it.startsWith("https://") }
                    ?: embeddedSource?.optString("href")?.takeIf { it.startsWith("https://") && (".mp4" in it || ".m3u8" in it) }
                val isVideo = type.equals("Media", ignoreCase = true) || mp4 != null

                val item = NewsArticle(
                    id = "${league.id}_${a.optString("dataSourceIdentifier", "art_$i")}",
                    league = league,
                    headline = headline,
                    description = a.optString("description", "").trim(),
                    imageUrl = imgUrl,
                    articleUrl = articleUrl,
                    videoUrl = mp4,
                    publishedDisplay = localizeRelativeTime(a.optString("published", "")),
                    isVideo = isVideo || mp4 != null
                )
                newsList.add(item)
                if (mp4 != null) {
                    videos.add(
                        HighlightVideo(
                            id = item.id,
                            title = item.headline,
                            description = item.description,
                            thumbnailUrl = item.imageUrl,
                            streamUrl = mp4,
                            externalUrl = item.articleUrl,
                            durationLabel = "影音",
                            leagueName = league.displayName
                        )
                    )
                }
            }
        }
        newsList to videos
    }.getOrDefault(emptyList<NewsArticle>() to emptyList())

    private fun parsePlayerBoxScores(
        boxscore: JSONObject?,
        league: SportLeague
    ): List<PlayerBoxScoreGroup> {
        val playersArr = boxscore?.optJSONArray("players") ?: return emptyList()
        val groups = mutableListOf<PlayerBoxScoreGroup>()
        for (i in 0 until playersArr.length()) {
            val teamEntry = playersArr.optJSONObject(i) ?: continue
            val teamObj = teamEntry.optJSONObject("team") ?: JSONObject()
            val teamId = teamObj.optString("id", "$i")
            val teamName = teamObj.optString("shortDisplayName", teamObj.optString("displayName", "Team"))
            val teamAbbr = teamObj.optString("abbreviation", "TM")
            val teamColor = teamObj.optString("color").takeIf { it.isNotBlank() }

            val statsGroups = teamEntry.optJSONArray("statistics") ?: continue
            // Pick the primary stats table (first non-empty group with athletes)
            var chosen: JSONObject? = null
            for (g in 0 until statsGroups.length()) {
                val sg = statsGroups.optJSONObject(g) ?: continue
                if ((sg.optJSONArray("athletes")?.length() ?: 0) > 0) {
                    chosen = sg
                    break
                }
            }
            if (chosen == null) continue
            val labelsArr = chosen.optJSONArray("labels") ?: continue
            val maxCols = minOf(labelsArr.length(), 8)
            val labels = (0 until maxCols).map { idx -> labelsArr.optString(idx, "").uppercase(Locale.US) }

            val athletesArr = chosen.optJSONArray("athletes") ?: continue
            val playerLines = mutableListOf<PlayerStatLine>()
            for (a in 0 until athletesArr.length()) {
                val aObj = athletesArr.optJSONObject(a) ?: continue
                val athlete = aObj.optJSONObject("athlete") ?: continue
                val statsArr = aObj.optJSONArray("stats") ?: continue
                if (statsArr.length() == 0) continue
                val vals = (0 until maxCols).map { idx -> statsArr.optString(idx, "-") }
                val pos = athlete.optJSONObject("position")?.optString("abbreviation", "").orEmpty()
                val candidates = EspnExtrasParser.buildHeadshotCandidates(athlete, league)
                playerLines.add(
                    PlayerStatLine(
                        playerName = athlete.optString("displayName", athlete.optString("shortName", "")),
                        shortName = athlete.optString("shortName", athlete.optString("displayName", "")),
                        position = pos,
                        headshotUrl = candidates.firstOrNull(),
                        stats = vals,
                        isStarter = aObj.optBoolean("starter", false),
                        headshotUrls = candidates,
                        jerseyNumber = athlete.optString("jersey", "").takeIf { it.isNotBlank() }
                    )
                )
                if (playerLines.size >= 14) break
            }
            if (playerLines.isNotEmpty() && labels.isNotEmpty()) {
                groups.add(
                    PlayerBoxScoreGroup(
                        teamId = teamId,
                        teamName = teamName,
                        teamAbbr = teamAbbr,
                        teamColorHex = teamColor,
                        labels = labels,
                        players = playerLines
                    )
                )
            }
        }
        return groups
    }

    private fun parseLastFiveGames(
        arr: JSONArray?,
        awayTeamId: String,
        homeTeamId: String
    ): Pair<List<RecentFormGame>, List<RecentFormGame>> {
        if (arr == null || arr.length() == 0) return emptyList<RecentFormGame>() to emptyList()
        var awayList = emptyList<RecentFormGame>()
        var homeList = emptyList<RecentFormGame>()
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val teamId = item.optJSONObject("team")?.optString("id").orEmpty()
            val events = item.optJSONArray("events") ?: continue
            val parsed = mutableListOf<RecentFormGame>()
            for (e in 0 until events.length()) {
                val ev = events.optJSONObject(e) ?: continue
                val opp = ev.optJSONObject("opponent") ?: JSONObject()
                val oppLogo = opp.optString("logo").takeIf { it.startsWith("https://") }
                    ?: opp.optJSONArray("logos")?.optJSONObject(0)?.optString("href")?.takeIf { it.startsWith("https://") }
                val rawDate = ev.optString("gameDate", "")
                val dateMs = parseIsoToMillis(rawDate)
                val dateLabel = if (dateMs > 0L) {
                    SimpleDateFormat("M/d", Locale.getDefault()).format(java.util.Date(dateMs))
                } else ""
                val resultStr = ev.optString("gameResult", "").trim().uppercase(Locale.US)
                val outcome = when {
                    resultStr.startsWith("W") -> "W"
                    resultStr.startsWith("L") -> "L"
                    resultStr.startsWith("T") || resultStr.startsWith("D") -> "D"
                    else -> ""
                }
                parsed.add(
                    RecentFormGame(
                        eventId = ev.optString("id", "l5_${i}_$e"),
                        opponentAbbr = opp.optString("abbreviation", "OPP"),
                        opponentName = opp.optString("displayName", opp.optString("abbreviation", "OPP")),
                        opponentLogoUrl = oppLogo,
                        dateLabel = dateLabel,
                        isHome = ev.optString("atVs", "vs").equals("vs", ignoreCase = true),
                        scoreText = ev.optString("score", "-").trim(),
                        outcome = outcome
                    )
                )
                if (parsed.size >= 5) break
            }
            when {
                teamId.isNotBlank() && teamId == awayTeamId -> awayList = parsed
                teamId.isNotBlank() && teamId == homeTeamId -> homeList = parsed
                i == 0 && awayList.isEmpty() -> awayList = parsed
                i == 1 && homeList.isEmpty() -> homeList = parsed
            }
        }
        return awayList to homeList
    }

    private fun parseSeasonSeriesSummary(arr: JSONArray?): String? {
        if (arr == null || arr.length() == 0) return null
        val first = arr.optJSONObject(0) ?: return null
        return first.optString("summary", "")
            .ifBlank { first.optString("title", "") }
            .trim()
            .takeIf { it.isNotBlank() }
    }

    fun parseTeamSchedule(
        json: String,
        league: SportLeague,
        fallbackTeamId: String,
        fallbackTeamName: String,
        fallbackAbbr: String,
        fallbackLogo: String?
    ): TeamScheduleInfo {
        val root = runCatching { JSONObject(json) }.getOrElse { JSONObject() }
        val teamObj = root.optJSONObject("team") ?: JSONObject()
        val teamId = teamObj.optString("id", fallbackTeamId).ifBlank { fallbackTeamId }
        val teamName = teamObj.optString("displayName", fallbackTeamName).ifBlank { fallbackTeamName }
        val teamAbbr = teamObj.optString("abbreviation", fallbackAbbr).ifBlank { fallbackAbbr }
        val teamLogo = teamObj.optString("logo").takeIf { it.startsWith("https://") }
            ?: teamObj.optJSONArray("logos")?.optJSONObject(0)?.optString("href")?.takeIf { it.startsWith("https://") }
            ?: fallbackLogo
        val colorHex = teamObj.optString("color").takeIf { it.isNotBlank() }
        val record = teamObj.optString("recordSummary", "")
        val standingSummary = teamObj.optString("standingSummary", "")

        val events = root.optJSONArray("events") ?: JSONArray()
        val recent = mutableListOf<TeamScheduleGame>()
        val upcoming = mutableListOf<TeamScheduleGame>()
        val dateFmt = SimpleDateFormat("M/d", Locale.getDefault())
        val dateTimeFmt = SimpleDateFormat("M/d HH:mm", Locale.getDefault())

        for (i in 0 until events.length()) {
            val ev = events.optJSONObject(i) ?: continue
            val evId = ev.optString("id", "").takeIf { it.isNotBlank() } ?: continue
            val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: continue
            val comps = comp.optJSONArray("competitions") ?: comp.optJSONArray("competitors") ?: continue
            val statusState = comp.optJSONObject("status")?.optJSONObject("type")?.optString("state", "pre") ?: "pre"
            val status = when (statusState) {
                "in" -> MatchStatus.LIVE
                "post" -> MatchStatus.FINAL
                else -> MatchStatus.UPCOMING
            }
            var selfComp: JSONObject? = null
            var oppComp: JSONObject? = null
            for (c in 0 until comps.length()) {
                val cObj = comps.optJSONObject(c) ?: continue
                val cTeamId = cObj.optJSONObject("team")?.optString("id").orEmpty()
                if (cTeamId == teamId) selfComp = cObj else oppComp = cObj
            }
            val oppTeam = oppComp?.optJSONObject("team") ?: continue
            val oppLogo = oppTeam.optString("logo").takeIf { it.startsWith("https://") }
                ?: oppTeam.optJSONArray("logos")?.optJSONObject(0)?.optString("href")?.takeIf { it.startsWith("https://") }
            val dateMs = parseIsoToMillis(comp.optString("date", ev.optString("date", "")))
            val dateLabel = if (dateMs > 0L) {
                if (status == MatchStatus.UPCOMING) dateTimeFmt.format(java.util.Date(dateMs))
                else dateFmt.format(java.util.Date(dateMs))
            } else ""
            val isHome = selfComp?.optString("homeAway") == "home"
            val selfScore = selfComp?.optJSONObject("score")?.optString("displayValue")
                ?: selfComp?.optString("score", "")?.takeIf { it.isNotBlank() && !it.startsWith("{") }
                ?: ""
            val oppScore = oppComp.optJSONObject("score")?.optString("displayValue")
                ?: oppComp.optString("score", "").takeIf { it.isNotBlank() && !it.startsWith("{") }
                ?: ""
            val scoreText = if (status == MatchStatus.UPCOMING || (selfScore.isBlank() && oppScore.isBlank())) {
                dateLabel.ifBlank { "VS" }
            } else {
                "$selfScore - $oppScore"
            }
            val outcome = when {
                status != MatchStatus.FINAL -> ""
                selfComp?.optBoolean("winner", false) == true -> "W"
                oppComp.optBoolean("winner", false) -> "L"
                selfScore.isNotBlank() && selfScore == oppScore -> "D"
                else -> ""
            }
            val venueName = comp.optJSONObject("venue")?.optString("fullName", "").orEmpty()
            val item = TeamScheduleGame(
                matchId = "${league.id}_$evId",
                eventId = evId,
                opponentAbbr = oppTeam.optString("abbreviation", "OPP"),
                opponentName = oppTeam.optString("shortDisplayName", oppTeam.optString("displayName", "OPP")),
                opponentLogoUrl = oppLogo,
                dateLabel = dateLabel,
                isHome = isHome,
                status = status,
                scoreText = scoreText,
                outcome = outcome,
                startTimeMillis = dateMs,
                venue = venueName
            )
            if (status == MatchStatus.FINAL) recent.add(item) else upcoming.add(item)
        }

        return TeamScheduleInfo(
            teamId = teamId,
            league = league,
            teamName = teamName,
            teamAbbr = teamAbbr,
            logoUrl = teamLogo,
            colorHex = colorHex,
            record = record,
            standingSummary = standingSummary,
            recentGames = recent.takeLast(6).reversed(),
            upcomingGames = upcoming.take(6)
        )
    }
}
