package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.MovieItem
import com.example.data.party.WatchPartyMessage
import com.example.data.party.WatchPartyRoom
import com.example.R
import com.example.ui.components.WatchPartyAvatar
import com.example.ui.components.WatchPartyVoiceControls
import com.example.ui.components.WatchPartyVoiceStatus
import com.example.ui.components.WatchPartyAudioSettingsMenu
import com.example.ui.components.WatchPartyMessageActions
import com.example.ui.components.WatchPartyHostBadge
import com.example.ui.components.WatchPartyReplyQuote
import com.example.ui.components.WatchPartySwipeToReply
import com.example.ui.theme.CartoonAmberLight
import com.example.ui.theme.CartoonBorder
import com.example.ui.theme.CartoonCardBg
import com.example.ui.theme.CartoonDarkBg
import com.example.ui.theme.CartoonOrange
import com.example.ui.theme.CartoonSurface
import com.example.ui.theme.CartoonSurfaceVariant
import com.example.ui.theme.CartoonTextPrimary
import com.example.ui.theme.CartoonTextSecondary
import com.example.ui.util.formatRelativeChatTime
import com.example.ui.viewmodel.SearchUiState
import com.example.ui.viewmodel.WatchPartyUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WatchPartyScreen(
    state: WatchPartyUiState,
    searchState: SearchUiState,
    onClose: () -> Unit,
    onSaveUsername: (String) -> Unit,
    onSaveProfile: (String, String, android.net.Uri?) -> Unit,
    onShowProfileSettings: () -> Unit,
    onDismissProfileSettings: () -> Unit,
    onDismissUsername: () -> Unit,
    onSubmitPassword: (String) -> Unit,
    onCancelPassword: () -> Unit,
    onSearchMovies: (String) -> Unit,
    onSelectMovie: (MovieItem) -> Unit,
    onClearMovie: () -> Unit,
    onCreateRoom: (MovieItem, String, Boolean, String, Int, Boolean) -> Unit,
    onJoinRoom: (String) -> Unit,
    onStartRoom: (Int, Int) -> Unit,
    onResumeRoom: (Int, Int) -> Unit,
    onSelectEpisode: (Int, Int) -> Unit,
    onSelectCinemaSeat: (String?) -> Unit,
    onSendMessage: (String, WatchPartyMessage?) -> Unit,
    onReactToMessage: (WatchPartyMessage, String, Boolean) -> Unit,
    onSelectTab: (String) -> Unit,
    onLeaveRoom: () -> Unit,
    onToggleVoiceMicrophone: () -> Unit,
    onToggleVoiceSpeaker: () -> Unit,
    onMovieVolumeChange: (Float) -> Unit,
    onVoiceVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var creatingRoom by rememberSaveable { mutableStateOf(state.selectedMovie != null) }
    var movieQuery by rememberSaveable { mutableStateOf("") }
    var roomName by rememberSaveable { mutableStateOf("") }
    var privatePassword by rememberSaveable { mutableStateOf("") }
    var isPrivate by rememberSaveable { mutableStateOf(false) }
    var cinema3dEnabled by rememberSaveable { mutableStateOf(false) }
    var maxParticipants by rememberSaveable { mutableIntStateOf(50) }
    var joinCode by rememberSaveable { mutableStateOf("") }
    var isJoiningRoom by rememberSaveable { mutableStateOf(false) }
    var chatText by rememberSaveable { mutableStateOf("") }
    var replyTarget by remember(state.currentRoom?.id) { mutableStateOf<WatchPartyMessage?>(null) }
    var showCloseRoomConfirmation by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current
    val requestLeaveRoom = {
        if (state.currentRoom?.hostUid == state.currentUserId) showCloseRoomConfirmation = true
        else onLeaveRoom()
    }
    val headerTitle = when {
        state.currentRoom != null -> "Room Nonton Bareng"
        creatingRoom -> "Buat Room"
        isJoiningRoom -> "Gabung Room"
        else -> "Nonton Bareng"
    }
    val headerSubtitle = when {
        state.currentRoom != null -> "${state.currentRoom.movie.title} · ${state.currentRoom.name}"
        isJoiningRoom -> "Pilih room publik atau masukkan kode room"
        creatingRoom -> "Pilih film dan atur akses room"
        state.username.isBlank() -> "Pilih nama untuk mulai"
        else -> "Masuk sebagai ${state.username}"
    }
    val headerIcon = when {
        state.currentRoom != null -> Icons.Default.Chat
        creatingRoom -> Icons.Default.Movie
        else -> Icons.Default.Groups
    }
    BackHandler(onBack = {
        if (state.currentRoom != null) requestLeaveRoom() else onClose()
    })

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CartoonDarkBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (state.currentRoom != null) {
            val roomId = state.currentRoom.code.ifBlank { state.currentRoom.id }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(CartoonSurfaceVariant)
                        .border(1.dp, CartoonBorder, RoundedCornerShape(999.dp))
                        .clickable { clipboardManager.setText(AnnotatedString(roomId)) }
                        .padding(horizontal = 13.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Room ID · $roomId", color = CartoonTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Icon(Icons.Default.ContentCopy, contentDescription = "Salin ID room", tint = CartoonTextSecondary, modifier = Modifier.size(14.dp))
                    if (state.currentRoom.isPrivate) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = CartoonOrange, modifier = Modifier.size(14.dp))
                    }
                }

                if (state.currentRoom.createdAt > 0L) {
                    Text(
                        text = "Dibuat ${formatRoomDate(state.currentRoom.createdAt)}",
                        color = CartoonTextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                }

                Spacer(Modifier.width(8.dp))

                IconButton(
                    onClick = requestLeaveRoom,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CartoonSurfaceVariant)
                        .border(1.dp, CartoonBorder, CircleShape)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = if (state.currentRoom.hostUid == state.currentUserId) "Tutup Room" else "Keluar dari room",
                        tint = CartoonAmberLight
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 20.dp, top = 10.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!creatingRoom && !isJoiningRoom) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = CartoonTextPrimary)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CartoonOrange.copy(alpha = 0.14f))
                        .border(1.dp, CartoonOrange.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(headerIcon, contentDescription = null, tint = CartoonOrange, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(headerTitle, color = CartoonTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = headerSubtitle,
                        color = CartoonTextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!creatingRoom && !isJoiningRoom) {
                    IconButton(
                        onClick = onShowProfileSettings,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CartoonSurfaceVariant)
                            .border(1.dp, CartoonBorder, CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Pengaturan Nonton Bareng",
                            tint = CartoonAmberLight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (creatingRoom) {
                    IconButton(onClick = { creatingRoom = false }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Batalkan pembuatan room", tint = CartoonAmberLight)
                    }
                } else if (isJoiningRoom) {
                    IconButton(onClick = {
                        isJoiningRoom = false
                        joinCode = ""
                    }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Batalkan gabung room", tint = CartoonAmberLight)
                    }
                }
            }
        }

        state.error?.takeIf { it.isNotBlank() }?.let { message ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF3A2424).copy(alpha = 0.72f))
                    .border(1.dp, Color(0xFFFF8A80).copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("!", color = Color(0xFFFF8A80), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(message, color = Color(0xFFFFC3BD), fontSize = 12.sp, lineHeight = 17.sp)
            }
        }

        when {
            state.currentRoom != null -> {
                PartyLobby(
                    state = state,
                    chatText = chatText,
                    onChatTextChange = { chatText = it },
                    onSendMessage = { text, replyTo ->
                        onSendMessage(text, replyTo)
                        chatText = ""
                        replyTarget = null
                    },
                    onReactToMessage = onReactToMessage,
                    replyTarget = replyTarget,
                    onReplyToMessage = { replyTarget = it },
                    onClearReply = { replyTarget = null },
                    onSelectTab = onSelectTab,
                    onStartRoom = onStartRoom,
                    onResumeRoom = onResumeRoom,
                    onSelectEpisode = onSelectEpisode,
                    onSelectCinemaSeat = onSelectCinemaSeat,
                    onToggleVoiceMicrophone = onToggleVoiceMicrophone,
                    onToggleVoiceSpeaker = onToggleVoiceSpeaker,
                    onMovieVolumeChange = onMovieVolumeChange,
                    onVoiceVolumeChange = onVoiceVolumeChange,
                    password = state.hostPrivateRoomPassword
                )
            }

            creatingRoom -> {
                CreateRoomContent(
                    state = state,
                    searchState = searchState,
                    movieQuery = movieQuery,
                    roomName = roomName,
                    privatePassword = privatePassword,
                    isPrivate = isPrivate,
                    maxParticipants = maxParticipants,
                    onQueryChange = {
                        movieQuery = it
                        onSearchMovies(it)
                    },
                    onRoomNameChange = { roomName = it },
                    onPrivatePasswordChange = { privatePassword = it.take(64) },
                    onPrivateChange = { isPrivate = it },
                    onMaxParticipantsChange = { maxParticipants = it.coerceIn(2, 50) },
                    cinema3dEnabled = cinema3dEnabled,
                    onCinema3dChange = { cinema3dEnabled = it },
                    onSelectMovie = onSelectMovie,
                    onClearMovie = onClearMovie,
                    onCreateRoom = {
                        state.selectedMovie?.let { movie ->
                            onCreateRoom(movie, roomName, isPrivate, privatePassword, maxParticipants, cinema3dEnabled)
                        }
                    },
                    isLoading = state.isLoading
                )
            }

            else -> {
                RoomBrowser(
                    state = state,
                    joinCode = joinCode,
                    onJoinCodeChange = { joinCode = it.uppercase(Locale.ROOT).take(6) },
                    onJoinCode = { onJoinRoom(joinCode) },
                    onJoinPublicRoom = { room -> onJoinRoom(room.code.ifBlank { room.id }) },
                    onCreateRoom = { creatingRoom = true },
                    isJoiningRoom = isJoiningRoom,
                    onToggleJoinRoom = { isJoiningRoom = !isJoiningRoom },
                    isLoading = state.isLoading
                )
            }
        }
    }

    if (state.showUsernameDialog) {
        var nameInput by rememberSaveable { mutableStateOf(state.username) }
        AlertDialog(
            onDismissRequest = onDismissUsername,
            title = { Text("Nama untuk nobar", color = CartoonTextPrimary) },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it.take(24) },
                    singleLine = true,
                    label = { Text("Username") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    colors = partyFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = { onSaveUsername(nameInput) }, enabled = nameInput.isNotBlank()) {
                    Text("Lanjut", color = CartoonAmberLight)
                }
            },
            containerColor = CartoonCardBg
        )
    }

    if (state.showProfileDialog) {
        WatchPartyProfileDialog(
            state = state,
            isSaving = state.isUploadingProfile,
            onDismiss = onDismissProfileSettings,
            onSave = onSaveProfile
        )
    }

    state.pendingJoinRoom?.let { room ->
        PrivateRoomPasswordDialog(
            roomName = room.name,
            movieTitle = room.movie.title,
            posterUrl = room.movie.posterUrl,
            error = state.error,
            isLoading = state.isLoading,
            onSubmit = onSubmitPassword,
            onDismiss = onCancelPassword
        )
    }

    if (showCloseRoomConfirmation) {
        AlertDialog(
            onDismissRequest = { showCloseRoomConfirmation = false },
            title = { Text("Tutup room nobar?", color = CartoonTextPrimary) },
            text = { Text("Semua peserta akan keluar dan room ini dihapus.", color = CartoonTextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showCloseRoomConfirmation = false
                    onLeaveRoom()
                }) { Text("Tutup Room", color = Color(0xFFFF8A80), fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                IconButton(onClick = { showCloseRoomConfirmation = false }) {
                    Icon(Icons.Default.Close, contentDescription = "Batal", tint = CartoonAmberLight)
                }
            },
            containerColor = CartoonCardBg
        )
    }
}

