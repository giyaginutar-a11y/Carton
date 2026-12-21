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
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MovieItem
import com.example.ui.components.MovieGridCard
import com.example.ui.components.MovieGridCardSkeleton
import com.example.ui.components.SearchSkeletonLoading
import com.example.ui.components.ambientOrangeGlow
import com.example.ui.components.liquidGlass
import com.example.ui.theme.CartoonAmberLight
import com.example.ui.theme.CartoonBorder
import com.example.ui.theme.CartoonDarkBg
import com.example.ui.theme.CartoonOrange
import com.example.ui.theme.CartoonSurfaceVariant
import com.example.ui.theme.CartoonTextPrimary
import com.example.ui.theme.CartoonTextSecondary
import com.example.ui.util.AppStrings
import com.example.ui.viewmodel.SearchUiState

data class SearchCategoryItem(
    val title: String,
    val subtitle: String,
    val searchQuery: String,
    val icon: ImageVector,
    val gradientColors: List<Color>
)

val SEARCH_CATEGORIES = listOf(
    SearchCategoryItem(
        title = "Aksi & Laga",
        subtitle = "Pertarungan seru & epik",
        searchQuery = "Action",
        icon = Icons.Default.Bolt,
        gradientColors = listOf(Color(0xFF7F1D1D), Color(0xFFDC2626))
    ),
    SearchCategoryItem(
        title = "Anime Populer",
        subtitle = "Shonen, Isekai & Jepang",
        searchQuery = "Anime",
        icon = Icons.Default.Bolt,
        gradientColors = listOf(Color(0xFF1E1B4B), Color(0xFF4F46E5))
    ),
    SearchCategoryItem(
        title = "Animasi 3D",
        subtitle = "Visual magis modern",
        searchQuery = "Animation",
        icon = Icons.Default.AutoAwesome,
        gradientColors = listOf(Color(0xFF78350F), Color(0xFFD97706))
    ),
    SearchCategoryItem(
        title = "Komedi Lucu",
        subtitle = "Penuh tawa & ceria",
        searchQuery = "Comedy",
        icon = Icons.Default.Mood,
        gradientColors = listOf(Color(0xFF064E3B), Color(0xFF059669))
    ),
    SearchCategoryItem(
        title = "Petualangan",
        subtitle = "Jelajahi dunia misterius",
        searchQuery = "Adventure",
        icon = Icons.Default.Explore,
        gradientColors = listOf(Color(0xFF0F172A), Color(0xFF0284C7))
    ),
    SearchCategoryItem(
        title = "Fantasi & Sihir",
        subtitle = "Dunia mitos & sihir",
        searchQuery = "Fantasy",
        icon = Icons.Default.AutoAwesome,
        gradientColors = listOf(Color(0xFF4A044E), Color(0xFF9333EA))
    ),
    SearchCategoryItem(
        title = "Sci-Fi & Robot",
        subtitle = "Masa depan & antariksa",
        searchQuery = "Sci-Fi",
        icon = Icons.Default.RocketLaunch,
        gradientColors = listOf(Color(0xFF1E293B), Color(0xFF2563EB))
    ),
    SearchCategoryItem(
        title = "Keluarga & Anak",
        subtitle = "Ramah untuk semua umur",
        searchQuery = "Family",
        icon = Icons.Default.FamilyRestroom,
        gradientColors = listOf(Color(0xFF831843), Color(0xFFDB2777))
    )
)

val TRENDING_SEARCHES = listOf(
    "Naruto Shippuden",
    "One Piece",
    "Demon Slayer",
    "Doraemon",
    "Dragon Ball Super",
    "Attack on Titan",
    "Spiderman",
    "Jujutsu Kaisen"
)

