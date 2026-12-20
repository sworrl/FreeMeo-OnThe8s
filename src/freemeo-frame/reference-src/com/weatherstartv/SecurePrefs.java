package com.weatherstartv;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Base64;
import android.util.Log;
import java.security.KeyStore;
import java.util.List;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SecurePrefs.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0004\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u000f\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u0010\u001a\u00020\u0004H\u0002J\u0012\u0010\u0011\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u0012\u001a\u00020\u0004H\u0002J\u0006\u0010\u0013\u001a\u00020\u0004J\n\u0010\u0014\u001a\u0004\u0018\u00010\fH\u0002J\u0010\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0018H\u0002J\u0018\u0010\u0019\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u001a\u001a\u00020\u0004J\u0016\u0010\u001b\u001a\u00020\u000e2\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u001a\u001a\u00020\u0004J\u000e\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u0017\u001a\u00020\u0018J\u001e\u0010\u001e\u001a\u00020\u001d2\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u001a\u001a\u00020\u00042\u0006\u0010\u001f\u001a\u00020\u0004J\u0016\u0010 \u001a\u00020\u001d2\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u001a\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006!"}, d2 = {"Lcom/weatherstartv/SecurePrefs;", "", "()V", "AES_GCM", "", "GCM_TAG_LENGTH", "", "KEYSTORE_ALIAS_AES", "KEYSTORE_ALIAS_CHACHA", "KEYSTORE_PROVIDER", "PREFS_NAME", "secretKey", "Ljavax/crypto/SecretKey;", "useChaCha20", "", "decrypt", "encoded", "encrypt", "plaintext", "getEncryptionInfo", "getOrCreateKey", "getPrefs", "Landroid/content/SharedPreferences;", "context", "Landroid/content/Context;", "getSecure", "key", "has", "migrateFromPlaintext", "", "putSecure", "value", "remove", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SecurePrefs {
    private static final String AES_GCM = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;
    public static final SecurePrefs INSTANCE = new SecurePrefs();
    private static final String KEYSTORE_ALIAS_AES = "onthe8s_secure_aes";
    private static final String KEYSTORE_ALIAS_CHACHA = "onthe8s_secure_chacha";
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String PREFS_NAME = "secure_prefs";
    private static SecretKey secretKey;
    private static boolean useChaCha20;

    private SecurePrefs() {
    }

    private final SecretKey getOrCreateKey() {
        SecretKey secretKey2 = secretKey;
        if (secretKey2 != null) {
            return secretKey2;
        }
        if (Build.VERSION.SDK_INT < 23) {
            return null;
        }
        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
            keyStore.load(null);
            if (keyStore.containsAlias(KEYSTORE_ALIAS_AES)) {
                KeyStore.Entry entry = keyStore.getEntry(KEYSTORE_ALIAS_AES, null);
                KeyStore.SecretKeyEntry secretKeyEntry = entry instanceof KeyStore.SecretKeyEntry ? (KeyStore.SecretKeyEntry) entry : null;
                SecretKey secretKey3 = secretKeyEntry != null ? secretKeyEntry.getSecretKey() : null;
                secretKey = secretKey3;
                return secretKey3;
            }
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES", KEYSTORE_PROVIDER);
            SecurePrefs$$ExternalSyntheticApiModelOutline0.m$1();
            keyGenerator.init(SecurePrefs$$ExternalSyntheticApiModelOutline0.m(KEYSTORE_ALIAS_AES, 3).setBlockModes("GCM").setEncryptionPaddings("NoPadding").setKeySize(256).build());
            secretKey = keyGenerator.generateKey();
            Log.d("SecurePrefs", "Created AES-256-GCM key (API " + Build.VERSION.SDK_INT + ')');
            return secretKey;
        } catch (Exception e) {
            Log.e("SecurePrefs", "KeyStore error: " + e.getMessage());
            return null;
        }
    }

    public final String getEncryptionInfo() {
        if (Build.VERSION.SDK_INT >= 28) {
            return "AES-256-GCM (ChaCha20 available via Tink)";
        }
        if (Build.VERSION.SDK_INT >= 23) {
            return "AES-256-GCM (hardware KeyStore)";
        }
        return "Base64 obfuscation (API " + Build.VERSION.SDK_INT + ')';
    }

    private final String encrypt(String plaintext) {
        SecretKey orCreateKey = getOrCreateKey();
        if (orCreateKey == null) {
            return null;
        }
        try {
            Cipher cipher = Cipher.getInstance(AES_GCM);
            cipher.init(1, orCreateKey);
            byte[] iv = cipher.getIV();
            byte[] bytes = plaintext.getBytes(Charsets.UTF_8);
            Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            byte[] bArrDoFinal = cipher.doFinal(bytes);
            return "aes:" + Base64.encodeToString(iv, 2) + ':' + Base64.encodeToString(bArrDoFinal, 2);
        } catch (Exception e) {
            Log.e("SecurePrefs", "Encrypt error: " + e.getMessage());
            return null;
        }
    }

    private final String decrypt(String encoded) {
        SecretKey orCreateKey = getOrCreateKey();
        if (orCreateKey == null) {
            return null;
        }
        try {
            if (StringsKt.startsWith$default(encoded, "aes:", false, 2, (Object) null)) {
                encoded = StringsKt.removePrefix(encoded, (CharSequence) "aes:");
            }
            List listSplit$default = StringsKt.split$default((CharSequence) encoded, new String[]{":"}, false, 2, 2, (Object) null);
            if (listSplit$default.size() != 2) {
                return null;
            }
            byte[] bArrDecode = Base64.decode((String) listSplit$default.get(0), 2);
            byte[] bArrDecode2 = Base64.decode((String) listSplit$default.get(1), 2);
            Cipher cipher = Cipher.getInstance(AES_GCM);
            cipher.init(2, orCreateKey, new GCMParameterSpec(128, bArrDecode));
            byte[] bArrDoFinal = cipher.doFinal(bArrDecode2);
            Intrinsics.checkNotNullExpressionValue(bArrDoFinal, "doFinal(...)");
            return new String(bArrDoFinal, Charsets.UTF_8);
        } catch (Exception e) {
            Log.e("SecurePrefs", "Decrypt error: " + e.getMessage());
            return null;
        }
    }

    private final SharedPreferences getPrefs(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS_NAME, 0);
        Intrinsics.checkNotNullExpressionValue(sharedPreferences, "getSharedPreferences(...)");
        return sharedPreferences;
    }

    public final void putSecure(Context context, String key, String value) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(key, "key");
        Intrinsics.checkNotNullParameter(value, "value");
        String strEncrypt = encrypt(value);
        if (strEncrypt != null) {
            getPrefs(context).edit().putString(key, strEncrypt).apply();
            return;
        }
        byte[] bytes = value.getBytes(Charsets.UTF_8);
        Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
        String strEncodeToString = Base64.encodeToString(bytes, 2);
        getPrefs(context).edit().putString(key, "b64:" + strEncodeToString).apply();
    }

    public final String getSecure(Context context, String key) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(key, "key");
        String string = getPrefs(context).getString(key, null);
        if (string == null) {
            return null;
        }
        if (StringsKt.startsWith$default(string, "b64:", false, 2, (Object) null)) {
            try {
                byte[] bArrDecode = Base64.decode(StringsKt.removePrefix(string, (CharSequence) "b64:"), 2);
                Intrinsics.checkNotNullExpressionValue(bArrDecode, "decode(...)");
                return new String(bArrDecode, Charsets.UTF_8);
            } catch (Exception unused) {
                return null;
            }
        }
        return decrypt(string);
    }

    public final void remove(Context context, String key) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(key, "key");
        getPrefs(context).edit().remove(key).apply();
    }

    public final boolean has(Context context, String key) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(key, "key");
        return getPrefs(context).contains(key);
    }

    public final void migrateFromPlaintext(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getSharedPreferences("music_api", 0).getString("api_key", null);
        if (string != null && !has(context, "ote_api_key")) {
            putSecure(context, "ote_api_key", string);
            Log.d("SecurePrefs", "Migrated OTE API key to secure storage");
        }
        SharedPreferences sharedPreferences = context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        String string2 = sharedPreferences.getString("google_api_key", null);
        if (string2 != null && !has(context, "google_api_key")) {
            putSecure(context, "google_api_key", string2);
            sharedPreferences.edit().remove("google_api_key").apply();
            Log.d("SecurePrefs", "Migrated Google API key to secure storage");
        }
        SharedPreferences sharedPreferences2 = context.getSharedPreferences("google_photos", 0);
        for (String str : CollectionsKt.listOf((Object[]) new String[]{"access_token", "refresh_token", "client_id"})) {
            String string3 = sharedPreferences2.getString(str, null);
            if (string3 != null) {
                if (!has(context, "photos_" + str)) {
                    putSecure(context, "photos_" + str, string3);
                    sharedPreferences2.edit().remove(str).apply();
                }
            }
        }
    }
}
