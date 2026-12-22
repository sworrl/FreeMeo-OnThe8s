<p align="center">
  <img src="src/freemeo-frame/assets/branding/logo_branded.webp" alt="FreeMeo: OnThe8s" width="460">
</p>

<h1 align="center">FreeMeo: OnThe8s</h1>

<p align="center">
  <em>Local-first replacement firmware/kiosk suite, phone companion app, and Windows controller for Frameo digital photo frames.</em>
</p>

<p align="center">
  <img alt="License" src="https://img.shields.io/badge/license-GPL--3.0-orange">
  <img alt="Frame Target" src="https://img.shields.io/badge/frame-Android%206.0%2B%20(RK312x%20%2F%20RK3326)-3DDC84">
  <img alt="Phone App" src="https://img.shields.io/badge/phone-Android%208.0%2B-3DDC84">
  <img alt="Core" src="https://img.shields.io/badge/core-Rust%20%2B%20Kotlin-C8902A">
</p>

<p align="center">
  <a href="#screenshots">Screenshots</a> &bull;
  <a href="#quick-start">Quick Start</a> &bull;
  <a href="#phone-converter--ownership-tiers">Phone Converter</a> &bull;
  <a href="#architecture">Architecture</a> &bull;
  <a href="#hardware-target">Hardware</a> &bull;
  <a href="#building-from-source">Build</a>
</p>

---

FreeMeo: OnThe8s turns inexpensive Android-based Frameo digital photo frames into an open-source, LAN-first photo frame and classic early-90s "Local on the 8's" weather broadcast kiosk. No Frameo cloud account, no telemetry, and no hardware modification required when Wi-Fi ADB (Frameo beta/dev mode) is enabled.

Your photos play full-screen with a native weather clock overlay, then automatically cut to a full WeatherStar-style local forecast at `:x8` past the hour with Allen Jackson concatenative voice narration, and cut cleanly back to photos when the cycle finishes.

---

## Screenshots

> Captured on a 7" Frameo digital photo frame (`1280x800`, Rockchip RK312x, Android 6.0.1).

| | |
|---|---|
| ![Current Conditions](screenshots/ss_ot8.png) | ![Extended Forecast](screenshots/ss_ext.png) |
| **Current Conditions.** Classic 90s TWC layout with live temperature, feels-like, dewpoint, wind, barometric pressure trend, visibility, and scrolling lower ticker. | **Extended Forecast.** Multi-day outlook with retro condition icons, high/low ranges, and precipitation outlook. |
| ![Regional Observations](screenshots/ss_v030.png) | ![Settings Menu](screenshots/ss_menu.png) |
| **Regional & Travel Views.** Nearby city observations, travel forecast tables, animated NEXRAD/RainViewer radar, AQI, pollen, and space weather. | **On-Frame Controls.** Long-press the screen (or drive remotely from Phone/Desktop) to adjust location, brightness, volume, voice, and display modes. |
| ![Boot Screen](screenshots/ss_boot.png) | ![Extended View](screenshots/ss_ext2.png) |
| **Boot & Kiosk Shell.** Launches directly into kiosk mode at power-on with automatic IP geolocation on fresh installs. | **Local Forecast & Narration.** Cycles through forecast pages while the native Android PCM stitcher plays Allen Jackson voice clips gaplessly. |

---

## What It Does

### On the Frame (`com.onthe8s`)
- **Photo Mode + Native Weather Clock**: Full-screen slideshow with Ken Burns/film photo effects, hardware-friendly `<= 1280x800` WebP caching, and a native Android clock overlay that ducks around photo subjects.
- **Seamless Frameo Photo Auto-Play & Background WebP Migration**: On newly converted Frameo frames, existing stock photos (`/sdcard/frameo_files/media`, `/sdcard/Pictures/Frameo`, `/sdcard/Frameo`, `/sdcard/DCIM/Frameo`) play immediately on first boot while `FrameoPhotoMigrator` converts them in the background to lightweight WebP without deleting originals.
- **"Local on the 8's" Weather Cycle**: At `:08`, `:18`, `:28`, `:38`, `:48`, and `:58`, switches from photos to weather screens (Current Conditions, Local Forecast, Extended Forecast, Regional Observations, Travel Forecast, Radar, Alerts, Air Quality, Space Weather, Webcams) and returns to photos on completion.
- **Gapless Allen Jackson Voice Stitcher**: Rust-driven state machine pairs 2,755+ voice clips with a native Android `AudioTrack` PCM stitcher (with `MediaPlayer` fallback) so announcements flow cleanly without WebView audio glitches.
- **Auto-Geolocation on First Boot**: Fresh installs default to `location_mode = auto` and geolocate via IP (`ipinfo.io` / `ipapi.co`), so friends and family frames pick up their local weather automatically.

