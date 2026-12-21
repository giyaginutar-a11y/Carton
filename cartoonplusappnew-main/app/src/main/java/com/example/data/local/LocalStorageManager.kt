package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import com.example.data.model.Cinema3DQuality
import com.example.data.model.ContinueWatchingItem
import com.example.data.model.MovieItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream

data class UserProfile(
    val name: String = "Cartoon Fan",
    val avatarType: String = "fox", // "fox", "boy", "girl", "custom"
    val customAvatarPath: String? = null
)

internal fun normalizeUserAvatarType(avatarType: String): String {
    val cleanAvatarType = avatarType.trim()
    return when {
        cleanAvatarType.equals("boy", ignoreCase = true) -> "boy"
        cleanAvatarType.equals("girl", ignoreCase = true) -> "girl"
        cleanAvatarType.equals("custom", ignoreCase = true) -> "custom"
        else -> "fox"
    }
}

class LocalStorageManager(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("cartoon_plus_storage", Context.MODE_PRIVATE)
    private val gson = Gson()

    private val _historyFlow = MutableStateFlow<List<MovieItem>>(loadHistory())
    val historyFlow: StateFlow<List<MovieItem>> = _historyFlow.asStateFlow()

    private val _continueWatchingFlow = MutableStateFlow<List<ContinueWatchingItem>>(loadContinueWatching())
    val continueWatchingFlow: StateFlow<List<ContinueWatchingItem>> = _continueWatchingFlow.asStateFlow()

    private val _favoritesFlow = MutableStateFlow<List<MovieItem>>(loadFavorites())
    val favoritesFlow: StateFlow<List<MovieItem>> = _favoritesFlow.asStateFlow()

    private val _userProfileFlow = MutableStateFlow(loadProfile())
    val userProfileFlow: StateFlow<UserProfile> = _userProfileFlow.asStateFlow()

    private val _isOnboardingCompletedFlow = MutableStateFlow(isOnboardingCompleted())
    val isOnboardingCompletedFlow: StateFlow<Boolean> = _isOnboardingCompletedFlow.asStateFlow()

    fun isOnboardingCompleted(): Boolean {
        return prefs.getBoolean("onboarding_completed", false)
    }

    fun setOnboardingCompleted(completed: Boolean = true) {
        prefs.edit().putBoolean("onboarding_completed", completed).apply()
        _isOnboardingCompletedFlow.value = completed
    }

    fun getCinema3DQuality(): Cinema3DQuality =
        Cinema3DQuality.fromStorage(prefs.getString("cinema_3d_quality", null))

    fun saveCinema3DQuality(quality: Cinema3DQuality) {
        prefs.edit().putString("cinema_3d_quality", quality.storageKey).apply()
    }

    private fun loadProfile(): UserProfile {
        val name = prefs.getString("user_name", "Cartoon Fan") ?: "Cartoon Fan"
        val avatar = normalizeUserAvatarType(prefs.getString("user_avatar", "fox") ?: "fox")
        val customPath = prefs.getString("custom_avatar_path", null)
        // Verify custom path exists if set
        val validCustomPath = if (customPath != null && File(customPath).exists()) customPath else null
        return UserProfile(name = name, avatarType = avatar, customAvatarPath = validCustomPath)
    }

    fun saveProfile(name: String, avatarType: String, customPath: String? = null) {
        val cleanName = name.trim().ifEmpty { "Cartoon Fan" }
        val cleanAvatarType = normalizeUserAvatarType(avatarType)
        val editor = prefs.edit()
            .putString("user_name", cleanName)
            .putString("user_avatar", cleanAvatarType)

        if (customPath != null) {
            editor.putString("custom_avatar_path", customPath)
        }
        editor.apply()

        _userProfileFlow.value = UserProfile(
            name = cleanName,
            avatarType = cleanAvatarType,
            customAvatarPath = customPath ?: _userProfileFlow.value.customAvatarPath
        )
    }

    /**
     * Copies selected image Uri from Photo Picker / Gallery into app internal files
     * so it never expires and requires zero runtime storage permissions.
     */
    fun saveCustomAvatarFromUri(uri: Uri): String? {
        return try {
            val destinationFile = File(context.filesDir, "custom_profile_avatar.jpg")
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(destinationFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            val absolutePath = destinationFile.absolutePath
            saveProfile(
                name = _userProfileFlow.value.name,
                avatarType = "custom",
                customPath = absolutePath
            )
            absolutePath
        } catch (_: Exception) {
            null
        }
    }

    private fun loadHistory(): List<MovieItem> {
        val json = prefs.getString("watch_history_json", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<MovieItem>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun loadContinueWatching(): List<ContinueWatchingItem> {
        val json = prefs.getString("continue_watching_json", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<ContinueWatchingItem>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveContinueWatching(
        movie: MovieItem,
        positionSec: Float,
        durationSec: Float,
        serverName: String = "Server 1",
        seasonNumber: Int = 1,
        episodeNumber: Int = 1
    ) {
        // Only save meaningful progress (> 3 seconds)
        if (positionSec < 3f) return

        val current = loadContinueWatching().toMutableList()
        // Remove previous entry for this movie if exists
        current.removeAll { 
            it.movie.idString == movie.idString || 
            (it.movie.displayTitle == movie.displayTitle && it.movie.idString.isEmpty()) 
        }

        val newItem = ContinueWatchingItem(
            movie = movie,
            positionSec = positionSec,
            durationSec = durationSec,
            lastUpdatedMillis = System.currentTimeMillis(),
            seasonNumber = seasonNumber.coerceAtLeast(1),
            episodeNumber = episodeNumber.coerceAtLeast(1),
            serverName = serverName
        )
        current.add(0, newItem)

        val trimmed = current.take(15)
        prefs.edit().putString("continue_watching_json", gson.toJson(trimmed)).apply()
        _continueWatchingFlow.value = trimmed
    }

    fun updateContinueWatchingContext(
        movie: MovieItem,
        serverName: String,
        seasonNumber: Int,
        episodeNumber: Int
    ) {
        val current = loadContinueWatching().toMutableList()
        val index = current.indexOfFirst {
            it.movie.idString == movie.idString ||
                (it.movie.displayTitle == movie.displayTitle && movie.idString.isEmpty())
        }
        val previous = current.getOrNull(index)
        val episodeChanged = previous != null && (
            previous.seasonNumber.coerceAtLeast(1) != seasonNumber.coerceAtLeast(1) ||
                previous.episodeNumber.coerceAtLeast(1) != episodeNumber.coerceAtLeast(1)
            )
        val updated = (previous ?: ContinueWatchingItem(movie = movie)).copy(
            positionSec = if (episodeChanged) 0f else previous?.positionSec ?: 0f,
            durationSec = if (episodeChanged) 0f else previous?.durationSec ?: 0f,
            seasonNumber = seasonNumber.coerceAtLeast(1),
            episodeNumber = episodeNumber.coerceAtLeast(1),
            serverName = serverName,
            lastUpdatedMillis = System.currentTimeMillis()
        )
        if (index < 0) current.add(0, updated) else current[index] = updated
        val sorted = current.sortedByDescending { it.lastUpdatedMillis }
        prefs.edit().putString("continue_watching_json", gson.toJson(sorted)).apply()
        _continueWatchingFlow.value = sorted
    }

    fun removeContinueWatching(movie: MovieItem) {
        val current = loadContinueWatching().toMutableList()
        current.removeAll { 
            it.movie.idString == movie.idString || 
            (it.movie.displayTitle == movie.displayTitle && it.movie.idString.isEmpty()) 
        }
        prefs.edit().putString("continue_watching_json", gson.toJson(current)).apply()
        _continueWatchingFlow.value = current
    }

    fun clearContinueWatching() {
        prefs.edit().remove("continue_watching_json").apply()
        _continueWatchingFlow.value = emptyList()
    }

    fun addToHistory(movie: MovieItem) {
        val current = loadHistory().toMutableList()
        current.removeAll { it.idString == movie.idString || (it.displayTitle == movie.displayTitle && it.idString.isEmpty()) }
        current.add(0, movie)
        val trimmed = current.take(50)
        prefs.edit().putString("watch_history_json", gson.toJson(trimmed)).apply()
        _historyFlow.value = trimmed
    }

    fun removeFromHistory(movie: MovieItem) {
        val current = loadHistory().toMutableList()
        current.removeAll { it.idString == movie.idString || (it.displayTitle == movie.displayTitle && it.idString.isEmpty()) }
        prefs.edit().putString("watch_history_json", gson.toJson(current)).apply()
        _historyFlow.value = current
    }

    fun clearHistory() {
        prefs.edit().remove("watch_history_json").apply()
        _historyFlow.value = emptyList()
    }

    private fun loadFavorites(): List<MovieItem> {
        val json = prefs.getString("favorites_json", null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<MovieItem>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun toggleFavorite(movie: MovieItem): Boolean {
        val current = loadFavorites().toMutableList()
        val exists = current.any { it.idString == movie.idString || (it.displayTitle == movie.displayTitle && it.idString.isEmpty()) }
        val isNowFavorite = if (exists) {
            current.removeAll { it.idString == movie.idString || (it.displayTitle == movie.displayTitle && it.idString.isEmpty()) }
            false
        } else {
            current.add(0, movie)
            true
        }
        prefs.edit().putString("favorites_json", gson.toJson(current)).apply()
        _favoritesFlow.value = current
        return isNowFavorite
    }

    fun isFavorite(movie: MovieItem): Boolean {
        val current = _favoritesFlow.value
        return current.any { it.idString == movie.idString || (it.displayTitle == movie.displayTitle && it.idString.isEmpty()) }
    }
}
