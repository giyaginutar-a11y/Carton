package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.ContinueWatchingItem
import com.example.data.model.MovieItem
import com.example.ui.components.CastList
import com.example.ui.components.ambientOrangeGlow
import com.example.ui.components.liquidGlass
import com.example.ui.components.MovieRow
import com.example.ui.components.ShimmerBox
import com.example.ui.theme.CartoonAmberLight
import com.example.ui.theme.CartoonTextPrimary
import com.example.ui.theme.CartoonTextSecondary
import com.example.ui.util.AppStrings

// Palet iOS-inspired dengan aksen kuning hangat (hindari hitam pekat)
private val DetailSurfaceBg = Color(0xFF111318)
private val DetailElevatedSurface = Color(0xFF1F222A)
private val DetailCardSoft = Color(0xFF272B34)
private val DetailBorderSubtle = Color(0xFFFFFFFF).copy(alpha = 0.10f)
private val DetailYellowAccent = Color(0xFFF5CE55)

@Composable
private fun OfficialTrailerPlayer(videoKey: String, fallbackImageUrl: String?) {
    val context = LocalContext.current
    val trailerUrl = "https://www.youtube.com/watch?v=${Uri.encode(videoKey)}"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(18.dp))
            .background(DetailElevatedSurface)
            .border(1.dp, DetailBorderSubtle, RoundedCornerShape(18.dp))
            .clickable {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse(trailerUrl))
                )
            }
    ) {
        AsyncImage(
            model = fallbackImageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        AsyncImage(
            model = "https://img.youtube.com/vi/${Uri.encode(videoKey)}/hqdefault.jpg",
            contentDescription = "Thumbnail Official Trailer",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DetailSurfaceBg.copy(alpha = 0.28f)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(DetailYellowAccent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Putar trailer",
                    tint = DetailSurfaceBg,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailScreen(
    movie: MovieItem,
    isFavorite: Boolean,
    onToggleFavorite: (MovieItem) -> Unit,
    onClose: () -> Unit,
    onMovieClick: (MovieItem) -> Unit = {},
    onPlay: (MovieItem, server: String, season: Int, episode: Int) -> Unit,
    onWatchParty: (MovieItem) -> Unit = {},
    onLoadSeasonEpisodes: (String, Int) -> Unit = { _, _ -> },
    loadingSeasonEpisodes: Int? = null,
    strings: AppStrings,
    isLoadingCast: Boolean = false,
    similarMovies: List<MovieItem> = emptyList(),
    relatedMovies: List<MovieItem> = emptyList(),
    continueItem: ContinueWatchingItem? = null,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onClose()
    }

    val isComingSoon = remember(movie) { movie.isUpcomingOrComingSoon }
    val trailerVideoKey = remember(movie.trailerUrl) {
        movie.trailerUrl?.let { Uri.parse(it).getQueryParameter("v") }
    }
    val scrollState = rememberScrollState()
    var selectedSeason by remember(movie.idString) { mutableIntStateOf(1) }
    var showRelatedMovies by remember(movie.idString) { mutableStateOf(false) }
    val relatedSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val seasonNumbers = remember(movie.seasonsList, movie.totalSeasons) {
        val fromTmdb = movie.seasonsList.orEmpty().map { it.seasonNumber }.filter { it > 0 }.distinct().sorted()
        fromTmdb.ifEmpty { (1..(movie.totalSeasons ?: 0).coerceAtMost(100)).toList() }
    }
    val selectedEpisodes = movie.episodesBySeason?.get(selectedSeason.toString())

    LaunchedEffect(movie.idString, selectedSeason, selectedEpisodes != null, movie.isTv, seasonNumbers) {
        if (movie.isTv && selectedEpisodes == null && selectedSeason in seasonNumbers) {
            onLoadSeasonEpisodes(movie.idString, selectedSeason)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DetailSurfaceBg)
            .ambientOrangeGlow(strength = 0.055f)
            .testTag("movie_detail_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // 1. HERO BACKDROP BANNER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(296.dp)
            ) {
                val bannerUrl = movie.backdropUrl?.takeIf { it.isNotBlank() } ?: movie.posterUrl
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(bannerUrl)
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
                            Brush.radialGradient(
                                colors = listOf(
                                    DetailYellowAccent.copy(alpha = 0.14f),
                                    Color.Transparent
                                ),
                                radius = 720f
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    DetailSurfaceBg.copy(alpha = 0.78f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.3f to DetailSurfaceBg.copy(alpha = 0.22f),
                                0.6f to DetailSurfaceBg.copy(alpha = 0.68f),
                                0.88f to DetailSurfaceBg.copy(alpha = 0.95f),
                                1.0f to DetailSurfaceBg
                            )
                        )
                )

                if (isComingSoon) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 16.dp, bottom = 10.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(DetailYellowAccent)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = DetailSurfaceBg,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "COMING SOON",
                            color = DetailSurfaceBg,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            // 2. HEADER POSTER + JUDUL + METADATA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .width(106.dp)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(DetailElevatedSurface)
                            .border(1.dp, DetailBorderSubtle, RoundedCornerShape(16.dp))
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(movie.posterUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = movie.displayTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(top = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = movie.displayTitle,
                            color = CartoonTextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.3).sp,
                            lineHeight = 25.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )

                        movie.tagline?.takeIf { it.isNotBlank() }?.let { tagline ->
                            Text(
                                text = tagline,
                                color = CartoonTextSecondary,
                                fontSize = 12.sp,
                                fontStyle = FontStyle.Italic,
                                lineHeight = 16.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(DetailYellowAccent.copy(alpha = 0.16f))
                                    .border(
                                        1.dp,
                                        DetailYellowAccent.copy(alpha = 0.35f),
                                        RoundedCornerShape(99.dp)
                                    )
                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Rating",
                                    tint = DetailYellowAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = movie.displayRating,
                                    color = DetailYellowAccent,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (movie.displayYear.isNotBlank()) {
                                Text(
                                    text = movie.displayYear,
                                    color = CartoonTextSecondary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            movie.displayAgeRating?.let { ageRating ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(DetailElevatedSurface)
                                        .border(1.dp, DetailBorderSubtle, RoundedCornerShape(99.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Usia $ageRating",
                                        color = CartoonTextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        if (movie.displayRuntime.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = "Durasi",
                                    tint = CartoonTextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = movie.displayRuntime,
                                    color = CartoonTextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(DetailElevatedSurface)
                                    .border(1.dp, DetailBorderSubtle, RoundedCornerShape(99.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (movie.isTv) "SERIES • HD" else "MOVIE • ULTRA HD",
                                    color = CartoonTextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            if (continueItem?.isCompleted == true) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(Color(0xFF183322))
                                        .border(
                                            1.dp,
                                            Color(0xFF4ADE80).copy(alpha = 0.35f),
                                            RoundedCornerShape(99.dp)
                                        )
                                        .padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF86EFAC),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "SELESAI",
                                        color = Color(0xFF86EFAC),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. GENRE PILLS
                if (!movie.genres.isNullOrEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        movie.genres.filter { it.isNotBlank() }.forEach { genre ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(DetailElevatedSurface)
                                    .border(1.dp, DetailBorderSubtle, RoundedCornerShape(99.dp))
                                    .padding(horizontal = 13.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = genre,
                                    color = CartoonTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                // 4. SINOPSIS
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Sinopsis",
                        color = CartoonTextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp
                    )

                    val overviewText = movie.overview?.takeIf { it.isNotBlank() }
                        ?: "Sinopsis belum tersedia untuk film ini. Nikmati streaming film dan serial berkualitas tinggi langsung dari pemutar terbaik."
                    Text(
                        text = overviewText,
                        color = CartoonTextSecondary,
                        fontSize = 13.5.sp,
                        lineHeight = 21.sp
                    )
                }

                // STATUS & SUTRADARA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(DetailElevatedSurface)
                            .border(1.dp, DetailBorderSubtle, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = DetailYellowAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Status",
                                color = CartoonTextSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Text(
                            text = movie.status?.takeIf { it.isNotBlank() } ?: "Tidak diketahui",
                            color = CartoonTextPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(DetailElevatedSurface)
                            .border(1.dp, DetailBorderSubtle, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = DetailYellowAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Sutradara",
                                color = CartoonTextSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Text(
                            text = movie.directors?.firstOrNull() ?: movie.creators?.firstOrNull() ?: "Tidak diketahui",
                            color = CartoonTextPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // OFFICIAL TRAILER
                trailerVideoKey?.takeIf { it.isNotBlank() }?.let { videoKey ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = DetailYellowAccent,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = "Official Trailer",
                                color = CartoonTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OfficialTrailerPlayer(videoKey, movie.backdropUrl ?: movie.posterUrl)
                    }
                }

                // CAST LIST
                if (isLoadingCast || !movie.cast.isNullOrEmpty()) {
                    CastList(
                        cast = movie.cast ?: emptyList(),
                        isLoading = isLoadingCast
                    )
                }

                // SEASON & EPISODE
                if (movie.isTv) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Season & Episode",
                            color = CartoonTextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.2).sp
                        )

                        if (seasonNumbers.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(seasonNumbers) { seasonNumber ->
                                    val season = movie.seasonsList?.firstOrNull { it.seasonNumber == seasonNumber }
                                    val selected = selectedSeason == seasonNumber
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(
                                                if (selected) DetailYellowAccent else DetailElevatedSurface
                                            )
                                            .border(
                                                1.dp,
                                                if (selected) DetailYellowAccent else DetailBorderSubtle,
                                                RoundedCornerShape(99.dp)
                                            )
                                            .clickable { selectedSeason = seasonNumber }
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = season?.name?.takeIf { it.isNotBlank() } ?: "Season $seasonNumber",
                                            color = if (selected) DetailSurfaceBg else CartoonTextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        when {
                            loadingSeasonEpisodes == selectedSeason -> Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                repeat(3) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(64.dp)
                                    ) {
                                        ShimmerBox(
                                            modifier = Modifier.fillMaxSize(),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                    }
                                }
                            }

                            selectedEpisodes.isNullOrEmpty() -> Text(
                                text = "Episode untuk season ini tidak tersedia.",
                                color = CartoonTextSecondary,
                                fontSize = 13.sp
                            )

                            else -> selectedEpisodes.orEmpty().forEach { episode ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(DetailElevatedSurface)
                                        .border(1.dp, DetailBorderSubtle, RoundedCornerShape(16.dp))
                                        .clickable {
                                            onPlay(movie, "Server 1", selectedSeason, episode.episodeNumber)
                                        }
                                        .padding(10.dp)
                                        .testTag("detail_episode_button_${selectedSeason}_${episode.episodeNumber}"),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(episode.stillUrl ?: movie.backdropUrl ?: movie.posterUrl)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = episode.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .width(92.dp)
                                            .height(56.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "${episode.episodeNumber}. ${episode.title}",
                                            color = CartoonTextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (episode.duration.isNotBlank()) {
                                            Text(
                                                text = episode.duration,
                                                color = CartoonTextSecondary,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(DetailYellowAccent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Putar episode",
                                            tint = DetailYellowAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. TOMBOL UTAMA: TONTON FILM & NONTON BARENG
                if (!movie.isTv) {
                    val isCompleted = continueItem?.isCompleted == true
                    val hasProgress = continueItem != null && !isCompleted && continueItem.positionSec > 10f

                    val watchButtonText = when {
                        isComingSoon -> "Coming Soon"
                        isCompleted -> "Tonton Lagi"
                        hasProgress -> "Lanjutkan Menonton"
                        else -> "Tonton Film"
                    }
                    val watchButtonIcon = when {
                        isComingSoon -> Icons.Default.Schedule
                        isCompleted -> Icons.Default.Replay
                        else -> Icons.Default.PlayArrow
                    }

                    Button(
                        onClick = {
                            if (!isComingSoon) {
                                onPlay(movie, "Server 1", 1, 1)
                            }
                        },
                        enabled = !isComingSoon,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("detail_watch_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                isComingSoon -> DetailCardSoft
                                isCompleted -> Color(0xFF22C55E)
                                else -> DetailYellowAccent
                            },
                            contentColor = when {
                                isComingSoon -> CartoonTextSecondary
                                isCompleted -> Color(0xFF0E1B12)
                                else -> DetailSurfaceBg
                            },
                            disabledContainerColor = DetailCardSoft,
                            disabledContentColor = CartoonTextSecondary
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = watchButtonIcon,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = watchButtonText,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (!isComingSoon) {
                    OutlinedButton(
                        onClick = { onWatchParty(movie) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("detail_watch_party_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DetailYellowAccent.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = DetailElevatedSurface,
                            contentColor = DetailYellowAccent
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Nonton Bareng",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // 6. FILM TERKAIT & FILM SERUPA
            if (relatedMovies.isNotEmpty()) {
                OutlinedButton(
                    onClick = { showRelatedMovies = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(46.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, DetailYellowAccent.copy(alpha = 0.4f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = DetailElevatedSurface,
                        contentColor = DetailYellowAccent
                    )
                ) {
                    Text(
                        text = "Film Terkait (${relatedMovies.size})",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (similarMovies.isNotEmpty()) {
                MovieRow(
                    title = "Film Serupa",
                    movies = similarMovies,
                    onMovieClick = onMovieClick
                )
            }

            Spacer(modifier = Modifier.height(44.dp))
        }

        // MODAL BOTTOM SHEET FILM TERKAIT
        if (showRelatedMovies && relatedMovies.isNotEmpty()) {
            ModalBottomSheet(
                onDismissRequest = { showRelatedMovies = false },
                sheetState = relatedSheetState,
                containerColor = DetailElevatedSurface,
                contentColor = CartoonTextPrimary
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Versi lain dari ${movie.displayTitle}",
                        color = CartoonTextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 560.dp),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(relatedMovies, key = { "related_${it.idString}" }) { relatedMovie ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DetailCardSoft)
                                    .clickable {
                                        showRelatedMovies = false
                                        onMovieClick(relatedMovie)
                                    }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = relatedMovie.posterUrl,
                                    contentDescription = relatedMovie.displayTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(54.dp)
                                        .height(78.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = relatedMovie.displayTitle,
                                        color = CartoonTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = listOfNotNull(
                                            relatedMovie.displayYear.takeIf { it.isNotBlank() },
                                            relatedMovie.type
                                        ).joinToString(" · "),
                                        color = CartoonTextSecondary,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // FLOATING TOP BAR (BACK & FAVORITE)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .liquidGlass(shape = CircleShape)
                    .clickable { onClose() }
                    .testTag("detail_back_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = CartoonTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .then(
                        if (isFavorite) {
                            Modifier
                                .clip(CircleShape)
                                .background(DetailYellowAccent)
                                .border(1.dp, DetailYellowAccent, CircleShape)
                        } else {
                            Modifier.liquidGlass(shape = CircleShape, accented = true)
                        }
                    )
                    .clickable { onToggleFavorite(movie) }
                    .testTag("detail_favorite_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = strings.favorites,
                    tint = if (isFavorite) DetailSurfaceBg else CartoonTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}