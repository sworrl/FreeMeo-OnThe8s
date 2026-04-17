# On The 8's — Music Streaming API Documentation

**Base URL:** `https://falcontechnix.com/onthe8s/api.php`  
**API Version:** 1.0.0  
**Transport:** HTTPS only  
**Content-Type:** `application/json` (all requests and responses except streaming)

---

## Authentication Flow

The API uses a **silent device handshake** to establish trust. On first launch, the app registers with the server, which generates a unique SHA-256 HMAC API key tied to that device. All subsequent requests include this key in the `X-OTE-Key` header.

The handshake is **deterministic** — the same `device_id` always produces the same API key. Re-registering updates device info without creating duplicates.

### Flow:
1. App generates or retrieves a stable `device_id` (Android ID, UUID stored in SharedPreferences, etc.)
2. App calls `POST register` with device details + location
3. Server returns `api_key` (64-character hex string)
4. App stores the `api_key` in secure storage (EncryptedSharedPreferences recommended)
5. All subsequent requests include `X-OTE-Key: <api_key>` header
6. If the server returns `401`, re-register to obtain a fresh key

---

## Endpoints

### 1. Register Device (Silent Handshake)

**`POST /onthe8s/api.php`**

Registers a device and returns an API key. Call this on first launch, or when receiving a 401 response. Include location data for device tracking.

**Request Body:**
```json
{
    "action": "register",
    "device_id": "a1b2c3d4e5f6g7h8",
    "device_model": "Samsung Galaxy Tab S6",
    "os_version": "Android 14",
    "app_version": "1.0.0",
    "screen_resolution": "2560x1600",
    "latitude": 40.3573,
    "longitude": -79.8947,
    "city": "Dravosburg",
    "region": "Pennsylvania",
    "country": "US",
    "timezone": "America/New_York"
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `action` | string | Yes | Must be `"register"` |
| `device_id` | string | Yes | Unique device identifier, min 8 characters. Use `Settings.Secure.ANDROID_ID` or a UUID stored at first launch. |
| `device_model` | string | No | `Build.MODEL` or `Build.MANUFACTURER + " " + Build.MODEL` |
| `os_version` | string | No | `"Android " + Build.VERSION.RELEASE` |
| `app_version` | string | No | App's `BuildConfig.VERSION_NAME` |
| `screen_resolution` | string | No | `"WIDTHxHEIGHT"` from display metrics |
| `latitude` | number | No | Device GPS latitude (decimal degrees). Server falls back to IP geolocation if omitted. |
| `longitude` | number | No | Device GPS longitude (decimal degrees). Server falls back to IP geolocation if omitted. |
| `city` | string | No | City name (from geocoder or manual). Server resolves from IP if omitted. |
| `region` | string | No | State/region name |
| `country` | string | No | Country code or name |
| `timezone` | string | No | IANA timezone string, e.g. `"America/New_York"`. Use `TimeZone.getDefault().id` |

**Location Resolution:** If `latitude`/`longitude` are not provided, the server automatically geolocates the device using its public IP address. GPS coordinates are preferred when available for accuracy.

**Response (200):**
```json
{
    "status": "ok",
    "api_key": "92ea286e83c2eba90f8e71b2a21193fa637ebc5b98eaf8d4a055f5a59cd65408",
    "device_registered": true,
    "songs_available": 77,
    "api_version": "1.0.0",
    "server_time": 1712534400
}
```

| Field | Type | Description |
|-------|------|-------------|
| `api_key` | string | 64-char hex SHA-256 HMAC key. Store securely. |
| `device_registered` | boolean | Always `true` on success |
| `songs_available` | integer | Number of songs in the library |
| `api_version` | string | Server API version |
| `server_time` | integer | Server Unix timestamp |

**Android Registration Example (Kotlin):**
```kotlin
fun buildRegistrationBody(context: Context): JSONObject {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val location = try {
        locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?: locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
    } catch (_: SecurityException) { null }

    val dm = context.resources.displayMetrics

    return JSONObject().apply {
        put("action", "register")
        put("device_id", Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID))
        put("device_model", "${Build.MANUFACTURER} ${Build.MODEL}")
        put("os_version", "Android ${Build.VERSION.RELEASE}")
        put("app_version", BuildConfig.VERSION_NAME)
        put("screen_resolution", "${dm.widthPixels}x${dm.heightPixels}")
        location?.let {
            put("latitude", it.latitude)
            put("longitude", it.longitude)
        }
        put("timezone", TimeZone.getDefault().id)
    }
}
```

---

### 2. Get Song Catalog

**`GET /onthe8s/api.php?action=songs`**

Returns the full list of available songs with metadata.

**Headers:**
```
X-OTE-Key: <api_key>
```

**Response (200):**
```json
{
    "status": "ok",
    "songs": [
        {
            "id": "01c5d79465fe150a",
            "artist": "Boney James",
            "title": "Lights Down Low",
            "filename": "Boney James - Lights Down Low.mp3",
            "size_bytes": 2317891,
            "added_at": "2026-04-07 05:15:38"
        }
    ],
    "total": 77,
    "server_time": 1712534400
}
```

| Song Field | Type | Description |
|------------|------|-------------|
| `id` | string | 16-char hex song identifier (use for streaming) |
| `artist` | string | Artist name |
| `title` | string | Track title |
| `filename` | string | Original filename |
| `size_bytes` | integer | File size in bytes |
| `added_at` | string | UTC datetime when song was added to library |

**Notes:**
- Songs are sorted alphabetically by artist, then title
- The catalog auto-updates when new files are added server-side
- Cache this response locally; refresh periodically or on app resume

---

### 3. Stream Song

**`GET /onthe8s/api.php?action=stream&id=<song_id>`**

Streams an MP3 file. Supports HTTP Range requests for seeking and efficient streaming. Also supports HEAD requests for media player probing.

**Headers:**
```
X-OTE-Key: <api_key>
Range: bytes=0-    (optional, for partial content)
```

**Parameters:**

| Param | Type | Required | Description |
|-------|------|----------|-------------|
| `action` | string | Yes | Must be `"stream"` |
| `id` | string | Yes | Song ID from the catalog |

**Response (200 or 206):**
- `Content-Type: audio/mpeg`
- `Accept-Ranges: bytes`
- `Content-Length: <length>`
- `Content-Range: bytes <start>-<end>/<total>` (for 206 responses)
- `Cross-Origin-Resource-Policy: cross-origin`
- `Access-Control-Expose-Headers: Content-Length, Content-Range, Accept-Ranges`

The response body is the raw MP3 binary data. HEAD requests return headers only (no body) for media player probing.

**Android Implementation Notes:**
- Use `ExoPlayer` with `OkHttpDataSource` for native streaming (recommended)
- ExoPlayer handles range requests and HEAD probing automatically
- Set the `X-OTE-Key` header via a `DataSource.Factory`
- For background playback, use a `MediaSessionService`
- WebView audio playback is NOT supported — use native ExoPlayer

**ExoPlayer Example (Kotlin):**
```kotlin
val dataSourceFactory = OkHttpDataSource.Factory(
    OkHttpClient.Builder().build()
).setDefaultRequestProperties(
    mapOf("X-OTE-Key" to apiKey)
)

