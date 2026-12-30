package com.example.data.model

import androidx.compose.runtime.Immutable

enum class SportCategory(val label: String) {
    ALL("全部"),
    BASKETBALL("籃球"),
    SOCCER("足球"),
    BASEBALL("棒球"),
    FOOTBALL("美足"),
    HOCKEY("冰球"),
    TENNIS("網球"),
    GOLF("高爾夫"),
    MMA("格鬥"),
    RACING("賽車"),
    VOLLEYBALL("排球"),
    RUGBY("橄欖球"),
    AQUATICS("水上・游泳")
}

enum class SportLeague(
    val id: String,
    val displayName: String,
    val shortName: String,
    val sportPath: String,
    val leaguePath: String,
    val category: SportCategory = SportCategory.BASKETBALL,
    val isSoccer: Boolean = false,
    val isIndividual: Boolean = false,
    val supportsStandings: Boolean = true,
    val supportsScoreboard: Boolean = true
) {
    ALL("all", "全部", "全部", "", "", category = SportCategory.ALL, supportsStandings = false, supportsScoreboard = false),
    NBA("nba", "NBA 籃球", "NBA", "basketball", "nba", category = SportCategory.BASKETBALL),
    EPL("epl", "英超足球", "英超", "soccer", "eng.1", category = SportCategory.SOCCER, isSoccer = true),
    MLB("mlb", "MLB 棒球", "MLB", "baseball", "mlb", category = SportCategory.BASEBALL),
    UCL("ucl", "歐冠聯賽", "歐冠", "soccer", "uefa.champions", category = SportCategory.SOCCER, isSoccer = true),
    UEL("uel", "歐霸聯賽", "歐霸", "soccer", "uefa.europa", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    FACUP("facup", "英格蘭足總盃", "足總盃", "soccer", "eng.fa", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    F1("f1", "F1 賽車", "F1", "racing", "f1", category = SportCategory.RACING, isIndividual = true, supportsStandings = false),
    INDYCAR("indycar", "IndyCar 賽車", "IndyCar", "racing", "irl", category = SportCategory.RACING, isIndividual = true, supportsStandings = false),
    NASCAR("nascar", "NASCAR 賽車", "NASCAR", "racing", "nascar-premier", category = SportCategory.RACING, isIndividual = true, supportsStandings = false),
    UFC("ufc", "UFC 格鬥", "UFC", "mma", "ufc", category = SportCategory.MMA, isIndividual = true, supportsStandings = false),
    PFL("pfl", "PFL 格鬥", "PFL", "mma", "pfl", category = SportCategory.MMA, isIndividual = true, supportsStandings = false),
    ATP("atp", "ATP 網球", "ATP", "tennis", "atp", category = SportCategory.TENNIS, isIndividual = true, supportsStandings = false),
    WTA("wta", "WTA 網球", "WTA", "tennis", "wta", category = SportCategory.TENNIS, isIndividual = true, supportsStandings = false),
    PGA("pga", "PGA 高爾夫", "PGA", "golf", "pga", category = SportCategory.GOLF, isIndividual = true, supportsStandings = false),
    LPGA("lpga", "LPGA 高爾夫", "LPGA", "golf", "lpga", category = SportCategory.GOLF, isIndividual = true, supportsStandings = false),
    DP_WORLD("dpworld", "歐巡高爾夫", "歐巡", "golf", "eur", category = SportCategory.GOLF, isIndividual = true, supportsStandings = false),
    LIV("liv", "LIV 高爾夫", "LIV", "golf", "liv", category = SportCategory.GOLF, isIndividual = true, supportsStandings = false),
    SWIMMING("swimming", "游泳快訊", "游泳", "", "", category = SportCategory.AQUATICS, isIndividual = true, supportsStandings = false, supportsScoreboard = false),
    NCAAM_WP("ncaam_wp", "NCAA 男子水球", "男水球", "water-polo", "mens-college-water-polo", category = SportCategory.AQUATICS, supportsStandings = false),
    NCAAW_WP("ncaaw_wp", "NCAA 女子水球", "女水球", "water-polo", "womens-college-water-polo", category = SportCategory.AQUATICS, supportsStandings = false),
    LALIGA("laliga", "西甲足球", "西甲", "soccer", "esp.1", category = SportCategory.SOCCER, isSoccer = true),
    SERIEA("seriea", "義甲足球", "義甲", "soccer", "ita.1", category = SportCategory.SOCCER, isSoccer = true),
    BUNDESLIGA("bundesliga", "德甲足球", "德甲", "soccer", "ger.1", category = SportCategory.SOCCER, isSoccer = true),
    LIGUE1("ligue1", "法甲足球", "法甲", "soccer", "fra.1", category = SportCategory.SOCCER, isSoccer = true),
    EREDIVISIE("eredivisie", "荷甲足球", "荷甲", "soccer", "ned.1", category = SportCategory.SOCCER, isSoccer = true),
    PRIMEIRA("primeira", "葡超足球", "葡超", "soccer", "por.1", category = SportCategory.SOCCER, isSoccer = true),
    MLS("mls", "MLS 足球", "MLS", "soccer", "usa.1", category = SportCategory.SOCCER, isSoccer = true),
    LIGAMX("ligamx", "墨超足球", "墨超", "soccer", "mex.1", category = SportCategory.SOCCER, isSoccer = true),
    NWSL("nwsl", "NWSL 女足", "NWSL", "soccer", "usa.nwsl", category = SportCategory.SOCCER, isSoccer = true),
    NFL("nfl", "NFL 美足", "NFL", "football", "nfl", category = SportCategory.FOOTBALL),
    NHL("nhl", "NHL 冰球", "NHL", "hockey", "nhl", category = SportCategory.HOCKEY),
    COLLEGE_HOCKEY("college_hockey", "NCAA 冰球", "NCAA冰", "hockey", "mens-college-hockey", category = SportCategory.HOCKEY, supportsStandings = false),
    WNBA("wnba", "WNBA 籃球", "WNBA", "basketball", "wnba", category = SportCategory.BASKETBALL),
    NCAAB("ncaab", "NCAA 男籃", "NCAA男", "basketball", "mens-college-basketball", category = SportCategory.BASKETBALL, supportsStandings = false),
    NCAAW("ncaaw", "NCAA 女籃", "NCAA女", "basketball", "womens-college-basketball", category = SportCategory.BASKETBALL, supportsStandings = false),
    NCAAF("ncaaf", "NCAA 美足", "NCAAF", "football", "college-football", category = SportCategory.FOOTBALL, supportsStandings = false),
    COLLEGE_BASEBALL("college_baseball", "NCAA 棒球", "NCAA棒", "baseball", "college-baseball", category = SportCategory.BASEBALL, supportsStandings = false),
    NCAAW_VB("ncaaw_vb", "NCAA 女排", "NCAA女排", "volleyball", "womens-college-volleyball", category = SportCategory.VOLLEYBALL, supportsStandings = false),
    NCAAM_VB("ncaam_vb", "NCAA 男排", "NCAA男排", "volleyball", "mens-college-volleyball", category = SportCategory.VOLLEYBALL, supportsStandings = false),
    NRL("nrl", "NRL 橄欖球", "NRL", "rugby-league", "3", category = SportCategory.RUGBY, supportsStandings = false),
    J1("j1", "J1 日職足球", "J1", "soccer", "jpn.1", category = SportCategory.SOCCER, isSoccer = true),
    KLEAGUE("kleague", "K League 韓職", "K聯賽", "soccer", "kor.1", category = SportCategory.SOCCER, isSoccer = true),
    ALEAGUE("aleague", "A-League 澳職", "澳職", "soccer", "aus.1", category = SportCategory.SOCCER, isSoccer = true),
    BRASILEIRAO("brasileirao", "巴甲足球", "巴甲", "soccer", "bra.1", category = SportCategory.SOCCER, isSoccer = true),
    ARGENTINA("argentina", "阿甲足球", "阿甲", "soccer", "arg.1", category = SportCategory.SOCCER, isSoccer = true),
    CHAMPIONSHIP("championship", "英冠足球", "英冠", "soccer", "eng.2", category = SportCategory.SOCCER, isSoccer = true),
    UECL("uecl", "歐協聯", "歐協聯", "soccer", "uefa.europa.conf", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    LIBERTADORES("libertadores", "南美自由盃", "自由盃", "soccer", "conmebol.libertadores", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    WORLD_CUP("worldcup", "世界盃足球", "世界盃", "soccer", "fifa.world", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    EURO("euro", "歐國盃足球", "歐國盃", "soccer", "uefa.euro", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    WOMENS_WORLD_CUP("wwc", "女子世界盃", "女足世界盃", "soccer", "fifa.wwc", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    GLEAGUE("gleague", "NBA G League", "G聯盟", "basketball", "nba-development", category = SportCategory.BASKETBALL, supportsStandings = false),
    FIBA("fiba", "FIBA 世界盃籃球", "FIBA", "basketball", "fiba", category = SportCategory.BASKETBALL, supportsStandings = false),
    WSL("wsl", "英格蘭女足超級聯賽", "WSL女足", "soccer", "eng.w.1", category = SportCategory.SOCCER, isSoccer = true),
    LIGAF("ligaf", "西班牙女足聯賽", "Liga F", "soccer", "esp.w.1", category = SportCategory.SOCCER, isSoccer = true),
    PREMIERE_LIGUE("premiere_ligue", "法國女足聯賽", "法女足", "soccer", "fra.w.1", category = SportCategory.SOCCER, isSoccer = true),
    UWCL("uwcl", "歐洲女子冠軍聯賽", "女足歐冠", "soccer", "uefa.wchampions", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    BELLATOR("bellator", "Bellator 格鬥", "Bellator", "mma", "bellator", category = SportCategory.MMA, isIndividual = true, supportsStandings = false);

    companion object {
        val activeLeagues: List<SportLeague> = entries.filter { it != ALL }
        val scoreboardLeagues: List<SportLeague> = activeLeagues.filter { it.supportsScoreboard }
        val scoreboardFilterEntries: List<SportLeague> = listOf(ALL) + scoreboardLeagues
        val standingLeagues: List<SportLeague> = activeLeagues.filter { it.supportsStandings }
        val activeCategories: List<SportCategory> = SportCategory.entries.filter { it != SportCategory.ALL }
        private val preferredDirectoryOrder: List<SportLeague> = listOf(
            NBA, EPL, MLB, NFL, NHL, UCL, LALIGA, SERIEA, BUNDESLIGA, LIGUE1,
            MLS, J1, KLEAGUE, WNBA, NCAAB, NCAAF, NRL
        )
        val directoryLeagues: List<SportLeague> =
            (preferredDirectoryOrder + scoreboardLeagues.filter { !it.isIndividual && it.sportPath.isNotBlank() && it.leaguePath.isNotBlank() })
                .distinct()
        fun fromId(id: String): SportLeague = entries.firstOrNull { it.id == id } ?: NBA
        fun fromPath(sport: String?, league: String?): SportLeague? {
            val s = sport?.trim()?.lowercase().orEmpty()
            val l = league?.trim()?.lowercase().orEmpty()
            if (l.isBlank()) return null
            if (s.isNotBlank()) {
                entries.firstOrNull {
                    it != ALL && it.supportsScoreboard && !it.isIndividual &&
                        it.sportPath.equals(s, ignoreCase = true) &&
                        it.leaguePath.equals(l, ignoreCase = true)
                }?.let { return it }
            }
            return entries.firstOrNull {
                it != ALL && it.supportsScoreboard && !it.isIndividual &&
                    it.leaguePath.equals(l, ignoreCase = true)
            }
        }
    }
}

enum class MatchStatus {
    LIVE, UPCOMING, FINAL
}

@Immutable
data class TeamInfo(
    val id: String,
    val name: String,
    val shortName: String,
    val abbreviation: String,
    val logoUrl: String?,
    val fallbackLogoUrl: String? = null,
    val colorHex: String?,
    val record: String,
    val score: Int,
    val scoreText: String,
    val isWinner: Boolean = false,
    val linescores: List<String> = emptyList()
)

@Immutable
data class MatchItem(
    val id: String,
    val league: SportLeague,
    val name: String,
    val shortName: String,
    val status: MatchStatus,
    val statusDetail: String,
    val clock: String,
    val period: Int,
    val startTimeIso: String,
    val startTimeMillis: Long,
    val homeTeam: TeamInfo,
    val awayTeam: TeamInfo,
    val venue: String,
    val broadcasts: List<String>,
    val officialUrl: String?,
    val headline: String? = null,
    val hasHighlights: Boolean = false,
    val situationText: String? = null,
    val seriesOrRound: String? = null,
    val oddsDisplay: String? = null,
    val leaderSnippet: String? = null
) {
    // Outside the constructor on purpose: a fresh timestamp every poll must not
    // break equals(), or every card recomposes and Room rewrites every row.
    var updatedAtMillis: Long = System.currentTimeMillis()
    val scoreSummary: String
        get() = "${awayTeam.abbreviation} ${awayTeam.scoreText} : ${homeTeam.scoreText} ${homeTeam.abbreviation}"
}

@Immutable
data class PlayEvent(
    val id: String,
    val text: String,
    val clockDisplay: String,
    val periodDisplay: String,
    val scoreAfter: String?,
    val isScoringPlay: Boolean,
    val teamAbbreviation: String?
)

@Immutable
data class TeamStatRow(
    val label: String,
    val awayDisplay: String,
    val homeDisplay: String,
    val awayValue: Float,
    val homeValue: Float
)

@Immutable
data class GameLeader(
    val category: String,
    val playerName: String,
    val teamAbbreviation: String,
    val displayValue: String,
    val headshotUrl: String?,
    val headshotUrls: List<String> = emptyList(),
    val teamColorHex: String? = null,
    val jerseyNumber: String? = null
)

@Immutable
data class HighlightVideo(
    val id: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String?,
    val streamUrl: String?,
    val externalUrl: String?,
    val durationLabel: String,
    val leagueName: String
)

@Immutable
data class PlayerStatLine(
    val playerName: String,
    val shortName: String,
    val position: String,
    val headshotUrl: String?,
    val stats: List<String>,
    val isStarter: Boolean,
    val headshotUrls: List<String> = emptyList(),
    val jerseyNumber: String? = null
)

@Immutable
data class PlayerBoxScoreGroup(
    val teamId: String,
    val teamName: String,
    val teamAbbr: String,
    val teamColorHex: String?,
    val labels: List<String>,
    val players: List<PlayerStatLine>
)

@Immutable
data class RecentFormGame(
    val eventId: String,
    val opponentAbbr: String,
    val opponentName: String,
    val opponentLogoUrl: String?,
    val dateLabel: String,
    val isHome: Boolean,
    val scoreText: String,
    val outcome: String // "W", "L", "D", or ""
)

@Immutable
data class TeamScheduleGame(
    val matchId: String,
    val eventId: String,
    val opponentAbbr: String,
    val opponentName: String,
    val opponentLogoUrl: String?,
    val dateLabel: String,
    val isHome: Boolean,
    val status: MatchStatus,
    val scoreText: String,
    val outcome: String, // "W", "L", "D", or ""
    val startTimeMillis: Long = 0L,
    val venue: String = ""
)

@Immutable
data class InjuryEntry(
    val playerName: String,
    val position: String,
    val status: String,
    val detail: String,
    val teamId: String,
    val teamAbbr: String,
    val teamColorHex: String?,
    val headshotUrl: String?,
    val headshotUrls: List<String> = emptyList()
)

@Immutable
data class LineupPlayer(
    val playerName: String,
    val shortName: String,
    val jerseyNumber: String?,
    val position: String,
    val isStarter: Boolean,
    val teamId: String,
    val teamAbbr: String,
    val teamColorHex: String?,
    val headshotUrl: String?,
    val headshotUrls: List<String> = emptyList()
)

@Immutable
data class HeadToHeadGame(
    val eventId: String,
    val dateLabel: String,
    val awayAbbr: String,
    val homeAbbr: String,
    val awayScore: String,
    val homeScore: String,
    val winnerAbbr: String?
)

@Immutable
data class MatchPredictorInfo(
    val awayWinPct: Float,
    val homeWinPct: Float,
    val providerName: String?,
    val spreadText: String?,
    val overUnderText: String?,
    val awayMoneyline: String?,
    val homeMoneyline: String?
)

@Immutable
data class ShotCoordinate(
    val x: Float,
    val y: Float,
    val isMade: Boolean,
    val isHomeTeam: Boolean,
    val description: String
)

@Immutable
data class DriveInfo(
    val teamAbbr: String,
    val teamColorHex: String?,
    val description: String,
    val playsCount: Int,
    val yards: Int,
    val timeElapsed: String,
    val yardLinePct: Float,
    val downDistanceText: String?
)

@Immutable
data class TeamScheduleInfo(
    val teamId: String,
    val league: SportLeague,
    val teamName: String,
    val teamAbbr: String,
    val logoUrl: String?,
    val colorHex: String?,
    val record: String,
    val standingSummary: String,
    val recentGames: List<TeamScheduleGame>,
    val upcomingGames: List<TeamScheduleGame>,
    val rosterPlayers: List<LineupPlayer> = emptyList(),
    val injuries: List<InjuryEntry> = emptyList()
)

@Immutable
data class MatchDetail(
    val match: MatchItem,
    val plays: List<PlayEvent>,
    val stats: List<TeamStatRow>,
    val leaders: List<GameLeader>,
    val videos: List<HighlightVideo>,
    val winProbHome: List<Float>,
    val attendance: String?,
    val officials: List<String> = emptyList(),
    val playerBoxScores: List<PlayerBoxScoreGroup> = emptyList(),
    val awayRecentForm: List<RecentFormGame> = emptyList(),
    val homeRecentForm: List<RecentFormGame> = emptyList(),
    val seasonSeriesSummary: String? = null,
    val headToHeadGames: List<HeadToHeadGame> = emptyList(),
    val injuries: List<InjuryEntry> = emptyList(),
    val awayLineup: List<LineupPlayer> = emptyList(),
    val homeLineup: List<LineupPlayer> = emptyList(),
    val predictor: MatchPredictorInfo? = null,
    val shotCoordinates: List<ShotCoordinate> = emptyList(),
    val weatherSummary: String? = null,
    val driveInfo: DriveInfo? = null
)

@Immutable
data class LeagueLeaderEntry(
    val rank: Int,
    val playerName: String,
    val position: String,
    val teamAbbr: String,
    val teamLogoUrl: String?,
    val teamColorHex: String?,
    val displayValue: String,
    val headshotUrl: String?,
    val headshotUrls: List<String> = emptyList(),
    val jerseyNumber: String? = null
)

@Immutable
data class LeagueLeaderGroup(
    val categoryName: String,
    val entries: List<LeagueLeaderEntry>
)

@Immutable
data class TeamRankingEntry(
    val rank: Int,
    val previousRank: Int,
    val teamId: String,
    val teamName: String,
    val teamAbbr: String,
    val logoUrl: String?,
    val record: String,
    val points: String
)

@Immutable
data class SavedNewsArticle(
    val articleId: String,
    val leagueId: String,
    val headline: String,
    val description: String,
    val imageUrl: String?,
    val articleUrl: String?,
    val videoUrl: String?,
    val publishedDisplay: String,
    val isVideo: Boolean,
    val savedAt: Long
)

@Immutable
data class UserMatchPick(
    val matchId: String,
    val leagueId: String,
    val matchTitle: String,
    val pickedTeamId: String,
    val pickedTeamAbbr: String,
    val result: String, // "PENDING", "WIN", "LOSS", "DRAW"
    val createdAt: Long
)

@Immutable
data class StandingRow(
    val rank: Int,
    val teamId: String,
    val teamName: String,
    val abbreviation: String,
    val logoUrl: String?,
    val played: String,
    val wins: String,
    val losses: String,
    val draws: String,
    val pointsOrPct: String,
    val streak: String,
    val note: String?
)

@Immutable
data class StandingGroup(
    val name: String,
    val rows: List<StandingRow>,
    val isSoccerTable: Boolean
)

@Immutable
data class NewsArticle(
    val id: String,
    val league: SportLeague,
    val headline: String,
    val description: String,
    val imageUrl: String?,
    val articleUrl: String?,
    val videoUrl: String?,
    val publishedDisplay: String,
    val isVideo: Boolean,
    val publishedMillis: Long = 0L
)

@Immutable
data class NewsTranslation(
    val headline: String,
    val description: String,
    val detectedSourceLang: String?,
    val targetLangCode: String
)

@Immutable
data class ScoreAlertEvent(
    val match: MatchItem,
    val title: String,
    val body: String,
    val type: AlertType
)

enum class AlertType(val label: String) {
    SCORE("得分快報"),
    LEAD_CHANGE("領先互換"),
    KICKOFF("即將開賽"),
    FINAL("終場比分"),
    TEST("測試推播")
}

@Immutable
data class AlertSettings(
    val notificationsEnabled: Boolean = true,
    val scoreAlerts: Boolean = true,
    val leadChangeAlerts: Boolean = true,
    val kickoffReminders: Boolean = true,
    val finalScoreAlerts: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val autoPollSeconds: Int = 15,
    val darkTheme: Boolean = true,
    val languageCode: String = "",
    val themeMode: String = "SYSTEM",
    val hideSpoilers: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val quietHoursEnabled: Boolean = false,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 7,
    val reminderLeadMinutes: Int = 30,
    val hideOdds: Boolean = false,
    val keepScreenOnLive: Boolean = false,
    val hideFinalScores: Boolean = false
)

@Immutable
data class FollowedMatch(
    val matchId: String,
    val leagueId: String,
    val title: String,
    val alertScoring: Boolean = true,
    val alertKickoff: Boolean = true,
    val alertFinal: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Immutable
data class FavoriteTeam(
    val teamKey: String,
    val teamId: String,
    val leagueId: String,
    val name: String,
    val abbreviation: String,
    val logoUrl: String?,
    val colorHex: String?,
    val createdAt: Long = System.currentTimeMillis()
)

@Immutable
data class TeamDirectoryEntry(
    val teamId: String,
    val league: SportLeague,
    val name: String,
    val shortName: String,
    val abbreviation: String,
    val logoUrl: String?,
    val colorHex: String?
) {
    val teamKey: String get() = "${league.id}_$teamId"
}

@Immutable
data class NotificationRecord(
    val id: Long = 0,
    val matchId: String,
    val leagueId: String,
    val title: String,
    val body: String,
    val type: AlertType,
    val timestamp: Long,
    val isRead: Boolean
)
