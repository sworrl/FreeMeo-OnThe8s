package com.weatherstartv;

import androidx.exifinterface.media.ExifInterface;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: GpsCoords.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001d\u0010\u0003\u001a\u0004\u0018\u00010\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u0006¢\u0006\u0002\u0010\bJ<\u0010\t\u001a\u0010\u0012\u0004\u0012\u00020\u0004\u0012\u0004\u0012\u00020\u0004\u0018\u00010\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\u00062\b\u0010\f\u001a\u0004\u0018\u00010\u00062\b\u0010\r\u001a\u0004\u0018\u00010\u00062\b\u0010\u000e\u001a\u0004\u0018\u00010\u0006J\u0016\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u000b\u001a\u00020\u00042\u0006\u0010\r\u001a\u00020\u0004¨\u0006\u0011"}, d2 = {"Lcom/weatherstartv/GpsCoords;", "", "()V", "dmsToDecimal", "", "dms", "", "ref", "(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/Double;", "fromDms", "Lkotlin/Pair;", LocationBridge.KEY_LAT, "latRef", LocationBridge.KEY_LON, "lonRef", "isUsable", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GpsCoords {
    public static final GpsCoords INSTANCE = new GpsCoords();

    private GpsCoords() {
    }

    public final boolean isUsable(double lat, double lon) {
        return !Double.isInfinite(lat) && !Double.isNaN(lat) && !Double.isInfinite(lon) && !Double.isNaN(lon) && -90.0d <= lat && lat <= 90.0d && -180.0d <= lon && lon <= 180.0d && (Math.abs(lat) >= 0.001d || Math.abs(lon) >= 0.001d);
    }

    /* JADX WARN: Code duplicated, block: B:14:0x00e8  */
    public final Double dmsToDecimal(String dms, String ref) {
        Intrinsics.checkNotNullParameter(dms, "dms");
        Intrinsics.checkNotNullParameter(ref, "ref");
        try {
            List listSplit$default = StringsKt.split$default((CharSequence) dms, new String[]{","}, false, 0, 6, (Object) null);
            ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listSplit$default, 10));
            Iterator it = listSplit$default.iterator();
            while (it.hasNext()) {
                List listSplit$default2 = StringsKt.split$default((CharSequence) StringsKt.trim((CharSequence) it.next()).toString(), new String[]{"/"}, false, 0, 6, (Object) null);
                arrayList.add(Double.valueOf(Double.parseDouble((String) listSplit$default2.get(0)) / Double.parseDouble((String) listSplit$default2.get(1))));
            }
            ArrayList arrayList2 = arrayList;
            if (arrayList2.size() < 3) {
                return null;
            }
            double dDoubleValue = ((Number) arrayList2.get(0)).doubleValue() + (((Number) arrayList2.get(1)).doubleValue() / 60.0d) + (((Number) arrayList2.get(2)).doubleValue() / 3600.0d);
            String upperCase = StringsKt.trim((CharSequence) ref).toString().toUpperCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
            if (Intrinsics.areEqual(upperCase, ExifInterface.LATITUDE_SOUTH)) {
                dDoubleValue = -dDoubleValue;
            } else {
                String upperCase2 = StringsKt.trim((CharSequence) ref).toString().toUpperCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(upperCase2, "toUpperCase(...)");
                if (Intrinsics.areEqual(upperCase2, ExifInterface.LONGITUDE_WEST)) {
                    dDoubleValue = -dDoubleValue;
                }
            }
            return Double.valueOf(dDoubleValue);
        } catch (Exception unused) {
            return null;
        }
    }

    public final Pair<Double, Double> fromDms(String lat, String latRef, String lon, String lonRef) {
        String str;
        String str2 = lat;
        if (str2 == null || StringsKt.isBlank(str2) || (str = lon) == null || StringsKt.isBlank(str)) {
            return null;
        }
        if (latRef == null) {
            latRef = "N";
        }
        Double dDmsToDecimal = dmsToDecimal(lat, latRef);
        if (dDmsToDecimal == null) {
            return null;
        }
        double dDoubleValue = dDmsToDecimal.doubleValue();
        if (lonRef == null) {
            lonRef = ExifInterface.LONGITUDE_EAST;
        }
        Double dDmsToDecimal2 = dmsToDecimal(lon, lonRef);
        if (dDmsToDecimal2 == null) {
            return null;
        }
        double dDoubleValue2 = dDmsToDecimal2.doubleValue();
        if (isUsable(dDoubleValue, dDoubleValue2)) {
            return TuplesKt.to(Double.valueOf(dDoubleValue), Double.valueOf(dDoubleValue2));
        }
        return null;
    }
}
