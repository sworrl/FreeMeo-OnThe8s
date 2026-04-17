# Phase 2 — JS Injection Inventory and Migration Plan

Date: 2026-04-09
Scope: `/home/reaver/Documents/GitHub/frameo_mod/src/retroweather/` Kotlin + `assets/customize.js`
Target state: zero `evaluateJavascript("...string...")` sprinkled across Kotlin; `customize.js` reduced to
minimal glue; behavior owned by ws4kp source at `/home/reaver/Documents/GitHub/frameo_mod/src/ws4kp/server/scripts/`.

Read-only research. No source edits were made.

---

## Summary

- **Total `evaluateJavascript` call sites found**: 27
  - `MainActivity.kt`: 4
  - `KioskWebViewClient.kt`: 2
  - `LocationBridge.kt`: 14
  - `SettingsDialog.kt`: 6
  - `PhotoFrameController.kt`: 1
- **`customize.js` size**: 2653 lines (IIFE), split by bucket below
- **Checklist items**: 20

The majority of calls are thin fire-and-forget messages of the form
`if(window.X)window.X(value)` — these are either one-way native→JS notifications that can be
replaced by JS polling a `@JavascriptInterface` getter, or they vanish entirely once their
target JS function moves into a ws4kp source module.

---

## Section 1 — `evaluateJavascript` call sites

### 1.1 `KioskWebViewClient.kt`

#### K1 — `KioskWebViewClient.kt:190` — Bootstrap injection of 6 asset JS files
- **JS injected**: concatenation of `location.js`, `music.js`, `settings.js`, `customize.js`,
  `displays.js`, `overlay.js` inside an IIFE guarded by `window.__kioskOK`.
- **Trigger**: `onPageFinished()` after ws4kp loads.
- **Replacement**: `SOURCE_EDIT`.
  Move every file's contents into ws4kp source modules (one `.mjs` per concern) and reference
  them from `src/ws4kp/server/index.ejs` via `<script type="module">`. Once ws4kp's build
  produces a bundle that already contains them, this whole `assetFiles` list and the bootstrap
  call disappear. The `combined` string concat IIFE becomes zero lines of Kotlin.
  Sketch: create `src/ws4kp/server/scripts/modules/kiosk/` with `bridge.mjs`, `tts.mjs`,
  `rainviewer.mjs`, `branding.mjs`, `effects.mjs`, `classic-displays.mjs`, `clock-modal.mjs`.
  Import them from a new kiosk entry module included by `index.ejs`.

#### K2 — `KioskWebViewClient.kt:206` — One-shot boot voice announcement
- **JS injected**:
  `if(window.__bootVoiceDone)return;window.__bootVoiceDone=true;if(window.Android&&window.Android.speak)window.Android.speak('Booting the Weather Star 5000 system, an open source project presented by Falcon Technix')`
- **Trigger**: `onPageFinished()` + 3s delay, gated by 30-min cooldown.
- **Replacement**: `SOURCE_EDIT`.
  Move the cooldown gate to Kotlin preference check only, then call
  `locationBridge.speakBootMessage()` directly from Kotlin (no JS round-trip). The boot copy
  is fixed text. Alternative: expose `@JavascriptInterface fun shouldPlayBootVoice(): Boolean`
  and let the kiosk boot module in ws4kp source call `Android.speak(...)` once on load.

### 1.2 `LocationBridge.kt`

All TTS hold notifications (`_ot8TtsStart`, `_ot8TtsDone`) appear in four places —
`initTtsEngine` onStart/onDone/onError (lines 110, 119, 128), the fallback engine variant
(173, 181, 190), `duckMusicVolume`/`restoreMusicVolume` (206, 214), and `speak()` (247, 256).
They all either set or clear a `window._ot8Hold` flag that freezes ws4kp auto-advance while
speech plays.

#### L1 — `LocationBridge.kt:110, 173, 256` — `window._ot8TtsStart` notifications
- **JS injected**: `if(window._ot8TtsStart)window._ot8TtsStart()`
- **Trigger**: TTS `onStart` callback (and synchronous pre-play in `speak()`).
- **Replacement**: `BRIDGE_RPC`.
  Flip the direction. Have the kiosk navigation module in ws4kp source poll or listen to a
  native state flag instead of being pushed to. Add:
  `@JavascriptInterface fun isTtsActive(): Boolean` and have ws4kp's display rotation check
  it before advancing. Kotlin already has the authoritative flag (`speakingNow`) at
  line 223; expose it. Remove the three outbound pushes entirely.
  JS side: in `navigation.mjs` `navTo()`, add `if (window.Android?.isTtsActive?.()) return;`.

#### L2 — `LocationBridge.kt:119, 128, 181, 190, 247` — `window._ot8TtsDone` notifications
- **JS injected**: `if(window._ot8TtsDone)window._ot8TtsDone()`
- **Trigger**: TTS `onDone`/`onError` callbacks.
- **Replacement**: `DELETE` (after L1).
  Once ws4kp is polling `isTtsActive()` before auto-advance, the "done" notification becomes
  redundant — ws4kp will simply see `false` on its next tick and resume. The 20-second
  `_ttsHoldTimer` safety fallback in `customize.js:582-586` also goes away because Kotlin
  owns the timeout.