@Composable
private fun PrivateRoomPasswordDialog(
    roomName: String,
    movieTitle: String,
    posterUrl: String,
    error: String?,
    isLoading: Boolean,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var password by remember(roomName) { mutableStateOf("") }
    var passwordVisible by remember(roomName) { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Password room", color = CartoonTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AsyncImage(
                        model = posterUrl,
                        contentDescription = movieTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(width = 58.dp, height = 82.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(roomName, color = CartoonTextPrimary, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(movieTitle, color = CartoonTextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = CartoonOrange, modifier = Modifier.size(13.dp))
                            Text("Private", color = CartoonOrange, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Text(
                    "Masukkan password yang dibuat host untuk ‘$roomName’. Kode room sudah dikenali.",
                    color = CartoonTextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it.take(64) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Password") },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (passwordVisible) "Sembunyikan password" else "Lihat password",
                                tint = CartoonTextSecondary
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
                    colors = partyFieldColors()
                )
                if (!error.isNullOrBlank()) {
                    Text(
                        error,
                        color = Color(0xFFFFC3BD),
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF3A2424).copy(alpha = 0.72f))
                            .padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSubmit(password) }, enabled = password.isNotBlank() && !isLoading) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(17.dp), strokeWidth = 2.dp, color = CartoonOrange)
                else Text("Gabung", color = CartoonOrange, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Batal", tint = CartoonTextSecondary)
            }
        },
        containerColor = CartoonCardBg
    )
}

