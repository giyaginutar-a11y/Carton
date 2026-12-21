package com.example.data.repository

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class Server6Repository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun getEmbedUrl(tmdbId: String, isTv: Boolean, season: Int, episode: Int): String? =
        suspendCancellableCoroutine { continuation ->
            firestore.collection("server6").document(tmdbId).get()
                .addOnSuccessListener { document ->
                    val url = if (isTv) {
                        val seasons = document.get("seasons") as? Map<*, *>
                        val episodes = seasons?.get(season.toString()) as? Map<*, *>
                        episodes?.get(episode.toString()) as? String
                    } else {
                        document.getString("movieUrl")
                    }
                    if (continuation.isActive) {
                        continuation.resume(url?.trim()?.takeIf {
                            it.startsWith("https://") || it.startsWith("http://")
                        }?.let(::unwrapGoodstreamWrapper))
                    }
                }
                .addOnFailureListener { error ->
                    if (continuation.isActive) continuation.resumeWithException(error)
                }
        }

    private fun unwrapGoodstreamWrapper(url: String): String {
        val wrapper = Uri.parse(url)
        if (!wrapper.host.equals("goodstream.cinevids.xyz", ignoreCase = true)) return url

        val directUrl = wrapper.getQueryParameter("url") ?: return url
        val directUri = Uri.parse(directUrl)
        return directUrl.takeIf {
            directUri.scheme.equals("https", ignoreCase = true) &&
                directUri.host.equals("goodstream.cc", ignoreCase = true)
        } ?: url
    }
}