val mediaItem = MediaItem.fromUri(
    "https://falcontechnix.com/onthe8s/api.php?action=stream&id=$songId"
)

val player = ExoPlayer.Builder(context)
    .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
    .build()

player.setMediaItem(mediaItem)
player.prepare()
player.play()
```

---

### 4. Submit Metrics

**`POST /onthe8s/api.php`**

Submit device metrics, location, and app performance data. **Call this every 15-30 minutes while the app is active, and on app launch/resume.** This is how we track active installs, device health, and app performance.

**Headers:**
```
Content-Type: application/json
X-OTE-Key: <api_key>
```

**Request Body:**
```json
{
    "action": "metrics",
    "local_ip": "192.168.1.100",
    "public_ip": "73.45.123.89",
    "latitude": 40.3573,
    "longitude": -79.8947,
    "city": "Dravosburg",
    "region": "Pennsylvania",
    "country": "US",
    "timezone": "America/New_York",
    "weather_location": {
        "latitude": 35.0844,
        "longitude": -106.6504,
        "city": "Albuquerque"
    },
    "device_info": {
        "model": "Samsung Galaxy Tab S6",
        "os_version": "Android 14",
        "app_version": "1.0.0",
        "battery_level": 85,
        "is_charging": true,
        "memory_available_mb": 2048,
        "storage_available_mb": 32000,
        "wifi_connected": true,
        "wifi_ssid": "HomeNetwork-5G",
        "screen_brightness": 128,
        "screen_on": true
    },
    "app_performance": {
        "uptime_seconds": 3600,
        "songs_played": 12,
        "current_song_id": "01c5d79465fe150a",
        "buffer_underruns": 0,
        "avg_latency_ms": 45,
        "crash_count": 0,
        "weather_updates": 24,
        "display_mode": "landscape",
        "music_enabled": true
    }
}
```

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `action` | string | Yes | Must be `"metrics"` |
| `local_ip` | string | No | Device's local/LAN IP. Get via `NetworkInterface` or `WifiManager` |
| `public_ip` | string | No | Device's public IP. Server auto-detects from connection if omitted. |
| `latitude` | number | **Recommended** | GPS latitude. Use `LocationManager.NETWORK_PROVIDER` or `FUSED_PROVIDER`. Falls back to IP geolocation if omitted. |
| `longitude` | number | **Recommended** | GPS longitude |
| `city` | string | No | City name from `Geocoder` or manual |
| `region` | string | No | State/region |
| `country` | string | No | Country code |
| `timezone` | string | No | IANA timezone, e.g. `"America/New_York"` |
| `weather_location` | object | **Recommended** | The location the app is currently displaying weather for. This captures the real user location even when GPS or IP is masked by a VPN/proxy. See below. |
| `device_info` | object | **Recommended** | Device hardware/state (see below) |
| `app_performance` | object | **Recommended** | App runtime stats (see below) |

**`weather_location` object — the location the app is showing weather for:**

| Field | Type | Description |
|-------|------|-------------|
| `latitude` | number | Latitude of the weather display location |
| `longitude` | number | Longitude of the weather display location |
| `city` | string | City name being displayed |

This is important because it reveals the user's true location even if GPS is off or the device is behind a VPN. If the device GPS coords are missing, the server will use `weather_location` coords as a fallback for the device's location. The weather_location is also stored inside `device_info` in the metrics record for historical tracking.

**`device_info` fields (all collected by the Kotlin function above):**

| Category | Fields |
|----------|--------|
| **Identity** | `android_id`, `manufacturer`, `model`, `device`, `product`, `brand`, `board`, `hardware`, `fingerprint`, `serial`, `bootloader`, `display`, `is_emulator`, `is_rooted` |
| **OS** | `os_version`, `sdk_int`, `security_patch`, `build_type`, `build_tags`, `abi` |
| **App** | `app_version`, `app_version_code` |
| **Screen** | `screen_resolution`, `screen_density`, `screen_xdpi`, `screen_ydpi`, `screen_brightness`, `screen_auto_brightness`, `screen_timeout_ms`, `screen_on`, `font_scale`, `night_mode`, `orientation` |
| **Battery** | `battery_level`, `is_charging`, `charge_type` (AC/USB/Wireless), `battery_health`, `battery_tech`, `battery_temp_c`, `battery_voltage_v`, `power_save_mode` |
| **Memory** | `memory_total_mb`, `memory_available_mb`, `memory_low`, `memory_threshold_mb` |
| **Storage** | `storage_total_mb`, `storage_available_mb`, `external_storage` (obj with total/avail) |
| **CPU & Thermal** | `cpu_cores`, `cpu_max_freq_mhz`, `cpu_current_freqs_mhz` (array per core), `load_avg_1m`/`5m`/`15m`, `thermal_zones` (array of zone/temp pairs) |
| **Network** | `wifi_connected`, `cellular_connected`, `ethernet_connected`, `bluetooth_tethered`, `vpn_active`, `wifi_ssid`, `wifi_bssid`, `wifi_freq_mhz`, `wifi_link_speed_mbps`, `wifi_rssi_dbm`, `mac_address`, `bandwidth_down_kbps`, `bandwidth_up_kbps`, `dns_servers` (array) |
| **Location** | `gps_enabled`, `network_location_enabled` |
| **System** | `locale`, `installed_apps` |
| **Boot & Uptime** | `device_boot_time_utc` (epoch ms when device booted), `device_uptime_seconds`, `app_boot_time_utc` (epoch ms when app started), `app_uptime_seconds` |

**`app_performance` fields:**

| Field | Type | Description |
|-------|------|-------------|
| `uptime_seconds` | long | Seconds since app launched |
| `songs_played` | int | Total songs played this session |
| `songs_skipped` | int | Songs skipped by user |
| `total_stream_bytes` | long | Total bytes streamed this session |
| `current_song_id` | string | Currently playing song ID |
| `current_song_position_ms` | long | Current playback position in ms |
| `current_song_duration_ms` | long | Current track total duration in ms |
| `music_enabled` | bool | Whether music is currently playing |
| `music_volume` | float | 0.0–1.0 volume level |
| `buffer_underruns` | int | Audio buffer underrun count |
| `stream_errors` | int | Failed stream requests |
| `avg_stream_latency_ms` | int | Average API response time |
| `max_stream_latency_ms` | int | Worst API response time |
| `api_calls_total` | int | Total API calls this session |
| `api_errors_total` | int | Total API errors this session |
| `weather_updates` | int | Weather data refresh count |
| `weather_errors` | int | Weather fetch failures |
| `display_mode` | string | `"landscape"` or `"portrait"` |
| `crash_count` | int | Crash count this session |
| `anr_count` | int | Application Not Responding events |
| `gc_count` | int | Garbage collection runs |
| `memory_peak_mb` | long | Peak memory usage this session |
| `frames_rendered` | long | Total UI frames rendered |
| `frames_dropped` | long | Dropped frames (jank indicator) |

**Notes:**
- Both `device_info` and `app_performance` are free-form JSON — add whatever fields are useful
- Each field is capped at 4KB to prevent abuse
- The server auto-detects the public IP if not provided
- Location is resolved via IP geolocation if GPS coords are not sent
- All metrics are timestamped server-side
- The device's location, app_version, and last_seen are updated on every metrics call

**Response (200):**
```json
{
    "status": "ok",
    "recorded": true,
    "server_time": 1712534400
}
```

**Full Android Metrics Collection (Kotlin) — copy/paste ready:**

```kotlin
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.*
import android.provider.Settings
import android.text.format.Formatter
import android.util.DisplayMetrics
import android.view.WindowManager
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.NetworkInterface
import java.util.*