#### L3 — `LocationBridge.kt:206` — `window.musicDuck`
- **JS injected**: `if(window.musicDuck)window.musicDuck()`
- **Trigger**: `duckMusicVolume()` called from TTS onStart.
- **Replacement**: `SOURCE_EDIT`.
  Move music element into ws4kp source (new `kiosk/music-player.mjs`). Have its module
  subscribe to an internal kiosk event bus that fires on `tts:start`/`tts:end`. Kotlin
  fires those events by calling a single bridge method:
  `@JavascriptInterface fun onTtsStateChange(active: Boolean)` — except we've already said
  JS will poll (L1), so ducking becomes: music module polls `isTtsActive()` on a 200 ms timer,
  or better, the ws4kp source listens for a native broadcast via a single bridge call.
  Practical replacement: keep ducking logic **entirely in Kotlin** via
  `AudioManager.requestAudioFocus()` — the HTML audio element honors system focus, so no JS
  call is needed.

#### L4 — `LocationBridge.kt:214` — `window.musicUnduck`
- **JS injected**: `if(window.musicUnduck)window.musicUnduck()`
- **Trigger**: TTS `onDone` / `speak()` error paths.
- **Replacement**: `DELETE` — same rationale as L3. Native `abandonAudioFocus()` replaces it.

#### L5 — `LocationBridge.kt:603` — Location success callback
- **JS injected**: `onLocationResult(<lat>, <lon>)` (from `buildSuccessJs`).
- **Trigger**: `FusedLocationProviderClient` success in `callbackSuccess()`.
- **Replacement**: `BRIDGE_RPC`.
  Make location fetch synchronous-looking from JS: `@JavascriptInterface fun getLocation(): String`
  returning JSON `{"lat":X,"lon":Y,"err":null}`. `LocationBridge.requestLocation()` already exists;
  refactor so JS calls `requestLocationAsync()` which returns a promise by polling a
  `getLocationResult()` accessor or via the WebMessage bridge. Simpler option: add
  `@JavascriptInterface fun onLocationReady(): Unit` call count and a
  `@JavascriptInterface fun fetchLocationJson(): String` that blocks up to 5 s.
  The onLocationResult global is defined in `location.js` which is being moved to source
  anyway — consolidate.

#### L6 — `LocationBridge.kt:608` — Location error callback
- **JS injected**: `onLocationError()`
- **Trigger**: Location failure in `callbackError()`.
- **Replacement**: `BRIDGE_RPC` — same mechanism as L5. The error condition becomes the
  `err` field in the returned JSON.

#### L7 — `LocationBridge.kt:753` — `showScreen()` direct DOM manipulation
- **JS injected**: Multi-line IIFE that hides all `.weather-display` elements and shows
  a target by id.
- **Trigger**: `@JavascriptInterface showScreen(displayId)` called from MainActivity after
  PendingIntent or from external triggers.
- **Replacement**: `SOURCE_EDIT`.
  ws4kp's `navigation.mjs` already has a `navTo(displayName)` function — expose it through
  the kiosk bridge module. The IIFE (which is brittle because it doesn't also tell ws4kp
  the current index has changed) becomes:
  `@JavascriptInterface` method that posts a message `window.dispatchEvent(new CustomEvent('kiosk:navTo', {detail: id}))`
  — except that's still injection. Real fix: in ws4kp source add a
  `window.kioskNavTo = (id) => navigation.navTo(id)` hook that the Kotlin side can call via a
  clean one-line bridge. Or better — have Kotlin store the desired screen in a SharedPreference
  and ws4kp polls it on tick. Use this path when external Intents are used (which is rare).

#### L8 — `LocationBridge.kt:772` — `window.openClockModal()`
- **JS injected**: `if(window.openClockModal)window.openClockModal();`
- **Trigger**: `@JavascriptInterface showClockSettings()` called from external menu.
- **Replacement**: `DELETE` after replacing the clock modal with a native Android
  `DialogFragment`. The entire 270-line clock modal in `customize.js:1233-1499` is inline
  HTML/CSS and pointlessly duplicates Android's `TimePickerDialog` + `SettingsDialog`
  pattern already used elsewhere. Once the native dialog exists, the JS function disappears
  and this call becomes `activity.runOnUiThread { ClockDialog().show(fm, ...) }`.

### 1.3 `MainActivity.kt`

#### M1 — `MainActivity.kt:119` — Back press → `window.kioskHandleBack()`
- **JS injected**: `if(window.kioskHandleBack)window.kioskHandleBack();`
- **Trigger**: Hardware back button when app is default launcher.
- **Replacement**: `KEEP` (downgraded). This is one of the few legitimate native→JS RPCs
  — back key is a hardware event. Convert to a clean bridge: add a JS listener registered
  via `overlay.js` (moved to source) that calls `window.addEventListener('kiosk:back', ...)`.
  Kotlin dispatches that event through a one-liner bridge method
  `@JavascriptInterface fun registerBackHandler(cb: String)` — but honestly, the current
  one-line call is fine if we rename the function to live inside a ws4kp source module.
  Mark as `KEEP` in spirit: the string gets shorter but the call remains.

