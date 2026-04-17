#!/usr/bin/env python3
"""
Allen Jackson Voice Studio — Voice clip management and generation for On the 8's.

Full pipeline: Piper TTS (hfc_male) -> RVC (Allen Jackson model) -> MP3 -> APK assets.

CLI usage:
  python3 voice_studio.py list               # Show all clips and pipeline status
  python3 voice_studio.py generate "text"    # Generate a one-off preview clip
  python3 voice_studio.py batch-raw          # Generate all missing raw WAVs
  python3 voice_studio.py batch-convert      # RVC convert all missing
  python3 voice_studio.py sync               # Full pipeline: raw -> convert -> MP3 -> assets
  python3 voice_studio.py play <clip_key>    # Play a specific clip

GUI mode (default):
  python3 voice_studio.py
"""
import argparse
import json
import os
import platform
import re
import shutil
import subprocess
import sys
import time
from pathlib import Path

# ─── Paths ────────────────────────────────────────────────────────────────────
SCRIPT_DIR = Path(os.path.dirname(os.path.abspath(__file__)))
VOICE_DIR = SCRIPT_DIR / "voice_clips"
RAW_DIR = VOICE_DIR / "raw"
OUTPUT_DIR = VOICE_DIR / "output"
ASSETS_DIR = SCRIPT_DIR / "src" / "retroweather" / "app" / "src" / "main" / "assets" / "voice"
PIPER = Path.home() / ".local" / "bin" / "piper"
PIPER_MODEL = Path("/tmp/piper_models/hfc_male.onnx")
PIPER_MODEL_JSON = Path("/tmp/piper_models/hfc_male.onnx.json")
PIPER_MODEL_URL = "https://huggingface.co/rhasspy/piper-voices/resolve/main/en/en_US/hfc_male/medium/en_US-hfc_male-medium.onnx"
PIPER_MODEL_JSON_URL = "https://huggingface.co/rhasspy/piper-voices/resolve/main/en/en_US/hfc_male/medium/en_US-hfc_male-medium.onnx.json"
APPLIO_DIR = Path.home() / "Applio"
RVC_MODEL = VOICE_DIR / "rvc_model" / "model.pth"
RVC_INDEX = VOICE_DIR / "rvc_model" / "model.index"
SETTINGS_FILE = VOICE_DIR / "studio_settings.json"

# ─── Default RVC settings ────────────────────────────────────────────────────
DEFAULT_RVC_SETTINGS = {
    "transpose": -3,
    "index_rate": 0.9,
    "filter_radius": 3,
    "volume_envelope": 0.25,
    "protect": 0.33,
    "clean_strength": 0.7,
    "f0_method": "rmvpe",
}

CLI_COMMANDS = {"list", "generate", "batch-raw", "batch-convert", "sync", "play", "help", "-h", "--help"}


def is_cli_mode(argv):
    """Detect if running a CLI subcommand."""
    for arg in argv[1:]:
        if arg in CLI_COMMANDS:
            return True
    return False


# ─── Manifest import ─────────────────────────────────────────────────────────
def get_manifest():
    """Import build_manifest() from generate_v4.py."""
    gen_path = VOICE_DIR / "generate_v4.py"
    if not gen_path.exists():
        print(f"ERROR: {gen_path} not found")
        sys.exit(1)
    import importlib.util
    spec = importlib.util.spec_from_file_location("generate_v4", str(gen_path))
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod.build_manifest()


# ─── Settings persistence ────────────────────────────────────────────────────
def load_settings():
    """Load RVC tuning settings from disk, or return defaults."""
    if SETTINGS_FILE.exists():
        try:
            with open(SETTINGS_FILE) as f:
                saved = json.load(f)
            merged = dict(DEFAULT_RVC_SETTINGS)
            merged.update(saved)
            return merged
        except Exception:
            pass
    return dict(DEFAULT_RVC_SETTINGS)


def save_settings(settings):
    """Persist RVC tuning settings to disk."""
    SETTINGS_FILE.parent.mkdir(parents=True, exist_ok=True)
    with open(SETTINGS_FILE, "w") as f:
        json.dump(settings, f, indent=2)


# ─── Piper model auto-download ───────────────────────────────────────────────
def ensure_piper_model():
    """Download hfc_male Piper model if missing (lives in /tmp, wiped on reboot)."""
    if PIPER_MODEL.exists() and PIPER_MODEL_JSON.exists():
        return True
    print("Piper model not found in /tmp — downloading hfc_male...")
    PIPER_MODEL.parent.mkdir(parents=True, exist_ok=True)
    try:
        for url, dest in [(PIPER_MODEL_URL, PIPER_MODEL), (PIPER_MODEL_JSON_URL, PIPER_MODEL_JSON)]:
            print(f"  Downloading {dest.name}...")
            subprocess.run(["wget", "-q", url, "-O", str(dest)], check=True, timeout=120)
        print("  Piper model ready.")
        return True
    except Exception as e:
        print(f"  ERROR downloading Piper model: {e}")
        return False


# ─── Pipeline status ─────────────────────────────────────────────────────────
def clip_status(key):
    """Return status tuple: (has_raw, has_converted, has_mp3)."""
    raw = (RAW_DIR / f"{key}.wav").exists()
    converted = (OUTPUT_DIR / f"{key}.wav").exists()
    mp3 = (ASSETS_DIR / f"{key}.mp3").exists()
    return raw, converted, mp3


def pipeline_summary(manifest):
    """Return counts: total, raw, converted, mp3, complete, missing."""
    total = len(manifest)
    raw = converted = mp3 = complete = missing = 0
    for key in manifest:
        r, c, m = clip_status(key)
        if r: raw += 1
        if c: converted += 1
        if m: mp3 += 1
        if r and c and m: complete += 1
        if not r: missing += 1
    return {"total": total, "raw": raw, "converted": converted,
            "mp3": mp3, "complete": complete, "missing_raw": missing}


# ─── TTS generation ──────────────────────────────────────────────────────────
def generate_raw(key, text, force=False):
    """Generate a single raw WAV via Piper TTS."""
    wav = RAW_DIR / f"{key}.wav"
    if wav.exists() and not force:
        return True
    wav.parent.mkdir(parents=True, exist_ok=True)
    try:
        subprocess.run(
            [str(PIPER), "-m", str(PIPER_MODEL), "-f", str(wav)],
            input=text.encode(), capture_output=True, timeout=30, check=True
        )
        return True
    except Exception as e:
        print(f"  Piper ERROR [{key}]: {e}")
        return False


def generate_preview_wav(text, output_path):
    """Generate a preview WAV from arbitrary text."""
    ensure_piper_model()
    Path(output_path).parent.mkdir(parents=True, exist_ok=True)
    try:
        subprocess.run(
            [str(PIPER), "-m", str(PIPER_MODEL), "-f", str(output_path)],
            input=text.encode(), capture_output=True, timeout=30, check=True
        )
        return True
    except Exception as e:
        print(f"  Preview ERROR: {e}")
        return False


# ─── RVC conversion ──────────────────────────────────────────────────────────
_vc_instance = None


def get_voice_converter():
    """Lazy-init Applio VoiceConverter (heavy import, needs GPU)."""
    global _vc_instance
    if _vc_instance is not None:
        return _vc_instance
    orig_cwd = os.getcwd()
    try:
        os.chdir(str(APPLIO_DIR))
        sys.path.insert(0, str(APPLIO_DIR))
        from rvc.infer.infer import VoiceConverter
        _vc_instance = VoiceConverter()
        return _vc_instance
    finally:
        os.chdir(orig_cwd)


def convert_rvc(input_path, output_path, settings=None):
    """Convert a single WAV through RVC with given settings."""
    if settings is None:
        settings = load_settings()
    vc = get_voice_converter()
    Path(output_path).parent.mkdir(parents=True, exist_ok=True)
    orig_cwd = os.getcwd()
    try:
        os.chdir(str(APPLIO_DIR))
        vc.convert_audio(
            audio_input_path=str(input_path),
            audio_output_path=str(output_path),
            model_path=str(RVC_MODEL),
            index_path=str(RVC_INDEX),
            sid=0,
            pitch=settings["transpose"],
            filter_radius=settings["filter_radius"],
            index_rate=settings["index_rate"],
            volume_envelope=settings["volume_envelope"],
            protect=settings["protect"],
            hop_length=128,
            f0_method=settings["f0_method"],
            pth_path=str(RVC_MODEL),
            split_audio=False,
            f0_autotune=False,
            clean_audio=True,
            clean_strength=settings["clean_strength"],
            export_format="WAV",
        )
        return True
    except Exception as e:
        print(f"  RVC ERROR: {e}")
        return False
    finally:
        os.chdir(orig_cwd)


