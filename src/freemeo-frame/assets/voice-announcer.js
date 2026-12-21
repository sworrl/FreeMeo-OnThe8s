/* voice-announcer.js - ES5, Android 6 / Bromite 95 compatible
 * Restores full 90s TWC On-the-8s screen-by-screen Allen Jackson narration.
 * Observes WeatherStar display transitions (.weather-display.show) and inner
 * page swaps (Extended Forecast & Local Forecast), then forwards canonical
 * TWC text strings to window.Android.speak(...) / Rust VoiceEngine.
 */
(function () {
    'use strict';
    if (window.__ot8VoiceAnnouncerReady) return;
    window.__ot8VoiceAnnouncerReady = true;

    var spokenSet = {};
    var cyclePaused = false;
    var lastExtSig = '';
    var lastLfSig = '';
    var lastSpokenPhrase = '';
    var lastActiveId = '';
    var pendingTimers = {};
    var attached = false;
    var watchTimer = null;

    function txt(el, sel) {
        if (!el) return '';
        var node = sel ? el.querySelector(sel) : el;
        return node && node.textContent ? node.textContent.replace(/\s+/g, ' ').trim() : '';
    }

    function cleanCity(raw) {
        var s = String(raw || '').trim();
        if (!s) return '';
        s = s.split(',')[0].trim();
        s = s.replace(/\s+(international|municipal|regional|county|memorial|airport|airfield|afb|sunport|intl|metro|downtown)\b.*$/i, '').trim();
        return s;
    }

    function getCity() {
        var el = document.querySelector('#current-weather-html .location');
        var domCity = cleanCity(txt(el));
        if (domCity) return domCity;
        var nw = window.__nativeWeather || null;
        if (nw && nw.city) return cleanCity(nw.city);
        return '';
    }

    function isLoadingVisible() {
        var ld = document.getElementById('loading');
        if (!ld) return false;
        if (ld.style && ld.style.display === 'none') return false;
        if (ld.className && ld.className.indexOf('hidden') >= 0) return false;
        return true;
    }

    function ot8Speak(text) {
        if (cyclePaused) return;
        var clean = String(text || '').replace(/\s+/g, ' ').trim();
        if (!clean) return;
        if (window.Android && typeof window.Android.speak === 'function') {
            window.Android.speak(clean);
        }
    }

    function buildCurrentWeather(el) {
        var tRaw = txt(el, '.temp');
        var tMatch = tRaw.match(/-?\d+/);
        var temp = tMatch ? tMatch[0] : '';
        var cond = txt(el, '.condition');
        var city = getCity();
        if (!temp && window.__nativeWeather && window.__nativeWeather.temp) {
            temp = String(Math.round(parseFloat(window.__nativeWeather.temp)));
        }
        if (!cond && window.__nativeWeather && window.__nativeWeather.condition) {
            cond = String(window.__nativeWeather.condition);
        }
        if (temp && cond && city) {
            return 'Currently ' + temp + ' degrees and ' + cond + ' in ' + city;
        }
        if (city) {
            return 'Current Conditions in ' + city;
        }
        return 'Current Conditions';
    }

    function buildLatestObs(el) {
        var rows = el.querySelectorAll('.observation-row:not(.template)');
        var count = 0;
        var sumTemp = 0;
        var tempCount = 0;
        var firstCity = '';
        for (var i = 0; i < rows.length; i++) {
            var loc = cleanCity(txt(rows[i], '.location'));
            if (!loc) continue;
            count += 1;
            if (!firstCity) firstCity = loc;
            var tm = txt(rows[i], '.temp').match(/-?\d+/);
            if (tm) {
                sumTemp += parseInt(tm[0], 10);
                tempCount += 1;
            }
        }
        if (count === 0) return '';
        var out = 'Latest observations. ' + count + ' stations reporting';
        if (firstCity) out += ', including ' + firstCity;
        if (tempCount > 0) {
            out += ', with an average temperature of ' + Math.round(sumTemp / tempCount);
        }
        return out + ' for the surrounding area';
    }

    function buildLocalForecast(el, isCont) {
        var items = el.querySelectorAll('.forecast:not(.template) .text');
        var parts = [];
        for (var i = 0; i < items.length; i++) {
            var t = txt(items[i]);
            if (t) parts.push(t);
        }
        if (parts.length === 0) return '';
        var combined = parts.join(' ');
        // Keep up to 3 sentences (<= 320 chars) for crisp TWC cadence (strict ES5)
        var sents = combined.match(/[^.!?]+[.!?]*/g) || [combined];
        var clipped = '';
        for (var j = 0; j < sents.length && j < 3; j++) {
            var seg = sents[j].replace(/^\s+|\s+$/g, '');
            if (!seg) continue;
            if (clipped.length + seg.length > 320 && clipped.length > 0) break;
            clipped = clipped ? (clipped + ' ' + seg) : seg;
        }
        if (!clipped) clipped = combined.substring(0, 320);
        return (isCont ? 'Local forecast. ' : 'Local forecast. ') + clipped;
    }

    function buildExtended(el) {
        var cards = el.querySelectorAll('.day-container .day:not(.template)');
        var parts = [];
        for (var i = 0; i < cards.length; i++) {
            var c = cards[i];
            if (c.style && c.style.display === 'none') continue;
            var day = txt(c, '.date');
            var cond = txt(c, '.condition');
            var hi = txt(c, '.value-hi').match(/-?\d+/);
            var lo = txt(c, '.value-lo').match(/-?\d+/);
            if (!day || (!hi && !lo)) continue;
            var dayName = day.split(/\s+/)[0];
            var mapDay = {
                'MON': 'Monday', 'TUE': 'Tuesday', 'WED': 'Wednesday',
                'THU': 'Thursday', 'FRI': 'Friday', 'SAT': 'Saturday',
                'SUN': 'Sunday', 'TODAY': 'Today', 'TONIGHT': 'Tonight',
                'TOMORROW': 'Tomorrow'
            };
            var fullDay = mapDay[dayName.toUpperCase()] || dayName;
            var seg = fullDay + (cond ? (', ' + cond) : '');
            if (hi) seg += ', high ' + hi[0];
            if (lo) seg += ', low ' + lo[0];
            parts.push(seg);
        }
        return parts;
    }

    function buildAlmanac(el) {
        var rise = txt(el, '.rise-1');
        var set = txt(el, '.set-1');
        var nw = window.__nativeWeather || null;
        if (!rise && nw && nw.sunrise) rise = String(nw.sunrise);
        if (!set && nw && nw.sunset) set = String(nw.sunset);
        if (rise && set) {
            return 'The almanac. Sunrise at ' + rise + ', sunset at ' + set;
        }
        return 'The almanac';
    }

    function buildHazards(el) {
        var h = txt(el, '.hazard:not(.template) .hazard-text');
        if (!h) return '';
        var first = h.split('.')[0].trim();
        return first ? ('Weather alert. ' + first) : 'Weather alert';
    }

    var builtInCards = {
        'current-weather-html': function (el) { return buildCurrentWeather(el); },
        'latest-observations-html': function (el) { return buildLatestObs(el); },
        'local-forecast-html': function (el) { return buildLocalForecast(el, false); },
        'hourly-html': function () { return 'Your hourly forecast'; },
        'hourly-graph-html': function () { return 'Hourly temperature graph'; },
        'extended-forecast-html': function (el) {
            var segs = buildExtended(el);
            if (!segs.length) return '';
            var sig = segs.join('|');
            var prefix = (lastExtSig && sig !== lastExtSig) ? 'And continuing. ' : 'Extended forecast. ';
            lastExtSig = sig;
            return prefix + segs.join('. ');
        },
        'regional-forecast-html': function () { return 'Regional observations'; },
        'travel-html': function () { return 'The travel forecast'; },
        'almanac-html': function (el) { return buildAlmanac(el); },
        'spc-outlook-html': function () { return 'Storm prediction center outlook'; },
        'radar-html': function () {
            var city = getCity();
            return city ? ('Your local doppler radar for ' + city) : 'Local doppler radar';
        },
        'hazards-html': function (el) { return buildHazards(el); }
    };

    function buildForDisplay(id, el) {
        if (builtInCards[id]) {
            return builtInCards[id](el);
        }
        if (window.displaysTtsCards && window.displaysTtsCards[id] && typeof window.displaysTtsCards[id].build === 'function') {
            return window.displaysTtsCards[id].build(el);
        }
        return '';
    }

    function scheduleDisplaySpeech(id, el, attempt, dedupeKey) {
        if (cyclePaused || !el) return;
        if (el.className.indexOf('show') < 0) return;
        var key = dedupeKey || id;
        if (spokenSet[key]) return;
        if (pendingTimers[key]) {
            clearTimeout(pendingTimers[key]);
            pendingTimers[key] = null;
        }
        var delay = attempt === 0 ? 220 : 350;
        pendingTimers[key] = setTimeout(function () {
            pendingTimers[key] = null;
            if (cyclePaused || el.className.indexOf('show') < 0 || spokenSet[key]) return;
            if (isLoadingVisible()) {
                if (attempt < 5) scheduleDisplaySpeech(id, el, attempt + 1, key);
                return;
            }
            var phrase = buildForDisplay(id, el);
            if (!phrase) {
                if (attempt < 3) scheduleDisplaySpeech(id, el, attempt + 1, key);
                return;
            }
            if (phrase === lastSpokenPhrase) {
                spokenSet[key] = true;
                return;
            }
            spokenSet[key] = true;
            lastSpokenPhrase = phrase;
            if (id === 'local-forecast-html') {
                lastLfSig = phrase;
            }
            ot8Speak(phrase);
        }, delay);
    }

    function isShown(el) {
        return !!(el && el.className && typeof el.className === 'string' && (' ' + el.className + ' ').indexOf(' show ') >= 0);
    }

    function clearPendingTimers() {
        for (var k in pendingTimers) {
            if (Object.prototype.hasOwnProperty.call(pendingTimers, k) && pendingTimers[k]) {
                clearTimeout(pendingTimers[k]);
                pendingTimers[k] = null;
            }
        }
    }

    function attachObservers() {
        if (attached) return;
        var container = document.getElementById('container');
        if (!container || typeof MutationObserver === 'undefined') return;
        attached = true;

        var displays = container.querySelectorAll('.weather-display');
        for (var i = 0; i < displays.length; i++) {
            (function (el) {
                var id = el.id;
                if (!id || id === 'progress-html' || id === 'webcam-html') return;
                var obs = new MutationObserver(function () {
                    if (isShown(el)) {
                        scheduleDisplaySpeech(id, el, 0, id);
                    }
                });
                obs.observe(el, { attributes: true, attributeFilter: ['class'] });

                if (id === 'extended-forecast-html') {
                    var pageObs = new MutationObserver(function () {
                        if (!isShown(el)) return;
                        var segs = buildExtended(el);
                        if (!segs.length) return;
                        var sig = segs.join('|');
                        if (lastExtSig && sig !== lastExtSig) {
                            scheduleDisplaySpeech(id, el, 0, id + ':p:' + sig.substring(0, 24));
                        }
                    });
                    pageObs.observe(el, { childList: true, subtree: true });
                } else if (id === 'local-forecast-html') {
                    var lfObs = new MutationObserver(function () {
                        if (!isShown(el)) return;
                        var phrase = buildLocalForecast(el, true);
                        if (phrase && lastLfSig && phrase !== lastLfSig) {
                            scheduleDisplaySpeech(id, el, 0, id + ':p:' + phrase.substring(0, 48));
                        }
                    });
                    lfObs.observe(el, { childList: true, subtree: true });
                }

                if (isShown(el)) {
                    scheduleDisplaySpeech(id, el, 0, id);
                }
            })(displays[i]);
        }

        // Backup 400ms active-screen poller so zero screen changes are ever missed.
        if (!watchTimer) {
            watchTimer = setInterval(function () {
                if (cyclePaused) return;
                var list = container.querySelectorAll('.weather-display');
                for (var j = 0; j < list.length; j++) {
                    var d = list[j];
                    if (isShown(d) && d.id && d.id !== 'progress-html' && d.id !== 'webcam-html') {
                        if (d.id !== lastActiveId) {
                            lastActiveId = d.id;
                            scheduleDisplaySpeech(d.id, d, 0, d.id);
                        }
                        break;
                    }
                }
            }, 400);
        }
    }

    window._ot8Speak = ot8Speak;
    window._ot8ResetVoiceCycle = function () {
        spokenSet = {};
        lastExtSig = '';
        lastLfSig = '';
        lastSpokenPhrase = '';
        lastActiveId = '';
        cyclePaused = false;
        clearPendingTimers();
        if (!attached) attachObservers();
    };
    window._ot8PauseVoiceCycle = function () {
        cyclePaused = true;
        clearPendingTimers();
    };

    if (document.readyState === 'complete' || document.readyState === 'interactive') {
        setTimeout(attachObservers, 250);
    } else {
        window.addEventListener('DOMContentLoaded', function () {
            setTimeout(attachObservers, 250);
        });
    }
})();
