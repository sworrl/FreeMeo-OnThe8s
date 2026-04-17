#!/usr/bin/env python3
"""
Frameo Digital Photo Frame Jailbreak Tool
=========================================
Patches Rockchip RK3126-based Frameo frames to enable:
  - Persistent ADB access (USB + WiFi on port 5555)
  - Root shell via su
  - Custom launcher installation
  - Full firmware backup and restore

Target: ZN-DP1002 (SSA/Frameo), Android 6.0.1, Rockchip RK3126

Usage:
  python3 frameo_jailbreak.py                    # Interactive jailbreak
  python3 frameo_jailbreak.py --backup-only      # Backup firmware only
  python3 frameo_jailbreak.py --restore BACKUP   # Restore from backup dir
  python3 frameo_jailbreak.py --device IP:PORT   # Specify ADB target
"""

import argparse
import gzip
import io
import os
import platform
import re
import shutil
import struct
import subprocess
import sys
import tempfile
import time

# ---------------------------------------------------------------------------
# CONSTANTS
# ---------------------------------------------------------------------------

ANDROID_BOOT_MAGIC = b"ANDROID!"
BOOT_HEADER_SIZE = 1648  # Standard Android boot image header
DEFAULT_PAGE_SIZE = 16384  # RK3126 uses 16384-byte pages
DEFAULT_ADB_PORT = 5555

# RK3126 partition layout (offsets in sectors, 512 bytes each)
# These are typical for ZN-DP1002; the parameter partition is authoritative.
RK_PARTITIONS = {
    "parameter":  {"offset": 0x0000,  "name": "parameter"},
    "uboot":      {"offset": 0x2000,  "name": "uboot"},
    "misc":       {"offset": 0x4000,  "name": "misc"},
    "resource":   {"offset": 0x6000,  "name": "resource"},
    "kernel":     {"offset": 0xE000,  "name": "kernel"},
    "boot":       {"offset": 0x10000, "name": "boot"},
    "recovery":   {"offset": 0x18000, "name": "recovery"},
    "system":     {"offset": 0x28000, "name": "system"},
}

# Properties to patch in the boot ramdisk default.prop
RAMDISK_PROPS = {
    "ro.secure":               "0",
    "ro.debuggable":           "1",
    "ro.adb.secure":           "0",
    "persist.sys.usb.config":  "adb",
}

# Properties to patch/add in system build.prop
SYSTEM_PROPS = {
    "ro.secure":              "0",
    "ro.debuggable":          "1",
    "ro.adb.secure":          "0",
    "ro.build.type":          "userdebug",
    "persist.sys.usb.config": "adb",
    "service.adb.tcp.port":   "5555",
}

# ADB WiFi init.rc snippet to inject
ADB_WIFI_INIT_SNIPPET = """
# --- frameo_jailbreak: ADB over WiFi ---
on property:sys.boot_completed=1
    setprop service.adb.tcp.port 5555
    stop adbd
    start adbd
"""

# Frameo device identifiers for auto-detection
FRAMEO_IDENTIFIERS = ["rk312x", "rk30board", "ZN-DP", "frameo", "SSA"]

# ---------------------------------------------------------------------------
# TERMINAL COLORS AND PROGRESS
# ---------------------------------------------------------------------------

class Colors:
    """ANSI color codes for terminal output."""
    RESET  = "\033[0m"
    BOLD   = "\033[1m"
    RED    = "\033[91m"
    GREEN  = "\033[92m"
    YELLOW = "\033[93m"
    BLUE   = "\033[94m"
    CYAN   = "\033[96m"
    DIM    = "\033[2m"

    @staticmethod
    def disable():
        for attr in ("RESET", "BOLD", "RED", "GREEN", "YELLOW", "BLUE", "CYAN", "DIM"):
            setattr(Colors, attr, "")


def _supports_color():
    """Check if the terminal supports ANSI colors."""
    if os.environ.get("NO_COLOR"):
        return False
    if sys.platform == "win32":
        return os.environ.get("ANSICON") or "WT_SESSION" in os.environ
    return hasattr(sys.stdout, "isatty") and sys.stdout.isatty()


if not _supports_color():
    Colors.disable()


def log_info(msg):
    print(f"{Colors.BLUE}[*]{Colors.RESET} {msg}")


def log_ok(msg):
    print(f"{Colors.GREEN}[+]{Colors.RESET} {msg}")


def log_warn(msg):
    print(f"{Colors.YELLOW}[!]{Colors.RESET} {msg}")


def log_err(msg):
    print(f"{Colors.RED}[-]{Colors.RESET} {msg}")


def log_step(msg):
    print(f"\n{Colors.BOLD}{Colors.CYAN}==> {msg}{Colors.RESET}")


def progress_bar(current, total, prefix="", width=40):
    """Draw a simple progress bar on the current terminal line."""
    if total <= 0:
        return
    pct = min(current / total, 1.0)
    filled = int(width * pct)
    bar = "#" * filled + "-" * (width - filled)
    sys.stdout.write(f"\r  {prefix} [{bar}] {pct*100:5.1f}%")
    if current >= total:
        sys.stdout.write("\n")
    sys.stdout.flush()


# ---------------------------------------------------------------------------
# TOOL DISCOVERY
# ---------------------------------------------------------------------------

def find_tool(name):
    """Locate an executable by name, checking common paths."""
    path = shutil.which(name)
    if path:
        return path

    extra_paths = [
        "/usr/bin", "/usr/local/bin", "/usr/sbin",
        os.path.expanduser("~/bin"),
        os.path.expanduser("~/Android/Sdk/platform-tools"),
    ]
    for d in extra_paths:
        candidate = os.path.join(d, name)
        if os.path.isfile(candidate) and os.access(candidate, os.X_OK):
            return candidate
    return None


def require_tool(name, install_hint=None):
    """Find a tool or exit with an error message."""
    path = find_tool(name)
    if not path:
        hint = f" -- install with: {install_hint}" if install_hint else ""
        log_err(f"Required tool '{name}' not found{hint}")
        sys.exit(1)
    return path


# Resolve tool paths at import time
ADB = find_tool("adb") or "adb"
RKDEVELOPTOOL = find_tool("rkdeveloptool")
CPIO = find_tool("cpio") or "cpio"


# ---------------------------------------------------------------------------
# COMMAND EXECUTION
# ---------------------------------------------------------------------------

