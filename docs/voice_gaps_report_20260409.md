# Voice clip gap report — generated 2026-04-09

Scope: read-only audit of the OT8 / RetroWeather concatenative TTS pipeline.
Source files:

- `/home/reaver/Documents/GitHub/frameo_mod/src/retroweather/app/src/main/java/com/weatherstartv/LocationBridge.kt` (parser `textToClipKeys`, lines 273–530)
- `/home/reaver/Documents/GitHub/frameo_mod/src/retroweather/app/src/main/assets/customize.js` (`ttsCards`, `_ot8Speak`, `getTtsCity`)
- `/home/reaver/Documents/GitHub/frameo_mod/src/retroweather/app/src/main/assets/displays.js` (`displaysTtsCards`)
- `/home/reaver/Documents/GitHub/frameo_mod/src/retroweather/app/src/main/assets/voice/**`

---

## 1. Existing clip inventory

```
voice/
├── city/            ~100 files   <slug>.mp3                  (e.g. albuquerque, new_york, key_west)
├── city_in/         ~100 files   <slug>.mp3                  ("in Albuquerque")
├── condition/        28 files    <slug>.mp3                  see §3.3
├── connector/        10 files    including, stations_reporting,
│                                 sunrise_at_{1,2}, sunset_at_{1,2},
│                                 with_avg_temp_{1,2}, for_surrounding_{1,2}
├── day/              ~21 files   monday..sunday, today, tonight, tomorrow,
│                                 monday_{1,2,3}..thursday_{1,2} (variants)
├── high/             ~141 files  0..140 integers (NO negatives)
├── low/              ~141 files  -40..-1, 0..100 (no 101+; slight gaps noted)
├── obs_count/         20 files   1..20
├── state/             11 files   arizona, california, colorado, florida,
│                                 kansas, nevada, new_mexico, oklahoma,
│                                 texas, utah, (+ 1)
├── temp/             ~181 files  -40..140 integers (complete)
├── template/           5 files   booting_{1,2,3}, on_the_8s_{1,2}
├── time/              26 files   1_am..12_am, 1_pm..12_pm, noon, midnight
└── transition/        57 files   see §2 for full list of keys
```

Transition clips present (base names, `_1/_2/_3` variants count as one):
`almanac_intro`, `aqi_intro`, `current_intro`, `extended_cont`, `extended_intro`,
`forecast_intro`, `forecast_today`, `forecast_tonight`, `hazard_intro`,
`hourly_graph`, `hourly_intro`, `observations_intro`, `pollen_intro`,
`radar_for`, `radar_intro`, `regional_intro`, `spc_intro`, `traffic_intro`,
`travel_intro`.

Directories that **do not exist at all**:
`aqi/`, `pollen/`, `hazard/`, `number/`, `unit/`, `forecast_body/`.

---

## 2. Clip keys the bridge can emit

Authoritative mapping from `LocationBridge.kt textToClipKeys` + `parseForecastBody`.

### 2.1 Currently / Current conditions
Trigger: `"Currently N degrees and <cond> in <city>"` (built by
`current-weather-html` card at `customize.js:641`).
Emits:
- `transition/current_intro`
- `city_in/<city_slug>`  (lowercased, `.` stripped, spaces → `_`)
- `temp/<N>` (int, -50..130 range plausible)
- `condition/<cond_slug>` — **raw lowercased DOM text**, no whitelist

### 2.2 Extended forecast
Trigger: `"Extended forecast. <Day>, <cond>, high N, low N. ..."` or
`"And continuing. ..."` (`extended-forecast-html` card, `customize.js:668`).
Emits, for each matched day segment:
- `transition/extended_intro` OR `transition/extended_cont`
- `day/<dayname>` — one of `monday..sunday`, `today`, `tonight`, `tomorrow`, `this_afternoon`
- `condition/<cond_slug>` — whatever text the DOM shows between day and "high"
- `high/<N>`
- `low/<N>`

### 2.3 Radar
- `"Your local doppler radar for <city>"` →
  `transition/radar_for` + `city/<slug>`
