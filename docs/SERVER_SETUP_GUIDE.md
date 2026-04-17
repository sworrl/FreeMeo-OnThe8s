# FalconTechnix On the 8s Server Setup Guide

Instructions for the Claude instance managing the FalconTechnix web server (`falcontechnix.com/onthe8s/`).

## Overview

The server handles three API surfaces:
1. **Music Streaming API** (existing) — serves smooth jazz tracks
2. **Voice Clip API** (new) — serves pre-generated TWC-style voice clips
3. **Google Photos OAuth Proxy** (new) — proxies Google OAuth so users don't need their own API keys

All endpoints live under `/onthe8s/api.php` and require `X-OTE-Key` header authentication.

---

## 1. Voice Clip API

See `VOICE_API_SPEC.md` for the full specification. Summary:

### File Structure
```
/path/to/onthe8s/voice/
  number/0.mp3 ... number/140.mp3, number/neg1.mp3 ... number/neg40.mp3
  connector/degrees.mp3, with_a_high_of.mp3, under.mp3, ...
  condition/clear_skies.mp3, mostly_clear_skies.mp3, ...
  city/albuquerque.mp3, rio_rancho.mp3, phoenix.mp3, ...
  state/new_mexico.mp3, arizona.mp3, ...
  transition/current_intro.mp3, extended_intro.mp3, on_the_8s.mp3, ...
  day/monday.mp3 ... sunday.mp3, today.mp3, tonight.mp3, ...
  time/1_am.mp3 ... 12_pm.mp3, ...
  direction/north.mp3, south.mp3, ...
  template/booting.mp3, on_the_8s.mp3, ...
```

### Endpoints

```
GET /api.php?action=voice_clip&key={clip_key}  → serves MP3 file
GET /api.php?action=voice_manifest             → returns JSON list of available clips
GET /api.php?action=voice_status               → returns clip counts and version
```

### Implementation Notes
- Static file serving from the `voice/` directory
- Path traversal prevention: validate key matches `^[a-z0-9_/]+$`, reject `..`
- Cache headers: `Cache-Control: public, max-age=604800`
- **The audio clips are being generated locally and will be uploaded via rsync. The code should be ready before the clips arrive.**

---

## 2. Google Photos OAuth Proxy

### Problem
The app will be distributed to non-technical family members who cannot create Google Cloud projects or OAuth client IDs. We need the server to proxy the OAuth flow.

### Architecture
```
[Frameo Frame]                    [FalconTechnix Server]           [Google]
      |                                    |                          |
      |-- POST /api.php?action=photos_auth_start -->                  |
      |   (X-OTE-Key: user's key)          |                          |
      |                                    |-- POST /device/code -->  |
      |                                    |   (client_id=SERVER_KEY)  |
      |                           <-- verification_url + user_code -- |
      |<-- {qr_url, user_code} ------------|                          |
      |                                    |                          |
      | [User scans QR on phone, authorizes on Google]                |
      |                                    |                          |
      |-- POST /api.php?action=photos_auth_poll -->                   |
      |   (device_code from start)         |                          |
      |                                    |-- POST /token -------->  |
      |                                    |   (device_code, client_id, client_secret)
      |                           <-- access_token, refresh_token --- |
      |<-- {access_token, refresh_token} --|                          |
      |                                    |                          |
      | [App stores tokens locally, uses them directly with Google Photos API]
```

### Server Endpoints

#### `POST /api.php?action=photos_auth_start`
Initiates the Google OAuth device code flow.

**Server-side:**
1. Validate `X-OTE-Key`
2. POST to `https://oauth2.googleapis.com/device/code` with:
   - `client_id` = server's Google OAuth client ID (stored in server config, NOT exposed)
   - `scope` = `https://www.googleapis.com/auth/photoslibrary.readonly`
3. Return the response to the app:
```json
{
  "verification_url": "https://www.google.com/device",
  "user_code": "ABCD-EFGH",
  "device_code": "AH-1Ng...",
  "expires_in": 1800,
  "interval": 5
}
```

#### `POST /api.php?action=photos_auth_poll`
Polls for token after user authorizes.

**Request body:**
```json
{
  "device_code": "AH-1Ng..."
}
```

**Server-side:**
1. Validate `X-OTE-Key`
2. POST to `https://oauth2.googleapis.com/token` with:
   - `client_id` = server's client ID
   - `client_secret` = server's client SECRET (never exposed to app)
   - `device_code` = from request
   - `grant_type` = `urn:ietf:params:oauth:grant_type:device_code`
3. Return the response:
```json
{
  "access_token": "ya29...",
  "refresh_token": "1//0e...",
  "expires_in": 3599,
  "token_type": "Bearer"
}
```
Or if still pending:
```json
{
  "error": "authorization_pending"
}
```

#### `POST /api.php?action=photos_auth_refresh`
Refreshes an expired access token.

**Request body:**
```json
{
  "refresh_token": "1//0e..."
}
```

**Server-side:**
1. POST to `https://oauth2.googleapis.com/token` with:
   - `client_id` = server's client ID
   - `client_secret` = server's client SECRET
   - `refresh_token` = from request
   - `grant_type` = `refresh_token`
2. Return new access token

### Server Configuration

The server needs these in a config file (NOT in code):
```php
// config/google_oauth.php (gitignored)
$GOOGLE_CLIENT_ID = "your-client-id.apps.googleusercontent.com";
$GOOGLE_CLIENT_SECRET = "your-client-secret";
```

### Google Cloud Setup (one-time, by Justin)
1. Go to Google Cloud Console
2. Create OAuth client: Application type = "TVs and Limited Input devices"
3. Enable "Photos Library API"
4. Add test users (or publish the app)
5. Store client_id and client_secret on the server

### Security
- The client_secret NEVER leaves the server
- The app only ever sees access_token and refresh_token
- Access tokens expire in 1 hour
- Refresh tokens are long-lived but scoped to readonly photos
- If a device is lost, the user can revoke access at https://myaccount.google.com/permissions
- OTE key validates that the request comes from a registered app user

---

## 3. Music Streaming Updates

### Stream Quality Setting
The app now supports Low (128kbps) and High (320kbps) stream quality.

**New endpoint parameter:**
```
GET /api.php?action=stream&id={track_id}&quality=high  → 320kbps
GET /api.php?action=stream&id={track_id}&quality=low   → 128kbps (default)
```

### Music Library Update
The current music library needs to be replaced with clean recordings (no voice-overs).

**Priority tracks:** 39 Trammell Starks "Music for Local Forecast" tracks (CDs 1-3) — being uploaded to the server as 320k and 128k MP3 from Internet Archive FLAC source.

**Dirty track detection:** Run `voice_clips/detect_voiceovers.py` against the current library to flag tracks with baked-in TWC announcer voice.

---

## 4. Deployment Checklist

- [ ] Add `voice_clip`, `voice_manifest`, `voice_status` actions to api.php router
- [ ] Create `voice/` directory structure on server
- [ ] Add `photos_auth_start`, `photos_auth_poll`, `photos_auth_refresh` actions
- [ ] Store Google OAuth credentials in server config
- [ ] Add `quality` parameter to music stream endpoint
- [ ] Upload Trammell Starks 320k/128k MP3s to replace dirty tracks
- [ ] Upload voice clips when generation is complete (~569 clips)
- [ ] Test OAuth flow end-to-end with a real Frameo frame
