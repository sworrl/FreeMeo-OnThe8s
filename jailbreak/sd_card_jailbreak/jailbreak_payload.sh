#!/system/bin/sh
# ============================================================================
# Frameo Jailbreak Payload
# ============================================================================
# This script runs as root on the device to apply the jailbreak patches.
# It is called by the various delivery mechanisms (recovery, install script).
#
# Target: Rockchip RK3126, Android 6.0.1, ZN-DP1002 (Frameo)
# ============================================================================

set -e

LOG_TAG="frameo_jailbreak"
SDCARD="/mnt/sdcard"
EXT_SD="/mnt/external_sd"
PAYLOAD_DIR=""
MARKER="/data/local/tmp/.frameo_jailbroken"

# Find payload directory (could be on internal or external SD)
for candidate in "$EXT_SD/frameo_jailbreak" "$SDCARD/frameo_jailbreak" \
                 "/sdcard/frameo_jailbreak" "/storage/sdcard1/frameo_jailbreak"; do
    if [ -f "$candidate/jailbreak_payload.sh" ]; then
        PAYLOAD_DIR="$candidate"
        break
    fi
done

log() {
    echo "[${LOG_TAG}] $1"
    log -t "$LOG_TAG" "$1" 2>/dev/null || true
}

die() {
    log "FATAL: $1"
    exit 1
}

# ---- Sanity checks ----

log "=== Frameo Jailbreak Payload ==="
log "Date: $(date)"
log "User: $(whoami)"
log "Device: $(getprop ro.product.model) ($(getprop ro.hardware))"

if [ "$(whoami)" != "root" ] && [ "$(id -u)" != "0" ]; then
    log "WARNING: Not running as root. Trying su..."
    if command -v su >/dev/null 2>&1; then
        exec su -c "sh $0 $*"
    fi
    die "Root access required."
fi

# Check if already jailbroken
if [ -f "$MARKER" ]; then
    log "Device already jailbroken (marker exists). Exiting."
    exit 0
fi

# ---- Patch build.prop ----

log "Patching /system/build.prop..."
mount -o rw,remount /system 2>/dev/null || mount -o rw,remount /system /system

if [ ! -f /system/build.prop ]; then
    die "build.prop not found!"
fi

# Backup
cp /system/build.prop /system/build.prop.bak

# Apply property patches
patch_prop() {
    local key="$1"
    local value="$2"
    local file="/system/build.prop"

    if grep -q "^${key}=" "$file"; then
        sed -i "s|^${key}=.*|${key}=${value}|" "$file"
    else
        echo "${key}=${value}" >> "$file"
    fi
    log "  ${key}=${value}"
}

patch_prop "ro.secure" "0"
patch_prop "ro.debuggable" "1"
patch_prop "ro.adb.secure" "0"
patch_prop "ro.build.type" "userdebug"
patch_prop "persist.sys.usb.config" "adb"
patch_prop "service.adb.tcp.port" "5555"

chmod 644 /system/build.prop
chown root:root /system/build.prop

# ---- Pre-authorize ADB keys ----

log "Setting up ADB key authorization..."
mkdir -p /data/misc/adb
if [ -n "$PAYLOAD_DIR" ] && [ -f "$PAYLOAD_DIR/adbkey.pub" ]; then
    cp "$PAYLOAD_DIR/adbkey.pub" /data/misc/adb/adb_keys
    log "  Installed ADB key from SD card."
fi
chmod 640 /data/misc/adb/adb_keys 2>/dev/null
chown system:shell /data/misc/adb/adb_keys 2>/dev/null

# ---- Install launcher APK ----

if [ -n "$PAYLOAD_DIR" ] && [ -f "$PAYLOAD_DIR/emergency_launcher.apk" ]; then
    log "Installing emergency launcher..."
    mkdir -p /system/app/EmergencyLauncher
    cp "$PAYLOAD_DIR/emergency_launcher.apk" /system/app/EmergencyLauncher/EmergencyLauncher.apk
    chmod 644 /system/app/EmergencyLauncher/EmergencyLauncher.apk
    chown root:root /system/app/EmergencyLauncher/EmergencyLauncher.apk
    log "  Emergency launcher installed as system app."
fi

# ---- Enable ADB over WiFi ----

log "Enabling ADB over WiFi (port 5555)..."
setprop service.adb.tcp.port 5555
stop adbd 2>/dev/null
start adbd 2>/dev/null

# ---- Write completion marker ----

echo "jailbroken $(date)" > "$MARKER"
log "Jailbreak marker written."

# Remount system as read-only
mount -o ro,remount /system 2>/dev/null || true

# ---- Create log on SD card ----

if [ -n "$PAYLOAD_DIR" ]; then
    log "SUCCESS" > "$PAYLOAD_DIR/jailbreak_result.txt"
    echo "Jailbreak completed at $(date)" >> "$PAYLOAD_DIR/jailbreak_result.txt"
    echo "Device: $(getprop ro.product.model)" >> "$PAYLOAD_DIR/jailbreak_result.txt"
    echo "Serial: $(getprop ro.serialno)" >> "$PAYLOAD_DIR/jailbreak_result.txt"
fi

log "=== Jailbreak complete! ==="
log "Reboot to apply all changes."
