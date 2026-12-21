package com.example.data.api

import android.content.Context
import com.example.data.model.TmdbFindResultDto
import com.example.data.model.TmdbMovieCollectionDto
import com.example.data.model.TmdbMovieDetailDto
import com.example.data.model.TmdbMovieDto
import com.example.data.model.TmdbPaginatedResponse
import com.example.data.model.TmdbTvDetailDto
import com.example.data.model.TmdbTvSeasonDetailDto
import okhttp3.Cache
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.File
import java.util.concurrent.TimeUnit

interface ApiService {

    @GET("trending/movie/day")
    suspend fun getTrendingMovies(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPaginatedResponse<TmdbMovieDto>

    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPaginatedResponse<TmdbMovieDto>

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPaginatedResponse<TmdbMovieDto>

    @GET("movie/now_playing")
    suspend fun getNowPlayingMovies(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPaginatedResponse<TmdbMovieDto>

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPaginatedResponse<TmdbMovieDto>

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("with_genres") withGenres: String? = null,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") page: Int = 1,
        @Query("language") language: String = "en-US"
    ): TmdbPaginatedResponse<TmdbMovieDto>

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("language") language: String = "id-ID"
    ): TmdbPaginatedResponse<TmdbMovieDto>

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("language") language: String = "id-ID"
    ): TmdbPaginatedResponse<TmdbMovieDto>

    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: String,
        @Query("append_to_response") appendToResponse: String = "credits,similar,release_dates,videos",
        @Query("language") language: String = "id-ID"
    ): TmdbMovieDetailDto

    @GET("collection/{collection_id}")
    suspend fun getMovieCollection(
        @Path("collection_id") collectionId: Long,
        @Query("language") language: String = "id-ID"
    ): TmdbMovieCollectionDto

    @GET("tv/{series_id}")
    suspend fun getTvDetail(
        @Path("series_id") seriesId: String,
        @Query("append_to_response") appendToResponse: String = "credits,similar,content_ratings,videos",
        @Query("language") language: String = "id-ID"
    ): TmdbTvDetailDto

    @GET("tv/{series_id}/season/{season_number}")
    suspend fun getTvSeasonDetail(
        @Path("series_id") seriesId: String,
        @Path("season_number") seasonNumber: Int,
        @Query("language") language: String = "id-ID"
    ): TmdbTvSeasonDetailDto

    @GET("find/{external_id}")
    suspend fun findByExternalId(
        @Path("external_id") externalId: String,
        @Query("external_source") externalSource: String = "imdb_id",
        @Query("language") language: String = "id-ID"
    ): TmdbFindResultDto

    companion object {
        const val BASE_URL = "https://api.themoviedb.org/3/"
        const val TMDB_API_TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiJjYjFjNWU0MTVkMjQ3NWE3MmQwNTc2NTEzZGQ4NWRkZCIsIm5iZiI6MTc4NzgzMzIwMS4zMjUsInN1YiI6IjZhOTAyYjcxNTZkZTZhNGQ0ODhhZGEyYyIsInNjb3BlcyI6WyJhcGlfcmVhZCJdLCJ2ZXJzaW9uIjoxfQ.IegilDqQOLbjAK6ikYCPiDL2CGL1XCKI2zbwgHILELM"

        fun create(context: Context? = null): ApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }

            val authInterceptor = Interceptor { chain ->
                val original = chain.request()
                val request = original.newBuilder()
                    .header("Authorization", "Bearer $TMDB_API_TOKEN")
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }

            val clientBuilder = OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(logging)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)

            if (context != null) {
                try {
                    val cacheDir = File(context.cacheDir, "http_cache")
                    val cacheSize = 50L * 1024 * 1024 // 50 MB
                    clientBuilder.cache(Cache(cacheDir, cacheSize))
                    clientBuilder.addInterceptor(OfflineCacheInterceptor(context))
                    clientBuilder.addNetworkInterceptor(ResponseCacheInterceptor())
                } catch (_: Exception) {
                    // Fallback if cache directory creation fails
                }
            }

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(clientBuilder.build())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}