- Anything containing `"doppler radar"` → `transition/radar_intro`
- `"Advanced radar for <city>"` (`advanced-map-html` card) →
  `transition/advanced_radar` + `city/<slug>`

### 2.4 Latest observations
Trigger: `"Latest observations. N stations reporting, including <city>, with an average temperature of M for the surrounding area"`.
Emits:
- `transition/observations_intro`
- `obs_count/<N>` (N = station count)
- `connector/including`
- `city/<slug>`
- `connector/with_avg_temp`
- `temp/<M>`
- `connector/for_surrounding`

### 2.5 Local forecast
Trigger: `"Local forecast. <NWS body text>"` (`local-forecast-html`).
Emits:
- `transition/forecast_today` or `transition/forecast_tonight` (hour-based)
- Then `parseForecastBody()`:
  - `condition/<slug>` — first match from: `sunny, mostly_sunny, partly_cloudy, mostly_cloudy, cloudy, overcast, clear, rain, showers, snow, thunderstorms, fog, scattered_showers, scattered_rain, scattered_thunderstorms, freezing_rain, sleet, windy, breezy`
  - `forecast_body/highs_near` + `temp/<N>`
  - `forecast_body/lows_near` + `temp/<N>`
  - `forecast_body/chance_of_rain` | `chance_of_snow` | `chance_of_thunderstorms` + `number/<pct>` + `unit/percent`
  - `forecast_body/winds_from` (wind direction/speed clips not emitted — TODO in code)

### 2.6 Other simple transitions
- `"Your hourly"` → `transition/hourly_intro`
- `"Hourly temperature"` → `transition/hourly_graph`
- `"Regional"` → `transition/regional_intro`
- `"The travel"` → `transition/travel_intro`
- `"Storm prediction"` → `transition/spc_intro`
- `"Live webcam from <city>"` → `transition/webcam_intro` + `city/<slug>`

### 2.7 Air quality
Trigger: `"The air quality index is <N>, <category>"` (`displays.js` pollen/aqi cards).
Emits:
- `transition/aqi_intro`
- `aqi/<category>` — category is lowercased text from DOM (typical: `good`, `moderate`, `unhealthy_for_sensitive_groups`, `unhealthy`, `very_unhealthy`, `hazardous`)
- `connector/aqi_value`
- `number/<N>`

### 2.8 Pollen
Trigger: `"Pollen forecast. Tree pollen is high. Grass pollen is low..."`.
Emits, per match:
- `transition/pollen_intro`
- `pollen/<type>` — `tree`, `grass`, `weed`, `mold`, `ragweed`, `birch`, `oak`, etc.
- `pollen/is_<level>` — `is_low`, `is_moderate`, `is_high`, `is_very_high`, `is_extreme`

### 2.9 Almanac
Trigger: `"The almanac. Sunrise at H:MM, sunset at H:MM"` (`almanac-html`).
Emits:
- `transition/almanac_intro`
- `connector/sunrise_at`
- `time/<H>_am|pm` OR `time/noon` OR `time/midnight`
- `connector/sunset_at`
- `time/<H>_am|pm`

### 2.10 Hazards / EAS
Trigger: `"Weather alert. <alert type>. ..."` (`hazards-html` card and
EAS overlay card, `customize.js:3329`, `3530`).
Emits:
- `transition/hazard_intro`
- `hazard/<alert_type_slug>` — e.g. `tornado_warning`, `severe_thunderstorm_warning`, `flash_flood_warning`, `hurricane_warning`, `storm_surge_warning`, `tsunami_warning`, `extreme_wind_warning` (from `easState.severeEvents`), plus any NWS alert the `.hazard-text` DOM carries (`winter_storm_warning`, `heat_advisory`, etc.)
- `connector/for_area`

### 2.11 Templates
- `"Booting"` → `template/booting`
- `"Now it's time"` → `template/on_the_8s`
- `"Alarm"` → `template/alarm`
- `"Snoozed"` → `template/snooze`

---

## 3. Gaps — bridge can request, file does NOT exist

### 3.1 Whole directories that are missing
These categories are referenced by the parser but the folders don't exist at all:

