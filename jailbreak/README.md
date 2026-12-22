# Frameo Jailbreak Toolkit

Tools for jailbreaking Frameo digital photo frames based on Rockchip RK3126 (Android 6.0.1).

Tested on: **ZN-DP1002** (SSA/Frameo), but should work on most RK3126-based Frameo frames.

## What the jailbreak does

- Enables persistent ADB access over USB and WiFi (port 5555)
- Grants root shell access via `su`
- Sets `ro.secure=0`, `ro.debuggable=1`, `ro.adb.secure=0`, `ro.build.type=userdebug`
- Pre-authorizes your computer's ADB key (no manual approval on the frame needed)
- Optionally installs an emergency launcher as a system app

## Tools

### 1. `frameo_jailbreak.py` -- Main Jailbreak Script

Single-file Python 3 script that handles the complete jailbreak process.

**Requirements:** Python 3.6+, `adb`, `cpio` (all standard on Linux)

**Quick start:**
```bash
# Auto-detect device and jailbreak
python3 frameo_jailbreak.py

# Specify device manually
python3 frameo_jailbreak.py --device 192.168.1.100:5555

# Backup only (no modifications)
python3 frameo_jailbreak.py --backup-only

# Restore original firmware
python3 frameo_jailbreak.py --restore ./backup_20260416_120000/

# Patch a boot image offline (no device needed)
python3 frameo_jailbreak.py --patch-boot-only boot.img

# Install emergency launcher during jailbreak
python3 frameo_jailbreak.py --launcher-apk emergency_launcher.apk
```

**All options:**
```
--device, -d        ADB serial or IP:PORT (auto-detects if omitted)
--backup-only       Only back up firmware, do not modify anything
--no-backup         Skip backup (dangerous, but faster)
--restore DIR       Restore firmware from a backup directory
--maskrom           Use rkdeveloptool instead of ADB (Mask ROM mode)
--boot-image FILE   Use this boot.img instead of pulling from device
--launcher-apk FILE Install this APK as system launcher
--adb-pubkey FILE   Path to ADB public key (default: ~/.android/adbkey.pub)
--backup-dir DIR    Directory to store backups
--output-dir DIR    Directory for output files
--patch-boot-only   Patch a boot image file offline
--no-color          Disable colored output
```

**How it works internally:**

1. Detects the connected Frameo device via ADB
2. Backs up boot, system, and other critical partitions
3. Pulls the boot image from the device
4. Parses the Android boot image header (ANDROID! magic, kernel/ramdisk/second offsets)
5. Extracts the gzip'd CPIO ramdisk
6. Patches `default.prop` to enable ADB, root, and debug mode
7. Patches `init.rc` to start ADB over WiFi on boot
8. Injects your ADB public key into `/adb_keys` in the ramdisk
9. Repacks the ramdisk (cpio -o -H newc | gzip) and rebuilds boot.img with correct page alignment
10. Flashes the patched boot image via `dd` over ADB
11. Patches `/system/build.prop` with the same properties
12. Pre-authorizes ADB keys in `/data/misc/adb/adb_keys`
13. Reboots and verifies ADB access

### 2. `sd_card_jailbreak/` -- SD Card Jailbreak

For jailbreaking without a computer connected (or with minimal ADB access).

**Files:**
- `prepare_sd_card.sh` -- Run on your computer to set up the SD card
- `jailbreak_payload.sh` -- The actual jailbreak script that runs on the device
- `install_recovery.sh` -- Wrapper for recovery-mode execution

**Usage:**
```bash
# Prepare an SD card
cd sd_card_jailbreak/
./prepare_sd_card.sh /run/media/$USER/SDCARD

# Insert SD card into frame, then via ADB:
adb shell su -c "sh /mnt/external_sd/frameo_jailbreak/jailbreak_payload.sh"
adb reboot
```

See `sd_card_jailbreak/README.md` for the full Mask ROM hardware method.

### 3. `emergency_launcher/` -- Emergency Launcher App

A minimal Android launcher APK that gives you access to essential tools when the Frameo app locks you out.

**Features (12 buttons):**
| Button | Action |
|--------|--------|
| Settings | Opens Android system settings |
| File Manager | Launches ES File Explorer or AOSP file manager |
| Install APK | File picker filtered to .apk, then package installer |
| Terminal | Launches Android Terminal Emulator or Termux |
| On the 8's | Launches com.onthe8s/.MainActivity |
| Frameo | Launches net.frameo.frame |
| ADB WiFi | Shows IP, toggles ADB WiFi on/off with confirmation |
| Reboot | Reboots device (with confirmation dialog) |
| Recovery | Reboots to recovery mode |
| Bootloader | Reboots to Mask ROM / bootloader |
| App Info | Shows system properties, memory, and disk info |
| Wallpaper | Opens wallpaper picker |

