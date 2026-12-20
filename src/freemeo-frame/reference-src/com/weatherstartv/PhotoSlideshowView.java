package com.weatherstartv;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PointF;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.media.FaceDetector;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.Log;
import android.util.LruCache;
import android.view.Surface;
import android.view.TextureView;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.car.app.navigation.model.Maneuver;
import androidx.core.view.ViewCompat;
import java.util.List;
import java.util.Random;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntProgression;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: PhotoSlideshowView.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000Ë\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\b\u0003\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u000e\n\u0002\u0010\u0007\n\u0002\b\u0004\n\u0002\u0010\t\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0007\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\bY*\u0003\u001d f\u0018\u0000 À\u00012\u00020\u0001:\u0004À\u0001Á\u0001B%\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\b\u0010j\u001a\u00020@H\u0002J\u0018\u0010k\u001a\u00020@2\u0006\u0010l\u001a\u00020\u000e2\u0006\u0010m\u001a\u00020\u0007H\u0002J\u0018\u0010n\u001a\u00020@2\u0006\u0010o\u001a\u00020%2\u0006\u0010l\u001a\u00020\u000eH\u0002J\u0010\u0010p\u001a\u00020@2\u0006\u0010o\u001a\u00020\nH\u0002J\u0010\u0010q\u001a\u00020@2\u0006\u0010o\u001a\u00020%H\u0002J \u0010r\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J(\u0010v\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020T2\u0006\u0010w\u001a\u00020\\H\u0002J \u0010x\u001a\u00020\u00162\u0006\u0010y\u001a\u00020\u00072\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\nH\u0002J\u0018\u0010z\u001a\u00020\u00072\u0006\u0010l\u001a\u00020\u000e2\u0006\u0010{\u001a\u00020\\H\u0002J\u0010\u0010|\u001a\u00020O2\u0006\u0010l\u001a\u00020\u000eH\u0002J \u0010}\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J\u0012\u0010~\u001a\u0004\u0018\u00010\u000e2\u0006\u0010\u007f\u001a\u00020\u000eH\u0002J!\u0010\u0080\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J!\u0010\u0081\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J3\u0010\u0082\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0007\u0010\u0083\u0001\u001a\u00020O2\u0007\u0010\u0084\u0001\u001a\u00020O2\u0006\u0010u\u001a\u00020TH\u0002J!\u0010\u0085\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J!\u0010\u0086\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J!\u0010\u0087\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J!\u0010\u0088\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J!\u0010\u0089\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J\u0011\u0010\u008a\u0001\u001a\u0004\u0018\u00010^2\u0006\u0010l\u001a\u00020\u000eJ\t\u0010\u008b\u0001\u001a\u00020@H\u0002J\t\u0010\u008c\u0001\u001a\u00020@H\u0002J\u0007\u0010\u008d\u0001\u001a\u00020\\J!\u0010\u008e\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J!\u0010\u008f\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J\u0011\u0010\u0090\u0001\u001a\u00020@2\u0006\u0010l\u001a\u00020\u000eH\u0002J,\u0010\u0091\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020T2\t\b\u0002\u0010\u0092\u0001\u001a\u00020\\H\u0002J\t\u0010\u0093\u0001\u001a\u00020\u0007H\u0002J\u001b\u0010\u0094\u0001\u001a\u00020@2\u0007\u0010\u0095\u0001\u001a\u00020;2\t\u0010\u0096\u0001\u001a\u0004\u0018\u00010\u000eJ\u0010\u0010\u0097\u0001\u001a\u00020@2\u0007\u0010\u0095\u0001\u001a\u00020;J!\u0010\u0098\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J\u000f\u0010\u0099\u0001\u001a\u00020@2\u0006\u0010l\u001a\u00020\u000eJ*\u0010\u009a\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0007\u0010\u009b\u0001\u001a\u00020O2\u0006\u0010u\u001a\u00020TH\u0002J\u0011\u0010\u009c\u0001\u001a\u00020@2\u0006\u0010o\u001a\u00020\nH\u0002J!\u0010\u009d\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J!\u0010\u009e\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J*\u0010\u009f\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0007\u0010 \u0001\u001a\u00020O2\u0006\u0010u\u001a\u00020TH\u0002J,\u0010¡\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020T2\t\b\u0002\u0010¢\u0001\u001a\u00020\\H\u0002J\t\u0010£\u0001\u001a\u00020@H\u0002J\u001a\u0010¤\u0001\u001a\u00020@2\u0007\u0010¥\u0001\u001a\u00020\n2\u0006\u0010\u007f\u001a\u00020\u000eH\u0002J\u001c\u0010¦\u0001\u001a\u00020@2\t\u0010§\u0001\u001a\u0004\u0018\u00010\u00182\b\u0010l\u001a\u0004\u0018\u00010\u000eJ\u0012\u0010¨\u0001\u001a\u00020@2\t\u0010§\u0001\u001a\u0004\u0018\u00010\u0018J!\u0010©\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J\u0007\u0010ª\u0001\u001a\u00020@J3\u0010«\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0007\u0010\u0083\u0001\u001a\u00020O2\u0007\u0010\u0084\u0001\u001a\u00020O2\u0006\u0010u\u001a\u00020TH\u0002J3\u0010¬\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0007\u0010\u0083\u0001\u001a\u00020O2\u0007\u0010\u0084\u0001\u001a\u00020O2\u0006\u0010u\u001a\u00020TH\u0002J*\u0010\u00ad\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0007\u0010\u0083\u0001\u001a\u00020O2\u0006\u0010u\u001a\u00020TH\u0002J!\u0010®\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J*\u0010¯\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0007\u0010°\u0001\u001a\u00020O2\u0006\u0010u\u001a\u00020TH\u0002J\u0012\u0010±\u0001\u001a\u00020@2\t\u0010²\u0001\u001a\u0004\u0018\u00010\u000eJ\u0012\u0010³\u0001\u001a\u00020@2\u0007\u0010\u0095\u0001\u001a\u00020;H\u0002J\u0007\u0010´\u0001\u001a\u00020@J\u0007\u0010µ\u0001\u001a\u00020@J)\u0010¶\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020T2\u0006\u0010w\u001a\u00020\\H\u0002J*\u0010·\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020T2\u0007\u0010¸\u0001\u001a\u00020\\H\u0002J!\u0010¹\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J!\u0010º\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J!\u0010»\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J*\u0010¼\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020T2\u0007\u0010½\u0001\u001a\u00020\\H\u0002J!\u0010¾\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002J!\u0010¿\u0001\u001a\u00020\u00162\u0006\u0010s\u001a\u00020\n2\u0006\u0010t\u001a\u00020\n2\u0006\u0010u\u001a\u00020TH\u0002R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u000e0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u001c\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0011\u0010\u0012\"\u0004\b\u0013\u0010\u0014R\u0010\u0010\u0015\u001a\u0004\u0018\u00010\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\"\u0010\u0019\u001a\u0004\u0018\u00010\u00182\b\u0010\u0017\u001a\u0004\u0018\u00010\u0018@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u001bR\u0010\u0010\u001c\u001a\u00020\u001dX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u001eR\u0010\u0010\u001f\u001a\u00020 X\u0082\u0004¢\u0006\u0004\n\u0002\u0010!R\u000e\u0010\"\u001a\u00020#X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020%X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010&\u001a\u00020%X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010'\u001a\u0004\u0018\u00010\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010(\u001a\b\u0012\u0004\u0012\u00020*0)X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010+\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010,\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u0011\u0010-\u001a\u00020.¢\u0006\b\n\u0000\u001a\u0004\b/\u00100R(\u00101\u001a\u0010\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u000203\u0018\u000102X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b4\u00105\"\u0004\b6\u00107R\u0010\u00108\u001a\u0004\u0018\u000109X\u0082\u000e¢\u0006\u0002\n\u0000R*\u0010:\u001a\u0012\u0012\u0004\u0012\u00020\u000e\u0012\u0006\u0012\u0004\u0018\u00010;\u0018\u000102X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b<\u00105\"\u0004\b=\u00107R\"\u0010>\u001a\n\u0012\u0004\u0012\u00020@\u0018\u00010?X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bA\u0010B\"\u0004\bC\u0010DR$\u0010E\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u000e\u0018\u00010?X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bF\u0010B\"\u0004\bG\u0010DR$\u0010H\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u000e\u0018\u00010?X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bI\u0010B\"\u0004\bJ\u0010DR\"\u0010K\u001a\n\u0012\u0004\u0012\u00020@\u0018\u00010?X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bL\u0010B\"\u0004\bM\u0010DR(\u0010N\u001a\u0010\u0012\u0004\u0012\u00020O\u0012\u0004\u0012\u00020@\u0018\u000102X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bP\u00105\"\u0004\bQ\u00107R\u0010\u0010R\u001a\u0004\u0018\u00010;X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010S\u001a\u00020TX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\bU\u0010V\"\u0004\bW\u0010XR\u000e\u0010Y\u001a\u00020ZX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010[\u001a\u00020\\X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010]\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020^0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010_\u001a\u00020\\X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b`\u0010a\"\u0004\bb\u0010cR\u000e\u0010d\u001a\u00020\\X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010e\u001a\u00020fX\u0082\u0004¢\u0006\u0004\n\u0002\u0010gR\u000e\u0010h\u001a\u00020iX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006Â\u0001"}, d2 = {"Lcom/weatherstartv/PhotoSlideshowView;", "Landroid/widget/FrameLayout;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "blurBgA", "Landroid/widget/ImageView;", "blurBgB", "blurCache", "Landroid/util/LruCache;", "Landroid/graphics/Bitmap;", "clockBounds", "Landroid/graphics/RectF;", "getClockBounds", "()Landroid/graphics/RectF;", "setClockBounds", "(Landroid/graphics/RectF;)V", "currentAnimatorSet", "Landroid/animation/AnimatorSet;", "<set-?>", "", "currentPhotoName", "getCurrentPhotoName", "()Ljava/lang/String;", "cycleRunnable", "com/weatherstartv/PhotoSlideshowView$cycleRunnable$1", "Lcom/weatherstartv/PhotoSlideshowView$cycleRunnable$1;", "duckTick", "com/weatherstartv/PhotoSlideshowView$duckTick$1", "Lcom/weatherstartv/PhotoSlideshowView$duckTick$1;", "handler", "Landroid/os/Handler;", "imageViewA", "Lcom/weatherstartv/PhotoView;", "imageViewB", "kenBurnsAnimator", "kenBurnsPresets", "", "Lcom/weatherstartv/PhotoSlideshowView$KBPreset;", "lastKBIndex", "lastTransitionIndex", "locationLabel", "Landroid/widget/TextView;", "getLocationLabel", "()Landroid/widget/TextView;", "mediaKindResolver", "Lkotlin/Function1;", "Lcom/weatherstartv/GooglePhotosService$MediaKind;", "getMediaKindResolver", "()Lkotlin/jvm/functions/Function1;", "setMediaKindResolver", "(Lkotlin/jvm/functions/Function1;)V", "mediaPlayer", "Landroid/media/MediaPlayer;", "mediaUriResolver", "Landroid/net/Uri;", "getMediaUriResolver", "setMediaUriResolver", "onExitRequested", "Lkotlin/Function0;", "", "getOnExitRequested", "()Lkotlin/jvm/functions/Function0;", "setOnExitRequested", "(Lkotlin/jvm/functions/Function0;)V", "onNeedNextPhoto", "getOnNeedNextPhoto", "setOnNeedNextPhoto", "onNeedPrevPhoto", "getOnNeedPrevPhoto", "setOnNeedPrevPhoto", "onPhotoDisplayed", "getOnPhotoDisplayed", "setOnPhotoDisplayed", "onPhotoFillsScreen", "", "getOnPhotoFillsScreen", "setOnPhotoFillsScreen", "pendingVideoUri", "photoDurationMs", "", "getPhotoDurationMs", "()J", "setPhotoDurationMs", "(J)V", "random", "Ljava/util/Random;", "running", "", "saliencyCache", "", "showExifLocation", "getShowExifLocation", "()Z", "setShowExifLocation", "(Z)V", "showingA", "videoSurfaceListener", "com/weatherstartv/PhotoSlideshowView$videoSurfaceListener$1", "Lcom/weatherstartv/PhotoSlideshowView$videoSurfaceListener$1;", "videoView", "Landroid/view/TextureView;", "advancePhoto", "advanceWithBitmap", "bitmap", "transitionIdx", "applyFaceCenter", "view", "applyKenBurns", "bindPhotoInteractions", "bounceDrop", "inc", "out", "dur", "bounceSide", "fromRight", "buildTransition", "idx", "captionContrastColor", "atTop", "computeOverlapFraction", "cornerZoom", "createBlurredBitmap", "src", "crossfade", "curtainOpen", "diagonalSlide", "dx", "dy", "dreamFade", "fadeThroughBlack", "fadeThroughWhite", "flipH", "flipV", "getSaliencyCenter", "goToNextPhoto", "goToPrevPhoto", "isRunning", "jitterSettle", "letterboxReveal", "notifyFillState", "passthroughLeft", "reversed", "pickTransition", "playAnimatedGif", "uri", "fallbackFirstFrame", "playVideo", "polaroidDrop", "precomputeSaliency", "pushSqueeze", "w", "resetTransforms", "revealCircle", "ripple", "rotateFade", "deg", "rotateScale", "ccw", "scheduleNextAdvance", "setBlurBackground", "bgView", "setCaption", "text", "setLocationText", "shrinkGrow", "skipToNext", "slide", "slideAndFade", "slideBounce", "spinAway", "stackSlide", "nudge", "startSlideshow", "firstBitmap", "startVideo", "stopSlideshow", "stopVideo", "swingIn", "tiltSlide", "tiltRight", "tvStatic", "wipeHorizontal", "zoomIn", "zoomInFromCorner", "leftCorner", "zoomOut", "zoomPunch", "Companion", "KBPreset", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PhotoSlideshowView extends FrameLayout {
    private static final long DEFAULT_PHOTO_DURATION = 15000;
    private static final String TAG = "PhotoSlideshow";
    private static final int TRANSITION_COUNT = 54;
    private static final long TRANSITION_DURATION = 900;
    private final ImageView blurBgA;
    private final ImageView blurBgB;
    private final LruCache<Integer, Bitmap> blurCache;
    private RectF clockBounds;
    private AnimatorSet currentAnimatorSet;
    private String currentPhotoName;
    private final PhotoSlideshowView$cycleRunnable$1 cycleRunnable;
    private final PhotoSlideshowView$duckTick$1 duckTick;
    private final Handler handler;
    private final PhotoView imageViewA;
    private final PhotoView imageViewB;
    private AnimatorSet kenBurnsAnimator;
    private final List<KBPreset> kenBurnsPresets;
    private int lastKBIndex;
    private int lastTransitionIndex;
    private final TextView locationLabel;
    private Function1<? super Bitmap, ? extends GooglePhotosService.MediaKind> mediaKindResolver;
    private MediaPlayer mediaPlayer;
    private Function1<? super Bitmap, ? extends Uri> mediaUriResolver;
    private Function0<Unit> onExitRequested;
    private Function0<Bitmap> onNeedNextPhoto;
    private Function0<Bitmap> onNeedPrevPhoto;
    private Function0<Unit> onPhotoDisplayed;
    private Function1<? super Float, Unit> onPhotoFillsScreen;
    private Uri pendingVideoUri;
    private long photoDurationMs;
    private final Random random;
    private boolean running;
    private final LruCache<Integer, float[]> saliencyCache;
    private boolean showExifLocation;
    private boolean showingA;
    private final PhotoSlideshowView$videoSurfaceListener$1 videoSurfaceListener;
    private final TextureView videoView;

    /* JADX INFO: compiled from: PhotoSlideshowView.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[GooglePhotosService.MediaKind.values().length];
            try {
                iArr[GooglePhotosService.MediaKind.VIDEO.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[GooglePhotosService.MediaKind.ANIMATED_GIF.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public PhotoSlideshowView(Context context) {
        this(context, null, 0, 6, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public PhotoSlideshowView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 4, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    private static final int applyFaceCenter$lum(int i) {
        return (((((i >> 16) & 255) * 77) + (((i >> 8) & 255) * 150)) + ((i & 255) * 29)) >> 8;
    }

    private static final int precomputeSaliency$lum$67(int i) {
        return (((((i >> 16) & 255) * 77) + (((i >> 8) & 255) * 150)) + ((i & 255) * 29)) >> 8;
    }

    public final RectF getClockBounds() {
        return this.clockBounds;
    }

    public final String getCurrentPhotoName() {
        return this.currentPhotoName;
    }

    public final TextView getLocationLabel() {
        return this.locationLabel;
    }

    public final Function1<Bitmap, GooglePhotosService.MediaKind> getMediaKindResolver() {
        return this.mediaKindResolver;
    }

    public final Function1<Bitmap, Uri> getMediaUriResolver() {
        return this.mediaUriResolver;
    }

    public final Function0<Unit> getOnExitRequested() {
        return this.onExitRequested;
    }

    public final Function0<Bitmap> getOnNeedNextPhoto() {
        return this.onNeedNextPhoto;
    }

    public final Function0<Bitmap> getOnNeedPrevPhoto() {
        return this.onNeedPrevPhoto;
    }

    public final Function0<Unit> getOnPhotoDisplayed() {
        return this.onPhotoDisplayed;
    }

    public final Function1<Float, Unit> getOnPhotoFillsScreen() {
        return this.onPhotoFillsScreen;
    }

    public final long getPhotoDurationMs() {
        return this.photoDurationMs;
    }

    public final boolean getShowExifLocation() {
        return this.showExifLocation;
    }

    /* JADX INFO: renamed from: isRunning, reason: from getter */
    public final boolean getRunning() {
        return this.running;
    }

    public final void setClockBounds(RectF rectF) {
        this.clockBounds = rectF;
    }

    public final void setMediaKindResolver(Function1<? super Bitmap, ? extends GooglePhotosService.MediaKind> function1) {
        this.mediaKindResolver = function1;
    }

    public final void setMediaUriResolver(Function1<? super Bitmap, ? extends Uri> function1) {
        this.mediaUriResolver = function1;
    }

    public final void setOnExitRequested(Function0<Unit> function0) {
        this.onExitRequested = function0;
    }

    public final void setOnNeedNextPhoto(Function0<Bitmap> function0) {
        this.onNeedNextPhoto = function0;
    }

    public final void setOnNeedPrevPhoto(Function0<Bitmap> function0) {
        this.onNeedPrevPhoto = function0;
    }

    public final void setOnPhotoDisplayed(Function0<Unit> function0) {
        this.onPhotoDisplayed = function0;
    }

    public final void setOnPhotoFillsScreen(Function1<? super Float, Unit> function1) {
        this.onPhotoFillsScreen = function1;
    }

    public final void setPhotoDurationMs(long j) {
        this.photoDurationMs = j;
    }

    public final void setShowExifLocation(boolean z) {
        this.showExifLocation = z;
    }

    public /* synthetic */ PhotoSlideshowView(Context context, AttributeSet attributeSet, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i2 & 2) != 0 ? null : attributeSet, (i2 & 4) != 0 ? 0 : i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    /* JADX WARN: Type inference failed for: r10v12, types: [com.weatherstartv.PhotoSlideshowView$videoSurfaceListener$1] */
    /* JADX WARN: Type inference failed for: r1v23, types: [com.weatherstartv.PhotoSlideshowView$cycleRunnable$1] */
    /* JADX WARN: Type inference failed for: r1v24, types: [com.weatherstartv.PhotoSlideshowView$duckTick$1] */
    public PhotoSlideshowView(final Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        Intrinsics.checkNotNullParameter(context, "context");
        this.kenBurnsPresets = CollectionsKt.listOf((Object[]) new KBPreset[]{new KBPreset(1.0f, 1.08f, -0.02f, 0.0f, 0.02f, 0.0f), new KBPreset(1.08f, 1.0f, 0.02f, 0.0f, -0.02f, 0.0f), new KBPreset(1.0f, 1.06f, 0.0f, 0.0f, 0.0f, 0.0f), new KBPreset(1.06f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f), new KBPreset(1.05f, 1.05f, -0.03f, 0.0f, 0.03f, 0.0f), new KBPreset(1.05f, 1.05f, 0.03f, 0.0f, -0.03f, 0.0f), new KBPreset(1.05f, 1.05f, 0.0f, -0.02f, 0.0f, 0.02f), new KBPreset(1.05f, 1.05f, 0.0f, 0.02f, 0.0f, -0.02f), new KBPreset(1.0f, 1.07f, -0.02f, -0.01f, 0.02f, 0.01f), new KBPreset(1.07f, 1.0f, 0.02f, 0.01f, -0.02f, -0.01f), new KBPreset(1.0f, 1.06f, 0.02f, -0.01f, -0.02f, 0.01f), new KBPreset(1.06f, 1.0f, -0.02f, 0.01f, 0.02f, -0.01f), new KBPreset(1.02f, 1.08f, 0.0f, 0.0f, 0.0f, 0.0f), new KBPreset(1.0f, 1.05f, 0.0f, 0.01f, 0.0f, -0.01f), new KBPreset(1.0f, 1.08f, -0.01f, -0.005f, 0.01f, 0.005f)});
        ?? r10 = new TextureView.SurfaceTextureListener() { // from class: com.weatherstartv.PhotoSlideshowView$videoSurfaceListener$1
            @Override // android.view.TextureView.SurfaceTextureListener
            public boolean onSurfaceTextureDestroyed(SurfaceTexture s) {
                Intrinsics.checkNotNullParameter(s, "s");
                return true;
            }

            @Override // android.view.TextureView.SurfaceTextureListener
            public void onSurfaceTextureSizeChanged(SurfaceTexture s, int w, int h) {
                Intrinsics.checkNotNullParameter(s, "s");
            }

            @Override // android.view.TextureView.SurfaceTextureListener
            public void onSurfaceTextureUpdated(SurfaceTexture s) {
                Intrinsics.checkNotNullParameter(s, "s");
            }

            @Override // android.view.TextureView.SurfaceTextureListener
            public void onSurfaceTextureAvailable(SurfaceTexture s, int w, int h) {
                Intrinsics.checkNotNullParameter(s, "s");
                Uri uri = this.this$0.pendingVideoUri;
                if (uri != null) {
                    this.this$0.startVideo(uri);
                }
            }
        };
        this.videoSurfaceListener = r10;
        this.showingA = true;
        this.random = new Random();
        this.handler = new Handler(Looper.getMainLooper());
        this.lastKBIndex = -1;
        this.lastTransitionIndex = -1;
        this.photoDurationMs = DEFAULT_PHOTO_DURATION;
        this.showExifLocation = true;
        this.saliencyCache = new LruCache<>(50);
        this.blurCache = new LruCache<>(8);
        setBackgroundColor(ViewCompat.MEASURED_STATE_MASK);
        ImageView imageView = new ImageView(context);
        imageView.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setAlpha(1.0f);
        this.blurBgA = imageView;
        ImageView imageView2 = new ImageView(context);
        imageView2.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        imageView2.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView2.setAlpha(0.0f);
        this.blurBgB = imageView2;
        PhotoView photoView = new PhotoView(context, null, 0, 6, null);
        photoView.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        photoView.setAlpha(1.0f);
        bindPhotoInteractions(photoView);
        this.imageViewA = photoView;
        PhotoView photoView2 = new PhotoView(context, null, 0, 6, null);
        photoView2.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        photoView2.setAlpha(0.0f);
        bindPhotoInteractions(photoView2);
        this.imageViewB = photoView2;
        TextView textView = new TextView(context);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 81;
        layoutParams.bottomMargin = 24;
        textView.setLayoutParams(layoutParams);
        textView.setTextColor(-1);
        textView.setTextSize(14.0f);
        textView.setShadowLayer(4.0f, 0.0f, 2.0f, ViewCompat.MEASURED_STATE_MASK);
        textView.setPadding(16, 6, 16, 6);
        textView.setBackgroundColor(1711276032);
        textView.setVisibility(8);
        this.locationLabel = textView;
        TextureView textureView = new TextureView(context);
        textureView.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        textureView.setVisibility(8);
        textureView.setSurfaceTextureListener((TextureView.SurfaceTextureListener) r10);
        this.videoView = textureView;
        addView(imageView);
        addView(imageView2);
        addView(photoView);
        addView(photoView2);
        addView(textureView);
        addView(textView);
        this.cycleRunnable = new Runnable() { // from class: com.weatherstartv.PhotoSlideshowView$cycleRunnable$1
            @Override // java.lang.Runnable
            public void run() {
                if (this.this$0.running) {
                    this.this$0.advancePhoto();
                }
            }
        };
        this.duckTick = new Runnable() { // from class: com.weatherstartv.PhotoSlideshowView$duckTick$1
            @Override // java.lang.Runnable
            public void run() {
                Function1<Float, Unit> onPhotoFillsScreen;
                if (this.this$0.running) {
                    Drawable drawable = (this.this$0.showingA ? this.this$0.imageViewA : this.this$0.imageViewB).getDrawable();
                    Bitmap bitmap = null;
                    if (drawable != null) {
                        BitmapDrawable bitmapDrawable = drawable instanceof BitmapDrawable ? (BitmapDrawable) drawable : null;
                        if (bitmapDrawable != null) {
                            bitmap = bitmapDrawable.getBitmap();
                        }
                    }
                    if (bitmap != null) {
                        String string = context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("clock_ducking_enabled", "true");
                        if (string == null) {
                            string = "true";
                        }
                        if (Intrinsics.areEqual(string, "true") && (onPhotoFillsScreen = this.this$0.getOnPhotoFillsScreen()) != null) {
                            onPhotoFillsScreen.invoke(Float.valueOf(this.this$0.computeOverlapFraction(bitmap)));
                        }
                    }
                    this.this$0.handler.postDelayed(this, 100L);
                }
            }
        };
    }

    /* JADX INFO: compiled from: PhotoSlideshowView.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0015\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0082\b\u0018\u00002\u00020\u0001B5\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\u0006\u0010\b\u001a\u00020\u0003¢\u0006\u0002\u0010\tJ\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0016\u001a\u00020\u0003HÆ\u0003JE\u0010\u0017\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u00032\b\b\u0002\u0010\b\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0018\u001a\u00020\u00192\b\u0010\u001a\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001b\u001a\u00020\u001cHÖ\u0001J\t\u0010\u001d\u001a\u00020\u001eHÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u000bR\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000bR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000bR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000b¨\u0006\u001f"}, d2 = {"Lcom/weatherstartv/PhotoSlideshowView$KBPreset;", "", "startScale", "", "endScale", "startTxFrac", "startTyFrac", "endTxFrac", "endTyFrac", "(FFFFFF)V", "getEndScale", "()F", "getEndTxFrac", "getEndTyFrac", "getStartScale", "getStartTxFrac", "getStartTyFrac", "component1", "component2", "component3", "component4", "component5", "component6", "copy", "equals", "", "other", "hashCode", "", "toString", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final /* data */ class KBPreset {
        private final float endScale;
        private final float endTxFrac;
        private final float endTyFrac;
        private final float startScale;
        private final float startTxFrac;
        private final float startTyFrac;

        public static /* synthetic */ KBPreset copy$default(KBPreset kBPreset, float f, float f2, float f3, float f4, float f5, float f6, int i, Object obj) {
            if ((i & 1) != 0) {
                f = kBPreset.startScale;
            }
            if ((i & 2) != 0) {
                f2 = kBPreset.endScale;
            }
            float f7 = f2;
            if ((i & 4) != 0) {
                f3 = kBPreset.startTxFrac;
            }
            float f8 = f3;
            if ((i & 8) != 0) {
                f4 = kBPreset.startTyFrac;
            }
            float f9 = f4;
            if ((i & 16) != 0) {
                f5 = kBPreset.endTxFrac;
            }
            float f10 = f5;
            if ((i & 32) != 0) {
                f6 = kBPreset.endTyFrac;
            }
            return kBPreset.copy(f, f7, f8, f9, f10, f6);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final float getStartScale() {
            return this.startScale;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final float getEndScale() {
            return this.endScale;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final float getStartTxFrac() {
            return this.startTxFrac;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final float getStartTyFrac() {
            return this.startTyFrac;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final float getEndTxFrac() {
            return this.endTxFrac;
        }

        /* JADX INFO: renamed from: component6, reason: from getter */
        public final float getEndTyFrac() {
            return this.endTyFrac;
        }

        public final KBPreset copy(float startScale, float endScale, float startTxFrac, float startTyFrac, float endTxFrac, float endTyFrac) {
            return new KBPreset(startScale, endScale, startTxFrac, startTyFrac, endTxFrac, endTyFrac);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof KBPreset)) {
                return false;
            }
            KBPreset kBPreset = (KBPreset) other;
            return Float.compare(this.startScale, kBPreset.startScale) == 0 && Float.compare(this.endScale, kBPreset.endScale) == 0 && Float.compare(this.startTxFrac, kBPreset.startTxFrac) == 0 && Float.compare(this.startTyFrac, kBPreset.startTyFrac) == 0 && Float.compare(this.endTxFrac, kBPreset.endTxFrac) == 0 && Float.compare(this.endTyFrac, kBPreset.endTyFrac) == 0;
        }

        public final float getEndScale() {
            return this.endScale;
        }

        public final float getEndTxFrac() {
            return this.endTxFrac;
        }

        public final float getEndTyFrac() {
            return this.endTyFrac;
        }

        public final float getStartScale() {
            return this.startScale;
        }

        public final float getStartTxFrac() {
            return this.startTxFrac;
        }

        public final float getStartTyFrac() {
            return this.startTyFrac;
        }

        public int hashCode() {
            return (((((((((Float.floatToIntBits(this.startScale) * 31) + Float.floatToIntBits(this.endScale)) * 31) + Float.floatToIntBits(this.startTxFrac)) * 31) + Float.floatToIntBits(this.startTyFrac)) * 31) + Float.floatToIntBits(this.endTxFrac)) * 31) + Float.floatToIntBits(this.endTyFrac);
        }

        public String toString() {
            return "KBPreset(startScale=" + this.startScale + ", endScale=" + this.endScale + ", startTxFrac=" + this.startTxFrac + ", startTyFrac=" + this.startTyFrac + ", endTxFrac=" + this.endTxFrac + ", endTyFrac=" + this.endTyFrac + ')';
        }

        public KBPreset(float f, float f2, float f3, float f4, float f5, float f6) {
            this.startScale = f;
            this.endScale = f2;
            this.startTxFrac = f3;
            this.startTyFrac = f4;
            this.endTxFrac = f5;
            this.endTyFrac = f6;
        }
    }

    public final void playVideo(Uri uri) {
        Intrinsics.checkNotNullParameter(uri, "uri");
        this.pendingVideoUri = uri;
        this.videoView.setVisibility(0);
        this.videoView.bringToFront();
        if (this.videoView.isAvailable()) {
            startVideo(uri);
        }
    }

    public final void stopVideo() {
        try {
            MediaPlayer mediaPlayer = this.mediaPlayer;
            if (mediaPlayer != null) {
                mediaPlayer.stop();
            }
            MediaPlayer mediaPlayer2 = this.mediaPlayer;
            if (mediaPlayer2 != null) {
                mediaPlayer2.release();
            }
        } catch (Exception unused) {
        }
        this.mediaPlayer = null;
        this.pendingVideoUri = null;
        this.videoView.setVisibility(8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void startVideo(Uri uri) {
        stopVideo();
        try {
            SurfaceTexture surfaceTexture = this.videoView.getSurfaceTexture();
            if (surfaceTexture == null) {
                return;
            }
            Surface surface = new Surface(surfaceTexture);
            MediaPlayer mediaPlayer = new MediaPlayer();
            mediaPlayer.setSurface(surface);
            if (Intrinsics.areEqual(uri.getScheme(), "file")) {
                String path = uri.getPath();
                Intrinsics.checkNotNull(path);
                mediaPlayer.setDataSource(path);
            } else {
                mediaPlayer.setDataSource(getContext(), uri);
            }
            mediaPlayer.setVolume(0.0f, 0.0f);
            mediaPlayer.setLooping(true);
            mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { // from class: com.weatherstartv.PhotoSlideshowView$$ExternalSyntheticLambda0
                @Override // android.media.MediaPlayer.OnPreparedListener
                public final void onPrepared(MediaPlayer mediaPlayer2) {
                    PhotoSlideshowView.startVideo$lambda$6(mediaPlayer2);
                }
            });
            mediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: com.weatherstartv.PhotoSlideshowView$$ExternalSyntheticLambda1
                @Override // android.media.MediaPlayer.OnErrorListener
                public final boolean onError(MediaPlayer mediaPlayer2, int i, int i2) {
                    return PhotoSlideshowView.startVideo$lambda$7(mediaPlayer2, i, i2);
                }
            });
            mediaPlayer.prepareAsync();
            this.mediaPlayer = mediaPlayer;
        } catch (Exception e) {
            Log.w(TAG, "Video start failed: " + e.getMessage());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startVideo$lambda$6(MediaPlayer mediaPlayer) {
        mediaPlayer.setVolume(0.0f, 0.0f);
        mediaPlayer.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean startVideo$lambda$7(MediaPlayer mediaPlayer, int i, int i2) {
        Log.w(TAG, "Video error what=" + i + " extra=" + i2);
        return true;
    }

    public final void playAnimatedGif(Uri uri, Bitmap fallbackFirstFrame) {
        Intrinsics.checkNotNullParameter(uri, "uri");
        if (this.videoView.getVisibility() == 0) {
            stopVideo();
        }
        PhotoView photoView = this.showingA ? this.imageViewB : this.imageViewA;
        Context context = getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        photoView.setAnimatedGif(uri, context, fallbackFirstFrame);
    }

    private final void bindPhotoInteractions(PhotoView view) {
        view.setOnPhotoTap(new Function2<Float, Float, Unit>() { // from class: com.weatherstartv.PhotoSlideshowView.bindPhotoInteractions.1
            {
                super(2);
            }

            @Override // kotlin.jvm.functions.Function2
            public /* bridge */ /* synthetic */ Unit invoke(Float f, Float f2) {
                invoke(f.floatValue(), f2.floatValue());
                return Unit.INSTANCE;
            }

            public final void invoke(float f, float f2) {
                if (PhotoSlideshowView.this.running) {
                    if (f < 0.25f) {
                        PhotoSlideshowView.this.goToPrevPhoto();
                    } else if (f > 0.75f) {
                        PhotoSlideshowView.this.goToNextPhoto();
                    }
                }
            }
        });
        view.setOnPhotoLongPress(new Function0<Unit>() { // from class: com.weatherstartv.PhotoSlideshowView.bindPhotoInteractions.2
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
                Function0<Unit> onExitRequested;
                if (!PhotoSlideshowView.this.running || (onExitRequested = PhotoSlideshowView.this.getOnExitRequested()) == null) {
                    return;
                }
                onExitRequested.invoke();
            }
        });
        view.setOnHorizontalFling(new Function1<Float, Unit>() { // from class: com.weatherstartv.PhotoSlideshowView.bindPhotoInteractions.3
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Float f) {
                invoke(f.floatValue());
                return Unit.INSTANCE;
            }

            public final void invoke(float f) {
                if (PhotoSlideshowView.this.running) {
                    if (f < 0.0f) {
                        PhotoSlideshowView.this.goToNextPhoto();
                    } else {
                        PhotoSlideshowView.this.goToPrevPhoto();
                    }
                }
            }
        });
    }

    private final Bitmap createBlurredBitmap(Bitmap src) {
        int iIdentityHashCode = System.identityHashCode(src);
        Bitmap bitmap = this.blurCache.get(Integer.valueOf(iIdentityHashCode));
        if (bitmap != null) {
            return bitmap;
        }
        try {
            Bitmap bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(src, 8, RangesKt.coerceAtLeast((int) ((8 * src.getHeight()) / src.getWidth()), 1), true);
            Intrinsics.checkNotNullExpressionValue(bitmapCreateScaledBitmap, "createScaledBitmap(...)");
            Bitmap bitmapCreateScaledBitmap2 = Bitmap.createScaledBitmap(bitmapCreateScaledBitmap, 64, RangesKt.coerceAtLeast((int) ((64 * src.getHeight()) / src.getWidth()), 1), true);
            Intrinsics.checkNotNullExpressionValue(bitmapCreateScaledBitmap2, "createScaledBitmap(...)");
            bitmapCreateScaledBitmap.recycle();
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(bitmapCreateScaledBitmap2.getWidth(), bitmapCreateScaledBitmap2.getHeight(), Bitmap.Config.ARGB_8888);
            Intrinsics.checkNotNullExpressionValue(bitmapCreateBitmap, "createBitmap(...)");
            Canvas canvas = new Canvas(bitmapCreateBitmap);
            canvas.drawBitmap(bitmapCreateScaledBitmap2, 0.0f, 0.0f, (Paint) null);
            canvas.drawColor(1140850688);
            bitmapCreateScaledBitmap2.recycle();
            this.blurCache.put(Integer.valueOf(iIdentityHashCode), bitmapCreateBitmap);
            return bitmapCreateBitmap;
        } catch (Exception e) {
            Log.w(TAG, "Blur failed: " + e.getMessage());
            return null;
        }
    }

    public final void startSlideshow(Bitmap firstBitmap) {
        if (firstBitmap == null) {
            return;
        }
        this.running = true;
        this.showingA = true;
        resetTransforms(this.imageViewA);
        resetTransforms(this.imageViewB);
        this.imageViewA.setAlpha(1.0f);
        this.imageViewB.setAlpha(0.0f);
        this.blurBgA.setAlpha(1.0f);
        this.blurBgB.setAlpha(0.0f);
        applyFaceCenter(this.imageViewA, firstBitmap);
        this.imageViewA.setImageBitmap(firstBitmap);
        setBlurBackground(this.blurBgA, firstBitmap);
        applyKenBurns(this.imageViewA);
        this.locationLabel.setVisibility(8);
        notifyFillState(firstBitmap);
        Function0<Unit> function0 = this.onPhotoDisplayed;
        if (function0 != null) {
            function0.invoke();
        }
        this.handler.removeCallbacks(this.cycleRunnable);
        this.handler.postDelayed(this.cycleRunnable, this.photoDurationMs);
        this.handler.removeCallbacks(this.duckTick);
        this.handler.postDelayed(this.duckTick, 100L);
    }

    public final void stopSlideshow() {
        this.running = false;
        this.handler.removeCallbacks(this.cycleRunnable);
        this.handler.removeCallbacks(this.duckTick);
        AnimatorSet animatorSet = this.currentAnimatorSet;
        if (animatorSet != null) {
            animatorSet.cancel();
        }
        this.currentAnimatorSet = null;
        AnimatorSet animatorSet2 = this.kenBurnsAnimator;
        if (animatorSet2 != null) {
            animatorSet2.cancel();
        }
        this.kenBurnsAnimator = null;
    }

    public final void setLocationText(String text) {
        setCaption(text, null);
    }

    public final void setCaption(String text, Bitmap bitmap) {
        String str;
        Float orNull;
        if (!this.showExifLocation || (str = text) == null || StringsKt.isBlank(str)) {
            this.locationLabel.setVisibility(8);
            return;
        }
        float[] fArr = bitmap != null ? this.saliencyCache.get(Integer.valueOf(System.identityHashCode(bitmap))) : null;
        boolean z = ((fArr == null || (orNull = ArraysKt.getOrNull(fArr, 1)) == null) ? 0.5f : orNull.floatValue()) > 0.6f;
        ViewGroup.LayoutParams layoutParams = this.locationLabel.getLayoutParams();
        Intrinsics.checkNotNull(layoutParams, "null cannot be cast to non-null type android.widget.FrameLayout.LayoutParams");
        FrameLayout.LayoutParams layoutParams2 = (FrameLayout.LayoutParams) layoutParams;
        if (z) {
            layoutParams2.gravity = 49;
            layoutParams2.topMargin = 24;
            layoutParams2.bottomMargin = 0;
        } else {
            layoutParams2.gravity = 81;
            layoutParams2.topMargin = 0;
            layoutParams2.bottomMargin = 24;
        }
        this.locationLabel.setLayoutParams(layoutParams2);
        this.locationLabel.setTextColor((bitmap == null || bitmap.isRecycled()) ? -1 : captionContrastColor(bitmap, z));
        this.locationLabel.setText(str);
        this.locationLabel.setVisibility(0);
    }

    private final int captionContrastColor(Bitmap bitmap, boolean atTop) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        if (width <= 0 || height <= 0) {
            return -1;
        }
        int i = 0;
        int iCoerceAtLeast = RangesKt.coerceAtLeast((int) (height * 0.08f), 1) / 2;
        if (!atTop) {
            iCoerceAtLeast = RangesKt.coerceAtLeast((height - iCoerceAtLeast) - 1, 0);
        }
        IntProgression intProgressionStep = RangesKt.step(RangesKt.until(0, width), Math.max(1, width / 24));
        int first = intProgressionStep.getFirst();
        int last = intProgressionStep.getLast();
        int step = intProgressionStep.getStep();
        long jRed = 0;
        if ((step > 0 && first <= last) || (step < 0 && last <= first)) {
            while (true) {
                int pixel = bitmap.getPixel(RangesKt.coerceAtMost(first, width - 1), RangesKt.coerceAtMost(iCoerceAtLeast, height - 1));
                int i2 = iCoerceAtLeast;
                jRed += (long) ((((double) Color.red(pixel)) * 0.299d) + (((double) Color.green(pixel)) * 0.587d) + (((double) Color.blue(pixel)) * 0.114d));
                i++;
                if (first == last) {
                    break;
                }
                first += step;
                iCoerceAtLeast = i2;
            }
        }
        if ((i > 0 ? jRed / ((long) i) : 128L) > 140) {
            return ViewCompat.MEASURED_STATE_MASK;
        }
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void scheduleNextAdvance() {
        this.handler.removeCallbacks(this.cycleRunnable);
        this.handler.postDelayed(this.cycleRunnable, this.photoDurationMs);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void goToNextPhoto() {
        this.handler.removeCallbacks(this.cycleRunnable);
        Function0<Bitmap> function0 = this.onNeedNextPhoto;
        Bitmap bitmapInvoke = function0 != null ? function0.invoke() : null;
        if (bitmapInvoke != null) {
            advanceWithBitmap(bitmapInvoke, pickTransition());
        } else {
            scheduleNextAdvance();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void goToPrevPhoto() {
        Bitmap bitmapInvoke;
        this.handler.removeCallbacks(this.cycleRunnable);
        Function0<Bitmap> function0 = this.onNeedPrevPhoto;
        if (function0 == null || (bitmapInvoke = function0.invoke()) == null) {
            Function0<Bitmap> function1 = this.onNeedNextPhoto;
            bitmapInvoke = function1 != null ? function1.invoke() : null;
        }
        if (bitmapInvoke != null) {
            advanceWithBitmap(bitmapInvoke, 1);
        } else {
            scheduleNextAdvance();
        }
    }

    private final int pickTransition() {
        int iNextInt = this.random.nextInt(TRANSITION_COUNT);
        while (iNextInt == this.lastTransitionIndex) {
            iNextInt = this.random.nextInt(TRANSITION_COUNT);
        }
        this.lastTransitionIndex = iNextInt;
        return iNextInt;
    }

    public final void skipToNext() {
        if (this.running) {
            this.handler.removeCallbacks(this.cycleRunnable);
            advancePhoto();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void advancePhoto() {
        if (this.running) {
            Function0<Bitmap> function0 = this.onNeedNextPhoto;
            Bitmap bitmapInvoke = function0 != null ? function0.invoke() : null;
            if (bitmapInvoke != null) {
                advanceWithBitmap(bitmapInvoke, pickTransition());
                return;
            }
            Log.w(TAG, "No bitmap available for advance — retrying in 2s");
            this.handler.removeCallbacks(this.cycleRunnable);
            this.handler.postDelayed(this.cycleRunnable, 2000L);
        }
    }

    /* JADX WARN: Failed to analyze thrown exceptions
    java.util.ConcurrentModificationException
    	at java.base/java.util.ArrayList$Itr.checkForComodification(ArrayList.java:1013)
    	at java.base/java.util.ArrayList$Itr.next(ArrayList.java:967)
    	at jadx.core.dex.visitors.MethodThrowsVisitor.processInstructions(MethodThrowsVisitor.java:130)
    	at jadx.core.dex.visitors.MethodThrowsVisitor.visit(MethodThrowsVisitor.java:68)
    	at jadx.core.dex.visitors.MethodThrowsVisitor.checkInsn(MethodThrowsVisitor.java:178)
    	at jadx.core.dex.visitors.MethodThrowsVisitor.processInstructions(MethodThrowsVisitor.java:131)
    	at jadx.core.dex.visitors.MethodThrowsVisitor.visit(MethodThrowsVisitor.java:68)
    	at jadx.core.dex.visitors.MethodThrowsVisitor.checkInsn(MethodThrowsVisitor.java:178)
    	at jadx.core.dex.visitors.MethodThrowsVisitor.processInstructions(MethodThrowsVisitor.java:131)
    	at jadx.core.dex.visitors.MethodThrowsVisitor.visit(MethodThrowsVisitor.java:68)
    	at jadx.core.dex.visitors.MethodThrowsVisitor.checkInsn(MethodThrowsVisitor.java:178)
    	at jadx.core.dex.visitors.MethodThrowsVisitor.processInstructions(MethodThrowsVisitor.java:131)
    	at jadx.core.dex.visitors.MethodThrowsVisitor.visit(MethodThrowsVisitor.java:68)
     */
    private final void advanceWithBitmap(Bitmap bitmap, int transitionIdx) {
        GooglePhotosService.MediaKind mediaKindInvoke;
        boolean z = this.showingA;
        PhotoView photoView = z ? this.imageViewB : this.imageViewA;
        final PhotoView photoView2 = z ? this.imageViewA : this.imageViewB;
        ImageView imageView = z ? this.blurBgB : this.blurBgA;
        ImageView imageView2 = z ? this.blurBgA : this.blurBgB;
        Function1<? super Bitmap, ? extends GooglePhotosService.MediaKind> function1 = this.mediaKindResolver;
        if (function1 == null || (mediaKindInvoke = function1.invoke(bitmap)) == null) {
            mediaKindInvoke = GooglePhotosService.MediaKind.STATIC;
        }
        Function1<? super Bitmap, ? extends Uri> function2 = this.mediaUriResolver;
        Uri uriInvoke = function2 != null ? function2.invoke(bitmap) : null;
        photoView.clearAnimatedGif();
        int i = WhenMappings.$EnumSwitchMapping$0[mediaKindInvoke.ordinal()];
        if (i != 1) {
            if (i == 2) {
                stopVideo();
                if (uriInvoke != null) {
                    Context context = getContext();
                    Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
                    photoView.setAnimatedGif(uriInvoke, context, bitmap);
                } else {
                    photoView.setImageBitmap(bitmap);
                }
            } else {
                stopVideo();
                photoView.setImageBitmap(bitmap);
            }
        } else if (uriInvoke != null) {
            playVideo(uriInvoke);
        }
        applyFaceCenter(photoView, bitmap);
        setBlurBackground(imageView, bitmap);
        PhotoView photoView3 = photoView;
        resetTransforms(photoView3);
        AnimatorSet animatorSet = this.currentAnimatorSet;
        if (animatorSet != null) {
            animatorSet.cancel();
        }
        AnimatorSet animatorSet2 = this.kenBurnsAnimator;
        if (animatorSet2 != null) {
            animatorSet2.cancel();
        }
        applyKenBurns(photoView3);
        notifyFillState(bitmap);
        Function0<Unit> function0 = this.onPhotoDisplayed;
        if (function0 != null) {
            function0.invoke();
        }
        AnimatorSet animatorSetBuildTransition = buildTransition(transitionIdx, photoView3, photoView2);
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(imageView, "alpha", 0.0f, 1.0f);
        ObjectAnimator objectAnimatorOfFloat2 = ObjectAnimator.ofFloat(imageView2, "alpha", 1.0f, 0.0f);
        AnimatorSet animatorSet3 = new AnimatorSet();
        animatorSet3.playTogether(objectAnimatorOfFloat, objectAnimatorOfFloat2);
        animatorSet3.setDuration(TRANSITION_DURATION);
        animatorSet3.start();
        animatorSetBuildTransition.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView.advanceWithBitmap.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animation) {
                Intrinsics.checkNotNullParameter(animation, "animation");
                PhotoSlideshowView photoSlideshowView = PhotoSlideshowView.this;
                photoSlideshowView.showingA = !photoSlideshowView.showingA;
                PhotoSlideshowView.this.resetTransforms(photoView2);
                PhotoSlideshowView.this.scheduleNextAdvance();
            }
        });
        animatorSetBuildTransition.start();
        this.currentAnimatorSet = animatorSetBuildTransition;
    }

    private final void setBlurBackground(ImageView bgView, Bitmap src) {
        Bitmap bitmapCreateBlurredBitmap = createBlurredBitmap(src);
        if (bitmapCreateBlurredBitmap != null) {
            bgView.setImageBitmap(bitmapCreateBlurredBitmap);
            bgView.setScaleX(1.3f);
            bgView.setScaleY(1.3f);
        } else {
            bgView.setImageBitmap(src);
            bgView.setScaleX(1.5f);
            bgView.setScaleY(1.5f);
        }
    }

    private final AnimatorSet buildTransition(int idx, ImageView inc, ImageView out) {
        float width = getWidth();
        float height = getHeight();
        switch (idx) {
            case 0:
                return crossfade(inc, out, TRANSITION_DURATION);
            case 1:
                return slide(inc, out, width, 0.0f, TRANSITION_DURATION);
            case 2:
                return slide(inc, out, -width, 0.0f, TRANSITION_DURATION);
            case 3:
                return slide(inc, out, 0.0f, -height, TRANSITION_DURATION);
            case 4:
                return slide(inc, out, 0.0f, height, TRANSITION_DURATION);
            case 5:
                return zoomIn(inc, out, TRANSITION_DURATION);
            case 6:
                return zoomOut(inc, out, TRANSITION_DURATION);
            case 7:
                return rotateFade(inc, out, 90.0f, TRANSITION_DURATION);
            case 8:
                return rotateFade(inc, out, -90.0f, TRANSITION_DURATION);
            case 9:
                return flipH(inc, out, TRANSITION_DURATION);
            case 10:
                return shrinkGrow(inc, out, TRANSITION_DURATION);
            case 11:
                return slideBounce(inc, out, -width, TRANSITION_DURATION);
            case 12:
                return slideBounce(inc, out, width, TRANSITION_DURATION);
            case 13:
                return diagonalSlide(inc, out, width, height, TRANSITION_DURATION);
            case 14:
                return diagonalSlide(inc, out, -width, -height, TRANSITION_DURATION);
            case 15:
                return crossfade(inc, out, TRANSITION_DURATION / ((long) 2));
            case 16:
                return crossfade(inc, out, ((long) 2) * TRANSITION_DURATION);
            case 17:
                return cornerZoom(inc, out, TRANSITION_DURATION);
            case 18:
                return pushSqueeze(inc, out, width, TRANSITION_DURATION);
            case 19:
                return fadeThroughBlack(inc, out, TRANSITION_DURATION);
            case 20:
                return fadeThroughWhite(inc, out, TRANSITION_DURATION);
            case 21:
                return polaroidDrop(inc, out, TRANSITION_DURATION);
            case 22:
                return wipeHorizontal(inc, out, TRANSITION_DURATION);
            case 23:
                return jitterSettle(inc, out, TRANSITION_DURATION);
            case 24:
                return slideAndFade(inc, out, width, 0.0f, TRANSITION_DURATION);
            case 25:
                return slideAndFade(inc, out, -width, 0.0f, TRANSITION_DURATION);
            case 26:
                return slideAndFade(inc, out, 0.0f, height, TRANSITION_DURATION);
            case 27:
                return slideAndFade(inc, out, 0.0f, -height, TRANSITION_DURATION);
            case 28:
                return zoomInFromCorner(inc, out, TRANSITION_DURATION, false);
            case Maneuver.TYPE_MERGE_SIDE_UNSPECIFIED /* 29 */:
                return zoomInFromCorner(inc, out, TRANSITION_DURATION, true);
            case 30:
                return flipV(inc, out, TRANSITION_DURATION);
            case 31:
                return revealCircle(inc, out, TRANSITION_DURATION);
            case 32:
                return stackSlide(inc, out, width * 0.35f, TRANSITION_DURATION);
            case 33:
                return stackSlide(inc, out, (-width) * 0.35f, TRANSITION_DURATION);
            case 34:
                return rotateScale$default(this, inc, out, TRANSITION_DURATION, false, 8, null);
            case 35:
                return rotateScale(inc, out, TRANSITION_DURATION, true);
            case 36:
                return bounceDrop(inc, out, TRANSITION_DURATION);
            case 37:
                return swingIn(inc, out, TRANSITION_DURATION, true);
            case 38:
                return swingIn(inc, out, TRANSITION_DURATION, false);
            case 39:
                return tvStatic(inc, out, TRANSITION_DURATION);
            case 40:
                return curtainOpen(inc, out, TRANSITION_DURATION);
            case 41:
                return ripple(inc, out, TRANSITION_DURATION);
            case 42:
                return passthroughLeft$default(this, inc, out, TRANSITION_DURATION, false, 8, null);
            case 43:
                return passthroughLeft(inc, out, TRANSITION_DURATION, true);
            case 44:
                return zoomPunch(inc, out, TRANSITION_DURATION);
            case 45:
                return fadeThroughBlack(inc, out, TRANSITION_DURATION / ((long) 2));
            case 46:
                return crossfade(inc, out, ((long) 3) * TRANSITION_DURATION);
            case 47:
                return letterboxReveal(inc, out, TRANSITION_DURATION);
            case 48:
                return spinAway(inc, out, TRANSITION_DURATION);
            case Maneuver.TYPE_FERRY_TRAIN_LEFT /* 49 */:
                return tiltSlide(inc, out, TRANSITION_DURATION, true);
            case 50:
                return tiltSlide(inc, out, TRANSITION_DURATION, false);
            case 51:
                return bounceSide(inc, out, TRANSITION_DURATION, true);
            case 52:
                return bounceSide(inc, out, TRANSITION_DURATION, false);
            case 53:
                return dreamFade(inc, out, TRANSITION_DURATION);
            default:
                return crossfade(inc, out, TRANSITION_DURATION);
        }
    }

    private final AnimatorSet fadeThroughWhite(ImageView inc, ImageView out, long dur) {
        setBackgroundColor(-1);
        inc.setAlpha(0.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        AnimatorSet animatorSet2 = new AnimatorSet();
        animatorSet2.playTogether(ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        long j = dur / ((long) 2);
        animatorSet2.setDuration(j);
        Unit unit = Unit.INSTANCE;
        AnimatorSet animatorSet3 = new AnimatorSet();
        animatorSet3.playTogether(ObjectAnimator.ofFloat(inc, "alpha", 0.0f, 1.0f));
        animatorSet3.setDuration(j);
        Unit unit2 = Unit.INSTANCE;
        animatorSet.playSequentially(animatorSet2, animatorSet3);
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView$fadeThroughWhite$1$3
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                this.this$0.setBackgroundColor(ViewCompat.MEASURED_STATE_MASK);
            }
        });
        return animatorSet;
    }

    private final AnimatorSet polaroidDrop(ImageView inc, ImageView out, long dur) {
        inc.setTranslationY((-getHeight()) * 1.1f);
        inc.setRotation(-22.0f);
        inc.setScaleX(0.85f);
        inc.setScaleY(0.85f);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "translationY", inc.getTranslationY(), 0.0f), ObjectAnimator.ofFloat(inc, "rotation", -22.0f, 0.0f), ObjectAnimator.ofFloat(inc, "scaleX", 0.85f, 1.0f), ObjectAnimator.ofFloat(inc, "scaleY", 0.85f, 1.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration((long) (dur * 1.4f));
        animatorSet.setInterpolator(new OvershootInterpolator(0.9f));
        return animatorSet;
    }

    private final AnimatorSet wipeHorizontal(ImageView inc, ImageView out, long dur) {
        float f = -getWidth();
        inc.setTranslationX(f);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "translationX", f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new DecelerateInterpolator());
        return animatorSet;
    }

    private final AnimatorSet jitterSettle(ImageView inc, ImageView out, long dur) {
        inc.setAlpha(0.0f);
        inc.setScaleX(1.06f);
        inc.setScaleY(1.06f);
        AnimatorSet animatorSet = new AnimatorSet();
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(inc, "rotation", -1.5f, 1.5f, -1.0f, 0.5f, 0.0f);
        objectAnimatorOfFloat.setDuration(dur);
        objectAnimatorOfFloat.setInterpolator(new OvershootInterpolator(1.1f));
        Unit unit = Unit.INSTANCE;
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "alpha", 0.0f, 1.0f), ObjectAnimator.ofFloat(inc, "scaleX", 1.06f, 1.0f), ObjectAnimator.ofFloat(inc, "scaleY", 1.06f, 1.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f), objectAnimatorOfFloat);
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new DecelerateInterpolator());
        return animatorSet;
    }

    private final AnimatorSet crossfade(ImageView inc, ImageView out, long dur) {
        inc.setAlpha(0.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "alpha", 0.0f, 1.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new LinearInterpolator());
        return animatorSet;
    }

    private final AnimatorSet slide(ImageView inc, ImageView out, float dx, float dy, long dur) {
        inc.setTranslationX(dx);
        inc.setTranslationY(dy);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "translationX", dx, 0.0f), ObjectAnimator.ofFloat(inc, "translationY", dy, 0.0f), ObjectAnimator.ofFloat(out, "translationX", 0.0f, -dx), ObjectAnimator.ofFloat(out, "translationY", 0.0f, -dy));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
        return animatorSet;
    }

    private final AnimatorSet zoomIn(ImageView inc, ImageView out, long dur) {
        inc.setScaleX(0.2f);
        inc.setScaleY(0.2f);
        inc.setAlpha(0.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "scaleX", 0.2f, 1.0f), ObjectAnimator.ofFloat(inc, "scaleY", 0.2f, 1.0f), ObjectAnimator.ofFloat(inc, "alpha", 0.0f, 1.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new DecelerateInterpolator());
        return animatorSet;
    }

    private final AnimatorSet zoomOut(ImageView inc, ImageView out, long dur) {
        inc.setAlpha(1.0f);
        inc.bringToFront();
        out.bringToFront();
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(out, "scaleX", 1.0f, 1.5f), ObjectAnimator.ofFloat(out, "scaleY", 1.0f, 1.5f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new AccelerateInterpolator());
        return animatorSet;
    }

    private final AnimatorSet rotateFade(final ImageView inc, final ImageView out, float deg, long dur) {
        inc.setRotation(deg);
        inc.setAlpha(0.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "rotation", deg, 0.0f), ObjectAnimator.ofFloat(inc, "alpha", 0.0f, 1.0f), ObjectAnimator.ofFloat(out, "rotation", 0.0f, (-deg) / 2.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new DecelerateInterpolator());
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView$rotateFade$1$1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                out.setRotation(0.0f);
                inc.setRotation(0.0f);
            }
        });
        return animatorSet;
    }

    private final AnimatorSet flipH(final ImageView inc, final ImageView out, long dur) {
        inc.setAlpha(0.0f);
        inc.setScaleX(0.0f);
        long j = dur / ((long) 2);
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(out, "scaleX", 1.0f, 0.0f);
        objectAnimatorOfFloat.setDuration(j);
        ObjectAnimator objectAnimatorOfFloat2 = ObjectAnimator.ofFloat(inc, "scaleX", 0.0f, 1.0f);
        objectAnimatorOfFloat2.setDuration(j);
        objectAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView.flipH.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                inc.setAlpha(1.0f);
                out.setAlpha(0.0f);
            }
        });
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playSequentially(objectAnimatorOfFloat, objectAnimatorOfFloat2);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
        return animatorSet;
    }

    private final AnimatorSet shrinkGrow(ImageView inc, ImageView out, long dur) {
        inc.setScaleX(0.0f);
        inc.setScaleY(0.0f);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(out, "scaleX", 1.0f, 0.0f), ObjectAnimator.ofFloat(out, "scaleY", 1.0f, 0.0f), ObjectAnimator.ofFloat(inc, "scaleX", 0.0f, 1.0f), ObjectAnimator.ofFloat(inc, "scaleY", 0.0f, 1.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
        return animatorSet;
    }

    private final AnimatorSet slideBounce(ImageView inc, ImageView out, float dx, long dur) {
        inc.setTranslationX(dx);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "translationX", dx, 0.0f), ObjectAnimator.ofFloat(out, "translationX", 0.0f, -dx));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new OvershootInterpolator(1.2f));
        return animatorSet;
    }

    private final AnimatorSet diagonalSlide(ImageView inc, ImageView out, float dx, float dy, long dur) {
        inc.setTranslationX(dx);
        inc.setTranslationY(dy);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "translationX", dx, 0.0f), ObjectAnimator.ofFloat(inc, "translationY", dy, 0.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new DecelerateInterpolator());
        return animatorSet;
    }

    private final AnimatorSet cornerZoom(final ImageView inc, ImageView out, long dur) {
        inc.setPivotX(0.0f);
        inc.setPivotY(0.0f);
        inc.setScaleX(0.0f);
        inc.setScaleY(0.0f);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "scaleX", 0.0f, 1.0f), ObjectAnimator.ofFloat(inc, "scaleY", 0.0f, 1.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new DecelerateInterpolator(1.5f));
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView$cornerZoom$1$1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                ImageView imageView = inc;
                imageView.setPivotX(imageView.getWidth() / 2.0f);
                ImageView imageView2 = inc;
                imageView2.setPivotY(imageView2.getHeight() / 2.0f);
            }
        });
        return animatorSet;
    }

    private final AnimatorSet pushSqueeze(ImageView inc, ImageView out, float w, long dur) {
        inc.setTranslationX(w);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "translationX", w, 0.0f), ObjectAnimator.ofFloat(out, "scaleX", 1.0f, 0.7f), ObjectAnimator.ofFloat(out, "scaleY", 1.0f, 0.7f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new DecelerateInterpolator());
        return animatorSet;
    }

    private final AnimatorSet fadeThroughBlack(ImageView inc, ImageView out, long dur) {
        inc.setAlpha(0.0f);
        long j = dur / ((long) 2);
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f);
        objectAnimatorOfFloat.setDuration(j);
        ObjectAnimator objectAnimatorOfFloat2 = ObjectAnimator.ofFloat(inc, "alpha", 0.0f, 1.0f);
        objectAnimatorOfFloat2.setDuration(j);
        objectAnimatorOfFloat2.setStartDelay(j / ((long) 3));
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(objectAnimatorOfFloat, objectAnimatorOfFloat2);
        return animatorSet;
    }

    private final AnimatorSet slideAndFade(ImageView inc, ImageView out, float dx, float dy, long dur) {
        inc.setTranslationX(dx);
        inc.setTranslationY(dy);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "translationX", dx, 0.0f), ObjectAnimator.ofFloat(inc, "translationY", dy, 0.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new DecelerateInterpolator());
        return animatorSet;
    }

    private final AnimatorSet zoomInFromCorner(final ImageView inc, ImageView out, long dur, boolean leftCorner) {
        inc.setPivotX(leftCorner ? 0.0f : inc.getWidth());
        inc.setPivotY(inc.getHeight());
        inc.setScaleX(0.0f);
        inc.setScaleY(0.0f);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "scaleX", 0.0f, 1.0f), ObjectAnimator.ofFloat(inc, "scaleY", 0.0f, 1.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new DecelerateInterpolator(1.5f));
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView$zoomInFromCorner$1$1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                ImageView imageView = inc;
                imageView.setPivotX(imageView.getWidth() / 2.0f);
                ImageView imageView2 = inc;
                imageView2.setPivotY(imageView2.getHeight() / 2.0f);
            }
        });
        return animatorSet;
    }

    private final AnimatorSet flipV(final ImageView inc, final ImageView out, long dur) {
        inc.setAlpha(0.0f);
        inc.setScaleY(0.0f);
        long j = dur / ((long) 2);
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(out, "scaleY", 1.0f, 0.0f);
        objectAnimatorOfFloat.setDuration(j);
        ObjectAnimator objectAnimatorOfFloat2 = ObjectAnimator.ofFloat(inc, "scaleY", 0.0f, 1.0f);
        objectAnimatorOfFloat2.setDuration(j);
        objectAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView.flipV.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                inc.setAlpha(1.0f);
                out.setAlpha(0.0f);
            }
        });
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playSequentially(objectAnimatorOfFloat, objectAnimatorOfFloat2);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
        return animatorSet;
    }

    private final AnimatorSet revealCircle(ImageView inc, ImageView out, long dur) {
        inc.setScaleX(0.05f);
        inc.setScaleY(0.05f);
        inc.setAlpha(0.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "scaleX", 0.05f, 1.0f), ObjectAnimator.ofFloat(inc, "scaleY", 0.05f, 1.0f), ObjectAnimator.ofFloat(inc, "alpha", 0.0f, 1.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new OvershootInterpolator(0.6f));
        return animatorSet;
    }

    private final AnimatorSet stackSlide(ImageView inc, final ImageView out, float nudge, long dur) {
        inc.setTranslationX(nudge > 0.0f ? -getWidth() : getWidth());
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "translationX", inc.getTranslationX(), 0.0f), ObjectAnimator.ofFloat(out, "translationX", 0.0f, nudge), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView$stackSlide$1$1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                out.setTranslationX(0.0f);
            }
        });
        return animatorSet;
    }

    static /* synthetic */ AnimatorSet rotateScale$default(PhotoSlideshowView photoSlideshowView, ImageView imageView, ImageView imageView2, long j, boolean z, int i, Object obj) {
        return photoSlideshowView.rotateScale(imageView, imageView2, j, (i & 8) != 0 ? false : z);
    }

    private final AnimatorSet rotateScale(final ImageView inc, ImageView out, long dur, boolean ccw) {
        float f = ccw ? -180.0f : 180.0f;
        inc.setRotation(f);
        inc.setScaleX(0.1f);
        inc.setScaleY(0.1f);
        inc.setAlpha(0.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "rotation", f, 0.0f), ObjectAnimator.ofFloat(inc, "scaleX", 0.1f, 1.0f), ObjectAnimator.ofFloat(inc, "scaleY", 0.1f, 1.0f), ObjectAnimator.ofFloat(inc, "alpha", 0.0f, 1.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new DecelerateInterpolator());
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView$rotateScale$1$1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                inc.setRotation(0.0f);
            }
        });
        return animatorSet;
    }

    private final AnimatorSet bounceDrop(ImageView inc, ImageView out, long dur) {
        inc.setTranslationY((-getHeight()) * 1.2f);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "translationY", inc.getTranslationY(), 0.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration((long) (dur * 1.2f));
        animatorSet.setInterpolator(new OvershootInterpolator(1.8f));
        return animatorSet;
    }

    private final AnimatorSet swingIn(final ImageView inc, ImageView out, long dur, boolean fromRight) {
        float f = fromRight ? 90.0f : -90.0f;
        inc.setPivotX(fromRight ? 0.0f : inc.getWidth());
        inc.setPivotY(inc.getHeight() / 2.0f);
        inc.setRotation(f);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "rotation", f, 0.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new DecelerateInterpolator(1.5f));
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView$swingIn$1$1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                ImageView imageView = inc;
                imageView.setPivotX(imageView.getWidth() / 2.0f);
                ImageView imageView2 = inc;
                imageView2.setPivotY(imageView2.getHeight() / 2.0f);
                inc.setRotation(0.0f);
            }
        });
        return animatorSet;
    }

    private final AnimatorSet tvStatic(ImageView inc, final ImageView out, long dur) {
        inc.setScaleY(0.0f);
        inc.setAlpha(1.0f);
        long j = dur / ((long) 2);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(out, "scaleY", 1.0f, 0.0f));
        animatorSet.setDuration(j);
        animatorSet.setInterpolator(new AccelerateInterpolator());
        AnimatorSet animatorSet2 = new AnimatorSet();
        animatorSet2.playTogether(ObjectAnimator.ofFloat(inc, "scaleY", 0.0f, 1.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet2.setDuration(j);
        animatorSet2.setInterpolator(new DecelerateInterpolator());
        AnimatorSet animatorSet3 = new AnimatorSet();
        animatorSet3.playSequentially(animatorSet, animatorSet2);
        animatorSet3.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView$tvStatic$1$1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                out.setScaleY(1.0f);
            }
        });
        return animatorSet3;
    }

    private final AnimatorSet curtainOpen(ImageView inc, final ImageView out, long dur) {
        inc.setScaleX(0.0f);
        inc.setAlpha(1.0f);
        long j = dur / ((long) 2);
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(out, "scaleX", 1.0f, 0.0f);
        objectAnimatorOfFloat.setDuration(j);
        objectAnimatorOfFloat.setInterpolator(new AccelerateInterpolator());
        ObjectAnimator objectAnimatorOfFloat2 = ObjectAnimator.ofFloat(inc, "scaleX", 0.0f, 1.0f);
        objectAnimatorOfFloat2.setDuration(j);
        objectAnimatorOfFloat2.setInterpolator(new DecelerateInterpolator());
        objectAnimatorOfFloat.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView.curtainOpen.1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                out.setAlpha(0.0f);
                out.setScaleX(1.0f);
            }
        });
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playSequentially(objectAnimatorOfFloat, objectAnimatorOfFloat2);
        return animatorSet;
    }

    private final AnimatorSet ripple(ImageView inc, ImageView out, long dur) {
        inc.setScaleX(2.0f);
        inc.setScaleY(2.0f);
        inc.setAlpha(0.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "scaleX", 2.0f, 1.0f), ObjectAnimator.ofFloat(inc, "scaleY", 2.0f, 1.0f), ObjectAnimator.ofFloat(inc, "alpha", 0.0f, 1.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new DecelerateInterpolator(1.5f));
        return animatorSet;
    }

    static /* synthetic */ AnimatorSet passthroughLeft$default(PhotoSlideshowView photoSlideshowView, ImageView imageView, ImageView imageView2, long j, boolean z, int i, Object obj) {
        return photoSlideshowView.passthroughLeft(imageView, imageView2, j, (i & 8) != 0 ? false : z);
    }

    private final AnimatorSet passthroughLeft(ImageView inc, final ImageView out, long dur, boolean reversed) {
        float width = getWidth();
        float f = reversed ? 1.0f : -1.0f;
        float f2 = (-f) * width;
        inc.setTranslationX(f2);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "translationX", f2, 0.0f), ObjectAnimator.ofFloat(out, "translationX", 0.0f, f * width));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView$passthroughLeft$1$1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                out.setTranslationX(0.0f);
            }
        });
        return animatorSet;
    }

    private final AnimatorSet zoomPunch(ImageView inc, ImageView out, long dur) {
        inc.setScaleX(0.0f);
        inc.setScaleY(0.0f);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "scaleX", 0.0f, 1.0f), ObjectAnimator.ofFloat(inc, "scaleY", 0.0f, 1.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new OvershootInterpolator(3.0f));
        return animatorSet;
    }

    private final AnimatorSet letterboxReveal(ImageView inc, ImageView out, long dur) {
        inc.setScaleY(0.02f);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "scaleY", 0.02f, 1.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new DecelerateInterpolator(1.5f));
        return animatorSet;
    }

    private final AnimatorSet spinAway(ImageView inc, final ImageView out, long dur) {
        inc.setAlpha(0.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(out, "rotation", 0.0f, 270.0f), ObjectAnimator.ofFloat(out, "scaleX", 1.0f, 0.0f), ObjectAnimator.ofFloat(out, "scaleY", 1.0f, 0.0f), ObjectAnimator.ofFloat(inc, "alpha", 0.0f, 1.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new AccelerateInterpolator());
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView$spinAway$1$1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                out.setRotation(0.0f);
                out.setScaleX(1.0f);
                out.setScaleY(1.0f);
            }
        });
        return animatorSet;
    }

    private final AnimatorSet tiltSlide(final ImageView inc, ImageView out, long dur, boolean tiltRight) {
        float width = getWidth();
        if (!tiltRight) {
            width = -width;
        }
        inc.setTranslationX(width);
        inc.setRotationY(tiltRight ? -25.0f : 25.0f);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "translationX", width, 0.0f), ObjectAnimator.ofFloat(inc, "rotationY", inc.getRotationY(), 0.0f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new DecelerateInterpolator());
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView$tiltSlide$1$1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                inc.setRotationY(0.0f);
            }
        });
        return animatorSet;
    }

    private final AnimatorSet bounceSide(ImageView inc, final ImageView out, long dur, boolean fromRight) {
        float width = getWidth();
        if (!fromRight) {
            width = -width;
        }
        inc.setTranslationX(width);
        inc.setAlpha(1.0f);
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(inc, "translationX", width, 0.0f), ObjectAnimator.ofFloat(out, "translationX", 0.0f, (-width) * 0.15f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f));
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new OvershootInterpolator(2.5f));
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView$bounceSide$1$1
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                out.setTranslationX(0.0f);
            }
        });
        return animatorSet;
    }

    private final AnimatorSet dreamFade(ImageView inc, final ImageView out, long dur) {
        inc.setAlpha(0.0f);
        setBackgroundColor(-1);
        AnimatorSet animatorSet = new AnimatorSet();
        ObjectAnimator objectAnimatorOfFloat = ObjectAnimator.ofFloat(inc, "alpha", 0.0f, 1.0f);
        objectAnimatorOfFloat.setStartDelay(dur / ((long) 3));
        Unit unit = Unit.INSTANCE;
        animatorSet.playTogether(ObjectAnimator.ofFloat(out, "scaleX", 1.0f, 1.25f), ObjectAnimator.ofFloat(out, "scaleY", 1.0f, 1.25f), ObjectAnimator.ofFloat(out, "alpha", 1.0f, 0.0f), objectAnimatorOfFloat);
        animatorSet.setDuration(dur);
        animatorSet.setInterpolator(new AccelerateDecelerateInterpolator());
        animatorSet.addListener(new AnimatorListenerAdapter() { // from class: com.weatherstartv.PhotoSlideshowView$dreamFade$1$2
            @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator a) {
                Intrinsics.checkNotNullParameter(a, "a");
                out.setScaleX(1.0f);
                out.setScaleY(1.0f);
                this.setBackgroundColor(ViewCompat.MEASURED_STATE_MASK);
            }
        });
        return animatorSet;
    }

    private final void applyKenBurns(ImageView view) {
        AnimatorSet animatorSet = this.kenBurnsAnimator;
        if (animatorSet != null) {
            animatorSet.cancel();
        }
        float width = getWidth();
        float height = getHeight();
        if (width == 0.0f || height == 0.0f) {
            return;
        }
        Drawable drawable = view.getDrawable();
        if (drawable != null && drawable.getIntrinsicHeight() / drawable.getIntrinsicWidth() > 1.8f) {
            float intrinsicHeight = ((drawable.getIntrinsicHeight() / (drawable.getIntrinsicWidth() / width)) - height) / 2.0f;
            view.setScaleX(1.0f);
            view.setScaleY(1.0f);
            view.setTranslationX(0.0f);
            view.setTranslationY(intrinsicHeight);
            AnimatorSet animatorSet2 = new AnimatorSet();
            animatorSet2.playTogether(ObjectAnimator.ofFloat(view, "translationY", intrinsicHeight, -intrinsicHeight));
            animatorSet2.setDuration(this.photoDurationMs);
            animatorSet2.setInterpolator(new LinearInterpolator());
            animatorSet2.start();
            this.kenBurnsAnimator = animatorSet2;
            return;
        }
        int iNextInt = this.random.nextInt(this.kenBurnsPresets.size());
        while (iNextInt == this.lastKBIndex && this.kenBurnsPresets.size() > 1) {
            iNextInt = this.random.nextInt(this.kenBurnsPresets.size());
        }
        this.lastKBIndex = iNextInt;
        KBPreset kBPreset = this.kenBurnsPresets.get(iNextInt);
        view.setScaleX(kBPreset.getStartScale());
        view.setScaleY(kBPreset.getStartScale());
        view.setTranslationX(kBPreset.getStartTxFrac() * width);
        view.setTranslationY(kBPreset.getStartTyFrac() * height);
        AnimatorSet animatorSet3 = new AnimatorSet();
        animatorSet3.playTogether(ObjectAnimator.ofFloat(view, "scaleX", kBPreset.getStartScale(), kBPreset.getEndScale()), ObjectAnimator.ofFloat(view, "scaleY", kBPreset.getStartScale(), kBPreset.getEndScale()), ObjectAnimator.ofFloat(view, "translationX", kBPreset.getStartTxFrac() * width, kBPreset.getEndTxFrac() * width), ObjectAnimator.ofFloat(view, "translationY", kBPreset.getStartTyFrac() * height, kBPreset.getEndTyFrac() * height));
        animatorSet3.setDuration(this.photoDurationMs);
        animatorSet3.setInterpolator(new AccelerateDecelerateInterpolator());
        animatorSet3.start();
        this.kenBurnsAnimator = animatorSet3;
    }

    private final void applyFaceCenter(PhotoView view, Bitmap bitmap) {
        Float f;
        try {
            int iIdentityHashCode = System.identityHashCode(bitmap);
            float[] fArr = this.saliencyCache.get(Integer.valueOf(iIdentityHashCode));
            if (fArr != null) {
                view.setFaceCenterX(Float.valueOf(fArr[0]));
                view.setFaceCenterY(Float.valueOf(fArr[1]));
                return;
            }
            float width = 320.0f / bitmap.getWidth();
            int width2 = (int) (bitmap.getWidth() * width);
            if (width2 % 2 != 0) {
                width2++;
            }
            int height = (int) (bitmap.getHeight() * width);
            if (height % 2 != 0) {
                height++;
            }
            if (width2 > 0 && height > 0) {
                Bitmap bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(bitmap, width2, height, true);
                Intrinsics.checkNotNullExpressionValue(bitmapCreateScaledBitmap, "createScaledBitmap(...)");
                if (bitmapCreateScaledBitmap.getConfig() != Bitmap.Config.RGB_565) {
                    Bitmap bitmapCopy = bitmapCreateScaledBitmap.copy(Bitmap.Config.RGB_565, false);
                    bitmapCreateScaledBitmap.recycle();
                    bitmapCreateScaledBitmap = bitmapCopy;
                }
                FaceDetector.Face[] faceArr = new FaceDetector.Face[8];
                int iFindFaces = new FaceDetector(bitmapCreateScaledBitmap.getWidth(), bitmapCreateScaledBitmap.getHeight(), 8).findFaces(bitmapCreateScaledBitmap, faceArr);
                bitmapCreateScaledBitmap.recycle();
                if (iFindFaces > 0) {
                    PointF pointF = new PointF();
                    float fMax = 0.0f;
                    float fMax2 = 0.0f;
                    float f2 = Float.MAX_VALUE;
                    float f3 = Float.MAX_VALUE;
                    for (int i = 0; i < iFindFaces; i++) {
                        FaceDetector.Face face = faceArr[i];
                        if (face != null) {
                            face.getMidPoint(pointF);
                            float fEyesDistance = face.eyesDistance();
                            float fMin = Math.min(f2, pointF.x - fEyesDistance);
                            fMax = Math.max(fMax, pointF.x + fEyesDistance);
                            float fMin2 = Math.min(f3, pointF.y - fEyesDistance);
                            fMax2 = Math.max(fMax2, pointF.y + fEyesDistance);
                            f3 = fMin2;
                            f2 = fMin;
                        }
                    }
                    float f4 = ((f2 + fMax) / 2.0f) / width2;
                    float f5 = ((f3 + fMax2) / 2.0f) / height;
                    view.setFaceCenterX(Float.valueOf(f4));
                    view.setFaceCenterY(Float.valueOf(f5));
                    this.saliencyCache.put(Integer.valueOf(iIdentityHashCode), new float[]{f4, f5});
                    return;
                }
            }
            float f6 = 40;
            int iCoerceAtLeast = RangesKt.coerceAtLeast((int) ((bitmap.getHeight() * f6) / bitmap.getWidth()), 2);
            Bitmap bitmapCreateScaledBitmap2 = Bitmap.createScaledBitmap(bitmap, 40, iCoerceAtLeast, true);
            Intrinsics.checkNotNullExpressionValue(bitmapCreateScaledBitmap2, "createScaledBitmap(...)");
            int[] iArr = new int[iCoerceAtLeast * 40];
            bitmapCreateScaledBitmap2.getPixels(iArr, 0, 40, 0, 0, 40, iCoerceAtLeast);
            bitmapCreateScaledBitmap2.recycle();
            int i2 = iCoerceAtLeast - 1;
            int i3 = 1;
            double d = 0.0d;
            double d2 = 0.0d;
            double d3 = 0.0d;
            while (i3 < i2) {
                double d4 = d3;
                double d5 = d2;
                double d6 = d;
                int i4 = 1;
                while (i4 < 39) {
                    int i5 = (i3 * 40) + i4;
                    int iApplyFaceCenter$lum = applyFaceCenter$lum(iArr[i5 + 1]) - applyFaceCenter$lum(iArr[i5 - 1]);
                    int iApplyFaceCenter$lum2 = applyFaceCenter$lum(iArr[((i3 + 1) * 40) + i4]) - applyFaceCenter$lum(iArr[((i3 - 1) * 40) + i4]);
                    int i6 = (iApplyFaceCenter$lum * iApplyFaceCenter$lum) + (iApplyFaceCenter$lum2 * iApplyFaceCenter$lum2);
                    int i7 = iIdentityHashCode;
                    double d7 = i3;
                    int i8 = i3;
                    double dSqrt = Math.sqrt(i6) * (d7 < ((double) iCoerceAtLeast) * 0.6d ? 1.3d : 1.0d);
                    d5 += ((double) i4) * dSqrt;
                    d4 += d7 * dSqrt;
                    d6 += dSqrt;
                    i4++;
                    i3 = i8;
                    iIdentityHashCode = i7;
                }
                i3++;
                d = d6;
                d2 = d5;
                d3 = d4;
            }
            int i9 = iIdentityHashCode;
            if (d > 0.0d) {
                float f7 = ((float) (d2 / d)) / f6;
                float f8 = ((float) (d3 / d)) / iCoerceAtLeast;
                view.setFaceCenterX(Float.valueOf(f7));
                view.setFaceCenterY(Float.valueOf(f8));
                this.saliencyCache.put(Integer.valueOf(i9), new float[]{f7, f8});
                return;
            }
            f = null;
            try {
                view.setFaceCenterX(null);
                view.setFaceCenterY(null);
            } catch (Exception unused) {
                view.setFaceCenterX(f);
                view.setFaceCenterY(f);
            }
        } catch (Exception unused2) {
            f = null;
        }
    }

    private final void notifyFillState(Bitmap bitmap) {
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        String string = getContext().getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("clock_ducking_enabled", "true");
        if (string == null) {
            string = "true";
        }
        if (!Intrinsics.areEqual(string, "true")) {
            Function1<? super Float, Unit> function1 = this.onPhotoFillsScreen;
            if (function1 != null) {
                function1.invoke(Float.valueOf(0.0f));
                return;
            }
            return;
        }
        float fComputeOverlapFraction = computeOverlapFraction(bitmap);
        Function1<? super Float, Unit> function2 = this.onPhotoFillsScreen;
        if (function2 != null) {
            function2.invoke(Float.valueOf(fComputeOverlapFraction));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final float computeOverlapFraction(Bitmap bitmap) {
        RectF rectF = this.clockBounds;
        if (rectF != null && rectF.width() > 0.0f && rectF.height() > 0.0f) {
            PhotoView photoView = this.showingA ? this.imageViewA : this.imageViewB;
            if (photoView.getWidth() > 0 && photoView.getHeight() > 0) {
                float width = photoView.getWidth();
                float height = photoView.getHeight();
                float width2 = bitmap.getWidth();
                float height2 = bitmap.getHeight();
                if (width2 > 0.0f && height2 > 0.0f) {
                    float fMin = Math.min(width / width2, height / height2);
                    float f = width2 * fMin;
                    float f2 = height2 * fMin;
                    float f3 = (width - f) / 2.0f;
                    float f4 = (height - f2) / 2.0f;
                    float scaleX = photoView.getScaleX();
                    float scaleY = photoView.getScaleY();
                    float translationX = photoView.getTranslationX();
                    float translationY = photoView.getTranslationY();
                    float f5 = width / 2.0f;
                    float f6 = height / 2.0f;
                    return RangesKt.coerceIn((Math.max(0.0f, Math.min((f5 + (((f3 + f) - f5) * scaleX)) + translationX, rectF.right) - Math.max((((f3 - f5) * scaleX) + f5) + translationX, rectF.left)) * Math.max(0.0f, Math.min((f6 + (((f4 + f2) - f6) * scaleY)) + translationY, rectF.bottom) - Math.max((((f4 - f6) * scaleY) + f6) + translationY, rectF.top))) / (rectF.width() * rectF.height()), 0.0f, 1.0f);
                }
            }
        }
        return 0.0f;
    }

    public final void precomputeSaliency(Bitmap bitmap) {
        Intrinsics.checkNotNullParameter(bitmap, "bitmap");
        int iIdentityHashCode = System.identityHashCode(bitmap);
        if (this.saliencyCache.get(Integer.valueOf(iIdentityHashCode)) != null) {
            return;
        }
        try {
            float width = 320.0f / bitmap.getWidth();
            int width2 = (int) (bitmap.getWidth() * width);
            if (width2 % 2 != 0) {
                width2++;
            }
            int height = (int) (bitmap.getHeight() * width);
            if (height % 2 != 0) {
                height++;
            }
            if (width2 > 0 && height > 0) {
                Bitmap bitmapCreateScaledBitmap = Bitmap.createScaledBitmap(bitmap, width2, height, true);
                Intrinsics.checkNotNullExpressionValue(bitmapCreateScaledBitmap, "createScaledBitmap(...)");
                if (bitmapCreateScaledBitmap.getConfig() != Bitmap.Config.RGB_565) {
                    Bitmap bitmapCopy = bitmapCreateScaledBitmap.copy(Bitmap.Config.RGB_565, false);
                    bitmapCreateScaledBitmap.recycle();
                    bitmapCreateScaledBitmap = bitmapCopy;
                }
                FaceDetector.Face[] faceArr = new FaceDetector.Face[8];
                int iFindFaces = new FaceDetector(bitmapCreateScaledBitmap.getWidth(), bitmapCreateScaledBitmap.getHeight(), 8).findFaces(bitmapCreateScaledBitmap, faceArr);
                bitmapCreateScaledBitmap.recycle();
                if (iFindFaces > 0) {
                    PointF pointF = new PointF();
                    float fMax = 0.0f;
                    float fMax2 = 0.0f;
                    float f = Float.MAX_VALUE;
                    float f2 = Float.MAX_VALUE;
                    for (int i = 0; i < iFindFaces; i++) {
                        FaceDetector.Face face = faceArr[i];
                        if (face != null) {
                            face.getMidPoint(pointF);
                            float fEyesDistance = face.eyesDistance();
                            float fMin = Math.min(f, pointF.x - fEyesDistance);
                            fMax = Math.max(fMax, pointF.x + fEyesDistance);
                            float fMin2 = Math.min(f2, pointF.y - fEyesDistance);
                            fMax2 = Math.max(fMax2, pointF.y + fEyesDistance);
                            f2 = fMin2;
                            f = fMin;
                        }
                    }
                    this.saliencyCache.put(Integer.valueOf(iIdentityHashCode), new float[]{((f + fMax) / 2.0f) / width2, ((f2 + fMax2) / 2.0f) / height});
                    return;
                }
            }
            float f3 = 40;
            int iCoerceAtLeast = RangesKt.coerceAtLeast((int) ((bitmap.getHeight() * f3) / bitmap.getWidth()), 2);
            Bitmap bitmapCreateScaledBitmap2 = Bitmap.createScaledBitmap(bitmap, 40, iCoerceAtLeast, true);
            Intrinsics.checkNotNullExpressionValue(bitmapCreateScaledBitmap2, "createScaledBitmap(...)");
            int[] iArr = new int[iCoerceAtLeast * 40];
            bitmapCreateScaledBitmap2.getPixels(iArr, 0, 40, 0, 0, 40, iCoerceAtLeast);
            bitmapCreateScaledBitmap2.recycle();
            int i2 = iCoerceAtLeast - 1;
            int i3 = 1;
            double d = 0.0d;
            double d2 = 0.0d;
            double d3 = 0.0d;
            while (i3 < i2) {
                double d4 = d3;
                double d5 = d2;
                double d6 = d;
                int i4 = 1;
                while (i4 < 39) {
                    int i5 = (i3 * 40) + i4;
                    int iPrecomputeSaliency$lum$67 = precomputeSaliency$lum$67(iArr[i5 + 1]) - precomputeSaliency$lum$67(iArr[i5 - 1]);
                    int iPrecomputeSaliency$lum$68 = precomputeSaliency$lum$67(iArr[((i3 + 1) * 40) + i4]) - precomputeSaliency$lum$67(iArr[((i3 - 1) * 40) + i4]);
                    float f4 = f3;
                    double d7 = i3;
                    double dSqrt = Math.sqrt((iPrecomputeSaliency$lum$67 * iPrecomputeSaliency$lum$67) + (iPrecomputeSaliency$lum$68 * iPrecomputeSaliency$lum$68)) * (d7 < ((double) iCoerceAtLeast) * 0.6d ? 1.3d : 1.0d);
                    d5 += ((double) i4) * dSqrt;
                    d4 += d7 * dSqrt;
                    d6 += dSqrt;
                    i4++;
                    f3 = f4;
                }
                i3++;
                d = d6;
                d2 = d5;
                d3 = d4;
            }
            float f5 = f3;
            if (d > 0.0d) {
                this.saliencyCache.put(Integer.valueOf(iIdentityHashCode), new float[]{((float) (d2 / d)) / f5, ((float) (d3 / d)) / iCoerceAtLeast});
            }
        } catch (Exception unused) {
        }
    }

    public final float[] getSaliencyCenter(Bitmap bitmap) {
        Intrinsics.checkNotNullParameter(bitmap, "bitmap");
        return this.saliencyCache.get(Integer.valueOf(System.identityHashCode(bitmap)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void resetTransforms(ImageView view) {
        if (view instanceof PhotoView) {
            ((PhotoView) view).resetZoom();
        }
        view.setScaleX(1.0f);
        view.setScaleY(1.0f);
        view.setTranslationX(0.0f);
        view.setTranslationY(0.0f);
        view.setRotation(0.0f);
        view.setAlpha(0.0f);
        view.setPivotX(view.getWidth() / 2.0f);
        view.setPivotY(view.getHeight() / 2.0f);
    }
}
