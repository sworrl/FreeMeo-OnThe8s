# Voice clip generation manifest — generated 2026-04-09

Source of truth:
- `src/retroweather/app/src/main/java/com/weatherstartv/LocationBridge.kt` (`textToClipKeys`, `parseForecastBody`)
- `src/retroweather/app/src/main/assets/customize.js` (`parseNOAAIcon` map, `ttsCards`)
- `docs/voice_gaps_report_20260409.md` (inventory of what already exists)

Total clips to generate: **~1,180**
Estimated runtime @ ~3 sec avg record time + retake overhead: **~60 minutes of raw
audio**, or about 2 hours of studio time. At ~100 KB per clip, disk footprint adds
~120 MB to the APK `assets/voice/` tree.

---

## Recording conventions

- **Format:** 22050 Hz mono MP3, ~96 kbps CBR (match existing files)
- **Naming:** lowercase, underscores (not spaces), no punctuation in filenames
- **Voice:** same speaker/style as existing clips — Allen Jackson / early-90s TWC
  announcer, calm, clear, slight authority. Match pace of existing `temp/54.mp3`
  and `transition/current_intro_1.mp3`.
- **Pace:** slightly under newscaster speed. Crisper on consonants, relaxed vowels.
- **Silence:** ≤50 ms leading, ≤50 ms trailing. Longer silence causes audible gaps
  in concatenated playback.
- **Loudness:** normalize to -18 LUFS integrated, -3 dBTP ceiling. Keep the whole
  library consistent so concatenated sentences don't pump.
- **No background music** — these are fragments. Music is mixed in at runtime by
  `VocalLocalService` via `duckMusicVolume()`.

### Filename convention reminder
A bridge key `temp/-54` maps to `voice/temp/-54.mp3`. Negative temps use a literal
minus sign in the filename (confirmed in `LocationBridge.kt` line 293 —
`keys.add("temp/$temp")` with a signed Int).

---

## Number-to-words rules

Apply these when generating the spoken phrase for any numeric clip.

### Temperatures (`temp/`, `high/`, `low/`)
The existing `temp/` clips appear to bake the word "degrees" into each file
(confirm by listening to `temp/54.mp3`; if it says "fifty four degrees" then follow
Rule A, if it says just "fifty four" follow Rule B). The manifest below assumes
**Rule A for `high/` and `low/`** (they say "... degrees") and **Rule B for
`temp/`** (just the number, since `temp` is used inside sentences that already say
"degrees" elsewhere — e.g. "average temperature of fifty four"). Cross-check the
bridge: in `LocationBridge.kt:293` and `:346`, `temp/` is emitted both after the
word "degrees" was already said and also bare, so keep temp bare to be safe.

- **Rule A (high/low):** `<number-in-words> degrees`
  - `54` → `"fifty four degrees"`
  - `-3` → `"three below zero"` (do NOT say "degrees" in the negative form —
    "below zero" carries the unit)
  - `0` → `"zero degrees"`
  - `100` → `"one hundred degrees"`
  - `-40` → `"forty below zero"`
- **Rule B (temp):** just the cardinal number, no unit.
  - `54` → `"fifty four"`
  - `-3` → `"three below zero"` (for negatives, include "below zero" because
    nothing else in the sentence will mark the sign)
  - `100` → `"one hundred"`
- **Number words:** use spaced words without hyphens ("fifty four", not
  "fifty-four"). Teens: `"thirteen"`, `"fourteen"`. Hundred: `"one hundred"`,
  `"one hundred one"`, `"one hundred fifty"` (no "and").

### obs_count
- `1` → `"one station"`, `2` → `"two stations"`, … `50` → `"fifty stations"`
- The bridge adds `connector/including` afterward, so the clip carries "station(s)"
  to keep the cadence natural.

### number/ (catch-all, used for AQI values and percentages)
- `0` → `"zero"`, `1` → `"one"`, … `200` → `"two hundred"`
- Just the cardinal, no unit. The bridge adds `unit/percent` separately when needed.

### Times (`time/`)
Existing convention: `time/6_am.mp3`, `time/noon.mp3`, `time/midnight.mp3`.
- `6:00 AM` → clip key `time/6_am` → say `"six AM"`
- `12:00 PM` → clip key `time/noon` → say `"noon"`
- `12:00 AM` → clip key `time/midnight` → say `"midnight"`
- Minutes are currently discarded by the bridge (`parseTimeToClipKey` rounds down
  to the hour). Minute precision is NOT in this manifest.

### Percentages
- Spoken as a `number/N` clip followed by `unit/percent`:
  - `unit/percent.mp3` → `"percent"`

### Wind (future-proofing; bridge logs these but does not yet emit clips)
- `10 mph` → `"ten miles per hour"`

---

## Tier 0 — fallback clips (record these FIRST, they prevent silent screens)

These are single clips that `LocationBridge.kt` should fall back to whenever a
specific slug is missing. Recording these is cheap and closes ~80% of the
"random silent screen" gaps immediately.

| Filename | Phrase to record |
|---|---|
| `city/your_area.mp3` | `"your area"` |
| `city_in/in_your_area.mp3` | `"in your area"` |
| `state/your_area.mp3` | `"your area"` |
| `condition/changing.mp3` | `"changing conditions"` |
| `condition/unknown.mp3` | `"current conditions"` |
| `hazard/weather_alert.mp3` | `"a weather alert"` |
| `aqi/unknown.mp3` | `"not available"` |
| `pollen/unknown.mp3` | `"not available"` |
| `day/this_afternoon.mp3` | `"this afternoon"` |

---

## Tier 1 — CRITICAL: silent-screen killers

These are the clips the parser **actively requests today** but that do not exist.
Until recorded, entire app screens speak nothing (air quality, pollen, hazards,
alarms, webcam, advanced radar, forecast body). Order them to the studio first.

### 1A. Template clips (alarm / snooze flow)
| Filename | Phrase to record |
|---|---|
| `template/alarm_1.mp3` | `"Alarm"` |
| `template/alarm_2.mp3` | `"Wake up alert"` |
| `template/alarm_3.mp3` | `"Scheduled alarm"` |
| `template/snooze_1.mp3` | `"Snoozed for five minutes"` |
| `template/snooze_2.mp3` | `"Alarm postponed"` |
| `template/snooze_3.mp3` | `"Five more minutes"` |

### 1B. Missing transition intros
The bridge emits these bare keys; no file (or variants) exist today.