def convert_to_mp3(wav_path, mp3_path):
    """Convert WAV to MP3 via ffmpeg (22050 Hz, mono, 96k)."""
    Path(mp3_path).parent.mkdir(parents=True, exist_ok=True)
    try:
        subprocess.run(
            ["ffmpeg", "-y", "-i", str(wav_path), "-ar", "22050", "-ac", "1",
             "-b:a", "96k", str(mp3_path)],
            capture_output=True, timeout=30, check=True
        )
        return True
    except Exception as e:
        print(f"  ffmpeg ERROR: {e}")
        return False


# ─── Playback ─────────────────────────────────────────────────────────────────
def play_audio(path):
    """Play audio file using ffplay (non-blocking)."""
    path = str(path)
    if not os.path.exists(path):
        print(f"File not found: {path}")
        return None
    try:
        proc = subprocess.Popen(
            ["ffplay", "-nodisp", "-autoexit", "-loglevel", "quiet", path],
            stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL
        )
        return proc
    except FileNotFoundError:
        # Fallback to aplay for WAV
        if path.endswith(".wav"):
            try:
                proc = subprocess.Popen(
                    ["aplay", path],
                    stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL
                )
                return proc
            except FileNotFoundError:
                print("Neither ffplay nor aplay found. Install ffmpeg.")
                return None
        print("ffplay not found. Install ffmpeg.")
        return None


# ═════════════════════════════════════════════════════════════════════════════
# CLI MODE
# ═════════════════════════════════════════════════════════════════════════════
def run_cli(argv):
    parser = argparse.ArgumentParser(
        prog="voice_studio",
        description="Allen Jackson Voice Studio — On the 8's clip pipeline"
    )
    sub = parser.add_subparsers(dest="command")

    sub.add_parser("list", help="Show all clips and pipeline status")

    gen_p = sub.add_parser("generate", help="Generate a one-off preview clip")
    gen_p.add_argument("text", help="Text to speak")
    gen_p.add_argument("--rvc", action="store_true", help="Also run RVC conversion")

    sub.add_parser("batch-raw", help="Generate all missing raw WAVs via Piper")
    sub.add_parser("batch-convert", help="RVC convert all raw WAVs missing output")
    sub.add_parser("sync", help="Full pipeline: raw -> convert -> MP3 -> assets")

    play_p = sub.add_parser("play", help="Play a specific clip")
    play_p.add_argument("clip_key", help="Clip key (e.g. city/albuquerque)")
    play_p.add_argument("--raw", action="store_true", help="Play raw (pre-RVC) version")
    play_p.add_argument("--mp3", action="store_true", help="Play MP3 asset version")

    args = parser.parse_args(argv)

    if args.command == "list":
        return cli_list()
    elif args.command == "generate":
        return cli_generate(args.text, args.rvc)
    elif args.command == "batch-raw":
        return cli_batch_raw()
    elif args.command == "batch-convert":
        return cli_batch_convert()
    elif args.command == "sync":
        return cli_sync()
    elif args.command == "play":
        return cli_play(args.clip_key, args.raw, args.mp3)
    else:
        parser.print_help()
        return 0


def cli_list():
    manifest = get_manifest()
    summary = pipeline_summary(manifest)

    # Category breakdown
    cats = {}
    for key in manifest:
        cat = key.split("/")[0]
        r, c, m = clip_status(key)
        if cat not in cats:
            cats[cat] = {"total": 0, "raw": 0, "converted": 0, "mp3": 0, "complete": 0}
        cats[cat]["total"] += 1
        if r: cats[cat]["raw"] += 1
        if c: cats[cat]["converted"] += 1
        if m: cats[cat]["mp3"] += 1
        if r and c and m: cats[cat]["complete"] += 1

    print(f"\n{'='*60}")
    print(f"  Allen Jackson Voice Studio — Clip Library Status")
    print(f"{'='*60}\n")
    print(f"  Total clips in manifest:  {summary['total']}")
    print(f"  Raw WAVs (Piper):         {summary['raw']}")
    print(f"  Converted (RVC):          {summary['converted']}")
    print(f"  MP3 assets:               {summary['mp3']}")
    print(f"  Complete pipeline:        {summary['complete']}")
    print(f"  Missing raw:              {summary['missing_raw']}")
    print()

    hdr = f"  {'Category':<20} {'Total':>6} {'Raw':>6} {'RVC':>6} {'MP3':>6} {'Done':>6}"
    print(hdr)
    print(f"  {'-'*56}")
    for cat in sorted(cats):
        c = cats[cat]
        mark = " *" if c["complete"] < c["total"] else ""
        print(f"  {cat:<20} {c['total']:>6} {c['raw']:>6} {c['converted']:>6} {c['mp3']:>6} {c['complete']:>6}{mark}")
    print(f"\n  (* = incomplete categories)\n")
    return 0


def cli_generate(text, do_rvc=False):
    ensure_piper_model()
    raw_path = Path("/tmp/voice_studio_preview.wav")
    print(f"Generating: \"{text}\"")

    if not generate_preview_wav(text, raw_path):
        return 1
    print(f"  Raw WAV: {raw_path}")

    if do_rvc:
        rvc_path = Path("/tmp/voice_studio_preview_rvc.wav")
        print("  Running RVC conversion...")
        if convert_rvc(raw_path, rvc_path):
            print(f"  RVC WAV: {rvc_path}")
            play_audio(rvc_path)
        else:
            return 1
    else:
        play_audio(raw_path)
    return 0


def cli_batch_raw():
    ensure_piper_model()
    manifest = get_manifest()
    missing = {k: v for k, v in manifest.items() if not (RAW_DIR / f"{k}.wav").exists()}
    total = len(missing)
    if total == 0:
        print("All raw WAVs already exist.")
        return 0
    print(f"Generating {total} missing raw WAVs...")
    done = 0
    for key, text in missing.items():
        generate_raw(key, text)
        done += 1
        if done % 100 == 0:
            print(f"  Progress: {done}/{total}")
    print(f"Done: {done}/{total} raw WAVs generated.")
    return 0


def cli_batch_convert():
    manifest = get_manifest()
    missing = []
    for key in manifest:
        raw = RAW_DIR / f"{key}.wav"
        out = OUTPUT_DIR / f"{key}.wav"
        if raw.exists() and not out.exists():
            missing.append(key)
    total = len(missing)
    if total == 0:
        print("All conversions already exist.")
        return 0
    print(f"Converting {total} clips through RVC...")
    settings = load_settings()
    done = 0
    failed = 0
    start = time.time()
    for key in missing:
        raw = RAW_DIR / f"{key}.wav"
        out = OUTPUT_DIR / f"{key}.wav"
        t0 = time.time()
        if convert_rvc(raw, out, settings):
            done += 1
            dt = time.time() - t0
            if done % 50 == 0:
                print(f"  Progress: {done}/{total} ({dt:.1f}s per clip)")
        else:
            failed += 1
    elapsed = time.time() - start
    print(f"Done in {elapsed/60:.1f}m: {done} converted, {failed} failed.")
    return 0


def cli_sync():
    print("=== Full pipeline sync ===\n")
    print("[1/3] Generating missing raw WAVs...")
    cli_batch_raw()
    print("\n[2/3] RVC converting missing clips...")
    cli_batch_convert()
    print("\n[3/3] Exporting to MP3 assets...")
    manifest = get_manifest()
    exported = 0
    for key in manifest:
        wav = OUTPUT_DIR / f"{key}.wav"
        mp3 = ASSETS_DIR / f"{key}.mp3"
        if wav.exists() and not mp3.exists():
            if convert_to_mp3(wav, mp3):
                exported += 1
    print(f"Exported {exported} new MP3 files to assets.")
    summary = pipeline_summary(manifest)
    print(f"\nFinal status: {summary['complete']}/{summary['total']} complete")
    return 0


