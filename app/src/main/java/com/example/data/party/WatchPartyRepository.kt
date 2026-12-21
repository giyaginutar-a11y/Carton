package com.example.data.party

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.data.model.MovieItem
import com.example.data.model.TvSeasonInfo
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val MAX_AVATAR_BYTES = 180_000
val WATCH_PARTY_REACTIONS = listOf("❤️", "😂", "👍", "😮")

 data class PartyMovie(
    val id: String,
    val title: String,
    val type: String,
    val posterUrl: String,
    val backdropUrl: String,
    val year: String,
    val totalSeasons: Int = 1,
    val seasonsList: List<TvSeasonInfo> = emptyList()
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "title" to title,
        "type" to type,
        "posterUrl" to posterUrl,
        "backdropUrl" to backdropUrl,
        "year" to year,
        "totalSeasons" to totalSeasons,
        "seasonsList" to seasonsList.map { season ->
            mapOf(
                "seasonNumber" to season.seasonNumber,
                "name" to season.name,
                "episodeCount" to season.episodeCount
            )
        }
    )

    fun toMovieItem(): MovieItem = MovieItem(
        id = id,
        title = title,
        type = type,
        posterUrl = posterUrl,
        backdropUrl = backdropUrl,
        year = year,
        totalSeasons = totalSeasons.takeIf { totalSeasons > 0 },
        seasonsList = seasonsList.takeIf { it.isNotEmpty() }
    )

    companion object {
        fun from(movie: MovieItem): PartyMovie {
            val explicitTv = movie.type.equals("tv", ignoreCase = true) || movie.type.equals("series", ignoreCase = true)
            val resolvedType = when {
                explicitTv -> "tv"
                movie.type.equals("movie", ignoreCase = true) -> "movie"
                movie.getTotalSeasons() > 1 -> "tv"
                else -> "movie"
            }
            return PartyMovie(
                id = movie.idString,
                title = movie.displayTitle,
                type = resolvedType,
                posterUrl = movie.posterUrl.orEmpty(),
                backdropUrl = movie.backdropUrl.orEmpty(),
                year = movie.displayYear,
                totalSeasons = movie.getTotalSeasons().coerceAtLeast(1),
                seasonsList = movie.seasonsList.orEmpty()
            )
        }

        fun fromMap(raw: Any?): PartyMovie? {
            val map = raw as? Map<*, *> ?: return null
            val totalSeasons = (map["totalSeasons"] as? Number)?.toInt() ?: 1
            val seasonsList = (map["seasonsList"] as? List<*>)
                ?.mapNotNull { item ->
                    val seasonMap = item as? Map<*, *> ?: return@mapNotNull null
                    val seasonNumber = (seasonMap["seasonNumber"] as? Number)?.toInt() ?: return@mapNotNull null
                    TvSeasonInfo(
                        seasonNumber = seasonNumber,
                        name = seasonMap["name"]?.toString() ?: "Season $seasonNumber",
                        episodeCount = (seasonMap["episodeCount"] as? Number)?.toInt() ?: 0
                    )
                }
                .orEmpty()
            val rawType = map["type"]?.toString().orEmpty()
            val resolvedType = when {
                rawType.equals("tv", ignoreCase = true) || rawType.equals("series", ignoreCase = true) -> "tv"
                rawType.equals("movie", ignoreCase = true) -> "movie"
                totalSeasons > 1 -> "tv"
                else -> "movie"
            }
            return PartyMovie(
                id = map["id"]?.toString().orEmpty(),
                title = map["title"]?.toString().orEmpty(),
                type = resolvedType,
                posterUrl = map["posterUrl"]?.toString().orEmpty(),
                backdropUrl = map["backdropUrl"]?.toString().orEmpty(),
                year = map["year"]?.toString().orEmpty(),
                totalSeasons = totalSeasons.coerceAtLeast(1),
                seasonsList = seasonsList.ifEmpty { emptyList() }
            )
        }
    }
}