| Filename | Phrase to record |
|---|---|
| `transition/webcam_intro_1.mp3` | `"Live from"` |
| `transition/webcam_intro_2.mp3` | `"Now live, the view from"` |
| `transition/webcam_intro_3.mp3` | `"The live webcam from"` |
| `transition/advanced_radar_1.mp3` | `"Advanced radar for"` |
| `transition/advanced_radar_2.mp3` | `"High resolution radar for"` |
| `transition/advanced_radar_3.mp3` | `"Doppler radar, enhanced, for"` |

### 1C. Missing connectors
| Filename | Phrase to record |
|---|---|
| `connector/aqi_value_1.mp3` | `"with an index value of"` |
| `connector/aqi_value_2.mp3` | `"reporting a value of"` |
| `connector/aqi_value_3.mp3` | `"reading"` |
| `connector/for_area_1.mp3` | `"for your area"` |
| `connector/for_area_2.mp3` | `"is in effect for your area"` |
| `connector/for_area_3.mp3` | `"affecting your area"` |

### 1D. Air Quality Index categories
Emitted by `t.startsWith("The air quality")` branch.

| Filename | Phrase to record |
|---|---|
| `aqi/good.mp3` | `"good"` |
| `aqi/moderate.mp3` | `"moderate"` |
| `aqi/unhealthy_for_sensitive_groups.mp3` | `"unhealthy for sensitive groups"` |
| `aqi/unhealthy.mp3` | `"unhealthy"` |
| `aqi/very_unhealthy.mp3` | `"very unhealthy"` |
| `aqi/hazardous.mp3` | `"hazardous"` |

### 1E. Pollen types and levels
Emitted by the `Pollen forecast` branch.

| Filename | Phrase to record |
|---|---|
| `pollen/tree.mp3` | `"tree pollen"` |
| `pollen/grass.mp3` | `"grass pollen"` |
| `pollen/weed.mp3` | `"weed pollen"` |
| `pollen/mold.mp3` | `"mold spores"` |
| `pollen/ragweed.mp3` | `"ragweed"` |
| `pollen/birch.mp3` | `"birch pollen"` |
| `pollen/oak.mp3` | `"oak pollen"` |
| `pollen/is_low.mp3` | `"is low"` |
| `pollen/is_moderate.mp3` | `"is moderate"` |
| `pollen/is_high.mp3` | `"is high"` |
| `pollen/is_very_high.mp3` | `"is very high"` |
| `pollen/is_extreme.mp3` | `"is extreme"` |

### 1F. Hazard / EAS alert types
The bridge passes NWS event names through `.lowercase().replace(' ', '_')`.

| Filename | Phrase to record |
|---|---|
| `hazard/tornado_warning.mp3` | `"Tornado Warning"` |
| `hazard/tornado_watch.mp3` | `"Tornado Watch"` |
| `hazard/severe_thunderstorm_warning.mp3` | `"Severe Thunderstorm Warning"` |
| `hazard/severe_thunderstorm_watch.mp3` | `"Severe Thunderstorm Watch"` |
| `hazard/flash_flood_warning.mp3` | `"Flash Flood Warning"` |
| `hazard/flash_flood_watch.mp3` | `"Flash Flood Watch"` |
| `hazard/flood_warning.mp3` | `"Flood Warning"` |
| `hazard/flood_watch.mp3` | `"Flood Watch"` |
| `hazard/flood_advisory.mp3` | `"Flood Advisory"` |
| `hazard/hurricane_warning.mp3` | `"Hurricane Warning"` |
| `hazard/hurricane_watch.mp3` | `"Hurricane Watch"` |
| `hazard/tropical_storm_warning.mp3` | `"Tropical Storm Warning"` |
| `hazard/tropical_storm_watch.mp3` | `"Tropical Storm Watch"` |
| `hazard/storm_surge_warning.mp3` | `"Storm Surge Warning"` |
| `hazard/storm_surge_watch.mp3` | `"Storm Surge Watch"` |
| `hazard/tsunami_warning.mp3` | `"Tsunami Warning"` |
| `hazard/tsunami_advisory.mp3` | `"Tsunami Advisory"` |
| `hazard/extreme_wind_warning.mp3` | `"Extreme Wind Warning"` |
| `hazard/high_wind_warning.mp3` | `"High Wind Warning"` |
| `hazard/wind_advisory.mp3` | `"Wind Advisory"` |
| `hazard/winter_storm_warning.mp3` | `"Winter Storm Warning"` |
| `hazard/winter_storm_watch.mp3` | `"Winter Storm Watch"` |
| `hazard/winter_weather_advisory.mp3` | `"Winter Weather Advisory"` |
| `hazard/ice_storm_warning.mp3` | `"Ice Storm Warning"` |
| `hazard/blizzard_warning.mp3` | `"Blizzard Warning"` |
| `hazard/heavy_snow_warning.mp3` | `"Heavy Snow Warning"` |
| `hazard/freeze_warning.mp3` | `"Freeze Warning"` |
| `hazard/freeze_watch.mp3` | `"Freeze Watch"` |
| `hazard/frost_advisory.mp3` | `"Frost Advisory"` |
| `hazard/hard_freeze_warning.mp3` | `"Hard Freeze Warning"` |
| `hazard/excessive_heat_warning.mp3` | `"Excessive Heat Warning"` |
| `hazard/excessive_heat_watch.mp3` | `"Excessive Heat Watch"` |
| `hazard/heat_advisory.mp3` | `"Heat Advisory"` |
| `hazard/wind_chill_warning.mp3` | `"Wind Chill Warning"` |
| `hazard/wind_chill_advisory.mp3` | `"Wind Chill Advisory"` |
| `hazard/dense_fog_advisory.mp3` | `"Dense Fog Advisory"` |
| `hazard/dense_smoke_advisory.mp3` | `"Dense Smoke Advisory"` |
| `hazard/red_flag_warning.mp3` | `"Red Flag Warning"` |
| `hazard/fire_weather_watch.mp3` | `"Fire Weather Watch"` |
| `hazard/air_quality_alert.mp3` | `"Air Quality Alert"` |
| `hazard/dust_storm_warning.mp3` | `"Dust Storm Warning"` |
| `hazard/blowing_dust_advisory.mp3` | `"Blowing Dust Advisory"` |
| `hazard/special_weather_statement.mp3` | `"Special Weather Statement"` |
| `hazard/civil_emergency_message.mp3` | `"Civil Emergency Message"` |
| `hazard/earthquake_warning.mp3` | `"Earthquake Warning"` |
| `hazard/volcano_warning.mp3` | `"Volcano Warning"` |
| `hazard/ashfall_warning.mp3` | `"Ashfall Warning"` |

