#!/system/bin/sh
# ============================================================================
# Frameo SD Card Auto-Jailbreak — Recovery Install Script
# ============================================================================
# This script is designed for RK3126 devices that check for install scripts
# on external storage during boot or recovery mode.
#
# Rockchip Android 6.0 devices check several locations for update scripts:
#   /sdcard/update.zip
#   /mnt/external_sd/update.zip
#   and sometimes run install scripts from recovery
#
# This script wraps the main jailbreak payload.
# ============================================================================

SCRIPT_DIR="$(dirname "$(readlink -f "$0" 2>/dev/null || echo "$0")")"

# Log to a file on the SD card
exec >> "${SCRIPT_DIR}/install_log.txt" 2>&1

echo "============================================"
echo "Frameo Jailbreak Install Script"
echo "Date: $(date)"
echo "============================================"

# Run the main payload
if [ -f "${SCRIPT_DIR}/jailbreak_payload.sh" ]; then
    sh "${SCRIPT_DIR}/jailbreak_payload.sh"
else
    echo "ERROR: jailbreak_payload.sh not found in ${SCRIPT_DIR}"
    exit 1
fi