data class WatchPartyRoom(
    val id: String,
    val name: String,
    val visibility: String,
    val code: String,
    val createdAt: Long,
    val status: String,
    val hostUid: String,
    val hostName: String,
    val movie: PartyMovie,
    val playbackId: String = "",
    val playbackAction: String = "",
    val playbackPosition: Double = 0.0,
    val playbackBy: String = "",
    val currentSeason: Int = 1,
    val currentEpisode: Int = 1,
    val passwordSalt: String = "",
    val passwordHash: String = "",
    val maxParticipants: Int = 50,
    val participantCount: Int = 0,
    val hasParticipantCount: Boolean = true,
    val cinema3dEnabled: Boolean = false,
    val seatAssignments: Map<String, String> = emptyMap()
) {
    val isPrivate: Boolean get() = visibility == "private"
    val requiresPassword: Boolean get() = isPrivate && passwordHash.isNotBlank()
    val isHost: Boolean get() = hostUid.isNotBlank()

    companion object {
        fun fromSnapshot(snapshot: DocumentSnapshot): WatchPartyRoom? {
            val movie = PartyMovie.fromMap(snapshot.get("movie")) ?: return null
            return WatchPartyRoom(
                id = snapshot.id,
                name = snapshot.getString("name").orEmpty(),
                visibility = snapshot.getString("visibility") ?: "public",
                code = snapshot.getString("code")?.takeIf { it.isNotBlank() } ?: snapshot.id,
                createdAt = snapshot.getLong("createdAt") ?: 0L,
                status = snapshot.getString("status") ?: "waiting",
                hostUid = snapshot.getString("hostUid").orEmpty(),
                hostName = snapshot.getString("hostName").orEmpty(),
                movie = movie,
                playbackId = snapshot.getString("playbackId").orEmpty(),
                playbackAction = snapshot.getString("playbackAction").orEmpty(),
                playbackPosition = snapshot.getDouble("playbackPosition") ?: 0.0,
                playbackBy = snapshot.getString("playbackBy").orEmpty(),
                currentSeason = (snapshot.getLong("currentSeason") ?: 1L).toInt().coerceAtLeast(1),
                currentEpisode = (snapshot.getLong("currentEpisode") ?: 1L).toInt().coerceAtLeast(1),
                passwordSalt = snapshot.getString("passwordSalt").orEmpty(),
                passwordHash = snapshot.getString("passwordHash").orEmpty(),
                maxParticipants = (snapshot.getLong("maxParticipants") ?: 50L).toInt().coerceIn(2, 50),
                participantCount = (snapshot.getLong("participantCount") ?: 0L).toInt().coerceAtLeast(0),
                hasParticipantCount = snapshot.contains("participantCount"),
                cinema3dEnabled = snapshot.getBoolean("cinema3dEnabled") ?: false,
                seatAssignments = (snapshot.get("seatAssignments") as? Map<*, *>)
                    .orEmpty()
                    .mapNotNull { (uid, seat) ->
                        val seatId = uid as? String ?: return@mapNotNull null
                        val userId = seat as? String ?: return@mapNotNull null
                        userId to seatId
                    }
                    .toMap()
            )
        }
    }
}

data class WatchPartyParticipant(
    val id: String,
    val name: String,
    val isHost: Boolean,
    val avatarType: String = "fox",
    val avatarData: String = "",
    val voiceState: String = "offline",
    val seatId: String = ""
)
data class WatchPartyMessage(
    val id: String,
    val name: String,
    val text: String,
    val sentAt: Long,
    val senderId: String = "",
    val avatarType: String = "fox",
    val isSystem: Boolean = false,
    val replyToId: String = "",
    val replyToName: String = "",
    val replyToText: String = "",
    val reactions: Map<String, String> = emptyMap(),
    val isReactionNotification: Boolean = false
)

class WatchPartyRepository(context: Context) {
    private val appContext = context.applicationContext
    private val app: FirebaseApp = FirebaseApp.getApps(appContext).firstOrNull()
        ?: FirebaseApp.initializeApp(appContext)
        ?: error("Firebase belum dikonfigurasi untuk Android. Tambahkan app/google-services.json dari Firebase Console.")
    private val auth = FirebaseAuth.getInstance(app)
    private val firestore = FirebaseFirestore.getInstance(app)
    private val random = SecureRandom()
    private val codeAlphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    suspend fun ensureSignedIn(): String {
        auth.currentUser?.uid?.let { return it }
        return auth.signInAnonymously().awaitTask().user?.uid
            ?: error("Tidak dapat membuat sesi Firebase.")
    }