@Composable
private fun WatchPartyProfileDialog(
    state: WatchPartyUiState,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, android.net.Uri?) -> Unit
) {
    var name by remember(state.username) { mutableStateOf(state.username) }
    var avatarType by remember(state.avatarType) { mutableStateOf(state.avatarType) }
    var photoUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photoUri = uri
            avatarType = "custom"
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Profil Nonton Bareng", color = CartoonTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (photoUri != null) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Foto profil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(76.dp).clip(CircleShape)
                        )
                    } else {
                        PartyAvatar(avatarType, if (avatarType == "custom") state.avatarData else "", 76.dp)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf("boy", "girl", "fox").forEach { option ->
                        val iconRes = when (option) {
                            "boy" -> R.drawable.avatar_boy
                            "girl" -> R.drawable.avatar_girl
                            else -> R.drawable.avatar_fox
                        }
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(CartoonSurfaceVariant)
                                .border(2.dp, if (avatarType == option && photoUri == null) CartoonOrange else CartoonBorder, CircleShape)
                                .clickable { avatarType = option; photoUri = null },
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.foundation.Image(
                                painter = painterResource(iconRes),
                                contentDescription = option,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(46.dp).clip(CircleShape)
                            )
                            if (avatarType == option && photoUri == null) {
                                Icon(Icons.Default.Check, contentDescription = "Dipilih", tint = CartoonOrange, modifier = Modifier.align(Alignment.BottomEnd).size(16.dp))
                            }
                        }
                    }
                }
                OutlinedButtonForPhoto { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(24) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Username") },
                    colors = partyFieldColors()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, avatarType, photoUri) }, enabled = name.isNotBlank() && !isSaving) {
                if (isSaving) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = CartoonOrange)
                else Text("Simpan", color = CartoonOrange)
            }
        },
        dismissButton = {
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Batal", tint = CartoonTextSecondary)
            }
        },
        containerColor = CartoonCardBg
    )
}