#### M2 — `MainActivity.kt:173` — onPause → `musicSetEnabled(false)`
- **JS injected**: `if(window.musicSetEnabled)window.musicSetEnabled(false);`
- **Trigger**: Activity `onPause()`.
- **Replacement**: `SOURCE_EDIT`.
  Use `webView.onPause()` + native `AudioManager.abandonAudioFocus()`. If the music
  player module is moved into ws4kp source, it can register a
  `document.addEventListener('visibilitychange', ...)` listener that pauses on hidden.
  WebView's `onPause()` already fires this. The explicit call becomes unnecessary.

#### M3 — `MainActivity.kt:187` — onResume → `musicSetEnabled(true)`
- **JS injected**: `if(window.musicSetEnabled)window.musicSetEnabled(true);`
- **Trigger**: Activity `onResume()`.
- **Replacement**: `DELETE` — same rationale as M2; `visibilitychange` fires on resume too.

#### M4 — `MainActivity.kt:310` — Clock overlay temp scraper
- **JS injected**:
  ```js
  (function(){var el = document.getElementById('Weather-CurrentTemp');
   if(el) return el.textContent || '';return '';})()
  ```
- **Trigger**: `updateClockOverlay()` runs every second during photo frame mode.
- **Replacement**: `BRIDGE_RPC`.
  Add `@JavascriptInterface fun getCurrentTempText(): String` that reads the ws4kp data
  store directly (not DOM). Actually, the ideal is the opposite direction: have ws4kp push
  the current temp into a Kotlin-visible SharedPreference once per minute via
  `Android.saveCustomSetting("current_temp_text", "54°")`, and the photo frame clock reads
  from prefs synchronously. Zero JS injection, zero DOM scraping. Every-second polling of
  the DOM is wasteful since the temp only updates every few minutes.

### 1.4 `SettingsDialog.kt`

All six `evaluateJavascript` calls here are settings-change notifications pushing a boolean
or number into JS functions like `applyCrtEffect`, `applyVcrEffect`, `musicSetVolume`,
`musicSetEnabled`, `musicSwitchSource`, `musicGetCurrentTitle`.

#### S1 — `SettingsDialog.kt:135` — `musicSetVolume(fraction)`
- **JS injected**: `if(window.musicSetVolume)window.musicSetVolume(<frac>);`
- **Trigger**: Music volume slider dragged.
- **Replacement**: `BRIDGE_RPC`.
  JS music module polls `Android.getCustomSetting("music_volume","50")` on a short interval,
  or subscribes via a tiny `@JavascriptInterface fun setMusicVolumeFromNative(pct: Int)` — but
  we want zero outbound calls, so: settings writer updates `music_volume` pref; music module
  in ws4kp source watches the pref via a `MutationObserver`-like poll (every 500 ms) or listens
  on `storage` events. Simpler: the music module is now **in ws4kp source**, so the settings
  dialog can't call into it — instead the settings dialog writes the pref and calls
  `webView.reload()` only for settings that can't be applied live, or the JS checks the pref
  each tick.

#### S2 — `SettingsDialog.kt:299` — `musicSetEnabled(bool)`
- **JS injected**: `if(window.musicSetEnabled)window.musicSetEnabled(<bool>);`
- **Trigger**: Music on/off switch toggled.
- **Replacement**: `BRIDGE_RPC` via shared pref polling — same as S1.

#### S3 — `SettingsDialog.kt:315` — `musicSwitchSource()`
- **JS injected**: `if(window.musicSwitchSource)window.musicSwitchSource();`
- **Trigger**: Music API enable/disable toggle.
- **Replacement**: `BRIDGE_RPC` — music module watches `music_api_enabled` pref. When it
  changes, module swaps source internally.

#### S4 — `SettingsDialog.kt:344` — `applyCrtEffect(bool)`
- **JS injected**: `if(window.applyCrtEffect)window.applyCrtEffect(<bool>);`
- **Trigger**: CRT scanline switch toggled.
- **Replacement**: `SOURCE_EDIT` + CSS.
  The CRT effect is pure CSS (a class `crt-on` on `#divTwc` that enables a stylesheet
  in `assets/css/crt-effect.css`). Move this to a ws4kp source module `kiosk/effects.mjs`
  that toggles the class based on `Android.getCustomSetting("crt_enabled","false")` on init
  and on a short poll. Kotlin writes the pref and does nothing else. Net: zero injection.

#### S5 — `SettingsDialog.kt:357` — `applyVcrEffect(bool)`
- **JS injected**: `if(window.applyVcrEffect)window.applyVcrEffect(<bool>);`
- **Trigger**: VCR effect switch toggled.
- **Replacement**: `SOURCE_EDIT` — same pattern as S4. The VCR overlay DOM elements
  (`.vcr-tracking`, `.vcr-static`, `.vcr-rec`) become part of `effects.mjs` that mounts on
  startup and hides/shows via CSS class toggle, driven by the preference.

