package com.example.ui.player

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Message
import android.util.Log
import android.view.View
import android.webkit.CookieManager
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream

/**
 * Nuclear-grade Ad-blocking, popup-destroyer, image-overlay suppressor,
 * and web-player control suppression tailored for all video streaming hosts.
 */
class AdBlockWebViewClient(
    private var baseStreamUrl: String,
    private val onPageFinishedCallback: ((String) -> Unit)? = null,
    private val onPageStartedCallback: ((String) -> Unit)? = null
) : WebViewClient() {

    companion object {
        private const val TAG = "AdBlockWebView"

        // Exhaustive ad network keywords, domains, ad server engines, trackers, and popup scripts
        private val AD_KEYWORDS = listOf(
            "popads", "popcash", "adsterra", "doubleclick", "onclickads", "propellerads",
            "exoclick", "adcash", "trafficjunky", "juicyads", "syndication", "adnxs",
            "taboola", "outbrain", "revcontent", "mgid", "histats", "1xbet", "betwinner",
            "bet365", "casino", "slot", "gacor", "maxwin", "zeus", "olympus", "pragmatic",
            "togel", "judol", "taruhan", "affiliate", "directrev", "coinhive",
            "hilltopads", "clickadu", "admaven", "monetag", "yieldlove", "bidswitch",
            "adrun", "redirect", "betting", "porn", "dating", "banner", "promo",
            "crypto", "cleaner", "antivirus", "notif", "popunder", "adtrue",
            "yandex.ru/ads", "an.yandex.ru", "mc.yandex.ru", "googlesyndication", "adservice",
            "adsense", "adsystem", "galaksion", "richpush", "propu.sh", "adpushup",
            "criteo", "rubiconproject", "pubmatic", "openx", "smartadserver", "inmobi",
            "applovin", "unityads", "vungle", "ironsource", "adblade", "adreactor",
            "bidvertiser", "adserver", "adtech", "adspeed", "adbutler", "adsupply",
            "robot-verify", "human-verify", "captcha-verify", "verify-human", "push-notif",
            "allow-notif", "notif-push", "bca-ad", "bri-ad", "dana-ad", "creative",
            "vast", "vpaid", "prebid", "spotx", "adzerk", "dsp", "adx",
            "adcontent", "beacon", "pixel", "telemetry",
            "onclickmega", "bidgear", "alwingulla", "wheonsee", "whosamung", "effectivecpmgate",
            "profitablegatecpm", "highperformancegate", "crypto-loot", "minexmr", "chaturbate",
            "livejasmin", "bongacams", "cam4", "adult", "xxx", "hookup", "erotic", "strip",
            "bonus100", "depo", "poker", "roulette", "jackpot", "300x250", "728x90", "160x600",
            "320x50", "300x600", "970x250", "floating-banner", "overlay-ad", "native-ad",
            "interstitial", "ad_box", "ad_layer", "ad_modal", "clicktag", "adunit"
        )

        private val AD_NETWORK_HOST_KEYWORDS = listOf(
            "popads", "popcash", "adsterra", "doubleclick", "onclickads", "propellerads",
            "exoclick", "adcash", "trafficjunky", "juicyads", "adnxs", "taboola",
            "outbrain", "revcontent", "mgid", "histats", "hilltopads", "clickadu",
            "admaven", "monetag", "yieldlove", "adrun", "adtrue", "spotx", "adzerk",
            "bidswitch", "googlesyndication", "an.yandex.ru", "mc.yandex.ru", "adservice",
            "adsense", "adsystem", "galaksion", "richpush", "adpushup", "criteo",
            "rubiconproject", "pubmatic", "openx", "smartadserver", "inmobi", "applovin",
            "unityads", "vungle", "ironsource", "adblade", "adreactor", "bidvertiser",
            "adserver", "adtech", "adspeed", "adbutler", "adsupply", "bidgear",
            "alwingulla", "wheonsee", "effectivecpmgate", "profitablegatecpm",
            "highperformancegate", "onclickmega"
        )

        private val ALLOWED_STREAM_HOSTS = listOf(
            "goodstream.cinevids.xyz",
            "goodstream.cc",
            "videm.xyz",
            "vidcore.net",
            "vidgod.net",
            "vidnest.fun",
            "vidfast.pro",
            "vidfast.vc",
            "vidsrc.sh",
            "vidsrc-embed.ru",
            "player.videasy.net",
            "vidsrc.to",
            "vidsrc.me",
            "vidsrc.xyz",
            "vidsrc.cc",
            "autoembed.cc",
            "2embed.cc",
            "embed.su",
            "tmdb.org",
            "cloudflare.com",
            "googleapis.com",
            "gstatic.com",
            "rabbitstream.net",
            "vizcloud.co",
            "mcloud.to",
            "streamtape.com",
            "voe.sx",
            "dood.to",
            "mixdrop.co",
            "upstream.to",
            "akamaihd.net",
            "fastly.net",
            "vimeo.com",
            "dailymotion.com",
            "vevox.to",
            "fembed.com"
        )

        private val VELOFLIX_PAGE_SETUP_JS = """
            (function() {
                if (window.__cartoonVeloflixSetupAttached) return;
                window.__cartoonVeloflixSetupAttached = true;
                var attempts = 0;
                function hideServerPanel(serverButton) {
                    var panel = serverButton.parentElement && serverButton.parentElement.parentElement;
                    if (panel) panel.style.setProperty('display', 'none', 'important');
                }
                var timer = setInterval(function() {
                    attempts++;
                    var dialog = Array.from(document.querySelectorAll('[role="dialog"]')).find(function(element) {
                        var label = (element.getAttribute('aria-label') || '') + ' ' + (element.innerText || '');
                        return /panduan menonton veloflix/i.test(label);
                    });
                    if (dialog) {
                        var checkbox = dialog.querySelector('input[type="checkbox"], [role="checkbox"]');
                        if (checkbox) {
                            var isChecked = checkbox.checked === true || checkbox.getAttribute('aria-checked') === 'true';
                            if (!isChecked) {
                                checkbox.click();
                            } else {
                                var closeButton = Array.from(dialog.querySelectorAll('button')).find(function(button) {
                                    var label = (button.getAttribute('aria-label') || '') + ' ' + (button.innerText || '');
                                    return /tutup panduan|lewati panduan/i.test(label);
                                });
                                if (closeButton) closeButton.click();
                            }
                        }
                    } else {
                        var serverButton = Array.from(document.querySelectorAll('button')).find(function(button) {
                            var label = button.getAttribute('aria-label') || '';
                            return label.toLowerCase().indexOf('server: velo') === 0;
                        });
                        if (serverButton) {
                            var currentLabel = serverButton.getAttribute('aria-label') || '';
                            if (currentLabel.toLowerCase().indexOf('server: velo-9') === 0) {
                                hideServerPanel(serverButton);
                                clearInterval(timer);
                                return;
                            }
                            var listbox = document.querySelector('[role="listbox"][aria-label="Server"]');
                            if (!listbox) {
                                serverButton.click();
                            } else {
                                var velo9 = Array.from(listbox.querySelectorAll('[role="option"]')).find(function(option) {
                                    return (option.innerText || '').split('\n').some(function(line) {
                                        return line.trim().toLowerCase() === 'velo-9';
                                    });
                                });
                                if (velo9) velo9.click();
                            }
                        }
                    }
                    if (attempts >= 60) clearInterval(timer);
                }, 250);
            })();
        """.trimIndent()

        val AD_BLOCK_CSS_JS = """
            (function() {
                // 0. NUCLEAR: Permanently override HTMLVideoElement.prototype.controls
                try {
                    Object.defineProperty(HTMLVideoElement.prototype, 'controls', {
                        get: function() { return false; },
                        set: function(v) { /* permanently blocked */ },
                        configurable: false,
                        enumerable: false
                    });
                } catch(e) {}

                // 0b. Proxy setAttribute to block 'controls' attribute on video elements
                try {
                    var origSetAttr = Element.prototype.setAttribute;
                    Element.prototype.setAttribute = function(name, value) {
                        if (this.tagName === 'VIDEO' && name === 'controls') return;
                        return origSetAttr.call(this, name, value);
                    };
                } catch(e) {}

                // 1. Permanently neutralize window.open, dialogs, service workers, and notifications across window and all parent frames
                try {
                    var noop = function() { return null; };
                    function blockWindowOpen(target) {
                        try {
                            Object.defineProperty(target, 'open', {
                                value: noop,
                                writable: false,
                                configurable: false
                            });
                        } catch(e) {
                            try { target.open = noop; } catch(ignore) {}
                        }
                    }
                    blockWindowOpen(window);
                    if (window.parent && window.parent !== window) blockWindowOpen(window.parent);
                    if (window.top && window.top !== window) blockWindowOpen(window.top);
                    window.alert = noop;
                    window.confirm = function() { return false; };
                    window.prompt = noop;
                    window.showModalDialog = noop;
                    window.onbeforeunload = null;

                    if (window.Notification) {
                        window.Notification.requestPermission = function() {
                            return Promise.resolve('denied');
                        };
                    }
                    if (navigator.serviceWorker) {
                        navigator.serviceWorker.register = function() {
                            return Promise.reject(new Error('Blocked'));
                        };
                    }
                } catch(e) {}

                // 2. CSS to aggressively hide ALL random image popups, ad overlays, fake captchas, badges, floating cards & banners
                var HIDE_ADS_AND_CONTROLS_CSS = [
                    'video::-webkit-media-controls { background: transparent !important; }',
                    'video::-webkit-media-controls-enclosure { background: transparent !important; }',
                    'video::-webkit-media-text-track-container { display: block !important; opacity: 1 !important; visibility: visible !important; pointer-events: none !important; }',
                    'video::-webkit-media-text-track-display { display: block !important; opacity: 1 !important; visibility: visible !important; pointer-events: none !important; }',

                    'media-controls, .jw-controlbar, .vjs-control-bar, .plyr__controls, .art-controls, .fluid_controls_container, .dplayer-controller, .control-bar, video::-webkit-media-controls-panel { transition: opacity 0.35s ease !important; }',

                    '.cartoon-controls-hidden media-controls, .cartoon-controls-hidden [data-media-controls], ' +
                    '.cartoon-controls-hidden .jw-controlbar, .cartoon-controls-hidden .jw-controls-backdrop, .cartoon-controls-hidden .jw-display-icon-container, ' +
                    '.cartoon-controls-hidden .vjs-control-bar, .cartoon-controls-hidden .plyr__controls, ' +
                    '.cartoon-controls-hidden .art-controls, .cartoon-controls-hidden .art-bottom, .cartoon-controls-hidden .art-layers, .cartoon-controls-hidden .art-mask, ' +
                    '.cartoon-controls-hidden .fluid_controls_container, .cartoon-controls-hidden .dplayer-controller, .cartoon-controls-hidden .dplayer-controller-mask, ' +
                    '.cartoon-controls-hidden .control-bar, .cartoon-controls-hidden .controls-container, ' +
                    '.cartoon-controls-hidden video::-webkit-media-controls-panel { opacity: 0 !important; pointer-events: none !important; transition: opacity 0.4s ease !important; }',

                    '.jw-ads, .jw-ad-ui, .jw-ad-controls, .jw-ad-clickzone, .jw-ad-title, .jw-skip { display: none !important; opacity: 0 !important; visibility: hidden !important; pointer-events: none !important; }',
                    '.vjs-ima3-html5-ad-container, .ima-ad-container, .vjs-ad-loading { display: none !important; opacity: 0 !important; visibility: hidden !important; pointer-events: none !important; }',

                    'img[src*="ad"], img[src*="banner"], img[src*="promo"], img[src*="pop"], img[src*="slot"], img[src*="judi"], img[src*="aff"], img[src*="click"], img[src*="track"], img[src*="creative"], img[src*="offer"], img[src*="300x"], img[src*="728x"], img[src*="160x"], img[class*="ad"], img[id*="ad"], img[class*="banner"], img[id*="banner"], img[class*="popup"], img[id*="popup"] { display: none !important; opacity: 0 !important; visibility: hidden !important; pointer-events: none !important; width: 0 !important; height: 0 !important; }',
                    'a[target="_blank"], a[href*="http"]:not([href*="vidcore"]):not([href*="vidgod"]):not([href*="vidnest"]):not([href*="vidfast"]):not([href*="vidsrc"]):not([href*="videasy"]) { display: none !important; opacity: 0 !important; visibility: hidden !important; pointer-events: none !important; width: 0 !important; height: 0 !important; }',
                    '[class*="robot"], [id*="robot"], [class*="captcha"], [id*="captcha"], [class*="human-verif"], [id*="human-verif"], [class*="verification"], [id*="verification"] { display: none !important; opacity: 0 !important; visibility: hidden !important; pointer-events: none !important; height: 0 !important; width: 0 !important; }',
                    '[class*="ad-"], [class*="ads-"], [class*="ad_"], [class*="ads_"], [id*="ad-"], [id*="ads-"], [id*="ad_"], [id*="ads_"], [class*="banner"], [id*="banner"], [class*="sponsor"], [id*="sponsor"], [class*="promo"], [id*="promo"], [class*="popunder"], [id*="popunder"], [class*="popup"], [id*="popup"], [class*="interstitial"], [id*="interstitial"] { display: none !important; opacity: 0 !important; visibility: hidden !important; pointer-events: none !important; }',
                    '[class*="slot"], [id*="slot"], [class*="gacor"], [id*="gacor"], [class*="judi"], [id*="judi"], [class*="taruhan"], [id*="taruhan"], [class*="bri-"], [id*="bri-"], [class*="bca-"], [id*="bca-"], [class*="dana-"], [id*="dana-"], [class*="overlay-ad"], [id*="overlay-ad"] { display: none !important; opacity: 0 !important; visibility: hidden !important; pointer-events: none !important; }',
                    '.ad-container, #ad-container, .ads-overlay, #ads-overlay, .advertisement, #advertisement, [data-ad], [data-ad-client], [data-ad-slot], [class*="floating-banner"], [id*="floating-banner"] { display: none !important; opacity: 0 !important; visibility: hidden !important; pointer-events: none !important; }',

                    'iframe[src*="ads"], iframe[src*="banner"], iframe[src*="pop"], iframe[src*="track"], iframe[src*="promo"], iframe[src*="creative"], iframe[src*="cash"], iframe[src*="adsterra"] { display: none !important; opacity: 0 !important; visibility: hidden !important; pointer-events: none !important; }',

                    '::cue { color: #ffffff !important; text-shadow: 0 0 4px #000, 0 0 8px #000, 1px 1px 2px #000 !important; font-weight: 700 !important; font-size: 1.15em !important; background-color: rgba(0,0,0,0.75) !important; padding: 2px 8px !important; border-radius: 4px !important; }',
                    'media-captions, vds-captions, [data-part="captions"], [class*="captions"], [class*="cue"], [data-part="cue"], .vds-cue, .art-subtitle, .art-subtitles { display: block !important; opacity: 1 !important; visibility: visible !important; z-index: 2147483646 !important; pointer-events: none !important; }',
                    '.jw-captions { opacity: 1 !important; visibility: visible !important; z-index: 2147483647 !important; pointer-events: none !important; }',
                    '.jw-captions-window { opacity: 1 !important; visibility: visible !important; }',
                    '.jw-text-track-container, .jw-text-track-cue { color: #ffffff !important; text-shadow: 0 0 4px #000, 0 0 8px #000 !important; font-weight: 700 !important; font-size: 16px !important; pointer-events: none !important; }',
                    '.vjs-text-track-display, .vjs-text-track-cue, .vjs-captions-menu-item { display: block !important; opacity: 1 !important; visibility: visible !important; z-index: 2147483647 !important; pointer-events: none !important; }',
                    '.plyr__captions, .plyr__caption { display: block !important; opacity: 1 !important; visibility: visible !important; z-index: 2147483647 !important; color: #ffffff !important; text-shadow: 0 0 4px #000, 0 0 8px #000 !important; font-weight: 700 !important; pointer-events: none !important; }',
                    '#cartoon-sub-ov { position: fixed !important; bottom: 10% !important; left: 50% !important; transform: translateX(-50%) !important; max-width: 88% !important; text-align: center !important; color: #fff !important; background: rgba(0,0,0,0.82) !important; font-family: sans-serif !important; font-size: 18px !important; font-weight: 700 !important; line-height: 1.5 !important; padding: 6px 16px !important; border-radius: 6px !important; text-shadow: 1px 1px 4px #000 !important; z-index: 2147483647 !important; pointer-events: none !important; box-sizing: border-box !important; }'
                ].join('\n');

                function applyWebControlHiding(targetDoc) {
                    try {
                        if (!targetDoc) return;
                        var existing = targetDoc.getElementById('hide-web-controls-style');
                        if (existing) {
                            existing.textContent = HIDE_ADS_AND_CONTROLS_CSS;
                        } else {
                            var styleEl = targetDoc.createElement('style');
                            styleEl.id = 'hide-web-controls-style';
                            styleEl.textContent = HIDE_ADS_AND_CONTROLS_CSS;
                            (targetDoc.head || targetDoc.documentElement).appendChild(styleEl);
                        }
                    } catch(e) {}
                }

                if (!window._cartoonAutoHideInit) {
                    window._cartoonAutoHideInit = true;
                    var _hideTimer = null;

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

                    window.__setEmbedControlsVisible = function(visible) {
                        var allW = getAllWins(window);
                        for (var i = 0; i < allW.length; i++) {
                            try {
                                var doc = allW[i].document;
                                if (doc && doc.documentElement) {
                                    if (visible) {
                                        doc.documentElement.classList.remove('cartoon-controls-hidden');
                                    } else {
                                        doc.documentElement.classList.add('cartoon-controls-hidden');
                                    }
                                }
                            } catch(e) {}
                        }
                    };

                    function resetEmbedControlsTimer() {
                        window.__setEmbedControlsVisible(true);
                        if (_hideTimer) clearTimeout(_hideTimer);
                        _hideTimer = setTimeout(function() {
                            var allW = getAllWins(window);
                            var anyPlaying = false;
                            for (var i = 0; i < allW.length; i++) {
                                try {
                                    var v = allW[i].document.querySelector('video');
                                    if (v && !v.paused) anyPlaying = true;
                                } catch(e) {}
                            }
                            if (anyPlaying) {
                                window.__setEmbedControlsVisible(false);
                            }
                        }, 3500);
                    }

                    ['touchstart', 'touchmove', 'mousemove', 'pointerdown'].forEach(function(evt) {
                        window.addEventListener(evt, resetEmbedControlsTimer, { passive: true, capture: true });
                    });

                    window.addEventListener('play', function() {
                        resetEmbedControlsTimer();
                    }, { capture: true });

                    setTimeout(resetEmbedControlsTimer, 2000);
                }

                var AD_TEXT_PATTERNS = [
                    'bukan robot', 'not a robot', 'human verification', 'verifikasi', 'click allow', 
                    'press allow', 'tekan izinkan', 'confirm you are', 'slot gacor', 'maxwin', 
                    'deposit', 'pragmatic', 'judi', 'daftar bri', 'bank bri', 'bank bca', 
                    'dana kaget', 'klaim bonus', 'freebet', 'zeus', 'olympus', '100% bonus'
                ];

                function isSuspiciousAdElement(el) {
                    try {
                        if (!el || el.nodeType !== 1) return false;
                        if (el.tagName === 'VIDEO') return false;
                        if (el.tagName === 'BODY' || el.tagName === 'HTML') return false;
                        if (el.querySelector('video')) return false;

                        var tag = el.tagName;
                        var id = (el.id || '').toLowerCase();
                        var cls = (el.className || '').toString().toLowerCase();

                        if (cls.includes('caption') || cls.includes('subtitle') || cls.includes('jw-text') ||
                            cls.includes('vjs-text') || cls.includes('plyr__caption') || cls.includes('cue') ||
                            id.includes('caption') || id.includes('subtitle')) {
                            return false;
                        }

                        if (tag === 'IMG') {
                            var src = (el.src || '').toLowerCase();
                            if (src.includes('banner') || src.includes('promo') || src.includes('ad') || 
                                src.includes('slot') || src.includes('judi') || src.includes('pop') || 
                                src.includes('300x') || src.includes('728x') || src.includes('160x') ||
                                id.includes('ad') || id.includes('banner') || cls.includes('ad') || cls.includes('banner')) {
                                return true;
                            }
                            var parent = el.parentElement;
                            if (parent && parent.tagName === 'A') return true;
                        }

                        if (id.includes('ad-') || id.includes('ads-') || id.includes('banner') || id.includes('popup') || 
                            id.includes('sponsor') || id.includes('captcha') || id.includes('robot') || id.includes('verify') || 
                            id.includes('slot') || id.includes('gacor') || id.includes('judi') || id.includes('modal') ||
                            cls.includes('ad-') || cls.includes('ads-') || cls.includes('banner') || cls.includes('popup') || 
                            cls.includes('sponsor') || cls.includes('captcha') || cls.includes('robot') || cls.includes('verify') || 
                            cls.includes('slot') || cls.includes('gacor') || cls.includes('judi') || cls.includes('overlay') ||
                            cls.includes('modal') || cls.includes('interstitial')) {
                            return true;
                        }

                        var text = (el.innerText || el.textContent || '').toLowerCase().trim();
                        if (text.length > 0 && text.length < 200) {
                            for (var k = 0; k < AD_TEXT_PATTERNS.length; k++) {
                                if (text.includes(AD_TEXT_PATTERNS[k])) {
                                    return true;
                                }
                            }
                        }
                    } catch(err) {}
                    return false;
                }

                function cleanTargetDocument(targetDoc) {
                    try {
                        if (!targetDoc) return;
                        applyWebControlHiding(targetDoc);

                        var links = targetDoc.querySelectorAll('a[target="_blank"], a[target]');
                        for (var i = 0; i < links.length; i++) {
                            links[i].removeAttribute('target');
                            links[i].setAttribute('href', 'javascript:void(0)');
                        }

                        var elements = targetDoc.querySelectorAll('div, a, span, iframe, img, section, aside, dialog');
                        for (var j = 0; j < elements.length; j++) {
                            var node = elements[j];
                            if (isSuspiciousAdElement(node)) {
                                node.remove();
                            }
                        }
                    } catch(e) {}
                }

                function recursivelyCleanWindows(win) {
                    try {
                        if (!win) return;
                        cleanTargetDocument(win.document);
                        for (var i = 0; i < win.frames.length; i++) {
                            try {
                                recursivelyCleanWindows(win.frames[i]);
                            } catch(e) {}
                        }
                    } catch(e) {}
                }

                function interceptAdClicks(e) {
                    var target = e.target;
                    while (target && target !== document.body && target !== document.documentElement) {
                        if (target.tagName === 'A') {
                            e.preventDefault();
                            e.stopPropagation();
                            e.stopImmediatePropagation();
                            try { target.remove(); } catch(err) {}
                            return false;
                        }
                        if (isSuspiciousAdElement(target)) {
                            e.preventDefault();
                            e.stopPropagation();
                            e.stopImmediatePropagation();
                            try { target.remove(); } catch(err) {}
                            return false;
                        }
                        target = target.parentElement;
                    }
                }
                window.addEventListener('click', interceptAdClicks, true);
                window.addEventListener('touchend', interceptAdClicks, true);

                try {
                    var observer = new MutationObserver(function(mutations) {
                        for (var m = 0; m < mutations.length; m++) {
                            var added = mutations[m].addedNodes;
                            for (var n = 0; n < added.length; n++) {
                                var node = added[n];
                                if (node.nodeType === 1 && isSuspiciousAdElement(node)) {
                                    node.remove();
                                }
                            }
                        }
                    });
                    observer.observe(document.documentElement || document.body, {
                        childList: true,
                        subtree: true
                    });
                } catch(e) {}

                // Initial clean
                recursivelyCleanWindows(window);

            })();
        """.trimIndent()
    }

    fun updateStreamUrl(newUrl: String) {
        baseStreamUrl = newUrl
    }

    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
        val uri = request?.url ?: return false
        val urlString = uri.toString()
        val scheme = uri.scheme?.lowercase() ?: ""

        if (scheme != "http" && scheme != "https") {
            Log.d(TAG, "Blocked non-web intent scheme: $urlString")
            return true
        }

        if (isAdUrl(uri)) {
            Log.d(TAG, "Blocked redirect to ad domain: $urlString")
            return true
        }

        if (!request.isForMainFrame) return false

        val currentHost = Uri.parse(baseStreamUrl).host?.lowercase()?.removePrefix("www.").orEmpty()
        val targetHost = uri.host?.lowercase()?.removePrefix("www.").orEmpty()
        val isSameHost = currentHost.isNotEmpty() && targetHost == currentHost
        val isAllowedStreamHost = isKnownStreamHost(targetHost)

        if (!isSameHost && !isAllowedStreamHost) {
            Log.d(TAG, "Blocked redirect away from stream host ($targetHost): $urlString")
            return true
        }

        return false
    }

    override fun shouldInterceptRequest(
        view: WebView?,
        request: WebResourceRequest?
    ): WebResourceResponse? {
        val uri = request?.url ?: return null
        val host = uri.host?.lowercase() ?: ""
        val path = uri.path?.lowercase() ?: ""

        if (isKnownAdHost(uri)) {
            Log.d(TAG, "Blocked ad resource: $uri")
            return WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
        }

        if (isKnownStreamHost(host) ||
            host.contains("video") || host.contains("stream") || host.contains("hls") || 
            host.contains("m3u8") || host.contains("segment") || host.contains("cdn") ||
            path.endsWith(".m3u8") || path.endsWith(".ts") || path.endsWith(".mp4") || 
            path.endsWith(".m4s") || path.endsWith(".vtt") || path.endsWith(".key") ||
            path.contains("/hls/") || path.contains("/stream/")) {
            return super.shouldInterceptRequest(view, request)
        }

        if (isAdUrl(uri)) {
            Log.d(TAG, "Blocked ad resource: $uri")
            return WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream(ByteArray(0)))
        }

        return super.shouldInterceptRequest(view, request)
    }

    private fun isVeloflixPage(url: String?): Boolean =
        url?.let { Uri.parse(it).host?.equals("veloflix.my.id", ignoreCase = true) } == true

    private fun isKnownAdHost(uri: Uri): Boolean {
        val host = uri.host?.lowercase() ?: return false
        if (AD_NETWORK_HOST_KEYWORDS.any { host.contains(it) }) return true
        return host.split('.').any { label ->
            label == "ad" || label == "ads" ||
                label == "adcdn" || label == "ads-cdn" ||
                label.startsWith("adserver") || label.startsWith("adservice") ||
                label.startsWith("advert") || label.startsWith("ads-")
        }
    }

    private fun isKnownStreamHost(host: String): Boolean =
        ALLOWED_STREAM_HOSTS.any { allowedHost ->
            host == allowedHost || host.endsWith(".$allowedHost")
        }

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        super.onPageStarted(view, url, favicon)
        if (!isVeloflixPage(url)) view?.evaluateJavascript(AD_BLOCK_CSS_JS, null)
        url?.let { onPageStartedCallback?.invoke(it) }
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        if (isVeloflixPage(url)) {
            view?.evaluateJavascript(VELOFLIX_PAGE_SETUP_JS, null)
        } else {
            view?.evaluateJavascript(AD_BLOCK_CSS_JS, null)
        }
        url?.let { onPageFinishedCallback?.invoke(it) }
    }

    override fun onReceivedError(
        view: WebView?,
        request: WebResourceRequest?,
        error: android.webkit.WebResourceError?
    ) {
        super.onReceivedError(view, request, error)
        if (request?.isForMainFrame == true) {
            val errorHtml = """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta name="viewport" content="width=device-width, initial-scale=1.0, user-scalable=no">
                    <style>
                        body {
                            background-color: #0F0E13;
                            color: #F8F9FA;
                            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
                            display: flex;
                            flex-direction: column;
                            align-items: center;
                            justify-content: center;
                            height: 100vh;
                            margin: 0;
                            padding: 20px;
                            box-sizing: border-box;
                            text-align: center;
                        }
                        .icon-box {
                            width: 64px;
                            height: 64px;
                            border-radius: 50%;
                            background: rgba(255, 107, 0, 0.15);
                            display: flex;
                            align-items: center;
                            justify-content: center;
                            margin-bottom: 16px;
                        }
                        .icon-box svg {
                            width: 32px;
                            height: 32px;
                            fill: #FF6B00;
                        }
                        h2 {
                            margin: 0 0 8px 0;
                            font-size: 18px;
                            font-weight: 700;
                            color: #F8F9FA;
                        }
                        p {
                            margin: 0 0 20px 0;
                            font-size: 13px;
                            color: #A0A0B2;
                            line-height: 1.4;
                            max-width: 280px;
                        }
                        .btn-retry {
                            background: linear-gradient(135deg, #FF6B00, #FFA800);
                            color: #000000;
                            font-weight: 700;
                            font-size: 13px;
                            padding: 10px 24px;
                            border-radius: 20px;
                            border: none;
                            cursor: pointer;
                            box-shadow: 0 4px 12px rgba(255, 107, 0, 0.3);
                        }
                    </style>
                </head>
                <body>
                    <div class="icon-box">
                        <svg viewBox="0 0 24 24">
                            <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z"/>
                        </svg>
                    </div>
                    <h2>Gagal Memuat Video</h2>
                    <p>Periksa koneksi internet Anda dan coba lagi, atau coba pilih Server lain di bagian atas.</p>
                    <button class="btn-retry" onclick="location.reload()">Coba Lagi</button>
                </body>
                </html>
            """.trimIndent()
            view?.loadDataWithBaseURL("https://stream-error.local", errorHtml, "text/html", "UTF-8", null)
        }
    }

    private fun isAdUrl(uri: Uri): Boolean {
        val host = uri.host?.lowercase() ?: ""
        val path = uri.path?.lowercase() ?: ""
        val query = uri.query?.lowercase() ?: ""
        val full = "$host$path?$query"

        for (keyword in AD_KEYWORDS) {
            if (full.contains(keyword)) {
                return true
            }
        }
        return false
    }
}

