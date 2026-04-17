# Frameo Frame Jailbreak / App Installation Guide

How to install On the 8s on Frameo digital photo frames without a PC.

## Method 1: USB from PC (Most Reliable)

**Requirements:** Computer with ADB installed, USB cable

```bash
# 1. Enable ADB on the frame
#    Settings → About → tap "Build Number" 7 times → Developer Options → USB Debugging ON

# 2. Connect USB and install
adb install onthe8s-v0.5.0.apk

# 3. Set as default launcher
adb shell cmd package set-home-activity com.onthe8s/com.weatherstartv.MainActivity

# 4. Optional: Install Piper TTS for better voice
adb install piper-tts.apk
```

## Method 2: SD Card Sideload (No PC Needed)

**Requirements:** MicroSD card, another Android device or computer to put the APK on the card

### Step 1: Prepare the SD Card
On your phone or any computer:
1. Download `onthe8s-v0.5.0.apk` to the SD card root
2. Also download a file manager APK (e.g., "Cx File Explorer" or "Total Commander" APK)

### Step 2: Enable Unknown Sources on Frame
1. On the Frameo frame: Settings → Security → "Unknown Sources" → Enable
   - If this option is hidden: Settings → About → tap "Build Number" 7 times to unlock Developer Options
   - Then: Developer Options → check "Unknown Sources"

### Step 3: Install File Manager
1. Insert SD card into the frame
2. The Frameo app may show photos from the card — ignore this
3. You need a way to browse files. Options:
   - If the frame has a built-in file manager: open it, navigate to SD card
   - If not: you need ADB for this one step (see Method 3 below)

### Step 4: Install the APK
1. Open the file manager
2. Navigate to the SD card
3. Tap `onthe8s-v0.5.0.apk`
4. Tap "Install"
5. Open the app

## Method 3: Phone via ADB over WiFi (No PC, No SD)

**Requirements:** Android phone with "Bugjaeger" or "ADB OTG" app installed, USB OTG cable

### Option A: USB OTG Cable
1. Install "Bugjaeger" (free) on your phone from Play Store
2. Connect phone to Frameo frame with a USB OTG cable
3. In Bugjaeger: the frame should appear as a device
4. Transfer and install the APK through Bugjaeger

### Option B: ADB over WiFi (if both on same network)
1. On the frame, enable Developer Options + USB Debugging
2. Connect frame to PC just once: `adb tcpip 5555` then unplug
3. Note the frame's IP address (Settings → About → IP Address)
4. On your phone, install "Bugjaeger"
5. Connect via WiFi: enter the frame's IP:5555
6. Install the APK remotely

### Option C: ADB over WiFi (no PC at all)
Some Frameo frames allow enabling "ADB over Network" directly:
1. Developer Options → ADB over Network → ON
2. Note the IP:port shown
3. From your phone with Bugjaeger, connect to that IP:port
4. Install APK

## Method 4: Web-Based Installer (Future)

**Planned:** A web page at `falcontechnix.com/onthe8s/install` that:
1. User opens the URL in the frame's built-in browser (if accessible)
2. Downloads the APK
3. Prompts to install

This requires the frame to have a browser accessible. Most Frameo frames don't expose one, but some do via:
- Settings → About → "Legal Information" → links in the text open a browser
- Or: sending a URL via the Frameo app from a phone (some versions support this)

## Method 5: Python Setup Script (PC, Automated)

```bash
# Download and run the setup script
curl -sL https://falcontechnix.com/onthe8s/setup.sh | bash
```

This script:
1. Detects connected Frameo frames via ADB
2. Downloads the latest APK
3. Installs On the 8s
4. Sets it as the default launcher
5. Optionally installs Piper TTS
6. Configures initial settings

## Post-Installation

### Set as Default Launcher
After installing, press the Home button. Android will ask which launcher to use:
- Select "On the 8s"
- Choose "Always"

If this prompt doesn't appear:
```bash
# Via ADB
adb shell cmd package set-home-activity com.onthe8s/com.weatherstartv.MainActivity
```

### Restore Frameo
To go back to the original Frameo app:
```bash
adb shell cmd package set-home-activity net.frameo.frame/.MainActivity
# Or: uninstall On the 8s
adb uninstall com.onthe8s
```

## Frame Compatibility

| Frame | SoC | RAM | Android | Status |
|-------|-----|-----|---------|--------|
| Frameo 7" (2020) | RK312x | 1GB | 6.0.1 | Tested, works |
| Frameo 10" (2020) | RK312x | 1GB | 6.0.1 | Should work |
| Frameo 7" (2022+) | RK3326 | 1-2GB | 8.1+ | Should work |
| Frameo 10" (2022+) | RK3326 | 2GB | 8.1+ | Should work (better performance) |

## Troubleshooting

**"App not installed"**: Unknown Sources not enabled, or APK architecture mismatch
**Frame won't show Developer Options**: Try long-pressing the "About" or "System" section header
**ADB not detecting frame**: Try a different USB cable (must support data, not charge-only)
**App crashes on launch**: Check logcat: `adb logcat -t 50 | grep -i crash`
