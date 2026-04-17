# Voice Clip Generation — Allen Jackson (TWC IntelliStar)

Complete pipeline for generating pre-recorded voice clips used by the
On the 8's concatenative voice system.

## Architecture

```
Text  -->  Piper TTS (hfc_male)  -->  RVC (Allen Jackson model)  -->  MP3  -->  APK assets
           raw/*.wav                  output/*.wav                     assets/voice/*.mp3
```

**Piper TTS** generates neutral male speech WAVs.
**RVC (Retrieval-based Voice Conversion)** via Applio transforms them into
Allen Jackson's voice using the IntelliStar voice model from 101soundboards.com.

## Prerequisites

| Component | Location | Notes |
|-----------|----------|-------|
| Piper TTS | `~/.local/bin/piper` | `pip install piper-tts` |
| Piper model | `/tmp/piper_models/hfc_male.onnx` | See below — wiped on reboot! |
| Applio (RVC) | `~/Applio/` | Full Applio install with GPU support |
| RVC model | `voice_clips/rvc_model/model.pth` + `model.index` | Allen Jackson IntelliStar voice |
| ffmpeg | system PATH | For WAV-to-MP3 conversion |

## Downloading the Piper Model

The hfc_male voice model lives in `/tmp` and gets wiped on reboot. Re-download:

```bash
mkdir -p /tmp/piper_models
cd /tmp/piper_models
wget "https://huggingface.co/rhasspy/piper-voices/resolve/main/en/en_US/hfc_male/medium/en_US-hfc_male-medium.onnx" -O hfc_male.onnx
wget "https://huggingface.co/rhasspy/piper-voices/resolve/main/en/en_US/hfc_male/medium/en_US-hfc_male-medium.onnx.json" -O hfc_male.onnx.json
```

**NEVER use lessac** — it sounds like Bonzi Buddy through RVC.

## Quick Reference — Full Regeneration

```bash
cd frameo_mod/voice_clips

# 1. Generate raw WAVs from manifest (skips existing by default)
python3 generate_v4.py

# 2. RVC convert all raw WAVs to Allen Jackson voice (skips existing)
#    IMPORTANT: use absolute paths — rvc_convert.py chdir's to ~/Applio internally
python3 rvc_convert.py --batch "$(pwd)/raw/" "$(pwd)/output/"

# 3. Convert output WAVs to MP3 and copy to APK assets
for f in $(find output/ -name "*.wav"); do
  rel="${f#output/}"
  dest="../src/retroweather/app/src/main/assets/voice/${rel%.wav}.mp3"
  mkdir -p "$(dirname "$dest")"
  ffmpeg -y -i "$f" -ar 22050 -ac 1 -b:a 96k "$dest" 2>/dev/null
done

# 4. Build APK
cd ../src/retroweather
./gradlew assembleDebug

# 5. Flash to device
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Generating Only New Clips

If you added cities to `generate_v4.py` and only want the new ones:

```bash
# Step 1: Generate raw WAVs (auto-skips existing)
python3 generate_v4.py

# Step 2: RVC convert (auto-skips existing output)
python3 rvc_convert.py --batch "$(pwd)/raw/" "$(pwd)/output/"

# Step 3: To force reconvert everything:
python3 rvc_convert.py --batch --force raw/ output/
```

## Testing a Single Clip

```bash
# Raw Piper WAV
echo "Truth or Consequences" | piper -m /tmp/piper_models/hfc_male.onnx -f /tmp/test.wav
aplay /tmp/test.wav

# RVC convert single file
python3 rvc_convert.py /tmp/test.wav /tmp/test_aj.wav
aplay /tmp/test_aj.wav
```

## RVC Settings (Allen Jackson)

Dialed in — don't change without A/B testing:

| Setting | Value | Why |
|---------|-------|-----|
| Base voice | `hfc_male` | Male voice converts cleanly; lessac = garbage |
| Transpose | `-3` semitones | Matches Allen Jackson's lower register |
| Index rate | `0.9` | High retrieval = more authentic timbre |
| F0 method | `rmvpe` | Best quality pitch extraction |
| Clean audio | `true` | Removes artifacts |
| Clean strength | `0.7` | Balanced noise removal |
| Protect | `0.33` | Prevents vowel distortion |

## File Structure

```
voice_clips/
  generate_v4.py          # Manifest builder + Piper WAV generation
  rvc_convert.py          # Applio RVC batch conversion
  clip_manifest_v4.json   # Generated manifest (key -> text mapping)
  rvc_model/
    model.pth             # Allen Jackson RVC weights
    model.index           # Voice retrieval index
  raw/                    # Piper output WAVs (intermediate)
    city/, city_in/, condition/, ...
  output/                 # RVC-converted WAVs (final quality)
    city/, city_in/, condition/, ...
```

## Adding New Cities

1. Edit `generate_v4.py` — add names to `all_cities` list
2. `python3 generate_v4.py` — generates raw WAVs for new entries
3. `python3 rvc_convert.py --batch "$(pwd)/raw/" "$(pwd)/output/"` — RVC conversion
4. Run the ffmpeg loop from Quick Reference step 3
5. Rebuild APK and flash

## Manifest Inspection

```bash
# Clip counts by category
python3 generate_v4.py --dry-run

# Export full manifest JSON
python3 generate_v4.py --manifest-only
```

## Getting the RVC Model

The Allen Jackson voice model came from 101soundboards.com:
- Search: "The Weather Channel IntelliStar Voice SQ TTS"
- Download the RVC model (.pth + .index files)
- Place in `voice_clips/rvc_model/`

## Troubleshooting

**"Piper model not found"** — It's in /tmp which clears on reboot.
Re-download with the wget commands above.

**RVC produces silence/artifacts** — Check `~/Applio` is intact and
GPU drivers working (`nvidia-smi`).

**City name mispronounced** — Piper uses eSpeak phonemes. Tricky names
(Pojoaque, Tesuque, Ohkay Owingeh) will be approximate but still better
than the device TTS spelling them out letter by letter.

**"Bonzi Buddy" voice** — You used lessac. Delete bad WAVs from raw/ and
output/, regenerate with hfc_male.
