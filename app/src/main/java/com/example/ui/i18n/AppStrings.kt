package com.example.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AlertType
import com.example.data.model.SportCategory
import com.example.data.model.SportLeague
import java.util.Locale

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val googleTranslateCode: String
) {
    SYSTEM("", "系統 / System", "en"),
    ZH_TW("zh-TW", "繁體中文", "zh-TW"),
    ZH_CN("zh-CN", "简体中文", "zh-CN"),
    EN("en", "English", "en"),
    JA("ja", "日本語", "ja"),
    KO("ko", "한국어", "ko"),
    ES("es", "Español", "es");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SYSTEM

        fun resolve(code: String, deviceLocale: Locale = Locale.getDefault()): AppLanguage {
            val selected = fromCode(code)
            if (selected != SYSTEM) return selected
            val tag = deviceLocale.toLanguageTag().lowercase(Locale.ROOT)
            val lang = deviceLocale.language.lowercase(Locale.ROOT)
            val country = deviceLocale.country.uppercase(Locale.ROOT)
            return when {
                lang == "zh" && (country in setOf("CN", "SG") || tag.contains("hans")) -> ZH_CN
                lang == "zh" -> ZH_TW
                lang == "ja" -> JA
                lang == "ko" -> KO
                lang == "es" -> ES
                else -> EN
            }
        }
    }
}

@Immutable
data class AppStrings(
    val language: AppLanguage,
    val appName: String,
    val navScores: String,
    val navStandings: String,
    val navNews: String,
    val back: String,
    val close: String,
    val clear: String,
    val confirm: String,
    val cancel: String,
    val retry: String,
    val refresh: String,
    val searchCd: String,
    val settingsCd: String,
    val yesterday: String,
    val today: String,
    val tomorrow: String,
    val backToToday: String,
    val pickAnyDate: String,
    val liveCountFormat: String,
    val totalMatchesFormat: String,
    val searchPlaceholder: String,
    val allSportsAndLeagues: String,
    val followedChipPrefix: String,
    val statusAll: String,
    val statusLive: String,
    val statusUpcoming: String,
    val statusFinal: String,
    val sectionLive: String,
    val sectionUpcoming: String,
    val sectionFinal: String,
    val syncingSportsFormat: String,
    val cannotFetchScores: String,
    val noStatusLive: String,
    val noStatusUpcoming: String,
    val noStatusFinal: String,
    val noMatchingMatches: String,
    val backToAllScheduleHint: String,
    val showAllStatus: String,
    val noFollowedMatches: String,
    val noLeagueMatchesFormat: String,
    val followBellHint: String,
    val offseasonHint: String,
    val tryOtherFilterHint: String,
    val showAll: String,
    val allCountFormat: String,
    val sportsSheetHint: String,
    val badgeNewsOnly: String,
    val badgeOffseason: String,
    val matchFallbackLabel: String,
    val addFollowCd: String,
    val removeFollowCd: String,
    val upcomingStatusLabel: String,
    val finalStatusLabel: String,
    val teamsCountFormat: String,
    val loadingStandings: String,
    val cannotFetchStandings: String,
    val noStandingsYet: String,
    val tableTeam: String,
    val tablePlayed: String,
    val tableWins: String,
    val tableLosses: String,
    val tableDraws: String,
    val tablePts: String,
    val tableWinPct: String,
    val newsSubtitleAllFormat: String,
    val newsSubtitleLeagueFormat: String,
    val newsCountFormat: String,
    val loadingNews: String,
    val noNewsFound: String,
    val highlightsTitle: String,
    val videoNewsLabel: String,
    val readFullArticle: String,
    val translateFeedAction: String,
    val translateViaGoogle: String,
    val translatingViaGoogle: String,
    val showOriginalText: String,
    val showTranslatedText: String,
    val openInGoogleTranslateWeb: String,
    val googleTranslateAttributionFormat: String,
    val googleTranslateSimpleAttribution: String,
    val translateErrorHint: String,
    val streamErrorTitle: String,
    val streamErrorSubtitle: String,
    val closeVideoPlayerCd: String,
    val settingsTitle: String,
    val followedAndLogsSummaryFormat: String,
    val statusActive: String,
    val statusPaused: String,
    val allowSystemNotifications: String,
    val allowAction: String,
    val notificationsSectionTitle: String,
    val realtimeNotifications: String,
    val followedOnlyAlertsHint: String,
    val alertScoring: String,
    val alertLeadChange: String,
    val alertKickoff: String,
    val alertFinal: String,
    val sendTestPush: String,
    val languageSectionTitle: String,
    val languageSectionHint: String,
    val languageSystemOption: String,
    val appearanceSyncSectionTitle: String,
    val autoPollHint: String,
    val followedMatchesSectionTitle: String,
    val viewMatchCd: String,
    val unfollowCd: String,
    val notificationLogsTitle: String,
    val unreadFormat: String,
    val markAllRead: String,
    val noPushLogs: String,
    val shareScoreCd: String,
    val shareScoreChooser: String,
    val shareScorePrefix: String,
    val loadingMatchDetail: String,
    val cannotLoadMatchDetail: String,
    val tabOverview: String,
    val tabStats: String,
    val tabPlays: String,
    val watchLiveBtn: String,
    val winProbTitle: String,
    val leadersTitle: String,
    val noStatsYet: String,
    val noPlaysYet: String,
    val venueLabel: String,
    val attendanceLabel: String,
    val broadcastLabel: String,
    val openOfficialPage: String,
    val alertTypeScore: String,
    val alertTypeLeadChange: String,
    val alertTypeKickoff: String,
    val alertTypeFinal: String,
    val alertTypeTest: String,
    val awayRole: String,
    val homeRole: String,
    val tabLeaders: String,
    val scoringPlayBadge: String,
    val noLeadersYet: String,
    val noExtraInfoYet: String,
    val headlineLabel: String,
    val lineScoreTeam: String,
    val lineScoreTotal: String,
    val kickoffTimeLabel: String,
    val seriesRoundLabel: String,
    val oddsLabel: String,
    val officialsLabel: String,
    val latestPlayLabel: String,
    val viewAllArrow: String
) {
    fun alertTypeLabel(type: AlertType): String = when (type) {
        AlertType.SCORE -> alertTypeScore
        AlertType.LEAD_CHANGE -> alertTypeLeadChange
        AlertType.KICKOFF -> alertTypeKickoff
        AlertType.FINAL -> alertTypeFinal
        AlertType.TEST -> alertTypeTest
    }
}

private val ZhTwStrings = AppStrings(
    language = AppLanguage.ZH_TW,
    appName = "Sports Scores",
    navScores = "比分",
    navStandings = "戰績",
    navNews = "快訊",
    back = "返回上一頁",
    close = "關閉",
    clear = "清除",
    confirm = "確定",
    cancel = "取消",
    retry = "重試",
    refresh = "重新整理",
    searchCd = "搜尋賽事或球隊",
    settingsCd = "設定與通知",
    yesterday = "昨天",
    today = "今天",
    tomorrow = "明天",
    backToToday = "回到今天",
    pickAnyDate = "選擇任意日期",
    liveCountFormat = "%1\$s · %2\$d 場進行中",
    totalMatchesFormat = "%1\$s · 共 %2\$d 場",
    searchPlaceholder = "搜尋球隊、選手或聯賽",
    allSportsAndLeagues = "所有運動與聯賽",
    followedChipPrefix = "已關注",
    statusAll = "全部 %d",
    statusLive = "進行中 %d",
    statusUpcoming = "未開賽 %d",
    statusFinal = "已結束 %d",
    sectionLive = "進行中",
    sectionUpcoming = "即將開賽",
    sectionFinal = "已結束",
    syncingSportsFormat = "正在同步 %d 大運動即時賽況…",
    cannotFetchScores = "無法取得比分",
    noStatusLive = "目前無進行中賽事",
    noStatusUpcoming = "目前無未開賽賽事",
    noStatusFinal = "目前無已結束賽事",
    noMatchingMatches = "沒有符合的賽事",
    backToAllScheduleHint = "點選下方按鈕即可回到全部賽程",
    showAllStatus = "顯示全部狀態",
    noFollowedMatches = "尚未關注符合的賽事",
    noLeagueMatchesFormat = "%s 暫無賽事",
    followBellHint = "點擊任一賽事的鈴鐺即可加入關注",
    offseasonHint = "近期無排定賽程（可能為休賽季），試試切換其他運動或日期",
    tryOtherFilterHint = "試試切換其他聯賽或日期",
    showAll = "顯示全部",
    allCountFormat = "全部 (%d)",
    sportsSheetHint = "點選聯賽即可篩選；「快訊」僅新聞、「休」代表近期無賽程",
    badgeNewsOnly = "快訊",
    badgeOffseason = "休",
    matchFallbackLabel = "賽事",
    addFollowCd = "開啟即時推播",
    removeFollowCd = "取消即時推播",
    upcomingStatusLabel = "未開賽",
    finalStatusLabel = "已結束",
    teamsCountFormat = "%d 隊",
    loadingStandings = "正在載入即時戰績表…",
    cannotFetchStandings = "無法取得戰績榜",
    noStandingsYet = "目前尚無此聯賽戰績表",
    tableTeam = "球隊",
    tablePlayed = "賽",
    tableWins = "勝",
    tableLosses = "敗",
    tableDraws = "和",
    tablePts = "積分",
    tableWinPct = "勝率",
    newsSubtitleAllFormat = "%d 大運動精選快訊與影音",
    newsSubtitleLeagueFormat = "%s 快訊與影音",
    newsCountFormat = "%d 則",
    loadingNews = "正在載入最新快訊與影音…",
    noNewsFound = "暫時找不到相關新聞",
    highlightsTitle = "精彩影音",
    videoNewsLabel = "影音新聞",
    readFullArticle = "閱讀全文",
    translateFeedAction = "Google 翻譯本頁",
    translateViaGoogle = "透過 Google 翻譯",
    translatingViaGoogle = "正在透過 Google 翻譯…",
    showOriginalText = "顯示原文",
    showTranslatedText = "顯示譯文",
    openInGoogleTranslateWeb = "在 Google 翻譯開啟網頁",
    googleTranslateAttributionFormat = "由 Google 翻譯提供（%1\$s → %2\$s）",
    googleTranslateSimpleAttribution = "由 Google 翻譯提供",
    translateErrorHint = "無法連線翻譯服務，您可直接開啟 Google 翻譯網頁瀏覽",
    streamErrorTitle = "影片串流暫時無法播放",
    streamErrorSubtitle = "請確認網路連線或切換至其他直播頻道",
    closeVideoPlayerCd = "關閉影片播放器",
    settingsTitle = "設定與通知",
    followedAndLogsSummaryFormat = "關注 %1\$d 場 · 紀錄 %2\$d 則",
    statusActive = "推播運作中",
    statusPaused = "推播已暫停",
    allowSystemNotifications = "允許系統通知",
    allowAction = "允許",
    notificationsSectionTitle = "推播通知",
    realtimeNotifications = "即時通知",
    followedOnlyAlertsHint = "只會針對您按下鈴鐺關注的比賽發送以下提醒：",
    alertScoring = "得分",
    alertLeadChange = "逆轉",
    alertKickoff = "開賽",
    alertFinal = "終場",
    sendTestPush = "發送測試推播",
    languageSectionTitle = "語言",
    languageSectionHint = "立即切換介面語言與 Google 翻譯目標語言",
    languageSystemOption = "跟隨系統",
    appearanceSyncSectionTitle = "更新頻率與外觀",
    autoPollHint = "沒有進行中比賽時會自動減緩更新，幫您節省電量",
    followedMatchesSectionTitle = "已關注賽事通知",
    viewMatchCd = "查看賽事",
    unfollowCd = "取消關注",
    notificationLogsTitle = "通知紀錄",
    unreadFormat = "未讀 %d",
    markAllRead = "已讀",
    noPushLogs = "尚無推播紀錄",
    shareScoreCd = "分享賽事比分",
    shareScoreChooser = "分享比分",
    shareScorePrefix = "【Sports Scores】",
    loadingMatchDetail = "正在載入詳細賽況…",
    cannotLoadMatchDetail = "無法載入比賽詳情",
    tabOverview = "總覽",
    tabStats = "數據",
    tabPlays = "文字直播",
    watchLiveBtn = "觀看官方轉播",
    winProbTitle = "即時勝率走勢",
    leadersTitle = "本場焦點數據王",
    noStatsYet = "此賽事暫無詳細球隊數據",
    noPlaysYet = "尚無文字轉播紀錄",
    venueLabel = "場館",
    attendanceLabel = "觀眾人數",
    broadcastLabel = "轉播頻道",
    openOfficialPage = "前往官方賽事頁面",
    alertTypeScore = "得分快報",
    alertTypeLeadChange = "領先互換",
    alertTypeKickoff = "即將開賽",
    alertTypeFinal = "終場比分",
    alertTypeTest = "測試推播",
    awayRole = "客隊",
    homeRole = "主隊",
    tabLeaders = "球員",
    scoringPlayBadge = "得分",
    noLeadersYet = "尚無球員數據",
    noExtraInfoYet = "尚無額外場館與轉播資訊",
    headlineLabel = "賽事重點",
    lineScoreTeam = "隊伍",
    lineScoreTotal = "總",
    kickoffTimeLabel = "開賽時間",
    seriesRoundLabel = "系列賽 / 賽輪",
    oddsLabel = "盤口走勢",
    officialsLabel = "執法裁判",
    latestPlayLabel = "最新戰況",
    viewAllArrow = "查看全部"
)

