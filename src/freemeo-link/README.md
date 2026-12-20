<h1 align="center">FreeMeo Link</h1>

<p align="center">
  <em>The phone companion for <a href="https://github.com/sworrl/frameo-mod">On the 8's</a> — send photos to your frame, pair securely, and drive it from your pocket.</em>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/version-2.1.0-blue" alt="Version 2.1.0">
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/license-GPL--3.0-orange" alt="GPL-3.0">
  <img src="https://img.shields.io/badge/built%20with-Kotlin-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
</p>

---

## What it is

**FreeMeo Link** is an Android app that talks to a frame running [**On the 8's**](https://github.com/sworrl/frameo-mod) — the retro Weather Channel + photo-frame firmware for Frameo-style devices. It sends photos over your LAN (or the optional Falcon relay when you're away), pairs with the frame using device-bound keys, and gives you live control of the slideshow.

It has no purpose on its own: **On the 8's runs perfectly without a phone, but FreeMeo Link only makes sense pointed at a frame running it.**

<p align="center">
  <img src="docs/img/dashboard.png" width="300" alt="FreeMeo Link dashboard">
  &nbsp;&nbsp;
  <img src="docs/img/falcon-relay.png" width="300" alt="Falcon relay access dialog">
</p>

## Features

- **Send photos** through Android's system picker (including Google Photos) or a built-in gallery picker.
- **Live transfer progress** — a per-photo and per-byte progress bar with sent / failed / skipped counts, elapsed time, ETA, and a cancel button. Transfers run in a foreground service, so they survive screen-off and app-switch.
- **Smart de-dup** — photos already on the frame are skipped, so re-sending a batch only moves what's new.
- **Metadata control** — photos are re-encoded to WebP for the frame, with a choice of keeping GPS + date, full EXIF, or stripping everything. GPS travels in a sidecar header for reliable placement.
- **Secure pairing** — device-bound shared secrets (no passwords); requests to the frame are signed.
- **Live frame control** — switch weather/photo mode, reload the display, toggle night mode, jump to named screens, and inspect diagnostics.
- **Falcon relay (optional)** — deliver photos when the phone and frame aren't on the same network. Devices self-register; there's no key to copy. See below.

## Falcon relay access

Direct LAN transfers always work and never touch the relay. The **Falcon relay** is an optional cloud path (`falcontechnix.com`) for delivering photos when you're away from the frame's network. Each device registers itself automatically — nothing to paste.

Relay *delivery* is moving to an approval model. An in-app **"Request access (coming soon)"** flow is stubbed in now; applications aren't open yet.

## Building

```bash
cp local.properties.example local.properties   # set sdk.dir
./gradlew assembleDebug
```

The debug APK lands in `app/build/outputs/apk/debug/`. No API keys are compiled into the app.

> **Note:** the build needs a JDK that Android Gradle Plugin supports (17 or 21). Newer JDKs can fail the `jlink` step — pass a supported one via `JAVA_HOME` if your default is too new.

## The frame side

FreeMeo Link is one half of a pair. The frame firmware — the HTTP API it talks to, the receiving progress UI, pairing, and the whole weather/photo experience — lives in the **[On the 8's](https://github.com/sworrl/frameo-mod)** repository.

## License

GPL-3.0. See [LICENSE](LICENSE).