    suspend fun createRoom(
        movie: MovieItem,
        roomName: String,
        visibility: String,
        hostName: String,
        hostAvatarType: String,
        hostAvatarData: String,
        privatePassword: String,
        maxParticipants: Int = 50,
        cinema3dEnabled: Boolean = false
    ): WatchPartyRoom {
        require(maxParticipants in 2..50) { "Batas anggota room harus antara 2 dan 50." }
        require(visibility != "private" || privatePassword.length >= 6) {
            "Password room private minimal 6 karakter."
        }
        val uid = ensureSignedIn()
        val passwordSalt = if (visibility == "private") {
            ByteArray(16).also(random::nextBytes).let { Base64.encodeToString(it, Base64.NO_WRAP) }
        } else ""
        val passwordHash = if (visibility == "private") {
            withContext(Dispatchers.Default) { hashPrivatePassword(privatePassword, passwordSalt) }
        } else ""
        repeat(8) {
            val code = buildString { repeat(6) { append(codeAlphabet[random.nextInt(codeAlphabet.length)]) } }
            val roomRef = firestore.collection("watchPartyRooms").document(code)
            try {
                try {
                    firestore.runTransaction { transaction ->
                        val snapshot = transaction.get(roomRef)
                        check(!snapshot.exists()) { "ROOM_CODE_COLLISION" }
                        transaction.set(
                            roomRef,
                            mapOf(
                                "name" to roomName.trim(),
                                "visibility" to visibility,
                                "code" to code,
                                "createdAt" to System.currentTimeMillis(),
                                "status" to "waiting",
                                "hostUid" to uid,
                                "hostName" to hostName.trim(),
                                "movie" to PartyMovie.from(movie).toMap(),
                                "playbackId" to "",
                                "playbackAction" to "",
                                "playbackPosition" to 0.0,
                                "playbackBy" to "",
                                "currentSeason" to 1,
                                "currentEpisode" to 1,
                                "passwordSalt" to passwordSalt,
                                "passwordHash" to passwordHash,
                                "maxParticipants" to maxParticipants,
                                "participantCount" to 0,
                                "cinema3dEnabled" to cinema3dEnabled,
                                "seatAssignments" to emptyMap<String, String>()
                            )
                        )
                        Unit
                    }.awaitTask()
                } catch (error: Exception) {
                    if (error.message?.contains("ROOM_CODE_COLLISION") == true) throw error
                    throw IllegalStateException("Firestore menolak pembuatan dokumen room: ${error.localizedMessage}", error)
                }
                val joinedRoom = try {
                    joinRoom(code, hostName, hostAvatarType, hostAvatarData, privatePassword)
                } catch (error: Exception) {
                    runCatching { roomRef.delete().awaitTask() }
                    throw IllegalStateException("Room dibuat, tetapi join host ditolak: ${error.localizedMessage}", error)
                }
                return joinedRoom
            } catch (error: Exception) {
                if (error.message?.contains("ROOM_CODE_COLLISION") != true) throw error
            }
        }
        error("Kode room gagal dibuat. Coba lagi.")
    }

