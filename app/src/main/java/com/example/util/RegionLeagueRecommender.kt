package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import android.telephony.TelephonyManager
import androidx.compose.runtime.Immutable
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.example.data.model.SportLeague
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

enum class RegionSource {
    AUTO_LOCATION,
    AUTO_SYSTEM,
    MANUAL
}

@Immutable
data class RegionUiState(
    val activeRegion: SportRegion = SportRegion.TW,
    val autoDetectedRegion: SportRegion = SportRegion.TW,
    val isManualOverride: Boolean = false,
    val source: RegionSource = RegionSource.AUTO_SYSTEM,
    val isLocating: Boolean = false,
    val locationPermissionDenied: Boolean = false
)

enum class SportRegion(
    val code: String,
    val teamDirectoryLeagues: List<SportLeague>,
    val newsLeagues: List<SportLeague>
) {
    TW(
        code = "TW",
        teamDirectoryLeagues = listOf(
            SportLeague.TPBL,
            SportLeague.NBA,
            SportLeague.MLB,
            SportLeague.EPL,
            SportLeague.UCL,
            SportLeague.J1,
            SportLeague.SAUDI_PRO
        ),
        newsLeagues = listOf(
            SportLeague.TPBL,
            SportLeague.CPBL,
            SportLeague.PLG,
            SportLeague.HBL,
            SportLeague.UBA,
            SportLeague.TPVL,
            SportLeague.TFPL,
            SportLeague.MULAN,
            SportLeague.NPB,
            SportLeague.EASL,
            SportLeague.B_LEAGUE,
            SportLeague.SBL,
            SportLeague.TVL,
            SportLeague.TW_SPORTS,
            SportLeague.NBA,
            SportLeague.MLB,
            SportLeague.EPL,
            SportLeague.UCL,
            SportLeague.F1,
            SportLeague.J1,
            SportLeague.WCQ_AFC,
            SportLeague.AFC_CUP
        )
    ),
    JP(
        code = "JP",
        teamDirectoryLeagues = listOf(
            SportLeague.MLB,
            SportLeague.J1,
            SportLeague.J2,
            SportLeague.NBA,
            SportLeague.EPL,
            SportLeague.AFC_CL
        ),
        newsLeagues = listOf(
            SportLeague.MLB,
            SportLeague.NPB,
            SportLeague.J1,
            SportLeague.J2,
            SportLeague.J3,
            SportLeague.B_LEAGUE,
            SportLeague.EASL,
            SportLeague.NBA,
            SportLeague.EPL,
            SportLeague.UCL,
            SportLeague.F1,
            SportLeague.WCQ_AFC,
            SportLeague.AFC_ASIAN_CUP
        )
    ),
    KR(
        code = "KR",
        teamDirectoryLeagues = listOf(
            SportLeague.KLEAGUE,
            SportLeague.KLEAGUE2,
            SportLeague.EPL,
            SportLeague.MLB,
            SportLeague.NBA,
            SportLeague.BUNDESLIGA
        ),
        newsLeagues = listOf(
            SportLeague.EPL,
            SportLeague.KLEAGUE,
            SportLeague.KLEAGUE2,
            SportLeague.KBO,
            SportLeague.EASL,
            SportLeague.MLB,
            SportLeague.NBA,
            SportLeague.UCL,
            SportLeague.BUNDESLIGA,
            SportLeague.WCQ_AFC,
            SportLeague.AFC_ASIAN_CUP
        )
    ),
    HK(
        code = "HK",
        teamDirectoryLeagues = listOf(
            SportLeague.EPL,
            SportLeague.NBA,
            SportLeague.UCL,
            SportLeague.LALIGA,
            SportLeague.SERIEA,
            SportLeague.CHINESE_SL
        ),
        newsLeagues = listOf(
            SportLeague.EPL,
            SportLeague.NBA,
            SportLeague.UCL,
            SportLeague.LALIGA,
            SportLeague.F1,
            SportLeague.ATP,
            SportLeague.UFC,
            SportLeague.SERIEA
        )
    ),
    CN(
        code = "CN",
        teamDirectoryLeagues = listOf(
            SportLeague.CHINESE_SL,
            SportLeague.NBA,
            SportLeague.EPL,
            SportLeague.UCL,
            SportLeague.LALIGA,
            SportLeague.SERIEA
        ),
        newsLeagues = listOf(
            SportLeague.NBA,
            SportLeague.EPL,
            SportLeague.UCL,
            SportLeague.CHINESE_SL,
            SportLeague.LALIGA,
            SportLeague.F1,
            SportLeague.ATP,
            SportLeague.UFC
        )
    ),
    SG(
        code = "SG",
        teamDirectoryLeagues = listOf(
            SportLeague.EPL,
            SportLeague.UCL,
            SportLeague.NBA,
            SportLeague.LALIGA,
            SportLeague.MALAYSIAN,
            SportLeague.MLB
        ),
        newsLeagues = listOf(
            SportLeague.EPL,
            SportLeague.UCL,
            SportLeague.F1,
            SportLeague.NBA,
            SportLeague.LALIGA,
            SportLeague.ATP,
            SportLeague.UFC
        )
    ),
    MY(
        code = "MY",
        teamDirectoryLeagues = listOf(
            SportLeague.EPL,
            SportLeague.MALAYSIAN,
            SportLeague.UCL,
            SportLeague.LALIGA,
            SportLeague.NBA,
            SportLeague.AFC_CL
        ),
        newsLeagues = listOf(
            SportLeague.EPL,
            SportLeague.UCL,
            SportLeague.MALAYSIAN,
            SportLeague.F1,
            SportLeague.NBA,
            SportLeague.LALIGA
        )
    ),
    TH(
        code = "TH",
        teamDirectoryLeagues = listOf(
            SportLeague.EPL,
            SportLeague.THAI_L1,
            SportLeague.UCL,
            SportLeague.LALIGA,
            SportLeague.NBA,
            SportLeague.AFC_CL
        ),
        newsLeagues = listOf(
            SportLeague.EPL,
            SportLeague.THAI_L1,
            SportLeague.UCL,
            SportLeague.UFC,
            SportLeague.F1,
            SportLeague.NBA
        )
    ),
    ID(
        code = "ID",
        teamDirectoryLeagues = listOf(
            SportLeague.EPL,
            SportLeague.INDONESIAN,
            SportLeague.UCL,
            SportLeague.LALIGA,
            SportLeague.SERIEA,
            SportLeague.NBA
        ),
        newsLeagues = listOf(
            SportLeague.EPL,
            SportLeague.INDONESIAN,
            SportLeague.UCL,
            SportLeague.LALIGA,
            SportLeague.F1,
            SportLeague.UFC
        )
    ),
    US(
        code = "US",
        teamDirectoryLeagues = listOf(
            SportLeague.NFL,
            SportLeague.NBA,
            SportLeague.MLB,
            SportLeague.NHL,
            SportLeague.MLS,
            SportLeague.NCAAF,
            SportLeague.PLL
        ),
        newsLeagues = listOf(
            SportLeague.NFL,
            SportLeague.NBA,
            SportLeague.MLB,
            SportLeague.NHL,
            SportLeague.UFC,
            SportLeague.MLS,
            SportLeague.NCAAF,
            SportLeague.PGA,
            SportLeague.F1,
            SportLeague.ATP,
            SportLeague.PLL,
            SportLeague.NLL,
            SportLeague.PWHL,
            SportLeague.MLR,
            SportLeague.WCQ_CONCACAF
        )
    ),
    CA(
        code = "CA",
        teamDirectoryLeagues = listOf(
            SportLeague.NHL,
            SportLeague.PWHL,
            SportLeague.NBA,
            SportLeague.MLB,
            SportLeague.CFL,
            SportLeague.MLS,
            SportLeague.EPL
        ),
        newsLeagues = listOf(
            SportLeague.NHL,
            SportLeague.PWHL,
            SportLeague.NBA,
            SportLeague.MLB,
            SportLeague.NFL,
            SportLeague.CFL,
            SportLeague.NLL,
            SportLeague.MLS,
            SportLeague.EPL,
            SportLeague.UFC,
            SportLeague.F1
        )
    ),
    GB(
        code = "GB",
        teamDirectoryLeagues = listOf(
            SportLeague.EPL,
            SportLeague.UCL,
            SportLeague.CHAMPIONSHIP,
            SportLeague.FACUP,
            SportLeague.WSL,
            SportLeague.PREMIERSHIP_RUGBY
        ),
        newsLeagues = listOf(
            SportLeague.EPL,
            SportLeague.UCL,
            SportLeague.FACUP,
            SportLeague.COMMUNITY_SHIELD,
            SportLeague.WFA_CUP,
            SportLeague.SIX_NATIONS,
            SportLeague.PREMIERSHIP_RUGBY,
            SportLeague.RUGBY_WC,
            SportLeague.WCQ_UEFA,
            SportLeague.F1,
            SportLeague.ATP,
            SportLeague.PGA,
            SportLeague.UFC,
            SportLeague.NBA
        )
    ),
    ES(
        code = "ES",
        teamDirectoryLeagues = listOf(
            SportLeague.LALIGA,
            SportLeague.UCL,
            SportLeague.LALIGA2,
            SportLeague.COPA_DEL_REY,
            SportLeague.LIGAF,
            SportLeague.NBA
        ),
        newsLeagues = listOf(
            SportLeague.LALIGA,
            SportLeague.UCL,
            SportLeague.SUPERCOPA_ESP,
            SportLeague.F1,
            SportLeague.ATP,
            SportLeague.NBA,
            SportLeague.EPL,
            SportLeague.COPA_DEL_REY,
            SportLeague.WCQ_UEFA
        )
    ),
    DE(
        code = "DE",
        teamDirectoryLeagues = listOf(
            SportLeague.BUNDESLIGA,
            SportLeague.UCL,
            SportLeague.BUNDESLIGA2,
            SportLeague.DFB_POKAL,
            SportLeague.FRAUEN_BUND,
            SportLeague.EPL,
            SportLeague.NBA
        ),
        newsLeagues = listOf(
            SportLeague.BUNDESLIGA,
            SportLeague.UCL,
            SportLeague.DFL_SUPERCUP,
            SportLeague.F1,
            SportLeague.EPL,
            SportLeague.NBA,
            SportLeague.ATP,
            SportLeague.NFL,
            SportLeague.WCQ_UEFA
        )
    ),
    IT(
        code = "IT",
        teamDirectoryLeagues = listOf(
            SportLeague.SERIEA,
            SportLeague.UCL,
            SportLeague.SERIEB,
            SportLeague.COPPA_ITALIA,
            SportLeague.SERIEA_WOMEN,
            SportLeague.EPL,
            SportLeague.NBA
        ),
        newsLeagues = listOf(
            SportLeague.SERIEA,
            SportLeague.UCL,
            SportLeague.SUPERCOPPA_ITA,
            SportLeague.F1,
            SportLeague.ATP,
            SportLeague.EPL,
            SportLeague.NBA,
            SportLeague.WCQ_UEFA
        )
    ),
    FR(
        code = "FR",
        teamDirectoryLeagues = listOf(
            SportLeague.LIGUE1,
            SportLeague.UCL,
            SportLeague.LIGUE2,
            SportLeague.COUPE_FRANCE,
            SportLeague.TOP_14,
            SportLeague.SIX_NATIONS,
            SportLeague.NBA
        ),
        newsLeagues = listOf(
            SportLeague.LIGUE1,
            SportLeague.UCL,
            SportLeague.TROPHEE_CHAMP,
            SportLeague.F1,
            SportLeague.ATP,
            SportLeague.NBA,
            SportLeague.EPL,
            SportLeague.UFC,
            SportLeague.WCQ_UEFA
        )
    ),
    NL(
        code = "NL",
        teamDirectoryLeagues = listOf(
            SportLeague.EREDIVISIE,
            SportLeague.UCL,
            SportLeague.EERSTE,
            SportLeague.EPL,
            SportLeague.LALIGA,
            SportLeague.NBA
        ),
        newsLeagues = listOf(
            SportLeague.EREDIVISIE,
            SportLeague.KNVB_BEKER,
            SportLeague.UCL,
            SportLeague.F1,
            SportLeague.EPL,
            SportLeague.LALIGA,
            SportLeague.NBA
        )
    ),
    PT(
        code = "PT",
        teamDirectoryLeagues = listOf(
            SportLeague.PRIMEIRA,
            SportLeague.UCL,
            SportLeague.EPL,
            SportLeague.LALIGA,
            SportLeague.SERIEA,
            SportLeague.NBA
        ),
        newsLeagues = listOf(
            SportLeague.PRIMEIRA,
            SportLeague.TACA_PORTUGAL,
            SportLeague.UCL,
            SportLeague.EPL,
            SportLeague.LALIGA,
            SportLeague.F1,
            SportLeague.NBA
        )
    ),
    BR(
        code = "BR",
        teamDirectoryLeagues = listOf(
            SportLeague.BRASILEIRAO,
            SportLeague.LIBERTADORES,
            SportLeague.COPA_DO_BRASIL,
            SportLeague.BRASILEIRAO_B,
            SportLeague.EPL,
            SportLeague.LALIGA,
            SportLeague.NBA
        ),
        newsLeagues = listOf(
            SportLeague.BRASILEIRAO,
            SportLeague.LIBERTADORES,
            SportLeague.WCQ_CONMEBOL,
            SportLeague.UFC,
            SportLeague.EPL,
            SportLeague.UCL,
            SportLeague.F1,
            SportLeague.NBA
        )
    ),
    AR(
        code = "AR",
        teamDirectoryLeagues = listOf(
            SportLeague.ARGENTINA,
            SportLeague.LIBERTADORES,
            SportLeague.ARGENTINA_B,
            SportLeague.EPL,
            SportLeague.LALIGA,
            SportLeague.NBA
        ),
        newsLeagues = listOf(
            SportLeague.ARGENTINA,
            SportLeague.COPA_ARGENTINA,
            SportLeague.LIBERTADORES,
            SportLeague.WCQ_CONMEBOL,
            SportLeague.EPL,
            SportLeague.LALIGA,
            SportLeague.UCL,
            SportLeague.F1,
            SportLeague.NBA
        )
    ),
    MX(
        code = "MX",
        teamDirectoryLeagues = listOf(
            SportLeague.LIGAMX,
            SportLeague.MLB,
            SportLeague.NFL,
            SportLeague.NBA,
            SportLeague.MLS,
            SportLeague.EPL
        ),
        newsLeagues = listOf(
            SportLeague.LIGAMX,
            SportLeague.MLB,
            SportLeague.NFL,
            SportLeague.NBA,
            SportLeague.UFC,
            SportLeague.F1,
            SportLeague.EPL
        )
    ),
    AU(
        code = "AU",
        teamDirectoryLeagues = listOf(
            SportLeague.AFL,
            SportLeague.NRL,
            SportLeague.NBL_AU,
            SportLeague.ALEAGUE,
            SportLeague.SUPER_RUGBY,
            SportLeague.BIG_BASH,
            SportLeague.EPL
        ),
        newsLeagues = listOf(
            SportLeague.NRL,
            SportLeague.ALEAGUE,
            SportLeague.BIG_BASH,
            SportLeague.F1,
            SportLeague.EPL,
            SportLeague.NBA,
            SportLeague.UFC,
            SportLeague.ATP
        )
    ),
    IN(
        code = "IN",
        teamDirectoryLeagues = listOf(
            SportLeague.IPL,
            SportLeague.INDIAN_SL,
            SportLeague.EPL,
            SportLeague.UCL,
            SportLeague.NBA,
            SportLeague.LALIGA
        ),
        newsLeagues = listOf(
            SportLeague.IPL,
            SportLeague.ICC_CRICKET,
            SportLeague.INDIAN_SL,
            SportLeague.EPL,
            SportLeague.UCL,
            SportLeague.F1,
            SportLeague.ATP,
            SportLeague.NBA
        )
    ),
    GLOBAL(
        code = "GLOBAL",
        teamDirectoryLeagues = listOf(
            SportLeague.NBA,
            SportLeague.EPL,
            SportLeague.MLB,
            SportLeague.UCL,
            SportLeague.LALIGA,
            SportLeague.NFL
        ),
        newsLeagues = listOf(
            SportLeague.EPL,
            SportLeague.NBA,
            SportLeague.MLB,
            SportLeague.UCL,
            SportLeague.NFL,
            SportLeague.NHL,
            SportLeague.F1,
            SportLeague.UFC,
            SportLeague.ATP,
            SportLeague.PGA
        )
    );

    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ZH_TW -> when (this) {
            TW -> "台灣"
            JP -> "日本"
            KR -> "韓國"
            HK -> "香港"
            CN -> "中國"
            SG -> "新加坡"
            MY -> "馬來西亞"
            TH -> "泰國"
            ID -> "印尼"
            US -> "美國"
            CA -> "加拿大"
            GB -> "英國"
            ES -> "西班牙"
            DE -> "德國"
            IT -> "義大利"
            FR -> "法國"
            NL -> "荷蘭"
            PT -> "葡萄牙"
            BR -> "巴西"
            AR -> "阿根廷"
            MX -> "墨西哥"
            AU -> "澳洲"
            IN -> "印度"
            GLOBAL -> "全球"
        }
        AppLanguage.ZH_CN -> when (this) {
            TW -> "台湾"
            JP -> "日本"
            KR -> "韩国"
            HK -> "香港"
            CN -> "中国"
            SG -> "新加坡"
            MY -> "马来西亚"
            TH -> "泰国"
            ID -> "印尼"
            US -> "美国"
            CA -> "加拿大"
            GB -> "英国"
            ES -> "西班牙"
            DE -> "德国"
            IT -> "意大利"
            FR -> "法国"
            NL -> "荷兰"
            PT -> "葡萄牙"
            BR -> "巴西"
            AR -> "阿根廷"
            MX -> "墨西哥"
            AU -> "澳大利亚"
            IN -> "印度"
            GLOBAL -> "全球"
        }
        AppLanguage.EN -> when (this) {
            TW -> "Taiwan"
            JP -> "Japan"
            KR -> "South Korea"
            HK -> "Hong Kong"
            CN -> "China"
            SG -> "Singapore"
            MY -> "Malaysia"
            TH -> "Thailand"
            ID -> "Indonesia"
            US -> "United States"
            CA -> "Canada"
            GB -> "United Kingdom"
            ES -> "Spain"
            DE -> "Germany"
            IT -> "Italy"
            FR -> "France"
            NL -> "Netherlands"
            PT -> "Portugal"
            BR -> "Brazil"
            AR -> "Argentina"
            MX -> "Mexico"
            AU -> "Australia"
            IN -> "India"
            GLOBAL -> "Global"
        }
        AppLanguage.JA -> when (this) {
            TW -> "台湾"
            JP -> "日本"
            KR -> "韓国"
            HK -> "香港"
            CN -> "中国"
            SG -> "シンガポール"
            MY -> "マレーシア"
            TH -> "タイ"
            ID -> "インドネシア"
            US -> "アメリカ"
            CA -> "カナダ"
            GB -> "イギリス"
            ES -> "スペイン"
            DE -> "ドイツ"
            IT -> "イタリア"
            FR -> "フランス"
            NL -> "オランダ"
            PT -> "ポルトガル"
            BR -> "ブラジル"
            AR -> "アルゼンチン"
            MX -> "メキシコ"
            AU -> "オーストラリア"
            IN -> "インド"
            GLOBAL -> "グローバル"
        }
        AppLanguage.KO -> when (this) {
            TW -> "대만"
            JP -> "일본"
            KR -> "대한민국"
            HK -> "홍콩"
            CN -> "중국"
            SG -> "싱가포르"
            MY -> "말레이시아"
            TH -> "태국"
            ID -> "인도네시아"
            US -> "미국"
            CA -> "캐나다"
            GB -> "영국"
            ES -> "스페인"
            DE -> "독일"
            IT -> "이탈리아"
            FR -> "프랑스"
            NL -> "네덜란드"
            PT -> "포르투갈"
            BR -> "브라질"
            AR -> "아르헨티나"
            MX -> "멕시코"
            AU -> "호주"
            IN -> "인도"
            GLOBAL -> "글로벌"
        }
        AppLanguage.ES -> when (this) {
            TW -> "Taiwán"
            JP -> "Japón"
            KR -> "Corea del Sur"
            HK -> "Hong Kong"
            CN -> "China"
            SG -> "Singapur"
            MY -> "Malasia"
            TH -> "Tailandia"
            ID -> "Indonesia"
            US -> "Estados Unidos"
            CA -> "Canadá"
            GB -> "Reino Unido"
            ES -> "España"
            DE -> "Alemania"
            IT -> "Italia"
            FR -> "Francia"
            NL -> "Países Bajos"
            PT -> "Portugal"
            BR -> "Brasil"
            AR -> "Argentina"
            MX -> "México"
            AU -> "Australia"
            IN -> "India"
            GLOBAL -> "Global"
        }
        AppLanguage.SYSTEM -> displayName(AppLanguage.resolve(AppLanguage.SYSTEM.code))
    }

    companion object {
        private val byCode: Map<String, SportRegion> = entries.associateBy { it.code }

        /** Ordered list shown in the manual region selector sheet. */
        val pickerEntries: List<SportRegion> = listOf(
            TW, JP, KR, HK, US, GB, ES, DE, IT, FR,
            NL, PT, CA, AU, BR, AR, MX, SG, MY, TH, ID, CN, IN, GLOBAL
        )

        fun fromCountryCode(countryCode: String?): SportRegion? {
            val code = countryCode?.trim()?.uppercase(Locale.ROOT).orEmpty()
            if (code.isBlank()) return null
            return when (code) {
                "UK" -> GB
                else -> byCode[code]
            }
        }
    }
}

