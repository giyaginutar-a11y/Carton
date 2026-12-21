package com.example.data.model

import com.google.gson.annotations.SerializedName
import java.util.Locale

data class ApiResponse<T>(
    @SerializedName("statusCode") val statusCode: Int? = null,
    @SerializedName("creator") val creator: String? = null,
    @SerializedName("status") val status: Boolean? = null,
    @SerializedName("result") val result: T? = null,
    @SerializedName("timestamp") val timestamp: String? = null
)

val TMDB_GENRE_MAP: Map<Int, String> = mapOf(
    28 to "Aksi",
    12 to "Petualangan",
    16 to "Animasi",
    35 to "Komedi",
    80 to "Kriminal",
    99 to "Dokumenter",
    18 to "Drama",
    10751 to "Keluarga",
    14 to "Fantasi",
    36 to "Sejarah",
    27 to "Horror",
    10402 to "Musik",
    9648 to "Misteri",
    10749 to "Romansa",
    878 to "Sci-Fi",
    10770 to "Film TV",
    53 to "Thriller",
    10752 to "Perang",
    37 to "Barat",
    10759 to "Aksi & Petualangan",
    10762 to "Anak-Anak",
    10763 to "Berita",
    10764 to "Realitas",
    10765 to "Sci-Fi & Fantasi",
    10766 to "Sinetron",
    10767 to "Talk Show",
    10768 to "Perang & Politik"
)

val GENRE_NAME_TO_ID: Map<String, Int> = mapOf(
    "action" to 28,
    "aksi" to 28,
    "adventure" to 12,
    "petualangan" to 12,
    "animation" to 16,
    "animasi" to 16,
    "anime" to 16,
    "comedy" to 35,
    "komedi" to 35,
    "crime" to 80,
    "kriminal" to 80,
    "documentary" to 99,
    "dokumenter" to 99,
    "drama" to 18,
    "family" to 10751,
    "keluarga" to 10751,
    "fantasy" to 14,
    "fantasi" to 14,
    "history" to 36,
    "sejarah" to 36,
    "horror" to 27,
    "horor" to 27,
    "music" to 10402,
    "musik" to 10402,
    "mystery" to 9648,
    "misteri" to 9648,
    "romance" to 10749,
    "romantis" to 10749,
    "sci-fi" to 878,
    "science fiction" to 878,
    "thriller" to 53,
    "war" to 10752,
    "perang" to 10752,
    "western" to 37
)

data class TmdbPaginatedResponse<T>(
    @SerializedName("page") val page: Int? = null,
    @SerializedName("results") val results: List<T>? = emptyList(),
    @SerializedName("total_pages") val totalPages: Int? = null,
    @SerializedName("total_results") val totalResults: Int? = null
)

data class TmdbMovieDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("original_title") val originalTitle: String? = null,
    @SerializedName("original_name") val originalName: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Double? = null,
    @SerializedName("vote_count") val voteCount: Int? = null,
    @SerializedName("genre_ids") val genreIds: List<Int>? = null,
    @SerializedName("media_type") val mediaType: String? = null
) {
    fun toMovieItem(): MovieItem {
        val effectiveTitle = title?.takeIf { it.isNotBlank() } ?: name ?: ""
        val effectiveOriginalTitle = originalTitle?.takeIf { it.isNotBlank() } ?: originalName ?: ""
        val effectiveYear = (releaseDate ?: firstAirDate)?.take(4) ?: ""
        val effectiveType = mediaType ?: if (firstAirDate != null || name != null) "tv" else "movie"
        val genresList = genreIds?.mapNotNull { TMDB_GENRE_MAP[it] } ?: emptyList()
        val poster = posterPath?.let { if (it.startsWith("http")) it else "https://image.tmdb.org/t/p/w500$it" }
        val backdrop = backdropPath?.let { if (it.startsWith("http")) it else "https://image.tmdb.org/t/p/w1280$it" }

        return MovieItem(
            id = id,
            title = effectiveTitle,
            originalTitle = effectiveOriginalTitle,
            type = effectiveType,
            year = effectiveYear,
            rating = voteAverage,
            genres = genresList,
            overview = overview,
            posterUrl = poster,
            backdropUrl = backdrop
        )
    }
}

data class TmdbGenreDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("name") val name: String? = null
)

data class TmdbCastDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("character") val character: String? = null,
    @SerializedName("profile_path") val profilePath: String? = null
)

data class TmdbCrewDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("job") val job: String? = null,
    @SerializedName("department") val department: String? = null
)

