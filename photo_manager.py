#!/usr/bin/env python3
"""
Photo Manager for Frameo frames -- transfer, list, and delete photos via ADB.

Uses the same PySide6 GUI framework and CLI patterns as adb_manager.py.
Supports drag-and-drop, file picker, batch transfer, thumbnails, and progress.
"""
import argparse
import os
import sys
import subprocess
import platform
import shlex
import shutil
import threading
import time
import re
import json
import tempfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

# --- CONFIGURATION ---
SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
CONFIG_FILE = os.path.join(SCRIPT_DIR, "photo_config.json")

REMOTE_DIRS = {
    "onthe8s": "/sdcard/onthe8s_photos/",
    "frameo":  "/sdcard/frameo_files/media/",
}
DEFAULT_REMOTE_DIR = "onthe8s"

IMAGE_EXTENSIONS = {".jpg", ".jpeg", ".png", ".bmp", ".gif", ".webp", ".tiff", ".tif"}
IMAGE_GLOB = "Images (*.jpg *.jpeg *.png *.bmp *.gif *.webp *.tiff *.tif)"

CLI_COMMANDS = {"list", "push", "delete", "devices", "help", "-h", "--help"}
DEVICE_HELP = "ADB serial, emulator ID, USB device serial, or IP:PORT"

# --- ADB HELPERS (shared patterns from adb_manager.py) ---

def find_adb():
    """Aggressively hunts for the ADB executable across system paths and common locations."""
    path = shutil.which("adb")
    if path:
        return path

    if platform.system() == "Windows":
        common_paths = [
            os.path.expandvars(r"%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"),
            r"C:\adb\adb.exe",
            r"C:\Program Files (x86)\Android\android-sdk\platform-tools\adb.exe",
        ]
    else:
        common_paths = [
            "/usr/bin/adb",
            "/usr/local/bin/adb",
            "/opt/android-sdk/platform-tools/adb",
            os.path.expanduser("~/Android/Sdk/platform-tools/adb"),
        ]

    for p in common_paths:
        if os.path.exists(p):
            return p

    try:
        cmd = "where adb" if platform.system() == "Windows" else "which adb"
        result = subprocess.check_output(cmd, shell=True, text=True).strip()
        if result and os.path.exists(result.split("\n")[0]):
            return result.split("\n")[0]
    except Exception:
        pass

    return "adb"


ADB_CMD = find_adb()


def load_config():
    if os.path.exists(CONFIG_FILE):
        try:
            with open(CONFIG_FILE, "r") as f:
                return json.load(f)
        except Exception:
            pass
    return {"recent_devices": [], "last_local_dir": "", "last_remote_dir": DEFAULT_REMOTE_DIR}


def save_config(config):
    try:
        with open(CONFIG_FILE, "w") as f:
            json.dump(config, f)
    except Exception:
        pass


def normalize_device(device):
    raw = (device or "").strip()
    if not raw:
        return ""
    # Bare IPv4 => add default ADB port
    try:
        import ipaddress
        ipaddress.IPv4Address(raw)
        return f"{raw}:5555"
    except Exception:
        pass
    return raw


def is_network_device(device):
    raw = normalize_device(device)
    if ":" not in raw:
        return False
    host, port = raw.rsplit(":", 1)
    try:
        import ipaddress
        ipaddress.IPv4Address(host)
        return port.isdigit()
    except Exception:
        return False


def format_command(cmd):
    return " ".join(shlex.quote(str(part)) for part in cmd)


def run_command_stream(cmd, line_cb=None, timeout=30):
    """Run a command and stream merged stdout/stderr lines to callback."""
    try:
        process = subprocess.Popen(
            cmd, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True
        )
        output_lines = []
        current = ""
        while True:
            ch = process.stdout.read(1)
            if ch == "" and process.poll() is not None:
                break
            if ch in ("\n", "\r"):
                clean_line = current.strip()
                if clean_line:
                    output_lines.append(clean_line)
                    if line_cb:
                        line_cb(clean_line)
                current = ""
            else:
                current += ch
        trailing = current.strip()
        if trailing:
            output_lines.append(trailing)
            if line_cb:
                line_cb(trailing)
        process.wait(timeout=timeout)
        return process.returncode, "\n".join(output_lines)
    except FileNotFoundError:
        if line_cb:
            line_cb(f"[FATAL] ADB not found at '{cmd[0]}'. Check installation.")
        return -1, "NOT_FOUND"
    except subprocess.TimeoutExpired:
        try:
            process.kill()
        except Exception:
            pass
        if line_cb:
            line_cb(f"[TIMEOUT] Command timed out after {timeout}s.")
        return -1, "TIMEOUT"
    except Exception as e:
        if line_cb:
            line_cb(f"[ERROR] {str(e)}")
        return -1, str(e)


def list_adb_devices(log_cb=None):
    """Return attached ADB devices from 'adb devices -l'."""
    ret, output = run_command_stream([ADB_CMD, "devices", "-l"], line_cb=None, timeout=20)
    if ret != 0:
        if log_cb:
            log_cb("[Error] Failed to enumerate attached ADB devices.")
        return []

    devices = []
    for raw_line in output.splitlines():
        line = raw_line.strip()
        if not line or line.startswith("List of devices attached"):
            continue
        parts = line.split()
        if len(parts) < 2:
            continue

        serial = parts[0]
        state = parts[1]
        if state != "device":
            continue

        model = ""
        transport = "USB"
        for part in parts[2:]:
            if part.startswith("model:"):
                model = part.split(":", 1)[1]
            elif part.startswith("usb:"):
                transport = "USB"

        if is_network_device(serial):
            transport = "TCP/IP"
        elif serial.startswith("emulator-"):
            transport = "Emulator"

        devices.append({
            "serial": serial,
            "state": state,
            "transport": transport,
            "model": model,
            "raw": raw_line,
        })

    return devices


