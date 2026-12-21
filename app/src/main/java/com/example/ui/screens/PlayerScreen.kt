package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.ActivityInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.net.Uri
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import org.json.JSONArray
import org.json.JSONObject
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material3.IconButton
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import java.util.Locale
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.example.ui.player.AdBlockWebChromeClient
import com.example.ui.player.AdBlockWebViewClient
import com.example.ui.player.CINEMA_PLAYER_FRAME_BRIDGE_JS
import com.example.ui.player.createCinemaRoomHtml
import com.example.ui.player.configureAdBlockWebView
import com.example.data.model.Cinema3DQuality
import com.example.ui.theme.CartoonBorder
import com.example.ui.theme.CartoonCardBg
import com.example.ui.theme.CartoonOrange
import com.example.ui.theme.CartoonSurfaceVariant
import com.example.ui.theme.CartoonTextSecondary
import com.example.ui.theme.CartoonTextPrimary
import com.example.ui.theme.CartoonAmberLight
import com.example.ui.util.AppStrings
import com.example.ui.util.formatRelativeChatTime
import com.example.ui.viewmodel.PlayerState
import com.example.ui.viewmodel.WatchPartyUiState
import com.example.data.party.WatchPartyMessage
import com.example.ui.components.WatchPartyAvatar
import com.example.ui.components.WatchPartyFloatingChatNotification
import com.example.ui.components.WatchPartyMessageActions
import com.example.ui.components.WatchPartyHostBadge
import com.example.ui.components.WatchPartyReplyQuote
import com.example.ui.components.WatchPartySwipeToReply
import com.example.ui.components.WatchPartyVoiceControls
import com.example.ui.components.WatchPartyVoiceStatus
import com.example.ui.components.WatchPartyAudioSettingsMenu
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.style.TextAlign
import com.example.data.api.subsource.SubSourceMovie
import com.example.data.api.subsource.SubSourceService
import com.example.data.api.subsource.SubSourceSubtitle
import com.example.data.local.SubtitleStorageManager
import com.example.data.util.SubtitleCue
import com.example.data.util.SubtitleParser
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


data class PlayerSubtitleTrack(
    val id: Int,
    val label: String,
    val isActive: Boolean,
    val source: String = "jw"
)

private fun cleanMovieTitleForSearch(title: String): String {
    return title
        .replace(Regex("""\(\s*\d{4}\s*\)"""), "")
        .replace(Regex("""\[.*?\]"""), "")
        .replace(Regex("""(?i)\b(tv series|tv show|series|movie|season \d+)\b"""), "")
        .replace(Regex("""[^\p{L}\p{N}\s]"""), " ")
        .replace(Regex("""\s+"""), " ")
        .trim()
}

private fun subtitleEpisodeMatchRank(releaseInfo: String, season: Int, episode: Int): Int {
    val normalized = releaseInfo.lowercase(Locale.ROOT)
    val seasonEpisodeMatches = Regex("""(?:s|season\s*)0*(\d+)\s*[-._ ]*e(?:p(?:isode)?)?\s*0*(\d+)|\b(\d+)x0*(\d+)\b""")
        .findAll(normalized)
        .mapNotNull { match ->
            val matchedSeason = (match.groups[1]?.value ?: match.groups[3]?.value)?.toIntOrNull()
            val matchedEpisode = (match.groups[2]?.value ?: match.groups[4]?.value)?.toIntOrNull()
            if (matchedSeason != null && matchedEpisode != null) matchedSeason to matchedEpisode else null
        }
        .toList()

    if (seasonEpisodeMatches.isNotEmpty()) {
        return if (seasonEpisodeMatches.any { it.first == season && it.second == episode }) 2 else -1
    }

    val episodeTag = Regex("""(?:^|[^a-z0-9])(?:ep(?:isode)?[ ._-]*|e)0*${episode}(?!\d)""")
    return if (episodeTag.containsMatchIn(normalized)) 1 else 0
}

private fun formatVideoTime(seconds: Float): String {
    if (seconds.isNaN() || seconds.isInfinite() || seconds <= 0f) return "00:00"
    val totalSeconds = seconds.toLong()
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val secs = totalSeconds % 60
    return if (hours > 0) {
        String.format("%02d:%02d:%02d", hours, minutes, secs)
    } else {
        String.format("%02d:%02d", minutes, secs)
    }
}

private fun createVidemIframeHtml(streamUrl: String): String {
    val escapedStreamUrl = streamUrl
        .replace("&", "&amp;")
        .replace("\"", "&quot;")

    return """<!doctype html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <style>
                html, body { width: 100%; height: 100%; margin: 0; overflow: hidden; background: #000; }
                body { height: 100vh; height: 100dvh; }
                iframe { display: block; width: 100%; height: 100%; border: 0; }
            </style>
        </head>
        <body>
            <iframe src="$escapedStreamUrl" width="100%" height="100%" frameborder="0" allowfullscreen></iframe>
        </body>
        </html>""".trimIndent()
}

private fun autoPlayCinemaPlayerWhenReady(
    webView: WebView,
    isCurrentAttempt: () -> Boolean,
    attemptsRemaining: Int = 12
) {
    if (!isCurrentAttempt() || !webView.isAttachedToWindow) return
    webView.evaluateJavascript(
        """
        (function() {
            if (window.__cinemaPlayerState && window.__cinemaPlayerState.playing) return true;
            if (window.sendCinemaPlayerCommand) {
                window.sendCinemaPlayerCommand('autoplay');
            }
            return false;
        })();
        """.trimIndent()
    ) { result ->
        if (!isCurrentAttempt()) return@evaluateJavascript
        if (result != "true" && attemptsRemaining > 0) {
            webView.postDelayed({
                autoPlayCinemaPlayerWhenReady(
                    webView,
                    isCurrentAttempt,
                    attemptsRemaining - 1
                )
            }, 1_000L)
        } else if (result != "true" && isCurrentAttempt()) {
            android.util.Log.w("Cinema3D", "Server autoplay skipped: player did not start")
        }
    }
}

private fun autoTapPlayerWhenNotPlaying(webView: WebView) {
    if (!webView.isAttachedToWindow) return
    webView.evaluateJavascript(
        "!!(window.__cartoonAutoClickPerformed || window.__cartoonAutoPlayStarted)"
    ) { result ->
        if (result == "true" || !webView.isAttachedToWindow) return@evaluateJavascript
        val downTime = SystemClock.uptimeMillis()
        val centerX = webView.width / 2f
        val centerY = webView.height / 2f
        if (centerX <= 0f || centerY <= 0f) return@evaluateJavascript
        val downEvent = MotionEvent.obtain(
            downTime,
            downTime,
            MotionEvent.ACTION_DOWN,
            centerX,
            centerY,
            0
        )
        webView.dispatchTouchEvent(downEvent)
        downEvent.recycle()
        webView.postDelayed({
            if (webView.isAttachedToWindow) {
                val upTime = SystemClock.uptimeMillis()
                val upEvent = MotionEvent.obtain(
                    downTime,
                    upTime,
                    MotionEvent.ACTION_UP,
                    centerX,
                    centerY,
                    0
                )
                webView.dispatchTouchEvent(upEvent)
                upEvent.recycle()
            }
        }, 60L)
    }
}