private val ZhCnStrings = AppStrings(
    language = AppLanguage.ZH_CN,
    appName = "Sports Scores",
    navScores = "比分",
    navStandings = "战绩",
    navNews = "快讯",
    back = "返回上一页",
    close = "关闭",
    clear = "清除",
    confirm = "确定",
    cancel = "取消",
    retry = "重试",
    refresh = "刷新",
    searchCd = "搜索赛事或球队",
    settingsCd = "设置与通知",
    yesterday = "昨天",
    today = "今天",
    tomorrow = "明天",
    backToToday = "回到今天",
    pickAnyDate = "选择任意日期",
    liveCountFormat = "%1\$s · %2\$d 场进行中",
    totalMatchesFormat = "%1\$s · 共 %2\$d 场",
    searchPlaceholder = "搜索球队、选手或联赛",
    allSportsAndLeagues = "所有运动与联赛",
    followedChipPrefix = "已关注",
    statusAll = "全部 %d",
    statusLive = "进行中 %d",
    statusUpcoming = "未开赛 %d",
    statusFinal = "已结束 %d",
    sectionLive = "进行中",
    sectionUpcoming = "即将开赛",
    sectionFinal = "已结束",
    syncingSportsFormat = "正在同步 %d 大运动实时赛况…",
    cannotFetchScores = "无法获取比分",
    noStatusLive = "当前无进行中赛事",
    noStatusUpcoming = "当前无未开赛赛事",
    noStatusFinal = "当前无已结束赛事",
    noMatchingMatches = "没有符合的赛事",
    backToAllScheduleHint = "点击下方按钮即可返回全部赛程",
    showAllStatus = "显示全部状态",
    noFollowedMatches = "尚未关注符合的赛事",
    noLeagueMatchesFormat = "%s 暂无赛事",
    followBellHint = "点击任一赛事的铃铛即可加入关注",
    offseasonHint = "近期无排定赛程（可能为休赛期），试试切换其他运动或日期",
    tryOtherFilterHint = "试试切换其他联赛或日期",
    showAll = "显示全部",
    allCountFormat = "全部 (%d)",
    sportsSheetHint = "点选联赛即可筛选；「快讯」仅新闻、「休」代表近期无赛程",
    badgeNewsOnly = "快讯",
    badgeOffseason = "休",
    matchFallbackLabel = "赛事",
    addFollowCd = "开启实时推送",
    removeFollowCd = "取消实时推送",
    upcomingStatusLabel = "未开赛",
    finalStatusLabel = "已结束",
    teamsCountFormat = "%d 队",
    loadingStandings = "正在加载实时战绩榜…",
    cannotFetchStandings = "无法获取战绩榜",
    noStandingsYet = "当前暂无该联赛战绩表",
    tableTeam = "球队",
    tablePlayed = "赛",
    tableWins = "胜",
    tableLosses = "负",
    tableDraws = "平",
    tablePts = "积分",
    tableWinPct = "胜率",
    newsSubtitleAllFormat = "%d 大运动精选快讯与视频",
    newsSubtitleLeagueFormat = "%s 快讯与视频",
    newsCountFormat = "%d 篇",
    loadingNews = "正在加载最新快讯与视频…",
    noNewsFound = "暂时找不到相关新闻",
    highlightsTitle = "精彩视频",
    videoNewsLabel = "视频新闻",
    readFullArticle = "阅读原文",
    translateFeedAction = "Google 翻译本页",
    translateViaGoogle = "通过 Google 翻译",
    translatingViaGoogle = "正在通过 Google 翻译…",
    showOriginalText = "显示原文",
    showTranslatedText = "显示译文",
    openInGoogleTranslateWeb = "在 Google 翻译打开网页",
    googleTranslateAttributionFormat = "由 Google 翻译提供（%1\$s → %2\$s）",
    googleTranslateSimpleAttribution = "由 Google 翻译提供",
    translateErrorHint = "无法连接翻译服务，您可以直接打开 Google 翻译网页浏览",
    streamErrorTitle = "视频流暂时无法播放",
    streamErrorSubtitle = "请检查网络连接或切换其他频道",
    closeVideoPlayerCd = "关闭视频播放器",
    settingsTitle = "设置与通知",
    followedAndLogsSummaryFormat = "关注 %1\$d 场 · 记录 %2\$d 条",
    statusActive = "推送运行中",
    statusPaused = "推送已暂停",
    allowSystemNotifications = "允许系统通知",
    allowAction = "允许",
    notificationsSectionTitle = "推送通知",
    realtimeNotifications = "实时通知",
    followedOnlyAlertsHint = "只会针对您点亮铃铛关注的比赛发送以下提醒：",
    alertScoring = "得分",
    alertLeadChange = "反超",
    alertKickoff = "开赛",
    alertFinal = "终场",
    sendTestPush = "发送测试推送",
    languageSectionTitle = "语言",
    languageSectionHint = "立即切换界面语言与 Google 翻译目标语言",
    languageSystemOption = "跟随系统",
    appearanceSyncSectionTitle = "更新频率与外观",
    autoPollHint = "没有进行中比赛时会自动降低刷新频率以节省电量",
    followedMatchesSectionTitle = "已关注赛事通知",
    viewMatchCd = "查看赛事",
    unfollowCd = "取消关注",
    notificationLogsTitle = "通知记录",
    unreadFormat = "未读 %d",
    markAllRead = "已读",
    noPushLogs = "暂无推送记录",
    shareScoreCd = "分享赛事比分",
    shareScoreChooser = "分享比分",
    shareScorePrefix = "【Sports Scores】",
    loadingMatchDetail = "正在加载详细赛况…",
    cannotLoadMatchDetail = "无法加载比赛详情",
    tabOverview = "概览",
    tabStats = "数据",
    tabPlays = "文字直播",
    watchLiveBtn = "观看官方直播",
    winProbTitle = "实时胜率走势",
    leadersTitle = "本场焦点球员",
    noStatsYet = "该赛事暂无详细球队数据",
    noPlaysYet = "暂无文字直播记录",
    venueLabel = "场馆",
    attendanceLabel = "观众人数",
    broadcastLabel = "转播频道",
    openOfficialPage = "前往官方赛事页面",
    alertTypeScore = "得分快报",
    alertTypeLeadChange = "领先互换",
    alertTypeKickoff = "即将开赛",
    alertTypeFinal = "终场比分",
    alertTypeTest = "测试推送",
    awayRole = "客队",
    homeRole = "主队",
    tabLeaders = "球员",
    scoringPlayBadge = "得分",
    noLeadersYet = "暂无球员数据",
    noExtraInfoYet = "暂无额外场馆与转播信息",
    headlineLabel = "赛事重点",
    lineScoreTeam = "队伍",
    lineScoreTotal = "总",
    kickoffTimeLabel = "开赛时间",
    seriesRoundLabel = "系列赛 / 轮次",
    oddsLabel = "盘口走势",
    officialsLabel = "执法裁判",
    latestPlayLabel = "最新战况",
    viewAllArrow = "查看全部"
)

private val EnStrings = AppStrings(
    language = AppLanguage.EN,
    appName = "Sports Scores",
    navScores = "Scores",
    navStandings = "Standings",
    navNews = "News",
    back = "Back",
    close = "Close",
    clear = "Clear",
    confirm = "Confirm",
    cancel = "Cancel",
    retry = "Retry",
    refresh = "Refresh",
    searchCd = "Search matches or teams",
    settingsCd = "Settings & Notifications",
    yesterday = "Yesterday",
    today = "Today",
    tomorrow = "Tomorrow",
    backToToday = "Back to Today",
    pickAnyDate = "Pick a date",
    liveCountFormat = "%1\$s · %2\$d Live",
    totalMatchesFormat = "%1\$s · %2\$d Games",
    searchPlaceholder = "Search teams, players or leagues",
    allSportsAndLeagues = "All Sports & Leagues",
    followedChipPrefix = "Following",
    statusAll = "All %d",
    statusLive = "Live %d",
    statusUpcoming = "Upcoming %d",
    statusFinal = "Final %d",
    sectionLive = "Live Now",
    sectionUpcoming = "Upcoming",
    sectionFinal = "Final",
    syncingSportsFormat = "Syncing live action across %d sports…",
    cannotFetchScores = "Unable to load scores",
    noStatusLive = "No live games right now",
    noStatusUpcoming = "No upcoming games",
    noStatusFinal = "No finished games",
    noMatchingMatches = "No matching games",
    backToAllScheduleHint = "Tap below to view all scheduled games",
    showAllStatus = "Show All Statuses",
    noFollowedMatches = "No followed games match",
    noLeagueMatchesFormat = "No games for %s",
    followBellHint = "Tap the bell on any game to follow alerts",
    offseasonHint = "No scheduled games right now (offseason), try another league or date",
    tryOtherFilterHint = "Try switching to another league or date",
    showAll = "Show All",
    allCountFormat = "All (%d)",
    sportsSheetHint = "Tap a league to filter; \"News\" has articles only, \"Off\" means no current schedule",
    badgeNewsOnly = "News",
    badgeOffseason = "Off",
    matchFallbackLabel = "Match",
    addFollowCd = "Enable live alerts",
    removeFollowCd = "Disable live alerts",
    upcomingStatusLabel = "Upcoming",
    finalStatusLabel = "Final",
    teamsCountFormat = "%d Teams",
    loadingStandings = "Loading standings…",
    cannotFetchStandings = "Unable to load standings",
    noStandingsYet = "Standings unavailable for this league",
    tableTeam = "Team",
    tablePlayed = "P",
    tableWins = "W",
    tableLosses = "L",
    tableDraws = "D",
    tablePts = "PTS",
    tableWinPct = "PCT",
    newsSubtitleAllFormat = "Top stories & highlights across %d sports",
    newsSubtitleLeagueFormat = "%s news & highlights",
    newsCountFormat = "%d Stories",
    loadingNews = "Loading latest news & highlights…",
    noNewsFound = "No news articles found",
    highlightsTitle = "Highlights",
    videoNewsLabel = "Video Story",
    readFullArticle = "Read Full Article",
    translateFeedAction = "Google Translate Feed",
    translateViaGoogle = "Translate with Google",
    translatingViaGoogle = "Translating with Google…",
    showOriginalText = "Show Original",
    showTranslatedText = "Show Translation",
    openInGoogleTranslateWeb = "Open in Google Translate",
    googleTranslateAttributionFormat = "Translated by Google (%1\$s → %2\$s)",
    googleTranslateSimpleAttribution = "Translated by Google",
    translateErrorHint = "Could not connect to Google Translate. Open the web translator instead.",
    streamErrorTitle = "Video stream unavailable",
    streamErrorSubtitle = "Please check your connection or try another channel",
    closeVideoPlayerCd = "Close video player",
    settingsTitle = "Settings & Alerts",
    followedAndLogsSummaryFormat = "%1\$d Following · %2\$d Alerts",
    statusActive = "Alerts Active",
    statusPaused = "Alerts Paused",
    allowSystemNotifications = "Allow system notifications",
    allowAction = "Allow",
    notificationsSectionTitle = "Notifications",
    realtimeNotifications = "Live Notifications",
    followedOnlyAlertsHint = "Receive alerts for games you follow with the bell icon:",
    alertScoring = "Score",
    alertLeadChange = "Lead",
    alertKickoff = "Kickoff",
    alertFinal = "Final",
    sendTestPush = "Send Test Notification",
    languageSectionTitle = "Language",
    languageSectionHint = "Switch app UI language and Google Translate target",
    languageSystemOption = "System Default",
    appearanceSyncSectionTitle = "Refresh & Appearance",
    autoPollHint = "Refresh slows automatically when no games are live to save battery",
    followedMatchesSectionTitle = "Followed Match Alerts",
    viewMatchCd = "View match",
    unfollowCd = "Unfollow",
    notificationLogsTitle = "Alert History",
    unreadFormat = "%d Unread",
    markAllRead = "Mark Read",
    noPushLogs = "No notifications yet",
    shareScoreCd = "Share match score",
    shareScoreChooser = "Share Score",
    shareScorePrefix = "[Sports Scores] ",
    loadingMatchDetail = "Loading match details…",
    cannotLoadMatchDetail = "Unable to load match details",
    tabOverview = "Overview",
    tabStats = "Stats",
    tabPlays = "Play-by-Play",
    watchLiveBtn = "Watch Official Stream",
    winProbTitle = "Live Win Probability",
    leadersTitle = "Game Leaders",
    noStatsYet = "Team stats unavailable for this match",
    noPlaysYet = "No play-by-play updates yet",
    venueLabel = "Venue",
    attendanceLabel = "Attendance",
    broadcastLabel = "Broadcast",
    openOfficialPage = "Open Official Match Page",
    alertTypeScore = "Score Update",
    alertTypeLeadChange = "Lead Change",
    alertTypeKickoff = "Starting Soon",
    alertTypeFinal = "Final Score",
    alertTypeTest = "Test Alert",
    awayRole = "Away",
    homeRole = "Home",
    tabLeaders = "Leaders",
    scoringPlayBadge = "Score",
    noLeadersYet = "No player leaders yet",
    noExtraInfoYet = "No extra venue or broadcast info",
    headlineLabel = "Headline",
    lineScoreTeam = "Team",
    lineScoreTotal = "T",
    kickoffTimeLabel = "Start Time",
    seriesRoundLabel = "Series / Round",
    oddsLabel = "Odds / Line",
    officialsLabel = "Officials",
    latestPlayLabel = "Latest Play",
    viewAllArrow = "View All"
)