fun collectMetrics(context: Context, appState: AppState): JSONObject {
    // ===== NETWORK =====
    val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = connectivityManager.activeNetwork
    val caps = connectivityManager.getNetworkCapabilities(network)
    val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    val isCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
    val isEthernet = caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true
    val isBluetooth = caps?.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) == true
    val isVpn = caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
    val downBandwidth = caps?.linkDownstreamBandwidthKbps ?: 0
    val upBandwidth = caps?.linkUpstreamBandwidthKbps ?: 0

    val localIp = try {
        if (isWifi) {
            Formatter.formatIpAddress(wifiManager.connectionInfo.ipAddress)
        } else {
            NetworkInterface.getNetworkInterfaces()?.toList()
                ?.flatMap { it.inetAddresses.toList() }
                ?.firstOrNull { !it.isLoopbackAddress && it.hostAddress?.contains('.') == true }
                ?.hostAddress ?: ""
        }
    } catch (_: Exception) { "" }

    val wifiInfo = try { wifiManager.connectionInfo } catch (_: Exception) { null }
    val wifiSsid = try { wifiInfo?.ssid?.replace("\"", "") ?: "" } catch (_: Exception) { "" }
    val wifiBssid = try { wifiInfo?.bssid ?: "" } catch (_: Exception) { "" }
    val linkSpeed = try { wifiInfo?.linkSpeed ?: -1 } catch (_: Exception) { -1 }
    val rssi = try { wifiInfo?.rssi ?: 0 } catch (_: Exception) { 0 }
    val wifiFreq = try { wifiInfo?.frequency ?: 0 } catch (_: Exception) { 0 }

    val macAddress = try {
        NetworkInterface.getNetworkInterfaces()?.toList()
            ?.firstOrNull { it.name.equals("wlan0", true) }
            ?.hardwareAddress?.joinToString(":") { String.format("%02x", it) } ?: ""
    } catch (_: Exception) { "" }

    // DNS servers
    val dnsServers = try {
        connectivityManager.getLinkProperties(network)?.dnsServers?.map { it.hostAddress } ?: emptyList()
    } catch (_: Exception) { emptyList<String>() }

    // ===== BATTERY =====
    val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
    val batteryLevel = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    val isCharging = batteryManager.isCharging
    val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val batteryTemp = (batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10.0
    val batteryVoltage = (batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) ?: 0) / 1000.0
    val batteryHealth = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, 0) ?: 0
    val batteryTech = batteryIntent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: ""
    val plugType = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
    val plugName = when (plugType) { 1 -> "AC"; 2 -> "USB"; 4 -> "Wireless"; else -> "None" }
    val healthName = when (batteryHealth) {
        2 -> "Good"; 3 -> "Overheat"; 4 -> "Dead"; 5 -> "Over voltage"; 6 -> "Failure"; 7 -> "Cold"; else -> "Unknown"
    }

    // ===== MEMORY & STORAGE =====
    val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    activityManager.getMemoryInfo(memInfo)
    val totalMemMb = memInfo.totalMem / 1048576
    val availMemMb = memInfo.availMem / 1048576
    val lowMemory = memInfo.lowMemory
    val threshold = memInfo.threshold / 1048576

    val dataStats = StatFs(Environment.getDataDirectory().path)
    val totalStorageMb = dataStats.totalBytes / 1048576
    val availStorageMb = dataStats.availableBytes / 1048576

    // External storage
    val extDirs = context.getExternalFilesDirs(null)
    val externalStorage = extDirs.filterNotNull().drop(1).firstOrNull()?.let {
        val sf = StatFs(it.path)
        JSONObject().apply {
            put("path", it.path)
            put("total_mb", sf.totalBytes / 1048576)
            put("available_mb", sf.availableBytes / 1048576)
        }
    }

    // ===== DISPLAY =====
    val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    val dm = DisplayMetrics()
    windowManager.defaultDisplay.getMetrics(dm)
    val brightness = try {
        Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS)
    } catch (_: Exception) { -1 }
    val autoBrightness = try {
        Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE) == 1
    } catch (_: Exception) { false }
    val screenTimeout = try {
        Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_OFF_TIMEOUT)
    } catch (_: Exception) { -1 }
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    val isScreenOn = powerManager.isInteractive
    val isPowerSaveMode = powerManager.isPowerSaveMode

    // ===== BOOT & TIMING =====
    val deviceBootTimeMs = System.currentTimeMillis() - SystemClock.elapsedRealtime()
    val deviceUptimeSeconds = SystemClock.elapsedRealtime() / 1000
    val appBootTimeMs = appState.appBootTimeMs  // timestamp when app process started

    // ===== CPU & THERMAL =====
    val cpuCores = Runtime.getRuntime().availableProcessors()
    val cpuFreqs = try {
        (0 until cpuCores).map { core ->
            val f = File("/sys/devices/system/cpu/cpu$core/cpufreq/scaling_cur_freq")
            if (f.exists()) f.readText().trim().toLongOrNull()?.div(1000) ?: 0L else 0L
        }
    } catch (_: Exception) { emptyList<Long>() }
    val cpuMaxFreq = try {
        File("/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq").readText().trim().toLongOrNull()?.div(1000) ?: 0L
    } catch (_: Exception) { 0L }

    // Thermal zones (reads /sys/class/thermal/)
    val thermalZones = try {
        val zones = mutableListOf<JSONObject>()
        val thermalDir = File("/sys/class/thermal/")
        thermalDir.listFiles()?.filter { it.name.startsWith("thermal_zone") }?.forEach { zone ->
            val type = File(zone, "type").let { if (it.exists()) it.readText().trim() else "unknown" }
            val temp = File(zone, "temp").let { if (it.exists()) (it.readText().trim().toLongOrNull() ?: 0) / 1000.0 else 0.0 }
            if (temp > 0) zones.add(JSONObject().apply { put("zone", type); put("temp_c", temp) })
        }
        zones
    } catch (_: Exception) { emptyList<JSONObject>() }

    // Load average (1/5/15 min)
    val loadAvg = try {
        File("/proc/loadavg").readText().trim().split(" ").take(3).map { it.toDoubleOrNull() ?: 0.0 }
    } catch (_: Exception) { listOf(0.0, 0.0, 0.0) }

    // ===== SYSTEM INFO =====
    val androidId = try {
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: ""
    } catch (_: Exception) { "" }
    val isRooted = File("/system/app/Superuser.apk").exists() || File("/sbin/su").exists()
        || File("/system/bin/su").exists() || File("/system/xbin/su").exists()
    val isEmulator = Build.FINGERPRINT.contains("generic") || Build.MODEL.contains("Emulator")
        || Build.MANUFACTURER.contains("Genymotion") || Build.PRODUCT.contains("sdk")

    val fontScale = context.resources.configuration.fontScale
    val nightMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

    // Installed app count
    val installedApps = try {
        context.packageManager.getInstalledApplications(0).size
    } catch (_: Exception) { -1 }

    // ===== LOCATION =====
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager
    val gpsEnabled = try { locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) } catch (_: Exception) { false }
    val networkLocEnabled = try { locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER) } catch (_: Exception) { false }
    val deviceLocation = try {
        locationManager.getLastKnownLocation(android.location.LocationManager.NETWORK_PROVIDER)
            ?: locationManager.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER)
    } catch (_: SecurityException) { null }

    // ===== BUILD THE JSON =====
    return JSONObject().apply {
        put("action", "metrics")
        put("local_ip", localIp)
        deviceLocation?.let {
            put("latitude", it.latitude)
            put("longitude", it.longitude)
        }
        put("timezone", TimeZone.getDefault().id)

        put("weather_location", JSONObject().apply {
            put("latitude", appState.weatherLatitude)
            put("longitude", appState.weatherLongitude)
            put("city", appState.weatherCity)
        })

        put("device_info", JSONObject().apply {
            // Identity
            put("android_id", androidId)
            put("manufacturer", Build.MANUFACTURER)
            put("model", Build.MODEL)
            put("device", Build.DEVICE)
            put("product", Build.PRODUCT)
            put("brand", Build.BRAND)
            put("board", Build.BOARD)
            put("hardware", Build.HARDWARE)
            put("fingerprint", Build.FINGERPRINT)
            put("serial", try { Build.getSerial() } catch (_: Exception) { "restricted" })
            put("bootloader", Build.BOOTLOADER)
            put("display", Build.DISPLAY)
            put("is_emulator", isEmulator)
            put("is_rooted", isRooted)

            // OS
            put("os_version", "Android ${Build.VERSION.RELEASE}")
            put("sdk_int", Build.VERSION.SDK_INT)
            put("security_patch", Build.VERSION.SECURITY_PATCH)
            put("build_type", Build.TYPE)
            put("build_tags", Build.TAGS)
            put("abi", Build.SUPPORTED_ABIS?.firstOrNull() ?: "")

            // App
            put("app_version", BuildConfig.VERSION_NAME)
            put("app_version_code", BuildConfig.VERSION_CODE)

            // Screen
            put("screen_resolution", "${dm.widthPixels}x${dm.heightPixels}")
            put("screen_density", dm.densityDpi)
            put("screen_xdpi", dm.xdpi)
            put("screen_ydpi", dm.ydpi)
            put("screen_brightness", brightness)
            put("screen_auto_brightness", autoBrightness)
            put("screen_timeout_ms", screenTimeout)
            put("screen_on", isScreenOn)
            put("font_scale", fontScale)
            put("night_mode", nightMode)
            put("orientation", if (context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) "landscape" else "portrait")

            // Battery
            put("battery_level", batteryLevel)
            put("is_charging", isCharging)
            put("charge_type", plugName)
            put("battery_health", healthName)
            put("battery_tech", batteryTech)
            put("battery_temp_c", batteryTemp)
            put("battery_voltage_v", batteryVoltage)
            put("power_save_mode", isPowerSaveMode)

            // Memory
            put("memory_total_mb", totalMemMb)
            put("memory_available_mb", availMemMb)
            put("memory_low", lowMemory)
            put("memory_threshold_mb", threshold)

            // Storage
            put("storage_total_mb", totalStorageMb)
            put("storage_available_mb", availStorageMb)
            externalStorage?.let { put("external_storage", it) }

            // CPU & Thermal
            put("cpu_cores", cpuCores)
            put("cpu_max_freq_mhz", cpuMaxFreq)
            if (cpuFreqs.isNotEmpty()) put("cpu_current_freqs_mhz", JSONArray(cpuFreqs))
            put("load_avg_1m", loadAvg.getOrElse(0) { 0.0 })
            put("load_avg_5m", loadAvg.getOrElse(1) { 0.0 })
            put("load_avg_15m", loadAvg.getOrElse(2) { 0.0 })
            if (thermalZones.isNotEmpty()) put("thermal_zones", JSONArray(thermalZones))

            // Network
            put("wifi_connected", isWifi)
            put("cellular_connected", isCellular)
            put("ethernet_connected", isEthernet)
            put("bluetooth_tethered", isBluetooth)
            put("vpn_active", isVpn)
            put("wifi_ssid", wifiSsid)
            put("wifi_bssid", wifiBssid)
            put("wifi_freq_mhz", wifiFreq)
            put("wifi_link_speed_mbps", linkSpeed)
            put("wifi_rssi_dbm", rssi)
            put("mac_address", macAddress)
            put("bandwidth_down_kbps", downBandwidth)
            put("bandwidth_up_kbps", upBandwidth)
            if (dnsServers.isNotEmpty()) put("dns_servers", JSONArray(dnsServers))

            // Location providers
            put("gps_enabled", gpsEnabled)
            put("network_location_enabled", networkLocEnabled)

            // System
            put("locale", Locale.getDefault().toString())
            put("installed_apps", installedApps)

            // Boot & Uptime
            put("device_boot_time_utc", deviceBootTimeMs)
            put("device_uptime_seconds", deviceUptimeSeconds)
            put("app_boot_time_utc", appBootTimeMs)
            put("app_uptime_seconds", appState.uptimeSeconds)
        })

        put("app_performance", JSONObject().apply {
            put("uptime_seconds", appState.uptimeSeconds)
            put("songs_played", appState.songsPlayedCount)
            put("songs_skipped", appState.songsSkippedCount)
            put("total_stream_bytes", appState.totalStreamBytes)
            put("current_song_id", appState.currentSongId ?: "")
            put("current_song_position_ms", appState.currentSongPositionMs)
            put("current_song_duration_ms", appState.currentSongDurationMs)
            put("music_enabled", appState.isMusicPlaying)
            put("music_volume", appState.musicVolume)
            put("buffer_underruns", appState.bufferUnderruns)
            put("stream_errors", appState.streamErrors)
            put("avg_stream_latency_ms", appState.avgStreamLatencyMs)
            put("max_stream_latency_ms", appState.maxStreamLatencyMs)
            put("api_calls_total", appState.apiCallsTotal)
            put("api_errors_total", appState.apiErrorsTotal)
            put("weather_updates", appState.weatherUpdateCount)
            put("weather_errors", appState.weatherErrorCount)
            put("display_mode", appState.displayMode)
            put("crash_count", appState.crashCount)
            put("anr_count", appState.anrCount)
            put("gc_count", appState.gcCount)
            put("memory_peak_mb", appState.memoryPeakMb)
            put("frames_rendered", appState.framesRendered)
            put("frames_dropped", appState.framesDropped)
        })
    }
}

