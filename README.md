<p align="center">
  <img src="images/WEATHER_onthe_8s_logo_BRANDED.webp" alt="On the 8's Logo" width="480">
</p>

<h1 align="center">On the 8's &mdash; Weather On The 8's</h1>

<p align="center">
  <em>A retro Weather Channel experience for Android, built on the WeatherStar-inspired platform</em>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/version-0.7.2-blue" alt="Version 0.7.2">
  <a href="#supported-platforms"><img src="https://img.shields.io/badge/Android-6.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 6.0+"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-orange" alt="GPL-3.0 License"></a>
  <img src="https://img.shields.io/badge/built%20with-Kotlin-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/engine-On the 8's engine-yellow" alt="On the 8's engine Engine">
</p>

<p align="center">
  <a href="https://falcontechnix.com/onthe8s/">Website</a> &bull;
  <a href="docs/JAILBREAK_GUIDE.md">Install Guide</a> &bull;
  <a href="#public-api">API</a> &bull;
  <a href="#building-from-source">Build</a> &bull;
  <a href="CHANGELOG.md">Changelog</a> &bull;
  <a href="#roadmap">Roadmap</a> &bull;
  <a href="#credits--acknowledgments">Credits</a>
</p>

---

## About

**On the 8's** is a kiosk weather display app inspired by The Weather Channel's classic "Local on the 8's" segment. It turns any Android device into a faithful recreation of the iconic automated weather broadcast, complete with WeatherStar-inspired retro graphics, smooth jazz music, and Allen Jackson AI voice announcements.