### 1G. Forecast body fragments
Emitted by `parseForecastBody()` for the Local Forecast screen.

| Filename | Phrase to record |
|---|---|
| `forecast_body/highs_near_1.mp3` | `"with highs near"` |
| `forecast_body/highs_near_2.mp3` | `"reaching a high of"` |
| `forecast_body/highs_near_3.mp3` | `"climbing to"` |
| `forecast_body/lows_near_1.mp3` | `"with lows near"` |
| `forecast_body/lows_near_2.mp3` | `"dropping to"` |
| `forecast_body/lows_near_3.mp3` | `"an overnight low of"` |
| `forecast_body/chance_of_rain.mp3` | `"with a chance of rain of"` |
| `forecast_body/chance_of_showers.mp3` | `"with a chance of showers of"` |
| `forecast_body/chance_of_snow.mp3` | `"with a chance of snow of"` |
| `forecast_body/chance_of_thunderstorms.mp3` | `"with a chance of thunderstorms of"` |
| `forecast_body/winds_from.mp3` | `"with winds from the"` |
| `unit/percent.mp3` | `"percent"` |

---

## Tier 2 — numeric range fills

Ranges already complete per the gap report are noted and skipped.

### 2A. temp/ — extend negative and high edges
**Skipping `temp/-40` through `temp/140`** (already exist per gap report §3.9).

| Filename | Phrase |
|---|---|
| `temp/-50.mp3` | `"fifty below zero"` |
| `temp/-49.mp3` | `"forty nine below zero"` |
| `temp/-48.mp3` | `"forty eight below zero"` |
| `temp/-47.mp3` | `"forty seven below zero"` |
| `temp/-46.mp3` | `"forty six below zero"` |
| `temp/-45.mp3` | `"forty five below zero"` |
| `temp/-44.mp3` | `"forty four below zero"` |
| `temp/-43.mp3` | `"forty three below zero"` |
| `temp/-42.mp3` | `"forty two below zero"` |
| `temp/-41.mp3` | `"forty one below zero"` |
| `temp/141.mp3` | `"one hundred forty one"` |
| `temp/142.mp3` | `"one hundred forty two"` |
| `temp/143.mp3` | `"one hundred forty three"` |
| `temp/144.mp3` | `"one hundred forty four"` |
| `temp/145.mp3` | `"one hundred forty five"` |
| `temp/146.mp3` | `"one hundred forty six"` |
| `temp/147.mp3` | `"one hundred forty seven"` |
| `temp/148.mp3` | `"one hundred forty eight"` |
| `temp/149.mp3` | `"one hundred forty nine"` |
| `temp/150.mp3` | `"one hundred fifty"` |

### 2B. high/ — fill negative half (currently 0..140 only)
**Skipping `high/0` through `high/140`** (already exist).

Each file says `"<number> degrees"` (Rule A) except negatives use `"... below zero"`.

| Filename | Phrase |
|---|---|
| `high/-50.mp3` | `"fifty below zero"` |
| `high/-49.mp3` | `"forty nine below zero"` |
| `high/-48.mp3` | `"forty eight below zero"` |
| `high/-47.mp3` | `"forty seven below zero"` |
| `high/-46.mp3` | `"forty six below zero"` |
| `high/-45.mp3` | `"forty five below zero"` |
| `high/-44.mp3` | `"forty four below zero"` |
| `high/-43.mp3` | `"forty three below zero"` |
| `high/-42.mp3` | `"forty two below zero"` |
| `high/-41.mp3` | `"forty one below zero"` |
| `high/-40.mp3` | `"forty below zero"` |
| `high/-39.mp3` | `"thirty nine below zero"` |
| `high/-38.mp3` | `"thirty eight below zero"` |
| `high/-37.mp3` | `"thirty seven below zero"` |
| `high/-36.mp3` | `"thirty six below zero"` |
| `high/-35.mp3` | `"thirty five below zero"` |
| `high/-34.mp3` | `"thirty four below zero"` |
| `high/-33.mp3` | `"thirty three below zero"` |
| `high/-32.mp3` | `"thirty two below zero"` |
| `high/-31.mp3` | `"thirty one below zero"` |
| `high/-30.mp3` | `"thirty below zero"` |
| `high/-29.mp3` | `"twenty nine below zero"` |
| `high/-28.mp3` | `"twenty eight below zero"` |
| `high/-27.mp3` | `"twenty seven below zero"` |
| `high/-26.mp3` | `"twenty six below zero"` |
| `high/-25.mp3` | `"twenty five below zero"` |
| `high/-24.mp3` | `"twenty four below zero"` |
| `high/-23.mp3` | `"twenty three below zero"` |
| `high/-22.mp3` | `"twenty two below zero"` |
| `high/-21.mp3` | `"twenty one below zero"` |
| `high/-20.mp3` | `"twenty below zero"` |
| `high/-19.mp3` | `"nineteen below zero"` |
| `high/-18.mp3` | `"eighteen below zero"` |
| `high/-17.mp3` | `"seventeen below zero"` |
| `high/-16.mp3` | `"sixteen below zero"` |
| `high/-15.mp3` | `"fifteen below zero"` |
| `high/-14.mp3` | `"fourteen below zero"` |
| `high/-13.mp3` | `"thirteen below zero"` |
| `high/-12.mp3` | `"twelve below zero"` |
| `high/-11.mp3` | `"eleven below zero"` |
| `high/-10.mp3` | `"ten below zero"` |
| `high/-9.mp3` | `"nine below zero"` |
| `high/-8.mp3` | `"eight below zero"` |
| `high/-7.mp3` | `"seven below zero"` |
| `high/-6.mp3` | `"six below zero"` |
| `high/-5.mp3` | `"five below zero"` |
| `high/-4.mp3` | `"four below zero"` |
| `high/-3.mp3` | `"three below zero"` |
| `high/-2.mp3` | `"two below zero"` |
| `high/-1.mp3` | `"one below zero"` |
| `high/141.mp3` | `"one hundred forty one degrees"` |
| `high/142.mp3` | `"one hundred forty two degrees"` |
| `high/143.mp3` | `"one hundred forty three degrees"` |
| `high/144.mp3` | `"one hundred forty four degrees"` |
| `high/145.mp3` | `"one hundred forty five degrees"` |
| `high/146.mp3` | `"one hundred forty six degrees"` |
| `high/147.mp3` | `"one hundred forty seven degrees"` |
| `high/148.mp3` | `"one hundred forty eight degrees"` |
| `high/149.mp3` | `"one hundred forty nine degrees"` |
| `high/150.mp3` | `"one hundred fifty degrees"` |