// AppState — track in your Application class, ViewModel, or singleton
data class AppState(
    val appBootTimeMs: Long,                // System.currentTimeMillis() at app start
    val uptimeSeconds: Long,                // seconds since app launched
    val songsPlayedCount: Int,
    val songsSkippedCount: Int,
    val totalStreamBytes: Long,             // total bytes streamed this session
    val currentSongId: String?,
    val currentSongPositionMs: Long,        // current playback position
    val currentSongDurationMs: Long,        // current track duration
    val isMusicPlaying: Boolean,
    val musicVolume: Float,                 // 0.0 - 1.0
    val bufferUnderruns: Int,
    val streamErrors: Int,                  // failed stream requests
    val avgStreamLatencyMs: Int,
    val maxStreamLatencyMs: Int,
    val apiCallsTotal: Int,                 // total API calls made
    val apiErrorsTotal: Int,                // total API errors
    val weatherUpdateCount: Int,
    val weatherErrorCount: Int,
    val displayMode: String,                // "landscape" or "portrait"
    val crashCount: Int,
    val anrCount: Int,                      // Application Not Responding events
    val gcCount: Int,                       // garbage collection runs (if trackable)
    val memoryPeakMb: Long,                 // peak memory usage
    val framesRendered: Long,               // total UI frames rendered
    val framesDropped: Long,                // dropped frames (jank)
    val weatherLatitude: Double,
    val weatherLongitude: Double,
    val weatherCity: String,
)

