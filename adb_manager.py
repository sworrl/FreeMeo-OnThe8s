#!/usr/bin/env python3
import argparse
import os
import sys
import subprocess
import platform
import shlex
import socket
import ipaddress
import json
import re
import shutil
import threading
import time
from concurrent.futures import ThreadPoolExecutor

# --- CONFIGURATION MANAGEMENT ---
CONFIG_FILE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "adb_config.json")
CLI_COMMANDS = {"devices", "connect", "scan", "probe", "install", "restart-adb", "apps", "running", "app", "help", "-h", "--help"}
DEVICE_HELP = "ADB serial, emulator ID, USB device serial, or IP:PORT"

def find_adb():
    """Aggressively hunts for the ADB executable across system paths and common locations."""
    # 1. Try standard shutil search
    path = shutil.which("adb")
    if path: return path

    # 2. Try common OS-specific locations
    if platform.system() == "Windows":
        common_paths = [
            os.path.expandvars(r"%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"),
            r"C:\adb\adb.exe",
            r"CProgram Files (x86)\Android\android-sdk\platform-tools\adb.exe"
        ]
    else:
        common_paths = [
            "/usr/bin/adb",
            "/usr/local/bin/adb",
            "/opt/android-sdk/platform-tools/adb",
            os.path.expanduser("~/Android/Sdk/platform-tools/adb")
        ]

    for p in common_paths:
        if os.path.exists(p): return p

    # 3. Last resort: Try to ask the shell directly (picks up aliases/profile paths)
    try:
        cmd = "where adb" if platform.system() == "Windows" else "which adb"
        result = subprocess.check_output(cmd, shell=True, text=True).strip()
        if result and os.path.exists(result.split('\n')[0]):
            return result.split('\n')[0]
    except:
        pass

    return "adb" # Fallback to string and hope for the best

def find_aapt():
    """Finds Android aapt binary for reading APK package/version metadata."""
    exe_name = "aapt.exe" if platform.system() == "Windows" else "aapt"
    path = shutil.which("aapt")
    if path:
        return path

    sdk_roots = []
    for env_key in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        root = os.environ.get(env_key)
        if root:
            sdk_roots.append(root)
    sdk_roots.extend([
        os.path.expanduser("~/Android/Sdk"),
        "/opt/android-sdk",
        "/usr/lib/android-sdk",
    ])

    build_tools = []
    for root in sdk_roots:
        bt_root = os.path.join(root, "build-tools")
        if not os.path.isdir(bt_root):
            continue
        for version in os.listdir(bt_root):
            candidate = os.path.join(bt_root, version, exe_name)
            if os.path.isfile(candidate):
                build_tools.append((version, candidate))

    if build_tools:
        build_tools.sort(key=lambda item: item[0], reverse=True)
        return build_tools[0][1]

    return None

# Global resolved ADB command
ADB_CMD = find_adb()
AAPT_CMD = find_aapt()

def load_config():
    """Loads persistent user settings."""
    if os.path.exists(CONFIG_FILE):
        try:
            with open(CONFIG_FILE, 'r') as f:
                return json.load(f)
        except:
            pass
    return {"recent_devices": [], "last_subnet": "192.168.1.0/24"}

def save_config(config):
    """Saves persistent user settings."""
    try:
        with open(CONFIG_FILE, 'w') as f:
            json.dump(config, f)
    except:
        pass

def is_cli_mode(argv):
    """Returns True when script is invoked for CLI operations instead of GUI."""
    return len(argv) > 1 and argv[1] in CLI_COMMANDS

def is_ipv4_host(value):
    try:
        ipaddress.IPv4Address((value or "").strip())
        return True
    except Exception:
        return False

def is_ipv4_host_port(value):
    raw = (value or "").strip()
    if ":" not in raw:
        return False
    host, port = raw.rsplit(":", 1)
    return is_ipv4_host(host) and port.isdigit()

def normalize_device(device):
    raw = (device or "").strip()
    if not raw:
        return ""
    if is_ipv4_host(raw):
        return f"{raw}:5555"
    return raw

def is_network_device(device):
    return is_ipv4_host_port(normalize_device(device))

def format_command(cmd):
    return " ".join(shlex.quote(str(part)) for part in cmd)

def list_adb_devices(log_cb=None, include_offline=True):
    """Return attached adb devices (USB + TCP/IP) from `adb devices -l`."""
    ret, output = run_command_stream([ADB_CMD, "devices", "-l"], line_cb=None, timeout=20)
    if ret != 0:
        if log_cb:
            log_cb("[Error] Failed to enumerate attached adb devices.")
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
        if state != "device" and not include_offline:
            continue

        model = ""
        device_name = ""
        transport = "USB"
        for part in parts[2:]:
            if part.startswith("model:"):
                model = part.split(":", 1)[1]
            elif part.startswith("device:"):
                device_name = part.split(":", 1)[1]
            elif part.startswith("usb:"):
                transport = "USB"

        if is_network_device(serial):
            transport = "TCP/IP"
        elif serial.startswith("emulator-"):
            transport = "Emulator"
        elif not any(p.startswith("usb:") for p in parts[2:]):
            transport = "Local"

        devices.append({
            "serial": serial,
            "state": state,
            "transport": transport,
            "model": model,
            "deviceName": device_name,
            "raw": raw_line,
        })

    return devices

def resolve_launcher_activity(device, package_name, log_cb=None):
    """Resolve a launchable activity from dumpsys package output."""
    device = normalize_device(device)
    pkg = (package_name or "").strip()
    if not pkg:
        return None

    ret, output = run_command_stream(
        [ADB_CMD, "-s", device, "shell", "dumpsys", "package", pkg],
        line_cb=None,
        timeout=90
    )
    if ret != 0:
        return None

    in_main_section = False
    for raw_line in output.splitlines():
        line = raw_line.rstrip()
        stripped = line.strip()
        if stripped == "android.intent.action.MAIN:":
            in_main_section = True
            continue

        if in_main_section:
            match = re.search(rf"\b({re.escape(pkg)}/[^\s]+)", line)
            if match:
                component = match.group(1)
                if log_cb:
                    log_cb(f"[Launch] Resolved launcher activity: {component}")
                return component
            if stripped.endswith(":") and stripped != "android.intent.action.MAIN:":
                in_main_section = False

    fallback = re.search(rf"\b({re.escape(pkg)}/[^\s]+)\s+\(\d+\s+filters\)", output)
    if fallback:
        component = fallback.group(1)
        if log_cb:
            log_cb(f"[Launch] Fallback launcher activity match: {component}")
        return component
    return None