#### S6 — `SettingsDialog.kt:417` — `musicGetCurrentTitle()`
- **JS injected**: `window.musicGetCurrentTitle ? window.musicGetCurrentTitle() : ''`
- **Trigger**: Settings dialog opens, displays "now playing".
- **Replacement**: `BRIDGE_RPC`.
  Music module writes current title to `SharedPreferences` via
  `Android.saveCustomSetting("now_playing", title)` each time the track changes (once).
  Kotlin reads it synchronously — no `evaluateJavascript` at all.

### 1.5 `PhotoFrameController.kt`

#### P1 — `PhotoFrameController.kt:63` — Pre-weather refresh
- **JS injected**: `if(window.refreshDisplays)window.refreshDisplays();`
- **Trigger**: Photo frame → weather mode transition, before showing WebView.
- **Replacement**: `SOURCE_EDIT`.
  Move the refresh trigger into ws4kp source so it runs on a `visibilitychange` or
  `pageshow` handler. When the WebView is re-shown after photo mode, ws4kp notices it's
  visible again and refreshes. Kotlin's job becomes just `webView.visibility = VISIBLE`
  and nothing else.

---

## Section 2 — `customize.js` bucket analysis

Total: **2653 lines** in a single IIFE.

| Bucket | Approx lines | % |
|---|---|---|
| A. DOM patches (branding, logo, title, backgrounds) | 520 | 19.6 |
| B. Behavior monkey-patches (none sizeable — _ot8Hold only) | 30 | 1.1 |
| C. Custom screens / overlays (classic displays, clock modal) | 920 | 34.7 |
| D. Display rotation controller (OT8) | 0 | 0.0 |
| E. TTS bridge (DOM scraping + cards + observer) | 380 | 14.3 |
| F. Data fetchers (RainViewer, NOAA extended, record temps) | 650 | 24.5 |
| G. Glue that must stay | ~150 | 5.7 |

Breakdown with line ranges:

### A — DOM patches (520 lines total)
- `applyDynamicBackground` + gradients: **lines 50-159** (110 lines)
- `applyLogo` + logo modal: **lines 161-354** (194 lines)
- `applyTitle`: **lines 462-489** (28 lines)
- `injectCSS` (links 6 stylesheets): **lines 31-48** (18 lines)
- `applyCrtEffect`: **lines 355-379** (25 lines)
- `applyVcrEffect` + timestamp updater: **lines 381-460** (80 lines)
- Main re-apply `MutationObserver`: **lines 2630-2650** (21 lines)
- NOAA city name override + observer: **lines 492-538** (47 lines)

**Top 3 functions by line count**:
1. `createLogoModal` (194 lines, 182-353)
2. `applyVcrEffect` + `updateVcrTimestamp` (80 lines, 388-451)
3. `applyDynamicBackground` + gradient helpers (110 lines, 76-159)