    suspend fun joinRoom(
        code: String,
        participantName: String,
        avatarType: String,
        avatarData: String,
        privatePassword: String = ""
    ): WatchPartyRoom {
        val uid = ensureSignedIn()
        val normalizedCode = code.trim().uppercase()
        val room = try {
            getRoom(normalizedCode)
        } catch (error: FirebaseFirestoreException) {
            throw IllegalStateException(
                "Firestore menolak membaca room sebelum host bergabung (${error.code}).",
                error
            )
        } ?: error("Room tidak ditemukan.")
        check(room.status != "closed") { "Room sudah ditutup." }
        check(!room.requiresPassword || withContext(Dispatchers.Default) {
            verifyPrivatePassword(privatePassword, room)
        }) {
            "Password room salah."
        }
        val roomRef = roomReference(room.id)
        val participantRef = roomRef.collection("participants").document(uid)
        val legacyParticipantCount = if (room.hasParticipantCount) null else {
            runCatching { roomRef.collection("participants").limit(50).get().awaitTask().size() }
                .getOrDefault(room.participantCount)
        }
        val participantCount = try {
            firestore.runTransaction { transaction ->
                val roomSnapshot = transaction.get(roomRef)
                val participantSnapshot = transaction.get(participantRef)
                check(roomSnapshot.exists() && roomSnapshot.getString("status") != "closed") {
                    "Room sudah ditutup."
                }
                val maxMembers = (roomSnapshot.getLong("maxParticipants") ?: 50L).toInt().coerceIn(2, 50)
                val memberCount = (roomSnapshot.getLong("participantCount")?.toInt() ?: legacyParticipantCount ?: 0)
                    .coerceAtLeast(0)
                val alreadyJoined = participantSnapshot.exists()
                if (!alreadyJoined) {
                    check(memberCount < maxMembers) { "Room penuh (maks. $maxMembers anggota)." }
                    transaction.update(roomRef, "participantCount", memberCount + 1)
                }
                transaction.set(
                    participantRef,
                    mapOf(
                        "name" to participantName.trim(),
                        "avatarType" to avatarType,
                        "avatarData" to avatarData,
                        "joinedAt" to System.currentTimeMillis(),
                        "voiceState" to "offline"
                    )
                )
                if (alreadyJoined) memberCount else memberCount + 1
            }.awaitTask()
        } catch (error: FirebaseFirestoreException) {
            throw IllegalStateException(
                "Firestore menolak transaksi participant dan participantCount saat host bergabung (${error.code}).",
                error
            )
        }
        if (room.cinema3dEnabled) {
            try {
                assignCinemaSeat(room.id)
            } catch (error: FirebaseFirestoreException) {
                throw IllegalStateException(
                    "Firestore menolak penetapan kursi 3D setelah host bergabung (${error.code}).",
                    error
                )
            }
        }
        return room.copy(participantCount = participantCount, hasParticipantCount = true)
    }

    suspend fun assignCinemaSeat(roomId: String, requestedSeatId: String? = null): String {
        require(requestedSeatId == null || requestedSeatId == "RANDOM" ||
            requestedSeatId.matches(Regex("[A-H](?:[1-9]|1[0-6])"))
        ) {
            "Kursi bioskop tidak valid."
        }
        val uid = ensureSignedIn()
        val roomRef = roomReference(roomId)
        val participantRef = roomRef.collection("participants").document(uid)
        return firestore.runTransaction { transaction ->
            val roomSnapshot = transaction.get(roomRef)
            val participantSnapshot = transaction.get(participantRef)
            check(roomSnapshot.exists() && participantSnapshot.exists()) {
                "Anda harus bergabung ke room sebelum memilih kursi."
            }
            check(roomSnapshot.getBoolean("cinema3dEnabled") == true) {
                "Room ini tidak menggunakan mode bioskop 3D."
            }
            val assignments = (roomSnapshot.get("seatAssignments") as? Map<*, *>)
                .orEmpty()
                .mapNotNull { (seatId, userId) ->
                    val key = seatId as? String ?: return@mapNotNull null
                    val value = userId as? String ?: return@mapNotNull null
                    key to value
                }
                .toMap()
                .toMutableMap()
            val currentSeat = assignments.entries.firstOrNull { it.value == uid }?.key
            val occupiedByOther = assignments.filterValues { it != uid }.keys
            val chosenSeat = when {
                requestedSeatId == null && currentSeat != null -> currentSeat
                requestedSeatId == "RANDOM" -> {
                    val available = ('A'..'H').flatMap { row ->
                        (1..16).map { column -> "$row$column" }
                    }.filterNot { it in occupiedByOther }
                    check(available.isNotEmpty()) { "Semua kursi bioskop sudah ditempati." }
                    val alternatives = available.filterNot { it == currentSeat }.ifEmpty { available }
                    alternatives[random.nextInt(alternatives.size)]
                }
                requestedSeatId != null -> {
                    check(requestedSeatId !in occupiedByOther) {
                        "Kursi $requestedSeatId sudah ditempati."
                    }
                    requestedSeatId
                }
                else -> {
                    val available = ('A'..'H').flatMap { row ->
                        (1..16).map { column -> "$row$column" }
                    }.filterNot { it in occupiedByOther }
                    check(available.isNotEmpty()) { "Semua kursi bioskop sudah ditempati." }
                    available[random.nextInt(available.size)]
                }
            }
            assignments.entries.removeAll { it.value == uid }
            assignments[chosenSeat] = uid
            transaction.update(roomRef, "seatAssignments", assignments)
            transaction.update(participantRef, "seatId", chosenSeat)
            chosenSeat
        }.awaitTask()
    }

