package com.example.data.party

data class WatchPartyVoiceUiState(
    val isInCall: Boolean = false,
    val isConnecting: Boolean = false,
    val isMicMuted: Boolean = true,
    val voiceAudioEnabled: Boolean = false,
    val participantCount: Int = 0,
    val error: String? = null
)