val SEARCH_TITLE_SUGGESTIONS = (TRENDING_SEARCHES + listOf(
    "Spider-Man",
    "Shrek",
    "SpongeBob SquarePants",
    "Sonic the Hedgehog",
    "Spirited Away",
    "Super Mario Bros. Movie",
    "Kung Fu Panda",
    "Minions",
    "Moana",
    "Frozen"
)).distinct()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    query: String,
    onQueryChanged: (String) -> Unit,
    searchState: SearchUiState,
    onMovieClick: (MovieItem) -> Unit,
    onGenreClick: (String) -> Unit = {},
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    strings: AppStrings,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val pullState = rememberPullToRefreshState()
    var selectedSortFilter by remember { mutableStateOf("Semua") }
    var dismissedSuggestion by remember { mutableStateOf<String?>(null) }
    val queryText = query.trim()
    val fetchedSuggestionTitles = (searchState as? SearchUiState.Success)
        ?.results
        .orEmpty()
        .flatMap { listOfNotNull(it.displayTitle, it.originalTitle) }
    val matchingTitleSuggestions = if (queryText.isNotEmpty() && dismissedSuggestion != query) {
        val candidates = (SEARCH_TITLE_SUGGESTIONS + fetchedSuggestionTitles)
            .filter { it.isNotBlank() }
            .distinctBy { it.lowercase() }
        val startsWithQuery = candidates.filter { it.startsWith(queryText, ignoreCase = true) }
        (startsWithQuery + candidates.filter {
            !it.startsWith(queryText, ignoreCase = true) && it.contains(queryText, ignoreCase = true)
        }).take(6)
    } else {
        emptyList()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CartoonDarkBg)
            .ambientOrangeGlow()
            .padding(top = 10.dp)
            .testTag("search_screen")
    ) {
        // Search Input Bar
        OutlinedTextField(
            value = query,
            onValueChange = {
                dismissedSuggestion = null
                onQueryChanged(it)
            },
            placeholder = {
                Text(
                    text = strings.searchHint,
                    color = CartoonTextSecondary,
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = strings.search,
                    tint = if (query.isNotEmpty()) CartoonOrange else CartoonTextSecondary
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = {
                        dismissedSuggestion = null
                        onQueryChanged("")
                    }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear",
                            tint = CartoonTextSecondary
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedBorderColor = CartoonOrange,
                unfocusedBorderColor = CartoonBorder,
                focusedTextColor = CartoonTextPrimary,
                unfocusedTextColor = CartoonTextPrimary,
                cursorColor = CartoonOrange
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .liquidGlass(shape = RoundedCornerShape(18.dp), interactive = false)
                .testTag("search_input_field")
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (matchingTitleSuggestions.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .liquidGlass(shape = RoundedCornerShape(18.dp), interactive = false)
                    .padding(vertical = 4.dp)
            ) {
                matchingTitleSuggestions.forEach { suggestion ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                dismissedSuggestion = suggestion
                                onQueryChanged(suggestion)
                                focusManager.clearFocus()
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                            .testTag("search_suggestion_${suggestion.lowercase().replace(' ', '_')}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = CartoonTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = suggestion,
                            color = CartoonTextPrimary,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Pull-to-refresh wraps all search result states
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            state = pullState,
            modifier = Modifier.fillMaxSize()
        ) {
            // Search Results Content
            when (searchState) {
                is SearchUiState.Idle -> {
                    if (queryText.isEmpty()) {
                        SearchDiscoveryView(
                            onTagSelected = { selected ->
                                onQueryChanged(selected)
                                focusManager.clearFocus()
                            },
                            onGenreSelected = onGenreClick
                        )
                    }
                }

                is SearchUiState.Loading -> {
                    SearchSkeletonLoading()
                }

                is SearchUiState.Searching -> {
                    if (searchState.results.isEmpty()) {
                        SearchSkeletonLoading()
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 115.dp),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 90.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("search_results_grid")
                        ) {
                            items(
                                searchState.results,
                                key = { "search_${it.idString}_${it.displayTitle}" }
                            ) { movie ->
                                MovieGridCard(movie = movie, onClick = { onMovieClick(movie) })
                            }
                            items(count = 4) {
                                MovieGridCardSkeleton()
                            }
                        }
                    }
                }

                is SearchUiState.Error -> {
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
                    }
                }

                is SearchUiState.Success -> {
                    val rawResults = searchState.results

                    // Client-side filtering & sorting
                    val filteredResults = when (selectedSortFilter) {
    "Rating Tertinggi" ->
        rawResults.sortedByDescending { movie ->
            movie.displayRating.toDoubleOrNull() ?: 0.0
        }

    "Film Saja" -> rawResults.filter { !it.isTv }
    "Serial TV" -> rawResults.filter { it.isTv }
    else -> rawResults
}

                    if (rawResults.isEmpty()) {
                        // Professional empty result recovery state
                        SearchEmptyRecoveryView(
                            query = query,
                            onCategoryClick = { catName ->
                                onQueryChanged(catName)
                                focusManager.clearFocus()
                            }
                        )
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Professional Result Count & Filter Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Hasil Pencarian",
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
                                            text = "${filteredResults.size} Film",
                                            color = CartoonOrange,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Quick Filter Chips (Semua, Rating, Film Saja, Serial TV)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val filterOptions = listOf(
                                    "Semua" to Icons.Default.Category,
                                    "Rating Tertinggi" to Icons.Default.Star,
                                    "Film Saja" to Icons.Default.Movie,
                                    "Serial TV" to Icons.Default.Tv
                                )
                                filterOptions.forEach { (filterText, filterIcon) ->
                                    val isFilterActive = selectedSortFilter == filterText
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (isFilterActive) CartoonOrange else CartoonSurfaceVariant)
                                            .border(
                                                0.8.dp,
                                                if (isFilterActive) CartoonOrange else CartoonBorder,
                                                RoundedCornerShape(14.dp)
                                            )
                                            .clickable { selectedSortFilter = filterText }
                                            .padding(horizontal = 12.dp, vertical = 5.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Icon(
                                                imageVector = filterIcon,
                                                contentDescription = null,
                                                tint = if (isFilterActive) Color.Black else CartoonTextSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = filterText,
                                                color = if (isFilterActive) Color.Black else CartoonTextSecondary,
                                                fontSize = 11.5.sp,
                                                fontWeight = if (isFilterActive) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 115.dp),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 90.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("search_results_grid")
                            ) {
                                items(filteredResults, key = { "search_${it.idString}_${it.displayTitle}" }) { movie ->
                                    MovieGridCard(
                                        movie = movie,
                                        onClick = { onMovieClick(movie) }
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
 * Professional Movie App Category & Discovery View shown when user hasn't typed a query yet.
 */
@Composable
private fun SearchDiscoveryView(
    onTagSelected: (String) -> Unit,
    onGenreSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 90.dp)
    ) {
        // Professional Category & Genre Exploration Header
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(CartoonOrange.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Category,
                    contentDescription = null,
                    tint = CartoonOrange,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Jelajahi Kategori & Genre",
                    color = CartoonTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Pilih kategori untuk menemukan kartun & anime terbaik",
                    color = CartoonTextSecondary,
                    fontSize = 11.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2-Column Grid of Cinematic Category Cards
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (i in SEARCH_CATEGORIES.indices step 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val item1 = SEARCH_CATEGORIES[i]
                    Box(modifier = Modifier.weight(1f)) {
                        SearchCategoryCard(
                            item = item1,
                            onClick = { onGenreSelected(item1.searchQuery) }
                        )
                    }

                    if (i + 1 < SEARCH_CATEGORIES.size) {
                        val item2 = SEARCH_CATEGORIES[i + 1]
                        Box(modifier = Modifier.weight(1f)) {
                            SearchCategoryCard(
                                item = item2,
                                onClick = { onGenreSelected(item2.searchQuery) }
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Whatshot, contentDescription = null, tint = CartoonOrange, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Paling Banyak Dicari",
                color = CartoonTextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TRENDING_SEARCHES.forEachIndexed { index, title ->
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(CartoonSurfaceVariant)
                        .border(0.8.dp, CartoonBorder, RoundedCornerShape(14.dp))
                        .clickable { onTagSelected(title) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("#${index + 1}", color = CartoonOrange, fontSize = 11.5.sp, fontWeight = FontWeight.Black)
                    Text(title, color = CartoonTextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

/**
 * Rich Cinematic Category Card inspired by Netflix / Disney+ category tiles.
 */
@Composable
private fun SearchCategoryCard(
    item: SearchCategoryItem,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(CartoonSurfaceVariant)
            .border(1.dp, CartoonBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = CartoonOrange,
            modifier = Modifier
                .size(22.dp)
                .align(Alignment.CenterStart)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 34.dp)
                .align(Alignment.CenterStart)
        ) {
            Text(
                text = item.title,
                color = CartoonTextPrimary,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.subtitle,
                color = CartoonTextSecondary,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Normal,
                lineHeight = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Clean recovery state when a search term has no results.
 */
@Composable
private fun SearchEmptyRecoveryView(
    query: String,
    onCategoryClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(CartoonSurfaceVariant)
                .border(1.dp, CartoonBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = CartoonTextSecondary.copy(alpha = 0.6f),
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Tidak Ada Hasil untuk \"$query\"",
            color = CartoonTextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Coba kata kunci lain atau jelajahi genre populer berikut:",
            color = CartoonTextSecondary,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(18.dp))

        // Quick Category Suggestions
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Anime", "Action", "Animation", "Comedy", "Fantasy").forEach { genre ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(CartoonOrange.copy(alpha = 0.15f))
                        .border(1.dp, CartoonOrange.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .clickable { onCategoryClick(genre) }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = genre,
                        color = CartoonOrange,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

