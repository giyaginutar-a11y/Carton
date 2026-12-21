package com.example.ui.player

internal val CINEMA_PLAYER_FRAME_BRIDGE_JS = """
    (function () {
        if (window === window.top || window.__cartoonCinemaFrameBridgeInstalled) return;
        window.__cartoonCinemaFrameBridgeInstalled = true;

        var channel = 'cartoonplus-cinema-player';

        function getVideo() {
            var videos = document.querySelectorAll('video');
            var bestVideo = null;
            var bestArea = -1;
            for (var i = 0; i < videos.length; i++) {
                var video = videos[i];
                var rect = video.getBoundingClientRect();
                var area = Math.max(0, rect.width) * Math.max(0, rect.height);
                if (video.videoWidth > 0) area += 1;
                if (area > bestArea) {
                    bestVideo = video;
                    bestArea = area;
                }
            }
            return bestVideo;
        }

        function getPlayers() {
            var jw = null;
            var art = window.art || window.artplayer || null;
            try {
                if (typeof window.jwplayer === 'function') jw = window.jwplayer();
            } catch (error) {}
            return {
                video: getVideo(),
                mediaPlayer: document.querySelector('media-player'),
                jw: jw,
                art: art
            };
        }

        function asArray(value) {
            if (!value) return [];
            if (typeof value.toArray === 'function') return value.toArray();
            if (typeof value.length === 'number') return Array.prototype.slice.call(value);
            return Array.isArray(value) ? value : [];
        }

        function cleanLabel(label) {
            return String(label || 'Subtitle').replace(/[|;]/g, ' ').trim();
        }

        function makeSubtitleList(players) {
            var tracks = [];
            var source = '';
            var anyActive = false;
            var mediaTracks = players.mediaPlayer && asArray(players.mediaPlayer.textTracks);
            if (mediaTracks && mediaTracks.length) {
                source = 'vidstack';
                for (var i = 0; i < mediaTracks.length; i++) {
                    var mediaTrack = mediaTracks[i];
                    var mediaKind = mediaTrack.kind || 'subtitles';
                    if (mediaKind !== 'subtitles' && mediaKind !== 'captions' && mediaTrack.kind) continue;
                    var mediaActive = mediaTrack.mode === 'showing' || mediaTrack.selected === true;
                    if (mediaActive) anyActive = true;
                    tracks.push(i + '|' + cleanLabel(mediaTrack.label || mediaTrack.language) + '|' + (mediaActive ? '1' : '0'));
                }
            }

            if (!tracks.length && players.jw && typeof players.jw.getCaptionsList === 'function') {
                var captions = players.jw.getCaptionsList() || [];
                if (captions.length > 1) {
                    source = 'jw';
                    var currentCaptions = players.jw.getCurrentCaptions ? players.jw.getCurrentCaptions() : 0;
                    for (var ci = 0; ci < captions.length; ci++) {
                        var caption = captions[ci];
                        var captionActive = ci === currentCaptions;
                        if (captionActive) anyActive = true;
                        tracks.push(ci + '|' + cleanLabel(caption.label || caption.name) + '|' + (captionActive ? '1' : '0'));
                    }
                }
            }

            if (!tracks.length && players.art && players.art.subtitle && players.art.option && players.art.option.subtitle) {
                source = 'art';
                var artActive = players.art.subtitle.show !== false;
                anyActive = artActive;
                tracks.push('0|' + cleanLabel(players.art.option.subtitle.name || players.art.option.subtitle.label) + '|' + (artActive ? '1' : '0'));
            }

            if (!tracks.length && players.video) {
                var textTracks = asArray(players.video.textTracks);
                if (textTracks.length) {
                    source = 'html5';
                    for (var ti = 0; ti < textTracks.length; ti++) {
                        var textTrack = textTracks[ti];
                        var textKind = textTrack.kind || 'subtitles';
                        if (textKind !== 'subtitles' && textKind !== 'captions' && textTrack.kind) continue;
                        var textActive = textTrack.mode === 'showing';
                        if (textActive) anyActive = true;
                        tracks.push(ti + '|' + cleanLabel(textTrack.label || textTrack.language) + '|' + (textActive ? '1' : '0'));
                    }
                }
            }

            if (!tracks.length) return '';
            if (source !== 'jw') tracks.unshift('-1|Off|' + (anyActive ? '0' : '1'));
            return source + '::' + tracks.join(';;');
        }

        function getSnapshot() {
            var players = getPlayers();
            if (!players.video && !players.mediaPlayer && !players.jw && !players.art) return null;

            var video = players.video;
            var mediaPlayer = players.mediaPlayer;
            var currentTime = video ? Number(video.currentTime) : Number(mediaPlayer && mediaPlayer.currentTime);
            var duration = video ? Number(video.duration) : Number(mediaPlayer && mediaPlayer.duration);
            var playing = video ? !video.paused : !!(mediaPlayer && !mediaPlayer.paused);
            var muted = video ? !!video.muted : !!(mediaPlayer && mediaPlayer.muted);

            if (players.jw) {
                try {
                    if (typeof players.jw.getPosition === 'function') currentTime = Number(players.jw.getPosition());
                    if (typeof players.jw.getDuration === 'function') duration = Number(players.jw.getDuration());
                    if (typeof players.jw.getState === 'function') playing = players.jw.getState() === 'playing';
                    if (typeof players.jw.getMute === 'function') muted = !!players.jw.getMute();
                } catch (error) {}
            } else if (players.art) {
                currentTime = Number(players.art.currentTime);
                duration = Number(players.art.duration);
                playing = !players.art.paused;
                muted = !!players.art.muted;
            }

            if (!isFinite(currentTime)) currentTime = 0;
            if (!isFinite(duration)) duration = 0;
            return {
                channel: channel,
                type: 'state',
                currentTime: currentTime,
                duration: duration,
                playing: playing,
                muted: muted,
                subtitles: makeSubtitleList(players)
            };
        }

        function sendSnapshot() {
            var snapshot = getSnapshot();
            if (snapshot && window.parent !== window) window.parent.postMessage(snapshot, '*');
        }

        function seekTo(players, seconds) {
            var target = Math.max(0, Number(seconds) || 0);
            var duration = players.video ? Number(players.video.duration) : Number(players.mediaPlayer && players.mediaPlayer.duration);
            if (isFinite(duration) && duration > 0) target = Math.min(target, duration);
            var handled = false;
            try {
                if (players.jw && typeof players.jw.seek === 'function') {
                    players.jw.seek(target);
                    handled = true;
                }
            } catch (error) {}
            try {
                if (players.art && typeof players.art.seek === 'function') {
                    players.art.seek(target);
                    handled = true;
                }
            } catch (error) {}
            try {
                if (players.mediaPlayer) {
                    players.mediaPlayer.currentTime = target;
                    handled = true;
                }
            } catch (error) {}
            try {
                if (players.video) {
                    players.video.currentTime = target;
                    handled = true;
                }
            } catch (error) {}
            return handled;
        }

        function setPlayback(players, shouldPlay) {
            var available = !!(players.video || players.mediaPlayer || players.jw || players.art);
            if (!available) return false;
            window.__cartoonCinemaUserPaused = !shouldPlay;
            try {
                if (players.jw) shouldPlay ? players.jw.play() : players.jw.pause();
            } catch (error) {}
            try {
                if (players.mediaPlayer && players.mediaPlayer.remoteControl) {
                    shouldPlay ? players.mediaPlayer.remoteControl.play() : players.mediaPlayer.remoteControl.pause();
                }
            } catch (error) {}
            try {
                if (players.art) shouldPlay ? players.art.play() : players.art.pause();
            } catch (error) {}
            try {
                if (players.video) {
                    if (shouldPlay) players.video.play().catch(function () {});
                    else players.video.pause();
                }
            } catch (error) {}
            return true;
        }

        function clickPlayControl() {
            var selectors = [
                '.jw-display-icon-container',
                '.jw-icon-play',
                '.vjs-big-play-button',
                '.plyr__control--overlaid',
                '.play-button',
                '.playBtn',
                '.player-play',
                '.icon-play',
                '[data-testid*="play" i]',
                '[aria-label*="play" i]',
                '[title*="play" i]',
                '[class*="play-button" i]',
                '[class*="play_btn" i]',
                '[id*="play" i]',
                'button',
                '[role="button"]'
            ].join(',');
            try {
                var controls = document.querySelectorAll(selectors);
                for (var i = 0; i < controls.length; i++) {
                    var control = controls[i];
                    if (control.disabled) continue;
                    var controlClass = (control.className || '').toString().toLowerCase();
                    var label = (
                        (control.getAttribute('aria-label') || '') + ' ' +
                        (control.getAttribute('title') || '') + ' ' +
                        (control.innerText || control.textContent || '')
                    ).toLowerCase();
                    var knownPlayControl = /jw-display-icon-container|jw-icon-play|vjs-big-play-button|plyr__control--overlaid|icon-play|play-button|playbtn/.test(controlClass);
                    var playLabel = label === 'play' || label === 'start' || label === 'watch' ||
                        label.indexOf('play video') !== -1 || label.indexOf('click to play') !== -1 ||
                        label.indexOf('start playback') !== -1 || label.indexOf('watch now') !== -1 ||
                        /(^|[^a-z])(play|start)([^a-z]|$)/i.test(label);
                    if (control.tagName === 'VIDEO') playLabel = true;
                    if (label.indexOf('pause') !== -1 || label.indexOf('stop') !== -1 ||
                        (!knownPlayControl && !playLabel)) continue;
                    var rect = control.getBoundingClientRect();
                    var style = window.getComputedStyle(control);
                    if (rect.width <= 0 || rect.height <= 0 ||
                        style.display === 'none' || style.visibility === 'hidden' || style.opacity === '0') continue;
                    var lastClickAt = Number(control.getAttribute('data-cartoon-auto-click-at') || 0);
                    if (Date.now() - lastClickAt < 2000) continue;
                    control.setAttribute('data-cartoon-auto-click-at', String(Date.now()));
                    control.click();
                    return true;
                }
            } catch (error) {}
            return false;
        }

        function autoPlay(players) {
            if (isPlaying(players)) return true;
            setPlayback(players, true);
            if (!isPlaying(players)) clickPlayControl();
            return isPlaying(players);
        }

        function isPlaying(players) {
            try {
                if (players.jw && typeof players.jw.getState === 'function') {
                    return players.jw.getState() === 'playing';
                }
            } catch (error) {}
            if (players.video) return !players.video.paused;
            if (players.mediaPlayer) return !players.mediaPlayer.paused;
            if (players.art) return !players.art.paused;
            return false;
        }

        function setSubtitle(players, payload) {
            var id = Number(payload.id);
            var source = String(payload.source || 'html5');
            if (source === 'jw' && players.jw && typeof players.jw.setCurrentCaptions === 'function') {
                players.jw.setCurrentCaptions(id < 0 ? 0 : id);
                return true;
            }
            if (source === 'art' && players.art && players.art.subtitle) {
                if (id < 0 && typeof players.art.subtitle.hide === 'function') players.art.subtitle.hide();
                else if (typeof players.art.subtitle.show === 'function') players.art.subtitle.show();
                return true;
            }

            var handled = false;
            var trackGroups = [];
            if (players.mediaPlayer) trackGroups.push(asArray(players.mediaPlayer.textTracks));
            if (players.video) trackGroups.push(asArray(players.video.textTracks));
            for (var gi = 0; gi < trackGroups.length; gi++) {
                var tracks = trackGroups[gi];
                for (var ti = 0; ti < tracks.length; ti++) {
                    try {
                        tracks[ti].mode = id === ti ? 'showing' : 'disabled';
                        handled = true;
                    } catch (error) {}
                }
            }
            if (players.mediaPlayer && players.mediaPlayer.remoteControl &&
                typeof players.mediaPlayer.remoteControl.changeTextTrackMode === 'function') {
                try {
                    players.mediaPlayer.remoteControl.changeTextTrackMode(id, id < 0 ? 'disabled' : 'showing');
                    handled = true;
                } catch (error) {}
            }
            return handled;
        }

        function applyCommand(message) {
            var players = getPlayers();
            var payload = message.payload || {};
            if (message.action === 'refresh') {
                sendSnapshot();
                return true;
            }
            if (message.action === 'toggle_play_pause') {
                return setPlayback(players, !isPlaying(players));
            }
            if (message.action === 'autoplay') {
                autoPlay(players);
                relayToChildren(message);
                return true;
            }
            if (message.action === 'play') return setPlayback(players, true);
            if (message.action === 'pause') return setPlayback(players, false);
            if (message.action === 'rewind_10' || message.action === 'forward_10') {
                var current = players.video ? Number(players.video.currentTime) : Number(players.mediaPlayer && players.mediaPlayer.currentTime);
                var delta = message.action === 'rewind_10' ? -10 : 10;
                return seekTo(players, (isFinite(current) ? current : 0) + delta);
            }
            if (message.action === 'seek') return seekTo(players, payload.seconds);
            if (message.action === 'mute') {
                var muted = !!payload.muted;
                try {
                    if (players.jw && typeof players.jw.setMute === 'function') players.jw.setMute(muted);
                } catch (error) {}
                try {
                    if (players.mediaPlayer) players.mediaPlayer.muted = muted;
                } catch (error) {}
                try {
                    if (players.art) players.art.muted = muted;
                } catch (error) {}
                try {
                    if (players.video) players.video.muted = muted;
                } catch (error) {}
                return !!(players.video || players.mediaPlayer || players.jw || players.art);
            }
            if (message.action === 'volume') {
                var volume = Math.max(0, Math.min(1, Number(payload.volume) || 0));
                try {
                    if (players.jw && typeof players.jw.setVolume === 'function') players.jw.setVolume(Math.round(volume * 100));
                } catch (error) {}
                try {
                    if (players.mediaPlayer) players.mediaPlayer.volume = volume;
                } catch (error) {}
                try {
                    if (players.art) players.art.volume = volume;
                } catch (error) {}
                try {
                    if (players.video) players.video.volume = volume;
                } catch (error) {}
                return !!(players.video || players.mediaPlayer || players.jw || players.art);
            }
            if (message.action === 'subtitle') return setSubtitle(players, payload);
            return false;
        }

        function isDirectChild(source) {
            for (var i = 0; i < window.frames.length; i++) {
                if (window.frames[i] === source) return true;
            }
            return false;
        }

        function relayToChildren(message) {
            for (var i = 0; i < window.frames.length; i++) {
                try {
                    window.frames[i].postMessage(message, '*');
                } catch (error) {}
            }
        }

        window.addEventListener('message', function (event) {
            var message = event.data;
            if (!message || message.channel !== channel) return;
            if (message.type === 'command' && event.source === window.parent) {
                if (window.parent === window.top && event.origin !== 'https://appassets.androidplatform.net') return;
                if (!applyCommand(message)) relayToChildren(message);
            } else if (message.type === 'state' && isDirectChild(event.source)) {
                window.parent.postMessage(message, '*');
            }
        });

        var autoplayAttempts = 0;
        var autoplayTimer = window.setInterval(function () {
            if (window.__cartoonCinemaUserPaused) {
                window.clearInterval(autoplayTimer);
                return;
            }
            var players = getPlayers();
            if (isPlaying(players)) {
                window.clearInterval(autoplayTimer);
                return;
            }
            autoPlay(players);
            autoplayAttempts++;
            if (autoplayAttempts >= 24) window.clearInterval(autoplayTimer);
        }, 500);

        window.setInterval(sendSnapshot, 500);
    })();
""".trimIndent()