def ensure_device_online(device, log_cb=None, status_cb=None):
    """Ensure target device is online and connected to ADB."""
    device = normalize_device(device)
    network_target = is_network_device(device)

    def log(msg):
        if log_cb:
            log_cb(msg)

    def status(msg):
        if status_cb:
            status_cb(msg)

    def parse_state(output):
        for line in output.splitlines():
            if line.startswith(device):
                parts = line.split()
                if len(parts) >= 2:
                    return parts[1]
        return None

    _, output = run_command_stream([ADB_CMD, "devices"], line_cb=None, timeout=10)
    state = parse_state(output)

    if state == "device":
        log(f"[Check] Device online: {device}")
        return True

    if state == "unauthorized":
        log(f"[Error] Device unauthorized: {device}. Authorize it on the device and retry.")
        status("ADB unauthorized.")
        return False

    if state == "offline" and network_target:
        log(f"[System] Network device {device} is OFFLINE. Attempting connection reset...")
        status("Resetting TCP/IP connection...")
        run_command_stream([ADB_CMD, "disconnect", device], line_cb=None, timeout=10)
        run_command_stream([ADB_CMD, "connect", device], line_cb=lambda l: log(f"[ADB] {l}"), timeout=20)
        _, output = run_command_stream([ADB_CMD, "devices"], line_cb=None, timeout=10)
        state = parse_state(output)

    if state is None and network_target:
        status("Connecting...")
        log(f"[System] Attempting to connect to {device}...")
        run_command_stream([ADB_CMD, "connect", device], line_cb=lambda l: log(f"[ADB] {l}"), timeout=20)
        _, output = run_command_stream([ADB_CMD, "devices"], line_cb=None, timeout=10)
        state = parse_state(output)

    if state == "device":
        log(f"[Check] Device online: {device}")
        return True

    log(f"[Error] Device not reachable: {device}")
    status("Device unreachable.")
    return False


# --- PHOTO OPERATIONS ---

def list_remote_photos(device, remote_dir, log_cb=None):
    """List image files in a remote directory on the device."""
    device = normalize_device(device)
    cmd = [ADB_CMD, "-s", device, "shell", "ls", "-la", remote_dir]
    ret, output = run_command_stream(cmd, line_cb=None, timeout=30)
    if ret != 0:
        if log_cb:
            log_cb(f"[Error] Could not list {remote_dir}")
        return []

    files = []
    for line in output.splitlines():
        line = line.strip()
        if not line or line.startswith("total") or line.startswith("ls:"):
            continue
        # Parse ls -la output: permissions links owner group size date time name
        parts = line.split(None, 7)
        if len(parts) < 8:
            continue
        name = parts[7]
        # Skip directories (permission starts with d)
        if parts[0].startswith("d"):
            continue
        ext = os.path.splitext(name)[1].lower()
        if ext not in IMAGE_EXTENSIONS:
            continue
        try:
            size = int(parts[4])
        except ValueError:
            size = 0
        date_str = f"{parts[5]} {parts[6]}"
        files.append({
            "name": name,
            "size": size,
            "date": date_str,
            "path": remote_dir + name,
        })

    return files


def push_file(device, local_path, remote_dir, log_cb=None, progress_cb=None):
    """Push a single file to the device. Returns (success, remote_path)."""
    device = normalize_device(device)
    basename = os.path.basename(local_path)
    remote_path = remote_dir + basename

    # Ensure remote directory exists
    run_command_stream(
        [ADB_CMD, "-s", device, "shell", "mkdir", "-p", remote_dir],
        line_cb=None, timeout=10
    )

    local_size = os.path.getsize(local_path)
    cmd = [ADB_CMD, "-s", device, "push", local_path, remote_path]

    def on_line(line):
        if log_cb:
            log_cb(f"[Push] {line}")
        if progress_cb:
            pct_match = re.search(r"(\d+)%", line)
            if pct_match:
                progress_cb(int(pct_match.group(1)))

    ret, output = run_command_stream(cmd, line_cb=on_line, timeout=600)
    success = ret == 0
    if success and log_cb:
        log_cb(f"[OK] {basename} -> {remote_path} ({local_size:,} bytes)")
    elif not success and log_cb:
        log_cb(f"[FAIL] {basename}: push returned {ret}")
    return success, remote_path


def push_files_batch(device, local_paths, remote_dir, log_cb=None, progress_cb=None):
    """Push multiple files with overall progress tracking. Returns (succeeded, failed) counts."""
    total = len(local_paths)
    succeeded = 0
    failed = 0

    for i, path in enumerate(local_paths, 1):
        if log_cb:
            log_cb(f"[Batch] Transferring {i}/{total}: {os.path.basename(path)}")

        def file_progress(pct):
            # Map per-file progress into overall progress
            overall = int(((i - 1) / total * 100) + (pct / total))
            if progress_cb:
                progress_cb(min(overall, 99))

        ok, _ = push_file(device, path, remote_dir, log_cb=log_cb, progress_cb=file_progress)
        if ok:
            succeeded += 1
        else:
            failed += 1

    if progress_cb:
        progress_cb(100)
    return succeeded, failed