def run_command_stream(cmd, line_cb=None, timeout=30):
    """Run a command and stream merged stdout/stderr lines to callback."""
    try:
        process = subprocess.Popen(
            cmd,
            stdout=subprocess.PIPE,
            stderr=subprocess.STDOUT,
            text=True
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

def scan_network_sync(subnet, port=5555, log_cb=None, progress_cb=None):
    """Scan subnet for hosts with open ADB TCP port."""
    if "/" in subnet:
        hosts = list(ipaddress.ip_network(subnet, strict=False).hosts())
    else:
        hosts = [ipaddress.ip_address(subnet)]

    total = max(1, len(hosts))
    found = []

    def check_ip(ip):
        with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
            s.settimeout(0.2)
            return str(ip) if s.connect_ex((str(ip), int(port))) == 0 else None

    with ThreadPoolExecutor(max_workers=100) as executor:
        for i, res in enumerate(executor.map(check_ip, hosts), 1):
            if res:
                host = f"{res}:{port}"
                found.append(host)
                if log_cb:
                    log_cb(f"[Found] {host}")
            if progress_cb and (i % 10 == 0 or i == total):
                progress_cb(int((i / total) * 100))

    return found

def ensure_device_online(device, log_cb=None, status_cb=None, emit_device_list=False):
    """Ensure target device is online and connected to adb."""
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

    _, output = run_command_stream(
        [ADB_CMD, "devices"],
        line_cb=(lambda l: log(f"[Check] {l}")) if emit_device_list else None,
        timeout=10
    )
    state = parse_state(output)

    if state == "device":
        log(f"[Check] Device online: {device}")
        return True

    if state == "unauthorized":
        log(f"[Error] Device unauthorized: {device}. Authorize it on the device and retry.")
        status("ADB unauthorized.")
        return False

    if state == "offline":
        if network_target:
            log(f"[System] Network device {device} is OFFLINE. Attempting connection reset...")
            status("Resetting TCP/IP connection...")
            run_command_stream([ADB_CMD, "disconnect", device], line_cb=lambda l: log(f"[ADB] {l}"), timeout=10)
            run_command_stream([ADB_CMD, "connect", device], line_cb=lambda l: log(f"[ADB] {l}"), timeout=20)
        else:
            log(f"[System] Local device {device} is OFFLINE. Restarting adb server...")
            status("Restarting ADB server...")
            run_command_stream([ADB_CMD, "kill-server"], line_cb=lambda l: log(f"[ADB] {l}"), timeout=10)
            run_command_stream([ADB_CMD, "start-server"], line_cb=lambda l: log(f"[ADB] {l}"), timeout=20)
        _, output = run_command_stream(
            [ADB_CMD, "devices"],
            line_cb=(lambda l: log(f"[Verify] {l}")) if emit_device_list else None,
            timeout=10
        )
        state = parse_state(output)

    if state == "offline":
        if not network_target:
            log(f"[Error] Local device {device} is still offline after adb restart.")
            status("Local device offline.")
            return False
        log(f"[System] Device {device} still OFFLINE. Performing hard ADB reset...")
        status("Hard ADB reset...")
        run_command_stream([ADB_CMD, "kill-server"], line_cb=lambda l: log(f"[ADB] {l}"), timeout=10)
        run_command_stream([ADB_CMD, "start-server"], line_cb=lambda l: log(f"[ADB] {l}"), timeout=20)
        run_command_stream([ADB_CMD, "connect", device], line_cb=lambda l: log(f"[ADB] {l}"), timeout=20)
        _, output = run_command_stream(
            [ADB_CMD, "devices"],
            line_cb=(lambda l: log(f"[Re-Verify] {l}")) if emit_device_list else None,
            timeout=10
        )
        state = parse_state(output)

    if state is None:
        if not network_target:
            log(f"[Error] Local/USB device not detected by adb: {device}")
            status("Device not detected.")
            return False
        status("Connecting...")
        log(f"[System] Attempting to connect to {device}...")
        run_command_stream([ADB_CMD, "connect", device], line_cb=lambda l: log(f"[ADB] {l}"), timeout=20)
        _, output = run_command_stream(
            [ADB_CMD, "devices"],
            line_cb=(lambda l: log(f"[Verify] {l}")) if emit_device_list else None,
            timeout=10
        )
        state = parse_state(output)

    if state == "device":
        log(f"[Check] Device online: {device}")
        return True

    if state == "unauthorized":
        log(f"[Error] Device unauthorized: {device}. Authorize it on the device and retry.")
        status("ADB unauthorized.")
    elif state == "offline":
        log(f"[Error] Device offline: {device}")
        status("Device offline.")
    else:
        log(f"[Error] Device not reachable: {device}")
        status("Device unreachable.")
    return False

def install_apk_with_recovery(device, apk, flags, log_cb=None, status_cb=None, progress_cb=None):
    """Install APK via push + pm install with connection recovery and staged progress."""
    device = normalize_device(device)

    def log(msg):
        if log_cb:
            log_cb(msg)

    def status(msg):
        if status_cb:
            status_cb(msg)

    def progress(val):
        if progress_cb:
            progress_cb(val)

    if not apk or not os.path.exists(apk):
        log(f"[Error] APK not found: {apk}")
        status("Missing APK.")
        return False

    progress(10)
    status("Checking device status...")
    if not ensure_device_online(device, log_cb=log_cb, status_cb=status_cb):
        log(f"[Error] {device} is offline or unreachable. Aborting install.")
        status("Connection failed.")
        return False

    # Use a stable temp filename. Some Android builds are picky with dotted names.
    remote_apk = "/data/local/tmp/ot8-install.apk"

    local_apk_size = os.path.getsize(apk)
    progress(45)
    status("Uploading APK...")
    push_cmd = [ADB_CMD, "-s", device, "push", apk, remote_apk]

    push_stop = threading.Event()
    last_push_pct = {"val": -1}

    def poll_remote_push_progress():
        while not push_stop.is_set():
            ret_sz, out_sz = run_command_stream(
                [ADB_CMD, "-s", device, "shell", "ls", "-l", remote_apk],
                line_cb=None,
                timeout=10
            )
            if ret_sz == 0:
                for line in out_sz.splitlines():
                    parts = line.split()
                    if len(parts) >= 4:
                        try:
                            remote_size = int(parts[3])
                            pct = int((remote_size / max(1, local_apk_size)) * 100)
                            pct = max(0, min(99, pct))
                            if pct != last_push_pct["val"]:
                                last_push_pct["val"] = pct
                                progress(45 + int(pct * 0.30))  # 45..74
                                log(f"[Push] {pct}% ({remote_size}/{local_apk_size} bytes)")
                        except ValueError:
                            pass
                        break
            time.sleep(1.2)

    poll_thread = threading.Thread(target=poll_remote_push_progress, daemon=True)
    poll_thread.start()
    def push_line(line):
        log(f"[Push] {line}")
        pct_match = re.search(r"(\d+)%", line)
        if pct_match:
            pct = max(0, min(100, int(pct_match.group(1))))
            progress(45 + int(pct * 0.30))  # 45..75
    ret, _ = run_command_stream(push_cmd, line_cb=push_line, timeout=1200)
    push_stop.set()
    poll_thread.join(timeout=1.5)
    if ret != 0:
        status("Upload failed.")
        return False

    progress(75)
    status("Installing package...")
    install_cmd = [ADB_CMD, "-s", device, "shell", "pm", "install"] + flags + [remote_apk]
    def install_line(line):
        log(f"[Install] {line}")
        if "pkg:" in line:
            progress(86)
    ret, install_out = run_command_stream(install_cmd, line_cb=install_line, timeout=600)

    # Some device builds reject shell pm URI/path handling even when push succeeded.
    if not (ret == 0 and "Success" in install_out) and "INSTALL_FAILED_INVALID_URI" in install_out:
        status("PM install rejected URI; retrying with direct adb install...")
        log("[Install] pm install failed with INVALID_URI, falling back to direct adb install")
        progress(88)
        direct_cmd = [ADB_CMD, "-s", device, "install"] + flags + [apk]
        ret, install_out = run_command_stream(direct_cmd, line_cb=lambda l: log(f"[Install-Fallback] {l}"), timeout=1200)

    progress(95)
    status("Cleaning up...")
    run_command_stream([ADB_CMD, "-s", device, "shell", "rm", "-f", remote_apk], line_cb=lambda l: log(f"[Cleanup] {l}"), timeout=20)

    success = (ret == 0 and "Success" in install_out)
    if success:
        status("Install Success!")
        progress(100)
    else:
        status("Install Failed.")
    return success

def get_apk_metadata(apk_path, log_cb=None):
    """Extract package/version metadata from a local APK using aapt."""
    if not apk_path or not os.path.exists(apk_path):
        return None
    if not AAPT_CMD:
        if log_cb:
            log_cb("[Warn] aapt not found; cannot read local APK metadata.")
        return None

    ret, output = run_command_stream([AAPT_CMD, "dump", "badging", apk_path], line_cb=None, timeout=30)
    if ret != 0:
        if log_cb:
            log_cb("[Warn] Failed to parse APK metadata via aapt.")
        return None

    pkg_match = re.search(r"package:\s+name='([^']+)'", output)
    code_match = re.search(r"versionCode='([^']*)'", output)
    name_match = re.search(r"versionName='([^']*)'", output)
    if not pkg_match:
        return None

    return {
        "package": pkg_match.group(1),
        "versionCode": code_match.group(1) if code_match else "",
        "versionName": name_match.group(1) if name_match else "",
    }

def probe_device_packages(device, target_package=None, log_cb=None, status_cb=None, progress_cb=None):
    """Probe installed APK/package inventory and version data on target device."""
    device = normalize_device(device)

    def log(msg):
        if log_cb:
            log_cb(msg)

    def status(msg):
        if status_cb:
            status_cb(msg)

    def progress(val):
        if progress_cb:
            progress_cb(val)

    progress(10)
    status("Collecting installed package paths...")
    ret_paths, out_paths = run_command_stream(
        [ADB_CMD, "-s", device, "shell", "pm", "list", "packages", "-f"],
        line_cb=lambda l: log(f"[Probe] {l}"),
        timeout=120
    )
    if ret_paths != 0:
        status("Probe failed.")
        return {"all": [], "target": None}

    progress(40)
    status("Collecting installed package versions...")
    ret_versions, out_versions = run_command_stream(
        [ADB_CMD, "-s", device, "shell", "pm", "list", "packages", "--show-versioncode"],
        line_cb=lambda l: log(f"[Probe] {l}"),
        timeout=120
    )
    if ret_versions != 0:
        status("Probe failed.")
        return {"all": [], "target": None}

    path_map = {}
    for line in out_paths.splitlines():
        m = re.match(r"^package:(.+?)=(.+)$", line.strip())
        if m:
            apk_path, pkg = m.group(1), m.group(2)
            path_map[pkg] = apk_path

    version_map = {}
    version_name_map = {}
    for line in out_versions.splitlines():
        m = re.match(r"^package:(\S+)\s+versionCode:(\d+)", line.strip())
        if m:
            version_map[m.group(1)] = m.group(2)

    # Fallback for devices/Android builds that don't support --show-versioncode
    # or return incomplete data: query per-package dumpsys for version details.
    pkgs_sorted = sorted(path_map.keys())
    status("Collecting detailed package versions...")
    for idx, pkg in enumerate(pkgs_sorted, 1):
        if pkg in version_map and pkg in version_name_map:
            continue
        ret_pkg, out_pkg = run_command_stream(
            [ADB_CMD, "-s", device, "shell", "dumpsys", "package", pkg],
            line_cb=None,
            timeout=60
        )
        if ret_pkg == 0:
            for line in out_pkg.splitlines():
                if pkg not in version_name_map:
                    m_name = re.search(r"\bversionName=(.+)", line)
                    if m_name:
                        version_name_map[pkg] = m_name.group(1).strip()
                if pkg not in version_map:
                    m_code = re.search(r"\bversionCode=(\d+)", line)
                    if m_code:
                        version_map[pkg] = m_code.group(1).strip()
                if pkg in version_map and pkg in version_name_map:
                    break
        if progress_cb and (idx % 3 == 0 or idx == len(pkgs_sorted)):
            progress(40 + int((idx / max(1, len(pkgs_sorted))) * 35))

    all_entries = []
    for pkg in pkgs_sorted:
        all_entries.append({
            "package": pkg,
            "versionCode": version_map.get(pkg, ""),
            "versionName": version_name_map.get(pkg, ""),
            "apkPath": path_map.get(pkg, ""),
        })

    target_info = None
    if target_package:
        progress(75)
        status(f"Collecting target package details: {target_package}")
        ret_target, out_target = run_command_stream(
            [ADB_CMD, "-s", device, "shell", "dumpsys", "package", target_package],
            line_cb=lambda l: log(f"[Target] {l}"),
            timeout=120
        )
        if ret_target == 0:
            target_code = ""
            target_name = ""
            for line in out_target.splitlines():
                if not target_name:
                    m_name = re.search(r"\bversionName=(.+)", line)
                    if m_name:
                        target_name = m_name.group(1).strip()
                if not target_code:
                    m_code = re.search(r"\bversionCode=(\d+)", line)
                    if m_code:
                        target_code = m_code.group(1).strip()
                if target_name and target_code:
                    break
            target_info = {
                "package": target_package,
                "versionCode": target_code or version_map.get(target_package, ""),
                "versionName": target_name or version_name_map.get(target_package, ""),
                "apkPath": path_map.get(target_package, ""),
            }

    progress(100)
    status("Probe complete.")
    return {"all": all_entries, "target": target_info}

def list_running_processes(device, log_cb=None):
    """Return a sorted list of app-like running process names for a device."""
    device = normalize_device(device)
    def log(msg):
        if log_cb:
            log_cb(msg)

    ret, out = run_command_stream([ADB_CMD, "-s", device, "shell", "ps"], line_cb=None, timeout=60)
    if ret != 0:
        return []

    running = set()
    for line in out.splitlines():
        parts = line.split()
        if not parts:
            continue
        name = parts[-1]
        # Focus on package-like process names.
        if "." in name and not name.startswith("["):
            running.add(name)
    result = sorted(running)
    log(f"[Running] Found {len(result)} running app processes")
    return result

def manage_app(device, package_name, action, log_cb=None):
    """Perform app control action: launch, stop, restart, uninstall."""
    device = normalize_device(device)
    pkg = (package_name or "").strip()
    if not pkg:
        return False, "Missing package name"

    def log(msg):
        if log_cb:
            log_cb(msg)

    def launch_app():
        component = resolve_launcher_activity(device, pkg, log_cb=log)
        if component:
            cmd = [ADB_CMD, "-s", device, "shell", "am", "start", "-W", "-n", component]
            log(f"[Launch] Command: {format_command(cmd)}")
            ret, out = run_command_stream(cmd, line_cb=lambda l: log(f"[Launch] {l}"), timeout=60)
            if ret == 0 and "Error:" not in out:
                return True, out
            log("[Launch] Explicit activity launch failed, falling back to monkey.")

        cmd = [ADB_CMD, "-s", device, "shell", "monkey", "-p", pkg, "-c", "android.intent.category.LAUNCHER", "1"]
        log(f"[Launch] Fallback Command: {format_command(cmd)}")
        ret, out = run_command_stream(cmd, line_cb=lambda l: log(f"[Launch] {l}"), timeout=40)
        return ret == 0, out

    if action == "launch":
        return launch_app()

    if action == "stop":
        cmd = [ADB_CMD, "-s", device, "shell", "am", "force-stop", pkg]
        log(f"[Stop] Command: {format_command(cmd)}")
        ret, out = run_command_stream(cmd, line_cb=lambda l: log(f"[Stop] {l}"), timeout=30)
        return ret == 0, out

    if action == "restart":
        stop_cmd = [ADB_CMD, "-s", device, "shell", "am", "force-stop", pkg]
        log(f"[Restart] Stop Command: {format_command(stop_cmd)}")
        run_command_stream(stop_cmd, line_cb=lambda l: log(f"[Restart] {l}"), timeout=30)
        return launch_app()

    if action == "uninstall":
        cmd = [ADB_CMD, "-s", device, "uninstall", pkg]
        log(f"[Uninstall] Command: {format_command(cmd)}")
        ret, out = run_command_stream(cmd, line_cb=lambda l: log(f"[Uninstall] {l}"), timeout=60)
        return ret == 0 and "Success" in out, out

    return False, f"Unknown action: {action}"

def run_cli(argv):
    parser = argparse.ArgumentParser(
        description="ADB Manager utility (CLI + GUI launcher)"
    )
    sub = parser.add_subparsers(dest="command")

    sub.add_parser("devices", help="List adb devices")

    p_connect = sub.add_parser("connect", help="Connect to a target device or verify a local adb serial")
    p_connect.add_argument("device", help=DEVICE_HELP)

    p_scan = sub.add_parser("scan", help="Scan subnet for open adb tcp port")
    p_scan.add_argument("--subnet", default=load_config().get("last_subnet", "192.168.1.0/24"))
    p_scan.add_argument("--port", type=int, default=5555)

    p_probe = sub.add_parser("probe", help="Probe installed APK/package inventory on a target device")
    p_probe.add_argument("--device", required=True, help=DEVICE_HELP)
    p_probe.add_argument("--apk", help="Local APK path to compare package version against installed app")
    p_probe.add_argument("--json", action="store_true", help="Emit probe result as JSON")

    p_install = sub.add_parser("install", help="Install APK to device")
    p_install.add_argument("--device", required=True, help=DEVICE_HELP)
    p_install.add_argument("--apk", required=True, help="Path to APK file")
    p_install.add_argument("--replace", dest="replace", action="store_true", default=True)
    p_install.add_argument("--no-replace", dest="replace", action="store_false")
    p_install.add_argument("--downgrade", action="store_true")
    p_install.add_argument("--grant-permissions", action="store_true")
    p_install.add_argument("--allow-test", action="store_true")

    sub.add_parser("restart-adb", help="Restart adb daemon")

    p_apps = sub.add_parser("apps", help="List installed packages on device")
    p_apps.add_argument("--device", required=True, help=DEVICE_HELP)

    p_running = sub.add_parser("running", help="List running app processes on device")
    p_running.add_argument("--device", required=True, help=DEVICE_HELP)

    p_app = sub.add_parser("app", help="Manage an app on device")
    p_app.add_argument("--device", required=True, help=DEVICE_HELP)
    p_app.add_argument("--package", required=True, help="Package name")
    p_app.add_argument("--action", required=True, choices=["launch", "stop", "restart", "uninstall"])

    args = parser.parse_args(argv)
    if not args.command:
        parser.print_help()
        return 1

    if args.command == "devices":
        ret, _ = run_command_stream([ADB_CMD, "devices", "-l"], line_cb=print, timeout=15)
        return 0 if ret == 0 else 1

    if args.command == "connect":
        device = normalize_device(args.device)
        ret, _ = run_command_stream([ADB_CMD, "connect", device], line_cb=print, timeout=20)
        return 0 if ret == 0 else 1

    if args.command == "scan":
        print(f"[Status] Scanning {args.subnet}:{args.port} ...")
        found = scan_network_sync(args.subnet, args.port, log_cb=print, progress_cb=lambda p: print(f"[Progress] {p}%"))
        cfg = load_config()
        cfg["last_subnet"] = args.subnet
        recent = cfg.get("recent_devices", [])
        for dev in found:
            if dev not in recent:
                recent.append(dev)
        cfg["recent_devices"] = recent
        save_config(cfg)
        if not found:
            print("[Result] No devices found.")
            return 1
        print("[Result] Found devices:")
        for dev in found:
            print(f"  {dev}")
        return 0

    if args.command == "probe":
        device = normalize_device(args.device)
        target_package = None
        apk_meta = None
        if args.apk:
            apk_meta = get_apk_metadata(args.apk, log_cb=print)
            if apk_meta:
                target_package = apk_meta.get("package")
                print(
                    f"[APK] package={apk_meta.get('package')} "
                    f"versionName={apk_meta.get('versionName')} "
                    f"versionCode={apk_meta.get('versionCode')}"
                )

        if not ensure_device_online(device, log_cb=print, status_cb=lambda s: print(f"[Status] {s}")):
            print(f"[Error] Device not reachable: {device}")
            return 1

        result = probe_device_packages(
            device,
            target_package=target_package,
            log_cb=None,
            status_cb=lambda s: print(f"[Status] {s}"),
            progress_cb=lambda p: print(f"[Progress] {p}%")
        )

        if args.json:
            print(json.dumps(result, indent=2))
            return 0

        if result.get("target"):
            t = result["target"]
            print(
                f"[Target] package={t.get('package')} "
                f"versionName={t.get('versionName') or 'N/A'} "
                f"versionCode={t.get('versionCode') or 'N/A'} "
                f"apkPath={t.get('apkPath') or 'N/A'}"
            )

        print(f"[Result] Installed packages: {len(result.get('all', []))}")
        for entry in result.get("all", []):
            print(
                f"{entry.get('package')} | "
                f"versionName={entry.get('versionName') or 'N/A'} | "
                f"versionCode={entry.get('versionCode') or 'N/A'} | "
                f"apkPath={entry.get('apkPath') or 'N/A'}"
            )
        return 0

    if args.command == "restart-adb":
        run_command_stream([ADB_CMD, "kill-server"], line_cb=print, timeout=10)
        ret, _ = run_command_stream([ADB_CMD, "start-server"], line_cb=print, timeout=20)
        return 0 if ret == 0 else 1

    if args.command == "apps":
        device = normalize_device(args.device)
        if not ensure_device_online(device, log_cb=print, status_cb=lambda s: print(f"[Status] {s}")):
            print(f"[Error] Device not reachable: {device}")
            return 1
        result = probe_device_packages(device, target_package=None, log_cb=None)
        for entry in result.get("all", []):
            print(f"{entry.get('package')} | versionName={entry.get('versionName') or 'N/A'} | versionCode={entry.get('versionCode') or 'N/A'}")
        return 0

    if args.command == "running":
        device = normalize_device(args.device)
        if not ensure_device_online(device, log_cb=print, status_cb=lambda s: print(f"[Status] {s}")):
            print(f"[Error] Device not reachable: {device}")
            return 1
        running = list_running_processes(device, log_cb=print)
        for proc in running:
            print(proc)
        return 0

    if args.command == "app":
        device = normalize_device(args.device)
        if not ensure_device_online(device, log_cb=print, status_cb=lambda s: print(f"[Status] {s}")):
            print(f"[Error] Device not reachable: {device}")
            return 1
        ok, _ = manage_app(device, args.package, args.action, log_cb=print)
        return 0 if ok else 1

    if args.command == "install":
        flags = []
        if args.replace:
            flags.append("-r")
        if args.downgrade:
            flags.append("-d")
        if args.grant_permissions:
            flags.append("-g")
        if args.allow_test:
            flags.append("-t")

        apk_meta = get_apk_metadata(args.apk, log_cb=print)
        target_package = apk_meta.get("package") if apk_meta else None
        if target_package and ensure_device_online(args.device, log_cb=print, status_cb=lambda s: print(f"[Status] {s}")):
            probe = probe_device_packages(
                args.device,
                target_package=target_package,
                log_cb=None,
                status_cb=lambda s: print(f"[Status] {s}"),
                progress_cb=lambda p: print(f"[Progress] {p}%")
            )
            target = probe.get("target")
            if target:
                print(
                    f"[Before Install] {target.get('package')} "
                    f"versionName={target.get('versionName') or 'N/A'} "
                    f"versionCode={target.get('versionCode') or 'N/A'}"
                )

        ok = install_apk_with_recovery(
            args.device,
            args.apk,
            flags,
            log_cb=print,
            status_cb=lambda s: print(f"[Status] {s}"),
            progress_cb=lambda p: print(f"[Progress] {p}%")
        )
        return 0 if ok else 1

    return 1

def parse_gui_args(argv):
    """Parse optional GUI automation arguments."""
    parser = argparse.ArgumentParser(add_help=False)
    parser.add_argument("--device", help="Preselect device (IP or IP:PORT)")
    parser.add_argument("--apk", help="Preload APK path")
    parser.add_argument("--scan", help="Start with subnet scan (e.g. 192.168.1.0/24)")
    parser.add_argument("--probe", action="store_true", help="Auto-start probe after GUI opens")
    parser.add_argument("--install", action="store_true", help="Auto-start install after GUI opens")
    args, _ = parser.parse_known_args(argv)
    return args

# --- BOOTSTRAPPER SECTION ---
VENV_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), ".adb_venv")

