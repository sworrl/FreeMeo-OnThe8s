# Frameo APK Analysis Report (v1.30.13, versionCode 69600)

Package: `net.frameo.frame`
Target SDK: 34 (Android 14), Min SDK: 23 (Android 6)
Decompiled sources: 1215 Java files under `net.frameo`

---

## 1. SECURITY & PRIVACY ANALYSIS

### 1.1 Permissions (AndroidManifest.xml)

**Concerning permissions:**
- `READ_PHONE_STATE` / `READ_PRIVILEGED_PHONE_STATE` - reads IMEI, phone number, SIM state
- `ACCESS_FINE_LOCATION` - GPS-level precision
- `MANAGE_EXTERNAL_STORAGE` - full filesystem access
- `WRITE_SETTINGS` - modify system settings
- `REQUEST_INSTALL_PACKAGES` - can install APKs (used for OTA)
- `ACCESS_ADSERVICES_AD_ID` / `AD_ID` - advertising identifier tracking
- `CHANGE_WIFI_STATE` / `CHANGE_WIFI_MULTICAST_STATE` - WiFi manipulation

**Standard/expected permissions:**
- `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`
- `WRITE_EXTERNAL_STORAGE`, `READ_EXTERNAL_STORAGE`
- `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`
- `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`
- `SET_TIME_ZONE`, `CHANGE_CONFIGURATION`

### 1.2 Network Endpoints

**Frameo-controlled servers:**
- `https://api.frameo.net/` - production API (weather, etc.)
- `https://test.api.frameo.net/` - test API
- `http://licenseserver.frameo.net/v1/` - license validation (cleartext HTTP!)
- `https://update.frameo.net/` / `https://update.frameo.biz/` - OTA updates
- `http://connect.frameo.biz/connectivity_check/` - connectivity check (cleartext HTTP!)
- `https://frameo.net/materials/retail/` - retail demo pack downloads

**SDG relay servers (for photo transfer):**
Singapore: `sdgframeosgp01.frameo.net`, `sdgframeosgp02.frameo.net` (188.166.223.135, 188.166.223.236)
Hong Kong: `hk.sdg.frameo.net`, `sdgframeohk01.frameo.net`, `sdgframeohk02.frameo.net`
San Francisco: `sdgframeosfo01.frameo.net`, `sdgframeosfo02.frameo.net` (138.68.252.201, 198.199.110.111)
Frankfurt: `sdgframeofrankfurt01.frameo.net`, `sdgframeofrankfurt02.frameo.net` (138.68.88.32, 139.59.211.116)
London: `sdgframeolon01.frameo.net` (206.189.125.162)
NYC: `sdgframeonyc01.frameo.net`, `sdgframeonyc02.frameo.net` (165.227.94.237, 45.55.162.16)
Test: `sdgframeofrankfurt03.frameo.net` (159.89.111.124)

**Third-party services:**
- `https://login.microsoftonline.com/` - Outlook calendar OAuth
- `https://graph.microsoft.com/v1.0/` - Outlook calendar API
- `https://oauth2.googleapis.com/` - Google calendar OAuth
- `https://www.googleapis.com/` - Google calendar API
- Firebase Analytics + Crashlytics
- Google ML Kit (face detection)
- Google Play Services (ad ID, measurement)
- `http://localhost/` used as placeholder for S3 backup API base URL

### 1.3 Embedded Secrets

**Found in `resources/res/values/strings.xml`:**
```
frameo_api_client_secret_prod = 0edf656f09bb47018495f2c6078432f2
frameo_api_client_secret_test = 8a626f35250c4aaaace9f65bda4cb340
```

**SDG server public key (in SdgLibFrameClient.h()):**
```
579b1d8476a9fcdef9a3acdea4d3ddd91d9f9c228762a1c08a5b45cff933f015
```

### 1.4 Network Security Config