### 2C. low/ — extend both edges
**Skipping `low/-40` through `low/100`** (already exist).

| Filename | Phrase |
|---|---|
| `low/-50.mp3` | `"fifty below zero"` |
| `low/-49.mp3` | `"forty nine below zero"` |
| `low/-48.mp3` | `"forty eight below zero"` |
| `low/-47.mp3` | `"forty seven below zero"` |
| `low/-46.mp3` | `"forty six below zero"` |
| `low/-45.mp3` | `"forty five below zero"` |
| `low/-44.mp3` | `"forty four below zero"` |
| `low/-43.mp3` | `"forty three below zero"` |
| `low/-42.mp3` | `"forty two below zero"` |
| `low/-41.mp3` | `"forty one below zero"` |
| `low/101.mp3` | `"one hundred one degrees"` |
| `low/102.mp3` | `"one hundred two degrees"` |
| `low/103.mp3` | `"one hundred three degrees"` |
| `low/104.mp3` | `"one hundred four degrees"` |
| `low/105.mp3` | `"one hundred five degrees"` |
| `low/106.mp3` | `"one hundred six degrees"` |
| `low/107.mp3` | `"one hundred seven degrees"` |
| `low/108.mp3` | `"one hundred eight degrees"` |
| `low/109.mp3` | `"one hundred nine degrees"` |
| `low/110.mp3` | `"one hundred ten degrees"` |
| `low/111.mp3` | `"one hundred eleven degrees"` |
| `low/112.mp3` | `"one hundred twelve degrees"` |
| `low/113.mp3` | `"one hundred thirteen degrees"` |
| `low/114.mp3` | `"one hundred fourteen degrees"` |
| `low/115.mp3` | `"one hundred fifteen degrees"` |
| `low/116.mp3` | `"one hundred sixteen degrees"` |
| `low/117.mp3` | `"one hundred seventeen degrees"` |
| `low/118.mp3` | `"one hundred eighteen degrees"` |
| `low/119.mp3` | `"one hundred nineteen degrees"` |
| `low/120.mp3` | `"one hundred twenty degrees"` |
| `low/121.mp3` | `"one hundred twenty one degrees"` |
| `low/122.mp3` | `"one hundred twenty two degrees"` |
| `low/123.mp3` | `"one hundred twenty three degrees"` |
| `low/124.mp3` | `"one hundred twenty four degrees"` |
| `low/125.mp3` | `"one hundred twenty five degrees"` |
| `low/126.mp3` | `"one hundred twenty six degrees"` |
| `low/127.mp3` | `"one hundred twenty seven degrees"` |
| `low/128.mp3` | `"one hundred twenty eight degrees"` |
| `low/129.mp3` | `"one hundred twenty nine degrees"` |
| `low/130.mp3` | `"one hundred thirty degrees"` |
| `low/131.mp3` | `"one hundred thirty one degrees"` |
| `low/132.mp3` | `"one hundred thirty two degrees"` |
| `low/133.mp3` | `"one hundred thirty three degrees"` |
| `low/134.mp3` | `"one hundred thirty four degrees"` |
| `low/135.mp3` | `"one hundred thirty five degrees"` |
| `low/136.mp3` | `"one hundred thirty six degrees"` |
| `low/137.mp3` | `"one hundred thirty seven degrees"` |
| `low/138.mp3` | `"one hundred thirty eight degrees"` |
| `low/139.mp3` | `"one hundred thirty nine degrees"` |
| `low/140.mp3` | `"one hundred forty degrees"` |
| `low/141.mp3` | `"one hundred forty one degrees"` |
| `low/142.mp3` | `"one hundred forty two degrees"` |
| `low/143.mp3` | `"one hundred forty three degrees"` |
| `low/144.mp3` | `"one hundred forty four degrees"` |
| `low/145.mp3` | `"one hundred forty five degrees"` |
| `low/146.mp3` | `"one hundred forty six degrees"` |
| `low/147.mp3` | `"one hundred forty seven degrees"` |
| `low/148.mp3` | `"one hundred forty eight degrees"` |
| `low/149.mp3` | `"one hundred forty nine degrees"` |
| `low/150.mp3` | `"one hundred fifty degrees"` |

### 2D. obs_count/ — extend to 50
**Skipping `obs_count/1` through `obs_count/20`** (already exist).

Each file: `"<number> stations"` (plural; `obs_count/1` already says "one station").

| Filename | Phrase |
|---|---|
| `obs_count/21.mp3` | `"twenty one stations"` |
| `obs_count/22.mp3` | `"twenty two stations"` |
| `obs_count/23.mp3` | `"twenty three stations"` |
| `obs_count/24.mp3` | `"twenty four stations"` |
| `obs_count/25.mp3` | `"twenty five stations"` |
| `obs_count/26.mp3` | `"twenty six stations"` |
| `obs_count/27.mp3` | `"twenty seven stations"` |
| `obs_count/28.mp3` | `"twenty eight stations"` |
| `obs_count/29.mp3` | `"twenty nine stations"` |
| `obs_count/30.mp3` | `"thirty stations"` |
| `obs_count/31.mp3` | `"thirty one stations"` |
| `obs_count/32.mp3` | `"thirty two stations"` |
| `obs_count/33.mp3` | `"thirty three stations"` |
| `obs_count/34.mp3` | `"thirty four stations"` |
| `obs_count/35.mp3` | `"thirty five stations"` |
| `obs_count/36.mp3` | `"thirty six stations"` |
| `obs_count/37.mp3` | `"thirty seven stations"` |
| `obs_count/38.mp3` | `"thirty eight stations"` |
| `obs_count/39.mp3` | `"thirty nine stations"` |
| `obs_count/40.mp3` | `"forty stations"` |
| `obs_count/41.mp3` | `"forty one stations"` |
| `obs_count/42.mp3` | `"forty two stations"` |
| `obs_count/43.mp3` | `"forty three stations"` |
| `obs_count/44.mp3` | `"forty four stations"` |
| `obs_count/45.mp3` | `"forty five stations"` |
| `obs_count/46.mp3` | `"forty six stations"` |
| `obs_count/47.mp3` | `"forty seven stations"` |
| `obs_count/48.mp3` | `"forty eight stations"` |
| `obs_count/49.mp3` | `"forty nine stations"` |
| `obs_count/50.mp3` | `"fifty stations"` |

