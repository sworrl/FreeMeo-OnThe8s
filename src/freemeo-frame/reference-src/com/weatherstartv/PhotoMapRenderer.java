package com.weatherstartv;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.Log;
import androidx.core.view.ViewCompat;
import com.google.common.net.HttpHeaders;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.io.ByteStreamsKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import org.json.JSONObject;

/* JADX INFO: compiled from: PhotoMapRenderer.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000j\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0006\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0007\bÆ\u0002\u0018\u00002\u00020\u0001:\u00046789B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0016\u0010\u000e\u001a\u00020\u000f2\f\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00120\u0011H\u0002JF\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00162\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00180\u00112\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u00042\u0006\u0010\u001c\u001a\u00020\u00042\u0006\u0010\u001d\u001a\u00020\u001a2\u0006\u0010\u001e\u001a\u00020\u001aH\u0002J&\u0010\u001f\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00162\f\u0010 \u001a\b\u0012\u0004\u0012\u00020\u00180\u00112\u0006\u0010\u0019\u001a\u00020\u001aH\u0002J*\u0010!\u001a\u0004\u0018\u00010\"2\u0006\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020\u00042\u0006\u0010&\u001a\u00020\u00042\u0006\u0010'\u001a\u00020\u0004H\u0002J\u0018\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020)2\u0006\u0010%\u001a\u00020\u0004H\u0002J\u0018\u0010+\u001a\u00020)2\u0006\u0010,\u001a\u00020)2\u0006\u0010%\u001a\u00020\u0004H\u0002J \u0010-\u001a\u00020\u00042\u0006\u0010.\u001a\u00020\u000f2\u0006\u0010\u001b\u001a\u00020\u00042\u0006\u0010\u001c\u001a\u00020\u0004H\u0002JR\u0010/\u001a\u0004\u0018\u00010\"2\u0006\u0010#\u001a\u00020$2\u0006\u0010\u001b\u001a\u00020\u00042\u0006\u0010\u001c\u001a\u00020\u00042\f\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00120\u00112\n\b\u0002\u00100\u001a\u0004\u0018\u00010\u00072\n\b\u0002\u00101\u001a\u0004\u0018\u00010\u00072\n\b\u0002\u00102\u001a\u0004\u0018\u000103J\u0018\u00104\u001a\u00020\u00072\u0006\u0010*\u001a\u00020)2\u0006\u0010,\u001a\u00020)H\u0002J\u0010\u00105\u001a\u00020\u00142\u0006\u0010#\u001a\u00020$H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000¨\u0006:"}, d2 = {"Lcom/weatherstartv/PhotoMapRenderer;", "", "()V", "MAX_ZOOM", "", "NOMINATIM_TIMEOUT_MS", "TAG", "", "TILE_CACHE_MAX_BYTES", "", "TILE_SIZE", "TILE_TIMEOUT_MS", "TILE_URL_TEMPLATE", "USER_AGENT", "boundingBox", "Lcom/weatherstartv/PhotoMapRenderer$Bounds;", "points", "", "Lcom/weatherstartv/PhotoMapRenderer$PointPhoto;", "drawCallouts", "", "canvas", "Landroid/graphics/Canvas;", "featured", "Lcom/weatherstartv/PhotoMapRenderer$PlacedPin;", "dotR", "", "width", "height", "headerH", "footerH", "drawDots", "pins", "fetchTile", "Landroid/graphics/Bitmap;", "context", "Landroid/content/Context;", "z", "x", "y", "latToWorldY", "", LocationBridge.KEY_LAT, "lonToWorldX", LocationBridge.KEY_LON, "pickZoom", "b", "render", "title", "locationLabel", "handwritingFont", "Landroid/graphics/Typeface;", "reverseGeocode", "trimTileCache", "Bounds", "PlacedPin", "Point", "PointPhoto", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PhotoMapRenderer {
    public static final PhotoMapRenderer INSTANCE = new PhotoMapRenderer();
    private static final int MAX_ZOOM = 15;
    private static final int NOMINATIM_TIMEOUT_MS = 3000;
    private static final String TAG = "PhotoMapRenderer";
    private static final long TILE_CACHE_MAX_BYTES = 31457280;
    private static final int TILE_SIZE = 256;
    private static final int TILE_TIMEOUT_MS = 6000;
    private static final String TILE_URL_TEMPLATE = "https://tile.openstreetmap.org/{z}/{x}/{y}.png";
    private static final String USER_AGENT = "OnThe8s/9.x (FreeMeo photo frame; +https://falcontechnix.com)";

    private final double lonToWorldX(double lon, int z) {
        return ((lon + 180.0d) / 360.0d) * ((double) (256 << z));
    }

    private PhotoMapRenderer() {
    }

    /* JADX INFO: compiled from: PhotoMapRenderer.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0006\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005J\t\u0010\t\u001a\u00020\u0003HÆ\u0003J\t\u0010\n\u001a\u00020\u0003HÆ\u0003J\u001d\u0010\u000b\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\f\u001a\u00020\r2\b\u0010\u000e\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u000f\u001a\u00020\u0010HÖ\u0001J\t\u0010\u0011\u001a\u00020\u0012HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\u0007¨\u0006\u0013"}, d2 = {"Lcom/weatherstartv/PhotoMapRenderer$Point;", "", LocationBridge.KEY_LAT, "", LocationBridge.KEY_LON, "(DD)V", "getLat", "()D", "getLon", "component1", "component2", "copy", "equals", "", "other", "hashCode", "", "toString", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class Point {
        private final double lat;
        private final double lon;

        public static /* synthetic */ Point copy$default(Point point, double d, double d2, int i, Object obj) {
            if ((i & 1) != 0) {
                d = point.lat;
            }
            if ((i & 2) != 0) {
                d2 = point.lon;
            }
            return point.copy(d, d2);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final double getLat() {
            return this.lat;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final double getLon() {
            return this.lon;
        }

        public final Point copy(double lat, double lon) {
            return new Point(lat, lon);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Point)) {
                return false;
            }
            Point point = (Point) other;
            return Double.compare(this.lat, point.lat) == 0 && Double.compare(this.lon, point.lon) == 0;
        }

        public final double getLat() {
            return this.lat;
        }

        public final double getLon() {
            return this.lon;
        }

        public int hashCode() {
            return (AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.lat) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.lon);
        }

        public String toString() {
            return "Point(lat=" + this.lat + ", lon=" + this.lon + ')';
        }

        public Point(double d, double d2) {
            this.lat = d;
            this.lon = d2;
        }
    }

    /* JADX INFO: compiled from: PhotoMapRenderer.kt */
    @Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B!\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0005\u001a\u0004\u0018\u00010\u0006¢\u0006\u0002\u0010\u0007J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J\u000b\u0010\u000f\u001a\u0004\u0018\u00010\u0006HÆ\u0003J)\u0010\u0010\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\n\b\u0002\u0010\u0005\u001a\u0004\u0018\u00010\u0006HÆ\u0001J\u0013\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0014\u001a\u00020\u0015HÖ\u0001J\t\u0010\u0016\u001a\u00020\u0017HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\tR\u0013\u0010\u0005\u001a\u0004\u0018\u00010\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\f¨\u0006\u0018"}, d2 = {"Lcom/weatherstartv/PhotoMapRenderer$PointPhoto;", "", LocationBridge.KEY_LAT, "", LocationBridge.KEY_LON, "thumb", "Landroid/graphics/Bitmap;", "(DDLandroid/graphics/Bitmap;)V", "getLat", "()D", "getLon", "getThumb", "()Landroid/graphics/Bitmap;", "component1", "component2", "component3", "copy", "equals", "", "other", "hashCode", "", "toString", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class PointPhoto {
        private final double lat;
        private final double lon;
        private final Bitmap thumb;

        public static /* synthetic */ PointPhoto copy$default(PointPhoto pointPhoto, double d, double d2, Bitmap bitmap, int i, Object obj) {
            if ((i & 1) != 0) {
                d = pointPhoto.lat;
            }
            double d3 = d;
            if ((i & 2) != 0) {
                d2 = pointPhoto.lon;
            }
            double d4 = d2;
            if ((i & 4) != 0) {
                bitmap = pointPhoto.thumb;
            }
            return pointPhoto.copy(d3, d4, bitmap);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final double getLat() {
            return this.lat;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final double getLon() {
            return this.lon;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final Bitmap getThumb() {
            return this.thumb;
        }

        public final PointPhoto copy(double lat, double lon, Bitmap thumb) {
            return new PointPhoto(lat, lon, thumb);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PointPhoto)) {
                return false;
            }
            PointPhoto pointPhoto = (PointPhoto) other;
            return Double.compare(this.lat, pointPhoto.lat) == 0 && Double.compare(this.lon, pointPhoto.lon) == 0 && Intrinsics.areEqual(this.thumb, pointPhoto.thumb);
        }

        public final double getLat() {
            return this.lat;
        }

        public final double getLon() {
            return this.lon;
        }

        public final Bitmap getThumb() {
            return this.thumb;
        }

        public int hashCode() {
            int iM = ((AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.lat) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.lon)) * 31;
            Bitmap bitmap = this.thumb;
            return iM + (bitmap == null ? 0 : bitmap.hashCode());
        }

        public String toString() {
            return "PointPhoto(lat=" + this.lat + ", lon=" + this.lon + ", thumb=" + this.thumb + ')';
        }

        public PointPhoto(double d, double d2, Bitmap bitmap) {
            this.lat = d;
            this.lon = d2;
            this.thumb = bitmap;
        }

        public /* synthetic */ PointPhoto(double d, double d2, Bitmap bitmap, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(d, d2, (i & 4) != 0 ? null : bitmap);
        }
    }

    /* JADX INFO: compiled from: PhotoMapRenderer.kt */
    @Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u000e\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0082\b\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0013\u001a\u00020\u0006HÆ\u0003J\t\u0010\u0014\u001a\u00020\bHÆ\u0003J1\u0010\u0015\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\bHÆ\u0001J\u0013\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0019\u001a\u00020\bHÖ\u0001J\t\u0010\u001a\u001a\u00020\u001bHÖ\u0001R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000f¨\u0006\u001c"}, d2 = {"Lcom/weatherstartv/PhotoMapRenderer$PlacedPin;", "", "px", "", "py", "point", "Lcom/weatherstartv/PhotoMapRenderer$PointPhoto;", "color", "", "(FFLcom/weatherstartv/PhotoMapRenderer$PointPhoto;I)V", "getColor", "()I", "getPoint", "()Lcom/weatherstartv/PhotoMapRenderer$PointPhoto;", "getPx", "()F", "getPy", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "toString", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final /* data */ class PlacedPin {
        private final int color;
        private final PointPhoto point;
        private final float px;
        private final float py;

        public static /* synthetic */ PlacedPin copy$default(PlacedPin placedPin, float f, float f2, PointPhoto pointPhoto, int i, int i2, Object obj) {
            if ((i2 & 1) != 0) {
                f = placedPin.px;
            }
            if ((i2 & 2) != 0) {
                f2 = placedPin.py;
            }
            if ((i2 & 4) != 0) {
                pointPhoto = placedPin.point;
            }
            if ((i2 & 8) != 0) {
                i = placedPin.color;
            }
            return placedPin.copy(f, f2, pointPhoto, i);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final float getPx() {
            return this.px;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final float getPy() {
            return this.py;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final PointPhoto getPoint() {
            return this.point;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final int getColor() {
            return this.color;
        }

        public final PlacedPin copy(float px, float py, PointPhoto point, int color) {
            Intrinsics.checkNotNullParameter(point, "point");
            return new PlacedPin(px, py, point, color);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PlacedPin)) {
                return false;
            }
            PlacedPin placedPin = (PlacedPin) other;
            return Float.compare(this.px, placedPin.px) == 0 && Float.compare(this.py, placedPin.py) == 0 && Intrinsics.areEqual(this.point, placedPin.point) && this.color == placedPin.color;
        }

        public final int getColor() {
            return this.color;
        }

        public final PointPhoto getPoint() {
            return this.point;
        }

        public final float getPx() {
            return this.px;
        }

        public final float getPy() {
            return this.py;
        }

        public int hashCode() {
            return (((((Float.floatToIntBits(this.px) * 31) + Float.floatToIntBits(this.py)) * 31) + this.point.hashCode()) * 31) + this.color;
        }

        public String toString() {
            return "PlacedPin(px=" + this.px + ", py=" + this.py + ", point=" + this.point + ", color=" + this.color + ')';
        }

        public PlacedPin(float f, float f2, PointPhoto point, int i) {
            Intrinsics.checkNotNullParameter(point, "point");
            this.px = f;
            this.py = f2;
            this.point = point;
            this.color = i;
        }
    }

    /* JADX WARN: Code duplicated, block: B:15:0x0058  */
    public final Bitmap render(Context context, int width, int height, List<PointPhoto> points, String title, String locationLabel, Typeface handwritingFont) {
        String strReverseGeocode;
        Bitmap bitmapCreateBitmap;
        Canvas canvas;
        int i;
        float f;
        double d;
        int i2;
        int i3;
        Context context2 = context;
        Intrinsics.checkNotNullParameter(context2, "context");
        Intrinsics.checkNotNullParameter(points, "points");
        if (width <= 0 || height <= 0 || points.isEmpty()) {
            return null;
        }
        trimTileCache(context);
        Bounds boundsBoundingBox = boundingBox(points);
        int iPickZoom = pickZoom(boundsBoundingBox, width, height);
        double minLat = (boundsBoundingBox.getMinLat() + boundsBoundingBox.getMaxLat()) / 2.0d;
        double minLon = (boundsBoundingBox.getMinLon() + boundsBoundingBox.getMaxLon()) / 2.0d;
        if (locationLabel != null) {
            strReverseGeocode = StringsKt.isBlank(locationLabel) ^ true ? locationLabel : null;
            if (strReverseGeocode == null) {
                strReverseGeocode = reverseGeocode(minLat, minLon);
            }
        } else {
            strReverseGeocode = reverseGeocode(minLat, minLon);
        }
        try {
            try {
                bitmapCreateBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            } catch (OutOfMemoryError unused) {
                System.gc();
                bitmapCreateBitmap = null;
            }
        } catch (OutOfMemoryError unused2) {
            bitmapCreateBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
        }
        if (bitmapCreateBitmap == null) {
            return null;
        }
        Canvas canvas2 = new Canvas(bitmapCreateBitmap);
        canvas2.drawColor(-13877680);
        double dLonToWorldX = lonToWorldX(minLon, iPickZoom);
        double dLatToWorldY = latToWorldY(minLat, iPickZoom);
        double d2 = ((double) width) / 2.0d;
        double d3 = ((double) height) / 2.0d;
        Canvas canvas3 = canvas2;
        double d4 = 256;
        String str = strReverseGeocode;
        int i4 = iPickZoom;
        int iFloor = (int) Math.floor((dLonToWorldX - d2) / d4);
        int iFloor2 = (int) Math.floor((dLonToWorldX + d2) / d4);
        int iFloor3 = (int) Math.floor((dLatToWorldY - d3) / d4);
        int iFloor4 = (int) Math.floor((dLatToWorldY + d3) / d4);
        Paint paint = new Paint(2);
        if (iFloor <= iFloor2) {
            while (true) {
                if (iFloor3 <= iFloor4) {
                    int i5 = iFloor3;
                    i2 = i5;
                    i = i4;
                    while (true) {
                        Bitmap bitmapFetchTile = fetchTile(context2, i, iFloor, i5);
                        if (bitmapFetchTile == null) {
                            canvas = canvas3;
                        } else {
                            canvas = canvas3;
                            canvas.drawBitmap(bitmapFetchTile, (float) ((((double) (iFloor * 256)) - dLonToWorldX) + d2), (float) ((((double) (i5 * 256)) - dLatToWorldY) + d3), paint);
                        }
                        if (i5 == iFloor4) {
                            break;
                        }
                        i5++;
                        context2 = context;
                        canvas3 = canvas;
                        iFloor2 = iFloor2;
                        iFloor = iFloor;
                    }
                    i3 = iFloor2;
                    iFloor = iFloor;
                } else {
                    int i6 = iFloor2;
                    i2 = iFloor3;
                    i = i4;
                    canvas = canvas3;
                    i3 = i6;
                }
                if (iFloor == i3) {
                    break;
                }
                iFloor++;
                canvas3 = canvas;
                i4 = i;
                iFloor3 = i2;
                iFloor2 = i3;
                context2 = context;
            }
        } else {
            canvas = canvas3;
            i = i4;
        }
        canvas.drawColor(1426063360);
        float f2 = height;
        float fCoerceIn = RangesKt.coerceIn(0.18f * f2, 80.0f, 160.0f);
        float fCoerceIn2 = RangesKt.coerceIn(0.1f * f2, 40.0f, 72.0f);
        float fCoerceIn3 = RangesKt.coerceIn(Math.min(width, height) * 0.008f, 5.0f, 12.0f);
        int[] iArr = {-10496, -38091, -16723969, -41846, -9830518, -4236033};
        ArrayList arrayList = new ArrayList();
        Bitmap bitmap = bitmapCreateBitmap;
        int i7 = 0;
        for (PointPhoto pointPhoto : points) {
            int i8 = i7 + 1;
            Canvas canvas4 = canvas;
            float fLonToWorldX = (float) ((lonToWorldX(pointPhoto.getLon(), i) - dLonToWorldX) + d2);
            double d5 = dLonToWorldX;
            float fLatToWorldY = (float) ((latToWorldY(pointPhoto.getLat(), i) - dLatToWorldY) + d3);
            float f3 = 10;
            float f4 = (-fCoerceIn3) * f3;
            if (fLonToWorldX >= f4) {
                d = dLatToWorldY;
                float f5 = f3 * fCoerceIn3;
                if (fLonToWorldX <= width + f5 && fLatToWorldY >= f4 && fLatToWorldY <= f5 + f2) {
                    arrayList.add(new PlacedPin(fLonToWorldX, fLatToWorldY, pointPhoto, iArr[i7 % 6]));
                }
            } else {
                d = dLatToWorldY;
            }
            canvas = canvas4;
            i7 = i8;
            dLonToWorldX = d5;
            dLatToWorldY = d;
        }
        Canvas canvas5 = canvas;
        drawDots(canvas5, arrayList, fCoerceIn3);
        List<PlacedPin> listTake = CollectionsKt.take(arrayList, 4);
        if (!listTake.isEmpty()) {
            f = 12.0f;
            drawCallouts(canvas5, listTake, fCoerceIn3, width, height, fCoerceIn, fCoerceIn2);
        } else {
            f = 12.0f;
        }
        Paint paint2 = new Paint();
        paint2.setShader(new LinearGradient(0.0f, 0.0f, 0.0f, fCoerceIn, new int[]{-301989888, 0}, (float[]) null, Shader.TileMode.CLAMP));
        float f6 = width;
        canvas5.drawRect(0.0f, 0.0f, f6, fCoerceIn, paint2);
        Paint paint3 = new Paint(1);
        paint3.setColor(-1);
        paint3.setTextSize(RangesKt.coerceIn(0.038f * f6, 28.0f, 58.0f));
        paint3.setTypeface(handwritingFont == null ? Typeface.create("sans-serif-medium", 0) : handwritingFont);
        paint3.setTextAlign(Paint.Align.LEFT);
        paint3.setShadowLayer(f, 0.0f, 3.0f, -872415232);
        float textSize = paint3.getTextSize() * 1.35f;
        String str2 = title;
        if (str2 != null && !StringsKt.isBlank(str2)) {
            canvas5.drawText(title, f6 * 0.03f, textSize, paint3);
        }
        if (!StringsKt.isBlank(str)) {
            Paint paint4 = new Paint(1);
            paint4.setColor(-3351041);
            paint4.setTextSize(RangesKt.coerceIn(0.026f * f6, 18.0f, 38.0f));
            paint4.setTypeface(Typeface.create("sans-serif-light", 0));
            paint4.setTextAlign(Paint.Align.LEFT);
            paint4.setShadowLayer(8.0f, 0.0f, 2.0f, -872415232);
            canvas5.drawText(str, f6 * 0.03f, textSize + (paint4.getTextSize() * 1.5f), paint4);
        }
        Paint paint5 = new Paint();
        float f7 = f2 - fCoerceIn2;
        paint5.setShader(new LinearGradient(0.0f, f7, 0.0f, f2, new int[]{0, -872415232}, (float[]) null, Shader.TileMode.CLAMP));
        canvas5.drawRect(0.0f, f7, f6, f2, paint5);
        Paint paint6 = new Paint(1);
        paint6.setColor(-3355444);
        paint6.setTextSize(RangesKt.coerceIn(0.018f * f6, 13.0f, 22.0f));
        paint6.setTypeface(Typeface.create("sans-serif", 0));
        paint6.setTextAlign(Paint.Align.RIGHT);
        paint6.setShadowLayer(4.0f, 0.0f, 1.0f, -872415232);
        canvas5.drawText("© OpenStreetMap contributors", f6 - (0.03f * f6), f2 - (paint6.getTextSize() * 0.6f), paint6);
        return bitmap;
    }

    private final void drawDots(Canvas canvas, List<PlacedPin> pins, float dotR) {
        Paint paint = new Paint(1);
        for (PlacedPin placedPin : pins) {
            int iRed = Color.red(placedPin.getColor());
            int iGreen = Color.green(placedPin.getColor());
            int iBlue = Color.blue(placedPin.getColor());
            paint.setColor(Color.argb(30, iRed, iGreen, iBlue));
            canvas.drawCircle(placedPin.getPx(), placedPin.getPy(), 4.5f * dotR, paint);
            paint.setColor(Color.argb(70, iRed, iGreen, iBlue));
            canvas.drawCircle(placedPin.getPx(), placedPin.getPy(), 2.8f * dotR, paint);
            paint.setColor(Color.argb(140, iRed, iGreen, iBlue));
            canvas.drawCircle(placedPin.getPx(), placedPin.getPy(), 1.6f * dotR, paint);
            paint.setColor(placedPin.getColor());
            canvas.drawCircle(placedPin.getPx(), placedPin.getPy(), dotR, paint);
            paint.setColor(-1426063361);
            float f = 0.28f * dotR;
            canvas.drawCircle(placedPin.getPx() - f, placedPin.getPy() - f, 0.32f * dotR, paint);
        }
    }

    /* JADX WARN: Code duplicated, block: B:30:0x0284  */
    /* JADX WARN: Code duplicated, block: B:31:0x029c  */
    private final void drawCallouts(Canvas canvas, List<PlacedPin> featured, float dotR, int width, int height, float headerH, float footerH) {
        char c;
        char c2;
        char c3;
        char c4;
        float[] fArr;
        float[] fArr2;
        Paint paint;
        Paint paint2;
        Paint paint3;
        Paint paint4;
        Paint paint5;
        float f = width;
        float fCoerceIn = RangesKt.coerceIn(f * 0.2f, 140.0f, 240.0f);
        float f2 = fCoerceIn * 0.72f;
        float f3 = 0.032f * f;
        float f4 = headerH + f3;
        float f5 = (height - footerH) - f3;
        float f6 = f3 + fCoerceIn;
        float f7 = f4 + f2;
        float f8 = f - f3;
        float f9 = f8 - fCoerceIn;
        float f10 = f5 - f2;
        List listListOf = CollectionsKt.listOf((Object[]) new RectF[]{new RectF(f3, f4, f6, f7), new RectF(f9, f4, f8, f7), new RectF(f3, f10, f6, f5), new RectF(f9, f10, f8, f5)});
        Paint paint6 = new Paint(1);
        paint6.setColor(1711276032);
        paint6.setStyle(Paint.Style.FILL);
        Paint paint7 = new Paint(1);
        paint7.setColor(-1);
        paint7.setStyle(Paint.Style.STROKE);
        paint7.setStrokeWidth(RangesKt.coerceIn(0.004f * f, 3.0f, 7.0f));
        Paint paint8 = new Paint(1);
        paint8.setColor(587202559);
        paint8.setStyle(Paint.Style.FILL);
        Paint paint9 = new Paint(1);
        paint9.setColor(-855638017);
        paint9.setStyle(Paint.Style.STROKE);
        paint9.setStrokeWidth(1.5f);
        Paint paint10 = new Paint(1);
        paint10.setStyle(Paint.Style.STROKE);
        paint10.setStrokeWidth(1.5f);
        Paint paint11 = new Paint(1);
        paint11.setColor(-1);
        paint11.setTextSize(RangesKt.coerceIn(0.015f * f, 10.0f, 16.0f));
        paint11.setTypeface(Typeface.create("sans-serif-condensed", 1));
        float f11 = 0.0f;
        paint11.setShadowLayer(3.0f, 0.0f, 1.0f, ViewCompat.MEASURED_STATE_MASK);
        int i = 0;
        for (PlacedPin placedPin : featured) {
            int i2 = i + 1;
            Bitmap thumb = placedPin.getPoint().getThumb();
            Bitmap bitmap = (thumb == null || !(thumb.isRecycled() ^ true)) ? null : thumb;
            RectF rectF = (RectF) CollectionsKt.getOrNull(listListOf, i);
            if (rectF == null) {
                paint3 = paint9;
                paint = paint7;
                paint2 = paint6;
                paint4 = paint11;
                paint5 = paint10;
            } else {
                float f12 = dotR * 3.2f;
                paint10.setColor(placedPin.getColor());
                float px = placedPin.getPx() - rectF.centerX();
                float py = placedPin.getPy() - rectF.centerY();
                if (Math.abs(px) < Math.abs(py) || px >= f11) {
                    if (Math.abs(px) >= Math.abs(py)) {
                        fArr2 = new float[]{rectF.right, rectF.top, rectF.right, rectF.bottom};
                    } else {
                        if (py < 0.0f) {
                            c2 = 0;
                            c = 1;
                            c3 = 2;
                            c4 = 3;
                            fArr = new float[]{rectF.left, rectF.top, rectF.right, rectF.top};
                        } else {
                            c = 1;
                            c2 = 0;
                            c3 = 2;
                            c4 = 3;
                            fArr = new float[]{rectF.left, rectF.bottom, rectF.right, rectF.bottom};
                        }
                        fArr2 = fArr;
                    }
                    float f13 = fArr2[c2];
                    paint = paint7;
                    float f14 = fArr2[c];
                    float f15 = fArr2[c3];
                    float f16 = fArr2[c4];
                    Pair<Float, Float> pairDrawCallouts$exitOnCircle = drawCallouts$exitOnCircle(placedPin, f12, f13, f14);
                    Paint paint12 = paint9;
                    float fFloatValue = pairDrawCallouts$exitOnCircle.component1().floatValue();
                    paint2 = paint6;
                    float fFloatValue2 = pairDrawCallouts$exitOnCircle.component2().floatValue();
                    Pair<Float, Float> pairDrawCallouts$exitOnCircle2 = drawCallouts$exitOnCircle(placedPin, f12, f15, f16);
                    Paint paint13 = paint10;
                    float fFloatValue3 = pairDrawCallouts$exitOnCircle2.component1().floatValue();
                    float fFloatValue4 = pairDrawCallouts$exitOnCircle2.component2().floatValue();
                    Path path = new Path();
                    path.moveTo(fFloatValue, fFloatValue2);
                    path.lineTo(f13, f14);
                    path.lineTo(f15, f16);
                    path.lineTo(fFloatValue3, fFloatValue4);
                    path.close();
                    canvas.drawPath(path, paint8);
                    Paint paint14 = paint11;
                    paint3 = paint12;
                    canvas.drawLine(fFloatValue, fFloatValue2, f13, f14, paint3);
                    canvas.drawLine(fFloatValue3, fFloatValue4, f15, f16, paint3);
                    float fCoerceIn2 = RangesKt.coerceIn(0.006f * f, 3.0f, 8.0f);
                    canvas.drawRect(rectF.left + fCoerceIn2, rectF.top + fCoerceIn2, rectF.right + fCoerceIn2, rectF.bottom + fCoerceIn2, paint2);
                    if (bitmap != null) {
                        canvas.drawBitmap(bitmap, (Rect) null, rectF, new Paint(2));
                    } else {
                        int iRed = Color.red(placedPin.getColor());
                        int iGreen = Color.green(placedPin.getColor());
                        int iBlue = Color.blue(placedPin.getColor());
                        Paint paint15 = new Paint(1);
                        paint15.setColor(Color.argb(50, iRed, iGreen, iBlue));
                        paint15.setStyle(Paint.Style.FILL);
                        Unit unit = Unit.INSTANCE;
                        canvas.drawRect(rectF, paint15);
                        float fCenterX = rectF.centerX();
                        float fCenterY = rectF.centerY();
                        float f17 = f2 * 0.22f;
                        Paint paint16 = new Paint(1);
                        paint16.setColor(Color.argb(150, iRed, iGreen, iBlue));
                        paint16.setStyle(Paint.Style.STROKE);
                        paint16.setStrokeWidth(0.18f * f17);
                        float f18 = 0.65f * f17;
                        float f19 = f17 * 0.2f;
                        canvas.drawRoundRect(fCenterX - f17, fCenterY - f18, fCenterX + f17, fCenterY + f18, f19, f19, paint16);
                        canvas.drawCircle(fCenterX, fCenterY, 0.42f * f17, paint16);
                    }
                    canvas.drawRect(rectF, paint);
                    paint4 = paint14;
                    canvas.drawText("ZOOM", rectF.left + 4.0f, rectF.top + paint14.getTextSize() + 4.0f, paint4);
                    paint5 = paint13;
                    canvas.drawCircle(placedPin.getPx(), placedPin.getPy(), f12, paint5);
                } else {
                    fArr2 = new float[]{rectF.left, rectF.top, rectF.left, rectF.bottom};
                }
                c = 1;
                c2 = 0;
                c3 = 2;
                c4 = 3;
                float f110 = fArr2[c2];
                paint = paint7;
                float f111 = fArr2[c];
                float f112 = fArr2[c3];
                float f113 = fArr2[c4];
                Pair<Float, Float> pairDrawCallouts$exitOnCircle3 = drawCallouts$exitOnCircle(placedPin, f12, f110, f111);
                Paint paint17 = paint9;
                float fFloatValue5 = pairDrawCallouts$exitOnCircle3.component1().floatValue();
                paint2 = paint6;
                float fFloatValue6 = pairDrawCallouts$exitOnCircle3.component2().floatValue();
                Pair<Float, Float> pairDrawCallouts$exitOnCircle4 = drawCallouts$exitOnCircle(placedPin, f12, f112, f113);
                Paint paint18 = paint10;
                float fFloatValue7 = pairDrawCallouts$exitOnCircle4.component1().floatValue();
                float fFloatValue8 = pairDrawCallouts$exitOnCircle4.component2().floatValue();
                Path path2 = new Path();
                path2.moveTo(fFloatValue5, fFloatValue6);
                path2.lineTo(f110, f111);
                path2.lineTo(f112, f113);
                path2.lineTo(fFloatValue7, fFloatValue8);
                path2.close();
                canvas.drawPath(path2, paint8);
                Paint paint19 = paint11;
                paint3 = paint17;
                canvas.drawLine(fFloatValue5, fFloatValue6, f110, f111, paint3);
                canvas.drawLine(fFloatValue7, fFloatValue8, f112, f113, paint3);
                float fCoerceIn3 = RangesKt.coerceIn(0.006f * f, 3.0f, 8.0f);
                canvas.drawRect(rectF.left + fCoerceIn3, rectF.top + fCoerceIn3, rectF.right + fCoerceIn3, rectF.bottom + fCoerceIn3, paint2);
                if (bitmap != null) {
                    canvas.drawBitmap(bitmap, (Rect) null, rectF, new Paint(2));
                } else {
                    int iRed2 = Color.red(placedPin.getColor());
                    int iGreen2 = Color.green(placedPin.getColor());
                    int iBlue2 = Color.blue(placedPin.getColor());
                    Paint paint110 = new Paint(1);
                    paint110.setColor(Color.argb(50, iRed2, iGreen2, iBlue2));
                    paint110.setStyle(Paint.Style.FILL);
                    Unit unit2 = Unit.INSTANCE;
                    canvas.drawRect(rectF, paint110);
                    float fCenterX2 = rectF.centerX();
                    float fCenterY2 = rectF.centerY();
                    float f114 = f2 * 0.22f;
                    Paint paint111 = new Paint(1);
                    paint111.setColor(Color.argb(150, iRed2, iGreen2, iBlue2));
                    paint111.setStyle(Paint.Style.STROKE);
                    paint111.setStrokeWidth(0.18f * f114);
                    float f115 = 0.65f * f114;
                    float f116 = f114 * 0.2f;
                    canvas.drawRoundRect(fCenterX2 - f114, fCenterY2 - f115, fCenterX2 + f114, fCenterY2 + f115, f116, f116, paint111);
                    canvas.drawCircle(fCenterX2, fCenterY2, 0.42f * f114, paint111);
                }
                canvas.drawRect(rectF, paint);
                paint4 = paint19;
                canvas.drawText("ZOOM", rectF.left + 4.0f, rectF.top + paint19.getTextSize() + 4.0f, paint4);
                paint5 = paint18;
                canvas.drawCircle(placedPin.getPx(), placedPin.getPy(), f12, paint5);
            }
            paint10 = paint5;
            paint11 = paint4;
            paint9 = paint3;
            paint6 = paint2;
            paint8 = paint8;
            listListOf = listListOf;
            f11 = 0.0f;
            paint7 = paint;
            i = i2;
        }
    }

    private static final Pair<Float, Float> drawCallouts$exitOnCircle(PlacedPin placedPin, float f, float f2, float f3) {
        float px = f2 - placedPin.getPx();
        float py = f3 - placedPin.getPy();
        float fSqrt = (float) Math.sqrt((px * px) + (py * py));
        if (fSqrt < 0.1f) {
            return TuplesKt.to(Float.valueOf(placedPin.getPx()), Float.valueOf(placedPin.getPy()));
        }
        return TuplesKt.to(Float.valueOf(placedPin.getPx() + ((px / fSqrt) * f)), Float.valueOf(placedPin.getPy() + ((py / fSqrt) * f)));
    }

    private final String reverseGeocode(double lat, double lon) {
        try {
            URLConnection uRLConnectionOpenConnection = new URL("https://nominatim.openstreetmap.org/reverse?lat=" + lat + "&lon=" + lon + "&format=json&zoom=10&addressdetails=1").openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
            httpURLConnection.setConnectTimeout(3000);
            httpURLConnection.setReadTimeout(3000);
            httpURLConnection.setRequestProperty(HttpHeaders.USER_AGENT, USER_AGENT);
            httpURLConnection.setRequestProperty(HttpHeaders.ACCEPT_LANGUAGE, "en");
            int responseCode = httpURLConnection.getResponseCode();
            if (200 > responseCode || responseCode >= 300) {
                return "";
            }
            InputStream inputStream = httpURLConnection.getInputStream();
            try {
                InputStream inputStream2 = inputStream;
                Intrinsics.checkNotNull(inputStream2);
                String str = new String(ByteStreamsKt.readBytes(inputStream2), Charsets.UTF_8);
                CloseableKt.closeFinally(inputStream, null);
                JSONObject jSONObject = new JSONObject(str);
                httpURLConnection.disconnect();
                JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("address");
                if (jSONObjectOptJSONObject == null) {
                    return "";
                }
                String strOptString = jSONObjectOptJSONObject.optString("city");
                if (StringsKt.isBlank(strOptString)) {
                    String strOptString2 = jSONObjectOptJSONObject.optString("town");
                    if (StringsKt.isBlank(strOptString2)) {
                        String strOptString3 = jSONObjectOptJSONObject.optString("village");
                        if (StringsKt.isBlank(strOptString3)) {
                            strOptString3 = jSONObjectOptJSONObject.optString("county");
                        }
                        strOptString2 = strOptString3;
                    }
                    strOptString = strOptString2;
                }
                String str2 = strOptString;
                String strOptString4 = jSONObjectOptJSONObject.optString("state_code");
                if (StringsKt.isBlank(strOptString4)) {
                    strOptString4 = jSONObjectOptJSONObject.optString("state");
                }
                List listListOf = CollectionsKt.listOf((Object[]) new String[]{str2, strOptString4});
                ArrayList arrayList = new ArrayList();
                for (Object obj : listListOf) {
                    String str3 = (String) obj;
                    Intrinsics.checkNotNull(str3);
                    if (!StringsKt.isBlank(str3)) {
                        arrayList.add(obj);
                    }
                }
                return CollectionsKt.joinToString$default(arrayList, ", ", null, null, 0, null, null, 62, null);
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(inputStream, th);
                    throw th2;
                }
            }
        } catch (Exception e) {
            Log.d(TAG, "reverseGeocode failed: " + e.getMessage());
            return "";
        }
    }

    private final Bitmap fetchTile(Context context, int z, int x, int y) {
        int i = 1 << z;
        int i2 = ((x % i) + i) % i;
        if (y < 0 || y >= i) {
            return null;
        }
        File file = new File(context.getCacheDir(), "osm-tiles/" + z + '/' + i2);
        file.mkdirs();
        File file2 = new File(file, y + ".png");
        if (file2.exists() && file2.length() > 0) {
            Bitmap bitmapDecodeFile = BitmapFactory.decodeFile(file2.getAbsolutePath());
            if (bitmapDecodeFile != null) {
                return bitmapDecodeFile;
            }
            file2.delete();
        }
        try {
            URLConnection uRLConnectionOpenConnection = new URL(StringsKt.replace$default(StringsKt.replace$default(StringsKt.replace$default(TILE_URL_TEMPLATE, "{z}", String.valueOf(z), false, 4, (Object) null), "{x}", String.valueOf(i2), false, 4, (Object) null), "{y}", String.valueOf(y), false, 4, (Object) null)).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
            httpURLConnection.setConnectTimeout(TILE_TIMEOUT_MS);
            httpURLConnection.setReadTimeout(TILE_TIMEOUT_MS);
            httpURLConnection.setRequestProperty(HttpHeaders.USER_AGENT, USER_AGENT);
            int responseCode = httpURLConnection.getResponseCode();
            if (200 > responseCode || responseCode >= 300) {
                Log.w(TAG, "tile " + z + '/' + i2 + '/' + y + " HTTP " + httpURLConnection.getResponseCode());
                httpURLConnection.disconnect();
                return null;
            }
            InputStream inputStream = httpURLConnection.getInputStream();
            try {
                InputStream inputStream2 = inputStream;
                Intrinsics.checkNotNull(inputStream2);
                byte[] bytes = ByteStreamsKt.readBytes(inputStream2);
                CloseableKt.closeFinally(inputStream, null);
                httpURLConnection.disconnect();
                FileOutputStream fileOutputStream = new FileOutputStream(file2);
                try {
                    fileOutputStream.write(bytes);
                    Unit unit = Unit.INSTANCE;
                    CloseableKt.closeFinally(fileOutputStream, null);
                    return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(fileOutputStream, th);
                        throw th2;
                    }
                }
            } catch (Throwable th3) {
                try {
                    throw th3;
                } catch (Throwable th4) {
                    CloseableKt.closeFinally(inputStream, th3);
                    throw th4;
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "tile fetch failed " + z + '/' + i2 + '/' + y + ": " + e.getMessage());
            return null;
        }
    }

    private final void trimTileCache(Context context) {
        File file = new File(context.getCacheDir(), "osm-tiles");
        if (file.exists()) {
            List<File> list = SequencesKt.toList(SequencesKt.sortedWith(SequencesKt.filter(FilesKt.walkBottomUp(file), new Function1<File, Boolean>() { // from class: com.weatherstartv.PhotoMapRenderer$trimTileCache$files$1
                @Override // kotlin.jvm.functions.Function1
                public final Boolean invoke(File it) {
                    Intrinsics.checkNotNullParameter(it, "it");
                    return Boolean.valueOf(it.isFile());
                }
            }), new Comparator() { // from class: com.weatherstartv.PhotoMapRenderer$trimTileCache$$inlined$sortedBy$1
                /* JADX WARN: Multi-variable type inference failed */
                @Override // java.util.Comparator
                public final int compare(T t, T t2) {
                    return ComparisonsKt.compareValues(Long.valueOf(((File) t).lastModified()), Long.valueOf(((File) t2).lastModified()));
                }
            }));
            Iterator it = list.iterator();
            long length = 0;
            while (it.hasNext()) {
                length += ((File) it.next()).length();
            }
            for (File file2 : list) {
                if (length <= TILE_CACHE_MAX_BYTES) {
                    return;
                }
                length -= file2.length();
                file2.delete();
            }
        }
    }

    /* JADX INFO: compiled from: PhotoMapRenderer.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u000f\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0082\b\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003¢\u0006\u0002\u0010\u0007J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J1\u0010\u0011\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0015\u001a\u00020\u0016HÖ\u0001J\t\u0010\u0017\u001a\u00020\u0018HÖ\u0001R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\tR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\tR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\t¨\u0006\u0019"}, d2 = {"Lcom/weatherstartv/PhotoMapRenderer$Bounds;", "", "minLat", "", "maxLat", "minLon", "maxLon", "(DDDD)V", "getMaxLat", "()D", "getMaxLon", "getMinLat", "getMinLon", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "", "toString", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final /* data */ class Bounds {
        private final double maxLat;
        private final double maxLon;
        private final double minLat;
        private final double minLon;

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final double getMinLat() {
            return this.minLat;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final double getMaxLat() {
            return this.maxLat;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final double getMinLon() {
            return this.minLon;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final double getMaxLon() {
            return this.maxLon;
        }

        public final Bounds copy(double minLat, double maxLat, double minLon, double maxLon) {
            return new Bounds(minLat, maxLat, minLon, maxLon);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Bounds)) {
                return false;
            }
            Bounds bounds = (Bounds) other;
            return Double.compare(this.minLat, bounds.minLat) == 0 && Double.compare(this.maxLat, bounds.maxLat) == 0 && Double.compare(this.minLon, bounds.minLon) == 0 && Double.compare(this.maxLon, bounds.maxLon) == 0;
        }

        public final double getMaxLat() {
            return this.maxLat;
        }

        public final double getMaxLon() {
            return this.maxLon;
        }

        public final double getMinLat() {
            return this.minLat;
        }

        public final double getMinLon() {
            return this.minLon;
        }

        public int hashCode() {
            return (((((AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.minLat) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.maxLat)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.minLon)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.maxLon);
        }

        public String toString() {
            return "Bounds(minLat=" + this.minLat + ", maxLat=" + this.maxLat + ", minLon=" + this.minLon + ", maxLon=" + this.maxLon + ')';
        }

        public Bounds(double d, double d2, double d3, double d4) {
            this.minLat = d;
            this.maxLat = d2;
            this.minLon = d3;
            this.maxLon = d4;
        }
    }

    private final Bounds boundingBox(List<PointPhoto> points) {
        double lat = points.get(0).getLat();
        double lon = points.get(0).getLon();
        double lon2 = lon;
        double lon3 = lon2;
        double lat2 = lat;
        for (PointPhoto pointPhoto : points) {
            if (pointPhoto.getLat() < lat2) {
                lat2 = pointPhoto.getLat();
            }
            if (pointPhoto.getLat() > lat) {
                lat = pointPhoto.getLat();
            }
            if (pointPhoto.getLon() < lon3) {
                lon3 = pointPhoto.getLon();
            }
            if (pointPhoto.getLon() > lon2) {
                lon2 = pointPhoto.getLon();
            }
        }
        double dCoerceAtLeast = RangesKt.coerceAtLeast(lat - lat2, 0.01d) * 0.25d;
        double dCoerceAtLeast2 = RangesKt.coerceAtLeast(lon2 - lon3, 0.01d) * 0.25d;
        return new Bounds(lat2 - dCoerceAtLeast, lat + dCoerceAtLeast, lon3 - dCoerceAtLeast2, lon2 + dCoerceAtLeast2);
    }

    private final int pickZoom(Bounds b, int width, int height) {
        double d = ((double) width) * 0.7d;
        double d2 = ((double) height) * 0.7d;
        for (int i = 15; 1 < i; i--) {
            double dLonToWorldX = lonToWorldX(b.getMinLon(), i);
            double dLonToWorldX2 = lonToWorldX(b.getMaxLon(), i);
            double dLatToWorldY = latToWorldY(b.getMaxLat(), i);
            double dLatToWorldY2 = latToWorldY(b.getMinLat(), i);
            if (dLonToWorldX2 - dLonToWorldX <= d && dLatToWorldY2 - dLatToWorldY <= d2) {
                return i;
            }
        }
        return 2;
    }

    private final double latToWorldY(double lat, int z) {
        double d = (lat * 3.141592653589793d) / 180.0d;
        return ((1.0d - (Math.log(Math.tan(d) + (1.0d / Math.cos(d))) / 3.141592653589793d)) / 2.0d) * ((double) (256 << z));
    }
}