private val JaStrings = AppStrings(
    language = AppLanguage.JA,
    appName = "Sports Scores",
    navScores = "速報",
    navStandings = "順位表",
    navNews = "ニュース",
    back = "戻る",
    close = "閉じる",
    clear = "消去",
    confirm = "確定",
    cancel = "キャンセル",
    retry = "再試行",
    refresh = "更新",
    searchCd = "試合やチームを検索",
    settingsCd = "設定と通知",
    yesterday = "昨日",
    today = "今日",
    tomorrow = "明日",
    backToToday = "今日に戻る",
    pickAnyDate = "日付を選択",
    liveCountFormat = "%1\$s · %2\$d 試合ライブ中",
    totalMatchesFormat = "%1\$s · 全 %2\$d 試合",
    searchPlaceholder = "チーム・選手・リーグを検索",
    allSportsAndLeagues = "すべての競技とリーグ",
    followedChipPrefix = "フォロー中",
    statusAll = "すべて %d",
    statusLive = "ライブ %d",
    statusUpcoming = "予定 %d",
    statusFinal = "終了 %d",
    sectionLive = "ライブ中",
    sectionUpcoming = "開催予定",
    sectionFinal = "試合終了",
    syncingSportsFormat = "%d 競技のライブスコアを同期中…",
    cannotFetchScores = "スコアを取得できません",
    noStatusLive = "ライブ中の試合はありません",
    noStatusUpcoming = "予定されている試合はありません",
    noStatusFinal = "終了した試合はありません",
    noMatchingMatches = "一致する試合がありません",
    backToAllScheduleHint = "下のボタンで全日程に戻ります",
    showAllStatus = "すべて表示",
    noFollowedMatches = "フォロー中の該当試合はありません",
    noLeagueMatchesFormat = "%s の試合はありません",
    followBellHint = "ベルアイコンをタップして試合の通知をオンにできます",
    offseasonHint = "現在予定されている試合はありません。他の競技や日付をお試しください",
    tryOtherFilterHint = "他のリーグや日付をお試しください",
    showAll = "すべて表示",
    allCountFormat = "すべて (%d)",
    sportsSheetHint = "リーグをタップして絞り込み。「ニュース」は記事のみ、「休」は試合なし",
    badgeNewsOnly = "ニュース",
    badgeOffseason = "休",
    matchFallbackLabel = "試合",
    addFollowCd = "通知をオン",
    removeFollowCd = "通知をオフ",
    upcomingStatusLabel = "試合前",
    finalStatusLabel = "終了",
    teamsCountFormat = "%d チーム",
    loadingStandings = "順位表を読み込み中…",
    cannotFetchStandings = "順位表を取得できません",
    noStandingsYet = "このリーグの順位表はありません",
    tableTeam = "チーム",
    tablePlayed = "試",
    tableWins = "勝",
    tableLosses = "敗",
    tableDraws = "分",
    tablePts = "勝点",
    tableWinPct = "勝率",
    newsSubtitleAllFormat = "%d 競技の最新ニュースとハイライト",
    newsSubtitleLeagueFormat = "%s ニュース・動画",
    newsCountFormat = "%d 件",
    loadingNews = "最新ニュースと動画を読み込み中…",
    noNewsFound = "関連ニュースが見つかりません",
    highlightsTitle = "ハイライト動画",
    videoNewsLabel = "動画ニュース",
    readFullArticle = "全文を読む",
    translateFeedAction = "Google 翻訳で一覧訳",
    translateViaGoogle = "Google 翻訳で読む",
    translatingViaGoogle = "Google 翻訳で変換中…",
    showOriginalText = "原文を表示",
    showTranslatedText = "翻訳を表示",
    openInGoogleTranslateWeb = "Google 翻訳でウェブを開く",
    googleTranslateAttributionFormat = "Google 翻訳（%1\$s → %2\$s）",
    googleTranslateSimpleAttribution = "Google 翻訳による翻訳",
    translateErrorHint = "翻訳サービスに接続できません。ウェブ版 Google 翻訳をご利用ください",
    streamErrorTitle = "映像を再生できません",
    streamErrorSubtitle = "接続状況を確認するか、別のチャンネルをお試しください",
    closeVideoPlayerCd = "プレーヤーを閉じる",
    settingsTitle = "設定と通知",
    followedAndLogsSummaryFormat = "フォロー %1\$d 件 · 履歴 %2\$d 件",
    statusActive = "通知オン",
    statusPaused = "通知停止中",
    allowSystemNotifications = "システム通知を許可",
    allowAction = "許可",
    notificationsSectionTitle = "プッシュ通知",
    realtimeNotifications = "リアルタイム通知",
    followedOnlyAlertsHint = "ベルでフォローした試合の通知を受け取ります：",
    alertScoring = "得点",
    alertLeadChange = "逆転",
    alertKickoff = "開始",
    alertFinal = "終了",
    sendTestPush = "テスト通知を送信",
    languageSectionTitle = "言語",
    languageSectionHint = "アプリ表示と Google 翻訳の対象言語を切り替えます",
    languageSystemOption = "システム設定",
    appearanceSyncSectionTitle = "更新間隔と外観",
    autoPollHint = "ライブ試合がない時は自動で更新間隔を緩め、バッテリーを節約します",
    followedMatchesSectionTitle = "フォロー中の試合通知",
    viewMatchCd = "試合を見る",
    unfollowCd = "フォロー解除",
    notificationLogsTitle = "通知履歴",
    unreadFormat = "未読 %d",
    markAllRead = "既読にする",
    noPushLogs = "通知履歴はありません",
    shareScoreCd = "スコアを共有",
    shareScoreChooser = "スコアを共有",
    shareScorePrefix = "【Sports Scores】",
    loadingMatchDetail = "試合の詳細を読み込み中…",
    cannotLoadMatchDetail = "試合詳細を読み込めません",
    tabOverview = "概要",
    tabStats = "スタッツ",
    tabPlays = "テキスト速報",
    watchLiveBtn = "公式配信を見る",
    winProbTitle = "ライブ勝率推移",
    leadersTitle = "注目選手リーダー",
    noStatsYet = "チームスタッツはまだありません",
    noPlaysYet = "テキスト速報はまだありません",
    venueLabel = "会場",
    attendanceLabel = "観客数",
    broadcastLabel = "放送チャンネル",
    openOfficialPage = "公式試合ページを開く",
    alertTypeScore = "得点速報",
    alertTypeLeadChange = "リード交代",
    alertTypeKickoff = "まもなく開始",
    alertTypeFinal = "試合終了",
    alertTypeTest = "テスト通知",
    awayRole = "ビジター",
    homeRole = "ホーム",
    tabLeaders = "選手",
    scoringPlayBadge = "得点",
    noLeadersYet = "選手スタッツはまだありません",
    noExtraInfoYet = "会場・放送情報はありません",
    headlineLabel = "見出し",
    lineScoreTeam = "チーム",
    lineScoreTotal = "計",
    kickoffTimeLabel = "開始時刻",
    seriesRoundLabel = "シリーズ / ラウンド",
    oddsLabel = "オッズ",
    officialsLabel = "審判団",
    latestPlayLabel = "最新プレー",
    viewAllArrow = "すべて見る"
)

private val KoStrings = AppStrings(
    language = AppLanguage.KO,
    appName = "Sports Scores",
    navScores = "스코어",
    navStandings = "순위",
    navNews = "뉴스",
    back = "뒤로",
    close = "닫기",
    clear = "지우기",
    confirm = "확인",
    cancel = "취소",
    retry = "다시 시도",
    refresh = "새로고침",
    searchCd = "경기 또는 팀 검색",
    settingsCd = "설정 및 알림",
    yesterday = "어제",
    today = "오늘",
    tomorrow = "내일",
    backToToday = "오늘로 이동",
    pickAnyDate = "날짜 선택",
    liveCountFormat = "%1\$s · %2\$d경기 진행 중",
    totalMatchesFormat = "%1\$s · 총 %2\$d경기",
    searchPlaceholder = "팀, 선수 또는 리그 검색",
    allSportsAndLeagues = "모든 종목 및 리그",
    followedChipPrefix = "팔로우",
    statusAll = "전체 %d",
    statusLive = "진행 중 %d",
    statusUpcoming = "예정 %d",
    statusFinal = "종료 %d",
    sectionLive = "진행 중",
    sectionUpcoming = "예정된 경기",
    sectionFinal = "종료된 경기",
    syncingSportsFormat = "%d개 종목 실시간 스코어 동기화 중…",
    cannotFetchScores = "스코어를 불러올 수 없습니다",
    noStatusLive = "진행 중인 경기가 없습니다",
    noStatusUpcoming = "예정된 경기가 없습니다",
    noStatusFinal = "종료된 경기가 없습니다",
    noMatchingMatches = "일치하는 경기가 없습니다",
    backToAllScheduleHint = "아래 버튼을 눌러 전체 일정으로 돌아가세요",
    showAllStatus = "전체 상태 보기",
    noFollowedMatches = "팔로우한 경기가 없습니다",
    noLeagueMatchesFormat = "%s 경기 없음",
    followBellHint = "경기 카드의 종 아이콘을 눌러 알림을 받으세요",
    offseasonHint = "예정된 경기가 없습니다. 다른 리그나 날짜를 선택해 보세요",
    tryOtherFilterHint = "다른 리그나 날짜를 선택해 보세요",
    showAll = "전체 보기",
    allCountFormat = "전체 (%d)",
    sportsSheetHint = "리그를 탭하여 필터링하세요. '뉴스'는 기사 전용, '휴식'은 일정 없음입니다",
    badgeNewsOnly = "뉴스",
    badgeOffseason = "휴식",
    matchFallbackLabel = "경기",
    addFollowCd = "실시간 알림 켜기",
    removeFollowCd = "실시간 알림 끄기",
    upcomingStatusLabel = "예정",
    finalStatusLabel = "종료",
    teamsCountFormat = "%d팀",
    loadingStandings = "순위표 불러오는 중…",
    cannotFetchStandings = "순위표를 불러올 수 없습니다",
    noStandingsYet = "이 리그의 순위표가 없습니다",
    tableTeam = "팀",
    tablePlayed = "경기",
    tableWins = "승",
    tableLosses = "패",
    tableDraws = "무",
    tablePts = "승점",
    tableWinPct = "승률",
    newsSubtitleAllFormat = "%d개 종목 주요 뉴스 및 하이라이트",
    newsSubtitleLeagueFormat = "%s 뉴스 및 하이라이트",
    newsCountFormat = "%d건",
    loadingNews = "최신 뉴스와 영상을 불러오는 중…",
    noNewsFound = "관련 뉴스가 없습니다",
    highlightsTitle = "하이라이트 영상",
    videoNewsLabel = "영상 뉴스",
    readFullArticle = "원문 전체 보기",
    translateFeedAction = "Google 번역 적용",
    translateViaGoogle = "Google 번역으로 보기",
    translatingViaGoogle = "Google 번역 중…",
    showOriginalText = "원문 보기",
    showTranslatedText = "번역 보기",
    openInGoogleTranslateWeb = "Google 번역 웹페이지 열기",
    googleTranslateAttributionFormat = "Google 번역 제공 (%1\$s → %2\$s)",
    googleTranslateSimpleAttribution = "Google 번역 제공",
    translateErrorHint = "번역 서비스에 연결할 수 없습니다. Google 번역 웹페이지를 열어 보세요",
    streamErrorTitle = "영상을 재생할 수 없습니다",
    streamErrorSubtitle = "네트워크 연결을 확인하거나 다른 채널을 선택해 주세요",
    closeVideoPlayerCd = "영상 플레이어 닫기",
    settingsTitle = "설정 및 알림",
    followedAndLogsSummaryFormat = "팔로우 %1\$d경기 · 기록 %2\$d건",
    statusActive = "알림 켜짐",
    statusPaused = "알림 일시정지",
    allowSystemNotifications = "시스템 알림 허용",
    allowAction = "허용",
    notificationsSectionTitle = "푸시 알림",
    realtimeNotifications = "실시간 알림",
    followedOnlyAlertsHint = "종 아이콘으로 팔로우한 경기의 알림을 받습니다:",
    alertScoring = "득점",
    alertLeadChange = "역전",
    alertKickoff = "시작",
    alertFinal = "종료",
    sendTestPush = "테스트 알림 보내기",
    languageSectionTitle = "언어",
    languageSectionHint = "앱 표시 언어 및 Google 번역 대상 언어 변경",
    languageSystemOption = "시스템 기본값",
    appearanceSyncSectionTitle = "새로고침 및 화면",
    autoPollHint = "진행 중인 경기가 없으면 배터리를 절약하기 위해 주기를 자동으로 늦춥니다",
    followedMatchesSectionTitle = "팔로우한 경기 알림",
    viewMatchCd = "경기 보기",
    unfollowCd = "팔로우 취소",
    notificationLogsTitle = "알림 기록",
    unreadFormat = "읽지 않음 %d",
    markAllRead = "모두 읽음",
    noPushLogs = "알림 기록이 없습니다",
    shareScoreCd = "스코어 공유",
    shareScoreChooser = "스코어 공유",
    shareScorePrefix = "[Sports Scores] ",
    loadingMatchDetail = "경기 상세 정보 불러오는 중…",
    cannotLoadMatchDetail = "경기 정보를 불러올 수 없습니다",
    tabOverview = "요약",
    tabStats = "통계",
    tabPlays = "문자 중계",
    watchLiveBtn = "공식 중계 보기",
    winProbTitle = "실시간 승리 확률",
    leadersTitle = "주요 선수 기록",
    noStatsYet = "팀 통계가 아직 없습니다",
    noPlaysYet = "문자 중계 기록이 없습니다",
    venueLabel = "경기장",
    attendanceLabel = "관중",
    broadcastLabel = "중계 채널",
    openOfficialPage = "공식 경기 페이지 열기",
    alertTypeScore = "득점 속보",
    alertTypeLeadChange = "리드 교체",
    alertTypeKickoff = "곧 시작",
    alertTypeFinal = "최종 스코어",
    alertTypeTest = "테스트 알림",
    awayRole = "원정",
    homeRole = "홈",
    tabLeaders = "선수",
    scoringPlayBadge = "득점",
    noLeadersYet = "선수 기록이 없습니다",
    noExtraInfoYet = "경기장 및 중계 정보가 없습니다",
    headlineLabel = "주요 소식",
    lineScoreTeam = "팀",
    lineScoreTotal = "계",
    kickoffTimeLabel = "경기 시간",
    seriesRoundLabel = "시리즈 / 라운드",
    oddsLabel = "배당 / 라인",
    officialsLabel = "심판진",
    latestPlayLabel = "최근 플레이",
    viewAllArrow = "전체 보기"
)