    private fun verifyPrivatePassword(password: String, room: WatchPartyRoom): Boolean {
        if (password.length < 6 || room.passwordSalt.isBlank() || room.passwordHash.isBlank()) return false
        val actual = Base64.decode(hashPrivatePassword(password, room.passwordSalt), Base64.NO_WRAP)
        val expected = Base64.decode(room.passwordHash, Base64.NO_WRAP)
        return MessageDigest.isEqual(expected, actual)
    }

    private fun hashPrivatePassword(password: String, salt: String): String {
        val spec = PBEKeySpec(password.toCharArray(), Base64.decode(salt, Base64.NO_WRAP), 180_000, 256)
        return try {
            val hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
            Base64.encodeToString(hash, Base64.NO_WRAP)
        } finally {
            spec.clearPassword()
        }
    }

    suspend fun updateParticipantProfile(room: WatchPartyRoom, name: String, avatarType: String, avatarData: String) {
        val uid = ensureSignedIn()
        roomReference(room.id).collection("participants").document(uid).update(
            mapOf(
                "name" to name.trim(),
                "avatarType" to avatarType,
                "avatarData" to avatarData
            )
        ).awaitTask()
        if (room.hostUid == uid) {
            roomReference(room.id).update("hostName", name.trim()).awaitTask()
        }
    }

    suspend fun compressProfilePhoto(uri: Uri): String {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val boundsStream = appContext.contentResolver.openInputStream(uri)
            ?: error("Foto tidak dapat dibuka.")
        boundsStream.use { BitmapFactory.decodeStream(it, null, bounds) }
        check(bounds.outWidth > 0 && bounds.outHeight > 0) { "Format foto tidak didukung." }

        val longestSide = maxOf(bounds.outWidth, bounds.outHeight)
        var sampleSize = 1
        while (longestSide / sampleSize > 512) sampleSize *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = appContext.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: error("Foto tidak dapat dibaca.")
        val scale = minOf(1f, 256f / maxOf(decoded.width, decoded.height))
        val avatar = if (scale < 1f) {
            Bitmap.createScaledBitmap(decoded, (decoded.width * scale).toInt(), (decoded.height * scale).toInt(), true)
                .also { if (it !== decoded) decoded.recycle() }
        } else decoded

        val bytes = ByteArrayOutputStream().use { output ->
            var quality = 72
            do {
                output.reset()
                avatar.compress(Bitmap.CompressFormat.JPEG, quality, output)
                quality -= 8
            } while (output.size() > MAX_AVATAR_BYTES && quality >= 40)
            check(output.size() <= MAX_AVATAR_BYTES) { "Ukuran foto terlalu besar setelah dikompres." }
            output.toByteArray()
        }
        avatar.recycle()

        return "data:image/jpeg;base64,${Base64.encodeToString(bytes, Base64.NO_WRAP)}"
    }

    suspend fun getRoom(code: String): WatchPartyRoom? = WatchPartyRoom.fromSnapshot(
        firestore.collection("watchPartyRooms").document(code.trim().uppercase()).get().awaitTask()
    )

    suspend fun startRoom(roomId: String, season: Int = 1, episode: Int = 1) {
        val uid = ensureSignedIn()
        val safeSeason = season.coerceAtLeast(1)
        val safeEpisode = episode.coerceAtLeast(1)
        firestore.collection("watchPartyRooms").document(roomId)
            .update(
                mapOf(
                    "status" to "watching",
                    "startedAt" to System.currentTimeMillis(),
                    "playbackId" to UUID.randomUUID().toString(),
                    "playbackAction" to "play",
                    "playbackPosition" to 0.0,
                    "playbackBy" to uid,
                    "currentSeason" to safeSeason,
                    "currentEpisode" to safeEpisode
                )
            ).awaitTask()
    }