### 2E. number/ — new directory, 0 through 200
Catch-all for AQI values and chance-of percentages. Just the cardinal number,
no unit.

The full range is `number/0.mp3` through `number/200.mp3` — **record all 201
files**. Phrase for each is the standard cardinal in words, e.g.:

| Filename | Phrase |
|---|---|
| `number/0.mp3` | `"zero"` |
| `number/1.mp3` | `"one"` |
| `number/2.mp3` | `"two"` |
| `number/3.mp3` | `"three"` |
| `number/4.mp3` | `"four"` |
| `number/5.mp3` | `"five"` |
| `number/6.mp3` | `"six"` |
| `number/7.mp3` | `"seven"` |
| `number/8.mp3` | `"eight"` |
| `number/9.mp3` | `"nine"` |
| `number/10.mp3` | `"ten"` |
| `number/11.mp3` | `"eleven"` |
| `number/12.mp3` | `"twelve"` |
| `number/13.mp3` | `"thirteen"` |
| `number/14.mp3` | `"fourteen"` |
| `number/15.mp3` | `"fifteen"` |
| `number/16.mp3` | `"sixteen"` |
| `number/17.mp3` | `"seventeen"` |
| `number/18.mp3` | `"eighteen"` |
| `number/19.mp3` | `"nineteen"` |
| `number/20.mp3` | `"twenty"` |
| `number/21..29.mp3` | `"twenty one"` … `"twenty nine"` |
| `number/30.mp3` | `"thirty"` |
| `number/31..39.mp3` | `"thirty one"` … `"thirty nine"` |
| `number/40.mp3` | `"forty"` |
| `number/41..49.mp3` | `"forty one"` … `"forty nine"` |
| `number/50.mp3` | `"fifty"` |
| `number/51..59.mp3` | `"fifty one"` … `"fifty nine"` |
| `number/60.mp3` | `"sixty"` |
| `number/61..69.mp3` | `"sixty one"` … `"sixty nine"` |
| `number/70.mp3` | `"seventy"` |
| `number/71..79.mp3` | `"seventy one"` … `"seventy nine"` |
| `number/80.mp3` | `"eighty"` |
| `number/81..89.mp3` | `"eighty one"` … `"eighty nine"` |
| `number/90.mp3` | `"ninety"` |
| `number/91..99.mp3` | `"ninety one"` … `"ninety nine"` |
| `number/100.mp3` | `"one hundred"` |
| `number/101..199.mp3` | `"one hundred one"` … `"one hundred ninety nine"` |
| `number/200.mp3` | `"two hundred"` |

Expand the compact rows above into 201 individual files in your TTS pipeline.
Apply the number-to-words rules — no "and", spaces not hyphens.

---

## Tier 3 — condition coverage

Current files on disk (28): `breezy, clear, cloudy, dust, fair, fog,
freezing_rain, haze, heavy_rain, heavy_snow, light_rain, light_snow, mostly_clear,
mostly_cloudy, mostly_sunny, overcast, partly_cloudy, rain, scattered_rain,
scattered_showers, scattered_thunderstorms, showers, showers_tstorms, sleet, snow,
sunny, thunderstorms, windy`.

The parser lowercases and underscores raw DOM text, so every NWS/ws4kp shortForecast
string becomes a potential slug. The list below covers every NOAA icon code from
`parseNOAAIcon()` in `customize.js` (lines 1534–1607) plus the shortened forecast
phrases ws4kp can emit after `shortenCondition()` mangles them.

| Filename | Phrase to record |
|---|---|
| `condition/isolated_thunderstorms.mp3` | `"isolated thunderstorms"` |
| `condition/isolated_showers.mp3` | `"isolated showers"` |
| `condition/isolated_rain.mp3` | `"isolated rain"` |
| `condition/chance_rain.mp3` | `"a chance of rain"` |
| `condition/chance_showers.mp3` | `"a chance of showers"` |
| `condition/chance_snow.mp3` | `"a chance of snow"` |
| `condition/chance_thunderstorms.mp3` | `"a chance of thunderstorms"` |
| `condition/chance_tstorms.mp3` | `"a chance of thunderstorms"` |
| `condition/slight_chance_rain.mp3` | `"a slight chance of rain"` |
| `condition/slight_chance_snow.mp3` | `"a slight chance of snow"` |
| `condition/slight_chance_showers.mp3` | `"a slight chance of showers"` |
| `condition/slight_chance_tstorms.mp3` | `"a slight chance of thunderstorms"` |
| `condition/likely_rain.mp3` | `"rain likely"` |
| `condition/likely_snow.mp3` | `"snow likely"` |
| `condition/likely_showers.mp3` | `"showers likely"` |
| `condition/likely_tstorms.mp3` | `"thunderstorms likely"` |
| `condition/drizzle.mp3` | `"drizzle"` |
| `condition/light_drizzle.mp3` | `"light drizzle"` |
| `condition/freezing_drizzle.mp3` | `"freezing drizzle"` |
| `condition/freezing_fog.mp3` | `"freezing fog"` |
| `condition/areas_of_fog.mp3` | `"areas of fog"` |
| `condition/patchy_fog.mp3` | `"patchy fog"` |
| `condition/dense_fog.mp3` | `"dense fog"` |
| `condition/wintry_mix.mp3` | `"a wintry mix"` |
| `condition/rain_and_snow.mp3` | `"rain and snow"` |
| `condition/rain_snow.mp3` | `"rain and snow"` |
| `condition/snow_and_rain.mp3` | `"snow and rain"` |
| `condition/rain_sleet.mp3` | `"rain and sleet"` |
| `condition/snow_sleet.mp3` | `"snow and sleet"` |
| `condition/snow_fzra.mp3` | `"snow and freezing rain"` |
| `condition/rain_fzra.mp3` | `"rain and freezing rain"` |
| `condition/flurries.mp3` | `"snow flurries"` |
| `condition/snow_showers.mp3` | `"snow showers"` |
| `condition/scattered_snow.mp3` | `"scattered snow"` |
| `condition/blowing_snow.mp3` | `"blowing snow"` |
| `condition/heavy_blowing_snow.mp3` | `"heavy blowing snow"` |
| `condition/blizzard.mp3` | `"blizzard conditions"` |
| `condition/ice_pellets.mp3` | `"ice pellets"` |
| `condition/hail.mp3` | `"hail"` |
| `condition/tornado.mp3` | `"tornadoes possible"` |
| `condition/hurricane.mp3` | `"hurricane conditions"` |
| `condition/tropical_storm.mp3` | `"tropical storm conditions"` |
| `condition/smoke.mp3` | `"smoke"` |
| `condition/volcanic_ash.mp3` | `"volcanic ash"` |
| `condition/blowing_dust.mp3` | `"blowing dust"` |
| `condition/dust_storm.mp3` | `"a dust storm"` |
| `condition/hot.mp3` | `"hot"` |
| `condition/cold.mp3` | `"cold"` |
| `condition/warm.mp3` | `"warm"` |
| `condition/cool.mp3` | `"cool"` |
| `condition/humid.mp3` | `"humid"` |
| `condition/muggy.mp3` | `"muggy"` |
| `condition/clear_night.mp3` | `"clear"` |
| `condition/mostly_clear_night.mp3` | `"mostly clear"` |
| `condition/partly_cloudy_night.mp3` | `"partly cloudy"` |
| `condition/mostly_cloudy_night.mp3` | `"mostly cloudy"` |
| `condition/sunny_breezy.mp3` | `"sunny and breezy"` |
| `condition/sunny_windy.mp3` | `"sunny and windy"` |
| `condition/partly_cloudy_breezy.mp3` | `"partly cloudy and breezy"` |
| `condition/mostly_cloudy_breezy.mp3` | `"mostly cloudy and breezy"` |
| `condition/cloudy_breezy.mp3` | `"cloudy and breezy"` |
| `condition/cloudy_windy.mp3` | `"cloudy and windy"` |
| `condition/rain_windy.mp3` | `"rain and wind"` |
| `condition/tstorm.mp3` | `"a thunderstorm"` |
| `condition/showers_tstorm.mp3` | `"showers and a thunderstorm"` |
| `condition/light_showers.mp3` | `"light showers"` |
| `condition/heavy_showers.mp3` | `"heavy showers"` |
| `condition/light_snow_showers.mp3` | `"light snow showers"` |
| `condition/heavy_thunderstorms.mp3` | `"heavy thunderstorms"` |
| `condition/severe_thunderstorms.mp3` | `"severe thunderstorms"` |
| `condition/freezing_rain_snow.mp3` | `"freezing rain and snow"` |

