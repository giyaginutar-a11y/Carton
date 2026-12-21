package com.example.data.repository

import android.content.Context
import com.example.data.api.ApiService
import com.example.data.local.db.ApiCacheDao
import com.example.data.local.db.ApiCacheEntity
import com.example.data.local.db.AppDatabase
import com.example.data.model.GENRE_NAME_TO_ID
import com.example.data.model.HomeResult
import com.example.data.model.MovieItem
import com.example.data.model.MoviesListResult
import com.example.data.model.SearchResult
import com.example.data.model.TmdbMovieDto
import com.example.data.model.TmdbMovieCollectionDto
import com.example.data.model.TvEpisodeInfo
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

class MovieRepository(
    context: Context? = null,
    private val apiService: ApiService = ApiService.create(context)
) {
    private val cacheDao: ApiCacheDao? = context?.let {
        AppDatabase.getInstance(it).apiCacheDao()
    }
    private val gson: Gson = Gson()

    // L1 In-Memory Cache (key -> (timestamp, object))
    private val memoryCache = ConcurrentHashMap<String, Pair<Long, Any>>()

    companion object {
        private const val TTL_HOME_MS = 30L * 60 * 1000 // 30 minutes fresh
        private const val TTL_CATEGORY_MS = 45L * 60 * 1000 // 45 minutes fresh
        private const val TTL_SEARCH_MS = 120L * 60 * 1000 // 2 hours fresh
        private val listType = object : TypeToken<List<TmdbMovieDto>>() {}.type
    }

    suspend fun getHome(forceRefresh: Boolean = false): Result<HomeResult> = withContext(Dispatchers.IO) {
        val cacheKey = "cache_tmdb_v4_home"
        val now = System.currentTimeMillis()

        // 1. Check L1 Memory Cache
        if (!forceRefresh) {
            val memCached = memoryCache[cacheKey]
            if (memCached != null && (now - memCached.first) < TTL_HOME_MS) {
                return@withContext Result.success(memCached.second as HomeResult)
            }
        }

        // 2. Check L2 Room Disk Cache
        var diskStaleResult: HomeResult? = null
        if (!forceRefresh && cacheDao != null) {
            try {
                val dbEntry = cacheDao.getCache(cacheKey)
                if (dbEntry != null) {
                    val parsed = gson.fromJson(dbEntry.dataJson, HomeResult::class.java)
                    if (parsed != null) {
                        diskStaleResult = parsed
                        if ((now - dbEntry.timestamp) < TTL_HOME_MS) {
                            memoryCache[cacheKey] = Pair(dbEntry.timestamp, parsed)
                            return@withContext Result.success(parsed)
                        }
                    }
                }
            } catch (_: Exception) {}
        }

        // 3. Network Fetch - parallel TMDB calls
        return@withContext try {
            coroutineScope {
                val trendingDeferred = async { apiService.getTrendingMovies(page = 1) }
                val nowPlayingDeferred = async { apiService.getNowPlayingMovies(page = 1) }
                val topRatedDeferred = async { apiService.getTopRatedMovies(page = 1) }
                val upcomingDeferred = async { apiService.getUpcomingMovies(page = 1) }
                val upcomingPageTwoDeferred = async { runCatching { apiService.getUpcomingMovies(page = 2) }.getOrNull() }
                val upcomingPageThreeDeferred = async { runCatching { apiService.getUpcomingMovies(page = 3) }.getOrNull() }

                val trending = trendingDeferred.await()
                val nowPlaying = nowPlayingDeferred.await()
                val topRated = topRatedDeferred.await()
                val upcoming = upcomingDeferred.await()
                val upcomingPages = listOfNotNull(
                    upcoming,
                    upcomingPageTwoDeferred.await(),
                    upcomingPageThreeDeferred.await()
                )

                val trendingItems = trending.results
                    ?.filter { it.mediaType != "tv" && !it.posterPath.isNullOrBlank() }
                    ?.map { it.toMovieItem() }
                    ?: emptyList()

                val heroBanners = trendingItems.take(5)
                val trendingMovies = trendingItems.take(10)

                val nowPlayingItems = nowPlaying.results
                    ?.filter { !it.posterPath.isNullOrBlank() && it.mediaType != "tv" }
                    ?.map { it.toMovieItem() }
                    ?: emptyList()

                val allTimeBest = topRated.results
                    ?.filter { !it.posterPath.isNullOrBlank() }
                    ?.map { it.toMovieItem() }
                    ?.take(15)
                    ?: emptyList()

                val upcomingCandidates = upcomingPages
                    .flatMap { it.results.orEmpty() }
                    .filter { !it.posterPath.isNullOrBlank() }
                    .distinctBy { it.id }
                    .take(60)
                    .map { it.toMovieItem() }

                val upcomingItems = mutableListOf<MovieItem>()
                upcomingCandidates.chunked(4).forEach { candidateBatch ->
                    val enrichedBatch = candidateBatch.map { candidate ->
                        async {
                            val details = runCatching {
                                apiService.getMovieDetail(movieId = candidate.idString, appendToResponse = "credits")
                            }.recoverCatching {
                                apiService.getMovieDetail(movieId = candidate.idString)
                            }.getOrNull()?.toMovieItem()
                            details?.copy(
                                posterUrl = details.posterUrl ?: candidate.posterUrl,
                                backdropUrl = details.backdropUrl ?: candidate.backdropUrl
                            ) ?: candidate
                        }
                    }.map { it.await() }
                    upcomingItems += enrichedBatch.filter {
                        it.status.equals("Post Production", ignoreCase = true)
                    }
                }

                val homeResult = HomeResult(
                    heroBanner = heroBanners,
                    nowPlaying = nowPlayingItems.take(15),
                    trendingMovies = trendingMovies,
                    trendingSeries = emptyList(),
                    allTimeBest = allTimeBest,
                    upcoming = upcomingItems
                )

                memoryCache[cacheKey] = Pair(now, homeResult)
                cacheDao?.let { dao ->
                    try {
                        dao.putCache(
                            ApiCacheEntity(
                                key = cacheKey,
                                dataJson = gson.toJson(homeResult),
                                timestamp = now
                            )
                        )
                    } catch (_: Exception) {}
                }
                Result.success(homeResult)
            }
        } catch (e: Exception) {
            if (diskStaleResult != null) {
                Result.success(diskStaleResult)
            } else {
                val memFallback = if (forceRefresh) null else memoryCache[cacheKey]?.second as? HomeResult
                if (memFallback != null) Result.success(memFallback)
                else Result.failure(e)
            }
        }
    }

    suspend fun getMoviesByFilter(
        filter: String,
        page: Int = 1,
        forceRefresh: Boolean = false
    ): Result<MoviesListResult> = withContext(Dispatchers.IO) {
        val cacheKey = "cache_tmdb_v3_${filter}_$page"
        val now = System.currentTimeMillis()

        // 1. Check L1 Memory Cache
        if (!forceRefresh) {
            val memCached = memoryCache[cacheKey]
            if (memCached != null && (now - memCached.first) < TTL_CATEGORY_MS) {
                return@withContext Result.success(memCached.second as MoviesListResult)
            }
        }

        // 2. Check L2 Room Disk Cache
        var diskStaleResult: MoviesListResult? = null
        if (!forceRefresh && cacheDao != null) {
            try {
                val dbEntry = cacheDao.getCache(cacheKey)
                if (dbEntry != null) {
                    val parsed = gson.fromJson(dbEntry.dataJson, MoviesListResult::class.java)
                    if (parsed != null) {
                        diskStaleResult = parsed
                        if ((now - dbEntry.timestamp) < TTL_CATEGORY_MS) {
                            memoryCache[cacheKey] = Pair(dbEntry.timestamp, parsed)
                            return@withContext Result.success(parsed)
                        }
                    }
                }
            } catch (_: Exception) {}
        }

        // 3. Network Fetch - map filter name to TMDB endpoint
        return@withContext try {
            val response = when (filter) {
                "popular" -> apiService.getPopularMovies(page = page)
                "top_rated" -> apiService.getTopRatedMovies(page = page)
                "now_playing" -> apiService.getNowPlayingMovies(page = page)
                "upcoming" -> apiService.getUpcomingMovies(page = page)
                else -> {
                    // Try genre-based discover
                    val genreId = GENRE_NAME_TO_ID[filter.lowercase()]
                    if (genreId != null) {
                        apiService.discoverMovies(withGenres = genreId.toString(), page = page)
                    } else {
                        apiService.getPopularMovies(page = page)
                    }
                }
            }

            val items = response.results
                ?.filter { !it.posterPath.isNullOrBlank() && it.mediaType != "tv" }
                ?.map { it.toMovieItem() }
                ?: emptyList()

            val filteredItems = if (filter.equals("upcoming", ignoreCase = true)) {
                coroutineScope {
                    items.chunked(4).flatMap { batch ->
                        batch.map { candidate ->
                            async {
                                val details = runCatching {
                                    apiService.getMovieDetail(
                                        movieId = candidate.idString,
                                        appendToResponse = "credits"
                                    )
                                }.recoverCatching {
                                    apiService.getMovieDetail(movieId = candidate.idString)
                                }.getOrNull()?.toMovieItem()
                                details?.copy(
                                    posterUrl = details.posterUrl ?: candidate.posterUrl,
                                    backdropUrl = details.backdropUrl ?: candidate.backdropUrl
                                ) ?: candidate
                            }
                        }.map { it.await() }
                    }.filter { it.status.equals("Post Production", ignoreCase = true) }
                }
            } else {
                items
            }

            val result = MoviesListResult(
                filter = filter,
                page = response.page,
                totalPages = response.totalPages,
                totalResults = response.totalResults,
                results = filteredItems
            )

            memoryCache[cacheKey] = Pair(now, result)
            cacheDao?.let { dao ->
                try {
                    dao.putCache(
                        ApiCacheEntity(
                            key = cacheKey,
                            dataJson = gson.toJson(result),
                            timestamp = now
                        )
                    )
                } catch (_: Exception) {}
            }
            Result.success(result)
        } catch (e: Exception) {
            if (diskStaleResult != null) {
                Result.success(diskStaleResult)
            } else {
                val memFallback = if (forceRefresh) null else memoryCache[cacheKey]?.second as? MoviesListResult
                if (memFallback != null) Result.success(memFallback)
                else Result.failure(e)
            }
        }
    }

    suspend fun searchMovies(
        query: String,
        page: Int = 1,
        forceRefresh: Boolean = false
    ): Result<SearchResult> = withContext(Dispatchers.IO) {
        val normalizedQuery = query.trim().lowercase()
        val cacheKey = "cache_tmdb_v3_search_${normalizedQuery}_$page"
        val now = System.currentTimeMillis()

        // 1. Check L1 Memory Cache
        if (!forceRefresh) {
            val memCached = memoryCache[cacheKey]
            if (memCached != null && (now - memCached.first) < TTL_SEARCH_MS) {
                return@withContext Result.success(memCached.second as SearchResult)
            }
        }

        // 2. Check L2 Room Disk Cache
        var diskStaleResult: SearchResult? = null
        if (!forceRefresh && cacheDao != null) {
            try {
                val dbEntry = cacheDao.getCache(cacheKey)
                if (dbEntry != null) {
                    val parsed = gson.fromJson(dbEntry.dataJson, SearchResult::class.java)
                    if (parsed != null) {
                        diskStaleResult = parsed
                        if ((now - dbEntry.timestamp) < TTL_SEARCH_MS) {
                            memoryCache[cacheKey] = Pair(dbEntry.timestamp, parsed)
                            return@withContext Result.success(parsed)
                        }
                    }
                }
            } catch (_: Exception) {}
        }

        // 3. Network Fetch
        return@withContext try {
            val response = apiService.searchMulti(query = query, page = page)

            val items = response.results
                ?.filter { dto ->
                    // Include movies and TV, exclude persons, exclude entries without posters
                    dto.mediaType != "person" && !dto.posterPath.isNullOrBlank()
                }
                ?.map { it.toMovieItem() }
                ?: emptyList()

            val result = SearchResult(
                query = query,
                page = response.page,
                totalPages = response.totalPages,
                totalResults = response.totalResults,
                results = items
            )

            memoryCache[cacheKey] = Pair(now, result)
            cacheDao?.let { dao ->
                try {
                    dao.putCache(
                        ApiCacheEntity(
                            key = cacheKey,
                            dataJson = gson.toJson(result),
                            timestamp = now
                        )
                    )
                } catch (_: Exception) {}
            }
            Result.success(result)
        } catch (e: Exception) {
            if (diskStaleResult != null) {
                Result.success(diskStaleResult)
            } else {
                val memFallback = if (forceRefresh) null else memoryCache[cacheKey]?.second as? SearchResult
                if (memFallback != null) Result.success(memFallback)
                else Result.failure(e)
            }
        }
    }

    suspend fun getMovieDetail(id: String, type: String = "movie", forceRefresh: Boolean = false): Result<MovieItem> = withContext(Dispatchers.IO) {
        val cacheKey = "cache_tmdb_v8_detail_${type}_$id"
        val now = System.currentTimeMillis()

        // 1. Check L1 Memory Cache
        if (!forceRefresh) {
            val memCached = memoryCache[cacheKey]
            if (memCached != null && (now - memCached.first) < TTL_SEARCH_MS) {
                return@withContext Result.success(memCached.second as MovieItem)
            }
        }

        // 2. Check L2 Room Disk Cache
        var diskStaleResult: MovieItem? = null
        if (!forceRefresh && cacheDao != null) {
            try {
                val dbEntry = cacheDao.getCache(cacheKey)
                if (dbEntry != null) {
                    val parsed = gson.fromJson(dbEntry.dataJson, MovieItem::class.java)
                    if (parsed != null) {
                        diskStaleResult = parsed
                        if ((now - dbEntry.timestamp) < TTL_SEARCH_MS) {
                            memoryCache[cacheKey] = Pair(dbEntry.timestamp, parsed)
                            return@withContext Result.success(parsed)
                        }
                    }
                }
            } catch (_: Exception) {}
        }

        // 3. Network Fetch - call the appropriate TMDB endpoint based on type
        return@withContext try {
            val (localizedDetail, englishFallback) = coroutineScope {
                val localizedDetailRequest = async {
                    if (type.equals("tv", ignoreCase = true)) {
                        apiService.getTvDetail(seriesId = id, language = "id-ID").toMovieItem()
                    } else {
                        apiService.getMovieDetail(movieId = id, language = "id-ID").toMovieItem()
                    }
                }
                val englishTextRequest = async {
                    try {
                        if (type.equals("tv", ignoreCase = true)) {
                            apiService.getTvDetail(seriesId = id, language = "en-US").let {
                                Triple(it.overview, it.tagline, it.videos?.officialYoutubeTrailerUrl())
                            }
                        } else {
                            apiService.getMovieDetail(movieId = id, language = "en-US").let {
                                Triple(it.overview, it.tagline, it.videos?.officialYoutubeTrailerUrl())
                            }
                        }
                    } catch (_: Exception) {
                        Triple(null, null, null)
                    }
                }
                localizedDetailRequest.await() to englishTextRequest.await()
            }
            val result = localizedDetail.copy(
                overview = englishFallback.first?.takeIf { it.isNotBlank() } ?: localizedDetail.overview,
                tagline = englishFallback.second?.takeIf { it.isNotBlank() } ?: localizedDetail.tagline,
                trailerUrl = localizedDetail.trailerUrl ?: englishFallback.third
            )

            memoryCache[cacheKey] = Pair(now, result)
            cacheDao?.let { dao ->
                try {
                    dao.putCache(
                        ApiCacheEntity(
                            key = cacheKey,
                            dataJson = gson.toJson(result),
                            timestamp = now
                        )
                    )
                } catch (_: Exception) {}
            }
            Result.success(result)
        } catch (e: Exception) {
            if (diskStaleResult != null) {
                Result.success(diskStaleResult)
            } else {
                val memFallback = if (forceRefresh) null else memoryCache[cacheKey]?.second as? MovieItem
                if (memFallback != null) Result.success(memFallback)
                else Result.failure(e)
            }
        }
    }

    suspend fun getMovieCollectionMovies(collectionId: Long): Result<List<MovieItem>> = withContext(Dispatchers.IO) {
        val cacheKey = "cache_tmdb_v1_collection_$collectionId"
        val now = System.currentTimeMillis()
        val cached = memoryCache[cacheKey]
        val cachedMovies = cached?.second as? List<MovieItem>
        if (cached != null && cachedMovies != null && now - cached.first < TTL_SEARCH_MS) {
            return@withContext Result.success(cachedMovies)
        }

        try {
            val movies = apiService.getMovieCollection(collectionId).parts.orEmpty()
                .map { it.copy(mediaType = "movie").toMovieItem() }
            memoryCache[cacheKey] = Pair(now, movies)
            Result.success(movies)
        } catch (error: Exception) {
            if (cachedMovies != null) Result.success(cachedMovies) else Result.failure(error)
        }
    }

    suspend fun getTvSeasonEpisodes(
        seriesId: String,
        seasonNumber: Int,
        forceRefresh: Boolean = false
    ): Result<List<TvEpisodeInfo>> = withContext(Dispatchers.IO) {
        val cacheKey = "cache_tmdb_v3_tv_season_${seriesId}_$seasonNumber"
        val now = System.currentTimeMillis()

        if (!forceRefresh) {
            val cached = memoryCache[cacheKey]
            val episodes = cached?.second as? List<TvEpisodeInfo>
            if (cached != null && episodes != null && now - cached.first < TTL_CATEGORY_MS) {
                return@withContext Result.success(episodes)
            }
        }

        var staleEpisodes: List<TvEpisodeInfo>? = null
        if (!forceRefresh && cacheDao != null) {
            try {
                val entry = cacheDao.getCache(cacheKey)
                if (entry != null) {
                    val parsed: List<TvEpisodeInfo>? = gson.fromJson(
                        entry.dataJson,
                        object : TypeToken<List<TvEpisodeInfo>>() {}.type
                    )
                    if (parsed != null) {
                        staleEpisodes = parsed
                        if (now - entry.timestamp < TTL_CATEGORY_MS) {
                            memoryCache[cacheKey] = Pair(entry.timestamp, parsed)
                            return@withContext Result.success(parsed)
                        }
                    }
                }
            } catch (_: Exception) {}
        }

        try {
            val episodes = apiService.getTvSeasonDetail(seriesId, seasonNumber).episodes
                .orEmpty()
                .mapNotNull { episode ->
                    episode.episodeNumber?.let { number ->
                        TvEpisodeInfo(
                            episodeNumber = number,
                            seasonNumber = seasonNumber,
                            title = episode.name?.takeIf { it.isNotBlank() } ?: "Episode $number",
                            duration = episode.runtime?.takeIf { it > 0 }?.let { "${it}m" }.orEmpty(),
                            overview = episode.overview.orEmpty(),
                            stillUrl = episode.stillPath?.let {
                                if (it.startsWith("http")) it else "https://image.tmdb.org/t/p/w300$it"
                            }
                        )
                    }
                }
            memoryCache[cacheKey] = Pair(now, episodes)
            cacheDao?.let { dao ->
                try {
                    dao.putCache(
                        ApiCacheEntity(
                            key = cacheKey,
                            dataJson = gson.toJson(episodes),
                            timestamp = now
                        )
                    )
                } catch (_: Exception) {}
            }
            Result.success(episodes)
        } catch (error: Exception) {
            if (!forceRefresh && staleEpisodes != null) Result.success(staleEpisodes)
            else Result.failure(error)
        }
    }
}