        suspend fun updateRoomSelection(roomId: String, season: Int, episode: Int) {
            firestore.collection("watchPartyRooms").document(roomId).update(
                mapOf(
                    "currentSeason" to season.coerceAtLeast(1),
                    "currentEpisode" to episode.coerceAtLeast(1)
                )
            ).awaitTask()
        }

    suspend fun sendPlayback(roomId: String, action: String, position: Double, season: Int, episode: Int) {
        val uid = ensureSignedIn()
        firestore.collection("watchPartyRooms").document(roomId).update(
            mapOf(
                "playbackId" to UUID.randomUUID().toString(),
                "playbackAction" to action,
                "playbackPosition" to position,
                "playbackBy" to uid,
                "currentSeason" to season.coerceAtLeast(1),
                "currentEpisode" to episode.coerceAtLeast(1)
            )
        ).awaitTask()
    }

    suspend fun sendMessage(roomId: String, name: String, avatarType: String, text: String, replyTo: WatchPartyMessage? = null) {
        val uid = ensureSignedIn()
        val payload = mutableMapOf<String, Any>(
            "uid" to uid,
            "name" to name,
            "avatarType" to avatarType,
            "text" to text.trim().take(500),
            "sentAt" to System.currentTimeMillis()
        )
        replyTo?.let {
            payload["replyToId"] = it.id
            payload["replyToName"] = it.name.take(24)
            payload["replyToText"] = it.text.take(120)
        }
        firestore.collection("watchPartyRooms").document(roomId).collection("messages").add(payload).awaitTask()
    }

    suspend fun setMessageReaction(roomId: String, messageId: String, emoji: String, reacted: Boolean) {
        require(emoji in WATCH_PARTY_REACTIONS)
        val uid = auth.currentUser?.uid ?: ensureSignedIn()
        val value: Any = if (reacted) emoji else FieldValue.delete()
        roomReference(roomId).collection("messages").document(messageId)
            .update(FieldPath.of("reactions", uid), value)
            .awaitTask()
    }

    suspend fun sendSystemMessage(roomId: String, text: String) {
        val uid = ensureSignedIn()
        val room = getRoom(roomId) ?: error("Room tidak ditemukan.")
        check(room.hostUid == uid) { "Hanya host yang dapat mengirim pemberitahuan room." }
        firestore.collection("watchPartyRooms").document(roomId).collection("messages").add(
            mapOf(
                "uid" to uid,
                "name" to "Info Room",
                "avatarType" to "fox",
                "text" to text.trim().take(500),
                "sentAt" to System.currentTimeMillis(),
                "isSystem" to true
            )
        ).awaitTask()
    }