| Key prefix | Used by | Status |
|---|---|---|
| `aqi/*` | §2.7 air quality | **missing directory** — every category gap |
| `pollen/*` | §2.8 pollen | **missing directory** |
| `hazard/*` | §2.10 weather alerts | **missing directory** |
| `number/*` | §2.5 forecast %, §2.7 AQI value | **missing directory** |
| `unit/percent` | §2.5 chance-of | **missing directory** |
| `forecast_body/*` | §2.5 forecast body | **missing directory** |
| `template/alarm.mp3`, `template/snooze.mp3` | §2.11 alarm flow | **missing** (only `booting_*`, `on_the_8s_*` exist) |

### 3.2 `connector/` — missing keys referenced by parser
Parser asks for bare names; files on disk have `_1`/`_2` variants.
`VocalLocalService` is expected to pick a random variant when the bare key is given (confirm in `VocalLocalService.kt`), but these bare keys are **not present** and no variant exists:

- `connector/aqi_value` — referenced by §2.7, **no file**
- `connector/for_area` — referenced by §2.10, **no file**

Present-but-only-as-variants (bridge asks bare `<name>`, files are `<name>_1.mp3` etc.):
`sunrise_at`, `sunset_at`, `with_avg_temp`, `for_surrounding`.
If the loader does not strip the suffix, these are also functional gaps.
(`connector/including` and `connector/stations_reporting` exist as exact base names.)

### 3.3 `transition/` — bare keys vs. variants
Every transition file is named `<base>_<N>.mp3`. The parser emits bare `<base>` keys
(e.g. `transition/current_intro`). Same random-variant assumption applies.
Also:

- `transition/webcam_intro` — **missing** (bridge adds it at line 373; no file)
- `transition/advanced_radar` — **missing** (bridge adds it at line 364; no file)
- `transition/almanac_intro` — exists (variants 1–3)

### 3.4 `condition/` — clip list vs. what parser may emit
Files on disk (28):
`breezy, clear, cloudy, dust, fair, fog, freezing_rain, haze, heavy_rain, heavy_snow, light_rain, light_snow, mostly_clear, mostly_cloudy, mostly_sunny, overcast, partly_cloudy, rain, scattered_rain, scattered_showers, scattered_thunderstorms, showers, showers_tstorms, sleet, snow, sunny, thunderstorms, windy`.

`parseForecastBody` dictionary is a **subset** → safe.
BUT §2.1 and §2.2 pass the raw DOM text through `.lowercase().replace(...)`.
NWS/ws4kp condition strings that can appear and have **no matching clip**:

- `isolated_thunderstorms`, `isolated_showers`, `isolated_rain`
- `slight_chance_rain`, `slight_chance_snow`, `chance_rain`, `chance_snow`,
  `chance_thunderstorms`, `chance_showers`
- `areas_of_fog`, `patchy_fog`, `dense_fog`, `freezing_fog`
- `drizzle`, `light_drizzle`, `freezing_drizzle`
- `wintry_mix`, `flurries`, `snow_showers`, `blowing_snow`, `blizzard`
- `tornado`, `hurricane`, `tropical_storm`
- `smoke`, `volcanic_ash`
- `hot`, `cold`
- Any condition with `and_` joining, e.g. `sunny_and_breezy`
- Night variants: `clear_night`, `partly_cloudy_night` (ws4kp sometimes emits "Mostly Clear", "Mostly Cloudy and Breezy" etc.)

### 3.5 `city/` and `city_in/` — slug gaps
Present: ~100 cities each (US state capitals + major metros + New Mexico regional focus: alamogordo, belen, bernalillo, carlsbad, clovis, corrales, deming, el_paso, espanola, farmington, gallup, hobbs, las_cruces, los_alamos, los_lunas, rio_rancho, roswell, ruidoso, santa_fe, silver_city, socorro, taos). One city (wichita) exists in `city_in/` but **not in `city/`**. Spot-check shows parity otherwise.

`getTtsCity()` returns **whatever ws4kp's `#current-weather-html .location` shows**, stripped of `, XX Airport` and everything after the first comma. There is no whitelist. Any city not in the bundled list will fall through to the missing-file branch. Example real-world fallthroughs likely on the test device:

