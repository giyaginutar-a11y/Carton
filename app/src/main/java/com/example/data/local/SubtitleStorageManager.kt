package com.example.data.local

import android.content.Context
import com.example.data.api.subsource.SubSourceSubtitle
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

data class SavedSubtitleMeta(
    val subtitleId: Long,
    val mediaKey: String,
    val releaseName: String,
    val language: String,
    val localFileName: String,
    val downloadedAt: Long = System.currentTimeMillis()
)

class SubtitleStorageManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("cartoon_subtitles_storage", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val subtitlesDir = File(context.filesDir, "subtitles").apply {
        if (!exists()) mkdirs()
    }

    private fun getFile(localFileName: String): File {
        return File(subtitlesDir, localFileName)
    }

    fun isDownloaded(subtitleId: Long): Boolean {
        val meta = getMeta(subtitleId) ?: return false
        val file = getFile(meta.localFileName)
        return file.exists() && file.length() > 0
    }

    fun getMeta(subtitleId: Long): SavedSubtitleMeta? {
        val json = prefs.getString("meta_$subtitleId", null) ?: return null
        return try {
            gson.fromJson(json, SavedSubtitleMeta::class.java)
        } catch (_: Exception) {
            null
        }
    }

    fun saveSubtitle(
        subtitleId: Long,
        mediaKey: String,
        releaseName: String,
        language: String,
        content: String
    ): Boolean {
        return try {
            val fileName = "${mediaKey}_${subtitleId}.srt"
            val file = getFile(fileName)
            file.writeText(content, Charsets.UTF_8)

            val meta = SavedSubtitleMeta(
                subtitleId = subtitleId,
                mediaKey = mediaKey,
                releaseName = releaseName,
                language = language,
                localFileName = fileName
            )
            prefs.edit()
                .putString("meta_$subtitleId", gson.toJson(meta))
                .putString("active_sub_$mediaKey", subtitleId.toString())
                .apply()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun loadSubtitleContent(subtitleId: Long): String? {
        val meta = getMeta(subtitleId) ?: return null
        val file = getFile(meta.localFileName)
        return if (file.exists()) {
            try {
                file.readText(Charsets.UTF_8)
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }

    fun getActiveSubtitleMeta(mediaKey: String): SavedSubtitleMeta? {
        val activeIdStr = prefs.getString("active_sub_$mediaKey", null) ?: return null
        val id = activeIdStr.toLongOrNull() ?: return null
        return getMeta(id)
    }

    fun setActiveSubtitle(mediaKey: String, subtitleId: Long) {
        prefs.edit().putString("active_sub_$mediaKey", subtitleId.toString()).apply()
    }

    fun clearActiveSubtitle(mediaKey: String) {
        prefs.edit().remove("active_sub_$mediaKey").apply()
    }

    fun getDownloadedSubtitlesForMedia(mediaKey: String): List<SavedSubtitleMeta> {
        val allKeys = prefs.all.keys
        val list = mutableListOf<SavedSubtitleMeta>()
        for (key in allKeys) {
            if (key.startsWith("meta_")) {
                val json = prefs.getString(key, null) ?: continue
                try {
                    val meta = gson.fromJson(json, SavedSubtitleMeta::class.java)
                    if (meta.mediaKey == mediaKey) {
                        val file = getFile(meta.localFileName)
                        if (file.exists() && file.length() > 0) {
                            list.add(meta)
                        }
                    }
                } catch (_: Exception) {}
            }
        }
        return list.sortedByDescending { it.downloadedAt }
    }

    fun deleteSubtitle(subtitleId: Long, mediaKey: String? = null) {
        val meta = getMeta(subtitleId)
        val targetMediaKey = mediaKey ?: meta?.mediaKey
        if (meta != null) {
            try {
                getFile(meta.localFileName).delete()
            } catch (_: Exception) {}
        }
        val editor = prefs.edit().remove("meta_$subtitleId")
        if (targetMediaKey != null && prefs.getString("active_sub_$targetMediaKey", null) == subtitleId.toString()) {
            editor.remove("active_sub_$targetMediaKey")
        }
        editor.apply()
    }

    fun getCachedSubSourceList(mediaKey: String): List<SubSourceSubtitle>? {
        val json = prefs.getString("subsource_list_$mediaKey", null) ?: return null
        return try {
            val type = object : TypeToken<List<SubSourceSubtitle>>() {}.type
            gson.fromJson(json, type)
        } catch (_: Exception) {
            null
        }
    }

    fun saveSubSourceList(mediaKey: String, list: List<SubSourceSubtitle>) {
        try {
            prefs.edit().putString("subsource_list_$mediaKey", gson.toJson(list)).apply()
        } catch (_: Exception) {}
    }
}
