package com.weatherstartv;

import android.content.Context;
import android.util.Log;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.Security;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.internal.Intrinsics;
import org.conscrypt.Conscrypt;

/* JADX INFO: compiled from: OteTls.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u000e\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\"\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\t¨\u0006\u000e"}, d2 = {"Lcom/weatherstartv/OteTls;", "", "()V", "TAG", "", "<set-?>", "Ljavax/net/ssl/SSLContext;", "sslContext", "getSslContext", "()Ljavax/net/ssl/SSLContext;", "init", "", "context", "Landroid/content/Context;", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class OteTls {
    public static final OteTls INSTANCE = new OteTls();
    private static final String TAG = "OteTls";
    private static SSLContext sslContext;

    public final SSLContext getSslContext() {
        return sslContext;
    }

    private OteTls() {
    }

    public final synchronized void init(Context context) {
        try {
            Intrinsics.checkNotNullParameter(context, "context");
            if (sslContext != null) {
                return;
            }
            try {
                Security.insertProviderAt(Conscrypt.newProvider(), 1);
                CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
                KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
                keyStore.load(null, null);
                int i = 0;
                for (Object obj : CollectionsKt.listOf((Object[]) new Integer[]{Integer.valueOf(R.raw.isrg_root_x1), Integer.valueOf(R.raw.isrg_root_x2)})) {
                    int i2 = i + 1;
                    if (i < 0) {
                        CollectionsKt.throwIndexOverflow();
                    }
                    InputStream inputStreamOpenRawResource = context.getResources().openRawResource(((Number) obj).intValue());
                    try {
                        keyStore.setCertificateEntry("isrg_" + i, certificateFactory.generateCertificate(inputStreamOpenRawResource));
                        Unit unit = Unit.INSTANCE;
                        CloseableKt.closeFinally(inputStreamOpenRawResource, null);
                        i = i2;
                    } catch (Throwable th) {
                        try {
                            throw th;
                        } catch (Throwable th2) {
                            CloseableKt.closeFinally(inputStreamOpenRawResource, th);
                            throw th2;
                        }
                    }
                }
                TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
                trustManagerFactory.init((KeyStore) null);
                TrustManagerFactory trustManagerFactory2 = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
                trustManagerFactory2.init(keyStore);
                TrustManager[] trustManagers = trustManagerFactory.getTrustManagers();
                Intrinsics.checkNotNullExpressionValue(trustManagers, "getTrustManagers(...)");
                TrustManager[] trustManagers2 = trustManagerFactory2.getTrustManagers();
                Intrinsics.checkNotNullExpressionValue(trustManagers2, "getTrustManagers(...)");
                Object[] objArrPlus = ArraysKt.plus((Object[]) trustManagers, (Object[]) trustManagers2);
                ArrayList arrayList = new ArrayList();
                for (Object obj2 : objArrPlus) {
                    if (obj2 instanceof X509TrustManager) {
                        arrayList.add(obj2);
                    }
                }
                final ArrayList arrayList2 = arrayList;
                X509TrustManager x509TrustManager = new X509TrustManager() { // from class: com.weatherstartv.OteTls$init$composedTm$1
                    @Override // javax.net.ssl.X509TrustManager
                    public void checkClientTrusted(X509Certificate[] c, String t) {
                        Intrinsics.checkNotNullParameter(c, "c");
                        Intrinsics.checkNotNullParameter(t, "t");
                    }

                    @Override // javax.net.ssl.X509TrustManager
                    public void checkServerTrusted(X509Certificate[] c, String t) throws CertificateException {
                        Intrinsics.checkNotNullParameter(c, "c");
                        Intrinsics.checkNotNullParameter(t, "t");
                        Iterator<X509TrustManager> it = arrayList2.iterator();
                        CertificateException certificateException = null;
                        while (it.hasNext()) {
                            try {
                                it.next().checkServerTrusted(c, t);
                                return;
                            } catch (CertificateException e) {
                                certificateException = e;
                            }
                        }
                        if (certificateException == null) {
                            throw new CertificateException("untrusted chain");
                        }
                    }

                    @Override // javax.net.ssl.X509TrustManager
                    public X509Certificate[] getAcceptedIssuers() {
                        List<X509TrustManager> list = arrayList2;
                        ArrayList arrayList3 = new ArrayList();
                        Iterator<T> it = list.iterator();
                        while (it.hasNext()) {
                            X509Certificate[] acceptedIssuers = ((X509TrustManager) it.next()).getAcceptedIssuers();
                            Intrinsics.checkNotNullExpressionValue(acceptedIssuers, "getAcceptedIssuers(...)");
                            CollectionsKt.addAll(arrayList3, ArraysKt.toList(acceptedIssuers));
                        }
                        return (X509Certificate[]) arrayList3.toArray(new X509Certificate[0]);
                    }
                };
                SSLContext sSLContext = SSLContext.getInstance("TLS");
                sSLContext.init(null, new OteTls$init$composedTm$1[]{x509TrustManager}, null);
                HttpsURLConnection.setDefaultSSLSocketFactory(sSLContext.getSocketFactory());
                sslContext = sSLContext;
            } catch (Exception e) {
                Log.w(TAG, "TLS init failed: " + e.getMessage());
            }
        } catch (Throwable th3) {
            throw th3;
        }
    }
}