def cli_play(clip_key, play_raw=False, play_mp3=False):
    if play_raw:
        path = RAW_DIR / f"{clip_key}.wav"
    elif play_mp3:
        path = ASSETS_DIR / f"{clip_key}.mp3"
    else:
        path = OUTPUT_DIR / f"{clip_key}.wav"

    if not path.exists():
        # Try other stages
        for alt in [OUTPUT_DIR / f"{clip_key}.wav", RAW_DIR / f"{clip_key}.wav",
                    ASSETS_DIR / f"{clip_key}.mp3"]:
            if alt.exists():
                path = alt
                break
    if not path.exists():
        print(f"Clip not found: {clip_key}")
        manifest = get_manifest()
        if clip_key in manifest:
            print(f"  Text: \"{manifest[clip_key]}\"")
            print(f"  Status: not yet generated")
        return 1
    print(f"Playing: {path}")
    proc = play_audio(path)
    if proc:
        proc.wait()
    return 0


# ═════════════════════════════════════════════════════════════════════════════
# VENV BOOTSTRAPPER
# ═════════════════════════════════════════════════════════════════════════════
VENV_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), ".voice_venv")

VENV_PACKAGES = ["PySide6", "soundfile", "numpy", "matplotlib"]


def setup_and_run(require_gui=True):
    """Ensure PySide6 + deps in a virtual environment, then re-exec."""
    if not require_gui:
        return

    if sys.prefix == sys.base_prefix:
        python_exe = os.path.join(VENV_DIR, "bin", "python")
        pip_exe = os.path.join(VENV_DIR, "bin", "pip")

        if not os.path.exists(VENV_DIR):
            print("--- First time setup: Creating .voice_venv ---")
            subprocess.run([sys.executable, "-m", "venv", VENV_DIR], check=True)
            print(f"--- Installing: {', '.join(VENV_PACKAGES)} ---")
            subprocess.run([pip_exe, "install"] + VENV_PACKAGES, check=True)
            print("--- Setup complete ---\n")

        # Re-execute inside the venv
        sys.exit(subprocess.run([python_exe] + sys.argv).returncode)


if __name__ == "__main__" and sys.prefix == sys.base_prefix:
    setup_and_run(require_gui=not is_cli_mode(sys.argv))

if __name__ == "__main__" and is_cli_mode(sys.argv):
    sys.exit(run_cli(sys.argv[1:]))


# ═════════════════════════════════════════════════════════════════════════════
# GUI APPLICATION
# ═════════════════════════════════════════════════════════════════════════════
try:
    from PySide6.QtWidgets import (
        QApplication, QMainWindow, QWidget, QVBoxLayout, QHBoxLayout,
        QSplitter, QTreeWidget, QTreeWidgetItem, QLabel, QPushButton,
        QLineEdit, QTextEdit, QSlider, QComboBox, QProgressBar, QGroupBox,
        QTabWidget, QHeaderView, QAbstractItemView, QCheckBox, QSpinBox,
        QDoubleSpinBox, QFileDialog, QMessageBox
    )
    from PySide6.QtCore import Qt, QThread, Signal, QTimer, QSize
    from PySide6.QtGui import QFont, QColor, QIcon, QPalette
    HAS_GUI = True
except ImportError:
    HAS_GUI = False