def run(cmd, timeout=120, capture=True, check=False):
    """Run a command, return (returncode, stdout_str).

    Follows the same streaming pattern as adb_manager.py's run_command_stream
    but simplified for non-interactive use.
    """
    try:
        result = subprocess.run(
            cmd,
            stdout=subprocess.PIPE if capture else None,
            stderr=subprocess.STDOUT if capture else None,
            timeout=timeout,
            text=True,
        )
        output = (result.stdout or "").strip() if capture else ""
        if check and result.returncode != 0:
            log_err(f"Command failed (rc={result.returncode}): {' '.join(str(c) for c in cmd)}")
            if output:
                for line in output.splitlines()[:10]:
                    log_err(f"  {line}")
        return result.returncode, output
    except FileNotFoundError:
        log_err(f"Executable not found: {cmd[0]}")
        return -1, "NOT_FOUND"
    except subprocess.TimeoutExpired:
        log_err(f"Command timed out after {timeout}s: {' '.join(str(c) for c in cmd)}")
        return -1, "TIMEOUT"
    except Exception as e:
        log_err(f"Command error: {e}")
        return -1, str(e)


def run_adb(args, device=None, timeout=60, check=False):
    """Run an ADB command, optionally targeting a specific device."""
    cmd = [ADB]
    if device:
        cmd += ["-s", device]
    cmd += args
    return run(cmd, timeout=timeout, check=check)


def run_adb_shell(cmd_str, device=None, timeout=60, root=False):
    """Run a shell command on the device via ADB."""
    if root:
        return run_adb(["shell", "su", "-c", cmd_str], device=device, timeout=timeout)
    return run_adb(["shell", cmd_str], device=device, timeout=timeout)


# ---------------------------------------------------------------------------
# DEVICE DETECTION
# ---------------------------------------------------------------------------

def list_adb_devices():
    """Return list of attached ADB devices as dicts."""
    rc, output = run_adb(["devices", "-l"])
    if rc != 0:
        return []

    devices = []
    for line in output.splitlines():
        line = line.strip()
        if not line or line.startswith("List of devices"):
            continue
        parts = line.split()
        if len(parts) < 2:
            continue

        serial = parts[0]
        state = parts[1]
        model = ""
        for part in parts[2:]:
            if part.startswith("model:"):
                model = part.split(":", 1)[1]

        devices.append({
            "serial": serial,
            "state": state,
            "model": model,
            "raw": line,
        })
    return devices


def is_frameo_device(device_serial):
    """Check if a connected device looks like a Frameo frame."""
    for prop in ["ro.product.model", "ro.product.device", "ro.product.board",
                 "ro.build.display.id", "ro.product.manufacturer"]:
        rc, value = run_adb(["shell", "getprop", prop], device=device_serial, timeout=10)
        if rc == 0 and value:
            for ident in FRAMEO_IDENTIFIERS:
                if ident.lower() in value.lower():
                    return True
    return False


def detect_frameo():
    """Auto-detect a connected Frameo device. Returns serial or None."""
    devices = list_adb_devices()
    if not devices:
        return None

    # Filter to online devices
    online = [d for d in devices if d["state"] == "device"]
    if not online:
        log_warn("Devices found but none are online:")
        for d in devices:
            log_warn(f"  {d['serial']} ({d['state']})")
        return None

    # Check each for Frameo identifiers
    for d in online:
        if is_frameo_device(d["serial"]):
            return d["serial"]

    # If only one device, use it with a warning
    if len(online) == 1:
        log_warn(f"Device {online[0]['serial']} does not look like a Frameo, but it is the only device.")
        return online[0]["serial"]

    # Multiple non-Frameo devices: list them and bail
    log_err("Multiple devices found, none identified as Frameo:")
    for d in online:
        log_err(f"  {d['serial']} model={d['model']}")
    log_err("Use --device SERIAL to specify which one.")
    return None


def wait_for_device(device, timeout=60):
    """Wait for a device to come online after reboot."""
    log_info(f"Waiting for device {device} (up to {timeout}s)...")
    deadline = time.time() + timeout
    while time.time() < deadline:
        rc, _ = run_adb(["get-state"], device=device, timeout=5)
        if rc == 0:
            # Give it a moment to finish booting
            time.sleep(2)
            rc2, state = run_adb(["get-state"], device=device, timeout=5)
            if rc2 == 0 and state.strip() == "device":
                log_ok("Device is online.")
                return True
        time.sleep(3)
    log_err("Timed out waiting for device.")
    return False


# ---------------------------------------------------------------------------
# ANDROID BOOT IMAGE HANDLING
#
# The RK3126 boot.img uses the standard Android boot image format:
#   - 8-byte magic "ANDROID!"
#   - Header with kernel size, ramdisk size, second stage size, page size, etc.
#   - Kernel data (page-aligned)
#   - Ramdisk data (page-aligned, gzip'd CPIO archive)
#   - Second stage data (page-aligned, optional)
#
# We parse, extract, modify the ramdisk, and rebuild with correct alignment.
# ---------------------------------------------------------------------------