```xml
<network-security-config>
    <base-config cleartextTrafficPermitted="true">
        <trust-anchors>
            <certificates src="system"/>
            <certificates src="user"/>
        </trust-anchors>
    </base-config>
</network-security-config>
```
**Cleartext traffic is globally permitted.** Both system and user certificates are trusted (enables MITM with installed CA).

### 1.5 Telemetry / Analytics

File: `core/component/telemetry/Analytics.java`
All telemetry flows through `FirebaseReporting.java` -> Firebase Analytics + Crashlytics.

**Data collected and sent to Firebase:**
- `FRAME_ORIENTATION` - landscape/portrait
- `NUMBER_OF_FRIENDS` - paired user count
- `FRIENDS_MAY_SHARE_CODE` - how many friends can share pairing codes
- `MEDIA_VISIBLE` - visible photo count
- `MEDIA_RECEIVED` - total photos ever received
- `MEDIA_IMPORTED` - imported media count
- `IS_SHOWING_COMMENTS` - caption display toggle state
- `LANGUAGE_USED` - language
- `NOTIFICATION_VOLUME` - volume setting
- `PEER_ID` - device peer ID (truncated to 36 chars)
- `LICENCE_BATCH_IDENTIFIER` - license info
- `MODEL_NAME` - device model (`Build.MODEL`)
- `MANUFACTURER` - device manufacturer
- `DEVICE_ID` - unique device UUID
- `UPTIME` - device uptime
- `NUMBER_OF_CLEAN_BOOTS` / `NUMBER_OF_DIRTY_BOOTS` / `NUMBER_OF_APP_RELOADS`
- `RELEASE_CHANNEL` - BETA or PRODUCTION
- `FRAME_MODE` - RETAIL or REGULAR
- `LOCATION_TYPE` - manual location, network location, or none
- `HAS_BATTERY`, `HAS_RTC`
- `STORAGE_SPACE_STATUS` - total disk MB, usage percent
- `WEBVIEW_PACKAGE` / `WEBVIEW_VERSION`
- `has_play_services`, `has_rtc`, `has_battery`, `has_pc_transfer`
- `WIFI_SIGNAL_STRENGTH`, `calculated_wifi_strength`
- Album counts, media counts per album (min/avg/max)

**Events tracked:**
- `adjust_view_shown` - photo adjustment opened
- `calendar_mode_activated` - calendar feature used
- `gallery_album_shown` - album navigation
- `media_visibility_changed` - show/hide photos
- `new_photos_shown` / `new_photos_closed` / `new_photos_skipped` / `new_photos_view`
- `notification_interaction` - notification actions
- `MEDIA_RECEIVED_DURATION` - transfer time, protocol used, peer ID, size
- `SDG_START_CONNECTION` - connection stats
- `FRIEND_REMOVED` - friend unpaired
- `BACKUP_CREATED` - backup events
- `PERMISSION_REQUEST` - permission grant/deny

Analytics can be toggled by user (gated by `f19750b` boolean in FirebaseReporting), but it defaults on and the property names `settings_about_analytics_summary_selected/deselected` and `settings_about_analytics_title` suggest a visible toggle in settings.

### 1.6 Root / System Access

File: `core/component/root/SystemCommandsHelper.java`
- Uses `eu.chainfire.libsuperuser` for root shell commands
- Calls `hwclock` to detect RTC
- Can execute `input keyevent 223` for screen off
- Can read system properties via reflection (`SystemPropertiesReflectionHelper`)
- Can manipulate files in vendor partition

### 1.7 Malware Checker

Directory exists at `core/component/malware/` but MalwareChecker.java was not found (may be obfuscated or an empty stub).

---

## 2. PHOTO VIEWER CODE

### 2.1 Core Classes

**Activity:** `feature/slideshow/ui/AScreenSlidePager.java`
- Main slideshow activity, registered as the home/launcher activity
- Uses `ViewPager2` for horizontal swiping between photos
- Manages auto-slideshow timer, collage mode, captions, reactions, weather overlay
- Implements `ViewPagerTapInterface`, `OnZoomStateChangedListener`, `MediaOrderChangeListener`, `TouchableTransitionController`

