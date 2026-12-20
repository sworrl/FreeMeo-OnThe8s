/* settings.js — ES5, compatible with Android 4.4 KitKat (Chrome 30) */
/* FrameWeather settings — AOSP/Material Design inspired */

(function () {
    'use strict';

    // ── CSS — Material/AOSP inspired ──────────────────────────────────────────

    var CSS = ''
        // Backdrop
        + '#kiosk-backdrop{'
        + 'display:none;position:fixed;top:0;left:0;right:0;bottom:0;'
        + 'background:rgba(0,0,0,0.6);z-index:99999;'
        + '-webkit-box-align:center;-webkit-align-items:center;align-items:center;'
        + '-webkit-box-pack:center;-webkit-justify-content:center;justify-content:center;'
        + '}'
        + '#kiosk-backdrop.open{display:-webkit-box!important;display:-webkit-flex!important;display:flex!important;}'

        // Modal panel — Material Design card, fills most of the screen
        + '#kiosk-modal{'
        + 'background:#212121;border-radius:12px;'
        + 'padding:0;width:96vw;max-width:none;height:92vh;max-height:92vh;'
        + 'overflow-y:auto;color:#e0e0e0;font-family:"Roboto","Helvetica Neue",Helvetica,Arial,sans-serif;'
        + '-webkit-box-sizing:border-box;box-sizing:border-box;'
        + 'font-size:14px;'
        + '-webkit-box-shadow:0 8px 32px rgba(0,0,0,0.6);box-shadow:0 8px 32px rgba(0,0,0,0.6);'
        + '}'
        + '#kiosk-modal::-webkit-scrollbar{width:4px;}'
        + '#kiosk-modal::-webkit-scrollbar-track{background:transparent;}'
        + '#kiosk-modal::-webkit-scrollbar-thumb{background:#424242;border-radius:2px;}'

        // Header bar
        + '.k-appbar{'
        + 'background:#1a1a1a;padding:16px 20px;border-radius:16px 16px 0 0;'
        + 'display:-webkit-box;display:-webkit-flex;display:flex;'
        + '-webkit-box-align:center;-webkit-align-items:center;align-items:center;'
        + '-webkit-box-pack:justify;-webkit-justify-content:space-between;justify-content:space-between;'
        + 'position:-webkit-sticky;position:sticky;top:0;z-index:1;'
        + '}'
        + '.k-appbar h2{margin:0;font-size:18px;color:#fff;font-weight:400;}'
        + '.k-mode-toggle{display:-webkit-box;display:-webkit-flex;display:flex;'
        + 'background:#2a2a2a;border-radius:20px;overflow:hidden;}'
        + '.k-mode-btn{padding:6px 16px;font-size:12px;border:none;cursor:pointer;'
        + 'background:transparent;color:#888;font-family:inherit;border-radius:20px;'
        + '-webkit-transition:all 0.2s;transition:all 0.2s;}'
        + '.k-mode-btn.active{background:#448aff;color:#fff;}'

        // Content area — generous padding, fill space
        + '.k-content{padding:12px 24px 24px;}'

        // Quick controls (volume/brightness) — always at top
        + '.k-quick{padding:0 0 8px;}'
        + '.k-slider-row{display:-webkit-box;display:-webkit-flex;display:flex;'
        + '-webkit-box-align:center;-webkit-align-items:center;align-items:center;'
        + 'padding:10px 0;}'
        + '.k-slider-icon{width:24px;height:24px;margin-right:12px;opacity:0.7;'
        + 'display:-webkit-box;display:-webkit-flex;display:flex;'
        + '-webkit-box-align:center;-webkit-align-items:center;align-items:center;'
        + '-webkit-box-pack:center;-webkit-justify-content:center;justify-content:center;'
        + 'font-size:18px;color:#aaa;}'
        + '.k-slider-row input[type=range]{-webkit-box-flex:1;-webkit-flex:1;flex:1;margin:0 12px;'
        + '-webkit-appearance:none;height:3px;background:#555;border-radius:2px;outline:none;}'
        + '.k-slider-row input[type=range]::-webkit-slider-thumb{-webkit-appearance:none;'
        + 'width:20px;height:20px;background:#448aff;border-radius:50%;cursor:pointer;'
        + '-webkit-box-shadow:0 1px 3px rgba(0,0,0,0.4);box-shadow:0 1px 3px rgba(0,0,0,0.4);}'
        + '.k-slider-val{min-width:36px;text-align:right;font-size:13px;color:#bbb;}'

        // Section dividers
        + '.k-divider{height:1px;background:#333;margin:4px 0;}'
        + '.k-section{padding:10px 0;}'
        + '.k-section-title{font-size:11px;color:#448aff;text-transform:uppercase;'
        + 'letter-spacing:1.2px;font-weight:500;padding:8px 0 4px;}'

        // List items — Android settings style
        + '.k-item{display:-webkit-box;display:-webkit-flex;display:flex;'
        + '-webkit-box-align:center;-webkit-align-items:center;align-items:center;'
        + 'padding:14px 0;min-height:28px;}'
        + '.k-item-text{-webkit-box-flex:1;-webkit-flex:1;flex:1;}'
        + '.k-item-title{font-size:14px;color:#e0e0e0;}'
        + '.k-item-sub{font-size:12px;color:#888;margin-top:2px;}'

        // Android-style toggle switch
        + '.k-switch{position:relative;width:36px;height:20px;'
        + '-webkit-flex-shrink:0;flex-shrink:0;}'
        + '.k-switch input{opacity:0;width:0;height:0;position:absolute;}'
        + '.k-switch-track{position:absolute;top:0;left:0;right:0;bottom:0;'
        + 'background:#555;border-radius:10px;-webkit-transition:background 0.2s;transition:background 0.2s;cursor:pointer;}'
        + '.k-switch input:checked+.k-switch-track{background:#448aff;}'
        + '.k-switch-thumb{position:absolute;width:16px;height:16px;background:#e0e0e0;'
        + 'border-radius:50%;top:2px;left:2px;'
        + '-webkit-transition:left 0.2s,-webkit-transform 0.2s;transition:left 0.2s,transform 0.2s;'
        + '-webkit-box-shadow:0 1px 2px rgba(0,0,0,0.3);box-shadow:0 1px 2px rgba(0,0,0,0.3);'
        + 'pointer-events:none;}'
        + '.k-switch input:checked~.k-switch-thumb{left:18px;background:#fff;}'

        // Inputs
        + '.k-input{background:#2a2a2a;border:none;border-bottom:1px solid #444;'
        + 'color:#e0e0e0;padding:8px 0;font-size:14px;font-family:inherit;'
        + 'width:100%;-webkit-box-sizing:border-box;box-sizing:border-box;outline:none;'
        + '-webkit-transition:border-color 0.2s;transition:border-color 0.2s;margin-top:4px;}'
        + '.k-input:focus{border-bottom-color:#448aff;}'
        + '.k-input-row{padding:8px 0;}'
        + '.k-input-label{font-size:12px;color:#888;}'
        + 'select.k-select{background:#2a2a2a;border:none;border-bottom:1px solid #444;'
        + 'color:#e0e0e0;padding:8px 0;font-size:14px;font-family:inherit;outline:none;'
        + '-webkit-appearance:none;width:auto;}'

        // Radio pills
        + '.k-radio-group{display:-webkit-box;display:-webkit-flex;display:flex;margin:4px 0;}'
        + '.k-pill{padding:6px 16px;font-size:12px;border:1px solid #444;cursor:pointer;'
        + 'background:transparent;color:#aaa;font-family:inherit;'
        + '-webkit-transition:all 0.2s;transition:all 0.2s;}'
        + '.k-pill:first-child{border-radius:20px 0 0 20px;}'
        + '.k-pill:last-child{border-radius:0 20px 20px 0;}'
        + '.k-pill.active{background:#448aff;color:#fff;border-color:#448aff;}'

        // Displays grid
        + '.k-chip-grid{display:-webkit-box;display:-webkit-flex;display:flex;'
        + '-webkit-flex-wrap:wrap;flex-wrap:wrap;margin:4px -4px;}'
        + '.k-chip{margin:4px;padding:6px 12px;font-size:12px;border-radius:16px;'
        + 'border:1px solid #444;cursor:pointer;color:#aaa;background:transparent;'
        + '-webkit-transition:all 0.2s;transition:all 0.2s;}'
        + '.k-chip.on{background:#448aff;color:#fff;border-color:#448aff;}'

        // Track info
        + '#kiosk-track{font-size:11px;color:#666;font-style:italic;padding:4px 0 0;min-height:1em;}'

        // Status dot
        + '.k-status-dot{display:inline-block;width:8px;height:8px;border-radius:50%;margin-right:6px;vertical-align:middle;}'

        // Buttons
        + '.k-btn-text{font-size:13px;padding:8px 16px;background:transparent;'
        + 'border:none;color:#448aff;cursor:pointer;font-family:inherit;font-weight:500;'
        + 'text-transform:uppercase;letter-spacing:0.5px;border-radius:4px;}'
        + '.k-btn-text:active{background:rgba(68,138,255,0.12);}'
        + '#kiosk-apply{background:#448aff;color:#fff;border:none;border-radius:24px;'
        + 'padding:14px 24px;font-size:14px;cursor:pointer;width:100%;margin-top:8px;'
        + 'font-family:inherit;font-weight:500;letter-spacing:0.5px;text-transform:uppercase;'
        + '-webkit-transition:background 0.2s;transition:background 0.2s;}'
        + '#kiosk-apply:active{background:#2979ff;}'
        + '#kiosk-exit:active{background:#b71c1c;}'

        // About
        + '.k-about{font-size:11px;color:#555;text-align:center;padding:12px 0 0;}'
        + '.k-about a{color:#448aff;text-decoration:none;}'

        // Content — two column layout for landscape
        + '.k-columns{display:-webkit-box;display:-webkit-flex;display:flex;'
        + '-webkit-flex-wrap:wrap;flex-wrap:wrap;}'
        + '.k-col{-webkit-box-flex:1;-webkit-flex:1 1 280px;flex:1 1 280px;'
        + 'padding:0 8px;-webkit-box-sizing:border-box;box-sizing:border-box;}'
        // Enhanced sections
        + '.k-enhanced{display:none;}'
        + '.k-enhanced.show{display:block;}'
        ;

    // ── Build switch HTML helper ──────────────────────────────────────────────

    function switchHtml(id) {
        return '<label class="k-switch"><input type="checkbox" id="' + id + '" tabindex="0">'
            + '<div class="k-switch-track"></div><div class="k-switch-thumb"></div></label>';
    }

    function getAppVersionLabel() {
        var version = '0.0.0';
        try {
            if (window.Android && window.Android.getAppVersion) {
                var nativeVersion = window.Android.getAppVersion();
                if (nativeVersion && String(nativeVersion).trim()) {
                    version = String(nativeVersion).trim();
                }
            }
        } catch (_e) {}
        return 'v' + version;
    }

    // ── HTML ──────────────────────────────────────────────────────────────────

    var HTML = '<div id="kiosk-backdrop">'
        + '<div id="kiosk-modal" role="dialog" tabindex="-1">'

        // App bar
        + '<div class="k-appbar">'
        + '<h2>On the 8\'s</h2>'
        + '<div class="k-mode-toggle">'
        + '<button class="k-mode-btn active" id="k-mode-std" tabindex="0">Standard</button>'
        + '<button class="k-mode-btn" id="k-mode-enh" tabindex="0">Enhanced</button>'
        + '</div></div>'

        + '<div class="k-content">'
        + '<div class="k-columns">'
        + '<div class="k-col">'

        // ── Quick Controls ──────────────────────────────────────────────
        + '<div class="k-quick">'
        // System volume
        + '<div class="k-slider-row">'
        + '<div class="k-slider-icon">&#128266;</div>'
        + '<input type="range" id="k-sys-vol" min="0" max="100" value="50" tabindex="0">'
        + '<span class="k-slider-val" id="k-sys-vol-val">50%</span>'
        + '</div>'
        // Brightness
        + '<div class="k-slider-row">'
        + '<div class="k-slider-icon">&#9728;</div>'
        + '<input type="range" id="k-brightness" min="10" max="255" value="128" tabindex="0">'
        + '<span class="k-slider-val" id="k-brightness-val">50%</span>'
        + '</div>'
        + '</div>'
        + '<div class="k-divider"></div>'

        // ── Music ───────────────────────────────────────────────────────
        + '<div class="k-section">'
        + '<div class="k-section-title">Music</div>'
        + '<div class="k-item">'
        + '<div class="k-item-text"><div class="k-item-title">Music</div>'
        + '<div id="kiosk-track" class="k-item-sub"></div></div>'
        + switchHtml('k-music')
        + '</div>'
        + '<div class="k-item" style="padding:6px 0;">'
        + '<div class="k-item-text"><div class="k-item-sub" id="k-repo-status">'
        + '<span class="k-status-dot" id="k-repo-dot" style="background:#888;"></span>'
        + '<span id="k-repo-label">Music Repo: Checking...</span>'
        + '<span id="k-repo-tracks" style="margin-left:8px;"></span>'
        + '</div></div></div>'
        + '<div class="k-slider-row" style="padding:4px 0 0;">'
        + '<div class="k-slider-icon" style="font-size:14px;">&#9835;</div>'
        + '<input type="range" id="k-music-vol" min="0" max="100" value="50" tabindex="0">'
        + '<span class="k-slider-val" id="k-music-vol-val">50%</span>'
        + '</div>'
        + '<div class="k-item"><div class="k-item-text"><div class="k-item-title">Playback</div></div>'
        + '<div class="k-radio-group">'
        + '<button class="k-pill" id="k-play-shuffle" tabindex="0">Shuffle</button>'
        + '<button class="k-pill" id="k-play-seq" tabindex="0">Sequential</button>'
        + '</div></div>'
        + '</div>'
        + '<div class="k-divider"></div>'

        // ── Customization ───────────────────────────────────────────────
        + '<div class="k-section">'
        + '<div class="k-section-title">Customization</div>'
        + '<div class="k-input-row">'
        + '<div class="k-input-label">Title Line 1</div>'
        + '<input type="text" class="k-input" id="k-title-top" placeholder="On the" tabindex="0">'
        + '</div>'
        + '<div class="k-input-row">'
        + '<div class="k-input-label">Title Line 2</div>'
        + '<input type="text" class="k-input" id="k-title-bottom" placeholder="8\'s" tabindex="0">'
        + '</div>'
        + '<div class="k-input-row">'
        + '<div class="k-input-label">Logo Line 1 (corner)</div>'
        + '<input type="text" class="k-input" id="k-logo-line1" placeholder="WEATHER" tabindex="0">'
        + '</div>'
        + '<div class="k-input-row">'
        + '<div class="k-input-label">Logo Line 2 (corner)</div>'
        + '<input type="text" class="k-input" id="k-logo-line2" placeholder="On The 8\'s" tabindex="0">'
        + '</div>'
        + '<div class="k-input-row">'
        + '<div class="k-input-label">Logo Image URL (overrides text)</div>'
        + '<input type="url" class="k-input" id="k-logo-url" placeholder="https://... or leave blank" tabindex="0">'
        + '</div>'
        + '</div>'
        + '<div class="k-divider"></div>'

        // ── Location ────────────────────────────────────────────────────
        + '<div class="k-section">'
        + '<div class="k-section-title">Location</div>'
        + '<div class="k-item"><div class="k-item-text"><div class="k-item-title">Detection</div></div>'
        + '<div class="k-radio-group">'
        + '<button class="k-pill" id="k-loc-auto" tabindex="0">Auto</button>'
        + '<button class="k-pill" id="k-loc-manual" tabindex="0">Manual</button>'
        + '</div></div>'
        + '<div id="k-manual-row" style="display:none">'
        + '<div class="k-input-row">'
        + '<div class="k-input-label">Latitude, Longitude</div>'
        + '<input type="text" class="k-input" id="k-latlon" placeholder="40.7128,-74.0060" tabindex="0">'
        + '</div></div>'
        + '<div class="k-item">'
        + '<div class="k-item-text"><div class="k-item-title">IP Geolocation</div>'
        + '<div class="k-item-sub">ipinfo.io / ipapi.co fallback</div></div>'
        + switchHtml('k-ipgeo')
        + '</div>'
        + '<div style="padding:4px 0;"><button class="k-btn-text" id="k-redetect" tabindex="0">Re-detect Location</button></div>'
        + '</div>'

        + '</div>' // end left column
        + '<div class="k-col">' // start right column

        // ── Enhanced: Displays ──────────────────────────────────────────
        + '<div class="k-enhanced" id="k-sec-displays">'
        + '<div class="k-divider"></div>'
        + '<div class="k-section">'
        + '<div class="k-section-title">Displays</div>'
        + '<div class="k-chip-grid">'
        + '<button class="k-chip on" id="k-disp-current-weather" tabindex="0">Current</button>'
        + '<button class="k-chip on" id="k-disp-latest-observations" tabindex="0">Latest Obs</button>'
        + '<button class="k-chip on" id="k-disp-hourly" tabindex="0">Hourly</button>'
        + '<button class="k-chip on" id="k-disp-hourly-graph" tabindex="0">Hourly Graph</button>'
        + '<button class="k-chip on" id="k-disp-local-forecast" tabindex="0">Local</button>'
        + '<button class="k-chip on" id="k-disp-extended-forecast" tabindex="0">Extended</button>'
        + '<button class="k-chip on" id="k-disp-regional-forecast" tabindex="0">Regional</button>'
        + '<button class="k-chip on" id="k-disp-travel" tabindex="0">Travel</button>'
        + '<button class="k-chip on" id="k-disp-almanac" tabindex="0">Almanac</button>'
        + '<button class="k-chip on" id="k-disp-hazards" tabindex="0">Hazards</button>'
        + '<button class="k-chip on" id="k-disp-spc-outlook" tabindex="0">SPC Outlook</button>'
        + '<button class="k-chip on" id="k-disp-radar" tabindex="0">Radar</button>'
        + '</div></div></div>'

        // ── Enhanced: Appearance ─────────────────────────────────────────
        + '<div class="k-enhanced" id="k-sec-appearance">'
        + '<div class="k-divider"></div>'
        + '<div class="k-section">'
        + '<div class="k-section-title">Appearance</div>'
        + '<div class="k-item"><div class="k-item-text"><div class="k-item-title">Widescreen (16:9)</div></div>'
        + switchHtml('k-wide') + '</div>'
        + '<div class="k-item"><div class="k-item-text"><div class="k-item-title">Units</div></div>'
        + '<select class="k-select" id="k-units" tabindex="0"><option value="us">US (&deg;F)</option><option value="si">Metric (&deg;C)</option></select>'
        + '</div>'
        + '<div class="k-item"><div class="k-item-text"><div class="k-item-title">Speed</div></div>'
        + '<select class="k-select" id="k-speed" tabindex="0">'
        + '<option value="0.5">Very Fast</option><option value="0.75">Fast</option>'
        + '<option value="1.0">Normal</option><option value="1.25">Slow</option><option value="1.5">Very Slow</option>'
        + '</select></div>'
        + '<div class="k-item"><div class="k-item-text"><div class="k-item-title">Backgrounds</div></div>'
        + '<select class="k-select" id="k-bg-format" tabindex="0">'
        + '<option value="png">PNG (Original)</option><option value="svg">SVG (Scalable)</option>'
        + '</select></div>'
        + '</div></div>'

        // ── Enhanced: Radar Zoom ──────────────────────────────────────────
        + '<div class="k-enhanced" id="k-sec-radar-zoom">'
        + '<div class="k-divider"></div>'
        + '<div class="k-section">'
        + '<div class="k-section-title">Radar Zoom</div>'
        + '<div class="k-slider-row">'
        + '<div class="k-slider-icon" style="font-size:14px;">&#128506;</div>'
        + '<input type="range" id="k-radar-zoom" min="1" max="10" value="5" step="1" tabindex="0">'
        + '<span class="k-slider-val" id="k-radar-zoom-val">5</span>'
        + '</div>'
        + '</div></div>'

        // ── Enhanced: Custom Feed ────────────────────────────────────────
        + '<div class="k-enhanced" id="k-sec-feed">'
        + '<div class="k-divider"></div>'
        + '<div class="k-section">'
        + '<div class="k-section-title">Custom Feed</div>'
        + '<div class="k-item"><div class="k-item-text"><div class="k-item-title">Enabled</div></div>'
        + switchHtml('k-feed-enable') + '</div>'
        + '<div class="k-input-row">'
        + '<div class="k-input-label">Feed URL</div>'
        + '<input type="text" class="k-input" id="k-feed-url" placeholder="https://example.com/feed.xml" tabindex="0">'
        + '</div></div></div>'

        // ── Enhanced: Falcon streaming ─────────────────────────────────
        + '<div class="k-enhanced" id="k-sec-music-repo">'
        + '<div class="k-divider"></div>'
        + '<div class="k-section">'
        + '<div class="k-section-title">FalconTechnix Streaming</div>'
        + '<div class="k-input-row">'
        + '<div class="k-input-label">Streaming Endpoint</div>'
        + '<input type="url" class="k-input" id="k-music-repo-url" value="https://falcontechnix.com/onthe8s/" readonly tabindex="0">'
        + '</div></div></div>'

        + '</div>' // end right column
        + '</div>' // end k-columns

        // ── Apply + Exit + About ────────────────────────────────────────
        + '<div style="display:-webkit-box;display:-webkit-flex;display:flex;margin-top:12px;">'
        + '<button id="kiosk-apply" tabindex="0" style="margin:0;-webkit-box-flex:1;-webkit-flex:1;flex:1;margin-right:8px;">Apply</button>'
        + '<button id="kiosk-exit" tabindex="0" style="background:#d32f2f;color:#fff;border:none;border-radius:24px;'
        + 'padding:14px 24px;font-size:14px;cursor:pointer;font-family:inherit;font-weight:500;'
        + 'letter-spacing:0.5px;text-transform:uppercase;min-width:100px;">Exit App</button>'
        + '</div>'
        + '<div class="k-about" style="display:-webkit-box;display:-webkit-flex;display:flex;-webkit-box-align:center;-webkit-align-items:center;align-items:center;-webkit-box-pack:center;-webkit-justify-content:center;justify-content:center;padding:16px 0 6px;">'
        + '<img src="https://appassets.androidplatform.net/assets/falcon-icon.png" style="width:24px;height:24px;border-radius:50%;margin-right:8px;">'
        + '<span style="font-size:12px;color:#888;">Built by <a href="https://falcontechnix.com" style="color:#448aff;text-decoration:none;">Falcon Technix</a>'
        + ' <span style="color:#555;">' + getAppVersionLabel() + '</span></span>'
        + '</div>'
        + '<div style="text-align:center;font-size:10px;color:#555;padding:6px 0 0;line-height:1.6;">'
        + 'Powered by <a href="https://falcontechnix.com/onthe8s/" style="color:#448aff;text-decoration:none;">OnThe8s Core</a><br>'
        + 'Music streaming via <a href="https://falcontechnix.com/onthe8s/" style="color:#448aff;text-decoration:none;">FalconTechnix</a><br>'
        + 'Weather data from <a href="https://www.weather.gov" style="color:#448aff;text-decoration:none;">NOAA/NWS</a>'
        + '</div>'

        + '</div>' // k-content
        + '</div></div>'; // modal + backdrop

    // ── URL param helpers ──────────────────────────────────────────────────────

    function getParam(name) {
        var search = window.location.search.substring(1);
        var pairs = search.split('&');
        for (var i = 0; i < pairs.length; i++) {
            var idx = pairs[i].indexOf('=');
            if (idx < 0) continue;
            var k = decodeURIComponent(pairs[i].substring(0, idx));
            if (k === name) return decodeURIComponent(pairs[i].substring(idx + 1).replace(/\+/g, ' '));
        }
        return null;
    }

    function setParam(key, value) {
        var search = window.location.search;
        var enc = encodeURIComponent(key) + '=' + encodeURIComponent(value);
        var safeKey = encodeURIComponent(key).replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
        var re = new RegExp('([?&])' + safeKey + '=[^&]*');
        if (re.test(search)) {
            search = search.replace(re, function (m, pre) { return pre + enc; });
        } else {
            search = search + (search.length > 1 ? '&' : '?') + enc;
        }
        history.replaceState(null, '', window.location.pathname + search);
    }

    function removeParam(key) {
        var search = window.location.search;
        var safeKey = encodeURIComponent(key).replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
        var re = new RegExp('[?&]' + safeKey + '=[^&]*', 'g');
        search = search.replace(re, '');
        if (search.charAt(0) === '&') search = '?' + search.substring(1);
        history.replaceState(null, '', window.location.pathname + search);
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    function isInsideId(el, id) {
        while (el) {
            if (el.id === id) return true;
            el = el.parentElement || el.parentNode;
        }
        return false;
    }

    function readDisplayParam(name) {
        var v = getParam(name + '-checkbox');
        if (v === null) return true;
        return v !== 'false';
    }

    function loadCustom(key, fallback) {
        if (window.Android && window.Android.getCustomSetting) {
            return window.Android.getCustomSetting(key, fallback);
        }
        return fallback;
    }

    function saveCustom(key, value) {
        if (window.Android && window.Android.saveCustomSetting) {
            window.Android.saveCustomSetting(key, value);
        }
    }

    // ── Param read/write ──────────────────────────────────────────────────────

    function readParams() {
        return {
            music:      getParam('kiosk_music') !== '0',
            volume:     parseFloat(getParam('kiosk_vol') || '0.5'),
            shuffle:    getParam('kiosk_shuffle') !== '0',
            locMode:    getParam('kiosk_loc_mode') || 'auto',
            latLon:     getParam('latLon') || '',
            ipGeo:      getParam('kiosk_ipgeo') !== '0',
            curWeather: readDisplayParam('current-weather'),
            latestObs:  readDisplayParam('latest-observations'),
            hourly:     readDisplayParam('hourly'),
            hourlyGraph: readDisplayParam('hourly-graph'),
            local:      readDisplayParam('local-forecast'),
            extended:   readDisplayParam('extended-forecast'),
            regional:   readDisplayParam('regional-forecast'),
            travel:     readDisplayParam('travel'),
            almanac:    readDisplayParam('almanac'),
            hazards:    readDisplayParam('hazards'),
            spcOutlook: readDisplayParam('spc-outlook'),
            radar:      readDisplayParam('radar'),
            wide:        getParam('settings-wide-checkbox') === 'true',
            units:       getParam('settings-units-select') || 'us',
            speed:       getParam('settings-speed-select') || '1.0',
            bgFormat:    getParam('settings-backgroundFormat-select') || 'png',
            feedEnable: getParam('settings-customFeedEnable-checkbox') !== 'false',
            feedUrl:    getParam('settings-customFeed-string') || 'https://news.kagi.com/tech.xml'
        };
    }

    function applySettings(values) {
        setParam('kiosk_music',   values.music   ? '1' : '0');
        setParam('kiosk_vol',     String(values.volume));
        setParam('kiosk_shuffle', values.shuffle ? '1' : '0');
        setParam('kiosk_loc_mode', values.locMode);
        setParam('kiosk_ipgeo',    values.ipGeo ? '1' : '0');
        setParam('current-weather-checkbox',    values.curWeather  ? 'true' : 'false');
        setParam('latest-observations-checkbox', values.latestObs  ? 'true' : 'false');
        setParam('hourly-checkbox',             values.hourly      ? 'true' : 'false');
        setParam('hourly-graph-checkbox',       values.hourlyGraph ? 'true' : 'false');
        setParam('local-forecast-checkbox',     values.local       ? 'true' : 'false');
        setParam('extended-forecast-checkbox',  values.extended    ? 'true' : 'false');
        setParam('regional-forecast-checkbox',  values.regional    ? 'true' : 'false');
        setParam('travel-checkbox',             values.travel      ? 'true' : 'false');
        setParam('almanac-checkbox',            values.almanac     ? 'true' : 'false');
        setParam('hazards-checkbox',            values.hazards     ? 'true' : 'false');
        setParam('spc-outlook-checkbox',        values.spcOutlook  ? 'true' : 'false');
        setParam('radar-checkbox',              values.radar       ? 'true' : 'false');
        setParam('settings-wide-checkbox',       values.wide        ? 'true' : 'false');
        setParam('settings-units-select',        values.units);
        setParam('settings-speed-select',        values.speed);
        setParam('settings-backgroundFormat-select', values.bgFormat || 'png');
        setParam('settings-customFeedEnable-checkbox', values.feedEnable ? 'true' : 'false');
        if (values.feedUrl) setParam('settings-customFeed-string', values.feedUrl);
        else removeParam('settings-customFeed-string');

        saveCustom('title_top', values.titleTop || '');
        saveCustom('title_bottom', values.titleBottom || '');
        saveCustom('logo_line1', values.logoLine1 || '');
        saveCustom('logo_line2', values.logoLine2 || '');
        saveCustom('logo_url', values.logoUrl || '');
        saveCustom('mode', values.mode || 'standard');
        saveCustom('radar_zoom', values.radarZoom || '5');
        saveCustom('music_enabled', values.music ? '1' : '0');
        saveCustom('music_repo_url', 'https://falcontechnix.com/onthe8s/');

        if (window.Android && window.Android.saveSettings) {
            window.Android.saveSettings(window.location.search);
        }
        // Persist mode natively — MainActivity rebuilds the URL from prefs on
        // every start, and LocationWatcher only auto-re-detects in auto mode.
        if (window.Android && window.Android.setLocationMode) {
            window.Android.setLocationMode(values.locMode, !!values.ipGeo);
        }

        if (values.locMode === 'manual' && values.latLon && window.applyManualLocation) {
            window.applyManualLocation(values.latLon);
            return;
        }
        if (values.locMode === 'auto' && values.ipGeo) {
            removeParam('latLon');
            if (window.Android && window.Android.clearSavedLocation) window.Android.clearSavedLocation();
        }
        if (window.Android && window.Android.requestReload) window.Android.requestReload();
        else window.location.reload();
    }

    // ── Init ──────────────────────────────────────────────────────────────────

    function initSettings() {
        var style = document.createElement('style');
        style.type = 'text/css';
        style.appendChild(document.createTextNode(CSS));
        document.head.appendChild(style);

        document.body.insertAdjacentHTML('beforeend', HTML);

        // Element refs
        var backdrop       = document.getElementById('kiosk-backdrop');
        var manualRow      = document.getElementById('k-manual-row');
        var latLonInput    = document.getElementById('k-latlon');
        var musicCheck     = document.getElementById('k-music');
        var sysVolSlider   = document.getElementById('k-sys-vol');
        var sysVolLabel    = document.getElementById('k-sys-vol-val');
        var brightSlider   = document.getElementById('k-brightness');
        var brightLabel    = document.getElementById('k-brightness-val');
        var musicVolSlider = document.getElementById('k-music-vol');
        var musicVolLabel  = document.getElementById('k-music-vol-val');
        var wideCheck      = document.getElementById('k-wide');
        var unitsSelect    = document.getElementById('k-units');
        var speedSelect    = document.getElementById('k-speed');
        var bgFormatSelect = document.getElementById('k-bg-format');
        var radarZoomSlider = document.getElementById('k-radar-zoom');
        var radarZoomLabel  = document.getElementById('k-radar-zoom-val');
        var feedEnableChk  = document.getElementById('k-feed-enable');
        var feedUrlInput   = document.getElementById('k-feed-url');
        var applyBtn       = document.getElementById('kiosk-apply');
        var redetectBtn    = document.getElementById('k-redetect');
        var trackLabel     = document.getElementById('kiosk-track');
        var titleTopInput  = document.getElementById('k-title-top');
        var titleBotInput  = document.getElementById('k-title-bottom');
        var logoLine1Input = document.getElementById('k-logo-line1');
        var logoLine2Input = document.getElementById('k-logo-line2');
        var logoUrlInput   = document.getElementById('k-logo-url');
        var modeStdBtn     = document.getElementById('k-mode-std');
        var modeEnhBtn     = document.getElementById('k-mode-enh');
        var shuffleBtn     = document.getElementById('k-play-shuffle');
        var seqBtn         = document.getElementById('k-play-seq');
        var locAutoBtn     = document.getElementById('k-loc-auto');
        var locManualBtn   = document.getElementById('k-loc-manual');
        var repoDot        = document.getElementById('k-repo-dot');
        var repoLabel      = document.getElementById('k-repo-label');
        var repoTracks     = document.getElementById('k-repo-tracks');
        var repoUrlInput   = document.getElementById('k-music-repo-url');

        var currentMode = 'standard';
        var currentShuffle = true;
        var currentLocMode = 'auto';

        // ── Display chips as toggles ──────────────────────────────────────────
        var chipIds = [
            'k-disp-current-weather', 'k-disp-latest-observations', 'k-disp-hourly',
            'k-disp-hourly-graph', 'k-disp-local-forecast', 'k-disp-extended-forecast',
            'k-disp-regional-forecast', 'k-disp-travel', 'k-disp-almanac',
            'k-disp-hazards', 'k-disp-spc-outlook', 'k-disp-radar'
        ];
        for (var ci = 0; ci < chipIds.length; ci++) {
            (function (id) {
                document.getElementById(id).addEventListener('click', function () {
                    var el = document.getElementById(id);
                    if (el.className.indexOf('on') !== -1) {
                        el.className = el.className.replace(/\bon\b/g, '').trim();
                    } else {
                        el.className += ' on';
                    }
                });
            })(chipIds[ci]);
        }

        function chipIsOn(id) {
            return document.getElementById(id).className.indexOf('on') !== -1;
        }

        function setChip(id, on) {
            var el = document.getElementById(id);
            el.className = el.className.replace(/\bon\b/g, '').trim();
            if (on) el.className += ' on';
        }

        // ── Mode toggle ──────────────────────────────────────────────────────
        function setMode(mode) {
            currentMode = mode;
            var enhanced = document.querySelectorAll('.k-enhanced');
            for (var i = 0; i < enhanced.length; i++) {
                enhanced[i].className = enhanced[i].className.replace(/\bshow\b/g, '').trim();
                if (mode === 'enhanced') enhanced[i].className += ' show';
            }
            modeStdBtn.className = 'k-mode-btn' + (mode === 'standard' ? ' active' : '');
            modeEnhBtn.className = 'k-mode-btn' + (mode === 'enhanced' ? ' active' : '');
        }
        modeStdBtn.addEventListener('click', function () { setMode('standard'); });
        modeEnhBtn.addEventListener('click', function () { setMode('enhanced'); });

        // ── Radio-like pill buttons ──────────────────────────────────────────
        function setPill(activeBtn, inactiveBtn, val) {
            activeBtn.className = 'k-pill active';
            inactiveBtn.className = 'k-pill';
            return val;
        }
        shuffleBtn.addEventListener('click', function () { currentShuffle = true; setPill(shuffleBtn, seqBtn); });
        seqBtn.addEventListener('click', function () { currentShuffle = false; setPill(seqBtn, shuffleBtn); });
        locAutoBtn.addEventListener('click', function () {
            currentLocMode = 'auto';
            setPill(locAutoBtn, locManualBtn);
            manualRow.style.display = 'none';
        });
        locManualBtn.addEventListener('click', function () {
            currentLocMode = 'manual';
            setPill(locManualBtn, locAutoBtn);
            manualRow.style.display = 'block';
        });

        // ── Live sliders ─────────────────────────────────────────────────────
        sysVolSlider.addEventListener('input', function () {
            var v = parseInt(sysVolSlider.value, 10);
            sysVolLabel.textContent = v + '%';
            if (window.Android && window.Android.setSystemVolume) window.Android.setSystemVolume(v);
        });

        musicVolSlider.addEventListener('input', function () {
            var v = parseInt(musicVolSlider.value, 10);
            musicVolLabel.textContent = v + '%';
            if (window.musicSetVolume) window.musicSetVolume(v / 100);
        });

        brightSlider.addEventListener('input', function () {
            var v = parseInt(brightSlider.value, 10);
            var pct = Math.round(((v - 10) / 245) * 100);
            brightLabel.textContent = pct + '%';
            if (window.Android && window.Android.setScreenBrightness) {
                window.Android.setScreenBrightness(v);
            }
        });

        radarZoomSlider.addEventListener('input', function () {
            var v = parseInt(radarZoomSlider.value, 10);
            radarZoomLabel.textContent = String(v);
            saveCustom('radar_zoom', String(v));
        });

        // ── Immediate music toggle — also persist so it survives restart ────
        musicCheck.addEventListener('change', function () {
            if (window.musicSetEnabled) window.musicSetEnabled(this.checked);
            saveCustom('music_enabled', this.checked ? '1' : '0');
        });

        // ── Music repo connectivity check ────────────────────────────────────
        function setRepoIndicator(color, text, trackText) {
            repoDot.style.background = color;
            repoLabel.textContent = text;
            repoTracks.textContent = trackText || '';
        }

        function checkMusicRepo(url) {
            setRepoIndicator('#888', 'Music Repo: Checking...', '');
            try {
                var xhr = new XMLHttpRequest();
                xhr.open('HEAD', url, true);
                xhr.timeout = 5000;
                xhr.onload = function () {
                    if (xhr.status >= 200 && xhr.status < 400) {
                        var tracks = '';
                        if (window.musicGetTrackCount) {
                            tracks = '(' + window.musicGetTrackCount() + ' tracks)';
                        }
                        setRepoIndicator('#4caf50', 'Music Repo: Connected', tracks);
                    } else {
                        setRepoIndicator('#f44336', 'Music Repo: Offline', '');
                    }
                };
                xhr.onerror = function () {
                    setRepoIndicator('#f44336', 'Music Repo: Offline', '');
                };
                xhr.ontimeout = function () {
                    setRepoIndicator('#f44336', 'Music Repo: Offline', '');
                };
                xhr.send(null);
            } catch (e) {
                setRepoIndicator('#f44336', 'Music Repo: Offline', '');
            }
        }

        // ── Populate form ────────────────────────────────────────────────────
        function populateForm() {
            var p = readParams();

            setMode(loadCustom('mode', 'standard'));

            // Custom text
            titleTopInput.value = loadCustom('title_top', '');
            titleBotInput.value = loadCustom('title_bottom', '');
            logoLine1Input.value = loadCustom('logo_line1', '');
            logoLine2Input.value = loadCustom('logo_line2', '');
            logoUrlInput.value = loadCustom('logo_url', '');

            // System volume
            var sysVol = 50;
            if (window.Android && window.Android.getSystemVolume) sysVol = window.Android.getSystemVolume();
            sysVolSlider.value = sysVol;
            sysVolLabel.textContent = sysVol + '%';

            // Brightness
            var bright = 128;
            if (window.Android && window.Android.getScreenBrightness) bright = window.Android.getScreenBrightness();
            brightSlider.value = bright;
            brightLabel.textContent = Math.round(((bright - 10) / 245) * 100) + '%';

            // Music
            musicCheck.checked = p.music;
            var musicVol = Math.round(p.volume * 100);
            musicVolSlider.value = musicVol;
            musicVolLabel.textContent = musicVol + '%';
            currentShuffle = p.shuffle;
            if (p.shuffle) setPill(shuffleBtn, seqBtn);
            else setPill(seqBtn, shuffleBtn);
            if (window.musicGetCurrentTitle) trackLabel.textContent = window.musicGetCurrentTitle();

            // Music repo URL
            var repoUrl = 'https://falcontechnix.com/onthe8s/';
            repoUrlInput.value = repoUrl;
            checkMusicRepo(repoUrl);

            // Location
            currentLocMode = p.locMode;
            if (p.locMode === 'manual') { setPill(locManualBtn, locAutoBtn); manualRow.style.display = 'block'; }
            else { setPill(locAutoBtn, locManualBtn); manualRow.style.display = 'none'; }
            if (p.latLon) {
                try {
                    var coord = JSON.parse(decodeURIComponent(p.latLon));
                    latLonInput.value = coord.lat + ',' + coord.lon;
                } catch (e) {}
            }
            document.getElementById('k-ipgeo').checked = p.ipGeo;

            // Displays
            setChip('k-disp-current-weather', p.curWeather);
            setChip('k-disp-latest-observations', p.latestObs);
            setChip('k-disp-hourly', p.hourly);
            setChip('k-disp-hourly-graph', p.hourlyGraph);
            setChip('k-disp-local-forecast', p.local);
            setChip('k-disp-extended-forecast', p.extended);
            setChip('k-disp-regional-forecast', p.regional);
            setChip('k-disp-travel', p.travel);
            setChip('k-disp-almanac', p.almanac);
            setChip('k-disp-hazards', p.hazards);
            setChip('k-disp-spc-outlook', p.spcOutlook);
            setChip('k-disp-radar', p.radar);

            // Appearance
            wideCheck.checked = p.wide;
            unitsSelect.value = p.units;
            speedSelect.value = p.speed;
            bgFormatSelect.value = p.bgFormat;

            // Feed
            feedEnableChk.checked = p.feedEnable;
            feedUrlInput.value = p.feedUrl;

            // Radar Zoom
            var savedZoom = loadCustom('radar_zoom', '5');
            radarZoomSlider.value = savedZoom;
            radarZoomLabel.textContent = savedZoom;
        }

        // ── Apply button ─────────────────────────────────────────────────────
        applyBtn.addEventListener('click', function () {
            applySettings({
                music:       musicCheck.checked,
                volume:      musicVolSlider.value / 100,
                shuffle:     currentShuffle,
                locMode:     currentLocMode,
                latLon:      latLonInput.value.trim(),
                ipGeo:       document.getElementById('k-ipgeo').checked,
                curWeather:  chipIsOn('k-disp-current-weather'),
                latestObs:   chipIsOn('k-disp-latest-observations'),
                hourly:      chipIsOn('k-disp-hourly'),
                hourlyGraph: chipIsOn('k-disp-hourly-graph'),
                local:       chipIsOn('k-disp-local-forecast'),
                extended:    chipIsOn('k-disp-extended-forecast'),
                regional:    chipIsOn('k-disp-regional-forecast'),
                travel:      chipIsOn('k-disp-travel'),
                almanac:     chipIsOn('k-disp-almanac'),
                hazards:     chipIsOn('k-disp-hazards'),
                spcOutlook:  chipIsOn('k-disp-spc-outlook'),
                radar:       chipIsOn('k-disp-radar'),
                wide:        wideCheck.checked,
                units:       unitsSelect.value,
                speed:       speedSelect.value,
                bgFormat:    bgFormatSelect.value,
                feedEnable:  feedEnableChk.checked,
                feedUrl:     feedUrlInput.value.trim(),
                titleTop:    titleTopInput.value.trim(),
                titleBottom: titleBotInput.value.trim(),
                logoLine1:   logoLine1Input.value.trim(),
                logoLine2:   logoLine2Input.value.trim(),
                logoUrl:     logoUrlInput.value.trim(),
                mode:        currentMode,
                radarZoom:   radarZoomSlider.value,
                musicRepoUrl: 'https://falcontechnix.com/onthe8s/'
            });
        });

        redetectBtn.addEventListener('click', function () {
            if (window.redetectLocation) window.redetectLocation();
        });

        // Exit app button
        var exitBtn = document.getElementById('kiosk-exit');
        if (exitBtn) {
            exitBtn.addEventListener('click', function () {
                if (window.Android && window.Android.exitApp) {
                    window.Android.exitApp();
                }
            });
        }

        backdrop.addEventListener('click', function (e) {
            if (!isInsideId(e.target, 'kiosk-modal')) closeSettings();
        });

        document.addEventListener('keydown', function (e) {
            var key = e.key || e.keyCode;
            if ((key === 'Escape' || key === 27) && backdrop.className.indexOf('open') !== -1) {
                applyBtn.click();
            }
        });

        function openSettings() {
            populateForm();
            backdrop.className += ' open';
            var modal = document.getElementById('kiosk-modal');
            if (modal) modal.focus();
        }

        function closeSettings() {
            backdrop.className = backdrop.className.replace(/\bopen\b/g, '').replace(/\s+/g, ' ').trim();
        }

        window.openKioskSettings  = openSettings;
        window.closeKioskSettings = closeSettings;
        window._settingsUpdateTrack = function (t) { trackLabel.textContent = t; };
        window.kioskHandleBack = function () {
            if (backdrop.className.indexOf('open') !== -1) applyBtn.click();
        };
    }

    window.initSettings = initSettings;
})();
