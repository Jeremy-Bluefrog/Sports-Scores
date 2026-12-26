package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.HighlightVideo
import com.example.data.model.NewsArticle
import com.example.data.model.NewsTranslation
import com.example.data.model.SportLeague
import com.example.ui.components.LeagueFilterRow
import com.example.ui.components.LiveVideoPlayerCard
import com.example.ui.components.SettingsActionButton
import com.example.ui.components.leagueIcon
import com.example.ui.components.segmentedListItemShape
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.localizedDisplayName
import com.example.ui.i18n.localizedShortName
import com.example.ui.viewmodel.StandingsNewsUiState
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
    modifier: Modifier = Modifier
) {
    val strings = appStrings
    val targetLangCode = strings.language.googleTranslateCode
    var showFeedTranslations by remember { mutableStateOf(true) }
    var readerArticle by remember { mutableStateOf<NewsArticle?>(null) }
    val context = LocalContext.current
    val ambientPrimary = MaterialTheme.colorScheme.primary
    val ambientTertiary = MaterialTheme.colorScheme.tertiary
    val playableVideos = remember(state.videos) {
        state.videos.filter { !it.streamUrl.isNullOrBlank() || !it.externalUrl.isNullOrBlank() }
    }
    val restNews = remember(state.news) { state.news.drop(1) }
    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 12 }
    }
    val headerBgColor by animateColorAsState(
        targetValue = if (isScrolled) MaterialTheme.colorScheme.surface.copy(alpha = 0.84f) else Color.Transparent,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "news_header_bg"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(ambientPrimary.copy(alpha = 0.08f), Color.Transparent),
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBgColor)
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = strings.navNews,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (state.selectedNewsLeague == SportLeague.ALL) {
                            String.format(Locale.getDefault(), strings.newsSubtitleAllFormat, SportLeague.activeCategories.size)
                        } else {
                            String.format(Locale.getDefault(), strings.newsSubtitleLeagueFormat, state.selectedNewsLeague.localizedDisplayName(strings.language))
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (state.news.isNotEmpty()) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = String.format(Locale.getDefault(), strings.newsCountFormat, state.news.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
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
                    .padding(bottom = 4.dp)
            )

            AnimatedVisibility(
                visible = isScrolled,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                HorizontalDivider(
                    thickness = 0.75.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                )
            }
        }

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
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            },
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            if (state.isLoadingNews && state.news.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ContainedLoadingIndicator(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        indicatorColor = MaterialTheme.colorScheme.primary
                    )
                }
            } else if (state.news.isEmpty() && state.videos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 4.dp, start = 16.dp, end = 16.dp, bottom = navBarBottom + 92.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (activeVideo != null && !activeVideo.streamUrl.isNullOrBlank()) {
                        item(key = "active_video_player") {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(bottom = 9.dp)
                            ) {
                                LiveVideoPlayerCard(
                                    streamUrl = activeVideo.streamUrl,
                                    title = activeVideo.title,
                                    onClose = onCloseVideo
                                )
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = activeVideo.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedButton(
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

                    if (state.news.isNotEmpty()) {
                        item(key = "google_translate_feed_bar") {
                            val hasAnyTranslated = remember(state.news, translations, targetLangCode) {
                                state.news.any { translations.containsKey("${it.id}:$targetLangCode") }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChip(
                                    selected = isTranslatingFeed || (hasAnyTranslated && showFeedTranslations),
                                    onClick = {
                                        if (hasAnyTranslated) {
                                            showFeedTranslations = !showFeedTranslations
                                        } else {
                                            showFeedTranslations = true
                                            onTranslateFeed(state.news, targetLangCode)
                                        }
                                    },
                                    leadingIcon = {
                                        if (isTranslatingFeed) {
                                            CircularProgressIndicator(
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.Translate,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = when {
                                                isTranslatingFeed -> strings.translatingViaGoogle
                                                hasAnyTranslated && showFeedTranslations -> strings.showOriginalText
                                                hasAnyTranslated -> strings.showTranslatedText
                                                else -> strings.translateFeedAction
                                            },
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    modifier = Modifier.testTag("news_translate_feed_button")
                                )
                            }
                        }
                    }

                    if (playableVideos.isNotEmpty()) {
                        item(key = "highlights_row_header") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp, bottom = 4.dp)
                            ) {
                                Text(
                                    text = strings.highlightsTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Bold
                                )
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ) {
                                    Text("${playableVideos.size}")
                                }
                            }
                        }
                        item(key = "highlights_strip") {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.padding(bottom = 4.dp)
                            ) {
                                items(playableVideos, key = { it.id }) { video ->
                                    HighlightClipCard(
                                        video = video,
                                        onClick = {
                                            if (!video.streamUrl.isNullOrBlank()) {
                                                onPlayVideo(video)
                                            } else if (!video.externalUrl.isNullOrBlank()) {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(video.externalUrl)))
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }

                    state.news.firstOrNull()?.let { leadArticle ->
                        item(key = "lead_${leadArticle.id}") {
                            val leadTrans = if (showFeedTranslations) translations["${leadArticle.id}:$targetLangCode"] else null
                            Box(modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)) {
                                NewsLeadHeroCard(
                                    article = leadArticle,
                                    translation = leadTrans,
                                    onClick = { readerArticle = leadArticle }
                                )
                            }
                        }
                    }

                    if (restNews.isNotEmpty()) {
                        item(key = "latest_news_header") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp, start = 4.dp)
                            ) {
                                Text(
                                    text = strings.navNews,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Bold
                                )
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ) {
                                    Text("${restNews.size}")
                                }
                            }
                        }
                    }

                    itemsIndexed(restNews, key = { _, it -> it.id }, contentType = { _, _ -> "news_row" }) { idx, article ->
                        val rowTrans = if (showFeedTranslations) translations["${article.id}:$targetLangCode"] else null
                        NewsCompactRowCard(
                            article = article,
                            translation = rowTrans,
                            onClick = { readerArticle = article },
                            shape = segmentedListItemShape(idx, restNews.size),
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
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
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val fallbackPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_news_fallback)
                } else null
                val sheetImgRequest = remember(article.imageUrl, context) {
                    ImageRequest.Builder(context)
                        .data(article.imageUrl ?: R.drawable.img_news_fallback)
                        .crossfade(true)
                        .error(R.drawable.img_news_fallback)
                        .fallback(R.drawable.img_news_fallback)
                        .build()
                }
                AsyncImage(
                    model = sheetImgRequest,
                    contentDescription = article.headline,
                    placeholder = fallbackPainter,
                    error = fallbackPainter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(MaterialTheme.shapes.large),
                    contentScale = ContentScale.Crop
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ) {
                            Text(article.league.localizedShortName(strings.language))
                        }
                        Text(
                            text = article.publishedDisplay,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(40.dp)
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
                            maxLines = 1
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
                                Locale.getDefault(),
                                strings.googleTranslateAttributionFormat,
                                translation.detectedSourceLang.uppercase(),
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
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val displayDesc = if (showingTranslated && translation != null) translation.description else article.description
                if (displayDesc.isNotBlank()) {
                    Text(
                        text = displayDesc,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!article.articleUrl.isNullOrBlank()) {
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(article.articleUrl)))
                            }
                        },
                        shapes = ButtonDefaults.shapes(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.readFullArticle)
                    }
                    OutlinedButton(
                        onClick = {
                            val translateUrl = "https://translate.google.com/translate?sl=auto&tl=${Uri.encode(targetLangCode)}&u=${Uri.encode(article.articleUrl)}"
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(translateUrl)))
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
                    OutlinedButton(
                        onClick = {
                            val textQuery = listOf(article.headline, article.description).filter { it.isNotBlank() }.joinToString("\n\n")
                            val translateUrl = "https://translate.google.com/?sl=auto&tl=${Uri.encode(targetLangCode)}&text=${Uri.encode(textQuery)}&op=translate"
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(translateUrl)))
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
    val fallbackPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_news_fallback)
    } else null
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.32f)),
        modifier = Modifier
            .width(224.dp)
            .testTag("highlight_card_${video.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                val clipContext = LocalContext.current
                val clipRequest = remember(video.thumbnailUrl, clipContext) {
                    ImageRequest.Builder(clipContext)
                        .data(video.thumbnailUrl ?: R.drawable.img_news_fallback)
                        .crossfade(true)
                        .error(R.drawable.img_news_fallback)
                        .fallback(R.drawable.img_news_fallback)
                        .build()
                }
                AsyncImage(
                    model = clipRequest,
                    contentDescription = video.title,
                    placeholder = fallbackPainter,
                    error = fallbackPainter,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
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
                        color = Color(0x99090D16),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color(0xCC090D16),
                    border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = video.durationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = video.leagueName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall,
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
    onClick: () -> Unit
) {
    val strings = appStrings
    val fallbackPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_news_fallback)
    } else null

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.30f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("news_card_${article.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            val heroContext = LocalContext.current
            val heroRequest = remember(article.imageUrl, heroContext) {
                ImageRequest.Builder(heroContext)
                    .data(article.imageUrl ?: R.drawable.img_news_fallback)
                    .crossfade(true)
                    .error(R.drawable.img_news_fallback)
                    .fallback(R.drawable.img_news_fallback)
                    .build()
            }
            AsyncImage(
                model = heroRequest,
                contentDescription = stringResource(R.string.cd_news_thumbnail),
                placeholder = fallbackPainter,
                error = fallbackPainter,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0x44000000), Color(0xD8090D16))
                        )
                    )
            )
            if (article.isVideo) {
                Surface(
                    shape = CircleShape,
                    color = Color(0x99090D16),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = strings.videoNewsLabel,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(18.dp),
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
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = article.publishedDisplay,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    if (translation != null) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = translation?.headline ?: article.headline,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val descText = translation?.description?.takeIf { it.isNotBlank() } ?: article.description
                if (descText.isNotBlank()) {
                    Text(
                        text = descText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium
) {
    val strings = appStrings
    val fallbackPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_news_fallback)
    } else null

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
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(article.league.localizedShortName(strings.language))
                    }
                    Text(
                        text = article.publishedDisplay,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .width(108.dp)
                    .height(74.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                val rowContext = LocalContext.current
                val rowRequest = remember(article.imageUrl, rowContext) {
                    ImageRequest.Builder(rowContext)
                        .data(article.imageUrl ?: R.drawable.img_news_fallback)
                        .crossfade(true)
                        .error(R.drawable.img_news_fallback)
                        .fallback(R.drawable.img_news_fallback)
                        .build()
                }
                AsyncImage(
                    model = rowRequest,
                    contentDescription = stringResource(R.string.cd_news_thumbnail),
                    placeholder = fallbackPainter,
                    error = fallbackPainter,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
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
            }
        }
    }
}
