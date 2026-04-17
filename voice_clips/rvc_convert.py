#!/usr/bin/env python3
"""
RVC Voice Conversion — converts Piper TTS WAVs to Allen Jackson voice.
Uses Applio's VoiceConverter (at ~/Applio) for real RVC inference on GPU.

Usage:
  # Batch convert all clips (skip existing)
  python3 rvc_convert.py --batch raw/ output/

  # Single file
  python3 rvc_convert.py input.wav output.wav

  # Force reconvert (overwrite existing)
  python3 rvc_convert.py --batch --force raw/ output/

Settings per memory/feedback_voice_gen.md:
  - Piper base: hfc_male (NOT lessac)
  - RVC model: Allen Jackson (TWC IntelliStar)
  - Transpose: -3 semitones
  - Index rate: 0.9
  - F0 method: rmvpe
"""
import sys
import os
import argparse
import time
from pathlib import Path

# Applio path — the full RVC inference pipeline
APPLIO_DIR = Path.home() / "Applio"
sys.path.insert(0, str(APPLIO_DIR))

# RVC model paths
MODEL_DIR = Path(__file__).parent / "rvc_model"
MODEL_PATH = MODEL_DIR / "model.pth"
INDEX_PATH = MODEL_DIR / "model.index"

# Allen Jackson voice settings (from memory/feedback_voice_gen.md)
TRANSPOSE = -3          # pitch shift in semitones
INDEX_RATE = 0.9        # how much to use the index for retrieval
F0_METHOD = "rmvpe"     # best quality f0 extraction


def get_converter():
    """Initialize Applio's VoiceConverter."""
    os.chdir(str(APPLIO_DIR))  # Applio expects cwd = its own dir
    from rvc.infer.infer import VoiceConverter
    vc = VoiceConverter()
    print(f"VoiceConverter initialized (model: {MODEL_PATH.name})")
    return vc


def convert_file(vc, input_path, output_path):
    """Convert a single WAV file through RVC."""
    output_path = Path(output_path)
    output_path.parent.mkdir(parents=True, exist_ok=True)

    try:
        result = vc.convert_audio(
            audio_input_path=str(input_path),
            audio_output_path=str(output_path),
            model_path=str(MODEL_PATH),
            index_path=str(INDEX_PATH),
            sid=0,
            pitch=TRANSPOSE,
            filter_radius=3,
            index_rate=INDEX_RATE,
            volume_envelope=0.25,
            protect=0.33,
            hop_length=128,
            f0_method=F0_METHOD,
            pth_path=str(MODEL_PATH),
            split_audio=False,
            f0_autotune=False,
            clean_audio=True,
            clean_strength=0.7,
            export_format="WAV",
        )
        return True
    except Exception as e:
        print(f"  ERROR: {e}")
        return False


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="RVC Voice Conversion via Applio")
    parser.add_argument("input", help="Input WAV file or directory")
    parser.add_argument("output", help="Output WAV file or directory")
    parser.add_argument("--batch", action="store_true", help="Batch convert directory")
    parser.add_argument("--force", action="store_true", help="Overwrite existing output files")
    args = parser.parse_args()

    vc = get_converter()

    if args.batch:
        input_dir = Path(args.input)
        output_dir = Path(args.output)
        wavs = sorted(input_dir.rglob("*.wav"))
        total = len(wavs)
        skipped = 0
        converted = 0
        failed = 0
        print(f"Found {total} WAV files in {input_dir}")
        start = time.time()

        for i, wav in enumerate(wavs):
            rel = wav.relative_to(input_dir)
            out = output_dir / rel
            if out.exists() and not args.force:
                skipped += 1
                continue
            print(f"[{i+1}/{total}] {rel}", end=" ... ", flush=True)
            t0 = time.time()
            if convert_file(vc, wav, out):
                converted += 1
                print(f"OK ({time.time()-t0:.1f}s)")
            else:
                failed += 1
                print("FAILED")

        elapsed = time.time() - start
        print(f"\nDone in {elapsed/60:.1f} min — {converted} converted, {skipped} skipped, {failed} failed")
    else:
        convert_file(vc, args.input, args.output)