**Photo Fragment:** `feature/slideshow/ui/PhotoPageFragment.java`
- Extends `ScreenSlidePageFragment`
- Uses custom `PhotoView` (extends AppCompatImageView) with `PhotoViewAttacher`
- Loads images via Glide with configurable transformations
- Max zoom scale: 3.5x (`photoView.setMaximumScale(3.5f)`)
- Double-tap: opens "adjust view" (crop/position)
- Single tap: toggles menu/UI overlay
- On pause: resets zoom to 1.0x, removes foreground highlight

**Video Fragment:** `feature/slideshow/ui/VideoPageFragment.java`
- Handles video playback via `StateAwareMediaPlayer`
- Uses `TextureView` for video rendering
- Video state machine: IDLE -> PREPARED -> PLAYING -> PAUSED -> STOPPED

### 2.2 PhotoView Gesture System

Files: `feature/slideshow/photo_view/`

**PhotoView.java** - Custom ImageView extending AppCompatImageView:
- Scale types: MIN(1.0), MEDIUM(1.75), MAX(3.0) -- overridable
- Uses Matrix-based rendering (`ScaleType.MATRIX` always set on super)
- Supports: zoom, pan, rotation, fling
- Listener interfaces: OnPhotoTapListener, OnViewTapListener, OnScaleChangedListener, OnSingleFlingListener, OnViewDragListener, OnUserInteractionListener, OnZoomStateChangedListener, OnMatrixChangedListener, OnOutsidePhotoTapListener

**PhotoViewAttacher.java** - Core gesture handling:
- Manages `Matrix` for transformations (separate `f21217r` suppMatrix)
- Scale/translate gestures via `CustomGestureDetector`
- FlingRunnable using `OverScroller` for momentum scrolling
- AccelerateDecelerateInterpolator for zoom animations (200ms default)
- Edge detection for parent ViewPager interaction (`requestDisallowInterceptTouchEvent`)
- Horizontal and vertical scroll direction tracking for edge swiping

**CustomGestureDetector.java** - Multi-touch handler:
- `ScaleGestureDetector` for pinch-to-zoom
- `VelocityTracker` for fling detection
- Touch slop threshold from `ViewConfiguration`
- Handles multi-pointer tracking with active pointer ID management
- Scale factor applied with focus point translation

### 2.3 Photo Transitions

**FadePageTransformer.java** - `ViewPager.PageTransformer` implementation (stripped/empty in decompilation but implements the interface)

**AutoSlideshowDelegate.java** - Auto-advance logic:
- Timer-based photo advancement using `Handler.postDelayed()`
- Transition interval: `LocalData.p().v() * 1000` milliseconds (user-configurable seconds)
- Crossfade animation: 800ms alpha animation on ImageView overlay
- Pre-loads next photo into overlay ImageView before transition
- Handles video pages differently (waits for video completion)
- Supports pause/resume via LocalBroadcast (`LOCAL_BROADCAST_STOP_TIMED_TRANSITION`, `LOCAL_BROADCAST_RESTART_TIMED_TRANSITION`)
- Circular navigation via `CircularViewPagerHandler`

**CircularViewPagerHandler.java** - Makes ViewPager loop infinitely.

### 2.4 Photo Scaling / Fitting

File: `core/utils/media/PhotoLoadHelper.java`

Three background modes for non-filling photos:
1. **BlurredBackgroundTransformation** (default) - Blurred version of photo edges fill background using RenderScript `ScriptIntrinsicBlur` (radius 8.0), with a -10 brightness color matrix
2. **BlackBackgroundTransformation** - Solid black fill
3. **ColoredBackgroundTransformation** - Solid color fill

**FitInsideFrameTransformation** (abstract base):
- Calculates scale to fit photo inside frame: `Math.min(targetW/sourceW, targetH/sourceH)`
- Centers the scaled image
- Applies `ScreenStretchCorrectionHelper` matrix for non-standard aspect ratios