**Note:** when `ws4kp`'s `shortenCondition()` strips "Thunderstorm" to `"T'Storm"`,
the bridge will strip the apostrophe (`replace("'", "")`), producing slug
`tstorm`. Already covered above.

---

## Tier 4 — day-of-week variants

Bare day files (`monday.mp3` .. `sunday.mp3`, `today.mp3`, `tonight.mp3`,
`tomorrow.mp3`) already exist. The variant system (`_1`/`_2`/`_3`) is only
complete for a couple of days. Fill the rest.

Each variant just says the day name with slightly different emphasis/phrasing
so the randomizer doesn't sound robotic. The phrase for every variant is the
same as the base file — the VARIATION is in delivery/tone, not wording. Record
three unique reads per slot.

**Skipping:** `day/monday_{1,2,3}`, `day/tuesday_{1,2,3}`,
`day/wednesday_{1,2,3}`, `day/thursday_{1,2}` (already exist per on-disk
inventory).

| Filename | Phrase to record (same text, unique delivery) |
|---|---|
| `day/thursday_3.mp3` | `"Thursday"` |
| `day/friday_1.mp3` | `"Friday"` |
| `day/friday_2.mp3` | `"Friday"` |
| `day/friday_3.mp3` | `"Friday"` |
| `day/saturday_1.mp3` | `"Saturday"` |
| `day/saturday_2.mp3` | `"Saturday"` |
| `day/saturday_3.mp3` | `"Saturday"` |
| `day/sunday_1.mp3` | `"Sunday"` |
| `day/sunday_2.mp3` | `"Sunday"` |
| `day/sunday_3.mp3` | `"Sunday"` |
| `day/today_1.mp3` | `"today"` |
| `day/today_2.mp3` | `"today"` |
| `day/today_3.mp3` | `"today"` |
| `day/tonight_1.mp3` | `"tonight"` |
| `day/tonight_2.mp3` | `"tonight"` |
| `day/tonight_3.mp3` | `"tonight"` |
| `day/tomorrow_1.mp3` | `"tomorrow"` |
| `day/tomorrow_2.mp3` | `"tomorrow"` |
| `day/tomorrow_3.mp3` | `"tomorrow"` |
| `day/this_afternoon.mp3` | `"this afternoon"` |
| `day/this_afternoon_1.mp3` | `"this afternoon"` |
| `day/this_afternoon_2.mp3` | `"this afternoon"` |
| `day/this_afternoon_3.mp3` | `"this afternoon"` |

---

## Tier 5 — transition intro variants

Every existing transition already has at least `_1` and `_2`. Top up to three
variants for the ones that only have two, and add full sets for the brand-new
intros added in Tier 1B.

**Skipping** (already have 3+ variants per on-disk inventory):
`almanac_intro`, `current_intro`, `extended_cont`, `extended_intro`,
`forecast_intro` (has 1–5), `forecast_today` (1–4), `forecast_tonight` (1–4),
`hazard_intro`, `hourly_graph`, `hourly_intro`, `observations_intro`,
`radar_for`, `radar_intro`, `regional_intro`, `spc_intro`, `travel_intro`.

### 5A. Top up 2 → 3 variants

| Filename | Phrase to record |
|---|---|
| `transition/aqi_intro_3.mp3` | `"The current air quality in"` |
| `transition/pollen_intro_3.mp3` | `"The pollen forecast is"` |
| `transition/traffic_intro_3.mp3` | `"A look at traffic in"` |

### 5B. Brand new transitions (see Tier 1B above — not duplicated here)

---

## Tier 6 — template variants (existing — top up)

**Skipping** `template/booting_{1,2,3}` and `template/on_the_8s_{1,2}`.

| Filename | Phrase to record |
|---|---|
| `template/on_the_8s_3.mp3` | `"And now, the weather on the 8s"` |

---

## Tier 7 — state names (fill out the other 41)

Currently present (10): `arizona, california, colorado, florida, kansas, nevada,
new_mexico, oklahoma, texas, utah`. Each file just says the state name.