- `double_eagle_ii`, `sunport`, `abq_intl_sunport` (station-name artifacts if the strip regex misses)
- `rio_rancho_estates`, `north_valley`, `south_valley` (ABQ suburbs)
- Any city with diacritics/apostrophes normalized differently (e.g. `coeur_dalene`)
- Small towns outside the 100-city set

A whitelist/fallback (fall back to `state/<state>` or a generic "in your area" clip) does not exist.

### 3.6 `day/` — parser can emit keys with no clip
`day_pattern` regex captures `"This Afternoon"` → `this_afternoon`; **no file**.
Variants on disk end at `thursday_2` — `friday_1..3`, `saturday_1..3`, `sunday_1..3`, `today_1..3`, `tonight_1..3`, `tomorrow_1..3` are missing. The bare `friday.mp3` etc. exist, but the variant system (if used) is incomplete.

### 3.7 `high/` — negative numbers missing
Parser: `high/$hi` where `hi.toIntOrNull()`, negative temps supported by regex.
Files: `high/0.mp3` .. `high/140.mp3`. **All negative highs missing**
(`high/-1` through `high/-40` plausible in winter). ws4kp extended forecast can show negative highs in Arctic/upper-Midwest winters.

### 3.8 `low/` — range gaps
Files: `low/-40.mp3`..`low/-1.mp3`, `low/0.mp3`..`low/100.mp3`.
Missing: `low/101.mp3`..`low/140.mp3` (unlikely but possible in Death Valley / Middle East).
Extreme polar lows below -40 also missing.

### 3.9 `temp/` — complete
`temp/-40.mp3` through `temp/140.mp3` all verified. No gaps in that range.
Parser range hint in source is "-50 to 130" — if a value outside -40..140 appears, it's missing (e.g. `temp/-41..-50`, `temp/141`).

### 3.10 `obs_count/` — upper limit
Present: `1..20`. Parser emits whatever `\d+` matches in `"N stations reporting"`.
Realistic max from NWS regional observation pages can exceed 20 (30+ stations).
Missing: `obs_count/21..~50`.

### 3.11 `state/` — incomplete
Only 11 states present (sw US focus + a few). `state/<slug>` is not currently
referenced by any parser branch, so no live gap, but it's half-built infrastructure.