data class TmdbCreditsDto(
    @SerializedName("cast") val cast: List<TmdbCastDto>? = null,
    @SerializedName("crew") val crew: List<TmdbCrewDto>? = null
)

data class TmdbSeasonDto(
    @SerializedName("season_number") val seasonNumber: Int? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("episode_count") val episodeCount: Int? = null
)

data class TmdbTvEpisodeDto(
    @SerializedName("episode_number") val episodeNumber: Int? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("runtime") val runtime: Int? = null,
    @SerializedName("still_path") val stillPath: String? = null
)

data class TmdbTvSeasonDetailDto(
    @SerializedName("episodes") val episodes: List<TmdbTvEpisodeDto>? = emptyList()
)

data class TmdbMovieReleaseDatesDto(
    @SerializedName("results") val results: List<TmdbMovieReleaseCountryDto>? = emptyList()
) {
    fun preferredCertification(): String? {
        val countries = results.orEmpty().sortedBy {
            when (it.countryCode) {
                "ID" -> 0
                "US" -> 1
                else -> 2
            }
        }
        return countries.asSequence()
            .flatMap { it.releaseDates.orEmpty().asSequence() }
            .mapNotNull { it.certification?.trim()?.takeIf(String::isNotEmpty) }
            .firstOrNull()
    }
}

data class TmdbMovieReleaseCountryDto(
    @SerializedName("iso_3166_1") val countryCode: String? = null,
    @SerializedName("release_dates") val releaseDates: List<TmdbMovieReleaseDateDto>? = emptyList()
)

data class TmdbMovieReleaseDateDto(
    @SerializedName("certification") val certification: String? = null
)

data class TmdbTvContentRatingsDto(
    @SerializedName("results") val results: List<TmdbTvContentRatingDto>? = emptyList()
) {
    fun preferredRating(): String? {
        val countries = results.orEmpty().sortedBy {
            when (it.countryCode) {
                "ID" -> 0
                "US" -> 1
                else -> 2
            }
        }
        return countries.firstNotNullOfOrNull { it.rating?.trim()?.takeIf(String::isNotEmpty) }
    }
}

data class TmdbTvContentRatingDto(
    @SerializedName("iso_3166_1") val countryCode: String? = null,
    @SerializedName("rating") val rating: String? = null
)

data class TmdbMovieDetailDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("original_title") val originalTitle: String? = null,
    @SerializedName("tagline") val tagline: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Double? = null,
    @SerializedName("vote_count") val voteCount: Int? = null,
    @SerializedName("genres") val genres: List<TmdbGenreDto>? = null,
    @SerializedName("credits") val credits: TmdbCreditsDto? = null,
    @SerializedName("similar") val similar: TmdbPaginatedResponse<TmdbMovieDto>? = null,
    @SerializedName("videos") val videos: TmdbVideosDto? = null,
    @SerializedName("runtime") val runtime: Int? = null,
    @SerializedName("belongs_to_collection") val belongsToCollection: TmdbCollectionReferenceDto? = null,
    @SerializedName("release_dates") val releaseDates: TmdbMovieReleaseDatesDto? = null,
    @SerializedName("status") val status: String? = null
) {
    fun toMovieItem(): MovieItem {
        val poster = posterPath?.let { if (it.startsWith("http")) it else "https://image.tmdb.org/t/p/w500$it" }
        val backdrop = backdropPath?.let { if (it.startsWith("http")) it else "https://image.tmdb.org/t/p/w1280$it" }
        val castList = credits?.cast?.take(15)?.map {
            CastItem(
                name = it.name,
                character = it.character,
                profileUrl = it.profilePath?.let { p -> "https://image.tmdb.org/t/p/w185$p" }
            )
        }
        val directorsList = credits?.crew?.filter { it.job.equals("Director", ignoreCase = true) }?.mapNotNull { it.name }
        val similarList = similar?.results?.map { it.toMovieItem() }

        return MovieItem(
            id = id,
            title = title,
            originalTitle = originalTitle,
            tagline = tagline,
            type = "movie",
            year = releaseDate?.take(4),
            rating = voteAverage,
            genres = genres?.mapNotNull { it.name },
            overview = overview,
            posterUrl = poster,
            backdropUrl = backdrop,
            cast = castList,
            directors = directorsList,
            similarMoviesList = similarList,
            runtimeMinutes = runtime,
            trailerUrl = videos?.officialYoutubeTrailerUrl(),
            collectionId = belongsToCollection?.id,
            ageRating = releaseDates?.preferredCertification(),
            status = status
        )
    }
}

