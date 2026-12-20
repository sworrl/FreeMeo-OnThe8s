# Frameo Platform Security & Engineering Analysis

**Subjects:** Frameo Frame App v1.30.13 (versionCode 69600) + Frameo Phone App (companion)
**Packages:** `net.frameo.frame` (frame), `net.frameo.app` (phone)
**Analysis Date:** April 2026
**Decompiled Sources:** 1,215 Java files (frame), 658 Java files (phone)
**Target SDK:** 34 (Android 14), Min SDK: 23 (Android 6)
**Developer:** Frameo ApS (subsidiary of Trifork Group)

---

## Table of Contents

1.  [Executive Summary](#1-executive-summary)
2.  [App Architecture](#2-app-architecture)
3.  [SDG Protocol Deep Dive](#3-sdg-protocol-deep-dive)
4.  [Photo Transfer Flow](#4-photo-transfer-flow)
5.  [Photo Viewer & Gesture System](#5-photo-viewer--gesture-system)
6.  [Collage Layout Engine](#6-collage-layout-engine)
7.  [Security & Privacy Analysis](#7-security--privacy-analysis)
8.  [Frameo Plus Subscription Model](#8-frameo-plus-subscription-model)
9.  [Weather Implementation](#9-weather-implementation)
10. [Telemetry & Analytics](#10-telemetry--analytics)
11. [Code We Can Lift](#11-code-we-can-lift)
12. [Frameo vs On the 8's Feature Comparison](#12-frameo-vs-on-the-8s-feature-comparison)
13. [Key Class Reference](#13-key-class-reference)

---

## 1. Executive Summary

Frameo is a cloud-connected digital photo frame platform consisting of two Android applications
(a frame-side kiosk app and a companion phone app) communicating through a proprietary
peer-to-peer relay protocol called SDG (Secure Data Gateway), built on Trifork's MDG library.
The frame app runs as a home-screen launcher in kiosk mode, receiving photos from paired
phone apps over TLS-wrapped relay connections distributed across six global regions.

The platform's architecture reveals several security concerns -- most critically, cleartext HTTP
for license validation and connectivity checks, hardcoded API secrets in resource files, and
globally permitted cleartext traffic in the network security config. The subscription model
("Frameo Plus") gates cloud backup, calendar integration, and remote photo management behind
a Google Play billing subscription validated server-side.

From an engineering perspective, the codebase is well-structured with clean feature-module
separation (`core/` for infrastructure, `feature/` for UI), uses modern Android libraries
(Glide, Realm, Retrofit, Protocol Buffers), and includes a sophisticated custom photo viewer
with matrix-based gesture handling that would be directly reusable in alternative frame
applications.

---

## 2. App Architecture

### 2.1 Frame App Architecture Diagram

```
+------------------------------------------------------------------+
|                     FRAME APP (net.frameo.frame)                 |
+------------------------------------------------------------------+
|                                                                  |
|  +-----------------------+    +----------------------------+     |
|  |    FEATURE LAYER      |    |     FEATURE LAYER (cont.)  |     |
|  +-----------------------+    +----------------------------+     |
|  | slideshow/            |    | backup/                    |     |
|  |   ui/                 |    |   base/  (ArchiveStrategy) |     |
|  |     AScreenSlidePager |    |   data/  (ArchiveRepo)     |     |
|  |     PhotoPageFragment |    |   logic/ (BackupManager)   |     |
|  |     VideoPageFragment |    |   online/(OnlineArchive)   |     |
|  |     MainMenu          |    |   ui/    (Restore screens) |     |
|  |   photo_view/         |    +----------------------------+     |
|  |     PhotoView         |    | calendar/                  |     |
|  |     PhotoViewAttacher |    |   data/  (CalendarRealm)   |     |
|  |     CustomGestureDetc |    |   logic/ (ical/google/     |     |
|  |   logic/              |    |           outlook parsing)  |     |
|  |     media_provider/   |    |   network/ (OAuth clients) |     |
|  |     AutoSlideshowDlg  |    |   ui/    (ACalendar)       |     |
|  |     CircularViewPager |    +----------------------------+     |
|  +-----------------------+    | weather/                   |     |
|  | gallery/              |    |   data/  (WeatherData)     |     |
|  |   ui/ (AGallery)      |    |   network/(WeatherApi)     |     |
|  |   AlbumHelper         |    |   ClockAndWeatherView      |     |
|  +-----------------------+    +----------------------------+     |
|  | collage/              |    | Other features:            |     |
|  |   layout/ (defns)     |    |   adjust_media/            |     |
|  |   logic/  (algo)      |    |   greeting/                |     |
|  |   ui/     (fragment)  |    |   import_media/            |     |
|  +-----------------------+    |   export_media/            |     |
|  | setting/              |    |   usb_transfer/            |     |
|  |   ui/ (ASettings)     |    |   light_sensor/            |     |
|  | setup/                |    |   light_strip/             |     |
|  |   (AChooseLanguage,   |    |   motion_sensor/           |     |
|  |    AChooseWifi, ...)  |    |   notification/            |     |
|  +-----------------------+    |   reaction/                |     |
|                               |   sleep_schedule/          |     |
|                               +----------------------------+     |
|                                                                  |
|  +------------------------------------------------------------+  |
|  |                      CORE LAYER                             |  |
|  +------------------------------------------------------------+  |
|  | component/                                                  |  |
|  |   sdg/          - SDG protocol client + controller          |  |
|  |   auth/         - Authentication logic                      |  |
|  |   date_time/    - Time management                           |  |
|  |   device_identity/ - Device UUID                            |  |
|  |   device_info/  - Screen size, hardware caps                |  |
|  |   location/     - GPS/network location                      |  |
|  |   malware/      - Malware checker stub                      |  |
|  |   managed_pairing/ - Enterprise pairing                     |  |
|  |   manufacturer_fix/ - OEM bug workarounds                   |  |
|  |   manufacturer_util/ - OEM utility tools                    |  |
|  |   ota/          - Over-the-air update                       |  |
|  |   permission/   - Runtime permission requests               |  |
|  |   provisioning/ - License management                        |  |
|  |   recovery/     - Crash recovery                            |  |
|  |   remote_config/ - Firebase Remote Config                   |  |
|  |   retail_mode/  - Store demo mode                           |  |
|  |   root/         - Root shell access (libsuperuser)          |  |
|  |   service_update/ - Service layer updates                   |  |
|  |   telemetry/    - Firebase Analytics + Crashlytics          |  |
|  |   thumbnail/    - Thumbnail generation                      |  |
|  +------------------------------------------------------------+  |
|  | data/                                                       |  |
|  |   model/ - Realm models (Media, Friend, Client, Album, etc)|  |
|  |   LocalData       - SharedPreferences wrapper               |  |
|  |   NoBackupData    - Device-specific prefs (not backed up)   |  |
|  |   ModelDelegate   - Data access facade                      |  |
|  |   RealmHelper     - Realm lifecycle management              |  |
|  |   MediaRepository - Photo storage + queries                 |  |
|  +------------------------------------------------------------+  |
|  | network/           - OkHttp/Retrofit HTTP client            |  |
|  | threading/          - Thread pool management                |  |
|  | utils/              - FileStorageHelper, PhotoLoadHelper    |  |
|  | ui/                 - PageIndicatorView, shared widgets     |  |
|  +------------------------------------------------------------+  |
|                                                                  |
|  +------------------------------------------------------------+  |
|  |                    NATIVE LIBRARIES                         |  |
|  +------------------------------------------------------------+  |
|  | com.trifork.mdglib  - MDG P2P relay (JNI native)           |  |
|  | com.goterl.lazysodium - libsodium crypto (JNA)             |  |
|  | eu.chainfire.libsuperuser - Root shell                     |  |
|  | RenderScript        - GPU-accelerated image blur            |  |
|  +------------------------------------------------------------+  |
+------------------------------------------------------------------+
```

### 2.2 Phone App Architecture Diagram

```
+------------------------------------------------------------------+
|                    PHONE APP (net.frameo.app)                     |
+------------------------------------------------------------------+
|                                                                  |
|  +----------------------------+  +----------------------------+  |
|  |         UI LAYER           |  |       UI LAYER (cont.)     |  |
|  +----------------------------+  +----------------------------+  |
|  | activities/                |  | sendflow/                  |  |
|  |   AWelcome                 |  |   AAdjustImages            |  |
|  |   AIntro                   |  |   AAdjustVideo             |  |
|  |   ALogin / ACreateAccount  |  |   AAdjustGreeting          |  |
|  |   ADeleteAccount           |  |   AAddRecipients           |  |
|  |   AGalleryPicker           |  |   PreviewFragment          |  |
|  |   AAdministrateFriends     |  |   CaptionFragment          |  |
|  |   AAdministrateFriend      |  |   TrimFragment             |  |
|  |   AFrameMediaGallery       |  |   SendFlowViewModel        |  |
|  |   AFullScreenFrameMedia    |  |   SendFlowState            |  |
|  |   AHistory / AHistoryItem  |  |   SendMediaWrapper         |  |
|  |   ABackup / ABackupList    |  +----------------------------+  |
|  |   ABackupSetup             |  | gallery/                   |  |
|  |   ABackupRestore           |  |   (custom picker, adapter) |  |
|  |   ASubscription            |  | views/                     |  |
|  |   ASubscriptionActive      |  |   MediaDisplayView         |  |
|  |   ASubscriptionWelcome     |  | videotrimmer/              |  |
|  |   ASettings                |  |   (video clip editor)      |  |
|  |   AUserAccount             |  | dialog/                    |  |
|  |   calendar/                |  |   (promo, remote mgmt)     |  |
|  +----------------------------+  +----------------------------+  |
|                                                                  |
|  +------------------------------------------------------------+  |
|  |                       SDG LAYER                             |  |
|  +------------------------------------------------------------+  |
|  | sdg/                                                        |  |
|  |   SdgLibFrameoClient   - MDG client for phone side          |  |
|  |   SDGController        - Message dispatch + connection mgmt |  |
|  |   SDGMessageCoder      - Wire format encoder/decoder        |  |
|  |   SDGMessageHandler    - Inbound message processing         |  |
|  |   MdnsDiscoveryDelegate - LAN frame discovery (_frameo._tcp)|  |
|  |   LocalPeerConnectionInfo - LAN connection details          |  |
|  |   ThreadSafeSDGController - Synchronized wrapper            |  |
|  |   SdgLicence           - Embedded license keys              |  |
|  +------------------------------------------------------------+  |
|                                                                  |
|  +------------------------------------------------------------+  |
|  |                       DATA LAYER                            |  |
|  +------------------------------------------------------------+  |
|  | data/                                                       |  |
|  |   model/ (Friend, CloudBackup, Delivery)                   |  |
|  |   helper/ (RealmHelper, CloudBackupHelper)                  |  |
|  |   cache/ (media caching)                                    |  |
|  |   SessionData           - In-memory session state           |  |
|  |   UserAccountData       - User prefs (subscription, etc.)   |  |
|  |   SubscriptionRepository - Billing state management         |  |
|  |   FriendRepository      - Paired frame CRUD                 |  |
|  |   OnlineBackupRepository - Cloud backup metadata            |  |
|  |   DataRepository        - Central data coordinator          |  |
|  +------------------------------------------------------------+  |
|                                                                  |
|  +------------------------------------------------------------+  |
|  |                       API LAYER                             |  |
|  +------------------------------------------------------------+  |
|  | api/                                                        |  |
|  |   GoogleBillingApi     - Play Store subscription billing    |  |
|  |   UserAuthorizedApi    - Frameo backend API (authenticated) |  |
|  |   account/             - Account management endpoints       |  |
|  |   backup/              - Cloud backup API                   |  |
|  |   config/              - Remote config                      |  |
|  |   push/                - FCM push notification handlers     |  |
|  |   userauth/            - OAuth token management             |  |
|  |   model/ (SubscriptionInfo, SubscriptionClaimRequest)       |  |
|  +------------------------------------------------------------+  |
|                                                                  |
|  +------------------------------------------------------------+  |
|  |                    UTILITIES                                |  |
|  +------------------------------------------------------------+  |
|  | utilities/                                                  |  |
|  |   sending/  - SendMediaService (background transfers)       |  |
|  |   media/    - LocalMedia, LocalPicture models               |  |
|  |   video/    - Video processing helpers                      |  |
|  |   network/  - Connection monitoring                         |  |
|  |   greetings/ - Greeting card templates                      |  |
|  |   history/  - Send history tracking                         |  |
|  |   notifications/ - Push notification handling               |  |
|  |   helpers/  - Misc utility classes                          |  |
|  |   sdgServerSelection/ - Geographic server picker            |  |
|  |   appupdate/ - In-app update prompting                      |  |
|  |   cast/     - Chromecast integration                        |  |
|  |   ImageAnalyzerUtil - ML Kit face detection                 |  |
|  |   GallerySelectionManager - Multi-select state              |  |
|  |   CustomerIOLogger - Customer.io analytics                  |  |
|  +------------------------------------------------------------+  |
+------------------------------------------------------------------+
```

### 2.3 Activity Flow (Frame App)

The frame app operates as a home-screen launcher. When the device boots, the LAUNCHER intent
fires `AWaitForDeferredInitCompleted`, which decides whether to enter the setup wizard or jump
to the main slideshow. The full flow:

```
BOOT / LAUNCHER
      |
      v
AWaitForDeferredInitCompleted
      |
      +-- First boot? -----> Setup Wizard:
      |                       AChooseLanguage
      |                         -> AChooseWifi
      |                           -> ASetDateAndTime
      |                             -> AEnterNameAndPlace
      |                               -> ACheckForUpdate
      |                                 -> ARestoreOptions
      |                                   -> AIntro
      |                                     |
      v                                     v
AScreenSlidePager  <-------------------------+
  (Main slideshow - HOME activity)
      |
      +-- Menu tap ---------> MainMenu (PopupWindow)
      |                         +-- "Gallery"   -> AGallery
      |                         +-- "Calendar"  -> ACalendar
      |                         +-- "Settings"  -> ASettings
      |                         +-- "Add Friend"-> OTP pairing flow
      |                         +-- "Edit"      -> AAdjustMedia
      |                         +-- "Power"     -> Shutdown dialog
      |
      +-- New photo arrives -> ANewPhotosSlidePager
      |
      +-- Sleep schedule ----> AScreenOffOverlay
      |                         (transparent + keyevent 223)
      |
      +-- Backup restore ---> ARestoreCloudBackup
                               ARestoreSdCardBackup
```

### 2.4 Phone App Activity Flow

```
AWelcome (splash)
    |
    +-- New user -------> ACreateAccount / ACreateGuestAccount
    |                       -> AVerifyEmail
    |                         -> AIntro
    |
    +-- Existing user --> ALogin / ARelogin
    |
    v
Main (fragment-based)
    |
    +-- Send photo -----> AGalleryPicker
    |                       -> AAdjustImages (crop/position)
    |                         -> CaptionFragment (add text)
    |                           -> AAddRecipients (choose frames)
    |                             -> SendMediaService (background)
    |
    +-- Manage frames --> AAdministrateFriends
    |                       -> AAdministrateFriend (per-frame)
    |                         -> AFrameMediaGallery
    |                           -> AFullScreenFrameMediaViewer
    |
    +-- Subscription ---> ASubscription
    |                       -> ASubscriptionWelcome
    |                         -> ASubscriptionActive
    |
    +-- Backup ---------> ABackup
    |                       -> ABackupSetup
    |                       -> ABackupList
    |                       -> ABackupRestore
    |
    +-- Settings -------> ASettings
    |                       -> AUserAccount
    |                       -> ADeleteAccount
    |
    +-- History --------> AHistory -> AHistoryItem
```

### 2.5 Libraries Used (Both Apps)

| Library | Frame | Phone | Purpose |
|---------|-------|-------|---------|
| Glide (Bumptech) | Yes | Yes | Image loading, caching, transformations |
| Realm | Yes | Yes | Local database for persistent data |
| Retrofit2 + OkHttp3 | Yes | Yes | HTTP client for API calls |
| Protocol Buffers (Google) | Yes | Yes | Binary serialization for SDG messages |
| Trifork MDG (native) | Yes | Yes | P2P relay protocol (JNI) |
| Lazysodium (libsodium) | Yes | No | Backup encryption (NaCl crypto) |
| Firebase Analytics | Yes | Yes | Usage telemetry |
| Firebase Crashlytics | Yes | Yes | Crash reporting |
| Google ML Kit | Yes | Yes | Face detection for smart crop |
| ical4j | Yes | No | iCalendar parsing |
| ProcessPhoenix | Yes | No | Clean app restart |
| TrueTime (Instacart) | Yes | No | NTP time synchronization |
| Chainfire libsuperuser | Yes | No | Root shell access |
| RenderScript | Yes | No | GPU blur for photo backgrounds |
| Google Play Billing | No | Yes | Subscription purchases |
| Customer.io | No | Yes | Marketing analytics |
| AndroidX Media3 | No | Yes | Video playback/trimming |

---

## 3. SDG Protocol Deep Dive

### 3.1 What Is SDG?

SDG (Secure Data Gateway) is Frameo's name for their deployment of **Trifork MDG (Mobile Data
Gateway)** -- a proprietary peer-to-peer relay library developed by Trifork, the parent company
of Frameo ApS. MDG provides NAT traversal and relay functionality, allowing phone apps to
send photos to frames without requiring port forwarding or direct connectivity.

The frame app's client is `SdgLibFrameClient`, the phone app's is `SdgLibFrameoClient`. Both
extend `MdgLibUserBase` from the native `com.trifork.mdglib` library (JNI).

### 3.2 Protocol Flow Diagram

```
 PHONE APP                    SDG RELAY SERVERS                    FRAME APP
 (net.frameo.app)             (sdg*.frameo.net)                   (net.frameo.frame)
      |                             |                                   |
      |  1. TLS connect             |                                   |
      |  (pinned server key)        |                                   |
      |---------------------------->|                                   |
      |                             |  2. TLS connect                   |
      |                             |  (pinned server key)              |
      |                             |<----------------------------------|
      |                             |                                   |
      |  3. License validation      |                                   |
      |  (peer ID from license)     |                                   |
      |---------------------------->|                                   |
      |                             |  4. License validation            |
      |                             |  (peer ID from license)           |
      |                             |<----------------------------------|
      |                             |                                   |
      |  5. placeCallRemote(peerId, "framedump", timeout=9)             |
      |---------------------------->|                                   |
      |                             |  6. Incoming call notification     |
      |                             |---------------------------------->|
      |                             |                                   |
      |  7. isAllowedToCall(peerId)?|                                   |
      |                             |  checks Friend table in Realm     |
      |                             |<----------------------------------|
      |                             |                                   |
      |  8. Connection established  |                                   |
      |<============================|==================================>|
      |          (P2P relay channel via SDG servers)                     |
      |                                                                 |
      |  9. GET_INFO (cmd 1)                                            |
      |---------------------------------------------------------------->|
      |                                                                 |
      | 10. FRAME_INFO (cmd 2)                                          |
      |  name, placement, screenW, screenH, permissions, capabilities   |
      |<----------------------------------------------------------------|
      |                                                                 |
      | 11. CLIENT_INFO (cmd 3)                                         |
      |  friend name, profile pic, version, platform                    |
      |---------------------------------------------------------------->|
      |                                                                 |
      | 12+ MEDIA / MEDIA_DATA_SEGMENT (cmd 4, 5)                       |
      |  (photo transfer - see Section 4)                               |
      |---------------------------------------------------------------->|
      |                                                                 |
      | Periodic: HEARTBEAT (cmd 0) to keep connection alive            |
      |---------------------------------------------------------------->|
      |                                                                 |

 --- LOCAL NETWORK PATH (alternative) ---

      |  mDNS: _frameo._tcp. service discovery                         |
      |<--------- LAN broadcast ------->|                               |
      |                                                                 |
      |  placeCallLocal(peerId, "framedump_local", host, port, 9)       |
      |---------------------------------------------------------------->|
      |  (direct LAN connection, no relay)                              |
```

### 3.3 Connection Parameters

From `SdgLibFrameClient.h()` and constructor:

```java
// Server public key (pinned TLS certificate)
"579b1d8476a9fcdef9a3acdea4d3ddd91d9f9c228762a1c08a5b45cff933f015"

// Maximum message size per SDG frame
16416 bytes

// Reconnection parameters (set in constructor)
mdgLib.setReconnectParameters(
    MODULE_VERSION,  // initial delay (from MLKit descriptor, repurposed)
    600000,          // max reconnect interval: 10 minutes
    30000            // reconnect increment: 30 seconds
);
```

### 3.4 Server Geographic Distribution

From `SdgServerGroupProvider` constructor -- servers are sorted by timezone distance from the
device using `Math.abs(deviceTZ - serverTZ)` with wrapping at 12 hours:

| Region | TZ Offset | Servers | IPv4 Addresses |
|--------|-----------|---------|----------------|
| Singapore | +7 | sgp01, sgp02 | 188.166.223.135, 188.166.223.236 |
| Hong Kong | +8 | hk (generic), hk01, hk02 | 8.210.196.255, 47.243.80.193 |
| San Francisco | +9/-8 | sfo01, sfo02 | 138.68.252.201, 198.199.110.111 |
| Frankfurt | +1 | frankfurt01, frankfurt02 | 138.68.88.32, 139.59.211.116 |
| London | +1 | lon01 | 206.189.125.162 |
| New York | -4 | nyc01, nyc02 | 165.227.94.237, 45.55.162.16 |
| TEST (dev only) | +12 | frankfurt03 | 159.89.111.124 |
| DEV-FRA0 | +12 | dev-fra0 | 165.22.84.241 |
| DEV-LON0 | +12 | dev-lon0 | 138.68.169.157 |

All production servers have both IPv4 and IPv6 addresses. The San Francisco group appears
twice (TZ +9 and -8) to handle both Pacific and Asian routing. Server selection can be
overridden via `SDG_SERVER_GROUP_OVERRIDE` in SharedPreferences.

### 3.5 Wire Format

From `SDGMessageCoder.a()`:

```
+--------+--------+---------------------------+
| 4 bytes| 4 bytes|        N bytes            |
| Magic  | CmdID  |    Protobuf Payload       |
| (0x0F) |        |                           |
+--------+--------+---------------------------+
  int=15   int      Protocol Buffer message
```

The magic number is always 15 (0x0F). Command IDs map to message types. Payload is a
serialized Protocol Buffer message from the `net.frameo.protocol` package.

For messages exceeding the 16416-byte limit, the message is split into `MultiPartMessage`
(cmd 30) segments of 16316 bytes each (16416 - 8 bytes header - 92 bytes protobuf overhead).
Each segment carries a `messageId` (timestamp), `messageSize`, `dataIndex`, and
`messageData` (ByteString slice).

### 3.6 Protocol Messages

| Cmd | Name | Direction | Protobuf Type | Description |
|-----|------|-----------|---------------|-------------|
| 0 | HEARTBEAT | phone->frame | `PBBasic.Heartbeat` | Keep-alive ping |
| 1 | GET_INFO | phone->frame | `PBBasic.GetInfo` | Request frame metadata |
| 2 | FRAME_INFO | frame->phone | `PBBasic.FrameInfo` | Frame name, placement, screen size, permissions, backup type, capabilities (max video W/H) |
| 3 | CLIENT_INFO | phone->frame | `PBBasic.ClientInfo` | Friend name, profile picture, app version |
| 4 | MEDIA | phone->frame | `PBMediaTransfer.Media` | Begin media transfer: ID, contentId, size, captureDate, caption, extra data list |
| 5 | MEDIA_DATA_SEGMENT | phone->frame | `PBMediaTransfer.MediaDataSegment` | Raw photo/video data chunk |
| 6 | ACKNOWLEDGE_RECEIPT | both | `PBCommon.AcknowledgeReceipt` | Delivery confirmation with acknowledgeId |
| 7 | GET_PAIRING_CODE | phone->frame | `PBBasic.GetPairingCode` | Request OTP code for friend sharing |
| 12 | MEDIA_UPDATE | phone->frame | `PBMediaTransfer.MediaUpdate` | Update caption on existing photo |
| 13 | RESUME_TRANSFER | phone->frame | `PBMediaTransfer.ResumeTransfer` | Resume interrupted transfer |
| 14 | RESUME_TRANSFER_RESPONSE | frame->phone | `PBMediaTransfer.ResumeTransferResponse` | Bytes already received |
| 15 | INITIATE_BACKUP | phone->frame | `PBBackup.InitiateBackup` | Start cloud backup (with frameBackupId) |
| 17 | BACKUP_ENCRYPTION_PASSWORD | frame->phone | `PBBackup.BackupEncryptionPassword` | Send DiceWare passphrase |
| 19 | BACKUP_STATUS | frame->phone | `PBBackup.BackupStatus` | Backup progress/state |
| 22 | RESTORE_STATUS | frame->phone | `PBBackup.RestoreStatus` | Restore progress/state |
| 30 | MULTI_PART_MESSAGE | both | `PBMediaTransfer.MultiPartMessage` | Large message split into segments (messageId, messageSize, dataIndex, messageData) |
| 40 | CALENDAR_STATUSES | frame->phone | `PBCalendar.CalendarStatuses` | Calendar sync state |

### 3.7 Connection Types

Both apps define a `CONNECTION_TYPE` enum:

```java
// From SDGController (both frame and phone):
public static final class CONNECTION_TYPE {
    public static final CONNECTION_TYPE ANY;     // prefer local, fall back to remote
    public static final CONNECTION_TYPE LOCAL;   // LAN only ("framedump_local")
    public static final CONNECTION_TYPE REMOTE;  // relay only ("framedump")
}
```

Protocol string `"framedump_local"` = direct LAN connection (discovered via mDNS
`_frameo._tcp.`). Protocol string `"framedump"` = relayed through SDG servers.

### 3.8 LAN Discovery (Phone App)

The phone app uses Android's `NsdManager` to discover frames on the local network. From
`MdnsDiscoveryDelegate`:

```java
// Service type for mDNS discovery
mdnsDiscoveryDelegate.nsdManager.discoverServices(
    "_frameo._tcp.",  // service type
    1,                // protocol type (NsdManager.PROTOCOL_DNS_SD)
    discoveryListener
);

// On resolution, stores connection info:
new LocalPeerConnectionInfo(serviceName, hostIP, port);

// Then connects directly:
mdgLib.placeCallLocal(peerId, "framedump_local", host, port, 9);
//                                                         ^-- timeout seconds
```

### 3.9 Peer Authorization

When a remote peer attempts to connect, the frame validates them against the Realm database:

```java
// SdgLibFrameClient.j() -- called by MDG library for incoming calls
public final boolean j(String str) {
    boolean[] zArr = {false};
    // Checks if peer ID exists in Friend/Client table
    RealmHelper.b(new a(zArr, 5, str));
    boolean z2 = zArr[0];
    LogHelper.a("SdgLibFrameClient",
        "Is Peer allowed to call? [" + z2 + "] with id: [" + str + "]");
    return z2;
}
```

Only peers whose `peerID` exists in the local `Client` table (linked to a non-archived
`Friend`) are allowed to connect.

---

## 4. Photo Transfer Flow

### 4.1 Sequence Diagram

```
 PHONE APP                                               FRAME APP
     |                                                        |
     |  1. User selects photo(s) in AGalleryPicker            |
     |     -> AAdjustImages (crop/position)                   |
     |     -> CaptionFragment (optional caption)              |
     |     -> AAddRecipients (select target frames)           |
     |                                                        |
     |  2. SendFlowViewModel dispatches to SendMediaService   |
     |     (runs as FOREGROUND_SERVICE_DATA_SYNC)              |
     |                                                        |
     |  3. MEDIA (cmd 4)                                      |
     |  PBMediaTransfer.Media {                                |
     |    id: <unique media ID>                                |
     |    contentId: <content hash, 0 if new>                  |
     |    size: <total bytes>                                  |
     |    captureDate: <timestamp>                             |
     |    caption: <user text>                                 |
     |    extra: [{size: <extra data bytes>}]                  |
     |  }                                                      |
     |-------------------------------------------------------->|
     |                                                        |
     |                    4. Frame creates SegmentedMediaReceiver
     |                       - Allocates temp file at           |
     |                         FileStorageHelper.m()/<mediaId>  |
     |                       - Checks disk: FileStorageHelper.C()
     |                       - If contentId != 0 and file exists,
     |                         resumes from existing bytes      |
     |                       - Sets CompletionListener          |
     |                                                        |
     |  5. MEDIA_DATA_SEGMENT (cmd 5)     [chunk 1]           |
     |  PBMediaTransfer.MediaDataSegment {                     |
     |    data: <up to 16316 bytes>                            |
     |  }                                                      |
     |-------------------------------------------------------->|
     |                    6. Frame appends to temp file         |
     |                       receiver.g += chunk.length         |
     |                       receiver.m += chunk.length         |
     |                                                        |
     |  7. MEDIA_DATA_SEGMENT (cmd 5)     [chunk 2]           |
     |-------------------------------------------------------->|
     |                    8. Append, track progress             |
     |                       ...                               |
     |  N. MEDIA_DATA_SEGMENT (cmd 5)     [final chunk]       |
     |-------------------------------------------------------->|
     |                                                        |
     |                    9. receivedBytes == totalSize         |
     |                       -> CompletionListener.a() fires   |
     |                       -> Media record created in Realm   |
     |                       -> Thumbnail generated             |
     |                       -> NewPhotosOverlayDelegate fires  |
     |                       -> Analytics: MEDIA_RECEIVED_DURATION
     |                                                        |
     |  10. ACKNOWLEDGE_RECEIPT (cmd 6)                        |
     |<--------------------------------------------------------|
     |                                                        |

 --- INTERRUPTED TRANSFER RECOVERY ---

     |  R1. RESUME_TRANSFER (cmd 13)                           |
     |  PBMediaTransfer.ResumeTransfer {                       |
     |    contentId: <same as original>                         |
     |  }                                                      |
     |-------------------------------------------------------->|
     |                                                        |
     |  R2. RESUME_TRANSFER_RESPONSE (cmd 14)                  |
     |  { bytesReceived: <offset to resume from> }             |
     |<--------------------------------------------------------|
     |                                                        |
     |  R3. Continue with MEDIA_DATA_SEGMENT from offset       |
     |-------------------------------------------------------->|
```

### 4.2 SegmentedMediaReceiver (Frame Side)

File: `core/component/sdg/SegmentedMediaReceiver.java`

The receiver manages chunked file writes to temporary storage:

```java
public SegmentedMediaReceiver(PBMediaTransfer.Media media) {
    this.f19686a = media;
    File fileM = FileStorageHelper.m();  // temp directory

    // Use contentId if available (for resume), otherwise mediaId
    String strValueOf = String.valueOf(media.getId());
    if (media.getContentId() != 0) {
        strValueOf = String.valueOf(media.getContentId());
    }

    this.d = new File(fileM, strValueOf);         // main media file
    this.e = new File(fileM, strValueOf + "_extra"); // extra data file

    // If new transfer (contentId == 0), delete any existing files
    if (media.getContentId() == 0) {
        if (this.d.exists()) this.d.delete();
        if (this.e.exists()) this.e.delete();
    }

    // Calculate total expected size (media + extras)
    this.f19688h = media.getSize();
    List<PBMediaTransfer.Media.Extra> extraList = media.getExtraList();
    this.f = this.f19688h + (!extraList.isEmpty()
        ? extraList.get(0).getSize() : 0);

    // Check available disk space
    this.i = !FileStorageHelper.C(totalSize);

    // Track bytes already received (for resume)
    this.g = 0;
    if (this.d.exists()) this.g += (int) this.d.length();
    if (this.e.exists()) this.g += (int) this.e.length();
    this.l = this.g;  // initial offset (for analytics)
}
```

### 4.3 Transfer Analytics

Each completed transfer is logged with detailed metrics:

```java
// From SegmentedMediaReceiver.b()
bundle.putLong("duration", totalDuration);
bundle.putString("protocol_used",
    "framedump_local".equals(protocol) ? "localProtocol" : "remoteProtocol");
bundle.putString("recipient_peer_id", peerId);
bundle.putInt("size_in_bytes", bytesTransferred);
bundle.putInt("total_size_in_bytes", totalSize);
bundle.putInt("bytes_offset_start", resumeOffset);
bundle.putBoolean("sending_completed", wasCompleted);
bundle.putLong("MEDIA_ID", mediaId);
analytics.report(bundle, "MEDIA_RECEIVED_DURATION");
```

### 4.4 Send Flow (Phone Side)

File: `ui/sendflow/SendFlowViewModel.java`

The send flow is orchestrated by `SendFlowViewModel` (extends `ViewModel`), which manages a
`SendFlowState` containing:

- `b` (ArrayList) -- list of `SendMediaWrapper` objects (selected photos)
- `c` (ArrayList) -- list of selected recipients (frames)
- `d` (LocalMedia) -- currently displayed media for preview
- `f10092e` (Delivery.MediaSource) -- source type (gallery, camera, share intent)
- `f` -- current step index in the flow
- `f10093g` -- number of photos sent
- `f10095i` -- send progress percentage
- `j` -- whether sending is complete
- `k`, `l`, `m` -- error/retry counters

The actual transfer is dispatched to `SendMediaService`, which runs as a foreground service
with `FOREGROUND_SERVICE_DATA_SYNC` type, ensuring transfers complete even when the app is
backgrounded. The service uses a thread pool sized to `Runtime.getRuntime().availableProcessors()`.

---

## 5. Photo Viewer & Gesture System

### 5.1 Architecture Overview

The photo viewer is a custom implementation built on three classes in
`feature/slideshow/photo_view/`:

```
PhotoView (extends AppCompatImageView)
    |
    +-- PhotoViewAttacher (OnTouchListener + OnLayoutChangeListener)
    |       |
    |       +-- CustomGestureDetector (pinch/pan handler)
    |       |       |
    |       |       +-- ScaleGestureDetector (Android platform)
    |       |       +-- VelocityTracker (fling velocity)
    |       |
    |       +-- GestureDetector (tap/double-tap/long-press)
    |       +-- AnimatedZoomRunnable (smooth zoom animation)
    |       +-- FlingRunnable (momentum scrolling via OverScroller)
    |
    +-- Scale Types: MIN(1.0), MEDIUM(1.75), MAX(3.0)
    +-- Always uses ScaleType.MATRIX internally
    +-- Zoom animation duration: 200ms (AccelerateDecelerateInterpolator)
```

### 5.2 PhotoView.java

File: `feature/slideshow/photo_view/PhotoView.java`

PhotoView extends `AppCompatImageView` and delegates all gesture handling to
`PhotoViewAttacher`. It always sets the internal `ScaleType` to `MATRIX`, while maintaining
a logical scale type in the attacher for layout calculations:

```java
public class PhotoView extends AppCompatImageView {
    public final PhotoViewAttacher f21201r;
    public ImageView.ScaleType f21202s;  // deferred scale type

    public PhotoView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet, 0);
        this.f21201r = new PhotoViewAttacher(this);
        super.setScaleType(ImageView.ScaleType.MATRIX);  // always MATRIX
        // Apply any pending scale type set before attacher was ready
        ImageView.ScaleType scaleType = this.f21202s;
        if (scaleType != null) {
            setScaleType(scaleType);
            this.f21202s = null;
        }
    }

    @Override
    public void setScaleType(ImageView.ScaleType scaleType) {
        PhotoViewAttacher photoViewAttacher = this.f21201r;
        if (photoViewAttacher == null) {
            this.f21202s = scaleType;  // defer until attacher ready
            return;
        }
        if (scaleType == ImageView.ScaleType.MATRIX) {
            throw new IllegalStateException("Matrix scale type is not supported");
        }
        if (scaleType != photoViewAttacher.R) {
            photoViewAttacher.R = scaleType;
            photoViewAttacher.g();  // recalculate base matrix
        }
    }

    // Key public API:
    public float getScale()        { return f21201r.e(); }
    public float getMinimumScale() { return f21201r.w; }   // default 1.0
    public float getMediumScale()  { return f21201r.x; }   // default 1.75
    public float getMaximumScale() { return f21201r.y; }   // default 3.0

    public void setMaximumScale(float f) {
        Util.a(f21201r.w, f21201r.x, f);  // validates min < med < max
        f21201r.y = f;
    }

    public void setRotationTo(float f)  { /* sets absolute rotation */ }
    public void setRotationBy(float f)  { /* adds incremental rotation */ }
    public void setZoomable(boolean z2) { /* enables/disables zoom */ }
    public void setZoomTransitionDuration(int i) { f21201r.v = i; }
}
```

### 5.3 PhotoViewAttacher.java -- Matrix Architecture

File: `feature/slideshow/photo_view/PhotoViewAttacher.java`

The attacher manages three matrices that compose the final display transform:

```
f21216p (baseMatrix)     -- Fits drawable into view (FIT_CENTER, etc.)
                           Calculated by h(Drawable) on layout changes
                           
f21217r (suppMatrix)     -- User transformations (zoom, pan, rotation)
                           Modified by gesture handlers
                           
q       (drawMatrix)     -- Composite: baseMatrix * suppMatrix
                           Applied to ImageView via setImageMatrix()
                           Calculated by d() = baseMatrix.postConcat(suppMatrix)
```

Scale calculation extracts the current zoom level from the supplementary matrix:

```java
// e() -- getCurrentScale
public final float e() {
    Matrix matrix = this.f21217r;   // suppMatrix
    float[] fArr = this.t;          // 9-element float array
    matrix.getValues(fArr);
    float fPow = (float) Math.pow(fArr[0], 2.0d);   // MSCALE_X^2
    matrix.getValues(fArr);
    return (float) Math.sqrt(fPow + ((float) Math.pow(fArr[3], 2.0d)));
    //                                                 MSKEW_Y^2
    // This handles rotation: scale = sqrt(scaleX^2 + skewY^2)
}
```

### 5.4 Double-Tap Zoom Cycle

The double-tap handler cycles through three zoom levels:

```
current < MEDIUM (1.75x)  -->  zoom to MEDIUM
MEDIUM <= current < MAX   -->  zoom to MAX (3.0x)
current >= MAX             -->  zoom to MIN (1.0x, reset)
```

From the decompiled smali (AnonymousClass3.onDoubleTap):
```
if (currentScale < mediumScale) {
    animateZoom(mediumScale, touchX, touchY);
} else if (currentScale >= mediumScale && currentScale < maxScale) {
    animateZoom(maxScale, touchX, touchY);
} else {
    animateZoom(minScale, touchX, touchY);  // reset
}
```

### 5.5 AnimatedZoomRunnable

Smooth zoom transitions use a posted `Runnable` with `AccelerateDecelerateInterpolator`:

```java
public class AnimatedZoomRunnable implements Runnable {
    public final float o;            // target X (focus point)
    public final float f21224p;      // target Y (focus point)
    public final long q;             // start timestamp
    public final float f21225r;      // start scale
    public final float f21226s;      // end scale

    @Override
    public final void run() {
        // Calculate progress: clamped to [0, 1]
        float interpolation = attacher.u.getInterpolation(
            Math.min(1.0f,
                ((System.currentTimeMillis() - this.q) * 1.0f) / attacher.v));
                //                                        ^-- 200ms duration

        // Linear interpolation: lerp(endScale, startScale, t, startScale)
        float delta = lerp(endScale, startScale, interpolation, startScale)
                      / attacher.e();  // divide by current to get ratio

        // Apply incremental scale at focus point
        attacher.S.a(delta, this.o, this.f21224p, 0.0f, 0.0f);

        if (interpolation < 1.0f) {
            attacher.o.postOnAnimation(this);  // continue animation
        }
    }
}
```

### 5.6 FlingRunnable (Momentum Scrolling)

```java
public class FlingRunnable implements Runnable {
    public final OverScroller o;
    public int f21227p;  // previous X
    public int q;        // previous Y

    @Override
    public final void run() {
        OverScroller scroller = this.o;
        if (!scroller.isFinished() && scroller.computeScrollOffset()) {
            int currX = scroller.getCurrX();
            int currY = scroller.getCurrY();
            // Apply delta translation to suppMatrix
            attacher.f21217r.postTranslate(
                this.f21227p - currX,
                this.q - currY
            );
            attacher.a();  // recalculate and apply matrix
            this.f21227p = currX;
            this.q = currY;
            attacher.o.postOnAnimation(this);  // continue
        }
    }
}
```

Fling is initiated in `CustomGestureDetector.a()` (ACTION_UP handler) when velocity exceeds
`ViewConfiguration.getScaledMinimumFlingVelocity()`. The `OverScroller.fling()` call is
constrained to the image bounds to prevent flinging beyond the photo edges.

### 5.7 CustomGestureDetector.java -- Simultaneous Pan+Pinch

File: `feature/slideshow/photo_view/CustomGestureDetector.java`

The key design pattern is that scaling and panning happen simultaneously during pinch gestures.
The `onScale` callback passes both the scale factor AND the focus point delta:

```java
// ScaleGestureDetector.OnScaleGestureListener.onScale:
public final boolean onScale(ScaleGestureDetector detector) {
    float scaleFactor = detector.getScaleFactor();
    if (Float.isNaN(scaleFactor) || Float.isInfinite(scaleFactor)) {
        return false;
    }
    // Pass scale + focus delta (enables pan during pinch)
    CustomGestureDetector.this.d.a(
        scaleFactor,
        detector.getFocusX(),
        detector.getFocusY(),
        detector.getFocusX() - this.prevFocusX,  // deltaX
        detector.getFocusY() - this.prevFocusY   // deltaY
    );
    this.prevFocusX = detector.getFocusX();
    this.prevFocusY = detector.getFocusY();
    return true;
}
```

When NOT scaling, regular pan translation is applied:

```java
// ACTION_MOVE handler (when ScaleGestureDetector is not in progress):
if (!attacher.f21205C.f21196a.isInProgress()) {
    // Notify drag listener
    if (onViewDragListener != null) onViewDragListener.a();
    // Apply translation to suppMatrix
    attacher.f21217r.postTranslate(deltaX, deltaY);
    attacher.a();  // recalculate

    // Edge detection: allow parent ViewPager to intercept
    if (allowParentIntercept && !isScaling && !isBlockingParent) {
        if (atLeftEdge && deltaX >= 1.0f ||
            atRightEdge && deltaX <= -1.0f ||
            atTopEdge && deltaY >= 1.0f ||
            atBottomEdge && deltaY <= -1.0f) {
            parent.requestDisallowInterceptTouchEvent(false);  // let parent scroll
        }
    }
}
```

### 5.8 Listener Interfaces

```java
// All defined in feature/slideshow/photo_view/:
OnPhotoTapListener          // tap inside the photo drawable bounds
OnOutsidePhotoTapListener   // tap outside the photo (in letterbox/pillarbox)
OnViewTapListener            // tap anywhere on the view
OnScaleChangedListener       // zoom level changed
OnSingleFlingListener        // single-finger fling at 1x zoom
OnViewDragListener           // drag/pan events
OnUserInteractionListener    // any user touch
OnZoomStateChangedListener   // zoomed in/out state change
OnMatrixChangedListener      // display matrix updated
```

---

## 6. Collage Layout Engine

### 6.1 Overview

Frameo supports displaying 2-6 photos simultaneously in a grid collage. The layout system uses
pre-defined XML layouts with orientation-aware slot assignments and a combinatorial algorithm
to find the best layout for a given set of photos.

### 6.2 CollageMediaElement -- Slot Definitions

File: `feature/collage/layout/CollageMediaElement.java`

Each slot in a collage layout has an orientation constraint:

```java
public class CollageMediaElement {
    public final int f20667a;               // view ID (R.id.collage_fragment_*_item_N)
    public final MediaOrientation[] f20668b; // accepted orientations
    public final int c;                     // capacity (0 = any, 1 = specific)

    // Factory methods:
    static CollageMediaElement a(int id)  // LANDSCAPE only (capacity=1)
        -> new CollageMediaElement(id, 1, MediaOrientation.LANDSCAPE);

    static CollageMediaElement b(int id)  // PORTRAIT only (capacity=1)
        -> new CollageMediaElement(id, 1, MediaOrientation.PORTRAIT);

    static CollageMediaElement c(int id)  // ANY orientation (capacity=0)
        -> new CollageMediaElement(id, 0, MediaOrientation.LANDSCAPE,
                                          MediaOrientation.PORTRAIT);
}
```

### 6.3 Landscape Layout Grid (14 layouts total)

File: `feature/collage/layout/CollageLandscapeLayoutDefinitions.java`

```
 2-PHOTO LAYOUT (1 variant):
 +---------------------------+
 |  collage_2_landscape      |
 +-------------+-------------+
 |    ANY      |    ANY      |
 |   item_0    |   item_1    |
 +-------------+-------------+

 3-PHOTO LAYOUTS (3 variants):
 +---------------------------+    +---------------------------+    +---------------------------+
 |  collage_3_1_landscape    |    |  collage_3_2_landscape    |    |  collage_3_3_landscape    |
 +--------+--------+--------+    +---------+---------+-------+    +--------+--------+--------+
 |  ANY   |  ANY   |  ANY   |    | LANDSC  | PORTR   |LANDSC |    | PORTR  | PORTR  | PORTR  |
 | item_0 | item_1 | item_2 |    | item_0  | item_1  |item_2 |    | item_0 | item_1 | item_2 |
 +--------+--------+--------+    +---------+---------+-------+    +--------+--------+--------+

 4-PHOTO LAYOUTS (3 variants):
 +---------------------------+    +---------------------------+    +---------------------------+
 |  collage_4_1_landscape    |    |  collage_4_2_landscape    |    |  collage_4_3_landscape    |
 +-------+------+------+----+    +------+------+------+------+    +------+------+------+------+
 |LANDSC | ANY  | ANY  |LAND|    |PORTR | ANY  |PORTR | ANY  |    | ANY  | ANY  | ANY  | ANY  |
 |item_0 |item_1|item_2|it_3|    |itm_0 |itm_1 |itm_2 |itm_3|    |itm_0 |itm_1 |itm_2 |itm_3|
 +-------+------+------+----+    +------+------+------+------+    +------+------+------+------+

 5-PHOTO LAYOUTS (4 variants):
 +---------------------------+    +---------------------------+
 |  collage_5_1_landscape    |    |  collage_5_2_landscape    |
 +-----+-----+-----+--+-----+    +-----+-----+-----+--+-----+
 | ANY | ANY | ANY |AN| ANY  |    |PORT | ANY |PORT |AN| ANY  |
 |it_0 |it_1 |it_2 |3 |it_4  |    |it_0 |it_1 |it_2 |3 |it_4  |
 +-----+-----+-----+--+-----+    +-----+-----+-----+--+-----+

 +---------------------------+    +---------------------------+
 |  collage_5_3_landscape    |    |  collage_5_4_landscape    |
 +-----+-----+-----+--+-----+    +-----+-----+-----+--+-----+
 |LAND | ANY |LAND |AN|LAND  |    | ANY | ANY |PORT |AN| ANY  |
 |it_0 |it_1 |it_2 |3 |it_4  |    |it_0 |it_1 |it_2 |3 |it_4  |
 +-----+-----+-----+--+-----+    +-----+-----+-----+--+-----+

 6-PHOTO LAYOUTS (3 variants):
 +---------------------------+    +---------------------------+    +---------------------------+
 |  collage_6_1_landscape    |    |  collage_6_2_landscape    |    |  collage_6_3_landscape    |
 +----+----+----+----+--+----+    +----+----+----+----+--+----+    +----+----+----+----+--+----+
 |PRT |ANY |PRT |ANY |PR|ANY |    |PRT |PRT |ANY |ANY |PR|PRT |    |ANY |ANY |ANY |ANY |AN|ANY |
 |it0 |it1 |it2 |it3 |4 |it5 |    |it0 |it1 |it2 |it3 |4 |it5 |    |it0 |it1 |it2 |it3 |4 |it5 |
 +----+----+----+----+--+----+    +----+----+----+----+--+----+    +----+----+----+----+--+----+
```

Portrait layouts (`CollagePortraitLayoutDefinitions.java`) mirror these with rotated
constraints.

### 6.4 Layout Selection Algorithm

File: `feature/collage/layout/CollageLayoutCombinationAlgorithm.java`

The algorithm uses recursive enumeration to find all valid layout-to-photo assignments:

```java
public static List a(CollageLayoutCombination combination,
                     List assignments, List elements, int index) {
    // Base case: all elements assigned
    if (index == elements.size()) {
        return List.of(new Pair(combination, assignments));
    }

    ArrayList results = new ArrayList();
    CollageMediaElement element = elements.get(index);

    // Try each accepted orientation for this slot
    for (MediaOrientation orientation : element.f20668b) {
        ArrayList newAssignments = new ArrayList(assignments);
        newAssignments.add(
            new MediaOrientationWithContainerId(element.f20667a, orientation));

        // Build new combination state
        CollageLayoutCombinationBuilder builder = new Builder();
        builder.landscapeCount = combination.landscapeCount;
        builder.portraitCount = combination.portraitCount;
        builder.add(orientation);  // increment L or P count

        // Recurse
        results.addAll(a(new Combination(builder), newAssignments,
                        elements, index + 1));
    }
    return results;
}
```

The algorithm generates all possible (combination, assignment) pairs for a layout, then the
`CollageLayoutConfig` selects the best one based on the actual orientations of the photos
available in the slideshow.

### 6.5 CollageLayoutConfig

File: `feature/collage/layout/CollageLayoutConfig.java`

```java
public class CollageLayoutConfig {
    public final int f20665a;            // layout resource ID (R.layout.collage_fragment_*)
    public final List f20666b;           // List<CollageMediaElement>
    public final int c;                  // total capacity (sum of element capacities)
    public final CollageLayoutCombinationAlgorithm d;  // precomputed combinations

    public CollageLayoutConfig(int layoutResId, List elements) {
        this.f20665a = layoutResId;
        this.f20666b = elements;
        this.d = new CollageLayoutCombinationAlgorithm(elements);
        // Sum capacities
        int total = 0;
        for (CollageMediaElement e : elements) total += e.c;
        this.c = total;
    }
}
```

---

## 7. Security & Privacy Analysis

### 7.1 Findings Summary

| # | Finding | Severity | Location |
|---|---------|----------|----------|
| S1 | Cleartext HTTP for license validation | **CRITICAL** | `licenseserver.frameo.net/v1/` |
| S2 | Cleartext HTTP for connectivity check | **HIGH** | `connect.frameo.biz/connectivity_check/` |
| S3 | Globally permitted cleartext traffic | **HIGH** | `network_security_config.xml` |
| S4 | Hardcoded API client secrets | **HIGH** | `res/values/strings.xml` |
| S5 | User CA certificates trusted | **MEDIUM** | `network_security_config.xml` |
| S6 | Root shell access capability | **MEDIUM** | `SystemCommandsHelper.java` |
| S7 | Extensive telemetry (default on) | **MEDIUM** | `FirebaseReporting.java` |
| S8 | READ_PHONE_STATE permission | **MEDIUM** | `AndroidManifest.xml` |
| S9 | MANAGE_EXTERNAL_STORAGE permission | **LOW** | `AndroidManifest.xml` |
| S10 | REQUEST_INSTALL_PACKAGES (OTA) | **LOW** | `AndroidManifest.xml` |
| S11 | Ad ID tracking present | **LOW** | `AndroidManifest.xml` |
| S12 | Calendar data leaks to shared frames | **LOW** | Calendar sync feature |

### 7.2 S1: Cleartext License Validation [CRITICAL]

```
Endpoint: http://licenseserver.frameo.net/v1/
Transport: Plain HTTP (not HTTPS)
```

License keys and device identifiers are transmitted in cleartext. An attacker on the same
network can intercept the license key, device ID, and peer ID. This could enable:
- License cloning (use one frame's license on multiple devices)
- Device impersonation (connect to paired phones as a different frame)
- Man-in-the-middle license injection

The license is critical because `SdgLibFrameClient.e()` throws an `IllegalStateException` if
the license is invalid, preventing SDG connection. An MITM attacker could DoS a frame by
injecting an invalid license response.

### 7.3 S2: Cleartext Connectivity Check [HIGH]

```
Endpoint: http://connect.frameo.biz/connectivity_check/
Transport: Plain HTTP
```

Similar to Android's captive portal check, but using plain HTTP. This exposes the device's
network presence and Frameo usage to any network observer.

### 7.4 S3: Globally Permitted Cleartext Traffic [HIGH]

```xml
<!-- network_security_config.xml -->
<network-security-config>
    <base-config cleartextTrafficPermitted="true">
        <trust-anchors>
            <certificates src="system"/>
            <certificates src="user"/>
        </trust-anchors>
    </base-config>
</network-security-config>
```

This configuration:
1. Allows ALL cleartext (HTTP) traffic to ANY domain, not just the known HTTP endpoints
2. Trusts user-installed CA certificates, enabling MITM with a custom CA
3. Combined, this means any HTTPS connection can be downgraded or intercepted if the
   attacker can install a CA certificate (which is easy on Android devices with physical access)

### 7.5 S4: Hardcoded API Secrets [HIGH]

Found in `resources/res/values/strings.xml`:

```
frameo_api_client_secret_prod = 0edf656f09bb47018495f2c6078432f2
frameo_api_client_secret_test = 8a626f35250c4aaaace9f65bda4cb340
```

These are OAuth client secrets for the Frameo API. Hardcoded secrets in a decompilable APK
are effectively public. Anyone can use these to authenticate as the official Frameo app
against the API.

### 7.6 S5: User CA Trust [MEDIUM]

The network security config trusts `<certificates src="user"/>`. On a rooted device or one
with physical access, an attacker can install a custom CA certificate and intercept all HTTPS
traffic from the Frameo app, including photo transfers and API calls.

### 7.7 S6: Root Shell Access [MEDIUM]

File: `core/component/root/SystemCommandsHelper.java`

```java
// Uses eu.chainfire.libsuperuser for root commands:
- hwclock           // detect RTC hardware
- input keyevent 223  // screen off command
- System property reads via SystemPropertiesReflectionHelper
- Vendor partition file manipulation
```

While the root access is used for legitimate device management on OEM frames, it represents
an elevated privilege that could be exploited if the app were compromised.

### 7.8 S7: Extensive Default-On Telemetry [MEDIUM]

File: `core/component/telemetry/Analytics.java`, `FirebaseReporting.java`

The following data is collected and sent to Firebase by default:

**Device Identity:**
- `DEVICE_ID` -- unique device UUID
- `PEER_ID` -- SDG peer identifier (truncated to 36 chars)
- `MODEL_NAME` -- Build.MODEL
- `MANUFACTURER` -- Build.MANUFACTURER
- `LICENCE_BATCH_IDENTIFIER` -- license group

**Usage Patterns:**
- `NUMBER_OF_FRIENDS` -- paired user count
- `MEDIA_VISIBLE` / `MEDIA_RECEIVED` / `MEDIA_IMPORTED` -- photo counts
- `LANGUAGE_USED`, `FRAME_ORIENTATION`, `NOTIFICATION_VOLUME`
- `NUMBER_OF_CLEAN_BOOTS` / `NUMBER_OF_DIRTY_BOOTS` / `NUMBER_OF_APP_RELOADS`
- `UPTIME`, `WIFI_SIGNAL_STRENGTH`
- `STORAGE_SPACE_STATUS` -- total disk MB, usage percent
- `WEBVIEW_PACKAGE` / `WEBVIEW_VERSION`
- Album counts, media counts per album (min/avg/max)

**Events:**
- `MEDIA_RECEIVED_DURATION` -- transfer time, protocol used, peer ID, size
- `SDG_START_CONNECTION` -- connection duration, server group, success
- `FRIEND_REMOVED` -- peer ID of removed friend
- `BACKUP_CREATED` -- backup events
- `media_visibility_changed` -- show/hide toggle
- `calendar_mode_activated` -- calendar usage

Analytics can be toggled off by the user (gated by a boolean flag), but the toggle defaults to
**enabled**. The UI labels (`settings_about_analytics_summary_selected/deselected`) indicate
a visible toggle in the About/Settings screen.

### 7.9 S8: READ_PHONE_STATE Permission [MEDIUM]

The app requests `READ_PHONE_STATE` and `READ_PRIVILEGED_PHONE_STATE`, which grant access to:
- IMEI / MEID
- Phone number
- SIM serial number
- SIM operator
- Network operator

This data could be used for device fingerprinting beyond what `DEVICE_ID` provides.

### 7.10 Permissions Audit (Frame App)

**Concerning:**

| Permission | Risk | Justification |
|-----------|------|---------------|
| `READ_PHONE_STATE` | Device fingerprinting | Likely for device identity |
| `READ_PRIVILEGED_PHONE_STATE` | Privileged device info | OEM-level access |
| `ACCESS_FINE_LOCATION` | GPS tracking | Weather feature |
| `MANAGE_EXTERNAL_STORAGE` | Full filesystem | USB/SD card import |
| `WRITE_SETTINGS` | System modification | Brightness, timezone |
| `REQUEST_INSTALL_PACKAGES` | Sideload APKs | OTA update mechanism |
| `ACCESS_ADSERVICES_AD_ID` | Ad tracking | Firebase analytics |
| `CHANGE_WIFI_STATE` | WiFi control | Setup wizard, LAN discovery |

**Expected/Standard:**

| Permission | Purpose |
|-----------|---------|
| `INTERNET` | Network access |
| `ACCESS_NETWORK_STATE` / `ACCESS_WIFI_STATE` | Connectivity detection |
| `WRITE_EXTERNAL_STORAGE` / `READ_EXTERNAL_STORAGE` | Photo storage |
| `WAKE_LOCK` | Slideshow display |
| `RECEIVE_BOOT_COMPLETED` | Auto-start on boot |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | Background tasks |
| `SET_TIME_ZONE` / `CHANGE_CONFIGURATION` | Time setup |

### 7.11 Permissions Audit (Phone App)

| Permission | Purpose |
|-----------|---------|
| `INTERNET` | Network access for SDG protocol |
| `CAMERA` | Take photo to send directly |
| `CHANGE_WIFI_MULTICAST_STATE` | mDNS LAN discovery of frames |
| `ACCESS_WIFI_STATE` | Local network frame detection |
| `READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` | Photo/video gallery access |
| `FOREGROUND_SERVICE_DATA_SYNC` | Background photo transfers |
| `BILLING` | Frameo Plus subscription |
| `C2DM` / `RECEIVE` | FCM push notifications |

### 7.12 SDG Protocol Security

**Strengths:**
- Transport encryption: MDG uses TLS with a pinned server public key
- Peer authorization: incoming connections validated against local Friend database
- License-gated: SDG refuses to start without a valid license

**Weaknesses:**
- Server key is hardcoded (single point of compromise)
- No end-to-end encryption of photo data (relay servers could theoretically inspect)
- No certificate pinning for HTTPS API calls
- License transmitted over cleartext HTTP

### 7.13 Encryption Implementation

**Transport layer:** TLS via MDG native library with pinned key:
`579b1d8476a9fcdef9a3acdea4d3ddd91d9f9c228762a1c08a5b45cff933f015`

**Backup encryption:** `EncryptionStrategySodium` using Lazysodium (libsodium via JNA).
Backup passwords generated by `DiceWarePasswordGenerator` (passphrase-based, communicated
via SDG message cmd 17).

**Manufacturer utilities:** `AESCrypt.java` provides AES encryption for OEM-specific
configuration data.

### 7.14 Network Endpoints (Complete)

**Frameo-controlled:**
| Endpoint | Transport | Purpose |
|----------|-----------|---------|
| `https://api.frameo.net/` | HTTPS | Production API (weather, config) |
| `https://test.api.frameo.net/` | HTTPS | Test API |
| `http://licenseserver.frameo.net/v1/` | **HTTP** | License validation |
| `https://update.frameo.net/` | HTTPS | OTA updates |
| `https://update.frameo.biz/` | HTTPS | OTA updates (alt) |
| `http://connect.frameo.biz/connectivity_check/` | **HTTP** | Connectivity check |
| `https://frameo.net/materials/retail/` | HTTPS | Retail demo pack |

**Third-party:**
| Endpoint | Purpose |
|----------|---------|
| `https://login.microsoftonline.com/` | Outlook OAuth2 |
| `https://graph.microsoft.com/v1.0/` | Outlook Calendar API |
| `https://oauth2.googleapis.com/` | Google OAuth2 |
| `https://www.googleapis.com/` | Google Calendar API |
| Firebase Analytics | Telemetry |
| Firebase Crashlytics | Crash reporting |
| Google ML Kit | Face detection |
| Google Play Services | Ad ID, measurement |

---

## 8. Frameo Plus Subscription Model

### 8.1 Overview

"Frameo Plus" is a paid subscription that unlocks premium features in the phone app.
The subscription is managed through Google Play Billing and verified server-side through
Frameo's backend API.

### 8.2 SKU and Billing

From `GoogleBillingApi.e()`:

```java
// Product ID for Play Store subscription
builder2.f767a = "frameo_plus_subscription";
builder2.b = "subs";  // SubSampleInformationBox.TYPE = subscription type
```

The `GoogleBillingApi` class manages the full billing lifecycle:
- `a()` -- singleton accessor
- `b()` -- get `ProductDetails` for the subscription
- `c(basePlanId, isTrial)` -- find a specific offer (trial vs paid)
- `d()` -- check if BillingClient is connected
- `e()` -- query product details from Play Store
- `f(callback)` -- query active purchases
- `g(runnable)` -- connect to BillingClient, then run callback

### 8.3 Subscription State Management

From `SubscriptionRepository`:

```java
public static boolean b() {
    String state = UserAccountData.g().j();  // "KEY_USER_SUBSCRIPTION_STATE"
    return state != null && state.equals("ACTIVE");
}

public static boolean c() {
    // Full subscription check: user has account AND active subscription
    return UserAccountData.g().m() && b();
}
```

Subscription data stored in SharedPreferences via `UserAccountData`:

| Key | Type | Description |
|-----|------|-------------|
| `KEY_USER_SUBSCRIPTION_STATE` | String | "ACTIVE", "EXPIRED", etc. |
| `KEY_USER_SUBSCRIPTION_BASE_PLAN_ID` | String | Plan identifier |
| `KEY_USER_SUBSCRIPTION_PROVIDER` | String | "google", etc. |
| `KEY_USER_SUBSCRIPTION_PROVIDER_STATE` | String | Provider-specific state |
| `KEY_USER_SUBSCRIPTION_PAID_UNTIL_TIME` | long | Expiration timestamp |
| `KEY_USER_SUBSCRIPTION_IS_AUTO_RENEWING` | boolean | Auto-renew enabled |
| `KEY_USER_SUBSCRIPTION_BACKUP_COUNT` | int | Active backups |
| `KEY_USER_SUBSCRIPTION_BACKUP_MAX_COUNT` | int | Max allowed backups |
| `KEY_USER_SUBSCRIPTION_BACKUP_ACTIVE_COUNT` | int | Non-unlinked backups |
| `KEY_USER_SUBSCRIPTION_BACKUP_GRACE_PERIOD_SECONDS` | int | Grace period |
| `KEY_USER_SUBSCRIPTION_BACKUP_HAS_UNLINKED` | boolean | Has orphaned backups |

### 8.4 SubscriptionInfo API Model

From `api/model/SubscriptionInfo.java`:

```java
public class SubscriptionInfo {
    @SerializedName("autoRenewing")    public boolean autoRenewing;
    @SerializedName("paidUntil")       public Date paidUntil;
    @SerializedName("productId")       public String productId;
    @SerializedName("providerSubscriptionState") public String providerSubscriptionState;
    @SerializedName("subscriptionProvider")      public String subscriptionProvider;
    @SerializedName("subscriptionState")         public String subscriptionState;
}
```

### 8.5 Features Gated by Subscription

| Feature | Free | Frameo Plus |
|---------|------|-------------|
| Send photos to frames | Yes | Yes |
| Pair with frames | Yes | Yes |
| View frame gallery remotely | No | Yes |
| Cloud backup | No | Yes |
| Calendar integration | No | Yes |
| Remote photo management | No | Yes |
| Multiple backup slots | N/A | Yes (limited count) |

### 8.6 Cloud Backup Status Machine

From `CloudBackupHelper.BackupStatus`:

```
NO_BACKUP             -- no backup configured
NO_BACKUP_MAX_SLOTS   -- all backup slots consumed
FRIEND_BACKUP         -- backup managed by a friend
FRAME_UNSUPPORTED     -- frame firmware too old
ANONYMOUS_USER        -- guest account (no subscription possible)
NO_SUBSCRIPTION       -- no active Frameo Plus
IN_PROGRESS           -- backup currently running
SCHEDULED             -- backup scheduled, waiting
UP_TO_DATE            -- backup current
OUTDATED              -- backup exists but stale
FAILED                -- backup failed
NEEDS_CONFIGURATION   -- backup needs user setup
...                   (additional states in enum)
```

### 8.7 Subscription Claim Flow

The `ClaimSubscriptionManager` handles the post-purchase verification:

1. User purchases `frameo_plus_subscription` via Google Play
2. `PurchasesUpdatedListener` fires in `SubscriptionRepository.AnonymousClass1`
3. A background thread (`"Frameo Subscription API"`, priority 10) processes the purchase
4. Purchase token sent to Frameo backend via `UserAuthorizedApi`
5. Backend validates with Google Play Developer API
6. Returns `SubscriptionInfo` with state and expiration
7. State saved to `UserAccountData` SharedPreferences
8. `SubscriptionPurchaseListener.b()` called on success

---

## 9. Weather Implementation

### 9.1 API

- **Endpoint:** `GET /weather/forecast?lat={lat}&lon={lon}`
- **Base URL:** `https://api.frameo.net/`
- **Interface:** `FrameoWeatherApi` (Retrofit)
- **Response:** `WeatherData` containing `List<WeatherHour>` (hourly forecasts)
- Each `WeatherHour` has: `temp`, `weatherId`, datetime

### 9.2 Data Flow

```
GPS/Network Location
       |
       v
MaintainWeatherDataDelegate (periodic refresh)
       |
       v
FrameoWeatherApi.getWeatherForecast(lat, lon)
       |
       v
WeatherData / List<WeatherHour>
       |
       +-- Persisted to SharedPreferences as JSON (Gson)
       |
       v
WeatherDataHelper
       |
       +-- Current weather: match UTC hour to WeatherHour entry
       |
       v
ClockAndWeatherView (FrameLayout overlay on slideshow)
       +-- Clock (updates every minute via ACTION_TIME_TICK)
       +-- Date
       +-- Temperature
       +-- Weather icon (from weatherId)
       +-- WeatherForecastView (multi-day forecast)
       +-- WeatherMenu (display options popup)
```

### 9.3 Key Classes

| File | Purpose |
|------|---------|
| `feature/weather/MaintainWeatherDataDelegate.java` | Periodic API refresh scheduler |
| `feature/weather/WeatherDataHelper.java` | Current conditions lookup |
| `feature/weather/ClockAndWeatherView.java` | Slideshow overlay widget |
| `feature/weather/WeatherForecastView.java` | Multi-day forecast display |
| `feature/weather/WeatherMenu.java` | Weather display options popup |
| `feature/weather/data/WeatherData.java` | Response model |
| `feature/weather/network/FrameoWeatherApi.java` | Retrofit interface |

---

## 10. Telemetry & Analytics

### 10.1 Architecture

```
User interaction / System event
        |
        v
Analytics.java (facade)
        |
        v
FirebaseReporting.java (f19743b)
        |
        +-- Firebase Analytics (usage events)
        +-- Firebase Crashlytics (crash reports)
        +-- Customer.io (phone app only, marketing)
```

### 10.2 Collected Properties (Frame App)

**Device Properties (set once or on change):**

| Property | Value | Category |
|----------|-------|----------|
| `DEVICE_ID` | UUID | Identity |
| `PEER_ID` | SDG peer ID (36 chars) | Identity |
| `MODEL_NAME` | Build.MODEL | Hardware |
| `MANUFACTURER` | Build.MANUFACTURER | Hardware |
| `LICENCE_BATCH_IDENTIFIER` | License group | Provisioning |
| `HAS_BATTERY` | boolean | Hardware |
| `HAS_RTC` | boolean | Hardware |
| `WEBVIEW_PACKAGE` | Package name | Software |
| `WEBVIEW_VERSION` | Version string | Software |
| `has_play_services` | boolean | Software |
| `has_pc_transfer` | boolean | Capability |
| `RELEASE_CHANNEL` | BETA / PRODUCTION | Distribution |
| `FRAME_MODE` | RETAIL / REGULAR | Configuration |
| `FRAME_ORIENTATION` | landscape / portrait | Configuration |
| `LANGUAGE_USED` | Language code | Configuration |
| `LOCATION_TYPE` | manual / network / none | Configuration |

**Metrics (updated periodically):**

| Property | Value | Category |
|----------|-------|----------|
| `NUMBER_OF_FRIENDS` | int | Usage |
| `FRIENDS_MAY_SHARE_CODE` | int | Usage |
| `MEDIA_VISIBLE` | int | Content |
| `MEDIA_RECEIVED` | int | Content |
| `MEDIA_IMPORTED` | int | Content |
| `IS_SHOWING_COMMENTS` | boolean | Settings |
| `NOTIFICATION_VOLUME` | int | Settings |
| `UPTIME` | long | Health |
| `NUMBER_OF_CLEAN_BOOTS` | int | Health |
| `NUMBER_OF_DIRTY_BOOTS` | int | Health |
| `NUMBER_OF_APP_RELOADS` | int | Health |
| `STORAGE_SPACE_STATUS` | MB / percent | Health |
| `WIFI_SIGNAL_STRENGTH` | int | Network |
| `calculated_wifi_strength` | int | Network |
| Album counts, media min/avg/max | int | Content |

### 10.3 Tracked Events

| Event | Data | Trigger |
|-------|------|---------|
| `MEDIA_RECEIVED_DURATION` | duration, protocol, peer_id, size | Photo received |
| `SDG_START_CONNECTION` | duration, server_group, success | SDG connects |
| `APP_START_TO_SDG_CONNECTION` | duration | App startup |
| `FRIEND_REMOVED` | client_peer_id | Friend unpaired |
| `BACKUP_CREATED` | -- | Backup completed |
| `PERMISSION_REQUEST` | grant/deny | Runtime permission |
| `adjust_view_shown` | -- | Crop tool opened |
| `calendar_mode_activated` | -- | Calendar used |
| `gallery_album_shown` | -- | Album browsed |
| `media_visibility_changed` | -- | Photo shown/hidden |
| `new_photos_shown` | -- | New photo notification |
| `new_photos_view` | -- | User viewed new photo |
| `new_photos_skipped` | -- | User skipped |
| `new_photos_closed` | -- | User dismissed |
| `notification_interaction` | -- | Notification action |

---

## 11. Code We Can Lift

This section identifies Frameo components that directly map to needs in the "On the 8's"
kiosk weather app rewrite.

### 11.1 Directly Reusable

| Frameo Component | Our Need | Effort | Notes |
|-----------------|----------|--------|-------|
| `PhotoView` + `PhotoViewAttacher` + `CustomGestureDetector` | Photo viewer with zoom/pan | Low | Clean, self-contained. Only dependency is `Util.java`. Handles all gesture edge cases including ViewPager interaction. |
| `ScreenCorrectedPositionedCropTransformation` | Position-aware crop-to-fill | Low | Single class, uses standard Android Matrix. Clean algorithm for center-offset crop. |
| `BlurredBackgroundTransformation` | Blurred pillarbox/letterbox fill | Medium | Uses RenderScript (deprecated but works on RK312x). May need fallback for devices without RS. |
| `AutoSlideshowDelegate` | Timed photo transitions | Low | Clean timer + crossfade pattern. Uses Handler.postDelayed, easy to adapt. |
| `CircularViewPagerHandler` | Infinite loop ViewPager | Low | Single class. |
| `FadePageTransformer` | Crossfade page transition | Low | ViewPager.PageTransformer impl. |
| `CollageLayoutDefinitions` + algorithm | Multi-photo grid display | Medium | XML layout + orientation-aware slot system. Could adapt for weather info panels. |
| `SDGMessageCoder` wire format | Custom protocol implementation | Low | Simple 4+4+N byte format. Useful pattern for any binary protocol. |

### 11.2 Patterns to Adopt

| Pattern | Frameo Implementation | Our Application |
|---------|----------------------|-----------------|
| Two-pass image loading | `PhotoLoadHelper.d()`: 25% thumbnail first, then full res with Glide | Load weather maps: low-res preview, then full tile |
| Feature-module architecture | `core/` + `feature/` separation with clean boundaries | Organize weather screens (forecast, radar, alerts, etc.) |
| Matrix-based image transforms | Three-matrix system (base + supp + draw) | Apply overlays, position weather graphics |
| Timer-based content cycling | `AutoSlideshowDelegate` with pause/resume broadcasts | Cycle between weather screens (like original TWC 8's) |
| Edge-aware pan detection | `PhotoViewAttacher.b()` scroll direction tracking | Handle edge swipe to switch weather modes |
| Realm data persistence | All media/friend/album data in Realm | Store weather data, user preferences, cached forecasts |
| Protocol Buffer messaging | SDG binary protocol with versioned messages | Consider for any local IPC or data serialization |

### 11.3 Code Snippets to Port

**Crop Transformation** (`ScreenCorrectedPositionedCropTransformation`):
```java
// Given source bitmap, target dimensions, crop position (0.0-1.0):
if (bitmap.getWidth() * targetH > bitmap.getHeight() * targetW) {
    scale = targetH / sourceH;
    offsetX = (targetW - (sourceW * scale)) * positionX;
    offsetY = 0;
} else {
    scale = targetW / sourceW;
    offsetX = 0;
    offsetY = (targetH - (sourceH * scale)) * positionY;
}
matrix.setScale(scale, scale);
matrix.postTranslate(round(offsetX + 0.5), round(offsetY + 0.5));
```

**Slideshow Crossfade** (`AutoSlideshowDelegate`):
```java
// Pre-load next image into overlay ImageView
PhotoLoadHelper.d(glide, media.path(), transform, overlayImageView, rotation);
// Animate overlay from transparent to opaque over 800ms
overlayImageView.animate()
    .alpha(1.0f)
    .setDuration(800)
    .setListener(new AnimatorListener() {
        onAnimationStart: overlay.setAlpha(0f); overlay.setVisible();
        onAnimationEnd: viewPager.setCurrentItem(nextPos, false); // swap under overlay
    });
```

**Glide Two-Pass Loading** (`PhotoLoadHelper`):
```java
RequestBuilder thumbnail = requestManager.load(path)
    .apply(new RequestOptions()
        .sizeMultiplier(0.25f)
        .diskCacheStrategy(RESOURCE)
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

### 11.4 What NOT to Lift

| Component | Reason |
|-----------|--------|
| SDG/MDG protocol client | Proprietary JNI library, no source. Use standard HTTP/WebSocket instead. |
| Realm database | Heavy dependency; Room or SQLite sufficient for our needs. |
| Firebase Analytics | We want minimal telemetry; use local-only logging. |
| License/provisioning system | We have no license server. |
| Lazysodium encryption | Overkill for weather data; standard Android KeyStore if needed. |
| Google ML Kit face detection | No photos to face-detect in weather app. |

---

## 12. Frameo vs On the 8's Feature Comparison

| Feature | Frameo | On the 8's | Notes |
|---------|--------|------------|-------|
| **Primary Content** | User photos | Weather data | Completely different content domain |
| **Display Mode** | Slideshow (user photos) | Timed rotation (weather screens) | Both use timer-based cycling |
| **Transition Style** | 800ms crossfade | Configurable (fade, slide, CRT) | OT8 has more transition variety |
| **Photo Viewer** | Zoom/pan/fling (PhotoView) | Photo display for Flickr/camera | Can lift PhotoView directly |
| **Collage/Grid** | 2-6 photo grid with orientation | Multi-panel weather dashboard | Similar grid layout concept |
| **Weather** | Basic overlay (temp + icon) | Full TWC-style presentation | OT8 is the core, Frameo is addon |
| **Clock** | Overlay on slideshow | Integrated into weather screens | Both use ACTION_TIME_TICK |
| **Data Source** | Frameo API (basic forecast) | NWS/OpenWeather/RainViewer/etc. | OT8 needs multiple API sources |
| **Communication** | SDG P2P relay (phone to frame) | None (self-contained kiosk) | No phone app needed |
| **Remote Control** | Phone app manages frame | ADB / local config only | OT8 is standalone |
| **Subscription** | Frameo Plus (backup, calendar) | None (free/open) | No monetization |
| **OTA Updates** | Proprietary update servers | ADB sideload | Manual updates |
| **Database** | Realm | SharedPreferences + files | Lighter weight for OT8 |
| **Analytics** | Firebase (extensive) | None / minimal local logging | Privacy-first |
| **Kiosk Mode** | Home launcher + retail mode | Home launcher | Both lock to single app |
| **Sleep Schedule** | Time-based screen off | Time-based screen off | Same concept |
| **Orientation** | Landscape + Portrait | Landscape only | OT8 is fixed landscape |
| **Media Import** | SDG, USB, SD card | Network download only | No physical media |
| **Multi-user** | Friends/pairing system | Single user | No pairing needed |
| **Calendar** | Google/Outlook integration | None | Could add later |
| **Backup** | Cloud (encrypted, Sodium) | None needed | Stateless weather data |
| **Hardware Target** | Various Android frames | Frameo 7" (RK312x) | OT8 is single-device |
| **Min SDK** | 23 (Android 6) | 23+ (same device) | Same constraint |
| **WebView** | Not used for core UI | Used for some weather displays | RK312x WebView limitations |
| **Video** | Yes (TextureView + MediaPlayer) | No | Weather data only |
| **Notifications** | New photo overlay | EAS alerts, weather warnings | Different notification types |
| **Sound** | Notification chime | TTS voice, music tracks | OT8 has much richer audio |
| **Root Access** | Optional (libsuperuser) | Not needed | OT8 uses standard Android APIs |

---

## 13. Key Class Reference

### 13.1 Frame App (`net.frameo.frame`)

#### Core Layer

| Class | Path | Purpose |
|-------|------|---------|
| `MainApplication` | `core/MainApplication.java` | Application class, global state |
| `LocalData` | `core/data/LocalData.java` | SharedPreferences wrapper for settings |
| `NoBackupData` | `core/data/NoBackupData.java` | Device-specific non-backup prefs |
| `ModelDelegate` | `core/data/ModelDelegate.java` | Data access facade (queries, CRUD) |
| `RealmHelper` | `core/data/RealmHelper.java` | Realm lifecycle management |
| `MediaRepository` | `core/data/MediaRepository.java` | Photo storage and queries |
| `FileStorageHelper` | `core/utils/FileStorageHelper.java` | Temp dirs, disk space checks |
| `PhotoLoadHelper` | `core/utils/media/PhotoLoadHelper.java` | Glide image loading pipeline |

#### Core -- Data Models

| Class | Path | Purpose |
|-------|------|---------|
| `Media` | `core/data/model/Media.java` | Photo/video record (Realm object) |
| `Friend` | `core/data/model/Friend.java` | Paired phone user (Realm object) |
| `Client` | `core/data/model/Client.java` | SDG client identity (Realm object) |
| `Picture` | `core/data/model/Picture.java` | Photo metadata |
| `Video` | `core/data/model/Video.java` | Video metadata |
| `Language` | `core/data/model/Language.java` | Language preference |
| `SortOrder` | `core/data/model/SortOrder.java` | Media ordering preference |
| `StorageInfo` | `core/data/model/StorageInfo.java` | Storage statistics |
| `WifiConnectionInfo` | `core/data/model/WifiConnectionInfo.java` | WiFi credentials |

#### Core -- SDG Protocol

| Class | Path | Purpose |
|-------|------|---------|
| `SDGController` | `core/component/sdg/SDGController.java` | Message dispatch, command handler (switch on cmd ID), connection management |
| `SdgLibFrameClient` | `core/component/sdg/SdgLibFrameClient.java` | MDG native library wrapper, server key config, license validation |
| `ThreadSafeSDGController` | `core/component/sdg/ThreadSafeSDGController.java` | Synchronized wrapper |
| `SDGMessageCoder` | `core/component/sdg/SDGMessageCoder.java` | Wire format: 4-byte magic + 4-byte cmd + protobuf |
| `SDGMessageHelper` | `core/component/sdg/SDGMessageHelper.java` | Message construction helpers |
| `SegmentedMediaReceiver` | `core/component/sdg/SegmentedMediaReceiver.java` | Chunked file writer for incoming photos |
| `SendMediaTask` | `core/component/sdg/SendMediaTask.java` | Outbound media transfer task |
| `PairingManager` | `core/component/sdg/PairingManager.java` | OTP code generation and friend pairing |
| `SdgConnectionManager` | `core/component/sdg/SdgConnectionManager.java` | Connection lifecycle |
| `SdgServerGroupProvider` | `core/component/sdg/server_selection/SdgServerGroupProvider.java` | Geographic server selection |
| `SdgServerGroup` | `core/component/sdg/server_selection/SdgServerGroup.java` | Server group (region + servers) |
| `SdgServer` | `core/component/sdg/server_selection/SdgServer.java` | Individual server (IPv4, IPv6, hostname) |
| `OtpDelegate` | `core/component/sdg/otp/OtpDelegate.java` | OTP token management |
| `OtpTokenView` | `core/component/sdg/OtpTokenView.java` | OTP display widget |
| `EventNotifier` | `core/component/sdg/EventNotifier.java` | SDG event bus |
| `Event` | `core/component/sdg/data/Event.java` | Event types enum |

#### Core -- Other Components

| Class | Path | Purpose |
|-------|------|---------|
| `Analytics` | `core/component/telemetry/Analytics.java` | Analytics facade |
| `FirebaseReporting` | `core/component/telemetry/FirebaseReporting.java` | Firebase event sender |
| `AnalyticsEvents` | `core/component/telemetry/AnalyticsEvents.java` | Event construction |
| `LogHelper` | `core/component/telemetry/LogHelper.java` | Logging utilities |
| `StartupTimeLogger` | `core/component/telemetry/StartupTimeLogger.java` | Performance timing |
| `SystemCommandsHelper` | `core/component/root/SystemCommandsHelper.java` | Root shell commands |
| `ScreenSizeHelper` | `core/component/device_info/ScreenSizeHelper.java` | Screen dimensions |
| `LicenseData` | `core/component/provisioning/LicenseData.java` | License key management |
| `ParsedLicense` | `core/component/provisioning/ParsedLicense.java` | License validation |
| `AESCrypt` | `core/component/manufacturer_util/AESCrypt.java` | AES encryption utility |

#### Feature -- Slideshow

| Class | Path | Purpose |
|-------|------|---------|
| `AScreenSlidePager` | `feature/slideshow/ui/AScreenSlidePager.java` | Main slideshow activity (LAUNCHER) |
| `PhotoPageFragment` | `feature/slideshow/ui/PhotoPageFragment.java` | Individual photo display fragment |
| `VideoPageFragment` | `feature/slideshow/ui/VideoPageFragment.java` | Video playback fragment |
| `MainMenu` | `feature/slideshow/ui/MainMenu.java` | Popup menu (gallery, settings, etc.) |
| `PhotoView` | `feature/slideshow/photo_view/PhotoView.java` | Custom ImageView with gesture support |
| `PhotoViewAttacher` | `feature/slideshow/photo_view/PhotoViewAttacher.java` | Matrix-based gesture handler |
| `CustomGestureDetector` | `feature/slideshow/photo_view/CustomGestureDetector.java` | Multi-touch pan+pinch handler |
| `AutoSlideshowDelegate` | `feature/slideshow/logic/AutoSlideshowDelegate.java` | Timer-based auto-advance with crossfade |
| `CircularViewPagerHandler` | `feature/slideshow/logic/CircularViewPagerHandler.java` | Infinite loop ViewPager |
| `FadePageTransformer` | `feature/slideshow/utils/FadePageTransformer.java` | Crossfade page transition |
| `MediaByCaptureDateOrder` | `feature/slideshow/logic/media_provider/MediaByCaptureDateOrder.java` | Sort by capture date |
| `MediaByReceivedDate` | `feature/slideshow/logic/media_provider/MediaByReceivedDate.java` | Sort by received date |
| `MediaNewPhotosOrder` | `feature/slideshow/logic/media_provider/MediaNewPhotosOrder.java` | Newest first |
| `MediaShuffledOrder` | `feature/slideshow/logic/media_provider/MediaShuffledOrder.java` | Random shuffle |

#### Feature -- Collage

| Class | Path | Purpose |
|-------|------|---------|
| `CollageLandscapeLayoutDefinitions` | `feature/collage/layout/CollageLandscapeLayoutDefinitions.java` | 14 landscape collage layouts (2-6 photos) |
| `CollagePortraitLayoutDefinitions` | `feature/collage/layout/CollagePortraitLayoutDefinitions.java` | Portrait collage layouts |
| `CollageLayoutConfig` | `feature/collage/layout/CollageLayoutConfig.java` | Layout definition with element list |
| `CollageMediaElement` | `feature/collage/layout/CollageMediaElement.java` | Slot definition (view ID + orientation constraint) |
| `CollageLayoutCombinationAlgorithm` | `feature/collage/layout/CollageLayoutCombinationAlgorithm.java` | Recursive layout selector |
| `CollageLayoutDefinitions` | `feature/collage/layout/CollageLayoutDefinitions.java` | Interface for layout providers |
| `MediaOrientation` | `feature/collage/layout/MediaOrientation.java` | LANDSCAPE / PORTRAIT enum |
| `CollageHelper` | `feature/collage/logic/CollageHelper.java` | Collage mode toggle |

#### Feature -- Image Transformations

| Class | Path | Purpose |
|-------|------|---------|
| `BlurredBackgroundTransformation` | `core/utils/media/BlurredBackgroundTransformation.java` | RenderScript blur for letterbox fill |
| `BlackBackgroundTransformation` | `core/utils/media/BlackBackgroundTransformation.java` | Solid black fill |
| `ColoredBackgroundTransformation` | `core/utils/media/ColoredBackgroundTransformation.java` | Solid color fill |
| `FitInsideFrameTransformation` | `core/utils/media/FitInsideFrameTransformation.java` | Scale to fit with aspect ratio |
| `ScreenCorrectedPositionedCropTransformation` | `core/utils/media/ScreenCorrectedPositionedCropTransformation.java` | User-adjustable crop position |
| `RotationTransform` | `core/utils/media/RotationTransform.java` | EXIF rotation |
| `PaletteTransform` | `core/utils/media/PaletteTransform.java` | Dominant color extraction |
| `ScreenStretchCorrectionHelper` | `core/utils/media/ScreenStretchCorrectionHelper.java` | Non-standard aspect ratio compensation |

#### Feature -- Other

| Class | Path | Purpose |
|-------|------|---------|
| `AGallery` | `feature/gallery/ui/AGallery.java` | Photo grid browser |
| `AlbumHelper` | `feature/gallery/AlbumHelper.java` | Album CRUD |
| `ACalendar` | `feature/calendar/ui/ACalendar.java` | Calendar display |
| `CalendarSyncManager` | `feature/calendar/logic/sync/CalendarSyncManager.java` | Calendar sync orchestrator |
| `ASettings` | `feature/setting/ui/activity/ASettings.java` | Preferences screen |
| `AAdjustMedia` | `feature/adjust_media/AAdjustMedia.java` | Crop/position tool |
| `BackupManager` | `feature/backup/logic/BackupManager.java` | Backup orchestrator |
| `RestoreManager` | `feature/backup/logic/RestoreManager.java` | Restore orchestrator |
| `EncryptionStrategySodium` | `feature/backup/base/EncryptionStrategySodium.java` | libsodium backup encryption |
| `DiceWarePasswordGenerator` | `feature/backup/utils/DiceWarePasswordGenerator.java` | Passphrase generation |
| `NewPhotosOverlayDelegate` | `feature/new_media/NewPhotosOverlayDelegate.java` | New photo notification |
| `ClockAndWeatherView` | `feature/weather/ClockAndWeatherView.java` | Weather overlay widget |
| `MaintainWeatherDataDelegate` | `feature/weather/MaintainWeatherDataDelegate.java` | Weather refresh scheduler |
| `Greeting` | `feature/greeting/Greeting.java` | Greeting card model |
| `ReactHelper` | `feature/reaction/ReactHelper.java` | Emoji reaction system |

### 13.2 Phone App (`net.frameo.app`)

#### SDG Layer

| Class | Path | Purpose |
|-------|------|---------|
| `SDGController` | `sdg/SDGController.java` | Message dispatch, connection management, mDNS |
| `SdgLibFrameoClient` | `sdg/SdgLibFrameoClient.java` | MDG native wrapper (phone side) |
| `SDGMessageCoder` | `sdg/SDGMessageCoder.java` | Wire format encoder |
| `SDGMessageHandler` | `sdg/SDGMessageHandler.java` | Inbound message processor |
| `ThreadSafeSDGController` | `sdg/ThreadSafeSDGController.java` | Synchronized wrapper |
| `MdnsDiscoveryDelegate` | `sdg/MdnsDiscoveryDelegate.java` | LAN frame discovery (_frameo._tcp.) |
| `LocalPeerConnectionInfo` | `sdg/LocalPeerConnectionInfo.java` | LAN connection details (host, port) |
| `SdgLicence` | `sdg/SdgLicence.java` | Embedded license keys |
| `SegmentedMediaReceiver` | `sdg/SegmentedMediaReceiver.java` | Chunked media receiver (phone-side) |

#### UI Layer

| Class | Path | Purpose |
|-------|------|---------|
| `AWelcome` | `ui/activities/AWelcome.java` | Splash / entry point |
| `ALogin` / `ARelogin` | `ui/activities/` | Authentication screens |
| `ACreateAccount` / `ACreateGuestAccount` | `ui/activities/` | Registration |
| `AGalleryPicker` | `ui/activities/AGalleryPicker.java` | Custom photo picker |
| `AAdministrateFriends` | `ui/activities/AAdministrateFriends.java` | Frame list management |
| `AAdministrateFriend` | `ui/activities/AAdministrateFriend.java` | Per-frame settings |
| `AFrameMediaGallery` | `ui/activities/AFrameMediaGallery.java` | Remote frame photo browser |
| `AFullScreenFrameMediaViewer` | `ui/activities/AFullScreenFrameMediaViewer.java` | Full-screen remote photo viewer |
| `ASubscription` | `ui/activities/ASubscription.java` | Subscription purchase screen |
| `ASubscriptionWelcome` | `ui/activities/ASubscriptionWelcome.java` | Subscription onboarding |
| `ASubscriptionActive` | `ui/activities/ASubscriptionActive.java` | Active subscription management |
| `ABackup` / `ABackupSetup` / `ABackupList` | `ui/activities/` | Cloud backup management |
| `ASettings` | `ui/activities/ASettings.java` | App preferences |
| `AHistory` / `AHistoryItem` | `ui/activities/` | Send history |

#### Send Flow

| Class | Path | Purpose |
|-------|------|---------|
| `SendFlowViewModel` | `ui/sendflow/SendFlowViewModel.java` | Photo send orchestrator (ViewModel) |
| `SendFlowState` | `ui/sendflow/SendFlowState.java` | Send flow state machine |
| `SendMediaWrapper` | `ui/sendflow/SendMediaWrapper.java` | Individual media item in send queue |
| `AAdjustImages` | `ui/sendflow/AAdjustImages.java` | Crop/adjust before send |
| `AAdjustVideo` | `ui/sendflow/AAdjustVideo.java` | Video trim before send |
| `AAddRecipients` | `ui/sendflow/AAddRecipients.java` | Frame recipient selection |
| `PreviewFragment` | `ui/sendflow/PreviewFragment.java` | Pre-send preview |
| `CaptionFragment` | `ui/sendflow/CaptionFragment.java` | Caption entry |
| `TrimFragment` | `ui/sendflow/TrimFragment.java` | Video trimming UI |

#### Data Layer

| Class | Path | Purpose |
|-------|------|---------|
| `SubscriptionRepository` | `data/SubscriptionRepository.java` | Billing state management |
| `UserAccountData` | `data/UserAccountData.java` | User prefs (subscription keys, etc.) |
| `FriendRepository` | `data/FriendRepository.java` | Paired frame CRUD |
| `OnlineBackupRepository` | `data/OnlineBackupRepository.java` | Cloud backup metadata |
| `SessionData` | `data/SessionData.java` | In-memory session state |
| `DataRepository` | `data/DataRepository.java` | Central data coordinator |
| `CloudBackupHelper` | `data/helper/CloudBackupHelper.java` | Backup status machine + UI content |
| `RealmHelper` | `data/helper/RealmHelper.java` | Realm lifecycle management |
| `Friend` (model) | `data/model/Friend.java` | Paired frame record |
| `CloudBackup` (model) | `data/model/CloudBackup.java` | Backup record |
| `Delivery` (model) | `data/model/Delivery.java` | Media delivery tracking |

#### API Layer

| Class | Path | Purpose |
|-------|------|---------|
| `GoogleBillingApi` | `api/GoogleBillingApi.java` | Google Play subscription billing |
| `UserAuthorizedApi` | `api/UserAuthorizedApi.java` | Authenticated Frameo backend API |
| `SubscriptionInfo` | `api/model/SubscriptionInfo.java` | Subscription status response |
| `SubscriptionClaimRequest` | `api/model/SubscriptionClaimRequest.java` | Purchase claim request |
| `ClaimSubscriptionManager` | `utilities/ClaimSubscriptionManager.java` | Post-purchase verification flow |

#### Utilities

| Class | Path | Purpose |
|-------|------|---------|
| `SendMediaService` | `utilities/sending/SendMediaService.java` | Foreground service for background transfers |
| `ImageAnalyzerUtil` | `utilities/ImageAnalyzerUtil.java` | ML Kit face detection for smart crop |
| `GallerySelectionManager` | `utilities/GallerySelectionManager.java` | Multi-select state for gallery |
| `CustomerIOLogger` | `utilities/CustomerIOLogger.java` | Customer.io marketing analytics |
| `LocalMedia` / `LocalPicture` | `utilities/media/` | Local media models |
| `ProfilePictureHelper` | `utilities/ProfilePictureHelper.java` | User avatar management |
| `DateHelper` | `utilities/DateHelper.java` | Date formatting |
| `FriendHelper` | `utilities/FriendHelper.java` | Friend display helpers |
| `ConnectionMonitoringDelegate` | `ConnectionMonitoringDelegate.java` | Network state observer |
| `MenuDelegate` | `MenuDelegate.java` | Navigation menu handler |

---

*This analysis was produced by decompiling the Frameo APK v1.30.13 and companion phone app
using JADX, then manually reviewing the decompiled Java sources. Class names under
`net.frameo.frame` and `net.frameo.app` are preserved (not obfuscated). Internal utility
classes referenced by single-letter names (a, b, c...) are ProGuard/R8 obfuscated and their
original names are unknown. Protocol Buffer message definitions in `net.frameo.protocol.*`
are fully preserved.*