object RegionLeagueRecommender {
    private const val PREFS_NAME = "pulse_region_prefs"
    private const val KEY_MANUAL_REGION = "manual_region_code"
    private const val KEY_LAST_GPS_REGION = "last_gps_region_code"

    fun loadInitialState(context: Context): RegionUiState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val manualCode = prefs.getString(KEY_MANUAL_REGION, null)
        val gpsCode = prefs.getString(KEY_LAST_GPS_REGION, null)
        val gpsRegion = SportRegion.fromCountryCode(gpsCode)
        val systemRegion = detectSystemRegion(context)
        val autoRegion = gpsRegion ?: systemRegion
        val autoSource = if (gpsRegion != null) RegionSource.AUTO_LOCATION else RegionSource.AUTO_SYSTEM
        val manualRegion = SportRegion.fromCountryCode(manualCode)
        return if (manualRegion != null) {
            RegionUiState(
                activeRegion = manualRegion,
                autoDetectedRegion = autoRegion,
                isManualOverride = true,
                source = RegionSource.MANUAL
            )
        } else {
            RegionUiState(
                activeRegion = autoRegion,
                autoDetectedRegion = autoRegion,
                isManualOverride = false,
                source = autoSource
            )
        }
    }

    fun saveManualRegion(context: Context, region: SportRegion?): RegionUiState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            if (region == null) remove(KEY_MANUAL_REGION)
            else putString(KEY_MANUAL_REGION, region.code)
        }
        return loadInitialState(context)
    }

    fun hasCoarseLocationPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    /**
     * Zero-permission region inference from telephony country ISO, timezone,
     * and system locale.
     */
    fun detectSystemRegion(context: Context): SportRegion {
        // 1. Telephony network/SIM country (no permission needed)
        val tm = context.getSystemService(TelephonyManager::class.java)
        val telCode = tm?.networkCountryIso?.takeIf { it.isNotBlank() }
            ?: tm?.simCountryIso?.takeIf { it.isNotBlank() }
        SportRegion.fromCountryCode(telCode)?.let { return it }

        // 2. TimeZone ID (accurately distinguishes Asia/Taipei even on en-US devices)
        regionFromTimeZone(TimeZone.getDefault().id)?.let { return it }

        // 3. Locale country
        val locale = Locale.getDefault()
        SportRegion.fromCountryCode(locale.country)?.let { return it }

        // 4. Language tag fallback
        val lang = locale.language.lowercase(Locale.ROOT)
        val tag = locale.toLanguageTag().lowercase(Locale.ROOT)
        return when {
            lang == "zh" && (tag.contains("hant") || tag.contains("tw") || locale.country.isBlank()) -> SportRegion.TW
            lang == "zh" && tag.contains("hans") -> SportRegion.CN
            lang == "ja" -> SportRegion.JP
            lang == "ko" -> SportRegion.KR
            else -> SportRegion.TW
        }
    }

    private fun regionFromTimeZone(tzId: String): SportRegion? = when {
        tzId.equals("Asia/Taipei", ignoreCase = true) -> SportRegion.TW
        tzId.equals("Asia/Tokyo", ignoreCase = true) -> SportRegion.JP
        tzId.equals("Asia/Seoul", ignoreCase = true) -> SportRegion.KR
        tzId.equals("Asia/Hong_Kong", ignoreCase = true) -> SportRegion.HK
        tzId.equals("Asia/Shanghai", ignoreCase = true) ||
            tzId.equals("Asia/Chongqing", ignoreCase = true) ||
            tzId.equals("Asia/Urumqi", ignoreCase = true) -> SportRegion.CN
        tzId.equals("Asia/Singapore", ignoreCase = true) -> SportRegion.SG
        tzId.equals("Asia/Kuala_Lumpur", ignoreCase = true) ||
            tzId.equals("Asia/Kuching", ignoreCase = true) -> SportRegion.MY
        tzId.equals("Asia/Bangkok", ignoreCase = true) -> SportRegion.TH
        tzId.startsWith("Asia/Jakarta", ignoreCase = true) ||
            tzId.startsWith("Asia/Makassar", ignoreCase = true) ||
            tzId.startsWith("Asia/Jayapura", ignoreCase = true) -> SportRegion.ID
        tzId.equals("Asia/Kolkata", ignoreCase = true) ||
            tzId.equals("Asia/Calcutta", ignoreCase = true) -> SportRegion.IN
        tzId.equals("Europe/London", ignoreCase = true) -> SportRegion.GB
        tzId.equals("Europe/Madrid", ignoreCase = true) ||
            tzId.equals("Atlantic/Canary", ignoreCase = true) -> SportRegion.ES
        tzId.equals("Europe/Berlin", ignoreCase = true) -> SportRegion.DE
        tzId.equals("Europe/Rome", ignoreCase = true) -> SportRegion.IT
        tzId.equals("Europe/Paris", ignoreCase = true) -> SportRegion.FR
        tzId.equals("Europe/Amsterdam", ignoreCase = true) -> SportRegion.NL
        tzId.equals("Europe/Lisbon", ignoreCase = true) -> SportRegion.PT
        tzId.startsWith("Australia/", ignoreCase = true) -> SportRegion.AU
        tzId.startsWith("America/Argentina/", ignoreCase = true) -> SportRegion.AR
        tzId.equals("America/Sao_Paulo", ignoreCase = true) ||
            tzId.equals("America/Fortaleza", ignoreCase = true) ||
            tzId.equals("America/Recife", ignoreCase = true) ||
            tzId.equals("America/Manaus", ignoreCase = true) -> SportRegion.BR
        tzId.equals("America/Mexico_City", ignoreCase = true) ||
            tzId.equals("America/Monterrey", ignoreCase = true) ||
            tzId.equals("America/Tijuana", ignoreCase = true) -> SportRegion.MX
        tzId.equals("America/Toronto", ignoreCase = true) ||
            tzId.equals("America/Vancouver", ignoreCase = true) ||
            tzId.equals("America/Edmonton", ignoreCase = true) ||
            tzId.equals("America/Winnipeg", ignoreCase = true) ||
            tzId.equals("America/Halifax", ignoreCase = true) -> SportRegion.CA
        tzId in setOf(
            "America/New_York", "America/Chicago", "America/Denver",
            "America/Los_Angeles", "America/Phoenix", "America/Anchorage",
            "Pacific/Honolulu"
        ) -> SportRegion.US
        else -> null
    }

    /**
     * Resolves the user's region via foreground coarse location (`ACCESS_COARSE_LOCATION`).
     * Uses `Geocoder` with a geographic bounding-box fallback for offline/emulator reliability.
     */
    suspend fun resolveRegionFromCoarseLocation(context: Context): Result<RegionUiState> =
        withContext(Dispatchers.IO) {
            if (!hasCoarseLocationPermission(context)) {
                return@withContext Result.failure(SecurityException("Location permission not granted"))
            }
            val location = getBestCoarseLocation(context)
            val resolved = if (location != null) {
                reverseGeocodeRegion(context, location.latitude, location.longitude)
                    ?: regionFromCoordinates(location.latitude, location.longitude)
                    ?: detectSystemRegion(context)
            } else {
                detectSystemRegion(context)
            }
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit {
                putString(KEY_LAST_GPS_REGION, resolved.code)
                remove(KEY_MANUAL_REGION)
            }
            Result.success(
                RegionUiState(
                    activeRegion = resolved,
                    autoDetectedRegion = resolved,
                    isManualOverride = false,
                    source = if (location != null) RegionSource.AUTO_LOCATION else RegionSource.AUTO_SYSTEM
                )
            )
        }

    @SuppressLint("MissingPermission")
    private suspend fun getBestCoarseLocation(context: Context): Location? {
        val manager = context.getSystemService(LocationManager::class.java) ?: return null
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            .filter { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }

        val lastKnown = providers.mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }

        // Reuse a recent fix (< 30 minutes) immediately to avoid unnecessary radio wakeups.
        if (lastKnown != null && System.currentTimeMillis() - lastKnown.time < 30L * 60L * 1000L) {
            return lastKnown
        }

        val networkEnabled = runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
        if (!networkEnabled) return lastKnown

        val fresh = withTimeoutOrNull(4_000L) {
            suspendCancellableCoroutine<Location?> { cont ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(loc: Location) {
                        runCatching { manager.removeUpdates(this) }
                        if (cont.isActive) cont.resume(loc)
                    }
                    override fun onProviderDisabled(provider: String) {}
                    override fun onProviderEnabled(provider: String) {}
                }
                cont.invokeOnCancellation {
                    runCatching { manager.removeUpdates(listener) }
                }
                runCatching {
                    manager.requestSingleUpdate(
                        LocationManager.NETWORK_PROVIDER,
                        listener,
                        Looper.getMainLooper()
                    )
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
        return fresh ?: lastKnown
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeRegion(context: Context, lat: Double, lon: Double): SportRegion? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.US)
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(3_000L) {
                    suspendCancellableCoroutine<SportRegion?> { cont ->
                        geocoder.getFromLocation(lat, lon, 1) { addresses ->
                            val code = addresses.firstOrNull()?.countryCode
                            if (cont.isActive) cont.resume(SportRegion.fromCountryCode(code))
                        }
                    }
                }
            } else {
                val code = geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()?.countryCode
                SportRegion.fromCountryCode(code)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun regionFromCoordinates(lat: Double, lon: Double): SportRegion? = when {
        lat in 21.8..25.4 && lon in 119.3..122.1 -> SportRegion.TW
        lat in 24.0..45.6 && lon in 122.9..146.0 -> SportRegion.JP
        lat in 33.1..38.7 && lon in 124.5..131.0 -> SportRegion.KR
        lat in 22.1..22.6 && lon in 113.8..114.5 -> SportRegion.HK
        lat in 1.15..1.48 && lon in 103.6..104.1 -> SportRegion.SG
        lat in 24.5..49.5 && lon in -125.0..-66.5 -> SportRegion.US
        lat in 49.5..70.0 && lon in -141.0..-52.0 -> SportRegion.CA
        lat in 49.9..59.0 && lon in -8.2..1.9 -> SportRegion.GB
        lat in 36.0..43.8 && lon in -9.4..3.4 -> SportRegion.ES
        lat in 47.2..55.1 && lon in 5.8..15.1 -> SportRegion.DE
        lat in 36.6..47.1 && lon in 6.6..18.6 -> SportRegion.IT
        lat in 42.3..51.1 && lon in -4.8..8.3 -> SportRegion.FR
        lat in -44.0..-10.5 && lon in 112.9..154.0 -> SportRegion.AU
        lat in -33.8..5.3 && lon in -74.0..-34.7 -> SportRegion.BR
        lat in -55.1..-21.7 && lon in -73.6..-53.6 -> SportRegion.AR
        lat in 14.5..32.7 && lon in -118.4..-86.7 -> SportRegion.MX
        lat in 6.5..35.7 && lon in 68.1..97.4 -> SportRegion.IN
        else -> null
    }
}