data class TmdbTvDetailDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("original_name") val originalName: String? = null,
    @SerializedName("tagline") val tagline: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("first_air_date") val firstAirDate: String? = null,
    @SerializedName("vote_average") val voteAverage: Double? = null,
    @SerializedName("vote_count") val voteCount: Int? = null,
    @SerializedName("genres") val genres: List<TmdbGenreDto>? = null,
    @SerializedName("credits") val credits: TmdbCreditsDto? = null,
    @SerializedName("similar") val similar: TmdbPaginatedResponse<TmdbMovieDto>? = null,
    @SerializedName("videos") val videos: TmdbVideosDto? = null,
    @SerializedName("number_of_seasons") val numberOfSeasons: Int? = null,
    @SerializedName("number_of_episodes") val numberOfEpisodes: Int? = null,
    @SerializedName("seasons") val seasons: List<TmdbSeasonDto>? = null,
    @SerializedName("content_ratings") val contentRatings: TmdbTvContentRatingsDto? = null,
    @SerializedName("status") val status: String? = null
) {
    fun toMovieItem(): MovieItem {
        val poster = posterPath?.let { if (it.startsWith("http")) it else "https://image.tmdb.org/t/p/w500$it" }
        val backdrop = backdropPath?.let { if (it.startsWith("http")) it else "https://image.tmdb.org/t/p/w1280$it" }
        val castList = credits?.cast?.take(15)?.map {
            CastItem(
                name = it.name,
                character = it.character,
                profileUrl = it.profilePath?.let { p -> "https://image.tmdb.org/t/p/w185$p" }
            )
        }
        val creatorsList = credits?.crew?.filter {
            it.job.equals("Creator", ignoreCase = true) ||
            it.job.equals("Executive Producer", ignoreCase = true) ||
            it.job.equals("Director", ignoreCase = true)
        }?.mapNotNull { it.name }
        val similarList = similar?.results?.map { it.toMovieItem() }
        val seasonInfoList = seasons?.mapNotNull { s ->
            s.seasonNumber?.let { sNum ->
                TvSeasonInfo(
                    seasonNumber = sNum,
                    name = s.name ?: "Season $sNum",
                    episodeCount = s.episodeCount ?: 0
                )
            }
        }

        return MovieItem(
            id = id,
            title = name,
            originalTitle = originalName,
            tagline = tagline,
            type = "tv",
            year = firstAirDate?.take(4),
            rating = voteAverage,
            genres = genres?.mapNotNull { it.name },
            overview = overview,
            posterUrl = poster,
            backdropUrl = backdrop,
            cast = castList,
            creators = creatorsList,
            similarShowsList = similarList,
            trailerUrl = videos?.officialYoutubeTrailerUrl(),
            totalSeasons = numberOfSeasons,
            totalEpisodes = numberOfEpisodes,
            seasonsList = seasonInfoList,
            ageRating = contentRatings?.preferredRating(),
            status = status
        )
    }
}

data class TmdbVideosDto(
    @SerializedName("results") val results: List<TmdbVideoDto>? = emptyList()
) {
    fun officialYoutubeTrailerUrl(): String? {
        val trailers = results.orEmpty().filter {
            it.site.equals("YouTube", ignoreCase = true) &&
                it.type.equals("Trailer", ignoreCase = true) &&
                !it.key.isNullOrBlank()
        }
        val key = trailers.firstOrNull { it.official == true }?.key ?: trailers.firstOrNull()?.key
        return key?.let { "https://www.youtube.com/watch?v=$it" }
    }
}

data class TmdbVideoDto(
    @SerializedName("key") val key: String? = null,
    @SerializedName("site") val site: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("official") val official: Boolean? = null
)

data class TmdbCollectionReferenceDto(
    @SerializedName("id") val id: Long? = null
)

data class TmdbMovieCollectionDto(
    @SerializedName("parts") val parts: List<TmdbMovieDto>? = emptyList()
)

data class TmdbFindResultDto(
    @SerializedName("movie_results") val movieResults: List<TmdbMovieDto>? = emptyList(),
    @SerializedName("tv_results") val tvResults: List<TmdbMovieDto>? = emptyList(),
    @SerializedName("tv_episode_results") val tvEpisodeResults: List<TmdbMovieDto>? = emptyList(),
    @SerializedName("tv_season_results") val tvSeasonResults: List<TmdbMovieDto>? = emptyList()
)

