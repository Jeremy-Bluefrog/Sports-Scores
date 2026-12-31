package com.example.data.model

import androidx.compose.runtime.Immutable
import java.util.Locale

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
    LACROSSE("袋棍球"),
    AQUATICS("水上・游泳"),
    CRICKET("板球")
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
    BELLATOR("bellator", "Bellator 格鬥", "Bellator", "mma", "bellator", category = SportCategory.MMA, isIndividual = true, supportsStandings = false),
    SUPER_LIG("superlig", "土超足球", "土超", "soccer", "tur.1", category = SportCategory.SOCCER, isSoccer = true),
    SCOTTISH_PREM("scottish", "蘇超足球", "蘇超", "soccer", "sco.1", category = SportCategory.SOCCER, isSoccer = true),
    BELGIAN_PRO("belgian", "比甲足球", "比甲", "soccer", "bel.1", category = SportCategory.SOCCER, isSoccer = true),
    SWISS_SUPER("swiss", "瑞士超聯", "瑞超", "soccer", "sui.1", category = SportCategory.SOCCER, isSoccer = true),
    AUSTRIAN_BUND("austrian", "奧甲足球", "奧甲", "soccer", "aut.1", category = SportCategory.SOCCER, isSoccer = true),
    GREEK_SUPER("greek", "希超足球", "希超", "soccer", "gre.1", category = SportCategory.SOCCER, isSoccer = true),
    CZECH_LIGA("czech", "捷甲足球", "捷甲", "soccer", "cze.1", category = SportCategory.SOCCER, isSoccer = true),
    DANISH_SUPER("danish", "丹超足球", "丹超", "soccer", "den.1", category = SportCategory.SOCCER, isSoccer = true),
    NORWEGIAN("norwegian", "挪超足球", "挪超", "soccer", "nor.1", category = SportCategory.SOCCER, isSoccer = true),
    SWEDISH("swedish", "瑞典超聯", "瑞典超", "soccer", "swe.1", category = SportCategory.SOCCER, isSoccer = true),
    FINNISH("finnish", "芬超足球", "芬超", "soccer", "fin.1", category = SportCategory.SOCCER, isSoccer = true),
    IRISH_PREM("irish", "愛爾蘭超聯", "愛超", "soccer", "irl.1", category = SportCategory.SOCCER, isSoccer = true),
    CHILEAN("chilean", "智利甲組", "智甲", "soccer", "chi.1", category = SportCategory.SOCCER, isSoccer = true),
    COLOMBIAN("colombian", "哥倫比亞甲組", "哥甲", "soccer", "col.1", category = SportCategory.SOCCER, isSoccer = true),
    PERUVIAN("peruvian", "秘魯甲組", "秘甲", "soccer", "per.1", category = SportCategory.SOCCER, isSoccer = true),
    URUGUAYAN("uruguayan", "烏拉圭甲組", "烏甲", "soccer", "uru.1", category = SportCategory.SOCCER, isSoccer = true),
    PARAGUAYAN("paraguayan", "巴拉圭甲組", "巴拉甲", "soccer", "par.1", category = SportCategory.SOCCER, isSoccer = true),
    ECUADORIAN("ecuadorian", "厄瓜多甲組", "厄甲", "soccer", "ecu.1", category = SportCategory.SOCCER, isSoccer = true),
    VENEZUELAN("venezuelan", "委內瑞拉甲組", "委甲", "soccer", "ven.1", category = SportCategory.SOCCER, isSoccer = true),
    BOLIVIAN("bolivian", "玻利維亞甲組", "玻甲", "soccer", "bol.1", category = SportCategory.SOCCER, isSoccer = true),
    COSTA_RICAN("costarican", "哥斯大黎加甲組", "哥大甲", "soccer", "crc.1", category = SportCategory.SOCCER, isSoccer = true),
    INDIAN_SL("indiansl", "印度超聯", "印超", "soccer", "ind.1", category = SportCategory.SOCCER, isSoccer = true),
    THAI_L1("thai", "泰甲足球", "泰甲", "soccer", "tha.1", category = SportCategory.SOCCER, isSoccer = true),
    INDONESIAN("indonesian", "印尼超聯", "印尼超", "soccer", "idn.1", category = SportCategory.SOCCER, isSoccer = true),
    MALAYSIAN("malaysian", "馬來西亞超聯", "馬超", "soccer", "mys.1", category = SportCategory.SOCCER, isSoccer = true),
    CHINESE_SL("chinesesl", "中超足球", "中超", "soccer", "chn.1", category = SportCategory.SOCCER, isSoccer = true),
    SOUTH_AFRICAN("southafrican", "南非超聯", "南非超", "soccer", "rsa.1", category = SportCategory.SOCCER, isSoccer = true),
    LEAGUE_ONE("leagueone", "英甲足球", "英甲", "soccer", "eng.3", category = SportCategory.SOCCER, isSoccer = true),
    LEAGUE_TWO("leaguetwo", "英乙足球", "英乙", "soccer", "eng.4", category = SportCategory.SOCCER, isSoccer = true),
    LALIGA2("laliga2", "西乙足球", "西乙", "soccer", "esp.2", category = SportCategory.SOCCER, isSoccer = true),
    BUNDESLIGA2("bundesliga2", "德乙足球", "德乙", "soccer", "ger.2", category = SportCategory.SOCCER, isSoccer = true),
    SERIEB("serieb", "義乙足球", "義乙", "soccer", "ita.2", category = SportCategory.SOCCER, isSoccer = true),
    LIGUE2("ligue2", "法乙足球", "法乙", "soccer", "fra.2", category = SportCategory.SOCCER, isSoccer = true),
    EERSTE("eerste", "荷乙足球", "荷乙", "soccer", "ned.2", category = SportCategory.SOCCER, isSoccer = true),
    LEAGUE_CUP("leaguecup", "英格蘭聯賽盃", "聯賽盃", "soccer", "eng.league_cup", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    COPA_DEL_REY("copadelrey", "西班牙國王盃", "國王盃", "soccer", "esp.copa_del_rey", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    DFB_POKAL("dfbpokal", "德國盃", "德國盃", "soccer", "ger.dfb_pokal", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    COPPA_ITALIA("coppaitalia", "義大利盃", "義大利盃", "soccer", "ita.coppa_italia", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    COUPE_FRANCE("coupefrance", "法國盃", "法國盃", "soccer", "fra.coupe_de_france", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    NATIONS_LEAGUE("nations", "歐洲國家聯賽", "歐國聯", "soccer", "uefa.nations", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    SUDAMERICANA("sudamericana", "南美盃", "南美盃", "soccer", "conmebol.sudamericana", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    CONCACAF_CC("concacafcc", "中北美冠軍盃", "中北美冠", "soccer", "concacaf.champions", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    AFC_CL("afccl", "亞冠精英聯賽", "亞冠", "soccer", "afc.champions", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    CAF_CL("cafcl", "非洲冠軍聯賽", "非冠", "soccer", "caf.champions", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    CLUB_WORLD_CUP("clubwc", "世俱盃", "世俱盃", "soccer", "fifa.cwc", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    UEFA_SUPER_CUP("uefasupercup", "歐洲超級盃", "歐超盃", "soccer", "uefa.super_cup", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    BRASILEIRAO_B("brasileiraob", "巴乙足球", "巴乙", "soccer", "bra.2", category = SportCategory.SOCCER, isSoccer = true),
    ARGENTINA_B("argentinab", "阿乙足球", "阿乙", "soccer", "arg.2", category = SportCategory.SOCCER, isSoccer = true),
    LIGA_EXPANSION("ligaexpansion", "墨西哥擴展聯賽", "墨擴", "soccer", "mex.2", category = SportCategory.SOCCER, isSoccer = true),
    USL("usl", "USL 冠軍聯賽", "USL", "soccer", "usa.usl.1", category = SportCategory.SOCCER, isSoccer = true),
    DUTCH_WOMEN("dutchwomen", "荷蘭女足聯賽", "荷女足", "soccer", "ned.w.1", category = SportCategory.SOCCER, isSoccer = true),
    ALEAGUE_WOMEN("aleaguewomen", "澳職女足", "澳女足", "soccer", "aus.w.1", category = SportCategory.SOCCER, isSoccer = true),
    EUROLEAGUE("euroleague", "歐洲籃球聯賽", "歐籃", "basketball", "euroleague", category = SportCategory.BASKETBALL, supportsStandings = false),
    CFL("cfl", "CFL 加拿大美足", "CFL", "football", "cfl", category = SportCategory.FOOTBALL),
    UFL("ufl", "UFL 美足", "UFL", "football", "ufl", category = SportCategory.FOOTBALL, supportsStandings = false),
    XFL("xfl", "XFL 美足", "XFL", "football", "xfl", category = SportCategory.FOOTBALL, supportsStandings = false),
    CARIBBEAN_SERIES("caribbean", "加勒比大賽棒球", "加勒比", "baseball", "caribbean-series", category = SportCategory.BASEBALL, supportsStandings = false),
    DOMINICAN_WINTER("dominican", "多明尼加冬季聯盟", "多冬聯", "baseball", "dominican-winter-league", category = SportCategory.BASEBALL, supportsStandings = false),
    SUPER_RUGBY("superrugby", "超級橄欖球", "超橄", "rugby", "242041", category = SportCategory.RUGBY, supportsStandings = false),
    PREMIERSHIP_RUGBY("premrugby", "英格蘭橄欖球超聯", "英橄超", "rugby", "267979", category = SportCategory.RUGBY, supportsStandings = false),
    URC("urc", "聯合橄欖球錦標賽", "URC", "rugby", "270557", category = SportCategory.RUGBY, supportsStandings = false),
    WOMENS_RUGBY_WC("wrwc", "女子橄欖球世界盃", "女橄世界盃", "rugby", "289237", category = SportCategory.RUGBY, supportsStandings = false),
    IPL("ipl", "IPL 板球", "IPL", "cricket", "8048", category = SportCategory.CRICKET, supportsStandings = false),
    BIG_BASH("bigbash", "Big Bash 板球", "BBL", "cricket", "8044", category = SportCategory.CRICKET, supportsStandings = false),
    NASCAR_TRUCK("nascartruck", "NASCAR 皮卡系列", "NASCAR皮卡", "racing", "nascar-truck", category = SportCategory.RACING, isIndividual = true, supportsStandings = false),
    CHAMPIONS_TOUR("championstour", "PGA 冠軍巡迴賽", "冠軍巡迴", "golf", "champions-tour", category = SportCategory.GOLF, isIndividual = true, supportsStandings = false),
    // Taiwan leagues (TPBL via official api.tpbl.basketball JSON API; CPBL/PLG/TW_SPORTS via Taiwan sports RSS feeds)
    TPBL("tpbl", "TPBL 職籃", "TPBL", "", "", category = SportCategory.BASKETBALL, supportsStandings = true, supportsScoreboard = true),
    CPBL("cpbl", "CPBL 中華職棒", "中職", "", "", category = SportCategory.BASEBALL, supportsStandings = false, supportsScoreboard = false),
    PLG("plg", "P. LEAGUE+ 職籃", "PLG", "", "", category = SportCategory.BASKETBALL, supportsStandings = false, supportsScoreboard = false),
    TW_SPORTS("tw_sports", "台灣體育快訊", "台體", "", "", category = SportCategory.ALL, supportsStandings = false, supportsScoreboard = false),
    // Additional Asian / international leagues via ESPN
    SAUDI_PRO("saudipro", "沙烏地職業聯賽", "沙職", "soccer", "ksa.1", category = SportCategory.SOCCER, isSoccer = true),
    J2("j2", "J2 日乙足球", "J2", "soccer", "jpn.2", category = SportCategory.SOCCER, isSoccer = true),
    J3("j3", "J3 日丙足球", "J3", "soccer", "jpn.3", category = SportCategory.SOCCER, isSoccer = true),
    KLEAGUE2("kleague2", "K League 2 韓乙", "K2聯賽", "soccer", "kor.2", category = SportCategory.SOCCER, isSoccer = true),
    // Verified international & regional soccer tournaments / leagues via ESPN
    AFC_ASIAN_CUP("afcasiancup", "亞洲盃足球", "亞洲盃", "soccer", "afc.asian.cup", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    AFCON("afcon", "非洲國家盃", "非國盃", "soccer", "caf.nations", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    GOLD_CUP("goldcup", "中北美金盃", "金盃", "soccer", "concacaf.gold", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    COPA_AMERICA("copaamerica", "美洲盃足球", "美洲盃", "soccer", "conmebol.america", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    LEAGUES_CUP("leaguescup", "北美聯賽盃", "聯賽盃", "soccer", "concacaf.leagues.cup", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    US_OPEN_CUP("usopencup", "美國公開盃", "美公盃", "soccer", "usa.open", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    COPA_DO_BRASIL("copadobrasil", "巴西盃足球", "巴西盃", "soccer", "bra.copa_do_brazil", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    UAE_PRO("uaepro", "阿聯酋職業聯賽", "阿聯超", "soccer", "uae.1", category = SportCategory.SOCCER, isSoccer = true),
    QATAR_SL("qatarsl", "卡達星級聯賽", "卡達聯", "soccer", "qat.1", category = SportCategory.SOCCER, isSoccer = true),
    POLISH_EKSTR("polishekstr", "波蘭超聯", "波蘭超", "soccer", "pol.1", category = SportCategory.SOCCER, isSoccer = true),
    RUSSIAN_PL("russianpl", "俄超足球", "俄超", "soccer", "rus.1", category = SportCategory.SOCCER, isSoccer = true),
    UKRAINIAN_PL("ukrainianpl", "烏超足球", "烏超", "soccer", "ukr.1", category = SportCategory.SOCCER, isSoccer = true),
    ROMANIAN_L1("romanianl1", "羅馬尼亞甲組", "羅甲", "soccer", "rou.1", category = SportCategory.SOCCER, isSoccer = true),
    HUNGARIAN_NB1("hungariannb1", "匈牙利甲組", "匈甲", "soccer", "hun.1", category = SportCategory.SOCCER, isSoccer = true),
    CROATIAN_HNL("croatianhnl", "克羅埃西亞甲組", "克甲", "soccer", "cro.1", category = SportCategory.SOCCER, isSoccer = true),
    SERBIAN_SL("serbiansl", "塞爾維亞超聯", "塞超", "soccer", "srb.1", category = SportCategory.SOCCER, isSoccer = true),
    EGYPTIAN_PL("egyptianpl", "埃及超聯", "埃及超", "soccer", "egy.1", category = SportCategory.SOCCER, isSoccer = true),
    ISRAELI_PL("israelipl", "以色列超聯", "以超", "soccer", "isr.1", category = SportCategory.SOCCER, isSoccer = true),
    FRAUEN_BUND("frauenbund", "德甲女足聯賽", "德女足", "soccer", "ger.w.1", category = SportCategory.SOCCER, isSoccer = true),
    SERIEA_WOMEN("serieawomen", "義甲女足聯賽", "義女足", "soccer", "ita.w.1", category = SportCategory.SOCCER, isSoccer = true),
    // Verified multi-sport leagues via ESPN
    NBL_AU("nblau", "NBL 澳洲職籃", "NBL", "basketball", "nbl", category = SportCategory.BASKETBALL),
    COLLEGE_SOFTBALL("collegesoftball", "NCAA 壘球", "NCAA壘", "baseball", "college-softball", category = SportCategory.BASEBALL, supportsStandings = false),
    AFL("afl", "AFL 澳式足球", "AFL", "australian-football", "afl", category = SportCategory.FOOTBALL),
    NASCAR_XFINITY("nascarxfinity", "NASCAR Xfinity", "Xfinity", "racing", "nascar-secondary", category = SportCategory.RACING, isIndividual = true, supportsStandings = false),
    SIX_NATIONS("sixnations", "六國橄欖球錦標賽", "六國賽", "rugby", "180659", category = SportCategory.RUGBY, supportsStandings = false),
    TOP_14("top14", "法國 Top 14 橄欖球", "Top 14", "rugby", "270559", category = SportCategory.RUGBY, supportsStandings = false),
    RUGBY_CHAMPIONSHIP("rugbychamp", "南半球橄欖球錦標賽", "南橄賽", "rugby", "244293", category = SportCategory.RUGBY, supportsStandings = false),
    CHAMPIONS_CUP_RUGBY("champcuprugby", "歐洲橄欖球冠軍盃", "歐橄冠", "rugby", "271937", category = SportCategory.RUGBY, supportsStandings = false),
    NCAA_FH("ncaafh", "NCAA 曲棍球", "NCAA曲", "field-hockey", "womens-college-field-hockey", category = SportCategory.HOCKEY, supportsStandings = false),
    // Additional Taiwan / Asian leagues via real Taiwan sports RSS feeds
    NPB("npb", "NPB 日本職棒", "日職", "", "", category = SportCategory.BASEBALL, supportsStandings = false, supportsScoreboard = false),
    KBO("kbo", "KBO 韓國職棒", "韓職", "", "", category = SportCategory.BASEBALL, supportsStandings = false, supportsScoreboard = false),
    EASL("easl", "EASL 東亞超級聯賽", "東超", "", "", category = SportCategory.BASKETBALL, supportsStandings = false, supportsScoreboard = false),
    B_LEAGUE("bleague", "B.League 日本職籃", "B聯盟", "", "", category = SportCategory.BASKETBALL, supportsStandings = false, supportsScoreboard = false),
    SBL("sbl", "SBL 超級籃球聯賽", "SBL", "", "", category = SportCategory.BASKETBALL, supportsStandings = false, supportsScoreboard = false),
    TVL("tvl", "企業排球聯賽", "企排", "", "", category = SportCategory.VOLLEYBALL, supportsStandings = false, supportsScoreboard = false),
    HBL("hbl", "HBL 高中籃球聯賽", "HBL", "", "", category = SportCategory.BASKETBALL, supportsStandings = false, supportsScoreboard = false),
    UBA("uba", "UBA 大專籃球聯賽", "UBA", "", "", category = SportCategory.BASKETBALL, supportsStandings = false, supportsScoreboard = false),
    TPVL("tpvl", "TPVL 台灣職排", "TPVL", "", "", category = SportCategory.VOLLEYBALL, supportsStandings = false, supportsScoreboard = false),
    TFPL("tfpl", "台灣企業甲級足球", "企甲", "", "", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false, supportsScoreboard = false),
    MULAN("mulan", "台灣木蘭女足聯賽", "木蘭女足", "", "", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false, supportsScoreboard = false),
    // Verified Lacrosse, Hockey, Rugby, Cricket & International Soccer Cups/Qualifiers via ESPN
    PLL("pll", "PLL 袋棍球", "PLL", "lacrosse", "pll", category = SportCategory.LACROSSE),
    NLL("nll", "NLL 室內袋棍球", "NLL", "lacrosse", "nll", category = SportCategory.LACROSSE),
    NCAAM_LAX("ncaamlax", "NCAA 男袋棍球", "NCAA男袋", "lacrosse", "mens-college-lacrosse", category = SportCategory.LACROSSE, supportsStandings = false),
    NCAAW_LAX("ncaawlax", "NCAA 女袋棍球", "NCAA女袋", "lacrosse", "womens-college-lacrosse", category = SportCategory.LACROSSE, supportsStandings = false),
    PWHL("pwhl", "PWHL 女子冰球", "PWHL", "hockey", "pwhl", category = SportCategory.HOCKEY),
    RUGBY_WC("rugbywc", "世界盃橄欖球賽", "橄世界盃", "rugby", "164205", category = SportCategory.RUGBY, supportsStandings = false),
    MLR("mlr", "MLR 美國職橄", "MLR", "rugby", "289262", category = SportCategory.RUGBY, supportsStandings = false),
    ICC_CRICKET("icc", "ICC 國際板球賽", "ICC板球", "cricket", "8050", category = SportCategory.CRICKET, supportsStandings = false),
    AFC_CUP("afccup", "亞足聯盃", "亞足聯盃", "soccer", "afc.cup", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    WCQ_AFC("wcqafc", "世足亞太資格賽", "亞足預", "soccer", "fifa.worldq.afc", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    WCQ_UEFA("wcquefa", "世足歐洲資格賽", "歐足預", "soccer", "fifa.worldq.uefa", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    WCQ_CONMEBOL("wcqconmebol", "世足南美資格賽", "南美預", "soccer", "fifa.worldq.conmebol", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    WCQ_CONCACAF("wcqconcacaf", "世足中北美資格賽", "中北美預", "soccer", "fifa.worldq.concacaf", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    WCQ_CAF("wcqcaf", "世足非洲資格賽", "非洲預", "soccer", "fifa.worldq.caf", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    EURO_QUALIFIERS("euroq", "歐洲盃資格賽", "歐預賽", "soccer", "uefa.euroq", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    FIFA_FRIENDLY("fifafriendly", "國際足球友誼賽", "國際友誼", "soccer", "fifa.friendly", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    WNATIONS_LEAGUE("wnations", "女足歐洲國家聯賽", "女歐國聯", "soccer", "uefa.w.nations", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    WFA_CUP("wfacup", "英格蘭女足總盃", "女足總盃", "soccer", "eng.w.fa", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    COMMUNITY_SHIELD("communityshield", "英格蘭社區盾", "社區盾", "soccer", "eng.charity", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    SUPERCOPA_ESP("supercopa", "西班牙超級盃", "西超盃", "soccer", "esp.super_cup", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    SUPERCOPPA_ITA("supercoppa", "義大利超級盃", "義超盃", "soccer", "ita.super_cup", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    DFL_SUPERCUP("dflsupercup", "德國超級盃", "德超盃", "soccer", "ger.super_cup", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    TROPHEE_CHAMP("trophee", "法國超級盃", "法超盃", "soccer", "fra.trophee_des_champions", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    EURO_U21("eurou21", "U21 歐青賽", "U21歐青", "soccer", "uefa.euro_u21", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    OLYMPIC_SOCCER("olympicsoccer", "奧運足球賽", "奧運足", "soccer", "fifa.olympics", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    TACA_PORTUGAL("tacaportugal", "葡萄牙盃", "葡盃", "soccer", "por.taca_de_portugal", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    KNVB_BEKER("knvbbeker", "荷蘭盃", "荷蘭盃", "soccer", "ned.cup", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    TURKISH_CUP("turkishcup", "土耳其盃", "土盃", "soccer", "tur.cup", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    BELGIAN_CUP("belgiancup", "比利時盃", "比盃", "soccer", "bel.cup", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    COPA_ARGENTINA("copaarg", "阿根廷盃", "阿盃", "soccer", "arg.copa", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    NCAAM_SOCCER("ncaamsoccer", "NCAA 男足", "NCAA男足", "soccer", "usa.ncaa.m.1", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false),
    NCAAW_SOCCER("ncaawsoccer", "NCAA 女足", "NCAA女足", "soccer", "usa.ncaa.w.1", category = SportCategory.SOCCER, isSoccer = true, supportsStandings = false);

    companion object {
        val activeLeagues: List<SportLeague> = entries.filter { it != ALL }
        val scoreboardLeagues: List<SportLeague> = activeLeagues.filter { it.supportsScoreboard }
        val scoreboardFilterEntries: List<SportLeague> = listOf(ALL) + scoreboardLeagues
        val standingLeagues: List<SportLeague> = activeLeagues.filter { it.supportsStandings }
        val activeCategories: List<SportCategory> = SportCategory.entries.filter { it != SportCategory.ALL }
        private val preferredDirectoryOrder: List<SportLeague> = listOf(
            TPBL, NBA, EPL, MLB, NFL, NHL, UCL, LALIGA, SERIEA, BUNDESLIGA, LIGUE1,
            MLS, J1, KLEAGUE, SAUDI_PRO, NBL_AU, AFL, PWHL, PLL, WNBA, NCAAB, NCAAF, NRL
        )
        val directoryLeagues: List<SportLeague> =
            (preferredDirectoryOrder + scoreboardLeagues.filter { !it.isIndividual && (it == TPBL || (it.sportPath.isNotBlank() && it.leaguePath.isNotBlank())) })
                .distinct()
        private val byId: Map<String, SportLeague> = entries.associateBy { it.id }
        private val pathLeagues: List<SportLeague> =
            entries.filter { it != ALL && it.supportsScoreboard && !it.isIndividual && it.sportPath.isNotBlank() && it.leaguePath.isNotBlank() }
        private val bySportAndLeague: Map<String, SportLeague> = buildMap {
            for (league in pathLeagues) {
                putIfAbsent(
                    "${league.sportPath.lowercase(Locale.ROOT)}/${league.leaguePath.lowercase(Locale.ROOT)}",
                    league
                )
            }
        }
        private val byLeaguePath: Map<String, SportLeague> = buildMap {
            for (league in pathLeagues) putIfAbsent(league.leaguePath.lowercase(Locale.ROOT), league)
        }
        fun fromId(id: String): SportLeague = byId[id] ?: NBA
        fun fromPath(sport: String?, league: String?): SportLeague? {
            val s = sport?.trim()?.lowercase(Locale.ROOT).orEmpty()
            val l = league?.trim()?.lowercase(Locale.ROOT).orEmpty()
            if (l.isBlank()) return null
            if (s.isNotBlank()) bySportAndLeague["$s/$l"]?.let { return it }
            return byLeaguePath[l]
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
    val note: String?,
    // Extra ESPN standings stats, shown as a secondary line when present.
    val goalDiff: String? = null,
    val goalsFor: String? = null,
    val goalsAgainst: String? = null,
    val gamesBehind: String? = null,
    val homeRecord: String? = null,
    val roadRecord: String? = null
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
    val teamKey: String = "${league.id}_$teamId"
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