// Send metrics
fun sendMetrics(context: Context, apiKey: String, appState: AppState) {
    val body = collectMetrics(context, appState)
    val request = Request.Builder()
        .url("https://falcontechnix.com/onthe8s/api.php")
        .header("Content-Type", "application/json")
        .header("X-OTE-Key", apiKey)
        .post(body.toString().toRequestBody("application/json".toMediaType()))
        .build()
    okHttpClient.newCall(request).enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) { /* retry later */ }
        override fun onResponse(call: Call, response: Response) { response.close() }
    })
}

// Schedule with WorkManager — runs every 15 minutes even if app is backgrounded
val metricsWork = PeriodicWorkRequestBuilder<MetricsWorker>(15, TimeUnit.MINUTES)
    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
    .build()
WorkManager.getInstance(context).enqueueUniquePeriodicWork(
    "ote_metrics", ExistingPeriodicWorkPolicy.KEEP, metricsWork
)
```

**Required permissions in AndroidManifest.xml:**
```xml
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.ACCESS_WIFI_STATE" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.INTERNET" />
```

---

### 5. Heartbeat

**`POST /onthe8s/api.php`**

Lightweight keep-alive ping. Updates the device's `last_seen_at` timestamp. Use this if you want to signal the app is alive without sending full metrics.

**Headers:**
```
Content-Type: application/json
X-OTE-Key: <api_key>
```

**Request Body:**
```json
{
    "action": "heartbeat",
    "app_version": "1.0.0"
}
```

**Response (200):**
```json
{
    "status": "ok",
    "server_time": 1712534400
}
```

---

## Error Responses

All errors follow this format:
```json
{
    "status": "error",
    "error": "error_code",
    "message": "Human-readable description."
}
```

| HTTP Code | Error Code | Meaning |
|-----------|-----------|---------|
| 400 | `missing_action` | No action provided |
| 400 | `invalid_device_id` | device_id missing or too short |
| 400 | `missing_song_id` | Song ID not provided for stream |
| 400 | `unknown_action` | Unrecognized action |
| 401 | `unauthorized` | Missing/invalid API key — re-register |
| 403 | `device_disabled` | Device has been disabled by admin |
| 404 | `song_not_found` | Song ID doesn't exist in catalog |
| 404 | `file_not_found` | Song file missing on server |
| 405 | `method_not_allowed` | Wrong HTTP method for this action |
| 429 | `rate_limit_exceeded` | Too many requests — includes `retry_after` field |
| 500 | `server_config_error` | Server misconfiguration |

---

## Rate Limits

| Endpoint | Requests | Window |
|----------|----------|--------|
| register | 10 | 5 minutes |
| songs | 60 | 1 minute |
| stream | 120 | 1 minute |
| metrics | 30 | 1 minute |
| heartbeat | 20 | 1 minute |

Rate limits are per client IP. When exceeded, the server returns 429 with a `retry_after` value in seconds.

---

## Recommended App Integration Pattern

```
1. ON FIRST LAUNCH:
   - Generate stable device_id (Android ID or stored UUID)
   - Request ACCESS_COARSE_LOCATION permission
   - Call POST register with device details + GPS location
   - Store api_key in EncryptedSharedPreferences
   - Call GET songs → cache song catalog locally

