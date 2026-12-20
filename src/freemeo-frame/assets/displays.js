/* displays.js — ES5, compatible with Android 6 (Bromite 95) */
/* Additional weather display screens: Air Quality, Pollen, Traffic Map */

(function () {
    'use strict';

    // ── Data Caches ──────────────────────────────────────────────────────────

    var airQualityCache = {
        data: null,
        lastFetch: 0,
        fetchInterval: 600000  // 10 minutes
    };

    var pollenCache = {
        data: null,
        lastFetch: 0,
        fetchInterval: 600000  // 10 minutes
    };

    var trafficMapCache = {
        url: null,
        cacheId: null,
        lastFetch: 0,
        fetchInterval: 600000  // 10 minutes
    };

    // ── Utilities ────────────────────────────────────────────────────────────

    function getUserLatLon() {
        var search = window.location.search.substring(1);
        var pairs = search.split('&');
        for (var i = 0; i < pairs.length; i++) {
            var idx = pairs[i].indexOf('=');
            if (idx < 0) continue;
            var k = decodeURIComponent(pairs[i].substring(0, idx));
            if (k === 'latLon') {
                try {
                    var val = decodeURIComponent(pairs[i].substring(idx + 1).replace(/\+/g, ' '));
                    var obj = JSON.parse(val);
                    if (obj && typeof obj.lat === 'number' && typeof obj.lon === 'number') {
                        return obj;
                    }
                } catch (e) { /* silent */ }
            }
        }
        return null;
    }

    function buildDisplayHeader(titleText, isDual) {
        var h = '<div class="header">'
            + '<div class="logo"><img src="images/logos/logo-corner.png"></div>';
        if (isDual) {
            var parts = titleText.split('\n');
            h += '<div class="title dual">'
                + '<div class="top">' + parts[0] + '</div>'
                + '<div class="bottom">' + (parts[1] || '') + '</div>'
                + '</div>';
        } else {
            h += '<div class="title single">' + titleText + '</div>';
        }
        h += '<div class="date-time date"></div>'
            + '<div class="date-time time"></div>'
            + '</div>';
        return h;
    }

    function escapeHtml(str) {
        if (!str) return '';
        return str.replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;');
    }

    function readGoogleApiKey() {
        try {
            if (window.Android && typeof window.Android.getGoogleApiKey === 'function') {
                return window.Android.getGoogleApiKey() || '';
            }
        } catch (e) { /* ignore */ }
        return '';
    }

    function getMapAssetMode() {
        try {
            if (window.Android && typeof window.Android.getMapAssetMode === 'function') {
                return window.Android.getMapAssetMode() || 'bundled';
            }
        } catch (e) { /* ignore */ }
        return 'bundled';
    }

    function cacheRemoteMap(url, cacheKey) {
        try {
            if (window.Android && typeof window.Android.cacheRemoteAsset === 'function') {
                return window.Android.cacheRemoteAsset(url, cacheKey) || url;
            }
        } catch (e) { /* ignore */ }
        return url;
    }

    // ── CSS Injection ────────────────────────────────────────────────────────

    function injectDisplaysCSS() {
        var css = ''
            // ── Shared display styling ──
            + '.displays-ext .main{'
            + 'font-family:"Star4000","Star4000 Extended","Star4000 Large","Star4000 Small",monospace;'
            + 'color:#ffffff;'
            + 'padding:10px 20px;'
            + '}'
            + '.displays-ext .display-title{'
            + 'font-family:"Star4000 Large","Star4000",monospace;'
            + 'font-size:24pt;color:#ffff00;text-align:center;'
            + 'text-shadow:2px 2px 4px rgba(0,0,0,0.7);'
            + 'margin:6px 0 10px 0;letter-spacing:1px;'
            + '}'
            + '.displays-ext .display-subtitle{'
            + 'font-family:"Star4000","Star4000 Small",monospace;'
            + 'font-size:14pt;color:#00e5ff;text-align:center;'
            + 'text-shadow:1px 1px 3px rgba(0,0,0,0.5);'
            + 'margin:0 0 12px 0;'
            + '}'
            + '.displays-ext .display-no-data{'
            + 'font-size:16pt;color:#aaaaaa;text-align:center;margin-top:40px;'
            + 'font-style:italic;'
            + '}'

            // ── Air Quality ──
            + '#air-quality-html .main{'
            + 'background:url("images/backgrounds/1.png") no-repeat center center;'
            + 'background-size:cover;'
            + 'min-height:400px;'
            + '}'
            + 'body.bg-format-svg #air-quality-html .main{'
            + 'background-image:url("images/backgrounds/1.svg");'
            + '}'
            + '.aqi-content{'
            + 'display:-webkit-box;display:-webkit-flex;display:flex;'
            + '-webkit-box-orient:vertical;-webkit-flex-direction:column;flex-direction:column;'
            + '-webkit-box-align:center;-webkit-align-items:center;align-items:center;'
            + 'padding:8px 16px;'
            + '}'
            + '.aqi-number{'
            + 'font-family:"Star4000 Large","Star4000",monospace;'
            + 'font-size:72pt;'
            + 'text-shadow:3px 3px 6px rgba(0,0,0,0.8);'
            + 'margin:10px 0 4px 0;'
            + 'line-height:1;'
            + '}'
            + '.aqi-category{'
            + 'font-family:"Star4000 Large","Star4000",monospace;'
            + 'font-size:22pt;'
            + 'text-shadow:2px 2px 4px rgba(0,0,0,0.6);'
            + 'margin:4px 0 12px 0;'
            + '}'
            + '.aqi-details{'
            + 'width:100%;margin-top:6px;'
            + '}'
            + '.aqi-detail-row{'
            + 'display:-webkit-box;display:-webkit-flex;display:flex;'
            + '-webkit-box-pack:justify;-webkit-justify-content:space-between;justify-content:space-between;'
            + 'padding:4px 0;'
            + 'border-bottom:1px solid rgba(255,255,255,0.12);'
            + '}'
            + '.aqi-detail-row .label{'
            + 'font-family:"Star4000","Star4000 Small",monospace;'
            + 'font-size:14pt;color:#00e5ff;'
            + 'text-shadow:1px 1px 2px rgba(0,0,0,0.4);'
            + '}'
            + '.aqi-detail-row .value{'
            + 'font-family:"Star4000","Star4000 Extended",monospace;'
            + 'font-size:14pt;color:#ffffff;'
            + 'text-shadow:1px 1px 2px rgba(0,0,0,0.4);'
            + 'text-align:right;'
            + '}'
            + '.aqi-recommendation{'
            + 'font-family:"Star4000 Small","Star4000",monospace;'
            + 'font-size:12pt;color:#cccccc;'
            + 'text-shadow:1px 1px 2px rgba(0,0,0,0.4);'
            + 'margin-top:12px;text-align:center;'
            + 'line-height:1.4;padding:0 8px;'
            + '}'

            // ── Pollen ──
            + '#pollen-html .main{'
            + 'background:url("images/backgrounds/1.png") no-repeat center center;'
            + 'background-size:cover;'
            + 'min-height:400px;'
            + '}'
            + 'body.bg-format-svg #pollen-html .main{'
            + 'background-image:url("images/backgrounds/1.svg");'
            + '}'
            + '.pollen-content{'
            + 'padding:8px 12px;'
            + '}'
            + '.pollen-types{'
            + 'width:100%;'
            + '}'
            + '.pollen-type-card{'
            + 'margin-bottom:14px;'
            + 'padding:8px 12px;'
            + 'background:rgba(0,0,0,0.25);'
            + 'border-radius:6px;'
            + 'border-left:4px solid #00e5ff;'
            + '}'
            + '.pollen-type-header{'
            + 'display:-webkit-box;display:-webkit-flex;display:flex;'
            + '-webkit-box-pack:justify;-webkit-justify-content:space-between;justify-content:space-between;'
            + '-webkit-box-align:center;-webkit-align-items:center;align-items:center;'
            + 'margin-bottom:4px;'
            + '}'
            + '.pollen-type-name{'
            + 'font-family:"Star4000 Large","Star4000",monospace;'
            + 'font-size:18pt;color:#ffff00;'
            + 'text-shadow:1px 1px 3px rgba(0,0,0,0.6);'
            + '}'
            + '.pollen-type-index{'
            + 'font-family:"Star4000 Large","Star4000",monospace;'
            + 'font-size:20pt;'
            + 'text-shadow:2px 2px 4px rgba(0,0,0,0.6);'
            + '}'
            + '.pollen-type-level{'
            + 'font-family:"Star4000","Star4000 Small",monospace;'
            + 'font-size:13pt;color:#00e5ff;'
            + 'text-shadow:1px 1px 2px rgba(0,0,0,0.4);'
            + 'margin-bottom:4px;'
            + '}'
            + '.pollen-type-desc{'
            + 'font-family:"Star4000 Small","Star4000",monospace;'
            + 'font-size:11pt;color:#cccccc;'
            + 'text-shadow:1px 1px 2px rgba(0,0,0,0.3);'
            + 'line-height:1.3;'
            + '}'
            + '.pollen-plants{'
            + 'font-family:"Star4000 Small","Star4000",monospace;'
            + 'font-size:10pt;color:#888888;'
            + 'margin-top:4px;'
            + '}'
            + '.pollen-index-low{color:#66ff66;}'
            + '.pollen-index-med{color:#ffff00;}'
            + '.pollen-index-high{color:#ff9900;}'
            + '.pollen-index-vhigh{color:#ff3333;}'

            // ── Traffic Map ──
            + '#traffic-map-html .main{'
            + 'background:url("images/backgrounds/5.png") no-repeat center center;'
            + 'background-size:cover;'
            + 'min-height:400px;padding:0;'
            + '}'
            + 'body.bg-format-svg #traffic-map-html .main{'
            + 'background-image:url("images/backgrounds/5.svg");'
            + '}'
            + '.traffic-map-content{'
            + 'display:-webkit-box;display:-webkit-flex;display:flex;'
            + '-webkit-box-align:center;-webkit-align-items:center;align-items:center;'
            + '-webkit-box-pack:center;-webkit-justify-content:center;justify-content:center;'
            + 'padding:6px;'
            + '}'
            + '.traffic-map-content img{'
            + 'width:100%;max-width:640px;height:auto;'
            + 'border:2px solid rgba(255,255,255,0.2);'
            + 'border-radius:4px;'
            + '}'
            + '.traffic-map-caption{'
            + 'font-family:"Star4000 Small","Star4000",monospace;'
            + 'font-size:10pt;color:#888888;text-align:center;'
            + 'margin-top:4px;'
            + '}'
            ;

        var style = document.createElement('style');
        style.type = 'text/css';
        style.appendChild(document.createTextNode(css));
        document.head.appendChild(style);
    }

    // ── 1. Air Quality Display ───────────────────────────────────────────────

    // AQI now comes from Open-Meteo Air Quality (free, no key, global). The
    // legacy buildAirQualityContent renderer expects Google's response shape
    // with indexes[]/dominantPollutant/etc, so we synthesize a compatible
    // payload from Open-Meteo's flat current{} object.
    function fetchAirQuality(lat, lon, callback) {
        var now = Date.now();
        if (airQualityCache.data && (now - airQualityCache.lastFetch) < airQualityCache.fetchInterval) {
            callback(airQualityCache.data);
            return;
        }

        var url = 'https://air-quality-api.open-meteo.com/v1/air-quality'
            + '?latitude=' + lat + '&longitude=' + lon
            + '&current=us_aqi,pm2_5,pm10,ozone,nitrogen_dioxide,sulphur_dioxide,carbon_monoxide';

        var xhr = new XMLHttpRequest();
        xhr.open('GET', url, true);
        xhr.onreadystatechange = function () {
            if (xhr.readyState !== 4) return;
            if (xhr.status !== 200) {
                console.warn('[air-quality] Open-Meteo HTTP ' + xhr.status);
                callback(null);
                return;
            }
            try {
                var raw = JSON.parse(xhr.responseText);
                var c = raw && raw.current ? raw.current : null;
                if (!c) { callback(null); return; }
                var aqi = Math.round(c.us_aqi || 0);
                // Pick the dominant pollutant by which one is highest relative
                // to its US "moderate" threshold (rough but useful for display).
                var thresholds = {
                    'pm25':  35.4,   // µg/m³
                    'pm10':  154,
                    'o3':    164,    // µg/m³ ≈ 70 ppb 8hr
                    'no2':   200,
                    'so2':   75,
                    'co':    9000
                };
                var levels = {
                    'pm25': c.pm2_5,
                    'pm10': c.pm10,
                    'o3':   c.ozone,
                    'no2':  c.nitrogen_dioxide,
                    'so2':  c.sulphur_dioxide,
                    'co':   c.carbon_monoxide
                };
                var dominant = '';
                var dominantRatio = -1;
                Object.keys(levels).forEach(function (k) {
                    if (levels[k] == null) return;
                    var r = levels[k] / thresholds[k];
                    if (r > dominantRatio) { dominantRatio = r; dominant = k; }
                });
                // Synthesize Google-shaped JSON for buildAirQualityContent.
                var data = {
                    indexes: [{
                        code: 'uaqi',
                        aqi: aqi,
                        aqiDisplay: String(aqi),
                        category: getAqiCategory(aqi),
                        dominantPollutant: dominant,
                    }],
                    pollutants: Object.keys(levels)
                        .filter(function (k) { return levels[k] != null; })
                        .map(function (k) {
                            return { code: k, displayName: k.toUpperCase(),
                                     concentration: { value: levels[k], units: 'MICROGRAMS_PER_CUBIC_METER' } };
                        }),
                    healthRecommendations: {}
                };
                airQualityCache.data = data;
                airQualityCache.lastFetch = now;
                callback(data);
            } catch (e) {
                console.error('[air-quality] Parse error:', e);
                callback(null);
            }
        };
        xhr.onerror = function () {
            console.warn('[air-quality] Request failed');
            callback(null);
        };
        xhr.send();
    }

    function getAqiColor(aqi) {
        if (aqi < 50) return '#66ff66';
        if (aqi < 100) return '#ffff00';
        if (aqi < 150) return '#ff9900';
        if (aqi < 200) return '#ff3333';
        return '#cc33ff';
    }

    function getAqiCategory(aqi) {
        if (aqi < 50) return 'Good';
        if (aqi < 100) return 'Moderate';
        if (aqi < 150) return 'Unhealthy for Sensitive Groups';
        if (aqi < 200) return 'Unhealthy';
        if (aqi < 300) return 'Very Unhealthy';
        return 'Hazardous';
    }

    function buildAirQualityContent(data) {
        if (!data) {
            return '<div class="display-no-data">Air quality data is currently unavailable.</div>';
        }

        // Parse indexes array — look for universal AQI first, fall back to first index
        var indexes = data.indexes || [];
        var aqiObj = null;
        for (var i = 0; i < indexes.length; i++) {
            if (indexes[i].code === 'uaqi') {
                aqiObj = indexes[i];
                break;
            }
        }
        if (!aqiObj && indexes.length > 0) {
            aqiObj = indexes[0];
        }

        var aqiValue = aqiObj ? (aqiObj.aqi || aqiObj.aqiDisplay || 0) : 0;
        var aqiNum = parseInt(aqiValue, 10) || 0;
        var category = (aqiObj && aqiObj.category) ? aqiObj.category : getAqiCategory(aqiNum);
        var dominantPollutant = (aqiObj && aqiObj.dominantPollutant) ? aqiObj.dominantPollutant : '';
        var color = (aqiObj && aqiObj.color) ? aqiObj.color : null;
        var aqiColor = color
            ? 'rgba(' + Math.round((color.red || 0) * 255) + ',' + Math.round((color.green || 0) * 255) + ',' + Math.round((color.blue || 0) * 255) + ',1)'
            : getAqiColor(aqiNum);

        // Pollutant display names
        var pollutantNames = {
            'pm25': 'PM2.5',
            'pm10': 'PM10',
            'o3': 'Ozone (O3)',
            'no2': 'Nitrogen Dioxide (NO2)',
            'so2': 'Sulfur Dioxide (SO2)',
            'co': 'Carbon Monoxide (CO)'
        };
        var pollutantDisplay = pollutantNames[dominantPollutant] || dominantPollutant || 'N/A';

        // Health recommendations
        var recommendations = data.healthRecommendations || {};
        var recText = recommendations.generalPopulation
            || recommendations.elderly
            || recommendations.lungDiseasePopulation
            || recommendations.heartDiseasePopulation
            || '';

        var html = '<div class="aqi-content">'
            + '<div class="display-title">Air Quality Index</div>'
            + '<div class="aqi-number" style="color:' + aqiColor + ';">' + aqiNum + '</div>'
            + '<div class="aqi-category" style="color:' + aqiColor + ';">' + escapeHtml(category) + '</div>'
            + '<div class="aqi-details">'
            + '<div class="aqi-detail-row">'
            + '<span class="label">Dominant Pollutant</span>'
            + '<span class="value">' + escapeHtml(pollutantDisplay) + '</span>'
            + '</div>';

        // Show individual pollutant indexes if available
        for (var j = 0; j < indexes.length; j++) {
            var idx = indexes[j];
            if (idx.code === 'uaqi') continue;
            var idxName = idx.displayName || idx.code || '';
            var idxVal = idx.aqi || idx.aqiDisplay || '';
            if (idxName && idxVal) {
                html += '<div class="aqi-detail-row">'
                    + '<span class="label">' + escapeHtml(idxName) + '</span>'
                    + '<span class="value">' + escapeHtml(String(idxVal)) + '</span>'
                    + '</div>';
            }
        }

        html += '</div>';

        // Health recommendation
        if (recText) {
            // Truncate long recommendations
            var truncated = recText.length > 200 ? recText.substring(0, 197) + '...' : recText;
            html += '<div class="aqi-recommendation">' + escapeHtml(truncated) + '</div>';
        }

        html += '</div>';
        return html;
    }

    function createAirQualityDisplay() {
        var display = document.createElement('div');
        display.id = 'air-quality-html';
        display.className = 'weather-display displays-ext';
        display.style.display = 'none';
        display.innerHTML = buildDisplayHeader('Air\nQuality', true)
            + '<div class="main has-box air-quality">'
            + '<div class="air-quality-content">'
            + '<div class="display-no-data">Loading air quality data...</div>'
            + '</div></div>';
        return display;
    }

    function updateAirQuality() {
        var contentEl = document.querySelector('#air-quality-html .air-quality-content');
        if (!contentEl) return;

        var latLon = getUserLatLon();
        if (!latLon) {
            contentEl.innerHTML = '<div class="display-no-data">Location not available.</div>';
            return;
        }

        fetchAirQuality(latLon.lat, latLon.lon, function (data) {
            if (contentEl) {
                contentEl.innerHTML = buildAirQualityContent(data);
            }
        });
    }

    // ── 2. Pollen Display ────────────────────────────────────────────────────

    // Pollen API removed entirely — Google's Pollen Forecast endpoint is paid
    // ($5/1000 lookups) and there's no FOSS-friendly free alternative. This
    // function is intentionally a no-op so any caller gets null and renders
    // the "no data" state without ever hitting the network.
    function fetchPollen(lat, lon, callback) {
        callback(null);
    }

    function getPollenIndexClass(indexValue) {
        if (indexValue <= 1) return 'pollen-index-low';
        if (indexValue <= 2) return 'pollen-index-med';
        if (indexValue <= 3) return 'pollen-index-high';
        return 'pollen-index-vhigh';
    }

    function getPollenLevelText(indexInfo) {
        // The API provides category and indexDescription
        if (indexInfo && indexInfo.category) return indexInfo.category;
        if (indexInfo && indexInfo.value !== undefined) {
            var v = indexInfo.value;
            if (v === 0) return 'None';
            if (v === 1) return 'Very Low';
            if (v === 2) return 'Low';
            if (v === 3) return 'Moderate';
            if (v === 4) return 'High';
            return 'Very High';
        }
        return 'N/A';
    }

    function buildPollenContent(data) {
        if (!data) {
            return '<div class="display-no-data">Pollen data is currently unavailable.</div>';
        }

        var dailyInfo = data.dailyInfo || [];
        if (dailyInfo.length === 0) {
            return '<div class="display-no-data">No pollen forecast available for today.</div>';
        }

        var today = dailyInfo[0];
        var pollenTypes = today.pollenTypeInfo || [];

        if (pollenTypes.length === 0) {
            return '<div class="display-no-data">No pollen type data available for today.</div>';
        }

        var dateObj = today.date || {};
        var dateStr = '';
        if (dateObj.month && dateObj.day && dateObj.year) {
            var months = ['January', 'February', 'March', 'April', 'May', 'June',
                'July', 'August', 'September', 'October', 'November', 'December'];
            dateStr = months[dateObj.month - 1] + ' ' + dateObj.day + ', ' + dateObj.year;
        }

        var html = '<div class="pollen-content">'
            + '<div class="display-title">Pollen Forecast</div>';
        if (dateStr) {
            html += '<div class="display-subtitle">' + dateStr + '</div>';
        }
        html += '<div class="pollen-types">';

        // Preferred order: Tree, Grass, Weed
        var order = ['TREE', 'GRASS', 'WEED'];
        var sorted = [];
        for (var o = 0; o < order.length; o++) {
            for (var p = 0; p < pollenTypes.length; p++) {
                if (pollenTypes[p].code === order[o]) {
                    sorted.push(pollenTypes[p]);
                    break;
                }
            }
        }
        // Add any remaining types not in preferred order
        for (var q = 0; q < pollenTypes.length; q++) {
            var found = false;
            for (var s = 0; s < sorted.length; s++) {
                if (sorted[s].code === pollenTypes[q].code) { found = true; break; }
            }
            if (!found) sorted.push(pollenTypes[q]);
        }

        for (var t = 0; t < sorted.length; t++) {
            var pt = sorted[t];
            var displayName = pt.displayName || pt.code || 'Unknown';

            // Index info
            var indexInfo = pt.indexInfo || {};
            var indexValue = (indexInfo.value !== undefined) ? indexInfo.value : -1;
            var indexClass = (indexValue >= 0) ? getPollenIndexClass(indexValue) : '';
            var levelText = getPollenLevelText(indexInfo);
            var indexDisplay = (indexValue >= 0) ? String(indexValue) : '--';
            var description = (indexInfo.indexDescription) ? indexInfo.indexDescription : '';

            // Plant info — list contributing plants
            var plantInfo = pt.plantInfo || [];
            var plantNames = [];
            for (var pi = 0; pi < plantInfo.length; pi++) {
                var plant = plantInfo[pi];
                var pName = plant.displayName || plant.code || '';
                if (pName) {
                    var pIndex = (plant.indexInfo && plant.indexInfo.value !== undefined)
                        ? ' (' + plant.indexInfo.value + ')'
                        : '';
                    plantNames.push(pName + pIndex);
                }
            }

            // Border color based on severity
            var borderColors = {
                'pollen-index-low': '#66ff66',
                'pollen-index-med': '#ffff00',
                'pollen-index-high': '#ff9900',
                'pollen-index-vhigh': '#ff3333'
            };
            var borderColor = borderColors[indexClass] || '#00e5ff';

            html += '<div class="pollen-type-card" style="border-left-color:' + borderColor + ';">'
                + '<div class="pollen-type-header">'
                + '<span class="pollen-type-name">' + escapeHtml(displayName) + '</span>'
                + '<span class="pollen-type-index ' + indexClass + '">' + indexDisplay + '</span>'
                + '</div>'
                + '<div class="pollen-type-level">' + escapeHtml(levelText) + '</div>';

            if (description) {
                html += '<div class="pollen-type-desc">' + escapeHtml(description) + '</div>';
            }

            if (plantNames.length > 0) {
                html += '<div class="pollen-plants">' + escapeHtml(plantNames.join(', ')) + '</div>';
            }

            html += '</div>';
        }

        html += '</div></div>';
        return html;
    }

    function createPollenDisplay() {
        var display = document.createElement('div');
        display.id = 'pollen-html';
        display.className = 'weather-display displays-ext';
        display.style.display = 'none';
        display.innerHTML = buildDisplayHeader('Pollen\nForecast', true)
            + '<div class="main has-box pollen">'
            + '<div class="pollen-display-content">'
            + '<div class="display-no-data">Loading pollen data...</div>'
            + '</div></div>';
        return display;
    }

    function updatePollen() {
        var contentEl = document.querySelector('#pollen-html .pollen-display-content');
        if (!contentEl) return;

        var latLon = getUserLatLon();
        if (!latLon) {
            contentEl.innerHTML = '<div class="display-no-data">Location not available.</div>';
            return;
        }

        fetchPollen(latLon.lat, latLon.lon, function (data) {
            if (contentEl) {
                contentEl.innerHTML = buildPollenContent(data);
            }
        });
    }

    // ── 3. Traffic Map Display ───────────────────────────────────────────────

    function buildTrafficMapUrl(lat, lon) {
        var apiKey = readGoogleApiKey();
        if (!apiKey || getMapAssetMode() !== 'api') {
            return null;
        }

        return 'https://maps.googleapis.com/maps/api/staticmap'
            + '?center=' + lat + ',' + lon
            + '&zoom=12'
            + '&size=640x480'
            + '&maptype=roadmap'
            + '&style=feature:all|element:geometry|color:0x242f3e'
            + '&style=feature:road|element:geometry|color:0x38414e'
            + '&style=feature:water|element:geometry|color:0x17263c'
            + '&style=feature:all|element:labels.text.fill|color:0x746855'
            + '&key=' + apiKey;
    }

    function buildTrafficMapContent(mapUrl) {
        if (!mapUrl) {
            if (getMapAssetMode() !== 'api') {
                return '<div class="display-no-data">Switch Map Assets to Google Static API to enable this map.</div>';
            }
            if (!readGoogleApiKey()) {
                return '<div class="display-no-data">Set a Google API key to enable the traffic map.</div>';
            }
            return '<div class="display-no-data">Traffic map is currently unavailable.</div>';
        }

        var html = '<div class="traffic-map-content">'
            + '<img src="' + escapeHtml(mapUrl) + '" alt="Local Traffic Map">'
            + '</div>'
            + '<div class="traffic-map-caption">Local Area Map</div>';
        return html;
    }

    function createTrafficMapDisplay() {
        var display = document.createElement('div');
        display.id = 'traffic-map-html';
        display.className = 'weather-display displays-ext';
        display.style.display = 'none';
        display.innerHTML = buildDisplayHeader('Local\nTraffic', true)
            + '<div class="main has-scroll traffic-map">'
            + '<div class="traffic-map-display-content">'
            + '<div class="display-no-data">Loading traffic map...</div>'
            + '</div></div>';
        return display;
    }

    function updateTrafficMap() {
        var contentEl = document.querySelector('#traffic-map-html .traffic-map-display-content');
        if (!contentEl) return;

        var latLon = getUserLatLon();
        if (!latLon) {
            contentEl.innerHTML = '<div class="display-no-data">Location not available.</div>';
            return;
        }

        var now = Date.now();
        var cacheId = getMapAssetMode() + ':' + latLon.lat.toFixed(3) + ':' + latLon.lon.toFixed(3);
        if (trafficMapCache.url && trafficMapCache.cacheId === cacheId
            && (now - trafficMapCache.lastFetch) < trafficMapCache.fetchInterval) {
            contentEl.innerHTML = buildTrafficMapContent(trafficMapCache.url);
            return;
        }

        var mapUrl = buildTrafficMapUrl(latLon.lat, latLon.lon);
        if (mapUrl) {
            mapUrl = cacheRemoteMap(mapUrl, 'traffic-map-' + cacheId);
        }
        trafficMapCache.url = mapUrl;
        trafficMapCache.cacheId = cacheId;
        trafficMapCache.lastFetch = now;
        contentEl.innerHTML = buildTrafficMapContent(mapUrl);
    }

    // ── TTS Card Entries ─────────────────────────────────────────────────────

    var displaysTtsCards = {
        'air-quality-html': {
            ready: '.aqi-number',
            build: function (el) {
                var num = el.querySelector('.aqi-number');
                var cat = el.querySelector('.aqi-category');
                var aqiVal = num ? num.textContent.trim() : '';
                var catVal = cat ? cat.textContent.trim() : '';
                if (!aqiVal) return '';
                return 'The air quality index is ' + aqiVal + ', ' + catVal;
            }
        },
        'pollen-html': {
            ready: '.pollen-type-card',
            build: function (el) {
                var cards = el.querySelectorAll('.pollen-type-card');
                if (!cards.length) return 'Pollen forecast';
                var parts = [];
                for (var i = 0; i < cards.length; i++) {
                    var name = cards[i].querySelector('.pollen-type-name');
                    var level = cards[i].querySelector('.pollen-type-level');
                    if (name && level) {
                        parts.push(name.textContent.trim() + ' pollen is ' + level.textContent.trim());
                    }
                }
                return parts.length ? 'Pollen forecast. ' + parts.join('. ') : 'Pollen forecast';
            }
        },
        'traffic-map-html': {
            ready: null,
            build: function () {
                var loc = document.querySelector('#current-weather-html .location');
                var city = loc ? loc.textContent.trim() : '';
                return city ? 'Local area map for ' + city : 'Local area map';
            }
        }
    };

    // ── Initialization ───────────────────────────────────────────────────────

    function initDisplays() {
        var container = document.getElementById('container');
        if (!container) {
            console.warn('[displays] #container not found, deferring');
            return;
        }

        console.log('[displays] Initializing extended display screens');

        // Inject CSS
        injectDisplaysCSS();

        // Create and inject displays
        var airQuality = createAirQualityDisplay();
        var pollen = createPollenDisplay();
        var trafficMap = createTrafficMapDisplay();

        // Start hidden
        airQuality.style.display = 'none';
        pollen.style.display = 'none';
        trafficMap.style.display = 'none';

        container.appendChild(airQuality);
        container.appendChild(pollen);
        container.appendChild(trafficMap);

        console.log('[displays] Injected: air-quality-html, pollen-html, traffic-map-html');

        // Initial data fetch
        updateAirQuality();
        updatePollen();
        updateTrafficMap();

        // Merge TTS cards into the main ttsCards if customize.js exposes them
        // Otherwise overlay.js can read window.displaysTtsCards
        if (window.ttsCards) {
            for (var key in displaysTtsCards) {
                if (displaysTtsCards.hasOwnProperty(key)) {
                    window.ttsCards[key] = displaysTtsCards[key];
                }
            }
        }

        // Periodic refresh every 10 minutes
        setInterval(function () {
            updateAirQuality();
            updatePollen();
            updateTrafficMap();
        }, 600000);

        console.log('[displays] Extended displays initialized (hidden — use scheduler to show)');
    }

    // Expose for overlay.js or other callers
    window.initDisplays = initDisplays;
    window.displaysTtsCards = displaysTtsCards;
    window.refreshTrafficMapDisplay = function () {
        trafficMapCache.url = null;
        trafficMapCache.cacheId = null;
        trafficMapCache.lastFetch = 0;
        updateTrafficMap();
    };
})();