**ScreenCorrectedPositionedCropTransformation**:
- Takes `(centerX, centerY)` crop position (0.0-1.0 range)
- Crops to fill frame, offset by user-adjustable position
- Used when user has manually positioned the crop via adjust view

**RotationTransform** - Applies EXIF-style rotation.

**PaletteTransform** - Extracts dominant color palette for light strip LED sync.

### 2.5 Collage / Grid Layouts

Directory: `feature/collage/`

**CollageMediaElement.java** - Element definition:
- `a(int viewId)` = LANDSCAPE only slot
- `b(int viewId)` = PORTRAIT only slot
- `c(int viewId)` = ANY orientation slot
- Each element has a view ID, orientation constraints, and a capacity field

**CollageLandscapeLayoutDefinitions.java** - Pre-defined collage layouts:
- 2-photo: `collage_fragment_2_landscape` (both ANY)
- 3-photo layouts: three variants (3_1: all ANY; 3_2: landscape/portrait/landscape; 3_3: all portrait)
- 4-photo layouts: three variants with mixed orientation requirements
- 5-photo layouts: three variants with mixed orientation requirements

**CollagePortraitLayoutDefinitions.java** - Mirror for portrait mode.

**CollageLayoutCombinationAlgorithm.java** - Picks best layout based on available photos' orientations.

**CollageHelper.java** - Determines if collage mode is active via `ENABLE_COLLAGE_MODE` preference.

### 2.6 Media Ordering

Directory: `feature/slideshow/logic/media_provider/`

Four ordering modes (all extend `OrderedMediaProviderBase`):
- `MediaByCaptureDateOrder` - sorted by photo capture timestamp
- `MediaByReceivedDate` - sorted by when frame received the photo
- `MediaNewPhotosOrder` - newest first
- `MediaShuffledOrder` - random shuffle

---

## 3. PHOTO NAVIGATION & MENU

### 3.1 Activity Flow

1. `AWaitForDeferredInitCompleted` (LAUNCHER) -> decides setup or slideshow
2. Setup flow: `AChooseLanguage` -> `AChooseWifi` -> `ASetDateAndTime` -> `AEnterNameAndPlace` -> `ACheckForUpdate` -> `ARestoreOptions` -> `AIntro`
3. Main: `AScreenSlidePager` (slideshow with menu)
4. Gallery: `AGallery` (grid view of all photos)
5. Settings: `ASettings` (preferences)
6. Calendar: `ACalendar` (integrated calendar widget)
7. Adjust: `AAdjustMedia` (crop/position tool)
8. New photos: `ANewPhotosSlidePager` (new photo notification slideshow)
9. Sleep: `AScreenOffOverlay` (transparent overlay + `input keyevent 223`)
10. Backup restore: `ARestoreCloudBackup`, `ARestoreSdCardBackup`

### 3.2 Main Menu Structure

File: `feature/slideshow/ui/MainMenu.java`

PopupWindow with these items:
- **Add friend** (`popup_menu_add_friend_container`) - initiate pairing
- **Gallery** (`popup_menu_gallery_container`) - open AGallery
- **Calendar** (`popup_menu_calendar_container`) - open ACalendar
- **Album selector** (`popup_menu_album_selector`) - switch album filter
- **Add to album** (`popup_menu_add_to_album`) - add current photo to album
- **Edit** (`popup_menu_edit`) - open AAdjustMedia
- **React** (`popup_menu_react`) - send emoji reaction
- **Hide** (`popup_menu_hide`) - hide current photo from slideshow
- **Delete** (`popup_menu_delete`) - delete current photo (with confirmation dialog)
- **WiFi** (`popup_menu_wifi`) - WiFi status/connection
- **Battery** (`popup_menu_battery_indicator`) - battery level (if battery present)
- **Settings** (`popup_menu_settings_container`) - open ASettings
- **Power** (`popup_menu_power_container`) - power off dialog

Double-tap on the main content area opens React menu (if photo was received from a friend). Single-tap toggles menu visibility.