class BootImage:
    """Parse, modify, and rebuild Android boot images."""

    def __init__(self):
        self.raw = b""
        self.magic = ANDROID_BOOT_MAGIC
        self.kernel_size = 0
        self.kernel_addr = 0
        self.ramdisk_size = 0
        self.ramdisk_addr = 0
        self.second_size = 0
        self.second_addr = 0
        self.tags_addr = 0
        self.page_size = DEFAULT_PAGE_SIZE
        self.dt_size = 0
        self.os_version = 0
        self.name = b""
        self.cmdline = b""
        self.id_hash = b""
        self.extra_cmdline = b""

        self.kernel_data = b""
        self.ramdisk_data = b""  # The gzip'd cpio
        self.second_data = b""

    @staticmethod
    def _page_align(size, page_size):
        """Round up to the next page boundary."""
        if size == 0:
            return 0
        return ((size + page_size - 1) // page_size) * page_size

    def parse(self, data):
        """Parse a raw boot image from bytes."""
        self.raw = data

        if data[:8] != ANDROID_BOOT_MAGIC:
            raise ValueError(f"Not an Android boot image (magic: {data[:8]!r})")

        # Unpack the header (little-endian)
        # Offset  Size  Field
        # 0       8     magic
        # 8       4     kernel_size
        # 12      4     kernel_addr
        # 16      4     ramdisk_size
        # 20      4     ramdisk_addr
        # 24      4     second_size
        # 28      4     second_addr
        # 32      4     tags_addr
        # 36      4     page_size
        # 40      4     dt_size (or header_version in newer formats)
        # 44      4     os_version
        # 48      16    name
        # 64      512   cmdline
        # 576     32    id (sha hash)
        # 608     1024  extra_cmdline
        header_fmt = "<8s 10I 16s 512s 32s 1024s"
        header_size = struct.calcsize(header_fmt)

        fields = struct.unpack_from(header_fmt, data, 0)
        (self.magic,
         self.kernel_size, self.kernel_addr,
         self.ramdisk_size, self.ramdisk_addr,
         self.second_size, self.second_addr,
         self.tags_addr, self.page_size,
         self.dt_size, self.os_version,
         self.name, self.cmdline,
         self.id_hash, self.extra_cmdline) = fields

        ps = self.page_size
        if ps == 0 or (ps & (ps - 1)) != 0:
            log_warn(f"Unusual page size {ps}, defaulting to {DEFAULT_PAGE_SIZE}")
            ps = DEFAULT_PAGE_SIZE
            self.page_size = ps

        # Extract data sections
        kernel_offset = ps  # First page is the header
        kernel_pages = self._page_align(self.kernel_size, ps)
        self.kernel_data = data[kernel_offset:kernel_offset + self.kernel_size]

        ramdisk_offset = kernel_offset + kernel_pages
        ramdisk_pages = self._page_align(self.ramdisk_size, ps)
        self.ramdisk_data = data[ramdisk_offset:ramdisk_offset + self.ramdisk_size]

        second_offset = ramdisk_offset + ramdisk_pages
        if self.second_size > 0:
            self.second_data = data[second_offset:second_offset + self.second_size]

        log_ok(f"Boot image parsed: kernel={self.kernel_size} ramdisk={self.ramdisk_size} "
               f"second={self.second_size} page_size={ps}")

    def extract_ramdisk(self, output_dir):
        """Extract the gzip'd CPIO ramdisk to a directory."""
        os.makedirs(output_dir, exist_ok=True)

        # Decompress gzip
        try:
            raw_cpio = gzip.decompress(self.ramdisk_data)
        except Exception as e:
            raise RuntimeError(f"Failed to decompress ramdisk: {e}")

        # Extract CPIO archive
        cpio_path = os.path.join(output_dir, "__ramdisk.cpio")
        with open(cpio_path, "wb") as f:
            f.write(raw_cpio)

        # Use cpio to extract
        result = subprocess.run(
            [CPIO, "-idmu", "--no-absolute-filenames"],
            input=raw_cpio,
            cwd=output_dir,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
        )
        if result.returncode != 0:
            stderr = result.stderr.decode("utf-8", errors="replace")
            # cpio often returns warnings on permissions; only fail on real errors
            if "error" in stderr.lower():
                raise RuntimeError(f"cpio extraction failed: {stderr}")

        # Clean up the temp cpio file
        if os.path.exists(cpio_path):
            os.remove(cpio_path)

        log_ok(f"Ramdisk extracted to {output_dir} ({len(os.listdir(output_dir))} entries)")

    def repack_ramdisk(self, ramdisk_dir):
        """Repack a directory into a gzip'd CPIO archive and update self.ramdisk_data."""
        # Build file list relative to ramdisk root
        file_list = []
        for dirpath, dirnames, filenames in os.walk(ramdisk_dir):
            rel = os.path.relpath(dirpath, ramdisk_dir)
            if rel != ".":
                file_list.append(rel)
            for fn in sorted(filenames):
                file_list.append(os.path.join(rel, fn) if rel != "." else fn)

        # Sort for deterministic output
        file_list.sort()

        # Create cpio archive using newc format
        list_input = "\n".join(file_list) + "\n"
        result = subprocess.run(
            [CPIO, "-o", "-H", "newc", "--owner=0:0"],
            input=list_input.encode("utf-8"),
            cwd=ramdisk_dir,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
        )
        if result.returncode != 0:
            stderr = result.stderr.decode("utf-8", errors="replace")
            # Ignore non-fatal warnings
            if "error" in stderr.lower():
                raise RuntimeError(f"cpio repack failed: {stderr}")

        raw_cpio = result.stdout

        # Gzip compress
        buf = io.BytesIO()
        with gzip.GzipFile(fileobj=buf, mode="wb", compresslevel=9, mtime=0) as gz:
            gz.write(raw_cpio)
        self.ramdisk_data = buf.getvalue()
        self.ramdisk_size = len(self.ramdisk_data)

        log_ok(f"Ramdisk repacked: {len(raw_cpio)} bytes CPIO -> {self.ramdisk_size} bytes gzip")

    def rebuild(self):
        """Rebuild the complete boot image from current data."""
        ps = self.page_size

        # Update sizes
        self.kernel_size = len(self.kernel_data)
        self.ramdisk_size = len(self.ramdisk_data)
        self.second_size = len(self.second_data)

        # Pack header
        header_fmt = "<8s 10I 16s 512s 32s 1024s"
        header = struct.pack(
            header_fmt,
            self.magic,
            self.kernel_size, self.kernel_addr,
            self.ramdisk_size, self.ramdisk_addr,
            self.second_size, self.second_addr,
            self.tags_addr, self.page_size,
            self.dt_size, self.os_version,
            self.name, self.cmdline,
            self.id_hash, self.extra_cmdline,
        )

        # Pad header to page size
        header_padded = header.ljust(ps, b"\x00")

        # Pad each section to page boundary
        kernel_padded = self.kernel_data.ljust(self._page_align(self.kernel_size, ps), b"\x00")
        ramdisk_padded = self.ramdisk_data.ljust(self._page_align(self.ramdisk_size, ps), b"\x00")

        result = header_padded + kernel_padded + ramdisk_padded

        if self.second_size > 0:
            second_padded = self.second_data.ljust(self._page_align(self.second_size, ps), b"\x00")
            result += second_padded

        log_ok(f"Boot image rebuilt: {len(result)} bytes "
               f"(kernel={self.kernel_size}, ramdisk={self.ramdisk_size}, second={self.second_size})")
        return result

    @classmethod
    def from_file(cls, path):
        """Load a boot image from a file."""
        with open(path, "rb") as f:
            data = f.read()
        img = cls()
        img.parse(data)
        return img

    def save(self, path):
        """Rebuild and save the boot image to a file."""
        data = self.rebuild()
        with open(path, "wb") as f:
            f.write(data)
        log_ok(f"Boot image saved to {path} ({len(data)} bytes)")


# ---------------------------------------------------------------------------
# RAMDISK PATCHING
# ---------------------------------------------------------------------------

def patch_prop_file(filepath, props):
    """Patch or add properties in a .prop file (default.prop, build.prop).

    Handles the key=value format. Updates existing keys, appends missing ones.
    """
    if not os.path.exists(filepath):
        log_warn(f"Property file not found, creating: {filepath}")
        lines = []
    else:
        with open(filepath, "r") as f:
            lines = f.readlines()

    remaining = dict(props)
    new_lines = []

    for line in lines:
        stripped = line.strip()
        # Skip empty and comment lines
        if not stripped or stripped.startswith("#"):
            new_lines.append(line)
            continue

        # Check if this line sets one of our target properties
        matched = False
        for key, value in list(remaining.items()):
            if stripped.startswith(key + "=") or stripped.startswith(key + " ="):
                new_lines.append(f"{key}={value}\n")
                del remaining[key]
                matched = True
                log_info(f"  Patched: {key}={value}")
                break

        if not matched:
            new_lines.append(line)

    # Append any properties that were not already in the file
    if remaining:
        new_lines.append("\n# --- frameo_jailbreak additions ---\n")
        for key, value in remaining.items():
            new_lines.append(f"{key}={value}\n")
            log_info(f"  Added: {key}={value}")

    with open(filepath, "w") as f:
        f.writelines(new_lines)


def patch_init_rc(filepath, snippet):
    """Append a snippet to init.rc if it is not already present."""
    marker = "frameo_jailbreak"

    with open(filepath, "r") as f:
        content = f.read()

    if marker in content:
        log_info("  init.rc already patched, skipping.")
        return

    with open(filepath, "a") as f:
        f.write(snippet)
    log_info("  Appended ADB WiFi snippet to init.rc")


def inject_adb_keys(ramdisk_dir, pubkey_path=None):
    """Inject ADB public key(s) into the ramdisk's /adb_keys file.

    If pubkey_path is None, reads from ~/.android/adbkey.pub.
    """
    if pubkey_path is None:
        pubkey_path = os.path.expanduser("~/.android/adbkey.pub")

    if not os.path.exists(pubkey_path):
        log_warn(f"ADB public key not found at {pubkey_path}")
        log_warn("Generate one with: adb keygen ~/.android/adbkey")
        return False

    with open(pubkey_path, "r") as f:
        pubkey = f.read().strip()

    if not pubkey:
        log_warn("ADB public key file is empty.")
        return False

    adb_keys_path = os.path.join(ramdisk_dir, "adb_keys")

    # Read existing keys (if any) and avoid duplicates
    existing = ""
    if os.path.exists(adb_keys_path):
        with open(adb_keys_path, "r") as f:
            existing = f.read()

    if pubkey in existing:
        log_info("  ADB key already present in ramdisk.")
        return True

    with open(adb_keys_path, "a") as f:
        if existing and not existing.endswith("\n"):
            f.write("\n")
        f.write(pubkey + "\n")

    log_ok(f"  Injected ADB key into ramdisk /adb_keys")
    return True


def ensure_adbd_starts(ramdisk_dir):
    """Make sure adbd is set to start on boot in the init scripts.

    Patches init.rc to ensure the adbd service is not disabled and
    starts regardless of ro.kernel.qemu.
    """
    init_rc = os.path.join(ramdisk_dir, "init.rc")
    if not os.path.exists(init_rc):
        log_warn("init.rc not found in ramdisk, cannot ensure adbd starts.")
        return

    with open(init_rc, "r") as f:
        content = f.read()

    # Add a trigger to start adbd when debuggable (should already exist, but be safe)
    if "on property:ro.debuggable=1" in content and "start adbd" not in content.split("on property:ro.debuggable=1")[1].split("\n    \n")[0]:
        # The stock init.rc starts console on debuggable=1 but not always adbd
        marker = "on property:ro.debuggable=1\n    start console"
        replacement = "on property:ro.debuggable=1\n    start console\n    start adbd"
        if marker in content and "start adbd" not in content.split("on property:ro.debuggable=1")[1][:200]:
            content = content.replace(marker, replacement)
            with open(init_rc, "w") as f:
                f.write(content)
            log_info("  Ensured adbd starts on ro.debuggable=1")


# ---------------------------------------------------------------------------
# FIRMWARE BACKUP
# ---------------------------------------------------------------------------

def backup_via_adb(device, output_dir):
    """Back up critical partitions from a running device via ADB.

    Reads partition data using dd over ADB shell with root.
    """
    os.makedirs(output_dir, exist_ok=True)

    # Determine partition block device base path
    rc, ls_out = run_adb_shell("ls /dev/block/platform/*/by-name/ 2>/dev/null || "
                               "ls /dev/block/by-name/ 2>/dev/null",
                               device=device, root=True)

    by_name_base = None
    if rc == 0 and ls_out:
        # Find the by-name directory
        for candidate in ["/dev/block/platform/1021c000.rksdmmc/by-name",
                          "/dev/block/platform/emmc/by-name",
                          "/dev/block/by-name"]:
            rc2, _ = run_adb_shell(f"test -d {candidate} && echo OK", device=device, root=True)
            if rc2 == 0 and "OK" in _:
                by_name_base = candidate
                break

    if not by_name_base:
        log_warn("Could not find by-name partition directory, trying /dev/block/by-name")
        by_name_base = "/dev/block/by-name"

    partitions_to_backup = ["boot", "recovery", "system", "kernel", "resource",
                            "uboot", "parameter", "misc", "userdata"]

    for part_name in partitions_to_backup:
        part_dev = f"{by_name_base}/{part_name}"
        output_file = os.path.join(output_dir, f"{part_name}.img")

        if os.path.exists(output_file):
            log_info(f"  {part_name}: already backed up, skipping.")
            continue

        log_info(f"  Backing up {part_name}...")
        rc, _ = run_adb_shell(f"test -e {part_dev} && echo OK", device=device, root=True)
        if rc != 0 or "OK" not in _:
            log_warn(f"  {part_name}: partition device not found, skipping.")
            continue

        # Get partition size
        rc, size_str = run_adb_shell(
            f"blockdev --getsize64 {part_dev} 2>/dev/null || "
            f"cat /sys/class/block/$(basename $(readlink {part_dev}))/size 2>/dev/null",
            device=device, root=True
        )
        if rc == 0 and size_str.strip().isdigit():
            size_mb = int(size_str.strip()) / (1024 * 1024)
            log_info(f"    Size: {size_mb:.1f} MB")

        # Use dd to read and adb pull to transfer
        tmp_path = f"/data/local/tmp/{part_name}.img"
        rc, _ = run_adb_shell(f"dd if={part_dev} of={tmp_path} bs=4096", device=device,
                              root=True, timeout=300)
        if rc != 0:
            log_warn(f"  {part_name}: dd failed, trying direct pull...")
            # Try direct pull as fallback
            rc2, _ = run_adb(["pull", part_dev, output_file], device=device, timeout=300)
            if rc2 != 0:
                log_err(f"  {part_name}: backup failed.")
                continue
        else:
            rc, _ = run_adb(["pull", tmp_path, output_file], device=device, timeout=300)
            run_adb_shell(f"rm -f {tmp_path}", device=device, root=True)
            if rc != 0:
                log_err(f"  {part_name}: pull failed.")
                continue

        if os.path.exists(output_file):
            size_kb = os.path.getsize(output_file) / 1024
            log_ok(f"  {part_name}: backed up ({size_kb:.0f} KB)")
        else:
            log_err(f"  {part_name}: output file not found after pull.")

    # Also grab build.prop and other useful files
    extras = [
        ("/system/build.prop", "build.prop"),
        ("/default.prop", "default.prop"),
    ]
    for remote, local in extras:
        out = os.path.join(output_dir, local)
        if not os.path.exists(out):
            rc, _ = run_adb(["pull", remote, out], device=device, timeout=30)
            if rc == 0:
                log_ok(f"  Pulled {remote}")

    log_ok(f"Backup complete: {output_dir}")


def backup_via_rkdeveloptool(output_dir):
    """Back up firmware using rkdeveloptool in Mask ROM mode.

    Requires the device to be in Mask ROM mode (hold the button on the back
    of the PCB while plugging in USB power).
    """
    if not RKDEVELOPTOOL:
        log_err("rkdeveloptool not found. Install it to use Mask ROM mode.")
        return False

    os.makedirs(output_dir, exist_ok=True)

    # Check if device is in Mask ROM mode
    rc, output = run([RKDEVELOPTOOL, "ld"], timeout=10)
    if rc != 0 or "Maskrom" not in output:
        log_err("No device in Mask ROM mode detected.")
        log_info("To enter Mask ROM mode:")
        log_info("  1. Unplug the frame from power")
        log_info("  2. Open the back panel")
        log_info("  3. Find the small button near the SoC")
        log_info("  4. Hold the button while plugging in USB-C to your computer")
        log_info("  5. Release the button after 3 seconds")
        return False

    log_ok("Device in Mask ROM mode detected.")

    # Read partitions by offset
    partitions = [
        ("parameter", 0x0000, 0x2000),
        ("uboot",     0x2000, 0x2000),
        ("boot",      0x10000, 0x8000),
        ("recovery",  0x18000, 0x10000),
        ("system",    0x28000, 0x200000),
    ]

    for name, offset, size in partitions:
        output_file = os.path.join(output_dir, f"{name}.img")
        if os.path.exists(output_file):
            log_info(f"  {name}: already exists, skipping.")
            continue

        log_info(f"  Reading {name} (offset=0x{offset:X}, sectors=0x{size:X})...")
        rc, _ = run([RKDEVELOPTOOL, "rl", hex(offset), hex(size), output_file], timeout=600)
        if rc != 0:
            log_err(f"  Failed to read {name}.")
        else:
            log_ok(f"  {name}: saved to {output_file}")

    return True


# ---------------------------------------------------------------------------
# SYSTEM IMAGE PATCHING
# ---------------------------------------------------------------------------

def patch_system_via_adb(device, launcher_apk=None, adb_pubkey=None):
    """Patch the running system partition via ADB with root.

    This modifies the live filesystem -- it remounts /system as read-write,
    patches build.prop, installs APKs, and pre-authorizes ADB keys.
    """
    log_step("Patching system partition via ADB")

    # Remount system as read-write
    log_info("Remounting /system as read-write...")
    run_adb_shell("mount -o rw,remount /system", device=device, root=True)
    rc, mount_out = run_adb_shell("mount | grep system", device=device, root=True)
    if "rw" not in mount_out:
        log_err("Failed to remount /system as read-write.")
        log_info("Trying alternative method...")
        run_adb(["remount"], device=device)
        rc, mount_out = run_adb_shell("mount | grep system", device=device, root=True)
        if "rw" not in mount_out:
            log_err("Cannot remount /system. Aborting system patch.")
            return False

    log_ok("System remounted as read-write.")

    # Patch build.prop
    log_info("Patching /system/build.prop...")
    rc, build_prop = run_adb_shell("cat /system/build.prop", device=device, root=True)
    if rc != 0:
        log_err("Failed to read build.prop.")
        return False

    modified = False
    lines = build_prop.splitlines()
    new_lines = []
    remaining = dict(SYSTEM_PROPS)

    for line in lines:
        stripped = line.strip()
        matched = False
        for key, value in list(remaining.items()):
            if stripped.startswith(key + "="):
                old_val = stripped.split("=", 1)[1]
                if old_val != value:
                    new_lines.append(f"{key}={value}")
                    log_info(f"  {key}: {old_val} -> {value}")
                    modified = True
                else:
                    new_lines.append(line)
                del remaining[key]
                matched = True
                break
        if not matched:
            new_lines.append(line)

    if remaining:
        new_lines.append("\n# --- frameo_jailbreak ---")
        for key, value in remaining.items():
            new_lines.append(f"{key}={value}")
            log_info(f"  Added: {key}={value}")
            modified = True

    if modified:
        # Write patched build.prop
        patched_content = "\n".join(new_lines) + "\n"
        tmp = "/data/local/tmp/build.prop.patched"
        # Write via echo commands to avoid encoding issues
        run_adb_shell(f"rm -f {tmp}", device=device, root=True)

        # Push from local temp file
        with tempfile.NamedTemporaryFile(mode="w", suffix=".prop", delete=False) as f:
            f.write(patched_content)
            local_tmp = f.name

        try:
            run_adb(["push", local_tmp, tmp], device=device)
            run_adb_shell(f"cp {tmp} /system/build.prop", device=device, root=True)
            run_adb_shell(f"chmod 644 /system/build.prop", device=device, root=True)
            run_adb_shell(f"chown root:root /system/build.prop", device=device, root=True)
            run_adb_shell(f"rm -f {tmp}", device=device, root=True)
            log_ok("build.prop patched.")
        finally:
            os.unlink(local_tmp)
    else:
        log_info("build.prop already has correct values.")

    # Install launcher APK if provided
    if launcher_apk and os.path.exists(launcher_apk):
        log_info(f"Installing launcher APK: {launcher_apk}")
        # Install as system app for persistence
        apk_name = os.path.basename(launcher_apk)
        system_app_dir = f"/system/app/{apk_name.replace('.apk', '')}"
        run_adb_shell(f"mkdir -p {system_app_dir}", device=device, root=True)
        run_adb(["push", launcher_apk, f"/data/local/tmp/{apk_name}"], device=device)
        run_adb_shell(f"cp /data/local/tmp/{apk_name} {system_app_dir}/{apk_name}",
                      device=device, root=True)
        run_adb_shell(f"chmod 644 {system_app_dir}/{apk_name}", device=device, root=True)
        run_adb_shell(f"rm -f /data/local/tmp/{apk_name}", device=device, root=True)
        log_ok(f"Launcher installed as system app: {system_app_dir}")

    # Pre-authorize ADB keys
    adb_key_file = adb_pubkey or os.path.expanduser("~/.android/adbkey.pub")
    if os.path.exists(adb_key_file):
        log_info("Pre-authorizing ADB key on device...")
        with open(adb_key_file, "r") as f:
            pubkey = f.read().strip()

        # Check if already authorized
        rc, existing = run_adb_shell("cat /data/misc/adb/adb_keys 2>/dev/null", device=device, root=True)
        if pubkey not in (existing or ""):
            run_adb_shell("mkdir -p /data/misc/adb", device=device, root=True)
            # Append key
            escaped = pubkey.replace("'", "'\\''")
            run_adb_shell(f"echo '{escaped}' >> /data/misc/adb/adb_keys", device=device, root=True)
            run_adb_shell("chmod 640 /data/misc/adb/adb_keys", device=device, root=True)
            run_adb_shell("chown system:shell /data/misc/adb/adb_keys", device=device, root=True)
            log_ok("ADB key pre-authorized.")
        else:
            log_info("ADB key already authorized.")

    # Enable ADB over WiFi persistently
    log_info("Enabling ADB over WiFi (port 5555)...")
    run_adb_shell("setprop service.adb.tcp.port 5555", device=device, root=True)
    run_adb_shell("stop adbd && start adbd", device=device, root=True)

    # Remount system as read-only
    run_adb_shell("mount -o ro,remount /system", device=device, root=True)
    log_ok("System partition patched successfully.")
    return True


# ---------------------------------------------------------------------------
# FLASH OPERATIONS
# ---------------------------------------------------------------------------

def flash_boot_via_adb(device, boot_img_path):
    """Flash a boot image to the device via ADB with root dd."""
    log_step("Flashing boot image via ADB")

    # Find the boot partition device
    rc, boot_dev = run_adb_shell(
        "readlink -f /dev/block/platform/1021c000.rksdmmc/by-name/boot 2>/dev/null || "
        "readlink -f /dev/block/by-name/boot 2>/dev/null",
        device=device, root=True
    )
    if rc != 0 or not boot_dev.strip():
        log_err("Cannot locate boot partition device.")
        return False

    boot_dev = boot_dev.strip()
    log_info(f"Boot partition device: {boot_dev}")

    # Push the boot image
    tmp_path = "/data/local/tmp/boot_patched.img"
    log_info("Pushing patched boot image to device...")
    rc, _ = run_adb(["push", boot_img_path, tmp_path], device=device, timeout=120)
    if rc != 0:
        log_err("Failed to push boot image.")
        return False

    # Flash it
    log_info("Writing boot image to partition...")
    rc, _ = run_adb_shell(f"dd if={tmp_path} of={boot_dev} bs=4096", device=device,
                          root=True, timeout=120)
    if rc != 0:
        log_err("dd write failed!")
        return False

    # Verify
    log_info("Verifying flash...")
    rc, _ = run_adb_shell(f"dd if={boot_dev} bs=8 count=1 2>/dev/null | strings",
                          device=device, root=True)
    if "ANDROID" in (_ or ""):
        log_ok("Boot image verified: ANDROID! magic present.")
    else:
        log_warn("Could not verify boot magic, but flash may still be OK.")

    # Clean up
    run_adb_shell(f"rm -f {tmp_path}", device=device, root=True)
    log_ok("Boot image flashed successfully.")
    return True


def flash_via_rkdeveloptool(image_path, partition_offset):
    """Flash an image to a specific partition offset via rkdeveloptool."""
    if not RKDEVELOPTOOL:
        log_err("rkdeveloptool not found.")
        return False

    rc, output = run([RKDEVELOPTOOL, "ld"], timeout=10)
    if rc != 0 or "Maskrom" not in output:
        log_err("Device not in Mask ROM mode.")
        return False

    log_info(f"Flashing {image_path} to offset 0x{partition_offset:X}...")
    rc, _ = run([RKDEVELOPTOOL, "wl", hex(partition_offset), image_path], timeout=600)
    if rc != 0:
        log_err("Flash failed!")
        return False

    log_ok("Flash complete.")
    return True


# ---------------------------------------------------------------------------
# RESTORE
# ---------------------------------------------------------------------------

def restore_backup(device, backup_dir, use_maskrom=False):
    """Restore a firmware backup to the device."""
    log_step(f"Restoring firmware from {backup_dir}")

    if not os.path.isdir(backup_dir):
        log_err(f"Backup directory does not exist: {backup_dir}")
        return False

    boot_img = os.path.join(backup_dir, "boot.img")
    if not os.path.exists(boot_img):
        log_err("boot.img not found in backup directory.")
        return False

    if use_maskrom:
        log_info("Restoring via rkdeveloptool (Mask ROM mode)...")
        flash_via_rkdeveloptool(boot_img, RK_PARTITIONS["boot"]["offset"])

        system_img = os.path.join(backup_dir, "system.img")
        if os.path.exists(system_img):
            flash_via_rkdeveloptool(system_img, RK_PARTITIONS["system"]["offset"])

        recovery_img = os.path.join(backup_dir, "recovery.img")
        if os.path.exists(recovery_img):
            flash_via_rkdeveloptool(recovery_img, RK_PARTITIONS["recovery"]["offset"])

        log_info("Rebooting device...")
        run([RKDEVELOPTOOL, "rd"], timeout=10)
    else:
        log_info("Restoring boot image via ADB...")
        flash_boot_via_adb(device, boot_img)

        log_info("Rebooting...")
        run_adb(["reboot"], device=device)
        wait_for_device(device)

    log_ok("Restore complete. Device should boot with original firmware.")
    return True


# ---------------------------------------------------------------------------
# MAIN JAILBREAK FLOW
# ---------------------------------------------------------------------------

def do_jailbreak(device, launcher_apk=None, adb_pubkey=None, skip_backup=False,
                 backup_dir=None, output_dir=None):
    """Execute the full jailbreak sequence on a connected Frameo device."""

    print(f"\n{Colors.BOLD}{'=' * 60}{Colors.RESET}")
    print(f"{Colors.BOLD}  Frameo Digital Photo Frame Jailbreak Tool{Colors.RESET}")
    print(f"{Colors.BOLD}  Target: Rockchip RK3126 / Android 6.0.1{Colors.RESET}")
    print(f"{Colors.BOLD}{'=' * 60}{Colors.RESET}\n")

    # --- Step 0: Verify connection ---
    log_step("Step 1: Verifying device connection")
    rc, state = run_adb(["get-state"], device=device, timeout=10)
    if rc != 0 or state.strip() != "device":
        log_err(f"Device {device} is not connected or not in 'device' state.")
        log_info("Make sure ADB is enabled and the device is connected.")
        return False

    # Print device info
    for prop in ["ro.product.model", "ro.product.device", "ro.build.display.id",
                 "ro.build.version.release", "ro.hardware"]:
        rc, val = run_adb(["shell", "getprop", prop], device=device, timeout=5)
        if rc == 0 and val.strip():
            log_info(f"  {prop} = {val.strip()}")

    # Check for root
    rc, whoami = run_adb_shell("su -c whoami", device=device, timeout=10)
    has_root = (rc == 0 and "root" in (whoami or "").lower())
    if has_root:
        log_ok("Root access confirmed via su.")
    else:
        log_warn("Root (su) not available. Some operations may fail.")
        log_info("The boot image patch will enable root on next boot.")

    # --- Step 1: Backup ---
    if not skip_backup:
        backup_path = backup_dir or os.path.join(
            output_dir or ".", f"backup_{time.strftime('%Y%m%d_%H%M%S')}")
        log_step("Step 2: Backing up firmware")
        backup_via_adb(device, backup_path)
    else:
        log_info("Skipping backup (--no-backup).")
        backup_path = None

    # --- Step 2: Pull and patch boot image ---
    log_step("Step 3: Patching boot image")

    work_dir = tempfile.mkdtemp(prefix="frameo_jailbreak_")
    boot_img_path = os.path.join(work_dir, "boot.img")
    ramdisk_dir = os.path.join(work_dir, "ramdisk")

    # Pull current boot image
    log_info("Pulling boot image from device...")
    if has_root:
        boot_dev = None
        rc, dev_path = run_adb_shell(
            "readlink -f /dev/block/platform/1021c000.rksdmmc/by-name/boot 2>/dev/null || "
            "readlink -f /dev/block/by-name/boot 2>/dev/null",
            device=device, root=True
        )
        if rc == 0 and dev_path.strip():
            boot_dev = dev_path.strip()

        if boot_dev:
            tmp_boot = "/data/local/tmp/_jb_boot.img"
            run_adb_shell(f"dd if={boot_dev} of={tmp_boot} bs=4096", device=device,
                          root=True, timeout=120)
            rc, _ = run_adb(["pull", tmp_boot, boot_img_path], device=device, timeout=120)
            run_adb_shell(f"rm -f {tmp_boot}", device=device, root=True)
        else:
            log_err("Cannot locate boot partition.")
            return False
    else:
        # Without root, try pulling from a known location
        log_err("Cannot pull boot image without root access.")
        log_info("Provide a boot.img with --boot-image, or use Mask ROM mode.")
        return False

    if not os.path.exists(boot_img_path):
        log_err("Failed to obtain boot image.")
        return False

    # Parse the boot image
    boot = BootImage.from_file(boot_img_path)

    # Extract ramdisk
    log_info("Extracting ramdisk...")
    boot.extract_ramdisk(ramdisk_dir)

    # Patch default.prop
    log_info("Patching default.prop...")
    default_prop = os.path.join(ramdisk_dir, "default.prop")
    patch_prop_file(default_prop, RAMDISK_PROPS)

    # Patch init.rc for ADB WiFi
    log_info("Patching init.rc for ADB WiFi...")
    init_rc = os.path.join(ramdisk_dir, "init.rc")
    patch_init_rc(init_rc, ADB_WIFI_INIT_SNIPPET)

    # Ensure adbd starts
    ensure_adbd_starts(ramdisk_dir)

    # Inject ADB public key
    log_info("Injecting ADB public key...")
    inject_adb_keys(ramdisk_dir, adb_pubkey)

    # Repack ramdisk and rebuild boot image
    log_info("Repacking ramdisk...")
    boot.repack_ramdisk(ramdisk_dir)

    patched_boot_path = os.path.join(work_dir, "boot_patched.img")
    boot.save(patched_boot_path)

    # --- Step 3: Flash patched boot image ---
    log_step("Step 4: Flashing patched boot image")
    if not flash_boot_via_adb(device, patched_boot_path):
        log_err("Boot flash failed. The original boot image should still be intact.")
        if backup_path:
            log_info(f"Your backup is at: {backup_path}")
        return False

    # --- Step 4: Patch system ---
    log_step("Step 5: Patching system partition")
    patch_system_via_adb(device, launcher_apk=launcher_apk, adb_pubkey=adb_pubkey)

    # --- Step 5: Reboot and verify ---
    log_step("Step 6: Rebooting and verifying")
    log_info("Rebooting device...")
    run_adb(["reboot"], device=device)

    time.sleep(5)

    # Wait for device to come back
    if not wait_for_device(device, timeout=120):
        log_warn("Device did not come back online.")
        log_info("This might be normal if the WiFi IP changed after reboot.")
        if ":" in device and device.split(":")[1] == str(DEFAULT_ADB_PORT):
            log_info(f"Try reconnecting with: adb connect {device}")
    else:
        # Verify ADB works
        rc, whoami = run_adb_shell("whoami", device=device, timeout=10)
        if rc == 0:
            log_ok(f"ADB shell works! (user: {whoami.strip()})")

        # Verify root
        rc, whoami = run_adb_shell("su -c whoami", device=device, timeout=10)
        if rc == 0 and "root" in (whoami or ""):
            log_ok("Root access confirmed.")

        # Check WiFi ADB
        rc, ip = run_adb_shell("ip route | grep 'src' | awk '{print $NF}' | head -1",
                               device=device, timeout=10)
        if rc == 0 and ip.strip():
            log_ok(f"Device IP: {ip.strip()}")
            log_ok(f"ADB WiFi: adb connect {ip.strip()}:{DEFAULT_ADB_PORT}")

    # Clean up temp dir
    shutil.rmtree(work_dir, ignore_errors=True)

    # Copy patched boot to output for reference
    if output_dir:
        final_boot = os.path.join(output_dir, "boot_jailbroken.img")
        if os.path.exists(patched_boot_path):
            shutil.copy2(patched_boot_path, final_boot)

    # Summary
    print(f"\n{Colors.BOLD}{'=' * 60}{Colors.RESET}")
    print(f"{Colors.GREEN}{Colors.BOLD}  JAILBREAK COMPLETE{Colors.RESET}")
    print(f"{'=' * 60}")
    if backup_path:
        print(f"  Backup:     {backup_path}")
    print(f"  ADB WiFi:   port {DEFAULT_ADB_PORT}")
    print(f"  Root:       su")
    print(f"  Properties: ro.secure=0, ro.debuggable=1, ro.adb.secure=0")
    if launcher_apk:
        print(f"  Launcher:   installed as system app")
    print(f"{'=' * 60}\n")
    return True


# ---------------------------------------------------------------------------
# CLI
# ---------------------------------------------------------------------------

def build_argparser():
    parser = argparse.ArgumentParser(
        description="Frameo Digital Photo Frame Jailbreak Tool",
        epilog="For RK3126-based Frameo frames (ZN-DP1002, Android 6.0.1)",
        formatter_class=argparse.RawDescriptionHelpFormatter,
    )
    parser.add_argument(
        "--device", "-d",
        help="ADB device serial or IP:PORT (auto-detects if omitted)",
    )
    parser.add_argument(
        "--backup-only",
        action="store_true",
        help="Only back up firmware, do not jailbreak",
    )
    parser.add_argument(
        "--no-backup",
        action="store_true",
        help="Skip the backup step (dangerous!)",
    )
    parser.add_argument(
        "--restore",
        metavar="BACKUP_DIR",
        help="Restore firmware from a backup directory",
    )
    parser.add_argument(
        "--maskrom",
        action="store_true",
        help="Use rkdeveloptool (Mask ROM mode) instead of ADB",
    )
    parser.add_argument(
        "--boot-image",
        metavar="FILE",
        help="Use this boot.img instead of pulling from device",
    )
    parser.add_argument(
        "--launcher-apk",
        metavar="FILE",
        help="Install this APK as a system launcher",
    )
    parser.add_argument(
        "--adb-pubkey",
        metavar="FILE",
        help="Path to ADB public key (default: ~/.android/adbkey.pub)",
    )
    parser.add_argument(
        "--backup-dir",
        metavar="DIR",
        help="Directory to store backups",
    )
    parser.add_argument(
        "--output-dir", "-o",
        metavar="DIR",
        help="Directory for output files",
    )
    parser.add_argument(
        "--patch-boot-only",
        metavar="BOOT_IMG",
        help="Patch a boot image file without connecting to a device (offline mode)",
    )
    parser.add_argument(
        "--no-color",
        action="store_true",
        help="Disable colored output",
    )
    return parser


def cmd_patch_boot_offline(boot_img_path, adb_pubkey=None, output_path=None):
    """Patch a boot image file without a connected device (offline mode)."""
    log_step("Offline boot image patching")

    if not os.path.exists(boot_img_path):
        log_err(f"Boot image not found: {boot_img_path}")
        return False

    work_dir = tempfile.mkdtemp(prefix="frameo_patch_")
    ramdisk_dir = os.path.join(work_dir, "ramdisk")

    try:
        # Parse
        boot = BootImage.from_file(boot_img_path)

        # Extract ramdisk
        boot.extract_ramdisk(ramdisk_dir)

        # Patch default.prop
        log_info("Patching default.prop...")
        patch_prop_file(os.path.join(ramdisk_dir, "default.prop"), RAMDISK_PROPS)

        # Patch init.rc
        log_info("Patching init.rc...")
        patch_init_rc(os.path.join(ramdisk_dir, "init.rc"), ADB_WIFI_INIT_SNIPPET)

        # Ensure adbd
        ensure_adbd_starts(ramdisk_dir)

        # Inject ADB key
        log_info("Injecting ADB key...")
        inject_adb_keys(ramdisk_dir, adb_pubkey)

        # Repack
        boot.repack_ramdisk(ramdisk_dir)

        # Save
        out = output_path or boot_img_path.replace(".img", "_jailbroken.img")
        boot.save(out)
        log_ok(f"Patched boot image saved to: {out}")
        return True

    finally:
        shutil.rmtree(work_dir, ignore_errors=True)


def main():
    parser = build_argparser()
    args = parser.parse_args()

    if args.no_color:
        Colors.disable()

    # Banner
    print(f"""
{Colors.BOLD}{Colors.CYAN}
  ___                         _       _ _ _                    _
 |  _|_ _ ___ _____ ___ ___  |_|___ _|_| | |_ ___ ___ ___   | |_
 |  _|  _| .'|     | -_| . | | | .'| | | | . |  _| -_| .'| | '_|
 |_| |_| |__,|_|_|_|___|___| | |__,|_|_|_|___|_| |___|__,| |_,_|
                             |_|
{Colors.RESET}
  Rockchip RK3126 / Android 6.0.1 / Frameo ZN-DP1002
""")

    # --- Offline patch mode ---
    if args.patch_boot_only:
        success = cmd_patch_boot_offline(
            args.patch_boot_only,
            adb_pubkey=args.adb_pubkey,
            output_path=args.output_dir,
        )
        sys.exit(0 if success else 1)

    # --- Restore mode ---
    if args.restore:
        device = args.device
        if not device and not args.maskrom:
            device = detect_frameo()
            if not device:
                log_err("No device found. Use --device or --maskrom.")
                sys.exit(1)
        success = restore_backup(device, args.restore, use_maskrom=args.maskrom)
        sys.exit(0 if success else 1)

    # --- Detect device ---
    device = args.device
    if not device:
        log_step("Auto-detecting Frameo device")
        device = detect_frameo()
        if not device:
            log_err("No Frameo device found.")
            log_info("Connect via USB or ensure WiFi ADB is enabled.")
            log_info("Use --device IP:PORT to specify manually.")

            if RKDEVELOPTOOL:
                log_info("For Mask ROM mode, use --maskrom.")
            sys.exit(1)
        log_ok(f"Found device: {device}")
    else:
        # Normalize IP-only to IP:5555
        if re.match(r"^\d+\.\d+\.\d+\.\d+$", device):
            device = f"{device}:{DEFAULT_ADB_PORT}"
            log_info(f"Normalized device to: {device}")

        # Connect if network device
        if ":" in device:
            log_info(f"Connecting to {device}...")
            run_adb(["connect", device], timeout=10)
            time.sleep(1)

    # --- Backup only mode ---
    if args.backup_only:
        backup_path = args.backup_dir or f"backup_{time.strftime('%Y%m%d_%H%M%S')}"
        log_step("Backup-only mode")
        backup_via_adb(device, backup_path)
        log_ok(f"Backup saved to: {backup_path}")
        sys.exit(0)

    # --- Full jailbreak ---
    success = do_jailbreak(
        device=device,
        launcher_apk=args.launcher_apk,
        adb_pubkey=args.adb_pubkey,
        skip_backup=args.no_backup,
        backup_dir=args.backup_dir,
        output_dir=args.output_dir,
    )
    sys.exit(0 if success else 1)


if __name__ == "__main__":
    main()
