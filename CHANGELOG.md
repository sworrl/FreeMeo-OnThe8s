# Changelog

All notable changes to Weather On The 8's are documented here.

## [0.7.2] - 2026-04-07

### Added
- Allen Jackson voice system (818 RVC clips, 3 variants per transition)
- Google Photos slideshow integration with QR code OAuth login
- Google Weather API service (current, hourly, daily, alerts)
- Windy API support for map overlays and webcams
- AES-256-GCM encrypted API key storage (Android KeyStore)
- HMAC-SHA256 signed API requests with timestamp replay protection
- Certificate pinning for FalconTechnix API
- Android Auto and Android TV support
- Smart launcher/app dual mode (back button adapts)
- Boot animation with crossfading logos and color-shifting glow
- Touch reticle (expanding cyan ring on press)
- Photo frame clock/weather overlay (configurable corner)
- Today/Tonight forecast variants based on time of day
- City name resolved from NOAA relativeLocation (not station name)
- Voice clip variant picker (random selection for natural variety)
- Voice detection script for flagging tracks with baked-in voice-overs
- 39 Trammell Starks tracks (320k + 128k MP3, properly tagged)
- Comprehensive jailbreak/installation guide (5 methods)
- Server setup guide for OAuth proxy + voice API + music quality
- Security audit documentation
- Full GPL-3.0 license

### Changed
- Removed eSpeak TTS (Allen Jackson voice is primary, no fallback)
- Removed bundled ws4kp music (was source of "OG voice" issue)
- TTS volume routed to STREAM_MUSIC (slider now works)
- Music ducking via JS Audio element (not system stream)
- Status icons use Unicode filled circle (not broken emoji)
- Extended forecast reads both pages (page 2: "And continuing...")
- Latest observations includes average temperature
- All api.weather.gov endpoints proxied (not just /alerts)
- Version bumped from 0.4.0 to 0.7.2
- APK output named `onthe8s-v{version}.apk`

### Fixed
- "OG voice" was TWC announcer baked into bundled music tracks
- "Bonzi Buddy" voice was eSpeak fallback firing on unmatched clip keys
- City showed "Double Eagle II" instead of "Bernalillo"
- TTS hold mechanism (setInterval patch, not NavigatePlay toggle)
- speechSynthesis fully nuked (Object.defineProperty, not just 100ms watchdog)

## [0.4.0] - 2026-04-06

### Added
- eSpeak-NG TTS engine integration
- FalconTechnix music streaming API
- Settings dialog overhaul (single column, large touch targets)
- Air Quality, Pollen, Traffic display screens
- Alarm system with snooze/dismiss
- CRT/VCR visual effects
- Radar config (color scheme, smoothing, snow, zoom, opacity)
- 24hr time consolidation (hourCycle:'h23')
- Boot screen with rainbow particle loading bar

## [0.3.0] - 2026-04-05

### Added
- Initial kiosk app on Frameo 7" frame
- ws4kp WeatherStar 4000+ engine integration
- WebView-based weather display
- Touch controls (long-press settings, tap clock/logo)
- Dynamic background gradients
- Location detection (GPS, IP geo, manual)
- Music playback (Archive.org + API)