private val EsStrings = AppStrings(
    language = AppLanguage.ES,
    appName = "Sports Scores",
    navScores = "Marcadores",
    navStandings = "Tabla",
    navNews = "Noticias",
    back = "Atrás",
    close = "Cerrar",
    clear = "Limpiar",
    confirm = "Confirmar",
    cancel = "Cancelar",
    retry = "Reintentar",
    refresh = "Actualizar",
    searchCd = "Buscar partidos o equipos",
    settingsCd = "Ajustes y notificaciones",
    yesterday = "Ayer",
    today = "Hoy",
    tomorrow = "Mañana",
    backToToday = "Volver a hoy",
    pickAnyDate = "Elegir fecha",
    liveCountFormat = "%1\$s · %2\$d en vivo",
    totalMatchesFormat = "%1\$s · %2\$d partidos",
    searchPlaceholder = "Buscar equipos, jugadores o ligas",
    allSportsAndLeagues = "Todos los deportes y ligas",
    followedChipPrefix = "Siguiendo",
    statusAll = "Todos %d",
    statusLive = "En vivo %d",
    statusUpcoming = "Próximos %d",
    statusFinal = "Final %d",
    sectionLive = "En vivo",
    sectionUpcoming = "Próximos",
    sectionFinal = "Finalizados",
    syncingSportsFormat = "Sincronizando %d deportes en vivo…",
    cannotFetchScores = "No se pudieron cargar los marcadores",
    noStatusLive = "No hay partidos en vivo",
    noStatusUpcoming = "No hay partidos próximos",
    noStatusFinal = "No hay partidos finalizados",
    noMatchingMatches = "Sin partidos coincidentes",
    backToAllScheduleHint = "Toca abajo para ver toda la jornada",
    showAllStatus = "Ver todos",
    noFollowedMatches = "Sin partidos seguidos",
    noLeagueMatchesFormat = "Sin partidos en %s",
    followBellHint = "Toca la campana en cualquier partido para seguirlo",
    offseasonHint = "No hay partidos programados ahora; prueba otra liga o fecha",
    tryOtherFilterHint = "Prueba cambiar de liga o fecha",
    showAll = "Ver todo",
    allCountFormat = "Todos (%d)",
    sportsSheetHint = "Toca una liga para filtrar; \"Noticias\" es solo prensa, \"Desc.\" sin calendario",
    badgeNewsOnly = "Noticias",
    badgeOffseason = "Desc.",
    matchFallbackLabel = "Partido",
    addFollowCd = "Activar alertas en vivo",
    removeFollowCd = "Desactivar alertas en vivo",
    upcomingStatusLabel = "Próximo",
    finalStatusLabel = "Final",
    teamsCountFormat = "%d equipos",
    loadingStandings = "Cargando clasificación…",
    cannotFetchStandings = "No se pudo cargar la tabla",
    noStandingsYet = "Clasificación no disponible",
    tableTeam = "Equipo",
    tablePlayed = "PJ",
    tableWins = "G",
    tableLosses = "P",
    tableDraws = "E",
    tablePts = "PTS",
    tableWinPct = "%",
    newsSubtitleAllFormat = "Noticias y resúmenes de %d deportes",
    newsSubtitleLeagueFormat = "Noticias de %s",
    newsCountFormat = "%d notas",
    loadingNews = "Cargando noticias y resúmenes…",
    noNewsFound = "No se encontraron noticias",
    highlightsTitle = "Resúmenes en video",
    videoNewsLabel = "Video",
    readFullArticle = "Leer artículo completo",
    translateFeedAction = "Traducir con Google",
    translateViaGoogle = "Traducir con Google",
    translatingViaGoogle = "Traduciendo con Google…",
    showOriginalText = "Ver original",
    showTranslatedText = "Ver traducción",
    openInGoogleTranslateWeb = "Abrir en Google Translate",
    googleTranslateAttributionFormat = "Traducido por Google (%1\$s → %2\$s)",
    googleTranslateSimpleAttribution = "Traducido por Google",
    translateErrorHint = "No se pudo conectar con Google Translate. Ábrelo en la web.",
    streamErrorTitle = "Transmisión no disponible",
    streamErrorSubtitle = "Revisa tu conexión o prueba otro canal",
    closeVideoPlayerCd = "Cerrar reproductor",
    settingsTitle = "Ajustes y alertas",
    followedAndLogsSummaryFormat = "%1\$d siguiendo · %2\$d alertas",
    statusActive = "Alertas activas",
    statusPaused = "Alertas en pausa",
    allowSystemNotifications = "Permitir notificaciones del sistema",
    allowAction = "Permitir",
    notificationsSectionTitle = "Notificaciones",
    realtimeNotifications = "Alertas en tiempo real",
    followedOnlyAlertsHint = "Recibe alertas de los partidos que sigues con la campana:",
    alertScoring = "Puntos",
    alertLeadChange = "Remontada",
    alertKickoff = "Inicio",
    alertFinal = "Final",
    sendTestPush = "Enviar notificación de prueba",
    languageSectionTitle = "Idioma",
    languageSectionHint = "Cambia el idioma de la app y el destino de Google Translate",
    languageSystemOption = "Sistema",
    appearanceSyncSectionTitle = "Frecuencia y apariencia",
    autoPollHint = "Cuando no hay partidos en vivo se reduce la frecuencia para ahorrar batería",
    followedMatchesSectionTitle = "Alertas por partido seguido",
    viewMatchCd = "Ver partido",
    unfollowCd = "Dejar de seguir",
    notificationLogsTitle = "Historial de alertas",
    unreadFormat = "%d sin leer",
    markAllRead = "Marcar leídas",
    noPushLogs = "Sin notificaciones todavía",
    shareScoreCd = "Compartir marcador",
    shareScoreChooser = "Compartir marcador",
    shareScorePrefix = "[Sports Scores] ",
    loadingMatchDetail = "Cargando detalles del partido…",
    cannotLoadMatchDetail = "No se pudieron cargar los detalles",
    tabOverview = "Resumen",
    tabStats = "Estadísticas",
    tabPlays = "Minuto a minuto",
    watchLiveBtn = "Ver transmisión oficial",
    winProbTitle = "Probabilidad de victoria en vivo",
    leadersTitle = "Líderes del partido",
    noStatsYet = "Estadísticas no disponibles",
    noPlaysYet = "Sin jugadas registradas todavía",
    venueLabel = "Estadio",
    attendanceLabel = "Asistencia",
    broadcastLabel = "Transmisión",
    openOfficialPage = "Abrir página oficial",
    alertTypeScore = "Anotación",
    alertTypeLeadChange = "Cambio de líder",
    alertTypeKickoff = "Por comenzar",
    alertTypeFinal = "Marcador final",
    alertTypeTest = "Prueba",
    awayRole = "Visitante",
    homeRole = "Local",
    tabLeaders = "Líderes",
    scoringPlayBadge = "Punto",
    noLeadersYet = "Sin líderes aún",
    noExtraInfoYet = "Sin información adicional",
    headlineLabel = "Titular",
    lineScoreTeam = "Equipo",
    lineScoreTotal = "T",
    kickoffTimeLabel = "Hora de inicio",
    seriesRoundLabel = "Serie / Ronda",
    oddsLabel = "Cuotas / Línea",
    officialsLabel = "Árbitros",
    latestPlayLabel = "Última jugada",
    viewAllArrow = "Ver todo"
)

fun stringsForLanguage(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ZH_TW -> ZhTwStrings
    AppLanguage.ZH_CN -> ZhCnStrings
    AppLanguage.EN -> EnStrings
    AppLanguage.JA -> JaStrings
    AppLanguage.KO -> KoStrings
    AppLanguage.ES -> EsStrings
    AppLanguage.SYSTEM -> stringsForLanguage(AppLanguage.resolve(AppLanguage.SYSTEM.code))
}

val LocalAppStrings = staticCompositionLocalOf { ZhTwStrings }

val appStrings: AppStrings
    @Composable
    @ReadOnlyComposable
    get() = LocalAppStrings.current

fun SportCategory.localizedLabel(lang: AppLanguage): String = when (lang) {
    AppLanguage.ZH_TW -> label
    AppLanguage.ZH_CN -> when (this) {
        SportCategory.ALL -> "全部"
        SportCategory.BASKETBALL -> "篮球"
        SportCategory.SOCCER -> "足球"
        SportCategory.BASEBALL -> "棒球"
        SportCategory.FOOTBALL -> "美式橄榄球"
        SportCategory.HOCKEY -> "冰球"
        SportCategory.TENNIS -> "网球"
        SportCategory.GOLF -> "高尔夫"
        SportCategory.MMA -> "综合格斗"
        SportCategory.RACING -> "赛车"
        SportCategory.VOLLEYBALL -> "排球"
        SportCategory.RUGBY -> "橄榄球"
        SportCategory.LACROSSE -> "棍网球"
        SportCategory.AQUATICS -> "水上・游泳"
        SportCategory.CRICKET -> "板球"
    }
    AppLanguage.EN -> when (this) {
        SportCategory.ALL -> "All"
        SportCategory.BASKETBALL -> "Basketball"
        SportCategory.SOCCER -> "Soccer"
        SportCategory.BASEBALL -> "Baseball"
        SportCategory.FOOTBALL -> "Football"
        SportCategory.HOCKEY -> "Hockey"
        SportCategory.TENNIS -> "Tennis"
        SportCategory.GOLF -> "Golf"
        SportCategory.MMA -> "MMA"
        SportCategory.RACING -> "Racing"
        SportCategory.VOLLEYBALL -> "Volleyball"
        SportCategory.RUGBY -> "Rugby"
        SportCategory.LACROSSE -> "Lacrosse"
        SportCategory.AQUATICS -> "Aquatics"
        SportCategory.CRICKET -> "Cricket"
    }
    AppLanguage.JA -> when (this) {
        SportCategory.ALL -> "すべて"
        SportCategory.BASKETBALL -> "バスケットボール"
        SportCategory.SOCCER -> "サッカー"
        SportCategory.BASEBALL -> "野球"
        SportCategory.FOOTBALL -> "アメフト"
        SportCategory.HOCKEY -> "アイスホッケー"
        SportCategory.TENNIS -> "テニス"
        SportCategory.GOLF -> "ゴルフ"
        SportCategory.MMA -> "総合格闘技"
        SportCategory.RACING -> "モータースポーツ"
        SportCategory.VOLLEYBALL -> "バレーボール"
        SportCategory.RUGBY -> "ラグビー"
        SportCategory.LACROSSE -> "ラクロス"
        SportCategory.AQUATICS -> "水泳・水球"
        SportCategory.CRICKET -> "クリケット"
    }
    AppLanguage.KO -> when (this) {
        SportCategory.ALL -> "전체"
        SportCategory.BASKETBALL -> "농구"
        SportCategory.SOCCER -> "축구"
        SportCategory.BASEBALL -> "야구"
        SportCategory.FOOTBALL -> "미식축구"
        SportCategory.HOCKEY -> "아이스하키"
        SportCategory.TENNIS -> "테니스"
        SportCategory.GOLF -> "골프"
        SportCategory.MMA -> "종합격투기"
        SportCategory.RACING -> "모터스포츠"
        SportCategory.VOLLEYBALL -> "배구"
        SportCategory.RUGBY -> "럭비"
        SportCategory.LACROSSE -> "라크로스"
        SportCategory.AQUATICS -> "수영·수구"
        SportCategory.CRICKET -> "크리켓"
    }
    AppLanguage.ES -> when (this) {
        SportCategory.ALL -> "Todos"
        SportCategory.BASKETBALL -> "Baloncesto"
        SportCategory.SOCCER -> "Fútbol"
        SportCategory.BASEBALL -> "Béisbol"
        SportCategory.FOOTBALL -> "Fútbol Am."
        SportCategory.HOCKEY -> "Hockey"
        SportCategory.TENNIS -> "Tenis"
        SportCategory.GOLF -> "Golf"
        SportCategory.MMA -> "MMA"
        SportCategory.RACING -> "Motor"
        SportCategory.VOLLEYBALL -> "Voleibol"
        SportCategory.RUGBY -> "Rugby"
        SportCategory.LACROSSE -> "Lacrosse"
        SportCategory.AQUATICS -> "Acuáticos"
        SportCategory.CRICKET -> "Críquet"
    }
    AppLanguage.SYSTEM -> localizedLabel(AppLanguage.resolve(AppLanguage.SYSTEM.code))
}