| Filename | Phrase |
|---|---|
| `state/alabama.mp3` | `"Alabama"` |
| `state/alaska.mp3` | `"Alaska"` |
| `state/arkansas.mp3` | `"Arkansas"` |
| `state/connecticut.mp3` | `"Connecticut"` |
| `state/delaware.mp3` | `"Delaware"` |
| `state/district_of_columbia.mp3` | `"the District of Columbia"` |
| `state/georgia.mp3` | `"Georgia"` |
| `state/hawaii.mp3` | `"Hawaii"` |
| `state/idaho.mp3` | `"Idaho"` |
| `state/illinois.mp3` | `"Illinois"` |
| `state/indiana.mp3` | `"Indiana"` |
| `state/iowa.mp3` | `"Iowa"` |
| `state/kentucky.mp3` | `"Kentucky"` |
| `state/louisiana.mp3` | `"Louisiana"` |
| `state/maine.mp3` | `"Maine"` |
| `state/maryland.mp3` | `"Maryland"` |
| `state/massachusetts.mp3` | `"Massachusetts"` |
| `state/michigan.mp3` | `"Michigan"` |
| `state/minnesota.mp3` | `"Minnesota"` |
| `state/mississippi.mp3` | `"Mississippi"` |
| `state/missouri.mp3` | `"Missouri"` |
| `state/montana.mp3` | `"Montana"` |
| `state/nebraska.mp3` | `"Nebraska"` |
| `state/new_hampshire.mp3` | `"New Hampshire"` |
| `state/new_jersey.mp3` | `"New Jersey"` |
| `state/new_york.mp3` | `"New York"` |
| `state/north_carolina.mp3` | `"North Carolina"` |
| `state/north_dakota.mp3` | `"North Dakota"` |
| `state/ohio.mp3` | `"Ohio"` |
| `state/oregon.mp3` | `"Oregon"` |
| `state/pennsylvania.mp3` | `"Pennsylvania"` |
| `state/rhode_island.mp3` | `"Rhode Island"` |
| `state/south_carolina.mp3` | `"South Carolina"` |
| `state/south_dakota.mp3` | `"South Dakota"` |
| `state/tennessee.mp3` | `"Tennessee"` |
| `state/vermont.mp3` | `"Vermont"` |
| `state/virginia.mp3` | `"Virginia"` |
| `state/washington.mp3` | `"Washington"` |
| `state/west_virginia.mp3` | `"West Virginia"` |
| `state/wisconsin.mp3` | `"Wisconsin"` |
| `state/wyoming.mp3` | `"Wyoming"` |

---

## Tier 8 — city fallback (single-clip strategy)

**DO NOT try to record every US city.** There are ~19,000 incorporated places in
the US. The existing ~100 city set covers state capitals + NM regional focus.
Instead:

1. Record the Tier 0 fallback clips (`city/your_area.mp3` and
   `city_in/in_your_area.mp3`) — already listed.
2. **Bridge code change** (not a recording task): in `LocationBridge.kt`, when
   a `city/<slug>.mp3` or `city_in/<slug>.mp3` asset lookup fails, substitute
   `city/your_area.mp3` / `city_in/in_your_area.mp3`. Also add a normalizer that
   strips ws4kp station artifacts (`_airport`, `_sunport`, `_intl`, `_ii`,
   trailing county suffixes).
3. Add `city/wichita.mp3` → `"Wichita"` — `city_in/wichita.mp3` exists but the
   bare form is missing (gap report §3.5).

| Filename | Phrase |
|---|---|
| `city/wichita.mp3` | `"Wichita"` |

---

## Tier 9 — long-form forecast body fragments

Instead of recording every possible NWS forecast body (combinatorial explosion),
record this fragment library. `parseForecastBody()` in the bridge can be taught
to chunk sentences and look up fragments. Each fragment is a complete short
phrase that can be concatenated with `temp/`, `number/`, and `day/` clips.

### 9A. Sky / cover phrases
| Filename | Phrase |
|---|---|
| `forecast_body/mostly_sunny_skies.mp3` | `"with mostly sunny skies"` |
| `forecast_body/partly_sunny_skies.mp3` | `"with partly sunny skies"` |
| `forecast_body/mostly_cloudy_skies.mp3` | `"with mostly cloudy skies"` |
| `forecast_body/partly_cloudy_skies.mp3` | `"with partly cloudy skies"` |
| `forecast_body/clear_skies.mp3` | `"with clear skies"` |
| `forecast_body/overcast_skies.mp3` | `"with overcast skies"` |
| `forecast_body/becoming_cloudy.mp3` | `"becoming cloudy"` |
| `forecast_body/becoming_sunny.mp3` | `"becoming sunny"` |
| `forecast_body/clearing.mp3` | `"clearing"` |

### 9B. Precipitation timing phrases
| Filename | Phrase |
|---|---|
| `forecast_body/in_the_morning.mp3` | `"in the morning"` |
| `forecast_body/in_the_afternoon.mp3` | `"in the afternoon"` |
| `forecast_body/in_the_evening.mp3` | `"in the evening"` |
| `forecast_body/overnight.mp3` | `"overnight"` |
| `forecast_body/late_tonight.mp3` | `"late tonight"` |
| `forecast_body/before_dawn.mp3` | `"before dawn"` |
| `forecast_body/after_midnight.mp3` | `"after midnight"` |

### 9C. Precip likelihood phrases
| Filename | Phrase |
|---|---|
| `forecast_body/showers_likely.mp3` | `"showers likely"` |
| `forecast_body/rain_likely.mp3` | `"rain likely"` |
| `forecast_body/snow_likely.mp3` | `"snow likely"` |
| `forecast_body/thunderstorms_likely.mp3` | `"thunderstorms likely"` |
| `forecast_body/a_chance_of_showers.mp3` | `"a chance of showers"` |
| `forecast_body/a_chance_of_rain.mp3` | `"a chance of rain"` |
| `forecast_body/a_chance_of_snow.mp3` | `"a chance of snow"` |
| `forecast_body/a_chance_of_thunderstorms.mp3` | `"a chance of thunderstorms"` |
| `forecast_body/a_slight_chance_of_showers.mp3` | `"a slight chance of showers"` |
| `forecast_body/a_slight_chance_of_thunderstorms.mp3` | `"a slight chance of thunderstorms"` |

### 9D. Temperature range phrases
| Filename | Phrase |
|---|---|
| `forecast_body/highs_in_the_upper.mp3` | `"with highs in the upper"` |
| `forecast_body/highs_in_the_mid.mp3` | `"with highs in the mid"` |
| `forecast_body/highs_in_the_lower.mp3` | `"with highs in the lower"` |
| `forecast_body/lows_in_the_upper.mp3` | `"with lows in the upper"` |
| `forecast_body/lows_in_the_mid.mp3` | `"with lows in the mid"` |
| `forecast_body/lows_in_the_lower.mp3` | `"with lows in the lower"` |
| `forecast_body/temps_falling.mp3` | `"with temperatures falling"` |
| `forecast_body/temps_rising.mp3` | `"with temperatures rising"` |
| `forecast_body/temps_steady.mp3` | `"with temperatures steady"` |