**Building:**
```bash
cd emergency_launcher/
# Requires Android SDK with API 23 and build-tools 30.0.3
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

**Installing without building:** If you do not have the Android SDK, push the launcher's source to the device and compile there, or install a pre-built APK via:
```bash
adb install -r emergency_launcher.apk
```

**Design:**
- Dark theme (#1A1A2E background, #00FF88 accent)
- 3-column grid, 80dp button height -- designed for 7-10" touchscreens
- Landscape orientation locked
- Status bar shows device IP, model, serial, and ADB WiFi status
- Targets API 23 (Android 6.0), no AndroidX dependencies
- Uses `su` for root commands (reboot, ADB toggle)

## Prerequisites

**On your computer:**
- Python 3.6 or later
- ADB (Android Debug Bridge) -- `sudo dnf install android-tools` on Fedora
- `cpio` -- should already be installed on most Linux distributions
- `rkdeveloptool` (optional, for Mask ROM mode) -- build from [GitHub](https://github.com/rockchip-linux/rkdeveloptool)

**On the frame:**
- Root access via `su` (most Frameo frames have SuperSU or similar pre-installed)
- ADB must be accessible (USB or WiFi) for the Python script method
- For the Mask ROM method: USB cable and physical access to the PCB button

## RK3126 Partition Layout

The ZN-DP1002 uses eMMC storage with the following partition scheme:

| Partition | Block Device | Purpose |
|-----------|-------------|---------|
| parameter | by-name/parameter | Device config, partition table |
| uboot | by-name/uboot | U-Boot bootloader |
| misc | by-name/misc | Recovery command channel |
| resource | by-name/resource | Boot logo, device tree |
| kernel | by-name/kernel | Linux kernel |
| boot | by-name/boot | Android boot image (kernel + ramdisk) |
| recovery | by-name/recovery | Recovery mode boot image |
| system | by-name/system | Android system partition (ext4) |
| cache | by-name/cache | OTA update cache |
| metadata | by-name/metadata | Encryption metadata |
| userdata | by-name/userdata | User data (/data) |

Block devices are at: `/dev/block/platform/1021c000.rksdmmc/by-name/`

## Boot Image Format

The RK3126 uses the standard Android boot image format:

```
+------------------+  offset 0
| ANDROID! header  |  1 page (16384 bytes on RK3126)
|  - kernel size   |
|  - ramdisk size  |
|  - second size   |
|  - page size     |
+------------------+  page 1
| kernel data      |  ceil(kernel_size / page_size) pages
+------------------+
| ramdisk data     |  ceil(ramdisk_size / page_size) pages
| (gzip'd cpio)    |
+------------------+
| second stage     |  ceil(second_size / page_size) pages
| (optional)       |
+------------------+
```

Key details for RK3126:
- Page size: 16384 (0x4000) bytes
- Ramdisk is a gzip-compressed CPIO archive
- The "second stage" blob is present and must be preserved

## Troubleshooting

**ADB not detected:**
- Check USB cable (some cables are charge-only)
- Try: `adb kill-server && adb start-server`
- The frame must have USB debugging enabled in developer options, or the boot image must already be patched

**Boot loop after jailbreak:**
- Use the Mask ROM method to flash the original boot.img from your backup
- Hold the PCB button while powering on, then: `rkdeveloptool wl 0x10000 backup/boot.img && rkdeveloptool rd`

**"adbd cannot run as root in production builds":**
- This means `ro.secure=1` in the boot image. The jailbreak patches this.
- Use `adb shell su -c whoami` to verify root via su instead

**System partition read-only:**
- Run: `adb shell su -c "mount -o rw,remount /system"`
- If that fails, the kernel may enforce read-only mounts. Patch the boot image.

**Frame stuck on Frameo app:**
- Install the emergency launcher and set it as default
- Or: `adb shell am start -a android.settings.SETTINGS`
- Or: `adb shell am start -n com.frameomod.launcher/.LauncherActivity`

## Safety

- **Always back up first.** The `--backup-only` mode exists for a reason.
- The original firmware can be restored with `--restore`.
- Worst case: Mask ROM mode always works for recovery (hardware button + rkdeveloptool).
- The boot image patching is non-destructive to the kernel -- only the ramdisk (init scripts and properties) is modified.

## File Structure

```
jailbreak/
  frameo_jailbreak.py         -- Main jailbreak script (Python 3)
  README.md                   -- This file
  sd_card_jailbreak/
    prepare_sd_card.sh        -- SD card preparation script (run on computer)
    jailbreak_payload.sh      -- Jailbreak payload (runs on device)
    install_recovery.sh       -- Recovery mode wrapper
    README.md                 -- SD card method documentation
  emergency_launcher/
    build.gradle              -- Top-level Gradle build
    settings.gradle           -- Gradle settings
    gradle.properties         -- Build properties
    gradle/wrapper/
      gradle-wrapper.properties
    app/
      build.gradle            -- App module build config
      src/main/
        AndroidManifest.xml   -- Manifest (HOME intent filter)
        java/com/frameomod/launcher/
          LauncherActivity.java  -- Main launcher activity
        res/
          values/
            strings.xml       -- App name
            styles.xml        -- Dark Material theme
          drawable/
            ic_launcher.xml   -- Vector icon
```