**Migration plan**: Most of this is already CSS-driven; the toggles just add/remove a class.
Move gradient logic into a `kiosk/theme.mjs` module in ws4kp source that sets CSS
custom properties on `:root` based on time-of-day + condition (reads
`currentweather.mjs`'s data directly, not the rendered DOM). `applyLogo`/`applyTitle`
become either ws4kp config constants or template EJS substitutions in
`src/ws4kp/server/index.ejs`. The logo modal becomes a native Android
`ChooseLogoDialog` (consistent with SettingsDialog pattern). CRT and VCR effect
classes become a `toggleClass` call in `kiosk/effects.mjs` driven by preference polling.
NOAA city override becomes part of `currentweather.mjs`'s location resolution — ws4kp
already has `getPoint()` helpers; use them instead of scraping.

**Effort**: Moderate (3-4 hours total across 4 small edits).

### B — Behavior monkey-patches (30 lines)
- `_ot8TtsStart`/`_ot8TtsDone` hold flag + safety timer: **lines 571-592** (22 lines)
- The `_ot8Hold` flag itself is set by a head-script `setInterval` wrapper — that wrapper is
  in `index.html` inlined before ws.min.js loads (see `assets/ws4kp/index.html`).

**Top 3**: Only two functions here; not ranked.

**Migration plan**: Once the TTS active flag is polled (Section 1 L1), the hold mechanism
becomes an internal ws4kp concern in `navigation.mjs`. Delete the flag; replace with
`if (window.Android?.isTtsActive?.()) return` guard inside ws4kp source's `navTo` /
`timeToUpdate`. The `setInterval` monkey-patch in the head script can then be removed
entirely.

**Effort**: Trivial (<1 hour — small surgical change in `navigation.mjs`).

### C — Custom screens and overlays (920 lines)
- Clock modal (HTML/CSS/alarm/fire/snooze): **lines 1233-1499** (267 lines)
- Classic displays CSS + 3 displays (record temps, current temps, trivia):
  **lines 1933-2589** (657 lines)

**Top 3**:
1. `initClassicDisplays` + all sub-functions (657 lines, 1933-2589)
2. `createClockModal` + alarm handlers (267 lines, 1239-1469)
3. `fetchRecordTemps` (91 lines, 2094-2184)

**Migration plan**:
- Classic displays become **new ws4kp display modules** extending `weatherdisplay.mjs`,
  registered in `navigation.mjs` like the existing displays. They use ws4kp's built-in
  templating, data fetching, and display-rotation integration. Each gets its own
  `.mjs` file: `record-temps.mjs`, `current-temps.mjs`, `weather-trivia.mjs`. The trivia
  array moves to `server/data/trivia.json`. The `classicCycleCount` / manual MutationObserver
  cycling code (lines 2438-2543) is **deleted entirely** because ws4kp's own navigation
  already cycles registered displays.
- Clock modal is replaced by a native Android `ClockDialog` `DialogFragment`. The 30 s
  alarm-polling setInterval pattern is replaced by `AlarmManager.setExact()` which is
  already the intent of `LocationBridge.setAlarm()`.

**Effort**: Significant (4-6 hours — three new ws4kp modules + a native dialog).

### D — Display rotation controller (0 lines)
OT8 has **no explicit scheduler** in `customize.js`. The current behavior relies on ws4kp's
own rotation + `_ot8Hold` to pause it during TTS. The TTS observer (bucket E) *is* the only
thing that drives custom behavior around rotation. No migration work here — rotation is
already ws4kp-owned.

### E — TTS bridge (380 lines)
- `resolveCity` IIFE: **lines 492-529** (38 lines)
- `expandDay` / `expandAbbrevs`: **lines 540-569** (30 lines)
- `ttsCards` dictionary with `build()` functions for 13 displays: **lines 599-735** (137 lines)
- `speakForDisplay`: **lines 738-763** (26 lines)
- `initTtsObserver` MutationObserver + page-change detection: **lines 770-843** (74 lines)
- `_ot8TtsStart` / `_ot8TtsDone`: accounted in bucket B

**Top 3**:
1. `ttsCards` + `build()` functions (137 lines, 599-735)
2. `initTtsObserver` (74 lines, 770-843)
3. `resolveCity` (38 lines, 492-529)

**Migration plan**: The DOM-scraping approach in `ttsCards.build(el)` scrapes pixels that
ws4kp **already has as structured data** inside each display module's `getData()` call. Move
each card's text-building logic **into the corresponding ws4kp display module**. For example,
`currentweather.mjs`'s `populate()` already has `this.data.Temperature`, `this.data.Conditions`,
`this.data.station.properties.name`. At the end of `populate()`, emit
`window.Android.speak(buildCurrentWeatherTts(this.data))`. No MutationObserver, no DOM
regex, no page-count tracking, no debouncing. The per-display `build()` functions become
13 pure functions in `kiosk/tts-text.mjs` that accept ws4kp's data objects and return the
spoken text. Then `LocationBridge.textToClipKeys()` can stay as-is because the text contract
is unchanged.

**Effort**: Significant (4-5 hours — touches 13 display modules, but each edit is 3-5 lines).

### F — Data fetchers (650 lines)
- RainViewer radar overlay (tiles, bounds, composite, XHR loader, observer):
  **lines 845-1231** (387 lines)
- NOAA extended forecast 5-day override (parser, icon mapper, cache, observer):
  **lines 1501-1931** (431 lines). Note that per memory, this is currently disabled
  in `initCustomize()` (see line 2614 comment).
- NOAA record temperatures fetch: part of bucket C (counted there).

**Top 3**:
1. Extended-forecast module (431 lines, 1501-1931) — currently disabled
2. RainViewer module (387 lines, 845-1231)
3. None — the top two dominate

**Migration plan**:
- **RainViewer** is the biggest win. It becomes `kiosk/radar-rainviewer.mjs` that *replaces*
  ws4kp's existing `radar.mjs` data source (or ships as an alternative preloaded alongside).
  Delete the MutationObserver that fights ws4kp for `.scroll-area`. In source, the module is
  a drop-in `RadarDisplay` subclass. All the slippy-map math and tile compositing stays
  the same; only the glue changes.
- **Extended forecast**: Since the 5-day override is disabled anyway and ws4kp renders 3 days
  natively, the simplest migration is to **delete the whole block** (saving 431 lines). If
  users want 5 days, extend `extendedforecast.mjs` in ws4kp source to request more periods.

**Effort**: Moderate (2-3 hours for RainViewer module; trivial for deleting the disabled
extended forecast code).

### G — Glue that stays (~150 lines)
- IIFE wrapper, `loadCustom`, `getDisplayMode`, `isEnhancedMode`: **lines 1-28**
- `getUserLatLon` (URL query parser): **lines 1092-1112** (still needed since ws4kp passes
  lat/lon as query string)
- `initCustomize()` function body glue: **lines 2593-2650**
- Window function aliases for the few remaining bridge calls that can't be eliminated

**Migration plan**: This shrinks to about 40 lines once buckets A-F are moved. What remains
is the preference polling layer (`loadCustom`) and the entry-point that wires the kiosk
modules into ws4kp's lifecycle.

**Effort**: Trivial.

---

## Section 3 — Migration order (impact-vs-effort checklist)

Each item is independently buildable and flashable. Dependencies are listed where one edit
would break another if done out of order.

### Phase A — Foundation (do these first, no behavior changes)

- [ ] **1. Mirror `customize.js` into `src/ws4kp/server/scripts/modules/kiosk/entry.mjs`.**
  - Buckets: all
  - Kotlin: none yet
  - ws4kp: new directory `kiosk/`, new `entry.mjs` with a stub init
  - Accept: `npm run build` in `src/ws4kp/` produces a bundle; kiosk app loads it identically
    to current behavior (kiosk bridge still loads `customize.js` for now).
  - Deps: none.

- [ ] **2. Add `loadCustom`/`preference polling` helper module to ws4kp source.**
  - Buckets: G
  - Kotlin: none
  - ws4kp: `kiosk/prefs.mjs` wrapping `window.Android.getCustomSetting`.
  - Accept: one module re-exports `loadCustom` identical to current impl.
  - Deps: 1.

### Phase B — Low-risk deletions and cleanups

- [ ] **3. Delete disabled extended-forecast 5-day override (431 lines).**
  - Buckets: F
  - Kotlin: none
  - ws4kp: none
  - Accept: `customize.js` compiles, 3-day forecast still shows normally in app.
  - Deps: none.

- [ ] **4. Replace `applyCrtEffect` and `applyVcrEffect` with preference-watching module.**
  - Buckets: A, and kills S4, S5
  - Kotlin: `SettingsDialog.kt:344, 357` — remove the two `evaluateJavascript` lines.
  - ws4kp: `kiosk/effects.mjs` polls `crt_enabled`/`vcr_enabled` prefs every 500 ms.
  - Accept: toggle CRT/VCR in Settings → visible change within 1 s with no JS injection.
  - Deps: 2.

- [ ] **5. Move music ducking to native `AudioManager` focus.**
  - Buckets: kills L3, L4
  - Kotlin: `LocationBridge.kt:202-218` — replace with `requestAudioFocus`/`abandonAudioFocus`.
  - ws4kp: none (music element already honors focus).
  - Accept: TTS still ducks music; no `window.musicDuck`/`musicUnduck` globals needed.
  - Deps: none.

### Phase C — TTS hold refactor (highest-risk area)

- [ ] **6. Add `@JavascriptInterface fun isTtsActive(): Boolean`.**
  - Buckets: kills L1, L2 dependencies
  - Kotlin: `LocationBridge.kt` — new method returns `speakingNow || ttsReady-and-speaking`.
  - ws4kp: none yet.
  - Accept: JS console `Android.isTtsActive()` returns false when idle, true during speech.
  - Deps: none.

- [ ] **7. Replace `_ot8Hold` with `isTtsActive()` poll in ws4kp `navigation.mjs`.**
  - Buckets: B, kills L1 and L2 fully
  - Kotlin: `LocationBridge.kt:110, 119, 128, 173, 181, 190, 247, 256` — delete 8 lines.
  - ws4kp: `navigation.mjs` — guard `timeToUpdate`/`navTo` with
    `if (window.Android?.isTtsActive?.()) return;`.
  - Accept: Speech plays on a display transition, display does not advance mid-speech, advances
    within 500 ms of `onDone`.
  - Deps: 6.

### Phase D — Branding and theming

- [ ] **8. Move `applyDynamicBackground` + gradients to `kiosk/theme.mjs`.**
  - Buckets: A
  - Kotlin: none
  - ws4kp: new `kiosk/theme.mjs` reads `currentweather.mjs` data module directly.
  - Accept: Background gradient changes based on condition without DOM scraping.
  - Deps: 1.

- [ ] **9. Move `applyLogo` and `applyTitle` into EJS template substitution.**
  - Buckets: A
  - Kotlin: none
  - ws4kp: `server/index.ejs` — interpolate title and logo src from config.
  - Accept: Bundled `index.html` contains the correct logo and title without MutationObserver
    re-application.
  - Deps: 1.

- [ ] **10. Replace logo modal with native `ChooseLogoDialog`.**
  - Buckets: A (194 lines deleted)
  - Kotlin: new `ChooseLogoDialog.kt` modeled on `SettingsDialog.kt`.
  - ws4kp: none
  - Accept: Long-press logo → native dialog; selected logo persists across reload.
  - Deps: 9.

### Phase E — Photo frame and clock

- [ ] **11. Replace `updateClockOverlay`'s DOM scrape with preference read.**
  - Buckets: kills M4
  - Kotlin: `MainActivity.kt:310-322` — read `SharedPreferences` "current_temp_text" instead.
  - ws4kp: `currentweather.mjs` — at end of `populate()`, call
    `window.Android.saveCustomSetting("current_temp_text", this.data.Temperature + "°")`.
  - Accept: Photo frame mode shows current temp without polling WebView DOM.
  - Deps: 1.

- [ ] **12. Delete `refreshDisplays()` call in `PhotoFrameController`.**
  - Buckets: kills P1
  - Kotlin: `PhotoFrameController.kt:63` — remove the call.
  - ws4kp: `navigation.mjs` — on `pageshow`/`visibilitychange` to visible, force refresh.
  - Accept: Photo→weather transition shows fresh data without JS injection.
  - Deps: 1.

- [ ] **13. Replace clock modal + alarm with native `ClockDialog` DialogFragment.**
  - Buckets: C (267 lines deleted), kills L8
  - Kotlin: new `ClockDialog.kt`, use `AlarmManager.setExact` instead of setInterval.
  - ws4kp: none
  - Accept: Tap clock → native dialog; alarms persist across reload; delete
    `createClockModal` / `openClockModal`.
  - Deps: none.

### Phase F — TTS text builders (source-side)

- [ ] **14. Move `ttsCards.build()` for `current-weather` into `currentweather.mjs`.**
  - Buckets: E
  - Kotlin: none
  - ws4kp: at end of `populate()`, call `speakKioskText(buildCurrentTts(this.data))`.
  - Accept: On current-weather display show, exactly one TTS utterance is queued with the
    same text contract as before (verify `LocationBridge.textToClipKeys()` still matches
    `"Currently N degrees and X in CITY"`).
  - Deps: 7.

- [ ] **15. Same treatment for `extended-forecast`, `local-forecast`, `hourly`, `hourly-graph`, `regional-forecast`, `almanac`, `travel`, `hazards`, `spc-outlook`, `latest-observations`, `radar`.**
  - Buckets: E
  - Kotlin: none
  - ws4kp: one edit each in the corresponding `.mjs`.
  - Accept: All 13 displays speak on entry with no MutationObserver running.
  - Deps: 14 (proves the pattern).

- [ ] **16. Delete `ttsCards`, `ttsObserver`, `speakForDisplay`, `initTtsObserver` from customize.js.**
  - Buckets: E (380 lines deleted)
  - Kotlin: none
  - ws4kp: none
  - Accept: Zero DOM-observer activity for TTS; speech still works for all 13 displays.
  - Deps: 15.

### Phase G — Classic displays and RainViewer

- [ ] **17. Convert `record-temps`, `current-temps`, `weather-trivia` into ws4kp display modules.**
  - Buckets: C (657 lines deleted)
  - Kotlin: none
  - ws4kp: new `record-temps.mjs`, `current-temps.mjs`, `weather-trivia.mjs`, registered in
    `navigation.mjs`. Trivia moves to `server/data/trivia.json`.
  - Accept: Three new displays appear in ws4kp's rotation; no manual cycling code runs.
  - Deps: 1, 15.

- [ ] **18. Convert RainViewer override into `radar-rainviewer.mjs`.**
  - Buckets: F (387 lines moved, not deleted)
  - Kotlin: none
  - ws4kp: new module replaces/extends `radar.mjs` data source.
  - Accept: Radar display shows RainViewer tiles at same zoom/opacity as before; no
    `.scroll-area` MutationObserver.
  - Deps: 1.

### Phase H — Music + Settings cleanup

- [ ] **19. Music module reads prefs on tick; delete all `window.music*` globals.**
  - Buckets: A/F, kills S1, S2, S3, S6, M2, M3
  - Kotlin: `SettingsDialog.kt:135, 299, 315, 417`, `MainActivity.kt:173, 187` — delete.
  - ws4kp: `kiosk/music.mjs` polls `music_volume`, `music_enabled`, `music_api_enabled`,
    and writes `now_playing` pref on track change.
  - Accept: Settings sliders still work; onPause pauses music via `visibilitychange`.
  - Deps: 1.

- [ ] **20. Final audit — confirm bootstrap IIFE in `KioskWebViewClient.kt:190` is the
      only injection and plan its removal.**
  - Buckets: all
  - Kotlin: eventually delete `assetFiles` list and `view.evaluateJavascript` call once all
    six legacy JS files have been moved into ws4kp source and are part of `ws.min.js`.
  - ws4kp: ensure `kiosk/entry.mjs` is imported from `index.ejs`.
  - Accept: ~~`grep -R "evaluateJavascript" src/retroweather/app/src/main/java/`~~
    returns only the back-button bridge (M1) — one genuine keeper.
  - Deps: 1-19.

---

## Section 4 — Risks and watchouts

**a) Boot screen `#loading` contract.** The id `loading` is referenced by `ws.min.js` for
dismissal. Do NOT rename it, do NOT restructure its DOM, do NOT replace it with a React or
native overlay without first patching `ws4kp` source to expose a programmatic dismissal hook.
See `customize.js:472-473` where we only touch `.version` text inside it — that's the safe
surface.