In retail mode, only Settings and Power are functional; all others show "not allowed" snackbar.

### 3.3 Photo Organization

**Albums** (`feature/gallery/`):
- `Album` model in Realm database
- `AlbumHelper` for CRUD operations
- `SelectAlbumDialog` - album picker dropdown
- `AddToAlbumDialog` - assign photos to albums
- `GalleryDataManager.SortBy` enum with at least 3 sort modes

**Visibility:**
- Photos can be hidden via `isEnabled` flag
- Hidden photos excluded from slideshow but remain in gallery
- `media_visibility_changed` analytics event tracked

**External storage:**
- `ExtStorageMediaDelegate` handles photos from SD card / USB
- `InternalStorageObserver` (`feature/usb_transfer/`) watches for new USB media
- Import menu available for external storage photos

### 3.4 New Photo Notification

Files: `feature/new_media/`

- `NewPhotosOverlayDelegate` - decides whether to show notification/overlay when new photos arrive
- `ANewPhotosSlidePager` - dedicated activity for viewing new photos
- `NewPhotosFragment` - fragment for individual new photo display
- Options: view now, or skip (both tracked in analytics)
- Notification types: `new_photos_shown`, `new_photos_view`, `new_photos_skipped`, `new_photos_closed`

---

## 4. COMMUNICATION PROTOCOL

### 4.1 Architecture: SDG (Secure Data Gateway)

Frameo uses **Trifork MDG (Mobile Data Gateway)** -- a proprietary P2P relay library developed by Trifork (the Frameo developers).

**Components:**
- `com.trifork.mdglib.MdgLib` - native library (`MdgLibNative`) with JNI bindings
- `SdgLibFrameClient` - frame-side MDG client implementation
- `SDGController` - message dispatch and handling
- `ThreadSafeSDGController` - thread-safe wrapper
- Protocol buffer messages in `net.frameo.protocol.*`

### 4.2 Connection Model

**Hybrid P2P + Relay:**
- Connection types: `ANY`, `LOCAL`, `REMOTE`
- Protocol names: `"framedump"` (remote), `"framedump_local"` (local/LAN)
- Local connections use multicast discovery (hence `CHANGE_WIFI_MULTICAST_STATE` permission)
- Remote connections relayed through SDG servers

**Server selection** (`server_selection/SdgServerGroupProvider`):
- Servers in 5 geographic regions with timezone-based auto-selection
- Each region has 2+ servers with both IPv4 and IPv6 addresses
- User can override server group in settings via `SDG_SERVER_GROUP_OVERRIDE`
- Distance algorithm: `Math.abs(deviceTimezoneHours - serverTimezoneHours)`, wrapping at 12

**Connection parameters:**
- Max message size: 16416 bytes
- Reconnect: 600000ms max, 30000ms increment
- MdgLib uses TLS with a pinned server public key: `579b1d8476a9fcdef9a3acdea4d3ddd91d9f9c228762a1c08a5b45cff933f015`

### 4.3 Protocol Messages (SDGMessage)

Message format: 4-byte magic (15), 4-byte command ID, then protobuf payload.

**Command IDs (decoded from SDGController.j() switch):**
| ID | Name | Direction | Description |
|----|------|-----------|-------------|
| 0 | HEARTBEAT | phone->frame | Keep-alive |
| 1 | GET_INFO | phone->frame | Request frame info |
| 2 | FRAME_INFO | frame->phone | Response with name, placement, screen size, permissions, capabilities |
| 3 | CLIENT_INFO | phone->frame | Friend/client information |
| 4 | MEDIA | phone->frame | Start media transfer (photo metadata) |
| 5 | MEDIA_DATA_SEGMENT | phone->frame | Photo data chunk |
| 6 | ACKNOWLEDGE_RECEIPT | both | Delivery confirmation |
| 7 | GET_PAIRING_CODE | phone->frame | Request OTP for friend sharing |
| 12 | MEDIA_UPDATE | phone->frame | Update caption on existing photo |
| 13 | RESUME_TRANSFER | phone->frame | Resume interrupted transfer |
| 14 | RESUME_TRANSFER_RESPONSE | frame->phone | Bytes already received |
| 15 | INITIATE_BACKUP | phone->frame | Start cloud backup |
| 17 | BACKUP_ENCRYPTION_PASSWORD | frame->phone | Send encryption password |
| 19 | BACKUP_STATUS | frame->phone | Backup progress |
| 22 | RESTORE_STATUS | frame->phone | Restore progress |
| 30 | MULTI_PART_MESSAGE | both | Large message split into chunks |
| 40 | CALENDAR_STATUSES | frame->phone | Calendar sync status |

