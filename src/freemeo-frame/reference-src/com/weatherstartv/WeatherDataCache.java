package com.weatherstartv;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.exifinterface.media.ExifInterface;
import com.google.common.net.HttpHeaders;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Marker;

/* JADX INFO: compiled from: WeatherDataCache.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\n\n\u0002\u0010\u000b\n\u0002\b6\n\u0002\u0010 \n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b;\n\u0002\u0010\u0006\n\u0002\bh\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0007\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010ñ\u0001\u001a\u00020\b2\u0007\u0010ò\u0001\u001a\u00020\bH\u0002J\u0012\u0010ó\u0001\u001a\u00020\u00132\u0007\u0010ò\u0001\u001a\u00020\bH\u0002J2\u0010ô\u0001\u001a\u00030õ\u00012\b\u0010ö\u0001\u001a\u00030÷\u00012\t\b\u0002\u0010ø\u0001\u001a\u00020\u00132\u0013\b\u0002\u0010ù\u0001\u001a\f\u0012\u0005\u0012\u00030õ\u0001\u0018\u00010ú\u0001J\n\u0010û\u0001\u001a\u00030õ\u0001H\u0002J\n\u0010ü\u0001\u001a\u00030õ\u0001H\u0002J\n\u0010ý\u0001\u001a\u00030õ\u0001H\u0002J\u001e\u0010þ\u0001\u001a\u00030õ\u00012\b\u0010ÿ\u0001\u001a\u00030\u008c\u00012\b\u0010\u0080\u0002\u001a\u00030\u008c\u0001H\u0002J\u001e\u0010\u0081\u0002\u001a\u00030õ\u00012\b\u0010ÿ\u0001\u001a\u00030\u008c\u00012\b\u0010\u0080\u0002\u001a\u00030\u008c\u0001H\u0002J\u0015\u0010\u0082\u0002\u001a\u0005\u0018\u00010\u0083\u00022\u0007\u0010\u0084\u0002\u001a\u00020\bH\u0002J\b\u0010\u0085\u0002\u001a\u00030õ\u0001J\u0012\u0010\u0086\u0002\u001a\u00020\u00132\u0007\u0010\u0087\u0002\u001a\u00020\bH\u0002J\u0007\u0010\u0088\u0002\u001a\u00020\u0013J\u001e\u0010\u0089\u0002\u001a\u00030õ\u00012\b\u0010ÿ\u0001\u001a\u00030\u008c\u00012\b\u0010\u0080\u0002\u001a\u00030\u008c\u0001H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000b\u0010\f\"\u0004\b\r\u0010\u000eR\u001a\u0010\u000f\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0010\u0010\f\"\u0004\b\u0011\u0010\u000eR\u001a\u0010\u0012\u001a\u00020\u0013X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0014\u0010\u0015\"\u0004\b\u0016\u0010\u0017R\u001a\u0010\u0018\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0019\u0010\f\"\u0004\b\u001a\u0010\u000eR\u001a\u0010\u001b\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001c\u0010\f\"\u0004\b\u001d\u0010\u000eR\u001a\u0010\u001e\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001f\u0010\f\"\u0004\b \u0010\u000eR\u001a\u0010!\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\"\u0010\f\"\u0004\b#\u0010\u000eR\u001a\u0010$\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b%\u0010\f\"\u0004\b&\u0010\u000eR\u001a\u0010'\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b(\u0010\f\"\u0004\b)\u0010\u000eR\u001a\u0010*\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b+\u0010\f\"\u0004\b,\u0010\u000eR\u000e\u0010-\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010.\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b/\u0010\f\"\u0004\b0\u0010\u000eR\u001a\u00101\u001a\u00020\u0013X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b2\u0010\u0015\"\u0004\b3\u0010\u0017R\u001a\u00104\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b5\u0010\f\"\u0004\b6\u0010\u000eR\u001a\u00107\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b8\u0010\f\"\u0004\b9\u0010\u000eR\u000e\u0010:\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010;\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010<\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b=\u0010\f\"\u0004\b>\u0010\u000eR\u001a\u0010?\u001a\u00020\u0013X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b@\u0010\u0015\"\u0004\bA\u0010\u0017R\u001a\u0010B\u001a\u00020\u0013X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bC\u0010\u0015\"\u0004\bD\u0010\u0017R\u001a\u0010E\u001a\u00020\u0013X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bF\u0010\u0015\"\u0004\bG\u0010\u0017R\u0010\u0010H\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R \u0010I\u001a\b\u0012\u0004\u0012\u00020\b0JX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bK\u0010L\"\u0004\bM\u0010NR \u0010O\u001a\b\u0012\u0004\u0012\u00020P0JX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bQ\u0010L\"\u0004\bR\u0010NR \u0010S\u001a\b\u0012\u0004\u0012\u00020P0JX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bT\u0010L\"\u0004\bU\u0010NR\u001a\u0010V\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bW\u0010\f\"\u0004\bX\u0010\u000eR\u001a\u0010Y\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bZ\u0010\f\"\u0004\b[\u0010\u000eR \u0010\\\u001a\b\u0012\u0004\u0012\u00020\b0JX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b]\u0010L\"\u0004\b^\u0010NR\u001a\u0010_\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b`\u0010\f\"\u0004\ba\u0010\u000eR\u001a\u0010b\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bc\u0010\f\"\u0004\bd\u0010\u000eR\u001a\u0010e\u001a\u00020\u0013X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\be\u0010\u0015\"\u0004\bf\u0010\u0017R\u001a\u0010g\u001a\u00020\u0013X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bg\u0010\u0015\"\u0004\bh\u0010\u0017R\u001a\u0010i\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bj\u0010\f\"\u0004\bk\u0010\u000eR\u000e\u0010l\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010m\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bn\u0010\f\"\u0004\bo\u0010\u000eR\u001a\u0010p\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bq\u0010\f\"\u0004\br\u0010\u000eR\u001a\u0010s\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bt\u0010\f\"\u0004\bu\u0010\u000eR\u001a\u0010v\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bw\u0010\f\"\u0004\bx\u0010\u000eR\u001a\u0010y\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bz\u0010\f\"\u0004\b{\u0010\u000eR\u001a\u0010|\u001a\u00020\bX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b}\u0010\f\"\u0004\b~\u0010\u000eR\u001c\u0010\u007f\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b\u0080\u0001\u0010\f\"\u0005\b\u0081\u0001\u0010\u000eR\u001d\u0010\u0082\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b\u0083\u0001\u0010\f\"\u0005\b\u0084\u0001\u0010\u000eR\u001d\u0010\u0085\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b\u0086\u0001\u0010\f\"\u0005\b\u0087\u0001\u0010\u000eR\u001d\u0010\u0088\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b\u0089\u0001\u0010\f\"\u0005\b\u008a\u0001\u0010\u000eR\u0010\u0010\u008b\u0001\u001a\u00030\u008c\u0001X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u008d\u0001\u001a\u00030\u008c\u0001X\u0082\u000e¢\u0006\u0002\n\u0000R \u0010\u008e\u0001\u001a\u00030\u008c\u0001X\u0086\u000e¢\u0006\u0012\n\u0000\u001a\u0006\b\u008f\u0001\u0010\u0090\u0001\"\u0006\b\u0091\u0001\u0010\u0092\u0001R\u001d\u0010\u0093\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b\u0094\u0001\u0010\f\"\u0005\b\u0095\u0001\u0010\u000eR \u0010\u0096\u0001\u001a\u00030\u008c\u0001X\u0086\u000e¢\u0006\u0012\n\u0000\u001a\u0006\b\u0097\u0001\u0010\u0090\u0001\"\u0006\b\u0098\u0001\u0010\u0092\u0001R\u001d\u0010\u0099\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b\u009a\u0001\u0010\f\"\u0005\b\u009b\u0001\u0010\u000eR\u001d\u0010\u009c\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b\u009d\u0001\u0010\f\"\u0005\b\u009e\u0001\u0010\u000eR\u001d\u0010\u009f\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b \u0001\u0010\f\"\u0005\b¡\u0001\u0010\u000eR\u001d\u0010¢\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b£\u0001\u0010\f\"\u0005\b¤\u0001\u0010\u000eR\u001d\u0010¥\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b¦\u0001\u0010\f\"\u0005\b§\u0001\u0010\u000eR\u001d\u0010¨\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b©\u0001\u0010\f\"\u0005\bª\u0001\u0010\u000eR\u001d\u0010«\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b¬\u0001\u0010\f\"\u0005\b\u00ad\u0001\u0010\u000eR\u0011\u0010®\u0001\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001d\u0010¯\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b°\u0001\u0010\f\"\u0005\b±\u0001\u0010\u000eR\u001d\u0010²\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b³\u0001\u0010\f\"\u0005\b´\u0001\u0010\u000eR\u001d\u0010µ\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b¶\u0001\u0010\f\"\u0005\b·\u0001\u0010\u000eR\u001d\u0010¸\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b¹\u0001\u0010\f\"\u0005\bº\u0001\u0010\u000eR\u001d\u0010»\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b¼\u0001\u0010\f\"\u0005\b½\u0001\u0010\u000eR\u001d\u0010¾\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b¿\u0001\u0010\f\"\u0005\bÀ\u0001\u0010\u000eR\u001d\u0010Á\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bÂ\u0001\u0010\f\"\u0005\bÃ\u0001\u0010\u000eR\u001d\u0010Ä\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bÅ\u0001\u0010\f\"\u0005\bÆ\u0001\u0010\u000eR\u001d\u0010Ç\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bÈ\u0001\u0010\f\"\u0005\bÉ\u0001\u0010\u000eR\u001d\u0010Ê\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bË\u0001\u0010\f\"\u0005\bÌ\u0001\u0010\u000eR\u001d\u0010Í\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bÎ\u0001\u0010\f\"\u0005\bÏ\u0001\u0010\u000eR\u001d\u0010Ð\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bÑ\u0001\u0010\f\"\u0005\bÒ\u0001\u0010\u000eR\u001d\u0010Ó\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bÔ\u0001\u0010\f\"\u0005\bÕ\u0001\u0010\u000eR\u001d\u0010Ö\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\b×\u0001\u0010\f\"\u0005\bØ\u0001\u0010\u000eR\u001d\u0010Ù\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bÚ\u0001\u0010\f\"\u0005\bÛ\u0001\u0010\u000eR\u001d\u0010Ü\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bÝ\u0001\u0010\f\"\u0005\bÞ\u0001\u0010\u000eR\u001d\u0010ß\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bà\u0001\u0010\f\"\u0005\bá\u0001\u0010\u000eR\u001d\u0010â\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bã\u0001\u0010\f\"\u0005\bä\u0001\u0010\u000eR\u001d\u0010å\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bæ\u0001\u0010\f\"\u0005\bç\u0001\u0010\u000eR\u001d\u0010è\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bé\u0001\u0010\f\"\u0005\bê\u0001\u0010\u000eR\u001d\u0010ë\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bì\u0001\u0010\f\"\u0005\bí\u0001\u0010\u000eR\u001d\u0010î\u0001\u001a\u00020\bX\u0086\u000e¢\u0006\u0010\n\u0000\u001a\u0005\bï\u0001\u0010\f\"\u0005\bð\u0001\u0010\u000e¨\u0006\u008a\u0002"}, d2 = {"Lcom/weatherstartv/WeatherDataCache;", "", "()V", "CACHE_MS", "", "CACHE_MS_FAST", "FAST_POLL_WINDOW_MS", "NWS_BASE", "", "TAG", "aqi", "getAqi", "()Ljava/lang/String;", "setAqi", "(Ljava/lang/String;)V", "aqiCategory", "getAqiCategory", "setAqiCategory", "auroraActive", "", "getAuroraActive", "()Z", "setAuroraActive", "(Z)V", "cape", "getCape", "setCape", "city", "getCity", "setCity", "cloudCover", "getCloudCover", "setCloudCover", "cloudCoverHigh", "getCloudCoverHigh", "setCloudCoverHigh", "cloudCoverLow", "getCloudCoverLow", "setCloudCoverLow", "cloudCoverMid", "getCloudCoverMid", "setCloudCoverMid", "condition", "getCondition", "setCondition", "conditionChangedAt", "dewPoint", "getDewPoint", "setDewPoint", "distantStormActive", "getDistantStormActive", "setDistantStormActive", "distantStormAzimuth", "getDistantStormAzimuth", "setDistantStormAzimuth", "feelsLike", "getFeelsLike", "setFeelsLike", "fetching", "forecastUrl", "geomagneticScale", "getGeomagneticScale", "setGeomagneticScale", "hasRainbow42Deg", "getHasRainbow42Deg", "setHasRainbow42Deg", "hasSolarHalo22Deg", "getHasSolarHalo22Deg", "setHasSolarHalo22Deg", "hasSunDogsParhelia", "getHasSunDogsParhelia", "setHasSunDogsParhelia", "hourlyForecastUrl", "hourlyLabels", "", "getHourlyLabels", "()Ljava/util/List;", "setHourlyLabels", "(Ljava/util/List;)V", "hourlyPrecip", "", "getHourlyPrecip", "setHourlyPrecip", "hourlyTemps", "getHourlyTemps", "setHourlyTemps", "humidity", "getHumidity", "setHumidity", "icsCode", "getIcsCode", "setIcsCode", "icsColors", "getIcsColors", "setIcsColors", "icsDescription", "getIcsDescription", "setIcsDescription", "icsName", "getIcsName", "setIcsName", "isMoonUp", "setMoonUp", "isSunUp", "setSunUp", "kpIndex", "getKpIndex", "setKpIndex", "lastFetch", "moonAltitude", "getMoonAltitude", "setMoonAltitude", "moonAzimuth", "getMoonAzimuth", "setMoonAzimuth", "moonIllumination", "getMoonIllumination", "setMoonIllumination", "moonPhaseName", "getMoonPhaseName", "setMoonPhaseName", "nextPrecipLabel", "getNextPrecipLabel", "setNextPrecipLabel", "pollenGrass", "getPollenGrass", "setPollenGrass", "pollenTree", "getPollenTree", "setPollenTree", "pollenWeed", "getPollenWeed", "setPollenWeed", "precipProb", "getPrecipProb", "setPrecipProb", "pressure", "getPressure", "setPressure", "resolvedLat", "", "resolvedLon", "semaphoreLeftAngle", "getSemaphoreLeftAngle", "()D", "setSemaphoreLeftAngle", "(D)V", "semaphoreMeaning", "getSemaphoreMeaning", "setSemaphoreMeaning", "semaphoreRightAngle", "getSemaphoreRightAngle", "setSemaphoreRightAngle", "semaphoreSymbol", "getSemaphoreSymbol", "setSemaphoreSymbol", "skyReddeningFactor", "getSkyReddeningFactor", "setSkyReddeningFactor", "solarFlareClass", "getSolarFlareClass", "setSolarFlareClass", "solarPhase", "getSolarPhase", "setSolarPhase", "solarWindSpeed", "getSolarWindSpeed", "setSolarWindSpeed", "sourcesUsed", "getSourcesUsed", "setSourcesUsed", "state", "getState", "setState", "stationId", "stormglassColorHex", "getStormglassColorHex", "setStormglassColorHex", "stormglassForecast", "getStormglassForecast", "setStormglassForecast", "stormglassMorphology", "getStormglassMorphology", "setStormglassMorphology", "sunAltitude", "getSunAltitude", "setSunAltitude", "sunAzimuth", "getSunAzimuth", "setSunAzimuth", "sunrise", "getSunrise", "setSunrise", "sunset", "getSunset", "setSunset", "temp", "getTemp", "setTemp", "timeZone", "getTimeZone", "setTimeZone", "todayCond", "getTodayCond", "setTodayCond", "todayHi", "getTodayHi", "setTodayHi", "todayLo", "getTodayLo", "setTodayLo", "tomorrowCond", "getTomorrowCond", "setTomorrowCond", "tomorrowDay", "getTomorrowDay", "setTomorrowDay", "tomorrowHi", "getTomorrowHi", "setTomorrowHi", "tomorrowLo", "getTomorrowLo", "setTomorrowLo", "turbidityIndex", "getTurbidityIndex", "setTurbidityIndex", "uvIndex", "getUvIndex", "setUvIndex", "visibility", "getVisibility", "setVisibility", "windDir", "getWindDir", "setWindDir", "windGust", "getWindGust", "setWindGust", "windSpeed", "getWindSpeed", "setWindSpeed", "classifyPrecip", "forecast", "containsPrecip", "fetchAsync", "", "context", "Landroid/content/Context;", "force", "onComplete", "Lkotlin/Function0;", "fetchCurrentObservation", "fetchForecast", "fetchHourlyForecast", "fetchOpenMeteoStrata", LocationBridge.KEY_LAT, LocationBridge.KEY_LON, "fetchSunriseSunset", "httpGet", "Lorg/json/JSONObject;", "urlStr", "invalidateLocation", "isPrecipCondition", "cond", "needsRefresh", "resolveStation", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class WeatherDataCache {
    private static final long CACHE_MS = 180000;
    private static final long CACHE_MS_FAST = 90000;
    private static final long FAST_POLL_WINDOW_MS = 900000;
    private static final String NWS_BASE = "https://api.weather.gov";
    private static final String TAG = "WeatherCache";
    private static boolean auroraActive;
    private static long conditionChangedAt;
    private static boolean distantStormActive;
    private static volatile boolean fetching;
    private static String forecastUrl;
    private static boolean hasRainbow42Deg;
    private static boolean hasSolarHalo22Deg;
    private static boolean hasSunDogsParhelia;
    private static String hourlyForecastUrl;
    private static boolean isMoonUp;
    private static long lastFetch;
    private static double semaphoreLeftAngle;
    private static double semaphoreRightAngle;
    private static String stationId;
    public static final WeatherDataCache INSTANCE = new WeatherDataCache();
    private static String temp = "";
    private static String condition = "";
    private static String humidity = "";
    private static String windSpeed = "";
    private static String windDir = "";
    private static String sunrise = "";
    private static String sunset = "";
    private static String city = "";
    private static String state = "";
    private static String timeZone = "";
    private static String todayHi = "";
    private static String todayLo = "";
    private static String todayCond = "";
    private static String tomorrowDay = "";
    private static String tomorrowHi = "";
    private static String tomorrowLo = "";
    private static String tomorrowCond = "";
    private static String windGust = "";
    private static String cloudCover = "";
    private static String pressure = "";
    private static String visibility = "";
    private static String dewPoint = "";
    private static String feelsLike = "";
    private static String aqi = "";
    private static String aqiCategory = "";
    private static String pollenGrass = "";
    private static String pollenTree = "";
    private static String pollenWeed = "";
    private static String uvIndex = "";
    private static String precipProb = "";
    private static String sourcesUsed = "";
    private static String nextPrecipLabel = "";
    private static List<Integer> hourlyTemps = CollectionsKt.emptyList();
    private static List<Integer> hourlyPrecip = CollectionsKt.emptyList();
    private static List<String> hourlyLabels = CollectionsKt.emptyList();
    private static String sunAltitude = "";
    private static String sunAzimuth = "";
    private static String solarPhase = "";
    private static boolean isSunUp = true;
    private static String moonAltitude = "";
    private static String moonAzimuth = "";
    private static String moonIllumination = "";
    private static String moonPhaseName = "";
    private static String kpIndex = "";
    private static String geomagneticScale = "";
    private static String solarWindSpeed = "";
    private static String solarFlareClass = "";
    private static String turbidityIndex = "";
    private static String skyReddeningFactor = "";
    private static String cape = "";
    private static String cloudCoverLow = "";
    private static String cloudCoverMid = "";
    private static String cloudCoverHigh = "";
    private static String distantStormAzimuth = "";
    private static String stormglassMorphology = "";
    private static String stormglassForecast = "";
    private static String stormglassColorHex = "";
    private static String icsCode = "";
    private static String icsName = "";
    private static String icsDescription = "";
    private static List<String> icsColors = CollectionsKt.emptyList();
    private static String semaphoreSymbol = "";
    private static String semaphoreMeaning = "";
    private static double resolvedLat = Double.NaN;
    private static double resolvedLon = Double.NaN;

    public final String getAqi() {
        return aqi;
    }

    public final String getAqiCategory() {
        return aqiCategory;
    }

    public final boolean getAuroraActive() {
        return auroraActive;
    }

    public final String getCape() {
        return cape;
    }

    public final String getCity() {
        return city;
    }

    public final String getCloudCover() {
        return cloudCover;
    }

    public final String getCloudCoverHigh() {
        return cloudCoverHigh;
    }

    public final String getCloudCoverLow() {
        return cloudCoverLow;
    }

    public final String getCloudCoverMid() {
        return cloudCoverMid;
    }

    public final String getCondition() {
        return condition;
    }

    public final String getDewPoint() {
        return dewPoint;
    }

    public final boolean getDistantStormActive() {
        return distantStormActive;
    }

    public final String getDistantStormAzimuth() {
        return distantStormAzimuth;
    }

    public final String getFeelsLike() {
        return feelsLike;
    }

    public final String getGeomagneticScale() {
        return geomagneticScale;
    }

    public final boolean getHasRainbow42Deg() {
        return hasRainbow42Deg;
    }

    public final boolean getHasSolarHalo22Deg() {
        return hasSolarHalo22Deg;
    }

    public final boolean getHasSunDogsParhelia() {
        return hasSunDogsParhelia;
    }

    public final List<String> getHourlyLabels() {
        return hourlyLabels;
    }

    public final List<Integer> getHourlyPrecip() {
        return hourlyPrecip;
    }

    public final List<Integer> getHourlyTemps() {
        return hourlyTemps;
    }

    public final String getHumidity() {
        return humidity;
    }

    public final String getIcsCode() {
        return icsCode;
    }

    public final List<String> getIcsColors() {
        return icsColors;
    }

    public final String getIcsDescription() {
        return icsDescription;
    }

    public final String getIcsName() {
        return icsName;
    }

    public final String getKpIndex() {
        return kpIndex;
    }

    public final String getMoonAltitude() {
        return moonAltitude;
    }

    public final String getMoonAzimuth() {
        return moonAzimuth;
    }

    public final String getMoonIllumination() {
        return moonIllumination;
    }

    public final String getMoonPhaseName() {
        return moonPhaseName;
    }

    public final String getNextPrecipLabel() {
        return nextPrecipLabel;
    }

    public final String getPollenGrass() {
        return pollenGrass;
    }

    public final String getPollenTree() {
        return pollenTree;
    }

    public final String getPollenWeed() {
        return pollenWeed;
    }

    public final String getPrecipProb() {
        return precipProb;
    }

    public final String getPressure() {
        return pressure;
    }

    public final double getSemaphoreLeftAngle() {
        return semaphoreLeftAngle;
    }

    public final String getSemaphoreMeaning() {
        return semaphoreMeaning;
    }

    public final double getSemaphoreRightAngle() {
        return semaphoreRightAngle;
    }

    public final String getSemaphoreSymbol() {
        return semaphoreSymbol;
    }

    public final String getSkyReddeningFactor() {
        return skyReddeningFactor;
    }

    public final String getSolarFlareClass() {
        return solarFlareClass;
    }

    public final String getSolarPhase() {
        return solarPhase;
    }

    public final String getSolarWindSpeed() {
        return solarWindSpeed;
    }

    public final String getSourcesUsed() {
        return sourcesUsed;
    }

    public final String getState() {
        return state;
    }

    public final String getStormglassColorHex() {
        return stormglassColorHex;
    }

    public final String getStormglassForecast() {
        return stormglassForecast;
    }

    public final String getStormglassMorphology() {
        return stormglassMorphology;
    }

    public final String getSunAltitude() {
        return sunAltitude;
    }

    public final String getSunAzimuth() {
        return sunAzimuth;
    }

    public final String getSunrise() {
        return sunrise;
    }

    public final String getSunset() {
        return sunset;
    }

    public final String getTemp() {
        return temp;
    }

    public final String getTimeZone() {
        return timeZone;
    }

    public final String getTodayCond() {
        return todayCond;
    }

    public final String getTodayHi() {
        return todayHi;
    }

    public final String getTodayLo() {
        return todayLo;
    }

    public final String getTomorrowCond() {
        return tomorrowCond;
    }

    public final String getTomorrowDay() {
        return tomorrowDay;
    }

    public final String getTomorrowHi() {
        return tomorrowHi;
    }

    public final String getTomorrowLo() {
        return tomorrowLo;
    }

    public final String getTurbidityIndex() {
        return turbidityIndex;
    }

    public final String getUvIndex() {
        return uvIndex;
    }

    public final String getVisibility() {
        return visibility;
    }

    public final String getWindDir() {
        return windDir;
    }

    public final String getWindGust() {
        return windGust;
    }

    public final String getWindSpeed() {
        return windSpeed;
    }

    public final boolean isMoonUp() {
        return isMoonUp;
    }

    public final boolean isSunUp() {
        return isSunUp;
    }

    public final void setAqi(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        aqi = str;
    }

    public final void setAqiCategory(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        aqiCategory = str;
    }

    public final void setAuroraActive(boolean z) {
        auroraActive = z;
    }

    public final void setCape(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        cape = str;
    }

    public final void setCity(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        city = str;
    }

    public final void setCloudCover(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        cloudCover = str;
    }

    public final void setCloudCoverHigh(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        cloudCoverHigh = str;
    }

    public final void setCloudCoverLow(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        cloudCoverLow = str;
    }

    public final void setCloudCoverMid(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        cloudCoverMid = str;
    }

    public final void setCondition(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        condition = str;
    }

    public final void setDewPoint(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        dewPoint = str;
    }

    public final void setDistantStormActive(boolean z) {
        distantStormActive = z;
    }

    public final void setDistantStormAzimuth(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        distantStormAzimuth = str;
    }

    public final void setFeelsLike(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        feelsLike = str;
    }

    public final void setGeomagneticScale(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        geomagneticScale = str;
    }

    public final void setHasRainbow42Deg(boolean z) {
        hasRainbow42Deg = z;
    }

    public final void setHasSolarHalo22Deg(boolean z) {
        hasSolarHalo22Deg = z;
    }

    public final void setHasSunDogsParhelia(boolean z) {
        hasSunDogsParhelia = z;
    }

    public final void setHourlyLabels(List<String> list) {
        Intrinsics.checkNotNullParameter(list, "<set-?>");
        hourlyLabels = list;
    }

    public final void setHourlyPrecip(List<Integer> list) {
        Intrinsics.checkNotNullParameter(list, "<set-?>");
        hourlyPrecip = list;
    }

    public final void setHourlyTemps(List<Integer> list) {
        Intrinsics.checkNotNullParameter(list, "<set-?>");
        hourlyTemps = list;
    }

    public final void setHumidity(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        humidity = str;
    }

    public final void setIcsCode(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        icsCode = str;
    }

    public final void setIcsColors(List<String> list) {
        Intrinsics.checkNotNullParameter(list, "<set-?>");
        icsColors = list;
    }

    public final void setIcsDescription(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        icsDescription = str;
    }

    public final void setIcsName(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        icsName = str;
    }

    public final void setKpIndex(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        kpIndex = str;
    }

    public final void setMoonAltitude(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        moonAltitude = str;
    }

    public final void setMoonAzimuth(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        moonAzimuth = str;
    }

    public final void setMoonIllumination(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        moonIllumination = str;
    }

    public final void setMoonPhaseName(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        moonPhaseName = str;
    }

    public final void setMoonUp(boolean z) {
        isMoonUp = z;
    }

    public final void setNextPrecipLabel(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        nextPrecipLabel = str;
    }

    public final void setPollenGrass(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        pollenGrass = str;
    }

    public final void setPollenTree(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        pollenTree = str;
    }

    public final void setPollenWeed(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        pollenWeed = str;
    }

    public final void setPrecipProb(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        precipProb = str;
    }

    public final void setPressure(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        pressure = str;
    }

    public final void setSemaphoreLeftAngle(double d) {
        semaphoreLeftAngle = d;
    }

    public final void setSemaphoreMeaning(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        semaphoreMeaning = str;
    }

    public final void setSemaphoreRightAngle(double d) {
        semaphoreRightAngle = d;
    }

    public final void setSemaphoreSymbol(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        semaphoreSymbol = str;
    }

    public final void setSkyReddeningFactor(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        skyReddeningFactor = str;
    }

    public final void setSolarFlareClass(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        solarFlareClass = str;
    }

    public final void setSolarPhase(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        solarPhase = str;
    }

    public final void setSolarWindSpeed(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        solarWindSpeed = str;
    }

    public final void setSourcesUsed(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        sourcesUsed = str;
    }

    public final void setState(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        state = str;
    }

    public final void setStormglassColorHex(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        stormglassColorHex = str;
    }

    public final void setStormglassForecast(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        stormglassForecast = str;
    }

    public final void setStormglassMorphology(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        stormglassMorphology = str;
    }

    public final void setSunAltitude(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        sunAltitude = str;
    }

    public final void setSunAzimuth(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        sunAzimuth = str;
    }

    public final void setSunUp(boolean z) {
        isSunUp = z;
    }

    public final void setSunrise(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        sunrise = str;
    }

    public final void setSunset(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        sunset = str;
    }

    public final void setTemp(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        temp = str;
    }

    public final void setTimeZone(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        timeZone = str;
    }

    public final void setTodayCond(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        todayCond = str;
    }

    public final void setTodayHi(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        todayHi = str;
    }

    public final void setTodayLo(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        todayLo = str;
    }

    public final void setTomorrowCond(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        tomorrowCond = str;
    }

    public final void setTomorrowDay(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        tomorrowDay = str;
    }

    public final void setTomorrowHi(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        tomorrowHi = str;
    }

    public final void setTomorrowLo(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        tomorrowLo = str;
    }

    public final void setTurbidityIndex(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        turbidityIndex = str;
    }

    public final void setUvIndex(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        uvIndex = str;
    }

    public final void setVisibility(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        visibility = str;
    }

    public final void setWindDir(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        windDir = str;
    }

    public final void setWindGust(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        windGust = str;
    }

    public final void setWindSpeed(String str) {
        Intrinsics.checkNotNullParameter(str, "<set-?>");
        windSpeed = str;
    }

    private WeatherDataCache() {
    }

    public final void invalidateLocation() {
        stationId = null;
        forecastUrl = null;
        hourlyForecastUrl = null;
        resolvedLat = Double.NaN;
        resolvedLon = Double.NaN;
        city = "";
        state = "";
        lastFetch = 0L;
        conditionChangedAt = 0L;
        WindyApiClient.INSTANCE.invalidate();
        OpenMeteoAirApiClient.INSTANCE.invalidate();
        GoogleWeatherApiClient.INSTANCE.invalidate();
        Log.i(TAG, "Location caches invalidated");
    }

    public final boolean needsRefresh() {
        return System.currentTimeMillis() - lastFetch > ((((conditionChangedAt > 0L ? 1 : (conditionChangedAt == 0L ? 0 : -1)) <= 0 || ((System.currentTimeMillis() - conditionChangedAt) > FAST_POLL_WINDOW_MS ? 1 : ((System.currentTimeMillis() - conditionChangedAt) == FAST_POLL_WINDOW_MS ? 0 : -1)) >= 0) && !StringsKt.endsWith$default(nextPrecipLabel, "NOW", false, 2, (Object) null)) ? CACHE_MS : CACHE_MS_FAST);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ void fetchAsync$default(WeatherDataCache weatherDataCache, Context context, boolean z, Function0 function0, int i, Object obj) {
        if ((i & 2) != 0) {
            z = false;
        }
        if ((i & 4) != 0) {
            function0 = null;
        }
        weatherDataCache.fetchAsync(context, z, function0);
    }

    public final void fetchAsync(final Context context, boolean force, final Function0<Unit> onComplete) {
        Intrinsics.checkNotNullParameter(context, "context");
        if (!force && !needsRefresh()) {
            new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.weatherstartv.WeatherDataCache$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    WeatherDataCache.fetchAsync$lambda$0(onComplete);
                }
            });
        } else {
            if (fetching) {
                return;
            }
            fetching = true;
            new Thread(new Runnable() { // from class: com.weatherstartv.WeatherDataCache$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() throws Throwable {
                    WeatherDataCache.fetchAsync$lambda$2(context, onComplete);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void fetchAsync$lambda$0(Function0 function0) {
        if (function0 != null) {
            function0.invoke();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:102:0x02c7 A[Catch: Exception -> 0x0490, all -> 0x0496, TryCatch #0 {Exception -> 0x0490, blocks: (B:61:0x015d, B:84:0x01f0, B:86:0x0252, B:88:0x025b, B:90:0x0263, B:92:0x026c, B:94:0x0274, B:96:0x027d, B:98:0x02b3, B:100:0x02bd, B:102:0x02c7, B:104:0x02d1, B:106:0x02db, B:108:0x02e2, B:110:0x02ec, B:112:0x02f3, B:118:0x036f, B:129:0x03a6, B:130:0x03ab, B:135:0x03c0, B:136:0x03c5, B:138:0x03cf, B:139:0x03d4, B:147:0x03f4, B:148:0x03f9, B:150:0x0403, B:152:0x040d, B:153:0x0411, B:142:0x03df, B:145:0x03ea, B:133:0x03b6, B:121:0x0386, B:124:0x0391, B:127:0x039c, B:117:0x035a, B:83:0x01dd, B:78:0x019b, B:71:0x017d, B:64:0x016c, B:60:0x014a, B:55:0x012a), top: B:170:0x012a }] */
    /* JADX WARN: Code duplicated, block: B:103:0x02cc  */
    /* JADX WARN: Code duplicated, block: B:106:0x02db A[Catch: Exception -> 0x0490, all -> 0x0496, TryCatch #0 {Exception -> 0x0490, blocks: (B:61:0x015d, B:84:0x01f0, B:86:0x0252, B:88:0x025b, B:90:0x0263, B:92:0x026c, B:94:0x0274, B:96:0x027d, B:98:0x02b3, B:100:0x02bd, B:102:0x02c7, B:104:0x02d1, B:106:0x02db, B:108:0x02e2, B:110:0x02ec, B:112:0x02f3, B:118:0x036f, B:129:0x03a6, B:130:0x03ab, B:135:0x03c0, B:136:0x03c5, B:138:0x03cf, B:139:0x03d4, B:147:0x03f4, B:148:0x03f9, B:150:0x0403, B:152:0x040d, B:153:0x0411, B:142:0x03df, B:145:0x03ea, B:133:0x03b6, B:121:0x0386, B:124:0x0391, B:127:0x039c, B:117:0x035a, B:83:0x01dd, B:78:0x019b, B:71:0x017d, B:64:0x016c, B:60:0x014a, B:55:0x012a), top: B:170:0x012a }] */
    /* JADX WARN: Code duplicated, block: B:107:0x02e0  */
    /* JADX WARN: Code duplicated, block: B:110:0x02ec A[Catch: Exception -> 0x0490, all -> 0x0496, TryCatch #0 {Exception -> 0x0490, blocks: (B:61:0x015d, B:84:0x01f0, B:86:0x0252, B:88:0x025b, B:90:0x0263, B:92:0x026c, B:94:0x0274, B:96:0x027d, B:98:0x02b3, B:100:0x02bd, B:102:0x02c7, B:104:0x02d1, B:106:0x02db, B:108:0x02e2, B:110:0x02ec, B:112:0x02f3, B:118:0x036f, B:129:0x03a6, B:130:0x03ab, B:135:0x03c0, B:136:0x03c5, B:138:0x03cf, B:139:0x03d4, B:147:0x03f4, B:148:0x03f9, B:150:0x0403, B:152:0x040d, B:153:0x0411, B:142:0x03df, B:145:0x03ea, B:133:0x03b6, B:121:0x0386, B:124:0x0391, B:127:0x039c, B:117:0x035a, B:83:0x01dd, B:78:0x019b, B:71:0x017d, B:64:0x016c, B:60:0x014a, B:55:0x012a), top: B:170:0x012a }] */
    /* JADX WARN: Code duplicated, block: B:111:0x02f1  */
    /* JADX WARN: Code duplicated, block: B:138:0x03cf A[Catch: Exception -> 0x0490, all -> 0x0496, TryCatch #0 {Exception -> 0x0490, blocks: (B:61:0x015d, B:84:0x01f0, B:86:0x0252, B:88:0x025b, B:90:0x0263, B:92:0x026c, B:94:0x0274, B:96:0x027d, B:98:0x02b3, B:100:0x02bd, B:102:0x02c7, B:104:0x02d1, B:106:0x02db, B:108:0x02e2, B:110:0x02ec, B:112:0x02f3, B:118:0x036f, B:129:0x03a6, B:130:0x03ab, B:135:0x03c0, B:136:0x03c5, B:138:0x03cf, B:139:0x03d4, B:147:0x03f4, B:148:0x03f9, B:150:0x0403, B:152:0x040d, B:153:0x0411, B:142:0x03df, B:145:0x03ea, B:133:0x03b6, B:121:0x0386, B:124:0x0391, B:127:0x039c, B:117:0x035a, B:83:0x01dd, B:78:0x019b, B:71:0x017d, B:64:0x016c, B:60:0x014a, B:55:0x012a), top: B:170:0x012a }] */
    /* JADX WARN: Code duplicated, block: B:28:0x00c9  */
    /* JADX WARN: Code duplicated, block: B:33:0x00d5 A[Catch: Exception -> 0x0492, all -> 0x0496, TRY_ENTER, TryCatch #3 {Exception -> 0x0492, blocks: (B:5:0x0032, B:18:0x0066, B:29:0x00cd, B:34:0x00da, B:37:0x00e3, B:40:0x00ec, B:45:0x00fa, B:33:0x00d5), top: B:176:0x0032 }] */
    /* JADX WARN: Code duplicated, block: B:36:0x00de A[Catch: Exception -> 0x00c3, all -> 0x0496, TRY_ENTER, TRY_LEAVE, TryCatch #8 {all -> 0x0496, blocks: (B:3:0x0020, B:5:0x0032, B:164:0x049e, B:18:0x0066, B:20:0x006e, B:22:0x007f, B:24:0x008b, B:29:0x00cd, B:31:0x00d1, B:34:0x00da, B:36:0x00de, B:37:0x00e3, B:39:0x00e7, B:40:0x00ec, B:41:0x00f4, B:46:0x010d, B:48:0x011b, B:56:0x013d, B:61:0x015d, B:67:0x0177, B:74:0x0193, B:79:0x01ae, B:84:0x01f0, B:86:0x0252, B:88:0x025b, B:90:0x0263, B:92:0x026c, B:94:0x0274, B:96:0x027d, B:98:0x02b3, B:100:0x02bd, B:102:0x02c7, B:104:0x02d1, B:106:0x02db, B:108:0x02e2, B:110:0x02ec, B:112:0x02f3, B:113:0x034f, B:118:0x036f, B:129:0x03a6, B:130:0x03ab, B:135:0x03c0, B:136:0x03c5, B:138:0x03cf, B:139:0x03d4, B:147:0x03f4, B:148:0x03f9, B:150:0x0403, B:152:0x040d, B:153:0x0411, B:142:0x03df, B:145:0x03ea, B:133:0x03b6, B:121:0x0386, B:124:0x0391, B:127:0x039c, B:117:0x035a, B:83:0x01dd, B:78:0x019b, B:71:0x017d, B:64:0x016c, B:60:0x014a, B:55:0x012a, B:45:0x00fa, B:33:0x00d5), top: B:184:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:39:0x00e7 A[Catch: Exception -> 0x00c3, all -> 0x0496, TRY_ENTER, TRY_LEAVE, TryCatch #8 {all -> 0x0496, blocks: (B:3:0x0020, B:5:0x0032, B:164:0x049e, B:18:0x0066, B:20:0x006e, B:22:0x007f, B:24:0x008b, B:29:0x00cd, B:31:0x00d1, B:34:0x00da, B:36:0x00de, B:37:0x00e3, B:39:0x00e7, B:40:0x00ec, B:41:0x00f4, B:46:0x010d, B:48:0x011b, B:56:0x013d, B:61:0x015d, B:67:0x0177, B:74:0x0193, B:79:0x01ae, B:84:0x01f0, B:86:0x0252, B:88:0x025b, B:90:0x0263, B:92:0x026c, B:94:0x0274, B:96:0x027d, B:98:0x02b3, B:100:0x02bd, B:102:0x02c7, B:104:0x02d1, B:106:0x02db, B:108:0x02e2, B:110:0x02ec, B:112:0x02f3, B:113:0x034f, B:118:0x036f, B:129:0x03a6, B:130:0x03ab, B:135:0x03c0, B:136:0x03c5, B:138:0x03cf, B:139:0x03d4, B:147:0x03f4, B:148:0x03f9, B:150:0x0403, B:152:0x040d, B:153:0x0411, B:142:0x03df, B:145:0x03ea, B:133:0x03b6, B:121:0x0386, B:124:0x0391, B:127:0x039c, B:117:0x035a, B:83:0x01dd, B:78:0x019b, B:71:0x017d, B:64:0x016c, B:60:0x014a, B:55:0x012a, B:45:0x00fa, B:33:0x00d5), top: B:184:0x0020 }] */
    /* JADX WARN: Code duplicated, block: B:63:0x0169  */
    /* JADX WARN: Code duplicated, block: B:86:0x0252 A[Catch: Exception -> 0x0490, all -> 0x0496, TryCatch #0 {Exception -> 0x0490, blocks: (B:61:0x015d, B:84:0x01f0, B:86:0x0252, B:88:0x025b, B:90:0x0263, B:92:0x026c, B:94:0x0274, B:96:0x027d, B:98:0x02b3, B:100:0x02bd, B:102:0x02c7, B:104:0x02d1, B:106:0x02db, B:108:0x02e2, B:110:0x02ec, B:112:0x02f3, B:118:0x036f, B:129:0x03a6, B:130:0x03ab, B:135:0x03c0, B:136:0x03c5, B:138:0x03cf, B:139:0x03d4, B:147:0x03f4, B:148:0x03f9, B:150:0x0403, B:152:0x040d, B:153:0x0411, B:142:0x03df, B:145:0x03ea, B:133:0x03b6, B:121:0x0386, B:124:0x0391, B:127:0x039c, B:117:0x035a, B:83:0x01dd, B:78:0x019b, B:71:0x017d, B:64:0x016c, B:60:0x014a, B:55:0x012a), top: B:170:0x012a }] */
    /* JADX WARN: Code duplicated, block: B:87:0x0259  */
    /* JADX WARN: Code duplicated, block: B:90:0x0263 A[Catch: Exception -> 0x0490, all -> 0x0496, TryCatch #0 {Exception -> 0x0490, blocks: (B:61:0x015d, B:84:0x01f0, B:86:0x0252, B:88:0x025b, B:90:0x0263, B:92:0x026c, B:94:0x0274, B:96:0x027d, B:98:0x02b3, B:100:0x02bd, B:102:0x02c7, B:104:0x02d1, B:106:0x02db, B:108:0x02e2, B:110:0x02ec, B:112:0x02f3, B:118:0x036f, B:129:0x03a6, B:130:0x03ab, B:135:0x03c0, B:136:0x03c5, B:138:0x03cf, B:139:0x03d4, B:147:0x03f4, B:148:0x03f9, B:150:0x0403, B:152:0x040d, B:153:0x0411, B:142:0x03df, B:145:0x03ea, B:133:0x03b6, B:121:0x0386, B:124:0x0391, B:127:0x039c, B:117:0x035a, B:83:0x01dd, B:78:0x019b, B:71:0x017d, B:64:0x016c, B:60:0x014a, B:55:0x012a), top: B:170:0x012a }] */
    /* JADX WARN: Code duplicated, block: B:91:0x026a  */
    /* JADX WARN: Code duplicated, block: B:94:0x0274 A[Catch: Exception -> 0x0490, all -> 0x0496, TryCatch #0 {Exception -> 0x0490, blocks: (B:61:0x015d, B:84:0x01f0, B:86:0x0252, B:88:0x025b, B:90:0x0263, B:92:0x026c, B:94:0x0274, B:96:0x027d, B:98:0x02b3, B:100:0x02bd, B:102:0x02c7, B:104:0x02d1, B:106:0x02db, B:108:0x02e2, B:110:0x02ec, B:112:0x02f3, B:118:0x036f, B:129:0x03a6, B:130:0x03ab, B:135:0x03c0, B:136:0x03c5, B:138:0x03cf, B:139:0x03d4, B:147:0x03f4, B:148:0x03f9, B:150:0x0403, B:152:0x040d, B:153:0x0411, B:142:0x03df, B:145:0x03ea, B:133:0x03b6, B:121:0x0386, B:124:0x0391, B:127:0x039c, B:117:0x035a, B:83:0x01dd, B:78:0x019b, B:71:0x017d, B:64:0x016c, B:60:0x014a, B:55:0x012a), top: B:170:0x012a }] */
    /* JADX WARN: Code duplicated, block: B:95:0x027b  */
    /* JADX WARN: Code duplicated, block: B:98:0x02b3 A[Catch: Exception -> 0x0490, all -> 0x0496, TryCatch #0 {Exception -> 0x0490, blocks: (B:61:0x015d, B:84:0x01f0, B:86:0x0252, B:88:0x025b, B:90:0x0263, B:92:0x026c, B:94:0x0274, B:96:0x027d, B:98:0x02b3, B:100:0x02bd, B:102:0x02c7, B:104:0x02d1, B:106:0x02db, B:108:0x02e2, B:110:0x02ec, B:112:0x02f3, B:118:0x036f, B:129:0x03a6, B:130:0x03ab, B:135:0x03c0, B:136:0x03c5, B:138:0x03cf, B:139:0x03d4, B:147:0x03f4, B:148:0x03f9, B:150:0x0403, B:152:0x040d, B:153:0x0411, B:142:0x03df, B:145:0x03ea, B:133:0x03b6, B:121:0x0386, B:124:0x0391, B:127:0x039c, B:117:0x035a, B:83:0x01dd, B:78:0x019b, B:71:0x017d, B:64:0x016c, B:60:0x014a, B:55:0x012a), top: B:170:0x012a }] */
    /* JADX WARN: Code duplicated, block: B:99:0x02b8  */
    public static final void fetchAsync$lambda$2(Context context, final Function0 function0) throws Throwable {
        String str;
        Exception exc;
        Runnable runnable;
        Handler handler;
        double d;
        double d2;
        WeatherDataCache weatherDataCache;
        double d3;
        Integer intOrNull;
        int iIntValue;
        Integer intOrNull2;
        int iIntValue2;
        Integer intOrNull3;
        int iIntValue3;
        Double doubleOrNull;
        double dDoubleValue;
        Double doubleOrNull2;
        double dDoubleValue2;
        Double doubleOrNull3;
        double dDoubleValue3;
        Double doubleOrNull4;
        double dDoubleValue4;
        List listMutableListOf;
        Intrinsics.checkNotNullParameter(context, "$context");
        try {
            try {
                SharedPreferences sharedPreferences = context.getSharedPreferences(LocationBridge.PREFS, 0);
                double d4 = sharedPreferences.getFloat(LocationBridge.KEY_LAT, 0.0f);
                try {
                    double d5 = sharedPreferences.getFloat(LocationBridge.KEY_LON, 0.0f);
                    if (d4 == 0.0d && d5 == 0.0d) {
                        try {
                            Log.w(TAG, "No location stored");
                            fetching = false;
                            new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.weatherstartv.WeatherDataCache$$ExternalSyntheticLambda2
                                @Override // java.lang.Runnable
                                public final void run() {
                                    WeatherDataCache.fetchAsync$lambda$2$lambda$1(function0);
                                }
                            });
                            return;
                        } catch (Exception e) {
                            e = e;
                        } catch (Throwable th) {
                            th = th;
                            Throwable th2 = th;
                            fetching = false;
                            new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.weatherstartv.WeatherDataCache$$ExternalSyntheticLambda2
                                @Override // java.lang.Runnable
                                public final void run() {
                                    WeatherDataCache.fetchAsync$lambda$2$lambda$1(function0);
                                }
                            });
                            throw th2;
                        }
                    } else {
                        if (!Double.isNaN(resolvedLat)) {
                            try {
                                if (Math.abs(resolvedLat - d4) > 1.0E-4d || Math.abs(resolvedLon - d5) > 1.0E-4d) {
                                    Log.i(TAG, "Saved location changed (" + resolvedLat + ',' + resolvedLon + " → " + d4 + ',' + d5 + ") — re-resolving station");
                                    INSTANCE.invalidateLocation();
                                }
                                if (stationId != null || forecastUrl == null) {
                                    INSTANCE.resolveStation(d4, d5);
                                }
                                if (stationId != null) {
                                    INSTANCE.fetchCurrentObservation();
                                }
                                if (forecastUrl != null) {
                                    INSTANCE.fetchForecast();
                                }
                                WeatherDataCache weatherDataCache2 = INSTANCE;
                                lastFetch = System.currentTimeMillis();
                                try {
                                    weatherDataCache2.fetchHourlyForecast();
                                } catch (Exception e2) {
                                    Log.w(TAG, "HourlyForecast: " + e2.getMessage());
                                }
                                try {
                                    d = d5;
                                    d2 = d4;
                                    str = "Fetch error: ";
                                    try {
                                        WindyApiClient.INSTANCE.fetch(context, d4, d);
                                    } catch (Exception e3) {
                                        e = e3;
                                        try {
                                            Log.w(TAG, "Windy: " + e.getMessage());
                                        } catch (Exception e4) {
                                            e = e4;
                                            exc = e;
                                            Log.e(TAG, str + exc.getMessage());
                                            fetching = false;
                                            handler = new Handler(Looper.getMainLooper());
                                            runnable = new Runnable() { // from class: com.weatherstartv.WeatherDataCache$$ExternalSyntheticLambda2
                                                @Override // java.lang.Runnable
                                                public final void run() {
                                                    WeatherDataCache.fetchAsync$lambda$2$lambda$1(function0);
                                                }
                                            };
                                        }
                                    }
                                } catch (Exception e5) {
                                    e = e5;
                                    d = d5;
                                    d2 = d4;
                                    str = "Fetch error: ";
                                }
                                try {
                                    OpenMeteoAirApiClient.INSTANCE.fetch(context, d2, d);
                                } catch (Exception e6) {
                                    Log.w(TAG, "OpenMeteoAir: " + e6.getMessage());
                                }
                                weatherDataCache = INSTANCE;
                                if (sunrise.length() == 0 && sunset.length() != 0) {
                                    d3 = d2;
                                } else {
                                    d3 = d2;
                                    try {
                                        weatherDataCache.fetchSunriseSunset(d3, d);
                                    } catch (Exception e7) {
                                        Log.w(TAG, "SunriseSunset: " + e7.getMessage());
                                    }
                                }
                                try {
                                    INSTANCE.fetchOpenMeteoStrata(d3, d);
                                } catch (Exception e8) {
                                    Log.w(TAG, "OpenMeteoStrata: " + e8.getMessage());
                                }
                                try {
                                    SpaceWeatherData spaceWeatherDataFetch = SpaceWeatherClient.INSTANCE.fetch();
                                    kpIndex = String.valueOf(spaceWeatherDataFetch.getKpIndex());
                                    geomagneticScale = spaceWeatherDataFetch.getGeomagneticScale();
                                    auroraActive = spaceWeatherDataFetch.getAuroraActive();
                                    solarWindSpeed = String.valueOf(spaceWeatherDataFetch.getSolarWindSpeedKms());
                                    solarFlareClass = spaceWeatherDataFetch.getSolarFlareClass();
                                } catch (Exception e9) {
                                    Log.w(TAG, "SpaceWeather: " + e9.getMessage());
                                }
                                CelestialData celestialDataCalculate$default = CelestialEphemeris.calculate$default(CelestialEphemeris.INSTANCE, d3, d, null, 4, null);
                                sunAltitude = String.valueOf(celestialDataCalculate$default.getSunAltitudeDeg());
                                sunAzimuth = String.valueOf(celestialDataCalculate$default.getSunAzimuthDeg());
                                solarPhase = celestialDataCalculate$default.getSolarPhase();
                                isSunUp = celestialDataCalculate$default.isSunUp();
                                moonAltitude = String.valueOf(celestialDataCalculate$default.getMoonAltitudeDeg());
                                moonAzimuth = String.valueOf(celestialDataCalculate$default.getMoonAzimuthDeg());
                                moonIllumination = String.valueOf(celestialDataCalculate$default.getMoonIllumination());
                                moonPhaseName = celestialDataCalculate$default.getMoonPhaseName();
                                isMoonUp = celestialDataCalculate$default.isMoonUp();
                                intOrNull = StringsKt.toIntOrNull(aqi);
                                if (intOrNull != null) {
                                    iIntValue = intOrNull.intValue();
                                } else {
                                    iIntValue = 0;
                                }
                                intOrNull2 = StringsKt.toIntOrNull(cloudCoverHigh);
                                if (intOrNull2 != null) {
                                    iIntValue2 = intOrNull2.intValue();
                                } else {
                                    iIntValue2 = 0;
                                }
                                intOrNull3 = StringsKt.toIntOrNull(cloudCoverLow);
                                if (intOrNull3 != null) {
                                    iIntValue3 = intOrNull3.intValue();
                                } else {
                                    iIntValue3 = 0;
                                }
                                AtmosphericOpticsData atmosphericOpticsDataComputeOptics = AtmosphericOpticsSuite.INSTANCE.computeOptics(celestialDataCalculate$default, iIntValue2, iIntValue3, 0.0d, iIntValue);
                                hasSolarHalo22Deg = atmosphericOpticsDataComputeOptics.getHasSolarHalo22Deg();
                                hasSunDogsParhelia = atmosphericOpticsDataComputeOptics.getHasSunDogsParhelia();
                                hasRainbow42Deg = atmosphericOpticsDataComputeOptics.getHasRainbow42Deg();
                                turbidityIndex = String.valueOf(atmosphericOpticsDataComputeOptics.getTurbidityIndex());
                                skyReddeningFactor = String.valueOf(atmosphericOpticsDataComputeOptics.getSkyReddeningFactor());
                                doubleOrNull = StringsKt.toDoubleOrNull(temp);
                                if (doubleOrNull != null) {
                                    dDoubleValue = doubleOrNull.doubleValue();
                                } else {
                                    dDoubleValue = 70.0d;
                                }
                                double d6 = dDoubleValue;
                                doubleOrNull2 = StringsKt.toDoubleOrNull(pressure);
                                if (doubleOrNull2 != null) {
                                    dDoubleValue2 = doubleOrNull2.doubleValue();
                                } else {
                                    dDoubleValue2 = 1013.25d;
                                }
                                double d7 = dDoubleValue2;
                                doubleOrNull3 = StringsKt.toDoubleOrNull(humidity);
                                if (doubleOrNull3 != null) {
                                    dDoubleValue3 = doubleOrNull3.doubleValue();
                                } else {
                                    dDoubleValue3 = 50.0d;
                                }
                                double d8 = dDoubleValue3;
                                doubleOrNull4 = StringsKt.toDoubleOrNull(windSpeed);
                                if (doubleOrNull4 != null) {
                                    dDoubleValue4 = doubleOrNull4.doubleValue();
                                } else {
                                    dDoubleValue4 = 5.0d;
                                }
                                StormglassData stormglassDataComputeStormglass = AtmosphericOpticsSuite.INSTANCE.computeStormglass(d6, d7, d8, dDoubleValue4);
                                stormglassMorphology = stormglassDataComputeStormglass.getMorphology();
                                stormglassForecast = stormglassDataComputeStormglass.getForecast();
                                stormglassColorHex = stormglassDataComputeStormglass.getColorHex();
                                ICSFlagData iCSFlag = AtmosphericOpticsSuite.INSTANCE.getICSFlag(dDoubleValue4, condition);
                                icsCode = iCSFlag.getCode();
                                icsName = iCSFlag.getName();
                                icsDescription = iCSFlag.getDescription();
                                icsColors = iCSFlag.getColorsHex();
                                SemaphoreData semaphoreAspect = AtmosphericOpticsSuite.INSTANCE.getSemaphoreAspect(condition, isSunUp);
                                semaphoreSymbol = semaphoreAspect.getSymbol();
                                semaphoreMeaning = semaphoreAspect.getMeaning();
                                semaphoreLeftAngle = semaphoreAspect.getLeftAngle();
                                semaphoreRightAngle = semaphoreAspect.getRightAngle();
                                try {
                                    GoogleWeatherApiClient.INSTANCE.fetch(context, d3, d);
                                } catch (Exception e10) {
                                    Log.w(TAG, "Google: " + e10.getMessage());
                                }
                                listMutableListOf = CollectionsKt.mutableListOf("NWS");
                                if (windGust.length() <= 0 || cloudCover.length() > 0 || pressure.length() > 0 || dewPoint.length() > 0) {
                                    listMutableListOf.add("Windy");
                                }
                                if (aqi.length() <= 0 || uvIndex.length() > 0) {
                                    listMutableListOf.add("OpenMeteo");
                                }
                                if (kpIndex.length() > 0) {
                                    listMutableListOf.add("NOAA-SWPC");
                                }
                                if (pollenTree.length() <= 0 || pollenGrass.length() > 0 || pollenWeed.length() > 0) {
                                    listMutableListOf.add("Google");
                                }
                                if (condition.length() == 0 && todayCond.length() > 0) {
                                    condition = todayCond;
                                }
                                sourcesUsed = CollectionsKt.joinToString$default(listMutableListOf, Marker.ANY_NON_NULL_MARKER, null, null, 0, null, null, 62, null);
                                Log.d(TAG, "Weather cached from " + sourcesUsed + ": " + temp + "° " + condition + ", Kp=" + kpIndex + ", CAPE=" + cape + ", Sun=" + sunAltitude + "°, Moon=" + moonPhaseName);
                                fetching = false;
                                handler = new Handler(Looper.getMainLooper());
                                runnable = new Runnable() { // from class: com.weatherstartv.WeatherDataCache$$ExternalSyntheticLambda2
                                    @Override // java.lang.Runnable
                                    public final void run() {
                                        WeatherDataCache.fetchAsync$lambda$2$lambda$1(function0);
                                    }
                                };
                            } catch (Exception e11) {
                                e = e11;
                                exc = e;
                                str = "Fetch error: ";
                                Log.e(TAG, str + exc.getMessage());
                                fetching = false;
                                handler = new Handler(Looper.getMainLooper());
                                runnable = new Runnable() { // from class: com.weatherstartv.WeatherDataCache$$ExternalSyntheticLambda2
                                    @Override // java.lang.Runnable
                                    public final void run() {
                                        WeatherDataCache.fetchAsync$lambda$2$lambda$1(function0);
                                    }
                                };
                            }
                        } else {
                            if (stationId != null) {
                                INSTANCE.resolveStation(d4, d5);
                            } else {
                                INSTANCE.resolveStation(d4, d5);
                            }
                            if (stationId != null) {
                                INSTANCE.fetchCurrentObservation();
                            }
                            if (forecastUrl != null) {
                                INSTANCE.fetchForecast();
                            }
                            WeatherDataCache weatherDataCache3 = INSTANCE;
                            lastFetch = System.currentTimeMillis();
                            weatherDataCache3.fetchHourlyForecast();
                            d = d5;
                            d2 = d4;
                            str = "Fetch error: ";
                            WindyApiClient.INSTANCE.fetch(context, d4, d);
                            OpenMeteoAirApiClient.INSTANCE.fetch(context, d2, d);
                            weatherDataCache = INSTANCE;
                            if (sunrise.length() == 0) {
                                d3 = d2;
                                weatherDataCache.fetchSunriseSunset(d3, d);
                            } else {
                                d3 = d2;
                            }
                            INSTANCE.fetchOpenMeteoStrata(d3, d);
                            SpaceWeatherData spaceWeatherDataFetch2 = SpaceWeatherClient.INSTANCE.fetch();
                            kpIndex = String.valueOf(spaceWeatherDataFetch2.getKpIndex());
                            geomagneticScale = spaceWeatherDataFetch2.getGeomagneticScale();
                            auroraActive = spaceWeatherDataFetch2.getAuroraActive();
                            solarWindSpeed = String.valueOf(spaceWeatherDataFetch2.getSolarWindSpeedKms());
                            solarFlareClass = spaceWeatherDataFetch2.getSolarFlareClass();
                            CelestialData celestialDataCalculate$default2 = CelestialEphemeris.calculate$default(CelestialEphemeris.INSTANCE, d3, d, null, 4, null);
                            sunAltitude = String.valueOf(celestialDataCalculate$default2.getSunAltitudeDeg());
                            sunAzimuth = String.valueOf(celestialDataCalculate$default2.getSunAzimuthDeg());
                            solarPhase = celestialDataCalculate$default2.getSolarPhase();
                            isSunUp = celestialDataCalculate$default2.isSunUp();
                            moonAltitude = String.valueOf(celestialDataCalculate$default2.getMoonAltitudeDeg());
                            moonAzimuth = String.valueOf(celestialDataCalculate$default2.getMoonAzimuthDeg());
                            moonIllumination = String.valueOf(celestialDataCalculate$default2.getMoonIllumination());
                            moonPhaseName = celestialDataCalculate$default2.getMoonPhaseName();
                            isMoonUp = celestialDataCalculate$default2.isMoonUp();
                            intOrNull = StringsKt.toIntOrNull(aqi);
                            if (intOrNull != null) {
                                iIntValue = intOrNull.intValue();
                            } else {
                                iIntValue = 0;
                            }
                            intOrNull2 = StringsKt.toIntOrNull(cloudCoverHigh);
                            if (intOrNull2 != null) {
                                iIntValue2 = intOrNull2.intValue();
                            } else {
                                iIntValue2 = 0;
                            }
                            intOrNull3 = StringsKt.toIntOrNull(cloudCoverLow);
                            if (intOrNull3 != null) {
                                iIntValue3 = intOrNull3.intValue();
                            } else {
                                iIntValue3 = 0;
                            }
                            AtmosphericOpticsData atmosphericOpticsDataComputeOptics2 = AtmosphericOpticsSuite.INSTANCE.computeOptics(celestialDataCalculate$default2, iIntValue2, iIntValue3, 0.0d, iIntValue);
                            hasSolarHalo22Deg = atmosphericOpticsDataComputeOptics2.getHasSolarHalo22Deg();
                            hasSunDogsParhelia = atmosphericOpticsDataComputeOptics2.getHasSunDogsParhelia();
                            hasRainbow42Deg = atmosphericOpticsDataComputeOptics2.getHasRainbow42Deg();
                            turbidityIndex = String.valueOf(atmosphericOpticsDataComputeOptics2.getTurbidityIndex());
                            skyReddeningFactor = String.valueOf(atmosphericOpticsDataComputeOptics2.getSkyReddeningFactor());
                            doubleOrNull = StringsKt.toDoubleOrNull(temp);
                            if (doubleOrNull != null) {
                                dDoubleValue = doubleOrNull.doubleValue();
                            } else {
                                dDoubleValue = 70.0d;
                            }
                            double d9 = dDoubleValue;
                            doubleOrNull2 = StringsKt.toDoubleOrNull(pressure);
                            if (doubleOrNull2 != null) {
                                dDoubleValue2 = doubleOrNull2.doubleValue();
                            } else {
                                dDoubleValue2 = 1013.25d;
                            }
                            double d10 = dDoubleValue2;
                            doubleOrNull3 = StringsKt.toDoubleOrNull(humidity);
                            if (doubleOrNull3 != null) {
                                dDoubleValue3 = doubleOrNull3.doubleValue();
                            } else {
                                dDoubleValue3 = 50.0d;
                            }
                            double d11 = dDoubleValue3;
                            doubleOrNull4 = StringsKt.toDoubleOrNull(windSpeed);
                            if (doubleOrNull4 != null) {
                                dDoubleValue4 = doubleOrNull4.doubleValue();
                            } else {
                                dDoubleValue4 = 5.0d;
                            }
                            StormglassData stormglassDataComputeStormglass2 = AtmosphericOpticsSuite.INSTANCE.computeStormglass(d9, d10, d11, dDoubleValue4);
                            stormglassMorphology = stormglassDataComputeStormglass2.getMorphology();
                            stormglassForecast = stormglassDataComputeStormglass2.getForecast();
                            stormglassColorHex = stormglassDataComputeStormglass2.getColorHex();
                            ICSFlagData iCSFlag2 = AtmosphericOpticsSuite.INSTANCE.getICSFlag(dDoubleValue4, condition);
                            icsCode = iCSFlag2.getCode();
                            icsName = iCSFlag2.getName();
                            icsDescription = iCSFlag2.getDescription();
                            icsColors = iCSFlag2.getColorsHex();
                            SemaphoreData semaphoreAspect2 = AtmosphericOpticsSuite.INSTANCE.getSemaphoreAspect(condition, isSunUp);
                            semaphoreSymbol = semaphoreAspect2.getSymbol();
                            semaphoreMeaning = semaphoreAspect2.getMeaning();
                            semaphoreLeftAngle = semaphoreAspect2.getLeftAngle();
                            semaphoreRightAngle = semaphoreAspect2.getRightAngle();
                            GoogleWeatherApiClient.INSTANCE.fetch(context, d3, d);
                            listMutableListOf = CollectionsKt.mutableListOf("NWS");
                            if (windGust.length() <= 0) {
                            }
                            listMutableListOf.add("Windy");
                            if (aqi.length() <= 0) {
                            }
                            listMutableListOf.add("OpenMeteo");
                            if (kpIndex.length() > 0) {
                                listMutableListOf.add("NOAA-SWPC");
                            }
                            if (pollenTree.length() <= 0) {
                            }
                            listMutableListOf.add("Google");
                            if (condition.length() == 0) {
                                condition = todayCond;
                            }
                            sourcesUsed = CollectionsKt.joinToString$default(listMutableListOf, Marker.ANY_NON_NULL_MARKER, null, null, 0, null, null, 62, null);
                            Log.d(TAG, "Weather cached from " + sourcesUsed + ": " + temp + "° " + condition + ", Kp=" + kpIndex + ", CAPE=" + cape + ", Sun=" + sunAltitude + "°, Moon=" + moonPhaseName);
                            fetching = false;
                            handler = new Handler(Looper.getMainLooper());
                            runnable = new Runnable() { // from class: com.weatherstartv.WeatherDataCache$$ExternalSyntheticLambda2
                                @Override // java.lang.Runnable
                                public final void run() {
                                    WeatherDataCache.fetchAsync$lambda$2$lambda$1(function0);
                                }
                            };
                        }
                        handler.post(runnable);
                        return;
                    }
                    exc = e;
                    str = "Fetch error: ";
                } catch (Exception e12) {
                    e = e12;
                    str = "Fetch error: ";
                }
            } catch (Exception e13) {
                e = e13;
                str = "Fetch error: ";
            }
            handler.post(runnable);
            return;
        } catch (Throwable th3) {
            th = th3;
        }
        Log.e(TAG, str + exc.getMessage());
        fetching = false;
        handler = new Handler(Looper.getMainLooper());
        runnable = new Runnable() { // from class: com.weatherstartv.WeatherDataCache$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                WeatherDataCache.fetchAsync$lambda$2$lambda$1(function0);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void fetchAsync$lambda$2$lambda$1(Function0 function0) {
        if (function0 != null) {
            function0.invoke();
        }
    }

    private final void resolveStation(double lat, double lon) throws Throwable {
        JSONObject jSONObjectOptJSONObject;
        JSONObject jSONObjectHttpGet;
        JSONArray jSONArrayOptJSONArray;
        StringBuilder sb = new StringBuilder("https://api.weather.gov/points/");
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("%.4f", Arrays.copyOf(new Object[]{Double.valueOf(lat)}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        sb.append(str);
        sb.append(',');
        StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
        String str2 = String.format("%.4f", Arrays.copyOf(new Object[]{Double.valueOf(lon)}, 1));
        Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
        sb.append(str2);
        JSONObject jSONObjectHttpGet2 = httpGet(sb.toString());
        if (jSONObjectHttpGet2 == null || (jSONObjectOptJSONObject = jSONObjectHttpGet2.optJSONObject("properties")) == null) {
            return;
        }
        forecastUrl = jSONObjectOptJSONObject.optString("forecast", "");
        hourlyForecastUrl = jSONObjectOptJSONObject.optString("forecastHourly", "");
        resolvedLat = lat;
        resolvedLon = lon;
        String strOptString = jSONObjectOptJSONObject.optString("timeZone", "");
        Intrinsics.checkNotNull(strOptString);
        if (!(!StringsKt.isBlank(strOptString))) {
            strOptString = null;
        }
        if (strOptString != null) {
            timeZone = strOptString;
        }
        JSONObject jSONObjectOptJSONObject2 = jSONObjectOptJSONObject.optJSONObject("relativeLocation");
        JSONObject jSONObjectOptJSONObject3 = jSONObjectOptJSONObject2 != null ? jSONObjectOptJSONObject2.optJSONObject("properties") : null;
        if (jSONObjectOptJSONObject3 != null) {
            String strOptString2 = jSONObjectOptJSONObject3.optString("city", "");
            Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
            city = strOptString2;
            String strOptString3 = jSONObjectOptJSONObject3.optString("state", "");
            Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
            state = strOptString3;
            Log.d(TAG, "Resolved location: " + city + ", " + state);
        }
        String strOptString4 = jSONObjectOptJSONObject.optString("observationStations", "");
        Intrinsics.checkNotNull(strOptString4);
        if (strOptString4.length() <= 0 || (jSONObjectHttpGet = httpGet(strOptString4)) == null || (jSONArrayOptJSONArray = jSONObjectHttpGet.optJSONArray("features")) == null || jSONArrayOptJSONArray.length() <= 0) {
            return;
        }
        JSONObject jSONObjectOptJSONObject4 = jSONArrayOptJSONArray.getJSONObject(0).optJSONObject("properties");
        stationId = jSONObjectOptJSONObject4 != null ? jSONObjectOptJSONObject4.optString("stationIdentifier", "") : null;
        Log.d(TAG, "Resolved station: " + stationId + ", forecast: " + forecastUrl);
    }

    private final void fetchCurrentObservation() throws Throwable {
        JSONObject jSONObjectOptJSONObject;
        String str = stationId;
        if (str == null) {
            return;
        }
        JSONObject jSONObjectHttpGet = httpGet("https://api.weather.gov/stations/" + str + "/observations/latest");
        if (jSONObjectHttpGet == null || (jSONObjectOptJSONObject = jSONObjectHttpGet.optJSONObject("properties")) == null) {
            return;
        }
        JSONObject jSONObjectOptJSONObject2 = jSONObjectOptJSONObject.optJSONObject("temperature");
        double dOptDouble = jSONObjectOptJSONObject2 != null ? jSONObjectOptJSONObject2.optDouble("value", Double.NaN) : Double.NaN;
        if (!Double.isNaN(dOptDouble)) {
            temp = String.valueOf(Math.round(((dOptDouble * 9.0d) / 5.0d) + ((double) 32)));
        }
        String str2 = "";
        String strOptString = jSONObjectOptJSONObject.optString("textDescription", "");
        Intrinsics.checkNotNull(strOptString);
        if (strOptString.length() > 0) {
            if (condition.length() > 0 && isPrecipCondition(condition) != isPrecipCondition(strOptString)) {
                conditionChangedAt = System.currentTimeMillis();
                Log.i(TAG, "Condition shift: '" + condition + "' → '" + strOptString + "' — entering fast-poll mode");
            }
            condition = strOptString;
        }
        JSONObject jSONObjectOptJSONObject3 = jSONObjectOptJSONObject.optJSONObject("relativeHumidity");
        double dOptDouble2 = jSONObjectOptJSONObject3 != null ? jSONObjectOptJSONObject3.optDouble("value", Double.NaN) : Double.NaN;
        if (!Double.isNaN(dOptDouble2)) {
            StringBuilder sb = new StringBuilder();
            sb.append(Math.round(dOptDouble2));
            sb.append('%');
            humidity = sb.toString();
        }
        JSONObject jSONObjectOptJSONObject4 = jSONObjectOptJSONObject.optJSONObject("windSpeed");
        double dOptDouble3 = jSONObjectOptJSONObject4 != null ? jSONObjectOptJSONObject4.optDouble("value", Double.NaN) : Double.NaN;
        if (!Double.isNaN(dOptDouble3)) {
            windSpeed = Math.round(dOptDouble3 * 0.621371d) + " mph";
        }
        JSONObject jSONObjectOptJSONObject5 = jSONObjectOptJSONObject.optJSONObject("windDirection");
        double dOptDouble4 = jSONObjectOptJSONObject5 != null ? jSONObjectOptJSONObject5.optDouble("value", Double.NaN) : Double.NaN;
        if (Double.isNaN(dOptDouble4)) {
            return;
        }
        switch (((int) Math.round(dOptDouble4 / 45.0d)) % 8) {
            case 0:
                str2 = "N";
                break;
            case 1:
                str2 = "NE";
                break;
            case 2:
                str2 = ExifInterface.LONGITUDE_EAST;
                break;
            case 3:
                str2 = "SE";
                break;
            case 4:
                str2 = ExifInterface.LATITUDE_SOUTH;
                break;
            case 5:
                str2 = "SW";
                break;
            case 6:
                str2 = ExifInterface.LONGITUDE_WEST;
                break;
            case 7:
                str2 = "NW";
                break;
        }
        windDir = str2;
    }

    private final void fetchForecast() throws JSONException {
        JSONObject jSONObjectHttpGet;
        String str = forecastUrl;
        if (str == null || (jSONObjectHttpGet = httpGet(str)) == null) {
            return;
        }
        JSONObject jSONObjectOptJSONObject = jSONObjectHttpGet.optJSONObject("properties");
        JSONArray jSONArrayOptJSONArray = jSONObjectOptJSONObject != null ? jSONObjectOptJSONObject.optJSONArray("periods") : null;
        if (jSONArrayOptJSONArray != null && jSONArrayOptJSONArray.length() >= 2) {
            JSONObject jSONObjectOptJSONObject2 = jSONArrayOptJSONArray.getJSONObject(0).optJSONObject("properties");
            if (jSONObjectOptJSONObject2 == null) {
                jSONObjectOptJSONObject2 = jSONArrayOptJSONArray.getJSONObject(0);
            }
            JSONObject jSONObjectOptJSONObject3 = jSONArrayOptJSONArray.getJSONObject(1).optJSONObject("properties");
            if (jSONObjectOptJSONObject3 == null) {
                jSONObjectOptJSONObject3 = jSONArrayOptJSONArray.getJSONObject(1);
            }
            jSONObjectOptJSONObject2.optString("name", "");
            String strOptString = jSONObjectOptJSONObject2.optString("shortForecast", "");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            todayCond = strOptString;
            if (jSONObjectOptJSONObject2.optBoolean("isDaytime", true)) {
                todayHi = String.valueOf(jSONObjectOptJSONObject2.optInt("temperature", 0));
            } else {
                todayLo = String.valueOf(jSONObjectOptJSONObject2.optInt("temperature", 0));
            }
            String strOptString2 = jSONObjectOptJSONObject3.optString("name", "");
            if (jSONObjectOptJSONObject3.optBoolean("isDaytime", true)) {
                todayHi = String.valueOf(jSONObjectOptJSONObject3.optInt("temperature", 0));
                Intrinsics.checkNotNull(strOptString2);
                tomorrowDay = strOptString2;
                String strOptString3 = jSONObjectOptJSONObject3.optString("shortForecast", "");
                Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
                tomorrowCond = strOptString3;
                tomorrowHi = String.valueOf(jSONObjectOptJSONObject3.optInt("temperature", 0));
            } else {
                todayLo = String.valueOf(jSONObjectOptJSONObject3.optInt("temperature", 0));
            }
            if (jSONArrayOptJSONArray.length() >= 4) {
                JSONObject jSONObject = jSONArrayOptJSONArray.getJSONObject(2);
                JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(3);
                if (jSONObject.optBoolean("isDaytime", true)) {
                    String strOptString4 = jSONObject.optString("name", "");
                    Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
                    tomorrowDay = strOptString4;
                    String strOptString5 = jSONObject.optString("shortForecast", "");
                    Intrinsics.checkNotNullExpressionValue(strOptString5, "optString(...)");
                    tomorrowCond = strOptString5;
                    tomorrowHi = String.valueOf(jSONObject.optInt("temperature", 0));
                    tomorrowLo = String.valueOf(jSONObject2.optInt("temperature", 0));
                    return;
                }
                tomorrowLo = String.valueOf(jSONObject.optInt("temperature", 0));
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:64:0x01ac  */
    private final void fetchHourlyForecast() throws JSONException {
        JSONObject jSONObjectHttpGet;
        SimpleDateFormat simpleDateFormat;
        int i;
        int i2;
        String str;
        int iOptInt;
        String str2 = hourlyForecastUrl;
        if (str2 != null) {
            if (str2.length() <= 0) {
                str2 = null;
            }
            if (str2 == null || (jSONObjectHttpGet = httpGet(str2)) == null) {
                return;
            }
            JSONObject jSONObjectOptJSONObject = jSONObjectHttpGet.optJSONObject("properties");
            JSONArray jSONArrayOptJSONArray = jSONObjectOptJSONObject != null ? jSONObjectOptJSONObject.optJSONArray("periods") : null;
            if (jSONArrayOptJSONArray == null) {
                return;
            }
            long jCurrentTimeMillis = System.currentTimeMillis();
            SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
            ArrayList arrayList = new ArrayList();
            ArrayList arrayList2 = new ArrayList();
            ArrayList arrayList3 = new ArrayList();
            SimpleDateFormat simpleDateFormat3 = new SimpleDateFormat("ha", Locale.US);
            int i3 = 0;
            boolean z = false;
            for (int iMin = Math.min(jSONArrayOptJSONArray.length(), 24); i3 < iMin; iMin = i) {
                JSONObject jSONObject = jSONArrayOptJSONArray.getJSONObject(i3);
                String strOptString = jSONObject.optString("startTime", "");
                JSONArray jSONArray = jSONArrayOptJSONArray;
                if (strOptString.length() >= 19) {
                    Intrinsics.checkNotNull(strOptString);
                    String strSubstring = strOptString.substring(0, 19);
                    Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                    try {
                        Date date = simpleDateFormat2.parse(strSubstring);
                        if (date != null) {
                            long time = date.getTime();
                            if (time >= jCurrentTimeMillis - 3600000) {
                                simpleDateFormat = simpleDateFormat2;
                                i = iMin;
                                i2 = i3;
                                if (arrayList.size() < 8 && (iOptInt = jSONObject.optInt("temperature", Integer.MIN_VALUE)) != Integer.MIN_VALUE) {
                                    arrayList.add(Integer.valueOf(iOptInt));
                                    JSONObject jSONObjectOptJSONObject2 = jSONObject.optJSONObject("probabilityOfPrecipitation");
                                    arrayList2.add(Integer.valueOf((jSONObjectOptJSONObject2 == null || jSONObjectOptJSONObject2.isNull("value")) ? 0 : jSONObjectOptJSONObject2.optInt("value", 0)));
                                    String str3 = simpleDateFormat3.format(new Date(time));
                                    Intrinsics.checkNotNullExpressionValue(str3, "format(...)");
                                    arrayList3.add(StringsKt.replace$default(str3, "M", "", false, 4, (Object) null));
                                }
                                if (!z) {
                                    JSONObject jSONObjectOptJSONObject3 = jSONObject.optJSONObject("probabilityOfPrecipitation");
                                    int iOptInt2 = (jSONObjectOptJSONObject3 == null || jSONObjectOptJSONObject3.isNull("value")) ? 0 : jSONObjectOptJSONObject3.optInt("value", 0);
                                    String strOptString2 = jSONObject.optString("shortForecast", "");
                                    if (iOptInt2 < 40) {
                                        if (iOptInt2 >= 20) {
                                            Intrinsics.checkNotNull(strOptString2);
                                            if (containsPrecip(strOptString2)) {
                                            }
                                        }
                                    }
                                    int iCoerceAtLeast = RangesKt.coerceAtLeast((int) ((time - jCurrentTimeMillis) / 3600000), 0);
                                    if (iCoerceAtLeast <= 24) {
                                        Intrinsics.checkNotNull(strOptString2);
                                        String strClassifyPrecip = classifyPrecip(strOptString2);
                                        z = true;
                                        if (iCoerceAtLeast == 0) {
                                            str = strClassifyPrecip + " NOW";
                                        } else if (iCoerceAtLeast == 1) {
                                            str = strClassifyPrecip + " IN 1 HR";
                                        } else {
                                            str = strClassifyPrecip + " IN " + iCoerceAtLeast + " HRS";
                                        }
                                        nextPrecipLabel = str;
                                        Log.d(TAG, "Next precip: " + nextPrecipLabel + " (" + iOptInt2 + "%, " + strOptString2 + ')');
                                    }
                                }
                            } else {
                                simpleDateFormat = simpleDateFormat2;
                                i = iMin;
                                i2 = i3;
                            }
                        } else {
                            simpleDateFormat = simpleDateFormat2;
                            i = iMin;
                            i2 = i3;
                        }
                    } catch (Exception unused) {
                    }
                } else {
                    simpleDateFormat = simpleDateFormat2;
                    i = iMin;
                    i2 = i3;
                }
                i3 = i2 + 1;
                jSONArrayOptJSONArray = jSONArray;
                simpleDateFormat2 = simpleDateFormat;
            }
            if (!z) {
                nextPrecipLabel = "";
            }
            hourlyTemps = CollectionsKt.toList(arrayList);
            hourlyPrecip = CollectionsKt.toList(arrayList2);
            hourlyLabels = CollectionsKt.toList(arrayList3);
        }
    }

    private final boolean isPrecipCondition(String cond) {
        Locale US = Locale.US;
        Intrinsics.checkNotNullExpressionValue(US, "US");
        String lowerCase = cond.toLowerCase(US);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        String str = lowerCase;
        return StringsKt.contains$default((CharSequence) str, (CharSequence) "rain", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "snow", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "shower", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "sleet", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "freezing", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "thunder", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "wintry", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "drizzle", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "hail", false, 2, (Object) null);
    }

    private final boolean containsPrecip(String forecast) {
        return isPrecipCondition(forecast);
    }

    private final String classifyPrecip(String forecast) {
        Locale US = Locale.US;
        Intrinsics.checkNotNullExpressionValue(US, "US");
        String lowerCase = forecast.toLowerCase(US);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        String str = lowerCase;
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "thunder", false, 2, (Object) null)) {
            return "TSTORM";
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "wintry mix", false, 2, (Object) null) || (StringsKt.contains$default((CharSequence) str, (CharSequence) "snow", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "rain", false, 2, (Object) null))) {
            return "WINTRY MIX";
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "freezing rain", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "freezing", false, 2, (Object) null)) {
            return "FREEZE RAIN";
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "sleet", false, 2, (Object) null)) {
            return "SLEET";
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "snow", false, 2, (Object) null)) {
            return "SNOW";
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "hail", false, 2, (Object) null)) {
            return "HAIL";
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "shower", false, 2, (Object) null)) {
            return "SHOWERS";
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "drizzle", false, 2, (Object) null)) {
            return "DRIZZLE";
        }
        return StringsKt.contains$default((CharSequence) str, (CharSequence) "rain", false, 2, (Object) null) ? "RAIN" : "PRECIP";
    }

    private final void fetchSunriseSunset(double lat, double lon) throws Throwable {
        StringBuilder sb = new StringBuilder("https://api.open-meteo.com/v1/forecast?latitude=");
        String str = String.format("%.4f", Arrays.copyOf(new Object[]{Double.valueOf(lat)}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        sb.append(str);
        sb.append("&longitude=");
        String str2 = String.format("%.4f", Arrays.copyOf(new Object[]{Double.valueOf(lon)}, 1));
        Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
        sb.append(str2);
        sb.append("&daily=sunrise,sunset&timezone=auto&forecast_days=1");
        HttpURLConnection httpURLConnection = null;
        try {
            URLConnection uRLConnectionOpenConnection = new URL(sb.toString()).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection2 = (HttpURLConnection) uRLConnectionOpenConnection;
            try {
                httpURLConnection2.setConnectTimeout(8000);
                httpURLConnection2.setReadTimeout(8000);
                httpURLConnection2.setRequestProperty(HttpHeaders.USER_AGENT, "OnThe8s/1.0 (contact@falcontechnix.com)");
                if (httpURLConnection2.getResponseCode() != 200) {
                    httpURLConnection2.disconnect();
                    return;
                }
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection2.getInputStream()));
                try {
                    String text = TextStreamsKt.readText(bufferedReader);
                    CloseableKt.closeFinally(bufferedReader, null);
                    JSONObject jSONObjectOptJSONObject = new JSONObject(text).optJSONObject("daily");
                    if (jSONObjectOptJSONObject == null) {
                        httpURLConnection2.disconnect();
                        return;
                    }
                    JSONArray jSONArrayOptJSONArray = jSONObjectOptJSONObject.optJSONArray("sunrise");
                    String strOptString = jSONArrayOptJSONArray != null ? jSONArrayOptJSONArray.optString(0) : null;
                    if (strOptString == null) {
                        httpURLConnection2.disconnect();
                        return;
                    }
                    JSONArray jSONArrayOptJSONArray2 = jSONObjectOptJSONObject.optJSONArray("sunset");
                    String strOptString2 = jSONArrayOptJSONArray2 != null ? jSONArrayOptJSONArray2.optString(0) : null;
                    if (strOptString2 == null) {
                        httpURLConnection2.disconnect();
                        return;
                    }
                    SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US);
                    SimpleDateFormat simpleDateFormat2 = new SimpleDateFormat("h:mm a", Locale.US);
                    Date date = simpleDateFormat.parse(strOptString);
                    if (date == null) {
                        httpURLConnection2.disconnect();
                        return;
                    }
                    String str3 = simpleDateFormat2.format(date);
                    Intrinsics.checkNotNullExpressionValue(str3, "format(...)");
                    sunrise = str3;
                    Date date2 = simpleDateFormat.parse(strOptString2);
                    if (date2 == null) {
                        httpURLConnection2.disconnect();
                        return;
                    }
                    String str4 = simpleDateFormat2.format(date2);
                    Intrinsics.checkNotNullExpressionValue(str4, "format(...)");
                    sunset = str4;
                    Log.d(TAG, "Sunrise: " + sunrise + "  Sunset: " + sunset);
                    httpURLConnection2.disconnect();
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(bufferedReader, th);
                        throw th2;
                    }
                }
            } catch (Throwable th3) {
                th = th3;
                httpURLConnection = httpURLConnection2;
                if (httpURLConnection != null) {
                    httpURLConnection.disconnect();
                }
                throw th;
            }
        } catch (Throwable th4) {
            th = th4;
        }
    }

    private final void fetchOpenMeteoStrata(double lat, double lon) throws Throwable {
        StringBuilder sb = new StringBuilder("https://api.open-meteo.com/v1/forecast?latitude=");
        String str = String.format("%.4f", Arrays.copyOf(new Object[]{Double.valueOf(lat)}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        sb.append(str);
        sb.append("&longitude=");
        String str2 = String.format("%.4f", Arrays.copyOf(new Object[]{Double.valueOf(lon)}, 1));
        Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
        sb.append(str2);
        sb.append("&current=cloud_cover_low,cloud_cover_mid,cloud_cover_high,cape,surface_pressure");
        HttpURLConnection httpURLConnection = null;
        try {
            URLConnection uRLConnectionOpenConnection = new URL(sb.toString()).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection2 = (HttpURLConnection) uRLConnectionOpenConnection;
            try {
                httpURLConnection2.setConnectTimeout(8000);
                httpURLConnection2.setReadTimeout(8000);
                if (httpURLConnection2.getResponseCode() != 200) {
                    httpURLConnection2.disconnect();
                    return;
                }
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection2.getInputStream()));
                try {
                    String text = TextStreamsKt.readText(bufferedReader);
                    CloseableKt.closeFinally(bufferedReader, null);
                    JSONObject jSONObjectOptJSONObject = new JSONObject(text).optJSONObject("current");
                    if (jSONObjectOptJSONObject == null) {
                        httpURLConnection2.disconnect();
                        return;
                    }
                    int iOptInt = jSONObjectOptJSONObject.optInt("cloud_cover_low", 0);
                    int iOptInt2 = jSONObjectOptJSONObject.optInt("cloud_cover_mid", 0);
                    int iOptInt3 = jSONObjectOptJSONObject.optInt("cloud_cover_high", 0);
                    double dOptDouble = jSONObjectOptJSONObject.optDouble("cape", 0.0d);
                    cloudCoverLow = String.valueOf(iOptInt);
                    cloudCoverMid = String.valueOf(iOptInt2);
                    cloudCoverHigh = String.valueOf(iOptInt3);
                    cape = String.valueOf(Math.round(dOptDouble));
                    if (dOptDouble > 300.0d) {
                        distantStormActive = true;
                        distantStormAzimuth = "85.0";
                    } else {
                        distantStormActive = false;
                    }
                    httpURLConnection2.disconnect();
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(bufferedReader, th);
                        throw th2;
                    }
                }
            } catch (Throwable th3) {
                th = th3;
                httpURLConnection = httpURLConnection2;
                if (httpURLConnection != null) {
                    httpURLConnection.disconnect();
                }
                throw th;
            }
        } catch (Throwable th4) {
            th = th4;
        }
    }

    /* JADX WARN: Code duplicated, block: B:31:0x00a1  */
    /* JADX WARN: Not initialized variable reg: 4, insn: 0x009e: MOVE (r3 I:??[OBJECT, ARRAY]) = (r4 I:??[OBJECT, ARRAY]), block:B:29:0x009e */
    private final JSONObject httpGet(String urlStr) throws Throwable {
        HttpURLConnection httpURLConnection;
        HttpURLConnection httpURLConnection2;
        HttpURLConnection httpURLConnection3 = null;
        jSONObject = null;
        jSONObject = null;
        JSONObject jSONObject = null;
        try {
            try {
                URLConnection uRLConnectionOpenConnection = new URL(urlStr).openConnection();
                Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
                httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
                try {
                    httpURLConnection.setConnectTimeout(10000);
                    httpURLConnection.setReadTimeout(10000);
                    httpURLConnection.setRequestProperty(HttpHeaders.USER_AGENT, "OnThe8s/1.0 (contact@falcontechnix.com)");
                    httpURLConnection.setRequestProperty(HttpHeaders.ACCEPT, "application/geo+json");
                    if (httpURLConnection.getResponseCode() == 200) {
                        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
                        try {
                            String text = TextStreamsKt.readText(bufferedReader);
                            CloseableKt.closeFinally(bufferedReader, null);
                            jSONObject = new JSONObject(text);
                        } catch (Throwable th) {
                            try {
                                throw th;
                            } catch (Throwable th2) {
                                CloseableKt.closeFinally(bufferedReader, th);
                                throw th2;
                            }
                        }
                    } else {
                        Log.w(TAG, "HTTP " + httpURLConnection.getResponseCode() + " for " + urlStr);
                    }
                } catch (Exception e) {
                    e = e;
                    Log.w(TAG, "HTTP error: " + e.getMessage());
                    if (httpURLConnection != null) {
                    }
                    return jSONObject;
                }
            } catch (Throwable th3) {
                th = th3;
                httpURLConnection3 = httpURLConnection2;
                if (httpURLConnection3 != null) {
                    httpURLConnection3.disconnect();
                }
                throw th;
            }
        } catch (Exception e2) {
            e = e2;
            httpURLConnection = null;
        } catch (Throwable th4) {
            th = th4;
            if (httpURLConnection3 != null) {
                httpURLConnection3.disconnect();
            }
            throw th;
        }
        httpURLConnection.disconnect();
        return jSONObject;
    }
}
