/* weather-bridge.js — ES5, Android 6 compatible
 * Wires the native multi-source merged weather data (NWS + Windy + Google)
 * into window.__nativeWeather so any in-WebView module can layer extended
 * fields (windGust, AQI, pollen, UV, feelsLike, precipProb) onto its render.
 *
 * Also flips the radar host override to Iowa State (default) but exposes a
 * runtime hook to swap if needed.
 */
(function () {
    'use strict';
    if (window.__weatherBridgeReady) return;
    window.__weatherBridgeReady = true;

    function refreshNative() {
        if (!window.Android || typeof window.Android.getMergedWeather !== 'function') {
            return null;
        }
        try {
            var raw = window.Android.getMergedWeather();
            if (!raw) return null;
            var data = JSON.parse(raw);
            window.__nativeWeather = data;
            window.__nativeWeatherAt = Date.now();
            return data;
        } catch (e) {
            return null;
        }
    }

    // Initial fetch + periodic refresh every 30s
    refreshNative();
    setInterval(refreshNative, 30000);

    // Expose for modules that want to pull on-demand
    window.getNativeWeather = function () {
        var age = Date.now() - (window.__nativeWeatherAt || 0);
        if (age > 30000) refreshNative();
        return window.__nativeWeather || null;
    };

    // Allow runtime radar host override (Windy proxy etc.)
    if (typeof window.OVERRIDES === 'undefined') window.OVERRIDES = {};
    // window.OVERRIDES.RADAR_HOST = 'tiles.windy.com'; // uncomment to swap

    // Note: data is exposed via window.getNativeWeather() and window.__nativeWeather
    // for any module that wants to use it. No DOM decoration happens here — let
    // the weather screens render their own layouts cleanly.
})();
