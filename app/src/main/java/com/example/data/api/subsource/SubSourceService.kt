package com.example.data.api.subsource

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.zip.GZIPInputStream
import java.util.zip.ZipInputStream

data class SubSourceMovieResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("data") val data: List<SubSourceMovie>? = emptyList()
)

data class SubSourceMovieDetailResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("data") val data: SubSourceMovie? = null
)

data class SubSourceMovie(
    @SerializedName("movieId") val movieId: Long,
    @SerializedName("title") val title: String,
    @SerializedName("alternateTitle") val alternateTitle: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("releaseYear") val releaseYear: Int? = null,
    @SerializedName("imdbId") val imdbId: String? = null,
    @SerializedName("tmdbId") val tmdbId: String? = null,
    @SerializedName("season") val season: Int? = null,
    @SerializedName("subtitleCount") val subtitleCount: Int? = 0
)

data class SubSourceSubtitlesResponse(
    @SerializedName("success") val success: Boolean? = null,
    @SerializedName("data") val data: List<SubSourceSubtitle>? = emptyList()
)

data class SubSourceSubtitle(
    @SerializedName("subtitleId") val subtitleId: Long,
    @SerializedName("movieId") val movieId: Long,
    @SerializedName("language") val language: String,
    @SerializedName("releaseInfo") val releaseInfo: List<String>? = emptyList(),
    @SerializedName("commentary") val commentary: String? = null,
    @SerializedName("downloads") val downloads: Int? = 0,
    @SerializedName("rating") val rating: SubSourceRating? = null,
    @SerializedName("preview") val preview: String? = null,
    @SerializedName("hearingImpaired") val hearingImpaired: Boolean? = false
) {
    val displayReleaseName: String
        get() = releaseInfo?.firstOrNull()?.takeIf { it.isNotBlank() } ?: "Subtitle #$subtitleId"

    fun isIndonesian(): Boolean {
        val lang = language.trim().lowercase(Locale.ROOT)
        return lang == "indonesian" ||
            lang == "indonesia" ||
            lang == "id" ||
            lang == "in" ||
            lang.contains("indones")
    }

    fun matchesEpisode(episode: Int, season: Int? = null): Boolean {
        if (episode <= 0) return true

        val ep2 = episode.toString().padStart(2, '0')
        val ep1 = episode.toString()

        val searchPool = buildList {
            releaseInfo?.let { addAll(it) }
            commentary?.let { add(it) }
            preview?.let { add(it) }
        }.joinToString(" ").lowercase(Locale.ROOT)

        if (searchPool.isBlank()) return false

        if (season != null && season > 0) {
            val explicitSeasonEpisodes = Regex(
                """\bs(?:eason\s*)?0*(\d+)\s*[-_. ]*e(?:p(?:isode)?)?\s*0*(\d+)\b|\b(\d+)x0*(\d+)\b""",
                RegexOption.IGNORE_CASE
            ).findAll(searchPool).mapNotNull { match ->
                val matchedSeason = (match.groups[1]?.value ?: match.groups[3]?.value)?.toIntOrNull()
                val matchedEpisode = (match.groups[2]?.value ?: match.groups[4]?.value)?.toIntOrNull()
                if (matchedSeason != null && matchedEpisode != null) matchedSeason to matchedEpisode else null
            }.toList()
            if (explicitSeasonEpisodes.isNotEmpty()) {
                return explicitSeasonEpisodes.any { it.first == season && it.second == episode }
            }
        }

        val patterns = buildList {
            if (season != null && season > 0) {
                val s1 = season.toString()
                add(Regex("""\bs0?$s1\s*[-_.]?\s*e0?$ep1\b""", RegexOption.IGNORE_CASE))
                add(Regex("""\b${s1}x0?$ep1\b""", RegexOption.IGNORE_CASE))
            } else {
                add(Regex("""\bs\d{1,2}\s*[-_.]?\s*e(?:p|pisode)?\s*0?$ep1\b""", RegexOption.IGNORE_CASE))
                add(Regex("""\b\d{1,2}x0?$ep1\b""", RegexOption.IGNORE_CASE))
            }
            add(Regex("""\b(?:e|ep|eps|episode)\s*0?$ep1\b""", RegexOption.IGNORE_CASE))
            add(Regex("""(?:^|[\s._\-\[\(])0?$ep2(?:[\s._\-\]\)]|$)"""))
            if (ep1 != ep2) {
                add(Regex("""(?:^|[\s._\-\[\(])0?$ep1(?:[\s._\-\]\)]|$)"""))
            }
        }

        return patterns.any { it.containsMatchIn(searchPool) }
    }
}

data class SubSourceRating(
    @SerializedName("good") val good: Int? = 0,
    @SerializedName("bad") val bad: Int? = 0,
    @SerializedName("total") val total: Int? = 0
)

