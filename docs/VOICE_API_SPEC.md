# FalconTechnix Voice Clip API Specification

## Overview

The On the 8s weather kiosk app uses a **concatenative voice system** that assembles pre-recorded audio clips into natural-sounding weather announcements. This document specifies the API endpoints the server must implement.

The voice clips are pre-generated using **RVC (Retrieval-based Voice Conversion)** with a Weather Channel IntelliStar voice model, producing audio that sounds like the classic TWC automated announcer.

## Important: Clip Generation Timeline

The audio clips will be generated on a local workstation (RTX 2080) using Piper TTS → RVC voice conversion. **The API code will likely be ready before the audio clips are generated.** The server should gracefully handle missing clips by returning 404.

The clip generation script is at: `voice_clips/generate_v4.py`
The full manifest is at: `voice_clips/clip_manifest_v4.json` (~2,175 clips)

## API Endpoints

All endpoints are under the existing `/onthe8s/api.php` router.
All endpoints require `X-OTE-Key` header for authentication.

### 1. `GET /api.php?action=voice_clip&key={clip_key}`

Serves a single voice clip audio file.

**Parameters:**
- `key` (required): Clip identifier like `number/54`, `condition/mostly_clear_skies`, `city/albuquerque`

**Response:**
- `200 OK` with `Content-Type: audio/mpeg` — the MP3 clip
- `404 Not Found` — clip not available
- `401 Unauthorized` — invalid API key

**File storage on server:**
```
/path/to/onthe8s/voice/{key}.mp3

Examples:
  voice/number/54.mp3
  voice/connector/degrees.mp3
  voice/condition/mostly_clear_skies.mp3
  voice/city/albuquerque.mp3
  voice/transition/current_intro.mp3
```

The `key` parameter maps directly to the file path under the `voice/` directory.
**Security:** Sanitize the key to prevent path traversal (reject `..`, absolute paths, etc.)

### 2. `GET /api.php?action=voice_manifest`

Returns the list of all available clip keys.

**Response:**
```json
{
  "clips": [
    "number/0",
    "number/1",
    ...
    "number/140",
    "number/neg1",
    ...
    "number/neg40",
    "connector/degrees",
    "connector/with_a_high_of",
    ...
    "condition/clear_skies",
    "condition/mostly_clear_skies",
    ...
    "city/albuquerque",
    "city/phoenix",
    ...
    "transition/current_intro",
    "transition/extended_intro",
    ...
  ],
  "total": 480,
  "version": "1.0.0"
}
```

This allows the app to know which clips exist and sync only what's needed.

### 3. `GET /api.php?action=voice_status`

Returns the status of the voice clip library.

**Response:**
```json
{
  "available": true,
  "total_clips": 480,
  "categories": {
    "number": 181,
    "city": 113,
    "condition": 61,
    "time": 33,
    "connector": 32,
    "transition": 19,
    "direction": 17,
    "template": 13,
    "day": 11
  },
  "version": "1.0.0"
}
```

### 4. `POST /api.php?action=voice_generate` (optional, future)

For future real-time TTS generation. Accepts text, generates speech on-the-fly using the RVC model on the server. Not needed for initial launch since clips are pre-generated.

**Request body:**
```json
{
  "text": "Currently fifty four degrees under mostly clear skies"
}
```

**Response:**
- `200 OK` with `Content-Type: audio/mpeg` — generated MP3

## Clip Categories

### Numbers (`number/`)
- `number/0` through `number/140` — spoken number words
- `number/neg1` through `number/neg40` — "minus one" through "minus forty"

### Connectors (`connector/`)
Joining phrases: "degrees", "with a high of", "and a low of", "under", "in", "miles per hour", "percent", "humidity", etc.

### Conditions (`condition/`)
Weather conditions: "clear_skies", "mostly_clear_skies", "partly_cloudy_skies", "rain", "heavy_snow", "scattered_thunderstorms", etc.

### Cities (`city/`)
114 US cities from the ws4kp regional and travel city databases. Key format: `city/albuquerque`, `city/new_york`, `city/salt_lake_city`

### Days (`day/`)
"monday" through "sunday", plus "today", "tonight", "tomorrow", "tomorrow_night"

### Time (`time/`)
"1_am" through "12_pm", plus phrases like "this_morning", "this_afternoon", "overnight"

### Directions (`direction/`)
Wind directions: "north", "south", "east", "west", "northwest", "northeast", "southwest", "southeast", "calm"

### Transitions (`transition/`)
Screen intro phrases: "current_intro" ("Currently in your area"), "extended_intro" ("Your extended forecast"), "radar_intro" ("Your local doppler radar"), etc.

### Templates (`template/`)
Full pre-built sentences for common patterns: "booting", "your_local_36hr", "no_active_hazards", etc.

## Audio Specifications

- Format: MP3
- Bitrate: 128kbps CBR
- Sample rate: 22050 Hz (matches Piper output)
- Channels: Mono
- Normalization: -3dB peak, consistent volume across all clips
- Silence trimming: ≤50ms leading/trailing silence
- Average clip duration: 1-4 seconds

## Server Implementation Notes

1. **Static file serving** is sufficient — clips are pre-generated MP3 files on disk
2. The `voice_clip` endpoint is essentially a file server with path mapping
3. Cache headers: `Cache-Control: public, max-age=604800` (clips don't change often)
4. **Path traversal prevention** is critical — validate that `key` only contains `[a-z0-9_/]` and no `..`
5. The manifest endpoint just scans the `voice/` directory and returns found files
6. Keep the existing music streaming API working — this is a new addition alongside it

## App-Side Architecture

The Android app (`VocalLocalService.kt`) works as follows:
1. On first launch (or when clips are outdated), fetches the manifest
2. Downloads all clips to local cache (`/data/data/com.onthe8s/files/voice_clips/`)
3. On each display transition, builds a list of clip keys for the announcement
4. Plays clips sequentially with 80ms gaps using `MediaPlayer`
5. If clips aren't cached, falls back to eSpeak TTS (Android TextToSpeech API)
6. City/state clips are cached immediately when location is set

## Upload Instructions

After generating clips with the RVC model:
```bash
# From the voice_clips/ directory
rsync -avz output/ yourserver:/path/to/onthe8s/voice/
```

The directory structure should match the key format:
```
voice/
  number/
    0.mp3, 1.mp3, ..., 140.mp3, neg1.mp3, ..., neg40.mp3
  connector/
    degrees.mp3, with_a_high_of.mp3, ...
  condition/
    clear_skies.mp3, mostly_clear_skies.mp3, ...
  city/
    albuquerque.mp3, phoenix.mp3, ...
  transition/
    current_intro.mp3, extended_intro.mp3, ...
  day/
    monday.mp3, tuesday.mp3, ...
  time/
    1_am.mp3, 2_am.mp3, ...
  direction/
    north.mp3, south.mp3, ...
  template/
    booting.mp3, your_local_36hr.mp3, ...
```
