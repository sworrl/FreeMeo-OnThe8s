package com.weatherstartv;

import android.animation.ObjectAnimator;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.ValueCallback;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.google.android.gms.location.DeviceOrientationRequest;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlin.text.Typography;
import kotlinx.coroutines.DebugKt;
import org.json.JSONObject;

/* JADX INFO: compiled from: MainActivity.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\u0089\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0014\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\b\u0003\n\u0002\u0010\u0011\n\u0002\u0010\u0015\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0013\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\b\u0003\n\u0002\b\u0003\n\u0002\b\u0003\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0010\u0012\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0011\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b'\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0014\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u0006\n\u0002\b\u0003*\u000b$\u0088\u0001\u008b\u0001\u008e\u0001\u0091\u0001¡\u0001\u0018\u0000 ¯\u00022\u00020\u0001:\u0002¯\u0002B\u0005¢\u0006\u0002\u0010\u0002J\n\u0010\u00ad\u0001\u001a\u00030®\u0001H\u0002J\u001d\u0010¯\u0001\u001a\u00030°\u00012\b\u0010±\u0001\u001a\u00030°\u00012\u0007\u0010²\u0001\u001a\u00020BH\u0002J\n\u0010³\u0001\u001a\u00030®\u0001H\u0002J\u001e\u0010´\u0001\u001a\u00030°\u00012\b\u0010±\u0001\u001a\u00030°\u00012\b\u0010µ\u0001\u001a\u00030¶\u0001H\u0002J\t\u0010·\u0001\u001a\u00020\tH\u0002J\b\u0010¸\u0001\u001a\u00030®\u0001J\n\u0010¹\u0001\u001a\u00030®\u0001H\u0002J\f\u0010º\u0001\u001a\u0005\u0018\u00010»\u0001H\u0002J\n\u0010¼\u0001\u001a\u00030®\u0001H\u0002J\b\u0010½\u0001\u001a\u00030®\u0001J\u001d\u0010¾\u0001\u001a\u00020\t2\u0007\u0010¿\u0001\u001a\u00020\t2\t\b\u0002\u0010À\u0001\u001a\u00020\u0006H\u0002J\n\u0010Á\u0001\u001a\u00030®\u0001H\u0003J\n\u0010Â\u0001\u001a\u00030®\u0001H\u0002J\u0013\u0010Ã\u0001\u001a\u00030®\u00012\t\b\u0002\u0010Ä\u0001\u001a\u00020\u0006J/\u0010Å\u0001\u001a\u00030®\u00012%\u0010Æ\u0001\u001a \u0012\f\u0012\n\u0012\u0005\u0012\u00030É\u00010È\u0001\u0012\u0006\u0012\u0004\u0018\u00010\t\u0012\u0005\u0012\u00030®\u00010Ç\u0001J\u001e\u0010Ê\u0001\u001a\u00030°\u00012\b\u0010Ë\u0001\u001a\u00030Ì\u00012\b\u0010Í\u0001\u001a\u00030°\u0001H\u0002J\t\u0010Î\u0001\u001a\u00020\u0006H\u0002J\n\u0010Ï\u0001\u001a\u00030®\u0001H\u0002J\b\u0010Ð\u0001\u001a\u00030®\u0001J\n\u0010Ñ\u0001\u001a\u00030®\u0001H\u0002J\n\u0010Ò\u0001\u001a\u00030®\u0001H\u0002J\n\u0010Ó\u0001\u001a\u00030®\u0001H\u0002J\n\u0010Ô\u0001\u001a\u00030®\u0001H\u0002J\u0007\u0010Õ\u0001\u001a\u00020\u0006J\t\u0010Ö\u0001\u001a\u00020\u0006H\u0002J\u0015\u0010×\u0001\u001a\u0004\u0018\u00010\t2\n\b\u0002\u0010Ø\u0001\u001a\u00030°\u0001J\u001c\u0010Ù\u0001\u001a\u00030®\u00012\u0007\u0010Ú\u0001\u001a\u00020Z2\u0007\u0010Û\u0001\u001a\u00020\tH\u0002J\u0016\u0010Ü\u0001\u001a\u00030®\u00012\n\u0010Ý\u0001\u001a\u0005\u0018\u00010Þ\u0001H\u0015J\n\u0010ß\u0001\u001a\u00030®\u0001H\u0014J\u001b\u0010à\u0001\u001a\u00030®\u00012\b\u0010á\u0001\u001a\u00030â\u00012\u0007\u0010ã\u0001\u001a\u00020\tJ\u0016\u0010ä\u0001\u001a\u00030®\u00012\n\u0010å\u0001\u001a\u0005\u0018\u00010æ\u0001H\u0014J\n\u0010ç\u0001\u001a\u00030®\u0001H\u0014J4\u0010è\u0001\u001a\u00030®\u00012\b\u0010é\u0001\u001a\u00030°\u00012\u000f\u0010ê\u0001\u001a\n\u0012\u0006\b\u0001\u0012\u00020\t0'2\u0007\u0010ë\u0001\u001a\u00020(H\u0016¢\u0006\u0003\u0010ì\u0001J\u0014\u0010í\u0001\u001a\u00030®\u00012\b\u0010Ý\u0001\u001a\u00030Þ\u0001H\u0014J\n\u0010î\u0001\u001a\u00030®\u0001H\u0014J\u0014\u0010ï\u0001\u001a\u00030®\u00012\b\u0010ð\u0001\u001a\u00030Þ\u0001H\u0014J\b\u0010ñ\u0001\u001a\u00030®\u0001J\u0013\u0010ò\u0001\u001a\u00030®\u00012\u0007\u0010ó\u0001\u001a\u00020\u0006H\u0016J\u001b\u0010ô\u0001\u001a\u0005\u0018\u00010°\u00012\u0007\u0010õ\u0001\u001a\u00020\tH\u0002¢\u0006\u0003\u0010ö\u0001J\t\u0010÷\u0001\u001a\u0004\u0018\u00010tJ\u0013\u0010ø\u0001\u001a\u00030°\u00012\u0007\u0010ù\u0001\u001a\u00020\tH\u0002J\u001a\u0010ú\u0001\u001a\u00030®\u00012\u0007\u0010û\u0001\u001a\u00020\t2\u0007\u0010ü\u0001\u001a\u00020\tJ\u0013\u0010ý\u0001\u001a\u00030®\u00012\t\b\u0002\u0010þ\u0001\u001a\u00020\u0006J\u0015\u0010ÿ\u0001\u001a\u00030®\u00012\t\b\u0002\u0010\u0080\u0002\u001a\u00020\u0006H\u0002J\b\u0010\u0081\u0002\u001a\u00030®\u0001J\n\u0010\u0082\u0002\u001a\u00030®\u0001H\u0002J\b\u0010\u0083\u0002\u001a\u00030®\u0001J\t\u0010\u0084\u0002\u001a\u00020\tH\u0002J\b\u0010\u0085\u0002\u001a\u00030®\u0001J\n\u0010\u0086\u0002\u001a\u00030®\u0001H\u0002J\u000e\u0010\u0087\u0002\u001a\t\u0012\u0004\u0012\u00020\t0È\u0001J\u0007\u0010\u0088\u0002\u001a\u00020\tJ\u0019\u0010\u0089\u0002\u001a\u00030®\u00012\u000f\u0010\u008a\u0002\u001a\n\u0012\u0005\u0012\u00030É\u00010È\u0001J\b\u0010\u008b\u0002\u001a\u00030®\u0001J,\u0010\u008c\u0002\u001a\u00030®\u00012\b\u0010\u008d\u0002\u001a\u00030\u008e\u00022\u0007\u0010\u008f\u0002\u001a\u00020\t2\u000f\u0010\u0090\u0002\u001a\n\u0012\u0005\u0012\u00030®\u00010\u0091\u0002J\u001b\u0010\u0092\u0002\u001a\u00030®\u00012\b\u0010\u008d\u0002\u001a\u00030\u008e\u00022\u0007\u0010\u008f\u0002\u001a\u00020\tJ.\u0010\u0093\u0002\u001a\u00030®\u00012\b\u0010\u0094\u0002\u001a\u00030°\u00012\b\u0010\u0095\u0002\u001a\u00030°\u00012\u0007\u0010\u0096\u0002\u001a\u00020B2\u0007\u0010\u0097\u0002\u001a\u00020\tJ\n\u0010\u0098\u0002\u001a\u00030®\u0001H\u0002J\u0013\u0010\u0099\u0002\u001a\u00030®\u00012\t\b\u0002\u0010\u0082\u0002\u001a\u00020\u0006J\b\u0010\u009a\u0002\u001a\u00030®\u0001J\u0013\u0010\u009b\u0002\u001a\u00030®\u00012\u0007\u0010\u009c\u0002\u001a\u00020\u0006H\u0002J\u0014\u0010\u009d\u0002\u001a\u00030°\u00012\b\u0010\u009e\u0002\u001a\u00030°\u0001H\u0002J\n\u0010\u009f\u0002\u001a\u00030®\u0001H\u0002J\n\u0010 \u0002\u001a\u00030®\u0001H\u0002J\u0011\u0010¡\u0002\u001a\u00030®\u00012\u0007\u0010¢\u0002\u001a\u00020\tJ\n\u0010£\u0002\u001a\u00030®\u0001H\u0002J\u0014\u0010¤\u0002\u001a\u00030®\u00012\b\u0010¥\u0002\u001a\u00030¦\u0002H\u0002J\u0012\u0010§\u0002\u001a\u00030®\u00012\b\u0010¨\u0002\u001a\u00030°\u0001J\u0012\u0010©\u0002\u001a\u00030®\u00012\b\u0010ª\u0002\u001a\u00030°\u0001J\u0014\u0010«\u0002\u001a\u00030°\u00012\b\u0010¬\u0002\u001a\u00030\u00ad\u0002H\u0002J\u0013\u0010®\u0002\u001a\u00020\t2\b\u0010¬\u0002\u001a\u00030\u00ad\u0002H\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001d\u001a\u0004\u0018\u00010\u001eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020 X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\"X\u0082.¢\u0006\u0002\n\u0000R\u0010\u0010#\u001a\u00020$X\u0082\u0004¢\u0006\u0004\n\u0002\u0010%R!\u0010&\u001a\b\u0012\u0004\u0012\u00020(0'8BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b+\u0010,\u001a\u0004\b)\u0010*R\u001c\u0010/\u001a\u0004\u0018\u00010.2\b\u0010-\u001a\u0004\u0018\u00010.@BX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u00100\u001a\u0004\u0018\u000101X\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u00102\u001a\u0004\u0018\u000103X\u0080\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b4\u00105\"\u0004\b6\u00107R\u001e\u00109\u001a\u0002082\u0006\u0010-\u001a\u000208@BX\u0086.¢\u0006\b\n\u0000\u001a\u0004\b:\u0010;R\u000e\u0010<\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010=\u001a\u0004\u0018\u00010>X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010?\u001a\u00020@X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010A\u001a\u00020BX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010C\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010D\u001a\u00020EX\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\bF\u0010G\"\u0004\bH\u0010IR\"\u0010K\u001a\u0004\u0018\u00010J2\b\u0010-\u001a\u0004\u0018\u00010J@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\bL\u0010MR\u000e\u0010N\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010P\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010Q\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010R\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010S\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010T\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010U\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010V\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010W\u001a\u00020XX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010Y\u001a\u00020ZX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010[\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\\\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010]\u001a\u00020^X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010_\u001a\u00020`X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010a\u001a\u00020XX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010b\u001a\u00020XX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010c\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010d\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010e\u001a\u00020ZX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010f\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010g\u001a\u00020XX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010h\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010i\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010j\u001a\u00020ZX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010k\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010l\u001a\u00020XX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010m\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010n\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010o\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010p\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010q\u001a\u00020ZX\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010r\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u0010\u0010s\u001a\u0004\u0018\u00010tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010u\u001a\u0004\u0018\u00010vX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010w\u001a\u00020xX\u0086.¢\u0006\u000e\n\u0000\u001a\u0004\by\u0010z\"\u0004\b{\u0010|R\u001f\u0010~\u001a\u00020}2\u0006\u0010-\u001a\u00020}@BX\u0086.¢\u0006\t\n\u0000\u001a\u0005\b\u007f\u0010\u0080\u0001R\u0010\u0010\u0081\u0001\u001a\u00030\u0082\u0001X\u0082.¢\u0006\u0002\n\u0000R#\u0010\u0084\u0001\u001a\u00030\u0083\u00012\u0007\u0010-\u001a\u00030\u0083\u0001@BX\u0086.¢\u0006\n\n\u0000\u001a\u0006\b\u0085\u0001\u0010\u0086\u0001R\u0013\u0010\u0087\u0001\u001a\u00030\u0088\u0001X\u0082\u0004¢\u0006\u0005\n\u0003\u0010\u0089\u0001R\u0013\u0010\u008a\u0001\u001a\u00030\u008b\u0001X\u0082\u0004¢\u0006\u0005\n\u0003\u0010\u008c\u0001R\u0013\u0010\u008d\u0001\u001a\u00030\u008e\u0001X\u0082\u0004¢\u0006\u0005\n\u0003\u0010\u008f\u0001R\u0013\u0010\u0090\u0001\u001a\u00030\u0091\u0001X\u0082\u0004¢\u0006\u0005\n\u0003\u0010\u0092\u0001R\u0010\u0010\u0093\u0001\u001a\u00030\u0094\u0001X\u0082.¢\u0006\u0002\n\u0000R\u0012\u0010\u0095\u0001\u001a\u0005\u0018\u00010\u0096\u0001X\u0082\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0097\u0001\u001a\u0005\u0018\u00010\u0098\u0001X\u0082\u000e¢\u0006\u0002\n\u0000R\u000f\u0010\u0099\u0001\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000f\u0010\u009a\u0001\u001a\u00020 X\u0082\u0004¢\u0006\u0002\n\u0000R\u000f\u0010\u009b\u0001\u001a\u00020XX\u0082.¢\u0006\u0002\n\u0000R\u000f\u0010\u009c\u0001\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000f\u0010\u009d\u0001\u001a\u00020XX\u0082.¢\u0006\u0002\n\u0000R\u0010\u0010\u009e\u0001\u001a\u00030\u009f\u0001X\u0082.¢\u0006\u0002\n\u0000R\u0013\u0010 \u0001\u001a\u00030¡\u0001X\u0082\u0004¢\u0006\u0005\n\u0003\u0010¢\u0001R\u000f\u0010£\u0001\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u000f\u0010¤\u0001\u001a\u00020OX\u0082.¢\u0006\u0002\n\u0000R\u0012\u0010¥\u0001\u001a\u0005\u0018\u00010¦\u0001X\u0082\u000e¢\u0006\u0002\n\u0000R \u0010§\u0001\u001a\u00030¨\u0001X\u0080.¢\u0006\u0012\n\u0000\u001a\u0006\b©\u0001\u0010ª\u0001\"\u0006\b«\u0001\u0010¬\u0001¨\u0006°\u0002"}, d2 = {"Lcom/weatherstartv/MainActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "alertPulseAnimator", "Landroid/animation/ObjectAnimator;", "ambientModeActive", "", "batchTransferActive", "cachedAqiCategory", "", "cachedAqiValue", "cachedCond", "cachedFeelsLike", "cachedGust", "cachedHumidity", "cachedPrecipLabel", "cachedSunrise", "cachedSunset", "cachedT0cond", "cachedT0day", "cachedT0hi", "cachedT0lo", "cachedT1cond", "cachedT1day", "cachedT1hi", "cachedT1lo", "cachedTemp", "cachedUvIndex", "cachedWind", "clockBgDrawable", "Lcom/weatherstartv/ClockOverlayDrawable;", "clockHandler", "Landroid/os/Handler;", "clockOverlay", "Landroid/widget/LinearLayout;", "clockRunnable", "com/weatherstartv/MainActivity$clockRunnable$1", "Lcom/weatherstartv/MainActivity$clockRunnable$1;", "dayThemes", "", "", "getDayThemes", "()[[I", "dayThemes$delegate", "Lkotlin/Lazy;", "<set-?>", "Lcom/weatherstartv/FrameAnnouncer;", "frameAnnouncer", "frameoSandboxOverlay", "Lcom/weatherstartv/FrameoSandboxOverlay;", "frameoWatcher", "Lcom/weatherstartv/FrameoPhotoWatcher;", "getFrameoWatcher$app_release", "()Lcom/weatherstartv/FrameoPhotoWatcher;", "setFrameoWatcher$app_release", "(Lcom/weatherstartv/FrameoPhotoWatcher;)V", "Lcom/weatherstartv/GooglePhotosSync;", "googleSync", "getGoogleSync", "()Lcom/weatherstartv/GooglePhotosSync;", "hasActiveAlerts", "homeAssistantApi", "Lcom/weatherstartv/HomeAssistantApi;", "insetsController", "Landroidx/core/view/WindowInsetsControllerCompat;", "lastBackPress", "", "lastInjectedPrecipLabel", "locationBridge", "Lcom/weatherstartv/LocationBridge;", "getLocationBridge", "()Lcom/weatherstartv/LocationBridge;", "setLocationBridge", "(Lcom/weatherstartv/LocationBridge;)V", "Lcom/weatherstartv/LocationWatcher;", "locationWatcher", "getLocationWatcher", "()Lcom/weatherstartv/LocationWatcher;", "overlayAlertBadge", "Landroid/widget/TextView;", "overlayAqi", "overlayDate", "overlayDay", "overlayFeels", "overlayGust", "overlayHumidity", "overlayLocation", "overlayMoon", "Landroid/view/View;", "overlayMoonIcon", "Landroid/widget/ImageView;", "overlayMoonLabel", "overlayPrecipAlert", "overlaySolarArc", "Lcom/weatherstartv/SolarArcView;", "overlaySparkline", "Lcom/weatherstartv/SparklineView;", "overlayStatsRow1", "overlayStatsRow2", "overlayTime", "overlayTodayCond", "overlayTodayIcon", "overlayTodayLabel", "overlayTodayRow", "overlayTodayTemps", "overlayTomorrowCond", "overlayTomorrowIcon", "overlayTomorrowLabel", "overlayTomorrowRow", "overlayTomorrowTemps", "overlayUv", "overlayWeather", "overlayWeatherCondition", "overlayWeatherIcon", "overlayWind", "photoFrameController", "Lcom/weatherstartv/PhotoFrameController;", "photoRelaySocket", "Lcom/weatherstartv/PhotoRelaySocket;", "photosAuthService", "Lcom/weatherstartv/GooglePhotosAuthService;", "getPhotosAuthService", "()Lcom/weatherstartv/GooglePhotosAuthService;", "setPhotosAuthService", "(Lcom/weatherstartv/GooglePhotosAuthService;)V", "Lcom/weatherstartv/GooglePhotosService;", "photosService", "getPhotosService", "()Lcom/weatherstartv/GooglePhotosService;", "pluginCardOverlay", "Lcom/weatherstartv/PluginCardOverlay;", "Lcom/weatherstartv/PluginManager;", "pluginManager", "getPluginManager", "()Lcom/weatherstartv/PluginManager;", "pulseRunnable", "com/weatherstartv/MainActivity$pulseRunnable$1", "Lcom/weatherstartv/MainActivity$pulseRunnable$1;", "redrawPump", "com/weatherstartv/MainActivity$redrawPump$1", "Lcom/weatherstartv/MainActivity$redrawPump$1;", "screenReceiver", "com/weatherstartv/MainActivity$screenReceiver$1", "Lcom/weatherstartv/MainActivity$screenReceiver$1;", "screenTrackRunnable", "com/weatherstartv/MainActivity$screenTrackRunnable$1", "Lcom/weatherstartv/MainActivity$screenTrackRunnable$1;", "slideshowView", "Lcom/weatherstartv/PhotoSlideshowView;", "solarEventOverlay", "Lcom/weatherstartv/SolarEventOverlay;", "solarEventScheduler", "Lcom/weatherstartv/SolarEventScheduler;", "uploadReceiptBody", "uploadReceiptHandler", "uploadReceiptIndicator", "uploadReceiptIndicatorText", "uploadReceiptModal", "uploadReceiptProgress", "Landroid/widget/ProgressBar;", "uploadReceiptReceiver", "com/weatherstartv/MainActivity$uploadReceiptReceiver$1", "Lcom/weatherstartv/MainActivity$uploadReceiptReceiver$1;", "uploadReceiptStorage", "uploadReceiptTitle", "webDisplayServer", "Lcom/weatherstartv/WebDisplayServer;", "webView", "Landroid/webkit/WebView;", "getWebView$app_release", "()Landroid/webkit/WebView;", "setWebView$app_release", "(Landroid/webkit/WebView;)V", "applyOverlayOpacity", "", "applyShimmer", "", "color", "timeMs", "applyWeatherToOverlay", "brighten", "factor", "", "buildInitialUrl", "cacheWeatherData", "cacheWeatherFromWebView", "captureScreenFrame", "", "checkForActiveAlerts", "clearSelectedGoogleAlbums", "conditionToIconName", "cond", "isNight", "configureWebView", "createPhotoFrameController", "endFrameoSandboxSession", "disablePackage", "fetchGooglePhotoAlbums", "callback", "Lkotlin/Function2;", "", "Lcom/weatherstartv/GooglePhotosService$GoogleAlbum;", "getThemeColor", "cal", "Ljava/util/Calendar;", "phaseOffsetHours", "hasPhotoPermission", "hideSystemBars", "hideTransferProgress", "initBackHandler", "initPhotoFrame", "initUploadReceiptUi", "injectPrecipAlertToWebView", "isFrameoSandboxActive", "isSolarNight", "launchFrameoSandbox", "timeoutMinutes", "loadConditionIcon", "imageView", "condition", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onDestroy", "onLocationChanged", "fix", "Lcom/weatherstartv/LocationWatcher$Fix;", "reason", "onNewIntent", "intent", "Landroid/content/Intent;", "onPause", "onRequestPermissionsResult", "requestCode", "permissions", "grantResults", "(I[Ljava/lang/String;[I)V", "onRestoreInstanceState", "onResume", "onSaveInstanceState", "outState", "onWeatherCycleComplete", "onWindowFocusChanged", "hasFocus", "parseClockMinutes", "clock", "(Ljava/lang/String;)Ljava/lang/Integer;", "photoFrameControllerOrNull", "precipLabelColor", "label", "previewSolarEvent", "kindStr", "time", "refreshPhotoConfiguration", "restartIfRunning", "refreshUploadReceiptUi", "animateModal", "reloadWithCurrentPrefs", "requestPhotoPermission", "resetPhotoFrame", "resolveCoreAssetPath", "restartWebDisplayServer", "returnFromSandbox", "selectedGoogleAlbumIds", "selectedGoogleAlbumSummary", "setSelectedGoogleAlbums", "albums", "showNativeSettings", "showPluginCard", "plugin", "Lcom/weatherstartv/PluginManager$PluginInfo;", "data", "onDone", "Lkotlin/Function0;", "showPluginNow", "showTransferProgress", "received", "total", "bytes", "sourceLabel", "startAlertPulse", "startPhotoFrame", "stopPhotoFrame", "syncTimeZone", "reloadOnChange", "tempToColor", "tempF", "updateAlertBadge", "updateClockOverlay", "updateClockPosition", "position", "updateLocationDisplay", "updateMoonPhase", "date", "Ljava/util/Date;", "updateOverlayOpacity", "opacityPct", "updatePhotoDuration", "seconds", "uvColor", "uv", "", "uvLabel", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class MainActivity extends AppCompatActivity {
    private static final int PHOTO_PERMISSION_REQUEST_CODE = 1002;
    private ObjectAnimator alertPulseAnimator;
    private boolean ambientModeActive;
    private boolean batchTransferActive;
    private ClockOverlayDrawable clockBgDrawable;
    private LinearLayout clockOverlay;
    private FrameAnnouncer frameAnnouncer;
    private FrameoSandboxOverlay frameoSandboxOverlay;
    private FrameoPhotoWatcher frameoWatcher;
    private GooglePhotosSync googleSync;
    private boolean hasActiveAlerts;
    private HomeAssistantApi homeAssistantApi;
    private WindowInsetsControllerCompat insetsController;
    private long lastBackPress;
    public LocationBridge locationBridge;
    private LocationWatcher locationWatcher;
    private TextView overlayAlertBadge;
    private TextView overlayAqi;
    private TextView overlayDate;
    private TextView overlayDay;
    private TextView overlayFeels;
    private TextView overlayGust;
    private TextView overlayHumidity;
    private TextView overlayLocation;
    private View overlayMoon;
    private ImageView overlayMoonIcon;
    private TextView overlayMoonLabel;
    private TextView overlayPrecipAlert;
    private SolarArcView overlaySolarArc;
    private SparklineView overlaySparkline;
    private View overlayStatsRow1;
    private View overlayStatsRow2;
    private TextView overlayTime;
    private TextView overlayTodayCond;
    private ImageView overlayTodayIcon;
    private TextView overlayTodayLabel;
    private View overlayTodayRow;
    private TextView overlayTodayTemps;
    private TextView overlayTomorrowCond;
    private ImageView overlayTomorrowIcon;
    private TextView overlayTomorrowLabel;
    private View overlayTomorrowRow;
    private TextView overlayTomorrowTemps;
    private TextView overlayUv;
    private TextView overlayWeather;
    private TextView overlayWeatherCondition;
    private ImageView overlayWeatherIcon;
    private TextView overlayWind;
    private PhotoFrameController photoFrameController;
    private PhotoRelaySocket photoRelaySocket;
    public GooglePhotosAuthService photosAuthService;
    private GooglePhotosService photosService;
    private PluginCardOverlay pluginCardOverlay;
    private PluginManager pluginManager;
    private PhotoSlideshowView slideshowView;
    private SolarEventOverlay solarEventOverlay;
    private SolarEventScheduler solarEventScheduler;
    private TextView uploadReceiptBody;
    private View uploadReceiptIndicator;
    private TextView uploadReceiptIndicatorText;
    private View uploadReceiptModal;
    private ProgressBar uploadReceiptProgress;
    private TextView uploadReceiptStorage;
    private TextView uploadReceiptTitle;
    private WebDisplayServer webDisplayServer;
    public WebView webView;
    private final MainActivity$redrawPump$1 redrawPump = new MainActivity$redrawPump$1(this);
    private String cachedTemp = "";
    private String cachedCond = "";
    private String cachedT0day = "";
    private String cachedT0cond = "";
    private String cachedT0hi = "";
    private String cachedT0lo = "";
    private String cachedT1day = "";
    private String cachedT1cond = "";
    private String cachedT1hi = "";
    private String cachedT1lo = "";
    private String cachedHumidity = "";
    private String cachedWind = "";
    private String cachedSunrise = "";
    private String cachedSunset = "";
    private String cachedAqiValue = "";
    private String cachedAqiCategory = "";
    private String cachedPrecipLabel = "";
    private String cachedFeelsLike = "";
    private String cachedUvIndex = "";
    private String cachedGust = "";
    private String lastInjectedPrecipLabel = "";
    private final Handler uploadReceiptHandler = new Handler(Looper.getMainLooper());
    private final MainActivity$uploadReceiptReceiver$1 uploadReceiptReceiver = new BroadcastReceiver() { // from class: com.weatherstartv.MainActivity$uploadReceiptReceiver$1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            this.this$0.refreshUploadReceiptUi(true);
        }
    };
    private final MainActivity$screenReceiver$1 screenReceiver = new BroadcastReceiver() { // from class: com.weatherstartv.MainActivity$screenReceiver$1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent != null ? intent.getAction() : null;
            if (action != null) {
                int iHashCode = action.hashCode();
                if (iHashCode == -2128145023) {
                    if (action.equals("android.intent.action.SCREEN_OFF")) {
                        this.this$0.getWebView$app_release().onPause();
                        this.this$0.getWebView$app_release().pauseTimers();
                        return;
                    }
                    return;
                }
                if (iHashCode == -1454123155 && action.equals("android.intent.action.SCREEN_ON")) {
                    this.this$0.getWebView$app_release().resumeTimers();
                    this.this$0.getWebView$app_release().onResume();
                }
            }
        }
    };
    private final Handler clockHandler = new Handler(Looper.getMainLooper());
    private final MainActivity$clockRunnable$1 clockRunnable = new Runnable() { // from class: com.weatherstartv.MainActivity$clockRunnable$1
        @Override // java.lang.Runnable
        public void run() {
            this.this$0.updateClockOverlay();
            this.this$0.clockHandler.postDelayed(this, 1000L);
        }
    };
    private final MainActivity$pulseRunnable$1 pulseRunnable = new Runnable() { // from class: com.weatherstartv.MainActivity$pulseRunnable$1
        @Override // java.lang.Runnable
        public void run() {
            ClockOverlayDrawable clockOverlayDrawable;
            PhotoFrameController photoFrameController = this.this$0.photoFrameController;
            LinearLayout linearLayout = null;
            if ((photoFrameController != null ? photoFrameController.getCurrentMode() : null) == PhotoFrameController.Mode.PHOTO) {
                LinearLayout linearLayout2 = this.this$0.clockOverlay;
                if (linearLayout2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("clockOverlay");
                } else {
                    linearLayout = linearLayout2;
                }
                if (linearLayout.getVisibility() == 0 && (clockOverlayDrawable = this.this$0.clockBgDrawable) != null) {
                    clockOverlayDrawable.tick();
                }
            }
            this.this$0.clockHandler.postDelayed(this, 100L);
        }
    };
    private final MainActivity$screenTrackRunnable$1 screenTrackRunnable = new MainActivity$screenTrackRunnable$1(this);

    /* JADX INFO: renamed from: dayThemes$delegate, reason: from kotlin metadata */
    private final Lazy dayThemes = LazyKt.lazy(new Function0<int[][]>() { // from class: com.weatherstartv.MainActivity$dayThemes$2
        @Override // kotlin.jvm.functions.Function0
        public final int[][] invoke() {
            return new int[][]{new int[]{-1526600, -743776, -539233, -336219, -3664, -6240, -10082, -13915, -18523, -24930, -30070, -33668, -27500, -21080, -15692, -11068, -16976, -24946, -1536358, -2585944, -3895112, -4942136, -3104564, -1789752}, new int[]{-4925209, -5712657, -6762505, -7812360, -8731398, -9519372, -8598808, -7678228, -6757648, -8202000, -9646360, -10697504, -11748648, -10698528, -9647896, -8597264, -7547660, -6498064, -5448470, -4398876, -4400408, -4401940, -4403472, -4665112}, new int[]{-7008, -9072, -11136, -13200, -15264, -17328, -14232, -11136, -8040, -10104, -12168, -14232, -16296, -13716, -11136, -8556, -10104, -12680, -736136, -1525128, -2314116, -2839932, -2049908, -997224}, new int[]{-4659512, -5709636, -6759760, -7809884, -8860008, -8334176, -7283024, -6231872, -5444408, -6494020, -7543632, -8593244, -9642856, -8593244, -7543632, -6494020, -5445440, -4660032, -3874624, -3089216, -4137788, -5186360, -5972788, -5185332}, new int[]{-2836248, -3363100, -3889952, -4416804, -4943656, -4417316, -3890976, -3364636, -2838296, -3102492, -3366688, -3630884, -3895080, -3368740, -2842400, -2316060, -2051868, -2050852, -2049836, -2048820, -2311984, -2575148, -2838312, -3099424}, new int[]{-17244, -19816, -22388, -24960, -27532, -25476, -23420, -21364, -19308, -21364, -23420, -25476, -27532, -24448, -21364, -18280, -15196, -16224, -18276, -741220, -1529696, -2317148, -1790808, -1002332}, new int[]{-5183260, -6232864, -7282468, -8332072, -9381676, -8856360, -8331044, -7805728, -7280412, -7805728, -8331044, -8856360, -9381676, -8594216, -7806756, -7019296, -6232864, -5709604, -5186344, -4663084, -4924198, -5185314, -5446430, -5184288}};
        }
    });

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean configureWebView$lambda$46(View view) {
        return true;
    }

    private final String uvLabel(double uv) {
        if (uv < 3.0d) {
            return "LOW";
        }
        if (uv < 6.0d) {
            return "MOD";
        }
        if (uv < 8.0d) {
            return "HIGH";
        }
        return uv < 11.0d ? "V.HIGH" : "EXTREME";
    }

    /* JADX INFO: renamed from: getFrameoWatcher$app_release, reason: from getter */
    public final FrameoPhotoWatcher getFrameoWatcher() {
        return this.frameoWatcher;
    }

    public final LocationWatcher getLocationWatcher() {
        return this.locationWatcher;
    }

    /* JADX INFO: renamed from: photoFrameControllerOrNull, reason: from getter */
    public final PhotoFrameController getPhotoFrameController() {
        return this.photoFrameController;
    }

    public final void setFrameoWatcher$app_release(FrameoPhotoWatcher frameoPhotoWatcher) {
        this.frameoWatcher = frameoPhotoWatcher;
    }

    public final void setLocationBridge(LocationBridge locationBridge) {
        Intrinsics.checkNotNullParameter(locationBridge, "<set-?>");
        this.locationBridge = locationBridge;
    }

    public final void setPhotosAuthService(GooglePhotosAuthService googlePhotosAuthService) {
        Intrinsics.checkNotNullParameter(googlePhotosAuthService, "<set-?>");
        this.photosAuthService = googlePhotosAuthService;
    }

    public final void setWebView$app_release(WebView webView) {
        Intrinsics.checkNotNullParameter(webView, "<set-?>");
        this.webView = webView;
    }

    public final WebView getWebView$app_release() {
        WebView webView = this.webView;
        if (webView != null) {
            return webView;
        }
        Intrinsics.throwUninitializedPropertyAccessException("webView");
        return null;
    }

    public final LocationBridge getLocationBridge() {
        LocationBridge locationBridge = this.locationBridge;
        if (locationBridge != null) {
            return locationBridge;
        }
        Intrinsics.throwUninitializedPropertyAccessException("locationBridge");
        return null;
    }

    public final GooglePhotosAuthService getPhotosAuthService() {
        GooglePhotosAuthService googlePhotosAuthService = this.photosAuthService;
        if (googlePhotosAuthService != null) {
            return googlePhotosAuthService;
        }
        Intrinsics.throwUninitializedPropertyAccessException("photosAuthService");
        return null;
    }

    public final GooglePhotosSync getGoogleSync() {
        GooglePhotosSync googlePhotosSync = this.googleSync;
        if (googlePhotosSync != null) {
            return googlePhotosSync;
        }
        Intrinsics.throwUninitializedPropertyAccessException("googleSync");
        return null;
    }

    public final GooglePhotosService getPhotosService() {
        GooglePhotosService googlePhotosService = this.photosService;
        if (googlePhotosService != null) {
            return googlePhotosService;
        }
        Intrinsics.throwUninitializedPropertyAccessException("photosService");
        return null;
    }

    public final void previewSolarEvent(String kindStr, String time) {
        Intrinsics.checkNotNullParameter(kindStr, "kindStr");
        Intrinsics.checkNotNullParameter(time, "time");
        SolarEventOverlay.Kind kind = StringsKt.startsWith$default(kindStr, "sunset", false, 2, (Object) null) ? SolarEventOverlay.Kind.SUNSET : SolarEventOverlay.Kind.SUNRISE;
        SolarEventOverlay solarEventOverlay = this.solarEventOverlay;
        if (solarEventOverlay != null) {
            solarEventOverlay.show(kind, time, new Function0<Unit>() { // from class: com.weatherstartv.MainActivity.previewSolarEvent.1
                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2() {
                }

                @Override // kotlin.jvm.functions.Function0
                public /* bridge */ /* synthetic */ Unit invoke() {
                    invoke2();
                    return Unit.INSTANCE;
                }
            });
        }
    }

    public final PluginManager getPluginManager() {
        PluginManager pluginManager = this.pluginManager;
        if (pluginManager != null) {
            return pluginManager;
        }
        Intrinsics.throwUninitializedPropertyAccessException("pluginManager");
        return null;
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainActivity mainActivity = this;
        OteTls.INSTANCE.init(mainActivity);
        SecurePrefs.INSTANCE.migrateFromPlaintext(mainActivity);
        LauncherHelper.INSTANCE.assertAsDefaultLauncher(mainActivity);
        getWindow().addFlags(128);
        setContentView(R.layout.activity_main);
        initBackHandler();
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat insetsController = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        Intrinsics.checkNotNullExpressionValue(insetsController, "getInsetsController(...)");
        this.insetsController = insetsController;
        if (insetsController == null) {
            Intrinsics.throwUninitializedPropertyAccessException("insetsController");
            insetsController = null;
        }
        insetsController.setSystemBarsBehavior(2);
        hideSystemBars();
        View viewFindViewById = findViewById(R.id.webview);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
        setWebView$app_release((WebView) viewFindViewById);
        configureWebView();
        setLocationBridge(new LocationBridge(this, getWebView$app_release()));
        getLocationBridge().initDefaultVolume();
        getWebView$app_release().addJavascriptInterface(getLocationBridge(), "Android");
        getWebView$app_release().setWebViewClient(new KioskWebViewClient(mainActivity));
        initPhotoFrame();
        View viewFindViewById2 = findViewById(R.id.plugin_card_overlay);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
        this.pluginCardOverlay = (PluginCardOverlay) viewFindViewById2;
        this.pluginManager = new PluginManager(mainActivity);
        getPluginManager().initialize();
        initUploadReceiptUi();
        registerReceiver(this.uploadReceiptReceiver, new IntentFilter(UploadReceiptStore.ACTION_RECEIPT_UPDATED));
        MainActivity$screenReceiver$1 mainActivity$screenReceiver$1 = this.screenReceiver;
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.SCREEN_OFF");
        intentFilter.addAction("android.intent.action.SCREEN_ON");
        Unit unit = Unit.INSTANCE;
        registerReceiver(mainActivity$screenReceiver$1, intentFilter);
        this.redrawPump.run();
        NtpSyncManager.INSTANCE.start(mainActivity);
        SoundEffectManager.INSTANCE.init(mainActivity);
        if (Calendar.getInstance().get(1) < 2024) {
            Log.w("MainActivity", "Clock not synced — scheduling auto-reload in 45s");
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda8
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.onCreate$lambda$1(this.f$0);
                }
            }, 45000L);
        }
        FrameoPhotoWatcher frameoPhotoWatcher = new FrameoPhotoWatcher(mainActivity);
        frameoPhotoWatcher.setOnPhotoReceived(new Function1<File, Unit>() { // from class: com.weatherstartv.MainActivity$onCreate$3$1
            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(File file) {
                invoke2(file);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(File file) {
                Intrinsics.checkNotNullParameter(file, "file");
                Log.d("MainActivity", "Frameo photo received: " + file.getName());
            }
        });
        frameoPhotoWatcher.start();
        frameoPhotoWatcher.syncExisting();
        this.frameoWatcher = frameoPhotoWatcher;
        LocationWatcher locationWatcher = new LocationWatcher(this);
        locationWatcher.start();
        this.locationWatcher = locationWatcher;
        getLocationBridge().setLocationWatcher(this.locationWatcher);
        try {
            HomeAssistantApi homeAssistantApi = new HomeAssistantApi(this, getLocationBridge(), 0, 4, null);
            this.homeAssistantApi = homeAssistantApi;
            homeAssistantApi.setCaptureFrame(new Function0<byte[]>() { // from class: com.weatherstartv.MainActivity.onCreate.5
                {
                    super(0);
                }

                @Override // kotlin.jvm.functions.Function0
                public final byte[] invoke() {
                    return MainActivity.this.captureScreenFrame();
                }
            });
            HomeAssistantApi homeAssistantApi2 = this.homeAssistantApi;
            if (homeAssistantApi2 != null) {
                homeAssistantApi2.start();
            }
            HomeAssistantApi homeAssistantApi3 = this.homeAssistantApi;
            if (homeAssistantApi3 != null) {
                FrameAnnouncer frameAnnouncer = new FrameAnnouncer(this, HomeAssistantApi.PORT);
                frameAnnouncer.start("On the 8's (" + Build.MODEL + ')', homeAssistantApi3.getPairingManager().getFrameId(), BuildConfig.VERSION_NAME);
                this.frameAnnouncer = frameAnnouncer;
            }
            this.clockHandler.postDelayed(this.screenTrackRunnable, 3000L);
            Log.d("MainActivity", "Home Assistant API started on port 8088");
        } catch (Exception e) {
            Log.e("MainActivity", "Failed to start HA API: " + e.getMessage());
        }
        try {
            WebDisplayServer webDisplayServer = new WebDisplayServer(this, WebDisplayServer.INSTANCE.shouldExposeOnLan(this) ? "0.0.0.0" : "127.0.0.1", 0, new Function0<byte[]>() { // from class: com.weatherstartv.MainActivity.onCreate.7
                {
                    super(0);
                }

                @Override // kotlin.jvm.functions.Function0
                public final byte[] invoke() {
                    return MainActivity.this.captureScreenFrame();
                }
            }, 4, null);
            webDisplayServer.startSafely();
            this.webDisplayServer = webDisplayServer;
        } catch (Exception e2) {
            Log.e("MainActivity", "Failed to start web display server: " + e2.getMessage());
        }
        try {
            PhotoRelaySocket photoRelaySocket = new PhotoRelaySocket(this, new PairingManager(this).getFrameId());
            photoRelaySocket.start();
            this.photoRelaySocket = photoRelaySocket;
        } catch (Exception e3) {
            Log.e("MainActivity", "Failed to start photo relay socket: " + e3.getMessage());
        }
        try {
            this.solarEventOverlay = (SolarEventOverlay) findViewById(R.id.solar_event_overlay);
            SolarEventOverlay solarEventOverlay = this.solarEventOverlay;
            Intrinsics.checkNotNull(solarEventOverlay);
            SolarEventScheduler solarEventScheduler = new SolarEventScheduler(this, solarEventOverlay, new Function0<Integer>() { // from class: com.weatherstartv.MainActivity.onCreate.10
                {
                    super(0);
                }

                /* JADX WARN: Can't rename method to resolve collision */
                @Override // kotlin.jvm.functions.Function0
                public final Integer invoke() {
                    MainActivity mainActivity2 = MainActivity.this;
                    return mainActivity2.parseClockMinutes(mainActivity2.cachedSunrise);
                }
            }, new Function0<Integer>() { // from class: com.weatherstartv.MainActivity.onCreate.11
                {
                    super(0);
                }

                /* JADX WARN: Can't rename method to resolve collision */
                @Override // kotlin.jvm.functions.Function0
                public final Integer invoke() {
                    MainActivity mainActivity2 = MainActivity.this;
                    return mainActivity2.parseClockMinutes(mainActivity2.cachedSunset);
                }
            });
            solarEventScheduler.start();
            this.solarEventScheduler = solarEventScheduler;
        } catch (Exception e4) {
            Log.e("MainActivity", "Failed to start solar event scheduler: " + e4.getMessage());
        }
        if (savedInstanceState == null) {
            long jElapsedRealtime = SystemClock.elapsedRealtime();
            long jCoerceAtLeast = jElapsedRealtime < 12000 ? RangesKt.coerceAtLeast(8000 - jElapsedRealtime, 3000L) : 0L;
            Runnable runnable = new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda9
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.onCreate$lambda$9(this.f$0);
                }
            };
            if (jCoerceAtLeast > 0) {
                new Handler(Looper.getMainLooper()).postDelayed(runnable, jCoerceAtLeast);
            } else {
                runnable.run();
            }
        }
        String string = getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("photos_enabled", "true");
        if (string == null) {
            string = "true";
        }
        boolean zAreEqual = Intrinsics.areEqual(string, "true");
        final int[] iArr = {0};
        this.clockHandler.postDelayed(new Runnable() { // from class: com.weatherstartv.MainActivity$onCreate$weatherCacheRunnable$1
            @Override // java.lang.Runnable
            public void run() {
                this.this$0.cacheWeatherData();
                int[] iArr2 = iArr;
                iArr2[0] = iArr2[0] + 1;
                if (this.this$0.cachedTemp.length() != 0 || iArr[0] >= 6) {
                    return;
                }
                this.this$0.clockHandler.postDelayed(this, DeviceOrientationRequest.OUTPUT_PERIOD_MEDIUM);
            }
        }, 8000L);
        if (zAreEqual) {
            this.clockHandler.postDelayed(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda10
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.onCreate$lambda$10(this.f$0);
                }
            }, DeviceOrientationRequest.OUTPUT_PERIOD_DEFAULT);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$1(MainActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Log.d("MainActivity", "Auto-reloading WebView after clock sync wait");
        this$0.getWebView$app_release().reload();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$9(MainActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.getWebView$app_release().loadUrl(this$0.buildInitialUrl());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$10(MainActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        PhotoFrameController photoFrameController = this$0.photoFrameController;
        if (photoFrameController == null || !photoFrameController.getRunning()) {
            Log.d("MainActivity", "Auto-starting photo frame (delayed boot)");
            startPhotoFrame$default(this$0, false, 1, null);
        }
    }

    private final void initBackHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback() { // from class: com.weatherstartv.MainActivity.initBackHandler.1
            {
                super(true);
            }

            @Override // androidx.activity.OnBackPressedCallback
            public void handleOnBackPressed() {
                ActivityInfo activityInfo;
                try {
                    Intent intent = new Intent("android.intent.action.MAIN");
                    intent.addCategory("android.intent.category.HOME");
                    ResolveInfo resolveInfoResolveActivity = MainActivity.this.getPackageManager().resolveActivity(intent, 65536);
                    if (Intrinsics.areEqual((resolveInfoResolveActivity == null || (activityInfo = resolveInfoResolveActivity.activityInfo) == null) ? null : activityInfo.packageName, MainActivity.this.getPackageName())) {
                        MainActivity.this.getWebView$app_release().evaluateJavascript("if(window.kioskHandleBack)window.kioskHandleBack();", null);
                        return;
                    }
                } catch (Exception unused) {
                }
                long jCurrentTimeMillis = System.currentTimeMillis();
                if (jCurrentTimeMillis - MainActivity.this.lastBackPress >= 2000) {
                    MainActivity.this.lastBackPress = jCurrentTimeMillis;
                    Toast.makeText(MainActivity.this, "Press back again to exit", 0).show();
                } else {
                    setEnabled(false);
                    MainActivity.this.getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemBars();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        Intrinsics.checkNotNullParameter(permissions, "permissions");
        Intrinsics.checkNotNullParameter(grantResults, "grantResults");
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1001) {
            getLocationBridge().onPermissionResult(((grantResults.length == 0) ^ true) && grantResults[0] == 0);
        } else if (requestCode == 1002) {
            if ((!(grantResults.length == 0)) && grantResults[0] == 0) {
                startPhotoFrame(false);
            }
        }
    }

    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onSaveInstanceState(Bundle outState) {
        Intrinsics.checkNotNullParameter(outState, "outState");
        super.onSaveInstanceState(outState);
        getWebView$app_release().saveState(outState);
    }

    @Override // android.app.Activity
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        Intrinsics.checkNotNullParameter(savedInstanceState, "savedInstanceState");
        super.onRestoreInstanceState(savedInstanceState);
        getWebView$app_release().restoreState(savedInstanceState);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        Unit unit;
        Unit unit2;
        Unit unit3;
        FrameAnnouncer frameAnnouncer = this.frameAnnouncer;
        if (frameAnnouncer != null) {
            frameAnnouncer.stop();
        }
        HomeAssistantApi homeAssistantApi = this.homeAssistantApi;
        if (homeAssistantApi != null) {
            homeAssistantApi.stop();
        }
        LocationWatcher locationWatcher = this.locationWatcher;
        if (locationWatcher != null) {
            locationWatcher.stop();
        }
        this.clockHandler.removeCallbacks(this.redrawPump);
        if (this.googleSync != null) {
            getGoogleSync().stop();
        }
        try {
            Result.Companion companion = Result.INSTANCE;
            MainActivity mainActivity = this;
            WebDisplayServer webDisplayServer = this.webDisplayServer;
            if (webDisplayServer != null) {
                webDisplayServer.stop();
                unit3 = Unit.INSTANCE;
            } else {
                unit3 = null;
            }
            Result.m408constructorimpl(unit3);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        try {
            Result.Companion companion3 = Result.INSTANCE;
            MainActivity mainActivity2 = this;
            PhotoRelaySocket photoRelaySocket = this.photoRelaySocket;
            if (photoRelaySocket != null) {
                photoRelaySocket.stop();
                unit2 = Unit.INSTANCE;
            } else {
                unit2 = null;
            }
            Result.m408constructorimpl(unit2);
        } catch (Throwable th2) {
            Result.Companion companion4 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th2));
        }
        try {
            Result.Companion companion5 = Result.INSTANCE;
            MainActivity mainActivity3 = this;
            SolarEventScheduler solarEventScheduler = this.solarEventScheduler;
            if (solarEventScheduler != null) {
                solarEventScheduler.stop();
                unit = Unit.INSTANCE;
            } else {
                unit = null;
            }
            Result.m408constructorimpl(unit);
        } catch (Throwable th3) {
            Result.Companion companion6 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th3));
        }
        getPluginManager().stop();
        PluginCardOverlay pluginCardOverlay = this.pluginCardOverlay;
        if (pluginCardOverlay == null) {
            Intrinsics.throwUninitializedPropertyAccessException("pluginCardOverlay");
            pluginCardOverlay = null;
        }
        pluginCardOverlay.cleanup();
        getLocationBridge().shutdownTts();
        this.clockHandler.removeCallbacksAndMessages(null);
        this.uploadReceiptHandler.removeCallbacksAndMessages(null);
        ObjectAnimator objectAnimator = this.alertPulseAnimator;
        if (objectAnimator != null) {
            objectAnimator.cancel();
        }
        PhotoFrameController photoFrameController = this.photoFrameController;
        if (photoFrameController != null) {
            photoFrameController.stop();
        }
        FrameoPhotoWatcher frameoPhotoWatcher = this.frameoWatcher;
        if (frameoPhotoWatcher != null) {
            frameoPhotoWatcher.stop();
        }
        FrameoSandboxOverlay frameoSandboxOverlay = this.frameoSandboxOverlay;
        if (frameoSandboxOverlay != null) {
            frameoSandboxOverlay.setOnExit(null);
        }
        FrameoSandboxOverlay frameoSandboxOverlay2 = this.frameoSandboxOverlay;
        if (frameoSandboxOverlay2 != null) {
            frameoSandboxOverlay2.setOnMinimize(null);
        }
        FrameoSandboxOverlay frameoSandboxOverlay3 = this.frameoSandboxOverlay;
        if (frameoSandboxOverlay3 != null) {
            frameoSandboxOverlay3.exit();
        }
        try {
            Result.Companion companion7 = Result.INSTANCE;
            MainActivity mainActivity4 = this;
            unregisterReceiver(this.uploadReceiptReceiver);
            Result.m408constructorimpl(Unit.INSTANCE);
        } catch (Throwable th4) {
            Result.Companion companion8 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th4));
        }
        try {
            Result.Companion companion9 = Result.INSTANCE;
            MainActivity mainActivity5 = this;
            unregisterReceiver(this.screenReceiver);
            Result.m408constructorimpl(Unit.INSTANCE);
        } catch (Throwable th5) {
            Result.Companion companion10 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th5));
        }
        getPhotosService().release();
        SoundEffectManager.INSTANCE.shutdown();
        super.onDestroy();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        getWebView$app_release().evaluateJavascript("if(window.musicSetEnabled)window.musicSetEnabled(false);", null);
        getWebView$app_release().onPause();
        getWebView$app_release().pauseTimers();
        this.clockHandler.removeCallbacks(this.clockRunnable);
        this.clockHandler.removeCallbacks(this.pulseRunnable);
        PhotoFrameController photoFrameController = this.photoFrameController;
        if (photoFrameController != null) {
            photoFrameController.pause();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        PhotoFrameController photoFrameController;
        super.onResume();
        getWebView$app_release().resumeTimers();
        getWebView$app_release().onResume();
        final SharedPreferences sharedPreferences = getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        String string = sharedPreferences.getString("music_enabled", "1");
        if (string == null) {
            string = "1";
        }
        boolean z = Intrinsics.areEqual(string, "1") && !getLocationBridge().isNightMode();
        getWebView$app_release().evaluateJavascript("if(window.musicSetEnabled)window.musicSetEnabled(" + z + ");", null);
        long[] jArr = {1000, 3000, DeviceOrientationRequest.OUTPUT_PERIOD_FAST};
        for (int i = 0; i < 3; i++) {
            this.clockHandler.postDelayed(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda11
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.onResume$lambda$16(sharedPreferences, this);
                }
            }, jArr[i]);
        }
        hideSystemBars();
        String string2 = sharedPreferences.getString("photos_enabled", "true");
        if (string2 == null) {
            string2 = "true";
        }
        boolean zAreEqual = Intrinsics.areEqual(string2, "true");
        PhotoFrameController photoFrameController2 = this.photoFrameController;
        if (photoFrameController2 != null && photoFrameController2.getRunning()) {
            PhotoFrameController photoFrameController3 = this.photoFrameController;
            if (photoFrameController3 != null) {
                photoFrameController3.resume();
            }
            this.clockHandler.post(this.clockRunnable);
            this.clockHandler.post(this.pulseRunnable);
        } else if (zAreEqual && ((photoFrameController = this.photoFrameController) == null || !photoFrameController.getRunning())) {
            startPhotoFrame$default(this, false, 1, null);
        }
        refreshUploadReceiptUi$default(this, false, 1, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onResume$lambda$16(SharedPreferences sharedPreferences, MainActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        String string = sharedPreferences.getString("music_enabled", "1");
        if (string == null) {
            string = "1";
        }
        boolean z = Intrinsics.areEqual(string, "1") && !this$0.getLocationBridge().isNightMode();
        this$0.getWebView$app_release().evaluateJavascript("if(window.musicSetEnabled)window.musicSetEnabled(" + z + ");", null);
    }

    public final void showNativeSettings() {
        if (getSupportFragmentManager().findFragmentByTag(SettingsDialog.TAG) != null) {
            return;
        }
        SettingsDialog settingsDialog = new SettingsDialog();
        settingsDialog.setWebView(getWebView$app_release());
        settingsDialog.setLocationBridge(getLocationBridge());
        settingsDialog.show(getSupportFragmentManager(), SettingsDialog.TAG);
    }

    public final void reloadWithCurrentPrefs() {
        getWebView$app_release().loadUrl(buildInitialUrl());
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        final String stringExtra = intent != null ? intent.getStringExtra("showScreen") : null;
        if (stringExtra != null) {
            getWebView$app_release().postDelayed(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda14
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.onNewIntent$lambda$17(this.f$0, stringExtra);
                }
            }, 500L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onNewIntent$lambda$17(MainActivity this$0, String str) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.getLocationBridge().showScreen(str);
    }

    public static /* synthetic */ void startPhotoFrame$default(MainActivity mainActivity, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = true;
        }
        mainActivity.startPhotoFrame(z);
    }

    public final void startPhotoFrame(boolean requestPhotoPermission) {
        Log.d("MainActivity", "startPhotoFrame: reqPerm=" + requestPhotoPermission + " auth=" + getPhotosAuthService().isAuthenticated() + " filePerm=" + hasPhotoPermission());
        if (requestPhotoPermission && !getPhotosAuthService().isAuthenticated() && !hasPhotoPermission()) {
            Log.d("MainActivity", "startPhotoFrame: requesting permission dialog");
            requestPhotoPermission();
            return;
        }
        if (this.photoFrameController == null) {
            Log.d("MainActivity", "startPhotoFrame: creating controller");
            createPhotoFrameController();
        }
        Log.d("MainActivity", "startPhotoFrame: calling controller.start()");
        PhotoFrameController photoFrameController = this.photoFrameController;
        if (photoFrameController != null) {
            photoFrameController.start();
        }
        this.clockHandler.post(this.clockRunnable);
        this.clockHandler.post(this.pulseRunnable);
        refreshUploadReceiptUi$default(this, false, 1, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final byte[] captureScreenFrame() {
        try {
            final View rootView = getWindow().getDecorView().getRootView();
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(rootView.getWidth(), rootView.getHeight(), Bitmap.Config.ARGB_8888);
            Intrinsics.checkNotNullExpressionValue(bitmapCreateBitmap, "createBitmap(...)");
            final Canvas canvas = new Canvas(bitmapCreateBitmap);
            final CountDownLatch countDownLatch = new CountDownLatch(1);
            runOnUiThread(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda15
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.captureScreenFrame$lambda$18(rootView, canvas, countDownLatch);
                }
            });
            countDownLatch.await(2L, TimeUnit.SECONDS);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            bitmapCreateBitmap.compress(Bitmap.CompressFormat.JPEG, 60, byteArrayOutputStream);
            bitmapCreateBitmap.recycle();
            return byteArrayOutputStream.toByteArray();
        } catch (Exception e) {
            Log.e("MainActivity", "Frame capture failed: " + e.getMessage());
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void captureScreenFrame$lambda$18(View view, Canvas canvas, CountDownLatch latch) {
        Intrinsics.checkNotNullParameter(canvas, "$canvas");
        Intrinsics.checkNotNullParameter(latch, "$latch");
        view.draw(canvas);
        latch.countDown();
    }

    public final void stopPhotoFrame() {
        PhotoFrameController photoFrameController = this.photoFrameController;
        if (photoFrameController != null) {
            photoFrameController.stop();
        }
        this.clockHandler.removeCallbacks(this.clockRunnable);
        this.clockHandler.removeCallbacks(this.pulseRunnable);
        getWebView$app_release().setVisibility(0);
        PhotoSlideshowView photoSlideshowView = this.slideshowView;
        if (photoSlideshowView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("slideshowView");
            photoSlideshowView = null;
        }
        photoSlideshowView.setVisibility(8);
        LinearLayout linearLayout = this.clockOverlay;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("clockOverlay");
            linearLayout = null;
        }
        linearLayout.setVisibility(8);
        refreshUploadReceiptUi$default(this, false, 1, null);
    }

    public final void resetPhotoFrame() {
        getPhotosService().invalidateCatalog();
        PhotoFrameController photoFrameController = this.photoFrameController;
        if (photoFrameController != null) {
            photoFrameController.resetInitialization();
        }
    }

    public final void onWeatherCycleComplete() {
        final PhotoFrameController photoFrameController = this.photoFrameController;
        if (photoFrameController != null && photoFrameController.getRunning() && photoFrameController.getCurrentMode() == PhotoFrameController.Mode.WEATHER) {
            Log.d("MainActivity", "Weather cycle complete");
            Pair<PluginManager.PluginInfo, String> nextWeatherPlugin = getPluginManager().getNextWeatherPlugin();
            if (nextWeatherPlugin != null) {
                showPluginCard(nextWeatherPlugin.component1(), nextWeatherPlugin.component2(), new Function0<Unit>() { // from class: com.weatherstartv.MainActivity.onWeatherCycleComplete.1
                    {
                        super(0);
                    }

                    @Override // kotlin.jvm.functions.Function0
                    public /* bridge */ /* synthetic */ Unit invoke() {
                        invoke2();
                        return Unit.INSTANCE;
                    }

                    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                    public final void invoke2() {
                        photoFrameController.switchToPhotosFromCallback(photoFrameController.getReadyBitmap());
                    }
                });
            } else {
                photoFrameController.switchToPhotosFromCallback(photoFrameController.getReadyBitmap());
            }
        }
    }

    public final void showPluginCard(final PluginManager.PluginInfo plugin, String data, final Function0<Unit> onDone) {
        Intrinsics.checkNotNullParameter(plugin, "plugin");
        Intrinsics.checkNotNullParameter(data, "data");
        Intrinsics.checkNotNullParameter(onDone, "onDone");
        String strBuildConfigJson = getPluginManager().buildConfigJson(plugin);
        PluginCardOverlay pluginCardOverlay = null;
        if (Intrinsics.areEqual(plugin.getPosition(), "fullscreen")) {
            LinearLayout linearLayout = this.clockOverlay;
            if (linearLayout == null) {
                Intrinsics.throwUninitializedPropertyAccessException("clockOverlay");
                linearLayout = null;
            }
            linearLayout.animate().alpha(plugin.getProvider() != null ? 0.0f : 0.18f).setDuration(1500L).start();
        }
        PluginCardOverlay pluginCardOverlay2 = this.pluginCardOverlay;
        if (pluginCardOverlay2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("pluginCardOverlay");
            pluginCardOverlay2 = null;
        }
        pluginCardOverlay2.setOnDismissed(new Function0<Unit>() { // from class: com.weatherstartv.MainActivity.showPluginCard.1
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            {
                super(0);
            }

            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Unit invoke() {
                invoke2();
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2() {
                if (Intrinsics.areEqual(plugin.getPosition(), "fullscreen")) {
                    PhotoFrameController photoFrameController = this.photoFrameController;
                    LinearLayout linearLayout2 = null;
                    if ((photoFrameController != null ? photoFrameController.getCurrentMode() : null) == PhotoFrameController.Mode.PHOTO) {
                        LinearLayout linearLayout3 = this.clockOverlay;
                        if (linearLayout3 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("clockOverlay");
                        } else {
                            linearLayout2 = linearLayout3;
                        }
                        linearLayout2.animate().alpha(1.0f).setDuration(1000L).start();
                    }
                }
                onDone.invoke();
            }
        });
        PluginCardOverlay pluginCardOverlay3 = this.pluginCardOverlay;
        if (pluginCardOverlay3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("pluginCardOverlay");
        } else {
            pluginCardOverlay = pluginCardOverlay3;
        }
        pluginCardOverlay.showPlugin(plugin, data, strBuildConfigJson, getPluginManager().showDurationMs(plugin, data));
    }

    public final void showPluginNow(PluginManager.PluginInfo plugin, String data) {
        Intrinsics.checkNotNullParameter(plugin, "plugin");
        Intrinsics.checkNotNullParameter(data, "data");
        PluginCardOverlay pluginCardOverlay = this.pluginCardOverlay;
        PluginCardOverlay pluginCardOverlay2 = null;
        if (pluginCardOverlay == null) {
            Intrinsics.throwUninitializedPropertyAccessException("pluginCardOverlay");
            pluginCardOverlay = null;
        }
        if (pluginCardOverlay.getShowing() != null) {
            PluginCardOverlay pluginCardOverlay3 = this.pluginCardOverlay;
            if (pluginCardOverlay3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("pluginCardOverlay");
            } else {
                pluginCardOverlay2 = pluginCardOverlay3;
            }
            pluginCardOverlay2.dismiss();
        }
        PhotoFrameController photoFrameController = this.photoFrameController;
        if (photoFrameController != null && photoFrameController.getRunning() && photoFrameController.getCurrentMode() == PhotoFrameController.Mode.PHOTO) {
            photoFrameController.presentPlugin(plugin, data);
        } else {
            showPluginCard(plugin, data, new Function0<Unit>() { // from class: com.weatherstartv.MainActivity.showPluginNow.1
                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2() {
                }

                @Override // kotlin.jvm.functions.Function0
                public /* bridge */ /* synthetic */ Unit invoke() {
                    invoke2();
                    return Unit.INSTANCE;
                }
            });
        }
    }

    public final void updateClockPosition(String position) {
        Intrinsics.checkNotNullParameter(position, "position");
        LinearLayout linearLayout = this.clockOverlay;
        LinearLayout linearLayout2 = null;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("clockOverlay");
            linearLayout = null;
        }
        ViewGroup.LayoutParams layoutParams = linearLayout.getLayoutParams();
        Intrinsics.checkNotNull(layoutParams, "null cannot be cast to non-null type android.widget.FrameLayout.LayoutParams");
        FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) layoutParams;
        int i = 8388661;
        switch (position.hashCode()) {
            case -948738625:
                if (position.equals("Top-Left")) {
                    i = 8388659;
                }
                break;
            case 659534692:
                position.equals("Top-Right");
                break;
            case 1011541609:
                if (position.equals("Bottom-Left")) {
                    i = 8388691;
                }
                break;
            case 1298679802:
                if (position.equals("Bottom-Right")) {
                    i = 8388693;
                }
                break;
        }
        layoutParams2.gravity = i;
        LinearLayout linearLayout3 = this.clockOverlay;
        if (linearLayout3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("clockOverlay");
        } else {
            linearLayout2 = linearLayout3;
        }
        linearLayout2.setLayoutParams(layoutParams2);
    }

    public final void updatePhotoDuration(int seconds) {
        PhotoSlideshowView photoSlideshowView = this.slideshowView;
        if (photoSlideshowView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("slideshowView");
            photoSlideshowView = null;
        }
        photoSlideshowView.setPhotoDurationMs(((long) seconds) * 1000);
    }

    public static /* synthetic */ void refreshPhotoConfiguration$default(MainActivity mainActivity, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = true;
        }
        mainActivity.refreshPhotoConfiguration(z);
    }

    public final void refreshPhotoConfiguration(boolean restartIfRunning) {
        PhotoFrameController photoFrameController = this.photoFrameController;
        boolean z = false;
        if (photoFrameController != null && photoFrameController.getRunning()) {
            z = true;
        }
        resetPhotoFrame();
        if (restartIfRunning && z) {
            stopPhotoFrame();
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.refreshPhotoConfiguration$lambda$19(this.f$0);
                }
            }, 250L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void refreshPhotoConfiguration$lambda$19(MainActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.startPhotoFrame(false);
    }

    public final void fetchGooglePhotoAlbums(final Function2<? super List<GooglePhotosService.GoogleAlbum>, ? super String, Unit> callback) {
        Intrinsics.checkNotNullParameter(callback, "callback");
        new Thread(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda21
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.fetchGooglePhotoAlbums$lambda$22(this.f$0, callback);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void fetchGooglePhotoAlbums$lambda$22(MainActivity this$0, final Function2 callback) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(callback, "$callback");
        try {
            final List<GooglePhotosService.GoogleAlbum> listListGoogleAlbums = this$0.getPhotosService().listGoogleAlbums();
            this$0.runOnUiThread(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.fetchGooglePhotoAlbums$lambda$22$lambda$20(callback, listListGoogleAlbums);
                }
            });
        } catch (Exception e) {
            this$0.runOnUiThread(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.fetchGooglePhotoAlbums$lambda$22$lambda$21(callback, e);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void fetchGooglePhotoAlbums$lambda$22$lambda$20(Function2 callback, List albums) {
        Intrinsics.checkNotNullParameter(callback, "$callback");
        Intrinsics.checkNotNullParameter(albums, "$albums");
        callback.invoke(albums, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void fetchGooglePhotoAlbums$lambda$22$lambda$21(Function2 callback, Exception e) {
        Intrinsics.checkNotNullParameter(callback, "$callback");
        Intrinsics.checkNotNullParameter(e, "$e");
        List listEmptyList = CollectionsKt.emptyList();
        String message = e.getMessage();
        if (message == null) {
            message = "Failed to load albums";
        }
        callback.invoke(listEmptyList, message);
    }

    public final String selectedGoogleAlbumSummary() {
        return getPhotosService().selectedGoogleAlbumSummary();
    }

    public final List<String> selectedGoogleAlbumIds() {
        return getPhotosService().selectedGoogleAlbumIds();
    }

    public final void setSelectedGoogleAlbums(List<GooglePhotosService.GoogleAlbum> albums) {
        Intrinsics.checkNotNullParameter(albums, "albums");
        getPhotosService().setSelectedGoogleAlbums(albums);
    }

    public final void clearSelectedGoogleAlbums() {
        getPhotosService().clearSelectedGoogleAlbums();
    }

    public static /* synthetic */ String launchFrameoSandbox$default(MainActivity mainActivity, int i, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = 5;
        }
        return mainActivity.launchFrameoSandbox(i);
    }

    public final String launchFrameoSandbox(int timeoutMinutes) {
        try {
            FrameoSandboxOverlay frameoSandboxOverlay = this.frameoSandboxOverlay;
            if (frameoSandboxOverlay != null) {
                frameoSandboxOverlay.setOnExit(null);
            }
            FrameoSandboxOverlay frameoSandboxOverlay2 = this.frameoSandboxOverlay;
            if (frameoSandboxOverlay2 != null) {
                frameoSandboxOverlay2.setOnMinimize(null);
            }
            FrameoSandboxOverlay frameoSandboxOverlay3 = this.frameoSandboxOverlay;
            if (frameoSandboxOverlay3 != null) {
                frameoSandboxOverlay3.exit();
            }
            Runtime.getRuntime().exec(new String[]{"su", "-c", "pm enable net.frameo.frame"}).waitFor();
            FrameoSandboxOverlay frameoSandboxOverlay4 = new FrameoSandboxOverlay(this);
            frameoSandboxOverlay4.setOnExit(new Function0<Unit>() { // from class: com.weatherstartv.MainActivity$launchFrameoSandbox$1$1
                {
                    super(0);
                }

                @Override // kotlin.jvm.functions.Function0
                public /* bridge */ /* synthetic */ Unit invoke() {
                    invoke2();
                    return Unit.INSTANCE;
                }

                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2() {
                    this.this$0.frameoSandboxOverlay = null;
                    this.this$0.returnFromSandbox();
                }
            });
            frameoSandboxOverlay4.setOnMinimize(new Function0<Unit>() { // from class: com.weatherstartv.MainActivity$launchFrameoSandbox$1$2
                {
                    super(0);
                }

                @Override // kotlin.jvm.functions.Function0
                public /* bridge */ /* synthetic */ Unit invoke() {
                    invoke2();
                    return Unit.INSTANCE;
                }

                /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
                public final void invoke2() {
                    this.this$0.returnFromSandbox();
                }
            });
            this.frameoSandboxOverlay = frameoSandboxOverlay4;
            frameoSandboxOverlay4.show(timeoutMinutes);
            Intent launchIntentForPackage = getPackageManager().getLaunchIntentForPackage("net.frameo.frame");
            if (launchIntentForPackage == null) {
                return "Frameo is not installed";
            }
            launchIntentForPackage.addFlags(268435456);
            startActivity(launchIntentForPackage);
            return null;
        } catch (Exception e) {
            String message = e.getMessage();
            if (message == null) {
                message = "Failed to launch Frameo sandbox";
            }
            return message;
        }
    }

    public static /* synthetic */ void endFrameoSandboxSession$default(MainActivity mainActivity, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = true;
        }
        mainActivity.endFrameoSandboxSession(z);
    }

    public final void endFrameoSandboxSession(boolean disablePackage) {
        FrameoSandboxOverlay frameoSandboxOverlay = this.frameoSandboxOverlay;
        if (frameoSandboxOverlay != null) {
            frameoSandboxOverlay.exit();
            this.frameoSandboxOverlay = null;
        } else if (disablePackage) {
            new Thread(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda13
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.endFrameoSandboxSession$lambda$24();
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void endFrameoSandboxSession$lambda$24() {
        try {
            Runtime.getRuntime().exec(new String[]{"su", "-c", "am force-stop net.frameo.frame"}).waitFor();
        } catch (Exception unused) {
        }
        try {
            Runtime.getRuntime().exec(new String[]{"su", "-c", "pm disable net.frameo.frame"}).waitFor();
        } catch (Exception unused2) {
        }
    }

    public final boolean isFrameoSandboxActive() {
        FrameoSandboxOverlay frameoSandboxOverlay = this.frameoSandboxOverlay;
        return frameoSandboxOverlay != null && frameoSandboxOverlay.getSessionActive();
    }

    private final void initPhotoFrame() {
        Integer intOrNull;
        MainActivity mainActivity = this;
        setPhotosAuthService(new GooglePhotosAuthService(mainActivity));
        this.photosService = new GooglePhotosService(mainActivity, getPhotosAuthService());
        GooglePhotosSync googlePhotosSync = new GooglePhotosSync(mainActivity, getPhotosService(), getPhotosAuthService());
        googlePhotosSync.start();
        this.googleSync = googlePhotosSync;
        getPhotosService().startWatchingUploadDir();
        View viewFindViewById = findViewById(R.id.photo_slideshow);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
        this.slideshowView = (PhotoSlideshowView) viewFindViewById;
        View viewFindViewById2 = findViewById(R.id.clock_overlay);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
        this.clockOverlay = (LinearLayout) viewFindViewById2;
        View viewFindViewById3 = findViewById(R.id.overlay_time);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
        this.overlayTime = (TextView) viewFindViewById3;
        View viewFindViewById4 = findViewById(R.id.overlay_date);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById4, "findViewById(...)");
        this.overlayDate = (TextView) viewFindViewById4;
        View viewFindViewById5 = findViewById(R.id.overlay_weather);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById5, "findViewById(...)");
        this.overlayWeather = (TextView) viewFindViewById5;
        View viewFindViewById6 = findViewById(R.id.overlay_weather_condition);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById6, "findViewById(...)");
        this.overlayWeatherCondition = (TextView) viewFindViewById6;
        View viewFindViewById7 = findViewById(R.id.overlay_weather_icon);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById7, "findViewById(...)");
        this.overlayWeatherIcon = (ImageView) viewFindViewById7;
        View viewFindViewById8 = findViewById(R.id.overlay_day);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById8, "findViewById(...)");
        this.overlayDay = (TextView) viewFindViewById8;
        View viewFindViewById9 = findViewById(R.id.overlay_location);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById9, "findViewById(...)");
        this.overlayLocation = (TextView) viewFindViewById9;
        View viewFindViewById10 = findViewById(R.id.overlay_today_row);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById10, "findViewById(...)");
        this.overlayTodayRow = viewFindViewById10;
        View viewFindViewById11 = findViewById(R.id.overlay_today_label);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById11, "findViewById(...)");
        this.overlayTodayLabel = (TextView) viewFindViewById11;
        View viewFindViewById12 = findViewById(R.id.overlay_today_icon);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById12, "findViewById(...)");
        this.overlayTodayIcon = (ImageView) viewFindViewById12;
        View viewFindViewById13 = findViewById(R.id.overlay_today_cond);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById13, "findViewById(...)");
        this.overlayTodayCond = (TextView) viewFindViewById13;
        View viewFindViewById14 = findViewById(R.id.overlay_today_temps);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById14, "findViewById(...)");
        this.overlayTodayTemps = (TextView) viewFindViewById14;
        View viewFindViewById15 = findViewById(R.id.overlay_tomorrow_row);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById15, "findViewById(...)");
        this.overlayTomorrowRow = viewFindViewById15;
        View viewFindViewById16 = findViewById(R.id.overlay_tomorrow_label);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById16, "findViewById(...)");
        this.overlayTomorrowLabel = (TextView) viewFindViewById16;
        View viewFindViewById17 = findViewById(R.id.overlay_tomorrow_icon);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById17, "findViewById(...)");
        this.overlayTomorrowIcon = (ImageView) viewFindViewById17;
        View viewFindViewById18 = findViewById(R.id.overlay_tomorrow_cond);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById18, "findViewById(...)");
        this.overlayTomorrowCond = (TextView) viewFindViewById18;
        View viewFindViewById19 = findViewById(R.id.overlay_tomorrow_temps);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById19, "findViewById(...)");
        this.overlayTomorrowTemps = (TextView) viewFindViewById19;
        View viewFindViewById20 = findViewById(R.id.overlay_moon);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById20, "findViewById(...)");
        this.overlayMoon = viewFindViewById20;
        View viewFindViewById21 = findViewById(R.id.overlay_moon_icon);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById21, "findViewById(...)");
        this.overlayMoonIcon = (ImageView) viewFindViewById21;
        View viewFindViewById22 = findViewById(R.id.overlay_moon_label);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById22, "findViewById(...)");
        this.overlayMoonLabel = (TextView) viewFindViewById22;
        View viewFindViewById23 = findViewById(R.id.overlay_humidity);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById23, "findViewById(...)");
        this.overlayHumidity = (TextView) viewFindViewById23;
        View viewFindViewById24 = findViewById(R.id.overlay_wind);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById24, "findViewById(...)");
        this.overlayWind = (TextView) viewFindViewById24;
        View viewFindViewById25 = findViewById(R.id.overlay_stats_row1);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById25, "findViewById(...)");
        this.overlayStatsRow1 = viewFindViewById25;
        View viewFindViewById26 = findViewById(R.id.overlay_stats_row2);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById26, "findViewById(...)");
        this.overlayStatsRow2 = viewFindViewById26;
        View viewFindViewById27 = findViewById(R.id.overlay_feels);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById27, "findViewById(...)");
        this.overlayFeels = (TextView) viewFindViewById27;
        View viewFindViewById28 = findViewById(R.id.overlay_uv);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById28, "findViewById(...)");
        this.overlayUv = (TextView) viewFindViewById28;
        View viewFindViewById29 = findViewById(R.id.overlay_gust);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById29, "findViewById(...)");
        this.overlayGust = (TextView) viewFindViewById29;
        View viewFindViewById30 = findViewById(R.id.overlay_solar_arc);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById30, "findViewById(...)");
        this.overlaySolarArc = (SolarArcView) viewFindViewById30;
        View viewFindViewById31 = findViewById(R.id.overlay_sparkline);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById31, "findViewById(...)");
        this.overlaySparkline = (SparklineView) viewFindViewById31;
        View viewFindViewById32 = findViewById(R.id.overlay_aqi);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById32, "findViewById(...)");
        this.overlayAqi = (TextView) viewFindViewById32;
        View viewFindViewById33 = findViewById(R.id.overlay_alert_badge);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById33, "findViewById(...)");
        this.overlayAlertBadge = (TextView) viewFindViewById33;
        View viewFindViewById34 = findViewById(R.id.overlay_precip_alert);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById34, "findViewById(...)");
        this.overlayPrecipAlert = (TextView) viewFindViewById34;
        SharedPreferences sharedPreferences = getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        String string = sharedPreferences.getString("photo_duration", "15");
        int iIntValue = (string == null || (intOrNull = StringsKt.toIntOrNull(string)) == null) ? 15 : intOrNull.intValue();
        PhotoSlideshowView photoSlideshowView = this.slideshowView;
        if (photoSlideshowView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("slideshowView");
            photoSlideshowView = null;
        }
        photoSlideshowView.setPhotoDurationMs(((long) iIntValue) * 1000);
        String string2 = sharedPreferences.getString("clock_position", "Top-Right");
        updateClockPosition(string2 != null ? string2 : "Top-Right");
        applyOverlayOpacity();
    }

    private final void initUploadReceiptUi() {
        View viewFindViewById = findViewById(R.id.upload_receipt_modal);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
        this.uploadReceiptModal = viewFindViewById;
        View viewFindViewById2 = findViewById(R.id.upload_receipt_title);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
        this.uploadReceiptTitle = (TextView) viewFindViewById2;
        View viewFindViewById3 = findViewById(R.id.upload_receipt_body);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
        this.uploadReceiptBody = (TextView) viewFindViewById3;
        View viewFindViewById4 = findViewById(R.id.upload_receipt_storage);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById4, "findViewById(...)");
        this.uploadReceiptStorage = (TextView) viewFindViewById4;
        View viewFindViewById5 = findViewById(R.id.upload_receipt_progress);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById5, "findViewById(...)");
        this.uploadReceiptProgress = (ProgressBar) viewFindViewById5;
        View viewFindViewById6 = findViewById(R.id.upload_receipt_indicator);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById6, "findViewById(...)");
        this.uploadReceiptIndicator = viewFindViewById6;
        View viewFindViewById7 = findViewById(R.id.upload_receipt_indicator_text);
        Intrinsics.checkNotNullExpressionValue(viewFindViewById7, "findViewById(...)");
        this.uploadReceiptIndicatorText = (TextView) viewFindViewById7;
        View viewFindViewById8 = findViewById(R.id.upload_receipt_dismiss);
        if (viewFindViewById8 != null) {
            viewFindViewById8.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda17
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.initUploadReceiptUi$lambda$26(this.f$0, view);
                }
            });
        }
        View viewFindViewById9 = findViewById(R.id.upload_receipt_manage);
        if (viewFindViewById9 != null) {
            viewFindViewById9.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda18
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    MainActivity.initUploadReceiptUi$lambda$27(this.f$0, view);
                }
            });
        }
        View view = this.uploadReceiptIndicator;
        if (view == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptIndicator");
            view = null;
        }
        view.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda19
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                MainActivity.initUploadReceiptUi$lambda$28(this.f$0, view2);
            }
        });
        View viewFindViewById10 = findViewById(R.id.upload_receipt_indicator_dismiss);
        if (viewFindViewById10 != null) {
            viewFindViewById10.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda20
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    MainActivity.initUploadReceiptUi$lambda$29(this.f$0, view2);
                }
            });
        }
        View view2 = this.uploadReceiptModal;
        if (view2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
            view2 = null;
        }
        view2.setVisibility(8);
        View view3 = this.uploadReceiptIndicator;
        if (view3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptIndicator");
            view3 = null;
        }
        view3.setVisibility(8);
        refreshUploadReceiptUi$default(this, false, 1, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initUploadReceiptUi$lambda$26(MainActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        UploadReceiptStore.INSTANCE.dismiss(this$0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initUploadReceiptUi$lambda$27(MainActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.showNativeSettings();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initUploadReceiptUi$lambda$28(MainActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        UploadReceiptStore.reopenModal$default(UploadReceiptStore.INSTANCE, this$0, 0L, 2, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void initUploadReceiptUi$lambda$29(MainActivity this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        UploadReceiptStore.INSTANCE.dismiss(this$0);
    }

    public final void showTransferProgress(int received, int total, long bytes, String sourceLabel) {
        StringBuilder sb;
        Intrinsics.checkNotNullParameter(sourceLabel, "sourceLabel");
        this.batchTransferActive = true;
        ProgressBar progressBar = null;
        this.uploadReceiptHandler.removeCallbacksAndMessages(null);
        View view = this.uploadReceiptModal;
        if (view == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
            view = null;
        }
        view.animate().cancel();
        View view2 = this.uploadReceiptModal;
        if (view2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
            view2 = null;
        }
        view2.setAlpha(1.0f);
        View view3 = this.uploadReceiptModal;
        if (view3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
            view3 = null;
        }
        view3.setVisibility(0);
        View view4 = this.uploadReceiptIndicator;
        if (view4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptIndicator");
            view4 = null;
        }
        view4.setVisibility(8);
        String str = total == 1 ? "photo" : "photos";
        TextView textView = this.uploadReceiptTitle;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptTitle");
            textView = null;
        }
        textView.setText("Receiving " + str + " from " + sourceLabel);
        TextView textView2 = this.uploadReceiptBody;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptBody");
            textView2 = null;
        }
        if (total > 0) {
            sb = new StringBuilder();
            sb.append(received);
            sb.append(" of ");
            sb.append(total);
        } else {
            sb = new StringBuilder();
            sb.append(received);
            sb.append(" received");
        }
        textView2.setText(sb.toString());
        TextView textView3 = this.uploadReceiptStorage;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptStorage");
            textView3 = null;
        }
        textView3.setText(UploadReceiptStore.INSTANCE.formatBytes(bytes) + " received");
        ProgressBar progressBar2 = this.uploadReceiptProgress;
        if (progressBar2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptProgress");
        } else {
            progressBar = progressBar2;
        }
        progressBar.setProgress(total > 0 ? RangesKt.coerceIn((received * 100) / total, 0, 100) : 0);
    }

    public final void hideTransferProgress() {
        if (this.batchTransferActive) {
            this.batchTransferActive = false;
            View view = this.uploadReceiptModal;
            View view2 = null;
            if (view == null) {
                Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                view = null;
            }
            view.animate().cancel();
            View view3 = this.uploadReceiptModal;
            if (view3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                view3 = null;
            }
            view3.setVisibility(8);
            View view4 = this.uploadReceiptModal;
            if (view4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
            } else {
                view2 = view4;
            }
            view2.setAlpha(1.0f);
            refreshUploadReceiptUi(true);
        }
    }

    static /* synthetic */ void refreshUploadReceiptUi$default(MainActivity mainActivity, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = false;
        }
        mainActivity.refreshUploadReceiptUi(z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:50:0x011d  */
    /* JADX WARN: Code duplicated, block: B:89:0x01d1  */
    /* JADX WARN: Code duplicated, block: B:91:0x01d5  */
    /* JADX WARN: Code duplicated, block: B:94:0x01e4  */
    public final void refreshUploadReceiptUi(boolean animateModal) {
        String str;
        boolean z;
        View view;
        View view2;
        if (this.batchTransferActive) {
            return;
        }
        UploadReceiptStore.Receipt activeReceipt = UploadReceiptStore.INSTANCE.getActiveReceipt(this);
        View view3 = null;
        if (activeReceipt == null) {
            this.uploadReceiptHandler.removeCallbacksAndMessages(null);
            View view4 = this.uploadReceiptModal;
            if (view4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                view4 = null;
            }
            view4.setVisibility(8);
            View view5 = this.uploadReceiptIndicator;
            if (view5 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptIndicator");
            } else {
                view3 = view5;
            }
            view3.setVisibility(8);
            return;
        }
        String str2 = activeReceipt.getItemCount() == 1 ? "photo" : "photos";
        TextView textView = this.uploadReceiptTitle;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptTitle");
            textView = null;
        }
        textView.setText("New " + str2 + " from " + activeReceipt.getSourceLabel());
        TextView textView2 = this.uploadReceiptBody;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptBody");
            textView2 = null;
        }
        textView2.setText(UploadReceiptStore.INSTANCE.detailLine(activeReceipt) + '\n' + UploadReceiptStore.INSTANCE.summaryLine(activeReceipt));
        TextView textView3 = this.uploadReceiptStorage;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptStorage");
            textView3 = null;
        }
        textView3.setText(UploadReceiptStore.INSTANCE.capacityLine(activeReceipt));
        if (activeReceipt.getTotalStorageBytes() > 0) {
            int iCoerceIn = RangesKt.coerceIn((int) ((activeReceipt.getPhotoLibraryBytes() * 100) / activeReceipt.getTotalStorageBytes()), 0, 100);
            ProgressBar progressBar = this.uploadReceiptProgress;
            if (progressBar == null) {
                Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptProgress");
                progressBar = null;
            }
            progressBar.setProgress(iCoerceIn);
        }
        TextView textView4 = this.uploadReceiptIndicatorText;
        if (textView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptIndicatorText");
            textView4 = null;
        }
        if (activeReceipt.getItemCount() == 1) {
            str = "new photo";
        } else {
            str = activeReceipt.getItemCount() + " new photos";
        }
        textView4.setText(str);
        boolean zIsModalActive$default = UploadReceiptStore.Receipt.isModalActive$default(activeReceipt, 0L, 1, null);
        if (!zIsModalActive$default) {
            PhotoSlideshowView photoSlideshowView = this.slideshowView;
            if (photoSlideshowView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("slideshowView");
                photoSlideshowView = null;
            }
            z = photoSlideshowView.getVisibility() == 0;
        }
        this.uploadReceiptHandler.removeCallbacksAndMessages(null);
        if (!zIsModalActive$default) {
            View view6 = this.uploadReceiptModal;
            if (view6 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                view6 = null;
            }
            if (view6.getVisibility() != 0) {
                view = this.uploadReceiptModal;
                if (view == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                    view = null;
                }
                view.animate().cancel();
                view2 = this.uploadReceiptModal;
                if (view2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                    view2 = null;
                }
                view2.setVisibility(8);
            } else {
                View view7 = this.uploadReceiptModal;
                if (view7 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                    view7 = null;
                }
                if (view7.getAlpha() > 0.0f) {
                    View view8 = this.uploadReceiptModal;
                    if (view8 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                        view8 = null;
                    }
                    view8.animate().cancel();
                    View view9 = this.uploadReceiptModal;
                    if (view9 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                        view9 = null;
                    }
                    view9.animate().alpha(0.0f).setDuration(320L).withEndAction(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda2
                        @Override // java.lang.Runnable
                        public final void run() {
                            MainActivity.refreshUploadReceiptUi$lambda$32(this.f$0);
                        }
                    }).start();
                } else {
                    view = this.uploadReceiptModal;
                    if (view == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                        view = null;
                    }
                    view.animate().cancel();
                    view2 = this.uploadReceiptModal;
                    if (view2 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                        view2 = null;
                    }
                    view2.setVisibility(8);
                }
            }
        } else if (animateModal) {
            View view10 = this.uploadReceiptModal;
            if (view10 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                view10 = null;
            }
            if (view10.getVisibility() != 0) {
                View view11 = this.uploadReceiptModal;
                if (view11 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                    view11 = null;
                }
                view11.animate().cancel();
                View view12 = this.uploadReceiptModal;
                if (view12 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                    view12 = null;
                }
                view12.setAlpha(0.0f);
                View view13 = this.uploadReceiptModal;
                if (view13 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                    view13 = null;
                }
                view13.setVisibility(0);
                View view14 = this.uploadReceiptModal;
                if (view14 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
                    view14 = null;
                }
                view14.animate().alpha(1.0f).setDuration(220L).withEndAction(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda1
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.refreshUploadReceiptUi$lambda$31(this.f$0);
                    }
                }).start();
            }
        }
        View view15 = this.uploadReceiptIndicator;
        if (view15 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptIndicator");
        } else {
            view3 = view15;
        }
        view3.setVisibility(z ? 0 : 8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void refreshUploadReceiptUi$lambda$31(final MainActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        View view = this$0.uploadReceiptModal;
        if (view == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
            view = null;
        }
        view.animate().alpha(0.0f).setDuration(120000L).withEndAction(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.refreshUploadReceiptUi$lambda$31$lambda$30(this.f$0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void refreshUploadReceiptUi$lambda$31$lambda$30(MainActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        View view = this$0.uploadReceiptModal;
        View view2 = null;
        if (view == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
            view = null;
        }
        view.setVisibility(8);
        View view3 = this$0.uploadReceiptModal;
        if (view3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
        } else {
            view2 = view3;
        }
        view2.setAlpha(1.0f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void refreshUploadReceiptUi$lambda$32(MainActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        View view = this$0.uploadReceiptModal;
        View view2 = null;
        if (view == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
            view = null;
        }
        view.setVisibility(8);
        View view3 = this$0.uploadReceiptModal;
        if (view3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("uploadReceiptModal");
        } else {
            view2 = view3;
        }
        view2.setAlpha(1.0f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void returnFromSandbox() {
        Intent intent = new Intent(this, (Class<?>) MainActivity.class);
        intent.addFlags(872415232);
        startActivity(intent);
    }

    private final void applyOverlayOpacity() {
        ClockOverlayDrawable clockOverlayDrawable;
        Integer intOrNull;
        String string = getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("clock_opacity", "85");
        int iCoerceIn = (RangesKt.coerceIn((string == null || (intOrNull = StringsKt.toIntOrNull(string)) == null) ? 85 : intOrNull.intValue(), 50, 100) * 255) / 100;
        if (this.clockBgDrawable == null) {
            this.clockBgDrawable = new ClockOverlayDrawable();
            Bitmap bitmapDecodeResource = BitmapFactory.decodeResource(getResources(), R.drawable.icon_sun_retro);
            Bitmap bitmapDecodeResource2 = BitmapFactory.decodeResource(getResources(), R.drawable.icon_moon_retro);
            if (bitmapDecodeResource != null && bitmapDecodeResource2 != null && (clockOverlayDrawable = this.clockBgDrawable) != null) {
                clockOverlayDrawable.setBitmaps(bitmapDecodeResource, bitmapDecodeResource2);
            }
        }
        ClockOverlayDrawable clockOverlayDrawable2 = this.clockBgDrawable;
        if (clockOverlayDrawable2 != null) {
            clockOverlayDrawable2.setOverlayOpacity(iCoerceIn);
        }
        ClockOverlayDrawable clockOverlayDrawable3 = this.clockBgDrawable;
        if (clockOverlayDrawable3 != null) {
            clockOverlayDrawable3.updateDay();
        }
        LinearLayout linearLayout = this.clockOverlay;
        if (linearLayout == null) {
            Intrinsics.throwUninitializedPropertyAccessException("clockOverlay");
            linearLayout = null;
        }
        linearLayout.setBackground(this.clockBgDrawable);
    }

    public final void updateOverlayOpacity(int opacityPct) {
        applyOverlayOpacity();
    }

    public final void restartWebDisplayServer() {
        try {
            WebDisplayServer webDisplayServer = this.webDisplayServer;
            if (webDisplayServer != null) {
                webDisplayServer.stop();
            }
        } catch (Exception unused) {
        }
        try {
            WebDisplayServer webDisplayServer2 = new WebDisplayServer(this, WebDisplayServer.INSTANCE.shouldExposeOnLan(this) ? "0.0.0.0" : "127.0.0.1", 0, new Function0<byte[]>() { // from class: com.weatherstartv.MainActivity.restartWebDisplayServer.1
                {
                    super(0);
                }

                @Override // kotlin.jvm.functions.Function0
                public final byte[] invoke() {
                    return MainActivity.this.captureScreenFrame();
                }
            }, 4, null);
            webDisplayServer2.startSafely();
            this.webDisplayServer = webDisplayServer2;
        } catch (Exception e) {
            Log.e("MainActivity", "Failed to restart web display server: " + e.getMessage());
        }
    }

    private final void createPhotoFrameController() {
        PhotoSlideshowView photoSlideshowView;
        OnThe8sTransitionView onThe8sTransitionView = (OnThe8sTransitionView) findViewById(R.id.transition_view);
        MainActivity mainActivity = this;
        WebView webView$app_release = getWebView$app_release();
        PhotoSlideshowView photoSlideshowView2 = this.slideshowView;
        LinearLayout linearLayout = null;
        if (photoSlideshowView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("slideshowView");
            photoSlideshowView = null;
        } else {
            photoSlideshowView = photoSlideshowView2;
        }
        LinearLayout linearLayout2 = this.clockOverlay;
        if (linearLayout2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("clockOverlay");
        } else {
            linearLayout = linearLayout2;
        }
        PhotoFrameController photoFrameController = new PhotoFrameController(mainActivity, webView$app_release, photoSlideshowView, linearLayout, getPhotosService(), getPhotosAuthService(), getLocationBridge(), onThe8sTransitionView);
        this.photoFrameController = photoFrameController;
        photoFrameController.setOnShowPluginCard(new Function3<PluginManager.PluginInfo, String, Function0<? extends Unit>, Unit>() { // from class: com.weatherstartv.MainActivity.createPhotoFrameController.1
            {
                super(3);
            }

            @Override // kotlin.jvm.functions.Function3
            public /* bridge */ /* synthetic */ Unit invoke(PluginManager.PluginInfo pluginInfo, String str, Function0<? extends Unit> function0) {
                invoke2(pluginInfo, str, (Function0<Unit>) function0);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(PluginManager.PluginInfo plugin, String data, Function0<Unit> onDone) {
                Intrinsics.checkNotNullParameter(plugin, "plugin");
                Intrinsics.checkNotNullParameter(data, "data");
                Intrinsics.checkNotNullParameter(onDone, "onDone");
                MainActivity.this.showPluginCard(plugin, data, onDone);
            }
        });
        HomeAssistantApi homeAssistantApi = this.homeAssistantApi;
        if (homeAssistantApi != null) {
            homeAssistantApi.setPhotoFrameController(this.photoFrameController);
        }
    }

    public final void onLocationChanged(final LocationWatcher.Fix fix, String reason) {
        Intrinsics.checkNotNullParameter(fix, "fix");
        Intrinsics.checkNotNullParameter(reason, "reason");
        Log.i("MainActivity", "Location changed (" + reason + "): " + fix.getLabel() + ' ' + fix.getLat() + ',' + fix.getLon());
        getWebView$app_release().loadUrl(buildInitialUrl());
        WeatherDataCache.INSTANCE.fetchAsync(this, true, new Function0<Unit>() { // from class: com.weatherstartv.MainActivity.onLocationChanged.1
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            {
                super(0);
            }

            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Unit invoke() {
                invoke2();
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2() {
                MainActivity.this.syncTimeZone(true);
                MainActivity.this.cacheWeatherData();
                MainActivity.this.updateLocationDisplay();
                if (!MainActivity.this.getLocationBridge().isNightMode()) {
                    MainActivity.this.getLocationBridge().announceMove(WeatherDataCache.INSTANCE.getCity(), WeatherDataCache.INSTANCE.getState(), fix.getLabel());
                } else {
                    LocationBridge.cacheLocalVoice$default(MainActivity.this.getLocationBridge(), WeatherDataCache.INSTANCE.getCity(), WeatherDataCache.INSTANCE.getState(), null, 4, null);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void syncTimeZone(final boolean reloadOnChange) {
        final String timeZone = WeatherDataCache.INSTANCE.getTimeZone();
        if (StringsKt.isBlank(timeZone) || Intrinsics.areEqual(timeZone, TimeZoneSync.INSTANCE.systemZone())) {
            return;
        }
        new Thread(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda16
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.syncTimeZone$lambda$36(this.f$0, timeZone, reloadOnChange);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void syncTimeZone$lambda$36(final MainActivity this$0, String zone, boolean z) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(zone, "$zone");
        if (TimeZoneSync.INSTANCE.followIfEnabled(this$0, zone) && z) {
            this$0.runOnUiThread(new Runnable() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda12
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.syncTimeZone$lambda$36$lambda$35(this.f$0);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void syncTimeZone$lambda$36$lambda$35(MainActivity this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.getWebView$app_release().loadUrl(this$0.buildInitialUrl());
    }

    public final void cacheWeatherData() {
        WeatherDataCache.fetchAsync$default(WeatherDataCache.INSTANCE, this, false, new Function0<Unit>() { // from class: com.weatherstartv.MainActivity.cacheWeatherData.1
            {
                super(0);
            }

            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Unit invoke() {
                invoke2();
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2() {
                MainActivity.this.syncTimeZone(true);
                if (WeatherDataCache.INSTANCE.getTemp().length() > 0) {
                    MainActivity.this.cachedTemp = WeatherDataCache.INSTANCE.getTemp();
                    MainActivity.this.cachedCond = WeatherDataCache.INSTANCE.getCondition();
                }
                if (WeatherDataCache.INSTANCE.getHumidity().length() > 0) {
                    MainActivity.this.cachedHumidity = WeatherDataCache.INSTANCE.getHumidity();
                }
                if (WeatherDataCache.INSTANCE.getWindSpeed().length() > 0) {
                    MainActivity.this.cachedWind = WeatherDataCache.INSTANCE.getWindSpeed() + ' ' + WeatherDataCache.INSTANCE.getWindDir();
                }
                if (WeatherDataCache.INSTANCE.getTodayHi().length() > 0) {
                    MainActivity.this.cachedT0hi = WeatherDataCache.INSTANCE.getTodayHi();
                }
                if (WeatherDataCache.INSTANCE.getTodayLo().length() > 0) {
                    MainActivity.this.cachedT0lo = WeatherDataCache.INSTANCE.getTodayLo();
                }
                if (WeatherDataCache.INSTANCE.getTodayCond().length() > 0) {
                    MainActivity.this.cachedT0cond = WeatherDataCache.INSTANCE.getTodayCond();
                }
                if (WeatherDataCache.INSTANCE.getTomorrowDay().length() > 0) {
                    MainActivity.this.cachedT1day = WeatherDataCache.INSTANCE.getTomorrowDay();
                    MainActivity.this.cachedT1cond = WeatherDataCache.INSTANCE.getTomorrowCond();
                    MainActivity.this.cachedT1hi = WeatherDataCache.INSTANCE.getTomorrowHi();
                    MainActivity.this.cachedT1lo = WeatherDataCache.INSTANCE.getTomorrowLo();
                }
                MainActivity.this.cachedPrecipLabel = WeatherDataCache.INSTANCE.getNextPrecipLabel();
                MainActivity.this.cachedFeelsLike = WeatherDataCache.INSTANCE.getFeelsLike();
                MainActivity.this.cachedUvIndex = WeatherDataCache.INSTANCE.getUvIndex();
                MainActivity.this.cachedGust = WeatherDataCache.INSTANCE.getWindGust();
                MainActivity.this.applyWeatherToOverlay();
            }
        }, 2, null);
    }

    private final void cacheWeatherFromWebView() {
        getWebView$app_release().evaluateJavascript("(function(){var r={};var t=document.querySelector('.current-weather .temp');var c=document.querySelector('.current-weather .condition');r.temp=t?t.textContent.trim():'';r.cond=c?c.textContent.trim():'';var h=document.querySelector('.current-weather .humidity');r.humidity=h?h.textContent.trim():'';var w=document.querySelector('.current-weather .wind');r.wind=w?w.textContent.trim():'';var sr=document.querySelector('.almanac .rise-1');r.sunrise=sr?sr.textContent.trim():'';var ss=document.querySelector('.almanac .set-1');r.sunset=ss?ss.textContent.trim():'';var days=document.querySelectorAll('.day-container .day');if(days.length>0){var d=days[0];r.t0day=d.querySelector('.date')?d.querySelector('.date').textContent.trim():'';r.t0cond=d.querySelector('.condition')?d.querySelector('.condition').textContent.trim():'';r.t0hi=d.querySelector('.value-hi')?d.querySelector('.value-hi').textContent.trim().replace('°',''):'';r.t0lo=d.querySelector('.value-lo')?d.querySelector('.value-lo').textContent.trim().replace('°',''):'';}if(days.length>1){var d2=days[1];r.t1day=d2.querySelector('.date')?d2.querySelector('.date').textContent.trim():'';r.t1cond=d2.querySelector('.condition')?d2.querySelector('.condition').textContent.trim():'';r.t1hi=d2.querySelector('.value-hi')?d2.querySelector('.value-hi').textContent.trim().replace('°',''):'';r.t1lo=d2.querySelector('.value-lo')?d2.querySelector('.value-lo').textContent.trim().replace('°',''):'';}return JSON.stringify(r);})()", new ValueCallback() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda7
            @Override // android.webkit.ValueCallback
            public final void onReceiveValue(Object obj) {
                MainActivity.cacheWeatherFromWebView$lambda$37(this.f$0, (String) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void cacheWeatherFromWebView$lambda$37(MainActivity this$0, String str) {
        String strReplace$default;
        String strReplace$default2;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (str != null) {
            try {
                String strTrim = StringsKt.trim(str, Typography.quote);
                if (strTrim != null && (strReplace$default = StringsKt.replace$default(strTrim, "\\\"", "\"", false, 4, (Object) null)) != null && (strReplace$default2 = StringsKt.replace$default(strReplace$default, "\\\\", "\\", false, 4, (Object) null)) != null) {
                    JSONObject jSONObject = new JSONObject(strReplace$default2);
                    String strOptString = jSONObject.optString("temp", "");
                    String strOptString2 = jSONObject.optString("cond", "");
                    Intrinsics.checkNotNull(strOptString);
                    if (strOptString.length() > 0) {
                        this$0.cachedTemp = strOptString;
                        Intrinsics.checkNotNull(strOptString2);
                        this$0.cachedCond = strOptString2;
                    }
                    String strOptString3 = jSONObject.optString("t0day", "");
                    Intrinsics.checkNotNull(strOptString3);
                    if (strOptString3.length() > 0) {
                        this$0.cachedT0day = strOptString3;
                        String strOptString4 = jSONObject.optString("t0cond", "");
                        Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
                        this$0.cachedT0cond = strOptString4;
                        String strOptString5 = jSONObject.optString("t0hi", "");
                        Intrinsics.checkNotNullExpressionValue(strOptString5, "optString(...)");
                        this$0.cachedT0hi = strOptString5;
                        String strOptString6 = jSONObject.optString("t0lo", "");
                        Intrinsics.checkNotNullExpressionValue(strOptString6, "optString(...)");
                        this$0.cachedT0lo = strOptString6;
                    }
                    String strOptString7 = jSONObject.optString("t1day", "");
                    Intrinsics.checkNotNull(strOptString7);
                    if (strOptString7.length() > 0) {
                        this$0.cachedT1day = strOptString7;
                        String strOptString8 = jSONObject.optString("t1cond", "");
                        Intrinsics.checkNotNullExpressionValue(strOptString8, "optString(...)");
                        this$0.cachedT1cond = strOptString8;
                        String strOptString9 = jSONObject.optString("t1hi", "");
                        Intrinsics.checkNotNullExpressionValue(strOptString9, "optString(...)");
                        this$0.cachedT1hi = strOptString9;
                        String strOptString10 = jSONObject.optString("t1lo", "");
                        Intrinsics.checkNotNullExpressionValue(strOptString10, "optString(...)");
                        this$0.cachedT1lo = strOptString10;
                    }
                    String strOptString11 = jSONObject.optString("humidity", "");
                    Intrinsics.checkNotNull(strOptString11);
                    if (strOptString11.length() > 0) {
                        this$0.cachedHumidity = strOptString11;
                    }
                    String strOptString12 = jSONObject.optString("wind", "");
                    Intrinsics.checkNotNull(strOptString12);
                    if (strOptString12.length() > 0) {
                        this$0.cachedWind = strOptString12;
                    }
                    String strOptString13 = jSONObject.optString("sunrise", "");
                    Intrinsics.checkNotNull(strOptString13);
                    if (strOptString13.length() > 0) {
                        this$0.cachedSunrise = strOptString13;
                    }
                    String strOptString14 = jSONObject.optString("sunset", "");
                    Intrinsics.checkNotNull(strOptString14);
                    if (strOptString14.length() > 0) {
                        this$0.cachedSunset = strOptString14;
                    }
                    this$0.applyWeatherToOverlay();
                }
            } catch (Exception unused) {
            }
        }
    }

    private final int[][] getDayThemes() {
        return (int[][]) this.dayThemes.getValue();
    }

    private final int getThemeColor(Calendar cal, int phaseOffsetHours) {
        int i = cal.get(7) - 1;
        int i2 = cal.get(11);
        int i3 = cal.get(12);
        int i4 = cal.get(13);
        int[] iArr = getDayThemes()[RangesKt.coerceIn(i, 0, 6)];
        int i5 = (i2 + phaseOffsetHours) % 24;
        int i6 = iArr[i5];
        int i7 = iArr[(i5 + 1) % 24];
        float f = ((i3 * 60) + i4) / 3600.0f;
        int i8 = (i6 >> 16) & 255;
        int i9 = (i6 >> 8) & 255;
        int i10 = i6 & 255;
        return Color.rgb(RangesKt.coerceIn((int) (i8 + ((((i7 >> 16) & 255) - i8) * f)), 0, 255), RangesKt.coerceIn((int) (i9 + ((((i7 >> 8) & 255) - i9) * f)), 0, 255), RangesKt.coerceIn((int) (i10 + (((i7 & 255) - i10) * f)), 0, 255));
    }

    private final int applyShimmer(int color, long timeMs) {
        float fSin = ((float) (Math.sin((timeMs / 500.0d) * 3.141592653589793d) * 0.03d)) + 1.0f;
        return Color.rgb(RangesKt.coerceIn((int) (((color >> 16) & 255) * fSin), 0, 255), RangesKt.coerceIn((int) (((color >> 8) & 255) * fSin), 0, 255), RangesKt.coerceIn((int) ((color & 255) * fSin), 0, 255));
    }

    private final int brighten(int color, float factor) {
        return Color.rgb(RangesKt.coerceIn((int) (((color >> 16) & 255) * factor), 0, 255), RangesKt.coerceIn((int) (((color >> 8) & 255) * factor), 0, 255), RangesKt.coerceIn((int) ((color & 255) * factor), 0, 255));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:79:0x01bd  */
    /* JADX WARN: Code duplicated, block: B:87:0x01d8  */
    public final void updateClockOverlay() {
        int iIntValue;
        int iIntValue2;
        Date date = new Date();
        Calendar calendar = Calendar.getInstance();
        long jCurrentTimeMillis = System.currentTimeMillis();
        String string = getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("ambient_mode_enabled", "true");
        if (string == null) {
            string = "true";
        }
        boolean zAreEqual = Intrinsics.areEqual(string, "true");
        boolean zIsNightMode = getLocationBridge().isNightMode();
        if (zAreEqual && zIsNightMode && !this.ambientModeActive) {
            this.ambientModeActive = true;
            try {
                Settings.System.putInt(getContentResolver(), "screen_brightness", 10);
            } catch (Exception unused) {
            }
            PhotoFrameController photoFrameController = this.photoFrameController;
            if (photoFrameController != null && photoFrameController.getRunning()) {
                LinearLayout linearLayout = this.clockOverlay;
                if (linearLayout == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("clockOverlay");
                    linearLayout = null;
                }
                linearLayout.setVisibility(0);
                LinearLayout linearLayout2 = this.clockOverlay;
                if (linearLayout2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("clockOverlay");
                    linearLayout2 = null;
                }
                linearLayout2.setAlpha(0.6f);
            }
        } else if (this.ambientModeActive && !zIsNightMode) {
            this.ambientModeActive = false;
            try {
                Settings.System.putInt(getContentResolver(), "screen_brightness", 128);
            } catch (Exception unused2) {
            }
            LinearLayout linearLayout3 = this.clockOverlay;
            if (linearLayout3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("clockOverlay");
                linearLayout3 = null;
            }
            linearLayout3.setAlpha(1.0f);
        }
        TextView textView = this.overlayTime;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayTime");
            textView = null;
        }
        textView.setText(new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(date));
        Intrinsics.checkNotNull(calendar);
        int themeColor = getThemeColor(calendar, 0);
        int themeColor2 = getThemeColor(calendar, 4);
        int themeColor3 = getThemeColor(calendar, 8);
        int themeColor4 = getThemeColor(calendar, 12);
        int themeColor5 = getThemeColor(calendar, 6);
        int themeColor6 = getThemeColor(calendar, 16);
        TextView textView2 = this.overlayTime;
        if (textView2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayTime");
            textView2 = null;
        }
        textView2.setTextColor(applyShimmer(themeColor, jCurrentTimeMillis));
        ClockOverlayDrawable clockOverlayDrawable = this.clockBgDrawable;
        if (clockOverlayDrawable != null) {
            clockOverlayDrawable.setAccentColor(getThemeColor(calendar, 14));
        }
        ClockOverlayDrawable clockOverlayDrawable2 = this.clockBgDrawable;
        if (clockOverlayDrawable2 != null) {
            clockOverlayDrawable2.updateDay();
        }
        String str = new SimpleDateFormat("EEEE", Locale.getDefault()).format(date);
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        String upperCase = str.toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        TextView textView3 = this.overlayDay;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayDay");
            textView3 = null;
        }
        textView3.setText(upperCase);
        TextView textView4 = this.overlayDay;
        if (textView4 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayDay");
            textView4 = null;
        }
        textView4.setTextColor(brighten(themeColor2, 1.1f));
        TextView textView5 = this.overlayDate;
        if (textView5 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayDate");
            textView5 = null;
        }
        textView5.setText(new SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(date));
        TextView textView6 = this.overlayDate;
        if (textView6 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayDate");
            textView6 = null;
        }
        textView6.setTextColor(themeColor3);
        TextView textView7 = this.overlayLocation;
        if (textView7 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayLocation");
            textView7 = null;
        }
        textView7.setTextColor(brighten(themeColor4, 0.7f));
        TextView textView8 = this.overlayWeatherCondition;
        if (textView8 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayWeatherCondition");
            textView8 = null;
        }
        textView8.setTextColor(themeColor5);
        updateMoonPhase(date);
        TextView textView9 = this.overlayMoonLabel;
        if (textView9 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayMoonLabel");
            textView9 = null;
        }
        textView9.setTextColor(brighten(themeColor6, 0.9f));
        updateLocationDisplay();
        int i = (calendar.get(11) * 60) + calendar.get(12);
        ClockOverlayDrawable clockOverlayDrawable3 = this.clockBgDrawable;
        if (clockOverlayDrawable3 != null) {
            Integer clockMinutes = parseClockMinutes(this.cachedSunrise);
            if (clockMinutes == null) {
                iIntValue = 360;
            } else {
                if (clockMinutes.intValue() <= 0) {
                    clockMinutes = null;
                }
                if (clockMinutes != null) {
                    iIntValue = clockMinutes.intValue();
                } else {
                    iIntValue = 360;
                }
            }
            Integer clockMinutes2 = parseClockMinutes(this.cachedSunset);
            if (clockMinutes2 == null) {
                iIntValue2 = 1080;
            } else {
                Integer num = clockMinutes2.intValue() > 0 ? clockMinutes2 : null;
                if (num != null) {
                    iIntValue2 = num.intValue();
                } else {
                    iIntValue2 = 1080;
                }
            }
            clockOverlayDrawable3.setDayProgress(i, iIntValue, iIntValue2);
        }
        if (WeatherDataCache.INSTANCE.needsRefresh()) {
            cacheWeatherData();
        } else {
            applyWeatherToOverlay();
        }
        if (getWebView$app_release().getVisibility() == 0) {
            if (calendar.get(13) % 30 == 0) {
                checkForActiveAlerts();
            }
            injectPrecipAlertToWebView();
        } else {
            applyWeatherToOverlay();
            updateAlertBadge();
        }
    }

    private final void checkForActiveAlerts() {
        getWebView$app_release().evaluateJavascript("(function(){var alerts=document.querySelectorAll('.hazard-row');return alerts.length>0?'true':'false';})()", new ValueCallback() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda22
            @Override // android.webkit.ValueCallback
            public final void onReceiveValue(Object obj) {
                MainActivity.checkForActiveAlerts$lambda$40(this.f$0, (String) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void checkForActiveAlerts$lambda$40(MainActivity this$0, String str) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        boolean zAreEqual = Intrinsics.areEqual(str != null ? StringsKt.trim(str, Typography.quote) : null, "true");
        if (zAreEqual != this$0.hasActiveAlerts) {
            this$0.hasActiveAlerts = zAreEqual;
            this$0.updateAlertBadge();
        }
    }

    private final void updateAlertBadge() {
        TextView textView = null;
        if (!this.hasActiveAlerts) {
            TextView textView2 = this.overlayAlertBadge;
            if (textView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayAlertBadge");
                textView2 = null;
            }
            textView2.setVisibility(8);
            ObjectAnimator objectAnimator = this.alertPulseAnimator;
            if (objectAnimator != null) {
                objectAnimator.cancel();
            }
            this.alertPulseAnimator = null;
            return;
        }
        TextView textView3 = this.overlayAlertBadge;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayAlertBadge");
            textView3 = null;
        }
        if (textView3.getVisibility() != 0) {
            TextView textView4 = this.overlayAlertBadge;
            if (textView4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayAlertBadge");
            } else {
                textView = textView4;
            }
            textView.setVisibility(0);
            startAlertPulse();
        }
    }

    private final void injectPrecipAlertToWebView() {
        String str;
        if (Intrinsics.areEqual(this.cachedPrecipLabel, this.lastInjectedPrecipLabel)) {
            return;
        }
        String str2 = this.cachedPrecipLabel;
        this.lastInjectedPrecipLabel = str2;
        if (str2.length() > 0) {
            String strReplace$default = StringsKt.replace$default(this.cachedPrecipLabel, "'", "\\'", false, 4, (Object) null);
            if (StringsKt.contains$default((CharSequence) this.cachedPrecipLabel, (CharSequence) "TSTORM", false, 2, (Object) null)) {
                str = "#FFD700";
            } else if (StringsKt.contains$default((CharSequence) this.cachedPrecipLabel, (CharSequence) "SNOW", false, 2, (Object) null)) {
                str = "#E0F0FF";
            } else {
                str = (StringsKt.contains$default((CharSequence) this.cachedPrecipLabel, (CharSequence) "FREEZE", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) this.cachedPrecipLabel, (CharSequence) "SLEET", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) this.cachedPrecipLabel, (CharSequence) "WINTRY", false, 2, (Object) null)) ? "#ADD8E6" : "#76D5FF";
            }
            getWebView$app_release().evaluateJavascript("(function(){try{var el=document.getElementById('ot8-precip');if(!el){el=document.createElement('div');el.id='ot8-precip';el.style.cssText='position:fixed;bottom:20px;left:0;right:0;text-align:center;font-size:20px;font-weight:bold;font-family:sans-serif-condensed,sans-serif;pointer-events:none;z-index:9000;text-shadow:0 0 8px rgba(0,0,0,0.9);letter-spacing:2px;';document.body.appendChild(el);}el.style.color='" + str + "';el.textContent='" + strReplace$default + "';el.style.display='block';}catch(e){}})()", null);
            return;
        }
        getWebView$app_release().evaluateJavascript("(function(){try{var el=document.getElementById('ot8-precip');if(el)el.style.display='none';}catch(e){}})()", null);
    }

    private final void startAlertPulse() {
        ObjectAnimator objectAnimator = this.alertPulseAnimator;
        if (objectAnimator != null) {
            objectAnimator.cancel();
        }
        TextView textView = this.overlayAlertBadge;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayAlertBadge");
            textView = null;
        }
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(textView, "alpha", 1.0f, 0.3f);
        objectAnimatorOfFloat.setDuration(800L);
        objectAnimatorOfFloat.setRepeatMode(2);
        objectAnimatorOfFloat.setRepeatCount(-1);
        objectAnimatorOfFloat.start();
        this.alertPulseAnimator = objectAnimatorOfFloat;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updateLocationDisplay() {
        String str;
        SharedPreferences sharedPreferences = getSharedPreferences(LocationBridge.PREFS, 0);
        float f = sharedPreferences.getFloat(LocationBridge.KEY_LAT, 0.0f);
        float f2 = sharedPreferences.getFloat(LocationBridge.KEY_LON, 0.0f);
        if (f == 0.0f && f2 == 0.0f) {
            return;
        }
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str2 = String.format("%.4f, %.4f", Arrays.copyOf(new Object[]{Float.valueOf(f), Float.valueOf(f2)}, 2));
        Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
        if (WeatherDataCache.INSTANCE.getCity().length() > 0) {
            str = WeatherDataCache.INSTANCE.getCity() + ", " + WeatherDataCache.INSTANCE.getState();
        } else {
            str = "";
        }
        TextView textView = this.overlayLocation;
        TextView textView2 = null;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayLocation");
            textView = null;
        }
        String str3 = str;
        if (str3.length() <= 0) {
            str3 = str2;
        }
        textView.setText(str3);
        TextView textView3 = this.overlayLocation;
        if (textView3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayLocation");
        } else {
            textView2 = textView3;
        }
        textView2.setVisibility(0);
    }

    private final void updateMoonPhase(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(2000, 0, 6, 18, 14, 0);
        calendar.set(14, 0);
        double time = (((((date.getTime() - calendar.getTimeInMillis()) / 8.64E7d) % 29.53058867d) + 29.53058867d) % 29.53058867d) / 29.53058867d;
        String str = "New Moon";
        if (time >= 0.0335d) {
            if (time < 0.215d) {
                str = "Waxing Crescent";
            } else if (time < 0.285d) {
                str = "First Quarter";
            } else if (time < 0.465d) {
                str = "Waxing Gibbous";
            } else if (time < 0.535d) {
                str = "Full Moon";
            } else if (time < 0.715d) {
                str = "Waning Gibbous";
            } else if (time < 0.785d) {
                str = "Last Quarter";
            } else if (time < 0.9665d) {
                str = "Waning Crescent";
            }
        }
        View view = null;
        try {
            InputStream inputStreamOpen = getAssets().open("onthe8s/images/icons/current-conditions/Clear.gif");
            try {
                Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpen);
                CloseableKt.closeFinally(inputStreamOpen, null);
                if (bitmapDecodeStream != null) {
                    ImageView imageView = this.overlayMoonIcon;
                    if (imageView == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("overlayMoonIcon");
                        imageView = null;
                    }
                    imageView.setImageBitmap(bitmapDecodeStream);
                } else {
                    ImageView imageView2 = this.overlayMoonIcon;
                    if (imageView2 == null) {
                        Intrinsics.throwUninitializedPropertyAccessException("overlayMoonIcon");
                        imageView2 = null;
                    }
                    imageView2.setImageDrawable(null);
                }
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(inputStreamOpen, th);
                    throw th2;
                }
            }
        } catch (Exception e) {
            Log.w("MoonPhase", "icon load failed: " + e.getMessage());
            ImageView imageView3 = this.overlayMoonIcon;
            if (imageView3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayMoonIcon");
                imageView3 = null;
            }
            imageView3.setImageDrawable(null);
        }
        TextView textView = this.overlayMoonLabel;
        if (textView == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayMoonLabel");
            textView = null;
        }
        textView.setText(str);
        View view2 = this.overlayMoon;
        if (view2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayMoon");
        } else {
            view = view2;
        }
        view.setVisibility(0);
    }

    private final int tempToColor(int tempF) {
        if (tempF <= 0) {
            return Color.parseColor("#B0C4DE");
        }
        if (tempF <= 10) {
            return Color.parseColor("#87CEEB");
        }
        if (tempF <= 20) {
            return Color.parseColor("#ADD8E6");
        }
        if (tempF <= 32) {
            return Color.parseColor("#B0E0E6");
        }
        if (tempF <= 40) {
            return Color.parseColor("#AFEEEE");
        }
        if (tempF <= 50) {
            return Color.parseColor("#7FDBCA");
        }
        if (tempF <= 55) {
            return Color.parseColor("#90EE90");
        }
        if (tempF <= 60) {
            return Color.parseColor("#98FB98");
        }
        if (tempF <= 65) {
            return Color.parseColor("#C8E68C");
        }
        if (tempF <= 70) {
            return Color.parseColor("#F0E68C");
        }
        if (tempF <= 75) {
            return Color.parseColor("#FFE57F");
        }
        if (tempF <= 80) {
            return Color.parseColor("#FFD54F");
        }
        if (tempF <= 85) {
            return Color.parseColor("#FFBC40");
        }
        if (tempF <= 90) {
            return Color.parseColor("#FFA040");
        }
        if (tempF <= 95) {
            return Color.parseColor("#FF7043");
        }
        if (tempF <= 100) {
            return Color.parseColor("#FF5252");
        }
        if (tempF <= 110) {
            return Color.parseColor("#FF1744");
        }
        return Color.parseColor("#D50000");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void applyWeatherToOverlay() {
        String str;
        String string;
        String str2;
        TextView textView;
        int i;
        TextView textView2;
        Pair pair;
        Calendar calendar = Calendar.getInstance();
        Intrinsics.checkNotNull(calendar);
        int themeColor = getThemeColor(calendar, 16);
        int themeColor2 = getThemeColor(calendar, 10);
        int themeColor3 = getThemeColor(calendar, 20);
        if (this.cachedTemp.length() > 0) {
            TextView textView3 = this.overlayWeather;
            if (textView3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayWeather");
                textView3 = null;
            }
            textView3.setText(this.cachedTemp + Typography.degree);
            Integer intOrNull = StringsKt.toIntOrNull(new Regex("[^\\d-]").replace(this.cachedTemp, ""));
            int iIntValue = intOrNull != null ? intOrNull.intValue() : 70;
            TextView textView4 = this.overlayWeather;
            if (textView4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayWeather");
                textView4 = null;
            }
            textView4.setTextColor(tempToColor(iIntValue));
            TextView textView5 = this.overlayWeather;
            if (textView5 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayWeather");
                textView5 = null;
            }
            textView5.setVisibility(0);
            TextView textView6 = this.overlayWeatherCondition;
            if (textView6 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayWeatherCondition");
                textView6 = null;
            }
            String upperCase = this.cachedCond.toUpperCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
            textView6.setText(upperCase);
            TextView textView7 = this.overlayWeatherCondition;
            if (textView7 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayWeatherCondition");
                textView7 = null;
            }
            textView7.setVisibility(this.cachedCond.length() > 0 ? 0 : 8);
            ImageView imageView = this.overlayWeatherIcon;
            if (imageView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayWeatherIcon");
                imageView = null;
            }
            loadConditionIcon(imageView, this.cachedCond);
        }
        if (this.cachedT0day.length() > 0) {
            View view = this.overlayTodayRow;
            if (view == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTodayRow");
                view = null;
            }
            view.setVisibility(0);
            TextView textView8 = this.overlayTodayLabel;
            if (textView8 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTodayLabel");
                textView8 = null;
            }
            String upperCase2 = this.cachedT0day.toUpperCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(upperCase2, "toUpperCase(...)");
            textView8.setText(StringsKt.take(upperCase2, 3));
            TextView textView9 = this.overlayTodayLabel;
            if (textView9 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTodayLabel");
                textView9 = null;
            }
            textView9.setTextColor(themeColor3);
            TextView textView10 = this.overlayTodayCond;
            if (textView10 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTodayCond");
                textView10 = null;
            }
            String upperCase3 = this.cachedT0cond.toUpperCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(upperCase3, "toUpperCase(...)");
            textView10.setText(upperCase3);
            TextView textView11 = this.overlayTodayCond;
            if (textView11 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTodayCond");
                textView11 = null;
            }
            textView11.setTextColor(themeColor);
            Integer intOrNull2 = StringsKt.toIntOrNull(this.cachedT0hi);
            int iIntValue2 = intOrNull2 != null ? intOrNull2.intValue() : 70;
            Integer intOrNull3 = StringsKt.toIntOrNull(this.cachedT0lo);
            if (intOrNull3 != null) {
                intOrNull3.intValue();
            }
            TextView textView12 = this.overlayTodayTemps;
            if (textView12 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTodayTemps");
                textView12 = null;
            }
            textView12.setText(this.cachedT0hi + "° " + this.cachedT0lo + Typography.degree);
            TextView textView13 = this.overlayTodayTemps;
            if (textView13 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTodayTemps");
                textView13 = null;
            }
            textView13.setTextColor(tempToColor(iIntValue2));
            ImageView imageView2 = this.overlayTodayIcon;
            if (imageView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTodayIcon");
                imageView2 = null;
            }
            loadConditionIcon(imageView2, this.cachedT0cond);
        }
        if (this.cachedT1day.length() > 0) {
            View view2 = this.overlayTomorrowRow;
            if (view2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTomorrowRow");
                view2 = null;
            }
            view2.setVisibility(0);
            TextView textView14 = this.overlayTomorrowLabel;
            if (textView14 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTomorrowLabel");
                textView14 = null;
            }
            String upperCase4 = this.cachedT1day.toUpperCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(upperCase4, "toUpperCase(...)");
            textView14.setText(StringsKt.take(upperCase4, 3));
            TextView textView15 = this.overlayTomorrowLabel;
            if (textView15 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTomorrowLabel");
                textView15 = null;
            }
            textView15.setTextColor(brighten(themeColor3, 0.8f));
            TextView textView16 = this.overlayTomorrowCond;
            if (textView16 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTomorrowCond");
                textView16 = null;
            }
            String upperCase5 = this.cachedT1cond.toUpperCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(upperCase5, "toUpperCase(...)");
            textView16.setText(upperCase5);
            TextView textView17 = this.overlayTomorrowCond;
            if (textView17 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTomorrowCond");
                textView17 = null;
            }
            textView17.setTextColor(brighten(themeColor, 0.8f));
            Integer intOrNull4 = StringsKt.toIntOrNull(this.cachedT1hi);
            int iIntValue3 = intOrNull4 != null ? intOrNull4.intValue() : 70;
            TextView textView18 = this.overlayTomorrowTemps;
            if (textView18 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTomorrowTemps");
                textView18 = null;
            }
            textView18.setText(this.cachedT1hi + "° " + this.cachedT1lo + Typography.degree);
            TextView textView19 = this.overlayTomorrowTemps;
            if (textView19 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTomorrowTemps");
                textView19 = null;
            }
            textView19.setTextColor(brighten(tempToColor(iIntValue3), 0.85f));
            ImageView imageView3 = this.overlayTomorrowIcon;
            if (imageView3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayTomorrowIcon");
                imageView3 = null;
            }
            loadConditionIcon(imageView3, this.cachedT1cond);
        }
        if (this.cachedHumidity.length() > 0 || this.cachedWind.length() > 0) {
            View view3 = this.overlayStatsRow1;
            if (view3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayStatsRow1");
                view3 = null;
            }
            view3.setVisibility(0);
            if (this.cachedHumidity.length() > 0) {
                TextView textView20 = this.overlayHumidity;
                if (textView20 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("overlayHumidity");
                    textView20 = null;
                }
                textView20.setText("HUM " + this.cachedHumidity);
                TextView textView21 = this.overlayHumidity;
                if (textView21 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("overlayHumidity");
                    textView21 = null;
                }
                textView21.setTextColor(themeColor2);
            }
            if (this.cachedWind.length() > 0) {
                TextView textView22 = this.overlayWind;
                if (textView22 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("overlayWind");
                    textView22 = null;
                }
                StringBuilder sb = new StringBuilder("WIND ");
                String upperCase6 = this.cachedWind.toUpperCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(upperCase6, "toUpperCase(...)");
                sb.append(upperCase6);
                textView22.setText(sb.toString());
                TextView textView23 = this.overlayWind;
                if (textView23 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("overlayWind");
                    textView23 = null;
                }
                textView23.setTextColor(themeColor2);
            }
        }
        if (this.cachedSunrise.length() > 0 || this.cachedSunset.length() > 0) {
            SolarArcView solarArcView = this.overlaySolarArc;
            if (solarArcView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlaySolarArc");
                solarArcView = null;
            }
            solarArcView.setVisibility(0);
            SolarArcView solarArcView2 = this.overlaySolarArc;
            if (solarArcView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlaySolarArc");
                solarArcView2 = null;
            }
            solarArcView2.update(this.cachedSunrise, this.cachedSunset);
        }
        Integer intOrNull5 = StringsKt.toIntOrNull(new Regex("[^\\d-]").replace(this.cachedTemp, ""));
        Integer intOrNull6 = StringsKt.toIntOrNull(new Regex("[^\\d-]").replace(this.cachedFeelsLike, ""));
        boolean z = intOrNull6 != null && (intOrNull5 == null || Math.abs(intOrNull6.intValue() - intOrNull5.intValue()) >= 3);
        Double doubleOrNull = StringsKt.toDoubleOrNull(this.cachedUvIndex);
        Integer intOrNull7 = StringsKt.toIntOrNull(new Regex("[^\\d]").replace(this.cachedGust, ""));
        Integer intOrNull8 = StringsKt.toIntOrNull(StringsKt.take(new Regex("[^\\d]").replace(this.cachedWind, ""), 3));
        boolean z2 = intOrNull7 != null && intOrNull7.intValue() >= 15 && (intOrNull8 == null || intOrNull7.intValue() > intOrNull8.intValue() + 5);
        boolean z3 = doubleOrNull != null && doubleOrNull.doubleValue() >= 3.0d;
        if (z || z3 || z2) {
            View view4 = this.overlayStatsRow2;
            if (view4 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayStatsRow2");
                view4 = null;
            }
            view4.setVisibility(0);
            TextView textView24 = this.overlayFeels;
            if (textView24 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayFeels");
                textView24 = null;
            }
            if (z) {
                str = "FEELS " + intOrNull6 + Typography.degree;
            }
            textView24.setText(str);
            TextView textView25 = this.overlayFeels;
            if (textView25 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayFeels");
                textView25 = null;
            }
            textView25.setTextColor(intOrNull6 != null ? tempToColor(intOrNull6.intValue()) : themeColor2);
            TextView textView26 = this.overlayUv;
            if (textView26 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayUv");
                textView26 = null;
            }
            if (z3) {
                StringBuilder sb2 = new StringBuilder("UV ");
                Intrinsics.checkNotNull(doubleOrNull);
                sb2.append((int) doubleOrNull.doubleValue());
                sb2.append(' ');
                sb2.append(uvLabel(doubleOrNull.doubleValue()));
                string = sb2.toString();
            }
            textView26.setText(string);
            TextView textView27 = this.overlayUv;
            if (textView27 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayUv");
                textView27 = null;
            }
            textView27.setTextColor(uvColor(doubleOrNull != null ? doubleOrNull.doubleValue() : 0.0d));
            TextView textView28 = this.overlayGust;
            if (textView28 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayGust");
                textView28 = null;
            }
            if (z2) {
                str2 = "GUST " + intOrNull7 + " MPH";
            }
            textView28.setText(str2);
            TextView textView29 = this.overlayGust;
            if (textView29 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayGust");
                textView29 = null;
            }
            textView29.setTextColor(themeColor2);
        } else {
            View view5 = this.overlayStatsRow2;
            if (view5 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayStatsRow2");
                view5 = null;
            }
            view5.setVisibility(8);
        }
        Unit unit = Unit.INSTANCE;
        List<Integer> hourlyTemps = WeatherDataCache.INSTANCE.getHourlyTemps();
        if (hourlyTemps.size() >= 2) {
            SparklineView sparklineView = this.overlaySparkline;
            if (sparklineView == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlaySparkline");
                sparklineView = null;
            }
            sparklineView.setVisibility(0);
            SparklineView sparklineView2 = this.overlaySparkline;
            if (sparklineView2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlaySparkline");
                sparklineView2 = null;
            }
            sparklineView2.update(hourlyTemps, WeatherDataCache.INSTANCE.getHourlyPrecip(), WeatherDataCache.INSTANCE.getHourlyLabels(), getThemeColor(calendar, 14));
        }
        if (this.cachedAqiValue.length() > 0) {
            Integer intOrNull9 = StringsKt.toIntOrNull(this.cachedAqiValue);
            int iIntValue4 = intOrNull9 != null ? intOrNull9.intValue() : 0;
            if (iIntValue4 <= 50) {
                pair = TuplesKt.to("Good", "#00E400");
            } else if (iIntValue4 <= 100) {
                pair = TuplesKt.to("Moderate", "#FFFF00");
            } else if (iIntValue4 <= 150) {
                pair = TuplesKt.to("USG", "#FF7E00");
            } else if (iIntValue4 <= 200) {
                pair = TuplesKt.to("Unhealthy", "#FF0000");
            } else if (iIntValue4 <= 300) {
                pair = TuplesKt.to("Very Unhealthy", "#8F3F97");
            } else {
                pair = TuplesKt.to("Hazardous", "#7E0023");
            }
            String str3 = (String) pair.component1();
            String str4 = (String) pair.component2();
            if (this.cachedAqiCategory.length() > 0) {
                str3 = this.cachedAqiCategory;
            }
            TextView textView30 = this.overlayAqi;
            if (textView30 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayAqi");
                textView30 = null;
            }
            textView30.setText("AQI " + this.cachedAqiValue + ' ' + str3);
            TextView textView31 = this.overlayAqi;
            if (textView31 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayAqi");
                textView31 = null;
            }
            textView31.setTextColor(Color.parseColor(str4));
            TextView textView32 = this.overlayAqi;
            if (textView32 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayAqi");
                textView32 = null;
            }
            textView32.setVisibility(0);
        }
        if (this.cachedPrecipLabel.length() <= 0) {
            TextView textView33 = this.overlayPrecipAlert;
            if (textView33 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("overlayPrecipAlert");
                i = 8;
                textView = null;
            } else {
                textView = textView33;
                i = 8;
            }
            textView.setVisibility(i);
            return;
        }
        TextView textView34 = this.overlayPrecipAlert;
        if (textView34 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayPrecipAlert");
            textView34 = null;
        }
        textView34.setText(this.cachedPrecipLabel);
        TextView textView35 = this.overlayPrecipAlert;
        if (textView35 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayPrecipAlert");
            textView35 = null;
        }
        textView35.setTextColor(precipLabelColor(this.cachedPrecipLabel));
        TextView textView36 = this.overlayPrecipAlert;
        if (textView36 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("overlayPrecipAlert");
            textView2 = null;
        } else {
            textView2 = textView36;
        }
        textView2.setVisibility(0);
    }

    private final int uvColor(double uv) {
        if (uv < 3.0d) {
            return Color.parseColor("#7CD992");
        }
        if (uv < 6.0d) {
            return Color.parseColor("#FFE066");
        }
        if (uv < 8.0d) {
            return Color.parseColor("#FFA040");
        }
        if (uv < 11.0d) {
            return Color.parseColor("#FF5252");
        }
        return Color.parseColor("#C07CFF");
    }

    private final int precipLabelColor(String label) {
        String str = label;
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "TSTORM", false, 2, (Object) null)) {
            return Color.parseColor("#FFD700");
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "SNOW", false, 2, (Object) null)) {
            return Color.parseColor("#E0F0FF");
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "FREEZE", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "SLEET", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "WINTRY", false, 2, (Object) null)) {
            return Color.parseColor("#ADD8E6");
        }
        return StringsKt.contains$default((CharSequence) str, (CharSequence) "HAIL", false, 2, (Object) null) ? Color.parseColor("#C0C0C0") : Color.parseColor("#76D5FF");
    }

    private final void loadConditionIcon(ImageView imageView, String condition) {
        String strConditionToIconName = conditionToIconName(condition, isSolarNight());
        try {
            InputStream inputStreamOpen = getAssets().open("onthe8s/images/icons/current-conditions/" + strConditionToIconName);
            Intrinsics.checkNotNullExpressionValue(inputStreamOpen, "open(...)");
            imageView.setImageDrawable(Drawable.createFromStream(inputStreamOpen, null));
            inputStreamOpen.close();
        } catch (Exception unused) {
            imageView.setImageDrawable(null);
        }
    }

    private final boolean isSolarNight() {
        Calendar calendar = Calendar.getInstance();
        int i = calendar.get(11);
        int i2 = (i * 60) + calendar.get(12);
        Integer clockMinutes = parseClockMinutes(this.cachedSunrise);
        Integer clockMinutes2 = parseClockMinutes(this.cachedSunset);
        if (clockMinutes == null || clockMinutes2 == null) {
            return i < 6 || i >= 20;
        }
        return i2 < clockMinutes.intValue() || i2 >= clockMinutes2.intValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Integer parseClockMinutes(String clock) {
        Integer intOrNull;
        String str = clock;
        if (StringsKt.isBlank(str)) {
            return null;
        }
        MatchResult matchResultFind$default = Regex.find$default(new Regex("(\\d{1,2}):(\\d{2})\\s*([AP]M)?", RegexOption.IGNORE_CASE), str, 0, 2, null);
        if (matchResultFind$default != null && (intOrNull = StringsKt.toIntOrNull(matchResultFind$default.getGroupValues().get(1))) != null) {
            int iIntValue = intOrNull.intValue();
            Integer intOrNull2 = StringsKt.toIntOrNull(matchResultFind$default.getGroupValues().get(2));
            if (intOrNull2 != null) {
                int iIntValue2 = intOrNull2.intValue();
                String upperCase = matchResultFind$default.getGroupValues().get(3).toUpperCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
                if (Intrinsics.areEqual(upperCase, "PM") && iIntValue < 12) {
                    iIntValue += 12;
                }
                return Integer.valueOf((((Intrinsics.areEqual(upperCase, "AM") && iIntValue == 12) ? 0 : iIntValue) * 60) + iIntValue2);
            }
        }
        return null;
    }

    static /* synthetic */ String conditionToIconName$default(MainActivity mainActivity, String str, boolean z, int i, Object obj) {
        if ((i & 2) != 0) {
            z = false;
        }
        return mainActivity.conditionToIconName(str, z);
    }

    private final String conditionToIconName(String cond, boolean isNight) {
        String lowerCase = cond.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        String string = StringsKt.trim((CharSequence) lowerCase).toString();
        if (!Intrinsics.areEqual(string, "clear") && !Intrinsics.areEqual(string, "fair")) {
            String str = string;
            if (!StringsKt.contains$default((CharSequence) str, (CharSequence) "mainly clear", false, 2, (Object) null)) {
                if (StringsKt.contains$default((CharSequence) str, (CharSequence) "mostly clear", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "mostly sunny", false, 2, (Object) null)) {
                    return isNight ? "Mostly-Clear.gif" : "Sunny.gif";
                }
                if (StringsKt.contains$default((CharSequence) str, (CharSequence) "partly clear", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "partly sunny", false, 2, (Object) null)) {
                    return isNight ? "Partly-Clear.gif" : "Partly-Cloudy.gif";
                }
                if (StringsKt.contains$default((CharSequence) str, (CharSequence) "thunder", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "snow", false, 2, (Object) null)) {
                    return "ThunderSnow.gif";
                }
                if (StringsKt.contains$default((CharSequence) str, (CharSequence) "thunderstorm", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "thunder", false, 2, (Object) null)) {
                    return "Thunder.gif";
                }
                if (StringsKt.contains$default((CharSequence) str, (CharSequence) "scattered thunder", false, 2, (Object) null)) {
                    return "Scattered-Thunderstorms-Day.gif";
                }
                if (StringsKt.contains$default((CharSequence) str, (CharSequence) "heavy snow", false, 2, (Object) null)) {
                    return "Heavy-Snow.gif";
                }
                if (!StringsKt.contains$default((CharSequence) str, (CharSequence) "light snow", false, 2, (Object) null)) {
                    if (StringsKt.contains$default((CharSequence) str, (CharSequence) "blowing snow", false, 2, (Object) null)) {
                        return "Blowing-Snow.gif";
                    }
                    if (StringsKt.contains$default((CharSequence) str, (CharSequence) "snow", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "sleet", false, 2, (Object) null)) {
                        return "Snow-Sleet.gif";
                    }
                    if (StringsKt.contains$default((CharSequence) str, (CharSequence) "snow", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "rain", false, 2, (Object) null)) {
                        return "Rain-Snow.gif";
                    }
                    if (!StringsKt.contains$default((CharSequence) str, (CharSequence) "snow", false, 2, (Object) null)) {
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "freezing", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "sleet", false, 2, (Object) null)) {
                            return "Freezing-Rain-Sleet.gif";
                        }
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "freezing", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "snow", false, 2, (Object) null)) {
                            return "Freezing-Rain-Snow.gif";
                        }
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "freezing rain", false, 2, (Object) null)) {
                            return "Freezing-Rain.gif";
                        }
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "wintry mix", false, 2, (Object) null)) {
                            return "Wintry-Mix.gif";
                        }
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "ice", false, 2, (Object) null)) {
                            return "Ice-Snow.gif";
                        }
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "sleet", false, 2, (Object) null)) {
                            return "Sleet.gif";
                        }
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "rain", false, 2, (Object) null) && StringsKt.contains$default((CharSequence) str, (CharSequence) "sleet", false, 2, (Object) null)) {
                            return "Rain-Sleet.gif";
                        }
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "shower", false, 2, (Object) null)) {
                            return "Shower.gif";
                        }
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "rain", false, 2, (Object) null)) {
                            return "Rain.gif";
                        }
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "fog", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "mist", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "haze", false, 2, (Object) null)) {
                            return "Fog.gif";
                        }
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "smoke", false, 2, (Object) null)) {
                            return "Smoke.gif";
                        }
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "windy", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "wind", false, 2, (Object) null)) {
                            return "Windy.gif";
                        }
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "mostly cloudy", false, 2, (Object) null)) {
                            return "Mostly-Cloudy.gif";
                        }
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "partly cloudy", false, 2, (Object) null)) {
                            return "Partly-Cloudy.gif";
                        }
                        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "cloudy", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "overcast", false, 2, (Object) null)) {
                            return "Cloudy.gif";
                        }
                        return (!StringsKt.contains$default((CharSequence) str, (CharSequence) "sunny", false, 2, (Object) null) && isNight) ? "Clear.gif" : "Sunny.gif";
                    }
                }
                return "Light-Snow.gif";
            }
        }
        return isNight ? "Clear.gif" : "Sunny.gif";
    }

    private final void hideSystemBars() {
        WindowInsetsControllerCompat windowInsetsControllerCompat = this.insetsController;
        if (windowInsetsControllerCompat == null) {
            Intrinsics.throwUninitializedPropertyAccessException("insetsController");
            windowInsetsControllerCompat = null;
        }
        windowInsetsControllerCompat.hide(WindowInsetsCompat.Type.systemBars());
    }

    private final void configureWebView() {
        WebView.setWebContentsDebuggingEnabled(false);
        WebSettings settings = getWebView$app_release().getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMixedContentMode(2);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setCacheMode(-1);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setAllowFileAccess(false);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        getWebView$app_release().setBackgroundColor(ViewCompat.MEASURED_STATE_MASK);
        getWebView$app_release().setLayerType(0, null);
        getWebView$app_release().setOnLongClickListener(new View.OnLongClickListener() { // from class: com.weatherstartv.MainActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnLongClickListener
            public final boolean onLongClick(View view) {
                return MainActivity.configureWebView$lambda$46(view);
            }
        });
        getWebView$app_release().setHapticFeedbackEnabled(false);
    }

    /* JADX WARN: Code duplicated, block: B:36:0x008e  */
    private final String buildInitialUrl() {
        String string;
        String str = "https://appassets.androidplatform.net/assets/" + resolveCoreAssetPath() + "/index.html";
        SharedPreferences sharedPreferences = getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        String string2 = sharedPreferences.getString("music_enabled", "1");
        if (string2 == null) {
            string2 = "1";
        }
        String string3 = sharedPreferences.getString("music_volume", "50");
        Integer intOrNull = StringsKt.toIntOrNull(string3 != null ? string3 : "50");
        double dIntValue = ((double) (intOrNull != null ? intOrNull.intValue() : 50)) / 100.0d;
        String string4 = sharedPreferences.getString("display_speed", "1.25");
        if (string4 != null) {
            switch (string4) {
                case "1.0":
                case "1.5":
                case "0.75":
                case "1.00":
                case "1.25":
                case "1.50":
                    string = sharedPreferences.getString("display_speed", "1.25");
                    break;
                default:
                    string = "1.25";
                    break;
            }
        } else {
            string = "1.25";
        }
        String str2 = string != null ? string : "1.25";
        String str3 = "true";
        String string5 = sharedPreferences.getString("now_playing_modal", "true");
        if (string5 == null) {
            string5 = "true";
        }
        Locale US = Locale.US;
        Intrinsics.checkNotNullExpressionValue(US, "US");
        String lowerCase = string5.toLowerCase(US);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        int iHashCode = lowerCase.hashCode();
        if (iHashCode == 48 ? lowerCase.equals("0") : iHashCode == 3521 ? lowerCase.equals("no") : iHashCode == 109935 ? lowerCase.equals(DebugKt.DEBUG_PROPERTY_VALUE_OFF) : !(iHashCode != 97196323 || !lowerCase.equals("false"))) {
            str3 = "false";
        }
        String string6 = sharedPreferences.getString("background_format", "png");
        if (string6 == null) {
            string6 = "png";
        }
        Locale US2 = Locale.US;
        Intrinsics.checkNotNullExpressionValue(US2, "US");
        String lowerCase2 = string6.toLowerCase(US2);
        Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
        String str4 = Intrinsics.areEqual(lowerCase2, "svg") ? "svg" : "png";
        SharedPreferences sharedPreferences2 = getSharedPreferences(LocationBridge.PREFS, 0);
        String str5 = DebugKt.DEBUG_PROPERTY_VALUE_AUTO;
        String string7 = sharedPreferences2.getString(LocationWatcher.KEY_LOC_MODE, DebugKt.DEBUG_PROPERTY_VALUE_AUTO);
        if (string7 == null) {
            string7 = DebugKt.DEBUG_PROPERTY_VALUE_AUTO;
        }
        if (Intrinsics.areEqual(string7, LocationWatcher.SRC_MANUAL)) {
            str5 = LocationWatcher.SRC_MANUAL;
        }
        String string8 = sharedPreferences2.getString(LocationWatcher.KEY_IPGEO, "1");
        if (string8 == null) {
            string8 = "1";
        }
        String str6 = Intrinsics.areEqual(string8, "0") ? "0" : "1";
        List listMutableListOf = CollectionsKt.mutableListOf("settings-kiosk-checkbox=true", "settings-wide-checkbox=true", "settings-mediaPlaying-boolean=false", "settings-speed-select=" + str2, "settings-backgroundFormat-select=".concat(str4), "settings-nowPlayingModal-checkbox=".concat(str3), "settings-units-select=us", "settings-refreshTime-select=300000", "kiosk_music=" + string2, "kiosk_vol=" + dIntValue, "kiosk_shuffle=1", "kiosk_loc_mode=".concat(str5), "kiosk_ipgeo=".concat(str6), "settings-customFeedEnable-checkbox=true", "settings-customFeed-string=" + Uri.encode("https://news.kagi.com/tech.xml"), "hourly-checkbox=true", "hourly-graph-checkbox=true", "travel-checkbox=true", "spc-outlook-checkbox=true", "regional-forecast-checkbox=true", "almanac-checkbox=true", "webcam-checkbox=true");
        float f = sharedPreferences2.getFloat(LocationBridge.KEY_LAT, Float.NaN);
        float f2 = sharedPreferences2.getFloat(LocationBridge.KEY_LON, Float.NaN);
        if (!Float.isNaN(f) && !Float.isNaN(f2)) {
            listMutableListOf.add("latLon=" + Uri.encode("{\"lat\":" + f + ",\"lon\":" + f2 + '}'));
        }
        return str + '?' + CollectionsKt.joinToString$default(listMutableListOf, "&", null, null, 0, null, null, 62, null);
    }

    private final String resolveCoreAssetPath() {
        try {
            getAssets().open("onthe8s/index.html").close();
            return "onthe8s";
        } catch (Exception e) {
            Log.e("MainActivity", "onthe8s core assets missing, defaulting to onthe8s path", e);
            return "onthe8s";
        }
    }

    private final boolean hasPhotoPermission() {
        return ContextCompat.checkSelfPermission(this, GooglePhotosService.INSTANCE.requiredPhotoPermission()) == 0;
    }

    private final void requestPhotoPermission() {
        ActivityCompat.requestPermissions(this, new String[]{GooglePhotosService.INSTANCE.requiredPhotoPermission()}, 1002);
    }
}