def delete_remote_file(device, remote_path, log_cb=None):
    """Delete a single file from the device."""
    device = normalize_device(device)
    cmd = [ADB_CMD, "-s", device, "shell", "rm", "-f", remote_path]
    ret, _ = run_command_stream(cmd, line_cb=None, timeout=15)
    if ret == 0:
        if log_cb:
            log_cb(f"[Deleted] {remote_path}")
        return True
    else:
        if log_cb:
            log_cb(f"[Error] Failed to delete {remote_path}")
        return False


def delete_remote_files(device, remote_paths, log_cb=None, progress_cb=None):
    """Delete multiple files from the device. Returns (succeeded, failed) counts."""
    total = len(remote_paths)
    succeeded = 0
    failed = 0
    for i, rp in enumerate(remote_paths, 1):
        ok = delete_remote_file(device, rp, log_cb=log_cb)
        if ok:
            succeeded += 1
        else:
            failed += 1
        if progress_cb:
            progress_cb(int(i / total * 100))
    return succeeded, failed


def pull_thumbnail(device, remote_path, local_dest, max_dim=160, log_cb=None):
    """Pull a file from the device to a local temp path for thumbnailing."""
    device = normalize_device(device)
    cmd = [ADB_CMD, "-s", device, "pull", remote_path, local_dest]
    ret, _ = run_command_stream(cmd, line_cb=None, timeout=60)
    return ret == 0


def collect_local_images(paths):
    """Given a mix of files and directories, return a flat list of image file paths."""
    results = []
    for p in paths:
        if os.path.isdir(p):
            for entry in sorted(os.listdir(p)):
                full = os.path.join(p, entry)
                if os.path.isfile(full) and os.path.splitext(entry)[1].lower() in IMAGE_EXTENSIONS:
                    results.append(full)
        elif os.path.isfile(p):
            if os.path.splitext(p)[1].lower() in IMAGE_EXTENSIONS:
                results.append(p)
    return results


def human_size(num_bytes):
    for unit in ("B", "KB", "MB", "GB"):
        if abs(num_bytes) < 1024:
            return f"{num_bytes:.1f} {unit}"
        num_bytes /= 1024
    return f"{num_bytes:.1f} TB"


# --- CLI MODE ---

def is_cli_mode(argv):
    return len(argv) > 1 and argv[1] in CLI_COMMANDS


def run_cli(argv):
    parser = argparse.ArgumentParser(description="Photo Manager -- transfer and manage photos on Frameo frames via ADB")
    sub = parser.add_subparsers(dest="command")

    sub.add_parser("devices", help="List connected ADB devices")

    p_list = sub.add_parser("list", help="List photos on device")
    p_list.add_argument("--device", required=True, help=DEVICE_HELP)
    p_list.add_argument("--dir", choices=list(REMOTE_DIRS.keys()), default=DEFAULT_REMOTE_DIR,
                        help=f"Remote directory alias (default: {DEFAULT_REMOTE_DIR})")

    p_push = sub.add_parser("push", help="Push photos to device")
    p_push.add_argument("--device", required=True, help=DEVICE_HELP)
    p_push.add_argument("--dir", choices=list(REMOTE_DIRS.keys()), default=DEFAULT_REMOTE_DIR,
                        help=f"Remote directory alias (default: {DEFAULT_REMOTE_DIR})")
    p_push.add_argument("files", nargs="+", help="Image files or directories to transfer")

    p_del = sub.add_parser("delete", help="Delete photos from device")
    p_del.add_argument("--device", required=True, help=DEVICE_HELP)
    p_del.add_argument("--dir", choices=list(REMOTE_DIRS.keys()), default=DEFAULT_REMOTE_DIR,
                        help=f"Remote directory alias (default: {DEFAULT_REMOTE_DIR})")
    p_del.add_argument("files", nargs="+", help="Filenames to delete (basename only, no path)")

    args = parser.parse_args(argv)
    if not args.command:
        parser.print_help()
        return 1

    if args.command == "devices":
        ret, _ = run_command_stream([ADB_CMD, "devices", "-l"], line_cb=print, timeout=15)
        return 0 if ret == 0 else 1

    if args.command == "list":
        device = normalize_device(args.device)
        if not ensure_device_online(device, log_cb=print, status_cb=lambda s: print(f"[Status] {s}")):
            print(f"[Error] Device not reachable: {device}")
            return 1
        remote_dir = REMOTE_DIRS[args.dir]
        photos = list_remote_photos(device, remote_dir, log_cb=print)
        if not photos:
            print(f"[Result] No photos found in {remote_dir}")
            return 0
        print(f"[Result] {len(photos)} photo(s) in {remote_dir}:")
        for p in photos:
            print(f"  {p['name']}  {human_size(p['size'])}  {p['date']}")
        return 0

    if args.command == "push":
        device = normalize_device(args.device)
        if not ensure_device_online(device, log_cb=print, status_cb=lambda s: print(f"[Status] {s}")):
            print(f"[Error] Device not reachable: {device}")
            return 1
        remote_dir = REMOTE_DIRS[args.dir]
        images = collect_local_images(args.files)
        if not images:
            print("[Error] No valid image files found in the given paths.")
            return 1
        print(f"[Batch] Pushing {len(images)} image(s) to {remote_dir}")
        ok, fail = push_files_batch(
            device, images, remote_dir,
            log_cb=print,
            progress_cb=lambda p: print(f"[Progress] {p}%")
        )
        print(f"[Result] {ok} succeeded, {fail} failed")
        return 0 if fail == 0 else 1

    if args.command == "delete":
        device = normalize_device(args.device)
        if not ensure_device_online(device, log_cb=print, status_cb=lambda s: print(f"[Status] {s}")):
            print(f"[Error] Device not reachable: {device}")
            return 1
        remote_dir = REMOTE_DIRS[args.dir]
        remote_paths = [remote_dir + f for f in args.files]
        ok, fail = delete_remote_files(
            device, remote_paths,
            log_cb=print,
            progress_cb=lambda p: print(f"[Progress] {p}%")
        )
        print(f"[Result] {ok} deleted, {fail} failed")
        return 0 if fail == 0 else 1

    return 1


