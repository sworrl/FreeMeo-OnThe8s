# Security Audit: API Key Handshake

## Current Flow

```
App                                  Server
 |                                      |
 |-- POST {device_id, model, os} ----> |
 |                                      | generates api_key from device_id
 |<--- {"api_key": "abc123"} --------- |
 |                                      |
 | (all subsequent requests)            |
 |-- GET ?action=songs --------------> |
 |   Header: X-OTE-Key: abc123         |
 |<--- {"songs": [...]} --------------- |
```

## Vulnerabilities

### 1. Device ID is predictable (MEDIUM)
`ANDROID_ID` is readable by any app on the device. If an attacker knows
the ANDROID_ID, they can register a fake device and get a valid API key.

**Fix:** Hash the device_id with an app-specific secret before sending:
```
registration_id = HMAC-SHA256(ANDROID_ID, app_signing_certificate_hash)
```
This ties the identity to both the device AND the app signature.

### 2. No app attestation (MEDIUM)
Any HTTP client can call the register endpoint. The server has no way
to verify the request came from the real On the 8s app.

**Fix:** Include an HMAC signature in the registration request:
```
timestamp = current_epoch_seconds
payload = "{device_id}|{timestamp}|{app_version}"
signature = HMAC-SHA256(payload, APP_SECRET)
```
Server verifies the signature and rejects requests with invalid/expired signatures.
The APP_SECRET is embedded in the APK (obfuscated, not in plaintext strings).

### 3. No certificate pinning (LOW)
HTTPS protects against passive eavesdropping but not active MITM with
an installed CA cert.

**Fix:** Pin the FalconTechnix server certificate:
```kotlin
val certPin = CertificatePinner.Builder()
    .add("falcontechnix.com", "sha256/AAAA...")
    .build()
```
Not critical for a photo frame, but good practice.

### 4. API key replay (LOW)
If someone extracts the API key (even from encrypted storage via a
sophisticated attack), they can use it from another device indefinitely.

**Fix:** Add request signing — each API request includes:
```
X-OTE-Key: abc123
X-OTE-Timestamp: 1712534400
X-OTE-Signature: HMAC-SHA256("{action}|{timestamp}", api_key)
```
Server rejects requests with timestamps > 5 minutes old.

### 5. Device ID stored in plaintext (LOW)
The device_id is in `music_api` SharedPreferences.

**Fix:** Store in SecurePrefs alongside the API key.

## Recommended Implementation

### Phase 1: Secure Registration (implement now)

```kotlin
// In MusicApiService.kt

private fun getRegistrationId(): String {
    // Hash device_id with app signing cert to prevent spoofing
    val deviceId = getDeviceId()
    val certHash = getAppSigningCertHash()
    val mac = javax.crypto.Mac.getInstance("HmacSHA256")
    mac.init(javax.crypto.spec.SecretKeySpec(
        certHash.toByteArray(), "HmacSHA256"))
    return android.util.Base64.encodeToString(
        mac.doFinal(deviceId.toByteArray()),
        android.util.Base64.NO_WRAP)
}

private fun getAppSigningCertHash(): String {
    val sig = context.packageManager
        .getPackageInfo(context.packageName,
            PackageManager.GET_SIGNATURES)
        .signatures[0]
    val md = java.security.MessageDigest.getInstance("SHA-256")
    return android.util.Base64.encodeToString(
        md.digest(sig.toByteArray()),
        android.util.Base64.NO_WRAP)
}
```

### Phase 2: Request Signing (implement later)

```kotlin
private fun signRequest(action: String, apiKey: String): Pair<String, String> {
    val timestamp = (System.currentTimeMillis() / 1000).toString()
    val payload = "$action|$timestamp"
    val mac = javax.crypto.Mac.getInstance("HmacSHA256")
    mac.init(javax.crypto.spec.SecretKeySpec(
        apiKey.toByteArray(), "HmacSHA256"))
    val signature = android.util.Base64.encodeToString(
        mac.doFinal(payload.toByteArray()),
        android.util.Base64.NO_WRAP)
    return Pair(timestamp, signature)
}
```

### Phase 3: Certificate Pinning (optional)

Requires OkHttp or custom TrustManager. Low priority for kiosk devices.

## Risk Assessment

| Threat | Likelihood | Impact | Current | After Fix |
|--------|-----------|--------|---------|-----------|
| Casual ADB key theft | HIGH (frame has ADB) | MEDIUM | Vulnerable | Fixed (SecurePrefs) |
| Device ID spoofing | LOW | LOW | Vulnerable | Fixed (HMAC registration) |
| MITM via installed cert | VERY LOW | MEDIUM | Vulnerable | Low priority |
| API key replay | LOW | LOW | Vulnerable | Fixed (request signing) |
| Brute force registration | LOW | LOW | Vulnerable | Rate limiting (server-side) |

For a photo frame weather kiosk, the SecurePrefs encryption (Phase 0, done)
and HMAC registration (Phase 1) provide adequate security. Full request
signing and cert pinning are nice-to-haves for a future release.