**b) Display rotation ↔ OT8 schedule coupling.** ws4kp's rotation is driven by
`navigation.mjs` `timeToUpdate()` which calls `navTo` on a timer. The OT8 "hold" is a
`_ot8Hold` flag checked inside a `setInterval` monkey-patch installed from the inline head
script in `assets/ws4kp/index.html`. **Do NOT remove that monkey-patch until Item 7 is
complete** — otherwise rotation advances mid-speech. Item 7 replaces the check with
`isTtsActive()` inside ws4kp source, at which point the head-script wrapper can be deleted.

**c) TTS timing.** `LocationBridge.speak()` calls `_ot8TtsStart` *synchronously* before
`vocalLocal.speakClips()` (lines 255-262) so the hold engages before audio begins.
If you change ordering, ws4kp will race ahead half a screen before hold engages. Preserve
this ordering even when converting to `BRIDGE_RPC`: set `speakingNow = true` before the JS
poll could possibly next run.

**d) Clip-key contract with `LocationBridge.textToClipKeys()`.**
`LocationBridge.kt:273-468` is a regex-based text-to-clip translator with branches keyed on
specific prefixes: `"Currently"`, `"Current conditions"`, `"Extended forecast"`,
`"Your local doppler radar for"`, `"Latest observations"`, `"Local forecast"`, `"Your hourly"`,
`"Hourly temperature"`, `"Regional"`, `"Advanced radar"`, `"Live webcam"`, `"Air quality"`,
`"The air quality"`, `"Pollen forecast"`, `"The almanac"`, `"The travel"`,
`"Storm prediction"`, `"Weather alert"`, `"Booting"`, `"Now it's time"`, `"Alarm"`, `"Snoozed"`.
**When moving text-building into ws4kp source modules, the exact prefixes and phrasing MUST
be preserved** — every word after the prefix is parsed by regex to pick clip keys like
`temp/54`, `day/monday`, `high/68`, `city/bernalillo`. If you abbreviate "Current conditions"
to "Currently" or vice versa, half the clip lookups will miss.