interface SubSourceService {

    @GET("movies/search")
    suspend fun searchMoviesByText(
        @Query("q") query: String,
        @Query("searchType") searchType: String = "text",
        @Header("X-API-Key") apiKey: String = API_KEY
    ): SubSourceMovieResponse

    @GET("movies/search")
    suspend fun searchMoviesByImdb(
        @Query("imdb") imdbId: String,
        @Query("searchType") searchType: String = "imdb",
        @Header("X-API-Key") apiKey: String = API_KEY
    ): SubSourceMovieResponse

    @GET("movies/{id}")
    suspend fun getMovieById(
        @Path("id") movieId: Long,
        @Header("X-API-Key") apiKey: String = API_KEY
    ): SubSourceMovieDetailResponse

    @GET("subtitles")
    suspend fun getSubtitles(
        @Query("movieId") movieId: Long,
        @Query("language") language: String? = null,
        @Header("X-API-Key") apiKey: String = API_KEY
    ): SubSourceSubtitlesResponse

    @Streaming
    @GET("subtitles/{id}/download")
    suspend fun downloadSubtitle(
        @Path("id") subtitleId: Long,
        @Header("X-API-Key") apiKey: String = API_KEY
    ): ResponseBody

    companion object {
        const val BASE_URL = "https://api.subsource.net/api/v1/"
        // Pindahkan ke BuildConfig / local.properties sebelum rilis atau publish kode
        const val API_KEY = "sk_493a4a3a4ad507d668b4e07283739ba7fa45f1a162796735440e6c8e54f292a3"

        fun create(): SubSourceService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(25, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(SubSourceService::class.java)
        }

        suspend fun getIndonesianSubtitles(
            service: SubSourceService,
            movieId: Long,
            season: Int? = null,
            episode: Int? = null,
            fallbackToAllIndonesian: Boolean = true,
            apiKey: String = API_KEY
        ): List<SubSourceSubtitle> {
            val response = service.getSubtitles(
                movieId = movieId,
                language = null,
                apiKey = apiKey
            )
            val indonesianSubs = response.data.orEmpty().filter { it.isIndonesian() }

            if (episode == null || episode <= 0) {
                return indonesianSubs
            }

            val matched = indonesianSubs.filter { it.matchesEpisode(episode = episode, season = season) }
            return if (matched.isNotEmpty() || !fallbackToAllIndonesian) {
                matched
            } else {
                indonesianSubs
            }
        }

        fun extractSubtitleContent(inputStream: InputStream): String {
            val responseBytes = inputStream.use { it.readBytes() }
            if (responseBytes.isEmpty()) return ""

            val expandedBytes = if (isGzip(responseBytes)) {
                GZIPInputStream(ByteArrayInputStream(responseBytes)).use { it.readBytes() }
            } else {
                responseBytes
            }

            val subtitleBytes = if (isZip(expandedBytes)) {
                extractSubtitleFromZip(expandedBytes)
            } else {
                expandedBytes
            }

            return decodeSubtitleText(subtitleBytes).removePrefix("\uFEFF")
        }

        private fun extractSubtitleFromZip(bytes: ByteArray): ByteArray {
            ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val name = entry.name.lowercase(Locale.ROOT)
                    if (!entry.isDirectory && (name.endsWith(".srt") || name.endsWith(".vtt") ||
                            name.endsWith(".ass") || name.endsWith(".ssa") || name.endsWith(".txt"))) {
                        return zip.readBytes()
                    }
                    entry = zip.nextEntry
                }
            }
            return ByteArray(0)
        }

        private fun isZip(bytes: ByteArray): Boolean =
            bytes.size >= 4 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4b.toByte()

        private fun isGzip(bytes: ByteArray): Boolean =
            bytes.size >= 2 && bytes[0] == 0x1f.toByte() && bytes[1] == 0x8b.toByte()

        private fun decodeSubtitleText(bytes: ByteArray): String {
            if (bytes.isEmpty()) return ""

            val charsets = when {
                bytes.size >= 2 && bytes[0] == 0xff.toByte() && bytes[1] == 0xfe.toByte() ->
                    listOf(Charsets.UTF_16LE)
                bytes.size >= 2 && bytes[0] == 0xfe.toByte() && bytes[1] == 0xff.toByte() ->
                    listOf(Charsets.UTF_16BE)
                else -> listOf(Charsets.UTF_8, Charset.forName("windows-1252"), Charsets.ISO_8859_1)
            }

            for (charset in charsets) {
                try {
                    return charset.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(bytes))
                        .toString()
                } catch (_: Exception) {
                    continue
                }
            }

            return Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE)
                .decode(ByteBuffer.wrap(bytes))
                .toString()
        }
    }
}
