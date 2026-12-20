package com.weatherstartv;

import android.content.Context;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.util.Log;
import android.view.View;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.view.ViewCompat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: FallingLettersView.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000~\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0010\f\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0013\u0018\u0000 ?2\u00020\u0001:\u0003?@AB\u001b\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006J\u0018\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020 2\u0006\u0010\"\u001a\u00020\u0019H\u0002J@\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020\u00132\u0006\u0010(\u001a\u00020\u00192\u0006\u0010)\u001a\u00020\u00192\u0006\u0010*\u001a\u00020\u00192\u0006\u0010+\u001a\u00020\u00192\u0006\u0010,\u001a\u00020\u0019H\u0002J\b\u0010-\u001a\u00020 H\u0002J\u001c\u0010.\u001a\u000e\u0012\u0004\u0012\u00020 \u0012\u0004\u0012\u00020 0/2\u0006\u00100\u001a\u00020\u000bH\u0002J\u0010\u00101\u001a\u00020$2\u0006\u0010%\u001a\u00020&H\u0014J\b\u00102\u001a\u00020$H\u0002J\u0006\u00103\u001a\u00020$J\u0006\u00104\u001a\u00020$J@\u00105\u001a\u00020$2\u0006\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020\u00132\u0006\u0010(\u001a\u00020\u00192\u0006\u0010)\u001a\u00020\u00192\u0006\u0010*\u001a\u00020\u00192\u0006\u0010+\u001a\u00020\u00192\u0006\u0010,\u001a\u00020\u0019H\u0002J@\u00106\u001a\u00020$2\u0006\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020\u00132\u0006\u0010(\u001a\u00020\u00192\u0006\u0010)\u001a\u00020\u00192\u0006\u0010*\u001a\u00020\u00192\u0006\u0010+\u001a\u00020\u00192\u0006\u0010,\u001a\u00020\u0019H\u0002J@\u00107\u001a\u00020$2\u0006\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020\u00132\u0006\u0010(\u001a\u00020\u00192\u0006\u0010)\u001a\u00020\u00192\u0006\u0010*\u001a\u00020\u00192\u0006\u0010+\u001a\u00020\u00192\u0006\u0010,\u001a\u00020\u0019H\u0002J@\u00108\u001a\u00020$2\u0006\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020\u00132\u0006\u0010(\u001a\u00020\u00192\u0006\u0010)\u001a\u00020\u00192\u0006\u0010*\u001a\u00020\u00192\u0006\u0010+\u001a\u00020\u00192\u0006\u0010,\u001a\u00020\u0019H\u0002J@\u00109\u001a\u00020$2\u0006\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020\u00132\u0006\u0010(\u001a\u00020\u00192\u0006\u0010)\u001a\u00020\u00192\u0006\u0010*\u001a\u00020\u00192\u0006\u0010+\u001a\u00020\u00192\u0006\u0010,\u001a\u00020\u0019H\u0002J@\u0010:\u001a\u00020$2\u0006\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020\u00132\u0006\u0010(\u001a\u00020\u00192\u0006\u0010)\u001a\u00020\u00192\u0006\u0010*\u001a\u00020\u00192\u0006\u0010+\u001a\u00020\u00192\u0006\u0010,\u001a\u00020\u0019H\u0002J@\u0010;\u001a\u00020$2\u0006\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020\u00132\u0006\u0010(\u001a\u00020\u00192\u0006\u0010)\u001a\u00020\u00192\u0006\u0010*\u001a\u00020\u00192\u0006\u0010+\u001a\u00020\u00192\u0006\u0010,\u001a\u00020\u0019H\u0002J@\u0010<\u001a\u00020$2\u0006\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020\u00132\u0006\u0010(\u001a\u00020\u00192\u0006\u0010)\u001a\u00020\u00192\u0006\u0010*\u001a\u00020\u00192\u0006\u0010+\u001a\u00020\u00192\u0006\u0010,\u001a\u00020\u0019H\u0002J\u0010\u0010=\u001a\u00020$2\u0006\u0010>\u001a\u00020\u0019H\u0002R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u000b0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010\u0011\u001a\u0012\u0012\u0004\u0012\u00020\u00130\u0012j\b\u0012\u0004\u0012\u00020\u0013`\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u001cX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u001eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006B"}, d2 = {"Lcom/weatherstartv/FallingLettersView;", "Landroid/view/View;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "(Landroid/content/Context;Landroid/util/AttributeSet;)V", "CHARS", "", "", "POOL", "Lcom/weatherstartv/FallingLettersView$Material;", "fill", "Landroid/graphics/Paint;", "lastMs", "", "mask", "particles", "Ljava/util/ArrayList;", "Lcom/weatherstartv/FallingLettersView$P;", "Lkotlin/collections/ArrayList;", "running", "", "shadow", "spawnAcc", "", "stroke", "tmpRect", "Landroid/graphics/Rect;", "tmpRectF", "Landroid/graphics/RectF;", "darken", "", "color", "factor", "drawTexture", "", "canvas", "Landroid/graphics/Canvas;", "p", "bx", "by", "bw", "bh", "dp", "leafColor", "materialColors", "Lkotlin/Pair;", "mat", "onDraw", "spawn", "start", "stop", "texBrick", "texBubble", "texFeather", "texLeaf", "texMetal", "texPaper", "texSnow", "texWood", "update", "dt", "Companion", "Material", "P", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class FallingLettersView extends View {
    private static final float BASE_G = 115.0f;
    private static final float BASE_TS = 80.0f;
    private static final int MAX_P = 38;
    private static final float SPAWN_RATE = 3.0f;
    private final List<Character> CHARS;
    private final List<Material> POOL;
    private final Paint fill;
    private long lastMs;
    private final Paint mask;
    private final ArrayList<P> particles;
    private boolean running;
    private final Paint shadow;
    private float spawnAcc;
    private final Paint stroke;
    private final Rect tmpRect;
    private final RectF tmpRectF;
    private static final PorterDuffXfermode DST_IN = new PorterDuffXfermode(PorterDuff.Mode.DST_IN);
    private static final Random.Companion rng = Random.INSTANCE;
    private static final float TAU = 6.2831855f;

    /* JADX INFO: compiled from: FallingLettersView.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[Material.values().length];
            try {
                iArr[Material.BRICK.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[Material.WOOD.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[Material.METAL.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[Material.FEATHER.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[Material.LEAF.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr[Material.PAPER.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                iArr[Material.SNOWFLAKE.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                iArr[Material.BUBBLE.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    /* JADX WARN: Multi-variable type inference failed */
    public FallingLettersView(Context context) {
        this(context, null, 2, 0 == true ? 1 : 0);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ FallingLettersView(Context context, AttributeSet attributeSet, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i & 2) != 0 ? null : attributeSet);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public FallingLettersView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        Intrinsics.checkNotNullParameter(context, "context");
        setLayerType(1, null);
        List listCreateListBuilder = CollectionsKt.createListBuilder();
        POOL$lambda$1$add(listCreateListBuilder, Material.FEATHER, 22);
        POOL$lambda$1$add(listCreateListBuilder, Material.LEAF, 20);
        POOL$lambda$1$add(listCreateListBuilder, Material.SNOWFLAKE, 16);
        POOL$lambda$1$add(listCreateListBuilder, Material.PAPER, 14);
        POOL$lambda$1$add(listCreateListBuilder, Material.BUBBLE, 10);
        POOL$lambda$1$add(listCreateListBuilder, Material.WOOD, 8);
        POOL$lambda$1$add(listCreateListBuilder, Material.BRICK, 6);
        POOL$lambda$1$add(listCreateListBuilder, Material.METAL, 4);
        this.POOL = CollectionsKt.build(listCreateListBuilder);
        this.CHARS = StringsKt.toList("LOCAL ON THE 8S ☀☁☂⚡❄☃♪♫★◆▲01234ABCDE");
        this.particles = new ArrayList<>(38);
        this.fill = new Paint(1);
        Paint paint = new Paint(1);
        paint.setStyle(Paint.Style.STROKE);
        this.stroke = paint;
        Paint paint2 = new Paint(1);
        paint2.setTypeface(Typeface.create(Typeface.MONOSPACE, 1));
        paint2.setTextAlign(Paint.Align.CENTER);
        paint2.setColor(ViewCompat.MEASURED_STATE_MASK);
        this.mask = paint2;
        Paint paint3 = new Paint(1);
        paint3.setTypeface(Typeface.create(Typeface.MONOSPACE, 1));
        paint3.setTextAlign(Paint.Align.CENTER);
        paint3.setMaskFilter(new BlurMaskFilter(10.0f, BlurMaskFilter.Blur.NORMAL));
        this.shadow = paint3;
        this.tmpRect = new Rect();
        this.tmpRectF = new RectF();
    }

    /* JADX WARN: Enum visitor error
    jadx.core.utils.exceptions.JadxRuntimeException: Init of enum field 'BRICK' uses external variables
    	at jadx.core.dex.visitors.EnumVisitor.createEnumFieldByConstructor(EnumVisitor.java:485)
    	at jadx.core.dex.visitors.EnumVisitor.processEnumFieldByField(EnumVisitor.java:399)
    	at jadx.core.dex.visitors.EnumVisitor.processEnumFieldByWrappedInsn(EnumVisitor.java:364)
    	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromFilledArray(EnumVisitor.java:349)
    	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInsn(EnumVisitor.java:284)
    	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInvoke(EnumVisitor.java:315)
    	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInsn(EnumVisitor.java:288)
    	at jadx.core.dex.visitors.EnumVisitor.convertToEnum(EnumVisitor.java:160)
    	at jadx.core.dex.visitors.EnumVisitor.visit(EnumVisitor.java:102)
     */
    /* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
    /* JADX INFO: compiled from: FallingLettersView.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u0007\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0016\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001BY\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003\u0012\u0006\u0010\b\u001a\u00020\u0003\u0012\u0006\u0010\t\u001a\u00020\u0003\u0012\u0006\u0010\n\u001a\u00020\u0003\u0012\u0006\u0010\u000b\u001a\u00020\u0003\u0012\b\b\u0002\u0010\f\u001a\u00020\r¢\u0006\u0002\u0010\u000eR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0010R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0010R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0010R\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0010R\u0011\u0010\u000b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0010R\u0011\u0010\n\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0010R\u0011\u0010\f\u001a\u00020\r¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0011\u0010\t\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0010R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0010j\u0002\b\u001bj\u0002\b\u001cj\u0002\b\u001dj\u0002\b\u001ej\u0002\b\u001fj\u0002\b j\u0002\b!j\u0002\b\"¨\u0006#"}, d2 = {"Lcom/weatherstartv/FallingLettersView$Material;", "", "gravity", "", "vDrag", "hDrag", "driftAmp", "driftHz", "maxRotDeg", "rotDamp", "minScale", "maxScale", "risesUp", "", "(Ljava/lang/String;IFFFFFFFFFZ)V", "getDriftAmp", "()F", "getDriftHz", "getGravity", "getHDrag", "getMaxRotDeg", "getMaxScale", "getMinScale", "getRisesUp", "()Z", "getRotDamp", "getVDrag", "BRICK", "WOOD", "METAL", "FEATHER", "LEAF", "PAPER", "SNOWFLAKE", "BUBBLE", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Material {
        private static final /* synthetic */ EnumEntries $ENTRIES;
        private static final /* synthetic */ Material[] $VALUES;
        public static final Material BRICK;
        public static final Material BUBBLE = new Material("BUBBLE", 7, 0.12f, 0.3f, 0.06f, 42.0f, 0.28f, 12.0f, 0.01f, 0.5f, 1.5f, true);
        public static final Material FEATHER;
        public static final Material LEAF;
        public static final Material METAL;
        public static final Material PAPER;
        public static final Material SNOWFLAKE;
        public static final Material WOOD;
        private final float driftAmp;
        private final float driftHz;
        private final float gravity;
        private final float hDrag;
        private final float maxRotDeg;
        private final float maxScale;
        private final float minScale;
        private final boolean risesUp;
        private final float rotDamp;
        private final float vDrag;

        private static final /* synthetic */ Material[] $values() {
            return new Material[]{BRICK, WOOD, METAL, FEATHER, LEAF, PAPER, SNOWFLAKE, BUBBLE};
        }

        public static EnumEntries<Material> getEntries() {
            return $ENTRIES;
        }

        public static Material valueOf(String str) {
            return (Material) Enum.valueOf(Material.class, str);
        }

        public static Material[] values() {
            return (Material[]) $VALUES.clone();
        }

        public final float getDriftAmp() {
            return this.driftAmp;
        }

        public final float getDriftHz() {
            return this.driftHz;
        }

        public final float getGravity() {
            return this.gravity;
        }

        public final float getHDrag() {
            return this.hDrag;
        }

        public final float getMaxRotDeg() {
            return this.maxRotDeg;
        }

        public final float getMaxScale() {
            return this.maxScale;
        }

        public final float getMinScale() {
            return this.minScale;
        }

        public final boolean getRisesUp() {
            return this.risesUp;
        }

        public final float getRotDamp() {
            return this.rotDamp;
        }

        public final float getVDrag() {
            return this.vDrag;
        }

        private Material(String str, int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, boolean z) {
            super(str, i);
            this.gravity = f;
            this.vDrag = f2;
            this.hDrag = f3;
            this.driftAmp = f4;
            this.driftHz = f5;
            this.maxRotDeg = f6;
            this.rotDamp = f7;
            this.minScale = f8;
            this.maxScale = f9;
            this.risesUp = z;
        }

        /* synthetic */ Material(String str, int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, boolean z, int i2, DefaultConstructorMarker defaultConstructorMarker) {
            this(str, i, f, f2, f3, f4, f5, f6, f7, f8, f9, (i2 & 512) != 0 ? false : z);
        }

        static {
            float f = 0.0f;
            BRICK = new Material("BRICK", 0, 3.8f, 0.02f, 0.18f, 0.0f, f, 50.0f, 0.03f, 0.85f, 1.3f, false, 512, null);
            boolean z = false;
            int i = 512;
            DefaultConstructorMarker defaultConstructorMarker = null;
            WOOD = new Material("WOOD", 1, 2.2f, 0.04f, 0.2f, 12.0f, 0.2f, 70.0f, 0.025f, 0.8f, 1.2f, z, i, defaultConstructorMarker);
            float f2 = 0.1f;
            float f3 = 1.1f;
            boolean z2 = false;
            int i2 = 512;
            DefaultConstructorMarker defaultConstructorMarker2 = null;
            METAL = new Material("METAL", 2, 4.2f, 0.01f, f2, f, 0.0f, 130.0f, 0.005f, 0.8f, f3, z2, i2, defaultConstructorMarker2);
            FEATHER = new Material("FEATHER", 3, 0.22f, 0.85f, 0.06f, 70.0f, 0.45f, 30.0f, 0.008f, 0.55f, 0.95f, z, i, defaultConstructorMarker);
            LEAF = new Material("LEAF", 4, 0.55f, 0.42f, f2, 90.0f, 0.65f, 200.0f, 0.012f, 0.65f, f3, z2, i2, defaultConstructorMarker2);
            PAPER = new Material("PAPER", 5, 0.75f, 0.55f, 0.09f, 55.0f, 0.55f, 100.0f, 0.018f, 0.65f, 1.05f, z, i, defaultConstructorMarker);
            SNOWFLAKE = new Material("SNOWFLAKE", 6, 0.38f, 0.65f, 0.05f, 35.0f, 0.32f, 65.0f, 0.01f, 0.5f, 1.2f, z2, i2, defaultConstructorMarker2);
            Material[] materialArr$values = $values();
            $VALUES = materialArr$values;
            $ENTRIES = EnumEntriesKt.enumEntries(materialArr$values);
        }
    }

    private static final void POOL$lambda$1$add(List<Material> list, Material material, int i) {
        for (int i2 = 0; i2 < i; i2++) {
            list.add(material);
        }
    }

    /* JADX INFO: compiled from: FallingLettersView.kt */
    @Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\f\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b3\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0082\b\u0018\u00002\u00020\u0001Bo\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0007\u0012\u0006\u0010\t\u001a\u00020\n\u0012\u0006\u0010\u000b\u001a\u00020\n\u0012\u0006\u0010\f\u001a\u00020\n\u0012\u0006\u0010\r\u001a\u00020\n\u0012\u0006\u0010\u000e\u001a\u00020\n\u0012\u0006\u0010\u000f\u001a\u00020\n\u0012\u0006\u0010\u0010\u001a\u00020\n\u0012\u0006\u0010\u0011\u001a\u00020\n\u0012\b\b\u0002\u0010\u0012\u001a\u00020\n¢\u0006\u0002\u0010\u0013J\t\u0010/\u001a\u00020\u0003HÆ\u0003J\t\u00100\u001a\u00020\nHÆ\u0003J\t\u00101\u001a\u00020\nHÆ\u0003J\t\u00102\u001a\u00020\nHÆ\u0003J\t\u00103\u001a\u00020\nHÆ\u0003J\t\u00104\u001a\u00020\u0005HÆ\u0003J\t\u00105\u001a\u00020\u0007HÆ\u0003J\t\u00106\u001a\u00020\u0007HÆ\u0003J\t\u00107\u001a\u00020\nHÆ\u0003J\t\u00108\u001a\u00020\nHÆ\u0003J\t\u00109\u001a\u00020\nHÆ\u0003J\t\u0010:\u001a\u00020\nHÆ\u0003J\t\u0010;\u001a\u00020\nHÆ\u0003J\u008b\u0001\u0010<\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\u00072\b\b\u0002\u0010\t\u001a\u00020\n2\b\b\u0002\u0010\u000b\u001a\u00020\n2\b\b\u0002\u0010\f\u001a\u00020\n2\b\b\u0002\u0010\r\u001a\u00020\n2\b\b\u0002\u0010\u000e\u001a\u00020\n2\b\b\u0002\u0010\u000f\u001a\u00020\n2\b\b\u0002\u0010\u0010\u001a\u00020\n2\b\b\u0002\u0010\u0011\u001a\u00020\n2\b\b\u0002\u0010\u0012\u001a\u00020\nHÆ\u0001J\u0013\u0010=\u001a\u00020>2\b\u0010?\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010@\u001a\u00020\u0007HÖ\u0001J\t\u0010A\u001a\u00020BHÖ\u0001R\u001a\u0010\u0012\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0014\u0010\u0015\"\u0004\b\u0016\u0010\u0017R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u001bR\u0011\u0010\b\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u001bR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u001eR\u001a\u0010\u0011\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001f\u0010\u0015\"\u0004\b \u0010\u0017R\u001a\u0010\u000e\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b!\u0010\u0015\"\u0004\b\"\u0010\u0017R\u001a\u0010\u000f\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b#\u0010\u0015\"\u0004\b$\u0010\u0017R\u001a\u0010\u0010\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b%\u0010\u0015\"\u0004\b&\u0010\u0017R\u001a\u0010\f\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b'\u0010\u0015\"\u0004\b(\u0010\u0017R\u001a\u0010\r\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b)\u0010\u0015\"\u0004\b*\u0010\u0017R\u001a\u0010\t\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b+\u0010\u0015\"\u0004\b,\u0010\u0017R\u001a\u0010\u000b\u001a\u00020\nX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b-\u0010\u0015\"\u0004\b.\u0010\u0017¨\u0006C"}, d2 = {"Lcom/weatherstartv/FallingLettersView$P;", "", "ch", "", "mat", "Lcom/weatherstartv/FallingLettersView$Material;", "colorA", "", "colorB", "x", "", "y", "vx", "vy", "rot", "rotV", "scale", "phase", "alpha", "(CLcom/weatherstartv/FallingLettersView$Material;IIFFFFFFFFF)V", "getAlpha", "()F", "setAlpha", "(F)V", "getCh", "()C", "getColorA", "()I", "getColorB", "getMat", "()Lcom/weatherstartv/FallingLettersView$Material;", "getPhase", "setPhase", "getRot", "setRot", "getRotV", "setRotV", "getScale", "setScale", "getVx", "setVx", "getVy", "setVy", "getX", "setX", "getY", "setY", "component1", "component10", "component11", "component12", "component13", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "equals", "", "other", "hashCode", "toString", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final /* data */ class P {
        private float alpha;
        private final char ch;
        private final int colorA;
        private final int colorB;
        private final Material mat;
        private float phase;
        private float rot;
        private float rotV;
        private float scale;
        private float vx;
        private float vy;
        private float x;
        private float y;

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final char getCh() {
            return this.ch;
        }

        /* JADX INFO: renamed from: component10, reason: from getter */
        public final float getRotV() {
            return this.rotV;
        }

        /* JADX INFO: renamed from: component11, reason: from getter */
        public final float getScale() {
            return this.scale;
        }

        /* JADX INFO: renamed from: component12, reason: from getter */
        public final float getPhase() {
            return this.phase;
        }

        /* JADX INFO: renamed from: component13, reason: from getter */
        public final float getAlpha() {
            return this.alpha;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final Material getMat() {
            return this.mat;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final int getColorA() {
            return this.colorA;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final int getColorB() {
            return this.colorB;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final float getX() {
            return this.x;
        }

        /* JADX INFO: renamed from: component6, reason: from getter */
        public final float getY() {
            return this.y;
        }

        /* JADX INFO: renamed from: component7, reason: from getter */
        public final float getVx() {
            return this.vx;
        }

        /* JADX INFO: renamed from: component8, reason: from getter */
        public final float getVy() {
            return this.vy;
        }

        /* JADX INFO: renamed from: component9, reason: from getter */
        public final float getRot() {
            return this.rot;
        }

        public final P copy(char ch, Material mat, int colorA, int colorB, float x, float y, float vx, float vy, float rot, float rotV, float scale, float phase, float alpha) {
            Intrinsics.checkNotNullParameter(mat, "mat");
            return new P(ch, mat, colorA, colorB, x, y, vx, vy, rot, rotV, scale, phase, alpha);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof P)) {
                return false;
            }
            P p = (P) other;
            return this.ch == p.ch && this.mat == p.mat && this.colorA == p.colorA && this.colorB == p.colorB && Float.compare(this.x, p.x) == 0 && Float.compare(this.y, p.y) == 0 && Float.compare(this.vx, p.vx) == 0 && Float.compare(this.vy, p.vy) == 0 && Float.compare(this.rot, p.rot) == 0 && Float.compare(this.rotV, p.rotV) == 0 && Float.compare(this.scale, p.scale) == 0 && Float.compare(this.phase, p.phase) == 0 && Float.compare(this.alpha, p.alpha) == 0;
        }

        public final float getAlpha() {
            return this.alpha;
        }

        public final char getCh() {
            return this.ch;
        }

        public final int getColorA() {
            return this.colorA;
        }

        public final int getColorB() {
            return this.colorB;
        }

        public final Material getMat() {
            return this.mat;
        }

        public final float getPhase() {
            return this.phase;
        }

        public final float getRot() {
            return this.rot;
        }

        public final float getRotV() {
            return this.rotV;
        }

        public final float getScale() {
            return this.scale;
        }

        public final float getVx() {
            return this.vx;
        }

        public final float getVy() {
            return this.vy;
        }

        public final float getX() {
            return this.x;
        }

        public final float getY() {
            return this.y;
        }

        public int hashCode() {
            return (((((((((((((((((((((((this.ch * 31) + this.mat.hashCode()) * 31) + this.colorA) * 31) + this.colorB) * 31) + Float.floatToIntBits(this.x)) * 31) + Float.floatToIntBits(this.y)) * 31) + Float.floatToIntBits(this.vx)) * 31) + Float.floatToIntBits(this.vy)) * 31) + Float.floatToIntBits(this.rot)) * 31) + Float.floatToIntBits(this.rotV)) * 31) + Float.floatToIntBits(this.scale)) * 31) + Float.floatToIntBits(this.phase)) * 31) + Float.floatToIntBits(this.alpha);
        }

        public final void setAlpha(float f) {
            this.alpha = f;
        }

        public final void setPhase(float f) {
            this.phase = f;
        }

        public final void setRot(float f) {
            this.rot = f;
        }

        public final void setRotV(float f) {
            this.rotV = f;
        }

        public final void setScale(float f) {
            this.scale = f;
        }

        public final void setVx(float f) {
            this.vx = f;
        }

        public final void setVy(float f) {
            this.vy = f;
        }

        public final void setX(float f) {
            this.x = f;
        }

        public final void setY(float f) {
            this.y = f;
        }

        public String toString() {
            return "P(ch=" + this.ch + ", mat=" + this.mat + ", colorA=" + this.colorA + ", colorB=" + this.colorB + ", x=" + this.x + ", y=" + this.y + ", vx=" + this.vx + ", vy=" + this.vy + ", rot=" + this.rot + ", rotV=" + this.rotV + ", scale=" + this.scale + ", phase=" + this.phase + ", alpha=" + this.alpha + ')';
        }

        public P(char c, Material mat, int i, int i2, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9) {
            Intrinsics.checkNotNullParameter(mat, "mat");
            this.ch = c;
            this.mat = mat;
            this.colorA = i;
            this.colorB = i2;
            this.x = f;
            this.y = f2;
            this.vx = f3;
            this.vy = f4;
            this.rot = f5;
            this.rotV = f6;
            this.scale = f7;
            this.phase = f8;
            this.alpha = f9;
        }

        public /* synthetic */ P(char c, Material material, int i, int i2, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, int i3, DefaultConstructorMarker defaultConstructorMarker) {
            this(c, material, i, i2, f, f2, f3, f4, f5, f6, f7, f8, (i3 & 4096) != 0 ? 0.0f : f9);
        }
    }

    public final void start() {
        this.running = true;
        this.lastMs = SystemClock.uptimeMillis();
        this.particles.clear();
        this.spawnAcc = 0.0f;
        StringBuilder sb = new StringBuilder("start() w=");
        sb.append(getWidth());
        sb.append(" h=");
        sb.append(getHeight());
        sb.append(" — ");
        sb.append(getWidth() > 0 ? "SPAWNING" : "DEFERRED");
        Log.d("FallingLetters", sb.toString());
        postInvalidateOnAnimation();
    }

    public final void stop() {
        this.running = false;
        this.particles.clear();
        invalidate();
    }

    private final void spawn() {
        if (getWidth() == 0 || getHeight() == 0) {
            return;
        }
        List<Material> list = this.POOL;
        Random.Companion companion = rng;
        Material material = list.get(companion.nextInt(list.size()));
        List<Character> list2 = this.CHARS;
        char cCharValue = list2.get(companion.nextInt(list2.size())).charValue();
        Pair<Integer, Integer> pairMaterialColors = materialColors(material);
        this.particles.add(new P(cCharValue, material, pairMaterialColors.component1().intValue(), pairMaterialColors.component2().intValue(), getWidth() * companion.nextFloat(), material.getRisesUp() ? getHeight() + 60.0f : -70.0f, 50.0f * (companion.nextFloat() - 0.5f), material.getRisesUp() ? (-30.0f) - (companion.nextFloat() * 30.0f) : (companion.nextFloat() * 35.0f) + 15.0f, 360.0f * companion.nextFloat(), (companion.nextBoolean() ? 1.0f : -1.0f) * companion.nextFloat() * material.getMaxRotDeg(), material.getMinScale() + (companion.nextFloat() * (material.getMaxScale() - material.getMinScale())), companion.nextFloat() * TAU, 0.0f, 4096, null));
    }

    private final Pair<Integer, Integer> materialColors(Material mat) {
        switch (WhenMappings.$EnumSwitchMapping$0[mat.ordinal()]) {
            case 1:
                return TuplesKt.to(Integer.valueOf(Color.rgb(165, 58, 38)), Integer.valueOf(Color.rgb(200, 180, 155)));
            case 2:
                return TuplesKt.to(Integer.valueOf(Color.rgb(145, 88, 42)), Integer.valueOf(Color.rgb(100, 58, 20)));
            case 3:
                return TuplesKt.to(Integer.valueOf(Color.rgb(180, 185, 195)), Integer.valueOf(Color.rgb(240, 242, 248)));
            case 4:
                return TuplesKt.to(Integer.valueOf(Color.rgb(248, 244, 230)), Integer.valueOf(Color.rgb(215, 210, 195)));
            case 5:
                return TuplesKt.to(Integer.valueOf(leafColor()), Integer.valueOf(Color.rgb(30, 90, 20)));
            case 6:
                return TuplesKt.to(Integer.valueOf(Color.rgb(252, 248, 230)), Integer.valueOf(Color.rgb(140, 155, 210)));
            case 7:
                return TuplesKt.to(-1, Integer.valueOf(Color.rgb(180, 220, 248)));
            case 8:
                return TuplesKt.to(Integer.valueOf(Color.argb(180, 180, 225, 255)), -1);
            default:
                throw new NoWhenBranchMatchedException();
        }
    }

    private final int leafColor() {
        return ((Number) CollectionsKt.listOf((Object[]) new Integer[]{Integer.valueOf(Color.rgb(55, 148, 55)), Integer.valueOf(Color.rgb(185, 102, 22)), Integer.valueOf(Color.rgb(220, 145, 28)), Integer.valueOf(Color.rgb(200, 68, 30))}).get(rng.nextInt(4))).intValue();
    }

    /* JADX WARN: Code duplicated, block: B:34:0x0179  */
    /* JADX WARN: Code duplicated, block: B:43:0x0184 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:45:0x0039 A[SYNTHETIC] */
    private final void update(float dt) {
        float fMin;
        this.spawnAcc += SPAWN_RATE * dt;
        while (this.spawnAcc >= 1.0f && this.particles.size() < 38) {
            this.spawnAcc -= 1.0f;
            spawn();
        }
        float width = getWidth();
        float height = getHeight();
        Iterator<P> it = this.particles.iterator();
        Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
        while (it.hasNext()) {
            P next = it.next();
            Intrinsics.checkNotNullExpressionValue(next, "next(...)");
            P p = next;
            Material mat = p.getMat();
            p.setVy(p.getVy() + (mat.getGravity() * BASE_G * (mat.getRisesUp() ? -1.0f : 1.0f) * dt));
            p.setVy(p.getVy() * RangesKt.coerceAtLeast(1.0f - (mat.getVDrag() * dt), 0.0f));
            p.setPhase(p.getPhase() + (mat.getDriftHz() * TAU * dt));
            p.setVx(p.getVx() + (((float) Math.sin(p.getPhase())) * mat.getDriftAmp() * dt));
            p.setVx(p.getVx() * RangesKt.coerceAtLeast(1.0f - (mat.getHDrag() * dt), 0.0f));
            if ((p.getX() < -20.0f || p.getX() > 20.0f + width) && mat.getDriftAmp() > 0.0f) {
                p.setVx((-p.getVx()) * 0.6f);
            }
            p.setX(p.getX() + (p.getVx() * dt));
            p.setY(p.getY() + (p.getVy() * dt));
            p.setRot(p.getRot() + (p.getRotV() * dt));
            p.setRotV(p.getRotV() * RangesKt.coerceAtLeast(1.0f - (mat.getRotDamp() * dt), 0.0f));
            if (mat.getRisesUp()) {
                fMin = Math.min(height - p.getY(), p.getY() + BASE_TS);
            } else {
                fMin = Math.min(p.getY() + BASE_TS, height - p.getY());
            }
            p.setAlpha(RangesKt.coerceIn(fMin / BASE_TS, 0.0f, 1.0f));
            if (mat.getRisesUp()) {
                if (p.getY() >= -100.0f) {
                    if (p.getAlpha() < 0.01f) {
                    }
                }
            } else if (p.getY() <= 100.0f + height) {
                if (p.getAlpha() < 0.01f) {
                }
            }
            it.remove();
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        if (this.running) {
            long jUptimeMillis = SystemClock.uptimeMillis();
            float fCoerceAtMost = RangesKt.coerceAtMost((jUptimeMillis - this.lastMs) / 1000.0f, 0.05f);
            this.lastMs = jUptimeMillis;
            update(fCoerceAtMost);
            float f = getResources().getDisplayMetrics().density;
            float f2 = f * BASE_TS;
            this.stroke.setTextSize(f2);
            this.stroke.setStrokeWidth(0.8f * f);
            int i = 1;
            this.stroke.setTypeface(Typeface.create(Typeface.MONOSPACE, 1));
            this.stroke.setTextAlign(Paint.Align.CENTER);
            for (P p : this.particles) {
                if (p.getAlpha() >= 0.02f) {
                    String strValueOf = String.valueOf(p.getCh());
                    this.mask.setTextSize(f2);
                    this.mask.getTextBounds(strValueOf, 0, i, this.tmpRect);
                    float f3 = this.tmpRect.left;
                    float f4 = this.tmpRect.top;
                    float fWidth = this.tmpRect.width();
                    float fHeight = this.tmpRect.height();
                    if (fWidth >= 1.0f && fHeight >= 1.0f) {
                        canvas.save();
                        canvas.translate(p.getX(), p.getY());
                        canvas.rotate(p.getRot());
                        canvas.scale(p.getScale(), p.getScale());
                        this.shadow.setTextSize(f2);
                        this.shadow.setColor(Color.argb((int) (p.getAlpha() * 90), 0, 0, 0));
                        float f5 = SPAWN_RATE * f;
                        canvas.drawText(strValueOf, f5, f5, this.shadow);
                        this.tmpRectF.set(f3 - 2.0f, f4 - 2.0f, f3 + fWidth + 2.0f, f4 + fHeight + 2.0f);
                        int iSaveLayer = canvas.saveLayer(this.tmpRectF, null);
                        Intrinsics.checkNotNull(p);
                        drawTexture(canvas, p, f3, f4, fWidth, fHeight, f);
                        this.mask.setXfermode(DST_IN);
                        this.mask.setAlpha((int) (p.getAlpha() * 255));
                        canvas.drawText(strValueOf, 0.0f, 0.0f, this.mask);
                        this.mask.setXfermode(null);
                        this.mask.setAlpha(255);
                        canvas.restoreToCount(iSaveLayer);
                        this.stroke.setColor(Color.argb((int) (p.getAlpha() * 55), 0, 0, 0));
                        canvas.drawText(strValueOf, 0.0f, 0.0f, this.stroke);
                        canvas.restore();
                        i = 1;
                    }
                }
            }
            postInvalidateOnAnimation();
        }
    }

    private final void drawTexture(Canvas canvas, P p, float bx, float by, float bw, float bh, float dp) {
        switch (WhenMappings.$EnumSwitchMapping$0[p.getMat().ordinal()]) {
            case 1:
                texBrick(canvas, p, bx, by, bw, bh, dp);
                break;
            case 2:
                texWood(canvas, p, bx, by, bw, bh, dp);
                break;
            case 3:
                texMetal(canvas, p, bx, by, bw, bh, dp);
                break;
            case 4:
                texFeather(canvas, p, bx, by, bw, bh, dp);
                break;
            case 5:
                texLeaf(canvas, p, bx, by, bw, bh, dp);
                break;
            case 6:
                texPaper(canvas, p, bx, by, bw, bh, dp);
                break;
            case 7:
                texSnow(canvas, p, bx, by, bw, bh, dp);
                break;
            case 8:
                texBubble(canvas, p, bx, by, bw, bh, dp);
                break;
        }
    }

    private final void texBrick(Canvas canvas, P p, float bx, float by, float bw, float bh, float dp) {
        float f = bx + bw;
        float f2 = by + bh;
        this.fill.setShader(new LinearGradient(bx, by, f, f2, p.getColorA(), darken(p.getColorA(), 0.7f), Shader.TileMode.CLAMP));
        this.fill.setAlpha((int) (p.getAlpha() * 255));
        canvas.drawRect(bx, by, f, f2, this.fill);
        this.fill.setShader(null);
        this.fill.setColor(Color.argb((int) (p.getAlpha() * 60), 255, 180, 140));
        canvas.drawRect(bx, by, bx + (0.45f * bw), f2, this.fill);
        this.stroke.setColor(Color.argb((int) (p.getAlpha() * 130), 205, 190, 168));
        this.stroke.setStrokeWidth(1.8f * dp);
        float f3 = bh / 2.5f;
        for (float f4 = by + f3; f4 < f2; f4 += f3) {
            canvas.drawLine(bx, f4, f, f4, this.stroke);
        }
        float f5 = bw / 1.6f;
        for (float f6 = bx + f5; f6 < f; f6 += f5) {
            canvas.drawLine(f6, by, f6, f2, this.stroke);
        }
    }

    private final void texWood(Canvas canvas, P p, float bx, float by, float bw, float bh, float dp) {
        float f = bx + bw;
        this.fill.setShader(new LinearGradient(bx, by, f, by, p.getColorA(), p.getColorB(), Shader.TileMode.CLAMP));
        this.fill.setAlpha((int) (p.getAlpha() * 255));
        canvas.drawRect(bx, by, f, by + bh, this.fill);
        this.fill.setShader(null);
        this.stroke.setStrokeWidth(0.7f * dp);
        int i = 0;
        while (true) {
            float f2 = by + ((i / 7) * bh);
            this.stroke.setColor(Color.argb((int) (p.getAlpha() * 55), 70, 38, 10));
            float f3 = f2 + (0.04f * bh);
            canvas.drawLine(bx, f2, f, f3, this.stroke);
            this.stroke.setColor(Color.argb((int) (p.getAlpha() * 35), 210, 165, 95));
            canvas.drawLine(bx, f2 + dp, f, f3 + dp, this.stroke);
            if (i == 7) {
                return;
            } else {
                i++;
            }
        }
    }

    private final void texMetal(Canvas canvas, P p, float bx, float by, float bw, float bh, float dp) {
        float f = bx + bw;
        this.fill.setShader(new LinearGradient(bx, by, f, by, new int[]{Color.rgb(95, 98, AppCompatDelegate.FEATURE_SUPPORT_ACTION_BAR), Color.rgb(205, 210, 220), Color.rgb(155, 160, 170), Color.rgb(232, 235, 242), Color.rgb(115, 118, 128)}, new float[]{0.0f, 0.22f, 0.5f, 0.76f, 1.0f}, Shader.TileMode.CLAMP));
        this.fill.setAlpha((int) (p.getAlpha() * 255));
        float f2 = by + bh;
        canvas.drawRect(bx, by, f, f2, this.fill);
        this.fill.setShader(null);
        this.fill.setColor(Color.argb((int) (p.getAlpha() * 110), 255, 255, 255));
        canvas.drawRect(bx + (0.28f * bw), by, bx + (0.36f * bw), f2, this.fill);
        this.stroke.setStrokeWidth(0.4f * dp);
        this.stroke.setColor(Color.argb((int) (p.getAlpha() * 28), 140, 142, 152));
        int i = 0;
        while (true) {
            float f3 = by + ((i * bh) / 10);
            canvas.drawLine(bx, f3, f, f3, this.stroke);
            if (i == 10) {
                return;
            } else {
                i++;
            }
        }
    }

    private final void texFeather(Canvas canvas, P p, float bx, float by, float bw, float bh, float dp) {
        float f = bx + (bw / 2.0f);
        this.fill.setShader(new RadialGradient(f, by + (bh / 2.0f), Math.max(bw, bh) * 0.65f, new int[]{-1, p.getColorA(), p.getColorB()}, new float[]{0.0f, 0.55f, 1.0f}, Shader.TileMode.CLAMP));
        this.fill.setAlpha((int) (p.getAlpha() * 255));
        float f2 = bx + bw;
        float f3 = by + bh;
        canvas.drawRect(bx, by, f2, f3, this.fill);
        this.fill.setShader(null);
        this.stroke.setColor(Color.argb((int) (p.getAlpha() * 90), 195, 185, 165));
        this.stroke.setStrokeWidth(0.9f * dp);
        canvas.drawLine(f, by, f, f3, this.stroke);
        this.stroke.setStrokeWidth(0.45f * dp);
        this.stroke.setColor(Color.argb((int) (p.getAlpha() * 55), 190, 182, 162));
        int i = 0;
        while (true) {
            float f4 = by + ((i / 10) * bh);
            float f5 = f4 - (0.1f * bh);
            canvas.drawLine(f, f4, bx, f5, this.stroke);
            canvas.drawLine(f, f4, f2, f5, this.stroke);
            if (i == 10) {
                return;
            } else {
                i++;
            }
        }
    }

    private final void texLeaf(Canvas canvas, P p, float bx, float by, float bw, float bh, float dp) {
        float f = bx + (bw / 2.0f);
        float f2 = bx + bw;
        float f3 = by + bh;
        this.fill.setShader(new LinearGradient(bx, by, f2, f3, p.getColorA(), darken(p.getColorA(), 0.75f), Shader.TileMode.CLAMP));
        this.fill.setAlpha((int) (p.getAlpha() * 255));
        canvas.drawRect(bx, by, f2, f3, this.fill);
        this.fill.setShader(null);
        this.stroke.setColor(Color.argb((int) (p.getAlpha() * 110), 0, 70, 10));
        this.stroke.setStrokeWidth(1.2f * dp);
        canvas.drawLine(f, by, f, f3, this.stroke);
        this.stroke.setStrokeWidth(0.6f * dp);
        this.stroke.setColor(Color.argb((int) (p.getAlpha() * 80), 0, 60, 10));
        for (int i = 1; i < 6; i++) {
            float f4 = by + ((i / 6.0f) * bh);
            float f5 = f4 - (0.13f * bh);
            canvas.drawLine(f, f4, bx, f5, this.stroke);
            canvas.drawLine(f, f4, f2, f5, this.stroke);
        }
    }

    private final void texPaper(Canvas canvas, P p, float bx, float by, float bw, float bh, float dp) {
        float f = by + bh;
        this.fill.setShader(new LinearGradient(bx, by, bx, f, p.getColorA(), darken(p.getColorA(), 0.94f), Shader.TileMode.CLAMP));
        this.fill.setAlpha((int) (p.getAlpha() * 255));
        float f2 = bx + bw;
        canvas.drawRect(bx, by, f2, f, this.fill);
        this.fill.setShader(null);
        this.stroke.setStrokeWidth(0.5f * dp);
        this.stroke.setColor(Color.argb((int) (p.getAlpha() * 55), Color.red(p.getColorB()), Color.green(p.getColorB()), Color.blue(p.getColorB())));
        float f3 = bh / 4.5f;
        for (float f4 = by + f3; f4 < f - 1.0f; f4 += f3) {
            canvas.drawLine(bx, f4, f2, f4, this.stroke);
        }
        this.stroke.setColor(Color.argb((int) (p.getAlpha() * 75), 220, 95, 95));
        float f5 = bx + (0.22f * bw);
        canvas.drawLine(f5, by, f5, f, this.stroke);
    }

    private final void texSnow(Canvas canvas, P p, float bx, float by, float bw, float bh, float dp) {
        float f = bx + (bw / 2.0f);
        float f2 = by + (bh / 2.0f);
        this.fill.setShader(new RadialGradient(f, f2, Math.max(bw, bh) * 0.6f, new int[]{-1, p.getColorB(), Color.rgb(135, 195, 238)}, new float[]{0.0f, 0.5f, 1.0f}, Shader.TileMode.CLAMP));
        this.fill.setAlpha((int) (p.getAlpha() * 255));
        canvas.drawRect(bx, by, bx + bw, by + bh, this.fill);
        this.fill.setShader(null);
        this.stroke.setColor(Color.argb((int) (p.getAlpha() * 95), 90, 155, 215));
        this.stroke.setStrokeWidth(0.8f * dp);
        float fMin = Math.min(bw, bh) * 0.48f;
        for (int i = 0; i < 6; i++) {
            double radians = Math.toRadians(((double) i) * 60.0d);
            double d = fMin;
            canvas.drawLine(f, f2, (float) (((double) f) + (Math.cos(radians) * d)), (float) (((double) f2) + (d * Math.sin(radians))), this.stroke);
        }
    }

    private final void texBubble(Canvas canvas, P p, float bx, float by, float bw, float bh, float dp) {
        float fMax = Math.max(bw, bh) * 0.55f;
        float f = fMax * 0.28f;
        this.fill.setShader(new RadialGradient((bx + (bw / 2.0f)) - f, (by + (bh / 2.0f)) - f, fMax, new int[]{Color.argb(200, 210, 240, 255), Color.argb(90, 100, 175, 255), Color.argb(35, 0, 95, 200)}, new float[]{0.0f, 0.5f, 1.0f}, Shader.TileMode.CLAMP));
        this.fill.setAlpha((int) (p.getAlpha() * 210));
        float f2 = bx + bw;
        float f3 = by + bh;
        canvas.drawRect(bx, by, f2, f3, this.fill);
        this.fill.setShader(null);
        this.stroke.setColor(Color.argb((int) (p.getAlpha() * 155), 255, 255, 255));
        this.stroke.setStrokeWidth(0.9f * dp);
        canvas.drawOval(new RectF(bx + 2.0f, by + 2.0f, f2 - 2.0f, f3 - 2.0f), this.stroke);
        this.fill.setColor(Color.argb((int) (p.getAlpha() * 200), 255, 255, 255));
        float f4 = bx + (bw * 0.28f);
        float f5 = by + (0.22f * bh);
        canvas.drawOval(new RectF(f4, f5, (0.18f * bw) + f4, (0.1f * bh) + f5), this.fill);
    }

    private final int darken(int color, float factor) {
        return Color.rgb(RangesKt.coerceIn((int) (Color.red(color) * factor), 0, 255), RangesKt.coerceIn((int) (Color.green(color) * factor), 0, 255), RangesKt.coerceIn((int) (Color.blue(color) * factor), 0, 255));
    }
}