private fun dispatchCinemaPlayerCommand(
    webView: WebView?,
    action: String,
    payload: JSONObject = JSONObject()
) {
    val quotedPayload = JSONObject.quote(payload.toString())
    webView?.evaluateJavascript(
        "window.sendCinemaPlayerCommand && window.sendCinemaPlayerCommand(${JSONObject.quote(action)}, $quotedPayload);",
        null
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PlayerScreen(
    playerState: PlayerState,
    cinema3DQuality: Cinema3DQuality = Cinema3DQuality.MEDIUM,
    onBack: () -> Unit,
    onServerSelected: (String) -> Unit,
    onProgressChange: (Int) -> Unit,
    onAdBlocked: () -> Unit,
    strings: AppStrings,
    onWatchProgressUpdate: ((Float, Float) -> Unit)? = null,
    watchPartyState: WatchPartyUiState? = null,
    onWatchPartyPlayback: (String, Float) -> Unit = { _, _ -> },
    onWatchPartyPosition: (Float, Boolean) -> Unit = { _, _ -> },
    onWatchPartyMessage: (String, WatchPartyMessage?) -> Unit = { _, _ -> },
    onWatchPartyReaction: (WatchPartyMessage, String, Boolean) -> Unit = { _, _, _ -> },
    onWatchPartyCinemaSeat: (String?) -> Unit = {},
    onWatchPartyLeave: () -> Unit = {},
    onToggleVoiceMicrophone: () -> Unit = {},
    onToggleVoiceSpeaker: () -> Unit = {},
    onWatchPartyMovieVolumeChange: (Float) -> Unit = {},
    onWatchPartyVoiceVolumeChange: (Float) -> Unit = {},
    viewModel: com.example.ui.viewmodel.MainViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current.density
    val currentOnWatchProgressUpdate by rememberUpdatedState(onWatchProgressUpdate)
    val currentOnWatchPartyPlayback by rememberUpdatedState(onWatchPartyPlayback)
    val currentOnWatchPartyPosition by rememberUpdatedState(onWatchPartyPosition)
    val currentOnProgressChange by rememberUpdatedState(onProgressChange)
    val activity = context as? ComponentActivity
    val activePartyRoom = watchPartyState?.currentRoom
    val movieVolume = watchPartyState?.movieVolume ?: 100f
    val isPartyHost = activePartyRoom == null || activePartyRoom.hostUid == watchPartyState?.currentUserId
    val currentSelectedServerName by rememberUpdatedState(playerState.selectedServerName)
    val isVeloflixPage = playerState.streamUrl.contains("veloflix.my.id", ignoreCase = true)
    val previousVolumeControlStream = remember(activity) { activity?.volumeControlStream ?: -1 }
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var cinemaWebViewInstance by remember { mutableStateOf<WebView?>(null) }
    var cinemaWebViewReady by remember { mutableStateOf(false) }
    var isCinema3dEnabled by remember { mutableStateOf(false) }
    var loadedWebViewStreamUrl by remember { mutableStateOf<String?>(null) }
    var customFullscreenView by remember { mutableStateOf<View?>(null) }
    val latestStreamUrlState = rememberUpdatedState(playerState.streamUrl)
    var showControls by remember { mutableStateOf(true) }
    var userInteractionCounter by remember { mutableIntStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var loadingTimeoutReached by remember(playerState.streamUrl) { mutableStateOf(false) }
    var showPartyChat by remember { mutableStateOf(false) }
    var showHostLeaveConfirmation by remember { mutableStateOf(false) }
    var partyChatText by remember { mutableStateOf("") }
    var partyReplyTarget by remember(watchPartyState?.currentRoom?.id) { mutableStateOf<WatchPartyMessage?>(null) }
    var lastAppliedPartyPlaybackId by remember { mutableStateOf("") }
    var unreadPartyChatCount by remember(watchPartyState?.currentRoom?.id) { mutableIntStateOf(0) }
    var observedPartyMessageIds by remember(watchPartyState?.currentRoom?.id) { mutableStateOf<Set<String>?>(null) }
    var latestFloatingChatMessage by remember(watchPartyState?.currentRoom?.id) { mutableStateOf<WatchPartyMessage?>(null) }
    val partyChatListState = rememberLazyListState()
    LaunchedEffect(playerState.server6ErrorMessage) {
        playerState.server6ErrorMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }
    val partyChatEntries = remember(watchPartyState?.messages, watchPartyState?.roomEvents) {
        val items = (watchPartyState?.messages.orEmpty() + watchPartyState?.roomEvents.orEmpty()).sortedBy { it.sentAt }
        items
    }

    LaunchedEffect(movieVolume, playerState.streamUrl, webViewInstance, isCinema3dEnabled) {
        val level = (movieVolume.coerceIn(0f, 100f) / 100f).toDouble()
        if (isCinema3dEnabled) {
            dispatchCinemaPlayerCommand(
                cinemaWebViewInstance,
                "volume",
                JSONObject().put("volume", level)
            )
            return@LaunchedEffect
        }
        val js = """
            (function(level) {
                window.__watchPartyMovieVolume = level;
                function applyVolume(win) {
                    try {
                        win.__watchPartyMovieVolume = level;
                        var videos = win.document.querySelectorAll('video');
                        for (var i = 0; i < videos.length; i++) {
                            videos[i].defaultMuted = false;
                            videos[i].muted = false;
                            videos[i].volume = level;
                        }
                        var players = win.document.querySelectorAll('media-player');
                        for (var j = 0; j < players.length; j++) {
                            players[j].muted = false;
                            players[j].volume = level;
                        }
                        if (win.jwplayer && typeof win.jwplayer === 'function') {
                            var jw = win.jwplayer();
                            if (jw && jw.setMute) jw.setMute(false);
                            if (jw && jw.setVolume) jw.setVolume(Math.round(level * 100));
                        }
                        for (var f = 0; f < win.frames.length; f++) applyVolume(win.frames[f]);
                    } catch(e) {}
                }
                applyVolume(window);
            })($level);
        """.trimIndent()
        repeat(24) {
            webViewInstance?.evaluateJavascript(js, null)
            delay(250)
        }
    }

    LaunchedEffect(watchPartyState?.voiceCall?.error) {
        watchPartyState?.voiceCall?.error?.let { error ->
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(partyChatEntries, showPartyChat, watchPartyState?.currentUserId, watchPartyState?.messagesLoaded) {
        if (watchPartyState?.messagesLoaded != true) return@LaunchedEffect
        val observedIds = observedPartyMessageIds
        val incomingMessages = if (observedIds == null) emptyList() else {
            partyChatEntries.filter { message ->
                (!message.isSystem || message.isReactionNotification)
                    && (message.isReactionNotification || message.senderId != watchPartyState?.currentUserId)
                    && message.id !in observedIds
            }
        }
        if (incomingMessages.isNotEmpty() && !showPartyChat) {
            unreadPartyChatCount += incomingMessages.size
            latestFloatingChatMessage = incomingMessages.last()
        }
        observedPartyMessageIds = partyChatEntries.mapTo(mutableSetOf()) { it.id }
        if (showPartyChat) {
            unreadPartyChatCount = 0
            latestFloatingChatMessage = null
            if (partyChatEntries.isNotEmpty()) {
                partyChatListState.animateScrollToItem(partyChatEntries.lastIndex)
            }
        }
    }

    LaunchedEffect(latestFloatingChatMessage?.id) {
        val shownMessage = latestFloatingChatMessage ?: return@LaunchedEffect
        delay(4_500)
        if (latestFloatingChatMessage?.id == shownMessage.id) latestFloatingChatMessage = null
    }

    LaunchedEffect(partyChatEntries.size, showPartyChat) {
        if (showPartyChat && partyChatEntries.isNotEmpty()) {
            partyChatListState.animateScrollToItem(partyChatEntries.lastIndex)
        }
    }

    LaunchedEffect(playerState.isLoadingWebPage, playerState.streamUrl) {
        if (playerState.isLoadingWebPage) {
            loadingTimeoutReached = false
            delay(30_000L) // 30 seconds timeout
            if (playerState.isLoadingWebPage) {
                loadingTimeoutReached = true
            }
        } else {
            loadingTimeoutReached = false
        }
    }

    LaunchedEffect(Unit) {
        viewModel.setPlayerActive(true)
        activity?.volumeControlStream = AudioManager.STREAM_MUSIC
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.setPlayerActive(false)
            activity?.volumeControlStream = previousVolumeControlStream
        }
    }

    // Video position & duration for timeline seekbar
    var currentTimeSec by remember { mutableFloatStateOf(0f) }
    var durationSec by remember { mutableFloatStateOf(0f) }
    var playbackObservedForStream by remember(playerState.streamUrl) { mutableStateOf(false) }
    var isUserScrubbing by remember { mutableStateOf(false) }
    var scrubPositionSec by remember { mutableFloatStateOf(0f) }
    var hasInitialSeekDone by remember(playerState.streamUrl) { mutableStateOf(false) }

    // Subtitle dialog and track state
    var showSubtitleDialog by remember { mutableStateOf(false) }
    var showEpisodePicker by remember { mutableStateOf(false) }
    var isEpisodeSelectionLocked by remember(playerState.movie.idString) { mutableStateOf(false) }
    var pickerSeason by remember(playerState.movie.idString) { mutableIntStateOf(playerState.currentSeason) }

    LaunchedEffect(playerState.movie.idString, playerState.currentSeason, playerState.currentEpisode) {
        isEpisodeSelectionLocked = false
        if (!showEpisodePicker) {
            pickerSeason = playerState.currentSeason
        }
    }
    val subtitleTracks = remember { mutableStateListOf<PlayerSubtitleTrack>() }
    var activeSubtitleTrackId by remember { mutableIntStateOf(-1) }
    var userSelectedSubtitleId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(playerState.streamUrl) {
        userSelectedSubtitleId = null
    }


    // Apply subtitle track - comprehensively triggers Vidstack/VidNest, JWPlayer, HTML5,
    // ArtPlayer and Video.js native track activation, while using fallback overlay if needed
    fun selectSubtitleTrack(targetId: Int, source: String = "html5", label: String = "") {
        activeSubtitleTrackId = targetId
        userSelectedSubtitleId = targetId

        val updated = subtitleTracks.map {
            val isSelected = (it.id == targetId) || (it.id < 0 && targetId < 0)
            it.copy(isActive = isSelected)
        }
        subtitleTracks.clear()
        subtitleTracks.addAll(updated)

        val escapedLabel = label.replace("\"", "\\\"")
        if (isCinema3dEnabled) {
            val payload = JSONObject()
                .put("id", targetId)
                .put("source", source)
                .put("label", label)
            dispatchCinemaPlayerCommand(
                cinemaWebViewInstance,
                "subtitle",
                payload
            )
            return
        }
        val js = """
            (function() {
                var targetId = $targetId;
                var targetLabel = "$escapedLabel";

                function getAllWins(root) {
                    var res = [];
                    function scan(w) {
                        if (!w) return;
                        try {
                            res.push(w);
                            for (var i = 0; i < w.frames.length; i++) scan(w.frames[i]);
                        } catch(e) {}
                    }
                    scan(root);
                    return res;
                }
                var allWins = getAllWins(window);

                if (window._cartoonSubPoll) {
                    clearInterval(window._cartoonSubPoll);
                    window._cartoonSubPoll = null;
                }

                function ensureOverlay(doc) {
                    if (!doc || !doc.body) return null;
                    var el = doc.getElementById('cartoon-sub-ov');
                    if (!el) {
                        el = doc.createElement('div');
                        el.id = 'cartoon-sub-ov';
                        el.style.cssText =
                            'position:fixed!important;bottom:10%!important;' +
                            'left:50%!important;transform:translateX(-50%)!important;' +
                            'max-width:88%!important;text-align:center!important;' +
                            'color:#fff!important;background:rgba(0,0,0,0.82)!important;' +
                            'font-family:sans-serif!important;font-size:18px!important;' +
                            'font-weight:700!important;line-height:1.5!important;' +
                            'padding:6px 16px!important;border-radius:6px!important;' +
                            'text-shadow:1px 1px 4px #000!important;' +
                            'z-index:2147483647!important;pointer-events:none!important;' +
                            'display:none!important;white-space:pre-wrap!important;' +
                            'box-sizing:border-box!important;';
                        doc.body.appendChild(el);
                    }
                    return el;
                }

                if (targetId < 0) {
                    for (var wi = 0; wi < allWins.length; wi++) {
                        var win = allWins[wi];
                        try {
                            var ov = win.document.getElementById('cartoon-sub-ov');
                            if (ov) ov.style.display = 'none';
                        } catch(e) {}

                        // 1. Vidstack
                        try {
                            var mps = win.document.querySelectorAll('media-player');
                            for (var mi = 0; mi < mps.length; mi++) {
                                var mp = mps[mi];
                                var remote = mp.remoteControl || (mp._component && mp._component.remoteControl);
                                var tt = mp.textTracks;
                                var arr = tt ? (typeof tt.toArray==='function' ? tt.toArray() : Array.from(tt)) : [];
                                for (var ti = 0; ti < arr.length; ti++) {
                                    var t = arr[ti];
                                    if (typeof t.setMode === 'function') try { t.setMode('disabled'); } catch(e) {}
                                    if (remote && typeof remote.changeTextTrackMode === 'function') {
                                        try { remote.changeTextTrackMode(t, 'disabled'); } catch(e) {}
                                        try { remote.changeTextTrackMode(ti, 'disabled'); } catch(e) {}
                                    }
                                    try { t.mode = 'disabled'; } catch(e) {}
                                    try { t.selected = false; } catch(e) {}
                                }
                                try { mp.textTracks.selected = null; } catch(e) {}
                                try { mp.textTracks.selectedIndex = -1; } catch(e) {}

                                // Click off radio button if present in Vidstack UI
                                var radios = mp.querySelectorAll('media-radio, [role="radio"], [role="menuitemradio"], button');
                                for (var ri = 0; ri < radios.length; ri++) {
                                    var rText = (radios[ri].textContent || '').toLowerCase().trim();
                                    if (rText === 'off' || rText === 'mati' || rText === 'none' || rText === 'disable') {
                                        try { radios[ri].click(); } catch(e) {}
                                    }
                                }

                                var caps = mp.querySelector('media-captions') || win.document.querySelector('media-captions');
                                if (caps) {
                                    caps.style.setProperty('display', 'none', 'important');
                                    caps.style.setProperty('opacity', '0', 'important');
                                }
                            }
                        } catch(e) {}

                        // 2. HTML5 video textTracks
                        try {
                            var vids = win.document.querySelectorAll('video');
                            for (var vi = 0; vi < vids.length; vi++) {
                                var vt = vids[vi].textTracks;
                                if (vt) for (var ti = 0; ti < vt.length; ti++) try { vt[ti].mode = 'disabled'; } catch(e) {}
                            }
                        } catch(e) {}

                        // 3. JWPlayer
                        try {
                            if (typeof win.jwplayer === 'function') {
                                var jw = win.jwplayer();
                                if (jw && typeof jw.setCurrentCaptions === 'function') jw.setCurrentCaptions(0);
                            }
                        } catch(e) {}

                        // 4. ArtPlayer
                        try {
                            var art = win.art || win.artplayer;
                            if (art && art.subtitle) art.subtitle.show = false;
                        } catch(e) {}
                    }
                    return;
                }

                // Activate selected subtitle across all player types
                for (var wi = 0; wi < allWins.length; wi++) {
                    var win = allWins[wi];

                    // 1. Vidstack / VidNest
                    try {
                        var mps = win.document.querySelectorAll('media-player');
                        for (var mi = 0; mi < mps.length; mi++) {
                            var mp = mps[mi];
                            var remote = mp.remoteControl || (mp._component && mp._component.remoteControl);
                            var tt = mp.textTracks;
                            var arr = tt ? (typeof tt.toArray==='function' ? tt.toArray() : Array.from(tt)) : [];
                            var matchedTrack = null;

                            for (var ti = 0; ti < arr.length; ti++) {
                                var t = arr[ti];
                                var hit = (ti === targetId) || (targetLabel && t.label &&
                                    t.label.toLowerCase().trim() === targetLabel.toLowerCase().trim());
                                var mode = (hit && !matchedTrack) ? 'showing' : 'disabled';
                                if (hit && !matchedTrack) matchedTrack = t;

                                if (typeof t.setMode === 'function') {
                                    try { t.setMode(mode); } catch(e) {}
                                }
                                if (remote && typeof remote.changeTextTrackMode === 'function') {
                                    try { remote.changeTextTrackMode(t, mode); } catch(e) {}
                                    try { remote.changeTextTrackMode(ti, mode); } catch(e) {}
                                }
                                try { t.mode = mode; } catch(e) {}
                                try { t.selected = (mode === 'showing'); } catch(e) {}
                            }

                            if (matchedTrack) {
                                try { mp.textTracks.selected = matchedTrack; } catch(e) {}
                            }

                            // Trigger corresponding UI button/radio in Vidstack menu to trigger native flow
                            try {
                                var radios = mp.querySelectorAll('media-radio, [role="radio"], [role="menuitemradio"], button');
                                for (var ri = 0; ri < radios.length; ri++) {
                                    var rText = (radios[ri].textContent || '').toLowerCase().trim();
                                    if (targetLabel && rText.indexOf(targetLabel.toLowerCase().trim()) !== -1) {
                                        try { radios[ri].click(); } catch(e) {}
                                    }
                                }
                            } catch(e) {}

                            // Ensure native Vidstack captions container is visible
                            try {
                                var caps = mp.querySelector('media-captions') || win.document.querySelector('media-captions');
                                if (caps) {
                                    caps.style.setProperty('display', 'block', 'important');
                                    caps.style.setProperty('opacity', '1', 'important');
                                    caps.style.setProperty('visibility', 'visible', 'important');
                                }
                            } catch(e) {}
                        }
                    } catch(e) {}

                    // 2. HTML5 video textTracks
                    try {
                        var vids = win.document.querySelectorAll('video');
                        for (var vi = 0; vi < vids.length; vi++) {
                            var vt = vids[vi].textTracks;
                            if (!vt) continue;
                            for (var ti = 0; ti < vt.length; ti++) {
                                var t = vt[ti];
                                var hit = (ti === targetId) || (targetLabel && t.label &&
                                    t.label.toLowerCase().trim() === targetLabel.toLowerCase().trim());
                                t.mode = hit ? 'showing' : 'disabled';
                            }
                        }
                    } catch(e) {}

                    // 3. JWPlayer
                    try {
                        if (typeof win.jwplayer === 'function') {
                            var jw = win.jwplayer();
                            if (jw && typeof jw.setCurrentCaptions === 'function') jw.setCurrentCaptions(targetId);
                        }
                    } catch(e) {}

                    // 4. ArtPlayer
                    try {
                        var art = win.art || win.artplayer;
                        if (art && art.subtitle) art.subtitle.show = true;
                    } catch(e) {}

                    // 5. Video.js
                    try {
                        if (typeof win.videojs === 'function') {
                            var vjsPlayers = win.videojs.getPlayers ? win.videojs.getPlayers() : {};
                            for (var k in vjsPlayers) {
                                var p = vjsPlayers[k];
                                if (p && p.textTracks) {
                                    var trks = p.textTracks();
                                    for (var ti = 0; ti < trks.length; ti++) {
                                        var hit = (ti === targetId) || (targetLabel && trks[ti].label &&
                                            trks[ti].label.toLowerCase().trim() === targetLabel.toLowerCase().trim());
                                        trks[ti].mode = hit ? 'showing' : 'disabled';
                                    }
                                }
                            }
                        }
                    } catch(e) {}
                }

                // Polling loop as backup: reads activeCues if native captions aren't rendered
                window._cartoonSubPoll = setInterval(function() {
                    var allW = getAllWins(window);
                    var cueText = '';
                    var nativeCaptionsActive = false;

                    // First check if native captions are already displaying text
                    for (var wi = 0; wi < allW.length; wi++) {
                        try {
                            var caps = allW[wi].document.querySelectorAll('media-captions, .jw-captions, .vjs-text-track-display, [data-part="captions"]');
                            for (var ci = 0; ci < caps.length; ci++) {
                                if (caps[ci].textContent && caps[ci].textContent.trim().length > 0) {
                                    nativeCaptionsActive = true;
                                    break;
                                }
                            }
                        } catch(e) {}
                        if (nativeCaptionsActive) break;
                    }

                    // If native captions are already showing on screen, don't show duplicate overlay
                    if (nativeCaptionsActive) {
                        try {
                            var ov = window.document.getElementById('cartoon-sub-ov');
                            if (ov) ov.style.display = 'none';
                        } catch(e) {}
                        return;
                    }

                    // Otherwise read activeCues from Vidstack or HTML5 video
                    outer: for (var wi = 0; wi < allW.length; wi++) {
                        var win = allW[wi];

                        try {
                            var mps = win.document.querySelectorAll('media-player');
                            for (var mi = 0; mi < mps.length; mi++) {
                                var tt = mps[mi].textTracks;
                                var arr = tt ? (typeof tt.toArray==='function' ? tt.toArray() : Array.from(tt)) : [];
                                for (var ti = 0; ti < arr.length; ti++) {
                                    var t = arr[ti];
                                    if (t.mode === 'showing' && t.activeCues && t.activeCues.length > 0) {
                                        var lines = [];
                                        for (var ci = 0; ci < t.activeCues.length; ci++) {
                                            var raw = t.activeCues[ci].text || t.activeCues[ci].displayText || '';
                                            raw = raw.replace(/<[^>]+>/g, '').replace(/&amp;/g,'&').replace(/&lt;/g,'<').replace(/&gt;/g,'>').trim();
                                            if (raw) lines.push(raw);
                                        }
                                        if (lines.length) { cueText = lines.join('\n'); break outer; }
                                    }
                                }
                            }
                        } catch(e) {}

                        try {
                            var vids = win.document.querySelectorAll('video');
                            for (var vi = 0; vi < vids.length; vi++) {
                                var vt = vids[vi].textTracks;
                                if (!vt) continue;
                                for (var ti = 0; ti < vt.length; ti++) {
                                    var t = vt[ti];
                                    if (t.mode === 'showing' && t.activeCues && t.activeCues.length > 0) {
                                        var lines = [];
                                        for (var ci = 0; ci < t.activeCues.length; ci++) {
                                            var raw = t.activeCues[ci].text || '';
                                            raw = raw.replace(/<[^>]+>/g, '').trim();
                                            if (raw) lines.push(raw);
                                        }
                                        if (lines.length) { cueText = lines.join('\n'); break outer; }
                                    }
                                }
                            }
                        } catch(e) {}
                    }

                    try {
                        var ov = ensureOverlay(window.document);
                        if (ov) {
                            if (cueText) {
                                ov.textContent = cueText;
                                ov.style.display = 'block';
                            } else {
                                ov.style.display = 'none';
                            }
                        }
                    } catch(e) {}
                }, 250);
            })();
        """.trimIndent()
        webViewInstance?.evaluateJavascript(js, null)
    }


    // Persistent Subtitle Storage Manager (saves to internal storage permanently)
    val storageManager = remember { SubtitleStorageManager(context) }
    val mediaKey = remember(playerState.movie.idString, playerState.movie.displayTitle, playerState.currentSeason, playerState.currentEpisode) {
        val baseId = playerState.movie.idString.ifBlank {
            playerState.movie.displayTitle.replace(Regex("""[^\w]"""), "_").lowercase(Locale.ROOT)
        }
        if (playerState.movie.isTv) {
            "tv_${baseId}_s${playerState.currentSeason}_e${playerState.currentEpisode}"
        } else {
            "movie_${baseId}"
        }
    }

    // External Subtitle (SubSource API & Local Persistent Storage) State
    val subSourceService = remember { SubSourceService.create() }
    val coroutineScope = rememberCoroutineScope()
    var activeExternalCues by remember(mediaKey) { mutableStateOf<List<SubtitleCue>>(emptyList()) }
    var activeExternalSubName by remember(mediaKey) { mutableStateOf<String?>(null) }
    var subtitleOffsetSec by remember(mediaKey) { mutableFloatStateOf(0f) }
    val isMemberSubtitleActive = watchPartyState != null && !isPartyHost &&
        (activeSubtitleTrackId >= 0 || activeExternalCues.isNotEmpty())

    // Auto-restore previously downloaded & active subtitle for this movie/episode without hitting API!
    LaunchedEffect(mediaKey) {
        val activeMeta = storageManager.getActiveSubtitleMeta(mediaKey)
        if (activeMeta != null) {
            val content = storageManager.loadSubtitleContent(activeMeta.subtitleId)
            if (!content.isNullOrBlank()) {
                val cues = SubtitleParser.parse(content)
                if (cues.isNotEmpty()) {
                    activeExternalCues = cues
                    activeExternalSubName = activeMeta.releaseName
                    subtitleOffsetSec = 0f
                    selectSubtitleTrack(-1)
                }
            }
        }
    }

    // Subtitle Dialog UI state (Pure API & Local Storage)
    var selectedSubSourceLang by remember { mutableStateOf("indonesian") } // "indonesian", "english", "all"
    var isSubSourceSearching by remember { mutableStateOf(false) }
    var allSubSourceSubtitles by remember(mediaKey) { mutableStateOf<List<SubSourceSubtitle>>(emptyList()) }
    var subSourceSearchError by remember { mutableStateOf<String?>(null) }
    var downloadingSubtitleId by remember { mutableStateOf<Long?>(null) }
    var storageUpdateKey by remember { mutableIntStateOf(0) }

    val loadSubtitlesAutomatically: (Boolean) -> Unit = fun(forceRefresh) {
        val cleanQ = cleanMovieTitleForSearch(playerState.movie.displayTitle)
        if (cleanQ.isEmpty()) return

        if (!forceRefresh) {
            val cached = storageManager.getCachedSubSourceList(mediaKey)
            if (!cached.isNullOrEmpty()) {
                allSubSourceSubtitles = cached
                isSubSourceSearching = false
                subSourceSearchError = null
                return
            }
        }

        isSubSourceSearching = true
        subSourceSearchError = null

        coroutineScope.launch {
            try {
                var movies = subSourceService.searchMoviesByText(query = cleanQ).data ?: emptyList()
                if (movies.isEmpty()) {
                    val origClean = playerState.movie.originalTitle?.let { cleanMovieTitleForSearch(it) } ?: ""
                    if (origClean.isNotBlank() && !origClean.equals(cleanQ, ignoreCase = true)) {
                        movies = subSourceService.searchMoviesByText(query = origClean).data ?: emptyList()
                    }
                }

                if (movies.isEmpty()) {
                    allSubSourceSubtitles = emptyList()
                    subSourceSearchError = "Tidak ditemukan subtitle untuk '${playerState.movie.displayTitle}'"
                } else {
                    // Score each result by title similarity: exact match > word overlap > year bonus
                    fun titleScore(
    candidate: com.example.data.api.subsource.SubSourceMovie
): Int {
    val queryWords = cleanQ.lowercase()
        .split(" ")
        .filter { it.length > 1 }
        .toSet()

    val candWords = candidate.title.lowercase()
        .split(" ")
        .filter { it.length > 1 }
        .toSet()

    val altWords = candidate.alternateTitle
        ?.lowercase()
        ?.split(" ")
        ?.filter { it.length > 1 }
        ?.toSet()
        ?: emptySet()

    val overlap = (candWords + altWords).intersect(queryWords).size

    val exactBonus =
        if (candidate.title.equals(cleanQ, ignoreCase = true) ||
            candidate.alternateTitle?.equals(cleanQ, ignoreCase = true) == true
        ) {
            100
        } else {
            0
        }

val movieYear = playerState.movie.year
    ?.trim()
    ?.toIntOrNull()
    val yearBonus =
        if (movieYear != null && candidate.releaseYear == movieYear) {
            10
        } else {
            0
        }

    return overlap + exactBonus + yearBonus
}

                    val candidatePool = if (playerState.movie.isTv) {
                        val seasonMatches = movies.filter { it.season == playerState.currentSeason }
                        val seasonlessMatches = movies.filter { it.season == null }
                        val pool = (seasonMatches + seasonlessMatches).ifEmpty { movies }
                        pool.sortedByDescending { titleScore(it) }
                    } else {
                        movies.sortedByDescending { titleScore(it) }
                    }

                    // Prefer episode-matched results, but keep the first non-empty result as a fallback.
                    var subs = emptyList<SubSourceSubtitle>()
                    var fallbackSubs = emptyList<SubSourceSubtitle>()
                    for (candidate in candidatePool.take(10)) {
                        val subResp = subSourceService.getSubtitles(
                            movieId = candidate.movieId,
                            language = null
                        )
                        val candidateSubs = subResp.data ?: emptyList()
                        if (candidateSubs.isEmpty()) continue

                        if (!playerState.movie.isTv) {
                            subs = candidateSubs
                            break
                        }

                        val episodeSubs = candidateSubs.filter {
                            it.matchesEpisode(
                                episode = playerState.currentEpisode,
                                season = playerState.currentSeason
                            )
                        }
                        if (episodeSubs.isNotEmpty()) {
                            subs = episodeSubs
                            break
                        }
                        if (fallbackSubs.isEmpty()) fallbackSubs = candidateSubs
                    }
                    if (subs.isEmpty()) subs = fallbackSubs

                    // Fallback: try originalTitle search if still no subs found
                    if (subs.isEmpty()) {
                        val origClean = playerState.movie.originalTitle?.let { cleanMovieTitleForSearch(it) } ?: ""
                        if (origClean.isNotBlank() && !origClean.equals(cleanQ, ignoreCase = true)) {
                            val origMovies = subSourceService.searchMoviesByText(query = origClean).data ?: emptyList()
                            for (candidate in origMovies.take(3)) {
                                val subResp = subSourceService.getSubtitles(
                                    movieId = candidate.movieId,
                                    language = null
                                )
                                val candidateSubs = subResp.data ?: emptyList()
                                if (candidateSubs.isNotEmpty()) {
                                    subs = candidateSubs
                                    break
                                }
                            }
                        }
                    }

                    if (subs.isEmpty()) {
                        allSubSourceSubtitles = emptyList()
                        subSourceSearchError = "Belum ada subtitle yang tersedia untuk film ini"
                    } else {
                        val sorted = if (playerState.movie.isTv) {
                            subs.sortedWith(
                                compareByDescending<SubSourceSubtitle> { sub ->
                                    val releaseInfo = sub.releaseInfo?.joinToString(" ") ?: ""
                                    subtitleEpisodeMatchRank(
                                        releaseInfo,
                                        playerState.currentSeason,
                                        playerState.currentEpisode
                                    )
                                }.thenByDescending { it.downloads ?: 0 }
                            )
                        } else {
                            subs.sortedByDescending { it.downloads ?: 0 }
                        }

                        storageManager.saveSubSourceList(mediaKey, sorted)
                        allSubSourceSubtitles = sorted
                    }
                }
            } catch (e: Exception) {
                allSubSourceSubtitles = emptyList()
                subSourceSearchError = "Gagal memuat subtitle: ${e.message ?: "Koneksi bermasalah"}"
            } finally {
                isSubSourceSearching = false
            }
        }
    }

    val applyDownloadedSubtitle: (SubSourceSubtitle) -> Unit = fun(sub) {
        val localContent = storageManager.loadSubtitleContent(sub.subtitleId)
        if (!localContent.isNullOrBlank()) {
            val cues = SubtitleParser.parse(localContent)
            if (cues.isNotEmpty()) {
                activeExternalCues = cues
                activeExternalSubName = sub.displayReleaseName
                subtitleOffsetSec = 0f
                storageManager.setActiveSubtitle(mediaKey, sub.subtitleId)
                selectSubtitleTrack(-1)
                storageUpdateKey++
                Toast.makeText(context, "Subtitle aktif (${cues.size} baris)", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val deleteDownloadedSubtitle: (SubSourceSubtitle) -> Unit = fun(sub) {
        storageManager.deleteSubtitle(sub.subtitleId, mediaKey)
        if (activeExternalSubName == sub.displayReleaseName) {
            activeExternalCues = emptyList()
            activeExternalSubName = null
            subtitleOffsetSec = 0f
        }
        storageUpdateKey++
        Toast.makeText(context, "Subtitle berhasil dihapus dari perangkat", Toast.LENGTH_SHORT).show()
    }

    val downloadAndApplySubtitle: (SubSourceSubtitle) -> Unit = fun(sub) {
        if (storageManager.isDownloaded(sub.subtitleId)) {
            applyDownloadedSubtitle(sub)
            return
        }

        downloadingSubtitleId = sub.subtitleId
        coroutineScope.launch {
            try {
                var rawText: String? = null
                var parsedCues = emptyList<SubtitleCue>()
                var lastDownloadError: Exception? = null
                var invalidSubtitle = false

                for (attempt in 0..2) {
                    try {
                        val responseText = subSourceService.downloadSubtitle(sub.subtitleId).use { body ->
                            SubSourceService.extractSubtitleContent(body.byteStream())
                        }
                        if (responseText.isNotBlank()) {
                            val cues = SubtitleParser.parse(responseText)
                            if (cues.isEmpty()) {
                                invalidSubtitle = true
                            } else {
                                rawText = responseText
                                parsedCues = cues
                            }
                            break
                        }
                    } catch (error: Exception) {
                        lastDownloadError = error
                    }

                    if (attempt < 2) delay(500L * (attempt + 1))
                }

                val subtitleContent = rawText
                if (subtitleContent != null) {
                    val saved = storageManager.saveSubtitle(
                        subtitleId = sub.subtitleId,
                        mediaKey = mediaKey,
                        releaseName = sub.displayReleaseName,
                        language = sub.language,
                        content = subtitleContent
                    )
                    activeExternalCues = parsedCues
                    activeExternalSubName = sub.displayReleaseName
                    subtitleOffsetSec = 0f
                    selectSubtitleTrack(-1)
                    storageUpdateKey++
                    val message = if (saved) {
                        "Subtitle tersimpan & aktif! (${parsedCues.size} baris)"
                    } else {
                        "Subtitle aktif, tetapi gagal disimpan ke perangkat"
                    }
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                } else {
                    val message = when {
                        invalidSubtitle -> "Format subtitle tidak valid"
                        lastDownloadError != null -> "Gagal mengunduh subtitle: ${lastDownloadError?.message ?: "Koneksi bermasalah"}"
                        else -> "Respons subtitle kosong setelah dicoba ulang"
                    }
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Gagal mengunduh subtitle: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                downloadingSubtitleId = null
            }
        }
    }

    // Auto-search SubSource when opening subtitle dialog if results not yet fetched
    LaunchedEffect(showSubtitleDialog, mediaKey) {
        if (showSubtitleDialog && allSubSourceSubtitles.isEmpty() && !isSubSourceSearching) {
            loadSubtitlesAutomatically(false)
        }
    }

    // Resolution / Quality dialog state
    var showResolutionDialog by remember { mutableStateOf(false) }
    var selectedResolution by remember { mutableStateOf("Auto") }
    val resolutionOptions = listOf("Auto", "1080p (Full HD)", "720p (HD)", "480p (SD)", "360p")

    // Speed dialog state (2x - 8x)
    var showSpeedDialog by remember { mutableStateOf(false) }
    var isCinemaSeatPickerMode by remember { mutableStateOf(false) }
    var isCinemaIframeInteractive by remember { mutableStateOf(false) }
    var isCinemaGyroEnabled by remember { mutableStateOf(false) }
    var showCinemaGyroDialog by remember { mutableStateOf(false) }
    var cinemaVrMode by remember { mutableStateOf("OFF") }
    var cinemaAutoplayGeneration by remember { mutableIntStateOf(0) }
    var cinemaZoomPercent by remember { mutableIntStateOf(100) }
    val cinemaViewAngles = remember { floatArrayOf(0f, 0f) }
    var showCinemaViewerNames by remember { mutableStateOf(true) }
    var showCinemaViewDialog by remember { mutableStateOf(false) }
    var selectedSeatRow by remember { mutableIntStateOf(4) }
    var selectedSeatColumn by remember { mutableIntStateOf(7) }
    val latestSeatRowState = rememberUpdatedState(selectedSeatRow)
    val latestSeatColumnState = rememberUpdatedState(selectedSeatColumn)
    val latestCinemaSeatPickerState = rememberUpdatedState(isCinemaSeatPickerMode)
    val toggleCinemaViewerNames = {
        showCinemaViewerNames = !showCinemaViewerNames
        cinemaWebViewInstance?.evaluateJavascript(
            "window.__pendingCinemaViewerNamesVisible = $showCinemaViewerNames;" +
                "window.setCinemaPartyViewersVisible && window.setCinemaPartyViewersVisible($showCinemaViewerNames);",
            null
        )
        userInteractionCounter++
    }
    DisposableEffect(
        isCinema3dEnabled,
        isCinemaGyroEnabled,
        cinemaWebViewReady,
        cinemaWebViewInstance
    ) {
        if (!isCinema3dEnabled || !isCinemaGyroEnabled) {
            cinemaWebViewInstance?.evaluateJavascript(
                "window.setCinemaGyroEnabled && window.setCinemaGyroEnabled(false);",
                null
            )
            return@DisposableEffect onDispose { }
        }
        cinemaWebViewInstance?.evaluateJavascript(
            "window.setCinemaGyroEnabled && window.setCinemaGyroEnabled(true);",
            null
        )
        onDispose {
            cinemaWebViewInstance?.evaluateJavascript(
                "window.setCinemaGyroEnabled && window.setCinemaGyroEnabled(false);",
                null
            )
        }
    }
    DisposableEffect(
        isCinema3dEnabled,
        isCinemaGyroEnabled,
        cinemaWebViewReady,
        cinemaWebViewInstance
    ) {
        val theaterView = cinemaWebViewInstance
        if (!isCinema3dEnabled || !isCinemaGyroEnabled || !cinemaWebViewReady || theaterView == null) {
            return@DisposableEffect onDispose { }
        }

        val sensorManager = context.getSystemService(android.content.Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (sensorManager == null || rotationSensor == null) {
            android.util.Log.e("Cinema3D", "No Android rotation-vector sensor is available")
            Toast.makeText(context, "Sensor gyro tidak tersedia di perangkat ini", Toast.LENGTH_LONG).show()
            return@DisposableEffect onDispose { }
        }

        val rotationMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)
        val sensorListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type != rotationSensor.type) return
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                val alpha = -Math.toDegrees(orientationAngles[0].toDouble())
                val beta = Math.toDegrees(orientationAngles[1].toDouble())
                val gamma = Math.toDegrees(orientationAngles[2].toDouble())
                theaterView.post {
                    theaterView.evaluateJavascript(
                        "window.setCinemaNativeGyroAngles && window.setCinemaNativeGyroAngles($alpha, $beta, $gamma);",
                        null
                    )
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (!sensorManager.registerListener(sensorListener, rotationSensor, SensorManager.SENSOR_DELAY_GAME)) {
            android.util.Log.e("Cinema3D", "Failed to register Android rotation-vector sensor")
            Toast.makeText(context, "Gagal mengaktifkan sensor gyro", Toast.LENGTH_LONG).show()
            return@DisposableEffect onDispose { }
        }
        onDispose {
            sensorManager.unregisterListener(sensorListener)
        }
    }
    LaunchedEffect(showEpisodePicker, pickerSeason, playerState.movie.idString) {
        if (showEpisodePicker && playerState.movie.isTv) {
            viewModel.loadPlayerSeasonEpisodes(pickerSeason)
        }
    }
    var selectedSpeed by remember { mutableStateOf("1.0x") }
    val speedOptions = listOf("1.0x", "1.25x", "1.5x", "2.0x", "3.0x", "4.0x", "6.0x", "8.0x")

    val mainUiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isInPipMode = mainUiState.isInPipMode
    val canShowPlaybackControls = showControls && !isInPipMode && isPartyHost
    val isCinema3dWatchParty = activePartyRoom?.cinema3dEnabled == true
    val canShowCinemaToolbar = isCinema3dEnabled &&
        showControls &&
        !isInPipMode &&
        isPartyHost

    LaunchedEffect(activePartyRoom?.id, activePartyRoom?.cinema3dEnabled) {
        activePartyRoom?.let { room ->
            isCinema3dEnabled = room.cinema3dEnabled
            isCinemaIframeInteractive = false
            isCinemaGyroEnabled = false
            cinemaVrMode = "OFF"
            showCinemaViewerNames = true
        }
    }

    LaunchedEffect(
        activePartyRoom?.id,
        activePartyRoom?.seatAssignments,
        watchPartyState?.participants,
        watchPartyState?.currentUserId,
        isCinema3dEnabled
    ) {
        val room = activePartyRoom ?: return@LaunchedEffect
        if (!room.cinema3dEnabled) return@LaunchedEffect
        val userId = watchPartyState?.currentUserId.orEmpty()
        val seatId = room.seatAssignments[userId]
            ?: watchPartyState?.participants?.firstOrNull { it.id == userId }?.seatId
            ?: return@LaunchedEffect
        val row = seatId.firstOrNull()?.minus('A') ?: return@LaunchedEffect
        val column = seatId.drop(1).toIntOrNull()?.minus(1) ?: return@LaunchedEffect
        if (row !in 0..7 || column !in 0..15) return@LaunchedEffect
        if (selectedSeatRow != row || selectedSeatColumn != column) {
            cinemaViewAngles[0] = 0f
            cinemaViewAngles[1] = 0f
        }
        selectedSeatRow = row
        selectedSeatColumn = column
    }

    LaunchedEffect(
        activePartyRoom?.id,
        activePartyRoom?.seatAssignments,
        watchPartyState?.participants,
        cinemaWebViewInstance,
        cinemaWebViewReady
    ) {
        val room = activePartyRoom
        if (room == null || !room.cinema3dEnabled) {
            cinemaWebViewInstance?.evaluateJavascript(
                "window.__pendingCinemaPartyViewers = [];" +
                    "window.setCinemaPartyViewers && window.setCinemaPartyViewers([]);",
                null
            )
            return@LaunchedEffect
        }
        val theaterView = cinemaWebViewInstance
        if (!cinemaWebViewReady || theaterView == null) return@LaunchedEffect
        val viewers = JSONArray()
        val localUserId = watchPartyState?.currentUserId.orEmpty()
        watchPartyState?.participants.orEmpty()
            .filterNot { it.id == localUserId }
            .forEach { participant ->
            val seatId = participant.seatId.ifBlank { room.seatAssignments[participant.id].orEmpty() }
            if (seatId.isBlank()) return@forEach
            viewers.put(
                JSONObject()
                    .put("id", participant.id)
                    .put("name", participant.name.take(24))
                    .put("seat", seatId)
                    .put("isHost", participant.id == room.hostUid)
                    .put("avatar", participant.avatarType)
            )
        }
        val json = JSONObject.quote(viewers.toString())
        theaterView.evaluateJavascript(
            "window.__pendingCinemaPartyViewers = JSON.parse($json);" +
                "window.setCinemaPartyViewers && window.setCinemaPartyViewers(window.__pendingCinemaPartyViewers);" +
                "window.__pendingCinemaViewerNamesVisible = $showCinemaViewerNames;" +
                "window.setCinemaPartyViewersVisible && window.setCinemaPartyViewersVisible($showCinemaViewerNames);",
            null
        )
    }

    LaunchedEffect(
        isCinema3dEnabled,
        playerState.streamUrl,
        currentSelectedServerName,
        cinemaWebViewReady
    ) {
        val generation = ++cinemaAutoplayGeneration
        if (!isCinema3dEnabled || currentSelectedServerName !in setOf("Server 6", "Server 7", "Server 8")) {
            return@LaunchedEffect
        }
        var attempts = 0
        while ((cinemaWebViewInstance == null || !cinemaWebViewReady) && attempts < 40) {
            delay(500)
            attempts++
        }
        val theaterView = cinemaWebViewInstance
        if (theaterView == null || !cinemaWebViewReady) {
            android.util.Log.w("Cinema3D", "Server autoplay skipped: theater WebView was not created")
            return@LaunchedEffect
        }
        autoPlayCinemaPlayerWhenReady(theaterView, {
            cinemaAutoplayGeneration == generation
        })
    }

    LaunchedEffect(isInPipMode) {
        if (isInPipMode) {
            showSubtitleDialog = false
            showResolutionDialog = false
            showSpeedDialog = false
            showCinemaViewDialog = false
            isCinemaSeatPickerMode = false
            showControls = false
        }
    }

    val applyPlaybackSpeed: (String) -> Unit = { speedStr ->
        selectedSpeed = speedStr
        val speedNum = speedStr.replace("x", "").toFloatOrNull() ?: 1.0f
        val js = """
            (function() {
                function getAllWins(root) {
                    var res = [];
                    function scan(w) {
                        if (!w) return;
                        try { res.push(w); for (var i = 0; i < w.frames.length; i++) scan(w.frames[i]); } catch(e) {}
                    }
                    scan(root);
                    return res;
                }
                var wins = getAllWins(window);
                for (var wi = 0; wi < wins.length; wi++) {
                    try {
                        var vList = wins[wi].document.querySelectorAll('video');
                        for (var i = 0; i < vList.length; i++) {
                            vList[i].playbackRate = $speedNum;
                        }
                        if (typeof wins[wi].jwplayer === 'function') {
                            var jw = wins[wi].jwplayer();
                            if (jw && typeof jw.setPlaybackRate === 'function') jw.setPlaybackRate($speedNum);
                        }
                    } catch(e) {}
                }
            })();
        """.trimIndent()
        webViewInstance?.evaluateJavascript(js, null)
    }

    // Apply video quality/resolution via JWPlayer quality levels or HLS.js
    val applyResolution: (String) -> Unit = { res ->
        selectedResolution = res
        // Map label -> target height in px (0 = auto)
        val targetHeight = when (res) {
            "1080p (Full HD)" -> 1080
            "720p (HD)"       -> 720
            "480p (SD)"       -> 480
            "360p"            -> 360
            else              -> 0  // Auto
        }
        val js = """
            (function() {
                var targetH = $targetHeight;

                function getAllWins(root) {
                    var res = [];
                    function scan(w) {
                        if (!w) return;
                        try { res.push(w); for (var i = 0; i < w.frames.length; i++) scan(w.frames[i]); } catch(e) {}
                    }
                    scan(root);
                    return res;
                }
                var wins = getAllWins(window);

                for (var wi = 0; wi < wins.length; wi++) {
                    var win = wins[wi];
                    try {
                        // 1. JWPlayer quality levels
                        if (typeof win.jwplayer === 'function') {
                            var jw = win.jwplayer();
                            if (jw && typeof jw.getQualityLevels === 'function') {
                                var levels = jw.getQualityLevels();
                                if (levels && levels.length > 0) {
                                    if (targetH === 0) {
                                        // Auto = highest quality JW supports
                                        jw.setCurrentQuality(0);
                                    } else {
                                        var bestIdx = -1;
                                        var bestDiff = 99999;
                                        for (var i = 0; i < levels.length; i++) {
                                            var h = levels[i].height || 0;
                                            var diff = Math.abs(h - targetH);
                                            if (diff < bestDiff) { bestDiff = diff; bestIdx = i; }
                                        }
                                        if (bestIdx >= 0) jw.setCurrentQuality(bestIdx);
                                    }
                                }
                            }
                        }
                    } catch(e) {}

                    try {
                        // 2. HLS.js (if player uses it internally)
                        if (win.Hls || win.hls) {
                            var hls = win.hls || (win.Hls && win.Hls.instances && win.Hls.instances[0]);
                            if (hls && hls.levels) {
                                if (targetH === 0) {
                                    hls.currentLevel = -1; // auto
                                } else {
                                    var bestI = -1, bestD = 99999;
                                    for (var i = 0; i < hls.levels.length; i++) {
                                        var h = hls.levels[i].height || 0;
                                        var d = Math.abs(h - targetH);
                                        if (d < bestD) { bestD = d; bestI = i; }
                                    }
                                    if (bestI >= 0) hls.currentLevel = bestI;
                                }
                            }
                        }
                    } catch(e) {}

                    try {
                        // 3. VideoJS quality menu (if plugin present)
                        if (typeof win.videojs === 'function') {
                            var players = win.videojs.getPlayers ? win.videojs.getPlayers() : {};
                            for (var k in players) {
                                var vp = players[k];
                                if (vp && vp.qualityLevels) {
                                    var ql = vp.qualityLevels();
                                    for (var qi = 0; qi < ql.length; qi++) {
                                        var h = ql[qi].height || 0;
                                        ql[qi].enabled = (targetH === 0) || (Math.abs(h - targetH) < 60);
                                    }
                                }
                            }
                        }
                    } catch(e) {}
                }
                return "ok";
            })();
        """.trimIndent()
        webViewInstance?.evaluateJavascript(js, null)
    }

    // Query available subtitles from WebView (Vidstack/VidNest, JWPlayer, ArtPlayer, and HTML5 textTracks across all frames)
    val fetchSubtitles: () -> Unit = {
        if (currentSelectedServerName in setOf("Server 1", "Server 2", "Server 3", "Server 4") &&
            userSelectedSubtitleId == null
        ) {
            selectSubtitleTrack(-1)
        }
        if (isCinema3dEnabled) {
            dispatchCinemaPlayerCommand(cinemaWebViewInstance, "refresh")
        }
        val js = if (isCinema3dEnabled) {
            "window.__cinemaSubtitleTracks || ''"
        } else {
            """
            (function() {
                function getAllWins(root) {
                    var res = [];
                    function scan(w) {
                        if (!w) return;
                        try {
                            res.push(w);
                            for (var i = 0; i < w.frames.length; i++) {
                                scan(w.frames[i]);
                            }
                        } catch(e) {}
                    }
                    scan(root);
                    return res;
                }

                var allWins = getAllWins(window);

                // 1. Check all windows for Vidstack media-player (Used by VidNest, etc.)
                // NOTE: We use the global textTracks index (position in mp.textTracks array)
                // so selectSubtitleTrack can call remoteControl.changeTextTrackMode(index, mode)
                for (var wIdx = 0; wIdx < allWins.length; wIdx++) {
                    var win = allWins[wIdx];
                    try {
                        var mpList = win.document.querySelectorAll('media-player');
                        for (var mi = 0; mi < mpList.length; mi++) {
                            var mp = mpList[mi];
                            var tt = mp.textTracks;
                            var trkArr = [];
                            if (tt) {
                                if (typeof tt.toArray === 'function') {
                                    trkArr = tt.toArray();
                                } else if (Array.isArray(tt)) {
                                    trkArr = tt;
                                } else if (tt.length !== undefined) {
                                    trkArr = Array.from(tt);
                                }
                            }
                            if (trkArr.length > 0) {
                                var list = [];
                                var anyActive = false;
                                for (var i = 0; i < trkArr.length; i++) {
                                    var t = trkArr[i];
                                    var k = t.kind || 'subtitles';
                                    if (k === 'subtitles' || k === 'captions' || !t.kind) {
                                        var lbl = t.label || t.language || ("Subtitle " + (i + 1));
                                        if (lbl.toLowerCase().indexOf('loading') !== -1 && trkArr.length === 1) continue;
                                        var isAct = (t.mode === 'showing' || t.selected === true);
                                        if (isAct) anyActive = true;
                                        // Store global textTracks index (i) for use with remoteControl.changeTextTrackMode
                                        list.push(i + "|" + lbl + "|" + (isAct ? "1" : "0"));
                                    }
                                }
                                if (list.length > 0) {
                                    list.unshift("-1|Off|" + (anyActive ? "0" : "1"));
                                    return "vidstack::" + list.join(";;");
                                }
                            }
                        }
                    } catch(e) {}
                }

                // 2. Check all windows for JWPlayer captions
                for (var wIdx = 0; wIdx < allWins.length; wIdx++) {
                    var win = allWins[wIdx];
                    try {
                        if (typeof win.jwplayer === 'function') {
                            var p = win.jwplayer();
                            if (p && typeof p.getCaptionsList === 'function') {
                                var caps = p.getCaptionsList();
                                if (caps && caps.length > 1) {
                                    var cur = p.getCurrentCaptions ? p.getCurrentCaptions() : 0;
                                    var list = [];
                                    for (var i = 0; i < caps.length; i++) {
                                        var c = caps[i];
                                        var lbl = c.label || c.name || (i === 0 ? "Off" : ("Subtitle " + i));
                                        var isAct = (i === cur);
                                        list.push(i + "|" + lbl + "|" + (isAct ? "1" : "0"));
                                    }
                                    return "jw::" + list.join(";;");
                                }
                            }
                        }
                    } catch(e) {}
                }

                // 3. Check all windows for ArtPlayer
                for (var wIdx = 0; wIdx < allWins.length; wIdx++) {
                    var win = allWins[wIdx];
                    try {
                        var art = win.art || win.artplayer;
                        if (art && art.subtitle) {
                            if (art.option && art.option.subtitle) {
                                var subOpt = art.option.subtitle;
                                var list = [];
                                var isAct = art.subtitle.show !== false;
                                var lbl = subOpt.name || subOpt.label || "Default Subtitle";
                                list.push("0|" + lbl + "|" + (isAct ? "1" : "0"));
                                list.unshift("-1|Off|" + (isAct ? "0" : "1"));
                                return "art::" + list.join(";;");
                            }
                        }
                    } catch(e) {}
                }

                // 4. Check all windows for HTML5 video textTracks & track elements
                for (var wIdx = 0; wIdx < allWins.length; wIdx++) {
                    var win = allWins[wIdx];
                    try {
                        var vList = win.document.querySelectorAll('video');
                        for (var vi = 0; vi < vList.length; vi++) {
                            var v = vList[vi];
                            var tracks = v.textTracks;
                            if (tracks && tracks.length > 0) {
                                var list = [];
                                var anyActive = false;
                                for (var i = 0; i < tracks.length; i++) {
                                    var t = tracks[i];
                                    if (t.kind === 'subtitles' || t.kind === 'captions' || !t.kind) {
                                        var isAct = (t.mode === 'showing');
                                        if (isAct) anyActive = true;
                                        var trkLabel = t.label || t.language || ("Track " + (i + 1));
                                        list.push(i + "|" + trkLabel + "|" + (isAct ? "1" : "0"));
                                    }
                                }
                                if (list.length > 0) {
                                    list.unshift("-1|Off|" + (anyActive ? "0" : "1"));
                                    return "html5::" + list.join(";;");
                                }
                            }
                            var domTracks = v.querySelectorAll('track');
                            if (domTracks && domTracks.length > 0) {
                                var list = [];
                                var anyActive = false;
                                for (var ti = 0; ti < domTracks.length; ti++) {
                                    var dt = domTracks[ti];
                                    var k = dt.kind || 'subtitles';
                                    if (k === 'subtitles' || k === 'captions' || !dt.kind) {
                                        var trkLabel = dt.label || dt.srclang || ("Track " + (ti + 1));
                                        var isAct = dt.default || (dt.getAttribute('default') !== null);
                                        if (isAct) anyActive = true;
                                        list.push(ti + "|" + trkLabel + "|" + (isAct ? "1" : "0"));
                                    }
                                }
                                if (list.length > 0) {
                                    list.unshift("-1|Off|" + (anyActive ? "0" : "1"));
                                    return "html5::" + list.join(";;");
                                }
                            }
                        }
                    } catch(e) {}
                }

                return "";
            })();
        """.trimIndent()
        }

        webViewInstance?.evaluateJavascript(js) { res ->
            val clean = res?.replace("\"", "")?.trim() ?: ""
            if (clean.isNotEmpty() && clean.contains("|")) {
                val isJw = clean.startsWith("jw::")
                val isVidstack = clean.startsWith("vidstack::")
                val isArt = clean.startsWith("art::")
                val source = when {
                    isJw -> "jw"
                    isVidstack -> "vidstack"
                    isArt -> "art"
                    else -> "html5"
                }
                val payload = clean
                    .removePrefix("jw::")
                    .removePrefix("vidstack::")
                    .removePrefix("art::")
                    .removePrefix("html5::")
                val entries = payload.split(";;")
                val newTracks = mutableListOf<PlayerSubtitleTrack>()
                var detectedActiveId = -1

                for (entry in entries) {
                    val parts = entry.split("|")
                    if (parts.size >= 3) {
                        val id = parts[0].toIntOrNull() ?: -1
                        val label = parts[1]
                        val isActive = parts[2] == "1"
                        if (isActive) detectedActiveId = id
                        newTracks.add(PlayerSubtitleTrack(id = id, label = label, isActive = isActive, source = source))
                    }
                }

                // If user already made an explicit selection, enforce it rather than resetting to Off
                val effectiveActiveId = userSelectedSubtitleId ?: detectedActiveId
                activeSubtitleTrackId = effectiveActiveId

                val resolvedTracks = newTracks.map { track ->
                    track.copy(isActive = (track.id == effectiveActiveId) || (track.id < 0 && effectiveActiveId < 0))
                }

                subtitleTracks.clear()
                subtitleTracks.addAll(resolvedTracks)
            }
        }
    }

    // JavaScript controller for HTML5 video playback, seeking, and timeline sync
    val executeVideoAction: (String) -> Unit = { action ->
        if (isCinema3dEnabled) {
            dispatchCinemaPlayerCommand(cinemaWebViewInstance, action)
        } else {
            val js = when (action) {
            "toggle_play_pause" -> """
                (function() {
                    function findVideo(win) {
                        try {
                            var v = win.document.querySelector('video');
                            if (v) return { video: v, win: win };
                            for (var i = 0; i < win.frames.length; i++) {
                                var fv = findVideo(win.frames[i]);
                                if (fv) return fv;
                            }
                        } catch(e) {}
                        return null;
                    }
                    var target = findVideo(window);
                    if (target && target.video) {
                        var v = target.video;
                        var win = target.win;
                        
                        var isPaused = v.paused;
                        if (win.jwplayer && typeof win.jwplayer === 'function') {
                            try {
                                var jwState = win.jwplayer().getState();
                                if (jwState === 'paused' || jwState === 'idle') isPaused = true;
                                else if (jwState === 'playing') isPaused = false;
                            } catch(e) {}
                        }

                        if (isPaused) {
                            window.__userWantsPaused = false;
                            try { win.__userWantsPaused = false; } catch(e) {}
                            try { if (win.jwplayer && typeof win.jwplayer === 'function') win.jwplayer().play(); } catch(e) {}
                            try {
                                var mp = win.document.querySelector('media-player');
                                if (mp) {
                                    if (typeof mp.play === 'function') mp.play();
                                    else if (mp.remoteControl && typeof mp.remoteControl.play === 'function') mp.remoteControl.play();
                                }
                            } catch(e) {}
                            v.play().catch(function(){});
                            return "playing";
                        } else {
                            window.__userWantsPaused = true;
                            try { win.__userWantsPaused = true; } catch(e) {}
                            try { if (win.jwplayer && typeof win.jwplayer === 'function') win.jwplayer().pause(); } catch(e) {}
                            try {
                                var mp = win.document.querySelector('media-player');
                                if (mp) {
                                    if (typeof mp.pause === 'function') mp.pause();
                                    else if (mp.remoteControl && typeof mp.remoteControl.pause === 'function') mp.remoteControl.pause();
                                }
                            } catch(e) {}
                            v.pause();
                            return "paused";
                        }
                    }
                    var evt = new KeyboardEvent('keydown', {'keyCode': 32, 'which': 32, 'bubbles': true});
                    document.dispatchEvent(evt);
                    return "toggled";
                })();
            """.trimIndent()

            "rewind_10" -> """
                (function() {
                    function findVideo(win) {
                        try {
                            var v = win.document.querySelector('video');
                            if (v) return { video: v, win: win };
                            for (var i = 0; i < win.frames.length; i++) {
                                var fv = findVideo(win.frames[i]);
                                if (fv) return fv;
                            }
                        } catch(e) {}
                        return null;
                    }
                    var target = findVideo(window);
                    if (target && target.video) {
                        var v = target.video;
                        v.currentTime = Math.max(0, v.currentTime - 10);
                        try {
                            var mp = target.win.document.querySelector('media-player');
                            if (mp) mp.currentTime = v.currentTime;
                        } catch(e) {}
                        return "rewound";
                    }
                    var evt = new KeyboardEvent('keydown', {'keyCode': 37, 'which': 37, 'bubbles': true});
                    document.dispatchEvent(evt);
                    return "fallback";
                })();
            """.trimIndent()

            "forward_10" -> """
                (function() {
                    function findVideo(win) {
                        try {
                            var v = win.document.querySelector('video');
                            if (v) return { video: v, win: win };
                            for (var i = 0; i < win.frames.length; i++) {
                                var fv = findVideo(win.frames[i]);
                                if (fv) return fv;
                            }
                        } catch(e) {}
                        return null;
                    }
                    var target = findVideo(window);
                    if (target && target.video) {
                        var v = target.video;
                        v.currentTime = v.currentTime + 10;
                        try {
                            var mp = target.win.document.querySelector('media-player');
                            if (mp) mp.currentTime = v.currentTime;
                        } catch(e) {}
                        return "forwarded";
                    }
                    var evt = new KeyboardEvent('keydown', {'keyCode': 39, 'which': 39, 'bubbles': true});
                    document.dispatchEvent(evt);
                    return "fallback";
                })();
            """.trimIndent()

            else -> ""
        }

            if (js.isNotEmpty()) {
                webViewInstance?.evaluateJavascript(js) { res ->
                    val clean = res?.replace("\"", "") ?: ""
                    if (clean == "playing") {
                        isPlaying = true
                    } else if (clean == "paused") {
                        isPlaying = false
                    }
                }
            }
        }
    }

    val toggleVideoMute: () -> Unit = {
        if (isCinema3dEnabled) {
            val muted = !isMuted
            isMuted = muted
            dispatchCinemaPlayerCommand(
                cinemaWebViewInstance,
                "mute",
                JSONObject().put("muted", muted)
            )
        } else {
            val js = """
            (function() {
                function findVideo(win) {
                    try {
                        var video = win.document.querySelector('video');
                        if (video) return { video: video, win: win };
                        for (var i = 0; i < win.frames.length; i++) {
                            var found = findVideo(win.frames[i]);
                            if (found) return found;
                        }
                    } catch(e) {}
                    return null;
                }
                var target = findVideo(window);
                if (!target) return "unavailable";
                var muted = !target.video.muted;
                target.video.muted = muted;
                if (!muted && target.video.volume === 0) {
                    var level = typeof window.__watchPartyMovieVolume === 'number'
                        ? window.__watchPartyMovieVolume
                        : 1;
                    target.video.volume = level > 0 ? level : 1;
                }
                try {
                    if (target.win.jwplayer && typeof target.win.jwplayer === 'function') {
                        var jw = target.win.jwplayer();
                        if (jw.setMute) jw.setMute(muted);
                        if (!muted && jw.setVolume) jw.setVolume(Math.round(target.video.volume * 100));
                    }
                } catch(e) {}
                try {
                    var player = target.win.document.querySelector('media-player');
                    if (player) {
                        player.muted = muted;
                        if (!muted && target.video.volume === 0) player.volume = 1;
                    }
                } catch(e) {}
                return muted ? "muted" : "unmuted";
            })();
        """.trimIndent()
            webViewInstance?.evaluateJavascript(js) { result ->
                when (result?.replace("\"", "")?.trim()) {
                    "muted" -> isMuted = true
                    "unmuted" -> isMuted = false
                }
            }
        }
    }

    // Seek to specific timestamp
    val seekToSeconds: (Float) -> Unit = { targetSec ->
        if (isCinema3dEnabled) {
            dispatchCinemaPlayerCommand(
                cinemaWebViewInstance,
                "seek",
                JSONObject().put("seconds", targetSec)
            )
        } else {
        val js = """
            (function() {
                function findVideo(win) {
                    try {
                        var v = win.document.querySelector('video');
                        if (v) return { video: v, win: win };
                        for (var i = 0; i < win.frames.length; i++) {
                            var fv = findVideo(win.frames[i]);
                            if (fv) return fv;
                        }
                    } catch(e) {}
                    return null;
                }
                var target = findVideo(window);
                if (target && target.video) {
                    target.video.currentTime = $targetSec;
                    try {
                        var mp = target.win.document.querySelector('media-player');
                        if (mp) mp.currentTime = $targetSec;
                    } catch(e) {}
                }
            })();
        """.trimIndent()
        webViewInstance?.evaluateJavascript(js, null)
        }
    }

    val syncPartyPositionToHost: (Double) -> Unit = { position ->
        val target = position.toFloat()
        val tolerance = if (activePartyRoom?.cinema3dEnabled == true) 1.25f else 3f
        if (kotlin.math.abs(currentTimeSec - target) > tolerance) {
            seekToSeconds(target)
            currentTimeSec = target
        }
    }

    val broadcastPartyPlaybackAfterReload: () -> Unit = {
        if (activePartyRoom != null && isPartyHost) {
            coroutineScope.launch {
                repeat(12) { attempt ->
                    delay(if (attempt == 0) 800L else 1000L)
                    val action = if (isPlaying) "sync_play" else "sync_pause"
                    currentOnWatchPartyPlayback(action, currentTimeSec)
                    if (playerState.webProgress >= 100) {
                        if (attempt >= 2) return@launch
                    }
                }
            }
        }
    }

    val reloadPartyPlayer: () -> Unit = {
        playbackObservedForStream = false
        webViewInstance?.reload()
        broadcastPartyPlaybackAfterReload()
    }

    val selectPartyServer: (String) -> Unit = { serverName ->
        onServerSelected(serverName)
        if (activePartyRoom != null && isPartyHost) {
            currentOnWatchPartyPlayback("server:$serverName", currentTimeSec)
            coroutineScope.launch {
                repeat(10) { attempt ->
                    delay(if (attempt == 0) 1200L else 1000L)
                    val action = if (isPlaying) "sync_play" else "sync_pause"
                    currentOnWatchPartyPlayback(action, currentTimeSec)
                    if (playerState.webProgress >= 100 && attempt >= 2) return@launch
                }
            }
        }
    }

    LaunchedEffect(activePartyRoom?.playbackId, playerState.webProgress, playerState.streamUrl) {
        val room = activePartyRoom ?: return@LaunchedEffect
        if (room.playbackId.isBlank() || room.playbackId == lastAppliedPartyPlaybackId) return@LaunchedEffect
        if (room.playbackBy == watchPartyState?.currentUserId) return@LaunchedEffect
        lastAppliedPartyPlaybackId = room.playbackId
        when {
            room.playbackAction == "sync" -> {
                syncPartyPositionToHost(room.playbackPosition)
            }
            room.playbackAction == "sync_play" || room.playbackAction == "sync_pause" -> {
                syncPartyPositionToHost(room.playbackPosition)
                val action = if (room.playbackAction == "sync_play") "play" else "pause"
                isPlaying = action == "play"
                if (isCinema3dEnabled) {
                    dispatchCinemaPlayerCommand(cinemaWebViewInstance, action)
                } else {
                    val js = "(function(){function scan(w){try{var v=w.document.querySelector('video');if(v)v.$action();if(w.jwplayer&&typeof w.jwplayer==='function')w.jwplayer().$action();for(var i=0;i<w.frames.length;i++)scan(w.frames[i]);}catch(e){}}scan(window);})()"
                    webViewInstance?.evaluateJavascript(js, null)
                }
            }
            room.playbackAction == "play" -> {
                syncPartyPositionToHost(room.playbackPosition)
                if (isCinema3dEnabled) {
                    dispatchCinemaPlayerCommand(cinemaWebViewInstance, "play")
                } else {
                    webViewInstance?.evaluateJavascript(
                        "(function(){function scan(w){try{var v=w.document.querySelector('video');if(v)v.play().catch(function(){});if(w.jwplayer&&typeof w.jwplayer==='function')w.jwplayer().play();for(var i=0;i<w.frames.length;i++)scan(w.frames[i]);}catch(e){}}scan(window);})()",
                        null
                    )
                }
            }
            room.playbackAction == "pause" -> {
                syncPartyPositionToHost(room.playbackPosition)
                if (isCinema3dEnabled) {
                    dispatchCinemaPlayerCommand(cinemaWebViewInstance, "pause")
                } else {
                    webViewInstance?.evaluateJavascript(
                        "(function(){function scan(w){try{var v=w.document.querySelector('video');if(v)v.pause();if(w.jwplayer&&typeof w.jwplayer==='function')w.jwplayer().pause();for(var i=0;i<w.frames.length;i++)scan(w.frames[i]);}catch(e){}}scan(window);})()",
                        null
                    )
                }
            }
            room.playbackAction == "toggle_play_pause" -> executeVideoAction("toggle_play_pause")
            room.playbackAction == "rewind_10" -> executeVideoAction("rewind_10")
            room.playbackAction == "forward_10" -> executeVideoAction("forward_10")
            room.playbackAction.startsWith("server:") -> {
                val serverName = room.playbackAction.removePrefix("server:")
                onServerSelected(serverName)
                syncPartyPositionToHost(room.playbackPosition)
            }
            room.playbackAction.startsWith("episode:") -> {
                val selection = room.playbackAction.removePrefix("episode:").split(":")
                val season = selection.getOrNull(0)?.toIntOrNull()
                val episode = selection.getOrNull(1)?.toIntOrNull()
                if (season != null && episode != null) viewModel.switchEpisode(season, episode)
            }
        }
    }

    // Sync timeline data from video element (current time, duration, paused state)
    // NEVER forces play() in sync loop to ensure user pause is strictly respected
    LaunchedEffect(playerState.streamUrl, currentSelectedServerName, isCinema3dEnabled) {
        currentTimeSec = 0f
        durationSec = 0f
        hasInitialSeekDone = false
        subtitleTracks.clear()
        // Reset the user-pause intent flag in the WebView for new stream
        webViewInstance?.evaluateJavascript("window.__userWantsPaused = false;", null)
        // Stop any existing subtitle poll from previous stream
        webViewInstance?.evaluateJavascript(
            "if(window._cartoonSubPoll){clearInterval(window._cartoonSubPoll);window._cartoonSubPoll=null;}",
            null
        )
        webViewInstance?.evaluateJavascript(AdBlockWebViewClient.AD_BLOCK_CSS_JS, null)

        // Retry autoplay briefly while slower embed servers initialize their video iframe.
        delay(1200)
        val initialAutoPlayJs = """
            (function() {
                function findVideo(win) {
                    try {
                        var v = win.document.querySelector('video');
                        if (v) return { video: v, win: win };
                        for (var i = 0; i < win.frames.length; i++) {
                            var fv = findVideo(win.frames[i]);
                            if (fv) return fv;
                        }
                    } catch(e) {}
                    return null;
                }
                var shouldAutoClickEmbed = ${!isCinema3dEnabled && currentSelectedServerName in setOf("Server 6", "Server 7", "Server 8")};
                window.__cartoonAutoClickPerformed = false;
                window.__cartoonAutoPlayStarted = false;
                function tryClickStart(root) {
                    var selectors = 'button, [role="button"], video, .jw-display-icon-container, .jw-icon-play, .vjs-big-play-button, .vjs-big-play-button:before, .plyr__control--overlaid, .play-button, .playBtn, .player-play, .icon-play, [data-testid*="play" i], [aria-label*="play" i], [title*="play" i], [class*="play-button" i], [class*="play_btn" i], [id*="play" i]';
                    function scan(win) {
                        try {
                            var controls = win.document.querySelectorAll(selectors);
                            for (var i = 0; i < controls.length; i++) {
                                var control = controls[i];
                                if (control.getAttribute('data-cartoon-auto-clicked') === 'true' || control.disabled) continue;
                                var controlClass = (control.className || '').toString().toLowerCase();
                                var label = (
                                    (control.getAttribute('aria-label') || '') + ' ' +
                                    (control.getAttribute('title') || '') + ' ' +
                                    (control.innerText || control.textContent || '')
                                ).toLowerCase();
                                var knownPlayControl = /jw-display-icon-container|jw-icon-play|vjs-big-play-button|plyr__control--overlaid|icon-play|play-button|playbtn/.test(controlClass);
                                var playLabel = control.tagName === 'VIDEO' || label === 'play' || label === 'start' || label === 'watch' ||
                                    label.indexOf('play video') !== -1 || label.indexOf('click to play') !== -1 ||
                                    label.indexOf('start playback') !== -1 || label.indexOf('watch now') !== -1 ||
                                    /(^|[^a-z])(play|start)([^a-z]|$)/i.test(label);
                                if (label.indexOf('pause') !== -1 || label.indexOf('stop') !== -1 || (!knownPlayControl && !playLabel)) continue;
                                var rect = control.getBoundingClientRect();
                                var style = win.getComputedStyle(control);
                                if (rect.width <= 0 || rect.height <= 0 || style.display === 'none' || style.visibility === 'hidden' || style.opacity === '0') continue;
                                control.setAttribute('data-cartoon-auto-clicked', 'true');
                                window.__cartoonAutoClickPerformed = true;
                                control.click();
                                return true;
                            }
                            for (var j = 0; j < win.frames.length; j++) {
                                if (scan(win.frames[j])) return true;
                            }
                        } catch(e) {}
                        return false;
                    }
                    return scan(root);
                }
                function unmutePlayers() {
                    var targetVolume = typeof window.__watchPartyMovieVolume === 'number'
                        ? window.__watchPartyMovieVolume
                        : 1;
                    var wins = [];
                    function scan(win) {
                        try {
                            wins.push(win);
                            for (var i = 0; i < win.frames.length; i++) scan(win.frames[i]);
                        } catch(e) {}
                    }
                    scan(window);
                    for (var i = 0; i < wins.length; i++) {
                        try {
                            var frame = wins[i];
                            var videos = frame.document.querySelectorAll('video');
                            for (var j = 0; j < videos.length; j++) {
                                videos[j].defaultMuted = false;
                                videos[j].muted = false;
                                videos[j].volume = targetVolume;
                            }
                            if (frame.jwplayer && typeof frame.jwplayer === 'function') {
                                var jw = frame.jwplayer();
                                if (jw && typeof jw.setMute === 'function') jw.setMute(false);
                                if (jw && typeof jw.setVolume === 'function') jw.setVolume(Math.round(targetVolume * 100));
                            }
                            var players = frame.document.querySelectorAll('media-player');
                            for (var p = 0; p < players.length; p++) {
                                players[p].muted = false;
                                players[p].volume = targetVolume;
                            }
                        } catch(e) {}
                    }
                }
                unmutePlayers();
                if (window.__cartoonAudioRetry) clearInterval(window.__cartoonAudioRetry);
                var audioRetries = 0;
                window.__cartoonAudioRetry = setInterval(function() {
                    unmutePlayers();
                    audioRetries++;
                    if (audioRetries >= 60) {
                        clearInterval(window.__cartoonAudioRetry);
                        window.__cartoonAudioRetry = null;
                    }
                }, 500);
                if (window.__cartoonAutoPlayRetry) clearInterval(window.__cartoonAutoPlayRetry);
                var playAttempts = 0;
                function tryAutoPlay() {
                    if (window.__userWantsPaused) return true;
                    var target = findVideo(window);
                    if (!target || !target.video) {
                        if (shouldAutoClickEmbed) tryClickStart(window);
                        return false;
                    }

                    var frame = target.win;
                    var video = target.video;
                    try {
                        if (frame.jwplayer && typeof frame.jwplayer === 'function') {
                            var jw = frame.jwplayer();
                            var state = jw && jw.getState ? jw.getState() : '';
                            if (state === 'playing') {
                                window.__cartoonAutoPlayStarted = true;
                                return true;
                            }
                            if (state === 'idle' || state === 'paused' || state === 'buffering') {
                                jw.play();
                                if (shouldAutoClickEmbed) {
                                    tryClickStart(window);
                                }
                                return false;
                            }
                        }
                    } catch(e) {}

                    if (!video.currentSrc && video.readyState === 0) return false;
                    if ((video.paused || video.readyState < 2) && !window.__userWantsPaused) {
                        video.play().then(function() {
                            window.__cartoonAutoPlayStarted = true;
                        }).catch(function(){});
                        if (shouldAutoClickEmbed) {
                            tryClickStart(window);
                        }
                    }
                    var playing = !video.paused;
                    if (playing) window.__cartoonAutoPlayStarted = true;
                    return playing && video.readyState >= 2;
                }
                if (!tryAutoPlay()) {
                    window.__cartoonAutoPlayRetry = setInterval(function() {
                        playAttempts++;
                        if (tryAutoPlay() || playAttempts >= 24) {
                            clearInterval(window.__cartoonAutoPlayRetry);
                            window.__cartoonAutoPlayRetry = null;
                        }
                    }, 1000);
                }
            })();
        """.trimIndent()
        if (isCinema3dEnabled) {
            dispatchCinemaPlayerCommand(cinemaWebViewInstance, "autoplay")
        } else {
            webViewInstance?.evaluateJavascript(initialAutoPlayJs, null)
        }

        if (!isCinema3dEnabled &&
            currentSelectedServerName in setOf("Server 6", "Server 7", "Server 8")
        ) {
            delay(2500)
            webViewInstance?.let { autoTapPlayerWhenNotPlaying(it) }
        }

        // Pre-fetch subtitles: retry up to 6 times with 3-second interval
        // Player (JWPlayer/Vidstack) may finish initializing AFTER page load event
        var subtitleRetry = 0
        while (subtitleRetry < 6) {
            delay(3000)
            fetchSubtitles()
            subtitleRetry++
            // Stop retrying once tracks are found
            if (subtitleTracks.isNotEmpty()) break
        }

        while (true) {
            delay(250)
            if (!isUserScrubbing && webViewInstance != null) {
                val syncJs = if (isCinema3dEnabled) {
                    """
                    (function() {
                        var player = window.__cinemaPlayerState;
                        if (!player) return "";
                        return Number(player.currentTime || 0).toFixed(1) + ":" +
                            Number(player.duration || 0).toFixed(1) + ":" +
                            (player.playing ? "1" : "0") + ":" +
                            (player.muted ? "1" : "0");
                    })();
                    """.trimIndent()
                } else {
                    """
                    (function() {
                        function findVideo(win) {
                            try {
                                var v = win.document.querySelector('video');
                                if (v) return { video: v, win: win };
                                for (var i = 0; i < win.frames.length; i++) {
                                    var fv = findVideo(win.frames[i]);
                                    if (fv) return fv;
                                }
                            } catch(e) {}
                            return null;
                        }
                        var target = findVideo(window);
                        if (target && target.video) {
                            var v = target.video;
                            var win = target.win;

                            var isPaused = v.paused;
                            if (win.jwplayer && typeof win.jwplayer === 'function') {
                                try {
                                    var state = win.jwplayer().getState();
                                    if (state === 'paused' || state === 'idle') isPaused = true;
                                    else if (state === 'playing') isPaused = false;
                                } catch(e) {}
                            }

                            return (v.currentTime || 0).toFixed(1) + ":" + (v.duration || 0).toFixed(1) + ":" + (isPaused ? "0" : "1") + ":" + (v.muted ? "1" : "0");
                        }
                        return "";
                    })();
                    """.trimIndent()
                }

                webViewInstance?.evaluateJavascript(syncJs) { result ->
                    val clean = result?.replace("\"", "")?.trim() ?: ""
                    if (clean.contains(":")) {
                        val parts = clean.split(":")
                        if (parts.size >= 3) {
                            val cur = parts[0].toFloatOrNull() ?: 0f
                            val dur = parts[1].toFloatOrNull() ?: 0f
                            val playing = parts[2] == "1"
                            currentTimeSec = cur
                            if (parts.size >= 4) isMuted = parts[3] == "1"
                            if (dur > 0f) {
                                durationSec = dur
                            }
                            isPlaying = playing
                            if (playing && cur > 0f && !playbackObservedForStream) {
                                playbackObservedForStream = true
                                currentOnProgressChange(100)
                            }

                            // Auto-seek to initialPositionSec on resume
                            if (!hasInitialSeekDone && playerState.initialPositionSec > 3f && dur > 0f) {
                                hasInitialSeekDone = true
                                seekToSeconds(playerState.initialPositionSec)
                            }

                            // Periodically save watch progress
                            if (cur > 1f) {
                                currentOnWatchProgressUpdate?.invoke(cur, if (dur > 0f) dur else durationSec)
                                currentOnWatchPartyPosition(cur, playing)
                            }
                        }
                    }
                }
            }
        }
    }

    // Always lock to Landscape Fullscreen immediately on entry
    LaunchedEffect(Unit) {
        val window = activity?.window
        if (activity != null && window != null) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            insetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    // Auto-hide controls after 5 seconds of inactivity (pause auto-hide while scrubbing or dialog open)
    // Synchronize embed controls visibility with Compose showControls state
    LaunchedEffect(
        showControls,
        userInteractionCounter,
        isUserScrubbing,
        showSubtitleDialog,
        isVeloflixPage,
        isCinemaSeatPickerMode
    ) {
        if (isVeloflixPage) return@LaunchedEffect
        webViewInstance?.evaluateJavascript(
            "if(window.__setEmbedControlsVisible){window.__setEmbedControlsVisible($showControls);}",
            null
        )
        if (showControls && !isUserScrubbing && !showSubtitleDialog && !isCinemaSeatPickerMode) {
            delay(5000)
            showControls = false
        }
    }

    // Exit player handler
    val finishExitPlayer = {
        val window = activity?.window
        if (activity != null && window != null) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            WindowCompat.getInsetsController(window, window.decorView)
                .show(WindowInsetsCompat.Type.systemBars())
        }
        onBack()
    }
    val handleExitPlayer = {
        if (activePartyRoom != null && isPartyHost) {
            showHostLeaveConfirmation = true
        } else {
            finishExitPlayer()
        }
    }

    // System back press handling
    BackHandler {
        if (showSubtitleDialog) {
            showSubtitleDialog = false
        } else if (showPartyChat) {
            showPartyChat = false
        } else if (isCinemaSeatPickerMode) {
            isCinemaSeatPickerMode = false
            showControls = false
        } else if (activePartyRoom != null && isPartyHost) {
            handleExitPlayer()
        } else if (webViewInstance?.canGoBack() == true) {
            webViewInstance?.goBack()
        } else {
            handleExitPlayer()
        }
    }

    // Clean up WebView and reset orientation & system bars on exit
    DisposableEffect(Unit) {
        onDispose {
            if (currentTimeSec > 1f) {
                currentOnWatchProgressUpdate?.invoke(currentTimeSec, durationSec)
            }
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            val window = activity?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
            webViewInstance?.apply {
                stopLoading()
                loadUrl("about:blank")
                destroy()
            }
        }
    }

    // -------------------------------------------------------------
    // FULLSCREEN LANDSCAPE PLAYER ROOT CONTAINER
    // -------------------------------------------------------------
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("fullscreen_landscape_player_screen")
    ) {
        if (isCinema3dEnabled) {
            AndroidView(
                factory = { viewContext ->
                    WebView(viewContext).apply {
                    cinemaWebViewReady = false
                        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                            WebViewCompat.addDocumentStartJavaScript(
                                this,
                        AdBlockWebViewClient.AD_BLOCK_CSS_JS +
                            "\n" +
                            CINEMA_PLAYER_FRAME_BRIDGE_JS,
                                setOf("*")
                            )
                        } else {
                            android.util.Log.e(
                                "Cinema3D",
                                "Cross-origin player bridge is unavailable in this WebView"
                            )
                            Toast.makeText(
                                viewContext,
                                "Player 3D tidak mendukung kontrol lintas-frame",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        configureAdBlockWebView(this, viewContext)
                        webViewClient = AdBlockWebViewClient(
                            baseStreamUrl = playerState.streamUrl,
                            onPageStartedCallback = {
                                cinemaWebViewReady = false
                                onProgressChange(15)
                            },
                            onPageFinishedCallback = {
                                cinemaWebViewReady = true
                                onProgressChange(100)
                                webViewInstance = this
                                fetchSubtitles()
                                evaluateJavascript(
                                    """
                                    if (window.setCinemaStreamUrl) {
                                        window.setCinemaStreamUrl(${JSONObject.quote(latestStreamUrlState.value)});
                                    }
                                    if (window.setCinemaSeat) {
                                        window.setCinemaSeat(${latestSeatRowState.value}, ${latestSeatColumnState.value + 1});
                                        window.setCinemaCameraMode('${if (latestCinemaSeatPickerState.value) "seat-picker" else "seated"}');
                                        window.setCinemaViewAngles(
                                            ${cinemaViewAngles[0]},
                                            ${cinemaViewAngles[1]}
                                        );
                                        window.setCinemaIframeInteractive(${isCinemaIframeInteractive});
                                        if (window.setCinemaGyroEnabled) {
                                            window.setCinemaGyroEnabled($isCinemaGyroEnabled);
                                        }
                                    }
                                    """.trimIndent(),
                                    null
                                )
                            }
                        )
                        webChromeClient = AdBlockWebChromeClient(
                            onProgressUpdate = { progress -> onProgressChange(progress) },
                            onFullscreenToggle = { view, _ -> customFullscreenView = view }
                        )
                        webViewInstance = this
                        loadDataWithBaseURL(
                            "https://appassets.androidplatform.net/",
                            createCinemaRoomHtml(cinema3DQuality),
                            "text/html",
                            "UTF-8",
                            null
                        )
                    }
                },
                update = { theaterView ->
                    if (cinemaWebViewInstance !== theaterView) {
                        cinemaWebViewInstance = theaterView
                    }
                    webViewInstance = theaterView
                    (theaterView.webViewClient as? AdBlockWebViewClient)
                        ?.updateStreamUrl(playerState.streamUrl)
                    theaterView.evaluateJavascript(
                        """
                        if (window.setCinemaStreamUrl) {
                            window.setCinemaStreamUrl(${JSONObject.quote(playerState.streamUrl)});
                        }
                        if (window.setCinemaSeat) {
                            window.setCinemaSeat($selectedSeatRow, ${selectedSeatColumn + 1});
                            window.setCinemaCameraMode('${if (isCinemaSeatPickerMode) "seat-picker" else "seated"}');
                            window.setCinemaViewAngles(${cinemaViewAngles[0]}, ${cinemaViewAngles[1]});
                            window.setCinemaIframeInteractive($isCinemaIframeInteractive);
                            if (window.setCinemaGyroEnabled) {
                                window.setCinemaGyroEnabled($isCinemaGyroEnabled);
                            }
                        }
                        """.trimIndent(),
                        null
                    )
                },
                onRelease = { theaterView ->
                    theaterView.stopLoading()
                    theaterView.loadUrl("about:blank")
                    theaterView.destroy()
                    if (cinemaWebViewInstance === theaterView) {
                        cinemaWebViewInstance = null
                        cinemaWebViewReady = false
                    }
                    if (webViewInstance === theaterView) {
                        webViewInstance = null
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("cinema_threejs_view")
            )
        }

        // Video View: Custom View (if HTML5 video fullscreens) or WebView
        if (customFullscreenView != null) {
            AndroidView(
                factory = { customFullscreenView!! },
                modifier = Modifier.fillMaxSize()
            )
        } else if (!isCinema3dEnabled) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        configureAdBlockWebView(this, ctx)
                        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                            WebViewCompat.addDocumentStartJavaScript(
                                this,
                                AdBlockWebViewClient.AD_BLOCK_CSS_JS,
                                setOf("*")
                            )
                        } else {
                            android.util.Log.w(
                                "AdBlockWebView",
                                "Document-start popup blocking is unavailable in this WebView"
                            )
                        }
                        webViewClient = AdBlockWebViewClient(
                            baseStreamUrl = playerState.streamUrl,
                            onPageStartedCallback = { onProgressChange(15) },
                            onPageFinishedCallback = {
                                onProgressChange(100)
                                fetchSubtitles()
                            }
                        )
                        webChromeClient = AdBlockWebChromeClient(
                            onProgressUpdate = { progress -> onProgressChange(progress) },
                            onFullscreenToggle = { view, _ ->
                                customFullscreenView = view
                            }
                        )
                        val streamUrl = playerState.streamUrl
                        if (streamUrl.startsWith("https://videm.xyz/", ignoreCase = true)) {
                            loadDataWithBaseURL(
                                "https://appassets.androidplatform.net/",
                                createVidemIframeHtml(streamUrl),
                                "text/html",
                                "UTF-8",
                                null
                            )
                        } else {
                            loadUrl(streamUrl)
                        }
                        loadedWebViewStreamUrl = streamUrl
                        webViewInstance = this
                    }
                },
                update = { webView ->
                    webViewInstance = webView
                    (webView.webViewClient as? AdBlockWebViewClient)?.updateStreamUrl(playerState.streamUrl)
                    if (loadedWebViewStreamUrl != playerState.streamUrl) {
                        val streamUrl = playerState.streamUrl
                        if (streamUrl.startsWith("https://videm.xyz/", ignoreCase = true)) {
                            webView.loadDataWithBaseURL(
                                "https://appassets.androidplatform.net/",
                                createVidemIframeHtml(streamUrl),
                                "text/html",
                                "UTF-8",
                                null
                            )
                        } else {
                            webView.loadUrl(streamUrl)
                        }
                        loadedWebViewStreamUrl = streamUrl
                    }
                },
                onRelease = { playerView ->
                    if (isCinema3dEnabled) {
                        playerView.stopLoading()
                        playerView.loadUrl("about:blank")
                        playerView.destroy()
                        if (webViewInstance === playerView) {
                            webViewInstance = null
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Tap listener to toggle overlay controls (covers entire screen behind controls)
        if (!isInPipMode && (!isVeloflixPage || isCinema3dEnabled)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(
                        isCinema3dEnabled,
                        isCinemaSeatPickerMode,
                        isCinemaIframeInteractive,
                        density
                    ) {
                        if (isCinema3dEnabled && isCinemaIframeInteractive && !isCinemaSeatPickerMode) {
                            return@pointerInput
                        }
                        if (isCinema3dEnabled && isCinemaSeatPickerMode) {
                            detectTapGestures { tapOffset ->
                                val cssX = tapOffset.x / density
                                val cssY = tapOffset.y / density
                                cinemaWebViewInstance?.evaluateJavascript(
                                    "window.selectCinemaSeatAt && window.selectCinemaSeatAt($cssX, $cssY);"
                                ) { result ->
                                    val seatId = result?.removeSurrounding("\"")
                                    if (!seatId.isNullOrEmpty() && seatId != "null") {
                                        val rowIndex = seatId.first() - 'A'
                                        val columnIndex = seatId.drop(1).toIntOrNull()?.minus(1)
                                        val occupiedByOther = if (isCinema3dWatchParty) {
                                            activePartyRoom?.seatAssignments
                                                ?.filterKeys { it != watchPartyState?.currentUserId }
                                                ?.values
                                                ?.toSet()
                                                .orEmpty()
                                        } else {
                                            emptySet()
                                        }
                                        if (rowIndex in 0..7 && columnIndex != null && columnIndex in 0..15) {
                                            if (seatId in occupiedByOther) return@evaluateJavascript
                                            selectedSeatRow = rowIndex
                                            selectedSeatColumn = columnIndex
                                            isCinemaSeatPickerMode = false
                                            cinemaViewAngles[0] = 0f
                                            cinemaViewAngles[1] = 0f
                                            if (isCinema3dWatchParty) {
                                                onWatchPartyCinemaSeat(seatId)
                                            }
                                            showControls = false
                                        }
                                    }
                                }
                            }
                        } else if (isCinema3dEnabled) {
                            detectDragGestures(
                                onDragStart = { showControls = false },
                                onDrag = { _, dragAmount ->
                                    val deltaX = dragAmount.x / density
                                    val deltaY = dragAmount.y / density
                                    val viewportWidth = (size.width / density).coerceAtLeast(1f)
                                    val viewportHeight = (size.height / density).coerceAtLeast(1f)
                                    cinemaViewAngles[0] = (
                                        cinemaViewAngles[0] -
                                            deltaX / viewportWidth * 2.4f
                                        ).coerceIn(-0.85f, 0.85f)
                                    cinemaViewAngles[1] = (
                                        cinemaViewAngles[1] -
                                            deltaY / viewportHeight * 1.4f
                                        ).coerceIn(-0.38f, 0.38f)
                                    cinemaWebViewInstance?.evaluateJavascript(
                                        "window.dragCinemaView && window.dragCinemaView($deltaX, $deltaY);",
                                        null
                                    )
                                }
                            )
                        }
                    }
                    .then(
                        if (isCinemaSeatPickerMode ||
                            (isCinema3dEnabled && isCinemaIframeInteractive)
                        ) {
                            Modifier
                        } else {
                            Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                showControls = !showControls
                                userInteractionCounter++
                            }
                        }
                    )
            )
        }

        if (isCinema3dEnabled && isCinemaIframeInteractive && !showControls && !isInPipMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable {
                        showControls = true
                        userInteractionCounter++
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("player_cinema_restore_controls_button"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tampilkan kontrol",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        if (isCinema3dEnabled &&
            playerState.movie.isTv &&
            !canShowPlaybackControls &&
            !isInPipMode &&
            !isCinemaSeatPickerMode &&
            isPartyHost
        ) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 36.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF16151E).copy(alpha = 0.94f))
                    .border(1.dp, Color(0xFFFFC857).copy(alpha = 0.75f), RoundedCornerShape(24.dp))
                    .clickable(enabled = !isEpisodeSelectionLocked) {
                        pickerSeason = playerState.currentSeason
                        showEpisodePicker = true
                        showControls = true
                        userInteractionCounter++
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("player_episode_picker_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tv,
                    contentDescription = "Pilih episode",
                    tint = Color(0xFFFFD98A),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "S${playerState.currentSeason} • E${playerState.currentEpisode}",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = null,
                    tint = Color(0xFFFFD98A),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Web Loading Progress Bar at top edge
        if (playerState.isLoadingWebPage && playerState.webProgress < 100 && !isInPipMode) {
            LinearProgressIndicator(
                progress = { playerState.webProgress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .height(3.dp),
                color = CartoonOrange,
                trackColor = Color.Transparent,
            )
        }

        // Slow Loading Warning Overlay
        if (loadingTimeoutReached && playerState.isLoadingWebPage && !isInPipMode && isPartyHost) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 80.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.85f))
                    .border(1.dp, CartoonOrange.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = CartoonOrange,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "Loading Lambat? Coba Server Lain",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                selectPartyServer("Server 6")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CartoonOrange),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("Server 6", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { selectPartyServer("Server 3") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("Server 3", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { reloadPartyPlayer() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            border = BorderStroke(1.dp, Color.White),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("Muat Ulang", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // -------------------------------------------------------------
        // TOP OVERLAY CONTROLS (Back + Title + Subtitle Button + Reload)
        // -------------------------------------------------------------
        AnimatedVisibility(
            visible = canShowPlaybackControls || canShowCinemaToolbar,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.95f),
                                Color.Black.copy(alpha = 0.70f),
                                Color.Transparent
                            )
                        )
                    )
                    .systemBarsPadding()
                    .displayCutoutPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Section: Back Button + Movie Title + Active Server Subtitle
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        // Tombol Back
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF16151E).copy(alpha = 0.85f))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                .clickable { handleExitPlayer() }
                                .testTag("player_back_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Judul Movie + Rating & Tahun di bawah judul
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = playerState.movie.displayTitle,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            // Rating bintang & Tahun di bawah judul
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Rating",
                                    tint = Color(0xFFFFC107),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = playerState.movie.displayRating,
                                    color = Color(0xFFFFC107),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (playerState.movie.displayYear.isNotBlank()) {
                                    Text(
                                        text = "•",
                                        color = CartoonTextSecondary,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = playerState.movie.displayYear,
                                        color = CartoonTextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // Right Section: Subtitle (CC) Button + Quality + Speed + Reload Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!isCinema3dEnabled) {

                        // Tombol Subtitle (CC) di player controls kita
                        val isSubtitleActive = (activeSubtitleTrackId >= 0) || activeExternalCues.isNotEmpty()
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF16151E).copy(alpha = 0.85f))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                .clickable {
                                    userInteractionCounter++
                                    toggleVideoMute()
                                }
                                .testTag("player_audio_toggle_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                contentDescription = if (isMuted) "Aktifkan suara" else "Matikan suara",
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isMemberSubtitleActive -> Color(0xFFFFC107)
                                        isSubtitleActive -> CartoonOrange
                                        else -> Color(0xFF16151E).copy(alpha = 0.85f)
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (isMemberSubtitleActive) Color(0xFFFFE082)
                                    else if (isSubtitleActive) Color.White.copy(alpha = 0.5f)
                                    else Color.White.copy(alpha = 0.25f),
                                    CircleShape
                                )
                                .clickable {
                                    fetchSubtitles()
                                    showSubtitleDialog = true
                                    userInteractionCounter++
                                }
                                .testTag("player_subtitle_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Subtitles,
                                contentDescription = strings.subtitles,
                                tint = if (isSubtitleActive) Color.Black else Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Tombol Atur Resolusi / Kualitas Video
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(if (selectedResolution != "Auto") CartoonOrange else Color(0xFF16151E).copy(alpha = 0.85f))
                                .border(
                                    1.dp,
                                    if (selectedResolution != "Auto") Color.White.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.25f),
                                    RoundedCornerShape(24.dp)
                                )
                                .clickable {
                                    showResolutionDialog = true
                                    userInteractionCounter++
                                }
                                .padding(horizontal = 12.dp)
                                .testTag("player_resolution_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Atur Resolusi",
                                    tint = if (selectedResolution != "Auto") Color.Black else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = selectedResolution,
                                    color = if (selectedResolution != "Auto") Color.Black else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Tombol Kecepatan Video (Speed)
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(if (selectedSpeed != "1.0x") CartoonOrange else Color(0xFF16151E).copy(alpha = 0.85f))
                                .border(
                                    1.dp,
                                    if (selectedSpeed != "1.0x") Color.White.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.25f),
                                    RoundedCornerShape(24.dp)
                                )
                                .clickable {
                                    showSpeedDialog = true
                                    userInteractionCounter++
                                }
                                .padding(horizontal = 12.dp)
                                .testTag("player_speed_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FastForward,
                                    contentDescription = "Kecepatan Video",
                                    tint = if (selectedSpeed != "1.0x") Color.Black else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = selectedSpeed,
                                    color = if (selectedSpeed != "1.0x") Color.Black else Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Tombol Reload Player
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF16151E).copy(alpha = 0.85f))
                                .border(1.dp, Color.White.copy(alpha = 0.20f), CircleShape)
                                .clickable {
                                    reloadPartyPlayer()
                                    userInteractionCounter++
                                }
                                .testTag("player_reload_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reload Player",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        }

                        if (activePartyRoom == null) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Color(0xFF16151E).copy(alpha = 0.9f))
                                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
                                    .padding(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf("2D", "3D").forEachIndexed { index, label ->
                                val isSelected = isCinema3dEnabled == (index == 1)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            if (isSelected) Color(0xFFFFC857) else Color.Transparent
                                        )
                                        .clickable {
                                            if (index == 1) {
                                                webViewInstance?.evaluateJavascript(
                                                    """
                                                    (function pauseVideo(win) {
                                                        try {
                                                            var videos = win.document.querySelectorAll('video');
                                                            for (var i = 0; i < videos.length; i++) videos[i].pause();
                                                            for (var f = 0; f < win.frames.length; f++) pauseVideo(win.frames[f]);
                                                        } catch (e) {}
                                                    })(window);
                                                    """.trimIndent(),
                                                    null
                                                )
                                            }
                                            isCinema3dEnabled = index == 1
                                            isCinemaSeatPickerMode = false
                                            isCinemaIframeInteractive = false
                                            isCinemaGyroEnabled = false
                                            cinemaVrMode = "OFF"
                                            if (index == 1) {
                                                cinemaZoomPercent = 100
                                                cinemaViewAngles[0] = 0f
                                                cinemaViewAngles[1] = 0f
                                                currentTimeSec = 0f
                                                durationSec = 0f
                                                isUserScrubbing = false
                                            }
                                            userInteractionCounter++
                                        }
                                        .padding(horizontal = 11.dp, vertical = 9.dp)
                                        .testTag("player_cinema_${label.lowercase()}_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isSelected) Color(0xFF211606) else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            }
                        }

                        if (isCinema3dEnabled && !isCinema3dWatchParty) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(
                                        if (isCinemaGyroEnabled) {
                                            Color(0xFFFFC857)
                                        } else {
                                            Color(0xFF17140F).copy(alpha = 0.85f)
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        if (isCinemaGyroEnabled) {
                                            Color(0xFFFFE6A3)
                                        } else {
                                            Color.White.copy(alpha = 0.25f)
                                        },
                                        RoundedCornerShape(24.dp)
                                    )
                                    .clickable {
                                        showCinemaGyroDialog = true
                                        userInteractionCounter++
                                    }
                                    .padding(horizontal = 11.dp)
                                    .testTag(
                                        if (isCinema3dWatchParty) {
                                            "player_watch_party_cinema_gyro_button"
                                        } else {
                                            "player_cinema_gyro_button"
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ScreenRotation,
                                        contentDescription = if (isCinemaGyroEnabled) {
                                            "Gyro HP aktif"
                                        } else {
                                            "Aktifkan gyro HP"
                                        },
                                        tint = if (isCinemaGyroEnabled) {
                                            Color(0xFF211606)
                                        } else {
                                            Color.White.copy(alpha = 0.78f)
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        if (isCinema3dEnabled) {
                            Box(
                                modifier = Modifier
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(
                                        if (isCinemaIframeInteractive) Color(0xFFFFC857) else Color.Transparent
                                    )
                                    .border(
                                        1.dp,
                                        if (isCinemaIframeInteractive) {
                                            Color(0xFFFFE6A3)
                                        } else {
                                            Color(0xFFFFC857).copy(alpha = 0.75f)
                                        },
                                        RoundedCornerShape(24.dp)
                                    )
                                    .clickable {
                                        val focusScreen = !isCinemaIframeInteractive
                                        if (focusScreen) {
                                            cinemaViewAngles[0] = 0f
                                            cinemaViewAngles[1] = 0f
                                            cinemaWebViewInstance?.evaluateJavascript(
                                                "window.focusCinemaScreen && window.focusCinemaScreen();",
                                                null
                                            )
                                        }
                                        isCinemaIframeInteractive = focusScreen
                                        cinemaWebViewInstance?.evaluateJavascript(
                                            "window.setCinemaIframeInteractive($isCinemaIframeInteractive);",
                                            null
                                        )
                                        showControls = !focusScreen
                                        userInteractionCounter++
                                    }
                                    .padding(horizontal = 12.dp)
                                    .testTag("player_cinema_iframe_interaction_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CenterFocusStrong,
                                        contentDescription = if (isCinemaIframeInteractive) "Keluar fokus layar" else "Fokus ke layar",
                                        tint = if (isCinemaIframeInteractive) Color(0xFF211606) else Color(0xFFFFD98A),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    if (!isCinema3dWatchParty) {
                                        Text(
                                            text = if (isCinemaIframeInteractive) "Keluar Fokus" else "Fokus ke Layar",
                                            color = if (isCinemaIframeInteractive) Color(0xFF211606) else Color(0xFFFFD98A),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            if (isCinema3dWatchParty) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(21.dp))
                                        .background(Color(0xFF16151E).copy(alpha = 0.9f))
                                        .border(1.dp, Color(0xFFFFC857).copy(alpha = 0.7f), RoundedCornerShape(21.dp))
                                        .clickable {
                                            toggleCinemaViewerNames()
                                        }
                                        .testTag("player_watch_party_cinema_names_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (showCinemaViewerNames) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showCinemaViewerNames) "Sembunyikan nama penonton" else "Tampilkan nama penonton",
                                        tint = Color(0xFFFFD98A),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            if (!isCinema3dWatchParty) Box(
                                modifier = Modifier
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(21.dp))
                                    .background(Color(0xFF16151E).copy(alpha = 0.9f))
                                    .border(1.dp, Color(0xFFFFC857).copy(alpha = 0.7f), RoundedCornerShape(21.dp))
                                    .clickable {
                                        showCinemaViewDialog = true
                                        userInteractionCounter++
                                    }
                                    .padding(horizontal = 12.dp)
                                    .testTag("player_cinema_seat_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EventSeat,
                                        contentDescription = "Kursi kamera",
                                        tint = Color(0xFFFFD98A),
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Text(
                                        text = "${'A' + selectedSeatRow}${selectedSeatColumn + 1}",
                                        color = Color(0xFFFFD98A),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(21.dp))
                                    .background(Color(0xFF16151E).copy(alpha = 0.9f))
                                    .border(1.dp, Color(0xFFFFC857).copy(alpha = 0.7f), RoundedCornerShape(21.dp))
                                    .padding(horizontal = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            cinemaWebViewInstance?.evaluateJavascript(
                                                "window.adjustCinemaZoom(-1);"
                                            ) { result ->
                                                result?.toIntOrNull()?.let { cinemaZoomPercent = it }
                                            }
                                            userInteractionCounter++
                                        }
                                        .testTag("player_cinema_zoom_out_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Zoom out bioskop",
                                        tint = Color(0xFFFFD98A),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = "$cinemaZoomPercent%",
                                    color = Color(0xFFFFD98A),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(40.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            cinemaWebViewInstance?.evaluateJavascript(
                                                "window.adjustCinemaZoom(1);"
                                            ) { result ->
                                                result?.toIntOrNull()?.let { cinemaZoomPercent = it }
                                            }
                                            userInteractionCounter++
                                        }
                                        .testTag("player_cinema_zoom_in_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Zoom in bioskop",
                                        tint = Color(0xFFFFD98A),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        if (activePartyRoom != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (durationSec > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .background(CartoonCardBg.copy(alpha = 0.82f), RoundedCornerShape(12.dp))
                                            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 8.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = "${formatVideoTime(currentTimeSec)} / ${formatVideoTime(durationSec)}",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(CartoonOrange)
                                        .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                        .clickable { showPartyChat = true }
                                        .testTag("player_watch_party_chat_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Chat,
                                        contentDescription = "Chat nobar",
                                        tint = Color.Black,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    if (unreadPartyChatCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .offset(x = 2.dp, y = (-2).dp)
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(CartoonOrange),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (unreadPartyChatCount > 9) "9+" else unreadPartyChatCount.toString(),
                                                color = Color.White,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // -------------------------------------------------------------
        // CENTER MEDIA PLAYBACK CONTROLS: -10s, Play/Pause, +10s
        // -------------------------------------------------------------
        AnimatedVisibility(
            visible = canShowPlaybackControls,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + scaleOut(targetScale = 0.85f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Tombol Lewati Mundur 10 Detik (-10s)
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF16151E).copy(alpha = 0.88f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .clickable {
                            userInteractionCounter++
                            executeVideoAction("rewind_10")
                            currentOnWatchPartyPlayback("rewind_10", currentTimeSec)
                        }
                        .testTag("player_rewind_10_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Replay10,
                        contentDescription = "Lewati Mundur 10 Detik",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }

                // Tombol Jeda / Putar Utama (Play / Pause)
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(CartoonOrange)
                        .border(2.dp, Color.White.copy(alpha = 0.40f), CircleShape)
                        .clickable {
                            userInteractionCounter++
                            isPlaying = !isPlaying
                            executeVideoAction("toggle_play_pause")
                            currentOnWatchPartyPlayback(if (isPlaying) "play" else "pause", currentTimeSec)
                        }
                        .testTag("player_play_pause_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Jeda" else "Putar",
                        tint = Color.Black,
                        modifier = Modifier.size(40.dp)
                    )
                }

                // Tombol Lewati Maju 10 Detik (+10s)
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF16151E).copy(alpha = 0.88f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .clickable {
                            userInteractionCounter++
                            executeVideoAction("forward_10")
                            currentOnWatchPartyPlayback("forward_10", currentTimeSec)
                        }
                        .testTag("player_forward_10_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Forward10,
                        contentDescription = "Lewati Maju 10 Detik",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }

        // -------------------------------------------------------------
        // BOTTOM OVERLAY: Video Seekbar Timeline + Server Chips
        // -------------------------------------------------------------
        AnimatedVisibility(
            visible = canShowPlaybackControls,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.75f),
                                Color.Black.copy(alpha = 0.98f)
                            )
                        )
                    )
                    .systemBarsPadding()
                    .displayCutoutPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Video Seekbar Scrubber & Time
                    val hasTimeline = durationSec > 0f
                    if (hasTimeline || isCinema3dEnabled) {
                        val safeDurationSec = durationSec.coerceAtLeast(1f)
                        val displayPos = if (isUserScrubbing) scrubPositionSec else currentTimeSec
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Current time
                            Text(
                                text = if (hasTimeline) formatVideoTime(displayPos) else "--:--",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            // Slider
                            Slider(
                                value = if (hasTimeline) displayPos.coerceIn(0f, durationSec) else 0f,
                                onValueChange = { newPos ->
                                    if (hasTimeline) {
                                        isUserScrubbing = true
                                        scrubPositionSec = newPos
                                        userInteractionCounter++
                                    }
                                },
                                onValueChangeFinished = {
                                    if (hasTimeline) {
                                        isUserScrubbing = false
                                        seekToSeconds(scrubPositionSec)
                                        currentTimeSec = scrubPositionSec
                                        userInteractionCounter++
                                        currentOnWatchPartyPlayback("sync", scrubPositionSec)
                                    }
                                },
                                enabled = hasTimeline,
                                valueRange = 0f..safeDurationSec,
                                colors = SliderDefaults.colors(
                                    thumbColor = CartoonOrange,
                                    activeTrackColor = CartoonOrange,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(24.dp)
                                    .testTag("player_timeline_slider")
                            )

                            // Total duration
                            Text(
                                text = if (hasTimeline) formatVideoTime(durationSec) else "--:--",
                                color = CartoonTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (isCinema3dEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF16151E).copy(alpha = 0.9f))
                                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                    .clickable {
                                        userInteractionCounter++
                                        toggleVideoMute()
                                    }
                                    .testTag("player_audio_toggle_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                    contentDescription = if (isMuted) "Aktifkan suara" else "Matikan suara",
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            if (isCinema3dWatchParty) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isCinemaGyroEnabled) Color(0xFFFFC857)
                                            else Color(0xFF16151E).copy(alpha = 0.9f)
                                        )
                                        .border(
                                            1.dp,
                                            if (isCinemaGyroEnabled) Color(0xFFFFE6A3)
                                            else Color.White.copy(alpha = 0.25f),
                                            CircleShape
                                        )
                                        .clickable {
                                            showCinemaGyroDialog = true
                                            userInteractionCounter++
                                        }
                                        .testTag("player_watch_party_cinema_gyro_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ScreenRotation,
                                        contentDescription = if (isCinemaGyroEnabled) "Matikan gyro" else "Aktifkan gyro",
                                        tint = if (isCinemaGyroEnabled) Color(0xFF211606) else Color.White,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF16151E).copy(alpha = 0.9f))
                                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                    .clickable {
                                        fetchSubtitles()
                                        showSubtitleDialog = true
                                        userInteractionCounter++
                                    }
                                    .testTag("player_subtitle_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Subtitles,
                                    contentDescription = strings.subtitles,
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF16151E).copy(alpha = 0.9f))
                                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                    .clickable {
                                        reloadPartyPlayer()
                                        userInteractionCounter++
                                    }
                                    .testTag("player_reload_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Muat ulang player",
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }

                    // Header Teks Server
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Dns,
                                contentDescription = null,
                                tint = CartoonOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = strings.availableServers,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (playerState.movie.isTv) {
                            val currentEpisodeTitle = playerState.movie.episodesBySeason
                                ?.get(playerState.currentSeason.toString())
                                ?.firstOrNull { it.episodeNumber == playerState.currentEpisode }
                                ?.title
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CartoonSurfaceVariant.copy(alpha = 0.9f))
                                    .border(1.dp, CartoonBorder, RoundedCornerShape(8.dp))
                                    .clickable(enabled = !isEpisodeSelectionLocked) {
                                        if (!isEpisodeSelectionLocked) {
                                            pickerSeason = playerState.currentSeason
                                            showEpisodePicker = true
                                            userInteractionCounter++
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                                    .widthIn(max = 280.dp)
                                    .testTag("player_episode_picker_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "S${playerState.currentSeason} • E${playerState.currentEpisode}" +
                                        currentEpisodeTitle?.let { "  $it" }.orEmpty(),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Text(
                                text = strings.serverSwitchTip,
                                color = CartoonTextSecondary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Horizontal Server Chips
                    val serverNames = playerState.availableServers.keys.toList()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        serverNames.forEach { serverName ->
                            val isSelected = serverName == playerState.selectedServerName
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) CartoonOrange else CartoonSurfaceVariant.copy(alpha = 0.85f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.4f) else CartoonBorder,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        userInteractionCounter++
                                        if (!isSelected) {
                                            selectPartyServer(serverName)
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .testTag("player_server_chip_$serverName"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Active",
                                            tint = Color.Black,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = serverName,
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showControls && !isInPipMode && activePartyRoom != null && !isPartyHost,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .systemBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.92f),
                                Color.Black.copy(alpha = 0.60f),
                                Color.Transparent
                            )
                        )
                    )
                    .systemBarsPadding()
                    .displayCutoutPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF16151E).copy(alpha = 0.85f))
                                .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                .clickable { handleExitPlayer() }
                                .testTag("player_back_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali ke room",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = playerState.movie.displayTitle,
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Rating",
                                    tint = Color(0xFFFFC107),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = playerState.movie.displayRating,
                                    color = Color(0xFFFFC107),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (playerState.movie.displayYear.isNotBlank()) {
                                    Text("•", color = CartoonTextSecondary, fontSize = 11.sp)
                                    Text(
                                        text = playerState.movie.displayYear,
                                        color = CartoonTextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            if (playerState.movie.isTv) {
                                Text(
                                    text = "Season ${activePartyRoom?.currentSeason ?: playerState.currentSeason} · Episode ${activePartyRoom?.currentEpisode ?: playerState.currentEpisode}",
                                    color = CartoonTextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(if (isCinema3dWatchParty) 4.dp else 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isCinema3dWatchParty) {
                            Row(
                                modifier = Modifier
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(21.dp))
                                    .background(Color(0xFF16151E).copy(alpha = 0.78f))
                                    .border(1.dp, Color(0xFFFFC857).copy(alpha = 0.7f), RoundedCornerShape(21.dp))
                                    .padding(horizontal = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            cinemaWebViewInstance?.evaluateJavascript(
                                                "window.adjustCinemaZoom(-1);"
                                            ) { result ->
                                                result?.toIntOrNull()?.let { cinemaZoomPercent = it }
                                            }
                                            userInteractionCounter++
                                        }
                                        .testTag("player_cinema_zoom_out_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Zoom out bioskop",
                                        tint = Color(0xFFFFD98A),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = "$cinemaZoomPercent%",
                                    color = Color(0xFFFFD98A),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.width(30.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            cinemaWebViewInstance?.evaluateJavascript(
                                                "window.adjustCinemaZoom(1);"
                                            ) { result ->
                                                result?.toIntOrNull()?.let { cinemaZoomPercent = it }
                                            }
                                            userInteractionCounter++
                                        }
                                        .testTag("player_cinema_zoom_in_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Zoom in bioskop",
                                        tint = Color(0xFFFFD98A),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF16151E).copy(alpha = 0.78f))
                                    .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                    .clickable {
                                        userInteractionCounter++
                                        toggleVideoMute()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                    contentDescription = if (isMuted) "Aktifkan suara" else "Matikan suara",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(21.dp))
                                    .background(
                                        if (isCinemaIframeInteractive) Color(0xFFFFC857)
                                        else Color(0xFF16151E).copy(alpha = 0.78f)
                                    )
                                    .border(
                                        1.dp,
                                        if (isCinemaIframeInteractive) Color(0xFFFFE6A3)
                                        else Color.White.copy(alpha = 0.25f),
                                        RoundedCornerShape(21.dp)
                                    )
                                    .clickable {
                                        val focusScreen = !isCinemaIframeInteractive
                                        if (focusScreen) {
                                            cinemaViewAngles[0] = 0f
                                            cinemaViewAngles[1] = 0f
                                            cinemaWebViewInstance?.evaluateJavascript(
                                                "window.focusCinemaScreen && window.focusCinemaScreen();",
                                                null
                                            )
                                        }
                                        isCinemaIframeInteractive = focusScreen
                                        cinemaWebViewInstance?.evaluateJavascript(
                                            "window.setCinemaIframeInteractive($focusScreen);",
                                            null
                                        )
                                        showControls = !focusScreen
                                        userInteractionCounter++
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CenterFocusStrong,
                                        contentDescription = if (isCinemaIframeInteractive) "Keluar fokus layar" else "Fokus ke layar",
                                        tint = if (isCinemaIframeInteractive) Color(0xFF211606) else Color(0xFFFFD98A),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(21.dp))
                                    .background(Color(0xFF16151E).copy(alpha = 0.78f))
                                    .border(1.dp, Color(0xFFFFC857).copy(alpha = 0.7f), RoundedCornerShape(21.dp))
                                    .clickable {
                                        toggleCinemaViewerNames()
                                    }
                                    .testTag("player_watch_party_cinema_names_button_participant"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (showCinemaViewerNames) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showCinemaViewerNames) "Sembunyikan nama penonton" else "Tampilkan nama penonton",
                                    tint = Color(0xFFFFD98A),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (!isCinema3dWatchParty) Box(
                            modifier = Modifier
                                .size(if (isCinema3dWatchParty) 42.dp else 46.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isMemberSubtitleActive) Color(0xFFFFC107)
                                    else Color(0xFF16151E).copy(alpha = 0.68f)
                                )
                                .border(
                                    1.dp,
                                    if (isMemberSubtitleActive) Color(0xFFFFE082) else Color.White.copy(alpha = 0.25f),
                                    CircleShape
                                )
                                .clickable {
                                    fetchSubtitles()
                                    showSubtitleDialog = true
                                    userInteractionCounter++
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Subtitles,
                                contentDescription = "Subtitle",
                                tint = if (isMemberSubtitleActive) Color.Black else Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(if (isCinema3dWatchParty) 36.dp else 46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(CartoonOrange)
                                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .clickable { showPartyChat = true }
                                .testTag("player_watch_party_chat_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Chat,
                                contentDescription = "Chat nobar",
                                tint = Color.Black,
                                modifier = Modifier.size(if (isCinema3dWatchParty) 19.dp else 22.dp)
                            )
                            if (unreadPartyChatCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 2.dp, y = (-2).dp)
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(CartoonOrange),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (unreadPartyChatCount > 9) "9+" else unreadPartyChatCount.toString(),
                                        color = Color.White,
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showControls &&
                !isInPipMode &&
                activePartyRoom != null &&
                !isPartyHost &&
                (durationSec > 0f || isCinema3dWatchParty),
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.75f),
                                Color.Black.copy(alpha = 0.98f)
                            )
                        )
                    )
                    .systemBarsPadding()
                    .displayCutoutPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (durationSec > 0f) formatVideoTime(currentTimeSec) else "--:--",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        val safeDurationSec = durationSec.coerceAtLeast(1f)
                        Slider(
                            value = currentTimeSec.coerceIn(0f, safeDurationSec),
                            onValueChange = {},
                            enabled = false,
                            valueRange = 0f..safeDurationSec,
                            colors = SliderDefaults.colors(
                                disabledThumbColor = CartoonOrange,
                                disabledActiveTrackColor = CartoonOrange,
                                disabledInactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(24.dp)
                                .testTag("player_timeline_slider_participant")
                        )
                        Text(
                            text = if (durationSec > 0f) formatVideoTime(durationSec) else "--:--",
                            color = CartoonTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (isCinema3dWatchParty) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isMemberSubtitleActive) Color(0xFFFFC107)
                                        else Color(0xFF16151E).copy(alpha = 0.78f)
                                    )
                                    .border(
                                        1.dp,
                                        if (isMemberSubtitleActive) Color(0xFFFFE082)
                                        else Color.White.copy(alpha = 0.25f),
                                        CircleShape
                                    )
                                    .clickable {
                                        fetchSubtitles()
                                        showSubtitleDialog = true
                                        userInteractionCounter++
                                    }
                                    .testTag("player_subtitle_button_participant_bottom"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Subtitles,
                                    contentDescription = "Subtitle",
                                    tint = if (isMemberSubtitleActive) Color.Black else Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isCinemaGyroEnabled) Color(0xFFFFC857)
                                        else Color(0xFF16151E).copy(alpha = 0.78f)
                                    )
                                    .border(
                                        1.dp,
                                        if (isCinemaGyroEnabled) Color(0xFFFFE6A3)
                                        else Color.White.copy(alpha = 0.25f),
                                        CircleShape
                                    )
                                    .clickable {
                                        showCinemaGyroDialog = true
                                        userInteractionCounter++
                                    }
                                    .testTag("player_watch_party_cinema_gyro_button_participant"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ScreenRotation,
                                    contentDescription = if (isCinemaGyroEnabled) "Matikan gyro" else "Aktifkan gyro",
                                    tint = if (isCinemaGyroEnabled) Color(0xFF211606) else Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        WatchPartyFloatingChatNotification(
            message = latestFloatingChatMessage.takeIf { watchPartyState != null && !showPartyChat },
            unreadCount = unreadPartyChatCount,
            onClick = { showPartyChat = true },
            modifier = Modifier.align(Alignment.TopCenter).systemBarsPadding().padding(top = 12.dp)
        )

        if (showPartyChat && watchPartyState != null) {
            Dialog(
                onDismissRequest = { showPartyChat = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                val chatFocusManager = LocalFocusManager.current
                val keyboardController = LocalSoftwareKeyboardController.current
                val replyFocusRequester = remember { FocusRequester() }
                LaunchedEffect(partyReplyTarget?.id) {
                    if (partyReplyTarget != null) {
                        replyFocusRequester.requestFocus()
                        keyboardController?.show()
                    }
                }
                Box(modifier = Modifier.fillMaxSize().imePadding()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f))
                            .clickable { showPartyChat = false }
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .fillMaxWidth(0.9f)
                            .widthIn(max = 760.dp)
                            .fillMaxHeight()
                            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(0.66f).fillMaxHeight(),
                            shape = RoundedCornerShape(24.dp),
                            color = CartoonCardBg,
                            border = BorderStroke(1.dp, CartoonBorder)
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(CartoonSurfaceVariant)
                                        .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Obrolan",
                                        color = CartoonTextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { showPartyChat = false }, modifier = Modifier.size(36.dp)) {
                                        Icon(Icons.Default.Close, contentDescription = "Tutup panel nobar", tint = CartoonOrange, modifier = Modifier.size(18.dp))
                                    }
                                }

                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    state = partyChatListState,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(partyChatEntries, key = { it.id }) { message ->
                                        if (message.isReactionNotification) {
                                            Text(
                                                text = message.text,
                                                color = Color(0xFFFFB067),
                                                fontSize = 10.sp,
                                                textAlign = TextAlign.Center,
                                                softWrap = true,
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                            )
                                        } else if (message.isSystem) {
                                            Text(
                                                text = message.text,
                                                color = CartoonTextSecondary,
                                                fontSize = 10.sp,
                                                textAlign = TextAlign.Center,
                                                softWrap = true,
                                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                            )
                                        } else {
                                            val participant = watchPartyState.participants.firstOrNull { it.id == message.senderId }
                                            val isMine = message.senderId == watchPartyState.currentUserId
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                                            ) {
                                                WatchPartySwipeToReply(
                                                    message,
                                                    isMine,
                                                    onReply = { partyReplyTarget = it },
                                                    modifier = Modifier.widthIn(max = 280.dp)
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(22.dp))
                                                            .background(CartoonSurfaceVariant)
                                                            .border(1.dp, CartoonBorder, RoundedCornerShape(22.dp))
                                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                                    ) {
                                                        if (!isMine) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                WatchPartyAvatar(
                                                                    participant?.avatarType ?: message.avatarType,
                                                                    participant?.avatarData.orEmpty(),
                                                                    22.dp
                                                                )
                                                                Text(message.name, color = CartoonOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                                if (message.senderId == activePartyRoom?.hostUid) WatchPartyHostBadge()
                                                            }
                                                        }
                                                        if (message.replyToText.isNotBlank()) {
                                                            WatchPartyReplyQuote(
                                                                message.replyToName,
                                                                message.replyToText,
                                                                Modifier.padding(start = if (isMine) 0.dp else 28.dp, top = 3.dp)
                                                            )
                                                        }
                                                        Text(
                                                            text = message.text,
                                                            color = CartoonTextPrimary,
                                                            fontSize = 12.sp,
                                                            softWrap = true,
                                                            modifier = Modifier.padding(start = if (isMine) 0.dp else 28.dp, top = 4.dp)
                                                        )
                                                        val relativeTime = formatRelativeChatTime(message.sentAt)
                                                        if (relativeTime.isNotEmpty()) {
                                                            Text(
                                                                text = relativeTime,
                                                                color = CartoonTextSecondary,
                                                                fontSize = 9.sp,
                                                                modifier = Modifier.align(Alignment.End).padding(top = 4.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                WatchPartyMessageActions(
                                                    message = message,
                                                    currentUserId = watchPartyState.currentUserId,
                                                    onReply = { partyReplyTarget = it },
                                                    onReaction = onWatchPartyReaction,
                                                    modifier = Modifier.padding(top = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                partyReplyTarget?.let { quoted ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        WatchPartyReplyQuote(quoted.name, quoted.text, Modifier.weight(1f))
                                        Text("×", color = Color.White, fontSize = 20.sp, modifier = Modifier.clickable { partyReplyTarget = null }.padding(horizontal = 5.dp))
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = partyChatText,
                                        onValueChange = { partyChatText = it.take(500) },
                                        modifier = Modifier.weight(1f).height(50.dp).focusRequester(replyFocusRequester),
                                        singleLine = true,
                                        maxLines = 1,
                                        keyboardOptions = KeyboardOptions(
                                            capitalization = KeyboardCapitalization.Sentences,
                                            imeAction = ImeAction.Send
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onSend = {
                                                if (partyChatText.isNotBlank()) {
                                                    onWatchPartyMessage(partyChatText, partyReplyTarget)
                                                    partyChatText = ""
                                                    partyReplyTarget = null
                                                    chatFocusManager.clearFocus(force = true)
                                                    keyboardController?.hide()
                                                }
                                            }
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        placeholder = { Text("Ketik pesan..", color = Color(0xFFB9B5C5), fontSize = 12.sp) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = Color(0xFF2A2635),
                                            unfocusedContainerColor = Color(0xFF2A2635),
                                            focusedBorderColor = Color(0xFFFFA726),
                                            unfocusedBorderColor = Color(0xFF3A3548),
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            cursorColor = Color(0xFFFFA726),
                                            focusedPlaceholderColor = Color(0xFFB9B5C5),
                                            unfocusedPlaceholderColor = Color(0xFFB9B5C5)
                                        )
                                    )
                                    IconButton(
                                        onClick = {
                                            if (partyChatText.isNotBlank()) {
                                                onWatchPartyMessage(partyChatText, partyReplyTarget)
                                                partyChatText = ""
                                                partyReplyTarget = null
                                                chatFocusManager.clearFocus(force = true)
                                                keyboardController?.hide()
                                            }
                                        },
                                        enabled = partyChatText.isNotBlank(),
                                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                                            .background(if (partyChatText.isNotBlank()) Color(0xFFFFA726) else Color(0xFF2A2635))
                                    ) {
                                        Icon(
                                            Icons.Default.Send,
                                            contentDescription = "Kirim pesan",
                                            tint = if (partyChatText.isNotBlank()) Color.Black else Color(0xFFB9B5C5),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(0.34f).fillMaxHeight(),
                            shape = RoundedCornerShape(24.dp),
                            color = CartoonCardBg,
                            border = BorderStroke(1.dp, CartoonBorder)
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().background(CartoonSurfaceVariant).padding(horizontal = 8.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        "Peserta ${watchPartyState.participants.size}/${watchPartyState.currentRoom?.maxParticipants ?: 50}",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        WatchPartyVoiceControls(
                                            state = watchPartyState.voiceCall,
                                            onToggleMicrophone = onToggleVoiceMicrophone,
                                            onToggleSpeaker = onToggleVoiceSpeaker
                                        )
                                        WatchPartyAudioSettingsMenu(
                                            movieVolume = watchPartyState.movieVolume,
                                            voiceVolume = watchPartyState.voiceVolume,
                                            onMovieVolumeChange = onWatchPartyMovieVolumeChange,
                                            onVoiceVolumeChange = onWatchPartyVoiceVolumeChange,
                                            closeSignal = userInteractionCounter
                                        )
                                    }
                                }
                                LazyColumn(
                                    modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 6.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(watchPartyState.participants, key = { it.id }) { participant ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(CartoonSurfaceVariant)
                                            .padding(horizontal = 8.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            WatchPartyAvatar(participant.avatarType, participant.avatarData, 24.dp)
                                            Text(
                                                participant.name,
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            WatchPartyVoiceStatus(participant.voiceState)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showHostLeaveConfirmation) {
            AlertDialog(
                onDismissRequest = { showHostLeaveConfirmation = false },
                title = { Text("Tutup room nobar?", color = CartoonTextPrimary) },
                text = { Text("Jika kamu keluar, room ditutup dan semua peserta akan diberi tahu.", color = CartoonTextSecondary) },
                confirmButton = {
                    TextButton(onClick = {
                        showHostLeaveConfirmation = false
                        onWatchPartyLeave()
                        finishExitPlayer()
                    }) { Text("Tutup Room", color = Color(0xFFFF8A80), fontWeight = FontWeight.Bold) }
                },
                dismissButton = {
                    TextButton(onClick = { showHostLeaveConfirmation = false }) {
                        Text("Tetap di Room", color = CartoonAmberLight)
                    }
                },
                containerColor = CartoonCardBg
            )
        }

        if (showCinemaGyroDialog) {
            AlertDialog(
                onDismissRequest = { showCinemaGyroDialog = false },
                confirmButton = {
                    TextButton(onClick = {
                        isCinemaGyroEnabled = false
                        cinemaVrMode = "OFF"
                        cinemaWebViewInstance?.evaluateJavascript(
                            "window.setCinemaGyroEnabled && window.setCinemaGyroEnabled(false);" +
                                "window.setCinemaVrMode && window.setCinemaVrMode('OFF');",
                            null
                        )
                        showCinemaGyroDialog = false
                    }) {
                        Text("Matikan", color = Color(0xFFFF8A80))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCinemaGyroDialog = false }) {
                        Text("Batal", color = CartoonAmberLight)
                    }
                },
                title = {
                    Text("Pilih Mode VR", color = Color.White)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Triple("GYRO", "Gyro HP", Icons.Default.CenterFocusStrong),
                            Triple("CARDBOARD", "VR Cardboard", Icons.Default.Tv),
                            Triple("HEADSET", "VR Headset", Icons.Default.Tv)
                        ).forEach { (mode, label, icon) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (cinemaVrMode == mode) {
                                            Color(0xFFFFC857).copy(alpha = 0.18f)
                                        } else {
                                            Color.White.copy(alpha = 0.04f)
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        if (cinemaVrMode == mode) Color(0xFFFFC857) else Color.White.copy(alpha = 0.10f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        cinemaVrMode = mode
                                        isCinemaGyroEnabled = mode != "OFF"
                                        cinemaWebViewInstance?.evaluateJavascript(
                                            "window.setCinemaVrMode && window.setCinemaVrMode('$mode');" +
                                                "window.setCinemaGyroEnabled && window.setCinemaGyroEnabled(${mode != "OFF"});",
                                            null
                                        )
                                        showCinemaGyroDialog = false
                                        userInteractionCounter++
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (cinemaVrMode == mode) Color(0xFFFFC857) else Color(0xFFFFD98A),
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = label,
                                    color = if (cinemaVrMode == mode) Color(0xFFFFC857) else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                },
                containerColor = CartoonCardBg
            )
        }

        if (showCinemaViewDialog) {
            val seatRows = listOf("A", "B", "C", "D", "E", "F", "G", "H")
            val seatColumns = (1..16).map { it.toString() }
            val seatCellSize = 36.dp
            val seatGridWidth = 24.dp + seatCellSize * 16 + 8.dp * 16
            val occupiedCinemaSeats = if (isCinema3dWatchParty) {
                activePartyRoom?.seatAssignments
                    ?.filterKeys { it != watchPartyState?.currentUserId }
                    ?.values
                    ?.toSet()
                    .orEmpty()
            } else {
                emptySet()
            }
            BasicAlertDialog(
                onDismissRequest = { showCinemaViewDialog = false },
                modifier = Modifier.widthIn(max = 560.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF17161E),
                    border = BorderStroke(1.dp, CartoonBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = if (isCinema3dWatchParty) {
                                "Pilih Kursi Kamu di Nobar 3D"
                            } else {
                                "Pilih Kursi Cartoon+ MAX 3D"
                            },
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "LAYAR FILM",
                            color = Color(0xFFFFC857),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFC857).copy(alpha = 0.12f))
                                .padding(vertical = 8.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Column(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.width(seatGridWidth),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                            ) {
                                Spacer(modifier = Modifier.width(24.dp))
                                seatColumns.forEach { columnLabel ->
                                    Text(
                                        text = columnLabel,
                                        color = Color(0xFFFFD98A),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.width(seatCellSize),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                            seatRows.forEachIndexed { rowIndex, rowLabel ->
                                Row(
                                    modifier = Modifier.width(seatGridWidth),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                                ) {
                                    Text(
                                        text = rowLabel,
                                        color = Color(0xFFFFD98A),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.width(24.dp)
                                    )
                                    seatColumns.forEachIndexed { columnIndex, _ ->
                                        val isSelected = selectedSeatRow == rowIndex &&
                                            selectedSeatColumn == columnIndex
                                        val seatId = "${seatRows[rowIndex]}${seatColumns[columnIndex]}"
                                        val isOccupied = seatId in occupiedCinemaSeats
                                        val isSweetSpot = rowIndex in 2..4 && columnIndex in 7..8
                                        Box(
                                            modifier = Modifier
                                                .requiredSize(seatCellSize)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(
                                                    when {
                                                        isSelected -> Color(0xFFFFC857)
                                                        isOccupied -> Color(0xFF512C2C)
                                                        isSweetSpot -> Color(0xFFFFC857).copy(alpha = 0.18f)
                                                        else -> CartoonSurfaceVariant
                                                    }
                                                )
                                                .border(
                                                    1.dp,
                                                    when {
                                                        isSelected -> Color(0xFFFFE4A1)
                                                        isOccupied -> Color(0xFFFF5252).copy(alpha = 0.45f)
                                                        isSweetSpot -> Color(0xFFFFC857).copy(alpha = 0.5f)
                                                        else -> CartoonBorder
                                                    },
                                                    RoundedCornerShape(9.dp)
                                                )
                                                .clickable(enabled = !isOccupied) {
                                                    selectedSeatRow = rowIndex
                                                    selectedSeatColumn = columnIndex
                                                    isCinemaSeatPickerMode = false
                                                    isCinemaIframeInteractive = false
                                                    cinemaViewAngles[0] = 0f
                                                    cinemaViewAngles[1] = 0f
                                                    if (isCinema3dWatchParty) {
                                                        onWatchPartyCinemaSeat(seatId)
                                                    }
                                                    showControls = false
                                                }
                                                .testTag("player_cinema_seat_${rowIndex}_$columnIndex"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (isSelected) "X" else if (isOccupied) "•" else seatColumns[columnIndex],
                                                color = if (isSelected) Color(0xFF211606) else if (isOccupied) Color(0xFFFF9A9A) else Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Text(
                            text = if (isCinema3dWatchParty) {
                                "Pilih posisi kursi untuk sudut pandangmu di bioskop nobar 3D. Kursi tengah memberi pandangan seimbang."
                            } else {
                                "Pilih kursi untuk mengubah sudut kamera 3D. Kursi tengah memberi sudut pandang paling seimbang."
                            },
                            color = CartoonTextSecondary,
                            fontSize = 11.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    showCinemaViewDialog = false
                                    isCinemaSeatPickerMode = true
                                    isCinemaIframeInteractive = false
                                    cinemaWebViewInstance?.evaluateJavascript(
                                        "window.setCinemaIframeInteractive(false);",
                                        null
                                    )
                                    showControls = false
                                    userInteractionCounter++
                                }
                            ) {
                                Text("Pilih di 3D", color = Color(0xFFFFD98A), fontWeight = FontWeight.Bold)
                            }
                            TextButton(
                                onClick = { showCinemaViewDialog = false }
                            ) {
                                Text("Selesai", color = Color(0xFFFFC857), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (showEpisodePicker && playerState.movie.isTv) {
            val movie = playerState.movie
            val knownSeasons = movie.seasonsList.orEmpty()
                .map { it.seasonNumber }
                .filter { it > 0 }
                .distinct()
                .sorted()
            val totalSeasons = movie.getTotalSeasons().coerceAtLeast(knownSeasons.maxOrNull() ?: 1)
            val seasons = (1..totalSeasons.coerceAtMost(100))
                .toSet()
                .union(knownSeasons.toSet())
                .toList()
                .sorted()
            val seasonEpisodes = movie.episodesBySeason?.get(pickerSeason.toString())

            BasicAlertDialog(
                onDismissRequest = { showEpisodePicker = false },
                modifier = Modifier.widthIn(max = 520.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF17161E),
                    border = BorderStroke(1.dp, CartoonBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Pilih Season & Episode",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            seasons.forEach { seasonNumber ->
                                val season = movie.seasonsList?.firstOrNull { it.seasonNumber == seasonNumber }
                                val selected = pickerSeason == seasonNumber
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) CartoonOrange.copy(alpha = 0.14f) else CartoonSurfaceVariant)
                                        .border(
                                            1.dp,
                                            if (selected) CartoonOrange.copy(alpha = 0.5f) else CartoonBorder,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            pickerSeason = seasonNumber
                                            if (movie.episodesBySeason?.containsKey(seasonNumber.toString()) != true) {
                                                viewModel.loadPlayerSeasonEpisodes(seasonNumber)
                                            }
                                            userInteractionCounter++
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = season?.name?.takeIf { it.isNotBlank() } ?: "Season $seasonNumber",
                                        color = if (selected) CartoonAmberLight else Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        if (mainUiState.loadingSeasonEpisodes == pickerSeason && seasonEpisodes == null) {
                            Text(
                                text = "Memuat episode...",
                                color = CartoonTextSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 20.dp)
                            )
                        } else if (seasonEpisodes == null) {
                            LaunchedEffect(pickerSeason) {
                                viewModel.loadPlayerSeasonEpisodes(pickerSeason)
                            }
                            Text(
                                text = "Memuat episode terbaru untuk season ini...",
                                color = CartoonTextSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 20.dp)
                            )
                        } else if (seasonEpisodes.isEmpty()) {
                            Text(
                                text = "Episode untuk season ini tidak tersedia.",
                                color = CartoonTextSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 20.dp)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.heightIn(max = 300.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(seasonEpisodes) { episode ->
                                    val selected = playerState.currentSeason == pickerSeason &&
                                        playerState.currentEpisode == episode.episodeNumber
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (selected) CartoonCardBg else CartoonSurfaceVariant)
                                            .border(
                                                1.dp,
                                                if (selected) CartoonOrange.copy(alpha = 0.55f) else CartoonBorder,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable(enabled = !isEpisodeSelectionLocked) {
                                                if (!isEpisodeSelectionLocked) {
                                                    viewModel.switchEpisode(pickerSeason, episode.episodeNumber)
                                                    isEpisodeSelectionLocked = true
                                                    showEpisodePicker = false
                                                    userInteractionCounter++
                                                }
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                            .testTag("player_episode_${pickerSeason}_${episode.episodeNumber}"),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (selected) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = if (selected) CartoonAmberLight else CartoonTextSecondary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${episode.episodeNumber}. ${episode.title}",
                                                color = Color.White,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (episode.duration.isNotBlank()) {
                                                Text(episode.duration, color = CartoonTextSecondary, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // -------------------------------------------------------------
        // NATIVE JETPACK COMPOSE SUBTITLE OVERLAY (SubSource & External)
        // -------------------------------------------------------------
        val currentSubtitleCue = remember(currentTimeSec, subtitleOffsetSec, activeExternalCues) {
            val effectiveTime = currentTimeSec + subtitleOffsetSec
            SubtitleParser.findActiveCue(activeExternalCues, effectiveTime)
        }

        if (currentSubtitleCue != null && currentSubtitleCue.text.isNotBlank() && !isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(
                        bottom = if (showControls) 130.dp else 36.dp,
                        start = 32.dp,
                        end = 32.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .animateContentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.85f))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = currentSubtitleCue.text,
                        color = Color.White,
                        fontSize = 18.5.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 26.5.sp,
                        letterSpacing = 0.3.sp,
                        textAlign = TextAlign.Center,
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = Shadow(
                                color = Color.Black,
                                offset = Offset(2f, 2f),
                                blurRadius = 6f
                            )
                        )
                    )
                }
            }
        }

        // -------------------------------------------------------------
        // SUBTITLE SELECTION DIALOG (SubSource Online + Bawaan Player)
        // -------------------------------------------------------------
        if (showSubtitleDialog) {
            BasicAlertDialog(
                onDismissRequest = { showSubtitleDialog = false },
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Surface(
                    color = CartoonCardBg,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, CartoonBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 500.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        // Dialog Header (Fixed at top)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(CartoonOrange.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Subtitles,
                                        contentDescription = null,
                                        tint = CartoonOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Pilih Subtitle",
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = playerState.movie.displayTitle,
                                        color = CartoonTextSecondary,
                                        fontSize = 11.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF22202E))
                                        .clickable { loadSubtitlesAutomatically(true) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Muat Ulang",
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF22202E))
                                        .clickable { showSubtitleDialog = false },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Tutup",
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }

                        // Subtitle List Data
                        val downloadedSubs = remember(mediaKey, storageUpdateKey) {
                            storageManager.getDownloadedSubtitlesForMedia(mediaKey)
                        }

                        val mergedSubtitles = remember(allSubSourceSubtitles, downloadedSubs) {
                            val existingIds = allSubSourceSubtitles.map { it.subtitleId }.toSet()
                            val localOnly = downloadedSubs.filter { it.subtitleId !in existingIds }.map { localMeta ->
                                SubSourceSubtitle(
                                    subtitleId = localMeta.subtitleId,
                                    movieId = 0L,
                                    language = localMeta.language,
                                    releaseInfo = listOf(localMeta.releaseName),
                                    downloads = 0
                                )
                            }
                            localOnly + allSubSourceSubtitles
                        }

                        val displayedSubtitles = remember(mergedSubtitles, selectedSubSourceLang) {
                            when (selectedSubSourceLang.lowercase(Locale.ROOT)) {
                                "indonesian" -> mergedSubtitles.filter { it.isIndonesian() }
                                "english" -> mergedSubtitles.filter {
                                    it.language.trim().equals("english", ignoreCase = true) ||
                                        it.language.trim().equals("en", ignoreCase = true)
                                }
                                else -> mergedSubtitles
                            }
                        }

                        // Unified scrollable container so active subtitle and list never cramp together
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // 1. ACTIVE SUBTITLE & SYNC SECTION
                            if (activeExternalCues.isNotEmpty()) {
                                item(key = "active_subtitle_card") {
                                    val currentOffset = remember(subtitleOffsetSec) {
                                        (kotlin.math.round(subtitleOffsetSec * 10f)) / 10f
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color(0xFF1B1A26))
                                            .border(1.dp, CartoonOrange.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        // Header Row: Active Badge + Title + Matikan Button
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(CircleShape)
                                                        .background(CartoonOrange.copy(alpha = 0.18f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Subtitles,
                                                        contentDescription = null,
                                                        tint = CartoonOrange,
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(6.dp)
                                                                .clip(CircleShape)
                                                                .background(Color(0xFF4CAF50))
                                                        )
                                                        Text(
                                                            text = "SUBTITLE AKTIF",
                                                            color = CartoonOrange,
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            letterSpacing = 0.6.sp
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = activeExternalSubName ?: "Subtitle Aktif",
                                                        color = Color.White,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }

                                            // Clean "Matikan" Button
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF38161E))
                                                    .border(1.dp, Color(0xFFFF5252).copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        activeExternalCues = emptyList()
                                                        activeExternalSubName = null
                                                        subtitleOffsetSec = 0f
                                                        storageManager.clearActiveSubtitle(mediaKey)
                                                        Toast.makeText(context, "Subtitle dinonaktifkan", Toast.LENGTH_SHORT).show()
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = null,
                                                        tint = Color(0xFFFF6B6B),
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = "Matikan",
                                                        color = Color(0xFFFF6B6B),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }

                                        HorizontalDivider(
                                            color = Color.White.copy(alpha = 0.08f),
                                            thickness = 1.dp
                                        )

                                        // Sync Status Row
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Tune,
                                                    contentDescription = null,
                                                    tint = CartoonTextSecondary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Sinkronisasi Waktu Subtitle",
                                                    color = CartoonTextSecondary,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }

                                            val offsetText = if (kotlin.math.abs(currentOffset) < 0.05f) {
                                                "Tepat (0.0s)"
                                            } else if (currentOffset > 0) {
                                                "+${currentOffset}s (Diperlambat)"
                                            } else {
                                                "${currentOffset}s (Dipercepat)"
                                            }

                                            val badgeBg = if (kotlin.math.abs(currentOffset) < 0.05f) {
                                                Color(0xFF1B2E20)
                                            } else {
                                                CartoonOrange.copy(alpha = 0.18f)
                                            }
                                            val badgeColor = if (kotlin.math.abs(currentOffset) < 0.05f) {
                                                Color(0xFF81C784)
                                            } else {
                                                CartoonOrange
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(badgeBg)
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = offsetText,
                                                    color = badgeColor,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        // Tactile Stepper Row: [-1s] [-0.5s] [Reset 0s] [+0.5s] [+1s]
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // -1.0s
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(34.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF252332))
                                                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        subtitleOffsetSec = (kotlin.math.round((subtitleOffsetSec - 1.0f) * 10f)) / 10f
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = "-1.0s", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }

                                            // -0.5s
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(34.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF252332))
                                                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        subtitleOffsetSec = (kotlin.math.round((subtitleOffsetSec - 0.5f) * 10f)) / 10f
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = "-0.5s", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }

                                            // Reset (0s)
                                            Box(
                                                modifier = Modifier
                                                    .weight(1.2f)
                                                    .height(34.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (kotlin.math.abs(currentOffset) > 0.05f) CartoonOrange.copy(alpha = 0.18f) else Color(0xFF22202E))
                                                    .border(
                                                        1.dp,
                                                        if (kotlin.math.abs(currentOffset) > 0.05f) CartoonOrange.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.08f),
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable {
                                                        subtitleOffsetSec = 0f
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "Reset (0s)",
                                                    color = if (kotlin.math.abs(currentOffset) > 0.05f) CartoonOrange else CartoonTextSecondary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            // +0.5s
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(34.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF252332))
                                                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        subtitleOffsetSec = (kotlin.math.round((subtitleOffsetSec + 0.5f) * 10f)) / 10f
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = "+0.5s", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }

                                            // +1.0s
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(34.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF252332))
                                                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        subtitleOffsetSec = (kotlin.math.round((subtitleOffsetSec + 1.0f) * 10f)) / 10f
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = "+1.0s", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            // 2. LANGUAGE FILTER ROW
                            item(key = "language_filter_tabs") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val indonesianCount = mergedSubtitles.count { it.language.equals("indonesian", ignoreCase = true) }
                                    val englishCount = mergedSubtitles.count { it.language.equals("english", ignoreCase = true) }

                                    listOf(
                                        "indonesian" to "Indonesia ($indonesianCount)",
                                        "english" to "English ($englishCount)",
                                        "all" to "Semua (${mergedSubtitles.size})"
                                    ).forEach { (langCode, label) ->
                                        val isSel = selectedSubSourceLang.equals(langCode, ignoreCase = true)
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (isSel) CartoonOrange else Color(0xFF1E1D27))
                                                .border(
                                                    1.dp,
                                                    if (isSel) CartoonOrange else CartoonBorder,
                                                    RoundedCornerShape(10.dp)
                                                )
                                                .clickable {
                                                    selectedSubSourceLang = langCode
                                                }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = label,
                                                color = if (isSel) Color.Black else CartoonTextSecondary,
                                                fontSize = 11.5.sp,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }

                            // 3. SUBTITLE LIST OR EMPTY/LOADING STATES
                            if (isSubSourceSearching) {
                                item(key = "searching_loader") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(160.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(28.dp),
                                                color = CartoonOrange,
                                                strokeWidth = 2.5.dp
                                            )
                                            Text(
                                                text = "Mencari subtitle otomatis...",
                                                color = CartoonTextSecondary,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            } else if (subSourceSearchError != null && mergedSubtitles.isEmpty()) {
                                item(key = "search_error") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(160.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = null,
                                                tint = CartoonTextSecondary,
                                                modifier = Modifier.size(32.dp)
                                            )
                                            Text(
                                                text = subSourceSearchError ?: "Subtitle tidak ditemukan",
                                                color = CartoonTextSecondary,
                                                fontSize = 12.sp,
                                                textAlign = TextAlign.Center
                                            )
                                            Button(
                                                onClick = { loadSubtitlesAutomatically(true) },
                                                colors = ButtonDefaults.buttonColors(containerColor = CartoonOrange),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                modifier = Modifier.height(34.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Refresh,
                                                    contentDescription = null,
                                                    tint = Color.Black,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Coba Lagi",
                                                    color = Color.Black,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            } else if (displayedSubtitles.isEmpty()) {
                                item(key = "empty_subs") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(
                                                text = if (selectedSubSourceLang == "indonesian") {
                                                    "Tidak ada subtitle Bahasa Indonesia"
                                                } else if (selectedSubSourceLang == "english") {
                                                    "Tidak ada subtitle Bahasa Inggris"
                                                } else {
                                                    "Tidak ada subtitle yang tersedia"
                                                },
                                                color = CartoonTextSecondary,
                                                fontSize = 12.sp,
                                                textAlign = TextAlign.Center
                                            )
                                            if (selectedSubSourceLang != "all" && mergedSubtitles.isNotEmpty()) {
                                                Button(
                                                    onClick = { selectedSubSourceLang = "all" },
                                                    colors = ButtonDefaults.buttonColors(containerColor = CartoonOrange),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                    modifier = Modifier.height(32.dp)
                                                ) {
                                                    Text(
                                                        text = "Tampilkan Semua (${mergedSubtitles.size})",
                                                        color = Color.Black,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                items(displayedSubtitles, key = { it.subtitleId }) { sub ->
                                    val isDownloading = downloadingSubtitleId == sub.subtitleId
                                    val isApplied = activeExternalSubName == sub.displayReleaseName
                                    val isSaved = remember(sub.subtitleId, storageUpdateKey) {
                                        storageManager.isDownloaded(sub.subtitleId)
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isApplied) CartoonOrange.copy(alpha = 0.15f) else Color(0xFF1E1D27)
                                            )
                                            .border(
                                                1.dp,
                                                if (isApplied) CartoonOrange else CartoonBorder,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .padding(horizontal = 14.dp, vertical = 11.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f, fill = false),
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(
                                                text = sub.displayReleaseName,
                                                color = Color.White,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(CartoonOrange.copy(alpha = 0.15f))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = when (sub.language.lowercase(Locale.ROOT)) {
                                                            "indonesian" -> "INDONESIA"
                                                            "english" -> "ENGLISH"
                                                            else -> sub.language.uppercase(Locale.ROOT)
                                                        },
                                                        color = CartoonOrange,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }

                                                if (isSaved) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.CheckCircle,
                                                            contentDescription = null,
                                                            tint = Color(0xFF4CAF50),
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                        Text(
                                                            text = "Tersimpan",
                                                            color = Color(0xFF81C784),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    }
                                                } else if ((sub.downloads ?: 0) > 0) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Download,
                                                            contentDescription = null,
                                                            tint = CartoonTextSecondary,
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                        Text(
                                                            text = "${sub.downloads}",
                                                            color = CartoonTextSecondary,
                                                            fontSize = 10.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        // Action buttons
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (isDownloading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(22.dp),
                                                    color = CartoonOrange,
                                                    strokeWidth = 2.dp
                                                )
                                            } else if (isApplied) {
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color(0xFF388E3C))
                                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Text(
                                                            text = "Aktif",
                                                            color = Color.White,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }

                                                if (isSaved) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(32.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(Color.Red.copy(alpha = 0.15f))
                                                            .border(1.dp, Color.Red.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                                            .clickable {
                                                                deleteDownloadedSubtitle(sub)
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Delete,
                                                            contentDescription = "Hapus Subtitle",
                                                            tint = Color.Red,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            } else if (isSaved) {
                                                Button(
                                                    onClick = {
                                                        applyDownloadedSubtitle(sub)
                                                    },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = CartoonOrange
                                                    ),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier.height(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.PlayArrow,
                                                        contentDescription = null,
                                                        tint = Color.Black,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(
                                                        text = "Gunakan",
                                                        color = Color.Black,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }

                                                // Tombol Delete Icon untuk subtitle yang tersimpan di HP
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                    .background(Color.Red.copy(alpha = 0.15f))
                                                    .border(1.dp, Color.Red.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        deleteDownloadedSubtitle(sub)
                                                    },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Hapus Subtitle",
                                                        tint = Color.Red,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            } else {
                                                Button(
                                                    onClick = {
                                                        downloadAndApplySubtitle(sub)
                                                    },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = CartoonOrange
                                                    ),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier.height(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Download,
                                                        contentDescription = null,
                                                        tint = Color.Black,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(
                                                        text = "Unduh",
                                                        color = Color.Black,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }



        // RESOLUTION / QUALITY SELECTION DIALOG
        if (showResolutionDialog) {
            BasicAlertDialog(
                onDismissRequest = { showResolutionDialog = false }
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(24.dp)),
                    color = Color(0xFF14131A),
                    tonalElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 480.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(CartoonOrange.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = null,
                                        tint = CartoonOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = "Atur Resolusi Video",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF22202E))
                                    .clickable { showResolutionDialog = false },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Resolution Options List
                        Text(
                            text = "💡 Resolusi berlaku untuk server yang mendukung multi-kualitas (JWPlayer / HLS). Jika tidak berubah, coba ganti server.",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            resolutionOptions.forEach { res ->
                                val isSelected = selectedResolution == res
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) CartoonOrange.copy(alpha = 0.18f) else CartoonSurfaceVariant.copy(alpha = 0.6f))
                                        .border(
                                            1.dp,
                                            if (isSelected) CartoonOrange else Color.Transparent,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            applyResolution(res)
                                            showResolutionDialog = false
                                            userInteractionCounter++
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = res,
                                        color = if (isSelected) CartoonOrange else Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )

                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = CartoonOrange,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.4f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // SPEED / PLAYBACK RATE SELECTION DIALOG
        if (showSpeedDialog) {
            BasicAlertDialog(
                onDismissRequest = { showSpeedDialog = false }
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(24.dp)),
                    color = Color(0xFF14131A),
                    tonalElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 480.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(CartoonOrange.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FastForward,
                                        contentDescription = null,
                                        tint = CartoonOrange,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    text = "Kecepatan Pemutaran",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF22202E))
                                    .clickable { showSpeedDialog = false },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Speed Options List
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            speedOptions.forEach { speed ->
                                val isSelected = selectedSpeed == speed
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) CartoonOrange.copy(alpha = 0.18f) else CartoonSurfaceVariant.copy(alpha = 0.6f))
                                        .border(
                                            1.dp,
                                            if (isSelected) CartoonOrange else Color.Transparent,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            applyPlaybackSpeed(speed)
                                            showSpeedDialog = false
                                            userInteractionCounter++
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = speed,
                                        color = if (isSelected) CartoonOrange else Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )

                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = CartoonOrange,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.4f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
