# FreeMeo: OnThe8s Frame App (v9.5.3 baseline)

Recovered and patched baseline from the live `ZN-DP1002` Frameo unit (`com.onthe8s`, `versionCode 953`, `versionName 9.5.3`, launcher activity `com.onthe8s/com.weatherstartv.MainActivity`).

This branch (`freemeo-onthe8s`) replaces the failed native-Canvas rewrite (archived on local branch `failed/native-canvas`) and serves as the vetted reference codebase for the upcoming Rust multi-platform port.

## Directory layout
- `assets/onthe8s/`: WeatherStar 4000+ HTML/CSS/JS, backgrounds, icons, Star4000 fonts, and city/station JSON data.
- `assets/plugins/`: Plugin cards (`kvn-aust`, `youtube-channel` / Fog-Bank dashboard).
- `assets/css/` and `assets/*.js`: Kiosk overlays, music, settings, location, displays, weather bridge, and `voice_manifest_v4.json`.
- `res/layout/` and `AndroidManifest.xml`: Frame layout XMLs (`ClockOverlayDrawable`, `SolarArcView`, `SparklineView`, `PluginCardOverlay`, `SolarEventOverlay`).
- `reference-src/com/weatherstartv/`: Decompiled reference source (`jadx 1.5.7`) from `v9.5.2` before the `v9.5.3` smali fixes below.
- `deploy_frame.ps1`: One-command LAN HTTP OTA flasher (`POST /api/system/install`, zero ADB prompts).

Binary voice clips (`assets/voice/*.mp3`, 2,755 files / ~41 MB) and `assets/twc-classics/` / `assets/sounds/` / `assets/branding/` are omitted from git to keep the repo lean. They remain bundled in the APK on the frame.

## v9.5.3 fixes applied over v9.5.2
1. `BuildConfig`: bumped `versionCode` to `953` (`0x3b9`) and `versionName` to `"9.5.3"`.
2. `HomeAssistantApi.handleInstallApk`: stages the uploaded APK to `/data/local/tmp/ot8_ota.apk` (`chmod 644`) via `su -c`, removes the cache copy, and runs `pm install -r` + `am start -n com.onthe8s/com.weatherstartv.MainActivity` detached with `nohup` (logged to `/data/local/tmp/ot8_ota.log`). In-place OTA updates no longer kill their own relaunch and do not wipe app data or Android KeyStore keys.
3. `VocalLocalService.stop()`: calls `handler.removeCallbacksAndMessages(null)` before releasing the player so delayed 80 ms `playNextClip` callbacks cannot fire after stop.
4. `LocationBridge.speak()` / `announceMove()`:
   - Drops overlapping `speak()` calls while busy instead of queueing stale `pendingSpeakText` for later playback.
   - Gates `announceMove()` behind `custom_settings` key `voice_announce_move="true"` (default off) so WiFi/IP jitter does not trigger unexpected move announcements.
5. `KioskWebViewClient.onPageFinished()`: gates the boot voice announcement behind `custom_settings` key `voice_boot_enabled="true"` (default off).
6. `PhotoFrameController.shouldMusicPlay()` / `switchToWeather()`:
   - Accepts both `"1"` and `"true"` for `music_enabled`.
   - Applies `locationBridge.setTtsMuted(!shouldTtsPlay())` before speaking the `:x8` transition line.
