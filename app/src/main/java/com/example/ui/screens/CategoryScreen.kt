package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TheaterComedy
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import com.example.data.model.MovieItem
import com.example.ui.components.CategorySkeletonLoading
import com.example.ui.components.MovieGridCard
import com.example.ui.components.ambientOrangeGlow
import com.example.ui.components.liquidGlass
import com.example.ui.theme.CartoonBorder
import com.example.ui.theme.CartoonDarkBg
import com.example.ui.theme.CartoonOrange
import com.example.ui.theme.CartoonSurfaceVariant
import com.example.ui.theme.CartoonTextPrimary
import com.example.ui.theme.CartoonTextSecondary
import com.example.ui.util.AppStrings
import com.example.ui.viewmodel.CategoryUiState

data class GenreCatalogItem(
    val title: String,
    val filterKey: String,
    val icon: ImageVector
)

val MOVIE_GENRES = listOf(
    GenreCatalogItem("Aksi", "action", Icons.Default.Bolt),
    GenreCatalogItem("Petualangan", "adventure", Icons.Default.Explore),
    GenreCatalogItem("Animasi", "animation", Icons.Default.AutoAwesome),
    GenreCatalogItem("Anime", "anime", Icons.Default.Bolt),
    GenreCatalogItem("Komedi", "comedy", Icons.Default.Mood),
    GenreCatalogItem("Kriminal", "crime", Icons.Default.Gavel),
    GenreCatalogItem("Dokumenter", "documentary", Icons.Default.MenuBook),
    GenreCatalogItem("Drama", "drama", Icons.Default.TheaterComedy),
    GenreCatalogItem("Keluarga", "family", Icons.Default.FamilyRestroom),
    GenreCatalogItem("Fantasi", "fantasy", Icons.Default.AutoAwesome),
    GenreCatalogItem("Sejarah", "history", Icons.Default.HistoryEdu),
    GenreCatalogItem("Horror", "horror", Icons.Default.Warning),
    GenreCatalogItem("Misteri", "mystery", Icons.Default.Search),
    GenreCatalogItem("Musik", "music", Icons.Default.MusicNote),
    GenreCatalogItem("Romansa", "romance", Icons.Default.Favorite),
    GenreCatalogItem("Sci-Fi", "sci-fi", Icons.Default.RocketLaunch),
    GenreCatalogItem("Perang", "war", Icons.Default.Security),
    GenreCatalogItem("Barat", "western", Icons.Default.Public)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    categoryState: CategoryUiState,
    activeFilter: String,
    onFilterChanged: (String) -> Unit,
    onMovieClick: (MovieItem) -> Unit,
    onRetry: () -> Unit,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = onRetry,
    onExploreGenre: (String) -> Unit = {},
    onLoadMore: () -> Unit = {},
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val pullState = rememberPullToRefreshState()
    var genreQuery by remember { mutableStateOf("") }
    val selectedGenre = MOVIE_GENRES.firstOrNull { it.filterKey.equals(activeFilter, ignoreCase = true) }
    val showGenreCatalog = activeFilter == "genres"
    val categoryTitle = when (activeFilter) {
        "popular" -> strings.popular
        "top_rated" -> strings.topRated
        "now_playing" -> strings.nowPlaying
        "upcoming" -> strings.upcoming
        else -> "Film"
    }
    val categoryIcon = when (activeFilter) {
        "popular" -> Icons.Default.Whatshot
        "top_rated" -> Icons.Default.Star
        "now_playing" -> Icons.Default.Movie
        "upcoming" -> Icons.Default.Schedule
        else -> Icons.Default.Category
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CartoonDarkBg)
            .ambientOrangeGlow()
            .testTag("category_screen")
    ) {
        if (showGenreCatalog) {
            Text(
                text = "Jelajahi Genre",
                color = CartoonTextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 18.dp, top = 12.dp, bottom = 12.dp)
            )
            OutlinedTextField(
                value = genreQuery,
                onValueChange = { genreQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .liquidGlass(shape = RoundedCornerShape(18.dp), interactive = false)
                    .testTag("genre_search_field"),
                singleLine = true,
                placeholder = { Text("Cari genre", color = CartoonTextSecondary) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = CartoonOrange)
                },
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = CartoonOrange,
                    unfocusedBorderColor = CartoonBorder,
                    focusedTextColor = CartoonTextPrimary,
                    unfocusedTextColor = CartoonTextPrimary,
                    cursorColor = CartoonOrange
                )
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = { onFilterChanged("genres") }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = CartoonTextPrimary)
                }
                Icon(selectedGenre?.icon ?: categoryIcon, contentDescription = null, tint = CartoonOrange)
                Text(
                    text = selectedGenre?.title ?: categoryTitle,
                    color = CartoonTextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = when (categoryState) {
                        is CategoryUiState.Success -> "${categoryState.items.size}"
                        else -> ""
                    },
                    color = CartoonOrange,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        PullToRefreshBox(
            isRefreshing = isRefreshing && !showGenreCatalog,
            onRefresh = if (showGenreCatalog) ({}) else onRefresh,
            state = pullState,
            modifier = Modifier.fillMaxSize()
        ) {
            if (showGenreCatalog) {
                val genres = MOVIE_GENRES.filter {
                    it.title.contains(genreQuery.trim(), ignoreCase = true) ||
                        it.filterKey.replace('-', ' ').contains(genreQuery.trim(), ignoreCase = true)
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 145.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(genres, key = { it.filterKey }) { genre ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(84.dp)
                                .liquidGlass(shape = RoundedCornerShape(20.dp), interactive = true)
                                .clickable { onFilterChanged(genre.filterKey) }
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(genre.icon, contentDescription = null, tint = CartoonOrange, modifier = Modifier.size(24.dp))
                            Text(
                                text = genre.title,
                                color = CartoonTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else {
                when (categoryState) {
                    is CategoryUiState.Loading -> CategorySkeletonLoading()
                    is CategoryUiState.Error -> Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(categoryState.message, color = CartoonTextSecondary, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = CartoonOrange, contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(strings.retry)
                        }
                    }
                    is CategoryUiState.Success -> {
                        val movies = categoryState.items
                        val gridState = rememberLazyGridState()
                        var lastRequestedPage by remember(activeFilter) { mutableIntStateOf(0) }
                        LaunchedEffect(
                            gridState,
                            categoryState.page,
                            categoryState.totalPages,
                            categoryState.isLoadingMore,
                            movies.size,
                            lastRequestedPage
                        ) {
                            snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
                                .distinctUntilChanged()
                                .collect { lastVisibleIndex ->
                                    if (
                                        lastVisibleIndex >= movies.size - 4 &&
                                        categoryState.page < categoryState.totalPages &&
                                        !categoryState.isLoadingMore &&
                                        lastRequestedPage != categoryState.page + 1
                                    ) {
                                        lastRequestedPage = categoryState.page + 1
                                        onLoadMore()
                                    }
                                }
                        }
                        if (movies.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("Belum ada film untuk genre ini", color = CartoonTextSecondary)
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 115.dp),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxSize(),
                                state = gridState
                            ) {
                                items(movies, key = { "genre_${it.idString}_${it.displayTitle}" }) { movie ->
                                    val selectedMovie = if (activeFilter == "upcoming") movie.copy(isComingSoon = true) else movie
                                    MovieGridCard(movie = selectedMovie, onClick = { onMovieClick(selectedMovie) })
                                }
                                if (categoryState.isLoadingMore) {
                                    item(span = { GridItemSpan(maxLineSpan) }) {
                                        Box(
                                            modifier = Modifier.fillMaxWidth().height(48.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("Memuat lebih banyak...", color = CartoonTextSecondary, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LegacyCategoryScreen(
    categoryState: CategoryUiState,
    activeFilter: String,
    onFilterChanged: (String) -> Unit,
    onMovieClick: (MovieItem) -> Unit,
    onRetry: () -> Unit,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = onRetry,
    onExploreGenre: (String) -> Unit = {},
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val pullState = rememberPullToRefreshState()
    var selectedGenreSubFilter by remember { mutableStateOf("Semua") }

    val filters = listOf(
        Triple("popular", Icons.Default.Whatshot, strings.popular),
        Triple("top_rated", Icons.Default.Star, strings.topRated),
        Triple("now_playing", Icons.Default.Movie, strings.nowPlaying),
        Triple("upcoming", Icons.Default.Schedule, strings.upcoming)
    )

    val subGenres = listOf(
        "Semua" to Icons.Default.Category,
        "Aksi" to Icons.Default.Bolt,
        "Petualangan" to Icons.Default.Explore,
        "Animasi" to Icons.Default.AutoAwesome,
        "Anime" to Icons.Default.Bolt,
        "Komedi" to Icons.Default.Mood,
        "Fantasi" to Icons.Default.AutoAwesome,
        "Sci-Fi" to Icons.Default.RocketLaunch
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CartoonDarkBg)
            .testTag("category_screen")
    ) {
        // Single unified category filter tabs with sleek rounded pill design & icons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { (filterKey, filterIcon, label) ->
                val isSelected = activeFilter == filterKey
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (isSelected) CartoonOrange else CartoonSurfaceVariant)
                        .border(
                            1.dp,
                            if (isSelected) CartoonOrange else CartoonBorder,
                            RoundedCornerShape(24.dp)
                        )
                        .clickable {
                            onFilterChanged(filterKey)
                            selectedGenreSubFilter = "Semua"
                        }
                        .padding(vertical = 9.dp, horizontal = 2.dp)
                        .testTag("category_tab_$filterKey"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(
                            imageVector = filterIcon,
                            contentDescription = null,
                            tint = if (isSelected) Color.Black else CartoonTextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = label,
                            color = if (isSelected) Color.Black else CartoonTextSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Sub-genre quick filter chips row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subGenres.forEach { (genreName, genreIcon) ->
                val isSubSelected = selectedGenreSubFilter == genreName
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSubSelected) CartoonOrange else CartoonSurfaceVariant)
                        .border(
                            0.8.dp,
                            if (isSubSelected) CartoonOrange else CartoonBorder,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { selectedGenreSubFilter = genreName }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Icon(
                            imageVector = genreIcon,
                            contentDescription = null,
                            tint = if (isSubSelected) Color.Black else CartoonTextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = genreName,
                            color = if (isSubSelected) Color.Black else CartoonTextSecondary,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSubSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Pull-to-refresh wraps all content below filter tabs
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            state = pullState,
            modifier = Modifier.fillMaxSize()
        ) {
            when (categoryState) {
                is CategoryUiState.Loading -> {
                    CategorySkeletonLoading()
                }

                is CategoryUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(CartoonOrange.copy(alpha = 0.12f))
                                .border(1.dp, CartoonOrange.copy(alpha = 0.3f), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WifiOff,
                                contentDescription = "No Connection",
                                tint = CartoonOrange,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = strings.connectionErrorTitle,
                            color = CartoonTextPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.connectionErrorMessage,
                            color = CartoonTextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CartoonOrange,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Retry", tint = Color.Black)
                            Spacer(modifier = Modifier.padding(start = 6.dp))
                            Text(strings.retry, color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                is CategoryUiState.Success -> {
                    val rawMovies = categoryState.items

                    // Filter client side by sub-genre with accurate multi-lingual & keyword matching
                    val movies = if (selectedGenreSubFilter == "Semua") {
                        rawMovies
                    } else {
                        rawMovies.filter { movie ->
                            matchesGenre(movie, selectedGenreSubFilter)
                        }
                    }

                    if (rawMovies.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tidak ada film dalam kategori ini",
                                color = CartoonTextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    } else if (movies.isEmpty()) {
                        // Clean empty state when sub-genre filter has no matches in current list
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CartoonSurfaceVariant)
                                    .border(1.dp, CartoonBorder, RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FilterList,
                                    contentDescription = null,
                                    tint = CartoonOrange,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Belum Ada Film \"$selectedGenreSubFilter\"",
                                color = CartoonTextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Tidak ditemukan film genre $selectedGenreSubFilter di halaman ini.",
                                color = CartoonTextSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { selectedGenreSubFilter = "Semua" },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CartoonOrange,
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Tampilkan Semua", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onExploreGenre(selectedGenreSubFilter) },
                                    border = androidx.compose.foundation.BorderStroke(1.dp, CartoonOrange),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = CartoonOrange,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Cari di Database", color = CartoonOrange, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Category Section Header with count badge
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val categoryBaseTitle = when (activeFilter) {
                                    "popular" -> "Film Terpopuler"
                                    "top_rated" -> "Rating Tertinggi"
                                    "now_playing" -> "Sedang Tayang"
                                    "upcoming" -> "Segera Hadir"
                                    else -> "Katalog Film"
                                }
                                val categoryTitle = if (selectedGenreSubFilter == "Semua") {
                                    categoryBaseTitle
                                } else {
                                    "$categoryBaseTitle • $selectedGenreSubFilter"
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = categoryTitle,
                                        color = CartoonTextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(CartoonOrange.copy(alpha = 0.15f))
                                            .border(0.6.dp, CartoonOrange.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${movies.size} Judul",
                                            color = CartoonOrange,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 115.dp),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 90.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(movies, key = { "cat_${it.idString}_${it.displayTitle}" }) { movie ->
                                    val movieItem = if (activeFilter == "upcoming") movie.copy(isComingSoon = true) else movie
                                    MovieGridCard(
                                        movie = movieItem,
                                        onClick = { onMovieClick(movieItem) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } // end PullToRefreshBox
    }
}

/**
 * Robust multilingual genre matching helper.
 * Checks movie.genres (English/Indonesian), movie.displayTitle, and movie.overview.
 */
private fun matchesGenre(movie: MovieItem, genreFilter: String): Boolean {
    if (genreFilter == "Semua") return true

    val title = (movie.title ?: movie.originalTitle ?: "").lowercase()
    val overview = (movie.overview ?: "").lowercase()
    val genres = movie.genres?.map { it.lowercase().trim() } ?: emptyList()

    return when (genreFilter) {
        "Aksi" -> {
            genres.any {
                it.contains("action") || it.contains("aksi") || it.contains("adventure") ||
                it.contains("martial") || it.contains("superhero") || it.contains("war")
            } ||
            title.contains("action") || title.contains("aksi") || title.contains("war") ||
            title.contains("battle") || title.contains("fight") || title.contains("hero") ||
            title.contains("spider") || title.contains("batman") || title.contains("iron man") ||
            title.contains("avengers") || title.contains("ninja") || title.contains("dragon ball") ||
            title.contains("naruto") || title.contains("piece") || title.contains("bleach") ||
            title.contains("titan") || title.contains("punch") || title.contains("slayer") ||
            title.contains("kaisen") || title.contains("deadpool") || title.contains("wolverine") ||
            title.contains("transformers") ||
            overview.contains("action") || overview.contains("fight") || overview.contains("battle") ||
            overview.contains("warrior") || overview.contains("superhero") || overview.contains("combat") ||
            overview.contains("protect") || overview.contains("defeat") || overview.contains("enemy") ||
            overview.contains("villain") || overview.contains("martial") || overview.contains("save the world") ||
            overview.contains("mission") || overview.contains("weapon") || overview.contains("confront")
        }

        "Petualangan" -> {
            genres.any {
                it.contains("adventure") || it.contains("petualang") || it.contains("quest") ||
                it.contains("fantasy") || it.contains("family")
            } ||
            title.contains("adventure") || title.contains("petualang") || title.contains("journey") ||
            title.contains("quest") || title.contains("explore") || title.contains("island") ||
            title.contains("wild") || title.contains("sea") || title.contains("pirate") ||
            title.contains("voyage") || title.contains("treasure") || title.contains("moana") ||
            title.contains("one piece") || title.contains("avatar") || title.contains("pokemon") ||
            title.contains("doraemon") ||
            overview.contains("adventure") || overview.contains("journey") || overview.contains("quest") ||
            overview.contains("travel") || overview.contains("explore") || overview.contains("island") ||
            overview.contains("discover") || overview.contains("expedition") || overview.contains("wild") ||
            overview.contains("voyage") || overview.contains("world") || overview.contains("search for")
        }

        "Animasi" -> {
            // In Cartoon+, all movies are animations/cartoons/anime
            genres.any {
                it.contains("animation") || it.contains("animasi") || it.contains("cartoon") ||
                it.contains("anime") || it.contains("family")
            } ||
            overview.contains("animat") || overview.contains("cartoon") || overview.contains("anime") ||
            overview.contains("pixar") || overview.contains("disney") || overview.contains("dreamworks") ||
            overview.contains("voice") || movie.isTv ||
            title.contains("robot") || title.contains("inside out") || title.contains("shrek") ||
            title.contains("panda") || title.contains("minion") || title.contains("despicable") ||
            title.contains("toy story") || title.contains("frozen") || title.contains("moana") ||
            title.contains("mario") || title.contains("spider-man") || title.contains("doraemon") ||
            title.contains("dragon") || title.contains("incredibles") || title.contains("cars") ||
            title.contains("zootopia") ||
            // Fallback: If genres list is empty from server, this app is Cartoon+ so items are animation!
            genres.isEmpty()
        }

        "Anime" -> {
            genres.any {
                it.contains("anime") || it.contains("japanese")
            } ||
            title.contains("naruto") || title.contains("one piece") || title.contains("dragon ball") ||
            title.contains("bleach") || title.contains("titan") || title.contains("slayer") ||
            title.contains("jujutsu") || title.contains("hunter") || title.contains("doraemon") ||
            title.contains("ghibli") || title.contains("conan") || title.contains("shinchan") ||
            title.contains("boruto") || title.contains("hero academia") || title.contains("chainsaw") ||
            title.contains("death note") || title.contains("haikyuu") ||
            overview.contains("anime") || overview.contains("manga") || overview.contains("japan") ||
            overview.contains("shonen") || overview.contains("shinobi") || overview.contains("demon slayer")
        }

        "Komedi" -> {
            genres.any {
                it.contains("comedy") || it.contains("komedi") || it.contains("humor") ||
                it.contains("family")
            } ||
            title.contains("comedy") || title.contains("funny") || title.contains("minion") ||
            title.contains("shrek") || title.contains("spongebob") || title.contains("panda") ||
            title.contains("boss baby") || title.contains("bad guys") || title.contains("garfield") ||
            title.contains("gintama") || title.contains("tom and jerry") ||
            overview.contains("comedy") || overview.contains("funny") || overview.contains("hilarious") ||
            overview.contains("humor") || overview.contains("laugh") || overview.contains("chaos") ||
            overview.contains("fun") || overview.contains("silly") || overview.contains("mischief") ||
            overview.contains("amusing")
        }

        "Fantasi" -> {
            genres.any {
                it.contains("fantasy") || it.contains("fantasi") || it.contains("magic") ||
                it.contains("myth") || it.contains("supernatural")
            } ||
            title.contains("magic") || title.contains("dragon") || title.contains("witch") ||
            title.contains("wizard") || title.contains("myth") || title.contains("fairy") ||
            title.contains("demon") || title.contains("spirit") || title.contains("aladdin") ||
            title.contains("frozen") || title.contains("avatar") || title.contains("shrek") ||
            title.contains("raya") ||
            overview.contains("magic") || overview.contains("magical") || overview.contains("fantasy") ||
            overview.contains("wizard") || overview.contains("dragon") || overview.contains("spell") ||
            overview.contains("curse") || overview.contains("myth") || overview.contains("supernatural") ||
            overview.contains("kingdom") || overview.contains("powers") || overview.contains("sorcerer") ||
            overview.contains("enchanted")
        }

        "Sci-Fi" -> {
            genres.any {
                it.contains("sci-fi") || it.contains("science fiction") || it.contains("scifi") ||
                it.contains("cyber") || it.contains("futuristic")
            } ||
            title.contains("robot") || title.contains("transformer") || title.contains("space") ||
            title.contains("alien") || title.contains("future") || title.contains("star") ||
            title.contains("cyber") || title.contains("gundam") || title.contains("matrix") ||
            title.contains("doraemon") ||
            overview.contains("sci-fi") || overview.contains("science fiction") || overview.contains("robot") ||
            overview.contains("space") || overview.contains("alien") || overview.contains("future") ||
            overview.contains("technology") || overview.contains("planet") || overview.contains("galaxy") ||
            overview.contains("universe") || overview.contains("dimension") || overview.contains("cyber") ||
            overview.contains("cyborg") || overview.contains("spaceship")
        }

        else -> {
            val q = genreFilter.lowercase()
            genres.any { it.contains(q) } || title.contains(q) || overview.contains(q)
        }
    }
}