fun SportLeague.localizedShortName(lang: AppLanguage): String = when (lang) {
    AppLanguage.ZH_TW -> shortName
    AppLanguage.ZH_CN -> when (this) {
        SportLeague.ALL -> "全部"
        SportLeague.UCL -> "欧冠"
        SportLeague.UEL -> "欧联"
        SportLeague.FACUP -> "足总杯"
        SportLeague.DP_WORLD -> "欧巡"
        SportLeague.SWIMMING -> "游泳"
        SportLeague.NCAAM_WP -> "男水球"
        SportLeague.NCAAW_WP -> "女水球"
        SportLeague.LIGUE1 -> "法甲"
        SportLeague.LIGAMX -> "墨超"
        SportLeague.NCAAM_VB -> "NCAA男排"
        SportLeague.NCAAW_VB -> "NCAA女排"
        SportLeague.CPBL -> "中职"
        SportLeague.TW_SPORTS -> "台体"
        SportLeague.SAUDI_PRO -> "沙职"
        SportLeague.KLEAGUE2 -> "K2联赛"
        SportLeague.AFC_ASIAN_CUP -> "亚洲杯"
        SportLeague.AFCON -> "非洲杯"
        SportLeague.GOLD_CUP -> "金杯"
        SportLeague.COPA_AMERICA -> "美洲杯"
        SportLeague.LEAGUES_CUP -> "联赛杯"
        SportLeague.US_OPEN_CUP -> "美公杯"
        SportLeague.COPA_DO_BRASIL -> "巴西杯"
        SportLeague.UAE_PRO -> "阿联超"
        SportLeague.QATAR_SL -> "卡塔尔联"
        SportLeague.POLISH_EKSTR -> "波兰超"
        SportLeague.RUSSIAN_PL -> "俄超"
        SportLeague.UKRAINIAN_PL -> "乌超"
        SportLeague.ROMANIAN_L1 -> "罗甲"
        SportLeague.HUNGARIAN_NB1 -> "匈甲"
        SportLeague.CROATIAN_HNL -> "克甲"
        SportLeague.SERBIAN_SL -> "塞超"
        SportLeague.EGYPTIAN_PL -> "埃及超"
        SportLeague.ISRAELI_PL -> "以超"
        SportLeague.FRAUEN_BUND -> "德女足"
        SportLeague.SERIEA_WOMEN -> "意女足"
        SportLeague.COLLEGE_SOFTBALL -> "NCAA垒"
        SportLeague.SIX_NATIONS -> "六国赛"
        SportLeague.RUGBY_CHAMPIONSHIP -> "南橄赛"
        SportLeague.CHAMPIONS_CUP_RUGBY -> "欧橄冠"
        SportLeague.NCAA_FH -> "NCAA曲"
        SportLeague.NPB -> "日职"
        SportLeague.KBO -> "韩职"
        SportLeague.EASL -> "东超"
        SportLeague.B_LEAGUE -> "B联盟"
        SportLeague.TVL -> "企排"
        SportLeague.MULAN -> "木兰女足"
        SportLeague.NCAAM_LAX -> "NCAA男袋"
        SportLeague.NCAAW_LAX -> "NCAA女袋"
        SportLeague.RUGBY_WC -> "橄世界杯"
        SportLeague.MLR -> "MLR"
        SportLeague.ICC_CRICKET -> "ICC板球"
        SportLeague.AFC_CUP -> "亚足联杯"
        SportLeague.WCQ_AFC -> "亚足预"
        SportLeague.WCQ_UEFA -> "欧足预"
        SportLeague.WCQ_CONMEBOL -> "南美预"
        SportLeague.WCQ_CONCACAF -> "中北美预"
        SportLeague.WCQ_CAF -> "非洲预"
        SportLeague.EURO_QUALIFIERS -> "欧预赛"
        SportLeague.FIFA_FRIENDLY -> "国际友谊"
        SportLeague.WNATIONS_LEAGUE -> "女欧国联"
        SportLeague.WFA_CUP -> "女足总杯"
        SportLeague.COMMUNITY_SHIELD -> "社区盾"
        SportLeague.SUPERCOPA_ESP -> "西超杯"
        SportLeague.SUPERCOPPA_ITA -> "意超杯"
        SportLeague.DFL_SUPERCUP -> "德超杯"
        SportLeague.TROPHEE_CHAMP -> "法超杯"
        SportLeague.EURO_U21 -> "U21欧青"
        SportLeague.OLYMPIC_SOCCER -> "奥运足"
        SportLeague.TACA_PORTUGAL -> "葡杯"
        SportLeague.KNVB_BEKER -> "荷兰杯"
        SportLeague.TURKISH_CUP -> "土杯"
        SportLeague.BELGIAN_CUP -> "比杯"
        SportLeague.COPA_ARGENTINA -> "阿杯"
        SportLeague.NCAAM_SOCCER -> "NCAA男足"
        SportLeague.NCAAW_SOCCER -> "NCAA女足"
        else -> shortName
    }
    AppLanguage.EN -> when (this) {
        SportLeague.ALL -> "All"
        SportLeague.EPL -> "EPL"
        SportLeague.UCL -> "UCL"
        SportLeague.UEL -> "UEL"
        SportLeague.FACUP -> "FA Cup"
        SportLeague.DP_WORLD -> "DP World"
        SportLeague.SWIMMING -> "Swimming"
        SportLeague.NCAAM_WP -> "M Water Polo"
        SportLeague.NCAAW_WP -> "W Water Polo"
        SportLeague.LALIGA -> "LaLiga"
        SportLeague.SERIEA -> "Serie A"
        SportLeague.BUNDESLIGA -> "Bundesliga"
        SportLeague.LIGUE1 -> "Ligue 1"
        SportLeague.EREDIVISIE -> "Eredivisie"
        SportLeague.PRIMEIRA -> "Liga PT"
        SportLeague.LIGAMX -> "Liga MX"
        SportLeague.COLLEGE_HOCKEY -> "NCAA Hockey"
        SportLeague.NCAAB -> "NCAAM"
        SportLeague.NCAAW -> "NCAAW"
        SportLeague.COLLEGE_BASEBALL -> "NCAA BSB"
        SportLeague.NCAAW_VB -> "NCAA WVB"
        SportLeague.NCAAM_VB -> "NCAA MVB"
        SportLeague.CPBL -> "CPBL"
        SportLeague.TW_SPORTS -> "TW Sports"
        SportLeague.SAUDI_PRO -> "Saudi Pro"
        SportLeague.J2 -> "J2"
        SportLeague.J3 -> "J3"
        SportLeague.KLEAGUE2 -> "K League 2"
        SportLeague.AFC_ASIAN_CUP -> "Asian Cup"
        SportLeague.AFCON -> "AFCON"
        SportLeague.GOLD_CUP -> "Gold Cup"
        SportLeague.COPA_AMERICA -> "Copa América"
        SportLeague.LEAGUES_CUP -> "Leagues Cup"
        SportLeague.US_OPEN_CUP -> "US Open Cup"
        SportLeague.COPA_DO_BRASIL -> "Copa do Brasil"
        SportLeague.UAE_PRO -> "UAE Pro"
        SportLeague.QATAR_SL -> "Qatar SL"
        SportLeague.POLISH_EKSTR -> "Ekstraklasa"
        SportLeague.RUSSIAN_PL -> "RPL"
        SportLeague.UKRAINIAN_PL -> "UPL"
        SportLeague.ROMANIAN_L1 -> "Liga I"
        SportLeague.HUNGARIAN_NB1 -> "NB I"
        SportLeague.CROATIAN_HNL -> "HNL"
        SportLeague.SERBIAN_SL -> "SuperLiga"
        SportLeague.EGYPTIAN_PL -> "Egypt PL"
        SportLeague.ISRAELI_PL -> "Israel PL"
        SportLeague.FRAUEN_BUND -> "Frauen BL"
        SportLeague.SERIEA_WOMEN -> "Serie A W"
        SportLeague.NBL_AU -> "NBL"
        SportLeague.COLLEGE_SOFTBALL -> "NCAA SB"
        SportLeague.AFL -> "AFL"
        SportLeague.NASCAR_XFINITY -> "Xfinity"
        SportLeague.SIX_NATIONS -> "Six Nations"
        SportLeague.TOP_14 -> "Top 14"
        SportLeague.RUGBY_CHAMPIONSHIP -> "TRC"
        SportLeague.CHAMPIONS_CUP_RUGBY -> "EPCR"
        SportLeague.NCAA_FH -> "NCAA FH"
        SportLeague.NPB -> "NPB"
        SportLeague.KBO -> "KBO"
        SportLeague.EASL -> "EASL"
        SportLeague.B_LEAGUE -> "B.League"
        SportLeague.SBL -> "SBL"
        SportLeague.TVL -> "TVL"
        SportLeague.HBL -> "HBL"
        SportLeague.UBA -> "UBA"
        SportLeague.TPVL -> "TPVL"
        SportLeague.TFPL -> "TFPL"
        SportLeague.MULAN -> "Mulan"
        SportLeague.PLL -> "PLL"
        SportLeague.NLL -> "NLL"
        SportLeague.NCAAM_LAX -> "NCAAM Lax"
        SportLeague.NCAAW_LAX -> "NCAAW Lax"
        SportLeague.PWHL -> "PWHL"
        SportLeague.RUGBY_WC -> "RWC"
        SportLeague.MLR -> "MLR"
        SportLeague.ICC_CRICKET -> "ICC"
        SportLeague.AFC_CUP -> "AFC Cup"
        SportLeague.WCQ_AFC -> "WCQ AFC"
        SportLeague.WCQ_UEFA -> "WCQ UEFA"
        SportLeague.WCQ_CONMEBOL -> "WCQ SA"
        SportLeague.WCQ_CONCACAF -> "WCQ NA"
        SportLeague.WCQ_CAF -> "WCQ CAF"
        SportLeague.EURO_QUALIFIERS -> "Euro Qual."
        SportLeague.FIFA_FRIENDLY -> "Friendly"
        SportLeague.WNATIONS_LEAGUE -> "W Nations"
        SportLeague.WFA_CUP -> "W FA Cup"
        SportLeague.COMMUNITY_SHIELD -> "Shield"
        SportLeague.SUPERCOPA_ESP -> "Supercopa"
        SportLeague.SUPERCOPPA_ITA -> "Supercoppa"
        SportLeague.DFL_SUPERCUP -> "Supercup"
        SportLeague.TROPHEE_CHAMP -> "Trophée"
        SportLeague.EURO_U21 -> "Euro U21"
        SportLeague.OLYMPIC_SOCCER -> "Olympics"
        SportLeague.TACA_PORTUGAL -> "Taça PT"
        SportLeague.KNVB_BEKER -> "KNVB Cup"
        SportLeague.TURKISH_CUP -> "Turkish Cup"
        SportLeague.BELGIAN_CUP -> "Belgian Cup"
        SportLeague.COPA_ARGENTINA -> "Copa Arg."
        SportLeague.NCAAM_SOCCER -> "NCAAM SOC"
        SportLeague.NCAAW_SOCCER -> "NCAAW SOC"
        else -> shortName
    }
    AppLanguage.JA -> when (this) {
        SportLeague.ALL -> "すべて"
        SportLeague.EPL -> "プレミア"
        SportLeague.UCL -> "CL"
        SportLeague.UEL -> "EL"
        SportLeague.FACUP -> "FA杯"
        SportLeague.DP_WORLD -> "欧州ツアー"
        SportLeague.SWIMMING -> "水泳"
        SportLeague.NCAAM_WP -> "男子水球"
        SportLeague.NCAAW_WP -> "女子水球"
        SportLeague.LALIGA -> "ラ・リーガ"
        SportLeague.SERIEA -> "セリエA"
        SportLeague.BUNDESLIGA -> "ブンデス"
        SportLeague.LIGUE1 -> "リーグ・アン"
        SportLeague.EREDIVISIE -> "エール"
        SportLeague.PRIMEIRA -> "ポルトガル"
        SportLeague.LIGAMX -> "Liga MX"
        SportLeague.COLLEGE_HOCKEY -> "NCAAホッケー"
        SportLeague.NCAAB -> "NCAA男子"
        SportLeague.NCAAW -> "NCAA女子"
        SportLeague.COLLEGE_BASEBALL -> "NCAA野球"
        SportLeague.NCAAW_VB -> "NCAA女子バレ"
        SportLeague.NCAAM_VB -> "NCAA男子バレ"
        SportLeague.CPBL -> "CPBL"
        SportLeague.TW_SPORTS -> "台湾スポーツ"
        SportLeague.SAUDI_PRO -> "サウジPL"
        SportLeague.J2 -> "J2"
        SportLeague.J3 -> "J3"
        SportLeague.KLEAGUE2 -> "Kリーグ2"
        SportLeague.AFC_ASIAN_CUP -> "アジアカップ"
        SportLeague.AFCON -> "アフリカ杯"
        SportLeague.GOLD_CUP -> "ゴールド杯"
        SportLeague.COPA_AMERICA -> "コパ・アメリカ"
        SportLeague.LEAGUES_CUP -> "リーグス杯"
        SportLeague.US_OPEN_CUP -> "USオープン杯"
        SportLeague.COPA_DO_BRASIL -> "ブラジル杯"
        SportLeague.UAE_PRO -> "UAE PL"
        SportLeague.QATAR_SL -> "カタール"
        SportLeague.POLISH_EKSTR -> "ポーランド"
        SportLeague.RUSSIAN_PL -> "ロシアPL"
        SportLeague.UKRAINIAN_PL -> "ウクライナ"
        SportLeague.ROMANIAN_L1 -> "ルーマニア"
        SportLeague.HUNGARIAN_NB1 -> "ハンガリー"
        SportLeague.CROATIAN_HNL -> "クロアチア"
        SportLeague.SERBIAN_SL -> "セルビア"
        SportLeague.EGYPTIAN_PL -> "エジプト"
        SportLeague.ISRAELI_PL -> "イスラエル"
        SportLeague.FRAUEN_BUND -> "独女子"
        SportLeague.SERIEA_WOMEN -> "伊女子"
        SportLeague.NBL_AU -> "NBL"
        SportLeague.COLLEGE_SOFTBALL -> "NCAAソフト"
        SportLeague.AFL -> "AFL"
        SportLeague.NASCAR_XFINITY -> "Xfinity"
        SportLeague.SIX_NATIONS -> "シックスN"
        SportLeague.TOP_14 -> "Top 14"
        SportLeague.RUGBY_CHAMPIONSHIP -> "TRC"
        SportLeague.CHAMPIONS_CUP_RUGBY -> "欧州ラグビー"
        SportLeague.NCAA_FH -> "NCAAホッケー"
        SportLeague.NPB -> "NPB"
        SportLeague.KBO -> "KBO"
        SportLeague.EASL -> "EASL"
        SportLeague.B_LEAGUE -> "Bリーグ"
        SportLeague.SBL -> "SBL"
        SportLeague.TVL -> "TVL"
        SportLeague.HBL -> "HBL"
        SportLeague.UBA -> "UBA"
        SportLeague.TPVL -> "TPVL"
        SportLeague.TFPL -> "TFPL"
        SportLeague.MULAN -> "木蘭女子"
        SportLeague.PLL -> "PLL"
        SportLeague.NLL -> "NLL"
        SportLeague.NCAAM_LAX -> "NCAA男子ラクロス"
        SportLeague.NCAAW_LAX -> "NCAA女子ラクロス"
        SportLeague.PWHL -> "PWHL"
        SportLeague.RUGBY_WC -> "ラグビーWC"
        SportLeague.MLR -> "MLR"
        SportLeague.ICC_CRICKET -> "ICC"
        SportLeague.AFC_CUP -> "AFC杯"
        SportLeague.WCQ_AFC -> "W杯アジア予選"
        SportLeague.WCQ_UEFA -> "W杯欧州予選"
        SportLeague.WCQ_CONMEBOL -> "W杯南米予選"
        SportLeague.WCQ_CONCACAF -> "W杯北中米予選"
        SportLeague.WCQ_CAF -> "W杯アフリカ予選"
        SportLeague.EURO_QUALIFIERS -> "EURO予選"
        SportLeague.FIFA_FRIENDLY -> "親善試合"
        SportLeague.WNATIONS_LEAGUE -> "女子ネーションズ"
        SportLeague.WFA_CUP -> "女子FA杯"
        SportLeague.COMMUNITY_SHIELD -> "コミュニティシールド"
        SportLeague.SUPERCOPA_ESP -> "スーペルコパ"
        SportLeague.SUPERCOPPA_ITA -> "伊スーパー杯"
        SportLeague.DFL_SUPERCUP -> "独スーパー杯"
        SportLeague.TROPHEE_CHAMP -> "仏スーパー杯"
        SportLeague.EURO_U21 -> "U21 EURO"
        SportLeague.OLYMPIC_SOCCER -> "五輪サッカー"
        SportLeague.TACA_PORTUGAL -> "ポルトガル杯"
        SportLeague.KNVB_BEKER -> "KNVB杯"
        SportLeague.TURKISH_CUP -> "トルコ杯"
        SportLeague.BELGIAN_CUP -> "ベルギー杯"
        SportLeague.COPA_ARGENTINA -> "アルゼンチン杯"
        SportLeague.NCAAM_SOCCER -> "NCAA男子サッカー"
        SportLeague.NCAAW_SOCCER -> "NCAA女子サッカー"
        else -> shortName
    }
    AppLanguage.KO -> when (this) {
        SportLeague.ALL -> "전체"
        SportLeague.EPL -> "EPL"
        SportLeague.UCL -> "UCL"
        SportLeague.UEL -> "UEL"
        SportLeague.FACUP -> "FA컵"
        SportLeague.DP_WORLD -> "DP 월드"
        SportLeague.SWIMMING -> "수영"
        SportLeague.NCAAM_WP -> "남자 수구"
        SportLeague.NCAAW_WP -> "여자 수구"
        SportLeague.LALIGA -> "라리가"
        SportLeague.SERIEA -> "세리에 A"
        SportLeague.BUNDESLIGA -> "분데스"
        SportLeague.LIGUE1 -> "리그 1"
        SportLeague.EREDIVISIE -> "에레디비시"
        SportLeague.PRIMEIRA -> "프리메이라"
        SportLeague.LIGAMX -> "리가 MX"
        SportLeague.COLLEGE_HOCKEY -> "NCAA 하키"
        SportLeague.NCAAB -> "NCAA 남"
        SportLeague.NCAAW -> "NCAA 여"
        SportLeague.COLLEGE_BASEBALL -> "NCAA 야구"
        SportLeague.NCAAW_VB -> "NCAA 여배"
        SportLeague.NCAAM_VB -> "NCAA 남배"
        SportLeague.CPBL -> "CPBL"
        SportLeague.TW_SPORTS -> "대만 스포츠"
        SportLeague.SAUDI_PRO -> "사우디PL"
        SportLeague.J2 -> "J2"
        SportLeague.J3 -> "J3"
        SportLeague.KLEAGUE2 -> "K리그2"
        SportLeague.AFC_ASIAN_CUP -> "아시안컵"
        SportLeague.AFCON -> "아프리카컵"
        SportLeague.GOLD_CUP -> "골드컵"
        SportLeague.COPA_AMERICA -> "코파 아메리카"
        SportLeague.LEAGUES_CUP -> "리그스컵"
        SportLeague.US_OPEN_CUP -> "US 오픈컵"
        SportLeague.COPA_DO_BRASIL -> "브라질컵"
        SportLeague.UAE_PRO -> "UAE PL"
        SportLeague.QATAR_SL -> "카타르"
        SportLeague.POLISH_EKSTR -> "폴란드"
        SportLeague.RUSSIAN_PL -> "러시아PL"
        SportLeague.UKRAINIAN_PL -> "우크라이나"
        SportLeague.ROMANIAN_L1 -> "루마니아"
        SportLeague.HUNGARIAN_NB1 -> "헝가리"
        SportLeague.CROATIAN_HNL -> "크로아티아"
        SportLeague.SERBIAN_SL -> "세르비아"
        SportLeague.EGYPTIAN_PL -> "이집트"
        SportLeague.ISRAELI_PL -> "이스라엘"
        SportLeague.FRAUEN_BUND -> "독일 여자"
        SportLeague.SERIEA_WOMEN -> "이탈리아 여자"
        SportLeague.NBL_AU -> "NBL"
        SportLeague.COLLEGE_SOFTBALL -> "NCAA 소프트"
        SportLeague.AFL -> "AFL"
        SportLeague.NASCAR_XFINITY -> "Xfinity"
        SportLeague.SIX_NATIONS -> "식스네이션스"
        SportLeague.TOP_14 -> "Top 14"
        SportLeague.RUGBY_CHAMPIONSHIP -> "TRC"
        SportLeague.CHAMPIONS_CUP_RUGBY -> "유럽 럭비"
        SportLeague.NCAA_FH -> "NCAA 필드하키"
        SportLeague.NPB -> "NPB"
        SportLeague.KBO -> "KBO"
        SportLeague.EASL -> "EASL"
        SportLeague.B_LEAGUE -> "B리그"
        SportLeague.SBL -> "SBL"
        SportLeague.TVL -> "TVL"
        SportLeague.HBL -> "HBL"
        SportLeague.UBA -> "UBA"
        SportLeague.TPVL -> "TPVL"
        SportLeague.TFPL -> "TFPL"
        SportLeague.MULAN -> "무란 여자"
        SportLeague.PLL -> "PLL"
        SportLeague.NLL -> "NLL"
        SportLeague.NCAAM_LAX -> "NCAA 남자 라크로스"
        SportLeague.NCAAW_LAX -> "NCAA 여자 라크로스"
        SportLeague.PWHL -> "PWHL"
        SportLeague.RUGBY_WC -> "럭비 월드컵"
        SportLeague.MLR -> "MLR"
        SportLeague.ICC_CRICKET -> "ICC"
        SportLeague.AFC_CUP -> "AFC컵"
        SportLeague.WCQ_AFC -> "월드컵 아시아 예선"
        SportLeague.WCQ_UEFA -> "월드컵 유럽 예선"
        SportLeague.WCQ_CONMEBOL -> "월드컵 남미 예선"
        SportLeague.WCQ_CONCACAF -> "월드컵 북중미 예선"
        SportLeague.WCQ_CAF -> "월드컵 아프리카 예선"
        SportLeague.EURO_QUALIFIERS -> "유로 예선"
        SportLeague.FIFA_FRIENDLY -> "A매치 친선"
        SportLeague.WNATIONS_LEAGUE -> "여자 네이션스"
        SportLeague.WFA_CUP -> "여자 FA컵"
        SportLeague.COMMUNITY_SHIELD -> "커뮤니티 실드"
        SportLeague.SUPERCOPA_ESP -> "수페르코파"
        SportLeague.SUPERCOPPA_ITA -> "수페르코파 ITA"
        SportLeague.DFL_SUPERCUP -> "독일 슈퍼컵"
        SportLeague.TROPHEE_CHAMP -> "프랑스 슈퍼컵"
        SportLeague.EURO_U21 -> "U21 유로"
        SportLeague.OLYMPIC_SOCCER -> "올림픽 축구"
        SportLeague.TACA_PORTUGAL -> "포르투갈컵"
        SportLeague.KNVB_BEKER -> "KNVB컵"
        SportLeague.TURKISH_CUP -> "터키컵"
        SportLeague.BELGIAN_CUP -> "벨기에컵"
        SportLeague.COPA_ARGENTINA -> "아르헨티나컵"
        SportLeague.NCAAM_SOCCER -> "NCAA 남자축구"
        SportLeague.NCAAW_SOCCER -> "NCAA 여자축구"
        else -> shortName
    }
    AppLanguage.ES -> when (this) {
        SportLeague.ALL -> "Todos"
        SportLeague.EPL -> "Premier"
        SportLeague.UCL -> "UCL"
        SportLeague.UEL -> "UEL"
        SportLeague.FACUP -> "FA Cup"
        SportLeague.DP_WORLD -> "DP World"
        SportLeague.SWIMMING -> "Natación"
        SportLeague.NCAAM_WP -> "Waterpolo M"
        SportLeague.NCAAW_WP -> "Waterpolo F"
        SportLeague.LALIGA -> "LaLiga"
        SportLeague.SERIEA -> "Serie A"
        SportLeague.BUNDESLIGA -> "Bundesliga"
        SportLeague.LIGUE1 -> "Ligue 1"
        SportLeague.EREDIVISIE -> "Eredivisie"
        SportLeague.PRIMEIRA -> "Liga PT"
        SportLeague.LIGAMX -> "Liga MX"
        SportLeague.COLLEGE_HOCKEY -> "NCAA Hockey"
        SportLeague.NCAAB -> "NCAAM"
        SportLeague.NCAAW -> "NCAAW"
        SportLeague.COLLEGE_BASEBALL -> "NCAA Béisbol"
        SportLeague.NCAAW_VB -> "NCAA Vóley F"
        SportLeague.NCAAM_VB -> "NCAA Vóley M"
        SportLeague.CPBL -> "CPBL"
        SportLeague.TW_SPORTS -> "Taiwán"
        SportLeague.SAUDI_PRO -> "Saudi Pro"
        SportLeague.J2 -> "J2"
        SportLeague.J3 -> "J3"
        SportLeague.KLEAGUE2 -> "K League 2"
        SportLeague.AFC_ASIAN_CUP -> "Copa Asiática"
        SportLeague.AFCON -> "Copa África"
        SportLeague.GOLD_CUP -> "Copa Oro"
        SportLeague.COPA_AMERICA -> "Copa América"
        SportLeague.LEAGUES_CUP -> "Leagues Cup"
        SportLeague.US_OPEN_CUP -> "US Open Cup"
        SportLeague.COPA_DO_BRASIL -> "Copa Brasil"
        SportLeague.UAE_PRO -> "UAE Pro"
        SportLeague.QATAR_SL -> "Qatar SL"
        SportLeague.POLISH_EKSTR -> "Polonia"
        SportLeague.RUSSIAN_PL -> "Rusia PL"
        SportLeague.UKRAINIAN_PL -> "Ucrania"
        SportLeague.ROMANIAN_L1 -> "Rumanía"
        SportLeague.HUNGARIAN_NB1 -> "Hungría"
        SportLeague.CROATIAN_HNL -> "Croacia"
        SportLeague.SERBIAN_SL -> "Serbia"
        SportLeague.EGYPTIAN_PL -> "Egipto"
        SportLeague.ISRAELI_PL -> "Israel"
        SportLeague.FRAUEN_BUND -> "BL Femenina"
        SportLeague.SERIEA_WOMEN -> "Serie A F"
        SportLeague.NBL_AU -> "NBL"
        SportLeague.COLLEGE_SOFTBALL -> "NCAA Sóftbol"
        SportLeague.AFL -> "AFL"
        SportLeague.NASCAR_XFINITY -> "Xfinity"
        SportLeague.SIX_NATIONS -> "Seis Naciones"
        SportLeague.TOP_14 -> "Top 14"
        SportLeague.RUGBY_CHAMPIONSHIP -> "TRC"
        SportLeague.CHAMPIONS_CUP_RUGBY -> "EPCR"
        SportLeague.NCAA_FH -> "NCAA Hockey C."
        SportLeague.NPB -> "NPB"
        SportLeague.KBO -> "KBO"
        SportLeague.EASL -> "EASL"
        SportLeague.B_LEAGUE -> "B.League"
        SportLeague.SBL -> "SBL"
        SportLeague.TVL -> "TVL"
        SportLeague.HBL -> "HBL"
        SportLeague.UBA -> "UBA"
        SportLeague.TPVL -> "TPVL"
        SportLeague.TFPL -> "TFPL"
        SportLeague.MULAN -> "Liga Mulan"
        SportLeague.PLL -> "PLL"
        SportLeague.NLL -> "NLL"
        SportLeague.NCAAM_LAX -> "NCAAM Lax"
        SportLeague.NCAAW_LAX -> "NCAAW Lax"
        SportLeague.PWHL -> "PWHL"
        SportLeague.RUGBY_WC -> "Mundial Rugby"
        SportLeague.MLR -> "MLR"
        SportLeague.ICC_CRICKET -> "ICC"
        SportLeague.AFC_CUP -> "Copa AFC"
        SportLeague.WCQ_AFC -> "Elim. AFC"
        SportLeague.WCQ_UEFA -> "Elim. UEFA"
        SportLeague.WCQ_CONMEBOL -> "Elim. CONMEBOL"
        SportLeague.WCQ_CONCACAF -> "Elim. CONCACAF"
        SportLeague.WCQ_CAF -> "Elim. CAF"
        SportLeague.EURO_QUALIFIERS -> "Clasif. Euro"
        SportLeague.FIFA_FRIENDLY -> "Amistosos"
        SportLeague.WNATIONS_LEAGUE -> "Nations Fem."
        SportLeague.WFA_CUP -> "FA Cup Fem."
        SportLeague.COMMUNITY_SHIELD -> "Community Shield"
        SportLeague.SUPERCOPA_ESP -> "Supercopa ESP"
        SportLeague.SUPERCOPPA_ITA -> "Supercoppa ITA"
        SportLeague.DFL_SUPERCUP -> "Supercup GER"
        SportLeague.TROPHEE_CHAMP -> "Trophée FRA"
        SportLeague.EURO_U21 -> "Euro Sub-21"
        SportLeague.OLYMPIC_SOCCER -> "Juegos Olím."
        SportLeague.TACA_PORTUGAL -> "Taça PT"
        SportLeague.KNVB_BEKER -> "Copa KNVB"
        SportLeague.TURKISH_CUP -> "Copa Turquía"
        SportLeague.BELGIAN_CUP -> "Copa Bélgica"
        SportLeague.COPA_ARGENTINA -> "Copa Arg."
        SportLeague.NCAAM_SOCCER -> "NCAAM Fút."
        SportLeague.NCAAW_SOCCER -> "NCAAW Fút."
        else -> shortName
    }
    AppLanguage.SYSTEM -> localizedShortName(AppLanguage.resolve(AppLanguage.SYSTEM.code))
}

