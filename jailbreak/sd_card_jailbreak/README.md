# Frameo SD Card Jailbreak

Jailbreak a Frameo digital photo frame without a computer connected, using an SD card.

## What it does

The jailbreak payload modifies the device to:

- Enable persistent ADB access (USB and WiFi on port 5555)
- Set `ro.secure=0`, `ro.debuggable=1`, `ro.adb.secure=0`
- Pre-authorize your ADB public key
- Optionally install an emergency launcher APK as a system app

## Preparation

On your computer (Linux/macOS):

```bash
# 1. Insert a FAT32-formatted micro SD card
# 2. Run the preparation script:
./prepare_sd_card.sh /path/to/sd/card

# Or let it auto-detect:
./prepare_sd_card.sh
```

This copies the payload files and your ADB public key to the SD card.

## Method 1: Automatic (if supported)

Some RK3126 devices check for scripts on external storage during boot.

1. Insert the prepared SD card into the Frameo frame
2. Reboot the frame (unplug and re-plug power)
3. Wait 2-3 minutes
4. Remove the SD card
5. Check `frameo_jailbreak/jailbreak_result.txt` on the SD card

If it says "SUCCESS", the jailbreak worked.

## Method 2: Manual via ADB

If the frame already has ADB access (even intermittently):

```bash
# Insert the SD card into the frame, then:
adb shell su -c "sh /mnt/external_sd/frameo_jailbreak/jailbreak_payload.sh"
adb reboot
```

Or if the SD card is mounted at a different path:

```bash
# Find where the SD card is mounted:
adb shell ls /storage/
adb shell ls /mnt/

# Then run with the correct path:
adb shell su -c "sh /storage/sdcard1/frameo_jailbreak/jailbreak_payload.sh"
```

## Method 3: Mask ROM (hardware button)

If the frame has no ADB access and the SD card auto-execute does not work, use the Mask ROM method. This requires opening the frame.

### What you need

- Phillips screwdriver (small)
- USB-C cable connected to your computer
- `rkdeveloptool` installed on your computer
- A patched `boot.img` (create one with `frameo_jailbreak.py --patch-boot-only boot.img`)

### Steps

1. **Unplug the frame** from power completely
2. **Remove the back panel** (4-6 small Phillips screws around the edges)
3. **Find the Mask ROM button** -- a tiny tactile switch near the Rockchip SoC (the largest chip on the board), often labeled "RECOVERY" or unmarked
4. **Hold the button down** with a toothpick or small tool
5. **While holding the button**, plug the USB-C cable into the frame and into your computer
6. **Wait 3 seconds**, then release the button
7. On your computer, verify the device is detected:

```bash
rkdeveloptool ld
# Should show: DevNo=1 Vid=0x2207,Pid=0x310c,LocationID=... Maskrom
```

8. Flash the patched boot image:

```bash
rkdeveloptool wl 0x10000 boot_jailbroken.img
```

9. Reboot:

```bash
rkdeveloptool rd
```

10. Reassemble the frame and plug in power

### Alternative: Full flash via rkdeveloptool

```bash
# Flash boot
rkdeveloptool wl 0x10000 boot_jailbroken.img

# To also flash a modified system image:
rkdeveloptool wl 0x28000 system_patched.img

# Reboot
rkdeveloptool rd
```

## SD Card Contents

After preparation, the SD card should contain:

```
frameo_jailbreak/
  jailbreak_payload.sh    -- The main jailbreak script (runs on device)
  install_recovery.sh     -- Wrapper for recovery mode execution
  adbkey.pub              -- Your ADB public key (auto-copied)
  emergency_launcher.apk  -- Optional launcher APK
  README.txt              -- Quick reference for use at the device
```

## Troubleshooting

**"Device already jailbroken" message:**
Delete `/data/local/tmp/.frameo_jailbroken` on the device and retry.

**SD card not detected by the frame:**
- Make sure the card is FAT32 formatted (not exFAT or NTFS)
- Try a smaller card (8GB or less is most reliable on older Android)
- The SD card slot is usually on the side or bottom edge of the frame

**ADB still not accessible after jailbreak:**
- The build.prop changes require a reboot to take effect
- If WiFi ADB does not work, try USB ADB first
- Check that your computer's ADB key was pre-authorized

**Frame is bricked / boot loops:**
Use the Mask ROM method above to flash the original `boot.img` from your backup.