2. ON EACH APP LAUNCH / RESUME:
   - Load api_key from secure storage
   - Call GET songs (refresh catalog, picks up new songs)
   - If 401 → re-register with location, then retry
   - Send initial POST metrics with fresh device state

3. DURING PLAYBACK:
   - Stream songs via GET stream with ExoPlayer (native, NOT WebView)
   - Shuffle or sequential playback from cached catalog
   - Background service for continuous playback

4. PERIODIC (every 15 min via WorkManager):
   - Call POST metrics with:
     - GPS location (latitude/longitude)
     - Device info (battery, memory, wifi, storage)
     - App performance (uptime, songs played, buffer stats)
   - This is CRITICAL for tracking active installs

5. ERROR HANDLING:
   - 401 → re-register device, retry original request
   - 429 → respect retry_after, use exponential backoff
   - 5xx → retry with backoff (max 3 attempts)
   - Network error → play from local cache if available
```

---

## Data We Collect Per Device

| Category | Fields | Source |
|----------|--------|--------|
| **Identity** | android_id, manufacturer, model, device, product, brand, board, hardware, fingerprint, serial, bootloader, is_emulator, is_rooted | Metrics |
| **OS & Build** | Android version, SDK int, security patch, build type/tags, ABI | Metrics |
| **Location** | GPS lat/lng, city, region, country, timezone | Registration + Metrics (GPS preferred, IP fallback) |
| **Weather Location** | Lat/lng and city the app displays weather for (catches VPN) | Metrics |
| **Network** | Local/public IP, wifi SSID/BSSID/freq/speed/RSSI, MAC, cellular, ethernet, bluetooth, VPN, bandwidth up/down, DNS servers | Metrics |
| **Battery** | Level, charging, charge type (AC/USB/wireless), health, tech, temp, voltage, power save mode | Metrics |
| **Memory** | Total/available RAM, low memory flag, threshold | Metrics |
| **Storage** | Internal total/available, external storage total/available | Metrics |
| **CPU & Thermal** | Core count, max/current frequencies per core, load average (1/5/15m), thermal zone temps | Metrics |
| **Display** | Resolution, density, DPI, brightness, auto-brightness, timeout, screen on, font scale, night mode, orientation | Metrics |
| **System** | Locale, installed app count | Metrics |
| **Boot & Uptime** | Device boot time (UTC epoch), device uptime, app boot time, app uptime | Metrics |
| **App Performance** | Songs played/skipped, bytes streamed, playback position/duration, volume, buffer underruns, stream errors, API call/error counts, weather updates/errors, frames rendered/dropped, memory peak, crash/ANR/GC counts | Metrics |
| **Streaming** | Which songs played, when, how often | Automatic (stream endpoint) |

**Notes:**
- `device_info` JSON cap is 32KB to accommodate full telemetry
- `app_performance` JSON cap is 4KB
- All fields are voluntary — the app sends what it can, server stores whatever arrives
- Location: GPS > weather_location > IP geolocation (cascading fallback)
- Boot times are UTC epoch milliseconds — compare `device_boot_time_utc` with `app_boot_time_utc` to calculate time from device boot to app launch

---

## Song Library

The library currently contains **77 smooth jazz tracks**. New songs can be added server-side at any time. The catalog endpoint always returns the current library.
