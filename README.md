# FreeMeo: OnThe8s

Open-source replacement firmware/kiosk suite, phone companion app, and Windows desktop controller for Android-based Frameo digital photo frames.

Turns a low-power Frameo frame (such as 7" and 10" RK312x / RK3326 Android 6+ frames) into a dedicated photo frame and classic early-90s "Local on the 8's" weather broadcast kiosk with local WebP photo optimization, gapless voice announcements, and zero cloud lock-in.

## Components

| Component | Path | Language / Target | Purpose |
|---|---|---|---|
| **Rust Core & Server** | `src/freemeo-rust` | Rust (`freemeo-core`, `freemeo-server`, `freemeo-ffi`, `freemeo-cli`) | Weather/celestial/space-weather engine, pairing HMAC auth, photo cache index, local HTTP API (`8088`) and kiosk UI (`8089`) |
| **Frame App** | `src/freemeo-android` | Kotlin + Rust FFI (`com.onthe8s`) | Android 6.0+ kiosk app (`armeabi-v7a`, `arm64-v8a`), dual-tier WebP photo cache, background Frameo-to-WebP migrator, gapless PCM voice stitcher, native photo-mode weather clock |
| **Phone Companion** | `src/freemeo-link` | Kotlin (`com.falcontechnix.freemeolink`) | One-tap Wi-Fi ADB Frameo converter, frame naming and ownership tiers (`My Frame`, `Family`, `Friend Handoff`), QR + link Share Kit, photo uploader |
| **Desktop Controller** | `src/freemeo-rust/crates/freemeo-desktop` | Rust + WebView2 (`freemeo-desktop.exe`) | Windows live frame mirror, remote control, OTA flasher, photo manager |

## Key Features

- **Photo Slideshow + Native Weather Clock**: Plays your photos full-screen with smooth transitions and a native Android clock overlay that ducks cleanly around subjects.
- **Classic "Local on the 8's" Cycle**: Automatically switches from photos to classic WeatherStar-style weather screens at `:x8` past the hour (Current Conditions, Extended Forecast, Regional Observations, Travel Forecast, Radar, Alerts, Air Quality, Space Weather) and returns to photos when done.
- **Seamless Frameo Photo Migration**: On converted Frameo frames, FreeMeo immediately auto-plays existing stock Frameo photos (`/sdcard/frameo_files/media`, `/sdcard/Pictures/Frameo`, etc.) while converting them in the background to lightweight `<= 1280x800` WebP without deleting originals.
- **Automatic First-Boot Location**: Fresh installs default to `location_mode = auto` and geolocate via IP (`ipinfo.io` / `ipapi.co`) on first boot so new users get local weather without manual coordinates.
- **One-Tap Phone Converter (Wi-Fi ADB)**: Scan your Wi-Fi for beta/ADB-enabled Frameo frames (TCP port `5555`), name the frame, choose ownership (`My Frame`, `Family`, or `Friend Handoff`), flash FreeMeo over standard ADB, and share a QR code + pairing link.
- **Friend Handoff Mode**: Flash and name a friend's frame and hand them their QR setup card without linking your phone or exposing your photo library.

## Quick Start for New Users

### Option 1: Convert a Frame from Your Android Phone (Easiest)

1. Install **FreeMeo** (`FreeMeo-v2.2.0-release.apk`) on your Android phone from [Releases](https://github.com/sworrl/FreeMeo-OnThe8s/releases/latest).
2. On the Frameo frame, enable beta / ADB-over-Wi-Fi (or connect it to the same Wi-Fi network as your phone with ADB on port `5555` active).
3. Open **FreeMeo** on your phone -> **Deploy** tab -> tap **Scan WiFi for ADB Frames**.
4. Tap **Convert to FreeMeo**, enter a frame name, pick **My Frame**, **Family**, or **Friend Handoff**, and confirm.
5. Tap **Allow** on the frame if Android prompts for Wi-Fi debugging authorization.
6. When conversion finishes, share the **QR + Links** setup card with whoever owns the frame.

### Option 2: Manual Install via PC ADB

1. Download `FreeMeo-OnThe8s-Rust-v9.6.0-android6.apk` from [Releases](https://github.com/sworrl/FreeMeo-OnThe8s/releases/latest).
2. Connect via ADB:
   ```sh
   adb connect <FRAME_IP>:5555
   adb install -r FreeMeo-OnThe8s-Rust-v9.6.0-android6.apk
   adb shell pm grant com.onthe8s android.permission.READ_EXTERNAL_STORAGE
   adb shell pm grant com.onthe8s android.permission.WRITE_EXTERNAL_STORAGE
   adb shell am start -n com.onthe8s/com.weatherstartv.MainActivity
   ```
3. To restore stock Frameo later (if installed):
   ```sh
   adb shell pm enable net.frameo.frame
   adb shell am start -n net.frameo.frame/.MainActivity
   ```

## Privacy & Clean Defaults

- Zero hardcoded personal API keys, tokens, or pairing secrets ship in the repository.
- First-boot settings default to `location_mode = auto` and detect city/coordinates dynamically.
- Pairing uses per-frame random 6-digit codes, HKDF-SHA512 key derivation, and HMAC-SHA512 request signing stored only on the frame and paired phones.

## Building from Source

### Prerequisites

- **Rust** (`stable`) with Android targets if building the frame APK:
  ```sh
  rustup target add armv7-linux-androideabi aarch64-linux-android
  ```
- **JDK 17** and **Android SDK** (`compileSdk 35`, `build-tools 34.0.0`, NDK)

### Rust Tests & Desktop App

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

`build_link.ps1` runs `testDebugUnitTest`, embeds the built Frame APK into `app/src/main/assets/payload/freemeo-onthe8s.apk` (gitignored), and signs `FreeMeo-v2.2.0-release.apk`.

## License

Licensed under the [GNU General Public License v3.0](LICENSE).