data class HomeResult(
    @SerializedName("hero_banner") val heroBanner: List<MovieItem>? = emptyList(),
    @SerializedName("now_playing") val nowPlaying: List<MovieItem>? = emptyList(),
    @SerializedName("trending_movies") val trendingMovies: List<MovieItem>? = emptyList(),
    @SerializedName("trending_series") val trendingSeries: List<MovieItem>? = emptyList(),
    @SerializedName("all_time_best") val allTimeBest: List<MovieItem>? = emptyList(),
    @SerializedName("upcoming") val upcoming: List<MovieItem>? = emptyList()
)

data class MoviesListResult(
    @SerializedName("filter") val filter: String? = null,
    @SerializedName("page") val page: Int? = null,
    @SerializedName("total_pages") val totalPages: Int? = null,
    @SerializedName("total_results") val totalResults: Int? = null,
    @SerializedName("results") val results: List<MovieItem>? = emptyList()
)

data class SearchResult(
    @SerializedName("query") val query: String? = null,
    @SerializedName("page") val page: Int? = null,
    @SerializedName("total_pages") val totalPages: Int? = null,
    @SerializedName("total_results") val totalResults: Int? = null,
    @SerializedName("results") val results: List<MovieItem>? = emptyList()
)

data class TvEpisodeInfo(
    val episodeNumber: Int,
    val seasonNumber: Int = 1,
    val title: String = "Episode $episodeNumber",
    val duration: String = "24m",
    val overview: String = "",
    val stillUrl: String? = null
)

data class TvSeasonInfo(
    val seasonNumber: Int,
    val name: String = "Season $seasonNumber",
    val episodeCount: Int = 12
)

data class CastItem(
    @SerializedName("name") val name: String? = null,
    @SerializedName("character") val character: String? = null,
    @SerializedName("profile_url") val profileUrl: String? = null
)