### 3.12 `time/` — complete for whole hours
Covers `1_am..12_pm`, `noon`, `midnight`. `parseTimeToClipKey()` rounds to the hour
(doesn't use minutes), so no minute-level gap. But there is **no handling of
explicit minute announcement** — the almanac effectively says "Sunrise at 6 AM"
even when the sun rises at 6:34. This is a loss of precision, not a missing file.

---

## 4. Gaps — JS speaks English, bridge has no parser

These `ttsCards.build()` returns feed `_ot8Speak`/`Android.speak`, but
`textToClipKeys` has **no matching `when` branch**, so `VocalLocalService` is
called with an empty clip list and the TTS falls through to eSpeak (or silence).

| ttsCard | Text returned | Parser branch? |
|---|---|---|
| `hourly-html` | `"Your hourly forecast"` | Matches `"Your hourly"` ✓ |
| `hourly-graph-html` | `"Hourly temperature graph"` | Matches `"Hourly temperature"` ✓ |
| `regional-forecast-html` | `"Regional observations"` | Matches `"Regional"` ✓ |
| `travel-html` | `"The travel forecast"` | Matches `"The travel"` ✓ |
| `spc-outlook-html` | `"Storm prediction center outlook"` | Matches `"Storm prediction"` ✓ |
| `radar-html` | `"Your local doppler radar for <city>"` or `"Local doppler radar"` | Only first form matches cleanly |
| **`traffic-map-html`** (displays.js) | `"Local area map for <city>"` | **NO branch** — falls through. A `transition/traffic_intro` clip exists but is never triggered. |
| **`eas-alert`** card | `"Weather alert. <event>. <headline>"` | Parser grabs event type but **stops at first period** — full headline body is discarded. No extraction of expiration, polygon, or counties. |
| **EAS overlay _ot8Speak** (line 3329) | `"Emergency alert. <event>. <headline>"` | Starts with **"Emergency alert"** — `textToClipKeys` has NO branch for this prefix. **Silent unless eSpeak fallback.** Bridge only knows `"Weather alert"`. |
| Webcam overlay | `"Live webcam from <city>"` | Bridge has branch, but `transition/webcam_intro` file **missing** (§3.3). |
| Advanced radar (`advanced-map-html`) | `"Advanced radar for <city>"` | Bridge has branch, but `transition/advanced_radar` file **missing** (§3.3). |
| Alarm (`_ot8Speak('Alarm. ' + label)`) line 1575 | `"Alarm. <label or 'It is HH:MM'>"` | Bridge matches `"Alarm"` → `template/alarm` (**file missing**, §3.1). Label/time never spoken. |
| Snooze (`_ot8Speak('Snoozed for 5 minutes')`) line 1627 | `"Snoozed for 5 minutes"` | Matches `"Snoozed"` → `template/snooze` (**file missing**). |
| Boot (`_ot8Speak('Booting')`) | `"Booting"` | Matches → `template/booting_{1,2,3}` ✓ |

Inside `local-forecast-html`:
- Only the **first sentence** (up to 120 chars) is spoken; the NWS forecast body typically has 3–6 sentences. All after the first period are discarded before the bridge ever sees them.

Inside `extended-forecast-html`:
- Works per day, but the `_pageCount` deduper means **page 2 is only read once per app session**. Re-visits are silent.

Inside `current-weather-html`:
- If `cond` contains punctuation the regex can't tolerate (e.g. `"Light Rain / Fog"` → becomes `"light_rain___fog"` then `/` → `_`, so `light_rain__fog`), the file lookup will fail. See §3.4.

---

## 5. Long-form text not yet in the TTS pipeline

Weather/feed text with **no `ttsCards` entry** (never speaks at all):

| Source | Where | Currently speakable? |
|---|---|---|
| **Full local-forecast body** (3–6 sentences) | `#local-forecast-html .forecast .text` | Only first sentence, rest dropped in JS builder |
| **Full hazard body** (NWS description + instruction) | `#hazards-html .hazard .hazard-text` | Only first sentence |
| **SPC outlook risk level** ("Slight Risk", "Enhanced", "Moderate", "High") and description | `#spc-outlook-html` | Generic `"Storm prediction center outlook"` only |
| **Travel forecast city list + conditions** | `#travel-html .travel-row` rows | Generic `"The travel forecast"` only; no per-city reading |
| **Regional forecast city/temp grid** | `#regional-forecast-html .location` rows | Generic `"Regional observations"` only |
| **Hourly forecast details** (hour-by-hour temp + condition) | `#hourly-html .hourly-row` rows | Generic `"Your hourly forecast"` only |
| **Hourly temperature graph** (high/low points) | `#hourly-graph-html` | Generic label only |
| **Almanac moon phase**, next full/new moon, day length, % illuminated | `#almanac-html .moon-phase` etc. | Not read — only sunrise/sunset |
| **Record temps display** (classic TWC display initialised via `initClassicDisplays`) | custom display | **No ttsCards entry** |
| **Current temps display** (classic) | custom display | **No ttsCards entry** |
| **Trivia display** | custom display | **No ttsCards entry** — each trivia string (~80 strings in customize.js ~line 2500+) silent |
| **Weather ticker marquee** (bottom bar) | `initWeatherTicker()` | **Not in ttsCards** — intentional (continuous scroll) |
| **Kagi RSS / news feed** (if present) | customize.js | **No ttsCards entry found** (grep for "kagi" would confirm; not encountered in the sections audited) |
| **EAS overlay headline + counties + expires** | `showEasAlert` | Only the event name + truncated headline spoken; expiration/county list discarded |
| **Traffic map overlay** | `traffic-map-html` | Builder returns text but parser has no branch (§4) |

---

## 6. Recommended next steps (prioritised)

**Tier 1 — silent screens that pretend to work (biggest UX hit)**

1. **Record clips for the missing directories** the parser already tries to use:
   - `aqi/{good, moderate, unhealthy_for_sensitive_groups, unhealthy, very_unhealthy, hazardous}`
   - `pollen/{tree, grass, weed, mold, ragweed}` and `pollen/is_{low, moderate, high, very_high, extreme}`
   - `hazard/{tornado_warning, severe_thunderstorm_warning, flash_flood_warning, hurricane_warning, storm_surge_warning, tsunami_warning, extreme_wind_warning, winter_storm_warning, winter_weather_advisory, heat_advisory, wind_advisory, dense_fog_advisory, red_flag_warning, freeze_warning, frost_advisory, flood_watch, severe_thunderstorm_watch, tornado_watch}`
   - `number/0..100` (covers AQI + percent)
   - `unit/percent`
   - `forecast_body/{highs_near, lows_near, chance_of_rain, chance_of_snow, chance_of_thunderstorms, winds_from}`
   - `connector/{aqi_value, for_area}`
   - `template/{alarm, snooze}`
   - `transition/{webcam_intro, advanced_radar}` (+ variants for consistency)

2. **Fix the EAS voice divergence**: either
   - add a `t.startsWith("Emergency alert")` branch to `textToClipKeys` (mirrors the Weather-alert branch), OR
   - change `showEasAlert` line 3329 to emit `"Weather alert. ..."` instead of `"Emergency alert. ..."`. The second option is a one-line JS fix.

3. **Add a `traffic-map-html` branch** (`t.startsWith("Local area map")` → `transition/traffic_intro` + `city/<slug>`). The transition clip already exists; only the Kotlin branch is missing.

**Tier 2 — expanding the voice coverage on existing screens**

4. Fill in **`high/-1..-40`** (parity with `low/` negatives) so winter extended forecasts read cleanly in cold climates.

5. Fill in **`low/101..140`** and **`temp/141..150`** for edge-case summer extremes — low priority but cheap.

6. **Expand `condition/` with NWS day/night + qualifier variants**: minimally `isolated_thunderstorms`, `chance_rain`, `chance_snow`, `chance_thunderstorms`, `areas_of_fog`, `patchy_fog`, `drizzle`, `freezing_drizzle`, `wintry_mix`, `flurries`, `snow_showers`, `blowing_snow`, `blizzard`, `tornado`, `hurricane`, `tropical_storm`, `smoke`, `hot`, `cold`. Without these, the current-weather screen randomly falls silent in bad weather — exactly when the user wants it.

7. **Record `day/this_afternoon.mp3`** and fill missing variant sets
   (`friday_{1,2,3}`, `saturday_{1,2,3}`, `sunday_{1,2,3}`, `today_{1,2,3}`, `tonight_{1,2,3}`, `tomorrow_{1,2,3}`).

8. **Record `obs_count/21..40`** for regional pages that include more stations.

9. **Record missing `city/wichita.mp3`** (exists in `city_in/` only).

**Tier 3 — architectural / coverage improvements**

10. **Long-form NWS forecast body reading**: instead of speaking only the first sentence of `local-forecast-html`, chunk by sentence and feed each sentence through `parseForecastBody()`. Add clips for wind direction (`dir/<n|ne|...>`) and wind speed numbers (reuse `number/`).

11. **Hazard body reading**: same approach — speak headline + description. Requires a per-hazard vocabulary (actions like `seek_shelter`, `take_cover`, `until_midnight`).

12. **SPC outlook risk-level clips**: `spc/{general_thunderstorms, marginal, slight, enhanced, moderate, high}` + a `spc/no_risk` case.

13. **Classic display TTS**: add `ttsCards` entries for record-temps, current-temps, trivia. Trivia in particular is ~80 fixed strings — could be pre-baked as `trivia/1.mp3..80.mp3` rather than concatenative.

14. **City fallback**: when `city_in/<slug>.mp3` is absent, fall back to `connector/in_your_area.mp3` (not yet recorded) rather than dropping the clip silently.

15. **Minute-precision time clips**: record `minute/00..59` so the almanac can actually say "6:34 AM" instead of rounding to "6 AM". Optional but closes a noticeable polish gap.

16. **Whitelist resolver**: in `customize.js`, map `getTtsCity()` through a known-slugs list; if no match, fall back to a short geographic clip (`state/<s>` or a generic phrase) rather than letting the bridge request a missing file.

---