**e) `getUserLatLon()` URL dependency.** Lat/lon is passed via the URL query string
(`?latLon={"lat":...,"lon":...}`) by `MainActivity.buildInitialUrl()`. ws4kp source reads
this too. Any refactor that changes how location is passed into the WebView must update
**both** `getUserLatLon` (customize.js:1094) **and** ws4kp's internal location resolution.
Alternative: expose `@JavascriptInterface fun getLatLon(): String` returning
`{"lat":X,"lon":Y}` JSON and have ws4kp source consume that. Consolidating this early
(perhaps as Item 6.5) would reduce the fragility.

**f) `WebViewAssetLoader` path handlers.** `KioskWebViewClient.kt:22-44` rewrites
`/data/`, `/scripts/`, `/images/` to `ws4kp/` subfolders. Anything moved into ws4kp source
must still end up under those prefixes at build time — the handlers will not serve from
new locations. Check `src/ws4kp/` Vite/webpack output paths before moving files that ws4kp
requests via absolute paths.

**g) `resolvedCity` mutation observer (customize.js:513-524)** re-writes
`#current-weather-html .location` every time ws4kp renders it. Once the NOAA city override
is moved into `currentweather.mjs` source, **delete this observer** — otherwise two
observers fight for the same element.

**h) `PhotoFrameController.refreshDisplays` timing.** The pre-weather refresh call
(`P1`) runs before the WebView is shown. The ws4kp side sees a visible-then-hidden-then-visible
sequence, which may trigger repeated `visibilitychange` handlers. If Item 12 is done, ensure
the source-side refresh debounces by at least 500 ms.