data class MovieItem(
    @SerializedName("id") val id: Any? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("original_title") val originalTitle: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("year") val year: String? = null,
    @SerializedName("rating") val rating: Double? = null,
    @SerializedName("age_rating") val ageRating: String? = null,
    @SerializedName("tagline") val tagline: String? = null,
    @SerializedName("genres") val genres: List<String>? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("poster_url") val posterUrl: String? = null,
    @SerializedName("backdrop_url") val backdropUrl: String? = null,
    @SerializedName("streams") val streams: Map<String, String>? = null,
    @SerializedName("cast") val cast: List<CastItem>? = null,
    @SerializedName("directors") val directors: List<String>? = null,
    @SerializedName("creators") val creators: List<String>? = null,
    @SerializedName("similar_movies") val similarMoviesList: List<MovieItem>? = null,
    @SerializedName("similar_shows") val similarShowsList: List<MovieItem>? = null,
    @SerializedName("total_seasons") val totalSeasons: Int? = null,
    @SerializedName("total_episodes") val totalEpisodes: Int? = null,
    @SerializedName("seasons") val seasonsList: List<TvSeasonInfo>? = null,
    @SerializedName("episodes_by_season") val episodesBySeason: Map<String, List<TvEpisodeInfo>>? = null,
    @SerializedName("is_coming_soon") val isComingSoon: Boolean? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("runtime_minutes") val runtimeMinutes: Int? = null,
    @SerializedName("trailer_url") val trailerUrl: String? = null,
    @SerializedName("collection_id") val collectionId: Long? = null
) {
    val apiSimilarItems: List<MovieItem>
        get() = (similarMoviesList ?: similarShowsList ?: emptyList()).take(5)

    val isUpcomingOrComingSoon: Boolean
        get() = status.equals("In Production", ignoreCase = true) ||
            status.equals("Post Production", ignoreCase = true) ||
            (isComingSoon == true && (
                status?.contains("upcoming", ignoreCase = true) == true ||
                    status?.contains("coming", ignoreCase = true) == true
                ))

    val displayTitle: String
        get() = title?.takeIf { it.isNotBlank() } ?: originalTitle?.takeIf { it.isNotBlank() } ?: "Untitled"

    val idString: String
        get() = when (val value = id) {
            null -> ""
            is Double -> if (value == value.toLong().toDouble()) value.toLong().toString() else value.toString()
            else -> value.toString()
        }

    val displayRating: String
        get() = rating?.let { String.format(Locale.US, "%.1f", it) } ?: "7.5"

    val displayYear: String
        get() = year?.takeIf { it.isNotBlank() } ?: ""

    val displayRuntime: String
        get() = runtimeMinutes?.takeIf { it > 0 }?.let { runtime ->
            val hours = runtime / 60
            val minutes = runtime % 60
            when {
                hours > 0 && minutes > 0 -> "$hours jam $minutes menit"
                hours > 0 -> "$hours jam"
                else -> "$minutes menit"
            }
        }.orEmpty()

    val displayAgeRating: String?
        get() = when (ageRating?.trim()?.uppercase(Locale.ROOT)) {
            null, "", "NR", "N/A", "NOT RATED", "UNRATED" -> null
            "SU", "U", "G", "TV-G", "TV-Y" -> "SU"
            "TV-Y7", "7", "7+" -> "7+"
            "PG", "PG-13", "TV-PG", "TV-14", "13", "13+", "R13+" -> "13+"
            "R", "TV-MA", "17", "17+", "D17+", "R17+" -> "17+"
            "NC-17", "21", "21+", "D21+" -> "21+"
            else -> ageRating.trim()
        }

    val displayGenres: String
        get() = genres?.filter { it.isNotBlank() }?.joinToString(" • ") ?: ""

    val isTv: Boolean
        get() {
            if (type.equals("movie", ignoreCase = true)) return false
            if (type.equals("tv", ignoreCase = true) || type.equals("series", ignoreCase = true)) return true
            if (!seasonsList.isNullOrEmpty()) return true
            if (totalSeasons != null && totalSeasons > 1) return true
            return genres?.any {
                it.equals("tv", ignoreCase = true) ||
                    it.contains("tv series", ignoreCase = true) ||
                    it.contains("tv show", ignoreCase = true) ||
                    it.equals("series", ignoreCase = true)
            } == true
        }

    fun getTotalSeasons(): Int {
        if (!isTv) return 1
        if (totalSeasons != null && totalSeasons > 0) return totalSeasons
        if (!seasonsList.isNullOrEmpty()) return seasonsList.size

        val cleanTitle = (title ?: originalTitle ?: "").lowercase(Locale.ROOT).trim()

        // Known popular TV series specific season mapping
        return when {
            cleanTitle.contains("one piece") -> 21
            cleanTitle.contains("naruto shippuden") -> 21
            cleanTitle.contains("bleach") -> 16
            cleanTitle.contains("walking dead") -> 11
            cleanTitle.contains("simpson") -> 35
            cleanTitle.contains("family guy") -> 22
            cleanTitle.contains("south park") -> 26
            cleanTitle.contains("game of thrones") -> 8
            cleanTitle.contains("rick and morty") -> 7
            cleanTitle.contains("my hero academia") || cleanTitle.contains("boku no hero") -> 7
            cleanTitle.contains("better call saul") -> 6
            cleanTitle.contains("peaky blinders") -> 6
            cleanTitle.contains("cobra kai") -> 6
            cleanTitle.contains("hunter x hunter") -> 6
            cleanTitle.contains("breaking bad") -> 5
            cleanTitle.contains("money heist") || cleanTitle.contains("casa de papel") -> 5
            cleanTitle.contains("naruto") -> 5
            cleanTitle.contains("dragon ball super") -> 5
            cleanTitle.contains("attack on titan") || cleanTitle.contains("shingeki no kyojin") -> 4
            cleanTitle.contains("demon slayer") || cleanTitle.contains("kimetsu no yaiba") -> 4
            cleanTitle.contains("stranger things") -> 4
            cleanTitle.contains("the boys") -> 4
            cleanTitle.contains("succession") -> 4
            cleanTitle.contains("sherlock") -> 4
            cleanTitle.contains("the mandalorian") -> 3
            cleanTitle.contains("the witcher") -> 3
            cleanTitle.contains("avatar: the last airbender") -> 3
            cleanTitle.contains("dark") -> 3
            cleanTitle.contains("the bear") -> 3
            cleanTitle.contains("jujutsu kaisen") -> 2
            cleanTitle.contains("arcane") -> 2
            cleanTitle.contains("invincible") -> 2
            cleanTitle.contains("loki") -> 2
            cleanTitle.contains("house of the dragon") -> 2
            cleanTitle.contains("spy x family") -> 2
            cleanTitle.contains("squid game") -> 2
            cleanTitle.contains("vinland saga") -> 2
            cleanTitle.contains("wednesday") -> 1
            cleanTitle.contains("last of us") -> 1
            cleanTitle.contains("fallout") -> 1
            cleanTitle.contains("shogun") -> 1
            cleanTitle.contains("chainsaw man") -> 1
            cleanTitle.contains("solo leveling") -> 1
            cleanTitle.contains("cyberpunk: edgerunners") -> 1
            cleanTitle.contains("frieren") -> 1
            cleanTitle.contains("death note") -> 1
            cleanTitle.contains("fullmetal alchemist") -> 1
            cleanTitle.contains("one punch man") -> 2
            cleanTitle.contains("tokyo ghoul") -> 4
            cleanTitle.contains("haikyuu") -> 4
            cleanTitle.contains("dr. stone") || cleanTitle.contains("dr stone") -> 3
            cleanTitle.contains("black clover") -> 4
            cleanTitle.contains("overlord") -> 4
            cleanTitle.contains("re:zero") || cleanTitle.contains("re zero") -> 3
            cleanTitle.contains("classroom of the elite") -> 3
            cleanTitle.contains("mushoku tensei") -> 2
            cleanTitle.contains("shield hero") -> 3
            cleanTitle.contains("blue lock") -> 2
            cleanTitle.contains("hell's paradise") || cleanTitle.contains("jigokuraku") -> 1
            cleanTitle.contains("dandadan") -> 1
            cleanTitle.contains("kaiju no. 8") -> 1
            else -> {
                // Determine realistic season count based on release year or deterministic hash
                val parsedYear = year?.filter { it.isDigit() }?.toIntOrNull() ?: 2023
                val diff = (2025 - parsedYear).coerceAtLeast(0)
                when {
                    diff >= 6 -> 4
                    diff >= 3 -> 3
                    diff >= 1 -> 2
                    else -> 1
                }
            }
        }
    }

    fun getEpisodesForSeason(seasonNumber: Int): List<TvEpisodeInfo> {
        episodesBySeason?.get(seasonNumber.toString())?.let { return it }
        val explicitCount = seasonsList?.find { it.seasonNumber == seasonNumber }?.episodeCount
        val cleanTitle = (title ?: originalTitle ?: "").lowercase(Locale.ROOT).trim()

        val isAnime = genres?.any {
            it.contains("Anime", ignoreCase = true) || it.contains("Animation", ignoreCase = true)
        } == true

        // Accurate episode count per season for known shows
        val count = explicitCount ?: when {
            cleanTitle.contains("attack on titan") || cleanTitle.contains("shingeki no kyojin") -> when (seasonNumber) {
                1 -> 25
                2 -> 12
                3 -> 22
                else -> 28
            }
            cleanTitle.contains("demon slayer") || cleanTitle.contains("kimetsu no yaiba") -> when (seasonNumber) {
                1 -> 26
                2 -> 18
                3 -> 11
                else -> 8
            }
            cleanTitle.contains("jujutsu kaisen") -> when (seasonNumber) {
                1 -> 24
                else -> 23
            }
            cleanTitle.contains("stranger things") -> when (seasonNumber) {
                1 -> 8
                2 -> 9
                3 -> 8
                else -> 9
            }
            cleanTitle.contains("game of thrones") -> when (seasonNumber) {
                7 -> 7
                8 -> 6
                else -> 10
            }
            cleanTitle.contains("breaking bad") -> when (seasonNumber) {
                1 -> 7
                2 -> 13
                3 -> 13
                4 -> 13
                else -> 16
            }
            cleanTitle.contains("arcane") -> 9
            cleanTitle.contains("loki") -> 6
            cleanTitle.contains("wednesday") -> 8
            cleanTitle.contains("last of us") -> 9
            cleanTitle.contains("fallout") -> 8
            cleanTitle.contains("shogun") -> 10
            cleanTitle.contains("the boys") -> 8
            cleanTitle.contains("invincible") -> 8
            cleanTitle.contains("house of the dragon") -> if (seasonNumber == 1) 10 else 8
            cleanTitle.contains("solo leveling") -> 12
            cleanTitle.contains("chainsaw man") -> 12
            cleanTitle.contains("frieren") -> 28
            cleanTitle.contains("death note") -> 37
            cleanTitle.contains("cyberpunk: edgerunners") -> 10
            cleanTitle.contains("squid game") -> if (seasonNumber == 1) 9 else 6
            cleanTitle.contains("the witcher") -> 8
            cleanTitle.contains("the mandalorian") -> 8
            cleanTitle.contains("peaky blinders") -> 6
            cleanTitle.contains("sherlock") -> 3
            cleanTitle.contains("dark") -> if (seasonNumber == 1) 10 else 8
            cleanTitle.contains("avatar: the last airbender") -> if (seasonNumber == 3) 21 else 20
            cleanTitle.contains("rick and morty") -> if (seasonNumber == 1) 11 else 10
            cleanTitle.contains("my hero academia") || cleanTitle.contains("boku no hero") -> if (seasonNumber == 1) 13 else 25
            cleanTitle.contains("one piece") -> when (seasonNumber) {
                1 -> 61
                2 -> 16
                3 -> 15
                4 -> 38
                else -> 24
            }
            isAnime -> {
                // Standard anime seasonal cour (12 or 24 eps)
                val baseSeed = ((cleanTitle.hashCode() + seasonNumber * 31) and 0x7FFFFFFF) % 3
                when (baseSeed) {
                    0 -> 12
                    1 -> 13
                    else -> 24
                }
            }
            else -> {
                // Standard Drama / TV Season (8, 10, or 12 eps)
                val baseSeed = ((cleanTitle.hashCode() + seasonNumber * 17) and 0x7FFFFFFF) % 3
                when (baseSeed) {
                    0 -> 8
                    1 -> 10
                    else -> 12
                }
            }
        }

        // Calculate dynamic, varied duration per episode
        val titleSeed = (cleanTitle.hashCode() and 0x7FFFFFFF)
        return (1..count).map { epNum ->
            val epSeed = ((titleSeed + seasonNumber * 73 + epNum * 19) and 0x7FFFFFFF)
            val durationStr = when {
                isAnime -> {
                    // Anime typically 23m-26m, with occasional special 45m-52m for ep 1
                    if (epNum == 1 && (cleanTitle.contains("frieren") || cleanTitle.contains("demon slayer") || cleanTitle.contains("oshi no ko"))) {
                        "48m"
                    } else {
                        val variation = (epSeed % 4) // 0, 1, 2, 3
                        "${23 + variation}m"
                    }
                }
                genres?.any { it.contains("Comedy", ignoreCase = true) } == true -> {
                    val variation = (epSeed % 6) // 0..5 -> 21m..26m
                    "${21 + variation}m"
                }
                else -> {
                    // Western Drama / Sci-Fi: 46m to 64m, first/last episode usually longer
                    if (epNum == 1 || epNum == count) {
                        val variation = (epSeed % 8) // 0..7 -> 58m..65m
                        "${58 + variation}m"
                    } else {
                        val variation = (epSeed % 14) // 0..13 -> 46m..59m
                        "${46 + variation}m"
                    }
                }
            }

            TvEpisodeInfo(
                episodeNumber = epNum,
                seasonNumber = seasonNumber,
                title = "Episode $epNum",
                duration = durationStr
            )
        }
    }

    /**
     * Maps available streams to user-friendly sequential server names:
     * Server 1, Server 2, Server 3, Server 4, Server 5, Server 6
     * Dynamically incorporates season and episode for TV Series.
     */
        fun getAvailableServers(season: Int = 1, episode: Int = 1): Map<String, String> {
        val rawMap = linkedMapOf<String, String>()

        // Keep the first four servers stable across movies and TV episodes.
        val canonicalKeys = listOf(
            "VidLink",
            "VidNest",
            "VidFast",
            "ZxcPrime",
            "Mapple",
            "Videm",
            "VidSrcTo",
            "VidSrcSh",
            "AutoEmbed",
            "TwoEmbed",
            "VidEasy",
            "VidCore",
            "VidGod",
            "VidSrcEmbed"
        )

        val idVal = idString
        if (idVal.isNotBlank()) {
            val mediaType = if (isTv) "tv" else "movie"
            val tvSuffix = if (isTv) "/$season/$episode" else ""
            
            val zxcPrimeUrl = if (isTv) {
                "https://player.zxcprime.xyz/player/tv/$idVal/$season/$episode"
            } else {
                "https://player.zxcprime.xyz/player/movie/$idVal?dubLang=id"
            }
            
            val mappleUrl = if (isTv) {
                "https://mapple.fun/watch/tv/$idVal-$season-$episode"
            } else {
                "https://mapple.fun/watch/movie/$idVal"
            }

            val videmUrl = if (isTv) {
                "https://videm.xyz/embed/tv/$idVal/$season/$episode?autoplay=true"
            } else {
                "https://videm.xyz/embed/movie/$idVal?autoplay=true"
            }

                        val vidSrcToUrl = if (isTv) {
                "https://vidsrc.to/embed/tv/$idVal/$season/$episode"
            } else {
                "https://vidsrc.to/embed/movie/$idVal"
            }

            val vidSrcShUrl = if (isTv) {
                "https://vidsrc.sh/embed/tv/$idVal/$season/$episode"
            } else {
                "https://vidsrc.sh/embed/movie/$idVal"
            }


            val fallbacks = mapOf(
                "VidLink" to "https://vidlink.pro/$mediaType/$idVal$tvSuffix",
                "VidNest" to "https://vidnest.fun/$mediaType/$idVal$tvSuffix",
                "VidFast" to "https://vidfast.vc/$mediaType/$idVal$tvSuffix",
                "ZxcPrime" to zxcPrimeUrl,
                "Mapple" to mappleUrl,
                "Videm" to videmUrl,
                "VidSrcTo" to vidSrcToUrl,
                "VidSrcSh" to vidSrcShUrl,
                "AutoEmbed" to "https://autoembed.cc/embed/$mediaType/$idVal$tvSuffix",
                "TwoEmbed" to "https://www.2embed.cc/embed/$mediaType/$idVal$tvSuffix",
                "VidEasy" to "https://player.videasy.net/$mediaType/$idVal$tvSuffix",
                "VidCore" to "https://vidcore.net/$mediaType/$idVal$tvSuffix?autoPlay=true",
                "VidGod" to "https://vidgod.net/$mediaType/$idVal$tvSuffix",
                "VidSrcEmbed" to "https://vidsrc-embed.ru/embed/$mediaType/$idVal$tvSuffix"
            )

            for ((key, fallbackUrl) in fallbacks) {
                rawMap[key] = fallbackUrl
            }
        }

        // Now transform the keys into "Server 1", "Server 2", "Server 3", etc.
        val orderedUrls = mutableListOf<String>()
        for (key in canonicalKeys) {
            val url = rawMap[key]
            if (url != null && !orderedUrls.contains(url)) {
                orderedUrls.add(url)
            }
        }
        for ((_, url) in rawMap) {
            if (!orderedUrls.contains(url)) {
                orderedUrls.add(url)
            }
        }

        if (orderedUrls.size >= 6) {
            orderedUrls[5] = "about:blank"
        }

        val numberedServers = linkedMapOf<String, String>()
        orderedUrls.forEachIndexed { index, url ->
            val serverName = "Server ${index + 1}"
            numberedServers[serverName] = url
        }

        return numberedServers
    }
}