### On Your Phone (`FreeMeo Link`, `com.falcontechnix.freemeolink`)
- **One-Tap Wi-Fi ADB Frameo Converter**: Scans your Wi-Fi `/24` subnet for beta/ADB-enabled Frameo frames (TCP `5555`), pushes the embedded clean `FreeMeo: OnThe8s` APK over standard ADB, grants storage permissions, sets the launcher, and starts the frame.
- **Frame Naming & Ownership Tiers**:
  - **My Frame**: saves to your phone, enables pairing, allows photo uploads.
  - **Family (Linked)**: saves to your phone, enables pairing, allows photo uploads.
  - **Friend (Handoff Only)**: flashes the frame, pushes their chosen frame name, and generates their QR + GitHub setup card **without** saving the frame to your phone, pairing your phone, or allowing photo sends.
- **QR Code + GitHub Share Kit**: Generates a shareable PNG invite card + link set with both a **Pair Frame QR** (`freemeo://pair?...`) and a **Download App QR** (`https://github.com/sworrl/FreeMeo-OnThe8s/releases/latest`).
- **Photo Sync & Remote Controls**: Upload WebP photos (with selectable EXIF privacy: `STRIP_ALL`, `LOCATION_DATE`, `FULL`), jump screens, toggle night mode, and push OTA updates.

### On Windows (`freemeo-desktop.exe`)
- **Live Frame Mirror & Controller**: Rust + WebView2 desktop console to view the frame live, scan your LAN, manage photos, configure settings, and push OTA APK updates.

---

## Architecture

```
+-------------------------------------------------------------------+
|                     Frameo Frame (Android 6.0+)                   |
|                                                                   |
|  +-----------------------------+   +---------------------------+  |
|  | MainActivity (Kotlin)       |   | Rust Core (libfreemeo_ffi)|  |
|  | - Immersive kiosk + clock   |   | - HTTP API (:8088)        |  |
|  | - PhotoCacheWorker (WebP)   |<->| - Kiosk UI (:8089)        |  |
|  | - FrameoPhotoMigrator       |   | - Weather / Space / AQI   |  |
|  | - VoiceStitcher (PCM)       |   | - HKDF/HMAC Pairing       |  |
|  +-----------------------------+   +---------------------------+  |
+---------------------------------+---------------------------------+
                                  ^
            LAN HTTP (:8088/:8089) | Standard ADB-over-TCP (:5555)
                                  v
+---------------------------------+---------------------------------+
|  Phone Companion (FreeMeo Link) |  Windows Controller             |
|  - Pure-Kotlin Wi-Fi ADB client |  - freemeo-desktop.exe          |
|  - Subnet scanner + 1-tap flash |  - Live screen mirror           |
|  - Naming & Ownership tiers     |  - OTA flasher & photo manager  |
|  - QR + GitHub Share Kit        |  - CLI (freemeo-cli)            |
+---------------------------------+---------------------------------+
```

---

## Quick Start

### 1. Convert a Frame from Your Android Phone (Recommended)