if HAS_GUI:
    import numpy as np
    import soundfile as sf
    from matplotlib.backends.backend_qtagg import FigureCanvasQTAgg as FigureCanvas
    from matplotlib.figure import Figure

    # ─── Worker thread for background tasks ──────────────────────────────
    class PipelineWorker(QThread):
        log = Signal(str)
        progress = Signal(int, int)  # current, total
        finished = Signal(str)       # summary message

        def __init__(self, task, **kwargs):
            super().__init__()
            self.task = task
            self.kwargs = kwargs
            self._cancel = False

        def cancel(self):
            self._cancel = True

        def run(self):
            if self.task == "batch_raw":
                self._batch_raw()
            elif self.task == "batch_convert":
                self._batch_convert()
            elif self.task == "batch_mp3":
                self._batch_mp3()
            elif self.task == "sync":
                self._sync()
            elif self.task == "generate_preview":
                self._generate_preview()
            elif self.task == "rvc_preview":
                self._rvc_preview()

        def _batch_raw(self):
            ensure_piper_model()
            manifest = get_manifest()
            missing = {k: v for k, v in manifest.items() if not (RAW_DIR / f"{k}.wav").exists()}
            total = len(missing)
            if total == 0:
                self.finished.emit("All raw WAVs already exist.")
                return
            self.log.emit(f"Generating {total} missing raw WAVs...")
            done = 0
            for key, text in missing.items():
                if self._cancel:
                    self.finished.emit(f"Cancelled after {done}/{total}")
                    return
                generate_raw(key, text)
                done += 1
                self.progress.emit(done, total)
                if done % 50 == 0:
                    self.log.emit(f"  Piper: {done}/{total}")
            self.finished.emit(f"Generated {done} raw WAVs.")

        def _batch_convert(self):
            manifest = get_manifest()
            missing = []
            for key in manifest:
                raw = RAW_DIR / f"{key}.wav"
                out = OUTPUT_DIR / f"{key}.wav"
                if raw.exists() and not out.exists():
                    missing.append(key)
            total = len(missing)
            if total == 0:
                self.finished.emit("All RVC conversions already exist.")
                return
            self.log.emit(f"RVC converting {total} clips...")
            settings = load_settings()
            done = 0
            failed = 0
            for key in missing:
                if self._cancel:
                    self.finished.emit(f"Cancelled after {done}/{total}")
                    return
                raw = RAW_DIR / f"{key}.wav"
                out = OUTPUT_DIR / f"{key}.wav"
                if convert_rvc(raw, out, settings):
                    done += 1
                else:
                    failed += 1
                    self.log.emit(f"  FAILED: {key}")
                self.progress.emit(done + failed, total)
            self.finished.emit(f"Converted {done}, failed {failed}.")

        def _batch_mp3(self):
            manifest = get_manifest()
            todo = []
            for key in manifest:
                wav = OUTPUT_DIR / f"{key}.wav"
                mp3 = ASSETS_DIR / f"{key}.mp3"
                if wav.exists() and not mp3.exists():
                    todo.append((wav, mp3))
            total = len(todo)
            if total == 0:
                self.finished.emit("All MP3 exports already exist.")
                return
            self.log.emit(f"Exporting {total} clips to MP3...")
            done = 0
            for wav, mp3 in todo:
                if self._cancel:
                    self.finished.emit(f"Cancelled after {done}/{total}")
                    return
                convert_to_mp3(wav, mp3)
                done += 1
                self.progress.emit(done, total)
            self.finished.emit(f"Exported {done} MP3 files.")

        def _sync(self):
            self.log.emit("=== Full pipeline sync ===")
            self.log.emit("[1/3] Generating missing raw WAVs...")
            self._batch_raw()
            if self._cancel:
                return
            self.log.emit("[2/3] RVC converting...")
            self._batch_convert()
            if self._cancel:
                return
            self.log.emit("[3/3] Exporting MP3s...")
            self._batch_mp3()
            manifest = get_manifest()
            summary = pipeline_summary(manifest)
            self.finished.emit(
                f"Sync complete: {summary['complete']}/{summary['total']} clips ready."
            )

        def _generate_preview(self):
            text = self.kwargs.get("text", "")
            output = self.kwargs.get("output", "/tmp/voice_studio_preview.wav")
            self.log.emit(f"Generating: \"{text}\"")
            ensure_piper_model()
            if generate_preview_wav(text, output):
                self.finished.emit(f"RAW_PREVIEW:{output}")
            else:
                self.finished.emit("ERROR:Piper generation failed")

        def _rvc_preview(self):
            input_path = self.kwargs.get("input", "/tmp/voice_studio_preview.wav")
            output = self.kwargs.get("output", "/tmp/voice_studio_preview_rvc.wav")
            settings = self.kwargs.get("settings", load_settings())
            self.log.emit("Running RVC conversion...")
            if convert_rvc(input_path, output, settings):
                self.finished.emit(f"RVC_PREVIEW:{output}")
            else:
                self.finished.emit("ERROR:RVC conversion failed")

    # ─── Waveform / Spectrogram canvas ────────────────────────────────────
    class AudioCanvas(FigureCanvas):
        """Matplotlib canvas for waveform and spectrogram display."""

        def __init__(self, parent=None):
            self.fig = Figure(figsize=(6, 2.5), dpi=100, facecolor="#1e1e1e")
            super().__init__(self.fig)
            self.ax = self.fig.add_subplot(111)
            self._style_axes()
            self.fig.tight_layout(pad=0.5)
            self.show_spectrogram = False

        def _style_axes(self):
            self.ax.set_facecolor("#1e1e1e")
            self.ax.tick_params(colors="#888", labelsize=7)
            for spine in self.ax.spines.values():
                spine.set_color("#444")
            self.ax.set_xlabel("")
            self.ax.set_ylabel("")

        def load_wav(self, path):
            """Load and display a WAV file."""
            try:
                data, sr = sf.read(str(path))
                if len(data.shape) > 1:
                    data = data[:, 0]  # mono
            except Exception:
                self.ax.clear()
                self._style_axes()
                self.ax.text(0.5, 0.5, "Cannot load audio", ha="center", va="center",
                             color="#e74c3c", transform=self.ax.transAxes, fontsize=10)
                self.draw()
                return

            self.ax.clear()
            self._style_axes()

            if self.show_spectrogram:
                self.ax.specgram(data, Fs=sr, NFFT=512, noverlap=256,
                                 cmap="magma", scale="dB")
                self.ax.set_ylabel("Hz", color="#888", fontsize=7)
                self.ax.set_xlabel("Time (s)", color="#888", fontsize=7)
            else:
                t = np.linspace(0, len(data) / sr, len(data))
                self.ax.plot(t, data, color="#3498db", linewidth=0.4)
                self.ax.set_xlim(0, t[-1] if len(t) > 0 else 1)
                self.ax.set_ylim(-1, 1)
                self.ax.set_ylabel("Amp", color="#888", fontsize=7)
                self.ax.set_xlabel("Time (s)", color="#888", fontsize=7)
                self.ax.fill_between(t, data, alpha=0.15, color="#3498db")

            self.fig.tight_layout(pad=0.5)
            self.draw()

        def clear_display(self):
            self.ax.clear()
            self._style_axes()
            self.draw()

        def toggle_view(self):
            self.show_spectrogram = not self.show_spectrogram

    # ─── Main Window ─────────────────────────────────────────────────────
    class VoiceStudioWindow(QMainWindow):
        def __init__(self):
            super().__init__()
            self.setWindowTitle("Allen Jackson Voice Studio — On the 8's")
            self.setMinimumSize(1400, 850)
            self.resize(1600, 950)

            self.manifest = get_manifest()
            self.settings = load_settings()
            self.current_clip_key = None
            self.playback_proc = None
            self.worker = None

            self.apply_dark_theme()
            self.init_ui()
            self.populate_tree()
            self.update_library_stats()

        def apply_dark_theme(self):
            self.setStyleSheet("""
                QMainWindow, QWidget {
                    background-color: #2b2b2b; color: #ffffff;
                    font-family: 'Segoe UI', 'Noto Sans', sans-serif; font-size: 12px;
                }
                QPushButton {
                    background-color: #3c3f41; border: 1px solid #555;
                    padding: 6px 12px; border-radius: 4px; min-height: 22px;
                }
                QPushButton:hover { background-color: #484a4c; }
                QPushButton:pressed { background-color: #2a2d2e; }
                QPushButton:disabled { background-color: #333; color: #666; }
                QLineEdit, QTextEdit {
                    background-color: #1e1e1e; border: 1px solid #555;
                    color: #fff; padding: 5px; border-radius: 3px;
                }
                QTreeWidget {
                    background-color: #1e1e1e; border: 1px solid #555;
                    color: #fff; alternate-background-color: #252525;
                }
                QTreeWidget::item:selected {
                    background-color: #264f78; color: #fff;
                }
                QTreeWidget::item:hover {
                    background-color: #333;
                }
                QHeaderView::section {
                    background-color: #333; color: #ccc; border: 1px solid #555;
                    padding: 4px; font-weight: bold;
                }
                QProgressBar {
                    border: 1px solid #555; border-radius: 3px;
                    text-align: center; background: #1e1e1e; color: #fff;
                }
                QProgressBar::chunk { background-color: #3498db; border-radius: 2px; }
                QGroupBox {
                    border: 1px solid #555; border-radius: 4px;
                    margin-top: 12px; padding-top: 18px; font-weight: bold;
                }
                QGroupBox::title {
                    subcontrol-origin: margin; left: 10px; padding: 0 5px;
                    color: #3498db;
                }
                QTabWidget::pane { border: 1px solid #555; }
                QTabBar::tab {
                    background: #333; border: 1px solid #555;
                    padding: 6px 16px; border-top-left-radius: 4px;
                    border-top-right-radius: 4px; margin-right: 2px;
                }
                QTabBar::tab:selected { background: #2b2b2b; border-bottom-color: #2b2b2b; }
                QTabBar::tab:hover { background: #444; }
                QSlider::groove:horizontal {
                    height: 6px; background: #444; border-radius: 3px;
                }
                QSlider::handle:horizontal {
                    background: #3498db; width: 14px; height: 14px;
                    margin: -4px 0; border-radius: 7px;
                }
                QSlider::sub-page:horizontal { background: #3498db; border-radius: 3px; }
                QComboBox {
                    background: #1e1e1e; border: 1px solid #555; padding: 4px 8px;
                    border-radius: 3px; color: #fff;
                }
                QComboBox QAbstractItemView {
                    background: #1e1e1e; color: #fff; selection-background-color: #264f78;
                }
                QSpinBox, QDoubleSpinBox {
                    background: #1e1e1e; border: 1px solid #555;
                    padding: 3px; color: #fff; border-radius: 3px;
                }
                QSplitter::handle { background: #444; }
                QLabel#sectionTitle { font-size: 14px; font-weight: bold; color: #3498db; }
                QLabel#statusComplete { color: #2ecc71; font-weight: bold; }
                QLabel#statusPartial { color: #f39c12; font-weight: bold; }
                QLabel#statusMissing { color: #e74c3c; font-weight: bold; }
            """)

        def init_ui(self):
            central = QWidget()
            self.setCentralWidget(central)
            main_layout = QVBoxLayout(central)
            main_layout.setContentsMargins(8, 8, 8, 8)
            main_layout.setSpacing(6)

            # Title bar
            title_row = QHBoxLayout()
            title_label = QLabel("Allen Jackson Voice Studio")
            title_label.setStyleSheet("font-size: 18px; font-weight: bold; color: #3498db;")
            title_row.addWidget(title_label)
            title_row.addStretch()
            self.status_label = QLabel("Ready")
            self.status_label.setStyleSheet("color: #888; font-size: 11px;")
            title_row.addWidget(self.status_label)
            main_layout.addLayout(title_row)

            # Main content: splitter with 3 panels
            top_splitter = QSplitter(Qt.Horizontal)

            # ── LEFT: Script Browser ─────────────────────────────────────
            left_panel = QWidget()
            left_layout = QVBoxLayout(left_panel)
            left_layout.setContentsMargins(0, 0, 0, 0)

            browser_label = QLabel("Script Browser")
            browser_label.setObjectName("sectionTitle")
            left_layout.addWidget(browser_label)

            # Search bar
            search_row = QHBoxLayout()
            self.search_input = QLineEdit()
            self.search_input.setPlaceholderText("Search clips... (key or text)")
            self.search_input.textChanged.connect(self.filter_tree)
            search_row.addWidget(self.search_input)
            self.clip_count_label = QLabel("0 clips")
            self.clip_count_label.setStyleSheet("color: #888; font-size: 11px;")
            search_row.addWidget(self.clip_count_label)
            left_layout.addLayout(search_row)

            # Tree view
            self.tree = QTreeWidget()
            self.tree.setHeaderLabels(["Key", "Text", "Status"])
            self.tree.setAlternatingRowColors(True)
            self.tree.setRootIsDecorated(True)
            self.tree.setSelectionMode(QAbstractItemView.SingleSelection)
            header = self.tree.header()
            header.setStretchLastSection(False)
            header.setSectionResizeMode(0, QHeaderView.ResizeToContents)
            header.setSectionResizeMode(1, QHeaderView.Stretch)
            header.setSectionResizeMode(2, QHeaderView.ResizeToContents)
            self.tree.itemClicked.connect(self.on_clip_selected)
            left_layout.addWidget(self.tree)

            top_splitter.addWidget(left_panel)

            # ── CENTER: Live Preview & Editor ────────────────────────────
            center_panel = QWidget()
            center_layout = QVBoxLayout(center_panel)
            center_layout.setContentsMargins(0, 0, 0, 0)

            preview_label = QLabel("Live Preview & Editor")
            preview_label.setObjectName("sectionTitle")
            center_layout.addWidget(preview_label)

            # Selected clip info
            info_group = QGroupBox("Selected Clip")
            info_layout = QVBoxLayout(info_group)
            self.clip_key_label = QLabel("No clip selected")
            self.clip_key_label.setStyleSheet("color: #3498db; font-family: monospace; font-size: 13px;")
            info_layout.addWidget(self.clip_key_label)
            self.clip_text_label = QLabel("")
            self.clip_text_label.setWordWrap(True)
            self.clip_text_label.setStyleSheet("color: #ccc;")
            info_layout.addWidget(self.clip_text_label)
            self.clip_status_label = QLabel("")
            info_layout.addWidget(self.clip_status_label)
            center_layout.addWidget(info_group)

            # Custom text input
            text_group = QGroupBox("Generate Preview")
            text_layout = QVBoxLayout(text_group)
            self.preview_text = QTextEdit()
            self.preview_text.setPlaceholderText("Type any text here to generate a voice preview...")
            self.preview_text.setMaximumHeight(70)
            text_layout.addWidget(self.preview_text)
            btn_row = QHBoxLayout()
            self.gen_raw_btn = QPushButton("Generate Raw (Piper)")
            self.gen_raw_btn.setStyleSheet("background-color: #2c5f2d;")
            self.gen_raw_btn.clicked.connect(self.generate_raw_preview)
            btn_row.addWidget(self.gen_raw_btn)
            self.gen_rvc_btn = QPushButton("Convert (RVC)")
            self.gen_rvc_btn.setStyleSheet("background-color: #7d3c98;")
            self.gen_rvc_btn.clicked.connect(self.generate_rvc_preview)
            btn_row.addWidget(self.gen_rvc_btn)
            text_layout.addLayout(btn_row)
            center_layout.addWidget(text_group)

            # Waveform display
            wave_group = QGroupBox("Audio Visualization")
            wave_layout = QVBoxLayout(wave_group)
            self.canvas = AudioCanvas()
            self.canvas.setMinimumHeight(160)
            wave_layout.addWidget(self.canvas)
            wave_btn_row = QHBoxLayout()
            self.toggle_view_btn = QPushButton("Toggle Spectrogram")
            self.toggle_view_btn.clicked.connect(self.toggle_spectrogram)
            wave_btn_row.addWidget(self.toggle_view_btn)
            wave_btn_row.addStretch()
            wave_layout.addLayout(wave_btn_row)
            center_layout.addWidget(wave_group)

            # Playback controls
            play_group = QGroupBox("Playback")
            play_layout = QVBoxLayout(play_group)
            play_btns = QHBoxLayout()
            self.play_raw_btn = QPushButton("Play Raw")
            self.play_raw_btn.clicked.connect(lambda: self.play_clip("raw"))
            play_btns.addWidget(self.play_raw_btn)
            self.play_converted_btn = QPushButton("Play Converted")
            self.play_converted_btn.setStyleSheet("background-color: #1a5276;")
            self.play_converted_btn.clicked.connect(lambda: self.play_clip("converted"))
            play_btns.addWidget(self.play_converted_btn)
            self.play_mp3_btn = QPushButton("Play MP3")
            self.play_mp3_btn.clicked.connect(lambda: self.play_clip("mp3"))
            play_btns.addWidget(self.play_mp3_btn)
            self.stop_btn = QPushButton("Stop")
            self.stop_btn.setStyleSheet("background-color: #922b21;")
            self.stop_btn.clicked.connect(self.stop_playback)
            play_btns.addWidget(self.stop_btn)
            play_layout.addLayout(play_btns)

            # A/B compare
            ab_row = QHBoxLayout()
            self.ab_btn = QPushButton("A/B Compare (Raw vs Converted)")
            self.ab_btn.clicked.connect(self.ab_compare)
            ab_row.addWidget(self.ab_btn)
            play_layout.addLayout(ab_row)

            # Volume
            vol_row = QHBoxLayout()
            vol_row.addWidget(QLabel("Volume:"))
            self.volume_slider = QSlider(Qt.Horizontal)
            self.volume_slider.setRange(0, 100)
            self.volume_slider.setValue(80)
            vol_row.addWidget(self.volume_slider)
            self.volume_label = QLabel("80%")
            self.volume_slider.valueChanged.connect(
                lambda v: self.volume_label.setText(f"{v}%")
            )
            vol_row.addWidget(self.volume_label)
            play_layout.addLayout(vol_row)

            center_layout.addWidget(play_group)
            center_layout.addStretch()

            top_splitter.addWidget(center_panel)

            # ── RIGHT: RVC Tuning Panel ──────────────────────────────────
            right_panel = QWidget()
            right_layout = QVBoxLayout(right_panel)
            right_layout.setContentsMargins(0, 0, 0, 0)

            tuning_label = QLabel("RVC Tuning")
            tuning_label.setObjectName("sectionTitle")
            right_layout.addWidget(tuning_label)

            # Model info
            model_group = QGroupBox("Model")
            model_layout = QVBoxLayout(model_group)
            model_path_label = QLabel(f"Model: {RVC_MODEL.name}")
            model_path_label.setStyleSheet("color: #888; font-size: 10px;")
            model_layout.addWidget(model_path_label)
            index_path_label = QLabel(f"Index: {RVC_INDEX.name}")
            index_path_label.setStyleSheet("color: #888; font-size: 10px;")
            model_layout.addWidget(index_path_label)
            model_exists = QLabel(
                "Model loaded" if RVC_MODEL.exists() else "MODEL NOT FOUND"
            )
            model_exists.setStyleSheet(
                "color: #2ecc71; font-weight: bold;" if RVC_MODEL.exists()
                else "color: #e74c3c; font-weight: bold;"
            )
            model_layout.addWidget(model_exists)
            right_layout.addWidget(model_group)

            # Parameters
            params_group = QGroupBox("Parameters")
            params_layout = QVBoxLayout(params_group)

            # Transpose
            self.transpose_spin = QSpinBox()
            self.transpose_spin.setRange(-12, 12)
            self.transpose_spin.setValue(self.settings["transpose"])
            self.transpose_spin.setSuffix(" st")
            params_layout.addLayout(self._param_row("Transpose (semitones):", self.transpose_spin))

            # Index rate
            self.index_rate_spin = QDoubleSpinBox()
            self.index_rate_spin.setRange(0.0, 1.0)
            self.index_rate_spin.setSingleStep(0.05)
            self.index_rate_spin.setDecimals(2)
            self.index_rate_spin.setValue(self.settings["index_rate"])
            params_layout.addLayout(self._param_row("Index rate:", self.index_rate_spin))

            # Filter radius
            self.filter_radius_spin = QSpinBox()
            self.filter_radius_spin.setRange(0, 7)
            self.filter_radius_spin.setValue(self.settings["filter_radius"])
            params_layout.addLayout(self._param_row("Filter radius:", self.filter_radius_spin))

            # Volume envelope
            self.vol_env_spin = QDoubleSpinBox()
            self.vol_env_spin.setRange(0.0, 1.0)
            self.vol_env_spin.setSingleStep(0.05)
            self.vol_env_spin.setDecimals(2)
            self.vol_env_spin.setValue(self.settings["volume_envelope"])
            params_layout.addLayout(self._param_row("Volume envelope:", self.vol_env_spin))

            # Protect
            self.protect_spin = QDoubleSpinBox()
            self.protect_spin.setRange(0.0, 0.5)
            self.protect_spin.setSingleStep(0.01)
            self.protect_spin.setDecimals(2)
            self.protect_spin.setValue(self.settings["protect"])
            params_layout.addLayout(self._param_row("Protect:", self.protect_spin))

            # Clean strength
            self.clean_spin = QDoubleSpinBox()
            self.clean_spin.setRange(0.0, 1.0)
            self.clean_spin.setSingleStep(0.05)
            self.clean_spin.setDecimals(2)
            self.clean_spin.setValue(self.settings["clean_strength"])
            params_layout.addLayout(self._param_row("Clean strength:", self.clean_spin))

            # F0 method
            self.f0_combo = QComboBox()
            self.f0_combo.addItems(["rmvpe", "crepe", "harvest", "pm"])
            self.f0_combo.setCurrentText(self.settings["f0_method"])
            params_layout.addLayout(self._param_row("F0 method:", self.f0_combo))

            right_layout.addWidget(params_group)

            # Action buttons
            action_group = QGroupBox("Actions")
            action_layout = QVBoxLayout(action_group)
            self.apply_btn = QPushButton("Apply && Re-convert Preview")
            self.apply_btn.setStyleSheet("background-color: #7d3c98; font-weight: bold;")
            self.apply_btn.clicked.connect(self.apply_and_reconvert)
            action_layout.addWidget(self.apply_btn)

            self.save_defaults_btn = QPushButton("Save as Default")
            self.save_defaults_btn.clicked.connect(self.save_as_default)
            action_layout.addWidget(self.save_defaults_btn)

            self.reset_defaults_btn = QPushButton("Reset to Factory")
            self.reset_defaults_btn.setStyleSheet("color: #e74c3c;")
            self.reset_defaults_btn.clicked.connect(self.reset_to_factory)
            action_layout.addWidget(self.reset_defaults_btn)

            right_layout.addWidget(action_group)
            right_layout.addStretch()

            top_splitter.addWidget(right_panel)

            # Set splitter proportions
            top_splitter.setSizes([420, 560, 320])

            main_layout.addWidget(top_splitter, 1)

            # ── BOTTOM: Library Manager ──────────────────────────────────
            bottom_tabs = QTabWidget()

            # Library tab
            lib_tab = QWidget()
            lib_layout = QVBoxLayout(lib_tab)

            # Stats row
            stats_row = QHBoxLayout()
            self.stats_total = QLabel("Total: -")
            self.stats_total.setStyleSheet("font-weight: bold;")
            stats_row.addWidget(self.stats_total)
            self.stats_raw = QLabel("Raw: -")
            self.stats_raw.setStyleSheet("color: #f39c12;")
            stats_row.addWidget(self.stats_raw)
            self.stats_converted = QLabel("Converted: -")
            self.stats_converted.setStyleSheet("color: #3498db;")
            stats_row.addWidget(self.stats_converted)
            self.stats_mp3 = QLabel("MP3: -")
            self.stats_mp3.setStyleSheet("color: #9b59b6;")
            stats_row.addWidget(self.stats_mp3)
            self.stats_complete = QLabel("Complete: -")
            self.stats_complete.setStyleSheet("color: #2ecc71; font-weight: bold;")
            stats_row.addWidget(self.stats_complete)
            stats_row.addStretch()
            lib_layout.addLayout(stats_row)

            # Progress bar
            self.progress_bar = QProgressBar()
            self.progress_bar.setMaximumHeight(18)
            self.progress_bar.setVisible(False)
            lib_layout.addWidget(self.progress_bar)

            # Batch action buttons
            batch_row = QHBoxLayout()
            self.batch_raw_btn = QPushButton("Generate All Missing Raw")
            self.batch_raw_btn.setStyleSheet("background-color: #2c5f2d;")
            self.batch_raw_btn.clicked.connect(lambda: self.run_batch("batch_raw"))
            batch_row.addWidget(self.batch_raw_btn)

            self.batch_convert_btn = QPushButton("Convert All Missing (RVC)")
            self.batch_convert_btn.setStyleSheet("background-color: #7d3c98;")
            self.batch_convert_btn.clicked.connect(lambda: self.run_batch("batch_convert"))
            batch_row.addWidget(self.batch_convert_btn)

            self.batch_mp3_btn = QPushButton("Export All to MP3")
            self.batch_mp3_btn.setStyleSheet("background-color: #1a5276;")
            self.batch_mp3_btn.clicked.connect(lambda: self.run_batch("batch_mp3"))
            batch_row.addWidget(self.batch_mp3_btn)

            self.sync_btn = QPushButton("Sync to APK (Full Pipeline)")
            self.sync_btn.setStyleSheet(
                "background-color: #c0392b; font-weight: bold; padding: 8px 16px;"
            )
            self.sync_btn.clicked.connect(lambda: self.run_batch("sync"))
            batch_row.addWidget(self.sync_btn)

            self.cancel_btn = QPushButton("Cancel")
            self.cancel_btn.setStyleSheet("background-color: #922b21;")
            self.cancel_btn.setVisible(False)
            self.cancel_btn.clicked.connect(self.cancel_batch)
            batch_row.addWidget(self.cancel_btn)

            self.refresh_btn = QPushButton("Refresh")
            self.refresh_btn.clicked.connect(self.refresh_all)
            batch_row.addWidget(self.refresh_btn)

            lib_layout.addLayout(batch_row)

            bottom_tabs.addTab(lib_tab, "Library Manager")

            # Log tab
            log_tab = QWidget()
            log_layout = QVBoxLayout(log_tab)
            self.log_text = QTextEdit()
            self.log_text.setReadOnly(True)
            self.log_text.setStyleSheet(
                "background: #0a0a0a; color: #0f0; font-family: 'JetBrains Mono', "
                "'Fira Code', monospace; font-size: 11px;"
            )
            log_layout.addWidget(self.log_text)
            clear_log_btn = QPushButton("Clear Log")
            clear_log_btn.clicked.connect(self.log_text.clear)
            log_layout.addWidget(clear_log_btn)
            bottom_tabs.addTab(log_tab, "Pipeline Log")

            bottom_tabs.setMaximumHeight(200)
            main_layout.addWidget(bottom_tabs)

        def _param_row(self, label_text, widget):
            """Create a labeled parameter row."""
            row = QHBoxLayout()
            label = QLabel(label_text)
            label.setMinimumWidth(140)
            label.setStyleSheet("font-size: 11px;")
            row.addWidget(label)
            row.addWidget(widget)
            return row

        # ── Tree population ──────────────────────────────────────────────
        def populate_tree(self):
            """Build the tree view from manifest, organized by friendly category names."""
            self.tree.clear()

            # Friendly category names and ordering
            CAT_LABELS = {
                "template":      "Boot & System Intros",
                "transition":    "Screen Intros & Transitions",
                "connector":     "Sentence Connectors",
                "condition":     "Weather Conditions",
                "forecast_body": "Forecast Phrases",
                "hazard":        "Weather Alerts & Hazards",
                "eas":           "Emergency Alert Phrases",
                "aqi":           "Air Quality",
                "pollen":        "Pollen & Allergy",
                "day":           "Days of the Week",
                "time":          "Time of Day",
                "temp":          "Temperatures (degrees)",
                "high":          "High Temperatures",
                "low":           "Low Temperatures",
                "number":        "Numbers (0-999)",
                "letter":        "Letters (A-Z)",
                "digit":         "Digits (0-9)",
                "unit":          "Units of Measure",
                "obs_count":     "Station Counts",
                "city":          "City Names",
                "city_in":       "City Names (in...)",
                "state":         "State Names",
            }
            CAT_ORDER = list(CAT_LABELS.keys())

            categories = {}
            for key, text in self.manifest.items():
                cat = key.split("/")[0]
                if cat not in categories:
                    categories[cat] = []
                categories[cat].append((key, text))

            visible = 0
            # Show in defined order, then any remaining
            ordered_cats = [c for c in CAT_ORDER if c in categories]
            ordered_cats += [c for c in sorted(categories) if c not in CAT_ORDER]

            for cat in ordered_cats:
                items = categories[cat]
                label = CAT_LABELS.get(cat, cat.replace("_", " ").title())
                cat_item = QTreeWidgetItem([f"{label}", f"({len(items)} clips)", ""])
                cat_item.setFlags(cat_item.flags() & ~Qt.ItemIsSelectable | Qt.ItemIsEnabled)

                # Category-level coloring
                cat_complete = 0
                cat_partial = 0
                for key, text in items:
                    r, c, m = clip_status(key)
                    child = QTreeWidgetItem([key.split("/", 1)[1], text, ""])
                    child.setData(0, Qt.UserRole, key)  # store full key

                    if r and c and m:
                        child.setForeground(2, QColor("#2ecc71"))
                        child.setText(2, "Complete")
                        cat_complete += 1
                    elif r:
                        child.setForeground(2, QColor("#f39c12"))
                        child.setText(2, "Raw only" if not c else "No MP3")
                        cat_partial += 1
                    else:
                        child.setForeground(2, QColor("#e74c3c"))
                        child.setText(2, "Missing")
                    cat_item.addChild(child)
                    visible += 1

                # Color the category header
                if cat_complete == len(items):
                    cat_item.setForeground(0, QColor("#2ecc71"))
                    cat_item.setForeground(1, QColor("#2ecc71"))
                elif cat_complete > 0 or cat_partial > 0:
                    cat_item.setForeground(0, QColor("#f39c12"))
                    cat_item.setForeground(1, QColor("#f39c12"))
                else:
                    cat_item.setForeground(0, QColor("#e74c3c"))
                    cat_item.setForeground(1, QColor("#e74c3c"))

                self.tree.addTopLevelItem(cat_item)

            self.clip_count_label.setText(f"{visible} clips")

        def filter_tree(self, text):
            """Filter tree items by search text."""
            query = text.lower().strip()
            visible = 0
            for i in range(self.tree.topLevelItemCount()):
                cat_item = self.tree.topLevelItem(i)
                cat_visible = 0
                for j in range(cat_item.childCount()):
                    child = cat_item.child(j)
                    key = child.data(0, Qt.UserRole) or ""
                    clip_text = child.text(1)
                    match = (not query or query in key.lower() or query in clip_text.lower())
                    child.setHidden(not match)
                    if match:
                        cat_visible += 1
                        visible += 1
                cat_item.setHidden(cat_visible == 0)
                if cat_visible > 0 and query:
                    cat_item.setExpanded(True)
            self.clip_count_label.setText(f"{visible} clips")

        # ── Clip selection ───────────────────────────────────────────────
        def on_clip_selected(self, item, column):
            """Handle tree item click."""
            key = item.data(0, Qt.UserRole)
            if not key:
                return  # category header
            self.current_clip_key = key
            text = self.manifest.get(key, "")
            r, c, m = clip_status(key)

            self.clip_key_label.setText(key)
            self.clip_text_label.setText(f'"{text}"')
            self.preview_text.setPlainText(text)

            status_parts = []
            if r:
                status_parts.append('<span style="color:#2ecc71">Raw</span>')
            else:
                status_parts.append('<span style="color:#e74c3c">Raw</span>')
            if c:
                status_parts.append('<span style="color:#2ecc71">Converted</span>')
            else:
                status_parts.append('<span style="color:#e74c3c">Converted</span>')
            if m:
                status_parts.append('<span style="color:#2ecc71">MP3</span>')
            else:
                status_parts.append('<span style="color:#e74c3c">MP3</span>')
            self.clip_status_label.setText(" | ".join(status_parts))

            # Enable/disable playback buttons
            self.play_raw_btn.setEnabled(r)
            self.play_converted_btn.setEnabled(c)
            self.play_mp3_btn.setEnabled(m)
            self.ab_btn.setEnabled(r and c)

            # Load waveform for best available version
            if c:
                self.canvas.load_wav(OUTPUT_DIR / f"{key}.wav")
            elif r:
                self.canvas.load_wav(RAW_DIR / f"{key}.wav")
            else:
                self.canvas.clear_display()

        # ── Playback ─────────────────────────────────────────────────────
        def play_clip(self, stage):
            """Play a clip at the given pipeline stage."""
            key = self.current_clip_key
            if not key:
                return
            self.stop_playback()
            if stage == "raw":
                path = RAW_DIR / f"{key}.wav"
            elif stage == "converted":
                path = OUTPUT_DIR / f"{key}.wav"
            elif stage == "mp3":
                path = ASSETS_DIR / f"{key}.mp3"
            elif stage == "file":
                path = Path(key)  # direct path
            else:
                return
            if not path.exists():
                self.log_msg(f"File not found: {path}")
                return
            # Update waveform display for WAV files
            if str(path).endswith(".wav"):
                self.canvas.load_wav(path)
            vol = self.volume_slider.value() / 100.0
            vol_db = max(-60, int(20 * np.log10(vol))) if vol > 0 else -60
            try:
                self.playback_proc = subprocess.Popen(
                    ["ffplay", "-nodisp", "-autoexit", "-loglevel", "quiet",
                     "-volume", str(self.volume_slider.value()), str(path)],
                    stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL
                )
                self.status_label.setText(f"Playing: {path.name}")
            except FileNotFoundError:
                if str(path).endswith(".wav"):
                    try:
                        self.playback_proc = subprocess.Popen(
                            ["aplay", str(path)],
                            stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL
                        )
                        self.status_label.setText(f"Playing: {path.name}")
                    except FileNotFoundError:
                        self.log_msg("ERROR: Neither ffplay nor aplay found.")
                else:
                    self.log_msg("ERROR: ffplay not found. Install ffmpeg.")

        def stop_playback(self):
            """Stop current audio playback."""
            if self.playback_proc and self.playback_proc.poll() is None:
                self.playback_proc.terminate()
                try:
                    self.playback_proc.wait(timeout=2)
                except subprocess.TimeoutExpired:
                    self.playback_proc.kill()
            self.playback_proc = None
            self.status_label.setText("Ready")

        def ab_compare(self):
            """Play raw then converted for side-by-side comparison."""
            key = self.current_clip_key
            if not key:
                return
            raw_path = RAW_DIR / f"{key}.wav"
            conv_path = OUTPUT_DIR / f"{key}.wav"
            if not raw_path.exists() or not conv_path.exists():
                self.log_msg("A/B compare requires both raw and converted files.")
                return
            self.log_msg(f"A/B Compare: {key}")
            self.log_msg("  Playing RAW...")
            self.stop_playback()
            # Play raw, then queue converted
            self.playback_proc = subprocess.Popen(
                ["ffplay", "-nodisp", "-autoexit", "-loglevel", "quiet",
                 "-volume", str(self.volume_slider.value()), str(raw_path)],
                stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL
            )
            self.status_label.setText(f"A/B: Raw ({key})")
            self.canvas.load_wav(raw_path)
            # Set a timer to check when raw finishes and play converted
            self._ab_conv_path = conv_path
            self._ab_timer = QTimer()
            self._ab_timer.timeout.connect(self._ab_check_next)
            self._ab_timer.start(200)

        def _ab_check_next(self):
            """Check if raw playback finished, then play converted."""
            if self.playback_proc and self.playback_proc.poll() is not None:
                self._ab_timer.stop()
                self.log_msg("  Playing CONVERTED...")
                self.canvas.load_wav(self._ab_conv_path)
                self.playback_proc = subprocess.Popen(
                    ["ffplay", "-nodisp", "-autoexit", "-loglevel", "quiet",
                     "-volume", str(self.volume_slider.value()), str(self._ab_conv_path)],
                    stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL
                )
                self.status_label.setText(f"A/B: Converted")

        # ── Preview generation ───────────────────────────────────────────
        def generate_raw_preview(self):
            """Generate a raw Piper TTS preview from the text box."""
            text = self.preview_text.toPlainText().strip()
            if not text:
                return
            self.gen_raw_btn.setEnabled(False)
            self.status_label.setText("Generating raw preview...")
            self.worker = PipelineWorker(
                "generate_preview",
                text=text,
                output="/tmp/voice_studio_preview.wav"
            )
            self.worker.log.connect(self.log_msg)
            self.worker.finished.connect(self._on_preview_done)
            self.worker.start()

        def generate_rvc_preview(self):
            """Convert the current preview through RVC."""
            raw_path = Path("/tmp/voice_studio_preview.wav")
            if not raw_path.exists():
                # Generate raw first if it does not exist
                text = self.preview_text.toPlainText().strip()
                if not text:
                    return
                self.log_msg("No raw preview yet — generating first...")
                self.gen_rvc_btn.setEnabled(False)
                self.status_label.setText("Generating raw then RVC...")
                self.worker = PipelineWorker(
                    "generate_preview",
                    text=text,
                    output="/tmp/voice_studio_preview.wav"
                )
                self.worker.log.connect(self.log_msg)
                self.worker.finished.connect(self._on_raw_then_rvc)
                self.worker.start()
                return

            self._start_rvc_preview()

        def _on_raw_then_rvc(self, result):
            """After raw generation completes, start RVC."""
            if result.startswith("ERROR:"):
                self.log_msg(result)
                self.gen_rvc_btn.setEnabled(True)
                self.status_label.setText("Ready")
                return
            self._start_rvc_preview()

        def _start_rvc_preview(self):
            """Kick off RVC conversion on the preview file."""
            self.gen_rvc_btn.setEnabled(False)
            self.status_label.setText("Running RVC conversion...")
            settings = self._read_tuning_panel()
            self.worker = PipelineWorker(
                "rvc_preview",
                input="/tmp/voice_studio_preview.wav",
                output="/tmp/voice_studio_preview_rvc.wav",
                settings=settings
            )
            self.worker.log.connect(self.log_msg)
            self.worker.finished.connect(self._on_preview_done)
            self.worker.start()

        def _on_preview_done(self, result):
            """Handle preview generation completion."""
            self.gen_raw_btn.setEnabled(True)
            self.gen_rvc_btn.setEnabled(True)
            if result.startswith("RAW_PREVIEW:"):
                path = result.split(":", 1)[1]
                self.canvas.load_wav(path)
                self.log_msg(f"Raw preview ready: {path}")
                self.status_label.setText("Raw preview ready")
                # Auto-play
                self.stop_playback()
                self.playback_proc = subprocess.Popen(
                    ["ffplay", "-nodisp", "-autoexit", "-loglevel", "quiet",
                     "-volume", str(self.volume_slider.value()), path],
                    stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL
                )
            elif result.startswith("RVC_PREVIEW:"):
                path = result.split(":", 1)[1]
                self.canvas.load_wav(path)
                self.log_msg(f"RVC preview ready: {path}")
                self.status_label.setText("RVC preview ready")
                self.stop_playback()
                self.playback_proc = subprocess.Popen(
                    ["ffplay", "-nodisp", "-autoexit", "-loglevel", "quiet",
                     "-volume", str(self.volume_slider.value()), path],
                    stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL
                )
            elif result.startswith("ERROR:"):
                self.log_msg(result)
                self.status_label.setText("Error")
            else:
                self.status_label.setText("Ready")

        # ── Audio visualization ──────────────────────────────────────────
        def toggle_spectrogram(self):
            self.canvas.toggle_view()
            # Reload current audio
            key = self.current_clip_key
            if key:
                conv = OUTPUT_DIR / f"{key}.wav"
                raw = RAW_DIR / f"{key}.wav"
                if conv.exists():
                    self.canvas.load_wav(conv)
                elif raw.exists():
                    self.canvas.load_wav(raw)
            self.toggle_view_btn.setText(
                "Toggle Waveform" if self.canvas.show_spectrogram else "Toggle Spectrogram"
            )

        # ── RVC tuning ───────────────────────────────────────────────────
        def _read_tuning_panel(self):
            """Read current values from the tuning panel widgets."""
            return {
                "transpose": self.transpose_spin.value(),
                "index_rate": self.index_rate_spin.value(),
                "filter_radius": self.filter_radius_spin.value(),
                "volume_envelope": self.vol_env_spin.value(),
                "protect": self.protect_spin.value(),
                "clean_strength": self.clean_spin.value(),
                "f0_method": self.f0_combo.currentText(),
            }

        def _set_tuning_panel(self, settings):
            """Write values to the tuning panel widgets."""
            self.transpose_spin.setValue(settings.get("transpose", -3))
            self.index_rate_spin.setValue(settings.get("index_rate", 0.9))
            self.filter_radius_spin.setValue(settings.get("filter_radius", 3))
            self.vol_env_spin.setValue(settings.get("volume_envelope", 0.25))
            self.protect_spin.setValue(settings.get("protect", 0.33))
            self.clean_spin.setValue(settings.get("clean_strength", 0.7))
            idx = self.f0_combo.findText(settings.get("f0_method", "rmvpe"))
            if idx >= 0:
                self.f0_combo.setCurrentIndex(idx)

        def apply_and_reconvert(self):
            """Re-run RVC conversion on the preview with current tuning parameters."""
            raw_path = Path("/tmp/voice_studio_preview.wav")
            if not raw_path.exists():
                self.log_msg("No raw preview to reconvert. Generate one first.")
                return
            self._start_rvc_preview()

        def save_as_default(self):
            """Save current tuning panel values as the default settings."""
            settings = self._read_tuning_panel()
            save_settings(settings)
            self.settings = settings
            self.log_msg(f"Settings saved to {SETTINGS_FILE}")
            self.status_label.setText("Settings saved")

        def reset_to_factory(self):
            """Reset tuning parameters to factory defaults."""
            self._set_tuning_panel(DEFAULT_RVC_SETTINGS)
            self.log_msg("Tuning reset to factory defaults (not saved yet).")

        # ── Batch operations ─────────────────────────────────────────────
        def run_batch(self, task):
            """Start a batch pipeline operation in a worker thread."""
            if self.worker and self.worker.isRunning():
                self.log_msg("A batch operation is already running.")
                return
            self._set_batch_ui(True)
            self.progress_bar.setValue(0)
            self.progress_bar.setVisible(True)
            self.log_msg(f"Starting: {task}")

            self.worker = PipelineWorker(task)
            self.worker.log.connect(self.log_msg)
            self.worker.progress.connect(self._on_progress)
            self.worker.finished.connect(self._on_batch_done)
            self.worker.start()

        def cancel_batch(self):
            """Cancel the running batch operation."""
            if self.worker:
                self.worker.cancel()
                self.log_msg("Cancellation requested...")

        def _set_batch_ui(self, running):
            """Enable/disable batch buttons during operations."""
            enabled = not running
            self.batch_raw_btn.setEnabled(enabled)
            self.batch_convert_btn.setEnabled(enabled)
            self.batch_mp3_btn.setEnabled(enabled)
            self.sync_btn.setEnabled(enabled)
            self.cancel_btn.setVisible(running)

        def _on_progress(self, current, total):
            """Update progress bar."""
            self.progress_bar.setMaximum(total)
            self.progress_bar.setValue(current)
            pct = int(current / total * 100) if total > 0 else 0
            self.status_label.setText(f"Processing: {current}/{total} ({pct}%)")

        def _on_batch_done(self, summary):
            """Handle batch operation completion."""
            self._set_batch_ui(False)
            self.progress_bar.setVisible(False)
            self.log_msg(summary)
            self.status_label.setText(summary)
            self.refresh_all()

        # ── Refresh ──────────────────────────────────────────────────────
        def refresh_all(self):
            """Reload manifest and refresh all displays."""
            self.manifest = get_manifest()
            self.populate_tree()
            self.update_library_stats()
            if self.current_clip_key:
                # Re-select the current clip if still valid
                self.on_clip_reselect(self.current_clip_key)

        def update_library_stats(self):
            """Update the library stats labels."""
            s = pipeline_summary(self.manifest)
            self.stats_total.setText(f"Total: {s['total']}")
            self.stats_raw.setText(f"Raw: {s['raw']}")
            self.stats_converted.setText(f"Converted: {s['converted']}")
            self.stats_mp3.setText(f"MP3: {s['mp3']}")
            self.stats_complete.setText(f"Complete: {s['complete']}/{s['total']}")

        def on_clip_reselect(self, key):
            """Re-select a clip in the tree by key."""
            for i in range(self.tree.topLevelItemCount()):
                cat_item = self.tree.topLevelItem(i)
                for j in range(cat_item.childCount()):
                    child = cat_item.child(j)
                    if child.data(0, Qt.UserRole) == key:
                        self.tree.setCurrentItem(child)
                        self.on_clip_selected(child, 0)
                        return

        # ── Logging ──────────────────────────────────────────────────────
        def log_msg(self, text):
            """Append a message to the log."""
            timestamp = time.strftime("%H:%M:%S")
            self.log_text.append(f"[{timestamp}] {text}")

        def closeEvent(self, event):
            self.stop_playback()
            if self.worker and self.worker.isRunning():
                self.worker.cancel()
                self.worker.wait(3000)
            event.accept()


# ═════════════════════════════════════════════════════════════════════════════
# MAIN ENTRY
# ═════════════════════════════════════════════════════════════════════════════
def main_gui():
    if not HAS_GUI:
        print("PySide6 is required for GUI mode.")
        print("Run a CLI command or install PySide6:")
        print("  pip install PySide6 soundfile numpy matplotlib")
        sys.exit(1)

    app = QApplication(sys.argv)
    app.setApplicationName("Allen Jackson Voice Studio")
    window = VoiceStudioWindow()
    window.show()
    sys.exit(app.exec())


if __name__ == "__main__":
    main_gui()
