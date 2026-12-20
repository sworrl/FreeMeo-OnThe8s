package com.weatherstartv;

import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.Log;
import androidx.core.view.ViewCompat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: PhotoComposer.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000~\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\"\n\u0002\b\u0019\bÆ\u0002\u0018\u00002\u00020\u0001:\u0001KB\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001c\u0010\u0013\u001a\u0004\u0018\u00010\u00062\b\u0010\u0014\u001a\u0004\u0018\u00010\u00062\b\b\u0002\u0010\u0015\u001a\u00020\u0006J2\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001d2\b\u0010\u001e\u001a\u0004\u0018\u00010\u001f2\b\b\u0002\u0010 \u001a\u00020!JB\u0010\"\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u00192\u0006\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020$2\u0006\u0010&\u001a\u00020'2\u0006\u0010(\u001a\u00020\u00072\b\b\u0002\u0010)\u001a\u00020\u00072\b\b\u0002\u0010*\u001a\u00020\u0007J\"\u0010+\u001a\u00020\u00122\u0006\u0010,\u001a\u00020-2\u0006\u0010.\u001a\u00020$2\b\b\u0002\u0010)\u001a\u00020\u0007H\u0002J\u0012\u0010/\u001a\u0004\u0018\u0001002\b\u0010\u0014\u001a\u0004\u0018\u00010\u0006J\u001e\u00101\u001a\u0004\u0018\u00010\u001b2\u0006\u0010,\u001a\u00020-2\f\u00102\u001a\b\u0012\u0004\u0012\u00020\u000603J\u0010\u00104\u001a\u0004\u0018\u00010\u001b2\u0006\u0010,\u001a\u00020-J\u0010\u00105\u001a\u0004\u0018\u00010\u001b2\u0006\u0010,\u001a\u00020-J\u0018\u00106\u001a\u0004\u0018\u00010\u001b2\u0006\u00107\u001a\u00020\u00062\u0006\u0010,\u001a\u00020-J\u0010\u00108\u001a\u0004\u0018\u00010\u001b2\u0006\u0010,\u001a\u00020-J\u0010\u00109\u001a\u0004\u0018\u00010\u001b2\u0006\u0010,\u001a\u00020-J\u000e\u0010:\u001a\u00020\u00062\u0006\u0010;\u001a\u000200J>\u0010<\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u00192\u0006\u0010=\u001a\u00020\u001d2\b\b\u0002\u0010>\u001a\u00020$2\b\b\u0002\u0010?\u001a\u00020$2\b\b\u0002\u0010@\u001a\u00020$2\b\b\u0002\u0010A\u001a\u00020\u0007J6\u0010B\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u00192\u0006\u0010C\u001a\u00020$2\u0006\u0010D\u001a\u00020$2\u0006\u0010E\u001a\u00020$2\u0006\u0010F\u001a\u00020$2\u0006\u0010&\u001a\u00020'J\u001c\u0010G\u001a\u0010\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u0007\u0018\u00010\u00052\u0006\u0010,\u001a\u00020-J \u0010H\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u00192\u0006\u0010=\u001a\u00020\u001d2\b\b\u0002\u0010I\u001a\u00020\u0007J\u0012\u0010J\u001a\u0004\u0018\u00010\u00062\b\u0010\u0014\u001a\u0004\u0018\u00010\u0006R#\u0010\u0003\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00070\u00050\u0004¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u000e\u0010\n\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u001b\u0010\u000b\u001a\u00020\f8FX\u0086\u0084\u0002¢\u0006\f\n\u0004\b\u000f\u0010\u0010\u001a\u0004\b\r\u0010\u000eR\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006L"}, d2 = {"Lcom/weatherstartv/PhotoComposer;", "", "()V", "MODES", "", "Lkotlin/Pair;", "", "", "getMODES", "()Ljava/util/List;", "TAG", "filmTone", "Landroid/graphics/ColorMatrixColorFilter;", "getFilmTone", "()Landroid/graphics/ColorMatrixColorFilter;", "filmTone$delegate", "Lkotlin/Lazy;", "paint", "Landroid/graphics/Paint;", "dateLabel", "raw", "fmt", "drawPhoto", "", "canvas", "Landroid/graphics/Canvas;", "bmp", "Landroid/graphics/Bitmap;", "dst", "Landroid/graphics/RectF;", "focus", "", "toned", "", "grain", "w", "", "h", "random", "Ljava/util/Random;", "dots", "color", "alphaMax", "handPaint", "input", "Lcom/weatherstartv/PhotoComposer$Input;", "size", "parseExif", "Ljava/util/Calendar;", "render", "enabled", "", "renderCalendar", "renderGalleryWall", "renderMode", "mode", "renderScrapbook", "renderThenNow", "season", "c", "shadow", "rect", "blur", "dx", "dy", "alpha", "tape", "x", "y", "len", "angle", "thenNowPair", "vignette", "strength", "yearsAgoToday", "Input", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PhotoComposer {
    private static final String TAG = "PhotoComposer";
    public static final PhotoComposer INSTANCE = new PhotoComposer();
    private static final List<Pair<String, Integer>> MODES = CollectionsKt.listOf((Object[]) new Pair[]{TuplesKt.to("collage", 2), TuplesKt.to("polaroid", 2), TuplesKt.to("gallery", 2), TuplesKt.to("scrapbook", 1), TuplesKt.to("booth", 1), TuplesKt.to("film", 1), TuplesKt.to("magazine", 1), TuplesKt.to("calendar", 1), TuplesKt.to("pip", 1), TuplesKt.to("thennow", 2)});
    private static final Paint paint = new Paint(3);

    /* JADX INFO: renamed from: filmTone$delegate, reason: from kotlin metadata */
    private static final Lazy filmTone = LazyKt.lazy(new Function0<ColorMatrixColorFilter>() { // from class: com.weatherstartv.PhotoComposer$filmTone$2
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // kotlin.jvm.functions.Function0
        public final ColorMatrixColorFilter invoke() {
            ColorMatrix colorMatrix = new ColorMatrix();
            colorMatrix.setSaturation(0.82f);
            colorMatrix.postConcat(new ColorMatrix(new float[]{1.04f, 0.0f, 0.0f, 0.0f, 10.0f, 0.0f, 1.0f, 0.0f, 0.0f, 6.0f, 0.0f, 0.0f, 0.92f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f}));
            return new ColorMatrixColorFilter(colorMatrix);
        }
    });

    public final List<Pair<String, Integer>> getMODES() {
        return MODES;
    }

    private PhotoComposer() {
    }

    /* JADX INFO: compiled from: PhotoComposer.kt */
    @Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0015\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001BW\u0012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u000e\u0010\b\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\t0\u0003\u0012\u000e\u0010\n\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u000b0\u0003\u0012\b\u0010\f\u001a\u0004\u0018\u00010\r\u0012\b\b\u0002\u0010\u000e\u001a\u00020\u000f¢\u0006\u0002\u0010\u0010J\u000f\u0010\u001c\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003HÆ\u0003J\t\u0010\u001d\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001e\u001a\u00020\u0006HÆ\u0003J\u0011\u0010\u001f\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\t0\u0003HÆ\u0003J\u0011\u0010 \u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u000b0\u0003HÆ\u0003J\u000b\u0010!\u001a\u0004\u0018\u00010\rHÆ\u0003J\t\u0010\"\u001a\u00020\u000fHÆ\u0003Jg\u0010#\u001a\u00020\u00002\u000e\b\u0002\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u00062\u0010\b\u0002\u0010\b\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\t0\u00032\u0010\b\u0002\u0010\n\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u000b0\u00032\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\r2\b\b\u0002\u0010\u000e\u001a\u00020\u000fHÆ\u0001J\u0013\u0010$\u001a\u00020%2\b\u0010&\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010'\u001a\u00020\u0006HÖ\u0001J\t\u0010(\u001a\u00020\u000bHÖ\u0001R\u0019\u0010\n\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u000b0\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0019\u0010\b\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\t0\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0012R\u0013\u0010\f\u001a\u0004\u0018\u00010\r¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0017\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0012R\u0011\u0010\u000e\u001a\u00020\u000f¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u001aR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0017¨\u0006)"}, d2 = {"Lcom/weatherstartv/PhotoComposer$Input;", "", "photos", "", "Landroid/graphics/Bitmap;", "width", "", "height", "focus", "", "dates", "", "handwriting", "Landroid/graphics/Typeface;", "random", "Ljava/util/Random;", "(Ljava/util/List;IILjava/util/List;Ljava/util/List;Landroid/graphics/Typeface;Ljava/util/Random;)V", "getDates", "()Ljava/util/List;", "getFocus", "getHandwriting", "()Landroid/graphics/Typeface;", "getHeight", "()I", "getPhotos", "getRandom", "()Ljava/util/Random;", "getWidth", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "copy", "equals", "", "other", "hashCode", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class Input {
        private final List<String> dates;
        private final List<float[]> focus;
        private final Typeface handwriting;
        private final int height;
        private final List<Bitmap> photos;
        private final Random random;
        private final int width;

        /* JADX WARN: Multi-variable type inference failed */
        public static /* synthetic */ Input copy$default(Input input, List list, int i, int i2, List list2, List list3, Typeface typeface, Random random, int i3, Object obj) {
            if ((i3 & 1) != 0) {
                list = input.photos;
            }
            if ((i3 & 2) != 0) {
                i = input.width;
            }
            int i4 = i;
            if ((i3 & 4) != 0) {
                i2 = input.height;
            }
            int i5 = i2;
            if ((i3 & 8) != 0) {
                list2 = input.focus;
            }
            List list4 = list2;
            if ((i3 & 16) != 0) {
                list3 = input.dates;
            }
            List list5 = list3;
            if ((i3 & 32) != 0) {
                typeface = input.handwriting;
            }
            Typeface typeface2 = typeface;
            if ((i3 & 64) != 0) {
                random = input.random;
            }
            return input.copy(list, i4, i5, list4, list5, typeface2, random);
        }

        public final List<Bitmap> component1() {
            return this.photos;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final int getWidth() {
            return this.width;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final int getHeight() {
            return this.height;
        }

        public final List<float[]> component4() {
            return this.focus;
        }

        public final List<String> component5() {
            return this.dates;
        }

        /* JADX INFO: renamed from: component6, reason: from getter */
        public final Typeface getHandwriting() {
            return this.handwriting;
        }

        /* JADX INFO: renamed from: component7, reason: from getter */
        public final Random getRandom() {
            return this.random;
        }

        public final Input copy(List<Bitmap> photos, int width, int height, List<float[]> focus, List<String> dates, Typeface handwriting, Random random) {
            Intrinsics.checkNotNullParameter(photos, "photos");
            Intrinsics.checkNotNullParameter(focus, "focus");
            Intrinsics.checkNotNullParameter(dates, "dates");
            Intrinsics.checkNotNullParameter(random, "random");
            return new Input(photos, width, height, focus, dates, handwriting, random);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Input)) {
                return false;
            }
            Input input = (Input) other;
            return Intrinsics.areEqual(this.photos, input.photos) && this.width == input.width && this.height == input.height && Intrinsics.areEqual(this.focus, input.focus) && Intrinsics.areEqual(this.dates, input.dates) && Intrinsics.areEqual(this.handwriting, input.handwriting) && Intrinsics.areEqual(this.random, input.random);
        }

        public final List<String> getDates() {
            return this.dates;
        }

        public final List<float[]> getFocus() {
            return this.focus;
        }

        public final Typeface getHandwriting() {
            return this.handwriting;
        }

        public final int getHeight() {
            return this.height;
        }

        public final List<Bitmap> getPhotos() {
            return this.photos;
        }

        public final Random getRandom() {
            return this.random;
        }

        public final int getWidth() {
            return this.width;
        }

        public int hashCode() {
            int iHashCode = ((((((((this.photos.hashCode() * 31) + this.width) * 31) + this.height) * 31) + this.focus.hashCode()) * 31) + this.dates.hashCode()) * 31;
            Typeface typeface = this.handwriting;
            return ((iHashCode + (typeface == null ? 0 : typeface.hashCode())) * 31) + this.random.hashCode();
        }

        public String toString() {
            return "Input(photos=" + this.photos + ", width=" + this.width + ", height=" + this.height + ", focus=" + this.focus + ", dates=" + this.dates + ", handwriting=" + this.handwriting + ", random=" + this.random + ')';
        }

        public Input(List<Bitmap> photos, int i, int i2, List<float[]> focus, List<String> dates, Typeface typeface, Random random) {
            Intrinsics.checkNotNullParameter(photos, "photos");
            Intrinsics.checkNotNullParameter(focus, "focus");
            Intrinsics.checkNotNullParameter(dates, "dates");
            Intrinsics.checkNotNullParameter(random, "random");
            this.photos = photos;
            this.width = i;
            this.height = i2;
            this.focus = focus;
            this.dates = dates;
            this.handwriting = typeface;
            this.random = random;
        }

        public /* synthetic */ Input(List list, int i, int i2, List list2, List list3, Typeface typeface, Random random, int i3, DefaultConstructorMarker defaultConstructorMarker) {
            this(list, i, i2, list2, list3, typeface, (i3 & 64) != 0 ? new Random() : random);
        }
    }

    public final Bitmap render(Input input, Set<String> enabled) {
        Pair pair;
        Intrinsics.checkNotNullParameter(input, "input");
        Intrinsics.checkNotNullParameter(enabled, "enabled");
        List<Pair<String, Integer>> list = MODES;
        ArrayList arrayList = new ArrayList();
        for (Object obj : list) {
            Pair pair2 = (Pair) obj;
            if (enabled.contains(pair2.getFirst()) && !Intrinsics.areEqual(pair2.getFirst(), "thennow")) {
                arrayList.add(obj);
            }
        }
        List<Pair> mutableList = CollectionsKt.toMutableList((Collection) arrayList);
        if (thenNowPair(input) != null) {
            List list2 = mutableList;
            Iterator<T> it = MODES.iterator();
            do {
                if (!it.hasNext()) {
                    throw new NoSuchElementException("Collection contains no element matching the predicate.");
                }
                pair = (Pair) it.next();
            } while (!Intrinsics.areEqual(pair.getFirst(), "thennow"));
            list2.add(TuplesKt.to("thennow", pair.getSecond()));
        }
        if (mutableList.isEmpty()) {
            return null;
        }
        Iterator it2 = mutableList.iterator();
        int iIntValue = 0;
        while (it2.hasNext()) {
            iIntValue += ((Number) ((Pair) it2.next()).getSecond()).intValue();
        }
        int iNextInt = input.getRandom().nextInt(iIntValue);
        String str = (String) ((Pair) CollectionsKt.last(mutableList)).getFirst();
        for (Pair pair3 : mutableList) {
            String str2 = (String) pair3.component1();
            int iIntValue2 = ((Number) pair3.component2()).intValue();
            if (iNextInt < iIntValue2) {
                str = str2;
                break;
            }
            iNextInt -= iIntValue2;
        }
        Bitmap bitmapRenderMode = renderMode(str, input);
        return bitmapRenderMode == null ? renderMode("collage", input) : bitmapRenderMode;
    }

    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    public final Bitmap renderMode(String mode, Input input) {
        Bitmap bitmapRenderThenNow;
        Intrinsics.checkNotNullParameter(mode, "mode");
        Intrinsics.checkNotNullParameter(input, "input");
        try {
            List<Bitmap> listComponent1 = input.component1();
            int width = input.getWidth();
            int height = input.getHeight();
            List<float[]> listComponent4 = input.component4();
            List<String> listComponent5 = input.component5();
            Typeface handwriting = input.getHandwriting();
            Random random = input.getRandom();
            switch (mode.hashCode()) {
                case -1349661799:
                    if (!mode.equals("thennow")) {
                        return null;
                    }
                    bitmapRenderThenNow = renderThenNow(input);
                    break;
                    break;
                case -196315310:
                    if (!mode.equals("gallery")) {
                        return null;
                    }
                    bitmapRenderThenNow = renderGalleryWall(input);
                    break;
                    break;
                case -178324674:
                    if (!mode.equals("calendar")) {
                        return null;
                    }
                    bitmapRenderThenNow = renderCalendar(input);
                    break;
                    break;
                case -76567660:
                    if (!mode.equals("magazine")) {
                        return null;
                    }
                    bitmapRenderThenNow = FrameoCollageRenderer.INSTANCE.renderMagazine(listComponent1, width, height, random, listComponent4, listComponent5);
                    break;
                    break;
                case 110999:
                    if (!mode.equals("pip")) {
                        return null;
                    }
                    bitmapRenderThenNow = FrameoCollageRenderer.INSTANCE.renderPictureInPicture(listComponent1, width, height, random, listComponent4);
                    break;
                    break;
                case 3143044:
                    if (!mode.equals("film")) {
                        return null;
                    }
                    bitmapRenderThenNow = FrameoCollageRenderer.INSTANCE.renderFilmStrip(listComponent1, width, height, random, listComponent4, listComponent5);
                    break;
                    break;
                case 20394554:
                    if (!mode.equals("scrapbook")) {
                        return null;
                    }
                    bitmapRenderThenNow = renderScrapbook(input);
                    break;
                    break;
                case 93922230:
                    if (!mode.equals("booth")) {
                        return null;
                    }
                    bitmapRenderThenNow = FrameoCollageRenderer.INSTANCE.renderPhotoBooth(listComponent1, width, height, random, listComponent4);
                    break;
                    break;
                case 539958732:
                    if (!mode.equals("polaroid")) {
                        return null;
                    }
                    bitmapRenderThenNow = FrameoCollageRenderer.INSTANCE.renderPolaroid(listComponent1, width, height, random, listComponent4, listComponent5, handwriting);
                    break;
                    break;
                case 949441171:
                    if (!mode.equals("collage")) {
                        return null;
                    }
                    bitmapRenderThenNow = FrameoCollageRenderer.INSTANCE.renderCollage(listComponent1, width, height, random, listComponent4);
                    break;
                    break;
                default:
                    return null;
            }
            return bitmapRenderThenNow;
        } catch (OutOfMemoryError unused) {
            Log.w(TAG, mode + " OOM");
            return null;
        }
    }

    public final Calendar parseExif(String raw) {
        String str = raw;
        if (str == null || StringsKt.isBlank(str) || raw.length() < 10) {
            return null;
        }
        try {
            String strSubstring = raw.substring(0, 10);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
            List listSplit$default = StringsKt.split$default((CharSequence) strSubstring, new String[]{":"}, false, 0, 6, (Object) null);
            if (listSplit$default.size() != 3) {
                return null;
            }
            Calendar calendar = Calendar.getInstance();
            calendar.clear();
            calendar.set(Integer.parseInt((String) listSplit$default.get(0)), Integer.parseInt((String) listSplit$default.get(1)) - 1, Integer.parseInt((String) listSplit$default.get(2)));
            return calendar;
        } catch (Exception unused) {
            return null;
        }
    }

    public static /* synthetic */ String dateLabel$default(PhotoComposer photoComposer, String str, String str2, int i, Object obj) {
        if ((i & 2) != 0) {
            str2 = "MMM d, yyyy";
        }
        return photoComposer.dateLabel(str, str2);
    }

    public final String dateLabel(String raw, String fmt) {
        Intrinsics.checkNotNullParameter(fmt, "fmt");
        Calendar exif = parseExif(raw);
        if (exif != null) {
            return new SimpleDateFormat(fmt, Locale.US).format(exif.getTime());
        }
        return null;
    }

    public final String yearsAgoToday(String raw) {
        int i;
        Calendar exif = parseExif(raw);
        if (exif == null) {
            return null;
        }
        Calendar calendar = Calendar.getInstance();
        if (exif.get(2) != calendar.get(2) || exif.get(5) != calendar.get(5) || (i = calendar.get(1) - exif.get(1)) <= 0) {
            return null;
        }
        if (i == 1) {
            return "1 year ago today";
        }
        return i + " years ago today";
    }

    public final String season(Calendar c) {
        Intrinsics.checkNotNullParameter(c, "c");
        int i = c.get(2);
        if (i != 11) {
            switch (i) {
                case 0:
                case 1:
                    break;
                case 2:
                case 3:
                case 4:
                    return "Spring";
                case 5:
                case 6:
                case 7:
                    return "Summer";
                default:
                    return "Autumn";
            }
        }
        return "Winter";
    }

    public final ColorMatrixColorFilter getFilmTone() {
        return (ColorMatrixColorFilter) filmTone.getValue();
    }

    public static /* synthetic */ void drawPhoto$default(PhotoComposer photoComposer, Canvas canvas, Bitmap bitmap, RectF rectF, float[] fArr, boolean z, int i, Object obj) {
        photoComposer.drawPhoto(canvas, bitmap, rectF, fArr, (i & 16) != 0 ? false : z);
    }

    public final void drawPhoto(Canvas canvas, Bitmap bmp, RectF dst, float[] focus, boolean toned) {
        Paint paint2;
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        Intrinsics.checkNotNullParameter(bmp, "bmp");
        Intrinsics.checkNotNullParameter(dst, "dst");
        Rect rectSmartCropRect$app_release = FrameoCollageRenderer.INSTANCE.smartCropRect$app_release(bmp.getWidth(), bmp.getHeight(), RangesKt.coerceAtLeast((int) dst.width(), 1), RangesKt.coerceAtLeast((int) dst.height(), 1), focus);
        if (toned) {
            paint2 = new Paint(paint);
            paint2.setColorFilter(INSTANCE.getFilmTone());
        } else {
            paint2 = paint;
        }
        canvas.drawBitmap(bmp, rectSmartCropRect$app_release, dst, paint2);
    }

    public static /* synthetic */ void vignette$default(PhotoComposer photoComposer, Canvas canvas, RectF rectF, int i, int i2, Object obj) {
        if ((i2 & 4) != 0) {
            i = 85;
        }
        photoComposer.vignette(canvas, rectF, i);
    }

    public final void vignette(Canvas canvas, RectF rect, int strength) {
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        Intrinsics.checkNotNullParameter(rect, "rect");
        Paint paint2 = new Paint();
        paint2.setShader(new RadialGradient(rect.centerX(), rect.centerY(), 0.72f * Math.max(rect.width(), rect.height()), new int[]{0, 0, strength << 24}, new float[]{0.0f, 0.6f, 1.0f}, Shader.TileMode.CLAMP));
        canvas.drawRect(rect, paint2);
    }

    public final void shadow(Canvas canvas, RectF rect, float blur, float dx, float dy, int alpha) {
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        Intrinsics.checkNotNullParameter(rect, "rect");
        Paint paint2 = new Paint(1);
        paint2.setColor(alpha << 24);
        paint2.setMaskFilter(new BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL));
        canvas.drawRect(rect.left + dx, rect.top + dy, dx + rect.right, dy + rect.bottom, paint2);
    }

    public final void grain(Canvas canvas, float w, float h, Random random, int dots, int color, int alphaMax) {
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        Intrinsics.checkNotNullParameter(random, "random");
        Paint paint2 = new Paint();
        for (int i = 0; i < dots; i++) {
            paint2.setColor((random.nextInt(alphaMax) << 24) | color);
            canvas.drawCircle(random.nextFloat() * w, random.nextFloat() * h, random.nextFloat() * 1.6f, paint2);
        }
    }

    public final void tape(Canvas canvas, float x, float y, float len, float angle, Random random) {
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        Intrinsics.checkNotNullParameter(random, "random");
        canvas.save();
        canvas.translate(x, y);
        canvas.rotate(angle);
        float f = 2;
        RectF rectF = new RectF((-len) / f, -11.0f, len / f, 11.0f);
        Paint paint2 = new Paint(1);
        paint2.setColor(new int[]{-1191190390, -1195845377, -1191201869, -1194793271, -1460473102}[random.nextInt(5)]);
        Unit unit = Unit.INSTANCE;
        canvas.drawRect(rectF, paint2);
        Paint paint3 = new Paint();
        paint3.setShader(new LinearGradient(rectF.left, rectF.top, rectF.right, rectF.bottom, new int[]{ViewCompat.MEASURED_SIZE_MASK, 1157627903, ViewCompat.MEASURED_SIZE_MASK}, new float[]{0.0f, 0.5f, 1.0f}, Shader.TileMode.CLAMP));
        Unit unit2 = Unit.INSTANCE;
        canvas.drawRect(rectF, paint3);
        canvas.restore();
    }

    private final Paint handPaint(Input input, float size, int color) {
        Paint paint2 = new Paint(1);
        paint2.setColor(color);
        paint2.setTextSize(size);
        paint2.setTextAlign(Paint.Align.CENTER);
        Typeface handwriting = input.getHandwriting();
        if (handwriting == null) {
            handwriting = Typeface.create("cursive", 0);
        }
        paint2.setTypeface(handwriting);
        paint2.setShadowLayer(0.6f, 0.0f, 0.4f, 570425344);
        return paint2;
    }

    static /* synthetic */ Paint handPaint$default(PhotoComposer photoComposer, Input input, float f, int i, int i2, Object obj) {
        if ((i2 & 4) != 0) {
            i = -14015200;
        }
        return photoComposer.handPaint(input, f, i);
    }

    public final Bitmap renderGalleryWall(Input input) {
        List listListOf;
        Intrinsics.checkNotNullParameter(input, "input");
        List<Bitmap> listComponent1 = input.component1();
        int width = input.getWidth();
        int height = input.getHeight();
        List<float[]> listComponent4 = input.component4();
        List<String> listComponent5 = input.component5();
        Random random = input.getRandom();
        Bitmap bitmapSafeCreateBitmap$app_release = FrameoCollageRenderer.INSTANCE.safeCreateBitmap$app_release(width, height);
        if (bitmapSafeCreateBitmap$app_release == null) {
            return null;
        }
        Canvas canvas = new Canvas(bitmapSafeCreateBitmap$app_release);
        canvas.drawColor(new int[]{-12891558, -10859973, -13747402, -11912369, -9737365}[random.nextInt(5)]);
        float f = width;
        float f2 = height;
        Paint paint2 = new Paint();
        paint2.setShader(new LinearGradient(0.0f, 0.0f, 0.0f, f2, new int[]{872415231, 0, 1426063360}, new float[]{0.0f, 0.4f, 1.0f}, Shader.TileMode.CLAMP));
        Unit unit = Unit.INSTANCE;
        canvas.drawRect(0.0f, 0.0f, f, f2, paint2);
        grain(canvas, f, f2, random, 500, ViewCompat.MEASURED_SIZE_MASK, 16);
        int iCoerceIn = RangesKt.coerceIn(listComponent1.size(), 2, 5);
        if (iCoerceIn == 2) {
            listListOf = CollectionsKt.listOf(CollectionsKt.listOf((Object[]) new RectF[]{new RectF(0.07f, 0.18f, 0.47f, 0.82f), new RectF(0.53f, 0.22f, 0.93f, 0.78f)}));
        } else if (iCoerceIn == 3) {
            listListOf = CollectionsKt.listOf((Object[]) new List[]{CollectionsKt.listOf((Object[]) new RectF[]{new RectF(0.05f, 0.14f, 0.46f, 0.86f), new RectF(0.52f, 0.1f, 0.95f, 0.48f), new RectF(0.52f, 0.53f, 0.95f, 0.9f)}), CollectionsKt.listOf((Object[]) new RectF[]{new RectF(0.05f, 0.25f, 0.33f, 0.75f), new RectF(0.36f, 0.12f, 0.64f, 0.88f), new RectF(0.67f, 0.25f, 0.95f, 0.75f)})});
        } else {
            listListOf = iCoerceIn != 4 ? CollectionsKt.listOf(CollectionsKt.listOf((Object[]) new RectF[]{new RectF(0.04f, 0.12f, 0.36f, 0.52f), new RectF(0.04f, 0.56f, 0.36f, 0.9f), new RectF(0.39f, 0.08f, 0.69f, 0.92f), new RectF(0.72f, 0.12f, 0.96f, 0.5f), new RectF(0.72f, 0.54f, 0.96f, 0.9f)})) : CollectionsKt.listOf((Object[]) new List[]{CollectionsKt.listOf((Object[]) new RectF[]{new RectF(0.05f, 0.12f, 0.4f, 0.55f), new RectF(0.05f, 0.6f, 0.4f, 0.9f), new RectF(0.45f, 0.1f, 0.95f, 0.68f), new RectF(0.45f, 0.72f, 0.95f, 0.92f)}), CollectionsKt.listOf((Object[]) new RectF[]{new RectF(0.06f, 0.12f, 0.48f, 0.48f), new RectF(0.52f, 0.12f, 0.94f, 0.48f), new RectF(0.06f, 0.52f, 0.48f, 0.88f), new RectF(0.52f, 0.52f, 0.94f, 0.88f)})});
        }
        List list = (List) listListOf.get(random.nextInt(listListOf.size()));
        int[] iArr = {-15066598, -856088, -10733023, -5206697};
        int i = 0;
        while (i < iCoerceIn) {
            RectF rectF = (RectF) list.get(i);
            RectF rectF2 = new RectF(rectF.left * f, rectF.top * f2, rectF.right * f, rectF.bottom * f2);
            float fMin = Math.min(rectF2.width(), rectF2.height()) * 0.035f;
            float fMin2 = Math.min(rectF2.width(), rectF2.height()) * 0.075f;
            int i2 = i;
            int i3 = iCoerceIn;
            shadow(canvas, rectF2, 22.0f, 0.0f, 14.0f, 128);
            Paint paint3 = new Paint(1);
            paint3.setColor(iArr[(i2 + random.nextInt(2)) % 4]);
            Unit unit2 = Unit.INSTANCE;
            canvas.drawRect(rectF2, paint3);
            Paint paint4 = new Paint(1);
            paint4.setStyle(Paint.Style.STROKE);
            paint4.setStrokeWidth(2.0f);
            paint4.setColor(872415231);
            Unit unit3 = Unit.INSTANCE;
            canvas.drawRect(rectF2, paint4);
            RectF rectF3 = new RectF(rectF2.left + fMin, rectF2.top + fMin, rectF2.right - fMin, rectF2.bottom - fMin);
            Paint paint5 = new Paint();
            paint5.setColor(-527124);
            Unit unit4 = Unit.INSTANCE;
            canvas.drawRect(rectF3, paint5);
            RectF rectF4 = new RectF(rectF3.left + fMin2, rectF3.top + fMin2, rectF3.right - fMin2, rectF3.bottom - (1.15f * fMin2));
            float f3 = 2;
            float f4 = rectF4.left - f3;
            float f5 = rectF4.top - f3;
            float f6 = rectF4.right + f3;
            float f7 = rectF4.bottom + f3;
            Paint paint6 = new Paint();
            paint6.setColor(-2238260);
            Unit unit5 = Unit.INSTANCE;
            canvas.drawRect(f4, f5, f6, f7, paint6);
            List<Bitmap> list2 = listComponent1;
            drawPhoto$default(this, canvas, listComponent1.get(i2), rectF4, (float[]) CollectionsKt.getOrNull(listComponent4, i2), false, 16, null);
            Paint paint7 = new Paint();
            Random random2 = random;
            paint7.setShader(new LinearGradient(rectF4.left, rectF4.top, rectF4.right, rectF4.bottom, new int[]{587202559, 0, 285212671}, new float[]{0.0f, 0.45f, 1.0f}, Shader.TileMode.CLAMP));
            Unit unit6 = Unit.INSTANCE;
            canvas.drawRect(rectF4, paint7);
            String strDateLabel = dateLabel((String) CollectionsKt.getOrNull(listComponent5, i2), "MMMM yyyy");
            if (strDateLabel != null) {
                Paint paint8 = new Paint(1);
                paint8.setColor(-9738918);
                paint8.setTextSize(RangesKt.coerceIn(fMin2 * 0.55f, 10.0f, 22.0f));
                paint8.setTextAlign(Paint.Align.CENTER);
                paint8.setTypeface(Typeface.create("serif", 2));
                canvas.drawText(strDateLabel, rectF4.centerX(), rectF3.bottom - (fMin2 * 0.35f), paint8);
            }
            i = i2 + 1;
            random = random2;
            iCoerceIn = i3;
            listComponent1 = list2;
        }
        return bitmapSafeCreateBitmap$app_release;
    }

    public final Bitmap renderScrapbook(Input input) {
        Object next;
        RectF rectF;
        Intrinsics.checkNotNullParameter(input, "input");
        List<Bitmap> listComponent1 = input.component1();
        int width = input.getWidth();
        int height = input.getHeight();
        List<float[]> listComponent4 = input.component4();
        List<String> listComponent5 = input.component5();
        Random random = input.getRandom();
        Bitmap bitmapSafeCreateBitmap$app_release = FrameoCollageRenderer.INSTANCE.safeCreateBitmap$app_release(width, height);
        if (bitmapSafeCreateBitmap$app_release == null) {
            return null;
        }
        Canvas canvas = new Canvas(bitmapSafeCreateBitmap$app_release);
        canvas.drawColor(-3558260);
        float f = width;
        float f2 = height;
        Paint paint2 = new Paint();
        paint2.setShader(new RadialGradient(f * 0.5f, f2 * 0.45f, f * 0.8f, new int[]{587202559, 0, 973078528}, new float[]{0.0f, 0.55f, 1.0f}, Shader.TileMode.CLAMP));
        Unit unit = Unit.INSTANCE;
        Canvas canvas2 = canvas;
        canvas.drawRect(0.0f, 0.0f, f, f2, paint2);
        grain(canvas2, f, f2, random, 900, 5916208, 34);
        Paint paint3 = new Paint();
        paint3.setColor(335544320);
        paint3.setStrokeWidth(1.0f);
        for (float f3 = f2 * 0.12f; f3 < f2; f3 += 0.09f * f2) {
            canvas2.drawLine(f * 0.04f, f3, f * 0.96f, f3, paint3);
        }
        int iCoerceIn = RangesKt.coerceIn(listComponent1.size(), 2, 4);
        List listListOf = iCoerceIn != 2 ? iCoerceIn != 3 ? CollectionsKt.listOf((Object[]) new RectF[]{new RectF(0.05f, 0.08f, 0.5f, 0.7f), new RectF(0.53f, 0.06f, 0.95f, 0.46f), new RectF(0.05f, 0.72f, 0.4f, 0.96f), new RectF(0.55f, 0.52f, 0.95f, 0.94f)}) : CollectionsKt.listOf((Object[]) new RectF[]{new RectF(0.06f, 0.1f, 0.52f, 0.8f), new RectF(0.55f, 0.08f, 0.94f, 0.5f), new RectF(0.58f, 0.55f, 0.92f, 0.92f)}) : CollectionsKt.listOf((Object[]) new RectF[]{new RectF(0.08f, 0.12f, 0.56f, 0.86f), new RectF(0.58f, 0.3f, 0.94f, 0.74f)});
        int i = 0;
        while (i < iCoerceIn) {
            RectF rectF2 = (RectF) listListOf.get(i);
            RectF rectF3 = new RectF(rectF2.left * f, rectF2.top * f2, rectF2.right * f, rectF2.bottom * f2);
            float fNextFloat = (random.nextFloat() - 0.5f) * 8.0f;
            canvas2.save();
            Canvas canvas3 = canvas2;
            canvas3.translate(rectF3.centerX(), rectF3.centerY());
            canvas3.rotate(fNextFloat);
            float f4 = 2;
            int i2 = iCoerceIn;
            RectF rectF4 = new RectF((-rectF3.width()) / f4, (-rectF3.height()) / f4, rectF3.width() / f4, rectF3.height() / f4);
            List list = listListOf;
            shadow(canvas3, rectF4, 14.0f, 4.0f, 8.0f, 96);
            float fMin = Math.min(rectF4.width(), rectF4.height()) * 0.04f;
            Path path = new Path();
            path.moveTo(rectF4.left, rectF4.top);
            float fNextInt = rectF4.left;
            while (fNextInt < rectF4.right) {
                fNextInt += random.nextInt(14) + 18.0f;
                path.lineTo(Math.min(fNextInt, rectF4.right), rectF4.top + ((random.nextFloat() - 0.5f) * 5.0f));
            }
            path.lineTo(rectF4.right, rectF4.bottom);
            path.lineTo(rectF4.left, rectF4.bottom);
            path.close();
            Paint paint4 = new Paint(1);
            paint4.setColor(-329744);
            Unit unit2 = Unit.INSTANCE;
            canvas3.drawPath(path, paint4);
            float f5 = 2.6f * fMin;
            RectF rectF5 = new RectF(rectF4.left + fMin, rectF4.top + fMin, rectF4.right - fMin, rectF4.bottom - f5);
            List<Bitmap> list2 = listComponent1;
            drawPhoto(canvas3, listComponent1.get(i), rectF5, (float[]) CollectionsKt.getOrNull(listComponent4, i), true);
            vignette(canvas3, rectF5, 56);
            String strDateLabel$default = dateLabel$default(this, (String) CollectionsKt.getOrNull(listComponent5, i), null, 2, null);
            if (strDateLabel$default != null) {
                rectF = rectF5;
                Paint paintHandPaint$default = handPaint$default(INSTANCE, input, RangesKt.coerceIn(1.7f * fMin, 14.0f, 30.0f), 0, 4, null);
                paintHandPaint$default.setTextAlign(Paint.Align.LEFT);
                canvas3.drawText(strDateLabel$default, rectF.left + 4.0f, rectF4.bottom - (0.9f * fMin), paintHandPaint$default);
            } else {
                rectF = rectF5;
            }
            String strYearsAgoToday = yearsAgoToday((String) CollectionsKt.getOrNull(listComponent5, i));
            if (strYearsAgoToday != null) {
                Paint paintHandPaint = INSTANCE.handPaint(input, RangesKt.coerceIn(1.4f * fMin, 12.0f, 24.0f), -6673621);
                paintHandPaint.setTextAlign(Paint.Align.RIGHT);
                canvas3.drawText(strYearsAgoToday, rectF.right - 4.0f, rectF4.bottom - (fMin * 0.9f), paintHandPaint);
            }
            tape(canvas3, rectF4.left + 10.0f, rectF4.top + 2.0f, rectF4.width() * 0.28f, random.nextInt(12) - 30.0f, random);
            tape(canvas3, rectF4.right - 10.0f, rectF4.bottom - f5, rectF4.width() * 0.24f, random.nextInt(14) + 25.0f, random);
            canvas3.restore();
            i++;
            iCoerceIn = i2;
            listComponent4 = listComponent4;
            listComponent1 = list2;
            canvas2 = canvas3;
            listListOf = list;
        }
        Canvas canvas4 = canvas2;
        ArrayList arrayList = new ArrayList();
        Iterator<T> it = listComponent5.iterator();
        while (it.hasNext()) {
            Calendar exif = INSTANCE.parseExif((String) it.next());
            if (exif != null) {
                arrayList.add(exif);
            }
        }
        Iterator it2 = arrayList.iterator();
        if (it2.hasNext()) {
            next = it2.next();
            if (it2.hasNext()) {
                long timeInMillis = ((Calendar) next).getTimeInMillis();
                do {
                    Object next2 = it2.next();
                    long timeInMillis2 = ((Calendar) next2).getTimeInMillis();
                    if (timeInMillis < timeInMillis2) {
                        next = next2;
                        timeInMillis = timeInMillis2;
                    }
                } while (it2.hasNext());
            }
        } else {
            next = null;
        }
        Calendar calendar = (Calendar) next;
        if (calendar != null) {
            Paint paintHandPaint2 = INSTANCE.handPaint(input, 0.055f * f2, -12965350);
            paintHandPaint2.setTextAlign(Paint.Align.RIGHT);
            canvas4.drawText(new SimpleDateFormat("MMMM yyyy", Locale.US).format(calendar.getTime()), f * 0.96f, 0.075f * f2, paintHandPaint2);
        }
        return bitmapSafeCreateBitmap$app_release;
    }

    public final Bitmap renderCalendar(Input input) {
        Input input2;
        Intrinsics.checkNotNullParameter(input, "input");
        List<Bitmap> listComponent1 = input.component1();
        int width = input.getWidth();
        int height = input.getHeight();
        List<float[]> listComponent4 = input.component4();
        List<String> listComponent5 = input.component5();
        input.getRandom();
        Iterator<String> it = listComponent5.iterator();
        int i = 0;
        while (true) {
            if (!it.hasNext()) {
                i = -1;
                break;
            }
            if (INSTANCE.parseExif(it.next()) != null) {
                break;
            }
            i++;
        }
        int i2 = i < 0 ? 0 : i;
        Calendar exif = parseExif((String) CollectionsKt.getOrNull(listComponent5, i2));
        if (exif == null) {
            exif = Calendar.getInstance();
        }
        Calendar calendar = exif;
        Bitmap bitmapSafeCreateBitmap$app_release = FrameoCollageRenderer.INSTANCE.safeCreateBitmap$app_release(width, height);
        Unit unit = null;
        if (bitmapSafeCreateBitmap$app_release == null) {
            return null;
        }
        Canvas canvas = new Canvas(bitmapSafeCreateBitmap$app_release);
        canvas.drawColor(-14935010);
        float f = width;
        float f2 = height;
        RectF rectF = new RectF(f * 0.06f, 0.05f * f2, f * 0.94f, f2 * 0.97f);
        shadow(canvas, rectF, 24.0f, 0.0f, 12.0f, 144);
        Paint paint2 = new Paint();
        paint2.setColor(-263434);
        Unit unit2 = Unit.INSTANCE;
        canvas.drawRect(rectF, paint2);
        Paint paint3 = new Paint(1);
        paint3.setColor(-14935010);
        for (float f3 = rectF.left + 30.0f; f3 < rectF.right - 20.0f; f3 += 44.0f) {
            canvas.drawCircle(f3, rectF.top + 12.0f, 6.0f, paint3);
        }
        RectF rectF2 = new RectF(rectF.left + 18.0f, rectF.top + 30.0f, rectF.right - 18.0f, rectF.top + (rectF.height() * 0.58f));
        drawPhoto$default(this, canvas, listComponent1.get(i2), rectF2, (float[]) CollectionsKt.getOrNull(listComponent4, i2), false, 16, null);
        vignette(canvas, rectF2, 48);
        Paint paint4 = new Paint(1);
        paint4.setColor(-14540254);
        paint4.setTextSize(rectF.height() * 0.06f);
        paint4.setTypeface(Typeface.create("serif", 1));
        Paint paint5 = new Paint(1);
        paint5.setColor(-6673621);
        paint5.setTextSize(rectF.height() * 0.045f);
        paint5.setTypeface(Typeface.create("serif", 0));
        paint5.setTextAlign(Paint.Align.RIGHT);
        float fHeight = rectF2.bottom + (rectF.height() * 0.085f);
        String str = new SimpleDateFormat("MMMM", Locale.US).format(calendar.getTime());
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        String upperCase = str.toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        canvas.drawText(upperCase, rectF.left + 24.0f, rectF2.bottom + (rectF.height() * 0.06f), paint4);
        canvas.drawText(String.valueOf(calendar.get(1)), rectF.right - 24.0f, rectF2.bottom + (rectF.height() * 0.06f), paint5);
        Object objClone = calendar.clone();
        Intrinsics.checkNotNull(objClone, "null cannot be cast to non-null type java.util.Calendar");
        Calendar calendar2 = (Calendar) objClone;
        calendar2.set(5, 1);
        int i3 = calendar2.get(7) - 1;
        int actualMaximum = calendar.getActualMaximum(5);
        int iCoerceAtLeast = RangesKt.coerceAtLeast(((i3 + actualMaximum) + 6) / 7, 5);
        float fWidth = (rectF.width() - 48.0f) / 7;
        float f4 = ((rectF.bottom - fHeight) - 14.0f) / (iCoerceAtLeast + 0.6f);
        Paint paint6 = new Paint(1);
        paint6.setColor(-8947849);
        paint6.setTextSize(0.32f * f4);
        paint6.setTextAlign(Paint.Align.CENTER);
        paint6.setTypeface(Typeface.create("sans-serif", 1));
        Paint paint7 = new Paint(1);
        paint7.setColor(-13421773);
        paint7.setTextSize(f4 * 0.42f);
        paint7.setTextAlign(Paint.Align.CENTER);
        Paint paint8 = new Paint();
        paint8.setColor(-1842984);
        paint8.setStrokeWidth(1.0f);
        Iterator it2 = CollectionsKt.listOf((Object[]) new String[]{"SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT"}).iterator();
        int i4 = 0;
        while (it2.hasNext()) {
            Object next = it2.next();
            int i5 = i4 + 1;
            if (i4 < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            canvas.drawText((String) next, rectF.left + 24.0f + ((i4 + 0.5f) * fWidth), (0.4f * f4) + fHeight, paint6);
            i4 = i5;
            it2 = it2;
            listComponent5 = listComponent5;
        }
        List<String> list = listComponent5;
        float f5 = fHeight + (0.6f * f4);
        if (iCoerceAtLeast >= 0) {
            int i6 = 0;
            while (true) {
                float f6 = f5 + (i6 * f4);
                canvas.drawLine(rectF.left + 24.0f, f6, rectF.right - 24.0f, f6, paint8);
                if (i6 == iCoerceAtLeast) {
                    break;
                }
                i6++;
            }
        }
        Calendar calendar3 = Calendar.getInstance();
        int i7 = 1;
        if (1 <= actualMaximum) {
            int i8 = 1;
            while (true) {
                int i9 = (i3 + i8) - i7;
                float f7 = rectF.left + 24.0f + (((i9 % 7) + 0.5f) * fWidth);
                float f8 = ((i9 / 7) * f4) + f5 + (0.62f * f4);
                if (i8 == calendar.get(5)) {
                    Paint paint9 = new Paint(1);
                    paint9.setColor(-3790808);
                    paint9.setStyle(Paint.Style.STROKE);
                    paint9.setStrokeWidth(3.0f);
                    float f9 = 0.36f * f4;
                    float f10 = 1.15f * f9;
                    canvas.drawOval(new RectF(f7 - f10, (f8 - f9) - (0.12f * f4), f7 + f10, (f9 * 0.55f) + f8), paint9);
                    paint7.setColor(-3790808);
                } else {
                    paint7.setColor(-13421773);
                }
                canvas.drawText(String.valueOf(i8), f7, f8, paint7);
                if (i8 == actualMaximum) {
                    break;
                }
                i8++;
                i3 = i3;
                f5 = f5;
                calendar = calendar;
                fWidth = fWidth;
                i7 = 1;
            }
        } else {
            calendar = calendar;
        }
        String strYearsAgoToday = yearsAgoToday((String) CollectionsKt.getOrNull(list, i2));
        if (strYearsAgoToday != null) {
            input2 = input;
            Paint paintHandPaint = INSTANCE.handPaint(input2, f4 * 0.5f, -3790808);
            paintHandPaint.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(strYearsAgoToday, rectF.left + 26.0f, rectF.bottom - 12.0f, paintHandPaint);
            unit = Unit.INSTANCE;
        } else {
            input2 = input;
        }
        if (unit == null) {
            Calendar calendar4 = calendar;
            int i10 = calendar3.get(1) - calendar4.get(1);
            if (i10 > 0 && calendar3.get(2) == calendar4.get(2)) {
                Paint paintHandPaint2 = handPaint(input2, f4 * 0.5f, -6673621);
                paintHandPaint2.setTextAlign(Paint.Align.LEFT);
                canvas.drawText(i10 == 1 ? "1 year ago this month" : i10 + " years ago this month", rectF.left + 26.0f, rectF.bottom - 12.0f, paintHandPaint2);
            }
        }
        return bitmapSafeCreateBitmap$app_release;
    }

    public final Pair<Integer, Integer> thenNowPair(Input input) {
        Calendar calendar;
        Integer numValueOf;
        Integer numValueOf2;
        Intrinsics.checkNotNullParameter(input, "input");
        List<String> dates = input.getDates();
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(dates, 10));
        Iterator<T> it = dates.iterator();
        while (it.hasNext()) {
            arrayList.add(INSTANCE.parseExif((String) it.next()));
        }
        ArrayList arrayList2 = arrayList;
        int size = arrayList2.size();
        int i = 0;
        while (i < size) {
            int i2 = i + 1;
            int size2 = arrayList2.size();
            for (int i3 = i2; i3 < size2; i3++) {
                Calendar calendar2 = (Calendar) arrayList2.get(i);
                if (calendar2 != null && (calendar = (Calendar) arrayList2.get(i3)) != null && calendar2.get(2) == calendar.get(2) && calendar2.get(5) == calendar.get(5) && calendar2.get(1) != calendar.get(1)) {
                    if (calendar2.before(calendar)) {
                        numValueOf = Integer.valueOf(i);
                        numValueOf2 = Integer.valueOf(i3);
                    } else {
                        numValueOf = Integer.valueOf(i3);
                        numValueOf2 = Integer.valueOf(i);
                    }
                    return TuplesKt.to(numValueOf, numValueOf2);
                }
            }
            i = i2;
        }
        return null;
    }

    public final Bitmap renderThenNow(Input input) {
        Intrinsics.checkNotNullParameter(input, "input");
        List<Bitmap> listComponent1 = input.component1();
        int width = input.getWidth();
        int height = input.getHeight();
        List<float[]> listComponent4 = input.component4();
        List<String> listComponent5 = input.component5();
        Pair<Integer, Integer> pairThenNowPair = thenNowPair(input);
        if (pairThenNowPair == null) {
            return null;
        }
        int iIntValue = pairThenNowPair.component1().intValue();
        int iIntValue2 = pairThenNowPair.component2().intValue();
        Bitmap bitmapSafeCreateBitmap$app_release = FrameoCollageRenderer.INSTANCE.safeCreateBitmap$app_release(width, height);
        if (bitmapSafeCreateBitmap$app_release == null) {
            return null;
        }
        Canvas canvas = new Canvas(bitmapSafeCreateBitmap$app_release);
        canvas.drawColor(-15723496);
        float f = width;
        float f2 = height;
        float f3 = f2 * 0.1f;
        float f4 = 0.9f * f2;
        float f5 = 0.5f * f;
        float f6 = (0.02f * f) / 2;
        RectF rectF = new RectF(f * 0.03f, f3, f5 - f6, f4);
        RectF rectF2 = new RectF(f5 + f6, f3, f * 0.97f, f4);
        shadow(canvas, rectF, 20.0f, 0.0f, 10.0f, 128);
        shadow(canvas, rectF2, 20.0f, 0.0f, 10.0f, 128);
        float f7 = 6;
        RectF rectF3 = new RectF(rectF.left - f7, rectF.top - f7, rectF.right + f7, rectF.bottom + f7);
        Paint paint2 = new Paint();
        paint2.setColor(-856348);
        Unit unit = Unit.INSTANCE;
        canvas.drawRect(rectF3, paint2);
        RectF rectF4 = new RectF(rectF2.left - f7, rectF2.top - f7, rectF2.right + f7, rectF2.bottom + f7);
        Paint paint3 = new Paint();
        paint3.setColor(-856348);
        Unit unit2 = Unit.INSTANCE;
        canvas.drawRect(rectF4, paint3);
        drawPhoto(canvas, listComponent1.get(iIntValue), rectF, (float[]) CollectionsKt.getOrNull(listComponent4, iIntValue), true);
        vignette(canvas, rectF, 64);
        drawPhoto$default(this, canvas, listComponent1.get(iIntValue2), rectF2, (float[]) CollectionsKt.getOrNull(listComponent4, iIntValue2), false, 16, null);
        Paint paint4 = new Paint(1);
        paint4.setColor(-1);
        paint4.setTextSize(0.065f * f2);
        paint4.setTypeface(Typeface.create("serif", 1));
        paint4.setShadowLayer(8.0f, 0.0f, 3.0f, -1442840576);
        Paint paint5 = new Paint(1);
        paint5.setColor(-570425345);
        paint5.setTextSize(0.032f * f2);
        paint5.setTypeface(Typeface.create("sans-serif-light", 0));
        paint5.setShadowLayer(6.0f, 0.0f, 2.0f, -1442840576);
        Calendar exif = parseExif(listComponent5.get(iIntValue));
        Intrinsics.checkNotNull(exif);
        Calendar exif2 = parseExif(listComponent5.get(iIntValue2));
        Intrinsics.checkNotNull(exif2);
        canvas.drawText(String.valueOf(exif.get(1)), rectF.left + 18.0f, rectF.bottom - 22.0f, paint4);
        canvas.drawText(String.valueOf(exif2.get(1)), rectF2.left + 18.0f, rectF2.bottom - 22.0f, paint4);
        String str = new SimpleDateFormat("MMMM d", Locale.US).format(exif2.getTime());
        int i = exif2.get(1) - exif.get(1);
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        sb.append("  ·  ");
        sb.append(i);
        sb.append(" year");
        sb.append(i == 1 ? "" : "s");
        sb.append(" apart");
        canvas.drawText(sb.toString(), rectF.left + 18.0f, f3 - (0.03f * f2), paint5);
        Paint paint6 = new Paint(1);
        paint6.setColor(-855638017);
        paint6.setTextSize(0.028f * f2);
        paint6.setTypeface(Typeface.create("sans-serif-condensed", 1));
        paint6.setLetterSpacing(0.25f);
        paint6.setShadowLayer(6.0f, 0.0f, 2.0f, -1442840576);
        float f8 = f2 * 0.05f;
        canvas.drawText("THEN", rectF.left + 18.0f, rectF.top + f8, paint6);
        canvas.drawText("NOW", rectF2.left + 18.0f, rectF2.top + f8, paint6);
        return bitmapSafeCreateBitmap$app_release;
    }
}
