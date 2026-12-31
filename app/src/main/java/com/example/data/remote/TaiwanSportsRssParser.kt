package com.example.data.remote

import android.text.Html
import android.util.Xml
import com.example.data.model.NewsArticle
import com.example.data.model.SportLeague
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Parses real, public Taiwan sports RSS feeds (自由體育 LTN Sports & 中央社體育 CNA Sports)
 * and tags each article to its matching Taiwan league ([SportLeague.CPBL], [SportLeague.PLG],
 * [SportLeague.TPBL], or [SportLeague.TW_SPORTS]).
 */
object TaiwanSportsRssParser {

    const val LTN_SPORTS_FEED_URL = "https://news.ltn.com.tw/rss/sports.xml"
    const val CNA_SPORTS_FEED_URL = "https://feeds.feedburner.com/rsscna/sport"

    private val imgSrcRegex = Regex(
        """<img[^>]+src=["'](https?://[^"']+)["']""",
        RegexOption.IGNORE_CASE
    )
    private val whitespaceRegex = Regex("""\s+""")
    private val rfc822Patterns = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z",
        "EEE, dd MMM yyyy HH:mm:ss z",
        "yyyy-MM-dd'T'HH:mm:ssZ",
        "yyyy-MM-dd'T'HH:mm:ss.SSSZ"
    )
    private val rfc822Formatters: ThreadLocal<List<SimpleDateFormat>> =
        object : ThreadLocal<List<SimpleDateFormat>>() {
            override fun initialValue(): List<SimpleDateFormat> =
                rfc822Patterns.map { SimpleDateFormat(it, Locale.US) }
        }

    private val cpblKeywords = listOf(
        "中職", "中華職棒", "cpbl", "中信兄弟", "統一獅", "樂天桃猿", "富邦悍將",
        "味全龍", "台鋼雄鷹", "台灣大賽", "總冠軍賽", "二軍", "冬盟", "經典賽",
        "12強", "台灣隊", "中華隊", "味全", "悍將", "桃猿", "雄鷹"
    )

    private val tpblKeywords = listOf(
        "tpbl", "新北國王", "福爾摩沙夢想家", "夢想家", "高雄全家海神", "全家海神",
        "臺北台新戰神", "台北台新戰神", "台新戰神", "新竹御嵿攻城獅", "御嵿攻城獅",
        "攻城獅", "桃園台啤永豐雲豹", "台啤永豐雲豹", "永豐雲豹", "雲豹",
        "新北中信特攻", "中信特攻", "特攻"
    )

    private val plgKeywords = listOf(
        "plg", "p. league+", "p.league+", "pleague", "富邦勇士", "臺北富邦勇士",
        "台北富邦勇士", "桃園璞園領航猿", "璞園領航猿", "領航猿", "台鋼獵鷹",
        "高雄鋼鐵人", "鋼鐵人", "洋基工程"
    )

    private val npbKeywords = listOf(
        "npb", "日職", "日本職棒", "讀賣巨人", "阪神虎", "軟銀鷹", "軟體銀行",
        "日本火腿", "歐力士", "東北樂天", "樂天金鷲", "廣島東洋鯉魚", "養樂多燕子",
        "橫濱dena", "中日龍", "西武獅", "千葉羅德", "古林睿煬", "宋家豪", "孫易磊", "徐若熙", "日本一"
    )

    private val kboKeywords = listOf(
        "kbo", "韓職", "韓國職棒", "起亞虎", "lg雙子", "三星獅", "斗山熊",
        "kt巫師", "ssg登陸者", "韓華鷹", "樂天巨人", "nc恐龍", "培證英雄"
    )

    private val easlKeywords = listOf(
        "easl", "東超", "東亞超級聯賽"
    )

    private val bLeagueKeywords = listOf(
        "b.league", "b聯盟", "日本職籃", "游艾喆", "阿巴西", "曾祥鈞"
    )

    private val sblKeywords = listOf(
        "sbl", "wsbl", "超級籃球聯賽", "台銀", "裕隆納智捷", "彰化柏力力", "台灣啤酒", "國泰人壽", "中華電信"
    )

    private val tvlKeywords = listOf(
        "tvl", "企排", "企業排球聯賽", "企業排球", "台中連莊", "屏東台電", "高雄台電", "臺北鯨華"
    )

    private val tpvlKeywords = listOf(
        "tpvl", "台灣職業排球聯盟", "職排", "台灣職排"
    )

    private val hblKeywords = listOf(
        "hbl", "高中籃球聯賽", "能仁家商", "南山高中", "松山高中", "光復高中", "淡水商工", "北一女中"
    )

    private val ubaKeywords = listOf(
        "uba", "大專籃球聯賽", "政治大學", "政大雄鷹", "健行科大", "世新大學", "輔仁大學", "文化大學"
    )

    private val tfplKeywords = listOf(
        "企甲", "企業甲級足球", "台電足球", "南市台鋼", "大同足球", "台北viking", "台灣企甲"
    )

    private val mulanKeywords = listOf(
        "木蘭聯賽", "木蘭女足", "台中藍鯨", "花蓮女足", "高雄陽信", "新北航源"
    )

    private val twLeagueSet = setOf(
        SportLeague.CPBL,
        SportLeague.PLG,
        SportLeague.TPBL,
        SportLeague.TW_SPORTS,
        SportLeague.NPB,
        SportLeague.KBO,
        SportLeague.EASL,
        SportLeague.B_LEAGUE,
        SportLeague.SBL,
        SportLeague.TVL,
        SportLeague.HBL,
        SportLeague.UBA,
        SportLeague.TPVL,
        SportLeague.TFPL,
        SportLeague.MULAN
    )

    fun isTaiwanRssLeague(league: SportLeague): Boolean = league in twLeagueSet

    fun parse(
        xml: String,
        sourceTag: String,
        maxItems: Int = 25
    ): List<NewsArticle> = runCatching {
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(StringReader(xml))
        }

        val items = mutableListOf<NewsArticle>()
        var depth = 0
        var itemDepth = -1
        var currentTag = ""
        val titleBuf = StringBuilder()
        val linkBuf = StringBuilder()
        val descBuf = StringBuilder()
        val contentBuf = StringBuilder()
        val pubDateBuf = StringBuilder()
        var imageUrl: String? = null

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT && items.size < maxItems) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    depth++
                    val tag = parser.name.orEmpty().lowercase(Locale.US)
                    if (tag == "item" && itemDepth == -1) {
                        itemDepth = depth
                        currentTag = ""
                        titleBuf.setLength(0)
                        linkBuf.setLength(0)
                        descBuf.setLength(0)
                        contentBuf.setLength(0)
                        pubDateBuf.setLength(0)
                        imageUrl = null
                    } else if (itemDepth != -1 && depth == itemDepth + 1) {
                        currentTag = tag
                        if (tag == "enclosure" || tag == "media:content" || tag == "media:thumbnail") {
                            val urlAttr = parser.getAttributeValue(null, "url")?.trim()?.toHttpsOrNull()
                            if (urlAttr != null && imageUrl == null) {
                                imageUrl = urlAttr
                            }
                        }
                    } else if (itemDepth != -1 && (tag == "media:content" || tag == "media:thumbnail")) {
                        val urlAttr = parser.getAttributeValue(null, "url")?.trim()?.toHttpsOrNull()
                        if (urlAttr != null && imageUrl == null) {
                            imageUrl = urlAttr
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    if (itemDepth != -1 && depth == itemDepth + 1) {
                        val text = parser.text.orEmpty()
                        when (currentTag) {
                            "title" -> titleBuf.append(text)
                            "link" -> linkBuf.append(text)
                            "description" -> descBuf.append(text)
                            "content:encoded" -> contentBuf.append(text)
                            "pubdate" -> pubDateBuf.append(text)
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    val tag = parser.name.orEmpty().lowercase(Locale.US)
                    if (tag == "item" && depth == itemDepth) {
                        val cleanTitle = decodeHtml(titleBuf.toString())
                            .replace(whitespaceRegex, " ")
                            .trim()
                        val cleanLink = linkBuf.toString().trim().toHttpsOrNull()
                        if (cleanTitle.isNotBlank()) {
                            val contentStr = contentBuf.toString()
                            val descStr = descBuf.toString()
                            val resolvedImg = imageUrl
                                ?: imgSrcRegex.find(contentStr)?.groupValues?.getOrNull(1)?.toHttpsOrNull()
                                ?: imgSrcRegex.find(descStr)?.groupValues?.getOrNull(1)?.toHttpsOrNull()
                            val rawDesc = if (descStr.isNotBlank()) descStr else contentStr
                            val cleanDesc = decodeHtml(rawDesc)
                                .replace(whitespaceRegex, " ")
                                .trim()
                                .take(240)
                            val detectedLeague = classifyLeague(cleanTitle, cleanDesc)
                            val pubRaw = pubDateBuf.toString().trim()
                            val stableKey = (cleanLink ?: cleanTitle).hashCode().toUInt().toString(16)
                            items.add(
                                NewsArticle(
                                    id = "tw_${sourceTag}_$stableKey",
                                    league = detectedLeague,
                                    headline = cleanTitle,
                                    description = cleanDesc,
                                    imageUrl = resolvedImg,
                                    articleUrl = cleanLink,
                                    videoUrl = null,
                                    publishedDisplay = formatRelativePubDate(pubRaw),
                                    isVideo = false,
                                    publishedMillis = parsePubDateMillis(pubRaw)
                                )
                            )
                        }
                        itemDepth = -1
                        currentTag = ""
                    } else if (depth == itemDepth + 1) {
                        currentTag = ""
                    }
                    depth--
                }
            }
            eventType = parser.next()
        }
        items
    }.getOrDefault(emptyList())

    internal fun classifyLeague(headline: String, description: String): SportLeague {
        val hay = (headline + " " + description).lowercase(Locale.ROOT)
        return when {
            headline.contains("TPBL", ignoreCase = true) || tpblKeywords.any { it in hay } -> SportLeague.TPBL
            headline.contains("PLG", ignoreCase = true) || plgKeywords.any { it in hay } -> SportLeague.PLG
            headline.contains("中職") || headline.contains("CPBL", ignoreCase = true) || cpblKeywords.any { it in hay } -> SportLeague.CPBL
            headline.contains("東超") || headline.contains("EASL", ignoreCase = true) || easlKeywords.any { it in hay } -> SportLeague.EASL
            headline.contains("日職") || headline.contains("NPB", ignoreCase = true) || npbKeywords.any { it in hay } -> SportLeague.NPB
            headline.contains("韓職") || headline.contains("KBO", ignoreCase = true) || kboKeywords.any { it in hay } -> SportLeague.KBO
            headline.contains("B聯盟") || headline.contains("B.League", ignoreCase = true) || bLeagueKeywords.any { it in hay } -> SportLeague.B_LEAGUE
            headline.contains("SBL", ignoreCase = true) || headline.contains("WSBL", ignoreCase = true) || sblKeywords.any { it in hay } -> SportLeague.SBL
            headline.contains("HBL", ignoreCase = true) || hblKeywords.any { it in hay } -> SportLeague.HBL
            headline.contains("UBA", ignoreCase = true) || ubaKeywords.any { it in hay } -> SportLeague.UBA
            headline.contains("TPVL", ignoreCase = true) || tpvlKeywords.any { it in hay } -> SportLeague.TPVL
            headline.contains("企排") || headline.contains("TVL", ignoreCase = true) || tvlKeywords.any { it in hay } -> SportLeague.TVL
            headline.contains("企甲") || tfplKeywords.any { it in hay } -> SportLeague.TFPL
            headline.contains("木蘭") || mulanKeywords.any { it in hay } -> SportLeague.MULAN
            else -> SportLeague.TW_SPORTS
        }
    }

    private fun String.toHttpsOrNull(): String? = when {
        startsWith("https://", ignoreCase = true) -> this
        startsWith("http://", ignoreCase = true) -> "https://" + substring(7)
        else -> null
    }

    private fun decodeHtml(raw: String): String =
        Html.fromHtml(raw, Html.FROM_HTML_MODE_COMPACT).toString()

    private fun parsePubDateMillis(raw: String): Long {
        if (raw.isBlank()) return 0L
        val formatters = rfc822Formatters.get() ?: return 0L
        for (sdf in formatters) {
            val millis = try { sdf.parse(raw)?.time } catch (_: Exception) { null }
            if (millis != null && millis > 0L) return millis
        }
        return 0L
    }

    private fun formatRelativePubDate(raw: String): String {
        val millis = parsePubDateMillis(raw)
        if (millis <= 0L) return "近期"
        val diffMin = ((System.currentTimeMillis() - millis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 2 -> "剛剛"
            diffMin < 60 -> "$diffMin 分鐘前"
            diffMin < 1440 -> "${diffMin / 60} 小時前"
            else -> "${diffMin / 1440} 天前"
        }
    }
}
