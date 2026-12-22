# FreeMeo: OnThe8s (Rust)

Multi-platform Rust core, API/display server, CLI, and Android JNI library for FreeMeo: OnThe8s. Ports the vetted `v9.5.3` behavior (`CelestialEphemeris`, `AtmosphericOpticsSuite`, `SpaceWeatherClient`, `YouTubeChannelClient`, `PairingManager`, `SettingsStore` encrypted secrets, and the `v9.5.3` voice fixes) without Android-only runtime requirements.

## Crates

- `crates/freemeo-core`: Pure-Rust engine (weather via Open-Meteo + NWS, celestial ephemeris, atmospheric optics, stormglass, NOAA SWPC space weather, ChaCha20-Poly1305 encrypted secrets, Allen Jackson voice state machine + phrase stitcher, Fog-Bank/KVN-AUST plugin manager, photo slideshow manager, FreeMeo Link HMAC-SHA512 pairing).
- `crates/freemeo-server`: Axum/Tokio server exposing the `v9.5.3`-compatible API on `:8088`, the unified 1280x800 kiosk display on `:8089` (and `/display` on `:8088`), WeatherStar 4000+ assets under `/onthe8s/*`, and plugin cards under `/plugins/:id/*` with `window.pluginData`, `window.pluginConfig`, `window.pluginMeta`, and `window.Android` shim injection.
- `crates/freemeo-cli`: Binary `freemeo` for running the server locally or controlling a live Frameo over LAN (`status`, `ota`, `mode`, `speak`, `voice-stop`, `plugins`, `settings`, `screenshot`, `upload`).
- `crates/freemeo-ffi`: C FFI (`freemeo_start`, `freemeo_stop`, `freemeo_version`) and Android JNI (`com.weatherstartv.RustCore`) compiled as `libfreemeo_ffi.so` for `armeabi-v7a` (API 23) and `arm64-v8a` (API 23).

## Build and Test

```bash
cd src/freemeo-rust
cargo test --workspace
cargo build --release -p freemeo-cli
```

## Run Locally

```bash
./target/release/freemeo run --bind 127.0.0.1 --port 8088 --display-port 8089 \
  --assets ../freemeo-frame/assets \
  --data ./freemeo_data \
  --photos ../../screenshots
```

Open `http://127.0.0.1:8089/` for the 1280x800 kiosk display (hotkeys: `P` photo + advanced clock, `W` WeatherStar 4000+, `N` next photo, `1` Fog-Bank YouTube card, `2` KVN AUST card).

## Control a Live Frameo

```bash
./target/release/freemeo status --host http://192.168.1.100:8088
./target/release/freemeo plugins --host http://192.168.1.100:8088
./target/release/freemeo ota path/to/app.apk --host http://192.168.1.100:8088
```

## Android Cross-Compile (NDK 26.1 API 23)

Linkers are configured in `.cargo/config.toml`.

```bash
rustup target add armv7-linux-androideabi aarch64-linux-android
cargo build --release --target armv7-linux-androideabi -p freemeo-ffi -p freemeo-cli
cargo build --release --target aarch64-linux-android -p freemeo-ffi -p freemeo-cli
```

Outputs:
- `target/armv7-linux-androideabi/release/libfreemeo_ffi.so` (Frameo RK312x `armeabi-v7a`, Android 6.0.1 API 23)
- `target/aarch64-linux-android/release/libfreemeo_ffi.so` (modern Android `arm64-v8a`)
- `target/armv7-linux-androideabi/release/freemeo`
- `target/aarch64-linux-android/release/freemeo`

## Voice Fixes Carried Over From v9.5.3

- `voice_boot_enabled` defaults to `false`.
- `voice_announce_move` defaults to `false`.
- Mute state is checked before starting speech.
- Overlapping `speak()` calls while speaking are dropped instead of queued.
- `stop()` atomically bumps `generation` so delayed clip callbacks abort immediately.
- `music_enabled` accepts both `"1"` and `"true"`.