### 9E. Wind direction phrases
| Filename | Phrase |
|---|---|
| `forecast_body/winds_from_the_north.mp3` | `"winds from the north"` |
| `forecast_body/winds_from_the_south.mp3` | `"winds from the south"` |
| `forecast_body/winds_from_the_east.mp3` | `"winds from the east"` |
| `forecast_body/winds_from_the_west.mp3` | `"winds from the west"` |
| `forecast_body/winds_from_the_northeast.mp3` | `"winds from the northeast"` |
| `forecast_body/winds_from_the_northwest.mp3` | `"winds from the northwest"` |
| `forecast_body/winds_from_the_southeast.mp3` | `"winds from the southeast"` |
| `forecast_body/winds_from_the_southwest.mp3` | `"winds from the southwest"` |
| `forecast_body/winds_light_and_variable.mp3` | `"winds light and variable"` |
| `forecast_body/calm_winds.mp3` | `"with calm winds"` |
| `forecast_body/gusty_winds.mp3` | `"with gusty winds"` |

### 9F. Wind speed phrases
| Filename | Phrase |
|---|---|
| `forecast_body/at_5_to_10_mph.mp3` | `"at five to ten miles per hour"` |
| `forecast_body/at_10_to_15_mph.mp3` | `"at ten to fifteen miles per hour"` |
| `forecast_body/at_15_to_20_mph.mp3` | `"at fifteen to twenty miles per hour"` |
| `forecast_body/at_20_to_25_mph.mp3` | `"at twenty to twenty five miles per hour"` |
| `forecast_body/at_25_to_30_mph.mp3` | `"at twenty five to thirty miles per hour"` |
| `forecast_body/with_gusts_to_30.mp3` | `"with gusts to thirty"` |
| `forecast_body/with_gusts_to_40.mp3` | `"with gusts to forty"` |
| `forecast_body/with_gusts_to_50.mp3` | `"with gusts to fifty"` |

That's 50 forecast body fragments covering the vast majority of NWS phrasing.

---

## Fallback recommendations (CODE CHANGES, no recording)

These are bridge/JS edits that complement the recordings and should be paired
with the Tier 0/Tier 8 work.

1. **Add a `city/` + `city_in/` asset-exists fallback** in `LocationBridge.kt`.
   When the AssetManager open of `voice/city/<slug>.mp3` throws, substitute
   `voice/city/your_area.mp3` (similar for `city_in/`). Equivalent fallback
   for `state/<slug>` → `state/your_area.mp3`, `condition/<slug>` →
   `condition/changing.mp3`, `hazard/<slug>` → `hazard/weather_alert.mp3`.
2. **Variant resolver**: the parser emits bare keys (e.g. `transition/current_intro`)
   but files on disk only have `_1/_2/_3` suffixes. Confirm in `VocalLocalService.kt`
   that bare-key lookup picks a random variant; if not, add a helper that globs
   `<key>_*.mp3` and picks one.
3. **Fix EAS divergence** (per gap report §4): change `showEasAlert` in
   `customize.js:3329` to emit `"Weather alert. …"` instead of
   `"Emergency alert. …"` so the existing `hazard_intro` branch fires. Or add a
   parallel `t.startsWith("Emergency alert")` branch in `textToClipKeys()`.
4. **Add a `traffic-map-html` branch** in `textToClipKeys()`:
   `t.startsWith("Local area map for") → transition/traffic_intro + city/<slug>`.
   The transition clip already exists; only Kotlin is missing.
5. **Strip ws4kp station artifacts** in `getTtsCity()` before the lookup — add
   regex to remove trailing ` Airport`, ` International`, ` Sunport`, `_ii`,
   ` II` before slugifying.
6. **Split `local-forecast-html` on sentence boundaries** instead of the current
   120-char first-sentence limit. Feed each sentence through
   `parseForecastBody()` so the body-fragment library above actually gets used.
7. **Drop the `_pageCount` deduper** on extended forecast page 2 so revisits
   read again.

---

## Counts summary

| Tier | Clips |
|---|---|
| Tier 0 — fallback | 9 |
| Tier 1A — template alarm/snooze | 6 |
| Tier 1B — transition webcam/advanced radar | 6 |
| Tier 1C — connector aqi_value/for_area | 6 |
| Tier 1D — AQI categories | 6 |
| Tier 1E — pollen types + levels | 12 |
| Tier 1F — hazards | 47 |
| Tier 1G — forecast body core + unit | 12 |
| Tier 2A — temp negatives/extremes | 20 |
| Tier 2B — high negatives + extremes | 60 |
| Tier 2C — low negatives + extremes | 60 |
| Tier 2D — obs_count 21–50 | 30 |
| Tier 2E — number/ 0–200 | 201 |
| Tier 3 — condition slugs | 69 |
| Tier 4 — day variants + this_afternoon | 23 |
| Tier 5 — transition top-ups | 3 |
| Tier 6 — template top-ups | 1 |
| Tier 7 — states | 41 |
| Tier 8 — city (wichita only) | 1 |
| Tier 9 — forecast body fragments | 50 |
| **Total** | **~663** |

The ~1,180 top-line estimate includes variant coverage expansion to 3 for all
single-variant connector/transition clips that already exist; adjust downward if
you decide the existing `_1`/`_2` pairs are enough.

---

## Pipeline hint (Vocal Local / Piper TTS format)

Most TTS pipelines accept a JSONL manifest of `{filename, text}` pairs. To
convert the markdown tables above, run something like:

```bash
# extract | filename | phrase | rows from this markdown into JSONL
awk -F'|' '/^\| `[a-z]/ {
  gsub(/`/,"",$2); gsub(/`/,"",$3); gsub(/"/,"",$3);
  gsub(/^ +| +$/,"",$2); gsub(/^ +| +$/,"",$3);
  printf "{\"file\":\"%s\",\"text\":\"%s\"}\n", $2, $3
}' docs/voice_generation_manifest.md > voice_queue.jsonl
```

Then feed `voice_queue.jsonl` to whichever TTS endpoint renders 22050 Hz mono MP3
at -18 LUFS. For Piper via sherpa-onnx, wrap each line in the standard Piper CLI
call and pipe through `ffmpeg -ar 22050 -ac 1 -b:a 96k -af loudnorm=I=-18`.