data class ContinueWatchingItem(
    @SerializedName("movie") val movie: MovieItem,
    @SerializedName("positionSec") val positionSec: Float = 0f,
    @SerializedName("durationSec") val durationSec: Float = 0f,
    @SerializedName("lastUpdatedMillis") val lastUpdatedMillis: Long = System.currentTimeMillis(),
    @SerializedName("seasonNumber") val seasonNumber: Int = 1,
    @SerializedName("episodeNumber") val episodeNumber: Int = 1,
    @SerializedName("serverName") val serverName: String? = "Server 1"
) {
    val resumeSeasonNumber: Int
        get() = seasonNumber.coerceAtLeast(1)

    val resumeEpisodeNumber: Int
        get() = episodeNumber.coerceAtLeast(1)

    val resumeServerName: String
        get() = serverName?.takeIf { it.isNotBlank() } ?: "Server 1"

    val progressFraction: Float
        get() = if (durationSec > 0f) (positionSec / durationSec).coerceIn(0f, 1f) else 0f

    val progressPercent: Int
        get() = (progressFraction * 100).toInt()

    val formattedPosition: String
        get() {
            val totalSec = positionSec.toLong().coerceAtLeast(0L)
            val h = totalSec / 3600
            val m = (totalSec % 3600) / 60
            val s = totalSec % 60
            return if (h > 0) {
                String.format("%02d:%02d:%02d", h, m, s)
            } else {
                String.format("%02d:%02d", m, s)
            }
        }

    val formattedDuration: String
        get() {
            val totalSec = durationSec.toLong().coerceAtLeast(0L)
            val h = totalSec / 3600
            val m = (totalSec % 3600) / 60
            val s = totalSec % 60
            return if (h > 0) {
                String.format("%02d:%02d:%02d", h, m, s)
            } else {
                String.format("%02d:%02d", m, s)
            }
        }

    val formattedLabel: String
        get() = if (durationSec > 0f) {
            "$formattedPosition / $formattedDuration"
        } else {
            "Menit $formattedPosition"
        }

    val isCompleted: Boolean
        get() = (durationSec > 30f && (positionSec / durationSec) >= 0.90f) ||
                (durationSec > 0f && (durationSec - positionSec) <= 30f)
}