fun SportLeague.localizedDisplayName(lang: AppLanguage): String = when (lang) {
    AppLanguage.ZH_TW -> displayName
    AppLanguage.ZH_CN -> when (this) {
        SportLeague.ALL -> "全部"
        SportLeague.NBA -> "NBA 篮球"
        SportLeague.EPL -> "英超足球"
        SportLeague.UCL -> "欧冠联赛"
        SportLeague.UEL -> "欧联杯"
        SportLeague.FACUP -> "英格兰足总杯"
        SportLeague.F1 -> "F1 赛车"
        SportLeague.INDYCAR -> "IndyCar 赛车"
        SportLeague.NASCAR -> "NASCAR 赛车"
        SportLeague.UFC -> "UFC 格斗"
        SportLeague.PFL -> "PFL 格斗"
        SportLeague.ATP -> "ATP 网球"
        SportLeague.WTA -> "WTA 网球"
        SportLeague.PGA -> "PGA 高尔夫"
        SportLeague.LPGA -> "LPGA 高尔夫"
        SportLeague.DP_WORLD -> "欧巡高尔夫"
        SportLeague.LIV -> "LIV 高尔夫"
        SportLeague.SWIMMING -> "游泳快讯"
        SportLeague.WNBA -> "WNBA 篮球"
        SportLeague.NCAAB -> "NCAA 男篮"
        SportLeague.NCAAW -> "NCAA 女篮"
        SportLeague.COLLEGE_BASEBALL -> "NCAA 棒球"
        SportLeague.NCAAF -> "NCAA 美式橄榄球"
        SportLeague.NRL -> "NRL 橄榄球"
        SportLeague.TPBL -> "TPBL 职篮"
        SportLeague.CPBL -> "CPBL 中华职棒"
        SportLeague.PLG -> "P. LEAGUE+ 职篮"
        SportLeague.TW_SPORTS -> "台湾体育快讯"
        SportLeague.SAUDI_PRO -> "沙特职业联赛"
        SportLeague.J2 -> "J2 日乙足球"
        SportLeague.J3 -> "J3 日丙足球"
        SportLeague.KLEAGUE2 -> "K League 2 韩乙"
        SportLeague.AFC_ASIAN_CUP -> "亚洲杯足球"
        SportLeague.AFCON -> "非洲国家杯"
        SportLeague.GOLD_CUP -> "中北美金杯"
        SportLeague.COPA_AMERICA -> "美洲杯足球"
        SportLeague.LEAGUES_CUP -> "北美联赛杯"
        SportLeague.US_OPEN_CUP -> "美国公开杯"
        SportLeague.COPA_DO_BRASIL -> "巴西杯足球"
        SportLeague.UAE_PRO -> "阿联酋职业联赛"
        SportLeague.QATAR_SL -> "卡塔尔星级联赛"
        SportLeague.POLISH_EKSTR -> "波兰超联"
        SportLeague.RUSSIAN_PL -> "俄超足球"
        SportLeague.UKRAINIAN_PL -> "乌超足球"
        SportLeague.ROMANIAN_L1 -> "罗马尼亚甲组"
        SportLeague.HUNGARIAN_NB1 -> "匈牙利甲组"
        SportLeague.CROATIAN_HNL -> "克罗地亚甲组"
        SportLeague.SERBIAN_SL -> "塞尔维亚超联"
        SportLeague.EGYPTIAN_PL -> "埃及超联"
        SportLeague.ISRAELI_PL -> "以色列超联"
        SportLeague.FRAUEN_BUND -> "德甲女足联赛"
        SportLeague.SERIEA_WOMEN -> "意甲女足联赛"
        SportLeague.NBL_AU -> "NBL 澳洲职篮"
        SportLeague.COLLEGE_SOFTBALL -> "NCAA 垒球"
        SportLeague.AFL -> "AFL 澳式足球"
        SportLeague.NASCAR_XFINITY -> "NASCAR Xfinity"
        SportLeague.SIX_NATIONS -> "六国橄榄球锦标赛"
        SportLeague.TOP_14 -> "法国 Top 14 橄榄球"
        SportLeague.RUGBY_CHAMPIONSHIP -> "南半球橄榄球锦标赛"
        SportLeague.CHAMPIONS_CUP_RUGBY -> "欧洲橄榄球冠军杯"
        SportLeague.NCAA_FH -> "NCAA 曲棍球"
        SportLeague.NPB -> "NPB 日本职棒"
        SportLeague.KBO -> "KBO 韩国职棒"
        SportLeague.EASL -> "EASL 东亚超级联赛"
        SportLeague.B_LEAGUE -> "B.League 日本职篮"
        SportLeague.SBL -> "SBL 超级篮球联赛"
        SportLeague.TVL -> "企业排球联赛"
        SportLeague.HBL -> "HBL 高中篮球联赛"
        SportLeague.UBA -> "UBA 大专篮球联赛"
        SportLeague.TPVL -> "TPVL 台湾职排"
        SportLeague.TFPL -> "台湾企业甲级足球"
        SportLeague.MULAN -> "台湾木兰女足联赛"
        SportLeague.PLL -> "PLL 棍网球"
        SportLeague.NLL -> "NLL 室内棍网球"
        SportLeague.NCAAM_LAX -> "NCAA 男棍网球"
        SportLeague.NCAAW_LAX -> "NCAA 女棍网球"
        SportLeague.PWHL -> "PWHL 女子冰球"
        SportLeague.RUGBY_WC -> "世界杯橄榄球赛"
        SportLeague.MLR -> "MLR 美国职橄"
        SportLeague.ICC_CRICKET -> "ICC 国际板球赛"
        SportLeague.AFC_CUP -> "亚足联杯"
        SportLeague.WCQ_AFC -> "世足亚太资格赛"
        SportLeague.WCQ_UEFA -> "世足欧洲资格赛"
        SportLeague.WCQ_CONMEBOL -> "世足南美资格赛"
        SportLeague.WCQ_CONCACAF -> "世足中北美资格赛"
        SportLeague.WCQ_CAF -> "世足非洲资格赛"
        SportLeague.EURO_QUALIFIERS -> "欧洲杯资格赛"
        SportLeague.FIFA_FRIENDLY -> "国际足球友谊赛"
        SportLeague.WNATIONS_LEAGUE -> "女足欧洲国家联赛"
        SportLeague.WFA_CUP -> "英格兰女足总杯"
        SportLeague.COMMUNITY_SHIELD -> "英格兰社区盾"
        SportLeague.SUPERCOPA_ESP -> "西班牙超级杯"
        SportLeague.SUPERCOPPA_ITA -> "意大利超级杯"
        SportLeague.DFL_SUPERCUP -> "德国超级杯"
        SportLeague.TROPHEE_CHAMP -> "法国超级杯"
        SportLeague.EURO_U21 -> "U21 欧青赛"
        SportLeague.OLYMPIC_SOCCER -> "奥运足球赛"
        SportLeague.TACA_PORTUGAL -> "葡萄牙杯"
        SportLeague.KNVB_BEKER -> "荷兰杯"
        SportLeague.TURKISH_CUP -> "土耳其杯"
        SportLeague.BELGIAN_CUP -> "比利时杯"
        SportLeague.COPA_ARGENTINA -> "阿根廷杯"
        SportLeague.NCAAM_SOCCER -> "NCAA 男足"
        SportLeague.NCAAW_SOCCER -> "NCAA 女足"
        else -> displayName.replace("義甲", "意甲").replace("籃", "篮")
    }
    AppLanguage.EN -> when (this) {
        SportLeague.ALL -> "All"
        SportLeague.NBA -> "NBA Basketball"
        SportLeague.EPL -> "Premier League"
        SportLeague.MLB -> "MLB Baseball"
        SportLeague.UCL -> "UEFA Champions League"
        SportLeague.UEL -> "UEFA Europa League"
        SportLeague.FACUP -> "FA Cup"
        SportLeague.F1 -> "Formula 1"
        SportLeague.INDYCAR -> "IndyCar"
        SportLeague.NASCAR -> "NASCAR"
        SportLeague.UFC -> "UFC MMA"
        SportLeague.PFL -> "PFL MMA"
        SportLeague.ATP -> "ATP Tennis"
        SportLeague.WTA -> "WTA Tennis"
        SportLeague.PGA -> "PGA Tour Golf"
        SportLeague.LPGA -> "LPGA Golf"
        SportLeague.DP_WORLD -> "DP World Tour"
        SportLeague.LIV -> "LIV Golf"
        SportLeague.SWIMMING -> "Swimming News"
        SportLeague.NCAAM_WP -> "NCAA Men's Water Polo"
        SportLeague.NCAAW_WP -> "NCAA Women's Water Polo"
        SportLeague.LALIGA -> "LaLiga"
        SportLeague.SERIEA -> "Serie A"
        SportLeague.BUNDESLIGA -> "Bundesliga"
        SportLeague.LIGUE1 -> "Ligue 1"
        SportLeague.EREDIVISIE -> "Eredivisie"
        SportLeague.PRIMEIRA -> "Primeira Liga"
        SportLeague.MLS -> "MLS"
        SportLeague.LIGAMX -> "Liga MX"
        SportLeague.NWSL -> "NWSL"
        SportLeague.NFL -> "NFL Football"
        SportLeague.NHL -> "NHL Hockey"
        SportLeague.COLLEGE_HOCKEY -> "NCAA Hockey"
        SportLeague.WNBA -> "WNBA"
        SportLeague.NCAAB -> "NCAA Men's Basketball"
        SportLeague.NCAAW -> "NCAA Women's Basketball"
        SportLeague.NCAAF -> "NCAA Football"
        SportLeague.COLLEGE_BASEBALL -> "NCAA Baseball"
        SportLeague.NCAAW_VB -> "NCAA Women's Volleyball"
        SportLeague.NCAAM_VB -> "NCAA Men's Volleyball"
        SportLeague.NRL -> "NRL Rugby"
        SportLeague.TPBL -> "TPBL Basketball"
        SportLeague.CPBL -> "CPBL Baseball"
        SportLeague.PLG -> "P. LEAGUE+"
        SportLeague.TW_SPORTS -> "Taiwan Sports"
        SportLeague.SAUDI_PRO -> "Saudi Pro League"
        SportLeague.J2 -> "J2 League"
        SportLeague.J3 -> "J3 League"
        SportLeague.KLEAGUE2 -> "K League 2"
        SportLeague.AFC_ASIAN_CUP -> "AFC Asian Cup"
        SportLeague.AFCON -> "Africa Cup of Nations"
        SportLeague.GOLD_CUP -> "CONCACAF Gold Cup"
        SportLeague.COPA_AMERICA -> "Copa América"
        SportLeague.LEAGUES_CUP -> "Leagues Cup"
        SportLeague.US_OPEN_CUP -> "U.S. Open Cup"
        SportLeague.COPA_DO_BRASIL -> "Copa do Brasil"
        SportLeague.UAE_PRO -> "UAE Pro League"
        SportLeague.QATAR_SL -> "Qatar Stars League"
        SportLeague.POLISH_EKSTR -> "Ekstraklasa"
        SportLeague.RUSSIAN_PL -> "Russian Premier League"
        SportLeague.UKRAINIAN_PL -> "Ukrainian Premier League"
        SportLeague.ROMANIAN_L1 -> "Romanian Liga I"
        SportLeague.HUNGARIAN_NB1 -> "Hungarian NB I"
        SportLeague.CROATIAN_HNL -> "Croatian HNL"
        SportLeague.SERBIAN_SL -> "Serbian SuperLiga"
        SportLeague.EGYPTIAN_PL -> "Egyptian Premier League"
        SportLeague.ISRAELI_PL -> "Israeli Premier League"
        SportLeague.FRAUEN_BUND -> "Frauen-Bundesliga"
        SportLeague.SERIEA_WOMEN -> "Serie A Women"
        SportLeague.NBL_AU -> "NBL Australia"
        SportLeague.COLLEGE_SOFTBALL -> "NCAA Softball"
        SportLeague.AFL -> "AFL"
        SportLeague.NASCAR_XFINITY -> "NASCAR Xfinity Series"
        SportLeague.SIX_NATIONS -> "Six Nations Rugby"
        SportLeague.TOP_14 -> "Top 14 Rugby"
        SportLeague.RUGBY_CHAMPIONSHIP -> "The Rugby Championship"
        SportLeague.CHAMPIONS_CUP_RUGBY -> "European Rugby Champions Cup"
        SportLeague.NCAA_FH -> "NCAA Field Hockey"
        SportLeague.NPB -> "NPB Baseball"
        SportLeague.KBO -> "KBO Baseball"
        SportLeague.EASL -> "East Asia Super League"
        SportLeague.B_LEAGUE -> "B.League Basketball"
        SportLeague.SBL -> "SBL Taiwan"
        SportLeague.TVL -> "Top Volleyball League"
        SportLeague.HBL -> "HBL High School Basketball"
        SportLeague.UBA -> "UBA University Basketball"
        SportLeague.TPVL -> "TPVL Pro Volleyball"
        SportLeague.TFPL -> "Taiwan Football Premier League"
        SportLeague.MULAN -> "Taiwan Mulan Football League"
        SportLeague.PLL -> "Premier Lacrosse League"
        SportLeague.NLL -> "National Lacrosse League"
        SportLeague.NCAAM_LAX -> "NCAA Men's Lacrosse"
        SportLeague.NCAAW_LAX -> "NCAA Women's Lacrosse"
        SportLeague.PWHL -> "PWHL Women's Hockey"
        SportLeague.RUGBY_WC -> "Rugby World Cup"
        SportLeague.MLR -> "Major League Rugby"
        SportLeague.ICC_CRICKET -> "ICC International Cricket"
        SportLeague.AFC_CUP -> "AFC Champions League Two"
        SportLeague.WCQ_AFC -> "FIFA World Cup Qualifiers AFC"
        SportLeague.WCQ_UEFA -> "FIFA World Cup Qualifiers UEFA"
        SportLeague.WCQ_CONMEBOL -> "FIFA World Cup Qualifiers CONMEBOL"
        SportLeague.WCQ_CONCACAF -> "FIFA World Cup Qualifiers CONCACAF"
        SportLeague.WCQ_CAF -> "FIFA World Cup Qualifiers CAF"
        SportLeague.EURO_QUALIFIERS -> "UEFA Euro Qualifiers"
        SportLeague.FIFA_FRIENDLY -> "International Friendlies"
        SportLeague.WNATIONS_LEAGUE -> "UEFA Women's Nations League"
        SportLeague.WFA_CUP -> "Women's FA Cup"
        SportLeague.COMMUNITY_SHIELD -> "FA Community Shield"
        SportLeague.SUPERCOPA_ESP -> "Supercopa de España"
        SportLeague.SUPERCOPPA_ITA -> "Supercoppa Italiana"
        SportLeague.DFL_SUPERCUP -> "DFL-Supercup"
        SportLeague.TROPHEE_CHAMP -> "Trophée des Champions"
        SportLeague.EURO_U21 -> "UEFA Euro U21"
        SportLeague.OLYMPIC_SOCCER -> "Olympic Soccer"
        SportLeague.TACA_PORTUGAL -> "Taça de Portugal"
        SportLeague.KNVB_BEKER -> "KNVB Cup"
        SportLeague.TURKISH_CUP -> "Turkish Cup"
        SportLeague.BELGIAN_CUP -> "Belgian Cup"
        SportLeague.COPA_ARGENTINA -> "Copa Argentina"
        SportLeague.NCAAM_SOCCER -> "NCAA Men's Soccer"
        SportLeague.NCAAW_SOCCER -> "NCAA Women's Soccer"
        else -> displayName
    }
    AppLanguage.JA -> when (this) {
        SportLeague.ALL -> "すべて"
        SportLeague.NBA -> "NBA バスケ"
        SportLeague.EPL -> "プレミアリーグ"
        SportLeague.MLB -> "MLB 野球"
        SportLeague.UCL -> "UEFA チャンピオンズリーグ"
        SportLeague.UEL -> "UEFA ヨーロッパリーグ"
        SportLeague.FACUP -> "FA カップ"
        SportLeague.F1 -> "F1"
        SportLeague.SWIMMING -> "水泳ニュース"
        SportLeague.LALIGA -> "ラ・リーガ"
        SportLeague.SERIEA -> "セリエA"
        SportLeague.BUNDESLIGA -> "ブンデスリーガ"
        SportLeague.LIGUE1 -> "リーグ・アン"
        SportLeague.NRL -> "NRL ラグビー"
        SportLeague.TPBL -> "TPBL バスケ"
        SportLeague.CPBL -> "CPBL 台湾プロ野球"
        SportLeague.PLG -> "P. LEAGUE+ バスケ"
        SportLeague.TW_SPORTS -> "台湾スポーツ速報"
        SportLeague.SAUDI_PRO -> "サウジプロリーグ"
        SportLeague.J2 -> "J2リーグ"
        SportLeague.J3 -> "J3リーグ"
        SportLeague.KLEAGUE2 -> "Kリーグ2"
        SportLeague.AFC_ASIAN_CUP -> "AFC アジアカップ"
        SportLeague.AFCON -> "アフリカネイションズカップ"
        SportLeague.GOLD_CUP -> "CONCACAF ゴールドカップ"
        SportLeague.COPA_AMERICA -> "コパ・アメリカ"
        SportLeague.LEAGUES_CUP -> "リーグス・カップ"
        SportLeague.US_OPEN_CUP -> "USオープンカップ"
        SportLeague.COPA_DO_BRASIL -> "コパ・ド・ブラジル"
        SportLeague.FRAUEN_BUND -> "女子ブンデスリーガ"
        SportLeague.SERIEA_WOMEN -> "セリエA女子"
        SportLeague.NBL_AU -> "NBL バスケ"
        SportLeague.AFL -> "AFL オーストラリアンフットボール"
        SportLeague.SIX_NATIONS -> "シックス・ネイションズ"
        SportLeague.TOP_14 -> "トップ14 ラグビー"
        SportLeague.RUGBY_CHAMPIONSHIP -> "ザ・ラグビーチャンピオンシップ"
        SportLeague.NPB -> "NPB プロ野球"
        SportLeague.KBO -> "KBO 韓国プロ野球"
        SportLeague.EASL -> "EASL 東アジアスーパーリーグ"
        SportLeague.B_LEAGUE -> "B.LEAGUE バスケ"
        SportLeague.SBL -> "SBL 台湾"
        SportLeague.TVL -> "TVL 台湾企業バレー"
        SportLeague.HBL -> "HBL 台湾高校バスケ"
        SportLeague.UBA -> "UBA 台湾大学バスケ"
        SportLeague.TPVL -> "TPVL 台湾プロバレー"
        SportLeague.TFPL -> "台湾社会人サッカー"
        SportLeague.MULAN -> "台湾木蘭女子サッカー"
        SportLeague.PLL -> "PLL ラクロス"
        SportLeague.NLL -> "NLL インドアラクロス"
        SportLeague.PWHL -> "PWHL 女子アイスホッケー"
        SportLeague.RUGBY_WC -> "ラグビーワールドカップ"
        SportLeague.MLR -> "MLR 米国ラグビー"
        SportLeague.ICC_CRICKET -> "ICC 国際クリケット"
        SportLeague.AFC_CUP -> "AFC カップ"
        SportLeague.FIFA_FRIENDLY -> "国際親善試合"
        SportLeague.COMMUNITY_SHIELD -> "コミュニティ・シールド"
        else -> localizedShortName(AppLanguage.JA)
    }
    AppLanguage.KO -> when (this) {
        SportLeague.ALL -> "전체"
        SportLeague.NBA -> "NBA 농구"
        SportLeague.EPL -> "프리미어리그"
        SportLeague.MLB -> "MLB 야구"
        SportLeague.UCL -> "UEFA 챔피언스리그"
        SportLeague.UEL -> "UEFA 유로파리그"
        SportLeague.FACUP -> "FA 컵"
        SportLeague.SWIMMING -> "수영 뉴스"
        SportLeague.LALIGA -> "라리가"
        SportLeague.SERIEA -> "세리에 A"
        SportLeague.BUNDESLIGA -> "분데스리가"
        SportLeague.LIGUE1 -> "리그 1"
        SportLeague.NRL -> "NRL 럭비"
        SportLeague.TPBL -> "TPBL 농구"
        SportLeague.CPBL -> "CPBL 대만 프로야구"
        SportLeague.PLG -> "P. LEAGUE+ 농구"
        SportLeague.TW_SPORTS -> "대만 스포츠 속보"
        SportLeague.SAUDI_PRO -> "사우디 프로리그"
        SportLeague.J2 -> "J2리그"
        SportLeague.J3 -> "J3리그"
        SportLeague.KLEAGUE2 -> "K리그2"
        SportLeague.AFC_ASIAN_CUP -> "AFC 아시안컵"
        SportLeague.AFCON -> "아프리카 네이션스컵"
        SportLeague.GOLD_CUP -> "CONCACAF 골드컵"
        SportLeague.COPA_AMERICA -> "코파 아메리카"
        SportLeague.LEAGUES_CUP -> "리그스컵"
        SportLeague.US_OPEN_CUP -> "US 오픈컵"
        SportLeague.COPA_DO_BRASIL -> "코파 두 브라질"
        SportLeague.NBL_AU -> "NBL 호주 농구"
        SportLeague.AFL -> "AFL 호주식 축구"
        SportLeague.SIX_NATIONS -> "식스 네이션스 럭비"
        SportLeague.TOP_14 -> "프랑스 Top 14 럭비"
        SportLeague.NPB -> "NPB 일본 프로야구"
        SportLeague.KBO -> "KBO 한국 프로야구"
        SportLeague.EASL -> "EASL 동아시아 슈퍼리그"
        SportLeague.B_LEAGUE -> "B.LEAGUE 일본 농구"
        SportLeague.SBL -> "SBL 대만"
        SportLeague.TVL -> "TVL 대만 배구"
        SportLeague.HBL -> "HBL 대만 고교 농구"
        SportLeague.UBA -> "UBA 대만 대학 농구"
        SportLeague.TPVL -> "TPVL 대만 프로 배구"
        SportLeague.TFPL -> "대만 프리미어 축구"
        SportLeague.MULAN -> "대만 무란 여자 축구"
        SportLeague.PLL -> "PLL 라크로스"
        SportLeague.NLL -> "NLL 인도어 라크로스"
        SportLeague.PWHL -> "PWHL 여자 아이스하키"
        SportLeague.RUGBY_WC -> "럭비 월드컵"
        SportLeague.MLR -> "MLR 미국 럭비"
        SportLeague.ICC_CRICKET -> "ICC 국제 크리켓"
        SportLeague.AFC_CUP -> "AFC 컵"
        SportLeague.FIFA_FRIENDLY -> "A매치 친선경기"
        SportLeague.COMMUNITY_SHIELD -> "FA 커뮤니티 실드"
        else -> localizedShortName(AppLanguage.KO)
    }
    AppLanguage.ES -> when (this) {
        SportLeague.ALL -> "Todos"
        SportLeague.NBA -> "NBA Baloncesto"
        SportLeague.EPL -> "Premier League"
        SportLeague.MLB -> "MLB Béisbol"
        SportLeague.UCL -> "UEFA Champions League"
        SportLeague.UEL -> "UEFA Europa League"
        SportLeague.FACUP -> "FA Cup"
        SportLeague.SWIMMING -> "Noticias de Natación"
        SportLeague.LALIGA -> "LaLiga"
        SportLeague.SERIEA -> "Serie A"
        SportLeague.BUNDESLIGA -> "Bundesliga"
        SportLeague.LIGUE1 -> "Ligue 1"
        SportLeague.NRL -> "NRL Rugby"
        SportLeague.TPBL -> "TPBL Baloncesto"
        SportLeague.CPBL -> "CPBL Béisbol Taiwán"
        SportLeague.PLG -> "P. LEAGUE+"
        SportLeague.TW_SPORTS -> "Deportes de Taiwán"
        SportLeague.SAUDI_PRO -> "Liga Saudí"
        SportLeague.J2 -> "J2 League"
        SportLeague.J3 -> "J3 League"
        SportLeague.KLEAGUE2 -> "K League 2"
        SportLeague.AFC_ASIAN_CUP -> "Copa Asiática AFC"
        SportLeague.AFCON -> "Copa Africana de Naciones"
        SportLeague.GOLD_CUP -> "Copa Oro CONCACAF"
        SportLeague.COPA_AMERICA -> "Copa América"
        SportLeague.LEAGUES_CUP -> "Leagues Cup"
        SportLeague.US_OPEN_CUP -> "U.S. Open Cup"
        SportLeague.COPA_DO_BRASIL -> "Copa do Brasil"
        SportLeague.NBL_AU -> "NBL Australia"
        SportLeague.AFL -> "AFL Fútbol Australiano"
        SportLeague.SIX_NATIONS -> "Seis Naciones"
        SportLeague.TOP_14 -> "Top 14 Rugby"
        SportLeague.NPB -> "NPB Béisbol Japón"
        SportLeague.KBO -> "KBO Béisbol Corea"
        SportLeague.EASL -> "EASL Baloncesto"
        SportLeague.B_LEAGUE -> "B.League Japón"
        SportLeague.SBL -> "SBL Taiwán"
        SportLeague.TVL -> "TVL Voleibol Taiwán"
        SportLeague.HBL -> "HBL Baloncesto Escolar Taiwán"
        SportLeague.UBA -> "UBA Baloncesto Univ. Taiwán"
        SportLeague.TPVL -> "TPVL Voleibol Pro Taiwán"
        SportLeague.TFPL -> "Liga Premier de Taiwán"
        SportLeague.MULAN -> "Liga Femenina Mulan Taiwán"
        else -> localizedDisplayName(AppLanguage.EN)
    }
    AppLanguage.SYSTEM -> localizedDisplayName(AppLanguage.resolve(AppLanguage.SYSTEM.code))
}
