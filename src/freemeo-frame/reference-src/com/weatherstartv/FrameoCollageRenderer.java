package com.weatherstartv;

import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.Log;
import androidx.core.view.ViewCompat;
import com.google.common.primitives.Ints;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import kotlin.Metadata;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: FrameoCollageRenderer.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000`\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010$\n\u0002\u0010\b\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0014\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\n\bÆ\u0002\u0018\u00002\u00020\u0001:\u0003./0B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J:\u0010\f\u001a\b\u0012\u0004\u0012\u00020\r0\b2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\r0\b2\f\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00100\b2\u0006\u0010\u0011\u001a\u00020\u00072\u0006\u0010\u0012\u001a\u00020\u0007H\u0002J\u0012\u0010\u0013\u001a\u00020\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u0014H\u0002Jd\u0010\u0016\u001a\u0004\u0018\u00010\r2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\r0\b2\u0006\u0010\u0011\u001a\u00020\u00072\u0006\u0010\u0012\u001a\u00020\u00072\b\b\u0002\u0010\u0017\u001a\u00020\u00182\u0012\b\u0002\u0010\u0019\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u001a\u0018\u00010\b2\u0012\b\u0002\u0010\u001b\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u0014\u0018\u00010\b2\n\b\u0002\u0010\u001c\u001a\u0004\u0018\u00010\u001dJD\u0010\u001e\u001a\u0004\u0018\u00010\r2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\r0\b2\u0006\u0010\u0011\u001a\u00020\u00072\u0006\u0010\u0012\u001a\u00020\u00072\b\b\u0002\u0010\u0017\u001a\u00020\u00182\u0012\b\u0002\u0010\u0019\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u001a\u0018\u00010\bJX\u0010\u001f\u001a\u0004\u0018\u00010\r2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\r0\b2\u0006\u0010\u0011\u001a\u00020\u00072\u0006\u0010\u0012\u001a\u00020\u00072\b\b\u0002\u0010\u0017\u001a\u00020\u00182\u0012\b\u0002\u0010\u0019\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u001a\u0018\u00010\b2\u0012\b\u0002\u0010\u001b\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u0014\u0018\u00010\bJX\u0010 \u001a\u0004\u0018\u00010\r2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\r0\b2\u0006\u0010\u0011\u001a\u00020\u00072\u0006\u0010\u0012\u001a\u00020\u00072\b\b\u0002\u0010\u0017\u001a\u00020\u00182\u0012\b\u0002\u0010\u0019\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u001a\u0018\u00010\b2\u0012\b\u0002\u0010\u001b\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u0014\u0018\u00010\bJD\u0010!\u001a\u0004\u0018\u00010\r2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\r0\b2\u0006\u0010\u0011\u001a\u00020\u00072\u0006\u0010\u0012\u001a\u00020\u00072\b\b\u0002\u0010\u0017\u001a\u00020\u00182\u0012\b\u0002\u0010\u0019\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u001a\u0018\u00010\bJD\u0010\"\u001a\u0004\u0018\u00010\r2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\r0\b2\u0006\u0010\u0011\u001a\u00020\u00072\u0006\u0010\u0012\u001a\u00020\u00072\b\b\u0002\u0010\u0017\u001a\u00020\u00182\u0012\b\u0002\u0010\u0019\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u001a\u0018\u00010\bJd\u0010#\u001a\u0004\u0018\u00010\r2\f\u0010\u000e\u001a\b\u0012\u0004\u0012\u00020\r0\b2\u0006\u0010\u0011\u001a\u00020\u00072\u0006\u0010\u0012\u001a\u00020\u00072\b\b\u0002\u0010\u0017\u001a\u00020\u00182\u0012\b\u0002\u0010\u0019\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u001a\u0018\u00010\b2\u0012\b\u0002\u0010\u001b\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\u0014\u0018\u00010\b2\n\b\u0002\u0010\u001c\u001a\u0004\u0018\u00010\u001dJ\u001f\u0010$\u001a\u0004\u0018\u00010\r2\u0006\u0010\u0011\u001a\u00020\u00072\u0006\u0010\u0012\u001a\u00020\u0007H\u0000¢\u0006\u0002\b%J7\u0010&\u001a\u00020'2\u0006\u0010(\u001a\u00020\u00072\u0006\u0010)\u001a\u00020\u00072\u0006\u0010*\u001a\u00020\u00072\u0006\u0010+\u001a\u00020\u00072\b\u0010,\u001a\u0004\u0018\u00010\u001aH\u0000¢\u0006\u0002\b-R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R \u0010\u0005\u001a\u0014\u0012\u0004\u0012\u00020\u0007\u0012\n\u0012\b\u0012\u0004\u0012\u00020\t0\b0\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u00061"}, d2 = {"Lcom/weatherstartv/FrameoCollageRenderer;", "", "()V", "GAP", "", "layouts", "", "", "", "Lcom/weatherstartv/FrameoCollageRenderer$Layout;", "paint", "Landroid/graphics/Paint;", "assignPhotosToSlots", "Landroid/graphics/Bitmap;", "photos", "slots", "Lcom/weatherstartv/FrameoCollageRenderer$Slot;", "width", "height", "formatPolaroidDate", "", "exifRaw", "render", "random", "Ljava/util/Random;", "focusPoints", "", "dates", "handwritingFont", "Landroid/graphics/Typeface;", "renderCollage", "renderFilmStrip", "renderMagazine", "renderPhotoBooth", "renderPictureInPicture", "renderPolaroid", "safeCreateBitmap", "safeCreateBitmap$app_release", "smartCropRect", "Landroid/graphics/Rect;", "srcW", "srcH", "dstW", "dstH", "focus", "smartCropRect$app_release", "Layout", "Mode", "Slot", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class FrameoCollageRenderer {
    private static final float GAP = 0.006f;
    public static final FrameoCollageRenderer INSTANCE = new FrameoCollageRenderer();
    private static final Paint paint = new Paint(3);
    private static final Map<Integer, List<Layout>> layouts = MapsKt.mapOf(TuplesKt.to(2, CollectionsKt.listOf((Object[]) new Layout[]{new Layout("2-side", CollectionsKt.listOf((Object[]) new Slot[]{new Slot(0.0f, 0.0f, 0.494f, 1.0f), new Slot(0.506f, 0.0f, 1.0f, 1.0f)})), new Layout("2-stack", CollectionsKt.listOf((Object[]) new Slot[]{new Slot(0.0f, 0.0f, 1.0f, 0.494f), new Slot(0.0f, 0.506f, 1.0f, 1.0f)}))})), TuplesKt.to(3, CollectionsKt.listOf((Object[]) new Layout[]{new Layout("3-left", CollectionsKt.listOf((Object[]) new Slot[]{new Slot(0.0f, 0.0f, 0.574f, 1.0f), new Slot(0.58599997f, 0.0f, 1.0f, 0.494f), new Slot(0.58599997f, 0.506f, 1.0f, 1.0f)})), new Layout("3-top", CollectionsKt.listOf((Object[]) new Slot[]{new Slot(0.0f, 0.0f, 1.0f, 0.574f), new Slot(0.0f, 0.58599997f, 0.494f, 1.0f), new Slot(0.506f, 0.58599997f, 1.0f, 1.0f)}))})), TuplesKt.to(4, CollectionsKt.listOf(new Layout("4-grid", CollectionsKt.listOf((Object[]) new Slot[]{new Slot(0.0f, 0.0f, 0.494f, 0.494f), new Slot(0.506f, 0.0f, 1.0f, 0.494f), new Slot(0.0f, 0.506f, 0.494f, 1.0f), new Slot(0.506f, 0.506f, 1.0f, 1.0f)})))));

    /* JADX INFO: compiled from: FrameoCollageRenderer.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0006"}, d2 = {"Lcom/weatherstartv/FrameoCollageRenderer$Mode;", "", "(Ljava/lang/String;I)V", "COLLAGE", "POLAROID", "PHOTO_BOOTH", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum Mode {
        COLLAGE,
        POLAROID,
        PHOTO_BOOTH;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<Mode> getEntries() {
            return $ENTRIES;
        }
    }

    private FrameoCollageRenderer() {
    }

    public final Bitmap safeCreateBitmap$app_release(int width, int height) {
        try {
            try {
                return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            } catch (OutOfMemoryError unused) {
                return Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            }
        } catch (OutOfMemoryError unused2) {
            System.gc();
            try {
                return Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            } catch (OutOfMemoryError unused3) {
                Log.w("FrameoCollage", "safeCreateBitmap OOM at " + width + 'x' + height + " — bailing");
                return null;
            }
        }
    }

    /* JADX INFO: compiled from: FrameoCollageRenderer.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u000f\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003¢\u0006\u0002\u0010\u0007J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J1\u0010\u0011\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0015\u001a\u00020\u0016HÖ\u0001J\t\u0010\u0017\u001a\u00020\u0018HÖ\u0001R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\tR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\t¨\u0006\u0019"}, d2 = {"Lcom/weatherstartv/FrameoCollageRenderer$Slot;", "", "left", "", "top", "right", "bottom", "(FFFF)V", "getBottom", "()F", "getLeft", "getRight", "getTop", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "", "toString", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class Slot {
        private final float bottom;
        private final float left;
        private final float right;
        private final float top;

        public static /* synthetic */ Slot copy$default(Slot slot, float f, float f2, float f3, float f4, int i, Object obj) {
            if ((i & 1) != 0) {
                f = slot.left;
            }
            if ((i & 2) != 0) {
                f2 = slot.top;
            }
            if ((i & 4) != 0) {
                f3 = slot.right;
            }
            if ((i & 8) != 0) {
                f4 = slot.bottom;
            }
            return slot.copy(f, f2, f3, f4);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final float getLeft() {
            return this.left;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final float getTop() {
            return this.top;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final float getRight() {
            return this.right;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final float getBottom() {
            return this.bottom;
        }

        public final Slot copy(float left, float top, float right, float bottom) {
            return new Slot(left, top, right, bottom);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Slot)) {
                return false;
            }
            Slot slot = (Slot) other;
            return Float.compare(this.left, slot.left) == 0 && Float.compare(this.top, slot.top) == 0 && Float.compare(this.right, slot.right) == 0 && Float.compare(this.bottom, slot.bottom) == 0;
        }

        public final float getBottom() {
            return this.bottom;
        }

        public final float getLeft() {
            return this.left;
        }

        public final float getRight() {
            return this.right;
        }

        public final float getTop() {
            return this.top;
        }

        public int hashCode() {
            return (((((Float.floatToIntBits(this.left) * 31) + Float.floatToIntBits(this.top)) * 31) + Float.floatToIntBits(this.right)) * 31) + Float.floatToIntBits(this.bottom);
        }

        public String toString() {
            return "Slot(left=" + this.left + ", top=" + this.top + ", right=" + this.right + ", bottom=" + this.bottom + ')';
        }

        public Slot(float f, float f2, float f3, float f4) {
            this.left = f;
            this.top = f2;
            this.right = f3;
            this.bottom = f4;
        }
    }

    /* JADX INFO: compiled from: FrameoCollageRenderer.kt */
    @Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B\u001b\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\u0002\u0010\u0007J\t\u0010\f\u001a\u00020\u0003HÆ\u0003J\u000f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005HÆ\u0003J#\u0010\u000e\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\u000e\b\u0002\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005HÆ\u0001J\u0013\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0012\u001a\u00020\u0013HÖ\u0001J\t\u0010\u0014\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0017\u0010\u0004\u001a\b\u0012\u0004\u0012\u00020\u00060\u0005¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000b¨\u0006\u0015"}, d2 = {"Lcom/weatherstartv/FrameoCollageRenderer$Layout;", "", "name", "", "slots", "", "Lcom/weatherstartv/FrameoCollageRenderer$Slot;", "(Ljava/lang/String;Ljava/util/List;)V", "getName", "()Ljava/lang/String;", "getSlots", "()Ljava/util/List;", "component1", "component2", "copy", "equals", "", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class Layout {
        private final String name;
        private final List<Slot> slots;

        /* JADX WARN: Multi-variable type inference failed */
        public static /* synthetic */ Layout copy$default(Layout layout, String str, List list, int i, Object obj) {
            if ((i & 1) != 0) {
                str = layout.name;
            }
            if ((i & 2) != 0) {
                list = layout.slots;
            }
            return layout.copy(str, list);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getName() {
            return this.name;
        }

        public final List<Slot> component2() {
            return this.slots;
        }

        public final Layout copy(String name, List<Slot> slots) {
            Intrinsics.checkNotNullParameter(name, "name");
            Intrinsics.checkNotNullParameter(slots, "slots");
            return new Layout(name, slots);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Layout)) {
                return false;
            }
            Layout layout = (Layout) other;
            return Intrinsics.areEqual(this.name, layout.name) && Intrinsics.areEqual(this.slots, layout.slots);
        }

        public final String getName() {
            return this.name;
        }

        public final List<Slot> getSlots() {
            return this.slots;
        }

        public int hashCode() {
            return (this.name.hashCode() * 31) + this.slots.hashCode();
        }

        public String toString() {
            return "Layout(name=" + this.name + ", slots=" + this.slots + ')';
        }

        public Layout(String name, List<Slot> slots) {
            Intrinsics.checkNotNullParameter(name, "name");
            Intrinsics.checkNotNullParameter(slots, "slots");
            this.name = name;
            this.slots = slots;
        }
    }

    public final Bitmap render(List<Bitmap> photos, int width, int height, Random random, List<float[]> focusPoints, List<String> dates, Typeface handwritingFont) {
        Intrinsics.checkNotNullParameter(photos, "photos");
        Intrinsics.checkNotNullParameter(random, "random");
        if (photos.size() < 2 || width <= 0 || height <= 0) {
            return null;
        }
        int iNextInt = random.nextInt(6);
        if (iNextInt == 0 || iNextInt == 1) {
            return renderCollage(photos, width, height, random, focusPoints);
        }
        if (iNextInt == 2) {
            return renderPolaroid(photos, width, height, random, focusPoints, dates, handwritingFont);
        }
        if (iNextInt == 3) {
            return renderPhotoBooth(photos, width, height, random, focusPoints);
        }
        if (iNextInt == 4) {
            return renderFilmStrip$default(this, photos, width, height, random, focusPoints, null, 32, null);
        }
        return renderPictureInPicture(photos, width, height, random, focusPoints);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ Bitmap renderCollage$default(FrameoCollageRenderer frameoCollageRenderer, List list, int i, int i2, Random random, List list2, int i3, Object obj) {
        if ((i3 & 8) != 0) {
            random = new Random();
        }
        Random random2 = random;
        if ((i3 & 16) != 0) {
            list2 = null;
        }
        return frameoCollageRenderer.renderCollage(list, i, i2, random2, list2);
    }

    public final Bitmap renderCollage(List<Bitmap> photos, int width, int height, Random random, List<float[]> focusPoints) {
        Layout layout;
        Bitmap bitmapSafeCreateBitmap$app_release;
        Intrinsics.checkNotNullParameter(photos, "photos");
        Intrinsics.checkNotNullParameter(random, "random");
        List<Layout> list = layouts.get(Integer.valueOf(RangesKt.coerceIn(photos.size(), 2, 4)));
        if (list == null || (layout = list.get(random.nextInt(list.size()))) == null || (bitmapSafeCreateBitmap$app_release = safeCreateBitmap$app_release(width, height)) == null) {
            return null;
        }
        Canvas canvas = new Canvas(bitmapSafeCreateBitmap$app_release);
        canvas.drawColor(ViewCompat.MEASURED_STATE_MASK);
        List<Bitmap> listAssignPhotosToSlots = assignPhotosToSlots(CollectionsKt.take(photos, layout.getSlots().size()), layout.getSlots(), width, height);
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listAssignPhotosToSlots, 10));
        Iterator<T> it = listAssignPhotosToSlots.iterator();
        while (it.hasNext()) {
            arrayList.add(focusPoints != null ? (float[]) CollectionsKt.getOrNull(focusPoints, photos.indexOf((Bitmap) it.next())) : null);
        }
        ArrayList arrayList2 = arrayList;
        int i = 0;
        for (Object obj : listAssignPhotosToSlots) {
            int i2 = i + 1;
            if (i < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            Bitmap bitmap = (Bitmap) obj;
            Slot slot = layout.getSlots().get(i);
            float f = width;
            float f2 = height;
            RectF rectF = new RectF(slot.getLeft() * f, slot.getTop() * f2, f * slot.getRight(), slot.getBottom() * f2);
            canvas.drawBitmap(bitmap, INSTANCE.smartCropRect$app_release(bitmap.getWidth(), bitmap.getHeight(), (int) rectF.width(), (int) rectF.height(), (float[]) CollectionsKt.getOrNull(arrayList2, i)), rectF, paint);
            i = i2;
        }
        return bitmapSafeCreateBitmap$app_release;
    }

    public final Bitmap renderPolaroid(List<Bitmap> photos, int width, int height, Random random, List<float[]> focusPoints, List<String> dates, Typeface handwritingFont) {
        List<Bitmap> photos2 = photos;
        int i = width;
        Intrinsics.checkNotNullParameter(photos2, "photos");
        Intrinsics.checkNotNullParameter(random, "random");
        Bitmap bitmapSafeCreateBitmap$app_release = safeCreateBitmap$app_release(i, height);
        if (bitmapSafeCreateBitmap$app_release == null) {
            return null;
        }
        Canvas canvas = new Canvas(bitmapSafeCreateBitmap$app_release);
        float f = height;
        LinearGradient linearGradient = new LinearGradient(0.0f, 0.0f, 0.0f, f, new int[]{-14018032, -15398646}, (float[]) null, Shader.TileMode.CLAMP);
        float f2 = i;
        Paint paint2 = new Paint();
        paint2.setShader(linearGradient);
        Unit unit = Unit.INSTANCE;
        canvas.drawRect(0.0f, 0.0f, f2, f, paint2);
        Paint paint3 = new Paint();
        paint3.setStyle(Paint.Style.FILL);
        for (int i2 = 0; i2 < 350; i2++) {
            paint3.setColor((random.nextInt(24) << 24) | 13213802);
            canvas.drawCircle(random.nextFloat() * f2, random.nextFloat() * f, random.nextFloat() * 1.6f, paint3);
        }
        PhotoComposer.INSTANCE.vignette(canvas, new RectF(0.0f, 0.0f, f2, f), 102);
        int iMin = Math.min(photos.size(), 3);
        int i3 = (int) (iMin == 1 ? f * 0.62f : f2 * 0.36f);
        float f3 = i3;
        int i4 = (int) (f3 * 0.06f);
        int i5 = (int) (f3 * 0.26f);
        int i6 = i4 + (i3 - (i4 * 2)) + i5;
        float f4 = iMin == 1 ? 0.0f : (f2 - (0.9f * f3)) / iMin;
        float f5 = (height - i6) / 2.0f;
        int i7 = 0;
        while (i7 < iMin) {
            Bitmap bitmap = photos2.get(i7);
            float[] fArr = focusPoints != 0 ? (float[]) CollectionsKt.getOrNull(focusPoints, i7) : null;
            String str = dates != 0 ? (String) CollectionsKt.getOrNull(dates, i7) : null;
            float fNextFloat = ((random.nextFloat() * 0.6f) + 0.25f) * 11.0f * (i7 % 2 == 0 ? -1.0f : 1.0f);
            String str2 = str;
            float fNextFloat2 = iMin == 1 ? (i - i3) / 2.0f : (i7 * f4) + (f3 * 0.05f) + ((random.nextFloat() - 0.5f) * 30.0f);
            float fNextFloat3 = f5 + ((random.nextFloat() - 0.5f) * 44.0f);
            canvas.save();
            float f6 = f3 / 2.0f;
            float f7 = f3;
            float f8 = i6 / 2.0f;
            canvas.translate(fNextFloat2 + f6, fNextFloat3 + f8);
            canvas.rotate(fNextFloat);
            float f9 = -i3;
            float f10 = f9 / 2.0f;
            float f11 = (-i6) / 2.0f;
            RectF rectF = new RectF(f10, f11, f6, f8);
            int i8 = i7;
            Paint paint4 = new Paint(1);
            paint4.setColor(1711276032);
            paint4.setMaskFilter(new BlurMaskFilter(18.0f, BlurMaskFilter.Blur.NORMAL));
            int i9 = i6;
            int i10 = iMin;
            int i11 = i3;
            Canvas canvas2 = canvas;
            canvas.drawRect(rectF.left + 6.0f, rectF.top + 10.0f, rectF.right + 6.0f, rectF.bottom + 10.0f, paint4);
            int iLongValue = (int) new Long[]{4294505704L, 4294637290L, 4294834409L, 4294373860L}[random.nextInt(4)].longValue();
            Paint paint5 = new Paint(1);
            paint5.setColor(iLongValue);
            canvas2.drawRect(rectF, paint5);
            float f12 = i4;
            float f13 = f10 + f12;
            float f14 = f11 + f12;
            float f15 = f6 - f12;
            float f16 = i5;
            float f17 = f8 - f16;
            int i12 = i4;
            int i13 = i5;
            Rect rectSmartCropRect$app_release = smartCropRect$app_release(bitmap.getWidth(), bitmap.getHeight(), (int) (f15 - f13), (int) (f17 - f14), fArr);
            Paint paint6 = new Paint(paint);
            paint6.setColorFilter(PhotoComposer.INSTANCE.getFilmTone());
            canvas2.drawBitmap(bitmap, rectSmartCropRect$app_release, new RectF(f13, f14, f15, f17), paint6);
            PhotoComposer.INSTANCE.vignette(canvas2, new RectF(f13, f14, f15, f17), 72);
            Paint paint7 = new Paint(1);
            paint7.setStyle(Paint.Style.STROKE);
            paint7.setStrokeWidth(1.5f);
            paint7.setColor(855638016);
            canvas2.drawRect(f13, f14, f15, f17, paint7);
            String polaroidDate = formatPolaroidDate(str2);
            Paint paint8 = new Paint(1);
            paint8.setColor(-14015200);
            paint8.setTextSize(0.42f * f16);
            paint8.setTypeface(handwritingFont == null ? Typeface.create("cursive", 0) : handwritingFont);
            paint8.setTextAlign(Paint.Align.CENTER);
            paint8.setShadowLayer(0.6f, 0.0f, 0.4f, 570425344);
            float fNextFloat4 = (random.nextFloat() - 0.5f) * f7 * 0.05f;
            String strYearsAgoToday = PhotoComposer.INSTANCE.yearsAgoToday(str2);
            canvas2.drawText(polaroidDate, fNextFloat4, f8 - ((strYearsAgoToday != null ? 0.46f : 0.34f) * f16), paint8);
            if (strYearsAgoToday != null) {
                Paint paint9 = new Paint(paint8);
                paint9.setColor(-6673621);
                paint9.setTextSize(0.3f * f16);
                canvas2.drawText(strYearsAgoToday, fNextFloat4, f8 - (0.14f * f16), paint9);
            }
            if (random.nextInt(3) == 0) {
                Paint paint10 = new Paint(1);
                paint10.setColor((int) new Long[]{3439321226L, 3434666239L, 3439309747L, 3435718345L}[random.nextInt(4)].longValue());
                canvas2.save();
                int iNextInt = random.nextInt(2);
                canvas2.translate(iNextInt == 0 ? f10 : f6, f11);
                canvas2.rotate(iNextInt == 0 ? -28.0f : 28.0f);
                float f18 = f9 * 0.15f;
                float f19 = f7 * 0.15f;
                canvas2.drawRect(f18, -10.0f, f19, 22.0f, paint10);
                Paint paint11 = new Paint();
                paint11.setShader(new LinearGradient(f18, -10.0f, f19, 22.0f, new int[]{ViewCompat.MEASURED_SIZE_MASK, 1157627903, ViewCompat.MEASURED_SIZE_MASK}, new float[]{0.0f, 0.5f, 1.0f}, Shader.TileMode.CLAMP));
                canvas2.drawRect(f18, -10.0f, f19, 22.0f, paint11);
                canvas2.restore();
            }
            canvas2.restore();
            i7 = i8 + 1;
            photos2 = photos;
            i = width;
            canvas = canvas2;
            i6 = i9;
            f3 = f7;
            iMin = i10;
            i5 = i13;
            i3 = i11;
            i4 = i12;
        }
        return bitmapSafeCreateBitmap$app_release;
    }

    private final String formatPolaroidDate(String exifRaw) {
        String str = exifRaw;
        if (str == null || StringsKt.isBlank(str) || exifRaw.length() < 10) {
            return "";
        }
        try {
            String strSubstring = exifRaw.substring(0, 10);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
            List listSplit$default = StringsKt.split$default((CharSequence) strSubstring, new String[]{":"}, false, 0, 6, (Object) null);
            if (listSplit$default.size() != 3) {
                return StringsKt.take(exifRaw, 10);
            }
            int i = Integer.parseInt((String) listSplit$default.get(0));
            int i2 = Integer.parseInt((String) listSplit$default.get(1));
            int i3 = Integer.parseInt((String) listSplit$default.get(2));
            Calendar calendar = Calendar.getInstance();
            calendar.set(i, i2 - 1, i3);
            String str2 = new SimpleDateFormat("MMM d, yyyy", Locale.US).format(calendar.getTime());
            Intrinsics.checkNotNull(str2);
            return str2;
        } catch (Exception unused) {
            return StringsKt.take(exifRaw, 10);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ Bitmap renderPhotoBooth$default(FrameoCollageRenderer frameoCollageRenderer, List list, int i, int i2, Random random, List list2, int i3, Object obj) {
        if ((i3 & 8) != 0) {
            random = new Random();
        }
        Random random2 = random;
        if ((i3 & 16) != 0) {
            list2 = null;
        }
        return frameoCollageRenderer.renderPhotoBooth(list, i, i2, random2, list2);
    }

    public final Bitmap renderPhotoBooth(List<Bitmap> photos, int width, int height, Random random, List<float[]> focusPoints) {
        List<Bitmap> photos2 = photos;
        Intrinsics.checkNotNullParameter(photos2, "photos");
        Intrinsics.checkNotNullParameter(random, "random");
        int i = (int) (height * 2.5f);
        Bitmap bitmapSafeCreateBitmap$app_release = safeCreateBitmap$app_release(width, i);
        if (bitmapSafeCreateBitmap$app_release == null) {
            return null;
        }
        Canvas canvas = new Canvas(bitmapSafeCreateBitmap$app_release);
        canvas.drawColor(-7640246);
        Paint paint2 = new Paint();
        paint2.setStyle(Paint.Style.FILL);
        for (int i2 = 0; i2 < 600; i2++) {
            paint2.setColor((random.nextInt(32) << 16) + 268435456 + (random.nextInt(16) << 8));
            canvas.drawCircle(random.nextFloat() * width, random.nextFloat() * i, (random.nextFloat() * 3.0f) + 0.5f, paint2);
        }
        paint2.setColor(402653184);
        for (int i3 = 0; i3 < 300; i3++) {
            canvas.drawCircle(random.nextFloat() * width, random.nextFloat() * i, random.nextFloat() * 2.0f, paint2);
        }
        int iMin = Math.min(photos.size(), 4);
        int i4 = (int) (width * 0.55f);
        float f = i4;
        int i5 = (int) (0.05f * f);
        int i6 = (int) (0.1f * f);
        int i7 = (int) (f * 0.015f);
        int i8 = i5 * 2;
        int i9 = i4 - i8;
        float f2 = i9;
        int i10 = (int) (f2 * 0.75f);
        int i11 = i6 + i8 + (iMin * i10) + ((iMin - 1) * i7) + ((int) (f * 0.12f));
        float fNextFloat = (random.nextFloat() - 0.5f) * 3.0f;
        canvas.save();
        float f3 = f / 2.0f;
        float f4 = i11 / 2.0f;
        canvas.translate(((width - i4) / 2.0f) + f3, ((i - i11) / 2.0f) + f4);
        canvas.rotate(fNextFloat);
        Paint paint3 = new Paint(1);
        paint3.setColor(-3394765);
        Paint paint4 = new Paint(1);
        paint4.setColor(Ints.MAX_POWER_OF_TWO);
        float f5 = (-i11) / 2.0f;
        canvas.drawCircle(2.0f, f5 - 4.0f, 10.0f, paint4);
        canvas.drawCircle(0.0f, f5 - 6.0f, 8.0f, paint3);
        Paint paint5 = new Paint(1);
        paint5.setColor(-30584);
        Unit unit = Unit.INSTANCE;
        canvas.drawCircle(-2.0f, f5 - 8.0f, 3.0f, paint5);
        Paint paint6 = new Paint();
        paint6.setShadowLayer(14.0f, 5.0f, 5.0f, 1342177280);
        float f6 = (-i4) / 2.0f;
        canvas.drawRect(f6, f5, f3, f4, paint6);
        Paint paint7 = new Paint();
        paint7.setColor(-658707);
        Unit unit2 = Unit.INSTANCE;
        canvas.drawRect(f6, f5, f3, f4, paint7);
        Paint paint8 = new Paint(1);
        paint8.setColor(-13421773);
        float f7 = i6;
        paint8.setTextSize(0.65f * f7);
        paint8.setTypeface(Typeface.create("sans-serif-condensed", 1));
        paint8.setTextAlign(Paint.Align.CENTER);
        paint8.setLetterSpacing(0.12f);
        canvas.drawText("PHOTO BOOTH", 0.0f, f5 + (0.75f * f7), paint8);
        Paint paint9 = new Paint(1);
        paint9.setColor(-7829368);
        paint9.setTextSize(0.38f * f7);
        paint9.setTypeface(Typeface.create("sans-serif-light", 0));
        paint9.setTextAlign(Paint.Align.CENTER);
        canvas.drawText(new SimpleDateFormat("MMMM d, yyyy", Locale.US).format(new Date()), 0.0f, f5 + (1.15f * f7), paint9);
        float f8 = i5;
        float f9 = f5 + f7 + f8 + (f * 0.04f);
        int i12 = 0;
        while (i12 < iMin) {
            Bitmap bitmap = photos2.get(i12 % photos.size());
            float f10 = f9 + ((i10 + i7) * i12);
            float f11 = f6 + f8;
            canvas.drawBitmap(bitmap, smartCropRect$app_release(bitmap.getWidth(), bitmap.getHeight(), i9, i10, focusPoints != null ? (float[]) CollectionsKt.getOrNull(focusPoints, i12 % photos.size()) : null), new RectF(f11, f10, f11 + f2, f10 + i10), paint);
            i12++;
            photos2 = photos;
            f8 = f8;
        }
        canvas.restore();
        return bitmapSafeCreateBitmap$app_release;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ Bitmap renderFilmStrip$default(FrameoCollageRenderer frameoCollageRenderer, List list, int i, int i2, Random random, List list2, List list3, int i3, Object obj) {
        if ((i3 & 8) != 0) {
            random = new Random();
        }
        return frameoCollageRenderer.renderFilmStrip(list, i, i2, random, (i3 & 16) != 0 ? null : list2, (i3 & 32) != 0 ? null : list3);
    }

    /* JADX WARN: Code duplicated, block: B:30:0x01d8  */
    public final Bitmap renderFilmStrip(List<Bitmap> photos, int width, int height, Random random, List<float[]> focusPoints, List<String> dates) {
        Object next;
        Object next2;
        String upperCase;
        String str;
        List<Bitmap> photos2 = photos;
        Intrinsics.checkNotNullParameter(photos2, "photos");
        Intrinsics.checkNotNullParameter(random, "random");
        Bitmap bitmapSafeCreateBitmap$app_release = safeCreateBitmap$app_release(width, height);
        if (bitmapSafeCreateBitmap$app_release == null) {
            return null;
        }
        Canvas canvas = new Canvas(bitmapSafeCreateBitmap$app_release);
        canvas.drawColor(-16116704);
        int iMin = Math.min(photos.size(), 4);
        int i = (int) (height * 0.72f);
        float f = (height - i) / 2.0f;
        float f2 = i;
        int i2 = (int) (0.08f * f2);
        int i3 = i - (i2 * 2);
        float f3 = width;
        float f4 = (f3 - 20.0f) / iMin;
        Paint paint2 = new Paint();
        paint2.setColor(-15066598);
        Paint paint3 = new Paint(1);
        paint3.setColor(-14013910);
        float f5 = f + f2;
        canvas.drawRect(0.0f, f, f3, f5, paint2);
        float f6 = i2;
        float f7 = 0.55f * f6;
        float f8 = 10.0f;
        while (f8 < f3) {
            float f9 = (f6 - f7) / 2.0f;
            float f10 = 14.0f + f8;
            float f11 = (f6 + f7) / 2.0f;
            float f12 = f3;
            RectF rectF = new RectF(f8, f + f9, f10, f + f11);
            RectF rectF2 = new RectF(f8, f5 - f11, f10, f5 - f9);
            canvas.drawRoundRect(rectF, 3.0f, 3.0f, paint3);
            canvas.drawRoundRect(rectF2, 3.0f, 3.0f, paint3);
            f8 += 28.0f;
            f3 = f12;
        }
        int i4 = 0;
        while (i4 < iMin) {
            Bitmap bitmap = photos2.get(i4 % photos.size());
            float f13 = (i4 * f4) + 4.0f;
            int i5 = (int) (f4 - 8.0f);
            Rect rectSmartCropRect$app_release = smartCropRect$app_release(bitmap.getWidth(), bitmap.getHeight(), i5, i3, focusPoints != null ? (float[]) CollectionsKt.getOrNull(focusPoints, i4 % photos.size()) : null);
            float f14 = f + f6;
            RectF rectF3 = new RectF(f13, f14, f13 + i5, i3 + f14);
            Paint paint4 = new Paint(paint);
            paint4.setColorFilter(PhotoComposer.INSTANCE.getFilmTone());
            Unit unit = Unit.INSTANCE;
            canvas.drawBitmap(bitmap, rectSmartCropRect$app_release, rectF3, paint4);
            PhotoComposer.INSTANCE.vignette(canvas, rectF3, 56);
            i4++;
            photos2 = photos;
        }
        Paint paint5 = new Paint(1);
        paint5.setColor(-7640812);
        paint5.setTextSize(0.4f * f6);
        paint5.setTypeface(Typeface.create("sans-serif-condensed", 1));
        paint5.setLetterSpacing(0.3f);
        canvas.drawText("FREEMEO  400", 12.0f, f5 - (0.25f * f6), paint5);
        Paint paint6 = new Paint(1);
        paint6.setColor(-7640812);
        paint6.setTextSize(0.35f * f6);
        paint6.setTypeface(Typeface.MONOSPACE);
        int i6 = 0;
        while (i6 < iMin) {
            Calendar exif = PhotoComposer.INSTANCE.parseExif(dates != null ? (String) CollectionsKt.getOrNull(dates, i6 % photos.size()) : null);
            Integer numValueOf = exif != null ? Integer.valueOf(exif.get(1)) : null;
            StringBuilder sb = new StringBuilder();
            int i7 = i6 + 1;
            String str2 = String.format("%02d", Arrays.copyOf(new Object[]{Integer.valueOf(i7)}, 1));
            Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
            sb.append(str2);
            if (numValueOf != null) {
                str = " · " + numValueOf.intValue();
                if (str == null) {
                    str = "";
                }
            } else {
                str = "";
            }
            sb.append(str);
            canvas.drawText(sb.toString(), (i6 * f4) + (f4 / 2.0f), f5 - (f6 * 0.3f), paint6);
            i6 = i7;
        }
        List<String> listEmptyList = dates == null ? CollectionsKt.emptyList() : dates;
        ArrayList arrayList = new ArrayList();
        Iterator<T> it = listEmptyList.iterator();
        while (it.hasNext()) {
            Calendar exif2 = PhotoComposer.INSTANCE.parseExif((String) it.next());
            if (exif2 != null) {
                arrayList.add(exif2);
            }
        }
        ArrayList arrayList2 = arrayList;
        if (!arrayList2.isEmpty()) {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MMM yyyy", Locale.US);
            ArrayList arrayList3 = arrayList2;
            Iterator it2 = arrayList3.iterator();
            if (it2.hasNext()) {
                next = it2.next();
                if (it2.hasNext()) {
                    long timeInMillis = ((Calendar) next).getTimeInMillis();
                    do {
                        Object next3 = it2.next();
                        long timeInMillis2 = ((Calendar) next3).getTimeInMillis();
                        if (timeInMillis > timeInMillis2) {
                            next = next3;
                            timeInMillis = timeInMillis2;
                        }
                    } while (it2.hasNext());
                }
            } else {
                next = null;
            }
            Intrinsics.checkNotNull(next);
            String str3 = simpleDateFormat.format(((Calendar) next).getTime());
            Iterator it3 = arrayList3.iterator();
            if (it3.hasNext()) {
                next2 = it3.next();
                if (it3.hasNext()) {
                    long timeInMillis3 = ((Calendar) next2).getTimeInMillis();
                    do {
                        Object next4 = it3.next();
                        long timeInMillis4 = ((Calendar) next4).getTimeInMillis();
                        if (timeInMillis3 < timeInMillis4) {
                            next2 = next4;
                            timeInMillis3 = timeInMillis4;
                        }
                    } while (it3.hasNext());
                }
            } else {
                next2 = null;
            }
            Intrinsics.checkNotNull(next2);
            String str4 = simpleDateFormat.format(((Calendar) next2).getTime());
            if (Intrinsics.areEqual(str3, str4)) {
                Intrinsics.checkNotNull(str3);
                upperCase = str3.toUpperCase(Locale.ROOT);
            } else {
                upperCase = (str3 + " – " + str4).toUpperCase(Locale.ROOT);
            }
            Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
            canvas.drawText(upperCase, 12.0f, f + (f6 * 0.7f), paint5);
        }
        return bitmapSafeCreateBitmap$app_release;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ Bitmap renderMagazine$default(FrameoCollageRenderer frameoCollageRenderer, List list, int i, int i2, Random random, List list2, List list3, int i3, Object obj) {
        if ((i3 & 8) != 0) {
            random = new Random();
        }
        return frameoCollageRenderer.renderMagazine(list, i, i2, random, (i3 & 16) != 0 ? null : list2, (i3 & 32) != 0 ? null : list3);
    }

    /* JADX WARN: Code duplicated, block: B:22:0x0190  */
    public final Bitmap renderMagazine(List<Bitmap> photos, int width, int height, Random random, List<float[]> focusPoints, List<String> dates) {
        String str;
        String upperCase;
        Intrinsics.checkNotNullParameter(photos, "photos");
        Intrinsics.checkNotNullParameter(random, "random");
        Bitmap bitmapSafeCreateBitmap$app_release = safeCreateBitmap$app_release(width, height);
        if (bitmapSafeCreateBitmap$app_release == null) {
            return null;
        }
        Canvas canvas = new Canvas(bitmapSafeCreateBitmap$app_release);
        Bitmap bitmap = photos.get(0);
        float f = width;
        float f2 = height;
        canvas.drawBitmap(bitmap, smartCropRect$app_release(bitmap.getWidth(), bitmap.getHeight(), width, height, focusPoints != null ? (float[]) CollectionsKt.getOrNull(focusPoints, 0) : null), new RectF(0.0f, 0.0f, f, f2), paint);
        Paint paint2 = new Paint();
        paint2.setShader(new LinearGradient(0.0f, f2 * 0.4f, 0.0f, f2, 0, -872415232, Shader.TileMode.CLAMP));
        canvas.drawRect(0.0f, 0.0f, f, f2, paint2);
        Paint paint3 = new Paint();
        float f3 = f2 * 0.2f;
        paint3.setShader(new LinearGradient(0.0f, 0.0f, 0.0f, f3, -2013265920, 0, Shader.TileMode.CLAMP));
        canvas.drawRect(0.0f, 0.0f, f, f3, paint3);
        Paint paint4 = new Paint(1);
        paint4.setColor(-722692);
        paint4.setTextSize(f2 * 0.05f);
        paint4.setTypeface(Typeface.create("sans-serif", 1));
        paint4.setLetterSpacing(0.2f);
        float f4 = f * 0.05f;
        canvas.drawText("ON THE 8'S", f4, 0.08f * f2, paint4);
        Paint paint5 = new Paint(1);
        paint5.setColor(-857161394);
        paint5.setTextSize(0.03f * f2);
        paint5.setTypeface(Typeface.create("sans-serif-light", 0));
        paint5.setLetterSpacing(0.1f);
        Calendar exif = PhotoComposer.INSTANCE.parseExif(dates != null ? (String) CollectionsKt.getOrNull(dates, 0) : null);
        if (exif == null || (str = new SimpleDateFormat("MMMM yyyy", Locale.US).format(exif.getTime())) == null) {
            str = new SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.US).format(new Date());
        }
        Intrinsics.checkNotNull(str);
        String upperCase2 = str.toUpperCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(upperCase2, "toUpperCase(...)");
        canvas.drawText(upperCase2, f4, 0.13f * f2, paint5);
        Paint paint6 = new Paint(1);
        paint6.setColor(-722692);
        paint6.setTextSize(0.055f * f2);
        paint6.setTypeface(Typeface.create("sans-serif-condensed", 1));
        paint6.setShadowLayer(8.0f, 0.0f, 3.0f, -1728053248);
        if (exif != null) {
            upperCase = (PhotoComposer.INSTANCE.season(exif) + ' ' + exif.get(1)).toUpperCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
            if (upperCase == null) {
                upperCase = "THIS MOMENT";
            }
        } else {
            upperCase = "THIS MOMENT";
        }
        canvas.drawText(upperCase, f4, 0.88f * f2, paint6);
        Paint paint7 = new Paint(1);
        paint7.setColor(-571148036);
        paint7.setTextSize(0.028f * f2);
        paint7.setTypeface(Typeface.create("sans-serif-light", 0));
        paint7.setShadowLayer(6.0f, 0.0f, 2.0f, -1728053248);
        String strYearsAgoToday = PhotoComposer.INSTANCE.yearsAgoToday(dates != null ? (String) CollectionsKt.getOrNull(dates, 0) : null);
        if (strYearsAgoToday == null) {
            String str2 = exif != null ? new SimpleDateFormat("EEEE, MMMM d", Locale.US).format(exif.getTime()) : null;
            strYearsAgoToday = str2 == null ? "" : str2;
        }
        if (true ^ StringsKt.isBlank(strYearsAgoToday)) {
            canvas.drawText(strYearsAgoToday, f4, f2 * 0.93f, paint7);
        }
        return bitmapSafeCreateBitmap$app_release;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ Bitmap renderPictureInPicture$default(FrameoCollageRenderer frameoCollageRenderer, List list, int i, int i2, Random random, List list2, int i3, Object obj) {
        if ((i3 & 8) != 0) {
            random = new Random();
        }
        Random random2 = random;
        if ((i3 & 16) != 0) {
            list2 = null;
        }
        return frameoCollageRenderer.renderPictureInPicture(list, i, i2, random2, list2);
    }

    public final Bitmap renderPictureInPicture(List<Bitmap> photos, int width, int height, Random random, List<float[]> focusPoints) {
        Bitmap bitmapSafeCreateBitmap$app_release;
        Intrinsics.checkNotNullParameter(photos, "photos");
        Intrinsics.checkNotNullParameter(random, "random");
        if (photos.size() < 2 || (bitmapSafeCreateBitmap$app_release = safeCreateBitmap$app_release(width, height)) == null) {
            return null;
        }
        Canvas canvas = new Canvas(bitmapSafeCreateBitmap$app_release);
        Rect rectSmartCropRect$app_release = smartCropRect$app_release(photos.get(0).getWidth(), photos.get(0).getHeight(), width, height, focusPoints != null ? (float[]) CollectionsKt.getOrNull(focusPoints, 0) : null);
        Bitmap bitmap = photos.get(0);
        float f = width;
        float f2 = height;
        RectF rectF = new RectF(0.0f, 0.0f, f, f2);
        Paint paint2 = paint;
        canvas.drawBitmap(bitmap, rectSmartCropRect$app_release, rectF, paint2);
        int i = (int) (0.3f * f);
        int i2 = (int) (0.35f * f2);
        float f3 = 0.04f * f;
        int iNextInt = random.nextInt(4);
        float f4 = (iNextInt == 0 || iNextInt == 2) ? f3 : (f - f3) - i;
        if (iNextInt != 0 && iNextInt != 1) {
            f3 = (f2 - f3) - i2;
        }
        float f5 = f3;
        Paint paint3 = new Paint();
        paint3.setShadowLayer(10.0f, 3.0f, 3.0f, 1610612736);
        float f6 = f4 - 6.0f;
        float f7 = f5 - 6.0f;
        float f8 = f4 + i;
        float f9 = f8 + 6.0f;
        float f10 = f5 + i2;
        float f11 = f10 + 6.0f;
        canvas.drawRect(f6, f7, f9, f11, paint3);
        Paint paint4 = new Paint();
        paint4.setColor(-1);
        canvas.drawRect(f6, f7, f9, f11, paint4);
        canvas.drawBitmap(photos.get(1), smartCropRect$app_release(photos.get(1).getWidth(), photos.get(1).getHeight(), i, i2, focusPoints != null ? (float[]) CollectionsKt.getOrNull(focusPoints, 1) : null), new RectF(f4, f5, f8, f10), paint2);
        return bitmapSafeCreateBitmap$app_release;
    }

    private final List<Bitmap> assignPhotosToSlots(List<Bitmap> photos, List<Slot> slots, int width, int height) {
        int iMin = Math.min(photos.size(), slots.size());
        if (iMin < 2) {
            return photos;
        }
        List<Slot> listTake = CollectionsKt.take(slots, iMin);
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listTake, 10));
        for (Slot slot : listTake) {
            float right = (slot.getRight() - slot.getLeft()) * width;
            float bottom = (slot.getBottom() - slot.getTop()) * height;
            arrayList.add(Float.valueOf(bottom > 0.0f ? right / bottom : 1.0f));
        }
        final ArrayList arrayList2 = arrayList;
        List listSortedWith = CollectionsKt.sortedWith(CollectionsKt.take(photos, iMin), new Comparator() { // from class: com.weatherstartv.FrameoCollageRenderer$assignPhotosToSlots$$inlined$sortedBy$1
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Comparator
            public final int compare(T t, T t2) {
                Bitmap bitmap = (Bitmap) t;
                Bitmap bitmap2 = (Bitmap) t2;
                return ComparisonsKt.compareValues(Float.valueOf(bitmap.getWidth() / bitmap.getHeight()), Float.valueOf(bitmap2.getWidth() / bitmap2.getHeight()));
            }
        });
        List listSortedWith2 = CollectionsKt.sortedWith(RangesKt.until(0, iMin), new Comparator() { // from class: com.weatherstartv.FrameoCollageRenderer$assignPhotosToSlots$$inlined$sortedBy$2
            /* JADX WARN: Multi-variable type inference failed */
            @Override // java.util.Comparator
            public final int compare(T t, T t2) {
                return ComparisonsKt.compareValues((Float) arrayList2.get(((Number) t).intValue()), (Float) arrayList2.get(((Number) t2).intValue()));
            }
        });
        Bitmap[] bitmapArr = new Bitmap[iMin];
        int i = 0;
        for (Object obj : listSortedWith) {
            int i2 = i + 1;
            if (i < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            bitmapArr[((Number) listSortedWith2.get(i)).intValue()] = (Bitmap) obj;
            i = i2;
        }
        ArrayList arrayList3 = new ArrayList(iMin);
        for (int i3 = 0; i3 < iMin; i3++) {
            Bitmap bitmap = bitmapArr[i3];
            Intrinsics.checkNotNull(bitmap);
            arrayList3.add(bitmap);
        }
        return arrayList3;
    }

    public final Rect smartCropRect$app_release(int srcW, int srcH, int dstW, int dstH, float[] focus) {
        float f;
        float f2 = srcW;
        float f3 = srcH;
        float f4 = f2 / f3;
        float f5 = dstW / dstH;
        float f6 = f4 > f5 ? f4 / f5 : f5 / f4;
        if (f4 > f5) {
            int i = (int) (f3 * f5);
            f = focus != null ? focus[0] : 0.5f;
            if (f6 > 2.5f) {
                f = (f * 0.6f) + 0.2f;
            }
            int iCoerceIn = RangesKt.coerceIn((int) ((f * f2) - (i / 2.0f)), 0, srcW - i);
            return new Rect(iCoerceIn, 0, i + iCoerceIn, srcH);
        }
        int i2 = (int) (f2 / f5);
        f = focus != null ? focus[1] : 0.5f;
        if (f6 > 2.5f) {
            f = (f * 0.6f) + 0.1f;
        }
        int iCoerceIn2 = RangesKt.coerceIn((int) ((f * f3) - (i2 / 2.0f)), 0, srcH - i2);
        return new Rect(0, iCoerceIn2, srcW, i2 + iCoerceIn2);
    }
}