    fun listenPublicRooms(onRooms: (List<WatchPartyRoom>) -> Unit, onError: (String) -> Unit): ListenerRegistration =
        firestore.collection("watchPartyRooms")
            .whereEqualTo("visibility", "public")
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) onError(error.localizedMessage ?: "Gagal memuat room.")
                else onRooms(
                    snapshot?.documents.orEmpty()
                        .mapNotNull(WatchPartyRoom::fromSnapshot)
                        .filter { it.status != "closed" }
                )
            }

    fun listenRoom(roomId: String, onRoom: (WatchPartyRoom?) -> Unit, onError: (String) -> Unit): ListenerRegistration =
        firestore.collection("watchPartyRooms").document(roomId).addSnapshotListener { snapshot, error ->
            if (error != null) onError(error.localizedMessage ?: "Gagal mengikuti room.")
            else onRoom(snapshot?.let(WatchPartyRoom::fromSnapshot))
        }

    fun listenParticipants(roomId: String, onParticipants: (List<WatchPartyParticipant>) -> Unit): ListenerRegistration =
        firestore.collection("watchPartyRooms").document(roomId).collection("participants")
            .addSnapshotListener { snapshot, _ ->
                onParticipants(snapshot?.documents.orEmpty().map { participant ->
                    WatchPartyParticipant(
                        id = participant.id,
                        name = participant.getString("name").orEmpty(),
                        isHost = participant.id == auth.currentUser?.uid,
                        avatarType = participant.getString("avatarType") ?: "fox",
                        avatarData = participant.getString("avatarData").orEmpty(),
                        voiceState = participant.getString("voiceState") ?: "offline",
                        seatId = participant.getString("seatId").orEmpty()
                    )
                })
            }

    fun listenMessages(roomId: String, onMessages: (List<WatchPartyMessage>) -> Unit): ListenerRegistration =
        firestore.collection("watchPartyRooms").document(roomId).collection("messages")
            .orderBy("sentAt")
            .limitToLast(50)
            .addSnapshotListener { snapshot, _ ->
                onMessages(snapshot?.documents.orEmpty().map { message ->
                    WatchPartyMessage(
                        id = message.id,
                        name = message.getString("name").orEmpty(),
                        text = message.getString("text").orEmpty(),
                        sentAt = message.getLong("sentAt") ?: 0L,
                        senderId = message.getString("uid").orEmpty(),
                        avatarType = message.getString("avatarType") ?: "fox",
                        isSystem = message.getBoolean("isSystem") ?: false,
                        replyToId = message.getString("replyToId").orEmpty(),
                        replyToName = message.getString("replyToName").orEmpty(),
                        replyToText = message.getString("replyToText").orEmpty(),
                        reactions = (message.get("reactions") as? Map<*, *>).orEmpty().mapNotNull { (userId, rawValue) ->
                            val emoji = when (rawValue) {
                                is String -> rawValue
                                is List<*> -> rawValue.filterIsInstance<String>().lastOrNull()
                                else -> null
                            }
                            if (emoji == null) null else userId?.toString()?.let { it to emoji }
                        }.toMap()
                    )
                })
            }

    suspend fun leaveRoom(room: WatchPartyRoom) {
        val uid = ensureSignedIn()
        val roomRef = roomReference(room.id)
        if (room.hostUid == uid) {
            deleteSubcollection(roomRef.collection("messages"))
            deleteSubcollection(roomRef.collection("participants"))
            roomRef.delete().awaitTask()
        } else {
            val participantRef = roomRef.collection("participants").document(uid)
            val legacyParticipantCount = if (room.hasParticipantCount) null else {
                runCatching { roomRef.collection("participants").get().awaitTask().size() }
                    .getOrDefault(room.participantCount)
            }
            firestore.runTransaction { transaction ->
                val roomSnapshot = transaction.get(roomRef)
                val participantSnapshot = transaction.get(participantRef)
                if (roomSnapshot.exists() && participantSnapshot.exists()) {
                    val memberCount = roomSnapshot.getLong("participantCount")?.toInt()
                        ?: legacyParticipantCount
                        ?: 1
                    transaction.update(roomRef, "participantCount", (memberCount - 1).coerceAtLeast(0))
                    val assignments = (roomSnapshot.get("seatAssignments") as? Map<*, *>)
                        .orEmpty()
                        .mapNotNull { (seatId, userId) ->
                            val key = seatId as? String ?: return@mapNotNull null
                            val value = userId as? String ?: return@mapNotNull null
                            key to value
                        }
                        .toMap()
                        .toMutableMap()
                    if (assignments.entries.removeAll { it.value == uid }) {
                        transaction.update(roomRef, "seatAssignments", assignments)
                    }
                    transaction.delete(participantRef)
                }
                Unit
            }.awaitTask()
        }
    }

    suspend fun updateParticipantVoiceState(roomId: String, voiceState: String) {
        require(voiceState in setOf("offline", "mic", "listening", "muted"))
        val uid = ensureSignedIn()
        roomReference(roomId).collection("participants").document(uid)
            .update("voiceState", voiceState)
            .awaitTask()
    }

    private fun roomReference(roomId: String) = firestore.collection("watchPartyRooms").document(roomId)

    private suspend fun deleteSubcollection(collection: com.google.firebase.firestore.CollectionReference) {
        val documents = collection.get().awaitTask().documents
        documents.chunked(450).forEach { group ->
            val batch = firestore.batch()
            group.forEach { batch.delete(it.reference) }
            batch.commit().awaitTask()
        }
    }
}

private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { result ->
        if (continuation.isActive) continuation.resume(result)
    }
    addOnFailureListener { error ->
        if (continuation.isActive) continuation.resumeWithException(error)
    }
    addOnCanceledListener {
        continuation.cancel()
    }
}
