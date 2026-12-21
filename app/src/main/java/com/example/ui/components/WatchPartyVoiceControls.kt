package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.party.WatchPartyVoiceUiState
import com.example.ui.theme.CartoonAmberLight
import com.example.ui.theme.CartoonCardBg
import com.example.ui.theme.CartoonTextPrimary
import com.example.ui.theme.CartoonTextSecondary
import kotlin.math.roundToInt

@Composable
fun WatchPartyVoiceControls(
    state: WatchPartyVoiceUiState,
    onToggleMicrophone: () -> Unit,
    onToggleSpeaker: () -> Unit,
    fullWidth: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isSpeakerOn = state.isInCall && state.voiceAudioEnabled
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(if (fullWidth) 10.dp else 12.dp)
    ) {
        IconButton(
            onClick = onToggleMicrophone,
            enabled = !state.isConnecting,
            modifier = (if (fullWidth) Modifier.weight(1f).height(42.dp) else Modifier.size(40.dp))
                .clip(RoundedCornerShape(11.dp))
                .background(if (state.isInCall && !state.isMicMuted) Color(0xFF3F8F5B) else Color(0xFF2A2735))
        ) {
            Icon(
                imageVector = if (state.isMicMuted) Icons.Default.MicOff else Icons.Default.Mic,
                contentDescription = if (state.isInCall && !state.isMicMuted) "Matikan mikrofon" else "Aktifkan mikrofon",
                tint = if (state.isMicMuted) Color(0xFFFF8A80) else Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(
            onClick = onToggleSpeaker,
            enabled = !state.isConnecting,
            modifier = (if (fullWidth) Modifier.weight(1f).height(42.dp) else Modifier.size(40.dp))
                .clip(RoundedCornerShape(11.dp)).background(Color(0xFF2A2735))
        ) {
            Icon(
                imageVector = if (isSpeakerOn) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                contentDescription = when {
                    isSpeakerOn -> "Matikan suara voice call"
                    else -> "Nyalakan suara voice call"
                },
                tint = if (isSpeakerOn) Color.White else Color(0xFFFF8A80),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun WatchPartyVoiceStatus(voiceState: String, modifier: Modifier = Modifier) {
    val icon = when (voiceState) {
        "mic" -> Icons.Default.Mic
        "listening" -> Icons.Default.Headphones
        else -> Icons.Default.MicOff
    }
    val (description, color) = when (voiceState) {
        "mic" -> "Mikrofon aktif" to Color(0xFF72D69A)
        "listening" -> "Mendengarkan" to Color(0xFFFFC266)
        "muted" -> "Mikrofon nonaktif" to Color(0xFFFF8A80)
        else -> "Belum masuk voice call" to CartoonTextSecondary
    }
    Icon(
        imageVector = icon,
        contentDescription = description,
        tint = color,
        modifier = modifier.size(18.dp)
    )
}

@Composable
fun WatchPartyAudioSettingsMenu(
    movieVolume: Float,
    voiceVolume: Float,
    onMovieVolumeChange: (Float) -> Unit,
    onVoiceVolumeChange: (Float) -> Unit,
    closeSignal: Int = 0,
    fullWidth: Boolean = false,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    LaunchedEffect(closeSignal) {
        expanded = false
    }
    androidx.compose.foundation.layout.Box(modifier = modifier) {
        IconButton(
            onClick = { expanded = true },
            modifier = (if (fullWidth) Modifier.fillMaxWidth().height(42.dp) else Modifier.size(40.dp))
                .clip(RoundedCornerShape(11.dp)).background(Color(0xFF2A2735))
        ) {
            Icon(Icons.Default.Tune, contentDescription = "Pengaturan volume film dan voice", tint = Color.White, modifier = Modifier.size(18.dp))
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.width(260.dp).background(CartoonCardBg)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text("Suara film", color = CartoonTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("${movieVolume.roundToInt()}%", color = CartoonTextSecondary, fontSize = 11.sp)
                Slider(
                    value = movieVolume.coerceIn(0f, 100f),
                    onValueChange = onMovieVolumeChange,
                    valueRange = 0f..100f
                )
                Text("Voice call", color = CartoonTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("${voiceVolume.roundToInt()}%", color = CartoonTextSecondary, fontSize = 11.sp)
                Slider(
                    value = voiceVolume.coerceIn(0f, 200f),
                    onValueChange = onVoiceVolumeChange,
                    valueRange = 0f..200f
                )
            }
        }
    }
}