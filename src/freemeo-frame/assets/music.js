/* music.js — ES5, compatible with Android 4.4 KitKat (Chrome 30) */
/* FalconTechnix streaming with resilient recovery + now-playing modal. */

(function () {
    'use strict';

    var playlist = [];
    var currentIndex = 0;
    var audio = null;
    var initialized = false;
    var targetVolume = 0.7;
    var fadeTimer = null;
    var musicEnabled = true;
    var preDuckVolume = -1;
    var transitionQueued = false;
    var recoveryTimer = null;
    var watchdogTimer = null;
    var catalogRetryTimer = null;
    var lastProgressAt = 0;
    var lastObservedTime = 0;
    var errorStreak = 0;

    var nowPlayingEnabled = true;
    var nowPlayingModal = null;
    var nowPlayingTitle = null;
    var nowPlayingHideTimer = null;

    function getParam(name) {
        var search = window.location.search.substring(1);
        var pairs = search.split('&');
        for (var i = 0; i < pairs.length; i++) {
            var idx = pairs[i].indexOf('=');
            if (idx < 0) continue;
            var key = decodeURIComponent(pairs[i].substring(0, idx));
            if (key === name) {
                return decodeURIComponent(pairs[i].substring(idx + 1).replace(/\+/g, ' '));
            }
        }
        return null;
    }

    function getParams() {
        var modalParam = getParam('settings-nowPlayingModal-checkbox');
        return {
            enabled: getParam('kiosk_music') !== '0',
            volume: parseFloat(getParam('kiosk_vol') || '0.7'),
            shuffle: getParam('kiosk_shuffle') !== '0',
            nowPlayingModal: modalParam !== 'false' && modalParam !== '0'
        };
    }

    function fisherYatesShuffle(arr) {
        var copy = arr.slice();
        for (var i = copy.length - 1; i > 0; i--) {
            var j = Math.floor(Math.random() * (i + 1));
            var tmp = copy[i];
            copy[i] = copy[j];
            copy[j] = tmp;
        }
        return copy;
    }

    function isMusicApiAvailable() {
        try {
            return !!(window.Android
                && typeof window.Android.getMusicApiCatalog === 'function'
                && typeof window.Android.getMusicApiStreamUrl === 'function');
        } catch (_e) {
            return false;
        }
    }

    function clearRecoveryTimer() {
        if (recoveryTimer) {
            clearTimeout(recoveryTimer);
            recoveryTimer = null;
        }
    }

    function clearCatalogRetryTimer() {
        if (catalogRetryTimer) {
            clearTimeout(catalogRetryTimer);
            catalogRetryTimer = null;
        }
    }

    function hideNowPlayingModal() {
        if (!nowPlayingModal) return;
        nowPlayingModal.className = nowPlayingModal.className.replace(' show', '');
    }

    function ensureNowPlayingModal() {
        if (nowPlayingModal && nowPlayingTitle) return true;
        if (!document.body && !document.documentElement) return false;

        if (!document.getElementById('ot8-now-playing-style')) {
            var style = document.createElement('style');
            style.id = 'ot8-now-playing-style';
            style.type = 'text/css';
            style.textContent = ''
                + '#ot8-now-playing{'
                + 'position:fixed;left:50%;bottom:7%;min-width:300px;max-width:84vw;'
                + 'padding:12px 18px;border-radius:16px;'
                + 'background:linear-gradient(130deg,rgba(12,20,33,.96),rgba(33,56,86,.96));'
                + 'border:1px solid rgba(137,196,255,.52);'
                + 'box-shadow:0 16px 42px rgba(0,0,0,.45);'
                + 'transform:translate(-50%,24px);opacity:0;'
                + '-webkit-transition:opacity .34s ease,-webkit-transform .34s ease;'
                + 'transition:opacity .34s ease,transform .34s ease;'
                + 'z-index:2147483600;pointer-events:none;'
                + 'font-family:"Trebuchet MS","Segoe UI",sans-serif;color:#eef6ff;'
                + '}'
                + '#ot8-now-playing.show{opacity:1;transform:translate(-50%,0);}'
                + '#ot8-now-playing .np-label{'
                + 'font-size:10px;letter-spacing:1.8px;text-transform:uppercase;'
                + 'color:#89cbff;opacity:.95;margin-bottom:3px;'
                + '}'
                + '#ot8-now-playing .np-title{'
                + 'font-size:17px;line-height:1.3;font-weight:600;'
                + 'white-space:nowrap;overflow:hidden;text-overflow:ellipsis;'
                + '}';
            (document.head || document.documentElement).appendChild(style);
        }

        nowPlayingModal = document.createElement('div');
        nowPlayingModal.id = 'ot8-now-playing';
        nowPlayingModal.innerHTML = '<div class="np-label">Now Playing</div><div class="np-title"></div>';
        nowPlayingTitle = nowPlayingModal.getElementsByClassName('np-title')[0];
        (document.body || document.documentElement).appendChild(nowPlayingModal);
        return true;
    }

    function showNowPlayingModal(text) {
        if (!nowPlayingEnabled || !text) return;
        if (!ensureNowPlayingModal()) return;
        nowPlayingTitle.textContent = text;
        if (nowPlayingHideTimer) {
            clearTimeout(nowPlayingHideTimer);
            nowPlayingHideTimer = null;
        }
        if (nowPlayingModal.className.indexOf('show') < 0) {
            nowPlayingModal.className += ' show';
        }
        nowPlayingHideTimer = setTimeout(function () {
            hideNowPlayingModal();
            nowPlayingHideTimer = null;
        }, 10000);
    }

    function setNowPlayingModalEnabled(enabled) {
        nowPlayingEnabled = !!enabled;
        if (!nowPlayingEnabled) {
            if (nowPlayingHideTimer) {
                clearTimeout(nowPlayingHideTimer);
                nowPlayingHideTimer = null;
            }
            hideNowPlayingModal();
            return;
        }
        ensureNowPlayingModal();
    }

    function updateCurrentTrackLabel(text) {
        var label = text || '';
        if (window._settingsUpdateTrack) {
            window._settingsUpdateTrack(label);
        }
        if (label && label.indexOf('FalconTechnix') !== 0) {
            showNowPlayingModal(label);
        }
        try {
            var evt;
            if (typeof window.CustomEvent === 'function') {
                evt = new CustomEvent('ot8-music-track-changed', { detail: { title: label } });
            } else {
                evt = document.createEvent('Event');
                evt.initEvent('ot8-music-track-changed', true, true);
                evt.title = label;
            }
            window.dispatchEvent(evt);
        } catch (_e) {}
    }

    function scheduleCatalogRetry() {
        if (!musicEnabled || catalogRetryTimer) return;
        catalogRetryTimer = setTimeout(function () {
            catalogRetryTimer = null;
            if (!musicEnabled || !audio) return;
            initFromApi(getParams());
        }, 8000);
    }

    function scheduleRecovery(reason, delayMs) {
        if (!musicEnabled || recoveryTimer) return;
        errorStreak += 1;
        var delay = delayMs;
        if (!delay) {
            delay = Math.min(12000, 1000 * Math.pow(2, Math.min(errorStreak, 4)));
        }
        console.warn('[music] Recovery scheduled (' + reason + ') in ' + delay + 'ms');
        recoveryTimer = setTimeout(function () {
            recoveryTimer = null;
            if (!musicEnabled) return;
            nextTrack(true);
        }, delay);
    }

    function startWatchdog() {
        if (watchdogTimer) return;
        watchdogTimer = setInterval(function () {
            if (!musicEnabled || !audio) return;
            if (audio.paused || audio.ended) return;
            var now = Date.now();
            var ct = audio.currentTime || 0;
            if (ct > lastObservedTime + 0.01) {
                lastObservedTime = ct;
                lastProgressAt = now;
                return;
            }
            if (now - lastProgressAt > 15000) {
                scheduleRecovery('watchdog stalled stream', 600);
            }
        }, 6000);
    }

    function stopWatchdog() {
        if (!watchdogTimer) return;
        clearInterval(watchdogTimer);
        watchdogTimer = null;
    }

    function initFromApi(params) {
        console.log('[music] Using FalconTechnix source');
        clearCatalogRetryTimer();

        try {
            var catalogJson = window.Android.getMusicApiCatalog();
            var songs = JSON.parse(catalogJson);
            if (!songs || songs.length === 0) {
                console.warn('[music] FalconTechnix catalog empty');
                updateCurrentTrackLabel('FalconTechnix catalog unavailable');
                scheduleCatalogRetry();
                return;
            }

            var tracks = [];
            for (var i = 0; i < songs.length; i++) {
                var song = songs[i];
                tracks.push({
                    id: song.id,
                    artist: song.artist || '',
                    title: song.title || ('Track ' + (i + 1))
                });
            }

            if (params.shuffle) {
                tracks = fisherYatesShuffle(tracks);
            }

            playlist = tracks;
            errorStreak = 0;
            console.log('[music] Catalog loaded: ' + tracks.length + ' tracks');
            playTrack(0);
        } catch (e) {
            console.warn('[music] FalconTechnix init failed: ' + e.message);
            updateCurrentTrackLabel('FalconTechnix unavailable');
            scheduleCatalogRetry();
        }
    }

    function resolveApiTrackUrl(track) {
        if (!track || !track.id) return '';
        try {
            var result = window.Android.getMusicApiStreamUrl(track.id) || '';
            var parts = result.split('|');
            track._streamUrl = parts[0] || '';
            return track._streamUrl;
        } catch (e) {
            console.warn('[music] Failed to resolve track URL: ' + e.message);
            return '';
        }
    }

    function fadeOut(audioEl, duration, callback) {
        if (!audioEl) {
            if (callback) callback();
            return;
        }
        if (fadeTimer) clearInterval(fadeTimer);
        var start = audioEl.volume;
        var steps = 20;
        var stepTime = Math.max(16, Math.floor(duration / steps));
        var stepVol = start / steps;
        var count = 0;
        fadeTimer = setInterval(function () {
            count++;
            audioEl.volume = Math.max(0, start - stepVol * count);
            if (count >= steps) {
                clearInterval(fadeTimer);
                fadeTimer = null;
                audioEl.volume = 0;
                if (callback) callback();
            }
        }, stepTime);
    }

    function fadeIn(audioEl, duration) {
        if (!audioEl) return;
        if (fadeTimer) clearInterval(fadeTimer);
        audioEl.volume = 0;
        var steps = 20;
        var stepTime = Math.max(16, Math.floor(duration / steps));
        var stepVol = targetVolume / steps;
        var count = 0;
        fadeTimer = setInterval(function () {
            count++;
            audioEl.volume = Math.min(targetVolume, stepVol * count);
            if (count >= steps) {
                clearInterval(fadeTimer);
                fadeTimer = null;
                audioEl.volume = targetVolume;
            }
        }, stepTime);
    }

    function playTrack(index) {
        if (!audio || playlist.length === 0 || !musicEnabled) return;
        // Hard night mode check — block ALL playback during quiet hours
        if (window.Android && window.Android.isNightModeActive && window.Android.isNightModeActive()) {
            if (audio) audio.pause();
            return;
        }

        if (index < 0) index = 0;
        currentIndex = index % playlist.length;
        var track = playlist[currentIndex];
        var streamUrl = resolveApiTrackUrl(track);

        if (!streamUrl) {
            console.warn('[music] Missing stream URL for track ' + (track ? track.id : '?'));
            scheduleRecovery('missing stream URL');
            return;
        }

        clearRecoveryTimer();
        transitionQueued = false;
        audio.src = streamUrl;
        audio.load();

        var title = track.artist ? (track.artist + ' - ' + track.title) : track.title;
        updateCurrentTrackLabel(title);

        try {
            var maybePromise = audio.play();
            if (maybePromise && typeof maybePromise.then === 'function') {
                maybePromise.then(function () {
                    errorStreak = 0;
                }).catch(function (err) {
                    console.warn('[music] play() rejected: ' + (err && err.message ? err.message : err));
                    scheduleRecovery('play rejected');
                });
            }
        } catch (_e) {
            scheduleRecovery('play exception');
            return;
        }

        lastProgressAt = Date.now();
        lastObservedTime = 0;
        fadeIn(audio, 1300);
    }

    function nextTrack(forceImmediate) {
        if (playlist.length === 0 || !musicEnabled) return;
        var nextIndex = (currentIndex + 1) % playlist.length;
        if (!forceImmediate && audio && audio.duration && !isNaN(audio.duration) && !audio.paused) {
            fadeOut(audio, 1100, function () {
                playTrack(nextIndex);
            });
            return;
        }
        playTrack(nextIndex);
    }

    function ensureAudio(params) {
        targetVolume = Math.max(0, Math.min(1, params.volume));
        if (audio) return;

        audio = new Audio();
        audio.preload = 'auto';
        audio.volume = targetVolume;

        audio.addEventListener('timeupdate', function () {
            var now = Date.now();
            var ct = audio.currentTime || 0;
            if (ct > lastObservedTime + 0.01) {
                lastObservedTime = ct;
                lastProgressAt = now;
            }
            if (!transitionQueued && audio.duration && !isNaN(audio.duration)
                && audio.currentTime > 0 && audio.duration - audio.currentTime < 2.4) {
                transitionQueued = true;
                nextTrack(false);
            }
        });

        audio.addEventListener('playing', function () {
            transitionQueued = false;
            errorStreak = 0;
            clearRecoveryTimer();
            lastProgressAt = Date.now();
            lastObservedTime = audio.currentTime || 0;
        });

        audio.addEventListener('ended', function () {
            if (!transitionQueued) nextTrack(true);
            transitionQueued = false;
        });

        audio.addEventListener('stalled', function () {
            scheduleRecovery('stalled');
        });

        audio.addEventListener('error', function () {
            transitionQueued = false;
            scheduleRecovery('audio error');
        });

        audio.addEventListener('abort', function () {
            scheduleRecovery('audio abort', 1200);
        });

        startWatchdog();
    }

    function initMusic() {
        if (initialized) return;
        initialized = true;

        var params = getParams();
        musicEnabled = !!params.enabled;
        setNowPlayingModalEnabled(params.nowPlayingModal);
        if (!musicEnabled) return;

        if (!isMusicApiAvailable()) {
            console.warn('[music] FalconTechnix bridge unavailable');
            updateCurrentTrackLabel('FalconTechnix bridge unavailable');
            return;
        }

        ensureAudio(params);
        initFromApi(params);
    }

    window.musicSetVolume = function (vol) {
        targetVolume = Math.max(0, Math.min(1, vol));
        if (audio && !fadeTimer) {
            audio.volume = targetVolume;
        }
    };

    window.musicDuck = function () {
        if (audio) {
            preDuckVolume = audio.volume;
            audio.volume = Math.max(0, preDuckVolume * 0.2);
        }
    };

    window.musicUnduck = function () {
        if (audio && preDuckVolume >= 0) {
            audio.volume = preDuckVolume;
            preDuckVolume = -1;
        }
    };

    window.musicSetNowPlayingModalEnabled = function (enabled) {
        setNowPlayingModalEnabled(!!enabled);
    };

    window.musicGetNowPlayingModalEnabled = function () {
        return !!nowPlayingEnabled;
    };

    window.musicSetEnabled = function (enabled) {
        // Respect night mode — force disable if active
        if (enabled && window.Android && window.Android.isNightModeActive && window.Android.isNightModeActive()) {
            enabled = false;
        }
        var params = getParams();
        musicEnabled = !!enabled;
        if (!musicEnabled) {
            clearRecoveryTimer();
            clearCatalogRetryTimer();
            stopWatchdog();
            if (audio) audio.pause();
            hideNowPlayingModal();
            return;
        }

        if (!isMusicApiAvailable()) return;
        // Block during quiet hours
        if (window.Android && window.Android.isNightModeActive && window.Android.isNightModeActive()) return;
        ensureAudio(params);
        startWatchdog();
        if (playlist.length === 0) {
            initFromApi(params);
            return;
        }
        try {
            var maybePromise = audio.play();
            if (maybePromise && typeof maybePromise.catch === 'function') {
                maybePromise.catch(function () {
                    scheduleRecovery('resume failed');
                });
            }
        } catch (_e) {
            scheduleRecovery('resume exception');
        }
    };

    window.musicGetCurrentTitle = function () {
        var track = playlist[currentIndex];
        if (!track) return '';
        return track.artist ? (track.artist + ' - ' + track.title) : track.title;
    };

    window.musicForceNextTrack = function () {
        nextTrack(true);
    };

    window.initMusic = initMusic;
})();
