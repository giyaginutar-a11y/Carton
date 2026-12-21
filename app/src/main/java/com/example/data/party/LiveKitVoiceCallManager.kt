package com.example.data.party

import android.app.Application
import android.media.AudioManager
import android.os.Build
import io.livekit.android.LiveKit
import io.livekit.android.RoomOptions
import io.livekit.android.events.RoomEvent
import io.livekit.android.events.collect
import io.livekit.android.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import android.util.Base64
import org.json.JSONObject
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

internal class LiveKitVoiceCallManager(
    private val application: Application,
    private val onStateChanged: (WatchPartyVoiceUiState) -> Unit
) {
    private val audioManager = application.getSystemService(Application.AUDIO_SERVICE) as AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile private var room: Room? = null
    @Volatile private var activeRoomId: String? = null
    @Volatile private var state = WatchPartyVoiceUiState()

    val isInCall: Boolean get() = state.isInCall
    val isConnecting: Boolean get() = state.isConnecting

    init {
        LiveKit.init(application)
    }

    suspend fun join(roomId: String, userId: String, userName: String, publishMicrophone: Boolean) {
        if (state.isConnecting || (state.isInCall && activeRoomId == roomId)) return
        leave()
        updateState(WatchPartyVoiceUiState(isConnecting = true, isMicMuted = !publishMicrophone))

        try {
            val token = createAccessToken(
                roomId = roomId.take(64),
                identity = userId.take(64),
                name = userName.take(64)
            )

            val liveKitRoom = LiveKit.create(
                appContext = application,
                options = RoomOptions(adaptiveStream = true, dynacast = true)
            )
            room = liveKitRoom
            activeRoomId = roomId
            routeVoiceToSpeaker()
            liveKitRoom.setSpeakerMute(false)

            scope.launch {
                liveKitRoom.events.collect { event ->
                    when (event) {
                        is RoomEvent.Connected -> updateParticipantCount(liveKitRoom)
                        is RoomEvent.ParticipantConnected -> updateParticipantCount(liveKitRoom)
                        is RoomEvent.ParticipantDisconnected -> updateParticipantCount(liveKitRoom)
                        is RoomEvent.Disconnected -> {
                            if (activeRoomId == roomId) {
                                updateState(WatchPartyVoiceUiState())
                            }
                        }
                        else -> Unit
                    }
                }
            }

            liveKitRoom.connect(LiveKitVoiceConfig.URL, token)
            if (publishMicrophone) {
                liveKitRoom.localParticipant.setMicrophoneEnabled(true)
            } else {
                liveKitRoom.localParticipant.setMicrophoneEnabled(false)
            }

            routeVoiceToSpeaker()
            liveKitRoom.setSpeakerMute(false)
            setVoiceAudioEnabled(true)
            updateState(
                state.copy(
                    isInCall = true,
                    isConnecting = false,
                    isMicMuted = !publishMicrophone,
                    voiceAudioEnabled = true,
                    participantCount = (liveKitRoom.remoteParticipants.size).coerceAtLeast(0),
                    error = null
                )
            )
        } catch (error: Exception) {
            leave()
            val message = error.localizedMessage ?: "Voice call LiveKit gagal dimulai."
            updateState(WatchPartyVoiceUiState(isConnecting = false, isInCall = false, error = message))
            throw error
        }
    }

    fun setMicrophoneMuted(muted: Boolean) {
        val liveKitRoom = room ?: return

        if (muted) {
            liveKitRoom.setSpeakerMute(true)
            restoreAudioRoute()
            updateState(state.copy(isMicMuted = true, voiceAudioEnabled = false))
        } else {
            routeVoiceToSpeaker()
            liveKitRoom.setSpeakerMute(false)
            updateState(state.copy(isMicMuted = false, voiceAudioEnabled = true))
        }

        scope.launch {
            val microphoneEnabled = liveKitRoom.localParticipant.setMicrophoneEnabled(!muted)
            if (!microphoneEnabled) {
                liveKitRoom.setSpeakerMute(true)
                restoreAudioRoute()
                updateState(
                    state.copy(
                        isMicMuted = true,
                        voiceAudioEnabled = false,
                        error = "Microphone LiveKit gagal diaktifkan atau izin belum diberikan."
                    )
                )
            }
        }
    }

    fun setVoiceAudioEnabled(enabled: Boolean) {
        val effectiveEnabled = if (state.isMicMuted) enabled else true
        room?.setSpeakerMute(!effectiveEnabled)
        if (effectiveEnabled) {
            routeVoiceToSpeaker()
        } else {
            restoreAudioRoute()
        }
        updateState(state.copy(voiceAudioEnabled = effectiveEnabled))
    }

    fun setPlaybackVolume(volume: Int) {
        // LiveKit automatically follows Android audio routing and volume.
        if (!state.isInCall) return
    }

    fun setError(message: String) {
        updateState(state.copy(isConnecting = false, error = message))
    }

    fun leave() {
        activeRoomId = null
        room?.disconnect()
        room?.release()
        room = null
        restoreAudioRoute()
        updateState(WatchPartyVoiceUiState())
    }

    fun destroy() {
        leave()
        scope.cancel()
    }

    private fun createAccessToken(roomId: String, identity: String, name: String): String {
        val nowSeconds = System.currentTimeMillis() / 1000L
        val header = JSONObject().put("alg", "HS256").put("typ", "JWT")
        val videoGrant = JSONObject()
            .put("room", roomId)
            .put("roomJoin", true)
            .put("canPublish", true)
            .put("canSubscribe", true)
            .put("canPublishData", true)
        val payload = JSONObject()
            .put("iss", LiveKitVoiceConfig.API_KEY)
            .put("sub", identity)
            .put("name", name)
            .put("iat", nowSeconds)
            .put("nbf", nowSeconds - 5L)
            .put("exp", nowSeconds + 6L * 60L * 60L)
            .put("video", videoGrant)

        val encodedHeader = base64Url(header.toString().toByteArray(Charsets.UTF_8))
        val encodedPayload = base64Url(payload.toString().toByteArray(Charsets.UTF_8))
        val unsignedToken = "$encodedHeader.$encodedPayload"
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(LiveKitVoiceConfig.API_SECRET.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        val signature = base64Url(mac.doFinal(unsignedToken.toByteArray(Charsets.UTF_8)))
        return "$unsignedToken.$signature"
    }

    private fun base64Url(bytes: ByteArray): String =
        Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)

    private fun updateParticipantCount(liveKitRoom: Room) {
        updateState(state.copy(participantCount = liveKitRoom.remoteParticipants.size))
    }

    private var audioRouteSaved = false
    private var previousMode: Int? = null
    private var previousSpeakerphoneOn = false

    private fun routeVoiceToSpeaker() {
        if (!audioRouteSaved) {
            previousMode = audioManager.mode
            previousSpeakerphoneOn = audioManager.isSpeakerphoneOn
            audioRouteSaved = true
        }
        audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            audioManager.isSpeakerphoneOn = true
        }
    }

    private fun restoreAudioRoute() {
        if (!audioRouteSaved) return
        audioManager.isSpeakerphoneOn = previousSpeakerphoneOn
        previousMode?.let { audioManager.mode = it }
        previousMode = null
        audioRouteSaved = false
    }

    private fun updateState(newState: WatchPartyVoiceUiState) {
        state = newState
        onStateChanged(newState)
    }
}