Built on Matt Walsh's [On the 8's engine (WeatherStar-inspired)](https://github.com/netbymatt/On the 8's engine) display engine, the app delivers pixel-perfect classic TWC graphics rendered in a WebView, with a native Kotlin shell providing voice narration, music streaming via the FalconTechnix API, Google Photos slideshow integration, and encrypted API key management.

The primary target hardware is the 7-inch Frameo digital photo frame -- a $40 device that becomes a dedicated, always-on weather display requiring zero interaction after setup. On the 8's also runs on phones, tablets, Android TV, and Android Auto.

---

## Screenshots

> Screenshots captured on a 7" Frameo frame (1280x800) and Android tablet.

| Current Conditions | Extended Forecast |
|---|---|
| ![Current Conditions](screenshots/ss_ot8.png) | ![Extended Forecast](screenshots/ss_ext.png) |

| Boot Screen | Settings Menu |
|---|---|
| ![Boot Screen](screenshots/ss_boot.png) | ![Settings Menu](screenshots/ss_menu.png) |

| Regional Forecast | Photo Slideshow Mode |
|---|---|
| ![Regional Forecast](screenshots/ss_v030.png) | ![Extended 2](screenshots/ss_ext2.png) |

---

## Hardware Target

### Primary: Frameo 7" Digital Photo Frame

| Spec | Detail |
|------|--------|
| **SoC** | Rockchip RK3128 (RK312x family) |
| **CPU** | ARM Cortex-A7 quad-core @ 1.2GHz |
| **GPU** | Mali-400 MP2 |
| **RAM** | 1GB DDR3 |
| **Storage** | 8GB eMMC |
| **Display** | 1280x800 IPS (7 inches) |
| **OS** | Android 6.0.1 (API 23) |
| **WebView** | Bromite 95 (Chromium-based) |
| **WiFi** | 802.11 b/g/n |

**Hardware limitations** that shaped every design decision:

- **NO WebGL support** -- all graphics are canvas 2D or CSS; no GPU-accelerated 3D
- **NO WebP image format** -- all bundled images are PNG/JPEG
- **ES5 JavaScript only** -- no arrow functions, no `let`/`const`, no template literals, no Promises; all JS is written in strict ES5 compatible with Chrome 30+
- **1GB RAM** -- aggressive memory management; voice clips streamed on demand, radar tiles recycled

### Also Tested On

| Device | Android Version | Status |
|--------|----------------|--------|
| Google Pixel 10 Pro XL | Android 16 Developer Preview | Works |
| Various Android tablets | Android 8 -- 15 | Works |
| Android 17 Beta (Pixel) | Android 17 | Works |

- **Theoretical oldest supported**: Android 5.0 (API 21, set by `minSdk`)
- **Tested up to**: Android 17 Beta

---

## Features

### Weather Displays (15+ screens)

- **Current conditions** -- temperature, humidity, wind speed/direction, barometric pressure, dew point, visibility, UV index
- **Extended forecast** -- multi-day outlook with high/low temperatures and condition icons (reads both pages)
- **Regional observations** -- nearby city temperatures and conditions with average temperature
- **Local forecast text** -- NOAA/National Weather Service detailed forecast narratives
- **NEXRAD Doppler radar** -- animated precipitation radar with RainViewer tile overlay
- **Advanced canvas-based radar map** -- CARTO dark base tiles + animated NEXRAD overlay + lightning strike data
- **Severe weather alerts** -- NWS watches, warnings, and advisories with visual indicators
- **Air quality index (AQI)** -- real-time data from Google Air Quality API with EPA color gauge
- **Pollen forecast** -- daily pollen levels from Google Pollen API
- **Random webcam display** -- live weather webcams via Windy API + NWS aviation cameras
- **Weather map overlays** -- satellite, wind, temperature, and precipitation maps via Windy API
- **Today/Tonight forecast variants** -- adapts display based on time of day
- **Automatic display cycling** -- rotates through weather screens on a configurable timer, just like the real broadcast
- **OT8 Display Controller** -- unified display rotation engine managing all screen transitions

### Allen Jackson AI Voice (Vocal Local)

- **Allen Jackson voice clone** -- RVC (Retrieval-based Voice Conversion) model trained on IntelliStar-era Weather Channel recordings from 101soundboards.com
- **839+ pre-recorded RVC clips** bundled in the APK across key categories (city, city_in, condition, connector, day, high, low, obs_count, state, temp, template, time, transition)
- **2,011 total clips** in the v4 generation manifest across 22 categories (including number, letter, digit, hazard, eas, aqi, pollen, forecast_body, unit, and all variants)
- **Concatenative speech system** -- assembles clips into natural-sounding weather announcements ("Currently fifty-four degrees under mostly clear skies in Albuquerque")
- **Piper TTS base engine** -- open-source neural text-to-speech (hfc_male model) provides the input for RVC voice conversion
- **3 variants per transition** for natural variety (random selection at runtime)
- **Graceful fallback** -- if voice clips are not cached, falls back to Android built-in TTS

### EAS Severe Weather Alerts

- **Emergency Alert System** integration with 853/960Hz SAME header tone
- Visual alert banners with NWS watch/warning/advisory classification
- Automatic alert cycling during severe weather events

### Music

- **Smooth jazz streaming** via FalconTechnix API -- 77+ tracks including the complete Trammell Starks "Music for Local Forecast" library, optimized for low-bandwidth streaming at 128kbps CBR. Replaces the original archive.org sources which streamed at much higher bitrates and had Weather Channel announcer voices baked into some tracks
- **Trammell Starks collection** -- 39 tracks across 3 CDs, the original smooth jazz composed exclusively for The Weather Channel (debut January 1, 1996)
- **Continuous background playback** -- smooth jazz plays behind all weather displays, ducking during voice announcements
- **Stream quality selection** -- 128kbps (Low) or 320kbps (High)

### TWC-Style Weather Ticker

- **Scrolling bottom bar** -- real-time weather data ticker scrolling across the bottom of the display, replicating the classic TWC lower-third crawl

### Visual Effects

- **CRT scanline overlay** -- authentic phosphor glow and scanline effects
- **VCR recording effect** -- optional VCR-style overlay for maximum retro nostalgia
- **Dynamic background gradients** -- background color shifts by time of day and current weather condition
- **Boot animation** -- crossfading logos with color-shifting glow on startup

### Photo Frame / Screensaver

- **Google Photos integration** -- connects via OAuth device code flow with QR code pairing
- **Ken Burns effect** -- slow pan and zoom during photo slideshow transitions
- **Photo slideshow mode** -- displays your photos as a screensaver between weather cycles

### Kiosk & Display

- **Launcher mode** -- registers as an Android launcher, replaces stock Frameo home screen
- **Auto-start on boot** -- begins weather display immediately when powered on
- **24-hour time format** -- because the Weather Channel never used AM/PM
- **Double-tap left/right navigation** -- tap sides of the screen to skip forward/back through displays
- **Long-press settings** -- hold 1.5 seconds to open the native Android settings dialog
- **Configurable via native Android settings dialog** -- brightness, music, voice, location, photos, alarms
- **Screen orientation** -- locked to landscape

### Security

- **AES-256-GCM encrypted key storage** via Google Tink (ChaCha20-Poly1305 on older devices)
- **HMAC-SHA256 signed API requests** with timestamp replay protection
- **App-signature-bound device registration** -- device identity tied to APK signing certificate
- **OAuth proxy architecture** -- Google API credentials never leave the server
- **Certificate validation** -- all API communication over HTTPS

---

## Architecture

### Overview

```
+-----------------------------------------------------------+
|                    Android App (Kotlin)                    |
|                                                           |
|  +------------------+  +------------------------------+   |
|  | MainActivity     |  | WebView                      |   |
|  | (Kiosk Shell)    |  | (On the 8's engine WeatherStar Engine)   |   |
|  |                  |  |                              |   |
|  | - Boot receiver  |  | - Weather graphics rendering |   |
|  | - Touch handler  |  | - Display cycle management   |   |
|  | - Settings UI    |  | - Retro animations & effects |   |
|  | - Alarm system   |  |                              |   |
|  +------------------+  +------------------------------+   |
|                                                           |
|  +------------------+  +------------------------------+   |
|  | VocalLocalService|  | MusicApiService              |   |
|  | - Clip caching   |  | - Stream management          |   |
|  | - Concatenation  |  | - Quality selection          |   |
|  | - RVC playback   |  | - Track metadata             |   |
|  +------------------+  +------------------------------+   |
|                                                           |
|  +------------------+  +------------------------------+   |
|  | GooglePhotos     |  | SecurePrefs                  |   |
|  | Service          |  | - AES-256-GCM encryption     |   |
|  | - OAuth flow     |  | - Android KeyStore / Tink    |   |
|  | - Slideshow      |  | - HMAC request signing       |   |
|  +------------------+  +------------------------------+   |
+-----------------------------------------------------------+
            |                    |                |
            v                    v                v
  +----------------+  +------------------+  +-----------+
  | FalconTechnix  |  | Weather APIs     |  | RainViewer|
  | Server         |  |                  |  | Radar API |
  | - Music stream |  | - Google Weather |  +-----------+
  | - Voice clips  |  | - NOAA/NWS      |
  | - OAuth proxy  |  | - Google AQI     |
  | - Device reg   |  | - Windy Maps    |
  +----------------+  +------------------+
```

### Design Principles

- **WebView-based rendering**: The On the 8's engine (WeatherStar-inspired) core display engine runs inside a hardware-accelerated WebView. All weather graphics are rendered identically to the original browser-based On the 8's engine.
- **Native Kotlin bridge**: Android-native services handle TTS playback, GPS location, music streaming, photo slideshows, and encrypted storage -- capabilities that cannot run inside a WebView sandbox.
- **Custom JS overlay system**: Six JavaScript files injected into the WebView extend On the 8's engine with On the 8's features:
  - `customize.js` -- viewport scaling, branding, dynamic backgrounds, CSS injection
  - `overlay.js` -- CRT/VCR effects, boot screen, ticker bar
  - `displays.js` -- additional screens (AQI, pollen, webcams, radar map)
  - `music.js` -- music ducking coordination with voice announcements
  - `settings.js` -- settings bridge (JS to Kotlin)
  - `location.js` -- location detection bridge
- **OT8 Display Controller**: Unified rotation engine managing all display transitions and timing
- **VocalLocal concatenative voice system**: Assembles pre-recorded Allen Jackson RVC clips into complete weather narration sentences
- **Encrypted API key storage**: AES-256-GCM via Android KeyStore ensures no secrets are stored in plaintext
- **CORS proxy**: FalconTechnix server proxies external API requests to avoid CORS restrictions in the WebView

### Source Files

```
src/retroweather/app/src/main/java/com/weatherstartv/
  MainActivity.kt              Main activity, WebView kiosk shell, touch handling
  BootReceiver.kt              Auto-start on device boot
  KioskWebViewClient.kt        WebView configuration and JavaScript bridge
  LocationBridge.kt            GPS + IP geolocation with fallback chain
  GoogleWeatherService.kt      Google Weather API client
  MusicApiService.kt           FalconTechnix music streaming client
  VocalLocalService.kt         Voice clip caching, concatenation, and playback
  GooglePhotosService.kt       Google Photos library access
  GooglePhotosAuthService.kt   OAuth device code flow
  GooglePhotosAuthDialog.kt    QR code display for photo authorization
  PhotoFrameController.kt      Photo slideshow scheduling and display
  PhotoSlideshowView.kt        Photo rendering with Ken Burns transitions
  SettingsDialog.kt            Settings overlay UI (native Android dialog)
  SecurePrefs.kt               Encrypted preferences (Tink AES-256-GCM)
  LauncherHelper.kt            Launcher/app dual mode management

src/retroweather/app/src/main/assets/
  customize.js                 Viewport scaling, branding, dynamic backgrounds
  overlay.js                   CRT/VCR effects, boot screen, ticker
  displays.js                  AQI, pollen, webcam, radar map screens
  music.js                     Music ducking and playback coordination
  settings.js                  Settings bridge (JS <-> Kotlin)
  location.js                  Location detection bridge
  voice/                       839+ Allen Jackson RVC voice clips (bundled subset)
  On the 8's engine/                       WeatherStar-inspired engine (HTML/CSS/JS)
  branding/                    Boot logos and TWC branding assets
  css/                         CRT effects, boot screen, forecast styles
```

### Tech Stack

| Component | Technology |
|-----------|-----------|
| App platform | Android (Kotlin), minSdk 21, targetSdk 35 |
| Weather display | On the 8's engine (WeatherStar-inspired) via WebView |
| Voice synthesis | Piper TTS (neural) -> RVC v2 (Allen Jackson model) |
| Encryption | Google Tink (ChaCha20-Poly1305 / AES-256-GCM) |
| Location | Google Play Services FusedLocationProvider |
| QR codes | ZXing barcode library |
| Build system | Gradle 8.x with Groovy DSL |

---

## Ancestry / Attribution

On the 8's stands on the shoulders of several open source projects and community efforts:

- **Forked from [netbymatt/On the 8's engine](https://github.com/netbymatt/On the 8's engine)** -- Matt Walsh's WeatherStar-inspired simulator, the core display engine that renders all weather graphics
- **Inspired by [cyberbalsa/retroweather](https://github.com/cyberbalsa/retroweather)** -- CRT scanline and VCR recording visual effects reference
- **Voice model**: Allen Jackson (TWC IntelliStar era) via RVC v2, trained on recordings from 101soundboards.com
- **Music**: Trammell Starks "Music for Local Forecast" smooth jazz collection + FalconTechnix streaming library (77+ tracks)

---

## Supported Platforms

| Platform | Status | Notes |
|----------|--------|-------|
| **Frameo 7" frames** (2020+) | Primary target | RK312x/RK3326, Android 6.0.1+ |
| **Frameo 10" frames** (2020+) | Supported | Better performance with 2GB RAM |
| **Android phones** | Supported | Android 5.0+ (API 21) |
| **Android tablets** | Supported | Best experience on 7-10" screens |
| **Android TV** | Supported | Leanback launcher integration |
| **Android Auto** | Supported | Car launcher projection |
| **Fire TV Stick** | Should work | Sideload via ADB |

---

## Installation

### Quick Install (USB + ADB)

```bash
# 1. Enable Developer Options on the frame
#    Settings > About > tap "Build Number" 7 times
#    Developer Options > USB Debugging > ON

# 2. Connect via USB and install
adb install onthe8s-v0.7.2.apk

# 3. Set as default launcher (replaces Frameo home screen)
adb shell cmd package set-home-activity com.onthe8s/com.weatherstartv.MainActivity
```

### Deploying to Frameo via WiFi

```bash
adb connect <frame-ip>:5555
adb push app/build/outputs/apk/debug/onthe8s-v0.7.2.apk /sdcard/onthe8s.apk
adb shell su -c 'pm install -r /sdcard/onthe8s.apk'
```

### Other Installation Methods

See the full **[Installation Guide](docs/JAILBREAK_GUIDE.md)** for detailed instructions covering:

- **Method 1: USB from PC** -- most reliable, one command
- **Method 2: SD Card Sideload** -- no computer needed, just a microSD card
- **Method 3: Phone via ADB** -- use your Android phone as an ADB host over USB OTG or WiFi
- **Method 4: Web-Based Installer** -- open a URL on the frame's browser (planned)
- **Method 5: Automated Setup Script** -- single command does everything

### Restoring Frameo

```bash
# Re-enable Frameo as the launcher
adb shell cmd package set-home-activity net.frameo.frame/.MainActivity

# Or simply uninstall On the 8's
adb uninstall com.onthe8s
```

---

## Configuration

### First Launch

On first launch, On the 8's will:

1. Request location permission (or detect via IP geolocation)
2. Silently register with the FalconTechnix API server to obtain a music streaming key
3. Begin the weather display cycle with music

No manual configuration is required for basic operation.

### Settings

Long-press the screen (1.5 seconds) to open the settings overlay:

| Setting | Description |
|---------|-------------|
| **Location** | Auto (GPS + IP geolocation) or manual latitude/longitude entry |
| **Re-detect** | Clear saved location and re-run detection |
| **Music** | On / Off, stream quality (128k / 320k) |
| **Voice** | Enable/disable Vocal Local voice announcements |
| **Display** | Brightness control, CRT effects toggle |
| **Photos** | Google Photos sign-in via QR code, slideshow interval |
| **Alarm** | Set wake-up alarms with weather announcements |
| **24hr Time** | Toggle 24-hour time display |

---

## Building from Source

### Prerequisites

- JDK 17
- Android SDK with API 35 (compileSdk)
- Gradle 8.x
- Git

### Build

```bash
cd src/retroweather
export JAVA_HOME=/path/to/jdk17
./gradlew assembleDebug
```

The APK will be at:

```
app/build/outputs/apk/debug/onthe8s-v0.7.2.apk
```

### Release Build

```bash
# Set up signing (interactive)
./setup-signing-secrets.sh

# Build signed release
./build.sh

# Output: app/build/outputs/apk/release/onthe8s-v0.7.2.apk
```

### Running Tests

```bash
./gradlew test
```

---

## Voice Clip Generation

The voice pipeline generates Allen Jackson-style weather narration clips in two stages: Piper TTS produces base audio, then RVC converts it to match Allen Jackson's voice.

```bash
cd voice_clips

# Preview the full manifest (2,011 clips across all categories)
python3 generate_v4.py --manifest-only

# Generate base clips via Piper TTS
python3 generate_v4.py

# Convert to Allen Jackson voice via RVC
python3 rvc_convert.py
```

### Clip Categories (v4 manifest -- 2,011 total)

| Category | Count | Examples |
|----------|-------|---------|
| `number/` | 1,000 | Standalone 0--999 for arbitrary number reading |
| `temp/` | 181 | "-40 degrees" through "140 degrees" |
| `high/` | 141 | "with a high of 0" through "with a high of 140" |
| `low/` | 141 | "and a low of -40" through "and a low of 100" |
| `city/` | 110 | "albuquerque", "new_york", "salt_lake_city" |
| `city_in/` | 110 | "in albuquerque", "in new york" |
| `transition/` | 62 | "current_intro", "extended_intro", "radar_intro" (2--4 variants each) |
| `condition/` | 43 | "clear", "mostly_clear", "heavy_snow", "thunderstorms" |
| `day/` | 28 | "monday" through "sunday" (3 variants), "today", "tonight", "tomorrow" |
| `hazard/` | 28 | NWS alert types: "tornado_warning", "blizzard_warning", etc. |
| `letter/` | 26 | A--Z for Amber Alert license plates |
| `time/` | 26 | "1_am" through "12_pm", "noon", "midnight" |
| `obs_count/` | 20 | "one station reporting" through "twenty stations reporting" |
| `forecast_body/` | 16 | NWS forecast fragments: "highs_near", "chance_of_rain" |
| `state/` | 15 | "across New Mexico", "across Arizona", etc. |
| `connector/` | 12 | "with_avg_temp", "sunrise_at", "stations_reporting" |
| `digit/` | 10 | Individual 0--9 readout |
| `eas/` | 9 | "take_cover", "amber_alert", "this_is_a_test" |
| `pollen/` | 9 | Pollen types (tree, grass, weed) + levels (low, high) |
| `template/` | 8 | "booting", "on_the_8s", "alarm", "snooze" |
| `unit/` | 8 | "percent", "miles_per_hour", "millibars" |
| `aqi/` | 6 | "good", "moderate", "unhealthy", "hazardous" |

### Audio Specifications

- **Format:** MP3, 128kbps CBR, mono
- **Sample rate:** 22050 Hz
- **Normalization:** -3dB peak
- **Silence trimming:** 50ms max leading/trailing

For the full voice API specification, see **[Voice API Spec](docs/VOICE_API_SPEC.md)**.

---

## Project Structure

```
frameo_mod/
  README.md                    This file
  LICENSE                      GPL-3.0 license text
  CHANGELOG.md                 Version history
  API_DOCS.md                  API documentation
  src/
    retroweather/              Android project root
      app/
        src/main/
          java/com/weatherstartv/   Kotlin source files (15 classes)
          assets/                   On the 8's engine engine + JS overlays + voice clips
          res/                      Android resources (layouts, drawables, values)
        build.gradle                App-level build config
      build.gradle                  Project-level build config
      gradlew                       Gradle wrapper
      build.sh                      Release build script
      setup-signing-secrets.sh      Signing keystore configuration
      screenshots/                  Play Store screenshots
      store/                        Store listing assets
      tests/                        Unit tests
  apk/                         Pre-built APK releases
  docs/
    JAILBREAK_GUIDE.md         Frameo installation guide (5 methods)
    SERVER_SETUP_GUIDE.md      FalconTechnix server setup
    VOICE_API_SPEC.md          Voice clip API specification
    SECURITY.md                Security audit and threat model
  voice_clips/                 Voice generation pipeline
    generate_v4.py             Current Piper TTS clip generator
    rvc_convert.py             RVC voice conversion script
    detect_voiceovers.py       Dirty track detection (music with baked-in voice)
    clip_manifest_v4.json      Full clip manifest (2,011 entries)
    rvc_model/                 Allen Jackson RVC model files
    raw/                       Raw Piper TTS output
    converted/                 RVC-converted clips
  music/                       Trammell Starks FLAC source files
  screenshots/                 App screenshots and captures
  images/                      Logos and branding assets
  scripts/                     ADB automation scripts
    01_connect.sh              Connect to frame via ADB
    02_device_info.sh          Gather device information
    03_disable_frameo.sh       Disable Frameo launcher
    04_install_apps.sh         Install apps on frame
    05_nav_helper.sh           Navigation key helper
```

---

## Troubleshooting

| Problem | Solution |
|---------|----------|
| "App not installed" | Enable Unknown Sources in Settings > Security |
| Frame won't show Developer Options | Long-press the "About" or "System" section header |
| ADB not detecting frame | Try a different USB cable (must support data, not charge-only) |
| App crashes on launch | Check logcat: `adb logcat -t 50 \| grep -i crash` |
| No music playing | Check internet connection. Long-press > Settings > Music > On |
| Location not detected | Grant location permission, or set manually in Settings |
| Voice clips not playing | Clips may still be downloading. Check Settings > Voice for status |
| Black screen after boot | WebView may need time to initialize. Wait 10-15 seconds |

### CRITICAL WARNING

> **NEVER** run `adb reboot bootloader` on a Frameo frame. This will **permanently brick** the device with no recovery option. Frameo frames have no fastboot recovery mode.

---

## Roadmap

| Milestone | Status | Description |
|-----------|--------|-------------|
| **React + Vite rewrite** | In progress | Core display engine being rewritten from vanilla JS/WebView to React + Vite for maintainability, component isolation, and hot-reload development |
| **Web deployment** | Planned | Standalone web version at [falcontechnix.com/onthe8s](https://falcontechnix.com/onthe8s/) -- run On the 8's in any modern browser without the Android app |
| **Jim Cantore voice** | Research | Second AI voice option alongside Allen Jackson |
| **Improved radar engine** | Planned | Full-screen animated radar with storm tracking overlays |
| **OTA updates** | Planned | Self-updating APK via FalconTechnix server |

---

## Public API

On the 8's streams music and voice clips from the FalconTechnix API. Third-party clients are welcome to use the public endpoints documented below.

For the full specification with Kotlin code examples, see **[API_DOCS.md](API_DOCS.md)**.

**Base URL:** `https://falcontechnix.com/onthe8s/api.php`

**Authentication:** All requests (except registration) require the `X-OTE-Key` header with a 64-character hex API key obtained during device registration.

```
X-OTE-Key: <64-char-hex-api-key>
```

### 1. Register Device

**`POST`** with JSON body:

```json
{
    "action": "register",
    "device_id": "<unique-device-identifier>",
    "device_model": "Device Name",
    "os_version": "Android 14",
    "app_version": "0.7.2",
    "latitude": 35.0844,
    "longitude": -106.6504
}
```

Only `action` and `device_id` (min 8 characters) are required. Location fields are optional; the server falls back to IP geolocation if omitted.

**Response:**

```json
{
    "status": "ok",
    "api_key": "<64-char-hex-key>",
    "device_registered": true,
    "songs_available": 77,
    "api_version": "1.0.0",
    "server_time": 1712534400
}
```

Store the `api_key` securely. The handshake is deterministic -- the same `device_id` always returns the same key.

### 2. Get Song Catalog

**`GET ?action=songs`**

Returns the full list of available songs with metadata.

**Response:**

```json
{
    "status": "ok",
    "songs": [
        {
            "id": "01c5d79465fe150a",
            "artist": "Boney James",
            "title": "Lights Down Low",
            "filename": "Boney James - Lights Down Low.mp3",
            "size_bytes": 2317891,
            "added_at": "2026-04-07 05:15:38"
        }
    ],
    "total": 77,
    "server_time": 1712534400
}
```

### 3. Stream Song

**`GET ?action=stream&id=<song_id>`**

Streams an MP3 file. Supports HTTP `Range` requests for seeking and partial content (206 responses). Also supports `HEAD` requests for media player probing.

**Response headers:**
- `Content-Type: audio/mpeg`
- `Accept-Ranges: bytes`
- `Content-Length: <length>`
- `Content-Range: bytes <start>-<end>/<total>` (for 206 responses)

### 4. Submit Metrics

**`POST`** with JSON body:

```json
{
    "action": "metrics",
    "latitude": 35.0844,
    "longitude": -106.6504,
    "timezone": "America/New_York",
    "device_info": { ... },
    "app_performance": { ... }
}
```

Submit device telemetry every 15--30 minutes while the app is active. All fields except `action` are optional; see [API_DOCS.md](API_DOCS.md) for the full schema.

**Response:**

```json
{
    "status": "ok",
    "recorded": true,
    "server_time": 1712534400
}
```

### Error Handling

| HTTP Code | Meaning | Action |
|-----------|---------|--------|
| 200 | Success | -- |
| 206 | Partial Content | Range request fulfilled (streaming) |
| 400 | Bad Request | Check request format |
| 401 | Unauthorized | Re-register to obtain a fresh API key |
| 404 | Not Found | Invalid song ID |
| 429 | Rate Limited | Back off and retry |
| 500 | Server Error | Retry with exponential backoff |

---

## Credits & Acknowledgments

### Matt Walsh
Creator of **[On the 8's engine (WeatherStar-inspired)](https://github.com/netbymatt/On the 8's engine)** -- the WeatherStar 4000 display engine that is the foundation this entire project is built upon. His pixel-perfect recreation of the classic TWC graphics is what gives On the 8's its authentic retro feel.

### Falcon Technix
Developer of the On the 8's Android app, music streaming API, and Vocal Local voice system. The server infrastructure that ties everything together.

### Allen Jackson
The voice of The Weather Channel. His warm, professional narration on the WeatherStar XL and IntelliStar systems is the sound that millions associate with their local weather forecast. The AI voice clone in this project is a tribute to his contribution to broadcast meteorology.

### Trammell Starks
Composer of the iconic "Music for Local Forecast" smooth jazz library -- three CDs of original compositions that defined the sound of The Weather Channel for over a decade.

### Additional Credits

- **101soundboards.com** -- source recordings for Allen Jackson IntelliStar voice RVC training
- **cyberbalsa / retroweather** -- CRT/VCR visual effects reference
- **Rhasspy / Piper TTS** -- open-source neural text-to-speech engine ([github](https://github.com/rhasspy/piper))
- **sherpa-onnx / k2-fsa** -- Android TTS engine builds for mobile neural synthesis ([github](https://github.com/k2-fsa/sherpa-onnx))
- **RainViewer** -- free radar tile API for real-time precipitation data ([rainviewer.com](https://www.rainviewer.com/))
- **The Internet Archive** -- preserving the Trammell Starks music library ([archive.org](https://archive.org/details/307_20251106))
- **TWC Archive** -- documenting Weather Channel technology and music history ([twcarchive.com](https://www.twcarchive.com/))
- **TWC Classics** -- preserving classic Weather Channel audio (1986-2011) ([twcclassics.com](https://twcclassics.com/))
- **NOAA / National Weather Service** -- free, comprehensive weather data ([weather.gov](https://www.weather.gov/))
- **Google** -- Weather, Maps, Photos, Air Quality, and Pollen APIs
- **Windy.com** -- weather visualization API, map overlays, and webcams ([windy.com](https://www.windy.com/))
- **Google Tink** -- open-source cryptographic library ([github](https://github.com/tink-crypto/tink))
- **ZXing** -- barcode/QR code library ([github](https://github.com/zxing/zxing))
- **Anthropic / Claude** -- AI-assisted development partner throughout this project

---

## Community Resources

For those interested in the history and music of The Weather Channel:

**Spotify Playlists (curated by fans)**
- [Weather Channel Local on the 8s through the years](https://open.spotify.com/playlist/5Eirca3r15fFhGKYBOnL0T) -- 327 tracks by Patrick Simpson
- [TWC Local Forecast Music](https://open.spotify.com/playlist/00X2F9cOAKQAUHk12CBP3V) -- 1916 tracks by ERIC VOLK
- [Local on the 8s Smooth Jazz](https://open.spotify.com/playlist/4fy63sCR8lNnqj0U23yOjN) -- 217 tracks, 11.5K saves
- [The Weather Channel Soundtrack](https://open.spotify.com/playlist/6MGoRfJtcDhAglMdZaw642) -- 574 tracks by Chris Holmes

**Archives and Wikis**
- [TWC Classics](https://twcclassics.com/) -- audio clips, playlists, artist index (1986-2011)
- [TWC Archive Wiki](https://www.twcarchive.com/wiki/Music_on_The_Weather_Channel) -- comprehensive music documentation
- [Weather Channel Fandom Wiki](https://weatherchannel.fandom.com/wiki/Local_on_the_8s) -- Local on the 8s history

**Community**
- [Smooth Jazz on TWC's Local on the 8s Fans](https://www.facebook.com/SmoothJazzOnLOT8sFans/) -- Facebook group
- [Steve Hoffman Forums](https://forums.stevehoffman.tv/threads/weather-channel-background-music-for-local-on-the-8s.129272/) -- music identification thread

---

## License

This project is licensed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE) for the full text.

The On the 8's engine (WeatherStar-inspired) engine by Matt Walsh is licensed under the MIT License.

Trammell Starks' "Music for Local Forecast" recordings are streamed from the Internet Archive and are used in accordance with their preservation and access policies.

The Allen Jackson voice model is used as a tribute to his contribution to broadcast meteorology. This project is not affiliated with, endorsed by, or sponsored by The Weather Channel, The Weather Company, Allen Jackson, or any of their affiliates.

---

<p align="center">
  <img src="images/The_Weather_Channel_logo_1982-1996.svg.png" alt="The Weather Channel 1982-1996" width="200">
  <br><br>
  <em>"Your Local on the 8's."</em>
  <br><br>
  Made with care by <a href="https://falcontechnix.com">Falcon Technix</a>
</p>
