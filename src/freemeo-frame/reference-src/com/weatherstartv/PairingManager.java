package com.weatherstartv;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import androidx.core.os.EnvironmentCompat;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: PairingManager.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000v\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010#\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0010!\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u000b\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u0012\n\u0002\b\u0010\u0018\u0000 G2\u00020\u0001:\u0003GHIB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004JF\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u00062\u0006\u0010\u0019\u001a\u00020\u00062\u0006\u0010\u001a\u001a\u00020\u00062\u0006\u0010\u001b\u001a\u00020\u00062\u0006\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u00062\u0006\u0010\u001f\u001a\u00020\u00062\u0006\u0010 \u001a\u00020\u0006J&\u0010!\u001a\u00020\u00062\u0006\u0010\"\u001a\u00020\u00062\u0006\u0010\u0018\u001a\u00020\u00062\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0019\u001a\u00020\u0006J\b\u0010#\u001a\u0004\u0018\u00010$J\u0010\u0010%\u001a\u0004\u0018\u00010&2\u0006\u0010\u0019\u001a\u00020\u0006J\f\u0010'\u001a\b\u0012\u0004\u0012\u00020&0(J\u0010\u0010)\u001a\u0004\u0018\u00010\u00062\u0006\u0010*\u001a\u00020\u0006J\u0006\u0010+\u001a\u00020\u0017J\u0018\u0010,\u001a\u00020\u00062\u0006\u0010-\u001a\u00020\u00062\u0006\u0010.\u001a\u00020\u0006H\u0002J\u000e\u0010/\u001a\u00020\u00172\u0006\u0010\u0019\u001a\u00020\u0006J\u0010\u00100\u001a\u00020&2\u0006\u00101\u001a\u00020\u001dH\u0002J\u0010\u00102\u001a\u00020\u00062\u0006\u00103\u001a\u000204H\u0002J\u0006\u00105\u001a\u000206J\u000e\u00107\u001a\u0002062\u0006\u0010\u0019\u001a\u00020\u0006J\u0012\u00108\u001a\u0004\u0018\u00010\u00062\u0006\u00109\u001a\u00020:H\u0002J\u0012\u00108\u001a\u0004\u0018\u00010\u00062\u0006\u00109\u001a\u00020\u0006H\u0002J\u0006\u0010;\u001a\u00020$J\u0012\u0010<\u001a\u0002062\b\u0010=\u001a\u0004\u0018\u00010$H\u0002J\u0016\u0010>\u001a\u0002062\f\u0010?\u001a\b\u0012\u0004\u0012\u00020&0(H\u0002J\u0010\u0010@\u001a\u0002062\u0006\u0010A\u001a\u00020&H\u0002JN\u0010B\u001a\u00020\u00172\u0006\u0010\u0019\u001a\u00020\u00062\u0006\u0010\u001f\u001a\u00020\u00062\u0006\u0010 \u001a\u00020\u00062\u0006\u0010\u001e\u001a\u00020\u00062\u0006\u0010\u001b\u001a\u00020\u00062\u0006\u0010C\u001a\u00020\u00062\u0006\u0010D\u001a\u00020\u00062\u0006\u0010E\u001a\u00020:2\u0006\u0010F\u001a\u00020\u0006R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u001b\u0010\u0005\u001a\u00020\u00068FX\u0086\u0084\u0002¢\u0006\f\n\u0004\b\t\u0010\n\u001a\u0004\b\u0007\u0010\bR\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00060\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\r\u001a\n \u000f*\u0004\u0018\u00010\u000e0\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R \u0010\u0010\u001a\u0014\u0012\u0004\u0012\u00020\u0006\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00130\u00120\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006J"}, d2 = {"Lcom/weatherstartv/PairingManager;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "frameId", "", "getFrameId", "()Ljava/lang/String;", "frameId$delegate", "Lkotlin/Lazy;", "nonceRing", "", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "requestCounts", "", "", "", "rng", "Ljava/security/SecureRandom;", "completePairing", "", "pairingId", "phoneId", "phoneName", "appCertHash", "fingerprint", "Lorg/json/JSONObject;", "signature", "timestamp", "nonce", "deriveSecret", "code", "getActivePairing", "Lcom/weatherstartv/PairingManager$PairingSession;", "getPairedDevice", "Lcom/weatherstartv/PairingManager$PairedDevice;", "getPairedDevices", "", "getQrPayload", LocationWatcher.SRC_IP, "hasPairedDevices", "hmacSha512", "data", "key", "isDevicePaired", "parseDevice", "j", "randomHex", "bytes", "", "revokeAll", "", "revokeDevice", "sha512", "input", "", "startPairing", "storeActivePairing", "session", "storeAllDevices", "devices", "storePairedDevice", "device", "verifyRequest", "method", "path", "bodyBytes", "action", "Companion", "PairedDevice", "PairingSession", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PairingManager {
    private static final String KEY_ACTIVE_SESSION = "active_pairing_session";
    private static final String KEY_DEVICES = "paired_devices";
    private static final String KEY_FAILED = "failed_attempts";
    private static final String KEY_NONCES = "nonce_ring";
    private static final long LOCKOUT_MS = 900000;
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int MAX_NONCES = 1000;
    private static final long PAIRING_TIMEOUT_MS = 300000;
    private static final String PREFS = "freemeo_pairing";
    private static final int RATE_LIMIT_PER_MIN = 60;
    private static final String TAG = "PairingManager";
    private static final long TIMESTAMP_WINDOW_S = 300;
    private final Context context;

    /* JADX INFO: renamed from: frameId$delegate, reason: from kotlin metadata */
    private final Lazy frameId;
    private final Set<String> nonceRing;
    private final SharedPreferences prefs;
    private final Map<String, List<Long>> requestCounts;
    private final SecureRandom rng;

    public PairingManager(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.prefs = context.getSharedPreferences(PREFS, 0);
        this.rng = new SecureRandom();
        this.nonceRing = new LinkedHashSet();
        this.requestCounts = new LinkedHashMap();
        this.frameId = LazyKt.lazy(new Function0<String>() { // from class: com.weatherstartv.PairingManager$frameId$2
            {
                super(0);
            }

            @Override // kotlin.jvm.functions.Function0
            public final String invoke() {
                String string = Settings.Secure.getString(this.this$0.context.getContentResolver(), "android_id");
                if (string == null) {
                    string = "";
                }
                String str = Build.SERIAL;
                String str2 = str != null ? str : "";
                String strSha512 = this.this$0.sha512(string + '|' + str2 + "|freemeo-frame");
                if (strSha512 != null) {
                    String strSubstring = strSha512.substring(0, 32);
                    Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                    if (strSubstring != null) {
                        return strSubstring;
                    }
                }
                return EnvironmentCompat.MEDIA_UNKNOWN;
            }
        });
    }

    /* JADX INFO: compiled from: PairingManager.kt */
    @Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0000\n\u0002\u0010\u000b\n\u0002\b \n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001BS\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\b\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\f\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00030\r\u0012\u0006\u0010\u000e\u001a\u00020\u000f¢\u0006\u0002\u0010\u0010J\t\u0010#\u001a\u00020\u0003HÆ\u0003J\t\u0010$\u001a\u00020\u0003HÆ\u0003J\t\u0010%\u001a\u00020\u0003HÆ\u0003J\t\u0010&\u001a\u00020\u0003HÆ\u0003J\t\u0010'\u001a\u00020\bHÆ\u0003J\t\u0010(\u001a\u00020\bHÆ\u0003J\t\u0010)\u001a\u00020\u000bHÆ\u0003J\u000f\u0010*\u001a\b\u0012\u0004\u0012\u00020\u00030\rHÆ\u0003J\t\u0010+\u001a\u00020\u000fHÆ\u0003Ji\u0010,\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\b2\b\b\u0002\u0010\n\u001a\u00020\u000b2\u000e\b\u0002\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00030\r2\b\b\u0002\u0010\u000e\u001a\u00020\u000fHÆ\u0001J\u0013\u0010-\u001a\u00020\u000f2\b\u0010.\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010/\u001a\u000200HÖ\u0001J\t\u00101\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0011\u0010\n\u001a\u00020\u000b¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u001a\u0010\t\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0015\u0010\u0016\"\u0004\b\u0017\u0010\u0018R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0016R\u0017\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u00030\r¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u001bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u0012R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u0012R\u001a\u0010\u000e\u001a\u00020\u000fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001e\u0010\u001f\"\u0004\b \u0010!R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010\u0012¨\u00062"}, d2 = {"Lcom/weatherstartv/PairingManager$PairedDevice;", "", "phoneId", "", "phoneName", "secretHash", "appCertHash", "pairedAt", "", "lastSeen", "fingerprint", "Lorg/json/JSONObject;", "permissions", "", "revoked", "", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JJLorg/json/JSONObject;Ljava/util/List;Z)V", "getAppCertHash", "()Ljava/lang/String;", "getFingerprint", "()Lorg/json/JSONObject;", "getLastSeen", "()J", "setLastSeen", "(J)V", "getPairedAt", "getPermissions", "()Ljava/util/List;", "getPhoneId", "getPhoneName", "getRevoked", "()Z", "setRevoked", "(Z)V", "getSecretHash", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "equals", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class PairedDevice {
        private final String appCertHash;
        private final JSONObject fingerprint;
        private long lastSeen;
        private final long pairedAt;
        private final List<String> permissions;
        private final String phoneId;
        private final String phoneName;
        private boolean revoked;
        private final String secretHash;

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getPhoneId() {
            return this.phoneId;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getPhoneName() {
            return this.phoneName;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getSecretHash() {
            return this.secretHash;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final String getAppCertHash() {
            return this.appCertHash;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final long getPairedAt() {
            return this.pairedAt;
        }

        /* JADX INFO: renamed from: component6, reason: from getter */
        public final long getLastSeen() {
            return this.lastSeen;
        }

        /* JADX INFO: renamed from: component7, reason: from getter */
        public final JSONObject getFingerprint() {
            return this.fingerprint;
        }

        public final List<String> component8() {
            return this.permissions;
        }

        /* JADX INFO: renamed from: component9, reason: from getter */
        public final boolean getRevoked() {
            return this.revoked;
        }

        public final PairedDevice copy(String phoneId, String phoneName, String secretHash, String appCertHash, long pairedAt, long lastSeen, JSONObject fingerprint, List<String> permissions, boolean revoked) {
            Intrinsics.checkNotNullParameter(phoneId, "phoneId");
            Intrinsics.checkNotNullParameter(phoneName, "phoneName");
            Intrinsics.checkNotNullParameter(secretHash, "secretHash");
            Intrinsics.checkNotNullParameter(appCertHash, "appCertHash");
            Intrinsics.checkNotNullParameter(fingerprint, "fingerprint");
            Intrinsics.checkNotNullParameter(permissions, "permissions");
            return new PairedDevice(phoneId, phoneName, secretHash, appCertHash, pairedAt, lastSeen, fingerprint, permissions, revoked);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PairedDevice)) {
                return false;
            }
            PairedDevice pairedDevice = (PairedDevice) other;
            return Intrinsics.areEqual(this.phoneId, pairedDevice.phoneId) && Intrinsics.areEqual(this.phoneName, pairedDevice.phoneName) && Intrinsics.areEqual(this.secretHash, pairedDevice.secretHash) && Intrinsics.areEqual(this.appCertHash, pairedDevice.appCertHash) && this.pairedAt == pairedDevice.pairedAt && this.lastSeen == pairedDevice.lastSeen && Intrinsics.areEqual(this.fingerprint, pairedDevice.fingerprint) && Intrinsics.areEqual(this.permissions, pairedDevice.permissions) && this.revoked == pairedDevice.revoked;
        }

        public final String getAppCertHash() {
            return this.appCertHash;
        }

        public final JSONObject getFingerprint() {
            return this.fingerprint;
        }

        public final long getLastSeen() {
            return this.lastSeen;
        }

        public final long getPairedAt() {
            return this.pairedAt;
        }

        public final List<String> getPermissions() {
            return this.permissions;
        }

        public final String getPhoneId() {
            return this.phoneId;
        }

        public final String getPhoneName() {
            return this.phoneName;
        }

        public final boolean getRevoked() {
            return this.revoked;
        }

        public final String getSecretHash() {
            return this.secretHash;
        }

        public int hashCode() {
            return (((((((((((((((this.phoneId.hashCode() * 31) + this.phoneName.hashCode()) * 31) + this.secretHash.hashCode()) * 31) + this.appCertHash.hashCode()) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.pairedAt)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.lastSeen)) * 31) + this.fingerprint.hashCode()) * 31) + this.permissions.hashCode()) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.revoked);
        }

        public final void setLastSeen(long j) {
            this.lastSeen = j;
        }

        public final void setRevoked(boolean z) {
            this.revoked = z;
        }

        public String toString() {
            return "PairedDevice(phoneId=" + this.phoneId + ", phoneName=" + this.phoneName + ", secretHash=" + this.secretHash + ", appCertHash=" + this.appCertHash + ", pairedAt=" + this.pairedAt + ", lastSeen=" + this.lastSeen + ", fingerprint=" + this.fingerprint + ", permissions=" + this.permissions + ", revoked=" + this.revoked + ')';
        }

        public PairedDevice(String phoneId, String phoneName, String secretHash, String appCertHash, long j, long j2, JSONObject fingerprint, List<String> permissions, boolean z) {
            Intrinsics.checkNotNullParameter(phoneId, "phoneId");
            Intrinsics.checkNotNullParameter(phoneName, "phoneName");
            Intrinsics.checkNotNullParameter(secretHash, "secretHash");
            Intrinsics.checkNotNullParameter(appCertHash, "appCertHash");
            Intrinsics.checkNotNullParameter(fingerprint, "fingerprint");
            Intrinsics.checkNotNullParameter(permissions, "permissions");
            this.phoneId = phoneId;
            this.phoneName = phoneName;
            this.secretHash = secretHash;
            this.appCertHash = appCertHash;
            this.pairedAt = j;
            this.lastSeen = j2;
            this.fingerprint = fingerprint;
            this.permissions = permissions;
            this.revoked = z;
        }
    }

    /* JADX INFO: compiled from: PairingManager.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u000e\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006¢\u0006\u0002\u0010\bJ\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0006HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0006HÆ\u0003J1\u0010\u0013\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u0006HÆ\u0001J\u0013\u0010\u0014\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0017\u001a\u00020\u0018HÖ\u0001J\t\u0010\u0019\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\fR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\n¨\u0006\u001a"}, d2 = {"Lcom/weatherstartv/PairingManager$PairingSession;", "", "pairingId", "", "code", "createdAt", "", "expiresAt", "(Ljava/lang/String;Ljava/lang/String;JJ)V", "getCode", "()Ljava/lang/String;", "getCreatedAt", "()J", "getExpiresAt", "getPairingId", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class PairingSession {
        private final String code;
        private final long createdAt;
        private final long expiresAt;
        private final String pairingId;

        public static /* synthetic */ PairingSession copy$default(PairingSession pairingSession, String str, String str2, long j, long j2, int i, Object obj) {
            if ((i & 1) != 0) {
                str = pairingSession.pairingId;
            }
            if ((i & 2) != 0) {
                str2 = pairingSession.code;
            }
            String str3 = str2;
            if ((i & 4) != 0) {
                j = pairingSession.createdAt;
            }
            long j3 = j;
            if ((i & 8) != 0) {
                j2 = pairingSession.expiresAt;
            }
            return pairingSession.copy(str, str3, j3, j2);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getPairingId() {
            return this.pairingId;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getCode() {
            return this.code;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final long getCreatedAt() {
            return this.createdAt;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final long getExpiresAt() {
            return this.expiresAt;
        }

        public final PairingSession copy(String pairingId, String code, long createdAt, long expiresAt) {
            Intrinsics.checkNotNullParameter(pairingId, "pairingId");
            Intrinsics.checkNotNullParameter(code, "code");
            return new PairingSession(pairingId, code, createdAt, expiresAt);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PairingSession)) {
                return false;
            }
            PairingSession pairingSession = (PairingSession) other;
            return Intrinsics.areEqual(this.pairingId, pairingSession.pairingId) && Intrinsics.areEqual(this.code, pairingSession.code) && this.createdAt == pairingSession.createdAt && this.expiresAt == pairingSession.expiresAt;
        }

        public final String getCode() {
            return this.code;
        }

        public final long getCreatedAt() {
            return this.createdAt;
        }

        public final long getExpiresAt() {
            return this.expiresAt;
        }

        public final String getPairingId() {
            return this.pairingId;
        }

        public int hashCode() {
            return (((((this.pairingId.hashCode() * 31) + this.code.hashCode()) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.createdAt)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.expiresAt);
        }

        public String toString() {
            return "PairingSession(pairingId=" + this.pairingId + ", code=" + this.code + ", createdAt=" + this.createdAt + ", expiresAt=" + this.expiresAt + ')';
        }

        public PairingSession(String pairingId, String code, long j, long j2) {
            Intrinsics.checkNotNullParameter(pairingId, "pairingId");
            Intrinsics.checkNotNullParameter(code, "code");
            this.pairingId = pairingId;
            this.code = code;
            this.createdAt = j;
            this.expiresAt = j2;
        }
    }

    public final String getFrameId() {
        return (String) this.frameId.getValue();
    }

    public final PairingSession startPairing() throws JSONException {
        String strRandomHex = randomHex(32);
        String str = String.format("%06d", Arrays.copyOf(new Object[]{Integer.valueOf(this.rng.nextInt(DurationKt.NANOS_IN_MILLIS))}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        long jCurrentTimeMillis = System.currentTimeMillis();
        PairingSession pairingSession = new PairingSession(strRandomHex, str, jCurrentTimeMillis, jCurrentTimeMillis + PAIRING_TIMEOUT_MS);
        storeActivePairing(pairingSession);
        Log.d(TAG, "Pairing started: code=" + str + " id=" + StringsKt.take(strRandomHex, 8) + "...");
        return pairingSession;
    }

    public final String getQrPayload(String ip) throws JSONException {
        Intrinsics.checkNotNullParameter(ip, "ip");
        PairingSession activePairing = getActivePairing();
        if (activePairing == null) {
            return null;
        }
        return "freemeo://pair?id=" + activePairing.getPairingId() + "&code=" + activePairing.getCode() + "&ip=" + ip + "&port=8088&fid=" + getFrameId();
    }

    public final PairingSession getActivePairing() throws JSONException {
        PairingSession pairingSession;
        String string = this.prefs.getString(KEY_ACTIVE_SESSION, null);
        if (string == null) {
            return null;
        }
        try {
            JSONObject jSONObject = new JSONObject(string);
            String strOptString = jSONObject.optString("pairing_id", "");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            String strOptString2 = jSONObject.optString("code", "");
            Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
            pairingSession = new PairingSession(strOptString, strOptString2, jSONObject.optLong("created_at", 0L), jSONObject.optLong("expires_at", 0L));
        } catch (Exception unused) {
            pairingSession = null;
        }
        if (pairingSession == null || StringsKt.isBlank(pairingSession.getPairingId()) || StringsKt.isBlank(pairingSession.getCode())) {
            storeActivePairing(null);
            return null;
        }
        if (System.currentTimeMillis() <= pairingSession.getExpiresAt()) {
            return pairingSession;
        }
        Log.d(TAG, "Pairing session expired while reading active session");
        storeActivePairing(null);
        return null;
    }

    public final boolean completePairing(String pairingId, String phoneId, String phoneName, String appCertHash, JSONObject fingerprint, String signature, String timestamp, String nonce) throws JSONException {
        Intrinsics.checkNotNullParameter(pairingId, "pairingId");
        Intrinsics.checkNotNullParameter(phoneId, "phoneId");
        Intrinsics.checkNotNullParameter(phoneName, "phoneName");
        Intrinsics.checkNotNullParameter(appCertHash, "appCertHash");
        Intrinsics.checkNotNullParameter(fingerprint, "fingerprint");
        Intrinsics.checkNotNullParameter(signature, "signature");
        Intrinsics.checkNotNullParameter(timestamp, "timestamp");
        Intrinsics.checkNotNullParameter(nonce, "nonce");
        PairingSession activePairing = getActivePairing();
        if (activePairing == null || !Intrinsics.areEqual(activePairing.getPairingId(), pairingId)) {
            Log.w(TAG, "No active pairing session or ID mismatch");
            return false;
        }
        String strDeriveSecret = deriveSecret(activePairing.getCode(), activePairing.getPairingId(), getFrameId(), phoneId);
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("pairing_id", pairingId);
        jSONObject.put("phone_id", phoneId);
        jSONObject.put("phone_name", phoneName);
        jSONObject.put("app_cert_hash", appCertHash);
        jSONObject.put("fingerprint", fingerprint);
        String string = jSONObject.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        byte[] bytes = string.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        if (!Intrinsics.areEqual(hmacSha512("POST\n/api/pair/complete\n" + sha512(bytes) + '\n' + timestamp + '\n' + nonce + "\npair_complete", strDeriveSecret), signature)) {
            Log.w(TAG, "Pairing signature mismatch");
            return false;
        }
        String strSha512 = sha512(strDeriveSecret);
        if (strSha512 == null) {
            strSha512 = "";
        }
        storePairedDevice(new PairedDevice(phoneId, phoneName, strSha512, appCertHash, System.currentTimeMillis(), System.currentTimeMillis(), fingerprint, CollectionsKt.listOf((Object[]) new String[]{"upload", "control", "view"}), false));
        storeActivePairing(null);
        Log.d(TAG, "Device paired: " + phoneName + " (" + phoneId + ')');
        return true;
    }

    public final boolean verifyRequest(String phoneId, String timestamp, String nonce, String signature, String appCertHash, String method, String path, byte[] bodyBytes, String action) throws JSONException {
        Intrinsics.checkNotNullParameter(phoneId, "phoneId");
        Intrinsics.checkNotNullParameter(timestamp, "timestamp");
        Intrinsics.checkNotNullParameter(nonce, "nonce");
        Intrinsics.checkNotNullParameter(signature, "signature");
        Intrinsics.checkNotNullParameter(appCertHash, "appCertHash");
        Intrinsics.checkNotNullParameter(method, "method");
        Intrinsics.checkNotNullParameter(path, "path");
        Intrinsics.checkNotNullParameter(bodyBytes, "bodyBytes");
        Intrinsics.checkNotNullParameter(action, "action");
        PairedDevice pairedDevice = getPairedDevice(phoneId);
        if (pairedDevice == null) {
            Log.w(TAG, "Unknown device: " + phoneId);
            return false;
        }
        if (pairedDevice.getRevoked()) {
            Log.w(TAG, "Revoked device: " + phoneId);
            return false;
        }
        if (pairedDevice.getAppCertHash().length() > 0 && !Intrinsics.areEqual(appCertHash, pairedDevice.getAppCertHash())) {
            Log.w(TAG, "App cert mismatch for " + phoneId + " — possible tampered APK");
            return false;
        }
        Long longOrNull = StringsKt.toLongOrNull(timestamp);
        if (longOrNull == null) {
            return false;
        }
        long jLongValue = longOrNull.longValue();
        long jCurrentTimeMillis = System.currentTimeMillis() / ((long) 1000);
        if (Math.abs(jCurrentTimeMillis - jLongValue) > TIMESTAMP_WINDOW_S) {
            Log.w(TAG, "Timestamp out of window: " + jLongValue + " vs " + jCurrentTimeMillis);
            return false;
        }
        if (this.nonceRing.contains(nonce)) {
            Log.w(TAG, "Nonce replay detected: " + nonce);
            return false;
        }
        this.nonceRing.add(nonce);
        if (this.nonceRing.size() > 1000) {
            Iterator<String> it = this.nonceRing.iterator();
            int size = this.nonceRing.size() - 1000;
            for (int i = 0; i < size; i++) {
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                }
            }
        }
        Map<String, List<Long>> map = this.requestCounts;
        ArrayList arrayList = map.get(phoneId);
        if (arrayList == null) {
            arrayList = new ArrayList();
            map.put(phoneId, arrayList);
        }
        List<Long> list = arrayList;
        final long jCurrentTimeMillis2 = System.currentTimeMillis() - ((long) 60000);
        CollectionsKt.removeAll((List) list, (Function1) new Function1<Long, Boolean>() { // from class: com.weatherstartv.PairingManager.verifyRequest.2
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            {
                super(1);
            }

            public final Boolean invoke(long j) {
                return Boolean.valueOf(j < jCurrentTimeMillis2);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Boolean invoke(Long l) {
                return invoke(l.longValue());
            }
        });
        if (list.size() >= 60) {
            Log.w(TAG, "Rate limit exceeded for " + phoneId);
            return false;
        }
        list.add(Long.valueOf(System.currentTimeMillis()));
        String secretHash = pairedDevice.getSecretHash();
        String strSha512 = sha512(bodyBytes);
        if (strSha512 == null) {
            strSha512 = "";
        }
        if (!Intrinsics.areEqual(hmacSha512(method + '\n' + path + '\n' + strSha512 + '\n' + timestamp + '\n' + nonce + '\n' + action, secretHash), signature)) {
            Log.w(TAG, "Signature mismatch for " + phoneId);
            return false;
        }
        pairedDevice.setLastSeen(System.currentTimeMillis());
        storePairedDevice(pairedDevice);
        return true;
    }

    public final List<PairedDevice> getPairedDevices() {
        String string = this.prefs.getString(KEY_DEVICES, "[]");
        try {
            JSONArray jSONArray = new JSONArray(string != null ? string : "[]");
            IntRange intRangeUntil = RangesKt.until(0, jSONArray.length());
            ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRangeUntil, 10));
            Iterator<Integer> it = intRangeUntil.iterator();
            while (it.hasNext()) {
                JSONObject jSONObject = jSONArray.getJSONObject(((IntIterator) it).nextInt());
                Intrinsics.checkNotNullExpressionValue(jSONObject, "getJSONObject(...)");
                arrayList.add(parseDevice(jSONObject));
            }
            return arrayList;
        } catch (Exception unused) {
            return CollectionsKt.emptyList();
        }
    }

    public final PairedDevice getPairedDevice(String phoneId) {
        Object next;
        Intrinsics.checkNotNullParameter(phoneId, "phoneId");
        Iterator<T> it = getPairedDevices().iterator();
        while (it.hasNext()) {
            next = it.next();
            PairedDevice pairedDevice = (PairedDevice) next;
            if (Intrinsics.areEqual(pairedDevice.getPhoneId(), phoneId) && !pairedDevice.getRevoked()) {
                return (PairedDevice) next;
            }
        }
        next = null;
        return (PairedDevice) next;
    }

    public final boolean isDevicePaired(String phoneId) {
        Intrinsics.checkNotNullParameter(phoneId, "phoneId");
        return getPairedDevice(phoneId) != null;
    }

    public final void revokeDevice(String phoneId) throws JSONException {
        Object next;
        Intrinsics.checkNotNullParameter(phoneId, "phoneId");
        List<PairedDevice> mutableList = CollectionsKt.toMutableList((Collection) getPairedDevices());
        Iterator<T> it = mutableList.iterator();
        do {
            if (!it.hasNext()) {
                next = null;
                break;
            }
            next = it.next();
        } while (!Intrinsics.areEqual(((PairedDevice) next).getPhoneId(), phoneId));
        PairedDevice pairedDevice = (PairedDevice) next;
        if (pairedDevice != null) {
            pairedDevice.setRevoked(true);
        }
        storeAllDevices(mutableList);
        Log.d(TAG, "Revoked device: " + phoneId);
    }

    public final void revokeAll() {
        this.prefs.edit().putString(KEY_DEVICES, "[]").apply();
        Log.d(TAG, "All devices revoked");
    }

    public final boolean hasPairedDevices() {
        List<PairedDevice> pairedDevices = getPairedDevices();
        if ((pairedDevices instanceof Collection) && pairedDevices.isEmpty()) {
            return false;
        }
        Iterator<T> it = pairedDevices.iterator();
        while (it.hasNext()) {
            if (!((PairedDevice) it.next()).getRevoked()) {
                return true;
            }
        }
        return false;
    }

    private final void storePairedDevice(final PairedDevice device) throws JSONException {
        List<PairedDevice> mutableList = CollectionsKt.toMutableList((Collection) getPairedDevices());
        CollectionsKt.removeAll((List) mutableList, (Function1) new Function1<PairedDevice, Boolean>() { // from class: com.weatherstartv.PairingManager.storePairedDevice.1
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public final Boolean invoke(PairedDevice it) {
                Intrinsics.checkNotNullParameter(it, "it");
                return Boolean.valueOf(Intrinsics.areEqual(it.getPhoneId(), device.getPhoneId()));
            }
        });
        mutableList.add(device);
        storeAllDevices(mutableList);
    }

    private final void storeActivePairing(PairingSession session) throws JSONException {
        if (session == null) {
            this.prefs.edit().remove(KEY_ACTIVE_SESSION).apply();
            return;
        }
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("pairing_id", session.getPairingId());
        jSONObject.put("code", session.getCode());
        jSONObject.put("created_at", session.getCreatedAt());
        jSONObject.put("expires_at", session.getExpiresAt());
        this.prefs.edit().putString(KEY_ACTIVE_SESSION, jSONObject.toString()).apply();
    }

    private final void storeAllDevices(List<PairedDevice> devices) throws JSONException {
        JSONArray jSONArray = new JSONArray();
        for (PairedDevice pairedDevice : devices) {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("phone_id", pairedDevice.getPhoneId());
            jSONObject.put("phone_name", pairedDevice.getPhoneName());
            jSONObject.put("secret_hash", pairedDevice.getSecretHash());
            jSONObject.put("app_cert_hash", pairedDevice.getAppCertHash());
            jSONObject.put("paired_at", pairedDevice.getPairedAt());
            jSONObject.put("last_seen", pairedDevice.getLastSeen());
            jSONObject.put("fingerprint", pairedDevice.getFingerprint());
            jSONObject.put("permissions", new JSONArray((Collection) pairedDevice.getPermissions()));
            jSONObject.put("revoked", pairedDevice.getRevoked());
            jSONArray.put(jSONObject);
        }
        this.prefs.edit().putString(KEY_DEVICES, jSONArray.toString()).apply();
    }

    private final PairedDevice parseDevice(JSONObject j) throws JSONException {
        ArrayList arrayList = new ArrayList();
        JSONArray jSONArrayOptJSONArray = j.optJSONArray("permissions");
        if (jSONArrayOptJSONArray != null) {
            int length = jSONArrayOptJSONArray.length();
            for (int i = 0; i < length; i++) {
                String string = jSONArrayOptJSONArray.getString(i);
                Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                arrayList.add(string);
            }
        }
        String string2 = j.getString("phone_id");
        Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
        String strOptString = j.optString("phone_name", "Unknown");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        String strOptString2 = j.optString("secret_hash", "");
        Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
        String strOptString3 = j.optString("app_cert_hash", "");
        Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
        long jOptLong = j.optLong("paired_at", 0L);
        long jOptLong2 = j.optLong("last_seen", 0L);
        JSONObject jSONObjectOptJSONObject = j.optJSONObject("fingerprint");
        if (jSONObjectOptJSONObject == null) {
            jSONObjectOptJSONObject = new JSONObject();
        }
        JSONObject jSONObject = jSONObjectOptJSONObject;
        ArrayList arrayListListOf = arrayList;
        if (arrayListListOf.isEmpty()) {
            arrayListListOf = CollectionsKt.listOf((Object[]) new String[]{"upload", "control", "view"});
        }
        return new PairedDevice(string2, strOptString, strOptString2, strOptString3, jOptLong, jOptLong2, jSONObject, arrayListListOf, j.optBoolean("revoked", false));
    }

    public final String deriveSecret(String code, String pairingId, String frameId, String phoneId) {
        Intrinsics.checkNotNullParameter(code, "code");
        Intrinsics.checkNotNullParameter(pairingId, "pairingId");
        Intrinsics.checkNotNullParameter(frameId, "frameId");
        Intrinsics.checkNotNullParameter(phoneId, "phoneId");
        String str = code + '|' + pairingId + '|' + frameId + '|' + phoneId;
        String strSha512 = sha512(frameId + phoneId);
        if (strSha512 == null) {
            strSha512 = "";
        }
        return hmacSha512("freemeo-pair-v1", hmacSha512(str, strSha512));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final String sha512(String input) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-512");
            byte[] bytes = input.getBytes(Charsets.UTF_8);
            Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            byte[] bArrDigest = messageDigest.digest(bytes);
            Intrinsics.checkNotNull(bArrDigest);
            return ArraysKt.joinToString$default(bArrDigest, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, (Function1) new Function1<Byte, CharSequence>() { // from class: com.weatherstartv.PairingManager.sha512.1
                public final CharSequence invoke(byte b) {
                    String str = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
                    Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                    return str;
                }

                @Override // kotlin.jvm.functions.Function1
                public /* bridge */ /* synthetic */ CharSequence invoke(Byte b) {
                    return invoke(b.byteValue());
                }
            }, 30, (Object) null);
        } catch (Exception unused) {
            return null;
        }
    }

    private final String sha512(byte[] input) {
        try {
            byte[] bArrDigest = MessageDigest.getInstance("SHA-512").digest(input);
            Intrinsics.checkNotNullExpressionValue(bArrDigest, "digest(...)");
            return ArraysKt.joinToString$default(bArrDigest, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, (Function1) new Function1<Byte, CharSequence>() { // from class: com.weatherstartv.PairingManager.sha512.2
                public final CharSequence invoke(byte b) {
                    String str = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
                    Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                    return str;
                }

                @Override // kotlin.jvm.functions.Function1
                public /* bridge */ /* synthetic */ CharSequence invoke(Byte b) {
                    return invoke(b.byteValue());
                }
            }, 30, (Object) null);
        } catch (Exception unused) {
            return null;
        }
    }

    private final String hmacSha512(String data, String key) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac mac = Mac.getInstance("HmacSHA512");
        byte[] bytes = key.getBytes(Charsets.US_ASCII);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        mac.init(new SecretKeySpec(bytes, "HmacSHA512"));
        byte[] bytes2 = data.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes2, "getBytes(...)");
        byte[] bArrDoFinal = mac.doFinal(bytes2);
        Intrinsics.checkNotNullExpressionValue(bArrDoFinal, "doFinal(...)");
        return ArraysKt.joinToString$default(bArrDoFinal, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, (Function1) new Function1<Byte, CharSequence>() { // from class: com.weatherstartv.PairingManager.hmacSha512.1
            public final CharSequence invoke(byte b) {
                String str = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
                Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                return str;
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ CharSequence invoke(Byte b) {
                return invoke(b.byteValue());
            }
        }, 30, (Object) null);
    }

    private final String randomHex(int bytes) {
        byte[] bArr = new byte[bytes];
        this.rng.nextBytes(bArr);
        return ArraysKt.joinToString$default(bArr, (CharSequence) "", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, (Function1) new Function1<Byte, CharSequence>() { // from class: com.weatherstartv.PairingManager.randomHex.1
            public final CharSequence invoke(byte b) {
                String str = String.format("%02x", Arrays.copyOf(new Object[]{Byte.valueOf(b)}, 1));
                Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                return str;
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ CharSequence invoke(Byte b) {
                return invoke(b.byteValue());
            }
        }, 30, (Object) null);
    }
}