### 4.4 Photo Transfer Process

1. Phone sends **MEDIA** (cmd 4) with `PBMediaTransfer.Media` protobuf containing: ID, content ID, size, capture date, caption, extra data info
2. Frame creates `SegmentedMediaReceiver`, allocates temp files in storage
3. Phone sends **MEDIA_DATA_SEGMENT** (cmd 5) chunks with raw byte data
4. Frame writes chunks to file, tracks progress (`receivedBytes / totalSize`)
5. When `receivedBytes == totalSize`, completion listener fires
6. If transfer interrupted, phone can send **RESUME_TRANSFER** (cmd 13) to get byte offset, then resume from there
7. Frame sends **ACKNOWLEDGE_RECEIPT** (cmd 6) for segments that request it
8. For messages exceeding 16416 bytes, `SDGMessageCoder` splits into `MultiPartMessage` (cmd 30) segments of 16316 bytes each

**Storage:** Files written to temp directory from `FileStorageHelper.m()`, named by media ID or content ID. Space check via `FileStorageHelper.C()` before accepting.

### 4.5 Encryption

- Transport: MdgLib provides TLS with pinned server certificate
- Backup encryption: `EncryptionStrategySodium` (libsodium via `com.goterl` / Lazysodium)
- Backup passwords: Generated by `DiceWarePasswordGenerator` (passphrase-based)
- AES encryption available in `manufacturer_util/AESCrypt.java` (used for manufacturer utilities)

### 4.6 Pairing

File: `core/component/sdg/PairingManager.java`, `otp/OtpDelegate.java`

- Frame displays OTP code (`OtpTokenView`)
- Phone app enters code to pair
- Paired friends stored in Realm database as `Friend` + `Client` objects
- Each friend has permissions: `SHARE_PAIRING`, `MANAGE_BACKUP`, `VIEW_PHOTOS`, `MANAGE_PHOTOS`, `MANAGE_OWN_CALENDARS`
- Pairing shield API at `otp/PairingShieldApi.java` (anti-abuse rate limiting)

---

## 5. REUSABLE CODE SNIPPETS

### 5.1 ScreenCorrectedPositionedCropTransformation

The crop transformation is clean and portable. Key algorithm from `ScreenCorrectedPositionedCropTransformation.c()`:

```java
// Given source bitmap, target dimensions (i, i2), and crop position (f20067b, c):
if (bitmap.getWidth() * i2 > bitmap.getHeight() * i) {
    // Source is wider -> scale to fill height, offset X by position
    scale = targetH / sourceH;
    offsetX = (targetW - (sourceW * scale)) * positionX;  // positionX = 0.0 to 1.0
    offsetY = 0;
} else {
    // Source is taller -> scale to fill width, offset Y by position
    scale = targetW / sourceW;
    offsetX = 0;
    offsetY = (targetH - (sourceH * scale)) * positionY;
}
matrix.setScale(scale, scale);
matrix.postTranslate(round(offsetX + 0.5), round(offsetY + 0.5));
```

### 5.2 BlurredBackgroundTransformation

Frameo's blurred background effect for non-filling photos:

