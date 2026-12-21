package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalStorageManager
import com.example.data.local.UserProfile
import com.example.data.model.ContinueWatchingItem
import com.example.data.model.Cinema3DQuality
import com.example.data.model.GENRE_NAME_TO_ID
import com.example.data.model.HomeResult
import com.example.data.model.MovieItem
import com.example.data.party.WatchPartyMessage
import com.example.data.party.WatchPartyParticipant
import com.example.data.party.WatchPartyRepository
import com.example.data.party.WatchPartyRoom
import com.example.data.party.WatchPartyVoiceUiState
import com.example.data.party.LiveKitVoiceCallManager
import com.example.data.repository.MovieRepository
import com.example.data.repository.Server6Repository
import com.example.ui.util.AppLanguage
import com.example.ui.util.getStrings
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.File

private const val GENRE_RESULTS_LIMIT = 150
private const val TMDB_PAGE_SIZE = 20
private const val WATCH_PARTY_SYNC_INTERVAL_MS = 10_000L
private const val WATCH_PARTY_3D_SYNC_INTERVAL_MS = 2_500L

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(val homeResult: HomeResult) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Searching(val results: List<MovieItem>, val completed: Int, val total: Int) : SearchUiState
    data class Success(val results: List<MovieItem>) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

sealed interface CategoryUiState {
    data object Loading : CategoryUiState
    data class Success(
        val filter: String,
        val items: List<MovieItem>,
        val page: Int = 1,
        val totalPages: Int = 1,
        val isLoadingMore: Boolean = false
    ) : CategoryUiState
    data class Error(val message: String) : CategoryUiState
}

data class PlayerState(
    val movie: MovieItem,
    val selectedServerName: String, // e.g. "Server 1", "Server 2"
    val streamUrl: String,
    val availableServers: Map<String, String>,
    val currentSeason: Int = 1,
    val currentEpisode: Int = 1,
    val totalSeasons: Int = 1,
    val isLoadingWebPage: Boolean = true,
    val webProgress: Int = 0,
    val blockedAdsCount: Int = 0,
    val initialPositionSec: Float = 0f,
    val server6ErrorMessage: String? = null
)

data class WatchPartyUiState(
    val isVisible: Boolean = false,
    val username: String = "",
    val avatarType: String = "fox",
    val avatarData: String = "",
    val showProfileDialog: Boolean = false,
    val isUploadingProfile: Boolean = false,
    val showUsernameDialog: Boolean = false,
    val selectedMovie: MovieItem? = null,
    val publicRooms: List<WatchPartyRoom> = emptyList(),
    val pendingJoinRoom: WatchPartyRoom? = null,
    val currentRoom: WatchPartyRoom? = null,
    val hostPrivateRoomPassword: String? = null,
    val participants: List<WatchPartyParticipant> = emptyList(),
    val messages: List<WatchPartyMessage> = emptyList(),
    val messagesLoaded: Boolean = false,
    val roomEvents: List<WatchPartyMessage> = emptyList(),
    val selectedRoomTab: String = "participants",
    val currentUserId: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val voiceCall: WatchPartyVoiceUiState = WatchPartyVoiceUiState(),
    val movieVolume: Float = 100f,
    val voiceVolume: Float = 200f
)

enum class ScreenTab {
    HOME,
    CATEGORIES,
    SEARCH,
    FAVORITES,
    SETTINGS,
    PLAYER,
    HISTORY
}

data class MainUiState(
    val currentTab: ScreenTab = ScreenTab.HOME,
    val homeState: HomeUiState = HomeUiState.Loading,
    val searchState: SearchUiState = SearchUiState.Idle,
    val categoryState: CategoryUiState = CategoryUiState.Loading,
    val activeCategoryFilter: String = "genres", // genres, genre key, popular, top_rated, now_playing, upcoming
    val searchQuery: String = "",
    val activePlayerState: PlayerState? = null,
    val selectedDetailMovie: MovieItem? = null,
    val relatedMovies: List<MovieItem> = emptyList(),
    val isLoadingCast: Boolean = false,
    val loadingSeasonEpisodes: Int? = null,
    val currentLanguage: AppLanguage = AppLanguage.ID,
    val cinema3DQuality: Cinema3DQuality = Cinema3DQuality.MEDIUM,
    val userProfile: UserProfile = UserProfile(),
    val watchHistory: List<MovieItem> = emptyList(),
    val continueWatchingList: List<ContinueWatchingItem> = emptyList(),
    val favorites: List<MovieItem> = emptyList(),
    val isEditProfileDialogVisible: Boolean = false,
    val isOnboardingCompleted: Boolean = true,
    val isInPipMode: Boolean = false,
    val watchParty: WatchPartyUiState = WatchPartyUiState()
)

class MainViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: MovieRepository = MovieRepository(application)
    private val server6Repository = Server6Repository()
    private val storageManager: LocalStorageManager = LocalStorageManager(application)
    private val watchPartyRepository = WatchPartyRepository(application)
    private val partyPreferences = application.getSharedPreferences("watch_party", 0)
    private var publicRoomsListener: ListenerRegistration? = null
    private var roomListener: ListenerRegistration? = null
    private var participantsListener: ListenerRegistration? = null
    private var messagesListener: ListenerRegistration? = null
    private var lastStartedRoomId: String? = null
    private var lastPartySyncMillis = 0L
    private var lastPersistedVoiceState: String? = null
    private val watchPartyPlaybackMutex = Mutex()

    private val _uiState = MutableStateFlow(
        MainUiState(
            userProfile = storageManager.userProfileFlow.value,
            watchHistory = storageManager.historyFlow.value,
            continueWatchingList = storageManager.continueWatchingFlow.value,
            favorites = storageManager.favoritesFlow.value,
            isOnboardingCompleted = storageManager.isOnboardingCompleted(),
            cinema3DQuality = storageManager.getCinema3DQuality(),
            watchParty = WatchPartyUiState(
                username = storageManager.userProfileFlow.value.name.take(24),
                avatarType = storageManager.userProfileFlow.value.avatarType
            )
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()
    private val voiceCallManager = LiveKitVoiceCallManager(application) { voiceState ->
        _uiState.update { current ->
            current.copy(watchParty = current.watchParty.copy(voiceCall = voiceState))
        }
        val room = _uiState.value.watchParty.currentRoom
        val participantVoiceState = when {
            !voiceState.isInCall -> "offline"
            !voiceState.isMicMuted -> "mic"
            voiceState.voiceAudioEnabled -> "listening"
            else -> "muted"
        }
        if (room != null && participantVoiceState != lastPersistedVoiceState) {
            lastPersistedVoiceState = participantVoiceState
            viewModelScope.launch {
                runCatching {
                    watchPartyRepository.updateParticipantVoiceState(room.id, participantVoiceState)
                }.onFailure { error ->
                    if (participantVoiceState != "offline") {
                        setWatchPartyError(error.localizedMessage ?: "Status voice gagal diperbarui.")
                    }
                }
            }
        }
    }

    private val _isPlayerActive = MutableStateFlow(false)
    val isPlayerActive: StateFlow<Boolean> = _isPlayerActive.asStateFlow()

    private val _isHomeRefreshing = MutableStateFlow(false)
    val isHomeRefreshing: StateFlow<Boolean> = _isHomeRefreshing.asStateFlow()

    private val _isCategoryRefreshing = MutableStateFlow(false)
    val isCategoryRefreshing: StateFlow<Boolean> = _isCategoryRefreshing.asStateFlow()

    private val _isSearchRefreshing = MutableStateFlow(false)
    val isSearchRefreshing: StateFlow<Boolean> = _isSearchRefreshing.asStateFlow()

    fun setPlayerActive(active: Boolean) {
        _isPlayerActive.update { active }
    }

    fun setPipMode(inPipMode: Boolean) {
        _uiState.update { it.copy(isInPipMode = inPipMode) }
    }

    private var searchJob: Job? = null
    private var relatedMoviesJob: Job? = null

    init {
        // Collect reactive state flows from LocalStorageManager
        viewModelScope.launch {
            storageManager.isOnboardingCompletedFlow.collect { completed ->
                _uiState.update { it.copy(isOnboardingCompleted = completed) }
            }
        }
        viewModelScope.launch {
            storageManager.userProfileFlow.collect { profile ->
                val partyProfile = syncWatchPartyProfile(profile)
                updateCurrentRoomProfile(partyProfile.username, partyProfile.avatarType, partyProfile.avatarData)
            }
        }
        viewModelScope.launch {
            storageManager.historyFlow.collect { history ->
                _uiState.update { it.copy(watchHistory = history) }
            }
        }
        viewModelScope.launch {
            storageManager.continueWatchingFlow.collect { continueList ->
                _uiState.update { it.copy(continueWatchingList = continueList) }
            }
        }
        viewModelScope.launch {
            storageManager.favoritesFlow.collect { favs ->
                _uiState.update { it.copy(favorites = favs) }
            }
        }

        loadHomeData()
        loadCategoryData("popular")
        initializeWatchParty()
    }

    private fun initializeWatchParty() {
        viewModelScope.launch {
            runCatching { watchPartyRepository.ensureSignedIn() }
                .onSuccess { uid ->
                    _uiState.update { it.copy(watchParty = it.watchParty.copy(currentUserId = uid)) }
                    if (_uiState.value.watchParty.isVisible) startPublicRoomsListener()
                }
                .onFailure { setWatchPartyError(it.localizedMessage ?: "Tidak dapat terhubung ke Firebase.") }
        }
    }

    private fun startPublicRoomsListener() {
        if (publicRoomsListener != null
            || _uiState.value.watchParty.currentRoom != null
            || _uiState.value.watchParty.currentUserId.isBlank()
        ) return
        publicRoomsListener = watchPartyRepository.listenPublicRooms(
            onRooms = { rooms ->
                _uiState.update { it.copy(watchParty = it.watchParty.copy(publicRooms = rooms)) }
            },
            onError = ::setWatchPartyError
        )
    }

    private fun stopPublicRoomsListener() {
        publicRoomsListener?.remove()
        publicRoomsListener = null
    }

    fun openWatchParty(movie: MovieItem? = null) {
        startPublicRoomsListener()
        _uiState.update { current ->
            current.copy(
                watchParty = current.watchParty.copy(
                    isVisible = true,
                    selectedMovie = movie,
                    showUsernameDialog = current.watchParty.username.isBlank(),
                    error = null
                )
            )
        }
    }

    fun closeWatchParty() {
        stopPublicRoomsListener()
        _uiState.update { it.copy(watchParty = it.watchParty.copy(isVisible = false, showUsernameDialog = false)) }
    }

    fun saveWatchPartyUsername(username: String) {
        val cleanName = username.trim().take(24)
        if (cleanName.isBlank()) return
        val profile = storageManager.userProfileFlow.value
        storageManager.saveProfile(cleanName, profile.avatarType, profile.customAvatarPath)
        partyPreferences.edit().putString("username", cleanName).apply()
        _uiState.update {
            it.copy(watchParty = it.watchParty.copy(username = cleanName, showUsernameDialog = false, error = null))
        }
        updateCurrentRoomProfile(cleanName, _uiState.value.watchParty.avatarType, _uiState.value.watchParty.avatarData)
    }

    fun showWatchPartyProfileSettings() {
        _uiState.update { it.copy(watchParty = it.watchParty.copy(showProfileDialog = true)) }
    }

    fun dismissWatchPartyProfileSettings() {
        _uiState.update { it.copy(watchParty = it.watchParty.copy(showProfileDialog = false)) }
    }

    fun saveWatchPartyProfile(name: String, avatarType: String, photoUri: Uri?) {
        val cleanName = name.trim().take(24)
        if (cleanName.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(watchParty = it.watchParty.copy(isUploadingProfile = photoUri != null, error = null)) }
            val result = runCatching {
                val currentProfile = _uiState.value.userProfile
                val effectiveAvatarType = if (photoUri != null) "custom" else avatarType
                val customAvatarPath = if (photoUri != null) {
                    storageManager.saveCustomAvatarFromUri(photoUri)
                        ?: error("Foto profil tidak dapat disimpan.")
                } else {
                    currentProfile.customAvatarPath
                }
                val avatarData = when {
                    photoUri != null -> watchPartyRepository.compressProfilePhoto(photoUri)
                    effectiveAvatarType == "custom" -> _uiState.value.watchParty.avatarData.ifBlank {
                        loadProfileAvatarData(UserProfile(cleanName, effectiveAvatarType, customAvatarPath))
                    }
                    else -> ""
                }
                storageManager.saveProfile(cleanName, effectiveAvatarType, customAvatarPath)
                partyPreferences.edit()
                    .putString("username", cleanName)
                    .putString("avatar_type", effectiveAvatarType)
                    .putString("avatar_data", avatarData)
                    .apply()
                val updatedState = _uiState.value.watchParty.copy(
                    username = cleanName,
                    avatarType = effectiveAvatarType,
                    avatarData = avatarData,
                    showProfileDialog = false,
                    isUploadingProfile = false,
                    showUsernameDialog = false
                )
                _uiState.update { it.copy(watchParty = updatedState) }
                updateCurrentRoomProfile(cleanName, effectiveAvatarType, avatarData)
            }
            result.onFailure { error ->
                _uiState.update {
                    it.copy(watchParty = it.watchParty.copy(
                        isUploadingProfile = false,
                        error = error.localizedMessage ?: "Profil gagal disimpan."
                    ))
                }
            }
        }
    }

    private suspend fun loadProfileAvatarData(profile: UserProfile): String {
        if (profile.avatarType != "custom") return ""
        val path = profile.customAvatarPath ?: return ""
        return withContext(Dispatchers.IO) {
            runCatching {
                watchPartyRepository.compressProfilePhoto(Uri.fromFile(File(path)))
            }.getOrDefault("")
        }
    }

    private suspend fun syncWatchPartyProfile(profile: UserProfile): WatchPartyUiState {
        val cleanName = profile.name.trim().take(24).ifBlank { "Cartoon Fan" }
        val avatarData = loadProfileAvatarData(profile)
        partyPreferences.edit()
            .putString("username", cleanName)
            .putString("avatar_type", profile.avatarType)
            .putString("avatar_data", avatarData)
            .apply()
        _uiState.update { current ->
            current.copy(
                userProfile = profile,
                watchParty = current.watchParty.copy(
                    username = cleanName,
                    avatarType = profile.avatarType,
                    avatarData = avatarData,
                    showUsernameDialog = false
                )
            )
        }
        return _uiState.value.watchParty
    }

    private fun updateCurrentRoomProfile(name: String, avatarType: String, avatarData: String) {
        val room = _uiState.value.watchParty.currentRoom ?: return
        viewModelScope.launch {
            runCatching { watchPartyRepository.updateParticipantProfile(room, name, avatarType, avatarData) }
                .onFailure { setWatchPartyError(it.localizedMessage ?: "Profil room gagal diperbarui.") }
        }
    }

    fun dismissWatchPartyUsernameDialog() {
        _uiState.update { it.copy(watchParty = it.watchParty.copy(showUsernameDialog = false)) }
    }

    fun selectWatchPartyMovie(movie: MovieItem) {
        if (movie.isUpcomingOrComingSoon) {
            _uiState.update {
                it.copy(watchParty = it.watchParty.copy(
                    selectedMovie = null,
                    isLoading = false,
                    error = "Film atau series yang coming soon tidak bisa dibuatkan room."
                ))
            }
            return
        }

        _uiState.update {
            it.copy(watchParty = it.watchParty.copy(selectedMovie = null, isLoading = true, error = null))
        }
        viewModelScope.launch {
            repository.getMovieDetail(
                id = movie.idString,
                type = if (movie.isTv) "tv" else "movie"
            ).onSuccess { details ->
                val verifiedMovie = details.copy(
                    posterUrl = movie.posterUrl ?: details.posterUrl,
                    backdropUrl = movie.backdropUrl ?: details.backdropUrl
                )
                val isComingSoon = verifiedMovie.isUpcomingOrComingSoon
                _uiState.update {
                    it.copy(watchParty = it.watchParty.copy(
                        selectedMovie = verifiedMovie.takeUnless { isComingSoon },
                        isLoading = false,
                        error = if (isComingSoon) "Film atau series yang coming soon tidak bisa dibuatkan room." else null
                    ))
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(watchParty = it.watchParty.copy(
                        selectedMovie = null,
                        isLoading = false,
                        error = error.localizedMessage ?: "Status tayang film tidak dapat diverifikasi. Coba lagi."
                    ))
                }
            }
        }
    }

    fun clearWatchPartyMovie() {
        _uiState.update { it.copy(watchParty = it.watchParty.copy(selectedMovie = null)) }
    }

    fun searchWatchPartyMovies(query: String) = onSearchQueryChanged(query)

    fun setWatchPartyRoomTab(tab: String) {
        _uiState.update { it.copy(watchParty = it.watchParty.copy(selectedRoomTab = tab)) }
    }

    fun selectWatchPartyCinemaSeat(seatId: String?) {
        val room = _uiState.value.watchParty.currentRoom ?: return
        if (!room.cinema3dEnabled) return
        viewModelScope.launch {
            runCatching {
                watchPartyRepository.assignCinemaSeat(room.id, seatId)
            }.onFailure {
                setWatchPartyError(it.localizedMessage ?: "Kursi bioskop gagal dipilih.")
            }
        }
    }

    fun createWatchPartyRoom(
        movie: MovieItem,
        roomName: String,
        isPrivate: Boolean,
        privatePassword: String,
        maxParticipants: Int = 50,
        cinema3dEnabled: Boolean = false
    ) {
        if (movie.isUpcomingOrComingSoon) {
            _uiState.update {
                it.copy(watchParty = it.watchParty.copy(
                    selectedMovie = null,
                    error = "Film atau series yang coming soon tidak bisa dibuatkan room."
                ))
            }
            return
        }
        val name = _uiState.value.watchParty.username
        if (name.isBlank()) {
            _uiState.update { it.copy(watchParty = it.watchParty.copy(showUsernameDialog = true)) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(watchParty = it.watchParty.copy(isLoading = true, error = null)) }
            runCatching {
                val profile = syncWatchPartyProfile(storageManager.userProfileFlow.value)
                watchPartyRepository.createRoom(
                    movie,
                    roomName,
                    if (isPrivate) "private" else "public",
                    profile.username,
                    profile.avatarType,
                    profile.avatarData,
                    privatePassword,
                    maxParticipants,
                    cinema3dEnabled
                )
            }.onSuccess { room ->
                observeWatchPartyRoom(room)
                _uiState.update {
                    it.copy(watchParty = it.watchParty.copy(
                        hostPrivateRoomPassword = privatePassword.takeIf { isPrivate }
                    ))
                }
            }
                .onFailure { setWatchPartyError(watchPartyErrorMessage(it, "Room gagal dibuat.")) }
            _uiState.update { it.copy(watchParty = it.watchParty.copy(isLoading = false)) }
        }
    }

    fun joinWatchPartyRoom(room: WatchPartyRoom) = joinWatchPartyRoom(room.id)

    fun joinWatchPartyRoom(code: String) {
        val name = _uiState.value.watchParty.username
        if (name.isBlank()) {
            _uiState.update { it.copy(watchParty = it.watchParty.copy(showUsernameDialog = true)) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(watchParty = it.watchParty.copy(isLoading = true, error = null)) }
            runCatching { watchPartyRepository.getRoom(code) ?: error("Room tidak ditemukan.") }
                .onSuccess { room ->
                    if (room.requiresPassword) {
                        _uiState.update {
                            it.copy(watchParty = it.watchParty.copy(
                                isLoading = false,
                                pendingJoinRoom = room,
                                error = null
                            ))
                        }
                    } else {
                        joinWatchPartyRoom(room, "")
                    }
                }
                .onFailure {
                    setWatchPartyError(watchPartyErrorMessage(it, "Tidak dapat bergabung ke room."))
                    _uiState.update { current -> current.copy(watchParty = current.watchParty.copy(isLoading = false)) }
                }
        }
    }

    fun submitWatchPartyPassword(password: String) {
        val room = _uiState.value.watchParty.pendingJoinRoom ?: return
        viewModelScope.launch { joinWatchPartyRoom(room, password) }
    }

    fun cancelWatchPartyPassword() {
        _uiState.update { it.copy(watchParty = it.watchParty.copy(pendingJoinRoom = null, error = null)) }
    }

    private suspend fun joinWatchPartyRoom(room: WatchPartyRoom, password: String) {
        val state = _uiState.value.watchParty
        _uiState.update { it.copy(watchParty = it.watchParty.copy(isLoading = true, error = null)) }
        runCatching {
            val profile = syncWatchPartyProfile(storageManager.userProfileFlow.value)
            watchPartyRepository.joinRoom(room.code, profile.username, profile.avatarType, profile.avatarData, password)
        }.onSuccess { joinedRoom ->
            _uiState.update {
                it.copy(watchParty = it.watchParty.copy(
                    pendingJoinRoom = null,
                    hostPrivateRoomPassword = null,
                    isLoading = false,
                    error = null
                ))
            }
            observeWatchPartyRoom(joinedRoom)
        }.onFailure { error ->
            _uiState.update {
                it.copy(watchParty = it.watchParty.copy(
                    isLoading = false,
                    error = watchPartyErrorMessage(error, "Tidak dapat bergabung ke room.")
                ))
            }
        }
    }

    private fun observeWatchPartyRoom(room: WatchPartyRoom) {
        stopPublicRoomsListener()
        roomListener?.remove()
        participantsListener?.remove()
        messagesListener?.remove()
        lastStartedRoomId = null
        _uiState.update {
            it.copy(watchParty = it.watchParty.copy(
                currentRoom = room,
                participants = emptyList(),
                messages = emptyList(),
                messagesLoaded = false,
                roomEvents = emptyList(),
                selectedRoomTab = "participants",
                error = null
            ))
        }
        roomListener = watchPartyRepository.listenRoom(room.id, { updatedRoom ->
            if (updatedRoom == null) {
                val closedRoom = _uiState.value.watchParty.currentRoom
                voiceCallManager.leave()
                roomListener?.remove()
                participantsListener?.remove()
                messagesListener?.remove()
                roomListener = null
                participantsListener = null
                messagesListener = null
                lastStartedRoomId = null
                val isHost = closedRoom?.hostUid == _uiState.value.watchParty.currentUserId
                _uiState.update { current ->
                    current.copy(
                        activePlayerState = if (isHost) current.activePlayerState else null,
                        currentTab = ScreenTab.HOME,
                        watchParty = current.watchParty.copy(
                            isVisible = !isHost,
                            currentRoom = null,
                            hostPrivateRoomPassword = null,
                            participants = emptyList(),
                            messages = emptyList(),
                            messagesLoaded = false,
                            roomEvents = emptyList(),
                            error = if (isHost) null else "Host keluar, room ditutup."
                        )
                    )
                }
                if (closedRoom != null && !isHost) {
                    viewModelScope.launch { runCatching { watchPartyRepository.leaveRoom(closedRoom) } }
                    startPublicRoomsListener()
                }
            } else {
                _uiState.update { it.copy(watchParty = it.watchParty.copy(currentRoom = updatedRoom)) }
                if (updatedRoom.status == "watching" && lastStartedRoomId != updatedRoom.id) {
                    lastStartedRoomId = updatedRoom.id
                    playMovie(
                        updatedRoom.movie.toMovieItem(),
                        season = updatedRoom.currentSeason,
                        episode = updatedRoom.currentEpisode,
                        initialPositionSec = updatedRoom.playbackPosition.toFloat()
                    )
                }
            }
        }, ::setWatchPartyError)
        var previousParticipants: Map<String, WatchPartyParticipant>? = null
        participantsListener = watchPartyRepository.listenParticipants(room.id) { participants ->
            val previous = previousParticipants
            previousParticipants = participants.associateBy { it.id }
            val events = previous?.let { previousById ->
                val joined = participants.filter { it.id !in previousById }
                val left = previousById.values.filter { old -> participants.none { it.id == old.id } }
                joined.map { "${it.name} bergabung ke room" } +
                    left.map { "${it.name} keluar dari room" }
            }.orEmpty()
            if (room.hostUid == _uiState.value.watchParty.currentUserId && events.isNotEmpty()) {
                viewModelScope.launch {
                    events.forEach { event ->
                        runCatching { watchPartyRepository.sendSystemMessage(room.id, event) }
                            .onFailure { setWatchPartyError(it.localizedMessage ?: "Pemberitahuan room gagal dikirim.") }
                    }
                }
            }
            _uiState.update { current ->
                current.copy(watchParty = current.watchParty.copy(
                    participants = participants
                ))
            }
        }
        var previousMessagesById: Map<String, WatchPartyMessage>? = null
        messagesListener = watchPartyRepository.listenMessages(room.id) { messages ->
            val previousMessages = previousMessagesById
            val currentMessagesById = messages.associateBy { it.id }
            val participantsById = _uiState.value.watchParty.participants.associateBy { it.id }
            val currentUserId = _uiState.value.watchParty.currentUserId
            val reactionNotifications = if (previousMessages == null) {
                emptyList()
            } else {
                messages.flatMap { message ->
                    val oldMessage = previousMessages[message.id] ?: return@flatMap emptyList()
                    message.reactions.mapNotNull { (reactorId, emoji) ->
                        if (oldMessage.reactions[reactorId] == emoji) return@mapNotNull null
                        val timestamp = System.currentTimeMillis()
                        val reactor = participantsById[reactorId]
                        val actorName = if (reactorId == currentUserId) "Anda" else reactor?.name ?: "Pengguna"
                        WatchPartyMessage(
                            id = "reaction-${message.id}-$reactorId-$timestamp",
                            name = actorName,
                            text = "$actorName memberikan reaksi $emoji pada: ${message.text.take(70)}",
                            sentAt = timestamp,
                            senderId = reactorId,
                            avatarType = reactor?.avatarType ?: "fox",
                            isSystem = true,
                            isReactionNotification = true
                        )
                    }
                }
            }
            previousMessagesById = currentMessagesById
            _uiState.update { current ->
                current.copy(watchParty = current.watchParty.copy(
                    messages = messages,
                    messagesLoaded = true,
                    roomEvents = (current.watchParty.roomEvents + reactionNotifications).takeLast(50)
                ))
            }
        }
    }

    fun startWatchParty(season: Int = 1, episode: Int = 1) {
        val room = _uiState.value.watchParty.currentRoom ?: return
        if (room.hostUid != _uiState.value.watchParty.currentUserId) return
        lastPartySyncMillis = System.currentTimeMillis()
        val safeSeason = season.coerceAtLeast(1)
        val safeEpisode = episode.coerceAtLeast(1)
        viewModelScope.launch {
            runCatching { watchPartyRepository.startRoom(room.id, safeSeason, safeEpisode) }
                .onFailure { setWatchPartyError(it.localizedMessage ?: "Tidak dapat memulai nobar.") }
        }
    }

    fun selectWatchPartyEpisode(season: Int, episode: Int) {
        val room = _uiState.value.watchParty.currentRoom ?: return
        if (room.hostUid != _uiState.value.watchParty.currentUserId) return
        viewModelScope.launch {
            runCatching {
                watchPartyRepository.updateRoomSelection(room.id, season, episode)
            }.onFailure {
                setWatchPartyError(it.localizedMessage ?: "Season dan episode gagal disinkronkan.")
            }
        }
    }

    fun resumeWatchParty(season: Int = 1, episode: Int = 1) {
        val room = _uiState.value.watchParty.currentRoom ?: return
        if (room.status == "watching") {
            val safeSeason = season.coerceAtLeast(1)
            val safeEpisode = episode.coerceAtLeast(1)
            playMovie(
                room.movie.toMovieItem(),
                season = safeSeason,
                episode = safeEpisode,
                initialPositionSec = room.playbackPosition.toFloat()
            )
        }
    }

    fun sendWatchPartyMessage(text: String, replyTo: WatchPartyMessage? = null) {
        val state = _uiState.value.watchParty
        val room = state.currentRoom ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            runCatching {
                watchPartyRepository.sendMessage(room.id, state.username, state.avatarType, text, replyTo)
            }
                .onFailure { setWatchPartyError(it.localizedMessage ?: "Pesan gagal dikirim.") }
        }
    }

    fun setWatchPartyMessageReaction(messageId: String, emoji: String, reacted: Boolean) {
        val room = _uiState.value.watchParty.currentRoom ?: return
        viewModelScope.launch {
            runCatching { watchPartyRepository.setMessageReaction(room.id, messageId, emoji, reacted) }
                .onFailure { setWatchPartyError(it.localizedMessage ?: "Reaction gagal disimpan.") }
        }
    }

    fun startWatchPartyVoiceCall(withMicrophone: Boolean) {
        if (voiceCallManager.isConnecting) return
        if (voiceCallManager.isInCall) {
            if (withMicrophone && _uiState.value.watchParty.voiceCall.isMicMuted) {
                voiceCallManager.setMicrophoneMuted(false)
            } else if (!withMicrophone && !_uiState.value.watchParty.voiceCall.voiceAudioEnabled) {
                voiceCallManager.setVoiceAudioEnabled(true)
            }
            return
        }
        val state = _uiState.value.watchParty
        val room = state.currentRoom ?: return
        if (state.currentUserId.isBlank() || state.username.isBlank()) {
            setWatchPartyVoiceError("Profil nobar belum siap untuk voice call.")
            return
        }
        viewModelScope.launch {
            runCatching {
                voiceCallManager.join(
                    room.code.ifBlank { room.id },
                    state.currentUserId,
                    state.username,
                    publishMicrophone = withMicrophone
                )
            }.onFailure { error ->
                val message = error.localizedMessage ?: "Voice call gagal dimulai."
                voiceCallManager.setError(message)
                setWatchPartyError(message)
            }
        }
    }

    fun toggleWatchPartyMicrophone() {
        val voiceCall = _uiState.value.watchParty.voiceCall
        val muted = !voiceCall.isMicMuted
        voiceCallManager.setMicrophoneMuted(muted)
    }

    fun toggleWatchPartySpeaker() {
        val voiceCall = _uiState.value.watchParty.voiceCall
        voiceCallManager.setVoiceAudioEnabled(!voiceCall.voiceAudioEnabled)
    }

    fun setWatchPartyMovieVolume(volume: Float) {
        _uiState.update { current ->
            current.copy(watchParty = current.watchParty.copy(movieVolume = volume.coerceIn(0f, 100f)))
        }
    }

    fun setWatchPartyVoiceVolume(volume: Float) {
        val safeVolume = volume.coerceIn(0f, 200f)
        voiceCallManager.setPlaybackVolume(safeVolume.toInt())
        _uiState.update { current ->
            current.copy(watchParty = current.watchParty.copy(voiceVolume = safeVolume))
        }
    }

    fun setWatchPartyVoiceError(message: String) {
        voiceCallManager.setError(message)
        setWatchPartyError(message)
    }

    fun sendWatchPartyPlayback(
        action: String,
        positionSec: Float = 0f,
        seasonOverride: Int? = null,
        episodeOverride: Int? = null
    ) {
        val state = _uiState.value.watchParty
        val room = state.currentRoom ?: return
        if (room.hostUid != state.currentUserId) return
        val player = _uiState.value.activePlayerState
        val season = seasonOverride ?: player?.currentSeason ?: room.currentSeason
        val episode = episodeOverride ?: player?.currentEpisode ?: room.currentEpisode
        viewModelScope.launch {
            watchPartyPlaybackMutex.withLock {
                val latestParty = _uiState.value.watchParty
                val latestRoom = latestParty.currentRoom ?: return@withLock
                if (latestRoom.id != room.id || latestRoom.hostUid != latestParty.currentUserId) {
                    return@withLock
                }
                runCatching {
                    watchPartyRepository.sendPlayback(
                        latestRoom.id,
                        action,
                        positionSec.toDouble(),
                        season,
                        episode
                    )
                }.onFailure {
                    setWatchPartyError(it.localizedMessage ?: "Kontrol nobar gagal disinkronkan.")
                }
            }
        }
    }

    fun syncWatchPartyPosition(positionSec: Float, isPlaying: Boolean) {
        val now = System.currentTimeMillis()
        val state = _uiState.value.watchParty
        val room = state.currentRoom ?: return
        val syncIntervalMs = if (room.cinema3dEnabled) {
            WATCH_PARTY_3D_SYNC_INTERVAL_MS
        } else {
            WATCH_PARTY_SYNC_INTERVAL_MS
        }
        if (room.hostUid != state.currentUserId || room.status != "watching" || !isPlaying || now - lastPartySyncMillis < syncIntervalMs) return
        lastPartySyncMillis = now
        val selectedServer = _uiState.value.activePlayerState?.selectedServerName
        val action = if (selectedServer == "Server 4") {
            "sync"
        } else if (isPlaying) {
            "sync_play"
        } else {
            "sync_pause"
        }
        sendWatchPartyPlayback(action, positionSec)
    }

    fun leaveWatchParty() {
        voiceCallManager.leave()
        val room = _uiState.value.watchParty.currentRoom ?: run {
            closeWatchParty()
            return
        }
        viewModelScope.launch {
            runCatching { watchPartyRepository.leaveRoom(room) }
                .onFailure { setWatchPartyError(it.localizedMessage ?: "Gagal keluar dari room.") }
            roomListener?.remove()
            participantsListener?.remove()
            messagesListener?.remove()
            roomListener = null
            participantsListener = null
            messagesListener = null
            lastStartedRoomId = null
            _uiState.update {
                val isHost = room.hostUid == it.watchParty.currentUserId
                it.copy(
                    activePlayerState = null,
                    currentTab = ScreenTab.HOME,
                    watchParty = it.watchParty.copy(
                        isVisible = !isHost,
                        currentRoom = null,
                        hostPrivateRoomPassword = null,
                        participants = emptyList(),
                        messages = emptyList(),
                        messagesLoaded = false,
                        roomEvents = emptyList(),
                        error = null
                    )
                )
            }
            if (room.hostUid == _uiState.value.watchParty.currentUserId) stopPublicRoomsListener()
            else startPublicRoomsListener()
        }
    }

    private fun setWatchPartyError(message: String) {
        _uiState.update { it.copy(watchParty = it.watchParty.copy(error = message)) }
    }

    private fun watchPartyErrorMessage(error: Throwable, fallback: String): String =
        if (error is FirebaseFirestoreException && error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
            "Izin Firestore ditolak. Deploy firestore.rules terbaru ke Firebase project aplikasi."
        } else {
            error.localizedMessage ?: fallback
        }

    override fun onCleared() {
        publicRoomsListener?.remove()
        roomListener?.remove()
        participantsListener?.remove()
        messagesListener?.remove()
        voiceCallManager.destroy()
        super.onCleared()
    }

    fun setLanguage(language: AppLanguage) {
        _uiState.update { it.copy(currentLanguage = language) }
    }

    fun setCinema3DQuality(quality: Cinema3DQuality) {
        storageManager.saveCinema3DQuality(quality)
        _uiState.update { it.copy(cinema3DQuality = quality) }
    }

    fun showEditProfileDialog() {
        _uiState.update { it.copy(isEditProfileDialogVisible = true) }
    }

    fun dismissEditProfileDialog() {
        _uiState.update { it.copy(isEditProfileDialogVisible = false) }
    }

    fun completeOnboarding(name: String, avatarType: String, customUri: android.net.Uri?) {
        var customPath: String? = null
        if (customUri != null) {
            customPath = storageManager.saveCustomAvatarFromUri(customUri)
        }
        val effectiveAvatarType = if (customPath != null) "custom" else avatarType
        storageManager.saveProfile(name, effectiveAvatarType, customPath)
        storageManager.setOnboardingCompleted(true)
    }

    fun updateProfile(name: String, avatarType: String, customUri: android.net.Uri? = null) {
        var customPath: String? = null
        if (customUri != null) {
            customPath = storageManager.saveCustomAvatarFromUri(customUri)
        }
        val effectiveAvatarType = if (customPath != null) "custom" else avatarType
        storageManager.saveProfile(name, effectiveAvatarType, customPath)
        _uiState.update { it.copy(isEditProfileDialogVisible = false) }
    }

    fun toggleFavorite(movie: MovieItem) {
        storageManager.toggleFavorite(movie)
    }

    fun isMovieFavorite(movie: MovieItem): Boolean {
        return storageManager.isFavorite(movie)
    }

    private fun sanitizeErrorMessage(error: Throwable?): String {
        val currentLang = _uiState.value.currentLanguage
        val strings = getStrings(currentLang)
        return strings.connectionErrorMessage
    }

    fun loadHomeData(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            // Only show full loading screen if we don't already have success data
            if (_uiState.value.homeState !is HomeUiState.Success || forceRefresh) {
                if (forceRefresh && _uiState.value.homeState is HomeUiState.Success) {
                    _isHomeRefreshing.value = true
                } else {
                    _uiState.update { it.copy(homeState = HomeUiState.Loading) }
                }
            }
            repository.getHome(forceRefresh = forceRefresh)
                .onSuccess { homeResult ->
                    _uiState.update { it.copy(homeState = HomeUiState.Success(homeResult)) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            homeState = HomeUiState.Error(
                                sanitizeErrorMessage(error)
                            )
                        )
                    }
                }
            _isHomeRefreshing.value = false
        }
    }

    fun selectCategoryFilter(filter: String) {
        if (filter == "genres") {
            _uiState.update {
                it.copy(
                    activeCategoryFilter = filter,
                    currentTab = ScreenTab.CATEGORIES
                )
            }
            return
        }
        if (_uiState.value.activeCategoryFilter == filter && _uiState.value.categoryState is CategoryUiState.Success) {
            _uiState.update { it.copy(currentTab = ScreenTab.CATEGORIES) }
            return
        }
        _uiState.update {
            it.copy(
                activeCategoryFilter = filter,
                currentTab = ScreenTab.CATEGORIES
            )
        }
        loadCategoryData(filter)
    }

    fun loadCategoryData(filter: String, page: Int = 1, forceRefresh: Boolean = false) {
        viewModelScope.launch {
            val currentCategoryState = _uiState.value.categoryState
            if (page > 1) {
                val currentSuccess = currentCategoryState as? CategoryUiState.Success ?: return@launch
                if (currentSuccess.filter != filter || currentSuccess.isLoadingMore || currentSuccess.page >= currentSuccess.totalPages) {
                    return@launch
                }
                _uiState.update { state ->
                    val success = state.categoryState as? CategoryUiState.Success
                    if (success?.filter == filter) {
                        state.copy(categoryState = success.copy(isLoadingMore = true))
                    } else {
                        state
                    }
                }
            }
            val categoryNeedsLoading = currentCategoryState !is CategoryUiState.Success ||
                currentCategoryState.filter != filter || forceRefresh
            if (page == 1 && categoryNeedsLoading) {
                if (forceRefresh && _uiState.value.categoryState is CategoryUiState.Success) {
                    _isCategoryRefreshing.value = true
                } else {
                    _uiState.update { it.copy(categoryState = CategoryUiState.Loading) }
                }
            }
            repository.getMoviesByFilter(filter = filter, page = page, forceRefresh = forceRefresh)
                .onSuccess { moviesResult ->
                    _uiState.update {
                        if (it.activeCategoryFilter != filter) return@update it
                        val previous = it.categoryState as? CategoryUiState.Success
                        val previousForFilter = previous?.takeIf { state -> state.filter == filter }
                        val items = moviesResult.results ?: emptyList()
                            val isGenreFilter = GENRE_NAME_TO_ID.containsKey(filter.lowercase())
                            val accumulatedItems = if (page > 1 && previousForFilter != null) {
                                (previousForFilter.items + items).distinctBy { movie -> movie.idString }
                            } else {
                                items
                            }
                            val pageLimit = (GENRE_RESULTS_LIMIT + TMDB_PAGE_SIZE - 1) / TMDB_PAGE_SIZE
                        it.copy(categoryState = CategoryUiState.Success(
                            filter = filter,
                                items = if (isGenreFilter) accumulatedItems.take(GENRE_RESULTS_LIMIT) else accumulatedItems,
                            page = moviesResult.page ?: page,
                                totalPages = if (isGenreFilter) {
                                    minOf(moviesResult.totalPages ?: page, pageLimit)
                                } else {
                                    moviesResult.totalPages ?: page
                                },
                            isLoadingMore = false
                        ))
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        if (it.activeCategoryFilter != filter) return@update it
                        val previous = (it.categoryState as? CategoryUiState.Success)
                            ?.takeIf { state -> state.filter == filter }
                        if (page > 1 && previous != null) {
                            it.copy(categoryState = previous.copy(isLoadingMore = false))
                        } else {
                            if (page > 1) it else it.copy(categoryState = CategoryUiState.Error(sanitizeErrorMessage(error)))
                        }
                    }
                }
            _isCategoryRefreshing.value = false
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, searchState = SearchUiState.Idle) }
        searchJob?.cancel()

        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) {
            _uiState.update { it.copy(searchState = SearchUiState.Idle) }
            return
        }

        searchJob = viewModelScope.launch {
            delay(350)
            _uiState.update { it.copy(searchState = SearchUiState.Loading) }
            val queries = (listOf(cleanQuery) + cleanQuery.split(Regex("\\s+")))
                .filter { it.length >= 2 }
                .distinct()
                .take(4)
                .ifEmpty { listOf(cleanQuery) }
            val resultsByQuery = ConcurrentHashMap<String, List<MovieItem>>()
            val completedQueries = AtomicInteger(0)
            val failedQueries = AtomicInteger(0)
            val firstError = AtomicReference<String?>(null)

            coroutineScope {
                queries.map { searchTerm ->
                    launch {
                        repository.searchMovies(searchTerm)
                            .onSuccess { result -> resultsByQuery[searchTerm] = result.results.orEmpty() }
                            .onFailure { error ->
                                failedQueries.incrementAndGet()
                                firstError.compareAndSet(null, sanitizeErrorMessage(error))
                            }

                        val partialResults = queries
                            .flatMap { resultsByQuery[it].orEmpty() }
                            .distinctBy { item ->
                                "${item.idString.ifBlank { item.displayTitle.lowercase(Locale.ROOT) }}_${item.type.orEmpty()}"
                            }
                        val completed = completedQueries.incrementAndGet()
                        _uiState.update { current ->
                            if (current.searchQuery.trim() == cleanQuery) {
                                current.copy(
                                    searchState = SearchUiState.Searching(
                                        results = partialResults,
                                        completed = completed,
                                        total = queries.size
                                    )
                                )
                            } else {
                                current
                            }
                        }
                    }
                }.joinAll()
            }

            val allResults = queries
                .flatMap { resultsByQuery[it].orEmpty() }
                .distinctBy { item ->
                    "${item.idString.ifBlank { item.displayTitle.lowercase(Locale.ROOT) }}_${item.type.orEmpty()}"
                }
            _uiState.update { current ->
                if (current.searchQuery.trim() != cleanQuery) return@update current
                when {
                    allResults.isNotEmpty() -> current.copy(searchState = SearchUiState.Success(allResults))
                    failedQueries.get() == queries.size -> current.copy(
                        searchState = SearchUiState.Error(firstError.get() ?: "Pencarian gagal")
                    )
                    else -> current.copy(searchState = SearchUiState.Success(emptyList()))
                }
            }
        }
    }

    fun searchGenre(genre: String) {
        _uiState.update {
            it.copy(
                currentTab = ScreenTab.SEARCH,
                searchQuery = genre
            )
        }
        onSearchQueryChanged(genre)
    }

    fun navigateTo(tab: ScreenTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun openMovieDetail(movie: MovieItem) {
        relatedMoviesJob?.cancel()
        _uiState.update {
            it.copy(
                selectedDetailMovie = movie.copy(episodesBySeason = null),
                relatedMovies = emptyList(),
                isLoadingCast = true,
                loadingSeasonEpisodes = null
            )
        }

        val movieId = movie.idString
        if (movieId.isNotBlank()) {
            viewModelScope.launch {
                val typeStr = if (movie.isTv) "tv" else "movie"
                repository.getMovieDetail(id = movieId, type = typeStr)
                    .onSuccess { fullDetail ->
                        _uiState.update { current ->
                            if (current.selectedDetailMovie?.idString == movieId) {
                                val existing = current.selectedDetailMovie
                                val merged = existing.copy(
                                    cast = if (!fullDetail.cast.isNullOrEmpty()) fullDetail.cast else existing.cast,
                                    directors = fullDetail.directors ?: existing.directors,
                                    creators = fullDetail.creators ?: existing.creators,
                                    overview = fullDetail.overview?.takeIf { it.isNotBlank() } ?: existing.overview,
                                    tagline = fullDetail.tagline?.takeIf { it.isNotBlank() } ?: existing.tagline,
                                    streams = fullDetail.streams,
                                    rating = fullDetail.rating ?: existing.rating,
                                    ageRating = fullDetail.ageRating ?: existing.ageRating,
                                    genres = if (!fullDetail.genres.isNullOrEmpty()) fullDetail.genres else existing.genres,
                                    backdropUrl = fullDetail.backdropUrl?.takeIf { it.isNotBlank() } ?: existing.backdropUrl,
                                    posterUrl = fullDetail.posterUrl?.takeIf { it.isNotBlank() } ?: existing.posterUrl,
                                    similarMoviesList = fullDetail.similarMoviesList ?: existing.similarMoviesList,
                                    similarShowsList = fullDetail.similarShowsList ?: existing.similarShowsList,
                                    runtimeMinutes = fullDetail.runtimeMinutes ?: existing.runtimeMinutes,
                                    trailerUrl = fullDetail.trailerUrl ?: existing.trailerUrl,
                                    collectionId = fullDetail.collectionId ?: existing.collectionId,
                                    totalSeasons = fullDetail.totalSeasons ?: existing.totalSeasons,
                                    totalEpisodes = fullDetail.totalEpisodes ?: existing.totalEpisodes,
                                    seasonsList = fullDetail.seasonsList ?: existing.seasonsList,
                                    status = fullDetail.status ?: existing.status,
                                    episodesBySeason = existing.episodesBySeason
                                )
                                current.copy(selectedDetailMovie = merged, isLoadingCast = false)
                            } else {
                                current.copy(isLoadingCast = false)
                            }
                        }
                        if (_uiState.value.selectedDetailMovie?.idString == movieId) {
                            loadRelatedMovies(movie, movieId, fullDetail.collectionId)
                        }
                    }
                    .onFailure {
                        _uiState.update { current ->
                            if (current.selectedDetailMovie?.idString == movieId) {
                                current.copy(isLoadingCast = false)
                            } else {
                                current
                            }
                        }
                        if (_uiState.value.selectedDetailMovie?.idString == movieId) {
                            loadRelatedMovies(movie, movieId, null)
                        }
                    }
            }
        } else {
            _uiState.update { it.copy(isLoadingCast = false) }
            loadRelatedMovies(movie, movieId, null)
        }
    }

    fun closeMovieDetail() {
        relatedMoviesJob?.cancel()
        _uiState.update { it.copy(selectedDetailMovie = null, loadingSeasonEpisodes = null) }
    }

    private fun relatedTitleWords(title: String): List<String> = title
        .lowercase(Locale.ROOT)
        .split(Regex("[^\\p{L}\\p{N}]+"))
        .filter(String::isNotBlank)

    private fun loadRelatedMovies(movie: MovieItem, movieId: String, collectionId: Long?) {
        relatedMoviesJob?.cancel()
        relatedMoviesJob = viewModelScope.launch {
            val collectionMovies = collectionId
                ?.let { repository.getMovieCollectionMovies(it).getOrNull() }
                .orEmpty()
                .filter { it.idString != movieId }

            val searchTitles = listOfNotNull(movie.title, movie.originalTitle)
                .map(::relatedTitleWords)
                .filter { it.isNotEmpty() }
                .distinct()
            var titleMatches = emptyList<MovieItem>()
            if (collectionMovies.isEmpty() && searchTitles.isNotEmpty()) {
                val searchTerms = listOfNotNull(movie.title, movie.originalTitle).distinct()
                for (searchTerm in searchTerms) {
                    for (page in 1..3) {
                        val result = repository.searchMovies(searchTerm, page = page).getOrNull() ?: continue
                        titleMatches = result.results.orEmpty()
                            .filter { candidate ->
                                candidate.idString != movieId &&
                                    listOfNotNull(candidate.title, candidate.originalTitle)
                                        .map(::relatedTitleWords)
                                        .any { candidateWords ->
                                            searchTitles.any { titleWords ->
                                                candidateWords.size >= titleWords.size &&
                                                    candidateWords.take(titleWords.size) == titleWords
                                            }
                                        }
                            }
                            .distinctBy { it.idString }
                        if (titleMatches.isNotEmpty()) break
                    }
                    if (titleMatches.isNotEmpty()) break
                }
            }

            val related = (collectionMovies.ifEmpty { titleMatches }).take(20)
            _uiState.update { current ->
                if (current.selectedDetailMovie?.idString == movieId) {
                    current.copy(relatedMovies = related)
                } else {
                    current
                }
            }
        }
    }

    fun loadTvSeasonEpisodes(seriesId: String, seasonNumber: Int) {
        val selected = _uiState.value.selectedDetailMovie ?: return
        if (selected.idString != seriesId || selected.episodesBySeason?.containsKey(seasonNumber.toString()) == true) return

        _uiState.update { it.copy(loadingSeasonEpisodes = seasonNumber) }
        viewModelScope.launch {
            repository.getTvSeasonEpisodes(seriesId, seasonNumber)
                .onSuccess { episodes ->
                    _uiState.update { current ->
                        val movie = current.selectedDetailMovie
                        if (movie?.idString == seriesId) {
                            current.copy(
                                selectedDetailMovie = movie.copy(
                                    episodesBySeason = movie.episodesBySeason.orEmpty() + (seasonNumber.toString() to episodes)
                                ),
                                loadingSeasonEpisodes = current.loadingSeasonEpisodes.takeUnless { it == seasonNumber }
                            )
                        } else {
                            current.copy(loadingSeasonEpisodes = current.loadingSeasonEpisodes.takeUnless { it == seasonNumber })
                        }
                    }
                }
                .onFailure {
                    _uiState.update { current ->
                        current.copy(loadingSeasonEpisodes = current.loadingSeasonEpisodes.takeUnless { it == seasonNumber })
                    }
                }
        }
    }

    fun loadPlayerSeasonEpisodes(seasonNumber: Int) {
        val player = _uiState.value.activePlayerState ?: return
        val movie = player.movie
        if (!movie.isTv || movie.episodesBySeason?.containsKey(seasonNumber.toString()) == true) return

        _uiState.update { it.copy(loadingSeasonEpisodes = seasonNumber) }
        viewModelScope.launch {
            repository.getTvSeasonEpisodes(movie.idString, seasonNumber)
                .onSuccess { episodes ->
                    _uiState.update { current ->
                        val activePlayer = current.activePlayerState
                        if (activePlayer?.movie?.idString == movie.idString) {
                            current.copy(
                                activePlayerState = activePlayer.copy(
                                    movie = activePlayer.movie.copy(
                                        episodesBySeason = activePlayer.movie.episodesBySeason.orEmpty() +
                                            (seasonNumber.toString() to episodes)
                                    )
                                ),
                                loadingSeasonEpisodes = current.loadingSeasonEpisodes.takeUnless { it == seasonNumber }
                            )
                        } else current.copy(loadingSeasonEpisodes = current.loadingSeasonEpisodes.takeUnless { it == seasonNumber })
                    }
                }
                .onFailure {
                    _uiState.update { current ->
                        current.copy(loadingSeasonEpisodes = current.loadingSeasonEpisodes.takeUnless { it == seasonNumber })
                    }
                }
        }
    }

    fun playMovie(
        movie: MovieItem, 
        serverPreference: String? = null,
        initialPositionSec: Float = 0f,
        season: Int = 1,
        episode: Int = 1
    ) {
        // Automatically save to local watch history
        storageManager.addToHistory(movie)

        val totalSeasons = movie.getTotalSeasons()
        val servers = movie.getAvailableServers(season, episode)
        val preferredServer = serverPreference?.takeIf { servers.containsKey(it) }
            ?: if (servers.containsKey("Server 1")) "Server 1" else servers.keys.firstOrNull().orEmpty()

        val initialUrl = if (preferredServer == "Server 6") "about:blank" else servers[preferredServer] ?: ""

        val newPlayerState = PlayerState(
            movie = movie,
            selectedServerName = preferredServer,
            streamUrl = initialUrl,
            availableServers = servers,
            currentSeason = season,
            currentEpisode = episode,
            totalSeasons = totalSeasons,
            isLoadingWebPage = true,
            webProgress = 0,
            blockedAdsCount = 0,
            initialPositionSec = initialPositionSec
        )

        _uiState.update {
            it.copy(
                activePlayerState = newPlayerState,
                selectedDetailMovie = null,
                currentTab = ScreenTab.PLAYER
            )
        }
        if (preferredServer == "Server 6") loadServer6Url(movie, season, episode)
    }

    fun switchEpisode(season: Int, episode: Int) {
        val current = _uiState.value.activePlayerState ?: return
        val movie = current.movie
        val updatedServers = movie.getAvailableServers(season, episode)
        val serverName = if (updatedServers.containsKey(current.selectedServerName)) {
            current.selectedServerName
        } else {
            if (updatedServers.containsKey("Server 1")) "Server 1" else updatedServers.keys.firstOrNull().orEmpty()
        }
        val newUrl = if (serverName == "Server 6") current.streamUrl else updatedServers[serverName] ?: ""
        storageManager.updateContinueWatchingContext(movie, serverName, season, episode)
        val party = _uiState.value.watchParty
        val room = party.currentRoom
        if (room != null && room.hostUid == party.currentUserId && room.status == "watching") {
            sendWatchPartyPlayback("episode:$season:$episode", 0f, season, episode)
        }

        _uiState.update {
            it.copy(
                activePlayerState = current.copy(
                    currentSeason = season,
                    currentEpisode = episode,
                    availableServers = updatedServers,
                    selectedServerName = serverName,
                    streamUrl = newUrl,
                    isLoadingWebPage = true,
                    webProgress = 0,
                    initialPositionSec = 0f,
                    server6ErrorMessage = null
                )
            )
        }
        if (serverName == "Server 6") loadServer6Url(movie, season, episode)
    }

    fun playNextEpisode() {
        val current = _uiState.value.activePlayerState ?: return
        if (!current.movie.isTv) return
        val currentSeason = current.currentSeason
        val currentEpisode = current.currentEpisode
        val episodesInSeason = current.movie.getEpisodesForSeason(currentSeason).size

        if (currentEpisode < episodesInSeason) {
            switchEpisode(currentSeason, currentEpisode + 1)
        } else if (currentSeason < current.movie.getTotalSeasons()) {
            switchEpisode(currentSeason + 1, 1)
        }
    }

    fun playPrevEpisode() {
        val current = _uiState.value.activePlayerState ?: return
        if (!current.movie.isTv) return
        val currentSeason = current.currentSeason
        val currentEpisode = current.currentEpisode

        if (currentEpisode > 1) {
            switchEpisode(currentSeason, currentEpisode - 1)
        } else if (currentSeason > 1) {
            val prevSeasonEpisodes = current.movie.getEpisodesForSeason(currentSeason - 1).size
            switchEpisode(currentSeason - 1, prevSeasonEpisodes)
        }
    }

    fun updateWatchProgress(
        movie: MovieItem,
        positionSec: Float,
        durationSec: Float,
        serverName: String = "Server 1",
        season: Int = 1,
        episode: Int = 1
    ) {
        storageManager.saveContinueWatching(movie, positionSec, durationSec, serverName, season, episode)
    }

    fun removeContinueWatching(movie: MovieItem) {
        storageManager.removeContinueWatching(movie)
    }

    fun clearHistory() {
        storageManager.clearHistory()
    }

    fun removeFromHistory(movie: MovieItem) {
        storageManager.removeFromHistory(movie)
    }

    fun switchServer(serverName: String) {
        val current = _uiState.value.activePlayerState ?: return
        val newUrl = current.availableServers[serverName] ?: return
        storageManager.updateContinueWatchingContext(
            current.movie,
            serverName,
            current.currentSeason,
            current.currentEpisode
        )
        _uiState.update {
            it.copy(
                activePlayerState = current.copy(
                    selectedServerName = serverName,
                    streamUrl = if (serverName == "Server 6") "about:blank" else newUrl,
                    isLoadingWebPage = true,
                    webProgress = 0,
                    server6ErrorMessage = null
                )
            )
        }
        if (serverName == "Server 6") {
            loadServer6Url(current.movie, current.currentSeason, current.currentEpisode)
        }
    }

    private fun loadServer6Url(movie: MovieItem, season: Int, episode: Int) {
        viewModelScope.launch {
            val result = runCatching {
                server6Repository.getEmbedUrl(movie.idString, movie.isTv, season, episode)
            }
            _uiState.update { state ->
                val player = state.activePlayerState ?: return@update state
                if (player.movie.idString != movie.idString ||
                    player.currentSeason != season ||
                    player.currentEpisode != episode ||
                    player.selectedServerName != "Server 6"
                ) return@update state

                val url = result.getOrNull()
                val errorMessage = when {
                    result.isFailure -> result.exceptionOrNull()?.localizedMessage
                        ?: "Gagal mengambil link Server 6 dari Firebase."
                    url.isNullOrBlank() -> "Link Server 6 belum tersedia untuk judul atau episode ini."
                    else -> null
                }
                state.copy(
                    activePlayerState = player.copy(
                        streamUrl = url ?: player.streamUrl,
                        isLoadingWebPage = !url.isNullOrBlank(),
                        webProgress = 0,
                        server6ErrorMessage = errorMessage
                    )
                )
            }
        }
    }

    fun updateWebProgress(progress: Int) {
        _uiState.update { current ->
            current.activePlayerState?.let { player ->
                current.copy(
                    activePlayerState = player.copy(
                        webProgress = progress,
                        isLoadingWebPage = progress < 100
                    )
                )
            } ?: current
        }
    }

    fun onAdBlocked() {
        _uiState.update { current ->
            current.activePlayerState?.let { player ->
                current.copy(
                    activePlayerState = player.copy(
                        blockedAdsCount = player.blockedAdsCount + 1
                    )
                )
            } ?: current
        }
    }

    fun closePlayer() {
        _uiState.update {
            it.copy(
                activePlayerState = null,
                currentTab = ScreenTab.HOME
            )
        }
    }
}