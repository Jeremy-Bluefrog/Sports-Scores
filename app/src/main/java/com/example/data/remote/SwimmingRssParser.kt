package com.example.data.remote

import android.text.Html
import android.util.Xml
import com.example.data.model.NewsArticle
import com.example.data.model.SportLeague
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.text.SimpleDateFormat
import java.util.Locale

object SwimmingRssParser {

    const val SWIMSWAM_FEED_URL = "https://swimswam.com/feed/"
    const val SWIMMING_WORLD_FEED_URL = "https://www.swimmingworldmagazine.com/news/feed/"

    private val imgSrcRegex = Regex("""<img[^>]+src=["'](https://[^"']+)["']""", RegexOption.IGNORE_CASE)
    private val whitespaceRegex = Regex("""\s+""")
    private val rfc822Patterns = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z",
        "EEE, dd MMM yyyy HH:mm:ss z"
    )
    private val rfc822Formatters: ThreadLocal<List<SimpleDateFormat>> = object : ThreadLocal<List<SimpleDateFormat>>() {
        override fun initialValue(): List<SimpleDateFormat> = rfc822Patterns.map { SimpleDateFormat(it, Locale.US) }
    }

    fun parse(xml: String, sourceTag: String, maxItems: Int = 12): List<NewsArticle> = runCatching {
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
                            val urlAttr = parser.getAttributeValue(null, "url")?.trim()
                            if (!urlAttr.isNullOrBlank() && urlAttr.startsWith("https://") && imageUrl == null) {
                                imageUrl = urlAttr
                            }
                        }
                    } else if (itemDepth != -1 && (tag == "media:content" || tag == "media:thumbnail")) {
                        // Also allow nested media:group -> media:content thumbnails
                        val urlAttr = parser.getAttributeValue(null, "url")?.trim()
                        if (!urlAttr.isNullOrBlank() && urlAttr.startsWith("https://") && imageUrl == null) {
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
                        val cleanTitle = decodeHtml(titleBuf.toString()).trim()
                        val cleanLink = linkBuf.toString().trim().takeIf { it.startsWith("https://") }
                        if (cleanTitle.isNotBlank()) {
                            val contentStr = contentBuf.toString()
                            val descStr = descBuf.toString()
                            val resolvedImg = imageUrl
                                ?: imgSrcRegex.find(contentStr)?.groupValues?.getOrNull(1)
                                ?: imgSrcRegex.find(descStr)?.groupValues?.getOrNull(1)
                            val rawDesc = if (descStr.isNotBlank()) descStr else contentStr
                            val cleanDesc = decodeHtml(rawDesc)
                                .replace(whitespaceRegex, " ")
                                .trim()
                                .take(240)
                            val stableKey = (cleanLink ?: cleanTitle).hashCode().toUInt().toString(16)
                            items.add(
                                NewsArticle(
                                    id = "swim_${sourceTag}_$stableKey",
                                    league = SportLeague.SWIMMING,
                                    headline = cleanTitle,
                                    description = cleanDesc,
                                    imageUrl = resolvedImg,
                                    articleUrl = cleanLink,
                                    videoUrl = null,
                                    publishedDisplay = formatRelativePubDate(pubDateBuf.toString().trim()),
                                    isVideo = false,
                                    publishedMillis = parsePubDateMillis(pubDateBuf.toString().trim())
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
        if (raw.isBlank()) return "近期"
        val formatters = rfc822Formatters.get() ?: return "近期"
        for (sdf in formatters) {
            val millis = try {
                sdf.parse(raw)?.time
            } catch (_: Exception) {
                null
            }
            if (millis != null && millis > 0L) {
                val diffMin = ((System.currentTimeMillis() - millis) / 60_000L).coerceAtLeast(0L)
                return when {
                    diffMin < 2 -> "剛剛"
                    diffMin < 60 -> "$diffMin 分鐘前"
                    diffMin < 1440 -> "${diffMin / 60} 小時前"
                    else -> "${diffMin / 1440} 天前"
                }
            }
        }
        return "近期"
    }
}