def setup_and_run(require_gui=True):
    """Ensures dependencies are met in a virtual environment."""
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
            subprocess.run([pip_exe, "install", "PySide6"], check=True)
        else:
            python_exe = os.path.join(VENV_DIR, "Scripts" if platform.system() == "Windows" else "bin", "python")

        # Re-execute the script using the venv python interpreter
        sys.exit(subprocess.run([python_exe] + sys.argv).returncode)

if __name__ == "__main__" and sys.prefix == sys.base_prefix:
    setup_and_run(require_gui=not is_cli_mode(sys.argv))

if __name__ == "__main__" and is_cli_mode(sys.argv):
    sys.exit(run_cli(sys.argv[1:]))

# --- APPLICATION SECTION ---
try:
    from PySide6.QtWidgets import (QApplication, QMainWindow, QWidget, QVBoxLayout,
                                 QHBoxLayout, QLineEdit, QPushButton, QLabel,
                                 QListWidget, QFileDialog, QProgressBar, QTextEdit,
                                 QCheckBox, QGroupBox)
    from PySide6.QtCore import Qt, QThread, Signal, QTimer
except ImportError:
    pass

class Worker(QThread):
    """Handles all long-running ADB and Network tasks off the main GUI thread."""
    log_signal = Signal(str)
    status_signal = Signal(str)
    progress_signal = Signal(int)
    finished_signal = Signal(bool)
    attached_devices_signal = Signal(list)
    devices_found_signal = Signal(list)
    tested_devices_signal = Signal(list)
    package_inventory_signal = Signal(list)
    running_apps_signal = Signal(list)

    def __init__(self, task_type, **kwargs):
        super().__init__()
        self.task_type = task_type
        self.kwargs = kwargs

    def run(self):
        if self.task_type == "scan":
            self.scan_network()
        elif self.task_type == "devices":
            self.refresh_known_devices()
        elif self.task_type == "install":
            self.install_apk_direct()
        elif self.task_type == "probe":
            self.probe_device()
        elif self.task_type == "restart_adb":
            self.restart_adb_server()
        elif self.task_type == "test_known":
            self.test_known_connections()
        elif self.task_type == "connect":
            self.connect_device()
        elif self.task_type == "running":
            self.refresh_running_apps()
        elif self.task_type == "app_action":
            self.app_action()

    def test_known_connections(self):
        """Pings previously known devices to check availability."""
        devices = self.kwargs.get("devices", [])
        results = []
        def check_ip(ip_port):
            ip = ip_port.split(':')[0]
            port = int(ip_port.split(':')[1]) if ':' in ip_port else 5555
            with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
                s.settimeout(0.5)
                return {"ip": ip_port, "online": s.connect_ex((ip, port)) == 0}

        with ThreadPoolExecutor(max_workers=20) as executor:
            results = list(executor.map(check_ip, devices))

        self.tested_devices_signal.emit(results)
        self.finished_signal.emit(True)

    def run_command(self, cmd, prefix="  > ", timeout=30):
        """Standard wrapper for running subprocesses with log output and timeouts."""
        return run_command_stream(cmd, line_cb=lambda l: self.log_signal.emit(f"{prefix}{l}"), timeout=timeout)

    def restart_adb_server(self):
        """Kills and starts the ADB server."""
        self.status_signal.emit("Restarting ADB...")
        self.log_signal.emit("[System] Restarting ADB server...")
        subprocess.run([ADB_CMD, "kill-server"])
        subprocess.run([ADB_CMD, "start-server"])
        self.status_signal.emit("ADB Reset.")
        self.finished_signal.emit(True)

    def connect_device(self):
        device = self.kwargs.get("device")
        if not device:
            self.log_signal.emit("[Error] No device provided.")
            self.finished_signal.emit(False)
            return
        device = normalize_device(device)
        self.status_signal.emit(f"Connecting to {device}...")
        ok = ensure_device_online(device, log_cb=lambda m: self.log_signal.emit(m), status_cb=lambda s: self.status_signal.emit(s))
        if ok:
            self.log_signal.emit(f"[Connected] {device}")
            self.status_signal.emit("Connected.")
            self.finished_signal.emit(True)
        else:
            self.log_signal.emit(f"[Error] Failed to connect: {device}")
            self.status_signal.emit("Connect failed.")
            self.finished_signal.emit(False)

    def scan_network(self):
        """Scans a subnet for devices with port 5555 open."""
        subnet = self.kwargs.get("subnet")
        port = int(self.kwargs.get("port", 5555))
        self.status_signal.emit(f"Scanning {subnet}...")
        try:
            found = scan_network_sync(
                subnet,
                port=port,
                log_cb=lambda m: self.log_signal.emit(m),
                progress_cb=lambda p: self.progress_signal.emit(p)
            )
            self.devices_found_signal.emit(found)
        except Exception as e:
            self.log_signal.emit(f"[Error] {e}")

        self.progress_signal.emit(100)
        self.finished_signal.emit(True)

    def probe_device(self):
        """Probe installed package inventory + selected APK target version details."""
        device = self.kwargs.get("device")
        apk = self.kwargs.get("apk")
        if not device:
            self.log_signal.emit("[Error] No device selected for probe.")
            self.finished_signal.emit(False)
            return

        device = normalize_device(device)
        target_package = None

        if apk and os.path.exists(apk):
            apk_meta = get_apk_metadata(apk, log_cb=lambda m: self.log_signal.emit(m))
            if apk_meta:
                target_package = apk_meta.get("package")
                self.log_signal.emit(
                    f"[APK] package={apk_meta.get('package')} "
                    f"versionName={apk_meta.get('versionName')} "
                    f"versionCode={apk_meta.get('versionCode')}"
                )
            else:
                self.log_signal.emit("[APK] Could not parse APK metadata (aapt unavailable or parse failure).")

        self.progress_signal.emit(10)
        self.status_signal.emit("Probing device packages...")
        if not ensure_device_online(device, log_cb=lambda m: self.log_signal.emit(m), status_cb=lambda s: self.status_signal.emit(s)):
            self.log_signal.emit(f"[Error] Device not reachable: {device}")
            self.status_signal.emit("Probe failed.")
            self.finished_signal.emit(False)
            return

        result = probe_device_packages(
            device,
            target_package=target_package,
            log_cb=None,
            status_cb=lambda s: self.status_signal.emit(s),
            progress_cb=lambda p: self.progress_signal.emit(p)
        )

        target = result.get("target")
        if target:
            self.log_signal.emit(
                f"[Target] package={target.get('package')} "
                f"versionName={target.get('versionName') or 'N/A'} "
                f"versionCode={target.get('versionCode') or 'N/A'} "
                f"apkPath={target.get('apkPath') or 'N/A'}"
            )

        all_entries = result.get("all", [])
        self.log_signal.emit(f"[Inventory] Installed packages found: {len(all_entries)}")
        for entry in all_entries:
            self.log_signal.emit(
                f"[Pkg] {entry.get('package')} | "
                f"versionName={entry.get('versionName') or 'N/A'} | "
                f"versionCode={entry.get('versionCode') or 'N/A'} | "
                f"apkPath={entry.get('apkPath') or 'N/A'}"
            )
        self.package_inventory_signal.emit(all_entries)

        self.progress_signal.emit(100)
        self.finished_signal.emit(True)

    def refresh_running_apps(self):
        device = self.kwargs.get("device")
        if not device:
            self.log_signal.emit("[Error] No device selected.")
            self.finished_signal.emit(False)
            return
        device = normalize_device(device)
        self.status_signal.emit("Refreshing running apps...")
        if not ensure_device_online(device, log_cb=lambda m: self.log_signal.emit(m), status_cb=lambda s: self.status_signal.emit(s)):
            self.finished_signal.emit(False)
            return
        running = list_running_processes(device, log_cb=lambda m: self.log_signal.emit(m))
        self.running_apps_signal.emit(running)
        self.status_signal.emit(f"Running apps: {len(running)}")
        self.finished_signal.emit(True)

    def refresh_known_devices(self):
        """Enumerate attached adb devices and test saved TCP/IP targets that are not attached."""
        self.status_signal.emit("Refreshing devices...")
        attached = list_adb_devices(log_cb=lambda m: self.log_signal.emit(m))
        attached_serials = {entry.get("serial") for entry in attached}
        self.attached_devices_signal.emit(attached)

        recent = self.kwargs.get("recent_devices", []) or []
        missing_recent = []
        for dev in recent:
            norm = normalize_device(dev)
            if not norm or norm in attached_serials or not is_network_device(norm):
                continue
            missing_recent.append(norm)

        if missing_recent:
            self.status_signal.emit("Checking saved network devices...")
            results = []

            def check_ip(ip_port):
                ip = ip_port.split(':')[0]
                port = int(ip_port.split(':')[1]) if ':' in ip_port else 5555
                with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
                    s.settimeout(0.5)
                    return {"ip": ip_port, "online": s.connect_ex((ip, port)) == 0}

            with ThreadPoolExecutor(max_workers=20) as executor:
                results = list(executor.map(check_ip, missing_recent))
            self.tested_devices_signal.emit(results)

        self.status_signal.emit("Device refresh complete.")
        self.finished_signal.emit(True)

    def app_action(self):
        device = self.kwargs.get("device")
        package_name = self.kwargs.get("package")
        action = self.kwargs.get("action")
        if not device or not package_name or not action:
            self.log_signal.emit("[Error] Missing app action inputs.")
            self.finished_signal.emit(False)
            return
        device = normalize_device(device)
        self.status_signal.emit(f"{action.title()} {package_name}...")
        if not ensure_device_online(device, log_cb=lambda m: self.log_signal.emit(m), status_cb=lambda s: self.status_signal.emit(s)):
            self.finished_signal.emit(False)
            return
        ok, details = manage_app(device, package_name, action, log_cb=lambda m: self.log_signal.emit(m))
        if details:
            self.log_signal.emit(f"[App Action] {details}")
        self.finished_signal.emit(ok)

    def install_apk_direct(self):
        """Verifies connection and performs a direct streaming install."""
        device = self.kwargs.get("device")
        apk = self.kwargs.get("apk")
        flags = self.kwargs.get("flags", [])
        device = normalize_device(device) if device else device

        target_package = None
        if apk and os.path.exists(apk):
            apk_meta = get_apk_metadata(apk, log_cb=lambda m: self.log_signal.emit(m))
            if apk_meta:
                target_package = apk_meta.get("package")
                self.log_signal.emit(
                    f"[APK] package={apk_meta.get('package')} "
                    f"versionName={apk_meta.get('versionName')} "
                    f"versionCode={apk_meta.get('versionCode')}"
                )

        if target_package:
            if ensure_device_online(device, log_cb=lambda m: self.log_signal.emit(m), status_cb=lambda s: self.status_signal.emit(s)):
                probe = probe_device_packages(
                    device,
                    target_package=target_package,
                    log_cb=None,
                    status_cb=lambda s: self.status_signal.emit(s),
                    progress_cb=lambda p: self.progress_signal.emit(min(35, p))
                )
                target = probe.get("target")
                if target:
                    self.log_signal.emit(
                        f"[Before Install] {target.get('package')} "
                        f"versionName={target.get('versionName') or 'N/A'} "
                        f"versionCode={target.get('versionCode') or 'N/A'}"
                    )

        success = install_apk_with_recovery(
            device,
            apk,
            flags,
            log_cb=lambda m: self.log_signal.emit(m),
            status_cb=lambda s: self.status_signal.emit(s),
            progress_cb=lambda p: self.progress_signal.emit(p)
        )
        self.finished_signal.emit(success)

