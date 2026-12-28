package com.example.ui.screens

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.HighlightVideo
import com.example.data.model.NewsArticle
import com.example.data.model.NewsTranslation
import com.example.data.model.SavedNewsArticle
import com.example.data.model.SportLeague
import com.example.ui.components.LeagueFilterRow
import com.example.ui.components.LiveVideoPlayerCard
import com.example.ui.components.PredictiveBackGestureController
import com.example.ui.components.ProgressiveGlassHeader
import com.example.ui.components.SettingsActionButton
import com.example.ui.components.leagueIcon
import com.example.ui.components.predictiveBackSurface
import com.example.ui.components.segmentedListItemShape
import androidx.compose.ui.semantics.Role
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.extraStrings
import com.example.ui.i18n.localizedDisplayName
import com.example.ui.i18n.localizedShortName
import com.example.ui.viewmodel.StandingsNewsUiState
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.Locale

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
    hazeState: HazeState = rememberHazeState(),
    modifier: Modifier = Modifier
) {
    val strings = appStrings
    val targetLangCode = strings.language.googleTranslateCode
    var showFeedTranslations by remember { mutableStateOf(true) }
    var readerArticle by remember { mutableStateOf<NewsArticle?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var newsFilter by remember { mutableIntStateOf(0) } // 0=All, 1=Video, 2=Saved
    val videoScope = rememberCoroutineScope()
    val videoBackController = remember { PredictiveBackGestureController() }
    var videoHeightPx by remember { mutableFloatStateOf(400f) }

    PredictiveBackHandler(enabled = activeVideo != null && readerArticle == null) { progressFlow: Flow<BackEventCompat> ->
        var initialTouchY: Float? = null
        try {
            progressFlow.collect { event ->
                if (initialTouchY == null) initialTouchY = event.touchY
                val yDelta = ((event.touchY - (initialTouchY ?: event.touchY)) /
                    (videoHeightPx * 0.6f).coerceAtLeast(1f)).coerceIn(-1f, 1f)
                videoBackController.update(
                    progress = event.progress,
                    edge = event.swipeEdge,
                    yDeltaFraction = yDelta
                )
            }
            onCloseVideo()
            videoScope.launch {
                videoBackController.resetImmediate()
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
        state.videos.filter { !it.streamUrl.isNullOrBlank() || !it.externalUrl.isNullOrBlank() }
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
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) base else base.filter { it.headline.lowercase().contains(q) || it.description.lowercase().contains(q) }
    }
    val leadArticle = displayedNews.firstOrNull()
    val restNews = remember(displayedNews) { displayedNews.drop(1) }
    val listState = rememberLazyListState()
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
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(ambientPrimary.copy(alpha = 0.09f), Color.Transparent),
                        center = Offset(size.width * 0.2f, 0f),
                        radius = size.width * 0.85f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(ambientTertiary.copy(alpha = 0.06f), Color.Transparent),
                        center = Offset(size.width * 0.9f, size.height * 0.14f),
                        radius = size.width * 0.7f
                    )
                )
            }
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
                    ContainedLoadingIndicator(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                }
            } else if (state.news.isEmpty() && state.videos.isEmpty() && newsFilter != 2) {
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
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.size(60.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Newspaper,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Text(
                            text = strings.noNewsFound,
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
                    contentPadding = PaddingValues(top = headerHeightDp + 8.dp, bottom = navBarBottom + 108.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (activeVideo != null && !activeVideo.streamUrl.isNullOrBlank()) {
                        item(key = "active_video_player") {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                                    .graphicsLayer {
                                        if (size.height > 1f) videoHeightPx = size.height
                                    }
                                    .predictiveBackSurface(
                                        controller = videoBackController,
                                        active = true,
                                        maxScaleReduction = 0.08f,
                                        cornerRadius = 24.dp
                                    )
                            ) {
                                LiveVideoPlayerCard(
                                    streamUrl = activeVideo.streamUrl,
                                    title = activeVideo.title,
                                    onClose = onCloseVideo
                                )
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = activeVideo.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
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
                            BorderlessSearchField(
                                query = searchQuery,
                                placeholder = extra.searchNewsHint,
                                onQueryChange = { searchQuery = it },
                                testTag = "news_search_input",
                                modifier = Modifier.fillMaxWidth()
                            )
                            val filters = listOf(
                                extra.filterAll,
                                extra.filterVideo,
                                if (savedNews.isNotEmpty()) String.format(newsLocale, extra.filterSavedCountFormat, savedNews.size) else extra.filterSaved
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                filters.forEachIndexed { idx, label ->
                                    val active = newsFilter == idx
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clip(CircleShape)
                                            .clickable(role = Role.Tab) { newsFilter = idx }
                                            .testTag("news_filter_$idx")
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                            modifier = Modifier.height(34.dp)
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 14.dp)
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (displayedNews.isEmpty() && (searchQuery.isNotBlank() || newsFilter != 0 || playableVideos.isEmpty())) {
                        item(key = "news_empty_filtered") {
                            val extra = extraStrings
                            val emptyLocale = LocalLocale.current.platformLocale
                            Surface(
                                shape = RoundedCornerShape(24.dp),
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
                                    .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                                    .animateItem()
                            )
                        }
                    }

                    // 2. Horizontal Highlight Videos carousel with edge-to-edge scrolling & snap
                    if (playableVideos.isNotEmpty() && newsFilter != 2) {
                        item(key = "highlights_row_header") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 6.dp)
                            ) {
                                Text(
                                    text = strings.highlightsTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${playableVideos.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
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
                                items(playableVideos, key = { it.id }) { video ->
                                    HighlightClipCard(
                                        video = video,
                                        onClick = {
                                            if (!video.streamUrl.isNullOrBlank()) {
                                                onPlayVideo(video)
                                            } else if (!video.externalUrl.isNullOrBlank()) {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, video.externalUrl.toUri()))
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // 3. Clean Editorial Feed
                    if (restNews.isNotEmpty()) {
                        item(key = "latest_news_header") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 6.dp)
                            ) {
                                Text(
                                    text = if (newsFilter == 2) extraStrings.savedNewsHeader else strings.navNews,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = String.format(LocalLocale.current.platformLocale, strings.newsCountFormat, restNews.size),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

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
                                .animateItem()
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
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (state.selectedNewsLeague == SportLeague.ALL) {
                            String.format(LocalLocale.current.platformLocale, strings.newsSubtitleAllFormat, SportLeague.activeCategories.size)
                        } else {
                            String.format(LocalLocale.current.platformLocale, strings.newsSubtitleLeagueFormat, state.selectedNewsLeague.localizedDisplayName(strings.language))
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                AnimatedVisibility(
                    visible = state.news.isNotEmpty(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val activeTrans = isTranslatingFeed || (hasAnyTranslated && showFeedTranslations)
                    val containerColor by animateColorAsState(
                        targetValue = if (activeTrans) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        label = "news_trans_btn_bg"
                    )
                    FilledTonalIconButton(
                        onClick = {
                            if (hasAnyTranslated) {
                                showFeedTranslations = !showFeedTranslations
                            } else {
                                showFeedTranslations = true
                                onTranslateFeed(state.news, targetLangCode)
                            }
                        },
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
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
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

            LeagueFilterRow(
                selectedLeague = state.selectedNewsLeague,
                liveCounts = emptyMap(),
                leagues = SportLeague.entries,
                onSelect = onSelectLeague,
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 6.dp)
            )
        }
    }

    readerArticle?.let { article ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val transKey = "${article.id}:$targetLangCode"
        val translation = translations[transKey]
        val isTranslating = transKey in translatingKeys
        var showTranslationInReader by remember(article.id, targetLangCode) { mutableStateOf(true) }
        val showingTranslated = translation != null && showTranslationInReader

        ModalBottomSheet(
            onDismissRequest = { readerArticle = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    var sheetImgFailed by remember(article.imageUrl) { mutableStateOf(false) }
                    if (!article.imageUrl.isNullOrBlank() && !sheetImgFailed) {
                        val sheetImgRequest = remember(article.imageUrl, context) {
                            ImageRequest.Builder(context)
                                .data(article.imageUrl)
                                .crossfade(true)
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
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = article.publishedDisplay,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isSaved = article.id in savedIds
                        FilledTonalIconButton(
                            onClick = { onToggleSaveArticle(article) },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (isSaved) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = if (isSaved) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag("reader_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (isSaved) extraStrings.unsaveArticleCd else extraStrings.saveArticleCd,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        FilledTonalButton(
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
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reader_google_translate_button")
                        ) {
                            if (isTranslating) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(15.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when {
                                    isTranslating -> strings.translatingViaGoogle
                                    showingTranslated -> strings.showOriginalText
                                    translation != null -> strings.showTranslatedText
                                    else -> strings.translateViaGoogle
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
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
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = if (showingTranslated && translation != null) translation.headline else article.headline,
                    style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 32.sp),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                val displayDesc = if (showingTranslated && translation != null) translation.description else article.description
                if (displayDesc.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = displayDesc,
                            style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 26.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                if (!article.articleUrl.isNullOrBlank()) {
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, article.articleUrl.toUri()))
                            }
                        },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.readFullArticle, fontWeight = FontWeight.Bold)
                    }
                    FilledTonalButton(
                        onClick = {
                            val translateUrl = "https://translate.google.com/translate?sl=auto&tl=${Uri.encode(targetLangCode)}&u=${Uri.encode(article.articleUrl)}"
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, translateUrl.toUri()))
                            }
                        },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("reader_google_translate_web_button")
                    ) {
                        Icon(Icons.Rounded.Translate, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.openInGoogleTranslateWeb)
                    }
                } else {
                    FilledTonalButton(
                        onClick = {
                            val textQuery = listOf(article.headline, article.description).filter { it.isNotBlank() }.joinToString("\n\n")
                            val translateUrl = "https://translate.google.com/?sl=auto&tl=${Uri.encode(targetLangCode)}&text=${Uri.encode(textQuery)}&op=translate"
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, translateUrl.toUri()))
                            }
                        },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Translate, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.openInGoogleTranslateWeb)
                    }
                }
            }
        }
    }
}

@Composable
private fun HighlightClipCard(
    video: HighlightVideo,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .width(248.dp)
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
                            .crossfade(true)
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
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0xCC090D16),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = video.durationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = video.leagueName.uppercase(LocalLocale.current.platformLocale),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall.copy(lineHeight = 20.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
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

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
            .fillMaxWidth()
            .testTag("news_card_${article.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 11f)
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
                        .crossfade(true)
                        .build()
                }
                AsyncImage(
                    model = heroRequest,
                    contentDescription = stringResource(R.string.cd_news_thumbnail),
                    onError = { heroFailed = true },
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = leagueIcon(article.league),
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.22f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(24.dp)
                        .size(96.dp)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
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
                    .clickable(role = Role.Button, onClick = onToggleSave)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isSaved) MaterialTheme.colorScheme.primary else Color(0x99090D16),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isSaved) extraStrings.unsaveArticleCd else extraStrings.saveArticleCd,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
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
                        .padding(14.dp)
                        .size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = strings.videoNewsLabel,
                            tint = Color(0xFF0E1320),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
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
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = translation?.headline ?: article.headline,
                    style = MaterialTheme.typography.headlineSmall.copy(lineHeight = 30.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val descText = translation?.description?.takeIf { it.isNotBlank() } ?: article.description
                if (descText.isNotBlank()) {
                    Text(
                        text = descText,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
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
    shape: Shape = MaterialTheme.shapes.medium
) {
    val strings = appStrings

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
                .padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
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
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (translation != null) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                Text(
                    text = translation?.headline ?: article.headline,
                    style = MaterialTheme.typography.titleSmall.copy(lineHeight = 20.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val deck = translation?.description?.takeIf { it.isNotBlank() } ?: article.description
                if (deck.isNotBlank()) {
                    Text(
                        text = deck,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box(
                modifier = Modifier
                    .width(104.dp)
                    .height(84.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                val rowContext = LocalContext.current
                var rowImgFailed by remember(article.imageUrl) { mutableStateOf(false) }
                if (!article.imageUrl.isNullOrBlank() && !rowImgFailed) {
                    val rowRequest = remember(article.imageUrl, rowContext) {
                        ImageRequest.Builder(rowContext)
                            .data(article.imageUrl)
                            .crossfade(true)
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
                        .clickable(role = Role.Button, onClick = onToggleSave)
                        .padding(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isSaved) MaterialTheme.colorScheme.primary else Color(0x99090D16),
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (isSaved) extraStrings.unsaveArticleCd else extraStrings.saveArticleCd,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