class AdBlockWebChromeClient(
    private val onProgressUpdate: (Int) -> Unit = {},
    private val onFullscreenToggle: (customView: View?, callback: WebChromeClient.CustomViewCallback?) -> Unit = { _, _ -> }
) : WebChromeClient() {

    private var customView: View? = null
    private var customViewCallback: CustomViewCallback? = null

    override fun onCreateWindow(
        view: WebView?,
        isDialog: Boolean,
        isUserGesture: Boolean,
        resultMsg: Message?
    ): Boolean {
        Log.d("AdBlockWebChrome", "Suppressed window.open() popup request")
        return false
    }

    override fun onJsAlert(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
        result?.cancel()
        return true
    }

    override fun onJsConfirm(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
        result?.cancel()
        return true
    }

    override fun onJsPrompt(
        view: WebView?,
        url: String?,
        message: String?,
        defaultValue: String?,
        result: JsPromptResult?
    ): Boolean {
        result?.cancel()
        return true
    }

    override fun onJsBeforeUnload(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
        result?.confirm()
        return true
    }

    override fun onProgressChanged(view: WebView?, newProgress: Int) {
        super.onProgressChanged(view, newProgress)
        if (newProgress in 10..95) {
            view?.evaluateJavascript(AdBlockWebViewClient.AD_BLOCK_CSS_JS, null)
        }
        onProgressUpdate(newProgress)
    }

    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
        customView = view
        customViewCallback = callback
        onFullscreenToggle(view, callback)
    }

    override fun onHideCustomView() {
        onFullscreenToggle(null, null)
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
    }
}

fun configureAdBlockWebView(webView: WebView, context: Context) {
    webView.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        loadWithOverviewMode = true
        useWideViewPort = true
        mediaPlaybackRequiresUserGesture = false

        javaScriptCanOpenWindowsAutomatically = false
        setSupportMultipleWindows(true)
        safeBrowsingEnabled = false

        userAgentString = "Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.6478.122 Mobile Safari/537.36"

        cacheMode = WebSettings.LOAD_DEFAULT
        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        allowFileAccess = false
        allowContentAccess = false
    }

    try {
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)
    } catch (e: Exception) {}

    webView.setLayerType(View.LAYER_TYPE_HARDWARE, null)
    webView.setBackgroundColor(0xFF000000.toInt())
}
