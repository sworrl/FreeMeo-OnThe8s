#!/bin/bash
# ============================================================================
# Frameo SD Card Jailbreak — Preparation Script
# ============================================================================
# Run this on your Linux/Mac computer to prepare an SD card for jailbreaking.
#
# Usage: ./prepare_sd_card.sh /path/to/sdcard/mountpoint
#        ./prepare_sd_card.sh   (auto-detects common mount points)
# ============================================================================

set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log() { echo -e "${GREEN}[+]${NC} $1"; }
warn() { echo -e "${YELLOW}[!]${NC} $1"; }
err() { echo -e "${RED}[-]${NC} $1"; }

# --- Find SD card mount point ---
if [ -n "$1" ]; then
    SDCARD="$1"
else
    # Auto-detect common mount points
    for candidate in \
        /run/media/$(whoami)/* \
        /media/$(whoami)/* \
        /mnt/sdcard \
        /Volumes/*; do
        if [ -d "$candidate" ] && mountpoint -q "$candidate" 2>/dev/null; then
            SDCARD="$candidate"
            break
        fi
    done
fi

if [ -z "$SDCARD" ] || [ ! -d "$SDCARD" ]; then
    err "SD card mount point not found."
    echo "Usage: $0 /path/to/sdcard"
    echo ""
    echo "Insert an SD card and provide the mount point."
    echo "Common locations:"
    echo "  Linux:  /run/media/\$(whoami)/SDCARD"
    echo "  macOS:  /Volumes/SDCARD"
    exit 1
fi

log "SD card found at: $SDCARD"

# --- Create jailbreak directory ---
DEST="${SDCARD}/frameo_jailbreak"
mkdir -p "$DEST"

# --- Copy payload files ---
log "Copying jailbreak payload..."
cp "${SCRIPT_DIR}/jailbreak_payload.sh" "$DEST/"
cp "${SCRIPT_DIR}/install_recovery.sh" "$DEST/"

# --- Copy ADB public key if available ---
ADB_KEY="$HOME/.android/adbkey.pub"
if [ -f "$ADB_KEY" ]; then
    cp "$ADB_KEY" "$DEST/adbkey.pub"
    log "ADB public key copied."
else
    warn "No ADB public key found at $ADB_KEY"
    warn "Generate one with: adb keygen ~/.android/adbkey"
    warn "Without this, you will need to authorize ADB manually on the device."
fi

# --- Copy launcher APK if available ---
LAUNCHER_APK="${SCRIPT_DIR}/../emergency_launcher/app/build/outputs/apk/debug/app-debug.apk"
if [ -f "$LAUNCHER_APK" ]; then
    cp "$LAUNCHER_APK" "$DEST/emergency_launcher.apk"
    log "Emergency launcher APK copied."
else
    warn "Emergency launcher APK not found at expected path."
    warn "Build it first, then run this script again, or copy it manually."
fi

# --- Set permissions ---
chmod 755 "$DEST/jailbreak_payload.sh"
chmod 755 "$DEST/install_recovery.sh"

# --- Create a README on the card ---
cat > "$DEST/README.txt" << 'READMEEOF'
FRAMEO JAILBREAK SD CARD
========================

This SD card contains the Frameo jailbreak payload.

AUTOMATIC METHOD (if the device executes SD card scripts):
  1. Insert this SD card into the frame
  2. Reboot the frame
  3. Wait for the jailbreak to complete
  4. Check jailbreak_result.txt for status

MANUAL METHOD (via ADB):
  If the device already has ADB access:
  1. Insert the SD card
  2. Run: adb shell su -c "sh /mnt/external_sd/frameo_jailbreak/jailbreak_payload.sh"
  3. Run: adb reboot

MASK ROM METHOD (no ADB, no SD auto-execute):
  See the main README.md in the jailbreak toolkit.
READMEEOF

log "SD card prepared successfully!"
echo ""
log "Contents of $DEST:"
ls -la "$DEST/"
echo ""
log "Insert the SD card into the Frameo frame and reboot it."
warn "If auto-execution does not work, use the manual ADB method."