# --- BOOTSTRAPPER (venv with PySide6 + Pillow) ---
VENV_DIR = os.path.join(SCRIPT_DIR, ".photo_venv")


def setup_and_run(require_gui=True):
    """Ensures PySide6 and Pillow are available in a virtual environment."""
    if not require_gui:
        return

    if sys.prefix == sys.base_prefix:
        if not os.path.exists(VENV_DIR):
            print("--- First time setup: Creating Virtual Environment ---")
            subprocess.run([sys.executable, "-m", "venv", VENV_DIR], check=True)
            if platform.system() == "Windows":
                pip_exe = os.path.join(VENV_DIR, "Scripts", "pip.exe")
                python_exe = os.path.join(VENV_DIR, "Scripts", "python.exe")
            else:
                pip_exe = os.path.join(VENV_DIR, "bin", "pip")
                python_exe = os.path.join(VENV_DIR, "bin", "python")
            subprocess.run([pip_exe, "install", "PySide6", "Pillow"], check=True)
        else:
            python_exe = os.path.join(
                VENV_DIR, "Scripts" if platform.system() == "Windows" else "bin", "python"
            )

        sys.exit(subprocess.run([python_exe] + sys.argv).returncode)


if __name__ == "__main__" and sys.prefix == sys.base_prefix:
    setup_and_run(require_gui=not is_cli_mode(sys.argv))

if __name__ == "__main__" and is_cli_mode(sys.argv):
    sys.exit(run_cli(sys.argv[1:]))


# --- GUI APPLICATION ---
try:
    from PySide6.QtWidgets import (
        QApplication, QMainWindow, QWidget, QVBoxLayout, QHBoxLayout,
        QLineEdit, QPushButton, QLabel, QListWidget, QListWidgetItem,
        QFileDialog, QProgressBar, QTextEdit, QGroupBox, QComboBox,
        QAbstractItemView, QSplitter, QMessageBox,
    )
    from PySide6.QtCore import Qt, QThread, Signal, QTimer, QMimeData, QUrl, QSize
    from PySide6.QtGui import QPixmap, QIcon, QImage, QDragEnterEvent, QDropEvent
except ImportError:
    pass

try:
    from PIL import Image as PILImage
    HAS_PIL = True
except ImportError:
    HAS_PIL = False


def make_thumbnail_pixmap(path, size=120):
    """Create a QPixmap thumbnail from a local image file. Uses Pillow if available, falls back to Qt."""
    if HAS_PIL:
        try:
            img = PILImage.open(path)
            img.thumbnail((size, size), PILImage.LANCZOS)
            if img.mode == "RGBA":
                data = img.tobytes("raw", "RGBA")
                qimg = QImage(data, img.width, img.height, QImage.Format.Format_RGBA8888)
            else:
                img = img.convert("RGB")
                data = img.tobytes("raw", "RGB")
                qimg = QImage(data, img.width, img.height, QImage.Format.Format_RGB888)
            return QPixmap.fromImage(qimg)
        except Exception:
            pass

    # Fallback: use Qt's built-in loader
    pix = QPixmap(path)
    if not pix.isNull():
        return pix.scaled(size, size, Qt.AspectRatioMode.KeepAspectRatio, Qt.TransformationMode.SmoothTransformation)
    return None


