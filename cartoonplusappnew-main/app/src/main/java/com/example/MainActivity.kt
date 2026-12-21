package com.example

import android.Manifest
import android.os.Bundle
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wexpa.liquidglass.LiquidGlassTheme
import com.example.ui.components.CartoonBottomNavBar
import com.example.ui.components.CartoonTopBar
import com.example.ui.components.EditProfileDialog
import com.example.ui.screens.CategoryScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.screens.OnboardingWelcomeScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WatchHistoryScreen
import com.example.ui.screens.WatchPartyScreen
import com.example.ui.theme.CartoonDarkBg
import com.example.ui.theme.CinemoonTheme
import com.example.ui.util.getStrings
import com.example.ui.viewmodel.CategoryUiState
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.HomeUiState
import com.example.ui.viewmodel.ScreenTab

import android.os.Build
import android.app.PictureInPictureParams
import android.content.res.Configuration
import android.util.Rational
import androidx.activity.viewModels

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (viewModel.isPlayerActive.value && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            enterPictureInPictureMode(params)
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        viewModel.setPipMode(isInPictureInPictureMode)
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CinemoonTheme {
                LiquidGlassTheme(
                    dark = true,
                    background = CartoonDarkBg
                ) {
                    CartoonPlusApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartoonPlusApp(
    viewModel: MainViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isHomeRefreshing by viewModel.isHomeRefreshing.collectAsStateWithLifecycle()
    val isCategoryRefreshing by viewModel.isCategoryRefreshing.collectAsStateWithLifecycle()
    val strings = getStrings(uiState.currentLanguage)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isSplashActive by rememberSaveable { mutableStateOf(true) }
    val context = LocalContext.current
    val microphonePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.startWatchPartyVoiceCall(withMicrophone = true)
        else viewModel.setWatchPartyVoiceError("Izin mikrofon diperlukan untuk voice call.")
    }
    val onToggleVoiceMicrophone = {
        val voiceState = uiState.watchParty.voiceCall
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            if (voiceState.isInCall) {
                viewModel.toggleWatchPartyMicrophone()
            } else {
                viewModel.startWatchPartyVoiceCall(withMicrophone = true)
            }
        } else {
            microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
    val onToggleVoiceSpeaker = {
        if (uiState.watchParty.voiceCall.isInCall) viewModel.toggleWatchPartySpeaker()
        else viewModel.startWatchPartyVoiceCall(withMicrophone = false)
    }

    // Splash Screen with circular logo and Janu Platforms branding
    if (isSplashActive) {
        SplashScreen(
            onSplashFinished = {
                isSplashActive = false
            }
        )
        return
    }

    // First time opening experience: Orange & Gray Welcome Onboarding
    if (!uiState.isOnboardingCompleted) {
        OnboardingWelcomeScreen(
            onComplete = { name, avatarType, customUri ->
                viewModel.completeOnboarding(name, avatarType, customUri)
            }
        )
        return
    }

    // Back handler to navigate back to Home if in another tab (non-Player)
    BackHandler(enabled = uiState.currentTab != ScreenTab.HOME && uiState.currentTab != ScreenTab.PLAYER) {
        viewModel.navigateTo(ScreenTab.HOME)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CartoonDarkBg)
    ) {
        // Full immersive display for player
        if (uiState.currentTab == ScreenTab.PLAYER && uiState.activePlayerState != null) {
            val player = uiState.activePlayerState!!
            PlayerScreen(
                playerState = player,
                cinema3DQuality = uiState.cinema3DQuality,
                onBack = { viewModel.closePlayer() },
                onServerSelected = { serverName -> viewModel.switchServer(serverName) },
                onProgressChange = { progress -> viewModel.updateWebProgress(progress) },
                onAdBlocked = { viewModel.onAdBlocked() },
                strings = strings,
                watchPartyState = uiState.watchParty.takeIf { it.currentRoom?.status == "watching" },
                onWatchPartyPlayback = { action, position ->
                    viewModel.sendWatchPartyPlayback(action, position)
                },
                onWatchPartyPosition = { position, isPlaying ->
                    viewModel.syncWatchPartyPosition(position, isPlaying)
                },
                onWatchPartyMessage = { text, replyTo -> viewModel.sendWatchPartyMessage(text, replyTo) },
                onWatchPartyReaction = { message, emoji, reacted ->
                    viewModel.setWatchPartyMessageReaction(message.id, emoji, reacted)
                },
                onWatchPartyCinemaSeat = { seatId ->
                    viewModel.selectWatchPartyCinemaSeat(seatId)
                },
                onWatchPartyLeave = { viewModel.leaveWatchParty() },
                onToggleVoiceMicrophone = onToggleVoiceMicrophone,
                onToggleVoiceSpeaker = onToggleVoiceSpeaker,
                onWatchPartyMovieVolumeChange = { viewModel.setWatchPartyMovieVolume(it) },
                onWatchPartyVoiceVolumeChange = { viewModel.setWatchPartyVoiceVolume(it) },
                onWatchProgressUpdate = { pos, dur ->
                    viewModel.updateWatchProgress(
                        movie = player.movie,
                        positionSec = pos,
                        durationSec = dur,
                        serverName = player.selectedServerName,
                        season = player.currentSeason,
                        episode = player.currentEpisode
                    )
                }
            )
        } else if (uiState.watchParty.isVisible) {
            WatchPartyScreen(
                state = uiState.watchParty,
                searchState = uiState.searchState,
                onClose = { viewModel.closeWatchParty() },
                onSaveUsername = { viewModel.saveWatchPartyUsername(it) },
                onSaveProfile = { name, avatar, photo -> viewModel.saveWatchPartyProfile(name, avatar, photo) },
                onShowProfileSettings = { viewModel.showWatchPartyProfileSettings() },
                onDismissProfileSettings = { viewModel.dismissWatchPartyProfileSettings() },
                onDismissUsername = { viewModel.dismissWatchPartyUsernameDialog() },
                onSubmitPassword = { viewModel.submitWatchPartyPassword(it) },
                onCancelPassword = { viewModel.cancelWatchPartyPassword() },
                onSearchMovies = { viewModel.searchWatchPartyMovies(it) },
                onSelectMovie = { movie -> viewModel.selectWatchPartyMovie(movie) },
                onClearMovie = { viewModel.clearWatchPartyMovie() },
                onCreateRoom = { movie, name, isPrivate, password, maxParticipants, cinema3dEnabled ->
                    viewModel.createWatchPartyRoom(movie, name, isPrivate, password, maxParticipants, cinema3dEnabled)
                },
                onJoinRoom = { code -> viewModel.joinWatchPartyRoom(code) },
                onStartRoom = { season, episode -> viewModel.startWatchParty(season, episode) },
                onResumeRoom = { season, episode -> viewModel.resumeWatchParty(season, episode) },
                onSelectEpisode = { season, episode -> viewModel.selectWatchPartyEpisode(season, episode) },
                onSelectCinemaSeat = { seatId -> viewModel.selectWatchPartyCinemaSeat(seatId) },
                onSendMessage = { text, replyTo -> viewModel.sendWatchPartyMessage(text, replyTo) },
                onReactToMessage = { message, emoji, reacted ->
                    viewModel.setWatchPartyMessageReaction(message.id, emoji, reacted)
                },
                onSelectTab = { viewModel.setWatchPartyRoomTab(it) },
                onLeaveRoom = { viewModel.leaveWatchParty() },
                onToggleVoiceMicrophone = onToggleVoiceMicrophone,
                onToggleVoiceSpeaker = onToggleVoiceSpeaker,
                onMovieVolumeChange = { viewModel.setWatchPartyMovieVolume(it) },
                onVoiceVolumeChange = { viewModel.setWatchPartyVoiceVolume(it) }
            )
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = CartoonDarkBg,
                bottomBar = {
                    CartoonBottomNavBar(
                        currentTab = uiState.currentTab,
                        onTabSelected = { tab ->
                            if (tab == ScreenTab.CATEGORIES) viewModel.selectCategoryFilter("genres")
                            else viewModel.navigateTo(tab)
                        },
                        strings = strings
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    Crossfade(
                        targetState = uiState.currentTab,
                        modifier = Modifier.fillMaxSize(),
                        label = "tab_crossfade"
                    ) { tab ->
                        when (tab) {
                            ScreenTab.HOME -> {
                                // Home starts at y=0 so Hero Banner spans completely behind the header!
                                HomeScreen(
                                    homeState = uiState.homeState,
                                    isRefreshing = isHomeRefreshing,
                                    historyList = uiState.watchHistory,
                                    continueList = uiState.continueWatchingList,
                                    onMovieClick = { movie -> viewModel.openMovieDetail(movie) },
                                    onPlayClick = { movie -> viewModel.playMovie(movie) },
                                    onContinueWatching = { item ->
                                        viewModel.playMovie(
                                            movie = item.movie,
                                            serverPreference = item.resumeServerName,
                                            initialPositionSec = if (item.isCompleted) 0f else item.positionSec,
                                            season = item.resumeSeasonNumber,
                                            episode = item.resumeEpisodeNumber
                                        )
                                    },
                                    onRemoveContinueWatching = { movie ->
                                        viewModel.removeContinueWatching(movie)
                                    },
                                    onSeeAllCategory = { filter -> viewModel.selectCategoryFilter(filter) },
                                    onSeeAllHistory = { viewModel.navigateTo(ScreenTab.HISTORY) },
                                    onGenreClick = { genre -> viewModel.selectCategoryFilter(genre) },
                                    onRetry = { viewModel.loadHomeData(forceRefresh = true) },
                                    onRefresh = { viewModel.loadHomeData(forceRefresh = true) },
                                    strings = strings
                                )
                            }

                            ScreenTab.CATEGORIES -> {
                                CategoryScreen(
                                    categoryState = uiState.categoryState,
                                    activeFilter = uiState.activeCategoryFilter,
                                    onFilterChanged = { filter -> viewModel.selectCategoryFilter(filter) },
                                    onMovieClick = { movie -> viewModel.openMovieDetail(movie) },
                                    onRetry = { viewModel.loadCategoryData(uiState.activeCategoryFilter, forceRefresh = true) },
                                    onLoadMore = {
                                        val category = uiState.categoryState as? CategoryUiState.Success
                                        if (category != null) {
                                            viewModel.loadCategoryData(uiState.activeCategoryFilter, page = category.page + 1)
                                        }
                                    },
                                    isRefreshing = isCategoryRefreshing,
                                    onRefresh = { viewModel.loadCategoryData(uiState.activeCategoryFilter, forceRefresh = true) },
                                    onExploreGenre = { genre -> viewModel.searchGenre(genre) },
                                    strings = strings,
                                    modifier = Modifier.statusBarsPadding()
                                )
                            }

                            ScreenTab.SEARCH -> {
                                SearchScreen(
                                    query = uiState.searchQuery,
                                    onQueryChanged = { query -> viewModel.onSearchQueryChanged(query) },
                                    searchState = uiState.searchState,
                                    onMovieClick = { movie -> viewModel.openMovieDetail(movie) },
                                    onGenreClick = { genre -> viewModel.selectCategoryFilter(genre) },
                                    isRefreshing = false,
                                    onRefresh = {
                                        val q = uiState.searchQuery.trim()
                                        if (q.length >= 2) viewModel.onSearchQueryChanged(q)
                                    },
                                    strings = strings,
                                    modifier = Modifier.statusBarsPadding()
                                )
                            }

                            ScreenTab.FAVORITES -> {
                                FavoritesScreen(
                                    favorites = uiState.favorites,
                                    onMovieClick = { movie -> viewModel.openMovieDetail(movie) },
                                    onExploreClick = { viewModel.navigateTo(ScreenTab.HOME) },
                                    strings = strings,
                                    modifier = Modifier.statusBarsPadding()
                                )
                            }

                            ScreenTab.SETTINGS -> {
                                SettingsScreen(
                                    currentLanguage = uiState.currentLanguage,
                                    onLanguageSelected = { lang -> viewModel.setLanguage(lang) },
                                    cinema3DQuality = uiState.cinema3DQuality,
                                    onCinema3DQualitySelected = { quality ->
                                        viewModel.setCinema3DQuality(quality)
                                    },
                                    userProfile = uiState.userProfile,
                                    onEditProfileClick = { viewModel.showEditProfileDialog() },
                                    strings = strings,
                                    modifier = Modifier.statusBarsPadding()
                                )
                            }

                            ScreenTab.HISTORY -> {
                                WatchHistoryScreen(
                                    historyList = uiState.watchHistory,
                                    onMovieClick = { movie -> viewModel.openMovieDetail(movie) },
                                    onBack = { viewModel.navigateTo(ScreenTab.HOME) },
                                    onClearHistory = { viewModel.clearHistory() },
                                    onRemoveItem = { movie -> viewModel.removeFromHistory(movie) },
                                    onExploreClick = { viewModel.navigateTo(ScreenTab.HOME) },
                                    strings = strings,
                                    modifier = Modifier.statusBarsPadding()
                                )
                            }

                            ScreenTab.PLAYER -> {
                                // Handled at root level
                            }
                        }
                    }

                    // Floating translucent gradient header directly on top of Home's Hero Banner
                    if (uiState.currentTab == ScreenTab.HOME) {
                        CartoonTopBar(
                            userProfile = uiState.userProfile,
                            onProfileClick = { viewModel.showEditProfileDialog() },
                            onSearchClick = { viewModel.navigateTo(ScreenTab.SEARCH) },
                            onWatchPartyClick = { viewModel.openWatchParty() },
                            strings = strings,
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                    }
                }
            }

            // Fullscreen Movie Detail View (Netflix style) when an item is tapped
            if (!uiState.watchParty.isVisible) uiState.selectedDetailMovie?.let { movie ->
                val isFav = viewModel.isMovieFavorite(movie)
                val similarMovies = movie.apiSimilarItems
                    .filter { it.idString != movie.idString }
                    .take(5)
                val continueItem = uiState.continueWatchingList.firstOrNull {
                    it.movie.idString == movie.idString ||
                    (it.movie.displayTitle == movie.displayTitle && movie.displayTitle.isNotBlank())
                }
                MovieDetailScreen(
                    movie = movie,
                    isFavorite = isFav,
                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                    onClose = { viewModel.closeMovieDetail() },
                    onMovieClick = { viewModel.openMovieDetail(it) },
                    similarMovies = similarMovies,
                    relatedMovies = uiState.relatedMovies,
                    isLoadingCast = uiState.isLoadingCast,
                    continueItem = continueItem,
                    onPlay = { selectedMovie, server, season, episode ->
                        val sameResumeEpisode = !selectedMovie.isTv || (
                            continueItem != null &&
                                continueItem.resumeSeasonNumber == season &&
                                continueItem.resumeEpisodeNumber == episode
                            )
                        val initialPos = if (sameResumeEpisode && continueItem?.isCompleted != true) {
                            continueItem?.positionSec ?: 0f
                        } else {
                            0f
                        }
                        val resumeServer = if (sameResumeEpisode) continueItem?.resumeServerName ?: server else server
                        viewModel.playMovie(
                            selectedMovie,
                            serverPreference = resumeServer,
                            season = season,
                            episode = episode,
                            initialPositionSec = initialPos
                        )
                    },
                    onWatchParty = { selectedMovie -> viewModel.openWatchParty(selectedMovie) },
                    onLoadSeasonEpisodes = { seriesId, season -> viewModel.loadTvSeasonEpisodes(seriesId, season) },
                    loadingSeasonEpisodes = uiState.loadingSeasonEpisodes,
                    strings = strings
                )
            }

            // Edit Profile Dialog
            if (uiState.isEditProfileDialogVisible) {
                EditProfileDialog(
                    currentProfile = uiState.userProfile,
                    onDismiss = { viewModel.dismissEditProfileDialog() },
                    onSave = { name, avatarType, customUri ->
                        viewModel.updateProfile(name, avatarType, customUri)
                    },
                    strings = strings
                )
            }
        }
    }
}