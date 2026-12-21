package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.ContinueWatchingItem
import com.example.data.model.MovieItem
import com.example.ui.components.ContinueWatchingSection
import com.example.ui.components.HeroSection
import com.example.ui.components.HomeSkeletonLoading
import com.example.ui.components.MoviePosterCard
import com.example.ui.components.MovieRow
import com.example.ui.theme.CartoonAmberLight
import com.example.ui.theme.CartoonTextPrimary
import com.example.ui.theme.CartoonTextSecondary
import com.example.ui.util.AppStrings
import com.example.ui.viewmodel.HomeUiState
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Random

// Palet iOS-inspired dengan aksen kuning hangat (hindari hitam pekat)
private val IosSurfaceBg = Color(0xFF111318)
private val IosElevatedSurface = Color(0xFF1F222A)
private val IosSoftCard = Color(0xFF272B34)
private val IosBorderSubtle = Color(0xFFFFFFFF).copy(alpha = 0.10f)
private val IosYellowAccent = Color(0xFFF5CE55)

private fun currentEditorPickDay(): Int {
    val calendar = Calendar.getInstance()
    return calendar.get(Calendar.YEAR) * 1000 + calendar.get(Calendar.DAY_OF_YEAR)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeState: HomeUiState,
    isRefreshing: Boolean = false,
    historyList: List<MovieItem>,
    continueList: List<ContinueWatchingItem> = emptyList(),
    onMovieClick: (MovieItem) -> Unit,
    onPlayClick: (MovieItem) -> Unit,
    onContinueWatching: (ContinueWatchingItem) -> Unit = { item -> onPlayClick(item.movie) },
    onRemoveContinueWatching: (MovieItem) -> Unit = {},
    onSeeAllCategory: (String) -> Unit,
    onSeeAllHistory: () -> Unit = {},
    onGenreClick: (String) -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit = onRetry,
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val pullState = rememberPullToRefreshState()
    var editorPickDay by remember { mutableIntStateOf(currentEditorPickDay()) }

    LaunchedEffect(Unit) {
        while (true) {
            val nextMidnight = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_YEAR, 1)
            }
            delay((nextMidnight.timeInMillis - System.currentTimeMillis()).coerceAtLeast(1L))
            editorPickDay = currentEditorPickDay()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1C24),
                        IosSurfaceBg
                    )
                )
            )
            .testTag("home_screen")
    ) {
        when (homeState) {
            is HomeUiState.Loading -> {
                HomeSkeletonLoading()
            }

            is HomeUiState.Error -> {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    state = pullState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(IosYellowAccent.copy(alpha = 0.12f))
                                .border(1.dp, IosYellowAccent.copy(alpha = 0.28f), RoundedCornerShape(22.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WifiOff,
                                contentDescription = "No Connection",
                                tint = IosYellowAccent,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = strings.connectionErrorTitle,
                            color = CartoonTextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = strings.connectionErrorMessage,
                            color = CartoonTextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = IosYellowAccent,
                                contentColor = IosSurfaceBg
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("home_retry_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Retry",
                                tint = IosSurfaceBg,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.padding(start = 6.dp))
                            Text(
                                text = strings.retry,
                                color = IosSurfaceBg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            is HomeUiState.Success -> {
                val data = homeState.homeResult
                val heroBanners = data.heroBanner ?: emptyList()
                val nowPlaying = data.nowPlaying ?: emptyList()
                val trendingMovies = data.trendingMovies ?: emptyList()
                val allTimeBest = data.allTimeBest ?: emptyList()
                val upcoming = data.upcoming ?: emptyList()
                val editorPickCandidates = trendingMovies.take(10)
                val editorPick = remember(editorPickCandidates, editorPickDay) {
                    editorPickCandidates.takeIf { it.isNotEmpty() }?.get(
                        Random(editorPickDay.toLong()).nextInt(editorPickCandidates.size)
                    )
                }

                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    state = pullState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Hero Featured Carousel
                        if (heroBanners.isNotEmpty()) {
                            HeroSection(
                                heroItems = heroBanners,
                                onPlayClick = onPlayClick,
                                onInfoClick = onMovieClick,
                                strings = strings
                            )
                        }

                        if (continueList.isNotEmpty()) {
                            ContinueWatchingSection(
                                continueList = continueList,
                                onContinueClick = onContinueWatching,
                                onRemoveClick = onRemoveContinueWatching
                            )
                        }

                        if (historyList.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 18.dp, bottom = 6.dp)
                                    .testTag("section_watch_history")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .background(IosYellowAccent.copy(alpha = 0.16f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.History,
                                                contentDescription = "Riwayat Menonton",
                                                tint = IosYellowAccent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        Text(
                                            text = "Riwayat Menonton",
                                            color = CartoonTextPrimary,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = (-0.3).sp
                                        )
                                        Text(
                                            text = "${historyList.size}",
                                            color = IosYellowAccent,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(IosYellowAccent.copy(alpha = 0.14f))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .clickable(onClick = onSeeAllHistory)
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = strings.seeAll,
                                            color = IosYellowAccent,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                            contentDescription = strings.seeAll,
                                            tint = IosYellowAccent,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }

                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(
                                        items = historyList.take(15),
                                        key = { "hist_${it.idString}_${it.displayTitle}" }
                                    ) { movie ->
                                        MoviePosterCard(
                                            movie = movie,
                                            onClick = { onMovieClick(movie) }
                                        )
                                    }
                                }
                            }
                        }

                        // Genre Pills (iOS style)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp, bottom = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Category,
                                    contentDescription = "Genres",
                                    tint = IosYellowAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = strings.genresTitle,
                                    color = CartoonTextPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.3).sp
                                )
                            }

                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(MOVIE_GENRES) { genre ->
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(IosElevatedSurface)
                                            .border(1.dp, IosBorderSubtle, RoundedCornerShape(99.dp))
                                            .clickable { onGenreClick(genre.filterKey) }
                                            .padding(horizontal = 14.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = genre.icon,
                                            contentDescription = null,
                                            tint = IosYellowAccent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = genre.title,
                                            color = CartoonTextPrimary,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }

                        if (nowPlaying.isNotEmpty()) {
                            MovieRow(
                                title = "Sedang Tayang",
                                movies = nowPlaying,
                                onMovieClick = onMovieClick,
                                onSeeAllClick = { onSeeAllCategory("now_playing") },
                                seeAllLabel = strings.seeAll,
                                kicker = "UPDATE TERBARU",
                                headerIcon = Icons.Default.Movie
                            )
                        }

                        if (trendingMovies.isNotEmpty()) {
                            MovieRow(
                                title = "Top 10 Populer Hari Ini",
                                movies = trendingMovies.take(10),
                                onMovieClick = onMovieClick,
                                onSeeAllClick = { onSeeAllCategory("popular") },
                                seeAllLabel = strings.seeAll,
                                kicker = "PALING DICARI",
                                headerIcon = Icons.Default.Whatshot
                            )
                        }

                        // Pilihan Editor Hari Ini — Showcase card ala referensi + gradasi slate lembut (tanpa hitam pekat)
                        editorPick?.let { movie ->
                            val shortTagline = movie.tagline?.takeIf { it.isNotBlank() }?.let {
                                if (it.length > 100) it.take(97).trimEnd() + "..." else it
                            }
                            val shortOverview = movie.overview?.takeIf { it.isNotBlank() }?.let {
                                if (it.length > 140) it.take(137).trimEnd() + "..." else it
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                IosSoftCard,
                                                IosElevatedSurface
                                            )
                                        )
                                    )
                                    .border(1.dp, IosBorderSubtle, RoundedCornerShape(24.dp))
                                    .clickable { onMovieClick(movie) }
                                    .padding(14.dp)
                                    .testTag("daily_editor_pick"),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Header label & quick chips
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "PILIHAN EDITOR HARI INI",
                                        color = IosYellowAccent,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(IosYellowAccent.copy(alpha = 0.14f))
                                                .border(
                                                    1.dp,
                                                    IosYellowAccent.copy(alpha = 0.3f),
                                                    RoundedCornerShape(99.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = IosYellowAccent,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Text(
                                                text = movie.displayRating,
                                                color = IosYellowAccent,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }

                                        if (movie.displayYear.isNotBlank()) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(99.dp))
                                                    .background(IosSurfaceBg.copy(alpha = 0.65f))
                                                    .border(1.dp, IosBorderSubtle, RoundedCornerShape(99.dp))
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = movie.displayYear,
                                                    color = CartoonTextSecondary,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }

                                // Banner Artwork dengan gradasi slate transparan (bukan hitam pekat)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(176.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(IosSurfaceBg)
                                        .border(1.dp, IosBorderSubtle, RoundedCornerShape(18.dp))
                                ) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(movie.backdropUrl ?: movie.posterUrl)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = movie.displayTitle,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    0.0f to Color.Transparent,
                                                    0.45f to IosElevatedSurface.copy(alpha = 0.25f),
                                                    1.0f to IosElevatedSurface.copy(alpha = 0.88f)
                                                )
                                            )
                                    )

                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(10.dp)
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(IosYellowAccent)
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (movie.isTv) "SERIES" else "MOVIE",
                                            color = IosSurfaceBg,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.5.sp
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(10.dp)
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(IosYellowAccent)
                                            .clickable { onPlayClick(movie) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Putar",
                                            tint = IosSurfaceBg,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                // Judul, tagline & sinopsis di bawah artwork (mirip card showcase referensi)
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = movie.displayTitle,
                                        color = CartoonTextPrimary,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.3).sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    shortTagline?.let { tagline ->
                                        Text(
                                            text = tagline,
                                            color = CartoonAmberLight,
                                            fontSize = 11.5.sp,
                                            fontStyle = FontStyle.Italic,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    shortOverview?.let { synopsis ->
                                        Text(
                                            text = synopsis,
                                            color = CartoonTextSecondary,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        if (allTimeBest.isNotEmpty()) {
                            MovieRow(
                                title = "Rating Tertinggi",
                                movies = allTimeBest,
                                onMovieClick = onMovieClick,
                                onSeeAllClick = { onSeeAllCategory("top_rated") },
                                seeAllLabel = strings.seeAll,
                                kicker = "PILIHAN PEMIRSA",
                                headerIcon = Icons.Default.Star
                            )
                        }

                        if (upcoming.isNotEmpty()) {
                            MovieRow(
                                title = "Segera Tayang",
                                movies = upcoming,
                                onMovieClick = { movie -> onMovieClick(movie.copy(isComingSoon = true)) },
                                onSeeAllClick = { onSeeAllCategory("upcoming") },
                                seeAllLabel = strings.seeAll,
                                kicker = "POST PRODUCTION",
                                headerIcon = Icons.Default.Schedule
                            )
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "AKAN DATANG",
                                    color = IosYellowAccent,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = IosYellowAccent,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Text(
                                        text = "Segera Tayang",
                                        color = CartoonTextPrimary,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "Belum ada judul Post Production yang tersedia saat ini.",
                                    color = CartoonTextSecondary,
                                    fontSize = 12.5.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(92.dp))
                    }
                }
            }
        }
    }
}