1. Calculate fit-inside scale: `Math.min(targetW/sourceW, targetH/sourceH)`
2. Determine bars (top/bottom or left/right)
3. Extract edge regions from source bitmap
4. Scale down to ~10% size + 8px padding
5. Apply `ScriptIntrinsicBlur` with radius 8.0
6. Apply darkening color matrix filter: `[-10, -10, -10]` on RGB channels
7. Draw blurred strips, then draw centered scaled original on top

### 5.3 CustomGestureDetector (Multi-touch)

Key pattern for handling pan + pinch simultaneously:

```java
// In onScale callback:
detector.d.a(scaleFactor, focusX, focusY, focusX - prevFocusX, focusY - prevFocusY);
// The last two params allow simultaneous pan while scaling

// In ACTION_MOVE handler:
if (!scaleDetector.isInProgress()) {
    // Only apply pan translation when not actively scaling
    matrix.postTranslate(deltaX, deltaY);
}
```

### 5.4 Photo Preloading with Glide

From `PhotoLoadHelper.d()`:
```java
// Two-pass loading: low-res thumbnail first, then full resolution
RequestBuilder thumbnail = requestManager.load(path)
    .apply(new RequestOptions()
        .sizeMultiplier(0.25f)      // 25% resolution thumbnail
        .diskCacheStrategy(RESOURCE) // cache decoded bitmap
        .transform(multiTransformation)
        .set(GifOptions.DISABLE_ANIMATION, true));

RequestBuilder fullSize = requestManager.load(path)
    .apply(new RequestOptions()
        .transform(multiTransformation)
        .diskCacheStrategy(AUTOMATIC)
        .placeholder(android.R.color.black)
        .set(GifOptions.DISABLE_ANIMATION, true))
    .thumbnail(thumbnail);

fullSize.into(imageView);
```

### 5.5 Fling Physics

From `PhotoViewAttacher.FlingRunnable`:
```java
// Uses Android's OverScroller with constrained bounds
flingRunnable.scroller.fling(
    startX, startY,     // current scroll position
    -velocityX, -velocityY,  // velocity from VelocityTracker
    minX, maxX,         // horizontal bounds based on image rect
    minY, maxY,         // vertical bounds based on image rect
    0, 0                // over-scroll distance (none)
);
```

### 5.6 Slideshow Crossfade Transition

From `AutoSlideshowDelegate.j()`:
```java
// Pre-load next image into overlay ImageView
PhotoLoadHelper.d(glide, media.path(), transformation, overlayImageView, rotation);
// Animate overlay from transparent to opaque over 800ms
overlayImageView.animate()
    .alpha(1.0f)
    .setDuration(800)
    .setListener(new AnimatorListener() {
        onAnimationStart: overlay.setAlpha(0f); overlay.setVisible();
        onAnimationEnd: viewPager.setCurrentItem(nextPos, false); // instant swap under the overlay
    });
```

---

## 6. WEATHER IMPLEMENTATION

### 6.1 Weather API

- Endpoint: `GET /weather/forecast?lat={lat}&lon={lon}`
- Base URL: `https://api.frameo.net/`
- Interface: `FrameoWeatherApi` (Retrofit)
- Response model: `WeatherData` containing `List<WeatherHour>` (hourly forecasts)
- Each `WeatherHour` has: `temp`, `weatherId`, datetime
- Current weather: matched by truncating current UTC time to the hour and finding matching entry
- Data persisted in SharedPreferences as JSON (via Gson)
- `MaintainWeatherDataDelegate` handles periodic refresh

### 6.2 Weather Display

- `ClockAndWeatherView` extends `FrameLayout`, shown on slideshow screen
- Shows: clock, date, current temperature, weather icon
- `WeatherForecastView` shows multi-day forecast
- `WeatherMenu` - popup menu for weather display options
- `ClockTickReceiver` updates time every minute via `ACTION_TIME_TICK` broadcast

---

## 7. KEY ARCHITECTURAL OBSERVATIONS

### 7.1 Data Layer
- **Realm** database for all persistent data (photos, friends, albums, calendar, etc.)
- `ModelDelegate` as the main data access facade
- `RealmHelper` manages Realm instances with proper lifecycle
- `LocalData` (SharedPreferences) for settings
- `NoBackupData` for device-specific state not included in cloud backup