1. Install `FreeMeo-v2.2.0-release.apk` on your Android phone from [Releases](https://github.com/sworrl/FreeMeo-OnThe8s/releases/latest).
2. Enable beta / Wi-Fi ADB on the Frameo frame (so port `5555` is listening on the same Wi-Fi network as your phone).
3. Open **FreeMeo** on your phone -> **Deploy** tab -> tap **Scan WiFi for ADB Frames**.
4. Tap **Convert to FreeMeo**, enter a **Frame Name**, pick **My Frame**, **Family**, or **Friend Handoff**, and confirm.
5. If the frame prompts **Allow Wi-Fi debugging?**, tap **Allow**.
6. Once live, use the **Share QR + Links** dialog to hand off the frame setup to family or friends.

### 2. Manual Install via PC ADB

```sh
adb connect <FRAME_IP>:5555
adb install -r FreeMeo-OnThe8s-Rust-v9.6.0-android6.apk
adb shell pm grant com.onthe8s android.permission.READ_EXTERNAL_STORAGE
adb shell pm grant com.onthe8s android.permission.WRITE_EXTERNAL_STORAGE
adb shell am start -n com.onthe8s/com.weatherstartv.MainActivity
```

To restore the stock Frameo app later (stock photos in `/sdcard/frameo_files/media` are never deleted):

```sh
adb shell pm enable net.frameo.frame
adb shell am start -n net.frameo.frame/.MainActivity
```

---

## Hardware Target

| Spec | 7" / 10" Frameo Reference Hardware |
|---|---|
| **SoC / CPU** | Rockchip RK312x (ARM Cortex-A7 quad-core) or RK3326 |
| **RAM / Storage** | 1 GB RAM / 8 GB eMMC |
| **Display** | 1280x800 IPS landscape |
| **OS / WebView** | Android 6.0.1 (API 23) + Bromite 95 |

All Rust crates enforce `#![forbid(unsafe_code)]`, bounded caches/buffers, and dual-tier WebP photo sizing (`<= 1280x800` display, `<= 640x480` thumb, never upscaling) to keep RAM usage low on 1 GB devices.

---

## Privacy & Security Defaults

- **Zero baked-in secrets or personal data**: No API keys, pairing secrets, or personal coordinates/IPs are stored in defaults.
- **Per-frame pairing crypto**: Pairing uses a random 6-digit code, HKDF-SHA512 key derivation (`freemeo-pair-v1`), and HMAC-SHA512 request signatures (`X-Pair-*` headers) with replay nonce windows.
- **Standard ADB only**: Phone-to-frame conversion uses standard Android ADB RSA authentication (`CNXN` / `AUTH` / `SYNC` / `shell:`), with no root exploits or auth bypasses.

---

## Building from Source

### Prerequisites

- **Rust** (`stable`) + Android targets for frame FFI:
  ```sh
  rustup target add armv7-linux-androideabi aarch64-linux-android
  ```
- **JDK 17** and **Android SDK** (`compileSdk 35`, `build-tools 34.0.0`, NDK)

### Rust Workspace & Windows Desktop Controller

```powershell
cd src/freemeo-rust
cargo clippy --workspace --all-targets -- -D warnings
cargo test --workspace
.\build_desktop.ps1
```

### Frame APK (`com.onthe8s`)

```powershell
.\src\freemeo-android\build_android.ps1
```

### Phone Companion APK (`com.falcontechnix.freemeolink`)

```powershell
.\src\freemeo-link\build_link.ps1
```

`build_link.ps1` runs `testDebugUnitTest`, embeds the built Frame APK uncompressed into `app/src/main/assets/payload/freemeo-onthe8s.apk` (gitignored), and signs `FreeMeo-v2.2.0-release.apk`.

---

## Repository Structure

```
FreeMeo-OnThe8s/
├── src/
│   ├── freemeo-rust/       # Rust core, HTTP/kiosk server, FFI, CLI, Windows desktop app
│   ├── freemeo-android/    # Frame Android app (Kotlin + Rust FFI, WebP migrator, voice)
│   ├── freemeo-link/       # Phone companion app (Wi-Fi ADB converter, ownership, Share Kit)
│   └── freemeo-frame/      # Web kiosk assets, WeatherStar engine, voice manifest, icons
├── screenshots/            # On-device frame captures
├── voice_clips/            # Allen Jackson v4 clip generation scripts
├── jailbreak/              # Optional USB/MaskROM boot-patch tooling for non-ADB frames
├── adb_manager.py          # Python ADB utility GUI/CLI
└── photo_manager.py        # Python photo management utility
```

---

## License

Licensed under the [GNU General Public License v3.0](LICENSE).