**i) `SettingsDialog` live-preview path.** Several settings (CRT, VCR, music volume) are
expected to preview live as the user drags the slider. When migrating to the poll-pref model,
use a short poll interval (~200-500 ms) for pref keys marked as "live-preview" so the feel
stays responsive — 1000 ms feels laggy for volume sliders.

**j) Do NOT delete `initCustomize()` until Phase H is complete.** Other modules reference
globals (`window.openLogoModal`, `window.applyCrtEffect`, `window.openClockModal`) that are
defined inside it. Delete these in reverse order of the checklist.

---

## Appendix — Files referenced

- `/home/reaver/Documents/GitHub/frameo_mod/src/retroweather/app/src/main/java/com/weatherstartv/KioskWebViewClient.kt`
- `/home/reaver/Documents/GitHub/frameo_mod/src/retroweather/app/src/main/java/com/weatherstartv/LocationBridge.kt`
- `/home/reaver/Documents/GitHub/frameo_mod/src/retroweather/app/src/main/java/com/weatherstartv/MainActivity.kt`
- `/home/reaver/Documents/GitHub/frameo_mod/src/retroweather/app/src/main/java/com/weatherstartv/SettingsDialog.kt`
- `/home/reaver/Documents/GitHub/frameo_mod/src/retroweather/app/src/main/java/com/weatherstartv/PhotoFrameController.kt`
- `/home/reaver/Documents/GitHub/frameo_mod/src/retroweather/app/src/main/assets/customize.js`
- `/home/reaver/Documents/GitHub/frameo_mod/src/ws4kp/server/scripts/modules/navigation.mjs`
- `/home/reaver/Documents/GitHub/frameo_mod/src/ws4kp/server/scripts/modules/currentweather.mjs`
- `/home/reaver/Documents/GitHub/frameo_mod/src/ws4kp/server/scripts/modules/radar.mjs`
- `/home/reaver/Documents/GitHub/frameo_mod/src/ws4kp/server/scripts/modules/extendedforecast.mjs`
- `/home/reaver/Documents/GitHub/frameo_mod/src/ws4kp/server/scripts/modules/weatherdisplay.mjs`