class AdbGui(QMainWindow):
    """The main application window."""
    def __init__(self, gui_opts=None):
        super().__init__()
        self.setWindowTitle("ADB Manager")
        self.setMinimumSize(760, 860)
        self.config = load_config()
        self.gui_opts = gui_opts
        self.worker = None
        self._auto_install_after_probe = False
        self.current_packages = []
        self.init_ui()
        self.apply_dark_theme()
        self.log(f"[System] Using ADB Path: {ADB_CMD}")
        self.load_known_devices()
        self.apply_gui_startup_options()

    def apply_dark_theme(self):
        """Applies consistent dark styling."""
        self.setStyleSheet("""
            QMainWindow, QWidget { background-color: #2b2b2b; color: #ffffff; font-family: 'Segoe UI', sans-serif; }
            QPushButton { background-color: #3c3f41; border: 1px solid #555; padding: 6px; border-radius: 4px; }
            QPushButton:hover { background-color: #484a4c; }
            QLineEdit, QListWidget, QTextEdit { background-color: #1e1e1e; border: 1px solid #555; color: #fff; padding: 5px; }
            QProgressBar { border: 1px solid #555; border-radius: 3px; text-align: center; }
            QProgressBar::chunk { background-color: #3498db; }
            QGroupBox { border: 1px solid #555; border-radius: 4px; margin-top: 15px; font-weight: bold; }
            QGroupBox::title { subcontrol-origin: margin; left: 10px; padding: 0 3px; }
            QCheckBox { spacing: 8px; }
        """)

    def init_ui(self):
        layout = QVBoxLayout()

        # Direct connect row
        connect_row = QHBoxLayout()
        self.device_input = QLineEdit("")
        self.device_input.setPlaceholderText("USB serial, emulator-5554, or 192.168.1.100:5555")
        self.connect_btn = QPushButton("Connect")
        self.connect_btn.clicked.connect(self.start_connect)
        connect_row.addWidget(QLabel("Device:"))
        connect_row.addWidget(self.device_input, 1)
        connect_row.addWidget(self.connect_btn)
        layout.addLayout(connect_row)

        # Subnet / Scan row
        top = QHBoxLayout()
        self.subnet_input = QLineEdit(self.config.get("last_subnet", "192.168.1.0/24"))
        self.refresh_devices_btn = QPushButton("Refresh Devices")
        self.refresh_devices_btn.clicked.connect(self.start_refresh_devices)
        self.scan_btn = QPushButton("Scan")
        self.scan_btn.clicked.connect(self.start_scan)
        self.reset_btn = QPushButton("Restart ADB")
        self.reset_btn.setStyleSheet("color: #e74c3c;")
        self.reset_btn.clicked.connect(self.restart_adb)

        top.addWidget(QLabel("Subnet:"))
        top.addWidget(self.subnet_input)
        top.addWidget(self.refresh_devices_btn)
        top.addWidget(self.scan_btn)
        top.addWidget(self.reset_btn)
        layout.addLayout(top)

        # Device List
        layout.addWidget(QLabel("Attached / Known Devices:"))
        self.device_list = QListWidget()
        self.device_list.itemClicked.connect(self.on_device_selected)
        layout.addWidget(self.device_list)

        # APK Picker
        apk_box = QHBoxLayout()
        self.apk_path = ""
        self.apk_label = QLabel("No APK Selected")
        btn_browse = QPushButton("Browse")
        btn_browse.clicked.connect(self.browse_apk)
        apk_box.addWidget(btn_browse)
        apk_box.addWidget(self.apk_label, 1)
        layout.addLayout(apk_box)

        # Install Flags
        opt_group = QGroupBox("Install Flags")
        opt_layout = QHBoxLayout()
        self.flags = {
            "-r": QCheckBox("-r (Replace)"),
            "-d": QCheckBox("-d (Downgrade)"),
            "-g": QCheckBox("-g (Permissions)"),
            "-t": QCheckBox("-t (Test)")
        }
        self.flags["-r"].setChecked(True)
        for f in self.flags.values(): opt_layout.addWidget(f)
        opt_group.setLayout(opt_layout)
        layout.addWidget(opt_group)

        # Main Action
        self.probe_btn = QPushButton("Probe Device Packages")
        self.probe_btn.setEnabled(False)
        self.probe_btn.clicked.connect(self.start_probe)
        layout.addWidget(self.probe_btn)

        self.install_btn = QPushButton("Install to Device")
        self.install_btn.setEnabled(False)
        self.install_btn.setStyleSheet("height: 50px; font-weight: bold; font-size: 14px;")
        self.install_btn.clicked.connect(self.start_install)
        layout.addWidget(self.install_btn)

        # App manager controls
        app_group = QGroupBox("App Manager")
        app_layout = QVBoxLayout()
        app_btn_row = QHBoxLayout()
        self.refresh_apps_btn = QPushButton("Refresh Apps")
        self.refresh_apps_btn.setEnabled(False)
        self.refresh_apps_btn.clicked.connect(self.start_probe)
        self.refresh_running_btn = QPushButton("Refresh Running")
        self.refresh_running_btn.setEnabled(False)
        self.refresh_running_btn.clicked.connect(self.start_running_refresh)
        app_btn_row.addWidget(self.refresh_apps_btn)
        app_btn_row.addWidget(self.refresh_running_btn)
        app_layout.addLayout(app_btn_row)

        app_lists_row = QHBoxLayout()
        self.pkg_list = QListWidget()
        self.pkg_list.itemClicked.connect(self.sync_package_selection)
        self.pkg_list.setMinimumHeight(180)
        self.running_list = QListWidget()
        self.running_list.itemClicked.connect(self.sync_running_selection)
        self.running_list.setMinimumHeight(180)
        app_lists_row.addWidget(self.pkg_list)
        app_lists_row.addWidget(self.running_list)
        app_layout.addLayout(app_lists_row)

        pkg_row = QHBoxLayout()
        self.package_input = QLineEdit("")
        self.package_input.setPlaceholderText("com.example.app")
        self.package_input.textChanged.connect(lambda _: self.check_ready())
        pkg_row.addWidget(QLabel("Package:"))
        pkg_row.addWidget(self.package_input, 1)
        app_layout.addLayout(pkg_row)

        action_row = QHBoxLayout()
        self.launch_btn = QPushButton("Launch")
        self.launch_btn.setEnabled(False)
        self.launch_btn.clicked.connect(lambda: self.start_app_action("launch"))
        self.stop_btn = QPushButton("Stop")
        self.stop_btn.setEnabled(False)
        self.stop_btn.clicked.connect(lambda: self.start_app_action("stop"))
        self.restart_btn = QPushButton("Restart")
        self.restart_btn.setEnabled(False)
        self.restart_btn.clicked.connect(lambda: self.start_app_action("restart"))
        self.uninstall_btn = QPushButton("Uninstall")
        self.uninstall_btn.setEnabled(False)
        self.uninstall_btn.clicked.connect(lambda: self.start_app_action("uninstall"))
        action_row.addWidget(self.launch_btn)
        action_row.addWidget(self.stop_btn)
        action_row.addWidget(self.restart_btn)
        action_row.addWidget(self.uninstall_btn)
        app_layout.addLayout(action_row)
        app_group.setLayout(app_layout)
        layout.addWidget(app_group)

        # Status & Terminal
        self.status_label = QLabel("Ready")
        self.status_label.setStyleSheet("color: #3498db; font-weight: bold;")
        layout.addWidget(self.status_label)

        self.progress = QProgressBar()
        self.progress.setValue(0)
        layout.addWidget(self.progress)

        self.console = QTextEdit()
        self.console.setReadOnly(True)
        self.console.setStyleSheet("background: #000; color: #0f0; font-family: monospace; font-size: 11px;")
        layout.addWidget(self.console)

        container = QWidget()
        container.setLayout(layout)
        self.setCentralWidget(container)

    def log(self, m):
        self.console.append(m)
        self.console.verticalScrollBar().setValue(self.console.verticalScrollBar().maximum())

    def browse_apk(self):
        f, _ = QFileDialog.getOpenFileName(self, "Select APK", "", "APK Files (*.apk)")
        if f:
            self.apk_path = f
            self.apk_label.setText(os.path.basename(f))
            self.check_ready()

    def apply_gui_startup_options(self):
        """Apply optional GUI startup parameters from command line."""
        opts = self.gui_opts
        if not opts:
            return

        if opts.apk and os.path.exists(opts.apk):
            self.apk_path = opts.apk
            self.apk_label.setText(os.path.basename(opts.apk))
            self.log(f"[GUI] Preloaded APK: {opts.apk}")

        if opts.scan:
            self.subnet_input.setText(opts.scan)
            self.log(f"[GUI] Auto scan queued: {opts.scan}")

        if opts.device:
            self.select_or_add_device(normalize_device(opts.device))
            self.device_input.setText(normalize_device(opts.device))
            self.log(f"[GUI] Preselected device: {normalize_device(opts.device)}")

        def run_startup_actions():
            if opts.scan:
                self.run_when_idle(self.start_scan)
                if opts.device:
                    # Give scan a moment, then ensure requested device is selected.
                    QTimer.singleShot(1200, lambda: self.select_or_add_device(normalize_device(opts.device)))
            if opts.probe:
                if opts.install:
                    self._auto_install_after_probe = True
                QTimer.singleShot(1600, lambda: self.run_when_idle(self.start_probe))
            elif opts.install:
                QTimer.singleShot(2000, lambda: self.run_when_idle(self.start_install))

        if opts.scan or opts.probe or opts.install:
            QTimer.singleShot(250, run_startup_actions)

    def run_when_idle(self, action, retries=80, delay_ms=250):
        if self.worker and self.worker.isRunning():
            if retries <= 0:
                self.log("[System] Timed out waiting for current task to finish.")
                return
            QTimer.singleShot(delay_ms, lambda: self.run_when_idle(action, retries - 1, delay_ms))
            return
        action()

    def extract_device_serial(self, label):
        return (label or "").split(" (", 1)[0].strip()

    def build_device_label(self, serial, status=None, transport=None, model=None, source=None):
        parts = []
        if transport:
            parts.append(transport)
        if status:
            parts.append(status)
        if model:
            parts.append(model)
        if source:
            parts.append(source)
        if parts:
            return f"{serial} ({' | '.join(parts)})"
        return serial

    def upsert_device_item(self, serial, status=None, transport=None, model=None, source=None, select=False):
        serial = normalize_device(serial)
        if not serial:
            return
        label = self.build_device_label(serial, status=status, transport=transport, model=model, source=source)
        for i in range(self.device_list.count()):
            item = self.device_list.item(i)
            if self.extract_device_serial(item.text()) == serial:
                item.setText(label)
                if select:
                    self.device_list.setCurrentItem(item)
                return
        self.device_list.addItem(label)
        if select:
            self.device_list.setCurrentRow(self.device_list.count() - 1)

    def select_or_add_device(self, device):
        """Select an existing device row by prefix or add a manual row."""
        device = normalize_device(device)
        if not device:
            return
        for i in range(self.device_list.count()):
            item = self.device_list.item(i)
            if self.extract_device_serial(item.text()) == device:
                self.device_list.setCurrentItem(item)
                self.device_input.setText(device)
                self.check_ready()
                return
        self.upsert_device_item(device, status="Manual", transport="Target", source="Manual", select=True)
        self.device_input.setText(device)
        self.check_ready()

    def get_selected_device(self):
        raw = self.device_input.text().strip()
        if raw:
            return normalize_device(raw)
        if self.device_list.currentItem():
            return normalize_device(self.extract_device_serial(self.device_list.currentItem().text()))
        return ""

    def sync_package_selection(self):
        item = self.pkg_list.currentItem()
        if item:
            self.package_input.setText(item.text().split(' ')[0])
        self.check_ready()

    def on_device_selected(self):
        item = self.device_list.currentItem()
        if item:
            self.device_input.setText(self.extract_device_serial(item.text()))
        self.check_ready()

    def sync_running_selection(self):
        item = self.running_list.currentItem()
        if item:
            self.package_input.setText(item.text().strip())
        self.check_ready()

    def check_ready(self):
        has_device = bool(self.get_selected_device())
        self.probe_btn.setEnabled(has_device)
        self.install_btn.setEnabled(bool(self.apk_path and has_device))
        self.refresh_apps_btn.setEnabled(has_device)
        self.refresh_running_btn.setEnabled(has_device)
        has_pkg = bool(self.package_input.text().strip())
        self.launch_btn.setEnabled(has_device and has_pkg)
        self.stop_btn.setEnabled(has_device and has_pkg)
        self.restart_btn.setEnabled(has_device and has_pkg)
        self.uninstall_btn.setEnabled(has_device and has_pkg)

    def load_known_devices(self):
        self.start_refresh_devices()

    def start_refresh_devices(self):
        if self.worker and self.worker.isRunning():
            self.log("[System] Busy: wait for current task to finish.")
            return
        self.worker = Worker("devices", recent_devices=self.config.get("recent_devices", []))
        self.worker.log_signal.connect(self.log)
        self.worker.status_signal.connect(self.status_label.setText)
        self.worker.attached_devices_signal.connect(self.populate_attached_devices)
        self.worker.tested_devices_signal.connect(self.populate_tested)
        self.worker.finished_signal.connect(lambda _: self.check_ready())
        self.worker.start()

    def populate_attached_devices(self, devices):
        for entry in devices or []:
            state = entry.get("state") or "unknown"
            status_map = {
                "device": "Online",
                "offline": "Offline",
                "unauthorized": "Unauthorized",
            }
            self.upsert_device_item(
                entry.get("serial", ""),
                status=status_map.get(state, state.title()),
                transport=entry.get("transport"),
                model=entry.get("model"),
                source="Attached"
            )

    def populate_tested(self, res):
        for r in res:
            self.upsert_device_item(
                r["ip"],
                status="Reachable" if r["online"] else "Offline",
                transport="TCP/IP",
                source="Saved"
            )

    def start_scan(self):
        if self.worker and self.worker.isRunning():
            self.log("[System] Busy: wait for current task to finish.")
            return
        self.scan_btn.setEnabled(False)
        self.probe_btn.setEnabled(False)
        self.install_btn.setEnabled(False)
        self.progress.setValue(0)

        self.worker = Worker("scan", subnet=self.subnet_input.text().strip())
        self.worker.log_signal.connect(self.log)
        self.worker.status_signal.connect(self.status_label.setText)
        self.worker.progress_signal.connect(self.progress.setValue)
        self.worker.devices_found_signal.connect(self.add_devices)
        self.worker.finished_signal.connect(lambda: self.scan_btn.setEnabled(True))
        self.worker.start()

    def start_connect(self):
        if self.worker and self.worker.isRunning():
            self.log("[System] Busy: wait for current task to finish.")
            return
        device = self.get_selected_device()
        if not device:
            self.log("[Error] Enter/select a device first.")
            return
        self.progress.setValue(0)
        self.worker = Worker("connect", device=device)
        self.worker.log_signal.connect(self.log)
        self.worker.status_signal.connect(self.status_label.setText)
        self.worker.progress_signal.connect(self.progress.setValue)
        self.worker.finished_signal.connect(self.on_connect_finished)
        self.worker.start()

    def on_connect_finished(self, ok):
        self.check_ready()
        if ok:
            target = self.get_selected_device()
            self.upsert_device_item(
                target,
                status="Online",
                transport="TCP/IP" if is_network_device(target) else "Local",
                source="Connected",
                select=True
            )
            # Auto probe after a successful connect.
            QTimer.singleShot(150, self.start_probe)

    def add_devices(self, devs):
        for d in devs:
            if d not in self.config["recent_devices"]:
                self.config["recent_devices"].append(d)
            self.upsert_device_item(d, status="Reachable", transport="TCP/IP", source="Scanned")

        self.config["last_subnet"] = self.subnet_input.text().strip()
        save_config(self.config)
        self.check_ready()

    def restart_adb(self):
        if self.worker and self.worker.isRunning():
            self.log("[System] Busy: wait for current task to finish.")
            return
        self.worker = Worker("restart_adb")
        self.worker.log_signal.connect(self.log)
        self.worker.status_signal.connect(self.status_label.setText)
        self.worker.finished_signal.connect(lambda _: self.run_when_idle(self.start_refresh_devices))
        self.worker.start()

    def start_probe(self):
        if self.worker and self.worker.isRunning():
            self.log("[System] Busy: wait for current task to finish.")
            return
        device = self.get_selected_device()
        if not device:
            return
        self.progress.setValue(0)
        self.worker = Worker("probe", device=device, apk=self.apk_path if self.apk_path else None)
        self.worker.log_signal.connect(self.log)
        self.worker.status_signal.connect(self.status_label.setText)
        self.worker.progress_signal.connect(self.progress.setValue)
        self.worker.package_inventory_signal.connect(self.populate_packages)
        self.worker.finished_signal.connect(self.on_probe_finished)
        self.worker.start()

    def on_probe_finished(self, ok):
        self.check_ready()
        if ok and self._auto_install_after_probe:
            self._auto_install_after_probe = False
            QTimer.singleShot(120, lambda: self.run_when_idle(self.start_install))

    def populate_packages(self, packages):
        self.current_packages = packages or []
        self.pkg_list.clear()
        for entry in self.current_packages:
            pkg = entry.get("package", "")
            name = entry.get("versionName") or "N/A"
            code = entry.get("versionCode") or "N/A"
            self.pkg_list.addItem(f"{pkg} | {name} ({code})")

    def start_running_refresh(self):
        if self.worker and self.worker.isRunning():
            self.log("[System] Busy: wait for current task to finish.")
            return
        device = self.get_selected_device()
        if not device:
            return
        self.worker = Worker("running", device=device)
        self.worker.log_signal.connect(self.log)
        self.worker.status_signal.connect(self.status_label.setText)
        self.worker.running_apps_signal.connect(self.populate_running_apps)
        self.worker.finished_signal.connect(lambda _: self.check_ready())
        self.worker.start()

    def populate_running_apps(self, running):
        self.running_list.clear()
        for proc in (running or []):
            self.running_list.addItem(proc)

    def start_app_action(self, action):
        if self.worker and self.worker.isRunning():
            self.log("[System] Busy: wait for current task to finish.")
            return
        device = self.get_selected_device()
        pkg = self.package_input.text().strip()
        if not device or not pkg:
            self.log("[Error] Select a device and package first.")
            return
        self.worker = Worker("app_action", device=device, package=pkg, action=action)
        self.worker.log_signal.connect(self.log)
        self.worker.status_signal.connect(self.status_label.setText)
        self.worker.finished_signal.connect(self.on_app_action_finished)
        self.worker.start()

    def on_app_action_finished(self, ok):
        if ok:
            # Keep manager views fresh.
            QTimer.singleShot(100, self.start_running_refresh)
        self.check_ready()

    def start_install(self):
        if self.worker and self.worker.isRunning():
            self.log("[System] Busy: wait for current task to finish.")
            return
        if not self.get_selected_device() or not self.apk_path:
            self.check_ready()
            return
        self.install_btn.setEnabled(False)
        self.progress.setValue(0)
        self.console.clear()

        # Extract IP from list item (format: "IP:Port (Online)")
        device = self.get_selected_device()
        active_flags = [f for f, cb in self.flags.items() if cb.isChecked()]

        self.worker = Worker("install", device=device, apk=self.apk_path, flags=active_flags)
        self.worker.log_signal.connect(self.log)
        self.worker.status_signal.connect(self.status_label.setText)
        self.worker.progress_signal.connect(self.progress.setValue)
        self.worker.finished_signal.connect(lambda _: self.check_ready())
        self.worker.start()

    def closeEvent(self, event):
        if self.worker and self.worker.isRunning():
            self.log("[System] Waiting for active task to stop...")
            self.worker.requestInterruption()
            self.worker.wait(3000)
            if self.worker.isRunning():
                self.worker.terminate()
                self.worker.wait(1000)
        super().closeEvent(event)

if __name__ == "__main__":
    gui_opts = None
    if len(sys.argv) > 1 and sys.argv[1] == "gui":
        gui_opts = parse_gui_args(sys.argv[2:])
        del sys.argv[1]
    else:
        gui_opts = parse_gui_args(sys.argv[1:])
    # Keep QApplication argv clean from our custom automation flags.
    sys.argv = [sys.argv[0]]
    if "QApplication" not in globals():
        print("PySide6 is required for GUI mode. Run CLI commands or install PySide6.")
        sys.exit(1)
    app = QApplication(sys.argv)
    w = AdbGui(gui_opts=gui_opts)
    w.show()
    sys.exit(app.exec())