### 7.2 Libraries Used
- **Glide** (Bumptech) - image loading and caching
- **Realm** - local database
- **Retrofit2** - HTTP client
- **OkHttp3** - HTTP transport
- **Protocol Buffers** (Google) - binary serialization for SDG messages
- **Trifork MDG** - proprietary P2P relay (native library)
- **Lazysodium** (libsodium via JNA) - encryption
- **Firebase** (Analytics, Crashlytics, Installations, Sessions)
- **Google ML Kit** - face detection (likely for smart crop/framing)
- **ical4j** - iCalendar parsing
- **ProcessPhoenix** (JakeWharton) - clean app restart
- **TrueTime** (Instacart) - NTP time sync
- **Chainfire libsuperuser** - root shell access

### 7.3 Notable Design Decisions
- ProGuard/R8 heavily obfuscates internal classes (single-letter packages a-z, A-Z)
- Main application classes under `net.frameo.frame` are NOT obfuscated
- Protocol buffer definitions are preserved
- Feature-modular architecture: `feature/slideshow`, `feature/gallery`, `feature/calendar`, `feature/collage`, `feature/weather`, `feature/backup`, etc.
- Clean separation between `core/` (infrastructure) and `feature/` (UI features)
- Uses Kotlin coroutines (`_COROUTINE` package, kotlinx.coroutines) despite source appearing as Java (Kotlin compiled)

---

## FRAMEO PHONE APP (net.frameo.app) — Companion Analysis

**APK Size:** 32MB (base) + 11MB (arm64 native libs)
**Decompiled Classes:** 18,345 Java files

### Architecture
- **SDG Protocol** (Trifork MDG) — same P2P/relay system as the frame app
  - `SDGController.java` — manages connections to frames
  - `SdgLibFrameoClient.java` — protocol client implementation
  - `SdgServerGroup.java` — server selection with geographic distribution

### Photo Sending Flow
- `SendFlowViewModel.java` — orchestrates the photo send process
- `AGalleryPicker.java` — custom gallery picker for selecting photos
- `FrameMediaRepository.java` — manages media items and transfer state
- `MediaDisplayView.java` — preview display before sending
- Photos are selected → cropped/adjusted → sent via SDG protocol to paired frames

### Subscription Model (Frameo Plus)
- `CloudBackupHelper.java` — cloud backup feature (paid)
- Subscription SKU: `frameo_plus_subscription` (Google Play billing)
- Features: cloud backup, calendar integration, video support

### Calendar Integration
- Google Calendar via OAuth2 (`googleapis.com/auth/calendar.readonly`)
- Microsoft Outlook via OAuth2 (`login.microsoftonline.com`)
- Calendar events displayed on the frame alongside photos

### Permissions
| Permission | Purpose |
|-----------|---------|
| INTERNET | Network access for SDG protocol |
| CAMERA | Take photo to send directly |
| CHANGE_WIFI_MULTICAST_STATE | LAN discovery of frames |
| ACCESS_WIFI_STATE | Local network frame detection |
| READ_MEDIA_IMAGES/VIDEO | Photo gallery access |
| FOREGROUND_SERVICE_DATA_SYNC | Background photo transfers |
| BILLING | Frameo Plus subscription |
| C2DM/RECEIVE | Push notifications |

### Security Notes (Phone App)
- Uses same SDG relay servers as frame app
- Google/Microsoft OAuth tokens stored locally
- Firebase analytics present (same as frame app)
- Push notification via GCM/FCM
- No obvious data exfiltration beyond standard analytics
- Calendar data synced to frame — potential privacy concern if frame is shared

### Key Differences from Frame App
- No Realm database — uses standard Android data model
- No RenderScript — photo processing done server-side or with Glide
- Has billing/subscription logic (frame doesn't)
- OAuth integration for calendar providers
- Custom gallery picker instead of system picker