class PhotoWorker(QThread):
    """Handles all long-running photo/ADB tasks off the main GUI thread."""
    log_signal = Signal(str)
    status_signal = Signal(str)
    progress_signal = Signal(int)
    finished_signal = Signal(bool)
    devices_signal = Signal(list)
    remote_photos_signal = Signal(list)
    thumbnail_ready_signal = Signal(str, object)  # remote_path, QPixmap

    def __init__(self, task_type, **kwargs):
        super().__init__()
        self.task_type = task_type
        self.kwargs = kwargs

    def run(self):
        dispatch = {
            "refresh_devices": self._refresh_devices,
            "list_remote": self._list_remote,
            "push": self._push,
            "delete": self._delete,
            "fetch_thumbnails": self._fetch_thumbnails,
        }
        handler = dispatch.get(self.task_type)
        if handler:
            handler()
        else:
            self.log_signal.emit(f"[Error] Unknown task: {self.task_type}")
            self.finished_signal.emit(False)

    def _refresh_devices(self):
        self.status_signal.emit("Scanning for devices...")
        devices = list_adb_devices(log_cb=lambda m: self.log_signal.emit(m))
        self.devices_signal.emit(devices)
        self.status_signal.emit(f"Found {len(devices)} device(s).")
        self.finished_signal.emit(True)

    def _list_remote(self):
        device = self.kwargs.get("device")
        remote_dir = self.kwargs.get("remote_dir")
        if not device:
            self.log_signal.emit("[Error] No device selected.")
            self.finished_signal.emit(False)
            return
        device = normalize_device(device)
        self.status_signal.emit(f"Listing photos in {remote_dir}...")
        if not ensure_device_online(device, log_cb=lambda m: self.log_signal.emit(m),
                                     status_cb=lambda s: self.status_signal.emit(s)):
            self.finished_signal.emit(False)
            return
        photos = list_remote_photos(device, remote_dir, log_cb=lambda m: self.log_signal.emit(m))
        self.remote_photos_signal.emit(photos)
        self.status_signal.emit(f"Found {len(photos)} photo(s) in {remote_dir}")
        self.progress_signal.emit(100)
        self.finished_signal.emit(True)

    def _push(self):
        device = self.kwargs.get("device")
        files = self.kwargs.get("files", [])
        remote_dir = self.kwargs.get("remote_dir")
        if not device or not files:
            self.log_signal.emit("[Error] Missing device or files.")
            self.finished_signal.emit(False)
            return
        device = normalize_device(device)
        self.status_signal.emit(f"Pushing {len(files)} file(s)...")
        if not ensure_device_online(device, log_cb=lambda m: self.log_signal.emit(m),
                                     status_cb=lambda s: self.status_signal.emit(s)):
            self.finished_signal.emit(False)
            return
        ok, fail = push_files_batch(
            device, files, remote_dir,
            log_cb=lambda m: self.log_signal.emit(m),
            progress_cb=lambda p: self.progress_signal.emit(p),
        )
        self.log_signal.emit(f"[Result] {ok} succeeded, {fail} failed")
        self.status_signal.emit(f"Transfer complete: {ok} OK, {fail} failed")
        self.finished_signal.emit(fail == 0)

    def _delete(self):
        device = self.kwargs.get("device")
        remote_paths = self.kwargs.get("remote_paths", [])
        if not device or not remote_paths:
            self.log_signal.emit("[Error] Missing device or file paths.")
            self.finished_signal.emit(False)
            return
        device = normalize_device(device)
        self.status_signal.emit(f"Deleting {len(remote_paths)} file(s)...")
        if not ensure_device_online(device, log_cb=lambda m: self.log_signal.emit(m),
                                     status_cb=lambda s: self.status_signal.emit(s)):
            self.finished_signal.emit(False)
            return
        ok, fail = delete_remote_files(
            device, remote_paths,
            log_cb=lambda m: self.log_signal.emit(m),
            progress_cb=lambda p: self.progress_signal.emit(p),
        )
        self.log_signal.emit(f"[Result] {ok} deleted, {fail} failed")
        self.status_signal.emit(f"Delete complete: {ok} OK, {fail} failed")
        self.finished_signal.emit(fail == 0)

    def _fetch_thumbnails(self):
        """Pull remote images to temp dir and emit thumbnail pixmaps."""
        device = self.kwargs.get("device")
        photos = self.kwargs.get("photos", [])
        if not device or not photos:
            self.finished_signal.emit(True)
            return
        device = normalize_device(device)
        tmp_dir = tempfile.mkdtemp(prefix="photo_mgr_thumbs_")
        total = len(photos)
        for i, photo in enumerate(photos, 1):
            if self.isInterruptionRequested():
                break
            remote_path = photo["path"]
            local_tmp = os.path.join(tmp_dir, photo["name"])
            ok = pull_thumbnail(device, remote_path, local_tmp, log_cb=lambda m: self.log_signal.emit(m))
            if ok and os.path.exists(local_tmp):
                pix = make_thumbnail_pixmap(local_tmp, size=120)
                if pix:
                    self.thumbnail_ready_signal.emit(remote_path, pix)
                try:
                    os.remove(local_tmp)
                except Exception:
                    pass
            self.progress_signal.emit(int(i / total * 100))
        # Clean up temp dir
        try:
            os.rmdir(tmp_dir)
        except Exception:
            pass
        self.finished_signal.emit(True)


class DropZone(QLabel):
    """A label that accepts drag-and-drop of files and emits dropped paths."""
    files_dropped = Signal(list)

    def __init__(self, parent=None):
        super().__init__(parent)
        self.setAcceptDrops(True)
        self.setAlignment(Qt.AlignmentFlag.AlignCenter)
        self.setText("Drag & drop photos here\nor use Browse button")
        self.setMinimumHeight(80)
        self.setStyleSheet(
            "border: 2px dashed #555; border-radius: 8px; color: #888; "
            "font-size: 13px; padding: 15px; background: #1a1a1a;"
        )

    def dragEnterEvent(self, event):
        if event.mimeData().hasUrls():
            event.acceptProposedAction()
            self.setStyleSheet(
                "border: 2px dashed #3498db; border-radius: 8px; color: #3498db; "
                "font-size: 13px; padding: 15px; background: #1e2a3a;"
            )

    def dragLeaveEvent(self, event):
        self.setStyleSheet(
            "border: 2px dashed #555; border-radius: 8px; color: #888; "
            "font-size: 13px; padding: 15px; background: #1a1a1a;"
        )

    def dropEvent(self, event):
        self.setStyleSheet(
            "border: 2px dashed #555; border-radius: 8px; color: #888; "
            "font-size: 13px; padding: 15px; background: #1a1a1a;"
        )
        paths = []
        for url in event.mimeData().urls():
            local = url.toLocalFile()
            if local:
                paths.append(local)
        if paths:
            images = collect_local_images(paths)
            if images:
                self.files_dropped.emit(images)