@Composable
private fun OutlinedButtonForPhoto(onClick: () -> Unit) {
    androidx.compose.material3.OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CartoonBorder)
    ) {
        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = CartoonOrange)
        Spacer(Modifier.width(8.dp))
        Text("Pilih foto galeri", color = CartoonOrange, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PartyAvatar(avatarType: String, avatarData: String, size: androidx.compose.ui.unit.Dp) {
    WatchPartyAvatar(avatarType, avatarData, size)
}

@Composable
private fun RoomBrowser(
    state: WatchPartyUiState,
    joinCode: String,
    onJoinCodeChange: (String) -> Unit,
    onJoinCode: () -> Unit,
    onJoinPublicRoom: (WatchPartyRoom) -> Unit,
    onCreateRoom: () -> Unit,
    isJoiningRoom: Boolean,
    onToggleJoinRoom: () -> Unit,
    isLoading: Boolean
) {
    val clipboardManager = LocalClipboardManager.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        if (!isJoiningRoom) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onCreateRoom,
                    modifier = Modifier.weight(1f).height(58.dp),
                    shape = RoundedCornerShape(19.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CartoonOrange, contentColor = Color.Black)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Buat room", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Button(
                    onClick = onToggleJoinRoom,
                    modifier = Modifier.weight(1f).height(58.dp),
                    shape = RoundedCornerShape(19.dp),
                    border = BorderStroke(1.dp, CartoonBorder),
                    colors = ButtonDefaults.buttonColors(containerColor = CartoonSurfaceVariant, contentColor = CartoonTextPrimary)
                ) {
                    Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Gabung", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
        }

        if (isJoiningRoom) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(CartoonSurface)
                    .border(1.dp, CartoonBorder, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Gabung dengan kode", color = CartoonTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = joinCode,
                    onValueChange = onJoinCodeChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Kode room") },
                    placeholder = { Text("Contoh: A1B2C3") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    shape = RoundedCornerShape(16.dp),
                    colors = partyFieldColors()
                )
                Button(
                    onClick = onJoinCode,
                    enabled = joinCode.length == 6 && !isLoading,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(17.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CartoonOrange, contentColor = Color.Black)
                ) { Text("Gabung", fontWeight = FontWeight.Bold) }
            }
        }
        if (!isJoiningRoom) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CartoonOrange.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Public, contentDescription = null, tint = CartoonOrange, modifier = Modifier.size(18.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Room publik", color = CartoonTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text("Temukan teman yang sedang nobar", color = CartoonTextSecondary, fontSize = 11.sp)
                }
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = CartoonOrange, strokeWidth = 2.dp)
            }
            if (state.publicRooms.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(CartoonSurface.copy(alpha = 0.55f))
                        .border(1.dp, CartoonBorder, RoundedCornerShape(22.dp))
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(CartoonOrange.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Public, contentDescription = null, tint = CartoonOrange, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Belum ada room publik aktif",
                        color = CartoonTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Room publik yang sedang menunggu atau menonton akan muncul di sini.",
                        color = CartoonTextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(state.publicRooms, key = { it.id }) { room ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(CartoonSurface)
                                .border(1.dp, CartoonBorder, RoundedCornerShape(20.dp))
                                .clickable { onJoinPublicRoom(room) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            AsyncImage(
                                model = room.movie.posterUrl,
                                contentDescription = room.movie.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(width = 64.dp, height = 88.dp).clip(RoundedCornerShape(13.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(room.name, color = CartoonTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(room.movie.title, color = CartoonOrange, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "Host ${room.hostName}",
                                    color = CartoonTextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        if (room.status == "watching") "Sedang menonton" else "Menunggu host",
                                        color = CartoonTextSecondary,
                                        fontSize = 10.sp
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        "${room.participantCount}/${room.maxParticipants}",
                                        color = CartoonTextPrimary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Icon(Icons.Default.Groups, contentDescription = null, tint = CartoonOrange, modifier = Modifier.size(14.dp))
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Kode ${room.code}", color = CartoonTextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                    Spacer(Modifier.width(2.dp))
                                    IconButton(
                                        onClick = { clipboardManager.setText(AnnotatedString(room.code)) },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Salin kode room", tint = CartoonOrange, modifier = Modifier.size(13.dp))
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(CartoonOrange.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Gabung room", tint = CartoonOrange)
                            }
                        }
                    }
                }
            }
        }
    }
}

     @Composable
private fun CreateRoomContent(
    state: WatchPartyUiState,
    searchState: SearchUiState,
    movieQuery: String,
    roomName: String,
    privatePassword: String,
    isPrivate: Boolean,
    maxParticipants: Int,
    onQueryChange: (String) -> Unit,
    onRoomNameChange: (String) -> Unit,
    onPrivatePasswordChange: (String) -> Unit,
    onPrivateChange: (Boolean) -> Unit,
    onMaxParticipantsChange: (Int) -> Unit,
    cinema3dEnabled: Boolean,
    onCinema3dChange: (Boolean) -> Unit,
    onSelectMovie: (MovieItem) -> Unit,
    onClearMovie: () -> Unit,
    onCreateRoom: () -> Unit,
    isLoading: Boolean
) {
    var privatePasswordVisible by remember { mutableStateOf(false) }
    var maxParticipantsInput by remember(maxParticipants) { mutableStateOf(maxParticipants.toString()) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = movieQuery,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            label = { Text("Cari film atau series") },
            placeholder = { Text("Contoh: Kung Fu Panda") },
            leadingIcon = { Icon(Icons.Default.Movie, contentDescription = null, tint = CartoonOrange) },
            colors = partyFieldColors()
        )
        state.selectedMovie?.let { movie ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CartoonSurface)
                    .border(1.dp, CartoonBorder, RoundedCornerShape(20.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AsyncImage(movie.posterUrl, contentDescription = movie.displayTitle, contentScale = ContentScale.Crop, modifier = Modifier.size(54.dp, 76.dp).clip(RoundedCornerShape(12.dp)))
                Column(modifier = Modifier.weight(1f)) {
                    Text(movie.displayTitle, color = CartoonTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    Text(if (movie.isTv) "SERIES · ${movie.displayYear}" else "FILM · ${movie.displayYear}", color = CartoonOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = onClearMovie) { Text("Ganti", color = CartoonOrange, fontWeight = FontWeight.SemiBold) }
            }
        }
  
        when (val results = searchState) {
            is SearchUiState.Success -> {
                if (state.selectedMovie == null) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(results.results.take(8), key = { it.idString + it.displayTitle }) { movie ->
                            val isComingSoon = movie.isUpcomingOrComingSoon
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CartoonSurface.copy(alpha = 0.7f))
                                    .clickable(enabled = !isLoading && !isComingSoon) { onSelectMovie(movie) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AsyncImage(movie.posterUrl, contentDescription = movie.displayTitle, contentScale = ContentScale.Crop, modifier = Modifier.size(42.dp, 58.dp).clip(RoundedCornerShape(9.dp)))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(movie.displayTitle, color = CartoonTextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = if (isComingSoon) "Coming Soon" else "${if (movie.isTv) "Series" else "Film"} · ${movie.displayYear}",
                                        color = if (isComingSoon) CartoonTextSecondary else CartoonOrange,
                                        fontSize = 10.sp
                                    )
                                }
                                if (!isComingSoon) {
                                    Icon(Icons.Default.Add, contentDescription = "Pilih film", tint = CartoonOrange, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                    if (isLoading && state.selectedMovie == null) {
                        CircularProgressIndicator(color = CartoonOrange, modifier = Modifier.size(24.dp))
                    }
                }
            }
            SearchUiState.Loading -> CircularProgressIndicator(color = CartoonOrange, modifier = Modifier.size(24.dp))
            else -> Unit
        }
        OutlinedTextField(
            value = roomName,
            onValueChange = { onRoomNameChange(it.take(40)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            label = { Text("Nama room") },
            placeholder = { Text("Contoh: Nobar malam minggu") },
            colors = partyFieldColors()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Batas anggota", color = CartoonTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("Termasuk host · maks. 50 orang", color = CartoonTextSecondary, fontSize = 11.sp)
            }
            OutlinedTextField(
                value = maxParticipantsInput,
                onValueChange = { input ->
                    val digits = input.filter(Char::isDigit).take(2)
                    maxParticipantsInput = digits
                    digits.toIntOrNull()?.takeIf { it in 2..50 }?.let(onMaxParticipantsChange)
                },
                modifier = Modifier
                    .width(92.dp)
                    .onFocusChanged { focusState ->
                        if (!focusState.isFocused) {
                            val normalized = maxParticipantsInput.toIntOrNull()?.coerceIn(2, 50) ?: maxParticipants
                            maxParticipantsInput = normalized.toString()
                            onMaxParticipantsChange(normalized)
                        }
                    },
                singleLine = true,
                label = { Text("Orang") },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    keyboardType = KeyboardType.Number
                ),
                colors = partyFieldColors()
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Akses room", color = CartoonTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                PartyChoice("Publik", selected = !isPrivate, onClick = { onPrivateChange(false) }, modifier = Modifier.weight(1f), icon = Icons.Default.Public)
                PartyChoice("Private", selected = isPrivate, onClick = { onPrivateChange(true) }, modifier = Modifier.weight(1f), icon = Icons.Default.Lock)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Mode menonton", color = CartoonTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                PartyChoice(
                    "Bioskop 3D",
                    selected = cinema3dEnabled,
                    onClick = { onCinema3dChange(true) },
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Movie
                )
                PartyChoice(
                    "Player biasa",
                    selected = !cinema3dEnabled,
                    onClick = { onCinema3dChange(false) },
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.PlayArrow
                )
            }
        }
        if (isPrivate) {
            OutlinedTextField(
                value = privatePassword,
                onValueChange = onPrivatePasswordChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                label = { Text("Password room (min. 6 karakter)") },
                visualTransformation = if (privatePasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { privatePasswordVisible = !privatePasswordVisible }) {
                        Icon(
                            imageVector = if (privatePasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (privatePasswordVisible) "Sembunyikan password" else "Lihat password",
                            tint = CartoonTextSecondary
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
                colors = partyFieldColors()
            )
        }
        Text(
            if (isPrivate) "Bagikan kode dan password hanya kepada teman yang diundang." else "Room publik bisa ditemukan dan diikuti semua orang.",
            color = CartoonTextSecondary,
            fontSize = 12.sp,
            lineHeight = 18.sp
        )
        Button(
            onClick = onCreateRoom,
            enabled = state.selectedMovie != null && roomName.isNotBlank() &&
                (!isPrivate || privatePassword.length >= 6) && !isLoading,
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(bottom = 16.dp),
            shape = RoundedCornerShape(19.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CartoonOrange, contentColor = Color.Black)
        ) {
            if (isLoading) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.Black)
            else Text("Buat room nobar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

@Composable
private fun PartyChoice(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(if (selected) CartoonOrange.copy(alpha = 0.14f) else CartoonSurfaceVariant)
            .border(
                1.dp,
                if (selected) CartoonOrange.copy(alpha = 0.75f) else CartoonBorder,
                RoundedCornerShape(17.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) CartoonOrange else CartoonTextSecondary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = if (selected) CartoonOrange else CartoonTextSecondary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
    }
}

@Composable
private fun PartyLobby(
    state: WatchPartyUiState,
    chatText: String,
    onChatTextChange: (String) -> Unit,
    onSendMessage: (String, WatchPartyMessage?) -> Unit,
    onReactToMessage: (WatchPartyMessage, String, Boolean) -> Unit,
    replyTarget: WatchPartyMessage?,
    onReplyToMessage: (WatchPartyMessage) -> Unit,
    onClearReply: () -> Unit,
    onSelectTab: (String) -> Unit,
    onStartRoom: (Int, Int) -> Unit,
    onResumeRoom: (Int, Int) -> Unit,
    onSelectEpisode: (Int, Int) -> Unit,
    onSelectCinemaSeat: (String?) -> Unit,
    onToggleVoiceMicrophone: () -> Unit,
    onToggleVoiceSpeaker: () -> Unit,
    onMovieVolumeChange: (Float) -> Unit,
    onVoiceVolumeChange: (Float) -> Unit,
    password: String? = null
) {
    val room = state.currentRoom ?: return
    val clipboardManager = LocalClipboardManager.current
    var revealPrivatePassword by remember(room.id) { mutableStateOf(false) }
    val ownerName = room.hostName.ifBlank { "Owner" }
    val hostParticipant = state.participants.firstOrNull { it.id == room.hostUid }
    val knownSeasonNumbers = room.movie.seasonsList.map { it.seasonNumber }.filter { it > 0 }.distinct().sorted()
    val totalSeasons = room.movie.totalSeasons.coerceAtLeast(knownSeasonNumbers.maxOrNull() ?: 1)
    val seasonNumbers = (1..totalSeasons.coerceAtMost(100)).toSet().union(knownSeasonNumbers.toSet()).sorted()
    val defaultSeason = room.currentSeason.coerceIn(1, totalSeasons)
    val defaultEpisode = room.currentEpisode.coerceAtLeast(1)
    var selectedSeason by remember(room.id, room.currentSeason) { mutableIntStateOf(defaultSeason) }
    var selectedEpisode by remember(room.id, room.currentSeason, room.currentEpisode) { mutableIntStateOf(defaultEpisode) }
    var showCinemaSeatDialog by remember(room.id) { mutableStateOf(false) }
    val selectedSeasonEpisodeCount = remember(room.movie.seasonsList, selectedSeason) {
        room.movie.seasonsList
            .firstOrNull { it.seasonNumber == selectedSeason }
            ?.episodeCount
            ?.takeIf { it > 0 }
            ?: 0
    }
    LaunchedEffect(selectedSeason) {
        if (selectedSeasonEpisodeCount > 0 && selectedEpisode > selectedSeasonEpisodeCount) {
            selectedEpisode = selectedSeasonEpisodeCount
        }
    }
    val isHost = state.currentUserId == room.hostUid
    val actionLabel = when {
        !isHost -> "Menunggu host memulai"
        room.movie.type == "tv" && room.status == "waiting" -> "Mulai Menonton"
        room.movie.type == "tv" -> "Pilih Episode"
        room.status == "waiting" -> "Mulai Menonton"
        else -> "Pilih Episode"
    }
    val onRoomAction: () -> Unit = {
        if (isHost) {
            if (room.movie.type == "tv") {
                if (room.status == "waiting") onStartRoom(selectedSeason, selectedEpisode)
                else onResumeRoom(selectedSeason, selectedEpisode)
            } else {
                if (room.status == "waiting") onStartRoom(1, 1) else onResumeRoom(1, 1)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CartoonDarkBg)
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .padding(bottom = if (state.selectedRoomTab == "chat") 240.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(CartoonSurface)
                .border(1.dp, CartoonBorder, RoundedCornerShape(22.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AsyncImage(
                model = room.movie.posterUrl,
                contentDescription = room.movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 76.dp, height = 108.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (room.movie.type == "tv") "SERIES" else "FILM",
                    color = CartoonOrange,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = room.name.ifBlank { room.movie.title },
                    color = CartoonTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = room.movie.title,
                    color = CartoonTextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Host", color = CartoonTextSecondary, fontSize = 11.sp)
                    PartyAvatar(
                        avatarType = hostParticipant?.avatarType ?: "fox",
                        avatarData = hostParticipant?.avatarData.orEmpty(),
                        size = 24.dp
                    )
                    Text(ownerName, color = CartoonTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }

                if (room.isPrivate && !password.isNullOrBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = CartoonOrange, modifier = Modifier.size(14.dp))
                        Text("Password", color = CartoonTextSecondary, fontSize = 10.sp)
                        Text(
                            text = if (revealPrivatePassword) password else "••••••",
                            color = CartoonTextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { revealPrivatePassword = !revealPrivatePassword },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (revealPrivatePassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (revealPrivatePassword) "Sembunyikan password" else "Lihat password",
                                    tint = CartoonOrange,
                                    modifier = Modifier.size(14.dp)
                            )
                        }
                        IconButton(
                            onClick = { clipboardManager.setText(AnnotatedString(password)) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Salin password", tint = CartoonOrange, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(CartoonSurface)
                .border(1.dp, CartoonBorder, RoundedCornerShape(18.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            PartyTab(
                label = "Obrolan",
                selected = state.selectedRoomTab == "chat",
                onClick = { onSelectTab("chat") },
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Chat
            )
            PartyTab(
                label = "Anggota (${state.participants.size}/${room.maxParticipants})",
                selected = state.selectedRoomTab == "participants",
                onClick = { onSelectTab("participants") },
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Groups
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(CartoonSurface.copy(alpha = 0.72f))
                .border(1.dp, CartoonBorder, RoundedCornerShape(20.dp))
                .padding(10.dp)
        ) {
            if (state.selectedRoomTab == "participants") {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.participants, key = { it.id }) { person ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CartoonSurfaceVariant)
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PartyAvatar(person.avatarType, person.avatarData, 32.dp)
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    person.name,
                                    color = CartoonTextPrimary,
                                    modifier = Modifier.weight(1f),
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (room.cinema3dEnabled && room.status == "waiting") {
                                    val seatId = person.seatId
                                        .ifBlank { room.seatAssignments[person.id].orEmpty() }
                                    Text(
                                        text = seatId.takeIf { it.isNotBlank() }?.let { "Kursi $it" }
                                            ?: "Belum pilih kursi",
                                        color = CartoonOrange,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(CartoonOrange.copy(alpha = 0.12f))
                                            .border(
                                                1.dp,
                                                CartoonOrange.copy(alpha = 0.28f),
                                                RoundedCornerShape(999.dp)
                                            )
                                            .padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            WatchPartyVoiceStatus(person.voiceState)
                            if (person.id == room.hostUid) {
                                Text("HOST", color = CartoonOrange, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                            if (person.id == state.currentUserId) {
                                Text("Kamu", color = CartoonTextSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                }
            } else {
                PartyChat(
                    messages = state.messages,
                    roomEvents = state.roomEvents,
                    participants = state.participants,
                    currentUserId = state.currentUserId,
                    hostUid = room.hostUid,
                    onReply = onReplyToMessage,
                    onReaction = onReactToMessage,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (room.movie.type == "tv") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isHost) "Pilih Season & Episode" else "Season & Episode dipilih host",
                    color = CartoonTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                if (isHost) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        seasonNumbers.forEach { season ->
                            val active = season == selectedSeason
                            TextButton(
                                onClick = {
                                    val nextSeasonEpisodeCount = room.movie.seasonsList
                                        .firstOrNull { it.seasonNumber == season }
                                        ?.episodeCount
                                        ?.takeIf { it > 0 }
                                        ?: 0

                                    selectedSeason = season
                                    selectedEpisode = if (nextSeasonEpisodeCount > 0) {
                                        selectedEpisode.coerceAtMost(nextSeasonEpisodeCount)
                                    } else {
                                        1
                                    }
                                    onSelectEpisode(selectedSeason, selectedEpisode)
                                },
                                modifier = Modifier
                                    .widthIn(min = 56.dp)
                                    .height(40.dp),
                                shape = RoundedCornerShape(14.dp),
                                enabled = true,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (active) CartoonOrange else CartoonSurfaceVariant,
                                    contentColor = if (active) Color.Black else CartoonTextPrimary
                                )
                            ) {
                                Text("S$season", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (selectedSeasonEpisodeCount > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            (1..selectedSeasonEpisodeCount).forEach { episode ->
                                val active = episode == selectedEpisode
                                TextButton(
                                    onClick = {
                                        selectedEpisode = episode
                                        onSelectEpisode(selectedSeason, selectedEpisode)
                                    },
                                    modifier = Modifier
                                        .widthIn(min = 56.dp)
                                        .height(40.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    enabled = true,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (active) CartoonOrange else CartoonSurfaceVariant,
                                        contentColor = if (active) Color.Black else CartoonTextPrimary
                                    )
                                ) {
                                    Text("E$episode", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        Text("Jumlah episode untuk season ini tidak tersedia.", color = CartoonTextSecondary, fontSize = 11.sp)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(CartoonSurfaceVariant)
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                        ) {
                            Text("S${room.currentSeason}", color = CartoonTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(CartoonSurfaceVariant)
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                        ) {
                            Text("E${room.currentEpisode}", color = CartoonTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        text = "Nanti host yang ngatur season dan episode.",
                        color = CartoonTextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }
        if (state.selectedRoomTab != "chat") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (room.cinema3dEnabled) {
                    val userSeat = room.seatAssignments[state.currentUserId]
                    TextButton(
                        onClick = { showCinemaSeatDialog = true },
                        modifier = Modifier
                            .height(42.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(CartoonOrange.copy(alpha = 0.12f))
                            .border(1.dp, CartoonOrange.copy(alpha = 0.45f), RoundedCornerShape(15.dp))
                    ) {
                        Text(
                            text = userSeat ?: "KURSI",
                            color = CartoonOrange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                PartyLobbyActionButton(
                    label = actionLabel,
                    enabled = isHost,
                    onClick = onRoomAction,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        }

        if (state.selectedRoomTab == "chat") {
            PartyChatComposer(
                chatText = chatText,
                onChatTextChange = onChatTextChange,
                onSendMessage = onSendMessage,
                voiceCallState = state.voiceCall,
                onToggleVoiceMicrophone = onToggleVoiceMicrophone,
                onToggleVoiceSpeaker = onToggleVoiceSpeaker,
                movieVolume = state.movieVolume,
                voiceVolume = state.voiceVolume,
                onMovieVolumeChange = onMovieVolumeChange,
                onVoiceVolumeChange = onVoiceVolumeChange,
                replyTarget = replyTarget,
                onClearReply = onClearReply,
                actionLabel = actionLabel,
                actionEnabled = isHost,
                onRoomAction = onRoomAction,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        if (showCinemaSeatDialog && room.cinema3dEnabled) {
            val occupiedSeats = room.seatAssignments
                    .filterKeys { it != state.currentUserId }
                    .values
                    .toSet()
            val currentSeat = room.seatAssignments[state.currentUserId]
            AlertDialog(
                    onDismissRequest = { showCinemaSeatDialog = false },
                    title = { Text("Pilih kursi bioskop", color = CartoonTextPrimary, fontWeight = FontWeight.SemiBold) },
                    text = {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "LAYAR FILM",
                                color = CartoonOrange,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CartoonOrange.copy(alpha = 0.12f))
                                    .padding(9.dp),
                                textAlign = TextAlign.Center
                            )
                            Column(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                ('A'..'H').forEach { row ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            row.toString(),
                                            color = CartoonOrange,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.width(14.dp),
                                            textAlign = TextAlign.Center
                                        )
                                        (1..16).forEach { column ->
                                            val seatId = "$row$column"
                                            val isCurrentSeat = seatId == currentSeat
                                            val isOccupied = seatId in occupiedSeats
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(
                                                        when {
                                                            isCurrentSeat -> CartoonOrange
                                                            isOccupied -> Color(0xFF512C2C)
                                                            else -> CartoonSurfaceVariant
                                                        }
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isCurrentSeat) CartoonAmberLight else CartoonBorder,
                                                        RoundedCornerShape(9.dp)
                                                    )
                                                    .clickable(enabled = !isOccupied && !isCurrentSeat) {
                                                        onSelectCinemaSeat(seatId)
                                                        showCinemaSeatDialog = false
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    if (isOccupied) "X" else column.toString(),
                                                    color = if (isCurrentSeat) Color.Black else Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Text("Kursi X sudah ditempati. Jika tidak memilih, kursi diacak otomatis.", color = CartoonTextSecondary, fontSize = 11.sp)
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            onSelectCinemaSeat("RANDOM")
                            showCinemaSeatDialog = false
                        }) {
                            Text("Acak kursi", color = CartoonOrange)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCinemaSeatDialog = false }) {
                            Text("Tutup", color = CartoonTextSecondary)
                        }
                    },
                    containerColor = CartoonCardBg
            )
        }
    }
}

@Composable
private fun PartyLobbyActionButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (enabled) CartoonOrange else Color(0xFF2A2735),
            contentColor = if (enabled) Color.Black else CartoonTextSecondary,
            disabledContainerColor = Color(0xFF2A2735),
            disabledContentColor = CartoonTextSecondary
        )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (label == "Mulai Menonton") {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
            }
            Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
private fun PartyTab(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .background(if (selected) CartoonOrange else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) Color.Black else CartoonTextSecondary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, color = if (selected) Color.Black else CartoonTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PartyChat(
    messages: List<com.example.data.party.WatchPartyMessage>,
    roomEvents: List<com.example.data.party.WatchPartyMessage>,
    participants: List<com.example.data.party.WatchPartyParticipant>,
    currentUserId: String,
    hostUid: String,
    onReply: (WatchPartyMessage) -> Unit,
    onReaction: (WatchPartyMessage, String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val chatItems = remember(messages, roomEvents) { (messages + roomEvents).sortedBy { it.sentAt } }
    val listState = rememberLazyListState()

    LaunchedEffect(chatItems.size) {
        if (chatItems.isNotEmpty()) {
            listState.animateScrollToItem(chatItems.lastIndex)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize(),
        state = listState,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(chatItems, key = { it.id }) { message ->
            if (message.isReactionNotification) {
                Text(
                    text = message.text,
                    color = CartoonAmberLight,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
                )
            } else if (message.isSystem) {
                Text(
                    text = message.text,
                    color = CartoonTextSecondary,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)
                )
            } else {
                val participant = participants.firstOrNull { it.id == message.senderId }
                val isMine = message.senderId == currentUserId
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                ) {
                    WatchPartySwipeToReply(message, isMine, onReply, modifier = Modifier.widthIn(max = 260.dp)) {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(26.dp))
                                .background(CartoonSurfaceVariant)
                                .border(
                                    1.dp,
                                    CartoonBorder,
                                    RoundedCornerShape(26.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            if (!isMine) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PartyAvatar(
                                        participant?.avatarType ?: message.avatarType,
                                        participant?.avatarData.orEmpty(),
                                        28.dp
                                    )
                                    Text(
                                        message.name,
                                        color = CartoonOrange,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (message.senderId == hostUid) WatchPartyHostBadge()
                                }
                            }
                            if (message.replyToText.isNotBlank()) {
                                WatchPartyReplyQuote(
                                    message.replyToName,
                                    message.replyToText,
                                    Modifier.padding(start = if (isMine) 0.dp else 34.dp, top = 3.dp)
                                )
                            }
                            Text(
                                message.text,
                                color = CartoonTextPrimary,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                modifier = Modifier.padding(start = if (isMine) 0.dp else 36.dp, top = 5.dp)
                            )
                            val relativeTime = formatRelativeChatTime(message.sentAt)
                            if (relativeTime.isNotEmpty()) {
                                Text(
                                    text = relativeTime,
                                    color = CartoonTextSecondary,
                                    fontSize = 9.sp,
                                    modifier = Modifier.align(Alignment.End).padding(top = 3.dp)
                                )
                            }
                        }
                    }
                    WatchPartyMessageActions(
                        message = message,
                        currentUserId = currentUserId,
                        onReply = onReply,
                        onReaction = onReaction,
                        modifier = Modifier.widthIn(max = 260.dp).padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PartyChatComposer(
    chatText: String,
    onChatTextChange: (String) -> Unit,
    onSendMessage: (String, WatchPartyMessage?) -> Unit,
    voiceCallState: com.example.data.party.WatchPartyVoiceUiState,
    onToggleVoiceMicrophone: () -> Unit,
    onToggleVoiceSpeaker: () -> Unit,
    movieVolume: Float,
    voiceVolume: Float,
    onMovieVolumeChange: (Float) -> Unit,
    onVoiceVolumeChange: (Float) -> Unit,
    replyTarget: WatchPartyMessage?,
    onClearReply: () -> Unit,
    actionLabel: String,
    actionEnabled: Boolean,
    onRoomAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val chatInputFocusRequester = remember { FocusRequester() }
    var lastSubmittedChatText by remember { mutableStateOf<String?>(null) }
    var textFieldHeightPx by remember { mutableIntStateOf(0) }
    val sendButtonHeight = with(LocalDensity.current) {
        if (textFieldHeightPx > 0) textFieldHeightPx.toDp() else 56.dp
    }
    var isChatInputFocused by remember { mutableStateOf(false) }
    LaunchedEffect(replyTarget?.id) {
        if (replyTarget != null) {
            chatInputFocusRequester.requestFocus()
            keyboardController?.show()
        }
    }
    fun submitChatMessage() {
        val submittedText = chatText.trim()
        if (submittedText.isBlank() || submittedText == lastSubmittedChatText) return
        lastSubmittedChatText = submittedText
        onSendMessage(submittedText, replyTarget)
        onClearReply()
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }
    Column(
        modifier = modifier
            .offset(y = if (isChatInputFocused) 8.dp else 0.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(CartoonSurface)
            .border(1.dp, CartoonBorder, RoundedCornerShape(24.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WatchPartyVoiceControls(
                state = voiceCallState,
                onToggleMicrophone = onToggleVoiceMicrophone,
                onToggleSpeaker = onToggleVoiceSpeaker,
                fullWidth = true,
                modifier = Modifier.weight(2f)
            )
            WatchPartyAudioSettingsMenu(
                movieVolume = movieVolume,
                voiceVolume = voiceVolume,
                onMovieVolumeChange = onMovieVolumeChange,
                onVoiceVolumeChange = onVoiceVolumeChange,
                fullWidth = true,
                modifier = Modifier.weight(1f)
            )
        }
        replyTarget?.let { quoted ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CartoonSurfaceVariant)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WatchPartyReplyQuote(quoted.name, quoted.text, Modifier.weight(1f))
                Text("×", color = CartoonTextSecondary, fontSize = 20.sp, modifier = Modifier.clickable(onClick = onClearReply).padding(horizontal = 6.dp))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = chatText,
                onValueChange = {
                    lastSubmittedChatText = null
                    onChatTextChange(it)
                },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .heightIn(min = 48.dp, max = 120.dp)
                    .focusRequester(chatInputFocusRequester)
                    .onFocusChanged { isChatInputFocused = it.isFocused }
                    .onSizeChanged { textFieldHeightPx = it.height },
                singleLine = false,
                maxLines = 3,
                textStyle = TextStyle(
                    color = CartoonTextPrimary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Send
                ),
                keyboardActions = KeyboardActions(onSend = { submitChatMessage() }),
                placeholder = { Text("Ketik pesan...", color = CartoonTextSecondary, fontSize = 13.sp) },
                shape = RoundedCornerShape(18.dp),
                colors = partyFieldColors()
            )

            IconButton(
                onClick = { submitChatMessage() },
                enabled = chatText.isNotBlank(),
                modifier = Modifier
                    .width(48.dp)
                    .height(sendButtonHeight)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (chatText.isNotBlank()) CartoonOrange else CartoonSurfaceVariant)
                    .border(1.dp, if (chatText.isNotBlank()) CartoonOrange else CartoonBorder, RoundedCornerShape(18.dp))
            ) {
                Icon(
                    Icons.Default.Send,
                    contentDescription = "Kirim pesan",
                    tint = if (chatText.isNotBlank()) Color.Black else CartoonTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        PartyLobbyActionButton(
            label = actionLabel,
            enabled = actionEnabled,
            onClick = onRoomAction
        )
    }
}

@Composable
private fun partyFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = CartoonSurfaceVariant,
    unfocusedContainerColor = CartoonSurfaceVariant,
    focusedBorderColor = CartoonOrange,
    unfocusedBorderColor = CartoonBorder,
    focusedTextColor = CartoonTextPrimary,
    unfocusedTextColor = CartoonTextPrimary,
    focusedLabelColor = CartoonAmberLight,
    unfocusedLabelColor = CartoonTextSecondary,
    cursorColor = CartoonOrange
)

private fun formatRoomDate(timestamp: Long): String =
    SimpleDateFormat("dd MMM yyyy · HH:mm", Locale("id", "ID")).format(Date(timestamp))
