package com.example.ui.screens

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.HighlightVideo
import com.example.data.model.NewsArticle
import com.example.data.model.NewsTranslation
import com.example.data.model.SavedNewsArticle
import com.example.data.model.SportLeague
import com.example.ui.components.LiveVideoPlayerCard
import com.example.ui.components.PredictiveBackGestureController
import com.example.ui.components.ProgressiveGlassHeader
import com.example.ui.components.RegionPickerSheet
import com.example.ui.components.RegionRecommendationChip
import com.example.ui.components.SettingsActionButton
import com.example.ui.components.leagueIcon
import com.example.ui.components.predictiveBackSurface
import com.example.ui.components.segmentedListItemShape
import com.example.util.RegionUiState
import com.example.util.SportRegion
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.extraStrings
import com.example.ui.i18n.localizedDisplayName
import com.example.ui.i18n.localizedShortName
import com.example.ui.viewmodel.StandingsNewsUiState
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import com.example.util.openSafeExternalUrl
import com.example.util.parseSafeWebUri
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume

private val articleHttpClient: okhttp3.OkHttpClient by lazy {
    okhttp3.OkHttpClient.Builder()
        .connectTimeout(8, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
        .callTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        // Reuse connections across article opens and retry a dropped
        // connection once instead of showing an empty reader.
        .connectionPool(okhttp3.ConnectionPool(4, 5, java.util.concurrent.TimeUnit.MINUTES))
        .retryOnConnectionFailure(true)
        .build()
}
// Numeric HTML entities (&#8217; / &#x2019;) appear constantly in article
// bodies; decode them so full text never shows raw entity codes.
private val articleNumericEntityRegex = Regex("&#(x[0-9a-fA-F]+|[0-9]+);")
private fun decodeArticleEntities(text: String): String {
    val numericDecoded = articleNumericEntityRegex.replace(text) { m ->
        val raw = m.groupValues[1]
        val code = if (raw.startsWith("x") || raw.startsWith("X")) {
            raw.drop(1).toIntOrNull(16)
        } else {
            raw.toIntOrNull()
        }
        // Keep the original text for invalid/out-of-range codes.
        if (code != null && code in 1..0x10FFFF) {
            String(Character.toChars(code))
        } else {
            m.value
        }
    }
    return numericDecoded
        .replace("&quot;", "\"")
        .replace("&apos;", "'")
        .replace("&rsquo;", "\u2019")
        .replace("&lsquo;", "\u2018")
        .replace("&rdquo;", "\u201D")
        .replace("&ldquo;", "\u201C")
        .replace("&mdash;", "\u2014")
        .replace("&ndash;", "\u2013")
        .replace("&hellip;", "\u2026")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&nbsp;", " ")
        // &amp; last: decoding it first would turn "&amp;quot;" into a quote.
        .replace("&amp;", "&")
}
// Parsed full-text paragraphs per article id, so reopening the same story
// does not re-download and re-parse the whole page. Bounded LRU.
private val articleStripNoiseRegex = Regex("<(script|style|noscript)[^>]*>.*?</\\1>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
private val articleParagraphRegex = Regex("<p[^>]*>(.*?)</p>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
private val articleTagRegex = Regex("<[^>]+>")
private val articleWhitespaceRegex = Regex("\\s+")
private val articleParagraphCache = android.util.LruCache<String, List<String>>(24)


@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NewsScreen(
    state: StandingsNewsUiState,
    activeVideo: HighlightVideo?,
    onSelectLeague: (SportLeague) -> Unit,
    onPlayVideo: (HighlightVideo) -> Unit,
    onCloseVideo: () -> Unit,
    onRefresh: () -> Unit,
    translations: Map<String, NewsTranslation> = emptyMap(),
    translatingKeys: Set<String> = emptySet(),
    isTranslatingFeed: Boolean = false,
    onTranslateArticle: (NewsArticle, String) -> Unit = { _, _ -> },
    onTranslateFeed: (List<NewsArticle>, String) -> Unit = { _, _ -> },
    unreadAlertCount: Int = 0,
    onOpenSettings: () -> Unit = {},
    savedNews: List<SavedNewsArticle> = emptyList(),
    onToggleSaveArticle: (NewsArticle) -> Unit = {},
    regionState: RegionUiState = RegionUiState(),
    onSelectRegion: (SportRegion?) -> Unit = {},
    onLocateRegion: () -> Unit = {},
    onLocationPermissionDenied: () -> Unit = {},
    hazeState: HazeState = rememberHazeState(),
    modifier: Modifier = Modifier
) {
    val strings = appStrings
    val targetLangCode = strings.language.googleTranslateCode
    var showFeedTranslations by remember { mutableStateOf(true) }
    var readerArticle by remember { mutableStateOf<NewsArticle?>(null) }
    var showRegionPicker by remember { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var newsFilter by rememberSaveable { mutableIntStateOf(0) } // 0=All, 1=Video, 2=Saved
    val recommendedLeagues = remember(state.recommendedNewsLeagues, regionState.activeRegion) {
        state.recommendedNewsLeagues.ifEmpty { regionState.activeRegion.newsLeagues }
    }
    val videoScope = rememberCoroutineScope()
    val videoBackController = remember { PredictiveBackGestureController() }
    var videoHeightPx by remember { mutableFloatStateOf(400f) }

    val videoHaptic = LocalHapticFeedback.current
    val hasPlayableVideo = activeVideo != null && !activeVideo.streamUrl.isNullOrBlank()
    PredictiveBackHandler(enabled = hasPlayableVideo && readerArticle == null) { progressFlow: Flow<BackEventCompat> ->
        val gen = videoBackController.beginGesture()
        try {
            videoBackController.collectProgress(
                progressFlow = progressFlow,
                viewportHeightPx = videoHeightPx,
                haptic = videoHaptic,
                yDeltaScale = 0.6f
            )
            videoBackController.endGesture()
            onCloseVideo()
            videoScope.launch {
                videoBackController.resetIfGeneration(gen)
            }
        } catch (e: CancellationException) {
            videoScope.launch {
                videoBackController.animateBackToRest()
            }
            throw e
        }
    }

    val savedIds = remember(savedNews) { savedNews.map { it.articleId }.toSet() }
    val context = LocalContext.current
    val ambientPrimary = MaterialTheme.colorScheme.primary
    val ambientTertiary = MaterialTheme.colorScheme.tertiary
    val playableVideos = remember(state.videos) {
        state.videos.filter { !it.streamUrl.isNullOrBlank() || !it.externalUrl.isNullOrBlank() }.distinctBy { it.id }
    }
    val hasAnyTranslated = remember(state.news, translations, targetLangCode) {
        state.news.any { translations.containsKey("${it.id}:$targetLangCode") }
    }
    val displayedNews = remember(state.news, savedNews, searchQuery, newsFilter) {
        val base = when (newsFilter) {
            1 -> state.news.filter { it.isVideo }
            2 -> savedNews.map { s ->
                NewsArticle(
                    id = s.articleId,
                    league = SportLeague.fromId(s.leagueId),
                    headline = s.headline,
                    description = s.description,
                    imageUrl = s.imageUrl,
                    articleUrl = s.articleUrl,
                    videoUrl = s.videoUrl,
                    publishedDisplay = s.publishedDisplay,
                    isVideo = s.isVideo
                )
            }
            else -> state.news
        }
        val q = searchQuery.trim()
        val filtered = if (q.isEmpty()) base else base.filter { it.headline.contains(q, ignoreCase = true) || it.description.contains(q, ignoreCase = true) }
        // One story once: duplicate ids (e.g. from the saved list) would
        // otherwise repeat the lead story in the feed below it.
        filtered.distinctBy { it.id }
    }
    val leadArticle = displayedNews.firstOrNull()
    val restNews = remember(displayedNews, leadArticle?.id) {
        displayedNews.drop(1).filter { it.id != leadArticle?.id }
    }
    val listState = rememberLazyListState()
    LaunchedEffect(state.selectedNewsLeague, newsFilter) {
        listState.scrollToItem(0)
    }
    val density = LocalDensity.current
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val headerHeightDp = remember(headerHeightPx, density) {
        if (headerHeightPx > 0) with(density) { headerHeightPx.toDp() } else 132.dp
    }
    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 12 }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val pullRefreshState = rememberPullToRefreshState()
        val isRefreshing = state.isLoadingNews && state.news.isNotEmpty()
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            state = pullRefreshState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = pullRefreshState,
                    isRefreshing = isRefreshing,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = headerHeightDp + 4.dp)
                )
            },
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter)
        ) {
            if (state.isLoadingNews && state.news.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = headerHeightDp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ContainedLoadingIndicator(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            indicatorColor = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = strings.loadingNews,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else if (state.news.isEmpty() && state.videos.isEmpty() && newsFilter != 2) {
                val extra = extraStrings
                val hasError = !state.newsError.isNullOrBlank()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = headerHeightDp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 32.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (hasError) {
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f)
                            } else {
                                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                            },
                            modifier = Modifier.size(60.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (hasError) Icons.Rounded.WifiOff else Icons.Rounded.Newspaper,
                                    contentDescription = null,
                                    tint = if (hasError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Text(
                            text = if (hasError) extra.newsErrorRetryTitle else strings.noNewsFound,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onRefresh,
                            shapes = ButtonDefaults.shapes(),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("news_retry_button")
                        ) {
                            Text(strings.retry)
                        }
                    }
                }
            } else {
                val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(hazeState),
                    contentPadding = PaddingValues(top = headerHeightDp + 8.dp, bottom = navBarBottom + 98.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (activeVideo != null && !activeVideo.streamUrl.isNullOrBlank()) {
                        item(key = "active_video_player") {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                                    .animateItem(
                                        fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                        fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                                        placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                                    )
                                    .graphicsLayer {
                                        if (size.height > 1f) videoHeightPx = size.height
                                    }
                                    .predictiveBackSurface(
                                        controller = videoBackController,
                                        active = true,
                                        maxScaleReduction = 0.08f,
                                        cornerRadius = 28.dp
                                    )
                            ) {
                                LiveVideoPlayerCard(
                                    streamUrl = activeVideo.streamUrl,
                                    title = activeVideo.title,
                                    onClose = onCloseVideo
                                )
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = activeVideo.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 3,
                                            modifier = Modifier.weight(1f)
                                        )
                                        FilledTonalButton(
                                            onClick = onCloseVideo,
                                            shapes = ButtonDefaults.shapes(),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text(strings.close)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "news_search_and_filters") {
                        val extra = extraStrings
                        val newsLocale = LocalLocale.current.platformLocale
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 8.dp)
                        ) {
                            val filters = listOf(
                                extra.filterAll,
                                extra.filterVideo,
                                if (savedNews.isNotEmpty()) String.format(newsLocale, extra.filterSavedCountFormat, savedNews.size) else extra.filterSaved
                            )
                            val filterHaptic = LocalHapticFeedback.current
                            val filterInteractions = remember(filters.size) { List(filters.size) { MutableInteractionSource() } }
                            ButtonGroup(
                                overflowIndicator = { menuState ->
                                    ButtonGroupDefaults.OverflowIndicator(menuState = menuState)
                                },
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                filters.forEachIndexed { idx, label ->
                                    customItem(
                                        buttonGroupContent = {
                                            ToggleButton(
                                                checked = newsFilter == idx,
                                                onCheckedChange = {
                                                    if (newsFilter != idx) {
                                                        filterHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        newsFilter = idx
                                                    }
                                                },
                                                shapes = when (idx) {
                                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                                    filters.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                                },
                                                colors = ToggleButtonDefaults.colors(
                                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    checkedContainerColor = MaterialTheme.colorScheme.primary,
                                                    checkedContentColor = MaterialTheme.colorScheme.onPrimary
                                                ),
                                                interactionSource = filterInteractions[idx],
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .animateWidth(filterInteractions[idx])
                                                    .heightIn(min = 48.dp)
                                                    .testTag("news_filter_$idx")
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 2
                                                )
                                            }
                                        },
                                        menuContent = { menuState ->
                                            DropdownMenuItem(
                                                text = { Text(label) },
                                                onClick = {
                                                    newsFilter = idx
                                                    menuState.dismiss()
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (displayedNews.isEmpty() && (searchQuery.isNotBlank() || newsFilter != 0 || playableVideos.isEmpty())) {
                        item(key = "news_empty_filtered") {
                            val extra = extraStrings
                            val emptyLocale = LocalLocale.current.platformLocale
                            Surface(
                                shape = RoundedCornerShape(28.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)
                            ) {
                                Text(
                                    text = when {
                                        newsFilter == 2 -> extra.savedEmptyHint
                                        newsFilter == 1 -> extra.videoEmptyHint
                                        searchQuery.isNotBlank() -> String.format(emptyLocale, extra.newsEmptySearchFormat, searchQuery)
                                        else -> strings.noNewsFound
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 28.dp)
                                )
                            }
                        }
                    }

                    // 1. Lead Cover Story comes FIRST for strong editorial magazine hierarchy
                    if (leadArticle != null) {
                        item(key = "lead_${leadArticle.id}") {
                            val leadTrans = if (showFeedTranslations) translations["${leadArticle.id}:$targetLangCode"] else null
                            NewsLeadHeroCard(
                                article = leadArticle,
                                translation = leadTrans,
                                isSaved = leadArticle.id in savedIds,
                                onToggleSave = { onToggleSaveArticle(leadArticle) },
                                onClick = { readerArticle = leadArticle },
                                modifier = Modifier
                                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                                    .animateItem(fadeInSpec = MaterialTheme.motionScheme.fastEffectsSpec(), fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(), placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                            )
                        }
                    }

                    // 2. Horizontal Highlight Videos carousel with edge-to-edge scrolling & snap
                    if (playableVideos.isNotEmpty() && newsFilter != 2) {
                        item(key = "highlights_strip") {
                            val clipState = rememberLazyListState()
                            val clipSnap = rememberSnapFlingBehavior(lazyListState = clipState)
                            LazyRow(
                                state = clipState,
                                flingBehavior = clipSnap,
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                            ) {
                                items(playableVideos, key = { it.id }, contentType = { "highlight_clip" }) { video ->
                                    HighlightClipCard(
                                        video = video,
                                        onClick = {
                                            if (!video.streamUrl.isNullOrBlank()) {
                                                onPlayVideo(video)
                                            } else if (!video.externalUrl.isNullOrBlank()) {
                                                openSafeExternalUrl(context, video.externalUrl)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 3. Clean Editorial Feed
                    if (restNews.isNotEmpty()) {
                    itemsIndexed(restNews, key = { _, it -> it.id }, contentType = { _, _ -> "news_row" }) { idx, article ->
                        val rowTrans = if (showFeedTranslations) translations["${article.id}:$targetLangCode"] else null
                        NewsCompactRowCard(
                            article = article,
                            translation = rowTrans,
                            isSaved = article.id in savedIds,
                            onToggleSave = { onToggleSaveArticle(article) },
                            onClick = { readerArticle = article },
                            shape = segmentedListItemShape(idx, restNews.size),
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .animateItem(fadeInSpec = MaterialTheme.motionScheme.fastEffectsSpec(), fadeOutSpec = MaterialTheme.motionScheme.fastEffectsSpec(), placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec())
                        )
                    }
                }
            }
        }

        // Progressive Frosted-Glass Floating Header with sleek 1-tap Translate toggle
        ProgressiveGlassHeader(
            hazeState = hazeState,
            isScrolled = isScrolled,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .onSizeChanged { headerHeightPx = it.height }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally)
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = strings.navNews,
                        style = MaterialTheme.typography.headlineMediumEmphasized,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 2,
                        overflow = TextOverflow.Visible,
                        modifier = Modifier.semantics { heading() }
                    )
                    val newsRecPreview = remember(recommendedLeagues, strings.language) {
                        recommendedLeagues.take(4).joinToString(" · ") { it.localizedShortName(strings.language) }
                    }
                    Text(
                        text = if (state.selectedNewsLeague == SportLeague.ALL && newsRecPreview.isNotBlank()) {
                            String.format(
                                LocalLocale.current.platformLocale,
                                extraStrings.newsRecSubtitleFormat,
                                regionState.activeRegion.displayName(strings.language),
                                newsRecPreview
                            )
                        } else {
                            state.selectedNewsLeague.localizedDisplayName(strings.language)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }

                AnimatedVisibility(
                    visible = state.news.isNotEmpty(),
                    enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
                    exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec())
                ) {
                    val activeTrans = isTranslatingFeed || (hasAnyTranslated && showFeedTranslations)
                    val containerColor by animateColorAsState(
                        targetValue = if (activeTrans) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        label = "news_trans_btn_bg"
                    )
                    FilledTonalIconButton(
                        enabled = !isTranslatingFeed,
                        onClick = {
                            if (hasAnyTranslated) {
                                showFeedTranslations = !showFeedTranslations
                            } else {
                                showFeedTranslations = true
                                onTranslateFeed(state.news, targetLangCode)
                            }
                        },
                        shapes = IconButtonDefaults.shapes(),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = containerColor,
                            contentColor = if (activeTrans) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        ),
                        modifier = Modifier.testTag("news_translate_feed_button")
                    ) {
                        if (isTranslatingFeed) {
                            LoadingIndicator(modifier = Modifier.size(20.dp).semantics { contentDescription = strings.translateFeedAction })
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = when {
                                    hasAnyTranslated && showFeedTranslations -> strings.showOriginalText
                                    hasAnyTranslated -> strings.showTranslatedText
                                    else -> strings.translateFeedAction
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                SettingsActionButton(
                    unreadCount = unreadAlertCount,
                    onClick = onOpenSettings,
                    testTag = "news_settings_button"
                )
            }

            RegionRecommendationChip(
                regionState = regionState,
                leagues = recommendedLeagues,
                onClick = { showRegionPicker = true },
                testTag = "news_region_chip",
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp)
            )
        }
    }

    if (showRegionPicker) {
        RegionPickerSheet(
            regionState = regionState,
            onSelectRegion = onSelectRegion,
            onLocateWithPermission = onLocateRegion,
            onLocationPermissionDenied = onLocationPermissionDenied,
            onDismiss = { showRegionPicker = false }
        )
    }

    readerArticle?.let { article ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val transKey = "${article.id}:$targetLangCode"
        val translation = translations[transKey]
        val isTranslating = transKey in translatingKeys
        var showTranslationInReader by remember(article.id, targetLangCode) { mutableStateOf(true) }
        var fullParagraphs by remember(article.id) {
            mutableStateOf(articleParagraphCache.get(article.id).orEmpty())
        }
        var loadingFull by remember(article.id) { mutableStateOf(false) }
        LaunchedEffect(article.id) {
            if (fullParagraphs.isNotEmpty()) return@LaunchedEffect
            val url = article.articleUrl ?: return@LaunchedEffect
            val cachedParagraphs = articleParagraphCache.get(article.id)
            if (cachedParagraphs != null) {
                fullParagraphs = cachedParagraphs
                return@LaunchedEffect
            }
            val safeUri = parseSafeWebUri(article.articleUrl) ?: return@LaunchedEffect
            loadingFull = true
            val fetched = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                runCatching {
                    val req = okhttp3.Request.Builder().url(safeUri.toString())
                        .header("User-Agent", "Mozilla/5.0 (Android) SportsScores")
                        .build()
                    val call = articleHttpClient.newCall(req)
                    val html = suspendCancellableCoroutine<String> { cont ->
                        cont.invokeOnCancellation { call.cancel() }
                        call.enqueue(object : okhttp3.Callback {
                            override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {
                                if (cont.isActive) cont.resume("")
                            }

                            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                                val bodyText = response.use { resp ->
                                    if (!resp.isSuccessful) return@use ""
                                    val type = resp.header("Content-Type").orEmpty()
                                    if (type.isNotBlank() && !type.contains("html", ignoreCase = true)) return@use ""
                                    val stream = resp.body?.byteStream() ?: return@use ""
                                    val out = java.io.ByteArrayOutputStream()
                                    val buf = ByteArray(8192)
                                    var total = 0
                                    while (total < 1_500_000) {
                                        val read = stream.read(buf, 0, minOf(buf.size, 1_500_000 - total))
                                        if (read <= 0) break
                                        out.write(buf, 0, read)
                                        total += read
                                    }
                                    out.toString(Charsets.UTF_8.name())
                                }
                                if (cont.isActive) cont.resume(bodyText)
                            }
                        })
                    }
                    val cleanedHtml = articleStripNoiseRegex.replace(html, " ")
                    articleParagraphRegex
                        .findAll(cleanedHtml)
                        .map { m ->
                            decodeArticleEntities(m.groupValues[1].replace(articleTagRegex, ""))
                                .replace(articleWhitespaceRegex, " ").trim()
                        }
                        .filter { it.length >= 60 }
                        .distinct()
                        .take(40)
                        .toList()
                }.getOrDefault(emptyList())
            }
            if (fetched.isNotEmpty()) {
                articleParagraphCache.put(article.id, fetched)
            }
            fullParagraphs = fetched
            loadingFull = false
        }
        val showingTranslated = translation != null && showTranslationInReader

        ModalBottomSheet(
            onDismissRequest = { readerArticle = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    var sheetImgFailed by remember(article.imageUrl) { mutableStateOf(false) }
                    if (!article.imageUrl.isNullOrBlank() && !sheetImgFailed) {
                        val sheetImgRequest = remember(article.imageUrl, context) {
                            ImageRequest.Builder(context)
                                .data(article.imageUrl)
                                .crossfade(150)
                                .size(1080, 608)
                                .memoryCachePolicy(CachePolicy.ENABLED)
                                .diskCachePolicy(CachePolicy.ENABLED)
                                .build()
                        }
                        AsyncImage(
                            model = sheetImgRequest,
                            contentDescription = article.headline,
                            onError = { sheetImgFailed = true },
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                                            MaterialTheme.colorScheme.surfaceContainerHighest
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = leagueIcon(article.league),
                                contentDescription = article.headline,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = article.league.localizedShortName(strings.language),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = article.publishedDisplay,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val isSaved = article.id in savedIds
                            val bookmarkBg by animateColorAsState(
                                targetValue = if (isSaved) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                                label = "reader_bm_bg"
                            )
                            val bookmarkFg by animateColorAsState(
                                targetValue = if (isSaved) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                                label = "reader_bm_fg"
                            )
                            FilledTonalIconButton(
                                onClick = { onToggleSaveArticle(article) },
                                shapes = IconButtonDefaults.shapes(),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = bookmarkBg,
                                    contentColor = bookmarkFg
                                ),
                                modifier = Modifier.testTag("reader_bookmark_button")
                            ) {
                                AnimatedBookmarkIcon(
                                    isSaved = isSaved,
                                    contentDescription = if (isSaved) extraStrings.unsaveArticleCd else extraStrings.saveArticleCd,
                                    tint = bookmarkFg,
                                    iconSize = 20.dp
                                )
                            }
                            if (!article.articleUrl.isNullOrBlank()) {
                                val shareArticleLabel = extraStrings.shareArticleCd
                                FilledTonalIconButton(
                                    onClick = {
                                        val shareTitle = if (showingTranslated && translation != null) translation.headline else article.headline
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "${strings.shareScorePrefix}$shareTitle\n${article.articleUrl}")
                                        }
                                        runCatching {
                                            context.startActivity(Intent.createChooser(shareIntent, shareArticleLabel))
                                        }
                                    },
                                    shapes = IconButtonDefaults.shapes(),
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("reader_share_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = shareArticleLabel,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    FilledTonalButton(
                        enabled = !isTranslating,
                        onClick = {
                            when {
                                isTranslating -> Unit
                                translation == null -> {
                                    showTranslationInReader = true
                                    onTranslateArticle(article, targetLangCode)
                                }
                                else -> showTranslationInReader = !showTranslationInReader
                            }
                        },
                        shapes = ButtonDefaults.shapes(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("reader_google_translate_button")
                    ) {
                        if (isTranslating) {
                            LoadingIndicator(modifier = Modifier.size(16.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when {
                                isTranslating -> strings.translatingViaGoogle
                                showingTranslated -> strings.showOriginalText
                                translation != null -> strings.showTranslatedText
                                else -> strings.translateViaGoogle
                            },
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            maxLines = 2
                        )
                    }
                }

                if (showingTranslated && translation != null) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                    ) {
                        val attribution = if (!translation.detectedSourceLang.isNullOrBlank()) {
                            String.format(
                                LocalLocale.current.platformLocale,
                                strings.googleTranslateAttributionFormat,
                                translation.detectedSourceLang.uppercase(Locale.ROOT),
                                strings.language.nativeLabel
                            )
                        } else {
                            strings.googleTranslateSimpleAttribution
                        }
                        Text(
                            text = attribution,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                val readerMotion = MaterialTheme.motionScheme
                AnimatedContent(
                    targetState = showingTranslated,
                    transitionSpec = {
                        fadeIn(readerMotion.defaultEffectsSpec())
                            .togetherWith(fadeOut(readerMotion.fastEffectsSpec()))
                    },
                    label = "reader_translation_crossfade"
                ) { isTrans ->
                    val displayTitle = if (isTrans && translation != null) translation.headline else article.headline
                    val displayBody = if (isTrans && translation != null) translation.description else article.description
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.headlineSmallEmphasized.copy(lineHeight = 32.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (displayBody.isNotBlank()) {
                            Text(
                                text = displayBody,
                                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                val displayDesc = if (showingTranslated && translation != null) translation.description else article.description
                if (loadingFull) {
                    ContainedLoadingIndicator(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                }
                val visibleParagraphs = remember(fullParagraphs, displayDesc) {
                    fullParagraphs.filter { !displayDesc.contains(it.take(40)) }
                }
                visibleParagraphs
                    .forEach { para ->
                        Text(
                            text = para,
                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 27.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                if (!loadingFull && visibleParagraphs.isEmpty() && !article.articleUrl.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = extraStrings.newsArticleFallbackHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }

                if (!article.articleUrl.isNullOrBlank()) {
                    Button(
                        onClick = {
                            openSafeExternalUrl(context, article.articleUrl)
                        },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("reader_open_original_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.readFullArticle, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AnimatedBookmarkIcon(
    isSaved: Boolean,
    contentDescription: String,
    tint: Color,
    iconSize: androidx.compose.ui.unit.Dp
) {
    val motion = MaterialTheme.motionScheme
    val pop = remember { Animatable(1f) }
    var initialized by remember { mutableStateOf(false) }
    LaunchedEffect(isSaved) {
        if (!initialized) {
            initialized = true
            return@LaunchedEffect
        }
        pop.animateTo(if (isSaved) 1.2f else 0.85f, motion.fastSpatialSpec())
        pop.animateTo(1f, motion.fastSpatialSpec())
    }
    AnimatedContent(
        targetState = isSaved,
        transitionSpec = {
            (scaleIn(motion.fastSpatialSpec(), initialScale = 0.65f) + fadeIn(motion.fastEffectsSpec()))
                .togetherWith(scaleOut(motion.fastSpatialSpec(), targetScale = 0.65f) + fadeOut(motion.fastEffectsSpec()))
        },
        label = "bookmark_icon_pop",
        modifier = Modifier.graphicsLayer {
            scaleX = pop.value
            scaleY = pop.value
        }
    ) { saved ->
        Icon(
            imageVector = if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HighlightClipCard(
    video: HighlightVideo,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "clip_press_scale"
    )
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .width(248.dp)
            .graphicsLayer {
                val s = scale.value
                scaleX = s
                scaleY = s
            }
            .testTag("highlight_card_${video.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            )
                        )
                    )
            ) {
                val clipContext = LocalContext.current
                var clipFailed by remember(video.thumbnailUrl) { mutableStateOf(false) }
                if (!video.thumbnailUrl.isNullOrBlank() && !clipFailed) {
                    val clipRequest = remember(video.thumbnailUrl, clipContext) {
                        ImageRequest.Builder(clipContext)
                            .data(video.thumbnailUrl)
                            .crossfade(150)
                            .size(720, 405)
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .build()
                    }
                    AsyncImage(
                        model = clipRequest,
                        contentDescription = video.title,
                        onError = { clipFailed = true },
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0x18000000), Color(0x99090D16))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0x99FFFFFF),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color(0xFF0E1320),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0xCC090D16),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = video.durationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = video.leagueName.uppercase(LocalLocale.current.platformLocale),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.2.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall.copy(lineHeight = 20.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    overflow = TextOverflow.Visible
                )
                if (video.description.isNotBlank()) {
                    Text(
                        text = video.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        overflow = TextOverflow.Visible
                    )
                }
            }
        }
    }
}

@Composable
private fun NewsLeadHeroCard(
    article: NewsArticle,
    translation: NewsTranslation? = null,
    isSaved: Boolean = false,
    onToggleSave: () -> Unit = {},
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = appStrings
    val saveHaptic = LocalHapticFeedback.current

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .fillMaxWidth()
            .testTag("news_card_${article.id}")
    ) {
        // Min-height, not a fixed aspect ratio: a long headline/description
        // grows the card instead of being clipped by the cover frame.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 264.dp)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                    )
                )
        ) {
            val heroContext = LocalContext.current
            var heroFailed by remember(article.imageUrl) { mutableStateOf(false) }
            if (!article.imageUrl.isNullOrBlank() && !heroFailed) {
                val heroRequest = remember(article.imageUrl, heroContext) {
                    ImageRequest.Builder(heroContext)
                        .data(article.imageUrl)
                        .crossfade(150)
                        .size(1080, 743)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .build()
                }
                AsyncImage(
                    model = heroRequest,
                    contentDescription = stringResource(R.string.cd_news_thumbnail),
                    onError = { heroFailed = true },
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = leagueIcon(article.league),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.24f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(24.dp)
                        .size(96.dp)
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x66090D16),
                            0.28f to Color.Transparent,
                            0.55f to Color(0x38090D16),
                            1.0f to Color(0xEC090D16)
                        )
                    )
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { saveHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onToggleSave() }
                    .testTag("news_hero_save_${article.id}")
            ) {
                val heroSaveBg by animateColorAsState(
                    targetValue = if (isSaved) MaterialTheme.colorScheme.primary else Color(0x99090D16),
                    animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                    label = "hero_bm_bg"
                )
                Surface(
                    shape = CircleShape,
                    color = heroSaveBg,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AnimatedBookmarkIcon(
                            isSaved = isSaved,
                            contentDescription = if (isSaved) extraStrings.unsaveArticleCd else extraStrings.saveArticleCd,
                            tint = Color.White,
                            iconSize = 20.dp
                        )
                    }
                }
            }
            if (article.isVideo) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xB8FFFFFF),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = strings.videoNewsLabel,
                            tint = Color(0xFF0E1320),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 112.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                        Text(
                            text = article.league.localizedShortName(strings.language),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = article.publishedDisplay,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    if (translation != null) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = translation?.headline ?: article.headline,
                    style = MaterialTheme.typography.headlineSmallEmphasized.copy(lineHeight = 30.sp),
                    color = Color.White,
                    overflow = TextOverflow.Visible
                )
                val descText = translation?.description?.takeIf { it.isNotBlank() } ?: article.description
                if (descText.isNotBlank()) {
                    Text(
                        text = descText,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = Color.White.copy(alpha = 0.82f),
                        overflow = TextOverflow.Visible
                    )
                }
            }
        }
    }
}

@Composable
private fun NewsCompactRowCard(
    article: NewsArticle,
    translation: NewsTranslation? = null,
    isSaved: Boolean = false,
    onToggleSave: () -> Unit = {},
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.largeIncreased
) {
    val strings = appStrings
    val saveHaptic = LocalHapticFeedback.current

    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .fillMaxWidth()
            .testTag("news_card_${article.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = article.league.localizedShortName(strings.language),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "· ${article.publishedDisplay}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Visible,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (translation != null) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = translation?.headline ?: article.headline,
                    style = MaterialTheme.typography.titleSmall.copy(lineHeight = 20.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    overflow = TextOverflow.Visible
                )
                val deck = translation?.description?.takeIf { it.isNotBlank() } ?: article.description
                if (deck.isNotBlank()) {
                    Text(
                        text = deck,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        overflow = TextOverflow.Visible
                    )
                }
            }
            Box(
                modifier = Modifier
                    .width(104.dp)
                    .height(84.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                val rowContext = LocalContext.current
                var rowImgFailed by remember(article.imageUrl) { mutableStateOf(false) }
                if (!article.imageUrl.isNullOrBlank() && !rowImgFailed) {
                    val rowRequest = remember(article.imageUrl, rowContext) {
                        ImageRequest.Builder(rowContext)
                            .data(article.imageUrl)
                            .crossfade(150)
                            .size(320, 260)
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .build()
                    }
                    AsyncImage(
                        model = rowRequest,
                        contentDescription = stringResource(R.string.cd_news_thumbnail),
                        onError = { rowImgFailed = true },
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = leagueIcon(article.league),
                        contentDescription = stringResource(R.string.cd_news_thumbnail),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                        modifier = Modifier.size(30.dp)
                    )
                }
                if (article.isVideo) {
                    Icon(
                        imageVector = Icons.Rounded.PlayCircleFilled,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(28.dp)
                    )
                }
                Box(
                    contentAlignment = Alignment.TopEnd,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { saveHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onToggleSave() }
                        .padding(6.dp)
                        .testTag("news_save_${article.id}")
                ) {
                    val rowSaveBg by animateColorAsState(
                        targetValue = if (isSaved) MaterialTheme.colorScheme.primary else Color(0x99090D16),
                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        label = "row_bm_bg"
                    )
                    Surface(
                        shape = CircleShape,
                        color = rowSaveBg,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            AnimatedBookmarkIcon(
                                isSaved = isSaved,
                                contentDescription = if (isSaved) extraStrings.unsaveArticleCd else extraStrings.saveArticleCd,
                                tint = Color.White,
                                iconSize = 16.dp
                            )
                        }
                    }
                }
            }
        }
    }
}