class PhotoManagerGui(QMainWindow):
    """Main application window for Photo Manager."""

    def __init__(self):
        super().__init__()
        self.setWindowTitle("Photo Manager -- Frameo Frame")
        self.setMinimumSize(900, 780)
        self.config = load_config()
        self.worker = None
        self.local_files = []       # list of local image paths queued for transfer
        self.remote_photos = []     # list of dicts from list_remote_photos
        self.thumb_cache = {}       # remote_path -> QPixmap
        self.init_ui()
        self.apply_dark_theme()
        self.log(f"[System] Using ADB: {ADB_CMD}")
        if HAS_PIL:
            self.log("[System] Pillow available for thumbnail generation.")
        else:
            self.log("[System] Pillow not found; using Qt fallback for thumbnails.")
        self.start_refresh_devices()

    def apply_dark_theme(self):
        self.setStyleSheet("""
            QMainWindow, QWidget { background-color: #2b2b2b; color: #ffffff; font-family: 'Segoe UI', sans-serif; }
            QPushButton { background-color: #3c3f41; border: 1px solid #555; padding: 6px; border-radius: 4px; }
            QPushButton:hover { background-color: #484a4c; }
            QPushButton:disabled { color: #666; }
            QLineEdit, QListWidget, QTextEdit { background-color: #1e1e1e; border: 1px solid #555; color: #fff; padding: 5px; }
            QProgressBar { border: 1px solid #555; border-radius: 3px; text-align: center; }
            QProgressBar::chunk { background-color: #3498db; }
            QGroupBox { border: 1px solid #555; border-radius: 4px; margin-top: 15px; font-weight: bold; }
            QGroupBox::title { subcontrol-origin: margin; left: 10px; padding: 0 3px; }
            QComboBox { background-color: #3c3f41; border: 1px solid #555; padding: 4px; border-radius: 4px; color: #fff; }
            QComboBox QAbstractItemView { background-color: #1e1e1e; color: #fff; selection-background-color: #3498db; }
        """)

    def init_ui(self):
        layout = QVBoxLayout()

        # --- Device row ---
        dev_row = QHBoxLayout()
        self.device_combo = QComboBox()
        self.device_combo.setMinimumWidth(300)
        self.device_combo.setEditable(True)
        self.device_combo.setPlaceholderText("Select or enter device (IP:PORT or serial)")
        self.device_combo.currentTextChanged.connect(lambda _: self.check_ready())
        self.refresh_devices_btn = QPushButton("Refresh Devices")
        self.refresh_devices_btn.clicked.connect(self.start_refresh_devices)
        dev_row.addWidget(QLabel("Device:"))
        dev_row.addWidget(self.device_combo, 1)
        dev_row.addWidget(self.refresh_devices_btn)
        layout.addLayout(dev_row)

        # --- Remote directory selector ---
        dir_row = QHBoxLayout()
        self.dir_combo = QComboBox()
        for alias, path in REMOTE_DIRS.items():
            self.dir_combo.addItem(f"{alias}  ({path})", path)
        saved_dir = self.config.get("last_remote_dir", DEFAULT_REMOTE_DIR)
        idx = self.dir_combo.findText(saved_dir, Qt.MatchFlag.MatchStartsWith)
        if idx >= 0:
            self.dir_combo.setCurrentIndex(idx)
        dir_row.addWidget(QLabel("Remote Dir:"))
        dir_row.addWidget(self.dir_combo, 1)
        layout.addLayout(dir_row)

        # --- Main splitter: local (left) | remote (right) ---
        splitter = QSplitter(Qt.Orientation.Horizontal)

        # -- Left panel: Local files --
        local_panel = QWidget()
        local_layout = QVBoxLayout(local_panel)
        local_layout.setContentsMargins(0, 0, 0, 0)

        local_header = QHBoxLayout()
        local_header.addWidget(QLabel("Local Photos"))
        self.browse_btn = QPushButton("Browse Files")
        self.browse_btn.clicked.connect(self.browse_files)
        self.browse_dir_btn = QPushButton("Browse Folder")
        self.browse_dir_btn.clicked.connect(self.browse_folder)
        self.clear_local_btn = QPushButton("Clear")
        self.clear_local_btn.clicked.connect(self.clear_local_list)
        local_header.addWidget(self.browse_btn)
        local_header.addWidget(self.browse_dir_btn)
        local_header.addWidget(self.clear_local_btn)
        local_layout.addLayout(local_header)

        self.drop_zone = DropZone()
        self.drop_zone.files_dropped.connect(self.add_local_files)
        local_layout.addWidget(self.drop_zone)

        self.local_list = QListWidget()
        self.local_list.setSelectionMode(QAbstractItemView.SelectionMode.ExtendedSelection)
        self.local_list.setIconSize(QSize(80, 80))
        local_layout.addWidget(self.local_list, 1)

        self.local_count_label = QLabel("0 files queued")
        local_layout.addWidget(self.local_count_label)

        self.transfer_btn = QPushButton("Transfer to Frame  >>>")
        self.transfer_btn.setEnabled(False)
        self.transfer_btn.setStyleSheet("height: 40px; font-weight: bold; font-size: 13px; background-color: #2e7d32;")
        self.transfer_btn.clicked.connect(self.start_transfer)
        local_layout.addWidget(self.transfer_btn)

        splitter.addWidget(local_panel)

        # -- Right panel: Remote files --
        remote_panel = QWidget()
        remote_layout = QVBoxLayout(remote_panel)
        remote_layout.setContentsMargins(0, 0, 0, 0)

        remote_header = QHBoxLayout()
        remote_header.addWidget(QLabel("Photos on Frame"))
        self.refresh_remote_btn = QPushButton("Refresh")
        self.refresh_remote_btn.clicked.connect(self.start_list_remote)
        self.fetch_thumbs_btn = QPushButton("Load Thumbnails")
        self.fetch_thumbs_btn.clicked.connect(self.start_fetch_thumbnails)
        self.fetch_thumbs_btn.setEnabled(False)
        remote_header.addWidget(self.refresh_remote_btn)
        remote_header.addWidget(self.fetch_thumbs_btn)
        remote_layout.addLayout(remote_header)

        self.remote_list = QListWidget()
        self.remote_list.setSelectionMode(QAbstractItemView.SelectionMode.ExtendedSelection)
        self.remote_list.setIconSize(QSize(80, 80))
        remote_layout.addWidget(self.remote_list, 1)

        self.remote_count_label = QLabel("0 photos on frame")
        remote_layout.addWidget(self.remote_count_label)

        self.delete_btn = QPushButton("Delete Selected")
        self.delete_btn.setEnabled(False)
        self.delete_btn.setStyleSheet("color: #e74c3c; font-weight: bold;")
        self.delete_btn.clicked.connect(self.start_delete)
        remote_layout.addWidget(self.delete_btn)

        splitter.addWidget(remote_panel)
        splitter.setSizes([450, 450])
        layout.addWidget(splitter, 1)

        # --- Status / Progress / Console ---
        self.status_label = QLabel("Ready")
        self.status_label.setStyleSheet("color: #3498db; font-weight: bold;")
        layout.addWidget(self.status_label)

        self.progress = QProgressBar()
        self.progress.setValue(0)
        layout.addWidget(self.progress)

        self.console = QTextEdit()
        self.console.setReadOnly(True)
        self.console.setMaximumHeight(160)
        self.console.setStyleSheet("background: #000; color: #0f0; font-family: monospace; font-size: 11px;")
        layout.addWidget(self.console)

        container = QWidget()
        container.setLayout(layout)
        self.setCentralWidget(container)

    # --- Logging ---
    def log(self, msg):
        self.console.append(msg)
        sb = self.console.verticalScrollBar()
        sb.setValue(sb.maximum())

    # --- Device helpers ---
    def get_selected_device(self):
        text = self.device_combo.currentText().strip()
        if not text:
            return ""
        # Strip label suffix if present, e.g. "192.168.1.100:5555 (TCP/IP | model)"
        serial = text.split(" (", 1)[0].strip()
        return normalize_device(serial)

    def get_remote_dir(self):
        return self.dir_combo.currentData() or REMOTE_DIRS[DEFAULT_REMOTE_DIR]

    def check_ready(self):
        has_device = bool(self.get_selected_device())
        has_files = bool(self.local_files)
        self.transfer_btn.setEnabled(has_device and has_files)
        self.refresh_remote_btn.setEnabled(has_device)
        selected_remote = self.remote_list.selectedItems()
        self.delete_btn.setEnabled(has_device and bool(selected_remote))
        self.fetch_thumbs_btn.setEnabled(has_device and bool(self.remote_photos))

    # --- Worker lifecycle ---
    def is_busy(self):
        return self.worker is not None and self.worker.isRunning()

    def start_worker(self, task_type, **kwargs):
        if self.is_busy():
            self.log("[System] Busy: wait for current task to finish.")
            return False
        self.progress.setValue(0)
        self.worker = PhotoWorker(task_type, **kwargs)
        self.worker.log_signal.connect(self.log)
        self.worker.status_signal.connect(self.status_label.setText)
        self.worker.progress_signal.connect(self.progress.setValue)
        return True

    # --- Device actions ---
    def start_refresh_devices(self):
        if not self.start_worker("refresh_devices"):
            return
        self.worker.devices_signal.connect(self.populate_devices)
        self.worker.finished_signal.connect(lambda _: self.check_ready())
        self.worker.start()

    def populate_devices(self, devices):
        current = self.device_combo.currentText()
        self.device_combo.clear()
        for d in devices:
            serial = d["serial"]
            parts = []
            if d.get("transport"):
                parts.append(d["transport"])
            if d.get("model"):
                parts.append(d["model"])
            label = f"{serial} ({' | '.join(parts)})" if parts else serial
            self.device_combo.addItem(label)
        # Restore previous selection if still valid
        if current:
            idx = self.device_combo.findText(current, Qt.MatchFlag.MatchStartsWith)
            if idx >= 0:
                self.device_combo.setCurrentIndex(idx)
            else:
                self.device_combo.setEditText(current)
        # Auto-select from config
        if self.device_combo.count() == 0:
            for dev in self.config.get("recent_devices", []):
                self.device_combo.addItem(dev)

    # --- Local file management ---
    def browse_files(self):
        last_dir = self.config.get("last_local_dir", "")
        files, _ = QFileDialog.getOpenFileNames(
            self, "Select Photos", last_dir, IMAGE_GLOB
        )
        if files:
            self.config["last_local_dir"] = os.path.dirname(files[0])
            save_config(self.config)
            self.add_local_files(files)

    def browse_folder(self):
        last_dir = self.config.get("last_local_dir", "")
        folder = QFileDialog.getExistingDirectory(self, "Select Folder", last_dir)
        if folder:
            self.config["last_local_dir"] = folder
            save_config(self.config)
            images = collect_local_images([folder])
            if images:
                self.add_local_files(images)
            else:
                self.log(f"[Warning] No image files found in {folder}")

    def add_local_files(self, file_paths):
        """Add files to the local transfer queue with thumbnail previews."""
        existing = set(self.local_files)
        new_count = 0
        for fp in file_paths:
            if fp not in existing:
                self.local_files.append(fp)
                existing.add(fp)
                new_count += 1

                item = QListWidgetItem()
                basename = os.path.basename(fp)
                size_str = human_size(os.path.getsize(fp))
                item.setText(f"{basename}  ({size_str})")
                item.setToolTip(fp)
                item.setData(Qt.ItemDataRole.UserRole, fp)

                # Generate thumbnail
                pix = make_thumbnail_pixmap(fp, size=80)
                if pix:
                    item.setIcon(QIcon(pix))

                self.local_list.addItem(item)

        self.local_count_label.setText(f"{len(self.local_files)} file(s) queued")
        if new_count > 0:
            self.log(f"[Local] Added {new_count} file(s), total queued: {len(self.local_files)}")
            self.drop_zone.setText(f"{len(self.local_files)} file(s) queued -- drop more or click Browse")
        self.check_ready()

    def clear_local_list(self):
        self.local_files.clear()
        self.local_list.clear()
        self.local_count_label.setText("0 files queued")
        self.drop_zone.setText("Drag & drop photos here\nor use Browse button")
        self.check_ready()

    # --- Transfer ---
    def start_transfer(self):
        device = self.get_selected_device()
        remote_dir = self.get_remote_dir()
        if not device or not self.local_files:
            return
        if not self.start_worker("push", device=device, files=list(self.local_files), remote_dir=remote_dir):
            return
        self.transfer_btn.setEnabled(False)
        self.worker.finished_signal.connect(self.on_transfer_finished)
        self.worker.start()
        self.log(f"[Transfer] Starting push of {len(self.local_files)} file(s) to {remote_dir}")

        # Save device to recents
        dev = self.get_selected_device()
        if dev and dev not in self.config.get("recent_devices", []):
            self.config.setdefault("recent_devices", []).append(dev)
            save_config(self.config)

    def on_transfer_finished(self, ok):
        self.check_ready()
        if ok:
            self.clear_local_list()
            # Auto-refresh remote list
            QTimer.singleShot(300, self.start_list_remote)

    # --- Remote listing ---
    def start_list_remote(self):
        device = self.get_selected_device()
        remote_dir = self.get_remote_dir()
        if not device:
            return
        if not self.start_worker("list_remote", device=device, remote_dir=remote_dir):
            return
        self.worker.remote_photos_signal.connect(self.populate_remote_list)
        self.worker.finished_signal.connect(lambda _: self.check_ready())
        self.worker.start()

    def populate_remote_list(self, photos):
        self.remote_photos = photos
        self.remote_list.clear()
        self.thumb_cache.clear()
        for p in photos:
            item = QListWidgetItem()
            item.setText(f"{p['name']}  ({human_size(p['size'])}  {p['date']})")
            item.setToolTip(p["path"])
            item.setData(Qt.ItemDataRole.UserRole, p["path"])
            # Apply cached thumbnail if we have one
            cached = self.thumb_cache.get(p["path"])
            if cached:
                item.setIcon(QIcon(cached))
            self.remote_list.addItem(item)
        self.remote_count_label.setText(f"{len(photos)} photo(s) on frame")
        self.remote_list.itemSelectionChanged.connect(self.check_ready)
        self.check_ready()

    # --- Thumbnails ---
    def start_fetch_thumbnails(self):
        device = self.get_selected_device()
        if not device or not self.remote_photos:
            return
        if not self.start_worker("fetch_thumbnails", device=device, photos=list(self.remote_photos)):
            return
        self.worker.thumbnail_ready_signal.connect(self.on_thumbnail_ready)
        self.worker.finished_signal.connect(lambda _: self.check_ready())
        self.worker.start()
        self.log(f"[Thumbnails] Fetching previews for {len(self.remote_photos)} photo(s)...")

    def on_thumbnail_ready(self, remote_path, pixmap):
        """Slot called when a single remote thumbnail has been pulled and rendered."""
        self.thumb_cache[remote_path] = pixmap
        # Find the matching item in the list and set its icon
        for i in range(self.remote_list.count()):
            item = self.remote_list.item(i)
            if item.data(Qt.ItemDataRole.UserRole) == remote_path:
                item.setIcon(QIcon(pixmap))
                break

    # --- Delete ---
    def start_delete(self):
        selected = self.remote_list.selectedItems()
        if not selected:
            return
        device = self.get_selected_device()
        if not device:
            return

        names = [item.text().split("  (")[0] for item in selected]
        reply = QMessageBox.question(
            self,
            "Confirm Delete",
            f"Delete {len(selected)} photo(s) from frame?\n\n" + "\n".join(names[:10])
            + ("\n..." if len(names) > 10 else ""),
            QMessageBox.StandardButton.Yes | QMessageBox.StandardButton.No,
            QMessageBox.StandardButton.No,
        )
        if reply != QMessageBox.StandardButton.Yes:
            return

        remote_paths = [item.data(Qt.ItemDataRole.UserRole) for item in selected]
        if not self.start_worker("delete", device=device, remote_paths=remote_paths):
            return
        self.delete_btn.setEnabled(False)
        self.worker.finished_signal.connect(self.on_delete_finished)
        self.worker.start()

    def on_delete_finished(self, ok):
        self.check_ready()
        # Refresh remote list
        QTimer.singleShot(300, self.start_list_remote)

    # --- Window lifecycle ---
    def closeEvent(self, event):
        if self.worker and self.worker.isRunning():
            self.log("[System] Waiting for active task to stop...")
            self.worker.requestInterruption()
            self.worker.wait(3000)
            if self.worker.isRunning():
                self.worker.terminate()
                self.worker.wait(1000)
        super().closeEvent(event)


# --- MAIN ENTRY ---
if __name__ == "__main__":
    if "QApplication" not in dir():
        try:
            from PySide6.QtWidgets import QApplication
        except ImportError:
            print("PySide6 is required for GUI mode. Run CLI commands or install PySide6.")
            sys.exit(1)
    app = QApplication(sys.argv)
    window = PhotoManagerGui()
    window.show()
    sys.exit(app.exec())
